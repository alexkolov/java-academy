---
title: What is MVC?
minutes: 8
summary: |-
  - **MVC** splits an application with a user interface into three roles: **Model** (data and business rules), **View** (presentation), **Controller** (handles input, connects model and view).
  - The goal is **separation of concerns**: you can change the look without touching business rules, and test business rules without a browser.
  - Request flow in a web app: request → controller → model → controller picks a view → view renders the response.
  - Spring's web framework is called **Spring Web MVC**: `@Controller` classes, a `Model` object for the view's data, and views such as Thymeleaf templates.
  - Rule of thumb: thin controllers, no business logic in views, business rules in the model/service layer.
quiz:
  - question: Which role in MVC contains the business rules, such as how a premium is calculated?
    options: [The view, The controller, The model, The web browser]
    answer: 2
    explanation: The model holds the data and the rules that work on it. In a Spring application that's the domain classes and the `@Service` layer.
  - question: What is the main job of a controller?
    options: [Storing data in the database, 'Reading the request, calling the model and choosing the view', Drawing the HTML page, Defining the CSS styles]
    answer: 1
  - question: Why should a view contain no business logic?
    options: [Views cannot contain any code at all, 'So that rules live in one place – testable and reusable for other views like a REST API', Business logic makes pages load slower, Spring forbids `if` statements in views]
    answer: 1
---

# What is MVC?

Almost every application with a user interface has to do three things: keep data and apply rules to it, show something to the user, and react to what the user does. **MVC** – *Model–View–Controller* – gives each of these jobs its own place. The pattern dates back to Smalltalk in the late 1970s and is today the standard structure of web applications, including Spring's.

## The three roles

| Role | Responsibility | In a Spring application |
|---|---|---|
| **Model** | The data and the business rules: a policy, a premium calculation, a transfer | Domain classes, records, `@Service` classes, repositories |
| **View** | Presentation: turns model data into something the user sees | A Thymeleaf template (HTML), or JSON for an API |
| **Controller** | Receives the user's input, calls the model, chooses the view | A class annotated with `@Controller` or `@RestController` |

The key idea is **separation of concerns**: each part has one reason to change.

- The marketing department wants a new page design → only the **view** changes.
- The premium formula changes → only the **model** changes.
- The URL or a form field is renamed → only the **controller** changes.

## The request flow

In a web application, every click or form submission is an HTTP request. MVC handles it in a fixed order:

```text
Browser ──request──▶ Controller ──calls──▶ Model (services, data)
                        │                     │
                        │◀──────result────────┘
                        │
                        ▼ chooses a view and hands it the data
                       View ──renders HTML──▶ Browser
```

1. The **controller** reads the request: URL, parameters, form fields.
2. It validates the input and calls the **model** – e.g. "calculate a quote for Ada, age 22".
3. It picks a **view** and passes it the data it should show.
4. The **view** renders the response, usually an HTML page.

## MVC in plain Java

Before Spring does it for you, here's MVC without a framework. A quote calculator for car insurance with a model (`Quote`, `PremiumService`), two views and a controller. A small `dispatch` method plays the role of the web server that routes each request to the right controller. Try your own requests in `main` – e.g. age `17`, or a path that doesn't exist.

::tryit{mvc-quote-app}

Notice what each class does *not* do: the views don't calculate anything, the service knows nothing about HTML, and the controller contains no premium formula. That's what makes each part easy to change and to test.

## The same in Spring

Spring Web MVC gives every role a standard form. The controller becomes an annotated class; Spring passes it a `Model` to fill, and the returned string names the view (a template file):

```java
@Controller
public class QuoteController {
    private final PremiumService premiumService;          // the model layer, injected

    public QuoteController(PremiumService premiumService) {
        this.premiumService = premiumService;
    }

    @GetMapping("/quote")
    public String quote(@RequestParam String customer, @RequestParam int age, Model model) {
        Quote quote = premiumService.quote(customer, age);  // call the model
        model.addAttribute("quote", quote);                 // data for the view
        return "quote";                                     // view name → templates/quote.html
    }
}
```

The view `quote.html` then only displays `quote.customer`, `quote.age` and `quote.premium` – you'll write such templates in the templating chapter. The next lesson shows how MVC maps onto all the layers of a Spring Boot application.

## Fat controllers – a common mistake

MVC doesn't say *where* the business logic goes – and in practice it often ends up in the controller, because that's where the request arrives. After a few years such "fat controllers" have hundreds of lines and can't be tested without a web server.

> [!TIP]
> Keep controllers thin: read the input, call **one** service method, choose the view. If you write an `if` about business rules (age limits, tariffs, interest) in a controller, move it into a service. This also means the same logic can be reused by a REST API, a batch job or a test.
