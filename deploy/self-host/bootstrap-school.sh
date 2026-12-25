#!/usr/bin/env bash
# Aya Self-Host Day-1 Bootstrap — creates your first school and initial
# school_admin account atomically through the running PHP container's PDO
# connection (supports both bundled MySQL and --external-db with TLS).
#
# Usage (interactive):
#   ./bootstrap-school.sh
#
# Usage (non-interactive / AI agent):
#   printf '%s\n' "$ADMIN_PASS" | ./bootstrap-school.sh \
#     --school "My Aya School" \
#     --abb "MAS" \
#     --address "Pune, Maharashtra" \
#     --admin-name "School Admin" \
#     --email "admin@myschool.edu.in" \
#     --phone "+910000000101" \
#     --password-stdin

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=_common.sh
source "${SCRIPT_DIR}/_common.sh"

SCHOOL_TITLE=""
SCHOOL_ABB=""
SCHOOL_DESC="Primary & Secondary Campus"
SCHOOL_ADDRESS=""
SCHOOL_PHONE=""
SCHOOL_WEBSITE=""
ADMIN_NAME=""
ADMIN_EMAIL=""
ADMIN_PHONE=""
PASSWORD_STDIN=false
ENV_FILE_OVERRIDE=""

usage() {
  cat <<'EOF'
Usage: ./bootstrap-school.sh [options]

Creates your first school and initial school_admin account on a fresh
self-hosted Aya server (AYA_SEED_DEMO=false). Prompts interactively for
any omitted required fields.

Options:
  --school <name>        School name (e.g. "Greenwood Public School")
  --abb <code >          Short school code, 2-8 letters (e.g. "GPS")
  --description <text>   Short tagline (default: "Primary & Secondary Campus")
  --address <text>       School address / city
  --school-phone <num>   School office phone (defaults to admin phone)
  --website <url>        School website URL (defaults to AYA_PUBLIC_BASE_URL)
  --admin-name <name>    Initial School Admin full name
  --email <email>        Initial School Admin email (login identifier)
  --phone <phone>        Initial School Admin phone (e.g. +919876543210)
  --password-stdin       Read admin password from stdin (first line)
  --env-file <path>      Override .env file path
  -h, --help             Show this help message
EOF
}

while [ $# -gt 0 ]; do
  case "$1" in
    --school) SCHOOL_TITLE="${2:-}"; shift 2 ;;
    --abb) SCHOOL_ABB="${2:-}"; shift 2 ;;
    --description) SCHOOL_DESC="${2:-}"; shift 2 ;;
    --address) SCHOOL_ADDRESS="${2:-}"; shift 2 ;;
    --school-phone) SCHOOL_PHONE="${2:-}"; shift 2 ;;
    --website) SCHOOL_WEBSITE="${2:-}"; shift 2 ;;
    --admin-name) ADMIN_NAME="${2:-}"; shift 2 ;;
    --email) ADMIN_EMAIL="${2:-}"; shift 2 ;;
    --phone) ADMIN_PHONE="${2:-}"; shift 2 ;;
    --password-stdin) PASSWORD_STDIN=true; shift ;;
    --env-file) ENV_FILE_OVERRIDE="${2:-}"; shift 2 ;;
    -h|--help) usage; exit 0 ;;
    *)
      echo "[ERROR] Unknown argument: $1" >&2
      usage >&2
      exit 2
      ;;
  esac
done

resolve_env_file "$ENV_FILE_OVERRIDE"
if [ ! -f "$ENV_FILE" ]; then
  echo "[ERROR] Missing ${ENV_FILE}. Run ./setup.sh --ghcr first." >&2
  exit 1
fi

PHP_CID="$(dc ps -q --status running php 2>/dev/null || true)"
if [ -z "$PHP_CID" ]; then
  echo "[ERROR] The 'php' container is not running. Start the stack first with ./setup.sh --ghcr" >&2
  exit 1
fi

AYA_DOMAIN="$(env_get AYA_DOMAIN "$ENV_FILE")"
AYA_PUBLIC_BASE_URL="$(env_get AYA_PUBLIC_BASE_URL "$ENV_FILE")"
if [ -z "$AYA_PUBLIC_BASE_URL" ] && [ -n "$AYA_DOMAIN" ] && [[ "$AYA_DOMAIN" != :* ]]; then
  AYA_PUBLIC_BASE_URL="https://${AYA_DOMAIN}"
