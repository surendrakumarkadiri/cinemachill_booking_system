#!/bin/bash

# Cinema Chill Booking System - Kubernetes Deployment Script

set -e

echo "🚀 Deploying Cinema Chill Booking System to Kubernetes..."

# Create namespace
echo "📦 Creating namespace..."
kubectl apply -f k8s/namespace.yaml

# Deploy infrastructure
echo "🏗️  Deploying infrastructure services..."
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/postgres.yaml
kubectl apply -f k8s/cassandra.yaml
kubectl apply -f k8s/kafka.yaml
kubectl apply -f k8s/elasticsearch-redis.yaml

# Wait for infrastructure to be ready
echo "⏳ Waiting for infrastructure services to be ready..."
kubectl wait --for=condition=available --timeout=300s deployment/postgres -n cinema-system
kubectl wait --for=condition=available --timeout=300s deployment/cassandra -n cinema-system
kubectl wait --for=condition=available --timeout=300s deployment/zookeeper -n cinema-system
kubectl wait --for=condition=available --timeout=300s deployment/kafka -n cinema-system
kubectl wait --for=condition=available --timeout=300s deployment/elasticsearch -n cinema-system
kubectl wait --for=condition=available --timeout=300s deployment/redis -n cinema-system

# Deploy application services
echo "🎬 Deploying application services..."
kubectl apply -f k8s/user-service.yaml
kubectl apply -f k8s/event-service.yaml
kubectl apply -f k8s/booking-service.yaml
kubectl apply -f k8s/search-service.yaml
kubectl apply -f k8s/payment-notification-services.yaml
kubectl apply -f k8s/api-gateway.yaml

# Deploy ingress
echo "🌐 Deploying ingress..."
kubectl apply -f k8s/ingress.yaml

# Wait for application services to be ready
echo "⏳ Waiting for application services to be ready..."
kubectl wait --for=condition=available --timeout=300s deployment/user-service -n cinema-system
kubectl wait --for=condition=available --timeout=300s deployment/event-service -n cinema-system
kubectl wait --for=condition=available --timeout=300s deployment/booking-service -n cinema-system
kubectl wait --for=condition=available --timeout=300s deployment/search-service -n cinema-system
kubectl wait --for=condition=available --timeout=300s deployment/payment-service -n cinema-system
kubectl wait --for=condition=available --timeout=300s deployment/notification-service -n cinema-system
kubectl wait --for=condition=available --timeout=300s deployment/api-gateway -n cinema-system

echo "✅ Deployment completed successfully!"
echo ""
echo "🔗 Service URLs:"
echo "   API Gateway: http://cinema.local"
echo "   Alternative: http://api.cinema.local"
echo ""
echo "📊 Monitoring commands:"
echo "   kubectl get pods -n cinema-system"
echo "   kubectl get hpa -n cinema-system"
echo "   kubectl get services -n cinema-system"
echo "   kubectl logs -f deployment/api-gateway -n cinema-system"