# Project Structure

## 1. Purpose

This document defines the official organizational structure of the Atlas project.

Its purpose is to establish how the repository is organized, how documentation is structured, how work is planned and executed, and how collaboration should happen across development activities.

This document does not define the software architecture, internal application design, domain model, infrastructure topology, or implementation details. Those topics must be addressed in the appropriate architecture, ADR, API, database, sprint, or implementation documents.

## 2. Repository Organization

Atlas is organized as a monorepo. The repository is structured to keep major project areas separated by responsibility while preserving a single source of truth for documentation, planning, and delivery.

The main repository directories are:

| Directory | Purpose |
|---|---|
| `backend` | Stores backend application assets and future backend services. |
| `mobile` | Stores mobile application assets and future mobile app code. |
| `ai` | Stores artificial intelligence service assets and AI-related project components. |
| `infrastructure` | Stores infrastructure-related assets, operational configuration, and environment support files. |
| `database` | Stores database-related assets, migration planning, scripts, seed data, and diagrams. |
| `docs` | Stores official project documentation, decisions, prompts, sprint records, and AI collaboration context. |
| `scripts` | Stores project automation scripts and support utilities. |
| `design` | Stores design assets, product experience references, and related design documentation. |
| `tests` | Stores cross-project test assets and test support materials when they are not owned by a specific application area. |

Each directory should remain aligned with its responsibility. Files should be placed where they can be understood, reviewed, and maintained by future contributors.

## 3. Documentation Organization

Project documentation is organized by purpose. Each documentation area exists to make context, decisions, planning, and delivery traceable.

| Area | Purpose |
|---|---|
| Context | Stores foundational project context, principles, governance, and shared definitions. |
| Product | Stores product vision, requirements, personas, discovery material, and product scope documents. |
| Architecture | Stores architecture principles, system views, boundaries, and architecture planning material. |
| ADR | Stores Architecture Decision Records for significant technical decisions. |
| Prompts | Stores approved prompts, prompt templates, and AI-assisted workflow materials. |
| Sprints | Stores sprint planning, sprint scope, sprint execution records, and sprint review material. |
| API | Stores API documentation, API planning, and interface-related materials. |
| Database | Stores database documentation, data planning, schema governance, and migration-related references. |
| Roadmap | Stores roadmap planning, delivery themes, and future project direction. |
| Meetings | Stores relevant meeting notes, alignment records, and discussion summaries. |
| Decisions | Stores non-architecture decisions and operational decision records. |
| AI Context | Stores guidance and context for AI-assisted work on the project. |

Documentation should be updated when project context changes. Documentation that affects implementation, planning, or decision-making should be reviewed before it becomes an operational reference.

## 4. Epic Organization

Atlas development will be organized into Epics.

An Epic represents a significant product, platform, architecture, or operational objective. Epics provide a high-level container for related work and help maintain alignment between strategy, planning, documentation, and delivery.

Each Epic should have a clear objective, expected outcome, scope boundaries, and relationship to approved project documentation.

## 5. Sprint Organization

Each Epic will be divided into Sprints.

A Sprint is a focused delivery cycle with a controlled scope, clear objective, defined acceptance criteria, and reviewable output. Sprints should be small enough to support disciplined planning, implementation, validation, and review.

Sprint scope should remain aligned with the parent Epic and with the approved documentation that defines the work.

## 6. Task Organization

Each Sprint will be composed of smaller Tasks.

Tasks should be specific, traceable, and reviewable. A Task should represent a concrete unit of work that contributes to the Sprint objective.

Tasks may cover documentation, planning, architecture review, implementation, testing, validation, review preparation, or operational follow-up. Task completion should be verifiable through documentation, review, tests, or another appropriate validation mechanism.

## 7. Prompt Workflow

Atlas uses a structured prompt workflow to keep AI-assisted work aligned with approved context and delivery governance.

The official workflow is:

```text
Idea
-> Documentation
-> Architecture Review
-> Prompt
-> Codex Plan
-> Review
-> Implementation
-> Tests
-> Review
-> Commit
```

The workflow ensures that implementation does not start before the work is documented, reviewed, and planned. It also ensures that AI-assisted contributions remain traceable and constrained by the approved project scope.

## 8. Code Review Process

Every implementation must pass through review before it is considered complete.

The review process should verify that the work matches the approved scope, follows project documentation, respects repository organization, and does not introduce undocumented behavior or unnecessary complexity.

Review should also consider test coverage, maintainability, security implications, operational impact, and alignment with relevant decisions or sprint requirements.

## 9. Git Workflow

Atlas uses a branch-based Git workflow to separate stable code, active development, feature work, fixes, release preparation, and urgent production corrections.

The official branch strategy is:

| Branch | Purpose |
|---|---|
| `main` | Stable branch representing production-ready or officially released work. |
| `develop` | Integration branch for approved development work before release preparation. |
| `feature/*` | Branches for new product, platform, documentation, or technical capabilities. |
| `bugfix/*` | Branches for non-urgent corrections identified during development or review. |
| `release/*` | Branches for release stabilization, final validation, and release preparation. |
| `hotfix/*` | Branches for urgent corrections that must be applied to stable released work. |

Atlas uses Conventional Commits to keep commit history clear, searchable, and compatible with future automation. Commit messages should describe the nature and scope of the change in a consistent format.

## 10. AI Collaboration

Atlas supports AI-assisted collaboration while preserving human responsibility for decisions, review, and approval.

The main collaboration roles are:

| Role | Responsibility |
|---|---|
| ChatGPT | Supports discovery, documentation drafting, analysis, planning, review preparation, and clarification of project context. |
| Codex | Supports repository-aware work, file changes, implementation assistance, validation, review support, and documentation updates within approved scope. |
| Developer | Owns project decisions, reviews AI-assisted work, approves changes, validates outcomes, and remains accountable for delivered work. |

AI outputs must be treated as contributions that require review. AI must not introduce undocumented requirements, unapproved technologies, hidden assumptions, or implementation outside the approved scope.

## 11. Definition of Ready

A Sprint is ready to begin when the following conditions are met:

- the Sprint objective is clearly defined;
- the Sprint scope is documented;
- the parent Epic or delivery context is understood;
- required product, architecture, or operational references are available;
- acceptance criteria are defined;
- major dependencies, risks, and exclusions are identified;
- required architecture review has been completed when applicable;
- the implementation prompt or execution plan is available when AI-assisted work is expected;
- there is no known blocking ambiguity that prevents responsible execution.

Work that lacks sufficient context, approved scope, or reviewable acceptance criteria should not enter implementation.

## 12. Definition of Done

A Sprint is considered done when the approved scope has been completed and validated.

At minimum, the following conditions must be satisfied when applicable:

- the delivered work matches the approved Sprint scope;
- required documentation has been created or updated;
- relevant architecture or operational impacts have been reviewed;
- required decisions have been documented;
- implementation changes have passed review;
- tests or validation steps have been executed;
- critical defects or unresolved blockers are not known to remain;
- AI-assisted work has been reviewed by a responsible human;
- the final state is ready for commit or has already been committed according to the project workflow.

Partial work, undocumented behavior, unreviewed implementation, or unresolved critical issues should not be considered done.
