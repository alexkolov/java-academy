void main() {
    String holder = "Ada Lovelace";
    int policies = 3;
    double premium = 1234.5;
    long portfolio = 12500000;

    // formatted: placeholders %s (anything), %d (whole number), %.2f (2 decimals)
    IO.println("%s has %d policies, premium %.2f EUR".formatted(holder, policies, premium));

    // %,d and %,.2f add thousands separators
    IO.println(String.format("Portfolio: %,d EUR", portfolio));
    IO.println(String.format("Premium:   %,.2f EUR", premium));

    // Widths line up columns: %-10s left-aligned, %10.2f right-aligned
    IO.println("%-10s|%10.2f|".formatted("Car", 480.0));
    IO.println("%-10s|%10.2f|".formatted("Household", 89.9));

    // Text block: multi-line text, indentation is removed automatically
    String letter = """
            Dear %s,

            your premium for next year is %.2f EUR.
            Kind regards
            """.formatted(holder, premium);
    IO.print(letter);

    // StringBuilder: build a string step by step
    var sb = new StringBuilder();
    sb.append("Policies: ").append(policies);
    sb.append(", holder: ").append(holder);
    IO.println(sb.toString());
}
