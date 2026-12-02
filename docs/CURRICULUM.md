# Java Academy – curriculum outline

Draft from online research (November 2026), to be refined with the course materials in `materials/`.
Target version: **Java 25** (LTS since September 2025). Audience: trainees and developers, Basics assumes no Java
knowledge.

## Goal and focus

The academy prepares **IT consultants for software development at insurance companies and banks in Germany**.
That shapes the content:
- **Spring and Spring Boot** are the framework focus. Basics introduces them once the Java fundamentals and Maven are in
  place (why a framework, what Spring does, alternatives, persistence in brief); Intermediate goes through Spring core,
  web, persistence and deployment step by step.
- The most common real-world stack is preferred: Maven, Spring Boot, Spring Data JPA with Hibernate, Flyway,
  PostgreSQL/Oracle, Docker, Kubernetes.
- Examples use the domain where it helps: policies, premiums, claims, accounts, transfers. Money is `BigDecimal`.
- Topics that matter in regulated finance get extra weight: transactions and consistency, security, auditability,
  batch processing, legacy systems (Java EE application servers, mainframe integration) and migrating them.

**Legend**
- **[RUN]**: a runnable `::tryit` example is especially valuable here.
- **[EX]**: an auto-checked exercise fits well.
- **✅**: a seed lesson already exists in `content/`.

Folder names (`NN-slug`) are the planned content paths, e.g. `content/01-basics/03-strings-and-input/`.

## Where the modern Java features go

| Feature (status in Java 25) | Level / chapter |
|---|---|
| Compact source files, instance `main`, `java.lang.IO` (JEP 512, final) | Basics 1 – from the very first program |
| `var`, text blocks, switch expressions, `instanceof` patterns | Basics 3–5 |
| Records, enums with `switch` | Basics 10 |
| Classic `public static void main(String[] args)`, packages | Basics 9 (the switch from compact files to classes) |
| Flexible constructor bodies (JEP 513, final) | Intermediate 1 |
| Sealed types, record patterns, pattern-matching `switch`, unnamed `_` | Intermediate 2 |
| Sequenced Collections (Java 21) | Intermediate 5 |
| Stream Gatherers (final in Java 24) | Intermediate 7 |
| Virtual threads, scoped values (JEP 506, final) | Intermediate 10 |
| Module import declarations (JEP 511, final) | Intermediate 11 |
| Not covered (preview in 25): primitive patterns (JEP 507), structured concurrency (JEP 505), stable values | – |

Compact source files are used up to Basics chapter 8; the University of Helsinki MOOC and Oracle's learn.java take the
same approach.

---

## Level 1: Basics

### 01 `getting-started`: Getting Started
What Java is, which versions exist, how to install it, your first program and the key concepts of the language.
- ✅ **What is Java?** Source → `javac` → bytecode → JVM, JDK vs JRE, the LTS release cycle.
- ✅ **Java versions and installation:** Java SE vs Jakarta EE vs Java ME, release cycle and LTS versions (8–25), OpenJDK distributions (Temurin, Corretto, Oracle JDK licensing), installing a JDK (`winget`, `brew`, `apt`, SDKMAN!), `JAVA_HOME`, `java Main.java` (source launcher), JShell, IDEs.
- ✅ **Your first program** [RUN] [EX]: `void main()`, `IO.println`/`print`, statements, comments, reading compiler errors.
- ✅ **Key concepts of Java** [RUN]: static typing, classes and objects, the four OOP principles (encapsulation, abstraction, inheritance, polymorphism), garbage collection, exceptions, standard library, ecosystem and backward compatibility – an overview, details follow in later chapters.

### 02 `ides`: IDEs

