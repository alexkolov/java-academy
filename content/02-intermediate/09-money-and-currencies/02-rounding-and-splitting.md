---
title: Rounding and Splitting Amounts
minutes: 9
summary: |-
  - Round with `setScale(digits, RoundingMode)`. Always choose the mode explicitly – it is a business rule, not a technical detail.
  - `HALF_UP`: .5 rounds away from zero (commercial rounding, "kaufmännisches Runden"). `HALF_EVEN`: .5 rounds to the even neighbour (banker's rounding) – no upward bias over many values.
  - `divide` needs a scale and rounding mode: `a.divide(b, 2, RoundingMode.HALF_EVEN)` – otherwise 100/3 throws an `ArithmeticException`.
  - Calculate with full precision and **round once at the end**, at the point the business rules define.
  - Splitting an amount into parts: work in cents and distribute the remainder, so the parts add up exactly.

  ```java
  BigDecimal interest = principal.multiply(rate).multiply(BigDecimal.valueOf(days))
          .divide(BigDecimal.valueOf(365), 2, RoundingMode.HALF_EVEN);
  ```
quiz:
  - question: What is `new BigDecimal("2.345").setScale(2, RoundingMode.HALF_EVEN)`?
    options: ['`2.34`', '`2.35`', '`2.3`', 'An `ArithmeticException`']
    answer: 0
    explanation: Exactly halfway, `HALF_EVEN` rounds to the even neighbour – 4 is even. `HALF_UP` would give 2.35.
  - question: Why do many banking systems prefer `HALF_EVEN` for large numbers of calculations?
    options: [It is faster, Rounding errors cancel out on average instead of always going up, It is required by the Java compiler, It always rounds in the customer's favour]
    answer: 1
  - question: A yearly premium of 100.00 EUR is paid in 3 instalments. Which split is correct?
    options: ['33.33 + 33.33 + 33.33', '33.34 + 33.33 + 33.33', '33.33 + 33.33 + 33.33 and the rest is ignored', '33.3333… each']
    answer: 1
    explanation: The parts must add up to exactly 100.00. The leftover cent goes to one of the instalments – here the first.
exercise:
  example: ex-money-allocate
  title: Split a premium into instalments
  task: |
    Complete `Allocation.split(amount, parts)` in `Allocation.java`. It splits an amount in euros into `parts` instalments:

    - The parts add up to **exactly** the amount – no cent may get lost or be invented.
    - All parts have two decimal places and differ by at most one cent; the larger parts come first.
    - `split(100.00, 3)` → `[33.34, 33.33, 33.33]`, `split(10.00, 4)` → `[2.50, 2.50, 2.50, 2.50]`
    - Fewer than 1 part or a negative amount → `IllegalArgumentException`.
  checks:
    even-split: An amount that divides evenly is split into equal parts
    remainder: Leftover cents go to the first parts
    exact-sum: The parts always add up to exactly the amount
    invalid: Invalid input throws an `IllegalArgumentException`
---

# Rounding and Splitting Amounts

Exact numbers alone don't solve everything. A premium of 412.50 EUR with 19 % insurance tax is 78.375 EUR – but you can only book whole cents. Someone has to decide how to round, and that decision is a **business rule**: it is defined by contracts, tariffs, laws or accounting standards, not by the developer's taste.

## Rounding modes

`setScale(digits, mode)` rounds to a number of decimal places. The most important `RoundingMode`s:

| Mode | Rule | 2.345 → | 2.355 → | -2.345 → |
|---|---|---|---|---|
| `HALF_UP` | .5 away from zero – commercial rounding | 2.35 | 2.36 | -2.35 |
| `HALF_EVEN` | .5 to the even neighbour – banker's rounding | 2.34 | 2.36 | -2.34 |
| `DOWN` | Towards zero (truncate) | 2.34 | 2.35 | -2.34 |
| `CEILING` | Towards positive infinity | 2.35 | 2.36 | -2.34 |
| `UNNECESSARY` | Assert that no rounding is needed – throws otherwise | error | error | error |

Run the comparison and try your own values:

::tryit{money-rounding}

`HALF_UP` is what you learned at school and what most invoices use. `HALF_EVEN` rounds exact halves up and down equally often, so over millions of values the rounding differences cancel out instead of always adding a little – that's why it's common in banking and the default in IEEE 754 arithmetic. `UNNECESSARY` is a useful guard: `amount.setScale(2, RoundingMode.UNNECESSARY)` fails loudly if an amount unexpectedly has more than two decimals.

> [!TIP]
> Never call `setScale(2)` without a rounding mode on a computed value – it throws an `ArithmeticException` as soon as rounding would be needed. That's good as a check, bad as a hidden surprise in production.

## Division

`a.divide(b)` only works if the result is a finite decimal. For 100 / 3 it throws. Give it the scale and the rounding mode:

```java
BigDecimal monthly = yearly.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_EVEN);
```

For intermediate results such as exchange rates or interest factors, you can use a `MathContext` with a number of significant digits instead – `MathContext.DECIMAL128` (34 digits) is a common choice:

```java
BigDecimal factor = BigDecimal.ONE.divide(new BigDecimal("1.0832"), MathContext.DECIMAL128);
```

## Round once – at the right place

Rounding intermediate results changes the outcome. Compare the interest on 10,000.00 EUR at 3.5 % for 92 days:

- round the daily interest first, then multiply by 92: 0.96 × 92 = **88.32 EUR**
- calculate with full precision and round at the end: **88.22 EUR**

Ten cents per contract, times a million contracts. The rule: **calculate with full precision, round once**, at the point the specification says (per instalment? per booking? per statement?). When you implement a tariff or a fee schedule, ask the business department exactly this question and write the answer down as a test.

> [!NOTE]
> Interest also depends on the **day count convention**: ACT/365, ACT/360, 30/360 or ACT/ACT decide how days and years are counted. Different products use different conventions – one more business rule to clarify, not to guess.

## Splitting without losing cents

A yearly premium of 100.00 EUR in three instalments: 100.00 / 3 = 33.33, but 3 × 33.33 = 99.99. One cent is missing. Rounding up to 33.34 three times invents a cent instead.

The correct approach – also used for allocating a claim payment to several co-insurers or a fee to several accounts:

1. Convert the amount to cents: 10,000.
2. Divide with integer arithmetic: 10,000 / 3 = 3,333, remainder 1.
3. Give the remainder away one cent at a time: the first part gets 3,334, the others 3,333.

The result 33.34 + 33.33 + 33.33 adds up to exactly 100.00. Splitting by ratios (e.g. 70 % / 30 % between two co-insurers) works the same way: round each share down, then distribute the leftover cents. You implement the equal split in the exercise.
