---
title: Custom Log Configuration
minutes: 8
summary: |-
  - Try properties first (`logging.level.*`, `logging.pattern.console`, `logging.file.*`). Write your own file only when you need more – e.g. an extra appender.
  - Name it **`logback-spring.xml`** (or `log4j2-spring.xml`), not `logback.xml`: then Spring Boot controls the initialization and its extensions work. `logging.config` points to a file elsewhere.
  - Include Boot's defaults (`org/springframework/boot/logging/logback/defaults.xml`) and use the variables it provides: `${CONSOLE_LOG_PATTERN}`, `${LOG_FILE}`, …
  - `<springProfile name="prod">` includes a section only for active profiles (`dev | test`, `!prod` work too); `<springProperty>` reads a value from the Spring `Environment`.
  - Logging starts **before** the application context – `@PropertySource` can't configure it.
  - A **shutdown hook** flushes and stops logging when the JVM exits (automatic for JARs, not for WARs; `logging.register-shutdown-hook`).
  - Switch to Log4j2 by excluding `spring-boot-starter-logging` and adding `spring-boot-starter-log4j2`.

  ```xml
  <springProfile name="prod">
      <root level="INFO"><appender-ref ref="JSON"/></root>
  </springProfile>
  ```
quiz:
  - question: 'Why should you call your file `logback-spring.xml` instead of `logback.xml`?'
    options:
      - Logback ignores `logback.xml`
      - Spring Boot then initializes Logback itself, and extensions like `<springProfile>` work
      - It is required by the GDPR
      - It makes logging faster
    answer: 1
  - question: 'What does `<springProfile name="!prod">` do?'
    options:
      - It fails at startup when the `prod` profile is active
      - It includes the enclosed configuration only when the `prod` profile is not active
      - It activates every profile except `prod`
      - It deletes the `prod` log files
    answer: 1
  - question: Your application uses an asynchronous appender. What is the shutdown hook for?
    options:
      - It restarts the application after a crash
      - It writes the buffered log lines and releases the logging resources when the JVM exits
      - It rotates the log file every night
      - It sends an e-mail when the application stops
    answer: 1
---

# Custom Log Configuration

The properties from the previous lesson cover most needs. Sometimes you need more: a second appender that ships logs to a central system, a different setup per environment, or a pattern with extra fields. Then you write your own Logback (or Log4j2) configuration – and Spring Boot adds a few extensions to make it environment-aware.

## Properties first

Before you write XML, check whether a property does the job:

```properties
logging.pattern.console=%d{HH:mm:ss.SSS} %5p [%15.15t] %-40.40logger{39} : %m%n
logging.pattern.dateformat=yyyy-MM-dd'T'HH:mm:ss.SSSXXX
logging.charset.console=UTF-8
logging.exception-conversion-word=%wEx
```

Properties are easier to review, easier to override per environment, and work the same with Logback and Log4j2. A custom XML file is code your team has to maintain.

## Which file, where

Boot looks for these files at the root of the classpath (`src/main/resources`):

| Logging system | Files |
|---|---|
| Logback | `logback-spring.xml`, `logback-spring.groovy`, `logback.xml`, `logback.groovy` |
| Log4j2 | `log4j2-spring.xml`, `log4j2.xml` |
| `java.util.logging` | `logging.properties` |

Prefer the **`-spring` variants**. A plain `logback.xml` is picked up by Logback on its own, very early, before Spring is there – so Boot can't fully control the initialization, and the Spring extensions below don't work. With `logging.config=classpath:logging/logback-prod.xml` (or a file path) you point to a file with any name.

> [!NOTE]
> The logging system starts **before** the `ApplicationContext`. That's why logging can't be configured with `@PropertySource` on a `@Configuration` class – use `application.yaml`, environment variables or system properties.

## A logback-spring.xml

