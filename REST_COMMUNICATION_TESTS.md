# REST Communication Testing Guide

This document provides comprehensive testing commands for the new REST communication between Payment-service and both Command-service and Client-service.

## Prerequisites

1. Start all three services:
   - Client-service (port 8081)
   - Command-service (port 8082) 
   - Payment-service (port 8083)

2. Ensure you have curl installed or use an alternative HTTP client

## Service Startup Commands

```bash
# Terminal 1 - Client Service
cd client-service
./mvnw spring-boot:run

# Terminal 2 - Command Service  
cd command-service
./mvnw spring-boot:run

# Terminal 3 - Payment Service
cd payment-service
./mvnw spring-boot:run
```

## Test Data Setup

### 1. Create a Client in Client-service

```bash
curl -X POST http://localhost:8081/clients \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john.doe@example.com"
  }'
```

Expected Response:
```json
{
  "id": 1,
  "name": "John Doe", 
  "email": "john.doe@example.com"
}
```

### 2. Create an Order in Command-service

```bash
curl -X POST http://localhost:8082/orders \
  -H "Content-Type: application/json" \
  -d '{
    "clientId": 1,
    "product": "Laptop",
    "quantity": 2
  }'
```

Expected Response:
```json
{
  "id": 1,
  "clientId": 1,
  "product": "Laptop",
  "quantity": 2,
  "status": "PAID"
}
```

## Testing Payment-service REST Communication

### 1. Validate Client (Payment → Client-service)

```bash
curl -X GET http://localhost:8083/payments/validate-client/1
```

Expected Response:
```json
{
  "valid": true,
  "client": {
    "id": 1,
    "name": "John Doe",
    "email": "john.doe@example.com"
  },
  "message": "Client validation successful"
}
```

### 2. Test Invalid Client

```bash
curl -X GET http://localhost:8083/payments/validate-client/999
```

Expected Response:
```json
{
  "valid": false,
  "error": "Error validating client with ID 999: ..."
}
```

### 3. Get Order Details (Payment → Command-service)

```bash
curl -X GET http://localhost:8083/payments/order-details/1
```

Expected Response:
```json
{
  "success": true,
  "order": {
    "id": 1,
    "clientId": 1,
    "product": "Laptop",
    "quantity": 2,
    "status": "PAID"
  }
}
```

### 4. Test Invalid Order

```bash
curl -X GET http://localhost:8083/payments/order-details/999
```

Expected Response:
```json
{
  "success": false,
  "error": "Error retrieving order with ID 999: ..."
}
```

### 5. Create Validated Payment (Payment → Client + Command)

```bash
curl -X POST http://localhost:8083/payments/validated \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "clientId": 1,
    "amount": 1999.99
  }'
```

Expected Response:
```json
{
  "success": true,
  "payment": {
    "id": 1,
    "orderId": 1,
    "clientId": 1,
    "amount": 1999.99,
    "status": "SUCCESS"
  },
  "message": "Payment created successfully with validation"
}
```

### 6. Get Client Orders (Payment → Command-service)

```bash
curl -X GET http://localhost:8083/payments/client-orders/1
```

Expected Response:
```json
{
  "success": true,
  "clientId": 1,
  "orders": [
    {
      "id": 1,
      "clientId": 1,
      "product": "Laptop",
      "quantity": 2,
      "status": "PAID"
    }
  ],
  "orderCount": 1
}
```

### 7. Create Order and Payment (Payment → Client + Command)

```bash
curl -X POST http://localhost:8083/payments/create-order-and-payment \
  -H "Content-Type: application/json" \
  -d '{
    "clientId": 1,
    "product": "Mouse",
    "quantity": 1,
    "amount": 29.99
  }'
```

Expected Response:
```json
{
  "success": true,
  "payment": {
    "id": 2,
    "orderId": 2,
    "clientId": 1,
    "amount": 29.99,
    "status": "SUCCESS"
  },
  "message": "Order and payment created successfully"
}
```

## Error Testing

### 1. Test Mismatched Client-Order Relationship

```bash
# First create another client
curl -X POST http://localhost:8081/clients \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Smith",
    "email": "jane.smith@example.com"
  }'

# Try to create payment for order 1 with client 2 (should fail)
curl -X POST http://localhost:8083/payments/validated \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "clientId": 2,
    "amount": 1999.99
  }'
```

Expected Response:
```json
{
  "success": false,
  "error": "Order 1 does not belong to client 2"
}
```

## Verification Commands

### Check all clients:
```bash
curl -X GET http://localhost:8081/clients
```

### Check all orders:
```bash
curl -X GET http://localhost:8082/orders
```

### Check all payments:
```bash
curl -X GET http://localhost:8083/payments/order/1
```

### Check orders for specific client:
```bash
curl -X GET "http://localhost:8082/orders?clientId=1"
```

## Summary

The new REST communication endpoints demonstrate:

1. **Payment → Client-service**: Client validation and data retrieval
2. **Payment → Command-service**: Order validation, retrieval, and creation
3. **Cross-service validation**: Ensuring data consistency across services
4. **Error handling**: Proper error responses when services are unavailable or data is invalid
5. **Professional patterns**: Following the same RestTemplate configuration and error handling patterns established in the existing Command → Client communication

All endpoints include proper error handling and return structured JSON responses for easy integration and debugging.
