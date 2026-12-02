---
title: Unit Tests with JUnit
minutes: 9
summary: |-
  - **JUnit** (Jupiter API, versions 5 and 6) is the standard test framework for Java; Spring Boot's `spring-boot-starter-test` brings it along with AssertJ and Mockito.
  - Tests live in `src/test/java`, mirror the package of the class under test and run with `mvn test` (Maven Surefire plugin).
  - A test is a method annotated with `@Test`, structured as **Arrange – Act – Assert**.
  - `assertEquals(expected, actual)` checks a value, `assertThrows(Type.class, () -> …)` checks an exception; AssertJ's `assertThat(x).isEqualTo(y)` reads more fluently.
  - Name tests after the behavior: `roundsCommerciallyToCents`, not `test2`. Test the boundaries of every rule.

  ```java
  @Test
  void addsInsuranceTax() {
      assertEquals(new BigDecimal("119.00"), calculator.grossPremium(new BigDecimal("100.00")));
  }
  ```
quiz:
  - question: Where does Maven expect the test classes?
    options: ['`src/main/java`', '`src/test/java`', '`target/test`', 'In the same file as the class under test']
    answer: 1
    explanation: Test code is compiled separately and never ends up in the production JAR. Surefire runs it in the `test` phase.
  - question: What are the three parts of a well-structured test?
    options: [Compile – Run – Print, Arrange – Act – Assert, Given – Throw – Catch, Setup – Debug – Deploy]
    answer: 1
    explanation: Arrange the input and objects, act by calling the code under test once, assert on the result.
  - question: The rule is "18 to 24 years pay a surcharge". Which ages are the most valuable test cases?
    options: [Only 20, '17, 18, 24 and 25 – the edges of the rule', Random ages between 0 and 100, Only 18]
    answer: 1
    explanation: Bugs cluster at boundaries (`<` vs `<=`). Test the last value inside and the first value outside each rule.
exercise:
  example: ex-premium-boundaries
  title: Let the tests find the bugs
  task: |
    `Premium.yearly(base, age)` calculates a car insurance premium. The rules are in the comment above the method – but the implementation has bugs.

    1. Press **Run**: the small test suite in `Main.java` shows which tests fail.
    2. Fix `Premium.java` until all tests pass.
    3. Press **Check** – the hidden checks test a few more ages and the rounding.
  checks:
    young-drivers: 18 and 24 year olds pay 25 % surcharge
    boundary-25: A 25-year-old pays the base premium
    boundary-65: 64 pays the base premium, 65 and older get 10 % discount
    too-young: Drivers under 18 are rejected with an `IllegalArgumentException`
    rounding: The result is rounded to cents (`HALF_UP`)
---

# Unit Tests with JUnit

A **unit test** checks one small piece of code – usually one method of one class – without a database, network or framework. It runs in milliseconds, so you can have thousands of them and run them all the time.

## How JUnit works

Before looking at JUnit itself, here is the idea in plain Java. The code under test calculates a gross premium; three test methods check it; a tiny "framework" runs them and reports the result:

::tryit{testing-first-tests}

One test fails with `expected: <118.99> but was: <118.98>` – exactly the kind of message JUnit prints. Change `RoundingMode.DOWN` to `RoundingMode.HALF_UP` and run again: all green.

JUnit does the same, just with much more comfort: it finds test methods by annotation, runs each one with a fresh object, reports results to your IDE and build tool, and offers many assertions.

## A JUnit test class

In a Maven project, the class under test and its test sit in the same package, but in different source folders:

```text
src/main/java/de/example/premium/PremiumCalculator.java
src/test/java/de/example/premium/PremiumCalculatorTest.java
```

```java
package de.example.premium;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PremiumCalculatorTest {

    private final PremiumCalculator calculator = new PremiumCalculator();

    @Test
    void addsInsuranceTax() {
        // Arrange
        BigDecimal net = new BigDecimal("100.00");

        // Act
        BigDecimal gross = calculator.grossPremium(net);

        // Assert
        assertEquals(new BigDecimal("119.00"), gross);
    }

    @Test
    void rejectsNegativePremium() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.grossPremium(new BigDecimal("-1.00")));
    }
}
```

- `@Test` marks a test method. JUnit creates a **new instance** of the class for every test, so tests can't influence each other through fields.
- Test classes and methods don't need to be `public`.
- `assertEquals(expected, actual)` – the expected value comes first. Mixing them up produces confusing messages.
- `assertThrows` checks that the code throws the right exception – error cases are behavior, too.

> [!WARNING]
> `BigDecimal.equals` compares the scale: `119.0` and `119.00` are *not* equal. Either compare with values of the same scale, as above, or use `compareTo` / AssertJ's `isEqualByComparingTo`.

## Running the tests

`spring-boot-starter-test` (or `junit-jupiter` on its own) goes into the POM with **scope `test`**, so it's never shipped with the application. It brings JUnit, AssertJ and Mockito – enough for plain unit tests. For Spring's test slices, Spring Boot 4 adds a test starter per technology (next lesson):

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

```bash
./mvnw test                               # all unit tests (Maven Surefire plugin)
./mvnw test -Dtest=PremiumCalculatorTest  # just one class
```

In the IDE, a green arrow next to the class or method runs a single test – that's how you'll run them most of the time.

## AssertJ and more JUnit features

The Spring Boot test starter includes **AssertJ**, whose fluent assertions read like sentences and give detailed messages:

```java
assertThat(calculator.grossPremium(new BigDecimal("100.00"))).isEqualByComparingTo("119.00");
assertThat(policies).hasSize(2).extracting(Policy::number).containsExactly("KFZ-1", "KFZ-2");
assertThatThrownBy(() -> calculator.grossPremium(new BigDecimal("-1")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("negative");
```

A few more things you'll see often:

- `@DisplayName("Young drivers pay 25 % more")` – a readable name in the report.
- `@BeforeEach` – runs before every test, for shared setup.
- `@ParameterizedTest` with `@CsvSource` – one test method, many input rows:

```java
@ParameterizedTest
@CsvSource({ "18, 125.00", "24, 125.00", "25, 100.00", "64, 100.00", "65, 90.00" })
void premiumDependsOnAge(int age, BigDecimal expected) {
    assertThat(Premium.yearly(new BigDecimal("100.00"), age)).isEqualByComparingTo(expected);
}
```

The Intermediate chapter *Testing with JUnit* goes deeper into these features.

## What to test

- **Name tests after behavior**, so a failing test explains itself: `youngDriversPaySurcharge` instead of `testYearly2`.
- **Test boundaries.** Most bugs hide at the edges of rules: `age < 25` vs `age <= 25`. Test the last value inside and the first value outside.
- **Test error cases**: invalid input, missing data, the exception and its message.
- **One behavior per test.** Several assertions are fine if they check the same behavior.
- **Don't test the framework or trivial getters** – test your logic.

The exercise below is a typical case: the code looks reasonable, but the boundary tests reveal the bugs.
