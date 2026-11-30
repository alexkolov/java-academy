// Build, read and tamper with a JWT (HS256) – using only the JDK.

final Base64.Encoder base64Url = Base64.getUrlEncoder().withoutPadding();
final Base64.Decoder base64UrlDecoder = Base64.getUrlDecoder();
final byte[] secret = "demo-secret-at-least-32-bytes-long!!".getBytes(StandardCharsets.UTF_8);

String encode(String json) {
    return base64Url.encodeToString(json.getBytes(StandardCharsets.UTF_8));
}

String sign(String headerAndPayload) throws Exception {
    Mac mac = Mac.getInstance("HmacSHA256");
    mac.init(new SecretKeySpec(secret, "HmacSHA256"));
    return base64Url.encodeToString(mac.doFinal(headerAndPayload.getBytes(StandardCharsets.UTF_8)));
}

boolean verify(String token) throws Exception {
    String[] parts = token.split("\\.");
    byte[] expected = sign(parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8);
    return MessageDigest.isEqual(expected, parts[2].getBytes(StandardCharsets.UTF_8));
}

void main() throws Exception {
    String header = encode("""
            {"alg":"HS256","typ":"JWT"}""");
    String payload = encode("""
            {"sub":"ada","roles":["CLERK"],"exp":1893456000}""");
    String token = header + "." + payload + "." + sign(header + "." + payload);

    IO.println("Token (header.payload.signature):");
    IO.println(token);
    IO.println();

    String[] parts = token.split("\\.");
    IO.println("Header:  " + new String(base64UrlDecoder.decode(parts[0]), StandardCharsets.UTF_8));
    IO.println("Payload: " + new String(base64UrlDecoder.decode(parts[1]), StandardCharsets.UTF_8));
    IO.println("-> Anyone can read it: Base64 is an encoding, not encryption.");
    IO.println();
    IO.println("Signature valid? " + verify(token));

    // An attacker gives themselves the ADMIN role – but can't compute a new signature.
    String forgedPayload = encode("""
            {"sub":"ada","roles":["ADMIN"],"exp":1893456000}""");
    String forged = parts[0] + "." + forgedPayload + "." + parts[2];
    IO.println("Forged token valid? " + verify(forged));
}
