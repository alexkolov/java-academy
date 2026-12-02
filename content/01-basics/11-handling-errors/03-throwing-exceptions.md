---
title: Throwing Exceptions
minutes: 9
summary: |-
  - `throw new IllegalArgumentException("Amount must be positive");` stops the method and reports the problem to the caller.
  - Standard types: `IllegalArgumentException` (bad argument), `IllegalStateException` (wrong state for this call), `NullPointerException` via `Objects.requireNonNull`.
  - **Domain exceptions** name business problems: `class PolicyNotFoundException extends RuntimeException`. The constructor passes the message on with `super(message)`.
  - Check first, change later: when a method throws, the object must stay unchanged.
  - **Unchecked** exceptions (`RuntimeException` and subclasses) need no declaration. **Checked** exceptions (`Exception`, e.g. `IOException`) must be caught or declared with `throws`.
  - Modern code and Spring mostly use unchecked exceptions. Details: Intermediate "Exceptions in Depth".

  ```java
  public class PolicyNotFoundException extends RuntimeException {
      public PolicyNotFoundException(String number) {
          super("No policy with number " + number);
      }
  }
  ```
quiz:
  - question: '`withdraw(-100)` is called on an account. Which exception fits best?'
    options: ['`IllegalArgumentException`', '`IllegalStateException`', '`ArithmeticException`', '`NullPointerException`']
    answer: 0
    explanation: The argument itself is invalid – no account in any state accepts a negative withdrawal.
  - question: What does `extends RuntimeException` mean for your own `PolicyNotFoundException`?
    options: [It is a checked exception that must be declared with `throws`, It is an unchecked exception – callers may catch it but don't have to, It can only be thrown by the JVM, It can't have a message]
    answer: 1
  - question: A method must declare `throws IOException`. Why?
    options: [Because `IOException` is a checked exception, Because every method must declare its exceptions, Because `IOException` extends `RuntimeException`, It doesn't – `throws` is optional for all exceptions]
    answer: 0
exercise:
  example: ex-errors-withdraw
  title: Refuse a withdrawal
  task: |
    1. Turn `InsufficientFundsException` into an unchecked exception: `extends RuntimeException`, plus a constructor
       `InsufficientFundsException(String message)` that calls `super(message)`.
    2. In `Account.withdraw`, throw `new IllegalArgumentException("Amount must be positive")` for zero or negative
       amounts.
    3. Throw an `InsufficientFundsException` if the amount is larger than the balance, with the message
       `Insufficient funds on <iban>: balance <balance> cents, requested <amount> cents`.

    The balance must stay unchanged when a withdrawal is refused. **Run** tries four withdrawals.
  checks:
    exception-class: '`InsufficientFundsException` is an unchecked exception with a message constructor'
    positive-amount: Zero and negative amounts are refused with an `IllegalArgumentException`
    insufficient-funds: Too large amounts are refused with an `InsufficientFundsException` and the balance stays the same
    withdraws: Valid withdrawals reduce the balance – down to zero
---

# Throwing Exceptions

So far you've caught exceptions thrown by the JDK. Your own classes need to report problems too: a negative amount, an unknown policy number, a claim that's already closed. Instead of returning a magic value like `-1` or `null` that the caller might ignore, you **throw** an exception.

## throw

```java
void withdraw(long amountCents) {
    if (amountCents <= 0) {
        throw new IllegalArgumentException("Amount must be positive");
    }
    …
}
```

`throw` takes an exception object – created with `new` like any other object – and stops the method right there. Nothing after it runs. The caller can't overlook it: either it catches the exception, or the exception travels further up.

You already used this in encapsulation and in record compact constructors. The JDK offers standard types for common cases:

| Exception | Use when |
|---|---|
| `IllegalArgumentException` | An argument is invalid in itself: negative amount, blank name |
| `IllegalStateException` | The arguments are fine, but the object is in the wrong state: withdrawing from a closed account, approving a claim twice |
| `NullPointerException` | A required argument is `null` – `Objects.requireNonNull(holder, "holder")` throws it with a clear message |
| `UnsupportedOperationException` | The operation isn't supported at all, e.g. changing an immutable list |

Write messages for the person who reads the log at 3 a.m.: what was wrong, with the relevant values. `"Amount must be positive: -100"` beats `"error"`.

> [!WARNING]
> **Check first, change later.** If `withdraw` first subtracts and then checks, a refused withdrawal has already changed the balance. Do all checks at the top of the method, before any field is modified.

## Your own domain exceptions

Standard exceptions say *what kind* of problem occurred. **Domain exceptions** say *which business problem* in the language of your domain: `PolicyNotFoundException`, `InsufficientFundsException`, `ClaimAlreadyClosedException`.

::tryit{errors-domain-exception}

A domain exception is a small class:

```java
public class PolicyNotFoundException extends RuntimeException {

    public PolicyNotFoundException(String number) {
        super("No policy with number " + number);
    }
}
```

`extends RuntimeException` makes it an exception (the inheritance you saw briefly in the interfaces lesson). `super(…)` calls the constructor of `RuntimeException`, which stores the message so that `getMessage()` and the stack trace can show it.

Why bother with your own class? Because the caller can react **specifically**. In the example, `main` handles "not found" differently from "invalid request". In a Spring application, a central handler turns `PolicyNotFoundException` into HTTP status `404 Not Found` and `InsufficientFundsException` into `409 Conflict` – you'll see that in the chapter on services.

## Checked vs unchecked

Java has two families of exceptions:

| Aspect | Unchecked | Checked |
|---|---|---|
| Superclass | `RuntimeException` (and `Error`) | `Exception`, but not `RuntimeException` |
| Examples | `IllegalArgumentException`, `NullPointerException`, your domain exceptions | `IOException`, `SQLException`, `InterruptedException` |
| Compiler rule | None – catch if you want | Must be caught **or** declared with `throws` in the method signature |

A checked exception forces every caller to deal with it:

```java
String firstLine(Path file) throws IOException {      // declared: callers must handle it
    return Files.readAllLines(file).getFirst();
}
```

That's why `main` in the annotations lesson needed `throws Exception` – reflection throws several checked exceptions.

The idea was that the compiler makes sure nobody forgets an expected problem like a missing file. In practice, `throws` clauses spread through every layer, and developers started catching and swallowing them just to make the code compile. Modern libraries and **Spring use unchecked exceptions almost everywhere** – Spring even translates the checked `SQLException` into its unchecked `DataAccessException`. Make your own domain exceptions unchecked, too.

Intermediate "Exceptions in Depth" goes further: exception hierarchies, wrapping with a *cause*, and logging exceptions properly.
