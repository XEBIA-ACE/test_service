# E-commerce Platform Service

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.org/projects/jdk/17/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Node.js](https://img.shields.io/badge/Node.js-20-green.svg)](https://nodejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![MongoDB](https://img.shields.io/badge/MongoDB-7.0-green.svg)](https://www.mongodb.com/)
[![Docker](https://img.shields.io/badge/Docker-Compose-blue.svg)](https://docs.docker.com/compose/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## Description

The **E-commerce Platform Service** is a production-ready, cloud-native backend system built with a **hexagonal (ports & adapters) architecture**. It is composed of two cooperating microservices:

| Service | Runtime | Responsibility |
|---|---|---|
| **Core API** | Java 17 / Spring Boot 3.2 | User registration & authentication, product catalogue, order management, shopping-cart persistence, price calculation |
| **Notification Service** | Node.js 20 / Express | Email verification, password-reset emails, notification logging |

### Core Responsibilities

- **User Registration & Authentication** — Secure sign-up / sign-in with JWT tokens; optional email-verification flow delegated to the Notification Service.
- **Shopping Cart Management** — Add, update, and remove items from a per-user cart stored in MongoDB for low-latency reads and flexible schema evolution.
- **Price Calculation** — Real-time subtotal, discount, tax, and grand-total computation applied at cart-retrieval time.
- **Order Processing** — Checkout flow that converts a cart into a persisted order record in MySQL.
- **Notification Delivery** — Transactional emails (verification, password reset) dispatched asynchronously via the Node.js companion service.

---

## Technology Stack

| Layer | Technology | Version |
|---|---|---|
| Core language | Java | 17 (LTS) |
| Core framework | Spring Boot | 3.2 |
| Relational DB | MySQL | 8.0 |
| Document DB | MongoDB | 7.0 |
| Notification runtime | Node.js | 20 LTS |
| Notification framework | Express | 4.18 |
| Email transport | Nodemailer | 6.9 |
| Containerisation | Docker + Compose | latest |
| Build tool (Java) | Maven | 3.9 |
| Build tool (Node) | npm | 10+ |

---

## Architecture

This project follows **Hexagonal Architecture** (also known as *Ports & Adapters*), which cleanly separates business logic from infrastructure concerns and makes every external dependency replaceable without touching the domain.

```
┌─────────────────────────────────────────────────────────────┐
│                        Driving Side                         │
│          (REST Controllers, CLI, Scheduled Jobs)            │
└──────────────────────────┬──────────────────────────────────┘
                           │  Driving Ports (Input Ports)
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                      Application Core                       │
│                                                             │
│   ┌─────────────────────────────────────────────────────┐   │
│   │               Domain Model & Entities               │   │
│   │   User · Product · Order · Cart · Price             │   │
│   └─────────────────────────────────────────────────────┘   │
│                                                             │
│   ┌─────────────────────────────────────────────────────┐   │
│   │              Application Use Cases                  │   │
│   │  RegisterUser · ManageCart · CalculatePrice         │   │
│   │  PlaceOrder · SendVerificationEmail                 │   │
│   └─────────────────────────────────────────────────────┘   │
└──────────────────────────┬──────────────────────────────────┘
                           │  Driven Ports (Output Ports)
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                       Driven Side                           │
│   MySQL Adapter · MongoDB Adapter · Email Adapter           │
│   (JPA Repositories, MongoRepositories, RestTemplate)       │
└─────────────────────────────────────────────────────────────┘
```

### Java Package Structure

```
src/main/java/com/ecommerce/platform/
├── domain/                        # Pure domain model — no framework deps
│   ├── model/                     #   Entities & Value Objects
│   │   ├── User.java
│   │   ├── Product.java
│   │   ├── Order.java
│   │   ├── Cart.java
│   │   └── CartItem.java
│   └── exception/                 #   Domain exceptions
│       ├── UserAlreadyExistsException.java
│       └── CartItemNotFoundException.java
│
├── application/                   # Use-case orchestration (pure Java)
│   ├── port/
│   │   ├── in/                    #   Driving ports (interfaces)
│   │   │   ├── RegisterUserUseCase.java
│   │   │   ├── ManageCartUseCase.java
│   │   │   └── CalculatePriceUseCase.java
│   │   └── out/                   #   Driven ports (interfaces)
│   │       ├── UserRepository.java
│   │       ├── CartRepository.java
│   │       └── NotificationPort.java
│   └── service/                   #   Use-case implementations
│       ├── UserService.java
│       ├── CartService.java
│       └── PriceCalculationService.java
│
├── adapter/                       # Infrastructure adapters
│   ├── in/
│   │   └── web/                   #   REST controllers (driving)
│   │       ├── UserController.java
│   │       ├── CartController.java
│   │       └── HealthController.java
│   └── out/
│       ├── persistence/           #   DB adapters (driven)
│       │   ├── mysql/
│       │   │   ├── UserJpaRepository.java
│       │   │   └── UserPersistenceAdapter.java
│       │   └── mongodb/
│       │       ├── CartMongoRepository.java
│       │       └── CartPersistenceAdapter.java
│       └── notification/          #   Email adapter (driven)
│           └── NotificationRestAdapter.java
│
└── infrastructure/                # Framework configuration
    ├── config/
    │   ├── SecurityConfig.java
    │   ├── JwtConfig.java
    │   └── MongoConfig.java
    └── EcommercePlatformApplication.java
```

### Node.js Package Structure

```
node-service/
├── src/
│   ├── index.js                   # Express app bootstrap & server start
│   ├── routes/
│   │   └── notificationRoutes.js  # Route definitions
│   ├── controllers/
│   │   └── notificationController.js  # Request handlers
│   ├── models/
│   │   └── notificationLog.js     # Mongoose schema & model
│   └── middleware/
│       └── validateRequest.js     # Joi request validation middleware
├── __tests__/
│   └── health.test.js             # Jest + Supertest integration tests
├── Dockerfile
├── package.json
└── .env.example
```

---

## Prerequisites

Ensure the following tools are installed before getting started:

| Tool | Minimum Version | Install |
|---|---|---|
| Java JDK | 17+ | [Adoptium](https://adoptium.net/) |
| Maven | 3.9+ | [maven.apache.org](https://maven.apache.org/download.cgi) |
| Node.js | 20 LTS | [nodejs.org](https://nodejs.org/) |
| Docker | 24+ | [docs.docker.com](https://docs.docker.com/get-docker/) |
| Docker Compose | 2.20+ | Bundled with Docker Desktop |

---

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/your-org/ecommerce-platform-service.git
cd ecommerce-platform-service
```

### 2. Configure environment variables

```bash
# Root service (Spring Boot)
cp .env.example .env

# Notification service (Node.js)
cp node-service/.env.example node-service/.env
```

Open both `.env` files and replace all placeholder values (passwords, secrets, SMTP credentials) with real values.

### 3. Start infrastructure and services with Docker Compose

```bash
# Build images and start all containers in detached mode
docker-compose up --build -d

# Verify all containers are healthy
docker-compose ps
```

> **Tip:** On first run, MySQL and MongoDB need ~30 s to initialise. The `app` container will wait for them via `depends_on` health checks.

### 4. Run the Spring Boot application locally (optional — without Docker)

Ensure MySQL and MongoDB are reachable at the hosts defined in your `.env`, then:

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`.

### 5. Run the Node.js notification service locally (optional)

```bash
cd node-service
npm install
npm run dev
```

The notification service will be available at `http://localhost:3001`.

---

## API Endpoints

### Core Service (Spring Boot — port 8080)

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `GET` | `/health` | Service health check | No |
| `POST` | `/api/v1/users/register` | Register a new user account | No |
| `POST` | `/api/v1/users/login` | Authenticate and receive JWT | No |
| `GET` | `/api/v1/cart/{userId}` | Retrieve cart with calculated totals | Yes |
| `POST` | `/api/v1/cart/items` | Add an item to the cart | Yes |
| `PUT` | `/api/v1/cart/items/{productId}` | Update item quantity in the cart | Yes |
| `DELETE` | `/api/v1/cart/items/{productId}` | Remove an item from the cart | Yes |

#### Example — Register a user

```bash
curl -X POST http://localhost:8080/api/v1/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "jane.doe",
    "email": "jane@example.com",
    "password": "S3cur3P@ssw0rd!"
  }'
```

#### Example — Add item to cart

```bash
curl -X POST http://localhost:8080/api/v1/cart/items \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -d '{
    "userId": "user-uuid-here",
    "productId": "prod-001",
    "quantity": 2
  }'
```

### Notification Service (Node.js — port 3001)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/health` | Notification service health check |
| `POST` | `/api/v1/notifications/verify-email` | Send email verification message |

#### Example — Send verification email

```bash
curl -X POST http://localhost:3001/api/v1/notifications/verify-email \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user-uuid-here",
    "email": "jane@example.com",
    "verificationToken": "abc123token"
  }'
```

---

## Running Tests

### Java (Spring Boot)

```bash
# Run all tests
mvn test

# Run tests with coverage report (generates target/site/jacoco/index.html)
mvn test jacoco:report

# Run a specific test class
mvn test -Dtest=CartServiceTest
```

### Node.js (Notification Service)

```bash
cd node-service

# Run all tests
npm test

# Run tests in watch mode (development)
npm test -- --watch

# Run tests with coverage
npm test -- --coverage
```

---

## Environment Variables

All configurable values are documented in the respective `.env.example` files.

### Root service (`/.env.example`)

| Variable | Default | Description |
|---|---|---|
| `APP_PORT` | `8080` | HTTP port for the Spring Boot service |
| `APP_ENV` | `development` | Active Spring profile |
| `MYSQL_HOST` | `localhost` | MySQL hostname |
| `MYSQL_PORT` | `3306` | MySQL port |
| `MYSQL_DATABASE` | `ecommerce_db` | MySQL database name |
| `MYSQL_USERNAME` | `ecommerce_user` | MySQL username |
| `MYSQL_PASSWORD` | *(required)* | MySQL password |
| `MONGODB_HOST` | `localhost` | MongoDB hostname |
| `MONGODB_PORT` | `27017` | MongoDB port |
| `MONGODB_DATABASE` | `ecommerce_cart_db` | MongoDB database name |
| `MONGODB_USERNAME` | `ecommerce_user` | MongoDB username |
| `MONGODB_PASSWORD` | *(required)* | MongoDB password |
| `JWT_SECRET` | *(required)* | Secret key for signing JWTs |
| `JWT_EXPIRATION_MS` | `86400000` | JWT TTL in milliseconds (24 h) |
| `EMAIL_VERIFICATION_ENABLED` | `true` | Toggle email verification |
| `EMAIL_HOST` | `smtp.example.com` | SMTP server hostname |
| `EMAIL_PORT` | `587` | SMTP server port |
| `EMAIL_USERNAME` | `noreply@example.com` | SMTP username |
| `EMAIL_PASSWORD` | *(required)* | SMTP password |

### Notification service (`/node-service/.env.example`)

| Variable | Default | Description |
|---|---|---|
| `PORT` | `3001` | HTTP port for the notification service |
| `MONGODB_URI` | *(required)* | Full MongoDB connection string |
| `EMAIL_HOST` | *(required)* | SMTP server hostname |
| `EMAIL_PORT` | `587` | SMTP server port |
| `EMAIL_USERNAME` | *(required)* | SMTP username |
| `EMAIL_PASSWORD` | *(required)* | SMTP password |
| `EMAIL_FROM` | `noreply@example.com` | Sender address |
| `SPRING_SERVICE_URL` | `http://localhost:8080` | Base URL of the Core API |

---

## Docker

### Build images individually

```bash
# Spring Boot image
docker build -t ecommerce-app:latest .

# Node.js notification image
docker build -t ecommerce-notification:latest ./node-service
```

### Useful Compose commands

```bash
# View logs for all services
docker-compose logs -f

# View logs for a specific service
docker-compose logs -f app

# Restart a single service
docker-compose restart notification-service

# Stop and remove containers + volumes (full reset)
docker-compose down -v
```

---

## Contributing

1. Fork the repository.
2. Create a feature branch: `git checkout -b feature/my-new-feature`.
3. Commit your changes: `git commit -m 'feat: add some feature'`.
4. Push to the branch: `git push origin feature/my-new-feature`.
5. Open a Pull Request.

Please follow [Conventional Commits](https://www.conventionalcommits.org/) for commit messages.

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

```
MIT License

Copyright (c) 2024 E-commerce Platform Contributors

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
