# Bucket 2 Blueprint — Classroom & Teaching Flow (Live Sessions, Lesson Plans, Assignments & Doubts)

> **Design System:** [DESIGN.md](../../DESIGN.md) (v1.1, Approved)
> **Atlas Sources:** `09-desk-lectures-and-sessions.md` (7 Activities, 4 Fragments, 6 PNGs) + `10-lesson-plans.md` (5 Activities, 1 Fragment, 6 PNGs) + `11-assignments-and-submissions.md` (5 Activities, 6 Fragments, 11 PNGs) + `12-feedback-and-doubts.md` (3 Activities, 3 Fragments, 5 PNGs)
> **Status:** Draft v1.1 — Round 2 Verified (Ready for Approval)
> **Coverage Check:** `20 / 20` Activities + `14 / 14` Fragments = `34 / 34` classes (`100%`).

---

## 1. JIT Screen Consolidation Map (`20 Activities + 14 Fragments` -> `4 Unified Views + Shared Sheets`)

Legacy Android split one 45-minute lecture into 34 fragmented classes, 4 overlapping FABs, a dead 2017 Google Drive 404 viewer, a deterministic `IndexOutOfBoundsException`, and an unvetted GIF picker. Aya unifies them into **4 URL-synced workspace views** mounted inside the persistent rail/sidebar (`>=600px`): **Classes & Live Stage**, **Lesson Plans**, **Assignments & SpeedGrader**, and **Feedback & Doubts**.

### 1.1 `09-desk-lectures-and-sessions.md` (7 Activities + 4 Fragments)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 1 | `DeskActivity` | Activity | `Classes` (`/app/:role/classes`) | **Redesigned** | Collapses 8-tab horizontal bar (`Notices`..`Evaluate`) into `Today | Sessions`; routes Notices/Holidays/Attendance/Evaluate to their owning tabs. |
| 2 | `SessionPlannerActivity` | Activity | `Classes` (`?view=sessions`) | **Merged** | Replaces dynamic multi-line subject-div tabs with a compact filter chip bar. Fixes stray `"Error when trying to set up game"` copy (`L356`). |
| 3 | `CreateEditViewSessionActivity` | Activity | `SessionSheet / Inspector` | **Sheet / Inspector** | Groups toggles & links (`Slides`, `Homework`, `Doubts`, `Chat`) into 3 clean sections; zero overlapping `#fab_send`. |
| 4 | `SessionChatActivity` | Activity | `Classes` live chat sidecar / pane | **Merged** | Migrates dual Firebase RTDB + Volley sync to unified server-persisted WebSocket/SSE chat. **Removes GIF picker**; adds `Lock Chat` / `Mute` / `Report Abuse`. |
| 5 | `MeetActivity` | Activity | `ConferenceLauncher` / in-app Stage | **Merged** | Consolidates 3 duplicate conference wrappers into one LiveKit/WebRTC stage route (`/app/:role/classes/:sessionId`). |
| 6 | `VideoCallActivity` | Activity | `ConferenceLauncher` / in-app Stage | **Merged** | Same single in-app stage; hides raw JWT/Grant/WebSocket jargon from users. |
| 7 | `VideoCallHandlerActivity` | Activity | `ConferenceLauncher` / in-app Stage | **Merged** | Same single in-app stage with `https://` scheme allowlist & Junior Kids Parental Gate. |
| 8 | `LecturesMyFragment` | Fragment | `Classes` (`Today` mode) | **Merged** | Replaces triple-stacked circles (`MTH`, `A`, `sess/onN`) and `chapterPosition_1` leaks with clean 3-slot rows. |
| 9 | `SessionsMyFragment` | Fragment | `Classes` (`Sessions` mode) | **Merged** | Adds 3-button post-class strip: **`Slides` · `Homework` · `Ask a Doubt`**. |
| 10 | `SessionPlannerFragment` | Fragment | `Classes` (`Sessions` filtered) | **Merged** | Single chronological timeline filtered by Subject/Division chip bar. |
| 11 | `VideoFragment` | Fragment | — | **Retired** | Dead `YouTubeAndroidPlayerApi.jar` stub removed. |

