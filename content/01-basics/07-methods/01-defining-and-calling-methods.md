---
title: Defining and Calling Methods
minutes: 8
summary: |-
  - A **method** is a named block of code: `returnType name(parameters) { … }`.
  - **Parameters** are the inputs; **arguments** are the values you pass when you call it: `monthlyPremium(1200.0)`.
  - `return value;` ends the method and hands the result back to the caller. The value must match the return type.
  - `void` means "returns nothing" – the method only *does* something, e.g. prints.
  - Why methods: reuse instead of copy-paste, a good name explains the code, and a method with a return value is easy to test.

  ```java
  double monthlyPremium(double yearlyPremium) {
      return yearlyPremium / 12;
  }
  ```
quiz:
  - question: What does `int` mean in `int surcharge(int age)`?
    options: [The method takes no parameters, The method returns an `int`, The method can only be called once, The method prints an `int`]
    answer: 1
    explanation: The type before the name is the return type. The parameter list `(int age)` describes the input.
  - question: Which method declaration fits a method that prints a line but gives nothing back?
    options: ['`int printLine()`', '`void printLine()`', '`printLine()`', '`return printLine()`']
    answer: 1
    explanation: '`void` says "no return value". Every method needs a return type – leaving it out is a compile error.'
  - question: What happens with the value of `monthlyPremium(1200.0);` if you don't assign or print it?
    options: [It is printed automatically, It is stored in a variable called `result`, It is thrown away, The code does not compile]
    answer: 2
    explanation: Java allows you to ignore a return value. Usually that's a bug – store it (`double m = monthlyPremium(1200.0);`) or use it directly.
exercise:
  example: ex-methods-premium
  title: Premium helpers
  task: |
    Implement four small methods:

    1. `monthlyPremium(yearlyPremium)` returns the yearly premium divided by 12.
    2. `yearlyInterest(balance, ratePercent)` returns `balance * ratePercent / 100`.
    3. `youngDriverSurcharge(age)` returns `300` for drivers under 25, otherwise `0`.
    4. `totalPremium(basePremium, age)` returns the base premium plus the surcharge – call `youngDriverSurcharge` instead of repeating the rule.
  checks:
    monthly: '`monthlyPremium(1200.0)` returns `100.0`'
    interest: '`yearlyInterest(1000.0, 2.0)` returns `20.0`'
    surcharge: '`youngDriverSurcharge` returns `300` under 25 and `0` from 25 on'
    total: '`totalPremium(800, 22)` returns `1100`'
---

# Defining and Calling Methods

You have already written one method: `main`. Real programs have many. A **method** is a named piece of code that you can run – *call* – whenever you need it. In business software you'll see methods like `calculatePremium`, `isEligible` or `transfer` everywhere.

## Why methods?

Imagine the rule "drivers under 25 pay a surcharge of 300 EUR" appears in five places in your code. One day the limit changes to 23. You have to find and change all five – and you will miss one.

Methods solve three problems at once:

- **Reuse:** write the rule once, call it from everywhere. A change happens in one place.
- **Naming:** `youngDriverSurcharge(age)` tells the reader *what* happens. They don't have to decode the `if`.
- **Testing:** a method that takes inputs and returns a result can be checked on its own: "for age 22, is the result 300?" The automatic checks in this course work exactly like that.

## Anatomy of a method

```java
double monthlyPremium(double yearlyPremium) {
    return yearlyPremium / 12;
}
```

| Part | In the example | Meaning |
|---|---|---|
| Return type | `double` | the type of the value the method gives back |
| Name | `monthlyPremium` | a verb or question in camelCase |
| Parameter list | `(double yearlyPremium)` | inputs, each with type and name; may be empty `()` |
| Body | `{ return …; }` | the statements that run on each call |

**Parameters** are variables that get their value from the caller. Several parameters are separated by commas: `double yearlyInterest(double balance, double ratePercent)`.

In a compact source file you write methods next to `main`, in any order. `main` can call a method that is defined below it.

## Calling a method and using the result

To call a method, write its name and pass **arguments** in parentheses. The arguments are matched to the parameters by position and must have fitting types.

::tryit{methods-first-methods}

What happens on `monthlyPremium(yearly)`:

1. Java copies the value of `yearly` (1200.0) into the parameter `yearlyPremium`.
2. The body runs. `return yearlyPremium / 12;` computes 100.0 and ends the method.
3. The call expression *is* now that value. `double monthly = monthlyPremium(yearly);` stores it.

You can use a call wherever a value of that type is allowed: in a variable, in `IO.println(…)`, in a condition (`if (isAdult(age))`) or as an argument to another call.

## `return` and `void`

`return` does two things: it hands back a value **and** ends the method immediately. Code after it doesn't run. A method can have several `return` statements, for example one per branch:

```java
int youngDriverSurcharge(int age) {
    if (age < 25) {
        return 300;
    }
    return 0;
}
```

The compiler checks that *every* path ends with a `return` of the right type. If you forget one, you get `missing return statement`.

A method declared with `void` returns nothing. It's called for its effect – printing, for example. You can't assign its result: `int x = printLine();` doesn't compile. A bare `return;` may end a `void` method early.

> [!TIP]
> Prefer methods that **return** a value over methods that **print** it. `main` can still print the result – but a returned value can also be reused, combined and tested. Printing is the job of the outermost layer.

## Methods calling methods

Methods can call other methods. That's how you build bigger results from small, well-named steps – and how you avoid repeating a rule:

```java
int totalPremium(int basePremium, int age) {
    return basePremium + youngDriverSurcharge(age);
}
```

> [!NOTE]
> We use `double` and `int` for amounts to keep the examples short. Real banking and insurance code uses `BigDecimal` for money, because `double` can't store values like 0.1 exactly. You'll learn it in Intermediate.
