# Bucket 3 Blueprint — Exams & Red-Pen Grading (Exams, Results, Question Bank, Paper Builder, Answer-Sheet Studio & Study Coach)

> **Design System:** [DESIGN.md](../../DESIGN.md) (v1.1, Approved)
> **Atlas Sources:** `13-exams-and-results.md` (15 Activities, 11 Fragments, 25 PNGs) + `14-question-bank-and-paper-builder.md` (6 Activities, 4 Fragments, 9 PNGs) + `15-answer-sheet-editor-and-exam-coach.md` (6 Activities, 4 Fragments, 5 PNGs)
> **Status:** Draft v1.1 — Round 2 Verified (Ready for Approval)
> **Coverage Check:** `27 / 27` Activities + `19 / 19` Fragments = `46 / 46` classes (`100%`).

---

## 1. JIT Screen Consolidation Map (`27 Activities + 19 Fragments` -> `3 URL-Synced Views + Focused Studios`)

Legacy Android scattered exams across 46 classes, 5 deterministic crashes, 8-FAB forms, a hijacked Lesson Plan layout for Student Goals, a dead Google Drive 404 viewer, and a false-alarm red `ERROR - NONE` banner. Aya consolidates them into **3 URL-synced workspace views** mounted inside the persistent rail/sidebar (`>=600px`): **Exams & Results** (`/app/:role/exams`), **Question Bank & Papers** (`/app/:role/question-bank`), and **Study Coach & Goals** (`/app/:role/exam-coach`).

