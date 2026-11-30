import java.util.List;

/** Model: the business layer. In Spring this would be a @Service. */
class AccountService {
    private final List<Account> accounts = List.of(
            new Account("DE01", "Ada Lovelace", 500),
            new Account("DE02", "Linus Torvalds", 1200));

    /** Returns the account with this number, or null if there is none. */
    Account find(String number) {
        for (Account account : accounts) {
            if (account.number().equals(number)) {
                return account;
            }
        }
        return null;
    }
}
