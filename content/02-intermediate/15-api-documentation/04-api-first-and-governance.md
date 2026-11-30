---
title: API-First, Versioning and Governance
minutes: 9
summary: |-
  - **API-first**: design and review the OpenAPI document before coding; generate Java interfaces and DTOs with the `openapi-generator-maven-plugin` and implement the interfaces.
  - Consumers can start in parallel with generated clients and mock servers.
  - **Breaking changes** (removing fields, changing types, new required inputs, removed endpoints) need a new major version; adding optional things doesn't.
  - Detect breaking changes automatically in CI with **openapi-diff** or **oasdiff**; enforce style rules with **Spectral**.
  - Banks and insurers run **API governance**: guidelines, reviews, an API portal/catalog. Open Banking under PSD2 relies on OpenAPI specs such as the Berlin Group's NextGenPSD2.
quiz:
  - question: Which change to a response schema is breaking for existing clients?
    options: [Adding a new optional field, Removing a field that clients read, Adding a new endpoint, Improving a description]
    answer: 1
  - question: What does the `openapi-generator-maven-plugin` with the `spring` generator and `interfaceOnly` produce?
    options: [A complete running application, Java interfaces with the Spring MVC annotations plus DTO classes – you implement the interfaces, A PDF of the documentation, Database tables]
    answer: 1
  - question: Which tool checks an OpenAPI document against style rules such as "every operation needs an operationId"?
    options: [Spectral, Flyway, Jib, Hibernate]
    answer: 0
exercise:
  example: ex-openapi-breaking-changes
  title: Detect breaking changes
  task: |
    Before a release, a CI job compares the new OpenAPI document with the published one.
    Complete `ApiDiff.breakingChanges(oldSchema, newSchema)` for a response schema
    (property name → type):

    - A property that exists in the old schema but not in the new one → `removed: <name>`
    - A property whose type changed → `type changed: <name> (<old> -> <new>)`, e.g. `type changed: status (string -> integer)`
    - New properties are **not** breaking for a response.
    - Return the messages sorted alphabetically.
  checks:
    removed: Removed properties are reported
    type-changed: Changed types are reported with old and new type
    added-ok: Added properties are not reported
    sorted: Several changes are reported sorted alphabetically
---

# API-First, Versioning and Governance

With code-first, the API is whatever the code happens to do. In larger organisations that's often not good enough: other teams need to plan against the API before it exists, architects want to review it, and once published it must not break. That's where **API-first** comes in.

## The API-first workflow

1. **Design** the OpenAPI document (e.g. in an editor with preview), following the company's API guidelines.
2. **Review** it with consumers and architects – a pull request on a YAML file is much cheaper than changing code.
3. **Generate** server interfaces and DTOs for the provider, clients for the consumers, and a **mock server** so consumers can start right away.
4. **Implement** the generated interfaces.
5. **Publish** the document in the API portal; check every change against the published version.

## Generating Spring code

The **OpenAPI Generator** has a `spring` generator. In Maven it runs in the `generate-sources` phase:

```xml
<plugin>
    <groupId>org.openapitools</groupId>
    <artifactId>openapi-generator-maven-plugin</artifactId>
    <version>7.16.0</version>
    <executions>
        <execution>
            <goals><goal>generate</goal></goals>
            <configuration>
                <inputSpec>${project.basedir}/src/main/resources/api/policy-api.yaml</inputSpec>
                <generatorName>spring</generatorName>
                <apiPackage>de.example.policy.api</apiPackage>
                <modelPackage>de.example.policy.api.model</modelPackage>
                <configOptions>
                    <interfaceOnly>true</interfaceOnly>
                    <useSpringBoot3>true</useSpringBoot3>   <!-- jakarta.* annotations -->
                    <useTags>true</useTags>
                    <openApiNullable>false</openApiNullable>
                </configOptions>
            </configuration>
        </execution>
    </executions>
</plugin>
```

The plugin writes code to `target/generated-sources` (never edit it – it's regenerated on every build). With `interfaceOnly`, you get an interface per tag with all Spring MVC annotations, plus model classes:

```java
@RestController
public class PolicyController implements PoliciesApi {    // PoliciesApi is generated

    @Override
    public ResponseEntity<Policy> getPolicy(String number) {
        return ResponseEntity.ok(policyService.find(number));
    }
}
```

If the implementation doesn't match the contract – wrong parameter, wrong return type – it doesn't compile. Consumers generate clients the same way, e.g. a TypeScript client for an Angular frontend or a Java client using Spring's `RestClient`.

> [!TIP]
> Many teams map the generated model classes to their own records at the controller boundary, so generated code doesn't leak into the business logic.

## Versioning and breaking changes

Once consumers depend on an API, you can't change it freely. Use **semantic versioning** for the API (`info.version`) and know which changes are breaking:

| Change | Breaking? |
|---|---|
| Add an endpoint or an optional request field | No |
| Add a field to a response | No – if clients ignore unknown fields (they should) |
| Add a value to a response enum | Often yes – clients with a `switch` may fail |
| Remove or rename a field, endpoint or parameter | **Yes** |
| Change a field's type or format | **Yes** |
| Make an optional request field required | **Yes** |
| Change status codes or the error format | **Yes** |

Breaking changes need a **new major version**, typically in the path (`/policy/v2/...`) or a header, and the old version keeps running for a transition period with a published deprecation date.

## Checks in the pipeline

Humans overlook breaking changes, so let tools do it:

- **openapi-diff** (OpenAPITools, Java) or **oasdiff** (Go) compare the new document with the published one and fail the build on breaking changes.
- **Spectral** lints the document against rules: every operation has an `operationId` and a description, paths use kebab-case, errors use the Problem schema, … Companies publish their API guidelines as a Spectral ruleset.

The exercise is a tiny version of such a diff tool.

## API governance in finance

Banks and insurers often have hundreds of internal APIs. **API governance** keeps them usable:

- **API guidelines**: naming, versioning, error format, paging, security – often based on public ones such as the Zalando RESTful API Guidelines.
- **Design reviews** by an API board before an API goes live.
- An **API portal / catalog** where all OpenAPI documents are published and teams find existing APIs instead of building duplicates.
- An **API gateway** in front of the services for authentication, rate limiting and logging.

Regulation pushes in the same direction. Under the EU **PSD2** directive, banks must give licensed third parties (account information and payment initiation services) access to accounts via APIs. In Germany and much of Europe these follow the **Berlin Group NextGenPSD2** standard, which is published as OpenAPI documents. Insurers have their own industry standards for data exchange (e.g. BiPRO in Germany), increasingly with REST variants.

## Practice: find breaking changes

Implement a breaking-change check for a response schema – exactly the rule set from the table above for removed and changed fields.
