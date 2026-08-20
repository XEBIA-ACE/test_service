# User Management Service

A production-ready **Spring Boot 3 / Java 21** microservice that handles user registration, authentication, and session management using **OAuth 2.0 / JWT** tokens.

Built following **Hexagonal Architecture** (Ports & Adapters) to keep the domain model free of framework concerns.

---

## Table of Contents

- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Run Locally](#run-locally)
  - [Run with Docker](#run-with-docker)
- [API Reference](#api-reference)
- [Configuration](#configuration)
- [Testing](#testing)
- [Project Structure](#project-structure)

---

## Architecture

```
src/main/java/com/example/usermanagement/
├── domain/                     # Pure business entities & exceptions (no framework deps)
│   ├── model/
│   │   ├── User.java
│   │   └── UserStatus.java
│   └── exception/
│       ├── UserAlreadyExistsException.java
│       ├── UserNotFoundException.java
│       └── InvalidCredentialsException.java
│
├── application/                # Use-case orchestration
│   ├── port/
│   │   ├── in/                 # Inbound ports (interfaces consumed by adapters)
│   │   │   ├── RegisterUserUseCase.java
│   │   │   ├── AuthenticateUserUseCase.java
│   │   │   └── command/
│   │   └── out/                # Outbound ports (interfaces implemented by adapters)
│   │       ├── UserRepository.java
│   │       ├── PasswordEncoder.java
│   │       └── TokenProvider.java
│   └── service/                # Use-case implementations
│       ├── RegisterUserService.java
│       └── AuthenticateUserService.java
│
├── adapter/
│   ├── in/
│   │   └── web/                # REST controllers (inbound adapters)
│   │       ├── UserController.java
│   │       ├── HealthController.java
│   │       ├── GlobalExceptionHandler.java
│   │       └── dto/
│   └── out/
│       ├── persistence/        # In-memory / JPA repository adapters
│       └── token/              # JWT token provider adapter
│
└── config/                     # Spring configuration beans
    └── SecurityConfig.java
```

---

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.x |
| Security | Spring Security + JWT (jjwt) |
| Build | Maven |
| Container | Docker (eclipse-temurin:21-jre-alpine) |
| Testing | JUnit 5, Spring Boot Test, MockMvc |

---

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+
- Docker (optional)

### Run Locally

```bash
# 1. Copy and configure environment variables
cp .env.example .env
# Edit .env — at minimum set JWT_SECRET to a 32+ character string

# 2. Build
./mvnw clean package -DskipTests

# 3. Run
./mvnw spring-boot:run
```

The service starts on `http://localhost:8080`.

### Run with Docker

```bash
# Build image
docker build -t user-management-service:latest .

# Run container
docker run -p 8080:8080 \
  -e JWT_SECRET=your-super-secret-key-at-least-32-chars \
  user-management-service:latest
```

---

## API Reference

### Health Check

```
GET /api/v1/health
```

**Response 200**
```json
{ "status": "UP" }
```

---

### Register User

```
POST /api/v1/users/register
Content-Type: application/json
```

**Request body**
```json
{
  "email": "alice@example.com",
  "password": "s3cur3P@ss",
  "firstName": "Alice",
  "lastName": "Smith"
}
```

**Response 201**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "email": "alice@example.com",
  "firstName": "Alice",
  "lastName": "Smith",
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:30:00Z"
}
```

---

### Authenticate (Login)

```
POST /api/v1/users/login
Content-Type: application/json
```

**Request body**
```json
{
  "email": "alice@example.com",
  "password": "s3cur3P@ss"
}
```

**Response 200**
```json
{
  "accessToken": "<signed-jwt>"
}
```

---

## Configuration

All configuration is driven by environment variables (see `.env.example`):

| Variable | Default | Description |
|---|---|---|
| `SERVER_PORT` | `8080` | HTTP port |
| `JWT_SECRET` | *(required)* | HMAC-SHA256 signing key (≥ 32 chars) |
| `JWT_EXPIRATION_MS` | `3600000` | Token lifetime in ms (1 hour) |

---

## Testing

```bash
# Run all tests
./mvnw test

# Run with coverage report
./mvnw verify
```

Tests are located under `src/test/java/` and cover:

- `HealthControllerTest` — verifies `GET /api/v1/health` returns `200 {"status":"UP"}`
- `RegisterUserServiceTest` — unit tests for registration use case
- `AuthenticateUserServiceTest` — unit tests for authentication use case

---

## License

Internal service — see your organisation's software licence policy.
