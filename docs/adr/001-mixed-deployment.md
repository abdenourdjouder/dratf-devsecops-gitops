# ADR 001: Mixed Helm and native Kustomize delivery

## Status

Accepted.

## Context

The laboratory must teach two production-grade GitOps delivery techniques without hiding either behind an umbrella abstraction.

## Decision

Frontend, payment, member, notification, and MySQL are independent Helm charts. Order service uses native manifests in `kubernetes/order-service` with DEV/PROD Kustomize overlays. Argo CD represents both techniques as first-class Applications.

## Consequences

- Image and runtime settings share schema concepts but live in chart values or overlay image directives as appropriate.
- Operators must know which path owns an object and avoid duplicate Helm/YAML ownership.
- Validation must lint/render each chart and each overlay separately.
- The mixed model intentionally remains visible in repository structure, Argo labels, and interview guidance.
