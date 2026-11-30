---
title: Schema Migrations and Testing
minutes: 8
summary: |-
  - Manage the database schema with **versioned migration scripts** in Git – **Flyway** (most common) or Liquibase.
  - Flyway runs `src/main/resources/db/migration/V1__create_customer.sql`, `V2__…` in order at startup and records them in `flyway_schema_history`.
  - Never change an applied migration – add a new one. In production Hibernate only validates: `spring.jpa.hibernate.ddl-auto=validate`.
  - Test repositories with `@DataJpaTest` against the **real database type** using **Testcontainers** – not against an in-memory H2.
  - Test business logic in services with plain unit tests and the repository mocked or faked.
quiz:
  - question: A migration `V3__add_iban.sql` has already run in production and contains a typo. What do you do?
    options: [Edit `V3__add_iban.sql` and redeploy, Add a new migration `V4__fix_iban.sql`, Delete the `flyway_schema_history` table, Set `ddl-auto=create`]
    answer: 1
    explanation: Flyway checksums applied scripts. Editing one makes the next startup fail – and other environments would end up with different schemas. Always fix forward with a new version.
  - question: Which `ddl-auto` setting is appropriate in production when Flyway manages the schema?
    options: ['`create`', '`update`', '`validate`', '`create-drop`']
    answer: 2
  - question: Why do many teams test repositories with Testcontainers instead of H2?
    options: [H2 is not free, The tests run against the same database type as production – same SQL dialect and behaviour, Testcontainers makes tests run without Docker, H2 does not support Java 25]
    answer: 1
---

# Schema Migrations and Testing

Your entities change with every release: a new column, a renamed table, an index for a slow query. The database schema in test, staging and production must follow – reliably and in the same order everywhere.

## Why not let Hibernate do it?

`spring.jpa.hibernate.ddl-auto=update` lets Hibernate alter tables to match your entities. It's tempting, but not for real systems: it can't rename columns or migrate data, it never drops anything, and what it does is invisible and not reviewable. In a bank, an untraceable schema change won't pass an audit.

Instead, schema changes are written as **versioned SQL scripts**, stored in Git, reviewed like code, and applied automatically.

## Flyway

**Flyway** is the most widely used migration tool in Spring Boot projects (Liquibase, with XML/YAML changelogs, is the main alternative). Add it:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-flyway</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-database-postgresql</artifactId>
</dependency>
```

Put the scripts in `src/main/resources/db/migration`, named `V<version>__<description>.sql`:

```sql
-- V1__create_customer_and_policy.sql
CREATE TABLE customer (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    last_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(200) NOT NULL UNIQUE
);

CREATE TABLE policy (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    policy_number   VARCHAR(20)   NOT NULL UNIQUE,
    customer_id     BIGINT        NOT NULL REFERENCES customer (id),
    status          VARCHAR(20)   NOT NULL,
    yearly_premium  NUMERIC(12,2) NOT NULL,
    version         BIGINT        NOT NULL DEFAULT 0
);

CREATE INDEX idx_policy_customer ON policy (customer_id);
```

```sql
-- V2__add_policy_start_date.sql
ALTER TABLE policy ADD COLUMN start_date DATE;
UPDATE policy SET start_date = CURRENT_DATE WHERE start_date IS NULL;
ALTER TABLE policy ALTER COLUMN start_date SET NOT NULL;
```

At startup, Flyway checks the table `flyway_schema_history`, runs all scripts that haven't been applied yet – in version order – and records each one with a checksum. Then Hibernate starts and checks that the entities match:

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate
```

> [!WARNING]
> **Never edit a migration that has already run** anywhere outside your laptop. Flyway detects the changed checksum and refuses to start; worse, environments drift apart. Fix mistakes with a new migration.

For zero-downtime deployments, design changes to be compatible with the old *and* the new application version for a while: add a column first, deploy, migrate data, and remove the old column in a later release (*expand and contract*).

## Testing the persistence layer

**Repository tests** check queries and mappings against a real database. `@DataJpaTest` starts only the JPA part of the application (entities, repositories, Flyway) and rolls back after each test. **Testcontainers** starts the database in Docker:

```java
@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PolicyRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    PolicyRepository policies;

    @Test
    void findsExpensiveActivePolicies() {
        policies.save(new Policy("KFZ-1", new BigDecimal("900.00"), LocalDate.now()));
        policies.save(new Policy("KFZ-2", new BigDecimal("300.00"), LocalDate.now()));

        var result = policies.findExpensive(PolicyStatus.ACTIVE, new BigDecimal("500"));

        assertEquals(List.of("KFZ-1"), result.stream().map(Policy::getNumber).toList());
    }
}
```

`@ServiceConnection` passes the container's URL and credentials to Spring automatically. The tests run against the same database type and the same Flyway scripts as production – so a query that works in the test also works in production. In-memory databases like H2 are faster to start, but their SQL dialect differs, and native queries or Oracle/PostgreSQL features behave differently.

**Service tests** don't need a database at all: test the business logic with plain JUnit and pass a mocked (Mockito) or hand-written fake repository through the constructor – one of the payoffs of constructor injection.

> [!NOTE]
> Exact package names of Spring Boot's test annotations changed between Boot 3 and Boot 4 (the auto-configuration was split into modules). Let your IDE add the imports, or check the Spring Boot reference documentation for your version.
