// Dates: localized formats for people, an unambiguous instant for machines.

void main() {
    LocalDate dateOfLoss = LocalDate.of(2026, 3, 4);

    // Fixed patterns are ambiguous across countries: is 04/03 the 4th of March or the 3rd of April?
    IO.println("Fixed US pattern: " + dateOfLoss.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));

    // Localized formats follow the reader's conventions.
    for (FormatStyle style : List.of(FormatStyle.SHORT, FormatStyle.MEDIUM, FormatStyle.LONG)) {
        IO.println("%-6s de-DE: %-16s en-US: %s".formatted(style,
                DateTimeFormatter.ofLocalizedDate(style).withLocale(Locale.GERMANY).format(dateOfLoss),
                DateTimeFormatter.ofLocalizedDate(style).withLocale(Locale.US).format(dateOfLoss)));
    }

    // Store and transport an Instant (UTC); convert to the user's time zone only for display.
    Instant bookedAt = Instant.parse("2026-11-30T23:30:00Z");
    IO.println();
    IO.println("Stored (UTC):  " + bookedAt);
    for (String zone : List.of("Europe/Berlin", "America/New_York", "Asia/Tokyo")) {
        ZonedDateTime local = bookedAt.atZone(ZoneId.of(zone));
        IO.println("%-17s %s".formatted(zone,
                DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).withLocale(Locale.GERMANY).format(local)));
    }
    // Note: in Berlin the booking already happened on 1 December – the business date depends on the zone.
}
