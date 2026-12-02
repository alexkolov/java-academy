---
title: Formatting, Parsing and Storing Money
minutes: 8
summary: |-
  - Format for people with `NumberFormat.getCurrencyInstance(Locale.GERMANY)` → `1.234,56 €`; the locale decides separators and symbol position.
  - Parse input locale-aware into `BigDecimal` with `DecimalFormat` and `setParseBigDecimal(true)` – never via `double`.
  - In the database: `NUMERIC`/`DECIMAL` with enough precision (e.g. `NUMERIC(19,4)`) plus a `CHAR(3)` currency column; in JPA an `@Embeddable` money type.
  - In JSON: amount as a decimal string (`"412.50"`) or exact number plus `"currency": "EUR"` – never a binary floating-point type on either side.
  - Keep formatting at the edges (UI, documents); calculate and store with `BigDecimal` and ISO codes.
quiz:
  - question: How does `NumberFormat.getCurrencyInstance(Locale.GERMANY)` format 1234.56 EUR?
    options: ['`€1,234.56`', '`1.234,56 €`', '`1234.56 EUR`', '`EUR 1 234,56`']
    answer: 1
  - question: A German user types `1.234,56`. How do you turn it into a `BigDecimal`?
    options: ['`new BigDecimal("1.234,56")`', A German `DecimalFormat` with `setParseBigDecimal(true)`, '`Double.parseDouble` and then `BigDecimal.valueOf`', '`Integer.parseInt`']
    answer: 1
  - question: Which column type fits an amount of money in a relational database?
    options: ['`FLOAT`', '`DOUBLE PRECISION`', '`NUMERIC(19,4)` plus a currency column', '`VARCHAR(10)` with the formatted text']
    answer: 2
---

# Formatting, Parsing and Storing Money

Money moves through many layers: it's typed into a form, sent as JSON, calculated, stored in a database and printed on a policy document. At every boundary, the representation must be exact and unambiguous.

## Formatting for people

How an amount is written depends on the reader's **locale**: Germans write `1.234,56 €`, Americans `$1,234.56`, the Swiss `CHF 1’234.56`. `NumberFormat` knows these rules:

```java
NumberFormat format = NumberFormat.getCurrencyInstance(Locale.GERMANY);
format.format(new BigDecimal("1234.56"));   // "1.234,56 €"
```

If the currency of the amount differs from the locale's currency, set it explicitly – a German customer's USD account is still formatted the German way, but with a dollar sign:

::tryit{money-formatting}

> [!NOTE]
> The space between amount and `€` in the German format is a non-breaking space (U+00A0). Keep that in mind when you compare formatted strings in tests – better test the `BigDecimal` and test formatting separately.

Formatting belongs at the **edges** of the application: the UI, PDF documents, emails. Inside the application, amounts are `BigDecimal` (or `Money`) and currencies are ISO codes – never formatted strings.

## Parsing input

User input arrives as text in the user's format. `new BigDecimal("1.234,56")` fails, and `Double.parseDouble` brings back the floating-point problem. Use a locale-aware `DecimalFormat` that returns a `BigDecimal`:

```java
DecimalFormat parser = (DecimalFormat) NumberFormat.getNumberInstance(Locale.GERMANY);
parser.setParseBigDecimal(true);
BigDecimal amount = (BigDecimal) parser.parse("1.234,56");   // 1234.56
```

Note in the example that `"1234.56"` parsed with the German format gives `123456` – the dot is a thousands separator there. Validate input (range, number of decimal places) after parsing, and in web applications let the framework convert with the right locale.

## Storing in the database

Use an exact decimal type – `NUMERIC`/`DECIMAL` in PostgreSQL, Db2 and SQL Server, `NUMBER` in Oracle – never `FLOAT`/`DOUBLE`:

```sql
CREATE TABLE booking (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    amount    NUMERIC(19,4) NOT NULL,
    currency  CHAR(3)       NOT NULL,
    booked_at TIMESTAMP     NOT NULL
);
```

`NUMERIC(19,4)` holds 15 digits before and 4 after the decimal point – enough for amounts in all currencies plus intermediate precision. Always store the **currency** next to the amount, even if "we only have euros" today.

With JPA, map the pair as an `@Embeddable` value type, so every entity uses money the same way:

```java
@Embeddable
public record MonetaryAmount(
        @Column(name = "amount", precision = 19, scale = 4) BigDecimal amount,
        @Column(name = "currency", length = 3) String currency) {}

@Entity
public class Booking {
    @Id @GeneratedValue
    private Long id;

    @Embedded
    private MonetaryAmount value;
    // …
}
```

Records can be embeddables – unlike entities. Jakarta Persistence 3.2 standardizes this; it comes with Hibernate 7 in Spring Boot 4. Hibernate 6.2+ already supported records as embeddables as its own extension. Alternatively, an `AttributeConverter` maps a `Currency` field to its ISO code.

## Money in JSON APIs

JSON has only one number type, and many clients (JavaScript!) parse it into a binary `double`. Two safe conventions:

```json
{ "amount": "412.50", "currency": "EUR" }
```

```json
{ "amount": 412.50, "currency": "EUR" }
```

The first – the amount as a **string** – is the safest across all client languages and is used by many payment APIs. The second works if every client parses numbers exactly; Jackson maps JSON numbers to `BigDecimal` fields exactly. Some APIs use minor units as integers (`"amountMinor": 41250`). Whatever you choose: always send the currency, document the format in the API specification, and never let a `float` or `double` touch the amount on either side.

> [!TIP]
> A money checklist for code reviews: no `double`/`float` near amounts, every `BigDecimal` created from a String or `valueOf`, `compareTo` instead of `equals`, an explicit `RoundingMode` everywhere, the currency always next to the amount, and a test for the rounding rule.
