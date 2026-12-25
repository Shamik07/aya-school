# Aya Flutter Parity & Migration Matrix (`stacks/flutter/`)

> Reconciled against read-only reference: `/Users/shamikchodankar/Work/Aya/legacy/windows-import/Aya-code-2022-2023/flutter/stable/aya` (March 2024 `stable/aya`), `stacks/mobile/android-native/` (100% baseline feature reference), and `docs/audit/MODULE_MIGRATION_PLAN.md`.

---

## 1. Historical `stable/aya` Inventory & Count Reconciliation

| Metric | Exact Count on Disk | Explanation / Reconciliation |
|---|---:|---|
| Total `.dart` files under `stable/aya/lib/` | **1,349** | Includes `ui/views/`, `ui/widgets/`, `services/api/` (65 API services + 7 core services), `models/`, and `app/`. |
| `*view*.dart` files across all of `stable/aya/lib/` | **272** | `227` inside `lib/ui/views/` plus `45` shared/smart widget/dialog view files under `lib/ui/widgets/` and `lib/ui/dialogs/`. |
| Total `.dart` files under `stable/aya/lib/ui/views/` | **419** | `227` `*view*.dart` files + `192` `*vm*` / `*viewmodel*` files (plus `error_view.dart` and `ui_exports.dart`). |
| Actual `Widget` View classes inside `lib/ui/views/` | **221** | Reconciles the historical **216–227 view count** notes: `227` `*view*.dart` files minus `6` files that are either empty template placeholders (`cev_ex_student_class_view_{d,m,t}.dart`), backup copies (`login_desktop_view_backup*.dart`), or demo files (`views/demo/`). |
| `tab_lists/` feature modules | **30 groups / 375 files** | Many `tab_lists/*` files retain scaffolded filenames (`alumni_management_batch_view.dart`) from an earlier code-gen pass while exporting real domain classes (`NoticeSentView`, `TimetableView`, etc.). |

---

## 2. Wave Classification Summary

| Wave | Scope | Description |
|---|---|---|
| **Wave A — Core Integrated Slice (Wave 1)** | Identity, Context Switching, Attendance, Notices, Timetable | Delivered in `stacks/flutter/` against shared REST/OpenAPI `/api/v1/*` contract (`AYA_API_BASE_URL`), Stacked 3.5, and `aya_ui` Material 3 primitives. |
| **Wave B — School Ops, Learning & Unified DMS** | Attendance Extended, School Structure/Directory, Fees & Cashflow, Exams & Coach, Feedback & Doubts, Assignments/Sessions/Library/Quizzes/Conversations/Flashcards/Plans/Achievements, Campus Ops (Holidays, Requests, Leaves, Enquiries, Medical, Support), Settings & Billing, Unified DMS | Delivered across `002_aya_dms.sql` + `003_aya_wave_b_reconcile.sql`, PHP 8.4 `/api/v1/*` endpoints (`spec/openapi/aya-v1.yaml`), and `stacks/flutter/lib/features/*`. |
| **Retired / Excluded** | Bucket 4 (`MODULE_MIGRATION_PLAN.md`), `Scholastic Council`, Child Camera Biometrics | Permanently excluded from Aya Wave 1+ (retire legacy polling chat, GIF CMS, contribute stub, enterprise HR/payroll/fleet/GPS/alumni/vacancies, and `DetectorActivity`/TFLite child biometrics). |

---

## 3. Module-by-Module Reconciliation (`stable/aya` vs Android Native vs `stacks/flutter/`)

### 3.1 Wave A — Core Integrated Slice (Delivered in Wave 1)

