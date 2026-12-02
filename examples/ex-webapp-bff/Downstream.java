import java.math.BigDecimal;
import java.util.List;

/** What the downstream services return – full representations, more than the dashboard needs. */
record Account(String iban, String name, BigDecimal balance, String currency, String branch, String openedOn) {}

record Policy(String number, String product, BigDecimal yearlyPremium, String status, String startDate, String tariffCode) {}

/** Stands for a RestClient (or HTTP interface client) of the account service. */
interface AccountClient {
    List<Account> accounts(String customerId);
}

/** Stands for a RestClient (or HTTP interface client) of the policy service. */
interface PolicyClient {
    List<Policy> policies(String customerId);
}
