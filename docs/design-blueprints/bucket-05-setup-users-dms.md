# Bucket 5 Blueprint — School Setup, Users & DMS 2.0 (Curriculum, Campus Structure, People Directory & Document Vault)

> **Design System:** [DESIGN.md](../../DESIGN.md) (v1.1, Approved)
> **DMS Architecture:** [DMS_DESIGN.md](../../docs/architecture/DMS_DESIGN.md)
> **Atlas Sources:** `02-app-structure-curriculum.md` (9 Activities, 7 Fragments, 15 PNGs) + `03-school-structure.md` (15 Activities, 4 Fragments, 16 PNGs) + `04-manage-users-and-school-users.md` (19 Activities, 20 Fragments, 33 PNGs) + `05-documents-and-dms-baseline.md` (3 Activities, 1 Fragment, 2 PNGs) — total `66` PNGs.
> **Status:** Draft v1.1 — Round 2 Verified (Ready for Approval)
> **Coverage Check:** `46 / 46` Activities + `32 / 32` Fragments = `78 / 78` classes (`100%`).

---

## 1. JIT Screen Consolidation Map (`46 Activities + 32 Fragments` -> `4 URL-Synced Views + Reusable Pickers`)

Legacy Android split school setup, user directories, and documents across 78 classes, two preload crashes (`SchoolStructureSchoolBusSimpleItem:166` and `ManageUsersExStudentsFragment`), an unregistered document upload form (`ActivityNotFoundException`), a dead Lesson Plan clone disguised as a Document form, 3 empty stub activities, a 75-field single-scroll Student form, dead Skype fields, 4 stacked FABs, raw GSTIN leaks, and `"Mange users"` / `"Assignment paper uploaded"` copy-paste typos. Aya consolidates them into **4 URL-synced workspace routes** inside the persistent rail/sidebar (`>=600px`): **Curriculum** (`/app/main/curriculum`, `Main` only), **School Setup** (`/app/:role/school-setup`), **People** (`/app/:role/users`), and **Documents** (`/app/:role/documents`), plus the shared **`AppEntityPickerSheet`** (replacing 63-caller `SelectActivity`) and **`<EntityDocumentVault />`**.

*Plain UI language rule:* Never expose internal database or library terms in visible UI labels. Use **`School Settings`** (not `School Masters` / `Code`), **`Short name (3 letters)`** (not `Code`), **`Term` / `Module`** (not `Course Sem` / `Course Unit`, optional for K-12), **`People`** (not `Users` / `Prime Users`), **`Parents`** (not `Guardians` in casual views), **`Office Staff`** / **`HR Staff`** / **`Admissions`** (not `StaffTypeA–D` / `Reg A`), **`On Aya`** (not `App activated - Yes`), **`Document`** (not `Dossier`), **`Original Papers` / `Cabinet B, Shelf 2`** (not `Physical Custody` / `RACK-B2-041`), **`Office Mail Log` / `Ref No.`** (not `Dak Dispatch Book` / `Mail#`), **`Assigned to`** (not `action-owner`), **`Student or Staff`** searchable picker (not `Owner/Target Entity ID`), **`PDF Preview`** (not `pdfrx`), **`Activity History`** (not `Immutable Audit Log`), **`Who Can View`** (not `Visibility Scope`), **`Verified File`** (not `SHA-256`), **`Staff safety checks`** (not `POCSO` in casual headers), and **`Archive`** (not `Legacy`).

### 1.1 `02-app-structure-curriculum.md` (9 Activities + 7 Fragments = 16)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 1 | `AppStructureActivity` | Activity | `Curriculum` (`/app/main/curriculum`) | **Redesigned** | **`Main` only.** Replaces 7 horizontal tabs with cascading breadcrumb tree (`Streams › Course › Year › Term › Module › Subject › Chapters`). |
| 2 | `AppStructureStreamFragment` | Fragment | `Curriculum` (`streams`) | **Merged** | Shows active-school count chip; click drills directly into filtered Courses. |
| 3 | `AppStructureCoursesFragment` | Fragment | `Curriculum` (`courses`) | **Merged** | Stream filter chips; normalizes `numberOfSchools` type consistency. |
| 4 | `AppStructureCourseYearFragment` | Fragment | `Curriculum` (`years`) | **Merged** | Grouped under parent Course with inline term count. |
| 5 | `AppStructureCourseSemFragment` | Fragment | `Curriculum` (`terms`) | **Merged** | Labeled **`Term`**; surfaces `"Set Current Term"` inline. |
| 6 | `AppStructureCourseUnitFragment` | Fragment | `Curriculum` (`modules`) | **Merged** | Labeled **`Module`**; optional toggle (`has_course_unit`) so K-12 schools skip it. |
| 7 | `AppStructureSubjectFragment` | Fragment | `Curriculum` (`subjects`) | **Merged** | Course + Mandatory/Optional filter chips; enforces `varchar(3)` short name. |
| 8 | `AppStructureChaptersFragment` | Fragment | `Curriculum` (`chapters`) | **Redesigned** | Drag-to-reorder `chapter_position` via `ReorderableListView` instead of typing integers. |
| 9 | `CoursesListOfferedBySchoolActivity` | Activity | `School Setup` (`?section=courses-fees`) | **Fixed & Merged** | Fixes GSTIN `27AABCS1429B1Z5` leak in tax/pre-tax rows; tabular currency (`₹ 18,000.00`, `18% GST`); merges with Fees catalog (Bucket 6). |
| 10 | `CreateEditAppStructureStreamActivity` | Activity | `Curriculum Inspector` (`sheet=edit`) | **Redesigned** | Single TopAppBar `Edit` + bottom `Save` CTA (removes dual overlapping FABs). |
| 11 | `CreateEditAppStructureCoursesActivity` | Activity | `Curriculum Inspector` (`sheet=edit`) | **Merged** | Inline Stream dropdown (no `SelectActivity` round-trip). |
| 12 | `CreateEditAppStructureCourseYearActivity` | Activity | `Curriculum Inspector` (`sheet=edit`) | **Merged** | Auto-clears stale child `course_id` when parent Stream changes. |
| 13 | `CreateEditAppStructureCourseSemActivity` | Activity | `Curriculum Inspector` (`sheet=edit`) | **Merged** | Derives Stream/Course read-only from selected Year. |
| 14 | `CreateEditAppStructureCourseUnitActivity` | Activity | `Curriculum Inspector` (`sheet=edit`) | **Merged** | Unified configurable Academic Term/Module inspector. |
| 15 | `CreateEditAppStructureSubjectActivity` | Activity | `Curriculum Inspector` (`sheet=edit`) | **Fixed & Merged** | **Fixes double `"Edit - Edit Subject"` header** and enforces `maxLength: 3` matching `subjects.subject_abb varchar(3)`. |
| 16 | `CreateEditAppStructureChaptersActivity` | Activity | `Curriculum Inspector` (`sheet=edit`) | **Fixed & Merged** | Replaces `textPersonName` position field with numeric/drag-sort order; direct searchable Subject picker. |

