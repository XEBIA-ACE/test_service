# AGENTS.md — E-commerce Platform Service

> **Purpose:** This file is the authoritative scaffold specification for the E-commerce Platform Service. Every AI agent working on this repository must read and follow this document before writing a single line of code.

---

## 1. Stack

| Technology | Role |
|---|---|
| **Java 21 (Spring Boot 3.x)** | Core backend service — user registration, authentication, business logic |
| **Node.js 20 (Express 4.x)** | Cart microservice — shopping cart CRUD, price calculation |
| **MySQL 8.x** | Relational persistence — users, orders, verified email tokens |
| **MongoDB 7.x** | Document persistence — cart state, product catalogue snapshots |
| **Docker / Docker Compose** | Container orchestration for all services and databases |
| **Maven (Spring Boot)** | Java dependency management and build lifecycle |
| **npm / pnpm (Node.js)** | Node dependency management |
| **Spring Security + JWT** | Authentication and authorisation on the Java service |
| **Mongoose** | ODM for MongoDB in the Node.js cart service |
| **Spring Data JPA + Hibernate** | ORM for MySQL in the Java service |
| **Flyway** | MySQL schema versioning and migrations |
| **JavaMail / SendGrid SDK** | Email verification dispatch |
| **JUnit 5 + Mockito** | Java unit and integration testing |
| **Jest + Supertest** | Node.js unit and integration testing |
| **GitHub Actions** | CI pipeline |

---

## 2. Project Structure

```
ecommerce-platform/
│
├── AGENTS.md                          # This file — read before anything else
├── tasks.md                           # Agent-generated task checklist (created before coding)
├── docker-compose.yml                 # Orchestrates all services + databases
├── docker-compose.override.yml        # Local dev overrides (ports, volumes, hot-reload)
├── .env.example                       # Template for all required environment variables
├── .gitignore
├── README.md
│
├── user-service/                      # Java Spring Boot — user registration & auth
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/ecommerce/userservice/
│       │   │   ├── UserServiceApplication.java        # Spring Boot entry point
│       │   │   ├── config/
│       │   │   │   ├── SecurityConfig.java            # Spring Security + JWT filter chain
│       │   │   │   ├── JwtConfig.java                 # JWT properties binding
│       │   │   │   └── MailConfig.java                # JavaMail / SendGrid config
│       │   │   ├── controller/
│       │   │   │   ├── AuthController.java            # POST /auth/register, POST /auth/verify, POST /auth/login
│       │   │   │   └── UserController.java            # GET /users/{id} (authenticated)
│       │   │   ├── dto/
│       │   │   │   ├── RegisterRequestDto.java
│       │   │   │   ├── RegisterResponseDto.java
│       │   │   │   ├── LoginRequestDto.java
│       │   │   │   └── LoginResponseDto.java
│       │   │   ├── entity/
│       │   │   │   ├── User.java                      # JPA entity mapped to MySQL `users` table
│       │   │   │   └── EmailVerificationToken.java    # JPA entity for verification tokens
│       │   │   ├── exception/
│       │   │   │   ├── GlobalExceptionHandler.java    # @ControllerAdvice
│       │   │   │   ├── UserAlreadyExistsException.java
│       │   │   │   └── InvalidTokenException.java
│       │   │   ├── repository/
│       │   │   │   ├── UserRepository.java            # Spring Data JPA
│       │   │   │   └── EmailVerificationTokenRepository.java
│       │   │   ├── security/
│       │   │   │   ├── JwtTokenProvider.java          # Token generation and validation
│       │   │   │   └── JwtAuthenticationFilter.java   # OncePerRequestFilter
│       │   │   └── service/
│       │   │       ├── UserService.java               # Interface
│       │   │       ├── UserServiceImpl.java           # Business logic
│       │   │       ├── EmailService.java              # Interface
│       │   │       └── EmailServiceImpl.java          # Sends verification emails
│       │   └── resources/
│       │       ├── application.yml                    # Base configuration
│       │       ├── application-dev.yml                # Dev profile
│       │       ├── application-prod.yml               # Prod profile
│       │       └── db/migration/
│       │           ├── V1__create_users_table.sql
│       │           └── V2__create_email_verification_tokens_table.sql
│       └── test/
│           └── java/com/ecommerce/userservice/
│               ├── controller/
│               │   └── AuthControllerTest.java        # MockMvc integration tests
│               ├── service/
│               │   ├── UserServiceImplTest.java        # Unit tests with Mockito
│               │   └── EmailServiceImplTest.java
│               ├── repository/
│               │   └── UserRepositoryTest.java        # @DataJpaTest slice tests
│               └── security/
│                   └── JwtTokenProviderTest.java
│
├── cart-service/                      # Node.js Express — cart operations & pricing
│   ├── Dockerfile
│   ├── package.json
│   ├── pnpm-lock.yaml
│   ├── jest.config.js
│   ├── .eslintrc.js
│   └── src/
│       ├── app.js                     # Express app factory (no listen call — testable)
│       ├── server.js                  # Entry point — calls app.listen()
│       ├── config/
│       │   ├── db.js                  # Mongoose connection setup
│       │   └── env.js                 # Validated env vars via dotenv + joi
│       ├── controllers/
│       │   └── cartController.js      # Route handler functions
│       ├── middleware/
│       │   ├── authMiddleware.js      # Validates JWT from user-service
│       │   ├── errorHandler.js        # Centralised error response middleware
│       │   └── validateRequest.js     # Joi schema validation middleware
│       ├── models/
│       │   └── Cart.js                # Mongoose schema/model
│       ├── routes/
│       │   └── cartRoutes.js          # POST /cart, GET /cart/:userId, PATCH /cart/:userId/items, DELETE /cart/:userId/items/:itemId
│       ├── services/
│       │   ├── cartService.js         # Cart add/remove/update logic
│       │   └── pricingService.js      # Total price calculation logic
│       └── utils/
│           └── logger.js              # Winston logger
│   └── tests/
│       ├── unit/
│       │   ├── cartService.test.js
│       │   └── pricingService.test.js
│       └── integration/
│           └── cartRoutes.test.js     # Supertest against in-memory MongoDB
│
└── .github/
    └── workflows/
        ├── ci-user-service.yml        # Java CI pipeline
        └── ci-cart-service.yml        # Node.js CI pipeline
```

