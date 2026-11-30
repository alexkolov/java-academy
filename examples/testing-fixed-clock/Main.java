// A policy is in its grace period for 30 days after a missed payment.
// The method asks a Clock for "today" instead of calling LocalDate.now() itself.
boolean inGracePeriod(LocalDate missedPaymentOn, Clock clock) {
    LocalDate today = LocalDate.now(clock);
    return !today.isAfter(missedPaymentOn.plusDays(30));
}

Clock fixedAt(String date) {
    return Clock.fixed(LocalDate.parse(date).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
}

void main() {
    LocalDate missed = LocalDate.of(2026, 1, 10);

    // In production: the real clock – the result changes from day to day.
    IO.println("today:                  " + inGracePeriod(missed, Clock.systemDefaultZone()));

    // In tests: a fixed clock – the result is the same on every run, on every machine.
    IO.println("on day 30 (2026-02-09): " + inGracePeriod(missed, fixedAt("2026-02-09")));
    IO.println("on day 31 (2026-02-10): " + inGracePeriod(missed, fixedAt("2026-02-10")));
}
