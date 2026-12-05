# Operations runbook

## Health check

```bash
kubectl get applications -n argocd
kubectl get pods,deploy,statefulset,hpa,pdb -n platform-prod
curl -f https://PROD_INGRESS_HOST/healthz
```

## Controlled deployment

1. Confirm tests and all scans succeeded for the image tag.
2. Promote only image tags in the config repository.
3. Review rendered Helm/Kustomize diffs and secret references.
4. Merge; watch Argo CD health/sync, rollout, and application logs.

## Rollback

Revert the config commit and wait for Argo CD. If an Argo App is unhealthy because a schema changed incompatibly, restore compatibility before rolling application images back. Kubernetes rollout rollback alone is not source-of-truth rollback and self-heal will undo it.

## Incident first steps

- Suspend automated sync only to stop a confirmed bad desired-state update.
- Preserve Argo events, pod logs, registry metadata, CI job trace, and Git diff.
- Rotate exposed secrets; do not print them while diagnosing.
- Communicate affected environment and blast radius.
- Record time to detect, isolate, restore, and complete remediation.
