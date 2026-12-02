void main() {
    List<String> customers = new ArrayList<>(List.of("Weber", "Schmidt", "Bauer", "Meyer", "Koch"));

    // forEach with a lambda: "for each name, do this".
    customers.forEach(name -> IO.println("Hello, " + name));

    // The same with a method reference: IO::println means "call IO.println with each element".
    customers.forEach(IO::println);

    // removeIf: remove every element for which the condition is true.
    List<Integer> claims = new ArrayList<>(List.of(250, 1200, 80, 4300, 640));
    claims.removeIf(amount -> amount < 100);
    IO.println("Without small claims: " + claims);

    // sort with a Comparator: natural order, by length, reversed.
    customers.sort(Comparator.naturalOrder());
    IO.println("Alphabetical: " + customers);
    customers.sort(Comparator.comparing(name -> name.length()));
    IO.println("By length: " + customers);
    customers.sort(Comparator.comparing(String::length).reversed());
    IO.println("Longest first: " + customers);

    // A lambda with a block body needs { } and an explicit return.
    claims.sort((a, b) -> {
        // highest first: compare b with a instead of a with b
        return Integer.compare(b, a);
    });
    IO.println("Highest claim first: " + claims);

    // Maps have forEach too – the lambda gets two parameters.
    Map<String, Integer> tariffs = new TreeMap<>(Map.of("CAR", 480, "HOME", 210));
    tariffs.forEach((code, premium) -> IO.println(code + " costs " + premium));
}
