---
title: From a Compact File to a Class
minutes: 7
summary: |-
  - A compact source file (`void main()` without a class) is a shortcut for small programs – the compiler wraps it in a class for you.
  - Real applications are made of many **classes**, written out explicitly: `public class Main { … }`.
  - The classic entry point is `public static void main(String[] args)`: `public` so the JVM can call it, `static` so no object is needed, `args` for command-line arguments.
  - One **public** top-level class per file, and the file name must match: `Customer.java` holds `public class Customer`.
  - Both forms are valid Java 25. Existing code, frameworks and Spring Boot use the classic form – you'll read it every day.

  ```java
  public class Main {
      public static void main(String[] args) {
          IO.println("Hello from a class");
      }
  }
  ```
quiz:
  - question: A file contains `public class Policy { … }`. What must the file be called?
    options: ['`Main.java`', '`policy.java`', '`Policy.java`', Any name ending in `.java`]
    answer: 2
    explanation: A public top-level class must live in a file with exactly its name – including upper and lower case.
  - question: Why is the classic `main` method `static`?
    options: [So that it runs faster, So that the JVM can call it without creating an object first, Because `static` methods can't throw exceptions, It isn't – `static` is optional and has no meaning]
    answer: 1
  - question: Which statement about compact source files is true?
    options: [They are a preview feature, They can't be used in Java 25, The compiler wraps the methods in a class for you, They can only contain one method]
    answer: 2
    explanation: Compact source files are final in Java 25. They're ideal for learning and small scripts; larger programs use explicit classes.
---

# From a Compact File to a Class

Up to now every program was a single file with `void main()`. That's perfect for learning, but no bank runs its core system from one file. Real applications consist of hundreds of **classes**, each in its own file. In this lesson you write your first explicit class and meet the `main` method you'll find in every existing Java project.

## What the compiler did for you

A compact source file looks like this:

```java
void main() {
    IO.println("Hello");
}
```

Java has always required that every method lives inside a class. So the compiler quietly wraps your methods in a class without a name you can use. This is a convenience added in Java 25 (JEP 512) to make the first steps easier. Behind the scenes it's still a class.

## The classic form

Here is the same program written out the way Java code was written for 30 years – and still is in almost every project:

```java
public class Main {

    public static void main(String[] args) {
        IO.println("Hello");
    }
}
```

Each word has a job:

| Part | Meaning |
|---|---|
| `public class Main` | Declares a class named `Main` that everyone may use |
| `public` (on the method) | The JVM, which lives "outside" your code, may call it |
| `static` | The method belongs to the class itself, so the JVM can call it without creating a `Main` object first |
| `void` | It returns nothing |
| `String[] args` | The command-line arguments, e.g. `java Main.java --dry-run` gives `args[0] = "--dry-run"` |

> [!NOTE]
> `IO.println` works in every class. In existing code you'll mostly see `System.out.println(…)` – the older way to print a line. Both write to the console.

## One public class per file

As soon as you have more than one class, you put each into its own file. The rule: a file may contain **one public top-level class**, and the file name must be exactly the class name plus `.java`.

::tryit{classes-main-class}

`Main.java` holds `Main`, `Customer.java` holds `Customer`. `Main` creates two `Customer` objects with `new` and calls a method on each. Don't worry about the details of `Customer` yet – the next lesson takes it apart.

Why the strict naming rule? The compiler and tools find a class by its file. If you see `Customer` in code, you know to open `Customer.java`. In a project with 2,000 classes, that predictability is worth a lot.

## Why both forms exist

| Aspect | Compact source file | Explicit class |
|---|---|---|
| Use for | Learning, small scripts, quick experiments | Everything else |
| Entry point | `void main()` | `public static void main(String[] args)` |
| Several classes | Not really | Yes, one file per class |
| Seen in Spring Boot | Never | Always – `SpringApplication.run(App.class, args)` starts from a classic `main` |

From now on this course writes explicit classes. You'll keep `IO.println` and `IO.readln`, but everything lives in a class.

> [!TIP]
> In the IDE, create a class with **New → Java Class** and type only the name. The IDE creates the file with the right name and the class declaration for you.
