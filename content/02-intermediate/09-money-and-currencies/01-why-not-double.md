---
title: Why Not double?
minutes: 8
summary: |-
  - `double` and `float` store binary fractions: `0.1` can't be represented exactly, so `0.1 + 0.2` is `0.30000000000000004`. Never use them for money.
  - Use `BigDecimal`: an exact decimal number made of an unscaled integer and a **scale** (number of decimal places).
  - Create it from a **String** (`new BigDecimal("0.10")`) or with `BigDecimal.valueOf(…)` – never with `new BigDecimal(0.1)`.
  - `BigDecimal` is **immutable**: `add`, `subtract`, `multiply` return a new object.
  - `equals` compares value *and* scale (`2.0` ≠ `2.00`); use `compareTo(…) == 0` to compare values.
  - Alternative: whole **minor units** in a `long` (cents) – fast and exact, but you have to track the currency's decimal places yourself.

  ```java
  BigDecimal total = new BigDecimal("19.99").add(new BigDecimal("0.01"));   // 20.00
  ```
quiz:
  - question: Why is `double` unsuitable for amounts of money?
    options: [It is too slow, Many decimal fractions like `0.1` cannot be stored exactly in binary, It cannot store negative numbers, It only has 2 decimal places]
    answer: 1
  - question: Which line creates the exact value 0.1?
    options: ['`new BigDecimal(0.1)`', '`new BigDecimal("0.1")`', '`(BigDecimal) 0.1`', '`BigDecimal.ONE / 10`']
    answer: 1
    explanation: '`new BigDecimal(0.1)` takes the double, which is already inexact: 0.1000000000000000055511151231257827… The String constructor and `BigDecimal.valueOf(0.1)` give exactly 0.1.'
  - question: What does `new BigDecimal("2.0").equals(new BigDecimal("2.00"))` return?
    options: ['`true`', '`false`', 'It throws an exception', 'It depends on the locale']
    answer: 1
    explanation: '`equals` also compares the scale (1 vs 2). Use `compareTo`, which returns 0 for equal values.'
  - question: What is wrong with `premium.add(fee);` as a statement on its own?
    options: [Nothing, The result is discarded because `BigDecimal` is immutable, '`add` needs a `MathContext`', '`add` only works with `int`']
    answer: 1
---

# Why Not double?

Banks and insurers calculate with money all day: premiums, claims, interest, fees, taxes. A single cent of difference can mean a failed reconciliation, an angry customer or a finding in the next audit. The first rule is simple: **never use `double` or `float` for money.**

## The problem with double

`double` stores numbers as binary fractions. Just as 1/3 can't be written exactly in decimal (0.333…), most decimal fractions – like 0.1 – can't be written exactly in binary. The tiny errors are usually hidden when printing, but they add up and they break comparisons:

::tryit{money-double-vs-bigdecimal}

Ten payments of 10 cents give `0.9999999999999999` – and `total == 1.0` is `false`. In a booking system that processes millions of transactions, such errors become real differences.

## BigDecimal

`java.math.BigDecimal` represents decimal numbers **exactly**. Internally it is an arbitrarily large integer plus a **scale**, the number of digits after the decimal point:

| Value | Unscaled value | Scale |
|---|---|---|
| `12.50` | 1250 | 2 |
| `12.5` | 125 | 1 |
| `1000` | 1000 | 0 |

Rules for creating one:

```java
BigDecimal a = new BigDecimal("19.99");      // from a String: exact – best for literals and input
BigDecimal b = BigDecimal.valueOf(1999, 2);  // 1999 cents with scale 2 = 19.99
BigDecimal c = BigDecimal.valueOf(0.1);      // uses Double.toString – gives 0.1, acceptable
BigDecimal d = new BigDecimal(0.1);          // WRONG: 0.1000000000000000055511151231257827…
```

## Calculating

`BigDecimal` has methods instead of operators, and it is **immutable** – every operation returns a new object:

```java
BigDecimal premium = new BigDecimal("412.50");
BigDecimal fee = new BigDecimal("7.95");

BigDecimal total = premium.add(fee);                    // 420.45
BigDecimal tax = total.multiply(new BigDecimal("0.19")); // 79.8855 – scales add up: 2 + 2 = 4
BigDecimal refund = total.subtract(new BigDecimal("20.45"));
BigDecimal negated = refund.negate();
int sign = refund.signum();                              // -1, 0 or 1
```

`multiply` keeps all digits (`79.8855`). Turning that into cents needs a rounding decision – the next lesson's topic. `divide` is special: if the result has no finite decimal representation (100 / 3), it throws an `ArithmeticException` unless you say how to round.

## Comparing

`equals` treats `2.0` and `2.00` as different, because their scale differs. For amounts that's almost never what you want:

```java
if (balance.compareTo(BigDecimal.ZERO) < 0) { … }        // negative balance
if (a.compareTo(b) == 0) { … }                           // same value, any scale
```

> [!WARNING]
> The scale also matters in collections: a `HashSet<BigDecimal>` contains `2.0` and `2.00` as two elements. Normalize amounts to the currency's scale (e.g. always 2 for EUR) before storing or comparing them – a `Money` type (lesson 3) does that for you.

## Alternative: minor units in a long

Some systems store amounts as whole **minor units** – cents – in a `long`: `1999` means 19.99 EUR. That's exact and very fast, and common in payment systems and on the mainframe. The drawbacks: you have to know each currency's number of decimal places, and calculations with percentages or exchange rates need careful rounding anyway. In typical Java business applications, `BigDecimal` is the standard; you'll use minor units at interfaces that expect them.
