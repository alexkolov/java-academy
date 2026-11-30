# Java Academy – curriculum outline

Draft from online research (November 2026), to be refined with the course materials in `materials/`.
Target version: **Java 25** (LTS since September 2025). Audience: trainees and developers, Basics assumes no Java
knowledge.

**Legend**
- **[RUN]**: a runnable `::tryit` example is especially valuable here.
- **[EX]**: an auto-checked exercise fits well.
- **✅**: a seed lesson already exists in `content/`.

Folder names (`NN-slug`) are the planned content paths, e.g. `content/01-basics/03-strings-and-input/`.

## Where the modern Java features go

| Feature (status in Java 25) | Level / chapter |
|---|---|
| Compact source files, instance `main`, `java.lang.IO` (JEP 512, final) | Basics 1 – from the very first program |
| `var`, text blocks, switch expressions, `instanceof` patterns | Basics 2–4 |
| Records, enums with `switch` | Basics 9 |
| Classic `public static void main(String[] args)`, packages | Basics 8 (the switch from compact files to classes) |
| Flexible constructor bodies (JEP 513, final) | Intermediate 1 |
| Sealed types, record patterns, pattern-matching `switch`, unnamed `_` | Intermediate 2 |
| Sequenced Collections (Java 21) | Intermediate 5 |
| Stream Gatherers (final in Java 24) | Intermediate 7 |
| Virtual threads, scoped values (JEP 506, final) | Intermediate 9 |
| Module import declarations (JEP 511, final) | Intermediate 10 |
| Not covered (preview in 25): primitive patterns (JEP 507), structured concurrency (JEP 505), stable values | – |

Compact source files are used up to Basics chapter 7; the University of Helsinki MOOC and Oracle's learn.java take the
same approach.

---

## Level 1: Basics

### 01 `getting-started`: Getting Started
What Java is, how code runs, and your first program.
- ✅ **What is Java?** Source → `javac` → bytecode → JVM, JDK vs JRE, the LTS release cycle.
- ✅ **Your first program** [RUN] [EX]: `void main()`, `IO.println`/`print`, statements, comments, reading compiler errors.
- **Running code on your machine:** installing a JDK, `java Main.java` (source launcher), JShell, an IDE in brief.

### 02 `variables-and-types`: Variables and Types
Storing data and calculating with it.
- **Variables and primitive types** [RUN]: `int`, `long`, `double`, `boolean`, `char`; declaring and assigning.
- **Arithmetic and operators** [EX]: `+ - * / %`, integer division, precedence, compound assignment, `++`.
- **Type conversion:** widening and narrowing casts, overflow, `double` precision pitfalls.
- **`var` and constants:** local type inference, `final`, naming conventions.

### 03 `strings-and-input`: Strings and Input
Working with text and reading user input.
- **String basics** [EX]: concatenation, `length`, `charAt`, `substring`, `indexOf`, immutability.
- **Comparing strings:** `equals` vs `==`, `equalsIgnoreCase`, `compareTo`.
- **Reading input** [RUN]: `IO.readln(prompt)`, `Integer.parseInt`/`Double.parseDouble`; `Scanner` as the older alternative.
- **Formatting and text blocks** [EX]: `formatted`, `printf`, `"""` text blocks, `StringBuilder`.

### 04 `control-flow`: Making Decisions
- **Booleans and comparisons:** relational operators, `&&`, `||`, `!`, short-circuiting.
- **`if` / `else if` / `else`** [EX]: branching, nesting, the ternary operator.
- **Switch expressions** [EX]: arrow form, `yield`, several labels per case; why old-style fall-through is risky.
- **Tracing and debugging:** reading compiler errors and stack traces, print debugging, using a debugger.

### 05 `loops`: Loops
- **`while` and `do-while`** [EX]: loop conditions, sentinel input, avoiding endless loops.
- **`for` loops** [EX]: counting loops, nested loops (patterns, tables).
- **`break`, `continue` and loop design:** early exit, accumulators, counters.
- **Common loop algorithms** [EX]: sum/average, min/max, digit manipulation, FizzBuzz.

### 06 `methods`: Methods
- **Defining and calling methods** [EX]: parameters, return values, `void`.
- **Scope and pass-by-value:** local variables; primitives vs references.
- **Overloading and good method design:** naming, one task per method, small methods.
- **Recursion** [EX]: base case, factorial/Fibonacci, the call stack.

### 07 `arrays-and-lists`: Arrays and Lists
- **Arrays** [EX]: declaring, indexing, `length`, enhanced `for`, `ArrayIndexOutOfBoundsException`.
- **Array algorithms** [EX]: search, reverse, count, `Arrays.sort`/`toString`.
- **Two-dimensional arrays:** grids, nested iteration.
- **`ArrayList` and wrapper classes** [EX]: `add`/`get`/`remove`/`size`, autoboxing, `List.of`.

### 08 `classes-and-objects`: Classes and Objects
- **From a compact file to a class:** an explicit `class` with `public static void main(String[] args)`, and why both forms exist.
- **Fields, constructors and `this`** [EX]: object state, `new`, the default constructor.
- **Encapsulation:** `private`, getters/setters, invariants.
- **`toString`, `equals` and `hashCode`** [EX]: identity vs equality.
- **Static members and packages:** `static`, `package`/`import`, `java.lang`.

