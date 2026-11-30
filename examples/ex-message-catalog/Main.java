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

// TODO: return the catalog keys to try, most specific first, always ending with the base "".
//       de-AT -> [de-AT, de, ""]     de -> [de, ""]     en-US -> [en-US, en, ""]
//       Hint: locale.getLanguage(), locale.getCountry(), locale.toLanguageTag()
List<String> candidates(Locale locale) {
    return List.of("");
}

// TODO: return the text of the first candidate catalog that contains the key.
//       If no catalog has it, return "??" + key + "??" (Spring shows missing keys similarly).
String text(String key, Locale locale) {
    return catalog.get("").getOrDefault(key, key);
}

// TODO: fill the "premium" text with the amount, formatted for the locale.
//       Use new MessageFormat(pattern, locale).format(new Object[] {amount}).
String premiumLine(Locale locale, BigDecimal amount) {
    return text("premium", locale) + " " + amount;
}
