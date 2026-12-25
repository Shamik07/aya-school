# Bucket 1 Blueprint — Daily Rhythm (Timetable, Holidays, Attendance, Notices & Requests)

> **Design System:** [DESIGN.md](../../DESIGN.md) (v1.1, Approved)
> **Atlas Sources:** `06-timetable-and-holidays.md` (6 Activities, 5 Fragments, 9 PNGs) + `07-attendance.md` (7 Activities, 11 Fragments, 12 PNGs) + `08-notices-and-requests.md` (6 Activities, 3 Fragments, 6 PNGs)
> **Status:** Draft v1.1 — Round 2 Verified (Ready for Approval)
> **Coverage Check:** `19 / 19` Activities + `19 / 19` Fragments = `38 / 38` classes (`100%`).

---

## 1. JIT Screen Consolidation Map (`19 Activities + 19 Fragments` -> `4 Unified Views + Shared Sheets`)

Legacy Android split Daily Rhythm across 38 classes, 5 `ViewPager*Adapter`s, 8 holiday tabs, 12 notice tabs, 4 runtime crashes, and 27 redundant join/workflow tables. Aya collapses them into **4 unified URL-synced views** (`Calendar & Timetable`, `Attendance`, `Notices`, `Leave & Requests`) plus **Well-Being & Support** (`AppAdaptiveSheet` / card route) — keeping the persistent `NavigationRail` / `AyaDesktopSidebar` mounted on `>=600px`.

### 1.1 `06-timetable-and-holidays.md` (6 Activities + 5 Fragments)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 1 | `TimetableActivity` | Activity | `Timetable` (route `/app/:role/timetable`) | **Redesigned** | Merges Upcoming / Division / Teacher into one schedule view with perspective chips (`Division`, `Teacher`, `Room`). |
| 2 | `TimetableUpcomingTemplateActivity` | Activity | `Timetable` (`?mode=daily\|template`) | **Merged** | Kills 8 ALL-CAPS tabs (`21 ST MON, DEC`) & overlapping circle cluster. Uses horizontal date strip (`<600px`) / Mon–Sat matrix (`>=1200px`). |
| 3 | `CreateEditViewTimetableDailyActivity` | Activity | `TimetableSlotSheet / Inspector` | **Sheet / Inspector** | Replaces raw `2026-12-21 09:00:00` text fields & overlapping FABs with `showTimePicker`, searchable pickers, live clash warning, and strict validation (kills silent `'Mathematics'` default). |
| 4 | `CreateEditViewTimetableTemplateActivity` | Activity | `TimetableSlotSheet / Inspector` | **Sheet / Inspector** | Shared editor in `Weekly Template` mode + bulk **`Copy Mon → Tue–Fri`** and **`Apply Template to Next Week`**. |
| 5 | `HolidaysActivity` | Activity | `Timetable` (`?mode=holidays`) | **Merged** | Collapses 8 clipped tabs (`ALL..INDIVIDUAL`) into one unified calendar + `Scope` filter chips (`All`, `School`, `My Class`, `Staff`, `Leaves`). |
| 6 | `CreateEditViewHolidayActivity` | Activity | `HolidaySheet / Inspector` | **Sheet / Inspector** | Uses M3 `showDateRangePicker` (auto-calculates day count), replaces colliding dual FABs with sticky footer, fixes `"Edit - Winter Break"` title mismatch. |
| 7 | `TimetableFragment` | Fragment | `Timetable` day timeline / matrix | **Merged** | Fixes `Futur / e` wrapping pill, leaks like `chapterNumber_1`, and unexplained `lec` / `A` circles. |
| 8 | `TimetableMyTimetableFragment` | Fragment | `Timetable` (personal filter) | **Fixed & Merged** | Fixes legacy `BEGIN_ARRAY` vs `BEGIN_OBJECT` JSON crash for Student roles via typed DTO validation. |
| 9 | `TimetableSchoolUpcomingFragment` | Fragment | `Timetable` (`All` overview) | **Merged** | Replaces separate tab fragment inside unified schedule hub. |
| 10 | `HolidaysFragment` | Fragment | `Holidays` tab/mode | **Merged** | Replaces repeated `AR` author circles and competing day circles with clean human dates (`Fri, 25 Dec · In 3 days · 10 days off`). |
| 11 | `DateDialog` | DialogFragment | M3 `showDatePicker` / `showDateRangePicker` | **Retired** | Replaced by built-in Material 3 date & range pickers. |

