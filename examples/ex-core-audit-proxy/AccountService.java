import java.math.BigDecimal;

/** The interface the proxy implements – in Spring, this would be your service's interface. */
interface AccountService {
    BigDecimal balance(String iban);

    void transfer(String fromIban, String toIban, BigDecimal amount);
}
