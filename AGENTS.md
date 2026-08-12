# AGENTS.md — Identity and Access Management Service

## 1. Stack

| Technology | Role |
|---|---|
| **Node.js 20 LTS** | Server-side runtime |
| **Express.js 4.x** | REST API framework |
| **React 18** | Frontend SPA |
| **Redux Toolkit** | Frontend state management |
| **JWT (jsonwebtoken)** | Token generation and validation |
| **AWS SES (aws-sdk v3)** | Transactional email delivery (verification, password reset) |
| **OpenID Connect (openid-client)** | OIDC provider integration and token introspection |
| **Passport.js** | Authentication middleware (local + OIDC strategies) |
| **bcrypt** | Password hashing |
| **Joi** | Request schema validation |
| **Prisma ORM** | Database access layer |
| **PostgreSQL 15** | Primary data store |
| **Redis 7** | Token blacklist, MFA session cache, rate-limit state |
| **speakeasy + qrcode** | TOTP-based MFA generation and verification |
| **Jest + Supertest** | Backend unit and integration tests |
| **React Testing Library + Vitest** | Frontend component and integration tests |
| **ESLint + Prettier** | Code style enforcement |
| **Docker + docker-compose** | Containerised local and CI environments |
| **GitHub Actions** | CI/CD pipeline |

---

## 2. Project Structure

```
iam-service/
├── AGENTS.md                          # This file
├── tasks.md                           # Agent-generated task tracker (created before coding)
├── .env.example                       # All required env vars with placeholder values
├── .eslintrc.cjs                      # ESLint config (Node + React rules)
├── .prettierrc                        # Prettier config
├── docker-compose.yml                 # Postgres, Redis, API, and client services
├── Dockerfile.api                     # Multi-stage build for Express API
├── Dockerfile.client                  # Multi-stage build for React client
│
├── prisma/
│   ├── schema.prisma                  # Data models: User, RefreshToken, MfaSecret, AuditLog
│   └── migrations/                   # Auto-generated Prisma migration files
│
├── api/                               # Express.js backend
│   ├── src/
│   │   ├── index.ts                   # Entry point: creates app, binds middleware, starts server
│   │   ├── app.ts                     # Express app factory (exported for testing)
│   │   ├── config/
│   │   │   ├── env.ts                 # Validated env config via envalid or zod
│   │   │   ├── jwt.ts                 # JWT sign/verify options and key loading
│   │   │   └── ses.ts                 # AWS SES client initialisation
│   │   ├── middleware/
│   │   │   ├── authenticate.ts        # JWT Bearer token verification middleware
│   │   │   ├── requireMfa.ts          # Enforces MFA completion before access
│   │   │   ├── rateLimiter.ts         # express-rate-limit backed by Redis
│   │   │   ├── validate.ts            # Joi schema validation middleware factory
│   │   │   └── errorHandler.ts        # Centralised error handler (last middleware)
│   │   ├── modules/
│   │   │   ├── auth/
│   │   │   │   ├── auth.router.ts     # Route definitions for /auth/*
│   │   │   │   ├── auth.controller.ts # Request/response handling, delegates to service
│   │   │   │   ├── auth.service.ts    # Business logic: register, login, logout, refresh
│   │   │   │   ├── auth.schemas.ts    # Joi schemas for register, login payloads
│   │   │   │   └── auth.test.ts       # Unit tests for auth service
│   │   │   ├── token/
│   │   │   │   ├── token.service.ts   # JWT creation, rotation, blacklisting via Redis
│   │   │   │   └── token.test.ts      # Unit tests for token service
│   │   │   ├── password/
│   │   │   │   ├── password.router.ts # Routes: /password/forgot, /reset, /change
│   │   │   │   ├── password.controller.ts
│   │   │   │   ├── password.service.ts # Reset token generation, bcrypt hashing
│   │   │   │   ├── password.schemas.ts
│   │   │   │   └── password.test.ts
│   │   │   ├── mfa/
│   │   │   │   ├── mfa.router.ts      # Routes: /mfa/setup, /mfa/verify, /mfa/disable
│   │   │   │   ├── mfa.controller.ts
│   │   │   │   ├── mfa.service.ts     # TOTP secret generation, QR code, verification
│   │   │   │   ├── mfa.schemas.ts
│   │   │   │   └── mfa.test.ts
│   │   │   ├── email/
│   │   │   │   ├── email.service.ts   # SES send wrappers: verification, reset, welcome
│   │   │   │   ├── templates/
│   │   │   │   │   ├── verifyEmail.html
│   │   │   │   │   ├── resetPassword.html
│   │   │   │   │   └── welcome.html
│   │   │   │   └── email.test.ts      # Unit tests with SES client mocked
│   │   │   ├── oidc/
│   │   │   │   ├── oidc.router.ts     # Routes: /oidc/callback, /oidc/logout
│   │   │   │   ├── oidc.controller.ts
│   │   │   │   ├── oidc.service.ts    # openid-client integration, token exchange
│   │   │   │   └── oidc.test.ts
│   │   │   └── user/
│   │   │       ├── user.repository.ts # All Prisma queries for User model
│   │   │       ├── user.service.ts    # Profile reads, email verification status
│   │   │       └── user.test.ts
│   │   └── utils/
│   │       ├── logger.ts              # Pino logger instance
│   │       ├── crypto.ts              # Secure random token helpers
│   │       └── errors.ts             # Custom error classes (AppError, UnauthorizedError, etc.)
│   ├── tests/
│   │   └── integration/
│   │       ├── auth.integration.test.ts   # Supertest against real DB (test schema)
│   │       ├── mfa.integration.test.ts
│   │       └── password.integration.test.ts
│   ├── jest.config.ts
│   ├── tsconfig.json
│   └── package.json
│
└── client/                            # React + Redux frontend
    ├── src/
    │   ├── main.tsx                   # React DOM root, Redux Provider, Router
    │   ├── app/
    │   │   ├── store.ts               # Redux store configuration
    │   │   └── rootReducer.ts
    │   ├── features/
    │   │   ├── auth/
    │   │   │   ├── authSlice.ts       # Redux slice: login, logout, token state
    │   │   │   ├── authApi.ts         # RTK Query endpoints for auth routes
    │   │   │   ├── LoginPage.tsx
    │   │   │   ├── RegisterPage.tsx
    │   │   │   └── auth.test.tsx      # RTL tests for auth components
    │   │   ├── mfa/
    │   │   │   ├── MfaSetupPage.tsx   # QR code display, TOTP entry
    │   │   │   ├── MfaVerifyPage.tsx
    │   │   │   └── mfa.test.tsx
    │   │   └── password/
    │   │       ├── ForgotPasswordPage.tsx
    │   │       ├── ResetPasswordPage.tsx
    │   │       └── password.test.tsx
    │   ├── components/
    │   │   ├── ProtectedRoute.tsx     # Redirects unauthenticated users
    │   │   ├── MfaGuard.tsx           # Redirects users without completed MFA
    │   │   └── FormField.tsx          # Reusable labelled input with error display
    │   ├── hooks/
    │   │   ├── useAuth.ts             # Selects auth state from Redux
    │   │   └── useTokenRefresh.ts     # Silent refresh on access token expiry
    │   └── utils/
    │       ├── axiosClient.ts         # Axios instance with interceptors for JWT
    │       └── tokenStorage.ts        # In-memory token store (no localStorage for access tokens)
    ├── public/
    ├── index.html
    ├── vite.config.ts
    ├── vitest.config.ts
    ├── tsconfig.json
    └── package.json
```

