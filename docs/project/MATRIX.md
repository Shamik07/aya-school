# Aya School — Stack Status & Parity Matrix

**PHP 8.4 + MySQL 8.4 + Flutter (Web & FOSS Android APK)** is the sole production stack running live today on `aya.shamik.app` and shipped in `deploy/self-host/`. **Rust**, **FastAPI**, **React**, and **PostgreSQL** are reference ports in progress sharing the same OpenAPI 3.1 contract (`spec/openapi/aya-v1.yaml` — `248` paths / `426` operations; `443` Slim 4 route handlers registered in `AppBootstrap.php`).

- **Hosted Instance (`https://aya.shamik.app`):** Single-domain production deployment (`/` Chalk & Timber product site, `/app/` Flutter Web app, `/api/v1/*` PHP 8.4 + MySQL 8.4 + Cloudflare R2 DMS 2.0 API).
- **Self-Hosted Deployments (`deploy/self-host/`):** Operators deploy the live stack with Docker Compose v2.
- **Verification Policy:** Local verification (`make check-guardrails`, `make check-contracts`, and per-stack `make check-*`) is the primary quality gate.

## Supported & Unsupported Stack Combinations

| Backend + Database | Client Compatibility (`AYA_API_BASE_URL`) | Status |
|---|---|---|
| **`php` (8.4) + `mysql` (8.4)** | `flutter-web`, `flutter-mobile`, `android-native` (`spec/openapi/aya-v1.yaml`) | **Live & Verified (Production)** |
| **`rust` + `postgres` (18)** | `react`, `flutter-web` (reference contract alignment pending) | Reference Port (Scaffolded) |
| **`fastapi` + `postgres` (18)** | Offline ML / AI & future REST reference | Reference Port (Scaffolded) |
| **`php` + `postgres`** | — | **Unsupported** (PHP stack targets MySQL 8.4 PDO/mysqli) |
| **`rust` + `mysql`** | — | **Unsupported** (Rust stack targets PostgreSQL 18 `sqlx`) |
| **`fastapi` + `mysql`** | — | **Unsupported** (FastAPI stack targets PostgreSQL 18) |

## 1. Production-Ready (Live on `aya.shamik.app` & `deploy/self-host/`)

| Layer | Stack | Path | Runtime / Version | Verified Status |
|---|---|---|---|---|
| **Database** | MySQL | `stacks/db/mysql/` | MySQL 8.4 LTS (`utf8mb4_0900_ai_ci`) | `389` tables (`330` baseline + `59` in migrations `001`..`014`) + `9` zero-PII synthetic demo seeds + `25` demo DMS assets ([`README`](../../stacks/db/mysql/README.md)) |
| **Backend API** | PHP | `stacks/backend/php/` | PHP 8.4-FPM + Slim 4 | `spec/openapi/aya-v1.yaml` (`248` paths / `426` operations; `443` Slim 4 route handlers across `20` controllers), PHPStan 0 errors, DMS 2.0 (Cloudflare R2 `APAC`, local, BYO Google Shared Drive & custom S3 with up to 100 MiB dynamic ceiling, NGO org profile), direct UPI/UTR + 9 BYO Bharatiya payment gateways (`/p/{token}` checkout & T+1 settlement reconciliation), `%PDF-1.4` receipts |
| **Web Frontend** | Flutter Web | `stacks/flutter/` | Flutter 3.44 Web (`/app/`) | 11-role M3 `aya_ui` shells, Storybook Kids OS, 37/37 Stages 0..4 parity (`spec/parity/ANDROID_100_PARITY_CHECKLIST.md`), interactive 5-role showcase, NGO vocabulary & BYO storage settings, executive pulse strip & role-scoped KPIs, instant Chalk & Timber splash, `no-referrer` + `frame-ancestors 'none'` |
| **Mobile App** | Flutter Mobile | `stacks/flutter/` | Flutter 3.44 FOSS Android APK (`app.shamik.aya`) & iOS | Signed APK published (`app-v1.0.1`), `flutter_secure_storage` origin-scoped sessions, adaptive/mono icon, Android 12+ splash, QR connect & deep links (`aya://connect`) |
| **Desktop Apps** | Flutter Desktop | `stacks/flutter/` | macOS arm64 `.dmg`, Windows x64 `.zip`, Linux x64 `.tar.gz` | Published unsigned on `Shamik07/aya-school` Releases (`app-v1.0.1`) with SmartScreen/Gatekeeper guidance & bundled branded icons |
| **Product Site** | React Landing | `site/` | React 19 + Vite 8 + Tailwind v4 | Chalk & Timber (`D15`), self-hosted `.woff2` fonts, `#download` multi-platform section, `/privacy` + `/terms` routes, `make check-site` green (`10/10`) |

## 2. Reference Ports in Progress & Legacy Baseline

| Layer | Stack | Path | Runtime / Version | Current State & Notes |
|---|---|---|---|---|
| **Android Native (Legacy)** | Java 17 | `stacks/mobile/android-native/` | Android SDK 35 / AGP 8.8 | 100% legacy feature reference baseline; contains proprietary Play Services deps (use Flutter for official FOSS APK builds) |
| **Database** | PostgreSQL | `stacks/db/postgres/` | PostgreSQL 18 | Reference port (scaffolded) |
| **Backend** | Rust | `stacks/backend/rust/` | Rust Stable + Axum/Tonic | Reference port (scaffolded) |
| **Backend** | FastAPI | `stacks/backend/fastapi/` | Python 3.13 + FastAPI | Reference port (scaffolded) |
| **Web Frontend** | React PWA | `stacks/web/react/` | React 19 + Vite 8 + Tailwind v4 | Reference port (prototype) |

## Verified Test Counts Snapshot

| Suite | Command | Verified Result |
|---|---|---|
| **Guardrails** | `make check-guardrails` | Passing (`10/10` unit tests + repo invariants) |
| **Contracts** | `make check-contracts` | `248` OpenAPI paths / `426` operations (`443` PHP handlers) |
| **PHP Static Analysis** | `make check-php` | PHP lint + PHPStan `0` errors |
| **Flutter App & UI Kit** | `make check-flutter` | `+169` app tests, `+53` `aya_ui` tests, `0` analyzer issues |
| **Product Site** | `make check-site` | Lint, typecheck, Vitest, and Vite production build green |
