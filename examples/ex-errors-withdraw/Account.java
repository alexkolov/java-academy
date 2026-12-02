public class Account {
    private final String iban;
    private long balanceCents;

    Account(String iban, long balanceCents) {
        this.iban = iban;
        this.balanceCents = balanceCents;
    }

    // TODO 2: throw an IllegalArgumentException("Amount must be positive") for zero or negative amounts.
    // TODO 3: throw an InsufficientFundsException if the amount is larger than the balance, with the message
    //         "Insufficient funds on <iban>: balance <balance> cents, requested <amount> cents".
    //         The balance must stay unchanged when the withdrawal is refused.
    void withdraw(long amountCents) {
        balanceCents -= amountCents;
    }

    long balanceCents() {
        return balanceCents;
    }
}
