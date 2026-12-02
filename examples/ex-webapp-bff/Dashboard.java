import java.math.BigDecimal;
import java.util.List;

/**
 * The view model the customer portal's dashboard needs – exactly one JSON response from the BFF.
 *
 * @param totalBalance       sum of all balances, or null if the accounts are unavailable
 * @param totalYearlyPremium sum of the yearly premiums of the active policies, or null if the policies are unavailable
 * @param unavailable        the sections that could not be loaded: "accounts" and/or "policies"
 */
record Dashboard(List<AccountTile> accounts, BigDecimal totalBalance,
                 List<PolicyTile> policies, BigDecimal totalYearlyPremium,
                 List<String> unavailable) {

    record AccountTile(String maskedIban, String name, BigDecimal balance) {}

    record PolicyTile(String number, String product, BigDecimal yearlyPremium) {}
}
