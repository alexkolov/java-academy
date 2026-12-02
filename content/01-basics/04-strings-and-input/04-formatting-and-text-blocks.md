---
title: Formatting and Text Blocks
minutes: 9
summary: |-
  - `"text %s".formatted(value)` and `String.format("text %s", value)` fill placeholders; `IO.println(…)` prints the result.
  - Placeholders: `%s` any value, `%d` whole number, `%.2f` two decimals, `%,d` / `%,.2f` with thousands separators, `%n` line break.
  - Widths align columns: `%-10s` left-aligned in 10 characters, `%10.2f` right-aligned.
  - Text blocks `"""…"""` hold multi-line text; the common indentation is removed.
  - `StringBuilder` builds a string piece by piece with `append(…)`; `toString()` returns the result.
  - The decimal and thousands separators follow the language settings (`1.234,50` on a German system).

  ```java
  String line = "%s pays %,.2f EUR".formatted("Ada", 1234.5);
  // Ada pays 1,234.50 EUR
  ```
quiz:
  - question: What does `"%.2f".formatted(3.14159)` return?
    options: ['`"3.14159"`', '`"3.14"`', '`"3"`', '`"3.1"`']
    answer: 1
  - question: Which placeholder prints `12500000` as `12,500,000`?
    options: ['`%d`', '`%,d`', '`%.2f`', '`%s`']
    answer: 1
  - question: Why use a `StringBuilder` instead of many `+` operations?
    options:
      - It is the only way to join strings
      - It changes one buffer instead of creating a new string for every step
      - It formats numbers automatically
      - Strings joined with `+` cannot be printed
    answer: 1
    explanation: Strings are immutable, so every `+` creates a new string. In a loop with many steps, a `StringBuilder` avoids that.
exercise:
  example: ex-strings-letter
  title: A renewal letter
  task: |
    Complete the four methods in `Main.java`:

    1. `amount(value)` returns the value with two decimals and thousands separators plus `" EUR"`: `1234.5` → `"1,234.50 EUR"`.
    2. `row(label, value)` returns the label left-aligned in 10 characters and the value right-aligned in 10 characters with two decimals: `row("Car", 480)` → `"Car           480.00"`.
    3. `initials(firstName, lastName)` uses a `StringBuilder` to return `"A.L."` for `"Ada"`, `"Lovelace"`.
    4. `letter(name, policy, premium)` returns three lines from a text block – each line ends with a line break:

    ```text
    Dear Ada Lovelace,
    your policy KFZ-0042 is renewed.
    New premium: 1,234.50 EUR
    ```

    Tip: `letter` can use `amount` for the premium.
  checks:
    amount: '`amount(1234.5)` returns `"1,234.50 EUR"`'
    row: '`row("Car", 480)` returns a 20-character row'
    initials: '`initials("Ada", "Lovelace")` returns `"A.L."`'
    letter: '`letter(…)` returns the three lines of the letter'
---

# Formatting and Text Blocks

`"Premium: " + premium` works, but it prints `1234.5` instead of `1,234.50`, and you have no control over alignment. Statements, letters and reports need neat output. Java has three tools for it: format strings, text blocks and `StringBuilder`.

## Placeholders with `formatted`

A **format string** contains placeholders that start with `%`. `formatted(…)` fills them in order:

```java
String holder = "Ada Lovelace";
int policies = 3;
double premium = 1234.5;

String text = "%s has %d policies, premium %.2f EUR".formatted(holder, policies, premium);
// Ada Lovelace has 3 policies, premium 1234.50 EUR
```

The most important placeholders:

| Placeholder | For | Example | Result |
|---|---|---|---|
| `%s` | any value (as text) | `"%s".formatted("Ada")` | `Ada` |
| `%d` | whole numbers | `"%d".formatted(42)` | `42` |
| `%.2f` | decimals, 2 places, rounded | `"%.2f".formatted(2.345)` | `2.35` |
| `%,d` | with thousands separator | `"%,d".formatted(12500000)` | `12,500,000` |
| `%,.2f` | both | `"%,.2f".formatted(1234.5)` | `1,234.50` |
| `%n` | line break | `"a%nb".formatted()` | two lines |
| `%%` | a literal `%` | `"%d %%".formatted(19)` | `19 %` |

The types must fit: `%d` with a `double` stops the program with an `IllegalFormatConversionException`.

`String.format("…", values)` does exactly the same – it's the older spelling you'll see a lot. `System.out.printf("…", values)` formats and prints in one step.

> [!NOTE]
> Separators depend on the language settings. On a computer set to German, `%,.2f` prints `1.234,50`. The course runner uses English settings. In the Internationalization chapter you'll learn to choose a locale explicitly.

## Columns with widths

A number between `%` and the letter sets a **minimum width**. Text is padded with spaces – on the left by default (right-aligned), on the right with `-` (left-aligned):

```java
"%-10s|%10.2f|".formatted("Car", 480.0);        // Car       |    480.00|
"%-10s|%10.2f|".formatted("Household", 89.9);   // Household |     89.90|
```

Right-aligned numbers with the same number of decimals line up neatly – just what a statement needs.

## Text blocks

Multi-line text with `+` and `\n` is hard to read. A **text block** starts with `"""` and a line break and ends with `"""`:

```java
String letter = """
        Dear %s,

        your premium for next year is %.2f EUR.
        Kind regards
        """.formatted(holder, premium);
```

Java removes the indentation that all lines share, so you can indent the block to match your code. The position of the closing `"""` counts too: on its own line, the text ends with a line break; directly after the last word, it doesn't. Quotes inside a text block need no escaping – handy for JSON or SQL.

## `StringBuilder`

Because strings are immutable, every `+` creates a new string. That's fine for a few pieces. When you assemble a string in many steps – in a loop, for example – use a `StringBuilder`. It's a changeable buffer:

```java
var sb = new StringBuilder();
sb.append("Policies: ").append(3);
sb.append(", holder: ").append("Ada");
String result = sb.toString();   // "Policies: 3, holder: Ada"
```

`append` accepts strings, numbers and characters and returns the builder itself, so calls can be chained. `toString()` gives you the finished `String`.

## Try it

::tryit{strings-formatting}

Change the premium to `98765.4321` and see how `%.2f` rounds. Then move the closing `"""` of the text block directly behind `Kind regards` and watch the last line break disappear.
