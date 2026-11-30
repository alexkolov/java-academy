---
title: What Spring Does for You
minutes: 8
summary: |-
  - **Spring Framework** core: the **IoC container** (application context) creates *beans*, injects dependencies and manages their lifecycle; proxies add transactions, security and caching around your methods.
  - **Spring Boot**: auto-configuration, **starters** (dependency bundles with matching versions), embedded server, external configuration (`application.yaml`), Actuator for health and metrics.
  - Ecosystem: **Spring Web MVC** (REST), **Spring Data** (databases), **Spring Security**, **Spring Batch**, Spring for Apache Kafka, Spring Cloud, Spring Modulith.
  - You mark your classes with annotations like `@Service`, `@RestController`, `@Repository`; Spring finds and wires them.
  - Current generation: **Spring Boot 4** on **Spring Framework 7** (since November 2025), supporting Java 25.
quiz:
  - question: What is a bean in Spring?
    options: [A Java coffee break, An object that the Spring container creates and manages, Any class with a `main` method, A JAR file in Maven Central]
    answer: 1
  - question: What does a Spring Boot starter such as `spring-boot-starter-data-jpa` give you?
    options: [A project template you have to copy by hand, A set of matching dependencies plus auto-configuration for that technology, A running database server, A licence for Spring]
    answer: 1
  - question: Your insurer runs a nightly job that recalculates millions of contracts. Which Spring project is made for that?
    options: [Spring Security, Spring Batch, Spring Web MVC, Spring Boot Actuator]
    answer: 1
---

# What Spring Does for You

"Spring" is not one library but a family of projects. Let's sort out which part does what.

## The core: the IoC container

At the centre of the Spring Framework is the **IoC container**, also called the **application context**. At startup it:

1. **scans** your packages for classes with annotations such as `@Component`, `@Service`, `@Repository` or `@RestController`,
2. **creates** one object of each – these managed objects are called **beans**,
3. **injects** each bean's dependencies through its constructor,
4. **wraps** beans in *proxies* where needed, so that e.g. a method annotated with `@Transactional` automatically runs in a database transaction.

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

## Spring Boot: convention over configuration

Plain Spring used to need a lot of configuration (XML files, later Java classes). **Spring Boot** removes most of it:

| Feature | What it does |
|---|---|
| **Starters** | One dependency per topic, e.g. `spring-boot-starter-webmvc`, brings all needed libraries in versions that work together |
| **Auto-configuration** | Sees a library on the classpath and configures it: PostgreSQL driver found → a connection pool is set up |
| **Embedded server** | Tomcat is inside the JAR – `java -jar app.jar` starts the whole service |
| **External configuration** | `application.yaml`, environment variables and profiles (`dev`, `prod`) – same JAR, different settings |
| **Actuator** | Health checks, metrics and info endpoints for operations and Kubernetes |
| **Dependency management** | The Boot parent POM fixes versions of hundreds of libraries, so you rarely write a `<version>` |

Boot follows the same idea as Maven: *convention over configuration*. You only configure what differs from the defaults.

## The ecosystem: a project for each task

| Task | Spring project |
|---|---|
| REST APIs and web applications | **Spring Web MVC** (classic, blocking) or Spring WebFlux (reactive) |
| Database access | **Spring Data JPA**, Spring Data JDBC, Spring Data MongoDB, … |
| Login, roles, OAuth2 / OpenID Connect | **Spring Security** |
| Large batch runs (nightly processing, data migration) | **Spring Batch** |
| Messaging | Spring for Apache Kafka, Spring AMQP (RabbitMQ), Spring JMS (IBM MQ) |
| Integration with other systems (files, FTP, queues) | Spring Integration |
| Microservice infrastructure (config server, gateways) | Spring Cloud |
| Structuring a large application into modules | Spring Modulith |
| Testing | Spring Test, Spring Boot Test (`@SpringBootTest`) |

In banking and insurance, **Spring Batch** and **IBM MQ / Kafka** integration are especially common: much of the work there is processing large volumes of contracts, bookings and payments – often at night and in exchange with host (mainframe) systems.

## Versions

Spring moves in generations. **Spring Boot 4** (November 2025) is based on **Spring Framework 7**, requires at least Java 17 and fully supports Java 25. Many existing projects still run Spring Boot 3; older systems sometimes even Boot 2 with Java 8 or 11 – updating them is a typical consulting task.

> [!TIP]
> In older code you will also find *field injection* (`@Autowired private PolicyRepository repository;`). Prefer **constructor injection** as shown above: the dependencies are visible, fields can be `final`, and you can create the class in a unit test without Spring.
