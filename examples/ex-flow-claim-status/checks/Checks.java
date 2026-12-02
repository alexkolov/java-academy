final class Checks {
    static void define(CheckKit t) {
        t.check("single-codes", () -> {
            t.expectEquals("Received", t.call("statusText", "NEW"), "statusText(\"NEW\")");
            t.expectEquals("Approved", t.call("statusText", "APP"), "statusText(\"APP\")");
            t.expectEquals("Rejected", t.call("statusText", "REJ"), "statusText(\"REJ\")");
        });
        t.check("shared-case", () -> {
            t.expectEquals("In review", t.call("statusText", "CHK"), "statusText(\"CHK\")");
            t.expectEquals("In review", t.call("statusText", "REV"), "statusText(\"REV\") – put both labels in one case: case \"CHK\", \"REV\" ->");
        });
        t.check("unknown", () -> {
            t.expectEquals("Unknown status", t.call("statusText", "XYZ"), "statusText(\"XYZ\") – the default case");
            t.expectEquals("Unknown status", t.call("statusText", "new"), "statusText(\"new\") – string cases are case-sensitive");
        });
        t.check("simple-fees", () -> {
            t.expectEquals(0, t.call("handlingFee", "GLASS", 300), "handlingFee(\"GLASS\", 300)");
            t.expectEquals(80, t.call("handlingFee", "THEFT", 2000), "handlingFee(\"THEFT\", 2000)");
            t.expectEquals(50, t.call("handlingFee", "STORM", 2000), "handlingFee(\"STORM\", 2000) – the default case");
        });
        t.check("yield-fees", () -> {
            t.expectEquals(100, t.call("handlingFee", "WATER", 5000), "handlingFee(\"WATER\", 5000)");
            t.expectEquals(250, t.call("handlingFee", "FIRE", 20000), "handlingFee(\"FIRE\", 20000)");
            t.expectEquals(100, t.call("handlingFee", "FIRE", 10000), "handlingFee(\"FIRE\", 10000) – exactly 10000 is not above 10000");
        });
    }
}
