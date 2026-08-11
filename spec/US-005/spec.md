# User Login with Credential Validation

| | |
|---|---|
| **ID** | US-005 |
| **Feature** | F-01 — User Login |
| **Epic** | EP-001 — User Credential Entry and Validation |
| **Status** | Draft |
| **Date** | 2026-08-11 |

## Background

Part of feature *User Login*.

## Acceptance Criteria

### Story

- [ ] Given Implement user login functionality that allows users to enter their username and password to access the system.
- [ ] When user interacts
- [ ] Then requirements are met

### Epic

- [ ] Given a valid username and password, when submitted, then login is successful
- [ ] Given invalid credentials, when submitted, then error message is displayed
- [ ] Given multiple failed attempts, then account is locked after the threshold
- [ ] Given a configured MFA, when entered correctly, then access is granted

## Proposed Solution

### Functional Specification

## S-01

### Purpose
This specification defines the requirements for enabling user login with credential validation within the User Management Service, ensuring secure access to the system.

### Scope
This specification covers the login functionality of the User Management Service, specifically the handling of user credential validation and secure authentication processes.

### Non-Goals
1. Registration of new users
2. Password reset functionality
3. Multi-factor authentication
4. Detailed error message customization
5. Logging and analytics of login attempts
6. User interface design
7. Load testing and performance tuning
8. Support for social media logins
9. Localization and internationalization
10. Compliance auditing

### Key Entities
- **User**
  - Username: String
  - Password: String (hashed)
  - Account Status: Enum (Active, Inactive, Suspended)
- **Authentication Ticket**
  - Token: String
  - Expiry: DateTime

### Functional Requirements
- **FR-001**: The User Management Service SHALL authenticate users by verifying the provided username and password.
- **FR-002**: The User Management Service MUST hash incoming passwords before comparison against stored credentials.
- **FR-003**: The User Management Service SHALL return a valid authentication token upon successful login.
- **FR-004**: The User Management Service MUST NOT permit login attempts using inactive or suspended accounts.
- **FR-005**: The User Management Service SHOULD provide informative error messages for login failures.
- **FR-006**: The User Management Service SHALL limit login attempts to prevent brute force attacks.

### Assumptions Propagation
- **A-001**: User credentials are stored securely and accessed only for validation purposes. (FR-001, FR-002)
- **A-002**: Tokens need to be securely generated and time-bound. (FR-003)
- **A-003**: Account status information is accurate and up-to-date. (FR-004)

### Success Criteria
- **SC-001**: Successful login equals generation of token at least 95% of the time within 2 seconds.
- **SC-002**: Account lockouts must occur after no more than 5 consecutive failed attempts.

### Priority Levels
- P1: FR-001, FR-002, FR-003
- P2: FR-004, FR-005, FR-006
- P3: None

### Edge Cases
- **EC-001**: Given a valid username but incorrect password, when the user attempts to login, then the system SHALL reject the access attempt.
- **EC-002**: Given a user with a suspended account, when login credentials are provided, then the system MUST NOT provide access and should inform the user.
- **EC-003**: Given multiple failed login attempts, when a subsequent login attempt is made, then the system MAY impose a temporary lockout.

### Independent Testability
Preconditions:
1. A user account with status active exists.
2. The system can hash and verify passwords.
3. Account is not locked.

User Action: User submits valid username and password.

Outcome: System returns a valid authentication token.

### Separation of Concerns
The specification focuses on capabilities such as credential validation, user outcomes like successful authentication, and business rules including account status checks. It avoids implementation details such as HTTP integration and library usages.

### Technical Design

## S-01

### Contracts & Interfaces

