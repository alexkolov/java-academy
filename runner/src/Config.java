import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** Runner settings from environment variables (see runner/README.md). */
record Config(
    int port,
    Path workDir,
    int javaRelease,
    int maxConcurrent,
    long queueWaitMs,
    long compileTimeoutMs,
    long runTimeoutMs,
    int runMemoryMb,
    int maxOutputBytes,
    int maxRequestBytes,
    int maxFiles,
    int rateLimitPerMinute,
    boolean trustProxy,
    int proxyHops,
    boolean isolateNetwork,
    Set<String> allowedOrigins,
    String supabaseUrl,
    String supabaseKey,
    String apiToken) {

  static Config fromEnv() throws java.io.IOException {
    Path workDir = Path.of(env("WORK_DIR", System.getProperty("java.io.tmpdir") + "/java-academy-runs"));
    Files.createDirectories(workDir);
    return new Config(
        intEnv("PORT", 8080),
        workDir,
        intEnv("JAVA_RELEASE", Runtime.version().feature()),
        intEnv("MAX_CONCURRENT", Math.max(1, Runtime.getRuntime().availableProcessors())),
        intEnv("QUEUE_WAIT_MS", 10_000),
        intEnv("COMPILE_TIMEOUT_MS", 15_000),
        intEnv("RUN_TIMEOUT_MS", 10_000),
        intEnv("RUN_MEMORY_MB", 128),
        intEnv("MAX_OUTPUT_BYTES", 64 * 1024),
        intEnv("MAX_REQUEST_BYTES", 512 * 1024),
        intEnv("MAX_FILES", 40),
        intEnv("RATE_LIMIT_PER_MINUTE", 60),
        Boolean.parseBoolean(env("TRUST_PROXY", "false")),
        Math.max(1, intEnv("PROXY_HOPS", 1)),
        networkIsolation(env("NETWORK_ISOLATION", "none")),
        Arrays.stream(env("ALLOWED_ORIGINS", "").split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toUnmodifiableSet()),
        optionalEnv("SUPABASE_URL"),
        requiredWith("SUPABASE_KEY", "SUPABASE_URL"),
        optionalEnv("RUNNER_API_TOKEN"));
  }

  private static String optionalEnv(String name) {
    String value = System.getenv(name);
    return value == null || value.isBlank() ? null : value.trim();
  }

  /** A setting that must be present when another one is set. */
  private static String requiredWith(String name, String other) {
    String value = optionalEnv(name);
    if (value == null && optionalEnv(other) != null) throw new IllegalArgumentException(name + " is required when " + other + " is set");
    return value;
  }

  /** "none": the environment blocks the network (Docker internal network); "unshare": each run gets its own empty one. */
  private static boolean networkIsolation(String value) {
    return switch (value) {
      case "none" -> false;
      case "unshare" -> true;
      default -> throw new IllegalArgumentException("NETWORK_ISOLATION must be \"none\" or \"unshare\", not " + value);
    };
  }

  private static String env(String name, String fallback) {
    String value = System.getenv(name);
    return value == null || value.isBlank() ? fallback : value;
  }

  private static int intEnv(String name, int fallback) {
    return Integer.parseInt(env(name, String.valueOf(fallback)));
  }
}
