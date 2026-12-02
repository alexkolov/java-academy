void main() {
    double balance = 1000.0;   // real banking code uses BigDecimal – see Intermediate
    double rate = 0.03;        // 3 % interest per year

    for (int year = 1; year <= 5; year++) {
        balance = balance + balance * rate;
        IO.println("Year " + year + ": " + "%.2f".formatted(balance) + " EUR");
    }

    // Counting down, in steps of 2
    for (int i = 10; i > 0; i -= 2) {
        IO.print(i + " ");
    }
    IO.println();
}
