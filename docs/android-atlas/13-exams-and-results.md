# Domain 13 — Exams & Results

> **Module Scope:** End-to-end examination lifecycle across `MainActivity` `E & R` quick summaries, the dedicated 6-tab `ExamSectionActivity` ("Exam Center"), Main Exams vs Unit/Subject Exams vs Student Self-Organized Practice Exams, student & class-wide result registers, and Guest public exam results. (Question Bank & Paper Builder are detailed in Domain 14; Answer Sheet Canvas Editor & Exam Coach in Domain 15.)
> **Legacy Brand Note:** Retire `Aayaa` -> **Aya**.

---

## Domain Role Permissions Matrix (11 Roles + Staff/Teacher/Guardian Tiers)

| Role / Tier | Entry Point & Tab Index | View Exams & Results | Create / Edit / Notify Exams | Enter Marks / Publish Results |
|---|---|---|---|---|
| **JuniorKids** | `MainKidsActivity` | None | None | None |
| **Student** (`Student`/`MaleStudent`/`FemaleStudent`/`Sr`) | `MainActivity` Tab 3 (`E & R` -> `EandRStudentFragment`); `ExamSectionActivity` (6 tabs: `EXAMS`, `MAIN EXAM RESULTS`, `EXAM RESULTS`, `EXAM COACH`, `PRACTICE EXAMS`, `PRACTICE RESULTS`) | View live/past exams, main/subject/practice results, Exam Coach tips | Create/edit/join/leave **Practice Exams** (`CreateEditViewExamPractice`); upload answer sheets (`ExamPracticeListOfStudentAnswersActivity`) | Cannot edit official marks or main/unit exams |
| **TeacherTypeA** (`IS_CLASS_TEACHER=true`) | `MainActivity` Tab 5 (`E & R` -> `EandRTeacherPrincipalFragment`); `ExamSectionActivity` (6 tabs: `MAIN EXAMS`, `EXAMS`, `EXAM COACH`, `MAIN EXAM RESULTS`, `EXAM RESULTS`, `QUESTION BANK`) | View all class main exams, unit exams, results | Create/edit/delete unit exams (`CreateEditViewExamActivity`), manage question bank/papers | Grade unit exam marks & comments (`CreateEditViewExamResultStudentActivity`), add **Class Teacher overall remark** (`CreateEditViewMainExamResultStudentActivity`), publish/notify results (`notifyResult`), review practice answers |
| **TeacherTypeB** (`IS_CLASS_TEACHER=false`) | `MainActivity` Tab 4 (`E & R`); `ExamSectionActivity` (same tabs, without class-teacher main-exam remarks) | View own subject exams & results | Create/edit/delete own subject unit exams | Grade own subject exam marks; cannot publish main-exam class-teacher remarks |
| **GuardianTypeA** | `MainActivity` Tab 3 (`E & R`); `ExamSectionActivity` (Student tabs read-only) | Read-only ward exam schedule & results (`Exam Coach` tips visible) | None | None |
| **GuardianTypeB** | `MainActivity` Tab 2 (`E & R`); `ExamSectionActivity` (Student tabs read-only) | Read-only ward exams & results | None | None |
| **GuardianTypeC** | *Unwired in `MainActivity` switch* | Intended read-only | None | None |
| **StaffTypeA / B / C / D** | Staff `ExamSectionActivity` access if granted; generally excluded from classroom `E & R` | Limited to admin-delegated ops | None unless Staff role mapped | None |
| **Principal** | `MainActivity` -> `ExamSectionActivity` / `EvaluateDetailsActivity` | Full visibility of Main Exams, Unit Exams, and Results across divisions | Approve/inspect (`CreateEditViewExamMainActivity` / `ExamActivity` mostly view) | Inspect/notify results |
| **SchoolAdmin** | Drawer `exam_section` -> `ExamSectionActivity` (all 6 admin tabs) | Full visibility across school divisions | Create/edit/delete **Main Exams** (`CreateEditViewExamMainActivity`) + unit exams; notify class teachers (`notifyClassTeacherMainExam`) & parents (`notifyMainExam`) | Trigger result notifications (`notifyResult`) & inspect marks |
| **Trustee** | Drawer `exam_section` -> `ExamSectionActivity` | Executive read-only access to Main Exams, Unit Exams, Results | None (view-only) | None |
| **ExStudent** (`ExStudentMale`/`Female`) | Excluded from `ExamSectionActivity` | Alumni historical transcripts via profile if available | None | None |
| **Guest** | `GuestResultActivity` (`manifest=true`, public school preview) | View public school results (broken NPE stub in legacy app) | None | None |
| **Main** | Drawer `exam_section` -> `ExamSectionActivity` | Cross-school admin inspection | Super-admin oversight | Oversight |

