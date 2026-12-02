---
title: Scopes, Lifecycle and Events
minutes: 10
summary: |-
  - The default **scope** is `singleton`: one instance per application context, shared by all threads. Keep singletons **stateless** – no per-request data in fields.
  - `prototype` creates a new instance on every lookup; `request` and `session` live as long as an HTTP request or session. To get a fresh prototype inside a singleton, inject `ObjectProvider<T>` and call `getObject()`.
  - `@PostConstruct` runs after injection, `@PreDestroy` before shutdown (not for prototypes). `@Lazy` delays creation until first use.
  - **Application events** decouple modules: publish with `ApplicationEventPublisher`, react with `@EventListener` – synchronously, in the same transaction.
  - `@TransactionalEventListener` (default phase `AFTER_COMMIT`) reacts only if the transaction commits – e.g. send the welcome letter only for a policy that really exists.
  - Use a direct call when the caller needs the result or the step is part of the business rule; use events for side effects other modules care about.

  ```java
  @TransactionalEventListener
  void on(PolicyIssued event) {
      letters.sendWelcomeLetter(event.policyNumber());
  }
  ```
quiz:
  - question: A singleton `QuoteService` stores the current customer in a field `private Customer current;` during a request. What is the problem?
    options:
      - Nothing, each request gets its own `QuoteService`
      - All requests share the one instance, so concurrent requests overwrite each other's customer
      - Singletons cannot have fields
      - Spring makes the field `null` after each request
    answer: 1
  - question: A `PolicyIssued` event is handled by a `@TransactionalEventListener` with the default phase. The transaction that published it rolls back. What happens?
    options:
      - The listener runs anyway
      - The listener does not run
      - The listener runs and the rollback is cancelled
      - The listener runs twice
    answer: 1
    explanation: The default phase is `AFTER_COMMIT`. The listener runs only if the transaction commits – no welcome letter for a policy that was never saved.
  - question: A singleton needs a new `ReportBuilder` (scope `prototype`) for each report. Which approach works?
    options:
      - Inject `ReportBuilder` into the constructor
      - Inject `ObjectProvider<ReportBuilder>` and call `getObject()` for each report
      - Annotate the singleton with `@Lazy`
      - Make the field `static`
    answer: 1
    explanation: A prototype injected into a constructor is created exactly once – together with the singleton. `ObjectProvider` asks the container again each time.
---

# Scopes, Lifecycle and Events

The previous lesson showed how the container creates beans. This one answers three follow-up questions: *how many* instances are there, *when* are they created and destroyed, and how can beans talk to each other without knowing each other?

## Bean scopes

A **scope** defines how long a bean instance lives and who shares it.

| Scope | Instances | Typical use |
|---|---|---|
| `singleton` (default) | One per application context | Services, repositories, controllers – almost everything |
| `prototype` | A new one for every injection or lookup | Stateful helpers, builders |
| `request` | One per HTTP request | Request-specific data, e.g. a correlation id |
| `session` | One per HTTP session | Rarely in REST APIs – they are stateless |

```java
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
class ReportBuilder { … }

@Component
@RequestScope
class RequestContext { … }
```

You can inject a `@RequestScope` bean into a singleton: Spring injects a **scoped proxy** that looks up the current request's instance on every call.

## Singletons must be stateless

One `PolicyService` instance serves every request – on many threads at the same time. So a singleton must not keep per-request data in fields:

```java
@Service
class QuoteService {
    private Customer current;   // ✗ shared by all threads – requests overwrite each other

    Quote quote(Customer customer) {
        current = customer;
        …
    }
}
```

Keep data in local variables and parameters, and dependencies in `final` fields. Fields that hold real shared state (a counter, a cache) must be thread-safe – `AtomicLong`, `ConcurrentHashMap` – or better, live somewhere built for it, like the database or a cache. In finance, a bug like the one above is not cosmetic: one customer sees another customer's quote.

## Prototype inside a singleton

A prototype injected into a singleton's constructor is created **once** – together with the singleton – and then reused forever. If you need a fresh instance each time, ask the container each time:

```java
@Service
class ReportService {
    private final ObjectProvider<ReportBuilder> builders;

    ReportService(ObjectProvider<ReportBuilder> builders) {
        this.builders = builders;
    }

    Report monthly(Month month) {
        ReportBuilder builder = builders.getObject();   // a new ReportBuilder every call
        return builder.forMonth(month).build();
    }
}
```

