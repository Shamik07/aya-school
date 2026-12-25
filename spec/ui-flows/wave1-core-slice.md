# Wave 1 Core Slice UI Parity Checklist (`wave1-core-slice.md`)

Verifies 1:1 user-journey parity across **Flutter Web** (`app.aya.shamik.app`), **Flutter Mobile** (Android/iOS), and **Native Android** (`stacks/mobile/android-native/` SDK 35) talking exclusively to `AYA_API_BASE_URL` (`/api/v1/*`).

---

## 1. Startup, Configuration & Fail-Closed Parity

- [ ] **Fail-closed release configuration:**
  - Flutter Web / Release APK refuses to start into mock mode when `AYA_API_BASE_URL` is unset or empty, rendering an actionable configuration error screen.
  - Flutter mock mode activates **only** in non-release builds when `--dart-define=AYA_USE_MOCK=true` is explicitly provided.
  - Native Android normalizes `BuildConfig.AYA_API_BASE_URL` (trailing slashes stripped), sets `IS_COMPRESSED = 0`, and routes core-slice calls to `URL_API_V1`.
- [ ] **Credential-free cold launch (Native Android):**
  - Debug/demo variant launches cleanly to login/home with zero `google-services.json`, zero Firebase init crashes, and zero Play Services blocking dialogs.
- [ ] **Brand & Child-Safety Parity:**
  - User-facing UI brands strictly as **Aya** (no `Aayaa` text anywhere in Wave 1 screens).
  - Zero child camera biometrics (`DetectorActivity` / `tensorflow-lite` removed) and zero consumer Gemini API calls on under-18 child flows.

---

## 2. Authentication & Session Lifecycle

- [ ] **Sign in (`POST /api/v1/auth/login`):**
  - User enters `identifier` (email or phone) + `password`; loading indicator prevents double-submit.
  - Invalid credentials show safe error message from `error.message` without raw codes/stack traces.
  - Blocked account (`403 user_blocked`) displays account-blocked guidance.
- [ ] **Session restore (`GET /api/v1/auth/me`):**
  - Stored Bearer token restores user summary, active context (`active_context.school_id`, `active_context.role`, `active_context.student_id`), memberships, and `linked_children`.
  - Expired or revoked token (`401`) clears stored credentials and returns cleanly to Sign In without infinite redirect loops.
- [ ] **Sign out (`POST /api/v1/auth/logout`):**
  - Revokes server session, clears client token & in-memory school/child/attendance caches, and returns to Sign In.

---

## 3. School, Role & Guardian Child Switching (`POST /api/v1/context/switch`)

- [ ] **Multi-school switcher (`admin.dev@aya.example.test`):**
  - Active school header displays current school name (*Aya Demo Academy* vs *Riverbend Test School*).
  - Switching school calls `POST /api/v1/context/switch` with `school_id`, updates active context, and reloads classes, attendance, notices, and timetable for the newly selected school.
- [ ] **Multi-child switcher (`guardian.meera@aya.example.test`):**
  - Guardian sees linked children (`Asha` / `student_id=1001` and `Rohan` / `student_id=1002`) from `linked_children`.
  - Selecting a different child calls `POST /api/v1/context/switch` with `student_id` and immediately refreshes attendance and timetable for the newly selected child.
- [ ] **Role-gated navigation:**
  - Teacher / Principal / School Admin see Attendance Marking and Notice Compose actions.
  - Student and Guardian see read-only Attendance, Notices, and Timetable (write controls hidden; server still enforces `403`).

---

## 4. Attendance Flow (`GET/POST /api/v1/attendance`, `GET /api/v1/schools/{school_id}/classes`)

- [ ] **Teacher / Principal / Admin mark attendance:**
  - Select division (`Grade 5 — 5-A`) from `GET /api/v1/schools/{school_id}/classes`.
  - Toggle each student between `present`, `absent`, and `late` and submit via `POST /api/v1/attendance`.
  - Re-submitting for the same date/division updates idempotently without duplicate rows or errors; confirmation feedback shows updated `present`/`absent`/`total` counts.
- [ ] **Guardian / Student view attendance:**
  - Displays selected child's (or student's own) status (`present`, `absent`, `late`) for the selected date.
  - Includes skeleton loader while fetching and a designed empty state when no attendance has been recorded yet for that date.

---

## 5. Notices Flow (`GET /api/v1/notices`, `GET /api/v1/notices/{notice_id}`, `POST /api/v1/notices`)

- [ ] **List & detail view:**
  - Displays non-expired school/class/division/role notices with title, date, target scope, and detail view.
  - Designed empty state shown when zero active notices exist; skeleton loader during initial fetch.
- [ ] **Teacher / Principal / Admin publish notice:**
  - Compose form validates non-empty title, description, `target_type`, and `expires_at`, submits via `POST /api/v1/notices`, and refreshes the list immediately.

---

## 6. Timetable Flow (`GET /api/v1/timetable`)

- [ ] **Daily periods view:**
  - Teacher/Admin selects division (or views assigned class); Guardian/Student sees active child/student's division periods (`Mathematics`, teacher name, time range).
  - Falls back gracefully to template schedule when daily override rows are absent; displays designed empty state if no schedule exists.

---

## 7. Cross-Cutting Quality Checks (Web & Mobile)

- [ ] Responsive layout across Desktop (`>=1024px`), Tablet (`768px`), and Mobile (`375px`) with zero horizontal overflow.
- [ ] Keyboard navigation (`Tab` / `Enter`) and WCAG AA contrast (`>= 4.5:1`) on primary text and interactive controls.
- [ ] Zero raw `print()` / `debugPrint()` / `console.log()` in client production code and zero raw hardcoded colors in Flutter feature views (`aya_ui` / `ColorScheme` only).
