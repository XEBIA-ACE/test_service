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