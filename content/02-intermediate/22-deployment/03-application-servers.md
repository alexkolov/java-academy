---
title: Application Servers
minutes: 10
summary: |-
  - An **application server** is a long-running Java process that hosts applications: it owns `main`, handles HTTP and threads, and calls your code (*inversion of control*).
  - **Servlet containers** (Tomcat, Jetty, Undertow) implement the web part of Jakarta EE; **full Jakarta EE servers** (WildFly, Payara, Open Liberty, WebLogic, WebSphere) add transactions, persistence, messaging and more.
  - Classic model: build a WAR, copy it into the server's deploy folder (e.g. Tomcat's `webapps/`), the server starts it under a **context path**.
  - The server provides shared resources such as database connection pools via **JNDI**; the operations team configures them.
  - Modern model: the server is **embedded** in a fat JAR (Spring Boot, Quarkus, Micronaut, Helidon) – one app per process, ideal for containers.
quiz:
  - question: What does inversion of control mean for an application deployed to Tomcat?
    options: [Your code starts Tomcat in its `main` method, Tomcat owns the process and calls your servlets when requests arrive, Tomcat compiles your Java code, Your app controls all other apps on the server]
    answer: 1
  - question: Which of these is a servlet container, not a full Jakarta EE server?
    options: [WildFly, Apache Tomcat, Payara, Oracle WebLogic]
    answer: 1
    explanation: Tomcat implements Servlet, JSP, WebSocket and a few other web specifications – but not, for example, Jakarta Persistence or transactions. Those you add as libraries.
  - question: You copy `shop.war` into Tomcat's `webapps/` folder. Under which path is the app reachable by default?
    options: ['`/`', '`/shop`', '`/webapps/shop`', '`/war/shop`']
    answer: 1
  - question: What is a typical reason for embedding the server in the application instead?
    options: [Embedded servers don't support HTTP, Each app runs in its own process with its own server version – a good fit for containers, It removes the need for a JVM, Application servers cannot run WAR files]
    answer: 1
---

# Application Servers

For about two decades, the standard way to run Java web applications was the **application server**: a big, long-running Java program that you install once and then deploy your applications *into*. Many companies still run them, and the ideas behind them are everywhere in modern frameworks.

## What an application server does

When a web application runs, a lot happens that has nothing to do with your business logic:

- listening on a port and parsing HTTP requests,
- managing a pool of threads that handle requests in parallel,
- managing database connection pools and transactions,
- security: login, roles, TLS,
- starting and stopping applications, logging, monitoring.

An application server does all of this once, for every application it hosts. Your application contains only the business logic. It doesn't even have a `main` method – **the server owns the process and calls your code** when something happens. This is called **inversion of control**: "don't call us, we'll call you".

The example is a toy container. It deploys two components under their **context paths**, initializes them, routes requests to them and shuts them down at the end – the same lifecycle (`init` → `service` → `destroy`) that the real Jakarta Servlet API defines.

::tryit{mini-container}

## Jakarta EE: the specification

The server's services are defined by **Jakarta EE** (formerly Java EE, renamed when Oracle handed it to the Eclipse Foundation). It's a set of specifications with APIs in the `jakarta.*` packages:

| Specification | What for |
|---|---|
| Servlet | Handling HTTP requests and responses |
| Jakarta REST (JAX-RS) | REST endpoints with annotations like `@GET`, `@Path` |
| CDI | Dependency injection |
| Jakarta Persistence (JPA) | Mapping objects to database tables |
| Jakarta Transactions (JTA) | Transactions across resources |
| Jakarta Messaging (JMS) | Message queues |

Any server that implements the specifications can run your application. That's the promise: write against the standard, choose the server freely.

> [!NOTE]
> Older code imports `javax.servlet.*`; Jakarta EE 9 and later use `jakarta.servlet.*`. Moving an old application to a current server often starts with exactly this rename.

## Servlet containers and full servers

Application servers come in two sizes:

| Kind | Implements | Examples |
|---|---|---|
| **Servlet container** (web server) | Servlet, JSP, WebSocket – the web part | Apache **Tomcat**, Eclipse **Jetty**, Undertow |
| **Full Jakarta EE server** | All Jakarta EE specifications | **WildFly** / JBoss EAP (Red Hat), **Payara**, GlassFish, **Open Liberty** / WebSphere Liberty (IBM), Oracle **WebLogic** |

Tomcat is by far the most used. It's small and fast; whatever it doesn't include (JPA, transactions) you add to your application as libraries. The full servers are common in banks, insurers and public administration, often with commercial support.

## Deploying a WAR to Tomcat

A servlet for Tomcat looks like this – note: no `main` method.

```java
package com.example.shop;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/hello")
public class HelloServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain");
        response.getWriter().println("Hello from Tomcat!");
    }
}
```

You build `shop.war` with `mvn package` (packaging `war`, Servlet API as `provided`) and deploy it:

```bash
cp target/shop.war $CATALINA_HOME/webapps/   # hot deployment: Tomcat notices the new file
$CATALINA_HOME/bin/startup.sh                # or start Tomcat if it isn't running
curl http://localhost:8080/shop/hello        # context path /shop + servlet path /hello
```

The file name becomes the **context path**: `shop.war` → `/shop` (`ROOT.war` → `/`). One Tomcat can host many applications side by side, each under its own path and with its own class loader, so their libraries don't clash. Other ways to deploy: the Tomcat **Manager** web app, the CLI of WildFly (`jboss-cli.sh`) or the admin consoles of the full servers.

## Resources from the server

A key idea of application servers: the **operations team** configures environment-specific resources *in the server*, and the application only looks them up by name. A database connection pool in Tomcat's `context.xml`:

```xml
<Resource name="jdbc/shopDb" type="javax.sql.DataSource"
          url="jdbc:postgresql://db.internal:5432/shop"
          username="shop" password="${db.password}"
          maxTotal="20" driverClassName="org.postgresql.Driver"/>
```

The application asks for `java:comp/env/jdbc/shopDb` via **JNDI** (*Java Naming and Directory Interface*) or gets it injected with `@Resource`. The same WAR runs against the test database on the test server and the production database on the production server – configuration outside the code, as in the first lesson of this chapter.

## Embedded servers: the server inside the app

Since around 2014 the picture has turned around. Frameworks like **Spring Boot**, **Quarkus**, **Micronaut** and **Helidon** put the server *into* the application: Tomcat, Jetty, Undertow or Netty become an ordinary dependency, and the app has a `main` method again.

```java
@SpringBootApplication
public class ShopApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShopApplication.class, args);   // starts an embedded Tomcat
    }
}
```

| Aspect | Shared application server | Embedded server |
|---|---|---|
| Artifact | WAR / EAR | Executable fat JAR or container image |
| Apps per process | Many | One |
| Server version | Chosen by operations, shared | Chosen by the app, in its `pom.xml` |
| Configuration | In the server (`server.xml`, admin console) | In the app (`application.properties`, environment variables) |
| Scaling | Scale the whole server | Start more copies of one app |
| Fits containers? | Possible, but heavy | Perfect: one process per container |

> [!TIP]
> The two worlds are converging: you can run a WAR on Tomcat *inside* a Docker container (the official `tomcat` image), and Open Liberty and WildFly can produce slim, app-specific runtimes. In job interviews and in legacy projects you will meet both models – knowing why the industry moved helps you understand both.

## Which model to choose?

- **Existing system on WebLogic, WebSphere or JBoss?** Keep deploying EARs/WARs, but containerize when you can.
- **New service?** An embedded server (Spring Boot, Quarkus, …) in a container image is today's default.
- **You need Jakarta EE APIs but a lean runtime?** Open Liberty, WildFly or Payara Micro in a container.
