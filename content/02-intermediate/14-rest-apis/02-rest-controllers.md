---
title: REST Controllers
minutes: 10
summary: |-
  - A `@RestController` class handles HTTP requests; return values are written as JSON by Jackson.
  - Map methods with `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`; a class-level `@RequestMapping("/policies")` sets the base path.
  - Read input with `@PathVariable` (URI parts), `@RequestParam` (query parameters) and `@RequestBody` (JSON body).
  - Return `ResponseEntity` to control status and headers – e.g. `201 Created` with a `Location` header.
  - Use **records as DTOs** for requests and responses; never expose JPA entities directly.
  - Keep controllers thin: translate HTTP ↔ Java, delegate to a service.

  ```java
  @PostMapping
  ResponseEntity<PolicyResponse> create(@RequestBody CreatePolicyRequest request) {
      PolicyResponse created = policyService.create(request);
      return ResponseEntity.created(URI.create("/policies/" + created.number())).body(created);
  }
  ```
quiz:
  - question: Which annotation reads `P-1` from the URI `/policies/P-1`?
    options: ['`@RequestParam`', '`@PathVariable`', '`@RequestBody`', '`@RequestHeader`']
    answer: 1
  - question: Why should a controller return DTO records instead of JPA entities?
    options: [Spring cannot serialize entities, 'Entities expose internal fields, couple the API to the database model and can trigger lazy loading', Records are faster to type, Entities cannot be used in services]
    answer: 1
  - question: What does `ResponseEntity.noContent().build()` produce?
    options: ['`200 OK` with an empty JSON object', '`204 No Content`', '`404 Not Found`', '`201 Created`']
    answer: 1
exercise:
  example: ex-rest-controller
  title: A policy controller without Spring
  task: |
    `PolicyController.java` stands for a `@RestController` for `/policies`. Each method returns a `Response(status, body, location)` – like a `ResponseEntity`. Implement:

    - `get(number)` – `200` with the `Policy` as body, or `404` if it doesn't exist.
    - `create(request)` – `400` (body: an error message) if the holder is missing/blank or the premium is missing or not greater than 0. Otherwise create the policy with the next number `P-1`, `P-2`, … and return `201` with the policy as body and the location `/policies/P-1`. Invalid requests must not use up a number.
    - `delete(number)` – `204` if the policy existed and was removed, otherwise `404`.
  checks:
    create-201: '`create` returns `201` with the policy and its location'
    get-200-404: '`get` returns `200` or `404`'
    validation-400: Invalid requests get `400` and store nothing
    delete-204-404: '`delete` returns `204` and then `404`'
---

# REST Controllers

With **Spring Web MVC** (starter `spring-boot-starter-webmvc` in Spring Boot 4, `spring-boot-starter-web` in Boot 3) a REST endpoint is a method in a class annotated with `@RestController`. Spring's `DispatcherServlet` receives every request, finds the matching method, converts the input, calls your method and writes the return value as JSON.

## A complete controller

```java
@RestController
@RequestMapping("/policies")
public class PolicyController {

    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    @GetMapping
    public List<PolicyResponse> list(@RequestParam(required = false) PolicyStatus status) {
        return policyService.find(status);
    }

    @GetMapping("/{number}")
    public PolicyResponse get(@PathVariable String number) {
        return policyService.get(number);            // throws PolicyNotFoundException → 404 (next lesson)
    }

    @PostMapping
    public ResponseEntity<PolicyResponse> create(@RequestBody CreatePolicyRequest request) {
        PolicyResponse created = policyService.create(request);
        URI location = URI.create("/policies/" + created.number());
        return ResponseEntity.created(location).body(created);   // 201 + Location header
    }

    @PutMapping("/{number}/holder")
    public PolicyResponse changeHolder(@PathVariable String number, @RequestBody ChangeHolderRequest request) {
        return policyService.changeHolder(number, request.holder());
    }

    @DeleteMapping("/{number}")
    public ResponseEntity<Void> delete(@PathVariable String number) {
        policyService.delete(number);
        return ResponseEntity.noContent().build();   // 204
    }
}
```

| Annotation | Reads | Example |
|---|---|---|
| `@PathVariable` | A part of the URI path | `/policies/{number}` → `number` |
| `@RequestParam` | A query parameter | `?status=ACTIVE` → `status` |
| `@RequestBody` | The JSON body, converted into an object | `CreatePolicyRequest` |
| `@RequestHeader` | An HTTP header | `@RequestHeader("Idempotency-Key") String key` |

Spring converts types for you: `"ACTIVE"` becomes the enum `PolicyStatus.ACTIVE`, `"2026-01-01"` a `LocalDate`. A method that returns an object directly answers `200 OK`; return a `ResponseEntity` when you need another status or headers.

> [!TIP]
> In real code, build the `Location` from the current request with `ServletUriComponentsBuilder.fromCurrentRequest().path("/{number}").buildAndExpand(number).toUri()` – then it is correct behind proxies and with context paths.

## Records as DTOs

The JSON shape of your API is a contract with other teams. Define it with **DTO records** (*data transfer objects*), separate from your JPA entities:

```java
public record CreatePolicyRequest(String holder, BigDecimal yearlyPremium, LocalDate startDate) {}

public record PolicyResponse(String number, String holder, BigDecimal yearlyPremium,
                             LocalDate startDate, PolicyStatus status) {}
```

Why not return the entity directly?

- **Security and privacy**: entities contain internal fields (database ids, version numbers, flags) and possibly personal data the client must not see.
- **Coupling**: renaming a column would change your public API and break clients.
- **Lazy loading**: serializing an entity touches its relationships and triggers queries or a `LazyInitializationException`.
- **Different shapes**: create requests don't have a number yet; responses do; lists may need fewer fields.

The service maps between entity and DTO – by hand (a static `from(Policy)` method on the record is common) or with a mapping library such as MapStruct.

## JSON with Jackson

Spring Boot uses **Jackson** to convert between JSON and Java. Records work out of the box: component names become JSON property names. Useful details:

- `BigDecimal` stays exact; `LocalDate` is written as `"2026-01-01"` (ISO-8601).
- `@JsonProperty("policy_number")` renames a property; `@JsonInclude(JsonInclude.Include.NON_NULL)` omits `null` values.
- Unknown JSON properties in requests are ignored by Spring Boot's default configuration – handy for compatible API evolution.
- Global settings go into `application.yaml` under `spring.jackson.*`.

> [!NOTE]
> Spring Boot 4 uses **Jackson 3** (packages `tools.jackson.*`), Spring Boot 3 used Jackson 2 (`com.fasterxml.jackson.*`). The annotations such as `@JsonProperty` keep their old package `com.fasterxml.jackson.annotation` in both.

## Thin controllers

A controller should do only HTTP work: read the input, call the service, choose the status code. Business rules ("a cancelled policy can't be changed"), transactions and database access belong in the service. Then the business logic can be tested without HTTP, and reused from a batch job or a message listener.

## Practice: status codes by hand

In the exercise you implement the logic of a policy controller without Spring – which status code for which situation, a `Location` for created resources, validation before anything is stored.
