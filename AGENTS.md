# AGENTS.md — User Management Service

> **Stack:** Spring Boot · Java · OAuth 2.0
> **Type:** Business Service
> **Purpose:** User registration, authentication via OAuth 2.0, and session/token lifecycle management.

---

## 1. Stack

| Technology / Library | Role |
|---|---|
| **Java 21 (LTS)** | Primary language; use records, sealed classes, pattern matching where appropriate |
| **Spring Boot 3.x** | Application framework; auto-configuration, embedded Tomcat |
| **Spring Security 6.x** | Security filter chain, method-level security, OAuth 2.0 resource/auth server |
| **Spring Authorization Server 1.x** | OAuth 2.0 / OIDC authorization server implementation |
| **Spring Data JPA** | Repository abstraction over Hibernate ORM |
| **PostgreSQL** | Primary relational datastore for user and token records |
| **Flyway** | Database schema versioning and migration |
| **Redis** | Session store and token blacklist/revocation cache |
| **Spring Session (Redis)** | Distributed session management |
| **MapStruct** | Compile-time DTO ↔ entity mapping |
| **Lombok** | Boilerplate reduction (builders, loggers); restrict to non-domain classes |
| **SpringDoc OpenAPI 3** | Auto-generated API documentation at `/swagger-ui.html` |
| **JUnit 5 + Mockito** | Unit and slice testing |
| **Testcontainers** | Integration tests with real PostgreSQL and Redis containers |
| **Spring Security Test** | `@WithMockUser`, `SecurityMockMvcRequestPostProcessors` |
| **JaCoCo** | Code coverage enforcement |
| **Docker / Docker Compose** | Containerisation and local dev orchestration |
| **GitHub Actions** | CI pipeline |

---

## 2. Project Structure

```
user-management-service/
├── .github/
│   └── workflows/
│       └── ci.yml                        # GitHub Actions CI pipeline
├── docker/
│   ├── Dockerfile                        # Multi-stage production image
│   └── docker-compose.yml               # Local dev: app + postgres + redis
├── src/
│   ├── main/
│   │   ├── java/com/company/usermgmt/
│   │   │   ├── UserManagementApplication.java   # @SpringBootApplication entry point
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java          # Spring Security filter chain & OAuth2 config
│   │   │   │   ├── AuthorizationServerConfig.java # Spring Authorization Server setup
│   │   │   │   ├── RedisConfig.java             # RedisTemplate & Spring Session config
│   │   │   │   └── OpenApiConfig.java           # SpringDoc customisation
│   │   │   ├── controller/
│   │   │   │   ├── UserController.java          # REST endpoints: registration, profile
│   │   │   │   ├── AuthController.java          # Token introspection, logout, refresh
│   │   │   │   └── advice/
│   │   │   │       └── GlobalExceptionHandler.java  # @RestControllerAdvice
│   │   │   ├── service/
│   │   │   │   ├── UserService.java             # Registration, profile management
│   │   │   │   ├── UserServiceImpl.java         # Concrete implementation
│   │   │   │   ├── TokenService.java            # Token lifecycle: issue, revoke, introspect
│   │   │   │   ├── TokenServiceImpl.java
│   │   │   │   └── SessionService.java          # Session creation and invalidation
│   │   │   ├── domain/
│   │   │   │   ├── User.java                    # JPA entity — core user aggregate
│   │   │   │   ├── Role.java                    # JPA entity — user roles
│   │   │   │   ├── RefreshToken.java            # JPA entity — stored refresh tokens
│   │   │   │   └── enums/
│   │   │   │       ├── UserStatus.java          # ACTIVE, LOCKED, PENDING_VERIFICATION
│   │   │   │       └── GrantType.java           # Supported OAuth2 grant types
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java          # Spring Data JPA repository
│   │   │   │   ├── RoleRepository.java
│   │   │   │   └── RefreshTokenRepository.java
│   │   │   ├── dto/
│   │   │   │   ├── request/
│   │   │   │   │   ├── UserRegistrationRequest.java  # Validated registration payload
│   │   │   │   │   └── TokenRefreshRequest.java
│   │   │   │   └── response/
│   │   │   │       ├── UserResponse.java             # Safe user projection (no passwords)
│   │   │   │       ├── TokenResponse.java            # access_token, refresh_token, expiry
│   │   │   │       └── ErrorResponse.java
│   │   │   ├── mapper/
│   │   │   │   └── UserMapper.java              # MapStruct interface: User ↔ DTOs
│   │   │   ├── security/
│   │   │   │   ├── CustomUserDetailsService.java     # UserDetailsService impl
│   │   │   │   ├── JwtTokenProvider.java             # JWT creation & validation utilities
│   │   │   │   └── TokenRevocationFilter.java        # Checks Redis blacklist per request
│   │   │   └── exception/
│   │   │       ├── UserAlreadyExistsException.java
│   │   │       ├── UserNotFoundException.java
│   │   │       ├── TokenExpiredException.java
│   │   │       └── InvalidCredentialsException.java
│   │   └── resources/
│   │       ├── application.yml                  # Base configuration
│   │       ├── application-local.yml            # Local dev overrides
│   │       ├── application-test.yml             # Test profile config
│   │       └── db/migration/
│   │           ├── V1__create_users_table.sql
│   │           ├── V2__create_roles_table.sql
│   │           └── V3__create_refresh_tokens_table.sql
│   └── test/
│       ├── java/com/company/usermgmt/
│       │   ├── controller/
│       │   │   ├── UserControllerTest.java       # @WebMvcTest slice tests
│       │   │   └── AuthControllerTest.java
│       │   ├── service/
│       │   │   ├── UserServiceImplTest.java      # Pure unit tests with Mockito
│       │   │   └── TokenServiceImplTest.java
│       │   ├── repository/
│       │   │   └── UserRepositoryTest.java       # @DataJpaTest slice tests
│       │   ├── security/
│       │   │   └── JwtTokenProviderTest.java
│       │   └── integration/
│       │       ├── UserRegistrationIT.java       # Full-stack with Testcontainers
│       │       └── OAuth2FlowIT.java             # End-to-end OAuth2 token flow
│       └── resources/
│           └── application-test.yml
├── tasks.md                                      # Agent-generated task checklist (see §3)
├── pom.xml                                       # Maven build descriptor
├── .gitignore
├── .editorconfig
└── README.md
```

