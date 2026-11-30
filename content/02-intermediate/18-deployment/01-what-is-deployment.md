---
title: From Code to Production
minutes: 7
summary: |-
  - **Deployment** means getting a built version of your application running in an environment where users can reach it.
  - Typical environments: **dev** → **test** → **staging** → **production**; the *same* artifact moves through all of them.
  - The artifact can be a JAR, a WAR for an application server, a container image or a native executable.
  - Code that differs per environment is a smell: put URLs, passwords and ports into **configuration** (environment variables, system properties, config files).
  - A **CI/CD pipeline** builds, tests and deploys every change automatically.

  ```bash
  java -Dapp.port=9090 -jar shop.jar    # system property
  APP_PORT=9090 java -jar shop.jar      # environment variable
  ```
quiz:
  - question: Why should the same artifact be deployed to test and to production?
    options: [It saves disk space, So that what was tested is exactly what runs in production, Production servers can only run JAR files, The JVM requires it]
    answer: 1
    explanation: If you rebuild for production, you ship something nobody tested. Build once, then promote the same artifact and change only the configuration.
  - question: Where should the database password for production come from?
    options: [A constant in the Java code, A comment in the `pom.xml`, The environment or a secrets store at runtime, The Git commit message]
    answer: 2
  - question: What does the CD in CI/CD stand for?
    options: [Code Documentation, Continuous Delivery or Deployment, Compiled Distribution, Container Definition]
    answer: 1
---

# From Code to Production

Your program works on your laptop. Now it has to run somewhere else: on a server, around the clock, for real users. **Deployment** is everything between "the tests pass" and "users can use it".

## Environments

Professional teams don't deploy straight to production. A change moves through several **environments**:

| Environment | Purpose |
|---|---|
| **dev** (local) | Your machine – fast feedback while coding |
| **test / integration** | Shared, automated tests against real databases and other services |
| **staging** | A copy of production for final checks and demos |
| **production** | The real system that users rely on |

The golden rule: **build once, deploy many times**. The exact same artifact – the same JAR or container image – is promoted from one environment to the next. Only the configuration changes. If you rebuilt for production, you would ship something nobody has tested.

## What gets deployed

Java gives you several ways to package an application. You'll meet all of them in this chapter:

| Artifact | Runs on | Typical for |
|---|---|---|
| Executable **JAR** | Any machine with a JVM: `java -jar app.jar` | Spring Boot, Quarkus, Micronaut, CLI tools |
| **WAR** / EAR | An application server (Tomcat, WildFly, …) | Classic enterprise and Jakarta EE applications |
| **Container image** | Docker, Kubernetes, cloud container services | Most new backend services |
| **Native executable** | The target OS directly, no JVM (GraalVM) | Serverless functions, fast startup |

## Configuration belongs outside the code

What differs between environments? The database URL, credentials, ports, feature flags, log levels. If these are written into the code, you need a different build per environment – breaking the golden rule. So they come from outside:

- **Environment variables**: `System.getenv("DATABASE_URL")`. The standard for containers and the cloud.
- **System properties**: `java -Dapp.port=9090 -jar app.jar`, read with `System.getProperty("app.port")`.
- **Config files** next to the app, e.g. `application.properties` – frameworks like Spring Boot combine all three sources.
- **Secrets stores** for passwords and keys: Vault, AWS Secrets Manager, Kubernetes Secrets.

The example looks up a setting as a system property first, then as an environment variable, then falls back to a default – the same order most frameworks use. Change the defaults or the `setProperty` line and run it again.

::tryit{config-from-env}

> [!WARNING]
> Never commit passwords, API keys or tokens to Git – not even in a "temporary" config file. Repositories get copied and shared, and the history keeps everything forever.

## CI/CD: automating the way to production

Doing all of this by hand is slow and error-prone. A **CI/CD pipeline** automates it:

1. **Continuous Integration (CI)**: every push triggers a build server (GitHub Actions, GitLab CI, Jenkins). It runs `mvn clean verify` – compile, test, check.
2. **Package**: the pipeline builds the artifact (a JAR or a container image) and stores it in a repository or registry, tagged with a version.
3. **Continuous Delivery / Deployment (CD)**: the pipeline deploys that artifact to test and staging automatically. *Delivery* stops before production and waits for a button press; *Deployment* goes all the way.

```yaml
# .github/workflows/build.yml – a minimal CI job
name: build
on: [push]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v5
      - uses: actions/setup-java@v5
        with:
          distribution: temurin
          java-version: '25'
          cache: maven
      - run: ./mvnw --batch-mode clean verify
```

The rest of this chapter follows an application along this road: packaging it, running it on an application server, putting it into a container, and running it in the cloud.