### 1.1 `13-exams-and-results.md` (15 Activities + 11 Fragments)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 1 | `ExamSectionActivity` | Activity | `Exams` (`/app/:role/exams`) | **Redesigned** | Replaces 6 clipped ALL-CAPS tabs with 3 clean tabs (`Exams`, `Bank & Papers`, `Coach` for staff; `Exams`, `Results`, `Coach` for students/parents). |
| 2 | `ExamMainListOfExamsActivity` | Activity | `Exams` (inline child list) | **Merged** | Term/Main exams expand inline to list child Unit exams (zero extra Activity hop). |
| 3 | `ExamResultListOfStudentsActivity` | Activity | `Exams` (`?view=results`) | **Redesigned** | Replaces giant 5-ring donut cards with spreadsheet-speed Marks Entry Register + bulk `Publish Results`. |
| 4 | `ExamMainResultListOfStudentsActivity` | Activity | `Exams` (`?view=results&tier=term`) | **Merged** | Unified Marks & Rankings table fixing duplicate `88.5%` rings & contradictory pass/max labels. |
| 5 | `ExamPracticeListOfChaptersActivity` | Activity | `New Practice Quiz` sheet | **Merged** | Chapter selection built directly into the Practice Quiz step flow. |
| 6 | `ExamPracticeListOfMyExamsActivity` | Activity | `Exams` (`Practice` filter) | **Merged** | Filter chip toggles `Official | Practice` inside the unified list. |
| 7 | `ExamPracticeListOfStudentAnswersActivity` | Activity | `Exams` (`?view=grader` filmstrip) | **Merged** | Multi-page scan filmstrip inside the Red-Pen Studio. |
| 8 | `ExamPracticeResultListOfStudentsActivity` | Activity | `Exams` (`?view=results&tier=practice`) | **Fixed & Merged** | **Kills deterministic `NPE` (`L228` mismatched `R.id.root_layout`).** |
| 9 | `CreateEditViewExamActivity` | Activity | `ExamComposerSheet` | **Redesigned** | Replaces 5 unlabeled FABs with 1 primary CTA (`Save Exam`) + `⋯` actions menu; plain labels (`Unit`, `Term`, `Practice`). |
| 10 | `CreateEditViewExamMainActivity` | Activity | `ExamComposerSheet` (`tier=term`) | **Merged** | Same unified composer (zero 5-FAB sprawl). |
| 11 | `CreateEditViewExamPractice` | Activity | `New Practice Quiz` sheet | **Redesigned** | **Kills 8 unlabeled FABs.** Simple `Subject -> Chapters -> When -> Marks` + `Private / Share with class`. |
| 12 | `CreateEditViewExamResultStudentActivity` | Activity | `Report Card Inspector` | **Merged** | Inline marks (decimal `.5` supported) + comment inside Results 2-pane/table. |
| 13 | `CreateEditViewMainExamResultStudentActivity` | Activity | `Report Card Inspector` | **Fixed & Merged** | **Kills hardcoded 7-subject `get(0)..get(6)` crash** using dynamic `ListView.builder` / `DataTable`. Removes `"Urvi - 75%"` leak. |
| 14 | `CreateEditViewExamPracticeResultStudentActivity` | Activity | `Report Card Inspector` | **Merged** | Unified dynamic scorecard inspector. |
| 15 | `GuestResultActivity` | Activity | — | **Retired** | **Deterministic `NPE` (`L260` missing `frameLayoutOverall`).** Replaced by public Guest Microsite results (Bucket 9). |
| 16 | `EandRStudentFragment` | Fragment | `RoleHomeShell` Tab 0 / `Exams` | **Fixed & Merged** | **Kills `FlexibleAdapter` `ClassCastException` (`getItemViewType()`).** Renames `E & R` -> `Exams`. |
| 17 | `EandRTeacherPrincipalFragment` | Fragment | `RoleHomeShell` Tab 0 / `Exams` | **Fixed & Merged** | **Kills `DatabaseEandRTeacherPrincipalService:723,731` `NPE`.** |
| 18 | `ExamsStudentFragment` | Fragment | `Exams` (`Schedule`) | **Merged** | Clean 3-slot rows; fixes `Num of students ... Duration - 12` collision & `examFrom_1` raw keys. |
| 19 | `ResultsMainStudentFragment` | Fragment | `Exams` (`Results`) | **Redesigned** | Fixes `"Passing % 88 %"` colliding over `"Overall %"` and raw `examConductedOn_1`. Horizontal comparison bar (`Lowest — Avg — You — High`). |
| 20 | `ResultsStudentFragment` | Fragment | `Exams` (`Results`) | **Merged** | Same clean dynamic report card; `"Results pending"` state when marks aren't posted (never misleading `40%` ring). |
| 21 | `ResultsPracticeStudentFragment` | Fragment | `Exams` (`Results`, Practice filter) | **Merged** | Shows student practice scores cleanly. |
| 22 | `ExamPracticeStudentFragment` | Fragment | `Exams` (`Practice` filter) | **Merged** | Replaces unlabeled orange smiley/`+` circles with one `+ New Practice` CTA. |
| 23 | `ExamSectionMainExamsFragment` | Fragment | `Exams` (`Term` filter) | **Merged** | Unified exam feed. |
| 24 | `ExamSectionExamsFragment` | Fragment | `Exams` (`Unit` filter) | **Merged** | Unified exam feed. |
| 25 | `ExamSectionMainExamResultsFragment` | Fragment | `Exams` (`Results`, Term filter) | **Merged** | Unified results register. |
| 26 | `ExamSectionResultsFragment` | Fragment | `Exams` (`Results`, Unit filter) | **Merged** | Unified results register. |

