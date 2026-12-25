# Domain 15 — Answer Sheet Editor & Exam Coach

> **Module Scope:** Red-pen canvas answer-sheet grading & annotation (`AnswerImageEditorActivity` + brush/emoji/text overlays), Exam Coach student performance tiering (`Exceptional`, `High`, `Above Average`, `Average`, `Below Average`, `Low`), scheduled Exam Coach targeted motivational notifications (`ExamCoach`), student target goal setting (`UpdateViewStudentGoalActivity`), and subject evaluation batch editor (`SetStudentSubjectEvaluationActivity`).
> **Legacy Brand Note:** Retire `Aayaa` -> **Aya**.

---

## Domain Role Permissions Matrix (11 Roles + Staff/Teacher/Guardian Tiers)

| Role / Tier | Entry Point & Navigation | View Exam Coach Tips / Tiers | Annotate Answer Sheets | Evaluate Student Tiers & Send Notifications |
|---|---|---|---|---|
| **JuniorKids** | `MainKidsActivity` | None | None | None |
| **Student** (`Student`/`MaleStudent`/`FemaleStudent`/`Sr`) | `ExamSectionActivity` Tab 3 (`EXAM COACH`) -> `ExamSectionExamCoachNotificationsFragment`; `EvaluateDetailsActivity` -> `UpdateViewStudentGoalActivity` | View personalized Exam Coach tier tips sent for own performance level; set personal target score (`UpdateViewStudentGoalActivity`) | View teacher-annotated answer sheets (read-only) | Cannot evaluate students or send notifications |
| **TeacherTypeA** (`IS_CLASS_TEACHER=true`) | `ExamSectionActivity` Tab 2 (`EXAM COACH`); `CreateEditViewExamActivity` -> `#fab_exam_coach`; `ExamPracticeListOfStudentAnswersActivity` -> `AnswerImageEditorActivity`; Drawer `SetStudentSubjectEvaluationActivity` | View all class Exam Coach notifications & student tiers | Open `AnswerImageEditorActivity` to draw/type/stamp & score marks | Evaluate student tiers (`ExamCoachEvaluateListOfStudentsActivity`, `SetStudentSubjectEvaluationActivity`), create/edit/delete notifications (`CreateEditViewExamCoachNotificationActivity`) |
| **TeacherTypeB** (`IS_CLASS_TEACHER=false`) | Same for assigned subjects (`ExamSectionActivity` Tab 2) | View own subject Exam Coach notifications & student tiers | Annotate & grade subject practice answer sheets | Evaluate subject tiers & create subject Exam Coach notifications |
| **GuardianTypeA / B / C** | `ExamSectionActivity` Tab 3 (`EXAM COACH`, Student view); `EvaluateDetailsActivity` (`type="student"`) | View ward's Exam Coach tips & goal target (read-only; `GuardianTypeC` unwired in `MainActivity`) | Read-only | None |
| **StaffTypeA / B / C / D** | Generally excluded (unless granted `ExamSectionActivity`) | Read-only if granted | None | None |
| **Principal** | `ExamSectionActivity` Tab 2 (`EXAM COACH`); `EvaluateDetailsActivity` | Full school Exam Coach & tier oversight | View-only | Can inspect evaluations (`can_edit` conditional) |
| **SchoolAdmin** | `ExamSectionActivity` Tab 2 (`EXAM COACH`) | Full school Exam Coach oversight | View-only | Inspect & configure school-wide Exam Coach notices |
| **Trustee** | `ExamSectionActivity` Tab 2 (`EXAM COACH`) | Read-only executive view | None | None |
| **ExStudent** / **Guest** / **Main** | `Main` audit access only; others excluded | None | None | None |

---

## Screen 15.1 — `AnswerImageEditorActivity` + Canvas Overlays (`PropertiesBSFragment`, `EmojiBSFragment`, `TextEditorDialogFragment`)

- **Screen ID:** `15.1` (`15.1.0` Activity + `15.1.1` `PropertiesBSFragment` + `15.1.2` `EmojiBSFragment` + `15.1.3` `TextEditorDialogFragment`)
- **Class FQCNs:**
  - `in.thinktek.aayaa.ui.activity.single.AnswerImageEditorActivity`
  - `in.thinktek.aayaa.tools.PropertiesBSFragment`
  - `in.thinktek.aayaa.tools.EmojiBSFragment`
  - `in.thinktek.aayaa.tools.TextEditorDialogFragment`