---

## Main Shell Summary Fragments (`MainActivity`)

### Screen 13.1 — `EandRStudentFragment`
- **Screen ID:** `13.1` | **FQCN:** `in.thinktek.aayaa.ui.fragment.home.EandRStudentFragment`
- **Capture Status:** `captured` (after `server.ts` crash-safe `e_and_r["1"] = []`)
- **Screenshot:** `../../marketing/screenshots/android-atlas/13-exams-and-results/e-and-r-student-fragment.png`
- **Purpose:** Quick `E & R` tab inside `MainActivity` for `Student` (Tab 3) and `GuardianTypeA/B`, showing upcoming exams and recent results without opening `ExamSectionActivity`.
- **Legacy Bug Found:** `EandRUpcomingExamsStudentExpandableHeaderItem.java:104` and `EandRUpcomingMainExamsStudentExpandableHeaderItem.java:104` both return `R.layout.recycler_header_item` without overriding `getItemViewType()`, causing a `ClassCastException` in `FlexibleAdapter` whenever upcoming main exams (`e_and_r["1"]`) are non-empty.
- **API & Tables:** `POST /api/student/examsAndResultsStudent` -> `EandRStudentMainObjectModel` (`e_and_r`: `"1"` `List<ExamMainStudentModel>`, `"2"` `List<ExamStudentModel>`, `"3"` `List<ResultsExamStudentModel>`, `"4"` `List<ResultsExamStudentModel>`). Tables: `exam`, `exam_main`, `exam_results`, `exam_main_results`, `prime_students`.

### Screen 13.2 — `EandRTeacherPrincipalFragment`
- **Screen ID:** `13.2` | **FQCN:** `in.thinktek.aayaa.ui.fragment.home.EandRTeacherPrincipalFragment`
- **Capture Status:** `captured` (after `server.ts` crash-safe `e_and_r["1"] = []`)
- **Screenshot:** `../../marketing/screenshots/android-atlas/13-exams-and-results/e-and-r-teacher-principal-fragment.png`
- **Purpose:** Quick `E & R` tab inside `MainActivity` for `TeacherTypeA/B` (Tab 5/4) and `Principal`. Lists `UPCOMING EXAMS` with `LIVE !` / `"Exam ended on ..."` indicators, passing/max marks, duration, `Paper set - Yes`, `Created by - School`, `Division - Grade 10 - A`.
- **Legacy Bug Found:** `DatabaseEandRTeacherPrincipalService.java:723,731` initializes the wrong header field (`examSectionExamsExpandableHeaderItem` instead of `examSectionMainExamsExpandableHeaderItem`) inside `case 1` (`Upcoming main exams`), throwing `NullPointerException` whenever `e_and_r["1"]` is non-empty.
- **API & Tables:** `POST /api/exams/examsAndResults` -> `EandRTeacherPrincipalMainObjectModel` (`e_and_r`: `"1"` `ExamSectionMainExamsModel[]`, `"2"` `ExamSectionExamsModel[]`, `"3"` `ExamSectionMainExamResultsModel[]`, `"4"` `ExamSectionResultsModel[]`).

---

## `ExamSectionActivity` ("Exam Center") — Student ViewPager Tabs

- **Host Activity:** `in.thinktek.aayaa.ui.activity.viewpager.ExamSectionActivity` (`ViewPagerExamSectionAdapter`, `menu_assign_frag` Search + Drawer).

