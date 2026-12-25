#!/usr/bin/env bash
# Deterministic sync of tracked synthetic DMS demo assets into the aya_dms_data Docker volume.
# Usage:
#   ./stacks/db/mysql/seeds/sync_demo_dms_assets.sh [volume_name]
# Defaults to `aya_aya_dms_data` (docker compose project `aya`, volume `aya_dms_data`).
# Copies files safely without removing existing runtime uploads and sets ownership to www-data:www-data.

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ASSETS_DIR="${SCRIPT_DIR}/assets"
VOLUME_NAME="${1:-aya_aya_dms_data}"

if [[ ! -d "${ASSETS_DIR}" ]]; then
  echo "ERROR: assets directory not found: ${ASSETS_DIR}" >&2
  exit 1
fi

if ! command -v docker >/dev/null 2>&1; then
  echo "ERROR: docker CLI not found" >&2
  exit 1
fi

if ! docker volume inspect "${VOLUME_NAME}" >/dev/null 2>&1; then
  echo "ERROR: Docker volume '${VOLUME_NAME}' does not exist." >&2
  echo "Hint: run 'docker volume ls' to check the exact volume name (for example aya_dms_data or aya_aya_dms_data)." >&2
  exit 1
fi

ASSET_COUNT="$(find "${ASSETS_DIR}" -type f | wc -l | tr -d ' ')"
echo "Syncing ${ASSET_COUNT} demo DMS assets from ${ASSETS_DIR} into volume '${VOLUME_NAME}'..."

tar -C "${ASSETS_DIR}" -cf - . | docker run --rm -i \
  -v "${VOLUME_NAME}:/var/lib/aya/dms" \
  alpine:3.20 \
  sh -eu -c '
    tar -xf - -C /var/lib/aya/dms
    chown -R "${AYA_WWW_UID:-82}:${AYA_WWW_GID:-82}" /var/lib/aya/dms
    find /var/lib/aya/dms -type d -exec chmod 750 {} +
    find /var/lib/aya/dms -type f -exec chmod 640 {} +
    ls -la /var/lib/aya/dms/schools/1/docs | head -n 20
  '

echo "Done: ${ASSET_COUNT} demo DMS assets synced to '${VOLUME_NAME}' (owner 33:33 www-data:www-data)."
