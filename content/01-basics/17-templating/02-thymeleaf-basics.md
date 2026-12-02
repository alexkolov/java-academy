---
title: Thymeleaf Basics
minutes: 9
summary: |-
  - Thymeleaf templates are **natural templates**: plain HTML with extra `th:*` attributes, so they open in a browser as a prototype.
  - `th:text="${policy.number}"` replaces the element's text with an **escaped** value; `th:utext` would not escape – avoid it for user data.
  - `th:each="policy : ${policies}"` repeats an element, `th:if` / `th:unless` show it conditionally.
  - Expressions: `${…}` model data, `*{…}` fields of the selected object, `@{…}` links, `#{…}` messages from `messages.properties`.
  - Utility objects format values: `#temporals.format(date, 'dd.MM.yyyy')`, `#numbers.formatDecimal(…)`.

  ```html
  <tr th:each="policy : ${policies}">
      <td th:text="${policy.number}">KFZ-0000</td>
      <td th:text="${#temporals.format(policy.startDate, 'dd.MM.yyyy')}">01.01.2026</td>
  </tr>
  ```
quiz:
  - question: What does `th:text="${customer.name}"` do?
    options: ['Shows the literal text `${customer.name}`', 'Replaces the element''s content with the escaped value of `customer.name` from the model', Creates a form field, Writes the value into the database]
    answer: 1
  - question: Which expression builds a link that respects the application's context path?
    options: ['`${/policies}`', '`@{/policies}`', '`#{/policies}`', '`*{/policies}`']
    answer: 1
  - question: Why are Thymeleaf templates called natural templates?
    options: [They are written in a natural language like English, They are valid HTML that a browser can display without a server – the `th` attributes are ignored, They need no model data, They are generated automatically from Java classes]
    answer: 1
---

# Thymeleaf Basics

Thymeleaf templates are HTML files with extra attributes. The browser ignores attributes it doesn't know, so a template opened directly from disk shows a normal page with sample content – a designer can work on it without a running server. On the server, Thymeleaf replaces the sample content with real data. That's what **natural templates** means.

## A first template

The controller from the controllers chapter:

```java
@GetMapping("/policies")
public String list(Model model) {
    model.addAttribute("customerName", "Ada Lovelace");
    model.addAttribute("policies", policyService.findForCurrentCustomer());
    return "policy-list";
}
```

And the view `src/main/resources/templates/policy-list.html`:

```html
<!DOCTYPE html>
<html lang="en" xmlns:th="http://www.thymeleaf.org">
<head>
    <title>My policies</title>
    <link rel="stylesheet" th:href="@{/css/portal.css}" href="../static/css/portal.css">
</head>
<body>
<h1>Policies of <span th:text="${customerName}">Jane Doe</span></h1>

<p th:if="${policies.isEmpty()}">You don't have any policies yet.</p>

<table th:unless="${policies.isEmpty()}">
    <thead>
    <tr><th>Number</th><th>Product</th><th>Start</th><th>Premium</th><th>Details</th></tr>
    </thead>
    <tbody>
    <tr th:each="policy : ${policies}">
        <td th:text="${policy.number}">KFZ-0000</td>
        <td th:text="${policy.product}">Car insurance</td>
        <td th:text="${#temporals.format(policy.startDate, 'dd.MM.yyyy')}">01.01.2026</td>
        <td th:text="${#numbers.formatDecimal(policy.yearlyPremium, 1, 'POINT', 2, 'COMMA')} + ' €'">450,00 €</td>
        <td><a th:href="@{/policies/{id}(id=${policy.id})}" href="#">Show</a></td>
    </tr>
    </tbody>
</table>
</body>
</html>
```

Opened directly in a browser, the page shows "Jane Doe" and one sample row. Rendered by Spring, it shows the real customer and one row per policy.

## The most important attributes

| Attribute | Effect |
|---|---|
| `th:text` | Replaces the element's content with the value – **escaped** |
| `th:utext` | Same, but **unescaped** – only for trusted HTML, never for user input |
| `th:each` | Repeats the element for every item of a list |
| `th:if`, `th:unless` | Renders the element only if the condition is true / false |
| `th:href`, `th:src`, `th:action` | Sets a link, image or form target |
| `th:value`, `th:class`, `th:attr` | Sets other attributes |
| `th:switch` / `th:case` | Shows one of several elements |

`th:each` also offers a status variable: `th:each="policy, row : ${policies}"` gives you `row.index`, `row.count`, `row.even` and `row.last` – handy for striped tables.

## Expressions

| Syntax | Meaning | Example |
|---|---|---|
| `${…}` | A value from the model, with property access and method calls | `${policy.customer.lastName}` |
| `*{…}` | A field of the object selected with `th:object` (forms) | `*{amount}` |
| `@{…}` | A URL – adds the context path, fills path variables | `@{/policies/{id}(id=${policy.id})}` |
| `#{…}` | A text from the message files (internationalization) | `#{policy.list.title}` |
| `~{…}` | A fragment of another template | `~{fragments/layout :: header}` |

`${policy.number}` calls the getter `getNumber()` – or, for a record, the accessor `number()`. Records are therefore ideal view models.

> [!TIP]
> Always use `@{…}` for links. The application might run under a context path such as `/portal`; a hard-coded `href="/policies"` would then point to the wrong place, while `@{/policies}` becomes `/portal/policies`.

## Formatting values

Raw values aren't what users want to read: `2026-03-01` or `450.0`. Thymeleaf's **utility objects** format them in the template:

```html
<span th:text="${#temporals.format(claim.reportedAt, 'dd.MM.yyyy HH:mm')}">01.03.2026 14:30</span>
<span th:text="${#numbers.formatDecimal(account.balance, 1, 'POINT', 2, 'COMMA')}">1.234,56</span>
<span th:text="${#strings.abbreviate(claim.description, 80)}">Short text …</span>
```

`#temporals` handles `LocalDate`, `LocalDateTime` and friends, `#numbers` numbers, `#strings` text, `#lists` lists. For a German audience you'll use German date and number formats – the next lesson shows how to switch languages and formats properly with message files.

> [!NOTE]
> Keep templates simple. Formatting belongs in the view, but calculations and decisions belong in the model. A condition like `th:if="${policy.status == 'ACTIVE' and policy.claims.size() < 3 and …}"` is business logic – give the view model a method or a boolean field such as `canBeExtended` instead.
