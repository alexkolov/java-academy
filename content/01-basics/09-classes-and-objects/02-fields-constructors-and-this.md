---
title: Fields, Constructors and this
minutes: 9
summary: |-
  - A class declares **fields** (the state) and **methods** (the behavior). Every object created with `new` gets its own copy of the fields.
  - A **constructor** has the class name and no return type. It runs once per `new` and puts the object into a valid starting state.
  - `this.number = number;` – `this` is the current object; it tells the field apart from a parameter with the same name.
  - `this(…)` as the first statement calls another constructor of the same class – handy for defaults.
  - Without any constructor, Java adds an empty **default constructor**. As soon as you write one yourself, it's gone.
  - A `final` field must be set exactly once, in the constructor, and never changes afterwards. Make fields `final` whenever you can.

  ```java
  public class Policy {
      final String number;
      long monthlyPremiumCents;

      Policy(String number, long monthlyPremiumCents) {
          this.number = number;
          this.monthlyPremiumCents = monthlyPremiumCents;
      }
  }
  ```
quiz:
  - question: What does `this.number = number;` do in a constructor?
    options: [It compares the field with the parameter, It assigns the parameter `number` to the field `number` of the new object, It assigns the field to the parameter, Nothing – it's the same variable]
    answer: 1
    explanation: Inside the constructor, `number` alone means the parameter. `this.number` is the field of the object being created.
  - question: A class only has the constructor `Policy(String number)`. What happens with `new Policy()`?
    options: [A compile error – there is no constructor without parameters, Java uses the default constructor, '`number` is set to `null`', The program crashes at runtime]
    answer: 0
    explanation: The default constructor only exists if you write no constructor at all.
  - question: A field is declared as `final String holder;`. When can you assign it?
    options: [Anywhere and as often as you like, Only in `static` methods, Exactly once – in the declaration or in every constructor, Never – `final` fields are always `null`]
    answer: 2
exercise:
  example: ex-classes-policy
  title: A policy class
  task: |
    `Policy.java` has fields and two constructors, but they don't work yet.

    1. Fix the first constructor: right now `number = number;` assigns each parameter to itself. Use `this.` so the
       fields get the values.
    2. Make the second constructor `Policy(number, holder)` call the first one with `this(…)` and a monthly premium
       of `2500` cents.
    3. Implement `yearlyPremiumCents()`: twelve monthly premiums.
    4. Make `number` and `holder` `final` – a policy number and its holder never change. Leave the premium non-final.

    Press **Run** to see the output, **Check** to test.
  checks:
    constructor: The three-argument constructor sets all fields
    default-premium: '`new Policy(number, holder)` uses a default premium of 2500 cents'
    yearly: '`yearlyPremiumCents()` returns twelve monthly premiums'
    final-fields: '`number` and `holder` are `final`, the premium is not'
---

# Fields, Constructors and this

A **class** is a blueprint, an **object** is a thing built from it. The class `Policy` describes what every policy has – a number, a holder, a premium. The objects are the actual policies of Ada and Alan, each with its own values. This lesson shows how a class stores state and how objects get their starting values.

## Fields: the state of an object

Variables declared directly in the class body – not inside a method – are **fields**. Every object gets its own copy:

```java
public class Policy {
    String number;
    String holder;
    long monthlyPremiumCents;
}
```

You create objects with `new` and reach their fields and methods with a dot:

```java
Policy car = new Policy();
car.number = "P-1001";
Policy home = new Policy();
home.number = "P-1002";     // car.number is still "P-1001"
```

The variable `car` doesn't hold the object itself but a **reference** to it – like an address. Two variables can point to the same object; then a change through one is visible through the other.

> [!NOTE]
> Money in this chapter is counted in whole cents as `long`. That's exact, unlike `double`. Real applications use `BigDecimal`, which you'll meet in Intermediate "Money and Currencies".

## Constructors

Setting each field by hand after `new` is tedious and error-prone: it's easy to forget one and end up with a policy without a number. A **constructor** solves this. It has the same name as the class, no return type, and runs exactly once for every `new`:

::tryit{classes-constructors}

`new Policy("P-1001", "Ada Lovelace", 4250)` calls the constructor with three arguments. When it's done, the object is complete. That's the main job of a constructor: an object should be valid from the first moment.

## this

Inside the constructor, the parameter `number` hides the field `number` – both have the same name. `this` is a reference to the current object, so `this.number` always means the field:

```java
Policy(String number, String holder, long monthlyPremiumCents) {
    this.number = number;        // field = parameter
    this.holder = holder;
    this.monthlyPremiumCents = monthlyPremiumCents;
}
```

Forget the `this.` and you write `number = number;` – the parameter is assigned to itself and the field stays `null`. The compiler accepts it; the IDE warns you. It's one of the most common beginner bugs.

A class can have several constructors with different parameters. With `this(…)` as the **first** statement, one constructor calls another. That keeps the assignments in one place:

```java
Policy(String number, String holder) {
    this(number, holder, 2500);   // default premium
}
```

## The default constructor

If you write no constructor at all, Java adds an invisible one without parameters: `Policy() {}`. That's why `new Policy()` worked in the first snippet. As soon as you write any constructor yourself, the default one disappears. That's intended: if your class needs a number, nobody should be able to create a policy without one.

Fields you don't set get default values: `0` for numbers, `false` for `boolean`, `null` for objects such as `String`.

## final fields

Some values never change once the object exists – a policy number, an IBAN, a customer's date of birth. Mark those fields `final`:

```java
final String number;
```

The compiler then enforces two rules: every constructor must set the field exactly once, and no code may change it later. Remove the `//` in the last line of `Main.java` above to see the error.

`final` fields make code easier to understand: you know the value can't change behind your back. You'll see them everywhere in Spring – a service keeps its collaborators in `private final` fields that are set in the constructor.

> [!TIP]
> Start with every field `final`. Remove `final` only when the value really needs to change.
