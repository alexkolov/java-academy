---
title: ArrayList and Wrapper Classes
minutes: 9
summary: |-
  - A **list** grows and shrinks as needed: `List<String> policies = new ArrayList<>();`.
  - `<String>` is a **type argument**: a list *of* strings. The compiler then only allows strings in and gives you strings out.
  - Key methods: `add`, `get(index)`, `set`, `remove`, `size()`, `contains`, `isEmpty`. Lists print readably: `[POL-1, POL-2]`.
  - Lists hold objects only, so numbers use **wrapper classes**: `List<Integer>`, `List<Double>`. **Autoboxing** converts `int` ↔ `Integer` automatically.
  - `List.of(…)` creates an **unmodifiable** list – changing it throws `UnsupportedOperationException`.
  - Declare variables as `List` (the interface), create them as `ArrayList` (one implementation).
quiz:
  - question: Why is `List<Integer>` written instead of `List<int>`?
    options: [It is shorter, Lists can only hold objects and `Integer` is the object version of `int`, '`int` is deprecated', There is no difference]
    answer: 1
    explanation: Type arguments must be object types. Autoboxing converts between `int` and `Integer` for you.
  - question: 'What happens on `List.of("a", "b").add("c");`?'
    options: ['The list becomes `[a, b, c]`', 'It throws `UnsupportedOperationException`', It does not compile, '`"c"` replaces `"a"`']
    answer: 1
    explanation: '`List.of` creates an unmodifiable list. For a list you can change, use `new ArrayList<>(List.of("a", "b"))`.'
  - question: 'What does the `<Policy>` in `List<Policy> findAll()` tell you?'
    options: [The method returns one policy, The method returns a list whose elements are `Policy` objects, The list is sorted by policy, Policy is the name of the list]
    answer: 1
  - question: 'How many elements does a list have after `new ArrayList<String>()`?'
    options: ['`0`', '`10`', '`1`', It is `null`]
    answer: 0
exercise:
  example: ex-lists-policies
  title: Working with lists
  task: |
    Implement four list methods. Each returns a **new** list and leaves its input unchanged:

    1. `validPolicies(numbers)` – only the numbers that start with `"POL-"`, in the original order.
    2. `withoutDuplicates(values)` – every value only once, first occurrence wins.
    3. `sum(amounts)` – the sum of a `List<Integer>` (an `int`).
    4. `largeClaims(amounts, limit)` – the amounts that are greater than or equal to `limit`.
  checks:
    valid: '`validPolicies` keeps only numbers starting with `POL-`'
    unique: '`withoutDuplicates` removes repeated values'
    sum: '`sum` adds up all amounts'
    large: '`largeClaims` returns the amounts ≥ limit in a new list'
---

# ArrayList and Wrapper Classes

Arrays have a fixed length. But how many policies will a customer have? How many transactions arrive today? Usually you don't know in advance. That's what **lists** are for – and they are by far the most used container in Java business code.

## A list of something

```java
List<String> policies = new ArrayList<>();
policies.add("POL-1001");
policies.add("POL-1002");
```

Read `List<String>` as "**list of** `String`". The part in angle brackets is a **type argument**: it says what the list contains. From then on the compiler helps you:

- `policies.add(42)` doesn't compile – 42 isn't a string.
- `String first = policies.get(0);` needs no conversion – the compiler knows the element type.

This feature is called **generics**. You'll read it everywhere: in a Spring application a repository method looks like `List<Policy> findByCustomer(String customerId)` – a method that returns a list of `Policy` objects. Writing your own generic types comes in Intermediate; for now it's enough to read `<…>` as "of".

On the right side, `new ArrayList<>()` uses the **diamond** `<>`: Java takes the type argument from the left side, so you don't have to repeat it.

> [!NOTE]
> `List` is an *interface* – it describes what a list can do. `ArrayList` is one *implementation* that stores the elements in an internal array that grows when needed. Declaring the variable as `List` keeps your code independent of the implementation. Interfaces are explained in chapter 9.

## The most important methods

::tryit{lists-arraylist}

| Method | What it does |
|---|---|
| `add(value)` | appends at the end |
| `add(index, value)` | inserts at a position, shifting the rest |
| `get(index)` | returns the element at the index (from 0, like arrays) |
| `set(index, value)` | replaces an element |
| `remove(value)` / `remove(index)` | removes an element |
| `size()` | number of elements – a method, unlike an array's `length` |
| `contains(value)` / `indexOf(value)` | searches with `equals` |
| `isEmpty()` | `true` if there are no elements |

Lists also have a readable text form: `IO.println(policies)` prints `[POL-1001, POL-1003]` – no `Arrays.toString` needed. A wrong index throws `IndexOutOfBoundsException`, the list version of the array exception.

You loop over a list exactly like over an array:

```java
for (String number : policies) {
    IO.println(number);
}
```

## Wrapper classes and autoboxing

Lists – like all generic types – can only hold **objects**, not primitives. `List<int>` doesn't compile. For each primitive type, Java has an object counterpart, a **wrapper class**:

| Primitive | Wrapper class |
|---|---|
| `int` | `Integer` |
| `long` | `Long` |
| `double` | `Double` |
| `boolean` | `Boolean` |
| `char` | `Character` |

Java converts between the two automatically. Putting an `int` into a `List<Integer>` is **autoboxing**, taking it out into an `int` is **unboxing**:

```java
List<Integer> amounts = new ArrayList<>();
amounts.add(250);              // int → Integer
int first = amounts.get(0);    // Integer → int
```

Three traps to know:

- A wrapper variable can be `null`, a primitive can't. Unboxing `null` throws a `NullPointerException`.
- Compare wrapper objects with `equals`, not `==` – just like strings.
- With a `List<Integer>`, `remove(1)` removes the element at **index** 1. To remove the value 1, write `remove(Integer.valueOf(1))`.

## Unmodifiable lists with `List.of`

`List.of(…)` creates a list with fixed content in one line:

```java
List<String> types = List.of("car", "home", "liability");
```

This list is **unmodifiable**: `add`, `remove` and `set` throw `UnsupportedOperationException`. That's a feature – data that can't change can't be changed by mistake. Many methods in Spring applications return such lists.

If you need a changeable list with initial content, copy it: `new ArrayList<>(List.of("car", "home"))`.

## Array or list?

| Use an array when … | Use a list when … |
|---|---|
| the size is fixed and known (12 months) | the number of elements changes |
| you work with primitives in performance-critical code | you work with objects, the normal case |
| an API requires it (e.g. `main(String[] args)`) | you return data from methods or pass it to frameworks |

In everyday business code, lists win by far.
