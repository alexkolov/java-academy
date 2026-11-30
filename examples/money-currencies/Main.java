// java.util.Currency knows the ISO 4217 codes and how many minor units each currency has.

record Money(BigDecimal amount, Currency currency) {
    @Override
    public String toString() {
        return amount.toPlainString() + " " + currency.getCurrencyCode();
    }
}

/** An exchange rate is data with a source and a date – never a hard-coded constant. */
record ExchangeRate(Currency from, Currency to, BigDecimal rate, LocalDate date, String source) {
    Money convert(Money money) {
        if (!money.currency().equals(from)) {
            throw new IllegalArgumentException("Rate is for " + from + ", not " + money.currency());
        }
        BigDecimal converted = money.amount().multiply(rate)
                .setScale(to.getDefaultFractionDigits(), RoundingMode.HALF_EVEN);
        return new Money(converted, to);
    }
}

void main() {
    IO.println("code  digits  symbol (de-DE)  name");
    for (String code : List.of("EUR", "USD", "CHF", "GBP", "JPY", "BHD")) {
        Currency c = Currency.getInstance(code);
        IO.println("%-5s %-7d %-15s %s".formatted(code, c.getDefaultFractionDigits(),
                c.getSymbol(Locale.GERMANY), c.getDisplayName(Locale.ENGLISH)));
    }

    IO.println();
    Currency eur = Currency.getInstance("EUR");
    Currency usd = Currency.getInstance("USD");
    Currency jpy = Currency.getInstance("JPY");
    // Example rates for illustration – real rates come from a rate service (e.g. ECB reference rates).
    var eurUsd = new ExchangeRate(eur, usd, new BigDecimal("1.0832"), LocalDate.of(2026, 11, 27), "example");
    var eurJpy = new ExchangeRate(eur, jpy, new BigDecimal("163.47"), LocalDate.of(2026, 11, 27), "example");

    Money claim = new Money(new BigDecimal("1250.00"), eur);
    IO.println(claim + " -> " + eurUsd.convert(claim) + "  (rate " + eurUsd.rate() + " of " + eurUsd.date() + ")");
    IO.println(claim + " -> " + eurJpy.convert(claim) + "  (JPY has no minor unit)");
}
