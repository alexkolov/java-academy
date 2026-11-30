---
title: What Makes a Good Test
minutes: 7
summary: |-
  - Good tests are **fast**, **independent**, **repeatable** (deterministic), **self-checking** and **readable** – a failing test should explain itself.
  - Make time and randomness controllable: inject a `Clock` (fixed in tests) instead of calling `LocalDate.now()` directly.
  - **Code coverage** (JaCoCo) shows which lines the tests executed – not whether they checked anything. Use it to find untested code, not as a goal in itself.
  - **Mutation testing** (PIT) checks whether your tests notice deliberate bugs.
  - Write the test for a bug *before* you fix it; with **TDD** you write the test before the code.
quiz:
  - question: A method calls `LocalDate.now()` to check if a payment is overdue. Why is it hard to test?
    options: [Dates cannot be compared, The result depends on the day the test runs, '`LocalDate` is deprecated', It needs a database]
    answer: 1
    explanation: Pass a `Clock` into the code instead. In production it's the system clock, in tests `Clock.fixed(…)` – the test gives the same result every day.
  - question: Your project reaches 95 % line coverage. What does that tell you?
    options: [The code has almost no bugs, 95 % of the lines were executed by some test – not necessarily checked, 95 % of the tests passed, The tests are fast]
    answer: 1
    explanation: A test without assertions also creates coverage. Coverage shows where tests are missing; it can't show that the existing ones are good.
  - question: A bug is reported in production. What is a good first step?
    options: [Fix the code and deploy immediately, Write a test that reproduces the bug and fails then fix the code, Delete the failing tests, Increase the coverage threshold]
    answer: 1
---

# What Makes a Good Test

A test suite is code, too – it has to be maintained for as long as the application lives. Good tests make change easier; bad tests make it harder. Here is what separates the two.

## Five properties of good tests

Often summarized as **FIRST**:

| Property | Meaning | Breaks when … |
|---|---|---|
| **Fast** | Milliseconds for unit tests, so you run them all the time | Tests start Spring or Docker without need |
| **Independent** | Any test can run alone and in any order | Tests share data or rely on the previous test |
| **Repeatable** | Same result on every run and every machine | Tests depend on the current date, random values, the network |
| **Self-checking** | Pass or fail on their own – no reading output | A test prints results and someone has to look |
| **Timely / readable** | Written with the code; the name and body explain the rule | Names like `test1`, 40 lines of setup |

A failing test should tell you *what* broke without opening a debugger: `youngDriversPaySurcharge: expected 125.00 but was 100.00` is a bug report you can act on.

## Make time and randomness controllable

Code that asks "what day is it?" gives different results on different days – and a test that passes in January can fail in February. The solution: let the code receive a `Clock` instead of calling `LocalDate.now()`. In production you pass the system clock; in tests a fixed one:

::tryit{testing-fixed-clock}

The same applies to random numbers (pass a `Random` with a fixed seed), generated IDs and anything read from the environment. In Spring you declare a `Clock` bean and inject it like any other dependency.

## Code coverage and its limits

**JaCoCo** measures which lines and branches the tests executed and creates an HTML report – in many projects the CI pipeline also sends it to **SonarQube**, which often enforces a minimum, for example 80 % on new code.

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

Coverage is useful to find code no test touches. But it can't tell whether a test *checks* anything: a test without a single assertion still produces coverage. Teams that chase 100 % end up testing getters and mocking everything.

**Mutation testing** with PIT (`pitest`) goes further: it changes your code on purpose – `<` becomes `<=`, `+` becomes `-` – and runs the tests. If they still pass, that "mutant" survived, and you've found a check that is missing.

## Tests first?

- **Bug first, test first:** when a bug is reported, first write a test that reproduces it and fails. Then fix the code. The test proves the fix and prevents the bug from coming back.
- **Test-driven development (TDD):** write a failing test for the next small piece of behavior, write just enough code to make it pass, then clean up (*red – green – refactor*). It produces testable designs and a complete suite as a by-product.

Whether or not your team practices TDD strictly, the habit of thinking about the test before the code leads to smaller methods, clearer interfaces and fewer surprises.
