# Atlas Homologation Specification

Status: proposed for the `v1.0.0-rc.1` homologation cycle.

## Objective

Provide a reproducible, isolated environment in which the release candidate can be
validated against PostgreSQL 17 before promotion to `v1.0.0`.

## Executable requirements

| ID | Requirement | Acceptance evidence |
| --- | --- | --- |
| HOM-001 | Web, API, PostgreSQL and Redis start from one Compose project. | `docker compose ... up -d --build` succeeds. |
| HOM-002 | Database credentials and JWT secret are never embedded in versioned runtime configuration. | Compose rejects absent required variables; only an example environment file is committed. |
| HOM-003 | API startup applies every Flyway migration to PostgreSQL 17. | API becomes healthy and `flyway_schema_history` contains only successful entries. |
| HOM-004 | The web application and API are exposed through one origin. | `/health` and `/actuator/health` return HTTP 200 through Nginx. |
| HOM-005 | Backend CI executes the complete Maven verification and boots the packaged artifact against PostgreSQL 17. | Green backend workflow and uploaded JAR. |
| HOM-006 | Mobile CI performs static analysis, tests with coverage and a release web build. | Green mobile workflow and uploaded coverage/web artifacts. |
| HOM-007 | Promotion is manual and requires recorded functional, migration, security and rollback evidence. | Homologation checklist signed without open blockers. |
| HOM-008 | Deployment uses immutable commit-tagged images and a protected manual environment. | Workflow YAML and runtime Compose validate; a successful remote run is required before homologation approval. |

## Security and operational constraints

- The JWT secret must contain at least 32 characters and be unique per environment.
- PostgreSQL and Redis are internal services; only Nginx is published by default.
- The API runs with the `homolog` Spring profile and Hibernate schema validation.
- Containers use healthchecks and restart policies; the web proxy exposes no Swagger-specific route beyond the API behavior.
- Persistent volumes are not removed during routine restart or rollback.
- Promotion to `v1.0.0` is forbidden while a critical/high defect or failed acceptance item remains.

## Validation loop

1. Specify the requirement and its observable evidence.
2. Build the same artifacts used by the environment.
3. Start the stack and wait for health, never for an arbitrary fixed delay.
4. Run automated health/migration checks and the manual business checklist.
5. Record evidence, correct failures and restart the loop from the affected requirement.

## Definition of done

All HOM requirements pass on the release-candidate commit, the checklist in
`quality/HOMOLOGATION_CHECKLIST.md` is completed, rollback is rehearsed, and the
release owner explicitly approves promotion. This specification does not itself
authorize creating the final `v1.0.0` tag.
