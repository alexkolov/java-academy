// Texts come from bundles, not from the code. Java picks the most specific bundle for a locale.
// In real projects the bundles are .properties files – here they are small classes (see Messages*.java).

void main() {
    // Don't fall back to the machine's default locale – go straight to the base bundle.
    var control = ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_DEFAULT);

    for (String tag : List.of("de-DE", "de-AT", "en-US", "fr-FR")) {
        Locale locale = Locale.forLanguageTag(tag);
        ResourceBundle bundle = ResourceBundle.getBundle("Messages", locale, control);
        String found = bundle.getLocale().equals(Locale.ROOT) ? "Messages (base bundle)" : "Messages_" + bundle.getLocale();
        IO.println(tag + " -> " + found);

        // MessageFormat fills the placeholders {0} and formats the arguments for the locale.
        IO.println("  " + format(bundle, "greeting", locale, "Ada"));
        IO.println("  " + format(bundle, "premium", locale, new BigDecimal("1234.5")));
        for (int count : List.of(0, 1, 3)) {
            IO.println("  " + format(bundle, "claims", locale, count));
        }
    }
}

String format(ResourceBundle bundle, String key, Locale locale, Object... args) {
    return new MessageFormat(bundle.getString(key), locale).format(args);
}
