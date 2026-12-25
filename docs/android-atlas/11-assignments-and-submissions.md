# Domain 11 — Assignments & Submissions

> **Module Scope:** Teacher-assigned homework/coursework publishing, student & guardian assignment feeds, 4-tab assignment workspace (question paper PDF, student upload, details, peer submissions), per-student submission grading/plagiarism review, and assignment creation/editing/notification.
> **Legacy Brand Note:** Retire all user-facing `Aayaa` strings in favor of **Aya** during Flutter Track B porting.

---

## Domain Role Permissions Matrix (11 Roles + Staff/Teacher/Guardian Tiers)

| Role / Tier | Entry Point & Tab Index | View / Submit | Create / Edit / Delete | Grade / Notify / Plagiarism |
|---|---|---|---|---|
| **JuniorKids** (`MaleStudentJr`/`FemaleStudentJr`) | `MainKidsActivity` (12-tile grid) | No dedicated assignment tile | None | None |
| **Student** (`Student`/`MaleStudent`/`FemaleStudent`/`Sr`) | `MainActivity` Tab 2 (`ASSIGNMENTS`) -> `AssignmentsReceiveFragment`; `AssignmentSubmissionActivity` | View own assignments, view question paper, submit online PDF/link via `AssignmentViewActivity` | None | None |
| **TeacherTypeA** (Class Teacher, `IS_CLASS_TEACHER=true`) | `MainActivity` Tab 4 (`ASSIGNMENTS`) -> `AssignmentsGiveFragment`; Drawer `assignment` | View created assignments & all class submissions | Create/edit/delete own assignments (`CreateEditViewAssignmentActivity`); add/remove students (`AssignmentListOfStudentsActivity`) | Grade marks, toggle resubmission, comment, check plagiarism, send assignment notification |
| **TeacherTypeB** (Subject Teacher, `IS_CLASS_TEACHER=false`) | `MainActivity` Tab 3 (`ASSIGNMENTS`) -> `AssignmentsGiveFragment` | View subject assignments & submissions | Create/edit/delete own subject assignments | Grade, comment, check plagiarism, notify class |
| **GuardianTypeA** | `MainActivity` Tab 2 (`ASSIGNMENTS`) -> `AssignmentsReceiveFragment`; Drawer `desk`/`exam_center` | Read-only view of ward's assignments & grades | None | None |
| **GuardianTypeB** | `MainActivity` Tab 1 (`ASSIGNMENTS`) -> `AssignmentsReceiveFragment` | Read-only view of ward's assignments & grades | None | None |
| **GuardianTypeC** | *Unwired in `MainActivity` switch* (falls through to default Student-like tab map despite `nav_menu_guardian_type_c_drawer.xml` having `assignment`) | Intended read-only ward view | None | None |
| **StaffTypeA / B / C / D** | No assignment tab in `MainActivity` (drawer uses internal task `assign`) | Not applicable | None | None |
| **Principal** | `EvaluateActivity` -> `EvaluateDetailsActivity` (`type="student"`, Tab 8 `ASSIGNMENTS`) | Inspect any student's assignment record (`AssignmentsReceiveFragment`) | View-only in `AssignmentListOfStudentsActivity` / `AssignmentViewActivity` (`can_edit=0`) | None |
| **SchoolAdmin** | `EvaluateActivity` -> `EvaluateDetailsActivity` (`type="student"`, Tab 8 `ASSIGNMENTS`) | Inspect student assignment compliance | View-only | None |
| **Trustee** | No direct assignment tab in `MainActivity` | Optional executive oversight via `Evaluate` | None | None |
| **ExStudent** (`ExStudentMale`/`Female`) | Excluded from assignment tabs | None | None | None |
| **Guest** | Excluded | None | None | None |
| **Main** (Super Admin) | Excluded from classroom assignments | None | None | None |

---

## Screen 11.1 — `AssignmentsGiveFragment`

