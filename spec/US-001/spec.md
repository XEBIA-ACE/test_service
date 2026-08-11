# Create User Profile

| | |
|---|---|
| **ID** | US-001 |
| **Feature** | F-02 — Profile Management |
| **Epic** | EP-001 — User Profile Creation and Update |
| **Status** | Draft |
| **Date** | 2026-08-11 |

## Background

Part of feature *Profile Management*.

## Acceptance Criteria

### Story

- [ ] Given Allow new users to set up an initial profile using their name, email, and password upon signing up.
- [ ] When user interacts
- [ ] Then requirements are met

### Epic

- [ ] Given a user navigates to the profile section, when they enter valid information, then the profile should save successfully.
- [ ] Given a profile is incomplete, when a user logs in, then they are notified about the incomplete profile fields.
- [ ] Given an administrator needs to view user profiles, when they access the admin panel, then they can see the list of all profiles.

## Proposed Solution

### Functional Specification

## S-01

### Purpose
The purpose of this specification is to define the requirements for creating a user profile during the signup process within the User Management Service.

### Scope
This specification covers the functionality for setting up an initial user profile using a name, email, and password during signup in the User Management Service.

### Non-Goals
1. Authentication processes beyond initial profile creation.
2. Password recovery features.
3. User profile updates post initial creation.
4. Integration of third-party authentication services.
5. Providing user authorization.
6. Handling of user role assignments.
7. Data analytics or reporting functionalities.
8. Email verification process post signup.
9. Handling large-scale concurrent signup requests.
10. Storage and management of user data backups.

### Key Entities
- **UserProfile**: Represents the user's profile with attributes name (String), email (String), and password (String).
- **SignupRequest**: Contains the UserProfile data and triggers user profile creation.
- **SignupResponse**: Confirms successful creation of a user profile.

### Functional Requirements
- **FR-001**: The User Management Service MUST allow new users to create a profile using a name, email, and password.
- **FR-002**: The User Management Service SHALL validate that the email provided is unique and follows standard email format.
- **FR-003**: The User Management Service MUST ensure the password meets predefined security criteria (e.g., minimum length, complexity).
- **FR-004**: The User Management Service SHALL NOT store plaintext passwords and MUST employ hashing before storage.
- **FR-005**: The User Management Service SHOULD provide feedback if profile creation fails due to validation errors.
- **FR-006**: The User Management Service MUST integrate with existing data validation services to enforce email uniqueness and format.

### Assumptions
- **A-001**: Users must provide a unique email not currently registered in the system.
- **A-002**: Passwords must adhere to a minimal security standard assumed to be at least 8 characters long.
- **A-003**: Profile creation occurs synchronously upon user initiation.

### Success Criteria
- **SC-001**: The system successfully creates a user profile at least 95% of the time on the first attempt.
- **SC-002**: The system detects and reports all invalid email formats with at least 99% accuracy.
- **SC-003**: Password hashing is correctly implemented for 100% of users upon registration.

### Priority Levels
- **P1**: FR-001, FR-006
- **P2**: FR-002, FR-003, FR-005
- **P3**: FR-004

### Edge Cases
- **EC-001**: Given an existing registered email, when a new user attempts signup, then the system must reject the attempt and inform the user of the email conflict.
- **EC-002**: Given an insecure password entry during signup, when a signup is attempted, then the system must notify the user of inadequate password security requirements.

### Independent Testability
- **Preconditions**: User Management Service is operational; user is not in the system.
- **Action**: User submits a SignupRequest with a unique email, valid password, and valid name.
- **Outcome**: The system returns a SignupResponse confirming profile creation.

### Separation of Concerns
The scope of this spec is limited to profile creation capabilities. Error conditions are treated as logical checks within the functional framework without reference to implementation specifics.

### Technical Design

## S-01

### Contracts & Interfaces

#### API Contracts
- **Endpoint**: `POST /api/v1/users`
  - **Request Body**: 
    - `name` (String) - User's full name.
    - `email` (String) - User's email address.
    - `password` (String) - User's password.
  - **Response**:
    - Success: `SignupResponse` with a message indicating profile creation.
    - Error: Detailed error message specifying validation errors (e.g., email in use, insecure password).

#### Database Schema
- **Table**: `users`
  - `id` (UUID, Primary Key)
  - `name` (VARCHAR, NOT NULL)
  - `email` (VARCHAR, NOT NULL, UNIQUE INDEX)
  - `password_hash` (VARCHAR, NOT NULL)

### Test Strategy

1. **Validation Tests**:
   - **Unique Email Test**: Confirm response when email already exists.
   - **Email Format Test**: Test various email formats for correctness.
   - **Password Security Test**: Validate password length and complexity constraints.
   
2. **Database Tests**:
   - **Email Uniqueness Constraint Test**: Ensure database rejects duplicate emails.
   - **Hashed Password Storage Test**: Validate the password is stored as hash, not plaintext.
   
3. **Integration Tests**:
   - Ensure full flow from user submission to profile confirmation works, presence of hashed password, and unique email constraint handling.

**Testing Tools**: Jest and Supertest for Node.js components. JUnit and Mockito for integration with Spring Security components.

### Implementation Approach

#### Core Implementation Logic

- **Node.js Controller**: `ProfileController`
  - **Method**: `createUserProfile(SignupRequest request)`
  - Input validation performed using the `express-validator`.
  
- **Validation Module**: 
  - **Function**: `validateSignupRequest(SignupRequest request)`
    - Validates email format using regex, cross-checks email uniqueness via a database call, validates password complexity.
  
- **Security Module**:
  - **Function**: `hashPassword(String password)`
    - Uses bcrypt library in Node.js to hash user passwords before storage.

- **Database Operations**: 
  - Utilize PostgreSQL query to insert validated user profile into `users` table with hashed password.
  
- **Error Handling**: Implement express middleware to catch and format validation errors.

### Architectural Decision Records (ADRs)

#### ADR-001: Use of Node.js for User Profile Management
- **Context**: Node.js is already used for handling registration APIs.
- **Decision**: Use Node.js for managing the functionality to create user profiles due to consistency and maintainability across the service.
- **Rationale**: Centralizes profile management logic in Node.js which the team already supports.
- **Alternatives**: Considered using Java Spring but rejected due to increased complexity and divergence from existing patterns.

#### ADR-002: Email Uniqueness Check at the Database Level
- **Context**: Ensures no duplicate emails are stored.
- **Decision**: Implement a UNIQUE INDEX on the `users` table's email.
- **Rationale**: Leverages database capabilities for integrity rather than solely relying on application-layer checks.
- **Alternatives**: Application-side validation only, but less reliable under concurrent requests.

#### ADR-003: Password Hashing Using bcrypt
- **Context**: Requirement for secure storage.
- **Decision**: Use bcrypt library for password hashing.
- **Rationale**: Widely regarded for security strength and ease of integration with Node.js.
- **Alternatives**: SHA-256 was considered, rejected due to lack of built-in salting and iterative hashing.

### Simplicity Gate Assessment
- **Assessment**: Appropriate. Each technical design element established serves one or more functional requirements.

### Affected Services and API Changes
- **Affected Service**: User Management Service.
- **API Changes**: Addition of `POST /api/v1/users` endpoint for user profile creation. No existing endpoints altered. 

### Context
- This technical specification lays out the necessary components to implement synchronized user profile creation with specified requirements ensuring system integrity and security.

## Affected Services

- `S-01`

## API Changes

| Service | Endpoint | Method | Change |
|---------|----------|--------|--------|
| `S-01` | `/api/v1/users` | POST | update |

## Open Questions / Gaps

_No gaps identified._