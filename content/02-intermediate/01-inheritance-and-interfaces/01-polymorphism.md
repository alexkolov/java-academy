---
title: Interfaces and Polymorphism
minutes: 4
summary: |-
  - An **interface** declares what a type can do: `interface Shape { double area(); }`.
  - Classes `implements` it and provide the behavior; `@Override` lets the compiler check the signature.
  - A variable of the interface type can hold any implementation: `Shape s = new Circle(1);`.
  - Calling `s.area()` runs the implementation of the actual object (**dynamic dispatch**).
  - `default` methods give interfaces shared behavior.
quiz:
  - question: '`Shape s = new Circle(2); s.area();` – which `area()` runs?'
    options: [The one in `Shape`, The one in `Circle`, Neither – it does not compile, The first one the JVM finds alphabetically]
    answer: 1
    explanation: The JVM picks the method of the object's runtime class – that is dynamic dispatch.
  - question: What does `@Override` do?
    options: [It makes a method faster, It lets the compiler check that the method really overrides or implements one, It makes the method static, It hides the method from other classes]
    answer: 1
  - question: Can an interface contain method bodies?
    options: [No never, 'Yes, as `default` (and `static`) methods', Only in records, Only if it is `abstract`]
    answer: 1
---

# Interfaces and Polymorphism

Programs become flexible when code depends on *what* an object can do rather than *which* class it is. In Java you express "what it can do" with an **interface**.

## Declaring and implementing an interface

```java
public interface Shape {
    double area();
}

public class Circle implements Shape {
    private final double radius;

    public Circle(double radius) { this.radius = radius; }

    @Override
    public double area() { return Math.PI * radius * radius; }
}
```

`implements Shape` is a promise: `Circle` provides every method `Shape` declares. If it doesn't, the code doesn't compile. `@Override` asks the compiler to double-check that `area()` really implements a method of the interface – a typo like `aera()` becomes an error instead of a silent bug.

## One variable, many forms

A variable of type `Shape` can refer to *any* object whose class implements `Shape`. When you call a method, the JVM runs the version of the object's actual class. This is called **polymorphism** ("many forms") or **dynamic dispatch**.

The project below has four files – switch between them with the tabs:

::tryit{shapes-polymorphism}

Add a `Square` class that implements `Shape`, put a square into the list and run it again. `Main` needs no other change – that is the point of programming to an interface.

## Default methods

Interfaces can contain `default` methods with a body. Every implementation inherits them and may override them – like `describe()` in `Shape.java` above.

> [!TIP]
> Prefer declaring variables, parameters and return types with interface types (`List<Shape>`, not `ArrayList<Shape>`). Your code then works with every implementation.
