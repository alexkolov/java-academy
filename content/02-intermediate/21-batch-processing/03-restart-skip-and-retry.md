---
title: Restart, Skip and Retry
minutes: 10
summary: |-
  - **Identifying** job parameters (e.g. `runDate`) define the JobInstance. Starting a failed instance again with the same parameters is a **restart**; a COMPLETED instance is refused.
  - Restart works because readers and writers are **`ItemStream`s**: they save their position in the **ExecutionContext** at every commit (`saveState`, on by default; give each reader a unique `name`). A restart continues after the last commit; completed steps are not run again.
  - **Skip** bad records instead of failing the whole run: `.faultTolerant().skip(FlatFileParseException.class).skipLimit(50)` (or a `SkipPolicy`). One skip too many fails the step. Record skipped items with a **`SkipListener`** in an error file.
  - **Retry** only **transient** errors (deadlock, timeout) with a `RetryPolicy` – never parse errors.
  - Listeners: `JobExecutionListener`, `StepExecutionListener`, `ChunkListener`, `SkipListener` – for reports, alerts and error files.
  - Make writers **idempotent** (upsert, unique keys, status columns, write to a temp file and rename) so that a chunk written twice does no harm.

  ```java
  .<PolicyLine, AdjustedPremium>chunk(500).transactionManager(tx)
  .reader(reader).processor(processor).writer(writer)
  .faultTolerant()
  .skip(FlatFileParseException.class).skipLimit(50)
  .listener(new ErrorFileSkipListener(errorFile))
  ```
quiz:
  - question: A step with a commit interval of 1,000 fails while processing record 4,500. The reader keeps its state. Where does the restart continue?
    options: ['At record 1', 'At record 4,001', 'At record 4,501', 'At record 5,001']
    answer: 1
    explanation: Chunks up to record 4,000 were committed, together with the reader position. The chunk 4,001–5,000 was rolled back, so the restart reads it again from record 4,001.
  - question: The step is configured with `skipLimit(10)` for `FlatFileParseException`. What happens at the eleventh broken line?
    options:
      - The line is skipped like the others
      - The step fails
      - The job restarts automatically
      - The skip limit is raised to 20
    answer: 1
    explanation: The limit is the number of skips that are tolerated. The next skippable exception after that fails the step – too many broken lines usually mean the whole file is wrong.
  - question: Which failure is a good candidate for retry rather than skip?
    options:
      - A premium field with the value `12,5O`
      - A deadlock in the database while writing a chunk
      - A policy number that doesn't exist
      - A line with too few fields
    answer: 1
    explanation: A deadlock is transient – the same operation will very likely succeed a moment later. Broken or unknown data will fail every time; skip it and record it.
exercise:
  example: ex-batch-chunks
  title: A chunk loop with filter and skip limit
  task: |
    Implement the heart of a chunk-oriented step yourself. `ChunkStep.execute(lines)` processes the premium adjustment file with the given `commitInterval` and `skipLimit`:

    - Work through the lines in chunks of `commitInterval` lines; the last chunk may be smaller. The interval counts lines **read** – also those that end up filtered or skipped.
    - Call `processor.process(line)` for each line. If it returns `null` (a cancelled policy), count the line as **filtered** and don't write it.
    - If it throws an `InvalidRecordException`, **skip** the line: count it and add the line to the skipped lines (they go to the error file). If there are now more skips than `skipLimit`, throw a `SkipLimitExceededException` – the current chunk is then not written (rolled back), earlier chunks stay written.
    - At the end of each chunk, call `writer.write(items)` once – but only if the chunk has items – and count one commit per chunk.
    - Return a `StepResult` with the read, filter, write, skip and commit counts and the skipped lines in input order.
  checks:
    chunks-by-interval: Lines are written in chunks of `commitInterval`, one commit per chunk
    filters-cancelled: A `null` from the processor filters the line – it's counted, not written
    skips-invalid: Invalid lines are skipped and recorded; the valid lines are still written
    interval-counts-read-lines: The commit interval counts lines read, including filtered and skipped ones
    skip-limit: One skip too many throws `SkipLimitExceededException`; only the earlier chunks are written
