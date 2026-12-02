---
title: Controllers, Parameters and Forms
minutes: 9
summary: |-
  - `@PathVariable` reads parts of the path (`/accounts/{number}`), `@RequestParam` reads query parameters (`?page=2`) – Spring converts them to `int`, `long`, `LocalDate` …
  - `@ModelAttribute` binds all fields of a submitted form to one object; with `@Valid` and `BindingResult` you get validation errors back.
  - Show the form again with the errors when validation fails; otherwise process and **redirect**.
  - **Post-Redirect-Get**: after a successful `POST`, return `"redirect:/…"` so that reloading the page doesn't submit the form twice.
  - Controllers stay thin: parse input, call one service method, choose the view.

  ```java
  @PostMapping("/accounts/{number}/deposit")
  String deposit(@PathVariable String number, @Valid @ModelAttribute DepositForm form, BindingResult errors) {
      if (errors.hasErrors()) return "deposit-form";
      accountService.deposit(number, form.getAmount());
      return "redirect:/accounts/" + number;
  }
  ```
quiz:
  - question: For the URL `/accounts/DE01?showHistory=true`, how do you read `DE01` and `showHistory`?
    options: ['Both with `@RequestParam`', '`DE01` with `@PathVariable`, `showHistory` with `@RequestParam`', '`DE01` with `@RequestParam`, `showHistory` with `@PathVariable`', 'Both with `@ModelAttribute`']
    answer: 1
  - question: Why should a controller redirect after a successful form `POST`?
    options: [Redirects are faster than rendering a page, So that a page reload does not submit the form a second time, Spring cannot render views after a `POST`, To delete the form data from the database]
    answer: 1
    explanation: After the redirect, the browser shows the result of a `GET`. Pressing F5 repeats that harmless `GET` instead of the `POST` – no double deposit.
  - question: Validation of a submitted form fails. What should the controller do?
    options: [Throw an exception, Redirect to the start page, Return the form view again so the user sees the errors and the entered values, Save the data anyway]
    answer: 2
exercise:
  example: ex-mvc-controller
  title: An account controller
  task: |
    `AccountController` is a controller in plain Java – the same structure as a Spring `@Controller`.
    `Model` works like Spring's: `model.addAttribute("name", value)`. Complete both methods:

    **`show(number, model)`** (for `GET /accounts/{number}`)
    - Account found: attribute `account`, view `account-details`.
    - Not found: attribute `error` = `No account with number <number>`, view `account-not-found`.

    **`deposit(number, amount, model)`** (for `POST /accounts/{number}/deposit`)
    - Unknown account: like in `show`.
    - `amount <= 0`: attributes `account` and `error` = `Amount must be positive`, view `deposit-form` – the form is shown again.
    - Otherwise: deposit and return `redirect:/accounts/<number>` (Post-Redirect-Get).
  checks:
    show-found: '`show` puts the account into the model and returns `account-details`'
    show-missing: '`show` reports an unknown account with view `account-not-found`'
    deposit-redirect: A valid deposit changes the balance and redirects
    deposit-invalid: An invalid amount shows the form again and changes nothing
---

# Controllers, Parameters and Forms

The previous lesson drew the line around a controller's job. This one covers the tools Spring gives you for the biggest part of it – reading data from the request – and the pattern every form should follow.

## Reading data from the request

An HTTP request carries data in several places, and each has its own annotation:

```java
@GetMapping("/accounts/{number}")
public String show(@PathVariable String number,                       // /accounts/DE01
                   @RequestParam(defaultValue = "false") boolean showHistory,  // ?showHistory=true
                   Model model) {
    model.addAttribute("account", accountService.find(number));
    if (showHistory) {
        model.addAttribute("bookings", accountService.bookings(number));
    }
    return "account-details";
}
```

| Annotation | Reads | Example |
|---|---|---|
| `@PathVariable` | A part of the path, defined with `{…}` | `/accounts/{number}` |
| `@RequestParam` | A query parameter or a single form field | `?page=2`, `?from=2026-01-01` |
| `@ModelAttribute` | All form fields at once, bound to an object | a deposit form |
| `@RequestHeader` | An HTTP header | `Accept-Language` |

Spring converts the text from the request into the parameter type – `int`, `long`, `boolean`, `BigDecimal`, `LocalDate`, enums. If that fails (`?page=abc`), the request is rejected with **400 Bad Request** before your code runs.

## Forms with @ModelAttribute

A form usually has several fields. Instead of one `@RequestParam` each, you bind them to a **form object**:

```java
public class DepositForm {
    @NotNull
    @Positive
    private BigDecimal amount;

    @Size(max = 140)
    private String reference;

    // getters and setters – Spring uses them to fill the object
}
```

Two controller methods belong to every form: one shows it (`GET`), one processes it (`POST`):

```java
@GetMapping("/accounts/{number}/deposit")
public String showForm(@PathVariable String number, Model model) {
    model.addAttribute("account", accountService.find(number));
    model.addAttribute("depositForm", new DepositForm());     // empty form
    return "deposit-form";
}

@PostMapping("/accounts/{number}/deposit")
public String deposit(@PathVariable String number,
                      @Valid @ModelAttribute DepositForm depositForm,
                      BindingResult errors,
                      Model model) {
    if (errors.hasErrors()) {                                 // e.g. amount missing or negative
        model.addAttribute("account", accountService.find(number));
        return "deposit-form";                                // show the form again, with errors
    }
    accountService.deposit(number, depositForm.getAmount(), depositForm.getReference());
    return "redirect:/accounts/" + number;                    // Post-Redirect-Get
}
```

`@Valid` triggers **Bean Validation** (the annotations `@NotNull`, `@Positive`, `@Size` from `spring-boot-starter-validation`). The result lands in the `BindingResult`, which must come directly after the validated parameter. The view can then show each error next to its field – you'll see how in the templating chapter.

> [!WARNING]
> Validation in the browser (HTML `required`, JavaScript) is only for comfort. Anyone can send a request directly. The server must validate every input again – in a bank, an unchecked negative "deposit" is a withdrawal.

## Post-Redirect-Get

What happens if the deposit method returned a view directly after a successful `POST`? The browser shows the page – and if the user presses **F5**, the browser sends the `POST` again. The money is deposited twice.

**Post-Redirect-Get (PRG)** avoids this:

```text
1. POST /accounts/DE01/deposit   → controller deposits, returns "redirect:/accounts/DE01"
2. 302 Found, Location: /accounts/DE01
3. GET  /accounts/DE01           → browser loads the account page
   F5 now repeats step 3 – a harmless GET
```

The prefix `redirect:` in a view name tells Spring to send a redirect instead of rendering a template. To show a one-time message after the redirect ("Deposit booked"), use `RedirectAttributes.addFlashAttribute(…)`.

Forms that span several pages – a multi-step insurance application, say – need to keep data between requests. `@SessionAttributes("application")` on the controller stores that model attribute in the HTTP session until you call `SessionStatus.setComplete()` on the last step. Keep session data small and remove it when you're done: every user's session costs server memory, and with several instances the session must be shared (Spring Session) or sticky.

## Practice: a controller without Spring

The exercise models the account controller in plain Java. `Model` and the view names work like in Spring, and `Main.java` plays the role of the `DispatcherServlet`. Your job is the controller logic – exactly what you'd write in a Spring `@Controller`.