- **Capture Status:** `requires_extras` / **Deterministic Legacy App Crash Bug (`ClassCastException`)**
- **Screenshot:** *Blocked at runtime by deterministic legacy bug in `AnswerImageEditorActivity.java:178`: `Glide.with(...).asBitmap().load(imageLink).apply(new RequestOptions().placeholder(R.drawable.ic_account_box_grey_800_24dp).fitCenter()).into(mPhotoEditorView.getSource())` assigns a `VectorDrawable` placeholder onto `PhotoEditorView`'s `ImageView`, triggering `java.lang.ClassCastException: android.graphics.drawable.VectorDrawable cannot be cast to android.graphics.drawable.BitmapDrawable` synchronously on launch (confirmed even when supplying a valid local raster PNG via `file:///sdcard/Pictures/ans.png`).*
- **Purpose & Navigation Path:** Full-screen red-pen annotation studio launched when a teacher taps a student's uploaded answer-sheet page inside `ExamPracticeListOfStudentAnswersActivity` (`exam_practice_student_submission_image_id`, `exam_practice_result_id`, `image_link`, `marks`, `marks_set`).
- **Role Permissions:** `TeacherTypeA/B` (annotate & grade); `Student` views final saved `teacher_image_link` only.
- **UI Anatomy (Code & Layout Inspection — `activity_answer_image_editor.xml`):**
  - **Canvas (`ja.burhanrashid52.photoeditor.PhotoEditorView`):** Full-screen pinch/pan image canvas displaying student's scanned answer page (`app:photo_src="@drawable/img_login_background"` overridden dynamically by Glide).
  - **Top/Bottom Overlay Bar:**
    - `#imgUndo` (`mPhotoEditor.undo()`), `#imgRedo` (`mPhotoEditor.redo()`), `#imgClose` (confirm dialog `"Are you want to exit without saving image ?"`), `#imgSave` (validates marks non-blank & `<= 3` chars -> `PhotoEditor.saveAsFile()` -> launches `ImageCropResultActivity` -> uploads to Firebase Storage -> POSTs URL + marks).
    - `#card_view_marks` -> `TextInputEditText #text_input_edit_text_marks` (`hint="Marks"`, `inputType="number"`, max length 3 chars).
  - **Tool RecyclerView (`#rvConstraintTools`):**
    1. **Brush** -> opens `PropertiesBSFragment` (BottomSheetDialogFragment: brush color palette, brush size `SeekBar`, opacity `SeekBar`).
    2. **Text** -> opens `TextEditorDialogFragment` (DialogFragment: multi-line `EditText` + horizontal color swatches for typed rubric callouts on canvas).
    3. **Eraser** -> `mPhotoEditor.brushEraser()`.
    4. **Emoji / Stamps** -> opens `EmojiBSFragment` (BottomSheetDialogFragment grid of checkmark/cross/star emojis for fast marking).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/exams/addTeacherStudentAnswerImagePracticeExam` (`exam_practice_student_submission_image_id`, `marks`, `marks_set`, `link`) -> `ResponseObjectModel`.
  - **MySQL Tables:** `exam_practice_student_submission_images`, `exam_practice_results`, `exam_practice`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* **Critical legacy crash:** Using a `VectorDrawable` as Glide placeholder inside `PhotoEditorView` crashes immediately; no quick rubric stamps (`+1`, `+0.5`, `Tick`, `Cross`) — teachers must hunt through an emoji sheet; `marks` capped at 3-character integer (`<= 999`, blocking decimal `.5` half-marks!); routes saved image through `ImageCropResultActivity` before upload.
  - *M3 Target:* Replace `PhotoEditor` + Glide placeholder with a Flutter `CustomPainter` vector-stroke canvas (`flutter_drawing_board`/custom stack) preserving strokes as editable JSON + flattened PNG; add a floating bottom pill toolbar (`Pen [Red/Green/Blue]`, `Check ✓`, `Cross ✕`, `Text Note`, `Eraser`, `Undo/Redo`) and decimal-capable `"Score (e.g. 7.5 / 10)"` chip.

---

## Screen 15.2 — `ExamCoachEvaluateListOfStudentsActivity`

- **Screen ID:** `15.2`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.list.examSection.ExamCoachEvaluateListOfStudentsActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/15-answer-sheet-editor-and-exam-coach/exam-coach-evaluate-list-of-students.png`
- **Purpose & Navigation Path:** Student tier classification roster for a specific exam (`select_id = exam_id`, opened from `ExamCoachExamListOfNotificationsActivity` `#fab_button_3`). Teachers manually override or confirm each student's 6-level performance band (`1=Exceptional` .. `6=Low`) used to target Exam Coach notifications.
- **Role Permissions:** `TeacherTypeA/B`, `SchoolAdmin`, `Principal` (edit requires permission; read-only otherwise).
- **UI Anatomy:**
  - **Toolbar:** `"Exam Coach Evaluation"`, SearchView filter.
  - **List Card Fields (`ExamCoachEvaluateListOfStudentsModel`):** Left dual circles (initials `RD`/`AP`/`AV`/`DK` with roll pill `14`/`07`/`03`/`21` + index circle `1..4`), Student/Exam title, color-coded tier dropdown pill (`Below Average` grey, `Average` amber, `Above Average` teal, `High` green, `Exceptional`, `Low`) with chevron, green checkmark (`autoSet`/evaluated indicator).
  - **Bottom Snackbar + FAB:** Persistent green snackbar `"Evaluate roll number 21"` partially obscures bottom-right pink Save FAB.
  - **Tap Action:** Dropdown pill updates `student_level` (`1..6`) via `examCoach/evaluateStudentExamCoach`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/examCoach/listOfStudentListExamCoach` (`select_id`) -> `ExamCoachEvaluateListOfStudentsObjectModel` (`exam_coach_students`: `"1".."a"`).
  - `POST /api/examCoach/evaluateStudentExamCoach` (`evaluate_student_id`, `student_level`) -> `ResponseObjectModel`.
  - **MySQL Tables:** `evaluate_student`, `exam_coach_notification`, `exam_results`, `prime_students`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* **Confirmed in screenshot:** Persistent green snackbar physically covers the pink Save FAB; dual redundant index circle (`1`, `2`, `3`, `4`) wastes horizontal space, truncating student names (`Mathematics ExamC...`); average % (`studentAverage`) isn't visible alongside the tier dropdown.
  - *M3 Target:* Show `[RD] Rohan Deshmukh (Roll 14) • Avg: 72%` on the left and a compact M3 `DropdownMenu` tier badge on the right; auto-save per row with subtle `"Saved"` icon instead of blocking snackbar + FAB.

---

## Screen 15.3 — `ExamCoachExamListOfNotificationsActivity` & Screen 15.4 — `ExamSectionExamCoachNotificationsFragment`

- **Screen ID:** `15.3` (per-exam activity) & `15.4` (Exam Center tab — cross-linked with `13.6`/`13.11`)
- **Class FQCNs:**
  - `in.thinktek.aayaa.ui.activity.list.examSection.ExamCoachExamListOfNotificationsActivity` — `captured`: `../../marketing/screenshots/android-atlas/15-answer-sheet-editor-and-exam-coach/exam-coach-exam-list-of-notifications.png`
  - `in.thinktek.aayaa.ui.fragment.examSection.ExamSectionExamCoachNotificationsFragment` — `captured`: `../../marketing/screenshots/android-atlas/13-exams-and-results/exam-section-exam-coach-notifications-fragment.png`
- **Purpose & Navigation Path:** Chronological list (`TODAY`, `UPCOMING`, `SENT`) of scheduled Exam Coach reminders and tailored advice messages scoped either to a single exam (`15.3`, via `CreateEditViewExamActivity` `#fab_exam_coach`) or across all school/student exams (`15.4`, via `ExamSectionActivity` Tab 2/3).
- **UI Anatomy:**
  - **Card Fields (`ExamSectionExamCoachNotificationsModel`):** Subject badge (`MTH`), Division/Teacher avatars (`RD`), Notification title, Exam title (`"Exam - ..."`), Send date & time (`h`, `i`), Days before exam (`g`), Personalized tier message (`notificationMessage`, hidden from non-targeted students).
  - **3 FABs in `15.3`:** `#fab_button_1` (`Send`), `#fab_button_2` (`+` -> `CreateEditViewExamCoachNotificationActivity` `type="create"`), `#fab_button_3` (`List` -> `ExamCoachEvaluateListOfStudentsActivity`). `Principal` sees `fabCreate`/`fabListOfStudents` hidden (`View.GONE`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/examCoach/listOfNotificationsExamCoach` (`type`, `exam_id`) -> `ExamSectionExamCoachNotificationsObjectModel` (`exam_coach_notifications`: `"1".."m"`).
  - **MySQL Tables:** `exam_coach_notification`, `exam`.
- **Material 3 UX Modernization Notes:** Merge the 3 stacked FABs into `TopAppBar` actions (`"Student Tiers"` button + `ExtendedFloatingActionButton "Schedule Tip"`), and add expandable `"View all 6 tier variants"` accordion preview for teachers.

---

## Screen 15.5 — `CreateEditViewExamCoachNotificationActivity`

- **Screen ID:** `15.5`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.examSection.CreateEditViewExamCoachNotificationActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/15-answer-sheet-editor-and-exam-coach/create-edit-view-exam-coach-notification.png`
- **Purpose & Navigation Path:** 6-tier Exam Coach message composer allowing teachers to write distinct guidance for `Exceptional`, `High`, `Above Average`, `Average`, `Below Average`, and `Low` student bands scheduled for a specific date/time ahead of an exam.
- **Role Permissions:** `TeacherTypeA/B`, `SchoolAdmin` (create/edit/delete own notifications).
- **UI Anatomy & Validation (`activity_create_edit_view_exam_coach_notification.xml`):**
  - Exam selector card (pre-populated if `exam_selected=true`), `#text_input_layout_title` (`Notification title`, `max=250`, required), Date picker (`#text_input_layout_notification_date`, `max=20`) & Time picker (`#text_input_layout_notification_time`).
  - **6 Tier Message Inputs:** `#text_input_layout_exceptional`, `#text_input_layout_high`, `#text_input_layout_above_average`, `#text_input_layout_average`, `#text_input_layout_below_average`, `#text_input_layout_low`.
  - **FABs & Dialogs:** `#fab_edit`, `#fab_send`, Delete menu (`is_deleted=1`). Progress dialogs (`"Creating new a exam coach notification"`, `"Updating an exam coach notification"`, `"Fetching notification details"`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/examCoach/individualExamCoachNotification` (`exam_coach_notification_id`) -> `IndividualExamCoachNotificationObjectModel` (`"1".."p"`).
  - `POST /api/examCoach/createUpdateNotificationExamCoach` (14 params including all 6 `notification_<tier>` strings) -> `ResponseObjectModel`.
  - **MySQL Tables:** `exam_coach_notification`, `exam`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* **Grammar typo `"Creating new a exam coach notification"`**; scrolling through 6 giant empty text fields fatigues teachers (causing copy-paste or skipped tiers).
  - *M3 Target:* Present a default `"Base Message"` + `"Customize by Tier"` tabs (`Exceptional -> Low`) with one-click teacher template presets (e.g., *"Challenge problems"* vs *"Foundational revision checklist"* — noting non-consumer school-approved templates only for under-18 child safety).

---

## Screen 15.6 — `UpdateViewStudentGoalActivity`

- **Screen ID:** `15.6`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.UpdateViewStudentGoalActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/15-answer-sheet-editor-and-exam-coach/update-view-student-goal.png`
- **Purpose & Navigation Path:** Lets students (or inspecting teachers) set/view personal academic goal notes & optional target-board image, launched from `EvaluateDetailsActivity` (`GOALS` / `StudentSubjectEvaluationFragment`).
- **UI Anatomy & Legacy Copy-Paste Defect:**
  - Reuses `R.layout.activity_create_edit_view_lesson_plan_page` verbatim! Toolbar says `"Create a lesson plan page"` and checkboxes say `"Page has image"` / `"Page has text"` (`#text_input_layout_description`), `#fab_edit`, `#fab_send`.
  - **Params & API:** Sends `lesson_plan_id`, `lesson_plan_page_id`, `has_text`, `text`, `image_link`, `has_image`, `is_deleted` (`student_goals` table in `001_aya_v1_reconcile.sql`, reconciling `student/getStudentGoal` & `student/updateStudentGoal`).
- **Material 3 UX Modernization Notes:** Replace the hijacked Lesson Plan form with a dedicated **Student Target & Study Goal** bottom sheet (numeric target % slider compared against current predicted %, study action note, and due milestone).

---

## Screen 15.7 — `SetStudentSubjectEvaluationActivity`

- **Screen ID:** `15.7`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.list.SetStudentSubjectEvaluationActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/15-answer-sheet-editor-and-exam-coach/set-student-subject-evaluation.png`
- **Purpose & Navigation Path:** Batch roster letting teachers evaluate performance bands (`Exceptional`..`Low`) across all students in their class/subject (`SetStudentSubjectEvaluationSubItem`), separate from a single exam.
- **Role Permissions:** `TeacherTypeA/B`, `Principal`.
- **UI Anatomy:** Toolbar `"Set student subject evaluation"`, SearchView, student rows grouped by Division with tier dropdowns (`evaluateStudentExamCoach`); renders `"No students found."` when empty/unassigned.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/examCoach/listOfTeacherStudentsAndTheirEvaluations` -> `SchoolUsersStudentsMainObjectModel`.
  - `POST /api/examCoach/evaluateStudentExamCoach` (`evaluate_student_id`, `student_level`) -> `ResponseObjectModel`.
  - **MySQL Tables:** `evaluate_student`, `prime_students`, `subject_students`.
- **Material 3 UX Modernization Notes:** Unify `SetStudentSubjectEvaluationActivity` and `ExamCoachEvaluateListOfStudentsActivity` into a single adaptive `"Student Performance Tiers"` matrix filtered by `Subject` or `Specific Exam`.
