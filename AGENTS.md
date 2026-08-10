# AGENTS.md — User Management Service

## 1. Stack

| Technology | Role |
|---|---|
| **Java 21** | Primary backend language (use virtual threads where applicable) |
| **Spring Boot 3.x** | Application framework (REST, DI, lifecycle management) |
| **Spring Data JPA / Hibernate** | ORM layer for PostgreSQL persistence |
| **Spring Security** | Authentication scaffolding and password encoding |
| **Spring Mail (Jakarta Mail)** | Email confirmation dispatch |
| **Flyway** | Database schema versioning and migrations |
| **PostgreSQL 16** | Primary relational database |
| **MapStruct** | DTO ↔ entity mapping (compile-time, no reflection) |
| **Lombok** | Boilerplate reduction (`@Builder`, `@Data`, etc.) |
| **Bean Validation (Jakarta)** | Request payload validation (`@Valid`, custom validators) |
| **JUnit 5 + Mockito** | Unit and integration testing |
| **Testcontainers** | PostgreSQL container for integration tests |
| **React 18** | Frontend SPA (user registration UI) |
| **TypeScript** | Strict typing for all frontend code |
| **Axios** | HTTP client for API calls |
| **React Hook Form + Zod** | Form state management and schema validation |
| **Vite** | Frontend build tool and dev server |
| **Vitest + React Testing Library** | Frontend unit and component tests |
| **Docker / Docker Compose** | Containerisation and local orchestration |
| **GitHub Actions** | CI pipeline |

---

## 2. Project Structure

```
user-management-service/
├── AGENTS.md                          # This file
├── tasks.md                           # Agent-generated task tracker (created before coding)
├── docker-compose.yml                 # Orchestrates app + postgres + mailhog
├── docker-compose.override.yml        # Local dev overrides (volumes, hot-reload)
├── .env.example                       # Template for required environment variables
├── .github/
│   └── workflows/
│       └── ci.yml                     # GitHub Actions pipeline
│
├── backend/                           # Spring Boot module root
│   ├── Dockerfile                     # Multi-stage backend image
│   ├── pom.xml                        # Maven build descriptor
│   └── src/
│       ├── main/
│       │   ├── java/com/company/usermanagement/
│       │   │   ├── UserManagementApplication.java   # @SpringBootApplication entry point
│       │   │   ├── config/
│       │   │   │   ├── SecurityConfig.java           # Spring Security bean config
│       │   │   │   ├── MailConfig.java               # JavaMailSender configuration
│       │   │   │   └── OpenApiConfig.java            # SpringDoc / Swagger config
│       │   │   ├── user/
│       │   │   │   ├── controller/
│       │   │   │   │   └── UserController.java       # REST endpoints for user operations
│       │   │   │   ├── service/
│       │   │   │   │   ├── UserService.java          # Interface defining user operations
│       │   │   │   │   └── UserServiceImpl.java      # Business logic implementation
│       │   │   │   ├── repository/
│       │   │   │   │   └── UserRepository.java       # Spring Data JPA repository
│       │   │   │   ├── domain/
│       │   │   │   │   └── User.java                 # JPA entity
│       │   │   │   ├── dto/
│       │   │   │   │   ├── UserRegistrationRequest.java  # Inbound validated DTO
│       │   │   │   │   └── UserResponse.java             # Outbound response DTO
│       │   │   │   ├── mapper/
│       │   │   │   │   └── UserMapper.java           # MapStruct interface
│       │   │   │   └── validator/
│       │   │   │       └── UniqueEmailValidator.java  # Custom constraint validator
│       │   │   ├── email/
│       │   │   │   ├── EmailService.java             # Interface for email dispatch
│       │   │   │   └── EmailServiceImpl.java         # Spring Mail implementation
│       │   │   └── exception/
│       │   │       ├── GlobalExceptionHandler.java   # @RestControllerAdvice
│       │   │       ├── UserAlreadyExistsException.java
│       │   │       └── ErrorResponse.java            # Structured error payload DTO
│       │   └── resources/
│       │       ├── application.yml                   # Base configuration (no secrets)
│       │       ├── application-local.yml             # Local dev profile
│       │       ├── application-test.yml              # Test profile (Testcontainers)
│       │       ├── templates/
│       │       │   └── email/
│       │       │       └── registration-confirmation.html  # Thymeleaf email template
│       │       └── db/migration/
│       │           ├── V1__create_users_table.sql    # Initial schema
│       │           └── V2__add_email_verified_flag.sql
│       └── test/
│           ├── java/com/company/usermanagement/
│           │   ├── user/
│           │   │   ├── controller/
│           │   │   │   └── UserControllerTest.java   # MockMvc slice tests (@WebMvcTest)
│           │   │   ├── service/
│           │   │   │   └── UserServiceImplTest.java  # Pure unit tests (Mockito)
│           │   │   └── repository/
│           │   │       └── UserRepositoryTest.java   # @DataJpaTest with Testcontainers
│           │   ├── email/
│           │   │   └── EmailServiceImplTest.java     # Unit test with mocked JavaMailSender
│           │   └── integration/
│           │       └── UserRegistrationIntegrationTest.java  # Full-stack @SpringBootTest
│           └── resources/
│               └── application-test.yml              # Testcontainers datasource override
│
└── frontend/                          # React + Vite module root
    ├── Dockerfile                     # Multi-stage frontend image (build → nginx)
    ├── package.json
    ├── tsconfig.json                  # Strict TypeScript config
    ├── vite.config.ts
    ├── vitest.config.ts
    ├── index.html
    ├── public/
    └── src/
        ├── main.tsx                   # React entry point
        ├── App.tsx                    # Root component and router setup
        ├── api/
        │   └── userApi.ts             # Axios calls to backend (typed with TS interfaces)
        ├── features/
        │   └── registration/
        │       ├── RegistrationPage.tsx          # Page-level component
        │       ├── RegistrationForm.tsx          # React Hook Form + Zod schema
        │       ├── RegistrationForm.test.tsx     # Vitest + RTL component tests
        │       └── registrationSchema.ts         # Zod validation schema
        ├── components/
        │   └── common/
        │       ├── FormInput.tsx                 # Reusable controlled input
        │       └── ErrorMessage.tsx              # Validation error display
        ├── hooks/
        │   └── useRegistration.ts               # Mutation hook (wraps userApi)
        └── types/
            └── user.ts                          # Shared TypeScript interfaces
```

