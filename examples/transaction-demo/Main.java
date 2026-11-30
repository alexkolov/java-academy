// A money transfer has two steps: debit one account, credit the other.
// If something fails in between, a transaction makes sure that NEITHER step stays.

class Account {
    final String owner;
    long balance;            // in euros, kept simple
    final boolean blocked;

    Account(String owner, long balance, boolean blocked) {
        this.owner = owner;
        this.balance = balance;
        this.blocked = blocked;
    }
}

void transfer(Account from, Account to, long amount) {
    from.balance -= amount;                                   // step 1: debit
    if (to.blocked) {
        throw new IllegalStateException(to.owner + "'s account is blocked");
    }
    to.balance += amount;                                     // step 2: credit
}

void transferInTransaction(Account from, Account to, long amount) {
    long fromBefore = from.balance;                           // "begin transaction"
    long toBefore = to.balance;
    try {
        transfer(from, to, amount);
        IO.println("commit");
    } catch (RuntimeException e) {
        from.balance = fromBefore;                            // "rollback": undo everything
        to.balance = toBefore;
        IO.println("rollback – " + e.getMessage());
    }
}

void show(Account a, Account b) {
    IO.println("  " + a.owner + ": " + a.balance + " EUR, " + b.owner + ": " + b.balance + " EUR, total: " + (a.balance + b.balance));
}

void main() {
    IO.println("Without a transaction:");
    var ada = new Account("Ada", 1000, false);
    var bob = new Account("Bob", 0, true);   // try false here
    try {
        transfer(ada, bob, 300);
    } catch (IllegalStateException e) {
        IO.println("error – " + e.getMessage());
    }
    show(ada, bob);   // 300 EUR have vanished!

    IO.println("With a transaction:");
    ada = new Account("Ada", 1000, false);
    bob = new Account("Bob", 0, true);
    transferInTransaction(ada, bob, 300);
    show(ada, bob);
}
