---
title: Maps
minutes: 8
summary: |-
  - A **map** stores **key → value** pairs: `Map<String, Integer> tariffs` maps a tariff code to a premium.
  - Each key appears at most once. `put(key, value)` adds a pair or replaces the value of an existing key.
  - `get(key)` returns the value or `null` if the key is missing; `getOrDefault(key, fallback)` avoids the `null`.
  - `containsKey`, `remove`, `size`, `isEmpty` work as expected.
  - Iterate with `for (Map.Entry<String, Integer> e : map.entrySet())` – `e.getKey()`, `e.getValue()`.
  - `HashMap` has no defined order, `TreeMap` sorts by key, `Map.of(…)` is unmodifiable.

  ```java
  counts.put(type, counts.getOrDefault(type, 0) + 1);   // count occurrences
  ```
quiz:
  - question: 'What does `tariffs.get("TRAVEL")` return if the map has no key `"TRAVEL"`?'
    options: ['`0`', '`null`', 'An empty string `""`', It throws an exception]
    answer: 1
    explanation: Use `getOrDefault("TRAVEL", 0)` when a missing key should count as a default value.
  - question: 'A `HashMap` contains `"POL-1" -> 5000`. What happens on `put("POL-1", 8000)`?'
    options: [The map now has two entries for `POL-1`, The value for `POL-1` becomes `8000`, It throws an exception, Nothing – the old value stays]
    answer: 1
    explanation: Keys are unique. `put` on an existing key replaces the value.
  - question: 'What does `Map<String, List<Claim>>` describe?'
    options: [A list of strings, A map from a string key to a list of claims, A map from claims to strings, Two separate maps]
    answer: 1
    explanation: Read it as "map from `String` to list of `Claim`" – for example claims grouped by policy number.
exercise:
  example: ex-lists-claim-counts
  title: Tariffs and claim counts
  task: |
    Implement three map methods:

    1. `premiumFor(tariffs, code)` – the premium for a tariff code, or `0` if the code is unknown. The starter code crashes for unknown codes – why?
    2. `countByType(claimTypes)` – a map from each claim type to how often it occurs, e.g. `[water, fire, water]` → `{water=2, fire=1}`.
    3. `mostFrequent(counts)` – the key with the highest count, or `""` for an empty map.
  checks:
    premium-known: '`premiumFor` returns the premium of a known tariff'
    premium-unknown: '`premiumFor` returns `0` for an unknown tariff'
    count: '`countByType` counts each claim type'
    most-frequent: '`mostFrequent` returns the type with the highest count'
---

# Maps

A list answers "what's at position 3?". Business questions are usually different: "what does tariff `CAR-PLUS` cost?", "what's the limit for policy `POL-1001`?", "how many water damage claims did we have?". You look things up by a **key**. That's what a **map** does.

## Keys and values

A map stores pairs of **key → value**. Think of a dictionary: the word is the key, the explanation the value.

```java
Map<String, Integer> tariffs = new HashMap<>();
tariffs.put("CAR-BASIC", 480);
tariffs.put("CAR-PLUS", 720);
int premium = tariffs.get("CAR-PLUS");     // 720
```

`Map<String, Integer>` has two type arguments: the type of the keys (`String`) and the type of the values (`Integer`). Read it as "map **from** `String` **to** `Integer`".

The most important rule: **each key exists at most once**. `put` with a key that's already there replaces the old value. Values may repeat – two tariffs can cost the same.

## The most important methods

::tryit{lists-maps}

| Method | What it does |
|---|---|
| `put(key, value)` | adds a pair or replaces the value of an existing key |
| `get(key)` | returns the value, or `null` if the key is missing |
| `getOrDefault(key, fallback)` | returns the value, or `fallback` if the key is missing |
| `containsKey(key)` | `true` if the key exists |
| `remove(key)` | removes the pair |
| `size()` / `isEmpty()` | number of pairs / no pairs at all |
| `keySet()` / `values()` / `entrySet()` | the keys, the values, or the pairs – for loops |

> [!WARNING]
> `get` returns `null` for a missing key. If you unbox that into an `int` – `int p = tariffs.get("TRAVEL");` – you get a `NullPointerException`. Use `getOrDefault` or check with `containsKey` first.

## Counting with a map

Counting how often something occurs is one of the most common map tasks – claims per type, transactions per account, logins per user:

```java
Map<String, Integer> counts = new HashMap<>();
for (String type : claimTypes) {
    counts.put(type, counts.getOrDefault(type, 0) + 1);
}
```

For each type, read the current count (0 if the type is new), add 1 and put it back. After the loop, `counts` might be `{water=3, theft=2, fire=1}`.

## Iterating over a map

To visit every pair, loop over `entrySet()`. Each element is a `Map.Entry` with `getKey()` and `getValue()`:

```java
for (Map.Entry<String, Integer> entry : counts.entrySet()) {
    IO.println(entry.getKey() + ": " + entry.getValue());
}
```

If you only need the keys, loop over `keySet()`; for only the values, `values()`.

## `HashMap`, `TreeMap` and `Map.of`

Like `List`, `Map` is an interface with several implementations:

| Implementation | Order of the keys | Typical use |
|---|---|---|
| `HashMap` | none – may look random and can change | the default: fast lookups |
| `TreeMap` | sorted by key | sorted reports, readable output |
| `LinkedHashMap` | the order in which keys were added | keep input order |
| `Map.of(k1, v1, k2, v2, …)` | none | small fixed tables; unmodifiable |

Never rely on the order of a `HashMap` – if the output order matters, use a `TreeMap` or `LinkedHashMap`.

## Reading nested types

In real code, type arguments are often nested. Read them from the outside in:

- `Map<String, List<Claim>>` – a map from policy number to the list of its claims.
- `List<Map<String, Object>>` – a list of rows, each a map from column name to value (you'll see this with JDBC).

The angle brackets look intimidating at first, but they always answer the same question: *of what?*
