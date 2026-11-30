// The same values, written the way people in different regions expect them.

void main() {
    BigDecimal premium = new BigDecimal("1234.56");
    BigDecimal rate = new BigDecimal("0.035");
    LocalDate start = LocalDate.of(2026, 11, 30);

    List<Locale> locales = List.of(
            Locale.GERMANY,                       // de-DE
            Locale.forLanguageTag("de-AT"),       // German, Austria
            Locale.forLanguageTag("de-CH"),       // German, Switzerland
            Locale.US,                            // en-US
            Locale.UK);                           // en-GB

    for (Locale locale : locales) {
        String money = NumberFormat.getCurrencyInstance(locale).format(premium);
        NumberFormat percent = NumberFormat.getPercentInstance(locale);
        percent.setMaximumFractionDigits(1);
        String date = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale).format(start);

        IO.println("%-6s | %-12s | %-6s | %s".formatted(locale.toLanguageTag(), money, percent.format(rate), date));
    }

    // A locale is just a language plus (optionally) a region:
    Locale locale = Locale.forLanguageTag("de-DE");
    IO.println();
    IO.println(locale.getLanguage() + " / " + locale.getCountry() + " -> "
            + locale.getDisplayName(Locale.ENGLISH) + " / " + locale.getDisplayName(Locale.GERMAN));
}
