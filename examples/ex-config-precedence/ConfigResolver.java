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
        // TODO 1: replace '.' with '_', remove '-', convert to upper case
        //         e.g. "feature.instant-payout" → "FEATURE_INSTANTPAYOUT"
        return key;
    }

    /** The active profiles, in order. */
    List<String> activeProfiles() {
        // TODO 2: read "spring.profiles.active" from the command line, else from the environment
        //         (variable SPRING_PROFILES_ACTIVE), else from the application file, else none.
        //         The value is comma-separated: "prod, audit" → [prod, audit] (trimmed, no empty entries)
        return List.of();
    }

    /** The effective value of a property, or empty if no source defines it. */
    Optional<String> get(String key) {
        // TODO 3: look the key up in this order and return the first hit:
        //         1. command line   2. environment (use envName(key))
        //         3. profile files of the active profiles – a LATER profile wins over an earlier one
        //         4. the application file
        return Optional.empty();
    }
}
