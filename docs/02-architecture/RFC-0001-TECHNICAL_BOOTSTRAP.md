# RFC-0001 - Technical Bootstrap

## 1. Objective of the Sprint

Sprint 1 aims to define the technical bootstrap plan for the Atlas platform.

The objective is to prepare the project for controlled implementation in future sprints by documenting the expected technical foundation, delivery boundaries, dependencies, risks, acceptance criteria, rollback strategy, and next steps.

This sprint is planning-only. It must not generate application code, runtime projects, Docker assets, Flutter projects, Spring Boot projects, database schemas, APIs, or business rules.

The technical bootstrap must support the product direction defined for Atlas as a Financial Decision Support System. The foundation should enable future implementation of backend, mobile, AI, database, infrastructure, and observability capabilities without compromising simplicity, maintainability, or traceability.

## 2. Scope

The scope of Sprint 1 is limited to technical planning for the initial platform bootstrap.

### In Scope

- Define the purpose of the technical bootstrap.
- Define the expected monorepo areas involved in future implementation.
- Identify initial technical boundaries between backend, mobile, AI, database, infrastructure, documentation, and automation.
- Identify dependencies that must be resolved before implementation begins.
- Identify risks that may affect the bootstrap or future delivery.
- Define acceptance criteria for approving the bootstrap plan.
- Define a rollback strategy for decisions made during planning.
- Define next steps for future implementation sprints.

### Out of Scope

- Creating backend application code.
- Creating a Spring Boot project.
- Creating a Flutter project.
- Creating an AI service project.
- Creating Docker or Docker Compose files.
- Creating database migrations or schemas.
- Implementing authentication.
- Implementing APIs.
- Implementing business rules.
- Implementing AI recommendations.
- Creating CI pipelines.
- Installing dependencies.
- Running code generation tools.

This scope protects the project from premature implementation and keeps the sprint aligned with the documentation-first workflow.

## 3. Deliverables

Sprint 1 should produce planning artifacts that enable future technical work to begin responsibly.

| Deliverable | Description |
|---|---|
| Technical Bootstrap RFC | This document, defining the technical bootstrap plan and constraints. |
| Bootstrap scope definition | Clear separation between planning, future setup, and implementation work. |
| Proposed technical boundaries | Initial separation of responsibility across backend, mobile, AI, database, infrastructure, docs, and scripts. |
| Monorepo structure alignment | Confirmation that future implementation should follow the approved project structure. |
| Dependency list | Identification of documentation, decisions, tooling, and approvals required before implementation. |
| Risk list | Documented technical and organizational risks affecting the bootstrap. |
| Acceptance criteria | Conditions required for Sprint 1 planning to be considered complete. |
| Rollback strategy | Guidance for reversing or revisiting planning decisions before implementation. |
| Next-step sequence | Recommended order for future technical bootstrap execution. |

The RFC does not approve implementation by itself. It prepares the work that future sprints may execute after review and approval.

## 4. Proposed Architecture

The proposed architecture for the bootstrap phase is a modular monorepo foundation with clear separation between major system areas.

At this stage, the architecture should remain high-level. The goal is to define boundaries and responsibilities, not implementation details.

| Area | Proposed Responsibility |
|---|---|
| Backend | Future core application capabilities, authentication support, business workflows, API exposure, and coordination with database and AI services. |
| Mobile | Future user-facing application experience for ride-hailing drivers and later independent professionals. |
| AI | Future decision-support capabilities, AI-assisted recommendations, financial explanations, and intelligence workflows. |
| Database | Future schema evolution, migration governance, persistence planning, and data integrity support. |
| Infrastructure | Future local and operational environment support, container orchestration, reverse proxy planning, and observability enablement. |
| Documentation | Official project context, architecture planning, decisions, prompts, sprint records, and AI collaboration guidance. |
| Scripts | Future automation support for local development, validation, maintenance, and delivery workflows. |

The architecture must respect the following principles:

- product and business rules must be documented before implementation;
- domain concepts must remain explicit and reviewable;
- backend, mobile, AI, database, and infrastructure concerns must remain separated;
- AI capabilities must have clear product boundaries and evaluation criteria;
- technical decisions with long-term impact must be captured through ADRs;
- implementation must remain incremental and aligned with approved sprint scope.

## 5. Monorepo Structure

The technical bootstrap should follow the approved monorepo organization.

| Directory | Bootstrap Role |
|---|---|
| `backend` | Future location for backend service bootstrap and application code. |
| `mobile` | Future location for mobile application bootstrap and client code. |
| `ai` | Future location for AI service bootstrap and intelligence-related code. |
| `infrastructure` | Future location for Docker, Nginx, local environment, and observability support files. |
| `database` | Future location for migrations, database scripts, seed data, and data diagrams. |
| `docs` | Current and future location for official documentation, RFCs, ADRs, sprint planning, and governance. |
| `scripts` | Future location for automation and project utility scripts. |
| `design` | Future location for product design assets and user experience references. |
| `tests` | Future location for cross-project test assets that are not owned by a specific application area. |

