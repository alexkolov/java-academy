---
title: The Persistence Layer in Brief
minutes: 7
summary: |-
  - **Persistence** = storing data so it survives a restart – in business software almost always a **relational database** (Oracle, DB2, PostgreSQL) queried with SQL.
  - Three levels in Java: **JDBC** (send SQL yourself), **JPA/Hibernate** (map classes to tables), **Spring Data JPA** (repositories from interfaces).
  - The most common combination today: **Spring Data JPA with Hibernate**.
  - An **entity** is a class mapped to a table; a **repository** loads and saves entities.
  - A **transaction** groups changes: all succeed (commit) or none (rollback) – essential for money.

  ```java
  public interface PolicyRepository extends JpaRepository<Policy, Long> {
      List<Policy> findByCustomerLastName(String lastName);
  }
  ```
quiz:
  - question: Which combination is used most often for persistence in Spring Boot applications?
    options: [Plain files with `Files.writeString`, Spring Data JPA with Hibernate, Java serialization, An in-memory `ArrayList`]
    answer: 1
  - question: A transfer debits one account but fails before crediting the other. What does a transaction guarantee?
    options: [The debit stays and the credit is retried later, Both changes are undone – as if nothing had happened, The database shuts down, Only the credit is saved]
    answer: 1
  - question: What is an entity in JPA?
    options: [A database server, A Java class whose objects are stored as rows of a table, A SQL statement, A Maven plugin]
    answer: 1
---

# The Persistence Layer in Brief

Contracts, customers, accounts, bookings – business data must survive a restart and be shared by many users at once. That's the job of the **persistence layer**, the lowest layer of the architecture you saw two lessons ago. This lesson is only an overview; the Intermediate level has a whole chapter on it.

## Relational databases

In banks and insurers, data lives almost always in **relational databases**: tables with rows and columns, queried with **SQL**. Typical products: **Oracle**, **IBM Db2** (often on the mainframe), **PostgreSQL** and Microsoft SQL Server.

```sql
SELECT number, premium FROM policy WHERE customer_id = 42;
```

## Three ways to talk to the database

| Level | How it works | You write |
|---|---|---|
| **JDBC** | The JDK's low-level API: open a connection, send SQL, read the result row by row | SQL and the mapping between rows and objects |
| **JPA** with **Hibernate** | *Object-relational mapping* (ORM): annotated classes are mapped to tables; Hibernate generates the SQL | Entity classes, queries only when needed |
| **Spring Data JPA** | On top of JPA: you declare a repository *interface*, Spring implements it | Almost only method names |

The most common choice in Spring Boot projects is **Spring Data JPA with Hibernate** – and that's what the Intermediate level uses. JDBC stays important to understand, because every other level is built on it. When you do want to write the SQL yourself, you rarely use raw JDBC in a Spring application: Spring's `JdbcClient` (or the older `JdbcTemplate`) opens and closes the connection for you and maps rows to objects – a common choice for reporting queries and batch jobs.

## Entities and repositories

An **entity** is a class whose objects are stored as rows of a table:

```java
@Entity
public class Policy {
    @Id
    @GeneratedValue
    private Long id;

    private String number;
    private BigDecimal yearlyPremium;   // money: BigDecimal, never double
}
```

A **repository** loads and saves entities. With Spring Data you write only the interface – Spring generates the implementation, even the query from the method name:

```java
public interface PolicyRepository extends JpaRepository<Policy, Long> {
    List<Policy> findByNumber(String number);   // → SELECT … WHERE number = ?
}
```

You get `save`, `findById`, `findAll` and `deleteById` for free.

## Transactions: all or nothing

A money transfer changes two accounts. If the program fails between the two changes, money disappears – unless both changes run in one **transaction**: either everything is saved (*commit*) or nothing (*rollback*). Run the example and set `blocked` to `false` to see a successful transfer:

::tryit{transaction-demo}

In Spring you don't write this rollback logic yourself. You put `@Transactional` on a service method, and Spring starts a database transaction before it and commits or rolls back after it:

```java
@Transactional
public void transfer(String fromIban, String toIban, BigDecimal amount) { … }
```

> [!NOTE]
> That's all you need for now. In the Intermediate chapter *Persistence with JPA and Spring Data* you'll learn JDBC, entities, relationships, queries, transactions and database migrations in depth.
