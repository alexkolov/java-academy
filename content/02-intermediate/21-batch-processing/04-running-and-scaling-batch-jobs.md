---
title: Running and Scaling Batch Jobs
minutes: 10
summary: |-
  - In production a batch job is usually **one process per run**: `java -jar job.jar runDate=…`, started by a **Kubernetes `CronJob`/`Job`** or an enterprise scheduler (**Control-M**, **Automic/UC4**, **IBM Workload Scheduler**). The process ends with an **exit code** the scheduler evaluates.
  - Return the job's result as the exit code: `System.exit(SpringApplication.exit(SpringApplication.run(App.class, args)))`.
  - Never run two executions of the same work in parallel: the JobRepository refuses a second execution of a running JobInstance; for different parameters use `concurrencyPolicy: Forbid` or the scheduler's dependencies.
  - Monitor with the metadata tables (status, counts, duration) and **Micrometer** metrics; alert on FAILED runs and on runs that miss their window.
  - Scale in this order: tune **chunk size**, readers and batch inserts → **multi-threaded step** → **parallel steps** (`split`) → **partitioning** (local threads or remote workers) → **remote chunking** over a message broker.
  - Test the processor as plain Java, the job with `@SpringBatchTest` + `JobOperatorTestUtils` against a real database (Testcontainers), and check the counts and the exit status.

  ```java
  JobExecution execution = jobOperatorTestUtils.startJob(params);
  assertEquals(ExitStatus.COMPLETED, execution.getExitStatus());
  ```
quiz:
  - question: Operations wants the scheduler to notice when the nightly job fails. What must the job do?
    options:
      - Write FAILED to the log file
      - End the process with a non-zero exit code
      - Send an e-mail to the scheduler
      - Keep running until someone stops it
    answer: 1
    explanation: Schedulers such as Control-M or a Kubernetes `Job` decide by the exit code of the process. Spring Boot's `SpringApplication.exit(...)` returns a non-zero code when the batch job failed.
  - question: In partitioning, what does the `Partitioner` produce?
    options:
      - One thread per item
      - One `ExecutionContext` per partition, e.g. with an id range, each processed by its own worker step execution
      - A copy of the whole input for every worker
      - A list of messages for Kafka
    answer: 1
    explanation: The partitioner splits the input into independent slices and describes each slice in an `ExecutionContext` – a key range, a branch, a file. Each slice is processed by a worker step execution and can be restarted on its own.
  - question: A step with a `JdbcPagingItemReader` is too slow. What should you try first?
    options:
      - Remote chunking with Kafka
      - Measure, then tune chunk size, page size, indexes and batch inserts
      - Rewrite the job without Spring Batch
      - Set the commit interval to 1
    answer: 1
    explanation: Most slow jobs are slow because of the database – missing indexes, single-row inserts, too small pages. Remote scaling adds a lot of operational complexity and should come last.
---

# Running and Scaling Batch Jobs

You've built a restartable job. Now it has to run every night in production, be watched by operations, finish within its window and be tested before it gets there.

## How jobs are started

The common pattern: **one process per run**. A scheduler starts the JAR with the parameters, the job runs, and the process ends.

```bash
java -jar premium-batch.jar runDate=2026-12-01
echo $?        # 0 = COMPLETED, anything else = look at it
```

Who starts the process depends on the platform:

- **Kubernetes `CronJob`** – the cluster starts a `Job` (a pod that runs to completion) on a cron schedule; `concurrencyPolicy: Forbid` prevents overlapping runs, `backoffLimit` controls automatic retries.
- **Control-M** (BMC) – the dominant enterprise scheduler at German banks and insurers; it models whole job networks with dependencies across mainframe and distributed systems.
- **Automic Workload Automation** (formerly UC4, now Broadcom) – widespread in Austria and Germany, with the same role.
- **IBM Workload Scheduler** (formerly Tivoli Workload Scheduler) – common where the mainframe runs on IBM z/OS.

These schedulers know dependencies that Spring doesn't: "start the premium run only after the host delivered the tariff file and the booking day was closed". Your job is one node in that network, and its **exit code** tells the scheduler whether to continue, stop or alert. Make sure the process really reports it:

```java
@SpringBootApplication
public class PremiumBatchApplication {
    public static void main(String[] args) {
        System.exit(SpringApplication.exit(SpringApplication.run(PremiumBatchApplication.class, args)));
    }
}
```

Spring Boot registers an exit code generator for batch jobs, so a failed job leads to a non-zero exit code. Without the `System.exit(…)` wrapper, the process ends with 0 even if the job failed – a classic production surprise.

Two other options exist. A long-running service can start jobs through the `JobOperator` (from a `@Scheduled` method with ShedLock or from an admin endpoint) – handy for small jobs, but the job then competes with online traffic for memory and connections. And **Spring Cloud Data Flow**, once the standard orchestrator for Spring Batch on Kubernetes, is no longer developed as open source; don't start new projects on it.

> [!WARNING]
> **Never let two executions process the same data at the same time.** Spring Batch refuses a second execution of a *running* JobInstance – but a run with different parameters, or a job with a `RunIdIncrementer`, is a new instance and would happily run in parallel. Prevent overlaps in the scheduler (`concurrencyPolicy: Forbid`, Control-M resources) and design the input selection so that two runs can't pick the same rows.

