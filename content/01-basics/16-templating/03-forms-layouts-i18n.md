---
title: Forms, Layouts and Languages
minutes: 9
summary: |-
  - `th:object="${claimForm}"` selects the form object; `th:field="*{amount}"` binds an input to a field (name, id and value in one).
  - Validation errors from `BindingResult` are shown with `th:errors="*{amount}"` and `${#fields.hasErrors('amount')}`.
  - `th:action="@{…}"` also adds Spring Security's hidden **CSRF token** automatically.
  - Reuse header, navigation and footer as **fragments**: `th:fragment` defines, `th:replace="~{…}"` includes.
  - Texts live in `messages.properties` / `messages_de.properties` and are used with `#{key}`; Spring picks the language from the request.
quiz:
  - question: What does `th:field="*{amount}"` do inside a form with `th:object="${claimForm}"`?
    options: [It validates the amount, 'It sets the input''s name, id and current value from `claimForm.amount`', It formats the amount as currency, It sends the form]
    answer: 1
  - question: Where do German texts for `#{claim.title}` come from?
    options: ['`application.yaml`', '`messages_de.properties`', 'The `Model`', 'A Thymeleaf fragment']
    answer: 1
  - question: 'Why use fragments such as `th:replace="~{fragments/layout :: header}"`?'
    options: [To make pages load faster, To define shared parts like header and navigation once and reuse them on every page, To hide parts of the page from search engines, To escape HTML]
    answer: 1
---

# Forms, Layouts and Languages

Displaying data is half of a web application – the other half is entering it. This lesson connects Thymeleaf forms with the form controller from the controllers chapter, then shows how to avoid repeating the same header on every page and how to support German and English.

## A form bound to an object

A customer reports a car insurance claim. The form object:

```java
public class ClaimForm {
    @NotBlank
    private String policyNumber;

    @NotNull
    @PastOrPresent
    private LocalDate dateOfLoss;

    @NotNull
    @Positive
    private BigDecimal estimatedAmount;

    @Size(max = 2000)
    private String description;

    // getters and setters
}
```

The controller shows the form with `GET` and processes it with `POST` – the pattern from the controllers chapter:

```java
@GetMapping("/claims/new")
public String newClaim(Model model) {
    model.addAttribute("claimForm", new ClaimForm());
    return "claim-form";
}

@PostMapping("/claims")
public String create(@Valid @ModelAttribute ClaimForm claimForm, BindingResult errors) {
    if (errors.hasErrors()) {
        return "claim-form";                       // same view, now with errors
    }
    long id = claimService.report(claimForm);
    return "redirect:/claims/" + id;               // Post-Redirect-Get
}
```

The template `claim-form.html`:

```html
<form th:action="@{/claims}" th:object="${claimForm}" method="post">

    <label for="policyNumber" th:text="#{claim.policyNumber}">Policy number</label>
    <input type="text" th:field="*{policyNumber}">
    <p class="error" th:if="${#fields.hasErrors('policyNumber')}" th:errors="*{policyNumber}">Error</p>

    <label for="dateOfLoss" th:text="#{claim.dateOfLoss}">Date of loss</label>
    <input type="date" th:field="*{dateOfLoss}">
    <p class="error" th:if="${#fields.hasErrors('dateOfLoss')}" th:errors="*{dateOfLoss}">Error</p>

    <label for="estimatedAmount" th:text="#{claim.estimatedAmount}">Estimated amount</label>
    <input type="text" th:field="*{estimatedAmount}">
    <p class="error" th:if="${#fields.hasErrors('estimatedAmount')}" th:errors="*{estimatedAmount}">Error</p>

    <label for="description" th:text="#{claim.description}">Description</label>
    <textarea th:field="*{description}"></textarea>

    <button type="submit" th:text="#{claim.submit}">Report claim</button>
</form>
```

- `th:object` selects the form object; `*{…}` refers to its fields.
- `th:field="*{policyNumber}"` sets `id`, `name` and `value` in one go. When the form comes back with errors, the user's input is still there.
- `th:errors` prints the validation messages of a field, `#fields.hasErrors(…)` tells whether there are any.

> [!NOTE]
> When Spring Security is active, `th:action` automatically adds a hidden field with the **CSRF token**. It proves that the form was really sent from your page and not from a malicious site in another tab. Always build forms with `th:action`, never with a plain `action` attribute.

## Layouts with fragments

Every page of a portal has the same header, navigation and footer. Define them once as **fragments**:

```html
<!-- templates/fragments/layout.html -->
<header th:fragment="header">
    <img th:src="@{/img/logo.svg}" alt="Example Insurance">
    <nav>
        <a th:href="@{/policies}" th:text="#{nav.policies}">Policies</a>
        <a th:href="@{/claims/new}" th:text="#{nav.newClaim}">Report a claim</a>
    </nav>
</header>

<footer th:fragment="footer">
    <a th:href="@{/privacy}" th:text="#{nav.privacy}">Privacy</a>
</footer>
```

…and include them in every page:

```html
<body>
<header th:replace="~{fragments/layout :: header}"></header>
<main> … the page's own content … </main>
<footer th:replace="~{fragments/layout :: footer}"></footer>
</body>
```

Fragments can take parameters (`th:fragment="pageTitle(title)"`), so you can also build reusable components such as an error box or a table header. For full page layouts, many projects add the **Thymeleaf Layout Dialect**, which lets a page "decorate" a master layout.

## Internationalisation

Software for German banks and insurers is usually German first, often with English as a second language. Instead of writing texts into templates, put them into **message files** in `src/main/resources`:

```properties
# messages.properties (default, English)
claim.policyNumber=Policy number
claim.dateOfLoss=Date of loss
claim.submit=Report claim
nav.policies=Policies
```

```properties
# messages_de.properties
claim.policyNumber=Versicherungsscheinnummer
claim.dateOfLoss=Schadendatum
claim.submit=Schaden melden
nav.policies=Verträge
```

Spring Boot loads `messages*.properties` automatically. `#{claim.submit}` picks the text in the user's language, which Spring takes from the browser's `Accept-Language` header by default (configurable with a `LocaleResolver`, e.g. a language switch stored in a cookie). Messages can have parameters: `greeting=Hello {0}` and `#{greeting(${customerName})}`.

Validation messages can be translated the same way – Bean Validation reads `ValidationMessages_de.properties`, and you can reference keys in the annotations: `@NotBlank(message = "{claim.policyNumber.required}")`.

> [!TIP]
> Use the locale for formatting too: with `#temporals.format(date, 'dd.MM.yyyy')` the pattern is fixed, while `#temporals.format(date)` and `#numbers.formatCurrency(amount)` follow the user's locale – `1.234,56 €` in German, `€1,234.56` in English.
