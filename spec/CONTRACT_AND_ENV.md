# Aya v1 Contract & Environment Specification (`CONTRACT_AND_ENV.md`)

> Status: Stage 0 Canonical Reference (Contract Gate freezes `spec/openapi/aya-v1.yaml` at Stage 1)
> Scope: Canonical environment variables, `AYA_API_BASE_URL` semantics, `/api/v1/*` path rules, CORS, standard error envelope, session/tenant invariants, endpoint inventory, and deterministic synthetic fixtures.

---

## 1. Canonical Client Environment & `AYA_API_BASE_URL` Semantics

### 1.1 Primary Client Variable: `AYA_API_BASE_URL`
- **Definition:** Scheme + authority (+ optional mount prefix), **never** ending in `/api` or `/api/v1`.
  - Hosted production: `https://api.aya.shamik.app`
  - Local PHP + Gateway: `http://127.0.0.1:8080`
  - Android Emulator to host gateway: `http://10.0.2.2:8080`
- **Mandatory Normalization Rule (All Clients):**
  Strip all trailing slashes before appending `/api/v1/...`:
  ```text
  base = AYA_API_BASE_URL.replace(/\/+$/, "")
  endpoint = base + "/api/v1/..."
  ```
- **Client Rules:**
  - **Flutter (`stacks/flutter/`):**
    - Read `--dart-define=AYA_API_BASE_URL=...` (`AYA_API_URL` is retired/banned).
    - In `kReleaseMode` (`flutter build web`, release APK/iOS), **fail closed** (display blocking configuration error / throw startup error; never fall back to mocks) if `AYA_API_BASE_URL` is empty or invalid.
    - Offline mock adapters (`MockAuthApi`, etc.) are allowed **only** in non-release mode when `--dart-define=AYA_USE_MOCK=true` is explicitly set.
    - Optional `--dart-define=AYA_DEMO_SHOWCASE=true` (default `false`, built via `make build-flutter-web-hosted`) enables the hosted live-demo showcase on `https://aya.shamik.app/app/`: renders 1-tap live campus role chips against the real `/api/v1/*` backend (never mock adapters) and honors `?demo=<role>` deep links while immediately stripping `demo` from the browser URL after login.
  - **Native Android (`stacks/mobile/android-native/`):**
    - `BuildConfig.AYA_API_BASE_URL` defaults to `https://api.aya.shamik.app/` in Gradle if `AYA_API_BASE_URL` env var is unset (local debug override via `AYA_API_BASE_URL`).
    - `AppConstants` normalizes `BuildConfig.AYA_API_BASE_URL` by stripping trailing slashes into `SERVER_BASE`, sets `IS_COMPRESSED = 0`, defines `URL_API = SERVER_BASE + "/api/"` (for unmigrated legacy helper signatures) and `URL_API_V1 = SERVER_BASE + "/api/v1/"`, and routes all Wave 1 core-slice calls through `URL_API_V1`.
  - **React Web (`stacks/web/react/`):**
    - Reads `VITE_AYA_API_BASE_URL` (or runtime config `AYA_API_BASE_URL`), applying identical trailing-slash normalization before `/api/v1/...`.

---

## 2. Canonical Backend & Deploy Environment Variables

Used by `stacks/backend/php/`, `stacks/db/mysql/`, and `deploy/self-host/`:

| Variable | Allowed / Format | Default (`production`) | Notes |
|---|---|---|---|
| `AYA_ENV` | `development` \| `test` \| `production` | `production` | Controls error detail disclosure & dev CORS |
| `AYA_DEBUG` | `true` \| `false` | `false` | Detailed errors only when `AYA_ENV=development` AND `AYA_DEBUG=true` |
| `AYA_DB_HOST` | Hostname / container name | Required (no prod default) | e.g. `mysql` in Compose, `127.0.0.1` locally |
| `AYA_DB_PORT` | Integer port | `3306` | MySQL 8.4 TCP port |
| `AYA_DB_NAME` | Database name | Required | e.g. `aya_production` or disposable `aya_test_*` |
| `AYA_DB_USER` | MySQL username | Required | Authenticated via `caching_sha2_password` |
| `AYA_DB_PASS` | MySQL password | Required (fail closed) | Zero hardcoded password fallbacks in `dbconnect.php` |
| `AYA_AUTH_SECRET` | Random secret (`>= 32` bytes) | Required (fail closed in prod/test) | Used for server-side cryptographic operations |
| `AYA_SESSION_TTL_SECONDS` | Positive integer | `86400` | Session lifetime in `aya_sessions` |
| `AYA_ALLOWED_ORIGINS` | Comma-separated exact origins | `https://app.aya.shamik.app,http://localhost:5173,http://localhost:8080,http://127.0.0.1:5173,http://127.0.0.1:8080` | Exact origin matching + `Vary: Origin` |
| `AYA_FCM_ENABLED` | `true` \| `false` | `false` | Disabled/synthetic adapter by default |
| `AYA_FCM_SERVER_KEY` | String | `""` | Never committed; empty when disabled |
| `AYA_SEED_DEMO` | `true` \| `false` | `false` | Must remain `false` in production; `true` only in disposable dev/test |
| `AYA_SERVER_NAME` | Non-empty string | `Aya School Server` | Public server display name returned by `/api/v1/health` |
| `AYA_PUBLIC_BASE_URL` | Origin URL (`https://...`) | `""` (or `https://$AYA_DOMAIN` if `AYA_DOMAIN` is non-empty and not `:80`) | Authoritative base URL returned in `server_url` / verification links (never falls back to `aya.shamik.app`) |
| `AYA_DMS_MAX_UPLOAD_CEILING_BYTES` | Positive integer (bytes) | `104857600` (100 MiB) | Server-wide ceiling for tenant-configured DMS upload limits (BYO storage) |
| `AYA_DMS_DEMO_SCHOOL_QUOTA_BYTES` | Positive integer (bytes) | `20971520` (20 MiB) | Hard DMS quota cap applied to synthetic demo `school_id = 1` |
| `AYA_STORAGE_ENCRYPTION_KEY` | Random secret (`>= 32` bytes) | Falls back to `AYA_AUTH_SECRET` | Dedicated key encrypting per-tenant BYO storage (`dms_tenant_storage_configs`) and payment gateway credentials (`aya_school_payment_gateways`); auto-generated by `./setup.sh` |
| `AYA_PAYMENT_WEBHOOK_SECRET` | Optional string | `""` | Optional legacy generic payment webhook secret (`POST /api/v1/webhooks/payments`); per-school gateways store their own encrypted webhook secrets |
| `AYA_PAIRING_ENABLED` | `true` \| `false` | `true` | Enables QR/link device pairing (`POST /api/v1/auth/pair/*`) |
| `AYA_PAIRING_TTL_SECONDS` | Integer (`60..900`) | `300` | Single-use pairing token lifetime in seconds (clamped to `[60, 900]`) |

---

## 3. Transport, Slim 4 Architecture & `gzcompress` Retirement

- **Contract Prefix:** `/api/v1/*` defined in `spec/openapi/aya-v1.yaml` (OpenAPI `3.1.0`).
- **Response Format:** Always `Content-Type: application/json; charset=utf-8`. Transport compression relies exclusively on HTTP `Content-Encoding: gzip` at the gateway (`Caddy`). Application-level `gzcompress()` / `gzencode()` binary payloads and the `is_compressed` mode are **retired** (`IS_COMPRESSED = 0`).
- **Middleware Order (`stacks/backend/php/` Slim 4):**
  1. `$app->addBodyParsingMiddleware()`
  2. `$app->addRoutingMiddleware()`
  3. CORS Middleware
  4. `$app->addErrorMiddleware(...)` with custom JSON error renderer emitting the standard error envelope and **zero** SQL/DSN/stack-trace leakage in `production` or `test`.
- **Deny-by-Default:** Unmigrated `app/api/features/*.php`, `fileUpload.php`, `updateToken.php`, `tasks.php`, legacy `register.php` test-token endpoints, and `/hello/{name}` are not mounted. Any unregistered path returns HTTP `404` (`not_found`) in JSON.
- **Database Fail-Closed:** If `AYA_DB_*` is missing or MySQL connection fails, `dbconnect` throws `DatabaseUnavailableException` -> HTTP `503` (`db_unavailable`) without leaking credentials or DSNs.

---

## 4. CORS Policy

- **Exact Origin Match:** Match incoming `Origin` header against `AYA_ALLOWED_ORIGINS`. When matched, emit:
  - `Access-Control-Allow-Origin: <exact-matched-origin>` (never `*` alongside credentials)
  - `Vary: Origin`
  - `Access-Control-Allow-Methods: GET, POST, PUT, PATCH, DELETE, OPTIONS`
  - `Access-Control-Allow-Headers: Authorization, Content-Type, Accept, X-Requested-With`
- **Production Allowed Origins:** `https://app.aya.shamik.app` (and `https://aya.shamik.app` if landing page calls health).
- **Development Allowed Origins (`AYA_ENV=development`):** `http://localhost:3000`, `http://localhost:5173`, `http://localhost:8080`, `http://127.0.0.1:3000`, `http://127.0.0.1:5173`, `http://127.0.0.1:8080`, plus `http://localhost:<port>` and `http://127.0.0.1:<port>` for Flutter Web ephemeral debug ports.
- **Preflight & Disallowed Origins:** `OPTIONS` returns `204 No Content`. Unmatched origins receive **no** `Access-Control-Allow-Origin` header.

---

## 5. Standard Error Envelope & HTTP Status Codes

Every non-2xx `/api/v1/*` response MUST return `Content-Type: application/json; charset=utf-8` with:

```json
{
  "error": {
    "code": "string_machine_code",
    "message": "Safe human-readable message without SQL/stack traces",
    "details": {}
  }
}
```

| Status | Canonical `error.code` Values | Trigger |
|---|---|---|
| `200 OK` | — | Successful reads, switches, updates, logout |
| `201 Created` | — | New resource created (new attendance sheet, new notice) |
| `400 Bad Request` | `bad_request` | Malformed JSON body or missing required framing |
| `401 Unauthorized` | `unauthenticated`, `session_expired`, `session_revoked`, `invalid_credentials` | Missing/invalid/expired/revoked Bearer token or bad login credentials |
| `403 Forbidden` | `forbidden_school_access`, `forbidden_role`, `forbidden_child_link`, `user_blocked` | Cross-tenant `school_id`, unauthorized role action, blocked account, or unlinked child access |
| `404 Not Found` | `not_found` | Missing or soft-deleted (`is_deleted = 1`) resource, or unregistered/retired route |
| `422 Unprocessable Entity` | `validation_error` | Field-level validation error (`details.fields`) |
| `503 Service Unavailable` | `db_unavailable` | Database unconfigured or unreachable |

---

## 6. Authentication, Sessions & Tenant/Role/Child Invariants

- **Session Table (`aya_sessions`):**
  - `session_id` (`BIGINT` PK), `user_id` (`INT` FK -> `users.user_id`), `token_hash` (`CHAR(64)` unique SHA-256 of opaque 32-byte random Bearer token), `active_school_id` (`INT NULL` FK -> `prime_schools.school_id`), `active_prime_id` (`INT NULL` FK -> `prime_users.user_prime_id`), `active_role` (`VARCHAR(45) NULL`), `active_student_id` (`INT NULL` FK -> `prime_students.student_id`), `expires_at` (`DATETIME(6)`), `revoked_at` (`DATETIME(6) NULL`), `created_at` (`DATETIME(6)`), `last_seen_at` (`DATETIME(6)`).
- **Credential Storage:** `users.password_hash` (`VARCHAR(255)`), verified with `password_verify()` (Argon2id/bcrypt). Plaintext passwords are never stored or logged.
- **Trust Boundary Invariant:** The server derives `user_id`, `active_school_id`, `active_prime_id`, `active_role`, and `active_student_id` **strictly from the validated `aya_sessions` row**. Client-supplied `user_id`, `user_prime_id`, `user_account_id`, or cross-tenant `school_id` values MUST NEVER override session identity or escalate access.

---

## 7. Wave 1 Core Slice Endpoints (`/api/v1/*`)

Exact schemas are defined in `spec/openapi/aya-v1.yaml`:

1. `GET /api/v1/health` (Public) -> `200 { status: "ok", service: "aya-php", db: "ok", version: "1.0.0" }` or `503`
2. `POST /api/v1/auth/login` (Public) -> `{ identifier, password }` -> `200 { access_token, token_type: "Bearer", expires_at, user, active_context, memberships }`
3. `POST /api/v1/auth/logout` (Auth) -> revokes `aya_sessions` row (`revoked_at = NOW(6)`), `200 { logged_out: true }`
4. `GET /api/v1/auth/me` (Auth) -> `200 { user, active_context, memberships, linked_children }`
5. `POST /api/v1/context/switch` (Auth) -> `{ school_id?, role?, student_id? }` -> validates `prime_users`, role table (`is_deleted = 0`), and `prime_guardians` link -> `200 { active_context, linked_children }`
6. `GET /api/v1/schools/{school_id}/classes` (Auth, member of `school_id`) -> `200 { school_id, classes: [...] }`
7. `GET /api/v1/attendance` (Auth; query `mode=daily|period`, `date=YYYY-MM-DD`, `school_div_id?`, `student_id?`) -> `200 { school_id, date, mode, records: [...] }`
8. `POST /api/v1/attendance` (Auth; `teacher` | `principal` | `school_admin` only; `403` for `student`/`guardian`) -> idempotent upsert on `(school_id, school_div_id, timetable_id)` & `(attendance_daily_id, student_id)` -> `201`/`200 { attendance_id, school_id, school_div_id, date, total, present, absent, records }`
9. `GET /api/v1/notices` (Auth; query `include_expired=false`) -> `200 { school_id, notices: [...] }`
10. `GET /api/v1/notices/{notice_id}` (Auth) -> `200 { notice }` (`403`/`404` across schools)
11. `POST /api/v1/notices` (Auth; `teacher` | `principal` | `school_admin` only) -> `{ target_type, target_id?, title, description, expires_at }` -> `201 { notice }`
12. `GET /api/v1/timetable` (Auth; query `date?`, `school_div_id?`, `student_id?`) -> `200 { school_id, school_div_id, date, periods: [...] }`

### 7.1 Self-Host Discovery & QR Pairing Flows
- `GET /api/v1/health` includes backwards-compatible discovery fields: `api_protocol_version` (`1`), `server_name`, `school_display_name` (when exactly 1 active school exists, else `null`), `pairing_enabled`, `oidc_enabled`, and `push_enabled` (no `public_base_url` field to avoid host-spoofing).
- `POST /api/v1/auth/pair/create` (Auth) -> `{ purpose: "self_device" | "onboarding", target_prime_id? }` -> `201 { pairing_id, pairing_token, purpose, expires_at, server_url }`.
- `POST /api/v1/auth/pair/exchange` (Public, atomic single-use) -> `{ pairing_token }` -> `200` `LoginResponse` preserving `active_context` and `linked_children`.
- `POST /api/v1/auth/pair/{pairing_id}/revoke` (Auth, issuer or target user) -> `200 { pairing_id, revoked: true }`.
- **Fragment-Based Pairing Links:** Web pairing URLs MUST carry the pairing token in the URL fragment (`https://<web-origin>/app/#/?server=<encoded-origin>&pair=<token>`) and native deep links use `aya://connect?server=<encoded-origin>#pair=<token>`. Clients capture and strip `server` and `pair` from browser history immediately before booting and pair with `Referrer-Policy: no-referrer`.

---

## 8. Deterministic Synthetic Fixtures (`01_demo_school.sql`)

All synthetic accounts use `@aya.example.test` emails, synthetic `+9100000000xx` phones, and dev/test password `AyaDemo!2026`. Replaying `01_demo_school.sql` MUST be idempotent (zero duplicate rows).

- **School 1 (`school_id = 1`, `guest_school_id = 1`):** *Aya Demo Academy* — Class `Grade 5` (`school_class_id = 1`), Division `5-A` (`school_div_id = 1`), Subject `Mathematics` (`subject_id = 1`), Class Teacher (`class_teacher_id = 1` -> `teacher_id = 3001`), Timetable (`timetable_id = 1`, `timetable_daily_id = 1`), Active Notice (`notify_id = 1`).
- **School 2 (`school_id = 2`, `guest_school_id = 2`):** *Aya Vidyavihar Campus* — Class `Grade 6` (`school_class_id = 2`), Division `6-B` (`school_div_id = 2`), Subject `Science` (`subject_id = 2`), Timetable (`timetable_id = 2`, `timetable_daily_id = 2`), Active Notice (`notify_id = 2`).

| Account Key | `user_id` | Email (`identifier`) | School(s) | Role(s) & IDs | Purpose |
|---|---|---|---|---|---|
| **Student 1A** | `101` | `student.asha@aya.example.test` | School 1 | `student` (`student_id = 1001`, Div `5-A`) | Linked to Guardian 1; read-only self checks |
| **Student 1B** | `102` | `student.rohan@aya.example.test` | School 1 | `student` (`student_id = 1002`, Div `5-A`) | Linked to Guardian 1 (2nd child) |
| **Guardian 1** | `103` | `guardian.meera@aya.example.test` | School 1 | `guardian` (`guardian_id = 2001`, `2002`) | Multi-child switching (`1001` <-> `1002`) |
| **Teacher 1** | `104` | `teacher.kabir@aya.example.test` | School 1 | `teacher` (`teacher_id = 3001`, Div `5-A`) | Attendance & notices write/read in School 1 |
| **Principal 1** | `105` | `principal.nair@aya.example.test` | School 1 | `principal` (`principal_id = 4001`) | School 1 leadership view & write |
| **School Admin 1** | `106` | `admin.dev@aya.example.test` | School 1 & 2 | `school_admin` (`5001` in S1, `5002` in S2) | Multi-school context switching (`1` <-> `2`) |
| **School 2 Teacher** | `201` | `teacher.s2@aya.example.test` | School 2 only | `teacher` (`teacher_id = 3002`, Div `6-B`) | Cross-tenant isolation (`403` on School 1) |
