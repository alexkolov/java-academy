void main() {
    // Widening: automatic, nothing is lost
    int premium = 480;
    long total = premium;          // int fits into long
    double exact = premium;        // int fits into double
    IO.println("long: " + total + ", double: " + exact);

    // Narrowing: you must cast, and you may lose information
    double rate = 3.99;
    int truncated = (int) rate;    // cuts off the decimals – no rounding!
    IO.println("(int) 3.99 = " + truncated);
    IO.println("Math.round(3.99) = " + Math.round(rate));

    // Overflow: int ends at about 2.1 billion and silently wraps around
    int max = Integer.MAX_VALUE;
    IO.println("Integer.MAX_VALUE     = " + max);
    IO.println("Integer.MAX_VALUE + 1 = " + (max + 1));
    IO.println("as long: " + ((long) max + 1));

    // double is binary – many decimal fractions are not exact
    IO.println("0.1 + 0.2 = " + (0.1 + 0.2));
    IO.println("0.1 + 0.2 == 0.3? " + (0.1 + 0.2 == 0.3));
}
