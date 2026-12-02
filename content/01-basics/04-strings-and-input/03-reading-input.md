---
title: Reading Input
minutes: 7
summary: |-
  - `IO.readln("Prompt: ")` prints the prompt and returns the line the user types – always as a `String`.
  - Convert text to numbers with `Integer.parseInt(text)`, `Long.parseLong(text)` and `Double.parseDouble(text)`.
  - Bad input like `"abc"` or `"3,5"` stops the program with a `NumberFormatException` (handled in the errors chapter).
  - `strip()` the input before parsing – `" 42"` with a space is not a valid number.
  - `Scanner` is the older way to read input; you'll find it in many tutorials and existing code.

  ```java
  String name = IO.readln("Your name: ");
  int age = Integer.parseInt(IO.readln("Your age: "));
  ```
quiz:
  - question: What type does `IO.readln(prompt)` return?
    options: ['`int`', '`String`', '`double`', It depends on what the user types]
    answer: 1
    explanation: Input is always text. You convert it yourself, e.g. with `Integer.parseInt`.
  - question: What happens with `Double.parseDouble("3,5")`?
    options:
      - It returns `3.5`
      - It returns `35.0`
      - The program stops with a `NumberFormatException`
      - It returns `0.0`
    answer: 2
    explanation: '`parseDouble` expects a dot as decimal separator, independent of the language settings.'
  - question: Which line reads a whole number?
    options:
      - '`int n = IO.readln("n: ");`'
      - '`int n = Integer.parseInt(IO.readln("n: "));`'
      - '`int n = (int) IO.readln("n: ");`'
      - '`int n = IO.readln("n: ").length();`'
    answer: 1
    explanation: A cast cannot turn a `String` into an `int`; you need to parse the text.
---

# Reading Input

So far your programs always print the same thing. Interesting programs react to their user. In this lesson you read text and numbers from the keyboard.

## `IO.readln`

`IO.readln(prompt)` prints the prompt, waits until the user presses Enter and returns what they typed:

```java
String name = IO.readln("Your name: ");
IO.println("Hello, " + name + "!");
```

The prompt is printed without a line break, so the user types right after it. There's also `IO.readln()` without a prompt.

## Text to numbers

`IO.readln` always returns a `String` – even if the user types `34`. To calculate with it, you **parse** the text into a number:

| Method | Converts to | Example |
|---|---|---|
| `Integer.parseInt(text)` | `int` | `Integer.parseInt("34")` → `34` |
| `Long.parseLong(text)` | `long` | `Long.parseLong("1234567890123")` |
| `Double.parseDouble(text)` | `double` | `Double.parseDouble("1250.50")` → `1250.5` |

A cast like `(int) "34"` doesn't work: casts convert between number types, not from text.

Here's a complete program. The runner can't ask you while the program runs, so the input is prepared in advance: click **Program input** to see and change it, then press **Run**:

::tryit{strings-input}

## When the input is wrong

Users make mistakes. Change the age in the input to `thirty-four` and run the program again. It stops with:

```text
Exception in thread "main" java.lang.NumberFormatException: For input string: "thirty-four"
```

That's an **exception** – Java's way of saying "I can't continue". The same happens with an empty line or with `3,5`: `parseDouble` always expects a dot, no matter whether your computer is set to German.

Two small habits make parsing more robust:

- Strip the input first: `Integer.parseInt(IO.readln("Age: ").strip())`. A stray space would otherwise break it.
- Tell the user the expected format in the prompt: `"Amount (e.g. 12.50): "`.

Catching the exception and asking again needs `try`/`catch` and a loop. You'll learn both soon – the chapter on errors shows how to validate input properly.

> [!NOTE]
> When the input ends (no more lines), `IO.readln` returns `null` instead of a string. You won't meet that when typing, but it can happen when input comes from a file.

## The older way: `Scanner`

`IO` was added in Java 25. Before that, programs used a `Scanner`, and you'll find it in most tutorials, books and existing code:

```java
import java.util.Scanner;

void main() {
    Scanner scanner = new Scanner(System.in);
    IO.print("Your age: ");
    int age = scanner.nextInt();
    IO.println("In 10 years you will be " + (age + 10) + ".");
}
```

`Scanner` can read numbers directly with `nextInt()` and `nextDouble()`, but it has a well-known trap: mixing `nextInt()` with `nextLine()` leaves the line break behind, and the next `nextLine()` returns an empty string. Reading whole lines and parsing them – like with `IO.readln` – avoids this. Also, `nextDouble()` follows the computer's language settings, so on a German system it expects `3,5` instead of `3.5`.

In real bank and insurance applications, input rarely comes from a console – it arrives through web forms, REST requests or files. The principle is the same, though: input is text, and you must convert and check it before you trust it.
