# Aya-in-a-Box — Free Forever Self-Hosting & BYO-Cloud Guide

Run your school's own Aya server on any cloud provider (AWS, GCP, Azure, Oracle Cloud, DigitalOcean, Hetzner) or on-premises hardware with full data sovereignty and zero vendor lock-in.

> **Using Gemini, Claude, or Codex to deploy?** Give your agent [`DEPLOY_AGENT.md`](DEPLOY_AGENT.md).
> **Provisioning a VM from CLI?** Copy-paste one-liners for AWS, GCP, Azure, Oracle Cloud, and DigitalOcean are in [`CLOUD_PROVIDERS.md`](CLOUD_PROVIDERS.md).

## Minimum Hardware

- **1–2 GB RAM** Linux VPS (~₹400–₹600/mo), **OCI Always Free ARM64**, or a **Raspberry Pi 4/5**
- Ubuntu 24.04 LTS (amd64 or arm64), 20 GB disk
- Docker Engine + Docker Compose `>= v2.24.0`
- Firewall ports: `22` (SSH, restrict to admin IP), `80` (HTTP), `443` (HTTPS). **Never expose `3306` publicly.**

Memory limits are capped at **768 MiB total** (`512m` MySQL 8.4 + `192m` PHP 8.4-FPM + `64m` Caddy).

## Cloud Provider Quick Mapping (Use Existing Credits)

Every school cloud credit works with the exact same single-VM Docker Compose stack:

| Provider | Recommended VM | Optional Managed MySQL 8.4 | Document Storage (S3-compat) |
|---|---|---|---|
| **AWS** | `t4g.small` (2 GB ARM) | RDS MySQL 8.4 (`db.t4g.micro`) | S3 via `AYA_DMS_S3_*` |
| **GCP** | `e2-small` (2 GB) | Cloud SQL MySQL 8.4 | GCS (S3 HMAC keys) or local disk |
| **Azure** | `Standard_B1ms` / `B2ts v2` (1–2 GB) | Azure MySQL Flexible Server | Local disk (Azure Blob is not S3-native) |
| **Oracle (OCI)** | `VM.Standard.A1.Flex` (Always Free ARM) | Bundled MySQL 8.4 | OCI Object Storage (S3-compat) |
| **DigitalOcean / Hetzner** | `$6–$12/mo` Droplet / `CX22` | Bundled MySQL 8.4 | Spaces / local disk |

