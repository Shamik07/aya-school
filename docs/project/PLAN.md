# Aya — Master Execution Plan

> **Version:** v4.0 (Unified Full-Stack Polyglot Monorepo: Ready-to-Use Hosted Stack + Swappable DB/Backend/Web/Mobile Stacks)
> **Status:** Phase 0 Bootstrap complete; ready for **Wave 1 Parallel 4-Track Execution** (`/teamwork`)

---

## Core Architecture & Hosting Principles

1. **Hosted Ready-to-Use + Self-Hosted Pick-Your-Stack:**
   - **Hosted (`aya.shamik.app`):** Everyday schools, parents, teachers, and students get our best ready-to-use production stack immediately (`aya.shamik.app` clean product landing page -> `app.aya.shamik.app` Web App + downloadable Android APK -> `api.aya.shamik.app`).
   - **Self-Hosted (`Shamik07/aya`):** Technical adopters pick any Database (`mysql`, `postgres`), Backend (`php`, `rust`, `fastapi`), Web Frontend (`flutter-web`, `react`), and Mobile App (`android-native`, `flutter-mobile`) via `aya.config.json` against `spec/openapi/`.
2. **Safe Co-Hosting on `hosted-server` (`<your-vps-ip>`):**
   - Deploy backend + DB strictly to `/opt/aya` via `rsync --delete --exclude '.env'`.
   - Cap total Aya container RAM at **`832 MiB` (`< 900 MB`)** (`512m` MySQL 8.4 with `performance_schema=OFF`, `innodb_buffer_pool_size=224M` + `192m` PHP 8.4-FPM `pm = ondemand` + `64m` internal HTTP-to-FastCGI gateway + `64m` `cloudflared`) inside `hosted-server`'s `2.78 GB` free RAM.
   - Route `api.aya.shamik.app` via `aya-cloudflared -> aya-gateway` so host ports `80/443` owned by `reverse-proxy` are untouched. Serve `aya.shamik.app` (`site/`) and `app.aya.shamik.app` (`Flutter Web`) on **Cloudflare Pages (\$0)**.
3. **Strict Scope & Privacy Hygiene:**
   - `legacy/` (2019 real student PII dumps) and `Aya photos/` stay local-only and gitignored forever.
   - `Scholastic Council` is excluded (separate project), and Bucket 4 dead/experimental modules (~30% of legacy routes: `temporary/*`, `gif.php`, `contribute.php`, HTTP cron hacks, legacy polling social bloat; see `docs/audit/MODULE_MIGRATION_PLAN.md`) are retired.

---

## Wave 1: 4-Track Parallel Modernization & Live Hosting

### Track 1 — MySQL 8.4 LTS, Zero-PII Demo Seed & `hosted-server` Deploy (`stacks/db/mysql/`, `deploy/self-host/`)
- Upgrade 330-table / 760-FK schema (`stacks/db/mysql/schema/00_baseline_structure.sql`) to **MySQL 8.4 LTS** (`caching_sha2_password`, `utf8mb4_0900_ai_ci`, strict-SQL-mode migrations, composite FK indexes) preserving column/table compatibility.
- Build deterministic **Zero-PII Synthetic Demo Seed** (`stacks/db/mysql/seeds/01_demo_school.sql`) for Student, Guardian, Teacher, Principal, and School Admin demo logins.
- Finalize `deploy/self-host/` Compose profiles (`php-mysql` active, `rust-postgres` ready), `cloudflared` ingress, low-RAM MySQL/PHP configs, backup script, and safe `rsync` deploy script.

