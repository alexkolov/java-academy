---
title: Variables and Primitive Types
minutes: 7
summary: |-
  - A **variable** is a named place for a value. You declare it with a type and a name: `int age = 34;`
  - The five primitive types you need most: `int` (whole numbers), `long` (big whole numbers, literal ends in `L`), `double` (decimals), `boolean` (`true`/`false`), `char` (one character in single quotes).
  - `=` assigns a value. You can assign a new value later, but only one of the same type.
  - `+` with a string glues values together for printing: `IO.println("Age: " + age);`
  - Types let the compiler catch mistakes before the program runs.

  ```java
  int age = 34;
  double interestRate = 3.5;
  boolean isCustomer = true;
  char riskClass = 'B';
  ```
quiz:
  - question: Which type fits the number of policies a customer has?
    options: ['`int`', '`boolean`', '`char`', '`String`']
    answer: 0
    explanation: A count is a whole number, so `int` is the natural choice.
  - question: Which declaration does not compile?
    options:
      - '`long id = 9876543210L;`'
      - '`char c = ''A'';`'
      - '`int count = "3";`'
      - '`boolean ok = false;`'
    answer: 2
    explanation: '`"3"` is a `String`, not an `int`. The compiler refuses to put text into a number variable.'
  - question: What does `int age = 34;` followed by `age = 35;` do?
    options:
      - It declares two variables called `age`
      - It changes the value of the existing variable `age` to 35
      - It is a compile error because `age` already has a value
      - It adds 35 to 34
    answer: 1
---

# Variables and Primitive Types

Programs work with data: a customer's age, a premium, an interest rate. To keep such values around, you store them in **variables**.

## What a variable is

A variable is a named box for a value. In Java every box has a **type** that says what may go into it:

```java
int age = 34;
```

This line has three parts:

- `int` – the type: a whole number.
- `age` – the name. You use it later to read or change the value.
- `= 34` – the initial value. `=` means "assign", not "is equal to".

You can also declare first and assign later:

```java
int age;
age = 34;
```

Java won't let you *read* a variable before it has a value – the compiler reports `variable age might not have been initialized`.

## The primitive types

Java has eight built-in **primitive types**. Five of them cover almost everything you'll write in this course:

| Type | Holds | Example |
|---|---|---|
| `int` | whole numbers up to about ±2.1 billion | `int policies = 3;` |
| `long` | very large whole numbers | `long accountNumber = 1234567890123L;` |
| `double` | numbers with a decimal point | `double interestRate = 3.5;` |
| `boolean` | `true` or `false` | `boolean isCustomer = true;` |
| `char` | a single character | `char riskClass = 'B';` |

A few details:

- A `long` literal that doesn't fit into an `int` needs an `L` at the end. Use a capital `L` – a small `l` looks like a `1`.
- Decimals use a **dot**, never a comma: `3.5`, not `3,5`.
- A `char` uses **single** quotes: `'B'`. Double quotes make a string: `"B"`.

The other three primitive types – `byte`, `short` and `float` – save memory but are rarely needed in business code.

> [!NOTE]
> `String` is not a primitive type. It's a class, and strings are objects. You'll learn about them in the next chapter – for now, just use them for text.

## Declaring, assigning, printing

Here are all five types in one program. Run it, then change the values:

::tryit{vars-primitives}

`"Age: " + age` glues the text and the value together into a new string. That's the easiest way to print a label with a value.

When you assign a new value with `age = 35;`, you don't write the type again. The type belongs to the declaration; after that the variable keeps it forever.

## Why types exist

Try this in the example above: change `age = 35;` to `age = "thirty-five";` and press **Run**. The compiler stops with:

```text
incompatible types: String cannot be converted to int
```

That's the point of types. Java is **statically typed**: the compiler checks every assignment and calculation *before* the program runs. A program that would put text into a number never starts. In a bank, that's exactly what you want – a mistake found by the compiler never reaches a customer.

Types also tell the reader what to expect. `boolean isCustomer` can only be yes or no; `int policies` can never be 2.5.