---

## 3. Required Workflow

The agent **must** follow these steps in order. Do not skip or reorder steps.

### Step 1 — Read Specifications
- Read all story-level spec files provided in the working directory before writing any code.
- Identify all acceptance criteria, edge cases, and constraints mentioned.

### Step 2 — Create `tasks.md`
- Create `tasks.md` at the repository root before writing any implementation code.
- Break the work into discrete, testable tasks. Format:

```markdown
## Tasks

- [ ] Scaffold project structure and install dependencies
- [ ] Configure Prisma schema and run initial migration
- [ ] Implement token service (JWT sign/verify/blacklist)
- [ ] Implement auth module (register, login, logout, refresh)
- [ ] Implement password module (forgot, reset, change)
- [ ] Implement MFA module (TOTP setup, verify, disable)
- [ ] Implement email service (SES integration, templates)
- [ ] Implement OIDC module (callback, token exchange)
- [ ] Implement rate limiting and security middleware
- [ ] Write unit tests for all services (≥ 90% coverage)
- [ ] Write integration tests for all routes
- [ ] Write frontend components and Redux slices
- [ ] Write frontend tests (≥ 90% coverage)
- [ ] Validate Docker builds and docker-compose stack
- [ ] Confirm CI pipeline passes
```

- Check off tasks (`[x]`) as they are completed.

### Step 3 — Implement
- Implement one module at a time in the order listed in `tasks.md`.
- After completing each module, update the corresponding task checkbox.
- Never leave a module partially implemented before moving to the next.