| Domain | Legacy `stable/aya` Views (`lib/ui/views/`) | Android Native Baseline (`stacks/mobile/android-native/`) | New `stacks/flutter/` Implementation | Status |
|---|---|---|---|---|
| **Auth & Session** | `start/login/` (`login_view.dart`, mobile/tablet/desktop/web views, `login_vm.dart`) | `ui/activity/start/LoginActivity`, `AccountLoadingActivity` | `lib/features/auth/` (`SignInView`, `SignInViewModel`, `SignInCompactView`, `SignInWideView`) + `HttpAuthApi` (`POST /api/v1/auth/login`, `POST /api/v1/auth/logout`, `GET /api/v1/auth/me`) | **Wave A (Active)** |
| **School / Role / Child Switcher** | `start/school_selection/` (`school_selection_main_*`), `start/account_selection/` (`account_selection_*`) | `AccountSchoolSelectionActivity`, `AccountSelectionActivity`, `AccountStudentSelectionActivity` | `lib/features/context/` (`ContextSwitcherSheet`, `ContextSwitcherViewModel`) + `HomeShellView` header selector (`POST /api/v1/context/switch`) | **Wave A (Active)** |
| **App Shell & Navigation** | `tab/tab_layout_*` (mobile/tablet/desktop/web), `tab_general_vm.dart`, `error_view.dart` | `MainActivity`, `DashboardActivity` | `lib/features/home/HomeShellView` (compact `NavigationBar` `<720px`, wide `NavigationRail` `>=720px`), `ConfigurationErrorView` (fail-closed) | **Wave A (Active)** |
| **Attendance (Daily & Period)** | `tab_lists/attendance/` (`student_daily/`, `student_lecture/`, `my/student/`) | `AttendanceDailyStudentsListActivity`, `AttendancePeriodStudentsListActivity`, `AttendanceMyStudentActivity` | `lib/features/attendance/` (`AttendanceView`, `AttendanceViewModel`) supporting Teacher/Principal/Admin daily/period roll call (`POST /api/v1/attendance`) & Student/Guardian read view (`GET /api/v1/attendance`) + `GET /api/v1/schools/{id}/classes` | **Wave A (Active)** |
| **Notices** | `tab_lists/desk/notice_sent/`, `tab_lists/guest_school/notices_my/`, `tab_lists/home/notifications/` | `NoticeActivity`, `NoticeCreateActivity`, `NotificationsActivity` | `lib/features/notices/` (`NoticesView`, `NoticesViewModel`, `NoticeDetailView`, `NoticeComposerView`, `NoticeComposerViewModel`) for `GET /api/v1/notices`, `GET /api/v1/notices/{id}`, `POST /api/v1/notices` | **Wave A (Active)** |
| **Timetable** | `tab_lists/timetable/` (`my_timetable/`, `school_upcoming/`, `timetable/`) | `TimetableActivity`, `TimetableUpcomingActivity`, `TimetableTemplateActivity` | `lib/features/timetable/` (`TimetableView`, `TimetableViewModel`) for `GET /api/v1/timetable` (daily & template fallback) | **Wave A (Active)** |

### 3.2 Wave B — School Operations & `Aya Learn` Parity Modules (Delivered)

