---
title: How Spring Web MVC Handles a Request
minutes: 8
summary: |-
  - All requests go to one **front controller**: Spring's `DispatcherServlet`.
  - **Handler mapping** finds the controller method whose annotation (`@GetMapping("/policies/{id}")`) matches the URL and HTTP method.
  - Spring converts parameters and calls the method; the method fills the **`Model`** and returns a **view name**.
  - A **view resolver** turns the name into a template (`"policy-details"` → `templates/policy-details.html`), which renders the HTML.
  - Errors along the way are handled centrally (`@ExceptionHandler`, `@ControllerAdvice`).

  ```java
  @GetMapping("/policies/{id}")
  String show(@PathVariable long id, Model model) {
      model.addAttribute("policy", policyService.find(id));
      return "policy-details";
  }
  ```
quiz:
  - question: What is the role of the `DispatcherServlet`?
    options: [It stores HTTP sessions in the database, It is the front controller that receives every request and dispatches it to a controller method, It renders Thymeleaf templates, It is a Maven plugin]
    answer: 1
  - question: A controller method returns the string `"policy-list"`. What does Spring do with it?
    options: [Sends the text `policy-list` to the browser, Treats it as a view name and lets the view resolver find the template, Redirects to the URL `/policy-list`, Throws an exception]
    answer: 1
    explanation: In a `@Controller` a returned string is a view name. Only in a `@RestController` would it be written directly into the response body.
  - question: Which part of Spring MVC decides which controller method handles `GET /policies/42`?
    options: [The view resolver, The handler mapping, The `Model`, The template engine]
    answer: 1
---

# How Spring Web MVC Handles a Request

In the plain-Java quote example at the start of this chapter, a `dispatch` method routed each request to the right controller. In Spring this part is built in – and it's worth knowing what happens between the browser and your controller, because error messages and debugging often lead you there.

## The front controller: DispatcherServlet

Spring Web MVC is built on the **front controller** pattern: one central component receives *every* request. In Spring that's the `DispatcherServlet`, which Spring Boot registers automatically in the embedded Tomcat. Your controllers never talk to the server directly.

```text
Browser
  │  GET /policies/42
  ▼
DispatcherServlet ──▶ HandlerMapping: "which method handles GET /policies/{id}?"
  │
  ▼
PolicyController.show(42, model) ──▶ PolicyService
  │  fills the Model, returns "policy-details"
  ▼
ViewResolver ──▶ templates/policy-details.html ──▶ HTML ──▶ Browser
```

## Step by step

Take the request `GET /policies/42`:

1. **DispatcherServlet** receives the request.
2. The **handler mapping** looks through all mappings that Spring collected at startup and finds the method annotated with `@GetMapping("/policies/{id}")`.
3. Spring **converts the arguments**: the `{id}` part of the path becomes `long id = 42`, query parameters become `@RequestParam` values, and a fresh `Model` is passed in.
4. Your **controller method** runs, calls the service and fills the model.
5. The method returns a **view name**, e.g. `"policy-details"`.
6. The **view resolver** maps the name to a template. With Thymeleaf in Spring Boot: `src/main/resources/templates/policy-details.html`.
7. The **view** renders the HTML with the model's data, and the response goes back to the browser.

The controller for this request:

```java
@Controller
@RequestMapping("/policies")                 // common prefix for all methods in this class
public class PolicyController {
    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    @GetMapping                              // GET /policies
    public String list(Model model) {
        model.addAttribute("policies", policyService.findAll());
        return "policy-list";
    }

    @GetMapping("/{id}")                     // GET /policies/42
    public String show(@PathVariable long id, Model model) {
        model.addAttribute("policy", policyService.find(id));
        return "policy-details";
    }
}
```

## Mapping annotations

| Annotation | Matches |
|---|---|
| `@RequestMapping("/policies")` | On the class: a common URL prefix |
| `@GetMapping` | HTTP `GET` – read, show a page |
| `@PostMapping` | HTTP `POST` – submit a form, create something |
| `@PutMapping`, `@DeleteMapping`, `@PatchMapping` | Mostly used in REST APIs |

If no mapping matches, Spring answers with **404 Not Found**; if the path matches but the HTTP method doesn't (e.g. `POST` to a `@GetMapping`), with **405 Method Not Allowed**.

## Errors in one place

If a controller method throws an exception – say, the policy doesn't exist – you don't want a `try`/`catch` in every method. Spring lets you handle it centrally:

```java
@ControllerAdvice
public class ErrorHandling {
    @ExceptionHandler(PolicyNotFoundException.class)
    public String notFound(PolicyNotFoundException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/not-found";            // its own view
    }
}
```

This is MVC again: the exception handler is a small controller that picks an error view.

> [!NOTE]
> The `DispatcherServlet` is a normal servlet – the same Servlet API you met with application servers. Spring MVC is a layer on top of it that maps requests to your methods, so you never write servlet code yourself.