### 1.2 `03-school-structure.md` (15 Activities + 4 Fragments = 19)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 17 | `SchoolStructureActivity` | Activity | `School Setup` (`/app/:role/school-setup`) | **Fixed & Redesigned** | **Kills `SchoolStructureSchoolBusSimpleItem:166` NPE blocking Tab 2** by moving Buses & Drivers to Fleet (Bucket 9). |
| 18 | `SchoolStructureClassroomsFragment` | Fragment | `School Setup` (`?section=classrooms`) | **Redesigned** | Simple Building / Floor / Capacity rows (no raw GPS polygons). |
| 19 | `SchoolStructureClassFragment` | Fragment | `School Setup` (`?section=classes`) | **Merged** | Shows academic term badge (`2026-27`), student rollup, and inline `Add Section`. |
| 20 | `SchoolStructureDivisionFragment` | Fragment | `School Setup` (`?section=divisions`) | **Fixed & Merged** | Decoupled from crashing Bus tab; sticky class headers + class teacher & monitor chips. |
| 21 | `CreateEditViewClassActivity` | Activity | `Class Inspector` (`sheet=edit`) | **Redesigned** | Collapsible sections (`Basics`, `Academic Dates`, `Chat Rules`, `Attendance Alerts`); removes overlapping `fab_edit`. |
| 22 | `CreateEditViewDivisionActivity` | Activity | `Section Inspector` (`sheet=edit`) | **Fixed & Redesigned** | **Kills 4 stacked FABs** (folds Monitors, Gallery & Class Teacher into tabs); **purges `check_box_track_student_location_during_school_hours` & `check_box_auto_attendance`**. |
| 23 | `CreateEditViewDivisionImageActivity` | Activity | `Section Gallery` tab | **Fixed & Merged** | Multi-photo album upload; **replaces `"Delete page"` typo with `"Delete photo"`**. |
| 24 | `CreateEditViewClassroomActivity` | Activity | `Room Inspector` (`sheet=edit`) | **Fixed & Redesigned** | **Purges mandatory 5-point GPS `lat/lan` polygon**; replaces with simple Building / Floor / Capacity form. |
| 25 | `DivisionMonitorsListActivity` | Activity | `Section` -> `Monitors` tab | **Merged** | Confirm dialog / Undo snackbar on `Remove`. |
| 26 | `CreateDivisionMonitorStudentActivity` | Activity | `Add Monitors` bottom sheet | **Merged** | Multi-select student checkboxes inside `AppEntityPickerSheet`. |
| 27 | `TeacherClassesListActivity` | Activity | `People` -> `Workload` tab | **Merged** | Unified Teacher Workload view instead of 3 separate list screens. |
| 28 | `CreateTeacherClassActivity` | Activity | `Assign Class` sheet | **Merged** | Multi-select class chips on Teacher profile. |
| 29 | `TeacherDivisionSubjectsListActivity` | Activity | `People` -> `Workload` tab | **Merged** | Shows weekly timetable hours next to each Section + Subject pair. |
| 30 | `CreateTeacherDivisionSubjectActivity` | Activity | `Assign Subject` sheet | **Fixed & Merged** | **Fixes copy-paste `"Class - "` label bug on Subject picker**; filters subjects to chosen Class's Year. |
| 31 | `TeacherSubjectsListActivity` | Activity | `People` -> `Workload` tab | **Merged** | Merges eligible subjects with active section assignments. |
| 32 | `CreateTeacherSubjectActivity` | Activity | `Assign Subject` sheet | **Merged** | Dedicated multi-select Subject picker (stops reusing Class layout). |
| 33 | `StudentSubjectsListActivity` | Activity | `Student Profile` -> `Subjects` tab | **Redesigned** | Splits locked **`Core Subjects`** from editable **`My Electives`** (`Add elective` / `Drop` + confirm). |
| 34 | `SelectActivity` | Activity | `AppEntityPickerSheet` (`aya_ui`) | **Redesigned** | Replaces 63-caller `startActivityForResult` round-trip with reusable `60%/92%` searchable modal sheet + multi-select chips. |
| 35 | `SelectFragment` | Fragment | `AppEntityPickerSheet` body | **Merged** | Clean avatar, name, role subtitle, and optional attendance status dot. |

