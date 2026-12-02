---
title: Calling APIs and Testing Controllers
minutes: 11
summary: |-
  - Call other REST APIs with **`RestClient`** (fluent, synchronous) – the successor of `RestTemplate`.
  - **HTTP interface clients**: declare a Java interface with `@GetExchange`/`@PostExchange`, Spring generates the implementation.
  - Always set **timeouts** and handle errors; consider retries only for idempotent calls.
  - Test the web layer with `@WebMvcTest` and `MockMvc`/`MockMvcTester`: real request mapping, JSON and validation – the service is mocked.
  - Compare whole JSON bodies with `isLenientlyEqualTo`, test the Problem Details error format, and test your own clients with `@RestClientTest` + `MockRestServiceServer`.
  - Full integration tests: `@SpringBootTest(webEnvironment = RANDOM_PORT)` against the running application.

  ```java
  PolicyResponse policy = restClient.get().uri("/policies/{number}", "P-1")
          .retrieve().body(PolicyResponse.class);
  ```
quiz:
  - question: Which class is the recommended synchronous HTTP client in current Spring versions?
    options: ['`RestClient`', '`HttpURLConnection`', '`RestTemplate`', '`JdbcClient`']
    answer: 0
    explanation: '`RestTemplate` still works but is in maintenance mode. `RestClient` has a modern fluent API and powers the HTTP interface clients.'
  - question: What does `@WebMvcTest(PolicyController.class)` start?
    options: [The whole application with database, Only the web layer for that controller – services must be mocked, Nothing – it is a plain unit test, A real Tomcat on port 8080]
    answer: 1
  - question: Why must every outgoing HTTP call have a timeout?
    options: [Spring refuses to start otherwise, A hanging downstream service would otherwise block your threads and cascade the failure, Timeouts make responses smaller, HTTP requires it]
    answer: 1
---

# Calling APIs and Testing Controllers

Services rarely live alone: the policy service asks the tariff service for a premium, the claims service calls the payment service, everything calls the customer master data. And every API you write needs tests that prove it behaves as documented.

## RestClient

`RestClient` is Spring's fluent, synchronous HTTP client (it replaced `RestTemplate` as the recommended choice). You will also meet **`WebClient`**: the reactive, non-blocking client from Spring WebFlux. Use it in WebFlux applications; in a Spring MVC application `RestClient` is the simpler choice – with virtual threads, blocking calls scale well, too. Spring Boot provides a pre-configured `RestClient.Builder`:

```java
@Component
public class TariffClient {
    private final RestClient restClient;

    public TariffClient(RestClient.Builder builder, @Value("${tariff.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public PremiumQuote quote(QuoteRequest request) {
        return restClient.post()
                .uri("/quotes")
                .body(request)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new TariffRejectedException(res.getStatusCode());
                })
                .body(PremiumQuote.class);
    }
}
```

`retrieve()` throws an exception for 4xx/5xx responses by default; `onStatus` lets you translate specific codes into your own exceptions.

## HTTP interface clients

Even less code: declare the remote API as an interface and let Spring implement it – similar to Spring Data repositories:

```java
@HttpExchange("/customers")
public interface CustomerClient {

    @GetExchange("/{id}")
    CustomerResponse get(@PathVariable long id);

    @PostExchange
    CustomerResponse create(@RequestBody CreateCustomerRequest request);
}
```

The interface is turned into a bean with `HttpServiceProxyFactory` (Spring Boot 4 can register such clients with `@ImportHttpServices`). Alternatives you'll meet in projects: **OpenFeign** (Spring Cloud), and clients generated from an OpenAPI specification – the next chapter, *Documenting APIs with OpenAPI*, shows how (lesson "API-First, Versioning and Governance").

## Resilience

Every remote call can be slow or fail. Basic rules:

- **Timeouts** – always. Configure connect and read timeouts (e.g. via `spring.http.clients.*` properties such as `spring.http.clients.connect-timeout` and `spring.http.clients.read-timeout`, or the request factory). Without them, one hanging service blocks your threads and the failure spreads.
- **Retries** only for idempotent calls (`GET`, `PUT`, or `POST` with an idempotency key), with backoff and a limit. Spring Framework 7 brings `@Retryable` in the core; Resilience4j is the classic library.
- **Circuit breakers** stop calling a service that keeps failing and give it time to recover.
- **Fallbacks** where the business allows it – a cached value, a "please try later" message.

