# Bucket 7 Blueprint — Back-Office Ops, Hiring & Alumni (Team Work, Jobs & Applications, Alumni Network)

> **Design System:** [DESIGN.md](../../DESIGN.md) (v1.1, Approved)
> **Atlas Sources:** `22-staff-workflow-assign-and-plan.md` (9 Activities, 4 Fragments, 12 PNGs) + `23-vacancies-and-applications.md` (10 Activities, 12 Fragments, 20 PNGs) + `24-alumni-management.md` (4 Activities, 3 Fragments, 6 PNGs) — total `38` PNGs.
> **Status:** Draft v1.1 — Round 2 Verified (Ready for Approval)
> **Coverage Check:** `23 / 23` Activities + `19 / 19` Fragments = `42 / 42` classes (`100%`).

---

## 1. JIT Screen Consolidation Map (`23 Activities + 19 Fragments` -> `3 URL-Synced Views`)

Legacy Android scattered staff operations, teacher hiring, and alumni management across 42 classes, 3 crash defects (`AssignPlanStepsListSubItem:1336`, `AssignChatActivity`/`PlanChatActivity` null role, `VacanciesChatActivity:400`), an inverted `GZipRequest` bug (`CreateEditApplicationSubject.java:1155–1266`), a Google Docs `gview` resume PII leak, a dead 2016 prototype (`WorkFragment`), 5 stacked FABs, and copy-paste strings (`"Delete assign"` on Plans, `"Select course"` on Resume upload, `"Enter support request title..."` in Hiring chat). Aya consolidates them into **3 URL-synced workspace routes** inside the persistent rail/sidebar (`>=600px`): **Team Work** (`/app/:role/workflows`), **Hiring & Jobs** (`/app/:role/hiring`, plus `Main`-only `/app/main/hiring/moderation`), and **Alumni Network** (`/app/:role/alumni`).

*Plain UI language rule:* Never expose internal ERP or DMS terms in visible UI labels. Use **`Team Work`** (`Tasks` | `Projects` | **`Who's Free`** instead of `Assign`/`Plan`/`Unassigned`), **`To Do / Overdue / Done`** (not `PROPOSED`/`EXPIRED`/`CLOSED`), **`2 of 5 steps · 12 staff`**, **`Attachments`** (not `DMS`), **`Find Jobs`** / **`Hiring Tools`** (drop `(6-Tab)`/`(5-Tab)`/`ATS`/`Kanban`), **`Board` / `Applicants Board` / `Resume & Details` / `Review Listings`** (not `Kanban`/`ATS Board`/`Resume Studio`/`Moderation`), **`School Jobs` / `Home Tutors` / `Guest Lectures`** (not `prime_school`/`guest_parent`/`Guest School`), **`Applicants`** (not `Applicant Replies`), **`Resume (PDF)`** (not `DMS 2.0 resume (#12)`), **`HR Team`** (not `StaffTypeB`), **`Graduate` / `Graduating Classes` / `Section` / `Membership Requests` / `Graduation Proof` / `Join Your Class`** (not `Ex-Student` / `Cohorts` / `Batches` / `DMS proof (#12)` / `CLOSED - 1`), **`4+ Tasks`** (not `Busy`), and **`Add Graduate`** for admins (not `"Submit Join Application"`).

