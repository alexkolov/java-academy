---
title: A Maven Project
minutes: 8
summary: |-
  - Every Maven project is described by a `pom.xml` (*Project Object Model*) in its root folder.
  - A project is identified by its **coordinates**: `groupId` (organization, reverse domain), `artifactId` (project name) and `version`.
  - **Standard layout**: code in `src/main/java`, tests in `src/test/java`, other files in `src/main/resources`; output goes to `target/`.
  - Set the Java version once with `<maven.compiler.release>25</maven.compiler.release>`.
  - Use the **Maven Wrapper** (`./mvnw`) so everyone builds with the same Maven version.

  ```xml
  <groupId>com.example</groupId>
  <artifactId>todo-app</artifactId>
  <version>1.0.0-SNAPSHOT</version>
  ```
quiz:
  - question: Where does Maven expect the application's Java source files?
    options: ['`src/`', '`src/main/java`', '`java/src`', '`target/classes`']
    answer: 1
    explanation: Convention over configuration – Maven looks in `src/main/java` for code and `src/test/java` for tests, without any configuration.
  - question: Which three elements form a project's Maven coordinates?
    options: ['`groupId`, `artifactId`, `version`', '`name`, `url`, `license`', '`package`, `class`, `method`', '`source`, `target`, `release`']
    answer: 0
  - question: What does a version ending in `-SNAPSHOT` mean?
    options: ['A released, final version', A version that is still in development and may change, A version without tests, A version that only runs on Java 8]
    answer: 1
    explanation: A snapshot is "work in progress". Released versions like `1.0.0` must never change; snapshots may be rebuilt any time.
  - question: Why should you commit the Maven Wrapper (`mvnw`) to the repository?
    options: [It makes the build faster, Everyone builds with the same Maven version without installing it, It replaces the `pom.xml`, It is required to run `java Main.java`]
    answer: 1
---

# A Maven Project

**Maven** is the most widely used Java build tool. Its big idea is *convention over configuration*: if you follow Maven's conventions, you only describe what's special about your project – everything else just works.

## Creating a project

You need a JDK and Maven (download it from [maven.apache.org](https://maven.apache.org) or use a package manager such as SDKMAN!, Homebrew or winget). Most IDEs can also create Maven projects with a wizard. On the command line, an *archetype* (a project template) generates the skeleton:

```bash
mvn archetype:generate -DgroupId=com.example -DartifactId=todo-app \
    -DarchetypeArtifactId=maven-archetype-quickstart -DinteractiveMode=false
```

## The standard directory layout

Every Maven project has the same structure:

```text
todo-app/
├── pom.xml                          the build description
├── mvnw, mvnw.cmd, .mvn/            the Maven Wrapper (see below)
├── src/
│   ├── main/
│   │   ├── java/                    application code
│   │   │   └── com/example/todo/App.java
│   │   └── resources/               config files, templates, … (copied into the JAR)
│   └── test/
│       ├── java/                    test code – never shipped
│       │   └── com/example/todo/AppTest.java
│       └── resources/
└── target/                          everything Maven generates (never commit this)
```

Because the layout is always the same, you can open any Maven project in the world and find your way around immediately. The folders below `java/` follow the package: class `com.example.todo.App` lives in `com/example/todo/App.java`.

> [!TIP]
> Add `target/` to your `.gitignore`. It only holds build output and is recreated by every build.

## The pom.xml

The `pom.xml` (*Project Object Model*) describes the project. A minimal one:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>todo-app</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>jar</packaging>

    <properties>
        <maven.compiler.release>25</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <!-- libraries, see the next lesson -->
    </dependencies>
</project>
```

| Element | Meaning |
|---|---|
| `modelVersion` | Version of the POM format – always `4.0.0` |
| `groupId` | Who makes it: usually your organization's domain reversed, e.g. `com.example` |
| `artifactId` | The project's name, e.g. `todo-app` |
| `version` | The project's version |
| `packaging` | What to build: `jar` (default), `war` for web applications, `pom` for parent projects |
| `properties` | Settings; `maven.compiler.release` sets the Java version for compiling |

Everything that is *not* in this file – where the sources are, how to compile, how to package – comes from Maven's defaults, the **super POM** that every project inherits from. That's why a POM can be this short.

## Coordinates and versions

`groupId:artifactId:version` – the **coordinates** – identify a project worldwide. They're also how *other* projects refer to yours as a dependency: `com.example:todo-app:1.0.0`.

Versions usually follow *semantic versioning*, `MAJOR.MINOR.PATCH`. A version ending in **`-SNAPSHOT`** marks work in progress: it may be rebuilt and change. When you release, you remove the suffix (`1.0.0`) – a released version must never change again.

## The Maven Wrapper

Different Maven versions can build slightly differently. The **Maven Wrapper** solves this: a small script (`mvnw` on Linux/macOS, `mvnw.cmd` on Windows) plus `.mvn/wrapper/maven-wrapper.properties`, which names the Maven version. The first call downloads exactly that version.

```bash
mvn wrapper:wrapper   # add the wrapper to a project (once)
./mvnw package        # from now on: use the wrapper instead of mvn
```

Commit the wrapper files. Then a new colleague or the CI server needs only a JDK – no Maven installation, no version mismatch.
