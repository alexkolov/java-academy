---
title: Web Apps Meet REST APIs
minutes: 10
summary: |-
  - A **single-page application** (SPA) renders HTML in the browser and loads data as JSON from the REST API; Thymeleaf pages are rendered on the server.
  - **Angular** dominates at German banks and insurers (TypeScript, opinionated, predictable releases); **React** and **Vue** are libraries you combine with your own choices.
  - The contract is the API: DTO records, ISO dates, money as string + currency, `ProblemDetail` errors, page objects – and TypeScript clients **generated from OpenAPI**.
  - Host the SPA and the API on **one origin**: either inside the Spring Boot JAR (`src/main/resources/static`) or as static files on nginx/a CDN behind a reverse proxy or ingress that sends `/api/**` to Spring.
  - Deep links need a **fallback to `index.html`** – but never for `/api/**` or missing files.
  - In development, the **dev proxy** (`proxy.conf.json` in Angular, `server.proxy` in Vite) forwards `/api` to `localhost:8080`, so no CORS is needed.
quiz:
  - question: A user refreshes the browser on `https://portal.example-bank.de/policies/P-1`, an Angular route. What must the web server return?
    options: ['`404 Not Found`, because no file `policies/P-1` exists', The SPA's `index.html` – the Angular router then shows the policy, A redirect to `/`, The JSON of policy P-1]
    answer: 1
    explanation: Client-side routes exist only in the browser. The server must answer every path that is neither an API call nor an existing file with `index.html`.
  - question: Why does an Angular dev setup use `proxy.conf.json` instead of calling `http://localhost:8080` directly?
    options: [The Angular CLI can't make HTTP calls otherwise, The browser then sees one origin (`localhost:4200`) and no CORS configuration is needed, It makes the backend faster, It is required for production builds]
    answer: 1
  - question: Why should a premium of `412.50` EUR travel as `"412.50"` (a string) plus currency rather than as a JSON number?
    options: [JSON doesn't support decimals, JavaScript numbers are binary floating point – amounts could lose precision or get rounded in the frontend, Strings are smaller, Jackson cannot write `BigDecimal` as a number]
    answer: 1
---

# Web Apps Meet REST APIs

In the Basics you saw two ways to build a web UI with Spring: Thymeleaf pages rendered on the server, and a `@RestController` that returns JSON for a single-page application. In new customer portals at banks and insurers, the second way wins almost every time. This lesson is about the seam between the two halves: what the frontend needs from your API, where the frontend lives, and how both run together on a developer laptop and in production.

## SSR and SPA in one minute

With **server-side rendering** (SSR), Spring renders a complete HTML page per request (Thymeleaf). The browser shows it and sends the next form back. Simple, robust, good for internal back-office tools.

A **single-page application** (SPA) is a JavaScript application that the browser loads once. After that, it changes the page itself and fetches only data – JSON from your REST API. Navigation (`/policies/P-1`) happens in the browser through the SPA's *router*, without loading a new page.

The SPA is a separate program, usually built by a separate team, with its own build, tests and release cycle. Your REST API becomes the contract between the two.

## Angular, React and Vue

| Aspect | Angular | React | Vue |
|---|---|---|---|
| Kind | Complete framework | UI library | Progressive framework |
| Made by | Google | Meta | Evan You and community |
| Language | TypeScript (always) | JavaScript or TypeScript (JSX) | JavaScript or TypeScript |
| Routing, forms, HTTP | Built in (`@angular/router`, forms, `HttpClient`) | Your choice of libraries (React Router, TanStack Query …) or a meta-framework such as Next.js | Official companions (Vue Router, Pinia) |
| Structure | Opinionated: components, services, dependency injection | Free – every project looks a bit different | In between |
| Releases | A major version every 6 months, each supported for 18 months | No fixed schedule | No fixed schedule |
| Typical at | Banks, insurers, large enterprises | Start-ups, product companies, also enterprises | Smaller teams, some enterprises |

**Angular** is the most common choice in German banks and insurers. The reasons are not technical fashion: TypeScript everywhere, one official way to do routing, forms and HTTP, dependency injection that feels familiar to Spring developers, and a predictable release and support schedule. When 20 teams build parts of one portal, "everybody does it the same way" is worth a lot.

**React** has the biggest ecosystem and is common in product companies; **Vue** is easy to learn and popular with smaller teams. For your Spring backend, the choice hardly matters – all three speak HTTP and JSON.

## The contract between SPA and API

Everything from the REST chapter applies. A few points matter especially when the client is a browser app:

- **DTO records, designed for the screens.** Don't expose entities. The SPA developer reads your JSON every day.
- **Dates as ISO-8601 strings** (`"2026-01-01"`, `"2026-03-14T09:30:00Z"`). JavaScript's `Date` parses them; time zones stay explicit.
- **Money as a string plus currency.** Jackson writes a `BigDecimal` as a JSON number by default. But JavaScript has only one number type – binary floating point, like `double`. Amounts can lose precision or get rounded. Send `"yearlyPremium": "412.50", "currency": "EUR"` and let the SPA use a decimal library or just display the string.
- **Errors as `ProblemDetail`.** One error format means one error handler in the frontend: an Angular `HttpInterceptor` can show `title` and `detail`, and map field errors to form controls.
- **Page objects for lists.** Return a stable page structure (your own `record PageResponse<T>(List<T> content, int page, int size, long totalElements)` or Spring Data's `PagedModel`), not the internal `PageImpl` – the SPA's table component binds to those field names.
- **Typed clients from OpenAPI.** Instead of writing TypeScript interfaces by hand, generate them from your OpenAPI document (`openapi-generator` with the `typescript-angular` generator, or tools like `openapi-typescript` for React). A renamed field then breaks the frontend build, not production. The API documentation chapter shows how the OpenAPI document is produced.

## Where does the SPA live?

An Angular or React build produces plain static files: `index.html`, a few JavaScript and CSS bundles with hashes in their names (`main.3f2a9c.js`), images. They need a web server. There are two common setups – and in both, the browser sees **one origin** for the app and the API. The next lesson explains why that matters so much.

**1. Inside the Spring Boot JAR.** Copy the build output to `src/main/resources/static`. Spring Boot serves everything in that folder at the root path. One artifact, one deployment, no extra server. Good for small and internal applications.

**2. Separately, behind a reverse proxy.** The SPA is served by nginx (often its own container) or a CDN; the API runs as its own Spring Boot service. A reverse proxy, the Kubernetes ingress or the company's API gateway routes by path:

```text
https://portal.example-bank.de/            → SPA (nginx container)
https://portal.example-bank.de/api/**      → Spring Boot service
```

This is the usual setup in larger organizations: frontend and backend teams deploy independently, and static files are cached close to the user.

```text
# nginx.conf of the SPA container (excerpt)
location / {
    try_files $uri $uri/ /index.html;    # SPA fallback, see below
}
location /api/ {
    proxy_pass http://policy-service:8080;
}
```

## Deep links need a fallback

The user bookmarks `https://portal.example-bank.de/policies/P-1` – a route that exists only in the Angular router. On a refresh, the browser asks the server for `/policies/P-1`. There is no such file. The server must answer with `index.html`; the SPA starts and its router shows the policy.

But the fallback must not swallow everything:

- `/api/**` must reach Spring. An unknown API resource is a JSON `404`, not the HTML of the app – otherwise the SPA tries to parse HTML as JSON and the error message becomes confusing.
- A missing file (`/favicon.ico`, an old `main.1a2b.js`) stays a `404`.

::tryit{webapp-spa-routing}

If Spring Boot serves the SPA itself, you configure the fallback in a `WebMvcConfigurer`:

```java
@Configuration
class SpaConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String path, Resource location) throws IOException {
                        Resource file = location.createRelative(path);
                        if (file.exists() && file.isReadable()) {
                            return file;                                   // real file
                        }
                        if (path.startsWith("api/") || path.contains(".")) {
                            return null;                                   // API or missing file → 404
                        }
                        return new ClassPathResource("/static/index.html"); // client-side route
                    }
                });
    }
}
```

Controllers are matched before this resource handler, so `/api/policies/P-1` still reaches your `@RestController`.

## Development: the dev proxy

During development, the Angular dev server runs on `http://localhost:4200` with live reload, and Spring Boot on `http://localhost:8080`. Two ports are two origins – calls from the SPA to `:8080` would need CORS. The clean solution is the **dev proxy**: the SPA calls relative URLs (`/api/policies`), and the dev server forwards them to Spring Boot.

```json
{
  "/api": {
    "target": "http://localhost:8080",
    "secure": false
  }
}
```

That's `proxy.conf.json`, referenced in `angular.json` (`"proxyConfig": "proxy.conf.json"` in the `serve` options) or with `ng serve --proxy-config proxy.conf.json`. React and Vue projects usually use Vite, where the same thing goes into `vite.config.ts`:

```text
export default defineConfig({
  server: {
    proxy: { '/api': 'http://localhost:8080' },
  },
});
```

The browser only ever talks to `localhost:4200`, just as in production it only talks to `portal.example-bank.de`. Development and production behave the same – and you don't add a CORS configuration that would only exist to make the laptop setup work.

## Building both

Two common ways to build:

- **One Maven build.** The `frontend-maven-plugin` (`com.github.eirslett`) downloads Node, runs `npm ci` and `npm run build`, and the output is copied to `target/classes/static`. `mvn package` produces one JAR with everything. Simple, but every frontend change rebuilds the backend and vice versa.
- **Separate pipelines.** The frontend has its own repository or folder, its own pipeline and its own container image; the backend publishes its OpenAPI document, from which the frontend generates its client. This is the standard in organizations with separate frontend and backend teams.

> [!TIP]
> Whatever you choose, make the API path prefix (`/api`) a fixed convention from day one. Routing rules, the dev proxy, the SPA fallback and security rules all rely on it.
