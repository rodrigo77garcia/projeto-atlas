# Technology Stack

## Introduction

This document officially defines the approved technology stack for the Atlas project.

The technologies listed here have already been approved by the architecture team and are documented as the official technical baseline for future project work.

Any change to this technology stack must be registered through an Architecture Decision Record (ADR), including the technical analysis, justification, and architecture approval.

## Backend

| Category | Technology | Version | Status | Justification |
|---|---|---|---|---|
| Backend | Java | 21 LTS | Approved | Approved runtime platform for backend development. |
| Backend | Spring Boot | 3.5.x | Approved | Approved framework for backend application development. |
| Backend | Spring Security | Not specified | Approved | Approved security framework for backend authentication and authorization concerns. |
| Backend | Spring Data JPA | Not specified | Approved | Approved persistence abstraction for relational data access. |
| Backend | Flyway | Not specified | Approved | Approved tool for database migration management. |
| Backend | Maven | Not specified | Approved | Approved build and dependency management tool for backend services. |
| Backend | OpenAPI / Swagger | Not specified | Approved | Approved standard for API documentation and contract visibility. |
| Backend | JUnit | 5 | Approved | Approved testing framework for backend automated tests. |
| Backend | Mockito | Not specified | Approved | Approved mocking framework for backend unit tests. |
| Backend | MapStruct | Not specified | Approved | Approved mapper tool for structured object mapping. |
| Backend | Lombok | Not specified | Approved | Approved tool for reducing repetitive Java boilerplate where appropriate. |
| Backend | Testcontainers | Not specified | Approved | Approved tool for integration testing with containerized dependencies. |

## Mobile

| Category | Technology | Version | Status | Justification |
|---|---|---|---|---|
| Mobile | Flutter | Stable | Approved | Approved framework for mobile application development. |
| Mobile | Dart | Not specified | Approved | Approved programming language for Flutter development. |
| Mobile | Material 3 | Not specified | Approved | Approved design system for the mobile user interface. |
| Mobile | Riverpod | Not specified | Approved | Approved state management solution for the mobile application. |
| Mobile | GoRouter | Not specified | Approved | Approved routing solution for Flutter navigation. |
| Mobile | Dio | Not specified | Approved | Approved HTTP client for mobile API communication. |
| Mobile | Flutter Secure Storage | Not specified | Approved | Approved secure storage mechanism for sensitive mobile data. |
| Mobile | Hive | Not specified | Approved | Approved local storage solution for mobile data persistence. |

## Artificial Intelligence

| Category | Technology | Version | Status | Justification |
|---|---|---|---|---|
| Artificial Intelligence | Python | 3.13 | Approved | Approved programming language for AI service development. |
| Artificial Intelligence | FastAPI | Not specified | Approved | Approved framework for AI service APIs. |
| Artificial Intelligence | Pydantic | Not specified | Approved | Approved data validation and modeling library for Python services. |
| Artificial Intelligence | Poetry | Not specified | Approved | Approved dependency and packaging tool for Python services. |
| Artificial Intelligence | OpenAI SDK | Not specified | Approved | Approved SDK for OpenAI integration. |
| Artificial Intelligence | Pandas | Not specified | Approved | Approved library for structured data analysis. |
| Artificial Intelligence | NumPy | Not specified | Approved | Approved library for numerical operations. |
| Artificial Intelligence | LangChain | Not specified | Under Evaluation | It will be adopted only when there is a proven need. |

## Database

| Category | Technology | Version | Status | Justification |
|---|---|---|---|---|
| Database | PostgreSQL | 17 | Approved | Approved relational database for Atlas data persistence. |

## Infrastructure

| Category | Technology | Version | Status | Justification |
|---|---|---|---|---|
| Infrastructure | Docker | Not specified | Approved | Approved containerization technology. |
| Infrastructure | Docker Compose | Not specified | Approved | Approved tool for local multi-container orchestration. |
| Infrastructure | Nginx | Not specified | Approved | Approved web server and reverse proxy technology. |

## Observability

| Category | Technology | Version | Status | Justification |
|---|---|---|---|---|
| Observability | Spring Boot Actuator | Not specified | Approved | Approved tool for backend operational and health endpoints. |
| Observability | Prometheus | Not specified | Approved | Approved metrics collection technology. |
| Observability | Grafana | Not specified | Approved | Approved metrics visualization technology. |

## Version Control

| Category | Technology | Version | Status | Justification |
|---|---|---|---|---|
| Version Control | Git | Not specified | Approved | Approved distributed version control system. |
| Version Control | GitHub | Not specified | Approved | Approved platform for source code hosting and collaboration. |

## Development Environment

| Category | Technology | Version | Status | Justification |
|---|---|---|---|---|
| Development Environment | VS Code | Not specified | Approved | Approved development editor. |
| Development Environment | Docker Desktop | Not specified | Approved | Approved local Docker runtime environment. |
| Development Environment | Postman | Not specified | Approved | Approved tool for API exploration and validation. |

## Approved Technologies

| Category | Technology | Version | Status |
|---|---|---|---|
| Backend | Java | 21 LTS | Approved |
| Backend | Spring Boot | 3.5.x | Approved |
| Backend | Spring Security | Not specified | Approved |
| Backend | Spring Data JPA | Not specified | Approved |
| Backend | Flyway | Not specified | Approved |
| Backend | Maven | Not specified | Approved |
| Backend | OpenAPI / Swagger | Not specified | Approved |
| Backend | JUnit | 5 | Approved |
| Backend | Mockito | Not specified | Approved |
| Backend | MapStruct | Not specified | Approved |
| Backend | Lombok | Not specified | Approved |
| Backend | Testcontainers | Not specified | Approved |
| Mobile | Flutter | Stable | Approved |
| Mobile | Dart | Not specified | Approved |
| Mobile | Material 3 | Not specified | Approved |
| Mobile | Riverpod | Not specified | Approved |
| Mobile | GoRouter | Not specified | Approved |
| Mobile | Dio | Not specified | Approved |
| Mobile | Flutter Secure Storage | Not specified | Approved |
| Mobile | Hive | Not specified | Approved |
| Artificial Intelligence | Python | 3.13 | Approved |
| Artificial Intelligence | FastAPI | Not specified | Approved |
| Artificial Intelligence | Pydantic | Not specified | Approved |
| Artificial Intelligence | Poetry | Not specified | Approved |
| Artificial Intelligence | OpenAI SDK | Not specified | Approved |
| Artificial Intelligence | Pandas | Not specified | Approved |
| Artificial Intelligence | NumPy | Not specified | Approved |
| Database | PostgreSQL | 17 | Approved |
| Infrastructure | Docker | Not specified | Approved |
| Infrastructure | Docker Compose | Not specified | Approved |
| Infrastructure | Nginx | Not specified | Approved |
| Observability | Spring Boot Actuator | Not specified | Approved |
| Observability | Prometheus | Not specified | Approved |
| Observability | Grafana | Not specified | Approved |
| Version Control | Git | Not specified | Approved |
| Version Control | GitHub | Not specified | Approved |
| Development Environment | VS Code | Not specified | Approved |
| Development Environment | Docker Desktop | Not specified | Approved |
| Development Environment | Postman | Not specified | Approved |

## Technologies Under Evaluation

| Technology | Status |
|---|---|
| LangChain | Under Evaluation |

## Technology Governance

No new technology may be adopted in the Atlas project without:

- technical analysis;
- justification;
- architecture approval;
- creation of an ADR.

Technology decisions must remain documented, traceable, and aligned with the official project architecture governance process.