### 1.2 `10-lesson-plans.md` (5 Activities + 1 Fragment)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 12 | `LessonPlanReviewChapterListActivity` | Activity | `Lesson Plans` (`/app/:role/lesson-plans`) | **Merged** | Collapsible chapter list inside master pane (no `chap / terN` circle wrapping) + `"All Subject Plans"` view. |
| 13 | `LessonPlanListActivity` | Activity | `Lesson Plans` master list | **Merged** | Removes redundant bottom-left Back FAB; adds `"Duplicate as Template"` & live search. |
| 14 | `LessonPlanPagesListActivity` | Activity | `Lesson Plans` Slide Reader | **Redesigned** | Replaces `text_1..text_4` rows + 5 pink pencils with swipeable Story/Slide reader (`PageView`, `←/→` keys, `1 / 4` dots). |
| 15 | `CreateEditViewLessonPlanActivity` | Activity | `Lesson Plan Studio` (inline / sheet) | **Merged** | Inline plan header (Title, Subject/Chapter, `Public` toggle) with Page 1 creation in the same flow; confirm dialog on delete. |
| 16 | `CreateEditViewLessonPlanPageActivity` | Activity | `Lesson Plan Studio` slide editor | **Merged** | Replaces `Page has image` / `has text` checkboxes with rich text + drag-drop image/PDF preview & `ReorderableListView` outline (`>=1200px`). |
| 17 | `LessonPlanQuestionBankSubjectsFragment` | Fragment | `Lesson Plans` subject filter bar | **Merged** | Clean Subject chip/dropdown filter (never hides behind separate Library hop). |

### 1.3 `11-assignments-and-submissions.md` (5 Activities + 6 Fragments)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 18 | `AssignmentSubmissionActivity` | Activity | `Assignment Detail` (`/app/:role/assignments/:id`) | **Redesigned** | Collapses **4 ViewPager tabs** into **1 scrollable view** (`Brief & My Work`) + `Class Submissions` tab for authorized teachers/staff. |
| 19 | `AssignmentListOfStudentsActivity` | Activity | `Assignments` Roster / Quick Grade queue | **Redesigned** | Replaces half-screen cards (no student names, cryptic `07`/`15`, overlapping `+`/`send` FABs) with 3-slot mobile rows / desktop sortable table (`To Grade` filter). |
| 20 | `AssignmentViewActivity` | Activity | `Quick Grade` *(internal: SpeedGrader)* (`/assignments/:id/submissions/:resultId`) | **Redesigned** | Fixes `"Assignment's assignment"` copy bug & 3 overlapping FABs. Inline native PDF preview + marks (`tabularFigures`), rubric chips, `Resubmit` switch, comment, `Save & Next`. |
| 21 | `AssignmentViewStudentSubmissionActivity` | Activity | Native Signed-URL PDF/Image Viewer | **Fixed & Merged** | **Kills hardcoded 2017 Google Drive ID `0B0TWwThhXQHUNnIyTDNJTkxzX0U`** & `gview` 404 WebView hack. Uses native in-app PDF/image viewer with offline cache. |
| 22 | `CreateEditViewAssignmentActivity` | Activity | `AssignmentComposerSheet` / 2-col editor | **Redesigned** | **Kills 4 competing FABs blocking `Has grading` / `Passing grade`.** Docked single primary CTA + `SwitchListTile` groups + M3 date/time pickers + strict `passing <= max` validation. |
| 23 | `AssignmentsGiveFragment` | Fragment | `Assignments` (Teacher view) | **Merged** | Replaces clipped `"Unchecked ..."` pill & dual avatars with `LinearProgressIndicator` (`18/28 graded`). |
| 24 | `AssignmentsReceiveFragment` | Fragment | `Assignments` (Student/Parent view) | **Fixed & Merged** | **Kills brittle Gson JSON-string `"class"` intent extra.** Routes strictly by typed `assignmentId` / `assignmentResultId`. |
| 25 | `AssignmentSubmissionQuestionPaperFragment` | Fragment | Inline PDF chip / left pane | **Merged** | Native signed-URL preview replacing Google Docs `gview` WebView. |
| 26 | `AssignmentSubmissionStudentSubmissionFragment` | Fragment | Inline Upload dropzone | **Merged** | Drag-and-drop / `"Choose PDF or Photo"` right beside the brief. |
| 27 | `AssignmentSubmissionDetailsFragment` | Fragment | Top Brief card | **Merged** | Removes read-only editor char counters (`26/150`, `39/500`). |
| 28 | `AssignmentSubmissionStudentsFragment` | Fragment | `Class Submissions` (teacher/admin) | **Privacy-Gated** | **No peer grade snooping:** Students see only their own grade/submission (optionally class completion count only). |

