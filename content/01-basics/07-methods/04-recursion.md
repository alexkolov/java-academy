---
title: Recursion
minutes: 8
summary: |-
  - A **recursive** method calls itself with a smaller version of the problem.
  - It needs a **base case** that answers without recursion – otherwise it never stops.
  - Each call gets its own frame on the **call stack** with its own parameters and local variables.
  - Too many nested calls overflow the stack: `StackOverflowError`.
  - Use recursion for naturally nested problems (trees, folders, divide and conquer). For simple counting, a loop is clearer and cheaper.

  ```java
  long factorial(int n) {
      if (n <= 1) {
          return 1;                  // base case
      }
      return n * factorial(n - 1);   // recursive case
  }
  ```
quiz:
  - question: What is the base case of a recursive method?
    options: [The first line of the method, The case that is answered without calling the method again, The largest possible input, The call in `main`]
    answer: 1
  - question: 'What happens if a recursive method has no reachable base case?'
    options: [It returns 0, The compiler rejects it, It calls itself until the stack is full and throws `StackOverflowError`, It runs forever without using memory]
    answer: 2
    explanation: The compiler can't detect endless recursion. Each call needs a stack frame, and the stack has a limited size.
  - question: You want to add up the premiums of 12 months. Recursion or loop?
    options: [Recursion – it is always faster, A loop – the task is a simple sequence, Recursion – loops can't add numbers, It doesn't matter at all]
    answer: 1
    explanation: A loop is easier to read here and needs no extra stack frames. Recursion shines when the data itself is nested.
exercise:
  example: ex-methods-recursion
  title: Three recursive methods
  task: |
    Implement these methods **recursively** – each one calls itself with a smaller problem:

    1. `factorial(n)` returns `n!` – `factorial(5)` is `120`, `factorial(0)` and `factorial(1)` are `1`.
    2. `digitSum(n)` returns the sum of the digits – `digitSum(2024)` is `8`. Use `n % 10` (last digit) and `n / 10` (the rest).
    3. `power(base, exponent)` returns `base` to the power of `exponent` – `power(2, 10)` is `1024`, anything to the power of `0` is `1`.

    For each method, find the base case first.
  checks:
    factorial-base: '`factorial(0)` and `factorial(1)` return `1`'
    factorial: '`factorial(5)` returns `120`, `factorial(20)` fits into a `long`'
    digit-sum: '`digitSum(2024)` returns `8`'
    power: '`power(2, 10)` returns `1024`, `power(5, 0)` returns `1`'
---

# Recursion

A method can call other methods – and it can call **itself**. That's called **recursion**. It sounds like a trick, but it's a natural way to describe problems that contain smaller versions of themselves.

## Thinking recursively

Take the factorial: 4! = 4 · 3 · 2 · 1 = 24. Notice that 4! = 4 · 3!, and 3! = 3 · 2!, and so on, down to 1! = 1. In code:

```java
long factorial(int n) {
    if (n <= 1) {
        return 1;                  // base case
    }
    return n * factorial(n - 1);   // recursive case
}
```

Every recursive method has two parts:

- The **base case** answers the smallest problem directly, without another call. Here: `n <= 1` gives 1.
- The **recursive case** reduces the problem and calls itself with the smaller version: `factorial(n - 1)`.

The recursive case must move **towards** the base case. If `n` never reaches 1, the method never stops.

## The call stack

How can a method be "in progress" several times at once? For every call, the JVM creates a **stack frame** – a small area that holds that call's parameters and local variables – and puts it on top of the **call stack**. When the call returns, its frame is removed and the caller continues where it left off.

The example prints each call, indented by its depth. Watch the calls go down to the base case and the results come back up:

::tryit{methods-recursion}

```text
factorial(4)              waits for factorial(3)
  factorial(3)            waits for factorial(2)
    factorial(2)          waits for factorial(1)
      factorial(1)        base case → returns 1
    factorial(2)          returns 2 · 1 = 2
  factorial(3)            returns 3 · 2 = 6
factorial(4)              returns 4 · 6 = 24
```

You've seen the call stack before without knowing it: a **stack trace** in an error message is a list of the frames that were on the stack when the error happened, the newest on top.

## Fibonacci – and its cost

The Fibonacci numbers 0, 1, 1, 2, 3, 5, 8, … are defined recursively: each number is the sum of the two before it. The code is almost the definition:

```java
int fibonacci(int n) {
    if (n < 2) {
        return n;
    }
    return fibonacci(n - 1) + fibonacci(n - 2);
}
```

Beautiful, but slow: `fibonacci(n - 1)` and `fibonacci(n - 2)` compute the same values again and again. The number of calls roughly doubles with every step – `fibonacci(40)` needs hundreds of millions of calls. Elegant recursion isn't automatically efficient.

## `StackOverflowError`

The call stack has a limited size. If the recursion goes too deep – or never reaches its base case – it fills up:

```java
int countDown(int n) {
    return countDown(n - 1);   // no base case!
}
```

```text
Exception in thread "main" java.lang.StackOverflowError
    at Main.countDown(Main.java:2)
    at Main.countDown(Main.java:2)
    at Main.countDown(Main.java:2)
    ...
```

A stack trace with the same line repeated over and over is the classic sign of missing or unreachable base cases.

> [!WARNING]
> Even correct recursion fails on very large inputs. Summing a list of 100,000 bookings recursively, one call per booking, can overflow the stack. Java does not optimize away deep recursive calls.

## Recursion or loop?

Anything you can do with recursion you can also do with a loop. Pick the one that's clearer:

| Use a loop when … | Use recursion when … |
|---|---|
| the data is a simple sequence (months, list entries) | the data is nested (folders in folders, trees, org charts) |
| the depth can be large | the depth stays small |
| performance matters and the loop is just as readable | the recursive version is much easier to understand |

Factorial and Fibonacci are teaching examples – in production code you'd write both as loops. You'll meet recursion again when you work with nested structures such as JSON documents or a hierarchy of insurance products.
