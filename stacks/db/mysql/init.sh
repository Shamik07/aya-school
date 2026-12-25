#!/usr/bin/env bash
set -euo pipefail

# Ordered MySQL 8.4 initialization entrypoint for /docker-entrypoint-initdb.d/00-aya-init.sh
# Expects stacks/db/mysql mounted read-only at /opt/aya-mysql (or AYA_MYSQL_DIR override).

AYA_MYSQL_DIR="${AYA_MYSQL_DIR:-/opt/aya-mysql}"
DB_NAME="${MYSQL_DATABASE:?MYSQL_DATABASE must be set}"

run_sql() {
  local sql_file="$1"
  echo "[aya-init] applying $(basename "$sql_file") -> ${DB_NAME}"
  MYSQL_PWD="${MYSQL_ROOT_PASSWORD:?MYSQL_ROOT_PASSWORD must be set}" \
    mysql --protocol=socket -uroot --default-character-set=utf8mb4 "$DB_NAME" < "$sql_file"
}

run_sql "${AYA_MYSQL_DIR}/schema/00_baseline_structure.sql"

for migration in $(LC_ALL=C ls "${AYA_MYSQL_DIR}/migrations/"*.sql 2>/dev/null | sort); do
  run_sql "$migration"
done

if [ "${AYA_SEED_DEMO:-false}" = "true" ]; then
  if [ "${AYA_ENV:-production}" = "production" ]; then
    echo "[aya-init] WARNING: AYA_SEED_DEMO=true requested under AYA_ENV=production" >&2
  fi
  for seed in $(LC_ALL=C ls "${AYA_MYSQL_DIR}/seeds/"*.sql 2>/dev/null | sort); do
    run_sql "$seed"
  done
else
  echo "[aya-init] skipping demo seeds (AYA_SEED_DEMO=${AYA_SEED_DEMO:-false})"
fi