- **Screen ID:** `11.1`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.desk.assignment.AssignmentsGiveFragment`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/11-assignments-and-submissions/assignments-give-fragment.png`
- **Purpose & Navigation Path:** Primary teacher assignment management feed listing assignments created by the logged-in teacher, grouped by lifecycle status (`PENDING`, `ASSIGNED`, `CHECKED`). Reached via `MainActivity` Tab 4 (`TeacherTypeA`) or Tab 3 (`TeacherTypeB`), or Drawer -> `Assignments`.
- **Role Permissions:** `TeacherTypeA` and `TeacherTypeB` create/manage assignments; all other roles do not render `AssignmentsGiveFragment` in `MainActivity`.
- **UI Anatomy:**
  - **Toolbar & Menu:** Hosted inside `MainActivity` (`menu_assign_frag`: Search filter by title/subject/division; Drawer toggle).
  - **Section Headers (`FlexibleAdapter`):** Sticky purple bands `PENDING`, `ASSIGNED`, `CHECKED`.
  - **List Card Fields:** Left dual-badge avatar (school/class circular badge `SPS` + overlapping subject badge `MT`/`SCI`/`EN`), Assignment title, Subject title, Division name, `"Has online submission - Yes/No"`, `"Assigned on - <timestamp>"`, right-aligned expiry label (`"Expired - <date>"` or `"Expires on - <date>"`), and two pill counters: green `"Checked - N"` and red `"Unchecked - M"`.
  - **FAB:** Bottom-right pink `+` FAB opens `CreateEditViewAssignmentActivity` (`type="create"`).
  - **Tap Action:** Tapping a card opens `AssignmentListOfStudentsActivity` (`assignment_id`) or `CreateEditViewAssignmentActivity` (`type="view"`).
  - **Empty State:** Centered `text_view_instruct` / `image_view_instruct` when no assignments exist.
- **Legacy API Contract & MySQL Tables:**
  - **Endpoint:** `POST /api/assignment/listOfAssignments`
  - **Request Params:** `user_id`, `user_prime_id`, `user_account_id`, `user_sub_account_type`, `public_api_token`, `is_prime`, `is_compressed`, `school_id`, `type` (`"give"`/`""`), `select_id` (`0`).
  - **Response Model:** `AssignmentGiveObjectModel` (`assignments`: `List<AssignmentGiveModel>`) -> `@SerializedName` `"1"` `int assignmentId`, `"2"` `int subjectHasImage`, `"3"` `String subjectImageLink`, `"4"` `String subjectAbb`, `"5"` `String subjectTitle`, `"6"` `String assignmentTitle`, `"7"` `String assignmentStartDate`, `"8"` `String assignmentExpiryDate`, `"9"` `int assignmentHasStudentOnlineSubmission`, `"a"` `String schoolDivName`, `"b"` `String schoolDivAbb`, `"c"` `int schoolDivHasImage`, `"d"` `String schoolDivImageLink`, `"e"` `int assignmentTotalNumberOfStudents`, `"f"` `int assignmentCheckNumberOfStudents`, `"g"` `int type`.
  - **MySQL Tables (`00_baseline_structure.sql`):** `assignments`, `assignment_results`, `subjects`, `school_divisions`, `teachers`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* Narrow right-edge `"Expired - 2027-01-15 ..."` text wraps awkwardly into 3 lines and collides with the bottom-right `+` FAB; `Checked - N` / `Unchecked - M` pills duplicate raw arithmetic instead of a progress bar.
  - *M3 Target:* Replace dual stacked badges with a single Subject badge + Division `AssistChip`; display `"4/28 checked"` via `LinearProgressIndicator`; elevate `"New Assignment"` to an `ExtendedFloatingActionButton` that shrinks on scroll; in Flutter Web/Tablet use a 2-pane split (Assignment list left, Student submissions right).

---

## Screen 11.2 — `AssignmentsReceiveFragment`

