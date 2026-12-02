---
title: Security in Practice
minutes: 8
summary: |-
  - **MFA** (something you know, have, are) is standard for customers and employees in finance – usually implemented in the identity provider, not in each app.
  - **SSO** via OpenID Connect: one login for all applications; logout and session lifetime need attention.
  - Service-to-service: **client credentials** tokens or **mutual TLS** (mTLS), where both sides present certificates.
  - Test security: `@WithMockUser` for method security, `jwt()` and `user()` request post-processors for MockMvc, plus tests that forbidden access really returns 401/403.
  - **Audit logging**: who did what, when, with which result – structured, tamper-resistant, without passwords or tokens.
  - Keep secrets out of code, configure CORS and security headers, scan dependencies.
quiz:
  - question: Which combination is a real second factor in addition to a password?
    options: [A second password, A one-time code from an authenticator app or a hardware key, The user's birthday, A security question]
    answer: 1
    explanation: A second factor must come from a different category – something you have (phone, key) or something you are (fingerprint). Another thing you know isn't a second factor.
  - question: In mutual TLS (mTLS), what does the client do in addition to normal TLS?
    options: [It encrypts the payload twice, It presents its own certificate so the server can authenticate it, It sends a password in a header, It disables certificate checks]
    answer: 1
  - question: Which entry belongs in an audit log?
    options: [The password the user typed, 'User, action, affected object, timestamp and result – e.g. "clerk42 approved claim 4711 at 10:15, success"', The full access token, Nothing – audit logs are optional in finance]
    answer: 1
---

# Security in Practice

The previous lessons covered the mechanics. This lesson collects what a production system at a bank or insurer additionally needs – and how to test it.

## Multi-factor authentication

A password alone is too weak for financial data. **Multi-factor authentication** (MFA) combines factors from different categories:

- something you **know** (password, PIN),
- something you **have** (smartphone app, hardware key, banking card),
- something you **are** (fingerprint, face).

For online banking, the EU's PSD2 even requires *strong customer authentication* (two factors) for account access and payments. The most phishing-resistant options are **passkeys / FIDO2** hardware or platform authenticators; one-time codes from authenticator apps are common; SMS codes are the weakest option.

In practice, MFA is configured in the **identity provider** (Keycloak, Entra ID) – your applications receive tokens from an MFA login and can check claims such as `acr`/`amr` when an operation needs a stronger login (*step-up authentication*, e.g. before releasing a large payment).

## Single sign-on and sessions

With OpenID Connect, a user logs in once and is signed in to all applications – **single sign-on** (SSO). Things to get right:

- **Short-lived access tokens** (minutes) plus refresh tokens, so revoked users lose access quickly.
- **Logout**: ending the local session isn't enough; use the identity provider's logout (`/logout` with OIDC RP-initiated logout) so the SSO session ends too.
- **Session timeouts**: an idle timeout for clerk workstations is often a compliance requirement.

## Service-to-service authentication

Not every caller is a human. A batch job calls the policy API, the claims service calls the payment service. Options:

- **OAuth2 client credentials**: the calling service gets its own token from the identity provider – with its own scopes, so each service has least privilege. In Spring, `RestClient` can attach these tokens automatically via the OAuth2 client support.
- **Mutual TLS (mTLS)**: in normal TLS only the server shows a certificate. In mTLS, the **client presents a certificate too**, and the server only accepts certificates from trusted issuers. Common for partner interfaces and inside service meshes (Istio, Linkerd), where it's configured in the infrastructure rather than in Java code.

Never rely on "it's in the internal network, so it's safe" – *zero trust* assumes any network can be compromised.

## Testing security

Security rules are code and need tests – especially that forbidden things *are* forbidden. With `spring-security-test`:

```java
@WebMvcTest(ClaimController.class)
@Import(SecurityConfig.class)
class ClaimControllerSecurityTest {

    @Autowired MockMvcTester mvc;
    @MockitoBean ClaimService claimService;

    @Test
    void anonymousUsersGet401() {
        assertThat(mvc.post().uri("/claims/4711/approve"))
                .hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void clerksMayNotApprove() {
        assertThat(mvc.post().uri("/claims/4711/approve")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CLERK"))))
                .hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void managersMayApprove() {
        assertThat(mvc.post().uri("/claims/4711/approve")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CLAIMS_MANAGER"))))
                .hasStatusOk();
    }
}
```

The test uses `MockMvcTester`, as in the REST chapter. In older code you'll see the classic style `mvc.perform(post(…).with(jwt())).andExpect(status().isForbidden())` – the request post-processors work the same in both.

`jwt()` simulates an authenticated bearer token, `user("ada").roles("CLERK")` a form-login user, and for method security in service tests you annotate the test with `@WithMockUser(roles = "CLAIMS_MANAGER")`. Test the negative cases at least as thoroughly as the positive ones.

## Audit logging

Regulators and internal audit ask: *who* accessed or changed *what*, *when*, and was it allowed? An audit log answers that:

```text
2026-11-30T10:15:03Z user=clerk42 action=APPROVE_CLAIM object=claim/4711 result=SUCCESS ip=10.1.2.3
2026-11-30T10:16:11Z user=clerk42 action=READ_POLICY  object=policy/KFZ-1001 result=DENIED
```

- Log **security-relevant events**: logins and failed logins, permission changes, access to sensitive data, approvals, payments.
- Use a **structured** format (JSON) and send it to a central, tamper-resistant store, separate from the application.
- **Never** log passwords, tokens, full card numbers or unnecessary personal data.
- Spring Security publishes authentication events (`AuthenticationSuccessEvent`, `AuthorizationDeniedEvent`) that you can listen to; Hibernate **Envers** keeps a history of entity changes in the database.

## More essentials

- **Secrets** (DB passwords, client secrets) come from the environment or a vault – never from Git (see the Environments chapter, lesson "Secrets, Pipelines and the Frontend").
- **CORS**: if a browser app on another origin calls your API, allow exactly that origin – not `*` with credentials.
- **Security headers** (HSTS, Content-Security-Policy, X-Content-Type-Options): Spring Security sets sensible defaults.
- **Dependencies**: scan them (OWASP Dependency-Check, Dependabot, Renovate, your registry's scanner) and update regularly – many incidents exploit known, already-fixed vulnerabilities.
- **Error messages**: no stack traces to clients; `ProblemDetail` with a neutral message and a correlation id for the logs.
