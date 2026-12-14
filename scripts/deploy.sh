#!/usr/bin/env bash
# Usage: scripts/deploy.sh <staging|prod> <image-tag>
# Production requires CONFIRM_PROD=yes, which only a human should ever set.
set -euo pipefail

ENV="${1:?usage: deploy.sh <staging|prod> <image-tag>}"
TAG="${2:?usage: deploy.sh <staging|prod> <image-tag>}"
REGISTRY="${REGISTRY:-ghcr.io/your-org}"
IMAGE="${REGISTRY}/orders-service:${TAG}"

case "$ENV" in
  staging)
    NAMESPACE="orders-staging"
    CONTEXT="${KUBE_CONTEXT_STAGING:-staging}"
    ;;
  prod)
    [ "${CONFIRM_PROD:-}" = "yes" ] || { echo "Refusing prod deploy: set CONFIRM_PROD=yes (human only)." >&2; exit 1; }
    NAMESPACE="orders-prod"
    CONTEXT="${KUBE_CONTEXT_PROD:-prod}"
    ;;
  *)
    echo "Unknown environment: $ENV" >&2
    exit 1
    ;;
esac

echo ">> Building ${IMAGE}"
docker build -t "${IMAGE}" .

echo ">> Pushing ${IMAGE}"
docker push "${IMAGE}"

echo ">> Applying manifests to ${NAMESPACE} (context ${CONTEXT})"
kubectl --context "${CONTEXT}" -n "${NAMESPACE}" apply -f k8s/configmap.yaml -f k8s/service.yaml
sed "s|IMAGE_PLACEHOLDER|${IMAGE}|" k8s/deployment.yaml | kubectl --context "${CONTEXT}" -n "${NAMESPACE}" apply -f -

echo ">> Waiting for rollout"
kubectl --context "${CONTEXT}" -n "${NAMESPACE}" rollout status deployment/orders-service --timeout=180s
echo ">> Done: ${IMAGE} is live in ${NAMESPACE}"