### 1.4 `12-feedback-and-doubts.md` (3 Activities + 3 Fragments)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 29 | `FeedbackGiveActivity` | Activity | `Session Poll` card + `Ask a Doubt` sheet | **Redesigned** | **Kills 7 read-only `EditText` boxes** pushing polls off-screen. Compact 3-line header + immediate **`"Did today's lesson click?"`** (`Got it | Need help`, `>=48dp`) + optional doubt sheet. |
| 30 | `FeedbackReceiveDoubtsActivity` | Activity | `Doubts` session filter / Class Understanding inspector | **Fixed & Merged** | **Kills deterministic `IndexOutOfBoundsException` (`DatabaseFeedbackReceiveDoubtsService.java:701` `i <= listSize`).** |
| 31 | `FeedbackChatActivity` | Activity | `Doubts` 1-on-1 thread pane/route | **Redesigned** | **Kills `"12500\n12500"` header bug & GIF picker.** Pinned 1-line context banner, incoming/outgoing bubbles, `Mark Resolved`, `Mute`, `Report Abuse`. |
| 32 | `FeedbackGiveFragment` | Fragment | `Feedback & Doubts` (`Session Polls | My Doubts`) | **Redesigned** | Splits 1-tap polls from long-lived doubt threads; fixes `"1 st lec"` & `"Expires 12500"`. |
| 33 | `FeedbackResultsFragment` | Fragment | `Feedback & Doubts` (`Class Understanding`) | **Redesigned** | Fixes contradictory `"EXPIRED"` + `"Expiring in 15 mins"` & same-color summary badges; semantic red/amber/green tint for `<70%` understanding + unresolved doubt count. |
| 34 | `FeedbackDoubtsFragment` | Fragment | `Doubts` Inbox (WhatsApp rows) | **Redesigned** | Fixes wrapped timestamps (`2026-1 / 2-18`) & `chapterPosition_1` leaks. 3-slot rows with unread dot & relative time (`10:15 AM`). |

---

## 2. 11-Role + Sub-Tier RBAC Matrix (Fail-Closed Defaults)

Covers all **27 legacy `USER_SUB_ACCOUNT_TYPE` strings** (`DESIGN.md` §5.1) plus `IS_CLASS_TEACHER`, `isCreator`, `canEdit`, and LiveKit `roomAdmin`. Unknown roles return **`403 Forbidden` + escape hatch**.

