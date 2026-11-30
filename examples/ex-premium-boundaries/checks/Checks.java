import java.math.BigDecimal;

final class Checks {
    static void define(CheckKit t) {
        t.check("young-drivers", () -> {
            expectPremium(t, "125.00", 18);
            expectPremium(t, "125.00", 24);
        });
        t.check("boundary-25", () -> expectPremium(t, "100.00", 25));
        t.check("boundary-65", () -> {
            expectPremium(t, "100.00", 64);
            expectPremium(t, "90.00", 65);
            expectPremium(t, "90.00", 80);
        });
        t.check("too-young", () -> {
            BigDecimal result;
            try {
                result = Premium.yearly(new BigDecimal("100.00"), 17);
            } catch (IllegalArgumentException expected) {
                return;
            }
            t.fail("Premium.yearly(100.00, 17) should throw an IllegalArgumentException but returned " + result + ".");
        });
        t.check("rounding", () -> {
            t.expectEquals("124.99", Premium.yearly(new BigDecimal("99.99"), 20).toPlainString(), "Premium.yearly(99.99, 20)");
            t.expectEquals("89.99", Premium.yearly(new BigDecimal("99.99"), 70).toPlainString(), "Premium.yearly(99.99, 70)");
        });
    }

    private static void expectPremium(CheckKit t, String expected, int age) {
        t.expectEquals(expected, Premium.yearly(new BigDecimal("100.00"), age).toPlainString(),
                "Premium.yearly(100.00, " + age + ")");
    }
}