### 1.2 `14-question-bank-and-paper-builder.md` (6 Activities + 4 Fragments)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 27 | `QuestionBankListActivity` | Activity | `Question Bank` (`/app/:role/question-bank`) | **Redesigned** | **Strictly gated by `exam_confidential` / `canAccessQuestionBank`.** Kills overlapping `+` & duplicate Back FAB; adds type/difficulty/chapter filter popover. *(Note: Atlas `13.14` `LessonPlanQuestionBankSubjectsFragment`, reused in `ExamSectionActivity` Tab 5, is mapped in `bucket-02-classroom-teaching.md` #17 and folded into Question Bank subject filter.)* |
| 28 | `CreateEditViewQuestionBankQuestionActivity` | Activity | `QuestionDrawer` (slide-over) | **Redesigned** | Replaces checkbox wall with `MCQ | Descriptive` toggle, `Difficulty 1–5` slider, `>=2` dynamic options, inline image attach, real Chapter picker (no raw `Chapter ID`). |
| 29 | `QuestionPaperGenerateActivity` | Activity | `Paper Builder Studio` (`?view=papers`) | **Redesigned** | Combines section setup + live preview + A4 PDF export in one 2-pane studio (strictly 2 panes `<1440px`). |
| 30 | `CreateEditViewQuestionPaperActivity` | Activity | `Auto-Generate` popover | **Merged** | Folds 2-toggle screen into compact inline popover. |
| 31 | `CreateEditViewQuestionPaperSectionActivity` | Activity | Section rule card (left pane) | **Merged** | M3 `RangeSlider` (`1–5`) + live `"42 matching questions available"` count + editable `timeNeeded` (kills hardcoded `15`). |
| 32 | `ExamPracticeQuestionSolutionPaperActivity` | Activity | Native Signed-URL PDF Viewer | **Fixed & Merged** | **Kills `drive.google.com/viewerng` 404 hack.** Direct `Preview`, `Download PDF`, `Print` buttons. |
| 33 | `QuestionPaperSectionsFragment` | Fragment | Paper Builder left pane | **Merged** | Neutral `primaryContainer` header when valid (`0 errors`); `errorContainer` strictly on real failure. |
| 34 | `QuestionsOfQuestionPaperFragment` | Fragment | Paper Builder right pane | **Redesigned** | **Kills solid dark red banner reading `ERROR - NONE`** & raw `choiceOneText_1` keys. Shows crisp **`Answer: A`** badge. |
| 35 | `QuestionPaperQuestionPaperFragment` | Fragment | Paper Builder `Question Sheet` toggle | **Merged** | Live A4 preview + direct Download/Print (`"PDF Ready"` — zero `"%PDF-1.4"` jargon). |
| 36 | `QuestionPaperSolutionPaperFragment` | Fragment | Paper Builder `Answer Key` toggle | **Merged** | **Confidential:** Hidden from students/guardians/guests until published post-exam. |

### 1.3 `15-answer-sheet-editor-and-exam-coach.md` (6 Activities + 4 Fragments)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 37 | `AnswerImageEditorActivity` | Activity | `Red-Pen Studio` (`/app/:role/exams/:examId?view=grader`) | **Fixed & Redesigned** | **Kills `VectorDrawable` `ClassCastException` (`L178`)** & 3-char integer marks cap (supports `.5` decimals). Replaces static backdrop with real multi-page scans + filmstrip. |
| 38 | `PropertiesBSFragment` | DialogFragment | Floating pill color/width popover | **Merged** | Compact Red/Green/Blue pen picker inside `AppAnnotationCanvas`. |
| 39 | `EmojiBSFragment` | DialogFragment | Quick Rubric Stamps (`✓`, `✕`, `+0.5`, `+1`, `+2`, `−0.5`) | **Merged** | First-class 1-tap grading stamps with auto-summing page total. |
| 40 | `TextEditorDialogFragment` | DialogFragment | Inline canvas callout input | **Merged** | Click callout to edit or delete inline. |
| 41 | `ExamCoachEvaluateListOfStudentsActivity` | Activity | `Study Coach` (`?view=tiers`) | **Redesigned** | Deletes double purple circles & blocking snackbar covering Save FAB; auto-saves inline tier pill (`Avg %` visible). |
| 42 | `SetStudentSubjectEvaluationActivity` | Activity | `Study Coach` (`?view=tiers`) | **Merged** | Unified Subject / Specific Exam tier matrix + designed empty state (`Assign Class` CTA). |
| 43 | `ExamCoachExamListOfNotificationsActivity` | Activity | `Study Coach` (`?view=tips`) | **Merged** | Replaces 3 stacked FABs with TopAppBar action + expandable 6-tier preview. |
| 44 | `ExamSectionExamCoachNotificationsFragment` | Fragment | `Study Coach` (`?view=tips`) | **Merged** | Unified upcoming tips & reminders feed. |
| 45 | `CreateEditViewExamCoachNotificationActivity` | Activity | `Study Tip Composer` (`?drawer=new-tip`) | **Redesigned** | **Kills `"Creating new a exam coach notification"` typo** & 6 giant empty boxes. Base Message + band tabs + school-approved template presets (zero consumer Gemini). |
| 46 | `UpdateViewStudentGoalActivity` | Activity | `My Target Goal` sheet (`?view=goals`) | **Fixed & Redesigned** | **Kills hijacked `"Create a lesson plan page"` layout (`L126`).** Slider vs current avg + native date picker + study note. |

