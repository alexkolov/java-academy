---
title: Booleans and Comparisons
minutes: 7
summary: |-
  - A **condition** is an expression of type `boolean`: it is either `true` or `false`.
  - Relational operators compare numbers: `<`, `<=`, `>`, `>=`, `==` (equal), `!=` (not equal). Don't confuse `==` with the assignment `=`.
  - Combine conditions with `&&` (and), `||` (or) and `!` (not). `&&` binds stronger than `||` – use parentheses when you mix them.
  - `&&` and `||` **short-circuit**: the right side only runs if it can still change the result, so `count > 0 && total / count > 100` never divides by zero.
  - Compare strings with `equals`, never with `==` – `==` checks whether it's the same object, not the same text.

  ```java
  boolean young = age < 25;
  boolean discount = !young && claims == 0;
  boolean open = status.equals("OPEN");
  ```
quiz:
  - question: What is the value of `age >= 18 && age < 25` for `age = 25`?
    options: ['`true`', '`false`', It does not compile, '`25`']
    answer: 1
    explanation: '`25 >= 18` is true, but `25 < 25` is false. With `&&` both sides must be true.'
  - question: Why does `count > 0 && total / count > 100` never fail with a division by zero?
    options:
      - Java checks for zero automatically
      - If `count > 0` is false, the right side is never evaluated
      - Integer division by zero returns 0
      - '`&&` evaluates the right side first'
    answer: 1
    explanation: This is **short-circuiting**. Once the left side of `&&` is false, the result is false whatever the right side says – so Java skips it.
  - question: Which expression checks whether the string `status` contains the text `"PAID"`?
    options: ['`status == "PAID"`', '`status = "PAID"`', '`status.equals("PAID")`', '`status != "PAID"`']
    answer: 2
  - question: Which operator means "not equal"?
    options: ['`<>`', '`!=`', '`=!`', '`!==`']
    answer: 1
---

# Booleans and Comparisons

So far, your programs ran every line from top to bottom. Real programs make decisions: approve or decline a payment, add a surcharge or not. Every decision starts with a question that has a yes-or-no answer – a **condition**.

## The boolean type

A condition has the type `boolean`, and a `boolean` has only two values: `true` and `false`. You can store it in a variable like any other value:

```java
boolean hasClaims = false;
boolean isActive = true;
```

Most booleans aren't typed in by hand, though. They come out of a comparison.

## Comparing numbers

The **relational operators** compare two values and produce a `boolean`:

| Operator | Meaning | Example (`age = 30`) |
|---|---|---|
| `<` | less than | `age < 25` → `false` |
| `<=` | less than or equal | `age <= 30` → `true` |
| `>` | greater than | `age > 18` → `true` |
| `>=` | greater than or equal | `age >= 65` → `false` |
| `==` | equal | `age == 30` → `true` |
| `!=` | not equal | `age != 30` → `false` |

> [!WARNING]
> `=` assigns a value, `==` compares. `if (age = 30)` doesn't compile in Java, because `age = 30` is an `int`, not a `boolean`. The compiler protects you here – many other languages don't.

Comparing `double` values with `==` is risky: `0.1 + 0.2 == 0.3` is `false`, because floating-point numbers are not exact. Use `<`, `>` or compare with a small tolerance instead. For money, banks use `BigDecimal` – you'll meet it in Intermediate.

## Combining conditions

Often one comparison isn't enough. "Young driver *and* no claims", "account blocked *or* limit exceeded". Java has three **logical operators**:

| Operator | Name | Result is `true` when … |
|---|---|---|
| `&&` | and | both sides are true |
| `\|\|` | or | at least one side is true |
| `!` | not | the operand is false |

`!` binds strongest, then `&&`, then `||`. So `a || b && c` means `a || (b && c)`. When you mix `&&` and `||`, write the parentheses anyway – the next reader will thank you.

Try it – change `age` and `claims` and run again:

::tryit{flow-comparisons}

## Short-circuiting

`&&` and `||` evaluate the left side first. If that already decides the result, the right side is **skipped**:

- `false && anything` is always `false`.
- `true || anything` is always `true`.

This is called **short-circuiting**, and it's more than an optimization. It lets you write a guard on the left that protects the right side:

```java
boolean expensive = claims > 0 && 1000 / claims > 300;
```

If `claims` is `0`, the division would crash the program. Because `claims > 0` is false, Java never gets there. Put the guard first – the order matters.

## Comparing strings (recap)

You saw this in the strings chapter, but it causes so many bugs that it's worth repeating: **compare text with `equals`**.

```java
String status = IO.readln("Status: ");
boolean open = status.equals("OPEN");             // compares the characters
boolean open2 = status.equalsIgnoreCase("open");  // ignores upper/lower case
```

`==` on strings checks whether both variables point to the *same object* in memory. Two strings with the same text can be different objects – for example when one comes from user input. The example above shows it: `status == input` is `false`, `status.equals(input)` is `true`.

A tip: write the literal first, `"OPEN".equals(status)`. That also works when `status` is `null` (no value) – you'll learn about `null` later.
