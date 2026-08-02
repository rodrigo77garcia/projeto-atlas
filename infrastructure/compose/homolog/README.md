# Homologation environment

Copy `environment.example` to a protected file outside version control, replace
every placeholder, then run from the repository root:

```bash
docker compose --env-file infrastructure/compose/homolog/environment.local \
  -f infrastructure/compose/homolog/compose.yml up -d --build
```

Validate with:

```bash
bash scripts/homolog-smoke.sh http://localhost:8080
```

Routine rollback means deploying the prior immutable image/tag and running
`docker compose up -d`; do not remove volumes. A database restore is a separate,
explicit operation and must use a backup verified before migration.

## GitHub deployment

`Homolog Deploy` publishes images tagged with the complete candidate commit SHA
and deploys `compose.runtime.yml`. Configure approval rules for the GitHub
environment `homolog` and provide these environment secrets:

- `HOMOLOG_SSH_HOST`, `HOMOLOG_SSH_PORT`, `HOMOLOG_SSH_USER`
- `HOMOLOG_SSH_PRIVATE_KEY`, `HOMOLOG_SSH_KNOWN_HOSTS`
- `HOMOLOG_DEPLOY_PATH`, `HOMOLOG_ENV_PATH`, `HOMOLOG_BASE_URL`

The environment file stays on the server. Re-running the workflow with a prior
commit/tag deploys immutable images for that candidate and provides application
rollback without deleting PostgreSQL or Redis volumes.