- **Screen ID:** `11.2`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.desk.assignment.AssignmentsReceiveFragment`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/11-assignments-and-submissions/assignments-receive-fragment.png`
- **Purpose & Navigation Path:** Student and guardian assignment inbox (also embedded in `EvaluateDetailsActivity` `type="student"` Tab 8 `ASSIGNMENTS` for teachers/admins/principals inspecting a student). Lists upcoming, submitted, pending, and graded assignments.
- **Role Permissions:** `Student` (all tiers) views and submits; `GuardianTypeA/B/C` views ward's assignments; `Teacher`/`Principal`/`SchoolAdmin` views per-student assignments inside `EvaluateDetailsActivity`.
- **UI Anatomy:**
  - **Section Headers:** Sticky section bands (`PENDING`, `SUBMITTED`, `CHECKED`, `RESUBMIT`).
  - **List Card Fields:** Subject avatar (`MTH`, `SCI`), assignment title (`Mathematics Assignment #1`), due/expiry timestamp, grade/status banner (`"Grade: 92 / 100"` or `"Submission Pending"`), online submission flag, and teacher comment preview.
  - **Tap Action:** Opens `AssignmentSubmissionActivity` serializing `AssignmentReceiveModel` in intent extra `"class"` (`Gson.toJson(model)`).
  - **Empty State:** Instruct icon & text when list is empty.
- **Legacy API Contract & MySQL Tables:**
  - **Endpoint:** `POST /api/assignment/listOfAssignments`
  - **Request Params:** `user_id`, `user_prime_id`, `user_account_id`, `user_sub_account_type`, `public_api_token`, `is_prime`, `is_compressed`, `school_id`, `type` (`"student"`/`"receive"`), `select_id` (student user ID when called from `EvaluateDetailsActivity`).
  - **Response Model:** `AssignmentReceiveObject` (`assignments`: `List<AssignmentReceiveModel>`) -> `"1"` `assignmentId`, `"2"`..`"5"` subject image/abb/title, `"6"` `assignmentTitle`, `"7"` `assignmentDescription`, `"8"` `assignmentStartDate`, `"9"` `assignmentExpiryDate`, `"a"` `assignmentHasStudentOnlineSubmission`, `"b"` `assignmentIsExpired`, `"c"` `assignmentIsClosed`, `"d"` `hasGrading`, `"e"` `rank`, `"f"` `grade`, `"g"` `passingGrade`, `"h"` `maxGrade`, `"i"` `gradeMessage`, `"j"` `completedByStudent`, `"k"` `checkedByTeacher`, `"l"` `teacherHasCommented`, `"m"` `teacherComment`, `"n"` `isPending`, `"o"` `isResubmission`, `"p"` `studentSubmissionLink`, `"q"` `timeStamp`, `"r"` `assignmentHeader`, `"s"` `assignmentLink`, `"t"` `assignmentResultId`.
  - **MySQL Tables:** `assignments`, `assignment_results`, `subjects`, `prime_students`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* Passing serialized `AssignmentReceiveModel` via JSON string extra `"class"` causes brittle deserialization crashes if launched without full JSON; status pills compete with multiline descriptions.
  - *M3 Target:* Route purely by `assignmentId` / `assignmentResultId` with riverpod/Bloc cache; add filter chips (`All`, `Due Soon`, `Graded`, `Resubmit`) above a clean M3 card with status `Badge` (`Due Tomorrow`, `Graded 92/100`).

---

## Screen 11.3 — `AssignmentSubmissionActivity` (4-Tab ViewPager Shell)

