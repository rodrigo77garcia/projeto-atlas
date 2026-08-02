# Compose

SPR-001B uses the root `docker-compose.yml` as the local entry point.

The release-candidate environment is defined in `homolog/compose.yml`. It builds
the web and API artifacts, keeps data services private and exposes a single web
port for homologation.
