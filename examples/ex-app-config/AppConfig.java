import java.util.Map;

/** The settings of a web app, read from environment variables (twelve-factor style). */
record AppConfig(int port, String databaseUrl, boolean debug) {

    static AppConfig fromEnv(Map<String, String> env) {
        // TODO 1: DATABASE_URL is required – if it is missing or blank,
        //         throw new IllegalArgumentException("DATABASE_URL is not set")
        // TODO 2: PORT is optional (default 8080); it must be a number from 1 to 65535,
        //         otherwise throw an IllegalArgumentException
        // TODO 3: DEBUG is optional (default false); "true" in any letter case means true
        return new AppConfig(0, null, false);
    }
}