### 1.2 `07-attendance.md` (7 Activities + 11 Fragments)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 12 | `AttendanceActivity` | Activity | `Attendance` (route `/app/:role/attendance`) | **Redesigned** | Kills unsupported-role app-restart `switch default` (renders `403` escape hatch instead). Splits student roll call, staff timekeeping, and Low Attendance clearly. |
| 13 | `AttendanceDailyStudentsListActivity` | Activity | `Attendance` (`Roll Call`) | **Redesigned** | **Exception-First 10-Second Roll Call:** pre-fills approved leaves, defaults to `Present`, 1-tap `P / A / L` pill (`>=48dp`), `Undo` snackbar, offline idempotent sync. |
| 14 | `AttendancePeriodStudentsListActivity` | Activity | `Attendance` (`?tab=period`) | **Merged** | Shares same fast roll-call grid; pre-fills morning homeroom absences & approved leaves. |
| 15 | `AttendanceDailyEmployeesListActivity` | Activity | `Attendance` (`?tab=staff`) | **Merged** | Consolidates daily & hourly employee checks into one **Staff Timesheet** table (replaces blind integer counts & `?? 2` fabrication bug). |
| 16 | `AttendanceHourlyEmployeesListActivity` | Activity | `Attendance` (`?tab=staff&view=hourly`) | **Merged** | Hourly punch logs (`H1–H8`) expand inline in Tier 2 inspector; kills clipped `hour OfAtt` circles. |
| 17 | `AttendanceDefaulterStudentsListActivity` | Activity | `Attendance` (`Low Attendance`) | **Redesigned** | Renames shaming **`Defaulters List`** to **`Low Attendance`**; fixes wrapped `Stud / ent` circles; adds threshold slider (`<75%`, `<65%`) & guardian-first contact rules. |
| 18 | `AttendanceWandActivity` | Activity | — | **Retired** | Empty orphaned `activity_attendance_magic` stub. **Never revive with child camera biometrics.** Future fast check-in uses teacher roll call or signed QR/NFC only. |
| 19 | `AttendanceStudentDailyFragment` | Fragment | `Attendance` (`Roll Call` list) | **Merged** | Unified roster summary with clean `28/30 Present` chips (no trailing hyphens). |
| 20 | `AttendanceStudentLectureFragment` | Fragment | `Attendance` (`By Class` filter) | **Merged** | Single segmented mode inside `Attendance`. |
| 21 | `AttendanceEmployeeDailyFragment` | Fragment | `Attendance` (`Staff` timesheet) | **Merged** | Shows exact check-in/out times and late status per employee. |
| 22 | `AttendanceEmployeeHourlyFragment` | Fragment | `Attendance` (`Staff` inspector) | **Merged** | Hourly logs shown as expandable row inspector instead of separate truncated card feed. |
| 23 | `AttendanceAbsenteeFragment` | Fragment | `Attendance` (`Missed Today`) | **Redesigned** | Replaces blank grey header bars with actionable morning follow-up table (`Consecutive Days`, `Leave Status`, `Call Parent`, `Mark Late`, `Log Note`). |
| 24 | `AttendanceDefaultersListFragment` | Fragment | `Attendance` (`Low Attendance`) | **Merged** | Replaces `CLOSE - 1` & unlabeled `12` circle with explicit tabular metrics (`12/20 missed · 60%`). |
| 25 | `AttendanceEmployeeFragment` | Fragment | `Attendance` (`My Attendance`) | **Fixed & Merged** | Fixes legacy `NullPointerException` when `isToday=1` omits `"4"` date headers / hourly keys. |
| 26 | `AttendanceStudentFragment` | Fragment | `Attendance` (`My Attendance` / child summary) | **Merged** | Friendly 3-color 10-day dot legend (**Green = Here, Red = Away, Grey = Off**) + `"Report Absence"` button. |
| 27 | `TandAStudentFragment` | Fragment | `RoleHomeShell` Tab 0 (`Today`) | **Merged** | Renames `T&A` jargon; feeds Bucket 0 `"Right Now"` highlight tray & 1 primary objective card. |
| 28 | `TandATeacherFragment` | Fragment | `RoleHomeShell` Tab 0 (`Today`) | **Merged** | Surfaces next period, unmarked roll calls, and uncovered substitute slots directly in `Today`. |
| 29 | `ClassFragment` | Fragment | `Today` / `Classes` homeroom card | **Merged** | Shows homeroom roll summary and linked student pulse cleanly without legacy clutter. |

