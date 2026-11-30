---
title: Packaging for Deployment
minutes: 7
summary: |-
  - A plain Maven JAR contains only your classes; its libraries must be on the classpath as well.
  - A **fat JAR** (uber JAR) bundles your code and all dependencies into one file – built with the `maven-shade-plugin` or by frameworks like Spring Boot.
  - A **WAR** file is a web application for an application server; server-provided libraries use scope `provided`.
  - On servers, set JVM options explicitly: heap size (`-Xmx` or `-XX:MaxRAMPercentage`), time zone, encoding.
  - `jlink` builds a trimmed Java runtime, `jpackage` a native installer; GraalVM `native-image` compiles to a native executable.
quiz:
  - question: Your app needs Jackson at runtime. What does a fat JAR do about it?
    options: [It downloads Jackson when the app starts, It contains the Jackson classes together with your own classes, It removes the need for a JVM, It requires Jackson to be installed on the server]
    answer: 1
  - question: Which scope should the Jakarta Servlet API have in a WAR project?
    options: ['`compile`', '`test`', '`provided`', '`runtime`']
    answer: 2
    explanation: The application server already contains the Servlet API. With `provided` you can compile against it, but it is not packaged into the WAR.
  - question: What does `-XX:MaxRAMPercentage=75` do?
    options: [Uses 75 % of the CPU, Lets the heap grow to 75 % of the memory available to the JVM (e.g. the container limit), Starts 75 threads, Reserves 75 MB for the stack]
    answer: 1
---

# Packaging for Deployment

In the Basics chapter on build tools you built a JAR with `mvn package` and started it with `java -jar`. That works as long as the app has no dependencies. A real app has dozens – so how do they get to the server?

## The classpath problem

A plain Maven JAR contains only *your* classes. Start it on a server and the first use of a library fails:

```text
Exception in thread "main" java.lang.NoClassDefFoundError: com/fasterxml/jackson/databind/ObjectMapper
```

There are three ways out:

1. Copy all dependency JARs next to the app and list them on the classpath: `java -cp "app.jar:lib/*" com.example.App` (`mvn dependency:copy-dependencies` collects them). Works, but you now ship a folder instead of a file.
2. Build a **fat JAR** that contains everything.
3. Let a framework or a container image take care of it.

## Fat JARs

A **fat JAR** (also *uber JAR*) unpacks your dependencies and puts their classes into your JAR. The `maven-shade-plugin` does this in the `package` phase:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-shade-plugin</artifactId>
    <version>3.6.0</version>
    <executions>
        <execution>
            <phase>package</phase>
            <goals><goal>shade</goal></goals>
            <configuration>
                <transformers>
                    <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                        <mainClass>com.example.shop.App</mainClass>
                    </transformer>
                </transformers>
            </configuration>
        </execution>
    </executions>
</plugin>
```

```bash
./mvnw clean package
java -jar target/shop-1.0.0.jar    # one file, everything inside
```

**Spring Boot** does it slightly differently: its plugin nests the dependency JARs unchanged inside the app JAR and adds a small launcher that loads them. Quarkus produces a `quarkus-app/` folder with a runner JAR. The result is the same: one command starts the whole application.

## WAR files

Before fat JARs became popular, web applications were packaged as **WAR** files (*Web Application Archive*) and deployed onto an **application server** that keeps running and hosts many applications. You switch the packaging in the POM:

```xml
<packaging>war</packaging>

<dependency>
    <groupId>jakarta.servlet</groupId>
    <artifactId>jakarta.servlet-api</artifactId>
    <version>6.1.0</version>
    <scope>provided</scope>
</dependency>
```

The `provided` scope matters: the server already ships the Servlet API, so it must not be packaged into the WAR. A WAR has a fixed layout: classes in `WEB-INF/classes`, libraries in `WEB-INF/lib`, web content at the top. An **EAR** (*Enterprise Archive*) bundles several WARs and JARs for a full Jakarta EE server. The next lesson covers application servers in detail.

## JVM options for servers

On your laptop, the JVM's defaults are fine. On a server, set the important ones explicitly:

```bash
java -XX:MaxRAMPercentage=75 \
     -Duser.timezone=UTC -Dfile.encoding=UTF-8 \
     -XX:+ExitOnOutOfMemoryError \
     -jar shop.jar
```

| Option | Why |
|---|---|
| `-Xmx512m` or `-XX:MaxRAMPercentage=75` | Maximum heap. In containers, the percentage adapts to the memory limit |
| `-Duser.timezone=UTC` | Same time zone on every server, no surprises with daylight saving time |
| `-XX:+ExitOnOutOfMemoryError` | Crash cleanly instead of limping on – the platform restarts the app |

> [!NOTE]
> The JVM is container-aware: it reads the CPU and memory limits of a Docker container instead of the host's values. That's why `MaxRAMPercentage` is preferred over a fixed `-Xmx` in containers.

## Beyond the JAR

The JDK and the ecosystem offer more packaging options:

- **`jlink`** builds a custom, trimmed Java runtime with only the modules your app needs – smaller container images.
- **`jpackage`** creates a native installer (`.msi`, `.dmg`, `.deb`) that bundles a runtime – for desktop and CLI tools.
- **GraalVM `native-image`** compiles the app ahead of time into a native executable: starts in milliseconds and needs less memory, but builds take minutes and reflection needs extra configuration. Popular for serverless and with Quarkus, Micronaut and Spring Boot.
- **Container images**, which wrap the JAR *and* the runtime – the topic of the Docker lessons.
