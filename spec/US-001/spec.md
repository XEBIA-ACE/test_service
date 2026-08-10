# Apply for Leave for All Types

| | |
|---|---|
| **ID** | US-001 |
| **Feature** | F-01 — Employee Leave Management System |
| **Epic** | EP-001 — Employee Leave Workflow and Policy Automation |
| **Status** | Draft |
| **Date** | 2026-08-10 |

## Background

Part of feature *Employee Leave Management System*.

## Acceptance Criteria

### Story

- [ ] Given Allows employees to submit leave requests (Annual, Sick, Maternity/Paternity, Emergency, Custom) and view up-to-date leave balances, while enforcing company leave policies and validating balances.
- [ ] When user interacts
- [ ] Then requirements are met

### Epic

- [ ] Given an employee with available leave balance, when they apply for leave, then the system should allow submission and notify the relevant manager.
- [ ] Given a leave request, when a manager reviews it, then they can approve or reject with comments and the employee receives an email notification.
- [ ] Given a department/team calendar, when any member takes approved leave, then their absence is visible in the shared calendar view.
- [ ] Given company leave policies, when employees accumulate leave, then accrual and carry-forward are calculated automatically.
- [ ] Given a leave application, when leave balance is insufficient or policy is violated, then the system rejects with a clear message.

## Proposed Solution

### Functional Specification

## S-LEAVE-001

### Purpose
This specification defines the required functionality of the Leave Management Service to manage leave applications, enforce company policies, validate leave balances, and provide up-to-date leave information to employees.

### Scope
The specification applies to the Leave Management Service and includes functionalities for applying and managing different types of leave requests, validating leave balances, and enforcing company policies.

### Non-Goals
1. Implementing user authentication flows
2. Designing notification systems
3. Handling payroll adjustments
4. Managing employee personal details outside leave context
5. Implementing detailed UI/UX specifics
6. Integrating with external payroll systems
7. Providing audit logs for management review
8. Supporting international leave policies 
9. Creating HR reports

### Key Entities
- **Employee**: Contains attributes like `employeeId (String)`, `name (String)`, `leaveBalance (Map<LeaveType, Integer>)`
- **LeaveRequest**: Attributes include `requestId (String)`, `employeeId (String)`, `leaveType (Enum)`, `startDate (Date)`, `endDate (Date)`, `status (String)`
- **LeaveType**: Enum values: `Annual`, `Sick`, `Maternity`, `Paternity`, `Emergency`, `Custom`

### Functional Requirements
- FR-001: The system SHALL allow employees to submit leave requests for all predefined leave types.
- FR-002: The system MUST validate leave balances before approving a request.
- FR-003: The system MUST enforce company leave policies during request submission and approval.
- FR-004: The system SHALL provide up-to-date leave balances to employees.
- FR-005: The system SHOULD handle validation errors with descriptive feedback.
- FR-006: The system MUST NOT approve leave requests if leave balances are insufficient.
- FR-007: The system SHALL allow employees to view their leave request history.
- FR-008: The system SHALL integrate with the policy engine to apply dynamic leave rules.
- FR-009: The system SHOULD accommodate custom leave types defined by the enterprise.
- FR-010: The system MAY trigger notifications upon leave request status changes.

### Assumptions Propagation
- A-001: Leave requests are approved based on existing company policies. (Related: FR-003, FR-008)
- A-002: Employees' leave balances are updated in real-time. (Related: FR-004)
- A-003: Custom leave types are permitted within company constraints. (Related: FR-009)

### Success Criteria
- SC-001: 90% of leave requests are validated successfully within 5 seconds.
- SC-002: Leave balance information must be updated and correct in at least 99% of all queries.
- SC-003: At least 95% of submitted requests compliant with policies must receive approval.

### Priority Levels
- P1: FR-001, FR-002, FR-003, FR-004
- P2: FR-005, FR-006, FR-007, FR-008
- P3: FR-009, FR-010

### Edge Cases
- EC-001: Given an employee request, when the balance is negative, then deny with a message explaining insufficient leave.
- EC-002: Given a custom leave type request, when no policy exists, then reject and inform policy absence.
- EC-003: Given a duplicate request submission, when already pending, then combine or cancel the subsequent request.

### Independent Testability
- Preconditions: Employee logged in, leave balance known, policies loaded
- Action: Employee submits a leave request
- Outcome: System processes and gives feedback on request submission

### Separation of Concerns
The functional specification focuses on what the system does concerning employee leave management without detailing technical implementation specifics like HTTP specifics or database interactions. Integration points involve coordination with the policy engine to dynamically apply leave rules.

### Technical Design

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

## Affected Services

- `S-LEAVE-001`

## API Changes

| Service | Endpoint | Method | Change |
|---------|----------|--------|--------|
| `S-LEAVE-001` | `/api/v1/leaves` | POST | Enhancement |

## Open Questions / Gaps

_No gaps identified._