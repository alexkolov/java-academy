final class Checks {
    static void define(CheckKit t) {
        t.check("young", () -> {
            t.expectEquals(20, t.call("surchargePercent", 18, false), "surchargePercent(18, false)");
            t.expectEquals(20, t.call("surchargePercent", 24, false), "surchargePercent(24, false)");
        });
        t.check("standard", () -> {
            t.expectEquals(0, t.call("surchargePercent", 40, false), "surchargePercent(40, false)");
        });
        t.check("senior", () -> {
            t.expectEquals(10, t.call("surchargePercent", 70, false), "surchargePercent(70, false)");
        });
        t.check("boundaries", () -> {
            t.expectEquals(0, t.call("surchargePercent", 25, false), "surchargePercent(25, false) – 25 is no longer 'under 25'");
            t.expectEquals(0, t.call("surchargePercent", 64, false), "surchargePercent(64, false)");
            t.expectEquals(10, t.call("surchargePercent", 65, false), "surchargePercent(65, false) – 65 counts as '65 or older'");
        });
        t.check("claim", () -> {
            t.expectEquals(15, t.call("surchargePercent", 40, true), "surchargePercent(40, true) – the claim adds 15 to 0");
            t.expectEquals(35, t.call("surchargePercent", 22, true), "surchargePercent(22, true) – the claim adds 15 to 20");
            t.expectEquals(25, t.call("surchargePercent", 80, true), "surchargePercent(80, true) – the claim adds 15 to 10");
        });
        t.check("customer-type", () -> {
            t.expectEquals("young driver", t.call("customerType", 19), "customerType(19)");
            t.expectEquals("standard", t.call("customerType", 25), "customerType(25)");
        });
    }
}
