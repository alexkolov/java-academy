---
title: Managing Dependencies
minutes: 8
summary: |-
  - Add a library with a `<dependency>` element in `<dependencies>`: `groupId`, `artifactId`, `version`.
  - Maven downloads it from **Maven Central** into the local repository `~/.m2/repository` – plus all its **transitive** dependencies.
  - The **scope** says where a library is needed: `compile` (default, everywhere), `test` (tests only), `provided` (the runtime environment supplies it), `runtime` (not needed to compile).
  - `mvn dependency:tree` shows the full dependency tree – your first tool when versions clash.
  - Find libraries and their current versions on [central.sonatype.com](https://central.sonatype.com).

  ```xml
  <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <version>6.0.0</version>
      <scope>test</scope>
  </dependency>
  ```
quiz:
  - question: Which scope should a testing library like JUnit have?
    options: ['`compile`', '`test`', '`runtime`', '`provided`']
    answer: 1
    explanation: With scope `test` the library is available to the code in `src/test/java` only – it never ends up in your application.
  - question: In which folder does Maven cache downloaded libraries?
    options: ['`target/lib`', '`src/main/resources`', '`~/.m2/repository`', The JDK folder]
    answer: 2
  - question: Two of your libraries need different versions of the same third library. Which command helps you see why?
    options: ['`mvn clean`', '`mvn dependency:tree`', '`mvn compile`', '`java -version`']
    answer: 1
exercise:
  example: ex-maven-coordinates
  title: From coordinates to a repository path
  task: |
    Maven stores every library in its repository under a path built from the coordinates.
    Complete `repositoryPath` so that it turns `groupId:artifactId:version` into that path:

    - `org.junit.jupiter:junit-jupiter:6.0.0` → `org/junit/jupiter/junit-jupiter/6.0.0/junit-jupiter-6.0.0.jar`
    - The dots in the **groupId** become slashes – dots in the version stay.
    - If the text does not have exactly three parts separated by `:`, throw an `IllegalArgumentException`.
  checks:
    group-path: The path starts with the groupId, dots replaced by `/`
    full-path: The complete path is `group/artifactId/version/artifactId-version.jar`
    invalid: Wrong input throws an `IllegalArgumentException`
---

# Managing Dependencies

Almost no project is written from scratch. You use libraries for JSON, HTTP, logging, databases and testing. Maven's most important job is to get these libraries – the **dependencies** – into your build in the right versions.

## Adding a dependency

Say you want to write tests with JUnit. You add it to the `<dependencies>` section of the `pom.xml`:

```xml
<dependencies>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>6.0.0</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

On the next build Maven downloads the JAR and puts it on the classpath. You don't copy any files yourself, and the version is written down for everyone.

To find a library and its latest version, search [Maven Central](https://central.sonatype.com). Every library page shows the ready-to-paste `<dependency>` snippet.

## Repositories: remote and local

Where do the JAR files come from?

1. Maven first looks in your **local repository**, the folder `~/.m2/repository` in your home directory.
2. If the library isn't there, it downloads it from a **remote repository** – by default **Maven Central** – and stores it locally.

The next build, and every other project on your machine, uses the local copy. In both repositories, files are stored under a path built from the coordinates:

```text
~/.m2/repository/org/junit/jupiter/junit-jupiter/6.0.0/junit-jupiter-6.0.0.jar
                 └─ groupId ──────┘ └ artifactId ┘ └ver┘ └ artifactId-version.jar ┘
```

Companies often run their own repository server (for example Sonatype Nexus or JFrog Artifactory). It caches Maven Central and hosts the company's internal libraries.

## Transitive dependencies

Libraries depend on other libraries. Maven reads each library's own `pom.xml` and downloads its dependencies too – the **transitive dependencies**. One entry in your POM can pull in a dozen JARs.

```bash
mvn dependency:tree
```

```text
[INFO] com.example:todo-app:jar:1.0.0-SNAPSHOT
[INFO] +- com.fasterxml.jackson.core:jackson-databind:jar:2.20.0:compile
[INFO] |  +- com.fasterxml.jackson.core:jackson-annotations:jar:2.20:compile
[INFO] |  \- com.fasterxml.jackson.core:jackson-core:jar:2.20.0:compile
[INFO] \- org.junit.jupiter:junit-jupiter:jar:6.0.0:test
[INFO]    +- ...
```

If two libraries need *different* versions of the same library, Maven picks one: the version *nearest* to your project in the tree (on a tie, the one declared first). When you get strange `NoSuchMethodError`s or `ClassNotFoundException`s at runtime, a version conflict is the usual suspect, and `dependency:tree` is the tool to find it. You can then pin the version by declaring the library directly in your own POM.

## Scopes

Not every library is needed everywhere. The **scope** controls on which classpath a dependency lands:

| Scope | Compile | Tests | Packaged / at runtime | Typical example |
|---|---|---|---|---|
| `compile` (default) | yes | yes | yes | Jackson, Guava |
| `test` | – | yes | – | JUnit, Mockito, AssertJ |
| `provided` | yes | yes | – (the server supplies it) | Jakarta Servlet API in a WAR |
| `runtime` | – | yes | yes | A JDBC database driver |

Keep your application lean: testing libraries belong in `test`, never in `compile`.

## Properties for versions

Repeated version numbers easily get out of sync. Define them once as a property:

```xml
<properties>
    <jackson.version>2.20.0</jackson.version>
</properties>

<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>${jackson.version}</version>
</dependency>
```

> [!WARNING]
> Every dependency is someone else's code running in your application. Prefer well-maintained libraries, keep them up to date (`mvn versions:display-dependency-updates` lists newer versions) and don't add a library for something the JDK already does.

## Practice: coordinates to paths

The exercise below builds the repository path from a set of coordinates – exactly what Maven does when it looks up a library.
