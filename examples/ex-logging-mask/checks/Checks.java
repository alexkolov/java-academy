final class Checks {
    static void define(CheckKit t) {
        t.check("mask-iban", () -> {
            t.expectEquals("DE89**************3000", LogMasker.maskIban("DE89370400440532013000"),
                    "maskIban(\"DE89370400440532013000\") – keep the first 4 and the last 4 characters");
            t.expectEquals("DE89**************3000", LogMasker.maskIban("DE89 3704 0044 0532 0130 00"),
                    "maskIban(\"DE89 3704 0044 0532 0130 00\") – remove the spaces before masking");
        });
        t.check("mask-card", () -> {
            t.expectEquals("************1111", LogMasker.maskCard("4111 1111 1111 1111"),
                    "maskCard(\"4111 1111 1111 1111\") – remove the spaces, keep only the last 4 digits");
            t.expectEquals("************0004", LogMasker.maskCard("5500-0000-0000-0004"),
                    "maskCard(\"5500-0000-0000-0004\") – dashes are separators too");
        });
        t.check("mask-ibans-in-message", () -> t.expectEquals(
                "Transfer of 250.00 EUR from DE89**************3000 to DE02**************2051 approved",
                LogMasker.mask("Transfer of 250.00 EUR from DE89 3704 0044 0532 0130 00 to DE02120300000000202051 approved"),
                "mask(...) of a message with two IBANs – find them with IBAN.matcher(message) and mask each match"));
        t.check("mask-cards-in-message", () -> t.expectEquals(
                "Payment with card ************1111 for policy KFZ-1001 declined",
                LogMasker.mask("Payment with card 4111-1111-1111-1111 for policy KFZ-1001 declined"),
                "mask(...) of a message with a card number – after the IBANs, replace the CARD matches"));
        t.check("keeps-the-rest", () -> {
            t.expectEquals("Claim CLM-4711 for 1250.00 EUR approved by clerk42",
                    LogMasker.mask("Claim CLM-4711 for 1250.00 EUR approved by clerk42"),
                    "mask(...) of a message without sensitive data must not change it");
            t.expectEquals("Refund to DE02**************2051, card ************0004, ref $1",
                    LogMasker.mask("Refund to DE02 1203 0000 0000 2020 51, card 5500 0000 0000 0004, ref $1"),
                    "mask(...) with an IBAN, a card and a literal \"$1\" – the IBAN must be masked before the card"
                            + " pattern sees its digits, and Matcher.quoteReplacement keeps \"$\" safe");
        });
    }
}