For hands-off VM provisioning, see [`CLOUD_PROVIDERS.md`](CLOUD_PROVIDERS.md) and [`cloud-init.yaml`](cloud-init.yaml).
- **GCP note:** Pass `cloud-init.yaml` via metadata key `user-data` (never `startup-script`).
- **OCI Ubuntu note:** OCI Ubuntu images ship with a host `iptables` `REJECT` rule blocking ports `80` and `443` inside the VM even when VCN Security Lists allow them. See [`CLOUD_PROVIDERS.md`](CLOUD_PROVIDERS.md#4-oracle-cloud-oci--vmstandarda1flex-always-free-arm64-2-gb) for the `iptables` + `netfilter-persistent save` fix.

## Quick Start

> **Docker permissions:** Ensure your SSH user is in the `docker` group (`sudo usermod -aG docker "$USER"`) and run setup with `sg docker -c './setup.sh --ghcr'`. **Never** run `sudo ./setup.sh`, or `.env` will be owned by `root`.

### Option A: Fast Pre-Built Images (GHCR, ~20s, recommended for 1–2 GB VMs)

```bash
git clone https://github.com/Shamik07/aya-school.git
cd aya-school/deploy/self-host
./setup.sh --ghcr
# Or pass --domain to configure HTTPS, AYA_PUBLIC_BASE_URL, and CORS in one command:
./setup.sh --ghcr --domain aya.myschool.edu.in
```

Pulls multi-arch (`amd64` + `arm64`) `ghcr.io/shamik07/aya-php` and `ghcr.io/shamik07/aya-gateway` (with the same-origin Flutter Web UI bundled at `/app/`). Pin a release tag with `AYA_IMAGE_TAG` in `.env` (defaults to `latest`).

> **First-release GHCR note:** When GHCR packages (`aya-php`, `aya-gateway`) are first published, GitHub marks them **Private** by default. Repository maintainers must switch both packages to **Public** in GitHub Package Settings before `./setup.sh --ghcr` can pull unauthenticated.

### Option B: Build from Source

```bash
cd aya-school/deploy/self-host
./setup.sh
```

`setup.sh` automatically:
1. Creates `.env` (`0600`) with strong random passwords and auth secrets (and fills in any missing/placeholder secrets on re-runs).
2. Persists `COMPOSE_FILE` in `.env` so subsequent `docker compose up -d` and `docker compose -p aya-selfhost ps` keep `--ghcr` / `--external-db` active.
3. Creates `deploy/self-host/web/` and `deploy/self-host/certs/`, starts MySQL 8.4, PHP 8.4-FPM, and Caddy, and runs pending migrations.
4. Prints your health check URL (`http://localhost/api/v1/health` by default, or `https://<AYA_DOMAIN>/api/v1/health` when a real domain is configured) and `docker compose -p aya-selfhost ps`.

> **Evaluation demo warning (`--with-demo`):** Pass `AYA_ENV=staging ./setup.sh --with-demo` (or `--allow-prod-demo` to override the production guard) **only** on throwaway test servers. It sets `AYA_SEED_DEMO=true` before initial database creation, seeding synthetic `Aya Demo Academy` accounts (including `founder.main@aya.example.test` / `AyaDemo!2026`). Flipping `AYA_SEED_DEMO=false` later does **not** delete already-seeded demo accounts.

### Option C: External Managed MySQL 8.4 (RDS / Cloud SQL / Azure MySQL)

1. Copy `.env.example` to `.env` (`cp .env.example .env && chmod 600 .env`) and set `AYA_DB_HOST`, `AYA_DB_PORT=3306`, `AYA_DB_NAME`, `AYA_DB_USER`, `AYA_DB_PASS`, and `AYA_AUTH_SECRET=$(openssl rand -hex 24)` (`>= 32` bytes). (`setup.sh --external-db` refuses to run without an existing `.env` containing all five non-placeholder values.)
2. If your managed database enforces TLS (`require_secure_transport=ON` on AWS RDS or Azure MySQL), copy its CA PEM bundle to `deploy/self-host/certs/<ca-bundle>.pem` (mounted into PHP at `/etc/aya/certs/<ca-bundle>.pem`) and configure:
   ```env
   AYA_DB_SSL_MODE=verify_ca
   AYA_DB_SSL_CA=/etc/aya/certs/<ca-bundle>.pem
   ```
   *(Supported modes: `disabled`, `preferred`, `required`, `verify_ca`, `verify_identity`. Both `verify_ca` and `verify_identity` require a readable `AYA_DB_SSL_CA` file.)*
3. Start Aya:
   ```bash
   ./setup.sh --ghcr --external-db --domain aya.myschool.edu.in   # or ./setup.sh --external-db
   ```
4. If the managed database is empty, load the baseline schema **first**, apply migrations, and verify `schema_migrations` (note that `/api/v1/health` returns `200 ok` even on an empty DB):
   ```bash
   mysql --ssl-mode=VERIFY_CA --ssl-ca=./certs/<ca-bundle>.pem \
     -h "$AYA_DB_HOST" -P "${AYA_DB_PORT:-3306}" -u "$AYA_DB_USER" -p "$AYA_DB_NAME" \
     < ../../stacks/db/mysql/schema/00_baseline_structure.sql
   ./migrate.sh --external-db
   mysql --ssl-mode=VERIFY_CA --ssl-ca=./certs/<ca-bundle>.pem \
     -h "$AYA_DB_HOST" -P "${AYA_DB_PORT:-3306}" -u "$AYA_DB_USER" -p "$AYA_DB_NAME" \
     -e 'SELECT COUNT(*) FROM schema_migrations;'
   docker compose -p aya-selfhost ps
   ```
   *(Baseline schema path is `../../stacks/db/mysql/schema/00_baseline_structure.sql` from `deploy/self-host/`. If your managed MySQL does not use TLS, omit `--ssl-mode`/`--ssl-ca`.)*

## Using a Real Domain (Automatic HTTPS)

1. Point a DNS `A` record for your domain to the VM's public IPv4 and confirm propagation before restarting Caddy:
   ```bash
   dig +short aya.myschool.edu.in A
   ```
   - **Cloudflare DNS:** Use **Grey-cloud (DNS Only)** while Caddy provisions its initial Let's Encrypt certificate, or set Cloudflare SSL/TLS to **Full (Strict)** (never *Flexible*).
2. Edit `deploy/self-host/.env`:

   ```env
   # Bare hostname only — never include https:// or a trailing /
   AYA_DOMAIN=aya.myschool.edu.in
   # Used in DMS verification QR links & fee receipts (defaults to https://<AYA_DOMAIN>)
   AYA_PUBLIC_BASE_URL=https://aya.myschool.edu.in
   AYA_SERVER_NAME=My Aya School
   # Comma-separated origins (no spaces). Include https://aya.shamik.app if users open the hosted Web app against your API.
   AYA_ALLOWED_ORIGINS=https://aya.myschool.edu.in,https://aya.shamik.app
   AYA_SEED_DEMO=false
   AYA_PAIRING_ENABLED=true
   AYA_PAIRING_TTL_SECONDS=300
   ```

3. Apply changes in `deploy/self-host/` (`COMPOSE_FILE` in `.env` keeps `--ghcr` / `--external-db` active):
   ```bash
   docker compose up -d
   ```

- **HTTPS requirement:** Aya Web and release Mobile/Desktop clients require `https://` for real servers. Plain `http://` is allowed automatically only for loopback/emulator addresses (`localhost`, `127.0.0.1`, `10.0.2.2`, `[::1]`), and native clients offer an explicit opt-in toggle only for private LAN (`RFC1918` / `.local`) testing. Public `http://` servers are always rejected.
- When the web UI bundle is present (automatic in `compose.ghcr.yaml`, or copied into `deploy/self-host/web/`), `/` redirects to `/app/` and talks to `/api/v1/*` on the same domain with zero CORS config.

## Optional S3-Compatible Document Storage (Path-Style Rules)

`stacks/backend/php/src/Storage/S3CompatibleStorageAdapter.php` generates **path-style** URLs (`<endpoint>/<bucket>/<key>`) and signs requests with `<date>/<region>/s3/aws4_request`. Never include the bucket name inside `AYA_DMS_S3_ENDPOINT`.

- **AWS S3:** Set the regional path-style endpoint `AYA_DMS_S3_ENDPOINT=https://s3.<region>.amazonaws.com` (for example `https://s3.ap-south-1.amazonaws.com`) and explicit `AYA_DMS_S3_REGION=<region>` (for example `ap-south-1`). **Never** use `auto` for AWS S3.
- **Cloudflare R2:** `AYA_DMS_S3_ENDPOINT=https://<account-id>.r2.cloudflarestorage.com`, `AYA_DMS_S3_REGION=auto`.
- **OCI Object Storage:** `AYA_DMS_S3_ENDPOINT=https://<namespace>.compat.objectstorage.<region>.oraclecloud.com`, `AYA_DMS_S3_REGION=<region>`.

## Day-1 Onboarding (`AYA_SEED_DEMO=false`)

When `AYA_SEED_DEMO=false` (the production default), the database starts with **zero schools and zero users**. Public self-registration only creates pending adult requests for an existing `school_id`, so bootstrap your first school and initial `school_admin` once before signing in:

### Recommended: Guided Bootstrap Script (`./bootstrap-school.sh`)

```bash
./bootstrap-school.sh
```

The script prompts for your school name, short code, admin name/email/phone, and password (hidden input), runs an atomic parameterized PDO transaction inside the running `php` container (works with both bundled MySQL and `--external-db` with TLS), and prints your sign-in URL and **School Connect QR** link.

For unattended or AI-agent deployments, pass flags and `--password-stdin`:

```bash
printf '%s\n' "$ADMIN_PASSWORD" | ./bootstrap-school.sh \
  --school "My Aya School" \
  --abb "MAS" \
  --address "Pune, Maharashtra" \
  --admin-name "School Admin" \
  --email "admin@myschool.edu.in" \
  --phone "+910000000101" \
  --password-stdin
```

<details>
<summary>Manual SQL fallback (if you prefer running raw SQL directly)</summary>

1. Generate a bcrypt password hash using the running `php` container:
   ```bash
   docker compose exec -T php php -r 'echo password_hash("CHANGE_ME_STRONG_PASSWORD", PASSWORD_BCRYPT) . "\n";'
   ```
2. Replace the school/admin placeholders and run the transactional SQL bootstrap inside a **single-quoted `<<'SQL'` heredoc** (so bash does not expand `$2y$` in the bcrypt hash):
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
3. Sign in at `https://aya.myschool.edu.in/app/` with `admin@myschool.edu.in` and your chosen password.

</details>

## Connecting Web, Desktop, Android & iOS Clients

Anyone in your school can connect from Aya's shared **Web (`https://aya.shamik.app/app/`), Desktop (macOS/Linux/Windows), Android, or iOS** apps without rebuilding clients:

1. **Web app:** Open `https://aya.shamik.app/app/?server=https://aya.myschool.edu.in` (printed automatically by `./setup.sh`), or tap **School server** on the Sign-In screen (or **Settings -> Server & Connected Devices**). Ensure `https://aya.shamik.app` is in `AYA_ALLOWED_ORIGINS` (comma-separated, e.g. `https://aya.myschool.edu.in,https://aya.shamik.app`).
2. **Android, iOS & Desktop apps:** Scan the **School Connect QR** (`https://aya.shamik.app/app/?server=...` or `aya://connect?server=...`), paste the connect link, or enter `https://aya.myschool.edu.in` under **School server**.

### School Connect QR vs One-Time Login QR

- **School Connect QR (reusable, safe to print/share):** Encodes only your server URL (`?server=https://...`). Safe for notice boards, brochures, and parent WhatsApp groups. Users still sign in with their own account.
- **One-Time Login / Pairing QR (short-lived, single-use):** Encodes the server URL plus a single-use cryptographic token in the URL fragment (`#/?server=...&pair=<token>` on Web; `aya://connect?server=...#pair=<token>` on native) so the token is never sent in HTTP query logs or `Referer` headers. Expires in `AYA_PAIRING_TTL_SECONDS` (default `300`s, clamped `60–900`s) and can be generated from **Settings -> Server & Connected Devices -> Link Another Device** (or by school admins for in-person onboarding). **Never post One-Time Login QRs in group chats or public posters.**

### Shared-App Binary Caveats

- **Push notifications (FCM):** Prebuilt store binaries carry Aya's Firebase sender ID. Self-hosted servers run with `AYA_FCM_ENABLED=false` by default (unless you build your own client binary with your own Firebase config).
- **Google Sign-In (OIDC):** Requires matching Google OAuth client IDs (`AYA_GOOGLE_OIDC_CLIENT_ID`). Password login and One-Time Pairing QR work everywhere out of the box.

## Upgrading

```bash
git pull
./setup.sh --ghcr   # or ./setup.sh
```

Existing `.env` secrets and `aya_mysql_data` / `aya_dms_data` volumes are preserved. Only new SQL migrations are applied.

## Full Backup & Expiring-Credits Exit

```bash
./export-school.sh
```

Creates a timestamped `./exports/aya-export-YYYYMMDD-HHMMSS.tar.gz` containing:
- `database.sql` (consistent MySQL dump)
- `dms.tar.gz` (all uploaded school documents)
- `.sha256` checksum file (relative filename, compatible with `./restore-school.sh`)

**Nightly backup cron snippet** (add via `crontab -e`):

```cron
0 2 * * * /opt/aya/deploy/self-host/export-school.sh >> /var/log/aya-export.log 2>&1
```

> **External DB & S3 backup limitations:** `export-school.sh` and `restore-school.sh` require the bundled `mysql` container and local DMS disk storage (`/var/lib/aya/dms`). When using `--external-db` or `AYA_DMS_STORAGE_DRIVER=s3`, both scripts exit with an explicit reminder because:
> - Managed MySQL databases must be backed up and restored using `mysqldump -h "$AYA_DB_HOST"` or your cloud provider's automated RDS / Cloud SQL / Azure snapshots.
> - S3 / R2 / OCI Object Storage files live outside `/var/lib/aya/dms` and must be protected with bucket versioning and `aws s3 sync` / `rclone` backups.

Cloud credits usually expire after 12 months. Schedule `export-school.sh` nightly via cron and move cleanly to any ₹400–₹600/mo VPS or `aya.shamik.app` before credits run out.

## Optional `aya` CLI

For faster diagnostics, health checks, OpenAPI discovery, and an interactive status dashboard, install the optional single-binary `aya` CLI (zero Rust required once `aya-cli-v0.3.1` is published on `Shamik07/aya-school`):

```bash
curl -fsSL https://aya.shamik.app/install.sh | sh
# or from a local checkout: cargo install --path tools/aya-cli --locked

aya doctor --dir .
aya health --url https://aya.myschool.edu.in
aya up --dir . --ghcr --domain aya.myschool.edu.in
aya api list --tag Attendance
aya tui --url https://aya.myschool.edu.in
```

Pass `--json` to any non-TUI command for pure machine-readable output. See [`../../tools/aya-cli/README.md`](../../tools/aya-cli/README.md).