---

## 3. Required Workflow

The agent **must** execute steps in this exact order. Do not skip or reorder steps.

### Step 1 — Read All Specifications
- Read `AGENTS.md` (this file) completely before touching any file.
- Read any story-level spec files present in the repository.
- Identify all acceptance criteria and map them to implementation tasks.

### Step 2 — Create `tasks.md`
- Create `tasks.md` at the repository root **before writing any source code**.
- Structure it as a Markdown checklist with sections: `[ ] Scaffold`, `[ ] Implementation`, `[ ] Tests`, `[ ] Docker`, `[ ] CI`, `[ ] Validation`.
- Every discrete unit of work must be its own checkbox item.
- Example entry: `- [ ] Implement UserServiceImpl.registerUser() with duplicate-email guard`

### Step 3 — Scaffold the Project Structure
- Create every directory and placeholder file from Section 2 exactly as specified.
- Initialise the Java project with `mvn archetype:generate` or write `pom.xml` directly.
- Initialise the Node project with `pnpm init` and install dependencies listed in Section 1.
- Populate `.env.example` with every environment variable referenced anywhere in code.

### Step 4 — Implement Features
- Implement features in dependency order: entities → repositories → services → controllers → routes.
- Mark each `tasks.md` checkbox as complete (`[x]`) immediately after finishing that unit.
- Never leave a partially implemented method without a `// TODO:` comment and a corresponding open task.

### Step 5 — Write and Run Tests
- Write tests **alongside** implementation, not after all code is complete.
- Achieve ≥ 90% line and branch coverage before proceeding to Docker setup.
- Run Java tests: `mvn verify` from `user-service/`.
- Run Node tests: `pnpm test --coverage` from `cart-service/`.
- All tests must pass with zero failures before moving to Step 6.

### Step 6 — Docker Validation
- Build all images: `docker compose build`.
- Start the full stack: `docker compose up -d`.
- Execute smoke tests: hit each service's `/actuator/health` (Java) and `/health` (Node) endpoint and assert HTTP 200.
- Tear down: `docker compose down -v`.

### Step 7 — Final Validation Checklist
Before declaring work complete, verify every item:
- `tasks.md` has zero unchecked boxes.
- `mvn verify` passes with ≥ 90% coverage.
- `pnpm test --coverage` passes with ≥ 90% coverage.
- `docker compose up -d` starts all containers without errors.
- All environment variables documented in `.env.example`.
- No secrets or credentials committed to source.

---

## 4. Coding Conventions

### General
- All code, comments, and documentation must be written in **English**.
- No magic strings or numbers — use named constants or enum values.
- Every public method must have a Javadoc (Java) or JSDoc (Node) comment.