| ID | Tab & Fragment FQCN | Screenshot (`marketing/screenshots/android-atlas/13-exams-and-results/`) | Endpoint & Model |
|---|---|---|---|
| **13.3** | Tab 0 `EXAMS` (`ExamsStudentFragment`) | `exams-student-fragment.png` (`captured`) | `POST /api/exams/listOfMyExams` -> `ExamsStudentMainObjectModel` |
| **13.4** | Tab 1 `MAIN EXAM RESULTS` (`ResultsMainStudentFragment`) | `results-main-student-fragment.png` (`captured`) | `POST /api/result/listOfMainExamResults` -> `ResultsStudentObjectModel` |
| **13.5** | Tab 2 `EXAM RESULTS` (`ResultsStudentFragment`) | `results-student-fragment.png` (`captured`) | `POST /api/result/listOfResults` -> `ResultsStudentObjectModel` |
| **13.6** | Tab 3 `EXAM COACH` (`ExamSectionExamCoachNotificationsFragment`) | `exam-section-exam-coach-notifications-fragment.png` (`captured`) | `POST /api/examCoach/listOfNotificationsExamCoach` -> `ExamSectionExamCoachNotificationsObjectModel` *(Full spec in Domain 15)* |
| **13.7** | Tab 4 `PRACTICE EXAMS` (`ExamPracticeStudentFragment`) | `exam-practice-student-fragment.png` (`captured`) | `POST /api/exams/listOfAvailablePracticeExams` -> `PracticeExamsObjectModel` |
| **13.8** | Tab 5 `PRACTICE RESULTS` (`ResultsPracticeStudentFragment`) | `results-practice-student-fragment.png` (`captured`) | `POST /api/result/listOfPracticeResults` -> `ResultsStudentObjectModel` |

- **UI Anatomy Highlights (Student Tabs):**
  - `ExamsStudentFragment`: Sticky sections `LIVE EXAMS`, `LIVE MAIN EXAMS`, `PAST MAIN EXAMS`; card displays Subject avatar (`MTH`), `LIVE !`, Exam date, `From`/`To`, `Passing marks : 40  Max marks : 100`, `Num of students ... Duration - 12`, `Paper set - Yes`, `Part of Main Exam`.
  - `ResultsMainStudentFragment` & `ResultsStudentFragment` & `ResultsPracticeStudentFragment`: Card displays `FINAL` sticky header, `Overall %` circle (`88.5`) and `Rank` circle (`12`), Teacher's comment, and a **4-ring concentric `FitChart`** (`Highest - 88.5 %` green, `Average - 88.5 %` amber, `Student - 88.5 %` blue, `Lowest - 88.5 %` coral). **Visual defect:** `"Passing %  88 %"` text directly collides under `"Overall %"` above the left circle!
  - `ExamPracticeStudentFragment`: Lists `MY LIVE EXAMS` & public practice exams (`Created by`, `Number of chapters`, `Private/Public`, `Max/Passing marks`, `Join` / tap to `CreateEditViewExamPractice`), plus FABs to create a new practice exam (`CreateEditViewExamPractice`) or open `ExamPracticeListOfMyExamsActivity`.

---

## `ExamSectionActivity` ("Exam Center") — Teacher / SchoolAdmin / Principal / Trustee Tabs

| ID | Tab & Fragment FQCN | Screenshot (`marketing/screenshots/android-atlas/13-exams-and-results/`) | Endpoint & Model |
|---|---|---|---|
| **13.9** | Tab 0 `MAIN EXAMS` (`ExamSectionMainExamsFragment`) | `exam-section-main-exams-fragment.png` (`captured`) | `POST /api/exams/listOfMainExams` -> `ExamSectionMainExamsObjectModel` |
| **13.10** | Tab 1 `EXAMS` (`ExamSectionExamsFragment`) | `exam-section-exams-fragment.png` (`captured`) | `POST /api/exams/listOfExams` -> `ExamSectionExamsObjectModel` |
| **13.11** | Tab 2 `EXAM COACH` (`ExamSectionExamCoachNotificationsFragment`) | *(Shared with `13.6` — see Domain 15)* | `POST /api/examCoach/listOfNotificationsExamCoach` |
| **13.12** | Tab 3 `MAIN EXAM RESULTS` (`ExamSectionMainExamResultsFragment`) | `exam-section-main-exam-results-fragment.png` (`captured`) | `POST /api/result/listOfMainExamResults` -> `ExamSectionMainExamResultsObjectModel` |
| **13.13** | Tab 4 `EXAM RESULTS` (`ExamSectionResultsFragment`) | `exam-section-results-fragment.png` (`captured`) | `POST /api/result/listOfResults` -> `ExamSectionResultsObjectModel` |
| **13.14** | Tab 5 `QUESTION BANK` (`LessonPlanQuestionBankSubjectsFragment`) | `lesson-plan-question-bank-subjects-fragment.png` (`captured`) | `POST /api/library/listOfSubjectsLibrary` -> `LibrarySubjectsObjectModel` *(Leads to Domain 14 `QuestionBankListActivity`)* |

