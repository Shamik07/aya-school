#!/usr/bin/env bash
set -euo pipefail

# Symmetric restore for bundles created by ./export-school.sh.
# Usage: ./restore-school.sh /path/to/aya-export-YYYYMMDD-HHMMSS.tar.gz --yes

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=_common.sh
source "${SCRIPT_DIR}/_common.sh"

ARCHIVE="${1:-}"
CONFIRM="${2:-}"

if [[ -z "${ARCHIVE}" || ! -f "${ARCHIVE}" ]]; then
  echo "Usage: $0 <aya-export-*.tar.gz> --yes" >&2
  exit 2
fi
if [[ "${CONFIRM}" != "--yes" ]]; then
  echo "[restore] ABORTED: restoring overwrites database and DMS files. Re-run with --yes to confirm." >&2
  exit 2
fi

# Resolve relative archive path before changing directories or running Compose commands.
ARCHIVE="$(cd "$(dirname "${ARCHIVE}")" && pwd)/$(basename "${ARCHIVE}")"

COMPOSE_SPEC="$(effective_compose_spec)"
AYA_DB_HOST_VAL="$(env_get AYA_DB_HOST "$ENV_FILE")"
if [[ ":${COMPOSE_SPEC}:" == *":compose.external-db.yaml:"* ]] || \
   { [ -n "$AYA_DB_HOST_VAL" ] && [ "$AYA_DB_HOST_VAL" != "mysql" ]; }; then
  echo "[restore] ERROR: restore-school.sh targets the local mysql container and does not support external managed DB mode." >&2
  echo "[restore] Restore database.sql manually to your managed MySQL host (mysql -h \"${AYA_DB_HOST_VAL:-<AYA_DB_HOST>}\" ...) and sync DMS files separately." >&2
  exit 1
fi

DMS_DRIVER="$(printf '%s' "$(env_get AYA_DMS_STORAGE_DRIVER "$ENV_FILE")" | tr '[:upper:]' '[:lower:]')"
if [ "$DMS_DRIVER" = "s3" ]; then
  echo "[restore] ERROR: AYA_DMS_STORAGE_DRIVER=s3 stores documents in object storage instead of /var/lib/aya/dms." >&2
  echo "[restore] Restore your database dump separately and restore your S3/R2/OCI bucket objects via your object-storage provider." >&2
  exit 1
fi

require_local_mysql

CHECKSUM_FILE="${ARCHIVE}.sha256"
if [[ -f "${CHECKSUM_FILE}" ]]; then
  echo "[restore] verifying SHA-256 checksum"
  if command -v sha256sum >/dev/null 2>&1; then
    (cd "$(dirname "${ARCHIVE}")" && sha256sum -c "$(basename "${CHECKSUM_FILE}")")
  elif command -v shasum >/dev/null 2>&1; then
    (cd "$(dirname "${ARCHIVE}")" && shasum -a 256 -c "$(basename "${CHECKSUM_FILE}")")
  fi
fi

WORK_DIR="$(mktemp -d)"
cleanup() {
  command rm -rf "$WORK_DIR"
}
trap cleanup EXIT

echo "[restore] unpacking ${ARCHIVE}"
tar -xzf "${ARCHIVE}" -C "${WORK_DIR}"
if [[ ! -f "${WORK_DIR}/database.sql" || ! -f "${WORK_DIR}/dms.tar.gz" ]]; then
  echo "[restore] ERROR: archive is missing database.sql or dms.tar.gz" >&2
  exit 1
fi

echo "[restore] importing MySQL database"
dc exec -T "$MYSQL_SERVICE" sh -c \
  'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --default-character-set=utf8mb4 -uroot "$MYSQL_DATABASE"' \
  < "${WORK_DIR}/database.sql"

echo "[restore] restoring DMS documents (/var/lib/aya/dms)"
dc exec -T php tar -xzf - -C /var/lib/aya < "${WORK_DIR}/dms.tar.gz"

echo "[restore] done."
