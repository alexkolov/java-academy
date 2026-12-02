---
title: Java in the Cloud
minutes: 10
summary: |-
  - Cloud service models: **IaaS** (virtual machines), **PaaS** (push code or a JAR), **CaaS** (run container images), **FaaS** / serverless (run single functions).
  - Big providers: AWS, Microsoft Azure, Google Cloud; plus many smaller platforms (Render, Fly.io, Heroku, …).
  - **Kubernetes** is the standard orchestrator: it runs containers on a cluster, restarts and scales them, and does rolling updates. Managed versions: EKS, AKS, GKE, OpenShift.
  - **Cloud-native** rules (twelve-factor app): config from the environment, stateless processes, logs to stdout, fast startup and graceful shutdown, health endpoints.
  - Java specifics: set memory relative to the container, watch startup time (CDS, CRaC, GraalVM native images), use virtual threads for I/O-heavy services.
quiz:
  - question: You want to run your container image without managing servers or a Kubernetes cluster. Which service model fits?
    options: [IaaS – virtual machines, CaaS / serverless containers such as Cloud Run or Azure Container Apps, A local Docker Desktop, An application server on your laptop]
    answer: 1
  - question: Kubernetes stops sending traffic to a pod but does not restart it. Which probe failed?
    options: [The liveness probe, The readiness probe, The startup probe, The memory probe]
    answer: 1
    explanation: A failing readiness probe means "not ready for traffic right now". A failing liveness probe means "broken" – then Kubernetes restarts the container.
  - question: Why should a cloud-native service keep no session data in memory?
    options: [Memory is expensive in the cloud, 'Instances are started, stopped and replaced at any time, and requests can go to any instance', Java cannot store sessions, Kubernetes deletes all objects every minute]
    answer: 1
exercise:
  example: ex-app-config
  title: Configuration from the environment
  task: |
    Cloud platforms and containers configure apps through environment variables.
    Complete `AppConfig.fromEnv` in `AppConfig.java`. It receives the variables as a `Map`:

    - `DATABASE_URL` is **required** – missing or blank → `IllegalArgumentException`.
    - `PORT` is optional with the default `8080`; it must be a number from 1 to 65535, otherwise → `IllegalArgumentException`.
    - `DEBUG` is optional with the default `false`; `true` in any letter case (`TRUE`, `True`) means `true`.

    Failing fast at startup is the point: a misconfigured instance should crash immediately with a clear message, not hours later.
  checks:
    defaults: Defaults for `PORT` and `DEBUG` when they are not set
    reads-values: '`PORT` and `DEBUG` are read from the environment'
    missing-db: A missing or blank `DATABASE_URL` is rejected
    invalid-port: Ports outside 1–65535 and non-numbers are rejected
---

# Java in the Cloud

"The cloud" means renting computing resources from a provider instead of running your own servers – paid per use and available within minutes. For a Java developer, the question is: *at which level* do you hand over responsibility?

## Service models

| Model | You provide | The provider runs | Examples |
|---|---|---|---|
| **IaaS** – Infrastructure as a Service | VMs: OS, JDK, app, updates | Hardware, network, virtualization | AWS EC2, Azure Virtual Machines, Google Compute Engine |
| **PaaS** – Platform as a Service | Your code or JAR | OS, JDK, scaling, load balancing | Azure App Service, AWS Elastic Beanstalk, Heroku |
| **CaaS** – Containers as a Service | A container image | Everything below the container | Google Cloud Run, Azure Container Apps, AWS Fargate / App Runner, Render |
| **Kubernetes** (managed) | Images + Kubernetes manifests | The cluster's control plane | Amazon EKS, Azure AKS, Google GKE, Red Hat OpenShift |
| **FaaS** – Functions / serverless | Single functions | Everything; scales to zero | AWS Lambda, Azure Functions, Google Cloud Functions |

The higher you go, the less you operate yourself – and the less control you have. The **container image** is the common currency: the image you built with Docker runs unchanged on CaaS platforms, on Kubernetes and on your laptop. That's one reason containers took over.

> [!NOTE]
> The three big providers are **AWS**, **Microsoft Azure** and **Google Cloud**. Their services have different names but very similar concepts. Platforms like Render, Fly.io or Heroku are simpler and popular for small projects. In Europe, data-protection requirements often lead to providers or regions within the EU.