- **FAB & Menu Actions:** `ExamSectionActivity` swaps FAB visibility by role & tab: `SchoolAdmin` sees `+` on `MAIN EXAMS` (`CreateEditViewExamMainActivity`) and `EXAMS` (`CreateEditViewExamActivity`); `Teacher` sees `+` on `EXAMS` and `EXAM COACH` (`CreateEditViewExamCoachNotificationActivity`); `Principal`/`Trustee` see read-only lists.
- **Tap Actions:** Main Exam card -> `ExamMainListOfExamsActivity`; Unit Exam card -> `CreateEditViewExamActivity` (`type="view"`); Main Result card -> `ExamMainResultListOfStudentsActivity`; Unit Result card -> `ExamResultListOfStudentsActivity`; Question Bank subject -> `QuestionBankListActivity`.

---

## Exam & Result Drill-Down List Activities

### Screen 13.15 — `ExamMainListOfExamsActivity`
- **Screen ID:** `13.15` | **FQCN:** `in.thinktek.aayaa.ui.activity.list.examSection.ExamMainListOfExamsActivity`
- **Capture Status:** `captured` (`exam-main-list-of-exams.png`)
- **Purpose:** Lists all unit exams grouped under a single Main Exam (`exam_main_id`). `SchoolAdmin`/`Teacher` can create a child exam via `#fab_button_2` (`CreateEditViewExamActivity` with `main_exam_selected=true`), or go back via `#fab_button_1`.
- **API & Tables:** `POST /api/exams/listOfExams` (`exam_main_id`) -> `ExamSectionExamsObjectModel`. Tables: `exam_main_exam`, `exam`, `exam_main`.

### Screen 13.16 — `ExamResultListOfStudentsActivity`
- **Screen ID:** `13.16` | **FQCN:** `in.thinktek.aayaa.ui.activity.list.examSection.ExamResultListOfStudentsActivity`
- **Capture Status:** `captured` (`exam-result-list-of-students.png`)
- **Purpose:** Per-student marks register for a unit exam (`exam_id`). Shows class analytics header (`Highest`, `Average`, `Lowest`, `Passing`, `Max`), `UPLOADED`/`PENDING` sticky bands, student row (`RD`, roll `14`, rank `12`, `89 marks`, teacher comment flag).
- **Actions:** Tapping a student opens `CreateEditViewExamResultStudentActivity` (`exam_result_id`, `can_edit`). FAB `#fab_send` triggers `POST /api/result/notifyResult` (`id`, `type="exam"`) to alert parents/students.
- **API & Tables:** `POST /api/result/listOfStudentsResults` (`type="exam"`, `id=exam_id`) -> `ResultExamStudentsListMainObjectModel` (`results`: `"0"` `List<ResultExamStudentsListModel>`, header fields `"1".."b"`). Tables: `exam_results`, `exam`, `prime_students`.

### Screen 13.17 — `ExamMainResultListOfStudentsActivity`
- **Screen ID:** `13.17` | **FQCN:** `in.thinktek.aayaa.ui.activity.list.examSection.ExamMainResultListOfStudentsActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/13-exams-and-results/exam-main-result-list-of-students.png`
- **Purpose & UI Anatomy:** Aggregate Main Exam student standings (`exam_main_id`) grouped under `UPLOADED` / `PENDING`, showing student avatar (`RD`, roll `14`), rank (`12`), overall `88.5 %`, `"Result is final - Yes"`, `"Class Teacher has commented - Yes"`, `"Result - Rohan has PASSED"`, 5-ring concentric `FitChart` (`Highest`, `Average`, `Student`, `Expected`, `Lowest`), performance commentary, and notify/send FABs (`result/notifyResult` `type="main"`). Tapping a student opens `CreateEditViewMainExamResultStudentActivity`.
- **API & Tables:** `POST /api/result/listOfStudentsResults` (`type="main"`, `id=exam_main_id`) -> `ResultMainExamStudentsListMainObjectModel`. Tables: `exam_main_results`, `exam_results`, `exam_main`.

