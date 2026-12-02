---
title: What an IDE Does for You
minutes: 7
summary: |-
  - An **IDE** (integrated development environment) is an editor that *understands* Java: it compiles while you type, shows errors inline and offers fixes.
  - It adds code completion, navigation (go to declaration, find usages), safe **refactoring** (rename, extract method), a **debugger**, a test runner and Git integration.
  - The big three for Java: **IntelliJ IDEA** (most widely used), **Eclipse** (free, common in older enterprise projects, also as *Spring Tools*), **VS Code** with Java extensions (lightweight). NetBeans is rare.
  - In banks and insurers you'll mostly meet IntelliJ IDEA, Eclipse in older projects – and VS Code next to it for frontend and config files.
  - The IDE **imports the Maven or Gradle build**. The build file is the single source of truth – what builds in the IDE must also build with `mvn verify` on the build server.
quiz:
  - question: What does an IDE add compared to a plain text editor?
    options: [Nothing – it only colors the code, 'It understands the code: inline errors, completion, refactoring, debugger', It replaces the JDK, It makes Java code run faster]
    answer: 1
    explanation: The IDE compiles and analyses your code continuously. That's what makes completion, quick fixes and safe renaming possible. It still uses a JDK to compile and run.
  - question: Your project builds in the IDE, but `mvn verify` on the build server fails. Which one is right?
    options: [The IDE – it knows the code better, The build server – the build file is the single source of truth, Both are equally right, Neither – delete the `target` folder]
    answer: 1
    explanation: The IDE imports its settings from `pom.xml`. If you changed settings only in the IDE (a library added by hand, another JDK), the official build doesn't know about them. Fix the build file, then re-import.
  - question: Which IDE is the most widely used for Java?
    options: [Eclipse, NetBeans, IntelliJ IDEA, Notepad++]
    answer: 2
  - question: What is a refactoring?
    options: [Changing the structure of code without changing its behavior, Fixing a bug, Adding a new feature, Formatting the code]
    answer: 0
    explanation: Renaming a method or extracting a block into a new method are refactorings. The IDE updates every usage for you – reliably, because it understands the code.
---

# What an IDE Does for You

So far, the playgrounds in this course have been enough. On a real project you work with dozens of classes, a build file and libraries – and you'll spend your day in an **IDE**, an *integrated development environment*. This chapter shows what it does and how to use the two you'll meet most often.

## Editor vs IDE

A text editor sees characters. An IDE sees **Java**: it knows which classes exist, which methods they have and which types every expression has. It compiles your code continuously in the background. That's the basis for everything else:

| Feature | What it does for you |
|---|---|
| Inline errors | Red underline as you type – long before you run anything |
| Quick fixes | "Add import", "create method", "change type" with one key |
| Code completion | Suggests methods and variables that fit the type at hand |
| Navigation | Jump to a declaration, find all usages, open a class by name |
| Refactoring | Rename, move, extract method – every usage is updated safely |
| Debugger | Stop the program at a line and look at its variables |
| Build tool | Imports Maven or Gradle projects, downloads libraries |
| Tests | Run a single test with one click, see red and green |
| Git | Diff, commit, branch, resolve merge conflicts |

Compare renaming a method by "search and replace" with an IDE rename: search and replace also changes comments, strings and methods with the same name in other classes. The IDE renames exactly the method you meant, and all its calls.

## The Java IDEs

| IDE | License | Where you meet it |
|---|---|---|
| **IntelliJ IDEA** (JetBrains) | Free features, subscription for advanced ones (Spring, databases) | Most Java teams today |
| **Eclipse IDE** | Free, open source | Older enterprise projects; as *Spring Tools* for Spring |
| **VS Code** + Java extensions | Free | Lightweight setups, full-stack developers |
| **Apache NetBeans** | Free, open source | Teaching, some older projects |

In banks and insurance companies, IntelliJ IDEA is the usual choice for new projects. Eclipse is still common where the code base is old – especially where IBM tools built on Eclipse were used. VS Code is often open next to the IDE anyway: for Angular or React frontends, YAML, Dockerfiles and scripts.

> [!TIP]
> Clients often have rules about which tools and plugins are allowed, especially for AI assistants and anything that sends code to a cloud service. Ask before you install – the source code of a bank is confidential.

## The build file stays in charge

An IDE can manage a project on its own: you add libraries by hand, pick a JDK in a dialog, press "Build". Don't do that on a team project. Instead, the IDE **imports** the Maven or Gradle build: it reads `pom.xml`, downloads the dependencies and sets up the JDK and source folders from it.

The rule: **the build file is the single source of truth**. The build server (CI) doesn't know your IDE settings – it runs `mvn verify`. If something only works in your IDE, it doesn't work. You'll learn Maven in the Build Tools chapter; until then, single files are enough.

## AI assistants

Modern IDEs ship with AI assistants that complete whole lines, explain code or write tests. They are useful – and they make mistakes with great confidence. Read every suggestion as if a new colleague wrote it, and follow the client's rules on whether such tools may be used at all.

## Which one should you use?

For this course, either of the two in the next lessons works. If you're unsure: start with **IntelliJ IDEA** – it's what you'll most likely find on a Java project. If you already live in VS Code, the Java extensions make it a perfectly good choice.
