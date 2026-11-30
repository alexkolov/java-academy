---
title: Why Build Tools?
minutes: 7
summary: |-
  - A real project has hundreds of source files, tests and third-party libraries – typing `javac` and `java` by hand doesn't scale.
  - A **build tool** automates the whole path from source code to a shippable file: download libraries, compile, run tests, package.
  - It manages **dependencies**: you name a library and its version, the tool downloads it (and the libraries *it* needs) from a repository such as **Maven Central**.
  - The build is described in a file in the project (`pom.xml`, `build.gradle.kts`), so it runs the same on every laptop and on the CI server.
  - The main Java build tools: **Maven** (most common, this course's focus), **Gradle** (flexible, Android standard), and the older **Ant**.
quiz:
  - question: Which problem does a build tool NOT solve for you?
    options: [Downloading the libraries your code uses, Running the tests before packaging, Making the build repeatable on every machine, Finding logic errors in your code]
    answer: 3
    explanation: A build tool automates compiling, testing and packaging. It runs your tests, but it can't know what your code is *supposed* to do – that's what the tests are for.
  - question: What is a transitive dependency?
    options: [A library you added to your build file yourself, A library that one of your dependencies needs, A library that is only used during tests, A library you copied into the project by hand]
    answer: 1
    explanation: If your project uses library A and A needs library B, then B is a transitive dependency. The build tool downloads it automatically.
  - question: Where do Maven and Gradle download open-source libraries from by default?
    options: [GitHub releases, The JDK installation folder, Maven Central, The Java Language Specification]
    answer: 2
---

# Why Build Tools?

So far you have run single files: `java Main.java` compiles and starts your program in one step. That's perfect for learning. Real projects look different – and that's where build tools come in.

## What a real project needs

Imagine a small web shop backend after a few months:

- 300 `.java` files in many packages,
- 500 unit tests that must pass before anything is released,
- 40 third-party libraries: a web framework, a JSON library, a database driver, a logging library …
- a team of five developers and a CI server that builds every change.

You could do all of that by hand:

```bash
# download 40 JAR files from somewhere, in the right versions ...
javac -d out -cp "lib/*" $(find src -name "*.java")
java -cp "out:lib/*" org.junit.platform.console.ConsoleLauncher --scan-classpath
jar --create --file shop.jar -C out .
```

It works once. But every developer needs the same commands, the same library versions in the same `lib` folder, and must not forget a step. One wrong JAR version and "it works on my machine" begins.

## What a build tool does

A **build tool** reads a description of your project from a file and does the repetitive work for you:

| Task | What it means |
|---|---|
| **Dependency management** | You list the libraries you need; the tool downloads the right versions |
| **Compiling** | Compiles all sources with the right Java version and settings |
| **Testing** | Compiles and runs the tests, stops the build if one fails |
| **Packaging** | Bundles the classes into a JAR (or WAR) file you can ship |
| **Conventions** | A standard folder layout, so every project looks the same |
| **Plugins** | Extra steps: code coverage, code style checks, Docker images, documentation |

The description lives *inside* the project, next to the code, and goes into version control. Anyone who checks out the project – a new colleague, the CI server – runs one command and gets exactly the same result.

```bash
mvn package       # Maven: download, compile, test, package
./gradlew build   # Gradle: the same idea
```

## Dependencies and repositories

The most important job is **dependency management**. Instead of copying JAR files around, you name a library by its *coordinates*:

```xml
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.20.0</version>
</dependency>
```

The build tool downloads it from a **repository** – by default **Maven Central**, the huge public repository of open-source Java libraries. Gradle and other tools use Maven Central too, so the coordinates are the same everywhere.

Libraries need other libraries. `jackson-databind` needs `jackson-core` and `jackson-annotations`. These **transitive dependencies** are downloaded automatically. Without a tool you'd have to discover and manage this whole tree yourself.

> [!NOTE]
> Downloaded libraries are cached on your machine (Maven: `~/.m2/repository`), so each version is downloaded only once and shared by all your projects.

## The Java build tools

| Tool | Since | Build file | In short |
|---|---|---|---|
| **Maven** | 2004 | `pom.xml` (XML) | Convention over configuration, declarative, the most widely used in companies |
| **Gradle** | 2008 | `build.gradle.kts` (Kotlin) | Flexible, fast with caching, the standard for Android |
| **Ant** (+ Ivy) | 2000 | `build.xml` (XML) | The first big Java build tool; every step scripted by hand – found in old projects |
| **Bazel** | 2015 | `BUILD` files | Google's tool for huge multi-language monorepos |

Others exist for special cases: **sbt** for Scala, **Mill**, and **JBang** for running single-file Java scripts with dependencies.

This chapter focuses on **Maven**: it's what you'll meet most often in projects, and once you understand Maven's concepts – coordinates, repositories, lifecycle, plugins – the other tools are easy to pick up. The last lesson compares Maven with Gradle and the rest.

> [!TIP]
> Your IDE (IntelliJ IDEA, Eclipse, VS Code) understands `pom.xml` and `build.gradle.kts` directly: open the project folder and the IDE imports libraries and settings from the build file. The build file is the single source of truth – not the IDE settings.
