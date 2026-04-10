# Cinema Chill Booking System - Kubernetes Deployment

This directory contains Kubernetes manifests for deploying the Cinema Chill Booking System to a Kubernetes cluster with horizontal scaling, self-healing pods, and service discovery.

## 🏗️ Architecture Overview

The system consists of:
- **API Gateway**: Entry point with JWT authentication and routing
- **User Service**: User management and authentication
- **Booking Service**: Seat booking with ACID transactions
- **Event Service**: Event catalog management (Cassandra)
- **Search Service**: Fast event search (Elasticsearch)
- **Payment Service**: Payment processing
- **Notification Service**: Email/SMS notifications

**Infrastructure Services:**
- PostgreSQL (user/booking data)
- Cassandra (event data)
- Elasticsearch (search index)
- Redis (caching and locks)
- Kafka (event streaming)
- Zookeeper (Kafka coordination)

## 🚀 Quick Start

### Prerequisites
- Kubernetes cluster (v1.24+)
- kubectl configured
- Docker registry access
- NGINX Ingress Controller installed

### Build and Push Images
```bash
# Build all services
mvn clean package -DskipTests

# Build Docker images
docker build -t cinema/api-gateway:latest api-gateway/
docker build -t cinema/user-service:latest user-service/
docker build -t cinema/booking-service:latest booking-service/
docker build -t cinema/event-service:latest event-service/
docker build -t cinema/search-service:latest search-service/
docker build -t cinema/payment-service:latest payment-service/
docker build -t cinema/notification-service:latest notification-service/

# Push to registry
docker push cinema/api-gateway:latest
# ... push other images
```

### Deploy to Kubernetes
```bash
# Make deploy script executable
chmod +x k8s/deploy.sh

# Deploy everything
./k8s/deploy.sh
```

## 📁 Manifest Structure

```
k8s/
├── namespace.yaml              # Cinema system namespace
├── configmap.yaml              # Application configuration
├── secret.yaml                 # Sensitive data (passwords)
├── postgres.yaml               # PostgreSQL database
├── cassandra.yaml              # Cassandra database
├── kafka.yaml                  # Kafka message broker
├── elasticsearch-redis.yaml    # Search and cache services
├── api-gateway.yaml            # API Gateway with HPA
├── user-service.yaml           # User service with HPA
├── booking-service.yaml        # Booking service with HPA
├── event-service.yaml          # Event service with HPA
├── search-service.yaml         # Search service with HPA
├── payment-notification-services.yaml  # Payment & notification with HPA
├── ingress.yaml                # External access routing
└── deploy.sh                   # Automated deployment script
```

## ⚖️ Horizontal Pod Autoscaling (HPA)

Each service is configured with HPA based on CPU and memory utilization:

| Service | Min Replicas | Max Replicas | CPU Target | Memory Target |
|---------|--------------|--------------|------------|---------------|
| API Gateway | 2 | 10 | 70% | 80% |
| User Service | 2 | 5 | 70% | - |
| Booking Service | 3 | 10 | 70% | 80% |
| Event Service | 2 | 6 | 70% | - |
| Search Service | 2 | 8 | 70% | 80% |
| Payment Service | 2 | 5 | 70% | - |
| Notification Service | 2 | 5 | 70% | - |

## 🔄 Self-Healing Features

- **Liveness Probes**: Restart unhealthy containers
- **Readiness Probes**: Remove unhealthy pods from service load balancing
- **Resource Limits**: Prevent resource exhaustion
- **Persistent Volumes**: Data persistence across pod restarts
- **Replica Sets**: Automatic pod replacement on failures

## 🔍 Service Discovery

Services communicate using Kubernetes DNS:
- `user-service.cinema-system.svc.cluster.local:8081`
- `booking-service.cinema-system.svc.cluster.local:8083`
- etc.

## 🌐 External Access

The system is accessible via NGINX Ingress:
- **Main URL**: `http://cinema.local`
- **API URL**: `http://api.cinema.local`

Add to your `/etc/hosts`:
```
127.0.0.1 cinema.local api.cinema.local
```

## 📊 Monitoring & Troubleshooting

### Check pod status
```bash
kubectl get pods -n cinema-system
```

### Check HPA status
```bash
kubectl get hpa -n cinema-system
```

### View logs
```bash
kubectl logs -f deployment/api-gateway -n cinema-system
```

### Check service endpoints
```bash
kubectl get services -n cinema-system
```

### Scale manually (if needed)
```bash
kubectl scale deployment booking-service --replicas=5 -n cinema-system
```

### Access pod shell
```bash
kubectl exec -it deployment/api-gateway -n cinema-system -- /bin/bash
```

## 🔧 Configuration

### Environment Variables
Key configurations are managed via ConfigMap and Secret:
- Database connections
- JWT secrets
- Kafka brokers
- Service URLs

### Resource Limits
Adjust resource requests/limits in deployment manifests based on your cluster capacity.

### Storage
Persistent volumes are used for databases and Elasticsearch. Ensure your cluster has sufficient storage capacity.

## 🧪 Testing the Deployment

### Health Checks
```bash
# API Gateway health
curl http://cinema.local/actuator/health

# Individual services
curl http://cinema.local/api/search/health
```

### Authentication Test
```bash
# Register user
curl -X POST http://cinema.local/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"pass","email":"test@cinema.local"}'

# Login
curl -X POST http://cinema.local/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"pass"}'
```

## 🆘 Troubleshooting

### Common Issues

1. **Pods not starting**: Check resource availability
   ```bash
   kubectl describe pod <pod-name> -n cinema-system
   ```

2. **Service communication**: Verify service discovery
   ```bash
   kubectl exec -it deployment/api-gateway -n cinema-system -- nslookup user-service
   ```

3. **Ingress not working**: Check ingress controller
   ```bash
   kubectl get ingress -n cinema-system
   kubectl describe ingress cinema-ingress -n cinema-system
   ```

4. **HPA not scaling**: Check metrics server
   ```bash
   kubectl get apiservices | grep metrics
   ```

### Logs and Debugging
```bash
# All pods
kubectl logs -l app=api-gateway -n cinema-system --tail=100

# Specific container
kubectl logs -f deployment/booking-service -c booking-service -n cinema-system
```

## 🔒 Security Considerations

- JWT tokens for API authentication
- Secrets for sensitive data
- Network policies (not included - add as needed)
- RBAC configuration (not included - add as needed)
- TLS certificates for production ingress

## 📈 Scaling Considerations

- **Database scaling**: Consider using database operators for PostgreSQL/Cassandra
- **Kafka scaling**: Add more brokers for high throughput
- **Elasticsearch scaling**: Use Elasticsearch operator for cluster management
- **Storage**: Use appropriate storage classes for production

## 🔄 Updates and Rollbacks

### Rolling updates
```bash
kubectl set image deployment/api-gateway api-gateway=cinema/api-gateway:v2.0 -n cinema-system
```

### Rollback
```bash
kubectl rollout undo deployment/api-gateway -n cinema-system
```

### Check rollout status
```bash
kubectl rollout status deployment/api-gateway -n cinema-system
```