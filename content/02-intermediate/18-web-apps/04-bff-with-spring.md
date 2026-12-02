---
title: Building a BFF with Spring
minutes: 10
summary: |-
  - A BFF is an ordinary Spring Boot app: `@RestController`s under `/bff/**` return **view records**; downstream services are called with `RestClient` or HTTP interface clients.
  - Call independent services **in parallel** – e.g. with a virtual-thread executor – and give every call a timeout. Return a **partial response** when one service fails.
  - Login: `spring-boot-starter-security-oauth2-client` + `oauth2Login()`; tokens stay in the server-side session, `@RegisteredOAuth2AuthorizedClient` hands you the access token for downstream calls.
  - Harden the session cookie (`HttpOnly`, `Secure`, `SameSite`), answer `401` instead of a redirect for `/bff/**`, and enable **CSRF protection for SPAs** (cookie `XSRF-TOKEN`, header `X-XSRF-TOKEN` – Angular sends it automatically).
  - For pure routing plus token handling, **Spring Cloud Gateway** with the `TokenRelay` filter is a BFF without your own controllers.

  ```java
  try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      var accounts = executor.submit(() -> accountClient.accounts(customerId, token));
      var policies = executor.submit(() -> policyClient.policies(customerId, token));
      return DashboardView.of(accounts.get(), policies.get());
  }
  ```
quiz:
  - question: The dashboard BFF calls the account service (300 ms) and the policy service (300 ms), which don't depend on each other. How long should the user wait, roughly?
    options: [About 300 ms – the calls run in parallel, About 600 ms – calls must be sequential, About 900 ms, It depends on the number of policies only]
    answer: 0
  - question: The policy service is down. What should `GET /bff/dashboard` return?
    options: ['`500` – the whole page fails', '`200` with accounts and an indication that policies are currently unavailable', '`404`', A redirect to the login page]
    answer: 1
    explanation: A partial response keeps the important information visible. Mark the missing section explicitly (here as `unavailable`) – an empty list would wrongly say "you have no policies".
  - question: Which pair does Spring Security's CSRF protection for SPAs use by default, and which Angular supports out of the box?
    options: ['Cookie `XSRF-TOKEN`, request header `X-XSRF-TOKEN`', 'Cookie `JSESSIONID`, header `Authorization`', 'Header `Origin`, cookie `SameSite`', 'Query parameter `_csrf` on every GET']
    answer: 0
exercise:
  example: ex-webapp-bff
  title: The dashboard BFF
  task: |
    `DashboardBff` is the `GET /bff/dashboard` endpoint of a customer portal BFF. The two downstream services are given as `AccountClient` and `PolicyClient`. Implement:

    - `maskIban(iban)` – remove spaces, keep the first and last 4 characters: `"DE89 **** 3000"`.
    - `dashboard(customerId)` – call both services **in parallel** (both take 500 ms in one check) and build the `Dashboard`: one `AccountTile` per account with the masked IBAN and the total balance; one `PolicyTile` per **active** policy and the total yearly premium (`BigDecimal`).
    - If a service fails, return a partial dashboard: that section gets an empty list and a `null` total, and its name (`"accounts"`, `"policies"`) goes into `unavailable`.
  checks:
    mask-iban: '`maskIban` keeps the first and last four characters'
    shapes-accounts: Accounts become tiles with masked IBANs and a total balance
    active-policies: Only active policies are shown, with the total yearly premium
    partial-response: A failing service makes its section unavailable – the rest is still shown
    parallel-calls: Both services are called in parallel
---

# Building a BFF with Spring

The previous lesson was about *why*. Now you build the web BFF of a customer portal with the tools you already know: Spring Web MVC, `RestClient`, virtual threads and Spring Security. A BFF needs no special framework – that's part of its charm.

## The structure

```text
customer-portal-bff
├── dashboard/        DashboardController, DashboardService, DashboardView (records)
├── clients/          AccountClient, CardClient, PolicyClient (RestClient / HTTP interfaces)
├── security/         SecurityConfig (OAuth2 login, session, CSRF)
└── resources/static/ the Angular build (optional – then SPA and BFF share one origin)
```

The endpoints are named after screens, not after domain resources: `GET /bff/dashboard`, `GET /bff/policies/{number}/detail-page`, `POST /bff/claims/report`. That's deliberate – the BFF's API belongs to one frontend and changes with it. It doesn't need versioning; it's released together with the SPA.

The responses are view records designed for the screen:

```java
public record DashboardView(String greeting,
                            List<AccountTile> accounts, BigDecimal totalBalance,
                            List<PolicyTile> policies,
                            List<String> unavailable) {

    public record AccountTile(String maskedIban, String name, BigDecimal balance) {}

    public record PolicyTile(String number, String product, BigDecimal yearlyPremium) {}
}
```

## Aggregating in parallel

The account service and the policy service don't depend on each other, so call them at the same time. With virtual threads (Java 21+), blocking `RestClient` calls in parallel are cheap and the code stays readable:

```java
@Service
class DashboardService {
    private final AccountClient accountClient;
    private final PolicyClient policyClient;

    DashboardService(AccountClient accountClient, PolicyClient policyClient) {
        this.accountClient = accountClient;
        this.policyClient = policyClient;
    }

    DashboardView dashboard(String customerId, String accessToken) {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<List<Account>> accounts = executor.submit(() -> accountClient.accounts(customerId, accessToken));
            Future<List<Policy>> policies = executor.submit(() -> policyClient.policies(customerId, accessToken));
            return DashboardView.of(accounts, policies);    // waits for both, maps, marks failures
        }
    }
}
```

