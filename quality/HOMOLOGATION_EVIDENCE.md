# Homologation evidence

## Local implementation cycle

Date: 2026-08-02

| Check | Result | Notes |
| --- | --- | --- |
| Compose interpolation and schema | Passed | `docker compose ... config` returned the complete four-service model. |
| Git whitespace validation | Passed | `git diff --check` returned no errors. |
| Clean-image stack build | Passed after retry | API and Flutter web images built; all four services reached healthy/running state. |
| Maven verification | Passed | 134 tests passed; JAR packaged by `mvn --batch-mode clean verify`. |
| Flutter static analysis | Passed | `flutter analyze` returned no issues. |
| Flutter tests | Passed | 55 tests passed with 47.1% line coverage (1231/2615) using deterministic single-worker execution. |
| Flutter web release | Passed | Release output generated at `build/web`; Wasm dry run also succeeded. |
| PostgreSQL/Flyway runtime | Passed | PostgreSQL 17.10; 16 migrations validated, zero failed, schema current at version 15. |
| Public proxy health | Passed | Web `/health` and proxied API `/actuator/health` returned healthy responses. |
| Authentication proxy smoke | Passed | Register, login, `/me`, refresh and logout passed through Nginx; synthetic user removed. |
| Startup log review | Passed | Homolog profile active, API runs as `atlas`; no credential/token exposure or startup exception observed. |
| Docker build context | Passed | Flutter context reduced from about 95 MB to 11.11 kB; release image rebuilt successfully. |
| Workflow syntax | Passed | Backend, mobile and homolog deployment YAML parsed with SnakeYAML 2.4. |
| Runtime deployment model | Passed locally | Runtime Compose validates with immutable image coordinates; remote run awaits protected environment secrets/approval. |

Local automated gates are complete. GitHub Actions run links and the remaining
manual business/rollback items must still be attached before promotion approval.

## Required command set for the next loop

```bash
cd backend/atlas-api && mvn --batch-mode clean verify
cd ../../mobile/atlas-app && flutter analyze && flutter test --coverage --concurrency=1
flutter build web --release --dart-define=ATLAS_API_BASE_URL=/
cd ../..
docker compose --env-file infrastructure/compose/homolog/environment.local \
  -f infrastructure/compose/homolog/compose.yml up -d --build
bash scripts/homolog-smoke.sh http://localhost:8080
```
