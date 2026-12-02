---
title: Why Batch Processing
minutes: 9
summary: |-
  - A **batch job** processes a large, bounded set of data without a user waiting: end-of-day bookings, month-end interest, premium adjustment and renewal runs, SEPA payment files, regulatory reports, data migrations, file exchange with the host.
  - What matters: **throughput**, a fixed **processing window**, **restartability** after a failure, and an **audit trail** of what ran with which parameters.
  - Online = one request, answer in milliseconds. Messaging = one event at a time, continuously. Batch = many records at once, on a schedule or a trigger.
  - A `@Scheduled` loop has no restart, no history and no protection against running twice – **Spring Batch** adds all three.
  - Domain language: a **Job** has **Steps**. A **JobInstance** = job + identifying **JobParameters** (e.g. the run date). Every attempt is a **JobExecution**, every step attempt a **StepExecution**.
  - The **JobRepository** stores all of this in metadata tables (`BATCH_JOB_INSTANCE`, `BATCH_JOB_EXECUTION`, `BATCH_STEP_EXECUTION` …) together with the **ExecutionContext** – the state needed for a restart.

  ```text
  Job "interestRun"
   └─ JobInstance  interestRun + runDate=2026-11-30
       ├─ JobExecution #1  FAILED     (step writeReport failed)
       └─ JobExecution #2  COMPLETED  (restart: only writeReport runs again)
  ```
quiz:
  - question: Which task is a typical batch job rather than an online request or a message?
    options:
      - Showing a customer the balance of their account
      - Calculating and booking month-end interest for two million accounts
      - Reacting to a single `PaymentBooked` event within a second
      - Validating an IBAN while the user types it
    answer: 1
    explanation: A large, bounded data set, processed in one run without a user waiting – that's batch. The others are online requests or event-driven messaging.
  - question: The job `interestRun` with `runDate=2026-11-30` failed and is started again with the same parameters. What does Spring Batch create?
    options:
      - A new JobInstance and a new JobExecution
      - A new JobExecution of the same JobInstance
      - Nothing – a JobInstance can only run once
      - A copy of the old JobExecution with status RESTARTED
    answer: 1
    explanation: The JobInstance is identified by the job name plus the identifying parameters. Same parameters, same instance – the restart is a second JobExecution of it. Only a COMPLETED instance can't be started again.
  - question: Why is a plain `@Scheduled` method usually not enough for the nightly premium adjustment run?
    options:
      - '`@Scheduled` can''t run at night'
      - It has no restart from the point of failure, no history of runs and no protection against processing the same data twice
      - '`@Scheduled` methods can''t access the database'
      - It is too slow because it uses reflection
    answer: 1
    explanation: The scheduler only triggers the method. Everything that makes a batch run safe – remembering what was already done, which run with which parameters succeeded, and refusing a second run of a completed one – you'd have to build yourself. That's Spring Batch's job repository.
---

# Why Batch Processing

At 6 p.m. the online banking portal is busy with customers. At 11 p.m. a different kind of software takes over: it books the day's card transactions, calculates interest, creates the SEPA file for tomorrow's direct debits and sends a report to the regulator. Nobody waits for an answer, but everything has to be done – correctly and completely – before the branches open. That is **batch processing**, and in banks and insurers it's often a big share of the code base.

## What batch jobs do at banks and insurers

A batch job processes a **large, bounded** set of data in one run. Typical jobs you'll meet:

- **End-of-day and end-of-month processing** – closing the booking day, interest and fee calculation, account statements.
- **Premium adjustment and renewal runs** – once a year, every motor policy gets a new premium based on the new tariff and no-claims class; contracts that expire are renewed or cancelled.
- **Collection and payment files** – direct debits for all premiums due this month as a SEPA file (`pain.008`), outgoing transfers (`pain.001`), reading bank statements (`camt.053`).
- **Reporting** – reports to BaFin and the Bundesbank, solvency data for Solvency II, data deliveries to the data warehouse.
- **File exchange with the host** – many core systems still run on an IBM mainframe. They export and import fixed-width files, and a Java job reads or produces them.
- **Data migration** – moving three million contracts from the old system to the new one, in a controlled and repeatable way.

## What makes batch different

Batch jobs share a few properties that shape how you build them:

