---
title: What Environments Are For
minutes: 8
summary: |-
  - An **environment** is one complete, separate installation of your application with its own servers, database, configuration and users.
  - Typical landscape: **local** → **dev** → **test / integration** → **staging / pre-production** (acceptance, in German projects often *Abnahme*) → **production**.
  - Environments exist to reduce risk: every change is tested against real integrations and accepted by the business before customers see it.
  - **Build once, deploy many**: the same artifact is *promoted* from stage to stage; only the configuration differs.
  - In regulated finance (DORA, BaFin requirements, GDPR) environments also enforce **segregation of duties**, the **four-eyes principle** and **no real customer data outside production**.
quiz:
  - question: In which environment does the business department usually accept a release before it goes live?
    options: [Local, Staging / pre-production (acceptance), Production, The developer's IDE]
    answer: 1
    explanation: Staging – also called pre-production, UAT or *Abnahme* – mirrors production as closely as possible, so the acceptance test is meaningful.
  - question: A tester wants a copy of the production database with real customer data in the test environment. What is the right answer?
    options: [Fine if the test environment has a password, Fine for a few days, 'No – use synthetic or anonymized data; real personal data stays in production', Only if the developer deletes it afterwards]
    answer: 2
    explanation: Test environments have more users and weaker controls. GDPR and banking supervision require that personal data is only processed where it is needed and protected.
  - question: Which rule does the four-eyes principle enforce for a production deployment?
    options: [Two developers write the code together, Someone other than the author must approve the change, Production needs two servers, Every deployment is done twice]
    answer: 1
---

# What Environments Are For

In the deployment chapter you met the idea: a change goes through **dev → test → staging → production** before users see it, and the *same* artifact is promoted from one to the next. This chapter goes deeper – what each environment is for, what differs between them, and how you switch your application from one to the other without changing a line of code.

## One application, many installations

An **environment** is a complete, separate installation of your system: its own servers or Kubernetes namespace, its own database, its own connections to other systems, its own users and permissions. A typical landscape at an insurer looks like this:

| Environment | Who uses it | What runs there |
|---|---|---|
| **local** | You | The app on your laptop, a database in Docker Compose, stubs for other systems |
| **dev** | The team | The latest build of the main branch, deployed automatically on every merge |
| **test / integration** | Testers, other teams | A tested release, connected to the *test* versions of partner systems (payments, CRM, mainframe) |
| **staging / pre-production** | Business department, operations | A release candidate on production-like infrastructure for acceptance tests (*Abnahme*), load tests and rehearsing the go-live |
| **production** | Customers, call center | The real system with real money and real data |

Names vary – you'll hear *INT*, *QA*, *UAT* (user acceptance test), *PREPROD*, *E2E* – but the idea is always the same: each stage is a little closer to production and a little stricter.

## Why not deploy straight to production?

Because mistakes in production are expensive. A wrong premium calculation, a transfer booked twice or a claims portal that is down on a Monday morning costs money, reputation and possibly a report to the supervisor. Every environment answers one question before the next stage:

- **local / dev**: does it compile, do the unit tests pass, does it start?
- **test**: does it work together with the real interfaces of other systems?
- **staging**: does the business department accept it? Does it hold the load? Does the migration work on a copy of the production schema?
- **production**: only what passed all of this.

## Build once, promote many times

The artifact – a JAR or a container image with a fixed version and digest – is built **once** by the pipeline. Deploying to the next environment means *promoting* exactly that artifact. If you rebuilt it for production, you'd ship something nobody tested: another compiler run, another dependency resolved in the meantime, another commit sneaked in.

The simulation shows promotion with two typical gates: the previous stage must run the same digest, and production needs an approval from a second person. Change the approver or the digest and watch what gets blocked.

::tryit{env-promotion}

## Environments in regulated finance

Banks and insurers are supervised (BaFin, the European Central Bank) and must follow rules like MaRisk and the supervisory IT requirements BAIT/VAIT – since January 2025 largely superseded by the EU's **Digital Operational Resilience Act (DORA)** – and the **GDPR**. For environments this means in practice:

- **Segregation of duties**: developers build and test, but they don't have write access to production. Deployments run through the pipeline or operations.
- **Four-eyes principle**: every change to production is approved by someone who didn't write it – usually through a pull request review plus a release approval.
- **Change management**: production changes are documented and traceable – which version, who approved it, when it was deployed.
- **No real customer data outside production**: test environments use **synthetic** data or data that was **anonymized** so that no person can be identified. Copying production data "just to test quickly" is a compliance incident.
- **Separate credentials**: every environment has its own database users, certificates and API keys. A test system must never be able to reach production.

> [!NOTE]
> These rules feel slow at first, but they are why you can deploy confidently. When something goes wrong, the audit trail tells you exactly which change caused it – and the next lessons show how good tooling makes most of it automatic.

## Parity – similar, but not identical

The closer an environment is to production, the more meaningful its tests. Aim for **parity**: the same Java version, the same database product and version (PostgreSQL in Docker locally, not a different database), the same container image. What deliberately differs – size, data, credentials, URLs – is configuration. The next lesson looks at exactly that list.
