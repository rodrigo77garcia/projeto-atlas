# Free Cloud Homologation

Atlas homologation uses three independently managed free services:

- Render: Spring Boot API from `backend/atlas-api/Dockerfile`.
- Neon: persistent PostgreSQL database.
- Cloudflare Pages: Flutter Web static files.

Redis is intentionally omitted because the application does not currently use it.

## 1. Neon

Create a PostgreSQL project and copy its connection parameters. Prefer the pooled
connection string and require TLS. Convert the URL to JDBC form if Neon displays a
regular PostgreSQL URL.

Example only:

```text
postgresql://USER:PASSWORD@HOST/DATABASE?sslmode=require
jdbc:postgresql://HOST/DATABASE?sslmode=require
```

Keep the actual credentials only in Render secrets.

## 2. Render

Create a Blueprint from the GitHub repository. The root `render.yaml` creates a
free Docker Web Service named `atlas-api-homolog` with the correct build context,
health check and non-secret environment settings.

During initial Blueprint creation, provide these secret environment variables:

| Variable | Value |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `ATLAS_DB_URL` | Neon JDBC URL |
| `ATLAS_POSTGRES_USER` | Neon database user |
| `ATLAS_POSTGRES_PASSWORD` | Neon database password |
| `ATLAS_DB_POOL_SIZE` | `4` |
| `ATLAS_DB_MIN_IDLE` | `0` |
| `ATLAS_JWT_ISSUER` | `atlas-homolog` |
| `ATLAS_JWT_AUDIENCE` | `atlas-web` |
| `ATLAS_JWT_EXPIRATION` | `15m` |
| `ATLAS_JWT_SECRET` | generated automatically by Render |
| `ATLAS_CORS_ALLOWED_ORIGIN_PATTERNS` | configured as `https://atlas-app-9z9.pages.dev` |

Render supplies `PORT` automatically.

After deployment, verify:

```text
https://atlas-api-homolog.onrender.com/actuator/health
https://atlas-api-homolog.onrender.com/swagger-ui.html
```

Flyway applies the schema migrations automatically when the API starts.

## 3. Cloudflare Pages

Create a Pages project named `atlas-app`. In the GitHub repository settings, add:

- Secret `CLOUDFLARE_API_TOKEN`: token allowed to edit Cloudflare Pages.
- Secret `CLOUDFLARE_ACCOUNT_ID`: Cloudflare account identifier.

Run the `Cloudflare Pages Deploy` workflow manually and provide the public Render
URL without a trailing slash. The workflow compiles Flutter with that API URL and
deploys `build/web`.

After Cloudflare provides the final `pages.dev` domain, update
`ATLAS_CORS_ALLOWED_ORIGIN_PATTERNS` in Render to the exact HTTPS origin, for
example:

```text
https://atlas-app-9z9.pages.dev
```

Redeploy or restart the API and then test registration, login, refresh, logout,
Finance, Driver, Dashboard and Profile through the public web URL.

## Operational limits

- Render Free scales the API to zero after 15 minutes of inactivity, so the first
  request can take approximately one minute.
- Neon Free scales database compute to zero but preserves stored data.
- Do not store uploads or other persistent files in the Render container.
- Export a periodic logical backup with `pg_dump` while homologation data matters.