If a process is killed hard (pod evicted, `kill -9`), its execution stays in status `STARTED` in the database and blocks the restart. Spring Batch 6 adds graceful shutdown (the job stops cleanly and stays restartable) and `JobOperator.recover(…)` for such stuck executions; with older versions, operations marks them as `FAILED` by hand. Document the procedure in the runbook.

## Monitoring

The metadata tables are your first monitoring tool – one SQL query answers "what failed last night?":

```sql
select i.job_name, e.job_execution_id, e.status, e.exit_code, e.start_time, e.end_time
from batch_job_execution e
join batch_job_instance i on i.job_instance_id = e.job_instance_id
where e.start_time > current_date - 1
order by e.start_time;
```

`BATCH_STEP_EXECUTION` adds read, write, filter, skip, commit and rollback counts per step. On top of that:

- **Micrometer** – Spring Batch records timers for jobs, steps and chunks (names starting with `spring.batch.`) when an observation registry is configured; export them to Prometheus and Grafana like any other metric. Short-lived processes should push metrics or rely on the tables, because a scrape may never see them.
- **Logs** – one structured log line per job and step with parameters, status and counts, plus the correlation of the run (job execution id in the MDC).
- **Alerts** – on FAILED runs, on skip counts above a threshold, and on runs that are still running when the processing window ends.

## Scaling a job

Most jobs are fast enough on one thread once the database work is right. Scale in small steps and measure after each:

1. **Tune the basics.** A chunk size of a few hundred to a few thousand; page size = chunk size for paging readers; JDBC batch inserts (`JdbcBatchItemWriter`, `hibernate.jdbc.batch_size` for JPA); indexes on the reader's `where` and sort columns; no per-item remote calls in the processor.
2. **Multi-threaded step.** `.taskExecutor(executor)` on the step processes chunks in parallel. The processor must be thread-safe, and restart by position no longer works reliably – set `saveState(false)` and select by status instead. In Spring Batch 6, reading and writing stay on one thread and only processing runs concurrently.
3. **Parallel steps.** Independent steps – import the motor file and the household file – run at the same time in a `split` with a `TaskExecutor`.
4. **Partitioning.** A manager step splits the input with a `Partitioner` (id ranges, branches, one file per partition) and runs a worker step per partition. Each partition has its own StepExecution and ExecutionContext, so it's restartable on its own. The workers run on local threads (`TaskExecutorPartitionHandler`) or on other JVMs.
5. **Remote chunking and remote partitioning.** The manager sends chunks or partition descriptions through a message broker (JMS, AMQP, Kafka – the Messaging chapter) to worker processes, using Spring Batch Integration. Powerful, but now you operate a distributed system.

The simulation splits a range of contract ids into partitions and runs each on a thread pool:

::tryit{batch-partitioning}

```java
@Bean
Step premiumManagerStep(JobRepository jobRepository, Step premiumWorkerStep, TaskExecutor batchExecutor) {
    return new StepBuilder("premiumManagerStep", jobRepository)
            .partitioner("premiumWorkerStep", new IdRangePartitioner())   // Map<String, ExecutionContext>
            .step(premiumWorkerStep)
            .gridSize(8)
            .taskExecutor(batchExecutor)
            .build();
}
```

The worker step's reader picks up its range from the partition's ExecutionContext via late binding in a `@StepScope` bean, e.g. `@Value("#{stepExecutionContext['minId']}") Long minId`.

> [!TIP]
> Parallelism moves the bottleneck to the database. Eight threads need eight connections in the pool, and eight writers on the same table can deadlock – that's what the retry policy from the previous lesson is for.

## Testing batch jobs

Test on three levels, as for any Spring code:

- **Processors, mappers and validators** are plain classes: unit tests without Spring, with plenty of edge cases (rounding, cancelled policies, broken lines).
- **Readers and writers** with a test file and a test database – a `FlatFileItemReader` with your real field layout catches most format errors.
- **The whole job** with `@SpringBatchTest`, which provides `JobOperatorTestUtils` (formerly `JobLauncherTestUtils`) and `JobRepositoryTestUtils`:

```java
@SpringBatchTest
@SpringBootTest
@Testcontainers
class PremiumAdjustmentJobTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    JobOperatorTestUtils jobOperatorTestUtils;

    @Test
    void adjustsActivePoliciesAndSkipsBrokenLines() throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addLocalDate("runDate", LocalDate.of(2026, 12, 1))
                .addString("inputFile", "classpath:test-data/kfz_small.csv")
                .toJobParameters();

        JobExecution execution = jobOperatorTestUtils.startJob(params);

        assertEquals(ExitStatus.COMPLETED, execution.getExitStatus());
        StepExecution step = execution.getStepExecutions().iterator().next();
        assertEquals(8, step.getReadCount());
        assertEquals(1, step.getSkipCount());
    }
}
```

Use a real database of the production type (Testcontainers, as in the persistence and messaging chapters) – SQL dialects, paging queries and the `BATCH_` tables differ between H2 and Oracle. Also test the **restart**: let a test writer fail on the second chunk, start the job, remove the failure, start again with the same parameters and assert that every record was written exactly once. `jobOperatorTestUtils.startStep("adjustPremiums")` runs a single step for faster tests.
