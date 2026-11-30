// How Spring Boot combines application.yaml with profile-specific files – simulated with maps.
// Base file first, then one file per active profile; later profiles override earlier ones.

final Map<String, String> application = Map.of(
        "server.port", "8080",
        "spring.datasource.url", "jdbc:h2:mem:claims",
        "logging.level.root", "INFO",
        "feature.instant-payout", "false");

final Map<String, Map<String, String>> profileFiles = Map.of(
        "local", Map.of(
                "logging.level.root", "DEBUG",
                "feature.instant-payout", "true"),
        "test", Map.of(
                "spring.datasource.url", "jdbc:postgresql://db.test.internal:5432/claims"),
        "prod", Map.of(
                "spring.datasource.url", "jdbc:postgresql://db.prod.internal:5432/claims",
                "logging.level.root", "WARN"),
        "audit", Map.of(
                "logging.level.root", "INFO"));

void main() {
    show("local");
    show("prod");
    show("prod,audit");                         // try "audit,prod" – the order matters
}

void show(String activeProfiles) {
    Map<String, String> effective = new TreeMap<>(application);
    for (String profile : activeProfiles.split(",")) {
        effective.putAll(profileFiles.getOrDefault(profile.trim(), Map.of()));
    }
    IO.println("spring.profiles.active=" + activeProfiles);
    effective.forEach((key, value) -> IO.println("  " + key + " = " + value));
}
