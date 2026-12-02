---
title: if, else if and else
minutes: 8
summary: |-
  - `if (condition) { … }` runs the block only when the condition is `true`; `else { … }` runs otherwise.
  - Chain several cases with `else if`. Java checks them **from top to bottom** and runs only the **first** matching block – order the conditions carefully.
  - Always use braces `{ }`, even for one statement – it prevents bugs when someone adds a second line.
  - Blocks can be nested, but more than two levels get hard to read; combine conditions with `&&` instead.
  - The **ternary operator** `condition ? a : b` picks one of two values: `String type = age < 25 ? "young" : "standard";`

  ```java
  if (amount < 500) {
      IO.println("Paid automatically");
  } else if (amount < 5000) {
      IO.println("Checked by a clerk");
  } else {
      IO.println("Expert visit");
  }
  ```
quiz:
  - question: 'What does this print for `amount = 300`: `if (amount < 1000) IO.println("A"); else if (amount < 500) IO.println("B"); else IO.println("C");`'
    options: ['`A`', '`B`', '`A` and `B`', '`C`']
    answer: 0
    explanation: Java runs only the **first** branch whose condition is true. `300 < 1000` already matches, so `B` is never reached – the conditions are in the wrong order.
  - question: 'What is `x` after `int x = 7 > 3 ? 10 : 20;`?'
    options: ['`7`', '`10`', '`20`', '`true`']
    answer: 1
  - question: When does the `else` block run?
    options:
      - Always, after the `if` block
      - When the `if` condition (and every `else if` condition) is false
      - When the `if` condition is true
      - Only if there is no `else if`
    answer: 1
exercise:
  example: ex-flow-surcharge
  title: Premium surcharge
  task: |
    A car insurer adds a surcharge to the premium. Complete the two methods in `Main.java`:

    1. `surchargePercent(age, claimLastYear)` returns the surcharge in percent:
       - under 25: **20**
       - 25 to 64: **0**
       - 65 or older: **10**
       - if `claimLastYear` is `true`, add **15** on top (a 22-year-old with a claim pays 35).
    2. `customerType(age)` uses the **ternary operator** and returns `"young driver"` for ages under 25, otherwise `"standard"`.

    Mind the boundaries: 25 is no longer "under 25", 65 already counts as "65 or older".
  checks:
    young: Drivers under 25 get 20 %
    standard: Drivers from 25 to 64 get 0 %
    senior: Drivers aged 65 or older get 10 %
    boundaries: The boundaries 25, 64 and 65 are right
    claim: A claim last year adds 15 % to every age group
    customer-type: '`customerType` returns `"young driver"` or `"standard"`'
---

# if, else if and else

Now that you can write conditions, you can let your program choose what to do. The `if` statement is the most common decision in any program – from "is the card blocked?" to "does this claim need an expert?".

## if and else

```java
int balance = 120;
int amount = 200;

if (amount <= balance) {
    IO.println("Payment approved.");
} else {
    IO.println("Payment declined: insufficient funds.");
}
```

The condition in parentheses must be a `boolean`. If it's `true`, the first block runs; if it's `false`, the `else` block runs. Exactly one of the two – never both, never neither. The `else` part is optional: without it, nothing happens when the condition is false.

> [!TIP]
> Always write the braces, even around a single statement. Java allows `if (x) doSomething();` without braces, but when someone later adds a second line, only the first one belongs to the `if`. That kind of bug has made headlines (Apple's "goto fail" SSL bug).

## else if: several cases

When there are more than two outcomes, chain them with `else if`. Here a claims system routes a claim by its amount:

::tryit{flow-if-else}

Java checks the conditions **from top to bottom** and runs only the **first** block whose condition is true. Everything after it is skipped. That's why the order matters: `amount < 500` must come before `amount < 5000`. If you swapped them, a claim of 300 EUR would match `amount < 5000` first, and the "small claim" branch would never run.

The final `else` catches everything that's left – here, amounts of 5000 and more. Change the input in the example (for example `0`, `499`, `500`, `99999`) to see each branch. Testing exactly at the **boundaries** (499, 500) is a good habit: that's where most `<` vs `<=` mistakes hide.

## Nesting

A block may contain another `if`:

```java
if (age < 25) {
    if (claims > 0) {
        IO.println("Surcharge: 35 %");
    } else {
        IO.println("Surcharge: 20 %");
    }
} else {
    IO.println("No age surcharge");
}
```

Nesting is fine for one level. Deeper nesting quickly becomes hard to follow. Often you can flatten it by combining conditions:

```java
if (age < 25 && claims > 0) {
    IO.println("Surcharge: 35 %");
} else if (age < 25) {
    IO.println("Surcharge: 20 %");
} else {
    IO.println("No age surcharge");
}
```

## The ternary operator

Sometimes you just want to pick one of two *values*. The **ternary operator** (also called the conditional operator) does that in one expression:

```java
String priority = amount >= 5000 ? "high" : "normal";
```

Read it as: "Is `amount >= 5000`? Then `"high"`, else `"normal"`." It's an expression, so you can use it anywhere a value is expected – in an assignment, in `IO.println(…)`, in a calculation.

Use it for short, simple choices. As soon as you're tempted to nest one ternary inside another, write an `if` instead.

## About the exercise

The exercise asks you to complete two small **methods**: named calculations that receive values (the parameters in parentheses) and hand back a result with `return`. You'll learn all about methods in a later chapter; for now, write your `if` statements inside the method and `return` the result. The checks call the methods with different ages.
