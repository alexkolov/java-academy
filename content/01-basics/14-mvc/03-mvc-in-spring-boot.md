---
title: MVC in a Spring Boot Application
minutes: 9
summary: |-
  - A Spring Boot web application has **layers**: controller → service → repository, plus domain classes and views.
  - **Controller** (`@Controller`, `@RestController`) = MVC controller: translates between HTTP and Java.
  - **Model** in the MVC sense = domain classes + **services** (`@Service`, business rules) + **repositories** (data access).
  - **View** = a Thymeleaf template for HTML pages, or the JSON representation (a DTO record) for a REST API.
  - Spring's `Model` object is *not* the whole MVC model – it is only the bag of data a controller hands to the view.
  - Dependencies point one way: controller → service → repository. Never the other way, and controllers don't skip the service.
quiz:
  - question: In a Spring Boot application, where does the rule "only active policies can be cancelled" belong?
    options: [In the `@Controller`, In the Thymeleaf template, In a `@Service`, In `application.yaml`]
    answer: 2
    explanation: Business rules belong to the MVC model – in Spring that's the service layer. Then a web page, a REST API and a batch job all follow the same rule.
  - question: What is Spring's `Model` parameter in a controller method?
    options: [The database schema, The data the controller passes to the view, The service layer, A JPA entity]
    answer: 1
    explanation: The name is a little confusing. Spring's `Model` is just a map of attributes for the template – the "M" of MVC is much bigger.
  - question: Which call direction is correct?
    options: ['Repository → service → controller', 'Controller → service → repository', 'View → repository', 'Service → controller']
    answer: 1
  - question: A `@RestController` returns a `PolicyDto` record. Which MVC role does the JSON play?
    options: [Model, View, Controller, None]
    answer: 1
---

# MVC in a Spring Boot Application

The previous lesson introduced MVC as three roles. A real Spring Boot application has more than three kinds of classes, though – controllers, services, repositories, entities, DTOs, templates. This lesson maps them onto MVC so you always know where a piece of code belongs. The next two chapters then look at **controllers** and **services** in detail.

## The layers

```text
              HTTP request
                   │
┌──────────────────▼──────────────────┐
│ Controller   @Controller            │  MVC controller
│              @RestController        │  HTTP ↔ Java, validation of input
└──────────────────┬──────────────────┘
                   │ calls
┌──────────────────▼──────────────────┐
│ Service      @Service               │  MVC model: business rules,
│                                     │  transactions, orchestration
└──────────────────┬──────────────────┘
                   │ calls
┌──────────────────▼──────────────────┐
│ Repository   JpaRepository<…>       │  MVC model: loading and storing
└──────────────────┬──────────────────┘
                   │
                Database

Domain classes (entities, records) are used by all layers.
The View – a Thymeleaf template or JSON – is chosen by the controller.
```

## Mapping MVC onto Spring

| MVC role | Spring building block | Typical classes |
|---|---|---|
| **Controller** | `@Controller` (pages), `@RestController` (JSON) | `PolicyController`, `ClaimApiController` |
| **Model** – business rules | `@Service` | `PolicyService`, `PremiumCalculator` |
| **Model** – data access | Spring Data repository | `PolicyRepository extends JpaRepository<Policy, Long>` |
| **Model** – data | Entities and records | `Policy` (`@Entity`), `Money`, `Address` |
| **View** – HTML | Thymeleaf template | `templates/policy-details.html` |
| **View** – JSON | DTO record + Jackson | `PolicyDto` |
| Data for the view | Spring's `Model` / `ModelAndView` | `model.addAttribute("policy", …)` |

Two things are easy to confuse:

- The **MVC model** is everything that holds data and business rules – services, repositories, domain classes.
- Spring's **`Model`** parameter is only the container in which a controller hands data to the view. A better name would be "view data".

## All layers in one example

Here is a small policy application with every layer – in plain Java, with the Spring annotations as comments. `main` does what Spring's IoC container does at startup: it creates the objects and injects each one into the next. Then it sends three "requests".

::tryit{mvc-spring-layers}

Follow one request, `GET /policies/KFZ-1001`:

1. The **controller** `PolicyPageController.show` receives the policy number.
2. It calls the **service** `PolicyService.find` – one call, no business logic of its own.
3. The service asks the **repository**. If nothing is found, it throws a domain exception `PolicyNotFoundException`.
4. The controller puts the policy into the model and returns the view name `policy-details`.
5. The **view** renders the HTML.

The REST controller uses the *same* service and returns a `PolicyDto` instead – the JSON is its view. That's the payoff of the layering: one set of business rules, several front doors.

## Rules for the layers

- **Dependencies point downwards.** A controller knows the service, the service knows the repository. A service never calls a controller and never knows about HTTP (`HttpServletRequest`, status codes, view names).
- **Controllers don't skip the service.** Even if a service method only calls the repository today, the controller goes through it – tomorrow it gets a rule, a check or a transaction.
- **Views only display.** No calculations in templates; prepare everything in the service or controller.
- **Every class gets its collaborators through the constructor.** Spring injects them; in tests you pass your own.

## Package structure

Spring doesn't care how you name packages, but teams do. Two common styles:

```text
by layer                          by feature (recommended for larger apps)
de.example.insurance              de.example.insurance
├── controller                    ├── policy
│   ├── PolicyController          │   ├── PolicyController
│   └── ClaimController           │   ├── PolicyService
├── service                       │   ├── PolicyRepository
│   ├── PolicyService             │   └── Policy
│   └── ClaimService              └── claim
└── repository                        ├── ClaimController
    ├── PolicyRepository              ├── ClaimService
    └── ClaimRepository               └── …
```

Packaging **by feature** keeps everything for one business capability together and lets you make classes package-private. Inside each feature package, the same controller → service → repository layering applies.

> [!NOTE]
> You'll also hear of *hexagonal architecture* or *ports and adapters*. They push the same idea further: business rules in the center, web, database and messaging as replaceable adapters around them. Controller → service → repository is the simple, widespread starting point.
