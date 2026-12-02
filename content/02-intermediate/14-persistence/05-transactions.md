---
title: Transactions
minutes: 9
summary: |-
  - A **transaction** is a unit of work that is **ACID**: atomic, consistent, isolated, durable – all changes are committed or none.
  - In Spring, put `@Transactional` on **service** methods; Spring starts the transaction before the method and commits or rolls back after it.
  - By default, Spring rolls back on **unchecked** exceptions (`RuntimeException`, `Error`) only – not on checked ones (use `rollbackFor`).
  - `@Transactional(readOnly = true)` for read-only methods; propagation `REQUIRED` (default) joins an existing transaction.
  - Pitfall: `@Transactional` works through a proxy – calling the method from **the same class** bypasses it.
  - Concurrency: isolation levels, optimistic locking with `@Version`, pessimistic locks for hot rows.
quiz:
  - question: A `@Transactional` method throws a checked `IOException`. What does Spring do by default?
    options: [It rolls back, It commits, It retries the method, It closes the database]
    answer: 1
    explanation: Only `RuntimeException` and `Error` trigger a rollback by default. Use `@Transactional(rollbackFor = Exception.class)` or wrap checked exceptions in unchecked ones.
  - question: Method `a()` (not transactional) calls `this.b()`, which is annotated with `@Transactional`. What happens?
    options: [b runs in a new transaction, b runs without a transaction because the call bypasses the Spring proxy, Spring throws an exception at startup, The transaction covers both methods]
    answer: 1
  - question: Which letter of ACID guarantees that a transfer is never half done?
    options: [A – atomicity, C – consistency, I – isolation, D – durability]
    answer: 0
---

# Transactions

In banking and insurance, consistency is not optional. A payment that is debited but not credited, a claim that is approved but never booked – these are serious incidents, sometimes with regulatory consequences. **Transactions** are the tool that prevents them.

## ACID

A database transaction groups several changes into one unit with four guarantees:

| Property | Meaning |
|---|---|
| **Atomicity** | All changes or none – a failure undoes everything (*rollback*) |
| **Consistency** | Constraints (foreign keys, `NOT NULL`, checks) hold before and after |
| **Isolation** | Concurrent transactions don't see each other's half-finished changes |
| **Durability** | Once committed, the data survives a crash |

The example from the Basics lesson *Spring Framework › The Persistence Layer in Brief* shows atomicity – without a transaction money disappears, with one the state is restored:

::tryit{transaction-demo}

## @Transactional

Recap from the Basics lesson *Designing Services*: the service method `TransferService.transfer` is annotated with `@Transactional`, so `withdraw`, `deposit` and the saved booking are stored together or not at all. In JDBC you'd call `connection.setAutoCommit(false)`, `commit()` and `rollback()` yourself; in Spring you only declare it.

Spring wraps the service in a **proxy**. When another bean calls `transfer`, the proxy starts a transaction, calls your method, and commits when it returns normally – or rolls back when an exception escapes. All repositories used inside share the same transaction and persistence context.

Put `@Transactional` on the **service layer**: a service method is one business operation, and that's the natural unit of work. Repositories are transactional themselves, but calling two repositories without a service-level transaction gives you two separate transactions.

## Rollback rules

> [!WARNING]
> By default Spring rolls back only for **unchecked exceptions** (`RuntimeException` and `Error`). A checked exception – e.g. `IOException` – leaves the method, and the transaction is **committed** anyway.

Either use unchecked exceptions for business errors (the usual style in Spring), or say what should roll back:

```java
@Transactional(rollbackFor = Exception.class)
public void importContracts(Path file) throws IOException { … }
```

Catching an exception inside the method and not rethrowing it also means: commit.

## Read-only, propagation and isolation

```java
@Transactional(readOnly = true)
public List<PolicySummary> findActive() { … }
```

`readOnly = true` lets Hibernate skip dirty checking and some databases optimize; use it for query methods.

**Propagation** decides what happens when a transactional method calls another one. The default, `REQUIRED`, joins the existing transaction – usually what you want. `REQUIRES_NEW` suspends the current one and starts a separate transaction, e.g. for an audit log entry that must be stored even if the business operation rolls back.

**Isolation** controls what concurrent transactions see. Most databases default to `READ COMMITTED`, which prevents reading uncommitted data but allows another transaction to change a row between two of your reads. For typical business updates, combine it with **optimistic locking** (`@Version`, see the entities lesson). For "hot" rows such as an account balance under heavy concurrent load, a **pessimistic lock** (`SELECT … FOR UPDATE`) is an option:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<Account> findByIban(String iban);
```

## The self-invocation pitfall

Transactions are added by a proxy, so a call to `this.process(id)` from another method of the same class bypasses it – and runs without a transaction; `private` methods are never transactional either. The lesson *Spring Core › AOP and Proxies* explains why and shows the fixes: annotate the calling method, or move the method into a separate bean.

## Transactions and the outside world

A rollback undoes database changes – not an email that was sent, a message put on Kafka or a call to another service. Keep such side effects out of the transaction, or send them only after commit (e.g. with `@TransactionalEventListener`, or the *transactional outbox* pattern: write the message to a table in the same transaction and publish it from there).
