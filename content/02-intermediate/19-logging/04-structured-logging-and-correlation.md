---
title: Structured Logging and Correlation
minutes: 10
summary: |-
  - In containers, logs go to standard output and a collector ships them to **Elasticsearch/OpenSearch**, **Grafana Loki** or **Splunk**. **JSON lines** let these systems filter by field instead of parsing text.
  - Spring Boot writes JSON out of the box: `logging.structured.format.console=ecs` (also `gelf`, `logstash`; `logging.structured.format.file` for files).
  - The **MDC** (Mapped Diagnostic Context) holds key-value pairs per thread; every log line includes them – in JSON as fields, in text via `%X{key}`.
  - A **correlation id** ties together all lines of one request – across services. With Micrometer Tracing, Boot puts `traceId` and `spanId` into the MDC and propagates them in the `traceparent` header.
  - The MDC is thread-local: clear it in `finally`, and copy it explicitly to other threads.
  - Mask sensitive values **before** they reach the log.

  ```yaml
  logging:
    structured:
      format:
        console: ecs
  ```
quiz:
  - question: Why are JSON logs preferred in Kubernetes?
    options:
      - They are smaller than text logs
      - Log platforms can index and filter their fields without fragile text parsing, and multi-line stack traces stay in one entry
      - Kubernetes can only read JSON
      - JSON logs don't need a log level
    answer: 1
  - question: 'A filter puts `correlationId` into the MDC at the start of a request. Why must it call `MDC.remove("correlationId")` (or `MDC.clear()`) in a `finally` block?'
    options:
      - Otherwise the JSON is invalid
      - Server threads are reused – the next request on the same thread would log the old id
      - The MDC has a size limit of one entry
      - '`finally` blocks run faster'
    answer: 1
  - question: 'A service method starts work with `CompletableFuture.supplyAsync(...)`. The log lines from that task have no `traceId`. Why?'
    options:
      - JSON logging doesn't support async code
      - The MDC belongs to the calling thread; the pool thread has its own, empty one unless the context is propagated
      - '`supplyAsync` disables logging'
      - The trace id expires after one second
    answer: 1
exercise:
  example: ex-logging-mask
  title: Mask IBANs and card numbers
  task: |
    A payment service logs messages like `Transfer of 250.00 EUR from DE89 3704 0044 0532 0130 00 approved`. Full IBANs and card numbers must not end up in the log. Implement the three methods in `LogMasker.java`:

    - `maskIban(iban)`: remove the spaces, keep the first 4 and the last 4 characters and replace each character in between with `*` – `DE89 3704 0044 0532 0130 00` → `DE89**************3000`.
    - `maskCard(card)`: remove spaces and dashes and replace every digit except the last 4 with `*` – `4111-1111-1111-1111` → `************1111`.
    - `mask(message)`: replace every match of `IBAN` and then of `CARD` in the message with its masked form and leave the rest unchanged. `Matcher.replaceAll(match -> …)` helps; wrap the replacement in `Matcher.quoteReplacement`.

    The two patterns are already there. Mask the IBANs first – the digits of an IBAN can look like a card number.
  checks:
    mask-iban: '`maskIban` keeps the first 4 and the last 4 characters'
    mask-card: '`maskCard` keeps only the last 4 digits'
    mask-ibans-in-message: '`mask` masks all IBANs in a message'
    mask-cards-in-message: '`mask` masks card numbers in a message'
    keeps-the-rest: '`mask` leaves everything else unchanged'
---

# Structured Logging and Correlation

On a developer laptop you read logs in the terminal. In production, a claims service runs as ten pods, behind it a policy service and a payment service, each with several instances. Nobody reads that with `tail -f`. Logs are collected centrally, and you search them – for an error, a claim id, or everything that happened in one customer request. Two things make that work: **structured** log lines and **correlation ids**.

## From text lines to JSON

In Kubernetes, an application writes its log to standard output. A collector on each node (Fluent Bit, Fluentd, Vector, Promtail or a vendor agent) picks it up and ships it to a log platform – at banks and insurers typically the **ELK/OpenSearch** stack, **Grafana Loki** or **Splunk**.

A text line has to be parsed to be useful there, with a regular expression that breaks as soon as someone changes the pattern. A stack trace spans 40 lines and gets split into 40 "entries". A **JSON line** has none of these problems: one event per line, every value in its own field, line breaks escaped.

```json
{"@timestamp":"2026-11-30T09:15:09.870Z","log":{"level":"WARN","logger":"de.example.claims.ClaimService"},"process":{"pid":4711,"thread":{"name":"http-nio-8080-exec-1"}},"service":{"name":"claims-service"},"message":"Claim exceeds the auto-approval limit","claimId":"CLM-4711","traceId":"4bf92f3577b34da6a3ce929d0e0e4736","ecs":{"version":"8.11"}}
```

Now the platform can answer "all `WARN` lines of `claims-service` for `claimId=CLM-4711`" with an index lookup.