### Screen 13.18 — `ExamPracticeListOfChaptersActivity`
- **Screen ID:** `13.18` | **FQCN:** `in.thinktek.aayaa.ui.activity.list.examSection.ExamPracticeListOfChaptersActivity`
- **Capture Status:** `captured` (`exam-practice-list-of-chapters.png`)
- **Purpose:** Allows a student creating/editing a Practice Exam (`exam_practice_id`) to add chapters (`addChapterPracticeExam`), remove chapters (`REMOVE` button -> `removeChapterPracticeExam`), and lock chapter scope (`chaptersFinalisedForPracticeExam`) before question paper generation.
- **API & Tables:** `listOfChaptersPracticeExam`, `addChapterPracticeExam`, `removeChapterPracticeExam`, `chaptersFinalisedForPracticeExam` -> `ChaptersObjectModel` / `ResponseObjectModel`. Tables: `exam_practice_chapters`, `exam_practice`, `chapters`.

### Screen 13.19 — `ExamPracticeListOfMyExamsActivity`
- **Screen ID:** `13.19` | **FQCN:** `in.thinktek.aayaa.ui.activity.list.examSection.ExamPracticeListOfMyExamsActivity`
- **Capture Status:** `captured` (`exam-practice-list-of-my-exams.png`)
- **Purpose:** Student's personal list of created or joined Practice Exams (`MY LIVE EXAMS`, `PAST`), launching `CreateEditViewExamPractice`.
- **API & Tables:** `POST /api/exams/listOfMyCreatedPracticeExams` -> `PracticeExamsObjectModel`. Table: `exam_practice`.

### Screen 13.20 — `ExamPracticeListOfStudentAnswersActivity`
- **Screen ID:** `13.20` | **FQCN:** `in.thinktek.aayaa.ui.activity.list.examSection.ExamPracticeListOfStudentAnswersActivity`
- **Capture Status:** `captured` (`exam-practice-list-of-student-answers.png`)
- **Purpose:** Lists uploaded answer sheet images (`CLOSED !` / `LIVE`, `Marks - 84` per page) for a student's practice exam (`exam_practice_result_id`). Students upload pages (`addStudentAnswerImagePracticeExam`) or delete (`removeStudentAnswerImagePracticeExam`); teachers tap any page to open the red-pen canvas annotator `AnswerImageEditorActivity` (Domain 15).
- **API & Tables:** `listOfStudentResultImagesPracticeExam`, `addStudentAnswerImagePracticeExam`, `removeStudentAnswerImagePracticeExam` -> `ExamPracticeListOfStudentAnswersMainObjectModel`. Table: `exam_practice_student_submission_images`.

### Screen 13.21 — `ExamPracticeResultListOfStudentsActivity`
- **Screen ID:** `13.21` | **FQCN:** `in.thinktek.aayaa.ui.activity.list.examSection.ExamPracticeResultListOfStudentsActivity`
- **Capture Status:** `requires_extras` / **Legacy App Crash Bug (`NullPointerException`)**
- **Screenshot:** *Blocked by deterministic legacy bug: `ExamPracticeResultListOfStudentsActivity.java:228` calls `findViewById(R.id.root_layout)` and `.setBackgroundColor()`, but `activity_exam_practice_student_results_list.xml:5` declares `android:id="@+id/root_layout_take_attendance_student_list_activity"` (`NPE` on every launch).*
- **Purpose:** Teacher/creator view of all student participants and scores for a practice exam (`exam_practice_id`), navigating to `CreateEditViewExamPracticeResultStudentActivity`.
- **API & Tables:** `POST /api/exams/listOfStudentsPracticeExam` -> `ExamPracticeResultListOfStudentsMainObjectModel`. Tables: `exam_practice_results`, `exam_practice`.

---

## Create / Edit / View Forms (`createEditView/examSection/`)

