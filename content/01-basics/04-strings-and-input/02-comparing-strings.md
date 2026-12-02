---
title: Comparing Strings
minutes: 6
summary: |-
  - Compare string **contents** with `equals`: `a.equals(b)`. Never use `==` for strings – it checks whether both are the *same object*.
  - `equalsIgnoreCase` ignores upper and lower case: `"gold".equalsIgnoreCase("GOLD")` is `true`.
  - `a.compareTo(b)` gives the sort order: negative if `a` comes first, `0` if equal, positive if `a` comes later.
  - `isEmpty()` is true for `""`; `isBlank()` is also true for strings with only whitespace.
  - Calling a method on `null` crashes; `"DE".equals(country)` is safe even if `country` is `null`.

  ```java
  if (typed.equals(expected)) { … }   // correct
  if (typed == expected) { … }        // bug
  ```
quiz:
  - question: Which expression correctly checks whether `country` contains the text `DE`?
    options: ['`country == "DE"`', '`country.equals("DE")`', '`country = "DE"`', '`country.compareTo("DE") == 1`']
    answer: 1
    explanation: '`equals` compares the characters. `==` compares object identity and can be `false` for two strings with the same text.'
  - question: What does `"Becker".compareTo("Meier")` return?
    options: [A negative number, '`0`', A positive number, '`true`']
    answer: 0
    explanation: '"Becker" comes before "Meier" in alphabetical order, so the result is negative.'
  - question: Which string is blank but not empty?
    options: ['`""`', '`"   "`', '`"x"`', '`" x "`']
    answer: 1
---

# Comparing Strings

"Is the country code `DE`?", "Did the user type `yes`?", "Which name comes first?" – comparing text is everyday work. It's also the place of one of the most famous Java bugs.

## `equals`, not `==`

For primitive types like `int`, `==` compares values: `3 == 3` is `true`. Strings are **objects**, and for objects `==` asks a different question: "Are these the very same object in memory?" Two strings can contain the same text and still be two different objects.

::tryit{strings-compare}

`"de".toUpperCase()` creates a **new** string `"DE"`. It has the same characters as `expected`, but it's a different object, so `==` says `false`. `equals` compares the characters and says `true`.

> [!WARNING]
> Always compare strings with `equals`. Sometimes `==` seems to work – Java reuses string literals that appear in the code – which makes this bug especially sneaky: it passes your quick test and fails with real user input.

## Ignoring case

Users type `gold`, `Gold` or `GOLD`. When case shouldn't matter, use `equalsIgnoreCase`:

```java
"Gold".equalsIgnoreCase("GOLD");   // true
```

## Watch out for `null`

A string variable can also hold `null` – "no string at all". Calling a method on `null` stops the program with a `NullPointerException`:

```java
String country = null;
country.equals("DE");   // NullPointerException
"DE".equals(country);   // false – safe
```

Putting the known literal first is a common idiom. You'll learn more about `null` and exceptions in the chapter on errors.

## Sort order with `compareTo`

`a.compareTo(b)` tells you which string comes first:

| Result | Meaning | Example |
|---|---|---|
| negative | `a` comes before `b` | `"Becker".compareTo("Meier")` |
| `0` | equal | `"Meier".compareTo("Meier")` |
| positive | `a` comes after `b` | `"Meier".compareTo("Becker")` |

Only the sign matters – don't rely on the exact number. Note that `compareTo` compares character codes: all upper-case letters come before all lower-case ones, and umlauts like `Ä` come after `z`. For sorting German names correctly, you'll use a `Collator` later (Basics, chapter "Internationalization"). `compareToIgnoreCase` exists too.

## Empty or blank?

| Method | `""` | `"   "` | `"Ada"` |
|---|---|---|---|
| `isEmpty()` | `true` | `false` | `false` |
| `isBlank()` | `true` | `true` | `false` |

For validating input, `isBlank()` is usually what you want: a name field with three spaces in it is just as empty as one with nothing.

Comparisons return `boolean` values. In the next chapter you'll use them to make decisions with `if`.