### 1.3 `04-manage-users-and-school-users.md` (19 Activities + 20 Fragments = 39)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 36 | `ManageUsers` | Activity | `People` (`/app/main/users?scope=global`) | **Fixed & Redesigned** | **Fixes `"Mange users"` typo.** Unifies 11 scrollable tabs into one searchable `DataTable` + role filter chips. |
| 37 | `ManageUsersUsersFragment` | Fragment | `People` (`scope=global&role=auth`) | **Merged** | Standardized JSON envelope (`{ items, groups, error }`). |
| 38 | `ManageUsersPrimeUsersFragment` | Fragment | `People` (`scope=global&role=prime`) | **Merged** | Shown under `Main` account filter only (hidden from school staff). |
| 39 | `ManageUsersStudentFragment` | Fragment | `People` (`role=student`) | **Merged** | Same unified directory table. |
| 40 | `ManageUsersTeacherFragment` | Fragment | `People` (`role=teacher`) | **Merged** | Same unified directory table. |
| 41 | `ManageUsersParentsFragment` | Fragment | `People` (`role=parent`) | **Fixed & Merged** | **Fixes `"Student - null"` display bug** with `"Not linked yet"`. |
| 42 | `ManageUsersStaffFragment` | Fragment | `People` (`role=staff`) | **Merged** | Filterable by team (`Admissions`, `HR Staff`, `Accounts`, `Operations`). |
| 43 | `ManageUsersPrincipalFragment` | Fragment | `People` (`role=principal`) | **Fixed & Merged** | Unblocked by retiring adjacent Tab 7 preload crash. |
| 44 | `ManageUsersExStudentsFragment` | Fragment | `People` (`role=alumni`) | **Fixed & Merged** | **Kills Tab 7 preload crash blocking Tabs 6–8.** |
| 45 | `ManageUsersSchoolAdminFragment` | Fragment | `People` (`role=school_admin`) | **Fixed & Merged** | Unblocked by Tab 7 fix; protected by privilege ceiling. |
| 46 | `ManageUsersTrusteeFragment` | Fragment | `People` (`role=trustee`) | **Merged** | Same unified directory table. |
| 47 | `ManageUsersMainFragment` | Fragment | `People` (`scope=global&role=main`) | **Merged** | `Main` super-admin only. |
| 48 | `SchoolUsersActivity` | Activity | `People` (`/app/:role/users`) | **Redesigned** | Unifies 8 tabs with unified API envelope (fixes polymorphic JSON mismatch with `ManageUsers`). |
| 49 | `SchoolUsersStudentsFragment` | Fragment | `People` (`role=student`) | **Fixed & Merged** | **Fixes clipped `"Gr"`/`"KG-"` badges**, gender pink/blue avatars, and redundant class lines under section headers. |
| 50 | `SchoolUsersGuardiansFragment` | Fragment | `People` (`role=parent`) | **Merged** | Labeled **`Parents`**; clean contact row + `"On Aya"` badge. |
| 51 | `SchoolUsersTeachersFragment` | Fragment | `People` (`role=teacher`) | **Fixed & Merged** | **Replaces raw `"teacherSubjects_1"` key** with readable subject chips. |
| 52 | `SchoolUsersStaffFragment` | Fragment | `People` (`role=staff`) | **Merged** | Shows plain team tag (`Admissions`, `HR Staff`, `Accounts`, `Operations`). |
| 53 | `SchoolUsersPrincipalsFragment` | Fragment | `People` (`role=principal`) | **Merged** | Same unified directory row. |
| 54 | `SchoolUsersExStudentsFragment` | Fragment | `People` (`role=alumni`) | **Merged** | Alumni roster links cleanly to Bucket 7. |
| 55 | `SchoolUsersTrusteesFragment` | Fragment | `People` (`role=trustee`) | **Merged** | Same unified directory row. |
| 56 | `SchoolUsersSchoolAdminsFragment` | Fragment | `People` (`role=school_admin`) | **Merged** | Same unified directory row. |
| 57 | `StudentActivity` | Activity | `Child Profile` (`/app/:role/users/:id`) | **Redesigned** | Clean `ListItem` rows (replaces underlined read-only `EditText` boxes + dead Skype). **Minor-privacy rule (`DESIGN.md` §5.3):** hides phone, email, and direct contact actions on minor student profiles unless school policy explicitly enables them. |
| 58 | `StudentParentsListActivity` | Activity | `Family & Emergency Contacts` | **Redesigned** | Replaces `"App activated - Yes"` with **`"Mother • On Aya"`**; single clear `Call` button (zero overlapping FABs). |
| 59 | `SupervisorActivity` | Activity | `Profile` -> `Reporting` tab | **Merged** | Shows manager card + quick message action. |
| 60 | `EmployeeSubordinatesListActivity` | Activity | `People` -> `Org Tree` tab | **Redesigned** | Interactive Principal -> Dept Head -> Staff tree with confirm on `Remove`. |
| 61 | `CreateEmployeeSubordinateActivity` | Activity | `Assign Direct Reports` sheet | **Merged** | Multi-select picker (stops reusing Teacher Class layout). |
| 62 | `FilterActivity` | Activity | Inline `FilterChip` bar + sheet | **Fixed & Merged** | **Fixes `"Course - "` typo on Stream filter.** |
| 63 | `FragmentDialogError` | Fragment | `MaterialAlertDialog` / inline state | **Merged** | Actionable Retry / Dismiss dialogs replacing bare error popup. |
| 64 | `CreateEditViewManageUsersStudentActivity` | Activity | `Add/Edit Student` 3-Step Wizard | **Fixed & Redesigned** | **Splits 75-field ScrollView into 3 steps:** `1. Basics & Class` (Email optional) -> `2. Health & Safety` (**location tracking off/purged**) -> `3. Link Parents`. Fixes FAB overlapping DOB; drops Skype. |
| 65 | `CreateEditViewManageUsersTeacherActivity` | Activity | `Profile Drawer` (`role=teacher`) | **Fixed & Merged** | **Fixes `"Teacher activate app"` copy-paste label on `can_upload_videos`**; drops Skype; adds `<EntityDocumentVault />`. |
| 66 | `CreateEditViewManageUsersGuardianActivity` | Activity | `Profile Drawer` (`role=parent`) | **Merged** | Links to shared family record via `AppEntityPickerSheet`; drops Skype. |
| 67 | `CreateEditViewManageUsersStaffActivity` | Activity | `Profile Drawer` (`role=staff`) | **Merged** | Team picker (`Admissions`, `HR Staff`, `Accounts`, `Operations`), shift, supervisor, `<EntityDocumentVault />`; drops Skype. |
| 68 | `CreateEditViewManageUsersPrincipalActivity` | Activity | `Profile Drawer` (`role=principal`) | **Merged** | Welcome message + org links + vault; drops Skype. |
| 69 | `CreateEditViewManageUsersExStudentActivity` | Activity | `Profile Drawer` (`role=alumni`) | **Merged** | Clean batch/division selectors; drops Skype. |
| 70 | `CreateEditViewManageUsersTrusteeActivity` | Activity | `Profile Drawer` (`role=trustee`) | **Merged** | Clean contact + role summary; drops Skype. |
| 71 | `CreateEditViewManageUsersSchoolAdminActivity` | Activity | `Profile Drawer` (`role=school_admin`) | **Merged** | Privilege-ceiling protected; drops Skype. |
| 72 | `CreateEditViewManageUsersUsersActivity` | Activity | — | **Retired** | Empty `ConstraintLayout` stub (0 widgets, unused endpoint). |
| 73 | `CreateEditViewManageUsersPrimeUserActivity` | Activity | — | **Retired** | Empty `ConstraintLayout` stub (0 widgets). |
| 74 | `CreateEditViewManageUsersMainActivity` | Activity | — | **Retired** | Empty `ConstraintLayout` stub (0 widgets, unused endpoint). |

