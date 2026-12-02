---
title: The OpenAPI Document
minutes: 9
summary: |-
  - Top-level sections: `openapi` (version), `info`, `servers`, `paths`, `components`, `security`, `tags`.
  - `paths` → HTTP method → **operation** with `operationId`, `parameters`, `requestBody` and `responses` per status code.
  - Reusable data structures live in `components/schemas` and are referenced with `$ref: '#/components/schemas/…'`.
  - Schemas use JSON Schema keywords: `type`, `format`, `required`, `enum`, `minimum`, `maxLength`, `pattern`, `example`.
  - `components/securitySchemes` describes authentication (e.g. OAuth2, bearer JWT); `security` applies it.
  - Document error responses too – ideally one shared `ProblemDetail` schema.
quiz:
  - question: 'Where do you define a schema like `Policy` so that several operations can use it?'
    options: ['Under `paths`', 'Under `components/schemas`, referenced with `$ref`', 'Under `info`', 'Under `servers`']
    answer: 1
  - question: How do you mark a field as mandatory in an OpenAPI schema?
    options: ['Add `nullable: false` to the property', 'List its name in the schema''s `required` array', 'Write it in capital letters', 'Give it a `default` value']
    answer: 1
  - question: Why should an amount of money be described as `type string` with a pattern, or as `number` with care, rather than a float?
    options: [OpenAPI has no number type, 'JSON numbers are often parsed as binary floating point, which can change the value', Strings are faster to transfer, Floats are not allowed in YAML]
    answer: 1
    explanation: Many JSON parsers (e.g. in JavaScript) read numbers as `double`. For amounts, a string like `"1234.50"` or a number type that maps to `BigDecimal` on both sides avoids rounding surprises.
---

# The OpenAPI Document

Let's look at a complete, realistic OpenAPI 3.1 document for a small policy API and go through it section by section.

```yaml
openapi: 3.1.0
info:
  title: Policy API
  version: 1.4.0
  description: Read and create car insurance policies.
  contact:
    name: Team Policy
    email: team-policy@example.com
servers:
  - url: https://api.example-insurance.de/policy/v1
    description: Production
  - url: https://api.test.example-insurance.de/policy/v1
    description: Test
tags:
  - name: Policies
paths:
  /policies/{number}:
    get:
      tags: [Policies]
      operationId: getPolicy
      summary: Get a policy by its number
      parameters:
        - name: number
          in: path
          required: true
          schema:
            type: string
            pattern: '^KFZ-\d{4,}$'
          example: KFZ-1001
      responses:
        '200':
          description: The policy
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Policy'
        '404':
          $ref: '#/components/responses/NotFound'
  /policies:
    post:
      tags: [Policies]
      operationId: createPolicy
      summary: Create a policy
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreatePolicyRequest'
      responses:
        '201':
          description: Created
          headers:
            Location:
              schema:
                type: string
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Policy'
        '400':
          $ref: '#/components/responses/BadRequest'
components:
  schemas:
    Policy:
      type: object
      required: [number, status, yearlyPremium, startDate]
      properties:
        number:
          type: string
          example: KFZ-1001
        status:
          type: string
          enum: [ACTIVE, CANCELLED]
        yearlyPremium:
          $ref: '#/components/schemas/Amount'
        startDate:
          type: string
          format: date
    CreatePolicyRequest:
      type: object
      required: [customerId, insuredSum, startDate]
      properties:
        customerId:
          type: integer
          format: int64
        insuredSum:
          type: integer
          minimum: 1000
          maximum: 1000000
        startDate:
          type: string
          format: date
    Amount:
      type: object
      required: [value, currency]
      properties:
        value:
          type: string
          pattern: '^-?\d+\.\d{2}$'
          example: '412.50'
        currency:
          type: string
          example: EUR
    Problem:
      type: object
      properties:
        type: { type: string, format: uri }
        title: { type: string }
        status: { type: integer }
        detail: { type: string }
  responses:
    NotFound:
      description: Resource not found
      content:
        application/problem+json:
          schema:
            $ref: '#/components/schemas/Problem'
    BadRequest:
      description: Invalid request
      content:
        application/problem+json:
          schema:
            $ref: '#/components/schemas/Problem'
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT
security:
  - bearerAuth: []
```

## info, servers and tags

- **`info`**: title, the **API version** (not the OpenAPI version), description and contact. The version follows semantic versioning – more on that in the last lesson of this chapter.
- **`servers`**: base URLs per environment; Swagger UI lets you pick one.
- **`tags`**: group operations, e.g. one tag per resource. Swagger UI shows one section per tag.

## paths and operations

Under `paths`, each URL template (`/policies/{number}`) contains one **operation** per HTTP method:

| Field | Meaning |
|---|---|
| `operationId` | A unique name, used as method name in generated code (`getPolicy`) |
| `summary`, `description` | Short and long text for humans |
| `parameters` | Path, query, header or cookie parameters, each with a schema |
| `requestBody` | The body and its media types (`application/json`) |
| `responses` | One entry per status code, with headers and body schema |

Describe **all** relevant status codes, not just `200`: `201` with a `Location` header for creation, `400` for invalid input, `401`/`403` for security, `404`, `409` for conflicts. Consumers write their error handling against this list.

## components: reuse

`components` holds reusable building blocks: `schemas` (data structures), `responses`, `parameters`, `examples` and `securitySchemes`. Elsewhere you point to them with **`$ref`**. This keeps the document consistent – one `Problem` schema for all errors (the RFC 9457 *Problem Details* format that Spring's `ProblemDetail` produces), one `Amount` schema for all money values.

## Schemas

Schemas use **JSON Schema** keywords (OpenAPI 3.1 is fully aligned with JSON Schema 2020-12):

| Keyword | Example | Meaning |
|---|---|---|
| `type` | `string`, `integer`, `number`, `boolean`, `array`, `object` | The JSON type |
| `format` | `date`, `date-time`, `int64`, `uuid`, `email` | A more precise meaning |
| `required` | `[number, status]` | Mandatory properties of an object |
| `enum` | `[ACTIVE, CANCELLED]` | Allowed values |
| `minimum`, `maximum`, `minLength`, `maxLength`, `pattern` | `pattern: '^KFZ-\d{4,}$'` | Constraints |
| `example` / `examples` | `KFZ-1001` | Sample values for documentation and mocks |

> [!WARNING]
> Be careful with money in JSON. Many clients parse JSON numbers as binary floating point (`double`), which can change amounts. Common conventions in finance: send the amount as a **decimal string** (`"412.50"`) together with an ISO 4217 **currency code**, or as an integer number of minor units (cents). Whatever you choose, document it in the schema.

## Security

`components/securitySchemes` describes *how* clients authenticate – here a bearer token in JWT format; OAuth2 flows and API keys are other options. The top-level `security` applies it to all operations; an operation can override it (e.g. `security: []` for a public endpoint). The security chapter explains tokens and OAuth2 in detail.
