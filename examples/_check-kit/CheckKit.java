import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

/**
 * Java Academy exercise checker – learners never see or edit this file.
 * An exercise's checks/Checks.java registers checks with {@link #check}; {@link CheckRunner} runs
 * them and prints one "@@CHECK {json}" line per result, which the course page turns into the checklist.
 */
public final class CheckKit {
  /** A check body; throw (e.g. via the expect… methods) to fail it. */
  @FunctionalInterface
  public interface Body {
    void run() throws Throwable;
  }

  /** Thrown by the expect… methods – its message is shown to the learner. */
  public static final class CheckFailed extends RuntimeException {
    public CheckFailed(String message) {
      super(message);
    }
  }

  private record Check(String id, Body body, long timeoutMs) {}

  private static final String MARKER = "@@CHECK ";
  private final List<Check> checks = new ArrayList<>();
  private final PrintStream realOut = System.out;
  private final InputStream realIn = System.in;

  // ---- defining checks ------------------------------------------------------------------------

  /** Registers a check. The id must match a label in the lesson's frontmatter. */
  public void check(String id, Body body) {
    check(id, 3000, body);
  }

  /** Registers a check with its own time limit (endless loops fail instead of hanging). */
  public void check(String id, long timeoutMs, Body body) {
    checks.add(new Check(id, body, timeoutMs));
  }

  // ---- running the learner's code -------------------------------------------------------------

  /** Runs Main's main method and returns everything it printed. */
  public String runMain() throws Throwable {
    return runMain("Main", "");
  }

  /** Runs Main's main method with the given text as System.in. Note: IO.readln caches its reader on first use, so
   *  within one check run it may not see this input – let exercises take input as a parameter instead. */
  public String runMain(String stdin) throws Throwable {
    return runMain("Main", stdin);
  }

  /**
   * Runs the main method of a class like the java launcher does (Java 25 rules): static or instance,
   * with or without String[] args. Returns the captured output with \n line endings.
   */
  public String runMain(String className, String stdin) throws Throwable {
    Class<?> type = findClass(className);
    Method main = findMain(type);
    return captureOutput(stdin, () -> {
      Object target = Modifier.isStatic(main.getModifiers()) ? null : newInstance(type);
      Object[] args = main.getParameterCount() == 1 ? new Object[] {new String[0]} : new Object[0];
      invoke(main, target, args);
    });
  }

  /** Runs any code and returns what it printed to System.out (IO.println included). */
  public String captureOutput(String stdin, Body body) throws Throwable {
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    PrintStream capture = new PrintStream(buffer, true, StandardCharsets.UTF_8);
    System.setOut(capture);
    System.setIn(new ByteArrayInputStream((stdin == null ? "" : stdin).getBytes(StandardCharsets.UTF_8)));
    try {
      body.run();
    } finally {
      capture.flush();
      System.setOut(realOut);
      System.setIn(realIn);
    }
    return buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
  }

  /** Calls a method (static or instance) of the class Main – handy for compact source files. */
  public Object call(String method, Object... args) throws Throwable {
    return callOn("Main", method, args);
  }

  /** Calls a method by name on a class; instance methods get a fresh object (no-arg constructor). */
  public Object callOn(String className, String method, Object... args) throws Throwable {
    Class<?> type = findClass(className);
    Method m = findMethod(type, method, args);
    Object target = Modifier.isStatic(m.getModifiers()) ? null : newInstance(type);
    return invoke(m, target, args);
  }

  /** Loads a class of the learner's code; fails the check with a clear message if it doesn't exist. */
  public Class<?> findClass(String name) {
    try {
      return Class.forName(name);
    } catch (ClassNotFoundException | LinkageError e) {
      throw new CheckFailed("Class " + name + " not found – did you rename it?");
    }
  }

  // ---- expectations ---------------------------------------------------------------------------

  public void expect(boolean condition, String message) {
    if (!condition) throw new CheckFailed(message);
  }

