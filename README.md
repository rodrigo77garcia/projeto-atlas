# Atlas Platform

[![Backend CI](https://github.com/rodrigo77garcia/projeto-atlas/actions/workflows/backend-ci.yml/badge.svg)](https://github.com/rodrigo77garcia/projeto-atlas/actions/workflows/backend-ci.yml)
![Coverage](https://img.shields.io/badge/coverage-pending-lightgrey)
![Java](https://img.shields.io/badge/java-21-blue)
[![License](https://img.shields.io/badge/license-MIT-green)](LICENSE)

Atlas is an artificial intelligence and financial management platform designed initially for ride-hailing drivers working with services such as Uber, 99, and InDrive. The platform is planned to expand later to other independent professionals.

This repository is the foundation for the Atlas monorepo. This sprint creates only the professional project structure and documentation baseline. No business rules, application code, APIs, database schemas, or infrastructure runtime files are implemented here.

## Project Status

Atlas has completed its technical foundation and Identity module baseline. The current engineering focus is strengthening automation, quality gates, and repository governance before starting the Finance and Driver domains.

## Architecture

Atlas is organized as a monorepo and follows a modular monolith approach for the backend. The Spring Boot API separates platform concerns, domain modules, and shared contracts so that new domains can evolve with clear ownership boundaries.

## Tech Stack

The active backend foundation uses Java 21, Spring Boot 3.5, Maven, Spring Security, PostgreSQL 17, Flyway, OpenAPI, JUnit 5, Mockito, MapStruct, Testcontainers, Docker, and Docker Compose.

## Current Version

Current released milestone: `v0.2.0-identity`.

## Roadmap

- Foundation: completed.
- Identity: completed.
- Engineering quality baseline: in progress.
- Driver domain: planned.
- Finance domain: planned.
- AI service bootstrap: planned.

## Technologies

The repository is prepared for the following technology stack:

- Backend: Java 21, Spring Boot 3.5, Maven, Swagger/OpenAPI, Flyway, JUnit, Mockito, Docker, and PostgreSQL.
- Mobile: Flutter, Android, iOS, and Material 3.
- AI: Python, FastAPI, Pydantic, Poetry, and the OpenAI SDK.
- Infrastructure: Docker, Docker Compose, Nginx, Redis, PostgreSQL, and monitoring tooling.
- Collaboration: GitHub Actions, issue templates, pull request templates, and VS Code workspace support.

## Repository Structure

```text
atlas-platform/
├── backend/
│   └── atlas-api/
├── mobile/
│   └── atlas-app/
├── ai/
│   └── atlas-ai/
├── infrastructure/
│   ├── docker/
│   ├── compose/
│   ├── nginx/
│   └── monitoring/
├── database/
│   ├── migrations/
│   ├── scripts/
│   ├── seed/
│   └── diagrams/
├── docs/
├── scripts/
├── .github/
│   ├── workflows/
│   ├── ISSUE_TEMPLATE/
│   └── PULL_REQUEST_TEMPLATE.md
├── .vscode/
├── .gitignore
├── README.md
├── CONTRIBUTING.md
├── LICENSE
└── CHANGELOG.md
```

## Future Execution

Execution commands will be added in future sprints after each application layer is initialized.

Planned areas:

- Backend API execution through Maven and Docker.
- Mobile app execution through Flutter tooling.
- AI service execution through Poetry and FastAPI.
- Local platform orchestration through Docker Compose.

## Sprint Organization

The project will evolve through focused sprints:

- Sprint 0: Repository structure and engineering baseline.
- Sprint 1: Backend application bootstrap.
- Sprint 2: Mobile application bootstrap.
- Sprint 3: AI service bootstrap.
- Sprint 4: Local infrastructure and database foundation.
- Sprint 5: CI, quality gates, and observability baseline.

Each sprint should keep changes small, reviewed, documented, and aligned with the architecture boundaries defined by this monorepo.
