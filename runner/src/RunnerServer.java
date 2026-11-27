import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * HTTP front of the Java Academy code runner.
 *
 * <pre>
 * POST /run     {"files":[{"path":"Main.java","content":"…"}], "mainClass":"Main", "stdin":""}
 *            →  {"compile":{"ok":true,"diagnostics":[…],"durationMs":…},
 *                "run":{"stdout":"…","stderr":"…","exitCode":0,"timedOut":false,"truncated":false,"durationMs":…}}
 * GET  /health  {"ok":true,"java":"25…"}
 * </pre>
 * With SUPABASE_URL set, /run needs "Authorization: Bearer <token>" of an approved account (see {@link Access}).
 * <pre>
 * </pre>
 */
public final class RunnerServer {
  private final Config config;
  private final Sandbox sandbox;
  private final Semaphore slots;
  private final Access access;
  /** Why the runner must not run code (network isolation broken), or null. */
  private final String unsafe;
  private final Map<String, Deque<Long>> requestsByClient = new ConcurrentHashMap<>();

  private RunnerServer(Config config) {
    this.config = config;
    this.sandbox = new Sandbox(config);
    this.slots = new Semaphore(config.maxConcurrent(), true);
    this.access = new Access(config);
    this.unsafe = sandbox.checkNetworkIsolation();
  }

  public static void main(String[] args) throws IOException {
    Config config = Config.fromEnv();
    RunnerServer runner = new RunnerServer(config);
    HttpServer server = HttpServer.create(new InetSocketAddress(config.port()), 64);
    server.createContext("/run", runner::handleRun);
    server.createContext("/health", runner::handleHealth);
    server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
    server.start();
    System.out.printf("Java Academy runner listening on :%d (Java %d, %d parallel runs, network isolation: %s, access: %s)%n",
        config.port(), config.javaRelease(), config.maxConcurrent(), config.isolateNetwork() ? "unshare" : "none",
        runner.access.enabled() ? "approved members" : "everyone");
    if (runner.unsafe != null) {
      System.out.println("REFUSING TO RUN CODE – network isolation does not work: " + runner.unsafe);
    }
  }

  private void handleHealth(HttpExchange exchange) throws IOException {
    try (exchange) {
      if (!cors(exchange)) return;
      // Fail closed: a runner whose isolation is broken reports unhealthy, so a deploy of it never goes live.
      if (unsafe != null) {
        send(exchange, 503, Map.of("ok", false, "error", "network isolation does not work: " + unsafe));
        return;
      }
      send(exchange, 200, Map.of("ok", true, "java", Runtime.version().toString(), "release", config.javaRelease(),
          "networkIsolation", config.isolateNetwork() ? "unshare" : "none",
          "access", access.enabled() ? "members" : "open",
          "version", System.getenv().getOrDefault("RUNNER_VERSION", "dev")));
    }
  }

