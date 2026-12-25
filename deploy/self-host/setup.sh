#!/usr/bin/env bash
set -euo pipefail

# One-command "Aya-in-a-Box" self-host bootstrap (sole .env writer).
# Generates strong random secrets into .env if missing/placeholder, validates Compose >= v2.24.0,
# starts Docker Compose, waits for MySQL health, and applies pending SQL migrations idempotently.

# Never inherit an external COMPOSE_FILE env var into setup's explicit flag selection.
unset COMPOSE_FILE

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=_common.sh
source "${SCRIPT_DIR}/_common.sh"

USE_GHCR=false
EXTERNAL_DB=false
WITH_DEMO=false
ALLOW_PROD_DEMO=false
DOMAIN_ARG=""
DOMAIN_ARG_SET=false

usage() {
  cat <<EOF
Usage: $0 [--ghcr] [--external-db] [--domain <host>] [--with-demo] [--allow-prod-demo] [--help]

Options:
  --ghcr             Use pre-built GHCR images (includes bundled /app/ Web UI)
  --external-db      Use external managed MySQL 8.4 (requires pre-populated .env)
  --domain <host>    Configure AYA_DOMAIN (bare RFC-1123 hostname or :port) + CORS/public URL
  --with-demo        Enable AYA_SEED_DEMO=true (requires non-production AYA_ENV or --allow-prod-demo)
  --allow-prod-demo  Explicitly allow --with-demo when effective AYA_ENV=production
  -h, --help         Show this help message
EOF
}

while [ $# -gt 0 ]; do
  case "$1" in
    --ghcr)
      USE_GHCR=true
      shift
      ;;
    --external-db)
      EXTERNAL_DB=true
      shift
      ;;
    --with-demo)
      WITH_DEMO=true
      shift
      ;;
    --allow-prod-demo)
      ALLOW_PROD_DEMO=true
      shift
      ;;
    --domain)
      if [ $# -lt 2 ] || [ -z "${2:-}" ]; then
        echo "[ERROR] --domain requires a non-empty hostname or :port argument." >&2
        exit 2
      fi
      DOMAIN_ARG="$2"
      DOMAIN_ARG_SET=true
      shift 2
      ;;
    --domain=*)
      DOMAIN_ARG="${1#*=}"
      if [ -z "$DOMAIN_ARG" ]; then
        echo "[ERROR] --domain= requires a non-empty hostname or :port argument." >&2
        exit 2
      fi
      DOMAIN_ARG_SET=true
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

validate_domain() {
  local host="$1"
  if [ -z "$host" ]; then
    echo "[ERROR] Domain cannot be empty." >&2
    return 2
  fi
  if [[ "$host" == *"://"* || "$host" == *"/"* || "$host" =~ [[:space:]] ]]; then
    echo "[ERROR] AYA_DOMAIN must be a bare hostname (e.g., aya.myschool.edu.in) or :80 — no scheme, path, or spaces (got: '${host}')." >&2
    return 2
  fi
  if [[ "$host" =~ ^:[0-9]{1,5}$ ]]; then
    local port="${host#:}"
    if (( port >= 1 && port <= 65535 )); then
      return 0
    fi
    echo "[ERROR] Invalid port in AYA_DOMAIN: '${host}'." >&2
    return 2
  fi
  if [ "${#host}" -gt 253 ]; then
    echo "[ERROR] AYA_DOMAIN exceeds 253 characters: '${host}'." >&2
    return 2
  fi
  if ! [[ "$host" =~ ^([A-Za-z0-9]([A-Za-z0-9-]{0,61}[A-Za-z0-9])?)(\.[A-Za-z0-9]([A-Za-z0-9-]{0,61}[A-Za-z0-9])?)*$ ]]; then
    echo "[ERROR] AYA_DOMAIN is not a valid RFC-1123 hostname or :port (got: '${host}')." >&2
    return 2
  fi
  return 0
}

if [ "$DOMAIN_ARG_SET" = true ]; then
  DOMAIN_ARG="$(strip_value "$DOMAIN_ARG")"
  validate_domain "$DOMAIN_ARG"
fi

generate_secret() {
  if command -v openssl >/dev/null 2>&1; then
    openssl rand -hex 24
  else
    head -c 24 /dev/urandom | od -An -tx1 | tr -d ' \n'
  fi
}

