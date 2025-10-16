# Microservices Architecture Project

A comprehensive Spring Boot microservices architecture with Docker containerization and Kubernetes orchestration, featuring four interconnected services with REST communication, data aggregation, and comprehensive analytics.

## 🏗️ Architecture Overview

### Services
1. **Client-service** (Port 8081) - Client management with CRUD operations
2. **Command-service** (Port 8082) - Order management with client validation
3. **Payment-service** (Port 8083) - Payment processing with cross-service communication
4. **Statistics-service** (Port 8084) - Real-time data aggregation and analytics

### Technology Stack
- **Framework**: Spring Boot 3.5.6
- **Language**: Java 21
- **Build Tool**: Maven
- **Database**: H2 (in-memory) / MySQL (optional)
- **Communication**: RestTemplate
- **Containerization**: Docker & Docker Compose
- **Orchestration**: Kubernetes
- **Documentation**: Comprehensive guides and API documentation

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Maven 3.6+
- Docker & Docker Compose
- kubectl (for Kubernetes deployment)

### 1. Docker Deployment (Recommended)
```bash
# Clone the repository
git clone <repository-url>
cd Microservice_architecture

# Build and run all services
docker-compose up --build -d

# Verify all services are running
docker-compose ps
```

### 2. Local Development
```bash
# Start each service individually
cd client-service && mvn spring-boot:run
cd command-service && mvn spring-boot:run  
cd payment-service && mvn spring-boot:run
cd statistics-service && mvn spring-boot:run
```

### 3. Kubernetes Deployment
```bash
# Deploy to Kubernetes cluster
cd k8s
./deploy.sh  # Linux/Mac
# or
.\deploy.ps1  # Windows PowerShell
```

## 📊 Service Endpoints

### Client-service (8081)
```
GET    /clients           # List all clients
POST   /clients           # Create new client
GET    /clients/{id}      # Get client by ID
PUT    /clients/{id}      # Update client
DELETE /clients/{id}      # Delete client (with dependency check)
```

### Command-service (8082)
```
GET    /orders            # List all orders
POST   /orders            # Create new order
GET    /orders/{id}       # Get order by ID
PUT    /orders/{id}       # Update order
PATCH  /orders/{id}/status # Update order status
DELETE /orders/{id}       # Delete order (with dependency check)
```

### Payment-service (8083)
```
GET    /payments                    # List all payments
POST   /payments/validated          # Create validated payment
GET    /payments/{id}               # Get payment by ID
DELETE /payments/{id}               # Delete payment
GET    /payments/client/{clientId}  # Client payment history
GET    /payments/validate-client/{id} # Validate client
GET    /payments/order-details/{id}   # Get order details
POST   /payments/create-order-and-payment # Create order and payment
```

### Statistics-service (8084)
```
GET    /statistics/health           # Health check
GET    /statistics/overview         # System overview
GET    /statistics/client/{id}      # Client statistics
GET    /statistics/revenue          # Revenue statistics
GET    /statistics/top-clients      # Top clients
GET    /statistics/popular-products # Popular products
```

## 🧪 Testing

### Sample API Calls
```bash
# Create a client
curl -X POST http://localhost:8081/clients \
  -H "Content-Type: application/json" \
  -d '{"name": "John Doe", "email": "john.doe@example.com"}'

# Create an order
curl -X POST http://localhost:8082/orders \
  -H "Content-Type: application/json" \
  -d '{"clientId": 1, "product": "Laptop", "quantity": 2}'

# Create a payment
curl -X POST http://localhost:8083/payments/validated \
  -H "Content-Type: application/json" \
  -d '{"orderId": 1, "clientId": 1, "amount": 1999.99}'

# Get statistics
curl http://localhost:8084/statistics/overview
```

### PowerShell Testing (Windows)
```powershell
# Create a client
Invoke-RestMethod -Uri "http://localhost:8081/clients" -Method POST -ContentType "application/json" -Body '{"name": "John Doe", "email": "john.doe@example.com"}'

# Get statistics overview
Invoke-RestMethod -Uri "http://localhost:8084/statistics/overview" -Method GET
```

## 📁 Project Structure

```
Microservice_architecture/
├── client-service/          # Client management service
├── command-service/         # Order management service
├── payment-service/         # Payment processing service
├── statistics-service/      # Data aggregation service
├── k8s/                    # Kubernetes manifests
│   ├── namespace.yaml
│   ├── configmap.yaml
│   ├── *-deployment.yaml
│   ├── *-service.yaml
│   ├── hpa.yaml
│   ├── ingress.yaml
│   ├── deploy.sh/.ps1
│   └── cleanup.sh/.ps1
├── docker-compose.yml      # Docker Compose configuration
├── DOCKER_SETUP_GUIDE.md   # Docker deployment guide
├── KUBERNETES_DEPLOYMENT_GUIDE.md # Kubernetes guide
├── STATISTICS_SERVICE_GUIDE.md    # Statistics API guide
└── README.md              # This file
```