fi

prompt_if_empty() {
  local var_name="$1"
  local label="$2"
  local default_val="${3:-}"
  local current_val="${!var_name:-}"
  if [ -n "$current_val" ]; then
    return 0
  fi
  if [ ! -t 0 ]; then
    if [ -n "$default_val" ]; then
      printf -v "$var_name" '%s' "$default_val"
      return 0
    fi
    echo "[ERROR] Missing required value for ${label} in non-interactive mode." >&2
    exit 2
  fi
  local reply=""
  if [ -n "$default_val" ]; then
    read -r -p "${label} [${default_val}]: " reply
    reply="${reply:-$default_val}"
  else
    while [ -z "$reply" ]; do
      read -r -p "${label}: " reply
    done
  fi
  printf -v "$var_name" '%s' "$reply"
}

echo "=== Aya Self-Host Day-1 School Bootstrap ==="
prompt_if_empty SCHOOL_TITLE "School name (e.g. Greenwood Public School)"
if [ -z "$SCHOOL_ABB" ]; then
  DEFAULT_ABB="$(printf '%s' "$SCHOOL_TITLE" | awk '{for(i=1;i<=NF && i<=4;i++) printf toupper(substr($i,1,1))}')"
  DEFAULT_ABB="${DEFAULT_ABB:-AYA}"
  prompt_if_empty SCHOOL_ABB "Short school code (2-8 chars)" "$DEFAULT_ABB"
fi
prompt_if_empty SCHOOL_ADDRESS "School city / address" "India"
prompt_if_empty ADMIN_NAME "School Admin full name" "School Admin"
prompt_if_empty ADMIN_EMAIL "School Admin email (used to sign in)"
prompt_if_empty ADMIN_PHONE "School Admin phone (e.g. +919876543210)" "+910000000101"

SCHOOL_PHONE="${SCHOOL_PHONE:-$ADMIN_PHONE}"
SCHOOL_WEBSITE="${SCHOOL_WEBSITE:-${AYA_PUBLIC_BASE_URL:-https://aya.shamik.app}}"

ADMIN_PASS=""
if [ "$PASSWORD_STDIN" = true ]; then
  IFS= read -r ADMIN_PASS || true
elif [ -t 0 ]; then
  while :; do
    read -r -s -p "Admin password (min 8 chars): " ADMIN_PASS
    echo ""
    if [ "${#ADMIN_PASS}" -lt 8 ]; then
      echo "[WARN] Password must be at least 8 characters." >&2
      continue
    fi
    read -r -s -p "Confirm admin password: " ADMIN_PASS_CONFIRM
    echo ""
    if [ "$ADMIN_PASS" != "$ADMIN_PASS_CONFIRM" ]; then
      echo "[WARN] Passwords do not match. Try again." >&2
      continue
    fi
    break
  done
else
  echo "[ERROR] Provide --password-stdin when running non-interactively." >&2
  exit 2
fi

if [ "${#ADMIN_PASS}" -lt 8 ]; then
  echo "[ERROR] Admin password must be at least 8 characters." >&2
  exit 2
fi

