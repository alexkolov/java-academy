---
title: Same Origin and CORS
minutes: 10
summary: |-
  - An **origin** is scheme + host + port. The browser's **same-origin policy** stops JavaScript from reading responses from other origins.
  - **CORS** lets a server opt in: it answers with `Access-Control-Allow-Origin` (and friends) for the origins it trusts.
  - **Simple requests** (`GET`/`HEAD`/`POST` with form or text content, no custom headers) are sent directly; everything else – JSON, `PUT`, `DELETE`, `Authorization` – gets an `OPTIONS` **preflight** first.
  - Cookies cross origins only with `credentials: 'include'` / `withCredentials` **and** `Access-Control-Allow-Credentials: true` – never together with `*`.
  - Spring: `@CrossOrigin`, `WebMvcConfigurer.addCorsMappings`, or with Spring Security `http.cors(...)` plus a `CorsConfigurationSource` bean.
  - Best rule: serve SPA and API from **one origin** and you need no CORS at all. CORS is not authentication and doesn't protect your server – the browser enforces it.
quiz:
  - question: Which pair of URLs has the same origin?
    options: ['`https://portal.example-bank.de` and `https://api.example-bank.de`', '`https://portal.example-bank.de/app` and `https://portal.example-bank.de:443/api`', '`http://portal.example-bank.de` and `https://portal.example-bank.de`', '`https://portal.example-bank.de` and `https://portal.example-bank.de:8443`']
    answer: 1
    explanation: The path doesn't count, and `443` is the default port of `https`. Different scheme, host or port means a different origin.
  - question: An Angular app sends `PUT /api/policies/P-1` with a JSON body to an API on another origin. What does the browser do first?
    options: [Nothing special – it sends the PUT, 'It sends an `OPTIONS` preflight with `Access-Control-Request-Method: PUT` and waits for the answer', It converts the request to a POST, It asks the user for permission]
    answer: 1
  - question: 'Why is `Access-Control-Allow-Origin: *` together with `Access-Control-Allow-Credentials: true` forbidden?'
    options: [It would make responses too large, Any website could then make requests with the logged-in user's cookies and read the answers, It disables HTTPS, It is allowed – Spring just warns]
    answer: 1
  - question: Which statement about CORS is true?
    options: [CORS protects the API against attackers using curl, CORS replaces authentication for browser apps, The browser enforces CORS – the server still receives simple requests from other origins, CORS is only relevant for mobile apps]
    answer: 2
exercise:
  example: ex-webapp-cors
  title: Decide a preflight
  task: |
    `CorsPolicy` is a small version of Spring's `CorsConfiguration`. Implement it:

    - `needsPreflight(method, contentType, headers)` – `false` only for simple requests: `GET`, `HEAD` or `POST`; content type `null` or `application/x-www-form-urlencoded`, `multipart/form-data`, `text/plain` (ignore parameters such as `; charset=UTF-8` and case); extra headers only `Accept`, `Accept-Language`, `Content-Language`.
    - `preflight(origin, method, requestHeaders)` – an empty map if the origin is not **exactly** allowed, the method is not allowed or a requested header is not allowed (header names are case-insensitive; `"*"` allows any origin or header). Otherwise the `Access-Control-Allow-*` and `Access-Control-Max-Age` headers as described in the code.
    - The constructor rejects `"*"` as origin together with `allowCredentials = true` with an `IllegalArgumentException`.
  checks:
    simple-or-preflight: '`needsPreflight` tells simple requests from preflighted ones'
    allows-exact-origin: An allowed origin gets the right `Access-Control-*` headers
    rejects-other-origins: Other schemes, ports, look-alike hosts and missing origins are rejected
    methods-and-headers: Disallowed methods and headers are rejected; header names are case-insensitive
    credentials: Credentials are announced only when allowed – and never with `*`
---

# Same Origin and CORS

Sooner or later, every team with a browser frontend sees this message in the console: *"has been blocked by CORS policy"*. The usual reaction is to search the web and paste `allowedOrigins("*")` into the backend. This lesson explains what the browser actually protects, how CORS works – and why the best CORS configuration is often none at all.

## What is an origin?

An **origin** is the combination of **scheme**, **host** and **port** of a URL. The path doesn't count.

| URL | Origin |
|---|---|
| `https://portal.example-bank.de/dashboard` | `https://portal.example-bank.de:443` |
| `https://portal.example-bank.de/api/accounts` | the same |
| `http://portal.example-bank.de/` | other scheme → other origin |
| `https://portal.example-bank.de:8443/` | other port → other origin |
| `https://api.example-bank.de/` | other host → other origin |
| `http://localhost:4200` vs `http://localhost:8080` | other port → other origin |

::tryit{webapp-origins}

Don't confuse origin with **site**: `portal.example-bank.de` and `api.example-bank.de` are different origins but the same site (same registrable domain). Cookies with `SameSite` work on sites; CORS works on origins.

## The same-origin policy

Your online-banking tab is logged in; its session cookie sits in the browser. Now you open a malicious page in another tab. If its JavaScript could call `https://portal.example-bank.de/api/accounts` and read the response, it could read your balances – the browser would even attach your cookie.

The **same-origin policy** prevents that: JavaScript may send requests to other origins in some cases, but it may **not read the response** unless the other origin explicitly allows it. That's the browser protecting the *user*, not your server.

## CORS: the server opts in

**CORS** (*Cross-Origin Resource Sharing*) is the standard way for a server to say "this origin may read my responses". The browser adds an `Origin` header to cross-origin requests, and the server answers with `Access-Control-*` headers:

```text
GET /api/accounts HTTP/1.1
Host: api.example-bank.de
Origin: https://portal.example-bank.de

HTTP/1.1 200 OK
Access-Control-Allow-Origin: https://portal.example-bank.de
Vary: Origin
Content-Type: application/json
```

If `Access-Control-Allow-Origin` is missing or names another origin, the browser hides the response from the JavaScript code and reports the CORS error. Note the order: the request *was* processed and the server *did* answer. Only the reading is blocked. (`Vary: Origin` tells caches that the answer depends on the `Origin` header.)

## Simple and preflighted requests

Some requests have always been possible across origins – an HTML form can post to any server. For those, CORS doesn't add a round trip. A request is **simple** if:

- the method is `GET`, `HEAD` or `POST`,
- the `Content-Type` is `application/x-www-form-urlencoded`, `multipart/form-data` or `text/plain` (or there is no body),
- it sets no other headers than a few safelisted ones (`Accept`, `Accept-Language`, `Content-Language`).

Everything else gets a **preflight**: before the real request, the browser sends an `OPTIONS` request and asks for permission.

```text
OPTIONS /api/policies/P-1 HTTP/1.1
Origin: https://portal.example-insurance.de
Access-Control-Request-Method: PUT
Access-Control-Request-Headers: content-type, authorization

HTTP/1.1 200 OK
Access-Control-Allow-Origin: https://portal.example-insurance.de
Access-Control-Allow-Methods: GET, POST, PUT, DELETE
Access-Control-Allow-Headers: content-type, authorization
Access-Control-Max-Age: 3600
```

Only if the answer allows origin, method and headers does the browser send the real `PUT`. A typical SPA request – JSON body, or an `Authorization: Bearer …` header – is never simple, so expect a preflight for almost every call. `Access-Control-Max-Age` lets the browser cache the answer and saves round trips.

| Header | Meaning |
|---|---|
| `Access-Control-Allow-Origin` | The origin that may read the response (or `*` for any) |
| `Access-Control-Allow-Methods` | Methods allowed in the real request (preflight answer) |
| `Access-Control-Allow-Headers` | Request headers allowed in the real request (preflight answer) |
| `Access-Control-Allow-Credentials` | `true` if cookies may be sent and the response read |
| `Access-Control-Expose-Headers` | Response headers JavaScript may read beyond the basic ones, e.g. `Location`, `ETag` |
| `Access-Control-Max-Age` | Seconds the browser may cache the preflight answer |

## Credentials

By default, cross-origin requests from JavaScript carry **no cookies**. The frontend has to ask for them (`fetch(url, { credentials: 'include' })`, Angular `HttpClient` with `withCredentials: true`), and the server has to agree with `Access-Control-Allow-Credentials: true`. Then `Access-Control-Allow-Origin` must name the exact origin – browsers reject `*` together with credentials. Otherwise every website on the internet could act with the user's session.

## CORS in Spring

For a single controller, an annotation is enough:

```java
@RestController
@RequestMapping("/api/policies")
@CrossOrigin(origins = "https://portal.example-insurance.de")
class PolicyController { … }
```

Central configuration is better – one place to review:

```java
@Configuration
class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("https://portal.example-insurance.de")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("Content-Type", "Authorization")
                .exposedHeaders("Location", "ETag")
                .maxAge(3600);
    }
}
```

With **Spring Security**, the preflight must be handled *before* authentication – an `OPTIONS` request carries no token or cookie and would otherwise be answered with `401`. Enable CORS in the filter chain and provide the configuration as a `CorsConfigurationSource` bean:

```java
@Bean
SecurityFilterChain api(HttpSecurity http) throws Exception {
    return http
            .cors(Customizer.withDefaults())        // uses the CorsConfigurationSource bean
            .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
            .oauth2ResourceServer(rs -> rs.jwt(Customizer.withDefaults()))
            .build();
}

@Bean
CorsConfigurationSource corsConfigurationSource(@Value("${portal.origin}") String portalOrigin) {
    var config = new CorsConfiguration();
    config.setAllowedOrigins(List.of(portalOrigin));     // per environment: dev, test, prod
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
    config.setAllowedHeaders(List.of("Content-Type", "Authorization"));
    config.setMaxAge(3600L);
    var source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/api/**", config);
    return source;
}
```

Spring rejects `allowCredentials(true)` together with `allowedOrigins("*")` at startup. `allowedOriginPatterns("*")` gets around that check – and recreates exactly the hole the browser rule is meant to close. Don't.

## Rules for real projects

- **Prefer one origin.** Serve the SPA and `/api` under the same host (previous lesson). No CORS configuration means nothing to get wrong, and no preflight round trips.
- **If you need CORS, allow exact origins**, configured per environment. Never reflect whatever `Origin` the request sends.
- **Never `*` with credentials** – and avoid `*` for any API that is not truly public.
- **CORS is not access control.** `curl`, Postman and server-to-server calls ignore it. Every request still needs authentication and authorization.
- **CORS doesn't stop CSRF.** A simple `POST` from another site still reaches your server and executes – the attacker just can't read the answer. If your API authenticates with cookies, you need CSRF protection (security chapter). The BFF lessons come back to this.

> [!WARNING]
> A CORS error in the browser is a symptom, not a bug in CORS. First ask whether the frontend should call that origin at all – often the fix is a proxy route, not a wider CORS rule.