## Kubernetes in brief

When you run many containers on many machines, someone has to decide where each runs, restart crashed ones, distribute traffic and roll out new versions. That's an **orchestrator**, and **Kubernetes** (K8s) is the de-facto standard. You describe the *desired state* in YAML, and Kubernetes keeps reality in line with it:

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: policy-service
spec:
  replicas: 3                                  # always keep 3 copies running
  selector:
    matchLabels: { app: policy-service }
  template:
    metadata:
      labels: { app: policy-service }
    spec:
      containers:
        - name: policy-service
          image: ghcr.io/example/policy-service:1.4.2
          ports:
            - containerPort: 8080
          env:
            - name: DATABASE_URL
              valueFrom:
                secretKeyRef: { name: policy-db, key: url }
          resources:
            requests: { cpu: 500m, memory: 512Mi }
            limits: { memory: 768Mi }
          readinessProbe:
            httpGet: { path: /actuator/health/readiness, port: 8080 }
          livenessProbe:
            httpGet: { path: /actuator/health/liveness, port: 8080 }
```

The key building blocks:

- **Pod**: one or more containers that run together; the smallest unit Kubernetes schedules.
- **Deployment**: keeps a number of identical pods running and replaces them step by step on an update (**rolling update**) – no downtime.
- **Service**: a stable name and address in front of changing pods, with load balancing.
- **Ingress / Gateway**: routes external HTTP traffic to services.
- **ConfigMap** and **Secret**: configuration and credentials, passed in as environment variables or files.
- **Probes**: the *readiness* probe decides whether a pod gets traffic; the *liveness* probe whether it must be restarted.

Spring Boot Actuator provides exactly these probe endpoints: `/actuator/health/liveness` and `/actuator/health/readiness`. They are switched on automatically when the app runs on Kubernetes; elsewhere set `management.endpoint.health.probes.enabled=true`. For the clean shutdown, Spring Boot shuts down gracefully by default since 3.4 (`server.shutdown=graceful`): on `SIGTERM` it stops accepting new requests and lets running ones finish. `spring.lifecycle.timeout-per-shutdown-phase` sets the grace period (default 30 seconds) – keep it shorter than the pod's `terminationGracePeriodSeconds`.

You don't have to master Kubernetes as a Java developer, but you should be able to read a manifest like this one and know what your app must provide: health endpoints, configuration via the environment and a clean shutdown.

## Cloud-native rules for your app

The **twelve-factor app** methodology sums up what makes an application easy to run in containers and the cloud. The most important points:

1. **Configuration in the environment** – no environment-specific values in the code or the image.
2. **Stateless processes** – no sessions or uploads in memory or on the local disk. Instances come and go and any request can hit any instance; state belongs in a database, cache or object storage.
3. **Logs to stdout** – one event per line, ideally as JSON. The platform collects and indexes them.
4. **Disposability** – start fast, shut down gracefully on `SIGTERM`.
5. **Backing services as attached resources** – a database is just a URL plus credentials; swapping it needs no code change.
6. **Dev/prod parity** – run the same database and versions locally (Compose helps) as in production.

Add **health endpoints** for the probes and **metrics** (e.g. Micrometer with Prometheus, or OpenTelemetry) so you can see what your service is doing.

## Java-specific tips

The JVM was designed for long-running servers. In the cloud, a few settings matter:

- **Memory**: the JVM respects container limits. Use `-XX:MaxRAMPercentage=75` and leave room for non-heap memory (metaspace, threads, buffers); otherwise the container gets killed (`OOMKilled`).
- **CPU**: with fewer than 2 CPUs or less than about 1.8 GB of memory, the JVM picks the Serial garbage collector. That's fine for small services, but know about it when tuning.
- **Startup time** matters when platforms scale up quickly or scale to zero. Options: **Class Data Sharing** / AOT cache (`-XX:AOTCache`, Java 25), **CRaC** (checkpoint/restore of a warmed-up JVM), or **GraalVM native images**.
- **Virtual threads** (Java 21+) let I/O-heavy services handle many concurrent requests with little memory – a good fit for small cloud instances.

## Practice: fail fast on bad configuration

Configuration from the environment is the most important cloud-native habit. In the exercise, you read and validate settings from a `Map` of environment variables – exactly what you'd pass `System.getenv()` to in production.
