---
title: The Spring Boot CLI
minutes: 6
summary: |-
  - The **Spring Boot CLI** is a command-line tool (`spring`) that creates new projects from the Spring Initializr and offers a few helpers.
  - Install it with SDKMAN (`sdk install springboot`), Homebrew (`brew tap spring-io/tap`, `brew install spring-boot`) or, on Windows, from the zip in the docs or with Scoop.
  - `spring init --dependencies=web,data-jpa --build=maven --java-version=25 premium-service` creates a project; `spring init --list` shows all options.
  - Helpers: `spring encodepassword`, `spring version`, `spring help`. Running Groovy scripts with `spring run` was **removed in Spring Boot 3.0**.
  - Alternatives: start.spring.io (also via `curl`), IDE wizards; run with `./mvnw spring-boot:run` or `java -jar target/app.jar`, build an image with `./mvnw spring-boot:build-image`.
  - **DevTools** restart the app automatically during development – never in production; they switch themselves off for `java -jar`.
quiz:
  - question: What does `spring init --dependencies=web,data-jpa premium-service` do?
    options: [Starts a running server, Creates a new project with these starters via the Spring Initializr, Installs Spring on the computer, Deploys the application to production]
    answer: 1
  - question: An old tutorial tells you to write a Groovy script and start it with `spring run app.groovy`. Why doesn't it work with a current CLI?
    options: [Groovy is no longer a JVM language, Running scripts was removed from the CLI in Spring Boot 3.0, You need Gradle for it, The command is called `spring start`]
    answer: 1
  - question: Why must Spring Boot DevTools never be active in production?
    options: [They are too slow to install, 'They are meant for development – automatic restarts and dev defaults have no place on a production server', They are not open source, They only work with Gradle]
    answer: 1
    explanation: DevTools are a development aid. Boot disables them automatically when the app runs as a packaged JAR with `java -jar`, and you mark the dependency as optional so it doesn't end up in other projects.
---

# The Spring Boot CLI

In the lesson *A First Look at Spring Boot* you created a project on start.spring.io in the browser. Many developers prefer the terminal – for scripts, for speed, or because the build server has no browser. That's what the **Spring Boot CLI** is for.

## What the CLI is

The Spring Boot CLI is a small command-line tool called `spring`. Its main job is to **create new Spring Boot projects** from the terminal. It talks to the same **Spring Initializr** service as the website, so you get exactly the same project. It also has a few helper commands.

The CLI is *not* needed to build or run an application – that's Maven's job. Many teams never install it, and that's fine.

## Installing it

```bash
# SDKMAN (Linux, macOS, Git Bash/WSL on Windows)
sdk install springboot

# Homebrew (macOS, Linux)
brew tap spring-io/tap
brew install spring-boot

# check
spring version
```

On Windows you can download the zip from the Spring Boot documentation (section *Installing the Spring Boot CLI*), unpack it and add its `bin` folder to the `PATH` – or use the package manager Scoop, which has it in its *extras* bucket.

## Creating a project with spring init

```bash
spring init \
  --build=maven \
  --java-version=25 \
  --group-id=de.example.insurance \
  --artifact-id=premium-service \
  --dependencies=web,data-jpa,validation,postgresql \
  premium-service
```

This downloads a ready Maven project into the folder `premium-service` – with `pom.xml`, Maven wrapper (`mvnw`), main class and `application.properties`. The dependency ids are the same as on start.spring.io: `web` is *Spring Web*, `data-jpa` is *Spring Data JPA*, `validation` is *Validation*.

To see all available options, dependency ids and defaults:

```bash
spring init --list
spring help init
```

## Other commands

| Command | What it does |
|---|---|
| `spring init` | Create a project (see above) |
| `spring encodepassword secret` | Prints the password as a hash for Spring Security, e.g. `{bcrypt}$2a$10$…` |
| `spring version` | Shows the CLI version |
| `spring help` | Lists all commands; `spring help <command>` explains one |

> [!WARNING]
> Older tutorials (Spring Boot 1 and 2) show the CLI running **Groovy scripts**: write a few lines of Groovy, start them with `spring run app.groovy`. This was **removed in Spring Boot 3.0**. If a tutorial uses `spring run`, `spring jar` or `spring grab`, it is outdated – create a normal Maven project instead.

## Alternatives for creating and running projects

You don't need the CLI to create a project:

- **start.spring.io** in the browser – the most common way.
- **IDE wizards**: IntelliJ IDEA (*New Project → Spring Boot*), VS Code with the Spring extensions, Eclipse with Spring Tools. They all use the Initializr.
- **curl** against the Initializr – handy in scripts:

```bash
curl https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d javaVersion=25 \
  -d groupId=de.example.insurance \
  -d artifactId=premium-service \
  -d dependencies=web,data-jpa,validation \
  -o premium-service.zip
```

To **run** and **package** the application, you use Maven – through the wrapper, so everybody has the same Maven version:

```bash
./mvnw spring-boot:run              # start the app from the sources (development)
./mvnw package                      # build the executable JAR
java -jar target/premium-service-0.0.1-SNAPSHOT.jar   # run it – like in production
./mvnw spring-boot:build-image      # build a container image (needs Docker)
```

## DevTools: faster feedback during development

Restarting the application after every change gets tedious. **Spring Boot DevTools** help during development:

- **Automatic restart**: when a class on the classpath changes (e.g. after the IDE recompiles), the application restarts in a second or two.
- **LiveReload**: the browser can refresh itself when resources change. Since Spring Boot 4 it is off by default; switch it on with `spring.devtools.livereload.enabled=true`.
- **Developer-friendly defaults**: e.g. template caching is switched off, so HTML changes show up immediately.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>
```

> [!WARNING]
> DevTools are for your machine only, **never for production**. Boot switches them off automatically when the application runs as a packaged JAR with `java -jar`, and the packaging plugin leaves them out of the JAR by default. Don't work around that – in a bank or insurer, a production system that restarts itself on file changes would be a serious finding in any audit.
