# Deployment Guide

## Prerequisites

- Docker 24+ and Docker Compose v2
- Java 17+
- Maven 3.9+
- Kubernetes 1.28+ (for production)
- Helm 3.12+

## Local Development

### 1. Start infrastructure only

```bash
docker-compose -f infrastructure/docker-compose.yml up -d \
  zookeeper kafka redis postgres-product postgres-order postgres-payment postgres-user postgres-inventory
```

### 2. Build and run services locally

```bash
# Build common lib first
cd common/common-lib && mvn install -DskipTests

# Run any service
cd product-service && mvn spring-boot:run
```

### 3. Full stack with Docker Compose

```bash
./scripts/build-all.sh
docker-compose -f infrastructure/docker-compose.yml up -d
```

### 4. Verify everything is running

```bash
# Eureka dashboard
open http://localhost:8761

# API Gateway health
curl http://localhost:8080/actuator/health

# Test product API
curl http://localhost:8080/api/products
```

## Production Kubernetes Deployment

### 1. Build and push images

```bash
./scripts/build-all.sh
docker push ecommerce/product-service:1.0.0
# ... repeat for all services
```

### 2. Deploy to K8s

```bash
./scripts/deploy.sh ecommerce production
```

### 3. Monitor

```bash
kubectl get pods -n ecommerce
kubectl logs -f deployment/product-service -n ecommerce
kubectl port-forward svc/grafana 3000:3000 -n ecommerce-monitoring
```

## Environment Variables Reference

| Variable | Default | Description |
|----------|---------|-------------|
| `EUREKA_SERVER` | `http://localhost:8761/eureka/` | Service discovery URL |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka brokers |
| `DB_HOST` | `localhost` | Database host |
| `DB_USER` | varies | Database username |
| `DB_PASSWORD` | varies | Database password |
| `REDIS_HOST` | `localhost` | Redis host |
| `JWT_SECRET` | — | JWT signing key (32+ chars) |

## Troubleshooting

**Services not registering with Eureka:**
```bash
curl http://localhost:8761/eureka/apps
# Check EUREKA_SERVER env var in each service
```

**Kafka consumer lag:**
```bash
# Open Kafka UI at http://localhost:8090
# Check consumer group offsets
```

**Circuit breaker open:**
```bash
curl http://localhost:8080/actuator/circuitbreakers
# Check fallback responses
```
