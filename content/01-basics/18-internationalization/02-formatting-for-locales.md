---
title: Numbers, Dates and Text per Locale
minutes: 9
summary: |-
  - Numbers, money and percentages: `NumberFormat.getNumberInstance/getCurrencyInstance/getPercentInstance(locale)` – with `BigDecimal` for amounts.
  - Dates: `DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)` instead of fixed patterns like `"MM/dd/yyyy"`.
  - Store points in time as `Instant` (UTC); convert to the user's zone with `atZone(ZoneId.of("Europe/Berlin"))` only for display.
  - Sort names with `Collator.getInstance(locale)`, not with `String.compareTo` – otherwise `Özdemir` ends up after `Zimmermann`.
  - `toUpperCase()`/`toLowerCase()` without argument use the machine's locale; use `Locale.ROOT` for codes and keys.

  ```java
  DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.GERMANY).format(date);  // 04.03.2026
  "title".toUpperCase(Locale.ROOT);   // TITLE – on any server
  ```
quiz:
  - question: A booking happened at `2026-11-30T23:30:00Z`. How should you store it?
    options: [As the formatted German text, 'As an `Instant` (UTC) – convert to the user''s time zone only for display', As a `LocalDateTime` in the server's zone, As two strings for date and time]
    answer: 1
    explanation: The same instant is still November 30 in New York but already December 1 in Berlin. Store the instant; the business date depends on the zone you look from.
  - question: How do you sort customer names correctly for German users?
    options: ['`Collections.sort(names)`', '`names.sort(Collator.getInstance(Locale.GERMANY))`', '`names.sort(String.CASE_INSENSITIVE_ORDER)`', Convert all names to upper case first]
    answer: 1
  - question: Why is `code.toUpperCase()` risky for technical keys like `"title"`?
    options: [It is slow, 'It uses the default locale – on a Turkish system `"title"` becomes `"TİTLE"`', It only works for ASCII, It changes the string in place]
    answer: 1
---

# Numbers, Dates and Text per Locale

Java ships with the formatting rules of hundreds of locales (the Unicode CLDR data). Your job is to use them – and to always pass the user's locale.

## Numbers, money and percentages

`java.text.NumberFormat` has factory methods for the common kinds of numbers:

```java
Locale locale = Locale.GERMANY;
NumberFormat.getNumberInstance(locale).format(new BigDecimal("1234567.891"));   // 1.234.567,891
NumberFormat.getCurrencyInstance(locale).format(new BigDecimal("1234.56"));     // 1.234,56 €
NumberFormat.getPercentInstance(locale).format(new BigDecimal("0.035"));        // 4 %  (no decimals by default!)
```

Two details matter in business software:

- Pass a `BigDecimal`, never a `double` – the formatter then works with the exact value.
- Configure the precision you need: `setMinimumFractionDigits(2)` for amounts, `setMaximumFractionDigits(1)` to show an interest rate as `3,5 %`.

Parsing works the other way round – a German user types `1.234,56`, and a German `DecimalFormat` with `setParseBigDecimal(true)` turns it into `1234.56`. The money chapter in Intermediate covers formatting, parsing and storing amounts in depth.

## Dates and times

Fixed patterns are only right for one country. Localized formatters pick the order, separators and month names for the locale:

::tryit{i18n-dates-and-zones}

- `FormatStyle.SHORT`, `MEDIUM`, `LONG` and `FULL` choose how detailed the output is.
- Use a fixed pattern only where a format is prescribed – for example `dd.MM.yyyy` on a German form required by the business, or ISO `yyyy-MM-dd` in files and APIs.

## Time zones

A **date** like a birthday or the start of a policy (`LocalDate`) has no time zone. A **point in time** – when a transfer was booked, when a user logged in – does. The rule:

- **Store and transport `Instant`s** (UTC): in the database as `TIMESTAMP WITH TIME ZONE`, in JSON as `2026-11-30T23:30:00Z`.
- **Convert for display only**: `instant.atZone(ZoneId.of("Europe/Berlin"))` gives a `ZonedDateTime`, which you format for the user's locale.
- **Use zone IDs, not offsets**: `Europe/Berlin` knows about daylight saving time, `+01:00` doesn't.

In the example, the booking at 23:30 UTC on November 30 is already December 1 in Berlin. For a cut-off time ("transfers until 24:00 are booked today") the zone is a business decision – write it down and put it in configuration.

## Sorting and case

Text operations look harmless, but they depend on the language too:

::tryit{i18n-sorting-and-case}

- **Sorting:** `String.compareTo` compares character codes, so all lowercase and accented letters land after `Z`. A `Collator` knows the dictionary order of a language – `Müller` and `Mueller` next to each other, `Özdemir` among the O's.
- **Case:** in Turkish, the upper case of `i` is `İ` (with a dot). Code like `status.toUpperCase().equals("TITLE")` then fails on a server with a Turkish default locale. For technical strings – enum names, keys, codes, HTTP headers – always use `toUpperCase(Locale.ROOT)`. For text shown to users, use the user's locale: `"Straße"` becomes `"STRASSE"` in German.
- **Length:** a German translation is often 30 % longer than the English text. Leave room in layouts, PDFs and fixed-width fields.

> [!TIP]
> Static code analysis (for example the SpotBugs rule `DM_CONVERT_CASE` or Error Prone's `StringCaseLocaleUsage`) finds case conversions and formatters without an explicit locale. Many banks have such rules in their quality gates.