is_missing_or_placeholder() {
  local val="$1"
  [ -z "$val" ] || [[ "$val" == replace_with_* ]]
}

byte_len_c() {
  local val="$1"
  LC_ALL=C printf '%s' "$val" | wc -c | tr -d '[:space:]'
}

# --external-db refuses to start without an existing .env file.
if [ "$EXTERNAL_DB" = true ] && [ ! -f "$ENV_FILE" ]; then
  cat >&2 <<EOF
[ERROR] --external-db requires an existing ${ENV_FILE} before running setup.sh.
[ERROR] Create it first and populate your managed MySQL settings:
  cp .env.example .env && chmod 600 .env
[ERROR] Required variables in .env:
  AYA_DB_HOST=<managed-db-hostname>
  AYA_DB_NAME=aya_production
  AYA_DB_USER=<db-user>
  AYA_DB_PASS=<db-password>
  AYA_AUTH_SECRET=\$(openssl rand -hex 24)
EOF
  exit 2
fi

# Evaluate effective AYA_ENV and AYA_SEED_DEMO BEFORE any .env write.
EFFECTIVE_ENV="${AYA_ENV:-}"
if [ -z "$EFFECTIVE_ENV" ] && [ -f "$ENV_FILE" ]; then
  EFFECTIVE_ENV="$(env_get AYA_ENV "$ENV_FILE")"
fi
EFFECTIVE_ENV="${EFFECTIVE_ENV:-production}"

EFFECTIVE_SEED_DEMO="false"
if [ "$WITH_DEMO" = true ]; then
  EFFECTIVE_SEED_DEMO="true"
elif [ -n "${AYA_SEED_DEMO:-}" ]; then
  EFFECTIVE_SEED_DEMO="${AYA_SEED_DEMO}"
elif [ -f "$ENV_FILE" ]; then
  EFFECTIVE_SEED_DEMO="$(env_get AYA_SEED_DEMO "$ENV_FILE")"
  EFFECTIVE_SEED_DEMO="${EFFECTIVE_SEED_DEMO:-false}"
fi

if [ "$EFFECTIVE_SEED_DEMO" = "true" ] && [ "$EFFECTIVE_ENV" = "production" ] && [ "$ALLOW_PROD_DEMO" = false ]; then
  cat >&2 <<EOF
[ERROR] Refusing to enable AYA_SEED_DEMO=true when effective AYA_ENV=production.
[ERROR] Demo seeds create synthetic accounts (founder.main@aya.example.test / AyaDemo!2026).
[ERROR] Use one of the following instead:
  AYA_ENV=staging ./setup.sh --with-demo
  ./setup.sh --with-demo --allow-prod-demo
EOF
  exit 2
fi

