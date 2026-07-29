# Architecture

Atlas is a monorepo with a Spring Boot modular monolith, a Flutter client and a
separately deployable AI service foundation. Backend domains own their entities,
repositories, use cases and HTTP adapters. Cross-domain effects use application
events: Driver publishes completed ride, fuel and maintenance facts; Finance
creates idempotent technical transactions.

Flutter mirrors feature boundaries with data, domain and presentation layers.
Dio handles transport and session recovery, Riverpod owns state, and GoRouter
provides protected deep links in a responsive persistent shell.

PostgreSQL is the system of record and Flyway owns schema evolution. Tenant
ownership comes from authentication, and refresh tokens are stored only as
SHA-256 hashes. See `docs/PROJECT_ROADMAP.md` for release gates.
