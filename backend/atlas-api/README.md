# Atlas API

Spring Boot 3.5 modular-monolith API for Atlas, built with Java 21,
PostgreSQL, Flyway, Spring Security/JWT, OpenAPI, JUnit 5, Mockito and
Testcontainers.

Implemented modules:

- Identity: registration, login, current user, profile update, rotating refresh
  tokens and logout revocation.
- Finance: categories, transactions, analytics and financial accounts.
- Driver: profile, vehicles, platforms, rides, fuel and maintenance.
- Integration: completed rides create income; fuel and maintenance create
  idempotent expenses through application events.

## Run and verify

Start PostgreSQL with the repository Compose environment, then run:

```bash
cd backend/atlas-api
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Swagger UI is available at `/swagger-ui.html`. Run all gates with
`mvn clean verify`; the automated suite uses an isolated H2 database in
PostgreSQL compatibility mode. Flyway migrations and production database
behavior should additionally be exercised against PostgreSQL in CI.
