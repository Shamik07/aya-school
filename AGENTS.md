# Aya — Agent Entry Point

Read [GEMINI.md](GEMINI.md) for the full directory map, hosted vs self-hosted model, and commands, [MATRIX.md](docs/project/MATRIX.md) for stack parity, and [TRACKER.md](docs/project/TRACKER.md) for decisions and progress.

## Quick Routing for AI Agents (KISS)

Pick the one path that matches your task and execute it linearly:

- **Deploy / Self-Host for a School:** Read [`deploy/self-host/DEPLOY_AGENT.md`](deploy/self-host/DEPLOY_AGENT.md) and run:
  `./setup.sh --ghcr --domain <DOMAIN>` -> `./bootstrap-school.sh` -> verify `https://<DOMAIN>/api/v1/health` and `/app/`.
  Do **not** rewrite Aya into Kubernetes/Terraform/serverless, and do **not** touch reference ports (`rust`, `fastapi`, `react`, `postgres`).
- **Local Throwaway Evaluation:** `cd deploy/self-host && AYA_ENV=staging ./setup.sh --ghcr --with-demo` (seeds synthetic `Aya Demo Academy` only; never use on production school data).
- **Develop / Fix Bugs / PRs:** The live production stack is `stacks/backend/php/`, `stacks/db/mysql/`, `stacks/flutter/`, `site/`, and `docs-portal/`. Run `make check` before finishing.

## Architecture & Product Rules

1. **Full-Stack Polyglot Monorepo (Zero "Classic vs Modern" Split):**
   - Every layer in Aya (`Database`, `Backend`, `Web Frontend`, and `Mobile App`) is modular and swappable via [aya.config.json](aya.config.json) against the shared HTTP/JSON specification in `spec/openapi/`.
   - Every Web (`stacks/flutter/`, `stacks/web/react/`) and Mobile (`stacks/mobile/android-native/`, `stacks/flutter/`) client communicates strictly via `AYA_API_BASE_URL` so any client works against any backend (`stacks/backend/php/`, `stacks/backend/rust/`, `stacks/backend/fastapi/`).
2. **Hosted Ready-to-Use Product vs Self-Hosted Choice:**
   - **Hosted Instance (`aya.shamik.app`):** Runs our best ready-to-use production stack so schools, teachers, parents, and students can use Aya immediately with zero setup.
   - **`site/` (`aya.shamik.app`):** Clean, zero-jargon customer-facing **Aya product landing page** (*Teach. Learn. Manage*) linking to `https://aya.shamik.app/app/` (`app.aya.shamik.app` 301-redirects to `https://aya.shamik.app/app/`) and the Android APK download. Never clutter `site/` with framework or backend stack-picker jargon.
   - **Co-Hosting on `hosted-server` (`<your-vps-ip>`):** `deploy/self-host/` runs `aya.shamik.app/api/v1/*` (and direct alias `api.aya.shamik.app`) under `/opt/aya` via `aya-cloudflared -> aya-gateway -> aya-php -> aya-mysql` (never bind host ports `80/443` owned by `reverse-proxy`), capped at `832 MiB` (`< 900 MB`) total RAM (`512m` MySQL 8.4 with `performance_schema=OFF` + `192m` PHP 8.4-FPM + `64m` internal HTTP gateway + `64m` `cloudflared`). Never touch neighbor containers or run `docker system prune -a`, and always deploy with `rsync --delete --exclude '.env'`.
3. **Hard Safety & Brand Boundaries:**
   - Keep `legacy/` and `Aya photos/` strictly read-only and gitignored locally forever (contains 2019 student PII dumps and historical archives). Never commit `.pem`, `.ppk`, `.jks`, `.keystore`, `.cer`, `keystore.properties`, `google-services.json`, `.env`, or raw `*data.sql` dumps.
   - Brand strictly as **Aya** (retire legacy `Aayaa` spelling in user-facing UI).
   - Exclude `Scholastic Council` (separate project) and retired Bucket 4 dead modules (`docs/audit/MODULE_MIGRATION_PLAN.md`).
   - Disable consumer Gemini API on under-18 child flows; cut child camera biometrics.

## Key Entry Points

- **Master Execution Plan:** [PLAN.md](docs/project/PLAN.md)
- **Live Parity Matrix:** [MATRIX.md](docs/project/MATRIX.md) & [aya.config.json](aya.config.json)
- **Tracker & ADRs:** [TRACKER.md](docs/project/TRACKER.md)
- **Technical Audits & Migration Map:** [docs/audit/LEGACY_AUDIT.md](docs/audit/LEGACY_AUDIT.md), [docs/audit/LEGACY_DOCS_SUMMARY.md](docs/audit/LEGACY_DOCS_SUMMARY.md), [docs/audit/MODULE_MIGRATION_PLAN.md](docs/audit/MODULE_MIGRATION_PLAN.md)
- **Strategy & Market Research:** [docs/business/TWO_PATHWAY_STRATEGY.md](docs/business/TWO_PATHWAY_STRATEGY.md), [docs/business/MARKET_RESEARCH_2026.md](docs/business/MARKET_RESEARCH_2026.md), [docs/business/HOMESCHOOL_CERTIFICATION_RESEARCH.md](docs/business/HOMESCHOOL_CERTIFICATION_RESEARCH.md), [docs/business/BRAND_MEDIA_INVENTORY.md](docs/business/BRAND_MEDIA_INVENTORY.md)
- **Stack Coding Standards:** [stacks/AGENTS.md](stacks/AGENTS.md) and [STYLE.md](STYLE.md)
