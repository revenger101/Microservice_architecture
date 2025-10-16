#!/bin/bash

# Kubernetes Deployment Script for Microservices Architecture
# This script deploys all four microservices to a Kubernetes cluster

set -e

echo "🚀 Starting Kubernetes deployment for Microservices Architecture..."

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

# Function to wait for deployment to be ready
wait_for_deployment() {
    local deployment=$1
    local namespace=$2
    echo "⏳ Waiting for deployment $deployment to be ready..."
    kubectl wait --for=condition=available --timeout=300s deployment/$deployment -n $namespace
    echo "✅ Deployment $deployment is ready"
}

# Function to check if namespace exists
check_namespace() {
    if kubectl get namespace microservices &> /dev/null; then
        echo "✅ Namespace 'microservices' already exists"
    else
        echo "📦 Creating namespace 'microservices'..."
        kubectl apply -f namespace.yaml
        echo "✅ Namespace created"
    fi
}

# Deploy in order
echo "📦 Deploying Kubernetes manifests..."

# 1. Create namespace
check_namespace

# 2. Apply ConfigMap
echo "📦 Applying ConfigMap..."
kubectl apply -f configmap.yaml

# 3. Deploy services (ClusterIP and NodePort)
echo "📦 Deploying services..."
kubectl apply -f client-service-service.yaml
kubectl apply -f command-service-service.yaml
kubectl apply -f payment-service-service.yaml
kubectl apply -f statistics-service-service.yaml

# 4. Deploy applications
echo "📦 Deploying applications..."
kubectl apply -f client-service-deployment.yaml
kubectl apply -f command-service-deployment.yaml
kubectl apply -f payment-service-deployment.yaml
kubectl apply -f statistics-service-deployment.yaml

# 5. Wait for deployments to be ready
wait_for_deployment "client-service" "microservices"
wait_for_deployment "command-service" "microservices"
wait_for_deployment "payment-service" "microservices"
wait_for_deployment "statistics-service" "microservices"

# 6. Apply HPA (optional)
echo "📦 Applying Horizontal Pod Autoscaler..."
kubectl apply -f hpa.yaml

# 7. Apply Ingress (optional)
echo "📦 Applying Ingress..."
kubectl apply -f ingress.yaml

echo ""
echo "🎉 Deployment completed successfully!"
echo ""
echo "📊 Deployment Status:"
kubectl get pods -n microservices
echo ""
echo "🌐 Services:"
kubectl get services -n microservices
echo ""
echo "🔗 Access URLs:"
echo "  Client Service:     http://localhost:30081/clients"
echo "  Command Service:    http://localhost:30082/orders"
echo "  Payment Service:    http://localhost:30083/payments"
echo "  Statistics Service: http://localhost:30084/statistics/health"
echo ""
echo "📝 To access via Ingress (if configured):"
echo "  Add '127.0.0.1 microservices.local' to your /etc/hosts file"
echo "  Then access: http://microservices.local/statistics/overview"
echo ""
echo "🔍 Useful commands:"
echo "  kubectl get pods -n microservices"
echo "  kubectl logs -f deployment/statistics-service -n microservices"
echo "  kubectl describe pod <pod-name> -n microservices"
