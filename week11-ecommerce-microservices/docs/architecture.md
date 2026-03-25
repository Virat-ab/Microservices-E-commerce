# Architecture Documentation

## System Overview

This platform implements a **microservices architecture** following Domain-Driven Design (DDD) principles with event-driven communication via Apache Kafka.

## Architecture Patterns

### 1. Saga Pattern (Distributed Transactions)

The order placement flow uses the **Choreography-based Saga**:

```
Customer places order
       │
       ▼
[Order Service] ──── OrderCreated ──────────► [Inventory Service]
                                                      │
                    InventoryReserved ◄───────────────┘
                          │
[Payment Service] ◄───────┘
       │
       ├── PaymentCompleted ──► [Order Service] ──► OrderConfirmed
       │
       └── PaymentFailed ──► [Order Service] ──► cancelOrder
                                    │
                                    ├──► [Inventory Service] (ReleaseInventory)
                                    └──► [Notification Service] (OrderCancelled)
```

### 2. Database-per-Service

Each service owns its data and is the single source of truth:

| Service | Database | Port |
|---------|----------|------|
| product-service | productdb (PostgreSQL) | 5432 |
| order-service | orderdb (PostgreSQL) | 5433 |
| payment-service | paymentdb (PostgreSQL) | 5434 |
| inventory-service | inventorydb (PostgreSQL) | 5435 |
| user-service | userdb (PostgreSQL) | 5436 |

### 3. Circuit Breaker (Resilience4j)

Configured at the API Gateway for all downstream services:
- **Failure threshold**: 50% → OPEN
- **Wait in OPEN**: 5-15s (per service sensitivity)
- **Half-open calls**: 3 allowed test calls
- **Fallback**: returns 503 with structured error

### 4. Event-Driven Architecture

**Kafka Topics:**

| Topic | Producers | Consumers |
|-------|-----------|-----------|
| `order-events` | order-service | inventory, notification |
| `payment-events` | payment-service, order-service | order, notification |
| `inventory-events` | inventory-service | order, notification |
| `product-events` | product-service | notification |
| `user-events` | user-service | notification |

All topics: **3 partitions**, **2 replicas**, **7-day retention**.

### 5. Outbox Pattern

To prevent dual-write problems, the Order Service uses an outbox table:
1. Save order + outbox event in one DB transaction
2. A polling job reads the outbox and publishes to Kafka
3. Mark the outbox entry as published

## Security Architecture

- **JWT** tokens issued by User Service, validated at API Gateway
- **OAuth2** social login support
- **RBAC** with roles: CUSTOMER, ADMIN, SUPPORT
- All service-to-service traffic in the cluster uses mTLS (via Istio)

## Observability Stack

```
Services ──► Micrometer ──► Prometheus ──► Grafana
         ──► Logback   ──► Logstash   ──► Elasticsearch ──► Kibana
         ──► Sleuth    ──► Zipkin
```
