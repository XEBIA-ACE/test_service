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