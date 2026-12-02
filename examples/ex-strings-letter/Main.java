void main() {
    IO.println(amount(1234.5));
    IO.println(row("Car", 480));
    IO.println(row("Household", 89.9));
    IO.println(initials("Ada", "Lovelace"));
    IO.print(letter("Ada Lovelace", "KFZ-0042", 1234.5));
}

// TODO: two decimals with thousands separators, then " EUR".
// amount(1234.5) -> "1,234.50 EUR"   (hint: %,.2f)
String amount(double value) {
    return "" + value;
}

// TODO: the label left-aligned in 10 characters, the value right-aligned in 10 characters
// with 2 decimals. row("Car", 480) -> "Car           480.00"   (hint: %-10s and %10.2f)
String row(String label, double value) {
    return label + value;
}

// TODO: use a StringBuilder to build the initials with dots: initials("Ada", "Lovelace") -> "A.L."
String initials(String firstName, String lastName) {
    var sb = new StringBuilder();
    return sb.toString();
}

// TODO: return exactly these three lines (each ends with a line break), using a text block:
// Dear Ada Lovelace,
// your policy KFZ-0042 is renewed.
// New premium: 1,234.50 EUR
String letter(String name, String policy, double premium) {
    return "Dear " + name;
}
