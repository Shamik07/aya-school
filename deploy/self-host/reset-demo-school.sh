#!/usr/bin/env bash
# Tenant-scoped nightly reset for Aya Demo Academy (school_id = 1 ONLY).
# Safe to run alongside real pilot schools (school_id >= 3) in the same database.
# Requires AYA_ALLOW_DEMO_RESET=true in the caller environment.
# Recommended cron (03:30 IST / 22:00 UTC):
#   0 22 * * * AYA_ALLOW_DEMO_RESET=true /path/to/aya-school/deploy/self-host/reset-demo-school.sh >> /var/log/aya-demo-reset.log 2>&1

set -euo pipefail
export LC_ALL=C

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
COMPOSE_FILE="${AYA_COMPOSE_FILE:-${COMPOSE_FILE:-${SCRIPT_DIR}/compose.yaml}}"

# shellcheck source=_common.sh
source "${SCRIPT_DIR}/_common.sh"

if [[ "${AYA_ALLOW_DEMO_RESET:-}" != "true" ]]; then
  echo "[reset-demo] ABORTED: reset-demo-school.sh replays demo seeds and modifies demo school data." >&2
  echo "[reset-demo] Re-run with AYA_ALLOW_DEMO_RESET=true ./reset-demo-school.sh to confirm." >&2
  exit 2
fi

require_local_mysql

AYA_DOMAIN_VAL="$(env_get AYA_DOMAIN "$ENV_FILE")"
if [[ -n "${AYA_HEALTH_URL:-}" ]]; then
  HEALTH_URL="${AYA_HEALTH_URL}"
elif [[ -n "${AYA_DOMAIN_VAL}" && "${AYA_DOMAIN_VAL}" != ":80" && "${AYA_DOMAIN_VAL}" != :* ]]; then
  HEALTH_URL="https://${AYA_DOMAIN_VAL}/api/v1/health"
else
  HEALTH_URL="http://127.0.0.1/api/v1/health"
fi

run_mysql() {
  dc exec -T "$MYSQL_SERVICE" sh -c \
    'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -u root --default-character-set=utf8mb4 "$MYSQL_DATABASE" "$@"' \
    _ "$@"
}

echo "[reset-demo] $(date -u '+%Y-%m-%dT%H:%M:%SZ') starting school_id=1 reset..."

DEMO_MATCH_COUNT="$(run_mysql -N -B -e "
  SELECT COUNT(*) FROM prime_schools ps
  JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
  WHERE (ps.school_id = 1 AND ps.guest_school_id = 1 AND gs.title = 'Aya Demo Academy')
     OR (ps.school_id = 2 AND ps.guest_school_id = 2 AND gs.title = 'Riverbend Test School');
" | tr -d '[:space:]')"

if [[ "${DEMO_MATCH_COUNT}" != "2" ]]; then
  echo "[reset-demo] ERROR: demo school identity check failed (expected 2 matching demo rows in prime_schools JOIN guest_schools, got '${DEMO_MATCH_COUNT:-empty}'). Refusing to replay demo seeds." >&2
  exit 1
fi

BEFORE_COUNT="$(run_mysql -N -B -e "SELECT COUNT(*) FROM prime_users WHERE school_id >= 3;" 2>/dev/null || echo "0")"
BEFORE_SCHOOLS="$(run_mysql -N -B -e "SELECT COUNT(*) FROM prime_schools WHERE school_id >= 3;" | tr -d '[:space:]')"
if ! [[ "${BEFORE_SCHOOLS}" =~ ^[0-9]+$ ]]; then
  echo "[reset-demo] ERROR: failed to query baseline school_id >= 3 count." >&2
  exit 1
fi

reblock_demo_superadmin() {
  local rc=$?
  # Defense in depth (T6-1): ensure synthetic super-admin cannot log in on hosted prod even if seed replay aborts mid-loop.
  run_mysql -e "UPDATE users SET user_blocked = 1, user_blocked_message = 'Disabled in hosted production' WHERE user_id = 118 AND email = 'founder.main@aya.example.test';" >/dev/null 2>&1 || true
  exit "$rc"
}
trap reblock_demo_superadmin EXIT

# Replay idempotent demo seeds for school_id = 1 ONLY (never TRUNCATE or DROP).
shopt -s nullglob
SEED_FILES=("${REPO_ROOT}/stacks/db/mysql/seeds/"*.sql)
shopt -u nullglob

for seed in "${SEED_FILES[@]}"; do
  echo "[reset-demo] replaying $(basename "${seed}")..."
  run_mysql < "${seed}"
done

# Purge demo school pairing tokens for target_school_id = 1 ONLY.
if [[ "$(run_mysql -N -B -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'aya_pairing_tokens';" | tr -d '[:space:]')" -gt 0 ]]; then
  run_mysql -e "DELETE FROM aya_pairing_tokens WHERE target_school_id = 1;"
fi

# Explicit re-block before checking invariants (EXIT trap also enforces on failure).
run_mysql -e "UPDATE users SET user_blocked = 1, user_blocked_message = 'Disabled in hosted production' WHERE user_id = 118 AND email = 'founder.main@aya.example.test';"

AFTER_SCHOOLS="$(run_mysql -N -B -e "SELECT COUNT(*) FROM prime_schools WHERE school_id >= 3;" | tr -d '[:space:]')"
if [[ "${AFTER_SCHOOLS}" != "${BEFORE_SCHOOLS}" ]]; then
  echo "[reset-demo] CRITICAL: school_id >= 3 count changed (${BEFORE_SCHOOLS} -> ${AFTER_SCHOOLS})!" >&2
  exit 1
fi

if command -v curl >/dev/null 2>&1; then
  HTTP_CODE="$(curl --connect-timeout 5 --max-time 10 -s -o /dev/null -w '%{http_code}' "${HEALTH_URL}" || echo '000')"
  echo "[reset-demo] health check ${HEALTH_URL} -> HTTP ${HTTP_CODE}"
fi

echo "[reset-demo] OK (real schools intact: ${AFTER_SCHOOLS}, real prime_users baseline: ${BEFORE_COUNT})."
