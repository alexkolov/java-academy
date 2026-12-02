void main() {
    String input = " de89 3704 0044 0532 0130 00 ";
    IO.println("Compact: " + compact(input));
    IO.println("Country: " + countryCode(input));
    IO.println("Bank code: " + bankCode(input));
    IO.println("Masked: " + masked(input));
}

String compact(String iban) {
    return iban.strip().replace(" ", "").toUpperCase();
}

String countryCode(String iban) {
    return compact(iban).substring(0, 2);
}

String bankCode(String iban) {
    return compact(iban).substring(4, 12);
}

String masked(String iban) {
    String c = compact(iban);
    return c.substring(0, 4) + " **** " + c.substring(c.length() - 4);
}
