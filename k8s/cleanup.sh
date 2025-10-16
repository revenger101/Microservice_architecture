#!/bin/bash

# Kubernetes Cleanup Script for Microservices Architecture
# This script removes all deployed resources

set -e

echo "🧹 Starting cleanup of Microservices Architecture from Kubernetes..."

# Check if kubectl is available
if ! command -v kubectl &> /dev/null; then
    echo "❌ kubectl is not installed or not in PATH"
    exit 1
fi

# Check if cluster is accessible
if ! kubectl cluster-info &> /dev/null; then
    echo "❌ Cannot connect to Kubernetes cluster"
    exit 1
fi

echo "✅ Kubernetes cluster is accessible"

# Function to safely delete resource
safe_delete() {
    local resource_type=$1
    local resource_name=$2
    local namespace=$3
    
    if kubectl get $resource_type $resource_name -n $namespace &> /dev/null; then
        echo "🗑️  Deleting $resource_type/$resource_name..."
        kubectl delete $resource_type $resource_name -n $namespace
    else
        echo "ℹ️  $resource_type/$resource_name not found, skipping..."
    fi
}

# Delete in reverse order
echo "🧹 Cleaning up Kubernetes resources..."

# 1. Delete Ingress
safe_delete "ingress" "microservices-ingress" "microservices"

# 2. Delete HPA
safe_delete "hpa" "client-service-hpa" "microservices"
safe_delete "hpa" "command-service-hpa" "microservices"
safe_delete "hpa" "payment-service-hpa" "microservices"
safe_delete "hpa" "statistics-service-hpa" "microservices"

# 3. Delete Deployments
safe_delete "deployment" "client-service" "microservices"
safe_delete "deployment" "command-service" "microservices"
safe_delete "deployment" "payment-service" "microservices"
safe_delete "deployment" "statistics-service" "microservices"

# 4. Delete Services
safe_delete "service" "client-service" "microservices"
safe_delete "service" "client-service-nodeport" "microservices"
safe_delete "service" "command-service" "microservices"
safe_delete "service" "command-service-nodeport" "microservices"
safe_delete "service" "payment-service" "microservices"
safe_delete "service" "payment-service-nodeport" "microservices"
safe_delete "service" "statistics-service" "microservices"
safe_delete "service" "statistics-service-nodeport" "microservices"

# 5. Delete ConfigMap
safe_delete "configmap" "microservices-config" "microservices"

# 6. Delete Namespace (optional - uncomment if you want to delete the namespace)
# echo "🗑️  Deleting namespace 'microservices'..."
# kubectl delete namespace microservices

echo ""
echo "✅ Cleanup completed successfully!"
echo ""
echo "📊 Remaining resources in microservices namespace:"
if kubectl get namespace microservices &> /dev/null; then
    kubectl get all -n microservices
else
    echo "Namespace 'microservices' has been deleted"
fi
