---
title: OpenAPI and Swagger
minutes: 7
summary: |-
  - A REST API is a **contract** between teams: the provider promises paths, parameters, data structures and status codes; consumers build on it.
  - **OpenAPI** is the standard, machine-readable format (YAML or JSON) for describing HTTP APIs. Current versions: 3.0, 3.1 and 3.2.
  - **Swagger** is the original name of the format (up to Swagger 2.0) and today the name of tools: Swagger UI, Swagger Editor, Swagger Codegen.
  - One OpenAPI document gives you interactive documentation, generated clients and servers, mock servers, contract tests and breaking-change checks.
  - Two ways to get it: **code-first** (generate the document from the code, e.g. springdoc) or **API-first** (write the document, generate code from it).
quiz:
  - question: What is the relationship between Swagger and OpenAPI?
    options: [They are competing standards from different companies, 'Swagger 2.0 was renamed OpenAPI in version 3; "Swagger" now names tools such as Swagger UI', OpenAPI is a Java library and Swagger a JavaScript library, Swagger is the newer version of OpenAPI]
    answer: 1
  - question: Which of these can you NOT derive from an OpenAPI document?
    options: [Interactive documentation in the browser, Client code for consumers, A check whether a new version breaks old clients, The business rules behind each endpoint]
    answer: 3
    explanation: OpenAPI describes the interface – paths, data, status codes. What the service does with the data still needs prose documentation and, above all, tests.
  - question: Your team writes the OpenAPI YAML first and generates Java interfaces from it. What is this approach called?
    options: [Code-first, API-first (contract-first), Database-first, Test-first]
    answer: 1
---

# OpenAPI and Swagger

In a bank or an insurance company, a REST API rarely has just one consumer. The policy service is called by the broker portal, the mobile app, the claims system, a partner's comparison site – often built by different teams, sometimes by different companies. All of them need to know exactly what the API offers. Without that, integration becomes trial and error.

## An API is a contract

For every endpoint, a consumer needs answers to the same questions:

- Which **path** and **HTTP method**? Which **parameters** (path, query, header)?
- What does the **request body** look like – which fields, which types, which are required?
- Which **responses** come back, with which **status codes** and which error format?
- How do I **authenticate**?

Writing this down in a wiki page goes out of date with the next release. The solution is a **machine-readable description** that lives next to the code, is versioned with it, and can be checked automatically.

## OpenAPI

**OpenAPI** is the standard format for this description. An OpenAPI document is a YAML or JSON file:

```yaml
openapi: 3.1.0
info:
  title: Policy API
  version: 1.4.0
paths:
  /policies/{number}:
    get:
      summary: Get a policy by its number
      parameters:
        - name: number
          in: path
          required: true
          schema:
            type: string
      responses:
        '200':
          description: The policy
        '404':
          description: No policy with this number
```

The next lesson walks through the structure in detail.

## Swagger vs OpenAPI: a short history

The names are often mixed up, and you'll hear both in projects:

| Year | What happened |
|---|---|
| 2011 | **Swagger** is created as a format plus tools for describing REST APIs |
| 2014 | Swagger 2.0 – still found in many older projects (`"swagger": "2.0"`) |
| 2015/2016 | The format is donated to the Linux Foundation's **OpenAPI Initiative** and renamed **OpenAPI** |
| 2017 | **OpenAPI 3.0** – components, better request bodies, multiple servers |
| 2021 | **OpenAPI 3.1** – fully compatible with JSON Schema |
| 2025 | **OpenAPI 3.2** – incremental additions |

Today **OpenAPI** is the name of the *specification*, and **Swagger** is the brand of a family of *tools* (from SmartBear) around it:

- **Swagger UI**: renders an OpenAPI document as interactive documentation – you can try requests in the browser.
- **Swagger Editor**: an editor with live preview and validation.
- **Swagger Codegen**: generates clients and servers. The community fork **OpenAPI Generator** is more widely used today.

So "the Swagger page" of a service usually means Swagger UI showing its OpenAPI document.

## What a machine-readable contract gives you

| Use | Tool examples |
|---|---|
| Interactive documentation | Swagger UI, Redoc, API portals |
| Generated client code (Java, TypeScript, …) | OpenAPI Generator |
| Generated server interfaces and DTOs | OpenAPI Generator (`spring` generator) |
| Mock servers for consumers before the API exists | Prism, WireMock |
| Breaking-change detection in CI | openapi-diff, oasdiff |
| Style rules and governance | Spectral |
| Import into test tools | Postman, Bruno, IntelliJ HTTP client |

## Code-first or API-first?

There are two ways to keep code and document in sync:

- **Code-first**: you write the Spring controllers; a library such as **springdoc-openapi** generates the OpenAPI document from the code at runtime. Quick to start, always matches the implementation.
- **API-first** (contract-first): you design the OpenAPI document first, agree on it with the consumers, and generate Java interfaces and DTOs from it. The contract is the source of truth and can be reviewed before any code exists.

Both are common; banks and insurers with many consumers and formal API governance lean towards API-first. This chapter shows both, starting with the structure of the document itself.
