---
title: Externalised Configuration
minutes: 9
summary: |-
  - Spring Boot merges many **property sources** into one `Environment`. Higher sources override lower ones.
  - Simplified order, highest first: **command-line arguments** → **Java system properties** → **environment variables** → profile files → `application.yaml` (files *outside* the JAR beat files inside).
  - **Relaxed binding** maps names: `spring.datasource.url` ↔ `SPRING_DATASOURCE_URL`, `feature.instant-payout` ↔ `FEATURE_INSTANTPAYOUT`.
  - `spring.config.import` loads extra sources: files, `configtree:` (Kubernetes Secrets mounted as files), Vault, cloud config servers.
  - Bind related settings to a validated `@ConfigurationProperties` **record** and fail fast at startup.

  ```bash
  SERVER_PORT=9090 java -jar app.jar --logging.level.root=DEBUG
  ```
quiz:
  - question: '`application.yaml` sets `server.port: 8080`, the environment has `SERVER_PORT=9090`, and the app is started with `--server.port=7070`. Which port is used?'
    options: ['8080', '9090', '7070', 'Spring Boot refuses to start']
    answer: 2
    explanation: Command-line arguments have the highest precedence of these sources, then environment variables, then the files.
  - question: Which environment variable sets `spring.datasource.password`?
    options: ['`spring.datasource.password`', '`SPRING_DATASOURCE_PASSWORD`', '`SpringDatasourcePassword`', '`DATASOURCE-PASSWORD`']
    answer: 1
  - question: Why bind configuration to a validated `@ConfigurationProperties` record?
    options: [It is required for YAML files, 'A missing or invalid value stops the app at startup with a clear message instead of failing later', It encrypts the values, It makes properties work without Spring]
    answer: 1
exercise:
  example: ex-config-precedence
  title: Resolve a property like Spring Boot
  task: |
    Complete `ConfigResolver.java`. It gets four sources: the application file, the profile files, the environment and the command line.

    1. `envName(key)` turns a property key into its environment variable name: `.` → `_`, remove `-`, upper case.
    2. `activeProfiles()` reads `spring.profiles.active` from the command line, else `SPRING_PROFILES_ACTIVE` from the environment, else from the application file. Split at commas, trim, drop empty entries.
    3. `get(key)` returns the first value found in: command line → environment → profile files (the **last** active profile first) → application file. Return `Optional.empty()` if no source has the key.
  checks:
    env-name: '`envName` maps property keys to environment variable names'
    active-profiles: '`activeProfiles` reads and splits the active profiles'
    precedence: Command line beats environment beats files
    profile-order: A later profile overrides an earlier one
---

# Externalised Configuration

Profiles choose *which* files are loaded. But in containers you rarely edit files – you set environment variables, mount secrets and pass arguments. Spring Boot combines all of these into one view, the `Environment`, and you need to know who wins when two sources disagree.

## Property sources and their order

Spring Boot reads many **property sources**. When the same key appears in several of them, the source with the higher precedence wins. The ones you'll use, from highest to lowest:

| Precedence | Source | Example |
|---|---|---|
| 1 (highest) | Command-line arguments | `java -jar app.jar --server.port=7070` |
| 2 | Java system properties | `java -Dserver.port=7070 -jar app.jar` |
| 3 | Environment variables | `SERVER_PORT=9090` |
| 4 | Profile files outside the JAR | `./config/application-prod.yaml` |
| 5 | `application.yaml` outside the JAR | `./config/application.yaml` |
| 6 | Profile files inside the JAR | `application-prod.yaml` in `src/main/resources` |
| 7 (lowest) | `application.yaml` inside the JAR | the defaults you ship |

(The full list in the Spring Boot reference has a few more entries, for example test properties and `SPRING_APPLICATION_JSON`.)

The idea behind the order: the JAR brings sensible **defaults**, the environment adds **what's specific** to it, and an operator can **override** anything for a single start.

## Relaxed binding

Environment variables can't contain dots or dashes on every platform, so Spring Boot maps names: replace `.` with `_`, drop `-`, write it in upper case.

| Property | Environment variable |
|---|---|
| `server.port` | `SERVER_PORT` |
| `spring.datasource.url` | `SPRING_DATASOURCE_URL` |
| `feature.instant-payout` | `FEATURE_INSTANTPAYOUT` |
| `spring.profiles.active` | `SPRING_PROFILES_ACTIVE` |

That's why a Kubernetes manifest can configure a Spring Boot app without any files:

```yaml
env:
  - name: SPRING_PROFILES_ACTIVE
    value: prod
  - name: SPRING_DATASOURCE_URL
    valueFrom:
      configMapKeyRef: { name: claims-config, key: database-url }
  - name: SPRING_DATASOURCE_PASSWORD
    valueFrom:
      secretKeyRef: { name: claims-db, key: password }
```

A **ConfigMap** holds normal settings, a **Secret** holds credentials – both are maintained per environment, outside the image.

## Importing more sources

With `spring.config.import` you can pull in additional sources:

```yaml
spring:
  config:
    import:
      - optional:file:./config/extra.yaml       # a file next to the app, if present
      - optional:configtree:/etc/secrets/        # one file per key – Kubernetes Secrets mounted as a volume
```

With the matching Spring Cloud libraries, the same mechanism loads from HashiCorp Vault (`vault://`), a Spring Cloud Config Server or cloud services such as AWS Parameter Store and Azure Key Vault.

## Typed and validated: `@ConfigurationProperties`

Reading single values with `@Value("${payout.instant-limit}")` works, but scatters configuration across the code. Bind related settings to one record instead and let Bean Validation check it at startup:

```java
@ConfigurationProperties("payment.provider")
@Validated
record PaymentProviderProperties(
        @NotNull URI baseUrl,
        @NotBlank String clientId,
        @NotNull Duration timeout) {}
```

```java
@SpringBootApplication
@ConfigurationPropertiesScan          // registers all @ConfigurationProperties records
class ClaimsApplication { … }
```

If `PAYMENT_PROVIDER_BASEURL` is missing in staging, the application refuses to start with a message naming the property – much better than a `NullPointerException` at the first payment. That's the "fail fast" rule from the cloud lesson, with Spring doing the work.

> [!TIP]
> Spring Boot Actuator's `/actuator/env` and `/actuator/configprops` endpoints show which source each value came from – very handy when debugging "works in test, not in staging". Don't expose them publicly; they reveal configuration.

## Practice: build the resolver yourself

In the exercise you implement a small version of this mechanism: relaxed names for environment variables, active profiles from several sources and the precedence rules. Once you've built it, Spring Boot's behaviour is no longer magic.