### 1.3 `08-notices-and-requests.md` (6 Activities + 3 Fragments)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 30 | `NoticeActivity` | Activity | `Notices` (route `/app/:role/notices`) | **Redesigned** | Collapses 12 clipped tabs into **one feed + 4–6 audience filter pills** (`All`, `School`, `My Class`, `Parents`, `Staff`, `Sent`). |
| 31 | `NoticesMyActivity` | Activity | `Notices` (unified inbox) | **Fixed & Merged** | Fixes legacy `NoticeMySubItem.java:93,268` NPE (`R.id.view_news_root_layout` vs `@+id/root_layout`). Merges inbound notices with `Alerts`. |
| 32 | `CreateEditViewNoticeActivity` | Activity | `NoticeComposerSheet` / `/app/:role/notices/new` | **Redesigned** | Fixes `"Edit - Edit Notice"` duplication, overlapping FABs, and invisible 500-char limit. Adds live reach count, push preview, and read-receipt pulse. |
| 33 | `RequestsMyListActivity` | Activity | `Leave & Requests` (`/app/:role/requests`) | **Redesigned** | Renames corporate `HR Requests` to **`Leave & Requests`**. Moves hidden `fabDivisionImages` gallery shortcut out to `Photos`. Fixes duplicate titles & contradictory date/day counts. |
| 34 | `CreateEditViewRequestActivity` | Activity | `RequestThreadSheet / Inspector` | **Redesigned** | WhatsApp-style **threaded timeline** (`Submitted → Reviewed → Approved/Declined`) replacing parallel static `Created By` / `Replied By` cards. |
| 35 | `CouncilorActivity` | Activity | `Counseling & Well-Being` (`?sheet=counseling`) | **Redesigned** | Fixes typo **`"Councilor"` → `"Counselor"`** and replaces blank white screen with counselor card, office hours, confidentiality notice, and under-18 consent rules. |
| 36 | `NoticeSentFragment` | Fragment | `Notices` (`Sent` pill) | **Merged** | Adds WhatsApp-style read-receipt pulse (`Seen 94/120 · Remind Unseen`). |
| 37 | `NoticesMyFragment` | Fragment | `Notices` (unified inbox) | **Fixed & Merged** | Same `NoticeMySubItem` NPE fix; shows sender name, human timestamp (`Today, 9:15 AM`), and unread dot. |
| 38 | `RequestsFragment` | Fragment | `Leave & Requests` queue | **Merged** | Unified inbox across all 5 request scopes with `Pending` / `Approved` / `Closed` filter chips and inline quick actions. |

---

## 2. 11-Role + Sub-Tier RBAC Matrix (Fail-Closed Defaults)

Covers all **27 legacy `USER_SUB_ACCOUNT_TYPE` strings** from `DESIGN.md` §5.1 plus boolean claims `IS_CLASS_TEACHER` and `IS_HR` (`hr_confidential` scoped strictly to `StaffTypeB` / authorized `SchoolAdmin`). Unknown/unsupported roles render **`403 Forbidden` + escape hatch** — **never** restart the app or fall back to `teacher` / `schoolAdmin`.

