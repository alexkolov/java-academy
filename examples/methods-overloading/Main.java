void main() {
    // Same name, different parameter lists – the compiler picks the matching one.
    IO.println(describe(1200));
    IO.println(describe(1200.5));
    IO.println(describe("POL-1001", 1200));

    // Small methods with one task each, combined into a bigger result.
    int base = 600;
    int total = base + ageSurcharge(22) + regionSurcharge("Berlin");
    IO.println("Total premium: " + total);
}

String describe(int amount) {
    return "Premium: " + amount + " EUR";
}

String describe(double amount) {
    return "Premium: " + amount + " EUR (with cents)";
}

String describe(String policyNumber, int amount) {
    return policyNumber + " – " + describe(amount);
}

// Pure methods: the result depends only on the parameters, nothing else changes.
int ageSurcharge(int age) {
    return age < 25 ? 300 : 0;
}

int regionSurcharge(String city) {
    return switch (city) {
        case "Berlin", "Hamburg" -> 120;
        case "Munich" -> 150;
        default -> 0;
    };
}
