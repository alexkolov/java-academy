---
title: REST Principles
minutes: 9
summary: |-
  - **REST** models an API as **resources** with URIs (`/policies/P-1`) that are manipulated with standard HTTP methods; data travels as JSON.
  - Methods: `GET` reads, `POST` creates (or triggers an action), `PUT` replaces, `PATCH` changes partially, `DELETE` removes.
  - **Safe** methods (`GET`) change nothing; **idempotent** methods (`GET`, `PUT`, `DELETE`) have the same effect no matter how often they are sent – `POST` is neither.
  - Status codes tell the outcome: `200`, `201` (+ `Location`), `204`, `400`, `401`, `403`, `404`, `409`, `422`, `500`.
  - URIs use nouns in plural (`/customers/42/policies`), not verbs (`/getPolicies`); filters go into query parameters.
quiz:
  - question: Which HTTP method is NOT idempotent?
    options: ['`GET`', '`PUT`', '`DELETE`', '`POST`']
    answer: 3
    explanation: Sending the same `POST` twice usually creates two resources – e.g. two payments. That's why retries of `POST` need extra protection such as idempotency keys.
  - question: Which response fits a successful `POST /policies` that created policy P-7?
    options: ['`200 OK` with an empty body', '`201 Created` with a `Location: /policies/P-7` header', '`204 No Content`', '`302 Found`']
    answer: 1
  - question: Which URI follows REST conventions for the policies of customer 42?
    options: ['`/getPoliciesOfCustomer?id=42`', '`/customers/42/policies`', '`/customer_policies_42`', '`/api/run/policies/load`']
    answer: 1
  - question: A client is logged in but may not see another customer's contract. Which status code fits?
    options: ['`401 Unauthorized`', '`403 Forbidden`', '`404 Not Found` is never allowed here', '`500 Internal Server Error`']
    answer: 1
    explanation: '`401` means "not authenticated – log in". `403` means "authenticated, but not allowed". (Some APIs answer `404` on purpose so as not to reveal that the resource exists.)'
---

# REST Principles

Almost every modern system talks to others over HTTP: the customer portal calls the policy backend, the claims system calls the payment service, a broker platform calls the insurer's tariff calculator. Most of these interfaces follow the **REST** style. Before writing a Spring controller, you need to know the rules of the game.

## Resources and URIs

REST (*Representational State Transfer*) models an API as a set of **resources** – the things of your domain – each with its own URI:

```text
/customers                    all customers (a collection)
/customers/42                 customer 42
/customers/42/policies        the policies of customer 42
/policies/P-1                 policy P-1
/policies/P-1/claims          claims of policy P-1
```

Conventions that make APIs predictable:

- **Nouns, plural**: `/policies`, not `/getPolicies` or `/policy`. The HTTP method is the verb.
- **Hierarchy** for real containment: `/customers/42/policies`. Don't nest deeper than two levels.
- **Query parameters** for filtering, sorting and paging: `/policies?status=ACTIVE&sort=startDate,desc&page=0&size=20`.
- **Lowercase with hyphens**: `/claim-documents`, not `/ClaimDocuments`.
- For actions that don't fit CRUD, model the action as a sub-resource: `POST /policies/P-1/cancellation` rather than `POST /cancelPolicy`.

The data is exchanged as a **representation**, almost always JSON:

```json
{
  "number": "P-1",
  "holder": "Ada Lovelace",
  "yearlyPremium": "412.50",
  "currency": "EUR",
  "status": "ACTIVE"
}
```

## HTTP methods

| Method | Meaning | Safe | Idempotent |
|---|---|---|---|
| `GET` | Read a resource or collection | yes | yes |
| `POST` | Create a resource in a collection, or trigger an action | no | no |
| `PUT` | Replace a resource completely (or create it at a known URI) | no | yes |
| `PATCH` | Change parts of a resource | no | not necessarily |
| `DELETE` | Remove a resource | no | yes |

**Safe** means the request changes nothing on the server – a `GET` must never cancel a policy. **Idempotent** means sending it once or ten times has the same effect. This matters because networks fail: if a client gets no response, it may retry. Retrying a `PUT` or `DELETE` is harmless; retrying a `POST` can create a second payment. The simulation shows the difference:

::tryit{rest-resources}

## Status codes

The status code tells the client what happened – before it even looks at the body:

| Code | Meaning | Typical use |
|---|---|---|
| `200 OK` | Success with a body | `GET`, `PUT`, `PATCH` |
| `201 Created` | Resource created; `Location` header points to it | `POST` |
| `204 No Content` | Success without a body | `DELETE` |
| `400 Bad Request` | Malformed or invalid request | Missing field, wrong format |
| `401 Unauthorized` | Not authenticated | No or invalid token |
| `403 Forbidden` | Authenticated, but not allowed | Wrong role, other customer's data |
| `404 Not Found` | Resource doesn't exist | Unknown policy number |
| `409 Conflict` | Conflicts with the current state | Concurrent update, duplicate |
| `422 Unprocessable Content` | Valid format, but violates business rules | Cancelling an already cancelled policy |
| `500 Internal Server Error` | Bug on the server | Unhandled exception |
| `503 Service Unavailable` | Temporarily unavailable | Maintenance, overload |

The rule of thumb: **4xx means the client must change something, 5xx means the server has a problem.** Never answer an error with `200 OK` and `"success": false` in the body – monitoring, gateways and clients all rely on the status code.

## Statelessness

Each request carries everything the server needs to process it – including authentication (usually a token in the `Authorization` header). The server keeps no session state between requests. That's what allows you to run five instances of a service behind a load balancer and send each request to any of them.

> [!NOTE]
> "REST" is used loosely in practice. Most real APIs are "REST-like" JSON-over-HTTP APIs that follow the conventions above without implementing every constraint of Roy Fielding's original definition (such as hypermedia links). That's fine – consistency matters more than purity.
