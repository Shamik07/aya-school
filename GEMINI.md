# Aya

Read [AGENTS.md](AGENTS.md) first for mandatory project guardrails.

## Project Overview

- **Brand & Tagline:** **Aya** (*Teach. Learn. Manage.*). Unified live domain: `https://aya.shamik.app` (`/` product landing, `/app/` web app, `/api/v1/*` same-origin API; `app.aya.shamik.app` 301-redirects to `https://aya.shamik.app/app/` and `api.aya.shamik.app` remains active as a direct API alias).
- **Architecture (Full-Stack Polyglot Education & School Platform):**
  - **Hosted Ready-to-Use (`aya.shamik.app`):** Everyday schools, teachers, parents, and students try and use Aya immediately on our hosted best stack (`Cloudflare Pages` frontends + `hosted-server` ARM64 backend via Cloudflare Tunnel) with zero setup.
  - **Self-Hosted Choice (`Shamik07/aya`):** Technical adopters select their preferred Database (`mysql` 8.4 or `postgres` 18), Backend (`php` 8.4, `rust`, `fastapi`), Web Frontend (`flutter-web` 3.44 or `react` 19), and Mobile App (`android-native` SDK 35 or `flutter-mobile`) via [aya.config.json](aya.config.json) against the shared contract in `spec/openapi/`.

## Directory Structure

- `AGENTS.md` / `CLAUDE.md` / `GEMINI.md` — Agent entry points and coding rules.
- `docs/project/PLAN.md` — Unified Wave 1 (4-Track Upgrade & Hosting) + Wave 2+ (Polyglot Expansion) roadmap.
- `docs/project/MATRIX.md` & `aya.config.json` — Live stack conformance matrix and active stack configuration.
- `docs/project/TRACKER.md` — Canonical ADR log, checklist, and session history.
- `site/` — Customer-facing **Aya** product landing page (`aya.shamik.app`, React 19 + Vite 8 + Tailwind v4, zero developer stack-picker jargon).
- `spec/` — Shared OpenAPI 3.1 HTTP/JSON contracts (`spec/openapi/`), backend conformance tests (`spec/conformance/`), and UI flow parity checklists (`spec/ui-flows/`).
- `deploy/self-host/` — Production co-hosting stack for `$AYA_REMOTE_HOST` (`<your-vps-ip>`, `/opt/aya`, `832 MiB` capped RAM across MySQL 8.4 + PHP-FPM + internal Caddy HTTP gateway + `cloudflared` tunnel ingress).
- `stacks/` — Modular, interchangeable implementations (see [stacks/AGENTS.md](stacks/AGENTS.md)):
  - `stacks/db/mysql/` — MySQL 8.4 LTS schema (330 tables), migrations, and zero-PII synthetic demo seeds.
  - `stacks/db/postgres/` — PostgreSQL 18 schema (Wave 2).
  - `stacks/backend/php/` — PHP 8.4-FPM + Slim 4 backend.
  - `stacks/backend/rust/` — Rust single-binary backend.
  - `stacks/backend/fastapi/` — Python FastAPI backend & AI workflows.
  - `stacks/flutter/` — Cross-platform Flutter 3.44 + Stacked 3.5 + `aya_ui` client (builds both `flutter-web` for `aya.shamik.app/app/` and `flutter-mobile` APK/iOS; porting full Native Android parity).
  - `stacks/web/react/` — React 19 + Vite 8 + Tailwind v4 PWA client.
  - `stacks/mobile/android-native/` — Native Android Java 17 / SDK 35 application (100% baseline feature reference).
- `docs/audit/` & `docs/business/` — Forensic legacy audits, 60-module migration map, and market/homeschool strategy research.
- `docs/project/` — PLAN, MATRIX, TRACKER, SERVICES. `docs/legal/` — LICENSING, TRADEMARK, DPA.
- `legacy/` & `Aya photos/` — **Gitignored read-only local archives** (2019 dumps, Windows imports including `legacy/windows-import/Aya-code-2022-2023/flutter/stable/aya`, and founder origin photos). Never modify or commit.

## Key Verification Commands

- Product landing site (`site/`): `make check-site`
- React Web stack (`stacks/web/react/`): `make check-web-react`
- Flutter Web & Mobile stack (`stacks/flutter/`): `make check-flutter`
- PHP backend stack (`stacks/backend/php/`): `make check-php`
- Native Android stack (`stacks/mobile/android-native/`): `make check-android`
- Rust backend stack (`stacks/backend/rust/`): `make check-rust`
- FastAPI backend stack (`stacks/backend/fastapi/`): `make check-fastapi`
