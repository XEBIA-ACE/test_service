# User Registration

| | |
|---|---|
| **ID** | US-001 |
| **Feature** | F-01 — User Registration |
| **Epic** | EP-001 — User Account Creation |
| **Status** | Draft |
| **Date** | 2026-08-10 |

## Background

Part of feature *User Registration*.

## Acceptance Criteria

### Story

- [ ] Given Enable new users to register an account by submitting the required information.
- [ ] When user interacts
- [ ] Then requirements are met

### Epic

- [ ] Given a new user, when they submit the registration form with valid data, then they should receive a confirmation email.
- [ ] Given a user, when they request password recovery, then they should receive password reset instructions.

## Proposed Solution

### Functional Specification

## S-001

### Functional Specification for User Registration

#### Purpose
To specify the requirements for enabling new users to register on the E-commerce Platform Service.

#### Scope
This specification covers the registration process for new users within the E-commerce Platform Service, focusing on collecting and validating user information.

#### Non-Goals
1. User login functionality
2. Password recovery process
3. Shopping cart management
4. Product browsing
5. Order placement
6. Payment processing
7. User profile updates
8. Notification preferences
9. Account deletions

#### Key Entities
- **User**: 
  - Attributes: `username` (String), `email` (String), `password` (String)
  - Relationships: None

#### Functional Requirements

- **FR-001**: The system SHALL allow new users to input `username`, `email`, and `password` during registration.
- **FR-002**: The system MUST validate that `username` is unique within the system.
- **FR-003**: The system MUST validate that `email` is in a valid format and unique.
- **FR-004**: The system SHALL require a `password` with a minimum of 8 characters, at least one uppercase letter, one lowercase letter, and one number.
- **FR-005**: The system SHALL encrypt the `password` before storing it.
- **FR-006**: The system MUST create a new user account upon successful validation of inputs.
- **FR-007**: The system SHALL notify the user of successful registration via confirmation on the user interface.
- **FR-008**: The system SHALL NOT store plaintext passwords.
- **FR-009**: The system SHOULD inform the user of any input validation errors with appropriate messages.

#### Assumptions Propagation
- **A-001**: Assume new users have not interacted with the system before. Affects: FR-002, FR-003.

#### Success Criteria
- **SC-001**: Registration success rate must be at least 95%.
- **SC-002**: User receives feedback on input validation errors in less than 2 seconds.

#### Priority Levels
- **P1**: FR-001, FR-006, FR-007
- **P2**: FR-002, FR-003, FR-004, FR-005, FR-009
- **P3**: No requirements in this category as all relevant to user outcomes and core functionality

#### Edge Cases
- **EC-001**: Given a user attempts to register with an email already in use, when the registration form is submitted, then the system should display a specific error message about email duplication.
- **EC-002**: Given a user inputs a password with only lowercase letters, when the registration form is submitted, then the system should reject the registration due to password policy violation.
- **EC-003**: Given a user inputs an invalid email format, when the registration form is submitted, then the system should reject it and prompt the user to correct the email format.

#### Independent Testability
- **Minimum Viable Test Scenario**:
  - Preconditions: No prior account with the provided `email` or `username`, client connected to the registration interface.
  - User Action: Enter valid `username`, `email`, and `password`, then submit the registration form.
  - Outcome: User receives a registration success message on the screen.

#### Separation of Concerns
The specification addresses the behavior necessary for effective user registration, focusing purely on user interaction and business rules for information validation without implementation or system integration details.

### Technical Design

## S-001

# Technical Design Specification for User Registration in the E-commerce Platform Service

## Contracts & Interfaces

### API Contracts

#### Endpoint: POST /api/v1/auth/register
- **Description**: Registers a new user account.
- **Request Body**: 
  - `username`: String (required)
  - `email`: String (required, valid email format)
  - `password`: String (required, must satisfy password policy)
- **Response**:
  - **Success (201 Created)**: 
    - Body: `{ "message": "Registration successful" }`
  - **Error (400 Bad Request)**: 
    - Body: `{ "error": "Validation errors" }`
  - **Error (409 Conflict)**: 
    - Body: `{ "error": "Username or email already exists" }`

### Data Model Changes

#### Users Table (MySQL)
- **Table Name**: `users`
- **Columns**:
  - `id`: PRIMARY KEY, AUTO_INCREMENT
  - `username`: VARCHAR(255), UNIQUE
  - `email`: VARCHAR(255), UNIQUE
  - `password_hash`: VARCHAR(255)
- **Indexes**:
  - UNIQUE INDEX on `username`
  - UNIQUE INDEX on `email`

## Test Strategy

### Test Suite: UserRegistrationTests (Java Spring Boot)

#### Test Case: RegisterUserSuccessTest
- **Purpose**: Validate successful registration
- **Validates**: FR-001, FR-006, FR-007
- **Steps**:
  1. Mock valid input data
  2. Call POST /api/v1/auth/register
  3. Assert 201 status and success message

#### Test Case: ValidateUniqueUsernameAndEmailTest
- **Purpose**: Ensure uniqueness of username and email
- **Validates**: FR-002, FR-003
- **Steps**:
  1. Insert pre-existing user into `users` table
  2. Attempt registration with the same username/email
  3. Assert 409 status and error message

#### Test Case: ValidatePasswordPolicyTest
- **Purpose**: Enforce password policy
- **Validates**: FR-004
- **Steps**:
  1. Test with passwords of various formats
  2. Assert rejection for non-compliant passwords with 400 status

### Testing Tools
- **Java Spring Boot**: JUnit for unit and integration tests, Mockito for mocking

## Implementation Approach

### Core Implementation Logic

#### Class: UserRegistrationController
- **Method: registerUser**
  - Accepts `UserRegistrationRequest`
  - Validates input using `UserValidationService`
  - Hashes password using `PasswordEncoder`
  - Persists user to the database via `UserService`

#### Class: UserService
- **Method: createUser**
  - Inserts new `User` into `users` table
  - Returns user details on success

#### Class: UserValidationService
- **Method: validateUniqueUsernameAndEmail**
  - Checks against `users` table for existing records

#### Class: PasswordEncoder
- **Method: encodePassword**
  - Utilizes BCrypt algorithm from Spring Security

### Inter-Service Calls and Async Patterns
- No external service calls or asynchronous patterns required for registration. Direct interaction with MySQL.

### Architectural Decision Records (ADRs)

#### ADR-001: Unique User Constraint in MySQL
- **Context**: Requirement for unique usernames and emails (FR-002, FR-003)
- **Decision**: Implemented unique constraints at the database level
- **Rationale**: Leverages MySQL's capabilities for performance and reliability
- **Alternatives**: Application-level checks rejected due to inconsistency risks

### Simplicity Gate Assessment
- **Rating**: Appropriate 
  - Each technical element maps directly to functional requirements or supports core registration process.
  
### Affected Services and API Changes
- **Service**: E-commerce Platform Service
- **API Change**: New POST /api/v1/auth/register endpoint for user registration

### Context

- **Service**: E-commerce Platform Service
- **Existing Endpoints**: Now includes the new registration endpoint
- **Functional Requirements Referenced**: FR-001 to FR-009, ensuring comprehensive technical coverage

## Affected Services

- `S-001`

## API Changes

| Service | Endpoint | Method | Change |
|---------|----------|--------|--------|
| `S-001` | `/api/v1/auth/register` | POST | Enhancement |

## Open Questions / Gaps

_No gaps identified._