| Role & Legacy Sub-Types | Classes & Live Stage | Lesson Plans | Assignments & SpeedGrader | Feedback & Doubts |
|---|---|---|---|---|
| **1. Junior Kids** (`MaleStudentJr`, `FemaleStudentJr`) | Parent-gated join tile only (no unvetted external links; **Session Chat sidecar hidden**) | Read-only shared/visual slides | Hidden (no homework inbox) | Hidden (zero open chat) |
| **2. Student (Sr)** (`Student`, `Male/FemaleStudent`, `Male/FemaleStudentSr`) | View schedule, join class, post in unlocked session chat (cannot lock/mute) | Read-only public & class plans | View & submit own work; **NO peer grades/submissions** | Vote polls; ask & chat in **own** doubt thread only |
| **3a. Teacher Type A** (`Teacher`, `TeacherTypeA`) | Teach assigned classes, `roomAdmin` lock/mute/roll-call | Full CRUD on **own** plans (`isCreator == 1`); read school/public | Full CRUD & grading on **own** assignments (`canEdit == 1`) | View own session results; reply/mute/resolve own class doubts |
| **3b. Teacher Type B** (`TeacherTypeB`) | Same for assigned subjects (omits homeroom `Evaluate Student`) | Same (`isCreator == 1` only) | Same (`canEdit == 1` only) | Same for assigned subject sessions |
| **4a. Guardian Type A** (`Guardian`, `GuardianTypeA`) | Read-only ward sessions & join links (`Session Chat` read-only, no posting) | Read-only shared plans | Read-only ward brief, due date & graded score | Read-only ward poll/doubt history |
| **4b. Guardian Type B** (`GuardianTypeB`) | Same as Type A (ward-scoped, `Session Chat` read-only) | Same as Type A | Same as Type A | Same as Type A |
| **4c. Guardian Type C** (`GuardianTypeC`) | Read-only ward schedule/sessions (`Session Chat` read-only) | Read-only shared plans | Read-only ward brief & grades | Read-only (no posting) |
| **5a–5d. Staff Type A–D** (`Staff`, `StaffTypeA–D`) | Hidden (`403` on deep-link) | Hidden | Hidden | Hidden |
| **6. Principal** (`Principal`) | Read-only oversight & join live class | Review/inspect all school plans | Read-only compliance & submissions (`canEdit == 0`) | View school-wide Class Understanding matrix (no silent edit) |
| **7. School Admin** (`SchoolAdmin`) | Configure rooms/assignments; oversight | Review/moderate all school plans | Read-only compliance (`canEdit == 0`) | View school-wide analytics & abuse reports |
| **8. Trustee** (`Trustee`) | Hidden / aggregate KPI only | Read-only (if enabled) | Aggregate completion metrics only | Aggregate comprehension metrics only |
| **9. Ex-Student** (`ExStudent`, `ExStudentMale/Female`) | Hidden (`403`) | Hidden (`403`) | Hidden (`403`) | Hidden (`403`) |
| **10. Guest** (`Guest`) | Hidden (`403`) | Public previews only (if shared) | Hidden (`403`) | Hidden (`403`) |
| **11. Main** (`Main`) | Hidden unless tenant-scoped | Global public plan moderation | Hidden (`403`) | Platform abuse review only |

*Server-side validation:* Enforce `isCreator` / `canEdit` / `token.roomAdmin` on every mutation (never trust broad `canWriteAcademic` alone), `!isExpired && !isClosed` on student submissions and poll votes, `studentId == auth.uid` (or linked ward) on student/guardian reads, `passingGrade > 0`, `maxGrade > 0`, `passingGrade <= maxGrade`, and `expiryDate > startDate`.

---

## 3. Side-by-Side 3-Platform Layout Blueprints

### 3.1 Mobile Compact (`<600px`) — WhatsApp / Instagram JIT

