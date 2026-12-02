---
title: Why and How to Log
minutes: 9
summary: |-
  - Logs are for **operations** (is the system healthy?), **debugging** (what happened before the error?) and as evidence for **support**. A business **audit trail** is a separate, stricter record – don't rely on technical logs for it.
  - Code against the **SLF4J** facade; Spring Boot uses **Logback** behind it by default (Log4j2 is the alternative). Get a logger per class with `LoggerFactory.getLogger(MyClass.class)`.
  - Levels: `ERROR` (someone must act), `WARN` (unexpected, but handled), `INFO` (business-relevant milestones), `DEBUG` (details for developers), `TRACE` (very fine-grained).
  - Use **placeholders** `{}` instead of string concatenation – the message is only built when the level is enabled.
  - Pass the **exception as the last argument** so the stack trace is logged. Log it once, where it is handled.
  - **Never log** passwords, tokens, full IBANs or card numbers, health data or other unnecessary personal data (GDPR/DSGVO).

  ```java
  private static final Logger log = LoggerFactory.getLogger(ClaimService.class);

  log.info("Claim {} received, amount {} EUR", claimId, amount);
  log.error("Approval of claim {} failed", claimId, e);
  ```
quiz:
  - question: A payment provider is unreachable, the transfer is retried automatically and succeeds on the second try. Which level fits the first failure best?
    options: ['`ERROR`', '`WARN`', '`DEBUG`', '`TRACE`']
    answer: 1
    explanation: Something unexpected happened, but the system handled it. `ERROR` is for situations where someone has to act – too many of them and nobody reads the alerts anymore.
  - question: 'Which line logs the exception `e` with its stack trace?'
    options:
      - '`log.error("Failed: " + e);`'
      - '`log.error("Failed: {}", e.getMessage());`'
      - '`log.error("Transfer {} failed", transferId, e);`'
      - '`log.error("Transfer {} failed {}", transferId);`'
    answer: 2
    explanation: SLF4J treats a `Throwable` that is left over after the placeholders as the exception and prints its stack trace including all causes.
  - question: 'Why is `log.debug("Policy: {}", policy)` better than `log.debug("Policy: " + policy)`?'
    options:
      - It is shorter
      - When `DEBUG` is disabled, `policy.toString()` is never called and no string is built
      - Only placeholders are thread-safe
      - Concatenation is not allowed in SLF4J
    answer: 1
  - question: What belongs in an application log of a bank?
    options:
      - The customer's password on failed logins, to analyze attacks
      - The full card number, so support can find the payment
      - The transfer id and the result, without the full IBAN
      - The access token, so a request can be replayed
    answer: 2
---

# Why and How to Log

A log is the diary of your application. When a customer calls at 9 p.m. because a transfer "vanished", the log is often the only way to find out what really happened. Good logging is cheap to write – but only if you know which messages help and which ones hurt.

## What logs are for

Logs serve several readers:

- **Operations** watch them (usually through dashboards and alerts) to see whether the system is healthy: errors per minute, slow calls, failed connections.
- **Developers** read them to understand a bug: which steps ran before the error, with which data.
- **Support** uses them to answer "what happened to claim CLM-4711?" – ideally by searching for one id.

In banks and insurers there is a fourth reader: the **auditor**. Regulators expect that relevant actions are traceable – BaFin with MaRisk and the supervisory IT requirements BAIT/VAIT, since January 2025 largely superseded by the EU's DORA. That's what an **audit trail** is for – and it is *not* the same as the technical log:

| Aspect | Technical log | Audit trail |
|---|---|---|
| Question | What did the software do? | Who did what, when, with which result? |
| Reader | Developers, operations | Internal audit, regulators |
| Content | Technical details, errors, timings | Business events: approvals, payments, data access |
| Retention | Days to weeks | Years, tamper-resistant |
| Losing entries | Annoying | Not acceptable |

A log line may be dropped when a disk is full or a level is switched off – an audit entry must never be. So audit events go into their own store (a database table, an audit service) with their own guarantees. The lesson "Security in Practice" in the security chapter shows what an audit log contains.

## SLF4J, Logback and Log4j2

The Java world has several logging libraries. Your code shouldn't care which one runs. That's why you write against a **facade**:

- **SLF4J** (Simple Logging Facade for Java) is the API your code calls: `Logger`, `LoggerFactory`.
- **Logback** is the implementation that Spring Boot's starters bring by default. It formats the lines and writes them to the console or files.
- **Log4j2** is the main alternative; you can switch to it with one dependency change (next lessons).

