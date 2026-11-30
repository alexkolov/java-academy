---
title: i18n, l10n and Locales
minutes: 7
summary: |-
  - **Internationalization (i18n)** prepares the code for many languages and regions; **localization (l10n)** adds one concrete language and region (translations, formats).
  - What changes per region: texts, number and currency formats, dates and times, time zones, sorting, sometimes the reading direction.
  - A `Locale` names a language plus optional region: `de-DE`, `de-AT`, `en-GB`. Create it with `Locale.forLanguageTag("de-AT")` or constants like `Locale.GERMANY`.
  - Never hard-code texts or formats; pass the user's `Locale` to every formatting API.
  - Language and currency are independent: a German customer may hold a USD account.

  ```java
  NumberFormat.getCurrencyInstance(Locale.GERMANY).format(new BigDecimal("1234.56"));  // 1.234,56 €
  NumberFormat.getCurrencyInstance(Locale.US).format(new BigDecimal("1234.56"));       // $1,234.56
  ```
quiz:
  - question: What is the difference between internationalization and localization?
    options:
      - They are the same
      - i18n prepares the code for any language and region; l10n adds one concrete language and region
      - i18n is about translations, l10n about time zones
      - l10n is done by developers, i18n by translators
    answer: 1
    explanation: You internationalize once (texts out of the code, locale-aware formatting); then every new language is "just" a localization – new message files, no code changes.
  - question: Which code creates the locale for German as spoken in Austria?
    options: ['`Locale.forLanguageTag("de-AT")`', '`new Locale("Austria")`', '`Locale.GERMAN`', '`Locale.of("AT")`']
    answer: 0
    explanation: Language tags follow BCP 47 – lowercase language, uppercase region, joined by a hyphen.
  - question: Why should you not build an amount text with `amount + " €"`?
    options: [It is too slow, 'Separators and the position of the symbol differ by locale – `1.234,56 €` vs `€1,234.56`', The euro sign is not allowed in Java strings, '`BigDecimal` cannot be concatenated']
    answer: 1
---

# i18n, l10n and Locales

A bank in Frankfurt serves customers in German and English, an insurer sells policies in Austria and Switzerland, and the online banking app must show `1.234,56 €` to one user and `€1,234.56` to another. Building software that adapts to language and region is called **internationalization**.

## i18n, l10n and g11n

The words are long, so developers count the letters in between:

| Term | Meaning | Who does it |
|---|---|---|
| **i18n** – internationalization | Prepare the application so it *can* support any language and region: texts out of the code, locale-aware formatting, Unicode everywhere | Developers, once |
| **l10n** – localization | Adapt it to *one* language and region: translate the texts, check formats, legal wording | Translators and the business, per language |
| **g11n** – globalization | The umbrella term for both, including business processes | The whole organization |

The point of i18n is that adding a language later is a localization task – new message files, no code changes. Retrofitting i18n into an application that has German strings spread through 500 classes is expensive, so plan it from the start, even if "we only need German today".

## What changes between regions

Translations are only part of it. The same data looks different depending on where the reader is:

::tryit{i18n-locale-formats}

Look at the details:

- **Numbers:** Germany uses `,` for decimals and `.` for thousands, the US the other way round, Switzerland an apostrophe `’`.
- **Currency:** the symbol goes after the amount in Germany (`1.234,56 €`), before it in Austria (`€ 1.234,56`) and the US.
- **Dates:** `30.11.2026` in Germany, `Nov 30, 2026` in the US. A date like `03/04/2026` is the 3rd of April for Germans but March 4th for Americans.
- **Hidden characters:** the space in `1.234,56 €` is a *non-breaking space* (U+00A0), so the amount never wraps away from its symbol. French uses an even narrower one as a thousands separator.

> [!WARNING]
> Because of these special spaces, `"1.234,56 €".equals(formatted)` with a normal space is `false`. In tests, compare the `BigDecimal` value – or compare formatted strings that you produced with the same formatter.

Other aspects you'll meet: time zones, sorting order of names with umlauts, upper and lower case rules, and right-to-left scripts such as Arabic.

## The Locale class

Java describes a language and region with `java.util.Locale`. Every formatting API accepts one:

```java
Locale german = Locale.GERMANY;                      // de-DE, constant
Locale austrian = Locale.forLanguageTag("de-AT");    // from a language tag (BCP 47)
Locale swiss = Locale.of("de", "CH");                // language + region
Locale english = Locale.ENGLISH;                     // language only: en

austrian.getLanguage();          // "de"
austrian.getCountry();           // "AT"
austrian.toLanguageTag();        // "de-AT"
austrian.getDisplayName(Locale.GERMAN);   // "Deutsch (Österreich)"
```

The language tag `de-AT` is the format you'll see in HTTP headers (`Accept-Language: de-AT,de;q=0.9,en;q=0.8`), browser settings and Spring configuration.

> [!NOTE]
> Language and currency are separate things. A German customer with a USD account sees German formatting with a dollar sign. The locale decides *how* to write it; the currency of the amount decides *which* symbol – see the money lesson in Intermediate.

## Rules of thumb

- **No hard-coded texts** in code that users see – they go into message files (lesson 3).
- **No hand-made formats** like `amount + " €"` or `day + "." + month` – use formatters with a `Locale` (next lesson).
- **Pass the locale explicitly.** Methods without a locale argument use the *default locale of the machine* – which on a server is whatever the operations team configured, not the user's language.
- **Calculate and store neutral values:** `BigDecimal` plus ISO currency code, `Instant` or `LocalDate` – format only at the edges (UI, PDF, email).
- **UTF-8 everywhere:** source files, properties files, database, HTTP responses.
