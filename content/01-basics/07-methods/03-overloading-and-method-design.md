---
title: Overloading and Method Design
minutes: 7
summary: |-
  - **Overloading:** several methods with the same name but different parameter lists (number or types). The compiler picks the one that matches the arguments.
  - The return type alone can't distinguish overloads.
  - Name methods after what they do: verbs (`calculatePremium`), questions for `boolean` (`isAdult`, `hasClaims`).
  - **One task per method**, small enough to read at a glance. If you need "and" to describe it, split it.
  - **Pure methods** depend only on their parameters and change nothing else – easiest to understand, reuse and test.
quiz:
  - question: Which pair of methods is a valid overload?
    options:
      - '`int fee(int a)` and `double fee(int a)`'
      - '`int fee(int a)` and `int fee(int b)`'
      - '`int fee(int a)` and `int fee(int a, int b)`'
      - '`int fee(int a)` and `int Fee(int a)`'
    answer: 2
    explanation: Overloads need different parameter lists. A different return type or parameter name is not enough; `Fee` is simply a different name.
  - question: Which name fits a method that returns `true` if a policy has open claims?
    options: ['`claims`', '`checkClaims`', '`hasOpenClaims`', '`doIt`']
    answer: 2
    explanation: Questions like `has…`, `is…` or `can…` read naturally in conditions – `if (hasOpenClaims(policy))`.
  - question: Why is a pure method easy to test?
    options: [It runs faster, The same arguments always give the same result and nothing else changes, It cannot throw exceptions, It has no parameters]
    answer: 1
---

# Overloading and Method Design

Writing a method that works is the first step. Writing one that the next developer – often you, six months later – understands immediately is the real skill. Client projects in banks and insurers live for decades, so readable code is worth a lot.

## Overloading

Sometimes the same operation makes sense for different inputs. Instead of inventing names like `describeInt` and `describeDouble`, Java lets you **overload** a method: same name, different parameter lists.

::tryit{methods-overloading}

The compiler picks the overload whose parameters match the arguments:

- `describe(1200)` → the `int` version,
- `describe(1200.5)` → the `double` version,
- `describe("POL-1001", 1200)` → the version with two parameters.

The parameter lists must differ in the **number** or the **types** of parameters. A different return type or different parameter names are not enough – the compiler couldn't tell from a call like `describe(5)` which one you mean.

You already use overloads all the time: `IO.println` accepts strings, numbers, booleans and more.

> [!TIP]
> Overloads should do the *same thing* for different inputs. If two methods do different things, give them different names.

## Naming

A good name makes a comment unnecessary. Common conventions:

| Kind of method | Pattern | Examples |
|---|---|---|
| Does or computes something | verb in camelCase | `calculatePremium`, `transfer`, `formatIban` |
| Answers yes/no | `is`/`has`/`can` + adjective or noun | `isAdult`, `hasOpenClaims`, `canWithdraw` |
| Converts | `to…` / `from…` | `toCents`, `fromCents` |

Avoid vague names like `process`, `handle`, `doIt` or `data`. Use the words of the business: if the department says "deductible", call it `deductible`, not `ownShare`.

## One task per method, small methods

A method should do **one** thing. A quick test: describe what it does in one sentence. If the sentence contains "and" – "reads the input *and* calculates the premium *and* prints a letter" – split it into several methods.

Small methods have big advantages:

- You can read them at a glance, without scrolling.
- Their names document the steps: `base + ageSurcharge(age) + regionSurcharge(city)` reads like the business rule.
- When a rule changes, you change one small method.

A rough guide: if a method no longer fits on your screen, look for parts you can extract. IDEs help – *Extract Method* (Ctrl+Alt+M in IntelliJ) turns selected lines into a new method.

## Pure methods

A **pure method** has two properties:

1. Its result depends **only on its parameters** – not on input, the time, or variables outside the method.
2. It **changes nothing** else – it doesn't print, doesn't modify its arguments.

`ageSurcharge(int age)` is pure: `ageSurcharge(22)` is 300, today, tomorrow and in every test. A method that reads `IO.readln` or prints a letter is not – you'd need to type input or read the console to check it.

The practical recipe: keep the **rules** in pure methods, and keep input and output in a thin outer layer like `main`. You'll find the same structure in Spring applications later: services contain the rules, controllers do the input and output.