## 🔧 Configuration

### Environment Variables
- `SPRING_PROFILES_ACTIVE`: Set to `docker` or `kubernetes`
- `CLIENT_SERVICE_URL`: Client service endpoint
- `COMMAND_SERVICE_URL`: Command service endpoint  
- `PAYMENT_SERVICE_URL`: Payment service endpoint
- `STATISTICS_SERVICE_URL`: Statistics service endpoint

### Database Configuration
Each service uses H2 in-memory database by default:
- **Client DB**: `clientdb`
- **Order DB**: `orderdb`
- **Payment DB**: `paymentdb`
- **Statistics DB**: `statisticsdb`

## 🐳 Docker Features

### Multi-stage Builds
- Optimized Dockerfiles with dependency caching
- OpenJDK 21 base images
- Health check endpoints
- Proper signal handling

### Docker Compose
- Service dependencies and startup order
- Custom bridge network
- Health checks and restart policies
- Port mapping for external access

## ☸️ Kubernetes Features

### Resource Management
- CPU and memory limits/requests
- Horizontal Pod Autoscaler (HPA)
- Liveness and readiness probes
- Graceful shutdown handling

### Service Discovery
- Kubernetes DNS-based communication
- ClusterIP services for internal communication
- NodePort services for external access
- Ingress controller support

### Scaling and High Availability
- 2 replicas per service by default
- Auto-scaling based on CPU/memory usage
- Rolling updates with zero downtime
- Health-based traffic routing

## 📈 Monitoring and Observability

### Health Checks
- Application-level health endpoints
- Kubernetes liveness/readiness probes
- Docker health checks
- Service dependency validation

### Logging
- Structured logging with Spring Boot
- Container log aggregation
- Debug logging for development

### Metrics (Future Enhancement)
- Prometheus metrics collection
- Grafana dashboards
- Application performance monitoring

## 🔒 Security Considerations

### Current Implementation
- Input validation and error handling
- Dependency validation before deletion
- Proper HTTP status codes
- Environment-based configuration

### Future Enhancements
- RBAC (Role-Based Access Control)
- Network policies
- Secret management
- TLS/SSL encryption

## 🗄️ Database Integration

### Current: H2 In-Memory
- Fast development and testing
- No external dependencies
- Data reset on restart

### Optional: MySQL Integration
- Persistent data storage
- Production-ready database
- XAMPP phpMyAdmin support
- Database: `Microservice_architecture`

## 📚 Documentation

- **[Docker Setup Guide](DOCKER_SETUP_GUIDE.md)**: Complete Docker deployment instructions
- **[Kubernetes Guide](KUBERNETES_DEPLOYMENT_GUIDE.md)**: Kubernetes deployment and management
- **[Statistics API Guide](STATISTICS_SERVICE_GUIDE.md)**: Statistics service API documentation
- **[Phase Completion Summary](PHASE_1_2_COMPLETION_SUMMARY.md)**: Development progress summary

## 🛠️ Development Phases

### ✅ Phase 1: Enhanced CRUD Operations
- Extended all services with full CRUD capabilities
- Added dependency validation
- Implemented proper error handling

### ✅ Phase 2: Statistics Microservice
- Created new aggregation service
- Real-time data processing
- Comprehensive analytics endpoints

### ✅ Phase 3: Kubernetes Orchestration
- Complete Kubernetes manifests
- Resource management and scaling
- Production-ready deployment

### 🔄 Future Phases
- MySQL database integration
- Helm chart packaging
- Service mesh implementation
- Monitoring and alerting

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests and documentation
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For issues and questions:
1. Check the documentation guides
2. Review the troubleshooting sections
3. Check existing issues
4. Create a new issue with detailed information

## 🎯 Key Features

- **Microservices Architecture**: Loosely coupled, independently deployable services
- **REST Communication**: Inter-service communication with proper error handling
- **Data Aggregation**: Real-time statistics and analytics
- **Containerization**: Docker and Docker Compose support
- **Orchestration**: Kubernetes deployment with scaling and monitoring
- **Comprehensive Testing**: API testing guides and sample data
- **Production Ready**: Resource limits, health checks, and graceful shutdown
- **Extensible**: Easy to add new services and features
