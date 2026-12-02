---
title: Arrays
minutes: 8
summary: |-
  - An **array** holds a fixed number of values of one type: `int[] claims = {12, 8, 15};` or `new int[12]`.
  - Elements are accessed by **index**, starting at `0`: `claims[0]` is the first, `claims[claims.length - 1]` the last.
  - `length` (no parentheses) is the number of elements; it can't change after creation.
  - New arrays are filled with default values: `0`, `false` or `null`.
  - The classic `for` loop gives you the index; the **enhanced `for`** (`for (int c : claims)`) gives you just the values.
  - An invalid index throws `ArrayIndexOutOfBoundsException`.
quiz:
  - question: 'What is the index of the last element of `int[] months = new int[12];`?'
    options: ['`12`', '`11`', '`1`', '`months.length`']
    answer: 1
    explanation: Indexes run from `0` to `length - 1`. Accessing `months[12]` throws `ArrayIndexOutOfBoundsException`.
  - question: 'What does `new String[3]` contain right after creation?'
    options: [Three empty strings `""`, 'Three times `null`', Nothing – its length is 0, It does not compile without values]
    answer: 1
    explanation: Arrays of objects start with `null` in every slot; arrays of numbers with `0`.
  - question: When is the enhanced `for` loop the right choice?
    options: [When you need the index, When you only need each value in turn, When you want to change the length, Never – it is deprecated]
    answer: 1
exercise:
  example: ex-lists-array-claims
  title: Claims per month
  task: |
    The array `claims` holds the number of claims reported per month. Implement:

    1. `total(claims)` – the sum of all values (`0` for an empty array).
    2. `highest(claims)` – the largest value. Start with `claims[0]`, not `0`.
    3. `last(claims)` – the last value. The starter code has a classic bug – press **Run** first and read the error.
  checks:
    total: '`total` adds up all values'
    highest: '`highest` finds the largest value, also when all values are negative'
    last: '`last` returns the last element without `ArrayIndexOutOfBoundsException`'
---

# Arrays

So far each variable held one value. But a year has twelve months, a customer has many accounts, a bank has millions of transactions. You don't want `claimsJan`, `claimsFeb`, … – you want **one** variable that holds them all. The simplest such container in Java is the **array**.

## Declaring and creating arrays

An array has a type, written with square brackets, and a fixed length. There are two ways to create one:

```java
int[] claims = {12, 8, 15, 9, 11, 14};   // with values: length 6
double[] rates = new double[12];         // empty: 12 times 0.0
String[] policyNumbers = new String[3];  // 3 times null
```

`int[]` reads as "array of `int`". All elements have the same type.

The length is fixed once the array exists. If you need room for one more element, you have to create a new, bigger array – that's why lists (later in this chapter) are more common in everyday code.

New arrays are filled with **default values**: `0` for numbers, `false` for `boolean` and `null` – "no object" – for strings and other objects.

## Indexes and `length`

You access an element by its **index** in square brackets. Indexes start at **0**:

```text
index:    0    1    2    3    4    5
claims: [12,   8,  15,   9,  11,  14]
```

```java
int first = claims[0];                      // 12
int last = claims[claims.length - 1];       // 14
claims[1] = 10;                             // replace a value
```

`claims.length` is the number of elements (6). Note: it's a field, not a method – no parentheses, unlike `text.length()` on a string.

::tryit{lists-arrays}

## Looping over an array

The classic `for` loop runs the index from `0` to `length - 1`. Use it when you need the index – for example to print "Month 3":

```java
for (int i = 0; i < claims.length; i++) {
    IO.println("Month " + (i + 1) + ": " + claims[i]);
}
```

When you only need the values, the **enhanced `for` loop** (also called *for-each*) is shorter and can't get the index wrong:

```java
int total = 0;
for (int count : claims) {    // "for each count in claims"
    total += count;
}
```

Read the colon as "in". The loop variable `count` gets each element in turn. Changing `count` doesn't change the array – it's a copy.

## `ArrayIndexOutOfBoundsException`

Using an index outside `0 … length - 1` doesn't give you a quiet wrong value – the program stops with an exception:

```text
Exception in thread "main" java.lang.ArrayIndexOutOfBoundsException: Index 6 out of bounds for length 6
    at Main.main(Main.java:29)
```

The message tells you exactly what happened: index 6, but the array has length 6 (valid: 0–5). The most common causes are `claims[claims.length]` and loops with `<=` instead of `<`:

```java
for (int i = 0; i <= claims.length; i++) {   // bug: runs one step too far
```

> [!TIP]
> When you see this exception, look at the line number, then ask: what was the index, what is the length – and is my loop condition `<` or `<=`?

## Arrays and methods

Arrays can be parameters and return values like any other type: `int total(int[] claims)`. Remember the previous chapter: the method receives a reference to the *same* array. If it changes an element, the caller sees the change.