Spring itself logs through Commons Logging, and Boot routes everything – SLF4J, Commons Logging, `java.util.logging`, Log4j – into the one configured implementation. So all lines end up in the same format, whichever library wrote them.

Get one logger per class, as a constant:

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ClaimService {

    private static final Logger log = LoggerFactory.getLogger(ClaimService.class);

    public void approve(String claimId, BigDecimal amount) {
        log.info("Approving claim {} over {} EUR", claimId, amount);
        // …
    }
}
```

The logger's **name** is the fully qualified class name, e.g. `de.example.claims.ClaimService`. That name matters: levels are configured per package, so `de.example.claims` controls all classes below it. Many projects use Lombok's `@Slf4j`, which generates exactly this field.

## Levels and when to use them

Every message has a level. The configuration decides from which level on messages are written.

| Level | Use it when … | Example |
|---|---|---|
| `ERROR` | Something failed and someone must act | Payment file could not be sent to the bank |
| `WARN` | Something unexpected happened, but it was handled | Retry needed; deprecated API called; limit nearly reached |
| `INFO` | A business-relevant milestone | Application started; claim approved; batch processed 12,000 policies |
| `DEBUG` | Details that help a developer | Calculated premium components; chosen tariff |
| `TRACE` | Very fine-grained steps | Every loop iteration, raw messages |

Production usually runs at `INFO`. Be strict with `ERROR`: if a dashboard shows hundreds of "errors" that nobody needs to fix, the real one goes unnoticed. A validation failure caused by user input is not an `ERROR` of your system – at most `INFO` or `DEBUG`.

## Placeholders instead of concatenation

SLF4J messages use `{}` placeholders, filled from the arguments in order:

```java
log.debug("Premium for policy {} is {} EUR", policyNumber, premium);
```

Why not `"Premium for policy " + policyNumber + …`? With concatenation, Java builds the string *before* the call – even if `DEBUG` is off and the line is thrown away. With placeholders, the logger first checks the level and only formats the message when it will be written. For an expensive value you can also guard explicitly with `if (log.isDebugEnabled())` or use SLF4J 2's fluent API with a supplier.

Run the simulation below. It imitates SLF4J's rules: change the threshold to `Level.DEBUG` or `Level.WARN` and watch which lines appear, and how often `toString()` is called.

::tryit{logging-placeholders}

## Logging exceptions correctly

Pass the exception **as the last argument, without a placeholder**:

```java
try {
    paymentClient.send(transfer);
} catch (PaymentException e) {
    log.error("Transfer {} could not be sent", transfer.id(), e);
    throw new TransferFailedException(transfer.id(), e);
}
```

SLF4J sees that the last argument is a `Throwable` and prints the full stack trace including all `Caused by:` lines. The common mistakes:

- `log.error("Failed: " + e)` or `e.getMessage()` – only the message, no stack trace, no cause. The root cause ("Connection refused") is usually in the cause chain.
- `e.printStackTrace()` – goes to `System.err`, bypasses the format, the level and the log files.
- **Log and rethrow** at every layer – the same stack trace appears five times. Log an exception **once**, where it is handled (often in a central `@RestControllerAdvice`, as in the REST chapter). If you rethrow, add context to the new exception instead of logging.

## What never belongs in a log

Logs are copied to many places: log servers, backups, support tickets, the laptop of a developer analyzing an incident. Treat them as **readable by many people**. Under the GDPR (DSGVO), personal data in logs needs a purpose and a retention limit; for banks, BaFin's IT requirements add confidentiality expectations. Therefore:

- **Never** log passwords, PINs, TANs, access or refresh tokens, API keys, session ids.
- **Never** log full card numbers (PCI DSS forbids it) – at most the last four digits.
- **Mask** IBANs and account numbers; log a technical id (transfer id, claim id) instead.
- **Avoid** names, addresses, birth dates, health data (diagnoses in health insurance claims!) – log the id of the record, not its content.
- Don't log whole request bodies or entities (`log.debug("{}", customer)` prints every field of `toString()`). Records generate a `toString()` with all components – override it for types that carry sensitive data.

> [!WARNING]
> Logging is also an attack surface. User input in log messages can contain line breaks that fake extra log lines ("log injection"), and in 2021 the Log4Shell vulnerability (CVE-2021-44228) let attackers run code just by getting a string like `${jndi:…}` into a log message of an unpatched Log4j2. Keep logging libraries up to date – Spring Boot's dependency management helps – and prefer structured (JSON) logs, which escape line breaks.

You'll write a masking helper for IBANs and card numbers in the exercise at the end of this chapter.
