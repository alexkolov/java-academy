// A tiny logger that behaves like SLF4J: levels, {} placeholders and an exception as the last argument.
// Real code uses org.slf4j.Logger from LoggerFactory – the runner has no SLF4J, so MiniLogger imitates it.
// Try it: change the threshold in main() to Level.DEBUG or Level.WARN and run again.

import java.math.BigDecimal;

enum Level { TRACE, DEBUG, INFO, WARN, ERROR }

class MiniLogger {
    private final String name;
    private final Level threshold;

    MiniLogger(String name, Level threshold) {
        this.name = name;
        this.threshold = threshold;
    }

    boolean isEnabled(Level level) {
        return level.compareTo(threshold) >= 0;
    }

    void trace(String pattern, Object... args) { log(Level.TRACE, pattern, args); }
    void debug(String pattern, Object... args) { log(Level.DEBUG, pattern, args); }
    void info(String pattern, Object... args)  { log(Level.INFO, pattern, args); }
    void warn(String pattern, Object... args)  { log(Level.WARN, pattern, args); }
    void error(String pattern, Object... args) { log(Level.ERROR, pattern, args); }

    private void log(Level level, String pattern, Object... args) {
        if (!isEnabled(level)) {
            return; // cheap: the message is never built
        }
        var message = new StringBuilder();
        int argIndex = 0;
        int from = 0;
        int at;
        while ((at = pattern.indexOf("{}", from)) >= 0) {
            message.append(pattern, from, at);
            message.append(argIndex < args.length ? String.valueOf(args[argIndex++]) : "{}");
            from = at + 2;
        }
        message.append(pattern.substring(from));

        String shortName = name.substring(name.lastIndexOf('.') + 1);
        IO.println("%-5s %s - %s".formatted(level, shortName, message));

        // Like SLF4J: a Throwable that is left over after the placeholders is logged as an exception.
        if (argIndex < args.length && args[args.length - 1] instanceof Throwable t) {
            IO.println("      " + t);
            for (Throwable cause = t.getCause(); cause != null; cause = cause.getCause()) {
                IO.println("      Caused by: " + cause);
            }
        }
    }
}

class ClaimDetails {
    int toStringCalls = 0;

    @Override
    public String toString() {
        toStringCalls++;
        return "ClaimDetails[photos=3, witnesses=1]";
    }
}

class Main {
    static final BigDecimal AUTO_APPROVAL_LIMIT = new BigDecimal("1000.00");

    public static void main(String[] args) {
        var log = new MiniLogger("de.example.claims.ClaimService", Level.INFO);

        String claimId = "CLM-4711";
        BigDecimal amount = new BigDecimal("1250.00");

        log.info("Claim {} received, amount {} EUR", claimId, amount);
        log.debug("Checking claim {} against policy {}", claimId, "KFZ-1001");
        if (amount.compareTo(AUTO_APPROVAL_LIMIT) > 0) {
            log.warn("Claim {} exceeds the auto-approval limit of {} EUR – manual review", claimId, AUTO_APPROVAL_LIMIT);
        }

        try {
            approve(claimId);
        } catch (IllegalStateException e) {
            // The exception is the last argument – no {} for it.
            log.error("Approval of claim {} failed", claimId, e);
        }

        IO.println();
        IO.println("--- Cost of a disabled DEBUG line ---");
        var details = new ClaimDetails();
        log.debug("Details: {}", details);       // disabled: toString() is never called
        IO.println("toString() calls with placeholder:   " + details.toStringCalls);
        log.debug("Details: " + details);        // the string is built first, then thrown away
        IO.println("toString() calls with concatenation: " + details.toStringCalls);
    }

    static void approve(String claimId) {
        try {
            throw new java.io.UncheckedIOException(new java.io.IOException("Connection to payment service refused"));
        } catch (RuntimeException e) {
            throw new IllegalStateException("Payment for " + claimId + " could not be created", e);
        }
    }
}
