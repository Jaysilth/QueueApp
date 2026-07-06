# Architecture

## System Overview

Smart Queue & Appointment Management System is a two-tier web application with a Spring Boot backend and React frontend.

## Architecture Diagram

```
┌──────────────┐     HTTP/WebSocket      ┌──────────────┐
│   Frontend   │ ◄──────────────────────► │   Backend    │
│  (React 19)  │      REST + STOMP       │ (Spring Boot)│
│   Vite+TS    │                          │   Java 21    │
└──────────────┘                          └──────┬───────┘
                                                 │
                                                 ▼
                                          ┌──────────────┐
                                          │  PostgreSQL   │
                                          │   Database    │
                                          └──────────────┘
```

## Backend Architecture (Layered)

```
Controller Layer (REST endpoints)
    │
    ▼
Service Layer (Business logic)
    │
    ▼
Repository Layer (Data access)
    │
    ▼
Entity Layer (JPA entities)
```

### Packages

```
com.queueapp.backend
├── controller/        # REST API controllers
│   ├── auth/         # Authentication endpoints
│   ├── public/       # Public endpoints (booking, services)
│   ├── staff/        # Staff endpoints (queue management)
│   └── admin/        # Admin endpoints (user/service management)
├── service/           # Business logic layer
├── repository/        # JPA repositories
├── entity/            # JPA entities
├── dto/              # Data Transfer Objects
│   ├── auth/         # Auth-related DTOs
│   └── websocket/    # WebSocket message DTOs
├── security/          # JWT auth, security config
├── config/            # Application configuration
├── webconfig/         # WebSocket configuration
└── errorhandling/     # Global exception handling
```

## Frontend Architecture

```
src/
├── components/     # Reusable UI components
├── pages/          # Page-level components
│   ├── HomePage
│   ├── BookingPage
│   ├── QueueStatusPage
│   ├── LoginPage
│   ├── StaffDashboard
│   └── AdminDashboard
├── layouts/        # Layout components
├── services/       # API service layer
├── hooks/          # Custom React hooks
├── store/          # State management (Zustand)
└── types/          # TypeScript type definitions
```

## Entity Relationship Diagram

```
┌─────────────┐       ┌──────────────────┐       ┌──────────────┐
│    users    │       │    services      │       │operating_hours│
├─────────────┤       ├──────────────────┤       ├──────────────┤
│ id (PK)     │       │ id (PK)          │       │ id (PK)      │
│ username    │       │ name             │       │ day_of_week  │
│ password    │       │ description      │       │ is_open      │
│ email       │       │ duration_minutes │       │ opening_time │
│ full_name   │       │ max_capacity     │       │ closing_time │
│ phone_number│       │ is_active        │       │ slot_duration│
│ role        │       └────────┬─────────┘       └──────────────┘
│ is_active   │                │ 1
│ created_at  │                │
│ last_login  │                │ *
└─────────────┘       ┌────────▼─────────┐
                      │ appointment_slots│
                      ├──────────────────┤
                      │ id (PK)          │
                      │ service_id (FK)  │──────┐
                      │ slot_date        │      │
                      │ slot_time        │      │
                      │ max_capacity     │      │
                      │ current_capacity │      │
                      └────────┬─────────┘      │
                               │ 1              │
                               │                │
                               │ *              │
                      ┌────────▼─────────┐      │
                      │   appointments   │      │
                      ├──────────────────┤      │
                      │ id (PK)          │      │
                      │ slot_id (FK)     │──────┘
                      │ queue_number     │
                      │ queue_position   │
                      │ customer_name    │
                      │ phone_number     │
                      │ email            │
                      │ status           │
                      │ appointment_date │
                      │ appointment_time │
                      │ estimated_wait   │
                      │ created_at       │
                      │ completed_at     │
                      └──────────────────┘
```

## REST API Endpoints

### Public Endpoints
- `GET /api/v1/services` - List active services
- `POST /api/v1/appointments/booking` - Book appointment
- `GET /api/v1/appointments/{queueNumber}` - Get appointment status

### Authentication
- `POST /api/v1/auth/login` - Staff/Admin login
- `POST /api/v1/auth/refresh` - Refresh JWT token

### Staff Endpoints (ROLE_STAFF, ROLE_ADMIN)
- `GET /api/v1/staff/dashboard` - Staff dashboard
- `GET /api/v1/staff/queue` - Today's queue
- `POST /api/v1/staff/queue/call/{id}` - Call customer
- `POST /api/v1/staff/queue/complete/{id}` - Complete appointment
- `POST /api/v1/staff/queue/skip/{id}` - Skip appointment

### Admin Endpoints (ROLE_ADMIN)
- `POST /api/v1/admin/users` - Create user
- `GET /api/v1/admin/users` - List users
- `PUT /api/v1/admin/users/{id}` - Update user
- `PATCH /api/v1/admin/users/{id}/toggle-active` - Toggle user active
- `POST /api/v1/admin/services` - Create service
- `GET /api/v1/admin/services` - List services
- `PUT /api/v1/admin/services/{id}` - Update service
- `PATCH /api/v1/admin/services/{id}/toggle-active` - Toggle service active
- `POST /api/v1/admin/operating-hours` - Set hours
- `GET /api/v1/admin/operating-hours` - Get hours

## WebSocket/STOMP Flow

```
Client subscribes to: /topic/queue (all queue updates)
Client subscribes to: /user/queue/appointment (personalized updates)

Server sends to /topic/queue when:
- Appointment booked
- Customer called
- Appointment completed
- Appointment skipped
- Queue positions recalculated
```

## Security

- JWT tokens with access/refresh flow
- BCrypt password hashing
- Role-based authorization (ROLE_STAFF, ROLE_ADMIN)
- Customers are guests (no account required)
- Stateless sessions
