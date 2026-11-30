import java.math.BigDecimal;

final class Checks {
    static void define(CheckKit t) {
        t.check("scale", () -> {
            t.expectEquals("12.50", Money.of("12.5", "EUR").amount().toPlainString(), "Money.of(\"12.5\", \"EUR\").amount()");
            t.expectEquals("1000", Money.of("1000", "JPY").amount().toPlainString(), "Money.of(\"1000\", \"JPY\").amount()");
            t.expectEquals("7.000", Money.of("7", "BHD").amount().toPlainString(), "Money.of(\"7\", \"BHD\").amount()");
        });
        t.check("too-precise", () -> {
            expectRejected(t, () -> Money.of("12.345", "EUR"), "Money.of(\"12.345\", \"EUR\")");
            expectRejected(t, () -> Money.of("10.5", "JPY"), "Money.of(\"10.5\", \"JPY\")");
        });
        t.check("plus", () -> {
            Money sum = Money.of("12.50", "EUR").plus(Money.of("0.75", "EUR"));
            t.expectEquals("13.25 EUR", sum.amount().toPlainString() + " " + sum.currency(), "12.50 EUR plus 0.75 EUR");
            expectRejected(t, () -> Money.of("1.00", "EUR").plus(Money.of("1.00", "USD")), "1.00 EUR plus 1.00 USD");
        });
        t.check("times", () -> {
            t.expectEquals("3.50", Money.of("100.00", "EUR").times(new BigDecimal("0.035")).amount().toPlainString(),
                    "100.00 EUR times 0.035");
            t.expectEquals("5.02", Money.of("10.05", "EUR").times(new BigDecimal("0.5")).amount().toPlainString(),
                    "10.05 EUR times 0.5 (5.025 rounded HALF_EVEN)");
            t.expectEquals("166", Money.of("333", "JPY").times(new BigDecimal("0.5")).amount().toPlainString(),
                    "333 JPY times 0.5 (166.5 rounded HALF_EVEN)");
        });
    }

    private static void expectRejected(CheckKit t, java.util.function.Supplier<Money> action, String what) {
        Money result;
        try {
            result = action.get();
        } catch (IllegalArgumentException expected) {
            return;
        }
        t.fail(what + " should throw an IllegalArgumentException but returned " + result + ".");
    }
}
