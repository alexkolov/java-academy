void main() {
    int age = 23;
    int claims = 0;
    double balance = 250.0;

    // Relational operators produce a boolean.
    boolean young = age < 25;
    IO.println("young driver: " + young);
    IO.println("no claims: " + (claims == 0));

    // && – both must be true, || – at least one, ! – the opposite
    boolean discount = !young && claims == 0;
    IO.println("discount: " + discount);
    boolean review = young || claims > 2;
    IO.println("manual review: " + review);

    // Short-circuit: the right side runs only if it is still needed.
    // If claims were 0, claims > 0 is false and 1000 / claims is never computed.
    boolean expensive = claims > 0 && 1000 / claims > 300;
    IO.println("expensive claims: " + expensive);

    // Strings: compare the content with equals, never with ==
    String status = "OPEN";
    String input = new String("OPEN");      // a second, separate string object
    IO.println("status == input: " + (status == input));
    IO.println("status.equals(input): " + status.equals(input));

    IO.println("can pay 300: " + (balance >= 300));
}