### 1.1 `22-staff-workflow-assign-and-plan.md` (9 Activities + 4 Fragments = 13)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 1 | `WorkflowActivity` | Activity | `Team Work` (`/app/:role/workflows`) | **Redesigned** | Splits Leave, Reviews, and Salaries out to their own hubs; keeps `Tasks | Projects | Who's Free`. |
| 2 | `WorkflowUnassignedEmployeesFragment` | Fragment | `Team Work` -> `Who's Free` | **Redesigned** | Workload filter chips (`0 Tasks`, `1–3 Tasks`, `4+ Tasks`) + 1-tap `Assign Task`. |
| 3 | `WorkflowTasksFragment` | Fragment | `Team Work` -> `Tasks` | **Fixed & Merged** | Replaces truncated `"Number of step..."`, neon-green bar, and `PROPOSED`/`EXPIRED` headers with **`To Do / Overdue / Done`** + `"2 of 5 steps · 12 staff"`. |
| 4 | `WorkflowPlansFragment` | Fragment | `Team Work` -> `Projects` | **Merged** | Same unified Work Item model (`kind = task | project`); adds **`Attachments`** vault to Projects. |
| 5 | `AssignPlanPeopleListActivity` | Activity | `Task Drawer` -> `People` | **Merged** | Multi-select searchable staff picker (replaces flat `FilterChip` wall at 50+ staff). |
| 6 | `AssignPlanStepsListActivity` | Activity | `Task Drawer` -> `Steps` | **Fixed & Redesigned** | **Kills `AssignPlanStepsListSubItem.bindViewHolder:1336` NPE crash.** Inline drag-reorder checkboxes inside the drawer. |
| 7 | `CreateEditViewAssignActivity` | Activity | `Task Composer` (`sheet=new-task`) | **Fixed & Redesigned** | Removes 5 stacked FABs; supports post-create edit/reassign, native date picker (not hardcoded `2027-01-15`). |
| 8 | `CreateEditViewAssignStepActivity` | Activity | Inline step row | **Merged** | Eliminates separate Activity & manual `step_number` entry. |
| 9 | `CreateEditViewPlanActivity` | Activity | `Project Composer` (`sheet=new-project`) | **Fixed & Merged** | **Fixes `"Assign has image"`, `"Assign start date"`, and `"Delete assign"` copy-paste bugs on Projects.** |
| 10 | `CreateEditViewPlanStepActivity` | Activity | Inline step row | **Merged** | Unified drag-reorder checklist row. |
| 11 | `AssignChatActivity` | Activity | `Task Drawer` -> `Thread` | **Fixed & Merged** | Guards null `assignUserSubAccountType` crash; restores WhatsApp-style task thread. |
| 12 | `PlanChatActivity` | Activity | `Project Drawer` -> `Thread` | **Fixed & Merged** | Same unified Thread view with null-safe role theming. |
| 13 | `WorkFragment` | Fragment | — | **Retired** | Dead 2016 hardcoded prototype embedding `SingleSalaryFragment` (0 callers). |

### 1.2 `23-vacancies-and-applications.md` (10 Activities + 12 Fragments = 22)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 14 | `VacanciesActivity` | Activity | `Hiring Tools` (`/app/:role/hiring`) | **Redesigned** | Drops `"(6-Tab)"`/`"(5-Tab)"` jargon; grants **`HR Team` (`StaffTypeB`)** full access. |
| 15 | `VacanciesPostFragment` | Fragment | `Hiring` -> `Openings` | **Redesigned** | Clean posting cards; links directly to per-job pipeline. |
| 16 | `VacanciesRepliesFragment` | Fragment | `Hiring` -> `Applicants Board` | **Redesigned** | Per-job board (`Applied -> Shortlisted -> Interviewing -> Offer -> Hired`) + **confirmed Hire to Staff**. |
| 17 | `VacanciesShortlistedFragment` | Fragment | `Hiring` -> `Applicants Board` (`Interviewing`) | **Merged** | Adds native date/time interview scheduler inside applicant card. |
| 18 | `VacancyMessagesFragment` | Fragment | `Hiring` -> `Messages` | **Redesigned** | Private **1-on-1 candidate chat** (replaces vacancy-wide Q&A). |
| 19 | `VacanciesTeacherReviewsFragment` | Fragment | `Hiring` -> `Reviews` | **Merged** | Tied strictly to completed interviews/hires; searchable candidate picker. |
| 20 | `VacanciesNearMeFragment` | Fragment | `Find Jobs` -> `Browse Jobs` | **Redesigned** | Coarse city/radius chips (`School Jobs`, `Home Tutors`, `Guest Lectures`). **Blocked for under-18 students.** |
| 21 | `ManageVacancies` | Activity | `Review Listings` (`/app/main/hiring/moderation`) | **Redesigned** | **`Main` only.** Consolidates 5 channel tabs into 1 filterable table. |
| 22 | `VacanciesManageFragment` | Fragment | `Review Listings` table | **Merged** | Channel pills (`School Jobs`, `Home Tutors`, `Guest Lectures`). |
| 23 | `ApplicationsActivity` | Activity | `Find Jobs` (`My Applications | Profile`) | **Redesigned** | Clear adult candidate portal (strictly blocked for under-18 `Student`/`JuniorKids`). |
| 24 | `ApplicationsPostsFragment` | Fragment | `Find Jobs` -> `My Applications` | **Merged** | Status pills (`Applied`, `Shortlisted`, `Interviewing`, `Offer`, `Hired`). |
| 25 | `ApplicationsBioFragment` | Fragment | `Find Jobs` -> `My Profile` | **Merged** | Clean qualification, experience, and bio card. |
| 26 | `ApplicationsResumeFragment` | Fragment | `Find Jobs` -> `My Profile` (`Resume`) | **Fixed & Redesigned** | **Kills Google Docs `gview` PII leak.** Inline native PDF preview stored under **`hr_confidential`** (not `DmsVisibilityScope.school`). |
| 27 | `ApplicationsSubjectsFragment` | Fragment | `Find Jobs` -> `My Profile` (`Subjects`) | **Merged** | Dynamic subject expertise & per-lecture rate chips. |
| 28 | `ApplicationsReviewsFragment` | Fragment | `Find Jobs` -> `My Profile` (`Reviews`) | **Merged** | Shows verified school feedback left after interviews. |
| 29 | `CandidateProfileActivity` | Activity | `Resume & Details` (right pane) | **Redesigned** | Tabbed pane (`Resume | Chat | Details`) + expand-PDF modal, bio, 5★ reviews, schedule & private chat. |
| 30 | `CreateEditViewJobPostingActivity` | Activity | Split: `Post Job` / `Job Overview` | **Redesigned** | Separates Employer composer from Candidate `View & Apply` (kills 25+ disabled fields). |
| 31 | `CreateEditApplicationBioActivity` | Activity | `Edit Profile` sheet | **Fixed & Merged** | Drops raw home GPS (`check_box_set_current_location_as_home`) for coarse city/radius. |
| 32 | `CreateEditApplicationResumeActivity` | Activity | `Upload Resume` sheet | **Fixed & Merged** | **Fixes `"Select course"` copy-paste button label** -> `"Upload PDF Resume"` + unlink support. |
| 33 | `CreateEditApplicationSubject` | Activity | `Add Subject` sheet | **Fixed & Merged** | **Retires inverted `GZipRequest` bug (`L1155–1266`)** in favor of standard JSON + HTTP gzip. |
| 34 | `CreateEditGuestTeacherReviewActivity` | Activity | `Write Review` sheet | **Merged** | Adds 5★ rating bar & links to completed interview/hire. |
| 35 | `VacanciesChatActivity` | Activity | `1-on-1 Hiring Thread` | **Fixed & Merged** | **Kills `L400` crash on invalid `vacancy_type`** & `"Enter support request title..."` copied hints; adds `View Resume` & `Schedule Interview` chips. |