Often a plain `new ReportBuilder()` is simpler. Use a prototype bean only when the object itself needs injected dependencies.

## Lifecycle callbacks

Sometimes a bean must do work after its dependencies are injected – load a tariff table, warm a cache – or clean up at shutdown.

```java
@Component
class TariffTable {
    private final TariffRepository repository;
    private Map<String, BigDecimal> baseRates = Map.of();

    TariffTable(TariffRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    void load() {
        baseRates = repository.loadBaseRates();
    }

    @PreDestroy
    void close() {
        // release resources, flush buffers
    }
}
```

The order is: constructor → dependencies injected → `@PostConstruct` → bean in use → `@PreDestroy` when the context closes (for example on a graceful shutdown in Kubernetes). The annotations come from `jakarta.annotation`. For `@Bean` methods you can also write `@Bean(initMethod = "start", destroyMethod = "stop")`; a public `close()` or `shutdown()` method is detected automatically.

> [!WARNING]
> Spring does **not** call `@PreDestroy` on prototype beans – it hands them out and forgets them. Clean them up yourself.

**`@Lazy`** delays creation of a singleton until it's first used. That speeds up startup but moves errors from startup to the first request. Use it sparingly – failing fast is usually the better deal.

## Application events

When a policy is issued, several things should happen: accounting books the first premium, a welcome letter goes out, the broker gets a commission. If `PolicyService` calls all of them directly, it knows every module of the system. **Events** reverse that: the service announces what happened, and interested modules react.

```java
public record PolicyIssued(String policyNumber, String holder, BigDecimal premium) {}

@Service
class PolicyService {
    private final PolicyRepository policies;
    private final ApplicationEventPublisher events;

    PolicyService(PolicyRepository policies, ApplicationEventPublisher events) {
        this.policies = policies;
        this.events = events;
    }

    @Transactional
    public Policy issue(IssueRequest request) {
        Policy policy = policies.save(Policy.from(request));
        events.publishEvent(new PolicyIssued(policy.number(), policy.holder(), policy.premium()));
        return policy;
    }
}

@Component
class AccountingListener {
    @EventListener
    void on(PolicyIssued event) { … }
}
```

Any object can be an event – a record is ideal. A plain `@EventListener` runs **synchronously**, in the same thread and the same transaction as the publisher. If it throws, the exception reaches the publisher and the transaction rolls back. That's right for accounting, which must commit together with the policy.

## Only after the commit

A welcome letter is different. It must not go out for a policy whose transaction later rolls back. (Transactions – commit, rollback, `@Transactional` – are the topic of the persistence chapter right after this one; for now, a transaction is a group of database changes that is stored completely or not at all.) `@TransactionalEventListener` waits for the transaction outcome; its default phase is `AFTER_COMMIT`:

```java
@Component
class WelcomeLetterListener {
    @TransactionalEventListener   // phase = AFTER_COMMIT
    void on(PolicyIssued event) {
        letters.sendWelcomeLetter(event.policyNumber());
    }
}
```

Other phases are `BEFORE_COMMIT`, `AFTER_ROLLBACK` and `AFTER_COMPLETION`. If no transaction is active when the event is published, the listener doesn't run at all unless you set `fallbackExecution = true`. If an after-commit listener needs to write to the database itself, give it its own transaction with `@Transactional(propagation = Propagation.REQUIRES_NEW)` – the original one is already finished. The persistence lesson "Transactions" explains propagation.

The example simulates both kinds of listener. The second policy fails *after* the event was published: accounting has already reacted (in Spring, its changes would be rolled back with the transaction), but no letter is sent.

::tryit{core-event-bus}

> [!WARNING]
> After-commit listeners run in memory. If the application crashes right after the commit, the letter is lost. When a side effect must happen reliably, persist the event in the same transaction – the *transactional outbox* pattern. **Spring Modulith** offers this as its *event publication registry*, plus `@ApplicationModuleListener` for asynchronous after-commit listeners.

## Event or direct call?

Events are not free: the flow is harder to follow ("who reacts to this?"), and the publisher can't get a result back.

Use a **direct call** when the caller needs the answer (the premium, a fraud score) or when the step is part of the business rule – a claim must not be approved without the coverage check.

Use an **event** when other modules want to know that something happened and the publisher shouldn't care who they are – notifications, statistics, audit, follow-up processes in another module. Events also break the circular dependencies from the previous lesson.

Spring itself publishes events too, for example `ApplicationReadyEvent` once the application is up and `ContextClosedEvent` at shutdown.
