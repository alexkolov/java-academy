---
title: The Spring Framework at a Glance
minutes: 8
summary: |-
  - The **IoC container** (application context) creates *beans*, injects their dependencies (**dependency injection**) and manages their lifecycle.
  - **AOP** (aspect-oriented programming) adds cross-cutting concerns – transactions, security, caching – around your methods through **proxies**, e.g. with `@Transactional`.
  - **Templates** and clients such as `JdbcClient`, `RestClient`, `JmsTemplate` and `KafkaTemplate` hide boilerplate: resource cleanup and uniform error handling.
  - **POJO programming model**: your classes are plain Java objects with a few annotations – no framework base classes, easy to unit-test.
  - Modules: core container, AOP, data access and transactions, Web MVC and WebFlux, messaging, test.
  - History: Rod Johnson's 2002 book → 1.0 (2004) → annotations (2.5) → Java config (3.0) → WebFlux (5.0) → Jakarta EE + Java 17 (6.0) → **7.0 (November 2025)**. Apache 2.0 license, today owned by Broadcom.
quiz:
  - question: What is a bean in Spring?
    options: [A Java coffee break, An object that the Spring container creates and manages, Any class with a `main` method, A JAR file in Maven Central]
    answer: 1
  - question: How does Spring make a method annotated with `@Transactional` run in a database transaction?
    options: [It rewrites your source code, It wraps the bean in a proxy that starts and ends the transaction around the call, The database detects the annotation, The compiler adds the transaction code]
    answer: 1
    explanation: Transactions are a cross-cutting concern. Spring's AOP support puts a proxy in front of your bean; the proxy opens the transaction, calls your method and commits or rolls back.
  - question: What do Spring templates such as `JdbcTemplate` mainly do for you?
    options: [They generate HTML pages, 'They handle opening and closing resources and translate errors into uniform exceptions', They replace the database, They create Maven projects]
    answer: 1
  - question: Which change came with Spring Framework 6.0 (2022)?
    options: [The first release of Spring, 'The switch from `javax.*` to the `jakarta.*` namespace and Java 17 as minimum', XML configuration was introduced, Spring became a commercial product]
    answer: 1
---

# The Spring Framework at a Glance

"Spring" is used for two things: the **Spring Framework**, the foundation, and a whole family of **Spring projects** built on it. This lesson is about the foundation – the ideas every Spring application rests on. The next lesson covers the projects, above all Spring Boot.

## The IoC container and dependency injection

At the center of the Spring Framework is the **IoC container**, also called the **application context**. At startup it:

1. **scans** your packages for classes with annotations such as `@Component`, `@Service`, `@Repository` or `@RestController`,
2. **creates** one object of each – these managed objects are called **beans**,
3. **injects** each bean's dependencies through its constructor,
4. **manages** their lifecycle – from creation to clean shutdown.

The wiring from the previous lesson then looks like this – nobody calls `new` any more:

```java
@Service
public class PolicyService {
    private final PremiumCalculator calculator;
    private final PolicyRepository repository;

    // Spring sees the constructor and passes in the matching beans.
    public PolicyService(PremiumCalculator calculator, PolicyRepository repository) {
        this.calculator = calculator;
        this.repository = repository;
    }
}
```

> [!TIP]
> In older code you will also find *field injection* (`@Autowired private PolicyRepository repository;`). Prefer **constructor injection** as shown above: the dependencies are visible, fields can be `final`, and you can create the class in a unit test without Spring.

## AOP: cross-cutting concerns

Some requirements cut across *every* service: each method that changes money needs a transaction, each sensitive method a permission check, some slow lookups a cache. Copying that code into every method would bury the business logic.

**Aspect-oriented programming (AOP)** solves this. You declare *what* should happen with an annotation, and Spring puts a **proxy** – a generated stand-in object – in front of your bean. Callers talk to the proxy, which does the extra work and then calls your real method:

```java
@Service
public class ClaimService {

    @Transactional                        // proxy: begin transaction … commit or rollback
    @PreAuthorize("hasRole('CLERK')")     // proxy: only clerks may call this (Spring Security)
    public void approve(long claimId) { … }

    @Cacheable("tariffs")                 // proxy: return the cached result if there is one
    public Tariff tariff(String code) { … }
}
```

```text
caller ──► proxy ──► [security check] ──► [begin transaction] ──► ClaimService.approve()
                                          [commit / rollback] ◄──
```

Your class stays plain business code. That's why a single `@Transactional` is enough to make a transfer all-or-nothing.

## Templates: less boilerplate

Plain JDK APIs such as JDBC make you open connections, close them in `finally` blocks and decode vendor-specific error codes. Spring wraps such APIs in **templates** and clients that do the repetitive part for you: they acquire and release resources and translate low-level errors into one consistent exception hierarchy (e.g. `DataAccessException`, whatever the database).

| Spring API | Simplifies |
|---|---|
| `JdbcTemplate`, `JdbcClient` | SQL with JDBC – no manual connection handling |
| `RestClient` (older: `RestTemplate`) | Calling other HTTP services |
| `JmsTemplate` | Sending messages via JMS, e.g. to IBM MQ |
| `KafkaTemplate` | Publishing events to Apache Kafka (Spring for Apache Kafka) |

```java
BigDecimal premium = jdbcClient.sql("SELECT premium FROM policy WHERE number = ?")
        .param("KFZ-1001")
        .query(BigDecimal.class)
        .single();
```

## The POJO programming model

Before Spring, enterprise Java (J2EE) made your classes extend framework base classes and implement special interfaces; they could only run inside an application server. Spring's answer was the **POJO** – *plain old Java object*. Your services are ordinary classes with a few annotations. You can create them with `new` in a unit test, pass in fakes and run the test in milliseconds. The framework adds its features from outside, through the container and proxies.

## The modules of the framework

The Spring Framework itself is split into modules (separate JARs), so you only use what you need:

| Module group | What it contains |
|---|---|
| **Core container** | Beans, application context, dependency injection, configuration, events, the expression language (SpEL) |
| **AOP** | Proxies and aspects for cross-cutting concerns |
| **Data access and transactions** | JDBC support (`JdbcClient`), transaction management (`@Transactional`), ORM integration (JPA/Hibernate) |
| **Web** | **Spring Web MVC** (classic, servlet-based) and **Spring WebFlux** (reactive), HTTP clients |
| **Messaging** | JMS support, messaging abstractions, WebSocket |
| **Test** | Test context, mock web requests (`MockMvc`), transactional tests |

Everything beyond that – Boot, Data, Security, Batch – is a separate *project* with its own releases. That's the next lesson.

## A short history

| Year | Milestone |
|---|---|
| 2002 | Rod Johnson's book *Expert One-on-One J2EE Design and Development* shows a lighter alternative to J2EE – its code becomes the starting point |
| 2003 | Spring becomes an open-source project |
| 2004 | **Spring 1.0** (March) |
| 2007 | **2.5**: configuration with annotations (`@Component`, `@Autowired`) instead of only XML |
| 2009 | **3.0** (December): Java-based configuration (`@Configuration`), REST support |
| 2017 | **5.0**: reactive web stack **WebFlux** |
| 2022 | **6.0** (November): `jakarta.*` instead of `javax.*` namespace, Java 17 as minimum |
| 2025 | **7.0** (November): the current generation, basis of Spring Boot 4 |

The company behind Spring changed hands several times: **SpringSource** was bought by **VMware** in 2009, Spring moved to **Pivotal** in 2013, back to **VMware** in 2019, and with VMware to **Broadcom** in 2023. The code is open source under the **Apache 2.0 license** – free to use in commercial software; companies can buy commercial long-term support.

> [!NOTE]
> The `javax` → `jakarta` switch in Spring 6 is why upgrading old applications is real work: every `import javax.persistence.…` becomes `import jakarta.persistence.…`. Upgrades like this are a typical consulting task at banks and insurers.
