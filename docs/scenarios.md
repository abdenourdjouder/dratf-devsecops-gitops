# Lab scenarios

## 1. Deploy an image to DEV

Publish through GitLab, run tests/scans, trigger the manual promotion, review its branch, merge the image-tag update, and wait for Argo CD. Verify rollout, health, and UI data. No `kubectl apply` is required for the normal path.

## 2. Add a Helm value safely

Edit a single chart and both environment values, lint/template it, run `make validate`, then let the ApplicationSet reconcile. Confirm only that component becomes OutOfSync.

## 3. Patch the native order deployment

Change a base or `dev`/`prod` overlay, render both overlays, and validate that no Helm chart changed. Demonstrate Argo CD labels `deployment-method: native-kustomize`.

## 4. Secret rotation

Rotate the external secret in DEV, restart affected workloads, verify readiness, then repeat through an audited production process. Git history should show only a reference or secret-store version, not a value.

## 5. Inject a pipeline blocker

Pin an intentionally vulnerable dependency in a throwaway branch and observe Trivy blocking. Revert rather than adding a broad ignore. Valid exceptions require an owner, expiry, and ticket in the ignore policy.

## 6. Test recovery

1. Break readiness through an invalid tag.
2. Let Argo CD mark the app unhealthy.
3. Revert the Git commit (not the cluster).
4. Confirm self-heal restores the service and record the timeline.

For MySQL, restore a tested backup into a disposable environment before failover. StatefulSet pod restart is not a database backup.
