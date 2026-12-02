---
title: The Application Context in Depth
minutes: 10
summary: |-
  - The **application context** scans your packages for stereotype annotations, creates one **bean** per class (by default) and injects dependencies through constructors – by **type**.
  - `@Component`, `@Service`, `@Repository`, `@Controller` all register a bean. `@Repository` also translates database exceptions into Spring's `DataAccessException`; `@Controller` makes a class a web handler.
  - A class with a single constructor needs no `@Autowired`. Fields stay `final`, tests just call `new`.
  - `@Configuration` + `@Bean` methods create beans for classes you can't annotate: third-party clients, `Clock`, factories with logic.
  - Several beans of one type: mark the default with `@Primary`, pick one with `@Qualifier("name")`, or inject them all as `List<PremiumRule>` or `Map<String, PremiumRule>`. `ObjectProvider<T>` handles optional ones.
  - Circular dependencies fail at startup in Spring Boot – treat them as a design smell. `CommandLineRunner`/`ApplicationRunner` run code once the context is ready.

  ```java
  @Bean
  Clock clock() {
      return Clock.system(ZoneId.of("Europe/Berlin"));
  }
  ```
quiz:
  - question: '`PolicyService` has exactly one constructor `PolicyService(PolicyRepository repository)`. What do you need so that Spring injects the repository?'
    options:
      - '`@Autowired` on the constructor'
      - Nothing – Spring uses a single constructor automatically
      - '`@Autowired` on the field'
      - An XML configuration file
    answer: 1
  - question: There are two beans implementing `Notifier` and `PolicyService` asks for one `Notifier`. Nothing else is configured. What happens?
    options:
      - Spring picks the one that was created first
      - Spring injects `null`
      - Startup fails because the dependency is ambiguous
      - Spring injects both, one after the other
    answer: 2
    explanation: Spring cannot guess. Mark one with `@Primary`, choose one with `@Qualifier`, or inject `List<Notifier>` if you really need all of them.
  - question: Where do you create a bean for a class from a library, for example a configured `RestClient`?
    options:
      - In a `@Bean` method of a `@Configuration` class
      - By adding `@Component` to the library class
      - In `application.yaml` only
      - In the `main` method with `new`
    answer: 0
  - question: Why does Spring Boot reject circular dependencies (A needs B, B needs A) by default?
    options:
      - They are slower at runtime
      - Constructor injection cannot resolve them, and they usually signal that responsibilities are mixed up
      - Java forbids cyclic references between objects
      - Spring can only create one bean at a time
    answer: 1
---

# The Application Context in Depth

In the Basics chapter *Spring Framework* you saw that Spring creates your objects and injects their dependencies. That's enough to write a first service. In a real project, though, you'll meet questions the basics don't answer: Where do beans for library classes come from? What if there are two implementations of an interface? Why does the application refuse to start with "circular reference"? This lesson looks inside the container.

## What the container does at startup

When `SpringApplication.run` starts, the **application context** goes through roughly these steps:

1. **Collect bean definitions.** Component scanning walks through the package of your `@SpringBootApplication` class and all sub-packages and registers every class with a stereotype annotation. `@Bean` methods and Boot's auto-configuration add more definitions.
2. **Create the beans.** For each definition it picks a constructor, resolves the parameters *by type* from other beans and calls it. Singletons are created eagerly, at startup – so a missing dependency fails fast, not at 3 a.m. in production.
3. **Post-process.** Lifecycle callbacks run, and beans that need extra behavior (`@Transactional`, `@Cacheable`, `@Async`) get wrapped in a **proxy**.
4. **Ready.** The web server starts, runners run, the application serves requests.

Under the hood this is mostly reflection. The example builds a tiny container with the same idea: it finds `@Component` classes, calls their constructors with matching beans, injects *all* `PremiumRule` implementations as a list, and uses `@Primary` to pick one of two `Notifier`s.

::tryit{core-di-container}

Try it: remove `@Primary` from `EmailNotifier` and you get the same kind of error Spring reports (`NoUniqueBeanDefinitionException`). Give `PremiumCalculator` a `PolicyService` parameter and the cycle detection kicks in.

> [!NOTE]
> Keep your `@SpringBootApplication` class in the root package, e.g. `de.example.insurance`. Classes outside that package tree are not scanned – a classic reason for "No qualifying bean of type …".

## Stereotypes: what really differs

All four annotations register a bean. They differ in meaning and in a few extras:

| Annotation | Use for | Extra behavior |
|---|---|---|
| `@Component` | Generic beans: helpers, adapters, mappers | None |
| `@Service` | Business logic | None – documents the layer |
| `@Repository` | Data access | Exception translation: driver and JPA exceptions become Spring's `DataAccessException` hierarchy |
| `@Controller` / `@RestController` | Web layer | Spring MVC scans them for request mappings |

Exception translation matters because a service shouldn't catch `org.postgresql.util.PSQLException` or an Oracle-specific error. It catches `DuplicateKeyException` or `DataIntegrityViolationException`, no matter which database runs below. Spring Data repository interfaces get this automatically.

## Constructor injection

```java
@Service
public class ClaimService {

    private final PolicyRepository policies;
    private final ClaimRepository claims;
    private final Clock clock;

    public ClaimService(PolicyRepository policies, ClaimRepository claims, Clock clock) {
        this.policies = policies;
        this.claims = claims;
        this.clock = clock;
    }
}
```