---

## 2. 11-Role + Sub-Tier RBAC Matrix (Positive Allowlist — Fail-Closed)

Covers all **27 legacy `USER_SUB_ACCOUNT_TYPE` strings** (`DESIGN.md` §5.1). **Default is `readOnly: true` / `403 Forbidden`** unless a positive capability (`canManageExams`, `canAccessQuestionBank`, `canGenerateOwnPracticePaper`, `canViewSolutionKey`, `canGradeUnitExam`, `canAddMainExamClassTeacherRemark`, `canManageStudyCoach`, `canEditOwnGoal`) is granted server-side. **Never** use negative denylists like `!isStudentOrGuardian`.

| Role & Legacy Sub-Types | Exams & Marks Register | Question Bank & Official Papers (`exam_confidential`) | Red-Pen Studio (`AppAnnotationCanvas`) | Study Coach, Tiers & Goals |
|---|---|---|---|---|
| **1. Junior Kids** (`MaleStudentJr`, `FemaleStudentJr`) | Hidden (`403`) | Hidden (`403`) | Hidden (`403`) | Hidden (`403`) |
| **2. Student (Sr)** (`Student`, `Male/FemaleStudent`, `Male/FemaleStudentSr`) | View own schedule & published results; create/join **Practice Quizzes** | **NO school Question Bank (`403`).** Own Practice Quiz section config/PDFs (`canGenerateOwnPracticePaper`, `is_practice_exam=1`) & published official **Question Sheets** only (**NO unpublished Answer Keys**) | Read-only own annotated sheets | View own tips; edit **own** Target Goal (`studentId == auth.uid`) |
| **3a. Teacher Type A** (`Teacher`, `TeacherTypeA`, `IS_CLASS_TEACHER=true`) | Create/edit own Unit exams; grade Unit marks; **Term/Main overall class-teacher remark** | Full CRUD on own questions (`isCreator == 1`); build/lock own exam papers | Annotate & score assigned exams (`readOnly: false`) | Evaluate tiers & schedule tips (school-approved templates only) |
| **3b. Teacher Type B** (`TeacherTypeB`, `IS_CLASS_TEACHER=false`) | Create/edit/grade **own subject** Unit exams (**NO** Main Exam overall remark) | Full CRUD on own subject questions; build/lock own papers | Annotate & score own subject exams | Same for assigned subjects |
| **4a–4c. Guardian Type A–C** (`Guardian`, `GuardianTypeA/B/C`) | Read-only ward schedule & published results (`GuardianTypeC` explicitly wired) | **NO school Question Bank (`403`).** Published Question Papers only | Read-only ward annotated sheets | Read-only ward tips & target goal |
| **5a–5d. Staff Type A–D** (`Staff`, `StaffTypeA–D`) | Hidden unless granted **`Exam Cell` (`exam_confidential`)** scope | **Exam Cell only** (Registrar/HR/Accounts/Transport = `403`) | Hidden (`readOnly: true`) | Hidden unless Exam Cell |
| **6. Principal** (`Principal`) | Full school read-only oversight (inspect & notify; no silent mark edits) | Review/inspect papers (`canEdit == 0` unless creator) | Read-only (`readOnly: true`) | Read-only oversight |
| **7. School Admin** (`SchoolAdmin`) | Full Term/Main & Unit exam CRUD, schedule & notify | Full school Question Bank & paper management | Read-only (`readOnly: true`) | Manage approved template library & tips |
| **8. Trustee** (`Trustee`) | Read-only executive KPIs | Read-only oversight | Hidden (`403`) | Read-only aggregate |
| **9. Ex-Student** (`ExStudent`, `ExStudentMale/Female`) | Historical read-only transcripts only | Hidden (`403`) | Hidden (`403`) | Hidden (`403`) |
| **10. Guest** (`Guest`) | Public published school results only (on microsite) | Hidden (`403`) | Hidden (`403`) | Hidden (`403`) |
| **11. Main** (`Main`) | Cross-school audit (tenant-scoped) | Platform oversight / moderation | Read-only audit | Audit only |

---

## 3. Side-by-Side 3-Platform Layout Blueprints

### 3.1 Mobile Compact (`<600px`) — WhatsApp / Instagram JIT

```text
Exams (<600px):                           Red-Pen Editor (<600px, Full-Screen):
+------------------------------------+    +------------------------------------+
| [Sunrise High v]       [Bell] (MK) |    | [X]      < 1 / 4 >         [Save]  |
+------------------------------------+    +------------------------------------+
| Exams        [+ New]  [⋯]          |    |  +------------------------------+  |
| [ Exams ] [ Results ] [ Coach ]    |    |  |  x^2 - 5x + 6 = 0            |  |
| (All) (Live) (Official) (Practice) |    |  |  (x-2)(x-3) = 0    (✓) +1    |  |
+------------------------------------+    |  |  x = 2, x = 3      (✓) +0.5  |  |
| [📐] Math Unit Test 2      LIVE    |    |  |   (2-finger pan/zoom always) |  |
|      18 Dec · Pass 40/100 · Ready  |    |  +------------------------------+  |
|------------------------------------|    | [7.5/10] [Remarks] [Save & Next →] |
| [🔬] Physics Mid-Term     UPCOMING |    | [Pen][✓][✕][+0.5][+1][+2][−0.5] →  |
|      22 Dec · Pass 35/100 · Draft  |    | [Undo] [Redo]     (48dp h-scroll)  |
+------------------------------------+    +------------------------------------+
```

- **Forms (`Exam` / `Practice Quiz`):** Single docked bottom primary CTA (`Save Exam` / `Create Practice Quiz`); secondary actions (`Chapters`, `Students`, `Question Sheet`, `Answer Key`, `Notify`, `Leave`) tucked inside `⋯` `AppAdaptiveSheet`. **Zero multi-FAB clusters.** `New Practice Quiz` uses an `AppAdaptiveSheet` (`92%` detent) 4-step flow: `1. Subject` -> `2. Chapters` -> `3. When & Marks` -> `4. Private / Share with class`.
- **Result Card:** `Wrap` (`8px` gap — never fixed `Row`) of 3 tabular pills (`88.5% • Passed` | `Pass 40%` | `Rank #12` policy-gated) + collision-safe horizontal comparison bar (`Lowest`/`High` pinned ends, `Avg` above track, `You` below track). When marks aren't posted yet: show **`"Results pending"`** (never a scary `40%` ring!).
- **Study Coach (`<600px`):**
  - *Staff:* `Tiers | Tips` toggle; 3-slot auto-save tier rows (`[avatar]` · `Name + Avg %` · `[Tier ▾ ✓]` `>=48dp`); `1` primary CTA `New Tip` opening the composer sheet with a horizontally scrollable `>=48dp` band strip (`All · Top · Strong · Steady · Growing · Focus · Support` — zero `Mid+` jargon or blocking snackbars).
  - *Student/Parent:* Read-only tip feed + single **`My Target Goal`** CTA opening a `60%`/`92%` `AppAdaptiveSheet` (target slider vs current avg, native date picker, study note).

### 3.2 Web Medium (`600–1199px`) — WhatsApp Web / Notion 2-Pane Split

*Persistent `72px` compact icon-only `NavigationRail`. Strictly 2-pane (`>= 720px` inner `LayoutBuilder`, i.e., viewport `>= 792px`; single-pane push below `792px`).*

```text
+------+-----------------------------------------------------------------------+
| 72px | [Sunrise • Educator v]    [Search / ⌘K]                   [Bell] (MK) |
| Rail +-------------------------+---------------------------------------------+
|      | Exams  (Schedule | Results | Grade Papers)              [+ New Exam]  |
| [🏠] +-------------------------+---------------------------------------------+
| [📝]*| [All][Unit][Term][Prac] | Term 1 Mathematics             [Edit] [⋯]   |
| [❓] | ▸ Unit 2 Fractions      | Max 100 · Pass 40 · 42 students · 60 min    |
| [🎯] |   6A · Live · 40/100    | ─────────────────────────────────────────── |
|      |   Mid-Term Science      |  Results Register / Report Card Inspector   |
|      |   Term · 600M · 12 Sep  |  (Multi-ring High/Avg/You/Lowest + dynamic  |
| ──── |   Practice: Ratios      |   subject rows; PDF Preview/Download/Print) |
| [⌘K] |   Self · Closed · Ready |  URL: /app/teacher/exams/42?view=results    |
+------+-------------------------+---------------------------------------------+
```

- **URL Contract** (all routes preserve optional `?school=<id>&student=<id>` strictly for multi-campus & Guardian ward context):
  - `/app/:role/exams/:examId?view=schedule|results|grader&tier=unit|term|practice&submission=<id>`
  - `/app/:role/question-bank/:id?view=bank|papers&subject=<id>&chapter=<id>&type=mcq|desc&diff=1-5`
  - `/app/:role/exam-coach/:id?view=tiers|tips|goals&exam=<id>&tier=1-6`
- **Paper Builder (`?view=papers`):** Left `340px` section rules + right fluid live A4 preview (`Question Sheet | Answer Key`). **No 3rd column below `1440px`.**
- **Red-Pen Grader (`?view=grader`):** Flex-height `Expanded` canvas (no outer `SingleChildScrollView` fighting trackpad zoom) + pinned bottom grading strip (`Marks [7.5/10]`, `Remarks`, `Save & Next →`).
- **Keyboard** (single-key shortcuts `j/k`, `P/T/E`, `/`, `←/→` disabled inside `EditableText`; `1–5` reserved for global rail/sidebar nav): `↑/↓`/`j/k` move row/script, `P`/`T`/`E` switch Pen/Text/Eraser when canvas focused, `←/→` prev/next scan page in filmstrip, `Cmd/Ctrl+Z`/`Y` undo/redo, `Cmd/Ctrl+Enter` save & next (works inside Marks/Comment and returns focus to next `Marks`), `Esc` clear/close.

### 3.3 Desktop Expanded (`>=1200px`) — Power-User Workstations

*Persistent collapsible `248px ↔ 64px` `AyaDesktopSidebar` (`Cmd/Ctrl+B`). Fluid `maxWidth: null` canvas. On **`1200–1439px`**, use strictly **2 panes** (Queue left + Studio/Canvas with pinned bottom grading strip, or collapsible Queue drawer). **3-column layout opens only at `>= AyaBreakpoints.wideInspectorMin (1440)`** (or when `Cmd/Ctrl+B` collapses the sidebar to `64px`).*

```text
+---------------+-----------------------------------------------------------------------------+
| Sidebar (248) | KPI Strip (88px, tabular): [34/40 Graded] [Avg 74.2%] [Pass 92%] [Publish]  |
|  Exams*       +--------------------+-----------------------------------+--------------------+
|  Question Bank| Scripts Queue (240)|  RED-PEN STUDIO (≥1440px 3-col)   | Inspector (300px)  |
|  Study Coach  | [Pending 6|All 40] |  AppAnnotationCanvas (full-H)     |  Marks: [ 7.5 ]/10 |
|               | ▸ Rohan D.  7.5/10 |  [Pen][✓][✕][+0.5][+1][+2][T][Er] |  [+0.5][+1][−0.5]  |
|  [⌘B Collapse]|   Urvi P.   Pending|  [Pg1][Pg2][Pg3] Real Filmstrip   |  Remarks: ________ |
|               |   (j/k next script)|                                   |  [Save & Next ⌘↵]  |
+---------------+--------------------+-----------------------------------+--------------------+
```

- **Paper Builder Studio (`>=1200px`, 2-pane default):** `360–420px` Section Rules (`RangeSlider 1–5`, editable `timeNeeded`, live `"42 matching questions"`) left | Live Printable A4 preview + drag-reorder right (`primaryContainer` valid header; `errorContainer` **only** on real error; `Answer: A` pill). Optional 3rd PDF column at `>= AyaBreakpoints.wideInspectorMin (1440)`.
- **Spreadsheet-Speed Marks Register (`>=1200px`):** Sticky-header dynamic variable-subject `DataTable` with **pinned `Roll | Student` left columns** and horizontal scroll for `[Subject 1..N]` (`| Total | % | Rank | Status | Remark`). `Tab`/`Shift+Tab` right/left across subjects, `Enter`/`↑/↓` down/up across students, **`AB` stored as explicit Absent status enum** (bypasses `0..maxMarks` numeric validation), inline validation, bulk **`Publish Results`** with preview confirm.
- **Performance Tiers & Study Tips Matrix (`>=1200px`):** Unified `15.2` + `15.7` table with auto-save tier dropdown + right `380px` Base Message & 6-tier composer using school-approved templates.

