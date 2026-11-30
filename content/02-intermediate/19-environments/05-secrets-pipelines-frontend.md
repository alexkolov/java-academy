---
title: Secrets, Pipelines and the Frontend
minutes: 9
summary: |-
  - **Secrets** (passwords, API keys, certificates) never go into Git – not in code, not in `application-prod.yaml`, not "temporarily". They come from a **vault** at runtime.
  - Kubernetes Secrets are only base64-encoded; real protection comes from encryption at rest, access control or an external vault (HashiCorp Vault, Azure Key Vault, AWS Secrets Manager).
  - A **pipeline** promotes one artifact through the environments: build and test once, then deploy the same image digest to test, staging and – after approval – production.
  - Per-environment settings live next to the deployment (Helm values, Kustomize overlays, a GitOps repository), not in the image.
  - Frontends have environments too: Angular's `environment.ts` is fixed at **build time**; for "build once" load a **runtime** `config.json` instead.
quiz:
  - question: A colleague commits the production database password and removes it in the next commit. Is the problem solved?
    options: [Yes, it's deleted, 'No – it stays in the Git history; rotate the password immediately', Only if the repository is private, Yes if nobody pulled in between]
    answer: 1
    explanation: Git keeps every version. Treat a committed secret as leaked – rotate it, then clean up the history if needed.
  - question: How is a Kubernetes Secret protected by default?
    options: [It is strongly encrypted, 'It is only base64-encoded – protection comes from access control and encryption at rest', It cannot be read by anyone, It is stored in the container image]
    answer: 1
  - question: Your Angular app reads the API URL from `environment.prod.ts`. What does that mean for build once, deploy many?
    options: [Nothing – it works the same, 'The URL is compiled in, so you need one build per environment unless you load the configuration at runtime', Angular cannot call APIs, The URL is read from the server's environment variables]
    answer: 1
---

# Secrets, Pipelines and the Frontend

Configuration that differs per environment comes in two kinds: ordinary settings such as URLs and limits, and **secrets** – the database password, the client secret for the identity provider, the key for the payment API. This lesson covers how secrets reach your app, how a pipeline moves a release through the environments, and what all of this means for the frontend.

## Secrets never live in Git

Repositories are cloned to laptops, build servers and backups, and the history keeps every version forever. A secret that was committed once must be treated as leaked – even if the next commit removed it. So:

- **No secrets in code or config files in Git** – `application-prod.yaml` contains `spring.datasource.url`, but not the password.
- **Locally**, use dummy values or a `.env` file that is in `.gitignore`.
- **In real environments**, the secret comes from a **secrets store** at runtime and reaches the app as an environment variable or a mounted file.
- **Scan for leaks**: tools like Gitleaks or GitHub secret scanning block pushes that contain keys.
- **Rotate** regularly, and immediately after a leak – ideally without a redeployment.

| Store | Typical setup |
|---|---|
| **HashiCorp Vault** | Common in banks on premises; Spring Cloud Vault reads secrets directly, dynamic database credentials possible |
| **Azure Key Vault / AWS Secrets Manager / Google Secret Manager** | Managed services in the respective cloud |
| **Kubernetes Secrets** | Passed to pods as variables or files; often filled from a vault by the *External Secrets Operator* |
| **CI/CD secrets** (GitHub Actions, GitLab) | For the pipeline itself, e.g. registry credentials – not for the app's runtime secrets |

> [!WARNING]
> A Kubernetes Secret is **base64-encoded, not encrypted**. Anyone who can read it in the namespace sees the password. Protect it with strict access rules (RBAC), encryption at rest – or keep the real value in a vault.

Secrets also leak through logs. Logging the effective configuration at startup is useful, but mask anything that looks like a credential:

::tryit{env-secret-masking}

Spring Boot Actuator does the same: `/actuator/env` shows `******` for keys containing `password`, `secret`, `key` or `token`.

## Promotion through a pipeline

The pipeline from the deployment chapter grows a stage per environment. A typical setup for a claims service:

```yaml
# a simplified GitHub Actions workflow
jobs:
  build:                                   # once per commit
    steps:
      - run: ./mvnw --batch-mode verify    # compile, unit and integration tests
      - run: docker build -t registry.example.com/claims:${{ github.sha }} .
      - run: docker push registry.example.com/claims:${{ github.sha }}

  deploy-test:
    needs: build
    environment: test                      # credentials for the test cluster
    steps:
      - run: helm upgrade claims ./chart -f values-test.yaml --set image.tag=${{ github.sha }}

  deploy-staging:
    needs: deploy-test
    environment: staging
    steps:
      - run: helm upgrade claims ./chart -f values-staging.yaml --set image.tag=${{ github.sha }}

  deploy-prod:
    needs: deploy-staging
    environment: production                # protected: requires approval by a reviewer
    steps:
      - run: helm upgrade claims ./chart -f values-prod.yaml --set image.tag=${{ github.sha }}
```

Notice what changes from job to job: the target environment and its values file. The **image tag stays the same** – the image is built exactly once. GitHub *environments* (or GitLab's equivalent) hold the credentials per environment and enforce the four-eyes approval before production.

Many banks use **GitOps** instead: the pipeline only writes the new image version into a deployment repository with one folder per environment, and a tool like Argo CD or Flux applies it to the cluster. Promotion to production is then a reviewed pull request – an audit trail for free.

## Environments in the frontend

Consultants often build the Angular frontend as well, and it has the same problem: the API URL, the identity provider and feature flags differ per environment. Angular's built-in solution is a file per environment that is swapped **at build time**:

```text
// src/environments/environment.prod.ts – replaced via angular.json "fileReplacements"
export const environment = {
  apiUrl: 'https://api.versicherung.example/claims',
  oidcIssuer: 'https://login.versicherung.example/realms/customers',
};
```

That's simple, but it means one build per environment – the production bundle was never tested in staging. The common alternative is **runtime configuration**: the app is built once and loads a small JSON file at startup, which each environment provides (a ConfigMap mounted into the web server container, for example):

```json
{
  "apiUrl": "https://api.staging.versicherung.example/claims",
  "oidcIssuer": "https://login.staging.versicherung.example/realms/customers",
  "features": { "onlineClaimsForm": true }
}
```

Either way: the frontend runs in the user's browser, so **everything in its configuration is public**. API keys or client secrets never belong there – the frontend authenticates the user (OIDC with PKCE), and secrets stay in the backend.

## Checklist for a new service

- The same artifact runs in every environment; the profile and settings come from outside.
- Every setting has a safe default or is required and validated at startup.
- Secrets come from a vault, are masked in logs and can be rotated.
- The pipeline builds once, promotes the same image and requires an approval for production.
- Test environments use synthetic or anonymised data, and their credentials can't reach production.
