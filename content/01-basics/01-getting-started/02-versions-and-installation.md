---
title: Java Versions and Installation
minutes: 9
summary: |-
  - **Java SE** is the language and standard library; **Jakarta EE** (formerly Java EE) adds enterprise APIs on top; Java ME for small devices is rarely used today.
  - A feature release comes out every 6 months; every 2 years one is **LTS**: 8, 11, 17, 21, **25**. Companies run LTS versions – legacy systems often still Java 8 or 11.
  - **OpenJDK** is the open-source reference implementation. You install a *distribution* of it: Eclipse Temurin, Amazon Corretto, Microsoft, Azul Zulu, Red Hat – or Oracle JDK (check its license).
  - Install a JDK 25 with a package manager (`winget`, `brew`, `apt`, SDKMAN!) and check with `java -version` and `javac -version`.
  - `java Main.java` runs a source file directly, `jshell` lets you try single lines, an IDE (IntelliJ IDEA, Eclipse, VS Code) is what you use for real projects.

  ```bash
  java -version        # openjdk version "25.0.1" …
  java Main.java       # compile in memory and run
  ```
quiz:
  - question: Which Java versions are long-term support (LTS) releases?
    options: ['8, 11, 17, 21, 25', 'Every version', '24, 25, 26', 'Only Java 25']
    answer: 0
    explanation: Since Java 17, every second September release is LTS. Companies plan their upgrades around these versions.
  - question: What is OpenJDK?
    options: [A paid version of Java, The open-source reference implementation that most JDK distributions are built from, A Java IDE, A library for web applications]
    answer: 1
    explanation: Temurin, Corretto, Zulu and even Oracle JDK are all builds of the OpenJDK code base. They behave the same; they differ in support, license and update policy.
  - question: Which command shows the installed Java version?
    options: ['`java -version`', '`javac Main`', '`jshell --install`', '`java --update`']
    answer: 0
  - question: What does `java Main.java` do?
    options: [It only checks the syntax, It compiles the file in memory and runs it, It creates `Main.class` and stops, It installs Java]
    answer: 1
    explanation: The *source launcher* is handy for single-file programs. Larger projects are built with a build tool such as Maven.
---

# Java Versions and Installation

In this course the playgrounds run your code on a real JDK in the cloud, so you can start right away. For your own projects – and on every client project – you need Java on your machine. This lesson explains which "Java" there is to choose from and how to install it.

## Java SE, Jakarta EE and Java ME

"Java" covers several platforms:

| Platform | What it is | Where you meet it |
|---|---|---|
| **Java SE** (Standard Edition) | The language, the JVM and the standard library | Everywhere – this is what you install |
| **Jakarta EE** (formerly Java EE) | Specifications for enterprise applications: servlets, REST, persistence, transactions | Application servers, many bank and insurance systems |
| **Java ME** (Micro Edition) | A reduced platform for small devices | Rarely used today |

Spring Boot, the framework focus of this course, runs on plain Java SE and uses several Jakarta EE APIs (for example Jakarta Persistence) as libraries.

## The release cycle

Since 2017 a new Java version appears every six months, in March and September. Most of them are supported only until the next one arrives. Every two years, the September release is a **long-term support (LTS)** version that vendors patch for many years:

| LTS version | Released | Typical situation today |
|---|---|---|
| Java 8 | 2014 | Still found in older systems; often written as "1.8" |
| Java 11 | 2018 | Older Spring Boot 2 applications |
| Java 17 | 2021 | Minimum for Spring Boot 3, very common |
| Java 21 | 2023 | Common in current projects (virtual threads) |
| Java 25 | 2025 | The current LTS – used in this course |

Versions in between, such as 26 or 27, are fine to try new features, but companies run LTS versions in production. The next LTS is planned for September 2027 (Java 29).

> [!NOTE]
> At banks and insurers you will often work on applications that still run on Java 8 or 11. Knowing what changed between versions – and how to migrate – is part of the job. Newer features in this course are marked as such, so you know what you can't use on an old version.

## OpenJDK and its distributions

**OpenJDK** is the open-source project where Java is developed. You don't install "OpenJDK" itself but a **distribution** – a tested build of it from a vendor. They all pass the same compatibility tests and behave the same; they differ in support, update policy and license:

| Distribution | Vendor | Notes |
|---|---|---|
| **Eclipse Temurin** | Adoptium (Eclipse Foundation) | Free, vendor-neutral, a good default |
| **Amazon Corretto** | Amazon | Free, common on AWS |
| **Microsoft Build of OpenJDK** | Microsoft | Free, common on Azure |
| **Azul Zulu** | Azul | Free builds, paid support available |
| **Red Hat build of OpenJDK** | Red Hat | Included with RHEL / OpenShift subscriptions |
| **Oracle JDK** | Oracle | License terms differ by version – production use may require a paid subscription |

> [!WARNING]
> Don't install Oracle JDK on a client machine just because it comes first in a search. Many companies prescribe a specific distribution for license reasons – ask which one the project uses.

## Installing a JDK

Pick the way that fits your operating system. A package manager makes later updates easy.

```bash
# Windows (PowerShell)
winget install EclipseAdoptium.Temurin.25.JDK

# macOS (Homebrew)
brew install --cask temurin@25

# Ubuntu / Debian
sudo apt install openjdk-25-jdk
```

Alternatively, download the installer from [adoptium.net](https://adoptium.net/). If you need several versions side by side – for example Java 25 for new code and Java 11 for a legacy project – [SDKMAN!](https://sdkman.io/) (macOS, Linux, WSL) switches between them with one command:

```bash
sdk list java                  # show available versions and their identifiers
sdk install java 25.0.1-tem    # install Temurin 25 (take the exact identifier from the list)
sdk use java 11.0.29-tem       # switch versions in the current shell
```

Then open a **new** terminal and check the installation:

```bash
java -version
javac -version
```

Both should report version 25. If the command is not found or shows an old version, the `PATH` points elsewhere. Many tools (Maven, IDEs) also read the environment variable `JAVA_HOME`, which should point to the JDK folder – most installers can set both for you.

## Running code on your machine

Write the program from the next lesson into a file `Main.java` and run it:

```bash
java Main.java
```

This **source launcher** compiles the file in memory and starts it – ideal for small programs. The classic two-step way with `javac Main.java` and `java Main` still works and is what build tools do behind the scenes.

To try out a single expression, start **JShell**, Java's interactive console:

```text
$ jshell
jshell> 7 * 6
$1 ==> 42
jshell> "Java".length()
$2 ==> 4
jshell> /exit
```

## An IDE for real projects

For anything larger than a file you'll use an **IDE** (integrated development environment). It highlights errors while you type, completes code, refactors and debugs:

- **IntelliJ IDEA** – the most widely used Java IDE; the free version covers everything in this course.
- **Eclipse** – free and still common in large companies, especially in older projects.
- **VS Code** with the *Extension Pack for Java* – lightweight, popular if you also write frontend code.

Most IDEs can download a JDK for you, too. Whichever you choose: point it to your JDK 25. The IDEs chapter right after Getting Started shows you how to work with IntelliJ IDEA and VS Code.
