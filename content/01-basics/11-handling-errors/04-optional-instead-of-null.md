---
title: Optional Instead of null
minutes: 8
summary: |-
  - Returning `null` for "nothing found" is risky: the caller can forget to check, and the program fails later with a `NullPointerException`.
  - `Optional<T>` is a box that holds a value or is empty. As a return type it says: "there might be no result – deal with it".
  - Create: `Optional.of(value)`, `Optional.empty()`, `Optional.ofNullable(valueOrNull)`.
  - Use: `isPresent()`, `orElse(fallback)`, `orElseThrow(() -> new …Exception(…))`, `map(c -> c.name())` to transform the value.
  - Spring Data's `findById(id)` returns an `Optional` – services typically end with `.orElseThrow(...)`.
  - Use `Optional` for return values only – not for fields or parameters – and never call `get()` without checking.

  ```java
  Customer customer = repository.findById("K-1")
          .orElseThrow(() -> new CustomerNotFoundException("K-1"));
  ```
quiz:
  - question: A method returns `Optional<Customer>`. What does that tell the caller?
    options: [The method may throw an exception, The customer may be changed, There may be no customer – the caller has to handle the empty case, Nothing – it is the same as returning `Customer`]
    answer: 2
  - question: Which call returns the customer's name or `"unknown"` if the `Optional` is empty?
    options: ['`found.get().name()`', '`found.orElseThrow("unknown")`', '`found.isPresent("unknown")`', '`found.map(c -> c.name()).orElse("unknown")`']
    answer: 3
  - question: Why does Spring Data's `findById` return an `Optional`?
    options: [Optional is faster than `null`, Because there may be no row with that id in the database, Because entities are always immutable, Because Spring forbids `null`]
    answer: 1
---

# Optional Instead of null

Tony Hoare, who invented the `null` reference in 1965, later called it his "billion-dollar mistake". A method that returns `null` for "not found" looks harmless, but the caller can simply forget to check. The `NullPointerException` then appears somewhere else, much later, far from the real cause. `Optional` makes "maybe there's no result" visible in the type.

## The problem with null

```java
Customer findById(String id) {
    return customers.get(id);            // null if unknown
}

String email = findById("K-9").email();  // NullPointerException – but why?
```

Nothing in the signature `Customer findById(String id)` warns you that the result may be missing. Every caller has to remember. In a code base with hundreds of such methods, someone forgets.

## Optional as a return type

`Optional<Customer>` is a small box: it either contains a `Customer` or is **empty**. The type tells the caller "there might be nothing here", and the compiler won't let you use the box as if it were a customer:

```java
Optional<Customer> findById(String id) {
    return Optional.ofNullable(customers.get(id));
}
```

Three ways to create one:

| Method | Result |
|---|---|
| `Optional.of(value)` | A box with the value – throws if `value` is `null` |
| `Optional.empty()` | An empty box |
| `Optional.ofNullable(value)` | Empty if `value` is `null`, otherwise a box with the value |

## Getting the value out

::tryit{errors-optional}

The most useful methods:

| Method | Does |
|---|---|
| `isPresent()` / `isEmpty()` | `true` if there is / isn't a value |
| `orElse(fallback)` | The value, or the fallback if empty |
| `orElseThrow(() -> new …Exception(…))` | The value, or throws the given exception if empty |
| `map(c -> c.email())` | Transforms the value if there is one; an empty box stays empty – and a `null` result becomes empty |
| `ifPresent(c -> …)` | Runs the lambda only if there is a value |

The arguments of `orElseThrow`, `map` and `ifPresent` are lambdas – short functions like the ones you saw with lists. `() -> new IllegalArgumentException("No customer K-1")` means "if needed, create this exception". It only runs when the box is empty.

> [!WARNING]
> `optional.get()` returns the value or throws `NoSuchElementException` – that's just a `NullPointerException` with a different name. Prefer `orElse`, `orElseThrow` or `map`.

## Optional in Spring

Spring Data repositories return `Optional` for single results, because the database might not have a row with that id. A typical service method looks like this:

```java
@Service
class PolicyService {
    private final PolicyRepository policies;

    PolicyService(PolicyRepository policies) {
        this.policies = policies;
    }

    Policy find(String number) {
        return policies.findByNumber(number)
                .orElseThrow(() -> new PolicyNotFoundException(number));
    }
}
```

The service turns "empty" into a **domain exception**, and the web layer turns that into `404 Not Found`. That one line combines most of what this chapter taught.

## When not to use Optional

`Optional` was designed for **return values**. Don't use it for:

- **fields** – use `null` internally if you must, or better, a sensible default;
- **parameters** – overload the method or accept `null` explicitly;
- **collections** – return an empty list instead of `Optional<List<…>>` or `null`.

And never return `null` from a method whose return type is `Optional` – that defeats the whole idea.
