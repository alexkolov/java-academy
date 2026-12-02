import java.util.List;
import java.util.Map;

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

    CorsPolicy {
        // TODO 4: throw an IllegalArgumentException if allowCredentials is true
        //         and allowedOrigins contains "*" (browsers reject that combination anyway)
        allowedOrigins = List.copyOf(allowedOrigins);
        allowedMethods = List.copyOf(allowedMethods);
        allowedHeaders = List.copyOf(allowedHeaders);
    }

    /**
     * Does the browser send an OPTIONS preflight before this request?
     *
     * @param method      HTTP method, e.g. "GET"
     * @param contentType Content-Type of the body; null if there is no body; may have parameters ("text/plain; charset=UTF-8")
     * @param headers     names of further request headers set by the JavaScript code (not Content-Type)
     */
    static boolean needsPreflight(String method, String contentType, List<String> headers) {
        // TODO 1: no preflight ("simple request") only if ALL of these hold:
        //   - the method is GET, HEAD or POST
        //   - contentType is null or (ignoring parameters after ';', case and spaces) one of
        //     application/x-www-form-urlencoded, multipart/form-data, text/plain
        //   - every header is one of Accept, Accept-Language, Content-Language (case-insensitive)
        return false;
    }

    /**
     * The response headers for a preflight. An empty map means "rejected": the browser then blocks the request.
     *
     * @param origin         value of the Origin header (may be null)
     * @param method         value of Access-Control-Request-Method
     * @param requestHeaders names from Access-Control-Request-Headers (browsers send them in lower case)
     */
    Map<String, String> preflight(String origin, String method, List<String> requestHeaders) {
        // TODO 2: reject (return an empty map) unless
        //   - the origin is exactly one of allowedOrigins (or allowedOrigins contains "*"),
        //   - the method is one of allowedMethods,
        //   - every requested header is in allowedHeaders, compared case-insensitively (or allowedHeaders contains "*")
        // TODO 3: otherwise return these headers:
        //   Access-Control-Allow-Origin       the origin ("*" if any origin is allowed)
        //   Access-Control-Allow-Methods      allowedMethods joined with ", "
        //   Access-Control-Allow-Headers      the requested headers joined with ", " (leave out if none were requested)
        //   Access-Control-Allow-Credentials  "true" (leave out if allowCredentials is false)
        //   Access-Control-Max-Age            maxAgeSeconds as text
        return Map.of();
    }
}
