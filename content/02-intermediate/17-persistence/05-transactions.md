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

The example from the Basics chapter shows atomicity – without a transaction money disappears, with one the state is restored:

::tryit{transaction-demo}

## @Transactional

In JDBC you'd call `connection.setAutoCommit(false)`, `commit()` and `rollback()` yourself. In Spring you declare it:

```java
@Service
public class TransferService {
    private final AccountRepository accounts;
    private final BookingRepository bookings;

    public TransferService(AccountRepository accounts, BookingRepository bookings) {
        this.accounts = accounts;
        this.bookings = bookings;
    }

    @Transactional
    public void transfer(String fromIban, String toIban, BigDecimal amount) {
        Account from = accounts.findByIban(fromIban).orElseThrow();
        Account to = accounts.findByIban(toIban).orElseThrow();
        from.debit(amount);                  // throws InsufficientFundsException (unchecked)
        to.credit(amount);
        bookings.save(new Booking(fromIban, toIban, amount));
    }   // commit here – or rollback if an exception left the method
}
```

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

`readOnly = true` lets Hibernate skip dirty checking and some databases optimise; use it for query methods.

**Propagation** decides what happens when a transactional method calls another one. The default, `REQUIRED`, joins the existing transaction – usually what you want. `REQUIRES_NEW` suspends the current one and starts a separate transaction, e.g. for an audit log entry that must be stored even if the business operation rolls back.

**Isolation** controls what concurrent transactions see. Most databases default to `READ COMMITTED`, which prevents reading uncommitted data but allows another transaction to change a row between two of your reads. For typical business updates, combine it with **optimistic locking** (`@Version`, see the entities lesson). For "hot" rows such as an account balance under heavy concurrent load, a **pessimistic lock** (`SELECT … FOR UPDATE`) is an option:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<Account> findByIban(String iban);
```

## The self-invocation pitfall

Because transactions are added by a proxy *around* the bean, they only apply to calls that go **through** the proxy:

```java
@Service
public class ClaimService {
    public void processAll(List<Long> ids) {
        ids.forEach(this::process);       // calls the method directly – no proxy, no transaction!
    }

    @Transactional
    public void process(long id) { … }
}
```

Fixes: put `@Transactional` on the calling method, or move `process` into a separate bean. The same applies to other proxy-based annotations such as `@Cacheable` and `@Async`. Also, `@Transactional` has no effect on `private` methods.

## Transactions and the outside world

A rollback undoes database changes – not an email that was sent, a message put on Kafka or a call to another service. Keep such side effects out of the transaction, or send them only after commit (e.g. with `@TransactionalEventListener`, or the *transactional outbox* pattern: write the message to a table in the same transaction and publish it from there).