### 1.4 `05-documents-and-dms-baseline.md` (3 Activities + 1 Fragment = 4)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 75 | `EmployeeStudentDocumentsListActivity` | Activity | `Documents` / `<EntityDocumentVault />` | **Redesigned** | Compact file row (`PDF · 420 KB · Verified File · Dec 18`) replacing oversized blank white box & raw timestamp. |
| 76 | `CreateEditViewDocumentActivity` | Activity | `Upload Document` sheet (`dms_upload_sheet`) | **Fixed & Redesigned** | **Fixes `ActivityNotFoundException` (missing from `AndroidManifest.xml`).** Replaces `"Assignment paper uploaded"` typos & `docs.google.com/viewer` PII leak with direct authenticated upload (`local`/`r2`). |
| 77 | `CreateEditViewStudentEmployeeDocumentActivity` | Activity | — | **Retired** | Dead copy-paste clone (0 callers, posts to `lessonPlan/createUpdateLessonPlanPage`). |
| 78 | `SingleImageDialogFragment` | Fragment | `DmsInlinePreview` (PDF + zoom viewer) | **Redesigned** | Inline pinch-zoom image & PDF preview directly inside Aya with Download / Print. |

---

## 2. 11-Role + Sub-Tier RBAC Matrix (Positive Allowlist — Fail-Closed)

Covers all **27 verbatim legacy `USER_SUB_ACCOUNT_TYPE` strings** (`DESIGN.md` §5.1). **Strict fail-closed rule:** generic `Staff` or any account with unknown/null `staffDepartment` gets **NONE (`403 Forbidden`)** until `SchoolAdmin` assigns a department — NEVER `registrar`. All `StaffTypeA–D` accounts are bound by a strict **privilege ceiling** (`canProvisionRole(targetRole)`): none of `StaffTypeA`, `StaffTypeB`, `StaffTypeC`, or `StaffTypeD` can create, edit, change another staff member's `staffDepartment`, or block peer/higher roles (`SchoolAdmin`, `Principal`, `Trustee`, `Main`). Each staff department has a **positive single-vault allowlist** (all other vaults denied with `403`).

| Role & Verbatim Legacy Sub-Types | Global Curriculum (`/curriculum`) | School Setup & Settings | People Directory (`/users`) | Documents & Office Tools (`/documents`) |
|---|---|---|---|---|
| **1. Junior Kids** (`MaleStudentJr`, `FemaleStudentJr`) | Hidden (`403`) | Hidden (`403`) | Hidden (`403`) | Hidden (`403`) |
| **2. Student (Sr)** (`Student`, `MaleStudent`, `FemaleStudent`, `MaleStudentSr`, `FemaleStudentSr`) | Hidden (`403`) | Own electives (`StudentSubjects`) only | Own parents (`StudentParentsList`) only | Read-only own docs (`student_id == auth.uid`); **never** sees `staff`/`vendor`/`school_bus` checklists |
| **3a–3b. Teacher A/B** (`Teacher`, `TeacherTypeA`, `TeacherTypeB`) | **Hidden (`403`)** (no global edits) | Read-only own classes/rooms | Read-only own roster & Supervisor | Read non-private school/class/division docs; edit/version/delete **strictly own-created or assigned class/division docs** (never arbitrary student/guardian/school docs) |
| **4a–4c. Guardian A–C** (`Guardian`, `GuardianTypeA`, `GuardianTypeB`, `GuardianTypeC`) | Hidden (`403`) | Hidden (`403`) | Read-only linked ward (`StudentActivity`, minor privacy enforced) | Read-only ward docs via frontend route `?student=<id>` mapped to API query **`?student_id=<linkedChild>`** (`403 forbidden_child_link`); never sees `staff`/`vendor`/`school_bus` checklists |
| **5. Generic Staff (Unassigned)** (`Staff`) | Hidden (`403`) | Hidden (`403`) | Hidden (`403`) | **NONE (`403`)** — fail closed until `SchoolAdmin` assigns a department |
| **5a. Staff Type A — Admissions** (`StaffTypeA`) | Hidden (`403`) | Read-only classes/sections | Onboard/edit Students & Parents only (**privilege ceiling; no role/dept escalation**) | **Allowlist: `admissions_office` only.** Verify admission files, missing-doc reminders, Bonafide/TC generation, Original Papers, Office Mail Log. **Deny all other vaults (`403`)** |
| **5b. Staff Type B — HR Staff** (`StaffTypeB`) | Hidden (`403`) | Hidden (`403`) | Onboard/edit Teachers & Staff profiles only (**cannot modify `staffDepartment` or block peer/higher admins**) | **Allowlist: `hr_confidential` only.** Personnel files, staff safety checks, Offer/Experience letters. **Deny all other vaults (`403`)** |
| **5c. Staff Type C — Accounts** (`StaffTypeC`) | Hidden (`403`) | Read-only Courses & Fees | Read-only contact lookup | **Allowlist: `accounts_finance` only.** Fee concession proofs, vendor invoices/vouchers, 80C/No-Dues certificates. **Deny all other vaults (`403`)** |
| **5d. Staff Type D — Operations** (`StaffTypeD`) | Hidden (`403`) | Read-only Rooms/Buses | Hidden (`403`) | **Allowlist: `operations_compliance` only.** Bus Fitness/Insurance/PUC, Fire/Building NOCs, Board Affiliation renewals. **Deny all other vaults (`403`)** |
| **6. Principal** (`Principal`) | **Hidden (`403`)** | Read-only oversight | School-wide read + Org Tree oversight | School-wide read/audit oversight (every sensitive view/download logged in Activity History) |
| **7. School Admin** (`SchoolAdmin`) | **Hidden (`403`)** (local school config only) | **Full CRUD** (`canManageSchoolStructure`, `canManageSchoolMasters`) | Full school user CRUD (up to school-level roles; assigns `staffDepartment`) | Full school Documents oversight + configuration + immutable Activity History |
| **8. Trustee** (`Trustee`) | Hidden (`403`) | Read-only aggregate | Read-only aggregate | Read-only executive oversight (immutable Activity History) |
| **9. Ex-Student** (`ExStudent`, `ExStudentMale`, `ExStudentFemale`) | Hidden (`403`) | Hidden (`403`) | Hidden (`403`) | Read-only own historical documents & certificates |
| **10. Guest** (`Guest`) | Hidden (`403`) | Public `Courses Offered` only | Hidden (`403`) | Hidden (`403`) |
| **11. Main** (`Main`) | **Exclusive CRUD** (`canManageGlobalCurriculum`) | Cross-school read audit | Global `ManageUsers` audit (requires **explicit `schoolId`**, never `?? 1`) | Tenant-scoped audit only |

