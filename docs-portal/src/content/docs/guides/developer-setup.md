---
title: Developer Setup & First PR Guide
description: Local setup across Docker, PHP 8.4, MySQL 8.4, Flutter, and site/, plus Makefile verification gates and PR workflow.
---

Single guide to get Aya running locally, verify changes across stacks, and submit your first pull request.

> **Printable Edition:** [Download Developer Setup & First PR PDF](/pdf/aya-developer-setup-guide.pdf)

> **Live production stack:** `PHP 8.4 + MySQL 8.4 + Flutter (Web & FOSS Android APK) + site/`. Reference ports (`rust`, `fastapi`, `postgres`, `react`) live in the same monorepo and share the OpenAPI contract in [`spec/openapi/aya-v1.yaml`](/api-reference/).

---

## 1. Prerequisites

| Tool | Version | Needed For |
|---|---|---|
| **Git** | Any recent | Branching, commits (with DCO `-s` sign-off) |
| **Docker + Compose v2** | `docker compose version` | MySQL 8.4, PHP 8.4 backend, local full stack |
| **Bun** | Latest | `site/`, `docs-portal/`, guardrail & contract scripts, conformance tests |
| **Flutter** | 3.44+ | `stacks/flutter/` (Web + Android APK + `aya_ui`) |
| **Python 3** | 3.11+ | Optional: generating printable PDF guides ([`scripts/build-guide-pdfs.py`](https://github.com/Shamik07/aya-school/blob/main/scripts/build-guide-pdfs.py)) |

---

## 2. Clone & Install Hooks

```bash
git clone https://github.com/Shamik07/aya-school.git
cd aya-school
make install-hooks
```

`make install-hooks` enables `.githooks/pre-commit` so guardrail checks catch accidental mistakes early.

---

## 3. Run the Live Stack Locally (Fastest Path)

Start MySQL 8.4, PHP 8.4-FPM, and the Caddy gateway with the **synthetic demo school** (local/non-production only):

```bash
cd deploy/self-host
./setup.sh --with-demo
```

Verify the API is healthy:

```bash
curl http://localhost/api/v1/health
```

- **Local API base URL:** `http://localhost`
- **Demo accounts (local only, password `AyaDemo!2026`):**
  - Principal: `principal.nair@aya.example.test`
  - Teacher: `teacher.kabir@aya.example.test`
  - Parent: `guardian.meera@aya.example.test`
  - Student: `student.asha@aya.example.test`
  - Young Kids OS: `junior.aarav@aya.example.test`
- **Never** set `AYA_SEED_DEMO=true` on a production server handling real student records.

### Run the Flutter App Against Local Backend

```bash
cd stacks/flutter
flutter pub get
flutter run -d chrome --dart-define=AYA_API_BASE_URL=http://localhost
```

### Run the Product Landing Site (`site/`)

```bash
cd site
bun install
bun run dev
```

---

## 4. Verification Commands (`Makefile`)

Run only the checks relevant to the area you changed:

```bash
make check-guardrails     # Architecture, token, privacy & repo invariants
make check-contracts      # OpenAPI 3.1 spec + env contract + conformance check
make check-php            # PHP 8.4 lint + PHPStan static analysis
make check-flutter        # Format, analyze & tests for Flutter app + aya_ui
make check-site           # Lint, typecheck, Vitest & Vite build for site/
make check-conformance    # Black-box HTTP conformance suite against PHP + MySQL 8.4
```

Reference-port checks (when working on those stacks): `make check-rust`, `make check-fastapi`, `make check-web-react`, `make check-android`.

---

## 5. How the Monorepo Fits Together

```text
spec/openapi/aya-v1.yaml      # Single source of truth (231 paths / 407 operations)
stacks/db/mysql/              # MySQL 8.4 LTS (384 tables, migrations 001..012, synthetic seeds)
stacks/backend/php/           # PHP 8.4-FPM + Slim 4 (418 routes across 19 controllers)
stacks/flutter/               # Live Web + FOSS Android/iOS app (+ packages/aya_ui)
site/                         # Public landing page (aya.shamik.app, React 19 + Vite 8 + Tailwind v4)
docs-portal/                  # Public docs & Scalar API explorer (docs.aya.shamik.app)
deploy/self-host/             # Free-forever Docker Compose stack for schools
deploy/self-host/           # Hosted ARM64 co-hosting config (832 MiB RAM cap)
docs/guides/                  # Public onboarding, role, DB & developer guides (+ PDFs)
```

---

## 6. Common Contributor Workflows

- **Adding a database change:** Add an idempotent `013_<name>.sql` migration in `stacks/db/mysql/migrations/`. Use `DECIMAL(15,2)` for money and lead multi-tenant indexes with `school_id`. See the [Database & Migrations Reference](/guides/database-reference/).
- **Adding or changing an API route:** Update [`spec/openapi/aya-v1.yaml`](/api-reference/) first, implement the route in [`stacks/backend/php/src/AppBootstrap.php`](https://github.com/Shamik07/aya-school/blob/main/stacks/backend/php/src/AppBootstrap.php) + its controller/service, verify tenant scoping (`school_id`), and run `make check-contracts && make check-php`.
- **Changing UI screens:** Follow [`DESIGN.md`](https://github.com/Shamik07/aya-school/blob/main/DESIGN.md) (one screen, one objective, one intent; 8px grid; WCAG AA contrast; fixed status ramp separated from role accents). Run `make check-flutter`.
- **Before opening a PR:**
  1. Sign off every commit for DCO 1.1: `git commit -s -m "fix: short description"`
  2. Never commit `.env`, keys, keystores, `legacy/`, or real student data.
  3. Confirm PR focus matches [`CONTRIBUTING.md`](https://github.com/Shamik07/aya-school/blob/main/CONTRIBUTING.md).
  4. Run the relevant `make check-*` commands and paste the results in your PR description.