```text
┌────────────────────────────────────┐
│ [Sunrise Public ▾]          (MK)   │ ← 56dp Top Bar (🔔 only if no Alerts tab)
├────────────────────────────────────┤
│ (● Live) (2 Due) (3 Doubts) (P4)   │ ← Highlight Tray (max 8; tap → sheet / live session)
├────────────────────────────────────┤
│ [ Today ]  [ Sessions ]            │ ← 2-Segment Toggle (replaces 8-tab Desk)
├────────────────────────────────────┤
│ [📐] Quadratic Equations     Live  │ ← 3-slot flat row (pure icon, no text circles)
│      10-A • Period 1 • 9:00 AM     │
│────────────────────────────────────│
│ [🔬] Force & Motion       9:45 AM  │ ← Tap → Stage Sheet (Slides/HW/Doubt)
│      10-B • Period 2 • 4 slides    │
└────────────────────────────────────┘

Feedback & Doubts (<600px):
┌────────────────────────────────────┐
│ [ Session Polls ]  [ My Doubts •2] │ ← Splits 1-tap polls vs WhatsApp threads
├────────────────────────────────────┤
│ Math • Session 4     Ms. Kulkarni  │ ← Compact 3-line header (kills 7 boxes)
│ Quadratic Equations                │
│ Did today's lesson click?          │
│ [   Got it   ]   [  Need help  ]   │ ← Canonical 1-tap poll (≥48dp targets)
│   Ask a doubt about this lesson    │ ← Opens clean sheet (optional photo)
└────────────────────────────────────┘
```
*Live Tray renders plain label `Period 4` (never `Per4`).*

- **Assignment Detail & Form:** Single scrollable card (`Brief`, native cached `question-paper.pdf` chip) — **zero 4-tab sprawl, zero overlapping FABs**. Gate `⋮` (`Students`, `Notify Class`, `Delete`) strictly to `canEdit == 1`. Student bottom CTA transitions cleanly: **`Choose PDF or Photo`** -> **`Submit`** -> read-only **`Submitted` timestamp** / **`Graded` score card** -> **`Resubmit`** when requested.
- **Lesson Plans:** Clean 3-slot plan list -> swipeable `PageView` Story/Slide Reader (`1 / 4` dots, `>=48dp` `Prev / Next`, pinch-zoom image + text slides). Student view is read-only; expose `+ Page` / `Edit` only inside teacher `⋮` overflow (full authoring stays on `>=1200px` Studio). Move `Achievements & Badges` out of Lesson Plans into `Progress`.
- **Doubts Inbox & 1-on-1 Thread:** Flat 3-slot rows (Avatar + unread dot, Student/Topic, 1-line preview + `10-A Math`, relative `10:15 AM`) with an explicit **`Ask a Doubt`** button in the empty inbox state. Dedicated 1-on-1 chat screen features a pinned 1-line lesson banner, overflow `⋮` menu (`Mark Resolved`, `Mute`, `Report Abuse`), and bottom composer with `>=48dp` photo-attach icon + send button (**zero GIF picker**, **never** stacked thread cards inside a sheet).

### 3.2 Web Medium (`600–1199px`) — WhatsApp Web / Notion 2-Pane Split

*Persistent `72px` compact icon-only `NavigationRail` across all 4 Bucket 2 routes. Strictly 2-pane (never 3 columns below `1440px`).*

```text
+----+-------------------------------------------------------------------------+
| 72 | [Sunrise • Educator v]  [Child*]        [Search / Cmd+K]         [Bell] |
+----+-------------------------------------------------------------------------+
|    | /app/teacher/assignments/42?filter=to_grade            [+ New]  (1 CTA) |
|    +-----------------------+-------------------------------------------------+
|    | [All][To Grade][Done] | Algebra Homework #4               [Mark Closed] |
|    | [Search assignments /]| Grade 9A • Due Thu, 5:00 PM • 18/28 graded      |
|    +-----------------------+-------------------------------------------------+
|    | > Algebra HW #4  18/28|  Brief & Roster (2-pane mode)                   |
|    |   9A • Due Thu   [===]|  • Question Paper.pdf (inline preview / chip)   |
|    |   Optics Lab #2  26/28|  • Submission queue: Rohan D. (Roll 14) [Grade] |
|    |   9B • Graded     done|  • Clicking [Grade] opens Quick Grade 2-pane    |
|    |   Essay Draft 1   4/28|    replacing the master list (PDF | Grade)      |
|    +-----------------------+-------------------------------------------------+
  ^ Nested LayoutBuilder: constraints.maxWidth >= AyaBreakpoints.splitDetailMin (720) ^
```

