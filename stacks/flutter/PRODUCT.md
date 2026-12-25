# Aya Flutter Application

<!-- impeccable:product-schema 1 -->

## Platform

adaptive (Web `app.aya.shamik.app`, Android, iOS, and desktop targets via Flutter 3.44)

## Users

Schools, teachers, parents/guardians, students, principals, and school administrators using Aya's hosted service or self-hosted backend to run daily school operations, learning workflows, and document management.

## Product Purpose

Deliver a single, responsive, Material 3 Flutter client for Aya that achieves full functional parity with the baseline Android Native application (`stacks/mobile/android-native/`) while integrating the unified Document Management System (DMS) over the shared `/api/v1/*` OpenAPI HTTP/JSON contract (`spec/openapi/aya-v1.yaml`).

## Operating Context

- Connects exclusively via `AYA_API_BASE_URL` (with `kReleaseMode` failing closed on `ConfigurationErrorView` if missing or invalid) against any conformant Aya backend (`php`, `rust`, or `fastapi`).
- Supports multi-school and multi-role context switching (`teacher`, `guardian` with linked children, `student`, `principal`, `school_admin`) with strict tenant and child-link isolation enforced server-side.
- Provides an explicit mock mode for offline/local UI development and deterministic widget/integration tests using synthetic `@aya.example.test` accounts.
- Managed via FVM (`Flutter 3.44.6`), `Stacked` ViewModels, named routes (`AppRoutes`), and a strict layer boundary separating `packages/aya_ui/` (presentation) from `lib/features/` (screens/ViewModels) and `lib/core/` (HTTP/API/diagnostics).

## Capabilities and Constraints

- **Core Operations (Wave A):** Sign-in and session hydration, school/role/child context switcher, daily and period student attendance, school notices (list, detail, composer), and class/teacher timetable.
- **Full School Parity (Wave B):** Dashboard overview, attendance defaulters and employee attendance, school structure and user directory (plus public-safe guest school results), fee collection and monthly cash flow, exams/results/exam coach goals, lecture feedback and doubt threads, assignments/sessions/library/quizzes/conversations/flashcards/lesson plans/achievements, holidays/requests/leaves/enquiries/medical/salaries/support tickets, and settings/subscription views.
- **Unified Document Management System (DMS):** Folder and category filtering, search, KPI summary cards, versioned file uploads via `FilePickerAdapter`, metadata editing, entity links (`school`, `class`, `division`, `student`, `staff`, `notice`, `assignment`, `fee`, `exam`), audit history, read-only legacy `student_documents` compatibility, and authenticated byte downloads.
- **Child Safety & Privacy Exclusions:** Consumer Gemini APIs are disabled on under-18 child flows. Child camera biometrics (`DetectorActivity` / TFLite), live bus GPS tracking, legacy social chat/forums, and `Scholastic Council` are permanently excluded.
- **Observability:** `Diagnostics` records fixed event names, categories, and error types without PII, credentials, or raw `print`/`debugPrint` calls.

## Brand Commitments

- Brand strictly as **Aya** (*Teach. Learn. Manage.*); retire legacy `Aayaa` spelling in all user-facing strings.
- Follow the Aya Forest Material 3 palette (`#14533D` seed, `#FAF9F6` light surface, `#101417` dark surface) defined in `DESIGN.md`.

## Product Principles

- Keep every screen focused, calm, and legible on both compact mobile (`< 720px`) and wide desktop/tablet (`>= 720px`) viewports.
- Preserve responsive shell navigation with `Attendance` as the default primary tab (index `0`).
- Maintain strict OpenAPI contract decoupling and zero-PII test data hygiene.
- Surface clear skeleton loading, empty, and retryable error states on every data-backed screen.
