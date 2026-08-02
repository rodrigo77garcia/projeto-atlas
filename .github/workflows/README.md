# Workflows

- `backend-ci.yml` runs Maven verification, boots the packaged API on PostgreSQL
  17, verifies Flyway history and publishes the JAR/runtime log.
- `mobile-ci.yml` runs Flutter analysis, tests with coverage, a release web build
  and publishes the resulting evidence.
- `homolog-deploy.yml` manually builds immutable candidate images, publishes them
  to GHCR and deploys them through the protected `homolog` environment.

Both workflows run for relevant pull-request/push paths and can be started
manually for release-candidate evidence.
