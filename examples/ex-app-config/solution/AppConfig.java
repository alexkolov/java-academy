import java.util.Map;

/** The settings of a web app, read from environment variables (twelve-factor style). */
record AppConfig(int port, String databaseUrl, boolean debug) {

    static AppConfig fromEnv(Map<String, String> env) {
        String databaseUrl = env.get("DATABASE_URL");
        if (databaseUrl == null || databaseUrl.isBlank()) {
            throw new IllegalArgumentException("DATABASE_URL is not set");
        }

        int port = Integer.parseInt(env.getOrDefault("PORT", "8080"));
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("PORT must be between 1 and 65535, was " + port);
        }

        boolean debug = Boolean.parseBoolean(env.getOrDefault("DEBUG", "false"));
        return new AppConfig(port, databaseUrl, debug);
    }
}