### Track 2 — PHP 8.4 Backend Upgrade, Security Hardening & OpenAPI Extraction (`stacks/backend/php/`, `spec/openapi/`)
- Upgrade `stacks/backend/php/` from PHP 7.4 + Slim 3 + `phpword 0.18` to **PHP 8.4-FPM + Slim 4** (preserving active route URLs and JSON response contracts) + `phpword 1.3+` + PHPStan.
- Retire Bucket 4 dead/unsafe endpoints, lock down CORS (`*.shamik.app` + local dev), disable stack-trace leaks, and load all secrets from `.env`.
- Remediate SQL injection across raw `mysqli_query` calls via prepared statements, harden auth/token verification and `fileUpload.php`, eliminate PHP 8.4 fatals/deprecations, and export active HTTP/JSON contracts to `spec/openapi/aya-v1.yaml`.

### Track 3 — Native Android SDK 35 / Java 17 Upgrade (`stacks/mobile/android-native/`)
- Replace dead `jcenter()` / `maven.fabric.io` repositories, upgrade Gradle + AGP 8.8+, **Java 17**, and **`compileSdk 35` / `targetSdk 35`**.
- Rebrand user-visible `Aayaa` strings to **Aya** and wire backend-agnostic `AYA_API_BASE_URL` via `BuildConfig` (`https://api.aya.shamik.app/`).
- Upgrade Firebase BoM, Maps/Location, Jitsi Meet, TFLite, and AndroidX; add Android 13–15 runtime permissions; check 16 KB page-size `.so` alignment; harden cleartext/PendingIntent/WebView security; and produce a clean installable `aya-android-native.apk`.

### Track 4 — Product Landing Site (`site/`) & Kankal Flutter 3.44 Web + Mobile Parity (`stacks/flutter/`)
- Build `site/` (`aya.shamik.app`) in React 19 + Vite 8 + Tailwind v4 as Aya's clean, zero-jargon customer-facing product landing page (*Teach. Learn. Manage*) with direct CTAs to `https://app.aya.shamik.app` and Android APK download.
- Build `stacks/flutter/PARITY_MATRIX.md` (and update `MATRIX.md`) mapping Android Native's active modules against the March 2024 Flutter backup (`legacy/windows-import/Aya-code-2022-2023/flutter/stable/aya`, **225 views**).
- Port models, `AYA_API_BASE_URL` HTTP/Dio client, auth + multi-school/role/child switcher, responsive desktop/mobile shell, and **Wave A** core daily modules (followed by **Wave B** secondary school ops) onto Kankal's `stacks/flutter/` (`Dart 3.7+`, `stacked ^3.5.0`, `aya_ui`), passing `flutter analyze`, `flutter test`, `flutter build web`, and `flutter build apk --debug`.

---

## Wave 1.5: Production Hardening, ERP Masters & Free Social-Service Readiness

*(Post-Wave-1 launch hardening pass before onboarding pilot schools. Keeps Slim 4 + PHP 8.4-FPM for Wave 1/1.5 while Rust owns Wave 2 concurrency; keeps Android Native Java 17 in maintenance-only mode with all new feature work in `stacks/flutter/`.)*

### 1. ERP Masters & API Contract Hygiene (`stacks/db/mysql/`, `stacks/backend/php/`, `spec/openapi/`, `stacks/flutter/`)
- Add `009_aya_masters.sql` (`master_values` with `school_id_norm` generated unique key for global defaults + school overrides, plus dedicated `academic_years` and `fee_heads` tables; supersede legacy `earnings_component_1..10` / `deductions_component_1..10` with `salary_components` when payroll exits Bucket 4).
- Expose `GET /api/v1/masters` (`ETag`-cached batched dropdown lookup), `POST/PATCH/DELETE /api/v1/masters/{category}`, `/api/v1/academic-years`, and `/api/v1/fee-heads`; build **School Masters** admin UI in `stacks/flutter/lib/features/settings/`.
- Add keyset pagination (`limit`/`cursor` + `meta`) to high-growth list endpoints (`/api/v1/notices`, `/api/v1/dms/documents`, `/api/v1/schools/{id}/users`, `/api/v1/fees/students`, `/api/v1/enquiries`, `/api/v1/attendance/employees`).
- Standardize `X-Request-Id` header + `error.request_id`, `details.fields` validation map, and `409`/`429` OpenAPI responses; remove dead `stacks/backend/php/app/` legacy directory, drop unused `phpoffice/phpword` + `mysqli` from prod PHP image, and update `ROUTE_INVENTORY.md` to all 53 routes.

