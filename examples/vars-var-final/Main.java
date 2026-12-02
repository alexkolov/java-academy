// A constant: final (can't change) + UPPER_SNAKE_CASE name
final double INSURANCE_TAX_RATE = 0.19;

void main() {
    var basePremium = 300.0;        // var: the compiler infers double
    var policyCount = 3;            // inferred as int
    var holder = "Ada Lovelace";    // inferred as String

    final int maxClaimsPerYear = 5; // a local value that never changes

    double tax = basePremium * INSURANCE_TAX_RATE;
    IO.println(holder + " has " + policyCount + " policies.");
    IO.println("Base premium: " + basePremium + ", tax: " + tax);
    IO.println("Max claims per year: " + maxClaimsPerYear);

    // Try it: uncomment the next line and press Run.
    // maxClaimsPerYear = 6;
}
