---
title: while and do-while
minutes: 8
summary: |-
  - `while (condition) { … }` repeats the block as long as the condition is `true`. It checks **before** each round – the body may run zero times.
  - `do { … } while (condition);` checks **after** each round – the body runs at least once. Typical use: ask for input until it's valid.
  - A **sentinel** is a special input that ends a loop, e.g. `done`. Read the first value before the loop and the next one at the end of the body.
  - Every loop needs progress: something in the body must eventually make the condition false. Otherwise you get an **endless loop**.
  - Use `while` when you don't know in advance how many rounds you need ("until the debt is paid").

  ```java
  while (debt > 0) {
      debt -= 3000;
      years++;
  }
  ```
quiz:
  - question: How often does the body of `int i = 10; while (i < 5) { i++; }` run?
    options: [Never, Once, 5 times, Endlessly]
    answer: 0
    explanation: '`while` checks the condition first. `10 < 5` is false, so the body never runs.'
  - question: Which loop runs its body at least once?
    options: ['`while`', '`do-while`', Both, Neither]
    answer: 1
  - question: Why does `int n = 1; while (n != 10) { n += 2; }` never end?
    options:
      - '`n` is never changed'
      - '`n` takes the values 1, 3, 5, 7, 9, 11, … and skips 10'
      - '`while` needs a `break`'
      - It ends after 10 rounds
    answer: 1
    explanation: 'Use a condition that can''t be jumped over: `n < 10` instead of `n != 10`.'
exercise:
  example: ex-loops-savings
  title: Years until the savings target
  task: |
    A customer puts money into a savings account. Every year the bank adds `ratePercent` % interest to the balance.
    Complete `yearsUntil(balance, ratePercent, target)` in `Main.java`: it returns how many full years it takes until the balance reaches the target (`>=`).

    - If the balance already reaches the target, return `0`.
    - If `ratePercent` is `0` or negative, the target can never be reached – return `-1` instead of looping forever.
    - Otherwise use a `while` loop: add the interest (`balance * ratePercent / 100`) and count the years.

    Example: 1000 EUR at 5 % reach 1500 EUR after **9** years.
  checks:
    grows: The number of years is right for growing balances
    already-there: A balance that already reaches the target gives `0`
    no-interest: Without interest the method returns `-1` instead of looping forever
---

# while and do-while

Computers are good at doing the same thing many times. A **loop** repeats a block of code – for every month of a loan, every claim in a list, every line of input. This chapter starts with the two loops that repeat *as long as a condition holds*.

## The while loop

A loan of 10000 EUR is paid off with 3000 EUR per year. How many years does it take?

::tryit{loops-while}

A `while` loop works like an `if` that repeats:

1. Check the condition `debt > 0`.
2. If it's `true`, run the body, then go back to step 1.
3. If it's `false`, continue after the loop.

Each pass through the body is called an **iteration** (or a round). Because the condition is checked *before* each round, the body may run zero times – try `int debt = 0;`.

Use `while` when you don't know in advance how many rounds you need: "until the debt is paid", "until the user types `done`", "until the balance reaches the target".

## Sentinel input

A common task: read values until the user signals the end. The signal is called a **sentinel** – a value that isn't real data, like `done` or an empty line.

::tryit{loops-sentinel}

Notice the pattern:

```java
String line = IO.readln("Amount (or done): ");   // 1. read the first value
while (!line.equals("done")) {                   // 2. check it
    // 3. process it
    line = IO.readln("Amount (or done): ");      // 4. read the next one – at the END of the body
}
```

The first value is read *before* the loop, so the condition has something to check. Every round ends with reading the next value. If you forget step 4, the condition sees the same value forever. Change the input in the example to see how the total changes – and what happens if you type `done` first.

## The do-while loop

Sometimes the body must run at least once before the check makes sense. Asking for input until it's valid is the classic case – you can't check an age you haven't read yet:

::tryit{loops-do-while}

`do { … } while (condition);` runs the body first and checks the condition **after** each round. Note the semicolon after the condition. You'll use `do-while` much less often than `while` – but when "at least once" is the rule, it says so clearly.

## Avoiding endless loops

A loop ends only when its condition becomes false. If nothing in the body moves it towards false, the loop runs forever – an **endless loop**. The usual causes:

- **Forgetting the update:** `while (debt > 0) { IO.println(debt); }` – `debt` never changes.
- **A condition that can be jumped over:** counting `n += 2` from 1 and waiting for `n != 10`. Prefer `<`, `<=`, `>` over `!=`.
- **A goal that can't be reached:** waiting for savings to grow with 0 % interest. Check such cases *before* the loop – that's part of the exercise.

In the code runner, a program that runs longer than 10 seconds is stopped. In your IDE you stop it with the red square; in a terminal with `Ctrl+C`. On a server, an endless loop keeps burning CPU until someone notices – so think about the end condition every time you write a loop.

> [!NOTE]
> The exercise uses `double` for the balance to keep it simple. Real banking code calculates money with `BigDecimal`, because `double` can't represent amounts like 0.10 exactly – you'll learn it in Intermediate.
