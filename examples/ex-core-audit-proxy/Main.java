import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

class Main {
    public static void main(String[] args) {
        List<String> log = new ArrayList<>();
        AccountService accounts = AuditProxy.audited(AccountService.class, new InMemoryAccountService(), log);

        accounts.transfer("DE01", "DE02", new BigDecimal("100.00"));
        IO.println("DE02 now has " + accounts.balance("DE02"));
        try {
            accounts.transfer("DE02", "DE01", new BigDecimal("999.00"));
        } catch (IllegalStateException e) {
            IO.println("Rejected: " + e.getMessage());
        }

        IO.println("Audit log:");
        log.forEach(entry -> IO.println("  " + entry));
    }
}