You rarely start from zero. Boot ships its default configuration as includable pieces, and it exposes many logging properties as variables (`logging.file.name` → `${LOG_FILE}`, `logging.pattern.console` → `${CONSOLE_LOG_PATTERN}`, `logging.file.path` → `${LOG_PATH}`, `logging.pattern.level` → `${LOG_LEVEL_PATTERN}`, …):

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <!-- Boot's defaults: conversion rules, patterns, levels for noisy libraries -->
    <include resource="org/springframework/boot/logging/logback/defaults.xml"/>
    <include resource="org/springframework/boot/logging/logback/console-appender.xml"/>

    <springProperty scope="context" name="appName" source="spring.application.name" defaultValue="app"/>

    <appender name="PAYMENTS_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_PATH:-logs}/${appName}-payments.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>${LOG_PATH:-logs}/${appName}-payments.%d{yyyy-MM-dd}.%i.gz</fileNamePattern>
            <maxFileSize>20MB</maxFileSize>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
        <encoder>
            <pattern>${FILE_LOG_PATTERN}</pattern>
        </encoder>
    </appender>

    <!-- payment classes additionally go to their own file -->
    <logger name="de.example.payments" level="INFO">
        <appender-ref ref="PAYMENTS_FILE"/>
    </logger>

    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
    </root>
</configuration>
```

An **appender** is a destination (console, file, network), an **encoder** turns an event into bytes (here with a pattern), a **logger** element configures one logger name. A logger passes its events up to its parents too (additivity), so payment lines appear in the console *and* in the payments file.

## Logback extensions: springProfile and springProperty

`logback-spring.xml` understands two extra elements.

**`<springProfile>`** includes a section only when the given profiles are active. The `name` accepts a single profile, a list or an expression:

```xml
<springProfile name="dev | test">
    <logger name="de.example" level="DEBUG"/>
    <root level="INFO"><appender-ref ref="CONSOLE"/></root>
</springProfile>

<springProfile name="prod">
    <root level="INFO"><appender-ref ref="PAYMENTS_FILE"/></root>
</springProfile>

<springProfile name="!prod">
    <logger name="org.hibernate.SQL" level="DEBUG"/>
</springProfile>
```

**`<springProperty>`** copies a value from the Spring `Environment` into a Logback variable – so a host name or application name comes from `application.yaml` or the environment instead of being hard-coded:

```xml
<springProperty scope="context" name="logHost" source="claims.logging.host" defaultValue="localhost"/>
```

`source` is the property in kebab case, `defaultValue` is used when it's missing, `scope="context"` makes the variable visible to the whole configuration. Both extensions need Boot to load the file – they don't work in `logback.xml` or with Logback's own configuration scanning.

> [!TIP]
> Profiles in logging are handy, but don't build a second configuration world. Usually `logging.level.*` in `application-prod.yaml` (see the environments chapter) does the same with less XML.

## The shutdown hook

Appenders hold resources: open files, network connections, and – with an `AsyncAppender` – a queue of lines that haven't been written yet. If the JVM simply ends, the last lines can be lost – often exactly the ones that explain why it stopped. Spring Boot therefore registers a **shutdown hook** that stops the logging system cleanly when the JVM exits.

It is registered automatically for normal (JAR) applications. In a WAR deployed to an application server, the server manages the lifecycle and Boot doesn't register it. You can switch it off with `logging.register-shutdown-hook=false` – only if you have complex context hierarchies and use your logging system's own mechanisms instead.

## Switching to Log4j2

Some organizations standardize on Log4j2 – for its asynchronous loggers or because an existing platform requires it. Exclude Logback and add the Log4j2 starter:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter</artifactId>
    <exclusions>
        <exclusion>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-logging</artifactId>
        </exclusion>
    </exclusions>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-log4j2</artifactId>
</dependency>
```

Your code doesn't change – it still uses SLF4J. All `logging.*` properties keep working. In `log4j2-spring.xml`, Boot offers the same ideas as for Logback:

```xml
<Configuration>
    <Properties>
        <Property name="appName">${spring:spring.application.name}</Property>
    </Properties>
    <SpringProfile name="prod">
        <!-- … -->
    </SpringProfile>
</Configuration>
```

`${spring:…}` looks up a property in the Spring `Environment`, `<SpringProfile>` works like `<springProfile>`. Log4j2's own system properties (such as `log4j2.skipJansi`) may also be set in `application.properties`, as long as Log4j2 reads them after startup. Don't add Log4j2's separate `log4j-spring-boot` module – Boot's starter already provides the integration.
