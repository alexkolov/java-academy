---
title: Code-First with springdoc-openapi
minutes: 8
summary: |-
  - Add `springdoc-openapi-starter-webmvc-ui`: the OpenAPI document appears at `/v3/api-docs`, Swagger UI at `/swagger-ui.html`.
  - springdoc inspects your controllers, records/DTOs and Bean Validation annotations (`@NotNull`, `@Size`, …) and generates the document at runtime.
  - Enrich it with annotations: `@Tag`, `@Operation`, `@ApiResponse`, `@Parameter`, `@Schema`.
  - Global information (title, version, security schemes) comes from an `OpenAPI` bean or `@OpenAPIDefinition`.
  - Disable Swagger UI in production if the API is internal-only, or protect it; export the document in the build for reviews and diff checks.
quiz:
  - question: Under which path does springdoc publish the generated OpenAPI document by default?
    options: ['`/swagger.json`', '`/v3/api-docs`', '`/openapi.yaml`', '`/actuator/openapi`']
    answer: 1
  - question: How does springdoc know that a request field is mandatory and at most 20 characters long?
    options: [It guesses from the field name, 'From Bean Validation annotations such as `@NotBlank` and `@Size(max = 20)`', It reads the database schema, It cannot know that]
    answer: 1
  - question: Which annotation adds a description of a possible `404` response to an operation?
    options: ['`@Operation`', '`@ApiResponse`', '`@Tag`', '`@Schema`']
    answer: 1
---

# Code-First with springdoc-openapi

In a code-first setup, your Spring controllers are the source of truth, and the OpenAPI document is generated from them. In Spring Boot projects, the standard library for this is **springdoc-openapi**.

## Setup

One dependency (version line 2.x for Spring Boot 3, 3.x for Spring Boot 4 – check the springdoc site for the current one):

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.0.0</version>
</dependency>
```

Start the application and open:

- `http://localhost:8080/v3/api-docs` – the OpenAPI document as JSON (`/v3/api-docs.yaml` for YAML),
- `http://localhost:8080/swagger-ui.html` – Swagger UI, which redirects to `/swagger-ui/index.html`.

Without a single annotation, springdoc already documents every `@RestController`: paths, HTTP methods, path and query parameters, request and response bodies.

> [!NOTE]
> Older tutorials use **Springfox** (`@EnableSwagger2`, Swagger 2). It hasn't been maintained since 2020 and doesn't work with Spring Boot 3 or 4. If you find it in a project, migrating to springdoc is usually part of the Boot upgrade.

## How it works

At startup, springdoc walks through the request mappings Spring MVC knows and inspects the Java types involved – just like this small program does for a record. It reads the record's components and turns their Java types into OpenAPI types:

::tryit{openapi-schema-from-record}

springdoc does much more: it follows generic types (`List<Coverage>`), nested records, `Optional`, enums, Jackson annotations (`@JsonProperty`) – and **Bean Validation** annotations. That's a good reason to validate your DTOs with annotations: the constraints automatically appear in the documentation.

```java
public record CreatePolicyRequest(
        @NotNull Long customerId,
        @Min(1_000) @Max(1_000_000) int insuredSum,
        @NotNull @FutureOrPresent LocalDate startDate) {}
```

becomes `required: [customerId, startDate]`, `minimum: 1000`, `maximum: 1000000` in the schema.

## Enriching the document

Generated documentation tells *what* exists but not *why*. Add descriptions with annotations from `io.swagger.v3.oas.annotations`:

```java
@RestController
@RequestMapping("/policies")
@Tag(name = "Policies", description = "Car insurance policies")
public class PolicyController {

    @Operation(summary = "Get a policy by its number",
               description = "Returns active and cancelled policies.")
    @ApiResponse(responseCode = "200", description = "The policy")
    @ApiResponse(responseCode = "404", description = "No policy with this number",
                 content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{number}")
    public PolicyResponse get(
            @Parameter(description = "Policy number", example = "KFZ-1001")
            @PathVariable String number) {
        …
    }
}
```

And on the DTOs:

```java
@Schema(description = "A car insurance policy")
public record PolicyResponse(
        @Schema(example = "KFZ-1001") String number,
        PolicyStatus status,
        @Schema(description = "Yearly premium in EUR", example = "412.50") BigDecimal yearlyPremium) {}
```

| Annotation | Where | Purpose |
|---|---|---|
| `@Tag` | Controller | Group operations |
| `@Operation` | Method | Summary, description, `operationId` |
| `@ApiResponse` | Method | Document a status code and its body |
| `@Parameter` | Parameter | Description and example for a parameter |
| `@Schema` | Record, field | Description, example, format, allowed values |
| `@Hidden` | Controller, method | Leave out of the document |

> [!TIP]
> Don't overdo it. Annotations that repeat what the code already says (`@Schema(description = "The number")` on `number`) only add noise. Document meaning, units, formats, edge cases and error codes.

## Global information and security

Title, version, servers and security schemes are configured once, e.g. with an `OpenAPI` bean:

```java
@Bean
OpenAPI policyApi() {
    return new OpenAPI()
            .info(new Info().title("Policy API").version("1.4.0"))
            .components(new Components().addSecuritySchemes("bearerAuth",
                    new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
}
```

Swagger UI then shows an *Authorize* button where you paste a token to try protected endpoints. Settings such as paths, sorting or which packages to scan go into `application.yaml` under `springdoc.*`.

## In production

- **Internal APIs**: many companies disable Swagger UI in production (`springdoc.swagger-ui.enabled=false`) and publish the document in an API portal instead.
- **Protect it**: if it stays on, put `/v3/api-docs/**` and `/swagger-ui/**` behind authentication – the document is a map of your attack surface.
- **Export it in the build** (e.g. with the `springdoc-openapi-maven-plugin` during integration tests) and commit or publish the file. That's what reviews, portals and breaking-change checks work with – the topic of the next lesson.
