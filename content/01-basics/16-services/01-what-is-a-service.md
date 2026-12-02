---
title: What is a Service?
minutes: 8
summary: |-
  - A **service** holds the business logic of one area – premiums, claims, transfers. It is the core of the MVC *model* in Spring.
  - `@Service` marks it as a Spring bean; Spring creates one instance and injects it into controllers through their constructors.
  - Services speak **domain language**: `transfer(from, to, amount)`, not `handlePost(request)`. They know nothing about HTTP, views or JSON.
  - Services are **stateless**: collaborators (repositories, other services) in `final` fields, data in parameters.
  - Rule violations are reported with **domain exceptions** (`InsufficientFundsException`); the controller decides what they mean for the user (error page, `409`, …).

  ```java
  @Service
  class TransferService {
      private final AccountRepository accounts;

      TransferService(AccountRepository accounts) {
          this.accounts = accounts;
      }

      @Transactional
      TransferResult transfer(String fromIban, String toIban, BigDecimal amount) { … }
  }
  ```
quiz:
  - question: Which method signature fits a service best?
    options: ['`String handleTransferForm(HttpServletRequest request)`', '`TransferResult transfer(String fromIban, String toIban, BigDecimal amount)`', '`ResponseEntity<?> postTransfer(Map<String, String> body)`', '`void render(Model model)`']
    answer: 1
    explanation: Services are called with domain values and return domain results. HTTP types belong in the controller.
  - question: How does a controller get its service in Spring?
    options: [It calls `new TransferService()`, Spring injects the service bean through the controller's constructor, It looks it up in a static field, The service calls the controller]
    answer: 1
  - question: The balance is too low for a transfer. What should the service do?
    options: [Return the view name `transfer-form`, Return HTTP status `422`, Throw a domain exception such as `InsufficientFundsException`, Print an error message to the console]
    answer: 2
    explanation: The service reports *what* went wrong in business terms. Whether that becomes an error page, a JSON error or a log entry in a batch job is the caller's decision.
---

# What is a Service?

Controllers translate HTTP; repositories load and store data. Everything in between – the rules that make your application *an insurance* or *a bank* – lives in **services**. This chapter is about that layer: what belongs there, how to design it, and how it works together with the controller and the repository.

## The business layer

A service bundles the business logic for one area of the domain:

| Service | Typical methods |
|---|---|
| `PremiumService` | `quote(customer, vehicle)`, `yearlyPremium(age, insuredSum)` |
| `ClaimService` | `report(policyNumber, damageDate, amount)`, `approve(claimId)` |
| `TransferService` | `transfer(fromIban, toIban, amount)` |
| `PolicyService` | `find(number)`, `cancel(number, reason)`, `renew(number)` |

In MVC terms, services are the active part of the **model**. Domain classes (entities, records) hold the data; services apply the rules to them and coordinate the repositories.

## @Service and dependency injection

In Spring you annotate the class with `@Service`. At startup Spring finds it (component scanning), creates **one** instance and injects it wherever it is needed – usually into a controller's constructor:

```java
@Service
class TransferService {
    private final AccountRepository accounts;

    TransferService(AccountRepository accounts) {      // Spring injects the repository
        this.accounts = accounts;
    }
    …
}

@RestController
class TransferController {
    private final TransferService transferService;

    TransferController(TransferService transferService) {   // Spring injects the service
        this.transferService = transferService;
    }

    @PostMapping("/api/transfers")
    TransferResult transfer(@Valid @RequestBody TransferRequest request) {
        return transferService.transfer(request.fromIban(), request.toIban(), request.amount());
    }
}
```

`@Service` does technically the same as `@Component` – it creates a bean. The name documents the role, and some tools use it (for example to apply rules to the service layer only).

## A service in plain Java

Here is a transfer service with its rules: the amount must be positive, both accounts must exist, and the sender may use its overdraft limit but no more. Try a larger amount, or an overdraft limit of `0.00`.

::tryit{service-transfer}

Notice three things:

- **Domain language.** The method is called `transfer`, takes IBANs and a `BigDecimal` and returns a `TransferResult`. You could call it from a web page, a REST API, a batch job or a test without changing a line.
- **No HTTP.** There is no request, no status code, no view name. The service doesn't know who calls it.
- **Domain exceptions.** `InsufficientFundsException` says what went wrong in business terms. The caller translates it.

## Translating domain exceptions

Because the service doesn't know about HTTP, the controller layer decides what an exception means for the user. For a REST API that's usually one central handler:

```java
@RestControllerAdvice
class ErrorHandling {
    @ExceptionHandler(AccountNotFoundException.class)
    ProblemDetail notFound(AccountNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(InsufficientFundsException.class)
    ProblemDetail insufficientFunds(InsufficientFundsException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
    }
}
```

A page controller catches the exception instead and shows the form again with an error message – you'll do that in the exercise of this chapter.

## Stateless and thread-safe

Like controllers, services are singletons used by many requests at the same time. Keep them **stateless**:

- Fields hold only collaborators: repositories, other services, clients, configuration – all `final`.
- Data of a single request (the amount, the customer) is passed as parameters and kept in local variables.
- State that must survive the request goes into the database via a repository.

> [!WARNING]
> A field like `private BigDecimal lastAmount` in a service is a bug waiting to happen: two customers transferring at the same moment would overwrite each other's value.
