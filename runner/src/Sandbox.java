import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

/**
 * Compiles a set of Java source files in-process (javax.tools) and runs the main class in a
 * separate, resource-limited JVM. Every submission gets its own temporary directory, deleted afterwards.
 */
final class Sandbox {
  record SourceFile(String path, String content) {}

  record Request(List<SourceFile> files, String mainClass, String stdin) {}

  /** Only plain relative .java paths; the folders are the package. */
  static final Pattern JAVA_PATH = Pattern.compile("([A-Za-z_]\\w*/){0,8}[A-Za-z_]\\w*\\.java");
  static final Pattern CLASS_NAME = Pattern.compile("([A-Za-z_]\\w*\\.){0,8}[A-Za-z_]\\w*");

  private final Config config;
  private final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
  private final ExecutorService compileThreads = Executors.newVirtualThreadPerTaskExecutor();
  private final String javaBin = Path.of(System.getProperty("java.home"), "bin", "java").toString();

  Sandbox(Config config) {
    if (compiler == null) throw new IllegalStateException("No system Java compiler – the runner needs a JDK, not a JRE.");
    this.config = config;
  }

  Map<String, Object> execute(Request request) throws IOException, InterruptedException {
    Path dir = Files.createTempDirectory(config.workDir(), "run-");
    try {
      Path src = Files.createDirectory(dir.resolve("src"));
      Path out = Files.createDirectory(dir.resolve("out"));
      Path tmp = Files.createDirectory(dir.resolve("tmp"));
      List<Path> sources = new ArrayList<>();
      for (SourceFile file : request.files()) {
        Path target = src.resolve(file.path()).normalize();
        if (!target.startsWith(src)) throw new IllegalArgumentException("Invalid path: " + file.path());
        Files.createDirectories(target.getParent());
        Files.writeString(target, file.content(), StandardCharsets.UTF_8);
        sources.add(target);
      }

      Map<String, Object> response = new LinkedHashMap<>();
      Map<String, Object> compile = compile(src, out, sources);
      response.put("compile", compile);
      response.put("run", Boolean.TRUE.equals(compile.get("ok")) ? run(dir, out, tmp, request) : null);
      return response;
    } finally {
      deleteRecursively(dir);
    }
  }

  private Map<String, Object> compile(Path src, Path out, List<Path> sources) throws InterruptedException {
    var diagnostics = new DiagnosticCollector<JavaFileObject>();
    List<String> options = List.of(
        "-d", out.toString(),
        "--release", String.valueOf(config.javaRelease()),
        "-proc:none",
        "-encoding", "UTF-8",
        "-implicit:class",
        "-Xmaxerrs", "30",
        "-Xlint:none");
    long start = System.nanoTime();
    Future<Boolean> task = compileThreads.submit(() -> {
      try (StandardJavaFileManager files = compiler.getStandardFileManager(diagnostics, Locale.ENGLISH, StandardCharsets.UTF_8)) {
        return compiler.getTask(null, files, diagnostics, options, null, files.getJavaFileObjectsFromPaths(sources)).call();
      }
    });
    boolean ok;
    String failure = null;
    try {
      ok = task.get(config.compileTimeoutMs(), TimeUnit.MILLISECONDS);
    } catch (TimeoutException e) {
      task.cancel(true);
      ok = false;
      failure = "Compilation took too long.";
    } catch (ExecutionException e) {
      ok = false;
      failure = "The compiler failed: " + e.getCause();
    }

    List<Map<String, Object>> list = new ArrayList<>();
    for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
      if (d.getKind() == Diagnostic.Kind.NOTE) continue;
      Map<String, Object> item = new LinkedHashMap<>();
      item.put("file", d.getSource() == null ? null : relativeName(src, d.getSource()));
      item.put("line", d.getLineNumber() < 0 ? null : d.getLineNumber());
      item.put("column", d.getColumnNumber() < 0 ? null : d.getColumnNumber());
      item.put("kind", d.getKind() == Diagnostic.Kind.ERROR ? "error" : "warning");
      item.put("message", d.getMessage(Locale.ENGLISH));
      list.add(item);
    }
    if (failure != null) list.add(Map.of("kind", "error", "message", failure));

