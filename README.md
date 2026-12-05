# dratf-devsecops-gitops

## Platform DevSecOps GitOps Laboratory

A runnable reference platform combining a React dashboard, four Spring Boot services, MySQL, independent Helm releases, a native Kustomize order-service deployment, and Argo CD. GitLab is the delivery/GitOps source of truth; GitHub is limited to public hosting, pull-request validation, and an optional protected mirror workflow.

## Repository map

- `application/frontend`: React/Vite web UI served by unprivileged Nginx.
- `application/backend/{member,payment,order,notification}-service`: independently buildable Spring Boot services.
- `application/database`: MySQL initialization.
- `helm/charts`: independent charts for frontend, member, payment, notification, and MySQL.
- `kubernetes/order-service`: the deliberately native-YAML/Kustomize deployment path for order-service.
- `argocd`: App of Apps, ApplicationSet, AppProject, and least-privilege RBAC.
- `.gitlab-ci.yml`: validation, tests, secret/SCA/misconfiguration scanning, image publication, and GitOps promotion.
- `.github/workflows`: read-only CI and controlled GitHub-to-GitLab mirroring.
- `docs`: architecture, operations, security, interview, and recovery guidance.

## Start locally

Prerequisites: Docker, Docker Compose, Java 17, Node 22, Maven 3.9, and (for Kubernetes) Helm/kubectl/kustomize.

```bash
cp .env.example .env
# replace all values in .env for a local-only environment
make compose-up
curl http://localhost:8080/healthz
```

The UI is available at `http://localhost:8080`. Service APIs are `/api/members`, `/api/payments`, `/api/orders`, and `/api/notifications`.

## Validate

```bash
make test       # Maven and frontend tests
make validate   # syntax, chart lint/template, and Kustomize
make render     # all DEV/PROD rendered manifests under rendered/
```

## Delivery model

| Component | Delivery mechanism |
| --- | --- |
| Frontend, member, payment, notification, MySQL | Independent Helm charts |
| Order service | Native Kubernetes manifests + Kustomize |

Argo CD never receives direct Kubernetes credentials from CI. The pipeline publishes immutable images, then opens a protected GitOps promotion branch; Argo CD reconciles a reviewed config repository. This intentionally demonstrates two deploy techniques without mixing their lifecycle ownership.

Before Kubernetes use, replace every marker under `config/parameters.env.example` and provision `database-credentials` from a protected secret manager. No committed manifest contains a production credential.

See [docs/quickstart.md](docs/quickstart.md), [docs/architecture.md](docs/architecture.md), and [docs/security.md](docs/security.md).