### Step 4 — Test
- Write tests immediately after implementing each module — do not batch all tests at the end.
- Run `npm test` (API) and `npm test` (client) after each module is complete.
- Fix all failures before proceeding to the next module.

### Step 5 — Validate
- Run the full test suite with coverage: `npm run test:coverage` in both `api/` and `client/`.
- Confirm coverage thresholds are met (90% lines, functions, branches, statements).
- Run `docker-compose up --build` and confirm all services start and health checks pass.
- Run ESLint and Prettier checks: `npm run lint && npm run format:check` in both workspaces.
- Confirm all `tasks.md` items are checked before declaring the implementation complete.

---

## 4. Coding Conventions

### General
- Use **TypeScript** throughout — no `any` types; use `unknown` and narrow explicitly.
- Enable `strict: true` in all `tsconfig.json` files.
- Use `async/await` exclusively — no raw `.then()` chains.
- All functions must have explicit return type annotations.

### Backend (Express.js)
- **Module pattern**: each feature module owns its router, controller, service, schemas, and tests. No cross-module direct imports — go through the service layer.
- **Controller responsibility**: parse and validate request, call service, return HTTP response. No business logic in controllers.
- **Service responsibility**: all business logic, calls to repositories and external services. No `req`/`res` objects in services.
- **Repository responsibility**: all Prisma queries isolated here. Services must not call `prisma` directly.
- **Error handling**: throw instances of custom error classes from `utils/errors.ts`. The centralised `errorHandler.ts` middleware maps these to HTTP responses.
- **Route naming**: `kebab-case` paths (`/auth/forgot-password`). HTTP verbs must be semantically correct (POST for mutations, GET for reads).
- **Middleware order in `app.ts`**: helmet → cors → json body parser → rate limiter → routes → error handler.
- **Environment variables**: all access through `config/env.ts` — never `process.env` directly in modules.
- **Logging**: use the `logger.ts` Pino instance. Never use `console.log` in production code.
- **JWT access tokens**: short-lived (15 minutes). Refresh tokens: long-lived (7 days), stored in `RefreshToken` table and rotated on each use.
- **Passwords**: always hashed with `bcrypt` at cost factor 12 before persistence.
- **MFA secrets**: encrypted at rest using AES-256-GCM before storing in the database.

### Frontend (React + Redux)
- Use **functional components** exclusively — no class components.
- Use **RTK Query** for all API calls — no raw `fetch` or `axios` in components.
- Access tokens stored **in-memory only** (Redux state). Refresh tokens sent via `HttpOnly` cookies.
- Use `useAuth` hook to access auth state — never select from Redux directly in page components.
- Component filenames: `PascalCase.tsx`. Hook filenames: `camelCase.ts`. Slice filenames: `camelCaseSlice.ts`.
- All form submissions must disable the submit button while the request is in-flight.
- Display field-level validation errors returned by the API.

### Naming Conventions
| Artifact | Convention | Example |
|---|---|---|
| Files (backend) | `camelCase` with module suffix | `auth.service.ts` |
| Files (frontend components) | `PascalCase` | `LoginPage.tsx` |
| Variables / functions | `camelCase` | `generateResetToken()` |
| Classes / interfaces | `PascalCase` | `AppError`, `UserRepository` |
| Constants | `UPPER_SNAKE_CASE` | `JWT_EXPIRY_SECONDS` |
| Database tables | `snake_case` (Prisma `@@map`) | `refresh_tokens` |
| Environment variables | `UPPER_SNAKE_CASE` | `AWS_SES_REGION` |

---

## 5. Testing

### Backend Tests

**Unit tests** live alongside source files (`*.test.ts`).
**Integration tests** live in `api/tests/integration/`.

#### Unit Test Rules
- Mock all external dependencies: Prisma client, Redis client, AWS SES client, `openid-client`.
- Use `jest.mock()` at the module level; restore mocks in `afterEach`.
- Each `describe` block maps to one function or class method.
- Test happy path, all validation error branches, and all thrown error paths.

#### Integration Test Rules
- Use a dedicated **test database** (separate Postgres schema, seeded in `beforeAll`, torn down in `afterAll`).
- Use `Supertest` to make HTTP requests against the Express app.
- Do not mock the database layer in integration tests.
- Do mock AWS SES and external OIDC providers.

#### Running Tests
```bash
# Unit tests only
cd api && npm test

# Unit tests with coverage
cd api && npm run test:coverage

# Integration tests
cd api && npm run test:integration

# Frontend tests
cd client && npm test

# Frontend tests with coverage
cd client && npm run test:coverage
```

#### Coverage Requirements
Configure Jest and Vitest to enforce these thresh