# Aya School — Teach. Learn. Manage.

[![License: AGPL-3.0-only](https://img.shields.io/badge/license-AGPL--3.0--only-1F362B)](LICENSE)
[![Release](https://img.shields.io/github/v/release/Shamik07/aya-school?label=release)](https://github.com/Shamik07/aya-school/releases/latest)
[![Live Demo](https://img.shields.io/badge/demo-aya.shamik.app-1F362B)](https://aya.shamik.app/app/?demo=principal)
[![Docs](https://img.shields.io/badge/docs-docs.aya.shamik.app-8C5A2B)](https://docs.aya.shamik.app)

**Aya School** is an open-source school platform connecting principals, teachers, parents, students, and school office staff. Built for Indian schools, free to self-host forever, and available hosted at cost.

- **Try the Live Demo (no sign-up):** [Principal](https://aya.shamik.app/app/?demo=principal) · [Teacher](https://aya.shamik.app/app/?demo=teacher) · [Parent](https://aya.shamik.app/app/?demo=parent) · [Student](https://aya.shamik.app/app/?demo=student) · [Young Kids OS](https://aya.shamik.app/app/?demo=kids) *(synthetic data, resets nightly at 03:30 IST)*
- **Product Site:** [aya.shamik.app](https://aya.shamik.app)
- **Documentation Portal:** [docs.aya.shamik.app](https://docs.aya.shamik.app) *(guides, printable PDFs, and interactive API reference)*
- **Hosted At Cost:** Free pilots until 31 March 2027, then **₹3,000/school/year** (up to 2,000 students). Free on request for government schools, NGO schools, and schools under 100 students. See [`SERVICES.md`](docs/project/SERVICES.md).
- **License:** [`AGPL-3.0-only`](LICENSE) for applications & deployment · [`Apache-2.0`](spec/LICENSE) for OpenAPI specs & conformance tests.

## Screenshots

| Today Workstation (Desktop) | Storybook Young Kids OS |
|---|---|
| ![Aya Teacher Today Workstation](site/public/screenshots/teacher-desktop.webp) | ![Aya Storybook Young Kids OS](site/public/screenshots/kids-desktop.webp) |

## What's Inside

- **Daily Rhythm:** 10-second Mark-Absentees-Only roll call, low-attendance alerts, Mon–Sat timetables, 1-click substitute finder, notices with read receipts, leave requests, and school holidays.
- **Classroom & Exams:** Live classrooms, lesson plans, assignments with red-pen grading, question bank, paper builder, report cards, and 360 evaluations.
- **Direct UPI Fees, BYO Payment Gateways & Payroll:** Fee management with direct-to-school `upi://` QR intents (₹0 gateway cut), 1-click 12-digit UTR verification, **9 BYO Bharatiya payment gateways** (Razorpay, Cashfree, PhonePe, PayU, Easebuzz, CCAvenue, BillDesk, Paytm, Instamojo) with encrypted per-school credentials, short `/p/{token}` checkout links, T+1 settlement reconciliation & Tally CSV export, sequential receipts, cashflow ledger, and monthly staff payroll.
- **Admissions, Roles & Document Vault:** Multi-campus structure, role-based access control, admission checklists, physical transfer-certificate tracking, 30-day compliance expiry alerts, **BYO Storage** (Google Shared Drive or custom S3/R2/MinIO/B2 with encrypted credentials and up to 100 MiB uploads), and an optional **NGO / Foundation** vocabulary profile with starter folders.
- **Demo & Onboarding Polish:** Interactive 5-role showcase (`Teach`, `Learn / Student`, `Kids`, `Parents`, `Manage`), QR sign-in, Day-1 quick start, executive pulse strip, role-scoped KPIs, trustee read-only queue, live schedule, and 41-student synthetic demo seeds.
- **Storybook Young Kids OS:** Warm, distraction-free launcher for younger students with a Grown-Up Gate, zero ads, zero behavioral tracking, and zero consumer AI on under-18 screens.

## Stack Status (Honest Snapshot)

All clients talk to the same HTTP/JSON contract in [`spec/openapi/aya-v1.yaml`](spec/openapi/aya-v1.yaml) (248 paths / 426 operations; 443 Slim 4 route handlers). See [`docs/project/MATRIX.md`](docs/project/MATRIX.md) for full parity details.

### Running Live in Production Today

| Layer | Implementation | Path | Status |
|---|---|---|---|
| **Database** | MySQL 8.4 LTS | `stacks/db/mysql/` | **Live & Verified** |
| **Backend API** | PHP 8.4-FPM + Slim 4 | `stacks/backend/php/` | **Live & Verified** |
| **Web & Mobile App** | Flutter 3.44 (Web + FOSS Android APK + Desktop) | `stacks/flutter/` | **Live & Verified** ([`app-v1.0.1` releases](https://github.com/Shamik07/aya-school/releases/latest)) |
| **Product Landing Site** | React 19 + Vite 8 + Tailwind v4 | `site/` | **Live & Verified** |

### Reference Ports in Progress & Legacy Baseline

| Layer | Implementation | Path | Status |
|---|---|---|---|
| **Android Native (Legacy)** | Java 17 / Android SDK 35 | `stacks/mobile/android-native/` | **Legacy Baseline** *(contains proprietary Play Services deps; use Flutter for FOSS APK builds)* |
| **PostgreSQL** | PostgreSQL 18 | `stacks/db/postgres/` | **Reference Port (Scaffolded)** |
| **Rust Backend** | Rust + Axum | `stacks/backend/rust/` | **Reference Port (Scaffolded)** |
| **FastAPI Backend** | Python 3.13 + FastAPI | `stacks/backend/fastapi/` | **Reference Port (Scaffolded)** |
| **React Web PWA** | React 19 + Vite 8 | `stacks/web/react/` | **Reference Port (Prototype)** |

<a id="self-host"></a>
## 3-Step Self-Host Quickstart

> **Handing this repo to an AI agent? (KISS)** Paste: *"Read `deploy/self-host/DEPLOY_AGENT.md` and `https://aya.shamik.app/llms.txt`, then deploy Aya School on my Ubuntu VM using `--ghcr`, run `./bootstrap-school.sh`, and verify `/api/v1/health` and `/app/`."*

Requirements: Docker with Compose v2 (`docker compose version >= 2.24.0`) and a 1–2 GB RAM Linux server (or local machine).

1. Clone the repository:
   ```bash
   git clone https://github.com/Shamik07/aya-school.git && cd aya-school/deploy/self-host
   ```
2. Run the setup script (generates `.env` with strong random secrets, starts MySQL 8.4 + PHP 8.4 + Caddy, and runs migrations). Use `--ghcr` when you want `/app/` Web UI bundled out of the box (plain `./setup.sh` builds PHP from source without `/app/` unless `deploy/self-host/web/` is populated):
   ```bash
   ./setup.sh --ghcr
   # Or configure a custom domain & HTTPS in one command:
   ./setup.sh --ghcr --domain aya.myschool.edu.in
   ```
   *(Pass `AYA_ENV=staging ./setup.sh --with-demo` — or `--allow-prod-demo` to explicitly override the production guard — **only** on throwaway evaluation servers if you want to seed the synthetic `Aya Demo Academy` sample school — including `founder.main@aya.example.test` / `AyaDemo!2026`. Flipping `AYA_SEED_DEMO=false` later does **not** delete already-seeded demo accounts.)*
3. Bootstrap your first school & admin with `./bootstrap-school.sh` (prints your sign-in URL plus a reusable **School Connect QR**; **One-Time Login QRs** are generated inside the app for single-use device pairing), then verify `/api/v1/health` and open `/app/`. Pre-built Web, Android APK, macOS, Windows, and Linux binaries are on [`Releases` (`app-v1.0.1`)](https://github.com/Shamik07/aya-school/releases/latest). See [`deploy/self-host/README.md`](deploy/self-host/README.md) for custom domains, HTTPS, backups, and 1-click school export/restore.

> **Deploying on AWS, GCP, Azure, Oracle Cloud, or with an AI agent?** Hand [`deploy/self-host/DEPLOY_AGENT.md`](deploy/self-host/DEPLOY_AGENT.md) (and [`deploy/self-host/CLOUD_PROVIDERS.md`](deploy/self-host/CLOUD_PROVIDERS.md)) to Gemini, Claude, or Codex, or run `./setup.sh --ghcr` on any 1–2 GB Ubuntu VM.

## Local Verification

```bash
make check-guardrails   # Architecture, security, and privacy invariants
make check-contracts    # OpenAPI 3.1 contract and route parity checks
make check-php          # PHP lint + PHPStan static analysis
make check-flutter      # Format, analyze, and test Flutter + aya_ui
make check-site         # Lint, typecheck, test, and build the landing page
```

## Contributing & Policies

PRs focused on the live stack (`PHP 8.4 + MySQL 8.4 + Flutter + site/ + deploy/self-host/`) are prioritized. All commits require DCO 1.1 sign-off (`git commit -s`).

- [`CONTRIBUTING.md`](CONTRIBUTING.md) — DCO 1.1 sign-off, live-stack scope, and local checks.
- [`docs/project/SERVICES.md`](docs/project/SERVICES.md) — At-cost hosting (₹3,000/yr), free seats, and open-books policy.
- [`docs/legal/SCHOOL_DPA_AND_PRIVACY.md`](docs/legal/SCHOOL_DPA_AND_PRIVACY.md) — DPDP Act 2023 Data Processing Agreement & privacy commitments.
- [`docs/legal/BREACH_RUNBOOK.md`](docs/legal/BREACH_RUNBOOK.md) — Incident response playbook (CERT-In 6h / DPDP 72h).
- [`SECURITY.md`](SECURITY.md) — Vulnerability reporting (`support@shamik.app`) and CERT-In / DPDP timelines.
- [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md) — Community standards.
- [`docs/legal/LICENSING.md`](docs/legal/LICENSING.md) & [`docs/legal/TRADEMARK.md`](docs/legal/TRADEMARK.md) — Licensing and brand usage rules.
