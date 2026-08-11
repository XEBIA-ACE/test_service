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