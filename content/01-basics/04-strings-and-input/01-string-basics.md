---
title: String Basics
minutes: 8
summary: |-
  - A `String` is text in double quotes. `+` concatenates strings (and other values) into a new string.
  - `length()` counts characters; `charAt(i)` returns the character at index `i` – indexes start at `0`.
  - `substring(start, end)` cuts out a part; `end` is **exclusive**. `substring(start)` goes to the end.
  - `indexOf("x")` finds the first position of a text, or returns `-1`.
  - `toUpperCase()`, `toLowerCase()`, `strip()` (remove outer whitespace), `replace(old, new)`.
  - Strings are **immutable**: every method returns a *new* string. Keep the result: `s = s.strip();`

  ```java
  String iban = " de89 3704 ";
  String clean = iban.strip().replace(" ", "").toUpperCase(); // "DE893704"
  ```
quiz:
  - question: What does `"Policy".substring(1, 4)` return?
    options: ['`"Pol"`', '`"oli"`', '`"olic"`', '`"Poli"`']
    answer: 1
    explanation: Index 1 is `o`; the end index 4 is not included, so you get the characters at 1, 2 and 3.
  - question: '`String s = "ada"; s.toUpperCase(); IO.println(s);` – what is printed?'
    options: ['`ada`', '`ADA`', '`Ada`', Nothing – it does not compile]
    answer: 0
    explanation: Strings are immutable. `toUpperCase()` returns a new string, which is thrown away here. Write `s = s.toUpperCase();` to keep it.
  - question: What does `"DE89".indexOf("X")` return?
    options: ['`0`', '`-1`', '`4`', It throws an error]
    answer: 1
  - question: What is `"Ada".length()`?
    options: ['`2`', '`3`', '`4`']
    answer: 1
exercise:
  example: ex-strings-iban
  title: Clean up and mask an IBAN
  task: |
    Customers type IBANs in every possible way: with spaces, in lower case, with blanks around them. Complete the four methods in `Main.java`:

    1. `compact(iban)` removes spaces at both ends and inside and converts to upper case: `" de89 3704 0044 0532 0130 00 "` → `"DE89370400440532013000"`.
    2. `countryCode(iban)` returns the first two letters of the compact IBAN: `"DE"`.
    3. `bankCode(iban)` returns the 8-digit bank code of a German IBAN – index 4 up to (not including) 12: `"37040044"`.
    4. `masked(iban)` shows only the first and last four characters: `"DE89 **** 3000"`.

    Tip: the other methods can call `compact(iban)` first.
  checks:
    compact: '`compact` removes all spaces and converts to upper case'
    country-code: '`countryCode` returns the first two letters, e.g. `DE`'
    bank-code: '`bankCode` returns the bank code, e.g. `37040044`'
    masked: '`masked` returns e.g. `DE89 **** 3000`'
---

# String Basics

Names, policy numbers, IBANs, addresses – a large part of business data is text. In Java, text is a `String`.

## Strings and concatenation

A string literal is text in double quotes. With `+` you join strings – and any other value – into a new string:

```java
String firstName = "Ada";
String lastName = "Lovelace";
String holder = firstName + " " + lastName;      // "Ada Lovelace"
String info = holder + " has " + 3 + " policies"; // numbers are converted to text
```

A string can also be empty: `""`. Special characters are written with a backslash: `\"` for a quote inside a string, `\n` for a line break, `\\` for a backslash.

## Characters and positions

A string is a sequence of characters. Each one has a position – its **index** – starting at `0`:

```text
 A  d  a     L  o  v  e  l  a  c  e
 0  1  2  3  4  5  6  7  8  9 10 11
```

```java
String holder = "Ada Lovelace";
holder.length();       // 12
holder.charAt(0);      // 'A'  – a char
holder.charAt(11);     // 'e'  – the last one is length() - 1
holder.indexOf(' ');   // 3    – position of the first space
holder.indexOf("Lo");  // 4
holder.indexOf("x");   // -1   – not found
```

Asking for a position that doesn't exist, like `charAt(12)`, stops the program with a `StringIndexOutOfBoundsException`.

## Cutting out parts with `substring`

`substring(start, end)` returns the characters from `start` up to, but **not including**, `end`. `substring(start)` goes to the end of the string:

```java
holder.substring(0, 3);   // "Ada"
holder.substring(4);      // "Lovelace"
```

The exclusive end looks odd at first, but it's practical: the length of the result is always `end - start`, and `indexOf` results fit right in:

```java
int space = holder.indexOf(' ');
String first = holder.substring(0, space);      // "Ada"
String last = holder.substring(space + 1);      // "Lovelace"
```

## Cleaning up text

Input from users or files is rarely clean. These methods help:

| Method | Does | Example | Result |
|---|---|---|---|
| `strip()` | removes whitespace at both ends | `"  KFZ-1  ".strip()` | `"KFZ-1"` |
| `toUpperCase()` | all upper case | `"de89".toUpperCase()` | `"DE89"` |
| `toLowerCase()` | all lower case | `"Ada".toLowerCase()` | `"ada"` |
| `replace(a, b)` | replaces every `a` by `b` | `"1 2 3".replace(" ", "")` | `"123"` |

You'll also see the older `trim()`. It does almost the same as `strip()`, but `strip()` also knows about Unicode whitespace – prefer it in new code.

## Strings are immutable

No string method changes the string it's called on. Each returns a **new** string:

```java
String iban = "de89";
iban.toUpperCase();          // result is thrown away!
IO.println(iban);            // de89

iban = iban.toUpperCase();   // keep the result
IO.println(iban);            // DE89
```

Because each method returns a string, you can chain calls:

```java
String clean = " de89 3704 ".strip().replace(" ", "").toUpperCase();   // "DE893704"
```

Why immutable? A string you pass to another part of the program can never be changed behind your back. That makes strings safe to share – important when an IBAN or a customer ID flows through many layers of an application.

## Try it

::tryit{strings-basics}

Change `holder` to your own name. What happens with a name that has no space? (Hint: look at what `indexOf` returns.)
