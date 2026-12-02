---
title: Exceptions Explained
minutes: 7
summary: |-
  - An **exception** is an object that signals an error. When it's **thrown**, the current method stops and the exception travels up the call stack.
  - If nobody catches it, the program ends and prints a **stack trace**: the exception type, its message and the chain of method calls, newest first.
  - Read a stack trace from the top: the first line says *what* happened, the first `at` line in *your* code says *where*.
  - `NullPointerException`: a method or field was used on `null`.
  - `NumberFormatException`: text couldn't be parsed as a number (`Integer.parseInt("12,50")`).
  - `ArithmeticException`: integer division by zero. `IndexOutOfBoundsException`: an index outside a list or array.
quiz:
  - question: Where in a stack trace do you usually start looking for the bug?
    options: [At the last line, At the line with `java.base`, Stack traces never show where the error is, At the first line and the first `at` line that points to your own code]
    answer: 3
  - question: Which call throws a `NumberFormatException`?
    options: ['`Integer.parseInt("42")`', '`Integer.parseInt("12,50")`', '`10 / 3`', '`"abc".length()`']
    answer: 1
  - question: '`String holder = null;` – what happens at `holder.length()`?'
    options: [It returns `0`, A compile error, A `NullPointerException` at runtime, It returns `null`]
    answer: 2
---

# Exceptions Explained

Programs meet the unexpected all the time: a user types "forty-two" instead of a number, a customer has no e-mail address, a file is missing. Java reports such problems with **exceptions**. In this chapter you'll learn to read them, handle them and throw your own. Let's start with what happens when things go wrong.

## When something goes wrong

Run this program, which reads an age and calculates a premium. Then change the input to `forty-two` and run it again:

::tryit{errors-stack-trace}

With `42` everything works. With `forty-two`, `Integer.parseInt` can't do its job. Instead of returning a wrong number, it **throws** a `NumberFormatException`. From that moment:

1. `parseAge` stops immediately – the `return` never happens.
2. The exception travels to the caller, `premiumFor`, which stops too.
3. It travels on to `main`, which also stops.
4. Nobody **caught** it, so the JVM ends the program and prints a **stack trace**.

That "travel up the chain" is the point of exceptions: the code that *detects* a problem doesn't need to know how to *handle* it. In the next lesson you'll catch exceptions at the right level.

## Reading a stack trace

The output looks like this:

```text
Exception in thread "main" java.lang.NumberFormatException: For input string: "forty-two"
    at java.base/java.lang.NumberFormatException.forInputString(NumberFormatException.java:67)
    at java.base/java.lang.Integer.parseInt(Integer.java:565)
    at java.base/java.lang.Integer.parseInt(Integer.java:662)
    at Main.parseAge(Main.java:4)
    at Main.premiumFor(Main.java:8)
    at Main.main(Main.java:14)
```

Read it from the top:

- **Line 1** – the exception type (`NumberFormatException`) and its **message** (`For input string: "forty-two"`). Often that alone tells you what's wrong.
- **The `at` lines** – the **call stack** at the moment of the error, newest call first. Each line names a method, the file and the line number.
- Lines with `java.base/…` are inside the JDK. Skip them. The **first line with your own code** – here `Main.parseAge(Main.java:4)` – is where you start looking.

In the IDE, the file names in a stack trace are links: click and you're at the line.

> [!TIP]
> In production, stack traces end up in log files – often hundreds of lines long, because Spring adds many framework calls. The rule stays the same: find the first line, then search for your own package (e.g. `de.example.insurance`). Look for `Caused by:` too – it shows the original exception that triggered the one at the top.

## Common runtime exceptions

Four exceptions you'll meet from day one. Try each by removing the `//` in front of one line:

::tryit{errors-common-exceptions}

| Exception | Cause | Typical fix |
|---|---|---|
| `NullPointerException` | Using a method or field on `null` – `holder.length()` | Check for `null` earlier, or don't allow `null` at all (see `Optional` later in this chapter). Java's message even names the variable that was `null` |
| `NumberFormatException` | Text isn't a valid number – `"12,50"`, `"abc"`, `""` | Validate input and ask again (next lesson) |
| `ArithmeticException` | Integer division by zero | Check the divisor before dividing |
| `IndexOutOfBoundsException` | Index outside a list – `get(2)` on a list with two elements (arrays: `ArrayIndexOutOfBoundsException`) | Remember: indexes run from `0` to `size() - 1` |

All four are **programming errors** or **invalid input** – situations you can avoid or check for. That's different from problems your code can't prevent, like a network that's down. You'll see why that difference matters in the lesson on throwing exceptions.
