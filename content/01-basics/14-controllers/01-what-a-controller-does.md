---
title: What a Controller Does
minutes: 8
summary: |-
  - A controller is the **adapter between HTTP and your Java code** – the "C" of MVC.
  - Its jobs: map a URL + HTTP method to a method, read and convert input, validate it, call **one** service method, choose the view or HTTP response, translate exceptions into error pages or status codes.
  - Not its jobs: business rules, calculations, transactions, database access.
  - Spring creates controllers as singleton beans and injects services through the constructor – so controllers must not keep request data in fields.
  - Two kinds: `@Controller` returns view names (HTML pages), `@RestController` returns data (JSON).

  ```java
  @Controller
  class QuoteController {
      private final PremiumService premiumService;

      QuoteController(PremiumService premiumService) {
          this.premiumService = premiumService;
      }

      @GetMapping("/quote")
      String quote(@RequestParam int age, @RequestParam BigDecimal insuredSum, Model model) {
          model.addAttribute("premium", premiumService.yearlyPremium(age, insuredSum));
          return "quote";
      }
  }
  ```
quiz:
  - question: Which of these is a job of a controller?
    options: [Calculating the premium, Opening a database transaction, Converting the request parameter `age` and choosing the view, Storing the policy with SQL]
    answer: 2
  - question: Why should a controller not store request data in a field?
    options: [Fields are slower than local variables, 'Spring creates one controller instance for all requests – a field would be shared between users', Fields are not allowed in classes with annotations, Spring deletes fields after each request]
    answer: 1
    explanation: Controllers are singleton beans. Concurrent requests run on different threads but use the same object, so request data belongs in parameters and local variables.
  - question: A controller method contains `if (age < 25) rate = 0.004`. What should you do?
    options: [Nothing – that's what controllers are for, Move the tariff rule into a service, Move it into the Thymeleaf template, Move it into `application.yaml`]
    answer: 1
---

# What a Controller Does

In a Spring Boot application, every HTTP request ends up in a controller method. That makes controllers tempting: "the request is here anyway, I'll just add the logic". This lesson draws a clear line around what a controller is responsible for – and what it should hand over to a service.

## The controller as an adapter

Think of a controller as a **translator**. On one side is HTTP: URLs, query strings, form fields, JSON, headers, status codes. On the other side is your application: services with methods like `yearlyPremium(int age, BigDecimal insuredSum)`. The controller translates in both directions.

| A controller … | Example |
|---|---|
| maps a URL and HTTP method to a method | `@GetMapping("/policies/{number}")` |
| reads and converts input | `@PathVariable String number`, `@RequestParam int age`, `@RequestBody ClaimDto claim` |
| validates the *format* of the input | `@Valid` on a form object: required, positive, max. 140 characters |
| calls **one** service method | `policyService.cancel(number, reason)` |
| chooses the response | view name `"policy-details"`, `redirect:/…`, or a DTO for JSON |
| translates errors | `PolicyNotFoundException` → 404 page or status |

| A controller does **not** … | That belongs in … |
|---|---|
| calculate premiums, interest or fees | the service |
| decide business rules ("only active policies can be cancelled") | the service |
| start transactions (`@Transactional`) | the service |
| call repositories or run SQL | the service, via repositories |
| build HTML strings | the view (template) |

## Fat and thin controllers

Here is the same feature twice. The fat controller parses the input *and* knows the minimum age and the tariff. The thin one only translates and leaves the decisions to `PremiumService`:

::tryit{controller-thin}

Both return the same result. The difference shows when things change:

- A new tariff only touches `PremiumService`.
- A REST endpoint, a batch job or a test can use `PremiumService` directly – the last line of `main` does exactly that.
- The service can be tested with a plain unit test, without starting a web server.

> [!TIP]
> A good check: read a controller method aloud. If it sounds like "read the number, ask the policy service to cancel it, show the policy page", it's thin. If you hear "if the customer is younger than…", the rule belongs in the service.

## Controllers are singleton beans

Spring creates **one** instance of each controller at startup and uses it for all requests, in parallel, on many threads. Two consequences:

- Collaborators (services) are `final` fields, injected through the **constructor** – just like in the example.
- **Never store request data in fields.** A field `private String currentCustomer` would be overwritten by the next user's request. Request data lives in method parameters and local variables.

```java
@Controller
@RequestMapping("/policies")
class PolicyController {
    private final PolicyService policyService;        // fine: shared, stateless collaborator
    // private Policy currentPolicy;                  // wrong: would be shared between users

    PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }
}
```

## Two kinds of controllers

Spring has two controller annotations, and both follow the same rules:

- **`@Controller`** – returns a **view name**; a template renders HTML. Typical for back-office screens and simple portals.
- **`@RestController`** – returns **data**; Spring writes it as JSON. Typical for the Angular or React front ends of banks and insurers.

The rest of this chapter covers how controllers read parameters and forms, and how page controllers and REST controllers differ. The next chapter is about the services behind them.
