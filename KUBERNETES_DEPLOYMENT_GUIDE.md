# Kubernetes Deployment Guide

## Overview

This guide provides comprehensive instructions for deploying the Microservices Architecture to a Kubernetes cluster. The deployment includes all four microservices with proper resource management, health checks, and scaling capabilities.

## Prerequisites

### Required Tools
- **kubectl**: Kubernetes command-line tool
- **Docker**: For building container images
- **Kubernetes Cluster**: Local (Minikube, kind) or cloud-based

### Cluster Requirements
- Kubernetes version 1.20+
- Metrics Server (for HPA)
- Ingress Controller (optional, for external access)

## Architecture Overview

### Kubernetes Resources
- **Namespace**: `microservices` - Isolated environment for all services
- **ConfigMap**: `microservices-config` - Environment variables and configuration
- **Deployments**: 4 deployments with 2 replicas each
- **Services**: ClusterIP (internal) and NodePort (external access)
- **HPA**: Horizontal Pod Autoscaler for automatic scaling
- **Ingress**: External access routing (optional)

### Service Communication
Services communicate using Kubernetes DNS:
- `http://client-service.microservices.svc.cluster.local:8081`
- `http://command-service.microservices.svc.cluster.local:8082`
- `http://payment-service.microservices.svc.cluster.local:8083`
- `http://statistics-service.microservices.svc.cluster.local:8084`

## Quick Start

### 1. Prepare Docker Images
First, ensure all Docker images are built and available:

```bash
# Build all images using Docker Compose
docker-compose build

# For Minikube, load images into Minikube's Docker daemon
minikube image load microservice_architecture-client-service:latest
minikube image load microservice_architecture-command-service:latest
minikube image load microservice_architecture-payment-service:latest
minikube image load microservice_architecture-statistics-service:latest
```

### 2. Deploy to Kubernetes

#### Option A: Using Deployment Scripts (Recommended)

**Linux/Mac:**
```bash
cd k8s
chmod +x deploy.sh
./deploy.sh
```

**Windows PowerShell:**
```powershell
cd k8s
.\deploy.ps1
```

#### Option B: Manual Deployment
```bash
cd k8s

# Create namespace and ConfigMap
kubectl apply -f namespace.yaml
kubectl apply -f configmap.yaml

# Deploy services
kubectl apply -f client-service-service.yaml
kubectl apply -f command-service-service.yaml
kubectl apply -f payment-service-service.yaml
kubectl apply -f statistics-service-service.yaml

# Deploy applications
kubectl apply -f client-service-deployment.yaml
kubectl apply -f command-service-deployment.yaml
kubectl apply -f payment-service-deployment.yaml
kubectl apply -f statistics-service-deployment.yaml

# Apply HPA and Ingress
kubectl apply -f hpa.yaml
kubectl apply -f ingress.yaml
```

### 3. Verify Deployment
```bash
# Check pod status
kubectl get pods -n microservices

# Check services
kubectl get services -n microservices

# Check deployments
kubectl get deployments -n microservices
```

## Access Methods

### 1. NodePort Access (Direct)
- **Client Service**: `http://localhost:30081/clients`
- **Command Service**: `http://localhost:30082/orders`
- **Payment Service**: `http://localhost:30083/payments`
- **Statistics Service**: `http://localhost:30084/statistics/health`

### 2. Port Forwarding
```bash
# Forward Statistics service
kubectl port-forward service/statistics-service 8084:8084 -n microservices

# Access at http://localhost:8084/statistics/overview
```

### 3. Ingress Access (if configured)
```bash
# Add to /etc/hosts (Linux/Mac) or C:\Windows\System32\drivers\etc\hosts (Windows)
127.0.0.1 microservices.local

# Access via:
# http://microservices.local/statistics/overview
# http://microservices.local/clients
# http://microservices.local/orders
# http://microservices.local/payments
```

## Resource Configuration

### Resource Limits and Requests
Each service is configured with:
- **Requests**: 256Mi memory, 250m CPU
- **Limits**: 512Mi memory, 500m CPU

### Health Checks
- **Liveness Probe**: HTTP GET on service endpoints
- **Readiness Probe**: HTTP GET on service endpoints
- **Initial Delay**: 30-60 seconds
- **Period**: 10-30 seconds

### Horizontal Pod Autoscaler
- **Min Replicas**: 2
- **Max Replicas**: 8-10
- **CPU Target**: 70%
- **Memory Target**: 80%

## Monitoring and Troubleshooting

### Common Commands
```bash
# View all resources
kubectl get all -n microservices

# Check pod logs
kubectl logs -f deployment/statistics-service -n microservices

# Describe pod for troubleshooting
kubectl describe pod <pod-name> -n microservices

# Check events
kubectl get events -n microservices --sort-by='.lastTimestamp'

# Scale deployment manually
kubectl scale deployment client-service --replicas=3 -n microservices
```

