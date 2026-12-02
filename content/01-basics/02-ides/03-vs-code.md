---
title: VS Code
minutes: 9
summary: |-
  - VS Code becomes a Java IDE with the **Extension Pack for Java** (language support by Red Hat, debugger, test runner, Maven, project manager); for Spring add the **Spring Boot Extension Pack**.
  - It finds the JDK via `JAVA_HOME` or the `PATH`. Several JDKs: list them in the setting `java.configuration.runtimes`; the command **Java: Configure Java Runtime** shows what's used (and helps install one).
  - Open the project **folder** (*File › Open Folder*). A `pom.xml` is imported automatically; **Run | Debug** links appear above every `main` method.
  - Shortcuts (Windows/Linux): **Ctrl+Shift+P** command palette, **Ctrl+P** open file, **Ctrl+.** quick fix, **F12** go to definition, **F2** rename, **F5** debug. Debugger keys differ from IntelliJ: **F10** step over, **F11** step into.
  - `.vscode/launch.json` holds run configurations (arguments, environment variables), `.vscode/extensions.json` recommends extensions to the team.
  - Choose VS Code for full-stack work, small machines and remote/container setups; IntelliJ IDEA offers deeper analysis and refactoring for large Java code bases.

  ```json
  { "recommendations": ["vscjava.vscode-java-pack", "vmware.vscode-boot-dev-pack"] }
  ```
quiz:
  - question: What turns VS Code into a Java IDE?
    options: [Nothing – Java support is built in, The Extension Pack for Java, Installing IntelliJ IDEA next to it, A Maven plugin in the `pom.xml`]
    answer: 1
  - question: Where do you put program arguments and environment variables for running a program in VS Code?
    options: ['In `.vscode/launch.json`', 'In `pom.xml`', 'In `.vscode/extensions.json`', In the Java source file]
    answer: 0
    explanation: Every entry in `launch.json` is a run configuration – like IntelliJ's run configurations, but stored as a JSON file.
  - question: You stopped at a breakpoint in VS Code. Which key steps *into* the method called on that line?
    options: ['`F10`', '`F11`', '`F7`', '`F5`']
    answer: 1
    explanation: In VS Code F10 steps over and F11 steps into; F5 continues. IntelliJ uses F8 and F7 – easy to mix up if you switch between both.
---

# VS Code

Visual Studio Code is a free, lightweight editor from Microsoft – and with the right extensions a good Java IDE. Many developers already use it for frontend code, YAML and scripts, so it's natural to use it for Java, too. Shortcuts are given for Windows and Linux; on macOS, `Ctrl` is usually `⌘`.

## The extensions you need

Open the *Extensions* view (`Ctrl+Shift+X`) and install:

- **Extension Pack for Java** (Microsoft) – bundles the Java language support by Red Hat (errors, completion, refactoring), the *Debugger for Java*, the *Test Runner for Java*, *Maven for Java* and the *Project Manager for Java*.
- **Spring Boot Extension Pack** (from the Spring team) – Spring Boot tools, the Spring Initializr and a dashboard of your running apps. You need it from the Spring chapters on.

For a team, put a file `.vscode/extensions.json` into the project. VS Code then suggests these extensions to everyone who opens it:

```json
{ "recommendations": ["vscjava.vscode-java-pack", "vmware.vscode-boot-dev-pack"] }
```

## The JDK

VS Code doesn't bring its own JDK. It uses the one from `JAVA_HOME` or the `PATH` – the JDK 25 you installed in the Getting Started chapter. Run the command **Java: Configure Java Runtime** (via the command palette, `Ctrl+Shift+P`) to see which JDK each project uses; it also links to JDK downloads.

If you have several JDKs – a Java 17 client project next to this course, say – list them in your user settings (`settings.json`) and mark the default:

```json
{
  "java.configuration.runtimes": [
    { "name": "JavaSE-17", "path": "C:\\Program Files\\Eclipse Adoptium\\jdk-17" },
    { "name": "JavaSE-25", "path": "C:\\Program Files\\Eclipse Adoptium\\jdk-25", "default": true }
  ]
}
```

For Maven projects, the Java version in the `pom.xml` decides which of these runtimes is used.

## Opening and running code

VS Code works on **folders**: *File › Open Folder* and pick the project folder. If it contains a `pom.xml`, the Java extension imports the Maven project in the background (watch the status bar). The *Java Projects* and *Maven* views appear in the Explorer sidebar.

Above every `main` method you see the links **Run | Debug** – click them, and the output appears in the terminal at the bottom. That works for classes and for compact source files with `void main()`.

## Run configurations: launch.json

To run a program with arguments or environment variables, create a run configuration: *Run and Debug* view (`Ctrl+Shift+D`) › *create a launch.json file*. Each entry is one configuration:

```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "type": "java",
      "name": "Policy service (local)",
      "request": "launch",
      "mainClass": "com.example.policy.PolicyApplication",
      "args": "--spring.profiles.active=local",
      "env": { "DB_URL": "jdbc:postgresql://localhost:5432/policies" }
    }
  ]
}
```

Because it's a file in `.vscode/`, a team can share it in Git – but never put passwords into it.

## The shortcuts that matter

| Shortcut | Action |
|---|---|
| `Ctrl+Shift+P` | Command palette – every command by name |
| `Ctrl+P` | Open a file by name |
| `Ctrl+T` | Go to a class or method in the workspace |
| `Ctrl+Space` | Code completion |
| `Ctrl+.` | Quick fixes and refactorings at the cursor |
| `F12` / `Shift+F12` | Go to definition / find references |
| `F2` | Rename (every usage is updated) |
| `Shift+Alt+F` | Format the document |
| `F5` | Start debugging / continue |

## The debugger

The debugger works like in any IDE. Try it with the surcharge program from the IntelliJ lesson:

::tryit{ide-debug-premium}

1. Click left of the line number of `double surcharge = …` (or press `F9`): a red dot marks the **breakpoint**.
2. Click **Debug** above `main`. The program stops at the breakpoint; the *Variables* panel shows `base` and `age`.
3. Press `F10` (**step over**): `surcharge` is `0.0`.
4. In the *Debug Console*, type `10 / 100` and press Enter: `0`. Integer division – `10.0 / 100` is the fix.

`F11` steps into a method, `Shift+F11` steps out, `F5` continues to the next breakpoint. A right-click on a breakpoint adds a condition.

Tests get their own view: the beaker icon (*Testing*) lists all JUnit tests; a green ▶ next to each test method runs it.

## VS Code or IntelliJ IDEA?

Both are fine for this course. VS Code shines when you work full-stack (Java backend plus Angular or React frontend), on less powerful laptops, and in remote setups – it can work inside a Docker container or on a remote machine via its *Dev Containers* and *Remote* extensions. IntelliJ IDEA analyses large Java code bases more deeply and offers more refactorings and Spring support out of the box – one reason why most Java teams at banks and insurers use it. Many developers simply use both: IntelliJ for the backend, VS Code for everything else.
