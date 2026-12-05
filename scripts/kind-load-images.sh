#!/usr/bin/env bash
set -euo pipefail
for component in frontend member-service payment-service order-service notification-service; do
  image="local/$component:dev"
  docker inspect "$image" >/dev/null 2>&1 || { echo "missing $image; run make build"; exit 1; }
  kind load docker-image "$image" --name platform-devsecops
done
