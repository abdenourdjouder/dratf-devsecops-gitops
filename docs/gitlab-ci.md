# GitLab CI/CD

GitLab is the source of truth for build, scan, publish, and promotion. The pipeline stages are:

1. `validate`: parse YAML/JSON/XML and render/lint infrastructure when tools are present.
2. `test`: backend Maven and frontend Vitest/Vite jobs.
3. `scan`: Gitleaks, Trivy filesystem vulnerability/misconfiguration/secret checks.
4. `publish`: Kaniko builds each application without privileged Docker-in-Docker.
5. `gitops`: manual DEV branch or production tag promotion updates tags on a branch and pushes for review/MR.

SonarQube runs in the optional `quality` stage when `RUN_SONAR=true`; define `SONAR_HOST_URL` and a masked `SONAR_TOKEN` as protected variables. A disabled optional analyzer must not be mistaken for an active quality gate when an organization has not completed Sonar onboarding.

## Required protected variables

- `GITOPS_WRITE_TOKEN`: masked, protected, read_repository/write_repository limited token.
- `GITOPS_REPOSITORY`: authenticated config repository URL.
- GitLab registry credentials are provided by the CI runner (`CI_REGISTRY_*`).

No job runs `kubectl apply` or contains a Kubernetes credential. A merge/review of the promotion branch is the hand-off to Argo CD.

## Hardening

- Pin job images to explicit versions.
- Mark registry/config tokens masked and protected; scope them to the least possible projects.
- Require manual approval and environment protections for production promotion.
- Preserve reports/artifacts and enforce a rule that HIGH/CRITICAL findings block default-branch publication.
- Use an isolated runner with ephemeral workspaces for untrusted merge-request workloads.
- Extend SAST with GitLab Ultimate or a vetted Semgrep job; this lab's baseline includes source, secrets, dependencies, images, and manifest checks.

GitHub Actions checks are independently useful for public collaboration but cannot publish registry images. The mirror workflow uses `contents: read`, does not persist checkout credentials, is owner-gated, and uses an environment-protected token.
