public record Transfer(String fromIban, String toIban, long amountCents) {

    public Transfer {
        if (fromIban == null || fromIban.isBlank() || toIban == null || toIban.isBlank()) {
            throw new IllegalArgumentException("Both IBANs are required");
        }
        fromIban = fromIban.replace(" ", "").toUpperCase();
        toIban = toIban.replace(" ", "").toUpperCase();
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Amount must be positive: " + amountCents);
        }
        if (fromIban.equals(toIban)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
    }

    public Transfer reversed() {
        return new Transfer(toIban, fromIban, amountCents);
    }
}
