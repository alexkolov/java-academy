---
title: Gradle and Other Build Tools
minutes: 7
summary: |-
  - **Gradle** describes builds as code (`build.gradle.kts` in Kotlin, or Groovy) and runs **tasks**, e.g. `./gradlew build`.
  - Gradle uses the same coordinates and Maven Central; dependencies are declared per **configuration** like `implementation` or `testImplementation`.
  - Gradle is fast thanks to incremental builds and a build cache – and the standard for Android.
  - **Ant** scripts every step by hand and has no built-in dependency management; you'll find it in legacy projects.
  - **Bazel** targets huge multi-language monorepos; **JBang** runs single Java files with dependencies.
  - Pick what the project already uses. For new projects, Maven is the safe default; Gradle pays off for complex builds.
quiz:
  - question: Which Gradle configuration corresponds to Maven's `test` scope?
    options: ['`implementation`', '`testImplementation`', '`compileOnly`', '`api`']
    answer: 1
  - question: Why should you run `./gradlew` instead of an installed `gradle`?
    options: [The wrapper is the only way to run tests, The wrapper uses the Gradle version fixed in the project, '`gradle` cannot read Kotlin build files', The wrapper turns Gradle into Maven]
    answer: 1
    explanation: Just like the Maven Wrapper, the Gradle Wrapper downloads and uses exactly the version the project was written for.
  - question: Which statement about Ant is true?
    options: [It has a fixed lifecycle like Maven, You script every build step yourself and dependencies need an extra tool like Ivy, It is the default build tool for Android, It replaced Maven in 2020]
    answer: 1
---

# Gradle and Other Build Tools

Maven isn't the only build tool. You'll meet **Gradle** often, and **Ant** in older projects. Since they all solve the same problems, your Maven knowledge carries over – only the notation changes.

## Gradle

Gradle came out in 2008 to combine Maven's conventions with more flexibility. Instead of XML, you write the build in a programming language: **Kotlin** (`build.gradle.kts`, the default today) or Groovy (`build.gradle`). This is the Gradle version of the todo app:

```kotlin
plugins {
    application
}

group = "com.example"
version = "1.0.0-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.fasterxml.jackson.core:jackson-databind:2.20.0")
    testImplementation("org.junit.jupiter:junit-jupiter:6.0.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass = "com.example.todo.App"
}

tasks.test {
    useJUnitPlatform()
}
```

Much looks familiar:

- **Same conventions**: `src/main/java`, `src/test/java`, `src/main/resources`. Output goes to `build/` instead of `target/`.
- **Same coordinates and repositories**: `"group:artifact:version"` from Maven Central.
- **Configurations instead of scopes**: `implementation` ≈ `compile`, `testImplementation` ≈ `test`, `compileOnly` ≈ `provided`, `runtimeOnly` ≈ `runtime`.
- **A wrapper**: `./gradlew` (and `gradlew.bat`) fixes the Gradle version, just like `./mvnw`.

Instead of lifecycle phases, Gradle has **tasks** that depend on each other. `build` depends on `test` and `jar`, `test` depends on `compileJava`, and so on. Gradle runs only the tasks whose inputs have changed:

```bash
./gradlew build     # compile, test, package → build/libs/
./gradlew test      # just the tests
./gradlew run       # start the app (application plugin)
./gradlew tasks     # list all available tasks
```

### Maven or Gradle?

| Aspect | Maven | Gradle |
|---|---|---|
| Build file | XML, declarative | Kotlin or Groovy code |
| Learning curve | Gentle: one way to do things | Steeper: many ways to do things |
| Customisation | Via plugins and configuration | Any logic directly in the build script |
| Speed | Good | Very good: incremental builds, build cache, daemon |
| Typical use | Most enterprise backends | Android, large multi-project builds, Kotlin projects |

Both are excellent. Maven's strictness makes every project look alike – a plus in large organisations. Gradle's flexibility helps in complex builds, but a build script can grow into a program of its own that someone has to maintain.

## Ant

**Apache Ant** (2000) was the first widely used Java build tool. An Ant `build.xml` lists **targets** and spells out every step:

```xml
<project name="todo-app" default="jar">
    <target name="compile">
        <mkdir dir="build/classes"/>
        <javac srcdir="src" destdir="build/classes" release="25"/>
    </target>
    <target name="jar" depends="compile">
        <jar destfile="build/todo-app.jar" basedir="build/classes"/>
    </target>
</project>
```

There are no conventions and no built-in dependency management (the add-on **Apache Ivy** provides it). Everything is possible, but every project is different. You'll still find Ant in older enterprise systems; new projects don't use it.

## More tools in brief

- **Bazel** (Google): builds huge monorepos with many languages, highly reproducible and cacheable. Overkill for a typical application.
- **sbt** and **Mill**: popular in the Scala world; Mill also builds Java.
- **JBang**: runs a single `.java` file *with* dependencies, declared in a comment like `//DEPS com.google.guava:guava:33.4.0-jre`. Great for scripts and experiments.
- **Your IDE**: IntelliJ and Eclipse can build projects on their own, but in professional projects they import the Maven or Gradle build instead – the build file stays the single source of truth.

## Which one should you use?

1. **Joining a project?** Use whatever it uses. Never mix two build tools in one project.
2. **Starting a new backend?** Maven is a safe default; frameworks like Spring Boot and Quarkus generate both Maven and Gradle projects.
3. **Android or a very large, complex build?** Gradle.

Whichever you pick, the ideas you've learned in this chapter stay the same: coordinates, repositories, transitive dependencies, a standard layout, a wrapper for reproducible builds, and one command that builds and tests everything.