Short overview, then the two IDEs that matter most on client projects. Read-and-quiz lessons (the runner can't run an IDE).
- ✅ **What an IDE does:** editor vs IDE, what the IDE adds (completion, inline errors, quick fixes, navigation, refactoring, debugger, build-tool import, tests, Git), the landscape (IntelliJ IDEA, Eclipse/Spring Tools, VS Code, NetBeans), what banks and insurers use, the build file as the single source of truth, AI assistants in brief.
- ✅ **IntelliJ IDEA:** one distribution since 2025.3 (free features vs. subscription), Toolbox App, opening a Maven project, the project JDK, running compact source files, run configurations, the most important shortcuts, the debugger (breakpoints, stepping, evaluate), refactoring, the Maven tool window.
- ✅ **VS Code:** *Extension Pack for Java* and *Spring Boot Extension Pack*, how VS Code finds the JDK (`java.configuration.runtimes`), Run/Debug code lenses, `launch.json`, shortcuts, debugger, Maven and test views, settings in `.vscode/` – and when VS Code is the better choice.

### 03 `variables-and-types`: Variables and Types
Storing data and calculating with it.
- ✅ **Variables and primitive types** [RUN]: `int`, `long`, `double`, `boolean`, `char`; declaring, assigning, printing; why static types catch mistakes early.
- ✅ **Arithmetic and operators** [RUN] [EX]: `+ - * / %`, integer division, precedence, string-concatenation trap, compound assignment, `++`/`--`. Exercise: premium calculator (yearly premium, years/months, insurance tax in cents, average).
- ✅ **Type conversion** [RUN]: widening and narrowing casts, `Math.round`, overflow and `Math.addExact`, `double` precision pitfalls (`0.1 + 0.2`), why banks use `BigDecimal`, counting in cents.
- ✅ **`var` and constants** [RUN]: local type inference and its rules, `final`, constants instead of magic numbers, naming conventions (camelCase, UPPER_SNAKE_CASE, PascalCase).

### 04 `strings-and-input`: Strings and Input
Working with text and reading user input.
- ✅ **String basics** [RUN] [EX]: concatenation, escapes, `length`, `charAt`, `indexOf`, `substring`, `strip`, `toUpperCase`, `replace`, immutability. Exercise: clean up, split and mask an IBAN.
- ✅ **Comparing strings** [RUN]: `equals` vs `==`, `equalsIgnoreCase`, `null`-safe `"DE".equals(x)`, `compareTo`, `isEmpty` vs `isBlank`.
- ✅ **Reading input** [RUN]: `IO.readln(prompt)`, `Integer.parseInt`/`Double.parseDouble`, `NumberFormatException` on bad input; `Scanner` as the older alternative and its `nextInt`/`nextLine` trap.
- ✅ **Formatting and text blocks** [RUN] [EX]: `formatted`, `String.format`/`printf` with `%s %d %.2f %,d`, widths for columns, locale-dependent separators, `"""` text blocks, `StringBuilder`. Exercise: a renewal letter.

### 05 `control-flow`: Making Decisions
Conditions with booleans and comparisons, branching with if/else and switch expressions – and how to find out what your program really does when it goes wrong.
- ✅ **Booleans and comparisons** [RUN]: relational operators, `=` vs `==`, `double` comparison pitfall, `&&`, `||`, `!`, precedence, short-circuiting as a guard, `equals` vs `==` (recap).
- ✅ **`if` / `else if` / `else`** [RUN] [EX]: branching, order of conditions and boundaries, braces, nesting vs combined conditions, the ternary operator; exercise: premium surcharge by age and claims.
- ✅ **Switch expressions** [RUN] [EX]: arrow form, several labels per case, `default`, `yield`, switch on strings, switch as a statement; why old-style fall-through is risky; exercise: claim status text and handling fee.
- ✅ **Tracing and debugging** [RUN]: reading compiler errors and stack traces, print debugging, tracing by hand with a variable table, the debugger (links to the IDE chapter).

### 06 `loops`: Loops
Repeating work with while, do-while and for loops, stopping early with break and continue, and the classic loop algorithms every developer knows.
- ✅ **`while` and `do-while`** [RUN] [EX]: loop conditions, sentinel input, input validation with `do-while`, avoiding endless loops; exercise: years until a savings target with interest.
- ✅ **`for` loops** [RUN] [EX]: counting loops, `for` vs `while`, off-by-one errors, nested loops (tables, patterns); exercise: multiplication table and star triangle.
- ✅ **`break`, `continue` and loop design** [RUN]: early exit, skipping rounds, accumulators and counters, designing a loop, choosing the right loop.
- ✅ **Common loop algorithms** [RUN] [EX]: sum/average, min/max, digit manipulation, check digits (Luhn), FizzBuzz.

### 07 `methods`: Methods
- ✅ **Defining and calling methods** [RUN] [EX]: why methods (reuse, naming, testing), parameters vs arguments, return values, `void`, methods calling methods. Exercise: premium and interest helper methods.
- ✅ **Scope and pass-by-value** [RUN]: local variables and block scope, primitives are copied, references preview with an array and `StringBuilder`, immutable `String`, return instead of modifying.
- ✅ **Overloading and method design** [RUN]: overloading rules, naming conventions (`is`/`has`, verbs), one task per method, small methods and Extract Method, pure methods are easy to test.
- ✅ **Recursion** [RUN] [EX]: base case, factorial/Fibonacci, the call stack, `StackOverflowError`, recursion vs loop. Exercise: factorial, digit sum, power.

### 08 `arrays-and-lists`: Arrays and Lists
- ✅ **Arrays** [RUN] [EX]: declaring, default values, indexing, `length`, enhanced `for`, `ArrayIndexOutOfBoundsException`. Exercise: claims per month (total, highest, last).
- ✅ **Array algorithms** [RUN] [EX]: linear search, counting, reverse (in place / new array), `Arrays.sort`/`toString`, `clone()`. Exercise: search, count, reverse, sort.
- ✅ **Two-dimensional arrays** [RUN]: grids, row and column totals with nested iteration, when to prefer lists of records.
- ✅ **`ArrayList` and wrapper classes** [RUN] [EX]: `List<String>` as "list of", `add`/`get`/`remove`/`size`/`contains`, `List` vs `ArrayList`, autoboxing and its traps, unmodifiable `List.of`, array vs list. Exercise: filter, deduplicate, sum.
- ✅ **Maps** [RUN] [EX]: `Map<String, Integer>`, `HashMap`/`TreeMap`/`Map.of`, `put`/`get`/`getOrDefault`/`containsKey`, iterating `entrySet`, reading nested generic types. Exercise: tariff lookup and claim counts per type.
- ✅ **A first look at lambdas** [RUN]: arrow syntax, `forEach`, `removeIf`, `sort(Comparator.comparing(…))`, method references (`IO::println`), reading `assertThrows(…, () -> …)`; functional interfaces and streams follow in Intermediate.

### 09 `classes-and-objects`: Classes and Objects
Includes interfaces and annotations – the Spring chapters rely on both from the first line.
- ✅ **From a compact file to a class** [RUN]: what the compiler wraps around a compact file, `public class Main` with `public static void main(String[] args)` part by part, one public class per file with the file name = class name, `System.out.println` vs `IO.println`, why both forms exist.
- ✅ **Fields, constructors and `this`** [RUN] [EX]: object state and references, `new`, constructors, `this` and the `number = number` bug, `this(…)` for defaults, the default constructor, `final` fields. Exercise: a `Policy` class.
- ✅ **Encapsulation** [RUN]: `private` and the access levels, invariants (an account balance never negative), getters, why setters are often a smell, business methods instead.
- ✅ **`toString`, `equals` and `hashCode`** [RUN] [EX]: identity vs equality, `@Override` as the first annotation, the hashCode contract and `HashMap`/`HashSet`, `Objects.hash`. Exercise: an `Iban` value object.
- ✅ **Static members and packages** [RUN]: `static` fields and methods, constants, utility classes, the risk of mutable static state, `package`/`import`, `java.lang`, package naming (`de.example.insurance`), the root package in Spring Boot.
- ✅ **Interfaces** [RUN] [EX]: an interface as a contract (`PremiumCalculator`), `implements`, programming against the interface, polymorphism, `default` methods, Spring injects by interface and Spring Data repositories are interfaces, `extends` in brief. Exercise: an age-based calculator and a `QuoteService`.
- ✅ **Annotations** [RUN]: metadata on code, `@Override`/`@Deprecated`/`@FunctionalInterface`/`@SuppressWarnings`, attributes and the `value` shorthand, an own `@Audited` annotation read via reflection (`@Retention(RUNTIME)`), meta-annotations (`@SpringBootApplication`), the Spring annotations of the later chapters.

### 10 `records-and-enums`: Records and Enums
- ✅ **Records** [RUN] [EX]: `record Policy(…)`, generated members, compact constructors for validation and normalization, immutability and copy methods, records as DTOs. Exercise: a `Transfer` record.
- ✅ **Enums** [RUN] [EX]: constants, `values`/`valueOf`/`name`/`ordinal`, switch expressions without `default`, enums with fields and methods (`PolicyStatus`, `PaymentFrequency`), enums in JPA/JSON. Exercise: payment frequencies with surcharges and German labels.
- ✅ **Choosing a model** [RUN]: enum vs record vs class in three questions, a claim with all three, immutability as the default, a mapping table for Spring (DTOs, entities, services).

### 11 `handling-errors`: Handling Errors
Includes `Optional` – Spring Data's `findById` returns one.
- ✅ **Exceptions explained** [RUN]: how exceptions travel up the call stack, reading stack traces (`Caused by:`), `NullPointerException`, `NumberFormatException`, `ArithmeticException`, `IndexOutOfBoundsException`.
- ✅ **`try` / `catch` / `finally`** [RUN] [EX]: catching specific exceptions, validating input in a loop, format vs rule checks, several catch blocks and multi-catch, the empty-catch anti-pattern, `finally`, try-with-resources. Exercise: read a valid age.
- ✅ **Throwing exceptions** [RUN] [EX]: `throw new IllegalArgumentException(…)`, the standard exception types, check first and change later, domain exceptions (`PolicyNotFoundException extends RuntimeException`), checked vs unchecked (a preview of Intermediate 3). Exercise: `InsufficientFundsException` on withdrawal.
- ✅ **`Optional` instead of `null`** [RUN]: `null` and NPE, `Optional.of/empty/ofNullable`, `isPresent`, `orElse`, `orElseThrow`, `map` with a lambda, why Spring Data's `findById` returns `Optional`, when not to use it.

### 12 `build-tools`: Build Tools
Why build tools exist, Maven in depth, the other tools as an overview. Read-and-quiz lessons plus runnable simulations
(real builds need a network).
- ✅ **Why build tools?** Manual `javac`/`jar` vs automation; dependency management, transitive dependencies, Maven Central; tool landscape (Maven, Gradle, Ant, Bazel, JBang).
- ✅ **A Maven project:** `pom.xml`, coordinates, `-SNAPSHOT`, standard directory layout, super POM, Maven Wrapper.
- ✅ **Managing dependencies** [EX]: `<dependency>`, local/remote repositories, `dependency:tree`, version conflicts, scopes, version properties. Exercise: coordinates → repository path.
- ✅ **The build lifecycle** [RUN]: phases, plugin goals, `clean`, configuring the JAR plugin for `java -jar`, reading build output.
- ✅ **Gradle and other build tools:** `build.gradle.kts`, configurations vs scopes, tasks, Maven vs Gradle, Ant/Ivy, Bazel, sbt/Mill, JBang; how to choose.

### 13 `spring-framework`: Spring Framework
The switch from plain Java to the framework world. Overview only – Basics 14–19 build web applications with it (MVC incl. Spring MVC vs Spring Boot, controllers, services, templating, i18n, testing), Intermediate 13–23 go into depth (Spring core, persistence, REST, OpenAPI, security, web apps and BFF, logging, messaging, batch, deployment, environments).
Clear separation: the Spring **Framework** (container, DI, AOP, modules) vs **Spring Boot** (the opinionated layer for setting up and running it) vs the other Spring projects.
- ✅ **Why Spring?** [RUN]: what business software needs, wiring objects by hand, library vs framework, inversion of control, Spring Framework vs Spring Boot in two sentences.
- ✅ **The Spring Framework at a Glance:** IoC container and dependency injection, AOP via proxies (`@Transactional`, security, caching), templates (`JdbcClient`, `RestClient`, `JmsTemplate`, `KafkaTemplate`), POJO model, modules, history 2002–2025 and owners, Apache 2.0.
- ✅ **The Spring Projects:** Spring Boot first (starters, auto-configuration, embedded server, external config, Actuator, dependency management), Framework vs Boot table, Boot versions 1–4, the key projects for banks and insurers (Data, Security, Batch, Integration, AMQP/Kafka, Web Services, LDAP, Session, Cloud, Modulith, Web Flow, AI, Tools), discontinued projects in legacy code.
- ✅ **A First Look at Spring Boot:** Initializr, POM with starter parent, `@SpringBootApplication`, service and controller, `application.yaml`, `spring-boot:run`, the three layers.
- ✅ **Spring Boot Architecture** [RUN]: layers, request flow through Tomcat and `DispatcherServlet`, startup sequence, conditional auto-configuration and backing off, conditions report, Actuator.
- ✅ **The Spring Boot CLI:** install, `spring init` options and `--list`, `encodepassword`, removal of `spring run` in 3.0, start.spring.io/curl/IDE, `mvnw spring-boot:run` / `build-image`, `java -jar`, DevTools.
- ✅ **The Persistence Layer in Brief** [RUN]: relational databases, JDBC / `JdbcClient` / JPA / Spring Data JPA, entities and repositories, transactions.
- ✅ **Alternatives to Spring:** Jakarta EE and application servers, Quarkus/Micronaut/Helidon, lightweight options, other platforms, why Spring dominates.

### 14 `mvc`: The MVC Pattern in Spring
MVC in general, then mapped onto the layers of a Spring Boot application. Read-and-quiz lessons plus plain-Java simulations.
- ✅ **HTTP in 10 minutes** [RUN]: request and response as text, methods (`GET`/`POST`/`PUT`/`PATCH`/`DELETE`), status code ranges, headers (`Content-Type`, `Accept`, `Location`, `Authorization`, cookies), body (HTML, JSON), path/query/body parameters, statelessness with session cookies and tokens, HTTPS, browser dev tools.
- ✅ **What is MVC?** [RUN]: model, view, controller, separation of concerns, request flow, MVC in plain Java (insurance quote app), the same in Spring, thin controllers.
- ✅ **MVC in a Spring Boot application** [RUN]: layers controller → service → repository plus domain and views, mapping table MVC role ↔ Spring building block, MVC model vs Spring's `Model`, one request through all layers (plain-Java simulation with page and REST controller), layering rules, package by layer vs by feature, hexagonal architecture in one sentence.
- ✅ **How Spring Web MVC handles a request:** `DispatcherServlet` as front controller, handler mapping, argument conversion, `Model`, view names and view resolver, mapping annotations, 404/405, `@ControllerAdvice`/`@ExceptionHandler`.
- ✅ **Spring MVC vs Spring Boot:** not alternatives – web framework module vs setup/run layer, Spring MVC without Boot (`@EnableWebMvc`, `WebApplicationInitializer`, WAR on Tomcat/WebSphere/JBoss) vs the Boot starter, comparison table, what to use when (new: Boot + MVC; app server: Boot WAR; legacy: migrate; WebFlux rarely), the `@EnableWebMvc` pitfall.

### 15 `controllers`: Controllers
The "C" of MVC in Spring.
- ✅ **What a controller does** [RUN]: controller as adapter between HTTP and Java, its jobs and non-jobs, fat vs thin controller (simulation incl. reuse by a batch job), singleton beans and no request state in fields, `@Controller` vs `@RestController` in brief.
- ✅ **Controllers, parameters and forms** [EX]: `@PathVariable`, `@RequestParam`, `@ModelAttribute` form objects, `@Valid` + `BindingResult`, server-side validation, Post-Redirect-Get, flash attributes. Exercise: account controller (show + deposit with PRG) in plain Java.
- ✅ **Page controllers and REST controllers:** `@Controller` vs `@RestController`, JSON via message converters, server-side rendering vs Angular/React SPA + REST (typical in banks/insurers), DTO records instead of entities.

### 16 `services`: Services
The business layer – the active part of the MVC model.
- ✅ **What is a service?** [RUN]: business logic per area, `@Service` and constructor injection into controllers, domain language instead of HTTP, domain exceptions and their translation (`@RestControllerAdvice` + `ProblemDetail`), stateless singletons. Simulation: transfer service with overdraft limit.
- ✅ **Designing services:** service method as transaction boundary (`@Transactional`, `readOnly`), orchestration (other services, external clients, events), no cycles, validation split (format in controller vs business rules in service), DTO mapping at the edge (MapStruct mention), service size and use-case methods, interface or class.
- ✅ **A complete feature** [EX]: "report a claim" through all layers (file/role table, page and REST controller, request flow), unit-testing the service without Spring. Exercise: implement the claim rules in `ClaimService`.

### 17 `templating`: Templating
Thymeleaf as the main engine, alternatives as an overview.
- ✅ **Why templates?** [RUN] [EX]: problems of HTML in Java, escaping and XSS, engine landscape (Thymeleaf, FreeMarker, Mustache, JTE; JSP and Velocity as legacy), Thymeleaf starter and file locations. Exercise: a tiny template engine with escaping.
- ✅ **Thymeleaf basics:** natural templates, `th:text`/`th:utext`, `th:each`, `th:if`/`th:unless`, `${}`/`*{}`/`@{}`/`#{}`/`~{}`, records as view models, `#temporals`/`#numbers`.
- ✅ **Forms, layouts and languages:** `th:object`/`th:field`, validation errors (`th:errors`, `#fields`), CSRF token via `th:action`, fragments and layouts, `messages_de.properties`, locale resolution, translated validation messages.
- ✅ **Templates beyond the web:** standalone `SpringTemplateEngine`, HTML emails with `JavaMailSender`, PDF letters with OpenHTMLtoPDF, JasperReports/FOP/output management, FreeMarker, choosing a tool.

### 18 `internationalization`: Internationalization and Localization
Read-and-quiz lessons with runnable JDK examples (full locale data in the runner) and one exercise.
- ✅ **i18n, l10n and locales** [RUN]: i18n vs l10n vs g11n, what differs by region (texts, numbers, currency, dates, sorting, case), non-breaking spaces in formats, `Locale` and language tags (`de-DE`, `de-AT`), language vs currency, rules of thumb.
- ✅ **Numbers, dates and text per locale** [RUN]: `NumberFormat` (number/currency/percent) with `BigDecimal`, `DateTimeFormatter.ofLocalizedDate`, time zones (`Instant` in UTC, `ZonedDateTime` for display), `Collator` for sorting umlauts, `toUpperCase(Locale.ROOT)` (Turkish i), text length.
- ✅ **Resource bundles and messages** [RUN] [EX]: `messages*.properties`, UTF-8 since Java 9, fallback chain and the default-locale pitfall, `MessageFormat` placeholders, `''` escaping, choice plurals, ICU4J. Exercise: message catalog with fallback and locale-aware placeholders.
- ✅ **i18n in Spring Boot:** `MessageSource` and `spring.messages.*`, `getMessage` + `LocaleContextHolder`, `LocaleResolver` types, `CookieLocaleResolver` + `LocaleChangeInterceptor`, Thymeleaf `#{…}`, translated validation messages, error codes for SPAs, translated data in the database, translation tests.

### 19 `testing`: Testing
Overview of what and how to test, from unit tests to browser tests. JUnit, Spring and Playwright code as snippets (no JUnit in the runner), plain-Java simulations and one exercise. Intermediate 12 goes deeper into JUnit.
- ✅ **Why and what to test:** correctness, regression safety, evidence for audits; unit/integration/E2E plus contract, acceptance, performance and security tests; test pyramid vs testing trophy; manual vs automated; tests in the CI pipeline.
- ✅ **Unit tests with JUnit** [RUN] [EX]: a mini test framework in plain Java, `@Test`, Arrange-Act-Assert, `assertEquals`/`assertThrows`, `src/test/java`, scope `test`, Surefire and `mvn test`, AssertJ, `@BeforeEach`, `@ParameterizedTest`, naming and boundary tests, `BigDecimal` scale pitfall. Exercise: boundary tests reveal bugs in an age-based premium.
- ✅ **Test doubles and tests in Spring Boot** [RUN]: fake/stub/mock, a hand-written fake repository via constructor injection, Mockito (`@Mock`, `when`, `verify`), test slices (`@WebMvcTest` + `MockMvcTester` + `@MockitoBean`, `@DataJpaTest`), `@SpringBootTest` with Testcontainers and `@ServiceConnection`.
- ✅ **End-to-end tests for backend and frontend:** API tests on a random port (REST Assured, `RestTestClient`), Failsafe and `*IT`, E2E against test environments; Angular component tests with `TestBed`/Vitest, React with Testing Library; Playwright (Selenium, Cypress as alternatives), role-based locators, page objects, flaky tests, axe accessibility checks.
- ✅ **What makes a good test** [RUN]: FIRST properties, injecting a `Clock` for repeatable tests, JaCoCo coverage and SonarQube, the limits of coverage, mutation testing with PIT, bug-first tests and TDD.

### 20 `project-task-list`: Practice Project – Task List
A console to-do app built step by step. Every step is an [EX] with checks on return values and output.
1. **Menu loop:** `IO.readln` plus a switch-expression menu (add / list / done / quit).
2. **Model:** a `Task` record and a `Priority` enum in an `ArrayList`.
3. **Operations:** add, complete, remove, list sorted by priority (methods that return values, so they can be tested).
4. **Robustness:** input validation with `try`/`catch`, formatted output with a text block.
5. **Refactoring:** from a compact source file to classes (`TaskList`, `App`), plus a statistics summary.

---

## Level 2: Intermediate (assumes Basics)

### 01 `inheritance-and-interfaces`: Inheritance and Interfaces
- ✅ **Interfaces and polymorphism** [RUN]: programming to interfaces, dynamic dispatch, `default` methods.
- **Inheritance:** `extends`, `super`, overriding, `@Override`, the `Object` class.
- **Flexible constructor bodies** [RUN]: validating arguments before `super(…)` (JEP 513).
- **Abstract classes** [EX]: abstract vs interface, template methods.
- **Composition over inheritance:** when not to extend.

### 02 `sealed-types-and-pattern-matching`: Sealed Types and Pattern Matching
- **Sealed classes and interfaces:** `sealed … permits`, `final` and `non-sealed`.
- **Pattern matching for `switch`** [EX]: type patterns, `when` guards, exhaustiveness, `case null`.
- **Record patterns** [EX]: deconstruction, nested patterns, the unnamed `_`.
- **Data-oriented programming** [EX]: sealed interfaces plus records, e.g. an expression evaluator.

### 03 `exceptions-in-depth`: Exceptions in Depth
- **The hierarchy:** `Throwable`, `Error`, `Exception`, `RuntimeException`; checked vs unchecked; `throws`.
- **Custom exceptions** [EX]: designing exception types, chaining causes.
- **try-with-resources:** `AutoCloseable`, suppressed exceptions.
- **Best practices:** fail fast, don't swallow exceptions; `Optional` vs exceptions vs `null`.

### 04 `generics`: Generics
- **Generic classes and methods** [EX]: `Box<T>`, `<T> T first(List<T> list)`.
- **Bounded types and wildcards:** `<T extends Comparable<T>>`, `? extends` / `? super` (PECS).
- **Type erasure and its limits:** no `new T()`, raw types, no primitive type arguments.

### 05 `collections`: Collections
- **The collections framework:** `Collection`, `List`, `Set`, `Map`; `ArrayList` vs `LinkedList`; Big-O basics.
- **Sets and maps** [EX]: `HashSet`, `TreeSet`, `HashMap`, `TreeMap`; `getOrDefault`, `merge`, `computeIfAbsent`.
- **Sequenced Collections** [RUN]: `getFirst`, `getLast`, `reversed`, `SequencedMap`.
- **Sorting** [EX]: `Comparable`, `Comparator.comparing(…).thenComparing(…)`.
- **Immutable collections and the `equals`/`hashCode` contract:** `List.of`, `copyOf`, keys that break a `HashMap`.

### 06 `lambdas`: Lambdas and Functional Interfaces
- **Lambda syntax** [EX]: from anonymous classes to lambdas; capturing effectively final variables.
- **Built-in functional interfaces:** `Function`, `Predicate`, `Consumer`, `Supplier`, `BiFunction`, `UnaryOperator`.
- **Method references:** the four kinds; composing with `andThen`/`compose`.
- **`Optional`** [EX]: `map`, `filter`, `orElse`, `orElseThrow`; avoiding `get()`.

### 07 `streams`: Streams
- **Stream pipelines** [EX]: source, intermediate and terminal operations; laziness; `filter`, `map`, `toList`.
- **Reduction and collectors** [EX]: `reduce`, `count`, `Collectors.groupingBy`/`partitioningBy`/`joining`.
- **`flatMap`, sorting and primitive streams** [EX]: `IntStream.range`, `mapToInt`, statistics.
- **Gatherers and pitfalls:** `Gatherers.windowFixed` (Java 24+); side effects; when a loop is clearer.

### 08 `dates-text-and-files`: Dates, Text and Files
- **Date-Time API** [EX]: `LocalDate`, `LocalDateTime`, `ZonedDateTime`, `Duration`/`Period`, `DateTimeFormatter`.
- **Regular expressions** [EX]: `Pattern`/`Matcher`, `split`, useful `String` methods.
- **Files with NIO.2** [RUN]: `Path`, `Files.readAllLines`/`writeString`/`lines`; parsing CSV. Examples use temp files (runner limit).
- **Byte and character streams:** `BufferedReader`, `InputStream`; serialization as a concept only.

### 09 `money-and-currencies`: Money and Currencies
Pure JDK, fully runnable – calculating with money the way banks and insurers need it.
- ✅ **Why not `double`?** [RUN]: floating-point errors, `BigDecimal` (String constructor, scale, immutability), `compareTo` vs `equals`, minor units in a `long`.
- ✅ **Rounding and splitting amounts** [RUN] [EX]: `RoundingMode` (`HALF_UP` vs `HALF_EVEN`, `UNNECESSARY`), division with scale, `MathContext`, round once at the end, interest with day count conventions, splitting without losing cents. Exercise: split a premium into instalments.
- ✅ **Currencies and a Money type** [RUN] [EX]: `java.util.Currency`, ISO 4217 minor units (EUR 2, JPY 0, BHD 3), a `Money` record as value object, exchange rates with date and source, JSR 354/Moneta. Exercise: a validated `Money` record with `plus` and `times`.
- ✅ **Formatting, parsing and storing money** [RUN]: `NumberFormat.getCurrencyInstance`, locale-aware parsing to `BigDecimal`, `NUMERIC` + currency column, JPA `@Embeddable`, money in JSON APIs.

### 10 `concurrency`: Concurrency
- **Threads and shared state** [RUN]: `Thread`, race conditions, `synchronized`, visibility.
- **Executors and futures** [RUN]: `ExecutorService`, `Future`, `CompletableFuture`.
- **Virtual threads** [RUN]: `Thread.ofVirtual()`, `Executors.newVirtualThreadPerTaskExecutor()`; when they help (blocking I/O).
- **Thread-safe building blocks:** `ConcurrentHashMap`, atomics, immutability; scoped values in brief.

### 11 `build-tools-and-projects`: Larger Builds and Project Structure
Builds on Basics 12 (Maven basics, Gradle overview). Mostly read-and-quiz lessons.
- **Packages, JARs and the classpath:** `javac -d`, `jar`, `java -cp`; module imports (`import module java.base;`).
- **Multi-module Maven projects:** parent POM, `<modules>`, `dependencyManagement`, BOMs, `pluginManagement`.
- **Gradle in practice:** multi-project builds, version catalogs, the build cache.
- **The module system (overview):** `module-info.java`, `requires`/`exports`.

### 12 `testing-with-junit`: Testing with JUnit
Needs JUnit in the runner image (see runner/README.md, "Possible extensions").
- **Your first JUnit test** [RUN]: `@Test`, `assertEquals`, Arrange-Act-Assert.
- **Assertions and exceptions** [EX]: `assertThrows`, `assertAll`, `@DisplayName`.
- **Lifecycle and parameterized tests:** `@BeforeEach`, `@ParameterizedTest` with `@CsvSource`.
- **Test design and TDD** [EX]: the learner writes the tests; the checks run them against deliberately broken implementations (mutation testing, as in the Angular Academy). Mockito mentioned only.

### 13 `spring-core`: Spring Core
What the container really does, simulated in plain Java (no Spring in the runner). Configuration lives in chapter 23 `environments`, testing in Basics `testing` and `rest-apis`. Closes the gaps of a check against the Baeldung Spring tutorial (scopes, qualifiers, lifecycle, events, AOP, scheduling, async, caching).
- ✅ **The application context in depth** [RUN]: startup steps, component scanning, stereotypes (`@Repository` exception translation), constructor injection, `@Configuration`/`@Bean` (`Clock`, `RestClient`, `proxyBeanMethods`), `@Primary`/`@Qualifier`, `List`/`Map` injection, `ObjectProvider`, circular dependencies, `CommandLineRunner`/`ApplicationRunner`. Simulation: a reflective mini DI container.
- ✅ **Scopes, lifecycle and events** [RUN]: singleton/prototype/request/session, stateless singletons, prototype via `ObjectProvider`, `@PostConstruct`/`@PreDestroy`, `@Lazy`, `ApplicationEventPublisher`, `@EventListener`, `@TransactionalEventListener` (`AFTER_COMMIT`), outbox/Spring Modulith, event vs direct call. Simulation: event bus with after-commit listeners.
- ✅ **AOP and proxies** [RUN] [EX]: cross-cutting concerns, JDK dynamic proxies vs CGLIB, proxy-based annotations, self-invocation and final/private pitfalls, `@Aspect` with `@Around` (audit + duration), pointcut expressions. Exercise: an audit proxy with `java.lang.reflect.Proxy`.
- ✅ **Scheduling, async and caching** [RUN]: `@Scheduled` (cron with `Europe/Berlin`, `fixedRate` vs `fixedDelay`), the cluster problem (ShedLock, Spring Batch, Kubernetes `CronJob`), `@Async` with `CompletableFuture` and virtual threads, `@Cacheable`/`@CachePut`/`@CacheEvict`, Caffeine/Redis, TTL and invalidation, what not to cache. Simulation: TTL cache with a fake clock.

### 14 `persistence`: Persistence with JPA and Spring Data
The most common stack: Spring Data JPA with Hibernate, Flyway, Testcontainers. Read-and-quiz plus simulations (no database in the runner).
- ✅ **JDBC – the foundation** [RUN]: `Connection`/`PreparedStatement`/`ResultSet`, try-with-resources, SQL injection, connection pools (HikariCP), `JdbcClient`.
- ✅ **JPA entities and Hibernate:** JPA vs Hibernate, mapping annotations, `BigDecimal` for money, `EntityManager`, persistence context, entity states, dirty checking, `@Version`.
- ✅ **Spring Data JPA repositories** [EX]: `JpaRepository`, derived queries, `@Query`/JPQL, native queries, paging, record projections. Exercise: derive JPQL from a method name.
- ✅ **Relationships and fetching** [RUN]: `@ManyToOne`/`@OneToMany`, owning side, lazy vs eager, N+1 and fetch joins/`@EntityGraph`, `LazyInitializationException`, open-in-view, cascades.
- ✅ **Transactions** [RUN]: ACID, `@Transactional` on services, rollback rules, read-only, propagation, isolation, locking, self-invocation pitfall, side effects/outbox.
- ✅ **Schema migrations and testing:** Flyway scripts, `ddl-auto=validate`, expand-and-contract, `@DataJpaTest` with Testcontainers, service tests without a database.

### 15 `rest-apis`: REST APIs with Spring
Spring Web MVC for JSON APIs. Read-and-quiz lessons with Spring snippets, a simulation and a plain-Java exercise.
- ✅ **REST principles** [RUN]: resources and URI design, HTTP methods, safe/idempotent, status codes, statelessness.
- ✅ **REST controllers** [EX]: `@RestController`, mappings, `@PathVariable`/`@RequestParam`/`@RequestBody`, `ResponseEntity` with `201` + `Location`, records as DTOs instead of entities, Jackson, thin controllers. Exercise: a policy controller without Spring (200/201/204/400/404).
- ✅ **Validation and error responses:** Bean Validation with `@Valid`, business rules in services, `@RestControllerAdvice`, `ProblemDetail` (RFC 9457), no internal details in errors.
- ✅ **Designing good APIs:** paging/sorting/filtering, compatible evolution and versioning (Spring Framework 7 API versions), idempotency keys, `ETag`/`If-Match` optimistic locking, API guidelines.
- ✅ **Calling APIs and testing controllers:** `RestClient`, HTTP interface clients (`@HttpExchange`), timeouts/retries/circuit breakers, `@WebMvcTest` with `MockMvcTester`, `@SpringBootTest` integration tests.

### 16 `api-documentation`: Documenting APIs with OpenAPI
Read-and-quiz plus a reflection demo and a diff exercise (no Spring in the runner).
- ✅ **OpenAPI and Swagger:** APIs as contracts, Swagger → OpenAPI history (2.0, 3.0, 3.1, 3.2), Swagger UI/Editor/Codegen vs OpenAPI Generator, what a machine-readable contract enables, code-first vs API-first.
- ✅ **The OpenAPI document:** a complete 3.1 example; `info`, `servers`, `tags`, `paths`/operations, `components` and `$ref`, JSON Schema keywords, Problem Details for errors, money in JSON, `securitySchemes`.
- ✅ **Code-first with springdoc-openapi** [RUN]: setup, `/v3/api-docs` and Swagger UI, how schemas are derived (record reflection demo), Bean Validation in the docs, `@Tag`/`@Operation`/`@ApiResponse`/`@Parameter`/`@Schema`, `OpenAPI` bean with bearer security, production settings.
- ✅ **API-first, versioning and governance** [EX]: workflow, `openapi-generator-maven-plugin` (`spring`, `interfaceOnly`), breaking vs non-breaking changes, major versions and deprecation, openapi-diff/oasdiff, Spectral, API guidelines/portal/gateway, PSD2 and Berlin Group NextGenPSD2. Exercise: detect breaking changes in a response schema.

### 17 `security`: Security with Spring Security
Focus on authentication. Runnable crypto demos with the pure JDK.
- ✅ **Security basics:** CIA, authentication vs authorization (401 vs 403), OWASP Top 10 risks, defense in depth, least privilege, regulation (DORA, BaFin MaRisk/BAIT/VAIT, GDPR).
- ✅ **Storing passwords** [RUN]: plain/encrypted/fast hashes vs slow salted hashes (Argon2id, bcrypt, PBKDF2), `DelegatingPasswordEncoder` and upgrades, constant-time comparison, login protection, preferring an identity provider.
- ✅ **Spring Security architecture:** secure by default, filter chain, `SecurityFilterChain` with the lambda DSL, `UserDetailsService`, authentication mechanisms (form, Basic, bearer, OAuth2 login, mTLS), sessions vs stateless, CSRF, `@PreAuthorize` and object-level checks.
- ✅ **Tokens, OAuth 2.0 and OpenID Connect** [RUN] [EX]: JWT structure and signatures (HS256 vs RS256/JWKS), OAuth roles, authorization code + PKCE, client credentials, OIDC and SSO, Keycloak/Entra ID, resource server (`issuer-uri`, claims → authorities, audience), `oauth2Login` and BFF. Exercise: verify an HS256 JWT (format, constant-time signature check, expiry).
- ✅ **Security in practice:** MFA and step-up, SSO sessions and logout, service-to-service (client credentials, mTLS, zero trust), testing with `jwt()`/`user()`/`@WithMockUser`, audit logging, secrets, CORS, headers, dependency scanning.

### 18 `web-apps`: Web Apps and the Backend for Frontend
How Angular/React/Vue frontends work with a Spring Boot backend, CORS, and the Backend for Frontend pattern.
- ✅ **Web Apps Meet REST APIs** [RUN]: SSR vs SPA recap; Angular/React/Vue compared (Angular at banks and insurers); API contract for SPAs (DTOs, ISO dates, money as string, ProblemDetail, page objects, TypeScript clients generated from OpenAPI); hosting in the JAR vs nginx/CDN behind a reverse proxy/ingress on one origin; SPA fallback to `index.html`; dev proxy (`proxy.conf.json`, Vite); frontend-maven-plugin vs separate pipelines.
- ✅ **Same Origin and CORS** [RUN] [EX]: origin vs site, same-origin policy, simple vs preflighted requests, `Access-Control-*` headers, credentials; `@CrossOrigin`, `addCorsMappings`, `http.cors()` + `CorsConfigurationSource`; rules (prefer one origin, exact origins, never `*` with credentials, CORS is not auth, CSRF).
- ✅ **The Backend for Frontend Pattern** [RUN]: problems of one general-purpose API; origin (SoundCloud, Sam Newman); one BFF per experience owned by the frontend team; aggregation, shaping, protocol translation, tokens on the server with an HttpOnly session cookie (IETF browser-based apps draft), CSRF, caching; no business rules in the BFF; trade-offs; BFF vs API gateway vs GraphQL.
- ✅ **Building a BFF with Spring** [EX]: screen-oriented `/bff/**` endpoints and view records; parallel downstream calls with virtual threads, timeouts, partial responses; `oauth2Login` + `@RegisteredOAuth2AuthorizedClient`; 401 entry point, `csrf.spa()`, session cookie hardening, Spring Session; Spring Cloud Gateway with `TokenRelay`.

### 19 `logging`: Logging
Based on the Spring Boot reference "Logging". SLF4J/Logback simulated in plain Java (no logging libraries in the runner).
- ✅ **Why and How to Log** [RUN]: purpose of logs, technical log vs audit trail, SLF4J/Logback/Log4j2, `LoggerFactory`, levels and when to use them, `{}` placeholders, logging exceptions once and as last argument, what never to log (passwords, tokens, IBANs, card numbers, health data – GDPR, PCI DSS), log injection/Log4Shell.
- ✅ **Logging in Spring Boot** [RUN]: default console format, colours, `--debug`/`--trace`, `logging.level.*` incl. root and env vars, log groups (`web`, `sql`), file output (`logging.file.name`/`path`), rotation (`logging.logback.rollingpolicy.*`), changing levels at runtime with `/actuator/loggers`.
- ✅ **Custom Log Configuration:** properties first, `logback-spring.xml` vs `logback.xml`, `logging.config`, Boot's includes and variables, appenders/encoders/additivity, `<springProfile>`, `<springProperty>`, shutdown hook, switching to Log4j2 and its extensions.
- ✅ **Structured Logging and Correlation** [RUN] [EX]: JSON logs for ELK/OpenSearch/Loki/Splunk, `logging.structured.format.*` (ecs, gelf, logstash), JSON customisation, MDC and fluent key-values, correlation-id filter, Micrometer Tracing (`traceId`/`spanId`, `traceparent`), MDC across threads, masking at the source.

### 20 `messaging`: Asynchronous Messaging
Based on the Spring Boot reference "Messaging". Brokers simulated in plain Java (deterministic, in-memory).
- ✅ **Why Asynchronous Messaging** [RUN]: synchronous call vs message, broker, decoupling in time, load levelling, resilience; queue (point-to-point, competing consumers) vs topic (publish/subscribe); at-most/at-least/exactly-once, acknowledgement, ordering; payments, claims intake, events between core systems, IBM MQ and the mainframe.
- ✅ **JMS and AMQP with Spring Boot** [RUN]: Jakarta Messaging, IBM MQ, ActiveMQ Artemis (`spring.artemis.*`), `JmsClient`/`JmsTemplate`, `@JmsListener`, JSON message converter, transacted listener container and redelivery, poison messages and dead-letter/backout queues; RabbitMQ exchanges, bindings, routing keys, `RabbitTemplate`, `@RabbitListener`, retries.
- ✅ **Apache Kafka with Spring Boot** [RUN]: topics, partitions, offsets, retention, key = contract number for ordering, consumer groups and replay, `spring.kafka.*`, `KafkaTemplate`, `@KafkaListener`, JSON serialization, `DefaultErrorHandler`, dead-letter topics, `@RetryableTopic`; Kafka vs JMS/RabbitMQ; Pulsar, RSocket, WebSockets, Spring Integration in brief.
- ✅ **Reliable Messaging in Practice** [RUN] [EX]: dual-write problem, transactional outbox (polling publisher, CDC/Debezium, Spring Modulith), idempotent consumers with a processed-message table, retries with backoff, poison messages and DLQ monitoring, schemas and versioning, message and correlation ids, testing with Testcontainers and `@EmbeddedKafka`.

### 21 `batch-processing`: Batch Processing with Spring Batch
Spring Batch 6 / Boot 4, jobs simulated in plain Java.
- ✅ **Why Batch Processing** [RUN]: batch jobs at banks/insurers (end-of-day/month, interest, premium adjustment and renewal runs, SEPA files, regulatory reports, host file exchange, migration); volume, processing window, restartability, audit trail; batch vs online vs messaging; why not a `@Scheduled` loop; Job, Step, JobParameters, JobInstance, JobExecution, StepExecution, ExecutionContext, JobRepository and the `BATCH_` tables.
- ✅ **Jobs, Steps and Chunks** [RUN]: reader/processor/writer, commit interval and transaction per chunk, filtering with `null`, tasklet steps, `JobBuilder`/`StepBuilder` (Batch 6 packages), FlatFile (CSV/fixed-width), JDBC/JPA paging and cursor readers, StAX for ISO 20022, `JdbcBatchItemWriter`; Spring Boot starter and properties, job parameters on the command line, `JobOperator`.
- ✅ **Restart, Skip and Retry** [RUN] [EX]: identifying parameters and restart rules, `ItemStream`/`saveState`, stable input; skip limit, scan mode, `SkipListener` and error files; retry of transient errors with `RetryPolicy`; listeners; idempotent writers and rerunnable jobs.
- ✅ **Running and Scaling Batch Jobs** [RUN]: one process per run, Kubernetes CronJob, Control-M/Automic/IBM Workload Scheduler, exit codes, no parallel runs, stuck executions; monitoring with the metadata tables and Micrometer; tuning, multi-threaded steps, parallel steps, partitioning, remote chunking; testing with `@SpringBatchTest`, `JobOperatorTestUtils` and Testcontainers.

### 22 `deployment`: Deployment
From a tested build to a running service. Read-and-quiz lessons plus runnable simulations (no Docker in the runner).
- ✅ **From code to production** [RUN]: environments, build once/deploy many, artifact types, configuration outside the code, CI/CD.
- ✅ **Packaging for deployment:** classpath problem, fat JARs (`maven-shade-plugin`, Spring Boot), WAR + `provided`, server JVM options, `jlink`/`jpackage`/native images.
- ✅ **Application servers** [RUN]: inversion of control, Jakarta EE, servlet containers vs full servers (Tomcat, Jetty, WildFly, Payara, Open Liberty, WebLogic), WAR deployment and context paths, JNDI resources, embedded servers (Spring Boot, Quarkus, …).
- ✅ **Docker basics:** containers vs VMs, images/containers/registries, layers, `docker run` options, everyday commands, volumes, logs to stdout.
- ✅ **A Dockerfile for Java** [RUN]: instructions, base images, multi-stage build with Maven, layer cache, `.dockerignore`, exec-form `ENTRYPOINT` and `SIGTERM`, non-root, Jib/Buildpacks.
- ✅ **Docker Compose:** `compose.yaml` (app + PostgreSQL), `.env`, service-name networking, healthchecks + `depends_on`, profiles, overrides, Testcontainers.
- ✅ **Java in the cloud** [EX]: IaaS/PaaS/CaaS/FaaS, AWS/Azure/GCP, Kubernetes building blocks and probes, twelve-factor rules, JVM memory/startup in containers. Exercise: validated config from environment variables.

### 23 `environments`: Environments
Builds on Deployment (22). Read-and-quiz lessons plus plain-Java simulations and one exercise (no Spring in the runner).
- ✅ **What environments are for** [RUN]: local/dev/test/staging (Abnahme, UAT)/production, why stages reduce risk, build once and promote, regulated finance (DORA, BaFin, GDPR): segregation of duties, four-eyes principle, change management, no real customer data outside production, parity.
- ✅ **What differs between environments:** URLs, databases, secrets, log levels, feature flags, sizing, security; what must stay identical (artifact, migrations); settings instead of `if (prod)`, `@ConfigurationProperties` record, feature flags (Unleash, OpenFeature, Togglz).
- ✅ **Spring profiles** [RUN]: `application-<profile>.yaml`, override order, `SPRING_PROFILES_ACTIVE` / `--spring.profiles.active`, `default` profile, profile groups, `@Profile` for infrastructure swaps (stub payment gateway), good practice.
- ✅ **Externalised configuration** [EX]: property sources and precedence (command line > system properties > env vars > external/internal files), relaxed binding, Kubernetes ConfigMaps/Secrets, `spring.config.import` (`configtree:`, Vault), validated `@ConfigurationProperties`, Actuator `env`/`configprops`. Exercise: a property resolver with profiles and precedence.
- ✅ **Secrets, pipelines and the frontend** [RUN]: secrets never in Git, vaults and the External Secrets Operator, base64 Kubernetes Secrets, masking secrets in logs, multi-stage pipeline with one image tag and approval for production, GitOps (Argo CD/Flux), Angular `environment.ts` (build time) vs runtime `config.json`, no secrets in the frontend.

### 24 `project-library-manager`: Practice Project – Library Manager
A console app built step by step. Steps 1–5 are [EX].
1. **Domain:** a sealed `Item` hierarchy (`Book`, `Dvd` records), an `Id` record validated in a compact constructor.
2. **Repository:** a generic `Repository<T, ID>` backed by a `Map`; Sequenced Collections for "most recent".
3. **Queries:** stream reports (group by author, overdue items with the Date-Time API, top N).
4. **Errors and commands:** a custom exception hierarchy; a command parser with pattern-matching `switch`.
5. **Tests:** JUnit tests for the service layer.
6. **Persistence and packaging** (optional, local IDE): CSV save/load with NIO.2, a Maven build.

---

## Deliberately excluded

- **Desktop GUIs** (Swing, AWT, JavaFX): rare in consulting projects and not runnable in the browser playground.
- **Frameworks other than Spring** in depth (Jakarta EE, Quarkus, Micronaut): covered as an overview and as
  alternatives only. Spring itself can't run in the browser runner (no Maven, network or database), so Spring lessons
  are read-and-quiz lessons with plain-Java simulations of the concepts.
- **Advanced or ops topics:** reflection, annotation processing, the FFM API, JFR, GC tuning, `jlink`, security APIs.
- **Preview features** of Java 25 and legacy APIs (`Date`/`Calendar`, `Vector`/`Hashtable`).

## Runner constraints for content authors

The runner uses a real JDK 25, so all language features and the full standard library work. Limits:
- No network access.
- Only a temporary working directory.
- 10 s per run, 128 MB heap, one CPU.
- Interactive input has to be typed into the input box before running.

Consequences:
- Concurrency examples work, but they won't show a parallel speed-up.
- File examples should create temp files.
- Maven, Gradle and JUnit need extra setup (see chapter notes above).

## Sources

- Oracle dev.java learning portal: <https://dev.java/learn/> · learn.java (beginner site): <https://learn.java/>
- Java 25 language changes: <https://docs.oracle.com/en/java/javase/25/language/java-language-changes-summary.html>
- JEP 512 (compact source files): <https://openjdk.org/jeps/512> · Oracle guide: <https://docs.oracle.com/en/java/javase/25/language/compact-source-files-and-instance-main-methods.html>
- JDK 25 release notes: <https://www.oracle.com/java/technologies/javase/25-relnote-issues.html> · InfoQ: <https://www.infoq.com/news/2025/09/java25-released>
- Java SE 25 Developer certification (1Z0-831) topic areas, taken from a third-party prep site (the official objectives page could not be reached): <https://www.myexamcloud.com/blog/java-25-certification-preparation-cheat-sheet-1z0-831.article>
- University of Helsinki, Java Programming I & II: <https://java-programming.mooc.fi/>
- JUnit user guide: <https://docs.junit.org/current/user-guide/> · roadmap.sh: <https://roadmap.sh/java>
