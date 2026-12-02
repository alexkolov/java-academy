---
title: Alternatives to Spring
minutes: 7
summary: |-
  - **Jakarta EE** (formerly Java EE): the official enterprise standard – specifications implemented by application servers (WildFly/JBoss, WebSphere/Liberty, Payara). Common in older insurance and banking systems.
  - **Quarkus** (Red Hat) and **Micronaut**: modern, cloud-native frameworks with very fast startup and GraalVM native images; Quarkus uses Jakarta EE APIs.
  - **Helidon** (Oracle), **Javalin**, plain JDK: lightweight options for small services.
  - Outside Java: .NET, Node.js, Go, Python compete for new backends; COBOL on the mainframe still runs core banking and insurance systems.
  - Spring Boot dominates new Java projects; the concepts (dependency injection, layers, JPA, transactions) are the same in all of them.
quiz:
  - question: Which statement about Jakarta EE is correct?
    options: [It is a single framework from one company, 'It is a set of specifications, implemented by several application servers and frameworks', It is a part of Spring Boot, It can only be used with Gradle]
    answer: 1
  - question: Why are Quarkus and Micronaut popular for cloud and serverless deployments?
    options: [They don't need any Java code, Very fast startup and low memory use – also as native images, They are the only frameworks that support REST, They replace the JVM with Node.js]
    answer: 1
  - question: You join a project at an insurer that runs on WildFly with `jakarta.ejb` and `jakarta.persistence`. What is it built on?
    options: [Spring Boot, Jakarta EE, Quarkus, Node.js]
    answer: 1
---

# Alternatives to Spring

Spring is the market leader, but not the only option. As a consultant you will see the alternatives in projects – and you should be able to explain why a customer chose one or the other.

## Jakarta EE – the standard

**Jakarta EE** (until 2018 *Java EE*, before that *J2EE*) is the official specification for enterprise Java, managed by the Eclipse Foundation. It defines APIs, and several vendors implement them:

- **Application servers**: WildFly / Red Hat JBoss EAP, IBM WebSphere and Open Liberty, Payara, Oracle WebLogic (see the Intermediate chapter on deployment).
- **APIs** you'll recognize later: CDI (dependency injection), Jakarta REST, **Jakarta Persistence (JPA)**, Jakarta Transactions, Jakarta Messaging.

Spring and Jakarta EE are not complete opposites: Spring *uses* several Jakarta APIs, above all JPA for persistence and the Servlet API under Spring MVC. Many core systems at German insurers and banks were built on Java EE in the 2000s and 2010s and still run on JBoss or WebSphere today – migrating them to newer versions or to Spring Boot is a common consulting job.

## The cloud-native frameworks

Around 2018 a new generation appeared, designed for containers and the cloud:

| Framework | From | Characteristics |
|---|---|---|
| **Quarkus** | Red Hat / IBM | Jakarta EE and MicroProfile APIs, extremely fast startup, native images, great developer mode |
| **Micronaut** | Object Computing | Dependency injection at compile time instead of at runtime, low memory use |
| **Helidon** | Oracle | Lightweight, MicroProfile, built for virtual threads |

They do much of their work *at build time* instead of at startup, which makes them start in milliseconds – attractive for serverless functions and for running many small services. Spring has caught up in part with AOT compilation and native-image support.

## Lightweight and "no framework"

For small services or tools, a full framework can be too much:

- **Javalin**, **Spark** (Java), **Vert.x**: small web libraries – you keep control, the library handles HTTP.
- **Plain JDK**: `com.sun.net.httpserver`, `java.net.http.HttpClient`, JDBC. Fine for tools; for a large business application you'd end up rebuilding a framework.

## Outside the Java world

Java competes with other platforms for new backends: **.NET (C#)** is strong in some insurers, **Node.js/TypeScript**, **Go** and **Python** in newer and data-heavy areas. And at many banks and insurers the core systems – contracts, accounts, bookings – still run in **COBOL on IBM mainframes**. Java services often sit next to them and talk to them via MQ, files or APIs.

## Why Spring dominates

| Reason | Explanation |
|---|---|
| **Ecosystem** | A mature project for almost every task – web, data, security, batch, messaging |
| **Market** | The most-used Java framework; easy to find developers and consultants |
| **Long support** | Predictable releases and commercial support – important for regulated companies |
| **Documentation and community** | Excellent docs, countless answers and tutorials |

> [!TIP]
> Don't learn frameworks as recipes. Dependency injection, layered architecture, persistence with JPA and declarative transactions work the same way in Spring, Jakarta EE and Quarkus – once you understand the concepts, switching is mostly new annotations.
