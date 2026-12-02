void main() {
    String input = " de89 3704 0044 0532 0130 00 ";
    IO.println("Compact: " + compact(input));
    IO.println("Country: " + countryCode(input));
    IO.println("Bank code: " + bankCode(input));
    IO.println("Masked: " + masked(input));
}

// TODO: remove spaces at both ends AND all spaces inside, then make it upper case.
// " de89 3704 0044 0532 0130 00 " -> "DE89370400440532013000"
String compact(String iban) {
    return iban;
}

// TODO: the first two letters of the compact IBAN, e.g. "DE"
String countryCode(String iban) {
    return "";
}

// TODO: a German IBAN has the bank code at index 4 to 11 (8 digits), e.g. "37040044"
String bankCode(String iban) {
    return "";
}

// TODO: first 4 characters + " **** " + last 4 characters of the compact IBAN,
// e.g. "DE89 **** 3000"
String masked(String iban) {
    return "";
}
