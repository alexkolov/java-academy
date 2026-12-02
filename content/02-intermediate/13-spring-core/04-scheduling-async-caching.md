---
title: Scheduling, Async and Caching
minutes: 10
summary: |-
  - `@EnableScheduling` + `@Scheduled` run methods on a timer: `cron` (with `zone = "Europe/Berlin"`), `fixedRate` (start to start) or `fixedDelay` (end to start).
  - With several instances, every instance runs the job – lock it with **ShedLock**, or run real batch jobs with **Spring Batch** or a Kubernetes `CronJob`.
  - `@EnableAsync` + `@Async` run a method on another thread; return `CompletableFuture<T>` so callers get the result and errors. No transaction or security context travels along. `spring.threads.virtual.enabled=true` uses virtual threads.
  - `@EnableCaching` + `@Cacheable` remember results by key; `@CachePut` updates and `@CacheEvict` removes entries. Use Caffeine (local) or Redis (shared) with a **TTL** – the default map cache never expires.
  - Cache data that is read often and changes rarely (tariffs, reference data). Never cache account balances or anything that must be exact and current.
  - All three are proxy-based: self-invocation and `private` methods don't work.

  ```java
  @Scheduled(cron = "0 0 2 * * MON-FRI", zone = "Europe/Berlin")
  void nightlyDunningRun() { … }
  ```
quiz:
  - question: A `@Scheduled(fixedRate = 60000)` job sometimes takes 90 seconds. What is the difference to `fixedDelay = 60000`?
    options:
      - There is none
      - '`fixedRate` measures from the start of one run to the next; `fixedDelay` waits 60 seconds after a run ends'
      - '`fixedDelay` runs the job twice in parallel'
      - '`fixedRate` uses cron syntax'
    answer: 1
  - question: Your service runs in three Kubernetes pods. A `@Scheduled` job sends payment reminders every night. What happens without further measures?
    options:
      - Kubernetes makes sure only one pod runs it
      - Spring elects a leader automatically
      - Every pod runs the job, so customers get three reminders
      - The job never runs
    answer: 2
    explanation: Each instance has its own scheduler. Use a lock such as ShedLock, or move real batch work to Spring Batch or a Kubernetes `CronJob`.
  - question: Which data is a poor fit for `@Cacheable`?
    options:
      - The tariff table, which changes once a quarter
      - The list of ISO currency codes
      - The current balance of a customer's account
      - Postal codes and city names
    answer: 2
  - question: '`@Async void sendStatement(...)` throws an exception. What does the caller see?'
    options:
      - The exception, immediately
      - Nothing – it goes to the async uncaught-exception handler, which logs it by default
      - A rollback of its transaction
      - An empty `CompletableFuture`
    answer: 1
---

# Scheduling, Async and Caching

Three more features that Spring adds with annotations and proxies: run methods on a schedule, run them on another thread, and remember their results. Each is quick to switch on – and each has a trap that bites in production with several instances or with money involved.

## Scheduled jobs

Switch scheduling on once, then annotate methods of any bean:

```java
@Configuration
@EnableScheduling
class SchedulingConfig {}

@Component
class DunningJob {

    @Scheduled(cron = "0 0 2 * * MON-FRI", zone = "Europe/Berlin")
    void nightlyDunningRun() {
        // send payment reminders for overdue premiums
    }

    @Scheduled(fixedDelay = 30, timeUnit = TimeUnit.SECONDS)
    void pollPartnerInbox() { … }
}
```

Spring's cron expressions have **six** fields: second, minute, hour, day of month, month, day of week. `0 0 2 * * MON-FRI` means 02:00:00 on working days. Always set `zone`: servers and containers usually run in UTC, and without a zone your "2 a.m." job runs at 3 or 4 a.m. German time, depending on daylight saving time.

> [!TIP]
> Avoid start times between 02:00 and 03:00 in `Europe/Berlin`. On the last Sunday in March that hour doesn't exist, and in October it happens twice. A run at 01:30 or 04:00 avoids the question.

The two interval types differ:
- `fixedRate` – from the start of one run to the start of the next. Good for "every minute, on the clock".
- `fixedDelay` – from the end of one run to the start of the next. Good for polling: a slow run never piles up.

Values can come from configuration (`fixedDelayString = "${partner.poll-interval}"`). By default, Spring Boot runs all scheduled methods on **one** thread (`spring.task.scheduling.pool.size`), so a slow job delays the others.

## The cluster problem

