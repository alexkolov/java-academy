---
title: Static Members and Packages
minutes: 8
summary: |-
  - `static` members belong to the **class**, not to an object: one value shared by all objects, called as `Policy.created()`.
  - Constants are `static final`, named in `UPPER_SNAKE_CASE`: `public static final int INSURANCE_TAX_PERCENT = 19;`.
  - A static method can't use instance fields or `this` – there is no object.
  - **Packages** group classes: `package de.example.insurance;` as the first line, the folder `de/example/insurance/` on disk.
  - Package names are the company's domain reversed, all lower case: `de.example.insurance.claims`.
  - `import de.example.insurance.Policy;` lets you use a class from another package by its short name. `java.lang` (`String`, `Integer`, `Math`, `IO`) is imported automatically.

  ```java
  package de.example.insurance;

  import java.util.List;

  public class Policy { … }
  ```
quiz:
  - question: A field is declared as `private static int created;`. How many copies exist when there are 100 policies?
    options: [One – it belongs to the class, '100', None until it's assigned, Two]
    answer: 0
  - question: Where does the class `de.example.insurance.Policy` live in the source folder?
    options: ['`Policy.java`', '`insurance.Policy.java`', '`de/example/insurance/Policy.java`', '`de.example.insurance/Policy.java`']
    answer: 2
  - question: Why can you use `String` and `Integer` without an `import`?
    options: [They are keywords, '`import` is optional for all classes', They are in the same package as your code, Everything from `java.lang` is imported automatically]
    answer: 3
---

# Static Members and Packages

Two more building blocks before you can read real project code: `static`, which you've already seen on `main`, and **packages**, which bring order into thousands of classes.

## static: belongs to the class

Fields and methods you've written so far belong to an **object** – each policy has its own number. Sometimes a value belongs to the *class as a whole*: a counter of all policies created, or the insurance tax rate. Mark such members `static`:

```java
public class Policy {
    private static int created = 0;   // one counter for ALL policies
    private final String number;      // one number PER policy

    public Policy() {
        created++;
        this.number = "P-" + (1000 + created);
    }

    public static int created() {
        return created;
    }
}
```

You call static methods on the class name: `Policy.created()`, `Integer.parseInt("42")`, `Math.max(a, b)`. A static method has no object, so it can't use instance fields or `this`. That's why `main` is static: the JVM calls it before any of your objects exist.

**Constants** are `static final` fields, named in capital letters with underscores:

```java
public static final long MINIMUM_PREMIUM_CENTS = 500;
```

A class with only static members – helpers like `Math` – is called a **utility class**. Give it a `private` constructor so nobody creates pointless objects of it.

> [!WARNING]
> Use static fields for constants, not for changing data. A static mutable field is global state: every part of the program can change it, and in a server with many parallel requests that leads to bugs that are hard to reproduce. Spring services keep their dependencies in instance fields for this reason.

## Packages

A large application has thousands of classes, and many would like the same name – `Account` in the banking module and `Account` in the user management. **Packages** are namespaces that keep them apart. The first line of a file declares the package, and the folder structure must match:

```text
src/main/java/
  de/example/insurance/Policy.java        → package de.example.insurance;
  de/example/insurance/PremiumRules.java  → package de.example.insurance;
  de/example/banking/Account.java         → package de.example.banking;
```

The full name of a class includes its package: `de.example.insurance.Policy`. That name is unique worldwide, because package names follow a convention: **your company's internet domain reversed**, all lower case, then the application and the area – `de.example.insurance.claims`, `com.bank.payments.sepa`.

## import and java.lang

To use a class from another package, you `import` it once at the top of the file and then use the short name:

::tryit{classes-packages}

`Main` imports `Policy` and `PremiumRules` from `de.example.insurance` and `ArrayList`/`List` from `java.util`. `Integer` and `IO` need no import: everything in **`java.lang`** – `String`, `Integer`, `Math`, `Object`, `System`, `IO` – is imported automatically. Classes in the *same* package need no import either.

Notice the `public` on `Policy` and its methods. Without a modifier, members are visible only inside their own package – a useful way to hide helper classes from the rest of the application.

> [!TIP]
> Avoid wildcard imports like `import java.util.*;` in project code – explicit imports show at a glance what a class depends on. Your IDE adds and removes imports automatically.

## Packages in a Spring project

A Spring Boot application has one **root package**, e.g. `de.example.insurance`, with the `@SpringBootApplication` class in it. Spring scans that package and all packages below it for your components. You'll typically see one subpackage per feature – `de.example.insurance.policy`, `de.example.insurance.claim` – each with its controller, service and repository.