- **URL Contract** (all routes preserve optional `?school=<id>&student=<id>` strictly for multi-campus & Guardian ward context):
  - `/app/:role/classes/:sessionId?view=today|sessions`
  - `/app/:role/lesson-plans/:planId?page=N&subject=<id>`
  - `/app/:role/assignments/:assignmentId?filter=all|to_grade|submitted|graded|resubmit` (Quick Grade: `/app/:role/assignments/:assignmentId/submissions/:resultId?filter=...`)
  - `/app/:role/doubts/:doubtId?view=polls|inbox&filter=open|resolved`
- **Below `720px` content width** (`600–791px` split window): single-pane push inside the persistent rail.
- **Keyboard** (single-key shortcuts `j/k`, `1–5`, `/`, `←/→`, `r` disabled inside `EditableText`): `↑/↓` or `j/k` move row, `Enter` open, `Esc` clear/close, `/` search, `Cmd/Ctrl+K` palette, `←/→` slide nav, `r` toggles `Request Resubmission` in Quick Grade.

### 3.3 Desktop Expanded (`>=1200px`) — Power-User Workstations

*Persistent collapsible `248px ↔ 64px` `AyaDesktopSidebar` (`Cmd/Ctrl+B`). Fluid `maxWidth: null` canvas.*

```text
+------------+------------------------------------------------------------------------------+
| Sidebar    | QUICK GRADE • Math Assignment #1 • 4/28 graded • [All|To Grade|Resubmit]     |
| 248px<>64  | [k Prev]  Rohan Deshmukh (Roll 14)  [j Next]                [Esc Back to List] |
|            +--------------------------------------------------+---------------------------+
| • Today    | Native Signed-URL PDF Preview (60% fluid)        | Grading Inspector (≥360px)|
| • Classes  | [- 100% +] [Page 1/3] [Rotate] [Download]        | Marks: [ 74 ] / 85        |
| • Lessons  | +----------------------------------------------+ | Chips: [Clear work]       |
| • Assign*  | |                                              | |        [Show steps]       |
| • Doubts   | |   Crisp inline submission preview            | | [ ] Request Resubmission  |
|            | |                                              | | Plagiarism: [6% OK]       |
| [⌘B]       | +----------------------------------------------+ | Comment: [______________] |
|            |                                                  | [Save & Next (⌘/Ctrl+↵)]  |
+------------+--------------------------------------------------+---------------------------+
```
*In Quick Grade, `Save & Next (⌘/Ctrl+↵)` works directly from inside `Marks`/`Comment` inputs and returns focus to the next student's `Marks` input for keyboard-only batch grading.*

- **Slide-Deck Lesson Plan Studio (`>=1200px`):** `260px` `ReorderableListView` slide outline + thumbnails left | Inline plan header + rich editor + image/PDF dropzone right | Optional speaker notes / linked sessions 3rd column at `>= AyaBreakpoints.wideInspectorMin (1440)`.
- **Full-Canvas Live Classroom Stage (`>=1200px`):** `~68%` LiveKit stage + docked bottom A/V bar + **inline Roll-Call drawer** (never tears down call context!) | `32%` (`320–380px`) tabbed sidecar (`Chat | Polls | Doubts | Roster`) with `Lock Chat` / `Mute` / `Report Abuse`.
- **Class Understanding Matrix (`FeedbackResults`, `>=1200px`):** Sticky-header matrix (`Subject/Div × Session #1..N`, tabular `%`, calm semantic red/amber/green tint flagging `<70%` understanding & open doubts). Clicking a cell opens right `35%` inspector (`Esc` restores Pulse on `1200–1439px`; true 3rd column at `>=1440px`).

---