Three details matter in production:

- **Timeouts on every client.** The dashboard can only be as fast as its slowest service. Set connect and read timeouts (`spring.http.clients.*` properties such as `spring.http.clients.connect-timeout`, or per `RestClient`) so a hanging card service costs one second, not thirty.
- **Partial responses.** If one call fails or times out, log it with the correlation id and return the rest – with the failed section marked, so the UI can show "policies currently unavailable" instead of the misleading "you have no policies".
- **Thread-local context doesn't travel.** Code on the new threads doesn't see the `SecurityContext` or the current request. Pass what the calls need – here the access token – as parameters, as above.

> [!NOTE]
> Java's *structured concurrency* API (`StructuredTaskScope`) will make this pattern even cleaner – but in Java 25 it is still a preview feature, so this course uses executors.

The exercise below builds exactly this aggregation, including the partial response.

## Login and tokens

The BFF is the OAuth client of the identity provider (Keycloak, Entra ID …). You configured such a client in the security chapter (lesson "Tokens, OAuth 2.0 and OpenID Connect"): `spring-boot-starter-security-oauth2-client`, a registration under `spring.security.oauth2.client` with client id, the secret from the environment and the issuer URI. Only two things are BFF-specific: the client id belongs to the BFF (`customer-portal-bff`), and the `scope` list asks for the scopes of the downstream APIs it calls – e.g. `openid, profile, accounts, policies`.

Spring runs the authorization code flow, stores the tokens in the HTTP session and refreshes them when they expire. A controller gets the current access token through `@RegisteredOAuth2AuthorizedClient`:

```java
@RestController
@RequestMapping("/bff")
class DashboardController {
    private final DashboardService dashboardService;

    DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    DashboardView dashboard(@AuthenticationPrincipal OidcUser user,
                            @RegisteredOAuth2AuthorizedClient("keycloak") OAuth2AuthorizedClient client) {
        return dashboardService.dashboard(user.getSubject(), client.getAccessToken().getTokenValue());
    }
}
```

The downstream services remain resource servers that validate the JWT – they don't know or care that a BFF called them. The token never reaches the browser.

## Session, 401 and CSRF

```java
@Bean
SecurityFilterChain bff(HttpSecurity http) throws Exception {
    return http
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/", "/index.html", "/*.js", "/*.css", "/assets/**").permitAll()
                    .anyRequest().authenticated())
            .oauth2Login(Customizer.withDefaults())
            .exceptionHandling(e -> e.defaultAuthenticationEntryPointFor(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                    PathPatternRequestMatcher.withDefaults().matcher("/bff/**")))
            .csrf(csrf -> csrf.spa())
            .build();
}
```

- **`401` instead of a redirect for `/bff/**`.** An XHR call can't follow a redirect to the login page in a useful way. With a `401`, the SPA knows the session is gone and navigates the whole window to `/oauth2/authorization/keycloak`, which starts the login.
- **CSRF for SPAs.** The session cookie is sent automatically, so state-changing requests need a CSRF token. `csrf.spa()` (Spring Security 7) stores the token in a cookie `XSRF-TOKEN` that JavaScript can read and expects it back in the header `X-XSRF-TOKEN`. Angular's `HttpClient` does exactly that by default for relative URLs. On Spring Security 6 you configure `CookieCsrfTokenRepository.withHttpOnlyFalse()` and a matching request handler yourself – the reference documentation has a section "Single-Page Applications".
- **Harden the session cookie:**

```properties
server.servlet.session.cookie.http-only=true
server.servlet.session.cookie.secure=true
server.servlet.session.cookie.same-site=strict
server.servlet.session.timeout=15m
```

`SameSite=Strict` is fine when the SPA and the BFF share one origin; `Lax` is the usual default. Banks often require a short idle timeout. With more than one BFF instance, store sessions centrally with **Spring Session** (Redis or JDBC), so a user isn't logged out when the load balancer picks another instance.

## Spring Cloud Gateway as a BFF

Sometimes the frontend needs no aggregation at all – it can call the domain APIs as they are, but the tokens should still stay out of the browser. Then a gateway with OAuth2 login is enough. **Spring Cloud Gateway** with `spring-boot-starter-security-oauth2-client` logs the user in, keeps the tokens in the session and adds the access token to every proxied request with the **`TokenRelay`** filter:

```yaml
spring:
  cloud:
    gateway:
      server:
        webflux:
          routes:
            - id: accounts
              uri: http://account-service:8080
              predicates:
                - Path=/api/accounts/**
              filters:
                - TokenRelay=
            - id: policies
              uri: http://policy-service:8080
              predicates:
                - Path=/api/policies/**
              filters:
                - TokenRelay=
```

The browser sends `GET /api/accounts` with its session cookie; the gateway forwards it with `Authorization: Bearer …`. In recent Spring Cloud versions the starter is `spring-cloud-starter-gateway-server-webflux` (older versions: `spring-cloud-starter-gateway`, with routes under `spring.cloud.gateway.routes`); there is also a Web MVC variant. The two approaches mix well: gateway routes for pass-through calls, a few hand-written controllers for aggregated screens like the dashboard.

> [!TIP]
> Start with the simplest BFF that solves your problem. Token handling and one origin are worth it for almost every portal; aggregation endpoints are worth it for the screens that would otherwise need many round trips.
