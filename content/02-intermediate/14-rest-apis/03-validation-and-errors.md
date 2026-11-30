---
title: Validation and Error Responses
minutes: 9
summary: |-
  - Validate request DTOs with **Bean Validation** annotations (`@NotBlank`, `@NotNull`, `@Positive`, `@Size`, `@Email`, `@Pattern`, `@Past`) and `@Valid` on the parameter.
  - Invalid input → `MethodArgumentNotValidException` → `400 Bad Request` automatically.
  - Map your own exceptions to status codes centrally in a `@RestControllerAdvice` with `@ExceptionHandler` methods.
  - Return errors as **Problem Details** (RFC 9457, `application/problem+json`) with Spring's `ProblemDetail`.
  - Never leak stack traces or internal messages to clients; log them on the server with a correlation id.

  ```java
  record CreatePolicyRequest(@NotBlank String holder, @NotNull @Positive BigDecimal yearlyPremium) {}

  @PostMapping
  ResponseEntity<PolicyResponse> create(@Valid @RequestBody CreatePolicyRequest request) { … }
  ```
quiz:
  - question: What is needed so that Spring checks the constraints of a `@RequestBody` parameter?
    options: [Nothing – it always validates, '`@Valid` on the parameter (and the validation starter)', A `try`/`catch` in the controller, '`@Transactional`']
    answer: 1
  - question: Where should the mapping from `PolicyNotFoundException` to `404` live?
    options: [In every controller method with `try`/`catch`, In one `@RestControllerAdvice` with an `@ExceptionHandler`, In the JPA entity, In `application.yaml` only]
    answer: 1
  - question: What is RFC 9457 (Problem Details)?
    options: [A standard JSON format for HTTP error responses, A database migration format, A Java exception class, An authentication protocol]
    answer: 0
---

# Validation and Error Responses

An API is only as good as its error handling. Clients need to know *what* was wrong – and attackers must learn nothing about your internals. Spring gives you declarative validation and a central place to turn exceptions into consistent error responses.

## Bean Validation

Add `spring-boot-starter-validation` and annotate the request DTO:

```java
public record CreatePolicyRequest(
        @NotBlank @Size(max = 100) String holder,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal yearlyPremium,
        @NotNull @FutureOrPresent LocalDate startDate,
        @Email String email,
        @Pattern(regexp = "[A-Z]{2}\\d{2}[A-Z0-9]{11,30}") String iban) {}
```

Then ask Spring to validate it with `@Valid`:

```java
@PostMapping
public ResponseEntity<PolicyResponse> create(@Valid @RequestBody CreatePolicyRequest request) { … }
```

If a constraint is violated, your method is not called at all; Spring throws a `MethodArgumentNotValidException` and answers `400 Bad Request`. Common constraints:

| Annotation | Checks |
|---|---|
| `@NotNull`, `@NotBlank`, `@NotEmpty` | Present / not only whitespace / not empty |
| `@Size(min, max)` | Length of strings and collections |
| `@Positive`, `@PositiveOrZero`, `@Min`, `@Max`, `@DecimalMin` | Numeric ranges |
| `@Digits(integer, fraction)` | Number of digits – e.g. at most 2 decimals for EUR |
| `@Past`, `@Future`, `@FutureOrPresent` | Dates |
| `@Email`, `@Pattern(regexp)` | Formats |

Bean Validation checks the **format** of a request. **Business rules** that need data ("the customer already has a car policy", "the policy is already cancelled") are checked in the service and reported with your own exceptions.

> [!TIP]
> For rules that span several fields (e.g. `endDate` after `startDate`), write a small custom constraint or validate in the record's compact constructor.

## Central error handling

Throw meaningful exceptions in the service:

```java
public class PolicyNotFoundException extends RuntimeException {
    public PolicyNotFoundException(String number) {
        super("Policy " + number + " not found");
    }
}
```

…and translate them into HTTP in **one** place – a `@RestControllerAdvice`:

```java
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(PolicyNotFoundException.class)
    public ProblemDetail notFound(PolicyNotFoundException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problem.setTitle("Policy not found");
        return problem;
    }

    @ExceptionHandler(PolicyAlreadyCancelledException.class)
    public ProblemDetail conflict(PolicyAlreadyCancelledException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
    }
}
```

Controllers stay free of `try`/`catch`, and every endpoint answers errors the same way.

## Problem Details (RFC 9457)

Instead of inventing an error format per project, use the standard **Problem Details for HTTP APIs** (RFC 9457, successor of RFC 7807). Spring's `ProblemDetail` produces it, with the content type `application/problem+json`:

```json
{
  "type": "https://api.example-insurance.de/problems/policy-not-found",
  "title": "Policy not found",
  "status": 404,
  "detail": "Policy P-99 not found",
  "instance": "/policies/P-99"
}
```

You can add your own properties – e.g. the list of invalid fields – with `problem.setProperty("errors", …)`. Set `spring.mvc.problemdetails.enabled=true` and Spring's own errors (validation, unsupported media type, method not allowed) use the same format.

## What not to send

> [!WARNING]
> Never send stack traces, SQL statements, class names or internal server messages to the client. They help attackers and confuse customers. Log the full exception on the server, and include a **correlation id** (a trace id) in the response, so support can find the log entry when a customer calls.

Also be careful with messages that reveal data: "Customer with email x@y.de exists" tells an attacker which emails are registered. In regulated environments, error responses are part of security reviews.
