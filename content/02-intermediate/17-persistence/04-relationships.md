---
title: Relationships and Fetching
minutes: 9
summary: |-
  - `@ManyToOne` (many policies → one customer) is the most common relationship; it owns the foreign key column (`@JoinColumn`).
  - `@OneToMany(mappedBy = "…")` is the inverse side – keep both sides consistent with helper methods.
  - Make relationships **`LAZY`**: `@ManyToOne(fetch = FetchType.LAZY)`; collections are lazy by default.
  - The **N+1 problem**: loading N entities and then touching a lazy relation of each runs N extra queries. Fix it with `JOIN FETCH` or `@EntityGraph`.
  - Lazy loading outside a transaction throws `LazyInitializationException` – load what you need inside the service method.
  - `cascade` and `orphanRemoval` only for true parent-child relations (an order and its lines).
quiz:
  - question: Which side of a bidirectional `Customer`–`Policy` relationship owns the foreign key?
    options: [The `@OneToMany` side in `Customer`, The `@ManyToOne` side in `Policy`, Both sides equally, Neither – JPA creates a join table]
    answer: 1
    explanation: The table `policy` has the column `customer_id`, so `Policy.customer` (`@ManyToOne`) is the owning side. The `@OneToMany(mappedBy = "customer")` side only mirrors it.
  - question: You load 100 policies and print each policy's customer name. Hibernate sends 101 queries. What is this called?
    options: [A deadlock, The N+1 select problem, Optimistic locking, A cartesian product]
    answer: 1
  - question: When do you get a `LazyInitializationException`?
    options: [When a lazy relation is accessed after the transaction and persistence context have ended, When the database is down, When an entity has no `@Id`, When you use `FetchType.EAGER`]
    answer: 0
---

# Relationships and Fetching

Business data is connected: a customer has policies, a policy has claims, a claim has payments. JPA maps these foreign-key relationships to object references – which is convenient, but also the source of the most common performance problems.

## @ManyToOne and @OneToMany

```java
@Entity
public class Policy {
    @Id @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;
    // …
}

@Entity
public class Customer {
    @Id @GeneratedValue
    private Long id;

    @OneToMany(mappedBy = "customer")
    private List<Policy> policies = new ArrayList<>();

    public void addPolicy(Policy policy) {      // keep both sides in sync
        policies.add(policy);
        policy.setCustomer(this);
    }
}
```

In the database there is only one foreign key: `policy.customer_id`. The side that maps it – `@ManyToOne` in `Policy` – is the **owning side**; only changes there are written. `@OneToMany(mappedBy = "customer")` is the **inverse side**, a convenient view. A helper method like `addPolicy` keeps both object sides consistent.

> [!TIP]
> Start with unidirectional `@ManyToOne` only and add the `@OneToMany` side when you really need to navigate that way. Avoid `@ManyToMany` for business data – model the link as its own entity (e.g. `PolicyCoverage`), because it almost always needs extra fields later.

## Lazy and eager loading

When Hibernate loads a policy, should it load the customer too? That's the **fetch type**:

- **`LAZY`**: load the customer only when the code first touches it. Hibernate puts a proxy in the field.
- **`EAGER`**: always load it immediately.

Defaults: `@ManyToOne` and `@OneToOne` are `EAGER`, collections (`@OneToMany`, `@ManyToMany`) are `LAZY`. Best practice: **make everything lazy** and load what each use case needs explicitly. Eager relations load data you often don't need, and they're hard to switch off per query.

## The N+1 problem

Lazy loading has a trap. This innocent loop:

```java
for (Policy policy : policyRepository.findAll()) {               // 1 query
    System.out.println(policy.getCustomer().getName());           // +1 query per policy!
}
```

…sends one query for the policies and then one more per policy for its customer – **N+1 queries**. With 10 rows nobody notices; with 10,000 the page takes seconds. This simulation counts the queries:

::tryit{n-plus-one}

The fix is to load the relation **in the same query** with a fetch join:

```java
@Query("SELECT p FROM Policy p JOIN FETCH p.customer WHERE p.status = :status")
List<Policy> findWithCustomer(PolicyStatus status);

// or declaratively on a derived query:
@EntityGraph(attributePaths = "customer")
List<Policy> findByStatus(PolicyStatus status);
```

> [!TIP]
> Make N+1 problems visible during development: `spring.jpa.show-sql=true` (or the logger `org.hibernate.SQL` at `DEBUG`) prints every statement. If you see the same `SELECT` repeated in a loop, you found one.

## LazyInitializationException

A lazy proxy can only be loaded while its persistence context is open – usually during the transaction. Access it after the service method has returned (e.g. in the controller or when rendering JSON) and you get a `LazyInitializationException`.

The right fixes:

1. Load what you need **inside** the transactional service method (fetch join, `@EntityGraph`).
2. Return **DTOs/records** from the service instead of entities, so nothing lazy leaves the transaction.

> [!WARNING]
> Spring Boot enables "Open Session in View" by default, which keeps the persistence context open until the HTTP response is written. It hides `LazyInitializationException`s but causes uncontrolled queries in the web layer. Many teams set `spring.jpa.open-in-view=false` and follow the rules above.

## Cascades and orphan removal

`cascade = CascadeType.ALL` passes operations (save, delete) from a parent to its children; `orphanRemoval = true` deletes children removed from the collection. Use them only for real **parent-child** relationships where the child cannot exist alone – an invoice and its lines, a claim and its documents:

```java
@OneToMany(mappedBy = "claim", cascade = CascadeType.ALL, orphanRemoval = true)
private List<ClaimDocument> documents = new ArrayList<>();
```

Never cascade from a child to an independent entity (from `Policy` to `Customer`): deleting a policy would delete the customer.