# Pass all values safely via environment to a small inline PHP script that
# reads stdin for the password (never exposed in ps/argv) and runs an atomic
# parameterized PDO transaction.
RESULT_OUTPUT="$(
  printf '%s' "$ADMIN_PASS" | dc exec -T \
    -e "BS_SCHOOL_TITLE=${SCHOOL_TITLE}" \
    -e "BS_SCHOOL_ABB=${SCHOOL_ABB}" \
    -e "BS_SCHOOL_DESC=${SCHOOL_DESC}" \
    -e "BS_SCHOOL_ADDRESS=${SCHOOL_ADDRESS}" \
    -e "BS_SCHOOL_PHONE=${SCHOOL_PHONE}" \
    -e "BS_SCHOOL_WEBSITE=${SCHOOL_WEBSITE}" \
    -e "BS_ADMIN_NAME=${ADMIN_NAME}" \
    -e "BS_ADMIN_EMAIL=${ADMIN_EMAIL}" \
    -e "BS_ADMIN_PHONE=${ADMIN_PHONE}" \
    php php -r '
      $password = stream_get_contents(STDIN);
      $password = rtrim($password, "\r\n");
      if (strlen($password) < 8) {
          fwrite(STDERR, "[ERROR] Password must be at least 8 characters.\n");
          exit(2);
      }
      $host = getenv("AYA_DB_HOST") ?: "mysql";
      $port = getenv("AYA_DB_PORT") ?: "3306";
      $name = getenv("AYA_DB_NAME") ?: "aya_production";
      $user = getenv("AYA_DB_USER") ?: "aya";
      $pass = getenv("AYA_DB_PASS") ?: "";
      $sslMode = strtolower(trim((string) (getenv("AYA_DB_SSL_MODE") ?: "disabled")));
      $sslCa = trim((string) (getenv("AYA_DB_SSL_CA") ?: ""));

      $opts = [
          PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
          PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
          PDO::ATTR_EMULATE_PREPARES => false,
      ];
      if ($sslMode !== "" && $sslMode !== "disabled") {
          if ($sslCa !== "") {
              $opts[PDO::MYSQL_ATTR_SSL_CA] = $sslCa;
          }
          $opts[PDO::MYSQL_ATTR_SSL_VERIFY_SERVER_CERT] =
              in_array($sslMode, ["verify_ca", "verify_identity"], true);
      }

      $dsn = sprintf("mysql:host=%s;port=%s;dbname=%s;charset=utf8mb4", $host, $port, $name);
      $pdo = new PDO($dsn, $user, $pass, $opts);

      $email = trim((string) getenv("BS_ADMIN_EMAIL"));
      $adminName = trim((string) getenv("BS_ADMIN_NAME"));
      $adminPhone = trim((string) getenv("BS_ADMIN_PHONE"));
      $schoolTitle = trim((string) getenv("BS_SCHOOL_TITLE"));
      $schoolAbb = strtoupper(substr(preg_replace("/[^A-Za-z0-9]/", "", (string) getenv("BS_SCHOOL_ABB")) ?: "AYA", 0, 12));
      $schoolDesc = trim((string) getenv("BS_SCHOOL_DESC"));
      $schoolAddress = trim((string) getenv("BS_SCHOOL_ADDRESS"));
      $schoolPhone = trim((string) getenv("BS_SCHOOL_PHONE"));
      $schoolWebsite = trim((string) getenv("BS_SCHOOL_WEBSITE"));

      $check = $pdo->prepare("SELECT user_id FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1");
      $check->execute([$email]);
      if ($check->fetch()) {
          fwrite(STDERR, "[ERROR] A user with email {$email} already exists.\n");
          exit(3);
      }

      $parts = preg_split("/\s+/", $adminName) ?: ["School", "Admin"];
      $firstName = $parts[0] ?: "School";
      $lastName = count($parts) > 1 ? implode(" ", array_slice($parts, 1)) : "Admin";
      $adminAbb = strtoupper(substr(preg_replace("/[^A-Za-z]/", "", $firstName . $lastName) ?: "ADM", 0, 3));
      $hash = password_hash($password, PASSWORD_BCRYPT);

      $pdo->beginTransaction();
      try {
          $stmt = $pdo->prepare(
              "INSERT INTO guest_schools
               (title, description, abb, address, phone, website, is_prime, is_deleted, created_by_user_prime_id, date_created, date_modified)
               VALUES (?, ?, ?, ?, ?, ?, 1, 0, NULL, NOW(6), NOW(6))"
          );
          $stmt->execute([$schoolTitle, $schoolDesc, $schoolAbb, $schoolAddress, $schoolPhone, $schoolWebsite]);
          $guestSchoolId = (int) $pdo->lastInsertId();

          $stmt = $pdo->prepare(
              "INSERT INTO prime_schools
               (school_active, guest_school_id, working_hours_start_time, working_hours_end_time, number_of_working_hours, is_deleted, created_by_user_prime_id, date_created, date_modified)
               VALUES (1, ?, \"08:30:00\", \"14:30:00\", 6, 0, NULL, NOW(6), NOW(6))"
          );
          $stmt->execute([$guestSchoolId]);
          $schoolId = (int) $pdo->lastInsertId();

          $stmt = $pdo->prepare(
              "INSERT INTO users
               (profile_id, email, name, phone, country_code, password_hash, user_blocked, user_is, otp_verified, date_created, date_modified)
               VALUES (UUID(), ?, ?, ?, \"+91\", ?, 0, \"school_admin\", 1, NOW(6), NOW(6))"
          );
          $stmt->execute([$email, $adminName, $adminPhone, $hash]);
          $userId = (int) $pdo->lastInsertId();

          $stmt = $pdo->prepare(
              "INSERT INTO prime_users
               (school_id, user_id, primary_account_type, default_account_type, user_abb, first_name, middle_name, last_name, sex, date_of_birth, user_home_rectangle_image, user_home_square_image, is_deleted, created_by_user_prime_id, date_created, date_modified)
               VALUES (?, ?, \"school_admin\", \"school_admin\", ?, ?, \"\", ?, \"other\", \"1990-01-01\", \"\", \"\", 0, NULL, NOW(6), NOW(6))"
          );
          $stmt->execute([$schoolId, $userId, $adminAbb, $firstName, $lastName]);
          $primeId = (int) $pdo->lastInsertId();

          $stmt = $pdo->prepare(
              "INSERT INTO prime_school_admin
               (prime_id, user_sub_account_type, school_id, school_admin_first_name, school_admin_middle_name, school_admin_last_name, school_admin_abb, school_admin_job_title, school_admin_email_address, school_admin_phone_number, is_deleted, school_admin_activate_app, created_by_user_prime_id, date_created, date_modified)
               VALUES (?, \"school_admin\", ?, ?, \"\", ?, ?, \"School Administrator\", ?, ?, 0, 1, ?, NOW(6), NOW(6))"
          );
          $stmt->execute([$primeId, $schoolId, $firstName, $lastName, $adminAbb, $email, $adminPhone, $primeId]);

          $pdo->prepare("UPDATE guest_schools SET created_by_user_prime_id = ? WHERE guest_school_id = ?")->execute([$primeId, $guestSchoolId]);
          $pdo->prepare("UPDATE prime_schools SET created_by_user_prime_id = ? WHERE school_id = ?")->execute([$primeId, $schoolId]);
          $pdo->prepare("UPDATE prime_users SET created_by_user_prime_id = ? WHERE user_prime_id = ?")->execute([$primeId, $primeId]);

          $pdo->commit();
          echo "OK school_id={$schoolId} user_id={$userId} prime_id={$primeId}\n";
      } catch (Throwable $e) {
          $pdo->rollBack();
          fwrite(STDERR, "[ERROR] Bootstrap failed: " . $e->getMessage() . "\n");
          exit(1);
      }
    '
)"

echo ""
echo "[bootstrap] School & initial School Admin created! (${RESULT_OUTPUT})"
echo "  School: ${SCHOOL_TITLE} (${SCHOOL_ABB})"
echo "  Admin:  ${ADMIN_NAME} <${ADMIN_EMAIL}>"

if [ -n "$AYA_PUBLIC_BASE_URL" ]; then
  SIGN_IN_URL="${AYA_PUBLIC_BASE_URL%/}/app/"
  CONNECT_URL="https://aya.shamik.app/app/?server=${AYA_PUBLIC_BASE_URL%/}"
  echo ""
  echo "  Sign in (self-hosted): ${SIGN_IN_URL}"
  echo "  Shared-app connect:    ${CONNECT_URL}"
  if command -v qrencode >/dev/null 2>&1; then
    echo ""
    echo "  School Connect QR (safe to print for staff & parents):"
    qrencode -t ANSIUTF8 "${CONNECT_URL}" || true
  fi
else
  echo ""
  echo "  Sign in (local test):  http://localhost/app/"
fi

echo ""
echo "Next 3 Day-1 steps:"
echo "  1. Sign in with ${ADMIN_EMAIL} and your password."
echo "  2. Import 1 pilot class using UDISE+ / CSV Import."
echo "  3. Open Settings -> Server & Connected Devices to print your School Connect QR."