### Health Check Endpoints
- **Client Service**: `GET /clients`
- **Command Service**: `GET /orders`
- **Payment Service**: `GET /payments`
- **Statistics Service**: `GET /statistics/health`

### Common Issues and Solutions

#### 1. ImagePullBackOff Error
```bash
# Check if images are available
docker images | grep microservice_architecture

# For Minikube, load images
minikube image load <image-name>
```

#### 2. Service Communication Issues
```bash
# Check service DNS resolution
kubectl exec -it <pod-name> -n microservices -- nslookup client-service.microservices.svc.cluster.local

# Check service endpoints
kubectl get endpoints -n microservices
```

#### 3. Pod Not Ready
```bash
# Check readiness probe
kubectl describe pod <pod-name> -n microservices

# Check application logs
kubectl logs <pod-name> -n microservices
```

## Testing the Deployment

### 1. Create Test Data
```bash
# Create a client
curl -X POST http://localhost:30081/clients \
  -H "Content-Type: application/json" \
  -d '{"name": "John Doe", "email": "john.doe@example.com"}'

# Create an order
curl -X POST http://localhost:30082/orders \
  -H "Content-Type: application/json" \
  -d '{"clientId": 1, "product": "Laptop", "quantity": 2}'

# Create a payment
curl -X POST http://localhost:30083/payments/validated \
  -H "Content-Type: application/json" \
  -d '{"orderId": 1, "clientId": 1, "amount": 1999.99}'
```

### 2. Test Statistics Service
```bash
# Get overview statistics
curl http://localhost:30084/statistics/overview

# Get client statistics
curl http://localhost:30084/statistics/client/1

# Get revenue statistics
curl http://localhost:30084/statistics/revenue
```

## Cleanup

### Using Cleanup Scripts
**Linux/Mac:**
```bash
cd k8s
chmod +x cleanup.sh
./cleanup.sh
```

**Windows PowerShell:**
```powershell
cd k8s
.\cleanup.ps1
```

### Manual Cleanup
```bash
# Delete all resources
kubectl delete -f k8s/ --recursive

# Or delete namespace (removes everything)
kubectl delete namespace microservices
```

## Advanced Configuration

### 1. Enable Metrics Server (for HPA)
```bash
# For Minikube
minikube addons enable metrics-server

# For other clusters, install metrics-server
kubectl apply -f https://github.com/kubernetes-sigs/metrics-server/releases/latest/download/components.yaml
```

### 2. Install Ingress Controller
```bash
# For Minikube
minikube addons enable ingress

# For other clusters (NGINX Ingress)
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/controller-v1.8.2/deploy/static/provider/cloud/deploy.yaml
```

### 3. Persistent Storage (for future MySQL integration)
```yaml
apiVersion: v1
kind: PersistentVolumeClaim
metadata:
  name: mysql-pvc
  namespace: microservices
spec:
  accessModes:
    - ReadWriteOnce
  resources:
    requests:
      storage: 10Gi
```

## MySQL Integration (Optional Enhancement)

### 1. Create MySQL Deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: mysql
  namespace: microservices
spec:
  replicas: 1
  selector:
    matchLabels:
      app: mysql
  template:
    metadata:
      labels:
        app: mysql
    spec:
      containers:
      - name: mysql
        image: mysql:8.0
        env:
        - name: MYSQL_ROOT_PASSWORD
          value: "rootpassword"
        - name: MYSQL_DATABASE
          value: "Microservice_architecture"
        ports:
        - containerPort: 3306
        volumeMounts:
        - name: mysql-storage
          mountPath: /var/lib/mysql
      volumes:
      - name: mysql-storage
        persistentVolumeClaim:
          claimName: mysql-pvc
```

### 2. Update Application Properties
Add to each service's `application-kubernetes.properties`:
```properties
spring.datasource.url=jdbc:mysql://mysql.microservices.svc.cluster.local:3306/Microservice_architecture
spring.datasource.username=root
spring.datasource.password=rootpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=update
```

## Helm Charts (Optional Enhancement)

### 1. Create Helm Chart Structure
```bash
helm create microservices-chart
```

### 2. Template Values
```yaml
# values.yaml
global:
  namespace: microservices
  imageTag: latest

services:
  client:
    replicas: 2
    port: 8081
  command:
    replicas: 2
    port: 8082
  payment:
    replicas: 2
    port: 8083
  statistics:
    replicas: 2
    port: 8084

resources:
  requests:
    memory: "256Mi"
    cpu: "250m"
  limits:
    memory: "512Mi"
    cpu: "500m"
```

## Next Steps

1. **Service Mesh**: Implement Istio for advanced traffic management
2. **Monitoring**: Add Prometheus and Grafana for monitoring
3. **CI/CD**: Integrate with GitOps workflows
4. **Security**: Implement RBAC and network policies
5. **Backup**: Implement database backup strategies
