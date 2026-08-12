# Identity and Access Management (IAM) Service

A production-ready **Identity and Access Management** microservice built with **Node.js**, **Express.js**, **JWT**, **AWS SES**, and **OpenID Connect**, following **hexagonal architecture** (ports and adapters).

---

## Features

| Feature | Description |
|---|---|
| User Registration | Create accounts with email + password |
| User Login | Authenticate and receive JWT access + refresh tokens |
| Token Refresh | Exchange a refresh token for a new access token |
| Logout | Revoke the current access token |
| Password Reset | Request and confirm password resets via email (AWS SES) |
| Email Verification | Send verification emails on registration |
| Multi-Factor Auth | TOTP-based MFA via speakeasy + QR code generation |
| Health Check | `GET /health` endpoint for liveness probes |

---

## Architecture

```
src/
├── adapters/
│   ├── http/
│   │   ├── controllers/   # Express route handlers
│   │   ├── middleware/    # Auth, validation, error handling
│   │   ├── routes/        # Route definitions
│   │   └── validators/    # Joi schemas
│   ├── persistence/       # Repository implementations (InMemory, Postgres…)
│   └── services/          # External service adapters (JWT, SES, TOTP)
├── config/                # Environment config, logger
├── domain/
│   ├── entities/          # User, Token value objects
│   ├── ports/             # Interfaces (IUserRepository, ITokenService…)
│   └── services/          # Core business logic (AuthService, UserService)
├── app.js                 # Express app factory
├── container.js           # Dependency injection wiring
└── server.js              # Entry point
```

---

## Getting Started

### Prerequisites

- Node.js ≥ 20
- npm ≥ 9
- (Optional) Docker

### Local Development

```bash
# 1. Clone and install
npm install

# 2. Configure environment
cp .env.example .env
# Edit .env with your values

# 3. Start dev server (with hot reload)
npm run dev

# 4. Run tests
npm test
```

### Docker

```bash
# Build image
docker build -t iam-service .

# Run container
docker run -p 3000:3000 --env-file .env iam-service
```

---

## API Reference

### Health

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/health` | None | Liveness check |

### Authentication

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/v1/auth/register` | None | Register new user |
| POST | `/api/v1/auth/login` | None | Login, receive tokens |
| POST | `/api/v1/auth/refresh` | None | Refresh access token |
| POST | `/api/v1/auth/logout` | Bearer | Revoke token |
| POST | `/api/v1/auth/password-reset/request` | None | Request password reset |
| POST | `/api/v1/auth/password-reset/confirm` | Bearer | Confirm password reset |

### Users

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/v1/users/me` | Bearer | Get current user profile |
| DELETE | `/api/v1/users/me` | Bearer | Delete current user account |

---

## Environment Variables

See [`.env.example`](.env.example) for the full list of required environment variables.

---

## Testing

```bash
# Run all tests
npm test

# With coverage report
npm run test:coverage
```

---

## Swapping Adapters

The service uses a simple DI container (`src/container.js`). To swap the in-memory repository for a real database:

1. Create `src/adapters/persistence/PostgresUserRepository.js` implementing `IUserRepository`.
2. Update `src/container.js` to instantiate and register the new adapter.

No domain logic changes required.

---

## License

MIT
