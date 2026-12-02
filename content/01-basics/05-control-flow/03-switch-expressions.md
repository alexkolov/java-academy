---
title: Switch Expressions
minutes: 8
summary: |-
  - A **switch expression** picks a value by comparing one variable against fixed cases: `case "NEW" -> "Received";`
  - Several labels can share a case: `case "CHK", "REV" -> "In review";`
  - `default` handles every other value. For strings and numbers a switch expression **must** have one, so no value is forgotten.
  - A case that needs several statements uses a block and returns its value with `yield`.
  - You can switch on `int`, `char`, `String` (case-sensitive) and enums.
  - The old form with `case X:` **falls through** to the next case when you forget `break` – prefer the arrow form.

  ```java
  String text = switch (status) {
      case "NEW" -> "Received";
      case "CHK", "REV" -> "In review";
      default -> "Unknown status";
  };
  ```
quiz:
  - question: 'What is `fee` for `type = "FIRE"`: `int fee = switch (type) { case "GLASS" -> 0; case "WATER", "FIRE" -> 100; default -> 50; };`'
    options: ['`0`', '`100`', '`50`', It does not compile]
    answer: 1
  - question: Which keyword returns the value from a block `{ … }` inside a switch expression?
    options: ['`return`', '`break`', '`yield`', '`case`']
    answer: 2
    explanation: '`return` would leave the whole method. `yield` hands the value back to the switch expression.'
  - question: What happens in an old-style `switch` with `case X:` when a case has no `break`?
    options:
      - The compiler reports an error
      - The program continues with the statements of the next case
      - The switch is skipped
      - The `default` case runs instead
    answer: 1
    explanation: This is **fall-through**. It's legal and silent – which is exactly why it causes bugs. The arrow form `case X ->` never falls through.
exercise:
  example: ex-flow-claim-status
  title: Claim status and handling fee
  task: |
    A claims system stores short status codes. Complete the two methods in `Main.java` with **switch expressions** (arrow form):

    1. `statusText(code)` returns:

       | Code | Text |
       |---|---|
       | `NEW` | `Received` |
       | `CHK` or `REV` | `In review` |
       | `APP` | `Approved` |
       | `REJ` | `Rejected` |
       | anything else | `Unknown status` |

    2. `handlingFee(type, amount)` returns the fee in EUR: `GLASS` → 0, `THEFT` → 80, `WATER` or `FIRE` → 250 if `amount` is **above** 10000, otherwise 100 (use a block with `yield`), anything else → 50.
  checks:
    single-codes: '`NEW`, `APP` and `REJ` give the right text'
    shared-case: '`CHK` and `REV` both give `In review`'
    unknown: Unknown codes give `Unknown status`
    simple-fees: '`GLASS`, `THEFT` and other types have the right fee'
    yield-fees: '`WATER` and `FIRE` cost 100, or 250 above 10000 EUR'
---

# Switch Expressions

A long `else if` chain that compares one variable against fixed values is hard to read:

```java
if (status.equals("NEW")) {
    text = "Received";
} else if (status.equals("REVIEW") || status.equals("WAITING")) {
    text = "In progress";
} else if …
```

For this case Java has `switch`. Since Java 14 it comes as a **switch expression** – shorter, safer, and the form you should use.

## The arrow form

::tryit{flow-switch}

The first `switch` in the example compares `status` against each `case` label:

- `case "NEW" -> "Claim received";` – if `status` is `"NEW"`, the whole switch has the value `"Claim received"`.
- `case "REVIEW", "WAITING" -> …` – **several labels** separated by commas share one result.
- `default -> …` – matches every value no case lists.

Because the switch produces a value, you assign it directly: `String text = switch (status) { … };`. Note the semicolon after the closing brace – the whole thing is one assignment.

A switch expression must cover **every possible value**. For a `String` or an `int`, that's only possible with `default`, so the compiler insists on it. That's a feature: you can't forget a case silently.

## What you can switch on

- whole numbers (`int`, also `char`, `byte`, `short`) and their wrapper types,
- `String` – compared with `equals`, so `"new"` doesn't match `case "NEW"`,
- enums – lists of fixed values, which you'll meet in the classes chapter.

You can't switch on `double`, `long` or `boolean` with constant labels. For ranges like "amount below 500", stay with `if`/`else if` – a `case` label is a single fixed value.

## Blocks and yield

Sometimes a case needs more than one expression – a calculation, a message, a nested `if`. Then you write a block, and `yield` hands the result back to the switch:

```java
int processingDays = switch (day) {
    case 1, 2, 3, 4, 5 -> 2;
    case 6, 7 -> {
        IO.println("Weekend – processing starts on Monday.");
        yield 4;
    }
    default -> throw new IllegalArgumentException("No day " + day);
};
```

`yield` is not `return`: `return` would leave the whole method, `yield` only finishes the switch. A case may also `throw` an error, as `default` does here – you'll learn about exceptions later.

The arrow form also works as a plain **statement** when you only want to *do* something, not compute a value:

```java
switch (status) {
    case "PAID" -> IO.println("Nothing to do.");
    case "REJECTED" -> IO.println("Send a letter.");
    default -> IO.println("Keep waiting.");
}
```

## The old switch and fall-through

You'll find the original switch from 1996 in a lot of existing bank and insurance code. It uses colons and `break`:

::tryit{flow-fall-through}

The output is `Claim paid` – for a *new* claim. Without `break`, execution doesn't stop at the end of a case: it **falls through** into the next case and runs its statements too. The compiler doesn't warn you.

Fall-through was meant for sharing code between cases, but it's far more often a forgotten `break`. The arrow form fixes this for good: each case runs exactly its own code, and several labels share a case with a comma. When you touch old code, it's usually safe to convert a classic switch into a switch expression – your IDE offers it as a quick fix (`Alt+Enter` in IntelliJ IDEA).
