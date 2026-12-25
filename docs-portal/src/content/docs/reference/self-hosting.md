---
title: Self-Hosting (Aya-in-a-Box)
description: Free-forever Docker Compose self-hosting and BYO-Cloud guide for AWS, GCP, Azure, Oracle Cloud, DigitalOcean, Hetzner, or on-prem servers.
---

Run your school's own Aya server on any cloud provider (AWS, GCP, Azure, Oracle Cloud, DigitalOcean, Hetzner) or on-premises hardware with full data sovereignty and zero vendor lock-in.

> **Using Gemini, Claude, or Codex to deploy?** Give your agent [`DEPLOY_AGENT.md`](https://github.com/Shamik07/aya-school/blob/main/deploy/self-host/DEPLOY_AGENT.md).
> **Provisioning a VM from CLI?** Copy-paste one-liners for AWS, GCP, Azure, Oracle Cloud, and DigitalOcean are in [`CLOUD_PROVIDERS.md`](https://github.com/Shamik07/aya-school/blob/main/deploy/self-host/CLOUD_PROVIDERS.md).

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

For hands-off VM provisioning, see [`CLOUD_PROVIDERS.md`](https://github.com/Shamik07/aya-school/blob/main/deploy/self-host/CLOUD_PROVIDERS.md) and [`cloud-init.yaml`](https://github.com/Shamik07/aya-school/blob/main/deploy/self-host/cloud-init.yaml).
- **GCP note:** Pass `cloud-init.yaml` via metadata key `user-data` (never `startup-script`).
- **OCI Ubuntu note:** OCI Ubuntu images ship with a host `iptables` `REJECT` rule blocking ports `80` and `443` inside the VM even when VCN Security Lists allow them. See [`CLOUD_PROVIDERS.md`](https://github.com/Shamik07/aya-school/blob/main/deploy/self-host/CLOUD_PROVIDERS.md#4-oracle-cloud-oci--vmstandarda1flex-always-free-arm64-2-gb) for the `iptables` + `netfilter-persistent save` fix.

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
1. Creates `.env` with strong random passwords and auth secrets (and fills in any missing/placeholder secrets on re-runs).
2. Persists `COMPOSE_FILE` in `.env` so subsequent `docker compose up -d` and `docker compose ps` keep `--ghcr` / `--external-db` active.
3. Creates `deploy/self-host/web/` and `deploy/self-host/certs/`, starts MySQL 8.4, PHP 8.4-FPM, and Caddy, and runs pending migrations.
4. Prints your health check URL (`http://localhost/api/v1/health` by default).

> **Evaluation demo warning (`--with-demo`):** Pass `AYA_ENV=staging ./setup.sh --with-demo` (or `--allow-prod-demo` to override the production guard) **only** on throwaway test servers. It sets `AYA_SEED_DEMO=true` before initial database creation, seeding synthetic `Aya Demo Academy` accounts (including `founder.main@aya.example.test` / `AyaDemo!2026`). Flipping `AYA_SEED_DEMO=false` later does **not** delete already-seeded demo accounts.

### Option C: External Managed MySQL 8.4 (RDS / Cloud SQL / Azure MySQL)

1. Copy `.env.example` to `.env` and set `AYA_DB_HOST`, `AYA_DB_PORT=3306`, `AYA_DB_NAME`, `AYA_DB_USER`, and `AYA_DB_PASS`.
2. If your managed database enforces TLS (`require_secure_transport=ON` on AWS RDS or Azure MySQL), copy its CA PEM bundle to `deploy/self-host/certs/<ca-bundle>.pem` (mounted into PHP at `/etc/aya/certs/<ca-bundle>.pem`) and configure:
   ```ini
   AYA_DB_SSL_MODE=verify_ca
   AYA_DB_SSL_CA=/etc/aya/certs/<ca-bundle>.pem
   ```
   *(Supported modes: `disabled`, `preferred`, `required`, `verify_ca`, `verify_identity`. Both `verify_ca` and `verify_identity` require a readable `AYA_DB_SSL_CA` file.)*
3. Start Aya:
   ```bash
   ./setup.sh --ghcr --external-db --domain aya.myschool.edu.in   # or ./setup.sh --external-db
   ```
4. If the managed database is empty, load the baseline schema **first** and then apply migrations:
   ```bash
   mysql --ssl-mode=VERIFY_CA --ssl-ca=./certs/<ca-bundle>.pem \
     -h "$AYA_DB_HOST" -P "${AYA_DB_PORT:-3306}" -u "$AYA_DB_USER" -p "$AYA_DB_NAME" \
     < ../../stacks/db/mysql/schema/00_baseline_structure.sql
   ./migrate.sh --external-db
   ```
   *(Baseline schema path is `stacks/db/mysql/schema/00_baseline_structure.sql`. If your managed MySQL does not use TLS, omit `--ssl-mode`/`--ssl-ca`.)*

## Using a Real Domain (Automatic HTTPS)

1. Point a DNS `A` record for your domain to the VM's public IPv4 and confirm propagation before restarting Caddy:
   ```bash
   dig +short aya.myschool.edu.in A
   ```
   - **Cloudflare DNS:** Use **Grey-cloud (DNS Only)** while Caddy provisions its initial Let's Encrypt certificate, or set Cloudflare SSL/TLS to **Full (Strict)** (never *Flexible*).
2. Edit `deploy/self-host/.env`:

   ```ini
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

```bash
./bootstrap-school.sh
```

`./bootstrap-school.sh` prompts for your school name, short code, admin details, and password (hidden input), creates your first school and `school_admin` atomically via the running `php` container (supports both bundled MySQL and `--external-db` with TLS), and prints your sign-in URL and **School Connect QR** link. For non-interactive flags or the raw SQL fallback, see [`deploy/self-host/README.md`](https://github.com/Shamik07/aya-school/blob/main/deploy/self-host/README.md#day-1-onboarding-aya_seed_demofalse).

## Connecting Web, Desktop, Android & iOS Clients

Anyone in your school can connect from Aya's shared **Web (`https://aya.shamik.app/app/`), Desktop (macOS/Linux/Windows), Android, or iOS** apps without rebuilding clients:

1. **Web app:** Open `https://aya.shamik.app/app/?server=https://aya.myschool.edu.in` (printed automatically by `./setup.sh` and `./bootstrap-school.sh`), tap **Scan School QR or Pairing Code** on the Sign-In screen, or use **School server** (**Settings -> Server & Connected Devices**). Ensure `https://aya.shamik.app` is in `AYA_ALLOWED_ORIGINS`.
2. **Android, iOS & Desktop apps:** Tap **Scan School QR or Pairing Code** on Sign-In to scan your **School Connect QR** (`https://aya.shamik.app/app/?server=...` or `aya://connect?server=...`), paste the connect link, or enter `https://aya.myschool.edu.in` under **School server**.

### School Connect QR vs One-Time Login QR

- **School Connect QR (reusable, safe to print/share):** Encodes only your server URL (`?server=https://...`). Safe for notice boards, brochures, and parent WhatsApp groups. Users still sign in with their own account.
- **One-Time Login / Pairing QR (short-lived, single-use):** Encodes the server URL plus a single-use cryptographic token in the URL fragment (`#/?server=...&pair=<token>` on Web; `aya://connect?server=...#pair=<token>` on native) so the token is never sent in HTTP query logs or `Referer` headers. Expires in `AYA_PAIRING_TTL_SECONDS` (default `300`s, clamped `60–900`s). **Never post One-Time Login QRs in group chats or public posters.**

## Upgrading & Full Backup

```bash
# Upgrade
git pull
./setup.sh --ghcr   # or ./setup.sh

# Full Backup (bundled mysql + local DMS disk)
./export-school.sh
```

`./export-school.sh` creates a timestamped `./exports/aya-export-YYYYMMDD-HHMMSS.tar.gz` containing `database.sql`, `dms.tar.gz`, and a `.sha256` checksum file compatible with `./restore-school.sh`.

> **External DB & S3 backup note:** When using `--external-db` or `AYA_DMS_STORAGE_DRIVER=s3`, use `mysqldump -h "$AYA_DB_HOST"` (or cloud RDS/Cloud SQL snapshots) plus bucket versioning / `rclone` backups.

## Bring-Your-Own Storage & NGO Profile

Schools and NGOs can keep documents inside their own storage directly from **Settings -> Document Storage** (admin-only):

- **Google Shared Drive** (service-account JSON) or **custom S3-compatible bucket** (Cloudflare R2, MinIO, Backblaze B2, Wasabi, AWS S3).
- Credentials are encrypted at rest with `AYA_STORAGE_ENCRYPTION_KEY` (falls back to `AYA_AUTH_SECRET` if unset). Set a dedicated 32+ byte key in `.env` before connecting production storage.
- Upload limits scale up to `AYA_DMS_MAX_UPLOAD_CEILING_BYTES` (default `104857600` = 100 MiB).
- Run connection tests and integrity checks in-app (`POST /api/v1/dms/storage/test` and `POST /api/v1/dms/storage/verify-integrity`).
- Optionally switch tenant terminology to an **NGO / Foundation** vocabulary profile and seed starter folders via `POST /api/v1/dms/org-profile/seed-ngo-starter`.

## Bring-Your-Own Payment Gateways

Alongside direct-to-school `upi://` QR payments (₹0 gateway cut), schools can connect their own merchant account from **9 Bharatiya payment gateways** (`Razorpay`, `Cashfree`, `PhonePe`, `PayU`, `Easebuzz`, `CCAvenue`, `BillDesk`, `Paytm`, and `Instamojo`) under **Fees -> Payment Gateways**:

- Per-school API keys and webhook secrets are encrypted at rest with `AYA_STORAGE_ENCRYPTION_KEY` (auto-generated by `./setup.sh` and kept separate from `AYA_AUTH_SECRET`).
- Shareable short `/p/{token}` payment links let parents pay without signing in first.
- Built-in T+1 settlement reconciliation and Tally CSV export (`GET /api/v1/fees/gateway/settlements/export-tally`).

## Optional `aya` CLI

For faster diagnostics, health checks, OpenAPI discovery, and an interactive status dashboard, install the optional single-binary `aya` CLI:

```bash
curl -fsSL https://aya.shamik.app/install.sh | sh

aya doctor --dir .
aya health --url https://aya.myschool.edu.in
aya up --dir . --ghcr --domain aya.myschool.edu.in
aya api list --tag Attendance
aya tui --url https://aya.myschool.edu.in
```

Pass `--json` to any non-TUI command for pure machine-readable output.
