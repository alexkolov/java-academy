final class Checks {
    static void define(CheckKit t) {
        t.check("monthly", () -> {
            t.expectEquals(100.0, t.call("monthlyPremium", 1200.0), "monthlyPremium(1200.0)");
            t.expectEquals(7.5, t.call("monthlyPremium", 90.0), "monthlyPremium(90.0)");
        });
        t.check("interest", () -> {
            t.expectEquals(20.0, t.call("yearlyInterest", 1000.0, 2.0), "yearlyInterest(1000.0, 2.0)");
            t.expectEquals(37.5, t.call("yearlyInterest", 2500.0, 1.5), "yearlyInterest(2500.0, 1.5)");
        });
        t.check("surcharge", () -> {
            t.expectEquals(300, t.call("youngDriverSurcharge", 19), "youngDriverSurcharge(19)");
            t.expectEquals(300, t.call("youngDriverSurcharge", 24), "youngDriverSurcharge(24) – 24 is still under 25");
            t.expectEquals(0, t.call("youngDriverSurcharge", 25), "youngDriverSurcharge(25) – 25 is not under 25");
            t.expectEquals(0, t.call("youngDriverSurcharge", 60), "youngDriverSurcharge(60)");
        });
        t.check("total", () -> {
            t.expectEquals(1100, t.call("totalPremium", 800, 22), "totalPremium(800, 22)");
            t.expectEquals(800, t.call("totalPremium", 800, 40), "totalPremium(800, 40)");
        });
    }
}
