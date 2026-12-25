# Domain 14 — Question Bank & Paper Builder

> **Module Scope:** Chapter-scoped question bank repository (MCQ & descriptive items with difficulty/timing/usage metadata), automated section-based question paper generator, generated question/answer-key review & PDF export, and Practice Exam PDF viewer.
> **Legacy Brand Note:** Retire `Aayaa` -> **Aya**.

---

## Domain Role Permissions Matrix (11 Roles + Staff/Teacher/Guardian Tiers)

| Role / Tier | Entry Point & Navigation | View Question Bank / Papers | Author Questions (`QuestionBank`) | Configure Sections & Generate Paper |
|---|---|---|---|---|
| **JuniorKids** | `MainKidsActivity` | None | None | None |
| **Student** (`Student`/`MaleStudent`/`FemaleStudent`/`Sr`) | Practice Exam -> `CreateEditViewExamPractice` -> `QuestionPaperGenerateActivity` (`is_practice_exam=1`) / `ExamPracticeQuestionSolutionPaperActivity` | View/download generated Practice Exam Question & Solution PDFs | Cannot browse or edit school Question Bank | Configure sections & auto-generate own **Practice Exam** papers |
| **TeacherTypeA** (`IS_CLASS_TEACHER=true`) | `ExamSectionActivity` Tab 5 (`QUESTION BANK`) -> `QuestionBankListActivity`; `CreateEditViewExamActivity` -> `#fab_question_paper_generate` | Browse all public + school questions for assigned subjects; view exam papers | Create/edit/delete own questions (`CreateEditViewQuestionBankQuestionActivity`); toggle `is_public` | Add/remove sections, auto-generate questions, swap/delete individual questions, accept & lock final PDF (`acceptAndSetQuestionPaper`) |
| **TeacherTypeB** (`IS_CLASS_TEACHER=false`) | Same (`ExamSectionActivity` Tab 5 -> `QuestionBankListActivity`) | Browse public + school questions | Create/edit/delete own subject questions | Configure sections & generate papers for own exams (`can_edit=1`) |
| **GuardianTypeA / B / C** | Excluded from Question Bank | None | None | None |
| **StaffTypeA / B / C / D** | Generally excluded (unless granted `ExamSectionActivity` access) | Read-only if granted | None | None |
| **Principal** | `ExamSectionActivity` Tab 5 (`QUESTION BANK`) -> `QuestionBankListActivity` / `QuestionPaperGenerateActivity` | Full visibility across all subjects | Can review/author if permitted | Inspect/review generated papers (`can_edit=0` when non-creator) |
| **SchoolAdmin** | `ExamSectionActivity` Tab 5 (`QUESTION BANK`) -> `QuestionBankListActivity` | Full visibility across school question bank | Create/manage school questions | Generate/audit exam papers for school exams |
| **Trustee** | `ExamSectionActivity` Tab 5 (`QUESTION BANK`) | Read-only executive oversight | None | View-only |
| **ExStudent** / **Guest** / **Main** | `Main` may audit `ManageContent` / `ExamSection` | `Main` oversight; `ExStudent`/`Guest` excluded | None (`Main` oversight) | None |

---

## Screen 14.1 — `QuestionBankListActivity`

