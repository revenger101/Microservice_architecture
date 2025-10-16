# Kubernetes Deployment Script for Microservices Architecture (PowerShell)
# This script deploys all four microservices to a Kubernetes cluster

param(
    [switch]$SkipWait,
    [switch]$SkipIngress
)

Write-Host "🚀 Starting Kubernetes deployment for Microservices Architecture..." -ForegroundColor Green

# Check if kubectl is available
try {
    kubectl version --client --short | Out-Null
    Write-Host "✅ kubectl is available" -ForegroundColor Green
} catch {
    Write-Host "❌ kubectl is not installed or not in PATH" -ForegroundColor Red
    exit 1
}

# Check if cluster is accessible
try {
    kubectl cluster-info | Out-Null
    Write-Host "✅ Kubernetes cluster is accessible" -ForegroundColor Green
} catch {
    Write-Host "❌ Cannot connect to Kubernetes cluster" -ForegroundColor Red
    exit 1
}

# Function to wait for deployment to be ready
function Wait-ForDeployment {
    param($DeploymentName, $Namespace)
    
    if (-not $SkipWait) {
        Write-Host "⏳ Waiting for deployment $DeploymentName to be ready..." -ForegroundColor Yellow
        kubectl wait --for=condition=available --timeout=300s deployment/$DeploymentName -n $Namespace
        Write-Host "✅ Deployment $DeploymentName is ready" -ForegroundColor Green
    }
}

# Function to check if namespace exists
function Test-Namespace {
    try {
        kubectl get namespace microservices | Out-Null
        Write-Host "✅ Namespace 'microservices' already exists" -ForegroundColor Green
    } catch {
        Write-Host "📦 Creating namespace 'microservices'..." -ForegroundColor Blue
        kubectl apply -f namespace.yaml
        Write-Host "✅ Namespace created" -ForegroundColor Green
    }
}

# Deploy in order
Write-Host "📦 Deploying Kubernetes manifests..." -ForegroundColor Blue

# 1. Create namespace
Test-Namespace

# 2. Apply ConfigMap
Write-Host "📦 Applying ConfigMap..." -ForegroundColor Blue
kubectl apply -f configmap.yaml

# 3. Deploy services (ClusterIP and NodePort)
Write-Host "📦 Deploying services..." -ForegroundColor Blue
kubectl apply -f client-service-service.yaml
kubectl apply -f command-service-service.yaml
kubectl apply -f payment-service-service.yaml
kubectl apply -f statistics-service-service.yaml

# 4. Deploy applications
Write-Host "📦 Deploying applications..." -ForegroundColor Blue
kubectl apply -f client-service-deployment.yaml
kubectl apply -f command-service-deployment.yaml
kubectl apply -f payment-service-deployment.yaml
kubectl apply -f statistics-service-deployment.yaml

# 5. Wait for deployments to be ready
Wait-ForDeployment "client-service" "microservices"
Wait-ForDeployment "command-service" "microservices"
Wait-ForDeployment "payment-service" "microservices"
Wait-ForDeployment "statistics-service" "microservices"

# 6. Apply HPA (optional)
Write-Host "📦 Applying Horizontal Pod Autoscaler..." -ForegroundColor Blue
kubectl apply -f hpa.yaml

# 7. Apply Ingress (optional)
if (-not $SkipIngress) {
    Write-Host "📦 Applying Ingress..." -ForegroundColor Blue
    kubectl apply -f ingress.yaml
}

Write-Host ""
Write-Host "🎉 Deployment completed successfully!" -ForegroundColor Green
Write-Host ""
Write-Host "📊 Deployment Status:" -ForegroundColor Cyan
kubectl get pods -n microservices
Write-Host ""
Write-Host "🌐 Services:" -ForegroundColor Cyan
kubectl get services -n microservices
Write-Host ""
Write-Host "🔗 Access URLs:" -ForegroundColor Yellow
Write-Host "  Client Service:     http://localhost:30081/clients"
Write-Host "  Command Service:    http://localhost:30082/orders"
Write-Host "  Payment Service:    http://localhost:30083/payments"
Write-Host "  Statistics Service: http://localhost:30084/statistics/health"
Write-Host ""
Write-Host "📝 To access via Ingress (if configured):" -ForegroundColor Yellow
Write-Host "  Add '127.0.0.1 microservices.local' to your hosts file"
Write-Host "  Then access: http://microservices.local/statistics/overview"
Write-Host ""
Write-Host "🔍 Useful commands:" -ForegroundColor Cyan
Write-Host "  kubectl get pods -n microservices"
Write-Host "  kubectl logs -f deployment/statistics-service -n microservices"
Write-Host "  kubectl describe pod <pod-name> -n microservices"
