// Formatting and parsing amounts for people – locale-aware, never by hand.

void main() throws ParseException {
    BigDecimal amount = new BigDecimal("1234.56");

    for (Locale locale : List.of(Locale.GERMANY, Locale.forLanguageTag("de-CH"), Locale.US, Locale.UK)) {
        NumberFormat format = NumberFormat.getCurrencyInstance(locale);
        IO.println("%-6s %s".formatted(locale.toLanguageTag(), format.format(amount)));
    }

    // The currency of the amount is not always the currency of the locale:
    NumberFormat german = NumberFormat.getCurrencyInstance(Locale.GERMANY);
    german.setCurrency(Currency.getInstance("USD"));
    IO.println("de-DE with USD: " + german.format(amount));

    IO.println();
    // Parsing German user input "1.234,56" into a BigDecimal (not a double!).
    DecimalFormat parser = (DecimalFormat) NumberFormat.getNumberInstance(Locale.GERMANY);
    parser.setParseBigDecimal(true);
    for (String input : List.of("1.234,56", "0,1", "1234.56")) {
        BigDecimal parsed = (BigDecimal) parser.parse(input);
        IO.println("\"" + input + "\" -> " + parsed);
    }
    // Careful: "1234.56" in German means 123456 – the dot is a thousands separator.
}
