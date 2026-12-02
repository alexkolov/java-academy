---
title: Tracing and Debugging
minutes: 8
summary: |-
  - **Compiler errors** stop the program before it runs. Read the *first* error first: file, line, message (`';' expected`, `cannot find symbol`, `incompatible types`). Later errors are often follow-ups.
  - **Exceptions** happen while the program runs. The **stack trace** names the exception, the reason and the call chain – the first line that mentions *your* file (`at Main.main(Main.java:4)`) is where to look.
  - **Print debugging:** temporarily print variables (`IO.println("DEBUG amount=" + amount)`) to see what the program really computes. Remove the lines afterwards.
  - **Tracing by hand:** write one column per variable and go through the code line by line. It finds logic errors and trains your reading of code.
  - The **debugger** shows the same without changing code: breakpoint, step over, inspect variables – see the IDE chapter.
quiz:
  - question: 'A stack trace ends with `at Main.main(Main.java:12)`. What does `12` tell you?'
    options: [The exception number, The line in your file where the problem happened, How many times the program ran, The number of errors]
    answer: 1
  - question: The compiler reports 5 errors. Where do you start?
    options: [With the last one, With the first one – later errors are often caused by it, With the longest message, Anywhere – they are independent]
    answer: 1
  - question: 'You trace `int x = 10; if (x > 5) { x = x - 8; } if (x > 5) { x = 0; }` by hand. What is `x` at the end?'
    options: ['`0`', '`2`', '`10`', '`-6`']
    answer: 1
    explanation: After the first `if`, `x` is `2`. The second condition `2 > 5` is false, so `x` stays `2`. Two separate `if` statements are both checked – unlike `else if`.
---

# Tracing and Debugging

Every developer writes bugs, every day. What separates experienced developers from beginners isn't fewer bugs – it's finding them faster. This lesson shows the four tools you'll use for the rest of your career: compiler messages, stack traces, print debugging and tracing.

## Reading compiler errors

The compiler checks your code before anything runs. When it finds a problem, it tells you **where** (file and line) and **what** it expected:

```text
Main.java:14: error: cannot find symbol
        balance = balanse - amount;
                  ^
  symbol:   variable balanse
  location: class Main
```

The caret `^` points at the spot. The messages you'll see most often:

| Message | Usual cause |
|---|---|
| `';' expected` | A missing semicolon – often at the end of the line *before* the reported one. |
| `cannot find symbol` | A typo in a name, or a variable used outside the block where it was declared. |
| `incompatible types` | A value of the wrong type, e.g. a `String` where an `int` is needed. |
| `missing return statement` | A method doesn't return a value on every path, e.g. an `if` without `else`. |
| `variable might not have been initialized` | Some path through `if`/`else` never assigns the variable. |
| `reached end of file while parsing` | A closing brace `}` is missing. |

> [!TIP]
> Always fix the **first** error first, then compile again. One missing brace can produce ten follow-up errors that disappear with it.

## Reading a stack trace

Some problems only show up while the program runs – for example when a user types `4x00` instead of a number. Java then throws an **exception** and prints a **stack trace**:

```text
Exception in thread "main" java.lang.NumberFormatException: For input string: "4x00"
	at java.base/java.lang.NumberFormatException.forInputString(NumberFormatException.java:67)
	at java.base/java.lang.Integer.parseInt(Integer.java:565)
	at java.base/java.lang.Integer.parseInt(Integer.java:662)
	at Main.main(Main.java:4)
```

Read it like this:

1. **First line:** the type of exception (`NumberFormatException`) and the reason (`For input string: "4x00"`). Often that's enough.
2. **The `at` lines:** the chain of method calls that led there, the most recent on top. Lines starting with `java.base/` are inside the JDK – the JDK is almost never the culprit.
3. **The first line with your file** (`at Main.main(Main.java:4)`) is where your code made the call that failed. Start there.

On client projects, stack traces in log files can be a hundred lines long because frameworks like Spring add many layers. The method is the same: read the first line, then look for the first line that mentions your own classes.

## Print debugging

The program below checks a withdrawal against the balance and an overdraft limit. It already contains a classic debugging line:

::tryit{flow-trace}

`IO.println("DEBUG balance=" + balance + " amount=" + amount);` shows what the program really works with. That's **print debugging**: when the result surprises you, print the values in between. It's simple, works everywhere and is often the fastest way to check an assumption. Mark the lines (`DEBUG`) and delete them when you're done – they don't belong in committed code.

Try it: change the input to `4x00` and run – you'll get the stack trace from above. Then change it to `3500` and `2000` to walk through the other branches.

## Tracing by hand

Before you run the program, can you predict the output? **Tracing** means executing the code on paper: one column per variable, one row per step. For input `3500`:

| Line | `balance` | `overdraft` | `amount` | Note |
|---|---|---|---|---|
| 2 | 3000 | – | – | |
| 3 | 3000 | 1000 | – | |
| 4 | 3000 | 1000 | 3500 | input |
| 8 | 3000 | 1000 | 3500 | `3500 > 4000` is false |
| 10 | 3000 | 1000 | 3500 | `3500 > 3000` is true |
| 11 | -500 | 1000 | 3500 | `3000 - 3500` |
| 12 | -500 | 1000 | 3500 | prints "overdrawn: -500" |

Tracing sounds old-fashioned, but it's the best way to understand code you didn't write – and in banks and insurers you'll read far more code than you write. It also finds logic errors that no tool reports, such as conditions in the wrong order.

## Using the debugger

The **debugger** does the tracing for you: it stops at a **breakpoint**, runs the program one line at a time and shows every variable's value – without adding print lines. You already know how from the IDE chapter:

- [IntelliJ IDEA › The debugger](basics/ides/intellij-idea#the-debugger): breakpoint in the gutter, `Shift+F9` to debug, `F8` step over, `F7` step into, `Alt+F8` evaluate.
- [VS Code › The debugger](basics/ides/vs-code#the-debugger): `F5` to debug, `F10` step over, `F11` step into.

Copy the example into your IDE, set a breakpoint on the `if` line and step through it with different inputs. Watch which branch the debugger enters – it's the trace table from above, filled in automatically. From the loops chapter on, the debugger becomes even more useful: a loop that runs a hundred times is hard to trace on paper.
