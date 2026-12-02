---
title: Spring Profiles
minutes: 9
summary: |-
  - A **profile** is a named set of configuration, e.g. `local`, `test`, `prod`. Spring Boot loads `application.yaml` and then `application-<profile>.yaml` for every active profile.
  - Profile values **override** the base file; with several profiles, the **last** one wins.
  - Activate profiles from outside: `SPRING_PROFILES_ACTIVE=prod` (environment), `--spring.profiles.active=prod` (command line) or `-Dspring.profiles.active=prod`.
  - **Profile groups** bundle profiles: `prod` can activate `prod-db` and `audit` at once.
  - `@Profile("local")` creates a bean only in that profile – useful for stubs, but keep business logic out of it.

  ```bash
  SPRING_PROFILES_ACTIVE=prod java -jar claims-service.jar
  ```
quiz:
  - question: 'The active profiles are `prod,audit`. `application-prod.yaml` sets `logging.level.root: WARN`, `application-audit.yaml` sets it to `INFO`. Which value applies?'
    options: ['`WARN`', '`INFO`', 'The value from `application.yaml`', Spring Boot fails to start]
    answer: 1
    explanation: Profile-specific files override the base file, and among active profiles the one listed last wins.
  - question: How does the same container image start with the `prod` profile in Kubernetes?
    options: [Rebuild the image with `-Pprod`, 'Set the environment variable `SPRING_PROFILES_ACTIVE=prod`', Rename `application-prod.yaml` to `application.yaml`, Add `@Profile("prod")` to the main class]
    answer: 1
  - question: What does `@Profile("local")` on a `@Bean` method do?
    options: [Logs the bean only locally, Creates the bean only when the profile `local` is active, Makes the bean faster locally, Nothing – it's documentation]
    answer: 1
---

# Spring Profiles

You know *what* differs between environments. Spring Boot's answer to *how* you switch is the **profile**: a named set of configuration that you activate from outside when the application starts.

## Profile-specific files

Next to `application.yaml` you put one file per profile:

```text
src/main/resources/
  application.yaml          ← always loaded: defaults for all environments
  application-local.yaml    ← only with profile "local"
  application-test.yaml
  application-prod.yaml
```

```yaml
# application.yaml – shared defaults
server:
  port: 8080
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/claims
logging:
  level:
    root: INFO
feature:
  instant-payout: false
```

```yaml
# application-local.yaml – only what differs locally
logging:
  level:
    root: DEBUG
    com.example.claims: TRACE
feature:
  instant-payout: true
```

Spring Boot first loads `application.yaml`, then the file of every active profile. A profile file only needs the keys that differ – everything else comes from the base file. With several active profiles, they are applied in order, so the **last** profile wins.

::tryit{env-profiles}

> [!TIP]
> You can also put several profiles into one file as separate YAML documents (`---`) with `spring.config.activate.on-profile: prod`. Separate files are easier to review, so most teams prefer them.

## Activating profiles

The active profile is decided **at startup, from outside** – that's what keeps the artifact identical:

```bash
# environment variable – the usual way in containers and Kubernetes
SPRING_PROFILES_ACTIVE=prod java -jar claims-service.jar

# command-line argument
java -jar claims-service.jar --spring.profiles.active=prod

# JVM system property
java -Dspring.profiles.active=prod,audit -jar claims-service.jar
```

In your IDE you set the profile in the run configuration, with Maven `./mvnw spring-boot:run -Dspring-boot.run.profiles=local`. Without any active profile, Spring Boot uses the profile `default` – so a missing variable falls back to the safe base configuration, not to production.

> [!WARNING]
> Don't set `spring.profiles.active` inside the `application.yaml` of the JAR. Then every environment starts with it, and forgetting to override it is a classic way to point a test system at the wrong database.

## Profile groups

Real applications often combine several aspects: the production database, audit logging, the production identity provider. **Profile groups** give the combination one name:

```yaml
spring:
  profiles:
    group:
      prod: [prod-db, audit, oidc]
      local: [local-db, stubs]
```

Starting with `SPRING_PROFILES_ACTIVE=prod` now activates `prod`, `prod-db`, `audit` and `oidc`.

## Beans per profile

Sometimes not just a value but a whole component differs. Locally you don't want to call the real payment provider, so a stub replaces it:

```java
interface PaymentGateway {
    PaymentResult pay(Iban iban, BigDecimal amount);
}

@Component
@Profile("!local")                 // everywhere except local
class SepaPaymentGateway implements PaymentGateway { … }

@Component
@Profile("local")
class FakePaymentGateway implements PaymentGateway {
    public PaymentResult pay(Iban iban, BigDecimal amount) {
        return PaymentResult.accepted("FAKE-" + UUID.randomUUID());
    }
}
```

The rest of the application only depends on the interface. Use `@Profile` for such **infrastructure swaps** – stubs, local mail catchers, test data loaders – and never for business rules. Everything that's "a different number" belongs in properties, as in the previous lesson.

## Good practice

- **Few profiles, named after environments or aspects** – `local`, `test`, `prod`, `audit`. A profile per customer or per developer becomes unmaintainable.
- **Secrets are not in profile files.** `application-prod.yaml` may contain the database *host*, but the password comes from the environment or a vault (lesson 5).
- **Production-like defaults**: let the base file be safe (no debug endpoints, strict security) and relax things in `local`, not the other way round.
