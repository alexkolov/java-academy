void main() {
    List<String> numbers = List.of("POL-1001", "TMP-17", "POL-1002", "POL-1001");
    IO.println("Valid: " + validPolicies(numbers));
    IO.println("Without duplicates: " + withoutDuplicates(numbers));

    List<Integer> amounts = List.of(250, 1200, 80, 4300);
    IO.println("Sum: " + sum(amounts));
    IO.println("Large claims: " + largeClaims(amounts, 1000));
}

List<String> validPolicies(List<String> numbers) {
    List<String> result = new ArrayList<>();
    for (String number : numbers) {
        if (number.startsWith("POL-")) {
            result.add(number);
        }
    }
    return result;
}

List<String> withoutDuplicates(List<String> values) {
    List<String> result = new ArrayList<>();
    for (String value : values) {
        if (!result.contains(value)) {
            result.add(value);
        }
    }
    return result;
}

int sum(List<Integer> amounts) {
    int total = 0;
    for (int amount : amounts) {
        total += amount;
    }
    return total;
}

List<Integer> largeClaims(List<Integer> amounts, int limit) {
    List<Integer> result = new ArrayList<>();
    for (int amount : amounts) {
        if (amount >= limit) {
            result.add(amount);
        }
    }
    return result;
}
