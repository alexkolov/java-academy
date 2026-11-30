import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Map<String, String> applicationYaml = Map.of(
                "server.port", "8080",
                "spring.datasource.url", "jdbc:h2:mem:policies",
                "logging.level.root", "INFO");
        Map<String, Map<String, String>> profileFiles = Map.of(
                "prod", Map.of(
                        "spring.datasource.url", "jdbc:postgresql://db.prod.internal:5432/policies",
                        "logging.level.root", "WARN"),
                "audit", Map.of("logging.level.root", "INFO"));
        // What Kubernetes would set for the container:
        Map<String, String> env = Map.of(
                "SPRING_PROFILES_ACTIVE", "prod,audit",
                "SERVER_PORT", "9090");
        // java -jar app.jar --logging.level.root=DEBUG
        Map<String, String> commandLine = Map.of();

        ConfigResolver config = new ConfigResolver(applicationYaml, profileFiles, env, commandLine);
        System.out.println("Active profiles: " + config.activeProfiles());
        for (String key : new String[] {"server.port", "spring.datasource.url", "logging.level.root", "feature.x"}) {
            System.out.println(key + " = " + config.get(key).orElse("(not set)"));
        }
    }
}