### 1.3 `24-alumni-management.md` (4 Activities + 3 Fragments = 7)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 36 | `AlumniManagementActivity` | Activity | `Alumni Network` (`/app/:role/alumni`) | **Redesigned** | Replaces 3 flat tabs with `Requests (N) | Graduating Classes | Directory`; swaps admin CTA to **`Add Graduate`**. |
| 37 | `AlumniManagementYearFragment` | Fragment | `Alumni` -> `Graduating Classes` | **Merged** | Expandable `Graduation Year -> Sections` tree + **`Move Grade 12 to Alumni`** dry-run wizard. |
| 38 | `AlumniManagementBatchFragment` | Fragment | Nested under `Graduation Year` | **Merged** | Eliminates separate flat Batch tab. |
| 39 | `AlumniManagementApplicationsFragment` | Fragment | `Alumni` -> `Membership Requests` | **Redesigned** | Searchable queue with `Approve` / outlined `Reject` (custom reason sheet) + guarded bulk approve. |
| 40 | `CreateEditViewExStudentClassActivity` | Activity | `New Graduation Year` sheet | **Fixed & Merged** | **Fixes `"Has division wide student chat room"`** -> `"Turn on class chat"`; restores `is_promoted` + `school_class_id` link. |
| 41 | `CreateEditViewExStudentDivisionActivity` | Activity | `Add Section` sheet | **Merged** | Inline section editing & class chat toggle. |
| 42 | `CreateEditViewExStudentApplicationActivity` | Activity | Split: `Join Your Class` / `Review` / `Rules` | **Fixed & Redesigned** | Splits applicant form, admin review, and verification rules; **fixes orphaned `proofDocumentId` mismatch** & hardcoded reject reason. |

---

## 2. 11-Role + Sub-Tier RBAC Matrix (Positive Allowlist — Fail-Closed)

