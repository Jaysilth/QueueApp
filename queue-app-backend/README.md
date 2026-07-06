# Smart Queue & Appointment Management System - Backend

A web-based queue and appointment management platform for hospitals, banks, and government offices.

## Overview

Backend API server written in Java using Spring Boot 3.x. Handles authentication, queue management, booking system, and real-time WebSocket updates.

## Technology Stack

- **Java 21**
- **Spring Boot 3.x**
- **PostgreSQL**
- **JWT Authentication**
- **STOMP over WebSocket**
- **Spring Data JPA**

## Prerequisites

- Java 21+
- Maven 3.9+
- PostgreSQL

## Installation

### Local Development

1. Create `.env` file in project root with environment variables:
   ```
   # Database Configuration
   DB_URL=jdbc:postgresql://localhost:5432/queueapp
   DB_USERNAME=postgres
   DB_PASSWORD=postgres

   # JWT Configuration
   JWT_SECRET=your-super-secret-key-change-this-in-production
   JWT_EXPIRATION=3600000
   JWT_REFRESH_EXPIRATION=86400000

   # Server Configuration
   SERVER_PORT=8080
   SERVER_HOST=localhost

   # CORS Configuration
   CORS_ALLOWED_ORIGINS=http://localhost:3000
   ```

2. Run database migration:
   ```bash
   mvn flyway:migrate
   ```

3. Run the application:
   ```bash
   mvn spring-boot:run
   ```

### Docker Development

1. Create `docker-compose.yml` in project root
2. Run:
   ```bash
   docker-compose up -d
   ```

## Features

- Appointment booking with queue numbers
- Real-time queue status via WebSocket
- Staff dashboard for queue management
- Admin dashboard for user and service management
- JWT-based authentication with roles
- Responsive API with OpenAPI/Swagger documentation

## Project Structure

```
queue-app-backend/
├── src/main/java/com/queueapp/backend/
│   ├── controller/          # REST endpoints
│   ├── service/             # Business logic
│   ├── repository/          # Data access layer
│   ├── dto/                 # Data transfer objects
│   ├── security/            # Authentication/authorization
│   ├── config/              # Spring configuration
│   └── errorhandling/       # Global error handling
├── src/main/resources/
│   ├── application.properties
│   └── static/              # Static resources
└── target/                  # Build output
```

## API Endpoints

All endpoints are prefixed with `/api/v1`

### Public Endpoints

- `POST /api/v1/services` - Create a new service
- `GET /api/v1/services` - Get available services
- `POST /api/v1/appointments/booking` - Book an appointment
- `GET /api/v1/appointments/{queueNumber}` - Get appointment by queue number

### Authentication Endpoints

- `POST /api/v1/auth/login` - Authenticate user and get JWT tokens
- `POST /api/v1/auth/refresh` - Refresh JWT token

### Staff/Admin Endpoints

- `GET /api/v1/queue` - Get today's queue
- `POST /api/v1/queue/call/{queueNumber}` - Call next customer
- `POST /api/v1/queue/complete/{queueNumber}` - Mark appointment as completed
- `POST /api/v1/queue/skip/{queueNumber}` - Skip absent customer
- `GET /api/v1/staff` - Get all staff users
- `GET /api/v1/admin` - Get all admin users

## Testing

Run unit tests:
```bash
mvn test
```

Run integration tests:
```bash
mvn verify
```

## CI/CD

This project is designed to be deployed on Render with automatic CI/CD.
