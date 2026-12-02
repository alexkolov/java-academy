void main() {
    // Claims reported per month, January to June.
    int[] claims = {12, 8, 15, 9, 11, 14};

    IO.println("Months: " + claims.length);
    IO.println("January: " + claims[0]);
    IO.println("June: " + claims[claims.length - 1]);

    claims[1] = 10;                       // correct February
    IO.println("February (corrected): " + claims[1]);

    // Classic for: you need the index.
    for (int i = 0; i < claims.length; i++) {
        IO.println("Month " + (i + 1) + ": " + claims[i]);
    }

    // Enhanced for: you only need the values.
    int total = 0;
    for (int count : claims) {
        total += count;
    }
    IO.println("Total: " + total);

    // An array with default values: 0 for numbers, false for boolean, null for objects.
    String[] policyNumbers = new String[3];
    policyNumbers[0] = "POL-1001";
    IO.println("Second policy number: " + policyNumbers[1]);

    // Try it: print claims[6] – there is no seventh month.
}
