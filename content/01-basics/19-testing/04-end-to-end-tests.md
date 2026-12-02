---
title: End-to-End Tests for Backend and Frontend
minutes: 9
summary: |-
  - **Backend E2E / API tests** start the application on a real port and call it over HTTP, e.g. with `RestTestClient` or REST Assured. Maven runs them with the **Failsafe** plugin (`*IT` classes, `mvn verify`).
  - **Frontend unit tests** check components in isolation – in Angular with `TestBed` and Vitest, in React with Vitest/Jest and Testing Library.
  - **Frontend E2E tests** drive a real browser: **Playwright** is the common choice today, Selenium and Cypress are alternatives.
  - Select elements like a user does – by role and label, not by CSS classes – and wrap pages in **page objects**.
  - E2E tests are slow and can be **flaky**: rely on auto-waiting instead of sleeps, keep test data independent, and test only the main user journeys.
  - Add automated **accessibility checks** (axe) to browser tests.
quiz:
  - question: Which Maven plugin typically runs integration and API tests named `*IT` in the `verify` phase?
    options: [Surefire, Failsafe, Shade, Jacoco]
    answer: 1
    explanation: Surefire runs unit tests in the `test` phase; Failsafe runs integration tests after packaging and still lets Maven clean up before failing the build.
  - question: How should a Playwright test find the "Calculate" button?
    options: ['By its CSS class, e.g. `.btn-primary-2`', 'By its role and name, e.g. `getByRole(''button'', { name: ''Calculate'' })`', By its pixel position, By waiting 5 seconds and clicking the first button]
    answer: 1
    explanation: Role and accessible name are what users (and screen readers) see. They survive redesigns and also check that the button is accessible.
  - question: An E2E test sometimes passes and sometimes fails without any code change. What is it called?
    options: [A flaky test, A mock, A regression, A smoke test]
    answer: 0
---

# End-to-End Tests for Backend and Frontend

Unit and slice tests check the pieces. **End-to-end (E2E) tests** check that the pieces work together the way a user or a client system experiences them. In bank and insurance projects, the typical setup is a Spring Boot backend with a REST API and an Angular or React frontend – and both sides have their own tests.

## Backend: API tests against the running application

An API test starts the whole application on a random port and talks to it over real HTTP, exactly like the frontend or another service would. Spring Framework 7 offers `RestTestClient` for this; many projects use **REST Assured**:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class QuoteApiIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @LocalServerPort
    int port;

    @Test
    void createsAQuote() {
        given()
            .port(port)
            .contentType("application/json")
            .body("""
                  { "age": 24, "vehicle": "COMPACT", "postcode": "50667" }
                  """)
        .when()
            .post("/api/quotes")
        .then()
            .statusCode(201)
            .header("Location", containsString("/api/quotes/"))
            .body("yearlyPremium", equalTo(612.5f));
    }
}
```

Such tests are slower than unit tests, so Maven runs them separately: classes ending in `Test` run with **Surefire** in `mvn test`, classes ending in `IT` with the **Failsafe** plugin in `mvn verify`:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-failsafe-plugin</artifactId>
    <executions>
        <execution>
            <goals>
                <goal>integration-test</goal>
                <goal>verify</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

In larger landscapes, E2E tests also run against a deployed **test environment** with all services – often a separate test project that the CI pipeline starts after each deployment.

## Frontend: component tests

Frontend code has unit tests too. In Angular, a component test renders one component with `TestBed` – in a simulated browser, without a backend. Since Angular 21, Vitest is the default test runner:

```text
// quote-form.spec.ts
it('shows the premium after calculating', async () => {
  const fixture = TestBed.createComponent(QuoteForm);
  const quotes = TestBed.inject(QuoteService);
  vi.spyOn(quotes, 'calculate').mockResolvedValue({ yearlyPremium: '612.50' });

  fixture.nativeElement.querySelector('button').click();
  await fixture.whenStable();

  expect(fixture.nativeElement.textContent).toContain('612.50');
});
```

React projects use Vitest or Jest with **Testing Library**. The idea is the same as Mockito on the backend: the HTTP service is replaced by a stub.

## Frontend: browser tests with Playwright

A browser E2E test opens the real application in Chromium, Firefox or WebKit and clicks through it like a user. **Playwright** is the most common tool for new projects; it waits automatically until elements are ready, records traces of failed runs and runs tests in parallel:

```text
// quote.spec.ts
test('a young driver gets a quote', async ({ page }) => {
  await page.goto('/quote');
  await page.getByLabel('Age').fill('24');
  await page.getByLabel('Postcode').fill('50667');
  await page.getByRole('button', { name: 'Calculate' }).click();

  await expect(page.getByRole('status')).toContainText('612.50 €');
});
```

Playwright also exists for Java, so a backend team can write browser tests in JUnit. **Selenium** is the long-standing standard you'll find in many existing bank projects; **Cypress** is another popular JavaScript tool.

### Page objects

When many tests use the same page, wrap its details in a **page object** – a class with methods like `fillAge(24)` and `calculate()`. If the page changes, you fix one class instead of fifty tests.

### Flaky tests

E2E tests involve a browser, a server, a database and the network – so more can go wrong. A test that sometimes fails without a code change is called **flaky**. Typical causes and fixes:

- Fixed waits (`sleep(2000)`) – use the tool's auto-waiting and assertions that retry.
- Tests depending on each other or on shared data – each test creates its own data.
- Selectors on CSS classes or positions – use roles, labels and test ids.
- Time and randomness – fix the clock and the seed in the test environment.

Treat a flaky test as a bug: a suite people learn to ignore protects no one.

## Accessibility checks

Public-facing portals of banks and insurers must be accessible (in the EU, the European Accessibility Act applies from 2025). Browser tests can check this automatically with **axe**:

```text
const results = await new AxeBuilder({ page }).analyze();
expect(results.violations).toEqual([]);
```

Automated checks find missing labels, poor contrast or invalid ARIA – not everything, but a lot, on every build.
