#!/usr/bin/env bash
set -euo pipefail
mkdir -p rendered
for environment in dev prod; do
  for chart in helm/charts/*; do
    name=$(basename "$chart")
    helm template "$name" "$chart" -f "$chart/values-${environment}.yaml" > "rendered/${name}-${environment}.yaml"
  done
  kubectl kustomize "kubernetes/order-service/overlays/${environment}" > "rendered/order-service-${environment}.yaml"
done
