#!/bin/bash

# Cinema Chill Booking System - Status Check Script

echo "📊 Cinema Chill Booking System Status"
echo "====================================="

NAMESPACE="cinema-system"

echo ""
echo "🔍 Pod Status:"
kubectl get pods -n $NAMESPACE --sort-by=.metadata.creationTimestamp

echo ""
echo "⚖️  HPA Status:"
kubectl get hpa -n $NAMESPACE

echo ""
echo "🌐 Service Status:"
kubectl get services -n $NAMESPACE

echo ""
echo "💾 Persistent Volume Claims:"
kubectl get pvc -n $NAMESPACE

echo ""
echo "🚪 Ingress Status:"
kubectl get ingress -n $NAMESPACE

echo ""
echo "📈 Resource Usage:"
kubectl top pods -n $NAMESPACE --sort-by=cpu 2>/dev/null || echo "Metrics server not available"

echo ""
echo "🔗 Service URLs:"
echo "   API Gateway: http://cinema.local"
echo "   Health Check: http://cinema.local/actuator/health"

echo ""
echo "💡 Quick Commands:"
echo "   View logs: kubectl logs -f deployment/api-gateway -n $NAMESPACE"
echo "   Scale service: kubectl scale deployment booking-service --replicas=5 -n $NAMESPACE"
echo "   Restart deployment: kubectl rollout restart deployment/api-gateway -n $NAMESPACE"