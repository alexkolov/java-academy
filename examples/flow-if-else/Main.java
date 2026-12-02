void main() {
    int amount = Integer.parseInt(IO.readln("Claim amount in EUR: "));

    if (amount <= 0) {
        IO.println("Invalid amount.");
    } else if (amount < 500) {
        IO.println("Small claim – paid automatically.");
    } else if (amount < 5000) {
        IO.println("Medium claim – a clerk checks it.");
    } else {
        IO.println("Large claim – an expert visits the site.");
    }

    // The ternary operator picks one of two values.
    String priority = amount >= 5000 ? "high" : "normal";
    IO.println("Priority: " + priority);
}
