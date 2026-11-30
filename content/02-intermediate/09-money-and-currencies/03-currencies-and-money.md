---
title: Currencies and a Money Type
minutes: 9
summary: |-
  - An amount without a currency is incomplete. `java.util.Currency` represents **ISO 4217** currencies: `Currency.getInstance("EUR")`.
  - `getDefaultFractionDigits()` gives the minor units: EUR 2, JPY 0, BHD 3 – never assume 2.
  - Model money as a **value object**: `record Money(BigDecimal amount, Currency currency)` that validates the scale and refuses to mix currencies.
  - Conversion needs an **exchange rate** with a source and a date (e.g. ECB reference rates); round the result to the target currency.
  - JSR 354 (`javax.money`, reference implementation **Moneta**) is a ready-made money library.

  ```java
  record Money(BigDecimal amount, Currency currency) {
      Money plus(Money other) { /* same currency only */ }
  }
  ```
quiz:
  - question: How many decimal places does an amount in Japanese yen (JPY) have?
    options: ['0', '2', '3', 'It depends on the amount']
    answer: 0
  - question: 'What should `Money.of("10.00", "EUR").plus(Money.of("5.00", "USD"))` do?'
    options: ['Return 15.00 EUR', 'Return 15.00 USD', Throw an exception – adding different currencies needs an explicit conversion, Convert with a built-in fixed rate]
    answer: 2
  - question: Which information belongs to an exchange rate besides the two currencies and the factor?
    options: [The colour of the banknotes, The date or time it is valid for and its source, The customer's name, Nothing else]
    answer: 1
    explanation: Rates change every day. To reproduce a conversion later – for a customer complaint or an audit – you must know which rate from which source was used.
exercise:
  example: ex-money-record
  title: A Money value object
  task: |
    Complete the record `Money` in `Money.java`:

    1. The **compact constructor** rejects amounts with more decimal places than the currency allows (`12.345 EUR`, `10.5 JPY`) with an `IllegalArgumentException` and otherwise brings the amount to exactly that scale: `12.5 EUR` → `12.50`, `7 BHD` → `7.000`.
    2. `plus` adds two amounts of the **same** currency; different currencies → `IllegalArgumentException`.
    3. `times` multiplies by a factor and rounds to the currency's decimal places with `RoundingMode.HALF_EVEN`.

    Tip: `amount.stripTrailingZeros().scale()` tells you how many decimal places an amount really needs.
  checks:
    scale: The amount always has the currency's number of decimal places
    too-precise: Amounts with too many decimal places are rejected
    plus: '`plus` adds amounts of the same currency and rejects different ones'
    times: '`times` rounds with `HALF_EVEN` to the currency''s decimal places'
---

# Currencies and a Money Type

"412.50" – euros? Swiss francs? Dollars? An amount without a currency is a bug waiting to happen, and international insurers and banks handle many currencies: foreign-currency accounts, claims abroad, reinsurance contracts in USD.

## java.util.Currency and ISO 4217

Currencies are identified by **ISO 4217** codes: three letters like `EUR`, `USD`, `CHF`. The JDK knows them all:

```java
Currency eur = Currency.getInstance("EUR");
eur.getDefaultFractionDigits();          // 2
eur.getSymbol(Locale.GERMANY);           // "€"
eur.getDisplayName(Locale.ENGLISH);      // "Euro"
Currency.getInstance(Locale.SWITZERLAND); // CHF
```

The number of decimal places – the **minor units** – differs: most currencies have 2, the Japanese yen has 0, the Bahraini dinar 3. Code that hard-codes `setScale(2)` is wrong for some currencies:

::tryit{money-currencies}

## A Money value object

Passing `BigDecimal` and `Currency` around separately invites mistakes: adding a USD amount to an EUR amount, or forgetting to round. The solution is a small **value object** that keeps them together and enforces the rules – a perfect use for a record:

```java
record Money(BigDecimal amount, Currency currency) {
    Money {
        // validate: not null, not more decimals than the currency allows; normalise the scale
    }

    Money plus(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("Cannot add " + other.currency + " to " + currency);
        }
        return new Money(amount.add(other.amount), currency);
    }
}
```

The benefits:

- **Type safety**: a method `Money premium()` documents its meaning better than `BigDecimal premium()`.
- **Invariants in one place**: every `Money` object has a currency and a valid scale – checked once in the constructor.
- **No mixing**: adding EUR and USD fails immediately instead of producing a meaningless number.
- **Value semantics**: records are immutable and compare by value – and because the scale is normalised, `equals` works too.

You build exactly this type in the exercise.

## Exchange rates

Converting between currencies needs an **exchange rate**. Treat it as data, never as a constant in the code:

```java
record ExchangeRate(Currency from, Currency to, BigDecimal rate, LocalDate date, String source) {
    Money convert(Money money) { … }   // multiply, then round to the target currency's digits
}
```

- Rates change continuously. Store **which** rate (source, date, maybe time) was used for each conversion – auditors and customers will ask.
- Common sources: the **ECB euro reference rates** (published once per working day), Bloomberg/Refinitiv feeds, or the bank's own trading rates with buy/sell spreads.
- Round the converted amount to the target currency's minor units, according to the business rule.
- Converting back and forth (EUR → USD → EUR) rarely returns the original amount – don't build logic that relies on it.

## JSR 354: the Money and Currency API

There is a standard API for all of this: **JSR 354** (`javax.money`) with the reference implementation **Moneta** (`org.javamoney:moneta`). It offers `MonetaryAmount`, currency units, rounding, formatting and exchange-rate providers (including ECB rates). It was never added to the JDK, so it's an extra dependency. Many projects use it; many others prefer a small home-grown `Money` record like the one above, which covers 90 % of the needs with 30 lines of code and no dependency. Either way: one money type, used everywhere in the domain.