| Domain | Legacy `stable/aya` Views (`lib/ui/views/`) | Android Native Baseline | New `stacks/flutter/` & `/api/v1/*` Implementation | Status |
|---|---|---|---|---|
| **Attendance Extended** | `tab_lists/attendance/{absentees,defaulters_list,employee_daily,employee_hourly}` | `AttendanceDefaulterStudentsListActivity`, `AttendanceDailyEmployeesListActivity` | `lib/features/attendance/` (`Defaulters` & `Staff` segments, `GET /api/v1/attendance/defaulters`, `GET`/`POST /api/v1/attendance/employees`) | **Wave B (Active)** |
| **Classes & School Structure** | `tab_lists/school_structure/{classes,classrooms,division}`, `tab_lists/app_structure/*` | `AppStructureActivity`, `TeacherClassesListActivity`, `ClassesActivity` | `lib/features/school_ops/` (`Structure` tab: classes/divisions, classrooms, subject allocations via `/api/v1/schools/{id}/structure`) | **Wave B (Active)** |
| **Fees & Ledger** | `tab_lists/fees/*` (6 subdirs), `tab_lists/finances/cash_flow_monthly/` | `CollectFeeActivity`, `CreateEditViewFeeActivity`, `CashFlowMonthlyListActivity` | `lib/features/fees/` (`Student Dues`, `Fee Catalog`, `Cash Flow`, `Salaries` via `/api/v1/fees/*`, `/api/v1/finances/cashflow`) | **Wave B (Active)** |
| **Exams, Results & Exam Coach** | `tab_lists/exam_section/*` (3 subdirs), `tab_lists/evaluate/*`, `tab_lists/home/{e_and_r_*,t_and_a_*}` | `ExamMainListOfExamsActivity`, `ExamCoachEvaluateListOfStudentsActivity`, `GuestResultActivity` | `lib/features/exams/` (`Exams`, `Exam Coach`, `Guest Results` via `/api/v1/exams/*`, `/api/v1/exam-coach/goals`, `/api/v1/guest-schools/{guest_school_id}/results`) | **Wave B (Active)** |
| **Lecture Feedback & Doubts** | `tab_lists/feedback/{doubts,give,results}` | `FeedbackGiveActivity`, `FeedbackResultsActivity`, `FeedbackDoubtChatActivity` | `lib/features/feedback/` (lecture polls & doubt reply threads via `/api/v1/feedback` and `/api/v1/feedback/{id}/doubts`) | **Wave B (Active)** |
| **Assignments, Library, Quizzes & Flashcards** | `tab_lists/desk/{assignment,session_planner,sessions_my,lectures_my,achievements_my}`, `tab_lists/library/*`, `tab_lists/conversations/*`, `others/video_lecture/` | `AssignmentSubmissionActivity`, `QuizActivity`, `AnswerImageEditorActivity`, `KidsLibraryActivity` | `lib/features/learning/` (`Assignments`, `Sessions`, `Library`, `Quizzes`, `Conversations`, `Flashcards`, `Plans & Badges` via `/api/v1/assignments*`, `/sessions*`, `/library*`, `/quizzes*`, `/conversations*`, `/review/flashcards`, `/lesson-plans*`, `/achievements*`) | **Wave B (Active)** |
| **Holidays, Requests & Enquiries** | `tab_lists/desk/{holidays,requests}`, `tab_lists/enquiries/*`, `tab_lists/home/client_reminder_notes/`, `tab_lists/client_request/` | `HolidaysActivity`, `RequestsActivity`, `CreateEditViewEnquiryActivity` | `lib/features/campus_ops/` (`Holidays`, `Requests`, `Leaves`, `Enquiries`, `Medical`, `Support` via `/api/v1/holidays*`, `/requests*`, `/enquiries*`, `/medical-emergencies`, `/support-tickets`) | **Wave B (Active)** |
| **Staff Salaries & Leaves** | `tab_lists/finances/salaries_*` (4 subdirs), `tab_lists/desk/requests/` | `SalaryListActivity`, `LeaveRequestsActivity` | `lib/features/fees/` (`Salaries` tab, `/api/v1/salaries`) + `lib/features/campus_ops/` (`Leaves` tab, `/api/v1/leaves`) | **Wave B (Active)** |
| **School Users & Subscriptions** | `tab_lists/school_users/*`, `tab_lists/manage_users/*`, `tab_lists/manage_schools/*`, `tab_lists/manage_subscriptions/*`, `tab_lists/guest_school/*`, `tab_lists/home/{dashboard,overview,guest_*}` | `ManageUsers*`, `GuestSchool*`, `BillingCurrentPlan*` | `lib/features/dashboard/` (`/api/v1/dashboard`), `lib/features/school_ops/` (`Directory` & `Guest Schools`), `lib/features/settings/` (`Billing` & `Subscription` via `/api/v1/subscription`) | **Wave B (Active)** |
| **Settings & Privacy-Safe Diagnostics** | `tab_lists/api/*`, `tab_lists/settings/`, `tab_lists/select/` | `ApiLogViewActivity`, `SettingsActivity` | `lib/features/settings/` (`GET`/`PATCH /api/v1/settings`); legacy raw `ApiLogViewActivity` replaced by privacy-safe `Diagnostics` sink | **Wave B (Active)** |

### 3.2b Unified Document Management System (DMS — Delivered)

