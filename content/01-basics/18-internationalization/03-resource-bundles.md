---
title: Resource Bundles and Messages
minutes: 9
summary: |-
  - Texts live in **properties files** per language: `messages.properties` (base), `messages_de.properties`, `messages_de_AT.properties` – the code only uses keys.
  - `ResourceBundle.getBundle("messages", locale)` searches from specific to general: `de_AT` → `de` → (default locale) → base. A file only needs the keys that differ.
  - Placeholders with `MessageFormat`: `greeting=Hello, {0}!`, formatted arguments `{0,number,#,##0.00}`, `{1,date,medium}`.
  - Simple plurals with a choice: `{0,choice,0#no claims|1#one claim|1<{0} claims}`.
  - Since Java 9, properties bundles are read as UTF-8. In `MessageFormat` patterns, write an apostrophe as `''`.

  ```properties
  # messages_de.properties
  claims=Sie haben {0,choice,0#keine offenen Schäden|1#einen offenen Schaden|1<{0} offene Schäden}.
  ```
quiz:
  - question: '`messages_de_AT.properties` contains only `greeting`. Where does a German-Austrian user''s `claim.submit` text come from?'
    options: [Nowhere – an error is shown, '`messages_de.properties`, then the base `messages.properties` if needed', Always the base file, The browser translates it]
    answer: 1
    explanation: The lookup goes from the most specific bundle to the most general one. Regional files only hold the differences.
  - question: Which pattern greets a customer by name?
    options: ['`greeting=Hello, ${name}!`', '`greeting=Hello, {0}!`', '`greeting=Hello, %s!`', '`greeting=Hello, #name!`']
    answer: 1
    explanation: '`MessageFormat` uses numbered placeholders. Spring''s `MessageSource` and Thymeleaf''s `#{greeting(${name})}` use the same syntax.'
  - question: Why is `"Sie haben " + count + " Schäden"` in the code a problem?
    options: [It doesn't compile, 'The text can''t be translated, and the word order or plural form may differ in other languages', Strings with umlauts are not allowed, It is slower than a properties file]
    answer: 1
exercise:
  example: ex-message-catalog
  title: A message catalog with fallback
  task: |
    `Main.java` contains a small catalog with a base (English), a German and an Austrian part – like `messages.properties`, `messages_de.properties` and `messages_de_AT.properties`. Implement the lookup the way `ResourceBundle` and Spring do it:

    1. `candidates(locale)` returns the catalog keys to try, most specific first: `de-AT` → `["de-AT", "de", ""]`, `de` → `["de", ""]`.
    2. `text(key, locale)` returns the text of the first catalog that contains the key, or `"??key??"` if none does.
    3. `premiumLine(locale, amount)` fills the `premium` text with a `MessageFormat` for the locale, e.g. `Monatsbeitrag: 1.234,50 €`.
  checks:
    candidates: '`candidates` goes from the most specific to the base catalog'
    fallback: Missing texts come from the more general catalog
    missing-key: 'An unknown key gives `"??key??"`'
    placeholders: '`premiumLine` formats the amount for the locale'
---

# Resource Bundles and Messages

The first rule of i18n is: **no user-visible text in the code.** Instead, the code refers to a *key*, and the text for each language lives in a separate file. Translators can work on those files without touching Java, and adding a language means adding a file.

## Properties files per language

The standard format is a set of `.properties` files with the same base name and a locale suffix:

```properties
# messages.properties – the base bundle (here: English)
greeting=Hello, {0}!
claim.submit=Report claim
premium=Monthly premium: {0,number,#,##0.00} EUR
```

```properties
# messages_de.properties
greeting=Hallo, {0}!
claim.submit=Schaden melden
premium=Monatsbeitrag: {0,number,#,##0.00} €
```

```properties
# messages_de_AT.properties – only what differs in Austria
greeting=Grüß Gott, {0}!
```

In a Maven project they go into `src/main/resources`. Keys are usually grouped with dots by screen or domain (`claim.submit`, `claim.dateOfLoss`, `error.policy.notFound`).

> [!NOTE]
> Since Java 9, `ResourceBundle` reads properties files as **UTF-8**, so umlauts can be written directly. Older code bases still contain escapes like `Schäden` from the time when properties files had to be ISO-8859-1. Make sure your IDE saves them as UTF-8.

## Looking up texts and the fallback chain

`ResourceBundle.getBundle("messages", locale)` loads the bundle for a locale. It searches from the most specific to the most general file and combines them: a key missing in `messages_de_AT` is taken from `messages_de`, and then from the base `messages`.

::tryit{i18n-resource-bundle}

The example uses small Java classes instead of properties files (the playground only supports `.java` files), but the lookup is exactly the same. Notice:

- `de-AT` gets its own greeting, everything else from the German bundle.
- `fr-FR` has no bundle, so it gets the base texts – but the numbers are still formatted the French way, because `MessageFormat` uses the locale you pass.

> [!WARNING]
> By default, `getBundle` tries the **machine's default locale** before the base bundle. On a server configured with `de_DE`, a French user would then see German texts. The example switches this off with `ResourceBundle.Control.getNoFallbackControl(…)`; in Spring Boot the property is `spring.messages.fallback-to-system-locale=false` (next lesson).

## Placeholders with MessageFormat

Never build sentences by concatenation – word order differs between languages. `java.text.MessageFormat` fills numbered placeholders and formats the arguments for the locale:

```java
String pattern = bundle.getString("premium");   // "Monatsbeitrag: {0,number,#,##0.00} €"
new MessageFormat(pattern, Locale.GERMANY).format(new Object[] {new BigDecimal("1234.5")});
// "Monatsbeitrag: 1.234,50 €"
```

| Placeholder | Result (de-DE) |
|---|---|
| `{0}` | The argument as text |
| `{0,number,#,##0.00}` | `1.234,50` |
| `{0,number,percent}` | `4 %` |
| `{0,date,medium}` | `30.11.2026` (for a `java.util.Date`) |

Two pitfalls: an apostrophe starts a quoted section in `MessageFormat`, so write `Don''t` to get `Don't`. And `{0,date}` only works with the old `java.util.Date` – for `LocalDate`, format the date first with a `DateTimeFormatter` and pass the string.

## Plurals

"1 claims" looks sloppy. `MessageFormat` supports a simple *choice* format – the `#` separates the limit from the text, `<` means "more than":

```properties
claims=You have {0,choice,0#no open claims|1#one open claim|1<{0,number,integer} open claims}.
```

This covers German and English. Languages like Polish or Arabic have more plural forms; there, teams use ICU's `MessageFormat` (library ICU4J) or translate on the frontend, whose i18n libraries know the CLDR plural rules.

## A checklist for translatable code

- Every user-visible text has a key – including error messages, emails and PDF texts.
- One key per complete sentence; never glue sentence fragments together.
- The base bundle contains every key; regional bundles contain only differences.
- Missing keys are visible (`??claim.title??`) and found by a test, not by a customer.
