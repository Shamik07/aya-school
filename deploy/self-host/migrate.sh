#!/usr/bin/env bash
set -euo pipefail

# Idempotent MySQL 8.4 migration runner for existing aya_mysql_data volumes or external managed MySQL.
# init.sh only runs on fresh volumes; setup.sh invokes this on every local-db run.
# Never runs demo seeds and never references legacy/.

export LC_ALL=C

DRY_RUN=false
EXTERNAL_DB=false
CUSTOM_ENV_FILE=""

usage() {
  cat <<EOF
Usage: $0 [--env-file <path>] [--dry-run] [--external-db] [--help]

Options:
  --env-file <path>  Path to .env file (defaults to deploy/self-host/.env)
  --dry-run          Report pending/applied migrations without modifying the database
  --external-db      Run migrations against external managed MySQL (AYA_DB_HOST)
  -h, --help         Show this help message
EOF
}

while [ $# -gt 0 ]; do
  case "$1" in
    --dry-run)
      DRY_RUN=true
      shift
      ;;
    --external-db)
      EXTERNAL_DB=true
      shift
      ;;
    --env-file)
      if [ $# -lt 2 ] || [ -z "${2:-}" ]; then
        echo "[ERROR] --env-file requires a path argument." >&2
        exit 2
      fi
      CUSTOM_ENV_FILE="$2"
      shift 2
      ;;
    --env-file=*)
      CUSTOM_ENV_FILE="${1#*=}"
      if [ -z "$CUSTOM_ENV_FILE" ]; then
        echo "[ERROR] --env-file= requires a path argument." >&2
        exit 2
      fi
      shift
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      echo "[ERROR] Unknown option: $1" >&2
      usage >&2
      exit 2
      ;;
  esac
done

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=_common.sh
source "${SCRIPT_DIR}/_common.sh"
if [ -n "$CUSTOM_ENV_FILE" ]; then
  resolve_env_file "$CUSTOM_ENV_FILE"
fi

MIGRATIONS_DIR="${MIGRATIONS_DIR:-${REPO_ROOT}/stacks/db/mysql/migrations}"

if [ ! -d "$MIGRATIONS_DIR" ]; then
  echo "[ERROR] migrations directory not found: $MIGRATIONS_DIR" >&2
  exit 1
fi

shopt -s nullglob
SQL_FILES=("${MIGRATIONS_DIR}/"*.sql)
shopt -u nullglob

for sql_file in "${SQL_FILES[@]}"; do
  version="$(basename "$sql_file" .sql)"
  if ! [[ "$version" =~ ^[A-Za-z0-9._-]+$ ]]; then
    echo "[ERROR] Invalid migration filename '${version}'. Allowed characters: [A-Za-z0-9._-]" >&2
    exit 2
  fi
done

COMPOSE_SPEC="$(effective_compose_spec)"
AYA_DB_HOST_VAL="$(env_get AYA_DB_HOST "$ENV_FILE")"
if [[ ":${COMPOSE_SPEC}:" == *":compose.external-db.yaml:"* ]] || \
   { [ -n "$AYA_DB_HOST_VAL" ] && [ "$AYA_DB_HOST_VAL" != "mysql" ]; }; then
  EXTERNAL_DB=true
fi

