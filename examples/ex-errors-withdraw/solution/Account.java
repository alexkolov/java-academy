public class Account {
    private final String iban;
    private long balanceCents;

    Account(String iban, long balanceCents) {
        this.iban = iban;
        this.balanceCents = balanceCents;
    }

    void withdraw(long amountCents) {
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (amountCents > balanceCents) {
            throw new InsufficientFundsException("Insufficient funds on " + iban + ": balance " + balanceCents
                    + " cents, requested " + amountCents + " cents");
        }
        balanceCents -= amountCents;
    }

    long balanceCents() {
        return balanceCents;
    }
}