## 4. Safety, Moderation & Realtime Contract

1. **Zero Child Camera Biometrics / Zero Consumer Gemini API:** Strictly prohibited across LiveKit classroom stages, session chats, doubt threads, and plagiarism checks for under-18 flows.
2. **K-12 Chat Moderation & Privacy:** Permanently **retire GIF picker** (`GIF_LIST_OF_GIFS` / `GifEmotionsAdapter`). Every live/doubt chat enforces **`Lock Chat`**, **`Mute`**, **`Close/Resolve`**, and **`Report Abuse`** (`feedback_abuse`). When session chat is locked, students see a calm **`"Send a Private Doubt to Teacher"`** fallback. **No peer grade snooping** on Class Submissions; **no unauthorized adult DMs**. Enforce server-side session/teacher ownership on `feedback_doubt_id` reads and mutations (`reply`/`mute`/`close`) so teachers cannot access another teacher's student doubt threads.
3. **External Conference & Media Safety:** Remove hardcoded 2017 Google Drive ID (`0B0TWwThhXQHUNnIyTDNJTkxzX0U`) and `gview` WebView. Allowlist `https://` URLs in `_launchExternalMeeting()`; gate external handoffs inside Junior Kids OS behind the Parental Gate.
4. **Unified Realtime & Typed Routing:** Retire dual Firebase RTDB + Volley PHP chat writes in favor of server-persisted WebSocket/SSE threads. Retire brittle Gson JSON-string `"class"` intent extras in favor of typed ID routes (`/app/:role/assignments/:id`).

---

## 5. Concrete Delta vs. Current `stacks/flutter/`

| File | Current Issue / Gap | Required Change After Approval |
|---|---|---|
| `lib/features/learning/live_classroom_stage_sheet.dart` | Hardcodes `>= 680` (`L138`) instead of `720`; `maxDialogWidth: 920` modal wastes desktop width; `maxHeight: 220` chat box (`L388`); leaks dev jargon (`L197–268`: `LiveKit Sandbox JWT` `L199`, `Identity: ... • ${token.livekitUrl}` `L236`, `Publish Grant` `L255`, `Subscribe Grant` `L261`); fake local mic/cam toggles; missing `Mute`/`Report Abuse`; `Period Roll-Call` pops active call (`L307–311`); un-allowlisted `_launchExternalMeeting()` (`L118–125`); checks `canWriteAcademic` instead of `token.roomAdmin`. | Promote to in-workspace route `/app/:role/classes/:sessionId`; align split to `AyaBreakpoints.splitDetailMin (720)`; strip dev jargon; full-height chat sidecar + `Mute`/`Report Abuse` + `Send a Private Doubt` when locked; inline Roll-Call sheet; `https://` allowlist; `Slides / Homework / Ask a Doubt` 3-button strip. |
| `lib/features/learning/lesson_planner_section.dart` | **Crash:** `chapters.first` with no empty guard (`L299`); **1-click destructive delete** with zero confirmation (`L153–160, 231–244`); checks `canWriteAcademic` instead of `isCreator` (`LessonPlanDetailModel` lacks `isCreator` — add to model/API first); wrapping `ChoiceChip`s for both plans & pages; mixes `Achievements & Badges` inside planner; plain `Text` only (`LessonPlanPageModel` exposes `imageLink` and `documentId`, currently ignored); popup closes after each page. | Guard empty `availableChapters`; require `AppConfirmationDialog` before delete; add `isCreator` to `LessonPlanDetailModel`/API and enforce it; extract `Achievements & Badges`; collapsible chapter list + swipeable `PageView` slide reader (`imageLink` + PDFs + `←/→` keys); `>=1200px` Slide-Deck Studio with `ReorderableListView`. |
| `lib/features/learning/learning_hub_view.dart` | Crams 8 modules behind wrapping `ChoiceChip`s (`L115–138`); 3 competing top-bar actions; dumps `EntityDocumentVault` below assignments; raw IDs (`Question Paper #12`, `DMS File #44`); grading inside modal sheet without inline PDF preview. | Split into URL-synced `/classes`, `/lesson-plans`, `/assignments`, `/doubts` inside persistent rail; 1 primary CTA per header; human labels (`Question Paper.pdf`); 2-pane **Quick Grade** (`>=720px`) with native signed-URL PDF preview. |
| `lib/features/feedback/feedback_view.dart` | Summary badges both use `AppStatusTone.primary` (`L430–441`; note `L475–478` already uses `AppStatusTone.warning` for non-`'yes'` outcomes); wraps `AppStatusBadge` in `FittedBox` (`L460, 470`); traps all doubts inside `680px` modal sheet with nested `Select Thread` cards; leaks `"Effective outcome: yes"`; auto-selects first thread instead of new-doubt box for students; missing `Mute`/`Report Abuse` & photo attachment; vague failure snackbar (`L111–116`). | Split into `Session Polls | My Doubts` (`/app/:role/doubts`); semantic red/amber/green tint for `<70%` understanding + unresolved count; remove `FittedBox`; 2-pane WhatsApp inbox + live chat (`>=720px`); `>=1200px` **Class Understanding** matrix; `"Ask a Doubt"` button directly on lecture card; `Mute`/`Report Abuse`; explicit 5-state errors. |
| `lib/features/dashboard/dashboard_view.dart` | `Open Assignments` cards dump user into generic `AppRoutes.learning` (`L345–350, 407–426`). | Deep-link directly to `/app/:role/assignments/:assignmentId` with brief & upload box open. |

