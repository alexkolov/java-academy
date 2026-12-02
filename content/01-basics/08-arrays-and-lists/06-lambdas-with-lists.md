---
title: A First Look at Lambdas
minutes: 8
summary: |-
  - A **lambda** is a small piece of code you pass to a method: `name -> IO.println(name)` means "given `name`, print it".
  - Syntax: parameters, arrow `->`, body. One parameter needs no parentheses; zero or several do: `() -> …`, `(a, b) -> …`. A block body needs `{ }` and `return`.
  - `list.forEach(x -> …)` runs code for each element; `list.removeIf(x -> condition)` removes matching elements.
  - `list.sort(Comparator.comparing(x -> key))` sorts by a key; `.reversed()` flips the order.
  - A **method reference** like `IO::println` or `String::length` is a shorthand for a lambda that just calls one method.
  - Your own functional interfaces and streams follow in Intermediate.

  ```java
  claims.removeIf(amount -> amount < 100);
  customers.sort(Comparator.comparing(String::length));
  customers.forEach(IO::println);
  ```
quiz:
  - question: 'What does `amounts.removeIf(a -> a < 100)` do?'
    options: [Removes the first element below 100, Removes every element below 100, Keeps only the elements below 100, Returns a new list without changing `amounts`]
    answer: 1
  - question: Which lambda is equivalent to the method reference `String::length`?
    options: ['`s -> s.length()`', '`s -> length`', '`() -> String.length()`', '`length -> s`']
    answer: 0
    explanation: The method reference calls `length()` on the element it receives – exactly what `s -> s.length()` does.
  - question: 'In `assertThrows(IllegalArgumentException.class, () -> service.transfer(-5))`, what does `() ->` mean?'
    options: [The method `transfer` is called before `assertThrows`, A lambda without parameters – `assertThrows` runs it itself, later, It is a comment, An empty list]
    answer: 1
    explanation: The lambda packages the call so `assertThrows` can run it and check that it throws.
---

# A First Look at Lambdas

So far you've passed **values** to methods: numbers, strings, lists. Modern Java also lets you pass **behavior** – a small piece of code that the method runs for you. Such a piece of code is a **lambda expression**. You'll see lambdas in almost every Spring application and test, so this lesson teaches you to *read* them. Writing your own advanced ones comes in Intermediate.

## The idea: passing code

Compare two ways to print every customer:

```java
for (String name : customers) {
    IO.println(name);
}

customers.forEach(name -> IO.println(name));
```

Both do the same. In the second line, you hand the list a piece of code – "given a `name`, print it" – and the list runs it for each element. The lambda is `name -> IO.println(name)`.

## The arrow syntax

A lambda has three parts: **parameters**, the **arrow** `->` and a **body**.

```java
name -> IO.println(name)              // one parameter: no parentheses needed
(code, premium) -> code + ": " + premium   // two parameters: parentheses
() -> IO.println("done")              // no parameters: empty parentheses
(a, b) -> {                           // block body: braces and an explicit return
    return Integer.compare(b, a);
}
```

Read the arrow as "goes to" or "becomes". The parameter types are usually left out – the compiler knows them from the context. In `customers.forEach(…)`, `customers` is a `List<String>`, so `name` is a `String`.

A lambda doesn't run where it's written. It's handed to a method, which decides when – and how often – to run it.

::tryit{lists-lambdas}

## Useful list methods that take lambdas

| Call | What it does |
|---|---|
| `list.forEach(x -> …)` | runs the code for each element |
| `list.removeIf(x -> condition)` | removes every element for which the condition is `true` |
| `list.sort(comparator)` | sorts the list in place, using the comparator to compare two elements |
| `map.forEach((key, value) -> …)` | runs the code for each pair of a map |

`removeIf(amount -> amount < 100)` replaces a loop that would be surprisingly tricky to write by hand – removing elements while looping over a list with an enhanced `for` throws a `ConcurrentModificationException`.

## Sorting with `Comparator`

`list.sort` needs to know how to compare two elements. A `Comparator` describes that, and `Comparator.comparing` builds one from a **sort key**:

```java
customers.sort(Comparator.naturalOrder());                       // alphabetical
customers.sort(Comparator.comparing(name -> name.length()));     // by length
customers.sort(Comparator.comparing(String::length).reversed()); // longest first
```

Read `Comparator.comparing(name -> name.length())` as "compare by length". Later you'll sort policies the same way: `policies.sort(Comparator.comparing(Policy::premium))`.

## Method references

Many lambdas just call one existing method. For those, Java has a shorter form, the **method reference**, written with `::`:

| Method reference | Equivalent lambda |
|---|---|
| `IO::println` | `x -> IO.println(x)` |
| `String::length` | `s -> s.length()` |
| `String::toUpperCase` | `s -> s.toUpperCase()` |

`customers.forEach(IO::println)` reads as "for each customer, call `IO.println`". Use a method reference when it's clearer; use a lambda when you need to do a little more.

## Where you'll meet lambdas

Lambdas fit wherever a method expects an interface with exactly one abstract method – a **functional interface**. You don't have to know the details yet; just recognize the patterns:

```java
// a test checks that the code inside the lambda throws an exception
assertThrows(IllegalArgumentException.class, () -> account.withdraw(-5));

// an Optional (chapter 11) runs the lambda only if a value is present
repository.findById(id).ifPresent(policy -> IO.println(policy));

// a stream (Intermediate) filters and transforms a list
List<String> large = claims.stream().filter(c -> c.amount() > 1000).map(c -> c.id()).toList();
```

> [!NOTE]
> In Intermediate you'll write your own functional interfaces, learn `Function`, `Predicate` and `Supplier`, and process data with streams. For now: when you see `->`, think "a piece of code handed to a method".
