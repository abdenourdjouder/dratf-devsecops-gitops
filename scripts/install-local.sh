#!/usr/bin/env bash
set -euo pipefail
environment="${1:-dev}"
case "$environment" in dev|prod) ;; *) echo "dev or prod required"; exit 2;; esac
namespace="platform-$environment"
for chart in mysql member-service payment-service notification-service frontend; do
  image_args=()
  if [[ "${LOCAL_IMAGES:-false}" == "true" && "$chart" != "mysql" ]]; then
    image_args=(--set "image.repository=local/$chart" --set image.tag=dev)
  fi
  helm upgrade --install "$chart" "helm/charts/$chart" --namespace "$namespace" --create-namespace -f "helm/charts/$chart/values-$environment.yaml" "${image_args[@]}" --wait --timeout 5m
done
kubectl apply -k "kubernetes/order-service/overlays/$environment"
if [[ "${LOCAL_IMAGES:-false}" == "true" ]]; then
  kubectl -n "$namespace" set image deployment/order-service order-service=local/order-service:dev
fi
