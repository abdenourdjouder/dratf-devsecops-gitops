# Quick start

## Local containers

```bash
cp .env.example .env
$EDITOR .env
make compose-up
make smoke
make compose-logs
```

`docker compose` builds every service and waits for MySQL. Data persists in the `mysql-data` volume. Run `make compose-clean` for a destructive local reset.

## Source development

```bash
mvn -f application/backend/pom.xml test
cd application/frontend && npm ci && npm test && npm run build
```

Frontend dev mode requires updating its reverse-proxy destinations or using the compose-built frontend. The lab deliberately keeps one browser origin.

## Kind deployment

1. Build images with `make build`, then load them with `scripts/kind-load-images.sh`.
2. Replace storage class values (`standard` is common for Kind) and ingress host.
3. Create namespaces and local-only database secrets from `kubernetes/platform/*.example.yaml` after replacing placeholders.
4. Install independent releases:

```bash
LOCAL_IMAGES=true scripts/install-local.sh dev
```

Argo CD production operation does not use the direct installation script; that script exists only for local diagnosis.

## Argo CD bootstrap

Apply `argocd/project/platform-project.yaml`, then `argocd/app-of-apps.yaml` in an Argo CD installation that can read the private GitLab repository. Set repository credentials through Argo CD's secret mechanism. The App-of-Apps owns the ApplicationSet and two Kustomize Applications. See `docs/argocd.md`.
