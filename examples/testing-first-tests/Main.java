// The code under test: a German insurance premium plus 19 % insurance tax.
BigDecimal grossPremium(BigDecimal netPremium) {
    if (netPremium.signum() < 0) {
        throw new IllegalArgumentException("Premium must not be negative: " + netPremium);
    }
    // Bug: DOWN cuts off digits – commercial rounding is HALF_UP. Fix it and press Run again.
    return netPremium.multiply(new BigDecimal("1.19")).setScale(2, RoundingMode.DOWN);
}

// --- The tests: each one follows Arrange – Act – Assert ---

void addsInsuranceTax() {
    BigDecimal net = new BigDecimal("100.00");               // Arrange

    BigDecimal gross = grossPremium(net);                     // Act

    assertEquals(new BigDecimal("119.00"), gross);            // Assert
}

void roundsCommercially() {
    BigDecimal gross = grossPremium(new BigDecimal("99.99")); // 99.99 × 1.19 = 118.9881

    assertEquals(new BigDecimal("118.99"), gross);
}

void rejectsNegativePremium() {
    assertThrows(IllegalArgumentException.class, () -> grossPremium(new BigDecimal("-1.00")));
}

void main() {
    test("adds 19 % insurance tax", this::addsInsuranceTax);
    test("rounds commercially to cents", this::roundsCommercially);
    test("rejects a negative premium", this::rejectsNegativePremium);
    IO.println(passed + " passed, " + failed + " failed");
}

// --- A tiny test framework: roughly what JUnit does for you ---

int passed = 0;
int failed = 0;

void test(String name, Runnable body) {
    try {
        body.run();
        passed++;
        IO.println("PASS  " + name);
    } catch (AssertionError e) {
        failed++;
        IO.println("FAIL  " + name + " – " + e.getMessage());
    }
}

void assertEquals(Object expected, Object actual) {
    if (!Objects.equals(expected, actual)) {
        throw new AssertionError("expected: <" + expected + "> but was: <" + actual + ">");
    }
}

void assertThrows(Class<? extends Throwable> expected, Runnable body) {
    try {
        body.run();
    } catch (Throwable e) {
        if (expected.isInstance(e)) {
            return;
        }
        throw new AssertionError("expected " + expected.getSimpleName() + " but got " + e);
    }
    throw new AssertionError("expected " + expected.getSimpleName() + " but nothing was thrown");
}
