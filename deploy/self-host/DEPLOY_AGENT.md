# Aya School — Agent Deployment Runbook (`DEPLOY_AGENT.md`)

Use this file when a human asks an AI coding agent (Gemini, Claude, Codex, etc.) to deploy **Aya School** on their cloud account (AWS, GCP, Azure, Oracle Cloud, DigitalOcean, Hetzner, or a bare Ubuntu VPS).

## Goal

Deploy a single, self-contained **Aya-in-a-Box** instance serving:
- `https://<DOMAIN>/api/v1/health` -> HTTP `200` JSON health payload (`"status":"ok"`)
- `https://<DOMAIN>/app/` -> Flutter Web app (same-origin, zero CORS issues)
- Automatic HTTPS via Caddy on ports `80` and `443`

Do **not** rewrite Aya into Kubernetes, Lambda, Cloud Run, App Service, or Terraform modules. A school of up to 2,000 students runs cleanly on one small Ubuntu VM.

## Fast Path (5 Steps)

1. **Ask missing inputs once** (cloud provider / SSH host, domain name, bundled vs managed MySQL, demo seed yes/no).
2. **Provision one Ubuntu 24.04 VM** (2 GB RAM recommended; open TCP `22`, `80`, `443` only — never `3306`) and install Docker.
3. **Start Aya:** `cd /opt/aya/deploy/self-host && sg docker -c './setup.sh --ghcr --domain <DOMAIN>'` (omit `--domain` for initial local/IP testing).
4. **Bootstrap first school & admin:** Pipe password to `./bootstrap-school.sh --password-stdin` (skip only for throwaway `--with-demo` evaluation servers).
5. **Verify & hand back:** Confirm `https://<DOMAIN>/api/v1/health` (`"status":"ok"`) and `/app/` (`HTTP 200`), then return the sign-in URL and **School Connect QR** link.

Detailed steps and cloud-provider edge cases follow below.

## Required Inputs (Ask the Human Once If Missing)

1. Target cloud provider (and confirm their CLI is authenticated, or SSH host/key for an existing VPS).
2. Domain name (optional for first test; required for automatic HTTPS, e.g. `aya.myschool.edu.in`).
3. Whether to seed synthetic demo data (`--with-demo` / `AYA_SEED_DEMO=true` **only** for throwaway evaluation servers; default `false` for real schools).
4. Whether to use bundled MySQL 8.4 (default, simplest) or an existing managed MySQL 8.4 endpoint (`AYA_DB_HOST`).

## Step 1: Provision One Ubuntu VM

Specs:
- OS: **Ubuntu 24.04 LTS** (`amd64` or `arm64`)
- Size: **2 vCPU / 2 GB RAM / 20 GB SSD** (minimum `1 GB RAM`)
  - AWS: `t4g.small` | GCP: `e2-small` | Azure: `Standard_B1ms` or `Standard_B2ts v2` | OCI: `VM.Standard.A1.Flex` | DO/Hetzner: `$6–$12/mo` / `CX22`
- Firewall / Security Group:
  - Allow inbound `TCP 22` (restrict to operator IP when possible)
  - Allow inbound `TCP 80` and `TCP 443` from `0.0.0.0/0`
  - **Never** open `TCP 3306` publicly