### Screen 13.22 — `CreateEditViewExamActivity`
- **Screen ID:** `13.22` | **FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.examSection.exam.CreateEditViewExamActivity`
- **Capture Status:** `captured` (`create-edit-view-exam.png`)
- **UI Anatomy & Validation (`activity_create_edit_view_exam.xml`):**
  - Image toggle (`Exam has image`), Title (`max=150`, required), Abbreviation (`max=3`, required), Description (multiline), Passing & Max scores (`passing <= max`, > 0), Date + From/Till Time pickers, `is_public`, `use_outside_questions`, `is_main_exam` + Main Exam picker, `award_achievements` (`first_points`, `second_points`, `third_points`), Question Paper PDF upload/builder (`#fab_question_paper_generate` -> `QuestionPaperGenerateActivity`), Solution Paper PDF upload, `#fab_exam_coach` (`ExamCoachExamListOfNotificationsActivity`), `#fab_notify` (`"Exam notification"` confirmation -> `exams/notifyExam`), `#fab_edit`, `#fab_send`.
- **API & Tables:** `getIndividualExam`, `createUpdateExam`, `notifyExam` -> `IndividualExamObjectModel`, `ResponseObjectModel`. Tables: `exam`, `exam_main_exam`, `subjects`, `school_divisions`.

### Screen 13.23 — `CreateEditViewExamMainActivity`
- **Screen ID:** `13.23` | **FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.examSection.exam.CreateEditViewExamMainActivity`
- **Capture Status:** `captured` (`create-edit-view-exam-main.png`)
- **UI Anatomy & Validation (`activity_create_edit_view_exam_main.xml`):**
  - Main exam image toggle, Title (`max=150`), Abbreviation (`max=3`), Description, Passing Percentage (`0..100`), Division selector, `is_public`, `award_achievements` (`first/second/third_points`).
  - **5 FABs:** `#fab_exams_list` -> `ExamMainListOfExamsActivity`, `#fab_notify_class_teacher` (`"Main exam notification"` -> `notifyClassTeacherMainExam`), `#fab_notify` (`notifyMainExam`), `#fab_edit`, `#fab_send` (`createUpdateMainExam`).
- **API & Tables:** `getIndividualMainExam`, `createUpdateMainExam`, `notifyClassTeacherMainExam`, `notifyMainExam` -> `IndividualMainExamObjectModel`. Table: `exam_main`.

### Screen 13.24 — `CreateEditViewExamPractice`
- **Screen ID:** `13.24` | **FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.examSection.exam.CreateEditViewExamPractice`
- **Capture Status:** `captured` (`create-edit-view-exam-practice.png`)
- **UI Anatomy & Validation (`activity_create_edit_view_exam_practice.xml`):**
  - `"Exam is private (Other students will not be able to join)"` (`is_private`), `"All chapters of the subject are included in the exam"` (`all_chapters`), Subject picker, `max_marks` / `passing_marks` (`passing <= max`), Exam date + Start/End time.
  - **8 FABs (!):** `#fab_edit`, `#fab_send` (create/join/leave), `#fab_list_of_students` -> `ExamPracticeListOfStudents`, `#fab_list_of_chapters` -> `ExamPracticeListOfChaptersActivity`, `#fab_leave` (`leavePracticeExam`), `#fab_question_paper` -> `ExamPracticeQuestionSolutionPaperActivity`, `#fab_solution_paper`, `#fab_my_answer_paper` -> `ExamPracticeListOfStudentAnswersActivity`.
- **API & Tables:** `getIndividualPracticeExam`, `createPracticeExam`, `joinPracticeExam`, `leavePracticeExam`. Tables: `exam_practice`, `exam_practice_chapters`, `exam_practice_results`.

### Screen 13.25 — `CreateEditViewExamResultStudentActivity`
- **Screen ID:** `13.25` | **FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.examSection.result.CreateEditViewExamResultStudentActivity`
- **Capture Status:** `captured` (`create-edit-view-exam-result-student.png`)
- **UI Anatomy & Validation (`activity_create_edit_exam_results_student.xml`):**
  - Student header (`Rohan Deshmukh`, `RD`, roll `14`, `"Rank - 12"`), `#text_input_layout_marks` (`obtained_score <= maxMarks`), `#text_input_layout_comment_title` + `#text_input_layout_comment_description` (`teacher_has_commented`), student answer paper link upload, `#fab_edit`, `#fab_send` (`result/editExamResult`).
- **API & Tables:** `getIndividualExamResult`, `editExamResult` -> `IndividualExamResultObjectModel`. Table: `exam_results`.

