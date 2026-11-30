---
title: Key Concepts of Java
minutes: 10
summary: |-
  - **Statically typed:** every variable and method has a type that the compiler checks before the program runs.
  - **Object-oriented:** programs are built from **classes** (blueprints) and **objects** (instances with their own state).
  - The four OOP principles: **encapsulation** (hide state behind methods), **abstraction** (interfaces describe *what*, not *how*), **inheritance** (`extends`) and **polymorphism** (one type, many implementations).
  - **Automatic memory management:** you create objects with `new`; the **garbage collector** frees them when nothing refers to them any more.
  - **Exceptions** signal errors: `throw` raises one, `try`/`catch` handles it.
  - A large **standard library** plus a huge ecosystem (Maven Central, Spring) – and strong **backward compatibility**, which is why decades-old bank systems still run.
quiz:
  - question: What does "statically typed" mean?
    options: [Types never change between Java versions, The compiler checks the types of variables and calls before the program runs, Only `static` methods have types, Variables cannot change their value]
    answer: 1
    explanation: A call like `account.deposit("lots")` is rejected by `javac` because a `String` is not a `BigDecimal` – long before a customer sees the error.
  - question: Which principle is at work when `balance` is `private` and can only be changed through `deposit`?
    options: [Inheritance, Polymorphism, Encapsulation, Garbage collection]
    answer: 2
    explanation: Encapsulation keeps the data and the rules that protect it together in one class.
  - question: A `List<Policy>` holds a `CarPolicy` and a `HomePolicy`. Which `yearlyPremium()` runs for each element?
    options: [Always the one of `Policy`, The one of the object's actual class, The first one that was declared, None – the code does not compile]
    answer: 1
    explanation: That's polymorphism – the JVM picks the implementation of the actual object at runtime.
  - question: How do you free the memory of an object you no longer need?
    options: [Call `delete` on it, Call `free()`, You don't – the garbage collector does it once no reference points to the object, Restart the JVM]
    answer: 2
---

# Key Concepts of Java

Before you dive into details, here is a map of the ideas that shape every Java program. Don't worry if not everything is clear yet – each concept gets its own chapter later. The goal is that you recognize them when you see them.

## Statically typed

In Java every variable, parameter and return value has a **type**, and the compiler checks that they fit together:

```java
int age = 42;                 // a whole number
String name = "Ada";          // text
BigDecimal premium = new BigDecimal("19.99");   // an exact decimal – the type for money

age = "forty-two";            // compile error: String cannot be converted to int
```

That feels strict at first, but it pays off: many mistakes are found by `javac` and the IDE while you type, not by a customer in production. Types also document the code – a method `BigDecimal premium(Policy policy)` tells you what goes in and what comes out.

## Object-oriented: classes and objects

Java is an **object-oriented** language. You model your domain – accounts, policies, claims – as **classes**. A class is a blueprint that bundles data (*fields*) and behavior (*methods*). With `new` you create **objects** from it; each object has its own values.

::tryit{concepts-account}

Here `Account` is the class, `ada` and `alan` are two objects. Both have a `deposit` method, but each keeps its own `balance`.

## The four principles of OOP

Object-oriented programming rests on four ideas. You've just seen the first one.

| Principle | Idea | In Java |
|---|---|---|
| **Encapsulation** | An object hides its state and only lets you change it through methods that enforce the rules | `private` fields, public methods |
| **Abstraction** | You work with *what* something does and ignore *how* | `interface`, `abstract class` |
| **Inheritance** | A class builds on another one and takes over its fields and methods | `class SavingsAccount extends Account` |
| **Polymorphism** | One type, many implementations – the right one is chosen at runtime | A `Policy` variable holds a `CarPolicy` or a `HomePolicy` |

In the `Account` example, nobody can set `balance` to a negative number by accident, because the field is `private` and `deposit` checks every amount – that's **encapsulation**.

**Abstraction** and **polymorphism** work together. An `interface` describes what all policies can do; each class decides how:

::tryit{concepts-polymorphism}

The loop only knows the type `Policy`, yet each object calculates its premium its own way. You can add a `LifePolicy` without changing the loop. This is exactly how frameworks like Spring work: your code depends on interfaces, and the concrete implementation is plugged in.

> [!TIP]
> In modern Java, prefer interfaces and small classes that work together (*composition*) over deep inheritance hierarchies. `extends` is useful, but it ties classes together tightly.

## Automatic memory management

You create objects with `new`, but you never delete them. The JVM's **garbage collector** finds objects that no variable refers to any more and frees their memory automatically. This prevents a whole class of bugs common in languages like C – using freed memory or forgetting to free it.

You still need to be careful with *other* resources such as files or database connections: they are closed explicitly, usually with `try`-with-resources. You'll learn that in the chapter on exceptions.

## Exceptions

When something goes wrong at runtime – invalid input, a missing file, a network error – Java **throws an exception**. It interrupts the normal flow until a `try`/`catch` block handles it. In the account example, `deposit` throws an `IllegalArgumentException` for negative amounts, and `main` catches it.

If nobody catches an exception, the program stops and prints a **stack trace** that shows where the error happened. Reading stack traces is a skill you'll practice a lot.

## Libraries, ecosystem and compatibility

Three more things explain why Java is so common in banks and insurance companies:

- **A large standard library:** collections, dates and times, exact decimals (`BigDecimal`), files, networking, concurrency – included in every JDK.
- **A huge ecosystem:** hundreds of thousands of open-source libraries on Maven Central, and frameworks like **Spring Boot** for web services and data access.
- **Backward compatibility:** code compiled 20 years ago usually still runs on a current JVM. Companies with large, long-lived systems value this more than anything.

Add **multithreading** (many tasks at the same time, built into the language from the start) and the platform independence you learned about earlier, and you have the main reasons Java became the language of enterprise software.