## Testing the web layer with @WebMvcTest

`@WebMvcTest` starts only the web layer – controllers, JSON conversion, validation, exception handlers – without services or database. Dependencies are replaced by mocks:

```java
@WebMvcTest(PolicyController.class)
class PolicyControllerTest {

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    PolicyService policyService;

    @Test
    void returnsPolicy() {
        when(policyService.get("P-1")).thenReturn(
                new PolicyResponse("P-1", "Ada", new BigDecimal("412.50"), LocalDate.of(2026, 1, 1), PolicyStatus.ACTIVE));

        assertThat(mvc.get().uri("/policies/P-1"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.holder").isEqualTo("Ada");
    }

    @Test
    void rejectsBlankHolder() {
        assertThat(mvc.post().uri("/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "holder": " ", "yearlyPremium": 412.50, "startDate": "2026-01-01" }
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST);
    }
}
```

`MockMvcTester` (Spring Framework 6.2+) is the AssertJ-based variant of the classic `MockMvc` with `perform(get(…)).andExpect(status().isOk())` – you'll see both in projects. These tests are fast and check exactly what unit tests of the controller class can't: URL mappings, status codes, JSON field names, validation and error format.

In Spring Boot 4, `@WebMvcTest` needs the test starter `spring-boot-starter-webmvc-test` (scope `test`).

## Testing JSON and the error format

Checking one field at a time gets long. `isLenientlyEqualTo` compares the whole body with the expected JSON – order and extra fields don't matter, but every listed name and value must match. That's exactly the contract your consumers rely on:

```java
@Test
void returnsPolicyAsJson() {
    when(policyService.get("P-1")).thenReturn(
            new PolicyResponse("P-1", "Ada", new BigDecimal("412.50"), LocalDate.of(2026, 1, 1), PolicyStatus.ACTIVE));

    assertThat(mvc.get().uri("/policies/P-1"))
            .hasStatusOk()
            .bodyJson().isLenientlyEqualTo("""
                    { "number": "P-1", "holder": "Ada", "yearlyPremium": 412.50,
                      "startDate": "2026-01-01", "status": "ACTIVE" }
                    """);
}

@Test
void unknownPolicyGivesProblemDetail() {
    when(policyService.get("P-99")).thenThrow(new PolicyNotFoundException("P-99"));

    assertThat(mvc.get().uri("/policies/P-99"))
            .hasStatus(HttpStatus.NOT_FOUND)
            .hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
            .bodyJson().extractingPath("$.title").isEqualTo("Policy not found");
}
```

`@WebMvcTest` also loads your `@RestControllerAdvice`, so the second test checks the real Problem Details from the previous lessons. Also note the date: `"2026-01-01"`, not an array of numbers – a test like this catches a changed Jackson setting before a consumer does.

## Testing a client with MockRestServiceServer

Your own `RestClient` code needs tests, too: does it send the right request, and does it translate errors as intended? `@RestClientTest` (test starter `spring-boot-starter-restclient-test` in Boot 4) starts only the client and a **`MockRestServiceServer`** that answers instead of the real tariff service – no network, no running server:

```java
@RestClientTest(components = TariffClient.class, properties = "tariff.url=http://tariff")
class TariffClientTest {

    @Autowired
    TariffClient client;

    @Autowired
    MockRestServiceServer server;

    @Test
    void rejectedQuoteBecomesTariffRejectedException() {
        server.expect(requestTo("http://tariff/quotes"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.UNPROCESSABLE_CONTENT));

        assertThatThrownBy(() -> client.quote(new QuoteRequest(42, new BigDecimal("50000"))))
                .isInstanceOf(TariffRejectedException.class);
    }
}
```

`withSuccess(json, MediaType.APPLICATION_JSON)` returns a normal answer; `server.verify()` checks that all expected requests were made. For tests against a real HTTP server, WireMock is the common alternative.

## Integration tests

`@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)` starts the complete application on a random port. Combined with Testcontainers for the database, it tests the whole path from HTTP request to database row – slower, so use a few of them for the most important flows and many fast `@WebMvcTest` and unit tests for the details.

> [!TIP]
> Test the **contract**, not the implementation: status codes, JSON property names and error formats are what your consumers rely on. A renamed field that breaks a test is a test doing its job.
