import java.util.regex.Pattern;

/** Masks sensitive values before a message is written to the log. */
final class LogMasker {
    /** An IBAN: country code, two check digits, then groups of letters/digits – with or without spaces. */
    static final Pattern IBAN = Pattern.compile("\\b[A-Z]{2}\\d{2}(?: ?[A-Z0-9]{4}){3,7}(?: ?[A-Z0-9]{1,3})?\\b");

    /** A 16-digit card number, optionally grouped by spaces or dashes: 4111 1111 1111 1111. */
    static final Pattern CARD = Pattern.compile("\\b\\d{4}(?:[ -]?\\d{4}){3}\\b");

    private LogMasker() {}

    /**
     * "DE89 3704 0044 0532 0130 00" → "DE89**************3000":
     * remove the spaces, keep the first 4 and the last 4 characters, replace each character in between with '*'.
     */
    static String maskIban(String iban) {
        // TODO
        return iban;
    }

    /**
     * "4111-1111-1111-1111" → "************1111":
     * remove spaces and dashes, replace every digit except the last 4 with '*'.
     */
    static String maskCard(String card) {
        // TODO
        return card;
    }

    /**
     * Masks every IBAN and every card number in a log message and leaves the rest unchanged.
     * Mask the IBANs first – their digits could otherwise look like a card number.
     * Hint: IBAN.matcher(message).replaceAll(match -> ...) – and remember Matcher.quoteReplacement.
     */
    static String mask(String message) {
        // TODO
        return message;
    }
}