Sprint 1 does not require creating or changing these directories unless a separate approved task explicitly authorizes repository structure changes.

## 6. Dependencies

The bootstrap plan depends on approved context, pending decisions, and future implementation readiness.

### Documentation Dependencies

- DOC-001 - Atlas Manifest.
- PRD-001 - Product Vision.
- PRD-002 - MVP Definition.
- DOC-002 - Project Principles.
- DOC-003 - Technology Stack.
- DOC-004 - Project Structure.
- Architecture Principles.
- System Overview.

The physical file for DOC-002 was not located during planning. This should be resolved before implementation work begins.

### Decision Dependencies

The following decisions may require ADRs before implementation:

- backend application structure and module boundaries;
- authentication strategy;
- database migration governance;
- AI service boundary and integration strategy;
- local development environment strategy;
- observability baseline;
- configuration and secret management approach;
- test strategy across backend, mobile, AI, and integration layers.

### Tooling Dependencies

Future implementation will depend on the approved technology stack, including:

- Java 21 LTS;
- Spring Boot 3.5.x;
- Maven;
- Flutter Stable;
- Dart;
- Python 3.13;
- FastAPI;
- Poetry;
- PostgreSQL 17;
- Docker;
- Docker Compose;
- Nginx;
- Spring Boot Actuator;
- Prometheus;
- Grafana;
- Git;
- GitHub;
- VS Code;
- Docker Desktop;
- Postman.

LangChain remains under evaluation and must not be treated as an approved implementation dependency until there is a documented and approved need.

## 7. Risks

| Risk | Impact | Mitigation |
|---|---|---|
| DOC-002 is listed as approved but no physical file was found | Implementation may proceed without a referenced governance document | Locate or create the official document before technical execution begins. |
| Bootstrap may become implementation | The sprint may violate the documentation-first workflow | Keep Sprint 1 limited to RFC approval and planning artifacts. |
| Multiple project areas may start at once | Backend, mobile, AI, and infrastructure may diverge before contracts are clear | Sequence future implementation and require explicit sprint scopes. |
| Business rules may be introduced too early | Product behavior may become undocumented or hard to review | Keep all business logic out of bootstrap work. |
| AI capabilities may be planned without boundaries | Recommendations may create trust, compliance, or product-risk issues | Require explicit AI boundaries, evaluation criteria, and product review before implementation. |
| Technical choices may be hidden inside implementation | Long-term architecture decisions may lack traceability | Use ADRs for meaningful technical decisions. |
| Monorepo structure may become inconsistent | Future contributors may struggle to locate ownership and responsibility | Follow DOC-004 and keep directory responsibilities explicit. |
| MVP complexity may leak into foundation work | Bootstrap may become too broad and slow future delivery | Keep the first implementation foundation thin, incremental, and focused. |
| Tooling may be unavailable or version-inconsistent | Future setup may fail or become non-reproducible | Verify tooling before implementation and document local prerequisites. |

## 8. Acceptance Criteria

Sprint 1 planning can be accepted when the following criteria are met:

- RFC-0001 is created and reviewed.
- The sprint objective is clearly documented.
- Scope and exclusions are explicit.
- Deliverables are defined.
- Proposed architecture boundaries are documented at a high level.
- Monorepo structure expectations are aligned with DOC-004.
- Dependencies are identified.
- Risks and mitigations are documented.
- Rollback strategy is documented.
- Next steps are documented.
- No code, runtime project, Docker asset, Flutter project, Spring Boot project, database schema, API, or business rule is created as part of this RFC.
- Any long-term technical decision that exceeds this RFC is identified as a future ADR candidate.

## 9. Rollback Strategy

Because Sprint 1 is planning-only, rollback should focus on documentation and decision control.

If the RFC is found to be incorrect, incomplete, or misaligned:

- mark the RFC as requiring revision;
- document the reason for revision;
- update the RFC through review;
- create or update ADRs if the issue involves a long-term technical decision;
- avoid starting implementation until the revised plan is approved.

If future implementation work starts from an incorrect interpretation of this RFC:

- stop the related implementation task;
- compare the work against the approved RFC and sprint scope;
- revert only the implementation work that falls outside approved scope;
- update planning documents or ADRs before resuming.

No runtime rollback is required for this RFC because it does not introduce executable system changes.

## 10. Next Steps

After RFC-0001 is reviewed and approved, the recommended next steps are:

1. Locate or create the official DOC-002 - Project Principles document.
2. Identify which bootstrap decisions require ADRs before implementation.
3. Create ADRs for high-impact technical decisions.
4. Define the Sprint 1 execution prompt for the first approved bootstrap task.
5. Sequence implementation into small controlled scopes:
   - backend bootstrap;
   - mobile bootstrap;
   - AI service bootstrap;
   - database baseline;
   - infrastructure baseline;
   - CI and quality baseline.
6. Validate local tooling prerequisites before generating any project.
7. Begin implementation only after documentation, ADRs, scope, and acceptance criteria are approved.

The next implementation sprint should produce the smallest useful technical foundation without introducing MVP business behavior before the relevant product and architecture documents are ready.