### Screen 13.26 — `CreateEditViewMainExamResultStudentActivity`
- **Screen ID:** `13.26` | **FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.examSection.result.CreateEditViewMainExamResultStudentActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/13-exams-and-results/create-edit-view-main-exam-result-student.png`
- **UI Anatomy & Validation (`activity_create_edit_main_exam_results_student.xml`):**
  - Student header (`RD`, roll `14`, `"Result is final - Yes"`, `"Class Teacher has commented - Yes"`), `"Overall - 88.5 %"`, `"Rank - 1"`, `"Main exam result - Rohan has PASSED"`, 6-ring concentric `FitChart` (`Highest`, `Average`, student score, `Expected`, `Passing`, `Lowest`), multi-subject breakdown grid below scroll fold (up to 7+ subjects with per-subject `NA`/pass/fail marks), `#text_input_layout_comment_title`, `#text_input_layout_comment_description`, `#fab_edit`, `#fab_send` (`result/teacherExamComment`).
- **API & Tables:** `getIndividualMainExamResult`, `teacherExamComment` -> `IndividualMainExamResultMainObjectModel`. Tables: `exam_main_results`, `exam_results`.

### Screen 13.27 — `CreateEditViewExamPracticeResultStudentActivity`
- **Screen ID:** `13.27` | **FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.examSection.result.CreateEditViewExamPracticeResultStudentActivity`
- **Capture Status:** `captured` (`create-edit-view-exam-practice-result-student.png`)
- **UI Anatomy & Validation (`activity_create_edit_exam_practice_results_student.xml`):**
  - Student name header (`Rank`, `Passing marks : 40`, `Maximum marks : 100`), read-only/calculated `Marks obtained`, `#text_input_layout_comment_title`, `#text_input_layout_comment_description`, `#fab_edit`, `#fab_send`.
- **API & Tables:** `getIndividualPracticeExamResult`, `teacherUploadResultPracticeExam` -> `IndividualExamPracticeResultObjectModel`. Table: `exam_practice_results`.

### Screen 13.28 — `GuestResultActivity`
- **Screen ID:** `13.28` | **FQCN:** `in.thinktek.aayaa.ui.activity.GuestResultActivity`
- **Capture Status:** `requires_extras` / **Legacy App Crash Bug (`NullPointerException`)**
- **Screenshot:** *Blocked by deterministic legacy bug: `GuestResultActivity.java:260` calls `frameLayoutOverall.setBackgroundColor(...)`, but `activity_guest_result.xml` lacks all `frameLayout*` views (`findViewById(R.id.frameLayoutOverall) == null` -> `NPE` on every launch).*
- **Purpose:** Legacy public school result showcase using `FitChart` rings and 8 subject slots (`guest_results*`). Replaced in production by `GuestSchoolResultsFragment`.

---

## Domain 13 Material 3 UX Modernization Notes
1. **FAB Proliferation (Critical):** `CreateEditViewExamMainActivity` (5 FABs), `CreateEditViewExamActivity` (5 FABs), and `CreateEditViewExamPractice` (8 FABs!) scatter floating icons around the screen perimeter without text labels. Replace with a clean `TopAppBar` action bar + `ModalBottomSheet` `"Exam Actions"` menu + single primary CTA button (`Save Exam` / `Start Exam`).
2. **Chart & Metric Collisions:** On `ResultsMainStudentFragment`, `"Passing %  88 %"` collides with `"Overall %"` directly beneath the card title; on `ExamsStudentFragment`, `"Num of students ..."` collides with `"Duration - 12"`. Switch to M3 `Row`/`Wrap` stat chips (`Score 88.5%`, `Pass 40%`, `Rank #12`) paired with an interactive `fl_chart` donut/bar comparison widget.
3. **Hard-Coded Positional Loops & Mismatched XML:** `CreateEditViewMainExamResultStudentActivity` assumes a fixed 7-subject layout (`get(0)..get(6)`) and crashes on mismatch; `ExamPracticeResultListOfStudentsActivity` and `GuestResultActivity` crash from stale copy-pasted layout XML IDs. Flutter Track B must use dynamic `ListView.builder` / `DataTable` over variable subject arrays.
4. **Navigation Fragmentation:** Teachers must jump across 4 nested Activities (`MainActivity` -> `ExamSectionActivity` -> `ExamMainListOfExamsActivity` -> `CreateEditViewExamActivity` -> `QuestionPaperGenerateActivity`). On Tablet/Web (`aya.shamik.app/app/`), adopt an Adaptive 2-pane Exam Master-Detail layout.
