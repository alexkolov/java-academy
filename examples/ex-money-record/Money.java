import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

/** An amount of money in one currency. Immutable, like BigDecimal itself. */
record Money(BigDecimal amount, Currency currency) {

    Money {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        // TODO 1: more decimal places than the currency allows (EUR 2, JPY 0)?
        //         -> throw new IllegalArgumentException(…)
        // TODO 2: otherwise bring the amount to exactly that scale: 12.5 EUR -> 12.50
    }

    static Money of(String amount, String currencyCode) {
        return new Money(new BigDecimal(amount), Currency.getInstance(currencyCode));
    }

    Money plus(Money other) {
        // TODO 3: different currencies -> IllegalArgumentException; else add the amounts
        return this;
    }

    Money times(BigDecimal factor) {
        // TODO 4: multiply and round to the currency's decimal places with RoundingMode.HALF_EVEN
        return this;
    }
}
