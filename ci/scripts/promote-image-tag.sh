#!/usr/bin/env bash
set -euo pipefail
environment="${1:?usage: promote-image-tag.sh dev|prod IMAGE_TAG}"
tag="${2:?usage: promote-image-tag.sh dev|prod IMAGE_TAG}"
case "$environment" in dev|prod) ;; *) echo "unsupported environment" >&2; exit 2;; esac
: "${GITOPS_REPOSITORY:?set a protected GitOps repository URL}"
: "${GITOPS_WRITE_TOKEN:?set a protected GitOps write token variable}"

work=".gitops-promotion"
rm -rf "$work"
auth=$(printf 'oauth2:%s' "$GITOPS_WRITE_TOKEN" | base64 -w 0)
git -c http.extraHeader="AUTHORIZATION: Basic $auth" clone --quiet "$GITOPS_REPOSITORY" "$work"
cd "$work"
git checkout -b "promote/${tag}-${environment}" 2>/dev/null || git checkout "promote/${tag}-${environment}"
for chart in frontend member-service payment-service notification-service; do
  sed -i -E "s/(^[[:space:]]*tag:[[:space:]]*).*/\1${tag}/" "helm/charts/$chart/values-${environment}.yaml"
done
sed -i -E "s/(newTag:[[:space:]]*).*/\1${tag}/" "kubernetes/order-service/overlays/${environment}/kustomization.yaml"
git add .
git -c user.name=platform-ci -c user.email=platform-ci@example.invalid commit -m "chore($environment): promote images to $tag"
git -c http.extraHeader="AUTHORIZATION: Basic $auth" push origin "HEAD:refs/heads/promote/${tag}-${environment}"
printf 'Promotion branch pushed; create a reviewed merge request in GitLab. No kubectl was run.\n'
