void main() {
    List<String> numbers = List.of("POL-1001", "TMP-17", "POL-1002", "POL-1001");
    IO.println("Valid: " + validPolicies(numbers));
    IO.println("Without duplicates: " + withoutDuplicates(numbers));

    List<Integer> amounts = List.of(250, 1200, 80, 4300);
    IO.println("Sum: " + sum(amounts));
    IO.println("Large claims: " + largeClaims(amounts, 1000));
}

// TODO: return a new list with only the numbers that start with "POL-", in the same order.
//       Hint: List<String> result = new ArrayList<>(); then add to it in a loop.
List<String> validPolicies(List<String> numbers) {
    return numbers;
}

// TODO: return a new list in which every value appears only once (first occurrence wins).
//       Hint: only add a value if the result does not contain it yet.
List<String> withoutDuplicates(List<String> values) {
    return new ArrayList<>();
}

// TODO: return the sum of all amounts (0 for an empty list)
int sum(List<Integer> amounts) {
    return 0;
}

// TODO: return a new list with the amounts that are greater than or equal to limit
List<Integer> largeClaims(List<Integer> amounts, int limit) {
    return new ArrayList<>();
}
