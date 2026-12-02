import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Stands in for the bookings table. Blocked accounts reject bookings (e.g. after a sanctions hit). */
public class Ledger {
    private final Map<String, BigDecimal> balances = new HashMap<>();
    private final Set<String> blocked = new HashSet<>();
    private int bookings;

    public void book(String iban, BigDecimal amount) {
        if (blocked.contains(iban)) {
            throw new IllegalStateException("Account " + iban + " is blocked");
        }
        balances.merge(iban, amount, BigDecimal::add);
        bookings++;
    }

    public BigDecimal balance(String iban) {
        return balances.getOrDefault(iban, BigDecimal.ZERO);
    }

    public int bookings() {
        return bookings;
    }

    public void block(String iban) {
        blocked.add(iban);
    }

    public void unblock(String iban) {
        blocked.remove(iban);
    }
}
