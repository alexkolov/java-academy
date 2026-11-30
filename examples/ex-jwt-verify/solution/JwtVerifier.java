import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Verifies HS256-signed JWTs – a tiny version of what a resource server does on every request. */
final class JwtVerifier {
    private final byte[] secret;

    JwtVerifier(byte[] secret) {
        this.secret = secret;
    }

    /**
     * Returns the subject ("sub") of a valid token.
     * Throws a JwtException if the token is malformed, the signature is wrong or it has expired.
     */
    String verify(String token, long nowEpochSeconds) {
        String[] parts = token.split("\\.", -1);
        if (parts.length != 3) {
            throw new JwtException("Malformed token");
        }
        byte[] expected = sign(parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8);
        byte[] actual = parts[2].getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, actual)) {
            throw new JwtException("Invalid signature");
        }
        String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        long exp = Long.parseLong(claim(payload, "exp"));
        if (exp <= nowEpochSeconds) {
            throw new JwtException("Token expired");
        }
        return claim(payload, "sub");
    }

    /** The Base64-URL-encoded HMAC-SHA256 signature of the given text (no padding). */
    String sign(String headerAndPayload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            byte[] signature = mac.doFinal(headerAndPayload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** Reads a simple claim from flat JSON: a string ("sub":"ada") or a number ("exp":1893456000). */
    static String claim(String json, String name) {
        Matcher m = Pattern.compile("\"" + name + "\"\\s*:\\s*(\"([^\"]*)\"|(-?\\d+))").matcher(json);
        if (!m.find()) {
            throw new JwtException("Claim " + name + " missing");
        }
        return m.group(2) != null ? m.group(2) : m.group(3);
    }
}

/** Thrown for every invalid token – the resource server would answer 401 Unauthorized. */
final class JwtException extends RuntimeException {
    JwtException(String message) {
        super(message);
    }
}
