// The same JAR runs in every environment – only the configuration around it changes.
// Lookup order: system property (-Dapp.port=…) → environment variable (APP_PORT) → default.

void main() {
    // Simulates starting the JVM with: java -Dapp.greeting=Servus -jar app.jar
    System.setProperty("app.greeting", "Servus");

    String port = setting("APP_PORT", "8080");
    String greeting = setting("APP_GREETING", "Hello");
    String environment = setting("APP_ENV", "dev");

    IO.println("Starting in environment '" + environment + "' on port " + port);
    IO.println(greeting + " from the configured app!");
}

String setting(String envName, String defaultValue) {
    String propertyName = envName.toLowerCase().replace('_', '.');   // APP_PORT -> app.port
    String fromProperty = System.getProperty(propertyName);
    if (fromProperty != null) {
        return fromProperty;
    }
    String fromEnv = System.getenv(envName);
    return fromEnv != null ? fromEnv : defaultValue;
}
