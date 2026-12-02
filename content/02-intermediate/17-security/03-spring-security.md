---
title: Spring Security Architecture
minutes: 9
summary: |-
  - Add `spring-boot-starter-security` and every endpoint requires authentication – secure by default.
  - Spring Security is a chain of **servlet filters** in front of your controllers; you configure it with a `SecurityFilterChain` bean and the lambda DSL of `HttpSecurity`.
  - Authentication mechanisms: **form login** (browser, session cookie), **HTTP Basic**, **OAuth2/JWT** (tokens), client certificates.
  - Users come from a `UserDetailsService` (database, LDAP) or an external identity provider; the result is an `Authentication` in the `SecurityContext`.
  - Authorization: URL rules with `requestMatchers(…).hasRole(…)` and method rules with `@PreAuthorize` (needs `@EnableMethodSecurity`).
  - Sessions need **CSRF** protection; stateless token APIs usually disable it.
quiz:
  - question: What happens after adding `spring-boot-starter-security` without any configuration?
    options: [Nothing changes until you configure it, Every endpoint requires authentication, Only POST endpoints are protected, All endpoints are public but logged]
    answer: 1
  - question: Where does Spring Security check requests?
    options: [In a chain of servlet filters before the request reaches your controller, In the database, In the browser, In the JVM's class loader]
    answer: 0
  - question: Why is CSRF protection important for session-cookie-based logins but usually disabled for stateless APIs with bearer tokens?
    options: ['The browser sends cookies automatically with every request, even ones triggered by other sites – a bearer token must be added explicitly', CSRF is only a problem with HTTP Basic, Tokens are encrypted and cookies are not, Stateless APIs never accept POST requests]
    answer: 0
---

# Spring Security Architecture

**Spring Security** is the standard for authentication and authorization in Spring applications. It is powerful – and often perceived as magic. Once you understand its architecture, the magic disappears.

## Secure by default

Add the starter:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

Restart the application and every endpoint requires a login. Spring Boot creates a default user `user` with a random password printed in the log. That's only for trying it out – but it shows the principle: **everything is protected unless you allow it**.

## The filter chain

Spring Security plugs into the servlet container as a chain of **filters** that every request passes *before* it reaches the `DispatcherServlet` and your controllers:

```text
HTTP request
  → … → CsrfFilter → (authentication filters: form login, Basic, bearer token …)
  → ExceptionTranslationFilter → AuthorizationFilter → DispatcherServlet → your controller
```

1. An **authentication filter** extracts credentials (form fields, a `Basic` header, a `Bearer` token) and asks an `AuthenticationManager` to check them.
2. On success, the result – an `Authentication` with the user's name and **authorities** (roles) – is stored in the `SecurityContext` for this request (and in the session for form login).
3. The **authorization filter** checks the URL rules. Missing authentication leads to `401` (or a redirect to the login page), missing rights to `403`.

## Configuring the chain

You describe the chain with a `SecurityFilterChain` bean:

```java
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health", "/public/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/claims/*/approve").hasRole("CLAIMS_MANAGER")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(Customizer.withDefaults())
            .logout(Customizer.withDefaults());
        return http.build();
    }
}
```

Rules are checked **in order**, the first match wins – so specific rules first, `anyRequest()` last. `hasRole("ADMIN")` checks for the authority `ROLE_ADMIN`.

## Where users come from

For form login and HTTP Basic, Spring Security loads users through a `UserDetailsService` and checks the password with the `PasswordEncoder` from the previous lesson:

```java
@Bean
UserDetailsService users(UserAccountRepository accounts) {
    return username -> accounts.findByUsername(username)
            .map(account -> User.withUsername(account.username())
                    .password(account.passwordHash())          // e.g. {bcrypt}$2a$10$…
                    .roles(account.roles().toArray(String[]::new))
                    .build())
            .orElseThrow(() -> new UsernameNotFoundException(username));
}
```

In enterprises, users more often come from **LDAP/Active Directory** (`spring-security-ldap`) or – most common for new applications – from an external **identity provider** via OAuth 2.0 / OpenID Connect (next lesson).

To get the current user in a controller:

```java
@GetMapping("/me")
public String me(@AuthenticationPrincipal UserDetails user) {
    return user.getUsername();
}
```

## Authentication mechanisms

| Mechanism | How it works | Typical use |
|---|---|---|
| **Form login** + session | Login page, then a session cookie (`JSESSIONID`) | Server-rendered web apps (Thymeleaf) |
| **HTTP Basic** | Username and password in the `Authorization` header of every request | Simple technical clients, internal tools – only over TLS |
| **Bearer token (JWT)** | A token from an identity provider in the `Authorization` header | REST APIs, SPAs, mobile apps, service-to-service |
| **OAuth2 login** | Redirect to the identity provider, then a session | Web apps with single sign-on |
| **Client certificate (mTLS)** | The TLS handshake proves the client's identity | Service-to-service, partner interfaces |

## Sessions, stateless APIs and CSRF

With form login, the server keeps a **session**, and the browser sends the session cookie automatically – with *every* request to your domain, even if another website triggered it. That's the basis of **CSRF** (*cross-site request forgery*): a malicious page makes the victim's browser submit a transfer form. Spring Security therefore requires a **CSRF token** for state-changing requests (POST, PUT, DELETE); Thymeleaf forms include it automatically.

A REST API secured with bearer tokens is usually **stateless**: no session, the token is added explicitly by the client and isn't sent automatically by the browser. There, CSRF protection is typically switched off:

```java
http
    .csrf(csrf -> csrf.disable())
    .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
    .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
```

> [!WARNING]
> Only disable CSRF when you don't use cookies for authentication. Disabling it in a session-based web app because "the form didn't work" opens a real vulnerability.

## Method security

URL rules are coarse. For fine-grained checks, annotate service methods (requires `@EnableMethodSecurity`):

```java
@PreAuthorize("hasRole('CLAIMS_MANAGER')")
public void approve(long claimId) { … }

@PreAuthorize("#customerId == authentication.principal.claims['customer_id']")
public List<PolicyResponse> policiesOf(long customerId) { … }
```

The second rule prevents the classic *broken access control* bug: a customer may only read *their own* policies, even if they change the id in the URL. Object-level checks like this are essential – a role alone doesn't protect individual records.