# Validate existing .env before modifying anything.
if [ -f "$ENV_FILE" ]; then
  EXISTING_AUTH_SECRET="$(env_get AYA_AUTH_SECRET "$ENV_FILE")"
  if ! is_missing_or_placeholder "$EXISTING_AUTH_SECRET"; then
    AUTH_SECRET_BYTES="$(byte_len_c "$EXISTING_AUTH_SECRET")"
    if [ "$AUTH_SECRET_BYTES" -lt 32 ]; then
      echo "[ERROR] Existing AYA_AUTH_SECRET in ${ENV_FILE} must be at least 32 bytes (found ${AUTH_SECRET_BYTES})." >&2
      echo "[ERROR] Generate one with: openssl rand -hex 24" >&2
      exit 2
    fi
  fi

  if [ "$EXTERNAL_DB" = true ]; then
    MISSING_EXT_VARS=()
    for req_var in AYA_DB_HOST AYA_DB_NAME AYA_DB_USER AYA_DB_PASS AYA_AUTH_SECRET; do
      req_val="$(env_get "$req_var" "$ENV_FILE")"
      if is_missing_or_placeholder "$req_val"; then
        MISSING_EXT_VARS+=("$req_var")
      fi
    done
    if [ ${#MISSING_EXT_VARS[@]} -gt 0 ]; then
      echo "[ERROR] --external-db requires non-placeholder values in ${ENV_FILE} for: ${MISSING_EXT_VARS[*]}" >&2
      echo "[ERROR] Hint for AYA_AUTH_SECRET: openssl rand -hex 24" >&2
      exit 2
    fi
  else
    EXISTING_DB_HOST="$(env_get AYA_DB_HOST "$ENV_FILE")"
    if [ -n "$EXISTING_DB_HOST" ] && [ "$EXISTING_DB_HOST" != "mysql" ]; then
      echo "[ERROR] AYA_DB_HOST is set to '${EXISTING_DB_HOST}' in ${ENV_FILE}, but --external-db was not passed." >&2
      echo "[ERROR] Either re-run with --external-db or clear AYA_DB_HOST for bundled MySQL." >&2
      exit 2
    fi
  fi

  if [ "$DOMAIN_ARG_SET" = false ]; then
    EXISTING_DOMAIN="$(env_get AYA_DOMAIN "$ENV_FILE")"
    if [ -n "$EXISTING_DOMAIN" ]; then
      validate_domain "$EXISTING_DOMAIN"
    fi
  fi
fi

if ! command -v docker >/dev/null 2>&1; then
  echo "[ERROR] docker is required. Install Docker Engine + Compose plugin first." >&2
  exit 1
fi

COMPOSE_VER_RAW="$(docker compose version --short 2>/dev/null || true)"
if [ -z "$COMPOSE_VER_RAW" ]; then
  echo "[ERROR] Docker Compose v2.24.0+ plugin is required (docker compose version failed)." >&2
  exit 1
fi
COMPOSE_VER_CLEAN="${COMPOSE_VER_RAW#[vV]}"
COMPOSE_VER_CLEAN="${COMPOSE_VER_CLEAN%%[-+]*}"
IFS=. read -r COMPOSE_MAJOR COMPOSE_MINOR _ <<< "$COMPOSE_VER_CLEAN"
if ! [[ "${COMPOSE_MAJOR:-}" =~ ^[0-9]+$ && "${COMPOSE_MINOR:-}" =~ ^[0-9]+$ ]] || \
   ! (( COMPOSE_MAJOR > 2 || (COMPOSE_MAJOR == 2 && COMPOSE_MINOR >= 24) )); then
  echo "[ERROR] Docker Compose >= v2.24.0 is required for !reset/!override tags (found: ${COMPOSE_VER_RAW})." >&2
  exit 1
fi

COMPOSE_FILE_LIST="compose.yaml"
if [ "$USE_GHCR" = true ]; then
  COMPOSE_FILE_LIST="${COMPOSE_FILE_LIST}:compose.ghcr.yaml"
fi
if [ "$EXTERNAL_DB" = true ]; then
  COMPOSE_FILE_LIST="${COMPOSE_FILE_LIST}:compose.external-db.yaml"
fi

if [ ! -f "$ENV_FILE" ]; then
  echo "[setup] creating .env from .env.example"
  (
    umask 077
    tmp_env="$(mktemp "${ENV_FILE}.XXXXXX")"
    command cp "${SCRIPT_DIR}/.env.example" "$tmp_env"
    chmod 600 "$tmp_env"
    command mv -f "$tmp_env" "$ENV_FILE"
  )
else
  echo "[setup] updating existing .env"
  chmod 600 "$ENV_FILE"
fi

# In local-db mode, populate missing/placeholder secrets automatically.
if [ "$EXTERNAL_DB" = false ]; then
  AUTH_SECRET_VAL="$(env_get AYA_AUTH_SECRET "$ENV_FILE")"
  if is_missing_or_placeholder "$AUTH_SECRET_VAL"; then
    echo "[setup] generating AYA_AUTH_SECRET"
    env_upsert "$ENV_FILE" AYA_AUTH_SECRET "$(generate_secret)"
  fi
  DB_PASS_VAL="$(env_get AYA_DB_PASS "$ENV_FILE")"
  if is_missing_or_placeholder "$DB_PASS_VAL"; then
    echo "[setup] generating AYA_DB_PASS"
    env_upsert "$ENV_FILE" AYA_DB_PASS "$(generate_secret)"
  fi
  ROOT_PASS_VAL="$(env_get MYSQL_ROOT_PASSWORD "$ENV_FILE")"
  if is_missing_or_placeholder "$ROOT_PASS_VAL"; then
    echo "[setup] generating MYSQL_ROOT_PASSWORD"
    env_upsert "$ENV_FILE" MYSQL_ROOT_PASSWORD "$(generate_secret)"
  fi
fi

STORAGE_ENC_VAL="$(env_get AYA_STORAGE_ENCRYPTION_KEY "$ENV_FILE")"
if is_missing_or_placeholder "$STORAGE_ENC_VAL"; then
  echo "[setup] generating AYA_STORAGE_ENCRYPTION_KEY"
  env_upsert "$ENV_FILE" AYA_STORAGE_ENCRYPTION_KEY "$(generate_secret)"
fi

# Domain configuration (--domain or existing AYA_DOMAIN).
if [ "$DOMAIN_ARG_SET" = true ]; then
  AYA_DOMAIN="$DOMAIN_ARG"
  echo "[setup] setting AYA_DOMAIN=${AYA_DOMAIN}"
  env_upsert "$ENV_FILE" AYA_DOMAIN "$AYA_DOMAIN"
else
  AYA_DOMAIN_RAW="$(env_get_raw AYA_DOMAIN "$ENV_FILE")"
  AYA_DOMAIN="$(strip_value "$AYA_DOMAIN_RAW")"
  if [ -n "$AYA_DOMAIN" ] && [ "$AYA_DOMAIN" != "$AYA_DOMAIN_RAW" ]; then
    env_upsert "$ENV_FILE" AYA_DOMAIN "$AYA_DOMAIN"
  fi
fi

# Derive AYA_PUBLIC_BASE_URL and AYA_ALLOWED_ORIGINS when AYA_DOMAIN is a real hostname.
if [ -n "$AYA_DOMAIN" ] && [[ "$AYA_DOMAIN" != :* ]]; then
  AYA_PUBLIC_BASE_URL="$(env_get AYA_PUBLIC_BASE_URL "$ENV_FILE")"
  if [ -z "$AYA_PUBLIC_BASE_URL" ]; then
    AYA_PUBLIC_BASE_URL="https://${AYA_DOMAIN}"
    echo "[setup] setting AYA_PUBLIC_BASE_URL=${AYA_PUBLIC_BASE_URL}"
    env_upsert "$ENV_FILE" AYA_PUBLIC_BASE_URL "$AYA_PUBLIC_BASE_URL"
  fi

  AYA_ALLOWED_ORIGINS="$(env_get AYA_ALLOWED_ORIGINS "$ENV_FILE")"
  ORIGIN_ENTRY="https://${AYA_DOMAIN}"
  if [ -z "$AYA_ALLOWED_ORIGINS" ] || [ "$AYA_ALLOWED_ORIGINS" = "http://localhost" ]; then
    AYA_ALLOWED_ORIGINS="${ORIGIN_ENTRY},https://aya.shamik.app"
    echo "[setup] setting AYA_ALLOWED_ORIGINS=${AYA_ALLOWED_ORIGINS}"
    env_upsert "$ENV_FILE" AYA_ALLOWED_ORIGINS "$AYA_ALLOWED_ORIGINS"
  elif [[ ",${AYA_ALLOWED_ORIGINS}," != *",${ORIGIN_ENTRY},"* ]]; then
    AYA_ALLOWED_ORIGINS="${AYA_ALLOWED_ORIGINS},${ORIGIN_ENTRY}"
    echo "[setup] updating AYA_ALLOWED_ORIGINS=${AYA_ALLOWED_ORIGINS}"
    env_upsert "$ENV_FILE" AYA_ALLOWED_ORIGINS "$AYA_ALLOWED_ORIGINS"
  fi
fi

# Persist explicit AYA_ENV if supplied via host env, and persist COMPOSE_FILE.
if [ -n "${AYA_ENV:-}" ]; then
  env_upsert "$ENV_FILE" AYA_ENV "$EFFECTIVE_ENV"
fi
env_upsert "$ENV_FILE" COMPOSE_FILE "$COMPOSE_FILE_LIST"
COMPOSE_FILE="$COMPOSE_FILE_LIST"

if [ "$WITH_DEMO" = true ]; then
  EXISTING_MYSQL_VOL="$(docker volume ls -q --filter "name=^aya-selfhost_aya_mysql_data$" 2>/dev/null || true)"
  if [ -n "$EXISTING_MYSQL_VOL" ]; then
    echo "[WARN] Docker volume 'aya-selfhost_aya_mysql_data' already exists; MySQL init.sh only seeds demo data on a fresh empty volume." >&2
  fi
  echo "[WARN] --with-demo enables AYA_SEED_DEMO=true (synthetic demo school: founder.main@aya.example.test / AyaDemo!2026)." >&2
  echo "[WARN] Flipping AYA_SEED_DEMO=false later does NOT delete already-seeded demo accounts. Use --with-demo only on throwaway evaluation servers." >&2
  env_upsert "$ENV_FILE" AYA_SEED_DEMO "true"
fi

echo "[setup] active configuration: AYA_ENV=${EFFECTIVE_ENV}, AYA_SEED_DEMO=${EFFECTIVE_SEED_DEMO}"

mkdir -p "${SCRIPT_DIR}/web" "${SCRIPT_DIR}/certs"

echo "[setup] starting Aya self-host stack (${COMPOSE_FILE_LIST})"
if [ "$USE_GHCR" = true ]; then
  dc pull
  dc up -d
else
  dc up -d --build
fi

if [ "$EXTERNAL_DB" = true ]; then
  echo "[setup] external DB mode enabled."
  echo "[setup] Note: /api/v1/health returns HTTP 200 ok even on an empty database."
  echo "[setup] Load baseline schema first if the managed database is empty:"
  echo "  mysql -h \"\$AYA_DB_HOST\" -P \"\${AYA_DB_PORT:-3306}\" -u \"\$AYA_DB_USER\" -p \"\$AYA_DB_NAME\" < ../../stacks/db/mysql/schema/00_baseline_structure.sql"
  echo "[setup] Then run pending migrations idempotently and verify schema_migrations:"
  echo "  ${SCRIPT_DIR}/migrate.sh --external-db"
  echo "  mysql -h \"\$AYA_DB_HOST\" -P \"\${AYA_DB_PORT:-3306}\" -u \"\$AYA_DB_USER\" -p \"\$AYA_DB_NAME\" -e 'SELECT COUNT(*) FROM schema_migrations;'"
else
  echo "[setup] verifying/applying pending migrations"
  COMPOSE_FILE="$COMPOSE_FILE_LIST" \
  MIGRATIONS_DIR="${REPO_ROOT}/stacks/db/mysql/migrations" \
    "${SCRIPT_DIR}/migrate.sh" --env-file "$ENV_FILE"
fi

if [ -z "$AYA_DOMAIN" ] || [ "$AYA_DOMAIN" = ":80" ]; then
  HEALTH_URL="http://localhost/api/v1/health"
  echo "[setup] complete! Local test health URL: ${HEALTH_URL}"
  echo "[setup] Note: AYA_DOMAIN is :80 (local HTTP testing only). Set AYA_DOMAIN to a real domain in .env (or pass --domain) for HTTPS and School Connect links."
elif [[ "$AYA_DOMAIN" == :* ]]; then
  HEALTH_URL="http://localhost${AYA_DOMAIN}/api/v1/health"
  echo "[setup] complete! Local test health URL: ${HEALTH_URL}"
else
  HEALTH_URL="https://${AYA_DOMAIN}/api/v1/health"
  CONNECT_URL="https://aya.shamik.app/app/?server=https://${AYA_DOMAIN}"
  echo "[setup] complete!"
  echo "[setup] Health URL:          ${HEALTH_URL}"
  echo "[setup] School Connect link: ${CONNECT_URL}"
  echo "[setup] CORS reminder:       AYA_ALLOWED_ORIGINS=https://${AYA_DOMAIN},https://aya.shamik.app"
  if command -v qrencode >/dev/null 2>&1; then
    echo "[setup] School Connect QR (reusable, safe to print/share):"
    qrencode -t ANSIUTF8 "${CONNECT_URL}" || true
  fi
fi

echo "[setup] verify container status with:"
echo "  docker compose -p aya-selfhost ps"
if [ "$EFFECTIVE_SEED_DEMO" != "true" ]; then
  echo "[setup] create your first school and School Admin account with:"
  echo "  ./bootstrap-school.sh"
fi
