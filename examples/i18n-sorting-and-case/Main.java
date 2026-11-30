// Two classic i18n bugs: sorting text by char codes and changing case with the wrong locale.

void main() {
    List<String> names = List.of("Zimmermann", "Özdemir", "Müller", "Ackermann", "Mueller", "ärztekammer");

    List<String> byCharCode = new ArrayList<>(names);
    Collections.sort(byCharCode);                        // compares UTF-16 code units
    IO.println("String order:   " + byCharCode);

    Collator german = Collator.getInstance(Locale.GERMANY);
    List<String> byCollator = new ArrayList<>(names);
    byCollator.sort(german);                             // German dictionary order
    IO.println("Collator order: " + byCollator);

    // toUpperCase()/toLowerCase() without an argument use the default locale of the machine.
    String code = "title";
    IO.println();
    IO.println("Turkish locale: " + code.toUpperCase(Locale.forLanguageTag("tr")));   // dotted İ!
    IO.println("Locale.ROOT:    " + code.toUpperCase(Locale.ROOT));                  // for codes, keys, enums
    IO.println("German ß:       " + "Straße".toUpperCase(Locale.GERMANY));           // ß becomes SS
}
