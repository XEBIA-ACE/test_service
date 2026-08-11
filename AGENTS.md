# AGENTS.md — User Management Service

## 1. Stack

| Technology | Role |
|---|---|
| **Java 21 (LTS)** | Core backend runtime for the Spring-based authentication and user management layer |
| **Spring Boot 3.x** | Application framework; auto-configuration, embedded Tomcat, actuator endpoints |
| **Spring Security 6.x** | Authentication filters, session management, method-level security |
| **Spring OAuth 2.0 Resource Server** | JWT validation, opaque token introspection, external IdP integration |
| **Spring OAuth 2.0 Client** | Federation with external providers (Google, GitHub, LDAP, etc.) |
| **Spring Data JPA / Hibernate** | ORM layer; entity mapping, repository abstractions |
| **Flyway** | Database schema versioning and migration |
| **PostgreSQL 16** | Primary relational store for user records, credentials, and profile data |
| **Node.js 20 LTS** | Lightweight BFF (Backend-for-Frontend) / API gateway layer |
| **Express 4.x** | HTTP routing, middleware pipeline, request validation on the Node layer |
| **Zod** | Runtime schema validation for incoming profile payloads on the Node layer |
| **Axios** | HTTP client for Node → Spring service communication |
| **Passport.js** | OAuth 2.0 strategy middleware on the Node layer |
| **Jest + Supertest** | Unit and integration testing for the Node/Express layer |
| **JUnit 5 + Mockito** | Unit and integration testing for the Java/Spring layer |
| **Testcontainers** | Spin up real PostgreSQL instances in Java integration tests |
| **Docker / Docker Compose** | Containerisation and local orchestration |
| **GitHub Actions** | CI pipeline |

---

## 2. Project Structure

```
user-management-service/
├── AGENTS.md                          # This file
├── tasks.md                           # Agent-generated task tracker (created before coding starts)
├── docker-compose.yml                 # Local orchestration: app-java, app-node, postgres
├── .env.example                       # Environment variable template (never commit .env)
├── .github/
│   └── workflows/
│       └── ci.yml                     # GitHub Actions pipeline
│
├── java-service/                      # Spring Boot authentication & user-data service
│   ├── Dockerfile
│   ├── pom.xml                        # Maven build descriptor
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/company/usermgmt/
│   │   │   │   ├── UserManagementApplication.java   # @SpringBootApplication entry point
│   │   │   │   ├── config/
│   │   │   │   │   ├── SecurityConfig.java           # SecurityFilterChain, OAuth2, JWT config
│   │   │   │   │   ├── OAuth2ClientConfig.java       # External IdP registration beans
│   │   │   │   │   └── CorsConfig.java               # CORS rules for Node BFF
│   │   │   │   ├── controller/
│   │   │   │   │   ├── AuthController.java           # POST /auth/login, POST /auth/refresh
│   │   │   │   │   └── UserProfileController.java    # GET/PUT /users/{id}/profile
│   │   │   │   ├── service/
│   │   │   │   │   ├── AuthService.java              # Credential validation, token issuance
│   │   │   │   │   ├── UserProfileService.java       # Profile CRUD, validation orchestration
│   │   │   │   │   └── ExternalAuthProviderService.java # Federation/sync with external IdPs
│   │   │   │   ├── repository/
│   │   │   │   │   ├── UserRepository.java           # Spring Data JPA repository
│   │   │   │   │   └── UserProfileRepository.java
│   │   │   │   ├── domain/
│   │   │   │   │   ├── User.java                     # @Entity: id, username, passwordHash, roles
│   │   │   │   │   ├── UserProfile.java              # @Entity: displayName, email, avatarUrl, etc.
│   │   │   │   │   └── Role.java                     # @Enum or @Entity for RBAC
│   │   │   │   ├── dto/
│   │   │   │   │   ├── LoginRequest.java             # username, password (validated with Bean Validation)
│   │   │   │   │   ├── LoginResponse.java            # accessToken, refreshToken, expiresIn
│   │   │   │   │   ├── ProfileUpdateRequest.java     # displayName, email, avatarUrl
│   │   │   │   │   └── ProfileResponse.java
│   │   │   │   ├── exception/
│   │   │   │   │   ├── GlobalExceptionHandler.java   # @RestControllerAdvice, RFC 7807 errors
│   │   │   │   │   ├── InvalidCredentialsException.java
│   │   │   │   │   └── ProfileValidationException.java
│   │   │   │   └── util/
│   │   │   │       ├── JwtUtil.java                  # Token generation and parsing helpers
│   │   │   │       └── PasswordUtil.java             # BCrypt helpers
│   │   │   └── resources/
│   │   │       ├── application.yml                   # Base config (references env vars)
│   │   │       ├── application-local.yml             # Local overrides
│   │   │       └── db/migration/
│   │   │           ├── V1__create_users.sql
│   │   │           ├── V2__create_user_profiles.sql
│   │   │           └── V3__seed_roles.sql
│   │   └── test/
│   │       └── java/com/company/usermgmt/
│   │           ├── controller/
│   │           │   ├── AuthControllerTest.java
│   │           │   └── UserProfileControllerTest.java
│   │           ├── service/
│   │           │   ├── AuthServiceTest.java
│   │           │   ├── UserProfileServiceTest.java
│   │           │   └── ExternalAuthProviderServiceTest.java
│   │           ├── repository/
│   │           │   └── UserRepositoryIntegrationTest.java  # Testcontainers
│   │           └── integration/
│   │               └── AuthFlowIntegrationTest.java        # Full-stack Spring integration test
│
└── node-service/                      # Express BFF / API Gateway
    ├── Dockerfile
    ├── package.json
    ├── tsconfig.json                  # TypeScript config (use TS for type safety)
    ├── jest.config.ts
    ├── src/
    │   ├── index.ts                   # Express app bootstrap, server listen
    │   ├── app.ts                     # Express app factory (exported for testing)
    │   ├── config/
    │   │   ├── env.ts                 # Zod-validated environment variables
    │   │   └── passport.ts           # Passport OAuth2 strategy registration
    │   ├── routes/
    │   │   ├── index.ts              # Route aggregator
    │   │   ├── auth.routes.ts        # POST /auth/login, GET /auth/callback
    │   │   └── profile.routes.ts     # GET/PUT /profile
    │   ├── controllers/
    │   │   ├── auth.controller.ts
    │   │   └── profile.controller.ts
    │   ├── middleware/
    │   │   ├── validateRequest.ts    # Zod schema middleware factory
    │   │   ├── authenticate.ts       # JWT bearer verification middleware
    │   │   ├── errorHandler.ts       # Centralised Express error handler
    │   │   └── rateLimiter.ts        # express-rate-limit on auth endpoints
    │   ├── services/
    │   │   ├── authService.ts        # Proxy calls to java-service /auth/*
    │   │   └── profileService.ts     # Proxy calls to java-service /users/*
    │   ├── schemas/
    │   │   ├── loginSchema.ts        # Zod schema for login payload
    │   │   └── profileSchema.ts      # Zod schema for profile update payload
    │   └── types/
    │       └── express.d.ts          # Augment Express Request with user context
    └── tests/
        ├── unit/
        │   ├── auth.controller.test.ts
        │   ├── profile.controller.test.ts
        │   └── middleware/
        │       └── validateRequest.test.ts
        └── integration/
            ├── auth.routes.test.ts   # Supertest against app.ts
            └── profile.routes.test.ts
```

