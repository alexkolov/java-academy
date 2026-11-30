---
title: Page Controllers and REST Controllers
minutes: 8
summary: |-
  - **Server-side rendering**: a `@Controller` returns a view name, a template renders HTML on the server.
  - **REST API**: a `@RestController` returns data, Spring converts it to **JSON** – the "view" is the JSON representation.
  - `@RestController` = `@Controller` + `@ResponseBody` on every method.
  - Typical in banks and insurers: a **single-page application** (Angular, React) in the browser calls a Spring Boot REST backend; MVC then also exists inside the front end.
  - Server-side rendering is still common for internal tools, back-office screens and simple portals – often with Thymeleaf.
quiz:
  - question: A method in a `@RestController` returns a `Policy` record. What does the client receive?
    options: [An HTML page rendered by Thymeleaf, The policy as JSON in the response body, The view name `policy`, A redirect to `/policy`]
    answer: 1
  - question: What is the difference between `@Controller` and `@RestController`?
    options: [There is none, '`@RestController` writes the return value into the response body (usually JSON) instead of resolving a view', '`@RestController` only supports `GET`', '`@Controller` cannot use dependency injection']
    answer: 1
  - question: In a typical setup with an Angular front end and a Spring Boot backend, where is the HTML of the pages produced?
    options: [In Thymeleaf templates on the server, In the browser by the Angular application, In the database, In the `DispatcherServlet`]
    answer: 1
---

# Page Controllers and REST Controllers

So far the controller chose a view that rendered HTML on the server. Many modern applications work differently: the server only delivers data, and the browser builds the page. Spring MVC handles both – with a one-word difference.

## @Controller vs @RestController

```java
@Controller                                   // server-side rendering
public class PolicyPageController {
    @GetMapping("/policies/{id}")
    public String show(@PathVariable long id, Model model) {
        model.addAttribute("policy", policyService.find(id));
        return "policy-details";              // view name → HTML
    }
}

@RestController                               // REST API
@RequestMapping("/api/policies")
public class PolicyApiController {
    @GetMapping("/{id}")
    public PolicyDto show(@PathVariable long id) {
        return policyService.findDto(id);     // object → JSON
    }
}
```

A request to `GET /api/policies/42` returns:

```json
{
  "number": "KFZ-1001",
  "customer": "Ada Lovelace",
  "yearlyPremium": 450.00,
  "status": "ACTIVE"
}
```

`@RestController` is a shortcut for `@Controller` plus `@ResponseBody` on every method: the return value is not a view name but the **response body**. Spring's **message converters** (using the Jackson library) turn records and objects into JSON – the JSON format *is* the view. The DispatcherServlet, handler mapping and parameter annotations stay exactly the same.

## Server-side rendering vs single-page application

| Aspect | Server-side rendering (Thymeleaf) | Single-page application + REST |
|---|---|---|
| HTML produced | On the server, per request | In the browser, by JavaScript |
| Spring returns | Complete HTML pages | JSON data |
| Front-end technology | Templates, a little JavaScript | Angular, React, Vue |
| Typical for | Back-office tools, admin pages, simple portals, emails and documents | Customer portals, online banking, broker portals, mobile apps |
| Team setup | One team, one codebase | Front-end and back-end teams, a defined API in between |

In German banks and insurers, new customer-facing applications are mostly **Angular or React front ends** with **Spring Boot REST backends**. The same REST API often serves the web app, the mobile app and partner systems at once – one reason APIs are documented with OpenAPI (covered at the Intermediate level).

## MVC is still everywhere

Even with a single-page app, the MVC idea doesn't disappear – it moves:

- **In the back end**: controller (`@RestController`) → model (services, entities) → "view" (the JSON representation, usually a DTO record).
- **In the front end**: Angular components follow a similar split between templates (view), component classes (controller) and services (model).

The principle stays: keep presentation, input handling and business rules apart.

> [!TIP]
> Don't return JPA entities directly from a `@RestController`. Return dedicated **DTO records** shaped for the client. Then changing the database doesn't break the API – and you never send internal fields such as audit data by accident.

## Which one to choose?

- **Customer-facing app with rich interaction, mobile app, partners**: REST API + SPA.
- **Internal tool, admin screen, a handful of forms**: server-side MVC with Thymeleaf is faster to build and needs no separate front-end project.
- **Both in one application** is common: a REST API for the portal and a few Thymeleaf pages for administrators.

Whichever kind you write, the controller stays thin – the work happens in the service behind it. That is the topic of the next chapter.
