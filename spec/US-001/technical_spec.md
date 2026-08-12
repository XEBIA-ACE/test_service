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