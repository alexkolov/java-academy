final class Checks {
    static void define(CheckKit t) {
        t.check("compact", () -> {
            t.expectEquals("DE89370400440532013000", t.call("compact", " de89 3704 0044 0532 0130 00 "),
                    "compact(\" de89 3704 0044 0532 0130 00 \") – strip, remove inner spaces with replace, then toUpperCase");
            t.expectEquals("AT611904300234573201", t.call("compact", "AT61 1904 3002 3457 3201"), "compact(\"AT61 1904 3002 3457 3201\")");
        });
        t.check("country-code", () -> {
            t.expectEquals("DE", t.call("countryCode", " de89 3704 0044 0532 0130 00 "),
                    "countryCode(\" de89 3704 …\") – use the compact IBAN, then substring(0, 2)");
            t.expectEquals("AT", t.call("countryCode", "AT61 1904 3002 3457 3201"), "countryCode(\"AT61 …\")");
        });
        t.check("bank-code", () -> {
            t.expectEquals("37040044", t.call("bankCode", "DE89 3704 0044 0532 0130 00"),
                    "bankCode(\"DE89 3704 0044 0532 0130 00\") – substring(4, 12) of the compact IBAN (end index is exclusive)");
        });
        t.check("masked", () -> {
            t.expectEquals("DE89 **** 3000", t.call("masked", " de89 3704 0044 0532 0130 00 "),
                    "masked(\" de89 3704 0044 0532 0130 00 \") – use length() to find the last 4 characters");
            t.expectEquals("AT61 **** 3201", t.call("masked", "AT61 1904 3002 3457 3201"), "masked(\"AT61 1904 3002 3457 3201\")");
        });
    }
}
