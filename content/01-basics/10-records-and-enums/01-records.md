---
title: Records
minutes: 9
summary: |-
  - A **record** is a class for immutable data: `record Policy(String number, String holder, long monthlyPremiumCents) {}`.
  - Java generates the constructor, `private final` fields, accessors **without** `get` (`policy.number()`), `equals`, `hashCode` and `toString`.
  - A **compact constructor** (`public Policy { … }`) validates and normalizes the values before the fields are set.
  - Records can't be changed – to "change" one, create a new one (e.g. a method `withPremium(…)` or `reversed()`).
  - Records may have extra methods and static factory methods, but no additional instance fields.
  - Typical use: **DTOs** in Spring – request and response bodies of REST controllers, view models, query results.

  ```java
  public record Transfer(String fromIban, String toIban, long amountCents) {
      public Transfer {
          if (amountCents <= 0) {
              throw new IllegalArgumentException("Amount must be positive");
          }
      }
  }
  ```
quiz:
  - question: For `record Policy(String number, long premiumCents) {}` – how do you read the number?
    options: ['`policy.getNumber()`', '`policy.number`', '`policy.number()`', '`Policy.number(policy)`']
    answer: 2
    explanation: Record accessors have the name of the component, without `get`. The field itself is `private`.
  - question: Which of these does a record NOT generate for you?
    options: ['`equals` and `hashCode`', '`toString`', Setters such as `setNumber(…)`, A constructor with all components]
    answer: 2
    explanation: Records are immutable – their fields are `final`, so there's nothing to set.
  - question: Where do you check that the amount of a `Transfer` record is positive?
    options:
      - In every method that uses the record
      - 'In a compact constructor `public Transfer { … }`'
      - In `toString`
      - That's not possible with records
    answer: 1
exercise:
  example: ex-records-transfer
  title: A transfer record
  task: |
    `Transfer` is a record with the components `fromIban`, `toIban` and `amountCents`. Make it safe:

    1. Add a compact constructor `public Transfer { … }` that
       - throws an `IllegalArgumentException` if `fromIban` or `toIban` is `null` or blank,
       - normalizes both IBANs (remove all spaces, upper case) by assigning to the parameters,
       - throws an `IllegalArgumentException` if the amount is zero or negative,
       - throws an `IllegalArgumentException` if both IBANs are the same after normalizing.
    2. Implement `reversed()`: return a **new** transfer with the IBANs swapped and the same amount.

    You don't need to write `equals` – the record generates it. **Run** prints the transfers.
  checks:
    normalizes: Both IBANs are stored without spaces in upper case
    rejects-invalid: Missing IBANs, non-positive amounts and transfers to the same account are rejected
    reversed: '`reversed()` returns a new transfer with swapped IBANs'
    equality: Transfers with the same values are equal
---

# Records

In the last chapter you wrote a lot of code for a simple value: `private final` fields, a constructor, getters, `toString`, `equals`, `hashCode`. For a class that only carries data, that's noise – and every hand-written `equals` is a chance for a bug. Since Java 16, **records** do it in one line.

## One line, a complete class

```java
public record Policy(String number, String holder, long monthlyPremiumCents) {
}
```

From this header, the compiler generates:

| Generated | Example |
|---|---|
| A `private final` field per component | `number`, `holder`, `monthlyPremiumCents` |
| A constructor with all components | `new Policy("P-1001", "Ada", 4250)` |
| An accessor per component – without `get` | `policy.number()`, `policy.holder()` |
| `equals` and `hashCode` over all components | Two policies with the same values are equal |
| `toString` | `Policy[number=P-1001, holder=Ada, monthlyPremiumCents=4250]` |

The components in parentheses are the record's **state description**. Everything follows from it.

::tryit{records-policy}

## Compact constructors

A record should be valid from the start, just like a class. For that you write a **compact constructor** – a constructor without a parameter list:

```java
public Policy {
    if (number == null || number.isBlank()) {
        throw new IllegalArgumentException("Policy number is required");
    }
    number = number.strip().toUpperCase();
}
```

The parameters (`number`, `holder`, …) are available inside. After the body runs, Java assigns them to the fields automatically. So you can **validate** (throw an exception to refuse) and **normalize** (assign a cleaned-up value to the parameter). In the example, `" p-1001 "` becomes `"P-1001"`, which is why `a.equals(b)` is `true`.

`throw new IllegalArgumentException(…)` stops the construction: no object is created. You'll learn exceptions properly in the next chapter.

## Immutable by design

Record fields are `final`, and there are no setters. To "change" a record, you create a new one:

```java
Policy raised = new Policy(a.number(), a.holder(), 4500);
```

A common pattern is a small method that returns a modified copy – `withPremium(long cents)` or, in the exercise, `reversed()`. Immutable objects are easy to reason about: you can pass them anywhere, share them between threads and use them as keys in a `HashMap` without surprises.

> [!NOTE]
> A record's components may themselves be mutable – a `record Basket(List<String> items)` doesn't stop anyone from changing the list. Use immutable types inside records, e.g. `List.copyOf(items)` in the compact constructor.

## What records can and can't do

Records **can** have extra methods (`yearlyPremiumCents()`), static methods and constants, and they can implement interfaces. They **can't** have additional instance fields, can't `extend` another class, and their fields can't be reassigned. If you need any of that, write a normal class.

## Records as DTOs in Spring

Records are perfect for **DTOs** (data transfer objects) – the data that crosses a boundary of your application. In the Spring chapters you'll see them everywhere:

```java
record TransferRequest(String fromIban, String toIban, BigDecimal amount) {}

@PostMapping("/api/transfers")
TransferResult transfer(@RequestBody TransferRequest request) { … }
```

Spring turns the incoming JSON into a `TransferRequest` and a returned `TransferResult` record back into JSON. Because records are immutable and have a clear structure, the API contract is visible at a glance.