### 09 `records-and-enums`: Records and Enums
- **Records** [EX]: `record Point(int x, int y)`, generated members, compact constructors for validation.
- **Enums** [EX]: constants, `switch` over enums, enums with fields and methods.
- **Choosing a model:** class vs record vs enum; immutability as the default.

### 10 `handling-errors`: Handling Errors
- **Exceptions explained:** stack traces, common runtime exceptions (`NullPointerException`, `NumberFormatException`).
- **`try` / `catch` / `finally`** [EX]: catching specific exceptions, validating input in a loop.
- **Throwing exceptions:** `throw new IllegalArgumentException(…)`; checked vs unchecked (a preview of Intermediate 3).

### 11 `build-tools`: Build Tools
Why build tools exist, Maven in depth, the other tools as an overview. Read-and-quiz lessons plus runnable simulations
(real builds need a network).
- ✅ **Why build tools?** Manual `javac`/`jar` vs automation; dependency management, transitive dependencies, Maven Central; tool landscape (Maven, Gradle, Ant, Bazel, JBang).
- ✅ **A Maven project:** `pom.xml`, coordinates, `-SNAPSHOT`, standard directory layout, super POM, Maven Wrapper.
- ✅ **Managing dependencies** [EX]: `<dependency>`, local/remote repositories, `dependency:tree`, version conflicts, scopes, version properties. Exercise: coordinates → repository path.
- ✅ **The build lifecycle** [RUN]: phases, plugin goals, `clean`, configuring the JAR plugin for `java -jar`, reading build output.
- ✅ **Gradle and other build tools:** `build.gradle.kts`, configurations vs scopes, tasks, Maven vs Gradle, Ant/Ivy, Bazel, sbt/Mill, JBang; how to choose.

### 12 `project-task-list`: Practice Project – Task List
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

### 09 `concurrency`: Concurrency
- **Threads and shared state** [RUN]: `Thread`, race conditions, `synchronized`, visibility.
- **Executors and futures** [RUN]: `ExecutorService`, `Future`, `CompletableFuture`.
- **Virtual threads** [RUN]: `Thread.ofVirtual()`, `Executors.newVirtualThreadPerTaskExecutor()`; when they help (blocking I/O).
- **Thread-safe building blocks:** `ConcurrentHashMap`, atomics, immutability; scoped values in brief.

### 10 `build-tools-and-projects`: Larger Builds and Project Structure
Builds on Basics 11 (Maven basics, Gradle overview). Mostly read-and-quiz lessons.
- **Packages, JARs and the classpath:** `javac -d`, `jar`, `java -cp`; module imports (`import module java.base;`).
- **Multi-module Maven projects:** parent POM, `<modules>`, `dependencyManagement`, BOMs, `pluginManagement`.
- **Gradle in practice:** multi-project builds, version catalogs, the build cache.
- **The module system (overview):** `module-info.java`, `requires`/`exports`.

### 11 `testing-with-junit`: Testing with JUnit
Needs JUnit in the runner image (see runner/README.md, "Possible extensions").
- **Your first JUnit test** [RUN]: `@Test`, `assertEquals`, Arrange-Act-Assert.
- **Assertions and exceptions** [EX]: `assertThrows`, `assertAll`, `@DisplayName`.
- **Lifecycle and parameterized tests:** `@BeforeEach`, `@ParameterizedTest` with `@CsvSource`.
- **Test design and TDD** [EX]: the learner writes the tests; the checks run them against deliberately broken implementations (mutation testing, as in the Angular Academy). Mockito mentioned only.

### 12 `deployment`: Deployment
From a tested build to a running service. Read-and-quiz lessons plus runnable simulations (no Docker in the runner).
- ✅ **From code to production** [RUN]: environments, build once/deploy many, artifact types, configuration outside the code, CI/CD.
- ✅ **Packaging for deployment:** classpath problem, fat JARs (`maven-shade-plugin`, Spring Boot), WAR + `provided`, server JVM options, `jlink`/`jpackage`/native images.
- ✅ **Application servers** [RUN]: inversion of control, Jakarta EE, servlet containers vs full servers (Tomcat, Jetty, WildFly, Payara, Open Liberty, WebLogic), WAR deployment and context paths, JNDI resources, embedded servers (Spring Boot, Quarkus, …).
- ✅ **Docker basics:** containers vs VMs, images/containers/registries, layers, `docker run` options, everyday commands, volumes, logs to stdout.
- ✅ **A Dockerfile for Java** [RUN]: instructions, base images, multi-stage build with Maven, layer cache, `.dockerignore`, exec-form `ENTRYPOINT` and `SIGTERM`, non-root, Jib/Buildpacks.
- ✅ **Docker Compose:** `compose.yaml` (app + PostgreSQL), `.env`, service-name networking, healthchecks + `depends_on`, profiles, overrides, Testcontainers.
- ✅ **Java in the cloud** [EX]: IaaS/PaaS/CaaS/FaaS, AWS/Azure/GCP, Kubernetes building blocks and probes, twelve-factor rules, JVM memory/startup in containers. Exercise: validated config from environment variables.

### 13 `project-library-manager`: Practice Project – Library Manager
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
- **Frameworks** (Spring Boot, Jakarta EE, JPA/Hibernate, JDBC, REST): a natural follow-up course; they need a
  database, a network and build tooling.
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
