---
title: Docker Compose
minutes: 9
summary: |-
  - **Docker Compose** describes a multi-container application in one file, `compose.yaml`: services, ports, environment, volumes, networks.
  - `docker compose up -d` starts everything, `docker compose down` stops and removes it; `logs`, `ps` and `exec` work per service.
  - Services reach each other **by service name** on a shared network: the app connects to `jdbc:postgresql://db:5432/shop`.
  - `depends_on` with `condition: service_healthy` waits until a dependency's **healthcheck** passes.
  - Named **volumes** keep data across restarts; `.env` files and `${VAR}` keep secrets and settings out of the file.
  - Ideal for local development and tests; production usually runs on Kubernetes or a cloud platform.

  ```yaml
  services:
    app:
      build: .
      ports: ["8080:8080"]
      environment:
        DATABASE_URL: jdbc:postgresql://db:5432/shop
      depends_on:
        db: { condition: service_healthy }
    db:
      image: postgres:17
  ```
quiz:
  - question: In a compose file, the database service is called `db`. Which host name does the app use to connect to it?
    options: ['`localhost`', '`db`', '`127.0.0.1`', 'The IP address of your laptop']
    answer: 1
    explanation: Compose puts all services on one network and registers each under its service name. Inside the app container, `localhost` would be the app container itself.
  - question: 'What does `depends_on` with `condition: service_healthy` do?'
    options: [Restarts the service when it crashes, Starts the service only after the dependency's healthcheck succeeds, Copies the dependency's data, Makes the dependency use less memory]
    answer: 1
  - question: Which command stops the whole application and removes its containers but keeps named volumes?
    options: ['`docker compose stop`', '`docker compose down`', '`docker compose down -v`', '`docker compose rm db`']
    answer: 1
    explanation: '`down` removes containers and networks. Only `down -v` also deletes the volumes – and with them the database data.'
---

# Docker Compose

A real application rarely runs alone. Your shop needs a database, maybe a cache and a message broker. Starting each with a long `docker run` command – in the right order, on the same network, with the right variables – is tedious. **Docker Compose** describes the whole setup in one file and starts it with one command.

## A compose file

Create a `compose.yaml` next to your `Dockerfile`:

```yaml
services:
  app:
    build: .                                  # build the image from ./Dockerfile
    image: shop:dev
    ports:
      - "8080:8080"
    environment:
      DATABASE_URL: jdbc:postgresql://db:5432/shop
      DATABASE_USER: shop
      DATABASE_PASSWORD: ${DB_PASSWORD}       # taken from the shell or the .env file
      JAVA_TOOL_OPTIONS: -XX:MaxRAMPercentage=75
    depends_on:
      db:
        condition: service_healthy
    restart: unless-stopped

  db:
    image: postgres:17
    environment:
      POSTGRES_DB: shop
      POSTGRES_USER: shop
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - db-data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U shop -d shop"]
      interval: 5s
      timeout: 3s
      retries: 10

volumes:
  db-data:
```

Next to it, a `.env` file holds local values. Compose reads it automatically – keep it out of Git:

```properties
DB_PASSWORD=local-dev-password
```

Each entry under `services` becomes one or more containers. The keys mirror the `docker run` options you know: `ports` = `-p`, `environment` = `-e`, `volumes` = `-v`, `image` = the image name, `build` = `docker build`.

> [!NOTE]
> Older files start with `version: "3.8"` and are named `docker-compose.yml`, run with the separate `docker-compose` tool. Today Compose is a Docker plugin – `docker compose` with a space – and the `version` key is obsolete.

## Running the application

```bash
docker compose up -d          # build if needed, create network + volume, start db, then app
docker compose ps             # status of all services
docker compose logs -f app    # follow the app's output
docker compose exec db psql -U shop shop   # open a SQL shell in the db container
docker compose up -d --build  # rebuild the app image after code changes
docker compose down           # stop and remove containers and network – volumes stay
docker compose down -v        # ... and delete the volumes (all database data!)
```

## Networking: services find each other by name

Compose creates a private network for the project and registers every service under its **name**. That's why the app connects to `db:5432`:

```text
  your laptop                     compose network "shop_default"
 ┌──────────────┐  localhost:8080  ┌──────────────┐   db:5432   ┌──────────────┐
 │ browser/curl │ ───────────────▶ │ app          │ ──────────▶ │ db           │
 └──────────────┘                  │ (Java 25)    │             │ (PostgreSQL) │
                                   └──────────────┘             └──────────────┘
```

- `ports` publishes a port to *your machine*. The database doesn't need it – only the app talks to it. Leave it out, and the database is unreachable from outside (add `"5432:5432"` only if you want to connect with a local SQL tool).
- Inside a container, **`localhost` means the container itself**. A classic mistake is configuring `jdbc:postgresql://localhost:5432/shop` in the app container.

## Startup order and healthchecks

`depends_on` alone only waits until the database *container* has started – not until PostgreSQL accepts connections, which takes a few seconds. The app would start too early and crash. With a **healthcheck** and `condition: service_healthy`, Compose waits until `pg_isready` succeeds.

Your Java app can have a healthcheck too, e.g. an HTTP endpoint that returns 200 when it's ready (Spring Boot Actuator offers `/actuator/health`). Cloud platforms use the same kind of endpoint, as you'll see in the next lesson.

> [!TIP]
> Make your app robust anyway: retry the database connection for a while at startup instead of failing at the first attempt. In production, services restart independently, and dependencies are sometimes briefly unavailable.

## Compose for development and testing

Compose shines on your laptop and in CI:

- **One command for a new colleague**: `git clone`, `docker compose up` – database, cache and broker are running.
- **Dev-only services** with **profiles**: mark a mail catcher or an admin UI with `profiles: [tools]` and start it only with `docker compose --profile tools up`.
- **Override files**: `compose.override.yaml` is merged automatically – e.g. debug ports for local work.
- **Integration tests**: Testcontainers (a Java library) starts containers from your JUnit tests; it can also start whole compose files.

Compose can run in production on a single server, and some small teams do exactly that. For several servers, automatic failover and scaling, teams move to an orchestrator like **Kubernetes** or a managed cloud service – the topic of the last lesson.
