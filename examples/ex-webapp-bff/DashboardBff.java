import java.util.List;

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
        // TODO 1: remove spaces, then keep the first 4 and the last 4 characters: "DE89 **** 3000"
        return iban;
    }

    Dashboard dashboard(String customerId) {
        // TODO 2: call both services IN PARALLEL – e.g. submit both calls to
        //         Executors.newVirtualThreadPerTaskExecutor() and then wait for both futures.
        // TODO 3: accounts → AccountTile(maskIban(iban), name, balance), totalBalance = sum of the balances
        //         policies → only status "ACTIVE" → PolicyTile(number, product, yearlyPremium),
        //         totalYearlyPremium = sum of their yearly premiums (use BigDecimal, never double)
        // TODO 4: if a call fails (the future throws an ExecutionException), don't fail the whole dashboard:
        //         that section gets an empty list and a null total, and its name ("accounts" or "policies")
        //         goes into unavailable – in that order.
        return new Dashboard(List.of(), null, List.of(), null, List.of());
    }
}