| Role & Legacy Sub-Types | Timetable & Holidays | Attendance | Notices | Leave & Requests | Counseling |
|---|---|---|---|---|---|
| **1. Junior Kids** (`MaleStudentJr`, `FemaleStudentJr`) | Simplified daily picture strip + holidays | View own summary (visual) | Read class/school updates (parent-safe) | Parent-gated tile only | **Grown-Up Gate** -> counselor request |
| **2. Student (Sr)** (`Student`, `Male/FemaleStudent`, `Male/FemaleStudentSr`) | View personal schedule & holidays | View own summary + Missed Days | Read received notices | Submit Leave / Message Class Teacher or Principal | **Well-Being** (private, under-18 consent notice) |
| **3a. Teacher Type A** (`Teacher`, `TeacherTypeA`) | Personal schedule; homeroom view if `IS_CLASS_TEACHER` | Period roll call; **Daily homeroom roll + Low Attendance** *only if* `IS_CLASS_TEACHER`; own `My Attendance` | Read all + send Class/Subject notices | Submit own Leave/HR/Supervisor/Principal; **approve student `class_teacher` leaves** *if* `IS_CLASS_TEACHER` | View info only |
| **3b. Teacher Type B** (`TeacherTypeB`) | Personal schedule & holidays | Period roll call + own `My Attendance` (Daily homeroom only if `IS_CLASS_TEACHER`) | Read all + send Subject notices | Submit own Leave/HR/Supervisor/Principal | View info only |
| **4a. Guardian Type A** (`Guardian`, `GuardianTypeA`) | View active child's schedule & holidays | Child summary, Missed Days, 10-day dot log | Read child/school notices; **Acknowledge** urgent alerts | Submit sick/absence note (`Goes to Class Teacher`) or Principal note | **Well-Being** (guardian contact & consent rules) |
| **4b. Guardian Type B** (`GuardianTypeB`) | Same as Type A (ward-scoped) | Same as Type A (ward-scoped) | Same as Type A | Same as Type A | Same as Type A |
| **4c. Guardian Type C** (`GuardianTypeC`) | Read-only child schedule & holidays | Read-only child summary | Read-only received notices | Hidden unless enabled by school policy | Info only |
| **5a. Staff Type A** (`Staff`, `StaffTypeA` — *Registrar*) | View campus schedule & holidays | Own `My Attendance` + campus Missed Today summary (read-only) | Read received notices | Submit own Leave/HR/Supervisor; **NO** `hr_confidential` approvals | Hidden |
| **5b. Staff Type B** (`StaffTypeB` — *HR*) | View campus schedule & holidays | **Staff Timesheet (Daily & Hourly)** + own `My Attendance` | Read + HR staff notices | Submit own + **Approve `hr` & `hr_leave` (`IS_HR`)** + Supervisor | Hidden |
| **5c. Staff Type C** (`StaffTypeC` — *Accounts*) | View campus schedule & holidays | Own `My Attendance` only (**NO** `hr_confidential` staff punches) | Read received notices | Submit own Leave/HR/Supervisor | Hidden |
| **5d. Staff Type D** (`StaffTypeD` — *Buses & Safety*) | View campus schedule & holidays | Own `My Attendance` + shift check | Read received notices | Submit own Leave/HR/Supervisor | Hidden |
| **6. Principal** (`Principal`) | Full view + daily substitute overrides | Read all rosters + **Low Attendance** + **Missed Today** + own `My Attendance` | Full compose/send + read-receipts | **Approve `principal` requests** + view escalated leaves | Read aggregate stats only (zero private notes) |
| **7. School Admin** (`SchoolAdmin`) | Full CRUD (Daily, Weekly Template, Holidays, Bulk Copy) | Full CRUD (Student Daily/Period, Staff Timesheet, Missed Today, Low Attendance) | Full compose/send + read-receipts | Full queue triage & HR/Supervisor/Admin routing | Configure counselor profile |
| **8. Trustee** (`Trustee`) | Read-only campus overview & holidays | Read-only KPIs & Low Attendance trends | Read-only notices & summaries | Oversight (read-only counts) | Hidden |
| **9. Ex-Student** (`ExStudent`, `ExStudentMale/Female`) | Hidden | Hidden (`403` if deep-linked) | Read Alumni notices only (**NO** `notify_individual` student rows) | Hidden | Hidden |
| **10. Guest** (`Guest`) | Public holiday calendar on microsite | Hidden (`403` if deep-linked) | Public school announcements only | Hidden | Preview only |
| **11. Main** (`Main`) | Hidden unless inspecting a tenant explicitly | Hidden (`403` unless tenant-scoped) | Platform announcements only | Hidden | Hidden |

> **Supervisor Request Rule (`request_supervisor`):** Approvers are strictly the requester's assigned `supervisor_id` (or authorized `SchoolAdmin` fallback). Fail closed on any unassigned or cross-department supervisor request.

---

## 3. Side-by-Side 3-Platform Layout Blueprints

### 3.1 Mobile Compact (`<600px`) — WhatsApp / Instagram JIT

```text
┌──────────────────────────────────┐
│ [Sunrise Public ▾]        (Avtr) │ ← 56dp Top Bar (1-tap Context Pill; 🔔 shown only if no Alerts tab)
├──────────────────────────────────┤
│ (● Math) (Roll Due) (2 Req) (3d) │ ← "Right Now" Tray (max 8; hide if 0)
├──────────────────────────────────┤
│ [Today] [Roll] [Notices] [Leave] │ ← Role-tailored chips (no 8/12 tabs)
├──────────────────────────────────┤
│ Take Roll · 10-A · Fri, 21 Dec   │ ← 1 Primary headline + sub-chip div picker
│ 28 Present · 2 Absent [All Pres.]│ ← Quiet secondary text button (keeps leaves + Undo)
├──────────────────────────────────┤
│ (01) Aarav Verma     [ Present ] │ ← 56dp flat row, 3 data slots max
│ ──────────────────────────────── │ ← Tap pill cycles Present → Absent → Late (≥48dp)
│ (02) Asha Patel (Leave) [Absent] │ ← Pre-filled from approved leave!
│ ──────────────────────────────── │ ← Long-press → Sheet (10-day dot log)
│ (03) Diya Kulkarni      [ Late ] │
├──────────────────────────────────┤
│ [ Save Roll (28 Present·2 Abs.) ]│ ← Single primary filled CTA (only when dirty)
├──────────────────────────────────┤
│  Today  Classes  Alerts   More   │ ← Role-adapted NavigationBar
└──────────────────────────────────┘
```
*Tray labels in live UI render in plain English (`2 Requests`, `3 days off`, never raw shorthand). `All Present` preserves pre-filled approved leaves and triggers an `Undo` snackbar restoring exact prior row states.*

