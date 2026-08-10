## S-001

## Contracts & Interfaces

### API Contracts
#### POST /api/v1/users/verification
- **Request Payload**: `{ "email": "string" }`
- **Response 200**: Verification email successfully resent.
- **Response 400**: Invalid email address.
- **Response 404**: User not found.

### Data Schemas
#### MySQL Table: Users
- Modify existing:
  - **Columns**: 
    - `email` (VARCHAR)
    - `isVerified` (BOOLEAN)

#### New MySQL Table: VerificationTokens
- **Columns**:
  - `token` (VARCHAR, PRIMARY KEY)
  - `expiryDate` (DATETIME, INDEX)
  - `userEmail` (VARCHAR, FOREIGN KEY references Users.email)

## Test Strategy

### Test Cases

#### API Endpoint Tests
- **Test POST /api/v1/users/verification**:
  - Validate 200 response for successful email resent (`FR-005`).
  - Validate 400 response for invalid email formats.
  - Validate 404 response for non-existent users.

#### Token Validation Tests
- Ensure tokens are uniquely generated (`FR-001`, `FR-006`).
- Confirm expiry works correctly after 24 hours (`A-002`, `FR-003`).
- Ensure token invalidation post-verification (`FR-006`).

#### Email Verification Logic Tests
- Update `isVerified` to true post-successful verification (`FR-004`).

**Test Framework**: JUnit for Java-based components, Mockito for mocks. Supertest for any Node.js endpoints. MySQL test containers are used for integration tests.

## Implementation Approach

### Core Implementation Logic

#### Email Verification Process
- **Class `UserService`**:
  - Method `generateVerificationToken(String email)`: Creates and stores a token for a given email. [FR-001]
  - Method `sendVerificationEmail(String email)`: Initiates email sending with verification link. [FR-002]

- **Class `VerificationService`**:
  - Method `validateToken(String token)`: Checks token validity and expiry. [FR-003, FR-006]
  - Method `verifyUserEmail(String token)`: Marks user as verified if token is valid. [FR-004]

- **Class `ResendVerificationService`**:
  - Method `resendVerificationEmail(String email)`: Handles resend request, generating a new token if needed. [FR-005]

### Inter-service Calls and Async Patterns
- Email sending MUST use an asynchronous event-driven pattern to offload processing and ensure responsiveness. Spring's `@Async` or message queuing MAY be used.

### ADRs

#### ADR-001: Use of MySQL for Verification Token Storage
- **Context**: Need for persistence of verification tokens.
- **Decision**: Use MySQL due to existing integration in the service.
- **Rationale**: Consistency and simplicity, leveraging existing schema.
- **Alternative**: MongoDB was rejected due to increased complexity without matching benefit.

#### ADR-002: Asynchronous Email Dispatching
- **Context**: Ensuring immediate registration flow and non-blocking operations.
- **Decision**: Use asynchronous task execution via Spring's `@Async`.
- **Rationale**: Improved user experience and service scalability.
- **Alternative**: Synchronous emails; rejected due to potential latency issues.

### Simplicity Gate Assessment
- **Appropriate**: All technical components map clearly to functional requirements. No unnecessary abstraction or activity identified.
  
### Affected Services and API Changes
- **Service**: E-commerce Platform Service
- **API Changes**: Addition of POST /api/v1/users/verification for resending verification emails. Adjusted user verification logic, no existing service disruptions.

### Context
The design integrates seamlessly into the current architecture, leveraging both Java Spring Boot and Node.js where applicable, harmonizing with existing database schemas, and ensuring compliance and performance criteria are robustly met.