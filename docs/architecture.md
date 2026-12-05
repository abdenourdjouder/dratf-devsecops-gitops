# Architecture

```mermaid
flowchart LR
  User -->|HTTPS| Ingress --> Frontend
  Frontend --> Member[Member service]
  Frontend --> Payment[Payment service]
  Frontend --> Order[Order service]
  Frontend --> Notification[Notification service]
  Member --> DB[(MySQL)]
  Payment --> DB
  Order --> DB
  Notification --> DB
  GitLab -->|build, scan, publish| Registry
  GitLab -->|reviewed image tag commit/MR| Config[GitOps config repo]
  Config --> Argo[Argo CD]
  Argo -->|Helm| HelmApps[Frontend / 3 services / MySQL]
  Argo -->|Kustomize| Native[Order service]
```

## Responsibilities and ports

| Component | Responsibility | Port | Deployment |
| --- | --- | ---: | --- |
| Frontend | React operations dashboard and same-origin reverse proxy | 8080 | Helm |
| Member | Member CRUD | 8080 | Helm |
| Payment | Payment records associated with members | 8080 | Helm |
| Notification | Durable notification intent record | 8080 | Helm |
| Order | Order records associated with members | 8080 | Native Kustomize |
| MySQL | Shared lab persistence | 3306 | Helm StatefulSet |

The services are independent builds but share one lab schema to keep local operation simple. Each owns a table and has no database cross-table joins. Production evolution would give each service its own schema or database, migrate with Flyway/Liquibase, and replace synchronous presentation coupling with an API gateway/BFF where useful.

## Trust boundaries

- Public ingress terminates TLS; workloads trust only same-origin routing and namespace-local traffic.
- Images are immutable after publication and are scanned before promotion.
- Secret values cross the cluster boundary through `Secret`/external-secret references, never values files or environment examples.
- Argo CD has a destination-limited AppProject; CI does not hold `kubectl` cluster credentials.
- GitHub has `contents: read` and optional mirror credentials scoped to a protected environment. GitLab is authoritative for CI.

## Why the mixed delivery model

Helm owns release-templating concerns for five components: parameterized values, probes, autoscaling, ingress, and independent release lifecycles. Order service intentionally remains plain YAML under Kustomize to demonstrate overlays, patches, image promotion, and Argo CD reconciliation without a Helm intermediary. No umbrella chart or Argo CD customizations blur this boundary.

## Environments

`platform-dev` favors fast feedback and bounded resources. `platform-prod` defaults to multiple replicas, HPA, PDB, larger MySQL storage, and TLS ingress. Placeholder storage and host values are intentionally never silently usable as production defaults.
