---
title: Tokens, OAuth 2.0 and OpenID Connect
minutes: 10
summary: |-
  - A **JWT** is `header.payload.signature`, each part Base64URL-encoded. The payload (claims like `sub`, `exp`, `roles`) is readable by anyone – the **signature** protects it against changes.
  - **OAuth 2.0** delegates authorization: an **authorization server** issues **access tokens** to **clients**, which call **resource servers** (your APIs).
  - **OpenID Connect** (OIDC) adds authentication on top: an **ID token** says who the user is. Together they enable single sign-on.
  - For users: the **authorization code flow with PKCE**. For services: the **client credentials flow**.
  - Common identity providers in German enterprises: **Keycloak** (open source, Red Hat build) and **Microsoft Entra ID**.
  - Spring API: `oauth2ResourceServer().jwt()` plus `spring.security.oauth2.resourceserver.jwt.issuer-uri` validates tokens; web apps use `oauth2Login()`.
quiz:
  - question: Who can read the claims in the payload of a signed JWT?
    options: [Only the authorization server, Anyone who has the token – it is only Base64URL-encoded, Only clients with the secret key, Nobody – it is encrypted]
    answer: 1
    explanation: A signed JWT (JWS) is not encrypted. Never put secrets or more personal data than necessary into it.
  - question: Which OAuth 2.0 flow should a web or mobile app use to log in a user?
    options: [Resource owner password flow, Implicit flow, Authorization code flow with PKCE, Client credentials flow]
    answer: 2
  - question: What does a Spring resource server check before accepting a JWT?
    options: [Only that the token can be Base64-decoded, 'Signature (with the issuer''s public keys), issuer, expiry and other claims', The user's password, That the token is shorter than 1 KB]
    answer: 1
exercise:
  example: ex-jwt-verify
  title: Verify a JWT
  task: |
    Implement `JwtVerifier.verify(token, nowEpochSeconds)` – the core of what a resource server does with every request.
    The token is signed with HMAC-SHA256 (HS256); `sign(…)` and `claim(…)` are already there.

    1. The token must have exactly **three** parts separated by `.` – otherwise throw a `JwtException`.
    2. Compute the expected signature with `sign(header + "." + payload)` and compare it with the third part using `MessageDigest.isEqual` (constant time). Mismatch → `JwtException`.
    3. Decode the payload (`Base64.getUrlDecoder()`) and read `exp` and `sub` with `claim(json, name)`.
    4. If `exp <= nowEpochSeconds` the token has expired → `JwtException`.
    5. Return the subject (`sub`).
  checks:
    valid: A valid token returns its subject
    malformed: Tokens without exactly three parts are rejected
    signature: Changed payloads and foreign signatures are rejected
    expired: Expired tokens are rejected
---

# Tokens, OAuth 2.0 and OpenID Connect

Modern systems rarely log users in with a password per application. A central **identity provider** authenticates the user once and issues **tokens**; applications and APIs only check tokens. This lesson explains the standards behind it.

## JSON Web Tokens

A **JWT** (*JSON Web Token*, RFC 7519) is a compact, signed set of **claims**:

```text
eyJhbGciOiJSUzI1NiIsImtpZCI6ImsxIn0.eyJzdWIiOiJhZGEiLCJleHAiOjE4OTM0NTYwMDB9.SflKxwRJSMeKKF2QT4f…
└────────── header ──────────────┘ └────────── payload ─────────────────┘ └── signature ──┘
```

- **Header**: the signing algorithm (`RS256`, `ES256`, `HS256`) and the key id `kid`.
- **Payload**: claims such as `iss` (issuer), `sub` (subject = user id), `aud` (audience), `exp` (expiry), `iat` (issued at), plus custom claims like roles.
- **Signature**: computed over header and payload. Changing a single character of the payload invalidates it.

Header and payload are only **Base64URL-encoded**, not encrypted. Try it – including a forged token that gives itself the `ADMIN` role:

::tryit{security-jwt-anatomy}

The example uses **HS256**, a shared secret – simple, but everyone who can verify can also sign. Identity providers use **RS256/ES256**: they sign with a private key and publish the public keys at a **JWKS** endpoint. Your services can verify tokens but never create them.

## OAuth 2.0

**OAuth 2.0** is a framework for *delegated authorization*. Four roles:

| Role | In practice |
|---|---|
| **Resource owner** | The user (customer, clerk) |
| **Client** | The application acting for the user: Angular SPA, mobile app, web backend |
| **Authorization server** | Authenticates the user and issues tokens: Keycloak, Entra ID, Okta, Ping |
| **Resource server** | Your API, which accepts **access tokens** |

The recommended flow for users is the **authorization code flow with PKCE**:

```text
1. Client  → redirects the browser to the authorization server (/authorize, with a PKCE code challenge)
2. User    → logs in there (password + second factor) – the client never sees the password
3. AS      → redirects back to the client with a short-lived authorization code
4. Client  → exchanges code + PKCE verifier for tokens (/token)
5. Client  → calls the API with "Authorization: Bearer <access token>"
6. API     → validates the token and answers
```

For machine-to-machine calls without a user (a nightly batch calling the policy API), the **client credentials flow** is used: the service authenticates with its own credentials (secret or certificate) and gets a token. Older flows – *implicit* and *resource owner password* – are deprecated and shouldn't be used anymore.

## OpenID Connect

OAuth 2.0 alone says what a client may access, not *who* the user is. **OpenID Connect** (OIDC) adds exactly that: in addition to the access token, the client receives an **ID token** (a JWT about the user) and can call a `userinfo` endpoint. OIDC is the basis for **single sign-on**: log in once at the company's identity provider and use all applications.

In German banks and insurers you'll meet:

- **Keycloak** – open source (with a supported Red Hat build), very common for customer and employee logins,
- **Microsoft Entra ID** (formerly Azure AD) – where the company uses Microsoft 365,
- commercial products such as Ping Identity, Okta or ForgeRock, and older SAML-based systems.

## Spring as a resource server

Your REST API validates JWTs with a few lines. Dependency `spring-boot-starter-security-oauth2-resource-server` (in Boot 3: `spring-boot-starter-oauth2-resource-server`), then:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://login.example-insurance.de/realms/employees
```

```java
http
    .authorizeHttpRequests(auth -> auth
        .requestMatchers("/claims/**").hasAuthority("SCOPE_claims.read")
        .anyRequest().authenticated())
    .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
    .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
```

At startup Spring reads the issuer's metadata and public keys (JWKS). For every request it checks the **signature**, **issuer**, **expiry** (`exp`, `nbf`) and turns the `scope` claim into `SCOPE_…` authorities. Roles in other claims (Keycloak puts them under `realm_access.roles`, Entra ID under `roles`) need a small `JwtAuthenticationConverter`. Also check the **audience** (`aud`), so a token issued for another API isn't accepted.

## Spring as an OAuth2 client

A server-rendered web app (Thymeleaf) logs users in with `spring-boot-starter-security-oauth2-client` (in Boot 3: `spring-boot-starter-oauth2-client`):

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          keycloak:
            client-id: broker-portal
            client-secret: ${OIDC_CLIENT_SECRET}
            scope: openid, profile
        provider:
          keycloak:
            issuer-uri: https://login.example-insurance.de/realms/brokers
```

```java
http.oauth2Login(Customizer.withDefaults());
```

Spring runs the authorization code flow, keeps the tokens in the server-side session and gives the browser only a session cookie. For Angular or React frontends, the same pattern is recommended as **Backend for Frontend (BFF)** – tokens stay on the server instead of in the browser's JavaScript. The Web Apps chapter shows it in depth and builds one with Spring.

## Practice: verify a token

Implement the core checks of a resource server: format, signature in constant time, expiry.
