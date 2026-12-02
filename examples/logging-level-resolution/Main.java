// How Spring Boot finds the effective level of a logger from logging.level.* and logging.group.*:
// the most specific configured name wins – the logger itself, then its parent packages, finally root.
// Try it: change the properties below and run again.

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

enum Level { TRACE, DEBUG, INFO, WARN, ERROR, OFF }

class LoggingConfig {
    private final Map<String, Level> levels = new HashMap<>();

    LoggingConfig(Map<String, String> properties) {
        // 1. Collect the groups: logging.group.<name>=logger1,logger2
        Map<String, List<String>> groups = new HashMap<>();
        properties.forEach((key, value) -> {
            if (key.startsWith("logging.group.")) {
                groups.put(key.substring("logging.group.".length()), List.of(value.split("\\s*,\\s*")));
            }
        });
        // 2. Levels: logging.level.<logger or group>=<level>; a group sets the level of all its loggers
        properties.forEach((key, value) -> {
            if (key.startsWith("logging.level.")) {
                String name = key.substring("logging.level.".length());
                Level level = Level.valueOf(value.toUpperCase());
                for (String logger : groups.getOrDefault(name, List.of(name))) {
                    levels.put(logger, level);
                }
            }
        });
    }

    /** Walks up the dotted name: a.b.C → a.b → a → root. */
    Level effectiveLevel(String logger) {
        for (String name = logger; !name.isEmpty(); name = parent(name)) {
            Level level = levels.get(name);
            if (level != null) {
                return level;
            }
        }
        return levels.getOrDefault("root", Level.INFO);
    }

    private static String parent(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(0, dot);
    }
}

class Main {
    public static void main(String[] args) {
        Map<String, String> properties = new LinkedHashMap<>();
        properties.put("logging.level.root", "warn");
        properties.put("logging.level.de.example", "info");
        properties.put("logging.level.de.example.claims", "debug");
        properties.put("logging.group.payments", "de.example.payments, org.bank.sepa");
        properties.put("logging.level.payments", "trace");
        properties.put("logging.level.org.hibernate.SQL", "debug");

        var config = new LoggingConfig(properties);

        List<String> loggers = List.of(
                "de.example.claims.ClaimService",
                "de.example.policies.PolicyService",
                "de.example.payments.SepaTransfer",
                "org.bank.sepa.XmlWriter",
                "org.hibernate.SQL",
                "org.springframework.web.servlet.DispatcherServlet");

        IO.println("%-50s %-6s %s".formatted("Logger", "Level", "DEBUG line printed?"));
        for (String logger : loggers) {
            Level level = config.effectiveLevel(logger);
            boolean debugPrinted = Level.DEBUG.compareTo(level) >= 0;
            IO.println("%-50s %-6s %s".formatted(logger, level, debugPrinted ? "yes" : "no"));
        }
    }
}