### Java (Spring Boot)
| Concern | Convention |
|---|---|
| Package root | `com.ecommerce.userservice` |
| Class naming | PascalCase; suffix by layer: `*Controller`, `*Service`, `*ServiceImpl`, `*Repository`, `*Entity`, `*Dto` |
| Method naming | camelCase verbs: `registerUser()`, `sendVerificationEmail()`, `findByEmail()` |
| DTOs | Immutable Java Records where possible; use `@Valid` on all controller parameters |
| Exceptions | Custom checked exceptions in `exception/` package; always caught and mapped in `GlobalExceptionHandler` |
| Transactions | `@Transactional` on `*ServiceImpl` methods that write to the database |
| Configuration | All config via `application.yml` profiles; bind with `@ConfigurationProperties` |
| Logging | SLF4J + Logback; `private static final Logger log = LoggerFactory.getLogger(ClassName.class)` |
| Security | Passwords hashed with BCrypt (strength ≥ 12); never log passwords or tokens |

### Node.js (Express)
| Concern | Convention |
|---|---|
| Module format | CommonJS (`require`/`module.exports`) — consistent throughout |
| File naming | camelCase for files: `cartService.js`, `pricingService.js` |
| Function naming | camelCase verbs: `addItemToCart()`, `removeItemFromCart()`, `calculateTotal()` |
| Error handling | All async route handlers wrapped with `asyncHandler` utility; errors propagate to `errorHandler` middleware |
| Validation | Joi schemas defined inline in `validateRequest.js` or co-located with routes |
| Environment | All env vars accessed exclusively through `config/env.js`; never `process.env` directly in business logic |
| Logging | Winston logger from `utils/logger.js`; structured JSON in production |
| Mongoose models | Define schema with explicit field types, `required`, and `default` values; enable `timestamps: true` |

### REST API Conventions
- HTTP verbs: `POST` create, `GET` read, `PATCH` partial update, `DELETE` remove.
- Response envelope: `{ "data": {}, "message": "", "status": 200 }`.
- Error envelope: `{ "error": { "code": "USER_ALREADY_EXISTS", "message": "..." }, "status": 409 }`.
- All endpoints return `Content-Type: application/json`.
- Use HTTP 422 for validation errors, 409 for conflicts, 401 for auth failures, 404 for not found.

---

## 5. Testing

### Java — JUnit 5 + Mockito

**Unit tests** (`src/test/java/.../service/`)
- Test each `*ServiceImpl` method in isolation.
- Mock all dependencies with `@Mock` / `@InjectMocks`.
- Name tests: `methodName_stateUnderTest_expectedBehaviour()`.
- Example: `registerUser_whenEmailAlreadyExists_throwsUserAlreadyExistsException()`

**Slice tests** (`src/test/java/.../repository/`)
- Use `@DataJpaTest` with an H2 in-memory database.
- Test custom query methods and constraint violations.

**Integration tests** (`src/test/java/.../controller/`)
- Use `@SpringBootTest(webEnvironment = RANDOM_PORT)` + `@AutoConfigureMockMvc`.
- Use Testcontainers for MySQL when testing full persistence stack.
- Test full HTTP request/response cycles including headers and status codes.

**Run tests:**
```bash
cd user-service
mvn verify -Pcoverage          # Runs JaCoCo; fails build below 90% coverage
```

**Coverage enforcement** (`pom.xml`):
```xml
<plugin>
  <groupId>org.jacoco</groupId>
  <artifactId>jacoco-maven-plugin</artifactId>
  <configuration>
    <rules>
      <rule>
        <limits>
          <limit>
            <counter>LINE</counter>
            <minimum>0.90</minimum>
          </limit>
          <limit>
            <counter>BRANCH</counter>
            <minimum>0.90</minimum>
          </limit>
        </limits>
      </rule>
    </rules>
  </configuration>
</plugin>
```

---

### Node.js — Jest + Supertest

**Unit tests** (`tests/unit/`)
- Test each service function in isolation using Jest mocks.
- Mock Mongoose models with `jest.mock('../models/Cart')`.
- Name test files: `<module>.test.js`.

**Integration tests** (`tests/integration/`)
- Use `mongodb-memory-server` for in-process MongoDB.
- Use Supertest against the Express `app` (not `server.js`).
- Assert status codes, response envelopes, and database state.

**Run tests:**
```bash
cd cart-service
pnpm test --coverage --coverageThreshold='{"global":{"lines":90,"branches":90}}'
```

**`jest.config.js`:**
```js
module.exports = {
  testEnvironment: 'node',
  coverageDirectory: 'coverage',
  collectCoverageFrom: ['src/**/*.js'],
  coverageThreshold: {
    global: { lines: 90, branches: 90, functions: 90, statements: 90 }
  }
};
```

---

## 6. Docker & CI

### Dockerfiles

**`user-service/Dockerfile`** (multi-stage):
```dockerfile
# Stage 1 — Build
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.