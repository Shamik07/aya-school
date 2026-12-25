#!/usr/bin/env bash
set -euo pipefail

# Zero-lock-in school export bundle: MySQL dump + DMS files + SHA-256 checksum.
# Writes to ./exports/aya-export-YYYYMMDD-HHMMSS.tar.gz

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=_common.sh
source "${SCRIPT_DIR}/_common.sh"

EXPORT_ROOT="${EXPORT_ROOT:-${SCRIPT_DIR}/exports}"
STAMP="$(date -u +%Y%m%d-%H%M%S)"
ARCHIVE="${EXPORT_ROOT}/aya-export-${STAMP}.tar.gz"

COMPOSE_SPEC="$(effective_compose_spec)"
AYA_DB_HOST_VAL="$(env_get AYA_DB_HOST "$ENV_FILE")"
if [[ ":${COMPOSE_SPEC}:" == *":compose.external-db.yaml:"* ]] || \
   { [ -n "$AYA_DB_HOST_VAL" ] && [ "$AYA_DB_HOST_VAL" != "mysql" ]; }; then
  echo "[export] ERROR: export-school.sh targets the local mysql container and does not support external managed DB mode." >&2
  echo "[export] Back up your managed MySQL database using your cloud provider snapshot or mysqldump -h \"${AYA_DB_HOST_VAL:-<AYA_DB_HOST>}\" --single-transaction --routines --triggers \"$(env_get AYA_DB_NAME "$ENV_FILE")\"." >&2
  exit 1
fi

DMS_DRIVER="$(printf '%s' "$(env_get AYA_DMS_STORAGE_DRIVER "$ENV_FILE")" | tr '[:upper:]' '[:lower:]')"
if [ "$DMS_DRIVER" = "s3" ]; then
  echo "[export] ERROR: AYA_DMS_STORAGE_DRIVER=s3 stores documents in object storage instead of /var/lib/aya/dms." >&2
  echo "[export] Enable bucket versioning or run \`aws s3 sync\` against your S3/R2/OCI bucket alongside a database dump." >&2
  exit 1
fi

require_local_mysql

WORK_DIR="$(mktemp -d)"
cleanup() {
  command rm -rf "$WORK_DIR"
}
trap cleanup EXIT

mkdir -p "$EXPORT_ROOT"

echo "[export] dumping MySQL database"
dc exec -T "$MYSQL_SERVICE" sh -c \
  'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysqldump --single-transaction --routines --triggers --default-character-set=utf8mb4 -uroot "$MYSQL_DATABASE"' \
  > "${WORK_DIR}/database.sql"

echo "[export] archiving DMS documents (/var/lib/aya/dms)"
dc exec -T php tar -czf - -C /var/lib/aya dms > "${WORK_DIR}/dms.tar.gz"

echo "[export] bundling ${ARCHIVE}"
tar -czf "$ARCHIVE" -C "$WORK_DIR" database.sql dms.tar.gz

ARCHIVE_NAME="$(basename "$ARCHIVE")"
(
  cd "$EXPORT_ROOT"
  if command -v sha256sum >/dev/null 2>&1; then
    sha256sum "$ARCHIVE_NAME" > "${ARCHIVE_NAME}.sha256"
  elif command -v shasum >/dev/null 2>&1; then
    shasum -a 256 "$ARCHIVE_NAME" > "${ARCHIVE_NAME}.sha256"
  fi
)

echo "[export] done: ${ARCHIVE}"
