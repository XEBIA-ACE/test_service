## S-01

### Purpose
Enable users to set up multi-factor authentication (MFA) to enhance their account security after verifying their email.

### Scope
This specification covers the Identity and Access Management Service's capability to allow users to enable MFA post-email verification.

### Non-Goals
1. Describe endpoint implementation details
2. Handle email delivery errors
3. Manage user account creation
4. Define authentication token schema
5. Integrate with third-party OTP providers

### Key Entities

- **User**: 
  - Attributes: `id` (string), `email` (string), `emailVerified` (boolean), `mfaEnabled` (boolean)
  - Relationships: None

- **MultiFactorAuthentication**:
  - Attributes: `userId` (string), `mfaMethod` (string), `mfaStatus` (string)
  - Relationships: User (1:1)

### Functional Requirements

- **FR-001**: Identity and Access Management Service SHALL allow users to verify their email before enabling MFA.
- **FR-002**: Identity and Access Management Service SHALL allow users to enable MFA if their emailVerified status is TRUE.
- **FR-003**: Identity and Access Management Service MUST send a confirmation notification to the user's email upon successfully enabling MFA.
- **FR-004**: Identity and Access Management Service SHALL validate the MFA method before enabling it.
- **FR-005**: Identity and Access Management Service MUST NOT enable MFA for users whose email is not verified.

### Assumptions Propagation

- **A-001**: Users have already verified their email addresses (Referred in FR-002, FR-005)
- **A-002**: Valid MFA methods are predefined by the service (Referred in FR-004)

### Success Criteria

- **SC-001**: 95% of users enabling MFA should have their emailVerified status equals TRUE.
- **SC-002**: 100% of MFA enablement attempts should trigger a confirmation notification.

### Priority Levels

- **P1**: Enable MFA for verified users (FR-001, FR-002)
- **P2**: Send confirmation notification and validate methods (FR-003, FR-004)
- **P3**: Disallow MFA for unverified users (FR-005)

### Edge Cases

- **EC-001**: Given a user's emailVerified status is FALSE, when they attempt to enable MFA, then the system SHALL reject the attempt.
- **EC-002**: Given a valid MFA method is provided, when the user enables MFA, then the system SHALL update the user's mfaStatus to "ENABLED".
- **EC-003**: Given an invalid MFA method, when the user tries to enable MFA, then the system SHALL reject the attempt and alert the user.

### Independent Testability

- **Preconditions**: User is registered, and email is verified.
- **User Action**: User initiates MFA setup.
- **Outcome**: User receives confirmation of successful MFA setup.