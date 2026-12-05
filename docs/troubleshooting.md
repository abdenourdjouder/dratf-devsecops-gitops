# Troubleshooting

## Argo CD remains Unknown or OutOfSync

- Validate repository credentials and replace GitLab placeholders.
- Check ApplicationSet controller logs and `kubectl describe application <name> -n argocd`.
- Ensure target release path exactly matches `helm/charts/<component>` or the order overlay.
- Read the project `sourceRepos` and `destinations`; authorization failures are intentional, not bypasses.

## Pods wait on secrets

```bash
kubectl get secret database-credentials -n platform-dev
kubectl describe pod <pod> -n platform-dev
```

Expected keys are `database`, `username`, `password`, and `root-password` for MySQL; consumers use the two account keys. Ensure the secret exists in both namespaces.

## MySQL PVC pending

Replace storage class placeholders with an available StorageClass and check provisioner events. DEV and PROD intentionally never guess your cluster implementation.

## Frontend gets 502

Verify backend Services are named `member-service`, `payment-service`, `order-service`, and `notification-service` in the same namespace. The Nginx reverse proxy and Argo/Helm service names must align.

## Readiness never succeeds

For Java, test `/actuator/health/readiness` and database DNS/credentials. MySQL must complete init scripts before the consumers become ready. Check NetworkPolicy if DNS or port 3306 is blocked.

## Helm template failure

Run `helm lint` and `helm template` for both DEV and PROD values. Do not debug by editing generated output: fix the chart source or values contract.

## CI cannot push a promotion

Verify `GITOPS_REPOSITORY`, masked/protected `GITOPS_WRITE_TOKEN`, branch/environment protections, and the token's repository scope. The job intentionally creates a branch and requires a reviewed MR rather than pushing a protected default branch.