---

## 3. Side-by-Side 3-Platform Layout Blueprints

*Shared tokens across all 3 platforms:* `8px` spacing grid, max `5` font sizes per screen, `150ms ease-out` transitions, `minTouchTargetHeight: 52px` (`56px` for Junior Kids) — including **filter chips, dropdowns, and icon buttons** — and `Wrap`/horizontal scroll with fade cue for multi-chip bars.

**Async State Contract (every Setup / People / Documents view):**
- **Loading:** Shimmer skeleton rows/trees matching final geometry (never bare `LinearProgressIndicator` or blank spinner).
- **Empty / Empty Search:** Plain explanation + 1 clear CTA (e.g., `"No classes yet. Add your first class."` or `"No matches for 'rohan'. Clear search."`).
- **Uploading / Failed Upload Retry:** Per-file progress row with inline `Retry` / `Remove` (no silent loss).
- **Offline:** `"You're offline. Viewing works, but uploads and edits pause until you reconnect."` + `Retry` (cached directories/docs remain readable).
- **Session Expired:** Preserves in-progress form/wizard draft across re-auth.
- **`403` Denied:** `"You don't have access to this page. Ask your School Admin if you need access."` + `Back to Home` CTA.
- **Error + Retry:** Plain-English message + 1-tap `Retry` (never silent `catch (_) {}` or fake SnackBar).

### 3.1 Mobile Compact (`<600px`) — WhatsApp / Calm Wizards

```text
People (<600px):                  Add Student 1/3 (<600px):      Documents (<600px):
+-----------------------------+   +---------------------------+  +----------------------------+
| [Sunrise v]      [Bell](AV) |   | <- Add Student    ● ○ ○   |  | [Sunrise v]     [Bell](AV) |
| People          [+ Add v]   |   | [ Add Photo (52px)      ] |  | Documents    [+ Scan/Add]  |
| [Search name or roll...   ] |   | Full name:  ____________  |  | [Search | Folder ▾ |⋯]     |
| (All)(Students)(Parents) →  |   | Phone:      ____________  |  | (Files)(Needs Review 2) →  |
|-----------------------------|   | Date of birth: [Pick   ]  |  |----------------------------|
| (RD) Rohan Deshmukh         |   | Class & Section: [10-A v] |  | [PDF] Birth Certificate    |
|      10-A · Roll 14     [>] |   | Email (optional): ______  |  |       240 KB · Verified [>]|
|-----------------------------|   |  (discard draft confirm)  |  |----------------------------|
| (AP) Asha Patel             |   |   [sticky above keyboard] |  | [JPG] Bus Fitness Permit   |
|      10-A · Roll 7      [>] |   | [   Next: Health (52px) ] |  |   1.1 MB · Due in 12 days  |
+-----------------------------+   +---------------------------+  +----------------------------+
```

- **Add Student Steps 2–3 (`<600px`):** `2/3 Health & Safety` (Blood group, Allergies, Special needs; **zero location tracking or biometrics**) -> `3/3 Link Parents` (searchable `AppEntityPickerSheet` linking shared family record; Email optional for students). Discard-draft confirmation protects half-filled forms.
- **Documents (`<600px`):** Keeps standard `56dp` top bar (`Context Pill`, `Bell`, `Avatar`) and collapses Folder picker + Filters into one compact bar. `Review Uploads` supports WhatsApp-style **swipe right = Approve, swipe left = Reject + reason sheet**. Secondary **`Office Tools`** menu (`⋯`) gives mobile access to `Certificates`, `Office Mail Log`, and `Original Papers`.
- **School Setup / Curriculum (`<600px`):** Drill-down breadcrumb rows (`Classes › 10-A › Monitors`) with single `+ Add` sheet. **People sub-views:** `Workload Matrix` renders as stacked teacher cards; `Org Tree` renders as an indented collapsible list.
- **Reusable `AppEntityPickerSheet` & `<EntityDocumentVault />`:** `60%/92%` detents (keyboard-safe), live search, multi-select chips, and optional attendance status dot; 1-tap `Scan / Add` camera-crop sheet with `"What is this document?"` plain picker, human file sizes (`240 KB`), and per-file progress/retry rows.

### 3.2 Web Medium (`600–1199px`) — WhatsApp Web 2-Pane Split

