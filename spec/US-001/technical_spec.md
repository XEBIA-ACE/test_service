## S-LEAVE-001

### Contracts & Interfaces

**API Contracts**

1. **POST /api/v1/leaves**
   - **Request**: Contains `employeeId`, `leaveType`, `startDate`, `endDate`.
   - **Response**: Provides `requestId`, `status`, and `message`.
   - **Validation**: Checks leave balance and policy compliance.

2. **GET /api/v1/leaves/{employeeId}**
   - **Response**: Array of `LeaveRequest`, each containing `requestId`, `leaveType`, `startDate`, `endDate`, `status`.
   - **Validation**: Confirms valid `employeeId`.

3. **PUT /api/v1/leaves/{leaveId}**
   - **Request**: Contains status changes, if applicable.
   - **Response**: Confirms status update or provides error message.

**Data Model**

1. **Tables**
   - **Employee**: `employeeId (VARCHAR PK)`, `name (VARCHAR)`, `leaveBalance JSONB (Map<LeaveType, INTEGER>)`.
   - **LeaveRequest**: `requestId (VARCHAR PK)`, `employeeId (VARCHAR)`, `leaveType (ENUM)`, `startDate (DATE)`, `endDate (DATE)`, `status (ENUM)`.

2. **Indexes**
   - Index on `employeeId` for fast retrieval of leave requests.

### Test Strategy

**Test Framework**: Use JUnit and Mockito for unit tests, Spring Boot Test for integration tests.

1. **Test Case: POST /api/v1/leaves with Valid Data**
   - Confirms processing correct data initializes a valid `LeaveRequest`.
   - Validates FR-001, FR-002, FR-003 compliance.

2. **Test Case: GET /api/v1/leaves/{employeeId}**
   - Verifies leave history is accurately fetched and matches existing records.
   - Validates FR-004 and FR-007 compliance.

3. **Test Case: Insufficient Leave Balance**
   - Tests if a leave request fails with inadequate balance.
   - Confirms compliance with FR-006 and handles EC-001.

4. **Integration Test: Policy Engine Validation**
   - Simulates policy rule applications impacting leave requests.
   - Validates FR-003 and FR-008 compliance.

### Implementation Approach

**Core Logic**

1. **Classes and Methods**

   - **LeaveController**
     - `submitLeaveRequest()`: Handles POST requests for leave applications.
     - `getLeaveHistory()`: Retrieves leave history for a specific employee.
     - `updateLeaveStatus()`: Updates status of the specified leave request.

   - **ApplicationService**
     - `validateLeaveBalance(Employee, LeaveRequest)`: Ensures leave balance suffices.
     - `enforceCompanyPolicies(LeaveRequest)`: Integrates with Drools to apply rules.
     - `submitRequest(LeaveRequest)`: Persists valid requests to database.

   - **PolicyEngine**
     - Utilizes Drools for dynamic policy enforcement in `evaluateLeavePolicy(LeaveRequest)` method.

**Inter-Service Communication**

- **Async Patterns**
  - Utilizes RabbitMQ to trigger notifications on request status changes, handling FR-010 in an asynchronous manner.

**Architectural Decision Records (ADRs)**

- **ADR-001**: **Use of Drools for Policy Enforcement**
  - **Context**: Requires dynamic policy application across diverse leave types.
  - **Decision**: Use Drools for managing complex business rules.
  - **Rationale**: Efficiently handles dynamic, evolving policies and supports FR-003 and FR-008.
  - **Alternatives**: Manually coded rules (Rejected due to lack of flexibility).

- **ADR-002**: **Spring Boot for REST API Implementation**
  - **Context**: Existing choice of Spring Boot aligns with project stack.
  - **Decision**: Continue using Spring Boot for REST services.
  - **Rationale**: Proven efficacy in RESTful API design and integration with other components.
  - **Alternatives**: .NET Core (Rejected due to consistency with existing services).

### Simplicity Gate Assessment

- **Appropriate**: The technical elements and design decisions are directly mapped to functional requirements. Every service component is purposed and justified, with no extraneous layers or unused features observed on initial review. 

### Affected Services and API Changes

- **Service**: Changes will primarily affect the Leave Management Service.
- **API Changes**: New paths and validations have been added but remain consistent with stated endpoints. Further expansions may require additional routes specifically for policy updates if policies are externally refreshed.