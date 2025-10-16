# Docker Setup Guide for Microservices Architecture

This guide provides comprehensive instructions for containerizing and running the three microservices (Client-service, Command-service, and Payment-service) using Docker and Docker Compose.

## Prerequisites

1. **Docker**: Install Docker Desktop or Docker Engine
   - [Docker Desktop for Windows/Mac](https://www.docker.com/products/docker-desktop)
   - [Docker Engine for Linux](https://docs.docker.com/engine/install/)

2. **Docker Compose**: Usually included with Docker Desktop
   - Verify installation: `docker-compose --version`

3. **Git**: To clone or access the project repository

## Project Structure

```
Microservice_architecture/
├── client-service/
│   ├── Dockerfile
│   ├── src/
│   ├── pom.xml
│   └── mvnw
├── command-service/
│   ├── Dockerfile
│   ├── src/
│   ├── pom.xml
│   └── mvnw
├── payment-service/
│   ├── Dockerfile
│   ├── src/
│   ├── pom.xml
│   └── mvnw
├── docker-compose.yml
└── DOCKER_SETUP_GUIDE.md
```

## Docker Configuration Overview

### Service Ports
- **Client-service**: 8081 (Host) → 8081 (Container)
- **Command-service**: 8082 (Host) → 8082 (Container)
- **Payment-service**: 8083 (Host) → 8083 (Container)

### Service Dependencies
- **Client-service**: Independent (base service)
- **Command-service**: Depends on Client-service
- **Payment-service**: Depends on both Client-service and Command-service

### Docker Network
- Custom bridge network: `microservices-network`
- Enables service-to-service communication using service names

## Quick Start

### 1. Build and Start All Services

```bash
# Navigate to project root
cd Microservice_architecture

# Build and start all services
docker-compose up --build
```

### 2. Start Services in Background

```bash
# Start services in detached mode
docker-compose up --build -d
```

### 3. View Logs

```bash
# View logs for all services
docker-compose logs

# View logs for specific service
docker-compose logs client-service
docker-compose logs command-service
docker-compose logs payment-service

# Follow logs in real-time
docker-compose logs -f
```

## Detailed Instructions

### Building Docker Images

#### Build All Services at Once
```bash
docker-compose build
```

#### Build Individual Services
```bash
# Build client-service
docker-compose build client-service

# Build command-service
docker-compose build command-service

# Build payment-service
docker-compose build payment-service
```

#### Build Without Cache (Force Rebuild)
```bash
docker-compose build --no-cache
```

### Running the Services

#### Start All Services
```bash
# Start with build (recommended for first run)
docker-compose up --build

# Start without building (if images already exist)
docker-compose up

# Start in background
docker-compose up -d
```

#### Start Individual Services
```bash
# Start only client-service and its dependencies
docker-compose up client-service

# Start only command-service and its dependencies
docker-compose up command-service

# Start only payment-service and its dependencies
docker-compose up payment-service
```

### Monitoring Services

#### Check Service Status
```bash
# List running containers
docker-compose ps

# Check service health
docker-compose ps --services
```

#### View Resource Usage
```bash
# Show resource usage statistics
docker stats
```

#### Access Service Logs
```bash
# All services
docker-compose logs

# Specific service with timestamps
docker-compose logs -t client-service

# Follow logs in real-time
docker-compose logs -f payment-service

# Last 50 lines
docker-compose logs --tail=50 command-service
```

## Testing the Containerized Services

### 1. Health Check Verification

Wait for all services to be healthy (this may take 1-2 minutes):

```bash
# Check if all services are running
docker-compose ps
```

All services should show "Up" status and health checks should pass.

### 2. Basic Connectivity Tests

```bash
# Test Client-service
curl http://localhost:8081/clients

# Test Command-service
curl http://localhost:8082/orders

# Test Payment-service health endpoint
curl http://localhost:8083/payments/validate-client/1
```

### 3. Complete Integration Tests

#### Create Test Data
```bash
# Create a client
curl -X POST http://localhost:8081/clients \
  -H "Content-Type: application/json" \
  -d '{"name": "John Doe", "email": "john.doe@example.com"}'

# Create an order
curl -X POST http://localhost:8082/orders \
  -H "Content-Type: application/json" \
  -d '{"clientId": 1, "product": "Laptop", "quantity": 2}'
```

#### Test REST Communication
```bash
# Test Payment → Client communication
curl http://localhost:8083/payments/validate-client/1

# Test Payment → Command communication
curl http://localhost:8083/payments/order-details/1

# Test cross-service validation
curl -X POST http://localhost:8083/payments/validated \
  -H "Content-Type: application/json" \
  -d '{"orderId": 1, "clientId": 1, "amount": 1999.99}'

# Test order creation from Payment service
curl -X POST http://localhost:8083/payments/create-order-and-payment \
  -H "Content-Type: application/json" \
  -d '{"clientId": 1, "product": "Mouse", "quantity": 1, "amount": 29.99}'
```

## Troubleshooting

### Common Issues and Solutions

#### 1. Port Already in Use
```bash
# Check what's using the port
netstat -tulpn | grep :8081

# Stop conflicting services
docker-compose down
```

#### 2. Service Won't Start
```bash
# Check logs for errors
docker-compose logs service-name

# Rebuild without cache
docker-compose build --no-cache service-name
```

#### 3. Network Issues
```bash
# Recreate network
docker-compose down
docker network prune
docker-compose up
```

#### 4. Health Check Failures
```bash
# Check service logs
docker-compose logs service-name

# Manually test health endpoint
docker exec -it container-name curl http://localhost:port/endpoint
```

### Debugging Commands

```bash
# Execute commands inside containers
docker exec -it client-service bash
docker exec -it command-service bash
docker exec -it payment-service bash

# Inspect container details
docker inspect client-service

# View network details
docker network inspect microservices-network
```

## Stopping and Cleanup

### Stop Services
```bash
# Stop all services (keeps containers)
docker-compose stop

# Stop specific service
docker-compose stop payment-service
```

### Remove Containers
```bash
# Stop and remove containers
docker-compose down

# Remove containers and volumes
docker-compose down -v

# Remove containers, volumes, and images
docker-compose down -v --rmi all
```

### Complete Cleanup
```bash
# Remove everything including unused networks and images
docker-compose down -v --rmi all
docker system prune -a
docker volume prune
docker network prune
```

## Environment Variables

The docker-compose.yml supports the following environment variables:

- `SPRING_PROFILES_ACTIVE=docker`: Activates Docker-specific configuration
- `SERVER_PORT`: Specifies the port each service runs on

## Best Practices

1. **Always use `--build` flag** when starting for the first time
2. **Check logs** if services fail to start
3. **Wait for health checks** before testing endpoints
4. **Use `-d` flag** for background execution in production
5. **Regular cleanup** to free up disk space
6. **Monitor resource usage** with `docker stats`

## Production Considerations

For production deployment, consider:

1. **External Configuration**: Use environment variables or config servers
2. **Persistent Storage**: Configure volumes for databases
3. **Load Balancing**: Use reverse proxy (nginx, traefik)
4. **Monitoring**: Add logging and monitoring solutions
5. **Security**: Implement proper security measures
6. **Scaling**: Use Docker Swarm or Kubernetes for orchestration

## Next Steps

After successful containerization:

1. Set up CI/CD pipelines
2. Implement centralized logging
3. Add monitoring and alerting
4. Consider service mesh for advanced networking
5. Implement configuration management
