import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Who may run code. Without SUPABASE_URL everyone may (local development, CI). With it, a request needs
 * {@code Authorization: Bearer <token>} with either
 * <ul>
 *   <li>the access token of an approved account – checked by calling the database function {@code has_access()} through
 *       Supabase's Data API with that token (Supabase verifies the token, row level security does the rest), or</li>
 *   <li>the static RUNNER_API_TOKEN, for the deploy pipeline's smoke test and scripts/verify-examples.mjs.</li>
 * </ul>
 * Approvals are cached for a few minutes per token, so revoking access takes effect after at most that long.
 * Fails closed: if Supabase can't be asked, nobody gets in.
 */
final class Access {
  enum Result { ALLOWED, SIGN_IN, NOT_APPROVED, UNAVAILABLE }

  private static final long CACHE_MS = Duration.ofMinutes(5).toMillis();

  private final URI checkUri;
  private final String apiKey;
  private final byte[] apiToken;
  private final HttpClient http;
  /** SHA-256 of an approved token → until when the approval is trusted. */
  private final Map<String, Long> approvedUntil = new ConcurrentHashMap<>();

  Access(Config config) {
    this.checkUri = config.supabaseUrl() == null ? null : URI.create(config.supabaseUrl().replaceAll("/+$", "") + "/rest/v1/rpc/has_access");
    this.apiKey = config.supabaseKey();
    this.apiToken = config.apiToken() == null ? null : config.apiToken().getBytes(StandardCharsets.UTF_8);
    this.http = checkUri == null ? null : HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    // On a small instance (Render free: 0.1 CPU) the first HTTPS call – DNS, TLS handshake, class loading – can take
    // several seconds. Do it once in the background at startup, so the first learner doesn't pay for it.
    if (http != null) Thread.ofVirtual().start(() -> askSupabase("warm-up"));
  }

  boolean enabled() {
    return checkUri != null || apiToken != null;
  }

  Result check(String authorization) {
    if (!enabled()) return Result.ALLOWED;
    if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) return Result.SIGN_IN;
    String token = authorization.substring(7).trim();
    if (token.isEmpty() || token.length() > 8192) return Result.SIGN_IN;
    if (apiToken != null && MessageDigest.isEqual(apiToken, token.getBytes(StandardCharsets.UTF_8))) return Result.ALLOWED;
    if (checkUri == null) return Result.SIGN_IN;

    String key = sha256(token);
    long now = System.currentTimeMillis();
    Long until = approvedUntil.get(key);
    if (until != null && until > now) return Result.ALLOWED;

    Result result = askSupabase(token);
    if (result == Result.ALLOWED) {
      if (approvedUntil.size() > 10_000) approvedUntil.clear();
      approvedUntil.put(key, now + CACHE_MS);
    }
    return result;
  }

  /** Asks Supabase; a network error or timeout is retried once (a slow first connection is common after idling). */
  private Result askSupabase(String token) {
    Result result = askSupabaseOnce(token);
    return result == Result.UNAVAILABLE && !Thread.currentThread().isInterrupted() ? askSupabaseOnce(token) : result;
  }

  private Result askSupabaseOnce(String token) {
    HttpRequest request = HttpRequest.newBuilder(checkUri)
        .timeout(Duration.ofSeconds(10))
        .header("apikey", apiKey)
        .header("Authorization", "Bearer " + token)
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString("{}"))
        .build();
    try {
      HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
      int status = response.statusCode();
      if (status == 200) return "true".equals(response.body().trim()) ? Result.ALLOWED : Result.NOT_APPROVED;
      // Invalid or expired token (PostgREST answers 401, or 403 for an anonymous role without the grant).
      if (status == 401 || status == 403) return Result.SIGN_IN;
      System.err.println("Access check failed: HTTP " + status + " " + response.body());
      return Result.UNAVAILABLE;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return Result.UNAVAILABLE;
    } catch (Exception e) {
      System.err.println("Access check failed: " + e);
      return Result.UNAVAILABLE;
    }
  }

  private static String sha256(String text) {
    try {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }
}
