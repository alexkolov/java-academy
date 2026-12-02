---
title: Jobs, Steps and Chunks
minutes: 10
summary: |-
  - A **chunk-oriented step** reads items one by one (`ItemReader`), transforms them (`ItemProcessor`) and writes them in groups (`ItemWriter`). Each chunk is **one transaction**; the chunk size is the **commit interval**.
  - The processor returns `null` to **filter** an item; the step counts it in `filterCount`.
  - A **tasklet step** runs one piece of code once – deleting old files, calling a stored procedure, moving a file to the archive.
  - Configure with `JobBuilder` and `StepBuilder` in a `@Configuration`. In Spring Batch 6: `.chunk(100).transactionManager(tx)` and packages such as `org.springframework.batch.core.job` and `org.springframework.batch.infrastructure.item`.
  - Ready-made readers and writers: `FlatFileItemReader` (CSV, fixed-width host files), `JdbcPagingItemReader`, `JdbcCursorItemReader`, `JpaPagingItemReader`, `StaxEventItemReader` (XML such as `camt.053`), `JdbcBatchItemWriter`, `FlatFileItemWriter`.
  - Spring Boot: `spring-boot-starter-batch-jdbc` for metadata in the database, `spring.batch.jdbc.initialize-schema`, `spring.batch.job.name`; a single `Job` bean runs on startup unless `spring.batch.job.enabled=false`.

  ```java
  @Bean
  Step adjustPremiums(JobRepository jobRepository, PlatformTransactionManager tx) {
      return new StepBuilder("adjustPremiums", jobRepository)
              .<PolicyLine, AdjustedPremium>chunk(500).transactionManager(tx)
              .reader(policyFileReader())
              .processor(new PremiumAdjustmentProcessor())
              .writer(premiumWriter())
              .build();
  }
  ```
quiz:
  - question: A step has a commit interval of 500. How often is a transaction committed while it processes 1,200 records?
    options:
      - Once, at the end
      - Three times
      - 1,200 times
      - Every 500 milliseconds
    answer: 1
    explanation: Chunks of 500, 500 and 200 records – three transactions. A failure only rolls back the current chunk.
  - question: What does it mean when an `ItemProcessor` returns `null`?
    options:
      - The step fails with a `NullPointerException`
      - The item is filtered – it isn't passed to the writer
      - The item is written unchanged
      - The reader is told that the input has ended
    answer: 1
    explanation: Returning `null` is the official way to drop an item, for example a cancelled policy. The step counts it as filtered. `null` from the *reader* means end of input.
  - question: Which reader fits a fixed-width file exported by the mainframe?
    options: ['`JdbcPagingItemReader`', '`FlatFileItemReader` with a fixed-length tokenizer', '`StaxEventItemReader`', '`JpaPagingItemReader`']
    answer: 1
    explanation: '`FlatFileItemReader` reads line by line; a `FixedLengthTokenizer` cuts each line into fields by column ranges, a `DelimitedLineTokenizer` handles CSV.'
---

# Jobs, Steps and Chunks

The first lesson introduced the vocabulary. Now you build a job: the yearly premium adjustment for motor policies, which reads a file of policies, calculates the new premium and writes it to the database.

## Chunk-oriented processing

Most steps follow the same pattern: read a record, process it, write the result – millions of times. Doing that in one transaction would hold locks for hours and lose everything on a failure. Doing one transaction per record would be very slow. Spring Batch takes the middle way: the **chunk**.

```text
begin transaction
    read item 1 → process → (keep)
    read item 2 → process → (keep)
    …                             ← until the chunk size is reached
    write all kept items at once
    save StepExecution + ExecutionContext in the JobRepository
commit
… next chunk …
```

Three roles make up a chunk-oriented step:

- **`ItemReader<I>`** – `read()` returns the next item, or `null` when the input is exhausted.
- **`ItemProcessor<I, O>`** – optional. Converts, validates and enriches an item. Returning `null` **filters** it out.
- **`ItemWriter<O>`** – `write(Chunk<? extends O>)` gets the whole chunk, so it can use one JDBC batch insert instead of hundreds of single statements.

The chunk size is also called the **commit interval**. A failure only rolls back the current chunk; everything committed before stays – and the next lesson shows how a restart continues from there. Run the simulation and change `COMMIT_INTERVAL`:

::tryit{batch-chunk-processing}

## Configuring a job

A job is a set of beans in a `@Configuration` class. The builders get the `JobRepository`, which Spring Boot provides:

```java
@Configuration
class PremiumAdjustmentJobConfig {

    @Bean
    Job premiumAdjustmentJob(JobRepository jobRepository, Step adjustPremiums, Step archiveFile) {
        return new JobBuilder("premiumAdjustmentJob", jobRepository)
                .start(adjustPremiums)
                .next(archiveFile)
                .build();
    }

    @Bean
    Step adjustPremiums(JobRepository jobRepository, PlatformTransactionManager tx,
                        FlatFileItemReader<PolicyLine> reader, JdbcBatchItemWriter<AdjustedPremium> writer) {
        return new StepBuilder("adjustPremiums", jobRepository)
                .<PolicyLine, AdjustedPremium>chunk(500).transactionManager(tx)
                .reader(reader)
                .processor(new PremiumAdjustmentProcessor())
                .writer(writer)
                .build();
    }

    @Bean
    Step archiveFile(JobRepository jobRepository) {
        return new StepBuilder("archiveFile", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    // move the processed file to the archive folder
                    return RepeatStatus.FINISHED;
                })
                .build();
    }
}
```