Covers all **27 verbatim legacy `USER_SUB_ACCOUNT_TYPE` strings** (`DESIGN.md` §5.1). **Strict fail-closed rule:** Default is **`403 Forbidden` / hidden**.
- **Hard Under-18 Isolation:** `JuniorKids` and under-18 `Student` accounts are **strictly blocked (`403`)** from `Team Work`, public `Hiring / Tutoring` listings, candidate portal, recruiter chat, and adult `Alumni` directories/chats (reversing legacy `23:43`). `Guest` access to `Find Jobs` and `Join Your Class` requires **adult age attestation / under-18 check**.
- **Ownership & Anti-Self-Dealing:** Task/Plan edit/close/delete requires `isCreator || isSchoolAdmin`. Guardians with `Home Tutor` enabled can ONLY manage their own `roleType == tutor` postings (`ownerUserId == auth.uid`). Block `app.userId == auth.uid` self-approval on Alumni requests; block **`SchoolAdmin`, `StaffTypeB`, and `Principal`** from self-applying or self-reviewing in their own school's Hiring board. Verify `batch.schoolId == targetSchool` and store all candidate resumes under **`hr_confidential`**.

| Role & Verbatim Legacy Sub-Types | Team Work (`/workflows`) | Hiring & Jobs (`/hiring`) | Alumni Network (`/alumni`) |
|---|---|---|---|
| **1. Junior Kids** (`MaleStudentJr`, `FemaleStudentJr`) | Hidden (`403`) | **Blocked (`403`, under-18)** | **Blocked (`403`, under-18)** |
| **2. Student (Sr)** (`Student`, `MaleStudent`, `FemaleStudent`, `MaleStudentSr`, `FemaleStudentSr`) | Hidden (`403`) | **Blocked (`403`, under-18)** | **Blocked (`403`, under-18)** |
| **3a–3b. Teacher A/B** (`Teacher`, `TeacherTypeA`, `TeacherTypeB`) | View assigned/created; edit/close/delete **`isCreator` only** | Adult candidate portal (`Find Jobs`) if applying externally | Hidden (`403`) |
| **4a–4c. Guardian A–C** (`Guardian`, `GuardianTypeA`, `GuardianTypeB`, `GuardianTypeC`) | Hidden (`403`) | **Own `roleType == tutor` postings only** when policy-enabled (NO school `teacher`/`staff` edits or reviews) | Hidden (`403`) |
| **5. Generic Staff** (`Staff`) | View assigned/created; edit/close/delete **`isCreator` only** | Hidden (`403`) | Hidden (`403`) |
| **5a. Staff Type A — Admissions** (`StaffTypeA`) | View assigned/created; edit/close/delete **`isCreator` only** | Hidden (`403`) | Delegated `Membership Requests` verify (**no self-approval**) |
| **5b. Staff Type B — HR Staff** (`StaffTypeB`) | View assigned/created; edit/close/delete **`isCreator` only** | **Full Hiring Tools** (`hr_confidential` resumes; **no self-apply/self-review**; fixes legacy exclusion!) | Hidden (`403`) |
| **5c. Staff Type C — Accounts** (`StaffTypeC`) | View assigned/created; edit/close/delete **`isCreator` only** | Hidden (`403`) | Hidden (`403`) |
| **5d. Staff Type D — Operations** (`StaffTypeD`) | View assigned/created; edit/close/delete **`isCreator` only** | Hidden (`403`) | Hidden (`403`) |
| **6. Principal** (`Principal`) | School-wide read + own/created write | Interview, review, pipeline oversight & read-only `hr_confidential` resumes (**no self-apply/self-review**) | Read oversight |
| **7. School Admin** (`SchoolAdmin`) | Full school CRUD | Full school Hiring CRUD (**no self-apply/self-review**) | Full Alumni CRUD & Promote (**no self-approval**) |
| **8. Trustee** (`Trustee`) | Read-only executive oversight | Read-only oversight | Read-only oversight |
| **9. Ex-Student** (`ExStudent`, `ExStudentMale`, `ExStudentFemale`) | Hidden (`403`) | Adult candidate portal (`Find Jobs`) | **Adult-only** classes, opt-in Directory & `Join Your Class` |
| **10. Guest** (`Guest`) | Hidden (`403`) | `Find Jobs` (**adult age-gated**: `Browse`, `My Applications`, `Profile`) | Public `Join Your Class` only (**adult age-gated**) |
| **11. Main** (`Main`) | Tenant-scoped audit | **Exclusive `/app/main/hiring/moderation`** (`Review Listings`) | Cross-school audit (explicit `schoolId`, never `?? 1`) |

---

