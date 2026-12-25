---
title: Database & Migrations Reference (MySQL 8.4)
description: Canonical MySQL 8.4 LTS 389-table schema, idempotent migrations 001..014, synthetic demo seeds, and multi-tenant safety rules.
---

Canonical relational database implementation for Aya's live production stack (`PHP 8.4 + MySQL 8.4 + Flutter`).

> **Printable Edition:** [Download Database & Migrations Reference PDF](/pdf/aya-database-reference.pdf)

- **Engine:** MySQL **8.4 LTS** (InnoDB)
- **Charset / Collation:** `utf8mb4` / `utf8mb4_0900_ai_ci`
- **SQL Mode:** Strict (`ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION`)
- **Financial Precision:** Fixed-point `DECIMAL(15,2)` / `DECIMAL(6,4)` (all 44 legacy `DOUBLE` financial columns were converted in migration `010`)
- **Total Tables:** **389 unique tables** (`330` baseline in `schema/00_baseline_structure.sql` + `59` added across migrations `001`..`014`, zero table drops)

---

## Directory Layout

```text
stacks/db/mysql/
├── init.sh                          # Ordered Docker entrypoint (baseline -> migrations -> optional demo seeds)
├── schema/
│   └── 00_baseline_structure.sql    # 330 baseline tables (DDL only, zero PII)
├── migrations/
│   ├── 001_aya_v1_reconcile.sql
│   └── ... 014_aya_byo_payment_gateways.sql
└── seeds/
    ├── 01_demo_school.sql           # Synthetic demo school (AYA_SEED_DEMO=true only)
    ├── ... 08_default_masters.sql
    ├── assets/                      # 25 synthetic DMS demo files
    └── sync_demo_dms_assets.sh      # Copies demo DMS files into local/R2 storage
```

> **Safety rule:** Raw historical SQL dumps (`*data.sql`) and `legacy/` are strictly gitignored and never mounted or loaded by `init.sh`.

---

## Schema Domains (389 Tables)

| Domain | Representative Tables | Notes |
|---|---|---|
| **Auth, Sessions & Onboarding** | `users`, `aya_sessions`, `aya_pairing_tokens`, `aya_registration_requests`, `aya_otp_challenges` | SHA-256 Bearer session tokens & one-time pairing tokens (`012`); `UNIQUE(email)` + `KEY(phone)` after migration `010`. |
| **Schools, Structure & Masters** | `prime_schools`, `school_class`, `school_div`, `academic_years`, `master_values`, `fee_heads` | Per-school master overrides with global defaults (`009_aya_masters.sql`). |
| **Users & Roles (11 Roles)** | `prime_students`, `prime_teachers`, `prime_guardians`, `prime_principals`, `prime_staff`, `prime_school_admin`, `prime_trustee`, `prime_ex_students` | Supports multi-school memberships, sibling links, and NEP 2020 APAAR / UDISE PEN columns (`008`). |
| **Daily Rhythm** | `attendance`, `timetable`, `timetable_template`, `notify`, `aya_notice_receipts`, `leaves`, `holidays` | Attendance uniqueness enforced in `001`; read/acknowledge notice receipts added in `011`. |
| **Classroom & Learning** | `lesson_plan`, `assignment`, `aya_quizzes`, `aya_quiz_attempts`, `aya_video_lectures`, `aya_video_pop_quizzes`, `conversation_games`, `conversation_questions` | Interactive quizzes, timestamped pop-quizzes, flashcards, and conversation games (`003`, `005`). |
| **Exams & Evaluations** | `exams`, `aya_exam_submissions`, `question_bank`, `result`, `evaluations` | 3-tier exam center, answer-sheet workflows, and 360 evaluations (`005`). |
| **Fees, Cashflow & Payroll** | `fees`, `aya_school_finance_settings`, `aya_payment_webhook_events`, `aya_school_payment_gateways`, `aya_payment_gateway_orders`, `aya_fee_payment_links`, `cash_flow`, `cash_flow_monthly`, `cash_flow_fees`, `cash_flow_salaries`, `aya_salary_packages`, `bank_reconciliation_batches` | Direct `upi://` QR settings, 12-digit UTR verification, 9 BYO Bharatiya payment gateways (`/p/{token}` links & T+1 settlements, `014`), CSV bank matching, and payroll (`003`, `006`, `008`, `010`, `014`). |
| **DMS 2.0 (Document Vault)** | `dms_folders`, `dms_documents`, `dms_document_versions`, `dms_entity_links`, `dms_audit_logs`, `dms_requirements`, `dms_physical_custody`, `dms_dispatch_register`, `dms_generated_records`, `dms_tenant_storage_configs`, `dms_storage_object_map` | Unified document vault preserving legacy `student_documents` (`002`, `004`) plus BYO Google Shared Drive / custom S3 tenant configs and object mapping (`013`). |
| **Messaging, Social & News** | `aya_context_threads`, `aya_context_messages`, `aya_abuse_reports`, `clubs`, `events`, `discuss`, `news` | Unified 12-context thread engine and moderation tables (`007`, `011`). |
| **Microsites, Transit & Leads** | `aya_google_school_leads`, `aya_school_bus_stops`, `school_div_images`, `defaulters_list`, `udise_import_batches` | Public microsites, bus stop tracking, and UDISE+ CSV import audit logs (`001`, `007`, `008`). |
| **Migrations & Operations** | `schema_migrations`, `client_notes`, `subscription_*` | Applied migration tracking and SaaS subscription records (`001`, `006`). |