- **Screen ID:** `11.3` (`11.3.0`..`11.3.3`)
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.AssignmentSubmissionActivity` (+ `ViewPagerAssignmentSubmissionAdapter`)
- **Child Fragments & Captures:**
  - Tab 0 `AssignmentSubmissionQuestionPaperFragment` (`11.3.0`) — `captured`: `../../marketing/screenshots/android-atlas/11-assignments-and-submissions/assignment-submission-question-paper.png`
  - Tab 1 `AssignmentSubmissionStudentSubmissionFragment` (`11.3.1`) — `captured`: `../../marketing/screenshots/android-atlas/11-assignments-and-submissions/assignment-submission-student-submission.png`
  - Tab 2 `AssignmentSubmissionDetailsFragment` (`11.3.2`) — `captured`: `../../marketing/screenshots/android-atlas/11-assignments-and-submissions/assignment-submission-details.png`
  - Tab 3 `AssignmentSubmissionStudentsFragment` (`11.3.3`) — `captured`: `../../marketing/screenshots/android-atlas/11-assignments-and-submissions/assignment-submission-students.png`
- **Purpose & Navigation Path:** Deep-link 4-tab hub opened when tapping an assignment in `AssignmentsReceiveFragment`. Displays the assignment brief/PDF, student submission state & upload trigger, grading/details breakdown, and peer submission leaderboard.
- **UI Anatomy by Tab:**
  - **Tab 0 (`QUESTION PAPER`):** Displays assignment title (`"Assignment - <title>"`), embedded `WebView` pointing at Google Docs viewer (`docs.google.com/gview?embedded=true&url=<question_paper_link>`) or external download/open prompt if link present.
  - **Tab 1 (`SUBMISSION`):** Prominent CTA button `"VIEW YOUR SUBMISSION"` (or upload PDF/link trigger via `AssignmentViewActivity` / `AssignmentViewStudentSubmissionActivity`), submission timestamp, resubmission indicator.
  - **Tab 2 (`DETAILS`):** Card showing `Assignment title`, `Subject`, `Description`, `Start / Expiry dates`, `Grading` (`Passing grade`, `Max grade`, `Obtained grade`, `Rank`), `Teacher comment` block, and status pill (`Submitted` / `Checked` / `Pending`).
  - **Tab 3 (`STUDENTS`):** Reuses `DatabaseAssignmentListOfStudentsService` (`POST /api/assignment/studentListAssignment` with `assignment_id`) to display class-wide submission statuses grouped by `PENDING`, `SUBMITTED`, `CHECKED` (read-only for students unless `canEdit > 0`).
- **Legacy API Contract & MySQL Tables:**
  - Tab 0-2 hydrate from serialized `"class"` extra (`AssignmentReceiveModel`); Tab 3 calls `POST /api/assignment/studentListAssignment` -> `AssignmentListOfStudentsMainObjectModel`.
  - **MySQL Tables:** `assignments`, `assignment_results`, `prime_students`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* Google Docs `gview` in WebView fails offline and shows Google 404/spinner on self-hosted URLs; 4 separate tabs force excessive horizontal swiping for what belongs on a single scrollable overview + bottom sheet.
  - *M3 Target:* Unify `DETAILS`, `QUESTION PAPER` attachment chip, and `SUBMISSION` upload dropzone into one cohesive M3 screen (or 2 tabs: `Brief & My Work` + `Class Submissions` for staff/peers), using native PDF viewer (`pdfx`/`printing`) and direct S3/R2 signed-URL viewer.

---

## Screen 11.4 — `AssignmentListOfStudentsActivity`

- **Screen ID:** `11.4`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.list.AssignmentListOfStudentsActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/11-assignments-and-submissions/assignment-list-of-students.png`
- **Purpose & Navigation Path:** Teacher roster for a single assignment showing every enrolled student's submission, grading, attendance, and plagiarism status. Reached from `AssignmentsGiveFragment` or `CreateEditViewAssignmentActivity` (`fab_list_of_students`).
- **Role Permissions:** `TeacherTypeA/B`, `Principal`, `SchoolAdmin`. Teachers with `canEdit == 1` can add students, remove unsubmitted students, mark offline submission complete, and tap into `AssignmentViewActivity`.
- **UI Anatomy:**
  - **Toolbar & Menu:** Back arrow, assignment title, Search (`SearchManager` filter by student name/roll number).
  - **Sticky Headers:** `PENDING`, `SUBMITTED`, `CHECKED`, `RESUBMIT`.
  - **List Card Fields:** Student roll number + rank/marks stacked top-center (`07`, `15`), `"Result - PASSED/FAILED with N marks"`, circular initials avatar (`AP`, `AV`) with roll badge, `"Present"` (green) / `"Late"` (amber) status pill, checkmark rows (`Teacher has commented -`, `Checked for plagiarism -`, `Plagiarism level % -`), `"Teacher's comment"` quote, and inline row actions (`REMOVE` via `removeStudentToAssignment`, `MARK SUBMITTED` via `teacherStudentSubmittedAssignment`).
  - **FABs:** Bottom-right overlapping green `+` (`fab_add_student` -> `SelectActivity` with `assignment/selectAssignmentToAddStudents`) and pink `send` FAB (`notifyAssignment`).
  - **Dialogs:** `ProgressDialog` (`Adding student...`), confirmation alert before removing student (`removeStudentToAssignment`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/assignment/studentListAssignment` (`assignment_id`) -> `AssignmentListOfStudentsMainObjectModel` (`assignment_list_students`: `"1"` `List<AssignmentListOfStudentsModel>`, parent metadata `"2"` `isClosed`, `"3"` `canEdit`, `"4"` `assignmentHasOnlineSubmission`, `"5"` `hasGrading`, `"6"` `maxGrade`, `"7"` `passingGrade`, `"8"` `checkForPlagiarism`, `"9"` `isExpired`). Item `"1".."k"`: `assignmentResultId`, `studentRollNumber`, `studentName`, `studentAbb`, `studentHasImage`, `studentImageLink`, `studentUserSubAccountType`, `grade`, `rank`, `completedByStudent`, `checkedByTeacher`, `teacherHasCommented`, `teacherComment`, `isPending`, `isResubmission`, `studentSubmissionLink`, `checkedForPlagiarism`, `plagiarismResultLink`, `plagiarismResult`, `attendanceToday`.
  - `POST /api/assignment/selectAssignmentToAddStudents` -> `SelectObjectModel`.
  - `POST /api/assignment/addStudentToAssignment` (`assignment_id`, `student_id`) -> `ResponseObjectModel`.
  - `POST /api/assignment/removeStudentToAssignment` (`assignment_id`, `assignment_result_id`) -> `ResponseObjectModel`.
  - `POST /api/assignment/teacherStudentSubmittedAssignment` (`assignment_result_id`) -> `ResponseObjectModel`.
  - **MySQL Tables:** `assignment_results`, `assignments`, `prime_students`, `attendance_daily_student_list`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* Two overlapping circular FABs block the lower student card's plagiarism badges; student full name is barely visible or hidden while raw numbers (`07`, `15`) float ambiguously at the top; `"Teacher has commented - "` ends with a dangling hyphen before a separate icon.
  - *M3 Target:* Standard 3-line M3 `ListItem` (Avatar + Roll pill, Student Name + Submission timestamp, Status `FilterChip` bar `Pending / Submitted / Graded / Plagiarism Flag`), with a single `"Add Student"` `TopAppBar` action and `"Notify Class"` overflow action.

---

## Screen 11.5 — `AssignmentViewActivity`

- **Screen ID:** `11.5`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.single.AssignmentViewActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/11-assignments-and-submissions/assignment-view-activity.png`
- **Purpose & Navigation Path:** Individual student submission review, PDF upload (student) / grading & plagiarism inspection screen (teacher). Opened from `AssignmentListOfStudentsActivity` or `AssignmentSubmissionActivity`.
- **Role Permissions:** `Student` (can upload/attach `student_submission_link` via Firebase storage + submit `studentCompletedAssignment` if not expired/closed); `Teacher` (edits `grade`, toggles `is_resubmission`, enters `teacher_comment`, inspects plagiarism report, saves via `teacherStudentCompletedAssignment`); `Principal`/`SchoolAdmin`/`Guardian` (read-only).
- **UI Anatomy:**
  - **Student Header Card:** Avatar (`RD`, roll `14`), Student Name (`Rohan Deshmukh`), `"Rank - 12"`, link button to view question paper & student answer PDF (`AssignmentViewStudentSubmissionActivity`).
  - **Grading Card:** `TextInputLayout #text_input_layout_marks` (`"Enter marks ..."` + `"Out of 85"`, numeric `inputType=number`, validated `<= maxMarks`, non-blank when `hasGrading == 1`), `CheckBox` `"Is resubmission"`, `TextInputLayout` `"Teacher's comment"` (multiline, required if comment toggle enabled).
  - **FABs:** `#fab_plagiarism_check` (magnifying/check button), `#fab_edit` (toggle edit mode), `#fab_send` (upload/submit).
  - **Dialogs:** `ProgressDialog` (`"Fetching assignment details"`, `"Saving..."`, `"Uploading submission..."`); Alert confirmation on resubmission or exit without saving.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/assignment/getIndividualStudentAssignment` (`assignment_result_id`) -> `IndividualStudentAssignmentObjectModel` (`individual_student_assignment`: `"1".."p"` including `assignmentId`, `assignmentTitle`, `questionPaperLink`, `maxMarks`, `teacherHasCommented`, `teacherName`, `teacherComment`, `studentName`, `studentRank`, `studentMarks`, `plagiarismCheckLink`, `studentAnswerPaperLink`, `answerPaperLinkUploaded`, `isChecked`, `isResubmission`, `completedByStudent`, `hasGrading`, `hasOnlineSubmission`, `assignmentCheckForPlagiarism`, `checkedForPlagiarism`, `plagiarismResult`).
  - `POST /api/assignment/studentCompletedAssignment` (`assignment_result_id`, `student_submission_link`) -> `ResponseObjectModel`.
  - `POST /api/assignment/teacherStudentCompletedAssignment` (`assignment_result_id`, `is_resubmission`, `teacher_comment`, `teacher_has_commented`, `grade`) -> `ResponseObjectModel`.
  - **Note:** Code also imports/references `result/editExamResult` params in catalog overlap; primary grading submission hits `assignment/teacherStudentCompletedAssignment`.
  - **MySQL Tables:** `assignment_results`, `assignments`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* Legacy screenshot reveals `"Review - Rohan Deshmukh - Assignment's assignment"` duplicate word bug, overlapping bottom FABs, and separate WebView screen required just to preview the student's PDF while grading.
  - *M3 Target:* Adaptive 2-pane workspace on Tablet/Desktop (embedded PDF submission + annotation preview on left, numeric score slider/input + quick rubric chips + comment box + Save CTA on right).

---

## Screen 11.6 — `AssignmentViewStudentSubmissionActivity`

- **Screen ID:** `11.6`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.desk.AssignmentViewStudentSubmissionActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/11-assignments-and-submissions/assignment-view-student-submission.png`
- **Purpose & Navigation Path:** Full-screen `WebView` document previewer launched from `AssignmentViewActivity` or `AssignmentSubmissionQuestionPaperFragment` to render uploaded assignment PDFs / plagiarism reports.
- **UI Anatomy & Legacy Defect:**
  - Contains a Toolbar (`"Assignment"`) and full-bleed `WebView`.
  - **Hardcoded Legacy Defect (`AssignmentViewStudentSubmissionActivity.java:59`):** Hardcodes dead 2017 Google Drive file ID `"0B0TWwThhXQHUNnIyTDNJTkxzX0U"` wrapped in `drive.google.com/viewerng/viewer` if URL is missing, producing Google 404 (`"Error 404 (Not Found)!!1"`) in offline/sandbox environments.
- **Legacy API Contract & MySQL Tables:** Read-only client viewer (`assignment_results.student_submission_link`, `assignments.link`).
- **Material 3 UX Modernization Notes:** Replace Google Drive viewer hack with native in-app PDF/Image renderer backed by Aya media proxy URLs and offline cache + external share sheet fallback.

---

## Screen 11.7 — `CreateEditViewAssignmentActivity`

- **Screen ID:** `11.7` (`create` & `view`/`edit` states)
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.desk.CreateEditViewAssignmentActivity`
- **Capture Status:** `captured`
- **Screenshots:**
  - Create mode: `../../marketing/screenshots/android-atlas/11-assignments-and-submissions/create-edit-view-assignment-create.png`
  - View/Edit mode: `../../marketing/screenshots/android-atlas/11-assignments-and-submissions/create-edit-view-assignment-view.png`
- **Purpose & Navigation Path:** Multi-mode (`"create"`, `"view"`, `"edit"`) assignment builder allowing teachers to author assignments, configure plagiarism & grading rules, pick division/subject/dates, upload question paper PDFs, notify students/parents, and jump to student submissions.
- **Role Permissions:** `TeacherTypeA/B` (create/edit/delete/notify); `Principal`/`SchoolAdmin` (view-only when inspecting).
- **UI Anatomy (`activity_create_edit_view_assignment.xml`):**
  - **Card 1 (Core Text):**
    - `TextInputLayout #text_input_layout_title` (`"Assignment title"`, `counterMaxLength=150`, required).
    - `TextInputLayout #text_input_layout_description` (`"Assignment description"`, `counterMaxLength=500`, optional/required validation).
    - Question paper PDF attachment button (`FirebaseStorage` upload with progress dialog `"Uploading assignment paper"`).
  - **Card 2 (Mode & Policy Toggles):**
    - `CheckBox`: `"Each assignment is unique"` (`each_assignment_is_unique`).
    - `CheckBox`: `"Assignment has online student submission"` (`has_student_online_submission`).
    - `CheckBox`: `"Check for plagiarism"` (`check_for_plagiarism`, conditionally enabled with online submission).
  - **Card 3 (Grading & Schedule):**
    - `CheckBox`: `"Has grading"` (`has_grading`), revealing `#text_input_layout_passing_grade` and `#text_input_layout_max_grade` (`passing <= max`, both > 0).
    - Division picker (`SELECT DIVISION`), Subject picker (`SELECT SUBJECT`), Session-to-Session toggle (`is_session_to_session`, `from_session_id`, `to_session_id`), and date/time pickers (`#text_input_layout_assignment_start_date/time`, `#text_input_layout_assignment_end_date/time`; expiry > start).
    - `assignment_type` selector (`individual` / `division` / `class`).
  - **4 Competing FABs:** `#fab_list_of_students` (top-left blue list icon -> `AssignmentListOfStudentsActivity`), `#fab_edit` (bottom-left pink pencil -> unlock edit mode), `#fab_notify` (top-right blue bell -> confirmation dialog -> `assignment/notifyAssignment`), `#fab_send` (bottom-right pink paper-plane -> `assignment/createUpdateAssignment`).
  - **Dialogs:** `"Assignment notification"` (`"Notification will be sent to all students and parents/guardians informing them about the assignment once you do this. Do you want to notify ?"`), `"Sending notifications ...."`, `"Creating new assignment"`, `"Updating assignment"`, `"Fetching assignment details"`, Delete confirmation (`is_deleted=1`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/assignment/getIndividualAssignment` (`assignment_id`) -> `IndividualAssignmentObjectModel` (`"1".."c2"` including creator/division/subject/session refs, schedule, flags).
  - `POST /api/assignment/createUpdateAssignment` (`type`, `assignment_id`, `school_div_id`, `subject_id`, `assignment_type`, `title`, `description`, `link`, `is_session_to_session`, `from_session_id`, `to_session_id`, `start_date`, `expiry_date`, `each_assignment_is_unique`, `has_student_online_submission`, `has_grading`, `passing_grade`, `max_grade`, `is_deleted`, `check_for_plagiarism`) -> `ResponseObjectModel`.
  - `POST /api/assignment/notifyAssignment` (`assignment_id`) -> `ResponseObjectModel`.
  - **MySQL Tables:** `assignments`, `assignment_results`, `subjects`, `school_divisions`, `sessions`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* **Visual QA defect confirmed in `create-edit-view-assignment-view.png`**: Four clustered FABs (2 left, 2 right) physically cover `"Has grading"` and `"Passing grade"` inputs at the bottom of the screen; ungrouped cascading pickers require leaving the form to `SelectActivity`.
  - *M3 Target:* Replace 4 FABs with a `TopAppBar` action menu (`Edit`, `Students`, `Notify Class`, `Delete`) + single docked bottom bar `FilledButton` (`"Save Assignment"` / `"Create Assignment"`); group toggles into M3 `SwitchListTile` rows inside `"Submission & Grading"` section cards; add M3 `DateRangePicker` & `TimePicker`.
