final class Checks {
    static void define(CheckKit t) {
        t.check("yearly-premium", () -> {
            t.expectEquals(540, t.call("yearlyPremium", 45), "yearlyPremium(45)");
            t.expectEquals(0, t.call("yearlyPremium", 0), "yearlyPremium(0)");
        });
        t.check("full-years", () -> {
            t.expectEquals(2, t.call("fullYears", 30), "fullYears(30) – integer division with / cuts off the rest");
            t.expectEquals(1, t.call("fullYears", 12), "fullYears(12)");
            t.expectEquals(0, t.call("fullYears", 11), "fullYears(11)");
        });
        t.check("remaining-months", () -> {
            t.expectEquals(6, t.call("remainingMonths", 30), "remainingMonths(30) – the remainder operator % helps here");
            t.expectEquals(0, t.call("remainingMonths", 24), "remainingMonths(24)");
            t.expectEquals(11, t.call("remainingMonths", 11), "remainingMonths(11)");
        });
        t.check("insurance-tax", () -> {
            t.expectEquals(1900, t.call("insuranceTaxCents", 10000), "insuranceTaxCents(10000)");
            t.expectEquals(28, t.call("insuranceTaxCents", 150), "insuranceTaxCents(150) – multiply by 19 first, then divide by 100");
        });
        t.check("average", () -> {
            t.expectEquals(3.5, t.call("average", 3, 4), "average(3, 4) – divide by 2.0 instead of 2 to avoid integer division");
            t.expectEquals(5.0, t.call("average", 4, 6), "average(4, 6)");
        });
    }
}
