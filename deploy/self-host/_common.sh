#!/usr/bin/env bash
# Shared helper library for deploy/self-host/*.sh scripts.
# Compatible with bash 3.2+ on macOS and Linux.

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"
MYSQL_SERVICE="${AYA_MYSQL_SERVICE:-mysql}"
COMPOSE_FILE="${AYA_COMPOSE_FILE:-${COMPOSE_FILE:-${SCRIPT_DIR}/compose.yaml}}"

resolve_env_file() {
  local override="${1:-}"
  if [ -n "$override" ]; then
    ENV_FILE="$override"
    return 0
  fi
  if [ -n "${ENV_FILE:-}" ]; then
    return 0
  fi
  if [[ "$COMPOSE_FILE" != *:* ]]; then
    local candidate
    candidate="$(dirname "$COMPOSE_FILE")/.env"
    if [ -f "$candidate" ]; then
      ENV_FILE="$candidate"
      return 0
    fi
  fi
  ENV_FILE="${SCRIPT_DIR}/.env"
}

resolve_env_file

strip_value() {
  local raw="${1:-}"
  raw="${raw//$'\r'/}"
  raw="${raw#"${raw%%[![:space:]]*}"}"
  raw="${raw%"${raw##*[![:space:]]}"}"
  while :; do
    if [[ "$raw" == \"*\" && ${#raw} -ge 2 ]]; then
      raw="${raw:1:${#raw}-2}"
    elif [[ "$raw" == \'*\' && ${#raw} -ge 2 ]]; then
      raw="${raw:1:${#raw}-2}"
    else
      break
    fi
    raw="${raw#"${raw%%[![:space:]]*}"}"
    raw="${raw%"${raw##*[![:space:]]}"}"
  done
  printf '%s' "$raw"
}

env_get_raw() {
  local key="$1"
  local file="${2:-$ENV_FILE}"
  [ -f "$file" ] || return 0
  local line=""
  local matched=""
  while IFS= read -r line || [ -n "$line" ]; do
    line="${line//$'\r'/}"
    if [[ "$line" == "${key}="* ]]; then
      matched="${line#*=}"
    fi
  done < "$file"
  printf '%s' "$matched"
}

env_get() {
  local key="$1"
  local file="${2:-$ENV_FILE}"
  strip_value "$(env_get_raw "$key" "$file")"
}

env_upsert() {
  local file="$1"
  local key="$2"
  local value="$3"

  if ! [[ "$key" =~ ^[A-Z_][A-Z0-9_]*$ ]]; then
    echo "[ERROR] Invalid environment variable name: '${key}'" >&2
    return 2
  fi
  if [[ "$value" == *$'\n'* || "$value" == *$'\r'* ]]; then
    echo "[ERROR] Value for '${key}' cannot contain newlines or carriage returns" >&2
    return 2
  fi

  local tmp_file=""
  (
    umask 077
    tmp_file="$(mktemp "${file}.XXXXXX")"
    if [ -f "$file" ]; then
      AYA_KV_KEY="$key" AYA_KV_VAL="$value" awk '
        BEGIN { k = ENVIRON["AYA_KV_KEY"]; v = ENVIRON["AYA_KV_VAL"]; found = 0 }
        index($0, k "=") == 1 {
          if (!found) { print k "=" v; found = 1 }
          next
        }
        { print }
        END { if (!found) print k "=" v }
      ' "$file" > "$tmp_file"
    else
      printf '%s=%s\n' "$key" "$value" > "$tmp_file"
    fi
    chmod 600 "$tmp_file"
    command mv -f "$tmp_file" "$file"
  )
}

effective_compose_spec() {
  local spec="${COMPOSE_FILE:-}"
  if [ -z "$spec" ] || [ "$spec" = "${SCRIPT_DIR}/compose.yaml" ] || [ "$spec" = "compose.yaml" ]; then
    local from_env=""
    if [ -n "${ENV_FILE:-}" ] && [ -f "$ENV_FILE" ]; then
      from_env="$(env_get COMPOSE_FILE "$ENV_FILE")"
    fi
    if [ -n "$from_env" ]; then
      spec="$from_env"
    fi
  fi
  printf '%s' "${spec:-${SCRIPT_DIR}/compose.yaml}"
}

dc() {
  local compose_spec
  compose_spec="$(effective_compose_spec)"

  local compose_args=()
  local _compose_entries=()
  local entry=""
  IFS=':' read -r -a _compose_entries <<< "$compose_spec"
  for entry in "${_compose_entries[@]}"; do
    entry="$(strip_value "$entry")"
    [ -n "$entry" ] || continue
    if [[ "$entry" == /* ]]; then
      compose_args+=(-f "$entry")
    else
      compose_args+=(-f "${SCRIPT_DIR}/${entry}")
    fi
  done
  if [ ${#compose_args[@]} -eq 0 ]; then
    compose_args=(-f "${SCRIPT_DIR}/compose.yaml")
  fi

  local env_args=()
  if [ -n "${ENV_FILE:-}" ] && [ -f "$ENV_FILE" ]; then
    env_args=(--env-file "$ENV_FILE")
  fi

  (
    unset COMPOSE_FILE
    exec docker compose --project-directory "$SCRIPT_DIR" "${env_args[@]}" "${compose_args[@]}" "$@"
  )
}

require_local_mysql() {
  local cid=""
  if ! cid="$(dc ps -q --status running "$MYSQL_SERVICE" 2>/dev/null)" || [ -z "$cid" ]; then
    local compose_spec
    compose_spec="$(effective_compose_spec)"
    local db_host=""
    if [ -n "${ENV_FILE:-}" ] && [ -f "$ENV_FILE" ]; then
      db_host="$(env_get AYA_DB_HOST "$ENV_FILE")"
    fi
    if [[ ":${compose_spec}:" == *":compose.external-db.yaml:"* ]] || { [ -n "$db_host" ] && [ "$db_host" != "mysql" ]; }; then
      echo "[ERROR] Local MySQL container '${MYSQL_SERVICE}' is not running (external DB mode is configured: AYA_DB_HOST=${db_host:-external})." >&2
      echo "[ERROR] For external managed MySQL, pass --external-db (for migrate.sh) or use your managed DB provider tools." >&2
    else
      echo "[ERROR] Local MySQL container '${MYSQL_SERVICE}' is not running." >&2
      echo "[ERROR] Start the local stack first with ./setup.sh (or docker compose up -d), or pass --external-db for managed MySQL." >&2
    fi
    return 1
  fi
}
