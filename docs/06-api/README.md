# API

The REST API is exposed under `/api/v1` and documented at runtime by
OpenAPI/Swagger. Authentication uses bearer access tokens plus opaque rotating
refresh tokens. Ownership is derived from the authenticated principal; clients
never submit a user UUID.

Main resources are `/auth`, `/finance/categories`, `/finance/transactions`,
`/finance/accounts`, `/driver/profile`, `/driver/vehicles`,
`/driver/platforms`, `/driver/rides`, `/driver/fuel` and
`/driver/maintenance`. Errors use the shared structured error contract.

The generated OpenAPI document is the authoritative endpoint schema.
