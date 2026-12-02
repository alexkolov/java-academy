public class Account {
    private final String iban;
    private long balanceCents;          // rule: never below zero

    Account(String iban) {
        this.iban = iban;
    }

    void deposit(long amountCents) {
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Deposit must be positive: " + amountCents);
        }
        balanceCents += amountCents;
    }

    void withdraw(long amountCents) {
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Withdrawal must be positive: " + amountCents);
        }
        if (amountCents > balanceCents) {
            throw new IllegalStateException("Insufficient funds on " + iban);
        }
        balanceCents -= amountCents;
    }

    // A getter: read access only. There is deliberately no setBalanceCents(...).
    long getBalanceCents() {
        return balanceCents;
    }

    String getIban() {
        return iban;
    }
}
