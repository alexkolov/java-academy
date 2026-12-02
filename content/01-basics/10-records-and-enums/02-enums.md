---
title: Enums
minutes: 8
summary: |-
  - An **enum** is a type with a fixed set of named constants: `enum PolicyStatus { OFFERED, ACTIVE, SUSPENDED, CANCELLED }`.
  - Better than strings or numbers: the compiler rejects typos and invalid values like `"ACTIV"` or `7`.
  - Compare constants with `==`. `values()` lists all constants, `valueOf("ACTIVE")` turns text into a constant, `name()` back into text.
  - A **switch expression** over an enum needs no `default` if every constant is handled – the compiler checks it.
  - Enums can have **fields, a constructor and methods**: `MONTHLY(12, 5)` passes values to the constructor.

  ```java
  enum PaymentFrequency {
      MONTHLY(12), QUARTERLY(4), YEARLY(1);

      private final int paymentsPerYear;

      PaymentFrequency(int paymentsPerYear) {
          this.paymentsPerYear = paymentsPerYear;
      }
  }
  ```
quiz:
  - question: Why use an enum instead of a `String` for a policy status?
    options: [Enums use less memory than strings, Enums can be changed at runtime, Strings can't be used in `switch`, The compiler only allows the declared constants – typos and unknown values are impossible]
    answer: 3
  - question: A `switch` expression handles all four `PolicyStatus` constants. Somebody adds a fifth constant. What happens?
    options: [Nothing, The `switch` doesn't compile until the new constant is handled, The new constant falls into the first case, An exception at startup]
    answer: 1
    explanation: Without `default`, the compiler checks that a `switch` expression covers every constant. New constants show up as compile errors – exactly where you need to decide what they mean.
  - question: What does `PaymentFrequency.valueOf("WEEKLY")` do if there is no constant `WEEKLY`?
    options: [Throws an `IllegalArgumentException`, Returns `null`, Creates a new constant, Returns the first constant]
    answer: 0
exercise:
  example: ex-records-payment-frequency
  title: Payment frequencies
  task: |
    German insurers let customers pay monthly, quarterly, half-yearly or yearly. More payments cost a surcharge
    (*Ratenzahlungszuschlag*).

    1. In `PaymentFrequency.java`, give each constant its payments per year and surcharge in percent:
       `MONTHLY` 12 and 5, `QUARTERLY` 4 and 3, `HALF_YEARLY` 2 and 2, `YEARLY` 1 and 0.
    2. Add two `private final int` fields and a constructor, and return them from `paymentsPerYear()` and
       `surchargePercent()`.
    3. Implement `installmentCents(yearlyPremiumCents)`: `yearly * (100 + surcharge) / 100 / payments` with `long`
       integer division.
    4. In `Main.java`, implement `label(frequency)` with a switch expression: `monatlich`, `vierteljährlich`,
       `halbjährlich`, `jährlich`.
  checks:
    fields: Every constant has the right payments per year and surcharge
    installment: '`installmentCents` adds the surcharge and splits the premium'
    label: '`label` returns the German text for every constant'
---

# Enums

Many values in business software come from a short, fixed list: the status of a policy, the payment frequency, the type of a claim, the currency. You could use strings – `"ACTIVE"`, `"CANCELLED"` – but nothing stops someone from writing `"Active"`, `"ACTIV"` or `"deleted"`. An **enum** makes the list part of the type system.

## A fixed set of constants

```java
public enum PolicyStatus {
    OFFERED, ACTIVE, SUSPENDED, CANCELLED
}
```

`PolicyStatus` is a type with exactly four possible values. A method `void changeStatus(PolicyStatus status)` can't be called with anything else – the compiler sees to it. Constants are written in capital letters.

Each constant is a single object, so you compare with `==`:

```java
if (policy.status() == PolicyStatus.ACTIVE) { … }
```

Every enum comes with a few useful methods:

| Method | Result |
|---|---|
| `PolicyStatus.values()` | An array with all constants, in declaration order |
| `PolicyStatus.valueOf("ACTIVE")` | The constant with that name – throws an exception for unknown names |
| `status.name()` | The name as a `String`, e.g. `"ACTIVE"` |
| `status.ordinal()` | The position, starting at `0` – don't store it, it changes when someone reorders the constants |

`valueOf` and `name` are how enums travel through files, databases and JSON: as their name.

## switch over enums

Enums and switch expressions are a great team. Inside the `case` labels you write the constants without the type name:

```java
static boolean canReportClaim(PolicyStatus status) {
    return switch (status) {
        case ACTIVE -> true;
        case OFFERED, SUSPENDED, CANCELLED -> false;
    };
}
```

Notice that there's no `default`. Because every constant is handled, the compiler is satisfied. If someone later adds `EXPIRED`, every such `switch` stops compiling – and shows you exactly where to decide whether expired policies accept claims. A `default` branch would hide that.

> [!TIP]
> Leave out `default` in switch expressions over your own enums. Let the compiler tell you about new constants.

## Enums with fields and methods

An enum is a special kind of class. Its constants can carry data and behavior:

::tryit{records-enums}

`MONTHLY(12, 5)` creates the constant by calling the constructor with these values. The constructor is never called by your code – only by the constants at the top. The fields are `final`, because a constant shouldn't change. The method `installmentCents` uses them, so the rule "monthly costs 5 % more" lives right next to the constant it belongs to, not scattered across `if` statements in the code.

The constants must come first, ended by a semicolon `;` if more members follow.

## Enums in Spring applications

You'll find enums in every layer: as fields in JPA entities (stored as their name with `@Enumerated(EnumType.STRING)`), in JSON (`"status": "ACTIVE"` becomes `PolicyStatus.ACTIVE` automatically) and as request parameters (`/policies?status=ACTIVE`). Store the name, never the ordinal – reordering the constants would otherwise silently change your data.