## 3. Side-by-Side 3-Platform Layout Blueprints

*Shared tokens:* `8px` grid (`4px` micro-gap), `16/12/20px` radii, max `5` font sizes, `150ms ease-out`, `minTouchTargetHeight: 52px` (including chips & dropdowns), **`1` primary headline + `1` primary filled CTA**, **`<=3` data slots/row**, **`FontFeature.tabularFigures()`** (counts, fees, distances, timestamps), flat master rows (`outlineVariant` dividers, no nested cards), zero `FittedBox(scaleDown)`.

**Async State Contract (all 3 views):**
- **Loading:** Shimmer skeleton rows/cards matching final layout.
- **Empty / Empty Search:** Plain guidance + 1 CTA (e.g., *"No tasks yet. Tap + New Task to start one."*, *"No applicants yet. Share this job link to invite teachers."*).
- **Offline:** Slim non-blocking top banner (viewing works; creates/approves/messages pause until reconnect) + **`Retry`**.
- **Session Expired (`401`):** Silent token refresh first; falls back to re-auth sheet preserving draft posts/applications/messages.
- **Cache Scope & Sign-Out:** Scoped to `(userId, schoolId, role, studentId)` and wiped on sign-out.
- **System Guards:** `UpdateCheck` (optional banner / mandatory blocking sheet), `503` maintenance, `UserBlocked`, warm `403` (*"You don't have permission to view this. Your school office can enable it if needed."*), and Error + **`Try Again`** (*"Couldn't load this right now. Please try again."*).

### 3.1 Mobile Compact (`<600px`) — WhatsApp Threads & Calm Cards

```text
Task Thread (<600px):             Find Jobs (<600px):             Alumni Requests (<600px):
+-----------------------------+   +-----------------------------+ +-----------------------------+
| <- Bus inspection     [⋯]   |   | [School v]       [Bell](Av) | | [School v]   [⚙] [Bell](Av) |
+-----------------------------+   +-----------------------------+ +-----------------------------+
| ▾ 2 of 5 steps (tap to open)|   | Jobs | Applied | Profile    | | Requests(3)|Classes|Dir     |
|-----------------------------|   | [Search][Math][Near] →      | |-----------------------------|
| [RK] Scan added.     10:12  |   |-----------------------------| | (RD) Rohan Das   [View Doc] |
|       [Me] Checked.  10:14  |   | (S) Math Teacher     1.2 km | |      Class 2022 · Sec A     |
|                             |   |     Sunrise · Open          | | [Approve]   Reject (text)   |
|                             |   |-----------------------------| |-----------------------------|
|                             |   | (S) Physics Tutor    3.4 km | | > 2025 (2 sections · 64)    |
+-----------------------------+   |     City High · Open        | | v 2024 (2 sections · 58)    |
| [+] Message...       [Send] |   +-----------------------------+ |   · Sec A (30)     [Chat]   |
+-----------------------------+   (Upload Resume in Profile tab)  | [    Add Graduate (52px)  ] |
```

- **Team Work (`<600px`):** List screen hosts `Tasks | Projects | Who's Free` + `+ New` / `Edit` sheet; **swipe right = complete applies strictly on list rows** (never inside the message thread). Inside `Task Thread`, `⋯` opens `People` / `Edit`, and the collapsible `2 of 5 steps` strip expands into a clean vertical checklist.
- **Jobs / Resume / Alumni:** Strictly `<=3` slots per job row; `52px` horizontally scrollable filter chips with fade cue; **`Upload Resume` lives in `Profile` tab / `Apply` sheet** (not on Jobs browse). Alumni includes `Requests | Classes | Directory`, `[⚙]` Verification Rules sheet, `Add Graduate` + `Move Grade 12 to Alumni` for admins, `[View Doc]` Graduation Proof preview, primary `Approve` + text/outlined `Reject`, and `52px` spacing around `[Chat]`.

### 3.2 Web Medium (`600–1199px`) — WhatsApp Web 2-Pane Split

*Persistent `72px` compact icon-only `NavigationRail`. Strictly 2-pane via `LayoutBuilder >= 720px` (`>=792px` viewport; single-pane push below `792px`). **Never show a 3rd column `<1440px`.** Flat `280–340px` master + fluid detail (`<=720px` reading).*

