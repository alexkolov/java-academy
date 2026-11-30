---
title: Why Templates?
minutes: 9
summary: |-
  - A **template** is a document with placeholders; a **template engine** fills them with model data – for HTML pages, emails, letters and PDFs.
  - Building HTML with string concatenation in Java is unreadable and dangerous.
  - Template engines **escape** values by default: `<` becomes `&lt;`, so user input can't inject HTML or JavaScript (**cross-site scripting, XSS**).
  - In the Spring ecosystem, **Thymeleaf** is the standard; alternatives are FreeMarker, Mustache and JTE. JSP and Velocity are legacy.
  - Spring Boot needs only `spring-boot-starter-thymeleaf` and templates in `src/main/resources/templates/`.
quiz:
  - question: What is a template engine?
    options: [A database for HTML files, A program that fills placeholders in a template with data to produce text such as HTML, A tool that compiles Java to JavaScript, A web server]
    answer: 1
  - question: 'A customer enters `<script>…</script>` as their name, and the page shows it without escaping. What is this attack called?'
    options: [SQL injection, Cross-site scripting (XSS), Denial of service, Phishing]
    answer: 1
    explanation: The browser runs the injected script in the context of your site – it can read session data or change what the user sees. Escaping turns it into harmless text.
  - question: Which template engine is the usual choice in new Spring Boot projects with server-side HTML?
    options: [JSP, Thymeleaf, Velocity, Microsoft Word]
    answer: 1
    explanation: Thymeleaf has first-class Spring support and a Spring Boot starter. JSP doesn't work well with executable JARs, and Velocity support was removed from Spring.
exercise:
  example: ex-template-engine
  title: A tiny template engine
  task: |
    Complete the two methods in `Main.java`:

    1. `escape(text)` replaces the HTML special characters: `&` → `&amp;`, `<` → `&lt;`, `>` → `&gt;`, `"` → `&quot;`, `'` → `&#39;`. Replace `&` first – otherwise you would escape your own entities again.
    2. `render(template, values)` replaces every `${key}` in the template with the **escaped** value from `values`. The template's own HTML stays unchanged. The same key may appear several times.
    3. If a key has no value (`values.get(key)` returns `null`), throw an `IllegalArgumentException` – a letter with an empty name is worse than an error.

    `values` is a `Map`: `values.get("name")` returns the value for `"name"`.
  checks:
    escape: '`escape` replaces all five special characters'
    placeholders: '`render` replaces every `${key}` and keeps the other text'
    escaped-values: Values are inserted escaped
    missing: A missing value throws an `IllegalArgumentException`
---

# Why Templates?

In the MVC and controller chapters, a controller filled the `Model` and returned a view name – the actual HTML came from a *view*. This chapter is about that view: how model data becomes a page, an email or a PDF letter.

## The problem with HTML in Java

The plain-Java MVC example built its HTML with string concatenation:

```java
return "<h1>Your quote</h1><p>" + quote.customer() + ", age " + quote.age()
        + ": " + quote.premium() + " EUR per year</p>";
```

That works for one line. A real page has hundreds of lines of HTML, CSS classes, tables, forms and conditions – mixed into Java, it's impossible to read, and a web designer can't touch it. And there's a worse problem: **security**.

## Escaping and cross-site scripting

Whatever ends up in the HTML is interpreted by the browser. If a value contains HTML tags, they become part of the page – including `<script>` tags. Run the example and look at the third name:

::tryit{template-escaping}

This attack is called **cross-site scripting (XSS)**: an attacker stores a script (e.g. as their name or in a claim description), and it runs in the browser of every clerk who opens the page. It can steal the session or change what the clerk sees – one of the most common web vulnerabilities.

The defence is **escaping**: the five characters `& < > " '` are replaced by HTML entities (`&amp;`, `&lt;` …). The browser then *shows* `<script>` instead of running it. Good template engines escape every value **by default**, so you can't forget it.

## Templates and template engines

A **template** is a document with placeholders. A **template engine** takes a template and data and produces the final text:

```text
template:   <p>Dear ${name}, your premium is ${premium} EUR.</p>
data:       name = "Ada", premium = 450
result:     <p>Dear Ada, your premium is 450 EUR.</p>
```

The template is a separate file, written mostly in the target language (HTML), so designers and developers can work on it together. Logic stays in Java; the template only *displays*.

## Template engines in the Java world

| Engine | Status | Notes |
|---|---|---|
| **Thymeleaf** | Standard for Spring Boot | "Natural templates": valid HTML files that open in a browser; strong Spring integration |
| **FreeMarker** | Widespread | Its own template language; popular for emails, documents and code generation |
| **Mustache** | Small, "logic-less" | Very simple syntax `{{name}}`; same templates also usable in JavaScript |
| **JTE** | Modern | Templates are compiled and type-checked at build time – fast, errors found early |
| **JSP** (Jakarta Server Pages) | Legacy | The classic of Java EE; still found in old applications, works poorly with Spring Boot's executable JARs |
| **Velocity** | Legacy | Old Apache engine; Spring dropped its support |

All of them have a Spring Boot starter or integration, and the controller code is the same – only the view changes. In this chapter we use **Thymeleaf**.

## Thymeleaf in a Spring Boot project

Add the starter:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
```

Spring Boot configures a view resolver that maps view names to files:

```text
controller returns "quote"  →  src/main/resources/templates/quote.html
static files (CSS, images)  →  src/main/resources/static/
```

> [!TIP]
> During development, templates are cached by default, so changes need a restart. Add `spring-boot-devtools` (or set `spring.thymeleaf.cache=false`) to see template changes after a browser refresh.

## Practice: a tiny template engine

To see what happens inside a template engine, build a small one: replace every `${key}` with the escaped value. The values come in a `Map` – a lookup table from key to value: `Map.of("name", "Ada")` creates one, and `values.get("name")` returns `"Ada"` (or `null` if the key is missing).
