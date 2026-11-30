---
title: A First Look at Spring Boot
minutes: 8
summary: |-
  - Create projects on [start.spring.io](https://start.spring.io) (or in the IDE): choose Maven, Java 25 and starters, download, open.
  - The POM inherits from `spring-boot-starter-parent`, which fixes the versions of all libraries.
  - `@SpringBootApplication` on the main class turns on component scanning and auto-configuration; `SpringApplication.run` starts everything.
  - A typical app has three layers: `@RestController` (HTTP) → `@Service` (business logic) → repository (database).
  - Settings go into `src/main/resources/application.yaml`; start with `./mvnw spring-boot:run`.

  ```java
  @RestController
  class PremiumController {
      @GetMapping("/premium")
      int premium(@RequestParam int age) { return age < 25 ? 450 : 300; }
  }
  ```
quiz:
  - question: Which annotation marks the main class of a Spring Boot application?
    options: ['`@Service`', '`@SpringBootApplication`', '`@RestController`', '`@Main`']
    answer: 1
  - question: In which layer does the premium calculation belong?
    options: [In the `@RestController`, In the `@Service`, In `application.yaml`, In the database driver]
    answer: 1
    explanation: Controllers translate between HTTP and Java, repositories talk to the database – business rules belong in the service layer, where they are easy to test.
  - question: Why do the starters in a Spring Boot POM usually have no `<version>`?
    options: [Versions are not allowed in Spring projects, The `spring-boot-starter-parent` manages matching versions, Maven always picks the newest version, The versions are in `application.yaml`]
    answer: 1
---

# A First Look at Spring Boot

You won't build a Spring application in the browser playground – it needs Maven, a network and a running server. But you should know what one looks like. Here is a complete, small service of an insurer that calculates car insurance premiums.

## Creating the project

The easiest way is the **Spring Initializr** at [start.spring.io](https://start.spring.io) (also built into IntelliJ IDEA and VS Code): choose *Maven*, *Java 25*, a group and artifact, add the starters *Spring Web*, *Spring Data JPA*, *PostgreSQL Driver* and *Validation* – and download a ready Maven project.

The generated `pom.xml` (shortened):

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.0.0</version>
</parent>

<groupId>de.example.insurance</groupId>
<artifactId>premium-service</artifactId>
<version>0.0.1-SNAPSHOT</version>

<properties>
    <java.version>25</java.version>
</properties>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

Everything you learned about Maven applies: coordinates, scopes, the lifecycle. The parent POM manages the versions, so the starters need none.

## The code

The entry point – a classic `main` method plus one annotation:

```java
package de.example.insurance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PremiumServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PremiumServiceApplication.class, args);
    }
}
```

`@SpringBootApplication` switches on component scanning (find your annotated classes in this package and below) and auto-configuration.

The business logic, in a **service**:

```java
@Service
public class PremiumService {
    public int yearlyPremium(int age, int insuredSum) {
        int base = insuredSum / 500;
        return age < 25 ? base * 3 / 2 : base;
    }
}
```

The HTTP endpoint, in a **controller** that gets the service injected:

```java
@RestController
public class PremiumController {
    private final PremiumService premiumService;

    public PremiumController(PremiumService premiumService) {
        this.premiumService = premiumService;
    }

    @GetMapping("/premium")
    public int premium(@RequestParam int age, @RequestParam int insuredSum) {
        return premiumService.yearlyPremium(age, insuredSum);
    }
}
```

And the configuration in `src/main/resources/application.yaml`:

```yaml
server:
  port: 8080
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/insurance
    username: insurance
    password: ${DB_PASSWORD}
```

## Running it

```bash
./mvnw spring-boot:run
curl "http://localhost:8080/premium?age=22&insuredSum=20000"   # → 60
```

Spring Boot starts an embedded Tomcat, scans the package, creates `PremiumService` and `PremiumController`, injects one into the other, connects to the database and maps `GET /premium` to your method. You wrote only business logic and a few annotations.

## The layers

Almost every Spring application is built in the same three layers:

```text
HTTP request
   │
   ▼
@RestController   – translates HTTP/JSON ↔ Java, validates input
   │
   ▼
@Service          – business logic and transactions
   │
   ▼
Repository        – reads and writes the database (Spring Data)
   │
   ▼
Database
```

Each layer only talks to the one below. That keeps the business logic independent of HTTP and the database – and testable on its own. The last lesson of this chapter takes a short look at the lowest layer, persistence.