---

## 3. Required Workflow

The agent **must** follow these steps in order. Do not skip or reorder.

### Step 1 — Read Specifications
- Parse all story-level spec documents provided in the session context.
- Identify every endpoint, domain rule, security constraint, and data model requirement.
- Note any ambiguities; do not invent behaviour not stated in the specs.

### Step 2 — Create `tasks.md`
- Create `tasks.md` in the project root **before writing any source code**.
- Structure it as a Markdown checklist with sections: `Setup`, `Domain & DB`, `Security & OAuth2`, `API Layer`, `Testing`, `Docker & CI`.
- Each task must be a single, verifiable action (e.g., `- [ ] Create V1__create_users_table.sql migration`).
- Tick tasks (`- [x]`) only after the corresponding code is committed and tests pass.

### Step 3 — Implement
Follow this sub-order within implementation:
1. `pom.xml` — declare all dependencies and plugins first.
2. Flyway migrations — schema before entities.
3. Domain entities (`domain/`) — no Spring dependencies inside entity classes.
4. Repositories — interfaces only; no custom SQL unless required.
5. DTOs and MapStruct mappers.
6. Service interfaces then implementations.
7. Security configuration (`SecurityConfig`, `AuthorizationServerConfig`).
8. Controllers and `GlobalExceptionHandler`.
9. `application.yml` and profile-specific configs.

### Step 4 — Test
- Write tests **alongside** each implementation class, not after all code is complete.
- Every service method must have a corresponding unit test before moving to the next method.
- Run the full test suite: `./mvnw verify`.
- Confirm JaCoCo report shows ≥ 90% line and branch coverage.

### Step 5 — Validate
- Run `./mvnw spring-boot:run -Dspring-boot.run.profiles=local` and confirm the application starts without errors.
- Verify `/actuator/health` returns `{"status":"UP"}`.
- Verify `/swagger-ui.html` renders all documented endpoints.
- Run `docker compose -f docker/docker-compose.yml up --build` and repeat health check against the containerised service.
- Update all `tasks.md` checkboxes to `[x]` and commit.

---

## 4. Coding Conventions

### Naming
| Artifact | Convention | Example |
|---|---|---|
| Packages | `com.company.usermgmt.<layer>` | `com.company.usermgmt.service` |
| Classes | `UpperCamelCase` | `UserServiceImpl` |
| Interfaces | No `I` prefix | `UserService` (not `IUserService`) |
| Methods | `lowerCamelCase`, verb-first | `registerUser()`, `revokeToken()` |
| Constants | `UPPER_SNAKE_CASE` | `TOKEN_EXPIRY_SECONDS` |
| DB tables | `snake_case`, plural | `users`, `refresh_tokens` |
| Flyway scripts | `V{n}__{description}.sql` | `V1__create_users_table.sql` |
| Test classes | Mirror source class + `Test` or `IT` suffix | `UserServiceImplTest`, `OAuth2FlowIT` |

