import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

final class Checks {
    static void define(CheckKit t) {
        t.check("candidates", () -> {
            t.expectEquals(List.of("de-AT", "de", ""), t.call("candidates", Locale.forLanguageTag("de-AT")), "candidates(de-AT)");
            t.expectEquals(List.of("de", ""), t.call("candidates", Locale.GERMAN), "candidates(de)");
            t.expectEquals(List.of("en-US", "en", ""), t.call("candidates", Locale.US), "candidates(en-US)");
        });
        t.check("fallback", () -> {
            t.expectEquals("Grüß Gott, {0}!", t.call("text", "greeting", Locale.forLanguageTag("de-AT")),
                    "text(\"greeting\", de-AT) – the most specific catalog wins");
            t.expectEquals("Schaden melden", t.call("text", "claim.submit", Locale.forLanguageTag("de-AT")),
                    "text(\"claim.submit\", de-AT) – not in de-AT, so it comes from de");
            t.expectEquals("Report claim", t.call("text", "claim.submit", Locale.forLanguageTag("fr-FR")),
                    "text(\"claim.submit\", fr-FR) – no French catalog, so the base text");
        });
        t.check("missing-key", () -> t.expectEquals("??claim.title??", t.call("text", "claim.title", Locale.GERMANY),
                "text(\"claim.title\", de-DE) for a key no catalog has"));
        t.check("placeholders", () -> {
            t.expectEquals("Monatsbeitrag: 1.234,50 €", t.call("premiumLine", Locale.GERMANY, new BigDecimal("1234.5")),
                    "premiumLine(de-DE, 1234.5)");
            t.expectEquals("Monthly premium: 1,234.50 EUR", t.call("premiumLine", Locale.US, new BigDecimal("1234.5")),
                    "premiumLine(en-US, 1234.5)");
        });
    }
}
