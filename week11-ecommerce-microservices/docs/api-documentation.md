# API Documentation

## Base URL

```
http://localhost:8080/api
```

All requests go through the API Gateway which handles routing, auth, and rate limiting.

## Authentication

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

Response:
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "expiresIn": 86400
  }
}
```

Include the token in subsequent requests:
```
Authorization: Bearer <token>
```

## Product Service

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | List/search products |
| GET | `/api/products/{id}` | Get product by ID |
| POST | `/api/products` | Create product (Admin) |
| PUT | `/api/products/{id}` | Update product (Admin) |
| DELETE | `/api/products/{id}` | Delete product (Admin) |

**Query Parameters for GET /api/products:**
- `category` - filter by category
- `minPrice`, `maxPrice` - price range
- `search` - full-text search
- `page`, `size`, `sort` - pagination

## Order Service

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create order |
| GET | `/api/orders/{id}` | Get order by ID |
| GET | `/api/orders/customer/{customerId}` | Get customer orders |
| DELETE | `/api/orders/{id}?reason=` | Cancel order |

## Inventory Service

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/inventory/low-stock` | Get low stock items |
| PUT | `/api/inventory/{productId}/stock` | Update stock |

## Response Format

All endpoints return:
```json
{
  "success": true,
  "message": "Optional message",
  "data": { ... },
  "timestamp": "2024-01-01T00:00:00Z"
}
```

Error response:
```json
{
  "success": false,
  "errorCode": "PRODUCT_NOT_FOUND",
  "message": "Product not found: abc-123",
  "timestamp": "2024-01-01T00:00:00Z"
}
```

## Rate Limiting

| Service | Rate | Burst |
|---------|------|-------|
| Product API | 10 req/s | 20 |
| Order API | 5 req/s | 10 |

Rate limit headers returned:
```
X-RateLimit-Remaining: 8
X-RateLimit-Reset: 1704067200
```
