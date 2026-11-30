---
title: i18n in Spring Boot
minutes: 9
summary: |-
  - Spring Boot creates a `MessageSource` as soon as `messages.properties` exists; configure it with `spring.messages.basename`, and set `spring.messages.fallback-to-system-locale=false`.
  - Get texts in code with `messageSource.getMessage(code, args, locale)`; the current locale comes from `LocaleContextHolder.getLocale()` or a `Locale` controller parameter.
  - A `LocaleResolver` decides the user's locale: by default the `Accept-Language` header; with `CookieLocaleResolver` + `LocaleChangeInterceptor` a language switch like `?lang=en`.
  - Thymeleaf uses the same messages with `#{key}`; validation annotations reference keys with `message = "{key}"`.
  - REST backends for SPAs usually return **codes** (and parameters) and let the frontend translate – or localize error details with `Accept-Language`.

  ```properties
  spring.messages.basename=messages,errors
  spring.messages.fallback-to-system-locale=false
  ```
quiz:
  - question: How does Spring Boot decide the user's language by default?
    options: [From the server's default locale, 'From the `Accept-Language` header of the request', From a cookie called `lang`, It always uses English]
    answer: 1
    explanation: The default `AcceptHeaderLocaleResolver` reads the browser's language preferences. A cookie- or session-based resolver lets users switch the language themselves.
  - question: Which component changes the locale when a request contains `?lang=en`?
    options: ['`LocaleChangeInterceptor`', '`MessageSource`', '`DispatcherServlet` on its own', '`ResourceBundle`']
    answer: 0
    explanation: The interceptor reads the parameter and calls the `LocaleResolver`, which stores the choice – for example in a cookie.
  - question: An Angular app calls a Spring REST API. What is a common way to show a translated error message?
    options: [The API returns a German text and the frontend shows it, 'The API returns a stable error code (plus parameters), and the frontend translates it', The frontend parses the stack trace, The API returns HTML]
    answer: 1
---

# i18n in Spring Boot

Everything from the previous lessons – locales, message files, placeholders – is built into Spring. The Thymeleaf lesson in the Templating chapter showed `#{key}` in templates; this lesson looks at the parts behind it.

## MessageSource

Spring's abstraction for translated texts is the `MessageSource`. Spring Boot configures one automatically as soon as `src/main/resources/messages.properties` exists. It uses the same files, fallback chain and `{0}` placeholders as `ResourceBundle`.

```properties
# application.properties
spring.messages.basename=messages,errors          # several bundles: messages*.properties, errors*.properties
spring.messages.fallback-to-system-locale=false   # unknown language -> base bundle, not the server's locale
spring.messages.use-code-as-default-message=false # keep missing keys visible as errors
```

In a service or controller, inject it and pass the locale:

```java
@Service
class ClaimNotifications {

    private final MessageSource messages;

    ClaimNotifications(MessageSource messages) {
        this.messages = messages;
    }

    String confirmation(String claimNumber, BigDecimal reserve) {
        Locale locale = LocaleContextHolder.getLocale();   // the locale of the current request
        return messages.getMessage("claim.created", new Object[] {claimNumber, reserve}, locale);
    }
}
```

```properties
# messages_de.properties
claim.created=Ihr Schaden {0} wurde erfasst. Rückstellung: {1,number,#,##0.00} €.
```

`getMessage` throws a `NoSuchMessageException` for an unknown key. That's intentional – a missing translation should be found in a test, not hidden.

> [!TIP]
> Outside of a request – in a batch job that prints letters, for instance – there is no request locale. Take the locale from the data instead: the customer's preferred language is usually stored with the customer, and correspondence must be in that language.

## Choosing the user's locale

A `LocaleResolver` determines the locale of each request. Spring Boot's default is the `AcceptHeaderLocaleResolver`: it reads the browser's `Accept-Language` header, such as `de-DE,de;q=0.9,en;q=0.8`. In a controller you can simply declare a `Locale` parameter:

```java
@GetMapping("/policies/{number}")
String show(@PathVariable String number, Locale locale, Model model) { … }
```

Many applications offer a language switch in the header. For that, store the choice in a cookie (or the session) and let a `LocaleChangeInterceptor` react to a request parameter:

```java
@Configuration
class LocaleConfig implements WebMvcConfigurer {

    @Bean
    LocaleResolver localeResolver() {                    // the bean name must be "localeResolver"
        CookieLocaleResolver resolver = new CookieLocaleResolver("lang");
        resolver.setDefaultLocale(Locale.GERMANY);       // when there is no cookie yet
        return resolver;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");                // /policies?lang=en switches to English
        registry.addInterceptor(interceptor);
    }
}
```

| Resolver | Where the locale comes from | Typical use |
|---|---|---|
| `AcceptHeaderLocaleResolver` | `Accept-Language` header | Default; REST APIs |
| `CookieLocaleResolver` | A cookie, set by a language switch | Server-rendered web apps |
| `SessionLocaleResolver` | The HTTP session | Apps that already use sessions |
| `FixedLocaleResolver` | Always the same locale | Internal tools with one language |

## Templates and validation messages

In Thymeleaf, `#{claim.submit}` and `#{greeting(${customer.name})}` read from the same `MessageSource`, and `#temporals`/`#numbers` format with the request locale.

Validation messages can be translated too. Reference a key in curly braces:

```java
record ClaimForm(
        @NotBlank(message = "{claim.policyNumber.required}") String policyNumber,
        @PastOrPresent(message = "{claim.dateOfLoss.future}") LocalDate dateOfLoss) {}
```

Spring Boot resolves these keys from your `messages*.properties` (and from Bean Validation's own `ValidationMessages*.properties`). Without a `message`, you get the built-in translation of the validator, such as `darf nicht leer sein` for German.

## REST APIs and single-page apps

When an Angular or React frontend talks to a Spring REST API, the frontend usually owns the texts: it has its own translation files and knows the user's language. The backend then returns **stable codes and parameters**, not sentences:

```json
{
  "type": "https://api.example-insurance.de/problems/limit-exceeded",
  "title": "Limit exceeded",
  "status": 422,
  "code": "transfer.limit.exceeded",
  "limit": "5000.00",
  "currency": "EUR"
}
```

The frontend maps `transfer.limit.exceeded` to `Das Tageslimit von 5.000,00 € ist überschritten.` This keeps the API language-neutral and lets other clients (mobile apps, partner systems) translate in their own way. If the backend must deliver texts – for emails, PDFs or a simple server-rendered UI – it uses the `MessageSource` with the locale from `Accept-Language` or from the customer record.

> [!NOTE]
> Data can need translation too: product names, tariff descriptions, the reasons of a claim rejection. These live in the database, usually in a table with one row per language (`product_text(product_id, language, name)`), not in properties files.

## Testing translations

Two cheap tests catch most i18n bugs:

- **Completeness:** load every `messages_*.properties` and check that it has the same keys as the base file.
- **Formatting:** test formatted output for at least one German and one English locale – and remember the non-breaking space in `1.234,56 €`.