---

## 3. Required Workflow

The agent **must** follow these steps in order. Do not skip or reorder.

### Step 1 — Read Specifications
- Read all files in the repo root, paying attention to any `*-spec.md`, `openapi.yaml`, or `story-*.md` files.
- Identify every endpoint, data model, validation rule, and external integration requirement.
- Do not begin writing code until this step is complete.

### Step 2 — Create `tasks.md`
- Create `tasks.md` at the repo root before writing any source code.
- Break the work into numbered tasks grouped by layer (Infrastructure → Domain → Service → Controller → Tests → Docker → CI).
- Each task must have a checkbox `[ ]`, a description, and an acceptance criterion.
- Example format:
  ```markdown
  ## Infrastructure
  - [ ] **T-01** Configure Flyway migrations V1–V3
        AC: `mvn flyway:info` reports all migrations as `Success`
  ```
- Check off tasks as they are completed.

### Step 3 — Scaffold Project Structure
- Create every directory and file listed in Section 2 exactly as specified.
- Populate configuration files (`pom.xml`, `package.json`, `application.yml`, `tsconfig.json`) with correct dependencies and settings before writing business logic.
- Commit message: `chore: scaffold project structure`

### Step 4 — Implement Database Migrations
- Write Flyway SQL scripts in `db/migration/` following the `V{n}__{description}.sql` naming pattern.
- All columns must have explicit types, `NOT NULL` constraints where appropriate, and indexed foreign keys.
- Commit message: `feat: add Flyway database migrations`

### Step 5 — Implement Domain, Repository, and Service Layers (Java)
- Implement in order: domain entities → repositories → services.
- Every service method must validate inputs using Bean Validation (`@Valid`) before executing business logic.
- Commit message: `feat: implement domain and service layer`

