## S-01

### Technical Design Specification for MFA Enforcement

#### Contracts & Interfaces

1. **API Changes**:
    - **POST /api/v1/auth/mfa/enable**: Enables MFA for a user.
        - **Request Body**: `{ "userId": String, "enable": Boolean }`
        - **Response**: `200 OK` on success, `400 Bad Request` on validation error.
    - **POST /api/v1/auth/mfa/validate**: Validates MFA token during login.
        - **Request Body**: `{ "userId": String, "token": String }`
        - **Response**: `200 OK` on success, `401 Unauthorized` on invalid token.
    - **POST /api/v1/logs/mfa**: Logs MFA events for auditing.
        - **Request Body**: `{ "eventType": String, "userId": String, "timestamp": Long }`
        - **Response**: `202 Accepted`

#### Test Strategy

1. **JUnit** for Java components:
    - Test `enableMFA()` ensuring it updates `mfaEnabled` field in database.
    - Validate `validateMFAToken()` correctly identifies valid/invalid tokens.

2. **Mockito** for mocking database interactions and verifying log calls.

3. **Supertest** for Node.js API:
    - Test authentication flow through `/api/v1/auth/login` when MFA is enabled.
    - Check `/api/v1/auth/mfa/validate` response to valid and invalid tokens.

#### Implementation Approach

1. **Core Implementation Logic**:

   - **Java Classes**:
     - `MFAService`: Handles enabling/disabling MFA and validating tokens.
       - `enableMFA(String userId, boolean enable)`: Updates user `mfaEnabled` status.
       - `validateMFAToken(String userId, String token)`: Validates the provided token.
     
   - **Spring Security**:
     - Add a filter to intercept `/api/v1/auth/login` requests, checking `mfaEnabled`.
     - If `mfaEnabled`, redirect to `/api/v1/auth/mfa/validate`.

   - **Database**:
     - **Tables**: No changes to existing tables allowed as per requirement.
     - Use existing attributes `mfaEnabled` in User for status check and `mfaStatus` in Auth Session for logging purposes.

   - **Auditing**:
     - Log all MFA events by calling the internal `/api/v1/logs/mfa` endpoint using a REST client within Java services.

2. **Inter-Service Calls**:
   - Use async pattern with Spring's `@Async` annotation for logging MFA events.
   - Implement retries for failed log submissions to ensure robustness against transient network failures.

#### Architectural Decision Records

- **ADR-001**: Utilizing Spring Security for MFA validation
  - **Context**: Need secure and seamless integration for MFA validation.
  - **Decision**: Use Spring Security for handling MFA hooks and filters.
  - **Rationale**: Native integration with existing security configuration.
  - **Alternative**: Custom middleware rejected due to maintenance overhead.

- **ADR-002**: Using audit endpoint for logging
  - **Context**: Log MFA-related events as per compliance needs.
  - **Decision**: Implement a REST endpoint to centralize logging.
  - **Rationale**: Consistency with existing logging strategy.
  - **Alternative**: Direct DB logging rejected for lack of decoupling.

#### Simplicity Gate Assessment

- **Appropriate**: Each technical element directly maps to an FR.
- **Potentially Over-engineered**: No unnecessary abstractions or elements identified.
- **Under-specified**: No FRs were discovered lacking technical coverage.

#### Affected Services and API Changes

- **User Management Service**: Modified to enforce MFA.
- **API Changes**:
  - **POST /api/v1/auth/mfa/enable**: New endpoint to manage user MFA status.
  - **POST /api/v1/auth/mfa/validate**: New endpoint for MFA token validation.