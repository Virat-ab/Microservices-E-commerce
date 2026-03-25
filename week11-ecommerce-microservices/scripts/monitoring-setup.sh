#!/bin/bash
set -e

echo "Setting up monitoring stack..."

# Start monitoring containers only
docker-compose -f infrastructure/docker-compose.yml up -d prometheus grafana zipkin elasticsearch kibana logstash

echo "Waiting for services to start..."
sleep 15

echo ""
echo "✅ Monitoring stack ready:"
echo "   Grafana:       http://localhost:3000  (admin/admin)"
echo "   Prometheus:    http://localhost:9090"
echo "   Zipkin:        http://localhost:9411"
echo "   Kibana:        http://localhost:5601"
echo "   Kafka UI:      http://localhost:8090"
