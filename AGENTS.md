# AGENTS.md — Leave Management Service

## 1. Stack

| Technology | Role |
|---|---|
| Java 21 (LTS) + Spring Boot 3.x | Core application framework, REST API, DI container |
| Spring Web MVC | RESTful API layer, request/response handling |
| Spring Security + OAuth2 Resource Server | JWT validation, RBAC enforcement, SSO integration |
| Spring Data JPA + Hibernate | ORM, entity management, repository pattern |
| PostgreSQL 15 | Primary relational database |
| Flyway | Database schema versioning and migrations |
| Apache Kafka + Spring Kafka | Event streaming, domain event publishing/consuming |
| Drools 8.x (KIE) | Rules engine for dynamic leave policy evaluation |
| Camunda 8.x (Zeebe) | BPMN workflow orchestration for approval flows |
| Quartz Scheduler | Scheduled/batch jobs (accruals, resets, compliance) |
| Spring Batch | Batch processing for large-scale accrual and reporting jobs |
| MapStruct | DTO ↔ entity mapping |
| Lombok | Boilerplate reduction (builders, getters, loggers) |
| Micrometer + Prometheus | Metrics instrumentation |
| OpenTelemetry | Distributed tracing |
| SLF4J + Logback | Structured logging (JSON format in prod) |
| JUnit 5 + Mockito | Unit and integration testing |
| Testcontainers | Integration tests with real Postgres, Kafka, Redis |
| AssertJ | Fluent assertions |
| JaCoCo | Code coverage enforcement (90% minimum) |
| WireMock | External service stubbing in tests |
| Springdoc OpenAPI 3 | API documentation auto-generation |
| Docker + docker-compose | Containerisation and local dev orchestration |
| GitHub Actions | CI/CD pipeline |

