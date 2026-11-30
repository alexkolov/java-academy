// A class is a blueprint: it bundles data (fields) and behavior (methods).
class Account {
    private final String owner;                  // private: only Account itself can touch it
    private BigDecimal balance = BigDecimal.ZERO;

    Account(String owner) {                      // constructor: runs when you call `new`
        this.owner = owner;
    }

    void deposit(BigDecimal amount) {
        if (amount.signum() <= 0) {              // the object protects its own rules
            throw new IllegalArgumentException("Amount must be positive, was " + amount);
        }
        balance = balance.add(amount);
    }

    String owner() {
        return owner;
    }

    BigDecimal balance() {
        return balance;
    }
}

void main() {
    Account ada = new Account("Ada");            // two objects of the same class,
    Account alan = new Account("Alan");          // each with its own balance

    ada.deposit(new BigDecimal("100.00"));
    ada.deposit(new BigDecimal("19.99"));
    alan.deposit(new BigDecimal("50.00"));

    IO.println(ada.owner() + ": " + ada.balance() + " EUR");
    IO.println(alan.owner() + ": " + alan.balance() + " EUR");

    try {
        ada.deposit(new BigDecimal("-5.00"));    // try changing this to a positive amount
    } catch (IllegalArgumentException e) {
        IO.println("Rejected: " + e.getMessage());
    }
}
