// How (not) to store passwords – with nothing but the JDK.

String sha256(String password) throws Exception {
    byte[] hash = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
    return HexFormat.of().formatHex(hash);
}

String pbkdf2(String password, byte[] salt, int iterations) throws Exception {
    var spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
    byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
    return HexFormat.of().formatHex(hash);
}

byte[] randomSalt() {
    byte[] salt = new byte[16];
    new SecureRandom().nextBytes(salt);
    return salt;
}

void main() throws Exception {
    IO.println("1) Plain SHA-256 – same password, same hash:");
    IO.println("   Ada:   " + sha256("Sommer2026!"));
    IO.println("   Linus: " + sha256("Sommer2026!"));
    IO.println("   -> identical hashes reveal identical passwords, and fast hashes can be");
    IO.println("      tried billions of times per second on a GPU.");

    IO.println();
    IO.println("2) PBKDF2 with a random salt per user and many iterations:");
    int iterations = 20_000;   // demo value – OWASP recommends 600,000 for PBKDF2-HMAC-SHA256
    long start = System.nanoTime();
    IO.println("   Ada:   " + pbkdf2("Sommer2026!", randomSalt(), iterations));
    long millis = (System.nanoTime() - start) / 1_000_000;
    IO.println("   Linus: " + pbkdf2("Sommer2026!", randomSalt(), iterations));
    IO.println("   -> different hashes despite the same password; one hash took about " + millis + " ms.");
    IO.println("      Slow on purpose: an attacker has to pay that cost for every guess.");
}
