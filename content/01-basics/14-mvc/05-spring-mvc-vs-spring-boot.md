---
title: Spring MVC vs Spring Boot
minutes: 8
summary: |-
  - **Spring MVC** (Spring Web MVC) is the *web framework* inside the Spring Framework: `DispatcherServlet`, controllers, mappings, views, JSON. It answers "how do I handle HTTP requests?"
  - **Spring Boot** is the *way you set up and run* a Spring application: starters, auto-configuration, embedded server, configuration, Actuator. It answers "how do I get the whole application running with little configuration?"
  - They are not alternatives: a Spring Boot web application **uses** Spring MVC – the starter `spring-boot-starter-webmvc` (`spring-boot-starter-web` before Boot 4) brings it and configures it.
  - Without Boot you configure Spring MVC yourself (`@EnableWebMvc`, view resolver, `DispatcherServlet` registration), manage versions yourself and deploy a **WAR** to an external server such as Tomcat, WebSphere or JBoss.
  - **New projects: Spring Boot + Spring MVC.** Plain Spring MVC without Boot is what you meet in older applications on application servers – migrating them to Boot is a common consulting task.
  - Don't add `@EnableWebMvc` to a Boot application: it switches off Boot's MVC auto-configuration.
quiz:
  - question: How are Spring MVC and Spring Boot related?
    options: [They are competing frameworks – you pick one, Spring Boot replaces Spring MVC, A Spring Boot web application uses Spring MVC and configures it automatically, Spring MVC is the new name of Spring Boot]
    answer: 2
    explanation: Spring MVC handles the HTTP requests, Spring Boot sets up the application around it. The Boot web starter brings Spring MVC plus an embedded Tomcat and sensible defaults.
  - question: An insurer runs a 2014 application as a WAR on WebSphere, configured with `@EnableWebMvc` and a `WebApplicationInitializer`. What is it?
    options: [A Spring Boot application, A Spring MVC application without Spring Boot, A Jakarta EE application without Spring, A reactive WebFlux application]
    answer: 1
  - question: You start a new REST service for a bank. What do you choose?
    options: [Spring MVC without Boot, deployed as a WAR, Spring Boot with the web MVC starter, Plain servlets, Spring Boot without any web starter]
    answer: 1
    explanation: Spring Boot with Spring MVC is the standard for new Java backends. Only choose a WAR on an application server if the client's operations require it – Boot can build that, too.
---

# Spring MVC vs Spring Boot

"Do we use Spring MVC or Spring Boot?" is a question you'll hear in projects – and it's the wrong question. The two are not alternatives; they solve different problems. This lesson sorts them out and tells you what to use when.

## Two different questions

You know the general difference from the lesson *The Spring Projects*: the Spring Framework provides the building blocks, Spring Boot assembles and configures them. Spring MVC is one of those building blocks – the web module of the framework, around since Spring 1.0 (2004). It answers "how are HTTP requests handled?", Boot answers "how does the whole application start with little configuration?".

Spring MVC is what you learned in the previous lessons: the front controller, mappings, controllers, models and views. Spring Boot doesn't change any of that. It only takes care of everything *around* it: which libraries in which versions, how the `DispatcherServlet` is registered, which server runs it, and where the configuration comes from.

## Spring MVC without Boot

Before 2014, every Spring web application was set up by hand. You still find this in many older systems at banks and insurers:

```java
// Registers the DispatcherServlet in the servlet container (replaces web.xml)
public class WebInit extends AbstractAnnotationConfigDispatcherServletInitializer {
    @Override protected Class<?>[] getRootConfigClasses() { return new Class<?>[] { AppConfig.class }; }
    @Override protected Class<?>[] getServletConfigClasses() { return new Class<?>[] { WebConfig.class }; }
    @Override protected String[] getServletMappings() { return new String[] { "/" }; }
}

@Configuration
@EnableWebMvc                                   // switch on Spring MVC
@ComponentScan("de.example.insurance.web")
public class WebConfig implements WebMvcConfigurer {
    @Bean
    ViewResolver viewResolver() {               // where do view names point to?
        return new InternalResourceViewResolver("/WEB-INF/views/", ".jsp");
    }
}
```

Add to that: every dependency with a version that fits all the others, a data source, a transaction manager, JSON configuration – and a `pom.xml` with `<packaging>war</packaging>`. The result is a WAR file that operations deploy to an **external server**: Tomcat, or an application server such as IBM WebSphere, JBoss/WildFly or Oracle WebLogic. Older applications even configure all of this in XML files.

## The same with Spring Boot

With Boot, the controllers stay exactly the same. The setup shrinks to one dependency and one class:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webmvc</artifactId>   <!-- before Boot 4: spring-boot-starter-web -->
</dependency>
```

```java
@SpringBootApplication
public class PolicyApplication {
    public static void main(String[] args) {
        SpringApplication.run(PolicyApplication.class, args);
    }
}
```

The starter brings Spring MVC, Jackson for JSON, validation support and an embedded Tomcat – in versions that work together. Auto-configuration registers the `DispatcherServlet`, the JSON converters and the template engine you add. `java -jar policy-service.jar` starts the whole service; there is no server to install.

## Side by side

| Aspect | Spring MVC without Boot | Spring Boot (with Spring MVC) |
|---|---|---|
| Configuration | By hand: Java config classes or XML | Auto-configuration; you only set what differs |
| Dependencies | Each one with a fitting version (or a BOM) | Starters; versions managed by Boot |
| Server | External: Tomcat, WebSphere, JBoss, WebLogic | Embedded Tomcat (or Jetty), runnable JAR |
| Packaging | WAR | JAR (WAR possible) |
| Operations features | Build them yourself | Actuator: health, metrics, info |
| Effort to start | High | Low – a few minutes with start.spring.io |
| Control | Every detail explicit | Same control, but only where you need it |

The last row matters: Boot doesn't take control away. Every auto-configuration *backs off* when you define your own bean, and almost every default can be changed in `application.yaml`.

## What to use when

- **New application → Spring Boot with Spring MVC.** That's the standard for Java backends at banks and insurers today, for REST APIs as well as for server-rendered pages.
- **The client requires an application server** (some still run WebSphere or JBoss centrally) → still Spring Boot. Boot can build a WAR: extend `SpringBootServletInitializer`, set the packaging to `war`, mark the embedded Tomcat as `provided`.
- **Existing Spring MVC application without Boot** → keep it running, and plan the migration to Boot when it gets a larger update anyway (often together with the move from `javax.*` to `jakarta.*` and a newer Java version).
- **Very many concurrent connections or streaming** → Spring WebFlux, the reactive alternative to Spring MVC – also started with Boot. It's rarely needed in business applications; since Java 21, virtual threads let Spring MVC handle many concurrent requests, too.

> [!WARNING]
> Don't put `@EnableWebMvc` into a Spring Boot application because an old tutorial says so. It tells Spring "I configure MVC myself" – and Boot's MVC auto-configuration (JSON settings, static resources, error pages) is switched off. To customize MVC in Boot, implement `WebMvcConfigurer` *without* `@EnableWebMvc`.
