# Cinema Chill Booking System - Low Level Design (LLD)

## 1. Purpose

This document describes the implementation details, API contracts, data models, and service interactions for the Cinema Chill Booking microservices platform.

## 2. Service Interfaces

### 2.1 API Gateway

#### Auth Endpoints
- `POST /api/auth/login`
  - Request body:
    ```json
    {
      "username": "testuser",
      "password": "secret"
    }
    ```
  - Response:
    - `200 OK` with JWT token
    - `401 Unauthorized` or `503 Service Unavailable`

- `POST /api/auth/register`
  - Request body:
    ```json
    {
      "username": "testuser",
      "password": "secret",
      "email": "test@example.com",
      "phone": "1234567890"
    }
    ```
  - Response:
    - `200 OK` with JWT token
    - `400 Bad Request` or `503 Service Unavailable`

- `POST /api/auth/validate`
  - Header: `Authorization: Bearer {{jwt_token}}`
  - Response: `200 OK` if valid, `400 Bad Request` if invalid.

### 2.2 User Service

- `GET /api/users/health`
  - Response: simple service status payload.

- `POST /api/users/authenticate`
  - Request body:
    ```json
    {
      "username": "testuser",
      "password": "secret"
    }
    ```
  - Response: `200 OK` with `userId`, or `401 Unauthorized`.

- `POST /api/users/register`
  - Request body:
    ```json
    {
      "username": "newuser",
      "password": "secret",
      "email": "newuser@example.com",
      "phone": "1234567890"
    }
    ```
  - Response: `200 OK` with `userId`, or `409 Conflict` if duplicate.

### 2.3 Event Service

- `GET /api/events/health`
- `GET /api/events`
  - Query params: `q`, `location`, `date`
  - Returns event search results.

- `GET /api/events/{eventId}`
- `GET /api/events/{eventId}/showtimes`

- `POST /api/events/admin/events`
  - Request: `AdminEventRequest`
- `POST /api/events/admin/showtimes`
  - Request: `AdminShowtimeRequest`

### 2.4 Search Service

- `GET /api/search/health`
- `GET /api/search`
  - Query params: `q`, `location`, `date`
  - Returns indexed results from Elasticsearch.

### 2.5 Booking Service

- `GET /api/bookings/user/{userId}`
- `GET /api/booking/{bookingId}`
- `GET /api/showtime/{showId}/seats`
- `POST /api/booking/reserve`
  - Request: `BookingReserveRequest`
  - Response: `BookingHoldResponse`

- `POST /api/booking/confirm`
  - Request: `BookingConfirmRequest`
  - Response: `BookingResponse`

- `DELETE /api/booking/release/{holdId}`

### 2.6 Payment Service

- `GET /api/payments/health`
- `POST /api/payments/process`
  - Request: `PaymentRequest`
  - Response: `PaymentResponse`
  - Publishes `payment.success` or `payment.failed` events to Kafka

### 2.7 Notification Service

- `GET /api/notifications/health`
- `POST /api/notifications/otp/send`
  - Request: `OtpRequest`
  - Response: `OtpResponse`
  - Generates and emails OTP for specified purpose
- `POST /api/notifications/otp/verify`
  - Request: `OtpVerificationRequest`
  - Response: `OtpResponse`
  - Validates OTP and returns verification result
- Listens to Kafka topics: `booking.confirmed`, `booking.cancelled`, `payment.success`, `payment.failed`
- Sends email notifications for all events

## 3. Data Models

### 3.1 Shared DTOs (common-lib)

- `AuthRequest`
  - `username`
  - `password`

- `AuthResponse`
  - `token`

- `BookingReserveRequest`
  - `showtimeId`
  - `userId`
  - `seatIds`

- `BookingHoldResponse`
  - `holdId`
  - `expiresAt`
  - `seatIds`

- `BookingConfirmRequest`
  - `holdId`
  - `paymentId`

- `BookingResponse`
  - Booking details after confirmation.

- `ErrorResponse`
  - `status`
  - `error`
  - `message`
  - `path`

- `AdminEventRequest`
  - Event metadata fields.

- `AdminShowtimeRequest`
  - Showtime details for event scheduling.

- `OtpRequest`
  - `email`, `purpose` (e.g., "registration", "password_reset")

- `OtpVerificationRequest`
  - `email`, `otp`, `purpose`

- `OtpResponse`
  - `email`, `purpose`, `success`, `message`, `expiresAt`

## 4. Component Design

### 4.1 API Gateway

- Configured in `api-gateway/src/main/resources/application.yml`.
- Routes requests to backend services using Spring Cloud Gateway.
- Applies JWT authentication via `JwtAuthenticationFilter`.
- Uses gateway route definitions for each service:
  - `user-service` → `http://localhost:8081`
  - `event-service` → `http://localhost:8082`
  - `booking-service` → `http://localhost:8083`
  - `search-service` → `http://localhost:8084`
  - `payment-service` → `http://localhost:8085`
  - `notification-service` → `http://localhost:8086`

### 4.2 Service Communication

- API Gateway forwards requests to services and returns HTTP responses.
- Auth requests are translated by `AuthService` using WebClient to the User Service.
- Search queries call the Search Service directly.
- Booking flows call Booking Service APIs and coordinate payment/notification through internal services.

