---
title: The Backend for Frontend Pattern
minutes: 10
summary: |-
  - A **Backend for Frontend** (BFF) is a backend built for exactly one user experience – the web portal, the mobile app – and usually owned by that frontend's team.
  - It solves the problems of one general-purpose API for all clients: over- and under-fetching, chatty call chains over slow networks, coupled release cycles, and OAuth tokens in the browser.
  - Its jobs: **aggregate and shape** data from downstream services into view models, translate protocols, keep **tokens on the server** (the browser gets only an `HttpOnly`, `Secure`, `SameSite` session cookie), handle CSRF and caching.
  - What doesn't belong in a BFF: **business rules** – premiums, limits, eligibility stay in the domain services, or two BFFs will compute different answers.
  - Costs: an extra hop, an extra service to run, some duplication between BFFs.
  - An **API gateway** handles cross-cutting concerns for all clients; a BFF is client-specific. **GraphQL** lets the client choose fields – it can replace or live inside a BFF.
quiz:
  - question: What is the defining property of a Backend for Frontend?
    options: [It is one API shared by all clients, It serves exactly one frontend experience and is shaped by that frontend's needs, It replaces the database, It runs inside the browser]
    answer: 1
  - question: A BFF for the customer portal and one for the mobile app both need the maximum coverage a customer may choose. Where should that rule live?
    options: [In both BFFs – each frontend team knows best, In the domain service (e.g. the tariff service) that both BFFs call, In the Angular app, In the API gateway]
    answer: 1
    explanation: Business rules in BFFs drift apart – the web portal and the app would soon quote different limits. BFFs shape and combine data; they don't decide.
  - question: How does a BFF keep OAuth tokens away from the browser's JavaScript?
    options: [It stores them in `localStorage`, It keeps them in its server-side session and gives the browser only an `HttpOnly` session cookie, It encrypts them in the URL, It sends them in every JSON response]
    answer: 1
  - question: What distinguishes a BFF from an API gateway?
    options: [Nothing – the terms are synonyms, The gateway handles cross-cutting concerns such as routing and rate limiting for all clients; a BFF is built for one client and shapes data for its screens, A BFF only works with GraphQL, An API gateway is always owned by the frontend team]
    answer: 1
---

# The Backend for Frontend Pattern

Picture the start page of an insurer's or bank's customer portal: greeting, accounts with balances, credit cards, insurance policies with their premiums, open claims, unread documents. Behind it are five services owned by five teams. Who puts the page together – the browser, or a backend? This lesson is about a pattern that answers that question for most modern portals: the **Backend for Frontend**.

## One API for everyone

The classic approach: each domain service publishes a general-purpose REST API, and every client uses it – the Angular portal, the iOS and Android apps, broker platforms, partner systems. It sounds efficient. In practice, every client struggles in its own way:

- **Over-fetching.** `GET /policies` returns the full policy with 40 fields, history and tariff details. The dashboard tile shows three of them. On a phone, every kilobyte costs time.
- **Under-fetching and chatty calls.** The dashboard needs the customer first, then accounts, policies and claims, then a balance per account. That's several sequential rounds over the mobile network, each with 100 ms or more of latency.
- **Coupled release cycles.** The app team needs one extra field. The policy team has its own backlog, and changing a shared API needs a review with every consumer. Frontend features wait for backend releases.
- **Tokens in the browser.** If the SPA calls five APIs directly, it needs an OAuth access token in JavaScript – where any cross-site scripting (XSS) bug can steal it.
- **Many origins.** Five APIs on five hosts means five CORS configurations.

The simulation compares loading the dashboard directly from the general-purpose APIs with loading it from one backend that does the work inside the data center:

::tryit{webapp-bff-round-trips}

Change `mobileRoundTripMs` to 40 (good Wi-Fi) or 300 (a train in a tunnel) and watch how much the number of sequential round trips matters.

## The pattern

The idea came from **SoundCloud** in the early 2010s, during its move to microservices; Phil Calçado described it, and **Sam Newman** made it widely known in 2015 as *Backends For Frontends*. The core is one sentence:

> Build one backend per user experience, and let the team that builds the frontend own it.

```text
  Angular portal          iOS / Android app        Broker platform
        │                        │                        │
   Web BFF (portal team)   Mobile BFF (app team)   Partner API (public, versioned)
        │                        │                        │
        └────────────┬───────────┴────────────┬───────────┘
              Account service · Card service · Policy service · Claims service
```

"Per user experience" doesn't mean "per technology". The web portal and the mobile app have different screens, network conditions and release cycles, so they get different BFFs. The iOS and Android apps show the same screens and usually share one. Partners get a stable, documented, versioned API – that's a product, not a BFF.

Ownership is the important part. The portal team can add a field to `/bff/dashboard` on the same day it adds the tile to the page – both in one pull request, released together. The domain teams keep their general, stable APIs and don't have to know every screen.

## What a BFF does

- **Aggregates.** One request from the browser (`GET /bff/dashboard`) becomes several downstream calls – in parallel where possible – inside the data center, where latency is a few milliseconds.
- **Shapes.** It turns full representations into a view model for one screen: only active policies, masked IBANs, totals, labels in the user's language. The browser gets a small JSON document that maps 1:1 to the UI.
- **Translates protocols.** Downstream may speak SOAP (the core banking system), gRPC, messaging or a mainframe adapter; the frontend sees plain JSON over HTTP.
- **Handles tokens.** The BFF acts as the OAuth client: it runs the login with the identity provider, keeps access and refresh tokens in its **server-side session**, and attaches the access token to downstream calls. The browser only receives a session cookie that JavaScript can't read (`HttpOnly`), that travels only over HTTPS (`Secure`) and not on cross-site requests (`SameSite`). The IETF draft *OAuth 2.0 for Browser-Based Applications* recommends exactly this architecture for applications with sensitive data – like online banking.
- **Protects the session.** Because the session is a cookie, the BFF must enforce **CSRF** protection for state-changing requests.
- **Caches and degrades gracefully.** Reference data (product names, branch list) can be cached. If the card service is down, the dashboard still shows accounts and policies, with a "cards currently unavailable" hint – instead of an error page.
- **Serves the SPA** (optionally) – then portal and BFF share one origin and CORS disappears.

## What doesn't belong in a BFF

A BFF is presentation logic on the server. It decides **how** data is shown, not **what is true**:

| Belongs in the BFF | Belongs in the domain service |
|---|---|
| Combine accounts and policies into one dashboard | Calculate the premium of a policy |
| Show only active policies on the start page | Decide whether a policy can be cancelled |
| Mask the IBAN, format dates for the UI | Check transfer limits and account coverage |
| Translate status codes into UI texts | Validate a claim and decide on payment |
| Call services in parallel, apply timeouts | Keep audit logs of business decisions |

The warning sign: two BFFs implementing the same rule. Sooner or later the web portal and the app will quote different premiums – in a regulated business, that's an incident, not a cosmetic bug. Authorization checks also remain in the domain services: the BFF may hide a button, but the policy service must still refuse to show another customer's contract.

## Trade-offs

- **An extra hop.** Every request passes one more service. Inside a data center that costs a few milliseconds; the round trips it saves on the mobile network usually win by far.
- **One more service to run.** It needs monitoring, scaling, security updates and an on-call owner. A frontend team has to be able and willing to run a backend.
- **Duplication.** Two BFFs may both call the account service and map similar data. That's acceptable for shaping code; if real logic starts to repeat, move it down into a domain service or a shared library.
- **The BFF on the critical path.** If it's down, the whole portal is down. Run several instances, keep it stateless where possible (a shared session store such as Spring Session with Redis or JDBC), and set timeouts on every downstream call.

For a single small application with one frontend and one backend, the backend already *is* the BFF – don't add a layer for the sake of the pattern.

## BFF, API gateway, GraphQL

These three are often mixed up:

| Aspect | API gateway | BFF | GraphQL |
|---|---|---|---|
| Serves | All clients | One frontend experience | Any client that writes queries |
| Typical jobs | Routing, TLS, rate limiting, token validation, logging | Aggregation and shaping for one UI, token handling, session | Client chooses fields and combines data in one query |
| Owned by | Platform team | Frontend team | API or frontend team |
| Contains screen logic | No | Yes | Partly – in the queries |

They combine well: the gateway sits at the edge, routes `/portal/**` to the web BFF and `/app/**` to the mobile BFF. And a BFF can itself offer a GraphQL endpoint (Spring for GraphQL) instead of hand-written view endpoints, so the frontend team writes queries rather than new endpoints. GraphQL answers *over- and under-fetching*; it doesn't answer *tokens in the browser* or *who owns the API* – a BFF does.

> [!NOTE]
> You saw the BFF briefly in the security chapter: it's the recommended way to log users of an Angular or React app in with OpenID Connect. The next lesson builds one with Spring.