### Step 6 — Implement Controllers and DTOs (Java)
- Implement REST controllers; keep them thin (delegate all logic to services).
- All DTOs must use `@NotNull`, `@NotBlank`, `@Email`, `@Size` annotations as appropriate.
- Commit message: `feat: implement REST controllers`

### Step 7 — Implement Node/Express Layer
- Implement in order: config/env → schemas → middleware → services → controllers → routes.
- All external calls to the Java service must go through the service layer; controllers must not use Axios directly.
- Commit message: `feat: implement Node BFF layer`

### Step 8 — Write Tests
- Write unit tests before considering any feature complete.
- Follow the test structure in Section 5.
- Run all test suites and confirm they pass before proceeding.
- Commit message: `test: add unit and integration tests`

### Step 9 — Docker & CI
- Write `Dockerfile` for each service and `docker-compose.yml`.
- Write `.github/workflows/ci.yml`.
- Verify `docker compose up --build` succeeds locally.
- Commit message: `chore: add Docker and CI configuration`

### Step 10 — Validate
- Run the full test suite for both services.
- Run `docker compose up --build` and smoke-test every endpoint.
- Confirm coverage thresholds are met (see Section 5).
- Update `tasks.md` — all checkboxes must be checked.
- Commit message: `chore: final validation and cleanup`

---

## 4. Coding Conventions

### General
- All code must be production-grade: no `TODO` comments, no hardcoded secrets, no `System.out.println` or `console.log` in production paths.
- Use structured logging: **SLF4J + Logback** (Java), **Winston** (Node). Log at `INFO` for lifecycle events, `WARN` for recoverable errors, `ERROR` for unhandled exceptions. Never log passwords, tokens, or PII.

### Java / Spring

| Concern | Convention |
|---|---|
| **Naming** | `PascalCase` classes, `camelCase` methods/fields, `UPPER_SNAKE_CASE` constants |
| **Package structure** | Feature-agnostic layers: `controller`, `service`, `repository`, `domain`, `dto`, `config`, `exception`, `util` |
| **Controllers** | Annotated with `@RestController`; one controller per resource; return `ResponseEntity<T>` |
| **Services** | Annotated with `@Service`; interfaces not required unless multiple implementations exist |
| **Repositories** | Extend `JpaRepository<Entity, UUID>`; use `UUID` primary keys |
| **DTOs** | Immutable records (`record LoginRequest(...)`) preferred over mutable classes |
| **Validation** | Use `jakarta.validation` annotations on DTOs; trigger with `@Valid` at controller boundary |
| **Exception handling** | All exceptions caught in `GlobalExceptionHandler`; return RFC 7807 `ProblemDetail` |
| **Security** | Passwords stored as BCrypt hash (cost factor ≥ 12); never return password fields in responses |
| **OAuth 2.0** | Configure `spring.security.oauth2.client` in `application.yml`; use `SecurityConfig` to define resource server and client beans |
| **Transactions** | `@Transactional` on service methods that write; read-only queries annotated `@Transactional(readOnly = true)` |
| **Environment** | All secrets via environment variables; use `@Value("${...}")` or `@ConfigurationProperties` |

### Node / Express / TypeScript

| Concern | Convention |
|---|---|
| **Language** | TypeScript strict mode (`"strict": true` in `tsconfig.json`) |
| **Naming** | `camelCase` variables/functions, `PascalCase` types/interfaces, `kebab-case` file names |
| **Routes** | Thin route files — only `router.METHOD(path, ...middleware, controller)` |
| **Controllers** | Async functions; always `try/catch` and call `next(error)` on failure |
| **Middleware** | Single responsibility; composed explicitly in route files |
| **Validation** | Zod schemas in `src/schemas/`; applied via `validateRequest` middleware factory |
| **Environment** | Parse and validate all env vars at startup using Zod in `src/config/env.ts`; fail fast if invalid |
| **HTTP client** | Axios instance created once in `src/services/`; set `baseURL`, `timeout`, and auth interceptors |
| **Error format** | `errorHandler.ts` returns `{ status, code, message }` JSON; never expose stack traces in production |

---

## 5. Testing

### Java (JUnit 5 + Mockito + Testcontainers)

**Unit tests** — `src/test/java/.../service/` and `.../controller/`
- Use `@ExtendWith(MockitoExtension.class)`.
- Mock all dependencies with `@Mock`; inject with `@InjectMocks`.
- Test every public method: happy path + at least two negative paths.
- Controller tests use `@WebMvcTest` with `MockMvc`; mock the service layer.

**Integration tests** — `src/test/java/.../repository/` and `.../integration/`
- Use `@SpringBootTest` + Testcontainers `PostgreSQLContainer`.
- `AuthFlowInteg