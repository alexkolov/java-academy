---
title: What is Java?
minutes: 6
summary: |-
  - Java source code (`.java`) is compiled by `javac` into **bytecode** (`.class`).
  - The **JVM** (Java Virtual Machine) runs bytecode on any operating system – "write once, run anywhere".
  - The **JDK** contains the compiler, the JVM and tools; you need it to develop.
  - A new Java version comes out every 6 months; every 2 years one is a **long-term support (LTS)** release. This course uses **Java 25 LTS**.
quiz:
  - question: What does the Java compiler `javac` produce?
    options: [Machine code for your processor, Bytecode in `.class` files, JavaScript, An `.exe` file]
    answer: 1
    explanation: '`javac` turns source code into platform-independent bytecode, which the JVM then runs.'
  - question: Which part runs Java bytecode?
    options: [The JDK installer, The JVM, The text editor, The operating system directly]
    answer: 1
    explanation: The Java Virtual Machine loads, verifies and executes bytecode – and compiles hot code to machine code at runtime (JIT).
  - question: Why does this course use Java 25?
    options: [It is the newest preview release, It is the current long-term support (LTS) release, It is the only version with classes, Older versions cannot print text]
    answer: 1
---

# What is Java?

Java is one of the most widely used programming languages in the world. Banks, insurers, online shops and many of the systems you use every day run on Java – usually on servers, but also on Android phones and in embedded devices.

## From source code to a running program

You write Java code in plain text files ending in `.java`. Before the computer can run it, two steps happen:

1. The **compiler** `javac` checks your code and translates it into **bytecode** – compact instructions stored in `.class` files.
2. The **Java Virtual Machine (JVM)** loads the bytecode and runs it. While the program runs, the JVM compiles frequently used code into fast machine code (*just-in-time compilation*).

```bash
javac Main.java   # compile: creates Main.class
java Main         # run the bytecode on the JVM
```

> [!TIP]
> For small programs you can skip the first step: `java Main.java` compiles in memory and runs right away. The playgrounds in this course do the same for you on a real Java 25 JDK.

## Write once, run anywhere

Because bytecode is not tied to a processor or operating system, the same `.class` files run on Windows, macOS and Linux – wherever a JVM is installed. This portability is one of the main reasons Java became so popular in enterprise software.

## JDK, JRE and JVM

| Term | What it is |
|---|---|
| **JVM** | The virtual machine that runs bytecode |
| **JRE** | JVM plus the standard library – enough to *run* programs |
| **JDK** | JRE plus compiler and tools (`javac`, `jshell`, `jar`, …) – needed to *develop* |

Today you simply install a JDK, for example Eclipse Temurin from [Adoptium](https://adoptium.net/).

## Java versions

A new Java version appears every six months. Every two years, one of them is a **long-term support (LTS)** release that receives updates for many years – companies mostly use these. The current LTS release is **Java 25** (September 2025). The next lesson shows which versions and distributions there are and how to install one.
