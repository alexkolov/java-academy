import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Main {
    public static void main(String[] args) {
        var verifier = new JwtVerifier("demo-secret-at-least-32-bytes-long!!".getBytes(StandardCharsets.UTF_8));

        String header = encode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String payload = encode("{\"sub\":\"ada\",\"roles\":[\"CLERK\"],\"exp\":1893456000}");
        String token = header + "." + payload + "." + verifier.sign(header + "." + payload);

        long now = 1_800_000_000L;   // a fixed "now", so the result doesn't depend on the clock
        System.out.println("Token: " + token);
        System.out.println("Subject: " + verifier.verify(token, now));
    }

    static String encode(String json) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }
}