---

# Restart, Skip and Retry

A batch run over three million contracts will meet problems: a broken line in the file, a deadlock, a database restart at 2 a.m. Spring Batch's answer has three parts. **Restart** continues a failed run where it stopped. **Skip** sets aside individual bad records. **Retry** repeats operations that failed for a moment.

## Job parameters and the identity of a run

Recall: a JobInstance is the job name plus its **identifying** parameters. Choose them so that they describe *which data* the run processes:

- `runDate=2026-11-30` for the month-end interest run,
- `inputFile=kfz_2027.csv` (better: a business key such as the delivery number) for a file import.

Parameters that don't define the run – a chunk size override, an e-mail address for the report – can be passed as **non-identifying**. In Spring Boot's command-line notation that's `name=value,type,false`, e.g. `notify=ops@example.com,java.lang.String,false`; in code, `new JobParametersBuilder().addString("notify", "ops@…", false)`.

What Spring Batch does when you start a job:

| Last execution of this JobInstance | Result of the start |
|---|---|
| None | New JobInstance, first JobExecution |
| `FAILED` or `STOPPED` | **Restart**: new JobExecution of the same instance |
| `COMPLETED` | Refused with `JobInstanceAlreadyCompleteException` |
| Still running | Refused with `JobExecutionAlreadyRunningException` |

For jobs without a natural parameter – "clean up the staging tables" – a `JobParametersIncrementer` such as `RunIdIncrementer` adds a new `run.id` for each run, so every start is a new instance. Use it with care: an incrementer also turns a restart into a fresh run, which is exactly wrong for the interest run.

You can also tune restart behavior per job or step: `preventRestart()` on the job for jobs that must never be continued, `startLimit(3)` on a step to give up after three attempts, `allowStartIfComplete(true)` for a step that must run again on every restart (e.g. re-reading reference data).

## Restarting where it stopped

During a restart, steps that COMPLETED are skipped. The failed step continues **after the last committed chunk**. That works because readers and writers implement `ItemStream`:

- `open(executionContext)` – on a restart, read the saved position and jump there;
- `update(executionContext)` – before each commit, write the current position (e.g. `policyFileReader.read.count=14000`);
- `close()` – release files and cursors.

The JobRepository saves the ExecutionContext **in the same transaction** as the chunk. Either the data and the position are committed together, or neither is – so no record is lost or processed twice. Run the simulation, then set `SAVE_STATE` to `false`:

::tryit{batch-restart}

Three rules keep restarts correct:

- Give every reader and writer a unique **`name`** – it's the key prefix of its state. Don't switch off `saveState` unless you have to (multi-threaded steps, next lesson).
- The input must be **the same** on the restart. Don't let a paging reader run over a table that the online system keeps changing; read a snapshot, a staging table or rows with a status (`where status = 'NEW' and run_date = :runDate`), and sort by a **unique** key.
- Keep your own state in the ExecutionContext too, if a processor needs it (a running total for a control sum). Keep it small: it's serialized into the database at every commit.

## Skipping bad records

One broken line in a file of 800,000 premiums shouldn't stop the run – but 5,000 broken lines probably mean the file is wrong. A **skip limit** captures that idea:

```java
@Bean
Step importPayments(JobRepository jobRepository, PlatformTransactionManager tx,
                    FlatFileItemReader<PaymentLine> reader, PaymentProcessor processor,
                    JdbcBatchItemWriter<Payment> writer, ErrorFileSkipListener errorFile) {
    return new StepBuilder("importPayments", jobRepository)
            .<PaymentLine, Payment>chunk(500).transactionManager(tx)
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .faultTolerant()
            .skip(FlatFileParseException.class)
            .skip(InvalidIbanException.class)
            .skipLimit(50)
            .listener(errorFile)
            .build();
}
```

How skips behave:

