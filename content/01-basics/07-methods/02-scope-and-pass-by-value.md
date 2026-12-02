---
title: Scope and Pass-by-Value
minutes: 7
summary: |-
  - A **local variable** exists only inside the block `{ }` where it is declared – that's its **scope**.
  - Parameters are local variables of the method. Two methods can use the same name without affecting each other.
  - Java always passes **copies of values** (pass-by-value). Changing a primitive parameter never changes the caller's variable.
  - For objects and arrays the value is a **reference**. The method gets a copy of the reference – both point to the same object, so changes *to the object* are visible to the caller.
  - Return new values instead of changing parameters; it keeps the data flow obvious.
quiz:
  - question: 'After `int p = 500; raise(p);` where `raise` does `amount = amount + 50;` – what is `p`?'
    options: ['`500`', '`550`', '`50`', The code does not compile]
    answer: 0
    explanation: The method changes its own copy. To get the new value back, return it and assign it – `p = raised(p);`.
  - question: A method sets `amounts[0] = 0;` on an `int[]` parameter. What does the caller see?
    options: [Nothing changes – Java passes copies, The caller's array now has `0` at index 0, The program throws an exception, The caller's variable now points to a new array]
    answer: 1
    explanation: The copied reference points to the same array object, so the change is visible through both.
  - question: Where can you use a variable declared inside a `for` loop's body?
    options: [Anywhere in the file, Anywhere in the method, Only inside that loop body, Only in `main`]
    answer: 2
---

# Scope and Pass-by-Value

Methods only stay easy to understand if they don't step on each other's toes. Two rules make that possible: **scope** limits where a variable is visible, and **pass-by-value** decides what a method receives when you call it.

## Local variables and scope

A variable declared inside a method is a **local variable**. It exists from its declaration to the end of the block `{ }` that contains it. That region is its **scope**.

```java
void main() {
    int total = 0;
    for (int month = 1; month <= 3; month++) {
        int claims = month * 10;     // scope: this loop body
        total += claims;
    }
    IO.println(total);               // fine
    IO.println(claims);              // compile error: cannot find symbol
}
```

Parameters are local variables too. Their scope is the whole method body. That's why two methods can both have a parameter called `amount` – they are two different variables that happen to share a name.

Small scopes are a good thing: the fewer lines can see a variable, the fewer lines can change it by accident. Declare variables where you first need them, not all at the top.

> [!NOTE]
> Inside a method you can't declare a second local variable with a name that is still in scope. Declaring `int total = 0;` twice in the same block is a compile error – Java protects you from confusing the two.

## Pass-by-value with primitives

When you call a method, Java **copies** each argument into the parameter. For primitive types (`int`, `double`, `boolean`, …) the copy is the number or truth value itself. Whatever the method does with its copy, the caller's variable stays the same.

::tryit{methods-pass-by-value}

The first block shows it: `raise(premium)` adds 50 to its own `amount` and then forgets it. `premium` is still 500. The fix is `raised`, which **returns** the new value; the caller assigns it explicitly: `premium = raised(premium);`.

## References: a short preview

Arrays, strings, `StringBuilder` and all other objects live somewhere in memory, and a variable of such a type holds a **reference** – something like an address – to the object. Java still passes by value, but the value that gets copied is the reference.

```text
caller:  premiums ──┐
                    ├──▶ [ 500, 800 ]   (one array object)
method:  amounts ───┘
```

Two references, one object. So when `raiseAll` writes `amounts[0] = …`, the caller sees the change through `premiums`. The same happens with `addNote(log)`: the method appends to the one `StringBuilder` they share.

What the method *can't* do is make the caller's variable point to a different object. Assigning `amounts = new int[3];` inside the method only changes the local copy of the reference.

> [!TIP]
> `String` is an object, but it is **immutable**: methods like `toUpperCase()` return a new string instead of changing the old one. So passing a `String` to a method is always safe.

You'll learn arrays properly in the next chapter and objects in chapter 9. For now remember: **primitives – the caller is safe; objects – the method can change the object.**

## Designing with this in mind

Methods that change their arguments surprise readers – nothing in `raiseAll(premiums)` says "this modifies your array". Prefer methods that take values and **return** a result. Where changing an object is the point (sorting an array, adding to a list), make it obvious in the name.
