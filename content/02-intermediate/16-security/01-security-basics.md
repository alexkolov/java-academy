---
title: Security Basics
minutes: 8
summary: |-
  - Security protects **confidentiality**, **integrity** and **availability** (CIA) of data and systems.
  - **Authentication** answers "who are you?" (401 Unauthorized if missing); **authorization** answers "what may you do?" (403 Forbidden).
  - The **OWASP Top 10** lists the most critical web application risks – broken access control, injection, cryptographic failures, misconfiguration and vulnerable dependencies are among them.
  - **Defense in depth**: several independent layers (network, gateway, application, database), least privilege, secure defaults.
  - In German finance, regulation makes security an audit topic: the EU's **DORA** (since January 2025) and BaFin's requirements demand access control, logging and managed IT risks.
quiz:
  - question: A logged-in clerk calls an endpoint that only managers may use. Which status code fits?
    options: ['`401 Unauthorized`', '`403 Forbidden`', '`404 Not Found`', '`500 Internal Server Error`']
    answer: 1
    explanation: The user is authenticated, so it's not a 401. They are not authorized for this action – 403.
  - question: Which question does authentication answer?
    options: [What may this user do?, Who is this user?, How fast is the system?, Which data is encrypted?]
    answer: 1
  - question: What does "defense in depth" mean?
    options: [Using the strongest single firewall, 'Several independent protection layers, so one failure doesn''t expose everything', Hiding the source code, Encrypting data twice]
    answer: 1
---

# Security Basics

A bank's backend holds account balances and payment data; an insurer's holds health information and claims. A security incident there means financial loss, regulatory consequences and lost trust. Security is not a feature you add at the end – it's part of every design decision. This chapter focuses on the topic you'll implement most often: **authentication**.

## What we protect: CIA

| Goal | Meaning | Example of a violation |
|---|---|---|
| **Confidentiality** | Only authorised people can read data | A customer sees another customer's policies |
| **Integrity** | Data can't be changed unnoticed or without permission | A manipulated transfer amount |
| **Availability** | The system works when it's needed | The online banking is down after an attack |

Accountability is often added as a fourth goal: every relevant action can be traced to a person – which is why audit logs matter so much in finance.

## Authentication and authorization

Two terms you must keep apart:

- **Authentication** (*AuthN*): *Who are you?* The user or system proves its identity – with a password, a token, a certificate, a second factor.
- **Authorization** (*AuthZ*): *What may you do?* Based on the identity, roles and context, the system decides whether an action is allowed.

HTTP has a status code for each failure: **`401 Unauthorized`** means "not (successfully) authenticated" (despite its name), **`403 Forbidden`** means "authenticated, but not allowed".

A third building block is **accounting/auditing**: recording who did what, when. The rest of this chapter covers how to authenticate users and services in Spring; authorization appears where it's needed.

## The OWASP Top 10

The **OWASP** (Open Worldwide Application Security Project) publishes the **Top 10** most critical risks for web applications, updated every few years. Some that you'll meet as a Java developer:

| Risk | What it means | Typical protection |
|---|---|---|
| **Broken access control** | Users can act outside their permissions, e.g. read `/accounts/4711` of someone else | Check permissions on the server for every request and every object |
| **Injection** | Input becomes code – SQL, JPQL, LDAP, shell | Prepared statements, parameters, validation |
| **Cryptographic failures** | Sensitive data unencrypted or weakly hashed | TLS everywhere, strong password hashes, no home-made crypto |
| **Security misconfiguration** | Debug endpoints open, default passwords, verbose errors | Secure defaults, hardened configuration, reviews |
| **Vulnerable components** | Libraries with known vulnerabilities | Dependency scanning, regular updates |
| **Authentication failures** | Weak passwords, no brute-force protection, session problems | Proven frameworks, MFA, rate limiting |

> [!TIP]
> Most of these are not solved by clever code but by **not writing security code yourself**: use Spring Security, the database's prepared statements and the JDK's crypto – and keep them up to date.

## Defense in depth and least privilege

No single measure is perfect. **Defense in depth** stacks independent layers so that one failure doesn't expose everything:

```text
Internet → WAF / API gateway → TLS → authentication → authorization in the service
         → validated input → least-privilege DB user → encrypted storage → audit log
```

Two principles go with it:

- **Least privilege**: every user, service and database account gets only the rights it needs. The policy service's DB user can't drop tables; a clerk can't approve their own claims.
- **Secure defaults**: everything is denied unless explicitly allowed. Spring Security works this way – once added, every endpoint requires authentication.

## Regulation in German finance

Banks and insurers are regulated, and IT security is part of supervision:

- **DORA** (Digital Operational Resilience Act), an EU regulation applying since **17 January 2025**, requires financial companies to manage ICT risks: access control, logging, incident reporting, resilience testing and control of IT service providers.
- **BaFin**, the German supervisory authority, sets out its expectations in circulars such as **MaRisk** and the IT requirements for banks (BAIT) and insurers (VAIT); for companies covered by DORA, DORA's rules now largely take their place.
- **GDPR** (DSGVO) protects personal data – health data in insurance needs particular care.

For you as a developer this means: security requirements are concrete and audited. Expect reviews, penetration tests and questions like "who could access this data and is it logged?" – and design for them from the start.