- **Volume and throughput.** Not one record, but millions. What counts is records per minute, not the response time of one call.
- **A processing window.** The run must finish between the end of the booking day and the morning. If it doesn't, the online systems start with stale data.
- **Restartability.** Something always fails eventually – the database is restarted, a file is broken, the network share is gone. After the fix, the job must continue **where it stopped**, not start again from the top and book interest twice.
- **Auditability.** Auditors and operations ask: which run processed the November data, when did it start, how many records did it read, write and skip, and who restarted it? You need a record of every run.
- **No user waiting.** Errors can't be shown on a screen. They go into logs, error files and the exit status that operations sees.

## Batch, online and messaging

| Style | Unit of work | Trigger | Typical example |
|---|---|---|---|
| **Online** (REST, web) | One request | A user or a client system | Show the policy, submit a claim |
| **Messaging / streaming** | One message or event | Arrival of the message | Book a payment when `PaymentReceived` arrives |
| **Batch** | Many records at once | A schedule, a file arriving, an operator | Month-end interest for all accounts |

The Asynchronous Messaging chapter handled the middle row. The styles mix: a batch job may publish one event per processed contract, and a stream of events may be collected during the day and processed in a batch at night. Choose batch when the work is naturally **"all records as of a date"** – a cut-off – rather than "react to each change as it happens".

## Why not just a @Scheduled loop?

The Spring Core lesson on scheduling showed `@Scheduled(cron = …)`. You could write the nightly run like this:

```java
@Scheduled(cron = "0 0 23 * * MON-FRI", zone = "Europe/Berlin")
void interestRun() {
    for (Account account : accounts.findAll()) {        // two million rows in memory?
        bookings.save(interestFor(account));            // one transaction, or two million?
    }
}
```

It works on a test system. In production, the questions start: what happens if it crashes after 1.4 million accounts – start again and book everything twice? How do you know whether last night's run succeeded? What stops a second instance of the service from running it at the same time? Answering these by hand means building a small batch framework. **Spring Batch** is that framework – mature, widely used, and part of the Spring portfolio (Spring Projects lesson in Basics).

## The domain language of Spring Batch

Spring Batch uses a small set of terms. You'll see them in the code, in the logs and in the database:

- **Job** – the whole batch process, e.g. `interestRun`. A job consists of one or more **Steps**.
- **Step** – one independent phase of the job: "import the file", "calculate interest", "write the report". Each step either reads-processes-writes items in chunks or runs a single task (next lesson).
- **JobParameters** – the input of one run, e.g. `runDate=2026-11-30` or the file name. Parameters can be *identifying* (they define which run this is) or not.
- **JobInstance** – the logical run: job name **plus** identifying parameters. "The interest run for 30 November" is one JobInstance, no matter how often it was tried.
- **JobExecution** – one attempt to run a JobInstance, with start and end time, status (`COMPLETED`, `FAILED`, `STOPPED` …) and exit code. A failed instance that is restarted gets a second JobExecution.
- **StepExecution** – one attempt to run a step, with counts: read, written, filtered, skipped, commits, rollbacks.
- **ExecutionContext** – a small key-value map per StepExecution (and per JobExecution) where readers and your code store their progress, e.g. "line 140,000 of the file". It's saved at every commit, and a restart reads it back.
- **JobRepository** – stores all of the above. With JDBC it uses a handful of metadata tables: `BATCH_JOB_INSTANCE`, `BATCH_JOB_EXECUTION`, `BATCH_JOB_EXECUTION_PARAMS`, `BATCH_JOB_EXECUTION_CONTEXT`, `BATCH_STEP_EXECUTION` and `BATCH_STEP_EXECUTION_CONTEXT`.
- **JobOperator** – starts, stops and restarts jobs. In Spring Batch 6 it also takes over the role of the older `JobLauncher`.

The rule that matters most: **a JobInstance that COMPLETED can't be started again.** Starting `interestRun` for 30 November a second time is refused – that's your protection against booking a month's interest twice. A new month means new parameters, so a new JobInstance.

The example simulates a tiny job repository. Run it, then change the parameters or the failing step:

::tryit{batch-domain-language}

Notice what happens on the restart: the step that had already completed is not run again – Spring Batch behaves the same way by default. The metadata tables are also your audit trail: one SQL query tells operations which runs failed last week and how many records each step processed.

> [!NOTE]
> The JobRepository is usually a schema in the same database as your business data (PostgreSQL, Oracle, DB2). Spring Batch ships the DDL scripts; in production you create the tables with Flyway like any other schema change. For tests and simple tools, Spring Batch 6 can also run with a *resourceless* or in-memory repository – without restart and history, which is exactly what you want to keep in production.

The next lesson shows how a job is built from steps and chunks.
