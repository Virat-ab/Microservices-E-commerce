#!/bin/bash
set -e

echo "================================================"
echo "  Building E-Commerce Microservices Platform"
echo "================================================"

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo ""
echo "► Building common library..."
cd common/common-lib && mvn clean install -DskipTests -q && cd "$ROOT_DIR"

SERVICES=(service-discovery config-server api-gateway product-service order-service payment-service user-service inventory-service notification-service)

for svc in "${SERVICES[@]}"; do
  echo "► Building $svc..."
  cd "$svc" && mvn clean package -DskipTests -q && cd "$ROOT_DIR"
done

echo ""
echo "► Building Docker images..."
for svc in "${SERVICES[@]}"; do
  echo "  docker build -t ecommerce/$svc:1.0.0 ./$svc"
  docker build -t "ecommerce/$svc:1.0.0" "./$svc" --quiet
done

echo ""
echo "✅ All services built successfully!"
echo "   Run: docker-compose -f infrastructure/docker-compose.yml up -d"
