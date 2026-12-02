---
title: Logging in Spring Boot
minutes: 9
summary: |-
  - Boot logs to the console in a fixed format: timestamp, level, PID, `---`, `[application name]`, `[thread]`, correlation id (with tracing), logger name, message.
  - Set levels with `logging.level.<package or class>=<level>` and `logging.level.root`; the most specific name wins. Environment variables work too: `LOGGING_LEVEL_DE_EXAMPLE=DEBUG`.
  - **Log groups** set several loggers at once: `logging.group.payments=…`; Boot predefines `web` and `sql`.
  - `--debug` enables debug output for a selection of core loggers (not for your code); colors appear automatically on ANSI terminals (`spring.output.ansi.enabled`).
  - No log file by default. `logging.file.name` or `logging.file.path` enable one; Logback rotates at 10 MB and keeps 7 archives (`logging.logback.rollingpolicy.*`).
  - With Actuator, `/actuator/loggers` shows and **changes levels at runtime** – no restart needed.

  ```yaml
  logging:
    level:
      root: info
      de.example.claims: debug
      sql: debug
  ```
quiz:
  - question: 'The configuration has `logging.level.root=warn`, `logging.level.de.example=info` and `logging.level.de.example.claims=debug`. Which level applies to `de.example.claims.ClaimService`?'
    options: ['`WARN`', '`INFO`', '`DEBUG`', '`TRACE`']
    answer: 2
    explanation: The most specific configured name wins. Without an entry for the class itself, Boot walks up the package names until it finds one.
  - question: What does `logging.level.sql=debug` do?
    options:
      - It logs every SQL statement of the predefined `sql` group (for example `org.hibernate.SQL`) at `DEBUG`
      - It logs to a database table
      - Nothing – `sql` is not a package
      - It enables debug output for the whole application
    answer: 0
  - question: Without any `logging.file.*` setting, where does a Spring Boot application write its log?
    options: [To `spring.log` in the working directory, To the console only, To `/var/log/app.log`, Nowhere]
    answer: 1
    explanation: In containers this is exactly right – the platform collects standard output. Files are opt-in with `logging.file.name` or `logging.file.path`.
  - question: An error occurs only in production. How can you see `DEBUG` output of `de.example.payments` without a redeploy?
    options:
      - Change `application.yaml` inside the running JAR
      - 'Send `{"configuredLevel":"DEBUG"}` to `/actuator/loggers/de.example.payments`'
      - Restart the JVM with `--debug`
      - Call `System.setProperty("debug", "true")` in a controller
    answer: 1
---

# Logging in Spring Boot

Spring Boot gives you a working logging setup before you write a single line of configuration: Logback, a readable console format, colors, and a set of properties for everything you typically change. This lesson walks through the defaults and the knobs.

## The default format

A freshly started application prints lines like these:

```text
2026-11-30T09:15:04.312+01:00  INFO 4711 --- [claims-service] [           main] d.e.claims.ClaimsApplication             : Started ClaimsApplication in 2.931 seconds (process running for 3.4)
2026-11-30T09:15:09.870+01:00  WARN 4711 --- [claims-service] [nio-8080-exec-1] d.e.claims.ClaimService                  : Claim CLM-4711 exceeds the auto-approval limit
```

From left to right:

| Field | Example | Notes |
|---|---|---|
| Date and time | `2026-11-30T09:15:04.312+01:00` | Millisecond precision, sortable |
| Level | `INFO`, `WARN` | `ERROR`, `WARN`, `INFO`, `DEBUG`, `TRACE` (Logback has no `FATAL`) |
| Process id | `4711` | Helps when several instances share a host |
| Separator | `---` | Marks the start of the actual message part |
| Application name | `[claims-service]` | Only if `spring.application.name` is set (also `spring.application.group`) |
| Thread | `[nio-8080-exec-1]` | `main` at startup, Tomcat worker threads for requests |
| Correlation id | `[trace-id-span-id]` | Only when tracing is enabled (see the last lesson of this chapter) |
| Logger name | `d.e.claims.ClaimService` | Usually the class; packages are abbreviated |
| Message | `Claim CLM-4711 …` | Your text |

On a terminal that supports ANSI colors, levels are colored (`ERROR` red, `WARN` yellow, `INFO`/`DEBUG`/`TRACE` green). `spring.output.ansi.enabled=always|never|detect` overrides the detection – `never` is useful when a tool shows escape codes as garbage. In your own patterns, `%clr(%5p)` colors by level and `%clr(…){yellow,bold}` sets a fixed color.

## Console output and `--debug`

By default, Boot writes `ERROR`, `WARN` and `INFO` to the console. Starting with `--debug` (or `debug=true` in `application.properties`) turns on debug output for a **selection of core loggers** – the embedded server, Hibernate, Spring Boot itself, including the auto-configuration report that shows why a bean was or wasn't created. It does **not** switch your own classes to `DEBUG`. `--trace` does the same for a wider set, including the whole Spring portfolio.

```bash
java -jar claims-service.jar --debug
```

