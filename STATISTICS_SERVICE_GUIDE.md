# Statistics Service Guide

## Overview

The Statistics-service is a new microservice that aggregates data from all three existing services (Client-service, Command-service, and Payment-service) to provide comprehensive analytics and insights.

**Service Details:**
- **Port**: 8084
- **Base URL**: `http://localhost:8084` (local) or `http://statistics-service:8084` (Docker)
- **Database**: H2 in-memory database (statisticsdb)
- **Dependencies**: Communicates with all other services via RestTemplate

## Available Endpoints

### 1. Health Check
**GET** `/statistics/health`

Returns the health status of the Statistics-service.

**Response:**
```json
{
  "service": "statistics-service",
  "status": "UP",
  "timestamp": 1760641957267
}
```

### 2. Overview Statistics
**GET** `/statistics/overview`

Provides overall system statistics including total counts and revenue metrics.

**Response:**
```json
{
  "success": true,
  "statistics": {
    "totalClients": 2,
    "totalOrders": 2,
    "totalPayments": 4,
    "totalRevenue": 2189.96,
    "averageOrderValue": 547.49
  }
}
```

### 3. Client-Specific Statistics
**GET** `/statistics/client/{clientId}`

Returns detailed statistics for a specific client.

**Parameters:**
- `clientId` (path parameter): The ID of the client

**Response:**
```json
{
  "success": true,
  "clientStatistics": {
    "client": {
      "id": 1,
      "name": "John Doe",
      "email": "john.doe@example.com"
    },
    "totalOrders": 1,
    "totalSpent": 1999.99,
    "totalPayments": 2
  }
}
```

### 4. Revenue Statistics
**GET** `/statistics/revenue`

Provides detailed revenue breakdown by status and product.

**Response:**
```json
{
  "success": true,
  "revenueStatistics": {
    "totalRevenue": 2189.96,
    "revenueByStatus": {
      "SUCCESS": 2089.98,
      "PENDING": 99.98
    },
    "revenueByProduct": {
      "Laptop": 1999.99,
      "Mouse": 189.97
    }
  }
}
```

### 5. Top Clients
**GET** `/statistics/top-clients`

Returns the top 10 clients sorted by total spending.

**Response:**
```json
{
  "success": true,
  "topClients": [
    {
      "client": {
        "id": 1,
        "name": "John Doe",
        "email": "john.doe@example.com"
      },
      "totalSpent": 1999.99
    },
    {
      "client": {
        "id": 2,
        "name": "Jane Smith",
        "email": "jane.smith@example.com"
      },
      "totalSpent": 89.99
    }
  ],
  "count": 2
}
```

### 6. Popular Products
**GET** `/statistics/popular-products`

Returns the top 10 most ordered products with order count and total quantities.

**Response:**
```json
{
  "success": true,
  "popularProducts": [
    {
      "product": "Laptop",
      "orderCount": 1,
      "totalQuantity": 2
    },
    {
      "product": "Mouse",
      "orderCount": 1,
      "totalQuantity": 3
    }
  ]
}
```

## Testing Commands

### PowerShell Commands (Windows)

```powershell
# Health check
Invoke-RestMethod -Uri "http://localhost:8084/statistics/health" -Method GET

# Overview statistics
Invoke-RestMethod -Uri "http://localhost:8084/statistics/overview" -Method GET

# Client-specific statistics
Invoke-RestMethod -Uri "http://localhost:8084/statistics/client/1" -Method GET

# Revenue statistics
Invoke-RestMethod -Uri "http://localhost:8084/statistics/revenue" -Method GET

# Top clients
Invoke-RestMethod -Uri "http://localhost:8084/statistics/top-clients" -Method GET

# Popular products
Invoke-RestMethod -Uri "http://localhost:8084/statistics/popular-products" -Method GET
```

### cURL Commands (Linux/Mac)

```bash
# Health check
curl -X GET http://localhost:8084/statistics/health

# Overview statistics
curl -X GET http://localhost:8084/statistics/overview

# Client-specific statistics
curl -X GET http://localhost:8084/statistics/client/1

# Revenue statistics
curl -X GET http://localhost:8084/statistics/revenue

# Top clients
curl -X GET http://localhost:8084/statistics/top-clients

# Popular products
curl -X GET http://localhost:8084/statistics/popular-products
```

## Architecture Details

### Service Communication
The Statistics-service communicates with other services using RestTemplate:
- **Client-service**: `http://client-service:8081/clients`
- **Command-service**: `http://command-service:8082/orders`
- **Payment-service**: `http://payment-service:8083/payments`

### Data Aggregation
The service performs real-time data aggregation by:
1. Fetching data from all three services
2. Processing and combining the data using Java Stream API
3. Calculating statistics and metrics
4. Returning formatted responses

### Error Handling
- Returns appropriate HTTP status codes
- Provides meaningful error messages
- Handles service communication failures gracefully

## Docker Integration

The Statistics-service is fully integrated into the Docker Compose setup:

```yaml
statistics-service:
  build:
    context: ./statistics-service
    dockerfile: Dockerfile
  container_name: statistics-service
  ports:
    - "8084:8084"
  environment:
    - SPRING_PROFILES_ACTIVE=docker
    - SERVER_PORT=8084
  networks:
    - microservices-network
  depends_on:
    client-service:
      condition: service_healthy
    command-service:
      condition: service_healthy
    payment-service:
      condition: service_healthy
  healthcheck:
    test: ["CMD", "curl", "-f", "http://localhost:8084/statistics/health"]
    interval: 30s
    timeout: 10s
    retries: 3
    start_period: 40s
```

## Next Steps

The Statistics-service is now complete and ready for Phase 3: Kubernetes orchestration. The service provides comprehensive analytics capabilities and maintains the same architectural patterns as the existing services.