**Deep-Link URL Contracts** *(preserve `?school=<id>` for multi-campus & `&student=<id>` strictly on Guardian views — explicitly ignored on non-Guardian views; `Back` closes `?sheet=` then clears `:id`)*:
- `/app/:role/workflows/:tab(tasks|projects|workload)/:id?` (`?sub=steps|people|chat|attachments&filter=&q=&sort=&overdue=1&sheet=new-task|new-project`)
- `/app/:role/hiring/:tab(openings|board|messages|reviews|my-applications|profile)/:id?` & `/app/:role/hiring/board/:jobId?applicant=<id>&sub=pdf|chat|details&q=&sort=` & `Main`-only `/app/main/hiring/moderation/:id?` (`?channel=&role=&stage=&sheet=post|apply|interview|review|resume|hire`)
- `/app/:role/alumni/:tab(directory|classes|requests)/:id?` (`?year=&featured=1&status=&q=&sort=&sheet=new-section|apply|requirements|promote`)

**Keyboard Shortcuts** *(`1–5` global rail only; suppressed inside `EditableText`)*: `Cmd/Ctrl+K` palette, `/` search, `j/k` or `↑/↓` row nav, `Enter` open detail, `Space` multi-select for bulk triage, **`Cmd/Ctrl+Enter` send chat message**, `Esc` close sheet -> clear search -> clear `:id`.

### 3.3 Desktop Expanded (`>=1200px`) — Boards, Resume View & Classes

*Persistent collapsible `248↔64px` `AyaDesktopSidebar` (`Cmd/Ctrl+B`). Fluid `maxWidth: null`. On **`1200–1439px`**, strictly **2 panes** (inspector/thread swaps right pane; `Esc` restores). **3-pane (`220px` + `>=560px` + `360px`) opens ONLY at `>=1440px`** (or **`>=1256px`** with collapsed `64px` sidebar: `1440 − (248 − 64) = 1256px`).*

**A. Team Work Board & Live Thread Station** *(includes **List/Table view toggle** + horizontal scroll `min-width` columns so 30+ tasks stay legible)*
```text
+------+-----------+----------------------------------------+-----------------+
|248/64|Who's Free |Board >=560 [Tasks|Projects] [List|Brd] |Task Drawer 360  |
|      |0-Task List|[To Do | In Progress | Review | Done]   |≡ Drag steps [x] |
|      |R.Mehta (0)|Bus inspection | Lab prep | Fee | ID    |People [+add]    |
|      |S.Rao   (0)|2 of 5 steps   | 3 of 4   | 4/4 | 3/3   |Thread  [Send]   |
+------+-----------+----------------------------------------+-----------------+
```
*Fixes:* Post-create edit/reassign, searchable multi-select staff picker, **`Attachments`** vault on both Tasks **and** Projects, overdue sort, native date pickers.

**B. Hiring Applicants Board & Resume & Details Pane** *(5 full stages + List/Table toggle + horizontal scroll; right `360px` pane uses **tabs `Resume | Chat | Details` + expand-PDF modal** so A4 resumes never squish!)*
```text
+------+-----------+----------------------------------------+-----------------+
|248/64|Jobs (220) |Applicants Board [List|Brd] (Per Job)   |Resume&Detls 360 |
|      |+ Post Job |[Applied|Shortlisted|Interview|Offer|Hi]|[Res|Chat|Dtls]  |
|      |Math Tchr  |A.Kaur  |M.Patel    |R.Sen    |K.V. |...|Inline PDF View  |
|      |Lab Asst   |6y·MSc  |11:00 Demo |Offer    |     |   |[Expand PDF]     |
+------+-----------+----------------------------------------+-----------------+
```
*High-volume guardrail:* **`Hire to Staff`** opens a quick **confirm sheet** (role/`StaffTypeA–D`, start date, opening headcount update).

**C. Alumni Graduating Classes & Verification Console**
```text
+------+-----------+----------------------------------------+-----------------+
|248/64|Classes 220|Pending Queue >=560 [Move Gr12->Alumni] |Proof Preview360 |
|      |▾ 2026 (48)|N.Shah · 2024-A · [Approve|Reject]      |Inline Proof Doc |
|      | ├Sec A 💬 |K.Das  · 2022-B · [Approve|Reject]      |Roll/Note·Section|
|      |▸ 2025 (62)|Search · Bulk Approve (skip missing doc)|[Approve][Reject]|
+------+-----------+----------------------------------------+-----------------+
```
*High-volume guardrails:* **`Move Grade 12 to Alumni`** runs a **dry-run preview** with exception checkboxes (held-back/transfers), section mapping, and `userId` dedupe. **`Bulk Approve`** skips self-approvals and rows missing `proofDocumentId`, displaying the exact commit count before confirming.