---

## 3. Required Workflow

The agent **must** follow these steps in order. Do not skip or reorder steps.

### Step 1 — Read Specifications
- Read all story-level spec documents provided in the task context before writing any code.
- Identify: all API contracts, validation rules, email trigger conditions, and acceptance criteria.
- Note any ambiguities; add them as `⚠️ ASSUMPTION:` comments in `tasks.md`.

### Step 2 — Create `tasks.md`
Create `tasks.md` in the project root before writing any implementation code. Structure it as:

```markdown
# Task Tracker — User Management Service

## Status Legend
- [ ] Not started  - [~] In progress  - [x] Done  - [!] Blocked

## Tasks
- [ ] TASK-001: Scaffold Maven project structure and pom.xml
- [ ] TASK-002: Configure application.yml and profiles
- [ ] TASK-003: Write Flyway migration V1 (users table)
- [ ] TASK-004: Implement User JPA entity
- [ ] TASK-005: Implement UserRepository
- [ ] TASK-006: Implement UserRegistrationRequest DTO with Bean Validation
- [ ] TASK-007: Implement UserMapper (MapStruct)
- [ ] TASK-008: Implement UserServiceImpl (registration logic)
- [ ] TASK-009: Implement EmailServiceImpl (confirmation email)
- [ ] TASK-010: Implement UserController (POST /api/v1/users/register)
- [ ] TASK-011: Implement GlobalExceptionHandler
- [ ] TASK-012: Write unit tests — UserServiceImplTest
- [ ] TASK-013: Write unit tests — EmailServiceImplTest
- [ ] TASK-014: Write slice tests — UserControllerTest
- [ ] TASK-015: Write repository tests — UserRepositoryTest
- [ ] TASK-016: Write integration test — UserRegistrationIntegrationTest
- [ ] TASK-017: Scaffold React/Vite frontend
- [ ] TASK-018: Implement RegistrationForm with Zod validation
- [ ] TASK-019: Implement userApi.ts Axios client
- [ ] TASK-020: Write frontend component tests
- [ ] TASK-021: Write Dockerfiles (backend + frontend)
- [ ] TASK-022: Write docker-compose.yml
- [ ] TASK-023: Write GitHub Actions CI workflow
- [ ] TASK-024: Validate coverage ≥ 90% (backend + frontend)
```

Update task status as each task is completed.

### Step 3 — Implement Backend (in dependency order)
1. `pom.xml` → `application.yml` → Flyway migrations → Entity → Repository → DTOs → Mapper → Service → EmailService → Controller → ExceptionHandler.
2. Run `./mvnw compile` after each layer. Fix all compiler errors before proceeding.
3. Never commit code that does not compile.

### Step 4 — Implement Frontend (after backend API is stable)
1. Scaffold with Vite: `npm create vite@latest frontend -- --template react-ts`.
2. Install dependencies: `npm install axios react-hook-form zod @hookform/resolvers`.
3. Implement in order: types → api client → Zod schema → form component → page → hooks.
4. Run `npm run build` to verify no TypeScript errors before writing tests.

