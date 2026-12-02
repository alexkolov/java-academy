final class Checks {
    static void define(CheckKit t) {
        t.check("factorial-base", () -> {
            t.expectEquals(1L, t.call("factorial", 0), "factorial(0) – the base case");
            t.expectEquals(1L, t.call("factorial", 1), "factorial(1) – the base case");
        });
        t.check("factorial", () -> {
            t.expectEquals(120L, t.call("factorial", 5), "factorial(5)");
            t.expectEquals(2432902008176640000L, t.call("factorial", 20), "factorial(20) – use long for the result");
        });
        t.check("digit-sum", () -> {
            t.expectEquals(7, t.call("digitSum", 7), "digitSum(7) – a single digit");
            t.expectEquals(8, t.call("digitSum", 2024), "digitSum(2024)");
            t.expectEquals(45, t.call("digitSum", 123456789), "digitSum(123456789)");
        });
        t.check("power", () -> {
            t.expectEquals(1L, t.call("power", 5, 0), "power(5, 0) – anything to the power of 0 is 1");
            t.expectEquals(8L, t.call("power", 2, 3), "power(2, 3)");
            t.expectEquals(1024L, t.call("power", 2, 10), "power(2, 10)");
        });
    }
}
