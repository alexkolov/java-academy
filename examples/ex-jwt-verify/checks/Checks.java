import java.nio.charset.StandardCharsets;
import java.util.Base64;

final class Checks {
    private static final byte[] SECRET = "check-secret-with-enough-bytes-123456".getBytes(StandardCharsets.UTF_8);
    private static final long NOW = 1_800_000_000L;
    private static final String HEADER = encode("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");

    static void define(CheckKit t) {
        t.check("valid", () -> {
            var verifier = new JwtVerifier(SECRET);
            t.expectEquals("ada", verifier.verify(token(verifier, "ada", NOW + 600), NOW), "verify(valid token for ada)");
            t.expectEquals("linus", verifier.verify(token(verifier, "linus", NOW + 1), NOW), "verify(valid token for linus)");
        });
        t.check("malformed", () -> {
            var verifier = new JwtVerifier(SECRET);
            expectRejected(t, verifier, "not-a-token", "a token without dots");
            expectRejected(t, verifier, "a.b", "a token with only 2 parts");
            expectRejected(t, verifier, "a.b.c.d", "a token with 4 parts");
        });
        t.check("signature", () -> {
            var verifier = new JwtVerifier(SECRET);
            String good = token(verifier, "ada", NOW + 600);
            String[] parts = good.split("\\.");
            String forgedPayload = encode("{\"sub\":\"admin\",\"exp\":" + (NOW + 600) + "}");
            expectRejected(t, verifier, parts[0] + "." + forgedPayload + "." + parts[2], "a token with a changed payload");
            var otherKey = new JwtVerifier("a-completely-different-secret-value!!".getBytes(StandardCharsets.UTF_8));
            expectRejected(t, verifier, token(otherKey, "ada", NOW + 600), "a token signed with another key");
        });
        t.check("expired", () -> {
            var verifier = new JwtVerifier(SECRET);
            expectRejected(t, verifier, token(verifier, "ada", NOW - 1), "a token that expired a second ago");
            expectRejected(t, verifier, token(verifier, "ada", NOW), "a token with exp == now");
        });
    }

    private static String token(JwtVerifier signer, String subject, long exp) {
        String payload = encode("{\"sub\":\"" + subject + "\",\"roles\":[\"CLERK\"],\"exp\":" + exp + "}");
        return HEADER + "." + payload + "." + signer.sign(HEADER + "." + payload);
    }

    private static String encode(String json) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    private static void expectRejected(CheckKit t, JwtVerifier verifier, String token, String what) {
        String result;
        try {
            result = verifier.verify(token, NOW);
        } catch (JwtException expected) {
            return;
        } catch (RuntimeException other) {
            t.fail("For " + what + " verify should throw a JwtException, not " + other.getClass().getSimpleName() + ".");
            return;
        }
        t.fail("For " + what + " verify should throw a JwtException but returned \"" + result + "\".");
    }
}
