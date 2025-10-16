# Kubernetes Cleanup Script for Microservices Architecture (PowerShell)
# This script removes all deployed resources

param(
    [switch]$DeleteNamespace
)

Write-Host "🧹 Starting cleanup of Microservices Architecture from Kubernetes..." -ForegroundColor Yellow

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

# Function to safely delete resource
function Remove-K8sResource {
    param($ResourceType, $ResourceName, $Namespace)
    
    try {
        kubectl get $ResourceType $ResourceName -n $Namespace | Out-Null
        Write-Host "🗑️  Deleting $ResourceType/$ResourceName..." -ForegroundColor Red
        kubectl delete $ResourceType $ResourceName -n $Namespace
    } catch {
        Write-Host "ℹ️  $ResourceType/$ResourceName not found, skipping..." -ForegroundColor Gray
    }
}

# Delete in reverse order
Write-Host "🧹 Cleaning up Kubernetes resources..." -ForegroundColor Yellow

# 1. Delete Ingress
Remove-K8sResource "ingress" "microservices-ingress" "microservices"

# 2. Delete HPA
Remove-K8sResource "hpa" "client-service-hpa" "microservices"
Remove-K8sResource "hpa" "command-service-hpa" "microservices"
Remove-K8sResource "hpa" "payment-service-hpa" "microservices"
Remove-K8sResource "hpa" "statistics-service-hpa" "microservices"

# 3. Delete Deployments
Remove-K8sResource "deployment" "client-service" "microservices"
Remove-K8sResource "deployment" "command-service" "microservices"
Remove-K8sResource "deployment" "payment-service" "microservices"
Remove-K8sResource "deployment" "statistics-service" "microservices"

# 4. Delete Services
Remove-K8sResource "service" "client-service" "microservices"
Remove-K8sResource "service" "client-service-nodeport" "microservices"
Remove-K8sResource "service" "command-service" "microservices"
Remove-K8sResource "service" "command-service-nodeport" "microservices"
Remove-K8sResource "service" "payment-service" "microservices"
Remove-K8sResource "service" "payment-service-nodeport" "microservices"
Remove-K8sResource "service" "statistics-service" "microservices"
Remove-K8sResource "service" "statistics-service-nodeport" "microservices"

# 5. Delete ConfigMap
Remove-K8sResource "configmap" "microservices-config" "microservices"

# 6. Delete Namespace (optional)
if ($DeleteNamespace) {
    Write-Host "🗑️  Deleting namespace 'microservices'..." -ForegroundColor Red
    kubectl delete namespace microservices
}

Write-Host ""
Write-Host "✅ Cleanup completed successfully!" -ForegroundColor Green
Write-Host ""
Write-Host "📊 Remaining resources in microservices namespace:" -ForegroundColor Cyan
try {
    kubectl get namespace microservices | Out-Null
    kubectl get all -n microservices
} catch {
    Write-Host "Namespace 'microservices' has been deleted" -ForegroundColor Gray
}