### 4.3 Database Usage

- **PostgreSQL**
  - Primary store for bookings and user-related transactional data.

- **Cassandra**
  - Primary store for events, venues, and showtimes.

- **Elasticsearch**
  - Indexed search source for fast event query responses.

- **Redis**
  - Cache and temporary state for seat holds and TTL-based expiration.

- **Kafka**
  - Event bus for notification delivery and asynchronous state changes.

## 5. Sequence Flows

### 5.1 Authentication Flow

```mermaid
sequenceDiagram
  participant Client
  participant Gateway
  participant UserService

  Client->>Gateway: POST /api/auth/login
  Gateway->>UserService: POST /api/users/authenticate
  UserService-->>Gateway: 200 OK / userId
  Gateway-->>Client: 200 OK / JWT
```

### 5.2 Booking Reservation Flow

```mermaid
sequenceDiagram
  participant Client
  participant Gateway
  participant BookingService

  Client->>Gateway: POST /api/booking/reserve
  Gateway->>BookingService: POST /api/booking/reserve
  BookingService-->>Gateway: 201 Created / holdId
  Gateway-->>Client: 201 Created
```

### 5.3 Booking Confirmation Flow

```mermaid
sequenceDiagram
  participant Client
  participant Gateway
  participant BookingService
  participant PaymentService
  participant Kafka
  participant NotificationService

  Client->>Gateway: POST /api/booking/confirm
  Gateway->>BookingService: POST /api/booking/confirm
  BookingService->>PaymentService: POST /api/payments/process
  PaymentService-->>BookingService: Payment result
  alt Payment Success
    BookingService->>Kafka: payment.success event
    BookingService->>Kafka: booking.confirmed event
    Kafka->>NotificationService: payment.success
    Kafka->>NotificationService: booking.confirmed
    NotificationService->>Client: Payment success email
    NotificationService->>Client: Booking confirmed email
    BookingService-->>Gateway: Booking confirmed
  else Payment Failed
    BookingService->>Kafka: payment.failed event
    Kafka->>NotificationService: payment.failed
    NotificationService->>Client: Payment failed email
    BookingService-->>Gateway: Payment failed error
  end
  Gateway-->>Client: Response
```

## 6. Error Handling

- The gateway returns consistent `ErrorResponse` payloads for downstream failures.
- Auth-related errors return `401 Unauthorized` or `400 Bad Request`.
- User service unavailability returns `503 Service Unavailable`.
- Booking validation failures return `400 Bad Request`.

## 7. Deployment Details

- Each service is a standalone Spring Boot application.
- Services can be run via Maven or Docker Compose.
- Local ports are defined in service `application.yml` files.
- The gateway is the public entry point for service requests.

## 8. Implementation Notes

- Service endpoint contract definitions are implemented in controller classes under `src/main/java`.
- Shared request/response objects are stored in `common-lib` for consistent serialization.
- API gateway route definitions and JWT settings are stored in the gateway application YAML.
- An access token header named `Authorization` is required for protected routes.

## 9. Component Responsibility Matrix

| Component | Responsibilities | Implementation Files | Notes |
|---|---|---|---|
| API Gateway | Routing, JWT auth, request forwarding, fallback handling | `api-gateway/src/main/java/com/cinemachill/gateway/**`, `api-gateway/src/main/resources/application.yml` | Uses Spring Cloud Gateway and custom filters.
| User Service | Authenticate users, register users, return user health | `user-service/src/main/java/com/cinemachill/userservice/controller/UserController.java`, `user-service/src/main/java/com/cinemachill/userservice/service/UserService.java` | Returns `userId` on success.
| Event Service | Search events, retrieve event/showtime details, create events/showtimes | `event-service/src/main/java/com/cinemachill/eventservice/controller/EventController.java`, service classes | Admin-only create endpoints.
| Search Service | Process search queries and return results from Elasticsearch | `search-service/src/main/java/com/cinemachill/searchservice/controller/SearchController.java` | Query params: `q`, `location`, `date`.
| Booking Service | Seat hold, booking confirmation, release holds, booking retrieval | `booking-service/src/main/java/com/cinemachill/booking/controller/BookingFlowController.java`, service classes | Uses validation and returns 201 for reserve.
| Payment Service | Expose payment health and process payments | `payment-service/src/main/java/com/cinemachill/paymentservice/controller/PaymentController.java`, `PaymentService.java`, `KafkaProducerService.java` | Publishes payment events to Kafka for notification service.
| Notification Service | Health and event-driven notification dispatch, OTP generation and verification | `notification-service/src/main/java/com/cinemachill/notificationservice/service/NotificationService.java`, `OtpService.java` | Listens to booking and payment Kafka events, sends emails and OTPs.
| Common Library | DTO definitions and error models shared across services | `common-lib/src/main/java/com/cinemachill/common/dto/**` | Ensures consistency in request/response payloads.

## 9. Future Extension Points

- Add circuit breaker fallbacks for additional services beyond auth.
- Enable dynamic service discovery instead of static gateway URIs.
- Introduce API versioning for public endpoints.
- Add comprehensive logging and distributed tracing across microservices.
