# 10 — Lesson Plans (`10-lesson-plans`)

Curriculum-aligned teacher lesson plan authoring and peer/admin review workflows: subject discovery (`LessonPlanQuestionBankSubjectsFragment`), chapter drill-down (`LessonPlanReviewChapterListActivity`), lesson plan lists (`LessonPlanListActivity`), multi-page slide/note viewer (`LessonPlanPagesListActivity`), and metadata + page editors (`CreateEditViewLessonPlanActivity`, `CreateEditViewLessonPlanPageActivity`). Covers **5 Activities**, **1 Fragment**, and **1 ViewPagerAdapter** (`ViewPagerLibraryAdapter` shared entry).

---

## Domain Navigation & Wiring

```
MainActivity (Teacher / Principal / SchoolAdmin drawer -> "Library" -> LibraryActivity)
 └── LibraryActivity (ViewPagerLibraryAdapter, "Lesson Plans" tab)
      └── LessonPlanQuestionBankSubjectsFragment (is_question_bank = 0)
           └── Tap Subject ──▶ LessonPlanReviewChapterListActivity (subject_id, is_review)
                                └── Tap Chapter ──▶ LessonPlanListActivity (type, select_id = chapter_id)
                                                     ├── Tap Lesson Plan ──▶ LessonPlanPagesListActivity (lesson_plan_id, is_creator)
                                                     │                        ├── Tap Page ──▶ CreateEditViewLessonPlanPageActivity
                                                     │                        └── FAB (+)  ──▶ CreateEditViewLessonPlanPageActivity (create)
                                                     └── FAB (+) / Edit ──▶ CreateEditViewLessonPlanActivity

Direct Teacher Session Shortcut:
 CreateEditViewSessionActivity ("View Lesson Plans" button) ──▶ LessonPlanListActivity
```

---

## 11-Role + Staff-Tier Permissions Matrix (Domain Summary)

| Role / Tier | Lesson Plan Access | Create / Edit / Publish |
|---|---|---|
| `TeacherTypeA`, `TeacherTypeB` | Browse public & school lesson plans via `LibraryActivity` / `CreateEditViewSessionActivity` | Full CRUD on own lesson plans & pages (`is_creator == 1`), toggle `is_public` |
| `SchoolAdmin`, `Principal` | Full school-wide lesson plan review (`LessonPlanReviewChapterListActivity`, `LessonPlanListActivity`) | Inspect, review, moderate, and author school plans |
| `Trustee` | Read-only via `LibraryActivity` (when enabled) | No |
| `MaleStudentSr`, `FemaleStudentSr`, `GuardianTypeA`, `GuardianTypeB`, `JuniorKids` | View shared/public lesson plans linked from subjects/sessions (`is_creator == 0`, read-only) | No |
| `StaffTypeA`–`D`, `ExStudentMale/Female`, `Guest`, `Main` | `Main` may moderate global public plans; others hidden | `Main` only |

---

## Activities (5)

### 1. `LessonPlanReviewChapterListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.lessonPlanReview.LessonPlanReviewChapterListActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/10-lesson-plans/lesson-plan-review-chapters.png`
- **Layout XML:** `activity_base_1_list`
- **Intent Extras:** `activity_title` (`String`), `type` (`String`), `subject_id` (`Int`), `is_review` (`Int`)
- **Purpose & User Intent:** Lists curriculum chapters under a chosen subject, showing how many lesson plans exist per chapter so teachers/reviewers can drill into chapter lesson plans.
- **UI Anatomy:** Toolbar with subject title, `SearchView`, `SwipeRefreshLayout` + `RecyclerView` chapter cards (chapter number/index, title, description, lesson plan count badge). Tapping a chapter launches `LessonPlanListActivity`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/lessonPlan/listOfChapters` (`subject_id`, `is_review`) -> `LessonPlanReviewChaptersModel` (`chapterId`, `chapterName`, `chapterDescription`, `lessonPlanCount`)
  - Tables: `chapters`, `lesson_plans`
- **Material 3 UX Modernization Notes:** Show completion progress bars per chapter and add an `"All Subject Plans"` view so teachers don't have to click through chapters one by one.

---

### 2. `LessonPlanListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.lessonPlanReview.LessonPlanListActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/10-lesson-plans/lesson-plan-list.png`
- **Layout XML:** `activity_base_2_list`
- **Intent Extras:** `activity_title` (`String`), `type` (`String`), `select_id` (`Int`: chapter ID or session/subject ID)
- **Purpose & User Intent:** Displays lesson plans for a chapter or session, allowing teachers to inspect pages or create a new lesson plan.
- **UI Anatomy:** `Toolbar`, `SearchView`, `RecyclerView` listing lesson plan cards (title, author monogram/name, `is_public` badge, page count, created date), `fab_button_1` (Back), and `fab_button_2` (`+` -> `CreateEditViewLessonPlanActivity`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/lessonPlan/listOfLessonPlans` (`type`, `select_id`) -> `LessonPlanListModel` (`1`..`b`: lessonPlanId, title, subjectTitle, chapterTitle, isPublic, isCreator, createdByName, createdDate, numberOfPages)
  - Tables: `lesson_plans`, `lesson_plan_pages`
- **Material 3 UX Modernization Notes:** Remove the redundant bottom-left `fab_button_1` Back FAB (the top app bar already has Back navigation) and add a `"Duplicate as Template"` quick action.

---

