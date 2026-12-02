---
title: Designing Services
minutes: 9
summary: |-
  - The service method is the **transaction boundary**: `@Transactional` goes on the service, so all changes of one use case commit or roll back together.
  - Services **orchestrate**: they combine repositories, other services and external clients into one business operation.
  - Split validation: the controller checks the *format* (`@Valid`: required, positive), the service checks *business rules* (coverage period, overdraft limit).
  - Map between entities and DTOs at the edge – in the controller or a small mapper – and keep the service API in domain terms.
  - Cut services by business capability and use case, not by technical layer – avoid one giant `PolicyService` with 80 methods.
  - An interface per service is optional; most Spring projects inject the class directly.
quiz:
  - question: Where does `@Transactional` usually belong?
    options: [On the controller method, On the service method that implements the use case, On the repository interface only, On the entity class]
    answer: 1
    explanation: The service knows which changes belong together. The controller should not care about transactions, and a single repository call doesn't cover several changes.
  - question: Which check belongs in the service rather than in the controller?
    options: [The field `amount` is not empty, '`amount` is a number', The damage date lies within the policy's coverage period, The request body is valid JSON]
    answer: 2
    explanation: Checking the coverage period needs the policy from the database and is a business rule. Format checks are done by Bean Validation in the controller layer.
  - question: Why should a service call another service instead of that service's repository?
    options: [Repositories may only be used once, So the other area's business rules are applied and it stays in charge of its own data, Repositories are slower, Spring forbids it]
    answer: 1
---

# Designing Services

A service is easy to start – annotate a class, add a method. Keeping a service layer clean over years of changes takes a few rules. This lesson covers the ones you'll meet in every Spring project.

## The service method is the transaction boundary

One use case – "report a claim", "transfer money" – often changes several rows: two account balances, a booking record, an audit entry. Either all of them are stored, or none. In Spring you mark the **service method** with `@Transactional`:

```java
@Service
class TransferService {
    private final AccountRepository accounts;
    private final BookingRepository bookings;

    TransferService(AccountRepository accounts, BookingRepository bookings) {
        this.accounts = accounts;
        this.bookings = bookings;
    }

    @Transactional                                  // one use case = one transaction
    public TransferResult transfer(String fromIban, String toIban, BigDecimal amount) {
        Account from = accounts.findByIban(fromIban).orElseThrow(() -> new AccountNotFoundException(fromIban));
        Account to = accounts.findByIban(toIban).orElseThrow(() -> new AccountNotFoundException(toIban));
        from.withdraw(amount);                      // throws InsufficientFundsException → rollback
        to.deposit(amount);
        bookings.save(Booking.transfer(from, to, amount));
        return new TransferResult(fromIban, from.balance());
    }

    @Transactional(readOnly = true)                 // reads: no changes, lets the database optimize
    public List<Booking> statement(String iban, YearMonth month) { … }
}
```

If the method throws a runtime exception, Spring rolls everything back – the money doesn't disappear halfway. The persistence chapter of the Intermediate level goes into the details (propagation, isolation); the Spring Core chapter explains the self-invocation pitfall.

## Services orchestrate

Many use cases need more than one repository. A service is the place where the pieces come together:

```java
@Transactional
public Claim report(ClaimReport report) {
    Policy policy = policyService.findActive(report.policyNumber());     // another service
    Claim claim = Claim.reportedFor(policy, report.damageDate(), report.amount());
    claims.save(claim);                                                   // own repository
    fraudCheckClient.submit(claim);                                       // external system
    events.publishEvent(new ClaimReported(claim.id()));                   // other parts react
    return claim;
}
```

Two rules keep this manageable:

- **Talk to other areas through their service**, not their repository. `PolicyService.findActive` applies the policy rules (does it exist, is it active?); reading `PolicyRepository` directly from `ClaimService` would bypass them.
- **Keep the direction clear.** If `ClaimService` uses `PolicyService`, `PolicyService` should not also use `ClaimService`. Cycles are a sign that the cut between the areas is wrong – Spring even refuses to start with constructor injection cycles.

## Validation: format in the controller, rules in the service

| Check | Example | Where |
|---|---|---|
| Format and required fields | amount is present, positive, at most 2 decimals; IBAN has the right pattern | Bean Validation (`@NotNull`, `@Positive`, `@Pattern`) with `@Valid` in the controller |
| Business rules | the policy is active, the damage date lies in the coverage period, the overdraft limit is not exceeded | The service |

Format checks need nothing but the input; business rules usually need data from the database and must hold for *every* caller – also for the batch job that never passes through a controller.

> [!TIP]
> If a rule must never be broken, check it in the service even if the form already checks it. Front ends change; the service is the last line of defense.

## DTOs at the edge

The controller receives a request DTO (`TransferRequest`) and returns a response DTO (`TransferResponse`) – records shaped for the client. The service works with domain objects. The mapping between them happens at the edge:

```java
@PostMapping("/api/claims")
ResponseEntity<ClaimResponse> report(@Valid @RequestBody ClaimRequest request) {
    Claim claim = claimService.report(request.toReport());          // DTO → domain
    return ResponseEntity.created(URI.create("/api/claims/" + claim.id()))
            .body(ClaimResponse.from(claim));                        // domain → DTO
}
```

Small static methods like `toReport()` and `ClaimResponse.from(…)` are enough in most projects; for many fields, teams use a mapping library such as MapStruct. Either way: entities don't leave the service layer towards the client.

## How big should a service be?

- **Cut by business capability**: `ClaimService`, `PolicyService`, `PremiumService` – not `DatabaseService` or `HelperService`.
- **One method per use case**, named after it: `report`, `approve`, `reject`, `cancel`. Avoid generic `update(Claim)` methods that can change anything.
- When a service grows past a few hundred lines, split it along use cases: `ClaimReportingService`, `ClaimSettlementService`.
- Put pure calculations (premium formulas, interest) into small classes or the domain objects themselves – they're the easiest code to test.

## Interface or class?

Older Spring code often has an interface `PolicyService` and a class `PolicyServiceImpl`. That used to be necessary for proxies and mocking; today Spring and Mockito work with classes directly. Use an interface when there really are several implementations – for example a `PaymentProvider` with one implementation per payment service – and inject the class otherwise.
