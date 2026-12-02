---
title: Designing Good APIs
minutes: 9
summary: |-
  - **Paging and filtering**: query parameters (`?status=ACTIVE&page=0&size=20&sort=startDate,desc`); return a page object, never unbounded lists.
  - **Versioning**: avoid breaking changes; when needed, version via path (`/v2/policies`), header or media type. Spring Framework 7 supports API versions directly.
  - **Idempotency keys** make retried `POST`s (payments!) safe: the client sends a unique `Idempotency-Key`, the server stores and replays the first result.
  - **Optimistic locking** over HTTP: `ETag` with the entity version, `If-Match` on updates, `412 Precondition Failed` on conflicts.
  - Compatible evolution: add optional fields, never remove or rename; clients ignore unknown fields.
quiz:
  - question: A client sends `POST /payments` but gets a timeout and retries. How do you prevent a double payment?
    options: [Use `GET` for payments, The client sends an `Idempotency-Key` and the server returns the stored result for a repeated key, Increase the timeout, Return `500` on every second request]
    answer: 1
  - question: Which change to a JSON response is backward compatible?
    options: [Renaming `holder` to `policyHolder`, Removing the field `status`, Adding a new optional field `channel`, Changing `yearlyPremium` from string to object]
    answer: 2
  - question: What does `412 Precondition Failed` signal on a `PUT` with `If-Match`?
    options: [The server is down, The resource was changed by someone else since the client loaded it, The JSON was invalid, The client is not logged in]
    answer: 1
---

# Designing Good APIs

Writing a controller is easy. Designing an API that other teams can use for years – without breaking them, losing data or creating double payments – takes more thought. These are the questions that come up in every project.

## Paging, sorting and filtering

A `GET /policies` that returns all 3 million policies will bring down the service sooner or later. Always page collections:

```java
@GetMapping
public Page<PolicyResponse> list(@RequestParam(required = false) PolicyStatus status,
                                 @PageableDefault(size = 20, sort = "startDate") Pageable pageable) {
    return policyService.find(status, pageable);
}
```

```text
GET /policies?status=ACTIVE&page=2&size=20&sort=startDate,desc
```

Spring creates the `Pageable` from `page`, `size` and `sort`, and Spring Data repositories accept it directly. Limit the maximum page size (`spring.data.web.pageable.max-page-size`). For very large or fast-changing data, *cursor-based* paging (`?after=P-1020`) is more efficient than page numbers.

## Versioning and evolution

Clients depend on your API, often in systems you don't control. The best strategy is to **avoid breaking changes**:

| Change | Compatible? |
|---|---|
| Add an optional request field or a new response field | yes |
| Add a new endpoint | yes |
| Remove or rename a field | no |
| Change a type or format (`"412.50"` → `412.5`) | no |
| Make an optional field mandatory | no |

When a breaking change is unavoidable, publish a new version and run both for a transition period:

- **Path**: `/v1/policies`, `/v2/policies` – the most common and easiest to route and document.
- **Header**: `API-Version: 2` – keeps URIs stable.
- **Media type**: `Accept: application/vnd.insurer.policy.v2+json`.

Spring Framework 7 has built-in support for API versioning, e.g. `@GetMapping(path = "/policies", version = "2")` with the strategy configured once. Whatever you choose, announce deprecations early and give consumers time to migrate.

## Idempotency keys

`POST` is not idempotent – a retry after a timeout may create a second payment. Payment APIs (Stripe, many PSD2 bank APIs) solve this with an **idempotency key**:

1. The client generates a unique key (a UUID) per logical operation and sends it: `Idempotency-Key: 7f3c…`.
2. The server stores the key with the result of the first request – in the same transaction as the payment.
3. A repeated request with the same key gets the stored response; nothing is executed twice.

```java
@PostMapping("/payments")
public ResponseEntity<PaymentResponse> pay(@RequestHeader("Idempotency-Key") UUID key,
                                           @Valid @RequestBody PaymentRequest request) {
    return paymentService.payOnce(key, request);   // looks up the key before doing anything
}
```

## Optimistic locking over HTTP

Two clerks edit the same claim. The JPA `@Version` – you met it in the persistence chapter – detects the conflict in the database – but the client must send the version it started from. HTTP has a standard mechanism for this:

1. `GET /claims/C-7` returns the header `ETag: "5"` (the entity version).
2. The client sends its change with `If-Match: "5"`.
3. If the version is still 5, the update succeeds (and the new `ETag` is `"6"`). If someone else changed it, the server answers **`412 Precondition Failed`** and the client reloads.

## More design guidelines

- **Consistent naming**: one style for JSON properties (usually camelCase), dates as ISO-8601, money as amount plus currency (see the money chapter).
- **Don't leak the database model**: resources are designed for the client's use cases, not as a 1:1 copy of tables.
- **Long-running operations**: answer `202 Accepted` with a URI where the client can poll the status.
- **Bulk operations**: a dedicated endpoint (`POST /policies/bulk-cancellation`) instead of 10,000 single calls.
- **Guidelines**: large organizations publish API guidelines (e.g. Zalando's RESTful API Guidelines, or the Berlin Group standard for PSD2 banking APIs). Follow your customer's guidelines – consistency across all APIs matters more than any single rule.