  private void handleRun(HttpExchange exchange) throws IOException {
    try (exchange) {
      if (!cors(exchange)) return;
      if (!"POST".equals(exchange.getRequestMethod())) {
        sendError(exchange, 405, "Use POST.");
        return;
      }
      if (unsafe != null) {
        sendError(exchange, 503, "The runner is not available right now.");
        return;
      }
      if (isRateLimited(clientOf(exchange))) {
        sendError(exchange, 429, "Too many runs – please wait a moment.");
        return;
      }
      switch (access.check(exchange.getRequestHeaders().getFirst("Authorization"))) {
        case ALLOWED -> { }
        case SIGN_IN -> {
          sendError(exchange, 401, "Please sign in to run code.");
          return;
        }
        case NOT_APPROVED -> {
          sendError(exchange, 403, "Your account has not been approved yet.");
          return;
        }
        case UNAVAILABLE -> {
          sendError(exchange, 503, "The runner can't check your account right now – please try again.");
          return;
        }
      }
      Sandbox.Request request;
      try {
        request = parseRequest(readBody(exchange.getRequestBody()));
      } catch (IllegalArgumentException e) {
        sendError(exchange, 400, e.getMessage());
        return;
      }
      if (!slots.tryAcquire(config.queueWaitMs(), TimeUnit.MILLISECONDS)) {
        sendError(exchange, 503, "The runner is busy – please try again.");
        return;
      }
      try {
        send(exchange, 200, sandbox.execute(request));
      } finally {
        slots.release();
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } catch (RuntimeException e) {
      e.printStackTrace();
      try {
        sendError(exchange, 500, "Internal runner error.");
      } catch (IOException ignored) {
        // Response already started.
      }
    }
  }

  private String readBody(InputStream in) throws IOException {
    byte[] body = in.readNBytes(config.maxRequestBytes() + 1);
    if (body.length > config.maxRequestBytes()) throw new IllegalArgumentException("Request too large.");
    return new String(body, StandardCharsets.UTF_8);
  }

  private Sandbox.Request parseRequest(String body) {
    if (!(Json.parse(body) instanceof Map<?, ?> json)) throw new IllegalArgumentException("Expected a JSON object.");
    if (!(json.get("files") instanceof List<?> rawFiles) || rawFiles.isEmpty()) {
      throw new IllegalArgumentException("\"files\" must be a non-empty array.");
    }
    if (rawFiles.size() > config.maxFiles()) throw new IllegalArgumentException("Too many files.");
    List<Sandbox.SourceFile> files = new ArrayList<>();
    for (Object raw : rawFiles) {
      if (!(raw instanceof Map<?, ?> file && file.get("path") instanceof String path && file.get("content") instanceof String content)) {
        throw new IllegalArgumentException("Each file needs \"path\" and \"content\" strings.");
      }
      if (!Sandbox.JAVA_PATH.matcher(path).matches()) throw new IllegalArgumentException("Invalid file path: " + path);
      if (files.stream().anyMatch(f -> f.path().equals(path))) throw new IllegalArgumentException("Duplicate file: " + path);
      files.add(new Sandbox.SourceFile(path, content));
    }
    String mainClass = json.get("mainClass") instanceof String s ? s : null;
    if (mainClass == null && json.get("mainFile") instanceof String mainFile) {
      mainClass = mainFile.replaceFirst("\\.java$", "").replace('/', '.');
    }
    if (mainClass == null || !Sandbox.CLASS_NAME.matcher(mainClass).matches()) {
      throw new IllegalArgumentException("\"mainClass\" (or \"mainFile\") is missing or invalid.");
    }
    String stdin = json.get("stdin") instanceof String s ? s : "";
    return new Sandbox.Request(List.copyOf(files), mainClass, stdin);
  }

  /** Sliding window of one minute per client. */
  private boolean isRateLimited(String client) {
    if (config.rateLimitPerMinute() <= 0) return false;
    long now = System.currentTimeMillis();
    Deque<Long> times = requestsByClient.computeIfAbsent(client, k -> new ArrayDeque<>());
    synchronized (times) {
      while (!times.isEmpty() && now - times.peekFirst() > 60_000) times.pollFirst();
      if (times.size() >= config.rateLimitPerMinute()) return true;
      times.addLast(now);
    }
    if (requestsByClient.size() > 10_000) requestsByClient.clear();
    return false;
  }

  private String clientOf(HttpExchange exchange) {
    String forwarded = exchange.getRequestHeaders().getFirst("X-Forwarded-For");
    if (config.trustProxy() && forwarded != null && !forwarded.isBlank()) {
      // Each proxy appends the address it received the request from, so the client's own entries on the left
      // can be forged. Count PROXY_HOPS trusted proxies from the right instead.
      String[] hops = forwarded.split(",");
      return hops[Math.max(0, hops.length - config.proxyHops())].trim();
    }
    return exchange.getRemoteAddress().getAddress().getHostAddress();
  }

  /** Adds CORS headers for allowed origins; answers preflight requests. Returns false if the exchange is done. */
  private boolean cors(HttpExchange exchange) throws IOException {
    String origin = exchange.getRequestHeaders().getFirst("Origin");
    if (origin != null && (config.allowedOrigins().contains(origin) || config.allowedOrigins().contains("*"))) {
      var headers = exchange.getResponseHeaders();
      headers.set("Access-Control-Allow-Origin", origin);
      headers.set("Vary", "Origin");
      headers.set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
      headers.set("Access-Control-Allow-Headers", "Content-Type, Authorization");
      headers.set("Access-Control-Max-Age", "600");
    }
    if ("OPTIONS".equals(exchange.getRequestMethod())) {
      exchange.sendResponseHeaders(204, -1);
      return false;
    }
    return true;
  }

  private static void sendError(HttpExchange exchange, int status, String message) throws IOException {
    send(exchange, status, Map.of("error", message));
  }

  private static void send(HttpExchange exchange, int status, Object body) throws IOException {
    byte[] bytes = Json.write(body).getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
    exchange.getResponseHeaders().set("Cache-Control", "no-store");
    exchange.sendResponseHeaders(status, bytes.length);
    exchange.getResponseBody().write(bytes);
  }
}
