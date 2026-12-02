void main() {
    IO.println(amount(1234.5));
    IO.println(row("Car", 480));
    IO.println(row("Household", 89.9));
    IO.println(initials("Ada", "Lovelace"));
    IO.print(letter("Ada Lovelace", "KFZ-0042", 1234.5));
}

String amount(double value) {
    return "%,.2f EUR".formatted(value);
}

String row(String label, double value) {
    return "%-10s%10.2f".formatted(label, value);
}

String initials(String firstName, String lastName) {
    var sb = new StringBuilder();
    sb.append(firstName.charAt(0)).append('.');
    sb.append(lastName.charAt(0)).append('.');
    return sb.toString();
}

String letter(String name, String policy, double premium) {
    return """
            Dear %s,
            your policy %s is renewed.
            New premium: %s
            """.formatted(name, policy, amount(premium));
}
