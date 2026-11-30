// A tiny message catalog with the same fallback rules as ResourceBundle and Spring's MessageSource.
// Key "" is the base catalog (English), like messages.properties.
final Map<String, Map<String, String>> catalog = Map.of(
        "", Map.of(
                "greeting", "Hello, {0}!",
                "premium", "Monthly premium: {0,number,#,##0.00} EUR",
                "claim.submit", "Report claim"),
        "de", Map.of(
                "greeting", "Hallo, {0}!",
                "premium", "Monatsbeitrag: {0,number,#,##0.00} €",
                "claim.submit", "Schaden melden"),
        "de-AT", Map.of(
                "greeting", "Grüß Gott, {0}!"));

void main() {
    for (String tag : List.of("de-AT", "de-DE", "en-US")) {
        Locale locale = Locale.forLanguageTag(tag);
        IO.println(tag + " " + candidates(locale));
        IO.println("  " + new MessageFormat(text("greeting", locale), locale).format(new Object[] {"Ada"}));
        IO.println("  " + text("claim.submit", locale));
        IO.println("  " + premiumLine(locale, new BigDecimal("1234.5")));
    }
    IO.println(text("unknown.key", Locale.GERMANY));
}

List<String> candidates(Locale locale) {
    List<String> result = new ArrayList<>();
    if (!locale.getCountry().isEmpty()) {
        result.add(locale.getLanguage() + "-" + locale.getCountry());
    }
    if (!locale.getLanguage().isEmpty()) {
        result.add(locale.getLanguage());
    }
    result.add("");
    return result;
}

String text(String key, Locale locale) {
    for (String candidate : candidates(locale)) {
        String text = catalog.getOrDefault(candidate, Map.of()).get(key);
        if (text != null) {
            return text;
        }
    }
    return "??" + key + "??";
}

String premiumLine(Locale locale, BigDecimal amount) {
    return new MessageFormat(text("premium", locale), locale).format(new Object[] {amount});
}