`archiveFile` is a **tasklet step**: a single piece of code that runs once (or repeatedly until it returns `FINISHED`). Use it for work that isn't "per item" – cleaning up a staging table, calling a stored procedure, moving files. Jobs can also branch: `.on("FAILED").to(sendAlert)` and `.from(step).on("*").to(next)` define a flow based on a step's exit status.

The processor is plain Java and easy to unit-test:

```java
class PremiumAdjustmentProcessor implements ItemProcessor<PolicyLine, AdjustedPremium> {
    private static final BigDecimal FACTOR = new BigDecimal("1.035");

    @Override
    public AdjustedPremium process(PolicyLine line) {
        if (line.status() == PolicyStatus.CANCELLED) {
            return null;                                   // filtered, not written
        }
        BigDecimal premium = line.premium().multiply(FACTOR).setScale(2, RoundingMode.HALF_EVEN);
        return new AdjustedPremium(line.policyNumber(), premium);
    }
}
```

> [!NOTE]
> Spring Batch 6 (with Spring Boot 4 and Spring Framework 7) reorganized its packages: `Job`, `JobExecution` and `JobInstance` now live in `org.springframework.batch.core.job`, `Step` and `StepExecution` in `org.springframework.batch.core.step`, and the infrastructure module (readers, writers, `ItemReader`, `ExecutionContext` …) moved to `org.springframework.batch.infrastructure.*`. The older `chunk(500, transactionManager)` is deprecated in favor of `chunk(500).transactionManager(tx)`. Many tutorials still show Batch 5 – your IDE's import assistant sorts out the packages.

## Readers and writers you'll use

You rarely write readers and writers yourself. Spring Batch ships builders for the common sources, all restartable:

| Class | Reads / writes | Typical use |
|---|---|---|
| `FlatFileItemReader` | CSV (`DelimitedLineTokenizer`) or fixed-width (`FixedLengthTokenizer`) lines | Host exports, files from partners |
| `JdbcPagingItemReader` | Pages of rows by a sort key (`where id > ?`) | Large tables, restartable, works with several threads |
| `JdbcCursorItemReader` | One open cursor over the whole result | Fast sequential reading, single thread |
| `JpaPagingItemReader` | JPA entities page by page | When the domain model is already in JPA |
| `StaxEventItemReader` | XML fragments, e.g. each `<Ntry>` of a `camt.053` statement | Bank statements, ISO 20022 files |
| `JdbcBatchItemWriter` | Batch `insert`/`update` per chunk | The standard database writer |
| `FlatFileItemWriter` / `StaxEventItemWriter` | Lines or XML | Files for the host, payment files |

A CSV reader for the policy file:

```java
@Bean
FlatFileItemReader<PolicyLine> policyFileReader(@Value("${premium.input-file}") Resource file) {
    return new FlatFileItemReaderBuilder<PolicyLine>()
            .name("policyFileReader")                 // key for its state in the ExecutionContext
            .resource(file)
            .linesToSkip(1)                           // header
            .delimited().delimiter(";")
            .names("policyNumber", "status", "premium")
            .fieldSetMapper(fs -> new PolicyLine(fs.readString("policyNumber"),
                    PolicyStatus.valueOf(fs.readString("status")), fs.readBigDecimal("premium")))
            .build();
}
```

And the matching writer, one batch update per chunk:

```java
@Bean
JdbcBatchItemWriter<AdjustedPremium> premiumWriter(DataSource dataSource) {
    return new JdbcBatchItemWriterBuilder<AdjustedPremium>()
            .dataSource(dataSource)
            .sql("update policy set annual_premium = :newPremium where policy_number = :policyNumber")
            .beanMapped()
            .build();
}
```

For fixed-width host files, replace `.delimited()` with `.fixedLength().columns(new Range(1, 10), new Range(11, 20), …)` – and agree on the character encoding with the host team (often an EBCDIC code page, converted to Latin-1 or UTF-8 during the transfer).

> [!TIP]
> Read **money** from files with `readBigDecimal` or `new BigDecimal(text)`, never via `double`. Host files often contain amounts in cents without a decimal point (`0000048000`) – convert with `BigDecimal.valueOf(cents, 2)`.

## Spring Boot and Spring Batch

With Spring Boot 4, add the starter:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-batch-jdbc</artifactId>
</dependency>
```

`spring-boot-starter-batch-jdbc` stores the job metadata in your `DataSource`; the plain `spring-boot-starter-batch` runs without a database for metadata, which means no restart and no history. The auto-configuration provides the `JobRepository`, a `JobOperator` and the transaction manager. Useful properties:

```properties
# create the BATCH_ tables on startup: embedded (default, only for H2 etc.), always, never
spring.batch.jdbc.initialize-schema=never
# with several Job beans: which one to run on startup
spring.batch.job.name=premiumAdjustmentJob
# don't run any job on startup (e.g. in the online service that also contains job definitions)
spring.batch.job.enabled=true
```

By default, Spring Boot runs the job on startup and passes command-line arguments **without** `--` as job parameters:

```bash
java -jar premium-batch.jar runDate=2026-12-01 inputFile=/data/in/kfz_2027.csv
```

In production, set `initialize-schema=never` and create the tables with a Flyway migration – the scripts (`schema-postgresql.sql`, `schema-oracle.sql` …) are in the `spring-batch-core` JAR. To start a job from code instead – for example from an admin endpoint – inject the `JobOperator`:

```java
JobParameters parameters = new JobParametersBuilder()
        .addLocalDate("runDate", LocalDate.of(2026, 12, 1))
        .toJobParameters();
JobExecution execution = jobOperator.start(premiumAdjustmentJob, parameters);
```

> [!WARNING]
> If you add `@EnableBatchProcessing` to your own configuration, Spring Boot's batch auto-configuration backs off – including schema initialization and the startup runner. With Spring Boot you normally don't need it.
