---
title: JDBC – the Foundation
minutes: 8
summary: |-
  - **JDBC** is the JDK's API for relational databases: `DataSource`/`Connection` → `PreparedStatement` → `ResultSet`. Every higher layer (Hibernate, Spring Data) is built on it.
  - Always use `PreparedStatement` with `?` placeholders – string concatenation opens the door to **SQL injection**.
  - Close resources with try-with-resources; in applications, connections come from a **connection pool** (HikariCP in Spring Boot).
  - Map rows to objects yourself – records are a good fit.
  - In Spring, `JdbcClient` removes the boilerplate; JPA removes most of the SQL.

  ```java
  try (var ps = connection.prepareStatement("SELECT id, name FROM customer WHERE city = ?")) {
      ps.setString(1, city);
      try (var rs = ps.executeQuery()) {
          while (rs.next()) customers.add(new Customer(rs.getLong("id"), rs.getString("name")));
      }
  }
  ```
quiz:
  - question: How do you prevent SQL injection with JDBC?
    options: [By escaping quotes in the input yourself, By using a `PreparedStatement` with `?` placeholders and `setString` etc., By using upper-case SQL keywords, By catching `SQLException`]
    answer: 1
  - question: Why do applications use a connection pool?
    options: [Opening a database connection is slow – a pool reuses a few open connections, A pool makes SQL queries shorter, The JDBC API requires it, It encrypts the connection]
    answer: 0
  - question: What does `rs.next()` return when the `ResultSet` has no more rows?
    options: ['`null`', '`false`', 'It throws an exception', '`0`']
    answer: 1
---

# JDBC – the Foundation

Before you let Hibernate and Spring Data write SQL for you, you should know what they do underneath. **JDBC** (*Java Database Connectivity*) is the JDK's standard API for relational databases. Each database vendor supplies a **driver** (a JAR) that implements it – e.g. `org.postgresql:postgresql` or `com.oracle.database.jdbc:ojdbc11`.

## Querying with JDBC

A complete query: get a connection, prepare a statement, set the parameters, read the result.

```java
record Customer(long id, String name, String city) {}

List<Customer> findByCity(DataSource dataSource, String city) throws SQLException {
    String sql = "SELECT id, name, city FROM customer WHERE city = ? ORDER BY name";
    try (Connection connection = dataSource.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setString(1, city);                     // parameter 1 = first "?"
        try (ResultSet rows = statement.executeQuery()) {
            List<Customer> result = new ArrayList<>();
            while (rows.next()) {                         // false when no row is left
                result.add(new Customer(rows.getLong("id"), rows.getString("name"), rows.getString("city")));
            }
            return result;
        }
    }
}
```

Changes use `executeUpdate`, which returns the number of affected rows:

```java
try (Connection connection = dataSource.getConnection();
     PreparedStatement statement = connection.prepareStatement(
             "UPDATE policy SET yearly_premium = ? WHERE number = ?")) {
    statement.setBigDecimal(1, new BigDecimal("412.50"));
    statement.setString(2, "KFZ-1001");
    int updated = statement.executeUpdate();
}
```

The key types: `DataSource` hands out connections, `Connection` is one session with the database, `PreparedStatement` is a precompiled SQL statement, and `ResultSet` is a cursor over the result rows. All of them must be closed – try-with-resources does this even when an exception is thrown.

## SQL injection

Never build SQL by concatenating user input. If the input contains SQL, it becomes part of your statement:

::tryit{sql-injection}

**SQL injection** has been among the most common security vulnerabilities for decades – and in a bank it means data theft or manipulated accounts. With `?` placeholders, the driver sends SQL and values separately, and the database never interprets a value as code. Use placeholders for every value – no exceptions.

> [!WARNING]
> Placeholders work only for *values*, not for table or column names. If a column name comes from user input (e.g. a sort parameter), check it against a fixed list of allowed names.

## Connection pools

Opening a database connection takes time (network, login, TLS). Applications therefore use a **connection pool**: a few connections are opened once and lent out for each request. Spring Boot configures **HikariCP** automatically when you set the URL:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/insurance
    username: insurance
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 10
```

Your code always asks the `DataSource` for a connection and "closes" it – which returns it to the pool.

## Less boilerplate with Spring

Plain JDBC is verbose: resource handling, `SQLException` everywhere, mapping each column. Spring's `JdbcClient` keeps the SQL but removes the rest:

```java
List<Customer> customers = jdbcClient
        .sql("SELECT id, name, city FROM customer WHERE city = :city")
        .param("city", city)
        .query(Customer.class)     // maps columns to the record's components
        .list();
```

For reports, bulk operations and performance-critical queries, `JdbcClient` (or Spring Data JDBC) is a good choice. For typical business objects with relationships, most projects use **JPA** – the topic of the next lesson.