*Persistent `72px` compact icon-only `NavigationRail`. Strictly 2-pane (`>= 720px` inner `LayoutBuilder`, i.e., viewport `>= 792px`; single-pane push below `792px`). **Never show a 3rd column below `1440px`.***

- **Curriculum (`Main` only):** Breadcrumb bar (`Streams › Course › Year › Term › Module › Subject › Chapters`) + 2-pane (drillable list left; edit/stats/drag-reorder inspector right).
- **School Setup:** Chips (`Classes & Sections`, `Rooms`, `Teacher Assignments`, `Monitors`, `Courses & Fees`, `School Settings`); Monitors, Gallery & Class Teacher folded into Section tabs (zero stacked FABs).
- **People:** Unified master list (`Search` + Role/`Team` chips) + right detail inspector (Profile, Workload/Reporting, Parents, `<EntityDocumentVault />`).
- **Documents:** Role-gated tabs (`Files`, `Review Uploads`, `Certificates`; **`Office Mail Log`**, **`Original Papers`**, and **`Renewal Alerts`** tucked under **Office Tools**). Folder tree opens in a breadcrumb popover/sheet. Right inspector embeds `DmsInlinePreview` (`PDF Preview` / pinch-zoom), past versions, links & Activity History (no full-screen push hiding rail).

**Deep-Link URL Contracts** *(frontend router uses `?school=<id>&student=<id>` strictly for multi-campus & Guardian ward context, mapped to backend API query **`?student_id=<linkedChild>`**; `Back` clears `:id` / `?sheet=`)*:
- `/app/main/curriculum/:level/:id?path=<s>.<c>...&sheet=create|edit`
- `/app/:role/school-setup/:section/:id?sheet=udise-apaar|create|edit` (`classes|divisions|classrooms|assignments|monitors|courses-fees|settings`)
- `/app/:role/users/:id?role=<k>&team=<d>&q=<t>&tab=profile|academics|hierarchy|vault&sheet=create|edit|link-parent` (`Main`: `&scope=global|school`)
- `/app/:role/documents/:ws/:id?folder=<id>&team=<d>&cat=<c>&archive=1&q=<t>&ver=<vid>&sheet=upload|batch|new-folder|preview` (`ws`: `files|verify|originals|mail-log|certificates|alerts`)

**Keyboard Shortcuts** *(`1–5` reserved for global rail/sidebar nav; ALL single-key shortcuts suppressed inside `EditableText` except `Esc`/`Cmd+K`)*:
- `Cmd/Ctrl+K` command palette, `/` search, `Esc` close sheet -> clear `:id` -> clear search, `j/k` or `↑/↓` list/queue next & prev, `Enter` open/drill, `[`/`]` sub-tabs, `Backspace` up breadcrumb, **`n` new/upload (exclusively)**, `x` multi-select, `v`/`r` approve/reject in Review Uploads queue.

### 3.3 Desktop Expanded (`>=1200px`) — Power-User Workstations

*Persistent collapsible `248↔64px` `AyaDesktopSidebar` (`Cmd/Ctrl+B`). Fluid `maxWidth: null` canvas for tables/splits. On **`1200–1439px`**, use strictly **2 panes** (tree collapses to breadcrumb popover/drawer). **3-pane (`220px` Tree + `>=560px` Queue + `360px` Inspector) opens ONLY at `>= AyaBreakpoints.wideInspectorMin (1440)`** (leaving `612px` for the table with `248px` sidebar) or when `Cmd/Ctrl+B` collapses the sidebar to `64px` at `>=1264px` (leaving `>=620px`!).*

**A. 3-Pane Documents & Office Tools** (`Files | Review Uploads | Certificates | Office Mail Log | Original Papers | Renewal Alerts`)
```text
+-----+----------+----------------------------------+---------------------------+
|248px|220px Tree| Fluid Queue / DataTable (>=560)  | 360px Inspector (>=1440)  |
|Nav  |>School   |[Team][Search /][+Upload][Tools]  | PDF Preview               |
|Rail |>Admissns |[] File / Ref No. |Team      |Stat| [Approve] [Reject+Remind] |
|(⌘B) |>HR Staff |[] TC_041.pdf     |Admissions|Wait| Past versions (Approved)  |
|     |>Estate   |[] IN/0104        |Board     |3d  | Original Papers (Shelf)   |
|     |[Drop     | [Bulk Move | Tag | Export CSV]   | Activity History          |
|     | files]   |                                  |                           |
+-----+----------+----------------------------------+---------------------------+
```
*Real school clerk fixes built in:*
- **40 April Admissions (`Admissions`):** Batch upload lands in an **unmatched-scan staging queue** (preview + quick student assign) before commit; Email optional on Student creation.
- **2-Min Counter Bonafide / Duplicate TC:** Replace raw `Target Student ID (1001)` with searchable **Student name/roll picker** + direct **`Print` / `Download`** CTA on the generated card.
- **Office Mail Log (`Inward/Outward`):** **Auto-generated sequential `IN/OUT` serial numbers**, inline scan upload, **`Assigned to` (`Principal`/staff) picker**, native date picker (not raw `YYYY-MM-DD` text), search, and printable register export.
- **Missing Staff Safety Checks (`HR Staff`):** **1-click `"Send Reminder"`** button directly on missing items (not only on reject) + search & role filter.
- **Original Papers:** Search + **printable handover receipt** with **Cabinet/Shelf label** (e.g., `Cabinet B, Shelf 2`) and **dual-party signature block** (clerk + parent/student).
- **Renewal Alerts (`Operations`):** Configurable **`60 / 30 / 14 / 7`-day windows**, visible bus/driver **owner name**, and inline **`"Upload Renewal"`** action.

