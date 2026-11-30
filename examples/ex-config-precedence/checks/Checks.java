import java.util.List;
import java.util.Map;
import java.util.Optional;

final class Checks {
    private static final Map<String, String> APP = Map.of(
            "server.port", "8080",
            "logging.level.root", "INFO",
            "spring.datasource.url", "jdbc:h2:mem:policies");
    private static final Map<String, Map<String, String>> PROFILES = Map.of(
            "prod", Map.of("logging.level.root", "WARN", "spring.datasource.url", "jdbc:postgresql://prod/policies"),
            "audit", Map.of("logging.level.root", "TRACE"));

    static void define(CheckKit t) {
        t.check("env-name", () -> {
            t.expectEquals("SPRING_DATASOURCE_URL", ConfigResolver.envName("spring.datasource.url"), "envName(\"spring.datasource.url\")");
            t.expectEquals("FEATURE_INSTANTPAYOUT", ConfigResolver.envName("feature.instant-payout"), "envName(\"feature.instant-payout\")");
        });
        t.check("active-profiles", () -> {
            t.expectEquals(List.of(), resolver(Map.of(), Map.of()).activeProfiles(), "activeProfiles() when nothing sets a profile");
            t.expectEquals(List.of("prod", "audit"),
                    resolver(Map.of("SPRING_PROFILES_ACTIVE", " prod, audit ,"), Map.of()).activeProfiles(),
                    "activeProfiles() with SPRING_PROFILES_ACTIVE=\" prod, audit ,\"");
            t.expectEquals(List.of("local"),
                    resolver(Map.of("SPRING_PROFILES_ACTIVE", "prod"), Map.of("spring.profiles.active", "local")).activeProfiles(),
                    "activeProfiles() – the command line wins over the environment");
        });
        t.check("precedence", () -> {
            ConfigResolver plain = resolver(Map.of(), Map.of());
            t.expectEquals(Optional.of("8080"), plain.get("server.port"), "server.port from the application file");
            t.expectEquals(Optional.empty(), plain.get("feature.x"), "a key no source defines");
            ConfigResolver withEnv = resolver(Map.of("SPRING_PROFILES_ACTIVE", "prod", "SERVER_PORT", "9090"), Map.of());
            t.expectEquals(Optional.of("9090"), withEnv.get("server.port"), "server.port with SERVER_PORT=9090 in the environment");
            t.expectEquals(Optional.of("WARN"), withEnv.get("logging.level.root"), "logging.level.root with profile prod");
            ConfigResolver withArgs = resolver(Map.of("SERVER_PORT", "9090"), Map.of("server.port", "7070"));
            t.expectEquals(Optional.of("7070"), withArgs.get("server.port"), "server.port – the command line wins over the environment");
        });
        t.check("profile-order", () -> {
            t.expectEquals(Optional.of("TRACE"), resolver(Map.of("SPRING_PROFILES_ACTIVE", "prod,audit"), Map.of()).get("logging.level.root"),
                    "logging.level.root with profiles prod,audit (the later profile wins)");
            t.expectEquals(Optional.of("WARN"), resolver(Map.of("SPRING_PROFILES_ACTIVE", "audit,prod"), Map.of()).get("logging.level.root"),
                    "logging.level.root with profiles audit,prod");
            t.expectEquals(Optional.of("jdbc:postgresql://prod/policies"),
                    resolver(Map.of("SPRING_PROFILES_ACTIVE", "prod,audit"), Map.of()).get("spring.datasource.url"),
                    "spring.datasource.url with profiles prod,audit (audit doesn't define it)");
        });
    }

    private static ConfigResolver resolver(Map<String, String> env, Map<String, String> commandLine) {
        return new ConfigResolver(APP, PROFILES, env, commandLine);
    }
}
