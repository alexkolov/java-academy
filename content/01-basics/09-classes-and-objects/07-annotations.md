---
title: Annotations
minutes: 9
summary: |-
  - **Annotations** are metadata on code, written with `@`: `@Override`, `@Service`, `@GetMapping("/policies")`. They don't do anything by themselves – tools read them.
  - Built-in: `@Override` (checks overriding), `@Deprecated` (don't use any more), `@FunctionalInterface` (exactly one abstract method), `@SuppressWarnings("unchecked")` (silence a warning).
  - Annotations can have **attributes**: `@GetMapping(value = "/policies")`, shortened to `@GetMapping("/policies")` for the attribute `value`.
  - The **compiler** reads some; **frameworks** like Spring read others at runtime via **reflection** – that needs `@Retention(RetentionPolicy.RUNTIME)`.
  - You declare your own with `@interface`. **Meta-annotations** are annotations on annotations; `@SpringBootApplication` combines several others.

  ```java
  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.METHOD)
  public @interface Audited {
      String value() default "";
  }
  ```
quiz:
  - question: What does an annotation like `@Service` do on its own?
    options: [It generates code inside the class, It makes the class `public`, It starts a web server, Nothing – it is metadata that a tool or framework reads and acts on]
    answer: 3
  - question: Your own annotation should be readable by a framework while the program runs. What do you need?
    options: ['`@Target(ElementType.METHOD)`', '`@Retention(RetentionPolicy.RUNTIME)`', '`@Deprecated`', Nothing – all annotations are visible at runtime]
    answer: 1
    explanation: Without `RUNTIME` retention the annotation is gone from the loaded class, and reflection can't find it.
  - question: What does `@GetMapping("/policies")` mean in terms of syntax?
    options: [The annotation `GetMapping` with the value `"/policies"` for its attribute `value`, A method call, A string constant named `GetMapping`, A comment]
    answer: 0
---

# Annotations

Open any Spring Boot class and you'll see more `@` than anywhere else: `@Service`, `@RestController`, `@GetMapping`, `@Transactional`. These are **annotations**. You met the first one, `@Override`, earlier in this chapter. This lesson shows what annotations are, how frameworks read them, and why a few words with `@` can replace pages of configuration.

## Metadata on code

An annotation is a label attached to a class, method, field or parameter. It doesn't change the code it's on – it adds information that *someone else* reads:

- the **compiler** (`@Override`: "check that this really overrides something"),
- **tools** such as the IDE or code generators,
- **frameworks** at runtime (`@Service`: "Spring, please create one object of this class and manage it").

## Built-in annotations

Four annotations from the JDK you'll meet often:

| Annotation | Meaning |
|---|---|
| `@Override` | This method overrides or implements an inherited one – the compiler checks it |
| `@Deprecated` | Don't use this any more; the compiler warns every caller. `@Deprecated(since = "3.2", forRemoval = true)` says more |
| `@FunctionalInterface` | This interface has exactly one abstract method, so it can be implemented by a lambda. The compiler checks it |
| `@SuppressWarnings("unchecked")` | Hide a specific compiler warning here – use rarely and only when you know why |

## Annotations with attributes

Annotations can carry values, called **attributes**:

```java
@Deprecated(since = "2.0", forRemoval = true)
@GetMapping(value = "/policies")
```

If the only attribute you set is named `value`, you may leave out the name: `@GetMapping("/policies")`. That's why Spring annotations look so compact. Attributes can only hold constants – strings, numbers, enums, classes, other annotations and arrays of them.

## How frameworks read annotations

How does Spring know that a method has `@GetMapping`? Through **reflection**: Java can inspect classes while the program runs – list their methods, read their annotations and even call methods by name. Here is a tiny "framework" that writes an audit line before every method that carries an own `@Audited` annotation:

::tryit{classes-annotations}

Look at the three files:

- `Audited.java` declares the annotation with `@interface`. `@Retention(RetentionPolicy.RUNTIME)` keeps it in the compiled class so it can be read at runtime; `@Target(ElementType.METHOD)` allows it only on methods. `String value() default ""` is an optional attribute.
- `PolicyService.java` uses it on two methods – it doesn't contain a single line of audit code.
- `Main.java` finds each method with `getMethod`, asks `getAnnotation(Audited.class)` and, if it's there, logs before calling `method.invoke(…)`. The `throws Exception` on `main` is needed because reflection can fail in several ways – you'll learn about that in the next chapter.

Add `@Audited("show policy")` to `show` and run again. The behavior changes without touching the "framework". This is the principle behind Spring: you **declare** what you want with annotations, and the framework does the work. In real Spring, `@Transactional` and `@PreAuthorize` work this way – Spring wraps your object and runs extra code around the annotated methods.

> [!NOTE]
> You will rarely write reflection code yourself. It's slow-ish, bypasses compile-time checks and is hard to read. It's the tool that *frameworks* use so that *your* code can stay simple.

## Meta-annotations

`@Retention` and `@Target` are annotations on an annotation – **meta-annotations**. Spring uses the same trick to combine annotations. `@SpringBootApplication` is itself annotated with `@SpringBootConfiguration`, `@EnableAutoConfiguration` and `@ComponentScan`, so one annotation on your main class switches on configuration, auto-configuration and component scanning. Likewise `@RestController` is `@Controller` plus `@ResponseBody`.

## Annotations you'll meet in the Spring chapters

| Annotation | Where | What it tells Spring |
|---|---|---|
| `@SpringBootApplication` | Main class | Start a Spring Boot application, scan this package |
| `@Service`, `@Component`, `@Repository` | Class | Create and manage one object (a *bean*) of this class |
| `@Controller`, `@RestController` | Class | This class handles HTTP requests |
| `@GetMapping("/…")`, `@PostMapping("/…")` | Method | Call this method for GET/POST requests to that path |
| `@PathVariable`, `@RequestParam`, `@RequestBody` | Parameter | Take this value from the URL, the query string or the request body |
| `@Transactional` | Method or class | Run the method in a database transaction |
| `@Entity`, `@Id` | Class, field | Store objects of this class in a database table (JPA) |
| `@Valid`, `@NotBlank`, `@Positive` | Parameter, field | Validate the values |
| `@Test` | Method | This is a JUnit test |
