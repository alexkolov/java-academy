---
title: IntelliJ IDEA
minutes: 10
summary: |-
  - Since version 2025.3 there is **one IntelliJ IDEA download**: the free features cover everything in Basics; a subscription unlocks the advanced ones (Spring, databases, HTTP client). Install it with the **JetBrains Toolbox App**.
  - Open a Maven project with **File › Open** and pick the folder with the `pom.xml` – IntelliJ imports it. Set the JDK under **File › Project Structure › Project › SDK** (it can download a JDK 25 for you).
  - The green ▶ in the gutter runs a `main` method, also of a compact source file; IntelliJ creates a **run configuration** for it.
  - Shortcuts to learn first (Windows/Linux): **Shift Shift** search everywhere, **Alt+Enter** quick fix, **Ctrl+Space** completion, **Shift+F6** rename, **Ctrl+B** go to declaration, **Ctrl+Alt+L** reformat.
  - Debugger: click the gutter for a **breakpoint**, start with **Shift+F9**, then **F8** step over, **F7** step into, **F9** resume, **Alt+F8** evaluate an expression.

  ```text
  Shift Shift   search everywhere      Alt+Enter   show quick fixes
  Shift+F10     run                    Shift+F9    debug
  ```
quiz:
  - question: You open a project folder that contains a `pom.xml`. What does IntelliJ IDEA do?
    options: [It ignores the file, It imports the Maven project – dependencies, source folders and JDK level come from the `pom.xml`, It converts the project to Gradle, It deletes the `target` folder]
    answer: 1
  - question: Which shortcut shows the quick fixes for the code under the cursor?
    options: ['`Alt+Enter`', '`Ctrl+Z`', '`Shift+F10`', '`Ctrl+Alt+L`']
    answer: 0
    explanation: Alt+Enter (⌥⏎ on macOS) is the most useful key in IntelliJ – it offers imports, fixes and small conversions wherever the IDE has a suggestion.
  - question: The debugger stopped at a breakpoint on a line that calls `premium(policy)`. Which key goes *into* that method?
    options: ['`F8` (step over)', '`F7` (step into)', '`F9` (resume)', '`Shift+F6` (rename)']
    answer: 1
    explanation: Step over (F8) runs the whole line and stops at the next one. Step into (F7) follows the call into `premium` so you can watch it work.
---

# IntelliJ IDEA

IntelliJ IDEA from JetBrains is the IDE you'll meet on most Java projects. This lesson gets you from installation to your first debugging session. Shortcuts are given for Windows and Linux; on macOS, `Ctrl` is usually `⌘` and `Alt` is `⌥` – the IDE shows the right keys in every menu.

## Editions and installation

Since version 2025.3, JetBrains ships **one IntelliJ IDEA**. Without a subscription you get the free feature set (what used to be the *Community Edition*): Java, Maven, Gradle, Git, debugger, tests – everything you need for Basics. A subscription (formerly *Ultimate*, often paid by your employer or client) adds Spring support, database tools, an HTTP client and more.

The easiest way to install and update it is the **JetBrains Toolbox App** from [jetbrains.com/toolbox-app](https://www.jetbrains.com/toolbox-app/). It also keeps several versions side by side – handy when a client project requires a specific one.

## Opening a project and setting the JDK

- **A Maven project:** *File › Open*, select the folder that contains the `pom.xml`. Confirm *Trust Project*. IntelliJ imports the build: it downloads the dependencies and marks `src/main/java` and `src/test/java` as source folders.
- **A new project:** *File › New › Project*, choose *Java*, build system *Maven*, and JDK 25. If no JDK is installed, the JDK dropdown offers *Download JDK* – pick a vendor such as Eclipse Temurin.
- **Checking the JDK:** *File › Project Structure* (`Ctrl+Alt+Shift+S`) › *Project* › *SDK*. It must match the Java version in the `pom.xml`.

> [!NOTE]
> IntelliJ stores its own settings in the `.idea` folder and in `*.iml` files. Teams usually keep them out of Git (`.gitignore`) – the `pom.xml` is what everyone shares.

## Running code

Open a Java file with a `main` method – a classic class or a compact source file with `void main()` – and click the green ▶ in the gutter next to it, or press `Ctrl+Shift+F10`. The output appears in the *Run* tool window at the bottom; `IO.readln` reads from it, too.

IntelliJ creates a **run configuration** for each program you start. You find them in the dropdown at the top: there you can add program arguments, environment variables or – later in the course – a Spring profile. After the first run, `Shift+F10` runs the selected configuration again.

## The shortcuts that matter

You don't need to learn hundreds of shortcuts. These cover most of your day:

| Shortcut | Action |
|---|---|
| `Shift` `Shift` | Search everywhere: classes, files, settings, actions |
| `Ctrl+Shift+A` | Find an action by name ("reformat", "optimize imports") |
| `Alt+Enter` | Quick fixes and suggestions at the cursor |
| `Ctrl+Space` | Code completion |
| `Ctrl+B` / `Ctrl+Click` | Go to declaration |
| `Alt+F7` | Find usages |
| `Shift+F6` | Rename (a refactoring – every usage is updated) |
| `Ctrl+Alt+M` | Extract the selected code into a method |
| `Ctrl+Alt+L` | Reformat code |
| `Shift+F10` / `Shift+F9` | Run / debug the selected configuration |

If you only remember two: `Shift Shift` finds everything, and `Alt+Enter` fixes most things.

## The debugger

Printing values works for small programs. For anything bigger, the debugger is faster. Try it with this program – it should charge a 10 % surcharge for young drivers, but the result is wrong. Run it here first, then copy it into a file `Main.java` in your IDE:

::tryit{ide-debug-premium}

1. Click the gutter next to the line `double surcharge = …`: a red dot appears – a **breakpoint**.
2. Start with **Debug** (the bug icon, or `Shift+F9`). The program stops before that line runs.
3. Press `F8` (**step over**). The *Debug* tool window shows `surcharge = 0.0` – not `0.1`.
4. Select `10 / 100` and press `Alt+F8` (**evaluate expression**): the result is `0`. Integer division! `10.0 / 100` fixes it.

The other debugger keys: `F7` **steps into** a method call, `Shift+F8` steps out of the current method, `F9` **resumes** until the next breakpoint. A right-click on a breakpoint lets you add a condition, e.g. `age > 60` – the program then only stops when it's true.

## Refactoring and the Maven tool window

Refactorings are under *Refactor* or `Ctrl+Alt+Shift+T` ("Refactor this"). Rename a method with `Shift+F6`, and IntelliJ changes every call – including in other files. Code that compiled before still compiles afterwards.

For Maven projects, the **Maven tool window** (the *m* icon on the right) lists the lifecycle phases and plugins. Double-click `verify` to run the same build as the build server. After you edit the `pom.xml`, click *Reload* (or the small Maven icon that appears in the editor) so IntelliJ picks up the change.