In production your service rarely runs once. With three pods, each pod has its own scheduler, and the nightly reminder goes out **three times**. Options:

| Approach | How it works | Good for |
|---|---|---|
| **ShedLock** (library) | `@SchedulerLock(name = "dunning", lockAtMostFor = "PT30M")` – a row in a database table acts as a lock, only one instance runs | Small periodic jobs inside a service |
| **Spring Batch** | Chunks, restart after failure, job history in the database | Real batch processing: bookings, statements, data exchange |
| **Kubernetes `CronJob`** | The platform starts a container on a schedule, it runs and exits | Jobs that should run separately from the online service |

Banks and insurers process huge volumes at night – contract updates, premium collection, exchanges with mainframe systems. For that, a bare `@Scheduled` method is not enough: you need restartability and a record of what ran. That's what Spring Batch is for.

## Async methods

`@Async` runs a method on another thread; the caller continues immediately.

```java
@Configuration
@EnableAsync
class AsyncConfig {}

@Service
class StatementService {

    @Async
    public CompletableFuture<Statement> createStatement(String iban, YearMonth month) {
        Statement statement = renderPdf(iban, month);    // slow
        return CompletableFuture.completedFuture(statement);
    }
}
```

The caller gets a `CompletableFuture` and can combine several, wait with `join()`, or handle errors with `exceptionally`. With a `void` return type the caller can't see errors at all – they go to an `AsyncUncaughtExceptionHandler`, which only logs them by default.

Things to know:
- **Context doesn't travel.** The async method runs outside the caller's transaction and, by default, without the Spring Security context. If it needs a transaction, annotate it with `@Transactional` too – it gets its own.
- **Executor.** Spring Boot provides a thread pool for `@Async` (`spring.task.execution.pool.*`). With `spring.threads.virtual.enabled=true` (Spring Boot 3.2 and later) it uses virtual threads instead – as do Tomcat and the scheduler.
- **Not a reliable queue.** If the application stops, queued async work is lost. Work that must not get lost belongs in a message queue (Kafka, IBM MQ) or a database table.

## Caching

Some data is read constantly but changes rarely – tariff tables, product definitions, bank codes. Loading it from the database on every quote wastes time. Spring's cache abstraction stores method results by key:

```java
@Configuration
@EnableCaching
class CacheConfig {}

@Service
class TariffService {

    @Cacheable(cacheNames = "tariffs", key = "#code")
    public Tariff tariff(String code) {
        return repository.findByCode(code).orElseThrow();
    }

    @CachePut(cacheNames = "tariffs", key = "#result.code()")
    public Tariff update(TariffChange change) { … }

    @CacheEvict(cacheNames = "tariffs", allEntries = true)
    public void reloadAll() { … }
}
```

- `@Cacheable` – if the key is in the cache, return the cached value **without calling the method**; otherwise call it and store the result. Without `key`, all parameters form the key. `unless = "#result == null"` skips storing, `sync = true` lets only one thread load a missing entry.
- `@CachePut` – always call the method and store the new result.
- `@CacheEvict` – remove one entry, or all with `allEntries = true`.

The simulation shows a hit, a miss, the stale value you get when you forget to evict, and a time-to-live.

::tryit{core-cache}

## Providers, TTL and invalidation

Without a cache library, Spring Boot uses a simple `ConcurrentHashMap` – no expiry, no size limit. Fine for a demo, a memory leak in production. Add a real provider:

- **Caffeine** – a fast local cache in the JVM. Configure size and TTL, e.g. `spring.cache.caffeine.spec=maximumSize=1000,expireAfterWrite=10m`.
- **Redis** – a shared cache server. All instances see the same entries and evictions; `spring.cache.redis.time-to-live=10m`.

With a **local** cache and three instances, `@CacheEvict` only clears the cache of the instance that handled the update. The other two serve the old tariff until their TTL runs out. Either accept that delay consciously (a short TTL), or use a shared cache.

> [!WARNING]
> Never cache account balances, open claim amounts, limits or anything else that must be exact and current. A stale balance can approve a transfer that overdraws an account. Cache reference data; read money from the source of truth – inside the transaction.

Two more rules: return **immutable** objects (records) from cached methods – a local cache hands every caller the same instance, so one caller's change would corrupt it for all. And cache keys must contain everything the result depends on, including the tenant or the date for date-dependent tariffs.

Like transactions, caching and `@Async` work through proxies: calling a `@Cacheable` method from the same class never hits the cache, and nothing happens on `private` methods.
