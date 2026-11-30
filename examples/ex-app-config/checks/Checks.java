import java.util.Map;

final class Checks {
    private static final String DB = "jdbc:postgresql://db:5432/shop";

    static void define(CheckKit t) {
        t.check("defaults", () -> {
            AppConfig config = AppConfig.fromEnv(Map.of("DATABASE_URL", DB));
            t.expectEquals(DB, config.databaseUrl(), "databaseUrl with DATABASE_URL set");
            t.expectEquals(8080, config.port(), "port without PORT");
            t.expectEquals(false, config.debug(), "debug without DEBUG");
        });
        t.check("reads-values", () -> {
            AppConfig config = AppConfig.fromEnv(Map.of("DATABASE_URL", DB, "PORT", "9090", "DEBUG", "TRUE"));
            t.expectEquals(9090, config.port(), "port with PORT=9090");
            t.expectEquals(true, config.debug(), "debug with DEBUG=TRUE");
            t.expectEquals(false, AppConfig.fromEnv(Map.of("DATABASE_URL", DB, "DEBUG", "no")).debug(), "debug with DEBUG=no");
        });
        t.check("missing-db", () -> {
            expectRejected(t, Map.of(), "no DATABASE_URL");
            expectRejected(t, Map.of("DATABASE_URL", "  "), "a blank DATABASE_URL");
        });
        t.check("invalid-port", () -> {
            expectRejected(t, Map.of("DATABASE_URL", DB, "PORT", "0"), "PORT=0");
            expectRejected(t, Map.of("DATABASE_URL", DB, "PORT", "70000"), "PORT=70000");
            expectRejected(t, Map.of("DATABASE_URL", DB, "PORT", "http"), "PORT=http");
        });
    }

    private static void expectRejected(CheckKit t, Map<String, String> env, String what) {
        AppConfig config;
        try {
            config = AppConfig.fromEnv(env);
        } catch (IllegalArgumentException expected) {
            return;
        } catch (RuntimeException other) {
            t.fail("With " + what + " fromEnv should throw an IllegalArgumentException, not " + other.getClass().getSimpleName() + ".");
            return;
        }
        t.fail("With " + what + " fromEnv should throw an IllegalArgumentException but returned " + config + ".");
    }
}