- **Holidays (inside Timetable):** `All · School · My Class · Staff · Leaves` chips + Month toggle + `showDateRangePicker()` create sheet. Format dates consistently as **`Fri, 25 Dec 2026`** (never `2026-12-25` or `12/25`).
- **Notices Inbox:** Strict `DESIGN.md` §2.2 format — pure unread dot + **3 data slots**: `(1)` short notice title, `(2)` 1 combined meta line (`Class 6A · Ms. Kulkarni`), `(3)` trailing time (`9:15 AM`). Swipe `right` toggles Mark Read/Unread; swipe `left` Archives with `Undo` snackbar (same actions in `AppAdaptiveSheet` / long-press for accessibility). Urgent notices add an `Acknowledge` CTA inside the reader sheet.
- **Leave & Requests Thread (Staff/Approver + Parent Variants):**
  - *Approver/Staff:* Vertical WhatsApp-style chat timeline inside `AppAdaptiveSheet` (`92%` detent): requester bubble (`20–21 Dec · 2 days`), system pill (`Sent to HR · 9:00 AM`), approver reply bubble. Sticky `Approve` (primary) / `Decline` (outlined/destructive, requires 1-line confirm/reason) bar renders **only for authorized approvers while status is `Pending`** and hides while the reply input has focus so the thread stays readable above the keyboard. Requesters see status pill + `Withdraw` if pending. **Disable swipe-to-approve on list rows** to prevent accidental leave decisions.
  - *Parent Sick-Note Flow (zero `"HR"` jargon):* Tapping **`Report Absence`** opens a 1-tap sheet (`Reason: Sick / Family / Other`, date chip `Fri, 21 Dec · 1 day`, routing pill `Goes to Class Teacher · Ms. Kulkarni`, primary button **`Send Absence Note`**, confirm copy `Sent — Ms. Kulkarni will see this before morning roll call`).
- **Low Attendance (formerly Defaulters):** Real 2-letter initials (never `Stud / ent`), high-contrast pill (`60% · 12/20`), and policy-gated **Call Parent** (`"Call Mom/Dad?"` confirm sheet — never expose raw student phone numbers to unauthorized roles).

### 3.2 Web Medium (`600–1199px`) — WhatsApp Web / Notion 2-Pane Split

*Persistent `72px` compact icon-only `NavigationRail` stays mounted across every screen (never push rail-hiding routes).*

```text
+--------+----------------------------------------------------------------------------------+
| [Aya]  | [Sunrise Public • Educator ▾]     [Search / ⌘K]              [🔔•] [Avatar]     |
+--------+----------------------------------------------------------------------------------+
|  72px  | Notices  (URL: /app/teacher/notices/402?filter=all)           [ + New Notice ]  |
|  Rail  +------------------------------+---------------------------------------------------+
| [Today]| [ Search notices...      ]   |  Class 6A • Ms. Kulkarni • Today, 9:15 AM         |
| [Time] | [All][School][Class][Parents]|  Annual Sports Day Registration Open              |
| [Att.] +------------------------------+  Valid until Mon, 28 Dec 2026                     |
| [Note]*| • Sports Day Reg.   9:15 AM  |  ───────────────────────────────────────────────  |
| [Req.] |   Class 6A • Unread          |  Clean reading column (maxWidth: 720px).          |
|  ────  |   PTM Schedule Fri   Yest.   |  Inline image/PDF preview + Acknowledge button.   |
| [⌘K]   |   Parents • Read             |                                                   |
| [Set.] |   Winter Break       Mon     |  Hover row actions: Mark Read · Archive           |
+--------+------------------------------+---------------------------------------------------+
           ^ Nested LayoutBuilder: constraints.maxWidth >= AyaBreakpoints.splitDetailMin (720) ^
```