---

## Ordered Migrations (`001`..`014`)

Every migration is **idempotent** (safe to replay twice against the same database).

| # | File | New Tables | Summary |
|---|---|---:|---|
| `001` | `001_aya_v1_reconcile.sql` | 13 | Reconciles circular bootstrap FKs, adds `schema_migrations`, 11 missing PHP tools tables, `users.password_hash`, `aya_sessions`, and attendance uniqueness. |
| `002` | `002_aya_dms.sql` | 5 | Unified DMS core (`dms_folders`, `dms_documents`, `dms_document_versions`, `dms_entity_links`, `dms_audit_logs`) preserving `student_documents`. |
| `003` | `003_aya_wave_b_reconcile.sql` | 8 | Adds missing Wave B tables for `cashFlow.php` and `conversations.php` (4 cash flow tables + conversation games). |
| `004` | `004_aya_stage1_erp_dms_v2.sql` | 6 | 11-role sub-role session tracking, 4-stage self-registration + OTP challenges, and 8-pillar DMS 2.0 custody/dispatch/generated records. |
| `005` | `005_aya_stage2_learning_exams_evals.sql` | 7 | Quizzes, video lectures, timestamped pop-quizzes, flashcards, conversation games, library Kids OS flags, LiveKit & exam submissions. |
| `006` | `006_aya_stage3_finance_workflows_hiring.sql` | 3 | School UPI/GST finance settings, payment webhook events, salary packages, payroll extensions, and SaaS billing metadata. |
| `007` | `007_aya_stage4_messaging_social_microsites_maps.sql` | 4 | 12-context thread engine, clubs/events hubs, discussion polls, flip-news, public school leads, and bus stops. |
| `008` | `008_aya_200pct_csv_udise_nep_hpc.sql` | 2 | Bank statement CSV reconciliation batches, UDISE+ import batches, and NEP 2020 APAAR / UDISE PEN columns on `prime_students`. |
| `009` | `009_aya_masters.sql` | 3 | Configurable ERP masters (`master_values`, `academic_years`, `fee_heads`) with additive nullable FKs on `school_class` and `fees`. |
| `010` | `010_aya_wave15_hardening.sql` | 0 | Converts 44 financial `DOUBLE` columns to `DECIMAL(15,2)` / `DECIMAL(6,4)`, normalizes blank email/phone to `NULL`, adds `UNIQUE(email)` + `KEY(phone)` and composite `(school_id, ...)` indexes. |
| `011` | `011_aya_wave1_daily_rhythm_receipts.sql` | 2 | Adds `aya_notice_receipts` (read/acknowledge receipts) and `aya_abuse_reports` (doubt/session moderation). |
| `012` | `012_aya_pairing_tokens.sql` | 1 | Adds `aya_pairing_tokens` for short-lived, single-use self-host device pairing and onboarding tokens. |
| `013` | `013_aya_byo_storage_and_org_profiles.sql` | 2 | Adds `dms_tenant_storage_configs` (encrypted BYO Google Shared Drive / custom S3 credentials + NGO org profile vocabulary) and `dms_storage_object_map` (provider object mapping). |
| `014` | `014_aya_byo_payment_gateways.sql` | 3 | Adds `aya_school_payment_gateways` (encrypted credentials for 9 Bharatiya gateways), `aya_payment_gateway_orders` (checkout/settlement ledger), and `aya_fee_payment_links` (`/p/{token}` public links). |