### 3. `LessonPlanPagesListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.lessonPlanReview.LessonPlanPagesListActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/10-lesson-plans/lesson-plan-pages-list.png`
- **Layout XML:** `activity_base_1_list`
- **Intent Extras:** `activity_title` (`String`), `is_creator` (`Int`, `0` | `1`), `lesson_plan_id` (`Int`)
- **Purpose & User Intent:** Multi-page content outline of a single lesson plan; renders sequential rich text and image slides and lets creators add or edit pages.
- **UI Anatomy:** `Toolbar`, `SearchView`, `SwipeRefreshLayout` + `RecyclerView` displaying page cards (page number, text preview, thumbnail image if `has_image == 1`), plus `+` FAB (shown when `is_creator == 1`) launching `CreateEditViewLessonPlanPageActivity`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/lessonPlan/listOfLessonPlanPages` (`lesson_plan_id`) -> `LessonPlanPagesListModel` (`1`..`7`: lessonPlanPageId, lessonPlanId, hasImage, imageLink, hasText, text, pageNumber)
  - Tables: `lesson_plan_pages`, `lesson_plans`
- **Material 3 UX Modernization Notes:** Provide a swipeable horizontal slide-deck reader mode (`HorizontalPager`) + Markdown/rich-text formatting rather than flat list items of text + raw image.

---

### 4. `CreateEditViewLessonPlanActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.lessonPlan.CreateEditViewLessonPlanActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/10-lesson-plans/create-edit-lesson-plan.png`
- **Layout XML:** `activity_create_edit_view_lesson_plan`
- **Intent Extras:** `type` (`"create"` | `"view"` | `"edit"`), `lesson_plan_id` (`Int`), `activity_title` (`String`)
- **Purpose & User Intent:** Create, view, edit, or soft-delete a lesson plan's curriculum mapping and visibility settings.
- **UI Anatomy & Form Fields:**
  - `check_box_is_public` (`Make Public?`), `check_box_is_deleted`
  - `edit_text_lesson_plan_title`
  - Curriculum selectors: `button_select_subject` (`card_view_subject`), `button_select_chapter` (`card_view_chapter` -> `SelectActivity`)
  - `card_view_created_by` metadata + `fab_edit` + `fab_send`
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/lessonPlan/getIndividualLessonPlan` (`lesson_plan_id`) -> `IndividualLessonPlanModel`
  - `POST /api/lessonPlan/createUpdateLessonPlan` (`lesson_plan_id`, `title`, `subject_id`, `chapter_id`, `is_public`, `is_deleted`) -> `ResponseLessonPlanModel`
  - Tables: `lesson_plans` (`lesson_plan_id`, `title`, `subject_id`, `chapter_id`, `school_id`, `is_deleted`, `is_public`, `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`)
- **Material 3 UX Modernization Notes:** Allow creating the initial page inline instead of saving an empty plan header and navigating separately to add pages.

---

### 5. `CreateEditViewLessonPlanPageActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.lessonPlan.CreateEditViewLessonPlanPageActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/10-lesson-plans/create-edit-lesson-plan-page.png`
- **Layout XML:** `activity_create_edit_view_lesson_plan_page`
- **Intent Extras:** `type` (`"create"` | `"view"` | `"edit"`), `lesson_plan_id` (`Int`), `lesson_plan_page_id` (`Int`), `has_image` (`Int`), `image_link` (`String`), `has_text` (`Int`), `text` (`String`), `is_deleted` (`Int`), `is_creator` (`Int`)
- **Purpose & User Intent:** Edit an individual page (text body + optional diagram/photo) inside a lesson plan. *(Note from Domain `05`: `CreateEditViewStudentEmployeeDocumentActivity` is a dead 0-ref copy-paste clone of this Activity and its layout!)*
- **UI Anatomy & Form Fields:**
  - Image block: `check_box_has_image`, `image_view_lesson_plan_page`, crop/upload controls (`ImageCropResultActivity`)
  - Text block: `check_box_has_text`, `edit_text_lesson_plan_page_text`
  - `check_box_is_deleted`, `fab_edit`, `fab_send`
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/lessonPlan/createUpdateLessonPlanPage` (`lesson_plan_id`, `lesson_plan_page_id`, `has_image`, `image`, `has_text`, `text`, `is_deleted`) -> `ResponseLessonPlanModel`
  - Tables: `lesson_plan_pages` (`lesson_plan_page_id`, `lesson_plan_id`, `has_image`, `image_link`, `has_text`, `text`, `is_deleted`, `date_created`, `date_modified`)
- **Material 3 UX Modernization Notes:** Merge Lesson Plan metadata + drag-reorderable Page Editor into a single rich document composer with PDF/image slide import.

---

## Fragments (1)

| # | Fragment FQCN | Layout XML & Args | Capture Status & Usage | API & `@SerializedName` Model Fields |
|---|---|---|---|---|
| **1** | `in.thinktek.aayaa.ui.fragment.library.LessonPlanQuestionBankSubjectsFragment` | `fragment_template_1` (`is_question_bank`: `0` for Lesson Plans, `1` for Question Bank) | `captured` — `lesson-plan-subjects-frag.png` (hosted inside `LibraryActivity` `"Lesson Plans"` tab) | `POST /api/subjects/listOfSubjects` / `lessonPlan/listOfSubjects` -> `LessonPlanQuestionBankSubjectsModel` (`subjectId`, `subjectTitle`, `subjectAbb`, `hasImage`, `imageLink`, `lessonPlanCount`) |