- Read and process errors affect one item; it's skipped, the chunk continues.
- A **write** error rolls back the whole chunk. Spring Batch then re-processes the chunk item by item, each in its own transaction (*scan mode*), to find and skip only the offending item.
- Read, process and write skips count together against the limit. With `skipLimit(50)`, the 51st skip fails the step.
- In Spring Batch 6 you can also pass a `SkipPolicy`, e.g. `new LimitCheckingExceptionHierarchySkipPolicy(Set.of(FlatFileParseException.class), 50)`.

A skipped record must not just disappear – somebody has to correct it. Write it to an error file or table with a **`SkipListener`**:

```java
@Component
class ErrorFileSkipListener implements SkipListener<PaymentLine, Payment> {
    private static final Logger log = LoggerFactory.getLogger(ErrorFileSkipListener.class);

    @Override
    public void onSkipInRead(Throwable t) {
        if (t instanceof FlatFileParseException e) {
            log.warn("Skipped line {}: {}", e.getLineNumber(), e.getInput());
        }
    }

    @Override
    public void onSkipInProcess(PaymentLine line, Throwable t) {
        log.warn("Skipped payment {}: {}", line.endToEndId(), t.getMessage());
    }
}
```

The skip count is stored in `BATCH_STEP_EXECUTION` (`READ_SKIP_COUNT`, `PROCESS_SKIP_COUNT`, `WRITE_SKIP_COUNT`), so it's part of the audit trail. Many teams let a `StepExecutionListener` set the exit status to `COMPLETED WITH SKIPS` (a custom `ExitStatus`) so that operations notices.

## Retrying transient errors

Some failures heal by themselves: a deadlock, a lock timeout, a short network glitch to the core system. **Retry** repeats the item or chunk a few times before treating it as a failure:

```java
RetryPolicy retryPolicy = RetryPolicy.builder()
        .maxRetries(3)
        .includes(Set.of(DeadlockLoserDataAccessException.class, TransientDataAccessException.class))
        .build();

return new StepBuilder("bookInterest", jobRepository)
        .<Account, InterestBooking>chunk(200).transactionManager(tx)
        .reader(reader).processor(processor).writer(writer)
        .faultTolerant()
        .retryPolicy(retryPolicy)
        .build();
```

As in the messaging chapter: retry only **transient** errors. A parse error will fail every time; retrying it just costs time. Spring Batch 6 builds on the retry support of Spring Framework 7 (`RetryPolicy`) instead of the separate Spring Retry library; older code uses `.retry(Exception.class).retryLimit(3)`.

## Listeners

Listeners hook into the life cycle without cluttering readers and writers:

- **`JobExecutionListener`** – `beforeJob` / `afterJob`: send the run report, alert on failure, write a control record.
- **`StepExecutionListener`** – `afterStep` can inspect the counts and change the exit status.
- **`ChunkListener`** – before/after each chunk, e.g. for progress logging.
- **`SkipListener`**, **`ItemReadListener`**, **`ItemProcessListener`**, **`ItemWriteListener`** – per item.

Register them with `.listener(…)` on the job or step builder, or use the annotations (`@AfterJob`, `@OnSkipInProcess` …). Keep listeners robust: in Spring Batch 6, an exception thrown by a listener fails the step – it isn't skipped or retried.

## Making jobs rerunnable

Spring Batch guarantees that a committed chunk is not processed again. But not everything is under its control: a writer that sends a message, a file that was half-written before the crash, an operator who starts a "repair run" with different parameters. Design writers to be **idempotent**, like the idempotent consumer in the messaging chapter:

- **Upsert** instead of insert (`insert … on conflict do update` in PostgreSQL, `merge` in Oracle), or a unique key on the business id so that a duplicate fails loudly.
- **Mark processed rows** (`status = 'DONE'`, `processed_run_id`) in the same chunk transaction, and let the reader select only unprocessed rows.
- **Delete-then-insert per run date** for derived data such as reports: the first step removes what the run date produced before.
- For **files**, write to a temporary name and rename at the end in a tasklet step – the recipient never sees half a file.

Now implement the core of a chunk-oriented step with filtering and a skip limit in the exercise below.
