# Cinema Chill Booking System - High Level Design (HLD)

## 1. Overview

The Cinema Chill Booking System is a Spring Boot-based microservices platform that supports cinema event discovery, seat reservation, booking confirmation, payment processing, and notifications. The system is designed for local development and deployment with Docker Compose, using a mix of ACID and eventually consistent data stores.

## 2. Objectives

- Provide a secure, scalable ticket booking workflow.
- Separate concerns across microservices for user management, event catalog, search, booking, payment, and notifications.
- Use an API Gateway for routing, authentication, authorization, and resiliency.
- Ensure booking consistency while enabling fast search and event discovery.

## 3. Architecture

### 3.1 System Components

- **API Gateway** (`api-gateway`)
  - Routes incoming requests to backend services.
  - Applies JWT authentication and authorization rules.
  - Provides centralized resiliency patterns.

- **User Service** (`user-service`)
  - Manages user authentication and registration.
  - Stores user credentials and profile information.

- **Event Service** (`event-service`)
  - Manages events, venues, and showtimes.
  - Exposes admin endpoints for event and showtime creation.

- **Search Service** (`search-service`)
  - Handles event search queries for title, location, and date.
  - Designed for heavy read traffic and fast response.

- **Booking Service** (`booking-service`)
  - Manages seat selection, temporary holds, and booking confirmations.
  - Ensures strong consistency for seat availability.

- **Payment Service** (`payment-service`)
  - Processes payment transactions and idempotent confirmations.

- **Notification Service** (`notification-service`)
  - Sends notifications via email/SMS based on events and booking state.
  - Provides OTP generation and verification for user authentication.

- **Common Library** (`common-lib`)
  - Shares DTOs, request/response models, and error payloads across services.

### 3.2 Infrastructure

- **PostgreSQL** for booking and user transaction data.
- **Cassandra** for event, venue, and showtime storage.
- **Elasticsearch** for fast event search indexing.
- **Redis** for caching, distributed locks, and TTL-based seat hold state.
- **Kafka** for asynchronous event streaming and notifications.

## 4. Deployment Topology

### Ports and Service Endpoints

| Service | Port | Base Path |
|---|---|---|
| API Gateway | 8080 | `/api/...` |
| User Service | 8081 | `/api/users/...` |
| Event Service | 8082 | `/api/events/...` |
| Booking Service | 8083 | `/api/...` |
| Search Service | 8084 | `/api/search...` |
| Payment Service | 8085 | `/api/payments...` |
| Notification Service | 8086 | `/api/notifications...` |

### API Gateway Routing

The API Gateway routes requests based on path predicates:

- `/api/users/**` → User Service
- `/api/events/**` → Event Service
- `/api/bookings/**` → Booking Service
- `/api/search/**` → Search Service
- `/api/payments/**` → Payment Service
- `/api/notifications/**` → Notification Service

Some routes are protected by JWT-based authentication filters; search and public event reads are allowed without auth.

## 5. Security Model

- JWT tokens are issued and validated by the API Gateway.
- Gateway enforces authentication for protected endpoints.
- The `validate` endpoint verifies token validity.
- All protected service traffic flows through the gateway, reducing service-level auth burden.

## 6. Non-functional Requirements

- **Scalability**: Independent services scale horizontally.
- **Resilience**: Gateway-level fallback handling ensures graceful degradation.
- **Consistency**: Booking service uses PostgreSQL to avoid double-booking.
- **Performance**: Search service provides fast responses via read-optimized index.

## 7. Data Flow

### 7.1 User Login

1. Client sends `POST /api/auth/login` to the API Gateway.
2. Gateway forwards authentication request to the User Service.
3. User Service validates credentials and returns user identity.
4. Gateway responds with a JWT token.

### 7.2 Event Search

1. Client sends `GET /api/search?q=...&location=...&date=...`.
2. Gateway sends request to Search Service.
3. Search Service returns matching event summaries.

### 7.3 Booking and Payment

1. Client requests seat availability via `GET /api/showtime/{showId}/seats`.
2. Client posts reservation request to `POST /api/booking/reserve`.
3. Booking Service creates a temporary seat hold.
4. Client confirms booking at `POST /api/booking/confirm`.
5. Booking Service calls Payment Service at `POST /api/payments/process`.
6. Payment Service processes payment and publishes success/failure events to Kafka.
7. Notification Service listens to payment events and sends email notifications.
8. Booking Service finalizes booking or releases hold based on payment result.

## 8. Resiliency and Fault Handling

- API Gateway uses resilience patterns for service downstream calls.
- User Service unavailability returns structured error payloads through gateway fallbacks.
- Gateway isolates authentication failures from service unavailability.

## 9. Assumptions and Constraints

- The system is designed for local deployment and Docker Compose orchestration.
- Service discovery is static via gateway route configuration.
- Event creation and showtime creation are admin-only operations.
- External payment provider integration is abstracted behind the Payment Service.

## 10. Architecture Diagram

```mermaid
flowchart LR
  Client[Client Application]
  Gateway[API Gateway]
  User[User Service]
  Event[Event Service]
  Search[Search Service]
  Booking[Booking Service]
  Payment[Payment Service]
  Notification[Notification Service]
  Postgres[PostgreSQL]
  Cassandra[Cassandra]
  Elasticsearch[Elasticsearch]
  Redis[Redis]
  Kafka[Kafka]

  Client -->|/api/auth, /api/search, /api/bookings, /api/booking, /api/payments| Gateway
  Gateway -->|/api/users/**| User
  Gateway -->|/api/events/**| Event
  Gateway -->|/api/search/**| Search
  Gateway -->|/api/bookings/**| Booking
  Gateway -->|/api/booking/**| Booking
  Gateway -->|/api/payments/**| Payment
  Gateway -->|/api/notifications/**| Notification

  User --> Postgres
  Booking --> Postgres
  Event --> Cassandra
  Search --> Elasticsearch
  Booking --> Redis
  Booking --> Kafka
  Notification --> Kafka
```

## 11. Component Responsibility Matrix

| Component | Responsibility | Key Interfaces | Data Stores |
|---|---|---|---|
| API Gateway | Request routing, auth enforcement, resiliency | `/api/auth/*`, `/api/search/*`, `/api/bookings/*`, `/api/booking/*`, `/api/payments/*`, `/api/notifications/*` | None |
| User Service | User login, registration, authentication | `/api/users/authenticate`, `/api/users/register`, `/api/users/health` | PostgreSQL |
| Event Service | Event CRUD, showtime management | `/api/events`, `/api/events/{id}`, `/api/events/admin/*` | Cassandra |
| Search Service | Event search query processing | `/api/search`, `/api/search/health` | Elasticsearch |
| Booking Service | Seat hold, booking lifecycle, confirmation | `/api/booking/reserve`, `/api/booking/confirm`, `/api/booking/release`, `/api/bookings/user/{userId}` | PostgreSQL, Redis |
| Payment Service | Payment processing and idempotency | `/api/payments/health` | External payment provider / internal store |
| Notification Service | Notification dispatch via events | `/api/notifications/health` | Kafka |
| Common Library | Shared DTO contracts and error models | Java shared dependency | None |
