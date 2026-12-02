---
title: Why and What to Test
minutes: 8
summary: |-
  - Automated tests check that the code does what it should – today and after every future change (**regression safety**).
  - In banking and insurance, a wrong premium or interest calculation costs money and trust; tests are also evidence for audits.
  - **Unit tests** check one small piece in isolation, **integration tests** check parts working together (Spring, database), **end-to-end tests** check the whole system like a user.
  - The **test pyramid**: many fast unit tests, fewer integration tests, few slow end-to-end tests.
  - Tests run automatically in the **CI pipeline** on every change; a red build blocks the merge.
quiz:
  - question: What is the main benefit of an automated test suite when you change existing code?
    options: [It makes the code run faster, It shows immediately if something that worked before is now broken, It replaces code reviews, It documents the database schema]
    answer: 1
    explanation: That's regression safety. Without tests, every change to a 15-year-old premium calculation is a gamble.
  - question: According to the test pyramid, which tests should you have the most of?
    options: [End-to-end tests, Manual tests, Unit tests, Performance tests]
    answer: 2
    explanation: Unit tests are fast, precise and cheap to maintain. End-to-end tests are valuable but slow and fragile, so you keep few of them for the most important flows.
  - question: A test starts the Spring application with a real PostgreSQL in Docker and checks that a repository query works. What kind of test is it?
    options: [Unit test, Integration test, Manual test, Acceptance test by the business department]
    answer: 1
---

# Why and What to Test

Every developer tests – the question is whether by hand, again and again, or automatically. This chapter shows the kinds of tests you'll meet in Java projects, how they fit together, and how they look in practice.

## Why automated tests?

Imagine the premium calculation of a car insurer. It has rules for age, region, no-claims class and vehicle type – and it has been extended for ten years. Now you add a new discount. How do you know that all the old rules still work?

- **Correctness:** a test states what *should* happen – `100.00` net plus 19 % insurance tax is `119.00` – and checks it.
- **Regression safety:** the whole suite runs after every change. If something that worked before breaks, you know within minutes, not when a customer complains.
- **Courage to change:** with good tests you can refactor old code without fear. Without them, legacy code tends to be left alone until it can't be.
- **Documentation:** a test named `youngDriversPayTwentyFivePercentSurcharge` tells the next developer the business rule.
- **Evidence:** banks and insurers are regulated. Tests that run on every release are part of showing that changes are controlled.

> [!NOTE]
> Tests can show the presence of bugs, not their absence. A green suite means "everything we thought of works" – which is why *what* you test matters as much as *how much*.

## Kinds of tests

| Kind | What it checks | Speed | Example |
|---|---|---|---|
| **Unit test** | One class or method in isolation | Milliseconds | `Premium.yearly(100.00, 24)` returns `125.00` |
| **Integration test** | Several parts together: Spring context, database, HTTP layer | Seconds | A repository query against a real PostgreSQL |
| **End-to-end test (E2E)** | The whole system through its outer interface | Seconds to minutes | A browser fills in the quote form and sees the premium |

You'll also hear about:

- **Contract tests** – check that a service still delivers what its consumers expect (for example with Spring Cloud Contract or Pact).
- **Acceptance tests** – check business requirements, often written together with the business department.
- **Performance and load tests** – check response times under load (Gatling, JMeter, k6).
- **Security tests** – dependency scans, penetration tests.

## The test pyramid

```text
            /\
           /  \           E2E: few – slow, whole user journeys
          /----\
         /      \         Integration: some – Spring, database, HTTP
        /--------\
       /          \       Unit: many – fast, precise, cheap
      /------------\
```

The higher a test sits, the more it covers in one go – but the slower it is, the more can break for unrelated reasons, and the harder it is to see *why* it failed. So most checks belong at the bottom.

Some teams prefer the **testing trophy**, which puts more weight on integration tests, because they catch the bugs that live *between* classes. Both agree on the essentials: lots of fast tests, a few slow ones, and no reliance on manual clicking.

## Manual vs automated

Manual testing doesn't disappear – exploratory testing by a person finds things no one thought of writing a test for, and in many banks a test team does a final acceptance before a release. But anything you'd check *repeatedly* should be automated: a computer runs a thousand checks in seconds and never gets bored.

## Tests in the pipeline

In a real project, tests run automatically:

1. On your machine before you push: `mvn test` (or `./mvnw verify`).
2. In the **CI pipeline** (GitHub Actions, GitLab CI, Jenkins, Azure DevOps) on every push and pull request.
3. A failing test turns the build red and blocks the merge.

That's the deal of automated testing: nobody merges code that breaks a test – and a bug found later gets a new test, so it can never come back unnoticed.