if [ "$EXTERNAL_DB" = true ]; then
  AYA_DB_PORT_VAL="$(env_get AYA_DB_PORT "$ENV_FILE")"
  AYA_DB_PORT_VAL="${AYA_DB_PORT_VAL:-3306}"
  AYA_DB_NAME_VAL="$(env_get AYA_DB_NAME "$ENV_FILE")"
  AYA_DB_NAME_VAL="${AYA_DB_NAME_VAL:-aya_production}"
  AYA_DB_USER_VAL="$(env_get AYA_DB_USER "$ENV_FILE")"
  AYA_DB_USER_VAL="${AYA_DB_USER_VAL:-aya}"
  AYA_DB_PASS_VAL="$(env_get AYA_DB_PASS "$ENV_FILE")"
  AYA_DB_SSL_MODE_VAL="$(printf '%s' "$(env_get AYA_DB_SSL_MODE "$ENV_FILE")" | tr '[:upper:]' '[:lower:]')"
  AYA_DB_SSL_MODE_VAL="${AYA_DB_SSL_MODE_VAL:-disabled}"
  AYA_DB_SSL_CA_VAL="$(env_get AYA_DB_SSL_CA "$ENV_FILE")"

  if [ -z "$AYA_DB_HOST_VAL" ] || [ -z "$AYA_DB_PASS_VAL" ] || [[ "$AYA_DB_PASS_VAL" == replace_with_* ]]; then
    echo "[ERROR] External DB migrations require AYA_DB_HOST and AYA_DB_PASS in ${ENV_FILE}." >&2
    exit 1
  fi

  SSL_ARGS=()
  case "$AYA_DB_SSL_MODE_VAL" in
    disabled)
      if [ -n "$AYA_DB_SSL_CA_VAL" ]; then
        SSL_ARGS+=(--ssl-mode=REQUIRED "--ssl-ca=${AYA_DB_SSL_CA_VAL}")
      else
        SSL_ARGS+=(--ssl-mode=DISABLED)
      fi
      ;;
    preferred)
      SSL_ARGS+=(--ssl-mode=PREFERRED)
      [ -n "$AYA_DB_SSL_CA_VAL" ] && SSL_ARGS+=("--ssl-ca=${AYA_DB_SSL_CA_VAL}")
      ;;
    required)
      SSL_ARGS+=(--ssl-mode=REQUIRED)
      [ -n "$AYA_DB_SSL_CA_VAL" ] && SSL_ARGS+=("--ssl-ca=${AYA_DB_SSL_CA_VAL}")
      ;;
    verify_ca)
      if [ -z "$AYA_DB_SSL_CA_VAL" ]; then
        echo "[ERROR] AYA_DB_SSL_MODE=verify_ca requires AYA_DB_SSL_CA (e.g. /etc/aya/certs/<ca>.pem)." >&2
        exit 1
      fi
      SSL_ARGS+=(--ssl-mode=VERIFY_CA "--ssl-ca=${AYA_DB_SSL_CA_VAL}")
      ;;
    verify_identity)
      if [ -z "$AYA_DB_SSL_CA_VAL" ]; then
        echo "[ERROR] AYA_DB_SSL_MODE=verify_identity requires AYA_DB_SSL_CA (e.g. /etc/aya/certs/<ca>.pem)." >&2
        exit 1
      fi
      SSL_ARGS+=(--ssl-mode=VERIFY_IDENTITY "--ssl-ca=${AYA_DB_SSL_CA_VAL}")
      ;;
    *)
      echo "[ERROR] Unsupported AYA_DB_SSL_MODE '${AYA_DB_SSL_MODE_VAL}'." >&2
      exit 1
      ;;
  esac

  mysql_ext() {
    if command -v docker >/dev/null 2>&1; then
      local docker_args=(run --rm -i --add-host=host.docker.internal:host-gateway -e "MYSQL_PWD=${AYA_DB_PASS_VAL}")
      if [ -d "${SCRIPT_DIR}/certs" ]; then
        docker_args+=(-v "${SCRIPT_DIR}/certs:/etc/aya/certs:ro")
      fi
      docker "${docker_args[@]}" mysql:8.4 mysql \
        -h "$AYA_DB_HOST_VAL" -P "$AYA_DB_PORT_VAL" -u "$AYA_DB_USER_VAL" \
        "${SSL_ARGS[@]}" --default-character-set=utf8mb4 "$AYA_DB_NAME_VAL" "$@"
    elif command -v mysql >/dev/null 2>&1; then
      MYSQL_PWD="$AYA_DB_PASS_VAL" mysql \
        -h "$AYA_DB_HOST_VAL" -P "$AYA_DB_PORT_VAL" -u "$AYA_DB_USER_VAL" \
        "${SSL_ARGS[@]}" --default-character-set=utf8mb4 "$AYA_DB_NAME_VAL" "$@"
    else
      echo "[ERROR] docker or mysql client is required to run external DB migrations." >&2
      exit 1
    fi
  }

  has_baseline="$(mysql_ext -N -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'guest_schools';" | tr -d '[:space:]')"
  if [ "${has_baseline:-0}" -lt 1 ]; then
    echo "[ERROR] External database '${AYA_DB_NAME_VAL}' on '${AYA_DB_HOST_VAL}' is missing baseline table 'guest_schools'." >&2
    echo "Load stacks/db/mysql/schema/00_baseline_structure.sql first, for example:" >&2
    echo "  docker run --rm -i -v \"${SCRIPT_DIR}/certs:/etc/aya/certs:ro\" -e MYSQL_PWD=\"\$AYA_DB_PASS\" mysql:8.4 mysql -h \"${AYA_DB_HOST_VAL}\" -P \"${AYA_DB_PORT_VAL}\" -u \"${AYA_DB_USER_VAL}\" ${SSL_ARGS[*]} --default-character-set=utf8mb4 \"${AYA_DB_NAME_VAL}\" < \"${REPO_ROOT}/stacks/db/mysql/schema/00_baseline_structure.sql\"" >&2
    exit 1
  fi

  mysql_ext <<'SQL'
