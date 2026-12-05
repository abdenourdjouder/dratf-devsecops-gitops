# Helm delivery

Five independent charts live in `helm/charts`:

- `frontend`
- `member-service`
- `payment-service`
- `notification-service`
- `mysql`

Each application chart has release-specific `values-dev.yaml` and `values-prod.yaml`, helpers, ServiceAccount, Deployment, Service, ConfigMap, ingress, PDB/HPA, NetworkPolicy, health probes, resource limits, non-root contexts, and existing-secret references. MySQL uses a StatefulSet with a PVC and initialization ConfigMap.

## Test a chart

```bash
helm lint helm/charts/member-service
helm template member-service helm/charts/member-service -f helm/charts/member-service/values-dev.yaml
```

## Secret contract

Database consumers require `database-credentials` with keys `username` and `password`. MySQL additionally requires `database` and `root-password`. Use an External Secrets Operator, Sealed Secrets, or another platform-approved controller; do not set actual values in Git.

## Upgrades and rollback

```bash
helm history member-service -n platform-dev
helm upgrade member-service helm/charts/member-service -n platform-dev -f ... --atomic --cleanup-on-fail
helm rollback member-service REVISION -n platform-dev
```

Rollback changes the deployed runtime revision, not the GitOps desired state. In Argo CD mode, revert the config commit first so self-healing cannot reapply the faulty revision.

Order service is not and must not become an umbrella-chart dependency. Its only lifecycle is `kubernetes/order-service` plus Kustomize.
