---
title: Type Conversion
minutes: 8
summary: |-
  - **Widening** (small type → big type, e.g. `int` → `long` or `double`) happens automatically.
  - **Narrowing** (e.g. `double` → `int`) needs a **cast**: `(int) 3.99` is `3` – it cuts off, it doesn't round. Use `Math.round` to round.
  - `int` ends at `Integer.MAX_VALUE` (about 2.1 billion). Going past it **overflows** silently into negative numbers. `Math.addExact` and friends fail loudly instead.
  - `double` is binary: `0.1 + 0.2` is `0.30000000000000004`. Fine for science, wrong for money.
  - Real banking code uses `BigDecimal` for amounts (Intermediate, "Money and Currencies").

  ```java
  long big = 42;              // widening, automatic
  int cut = (int) 3.99;       // narrowing, 3
  long safe = (long) Integer.MAX_VALUE + 1;
  ```
quiz:
  - question: What is the value of `(int) 9.99`?
    options: ['`10`', '`9`', '`9.99`', It does not compile]
    answer: 1
    explanation: A cast to `int` cuts off the decimals. Use `Math.round(9.99)` to get `10`.
  - question: Which assignment needs a cast?
    options:
      - '`long a = 5;`'
      - '`double b = 5;`'
      - '`int c = 5.0;`'
      - '`double d = 5L;`'
    answer: 2
    explanation: Going from `double` to `int` may lose information, so Java wants an explicit `(int)`.
  - question: What happens when an `int` calculation exceeds `Integer.MAX_VALUE`?
    options:
      - The program stops with an error
      - The value silently wraps around to a large negative number
      - Java switches to `long` automatically
      - The value stays at `Integer.MAX_VALUE`
    answer: 1
    explanation: That's overflow. `Math.addExact` and `Math.multiplyExact` throw an exception instead.
  - question: Why do banks not use `double` for account balances?
    options:
      - '`double` is too slow'
      - '`double` cannot store negative numbers'
      - '`double` stores binary fractions, so amounts like `0.10` are not exact'
      - '`double` has no decimal point'
    answer: 2
---

# Type Conversion

Sometimes a value of one type must go into a variable of another: an `int` premium into a `long` total, a `double` rate into a whole number. Some conversions are safe, others can lose information – and Java makes you say which one you mean.

## Widening: automatic and safe

When the target type is "bigger", Java converts automatically. Nothing is lost:

```java
int premium = 480;
long total = premium;      // int → long
double exact = premium;    // int → double, becomes 480.0
```

The safe direction is: `int` → `long` → `double`. A `char` can widen to `int` too – it then becomes its character code (`'A'` is `65`).

In calculations, the same rule applies: `int` and `double` together give a `double`. That's why `7 / 2.0` is `3.5`.

## Narrowing: you need a cast

The other direction may lose information, so Java refuses to do it silently:

```java
double rate = 3.99;
int whole = rate;          // compile error: possible lossy conversion
int whole = (int) rate;    // OK: 3
```

`(int)` is a **cast**. It tells the compiler: "I know this may lose something, do it anyway." A cast to `int` **cuts off** the decimals – it does not round. `(int) 3.99` is `3`, and `(int) -3.99` is `-3`.

If you want to round, use `Math.round`:

```java
long rounded = Math.round(3.99);   // 4
```

## Overflow

An `int` has a fixed size of 32 bits. Its largest value is `Integer.MAX_VALUE`, which is `2147483647`. What happens if you add 1?

```java
int max = Integer.MAX_VALUE;
IO.println(max + 1);   // -2147483648
```

The value **wraps around** to the smallest negative number. Java gives no warning and no error – this is called **overflow**. 2.1 billion sounds like a lot, but a bank's total balance in cents passes it easily.

Two ways to protect yourself:

- Use `long` for values that can grow large. Its limit is about 9.2 × 10¹⁸.
- Use `Math.addExact(a, b)` or `Math.multiplyExact(a, b)`. They calculate like `+` and `*`, but stop the program with an `ArithmeticException` on overflow instead of returning a wrong number. A loud error is better than a wrong balance.

## `double` is not exact

A `double` stores numbers in binary. Many decimal fractions – like `0.1` – have no exact binary form, just like 1/3 has no exact decimal form. So:

```java
IO.println(0.1 + 0.2);          // 0.30000000000000004
IO.println(0.1 + 0.2 == 0.3);   // false
```

For physics or statistics, these tiny errors don't matter. For money they do: sum up millions of bookings and the cents no longer add up – and an auditor will ask why.

> [!WARNING]
> Real banking and insurance code never uses `double` for amounts. It uses `BigDecimal`, which calculates exactly in decimal. You'll learn it in the Intermediate chapter "Money and Currencies". In Basics we use `double` for amounts to keep the examples short – keep in mind that this is a simplification.

Another common workaround is to count in **cents** with `int` or `long`: `1999` cents instead of `19.99` euros. Whole numbers are always exact.

## Try it

::tryit{vars-conversion}

Change `rate` to `-3.99` and see what the cast and `Math.round` do. Then replace `max + 1` with `Math.addExact(max, 1)` and run again – the program now stops with an exception instead of printing a wrong number. You'll learn how to handle such exceptions in the chapter on errors.