- **Screen ID:** `14.1`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.list.examSection.QuestionBankListActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/14-question-bank-and-paper-builder/question-bank-list-activity.png`
- **Purpose & Navigation Path:** Chapter/subject question bank browser launched from `ExamSectionActivity` Tab 5 (`LessonPlanQuestionBankSubjectsFragment` -> Chapter picker -> `QuestionBankListActivity`). Lists reusable questions owned by the teacher, school, or public community.
- **Role Permissions:** `TeacherTypeA/B`, `SchoolAdmin`, `Principal` (create/edit own questions via `#fab_button_2`); `Trustee` (read-only).
- **UI Anatomy:**
  - **Toolbar & Menu:** Chapter title (`"Quadratic Equations Question Bank"`), SearchView filter by question text/difficulty.
  - **Card Fields (`QuestionBankQuestionsModel`):** `"Created by - You"` (or author name), 2-column metadata grid: `"Is multiple choice - Yes/No"`, `"Is public - Yes/No"`, `"Difficulty - 1..5"`, `"Time needed - N seconds"`, `"Used count - N"`, `"School used count - N"`, bold Question text (and question image thumbnail if `questionHasImage == 1`).
  - **FABs:** `#fab_button_1` (bottom-right back arrow `<-`), `#fab_button_2` (above back arrow, `+` icon -> opens `CreateEditViewQuestionBankQuestionActivity` `type="create"`).
  - **Tap Action:** Tapping a question card owned by creator (`isCreator == 1`) opens `CreateEditViewQuestionBankQuestionActivity` (`type="view"`/`"edit"`, `question_bank_id`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/exams/listOfQuestionBanks` (`select_id` chapter ID, `type`) -> `QuestionBankQuestionsObjectModel` (`questions`: `List<QuestionBankQuestionsModel>` `"0".."g"`).
  - **MySQL Tables (`001_aya_v1_reconcile.sql`):** `question_bank`, `chapters`, `subjects`. *(Note: `question_bank*` tables were missing from `00_baseline_structure.sql` and reconciled in `001_aya_v1_reconcile.sql`.)*
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* **Confirmed in screenshot:** The `+` FAB physically overlaps `"School used count - 30"` and `"Question #3"` text; back arrow FAB duplicates TopAppBar back navigation; no filter chips for MCQ vs Subjective or Difficulty 1–5.
  - *M3 Target:* Single `"New Question"` `ExtendedFloatingActionButton`; compact horizontal `FilterChip` bar (`All`, `MCQ Only`, `Subjective`, `Difficulty 1-5`, `My Questions`) and clean question cards showing `[MCQ • Diff 2 • 60s]` chips.

---

## Screen 14.2 — `CreateEditViewQuestionBankQuestionActivity`

- **Screen ID:** `14.2`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.examSection.questionBank.CreateEditViewQuestionBankQuestionActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/14-question-bank-and-paper-builder/create-edit-view-question-bank-question.png`
- **Purpose & Navigation Path:** Question authoring & editing form for `question_bank`. Launched from `QuestionBankListActivity` (`type="create"` or `"view"`).
- **Role Permissions:** `TeacherTypeA/B`, `SchoolAdmin` (edit/delete only if `isCreator == 1`).
- **UI Anatomy (`activity_create_edit_view_question_bank_question.xml`):**
  - **Checkboxes:** `Is public` (`is_public`), `Is multiple choice` (`is_multiple_choice`), `question_has_text`, `question_has_image`, `answer_has_text`, `answer_has_image`, `has_choice_one..four`, `choice_one..four_is_answer`.
  - **Inputs & Counters:** `#text_input_layout_difficulty` (`1..5`, `1/2`), `#text_input_layout_time_needed` (seconds, `1/4`), `#text_input_layout_question_text`, `#text_input_layout_answer_text`, `#text_input_layout_choice_one..four`.
  - **Media Upload:** `UCrop` square/rect image picker for `question_image_link` and `answer_image_link`.
  - **FABs & Dialogs:** `#fab_edit` (toggle edit), `#fab_send` (submit), menu Delete (`is_deleted=1`). `ProgressDialog` (`"Creating new question in question bank"`, `"Updating question"`, `"Fetching question bank question details"`).
  - **Validation:** At least text or image required for question and answer; if `is_multiple_choice`, >= 2 choices and >= 1 correct answer required; difficulty in `1..5`; time > 0.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/exams/getIndividualQuestionBankQuestion` (`question_bank_id`) -> `IndividualQuestionBankQuestionObjectModel` (`"1".."b3"`).
  - `POST /api/exams/createUpdateQuestionBankQuestion` (37 params including all text/image/MCQ/answer flags) -> `ResponseObjectModel`.
  - **MySQL Tables (`001_aya_v1_reconcile.sql`):** `question_bank`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* Dozens of stacked checkboxes (`Question has text`, `Question has image`, `Has choice 1..4`) clutter the screen before the user can type a question; raw counter `1/2` for difficulty lacks semantic meaning.
  - *M3 Target:* `SegmentedButton` (`Subjective` | `Multiple Choice`), M3 `Slider` (`Difficulty: Easy -> Olympiad`), inline `"Add Image"` icon button inside Question/Answer `OutlinedTextField`, and dynamic `Option A..D` list with leading radio/checkbox correctness toggles.

---

## Screen 14.3 — `QuestionPaperGenerateActivity` (4-Tab Paper Builder)

- **Screen ID:** `14.3` (`14.3.0`..`14.3.3`)
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.QuestionPaperGenerateActivity` (+ `ViewPagerQuestionPaperGenerateAdapter`)
- **Child Fragments & Captures:**
  - Tab 0 `SECTION` (`QuestionPaperSectionsFragment`, `14.3.0`) — `captured`: `../../marketing/screenshots/android-atlas/14-question-bank-and-paper-builder/question-paper-sections-fragment.png`
  - Tab 1 `GENERATED` (`QuestionsOfQuestionPaperFragment`, `14.3.1`) — `captured`: `../../marketing/screenshots/android-atlas/14-question-bank-and-paper-builder/questions-of-question-paper-fragment.png`
  - Tab 2 `QUESTION PAPER` (`QuestionPaperQuestionPaperFragment`, `14.3.2`) — `captured`: `../../marketing/screenshots/android-atlas/14-question-bank-and-paper-builder/question-paper-question-paper-fragment.png`
  - Tab 3 `SOLUTION PAPER` (`QuestionPaperSolutionPaperFragment`, `14.3.3`) — `captured`: `../../marketing/screenshots/android-atlas/14-question-bank-and-paper-builder/question-paper-solution-paper-fragment.png`
- **Purpose & Navigation Path:** Automated exam paper assembler opened from `CreateEditViewExamActivity` (`#fab_question_paper_generate`) or `CreateEditViewExamPractice` (`is_practice_exam=1`).
- **UI Anatomy & Actions by Tab:**
  - **Tab 0 (`SECTION`):** Lists section blueprint cards (`QuestionPaperSectionsModel`: `Section number`, `Difficulty min-max`, `MCQ vs Subjective`, `Question count`, `Marks`, `Time needed`). Bottom FABs open `CreateEditViewQuestionPaperSectionActivity` (`+`) and `CreateEditViewQuestionPaperActivity` (generate settings). Tap section card to edit/delete.
  - **Tab 1 (`GENERATED`):** Shows section header banners (`"SECTION NUMBER - 1\nTIME - 1 SEC / 60 SEC\nQUESTION - 28 / 28\nMARKS - 85 / 85\nERROR - NONE"`) in red/green depending on constraint satisfaction, followed by generated questions (`QuestionsOfQuestionPaperModel`) with disabled option checkboxes, chapter attribution, and `Remove` button (`exams/removeQuestionPaperQuestion`). Top/FAB triggers: `"Regenerate"` (`makeQuestionPaper`) and `"Accept & Set"` (`acceptAndSetQuestionPaper`).
  - **Tab 2 (`QUESTION PAPER`) & Tab 3 (`SOLUTION PAPER`):** Displays `"Question sheet - Question paper set !"` / `"Solution sheet - Question paper set !"` with download/view CTA triggering `questionPaperQuestionSheetDownload` / `questionPaperAnswerSheetDownload` -> `ResponseLinkObjectModel` (`link` URL) opened in `ExamPracticeQuestionSolutionPaperActivity` or browser.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/exams/listOfQuestionPaperSections` (`select_id`, `is_practice_exam`) -> `QuestionPaperSectionsObjectModel`.
  - `POST /api/exams/listOfQuestionsOfQuestionPaper` (`select_id`, `is_practice_exam`) -> `QuestionsOfQuestionPaperMainObjectModel`.
  - `POST /api/exams/removeQuestionPaperQuestion` (`question_paper_question_id`) -> `ResponseObjectModel`.
  - `POST /api/exams/makeQuestionPaper` & `POST /api/exams/acceptAndSetQuestionPaper` -> `ResponseObjectModel`.
  - `POST /api/exams/questionPaperQuestionSheetDownload` & `POST /api/exams/questionPaperAnswerSheetDownload` -> `ResponseLinkObjectModel` (`link`).
  - **MySQL Tables (`001_aya_v1_reconcile.sql`):** `question_paper`, `question_paper_sections`, `question_paper_questions`, `question_bank`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* **Confirmed in `questions-of-question-paper-fragment.png`:** Section banner is solid dark red even when `ERROR - NONE` (!), mis-signaling an error state; checked grey checkboxes for MCQ options have weak contrast; `"Accept & Set"` vs `"Generate"` split across multiple hidden FABs and separate settings Activity.
  - *M3 Target:* Use M3 `primaryContainer` (or `errorContainer` strictly when `error != "NONE"`) for section summary headers; replace disabled checkboxes with a highlighted `"Answer: A"` badge; combine Section Setup + Live Question Preview + PDF Export into a 3-step M3 Stepper / 2-pane desktop paper studio with drag-and-drop question reordering.

---

## Screen 14.4 — `CreateEditViewQuestionPaperActivity`

- **Screen ID:** `14.4`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.examSection.questionBank.CreateEditViewQuestionPaperActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/14-question-bank-and-paper-builder/create-edit-view-question-paper.png`
- **Purpose & Navigation Path:** Paper generation trigger & global preference screen (`"Question paper settings"`), opened from `QuestionPaperGenerateActivity` when configuring whole-paper MCQ preference or triggering full regeneration.
- **UI Anatomy & Dialogs (`activity_create_edit_view_question_paper.xml`):**
  - Displays `Has outside questions` status/toggle, `Has multiple choice` toggle, `REGENERATE` button, `#fab_send`. Dialogs: `"Regenerating ...."` (`"Regenerate question paper"`), `"Creating new question paper"`.
- **Legacy API Contract & MySQL Tables:** `POST /api/exams/generateExamQuestions` (`select_id`, `is_practice_exam`, `type`, `has_multiple_choice`) -> `ResponseObjectModel`. Table: `question_paper`.
- **Material 3 UX Modernization Notes:** Fold this 2-control settings screen into an M3 `AlertDialog` / `ModalBottomSheet` directly inside the `Generated` tab so users never lose scroll position.

---

## Screen 14.5 — `CreateEditViewQuestionPaperSectionActivity`

- **Screen ID:** `14.5`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.examSection.questionBank.CreateEditViewQuestionPaperSectionActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/14-question-bank-and-paper-builder/create-edit-view-question-paper-section.png`
- **Purpose & Navigation Path:** Creates or deletes an exam paper section constraint block (`min_difficulty`, `max_difficulty`, `section_number`, `marks`, `time_needed`, `number_of_questions`, `has_multiple_choice`).
- **UI Anatomy & Validation (`activity_create_edit_view_question_paper_section.xml`):**
  - CheckBox `Has multiple choice`, `TextInputLayout`s: `#text_input_layout_section_number` (`max=1`), `#text_input_layout_min_difficulty` (`1..5`), `#text_input_layout_max_difficulty` (`1..5`, `>= min`), `#text_input_layout_marks`, `#text_input_layout_time_needed`, `#text_input_layout_number_of_questions`.
  - FABs: `#fab_send` (save/create) and `#fab_delete` (`"Delete question paper section"`).
- **Legacy API Contract & MySQL Tables:** `POST /api/exams/createRemoveQuestionPaperSection` (`type`, `select_id`, `is_practice_exam`, `min_difficulty`, `max_difficulty`, `number`, `has_multiple_choice`, `marks`, `time_needed`, `number_of_questions`, `question_paper_section_id`) -> `ResponseObjectModel`. Table: `question_paper_sections`.
- **Material 3 UX Modernization Notes:** Replace dual numeric difficulty inputs with an M3 `RangeSlider` (`1..5`), and show live matching question availability (`"42 questions available in bank matching filter"`) before saving.

---

## Screen 14.6 — `ExamPracticeQuestionSolutionPaperActivity`

- **Screen ID:** `14.6`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.desk.ExamPracticeQuestionSolutionPaperActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/14-question-bank-and-paper-builder/exam-practice-question-solution-paper.png`
- **Purpose & Navigation Path:** Full-screen PDF `WebView` launched from Practice Exam or Question Paper download tabs (`paper_link`, `is_question_paper`).
- **UI Anatomy & Defect:** Toolbar (`"Practice Question Paper"`) + full-screen `WebView` wrapping `paper_link` inside `drive.google.com/viewerng/viewer` — **broken on non-Drive URLs & deprecated Drive IDs** (`Google 404` rendered in capture).
- **Legacy API Contract:** Client PDF viewer (`exam_practice.question_paper_link`, `question_paper` links).
- **Material 3 UX Modernization Notes:** Stream PDFs via signed R2/Aya media URLs into a native PDF viewer with Print / Download / Offline Share actions.