> **Language choice:** This spec targets **Java 21 + Spring Boot 3.x**. If the team selects **.NET Core (C#)**, replace the Spring ecosystem with ASP.NET Core 8, EF Core, MassTransit (Kafka/RabbitMQ), NRules/custom rules engine, Elsa/Workflow Core, Hangfire, and xUnit/Moq — the folder structure and workflow sections remain structurally equivalent.

---

## 2. Project Structure

```
leave-management-service/
├── AGENTS.md                          # This file
├── tasks.md                           # Agent-generated task tracker (create before coding)
├── README.md                          # Developer setup and overview
├── pom.xml                            # Maven root POM (multi-module parent)
├── .env.example                       # Environment variable template
├── .gitignore
├── checkstyle.xml                     # Checkstyle rules (Google Java Style)
├── docker/
│   ├── Dockerfile                     # Production image definition
│   ├── Dockerfile.dev                 # Dev image with hot-reload support
│   └── docker-compose.yml            # Full local stack (app + deps)
├── .github/
│   └── workflows/
│       ├── ci.yml                     # Build, test, coverage, lint
│       └── release.yml                # Tag-triggered image build + push
├── docs/
│   ├── architecture-decisions/        # ADR files (adr-001-*.md …)
│   └── api/                           # Generated OpenAPI JSON/YAML (gitignored, built by CI)
├── scripts/
│   ├── run-local.sh                   # Convenience wrapper for docker-compose
│   └── seed-data.sql                  # Dev/test seed data
│
├── src/
│   ├── main/
│   │   ├── java/com/company/leave/
│   │   │   ├── LeaveManagementApplication.java   # Spring Boot entry point
│   │   │   │
│   │   │   ├── api/                              # Presentation layer
│   │   │   │   ├── controller/
│   │   │   │   │   ├── LeaveApplicationController.java
│   │   │   │   │   ├── LeaveBalanceController.java
│   │   │   │   │   ├── LeavePolicyController.java
│   │   │   │   │   ├── LeaveReportController.java
│   │   │   │   │   └── AdminController.java
│   │   │   │   ├── dto/
│   │   │   │   │   ├── request/
│   │   │   │   │   │   ├── LeaveApplicationRequest.java
│   │   │   │   │   │   ├── LeaveApprovalRequest.java
│   │   │   │   │   │   └── LeavePolicyRequest.java
│   │   │   │   │   └── response/
│   │   │   │   │       ├── LeaveApplicationResponse.java
│   │   │   │   │       ├── LeaveBalanceResponse.java
│   │   │   │   │       └── PagedResponse.java
│   │   │   │   ├── mapper/
│   │   │   │   │   ├── LeaveApplicationMapper.java   # MapStruct interface
│   │   │   │   │   └── LeaveBalanceMapper.java
│   │   │   │   └── advice/
│   │   │   │       ├── GlobalExceptionHandler.java   # @RestControllerAdvice
│   │   │   │       └── ErrorResponse.java
│   │   │   │
│   │   │   ├── domain/                           # Core domain model (pure Java, no framework deps)
│   │   │   │   ├── model/
│   │   │   │   │   ├── LeaveApplication.java      # JPA @Entity
│   │   │   │   │   ├── LeaveBalance.java
│   │   │   │   │   ├── LeavePolicy.java
│   │   │   │   │   ├── LeaveType.java             # @Entity or @Enumerated
│   │   │   │   │   ├── ApprovalStep.java
│   │   │   │   │   └── AuditLog.java
│   │   │   │   ├── enums/
│   │   │   │   │   ├── LeaveStatus.java
│   │   │   │   │   ├── LeaveCategory.java
│   │   │   │   │   └── ApprovalAction.java
│   │   │   │   ├── event/                         # Domain events (plain records)
│   │   │   │   │   ├── LeaveAppliedEvent.java
│   │   │   │   │   ├── LeaveApprovedEvent.java
│   │   │   │   │   ├── LeaveRejectedEvent.java
│   │   │   │   │   ├── LeaveCancelledEvent.java
│   │   │   │   │   └── BalanceAccruedEvent.java
│   │   │   │   └── exception/
│   │   │   │       ├── LeaveNotFoundException.java
│   │   │   │       ├── InsufficientBalanceException.java
│   │   │   │       ├── PolicyViolationException.java
│   │   │   │       └── WorkflowException.java
│   │   │   │
│   │   │   ├── service/                          # Application/business service layer
│   │   │   │   ├── LeaveApplicationService.java
│   │   │   │   ├── LeaveBalanceService.java
│   │   │   │   ├── LeavePolicyService.java
│   │   │   │   ├── LeaveCalendarService.java
│   │   │   │   ├── LeaveReportService.java
│   │   │   │   └── AuditService.java
│   │   │   │
│   │   │   ├── rules/                            # Drools rules engine integration
│   │   │   │   ├── DroolsConfig.java              # KieContainer / KieSession beans
│   │   │   │   ├── LeaveRulesEngine.java          # Facade: fire rules, collect results
│   │   │   │   └── facts/
│   │   │   │       ├── LeaveRequestFact.java
│   │   │   │       └── PolicyViolation.java
│   │   │   │
│   │   │   ├── workflow/                         # Camunda BPMN integration
│   │   │   │   ├── CamundaConfig.java
│   │   │   │   ├── LeaveApprovalWorkflow.java     # Process start/signal/query
│   │   │   │   └── delegate/
│   │   │   │       ├── ValidateLeaveDelegate.java  # JavaDelegate implementations
│   │   │   │       ├── NotifyManagerDelegate.java
│   │   │   │       ├── UpdateBalanceDelegate.java
│   │   │   │       └── AuditActionDelegate.java
│   │   │   │
│   │   │   ├── scheduler/                        # Quartz + Spring Batch jobs
│   │   │   │   ├── QuartzConfig.java
│   │   │   │   ├── AccrualJob.java                # Quartz Job: monthly accrual trigger
│   │   │   │   ├── BalanceResetJob.java
│   │   │   │   ├── ComplianceReportJob.java
│   │   │   │   └── batch/
│   │   │   │       ├── AccrualBatchConfig.java    # Spring Batch Job/Step/Reader/Writer
│   │   │   │       ├── AccrualItemReader.java
│   │   │   │       ├── AccrualItemProcessor.java
│   │   │   │       └── AccrualItemWriter.java
│   │   │   │
│   │   │   ├── messaging/                        # Kafka producers and consumers
│   │   │   │   ├── KafkaConfig.java
│   │   │   │   ├── producer/
│   │   │   │   │   └── LeaveEventProducer.java    # Publishes domain events to Kafka
│   │   │   │   └── consumer/
│   │   │   │       ├── HolidayCalendarConsumer.java
│   │   │   │       ├── AttendanceEventConsumer.java
│   │   │   │       └── PayrollSyncConsumer.java
│   │   │   │
│   │   │   ├── integration/                      # External system clients
│   │   │   │   ├── hrms/
│   │   │   │   │   ├── HrmsClient.java            # Feign/RestClient for user/role data
│   │   │   │   │   └── HrmsUserDto.java
│   │   │   │   ├── notification/
│   │   │   │   │   ├── NotificationClient.java
│   │   │   │   │   └── NotificationRequest.java
│   │   │   │   └── payroll/
│   │   │   │       ├── PayrollClient.java
│   │   │   │       └── PayrollLeaveDto.java
│   │   │   │
│   │   │   ├── repository/                       # Spring Data JPA repositories
│   │   │   │   ├── LeaveApplicationRepository.java
│   │   │   │   ├── LeaveBalanceRepository.java
│   │   │   │   ├── LeavePolicyRepository.java
│   │   │   │   └── AuditLogRepository.java
│   │   │   │
│   │   │   ├── security/                         # Security configuration
│   │   │   │   ├── SecurityConfig.java            # OAuth2 resource server, CORS, CSRF
│   │   │   │   ├── JwtClaimsExtractor.java        # Extract roles/claims from JWT
│   │   │   │   ├── RbacPermissionEvaluator.java   # @PreAuthorize custom evaluator
│   │   │   │   └── SecurityConstants.java
│   │   │   │
│   │   │   └── config/                           # Miscellaneous Spring configuration
│   │   │       ├── AppConfig.java                 # Bean definitions, RestClient, etc.
│   │   │       ├── CacheConfig.java               # Spring Cache (Redis or Caffeine)
│   │   │       ├── OpenApiConfig.java             # Springdoc / SwaggerUI config
│   │   │       ├── ObservabilityConfig.java       # Micrometer, OpenTelemetry setup
│   │   │       └── AsyncConfig.java               # ThreadPoolTaskExecutor for @Async
│   │   │
│   │   └── resources/
│   │       ├── application.yml                    # Base config (profiles: local, dev, prod)
│   │       ├── application-local.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       ├── db/migration/                      # Flyway migrations
│   │       │   ├── V1__create_leave_tables.sql
│   │       │   ├── V2__create_policy_tables.sql
│   │       │   ├── V3__create_audit_log.sql
│   │       │   └── V4__create_quartz_tables.sql
│   │       ├── rules/                             # Drools DRL files
│   │       │   ├── leave-eligibility.drl
│   │       │   ├── leave-balance-check.drl
│   │       │   └── leave-policy-validation.drl
│   │       ├── bpmn/                              # Camunda BPMN process definitions
│   │       │   ├── leave-approval-standard.bpmn
│   │       │   └── leave-approval-extended.bpmn
│   │       └── logback-spring.xml                 # JSON logging config
│   │
│   └── test/
│       ├── java/com/company/leave/
│       │   ├── unit/
│       │   │   ├── service/
│       │   │   │   ├── LeaveApplicationServiceTest.java
│       │   │   │   ├── LeaveBalanceServiceTest.java
│       │   │   │   └── LeavePolicyServiceTest.java
│       │   │   ├── rules/
│       │   │   │   └── LeaveRulesEngineTest.java
│       │   │   ├── workflow/
│       │   │   │   └── LeaveApprovalWorkflowTest.java
│       │   │   ├── scheduler/
│       │   │   │   └── AccrualJobTest.java
│       │   │   └── api/
│       │   │       └── LeaveApplicationControllerTest.java   # @WebMvcTest
│       │   ├── integration/
│       │   │   ├── LeaveApplicationIT.java         # Full slice with Testcontainers
│       │   │   ├── KafkaMessagingIT.java
│       │   │   ├── WorkflowIT.java
│       │   │   └── BatchAccrualIT.java
│       │   └── fixture/
│       │       ├── LeaveApplicationFixture.java    # Builder helpers for test data
│       │       └── LeavePolicyFixture.java
│       └── resources/
│           ├── application-test.yml
│           └── db/migration/                      # Same Flyway scripts run in test DB
```

---

## 3. Required Workflow

The agent **must** follow these steps in order. Do not skip or reorder steps.

### Step 0 — Read All Specifications
- Read every story-level spec file provided in the repository or prompt context.
- Identify all functional requirements, business rules, integration contracts, and non-functional requirements (NFRs).
- Do not begin implementation until all