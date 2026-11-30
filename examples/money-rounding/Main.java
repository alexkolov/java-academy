// Rounding modes, division and a simple interest calculation.

void main() {
    IO.println("value      HALF_UP  HALF_EVEN  DOWN   CEILING");
    for (String value : List.of("2.345", "2.355", "2.3450001", "-2.345")) {
        BigDecimal v = new BigDecimal(value);
        IO.println("%-10s %-8s %-10s %-6s %s".formatted(value,
                v.setScale(2, RoundingMode.HALF_UP),
                v.setScale(2, RoundingMode.HALF_EVEN),
                v.setScale(2, RoundingMode.DOWN),
                v.setScale(2, RoundingMode.CEILING)));
    }

    IO.println();
    BigDecimal hundred = new BigDecimal("100.00");
    try {
        hundred.divide(new BigDecimal("3"));                 // 33.333… has no exact result
    } catch (ArithmeticException e) {
        IO.println("divide without rounding: " + e.getMessage());
    }
    IO.println("divide(3, 2, HALF_EVEN): " + hundred.divide(new BigDecimal("3"), 2, RoundingMode.HALF_EVEN));

    IO.println();
    // Interest on a fixed-term deposit: 10,000.00 EUR at 3.5 % p.a. for 92 days, day count ACT/365.
    BigDecimal principal = new BigDecimal("10000.00");
    BigDecimal rate = new BigDecimal("0.035");
    int days = 92;
    BigDecimal interest = principal.multiply(rate)
            .multiply(BigDecimal.valueOf(days))
            .divide(BigDecimal.valueOf(365), 2, RoundingMode.HALF_EVEN);  // round once, at the end
    IO.println("interest for " + days + " days: " + interest + " EUR");
}