1. **API Contract for Login Endpoint**
   - **Endpoint**: `POST /api/v1/auth/login`
   - **Request Body**:
     - `username` (String, required): Represents the user’s unique identifier.
     - `password` (String, required): Plain text password to be hashed and compared.
   - **Response**:
     - **Success (200 OK)**: Returns a JSON object with `token` (String) and `expiry` (DateTime).
     - **Failure (401 Unauthorized)**: Informative error message about invalid credentials or account status.
     - **Failure (429 Too Many Requests)**: Informative error message about account lockout due to excessive failed attempts.
   - **Error Codes**:
     - `INVALID_CREDENTIALS`
     - `ACCOUNT_SUSPENDED`
     - `TOO_MANY_ATTEMPTS`

2. **Data Schema Changes**
   - **User Table**: Existing table with the following additional constraints:
     - `username`: Unique index for fast lookup.
     - `failed_attempts`: Integer, reset upon successful login.
     - `last_failed_attempt`: Timestamp for lockout calculations.

   - **Authentication Ticket Table**: New table
     - `token` (String): Primary key, uniquely identifies the session.
     - `expiry` (DateTime): Expiration timestamp for session validity.
     - Foreign Key: `username` links to the User table.

### Test Strategy

1. **Unit Tests** (JUnit/Mockito)
   - **Validate Successful Login**: Test cases to verify that valid credentials yield a token and expiry date.
   - **Account Status Checks**: Verify that suspended accounts result in `401 Unauthorized`.
   - **Password Hash Validation**: Mock comparison of hashed passwords for accuracy.

2. **Integration Tests** (JUnit/Mockito)
   - **Login Process Flow**: Simulate full login sequence from credential input to token issuance.
   - **Brute Force Attempt Limit**: Simulate multiple failed logins to trigger an account lockout.

3. **Load Testing**: Use a JMeter test plan to assess the system's ability to issue tokens under concurrent requests.

### Implementation Approach

1. **Core Implementation Logic**
   - **AuthController** (Node.js/Express):
     - Method: `authenticateUser(req, res)`
     - Calls `AuthenticationService.validateCredentials`

   - **AuthenticationService** (Java/Spring Security):
     - **Method**: `validateCredentials(String username, String password)`
       - Hash incoming password using Spring Security’s BCrypt.
       - Retrieve stored hash for the given username.
       - Compare hashes and check `Account Status`.
       - Increment `failed_attempts` if invalid; reset on success.
       - Throw `LockedException` after 5 failed attempts.
       - Return JWT with expiry on success using OAuth 2.0.

2. **Inter-Service Communication**
   - **Asynchronous Lockout Notification**:
     - Utilize a message broker (e.g., RabbitMQ) to publish lockout events for account notifications.
     - Consumers SHALL listen to this event to inform users of status changes.

3. **Testing Considerations**
   - Use Mockito to mock data retrieval from PostgreSQL and simulate service responses.

### Architectural Decision Records (ADRs)

- **ADR-001**: Use of Spring Security for authentication and password hashing.
  - **Context**: Secure user authentication is essential.
  - **Decision**: Adopt Spring Security standards.
  - **Rationale**: Industry-standard, comprehensive security features.
  - **Alternatives**: Custom solutions (rejected due to lack of maturity).
  
- **ADR-002**: Use of OAuth 2.0 for token generation.
  - **Context**: Tokens must be securely generated and time-bound.
  - **Decision**: Implement OAuth 2.0 for token management.
  - **Rationale**: Widely adopted for its robust security considerations.
  - **Alternatives**: JWT-only solutions (rejected for lack of refresh capabilities).

### Simplicity Gate Assessment

- **Simplicity Rating**: `appropriate` — Each technical element directly maps to the functional requirements. FR-001, FR-002, and FR-003 are served by password hashing and token issuance mechanisms. FR-004 and FR-006 are addressed by account status checks and failed attempt limits respectively. FR-005 is supported by returning specific HTTP status codes and messages.

## Affected Services

- `S-01`

## API Changes

| Service | Endpoint | Method | Change |
|---------|----------|--------|--------|
| `S-01` | `/api/v1/auth/login` | POST | enhancement |

## Open Questions / Gaps

_No gaps identified._