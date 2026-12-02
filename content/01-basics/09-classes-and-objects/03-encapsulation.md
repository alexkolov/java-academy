---
title: Encapsulation
minutes: 8
summary: |-
  - **Encapsulation:** an object keeps its fields `private` and offers methods that change them only according to its rules.
  - `private` members are visible only inside their own class; the compiler rejects every access from outside.
  - An **invariant** is a rule that is always true for an object, e.g. "the balance is never negative". Constructors and methods check it, so no caller can break it.
  - **Getters** (`getBalanceCents()`) give read access. Many setters are a smell: `setBalanceCents(…)` bypasses every rule – offer business methods like `deposit` and `withdraw` instead.
  - Access levels: `private` (class) < no modifier (package) < `protected` < `public` (everyone).

  ```java
  public class Account {
      private long balanceCents;

      void withdraw(long amountCents) {
          if (amountCents > balanceCents) {
              throw new IllegalStateException("Insufficient funds");
          }
          balanceCents -= amountCents;
      }
  }
  ```
quiz:
  - question: Code outside `Account` writes `account.balanceCents = -500;`. The field is `private`. What happens?
    options: [The balance becomes -500, An exception at runtime, The value is ignored, A compile error]
    answer: 3
  - question: Why is `setBalanceCents(long cents)` usually a bad idea for an account?
    options: [Setters are slower than fields, It lets any caller bypass the rules of `deposit` and `withdraw`, Java forbids setters for `long` fields, Getters and setters must always come in pairs]
    answer: 1
    explanation: The account should decide how its balance changes. A setter hands that decision to every caller.
  - question: What is an invariant?
    options: [A rule that is true for an object at all times, A field that is `final`, A method without parameters, A variable that cannot be `null`]
    answer: 0
---

# Encapsulation

In the last lesson every field could be changed from anywhere: `car.monthlyPremiumCents = 3999;`. For a bank account that would be a disaster. Any piece of code could set the balance to minus one million. **Encapsulation** is the answer: the object hides its state and lets you change it only through methods that enforce the rules.

## private

The keyword `private` makes a field (or method) visible only inside its own class:

```java
public class Account {
    private long balanceCents;
}
```

Now `account.balanceCents = -1_000_000;` in another class is a **compile error**. The only code that can touch the balance is the code in `Account.java` – a few dozen lines you can read and test, instead of the whole application.

Java has four access levels:

| Modifier | Visible in |
|---|---|
| `private` | The same class only |
| (none) | The same package – you'll meet packages two lessons from now |
| `protected` | The same package and subclasses |
| `public` | Everywhere |

Rule of thumb: fields are `private`, methods are as open as they need to be.

## Invariants

An **invariant** is a rule that is true for an object from the moment it's created until it's gone. For an account: "the balance is never negative". For a policy: "it always has a number".

The class protects its invariants in every place that changes state – the constructor and the methods:

::tryit{classes-account-invariant}

`withdraw` checks first and changes the balance only if the rule still holds afterwards. If not, it **throws an exception**: `throw new IllegalStateException(…)` stops the method immediately, and nothing changes. You'll learn exceptions properly in the chapter "Handling Errors" – for now, think of it as "refuse and report". Remove the `//` in front of the last line and run the program to see it.

Because `balanceCents` is private and every change goes through `deposit` or `withdraw`, the invariant holds no matter how much code uses the class. That's the real value of encapsulation: you check the rules in *one* place.

## Getters – and why setters are often a smell

Other code still needs to *read* the balance. A **getter** is a method that returns a field:

```java
long getBalanceCents() {
    return balanceCents;
}
```

The classic JavaBeans convention is `getX()`/`setX(…)` for every field, and many IDEs generate both with one click. Be careful with **setters**:

```java
void setBalanceCents(long balanceCents) {      // don't
    this.balanceCents = balanceCents;
}
```

A setter like this makes the field effectively public again. Every rule in `withdraw` can be bypassed with `setBalanceCents(-500)`. Instead, offer methods that say what happens in business terms – `deposit`, `withdraw`, `cancel`, `changeAddress` – and check the rules there.

> [!NOTE]
> You'll still see many setters in practice: JPA entities and some frameworks need them, and old code is full of them. That's fine where a class is only a data container. For objects with rules, prefer business methods.

## Encapsulation pays off later

Encapsulation also lets you change the *inside* of a class without touching its users. If `Account` switches from `long` cents to `BigDecimal` one day, only `Account.java` changes – callers still call `deposit` and `getBalance…`. In a large banking system with many teams, this is how you keep changes small and safe.
