# RideShare Backend System

A scalable **microservices-based ride-sharing backend** built with Spring Boot 3.x, featuring pooled rides, real-time tracking, optimized driver-passenger mapping, and asynchronous event processing.

## Tech Stack

| Technology | Purpose |
|:---|:---|
| **Spring Boot 3.2** | Application framework |
| **Spring MVC** | REST API development |
| **MySQL 8** | Relational database |
| **Hibernate/JPA** | ORM & optimized SQL joins |
| **Spring Security + JWT** | Stateless authentication |
| **Apache Kafka** | Asynchronous event processing |
| **Swagger/OpenAPI** | API documentation & testing |
| **Spring Cloud Gateway** | API routing & aggregation |
| **Docker Compose** | Local infrastructure |

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    API Gateway (:8080)                       │
│              JWT Validation + Route Forwarding               │
│              Aggregated Swagger Documentation                │
└──────┬──────────┬──────────┬──────────────┬─────────────────┘
       │          │          │              │
   ┌───▼──┐  ┌───▼──┐  ┌───▼───┐  ┌──────▼──────┐
   │ Auth │  │ User │  │ Ride  │  │   Driver    │
   │:8081 │  │:8082 │  │:8083  │  │   :8084     │
   └──┬───┘  └──┬───┘  └──┬────┘  └─────┬───────┘
      │         │         │              │
      │         │    ┌────▼──────────────▼────┐
      │         │    │     Apache Kafka       │
      │         │    │  ride-requested        │
      │         │    │  driver-assigned        │
      │         │    │  ride-completed         │
      │         │    └────────────────────────┘
   ┌──▼─────────▼──────────────────────────────┐
   │              MySQL 8.0                     │
   │  rideshare_auth | rideshare_user           │
   │  rideshare_ride | rideshare_driver         │
   └────────────────────────────────────────────┘
```

## Services

### 1. Auth Service (Port 8081)
- User registration and login
- JWT token generation and refresh
- BCrypt password hashing
- Role-based access control (RIDER, DRIVER, ADMIN)

### 2. User Service (Port 8082)
- Rider profile CRUD
- Driver profile management with vehicle details
- Driver availability toggling
- Haversine-based nearby driver search

### 3. Ride Service (Port 8083)
- Ride booking with automatic fare estimation
- Ride lifecycle management (REQUESTED → ACCEPTED → IN_PROGRESS → COMPLETED)
- Pooled ride support with fare splitting
- Kafka event publishing for async driver matching
- Ride history and analytics

### 4. Driver Service (Port 8084)
- Real-time driver location tracking
- Proximity-based driver matching (Haversine formula)
- Driver-ride assignment management (accept/reject)
- Kafka consumers for ride events

### 5. API Gateway (Port 8080)
- Single entry point for all services
- JWT token validation at gateway level
- Route forwarding to microservices
- Aggregated Swagger UI documentation
- CORS configuration

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose

### 1. Start Infrastructure
```bash
docker-compose up -d
```

### 2. Build All Modules
```bash
mvn clean install -DskipTests
```

### 3. Run Services
Start each service in separate terminals:
```bash
# Terminal 1: Auth Service
cd auth-service && mvn spring-boot:run

# Terminal 2: User Service
cd user-service && mvn spring-boot:run

# Terminal 3: Ride Service
cd ride-service && mvn spring-boot:run

# Terminal 4: Driver Service
cd driver-service && mvn spring-boot:run

# Terminal 5: API Gateway
cd api-gateway && mvn spring-boot:run
```

### 4. Access Swagger UI
- **Gateway (aggregated):** http://localhost:8080/swagger-ui.html
- **Auth Service:** http://localhost:8081/swagger-ui.html
- **User Service:** http://localhost:8082/swagger-ui.html
- **Ride Service:** http://localhost:8083/swagger-ui.html
- **Driver Service:** http://localhost:8084/swagger-ui.html

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|:---|:---|:---|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | User login |
| POST | `/api/auth/refresh` | Refresh access token |

### User Profiles
| Method | Endpoint | Description |
|:---|:---|:---|
| POST | `/api/users` | Create user profile |
| GET | `/api/users/{userId}` | Get user profile |
| PUT | `/api/users/{userId}` | Update user profile |

### Driver Profiles
| Method | Endpoint | Description |
|:---|:---|:---|
| POST | `/api/drivers` | Create driver profile |
| GET | `/api/drivers/{userId}` | Get driver profile |
| PATCH | `/api/drivers/{userId}/availability` | Toggle availability |
| PUT | `/api/drivers/{userId}/location` | Update location |
| GET | `/api/drivers/nearby` | Find nearby drivers |

### Rides
| Method | Endpoint | Description |
|:---|:---|:---|
| POST | `/api/rides` | Book a ride |
| GET | `/api/rides/{rideId}` | Get ride details |
| PUT | `/api/rides/{rideId}/status` | Update ride status |
| POST | `/api/rides/{rideId}/cancel` | Cancel ride |
| POST | `/api/rides/estimate-fare` | Estimate fare |
| GET | `/api/rides/history/{riderId}` | Ride history |

## Kafka Event Flow

```
1. Rider creates ride → RideService publishes "ride-requested" event
2. DriverService consumes "ride-requested" → finds nearest driver via Haversine
3. DriverService publishes "driver-assigned" event
4. RideService consumes "driver-assigned" → updates ride with driver info
5. On ride completion → RideService publishes "ride-completed" event
6. DriverService consumes "ride-completed" → frees driver for new rides
```

## Database Schema

The system uses **4 separate MySQL schemas** (one per service) with optimized indexes:
- `rideshare_auth` — users table
- `rideshare_user` — user_profiles, driver_profiles tables
- `rideshare_ride` — rides, ride_pools tables
- `rideshare_driver` — driver_locations, driver_assignments tables

All schemas are defined in `init-db/01-init-schema.sql`.
