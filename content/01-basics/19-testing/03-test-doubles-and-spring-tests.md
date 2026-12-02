---
title: Test Doubles and Tests in Spring Boot
minutes: 9
summary: |-
  - A **test double** replaces a real dependency in a test: a **fake** (simple working implementation), a **stub** (returns fixed answers) or a **mock** (also verifies calls). **Mockito** creates stubs and mocks.
  - Constructor injection makes services testable: pass a fake or mock repository in – no Spring, no database.
  - Spring Boot **test slices** start only one layer: `@WebMvcTest` (controllers, with `MockMvcTester`), `@DataJpaTest` (repositories).
  - `@SpringBootTest` starts the whole application – an integration test. **Testcontainers** runs the real database in Docker for it.
  - Rule of thumb: business logic in plain unit tests, controllers in `@WebMvcTest`, queries in `@DataJpaTest`, a few `@SpringBootTest` for the main flows.
quiz:
  - question: You test a `CancellationService` and replace its repository with a Mockito object that also checks that `save` was called once. What is that object?
    options: [A fake, A mock, An entity, A test slice]
    answer: 1
    explanation: A mock records interactions so the test can verify them. A fake is a working simplified implementation, for example a map instead of a database.
  - question: Which test starts only controllers, JSON conversion and validation – without services and database?
    options: ['`@SpringBootTest`', '`@WebMvcTest`', '`@DataJpaTest`', 'A plain JUnit test']
    answer: 1
  - question: Why do many teams use Testcontainers instead of an in-memory database like H2?
    options: [It is faster to start, The tests run against the same database type as production, It needs no Docker, H2 cannot store numbers]
    answer: 1
    explanation: SQL dialects differ. A query that works on H2 may fail on PostgreSQL or Oracle – the test should catch that, not production.
---

# Test Doubles and Tests in Spring Boot

Real classes have dependencies: a service needs a repository, the repository needs a database, a controller needs a service. To test one piece on its own, you replace its dependencies with **test doubles** – just like a stunt double stands in for an actor.

## Fakes, stubs and mocks

| Test double | What it does | Example |
|---|---|---|
| **Fake** | A simple but working implementation | A repository that stores policies in a `HashMap` |
| **Stub** | Returns prepared answers | `findByNumber("KFZ-1")` always returns an active policy |
| **Mock** | Like a stub, and also records calls for verification | Checks that `save` was called exactly once |

This works because the service depends on an **interface** and gets it through its **constructor** – the same dependency injection Spring uses. In a test you simply do the injecting yourself:

::tryit{testing-fake-repository}

No Spring, no database, no Docker – the test runs in milliseconds and checks the business rules, including the error cases.

## Mockito

Writing fakes by hand is fine for small interfaces. For larger ones, **Mockito** (included in `spring-boot-starter-test`) creates stubs and mocks for you:

```java
@ExtendWith(MockitoExtension.class)
class CancellationServiceTest {

    @Mock
    PolicyRepository policies;

    @InjectMocks
    CancellationService service;

    @Test
    void cancelsActivePolicy() {
        when(policies.findByNumber("KFZ-1")).thenReturn(Optional.of(new Policy("KFZ-1", "ACTIVE")));

        Policy result = service.cancel("KFZ-1");

        assertThat(result.status()).isEqualTo("CANCELLED");
        verify(policies).save(new Policy("KFZ-1", "CANCELLED"));
    }
}
```

- `when(…).thenReturn(…)` – stub an answer.
- `verify(…)` – check that a call happened (that's the *mock* part).

> [!TIP]
> Don't mock everything. Mock what is slow or external (databases, other services, the clock); use real objects for simple values and helpers. Tests that mock every line just repeat the implementation and break on every refactoring.

## Test slices: one layer at a time

A Spring Boot application has layers – controller, service, repository. Spring Boot can start just the part you want to test:

| Annotation | Starts | Typical use |
|---|---|---|
| none (plain JUnit) | Nothing – you create the objects | Services, domain logic, calculations |
| `@WebMvcTest` | Controllers, JSON, validation, exception handlers | URLs, status codes, JSON fields, validation errors |
| `@DataJpaTest` | Entities, repositories, Flyway | Queries and mappings |
| `@SpringBootTest` | The whole application | Integration tests of important flows |

In Spring Boot 4, each slice comes with the test starter of its technology: `spring-boot-starter-webmvc-test` for `@WebMvcTest`, `spring-boot-starter-data-jpa-test` for `@DataJpaTest`, and so on. Add them with scope `test`; they bring `spring-boot-starter-test` along. (In Spring Boot 3, `spring-boot-starter-test` alone contained all slices.)

A web layer test sends a fake HTTP request – without a real server – and mocks the service with `@MockitoBean`:

```java
@WebMvcTest(PolicyController.class)
class PolicyControllerTest {

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    PolicyService policyService;

    @Test
    void unknownPolicyGives404() {
        when(policyService.find("KFZ-404")).thenReturn(Optional.empty());

        assertThat(mvc.get().uri("/policies/KFZ-404")).hasStatus(HttpStatus.NOT_FOUND);
    }
}
```

## More tools you'll meet

- **Overriding properties in a test:** `@SpringBootTest(properties = "premium.discount=0.1")`, `@TestPropertySource` for a whole class, and `@DynamicPropertySource` for values known only at runtime (e.g. the port of a container – `@ServiceConnection` below does that for you).
- **`ReflectionTestUtils`** sets private fields from a test. Needing it is usually a sign that the class should get the value through its constructor instead.
- **REST Assured** – fluent tests against a running application over real HTTP; the next lesson on end-to-end tests shows it.
- **Cucumber** – acceptance tests written as Given/When/Then scenarios in plain language (Gherkin), often together with business analysts. Some insurers use it for tariff and contract rules; it integrates with Spring via `cucumber-spring`.

## Integration tests with @SpringBootTest and Testcontainers

`@SpringBootTest` starts the real application context – all beans, the configuration, the database connection. **Testcontainers** starts a real PostgreSQL (or Oracle, Kafka, …) in Docker just for the test run, and `@ServiceConnection` hands its URL to Spring:

```java
@SpringBootTest
@Testcontainers
class PolicyFlowIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    CancellationService service;

    @Autowired
    PolicyRepository policies;

    @Test
    void cancellationIsStored() {
        policies.save(new Policy("KFZ-1", "ACTIVE"));

        service.cancel("KFZ-1");

        assertThat(policies.findByNumber("KFZ-1")).get().extracting(Policy::status).isEqualTo("CANCELLED");
    }
}
```

These tests find problems unit tests can't – a wrong column name, a missing transaction, a broken configuration – but they take seconds, not milliseconds. Keep them for the important paths.

> [!NOTE]
> The Intermediate chapters go deeper: *REST APIs with Spring* (lesson "Calling APIs and Testing Controllers") tests JSON responses, the error format and HTTP clients, and *Persistence with JPA and Spring Data* (lesson "Schema Migrations and Testing") covers `@DataJpaTest` with Testcontainers.
