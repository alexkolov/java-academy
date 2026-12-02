---
title: Spring Boot Architecture
minutes: 7
summary: |-
  - A Spring Boot application has layers: **presentation** (`@RestController`), **business** (`@Service` with `@Transactional` and security checks), **persistence** (Spring Data JPA repositories on Hibernate) and the **database**.
  - A request flows: client → embedded **Tomcat** → **`DispatcherServlet`** → controller → service → repository → database, and the result goes back as JSON.
  - Startup: `SpringApplication.run` → load configuration (`application.yaml`, environment variables, profiles) → create the **application context** → component scan → **auto-configuration** → start the embedded server → run `CommandLineRunner`s → ready.
  - Auto-configuration is conditional: `@ConditionalOnClass` (is the library there?), `@ConditionalOnMissingBean` (Boot **backs off** if you define your own bean).
  - **Actuator** is the operations view: `/actuator/health`, `/actuator/metrics`, `/actuator/info`.
quiz:
  - question: Which component receives every HTTP request first inside the Spring application and passes it on to a controller?
    options: [The repository, The `DispatcherServlet`, The database driver, '`application.yaml`']
    answer: 1
  - question: You define your own `DataSource` bean. What does Spring Boot's data source auto-configuration do?
    options: [It creates a second data source anyway, It backs off because of `@ConditionalOnMissingBean` and uses yours, It stops the application with an error, It deletes your bean]
    answer: 1
    explanation: Auto-configurations only create a bean when none of that type exists yet. Your own definition always wins.
  - question: In which layer do `@Transactional` and permission checks typically sit?
    options: [In the controller, In the service layer, In the repository interface, In the database]
    answer: 1
  - question: What is Spring Boot Actuator for?
    options: [Generating new projects, 'Operations: health checks, metrics and info endpoints', Writing SQL queries, Rendering HTML templates]
    answer: 1
---

# Spring Boot Architecture

You have seen a small Spring Boot service. Now let's step back and look at the whole picture: which parts a Spring Boot application consists of, how a request travels through it, and what Boot does in the few seconds after you start it.

## The layers

```text
 Client (browser, broker portal, other service)
   │  HTTP + JSON
┌──▼───────────────────────────────────────────────┐
│ Embedded server (Tomcat)                         │
│   DispatcherServlet                              │
├──────────────────────────────────────────────────┤
│ Presentation   @RestController / @Controller     │  HTTP ↔ Java, input validation
├──────────────────────────────────────────────────┤
│ Business       @Service                          │  rules, @Transactional,
│                                                  │  security checks
├──────────────────────────────────────────────────┤
│ Persistence    Spring Data JPA repositories      │  load and save entities
│                Hibernate (JPA)                   │  generates SQL
└──▲───────────────────────────────────────────────┘
   │  JDBC
 Database (PostgreSQL, Oracle, Db2)
```

| Layer | Typical classes | Responsibility |
|---|---|---|
| **Presentation** | `@RestController`, DTO records | Translate between HTTP/JSON and Java, validate input |
| **Business** | `@Service`, domain classes | Business rules – premiums, claims, transfers; transactions (`@Transactional`) and permission checks (`@PreAuthorize`) |
| **Persistence** | Spring Data repositories, `@Entity` classes | Read and write the database; Hibernate turns objects into SQL |
| **Database** | Tables, indexes | Store the data durably and consistently |

All of these are beans in one **application context**. Around them, Spring Boot's auto-configuration provides the infrastructure: the server, the connection pool, the transaction manager, JSON conversion, security filters.

## The flow of a request

When the broker portal asks for a policy, the request goes down through the layers and the answer comes back up:

1. The client sends `GET /policies/KFZ-1001`.
2. The **embedded Tomcat** accepts the connection and hands the request to Spring's **`DispatcherServlet`**.
3. The `DispatcherServlet` finds the matching **controller** method and converts the parameters.
4. The controller calls the **service**; the proxy around it checks permissions and opens a transaction.
5. The service asks the **repository**, which lets Hibernate run SQL against the **database**.
6. The result travels back: entity → service → controller, which returns a DTO; Spring writes it as **JSON** into the HTTP response.

This is only the overview. The next chapter, *The MVC Pattern in Spring*, looks at the controller, service and repository layers in detail and follows a request through Spring Web MVC step by step.

## What happens at startup

The single line `SpringApplication.run(PremiumServiceApplication.class, args)` triggers a well-defined sequence:

1. **Load configuration**: `application.yaml`, environment variables, command-line arguments and the active **profiles** (`dev`, `prod`) are combined into one set of properties.
2. **Create the application context** – the container for all beans.
3. **Component scan**: find your `@Service`, `@RestController`, `@Repository` and `@Configuration` classes in the package of the main class and below, and register them as bean definitions.
4. **Auto-configuration**: Boot's auto-configuration classes check their conditions and add the infrastructure beans that are still missing.
5. **Create and wire the beans**, wrap them in proxies where needed (transactions, security).
6. **Start the embedded server** on the configured port.
7. **Run `CommandLineRunner` and `ApplicationRunner` beans** – a place for startup tasks such as warming a cache.
8. **Ready**: the application accepts requests.

If something is wrong – a missing bean, a database that can't be reached, a port already in use – startup fails here, with an error message in the log. That's good: you find out at deployment, not at the first customer request.

## Auto-configuration and its conditions

Auto-configuration is not magic. Each auto-configuration is an ordinary `@Configuration` class with **conditions**. Boot evaluates them and creates the beans only when they match:

| Condition | Meaning |
|---|---|
| `@ConditionalOnClass(...)` | Only if a certain class is on the classpath – e.g. the PostgreSQL driver |
| `@ConditionalOnMissingBean` | Only if you haven't defined a bean of this type yourself |
| `@ConditionalOnProperty(...)` | Only if a property has a certain value in the configuration |

The second condition is the important one: Boot **backs off** as soon as you define your own bean. The defaults are a starting point, never a cage.

Here is a plain-Java simulation of two conditions. The runner has no PostgreSQL driver, so the "Postgres" configuration doesn't match and the in-memory fallback is used. Set `userDefinesStore` to `true` – now your own bean exists and the fallback backs off as well:

::tryit{spring-auto-configuration}

> [!TIP]
> Start a real Spring Boot application with `--debug` (or set `debug: true` in `application.yaml`) and Boot prints a *conditions evaluation report*: which auto-configurations matched, which didn't, and why. It is the first place to look when a bean you expected isn't there.

## Actuator: the operations view

Once the application runs, operations teams want to know whether it is healthy. With the starter `spring-boot-starter-actuator`, Boot adds endpoints for exactly that:

| Endpoint | Shows |
|---|---|
| `/actuator/health` | `UP` or `DOWN`, including the database and other dependencies – used by Kubernetes probes |
| `/actuator/metrics` | Requests, response times, memory, connection pool – exported to Prometheus and similar tools |
| `/actuator/info` | Version, Git commit and build information |

By default only `health` is exposed over HTTP; other endpoints have to be switched on in the configuration – sensibly so, because they can reveal internal details. In a bank or insurer, these endpoints are usually reachable only from the internal network.
