import java.util.List;

public class Main {
    public static void main(String[] args) {
        var policy = new CorsPolicy(
                List.of("https://portal.example-insurance.de"),
                List.of("GET", "POST", "PUT", "DELETE"),
                List.of("Content-Type", "X-Correlation-Id"),
                true, 3600);

        System.out.println("GET without extra headers needs a preflight: "
                + CorsPolicy.needsPreflight("GET", null, List.of()));
        System.out.println("POST with JSON needs a preflight: "
                + CorsPolicy.needsPreflight("POST", "application/json", List.of()));

        System.out.println("Preflight from the portal: "
                + policy.preflight("https://portal.example-insurance.de", "PUT", List.of("content-type")));
        System.out.println("Preflight from another site: "
                + policy.preflight("https://evil.example", "PUT", List.of("content-type")));
    }
}
