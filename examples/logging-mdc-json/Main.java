// A mini MDC (Mapped Diagnostic Context) and a JSON-line formatter – what SLF4J's MDC and
// Spring Boot's structured logging (logging.structured.format.console=ecs) do for you.
// The clock and the id generator are fake, so the output is the same on every run.

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.TreeMap;

/** Like org.slf4j.MDC: key-value pairs per thread. */
final class Mdc {
    private static final ThreadLocal<Map<String, String>> CONTEXT = ThreadLocal.withInitial(TreeMap::new);

    static void put(String key, String value) { CONTEXT.get().put(key, value); }
    static void remove(String key) { CONTEXT.get().remove(key); }
    static void clear() { CONTEXT.get().clear(); }
    static Map<String, String> copy() { return new TreeMap<>(CONTEXT.get()); }
    static void setAll(Map<String, String> values) { clear(); CONTEXT.get().putAll(values); }
}

/** Writes one JSON object per line, similar to the ECS format: every MDC entry becomes a field. */
final class JsonLogger {
    private static Instant now = Instant.parse("2026-11-30T09:15:00.000Z");
    private final String name;

    JsonLogger(String name) {
        this.name = name;
    }

    void info(String message) { log("INFO", message); }
    void warn(String message) { log("WARN", message); }

    private void log(String level, String message) {
        now = now.plus(Duration.ofMillis(7)); // fake clock
        var json = new StringBuilder("{");
        field(json, "@timestamp", now.toString()).append(',');
        json.append("\"log\":{");
        field(json, "level", level).append(',');
        field(json, "logger", name).append("},");
        field(json, "process.thread.name", Thread.currentThread().getName()).append(',');
        Mdc.copy().forEach((key, value) -> field(json, key, value).append(','));
        field(json, "message", message);
        IO.println(json.append('}'));
    }

    private static StringBuilder field(StringBuilder json, String key, String value) {
        return json.append('"').append(escape(key)).append("\":\"").append(escape(value)).append('"');
    }

    private static String escape(String s) {
        var out = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                default -> out.append(c);
            }
        }
        return out.toString();
    }
}

class ClaimService {
    private static final JsonLogger log = new JsonLogger("de.example.claims.ClaimService");

    void submit(String claimId) {
        Mdc.put("claimId", claimId);
        log.info("Claim submitted");
        log.warn("Amount above auto-approval limit, \"manual review\" required");
    }
}

class Main {
    private static final JsonLogger log = new JsonLogger("de.example.web.CorrelationFilter");
    private static int nextId = 1;

    /** What a servlet filter does: take the incoming id or create one, put it into the MDC, always clean up. */
    static void handle(String incomingCorrelationId, String user, Runnable work) {
        String correlationId = incomingCorrelationId != null
                ? incomingCorrelationId
                : "gen-%04d".formatted(nextId++); // real code: UUID.randomUUID()
        Mdc.put("correlationId", correlationId);
        Mdc.put("user", user);
        try {
            log.info("Request started");
            work.run();
            log.info("Request finished");
        } finally {
            Mdc.clear(); // threads are reused – without this the next request inherits our ids
        }
    }

    public static void main(String[] args) {
        var claims = new ClaimService();

        IO.println("--- Request 1: the caller sent X-Correlation-Id: 7f3a-portal ---");
        handle("7f3a-portal", "clerk42", () -> claims.submit("CLM-4711"));

        IO.println("--- Request 2: no header, the filter creates an id ---");
        handle(null, "clerk7", () -> claims.submit("CLM-4712"));

        IO.println("--- The MDC is per thread: a new thread starts empty unless you copy it ---");
        handle("9c1e-batch", "batch", () -> {
            Map<String, String> context = Mdc.copy();
            Thread withoutCopy = new Thread(() -> new JsonLogger("de.example.Async").info("Lost the context"), "worker-1");
            Thread withCopy = new Thread(() -> {
                Mdc.setAll(context);
                new JsonLogger("de.example.Async").info("Context copied");
                Mdc.clear();
            }, "worker-2");
            withoutCopy.start();
            join(withoutCopy);
            withCopy.start();
            join(withCopy);
        });
    }

    private static void join(Thread thread) {
        try {
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
