---
title: var and Constants
minutes: 6
summary: |-
  - `var` lets the compiler infer the type of a local variable from its value: `var count = 3;` is an `int`. The type is still fixed.
  - `var` needs an initial value and works only for local variables.
  - `final` makes a variable unchangeable after its first assignment.
  - A **constant** is a `final` value with a fixed meaning, named in `UPPER_SNAKE_CASE`: `INSURANCE_TAX_RATE`.
  - Variables and methods use `camelCase`: `monthlyPremium`, `isCustomer`. Pick names that say what the value means.

  ```java
  final double INSURANCE_TAX_RATE = 0.19;
  var premium = 300.0;          // double
  ```
quiz:
  - question: What is the type of `x` in `var x = 10;`?
    options: ['`int`', '`long`', '`double`', It has no fixed type]
    answer: 0
    explanation: The compiler infers `int` from the literal `10`. After that, `x` is an `int` like any other.
  - question: Which line does not compile?
    options:
      - '`var name = "Ada";`'
      - '`var total;`'
      - '`var rate = 0.5;`'
      - '`final int max = 5;`'
    answer: 1
    explanation: '`var` needs an initial value – without one, the compiler has nothing to infer the type from.'
  - question: Which name follows the Java convention for a constant?
    options: ['`maxClaims`', '`MaxClaims`', '`MAX_CLAIMS`', '`max_claims`']
    answer: 2
---

# var and Constants

You now know how to declare variables with an explicit type. This lesson shows a shorter way – `var` – and a stricter one – `final`. It also covers how to name things, which matters more than you might think.

## Type inference with `var`

Often the type is obvious from the value on the right:

```java
String holder = "Ada Lovelace";
```

With `var` you let the compiler work it out:

```java
var holder = "Ada Lovelace";   // String
var policyCount = 3;           // int
var basePremium = 300.0;       // double
var accountNumber = 123L;      // long
```

This is called **local type inference**. Important: `var` does **not** make Java dynamically typed. `holder` is a `String` and stays one – `holder = 42;` is still a compile error.

Rules for `var`:

- It needs an initial value: `var total;` doesn't compile.
- It works only for local variables inside methods – not for method parameters or return types.

When to use it? Use `var` when the type is obvious from the right-hand side, especially for long type names you'll meet later. Write the type when it helps the reader: `double rate = 3;` makes it clear you want a `double`, while `var rate = 3;` gives you an `int`.

## Unchangeable values with `final`

A variable marked `final` can be assigned only once:

```java
final int maxClaimsPerYear = 5;
maxClaimsPerYear = 6;   // compile error: cannot assign a value to final variable
```

Why would you want that? Because most values in a program shouldn't change once they're computed. If a value is `final`, a reader knows it means the same thing on every line – and the compiler guarantees it.

## Constants

A **constant** is a fixed value with a business meaning – a tax rate, a limit, a fee. Give it a name instead of scattering the bare number through your code:

```java
final double INSURANCE_TAX_RATE = 0.19;

double tax = basePremium * INSURANCE_TAX_RATE;   // clear
double tax = basePremium * 0.19;                 // what is 0.19?
```

A bare number like `0.19` is called a **magic number**. The named constant explains itself, and when the rate changes, you change it in exactly one place.

::tryit{vars-var-final}

Uncomment the line `maxClaimsPerYear = 6;` and press **Run** to see the compiler protect your constant.

> [!NOTE]
> In the example, `INSURANCE_TAX_RATE` is declared outside `main`, so all methods of the file can use it. In classes you'll write constants as `static final` – the classes chapter explains why.

## Naming conventions

Java code everywhere follows the same naming style. Stick to it, and other developers will read your code without stumbling:

| Kind | Style | Examples |
|---|---|---|
| Variables, methods | `camelCase` | `monthlyPremium`, `isCustomer`, `yearlyPremium()` |
| Constants | `UPPER_SNAKE_CASE` | `INSURANCE_TAX_RATE`, `MAX_CLAIMS` |
| Classes, records, enums | `PascalCase` | `Policy`, `BankAccount` |

Beyond the style, choose names that say what a value **means**, not what it is: `premium` beats `d`, `isCustomer` beats `flag`. Booleans read well with `is`, `has` or `can` in front. And use English names – on international projects, that's the norm, even at German banks and insurers.
