# Infrastructure

This directory contains infrastructure assets for Atlas.

It is organized for local development infrastructure and future operational assets.

## Local Development Environment

The local environment is managed with Docker Compose from the repository root.

The current local infrastructure includes:

| Service | Purpose |
| --- | --- |
| PostgreSQL | Relational database for local development. |
| Redis | Cache service for local development. |

Application services, backend runtime, mobile runtime, AI runtime, Nginx, and business features are outside the scope of this local infrastructure baseline.

## Environment Variables

Create a local `.env` file from `.env.example` before starting the environment.

| Variable | Purpose |
| --- | --- |
| `ATLAS_POSTGRES_DB` | PostgreSQL database name. |
| `ATLAS_POSTGRES_USER` | PostgreSQL database user. |
| `ATLAS_POSTGRES_PASSWORD` | PostgreSQL database password. |
| `ATLAS_POSTGRES_PORT` | Host port mapped to PostgreSQL port `5432`. |
| `ATLAS_REDIS_PORT` | Host port mapped to Redis port `6379`. |

## Start

```bash
docker compose --env-file .env up -d
```

For validation without creating a local `.env` file:

```bash
docker compose --env-file .env.example up -d
```

## Stop

```bash
docker compose down
```

## Remove Volumes

```bash
docker compose down -v
```

This removes the named volumes used by PostgreSQL and Redis.

## View Logs

```bash
docker compose logs -f
```

To view logs for a specific service:

```bash
docker compose logs -f postgres
docker compose logs -f redis
```

## Validate Configuration

```bash
docker compose --env-file .env.example config
```

## Architecture

The local infrastructure uses a dedicated Docker network named `atlas-network`.

PostgreSQL persists data in the `atlas_postgres_data` named volume.

Redis persists data in the `atlas_redis_data` named volume using append-only file persistence.