### Adding a New Migration

1. Name the file `015_<short_description>.sql` (zero-padded 3 digits, strictly monotonic).
2. Keep DDL **100% idempotent**: use `CREATE TABLE IF NOT EXISTS`, guarded `ALTER TABLE` checks via `INFORMATION_SCHEMA`, and `SET NAMES utf8mb4;`.
3. Never use `DOUBLE` or `FLOAT` for currency — always use `DECIMAL(15,2)` (or `DECIMAL(6,4)` for rates).
4. Add composite indexes starting with `school_id` for hot multi-tenant queries.
5. Verify against a fresh MySQL 8.4 container and confirm double-replay succeeds cleanly.

---

## Demo Seed Order (`seeds/`)

Seeds load **only** when `AYA_SEED_DEMO=true` (never in production). All seed accounts use synthetic zero-PII identifiers (`@aya.example.test`, `+9100000000xx`).

| Order | File | Purpose |
|---:|---|---|
| 1 | `01_demo_school.sql` | Core synthetic demo school (`school_id = 1`, Aya Demo Academy) and primary personas. |
| 2 | `02_demo_dms.sql` | Synthetic DMS folders, sample documents, and audit entries. |
| 3 | `02_demo_wave_b.sql` | Wave B cash flow and conversation game fixtures. |
| 4 | `03_demo_stage1.sql` | Extended 11-role demo accounts, pending registration queue, and 7-level curriculum tree. |
| 5 | `04_demo_stage2.sql` | Quizzes, video lectures, pop-quizzes, flashcards, and exam fixtures. |
| 6 | `05_demo_stage3.sql` | UPI/GST settings, fee plans, UTR bills, DMS receipts, cash flow, salary packages, and payroll run. |
| 7 | `06_demo_stage4.sql` | 12-context chat threads, clubs, science fair event, polls, and Campus Buzz flip-news. |
| 8 | `07_demo_200pct.sql` | Synthetic APAAR IDs and UDISE+ PEN identifiers for School 1 demo students. |
| 9 | `08_default_masters.sql` | Default ERP master values, academic years, and fee heads for School 1. |

> **Known `init.sh` behavior:** `init.sh` runs `migrations/*.sql` in sorted order on first volume creation without writing rows into `schema_migrations`. Deploy scripts such as `deploy/self-host/migrate.sh` therefore re-verify migrations idempotently on first boot. Because every migration is idempotent, this is safe, though recording applied filenames in `init.sh` avoids redundant first-boot logs.

---

## Multi-Tenant Scoping & Safety Rules

1. **Tenant ID convention:**
   - `school_id = 1` — Public synthetic demo school (`Aya Demo Academy`).
   - `school_id = 2` — Reserved hidden test school for CI and cross-tenant isolation tests.
   - `school_id >= 3` — Real pilot and production schools.
2. **Scoped resets only:** Nightly demo resets (`deploy/self-host/reset-demo-school.sh`) must delete **only** `school_id = 1` rows and verify that the count of `school_id >= 3` rows is unchanged. **Never** run `TRUNCATE` or `DROP TABLE` against a shared database.
3. **Production guardrails:** Keep `AYA_SEED_DEMO=false` in production `.env`. Do not expose port `3306` publicly.
4. **Row-level scoping in queries:** Every tenant-owned query in PHP/API controllers must filter by the authenticated session's active `school_id` (and guardian-to-child link for parent requests).

---

## Related Commands & Docs

- **Production deployment (`hosted-server`):** [`deploy/self-host/README.md`](https://github.com/Shamik07/aya-school/blob/main/deploy/self-host/README.md) (512 MiB MySQL 8.4 cap with `performance_schema=OFF`)
- **Self-host & backups:** [Aya-in-a-Box Self-Hosting Guide](/reference/self-hosting/) (`export-school.sh`, `restore-school.sh`, `migrate.sh`)
- **API contract:** [Interactive Scalar OpenAPI 3.1 Explorer](/api-reference/) or [download `aya-v1.yaml`](/openapi/aya-v1.yaml)
- **Local verification:** `make check-contracts` and `make check-guardrails` (and DB test harness in [`scripts/run-db-tests.ts`](https://github.com/Shamik07/aya-school/blob/main/scripts/run-db-tests.ts))
