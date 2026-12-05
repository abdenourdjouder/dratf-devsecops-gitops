# Argo CD GitOps

## Resources

- `argocd/project/platform-project.yaml`: destination/repository allow-list, namespaced kinds, and project roles.
- `argocd/apps/helm-applicationset.yaml`: a 5 component × 2 environment matrix of independent Helm Applications.
- `argocd/apps/order-service-dev.yaml` and `...-prod.yaml`: explicit native Kustomize Applications.
- `argocd/app-of-apps.yaml`: root application that reconciles all child application definitions.
- `argocd/rbac/argocd-rbac-cm.yaml`: read/sync roles with deny-by-default policy.

All child repository paths match the source tree exactly. Replace `GITLAB_HOST` and `GITLAB_GROUP` in a private config repository or inject those files during controlled onboarding.

## Bootstrap order

1. Install Argo CD.
2. Create repository credentials through Argo CD/External Secrets (never in this repository).
3. Apply the AppProject, then the root Application and RBAC ConfigMap.
4. Confirm Argo CD creates `platform-dev` and `platform-prod` Applications.
5. Provision database/image-pull secrets in each namespace before workloads become ready.

## Sync safety

Use automated sync with prune/self-heal after the repository has branch protection, a required review, manifest linting, and image scans. Cluster-scoped resources are excluded from the project. Project permissions can sync applications but cannot create projects or access clusters outside the two namespaces.

## App of Apps caveat

Deleting the root can cascade deletion through its finalizer. Keep the finalizer for GitOps ownership, but test deletion semantics in a disposable cluster and protect the Argo CD namespace with organizational controls.