---

## 4. Safety, Privacy, RBAC & Data Integrity Contract

1. **Zero Under-18 Exposure:** Block `JuniorKids` and under-18 `Student` accounts from public hiring/tutoring, recruiter chat, and adult alumni directories/chats. Require adult age attestation on `Guest` hiring/alumni entry. Zero consumer Gemini API on under-18 flows; zero child camera biometrics.
2. **PII & Resume Protection:** Store candidate resumes under **`hr_confidential`** (never `DmsVisibilityScope.school`); retire Google Docs `gview`; replace raw home GPS (`check_box_set_current_location_as_home`) with coarse city/radius; require explicit opt-in consent before showing alumni emails; dedupe alumni by `userId` (never `email`).
3. **Strict Positive Allowlists & Ownership:** Enforce `isCreator || isSchoolAdmin` on task/plan edit/close/delete; restrict Guardian tutor postings strictly to own `roleType == tutor`; add role/tenant/minor guards to `listHiringReviews` and `list/postVacancyMessage`; block `app.userId == auth.uid` self-approval and **`SchoolAdmin`/`StaffTypeB`/`Principal`** self-applying or self-reviewing; verify `batch.schoolId == targetSchool`.
4. **Zero `?? 1` / `130` / `999` Fallbacks, Transport & Validation:** Ban all hardcoded fallback IDs and silent `Mock*Api` production fallbacks; retire inverted `GZipRequest`; validate non-negative `experienceYears`, `salaryMin <= salaryMax`, valid native date/time pickers, and unlinkable resumes; route all HTTP mutations through `AyaApiClient` (remove hand-rolled `_putJson`).

---

## 5. Concrete Delta vs. Current `stacks/flutter/`

*Package readiness:* `pdfrx: ^2.4.8` is already installed in `pubspec.yaml`, and `DmsVisibilityScope.hrConfidential` already exists at `lib/core/dms/dms_models.dart:16` — zero new dependencies required.

| File | Current Issue / Gap | Required Change After Approval |
|---|---|---|
| `lib/core/workflows_hiring/workflows_hiring_models.dart`, `http_workflows_hiring_api.dart`, `mock_workflows_hiring_api.dart` | `schoolId ?? 1` fallbacks (`models:216, 250, 336, 367, 501, 1102, 1125, 1176, 1277, 1304`; `mock:2032`); hand-rolled `_putJson` bypassing `AyaApiClient` (`http:596–640`); `mock` leaks (`1116, 1143, 1193, 1288, 1308, 1354–1405, 1428, 1652, 1682–1780, 1748, 2052–2066`). | Delete `?? 1` fallbacks; route through `AyaApiClient`; enforce ownership, `hr_confidential`, minor-blocking, anti-self-approval/self-apply, `userId` dedupe, and `batch.schoolId` check. |
| `lib/features/workflows/workflows_view.dart` & `workflows_view_model.dart` | Silent mock DI (`L49–57`); `physicalSize` width check (`L81`); `SizedBox(height: 820)` (`L120`); `masterWidth: 400–420` (`L353, 556, 756`); hardcoded date (`L1182`); `FittedBox(scaleDown)` (`L1462`); any staff can delete/close any task/plan (`vm:73–81`); swallowed write errors (`vm:291–534`); missing edit/reassign, live chat, and Project Attachments. | Remove mock & `FittedBox`; use `LayoutBuilder` & `280–340px` flat master; enforce `isCreator || isSchoolAdmin`; surface errors; add Board/List toggle, drag-reorder steps, thread chat & Project Attachments. |
| `lib/features/vacancies/vacancies_view.dart` & `vacancies_view_model.dart` | Silent mock DI (`L48–56`) & `demoSubjects` (`vm:103`); `physicalSize` (`L105`); `SizedBox(height: 840)` (`L146`); header bloat (`L186, 195, 317`); `masterWidth: 400–420` (`L410, 492, 758, 843`); Guardian privilege escalation (`L208, 218, 663`; `vm:127–128`); negative denylist (`vm:133–137`); `?? 1` / `130` fallbacks (`L1474, 1848, 2177`; `vm:370`); resume uploaded as `school` scope (`L1807`); negative `experienceYears` & unvalidated salary/dates (`L1446, 1928, 1967, 2129`); `FittedBox` (`L2337`); blocks resume unlink (`vm:657`); swallowed errors (`vm:442–671`). | Remove mocks, fallbacks & `FittedBox`; positive adult allowlist & Guardian tutor-only scope; `hr_confidential` resumes; per-job Board + tabbed `Resume | Chat | Details` + 1-on-1 chat + confirmed Hire-to-Staff; drop `"(6-Tab)"`/`"(5-Tab)"`; validate bounds & surface errors. |
| `lib/features/alumni/alumni_view.dart` & `alumni_view_model.dart` | Silent mock DI (`L49–57`); `physicalSize` (`L79`); `SizedBox(height: 820)` (`L118`); any role can apply (`L165, 914`); `masterWidth: 400–420` (`L323, 549, 727`); unconsented email (`L511–518`); hardcoded reject (`L987`); `?? 999` vs `applicationId` & missing `proofDocumentId` (`L1007, 1240–1266`); remote search discarded (`vm:237`); swallowed errors (`vm:288–372`). | Remove mocks & `?? 999`; pass `proofDocumentId`; opt-in email; `Year -> Section` tree + dry-run Move Grade 12 + inline proof preview + guarded bulk approve + custom reject + admin **`Add Graduate`** CTA. |
| `packages/aya_ui/lib/src/app_master_detail_scaffold.dart` & `app/app.dart` | `splitBreakpoint=840` (`L45`); full-screen pushes hide rail (`app.dart:775–801`). | Align to `splitDetailMin (720)`, `wideInspectorMin (1440)`, and keep rail persistent. |

