# User Registration with Email Verification

| | |
|---|---|
| **ID** | US-001 |
| **Feature** | F-01 — User Registration and Authentication |
| **Epic** | EP-001 — Implement Secure User Registration |
| **Status** | Draft |
| **Date** | 2026-08-12 |

## Background

Part of feature *User Registration and Authentication*.

## Acceptance Criteria

### Story

- [ ] Given This story covers the process where a new user can register using their email and receive a link to verify their account.
- [ ] When user interacts
- [ ] Then requirements are met

### Epic

- [ ] Given a new user, when they register, then they receive a verification email.
- [ ] Given an existing user, when they attempt to re-register with the same email, then they receive an error message.
- [ ] Given a user with a verified email, when they set up multi-factor authentication, then it is successful.
- [ ] Given a user, when they enter invalid credentials, then they see a clear error message.

## Proposed Solution

### Functional Specification

## S-01

### Purpose
The functional specification defines how the Identity and Access Management Service enables a new user to register using an email and receive a verification link.

### Scope
This specification covers the registration and email verification processes in the Identity and Access Management Service, focusing on user registration, email sending, and account verification functionalities.

### Non-Goals
1. Password reset process
2. SMS-based authentication mechanisms
3. User profile management
4. Session handling outside of registration
5. Administrative user controls
6. Multi-factor authentication
7. OAuth integration
8. Privacy and security settings
9. UI design specifics
10. Internal error logging mechanisms

### Key Entities
- **User**: 
  - `email` (string)
  - `password` (string)
  - `isVerified` (boolean)
- **VerificationToken**: 
  - `token` (string)
  - `userId` (string)
  - `expiresAt` (datetime)

### Functional Requirements

- **FR-001**: The system SHALL allow a user to submit an email and password to initiate registration.
- **FR-002**: The system SHALL validate the email for proper format and uniqueness.
- **FR-003**: The system SHALL validate the password for minimum required complexity.
- **FR-004**: The system SHALL generate a verification token upon successful registration.
- **FR-005**: The system SHALL send an email containing a verification link to the user's provided email address.
- **FR-006**: The system SHALL verify the user's account when the link in the email is accessed.
- **FR-007**: The system SHALL allow the user one verification attempt per generated token.
- **FR-008**: The system MUST expire the token after a predefined duration without verification.
- **FR-009**: The system MUST prevent a verified user from re-using the verification link.

### Assumptions Propagation
- **A-001**: Email addresses are unique identifiers for users. (Affects FR-002)
- **A-002**: Password complexity requirements are predefined. (Affects FR-003)
- **A-003**: The token expiration duration is 24 hours. (Affects FR-008)
- **A-004**: Email verification indicates account activation. (Affects FR-006)

### Success Criteria

- **SC-001**: Registration success rate equals 90% or greater.
- **SC-002**: Verification email delivery rate equals 95% or greater.
- **SC-003**: Successful user verification link clicks reach at least 85%.

### Priority Levels

- **P1**: FR-001, FR-006
- **P2**: FR-002, FR-003, FR-005, FR-007, FR-008
- **P3**: FR-004, FR-009

### Edge Cases

- **EC-001**: Given a duplicate email, When registration is attempted, Then the system should reject it with a notification about the duplicate email.
- **EC-002**: Given an improperly formatted email, When registration is attempted, Then the system should reject it with a notification about incorrect email format.
- **EC-003**: Given an expired token, When a verification link is accessed, Then the system should notify the user that the token has expired.
- **EC-004**: Given a valid token but already verified user, When a verification link is accessed, Then the system should notify the user that verification is complete.

### Independent Testability

**Test Scenario**: A new user registers and verifies their account.
- **Preconditions**: No existing account with the email, proper email format, password meets complexity.
- **User Action**: User submits registration form and clicks on received verification link.
- **Outcome**: User account is activated and confirmed as verified without error notifications.

### Separation of Concerns
Behavioral capabilities ensure a user-focused flow for registration and email verification, excluding details like endpoint paths or implementation specifics. Errors in registration are addressed through validation rules clarifying email and token conditions. External systems that manage email are referenced as the Email Service.

### Technical Design

## S-01

## Technical Specification: Identity and Access Management Service

### Contracts & Interfaces

#### API Contracts

- **POST /api/v1/users/register**:
  - **Request Body**:
    - `email`: string, required, unique, valid format
    - `password`: string, required, must meet complexity requirements
  - **Responses**:
    - `201 Created`: Successfully registered, verification email sent
    - `400 Bad Request`: Validation error for fields
    - `409 Conflict`: Email already registered
    
- **GET /api/v1/users/verify**:
  - **Query Parameters**:
    - `token`: string, required
  - **Responses**:
    - `200 OK`: User verified successfully
    - `400 Bad Request`: Token validation failed (expired or invalid)
    - `409 Conflict`: User is already verified

#### Data Models

- **User Table**
  - Columns: `email (PK, string)`, `password (hash)`, `isVerified (boolean, default: false)`

- **VerificationToken Table**
  - Columns: `token (PK, UUID)`, `userId (FK, string)`, `expiresAt (datetime)`

### Test Strategy

- **Unit Testing**: Using Mocha and Chai for Node.js
  - **Test Case**: Validate email format
    - **Contract**: 400 error response for invalid `email` in `/api/v1/users/register`
  - **Test Case**: Duplicate email registration
    - **Contract**: 409 error response for `email` conflict in `/api/v1/users/register`
  - **Test Case**: Password complexity
    - **Contract**: 400 error response if `password` does not meet criteria

- **Integration Testing**: Using Supertest to test endpoints
  - **Test Case**: Successful registration flow
    - **Contracts**: 201 response, presence of verification email
  - **Test Case**: Token expiration
    - **Contracts**: 400 error when accessing with expired `token` in `/api/v1/users/verify`

### Implementation Approach

#### Core Implementation Logic

- **UserRegistrationService** (class)
  - Method: `register(email, password)`
    - Checks email format, uniqueness, and password complexity
    - Creates a user entry in the database
    - Generates verification token and stores it
    - Sends verification email via AWS SES

- **VerificationService** (class)
  - Method: `verify(token)`
    - Validates the token, ensuring it has not expired
    - Marks user as verified if valid
    - Invalidates the token to prevent reuse

#### Inter-Service Calls

- **Email Service**: Use AWS SES to send verification emails. Integration via AWS SDK for Node.js, with asynchrony to improve registration responsiveness.

### Architectural Decision Records (ADRs)

- **ADR-001: Use of AWS SES for Email Sending**
  - **Context**: Reliable email delivery for verification
  - **Decision**: Chose AWS SES for its easy Node.js integration and reliability
  - **Rationale**: Seamless integration with existing AWS ecosystem
  - **Alternative**: SMTP, rejected for complexity and overhead

### Simplicity Gate Assessment

- **Rating**: `appropriate`
  - Direct mappings include: `POST /api/v1/users/register` for FR-001 to FR-005, `GET /api/v1/users/verify` for FR-006 to FR-009

### Affected Services and API Changes

- **Service**: Identity and Access Management Service
- **API Changes**: Addition of two new endpoints for registration and verification to handle user onboarding and activation.

### Context Recap

- **Service**: Identity and Access Management Service
- **Existing Endpoints**: Extended with `/api/v1/users/register` and `/api/v1/users/verify`
- **Referenced Functional Requirements**: 9 related to registration and verification

## Affected Services

- `S-01`

## API Changes

| Service | Endpoint | Method | Change |
|---------|----------|--------|--------|
| `S-01` | `POST /api/v1/users` | POST | enhancement |

## Open Questions / Gaps

_No gaps identified._