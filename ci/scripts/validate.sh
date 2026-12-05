#!/usr/bin/env bash
set -euo pipefail
python3 ci/scripts/validate_yaml.py
for file in compose.yaml argocd/*.yaml argocd/apps/*.yaml argocd/project/*.yaml argocd/rbac/*.yaml kubernetes/order-service/base/*.yaml; do
  test -s "$file"
done
for chart in helm/charts/*; do
  test -f "$chart/Chart.yaml"
  test -f "$chart/values-dev.yaml"
  test -f "$chart/values-prod.yaml"
  test -f "$chart/templates/_helpers.tpl"
done
if command -v helm >/dev/null 2>&1; then
  for chart in helm/charts/*; do
    helm lint "$chart"
    helm template check "$chart" -f "$chart/values-dev.yaml" >/dev/null
    helm template check "$chart" -f "$chart/values-prod.yaml" >/dev/null
  done
fi
if command -v kubectl >/dev/null 2>&1; then
  kubectl kustomize kubernetes/order-service/overlays/dev >/dev/null
  kubectl kustomize kubernetes/order-service/overlays/prod >/dev/null
fi
printf 'Static validation passed.
'