### 2. Database, Deploy & Dependency Hardening (`stacks/db/mysql/`, `deploy/self-host/`)
- Add `010_aya_wave15_hardening.sql`: convert all 44 financial `DOUBLE` columns (`fees`, `fee_students`, `salary`, `cash_flow`, etc.) to `DECIMAL(15,2)` (`DECIMAL(6,4)` for `tax_rate`), add `UNIQUE (email)` + `KEY (phone)` on `users`, and add composite `(school_id, ...)` indexes on hot legacy tables (`notify`, `fees`, `fee_students`, `exam`, `assignments`, `prime_users`, `prime_students`).
- Pin floating Docker image tags in `deploy/self-host/compose.yaml` (`cloudflared`, `mysql`, `caddy`, `php`), tune PHP-FPM (`pm.max_children = 5-6`, `memory_limit = 32M`) to prevent OOM inside `192m`, add Docker `json-file` log rotation (`10m` x `3`), and add an idempotent `migrate.sh` runner to `deploy.sh`.

### 3. Zero-Cost Structured Logging, Crash Reporting & Telemetry
- Emit structured JSON request logs (`req_id`, `cf_ray`, `route`, `status`, `duration_ms`, `school_id`, `role`, `err_code`; zero PII/tokens) from PHP 8.4 + Caddy `stderr`.
- Wire **Sentry Free Tier** (`sendDefaultPii: false`) into PHP (`AyaErrorHandler.php`), Flutter (`SentryDiagnostics` replacing `NoopDiagnostics` in `stacks/flutter/lib/main.dart`), and Android Native (replacing `FakeCrashLibrary` in `MyApplication.java`).
- Enable **Cloudflare Web Analytics** on `site/`, uptime polling on `/api/v1/health`, and privacy-safe non-PII domain telemetry (`auth.login`, `attendance.marked`, `fee.collected`, `dms.uploaded`) with zero behavioral tracking or session replay on student accounts.

### 4. Free Social-Service Guardrails, Self-Hosting & DPDP Governance
- Commit root `LICENSE` (`AGPL-3.0-only` on `stacks/`, `Apache-2.0` on `spec/` & `.agents/skills/`, `ODbL`/`CC-BY-SA` on curriculum data) and `TRADEMARK.md` before making the repo public.
- Enforce hard cost circuit-breakers before public school signups: per-school DMS storage quotas (`250 MB` free micro-school / `500 MB` verified / `8.5 GB` global cap below R2 10 GB free tier), 30-day hard-purge cron for soft-deleted DMS blobs (DPDP Right to Erasure), strictly BYO-Key WhatsApp/SMS, pre-cached-only free AI tier, and Cloudflare WAF rate limits + school verification.
- Ship `deploy/self-host/` ("Aya-in-a-Box" one-command Docker Compose + prebuilt GHCR multi-arch images + 1-click School Export) and add click-wrap School DPA (School = Data Fiduciary, Aya = Data Processor), Privacy Notice, Grievance contact, and `SERVICES.md` cross-subsidy model to `site/`.

---

## Wave 2+: Additional Polyglot Stacks & AI Mastery Layer

- **`Rust` Single-Binary Backend (`stacks/backend/rust/`) & `PostgreSQL 18` (`stacks/db/postgres/`):** Implement `spec/openapi/aya-v1.yaml` + `Aya Learn` mastery flows and verify identical black-box conformance (`spec/conformance/`).
- **`React 19` Web App Full Parity (`stacks/web/react/`):** Expand to 1:1 parity as a selectable alternative to `Flutter Web` for `app.*`.
- **`FastAPI` Python Backend (`stacks/backend/fastapi/`) & Curated Under-18 Learning Commons:** Reference Python backend + DPDP-safe curated/enterprise AI tutoring workflows.
