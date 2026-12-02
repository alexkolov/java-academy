final class Checks {
    static void define(CheckKit t) {
        t.check("implements", () -> {
            Class<?> type = t.findClass("AgeBasedCalculator");
            t.expect(PremiumCalculator.class.isAssignableFrom(type),
                    "AgeBasedCalculator doesn't implement PremiumCalculator yet – write: public class AgeBasedCalculator implements PremiumCalculator");
        });
        t.check("age-rules", () -> {
            int[] ages = {18, 24, 25, 40, 59, 60, 75};
            long[] expected = {3000, 3000, 2000, 2000, 2000, 2500, 2500};
            for (int i = 0; i < ages.length; i++) {
                t.expectEquals(expected[i], t.callOn("AgeBasedCalculator", "monthlyPremiumCents", ages[i]),
                        "monthlyPremiumCents(" + ages[i] + ")");
            }
        });
        t.check("quote-uses-calculator", () -> {
            PremiumCalculator fixed = age -> 1234;     // a calculator that always returns 12.34 EUR
            t.expectEquals("Monthly premium for age 30: 12.34 EUR", new QuoteService(fixed).quote(30),
                    "quote(30) with a calculator that returns 1234 cents – store the calculator in a field and use it");
            t.expectEquals("Monthly premium for age 45: 30.00 EUR", new QuoteService(new FlatRateCalculator()).quote(45),
                    "quote(45) with the FlatRateCalculator");
        });
    }
}
