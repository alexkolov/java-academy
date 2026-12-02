import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/** The real bean. Leave it as it is – the audit belongs in the proxy, not in the business code. */
class InMemoryAccountService implements AccountService {
    private final Map<String, BigDecimal> balances = new HashMap<>();

    InMemoryAccountService() {
        balances.put("DE01", new BigDecimal("500.00"));
        balances.put("DE02", new BigDecimal("80.00"));
    }

    @Override
    public BigDecimal balance(String iban) {
        BigDecimal balance = balances.get(iban);
        if (balance == null) {
            throw new IllegalArgumentException("Unknown account " + iban);
        }
        return balance;
    }

    @Override
    public void transfer(String fromIban, String toIban, BigDecimal amount) {
        if (balance(fromIban).compareTo(amount) < 0) {   // self-invocation: not audited
            throw new IllegalStateException("Insufficient funds");
        }
        balances.put(fromIban, balance(fromIban).subtract(amount));
        balances.put(toIban, balance(toIban).add(amount));
    }
}
