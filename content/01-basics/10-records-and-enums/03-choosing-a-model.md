---
title: Choosing a Model
minutes: 6
summary: |-
  - **Enum:** a fixed, known set of values – status, frequency, type. Decided at compile time.
  - **Record:** plain data that is identified by its values – a request, a quote, an address, an amount. Immutable.
  - **Class:** an object with behavior and rules whose state changes over time – an account, a claim in review, a service.
  - Default to **immutability**: `final` fields, records, new objects instead of changes. Make something mutable only when it must change.
  - Mutable objects need encapsulation: `private` fields and methods that check every state change.

  ```java
  enum ClaimStatus { REPORTED, IN_REVIEW, APPROVED, REJECTED }
  record ClaimReport(String policyNumber, String description, long amountCents) {}
  class Claim { private ClaimStatus status; void startReview() { … } }
  ```
quiz:
  - question: Which type fits the currencies an application supports – EUR, CHF and USD?
    options: [A class with setters, A record, An enum, A `String` field]
    answer: 2
  - question: Which type fits the data a customer sends in a "report a claim" form?
    options: [An enum, A class with a static counter, A record, An interface]
    answer: 2
    explanation: The form data is a bundle of values that doesn't change once it's sent – a record, used as a DTO.
  - question: What is a good default for new types?
    options:
      - Mutable with getters and setters for every field
      - Immutable – mutable only where state really changes
      - Everything `static`
      - Everything `public`
    answer: 1
---

# Choosing a Model

You now have three ways to model a concept: a class, a record and an enum. Picking the right one makes code shorter and safer. Picking the wrong one leads to records full of workarounds or classes with fifty setters. This lesson gives you a simple decision guide.

## Three questions

Ask these in order:

1. **Is the set of possible values fixed and known when you write the code?** → **enum**. Policy status, payment frequency, gender on a form, the lines of business your company sells.
2. **Is it just data, identified by its values, that never changes once created?** → **record**. A transfer request, a premium quote, an address, an IBAN, a search result.
3. **Does it have an identity, a lifecycle and rules for how its state changes?** → **class**. An account whose balance changes, a claim that moves from *reported* to *approved*, a service.

## All three working together

A claim shows all three side by side:

::tryit{records-choosing-a-model}

- `ClaimStatus` is an **enum** – the states are fixed by the business process.
- `ClaimReport` is a **record** – what the customer reported. It's validated once and then never changes.
- `Claim` is a **class** – it has an id, and its status changes step by step. Its methods `startReview` and `decide` enforce the allowed transitions; nobody can jump from *reported* to *approved*.

Remove the `//` in the last line of `main`: an approved claim can't go back to review, and the class refuses.

## Immutability as the default

Notice that only *one* thing in the example changes: the status of the claim. Everything else is fixed. That's typical, and it's a good habit to make it explicit:

- Make fields `final` unless they must change.
- Use records for data.
- When something changes, prefer creating a new value (`transfer.reversed()`) over modifying the old one.

Why? An immutable object can't be changed by some other part of the program while you're using it. It needs no defensive copies, works safely with many threads and makes a perfect `HashMap` key. The fewer things can change, the fewer things can go wrong – and the easier it is to explain to an auditor what the code does.

## Classes, records and enums in Spring

| Concept | Typical model | Example |
|---|---|---|
| Request and response bodies | Record | `record TransferRequest(String fromIban, String toIban, BigDecimal amount)` |
| Fixed values | Enum | `enum PolicyStatus { ACTIVE, CANCELLED }` |
| Database entities | Class (JPA needs a no-argument constructor and mutable fields) | `@Entity class Policy { … }` |
| Services, controllers, repositories | Class with `final` dependencies | `@Service class ClaimService { … }` |

> [!NOTE]
> JPA entities are the one place where you'll knowingly use mutable classes – the persistence framework needs to set their fields. Keep them out of your APIs and map them to records at the edge.