- **Nested Split Rule:** `>= 720px` content width shows `280–340px` flat selectable master + fluid right inspector (`maxWidth: 720px`). Below `720px` content width (`600–791px` split browser window), use single-pane push inside the rail shell or `AppAdaptiveSheet`.
- **URL Contract** (all routes preserve optional `?school=<id>&student=<id>` context params):
  - `/app/:role/timetable?mode=daily|template|holidays&date=YYYY-MM-DD&div=<id>&slot=<id>`
  - `/app/:role/attendance?tab=daily|period|missed|low|staff&view=daily|hourly&date=YYYY-MM-DD&div=<id>&student=<id>`
  - `/app/:role/notices/:id?filter=all|school|class|parents|sent|expired` (composer: `/app/:role/notices/new`)
  - `/app/:role/requests/:id?filter=pending|approved|closed` (Counseling: `?sheet=counseling`)
- **Keyboard** (single-key shortcuts `j/k`, `P/A/L`, `Space`, `/`, `1–5` disabled whenever focus is inside `EditableText`): `↑/↓` or `j/k` move row, `Enter` open inspector, `Esc` close/clear, `/` search, `Cmd/Ctrl+K` palette, `1–5` first 5 visible rail items, `P`/`A`/`L` quick mark + `Space` (`P↔A`) + `Cmd/Ctrl+S` save on Roll Call.

### 3.3 Desktop Expanded (`>=1200px`) — Power-User Workstation

*Persistent collapsible `248px ↔ 64px` `AyaDesktopSidebar` (`Cmd/Ctrl+B`). Fluid `maxWidth: null` canvas for matrices and tables.*

**A. Mon–Sat Visual Timetable Matrix (with Live Conflict Highlighting & Bulk Copy):**
```text
┌──────────────┬──────────────────────────────────────────────────────────────────────┐
│ Aya Sidebar  │ Timetable / Grade 10-A              [⌘K Search]   [+ Add Slot]  🔔  │
│ (248px↔64px) ├──────────────────────────────────────────────────────────────────────┤
│              │ [Live Week |●Template | Holidays] [Div: 10-A ▾] [Teacher] [Room]     │
│ ▸ Today      │ [Copy Mon → Tue–Fri]  [Apply to Next Week]           ⚠ 1 conflict    │
│ ● Timetable  ├───────────────┬────────┬────────┬────────┬────────┬────────┬─────────┤
│ ▸ Attendance │ Period / Time │  Mon   │  Tue   │  Wed   │  Thu   │  Fri   │   Sat   │
│ ▸ Notices    ├───────────────┼────────┼────────┼────────┼────────┼────────┼─────────┤
│ ▸ Requests   │ P1 8:30–9:15AM│ Math   │ Math   │ Phy    │ Math   │ Eng    │ Lab     │
│              │               │ R-101  │ R-101  │ Lab-2  │ R-101  │ R-101  │ Lab-1   │
│              ├───────────────┼────────┼────────┼────────┼────────┼────────┼─────────┤
│              │ P2 9:15–10 AM │⚠ Sci   │ Eng    │ Math   │⚠ Sci   │ Phy    │ Sports  │
│ [⌘B Collapse]│               │ K.Shar │ R-101  │ R-101  │ K.Shar │ Lab-2  │ Ground  │
└──────────────┴───────────────┴────────┴────────┴────────┴────────┴────────┴─────────┘
```
- **Conflict Inspector (`360px`):** Clicking any cell opens the right inspector (`1200–1439px` replaces right pulse rail, `Esc` restores it; `>= AyaBreakpoints.wideInspectorMin (1440)` or when sidebar is collapsed opens true 3rd column) showing room/teacher clash tooltip (`"K. Sharma busy in Grade 9-B"`) and structured `TimePicker` + dropdowns.

**B. Keyboard-Driven Roll-Call Grid, Staff Timesheet & Low-Attendance Table:**
- **Student Roll Call:** Sticky-header `44px` rows (`Checkbox | Roll | Student | 10-Day Dot Strip | P / A / L | Leave/Note`). Keys (disabled while typing inside `EditableText`): `↑/↓` or `j/k` move · `P`/`A`/`L` mark + auto-advance · `Space` toggle `P↔A` · `Cmd/Ctrl+S` save.
- **Staff Timesheet (`StaffTypeB` / `SchoolAdmin`):** Unifies daily & hourly (`Employee | Dept Pill | Shift Window 8:30 AM–4:00 PM | Check-in | Late | Daily Status | H1–H8`). Replaces blind count entry.
- **Low Attendance & Missed Today:** Sortable multi-column table with **Threshold Slider** (`<75%`, `<65%`, `3+ days missed`), sticky bulk bar (**`Notify Parents`**, **`Export CSV / PDF`**), and inline `Log Call Note` / `Link Approved Leave` actions.
- **Holiday Calendar Split:** `65%` Month Grid (color-coded scope bars) + `35%` Form/Inspector with **`Bulk Import (CSV)`** and **`Copy Previous Year`**.

