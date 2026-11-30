// Logging the effective configuration at startup is helpful – leaking secrets into the logs is not.
// Values of keys that look like secrets are masked before they are printed.

final List<String> secretMarkers = List.of("password", "secret", "token", "key", "credentials");

void main() {
    Map<String, String> config = new TreeMap<>(Map.of(
            "spring.datasource.url", "jdbc:postgresql://db.prod.internal:5432/policies",
            "spring.datasource.username", "policy_app",
            "spring.datasource.password", "S3cr3t-from-Vault",
            "payment.api.token", "eyJhbGciOiJSUzI1NiJ9.abc",
            "logging.level.root", "WARN"));

    config.forEach((key, value) -> IO.println(key + " = " + display(key, value)));
}

String display(String key, String value) {
    String lower = key.toLowerCase();
    boolean secret = secretMarkers.stream().anyMatch(lower::contains);
    return secret ? "******" : value;
}
