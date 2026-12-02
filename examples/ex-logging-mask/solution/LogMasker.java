import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Masks sensitive values before a message is written to the log. */
final class LogMasker {
    /** An IBAN: country code, two check digits, then groups of letters/digits – with or without spaces. */
    static final Pattern IBAN = Pattern.compile("\\b[A-Z]{2}\\d{2}(?: ?[A-Z0-9]{4}){3,7}(?: ?[A-Z0-9]{1,3})?\\b");

    /** A 16-digit card number, optionally grouped by spaces or dashes: 4111 1111 1111 1111. */
    static final Pattern CARD = Pattern.compile("\\b\\d{4}(?:[ -]?\\d{4}){3}\\b");

    private LogMasker() {}

    static String maskIban(String iban) {
        String compact = iban.replace(" ", "");
        int hidden = compact.length() - 8;
        return compact.substring(0, 4) + "*".repeat(hidden) + compact.substring(compact.length() - 4);
    }

    static String maskCard(String card) {
        String digits = card.replaceAll("[ -]", "");
        return "*".repeat(digits.length() - 4) + digits.substring(digits.length() - 4);
    }

    static String mask(String message) {
        String withoutIbans = IBAN.matcher(message)
                .replaceAll(match -> Matcher.quoteReplacement(maskIban(match.group())));
        return CARD.matcher(withoutIbans)
                .replaceAll(match -> Matcher.quoteReplacement(maskCard(match.group())));
    }
}
