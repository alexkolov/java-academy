import java.util.List;
import java.util.Map;

final class Checks {
    private static final String PORTAL = "https://portal.example-insurance.de";

    private static CorsPolicy portalPolicy(boolean credentials) {
        return new CorsPolicy(List.of(PORTAL), List.of("GET", "POST", "PUT", "DELETE"),
                List.of("Content-Type", "X-Correlation-Id"), credentials, 3600);
    }

    static void define(CheckKit t) {
        t.check("simple-or-preflight", () -> {
            t.expectEquals(false, CorsPolicy.needsPreflight("GET", null, List.of()), "needsPreflight(GET, no body, no headers)");
            t.expectEquals(false, CorsPolicy.needsPreflight("POST", "application/x-www-form-urlencoded", List.of()),
                    "needsPreflight(POST, form data) – a classic HTML form post is a simple request");
            t.expectEquals(false, CorsPolicy.needsPreflight("POST", "Text/Plain; charset=UTF-8", List.of("Accept-Language")),
                    "needsPreflight(POST, \"Text/Plain; charset=UTF-8\", [Accept-Language]) – ignore parameters and case");
            t.expectEquals(true, CorsPolicy.needsPreflight("POST", "application/json", List.of()),
                    "needsPreflight(POST, application/json) – JSON is not a simple content type");
            t.expectEquals(true, CorsPolicy.needsPreflight("PUT", null, List.of()),
                    "needsPreflight(PUT) – only GET, HEAD and POST can be simple");
            t.expectEquals(true, CorsPolicy.needsPreflight("DELETE", null, List.of()), "needsPreflight(DELETE)");
            t.expectEquals(true, CorsPolicy.needsPreflight("GET", null, List.of("Authorization")),
                    "needsPreflight(GET, [Authorization]) – a bearer token header triggers a preflight");
        });
        t.check("allows-exact-origin", () -> {
            Map<String, String> headers = portalPolicy(false).preflight(PORTAL, "PUT", List.of("content-type", "x-correlation-id"));
            t.expect(!headers.isEmpty(),
                    "A preflight from " + PORTAL + " for PUT with content-type and x-correlation-id should be allowed – got an empty map.");
            t.expectEquals(PORTAL, headers.get("Access-Control-Allow-Origin"), "Access-Control-Allow-Origin");
            t.expectEquals("GET, POST, PUT, DELETE", headers.get("Access-Control-Allow-Methods"), "Access-Control-Allow-Methods");
            t.expectEquals("content-type, x-correlation-id", headers.get("Access-Control-Allow-Headers"),
                    "Access-Control-Allow-Headers (the requested headers – compare them case-insensitively with the allowed ones)");
            t.expectEquals("3600", headers.get("Access-Control-Max-Age"), "Access-Control-Max-Age");
            t.expect(!portalPolicy(false).preflight(PORTAL, "GET", List.of()).containsKey("Access-Control-Allow-Headers"),
                    "Leave out Access-Control-Allow-Headers when no headers were requested.");
        });
        t.check("rejects-other-origins", () -> {
            CorsPolicy policy = portalPolicy(false);
            for (String origin : List.of("https://evil.example", "http://portal.example-insurance.de",
                    "https://portal.example-insurance.de:8443", "https://portal.example-insurance.de.evil.example", "null")) {
                t.expect(policy.preflight(origin, "GET", List.of()).isEmpty(),
                        "Origin " + origin + " must be rejected (empty map) – compare origins exactly, not with contains or startsWith.");
            }
            t.expect(policy.preflight(null, "GET", List.of()).isEmpty(), "A request without an Origin header (null) must be rejected.");
        });
        t.check("methods-and-headers", () -> {
            CorsPolicy policy = new CorsPolicy(List.of(PORTAL), List.of("GET", "POST"), List.of("Content-Type"), false, 600);
            t.expect(policy.preflight(PORTAL, "DELETE", List.of()).isEmpty(),
                    "DELETE is not in allowedMethods – the preflight must be rejected.");
            t.expect(policy.preflight(PORTAL, "POST", List.of("content-type", "x-debug")).isEmpty(),
                    "The header x-debug is not allowed – the preflight must be rejected.");
            t.expect(!policy.preflight(PORTAL, "POST", List.of("CONTENT-TYPE")).isEmpty(),
                    "CONTENT-TYPE matches the allowed header Content-Type – header names are case-insensitive.");
            CorsPolicy anyHeader = new CorsPolicy(List.of(PORTAL), List.of("GET"), List.of("*"), false, 600);
            t.expect(!anyHeader.preflight(PORTAL, "GET", List.of("x-anything")).isEmpty(),
                    "allowedHeaders [\"*\"] allows any requested header.");
        });
        t.check("credentials", () -> {
            Map<String, String> withCookies = portalPolicy(true).preflight(PORTAL, "POST", List.of("content-type"));
            t.expectEquals("true", withCookies.get("Access-Control-Allow-Credentials"),
                    "Access-Control-Allow-Credentials with allowCredentials=true");
            Map<String, String> withoutCookies = portalPolicy(false).preflight(PORTAL, "POST", List.of("content-type"));
            t.expect(!withoutCookies.isEmpty() && !withoutCookies.containsKey("Access-Control-Allow-Credentials"),
                    "Leave out Access-Control-Allow-Credentials when allowCredentials is false.");

            CorsPolicy publicApi = new CorsPolicy(List.of("*"), List.of("GET"), List.of(), false, 600);
            t.expectEquals("*", publicApi.preflight("https://any.example", "GET", List.of()).get("Access-Control-Allow-Origin"),
                    "Access-Control-Allow-Origin for allowedOrigins [\"*\"] without credentials");
            boolean rejected;
            try {
                new CorsPolicy(List.of("*"), List.of("GET"), List.of(), true, 600);
                rejected = false;
            } catch (IllegalArgumentException expected) {
                rejected = true;
            }
            t.expect(rejected, "new CorsPolicy([\"*\"], …, allowCredentials=true, …) should throw an IllegalArgumentException – "
                    + "\"*\" together with credentials would let every website use the logged-in user's cookies.");
        });
    }
}
