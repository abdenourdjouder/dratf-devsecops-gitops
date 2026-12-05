#!/usr/bin/env bash
set -euo pipefail
kind create cluster --name platform-devsecops --config kubernetes/kind-config.yaml
