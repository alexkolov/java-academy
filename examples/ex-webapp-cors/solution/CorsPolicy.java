import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The decision Spring's CorsConfiguration makes for a preflight request – without Spring.
 *
 * @param allowedOrigins   exact origins such as "https://portal.example-insurance.de", or "*" for any origin
 * @param allowedMethods   e.g. GET, POST, PUT, DELETE (upper case)
 * @param allowedHeaders   request headers the browser app may send, e.g. Content-Type, or "*" for any header
 * @param allowCredentials whether cookies may be sent along (Access-Control-Allow-Credentials)
 * @param maxAgeSeconds    how long the browser may cache the preflight answer
 */
record CorsPolicy(List<String> allowedOrigins, List<String> allowedMethods, List<String> allowedHeaders,
                  boolean allowCredentials, long maxAgeSeconds) {

    private static final Set<String> SIMPLE_METHODS = Set.of("GET", "HEAD", "POST");
    private static final Set<String> SIMPLE_CONTENT_TYPES =
            Set.of("application/x-www-form-urlencoded", "multipart/form-data", "text/plain");
    private static final Set<String> SAFELISTED_HEADERS = Set.of("accept", "accept-language", "content-language");

    CorsPolicy {
        if (allowCredentials && allowedOrigins.contains("*")) {
            throw new IllegalArgumentException("allowCredentials=true needs exact origins, not \"*\"");
        }
        allowedOrigins = List.copyOf(allowedOrigins);
        allowedMethods = List.copyOf(allowedMethods);
        allowedHeaders = List.copyOf(allowedHeaders);
    }

    static boolean needsPreflight(String method, String contentType, List<String> headers) {
        if (!SIMPLE_METHODS.contains(method)) {
            return true;
        }
        if (contentType != null) {
            String mediaType = contentType.split(";")[0].trim().toLowerCase(Locale.ROOT);
            if (!SIMPLE_CONTENT_TYPES.contains(mediaType)) {
                return true;
            }
        }
        return headers.stream().anyMatch(header -> !SAFELISTED_HEADERS.contains(header.toLowerCase(Locale.ROOT)));
    }

    Map<String, String> preflight(String origin, String method, List<String> requestHeaders) {
        boolean anyOrigin = allowedOrigins.contains("*");
        boolean originOk = origin != null && (anyOrigin || allowedOrigins.contains(origin));
        boolean methodOk = allowedMethods.contains(method);
        boolean headersOk = allowedHeaders.contains("*") || requestHeaders.stream().allMatch(this::isAllowedHeader);
        if (!originOk || !methodOk || !headersOk) {
            return Map.of();
        }

        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Access-Control-Allow-Origin", anyOrigin ? "*" : origin);
        headers.put("Access-Control-Allow-Methods", String.join(", ", allowedMethods));
        if (!requestHeaders.isEmpty()) {
            headers.put("Access-Control-Allow-Headers", String.join(", ", requestHeaders));
        }
        if (allowCredentials) {
            headers.put("Access-Control-Allow-Credentials", "true");
        }
        headers.put("Access-Control-Max-Age", String.valueOf(maxAgeSeconds));
        return headers;
    }

    private boolean isAllowedHeader(String header) {
        return allowedHeaders.stream().anyMatch(allowed -> allowed.equalsIgnoreCase(header));
    }
}
