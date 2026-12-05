# Kubernetes and Kustomize

## Baseline controls

Workloads use non-root service identities, disable token automount, drop Linux capabilities, prevent privilege escalation, use `RuntimeDefault` seccomp, declare resources, and expose liveness/readiness/startup probes. Native namespaces apply restricted Pod Security admission labels. Helm namespaces are created during Argo CD sync and should have the same labels applied by cluster policy.

NetworkPolicies permit only namespace-local workload access plus cluster DNS and the explicit application/database ports. Verify that the selected CNI enforces NetworkPolicy before relying on it.

## Native order service

The order service is intentionally rendered from plain Kubernetes:

```text
kubernetes/order-service/
├── base/
└── overlays/
    ├── dev/
    └── prod/
```

Overlays change namespace, image tag, replicas, and resources without changing the base. Render and inspect:

```bash
kubectl kustomize kubernetes/order-service/overlays/dev
kubectl diff -k kubernetes/order-service/overlays/dev
```

## Shared dependencies

Every service expects a same-namespace `mysql` Service and `database-credentials` Secret. Helm owns MySQL's StatefulSet, PVC, Service, init schema, and service identity. Kustomize only owns order-service and consumes the dependencies.

## Operational checks

```bash
kubectl get app -n argocd
kubectl get deploy,statefulset,svc,pods,pvc -n platform-dev
kubectl get networkpolicy,pdb,hpa -n platform-dev
kubectl rollout status deploy/order-service -n platform-dev
```
