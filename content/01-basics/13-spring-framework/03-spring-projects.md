---
title: The Spring Projects
minutes: 8
summary: |-
  - Around the Spring Framework there is a family of **Spring projects**, each with its own releases – all built on the same container.
  - **Spring Boot** is the most important one. It doesn't replace Spring; it is an *opinionated* layer on top: **starters**, **auto-configuration**, an **embedded server**, external configuration, **Actuator** and dependency management – *convention over configuration*.
  - Versions: Boot 1.0 (2014), 2.0 (2018), 3.0 (2022), **4.0 (November 2025, on Spring Framework 7)**.
  - Key projects for banks and insurers: **Spring Data**, **Spring Security**, **Spring Batch**, Spring Integration, Spring AMQP, Spring for Apache Kafka, Spring Web Services (SOAP), Spring LDAP, Spring Session, Spring Cloud, Spring Modulith.
  - Discontinued projects you may still find in old code: Spring Roo, Spring Social, Spring for Android, Spring Dynamic Modules, Spring.NET, Spring BlazeDS Integration.
quiz:
  - question: Which statement about Spring Boot is correct?
    options: [It is an alternative to the Spring Framework, It is a layer on top of the Spring Framework that configures it with sensible defaults, It is a build tool like Maven, It is the reactive web stack of Spring]
    answer: 1
    explanation: Every Spring Boot application is a Spring Framework application. Boot adds starters, auto-configuration and an embedded server, so you configure much less yourself.
  - question: What does a Spring Boot starter such as `spring-boot-starter-data-jpa` give you?
    options: [A project template you have to copy by hand, A set of matching dependencies plus auto-configuration for that technology, A running database server, A license for Spring]
    answer: 1
  - question: Your insurer runs a nightly job that recalculates millions of contracts. Which Spring project is made for that?
    options: [Spring Security, Spring Batch, Spring Web Services, Spring Boot Actuator]
    answer: 1
  - question: A bank's partner system offers a SOAP interface described by a WSDL. Which Spring project fits?
    options: [Spring Web Services, Spring Data, Spring Modulith, Spring AI]
    answer: 0
---

# The Spring Projects

The Spring Framework is only the foundation. Around it, the Spring team maintains a family of **projects** – each solving one kind of problem, each with its own version number, all built on the same container. The most important of them is **Spring Boot**.

## Spring Boot: Spring, configured for you

Plain Spring used to need a lot of configuration: XML files, later Java classes that set up a data source, a transaction manager, a web server, JSON conversion … In every project, again. **Spring Boot** removes most of that work.

Be precise about what Boot is: it is **not** a replacement for the Spring Framework and not an alternative to it. Every Spring Boot application *is* a Spring Framework application – same container, same beans, same `@Transactional`. Boot is an *opinionated* layer on top: it has opinions about sensible defaults and applies them unless you say otherwise.

| Feature | What it does |
|---|---|
| **Starters** | One dependency per topic, e.g. `spring-boot-starter-webmvc`, brings all needed libraries in versions that work together |
| **Auto-configuration** | Sees a library on the classpath and configures it: PostgreSQL driver found → a connection pool is set up |
| **Embedded server** | Tomcat is inside the JAR – `java -jar app.jar` starts the whole service, no application server needed |
| **External configuration** | `application.yaml`, environment variables and profiles (`dev`, `prod`) – same JAR, different settings |
| **Actuator** | Health checks, metrics and info endpoints for operations and Kubernetes |
| **Dependency management** | The Boot parent POM fixes versions of hundreds of libraries, so you rarely write a `<version>` |

Boot follows the same idea as Maven: **convention over configuration**. You only configure what differs from the defaults.

## Spring Framework vs Spring Boot

| Question | Spring Framework | Spring Boot |
|---|---|---|
| What is it? | The foundation: container, DI, AOP, transactions, web, data access | A layer on top that configures the framework for you |
| Who configures the infrastructure? | You – data source, transaction manager, web server, JSON | Boot, through auto-configuration; you override only what you need |
| How does it run? | Usually as a WAR in an application server (Tomcat, WebSphere, JBoss) | Usually as an executable JAR with an embedded server |
| Library versions | You pick and align them yourself | Fixed by Boot's dependency management |
| Can you use it alone? | Yes – many older systems do | No – Boot always runs Spring underneath |

In short: Spring gives you the building blocks, Boot assembles them into a working default.

## Spring Boot versions

| Version | Released | Notes |
|---|---|---|
| 1.0 | April 2014 | First release |
| 2.0 | 2018 | Spring Framework 5, Java 8 minimum |
| 3.0 | November 2022 | Spring Framework 6, `jakarta.*` namespace, Java 17 minimum |
| **4.0** | **November 2025** | **Spring Framework 7**, Java 17 minimum, full Java 25 support |

Many existing projects still run Spring Boot 3; older systems sometimes even Boot 2 with Java 8 or 11 – updating them is a typical consulting task.

## The most important projects

| Project | What it does | Why it matters in banking and insurance |
|---|---|---|
| **Spring Data** | Repositories for databases: JPA, JDBC, MongoDB, Redis, … | Almost every service reads and writes contracts, accounts or bookings |
| **Spring Security** | Login, roles, OAuth2 / OpenID Connect, method security | Regulators expect strict access control and audit trails |
| **Spring Batch** | Robust, restartable processing of large data volumes | Nightly runs: premium adjustments, interest calculation, payment files |
| **Spring Integration** | Enterprise integration patterns: files, FTP, queues, routing | Exchange with host (mainframe) systems and partners |
| **Spring AMQP** | Messaging with RabbitMQ | Asynchronous processing between services |
| **Spring for Apache Kafka** | Producing and consuming Kafka events | Event streaming, e.g. "claim reported", "payment booked" |
| **Spring Web Services** | Contract-first SOAP services from XML schemas and WSDL | SOAP is still common between banks, insurers and their partners |
| **Spring LDAP** | Access to LDAP directories | Users and groups from the company's Active Directory |
| **Spring Session** | HTTP sessions stored in Redis or a database | Several instances of a web app share one login session |
| **Spring Cloud** | Config server, gateway, service discovery, resilience | Infrastructure for microservice landscapes |
| **Spring Modulith** | Structuring one application into well-separated modules | Keeps large core applications maintainable without splitting them up |
| **Spring Web Flow** | Multi-step flows in classic web apps | Found in older application forms and wizards |
| **Spring AI** | Integration of large language models and vector stores | New assistant and document-processing use cases |
| **Spring Tools** | IDE support for Eclipse, VS Code and others | Navigation, validation and live information for Spring apps |

You don't need to know them all now. Spring Data and Spring Security come up in the Intermediate level; Batch and messaging matter in many bank and insurance projects, because much of the work there is processing large volumes of contracts, bookings and payments – often at night and in exchange with mainframe systems.

## Projects you may find in legacy code

Some Spring projects have been **discontinued**: Spring Roo, Spring Social, Spring for Android, Spring Dynamic Modules, Spring.NET and Spring BlazeDS Integration. You won't start anything new with them, but you may meet them in old systems – and migrating away from them is often part of the job.

> [!TIP]
> When you join a project, look at the POM: the `spring-boot-starter-parent` version tells you the Boot and framework generation, and the `spring-boot-starter-*` and other `spring-*` dependencies tell you which projects are in use.
