# Update User Profile Information

| | |
|---|---|
| **ID** | US-002 |
| **Feature** | F-02 — Profile Management |
| **Epic** | EP-001 — User Profile Creation and Update |
| **Status** | Draft |
| **Date** | 2026-08-11 |

## Background

Part of feature *Profile Management*.

## Acceptance Criteria

### Story

- [ ] Given Enable users to modify their existing profile details such as name, email, and password through their account settings.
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
The specification defines how the User Management Service SHALL allow users to update their profile information, fulfilling user story US-002.

### Scope
This specification covers the User Management Service's capability to modify user profiles, specifically the update of name, email, and password fields.

### Non-Goals
1. Implementing authentication mechanisms
2. User registration processes
3. Profile picture management
4. Two-factor authentication setup
5. Email verification or notification sending
6. Account deletion
7. Batch processing of profile updates
8. Role management or permissions
9. Integration with third-party profile services
10. User preferences or settings adjustment

### Key Entities
- **User**: Represents an account holder
  - Attributes:
    - `name`: string
    - `email`: string
    - `password`: string
  - Relationships:
    - None specified

### Functional Requirements
- **FR-001**: The User Management Service MUST allow users to retrieve their current profile information for viewing and editing.
- **FR-002**: The User Management Service SHALL enable users to update their name in their profile.
- **FR-003**: The User Management Service SHALL allow users to change their email, ensuring the new email is not already in use by another account.
- **FR-004**: The User Management Service SHALL enable users to update their password, requiring the new password to meet predefined complexity rules.
- **FR-005**: The User Management Service MUST validate that all required fields are present and correctly formatted before proceeding with updates.
- **FR-006**: If a profile update fails, the User Management Service SHALL provide an error message explaining which fields need correction or why the update was rejected.
- **FR-007**: The User Management Service SHOULD ensure all profile update transactions are secure and atomic, preventing partial updates.
- **FR-008**: The User Management Service MAY log profile change attempts for audit purposes.

### Assumptions Propagation
- **A-001**: Users are authenticated before accessing profile updates (FR-001 to FR-008).
- **A-002**: Only the authenticated user can update their profile information (FR-002 to FR-004).

### Success Criteria
- **SC-001**: Profile updates succeed at least 95% of the time under normal conditions.
- **SC-002**: Fields rejected due to validation errors MUST be accurately identified in responses 100% of the time.

### Priority Levels
- **P1**: FR-001, FR-002, FR-003, FR-004 (Profile updates)
- **P2**: FR-005, FR-006, FR-007 (Validation and error handling)
- **P3**: FR-008 (Audit logging)

### Edge Cases
- **EC-001**: Given a valid update request missing a field When processed Then the system responds with specific field validation errors.
- **EC-002**: Given a profile update with a duplicate email When attempted Then the system rejects the update and notifies the user.
- **EC-003**: Given a password change where the old password is reused When processed Then the system rejects the update due to insufficient complexity change.

### Independent Testability
Preconditions: 
1. User is authenticated and authorized.
2. User is on the profile settings page.
User Action: Request to update profile details.
Outcome: System updates only if all validations pass successfully.

### Separation of Concerns
This specification strictly defines the operational behavior of the User Management Service in handling profile updates. It does not include technical details such as endpoint configurations or internal data structures. All external integration points include logical roles without reference to specific products or technologies.

### Technical Design

## S-01

### Contracts & Interfaces

**API Contract Changes**:

1. **Endpoint**: PUT `/api/v1/profile`
   - **Request Body**:
     - `name`: string
     - `email`: string
     - `password`: string
   - **Response**:
     - **Success**: 200 OK
       - Body: `{ "message": "Profile updated successfully" }`
     - **Error**: 400 Bad Request
       - Body: `{ "errors": [ { "field": "<field_name>", "message": "<validation_error>" } ] }`

2. **Data Model**:
   - **Table**: `users`
     - **Columns**:
       - `id`: BIGINT
       - `name`: VARCHAR
       - `email`: VARCHAR (unique constraint)
       - `password`: VARCHAR
     - **Indexes**:
       - Index on `email` for fast lookup during email validation

### Test Strategy

1. **Test Suite**: API Contract Validation
   - **Framework**: Jest, Supertest for Node.js endpoints
   - **Tests**:
     - Validate successful profile update for valid input (FR-001 to FR-004)
     - Check for 400 error with detailed field-level validation errors on incorrect input (FR-006)
     - Ensure transaction atomicity with no partial updates (FR-007)

2. **Test Cases**:
   - Test updating `name`, `email`, and `password` together and individually.
   - Email update rejection if duplicate exists (FR-003, EC-002).
   - Password complexity and reuse validation (FR-004, EC-003).

### Implementation Approach

**Core Implementation Logic**:

1. **Node.js Profile Controller**:
   - Class: `ProfileController`
   - Method: `updateProfile()`:
     - Validate request data against criteria (name, email uniqueness, password complexity).
     - Use `Service` class to handle logic and database transactions.

2. **Java UserService**:
   - Class: `UserService`
   - Methods:
     - `validateEmailUniqueness()`: Ensures unique email constraint.
     - `validatePasswordComplexity()`: Enforces password rules.
     - `updateUserProfile()`: Handles main update logic ensuring atomicity.

3. **Transaction Management**:
   - Use PostgreSQL transaction management to ensure atomic operations.
   - Wrap update in a transaction block to rollback in case of error.

4. **Inter-Process Communication**:
   - Use internal calls between Node.js Express controller and Java service layer.
   - Implement secure communication using OAuth 2.0 for service authentication.

5. **Logging**:
   - Log all update attempts for auditing. Use a logging framework like Log4j in Java for structured logs.

### Architectural Decision Records (ADRs)

- **ADR-001**: Use of Node.js for API Layer
  - Context: User Management API endpoints were dynamically handled.
  - Decision: Use Node.js for API and Java for service logic.
  - Rationale: Leverage existing Node.js setup for API handling.
  - Alternative: Pure Java solution, rejected for existing Node.js infrastructure.

- **ADR-002**: PostgreSQL Transactions for atomicity
  - Context: Atomic profile updates were necessary per FR-007.
  - Decision: Use PostgreSQL transactions to ensure an all-or-nothing update.
  - Rationale: Ensures updates are fully applied or completely rolled back.

### Simplicity Gate Assessment

- **Rating**: appropriate
  - Each technical element maps to corresponding functional requirements (FR-001 to FR-008).
  - Existing architecture leveraged to its full extent for new requirements.

### Affected Services and API Changes

- **Affected Service**: User Management Service
- **API Changes**:
  - PUT `/api/v1/profile`: Enhanced endpoint to support full updates with new contracts.

## Affected Services

- `S-01`

## API Changes

| Service | Endpoint | Method | Change |
|---------|----------|--------|--------|
| `User Management Service` | `/api/v1/profile` | PUT | Modification of existing functionality to support profile updates with validation |

## Open Questions / Gaps

_No gaps identified._