## Structured logging in Spring Boot

Since Spring Boot 3.4 you don't need extra libraries for this. One property switches the console to JSON:

```yaml
logging:
  structured:
    format:
      console: ecs      # or: gelf, logstash
      # file: ecs       # the same for the log file
```

| Format | Used by | Notes |
|---|---|---|
| `ecs` | Elastic Common Schema – Elasticsearch, OpenSearch, Kibana | Nested fields like `log.level`, `service.name` |
| `gelf` | Graylog Extended Log Format – Graylog | Numeric `level`, extra fields prefixed with `_` |
| `logstash` | Logstash JSON – many collectors understand it | Flat fields like `level`, `logger_name` |

Pick the format your log platform expects – ask operations. A common setup is plain text locally and JSON in all deployed environments, e.g. `logging.structured.format.console: ecs` in `application-prod.yaml`.

The JSON can be shaped with properties:

```properties
logging.structured.ecs.service.name=claims-service
logging.structured.ecs.service.environment=production
logging.structured.json.add.tenant=kfz-versicherung
logging.structured.json.exclude=process.pid
logging.structured.json.rename.process.thread.name=thread
```

`service.name` and `service.version` default to `spring.application.name` and `spring.application.version`. Newer Boot versions also have `logging.structured.json.stacktrace.*` to shorten stack traces. If none of the formats fits, implement `StructuredLogFormatter` and set the property to its class name. In your own `logback-spring.xml`, use Boot's `StructuredLogEncoder` so the setting still applies.

## The MDC: context for every line

All three formats include the entries of the **MDC** (Mapped Diagnostic Context) as fields. The MDC is a map of strings **per thread**: put a value in, and every log line that thread writes carries it – without passing ids through every method.

```java
MDC.put("claimId", claim.id());
try {
    log.info("Claim submitted");        // → "claimId":"CLM-4711" in the JSON
    fraudCheck.run(claim);              // its log lines carry the claimId too
} finally {
    MDC.remove("claimId");
}
```

SLF4J 2's fluent API adds key-value pairs to a single line instead: `log.atInfo().addKeyValue("claimId", id).log("Claim submitted")`. With text logs, show MDC values in the pattern, e.g. `logging.pattern.level=%X{claimId} %5p`.

The `finally` is not optional. Tomcat serves requests from a pool of reused threads: if you forget to clean up, the next request on that thread logs the previous customer's claim id.

## Correlation ids across services

A **correlation id** is one id for one business request, logged by every component that works on it. Support searches for it and sees the whole story – from the portal through the claims service to the payment service.

The simplest form is a servlet filter: take the id from an incoming header or create one, put it into the MDC, return it to the caller, and forward it on outgoing calls.

```java
@Component
class CorrelationIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String id = Optional.ofNullable(request.getHeader("X-Correlation-Id"))
                .filter(value -> value.matches("[A-Za-z0-9-]{1,64}"))   // never trust input blindly
                .orElseGet(() -> UUID.randomUUID().toString());
        MDC.put("correlationId", id);
        response.setHeader("X-Correlation-Id", id);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove("correlationId");
        }
    }
}
```

In most Spring Boot projects you get this for free with **Micrometer Tracing** (Actuator plus a tracing bridge such as OpenTelemetry or Brave). It creates a `traceId` for each request and a `spanId` per step, puts both into the MDC, adds them to the default console format (the correlation id field from the previous lesson) and sends them to the next service in the W3C `traceparent` header – as long as you use the `RestClient.Builder` or `WebClient.Builder` that Boot configures. The same trace id then appears in the logs of every service and in a tracing UI such as Jaeger, Zipkin or Grafana Tempo.

The simulation shows a mini MDC, a filter that creates or takes over the id, JSON lines with the MDC fields – and what happens when work moves to another thread.

::tryit{logging-mdc-json}

> [!WARNING]
> The MDC lives in a `ThreadLocal`. Code that runs on another thread – `@Async` methods, `CompletableFuture.supplyAsync`, your own executors, message listeners – starts with an empty MDC. Copy it: `MDC.getCopyOfContextMap()` before, `MDC.setContextMap(…)` in the task (Spring's `TaskDecorator` does this for `@Async`), or use Micrometer's context propagation, which tracing sets up for Spring's own executors.

## Masking before it is too late

Once a full IBAN is in the central log platform, it's in its indices, backups and exports – deleting it later is hard. So mask at the source:

- Log ids, not data: `transferId` instead of the transfer object.
- Give types that carry sensitive data a safe `toString()` (records print every component!).
- Use a small helper for values you must mention, like in the exercise below.
- As a safety net, some teams add a masking step to the log pipeline (a Logback `%replace(...)` conversion, a custom `StructuredLoggingJsonMembersCustomizer`, or a filter in the collector). It catches mistakes – it doesn't replace careful logging.

The exercise builds such a helper: it finds IBANs and card numbers in a message and keeps only what support needs to recognize them.
