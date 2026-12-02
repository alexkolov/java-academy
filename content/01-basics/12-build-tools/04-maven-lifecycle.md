---
title: The Build Lifecycle
minutes: 8
summary: |-
  - Maven builds in **phases** of a lifecycle: `validate` → `compile` → `test` → `package` → `verify` → `install` → `deploy`.
  - Running a phase runs **all phases before it**: `mvn package` compiles, tests and then packages.
  - The work in each phase is done by **plugin goals**, e.g. `compiler:compile`, `surefire:test`, `jar:jar`.
  - `clean` is a separate lifecycle that deletes `target/`; `mvn clean verify` is the classic "full build".
  - `install` copies your artifact into `~/.m2/repository`, `deploy` uploads it to a remote repository.
  - Configure plugins in `<build><plugins>`, e.g. the main class for an executable JAR.

  ```bash
  ./mvnw clean package          # build target/todo-app-1.0.0.jar
  java -jar target/todo-app-1.0.0.jar
  ```
quiz:
  - question: You run `mvn package`. Which phases run?
    options: [Only `package`, '`validate`, `compile`, `test` and `package`', '`package`, `install` and `deploy`', Only `compile` and `package`]
    answer: 1
    explanation: A phase always runs every earlier phase of its lifecycle first – so your code is compiled and tested before it is packaged.
  - question: What does `mvn install` do with your project's JAR?
    options: [Uploads it to Maven Central, Copies it into your local repository `~/.m2/repository`, Installs Java on your machine, Starts the application]
    answer: 1
    explanation: After `install`, other projects on the same machine can use your project as a dependency. `deploy` would upload it to a remote repository.
  - question: Which plugin runs the unit tests in the `test` phase?
    options: ['`maven-jar-plugin`', '`maven-surefire-plugin`', '`maven-compiler-plugin`', '`maven-install-plugin`']
    answer: 1
  - question: Why do many teams run `mvn clean verify` on the CI server?
    options: [It is faster than `mvn compile`, It starts from an empty `target/` and runs all checks without publishing anything, It deploys the application to production, It deletes the local repository]
    answer: 1
---

# The Build Lifecycle

You never tell Maven *how* to compile or *where* the tests are. You tell it *how far* to go – and it runs all the steps up to that point. These steps are the **lifecycle phases**.

## Phases

Maven's default lifecycle has these main phases, always in this order:

| Phase | What happens |
|---|---|
| `validate` | Checks that the project is correct and all information is available |
| `compile` | Compiles `src/main/java` into `target/classes` |
| `test` | Compiles and runs the tests in `src/test/java`; a failing test stops the build |
| `package` | Packs the compiled code into a JAR (or WAR) in `target/` |
| `verify` | Runs extra checks, e.g. integration tests or code-quality rules |
| `install` | Copies the JAR into your local repository `~/.m2/repository` |
| `deploy` | Uploads the JAR to a remote repository for other teams |

Running a phase runs **every phase before it**. `mvn package` doesn't just package – it validates, compiles and tests first. So you can never accidentally ship code whose tests fail.

Try it: this little program simulates what Maven does when you ask for a phase. The second column shows which plugin goal does the actual work.

::tryit{maven-lifecycle}

## Plugins and goals

Maven itself knows only the lifecycle. The actual work is done by **plugins**, each offering one or more **goals**. Maven binds goals to phases by default:

- `compile` → `maven-compiler-plugin`, goal `compile`
- `test` → `maven-surefire-plugin`, goal `test`
- `package` → `maven-jar-plugin`, goal `jar`

You can also run a single goal directly, using `plugin:goal`. You have seen this already: `mvn dependency:tree` or `mvn archetype:generate` run one goal and no lifecycle at all.

## The clean lifecycle

Old files in `target/` can confuse a build, e.g. classes of a source file you deleted. The separate **clean** lifecycle deletes the whole `target/` folder. Combine it with a phase:

```bash
./mvnw clean verify    # fresh, complete build: compile, test, package, check
./mvnw test            # quick: just compile and run the tests
./mvnw clean install   # build and make it available to other local projects
./mvnw -DskipTests package   # package without running tests – use sparingly!
```

`mvn clean verify` is the standard command on a CI server: it starts from nothing and runs every check, but publishes nothing.

## Configuring a plugin

To change a default, configure the plugin in the `<build>` section. A common example: by default a Maven JAR is a library – `java -jar` doesn't know which class to start. Tell the JAR plugin the main class:

```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-jar-plugin</artifactId>
            <version>3.4.2</version>
            <configuration>
                <archive>
                    <manifest>
                        <mainClass>com.example.todo.App</mainClass>
                    </manifest>
                </archive>
            </configuration>
        </plugin>
    </plugins>
</build>
```

Now the JAR can be started directly:

```bash
./mvnw clean package
java -jar target/todo-app-1.0.0-SNAPSHOT.jar
```

> [!NOTE]
> This JAR contains only *your* classes. If your app needs libraries at runtime, they must be on the classpath too. A "fat JAR" that bundles everything is covered in the Intermediate chapter on deployment.

> [!TIP]
> Always set plugin versions explicitly (as above). Otherwise the result depends on the Maven version that happens to be installed – exactly what a build tool is meant to prevent.

## Reading the build output

Maven logs every plugin goal it runs, so you can follow what happens:

```text
[INFO] --- compiler:3.14.0:compile (default-compile) @ todo-app ---
[INFO] Compiling 12 source files with javac [debug release 25] to target/classes
[INFO] --- surefire:3.5.3:test (default-test) @ todo-app ---
[INFO] Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
[INFO] --- jar:3.4.2:jar (default-jar) @ todo-app ---
[INFO] Building jar: /home/ada/todo-app/target/todo-app-1.0.0-SNAPSHOT.jar
[INFO] BUILD SUCCESS
```

When the build fails, scroll up to the first `[ERROR]` line – it names the phase, the plugin and usually the file and line that caused it.
