#!/usr/bin/env bash
set -euo pipefail

base_url="${1:-http://localhost:8080}"
max_attempts="${HOMOLOG_MAX_ATTEMPTS:-30}"

for ((attempt=1; attempt<=max_attempts; attempt++)); do
  if curl --fail --silent --show-error "${base_url}/health" >/dev/null && \
     curl --fail --silent --show-error "${base_url}/actuator/health" | grep -q '"status":"UP"'; then
    echo "Homologation smoke passed at ${base_url}."
    exit 0
  fi
  sleep 2
done

echo "Homologation smoke failed after ${max_attempts} attempts." >&2
exit 1