### Architecture Patterns
- **Layered architecture:** Controller → Service → Repository. Controllers must not call repositories directly.
- **Interface-driven services:** Always inject the interface, never the concrete class.
- **DTOs at the boundary:** Entities must never be serialised directly to HTTP responses. Use `UserResponse`, etc.
- **Immutable DTOs:** Declare request/response DTOs as Java `record` types.
- **Validation:** Use `jakarta.validation` annotations on request records; validate at the controller layer with `@Valid`.
- **Exception handling:** Throw domain-specific unchecked exceptions from services; map to HTTP status codes exclusively in `GlobalExceptionHandler`.
- **No business logic in controllers:** Controllers are thin — parse input, call service, return response.
- **Password storage:** Always encode with `BCryptPasswordEncoder` (strength 12). Never log or return passwords.
- **Secrets:** All secrets (DB password, JWT signing key, client secrets) must come from environment variables; never hardcode in `application.yml`.

### Style
- Follow Google Java Style Guide.
- Maximum line length: 120 characters.
- Use `@Slf4j` (Lombok) for logging; log at `DEBUG` for method entry/exit in services, `ERROR` for exceptions.
- Prefer `Optional` return types from repositories; never return `null` from service methods.
- Annotate all public service methods with `@Transactional` (read-only where applicable).

---

## 5. Testing

### Test Categories

| Category | Annotation / Tool | Scope |
|---|---|---|
| Unit | JUnit 5 + Mockito | Single class; all dependencies mocked |
| Web slice | `@WebMvcTest` | Controller + security filter chain; no DB |
| JPA slice | `@DataJpaTest` + H2/Testcontainers | Repository queries only |
| Integration | `@SpringBootTest` + Testcontainers | Full application context; real PG + Redis |

### Rules
- All unit tests must be **pure** — no Spring context loaded, no `@SpringBootTest`.
- Use `@ExtendWith(MockitoExtension.class)` on all unit test classes.
- Use `MockMvc` in `@WebMvcTest` tests; set up `SecurityMockMvcRequestPostProcessors.jwt()` for authenticated endpoints.
- Integration tests must use `@Testcontainers` with `@Container` fields for PostgreSQL and Redis; never depend on an external running service.
- Each test method must follow **Arrange / Act / Assert** structure with blank lines separating sections.
- Test method names: `methodName_stateUnderTest_expectedBehaviour` (e.g., `registerUser_whenEmailExists_throwsUserAlreadyExistsException`).

### Coverage Enforcement
Add to `pom.xml`:

```xml
<plugin>
  <groupId>org.jacoco</groupId>
  <artifactId>jacoco-maven-plugin</artifactId>
  <version>0.8.11</version>
  <executions>
    <execution>
      <id>prepare-agent</id>
      <goals><goal>prepare-agent</goal></goals>
    </execution>
    <execution>
      <id>check</id>
      <phase>verify</phase>
      <goals><goal>check</goal></goals>
      <configuration>
        <rules>
          <rule>
            <element>BUNDLE</element>
            <limits>
              <limit>
                <counter>LINE</counter>
                <value>COVEREDRATIO</value>
                <minimum>0.90</minimum>
              </limit>
              <limit>
                <counter>BRANCH</counter>
                <value>COVEREDRATIO</value>
                <minimum>0.90</minimum>
              </limit>
            </limits>
          </rule>
        </rules>
        <excludes>
          <exclude>com/company/usermgmt/UserManagementApplication.class</exclude>
          <exclude>com/company/usermgmt/dto/**</exclude>
          <exclude>com/company/usermgmt/domain/enums/**</exclude>
        </excludes>
      </configuration>
    </execution>
  </executions>
</plugin>
```

### Running Tests
```bash
# Unit + integration tests with coverage report
./mvnw verify

# Unit tests only (fast feedback loop)
./mvnw test -Dgroups="unit"

# Integration tests only
./mvnw verify -Dgroups="integration"

# View coverage report
open target/site/jacoco/index.html
```

---

## 6. Docker & CI

### Dockerfile (`docker/Dockerfile`)

```dockerfile
# ── Stage 1: Build ──────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /workspace

COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .
RUN ./mvnw dependency:go-offline -q

COPY src/ src/
RUN ./mvnw package -DskipTests -q

# Extract layers for optimal caching
RUN java -Djarmode=layertools \
    -jar target/user-management-service-*.jar extract \
    --destination target/extracted

# ── Stage 2: Runtime ─────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime