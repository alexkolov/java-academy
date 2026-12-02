---
title: Spring Data JPA Repositories
minutes: 9
summary: |-
  - Declare an interface extending `JpaRepository<Entity, IdType>` – Spring generates the implementation with `save`, `findById`, `findAll`, `deleteById`, `count` …
  - **Derived queries**: Spring builds the query from the method name – `findByLastNameAndCity(String, String)`.
  - For anything more complex use `@Query` with **JPQL** (queries on entities and fields, not tables) or `nativeQuery = true` for SQL.
  - `Pageable` and `Sort` for paging; return `Page<T>`; `Optional<T>` for "maybe one".
  - **Projections**: return records (DTOs) instead of entities for read-only views.

  ```java
  interface CustomerRepository extends JpaRepository<Customer, Long> {
      List<Customer> findByLastNameAndCity(String lastName, String city);
      Optional<Customer> findByEmail(String email);
  }
  ```
quiz:
  - question: What does Spring Data do with a repository method `findByCityOrderByLastNameAsc(String city)`?
    options: [Nothing – you have to implement it, It derives a query from the name – customers in a city sorted by last name, It throws an error because `Order` is a SQL keyword, It loads all customers and sorts them in Java]
    answer: 1
  - question: What does JPQL query?
    options: [Database tables and columns, Entities and their fields, JSON documents, Log files]
    answer: 1
    explanation: '`SELECT c FROM Customer c WHERE c.lastName = :name` uses the entity name and Java field names – Hibernate translates it into SQL for the actual database.'
  - question: Which return type fits a lookup by a unique email address that may find nothing?
    options: ['`Customer` (null if missing)', '`Optional<Customer>`', '`List<Customer>`', '`boolean`']
    answer: 1
exercise:
  example: ex-derived-query
  title: Derive a query from a method name
  task: |
    Build a tiny version of Spring Data's query derivation. Complete `QueryDerivation.toJpql(entity, methodName)`:

    - `toJpql("Customer", "findByLastNameAndCity")` → `SELECT c FROM Customer c WHERE c.lastName = ?1 AND c.city = ?2`
    - The alias is the first letter of the entity in lower case.
    - Properties are separated by `And` / `Or` – only where they start a new word (followed by an upper-case letter): `findByOrderDateOrBrand` has the properties `orderDate` and `brand`.
    - Parameters are numbered `?1`, `?2`, …; `And`/`Or` become `AND`/`OR`.
    - Names that don't start with `findBy` or have no property after it throw an `IllegalArgumentException`.

    Tip: a regular expression with a look-ahead, `(And|Or)(?=[A-Z])`, finds the connectors.
  checks:
    single: One property, e.g. `findByPolicyNumber`
    and-or: Several properties joined with `AND` / `OR`
    word-boundaries: '`Or`/`And` inside a property name (`OrderDate`, `Brand`) are not split'
    invalid: Invalid method names throw an `IllegalArgumentException`
---

# Spring Data JPA Repositories

With JPA alone you still write a lot of similar code: find by id, find all, save, delete, a few queries. **Spring Data JPA** removes it. You declare an interface; Spring creates the implementation at startup.

## A repository

```java
public interface PolicyRepository extends JpaRepository<Policy, Long> {
}
```

That's it. Inject it into a service and use it:

```java
@Service
public class PolicyService {
    private final PolicyRepository policies;

    public PolicyService(PolicyRepository policies) {
        this.policies = policies;
    }

    @Transactional
    public Policy create(String number, BigDecimal premium) {
        return policies.save(new Policy(number, premium, LocalDate.now()));
    }

    @Transactional
    public void cancel(long id) {
        Policy policy = policies.findById(id)
                .orElseThrow(() -> new PolicyNotFoundException(id));
        policy.cancel();          // dirty checking writes the change – no save() needed
    }
}
```

`JpaRepository` provides `save`, `saveAll`, `findById` (returns `Optional`), `findAll`, `existsById`, `count`, `deleteById` and more.

`JpaRepository` is the end of a small hierarchy. Pick the interface that fits – a narrower one documents what the repository is allowed to do:

| Interface | Adds |
|---|---|
| `Repository<T, ID>` | Nothing – a marker; you declare only the methods you need |
| `CrudRepository<T, ID>` / `ListCrudRepository` | `save`, `findById`, `findAll`, `count`, `delete…` (the `List…` variant returns `List` instead of `Iterable`) |
| `PagingAndSortingRepository<T, ID>` / `ListPagingAndSortingRepository` | `findAll(Sort)`, `findAll(Pageable)` |
| `JpaRepository<T, ID>` | Everything above plus JPA specifics: `flush`, `saveAndFlush`, batch deletes, `getReferenceById` |

For a read-only reference table (tariffs, currencies), extending `Repository` and declaring only `findAll` and `findById` makes sure nobody deletes rows by accident.

## Derived queries

Spring Data reads the **method name** and builds the query from it:

```java
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
    List<Customer> findByLastNameAndCity(String lastName, String city);
    List<Customer> findByBirthDateBefore(LocalDate date);
    List<Customer> findByLastNameStartingWithIgnoreCase(String prefix);
    List<Customer> findByCityOrderByLastNameAsc(String city);
    long countByCity(String city);
    boolean existsByEmail(String email);
}
```

Prefixes like `findBy`, `countBy`, `existsBy`, `deleteBy`, property names, connectors `And`/`Or` and keywords like `Before`, `Between`, `In`, `Like`, `StartingWith`, `IgnoreCase`, `OrderBy`. A typo in a property name fails at **startup**, not at runtime – a nice safety net. The exercise at the end builds a small version of this mechanism.

> [!TIP]
> Derived queries are great for one to three conditions. When a name gets longer than that (`findByLastNameAndCityAndStatusAndBirthDateBeforeOrderBy…`), switch to `@Query` – readable code beats clever method names.

## Queries with @Query and JPQL

**JPQL** looks like SQL but queries **entities and fields**, not tables and columns:

```java
@Query("""
        SELECT p FROM Policy p
        WHERE p.status = :status AND p.yearlyPremium > :minimum
        ORDER BY p.yearlyPremium DESC
        """)
List<Policy> findExpensive(PolicyStatus status, BigDecimal minimum);

@Query(value = "SELECT * FROM policy WHERE start_date >= CURRENT_DATE - 30", nativeQuery = true)
List<Policy> findStartedInLast30Days();
```

Named parameters (`:status`) match the method parameters. With `nativeQuery = true` you write real SQL for the specific database – useful for vendor features, but tied to that database. Modifying queries need `@Modifying` and a transaction.

## Paging and sorting

Never load a million contracts to show 20. Add a `Pageable` parameter:

```java
Page<Policy> findByStatus(PolicyStatus status, Pageable pageable);

Page<Policy> page = policies.findByStatus(PolicyStatus.ACTIVE,
        PageRequest.of(0, 20, Sort.by("startDate").descending()));
page.getContent();        // the 20 policies
page.getTotalElements();  // total count (an extra COUNT query)
```

## Projections: records for read-only views

For lists and reports you often need only a few columns. Load a **record** instead of the entity – less data, no dirty checking, no accidental changes:

```java
public record PolicySummary(String number, BigDecimal yearlyPremium) {}

@Query("SELECT new de.example.insurance.PolicySummary(p.number, p.yearlyPremium) FROM Policy p WHERE p.status = :status")
List<PolicySummary> findSummaries(PolicyStatus status);
```

Spring Data can also derive projections from interfaces or records whose component names match entity fields: `List<PolicySummary> findByStatus(PolicyStatus status)`.

## Practice: how derived queries work

Spring Data parses method names at startup. Your turn: turn a method name into a JPQL query.