  public void expectEquals(Object expected, Object actual, String what) {
    if (!Objects.equals(normalize(expected), normalize(actual))) {
      throw new CheckFailed(what + ": expected " + show(expected) + " but got " + show(actual));
    }
  }

  public void expectContains(String text, String part, String what) {
    if (text == null || !text.contains(part)) throw new CheckFailed(what + " should contain " + show(part) + " but was " + show(text));
  }

  /** Compares printed output line by line, ignoring trailing spaces and a final newline. */
  public void expectOutput(String expected, String actual) {
    List<String> want = lines(expected);
    List<String> got = lines(actual);
    for (int i = 0; i < Math.max(want.size(), got.size()); i++) {
      String w = i < want.size() ? want.get(i) : null;
      String g = i < got.size() ? got.get(i) : null;
      if (!Objects.equals(w, g)) {
        throw new CheckFailed(
            "Line " + (i + 1) + ": expected " + (w == null ? "no more output" : show(w)) + " but got " + (g == null ? "nothing" : show(g)));
      }
    }
  }

  /** Output split into lines, trailing spaces and empty last lines removed. */
  public List<String> lines(String output) {
    List<String> result = Arrays.stream(output.replace("\r\n", "\n").split("\n", -1)).map(String::stripTrailing).collect(Collectors.toCollection(ArrayList::new));
    while (!result.isEmpty() && result.getLast().isEmpty()) result.removeLast();
    return result;
  }

  public void fail(String message) {
    throw new CheckFailed(message);
  }

  // ---- runner ---------------------------------------------------------------------------------

  void runAll() {
    for (Check check : checks) {
      String message = null;
      FutureTask<Void> task = new FutureTask<>(() -> {
        try {
          check.body().run();
        } catch (Exception | Error e) {
          throw e;
        } catch (Throwable t) {
          throw new RuntimeException(t);
        }
        return null;
      });
      Thread thread = new Thread(task, "check-" + check.id());
      thread.setDaemon(true);
      thread.start();
      try {
        task.get(check.timeoutMs(), TimeUnit.MILLISECONDS);
      } catch (TimeoutException e) {
        thread.interrupt();
        message = "Took longer than " + check.timeoutMs() / 1000.0 + " s – is there an endless loop, or is it waiting for input?";
      } catch (ExecutionException e) {
        message = describe(e.getCause());
      } catch (InterruptedException e) {
        message = "Interrupted.";
      } finally {
        System.setOut(realOut);
        System.setIn(realIn);
      }
      report(check.id(), message == null, message);
    }
  }

  void reportAllFailed(String message) {
    for (Check check : checks) report(check.id(), false, message);
  }

  private void report(String id, boolean passed, String message) {
    StringBuilder json = new StringBuilder("{\"id\":");
    quote(id, json);
    json.append(",\"passed\":").append(passed);
    if (message != null) {
      json.append(",\"message\":");
      quote(message.length() > 500 ? message.substring(0, 500) + "…" : message, json);
    }
    json.append('}');
    realOut.println(MARKER + json);
    realOut.flush();
  }

  // ---- helpers --------------------------------------------------------------------------------

  private static String describe(Throwable t) {
    if (t instanceof CheckFailed) return t.getMessage();
    if (t instanceof InvocationTargetException ite && ite.getCause() != null) t = ite.getCause();
    String where = Arrays.stream(t.getStackTrace())
        .filter(f -> f.getFileName() != null && !f.getFileName().equals("CheckKit.java") && !f.getFileName().equals("Checks.java") && !f.getClassName().startsWith("java."))
        .findFirst()
        .map(f -> " (" + f.getFileName() + ":" + f.getLineNumber() + ")")
        .orElse("");
    return "Your code threw " + t.getClass().getSimpleName() + (t.getMessage() == null ? "" : ": " + t.getMessage()) + where;
  }

  private static Object invoke(Method method, Object target, Object[] args) throws Throwable {
    try {
      method.setAccessible(true);
      return method.invoke(target, args);
    } catch (InvocationTargetException e) {
      throw e.getCause();
    }
  }

