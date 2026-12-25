# Domain 19 — Evaluations & Performance Reviews

> **Module Scope:** Holistic 360-degree school evaluation hub (`EvaluateActivity` directory -> `EvaluateDetailsActivity` Student 11-tab & Teacher/Employee 13-tab dashboards) covering subject exam percentiles & concentric distribution charts, student/teacher feedback ratings, attendance benchmarks, news article engagement, and monthly 10-metric employee performance appraisals (`EmployeePerformanceReviewMonthsFragment`, `EmployeePerformanceReviewsListActivity`, `CreateEditViewEmployeePerformanceReviewActivity`).
> **Legacy Brand Note:** Retire `Aayaa` -> **Aya**.

---

## Domain Role Permissions Matrix (11 Roles + Staff/Teacher/Guardian Tiers)

| Role / Tier | Entry Point & Navigation | View Student Evaluations | View Teacher / Staff Evaluations | Conduct / Submit Performance Reviews |
|---|---|---|---|---|
| **JuniorKids** | `MainKidsActivity` | None | None | None |
| **Student** (`Student`/`MaleStudent`/`FemaleStudent`/`Sr`) | Drawer `evaluate` -> `EvaluateDetailsActivity` (`type="student"`, self `select_id`) | View own Subject % vs Division/Aya charts, Attendance, Feedback, Assignments, News | None | Can update own target score (`UpdateViewStudentGoalActivity` via `GOALS`) |
| **TeacherTypeA** (`IS_CLASS_TEACHER=true`) | `MainActivity` -> `EvaluateDetailsActivity` (`type="teacher"`, self) or class roster -> `EvaluateDetailsActivity` (`type="student"`) | Inspect class students' subject, attendance, feedback, assignment & news metrics | View own teacher & employee attendance / monthly reviews (`isSubmitted` read-only) | Evaluate student tiers (`SetStudentSubjectEvaluation`); submit subordinate reviews if `has_supervisor` |
| **TeacherTypeB** (`IS_CLASS_TEACHER=false`) | `MainActivity` -> `EvaluateDetailsActivity` (`type="teacher"`, self) | Inspect own subject students (if routed from student list) | View own subject/feedback/attendance & monthly reviews | Submit subordinate reviews if assigned supervisor |
| **GuardianTypeA / B / C** | Drawer `evaluate` -> `EvaluateDetailsActivity` (`type="student"`, ward's `select_id`; `GuardianTypeC` unwired in `MainActivity`) | Read-only view of ward's subject % charts, attendance, feedback & assignments | None | None |
| **StaffTypeA / B / C** | `MainActivity` -> self `EvaluateDetailsActivity` / `AttendanceEmployee` | None | View own attendance & received monthly appraisals | Supervisor reviews only if assigned |
| **StaffTypeD** (HR / Operations) | `MainActivity` Tab 6 (`PERFORMANCE EVALUATION`) -> `EmployeePerformanceReviewMonthsFragment` | Optional via `EvaluateActivity` | View all monthly employee review cycles & employee metrics | Trigger/submit employee reviews via `EmployeePerformanceReviewsListActivity` |
| **Principal** | Drawer `evaluate` -> `EvaluateActivity` -> `EvaluateDetailsActivity` | Full visibility across all students | Full visibility across all teachers & staff | Conduct & submit employee performance appraisals (`10` rubric metrics) |
| **SchoolAdmin** | Drawer `evaluate` -> `EvaluateActivity` -> `EvaluateDetailsActivity` | Full visibility across all students | Full visibility across all teachers & staff | Conduct, submit & audit all employee monthly performance appraisals |
| **Trustee** | Executive dashboard / `EvaluateActivity` (if granted) | Executive school-wide oversight | Executive teacher/staff performance oversight | View-only |
| **ExStudent** / **Guest** / **Main** | `Main` audit only; `ExStudent`/`Guest` excluded | None | None | None |

---

## Screen 19.1 — `EvaluateActivity` (Directory Host)

- **Screen ID:** `19.1` | **FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.EvaluateActivity` (`ViewPagerEvaluateAdapter`)
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/19-evaluations-and-performance/evaluate-activity-students.png`
- **Purpose & UI Anatomy:** Multi-tab role directory (`STUDENT`, `TEACHER`, `STAFF`, `PRINCIPAL`) reached from Drawer -> `Evaluate` for `SchoolAdmin`/`Principal`. Sticky division bands (`GRADE 10 - A`, `GRADE 10 - B`), dual-badge avatar (`RD`, roll `14`, division pill), `"Class - Grade 10"`, `"Division - A"`, bookmark FAB. Tapping any person launches `EvaluateDetailsActivity` (`type="student" | "teacher" | "staff"`, `select_id`).
- **Legacy API Contract & MySQL Tables:** `student/listOfPrimeStudents` (`SchoolUsersStudentsMainObjectModel` `$.school_students.{students,headers}`), `teacher/listOfTeachers` (`SchoolUsersTeachersObjectModel`), `employee/listOfEmployees`. Tables: `prime_students`, `teachers`, `employees`, `evaluate_student`.

---

## `EvaluateDetailsActivity` — Student 11-Tab View (`type="student"`)

- **Host Activity:** `in.thinktek.aayaa.ui.activity.viewpager.EvaluateDetailsActivity` (`ViewPagerEvaluateDetailsAdapter`, toolbar `"Evaluating performance of <Student Name>"`, `menu_assign_frag`).
- *Cross-linked tabs documented in earlier shards:* `ResultsMainStudentFragment` (13.4), `ResultsStudentFragment` (13.5), `AssignmentsReceiveFragment` (11.2), `AchievementsMyFragment` (18.26).

| ID | Tab & Fragment FQCN | Capture Status / Screenshot (`19-evaluations-and-performance/`) | Endpoint, Params & Model / Defect Notes |
|---|---|---|---|
| **19.2** | Tab 2 `GOALS` (`StudentGoalsEvaluationFragment`) | `captured`: `student-goals-evaluation-fragment.png` | Calls `DatabaseStudentSubjectEvaluationService` (`POST /api/examCoach/studentSubjectsEvaluation`, `student_id`) -> `StudentSubjectEvaluationObjectModel`; displays `Goal` vs `Predicted` cards & division `FitChart`; tapping opens `UpdateViewStudentGoalActivity` (`student_goals` table). |
| **19.3** | Tab 3 `SUBJECT EVALUATIONS` (`StudentSubjectEvaluationFragment`) | `captured`: `student-subject-evaluation-fragment.png` | `POST /api/examCoach/studentSubjectsEvaluation` (`student_id`) -> `StudentSubjectEvaluationObjectModel` (`"0".."p"`). Displays `1 % Evaluation`, `Below average` badge, `Goal` vs `Predicted` counters, and concentric `FitChart` (`Across division` / `Class` / `Aya`). |
| **19.4** | Tab 4 `FEEDBACK` (`StudentFeedbackEvaluationFragment`) | `captured`: `student-feedback-evaluation-fragment.png` | `POST /api/feedback/evaluateFeedback` (`type="student"`, `select_id`) -> `StudentFeedbackEvaluationMainObjectModel`. Shows overall/subject Yes % vs division avg & doubt counts. |
| **19.5** | Tab 7 `ATTENDANCE` (`StudentAttendanceEvaluationFragment`) | `captured`: `student-attendance-evaluation-fragment.png` | `POST /api/attendance/evaluateStudentAttendance` (`student_id`) -> `AttendanceEvaluateStudentMainObjectModel`. Renders 4-ring concentric `FitChart` (`Rohan`, `Division`, `Class`, `School`), `"Total number of school days - 28"`, attended/absent totals, and per-subject teacher attendance cards. |
| **19.6** | Tab 10 `NEWS ARTICLES` (`StudentNewsArticlesFragment`) | `captured`: `student-news-articles-fragment.png` | `POST /api/news/listOfNewsArticles` -> `NewsViewObjectModel` (`news_articles`). Groups student-authored articles (`REVIEWED`, `PUBLISHED`), displaying headline, author `RD`, likes/comments. |

---

## `EvaluateDetailsActivity` — Teacher & Employee Tabs (`type="teacher"` / `"staff"`)

| ID | Tab & Fragment FQCN | Capture Status / Screenshot (`19-evaluations-and-performance/`) | Endpoint, Params & Model / Defect Notes |
|---|---|---|---|
| **19.7** | Tab 0 `SUBJECT EVALUATIONS` (`TeacherSubjectEvaluationFragment`) | `captured`: `teacher-subject-evaluation-fragment.png` | `POST /api/examCoach/teacherSubjectsEvaluation` (`teacher_id`) -> `TeacherSubjectEvaluationObjectModel` (`"1".."m"`). Displays `Mathematics / Across division (Grade 10 - A)` concentric tier distribution (`Exceptional`, `High`, `Above average`, `Average`) + `+` FAB. |
| **19.8** | Tab 1 `FEEDBACK` (`TeacherFeedbackEvaluationFragment`) | `captured`: `teacher-feedback-evaluation-fragment.png` | `POST /api/feedback/evaluateFeedback` (`type="teacher"`, `select_id`) -> `TeacherFeedbackEvaluationObjectModel` (`$.evaluate_feedback` array). Displays `evaluationTeacher`, `totalYesLectures`, `totalNumberOfActiveDoubts`, highest/average/lowest division comparisons (renders `"Could'nt find any feedback evaluations"` when empty). |
| **19.9** | Tab 4 `GOALS` (`TeacherGoalsEvaluationFragment`) | `captured`: `teacher-goals-evaluation-fragment.png` | Reuses `examCoach/teacherSubjectsEvaluation` (`teacher_id`) -> `TeacherSubjectEvaluationObjectModel`; displays cards grouped by `SUBJECT - GRADE / DIVISION` (`MATHEMATICS GRADE 10 - A`). |
| **19.10** | Tab 6 `ATTENDANCE EVALUATIONS` (`EmployeeAttendanceEvaluationFragment`) | `captured`: `employee-attendance-evaluation-fragment.png` | `POST /api/attendance/evaluateEmployeeAttendance` (`employee_user_account_id`, `employee_user_sub_account_type`) -> `AttendanceEvaluateEmployeeObjectModel` (`"1"` total days, `"2"` attended, `"3"` employee %, `"4"` school %). Dual concentric `FitChart` (`Employee - 88.5 %`, `School - 88.5 %`). |
| **19.11** | Tab 7 `PERFORMANCE EVALUATIONS` (`EmployeePerformanceReviewsFragment`) | `captured`: `employee-performance-reviews-fragment.png` | `POST /api/employee/listOfEmployeesPerformanceReviews` (`type="employee"`, `select_id`) -> `EmployeePerformanceReviewsObjectModel` (`reviews`: `"1".."w"`). |

---

## Monthly Employee Performance Reviews

### Screen 19.12 — `EmployeePerformanceReviewMonthsFragment`
- **Screen ID:** `19.12` | **FQCN:** `in.thinktek.aayaa.ui.fragment.evaluate.EmployeePerformanceReviewMonthsFragment`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/19-evaluations-and-performance/employee-performance-review-months-fragment.png`
- **Purpose & Navigation Path:** HR/Admin monthly performance cycle dashboard (`MainActivity` `StaffTypeD` Tab 6 `PERFORMANCE EVALUATION`, or `EvaluateActivity` Tab 2). Groups cycles into `PENDING` and `COMPLETED`.
- **UI Anatomy:** Left teal circular month badge (`Dec / em`, `Nov / em`, `Oct / ober`, `Sept / emb` — text wraps mid-word!), Review title (`December 2026 / Mathematics Employee #1`), `"Total reviews - 28"`, red pending counter pill (`Pending reviews - 28`), yellow `(i)` pending icon vs green checkmark (`COMPLETED`). Tapping opens `EmployeePerformanceReviewsListActivity`.
- **Legacy API Contract & MySQL Tables:** `POST /api/employee/listOfMonthlyPerformanceReviews` -> `EmployeePerformanceReviewsMonthsObjectModel` (`reviews`: `"1".."6"`). Table: `employee_monthly_reviews`.

### Screen 19.13 — `EmployeePerformanceReviewsListActivity`
- **Screen ID:** `19.13` | **FQCN:** `in.thinktek.aayaa.ui.activity.list.EmployeePerformanceReviewsListActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/19-evaluations-and-performance/employee-performance-reviews-list-activity.png`
- **Purpose & Navigation Path:** Lists all employees scheduled for appraisal inside a given month (`employee_monthly_review_id`), grouped by `PENDING` and `COMPLETED`, showing employee avatar (`RD`), job title (`Senior Mathematics Teacher`), supervisor attribution, and score bars (`Attendance and Punctuality`, etc.). Tapping opens `CreateEditViewEmployeePerformanceReviewActivity`.
- **Legacy API Contract & MySQL Tables:** `POST /api/employee/listOfEmployeesPerformanceReviews` (`type="month"`, `select_id=employee_monthly_review_id`) -> `EmployeePerformanceReviewsObjectModel` (`"1".."w"`). Tables: `employee_performance_review`, `employee_monthly_reviews`, `employees`.

### Screen 19.14 — `CreateEditViewEmployeePerformanceReviewActivity`
- **Screen ID:** `19.14` | **FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewEmployeePerformanceReviewActivity`
- **Capture Status:** `requires_extras` / **Deterministic Legacy App Crash Bug (`NullPointerException`)**
- **Verified Legacy Crash Defect (`CreateEditViewEmployeePerformanceReviewActivity.java:409` vs `947`):**
  - Line 409 calls `ColorProvider.ColorPrimary(userSubAccountType)` **before** line 947 parses `userSubAccountType = getIntent().getStringExtra("userSubAccountType")`. Because `userSubAccountType` defaults to `null`, `ColorProvider` calls `.toLowerCase()` on `null`, throwing a deterministic `NullPointerException` on every Activity launch regardless of passed Intent extras.
- **UI Anatomy (Code & Layout Inspection — `activity_create_edit_view_employee_performance_review.xml`):**
  - Header: Employee avatar/name/job title, attendance summary (`"Attended X days out of a possible Y days. Attendance is Z %"`), and 10 interactive `RatingBar` criteria (disabled when `isSubmitted == 1`):
    1. `attendance_and_punctuality`
    2. `communication_skill`
    3. `appearance`
    4. `productivity`
    5. `work_quantity`
    6. `work_quality`
    7. `work_consistency`
    8. `knowledge_of_job`
    9. `attitude`
    10. `judgement`
  - Text fields: `#text_input_layout_title` (`review_title`) & `#text_input_layout_description` (`review_description`).
  - FABs: `#fab_edit`, `#fab_send` (`POST /api/employee/submitPerformanceReview`, progress dialog `"Submitting review"`).

---

## Domain 19 Material 3 UX Modernization Notes
1. **11-Tab Horizontal Overload (`EvaluateDetailsActivity`):** Swiping across 11–13 tabs causes ViewPager adjacent-tab prefetching (where a bug in tab 1/6 crashes tabs 2/7) and hides key KPIs offscreen. Replace with a **4-section Evaluation Overview** (`Academics`, `Attendance`, `Feedback & Doubts`, `Activities & Goals`) using an M3 `NavigationRail` on tablet/web and concise summary cards on phone.
2. **Chart & Label Bugs:** Fix `"Total number of days attended by  - 28"` (missing employee name) in `EmployeeAttendanceEvaluationFragment`, fix clipped circular month badges (`Dec / em` -> `DEC '26` calendar pill) in `EmployeePerformanceReviewMonthsFragment`, and replace `FitChart` static rings with interactive `fl_chart` multi-series charts + accessible data tables.
3. **Fix NPE Ordering & Harden Nullability:** Initialize Intent extras *before* UI theming in `EmployeePerformanceReview`, and use non-nullable Dart constructors with typed JSON decoders to prevent `BEGIN_OBJECT` vs `BEGIN_ARRAY` polymorphic route ambiguity (`feedback/evaluateFeedback`).