**C. Split-Pane Notice Composer (`>=1200px`, Inside Sidebar):**
- Left (`58%`): Audience target chips, title, body (with live character counter), send/expiry pickers, attachment dropzone.
- Right (`42%`, `>=360px`): **Live Reach Summary** (`124 recipients · 62 Students · 58 Parents · 4 Teachers`) + **Live Mobile Push Preview**. Primary CTA: **`Publish Notice`** (or **`Schedule Notice`**).

---

## 4. Safety, Offline Sync & Schema Consolidation Contract

1. **Zero Child Camera Biometrics:** `AttendanceWandActivity` is permanently retired. Any future quick check-in for under-18 students uses teacher roll call or school-owned NFC/ID tap — **never** face recognition or consumer Gemini API.
2. **Counseling Confidentiality (`CouncilorActivity` → `Counseling & Well-Being`):** Explicit `"Who can see this"` privacy notice, under-18 guardian-consent/mandatory-reporting rule, **zero** private counseling notes exposed inside `request_*` or `notify_*` feeds, and human counselor only (no AI chatbot on under-18 flows).
3. **Offline Optimistic Roll-Call Safety:** Cache rosters, drafts, timetables, and notices strictly under key **`(userId, schoolId, role, studentId, divisionId, date)`** — **zero `?? 1` tenant fallbacks**. Every roll-call mutation carries an **idempotency key**; switching School/Role/Child warns before abandoning unsaved offline drafts; sign-out wipes all offline caches.
4. **Legacy 27 Join/Workflow Table Consolidation Target (Backend Migration Notes):**
   - `14` `notify_*` join tables (+ parent `notify`) -> unified `notices` + `notice_targets(notice_id, target_type, target_id, audience_mask)`
   - `8` `holiday_*` join tables (+ parent `holidays`) -> unified `holidays` + `holiday_targets(holiday_id, target_type, target_id)`
   - `5` `request_*` workflow tables -> unified `requests(id, school_id, category, requester_id, assignee_id, status, leave_start, leave_end)` + `request_messages` thread table (replaces parallel static reply columns).
5. **Friendly Unified Date & Time Format:** Use **`Fri, 25 Dec 2026`** / **`Today, 9:15 AM`** and **12-hour clock (`8:30 AM – 9:15 AM`)** everywhere on parent/student/staff UI (tabular numerals); never show raw `2026-12-25 09:00:00`, `12/25`, or trailing hyphens (`From -`).

---

## 5. Concrete Delta vs. Current `stacks/flutter/`