**B. People Directory, Org Tree & Teacher Workload Matrix** (replaces 11 + 8 tabs)
```text
+-----+----------------------------------------------------+---------------------+
|248px| [Directory | Workload Matrix | Org Tree][+ Add]    | Slide-Over (440px)  |
|Nav  | [All][Student][Parent][Teacher][Office Staff][Lead]| 3-Step Profile Form |
|     | [] Name         | Role/Team | Class/Load  | Status | 1. Core Info        |
|     | [] R. Kulkarni  | Teacher   | 10A/B 24h   | Active | 2. Health & Safety  |
|     | [] S. Nair      | HR Staff  | Reports to P| Active | 3. Parents & Files  |
+-----+----------------------------------------------------+---------------------+
```

**C. Cascading Curriculum Tree (`Main`) & Campus Setup (`SchoolAdmin`)**
```text
+-----+----------------------------------------------------+---------------------+
|248px| K12 › SSC › Grade 10 › Term 1 › Module 1 › Math    | Node Inspector      |
|Nav  | [Stream›Course›Year›Term›Module]|[Subject]|[Chap]  | Name, Short name    |
|     | (SchoolAdmin: Classes -> Sections -> Rooms)        |   (3 letters max)   |
|     | :: 1. Real Numbers   :: 2. Polynomials (drag)      | Monitors & Gallery  |
+-----+----------------------------------------------------+---------------------+
```

---

## 4. Safety, Privacy, DMS Security & Data Integrity Contract

1. **Zero Cross-Tenant `?? 1` / Hardcoded IDs:** Ban `schoolId ?? 1`, `1001`, `3001`, `103`, `104`, `course_year_id ?? 1`, and `'1'`. Fail closed when `schoolId` is null (prompt `Main` to select a school first).
2. **Fail-Closed Department & Visibility RBAC:** Generic `Staff` and unknown/null `staffDepartment` default to **NONE (`403`)**, never `registrar`. Empty permitted visibility list disables editing (never falls back to all `DmsVisibilityScope.values`). Enforce privilege ceiling on ALL `StaffTypeA–D` accounts (including blocking `StaffTypeB` from changing `staffDepartment`), and add internal RBAC guards inside every ViewModel mutation and `SchoolMastersSheet`.
3. **Child Safety & Zero-PII-Leak DMS:** Purge legacy student location-tracking (`check_box_track_student_location_during_school_hours`, `check_box_enable_location_tracking`), classroom 5-point GPS polygons, and auto-attendance checkboxes. **Zero consumer Gemini API** on under-18 flows; **zero child camera biometrics**. Ban `docs.google.com/viewer`. Stream authenticated bytes into PDF/zoom preview (never pass `presign_token` in URL query strings or launch raw `http*` URLs externally). Map frontend router param `?student=<id>` to backend API query **`?student_id=<linkedChild>`** on every Guardian DMS call. Filter upload checklists by user role so students/parents never see `staff`/`vendor`/`school_bus`. Hide minor student phone/email/contact actions unless policy enables them.
4. **Upload, Schema & Production Safety:** Client + server MIME allowlist & `0 < size <= 10 MiB` validation; validate `expires_at` ISO dates; enforce `subjects.subject_abb <= 3` chars; confirm dialogs or Undo on every destructive delete; remove silent `MockDmsApi`/`MockMastersApi` production fallbacks; dispose dialog controllers and replace empty `catch (_) {}` with real error states.

---

## 5. Concrete Delta vs. Current `stacks/flutter/`

*Package readiness (`pubspec.yaml`):* `pdfrx: ^2.4.8`, `file_picker: ^13.6.3`, `qr_flutter: ^4.1.0`, and `crop_your_image: ^2.0.1` are **already installed** — inline PDF preview, upload picker, QR verification, and scan crop require **zero new dependencies**.

