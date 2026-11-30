import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A tiny version of Spring Boot's externalised configuration.
 * Precedence, highest first: command line → environment variables → profile files → application file.
 */
final class ConfigResolver {
    private final Map<String, String> applicationFile;
    private final Map<String, Map<String, String>> profileFiles;
    private final Map<String, String> env;
    private final Map<String, String> commandLine;

    ConfigResolver(Map<String, String> applicationFile, Map<String, Map<String, String>> profileFiles,
                   Map<String, String> env, Map<String, String> commandLine) {
        this.applicationFile = applicationFile;
        this.profileFiles = profileFiles;
        this.env = env;
        this.commandLine = commandLine;
    }

    /** The environment variable name for a property key: "spring.datasource.url" → "SPRING_DATASOURCE_URL". */
    static String envName(String key) {
        return key.replace('.', '_').replace("-", "").toUpperCase();
    }

    /** The active profiles, in order. */
    List<String> activeProfiles() {
        String value = commandLine.get("spring.profiles.active");
        if (value == null) {
            value = env.get(envName("spring.profiles.active"));
        }
        if (value == null) {
            value = applicationFile.get("spring.profiles.active");
        }
        if (value == null) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(profile -> !profile.isEmpty())
                .toList();
    }

    /** The effective value of a property, or empty if no source defines it. */
    Optional<String> get(String key) {
        if (commandLine.containsKey(key)) {
            return Optional.of(commandLine.get(key));
        }
        if (env.containsKey(envName(key))) {
            return Optional.of(env.get(envName(key)));
        }
        List<String> profiles = activeProfiles();
        for (int i = profiles.size() - 1; i >= 0; i--) {
            Map<String, String> file = profileFiles.getOrDefault(profiles.get(i), Map.of());
            if (file.containsKey(key)) {
                return Optional.of(file.get(key));
            }
        }
        return Optional.ofNullable(applicationFile.get(key));
    }
}
