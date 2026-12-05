# DevSecOps security controls

## Supply chain

- Multi-stage builds remove build tools from production images.
- Runtime users are non-root; Linux privileges are dropped and service-account tokens are not mounted.
- CI uses immutable tags for published builds and scans HIGH/CRITICAL image vulnerabilities before promotion.
- GitHub checkout is pinned by commit SHA. GitLab job images and application base images use explicit versions.
- Gitleaks runs with redaction; Trivy checks filesystem and images with failures promoted to policy gates.

## Secrets

No committed password, kubeconfig, registry token, TLS key, Sonar token, or cloud credential is accepted. `.env.example`, Kubernetes example files, and GitOps files contain unmistakable placeholders only. Replace them through CI protected variables, External Secrets, Sealed Secrets, or a vault-backed secret store. Rotate any accidental secret immediately and remove it from history only after rotation; history rewriting is not a substitute for revocation.

## Runtime hardening

- Restricted Pod Security labels, `runAsNonRoot`, seccomp, read-only roots, resource limits, and no privilege escalation.
- Startup/liveness/readiness probes ensure controlled traffic and recovery.
- NetworkPolicies limit ingress and application/database egress while allowing DNS.
- Nginx sends CSP, `X-Content-Type-Options`, frame, and referrer headers and suppresses version tokens.
- MySQL accepts an existing secret; no root port or Ingress is exposed.

## Identity and authorization

CI does not deploy. Argo CD is destination- and source-limited. Argo CD roles can read or sync, with `role:readonly` as the baseline. Human and group mapping should come from an enterprise SSO provider. Separate deployer groups and protect `platform-prod` at the GitLab environment, Argo CD, and repository review layers.

## Threats and mitigations

| Threat | Prevention | Detection/response |
| --- | --- | --- |
| Dependency compromise | pinned builds, scans, review updates | revoke cache/artifact, rebuild clean |
| Compromised CI | short-lived protected variables, isolated runners, no cluster token | audit jobs, rotate variables, freeze promotion |
| Malicious image | registry signing (recommended extension), digest promotion | Argo/registry policy, rollback tag commit |
| Pod breakout | seccomp, restricted admission, dropped capabilities | admission/audit logs, node isolation |
| Database exfiltration | secret manager, NetworkPolicy, no public Service | MySQL audit/access logs, secret rotation |
| GitOps drift | automated self-heal/prune and protected branches | OutOfSync alerts, freeze sync and investigate |

Image signing, SBOM attestation, admission policy verification, and automatic digest updates are production next steps and should be added according to the chosen Sigstore/Cosign and policy engine governance model.
