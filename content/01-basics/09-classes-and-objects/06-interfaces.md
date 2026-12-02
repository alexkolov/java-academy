---
title: Interfaces
minutes: 9
summary: |-
  - An **interface** is a contract: it lists methods (*what*) without implementing them (*how*).
  - A class signs the contract with `implements` and must implement every abstract method – mark them `@Override` and `public`.
  - **Program against the interface:** fields, parameters and variables use the interface type (`PremiumCalculator`), only `new` names the concrete class.
  - **Polymorphism:** the same call `calculator.monthlyPremiumCents(age)` runs the code of whatever object is behind the variable.
  - `default` methods add shared behavior to an interface, built on its abstract methods.
  - Spring injects dependencies by interface, and Spring Data repositories *are* interfaces – Spring writes the implementation.
  - `extends` builds a class on another class; prefer interfaces (details in Intermediate "Inheritance and Interfaces").

  ```java
  public interface PremiumCalculator {
      long monthlyPremiumCents(int age);
  }

  public class FlatRateCalculator implements PremiumCalculator {
      @Override
      public long monthlyPremiumCents(int age) { return 3000; }
  }
  ```
quiz:
  - question: Can you write `new PremiumCalculator()` if `PremiumCalculator` is an interface?
    options: [Yes, No – an interface has no implementation; you create an object of a class that implements it, Only if it has `default` methods, Only inside the same package]
    answer: 1
  - question: '`QuoteService` has a field `private final PremiumCalculator calculator;`. What is the advantage over `private final AgeBasedCalculator calculator;`?'
    options: [Any implementation can be passed in – e.g. a different tariff or a fake in a test – without changing `QuoteService`, It is faster, It needs less memory, There is no advantage]
    answer: 0
  - question: A class `implements` an interface but doesn't implement one of its abstract methods. What happens?
    options: [The method returns `null`, An exception when the method is called, A compile error, The `default` method of `Object` is used]
    answer: 2
exercise:
  example: ex-classes-premium-calculator
  title: An age-based premium calculator
  task: |
    The interface `PremiumCalculator` and a `FlatRateCalculator` already exist.

    1. Let `AgeBasedCalculator` implement `PremiumCalculator`.
    2. Implement `monthlyPremiumCents(int age)`: `2000` cents in general, `3000` for drivers under 25, `2500` for
       60 and older.
    3. In `QuoteService`, store the calculator from the constructor in a `private final` field.
    4. Implement `quote(int age)`: ask the calculator and return e.g. `Monthly premium for age 30: 20.00 EUR`
       (use the helper `euros(…)`).

    `QuoteService` must only know the interface – it should work with any calculator. Then remove the `//` in
    `Main.java` and press **Run**.
  checks:
    implements: '`AgeBasedCalculator` implements `PremiumCalculator`'
    age-rules: The premium depends on the age as described
    quote-uses-calculator: '`QuoteService.quote` uses whichever calculator it was given'
---

# Interfaces

An insurer has more than one tariff. Car insurance for young drivers is calculated differently from a flat-rate travel policy, and next year marketing invents a third model. You don't want to rewrite the quote logic every time. **Interfaces** let you separate *what* is done from *how* it's done – and they are the single most important idea for understanding Spring.

## An interface is a contract

An interface lists methods without bodies. It describes what every implementation must be able to do:

```java
public interface PremiumCalculator {

    long monthlyPremiumCents(int age);
}
```

Methods in an interface are automatically `public` and *abstract* – there's no code, only the signature. You can't create an object of an interface, because there's nothing to run.

A class **implements** the contract:

```java
public class FlatRateCalculator implements PremiumCalculator {

    @Override
    public long monthlyPremiumCents(int age) {
        return 3000;
    }
}
```

The compiler checks the contract: forget a method and the class doesn't compile. `@Override` documents that the method comes from the interface. The method must be `public`, like in the interface.

## Programming against the interface

The class that *uses* a calculator only mentions the interface:

::tryit{classes-interfaces}

`QuoteService` has a field of type `PremiumCalculator` and gets the object in its constructor. It has no idea whether it's talking to an `AgeBasedCalculator` or a `FlatRateCalculator` – and it doesn't need to. In `main`, the concrete class appears only once, after `new`.

That is **polymorphism** in one sentence: one variable type, many object types, and at runtime Java runs the method of the actual object. Swap the implementation, and `QuoteService` keeps working unchanged. You can even pass in a fake calculator in a test that always returns `1234` – the exercise checks do exactly that.

## Default methods

Since Java 8 an interface can also contain `default` methods with a body. They build on the abstract methods and are inherited by all implementations:

```java
default long yearlyPremiumCents(int age) {
    return monthlyPremiumCents(age) * 12;
}
```

`QuoteService` above calls `yearlyPremiumCents`, although neither calculator class implements it. Use default methods sparingly – for small helpers, not for business logic.

## Why this matters for Spring

Spring works exactly like `main` above, only automatically. You declare what a class needs in its constructor, and Spring passes in a matching object – this is called **dependency injection**:

```java
@Service
class QuoteService {
    private final PremiumCalculator calculator;

    QuoteService(PremiumCalculator calculator) {   // Spring finds an implementation and passes it in
        this.calculator = calculator;
    }
}
```

Spring Data goes one step further: you write only an *interface* such as `interface PolicyRepository extends JpaRepository<Policy, Long>`, and Spring generates the implementation that talks to the database at startup. Without interfaces, none of that would be possible.

## A word on extends

A class can also build on another *class* with `extends`: `class SavingsAccount extends Account` inherits all fields and methods of `Account` and can override some. An interface can extend another interface the same way. Java allows only one superclass but many interfaces:

```java
class CarPolicy extends Policy implements Renewable, Cancellable { … }
```

Inheritance between classes couples them tightly – a change in `Account` can break `SavingsAccount`. Modern Java code prefers small interfaces and objects that work together. You'll go deeper in Intermediate "Inheritance and Interfaces".
