final class Checks {
    static void define(CheckKit t) {
        t.check("grows", () -> {
            t.expectEquals(9, t.call("yearsUntil", 1000.0, 5.0, 1500.0), "yearsUntil(1000, 5, 1500)");
            t.expectEquals(24, t.call("yearsUntil", 5000.0, 3.0, 10000.0), "yearsUntil(5000, 3, 10000)");
            t.expectEquals(2, t.call("yearsUntil", 100.0, 50.0, 225.0), "yearsUntil(100, 50, 225) – exactly reaching the target counts");
        });
        t.check("already-there", () -> {
            t.expectEquals(0, t.call("yearsUntil", 2000.0, 4.0, 1500.0), "yearsUntil(2000, 4, 1500) – the target is already reached");
            t.expectEquals(0, t.call("yearsUntil", 1500.0, 4.0, 1500.0), "yearsUntil(1500, 4, 1500)");
        });
        t.check("no-interest", 3000, () -> {
            t.expectEquals(-1, t.call("yearsUntil", 1000.0, 0.0, 1500.0), "yearsUntil(1000, 0, 1500) – without interest the loop would never end");
            t.expectEquals(-1, t.call("yearsUntil", 1000.0, -2.0, 1500.0), "yearsUntil(1000, -2, 1500)");
        });
    }
}