CREATE TABLE IF NOT EXISTS `schema_migrations` (
  `version` VARCHAR(100) NOT NULL,
  `applied_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
SQL

  APPLIED=0
  SKIPPED=0
  PENDING=0

  for sql_file in "${SQL_FILES[@]}"; do
    version="$(basename "$sql_file" .sql)"
    exists="$(mysql_ext -N -e "SELECT COUNT(*) FROM schema_migrations WHERE version = '${version}';" | tr -d '[:space:]')"

    if [ "${exists:-0}" -ge 1 ]; then
      echo "[migrate] skip (already applied): ${version}"
      SKIPPED=$((SKIPPED + 1))
      continue
    fi

    if [ "$DRY_RUN" = true ]; then
      echo "[migrate] pending (dry-run): ${version}"
      PENDING=$((PENDING + 1))
      continue
    fi

    echo "[migrate] applying: ${version}"
    mysql_ext < "$sql_file"
    mysql_ext -e "INSERT IGNORE INTO schema_migrations (version) VALUES ('${version}');"
    APPLIED=$((APPLIED + 1))
  done

  if [ "$DRY_RUN" = true ]; then
    echo "[migrate] dry-run complete (${PENDING} pending, ${SKIPPED} already applied)."
  else
    echo "[migrate] complete (${APPLIED} applied, ${SKIPPED} skipped)."
  fi
  exit 0
fi

# Local Docker MySQL container mode: require running container, then wait up to 30s for MySQL to accept connections.
require_local_mysql

READY=false
for _ in $(seq 1 15); do
  if dc exec -T "$MYSQL_SERVICE" sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysqladmin ping -h 127.0.0.1 -u"$MYSQL_USER" --silent' >/dev/null 2>&1; then
    READY=true
    break
  fi
  sleep 2
done

if [ "$READY" != true ]; then
  echo "[ERROR] mysql container is not ready for migrations" >&2
  exit 1
fi

dc exec -T "$MYSQL_SERVICE" sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --protocol=socket -uroot --default-character-set=utf8mb4 "$MYSQL_DATABASE"' <<'SQL'
CREATE TABLE IF NOT EXISTS `schema_migrations` (
  `version` VARCHAR(100) NOT NULL,
  `applied_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
SQL

APPLIED=0
SKIPPED=0
PENDING=0

for sql_file in "${SQL_FILES[@]}"; do
  version="$(basename "$sql_file" .sql)"
  exists="$(dc exec -T -e MIG_VERSION="$version" "$MYSQL_SERVICE" sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -N --protocol=socket -uroot "$MYSQL_DATABASE" -e "SELECT COUNT(*) FROM schema_migrations WHERE version = '\''$MIG_VERSION'\'';"' | tr -d '[:space:]')"

  if [ "${exists:-0}" -ge 1 ]; then
    echo "[migrate] skip (already applied): ${version}"
    SKIPPED=$((SKIPPED + 1))
    continue
  fi

  if [ "$DRY_RUN" = true ]; then
    echo "[migrate] pending (dry-run): ${version}"
    PENDING=$((PENDING + 1))
    continue
  fi

  echo "[migrate] applying: ${version}"
  dc exec -T "$MYSQL_SERVICE" sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --protocol=socket -uroot --default-character-set=utf8mb4 "$MYSQL_DATABASE"' < "$sql_file"
  dc exec -T -e MIG_VERSION="$version" "$MYSQL_SERVICE" sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --protocol=socket -uroot "$MYSQL_DATABASE" -e "INSERT IGNORE INTO schema_migrations (version) VALUES ('\''$MIG_VERSION'\'');"'
  APPLIED=$((APPLIED + 1))
done

if [ "$DRY_RUN" = true ]; then
  echo "[migrate] dry-run complete (${PENDING} pending, ${SKIPPED} already applied)."
else
  echo "[migrate] complete (${APPLIED} applied, ${SKIPPED} skipped)."
fi