| Domain | Legacy Reference | Architecture & Schema | New `stacks/flutter/` & `/api/v1/dms/*` Implementation | Status |
|---|---|---|---|---|
| **Unified DMS (Folders, Versions, Entity Links & Audit)** | `student_documents` (`tools/student.php`, Firebase URLs) | `docs/architecture/DMS_DESIGN.md`, `002_aya_dms.sql` (`dms_folders`, `dms_documents`, `dms_document_versions`, `dms_entity_links`, `dms_audit_logs`), `02_demo_dms.sql`, stream-based `StorageAdapterInterface` (`LocalDiskStorageAdapter` + `S3CompatibleStorageAdapter`) | `lib/features/dms/` (`DmsView`, `DmsUploadSheet`, `DmsDetailView` + `HttpDmsApi`) supporting folder/category/search filtering, `?include_legacy=true` read-only `student_documents` compatibility, multipart upload, immutable versioning, entity links, audit trail, and streaming download | **Active (R4)** |

### 3.3 Retired / Permanently Excluded Modules

| Module / Surface | Legacy `stable/aya` Location | Reason for Retirement / Exclusion |
|---|---|---|
| **Scholastic Council** | *(Separate `Aya_Mark_Php_backup` / `scholastic_council` DB)* | Separate project; explicitly excluded by `AGENTS.md`. |
| **Child Camera Biometrics / Headcount** | *(Android `DetectorActivity` + `tensorflow-lite:1.12.0`)* | Explicitly prohibited by child safety & privacy guardrail (no child camera biometrics). |
| **Legacy Polling Chat, Forum, News, Clubs, Contacts** | `tab_lists/social/{chat_list,club,contact,discuss,event,news}` | **Bucket 4 Retire** — Legacy polling chat/social bloat retired. |
| **GIF CMS & Contribute Stub** | `tab_lists/manage_content/{gif,gif_categories}` | **Bucket 4 Retire** — Retired per `MODULE_MIGRATION_PLAN.md`. |
| **School Bus Live GPS, Fleet & User Location Tracking** | `tab_lists/school_structure/{school_bus,school_bus_drivers}`, `tab_lists/location_school_users/`, `others/map_sample.dart` | **Bucket 4 Defer/Retire** — Retired from Wave 1+ core. |
| **Enterprise HR, Tasks/Plans Workflow, Vacancies & Alumni** | `tab_lists/workflow/*`, `tab_lists/vacancies/*`, `tab_lists/applications/*`, `tab_lists/alumni_management/*`, `individual/alumni_management/*`, `tab_lists/home/vacancies_near_me/` | **Bucket 4 Defer/Retire** — Deferred enterprise extras & job board. |
| **Demo / Backup / Empty Template Artifacts** | `views/demo/*`, `start/login/login_desktop_view_backup*.dart`, `views/list/` (empty) | Obsolete starter scaffolding from 2022–2024 repo snapshot. |

---

## 4. Architecture & Guardrail Commitments (`stacks/flutter/`)

1. **Transport Replacement:** Removed the Rust ConnectRPC `WorkspaceClient` (`lib/core/workspace/`) and replaced it with a pure REST/OpenAPI HTTP client (`lib/core/api/aya_api_client.dart`) talking to `/api/v1/*` via `--dart-define=AYA_API_BASE_URL`.
2. **Fail-Closed Production Config:** In `kReleaseMode` (and whenever `AYA_API_BASE_URL` is absent without explicit dev-only `--dart-define=AYA_USE_MOCK=true`), the app renders `ConfigurationErrorView` and never falls back silently to mock credentials or sample data.
3. **Layer & Guardrail Boundaries (`scripts/check-guardrails.ts`):**
   - `packages/aya_ui/` contains pure Material 3 presentation components with zero `package:stacked/`, app imports, or raw prints.
   - `lib/features/**` contains zero `package:http/`, `package:get_it/`, `core/workspace/`, raw `MaterialPageRoute`/`Navigator.push`, raw `Color(0x...)`/`Colors.*`, or raw `print`/`debugPrint`/`dart:developer`.