---

## 6. Ranked 200% Product Upgrades & Moonshots (Bucket 7 -> Logged in `IDEAS_LEDGER.md`)

| ID | Upgrade | Effort | Impact | Summary |
|---|---|---|---|---|
| `B7-1` | **Unified Work Hub & Checklist Templates** | `S` | Pitch-Winner | Merges Task/Project tabs into one status board, fixes the steps NPE crash with inline drag-reorder checkboxes, adds **Checklist Templates**, and turns `Who's Free` into a 1-tap workload balancer. |
| `B7-2` | **Per-Job Applicants Board & Demo Scorecard** | `M` | Pitch-Winner | Replaces flat hiring tabs with per-job boards (`Applied -> Shortlisted -> Interviewing -> Offer -> Hired`), native PDF resumes (retiring `gview` and inverted GZip), demo rubrics, and confirmed `Hire to Staff`. |
| `B7-3` | **1-Tap Interview Slots & Job Cards** | `S` | Pitch-Winner | Drops bookable interview slots inside recruitment chat (auto-`.ics`, zero double-booking) plus zero-login shareable Job Cards for WhatsApp teacher groups. |
| `B7-4` | **Deterministic Candidate Fit Ranker** | `S` | High | Scores applicants deterministically by subject, experience, qualification, radius, salary overlap, and verified school reviews with explainable pills (`5/5 Match · 3.2 km`), zero AI. |
| `B7-5` | **Auto-Verify Alumni & Minor Isolation** | `S` | Pitch-Winner | Merges `Year -> Section` trees, splits admin rules from applications, matches claims against historical rolls for 1-tap approval, and hard-isolates adult alumni from under-18 rosters and chats. |
| `B7-6` | **Opt-In Alumni Directory & Reunion Hub** | `M` | High | Privacy-first adult alumni directory (section, city, career), QR-verified Digital Alumni Card, and 1-tap Reunion RSVP with seat caps and zero-fee UPI ticketing. |
| `B7-M1` | **Moonshot: Deterministic "School Ops Autopilot"** | `L` | Pitch-Winner | Calendar-triggered **Ready-made Checklists** (PTM, Exam Duty, Fire Drill) auto-spawn Projects, assign low-load staff by role, escalate overdue steps (`T-24h`), and log completion audits. |
| `B7-M2` | **Moonshot: Verified Regional Guest & Sub Bench** | `L` | Pitch-Winner | Turns shortlisted teachers, reviewed guest faculty, and vetted adult alumni into a subject/rate/radius bench for 1-tap guest-lecture or sub dispatch (admin-moderated, adult-only, zero biometrics). |

*Recommended top 2 to build first:* **`B7-2` (Per-Job Applicants Board & Demo Scorecard)** and **`B7-1` (Unified Work Hub & Checklist Templates)** — added to `IDEAS_LEDGER.md` under **Proposed (Pending User Pick)**.
