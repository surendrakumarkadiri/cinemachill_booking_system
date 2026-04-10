# Cinema Chill Booking

A Spring Boot microservices platform for cinema ticket booking with high scalability and consistency requirements.

## Architecture

### Core Services
- **API Gateway** (Spring Cloud Gateway): Authentication, authorization, rate limiting, routing
- **User Service**: User profile, auth (JWT/OAuth2)
- **Search Service**: Event search (Elasticsearch) - Heavy read traffic (90%)
- **Event Service**: Events, venues, showtimes (Cassandra) - Source of truth
- **Booking Service**: Seat hold + booking (PostgreSQL) - Strong consistency (ACID)
- **Payment Service**: Integrates with Stripe/Razorpay
- **Notification Service**: Email/SMS via Kafka consumers

### Infrastructure
- **PostgreSQL**: Booking and user data (ACID required)
- **Cassandra**: Events, venues, showtimes (high write, scalable)
- **Elasticsearch**: Search index (fast queries)
- **Redis**: Caching + distributed locks
- **Kafka**: Event streaming (booking.confirmed, payment.failed, event.created)

### CAP Theorem Applied
- **Booking Service**: CP (Strong consistency) - No double booking allowed
- **Search Service**: AP (Eventually consistent) - CDC from Cassandra to Elasticsearch

## Key Features
- Event search by title, location, date
- Seat map viewing and selection
- Temporary seat holds (15 min TTL)
- Payment processing with idempotency
- Automatic hold expiry and seat release
- Kafka-based notifications (email/SMS)
- Admin event creation

## Build and Run

### Prerequisites
- Docker and Docker Compose
- Java 21
- Maven 3.8+

### Start Infrastructure
```bash
docker compose up -d zookeeper kafka postgres cassandra elasticsearch redis
```

### Build Services
```bash
mvn clean install
```

### Run Services Individually
```bash
mvn -pl api-gateway spring-boot:run &
mvn -pl user-service spring-boot:run &
mvn -pl event-service spring-boot:run &
mvn -pl search-service spring-boot:run &
mvn -pl booking-service spring-boot:run &
mvn -pl payment-service spring-boot:run &
mvn -pl notification-service spring-boot:run &
```

### Run with Docker Compose
```bash
docker compose up --build
```

## API Endpoints

### Search & Discovery
- `GET /api/search?q={query}&location={location}&date={date}` - Search events
- `GET /api/events/{eventId}` - Get event details
- `GET /api/events/{eventId}/showtimes` - Get showtimes for event

### Booking Flow
- `GET /api/showtime/{showId}/seats` - Get seat map
- `POST /api/booking/reserve` - Reserve seats (15 min hold)
- `POST /api/booking/confirm` - Confirm booking with payment
- `DELETE /api/booking/release/{holdId}` - Release held seats

### User Management
- `GET /api/bookings/user/{userId}` - Get user's bookings
- `GET /api/booking/{bookingId}` - Get booking details

### Admin
- `POST /api/events/admin/events` - Create event
- `POST /api/events/admin/showtimes` - Create showtime

## Ports
- API Gateway: 8080
- User Service: 8081
- Event Service: 8082
- Booking Service: 8083
- Search Service: 8084
- Payment Service: 8085
- Notification Service: 8086

## Databases
- PostgreSQL: localhost:5432 (bookingdb, userdb)
- Cassandra: localhost:9042 (eventdb)
- Elasticsearch: localhost:9200
- Redis: localhost:6379
- Kafka: localhost:9092
