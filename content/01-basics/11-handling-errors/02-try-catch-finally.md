---
title: try, catch and finally
minutes: 9
summary: |-
  - `try { … } catch (NumberFormatException e) { … }` runs the `try` block; if that exception is thrown, the `catch` block runs instead of crashing.
  - Catch **specific** exceptions you can handle, at the level where you know what to do. Never swallow them with an empty `catch`.
  - Several `catch` blocks are allowed; the first matching one wins – specific ones first. `catch (A | B e)` handles two types alike.
  - `e.getMessage()` gives the message; log it or show a helpful text.
  - **Input loop:** read, try to parse and validate, on error print a hint and ask again.
  - `finally` runs in every case – after success, after a caught exception, even after `return`. **try-with-resources** closes files and connections automatically.

  ```java
  try {
      return Integer.parseInt(line);
  } catch (NumberFormatException e) {
      IO.println("Please enter a whole number.");
  }
  ```
quiz:
  - question: Which code runs when the `try` block throws an exception that no `catch` block matches?
    options: [Only the `finally` block – then the exception travels on to the caller, The first `catch` block, Nothing at all, The rest of the `try` block]
    answer: 0
  - question: Why is `catch (Exception e) { }` with an empty block a bad idea?
    options: [It doesn't compile, It hides every error – including bugs – and the program carries on with wrong data, It is slower than catching specific exceptions, It catches nothing]
    answer: 1
  - question: Where do you put `IO.println("Please try again.")` so the user is asked again after invalid input?
    options: [Before the `while` loop, In the `finally` block after the loop, After `return`, In the `catch` block inside the loop]
    answer: 3
exercise:
  example: ex-errors-read-age
  title: Read a valid age
  task: |
    `readAge(input)` reads lines until it gets a valid age. `input.get()` returns the next line the user typed –
    in `main` that's `IO.readln("Age: ")`, in the checks it's simulated input. Right now any invalid input crashes
    the program.

    1. Catch the `NumberFormatException` for input like `abc` or `4 2`, print `Please enter a whole number.` and
       ask again.
    2. Only accept ages from 18 to 120. Otherwise print `The age must be between 18 and 120.` and ask again.

    Keep the `null` check – it stops the loop when there's no more input. **Run** uses the input
    `abc`, `12`, `42`.
  checks:
    valid-input: A valid age is returned right away
    not-a-number: Text that isn't a number is rejected with a hint
    range: Ages outside 18–120 are rejected, the limits themselves are accepted
---

# try, catch and finally

A stack trace is great for developers but terrible for customers. If someone mistypes their age in a quote form, the application shouldn't crash – it should say what's wrong and let them try again. That's what `try` and `catch` are for.

## Catching an exception

Put the code that may fail in a `try` block and say in a `catch` block what should happen if a specific exception is thrown:

```java
try {
    int persons = Integer.parseInt(line);
    IO.println("Family policy for " + persons + " persons.");
} catch (NumberFormatException e) {
    IO.println("'" + line + "' is not a whole number.");
}
```

If `parseInt` succeeds, the `catch` block is skipped. If it throws a `NumberFormatException`, the rest of the `try` block is skipped and the `catch` block runs. Afterwards the program continues normally after the whole statement. The variable `e` is the exception object; `e.getMessage()` returns its message.

## Validating input in a loop

Combine `try`/`catch` with a loop, and you get the classic input pattern: read, try, and on failure explain and ask again.

::tryit{errors-input-loop}

The input is prepared as `three`, `0`, `3`. Follow what happens:

- `three` – `parseInt` throws, the `catch` block prints a hint, the loop starts over.
- `0` – parses fine, but fails the business rule `persons >= 1`. That's not an exception, just an `if`.
- `3` – valid; `return` leaves the method and the loop.

Notice the two different kinds of checks: the **format** (is it a number?) is handled with `catch`, the **rule** (at least one person) with `if`. Don't use exceptions for things you can simply check.

## Catch specific exceptions

Always catch the most specific exception you can handle:

```java
try {
    …
} catch (NumberFormatException e) {          // specific first
    IO.println("Not a number.");
} catch (IllegalArgumentException e) {       // more general afterwards
    IO.println("Invalid: " + e.getMessage());
}
```

Java tries the `catch` blocks from top to bottom and runs the first that matches. `NumberFormatException` is a special kind of `IllegalArgumentException`, so it has to come first – the compiler refuses the other order. With `catch (NumberFormatException | ArithmeticException e)` one block handles two types.

> [!WARNING]
> Never write `catch (Exception e) { }` with an empty block. It swallows *every* error, including real bugs, and the program carries on with wrong data. That's how a premium of `0` ends up on a customer's contract. If you catch something, handle it – or at least log it – and only catch what you expect.

Equally important: catch an exception **where you know what to do with it**. `parseAge` deep inside the code can't know whether to ask the user again, show an error page or stop a batch job. Often the right choice is not to catch at all and let the exception travel to a caller that knows. In Spring, a central exception handler turns exceptions into error pages or HTTP responses.

## finally

A `finally` block runs **in every case** – after the `try` block succeeded, after a `catch` block, and even when the method leaves with `return` or an uncaught exception:

```java
try {
    …
} catch (NumberFormatException e) {
    …
} finally {
    IO.println("(input checked)");
}
```

In the example above, `(input checked)` appears after each of the three inputs – also after the last one, which returns. Use `finally` for clean-up that must never be skipped, such as releasing a lock or writing an audit line.

## try-with-resources

Files, database connections and network streams are **resources** that must be closed after use, or the application runs out of them. Closing them in `finally` used to be tedious, so Java has a shorter form: declare the resource in parentheses after `try`, and it's closed automatically at the end, whatever happens:

```java
try (var reader = Files.newBufferedReader(path)) {
    IO.println(reader.readLine());
}   // reader.close() is called here – even after an exception
```

It works with every class that implements the interface `AutoCloseable`. In Spring applications the framework usually manages connections for you, but you'll still use try-with-resources for files and streams.