  private static Object newInstance(Class<?> type) throws Throwable {
    try {
      Constructor<?> constructor = type.getDeclaredConstructor();
      constructor.setAccessible(true);
      return constructor.newInstance();
    } catch (NoSuchMethodException e) {
      throw new CheckFailed(type.getSimpleName() + " needs a constructor without parameters for this check.");
    } catch (InvocationTargetException e) {
      throw e.getCause();
    }
  }

  private static Method findMain(Class<?> type) {
    List<Method> mains = Arrays.stream(type.getDeclaredMethods())
        .filter(m -> m.getName().equals("main") && !Modifier.isPrivate(m.getModifiers()) && m.getReturnType() == void.class)
        .filter(m -> m.getParameterCount() == 0 || (m.getParameterCount() == 1 && m.getParameterTypes()[0] == String[].class))
        .toList();
    // Java 25 launch protocol: main(String[]) before main(); static and instance alike.
    return mains.stream().filter(m -> m.getParameterCount() == 1).findFirst()
        .or(() -> mains.stream().findFirst())
        .orElseThrow(() -> new CheckFailed(type.getSimpleName() + " has no main method."));
  }

  private static Method findMethod(Class<?> type, String name, Object[] args) {
    for (Class<?> c = type; c != null; c = c.getSuperclass()) {
      for (Method m : c.getDeclaredMethods()) {
        if (m.getName().equals(name) && accepts(m.getParameterTypes(), args)) return m;
      }
    }
    String types = Arrays.stream(args).map(a -> a == null ? "null" : simpleType(a.getClass())).collect(Collectors.joining(", "));
    throw new CheckFailed("No method " + name + "(" + types + ") found in " + type.getSimpleName() + " – check its name and parameters.");
  }

  private static boolean accepts(Class<?>[] params, Object[] args) {
    if (params.length != args.length) return false;
    for (int i = 0; i < params.length; i++) {
      if (args[i] == null) {
        if (params[i].isPrimitive()) return false;
      } else if (!box(params[i]).isInstance(args[i])) {
        return false;
      }
    }
    return true;
  }

  private static Class<?> box(Class<?> type) {
    if (!type.isPrimitive()) return type;
    return switch (type.getName()) {
      case "int" -> Integer.class;
      case "long" -> Long.class;
      case "double" -> Double.class;
      case "float" -> Float.class;
      case "boolean" -> Boolean.class;
      case "char" -> Character.class;
      case "byte" -> Byte.class;
      case "short" -> Short.class;
      default -> Void.class;
    };
  }

  private static String simpleType(Class<?> type) {
    return switch (type.getSimpleName()) {
      case "Integer" -> "int";
      case "Long" -> "long";
      case "Double" -> "double";
      case "Boolean" -> "boolean";
      case "Character" -> "char";
      default -> type.getSimpleName();
    };
  }

  /** Arrays compare by content; everything else by equals. */
  private static Object normalize(Object value) {
    if (value instanceof Object[] array) return Arrays.asList(array);
    if (value instanceof int[] array) return Arrays.stream(array).boxed().toList();
    if (value instanceof double[] array) return Arrays.stream(array).boxed().toList();
    if (value instanceof long[] array) return Arrays.stream(array).boxed().toList();
    return value;
  }

  private static String show(Object value) {
    Object v = normalize(value);
    if (v instanceof String s) return "\"" + s.replace("\n", "\\n") + "\"";
    if (v instanceof Character c) return "'" + c + "'";
    return String.valueOf(v);
  }

  private static void quote(String s, StringBuilder out) {
    out.append('"');
    for (char c : s.toCharArray()) {
      switch (c) {
        case '"' -> out.append("\\\"");
        case '\\' -> out.append("\\\\");
        case '\n' -> out.append("\\n");
        case '\r' -> out.append("\\r");
        case '\t' -> out.append("\\t");
        default -> {
          if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
          else out.append(c);
        }
      }
    }
    out.append('"');
  }
}
