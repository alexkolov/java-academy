// Your test suite. Press Run to see which tests fail, then fix Premium.java.
// Good tests check the boundaries: the last age of one rule and the first age of the next.

void main() {
    test("24-year-old pays the surcharge", () -> expectPremium("125.00", 24));
    test("25-year-old pays the base premium", () -> expectPremium("100.00", 25));
    test("64-year-old pays the base premium", () -> expectPremium("100.00", 64));
    test("65-year-old gets the discount", () -> expectPremium("90.00", 65));
    test("17-year-old is rejected", () -> {
        try {
            Premium.yearly(new BigDecimal("100.00"), 17);
            throw new AssertionError("expected an IllegalArgumentException, but a premium was calculated");
        } catch (IllegalArgumentException expected) {
            // that's what we want
        }
    });
}

void expectPremium(String expected, int age) {
    BigDecimal actual = Premium.yearly(new BigDecimal("100.00"), age);
    if (!actual.equals(new BigDecimal(expected))) {
        throw new AssertionError("age " + age + ": expected <" + expected + "> but was <" + actual + ">");
    }
}

void test(String name, Runnable body) {
    try {
        body.run();
        IO.println("PASS  " + name);
    } catch (AssertionError e) {
        IO.println("FAIL  " + name + " – " + e.getMessage());
    }
}