`logging.console.enabled=false` switches the console off completely, and `logging.threshold.console=warn` writes only `WARN` and above there – handy when the file gets everything, but the console should stay quiet.

## Log levels

Levels are set per logger name with `logging.level.*`:

```properties
logging.level.root=warn
logging.level.de.example=info
logging.level.de.example.claims=debug
logging.level.org.hibernate=error
```

Possible values: `TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`, `FATAL`, `OFF` (case doesn't matter). `root` is the fallback for all loggers. For any other logger, the **most specific** configured name wins: `de.example.claims.ClaimService` takes the level of `de.example.claims`, `de.example.policies.PolicyService` that of `de.example`.

Like every Spring property, levels can come from the environment – the usual way to change them per environment in Kubernetes:

```bash
LOGGING_LEVEL_DE_EXAMPLE_CLAIMS=DEBUG java -jar claims-service.jar
```

Relaxed binding lower-cases environment variables, so this works for packages, but not for a single class (`ClaimService` would become `claimservice`). For a class, use `SPRING_APPLICATION_JSON` or a property file.

## Log groups

Related loggers often belong together: Tomcat consists of `org.apache.catalina`, `org.apache.coyote` and `org.apache.tomcat`. A **log group** gives them one name:

```yaml
logging:
  group:
    payments: "de.example.payments,org.bank.sepa"
  level:
    payments: trace
```

Boot predefines two groups:

| Group | Loggers |
|---|---|
| `web` | `org.springframework.core.codec`, `org.springframework.http`, `org.springframework.web`, `org.springframework.boot.actuate.endpoint.web`, `org.springframework.boot.web.servlet.ServletContextInitializerBeans` |
| `sql` | `org.springframework.jdbc.core`, `org.hibernate.SQL`, jOOQ's `LoggerListener` |

`logging.level.web=debug` shows incoming requests and how Spring MVC maps them; `logging.level.sql=debug` prints every SQL statement – great locally, far too noisy (and possibly too revealing) for production.

The simulation below resolves levels the way Boot does. Add a property, e.g. `logging.level.org.springframework.web` = `debug`, and see which loggers change.

::tryit{logging-level-resolution}

## Writing to a file

By default, Boot writes **no log file** – only the console. In containers that's what you want: the platform collects standard output (see the deployment chapter). On a classic server you enable a file:

| `logging.file.name` | `logging.file.path` | Result |
|---|---|---|
| – | – | Console only |
| `logs/claims.log` | – | Writes `logs/claims.log` (relative to the working directory, or absolute) |
| – | `/var/log/claims` | Writes `/var/log/claims/spring.log` |
| set | set | `logging.file.name` wins, `logging.file.path` is ignored |

The file gets the same levels as the console; `logging.threshold.file` can raise its minimum.

## File rotation

A log file that grows forever eventually fills the disk. With Logback, Boot rotates the file when it reaches **10 MB**, compresses the old one and keeps **7** archives. Tune it with `logging.logback.rollingpolicy.*`:

```properties
logging.file.name=/var/log/claims/claims.log
logging.logback.rollingpolicy.file-name-pattern=${LOG_FILE}.%d{yyyy-MM-dd}.%i.gz
logging.logback.rollingpolicy.max-file-size=50MB
logging.logback.rollingpolicy.max-history=30
logging.logback.rollingpolicy.total-size-cap=2GB
logging.logback.rollingpolicy.clean-history-on-start=false
```

`max-history` counts archive periods (here: days, because the pattern has a date), `total-size-cap` deletes the oldest archives when the total gets too big. With Log4j2 the same ideas live under `logging.log4j2.rollingpolicy.*`, with an additional `strategy` (`size`, `time`, `size-and-time`, `cron`).

> [!NOTE]
> How long you keep technical logs is a data-protection decision, not just a disk-space question: logs with personal data must be deleted when they are no longer needed. Agree on the retention with operations and the data protection officer – and keep the audit trail, with its much longer retention, somewhere else.

## Changing levels at runtime

The classic production problem: an error happens only in production, and `DEBUG` output would explain it – but a redeploy takes a change request and two days. Spring Boot Actuator's `loggers` endpoint changes levels in the running application:

```properties
management.endpoints.web.exposure.include=health,loggers
```

```bash
# current and effective level of a logger
curl https://claims.internal/actuator/loggers/de.example.payments
# {"configuredLevel":null,"effectiveLevel":"INFO"}

# switch to DEBUG
curl -X POST https://claims.internal/actuator/loggers/de.example.payments \
     -H 'Content-Type: application/json' -d '{"configuredLevel":"DEBUG"}'

# back to the configured default
curl -X POST https://claims.internal/actuator/loggers/de.example.payments \
     -H 'Content-Type: application/json' -d '{"configuredLevel":null}'
```

`GET /actuator/loggers` lists all loggers and groups. The change applies to this one instance only and is lost on restart – which is usually what you want.

> [!WARNING]
> Whoever can call this endpoint can switch on `TRACE` for everything – flooding the disk or exposing request data. Protect it with Spring Security (an admin role) or expose Actuator only on an internal management port (`management.server.port`), never publicly.
