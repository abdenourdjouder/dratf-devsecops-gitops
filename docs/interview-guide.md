# Interview guide

## Architecture questions

- **Why microservices?** Independent deployment domains, but this lab accepts a shared lab database and synchronous same-origin UI for operational simplicity. Explain the production migration to independent schemas/contracts.
- **Why Helm for five components and YAML for order?** Helm demonstrates reusable parametrization and lifecycle controls; Kustomize demonstrates strategic patches and declarative overlays without templating.
- **Why App of Apps plus ApplicationSet?** A root application manages Argo objects; ApplicationSet calculates repeated component/environment Applications; explicit order Apps expose the second delivery path.
- **Why not deploy in CI?** Separating build credentials from cluster credentials reduces blast radius and gives Git an auditable desired state.

## Security questions

Use the threat table in `docs/security.md`: describe identity, prevention, detection, and recovery. Mention that “scanning present” is not “risk absent.” Discuss false-positive governance, secret revocation, protected runners, SBOM/attestation, runtime admission, egress, and backup tests.

## Reliability questions

- Probes separate startup, process liveness, and dependency-sensitive readiness.
- PDB/HPA complement resource requests and scaling metrics; they do not replace capacity planning.
- StatefulSet/PVC persist data but backups and restore drills determine recoverability.
- Argo self-heal responds to drift; freeze operations and revert Git when the desired state itself is wrong.

## Operations scenario

Narrate: failing pipeline scanner → block image publish → fix dependency → publish immutable tag → update config branch → reviewed merge → Argo diff/sync → rollout/health → dashboard verification. Keep application logic, package publication, desired-state promotion, and reconciliation as distinct controls.

## Trade-offs to acknowledge

The demo permits unauthenticated lab APIs, uses shared MySQL, has a browser-to-services BFF through Nginx, and leaves signing/admission verification as a documented production extension. These are explicit lab boundaries, not accidental claims of production readiness.
