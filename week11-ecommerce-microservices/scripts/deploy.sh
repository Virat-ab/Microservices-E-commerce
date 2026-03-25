#!/bin/bash
set -e

NAMESPACE=${1:-ecommerce}
ENVIRONMENT=${2:-staging}

echo "================================================"
echo "  Deploying to Kubernetes (env: $ENVIRONMENT)"
echo "================================================"

# Apply namespaces
kubectl apply -f infrastructure/k8s/namespaces.yaml

# Apply configs and secrets
kubectl apply -f infrastructure/k8s/configmaps.yaml -n "$NAMESPACE"
kubectl apply -f infrastructure/k8s/secrets.yaml -n "$NAMESPACE"

# Deploy via Helm
helm upgrade --install ecommerce-platform infrastructure/k8s/helm \
  --namespace "$NAMESPACE" \
  --values infrastructure/k8s/helm/values.yaml \
  --set global.environment="$ENVIRONMENT" \
  --wait --timeout 10m

echo ""
echo "✅ Deployment complete!"
kubectl get pods -n "$NAMESPACE"
