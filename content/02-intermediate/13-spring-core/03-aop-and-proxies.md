---
title: AOP and Proxies
minutes: 10
summary: |-
  - **Cross-cutting concerns** – transactions, security, caching, audit, timing – apply to many classes. **AOP** puts them in one place (an **aspect**) instead of copying them into every method.
  - Spring implements AOP with **proxies**: the bean other beans receive is a wrapper that runs the extra code and then calls your object. JDK dynamic proxies implement interfaces; CGLIB proxies are generated subclasses (Spring Boot's default).
  - `@Transactional`, `@Cacheable`, `@Async`, `@PreAuthorize` and `@Retryable` all work this way.
  - Pitfalls: **self-invocation** (`this.method()`) bypasses the proxy; `private`, `final` and `static` methods can't be intercepted.
  - Write your own aspect with `@Aspect` + `@Around`, choose methods with pointcuts like `execution(* de.example..*Service.*(..))` or `@annotation(Audited)`.

  ```java
  @Around("@annotation(audited)")
  Object audit(ProceedingJoinPoint call, Audited audited) throws Throwable {
      Object result = call.proceed();
      auditLog.record(audited.action(), call.getArgs());
      return result;
  }
  ```
quiz:
  - question: '`ClaimService.approveAll()` loops over claims and calls `this.approve(claim)`, which is annotated with `@Transactional(propagation = REQUIRES_NEW)`. What happens?'
    options:
      - Each claim gets its own new transaction
      - '`approve` runs without its own transaction – the call does not go through the proxy'
      - Spring throws an exception at startup
      - The annotation is moved to `approveAll` automatically
    answer: 1
  - question: Which kind of method can a Spring AOP proxy intercept?
    options:
      - A `private` method
      - A `public` method called by another bean
      - A `final` method of a class proxied with CGLIB
      - A `static` method
    answer: 1
  - question: In an `@Around` advice, what does `joinPoint.proceed()` do?
    options:
      - It skips the original method
      - It calls the original method (or the next advice) and returns its result
      - It commits the transaction
      - It retries the method on failure
    answer: 1
    explanation: Code before `proceed()` runs before the method, code after it runs afterwards. If you forget to call it, the real method never runs.
  - question: Why does a CGLIB proxy work for a class without an interface?
    options:
      - It edits the bytecode of the original class
      - It generates a subclass at runtime that overrides the methods
      - It copies the source code
      - It uses `java.lang.reflect.Proxy`
    answer: 1
exercise:
  example: ex-core-audit-proxy
  title: An audit proxy for accounts
  task: |
    Banks must be able to show who did what with an account. Instead of adding log lines to every method, you write the audit once – as a proxy, just like Spring does for aspects.

    Implement `AuditProxy.audited(type, target, log)` in `AuditProxy.java`:

    - Return a JDK dynamic proxy (`Proxy.newProxyInstance`) that implements `type` and delegates every call to `target`.
    - After each call, add one entry to `log`: `describe(method, args)` followed by ` -> ` and the result, e.g. `balance(DE01) -> 500.00`. Void methods end with `-> ok`.
    - If the target throws, `method.invoke` wraps the exception in an `InvocationTargetException`. Add `... -> failed: <message>` and rethrow the **original** exception (`e.getCause()`), so callers still see an `IllegalStateException`.

    Don't touch `InMemoryAccountService`. Notice that `transfer` calls `balance` internally – those self-invocations never show up in the log.
  checks:
    is-proxy: '`audited` returns a proxy, not the target itself'
    delegates: Calls reach the real service and return its results
    logs-calls: One log entry per call, void methods end with `-> ok`
    logs-failures: Failures are logged and the original exception is rethrown
---

# AOP and Proxies

Some requirements show up in nearly every service method: run in a transaction, check the caller's role, write an audit entry, measure the duration. If you write that code by hand into each method, business logic drowns in boilerplate – and the one method where someone forgot the audit is the one the auditor asks about. Spring's answer is **aspect-oriented programming (AOP)**, and the mechanism behind it is the **proxy**. You have already met proxies in the lesson *Transactions*; this lesson shows how they work and how to write your own aspect.

## Cross-cutting concerns

A **cross-cutting concern** is a requirement that cuts across many classes instead of belonging to one. AOP describes them with a few terms:

| Term | Meaning | Example |
|---|---|---|
| **Aspect** | A module that implements one cross-cutting concern | `AuditAspect` |
| **Advice** | The code that runs, and when: before, after or around a method | "write an audit entry after the method returns" |
| **Join point** | A point where advice can run – in Spring, always a method call | `AccountService.transfer(...)` |
| **Pointcut** | An expression that selects join points | "all public methods of classes ending in `Service`" |

## How a proxy works

When the container creates a bean that needs advice, it doesn't hand out your object. It creates a **proxy** – an object of the same type that wraps yours – and injects the proxy everywhere. A call then goes *caller → proxy → advice → your method → advice → caller*.

Java has proxies built in: `java.lang.reflect.Proxy` creates, at runtime, an object that implements given interfaces and routes every call to an `InvocationHandler`. The example wraps a `QuoteService` with an audit handler.

::tryit{core-proxy-audit}

Look at the output for `renew`: only `renew` is audited, not the `quote` call inside it. The proxy sits *outside* the object. When `renew` calls `quote`, it calls it on `this` – the real object – and the proxy never sees it.

Spring uses two kinds of proxies:

- **JDK dynamic proxies** – like the example. They only work through interfaces.
- **CGLIB proxies** – a subclass of your class generated at runtime, whose overridden methods run the advice and then call `super`. They work without interfaces. Spring Boot uses CGLIB by default (`spring.aop.proxy-target-class=true`), even when the bean has an interface.

In the debugger you recognize CGLIB proxies by class names like `PolicyService$$SpringCGLIB$$0`.

## Proxies everywhere

Many Spring features you use daily are proxy-based advice:

| Annotation | What the proxy does around your method |
|---|---|
| `@Transactional` | Begin, commit or roll back a transaction |
| `@Cacheable` | Return a cached result instead of calling the method |
| `@Async` | Run the method on another thread |
| `@PreAuthorize` | Check the caller's permissions first (Spring Security method security) |
| `@Retryable` | Call the method again on failure (built into Spring Framework 7; Spring Retry before) |

That's why they all share the same pitfalls.

## Pitfalls

**Self-invocation.** A call to `this.someMethod()` doesn't go through the proxy, so the annotation on `someMethod` is ignored:

```java
@Service
public class ClaimService {

    public void approveAll(List<Claim> claims) {
        claims.forEach(this::approve);   // ✗ no proxy – no new transaction per claim
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void approve(Claim claim) { … }
}
```

Fix it by moving `approve` into a separate bean (usually the cleanest design), or by putting the annotation on the outer method if that's what you actually want.

**Methods the proxy can't override.** `private` and `static` methods are never intercepted. A CGLIB proxy can't override `final` methods, and a `final` class can't be proxied at all – startup fails. Make proxied methods `public` (Spring Framework 6 and later also handle `protected` and package-private methods of CGLIB proxies, but `public` is the safe convention).

**Calls before the proxy exists.** Inside the constructor or `@PostConstruct`, you work on the raw object. Transactions or caching don't apply there.

> [!TIP]
> If an annotation "does nothing", check three things: Is the method called from another bean? Is it `public` and not `final`? Is the feature enabled (for example `@EnableCaching`, `@EnableAsync`)?

## Writing an aspect

For your own concerns you write an aspect with AspectJ annotations; Spring applies it with the same proxy mechanism. You need the AspectJ starter – `spring-boot-starter-aspectj` in Spring Boot 4 (called `spring-boot-starter-aop` in Spring Boot 3).

A common case in finance: an audit trail for business operations, with the duration for monitoring. First a marker annotation:

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Audited {
    String action();
}
```

Then the aspect:

```java
@Aspect
@Component
class AuditAspect {

    private final AuditLog auditLog;

    AuditAspect(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    @Around("@annotation(audited)")
    Object audit(ProceedingJoinPoint call, Audited audited) throws Throwable {
        long start = System.nanoTime();
        String outcome = "failed";
        try {
            Object result = call.proceed();   // run the real method
            outcome = "ok";
            return result;
        } finally {
            long millis = (System.nanoTime() - start) / 1_000_000;
            auditLog.record(audited.action(), call.getSignature().toShortString(), outcome, millis);
        }
    }
}
```

And its use – the business method contains no audit code at all:

```java
@Audited(action = "TRANSFER")
public void transfer(String fromIban, String toIban, BigDecimal amount) { … }
```

`@Around` is the most powerful advice: it decides whether, when and how often the method runs. For simpler cases there are `@Before`, `@AfterReturning`, `@AfterThrowing` and `@After` (like `finally`).

## Pointcut expressions

The string in the advice annotation is a **pointcut**. The ones you'll use most:

| Pointcut | Selects |
|---|---|
| `execution(* de.example.insurance..*Service.*(..))` | Every method of classes ending in `Service` in that package or below |
| `execution(public java.math.BigDecimal *(..))` | Every public method returning `BigDecimal` |
| `@annotation(de.example.audit.Audited)` | Methods annotated with `@Audited` |
| `within(de.example.insurance.claims..*)` | Every method of classes in the `claims` package tree |
| `bean(*Service)` | Beans whose name ends in `Service` |

In `execution(...)`, `*` matches any type or name, `..` in a package means "and sub-packages", `(..)` means "any parameters". Pointcuts can be combined with `&&`, `||` and `!`.

Prefer annotation-based pointcuts like `@annotation(Audited)`: they are explicit – you see in the code which methods are affected. Broad `execution` patterns are handy for timing or logging, but they silently catch new classes too.

> [!WARNING]
> Aspects are invisible magic. Use them for real cross-cutting concerns – audit, metrics, security – and never for business rules. "Add a 10% surcharge in an aspect" is a bug waiting to happen, because nobody reading the service will see it.
