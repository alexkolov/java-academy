---
title: Docker Basics
minutes: 9
summary: |-
  - A **container** runs a process isolated from the rest of the system, with its own file system, network and limits – but it shares the host's kernel, so it's much lighter than a virtual machine.
  - An **image** is the read-only template (OS files, JDK, your app); a **container** is a running instance of an image.
  - Images are stored in **registries** (Docker Hub, GitHub Container Registry, cloud registries) and named `name:tag`, e.g. `eclipse-temurin:25-jre`.
  - Key commands: `docker run`, `docker ps`, `docker logs`, `docker stop`, `docker exec`, `docker images`.
  - `-p 8080:8080` publishes a port, `-e KEY=value` sets an environment variable, `-v` mounts a volume for data that must survive the container.

  ```bash
  docker run -d --name shop -p 8080:8080 -e APP_ENV=test shop:1.0.0
  docker logs -f shop
  ```
quiz:
  - question: What is the relationship between an image and a container?
    options: [They are the same thing, A container is a running instance of an image, An image is a running container, An image contains several containers]
    answer: 1
    explanation: Like a class and its objects – one image can be started as many containers.
  - question: What does `-p 8080:80` in `docker run` mean?
    options: [Port 80 on the host is forwarded to port 8080 in the container, Port 8080 on the host is forwarded to port 80 in the container, The container gets 8080 MB of memory, The container may use 80 % of the CPU]
    answer: 1
    explanation: The format is `host:container`.
  - question: A PostgreSQL container is removed and started again. Where should its data live so that it survives?
    options: [In the container's file system, In a volume, In an environment variable, In the image tag]
    answer: 1
  - question: Why do containers start much faster than virtual machines?
    options: [They use a faster CPU, They share the host's kernel instead of booting their own operating system, They don't run any process, They are compiled to native code]
    answer: 1
---

# Docker Basics

"It works on my machine" – and on the server something is different: another Java version, a missing library, another time zone. **Containers** solve this by shipping the application *together with* everything it needs to run. **Docker** made containers easy to use and is today the standard tool for building and running them.

## Containers vs virtual machines

A **virtual machine** emulates a whole computer and boots its own operating system – gigabytes in size, startup in minutes. A **container** is just a normal process on the host, which the Linux kernel isolates:

- its own view of the **file system** (it sees only the files of its image),
- its own **network** interfaces and ports,
- its own **process** list (your app is process number 1),
- **limits** for CPU and memory.

Because all containers share the host's kernel, a container starts in about as long as the process itself needs, and you can run dozens on one machine.

```text
 Virtual machines                     Containers
┌─────────┐ ┌─────────┐              ┌─────────┐ ┌─────────┐
│  App A  │ │  App B  │              │  App A  │ │  App B  │
│  JDK    │ │  JDK    │              │  JDK    │ │  JDK    │
│ Guest OS│ │ Guest OS│              └─────────┘ └─────────┘
└─────────┘ └─────────┘              ┌───────────────────────┐
┌───────────────────────┐            │ Container runtime     │
│ Hypervisor            │            │ Host OS (Linux kernel)│
│ Host OS               │            └───────────────────────┘
└───────────────────────┘
```

> [!NOTE]
> Containers are a Linux technology. On Windows and macOS, Docker Desktop (or alternatives like Podman and Rancher Desktop) runs a small Linux VM in the background for you.

## Images, containers and registries

Three terms you must keep apart:

| Term | What it is | Java analogy |
|---|---|---|
| **Image** | A read-only template: OS files, JDK, your JAR, the start command | A class |
| **Container** | A running (or stopped) instance of an image, with its own writable layer | An object |
| **Registry** | A server that stores and distributes images | Maven Central |

Images have names like `eclipse-temurin:25-jre`: the **repository** `eclipse-temurin` and the **tag** `25-jre`. Public images come from **Docker Hub** by default; companies use private registries (GitHub Container Registry `ghcr.io`, AWS ECR, Azure ACR, Google Artifact Registry, Harbor).

An image consists of **layers**: the base OS, then the JDK, then your app. Layers are shared and cached – ten images built on the same JDK base store that JDK only once.

## Running containers

Let's start a ready-made image – a Java runtime – and print its version:

```bash
docker run --rm eclipse-temurin:25-jre java -version
```

Docker downloads (*pulls*) the image if needed, creates a container, runs `java -version` in it and – because of `--rm` – removes the container when it exits. No local Java installation was involved.

A long-running service, here a PostgreSQL database:

```bash
docker run -d --name db \
    -p 5432:5432 \
    -e POSTGRES_PASSWORD=secret \
    -v shop-data:/var/lib/postgresql/data \
    postgres:17
```

| Option | Meaning |
|---|---|
| `-d` | *Detached*: run in the background |
| `--name db` | A name to refer to the container |
| `-p 5432:5432` | Publish a port: `host:container` |
| `-e KEY=value` | Set an environment variable – the standard way to configure containers |
| `-v shop-data:/var/lib/…` | Mount the **volume** `shop-data` into the container |

## Everyday commands

```bash
docker ps                  # running containers (-a: also stopped ones)
docker logs -f db          # follow the output (stdout/stderr) of a container
docker exec -it db psql -U postgres   # run a command inside a running container
docker stop db             # send SIGTERM, then SIGKILL after 10 s
docker start db            # start a stopped container again
docker rm db               # remove a stopped container
docker images              # local images
docker pull postgres:17    # download an image
docker system prune        # clean up unused containers, networks and images
```

## Containers are disposable

A container's own file system is thrown away when the container is removed. That's a feature: you can replace a container with a new version at any time, and every new one starts from the clean image. Two consequences:

- **Data that must survive** – database files, uploads – goes into a **volume** (managed by Docker) or a **bind mount** (a host folder: `-v ./data:/data`).
- **Logs** go to stdout/stderr, not into files inside the container. `docker logs` and every cloud platform collect them from there.

> [!TIP]
> Don't change a running container by hand (installing packages with `docker exec`). Those changes are lost with the next deployment. Change the image instead – that's the topic of the next lesson.
