# Email Verification

| | |
|---|---|
| **ID** | US-002 |
| **Feature** | F-01 — User Registration |
| **Epic** | EP-001 — User Account Creation |
| **Status** | Draft |
| **Date** | 2026-08-10 |

## Background

Part of feature *User Registration*.

## Acceptance Criteria

### Story

- [ ] Given Send a verification link to the user's email upon registration to verify the email address.
- [ ] When user interacts
- [ ] Then requirements are met

### Epic

- [ ] Given a new user, when they submit the registration form with valid data, then they should receive a confirmation email.
- [ ] Given a user, when they request password recovery, then they should receive password reset instructions.

## Proposed Solution

### Functional Specification

## S-001

### Purpose
This specification defines how the E-commerce Platform Service verifies user email addresses upon registration to ensure data integrity and account security.

### Scope
This specification encompasses sending a verification link to a user's email and validating the email upon registration within the E-commerce Platform Service.

### Non-Goals
1. Handling registration form submissions
2. User authentication post-registration
3. Password recovery processes
4. Spam protection measures
5. Email delivery optimization
6. User interface design for registration
7. Interaction with third-party email providers
8. Social login verification
9. Shopping cart functionality
10. Profile management services

### Key Entities
- **User**: Attributes include `email` (String), `isVerified` (Boolean)
- **VerificationToken**: Attributes include `token` (String), `expiryDate` (Date), `userEmail` (String)

### Functional Requirements
- FR-001: The system SHALL generate a unique verification token upon user registration.
- FR-002: The system MUST send a verification email containing the verification link to the newly registered user's email address.
- FR-003: The system SHALL require that the verification token is valid and not expired when the user clicks the verification link.
- FR-004: The system MUST update the user's status to verified upon successful verification of the email address.
- FR-005: The system SHOULD resend the verification email if the user requests it through the registration interface.
- FR-006: The system SHALL invalidate the token once it has been used for verification or has expired.

### Assumptions Propagation
- A-001: Verification emails will be sent immediately upon user registration.
  - Cross-reference: FR-001, FR-002
- A-002: Verification tokens are valid for 24 hours.
  - Cross-reference: FR-003, FR-006
- A-003: Users can request a resend of the verification email.
  - Cross-reference: FR-005

### Success Criteria
- SC-001: Email verification link delivery success rate must be at least 95%.
- SC-002: User verification status accuracy equals 100% post-verification.
- SC-003: Resend request handling response time is less than 2 seconds.

### Priority Levels
- P1: FR-002, FR-004
- P2: FR-001, FR-003, FR-005
- P3: FR-006

### Edge Cases
- EC-001: Given a user with a non-verified email, when registration is completed without an available email server, then an error message shall inform the user and retry logic shall be initiated.
- EC-002: Given an expired verification token, when a user clicks the verification link, then an error shall be displayed suggesting the resend option.
- EC-003: Given a successfully verified email, when the verification link is clicked again, then the user should be informed that their email has already been verified.
- EC-004: Given an incorrect or malformed token, when a user clicks an invalid verification link, then an error message should be displayed, and manual support escalation should be suggested.

### Independent Testability
- Preconditions: User registration is completed, email server is operational.
- User Action: User clicks the verification link in the email.
- Observable Outcome: User's email status updates to verified successfully.

### Technical Design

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

## Affected Services

- `S-001`

## API Changes

| Service | Endpoint | Method | Change |
|---------|----------|--------|--------|
| `S-001` | `/api/v1/users/register` | POST | enhancement |
| `S-001` | `/api/v1/users/verification` | GET | new |

## Open Questions / Gaps

_No gaps identified._