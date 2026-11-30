---
title: What Differs Between Environments
minutes: 7
summary: |-
  - Differs per environment: **URLs** of other systems, **databases** and their data, **secrets**, **feature flags**, **log levels**, **sizing and scaling**, sometimes security settings.
  - Must *not* differ: the **code**, the **artifact**, the **database migrations** and the dependency versions.
  - Everything that differs is **configuration** – read at startup, never compiled in.
  - **Feature flags** let you deploy code to production switched off and turn it on per environment or per user later.
  - No `if (env.equals("prod"))` in business code – ask for a concrete setting (`payout.limit`) instead of the environment's name.

  ```yaml
  # what changes is a value, not the code
  payout:
    instant-limit: 1000.00
  ```
quiz:
  - question: Which of these should be identical in test and production?
    options: [The database password, The container image, The URL of the payment provider, The log level]
    answer: 1
    explanation: The image is the tested artifact. Passwords, URLs and log levels are configuration and differ per environment.
  - question: Why is `if ("prod".equals(environment))` in a service a bad idea?
    options: [String comparison is slow, 'The production path is only ever executed in production – nobody has tested it', Java does not allow it, It only works on Linux]
    answer: 1
    explanation: Make the behaviour depend on a named setting (for example `payout.instant-limit`). Then each environment can set it, and tests can try every value.
  - question: What does a feature flag allow?
    options: [Compiling code faster, 'Deploying a feature switched off, then enabling it per environment or user without a new release', Skipping the tests, Encrypting configuration]
    answer: 1
---

# What Differs Between Environments

The artifact is the same everywhere – so what *does* change when the claims service moves from test to production? Making that list explicit is the first step to configuring it cleanly.

## The usual suspects

| Setting | local | test | production |
|---|---|---|---|
| Database | PostgreSQL in Docker, sample data | Shared test database, synthetic data | Clustered PostgreSQL / Oracle, real data, backups |
| Other systems | Stubs or WireMock | Test instances of payments, CRM, host | Real partner systems |
| Secrets | Dummy values | Test credentials | Production credentials from a vault |
| Log level | `DEBUG` | `INFO` | `WARN` / `INFO`, logs shipped to a central platform |
| Feature flags | Everything on | New features on for testers | Off until the business switches them on |
| Sizing | 1 instance, little memory | 1–2 instances | Several instances, autoscaling, more memory |
| Security | Local login, relaxed CORS | Test identity provider | Production identity provider, strict headers, mTLS |

Every row is a **configuration value** – a URL, a number, a flag, a password. None of them requires a different build.

## What must stay the same

- **The code and the artifact** – otherwise you're not shipping what you tested.
- **Database migrations** – the same Flyway scripts run in every environment, in the same order. A "quick fix" in the production schema that is not in a migration will break the next deployment.
- **Dependency and Java versions** – they are part of the artifact anyway, but the database server and other infrastructure versions should match as closely as possible too.

## Ask for settings, not for the environment

A tempting shortcut is to check the environment's name in the code:

```java
// Don't: the production branch is never tested before it runs in production
if ("prod".equals(environment)) {
    limit = new BigDecimal("1000.00");
} else {
    limit = new BigDecimal("50000.00");
}
```

Instead, give the behaviour a name and make the value configurable. Each environment sets the value, and your tests can try any of them:

```yaml
payout:
  instant-limit: 1000.00
```

```java
@ConfigurationProperties("payout")
record PayoutProperties(BigDecimal instantLimit) {}

@Service
class PayoutService {
    private final PayoutProperties properties;

    PayoutService(PayoutProperties properties) {
        this.properties = properties;
    }

    boolean isInstant(BigDecimal amount) {
        return amount.compareTo(properties.instantLimit()) <= 0;
    }
}
```

The service doesn't know which environment it runs in – and doesn't need to.

## Feature flags

A **feature flag** (feature toggle) is a configuration switch for a whole feature. It decouples *deploying* from *releasing*: the new online claims form goes to production with every regular release, but stays switched off until the business department is ready. Then it's switched on – first for employees, then for 10 % of customers, then for everyone.

```yaml
feature:
  online-claims-form: false
```

Simple flags are just properties like the one above. For flags that change at runtime or per user, teams use tools such as Unleash, OpenFeature-compatible services or Togglz. Remove a flag once the feature is fully live – old flags are dead code with extra risk.

> [!TIP]
> Write down the configuration of every environment in one place – a table in the README or, better, the configuration files in Git (without secrets). When production behaves differently than test, the first question is always: "Which setting differs?"
