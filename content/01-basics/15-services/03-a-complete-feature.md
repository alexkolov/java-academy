---
title: A Complete Feature
minutes: 10
summary: |-
  - One feature – "report a claim" – touches every layer: entity, repository, service, controller, view.
  - **MVC mapping:** `ClaimController` = controller; `ClaimService` + `ClaimRepository` + `Claim`/`Policy` = model; `claim-form.html` (or the JSON DTO) = view.
  - The controller turns a domain exception into the form view with an error message, or redirects on success (Post-Redirect-Get).
  - Because the rules live in the service, they can be tested with a plain unit test – no web server, no Spring context.
  - Order of work in practice: domain and service first (with tests), then repository, then controller and view.
quiz:
  - question: In the claim feature, which class is the "view" in MVC terms?
    options: ['`ClaimService`', '`ClaimRepository`', 'The template `claim-form.html` (or the JSON DTO for the REST API)', '`ClaimController`']
    answer: 2
  - question: The service throws `ClaimException("Policy HR-1002 is not active")`. What does the page controller do?
    options: [Lets the application crash, 'Puts the message into the model and returns the form view again', Saves the claim anyway, Redirects to the start page without a message]
    answer: 1
  - question: What do you need to unit-test the rules of `ClaimService`?
    options: [A running Tomcat and a browser, The complete Spring context with a database, 'Just `new ClaimService(…)` with test repositories – plain Java', A Thymeleaf template]
    answer: 2
exercise:
  example: ex-claim-service
  title: The claim service
  task: |
    The controller, the repositories and the domain classes are done. Implement the business rules in
    `ClaimService.report(policyNumber, damageDate, amount)`:

    1. Unknown policy → `ClaimException("No policy with number <number>")`
    2. Policy not active → `ClaimException("Policy <number> is not active")`
    3. Amount zero or negative → `ClaimException("Amount must be positive")`
    4. Damage date before the start or after the end of the coverage period →
       `ClaimException("Damage date is outside the coverage period")` (both days themselves are covered)
    5. Status `IN_REVIEW` for amounts **above** 10,000 EUR (`REVIEW_LIMIT`), otherwise `OPEN`
    6. Create the claim with `claims.nextId()`, save it in the `ClaimRepository` and return it.

    Rejected claims must not be saved. Press **Run** to send the requests in `Main.java`, **Check** to test.
  checks:
    unknown-policy: An unknown policy number is rejected
    inactive-policy: An inactive policy is rejected
    positive-amount: Zero and negative amounts are rejected
    coverage-period: Damage dates outside the coverage period are rejected, the last day is covered
    status-and-save: Claims get the right status and are saved
---

# A Complete Feature

You now know all the parts: the MVC pattern, controllers and services. This lesson puts them together in one feature as you'd build it in a Spring Boot project of an insurer – and then you implement its heart yourself.

## The feature: report a claim

A customer reports a water damage through a web form: policy number, date of the damage, estimated amount. The rules:

- The policy must exist and be active.
- The damage must have happened within the coverage period.
- The amount must be positive; claims above 10,000 EUR go to a claims handler for review.

## Every layer, every file

| MVC role | Layer | File | Job |
|---|---|---|---|
| Model | Domain | `Policy.java`, `Claim.java`, `ClaimStatus.java` | The data – JPA entities and an enum |
| Model | Repository | `ClaimRepository.java`, `PolicyRepository.java` | Load and store, `extends JpaRepository` |
| Model | Service | `ClaimService.java` | The rules above, `@Transactional` |
| Controller | Web | `ClaimController.java` | Read the form, call the service, choose the view |
| View | Template | `claim-form.html`, `claim-details.html` | Show form, errors and result |

The controller is short, because there is nothing for it to decide:

```java
@Controller
@RequestMapping("/claims")
class ClaimController {
    private final ClaimService claimService;

    ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    String report(@Valid @ModelAttribute ClaimForm form, BindingResult errors, Model model) {
        if (errors.hasErrors()) {
            return "claim-form";                               // format errors (Bean Validation)
        }
        try {
            Claim claim = claimService.report(form.policyNumber(), form.damageDate(), form.amount());
            return "redirect:/claims/" + claim.id();           // Post-Redirect-Get
        } catch (ClaimException e) {
            model.addAttribute("error", e.getMessage());       // business rule violated
            return "claim-form";
        }
    }
}
```

The service holds the rules:

```java
@Service
class ClaimService {
    private final PolicyRepository policies;
    private final ClaimRepository claims;

    ClaimService(PolicyRepository policies, ClaimRepository claims) {
        this.policies = policies;
        this.claims = claims;
    }

    @Transactional
    public Claim report(String policyNumber, LocalDate damageDate, BigDecimal amount) {
        Policy policy = policies.findById(policyNumber)
                .orElseThrow(() -> new ClaimException("No policy with number " + policyNumber));
        // … the remaining rules – your exercise
    }
}
```

And the REST variant for an Angular front end needs only a second controller – the service stays the same:

```java
@RestController
@RequestMapping("/api/claims")
class ClaimApiController {
    private final ClaimService claimService;

    ClaimApiController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    ResponseEntity<ClaimResponse> report(@Valid @RequestBody ClaimRequest request) {
        Claim claim = claimService.report(request.policyNumber(), request.damageDate(), request.amount());
        return ResponseEntity.created(URI.create("/api/claims/" + claim.id())).body(ClaimResponse.from(claim));
    }
}
```

## The request through all layers

```text
POST /claims  (policyNumber=HR-1001, damageDate=2026-03-14, amount=850.00)
  │
  ▼ DispatcherServlet → ClaimController.report(form)     Controller: bind + validate format
  │
  ▼ ClaimService.report("HR-1001", 2026-03-14, 850.00)   Model: business rules, transaction
  │     ├─ PolicyRepository.findById("HR-1001")
  │     └─ ClaimRepository.save(claim)
  │
  ▼ "redirect:/claims/CL-1"                               Controller: choose the response
  │
  ▼ GET /claims/CL-1 → claim-details.html                 View: render the result
```

## Testing the rules without Spring

Because the service is plain Java with its collaborators in the constructor, a unit test simply creates it:

```java
class ClaimServiceTest {
    private final ClaimRepository claims = new InMemoryClaimRepository();
    private final ClaimService service = new ClaimService(new TestPolicies(), claims);

    @Test
    void rejectsDamageOutsideCoverage() {
        var e = assertThrows(ClaimException.class,
                () -> service.report("HR-1001", LocalDate.of(2027, 1, 1), new BigDecimal("100")));
        assertEquals("Damage date is outside the coverage period", e.getMessage());
    }
}
```

No server, no database, milliseconds per test. The testing chapter shows how such unit tests, Spring tests and end-to-end tests fit together.

## Your turn

In the exercise, everything except the service is ready – the same structure as above, without Spring. `Main.java` plays the container and sends five requests. Implement the rules in `ClaimService.report`, then run it: valid claims redirect, invalid ones show the form with the message from your exception.
