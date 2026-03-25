# E-commerce Microservices Platform

A production-grade, event-driven microservices platform built with Spring Boot 3.x, Spring Cloud, Apache Kafka, and Docker/Kubernetes.

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│            API Gateway  (Spring Cloud Gateway :8080)        │
├──────────────────────┬──────────────────────────────────────┤
│  Service Discovery   │  Config Server  │  Distributed Trace │
│  (Eureka :8761)      │  (:8888)        │  (Zipkin :9411)    │
├──────────────────────┴──────────────────────────────────────┤
│  Product :8081 │ Order :8082 │ Payment :8083 │ User :8084   │
│  Inventory :8085           │ Notification :8086             │
├─────────────────────────────────────────────────────────────┤
│                   Apache Kafka Cluster                      │
└─────────────────────────────────────────────────────────────┘
```

## Quick Start

```bash
# 1. Clone and navigate

# 2. Start all infrastructure + services

# 3. Verify services



 Services

| Service | Port | Description |
|---------|------|-------------|
| API Gateway | 8080 | Edge routing, auth, rate limiting |
| Eureka | 8761 | Service discovery |
| Config Server | 8888 | Centralised configuration |
| Product Service | 8081 | Catalogue, search |
| Order Service | 8082 | Order processing, Saga |
| Payment Service | 8083 | Payments, refunds |
| User Service | 8084 | Auth, JWT |
| Inventory Service | 8085 | Stock management |
| Notification Service | 8086 | Email/SMS/Push |


## Tech Stack

- **Java 17** + Spring Boot 3.x
- **Spring Cloud** Gateway, Config, Sleuth, Eureka, OpenFeign
- **Apache Kafka** 3.x for async events
- **Resilience4j** circuit breaker, retry, rate limiter
- **Saga Pattern** for distributed transactions
- **PostgreSQL** (database-per-service)
- **Redis** for caching & sessions
- **Docker** + **Kubernetes** + **Helm**
- **Prometheus** + **Grafana** + **ELK** for observability
# E-commerce Microservices Platform

A production-grade, event-driven microservices platform built with Spring Boot 3.x, Spring Cloud, Apache Kafka, and Docker/Kubernetes.

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│            API Gateway  (Spring Cloud Gateway :8080)        │
├──────────────────────┬──────────────────────────────────────┤
│  Service Discovery   │  Config Server  │  Distributed Trace │
│  (Eureka :8761)      │  (:8888)        │  (Zipkin :9411)    │
├──────────────────────┴──────────────────────────────────────┤
│  Product :8081 │ Order :8082 │ Payment :8083 │ User :8084   │
│  Inventory :8085           │ Notification :8086             │
├─────────────────────────────────────────────────────────────┤
│                   Apache Kafka Cluster                      │
└─────────────────────────────────────────────────────────────┘
```

## Quick Start

```bash
# 1. Clone and navigate

# 2. Start all infrastructure + services

# 3. Verify services



 Services

| Service | Port | Description |
|---------|------|-------------|
| API Gateway | 8080 | Edge routing, auth, rate limiting |
| Eureka | 8761 | Service discovery |
| Config Server | 8888 | Centralised configuration |
| Product Service | 8081 | Catalogue, search |
| Order Service | 8082 | Order processing, Saga |
| Payment Service | 8083 | Payments, refunds |
| User Service | 8084 | Auth, JWT |
| Inventory Service | 8085 | Stock management |
| Notification Service | 8086 | Email/SMS/Push |


## Tech Stack

- **Java 17** + Spring Boot 3.x
- **Spring Cloud** Gateway, Config, Sleuth, Eureka, OpenFeign
- **Apache Kafka** 3.x for async events
- **Resilience4j** circuit breaker, retry, rate limiter
- **Saga Pattern** for distributed transactions
- **PostgreSQL** (database-per-service)
- **Redis** for caching & sessions
- **Docker** + **Kubernetes** + **Helm**
- **Prometheus** + **Grafana** + **ELK** for observability
