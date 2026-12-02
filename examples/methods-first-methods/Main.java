void main() {
    double yearly = 1200.0;

    // Call the methods below – and use what they return.
    double monthly = monthlyPremium(yearly);
    IO.println("Monthly premium: " + monthly);

    printLine();
    IO.println("Adult? " + isAdult(17));
    IO.println("Adult? " + isAdult(42));
    printLine();

    // Try it: add a method `double quarterlyPremium(double yearly)` and call it here.
}

// Takes a value (parameter), computes something and gives it back (return value).
double monthlyPremium(double yearlyPremium) {
    return yearlyPremium / 12;
}

boolean isAdult(int age) {
    return age >= 18;
}

// void: does something, but returns nothing.
void printLine() {
    IO.println("--------------------");
}