| File | Current Issue / Gap | Required Change After Approval |
|---|---|---|
| `lib/features/timetable/timetable_view.dart` | Checks `MediaQuery.sizeOf(context).width < 520` (`L525, 611`); stacks single-column cards on Desktop; free-text `Start/End Time` (`L809–821`); **silently saves blank Subject as `'Mathematics'`** (`L872–874`); clamps `periodNumber <= 0` to `1`; `12/25` US date format; `IconButton` (`visualDensity: VisualDensity.compact`, `Icon` `size: 18`, `L577–593, 662–678`); no Holidays view. | Create `AyaBreakpoints` in `aya_ui` first, then use `LayoutBuilder` + `AyaBreakpoints`; add `>=1200px` Mon–Sat matrix + conflict highlighting + bulk copy; native `showTimePicker` + `showDateRangePicker`; strict inline validation (remove `'Mathematics'` fallback); add `Holidays` mode; friendly `25 Dec` dates. |
| `lib/features/attendance/attendance_view.dart` | **Silent data fabrication:** `Quick-Fill Staff Present` uses `employees.length ?? 2` (`L88–99`); unconfirmed `Mark All Absent` (`L198`); `_openStaffRollSheet` uses blind integer counts (`L365–434`); `SegmentedButton` shrinks to `32px` (`<48dp` target); no `Undo` snackbar on `_quickFill`; `Absentees` locked read-only (`L224–226`); `Defaulters` hides filters & lacks contact/export; no keyboard shortcuts; no 10-day dot history. | Remove `?? 2` (disable when empty); confirm `Mark All Absent` + add `Undo` snackbar on bulk fills; replace blind staff counts with per-employee Staff Timesheet; `>=48dp` `P/A/L` cycling pills on Mobile; keyboard grid (`j/k`/`↑/↓`/`P`/`A`/`L`/`Space`/`⌘S`) on Desktop; rename `Defaulters` → `Low Attendance` + threshold slider + bulk `Notify Parents`; make `Missed Today` actionable; add idempotent offline sync guard. |
| `lib/features/notices/notices_view.dart`, `notice_detail_view.dart`, `notice_composer_view.dart` | `Navigator.pushNamed` (`L122–138`) hides persistent rail on Web/Desktop; no audience filter chips; cards hide sender name, posted date, & unread dot; composer hides empty dropdowns, silent 500-char limit, zero reach preview. | Keep inside persistent rail/sidebar (URL-synced `/app/:role/notices/:id`); nested `LayoutBuilder` `constraints.maxWidth >= AyaBreakpoints.splitDetailMin (720)` 2-pane reader + `>=1200px` split-pane composer with live reach count & push preview; add audience chips (`All`, `School`, `Class`, `Parents`, `Staff`, `Sent`), sender + timestamp + unread dot; live char counter + pre-send confirmation. |
| `lib/features/campus_ops/campus_ops_view.dart` | Buries `Holidays` (`L144`), `Requests` (`L145`), and `Leaves` (`L146`) behind `"Campus Ops"` jargon alongside Fleet/Medical/API Diagnostics; lacks unified `"Leave & Requests"` entry point for Parents/Teachers. | Extract **Leave & Requests** into dedicated URL-synced view (`/app/:role/requests`) with WhatsApp-style approval thread + `"Report Absence"` quick action from Attendance/Timetable, and redirect `CampusOpsSection.holidays` once `Timetable`'s `Holidays` mode lands. Add **Counseling & Well-Being** privacy-gated card/sheet. |

---

## 6. Ranked 200% Product Upgrades & Moonshots (Bucket 1)

| Rank | Upgrade | Effort | Impact | Why It Wins |
|---:|---|---|---|---|
| **1** | **Exception-First 10-Second Roll Call** (pre-filled from approved leaves & morning homeroom + 1-tap `Undo`) | **S** | **Pitch-Winner** | Turns a 40-tap daily chore into one confirmation CTA (`Confirm 38 Present, 2 Absent`) and removes current `attendance_view.dart` clutter. |
| **2** | **1-Click Teacher Substitution Finder** (`Leave/Absent → Ranked Free Teachers → timetable_daily override + notice`) | **M** | **Pitch-Winner** | Solves every Principal's #1 7:45 AM crisis live across `Requests → Attendance → Timetable → Notices`. |
| **3** | **WhatsApp-Ready Notice Broadcast + Live Read-Receipt Pulse** (`Seen 94/120`, `Remind Unseen`, `Acknowledge`, share card) | **M** | **Pitch-Winner** | Turns WhatsApp from competitor into distribution channel and removes adoption friction on day 1. |
| **4** | **Unified Campus Calendar** (Timetable + Holidays + Exams + Approved Leaves + `.ics` sync) | **M** | **High** | Ends hopping across 3 modules just to ask *"Do we have school next Friday?"* |
| **5** | **Absence-Streak Early-Warning Radar** (`3+ consecutive days` / trending `<75%` + empathetic `Message Parent`) | **S** | **High** | Shifts `Low Attendance` from punitive paperwork to proactive student care. |
| **6** | **Atomic Leave-to-System Sync** (Approving leave auto-updates Roll Call, Substitution Finder & Staff Timesheet) | **S** | **High** | Zero double-entry across HR, timetable, and attendance. |
| **7** | **Moonshot A: "Morning Brief" Deterministic Role Snapshot** (6:45 AM JIT card per role, zero LLM) | **L** | **Pitch-Winner** | Pushes today's exact priorities before school opens with zero child-safety risk. |
| **8** | **Moonshot B: Zero-Biometric Offline Classroom Check-In** (Signed QR/NFC for staff & senior check-in + offline idempotent queue) | **L** | **Pitch-Winner** | Works in basement classrooms on budget phones with 100% child-privacy compliance. |

**Recommended top 2 to build first:** **#1 Exception-First 10-Second Roll Call** (`S`) and **#2 1-Click Teacher Substitution Finder** (`M`) — highest demo impact connecting all 3 Bucket 1 modules with zero risky AI or biometrics.
