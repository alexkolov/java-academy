// Why money must never be a double – and what BigDecimal does differently.

void main() {
    IO.println("double:");
    IO.println("  0.1 + 0.2     = " + (0.1 + 0.2));
    IO.println("  1.10 - 1.00   = " + (1.10 - 1.00));
    double total = 0;
    for (int i = 0; i < 10; i++) {
        total += 0.10;                       // ten payments of 10 cents
    }
    IO.println("  10 x 0.10     = " + total);
    IO.println("  total == 1.0? " + (total == 1.0));

    IO.println();
    IO.println("BigDecimal:");
    BigDecimal sum = BigDecimal.ZERO;
    for (int i = 0; i < 10; i++) {
        sum = sum.add(new BigDecimal("0.10")); // add returns a NEW object
    }
    IO.println("  10 x 0.10     = " + sum);
    IO.println("  1.10 - 1.00   = " + new BigDecimal("1.10").subtract(new BigDecimal("1.00")));

    IO.println();
    IO.println("Pitfalls:");
    IO.println("  new BigDecimal(0.1)   = " + new BigDecimal(0.1));     // the double's real value
    IO.println("  BigDecimal.valueOf(0.1) = " + BigDecimal.valueOf(0.1));
    BigDecimal two = new BigDecimal("2.0");
    BigDecimal twoCents = new BigDecimal("2.00");
    IO.println("  2.0 equals 2.00?      " + two.equals(twoCents));       // false: scale differs
    IO.println("  2.0 compareTo 2.00    " + two.compareTo(twoCents));    // 0: same value
    IO.println("  scale of 2.00         " + twoCents.scale());

    BigDecimal premium = new BigDecimal("100.00");
    premium.add(new BigDecimal("5.00"));     // result thrown away!
    IO.println("  premium after add()   " + premium + "   (immutable – use the return value)");
}