If a class has exactly **one** constructor, Spring uses it – no `@Autowired` needed (since Spring 4.3). You only need `@Autowired` when there are several constructors and Spring has to know which one to use. Constructor injection keeps fields `final`, makes all dependencies visible in one place and lets a unit test simply call `new ClaimService(fakePolicies, fakeClaims, fixedClock)`.

A long constructor is a useful warning sign: a class with eight dependencies probably does too much.

In older code and Jakarta EE projects you also meet **`@Inject`** (Jakarta Dependency Injection) and **`@Resource`** (Jakarta Annotations). Spring understands both when the Jakarta libraries are on the classpath: `@Inject` works like `@Autowired` (by type), `@Resource` looks the bean up **by name** first. In a Spring project, stick to constructor injection without any annotation.

> [!WARNING]
> You can get hold of the container itself – inject `ApplicationContext` or implement `ApplicationContextAware` – and call `context.getBean(PremiumService.class)`. Don't do this in business code: it hides dependencies, bypasses the type checks of injection and makes the class untestable without Spring. It's only for infrastructure code such as plugins that are chosen at runtime.

## `@Configuration` and `@Bean`

You can't put `@Component` on a class from a library – and some objects need setup code. For those, write a **configuration class** with `@Bean` methods. The method's return value becomes a bean; its name is the method name.

```java
@Configuration
public class InfrastructureConfig {

    @Bean
    Clock clock() {
        return Clock.system(ZoneId.of("Europe/Berlin"));
    }

    @Bean
    RestClient partnerClient(RestClient.Builder builder, PartnerProperties properties) {
        return builder.baseUrl(properties.baseUrl()).build();
    }
}
```

`@Bean` methods can have parameters – Spring injects them like constructor arguments. A `Clock` bean is a good habit: code that calls `LocalDate.now(clock)` is testable with a fixed date.

By default, `@Configuration` classes are proxied (`proxyBeanMethods = true`): if one `@Bean` method calls another, you still get the single shared instance, not a new object. Spring Boot's own auto-configurations use `@Configuration(proxyBeanMethods = false)` because they pass beans as parameters instead – slightly faster startup. Both are fine; parameters are the clearer style.

Spring Boot's auto-configuration is nothing more than many such configuration classes with conditions like `@ConditionalOnMissingBean`. If you define your own bean of a type, Boot's default backs off. How settings from `application.yaml` reach these beans is covered in the Intermediate chapter *Environments*.

## Several candidates for one type

Injection works by type. Two beans of the same type make a single injection point ambiguous, and startup fails. You have four ways out.

**`@Primary`** marks the default. Everybody who asks for "a `Notifier`" gets this one:

```java
@Component
@Primary
class EmailNotifier implements Notifier { … }

@Component
class LetterNotifier implements Notifier { … }
```

**`@Qualifier`** picks a specific bean by name (the bean name of a component is its class name with a lower-case first letter):

```java
public PolicyService(@Qualifier("letterNotifier") Notifier notifier) { … }
```

**All of them**: inject `List<PremiumRule>` to get every implementation, ordered by `@Order` if you need a fixed order. `Map<String, PremiumRule>` gives you bean name → bean. This is a clean way to build extensible rules: a new tariff rule is just a new `@Component`, and the calculator doesn't change.

```java
@Service
class PremiumCalculator {
    private final List<PremiumRule> rules;

    PremiumCalculator(List<PremiumRule> rules) {
        this.rules = rules;
    }
}
```

**Optional**: if a bean may or may not exist (say, a fraud-check client only in some deployments), inject `ObjectProvider<FraudCheck>` and call `getIfAvailable()`. It also offers `getIfUnique()` and `stream()`.

> [!TIP]
> Prefer `@Primary` for "one default, one special case" and `@Qualifier` for the special case. If you need a qualifier in many places, the two beans probably deserve two different types.

## Circular dependencies

`PolicyService` needs `ClaimService`, and `ClaimService` needs `PolicyService`. With constructor injection, neither can be created first. Since Spring Boot 2.6 the application then fails at startup with "The dependencies of some of the beans in the application context form a cycle". You *can* switch it off with `spring.main.allow-circular-references=true`, but don't.

A cycle almost always means mixed responsibilities. Typical fixes:
- Extract the shared logic into a third bean both can use.
- Let one side publish an **event** instead of calling the other (next lesson).
- Ask whether both services are really one, or whether one only needs a small read-only part of the other.

## Running code at startup

Sometimes you want to do something once the context is ready – log the active configuration, check a connection, or run a small batch job from the command line. Implement `CommandLineRunner` (raw `String...` arguments) or `ApplicationRunner` (parsed `ApplicationArguments`):

```java
@Component
class TariffCheck implements ApplicationRunner {

    private final TariffRepository tariffs;

    TariffCheck(TariffRepository tariffs) {
        this.tariffs = tariffs;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (tariffs.count() == 0) {
            throw new IllegalStateException("No tariffs loaded – refusing to start");
        }
    }
}
```

Runners execute after all beans are created and before `SpringApplication.run` returns. An exception stops the application, which is exactly what you want for a broken setup. Long-running work doesn't belong here – it delays startup and health checks.
