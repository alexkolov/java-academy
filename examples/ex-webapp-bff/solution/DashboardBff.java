import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * The dashboard endpoint of a Backend for Frontend – GET /bff/dashboard – without Spring.
 * It calls the downstream services and shapes their answers into one Dashboard for the UI.
 */
class DashboardBff {
    private final AccountClient accountClient;
    private final PolicyClient policyClient;

    DashboardBff(AccountClient accountClient, PolicyClient policyClient) {
        this.accountClient = accountClient;
        this.policyClient = policyClient;
    }

    /** "DE89370400440532013000" or "DE89 3704 0044 0532 0130 00" → "DE89 **** 3000" */
    static String maskIban(String iban) {
        String compact = iban.replace(" ", "");
        return compact.substring(0, 4) + " **** " + compact.substring(compact.length() - 4);
    }

    Dashboard dashboard(String customerId) {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<List<Account>> accountCall = executor.submit(() -> accountClient.accounts(customerId));
            Future<List<Policy>> policyCall = executor.submit(() -> policyClient.policies(customerId));

            List<String> unavailable = new ArrayList<>();
            List<Account> accounts = await(accountCall, "accounts", unavailable);
            List<Policy> policies = await(policyCall, "policies", unavailable);

            List<Dashboard.AccountTile> accountTiles = accounts == null ? List.of() : accounts.stream()
                    .map(a -> new Dashboard.AccountTile(maskIban(a.iban()), a.name(), a.balance()))
                    .toList();
            List<Dashboard.PolicyTile> policyTiles = policies == null ? List.of() : policies.stream()
                    .filter(p -> p.status().equals("ACTIVE"))
                    .map(p -> new Dashboard.PolicyTile(p.number(), p.product(), p.yearlyPremium()))
                    .toList();

            BigDecimal totalBalance = accounts == null ? null : accountTiles.stream()
                    .map(Dashboard.AccountTile::balance).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalYearlyPremium = policies == null ? null : policyTiles.stream()
                    .map(Dashboard.PolicyTile::yearlyPremium).reduce(BigDecimal.ZERO, BigDecimal::add);

            return new Dashboard(accountTiles, totalBalance, policyTiles, totalYearlyPremium, List.copyOf(unavailable));
        }
    }

    /** Waits for one downstream call; a failure marks the section as unavailable instead of failing everything. */
    private static <T> T await(Future<T> call, String section, List<String> unavailable) {
        try {
            return call.get();
        } catch (ExecutionException e) {
            unavailable.add(section);           // in a real BFF: log e.getCause() with the correlation id
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            unavailable.add(section);
            return null;
        }
    }
}
