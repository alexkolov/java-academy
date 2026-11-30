/** Model: a bank account. Balances are whole euros to keep the example simple. */
class Account {
    private final String number;
    private final String owner;
    private long balance;

    Account(String number, String owner, long balance) {
        this.number = number;
        this.owner = owner;
        this.balance = balance;
    }

    String number() {
        return number;
    }

    String owner() {
        return owner;
    }

    long balance() {
        return balance;
    }

    void deposit(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        balance += amount;
    }

    @Override
    public String toString() {
        return number + " (" + owner + ", " + balance + " EUR)";
    }
}