| File | Current Issue / Gap | Required Change After Approval |
|---|---|---|
| `packages/aya_ui/lib/src/app_master_detail_scaffold.dart` | `splitBreakpoint=840` (`L45`), `treeInlineBreakpoint=1120` (`L48`) forces 3-pane squeeze `<1200px`. | Change to `splitDetailMin (720)` and `wideInspectorMin (1440)`. |
| `packages/aya_ui/lib/src/app_page_scaffold.dart` & `app_adaptive_sheet.dart` | `maxWidth<=1120` assert (`L18`) caps desktop splits/tables; `MediaQuery` `720px` check (`L17, 38`). | Allow fluid `maxWidth: null` for splits/tables; use `LayoutBuilder` constraints. |
| `lib/core/dms/dms_models.dart` & `http_dms_api.dart` | Null/unknown `staffDepartment` defaults to `registrar` (`L134–138`); `http_dms_api.dart` omits `?student_id` for guardians (`L84–105`) and sends `presign_token` in query string (`L386`). | Fail closed to `none` (`403`); pass `?student_id=<activeChild>` mapped from route `?student=`; move token out of URL query string. |
| `lib/features/dms/dms_view.dart` & `dms_view_model.dart` | `pushNamed(dmsDetail)` hides rail (`L78, 1074`); `masterFlex:3/detailFlex:2` & `SizedBox(height:820)` clip (`L313, 584–656`); blinds-picks `requirements.first` (`L138–139`); blanket `isBackOfficeOrAdminWriter` lets `StaffTypeD` verify/mutate Admissions/HR/Custody/Mail (`L539, 575, 619, 653, 708, 744, 775`); omits `?student_id` (`L185`); missing `try/catch` (`L607, 683`); fake legacy Download SnackBar (`L849–854`); 4×`40px` row buttons. | Inline right inspector (no rail-hiding push); `>=52px` controls & `<=3`-slot mobile rows; granular dept-scoped capability checks; real error handling & real download/archive message; 6 tabs regrouped (`Office Tools`). |
| `lib/features/dms/dms_backoffice_tabs.dart` & `dms_upload_sheet.dart` | Blanket `isBackOfficeOrAdminWriter` (`L890`); hardcoded IDs (`L582, 1088, 1108–1113`); empty `catch (_) {}` (`L927`); rigid `Row`s (`L1226, 1325`); raw numeric Entity IDs; hardcoded `withinDays: 30`; no missing-doc `"Send Reminder"`, inline scan upload, or `Assigned to` picker; `dms_upload_sheet.dart` exposes `staff`/`vendor`/`school_bus` checklists to students/parents (`L407–425`). | Dept-scoped RBAC; searchable name/roll pickers; `60/30/14/7`-day Renewal Alerts; 1-click reminder & dual-signature handover receipt; sortable desktop `DataTable`s; role-filtered upload checklists + client MIME/10 MiB checks. |
| `lib/features/dms/dms_detail_view.dart`, `dms_detail_view_model.dart`, `dms_inline_preview.dart` | Empty permitted scopes falls back to ALL scopes (`L248–251`); skips `expires_at` validation (`L283`); hardcoded `'1'` (`L359`); `teacher` can edit/delete ANY student/guardian/school doc (`dms_detail_view_model.dart:36–47`); fixed preview heights `300–460` & `maxDialogWidth: 880` (`L30, 37`); launches any `http*` presigned URL externally (`L201–205, 279–286`). | Fail-closed visibility scopes; ISO `expires_at` check; strict creator/assigned-class teacher rule; fluid inline PDF/zoom preview (no external raw URL launch). |
| `lib/features/dms/entity_document_vault.dart` | `studentId ?? 1001` generates PDFs for wrong student (`L379`); omits `?student_id` (`L124`); skips `expires_at` (`L264`); silent `catch (_) {}` (`L430`); `pushNamed` (`L638`); `34×34` buttons & `LinearProgressIndicator`. | Remove `?? 1001`; pass `?student_id`; validate dates; surface errors; skeleton loader & `52px` mobile controls. |
| `lib/features/school_ops/school_ops_view.dart` & `school_ops_view_model.dart` | Silent `MockDmsApi` fallback (`L48`); `maxWidth: 1120` (`L79`); `MediaQuery` (`L330`); `?? 1`/`1001`/`3001`/`103` fallbacks (`view_model:84, 364`; `view:1382, 1449, 1523–1525, 1666–1669, 2256–2258`); lets `SchoolAdmin`/`Principal`/`Teacher` edit global `AppStructure` (`view_model:88–95`); lets `StaffTypeA/B` provision/block admins (`view_model:109–114`, `view:2004–2010, 2134–2165`); unguarded mutations (`view_model:321–694`); missing `maxLength: 3` on subject abb (`L709`); unconfirmed 1-tap deletes (`L1106–1363`); `Card` list instead of `DataTable`/Workload/Org/3-step wizard. | Delete silent mocks & `?? 1` fallbacks; `Main`-only global `AppStructure`; privilege ceiling + internal mutation guards; `maxLength: 3`; confirm/Undo deletes; `DataTable` + 3-step Student Wizard + `ReorderableListView` chapters. |
| `lib/features/settings/school_masters_sheet.dart` & `settings_view.dart` | Zero internal RBAC guard (`L10–154`, relies on `settings_view:239`); silent `MockMastersApi` (`settings_view:59`); `maxDialogWidth: 760` (`L21`), raw `leave_type` default (`L40`), fixed `SizedBox(height: 440)` (`L175–176`); leaked `codeCtrl`/`labelCtrl` (`L101–102`); missing `try/catch` (`L87–154`); non-wrapping `Row` (`L237`). | Internal `SchoolAdmin`/`Main` RBAC guard; remove silent mock; dispose controllers + `try/catch`; fluid sheet height; plain labels & `Wrap` layout. |

---

## 6. Ranked 200% Product Upgrades & Moonshots (Bucket 5 -> Logged in `IDEAS_LEDGER.md`)

| ID | Upgrade | Effort | Impact | Summary |
|---|---|---|---|---|
| `B5-1` | **Board-in-a-Box Setup & 1-Click Year Rollover** | `M` | Pitch-Winner | Seed CBSE/ICSE/State classes, subjects, chapters, and doc rules in 60s; dry-run promote cohorts (`9A -> 10A`, `12 -> Alumni`) with atomic Undo. |
| `B5-2` | **Bulk CSV Roster Importer + Sibling Deduplicator** | `M` | Pitch-Winner | Deterministic mapper with preview merges siblings under one Family Profile by phone/email, assigns roll numbers, and invites 1,000+ users in minutes. |
| `B5-3` | **Unified Directory, Org-Chart & Teacher Workload Matrix** | `M` | High | Replaces 19 fragmented user/assignment screens with one Role-Chip directory, Principal->HOD->Staff tree, and `Division × Subject` weekly-hours conflict grid. |
| `B5-4` | **Keyboard Verification Queue + Missing-Doc Chaser** | `S` | Pitch-Winner | Side-by-side PDF preview vs file (`V` approve, `R` reject + chip, `j`/`↓` next) with completeness `%` and 1-tap reminders for missing/rejected items. |
| `B5-5` | **Public QR-Verified Certificate & TC Portal** | `S` | Pitch-Winner | Generated TC/Bonafide/80C/Experience PDFs embed a signed QR opening a zero-login status page with verified file match, Original/Duplicate count, and revocation state. |
| `B5-6` | **Compliance & Expiry Traffic-Light Radar** | `S` | High | Principal/HR/Estate board turning expiring docs + requirements into Red/Amber/Green readiness for Bus Fitness/PUC, Fire NOCs, **Staff safety checks**, and renewals (`60/30/14/7`-day windows). |
| `B5-M1` | **Moonshot: 1-Click Board Inspection & CA Audit Binder** | `L` | Pitch-Winner | Deterministically compiles an indexed, **Verified** PDF/ZIP evidence binder from confidential vaults, Office Mail Log, and Activity History per statutory checklist. |
| `B5-M2` | **Moonshot: QR Counter Self-Intake & Original Papers Rack Tracker** | `L` | Pitch-Winner | Parents upload admission docs via counter QR into Admissions staging; clerks print shelf labels (e.g., `Cabinet B, Shelf 2`) with dual-confirmed handover receipts. |

*Recommended top 2 to build first:* **`B5-2` (Bulk CSV Importer + Sibling Deduplicator)** and **`B5-5` (Public QR-Verified Certificate Portal)** — added to `IDEAS_LEDGER.md` under **Proposed (Pending User Pick)**.