    Map<String, Object> result = new LinkedHashMap<>();
    result.put("ok", ok);
    result.put("diagnostics", list);
    result.put("durationMs", (System.nanoTime() - start) / 1_000_000);
    return result;
  }

  private static String relativeName(Path src, JavaFileObject source) {
    try {
      return src.relativize(Path.of(source.toUri())).toString().replace('\\', '/');
    } catch (RuntimeException e) {
      return source.getName();
    }
  }

  /**
   * Runs the learner's JVM in a new, empty network namespace, so it cannot open any connection.
   * <ul>
   *   <li>{@code unshare --map-root-user} creates a user namespace first, which lets the unprivileged runner user create
   *       the network namespace. No {@code --fork}: unshare execs the next command, so the process we wait for and
   *       kill is the JVM itself.</li>
   *   <li>{@code setpriv} then drops every capability (also from the bounding set, so they can't come back on exec),
   *       so the program can't even configure the devices inside its namespace.</li>
   * </ul>
   */
  private static final List<String> ISOLATE = List.of(
      "unshare", "--net", "--map-root-user", "--",
      "setpriv", "--bounding-set=-all", "--inh-caps=-all", "--no-new-privs", "--");

  /**
   * Devices the kernel creates in every new network namespace when the matching tunnel module is loaded (e.g. tunl0
   * for IPIP). They start down, without address or route, and can't send anything without a real device to tunnel
   * through – harmless as long as the namespace has no routes.
   */
  private static final Set<String> FALLBACK_DEVICES = Set.of(
      "lo", "tunl0", "sit0", "ip6tnl0", "ip6gre0", "gre0", "gretap0", "erspan0", "ip_vti0", "ip6_vti0");

  /**
   * Checks at start-up that network isolation works: a process started exactly like a learner program must see no
   * real network device and no route. Returns null if everything is fine, otherwise the reason.
   */
  String checkNetworkIsolation() {
    if (!config.isolateNetwork()) return null;
    try {
      var command = new ArrayList<>(ISOLATE);
      command.addAll(List.of("sh", "-c",
          "cat /proc/net/dev; echo @@; tail -n +2 /proc/net/route; echo @@; cat /proc/net/ipv6_route"));
      Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
      String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
      if (!process.waitFor(10, TimeUnit.SECONDS)) {
        process.destroyForcibly();
        return "unshare did not finish";
      }
      if (process.exitValue() != 0) return "unshare failed: " + output.strip();
      String[] parts = output.split("@@\n?", -1);
      if (parts.length != 3) return "unexpected output: " + output.strip();
      List<String> devices = parts[0].lines()
          .filter(line -> line.contains(":"))
          .map(line -> line.substring(0, line.indexOf(':')).strip())
          .filter(name -> !FALLBACK_DEVICES.contains(name))
          .toList();
      if (!devices.isEmpty()) return "network devices visible in the sandbox: " + devices;
      // The interface is the first column of /proc/net/route and the last of /proc/net/ipv6_route. Routes on loopback
      // (a fresh namespace has IPv6 "unreachable" entries there) can never leave the machine.
      List<String> routes = Stream.concat(
              parts[1].lines().filter(line -> !line.isBlank() && !line.strip().split("\\s+")[0].equals("lo")),
              parts[2].lines().filter(line -> !line.isBlank() && !line.strip().endsWith(" lo")))
          .toList();
      return routes.isEmpty() ? null : "routes exist in the sandbox: " + routes;
    } catch (IOException | InterruptedException e) {
      return "unshare could not be started: " + e.getMessage();
    }
  }

  private Map<String, Object> run(Path dir, Path out, Path tmp, Request request) throws IOException, InterruptedException {
    List<String> command = new ArrayList<>(config.isolateNetwork() ? ISOLATE : List.of());
    command.addAll(List.of(
        javaBin,
        "-Xmx" + config.runMemoryMb() + "m",
        "-Xss1m",
        "-XX:+UseSerialGC",
        "-XX:TieredStopAtLevel=1",
        "-XX:ActiveProcessorCount=1",
        "-XX:-UsePerfData",
        "-Xshare:auto",
        "-Dfile.encoding=UTF-8",
        "-Dstdout.encoding=UTF-8",
        "-Dstderr.encoding=UTF-8",
        "-Djava.io.tmpdir=" + tmp,
        "-cp", out.toString(),
        request.mainClass()));
    ProcessBuilder builder = new ProcessBuilder(command).directory(tmp.toFile());
    Map<String, String> env = builder.environment();
    env.clear();
    env.put("LANG", "C.UTF-8");
    env.put("HOME", tmp.toString());
    env.put("PATH", "/usr/bin:/bin");

    long start = System.nanoTime();
    Process process = builder.start();
    var stdout = new CappedReader(process.getInputStream(), config.maxOutputBytes());
    var stderr = new CappedReader(process.getErrorStream(), config.maxOutputBytes());
    Thread.ofVirtual().start(stdout);
    Thread.ofVirtual().start(stderr);
    Thread.ofVirtual().start(() -> writeStdin(process.getOutputStream(), request.stdin()));

    boolean finished = process.waitFor(config.runTimeoutMs(), TimeUnit.MILLISECONDS);
    if (!finished) {
      process.descendants().forEach(ProcessHandle::destroyForcibly);
      process.destroyForcibly();
      process.waitFor(2, TimeUnit.SECONDS);
    }
    long durationMs = (System.nanoTime() - start) / 1_000_000;
    stdout.await();
    stderr.await();

    Map<String, Object> result = new LinkedHashMap<>();
    result.put("stdout", stdout.text());
    result.put("stderr", stderr.text());
    result.put("exitCode", finished ? process.exitValue() : null);
    result.put("timedOut", !finished);
    result.put("truncated", stdout.truncated() || stderr.truncated());
    result.put("durationMs", durationMs);
    return result;
  }

  private static void writeStdin(OutputStream in, String stdin) {
    try (in) {
      if (stdin != null && !stdin.isEmpty()) in.write(stdin.getBytes(StandardCharsets.UTF_8));
    } catch (IOException ignored) {
      // The program ended or doesn't read its input – that's fine.
    }
  }

  private static void deleteRecursively(Path dir) {
    try (Stream<Path> walk = Files.walk(dir)) {
      walk.sorted(Comparator.reverseOrder()).forEach(p -> {
        try {
          Files.deleteIfExists(p);
        } catch (IOException e) {
          throw new UncheckedIOException(e);
        }
      });
    } catch (IOException | UncheckedIOException e) {
      System.err.println("Could not delete " + dir + ": " + e);
    }
  }

  /** Reads a stream to the end but keeps only the first `limit` bytes. */
  private static final class CappedReader implements Runnable {
    private final InputStream in;
    private final int limit;
    private final java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
    private final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
    private volatile boolean truncated;

    CappedReader(InputStream in, int limit) {
      this.in = in;
      this.limit = limit;
    }

    @Override
    public void run() {
      byte[] chunk = new byte[8192];
      try (in) {
        int n;
        while ((n = in.read(chunk)) != -1) {
          int keep = Math.min(n, limit - buffer.size());
          if (keep > 0) buffer.write(chunk, 0, keep);
          if (keep < n) truncated = true;
        }
      } catch (IOException ignored) {
        // Stream closed because the process was killed.
      } finally {
        done.countDown();
      }
    }

    void await() throws InterruptedException {
      done.await(2, TimeUnit.SECONDS);
    }

    boolean truncated() {
      return truncated;
    }

    String text() {
      synchronized (buffer) {
        return buffer.toString(StandardCharsets.UTF_8);
      }
    }
  }
}