---

## 6. Ranked 200% Product Upgrades & Moonshots (Bucket 2 -> Logged in `IDEAS_LEDGER.md`)

| ID | Upgrade | Effort | Impact | Summary |
|---|---|---|---|---|
| `B2-1` | **1-Screen SpeedGrader Workstation** | `M` | Pitch-Winner | Inline native PDF left + tabular marks, 1-tap feedback chips & `j/k` / `⌘↵` next-student advance right. |
| `B2-2` | **1-Tap Post-Class Pulse at Session Exit** | `S` | Pitch-Winner | `"Did today's lesson click?"` (`Got it / Need help` + optional doubt) right inside Live Session exit. |
| `B2-3` | **Auto-Linked Teaching Loop (`Slide -> Live -> HW -> Doubt`)** | `M` | Pitch-Winner | Bidirectional spine tagging exact slide # on homework & doubts, with `Teach This Plan` & `+ Assign Homework` in-session. |
| `B2-4` | **Deterministic "Confused Topic Radar"** | `S` | Pitch-Winner | Zero-LLM ranking of chapters with highest `Need help` % & open doubts -> 1-tap `Schedule Recap`. |
| `B2-5` | **"Answer Once, Help Everyone" Anonymized Class FAQ** | `S` | High | Converts a resolved doubt into a zero-PII pinned FAQ card on the chapter slide. |
| `B2-6` | **Native Swipe Slide Reader & Drag-Reorder Composer** | `M` | High | Story-style `PageView` reader + inline `+ Page` / `Duplicate as Template` studio. |
| `B2-M1` | **Moonshot: "Replay My Class in 30 Seconds"** | `L` | Pitch-Winner | Deterministic 3:30 PM 3-card Story recap for parents & students (slide summary + check-in + top FAQ; zero LLM). |
| `B2-M2` | **Moonshot: Offline Paper-to-Submission Smart Capture** | `L` | Pitch-Winner | On-device edge-detect + multi-page PDF stitch (zero cloud AI/biometrics) feeding directly into SpeedGrader. |

*Recommended top 2 to build first:* **`B2-1` (1-Screen SpeedGrader)** and **`B2-2` (1-Tap Post-Class Pulse)** — added to `IDEAS_LEDGER.md` under **Proposed (Pending User Pick)**.
