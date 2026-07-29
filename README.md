# Atlas Platform

[![Backend CI](https://github.com/rodrigo77garcia/projeto-atlas/actions/workflows/backend-ci.yml/badge.svg)](https://github.com/rodrigo77garcia/projeto-atlas/actions/workflows/backend-ci.yml)
![Coverage](https://img.shields.io/badge/coverage-pending-lightgrey)
![Java](https://img.shields.io/badge/java-21-blue)
[![License](https://img.shields.io/badge/license-MIT-green)](LICENSE)

Atlas is an artificial intelligence and financial management platform designed initially for ride-hailing drivers working with services such as Uber, 99, and InDrive. The platform is planned to expand later to other independent professionals.

This repository contains the working Atlas monorepo: a Spring Boot API, Flutter
client, PostgreSQL/Flyway persistence, infrastructure assets and an AI service
foundation.

## Project Status

Atlas is in release-candidate hardening. Identity, Finance, Driver, dashboard,
session recovery and cross-domain financial automation are implemented.

## Architecture

Atlas is organized as a monorepo and follows a modular monolith approach for the backend. The Spring Boot API separates platform concerns, domain modules, and shared contracts so that new domains can evolve with clear ownership boundaries.

## Tech Stack

The active backend foundation uses Java 21, Spring Boot 3.5, Maven, Spring Security, PostgreSQL 17, Flyway, OpenAPI, JUnit 5, Mockito, MapStruct, Testcontainers, Docker, and Docker Compose.

## Current Version

Current target: `v1.0.0-rc` (no tag is created by this work).

## Roadmap

- Foundation and Identity: completed.
- Finance and Driver MVP: completed.
- Release validation and integration-test environment: in progress.
- AI product capabilities: future scope.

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

## Validation

Use `mvn clean verify` in `backend/atlas-api` with PostgreSQL/Docker available.
Use `flutter analyze`, `flutter test`, and `flutter build web` in
`mobile/atlas-app`. See [the RC roadmap](docs/PROJECT_ROADMAP.md) for the live
release checklist.

## Sprint Organization

The project will evolve through focused sprints:

- Sprint 0: Repository structure and engineering baseline.
- Sprint 1: Backend application bootstrap.
- Sprint 2: Mobile application bootstrap.
- Sprint 3: AI service bootstrap.
- Sprint 4: Local infrastructure and database foundation.
- Sprint 5: CI, quality gates, and observability baseline.

Each sprint should keep changes small, reviewed, documented, and aligned with the architecture boundaries defined by this monorepo.
