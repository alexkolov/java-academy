// A service in plain Java: business rules for a bank transfer, in domain terms – no HTTP anywhere.

class Account {
    private final String iban;
    private BigDecimal balance;
    private final BigDecimal overdraftLimit;

    Account(String iban, String balance, String overdraftLimit) {
        this.iban = iban;
        this.balance = new BigDecimal(balance);
        this.overdraftLimit = new BigDecimal(overdraftLimit);
    }

    String iban() { return iban; }
    BigDecimal balance() { return balance; }
    BigDecimal available() { return balance.add(overdraftLimit); }
    void withdraw(BigDecimal amount) { balance = balance.subtract(amount); }
    void deposit(BigDecimal amount) { balance = balance.add(amount); }
}

// Domain exceptions: they name the business problem, not the HTTP status.
class AccountNotFoundException extends RuntimeException {
    AccountNotFoundException(String iban) { super("Unknown account " + iban); }
}

class InsufficientFundsException extends RuntimeException {
    InsufficientFundsException(String iban) { super("Not enough money on " + iban); }
}

class AccountRepository {                                   // [interface AccountRepository extends JpaRepository<…>]
    private final Map<String, Account> accounts = new HashMap<>();

    void save(Account account) { accounts.put(account.iban(), account); }

    Optional<Account> findByIban(String iban) { return Optional.ofNullable(accounts.get(iban)); }
}

record TransferResult(String from, BigDecimal newBalance) {}

class TransferService {                                     // [@Service]
    private final AccountRepository accounts;

    TransferService(AccountRepository accounts) {           // constructor injection
        this.accounts = accounts;
    }

    // [@Transactional] – in Spring, both bookings commit together or not at all
    TransferResult transfer(String fromIban, String toIban, BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        Account from = accounts.findByIban(fromIban).orElseThrow(() -> new AccountNotFoundException(fromIban));
        Account to = accounts.findByIban(toIban).orElseThrow(() -> new AccountNotFoundException(toIban));
        if (from.available().compareTo(amount) < 0) {
            throw new InsufficientFundsException(fromIban);
        }
        from.withdraw(amount);
        to.deposit(amount);
        return new TransferResult(fromIban, from.balance());
    }
}

void main() {
    var repository = new AccountRepository();
    repository.save(new Account("DE01", "500.00", "200.00"));
    repository.save(new Account("DE02", "50.00", "0.00"));
    var service = new TransferService(repository);

    IO.println(service.transfer("DE01", "DE02", new BigDecimal("650.00")));

    // The same service, called by a controller, a batch job or a test – each decides what an error means.
    for (String to : List.of("DE02", "DE99")) {
        try {
            service.transfer("DE01", to, new BigDecimal("100.00"));
        } catch (InsufficientFundsException | AccountNotFoundException e) {
            IO.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
