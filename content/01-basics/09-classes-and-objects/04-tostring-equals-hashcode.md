---
title: toString, equals and hashCode
minutes: 9
summary: |-
  - Every class inherits `toString`, `equals` and `hashCode` from `Object`. The defaults are rarely what you want.
  - `toString()` turns an object into text – used by `IO.println`, string concatenation, logs and the debugger.
  - `==` on objects compares **identity** (same object?). `equals` compares **equality** (same value?). Compare strings and value objects with `equals`.
  - `@Override` marks a method that replaces an inherited one; the compiler reports an error if nothing is replaced.
  - **Contract:** objects that are `equals` must have the same `hashCode`. `HashMap` and `HashSet` use the hash code to find entries – break the rule and they can't find your objects.
  - Typical implementation: `instanceof` check, compare the fields, `Objects.hash(fields…)`. Records generate all three for you.

  ```java
  @Override
  public boolean equals(Object other) {
      return other instanceof Iban that && value.equals(that.value);
  }

  @Override
  public int hashCode() {
      return Objects.hash(value);
  }
  ```
quiz:
  - question: '`a` and `b` are two different objects with the same IBAN. `equals` is implemented correctly. What are `a == b` and `a.equals(b)`?'
    options: ['`true` and `true`', '`true` and `false`', '`false` and `true`', '`false` and `false`']
    answer: 2
    explanation: '`==` checks whether both variables point to the same object; `equals` checks whether the values are equal.'
  - question: A class overrides `equals` but not `hashCode`. What can go wrong?
    options: [Nothing, A `HashSet` may not find an equal object, The class doesn't compile, '`toString` stops working']
    answer: 1
  - question: What does `@Override` do?
    options: [It makes the method faster, It tells the compiler to check that the method really overrides an inherited one, It makes the method `public`, It hides the method from other classes]
    answer: 1
exercise:
  example: ex-classes-iban
  title: An IBAN value object
  task: |
    The class `Iban` normalizes its input (no spaces, upper case), so `"de89 3704 …"` and `"DE893704…"` describe
    the same account. But Java doesn't know that yet.

    1. Override `toString()` so it returns `grouped()`, e.g. `DE89 3704 0044 0532 0130 00`.
    2. Override `equals(Object other)`: two `Iban` objects are equal when their `value` fields are equal. Return
       `false` for `null` and for objects that aren't an `Iban`.
    3. Override `hashCode()` so equal IBANs have the same hash code – `Objects.hash(value)` does the job.

    Mark all three with `@Override`. **Run** shows whether a `HashSet` finds the IBAN.
  checks:
    to-string: '`toString()` returns the IBAN in groups of four'
    equals: '`equals` compares the values and handles `null` and other types'
    hash-code: Equal IBANs have the same hash code
    hash-set: '`HashSet` and `HashMap` treat equal IBANs as the same key'
---

# toString, equals and hashCode

Print an object of your own class and you get something like `Iban@1b6d3586`. Compare two IBANs with the same digits and Java says they're different. Put one into a `HashSet` and it can't be found again. All three surprises have the same cause: three methods every class inherits from `Object`, the root of all classes.

## toString

`toString()` returns a text representation of an object. Java calls it automatically in string concatenation, in `IO.println(object)`, in log messages and in the debugger. The inherited version prints the class name and a hex number – useless for humans. Override it:

```java
@Override
public String toString() {
    return "K-" + value;
}
```

A good `toString` shows the values that identify the object. Leave out secrets such as passwords or full card numbers – `toString` ends up in log files.

## @Override – your first annotation

`@Override` is an **annotation**: a note for the compiler, written with `@`. It says "this method replaces one I inherited". If you make a typo – `toStirng()` or `equals(Iban other)` instead of `equals(Object other)` – the compiler reports an error instead of silently creating a new, unrelated method. Always write it. You'll learn more about annotations at the end of this chapter.

## Identity vs equality

For objects, `==` compares **references**: are both variables pointing to the *same* object? That's **identity**. Usually you want to know whether two objects have the *same value* – **equality**. That's what `equals` is for:

::tryit{classes-equality}

`a` and `b` are two separate objects, so `a == b` is `false`. `CustomerNumber` overrides `equals`, so `a.equals(b)` is `true`. You know this already from strings: always compare them with `equals`, never with `==`.

A typical `equals` has three steps:

```java
@Override
public boolean equals(Object other) {
    if (this == other) return true;                               // same object
    if (!(other instanceof CustomerNumber that)) return false;    // null or another type
    return value.equals(that.value);                              // compare the fields
}
```

The parameter type must be `Object` – that's the method you override. `instanceof CustomerNumber that` checks the type and, if it matches, gives you a variable `that` of type `CustomerNumber`. For `null`, `instanceof` is simply `false`.

## hashCode and why HashMap needs it

A `HashMap` or `HashSet` doesn't compare your object with every entry – that would be slow for a million customers. It first computes `hashCode()`, a number, and looks only in the "bucket" for that number. Then it uses `equals` within the bucket.

That's why the **contract** says: *if two objects are `equals`, they must return the same `hashCode`.* The inherited `hashCode` is based on identity, so two equal customer numbers land in different buckets and `contains` returns `false`. In the example above, comment out `hashCode()` and run again – the set no longer finds `b`.

The easy, correct implementation uses the same fields as `equals`:

```java
@Override
public int hashCode() {
    return Objects.hash(value);
}
```

> [!WARNING]
> Override `equals` and `hashCode` together, using the same fields – or neither. And don't use fields that change for them: if the hash code changes while the object sits in a `HashSet`, it gets lost in the wrong bucket.

## Let the tools help

You don't need to write these methods by hand every time. IDEs generate them (**Generate → equals() and hashCode()**), and in the next chapter you'll meet **records**, which generate all three automatically. Still, you need to understand the rules – bugs from a broken `equals` are among the hardest to find.