### Step 5 — Write Tests
- Write tests for each layer as specified in Section 5.
- Run backend tests: `./mvnw test`.
- Run frontend tests: `npm run test`.
- Do not proceed to Step 6 until all tests pass.

### Step 6 — Validate
- Generate backend coverage report: `./mvnw verify` (JaCoCo).
- Generate frontend coverage: `npm run test -- --coverage`.
- Confirm both meet the **90% unit test coverage** threshold.
- Run `./mvnw checkstyle:check` and `npm run lint` — zero violations allowed.
- Run `docker compose up --build` and perform a manual smoke test of the registration flow end-to-end.
- Mark all tasks `[x]` in `tasks.md` only after validation passes.

---

## 4. Coding Conventions

### Java / Spring Boot

| Rule | Detail |
|---|---|
| **Package structure** | Feature-first: `com.company.usermanagement.{feature}.{layer}` |
| **Class naming** | `PascalCase`; suffix by role: `*Controller`, `*Service`, `*ServiceImpl`, `*Repository`, `*Mapper`, `*Request`, `*Response` |
| **Method naming** | `camelCase`; verb-first: `registerUser()`, `sendConfirmationEmail()`, `findByEmail()` |
| **Constants** | `UPPER_SNAKE_CASE` in dedicated `*Constants.java` class |
| **DTOs** | Use Java `record` for immutable DTOs (e.g., `UserResponse`); use regular class + `@Builder` for mutable request objects |
| **Entities** | Annotate with `@Entity`, `@Table(name="users")`; use `UUID` as primary key; include `createdAt`/`updatedAt` with `@CreationTimestamp`/`@UpdateTimestamp` |
| **Validation** | All validation annotations on the DTO, never on the entity; use `@Valid` in controller method parameters |
| **Service layer** | `UserService` interface + `UserServiceImpl`; all business logic lives in the service, never in the controller |
| **Transactions** | `@Transactional` on service methods that write; `@Transactional(readOnly = true)` on reads |
| **Exception handling** | Throw domain exceptions (`UserAlreadyExistsException`) from service; catch and map in `GlobalExceptionHandler` only |
| **Logging** | Use SLF4J `LoggerFactory`; log at `INFO` for business events, `DEBUG` for diagnostics, `ERROR` for exceptions with stack traces |
| **No field injection** | Use constructor injection only; Lombok `@RequiredArgsConstructor` is acceptable |
| **Profiles** | `local`, `test`, `prod`; never hardcode environment-specific values |

### TypeScript / React

| Rule | Detail |
|---|---|
| **File naming** | `PascalCase` for components (`RegistrationForm.tsx`); `camelCase` for hooks (`useRegistration.ts`), utils, and API files |
| **Component structure** | One component per file; named exports only (no default exports except pages) |
| **TypeScript** | `strict: true` in `tsconfig.json`; no `any` types; define all API response shapes in `src/types/` |
| **Forms** | React Hook Form for all form state; Zod schema defined separately in `*Schema.ts` file; resolver wired via `@hookform/resolvers/zod` |
| **API calls** | All HTTP calls in `src/api/`; return typed responses; handle errors explicitly — no silent catches |
| **Hooks** | Custom hooks in `src/hooks/`; prefix with `use`; single responsibility |
| **Styling** | CSS Modules (`.module.css`) co-located with component files |
| **No inline styles** | Zero `style={{}}` props in JSX |

---

## 5. Testing

### Backend Testing Strategy

#### Unit Tests (Mockito — target: 90%+ line coverage)

**`UserServiceImplTest.java`**
- Mock `UserRepository` and `EmailService`.
- Test: successful registration creates user and triggers email.
- Test: duplicate email throws `UserAlreadyExistsException`.
- Test: password is encoded before persistence (verify `PasswordEncoder` called).
- Test: `EmailService.sendConfirmationEmail()` called exactly once on success.

**`EmailServiceImplTest.java`**
- Mock `JavaMailSender` and `TemplateEngine`.
- Test: `MimeMessage` is constructed with correct `to`, `subject`, and HTML body.
- Test: `MailException` is caught and re-thrown as a domain exception.

**`UserControllerTest.java`** (`@WebMvcTest`)
- Mock `UserService` via `@MockBean`.
- Test: `POST /api/v1/users/register` with valid payload returns `201 Created` with `UserResponse`.
- Test: Invalid payload (missing email, weak password) returns `400 Bad Request` with structured `ErrorResponse`.
- Test: Duplicate email returns `409 Conflict`.
- Test: Verify response body field names match the API contract.

**`UserRepositoryTest.java`** (`@DataJpaTest` + Testcontainers)
- Test: `save()` persists user and auto-generates UUID.
- Test: `findByEmail()` returns correct user.
- Test: