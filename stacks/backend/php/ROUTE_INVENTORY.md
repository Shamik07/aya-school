# Aya PHP Backend Route Inventory (`stacks/backend/php/`)

> **Live Status (Updated 2026-12-25):** Slim 4 (`src/AppBootstrap.php`) now registers **443 route handlers across 20 controllers** implementing [`spec/openapi/aya-v1.yaml`](../../../spec/openapi/aya-v1.yaml) (`248` paths / `426` operations). Zero legacy `app/api/features/*.php` or `app/api/register.php` routes are loaded or reachable directly.

## Current Active Surface (`src/AppBootstrap.php`)

- **OpenAPI 3.1 Contract:** `248` paths / `426` operations (`GET: 127`, `POST: 140`, `PATCH: 83`, `DELETE: 70`, `PUT: 6`).
- **Registered Slim 4 Handlers:** `443` route registrations in `src/AppBootstrap.php` (`GET: 132`, `POST: 148`, `PATCH: 85`, `DELETE: 70`, `PUT: 6`, `MAP: 2` — includes public auth/health/verify/webhook/guest-school/`/p/{token}` endpoints plus `/api/v1/*` authenticated tenant routes).
- **BYO Storage & NGO Profile Endpoints (`013`):** `GET/PUT /api/v1/dms/storage/config`, `POST /api/v1/dms/storage/test`, `POST /api/v1/dms/storage/verify-integrity`, `POST /api/v1/dms/org-profile/seed-ngo-starter`.
- **BYO Payment Gateway Endpoints (`014`, `PaymentGatewayController`):** `GET /api/v1/fees/gateway/providers`, `GET/PUT/PATCH /api/v1/fees/gateway/config`, `POST /api/v1/fees/gateway/test`, `GET /api/v1/fees/gateway/orders`, `GET /api/v1/fees/gateway/orders/{order_ref}`, `POST /api/v1/fees/gateway/orders/{order_ref}/sync`, `POST /api/v1/fees/gateway/settlements/reconcile`, `GET /api/v1/fees/gateway/settlements/export-tally`, `POST /api/v1/fees/students/{fee_student_id}/gateway-checkout`, `POST /api/v1/fees/students/{fee_student_id}/payment-link`, public `/api/v1/p/{token}` & `/p/{token}` checkout, redirect, return, and per-provider webhooks.
- **Deny-by-Default Posture:** Any unregistered `/api/*` request returns `404` (`not_found`) with the standard JSON error envelope.
- **Active Controllers (`20` files in `src/Controller/`):**
  `AttendanceController`, `AuthController`, `CampusErpController`, `ClassesController`, `ContextController`, `DashboardController`, `DmsController`, `EvaluationController`, `FinanceExamController`, `HealthController`, `LearningController`, `MastersController`, `NoticeController`, `OpsController`, `PaymentGatewayController`, `ProfileController`, `SettingsController`, `Stage3Controller`, `Stage4Controller`, `TimetableController`.

---

## Historical Wave 1 Baseline Audit (Commit `91ed6c5`, Pre-Stage 1–4 Expansion)

> *The tables below preserve the original Wave 1 baseline audit of the legacy Slim 3 codebase (`67` modules / `788` routes) reconciled against [`docs/audit/MODULE_MIGRATION_PLAN.md`](../../docs/audit/MODULE_MIGRATION_PLAN.md). At Wave 1 start, only the initial 12 core slice routes were migrated; Stages 1–4, BYO Storage, and BYO Payment Gateways subsequently expanded the Slim 4 `/api/v1/*` surface to the current 443 handlers listed above.*

- **Legacy Surface Audited:** **67 modules / 788 routes** in `MODULE_MIGRATION_PLAN.md` (`temporary/books.php` + `temporary/hello.php` = 2 routes were already deleted in baseline commit `91ed6c5`, leaving **65 files / 786 legacy route definitions** at branch start).
- **Legacy Security Cleanup:** Removed unauthenticated `fileUpload.php`, `tasks.php`, `updateToken.php`, `register.php` test-token endpoints (`generateTestApiToken`, `verifyTestApiToken`), debug `/hello/{name}`, `temporary/*`, and `gzcompress()`/`gzencode()` payload modes. All modern endpoints use Slim 4 PSR-7 controllers, prepared statements, and `aya_sessions`.

### Wave 1 Baseline Classification Counts (Historical)

| Classification | Modules / Groups | Legacy Routes Covered | Wave 1 Status |
|---|---:|---:|---|
| `migrated` | 5 core slice areas (`auth`, `context`, `classes`, `attendance`, `notices`, `timetable`, `health`) | 57 legacy routes superseded by **12 `/api/v1/*` OpenAPI routes** | Active in Slim 4 (`src/`) |
| `retained` | 0 legacy Slim 3 routes | 0 | None retained as-is; all active endpoints use Slim 4 PSR-7 controllers + `aya_sessions` |
| `retired` | 21 modules (`16` Bucket 4 `features/*`, `fileUpload.php`, `tasks.php`, `updateToken.php`, `temporary/*`, `public/index.php` `/hello/{name}`, test-token routes in `register.php`) | 261 | Removed and unwired |
| `deferred` | 40 modules (`17` remaining Bucket 1, `13` Bucket 2, `9` Bucket 3, `6` non-test-token routes in `register.php`) | 525 | Unwired (deny-by-default `404`); requires prepared-statement & auth audit before `/api/v1/*` porting or Wave 2/3 migration |
| `unverified` | 0 | 0 | Every route file in `stacks/backend/php/` has been inventoried |

---

## Active OpenAPI 3.1 Core Slice (`spec/openapi/aya-v1.yaml`) — 12 Routes (`migrated`)

| Method & Path | Controller (`src/Controller/`) | Classification | Notes |
|---|---|---|---|
| `GET /api/v1/health` | `HealthController::check` | `migrated` | Public health check (`200` DB ok, `503 db_unavailable` fail-closed) |
| `POST /api/v1/auth/login` | `AuthController::login` | `migrated` | Password verify + `aya_sessions` SHA-256 Bearer token issuance |
| `POST /api/v1/auth/logout` | `AuthController::logout` | `migrated` | Revokes active `aya_sessions` row (`revoked_at = NOW(6)`) |
| `GET /api/v1/auth/me` | `AuthController::me` | `migrated` | Authenticated user summary, active context, memberships, linked children |
| `POST /api/v1/context/switch` | `ContextController::switchContext` | `migrated` | Server-validated school, role, and guardian-to-child switching |
| `GET /api/v1/schools/{school_id}/classes` | `ClassesController::listBySchool` | `migrated` | Active `school_class` + `school_div` list scoped by school membership |
| `GET /api/v1/attendance` | `AttendanceController::index` | `migrated` | Daily/period attendance scoped by active school, role, and child link |
| `POST /api/v1/attendance` | `AttendanceController::store` | `migrated` | Idempotent daily/period upsert (`Teacher`, `Principal`, `School Admin`) |
| `GET /api/v1/notices` | `NoticeController::index` | `migrated` | School + role/division-scoped notices (non-expired by default) |
| `GET /api/v1/notices/{notice_id}` | `NoticeController::show` | `migrated` | Single notice detail (`403` cross-school, `404` missing/deleted) |
| `POST /api/v1/notices` | `NoticeController::store` | `migrated` | Transactional `notify` + target table insert (`Teacher`, `Principal`, `School Admin`) |
| `GET /api/v1/timetable` | `TimetableController::index` | `migrated` | Daily periods with fallback to `timetable_template` |

---

## Complete Legacy Module & Route Classification (67 Modules / 788 Baseline Routes)

| Source Path | Bucket | Legacy Routes | Classification | Disposition & Target |
|---|---|---:|---|---|
| `app/api/features/attendance.php` | 1 | 36 | `migrated` | Core read/mark flows migrated to `GET/POST /api/v1/attendance`; legacy routes unwired |
| `app/api/features/notify.php` | 1 | 5 | `migrated` | Core list/detail/create migrated to `GET/POST /api/v1/notices` & `GET /api/v1/notices/{notice_id}`; legacy routes unwired |
| `app/api/features/timetable.php` | 1 | 8 | `migrated` | Core daily/template read migrated to `GET /api/v1/timetable`; legacy routes unwired |
| `app/api/features/class.php` | 1 | 5 | `deferred` | Core class listing migrated to `GET /api/v1/schools/{school_id}/classes`; mutations deferred |
| `app/api/features/division.php` | 1 | 11 | `deferred` | Core division listing migrated to `GET /api/v1/schools/{school_id}/classes`; mutations deferred |
| `app/api/features/users.php` | 1 | 18 | `deferred` | Auth/session/context migrated to `/api/v1/auth/*` & `/api/v1/context/switch`; profile admin routes deferred |
| `app/api/features/school.php` | 1 | 41 | `deferred` | School membership lookup in `/api/v1/auth/*`; onboarding/admin mutations deferred |
| `app/api/features/student.php` | 1 | 11 | `deferred` | Guardian child listing in `/api/v1/auth/me`; student CRUD/docs deferred |
| `app/api/features/teacher.php` | 1 | 13 | `deferred` | Teacher role context in `/api/v1/*`; roster CRUD deferred |
| `app/api/features/guardian.php` | 1 | 4 | `deferred` | Guardian child link checks in `/api/v1/*`; guardian CRUD deferred |
| `app/api/features/principal.php` | 1 | 5 | `deferred` | Principal role context in `/api/v1/*`; profile CRUD deferred |
| `app/api/features/schoolAdmin.php` | 1 | 4 | `deferred` | School Admin role context in `/api/v1/*`; profile CRUD deferred |
| `app/api/features/staff.php` | 1 | 5 | `deferred` | Unwired deny-by-default; deferred to Wave 1.5 |
| `app/api/features/trustee.php` | 1 | 4 | `deferred` | Unwired deny-by-default; deferred to Wave 1.5 |
| `app/api/features/classTeacher.php` | 1 | 3 | `deferred` | Class teacher lookup used internally by `/api/v1/attendance` & `/api/v1/timetable`; mutations deferred |
| `app/api/features/subjects.php` | 1 | 11 | `deferred` | Subject metadata returned in `/api/v1/timetable`; CRUD deferred |
| `app/api/features/fees.php` | 1 | 16 | `deferred` | Unwired deny-by-default; requires prepared-statement & authorization rewrite |
| `app/api/features/holiday.php` | 1 | 6 | `deferred` | Unwired deny-by-default; deferred to Wave 1.5 |
| `app/api/features/enquiries.php` | 1 | 8 | `deferred` | Unwired deny-by-default; deferred to Wave 1.5 |
| `app/api/features/subscription.php` | 1 | 21 | `deferred` | Unwired deny-by-default; deferred to Wave 1.5 |
| `app/api/features/notifications.php` | 1 | 4 | `deferred` | Unwired deny-by-default; FCM/SMS adapters disabled unless `AYA_FCM_ENABLED=true` / `AYA_SMS_ENABLED=true` |
| `app/api/features/settings.php` | 1 | 2 | `deferred` | Unwired deny-by-default; deferred to Wave 1.5 |
| `app/api/features/course.php` | 2 | 22 | `deferred` | Wave 2 Campus/Rust target; unwired |
| `app/api/features/stream.php` | 2 | 5 | `deferred` | Wave 2 Campus/Rust target; unwired |
| `app/api/features/chapters.php` | 2 | 7 | `deferred` | Wave 2 Campus/Rust target; unwired |
| `app/api/features/classroom.php` | 2 | 5 | `deferred` | Room lookup embedded in `/api/v1/timetable`; CRUD deferred to Wave 2 |
| `app/api/features/result.php` | 2 | 15 | `deferred` | Wave 2 Campus/Rust target; unwired |
| `app/api/features/request.php` | 2 | 15 | `deferred` | Wave 2 Campus/Rust target; unwired |
| `app/api/features/leaves.php` | 2 | 5 | `deferred` | Wave 2 Campus/Rust target; unwired |
| `app/api/features/session.php` | 2 | 12 | `deferred` | Wave 2 Campus/Rust target; unwired |
| `app/api/features/events.php` | 2 | 22 | `deferred` | Wave 2 Campus/Rust target; unwired |
| `app/api/features/achievement.php` | 2 | 6 | `deferred` | Wave 2 Campus/Rust target; unwired |
| `app/api/features/medicalEmergency.php` | 2 | 2 | `deferred` | Wave 2 Campus/Rust target; unwired |
| `app/api/features/cashFlow.php` | 2 | 3 | `deferred` | Wave 2 Campus/Rust target; unwired |
| `app/api/features/clientSupport.php` | 2 | 5 | `deferred` | Wave 2 Campus/Rust target; unwired |
| `app/api/features/feedback.php` | 3 | 11 | `deferred` | Wave 2/3 Aya Learn (FastAPI) target; unwired |
| `app/api/features/exams.php` | 3 | 49 | `deferred` | Wave 2/3 Aya Learn (FastAPI) target; unwired |
| `app/api/features/examCoach.php` | 3 | 9 | `deferred` | Wave 2/3 Aya Learn (FastAPI) target; unwired |
| `app/api/features/quiz.php` | 3 | 16 | `deferred` | Wave 2/3 Aya Learn (FastAPI) target; unwired |
| `app/api/features/assignment.php` | 3 | 13 | `deferred` | Wave 2/3 Aya Learn (FastAPI) target; unwired |
| `app/api/features/library.php` | 3 | 26 | `deferred` | Wave 2/3 Aya Learn (FastAPI) target; unwired |
| `app/api/features/lessonPlan.php` | 3 | 6 | `deferred` | Wave 2/3 Aya Learn (FastAPI) target; unwired |
| `app/api/features/review.php` | 3 | 8 | `deferred` | Wave 2/3 Aya Learn (FastAPI) target; unwired |
| `app/api/features/conversations.php` | 3 | 15 | `deferred` | Wave 2/3 Aya Learn (FastAPI) target; unwired |
| `app/api/features/chat.php` | 4 | 14 | `retired` | Legacy polling chat removed & unwired |
| `app/api/features/discuss.php` | 4 | 20 | `retired` | Legacy forum removed & unwired |
| `app/api/features/news.php` | 4 | 22 | `retired` | Legacy news feed removed & unwired |
| `app/api/features/club.php` | 4 | 21 | `retired` | Legacy clubs & club chat removed & unwired |
| `app/api/features/contacts.php` | 4 | 8 | `retired` | Legacy social contacts removed & unwired |
| `app/api/features/gif.php` | 4 | 13 | `retired` | Custom GIF CMS removed & unwired |
| `app/api/features/contribute.php` | 4 | 10 | `retired` | Crowdfunding stub removed & unwired |
| `app/api/features/assign.php` | 4 | 21 | `retired` | Deferred staff task tracker removed & unwired |
| `app/api/features/plan.php` | 4 | 16 | `retired` | Deferred staff planner removed & unwired |
| `app/api/features/hr.php` | 4 | 5 | `retired` | Deferred enterprise HR removed & unwired |
| `app/api/features/employee.php` | 4 | 10 | `retired` | Deferred employee management removed & unwired |
| `app/api/features/salary.php` | 4 | 8 | `retired` | Deferred payroll removed & unwired |
| `app/api/features/schoolBus.php` | 4 | 9 | `retired` | Deferred fleet tracking removed & unwired |
| `app/api/features/location.php` | 4 | 7 | `retired` | Deferred child GPS tracking removed & unwired |
| `app/api/features/exstudent.php` | 4 | 19 | `retired` | Deferred alumni network removed & unwired |
| `app/api/features/vacancy.php` | 4 | 40 | `retired` | Deferred teacher jobs board removed & unwired |
| `app/api/register.php` | 1/4 | 8 | `retired` / `deferred` | `generateTestApiToken` & `verifyTestApiToken` deleted (`retired`); 6 legacy stage/OTP routes unwired (`deferred`, replaced by `/api/v1/auth/*`) |
| `app/api/fileUpload.php` | 4 | 4 | `retired` | Unauthenticated upload endpoints removed & unwired |
| `app/api/tasks.php` | 4 | 10 | `retired` | Unauthenticated HTTP cron endpoints removed & unwired |
| `app/api/updateToken.php` | 4 | 1 | `retired` | Legacy FCM device token endpoint removed & unwired |
| `app/api/temporary/*` (`books.php`, `hello.php`, `DbConnection.php`, `dbconnectTest.php`) | 4 | 2 | `retired` | Deleted in bootstrap commit `91ed6c5` |
| `public/index.php` (`GET /hello/{name}`) | 4 | 1 | `retired` | Debug route removed; Slim 4 serves `/api/v1/*` only |
| **Total (Historical Baseline)** | | **788** | | **12 initial routes at commit `91ed6c5` (expanded to 419 live handlers in `AppBootstrap.php`)** |