---

## 4. Safety, Exam Integrity & Data Validation Contract

1. **Zero Consumer Gemini API / Zero Camera Biometrics:** Strictly prohibited on under-18 Study Coach tips, answer-sheet grading, proctoring, and student goals. Study tips use teacher-authored / school-approved static templates only.
2. **Positive `exam_confidential` Isolation:** Enforce `canAccessQuestionBank` and `canViewSolutionKey` server-side (`403`) + client route guards. Students/Guardians/Guests/ExStudents/JuniorKids/non-Exam-Cell Staff **never** receive school Question Bank payloads or unpublished official Solution Papers.
3. **Finite Decimal & Bounds Validation (Client + Server):** Reject `NaN`/`Infinity` (`parsed.isFinite`), enforce `0 <= marks <= maxMarks` (`.5` decimal step end-to-end, format `7.5` not `8`), `0 < passingScore <= maxScore` (no `?? 100` fallback), `1 <= minDiff <= maxDiff <= 5`, `1 <= questionMarks <= 100`, `timeNeeded > 0` seconds, `0 <= targetPercent <= 100` (finite decimal), `>= 2` non-empty MCQ choices with `>= 1` correct, and guard empty division/subject/chapter pickers.
4. **Zero Cross-Tenant Fallback IDs:** Ban `?? 1` / `101` defaults in ViewModels; abort cleanly on missing `schoolId`.
5. **Native Signed-URL PDFs Only:** Ban `drive.google.com/viewerng` 404 wrappers; stream PDFs/scans via tenant-scoped signed URLs with `Preview`, `Download PDF`, and `Print`.

---

## 5. Concrete Delta vs. Current `stacks/flutter/`

| File | Current Issue / Gap | Required Change After Approval |
|---|---|---|
| `lib/features/exams/exams_view.dart` | Negative denylist `!isStudentOrGuardian` leaks Question Bank tab & Answer Key (`L304, 1231`); Red-Pen `readOnly: false` for all non-student/non-guardian roles (`L1464–1563`); `Set/Edit/Delete Goal` lacks role/ownership check (`L224–242, 1706–1738`); `toStringAsFixed(0)` rounds `7.5` -> `8` (`L1502`); pending Unit Exam draws `40%` pass gauge (`L606–615`); Term/Practice exams lack scorecards; `"DMS %PDF-1.4 Ready:"` jargon (`L1202`); no direct Download/Print buttons; hardcoded `Ch 1, Ch 2` (`L760`); `ChoiceChip` exam bar balloons at 20+ exams (`L1390–1422`); `isWide >= 720` non-canonical breakpoint; missing Results Register & Coach Tiers/Tips; `predicted/target` overflows `AppRadialScoreGauge` (`L1746`); `360° Evaluations` button crowds header (`L141–147`). | Switch to positive allowlist capabilities + default `readOnly: true`; split into URL-synced `/exams`, `/question-bank`, `/exam-coach`; fix decimal formatting (`tabularFigures`); `"Results pending"` empty state + multi-ring comparison; plain `"PDF Ready"` + direct Download/Print; dynamic chapters; searchable exam dropdown; Spreadsheet Marks Register; Study Coach Tiers & Tips Matrix; concise gauge center label (`78%`). |
| `lib/features/exams/exams_view_model.dart` | Fetches school Question Bank for Students/Guardians on `ExamsHubTab.papers` (`L196–199`); no role guard on `ExamsHubTab.questionBank` (`L194–195`); hardcoded `?? 1` / `101` / `1001` tenant/vault/student fallbacks (`L88, 104–112, 126–130, 157–162, 726, 843`). | Gate Question Bank fetch behind `canAccessQuestionBank`; add route/tab role guard; delete `?? 1` / `101` / `1001` fallbacks (fail closed on missing `schoolId`). |
| `lib/features/exams/exams_sheets_and_grader.dart` | `NaN` passes marks check (`L1309–1317`); `toStringAsFixed(0)` rounds `7.5` -> `8` (`L1224`); silent `catch (_) {}` on `exportPngBytes` (`L1163–1170`); `?? 100` fallback (`L188–192`); `divisions.first` unguarded (`L65–66`); forces all 4 MCQ options (`L435–481`); raw `Chapter ID` input (`L362`); locks MCQ edits when `existing != null` (`L432–499`); Paper Builder uses 34-char truncated `FilterChip` soup (`L821–850`) + hardcoded `timeNeeded: 15` (`L936`); fixed `height: 480` canvas inside `SingleChildScrollView` (`L1188–1354`); fake `_HandwrittenSheetPreviewBackdrop` (`L1359`); hardcoded `Goal Date: 2027-03-31` (`L966–1065`). | Add `isFinite` + full bounds validation; fix decimal formatting; surface PNG export error state; guard empty pickers; `>=2` MCQ options editable; real Chapter picker; 2-pane Paper Builder with search/filter/editable `timeNeeded`; viewport-locked `Expanded` Red-Pen Studio + real scan filmstrip + `j/k` & `⌘↵`; native date picker + target slider. |
| `packages/aya_ui/lib/src/app_annotation_canvas.dart` | Missing `eraser` tool & `+0.5`/`+1`/`+2`/`−0.5` stamp presets (`L9–28`); hardcoded stroke colors (`L689–692`); callouts lack click-to-edit/delete UI despite `updateCalloutLabel` (`L401`); unguarded `loadFromJson`. | Add `AppAnnotationTool.eraser`, numeric `markValue` stamps (`+0.5`, `+1`, `+2`, `−0.5`), auto 2-finger pan/zoom, theme-safe colors, inline callout edit/delete, safe JSON parsing. |
| `packages/aya_ui/lib/src/app_radial_score_gauge.dart` | `maxWidth: size * 0.64` risks ellipsis on compound labels at `125%+` zoom (`L204–214`). | Use single primary `%` center label + secondary `subtitle` row below/inside safe bounds. |

---

## 6. Ranked 200% Product Upgrades & Moonshots (Bucket 3 -> Logged in `IDEAS_LEDGER.md`)

| ID | Upgrade | Effort | Impact | Summary |
|---|---|---|---|---|
| `B3-1` | **Auto-Summing Red-Pen Mark Stamps + Rapid Queue** | `M` | Pitch-Winner | Numeric stamps (`+0.5`, `+1`, `+2`, `−0.5`) auto-total into Marks + `Save & Next (⌘↵)` across real multi-page scans. |
| `B3-2` | **1-Click Exam Blueprint -> Balanced Paper & Instant PDFs** | `M` | Pitch-Winner | Deterministic constraint solver (`Easy/Med/Hard` mix, freshness) + **Question Sheet** & Confidential **Answer Key** PDFs + 1-tap question swap. |
| `B3-3` | **Smart Deterministic Study Tips (School-Approved Packs)** | `S` | Pitch-Winner | Zero-LLM template library matched to weak chapters & performance band (`"Next 2 Best Actions"`). |
| `B3-4` | **NEP 2020 Holistic Progress Card** | `M` | Pitch-Winner | Horizontal `Lowest — Avg — You — High` bar + term growth `+7.5%` + competency tags + PTM-ready PDF share. |
| `B3-5` | **Unified 3-Platform Studio & Inline Teacher Tier Matrix** | `S` | High | Collapses legacy `15.2` + `15.7` into auto-saving tier roster with dynamic chapters & plain copy. |
| `B3-M1` | **Moonshot: 1-Click Shuffled Set A / B / C Paper Factory** | `L` | Pitch-Winner | Deterministic shuffled question & MCQ option order + 1-page Master Answer Key matrix (zero biometrics/AI). |
| `B3-M2` | **Moonshot: "Mistake-to-Mastery" Closed-Loop Flywheel** | `L` | Pitch-Winner | Chapter-tagged red-pen stamp -> 3 fresh practice Qs from bank -> calm parent PTM summary (zero cloud AI). |

*Recommended top 2 to build first:* **`B3-1` (Auto-Summing Red-Pen Stamps)** and **`B3-2` (1-Click Exam Blueprint Generator)** — added to `IDEAS_LEDGER.md` under **Proposed (Pending User Pick)**.