- **Copy-paste CLI one-liners (AWS, GCP, Azure, OCI, DigitalOcean):** see [`CLOUD_PROVIDERS.md`](CLOUD_PROVIDERS.md).
- **Important provider traps:**
  - **GCP:** Pass `deploy/self-host/cloud-init.yaml` via metadata key `user-data` (never `startup-script`, which executes as raw bash and ignores `#cloud-config`).
  - **Oracle Cloud (OCI):** OCI Ubuntu images include a host `iptables` `REJECT` rule that blocks TCP `80` and `443` inside the VM even when VCN Security Lists allow them. Apply the `iptables` + `netfilter-persistent save` fix documented in [`CLOUD_PROVIDERS.md`](CLOUD_PROVIDERS.md#4-oracle-cloud-oci--vmstandarda1flex-always-free-arm64-2-gb) immediately after SSH.

## Step 2: Install Docker & Clone Aya

On the VM (skip if `cloud-init.yaml` already installed Docker and cloned `/opt/aya`):

```bash
curl -fsSL https://get.docker.com | sh
sudo systemctl enable --now docker
sudo usermod -aG docker "$USER"
sudo mkdir -p /opt/aya && sudo chown "$USER":"$USER" /opt/aya
git clone --depth 1 https://github.com/Shamik07/aya-school.git /opt/aya
cd /opt/aya/deploy/self-host
```

## Step 3: Start Aya

Run `setup.sh` through `sg docker -c '...'` so the new `docker` group applies immediately without needing to log out, and **never** run `sudo ./setup.sh` (running with `sudo` makes `.env` owned by `root` and breaks later non-root edits/migrations):

**Preferred (fast pre-built multi-arch GHCR images, ~20s, low RAM, includes `/app/`):**

```bash
sg docker -c './setup.sh --ghcr'
# Or configure your custom domain & HTTPS in a single command:
sg docker -c './setup.sh --ghcr --domain <DOMAIN>'
```

> **Image pinning (`AYA_IMAGE_TAG`):** Pin a release tag via `AYA_IMAGE_TAG` in `.env` (defaults to `latest`) for reproducible upgrades.
>
> **GHCR package visibility note:** On the very first repository release, GitHub Container Registry sets new packages (`aya-php`, `aya-gateway`) to **Private** by default. Before `./setup.sh --ghcr` works unauthenticated on third-party servers, the repository owner must toggle both packages from **Private -> Public** in GitHub Package Settings.

**Fallback (builds PHP container locally; no `/app/` unless `deploy/self-host/web/` is populated):**

```bash
sg docker -c './setup.sh'
```

**Throwaway demo evaluation only (`--with-demo`):**

```bash
sg docker -c 'AYA_ENV=staging ./setup.sh --ghcr --with-demo'
```

> **Demo seed warning (`--with-demo`):** `--with-demo` seeds synthetic `Aya Demo Academy` accounts (including `founder.main@aya.example.test` / `AyaDemo!2026`) on first empty database initialization. `setup.sh` refuses `--with-demo` when effective `AYA_ENV=production` unless `AYA_ENV=staging` or `--allow-prod-demo` is passed. Flipping `AYA_SEED_DEMO=false` later in `.env` does **not** delete already-seeded demo accounts. Never pass `--with-demo` on a production school server.

**Optional managed MySQL 8.4 (AWS RDS / GCP Cloud SQL / Azure MySQL Flexible Server):**
1. Create `/opt/aya/deploy/self-host/.env` (`cp .env.example .env && chmod 600 .env`) with `AYA_DB_HOST`, `AYA_DB_PORT=3306`, `AYA_DB_NAME`, `AYA_DB_USER`, `AYA_DB_PASS`, and `AYA_AUTH_SECRET=$(openssl rand -hex 24)` (`>= 32` bytes). (`setup.sh --external-db` refuses to run without an existing `.env` containing all five non-placeholder values.)
2. For managed MySQL requiring TLS (`require_secure_transport=ON`, e.g. AWS RDS or Azure MySQL), place the provider CA PEM bundle in `/opt/aya/deploy/self-host/certs/<ca-bundle>.pem` (mounted read-only into PHP at `/etc/aya/certs/<ca-bundle>.pem`) and set in `.env`:
   ```env
   AYA_DB_SSL_MODE=verify_ca
   AYA_DB_SSL_CA=/etc/aya/certs/<ca-bundle>.pem
   ```
   *(Supported `AYA_DB_SSL_MODE` values: `disabled`, `preferred`, `required`, `verify_ca`, `verify_identity`. `verify_ca` and `verify_identity` require a readable `AYA_DB_SSL_CA` file.)*
3. Start the stack (`setup.sh` persists `COMPOSE_FILE=...` into `.env` so subsequent `docker compose up -d` and `docker compose -p aya-selfhost ps` keep `--ghcr` and `--external-db` active):
   ```bash
   sg docker -c './setup.sh --ghcr --external-db --domain <DOMAIN>'   # or './setup.sh --external-db'
   ```
4. If the managed database is empty, load the baseline schema **first**, run migrations, and verify `schema_migrations` (`/api/v1/health` returns `200 ok` even on an empty DB, so always verify `schema_migrations` count):
   ```bash
   mysql --ssl-mode=VERIFY_CA --ssl-ca=/opt/aya/deploy/self-host/certs/<ca-bundle>.pem \
     -h "$AYA_DB_HOST" -P "${AYA_DB_PORT:-3306}" -u "$AYA_DB_USER" -p "$AYA_DB_NAME" \
     < /opt/aya/stacks/db/mysql/schema/00_baseline_structure.sql
   ./migrate.sh --external-db
   mysql --ssl-mode=VERIFY_CA --ssl-ca=/opt/aya/deploy/self-host/certs/<ca-bundle>.pem \
     -h "$AYA_DB_HOST" -P "${AYA_DB_PORT:-3306}" -u "$AYA_DB_USER" -p "$AYA_DB_NAME" \
     -e 'SELECT COUNT(*) FROM schema_migrations;'
   ```
   *(Use `stacks/db/mysql/schema/00_baseline_structure.sql`, never `schema.sql`. If your managed MySQL does not require TLS, omit `--ssl-mode`/`--ssl-ca`. You can also apply `stacks/db/mysql/migrations/*.sql` in sorted order directly with `mysql`.)*

## Step 4: Configure Domain & Automatic HTTPS (When Domain Is Provided)

1. Create a DNS `A` record pointing `<DOMAIN>` to the VM's public IPv4, and verify propagation **before** restarting Caddy:
   ```bash
   dig +short <DOMAIN> A
   ```
   Confirm the returned IP matches the VM's public IPv4.
   - **Cloudflare DNS users:** Keep the record **Grey-cloud (DNS Only)** while Caddy obtains its initial Let's Encrypt certificate, or set Cloudflare SSL/TLS mode to **Full (Strict)** (never *Flexible*, which causes redirect loops).
2. Update `/opt/aya/deploy/self-host/.env` (preserve existing generated passwords and `AYA_AUTH_SECRET`):
   - **Bare hostname rule:** `AYA_DOMAIN=<DOMAIN>` must be a bare hostname only (e.g. `AYA_DOMAIN=aya.myschool.edu.in` — **no** `https://`, **no** trailing `/`).
   - `AYA_PUBLIC_BASE_URL=https://<DOMAIN>` *(used for DMS verification QR links and fee receipt links so they do not fall back to `https://aya.shamik.app`)*
   - `AYA_SERVER_NAME=<School Display Name>` *(shown in client connection confirmation sheets)*
   - `AYA_ALLOWED_ORIGINS=https://<DOMAIN>,https://aya.shamik.app` *(comma-separated, no spaces; include `https://aya.shamik.app` so users can connect from the hosted Web app as well as same-origin `/app/`)*
   - `AYA_SEED_DEMO=false`
   - `AYA_PAIRING_ENABLED=true` and `AYA_PAIRING_TTL_SECONDS=300` *(clamped `60–900`s)*
3. Restart the stack in `/opt/aya/deploy/self-host/` (`COMPOSE_FILE` in `.env` preserves `--ghcr` / `--external-db` automatically):
   ```bash
   docker compose up -d
   ```

> **HTTPS & Client Connection Notes:**
> - **HTTPS required:** Shared Web, Desktop, Android, and iOS clients require `https://` for production servers (`http://` is allowed automatically only for loopback/emulator, or via an explicit native-only private-LAN toggle).
> - **Connecting clients:** Users can open `https://aya.shamik.app/app/?server=https://<DOMAIN>`, scan the **School Connect QR** (reusable, server origin only, safe to share), or enter `https://<DOMAIN>` under **School server** / **Settings -> Server & Connected Devices**.
> - **One-Time Login QR vs School Connect QR:** One-Time Login QRs use the URL fragment (`#/?server=...&pair=<token>` on Web; `aya://connect?server=...#pair=<token>` on native), are short-lived and single-use, and must never be posted publicly.
> - **Shared-app caveats:** Prebuilt store binaries carry Aya's Firebase sender ID (`AYA_FCM_ENABLED=false` on self-host unless building custom clients), and Google OIDC requires matching `AYA_GOOGLE_OIDC_CLIENT_ID`. Password login and One-Time Pairing QR work everywhere.

## Step 5: Optional S3-Compatible Document Storage

`stacks/backend/php/src/Storage/S3CompatibleStorageAdapter.php` constructs **path-style** URLs (`<endpoint>/<bucket>/<key>`) and signs requests with `<date>/<region>/s3/aws4_request`. Never include the bucket name inside `AYA_DMS_S3_ENDPOINT`.

Set in `.env`:

```env
AYA_DMS_STORAGE_DRIVER=s3
AYA_DMS_S3_ENDPOINT=https://s3.<region>.amazonaws.com
AYA_DMS_S3_BUCKET=<bucket-name>
AYA_DMS_S3_REGION=<region>
AYA_DMS_S3_ACCESS_KEY=<access-key>
AYA_DMS_S3_SECRET_KEY=<secret-key>
```

Provider rules:
- **AWS S3:** **Must** use the regional path-style endpoint `https://s3.<region>.amazonaws.com` (e.g. `https://s3.ap-south-1.amazonaws.com`) and explicit `AYA_DMS_S3_REGION=<region>` (e.g. `ap-south-1`). **Never** set `AYA_DMS_S3_REGION=auto` for AWS S3.
- **Cloudflare R2:** `AYA_DMS_S3_ENDPOINT=https://<account-id>.r2.cloudflarestorage.com` and `AYA_DMS_S3_REGION=auto`.
- **OCI Object Storage:** `AYA_DMS_S3_ENDPOINT=https://<namespace>.compat.objectstorage.<region>.oraclecloud.com` and `AYA_DMS_S3_REGION=<region>`.

## Step 6: Verify Deployment (Mandatory Checks)

Run and report the exact output to the human:

```bash
cd /opt/aya/deploy/self-host
docker compose -p aya-selfhost ps
docker compose exec -T gateway wget -qO- http://127.0.0.1:2020/healthz | grep -qx ok
```

Then run the HTTP/HTTPS check matching `AYA_DOMAIN`:

- **Only when `AYA_DOMAIN=:80` (local LAN/IP test mode):**
  ```bash
  curl -fsS http://127.0.0.1/api/v1/health | grep -q '"status":"ok"'
  ```
- **When `AYA_DOMAIN` is a real hostname (always check `https://<DOMAIN>/api/v1/health`, never `http://127.0.0.1` — Caddy redirects `:80` to HTTPS):**
  ```bash
  curl -fsS "https://<DOMAIN>/api/v1/health" | grep -q '"status":"ok"'
  curl -sI "https://<DOMAIN>/app/" | head -n 5
  ```

Pass criteria:
- `php` and `gateway` (and `mysql` if bundled) are `Up` / `healthy`.
- Internal gateway check returns `ok` on `http://127.0.0.1:2020/healthz`.
- `/api/v1/health` returns HTTP `200` with `"status":"ok"`.
- `/app/` returns HTTP `200` (with `--ghcr` or a web build in `deploy/self-host/web/`).

## Step 7: Day-1 Post-Deploy Onboarding (`AYA_SEED_DEMO=false`)

When `AYA_SEED_DEMO=false`, the database starts with **zero schools and zero users**. Public self-registration (`POST /api/v1/auth/register`) only creates pending adult requests against an existing `school_id` awaiting `school_admin`/`principal` approval (`aya_registration_requests`), so bootstrap the first school and initial `school_admin` once before logging in.

### Preferred (Automated / Zero-Quoting-Risk): `./bootstrap-school.sh`

Run `./bootstrap-school.sh` non-interactively with `--password-stdin` (reads the password from stdin so it never appears in process args, executes an atomic parameterized PDO transaction inside the `php` container, and works for both bundled MySQL and `--external-db` with TLS):

```bash
printf '%s\n' "$ADMIN_PASSWORD" | ./bootstrap-school.sh \
  --school "My Aya School" \
  --abb "MAS" \
  --address "School Address" \
  --admin-name "School Admin" \
  --email "admin@myschool.edu.in" \
  --phone "+910000000101" \
  --password-stdin
```

### Fallback (Manual SQL)

1. Generate a bcrypt password hash using the running `php` container:
   ```bash
   ADMIN_HASH=$(docker compose exec -T php php -r 'echo password_hash("CHANGE_ME_STRONG_PASSWORD", PASSWORD_BCRYPT) . "\n";')
   ```
2. Edit the placeholders (`My Aya School`, `MAS`, admin email/phone/name) and run the transactional SQL bootstrap via a **single-quoted `<<'SQL'` heredoc** (so `$2y$` in the bcrypt hash is never expanded by bash; pass the hash via a MySQL user variable or paste inside single quotes):
   ```bash
   docker compose exec -T mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --protocol=socket -uroot --default-character-set=utf8mb4 "$MYSQL_DATABASE"' <<'SQL'
   START TRANSACTION;

   SET @admin_hash := '$2y$10$REPLACE_WITH_HASH_FROM_STEP_1';

   INSERT INTO `guest_schools` (
     `title`, `description`, `abb`, `address`, `phone`, `website`,
     `is_prime`, `is_deleted`, `created_by_user_prime_id`, `date_created`, `date_modified`
   ) VALUES (
     'My Aya School', 'Primary & Secondary Campus', 'MAS',
     'School Address', '+910000000100', 'https://aya.myschool.edu.in',
     1, 0, NULL, NOW(6), NOW(6)
   );
   SET @guest_school_id := LAST_INSERT_ID();

   INSERT INTO `prime_schools` (
     `school_active`, `guest_school_id`, `working_hours_start_time`, `working_hours_end_time`,
     `number_of_working_hours`, `is_deleted`, `created_by_user_prime_id`, `date_created`, `date_modified`
   ) VALUES (
     1, @guest_school_id, '08:30:00', '14:30:00', 6, 0, NULL, NOW(6), NOW(6)
   );
   SET @school_id := LAST_INSERT_ID();

   INSERT INTO `users` (
     `profile_id`, `email`, `name`, `phone`, `country_code`,
     `password_hash`, `user_blocked`, `user_is`, `otp_verified`, `date_created`, `date_modified`
   ) VALUES (
     UUID(), 'admin@myschool.edu.in', 'School Admin', '+910000000101', '+91',
     @admin_hash, 0, 'school_admin', 1, NOW(6), NOW(6)
   );
   SET @user_id := LAST_INSERT_ID();

   INSERT INTO `prime_users` (
     `school_id`, `user_id`, `primary_account_type`, `default_account_type`,
     `user_abb`, `first_name`, `middle_name`, `last_name`, `sex`, `date_of_birth`,
     `user_home_rectangle_image`, `user_home_square_image`, `is_deleted`, `created_by_user_prime_id`,
     `date_created`, `date_modified`
   ) VALUES (
     @school_id, @user_id, 'school_admin', 'school_admin',
     'ADM', 'School', '', 'Admin', 'other', '1990-01-01',
     '', '', 0, NULL, NOW(6), NOW(6)
   );
   SET @prime_id := LAST_INSERT_ID();

   INSERT INTO `prime_school_admin` (
     `prime_id`, `user_sub_account_type`, `school_id`,
     `school_admin_first_name`, `school_admin_middle_name`, `school_admin_last_name`, `school_admin_abb`,
     `school_admin_job_title`, `school_admin_email_address`, `school_admin_phone_number`,
     `is_deleted`, `school_admin_activate_app`, `created_by_user_prime_id`, `date_created`, `date_modified`
   ) VALUES (
     @prime_id, 'school_admin', @school_id,
     'School', '', 'Admin', 'ADM',
     'School Administrator', 'admin@myschool.edu.in', '+910000000101',
     0, 1, @prime_id, NOW(6), NOW(6)
   );

   UPDATE `guest_schools` SET `created_by_user_prime_id` = @prime_id WHERE `guest_school_id` = @guest_school_id;
   UPDATE `prime_schools` SET `created_by_user_prime_id` = @prime_id WHERE `school_id` = @school_id;
   UPDATE `prime_users` SET `created_by_user_prime_id` = @prime_id WHERE `user_prime_id` = @prime_id;

   COMMIT;
   SQL
   ```
   *(For `--external-db`, run the exact same SQL block via `mysql -h "$AYA_DB_HOST" ... "$AYA_DB_NAME"`.)*
3. Open `https://<DOMAIN>/app/`, sign in with `admin@myschool.edu.in` and your chosen password, and create classes, divisions, staff, and teachers (or approve pending registrations).

## Backups & Limitations

- **Bundled MySQL + Local DMS:** `./export-school.sh` creates `./exports/aya-export-YYYYMMDD-HHMMSS.tar.gz` (`database.sql`, `dms.tar.gz`, and relative `.sha256`).
- **Nightly backup cron snippet** (run `crontab -e` as the user in the `docker` group):
  ```cron
  0 2 * * * /opt/aya/deploy/self-host/export-school.sh >> /var/log/aya-export.log 2>&1
  ```
- **External DB / S3 limitations:** `export-school.sh` and `restore-school.sh` intentionally refuse to run silently when `--external-db` or `AYA_DMS_STORAGE_DRIVER=s3` is active:
  - External managed MySQL must be backed up/restored with `mysqldump -h "$AYA_DB_HOST"` or your cloud provider's automated RDS/Cloud SQL/Azure snapshots.
  - S3/R2/OCI documents are not stored in `/var/lib/aya/dms`; enable bucket versioning and back up your bucket separately (e.g. `aws s3 sync` / `rclone`).

## Hard Safety Rules for Agents

- **Never** delete, overwrite, or commit `.env`, `aya_mysql_data`, `aya_dms_data`, or `certs/*.pem`.
- **Never** run `docker compose down -v` or `docker system prune -a` on an active school server.
- **Never** expose port `3306` publicly.
- **Never** print secret values (`MYSQL_ROOT_PASSWORD`, `AYA_DB_PASS`, `AYA_AUTH_SECRET`, S3 keys) back into chat logs.
- Remind the human about **backups** (`./export-school.sh` via nightly cron) and **expiring cloud credits** (usually 12 months).

## Optional `aya` CLI (`--json` Agent Interface)

If the optional `aya` CLI is installed (`curl -fsSL https://aya.shamik.app/install.sh | sh` after public `aya-cli-v0.3.1` release, or `cargo install --path tools/aya-cli --locked` from source), prefer its structured `--json` commands for diagnostics and verification:

```bash
aya doctor --dir /opt/aya/deploy/self-host --json
aya health --url "https://<DOMAIN>" --wait-secs 60 --json
aya status --project aya-selfhost --json
aya up --dir /opt/aya/deploy/self-host --ghcr --domain "<DOMAIN>" --dry-run --json
aya api list --tag Attendance --json
```

See [`../../tools/aya-cli/README.md`](../../tools/aya-cli/README.md) for exit codes (`0` ok, `1` check/HTTP fail, `2` usage/safety refusal), `--form`, and `--out`.
