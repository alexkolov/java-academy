---
title: Your First Program
minutes: 7
summary: |-
  - Since Java 25 a program can be a single method: `void main() { … }` in a file like `Main.java` (a *compact source file*).
  - `IO.println(value)` prints a line, `IO.print(value)` prints without a line break.
  - Statements end with `;`, blocks are wrapped in `{ }`.
  - Comments: `// to the end of the line` and `/* across lines */`.

  ```java
  void main() {
      IO.println("Hello, Java!");
  }
  ```
quiz:
  - question: Which is a complete Java 25 program in `Main.java`?
    options:
      - '`IO.println("Hi");`'
      - '`void main() { IO.println("Hi"); }`'
      - '`main: print("Hi")`'
      - '`function main() { console.log("Hi") }`'
    answer: 1
    explanation: A compact source file needs at least a `main` method; statements cannot stand alone at the top level.
  - question: What is the difference between `IO.print` and `IO.println`?
    options: [There is none, '`println` adds a line break after the text', '`print` only works with numbers', '`println` prints to a file']
    answer: 1
  - question: Which line is a comment?
    options: ['`# note`', '`// note`', '`<!-- note -->`', '`-- note`']
    answer: 1
exercise:
  example: ex-greeting
  title: Say hello
  task: |
    Complete `Main.java`:

    1. `main` prints two lines: `Hello, Java!` and `I am learning Java 25.`
    2. The method `greet` returns a greeting for any name, e.g. `greet("Ada")` returns `"Hello, Ada!"`.

    Press **Check** to run the automatic checks.
  checks:
    first-line: The first line is `Hello, Java!`
    two-lines: The output is exactly these two lines
    greet: '`greet("Ada")` returns `"Hello, Ada!"`'
---

# Your First Program

Traditionally, the first program in any language prints "Hello, World!". In Java 25 that takes just three lines.

## Hello, Java!

::tryit{hello-world}

Let's look at the pieces:

- `void main() { … }` declares the **main method** – the place where your program starts. `void` means it doesn't return a value.
- `IO.println("Hello, Java!");` prints the text and a line break. Text in double quotes is a **string**.
- Every statement ends with a **semicolon** `;`. Curly braces `{ }` group statements into a **block**.

> [!NOTE]
> A file that contains methods without a surrounding class is called a **compact source file** (JEP 512, final in Java 25). Java wraps it in a class for you. Later in the course you'll write classes yourself – and see the classic `public static void main(String[] args)`.

## Printing

`IO` is a small helper class in `java.lang` (available everywhere, no import needed):

```java
IO.println("Total:");   // prints and ends the line
IO.print("4");          // prints, stays on the same line
IO.print(" + 2");
IO.println();           // just a line break
```

Output:

```text
Total:
4 + 2
```

You'll also meet the traditional `System.out.println(…)` in existing code. It does the same thing; `IO.println` is simply shorter.

## Comments

Comments are notes for humans – the compiler ignores them.

```java
// A single-line comment runs to the end of the line.

/*
 * A block comment can span
 * several lines.
 */
```

## When something is wrong

If your code has a mistake, the compiler refuses to run it and tells you where. Try removing the semicolon after `IO.println("Hello, Java!")` above and press **Run**: you'll see an error like `';' expected` with the line number. Click the location to jump to it.
