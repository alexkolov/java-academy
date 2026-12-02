---
title: Why Spring?
minutes: 8
summary: |-
  - Business software – a policy system at an insurer, a payment service at a bank – needs far more than business logic: HTTP, databases, transactions, security, configuration, logging, tests.
  - Writing this "plumbing" yourself in every project is slow, risky and different in every team.
  - A **framework** provides it. Unlike a library, a framework calls *your* code: **inversion of control** ("don't call us, we'll call you").
  - **Spring** creates and connects your objects (**dependency injection**) and integrates databases, web, security and messaging.
  - **Spring Boot** is not a separate framework but a layer on top of Spring: sensible defaults, starter dependencies, an embedded web server.
  - Spring Boot is the most widely used Java framework, especially in German banks and insurers – which is why this course focuses on it.
quiz:
  - question: What is the main difference between a library and a framework?
    options: [A framework is always bigger, 'You call a library; a framework calls your code', Libraries are free and frameworks are commercial, A framework can only be used with Maven]
    answer: 1
    explanation: With a library you stay in control and call its methods. A framework owns the flow of the program and calls your code at the right moments – inversion of control.
  - question: What does dependency injection mean?
    options: [A class creates all objects it needs with `new`, An object gets the objects it depends on from outside – e.g. through its constructor, Maven downloads a dependency, A hacker injects code into the application]
    answer: 1
  - question: Which of these does Spring NOT take off your hands?
    options: [Creating and wiring objects, Opening database transactions, Mapping HTTP requests to methods, Deciding how insurance premiums are calculated]
    answer: 3
    explanation: The business rules are your job – that's exactly what the framework wants to give you time for.
---

# Why Spring?

Up to now, your programs were small: one file, a few classes, input from the keyboard, output to the console. Software at a bank or an insurance company looks very different. Before we dive into Spring, let's see *what problem it solves*.

## What business software needs

Think of a contract system at a car insurer. The actual business logic – calculating a premium, checking a claim – is maybe a third of the code. Everything else is technical infrastructure:

| Need | Example |
|---|---|
| **HTTP / REST** | The broker portal and the mobile app call the backend over HTTP and exchange JSON |
| **Database access** | Contracts, customers and claims live in Oracle, DB2 or PostgreSQL |
| **Transactions** | A claim payment and its booking must both succeed – or both fail |
| **Security** | Login, roles ("only clerks may approve claims"), protection against attacks |
| **Configuration** | Different databases and URLs in test and production |
| **Messaging and batch** | Events via Kafka, nightly runs over millions of contracts |
| **Logging, monitoring, auditing** | Who changed what and when – regulators (BaFin) ask exactly that |
| **Testing** | Thousands of automated tests that run on every change |

You *could* write all of this yourself with the JDK. Teams did that in the early 2000s, and every project ended up with its own home-made, half-documented infrastructure code. That is slow to build, hard to maintain and risky – especially for security.

## Wiring objects by hand

Even before databases and HTTP, there is a simpler problem. Objects need other objects. A `PolicyService` needs a `PremiumCalculator`, a `PolicyRepository` and an `AuditLog`. Someone has to create them in the right order and pass them around:

::tryit{manual-wiring}

Notice the design: `PolicyService` doesn't create its helpers with `new` – it receives them through its constructor. This is called **dependency injection**. It keeps classes loosely coupled and easy to test: in a test you can pass in a fake repository instead of a real database.

But now `main` has to do all the wiring. With four classes that's fine. With 300 classes, several environments and objects that need a database connection or a transaction, the wiring code becomes a project of its own.

## Frameworks: inversion of control

A **framework** takes over exactly this kind of recurring work. The important difference to a library:

- A **library** is called by your code: you decide when to call `Integer.parseInt` or a JSON parser.
- A **framework** calls your code: it starts the application, creates your objects, receives the HTTP request and calls your method at the right moment.

This is **inversion of control** – the Hollywood principle "don't call us, we'll call you". You write the business logic as small classes; the framework puts them together and connects them to the outside world.

## Spring Framework and Spring Boot

Two names come up all the time, so let's keep them apart from the start:

- **The Spring Framework** (since 2003) is the foundation: a container – the *application context* – that creates your objects (*beans*), injects their dependencies and adds infrastructure such as transactions.
- **Spring Boot** (since 2014) is not a different framework but a layer on top of it: it configures Spring for you with sensible defaults, so a runnable service takes a few lines instead of pages of configuration.

The next lesson looks at the Spring Framework itself, the one after that at Spring Boot and the other Spring projects built around it.

> [!NOTE]
> **Why this course focuses on Spring:** in German banks and insurance companies, Spring Boot is the standard for new Java backends, and much of the existing software runs on Spring or Jakarta EE. As an IT consultant you will meet Spring in almost every Java project. The Intermediate level goes through it step by step; this chapter gives you the big picture.
