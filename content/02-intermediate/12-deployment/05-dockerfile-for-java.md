---
title: A Dockerfile for Java
minutes: 10
summary: |-
  - A **Dockerfile** is the recipe for an image: `FROM` a base image, `COPY` files, `RUN` commands, `ENTRYPOINT` to start the app.
  - Use a **JRE** base image such as `eclipse-temurin:25-jre` for running; the JDK is only needed to build.
  - A **multi-stage build** compiles with Maven in a first stage and copies only the JAR into a small runtime image.
  - Order instructions from rarely to often changing (POM and dependencies first, then sources) to make use of the **layer cache**.
  - Run as a **non-root user**, use the exec form `ENTRYPOINT ["java", …]` so the JVM receives `SIGTERM`, and add a `.dockerignore`.

  ```dockerfile
  FROM eclipse-temurin:25-jre
  WORKDIR /app
  COPY target/shop.jar app.jar
  ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
  ```
quiz:
  - question: Why does a multi-stage build produce a smaller image?
    options: [It compresses the JAR, 'The final image contains only the runtime and the JAR – not Maven, the JDK or the sources', It removes the operating system, It runs the tests faster]
    answer: 1
  - question: Why are `pom.xml` and the dependencies copied before the source code?
    options: [Maven requires this order, So the dependency layer stays cached when only the code changes, The sources would overwrite the POM otherwise, To make the image run faster]
    answer: 1
    explanation: Docker reuses a cached layer as long as its inputs haven't changed. Dependencies change rarely, code changes all the time.
  - question: Which `ENTRYPOINT` lets the JVM receive the stop signal directly?
    options: ['`ENTRYPOINT java -jar app.jar`', '`ENTRYPOINT ["java", "-jar", "app.jar"]`', '`RUN java -jar app.jar`', '`CMD sh -c "java -jar app.jar"`']
    answer: 1
    explanation: The exec form (JSON array) starts `java` as process 1. The shell form starts a shell that does not forward `SIGTERM` to the JVM.
---

# A Dockerfile for Java

To run *your* application in a container, you build your own image. The recipe is a text file called `Dockerfile` in the project root.

## The simplest Dockerfile

Assume `mvn package` has produced an executable fat JAR `target/shop.jar`:

```dockerfile
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY target/shop.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

| Instruction | Meaning |
|---|---|
| `FROM` | The base image to start from – here Linux with a Java 25 runtime |
| `WORKDIR` | The working directory for the following instructions and the running app |
| `COPY` | Copies files from the *build context* (your project folder) into the image |
| `EXPOSE` | Documents the port the app listens on (it doesn't publish it – `-p` does) |
| `ENTRYPOINT` | The command that starts when a container is created |
| `RUN` | Runs a command *while building* the image, e.g. installing a package |
| `ENV` | Sets an environment variable with a default value |

Build and run it:

```bash
./mvnw clean package
docker build -t shop:1.0.0 .            # "." is the build context
docker run --rm -p 8080:8080 shop:1.0.0
```

### Choosing a base image

Use a **JRE** image to run: it lacks the compiler and tools you don't need in production. Common choices:

- `eclipse-temurin:25-jre` – Adoptium's OpenJDK builds, the most common choice (also `-alpine` and `-noble` variants),
- `amazoncorretto:25`, `azul/zulu-openjdk`, `bellsoft/liberica-runtime-container` – other OpenJDK distributions,
- *distroless* images (Google's `gcr.io/distroless/java…`): no shell, no package manager – a smaller attack surface, but harder to debug.

Always pin at least the major version (`25-jre`), never `latest` – otherwise a rebuild can silently move you to another Java version.

## Multi-stage builds

The Dockerfile above expects the JAR to be built *before*. Then the result depends on the JDK and Maven on the build machine again. A **multi-stage build** compiles *inside* Docker and keeps only the result:

```dockerfile
# ---- Stage 1: build with Maven and a full JDK ----
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -B dependency:go-offline          # dependencies: cached until pom.xml changes
COPY src ./src
RUN mvn -B package -DskipTests            # tests ran in the CI pipeline before

# ---- Stage 2: small runtime image ----
FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --uid 10001 app
COPY --from=build /src/target/shop.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-XX:+ExitOnOutOfMemoryError", "-jar", "app.jar"]
```

Only the last stage ends up in the image. Maven, the JDK, the sources and the downloaded dependencies of the build stage are left behind – the final image is hundreds of megabytes smaller.

## The layer cache

Every instruction creates a **layer**. When you rebuild, Docker reuses each layer whose instruction and inputs haven't changed – until the first one that has; everything after it is rebuilt.

That's why the order above matters:

1. `COPY pom.xml` + `RUN mvn dependency:go-offline` – changes only when dependencies change.
2. `COPY src` + `RUN mvn package` – changes with every code change.

If you copied `src` first, every small code change would download all dependencies again. **Put rarely changing things first.**

Also add a `.dockerignore` file, so that build output, IDE files and secrets aren't sent into the build:

```text
target/
.git/
.idea/
*.iml
.env
```

## Signals and graceful shutdown

`docker stop` sends the signal `SIGTERM` to process 1 in the container and waits 10 seconds before it kills it hard. Your app should use that time to finish running requests and close connections. Two things make this work:

- **Exec form** `ENTRYPOINT ["java", …]`: the JVM *is* process 1 and receives the signal. With the shell form `ENTRYPOINT java -jar app.jar`, a shell is process 1 and doesn't forward the signal – your app is killed after 10 seconds without cleaning up.
- **Shutdown hooks** in the app (frameworks register them for you). The JVM runs them on `SIGTERM` – or when `main` simply ends, as in this example:

::tryit{shutdown-hook}

## Security and size checklist

- **Don't run as root**: create a user and switch to it with `USER`. If someone breaks into your app, they're not root in the container.
- **No secrets in the image**: no passwords in `ENV` or copied files. Anyone who can pull the image can read every layer. Pass them at runtime (`-e`, secrets).
- **Small images**: JRE instead of JDK, multi-stage builds, `jlink` for a custom runtime. Fewer files means fewer vulnerabilities and faster deployments.
- **Scan images** for known vulnerabilities (`docker scout`, Trivy, or your registry's scanner) and rebuild regularly to get security updates of the base image.

> [!TIP]
> You don't always need a Dockerfile. **Jib** (a Maven/Gradle plugin from Google) builds optimized images directly from the build, without Docker installed, and Spring Boot's `./mvnw spring-boot:build-image` uses Cloud Native **Buildpacks**. Both create well-layered images with sensible defaults.
