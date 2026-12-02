---
title: Arithmetic and Operators
minutes: 8
summary: |-
  - Arithmetic operators: `+`, `-`, `*`, `/` and `%` (remainder).
  - Two `int` values give an `int`: `7 / 2` is `3` – the decimals are cut off (**integer division**). Use `7 / 2.0` to get `3.5`.
  - `%` gives the remainder: `30 % 12` is `6`. Together with `/` it splits months into years and months.
  - `*` and `/` bind stronger than `+` and `-`; use parentheses when in doubt.
  - Compound assignment: `x += 5` means `x = x + 5` (also `-=`, `*=`, `/=`, `%=`).
  - `x++` adds 1, `x--` subtracts 1.

  ```java
  int months = 30;
  int years = months / 12;   // 2
  int rest = months % 12;    // 6
  ```
quiz:
  - question: What is the value of `int result = 7 / 2;`?
    options: ['`3`', '`3.5`', '`4`', It does not compile]
    answer: 0
    explanation: Both operands are `int`, so Java does integer division and cuts off the decimals. `7 / 2.0` would give `3.5`.
  - question: What does `17 % 5` evaluate to?
    options: ['`3`', '`2`', '`3.4`', '`0`']
    answer: 1
    explanation: 17 = 3 × 5 + 2, so the remainder is 2.
  - question: What is `2 + 3 * 4`?
    options: ['`20`', '`14`', '`24`', '`9`']
    answer: 1
    explanation: Multiplication comes before addition, so it's `2 + 12`.
  - question: '`int balance = 100;` – what is `balance` after `balance -= 30; balance++;`?'
    options: ['`70`', '`71`', '`131`', '`69`']
    answer: 1
exercise:
  example: ex-vars-premium
  title: Premium calculator
  task: |
    Complete the five methods in `Main.java`. Each one is a calculation with a name: it gets values in the parentheses and hands the result back with `return`.

    1. `yearlyPremium(monthly)` – the premium for 12 months.
    2. `fullYears(months)` – how many full years fit into the months (`30` → `2`).
    3. `remainingMonths(months)` – the months left over (`30` → `6`).
    4. `insuranceTaxCents(netCents)` – 19 % of the net premium in whole cents (`10000` → `1900`).
    5. `average(a, b)` – the exact average (`3` and `4` → `3.5`).

    Press **Check** to run the automatic checks.
  checks:
    yearly-premium: '`yearlyPremium(45)` returns `540`'
    full-years: '`fullYears(30)` returns `2`'
    remaining-months: '`remainingMonths(30)` returns `6`'
    insurance-tax: '`insuranceTaxCents(10000)` returns `1900`'
    average: '`average(3, 4)` returns `3.5`'
---

# Arithmetic and Operators

Premiums, interest, instalments – business software calculates all day. Java's arithmetic looks like school maths, with one big surprise: integer division.

## The arithmetic operators

| Operator | Meaning | Example | Result |
|---|---|---|---|
| `+` | addition | `40 + 7` | `47` |
| `-` | subtraction | `47 - 7` | `40` |
| `*` | multiplication | `47 * 12` | `564` |
| `/` | division | `564 / 12` | `47` |
| `%` | remainder (modulo) | `30 % 12` | `6` |

You can calculate with literals, variables or both, and store the result in a new variable:

```java
int monthly = 47;
int yearly = monthly * 12;
```

## Integer division

Here is the surprise. What does `7 / 2` give?

```java
IO.println(7 / 2);     // 3
IO.println(7.0 / 2);   // 3.5
```

When both sides of `/` are `int`, the result is an `int` too. Java doesn't round – it simply **cuts off** everything after the decimal point. This is called **integer division**.

As soon as one side is a `double`, Java calculates with decimals. So if you want `3.5`, write `7.0 / 2` or `7 / 2.0`.

Integer division isn't a bug – it's often exactly what you need. Combined with `%` it answers questions like "how many full years and months are 30 months?":

```java
int months = 30;
int years = months / 12;    // 2
int rest = months % 12;     // 6
```

`%` is also handy for "is this number even?": `n % 2` is `0` for even numbers.

## Precedence

Java follows the usual rules: `*`, `/` and `%` come before `+` and `-`. Operators of the same level are evaluated from left to right.

```java
int a = 2 + 3 * 4;      // 14
int b = (2 + 3) * 4;    // 20
int c = 100 / 10 * 2;   // 20, not 5 – left to right
```

If you're not sure, add parentheses. They cost nothing and make your intent clear to the next reader.

> [!WARNING]
> Inside a string concatenation, `+` glues text. `"Sum: " + 2 + 3` prints `Sum: 23`, because Java first builds `"Sum: 2"` and then appends `3`. Write `"Sum: " + (2 + 3)` to get `Sum: 5`.

## Compound assignment, `++` and `--`

Changing a variable based on its own value is so common that Java has shortcuts:

```java
int balance = 1000;
balance += 250;   // same as balance = balance + 250
balance -= 100;   // balance = balance - 100
balance *= 2;     // balance = balance * 2
```

There are also `/=` and `%=`. To add or subtract exactly one, use `++` and `--`:

```java
int claims = 0;
claims++;   // 1
claims--;   // 0
```

You'll see `++` most often in loops, which count step by step.

## Try it

::tryit{vars-arithmetic}

Change `months` to `100`, `12` or `5` and predict the output before you press **Run**.

## About the exercise

The exercise uses small **methods** – calculations with a name. For example:

```java
int yearlyPremium(int monthly) {
    return monthly * 12;
}
```

`int monthly` in the parentheses is the input, `return` hands the result back, and the `int` in front of the name is the type of the result. That's all you need for now; the methods chapter explains them in detail.
