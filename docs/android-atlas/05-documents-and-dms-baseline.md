# 05 — Documents & DMS Baseline (`05-documents-and-dms-baseline`)

Student and employee document attachment module and baseline DMS schema mapping. Covers **3 Activities**, **1 Fragment** (`SingleImageDialogFragment`), and **2 `createEditView/` classes** — including two critical legacy codebase defects discovered during audit (`manifest_omitted_unwired` on `CreateEditViewDocumentActivity` and a dead copy-paste clone in `CreateEditViewStudentEmployeeDocumentActivity`).

---

## Domain Navigation & Wiring Audit

```
SchoolUsersStudentsFragment / CreateEditViewManageUsers* (Student/Teacher/Staff/Principal)
 └── EmployeeStudentDocumentsListActivity (student or employee docs list)
      ├── Tap document link / image ──▶ SingleImageDialogFragment (or external PDF / WebActivity)
      └── Tap "+" FAB / Edit item   ──▶ CreateEditViewDocumentActivity  [CRASHES: NOT IN AndroidManifest.xml!]

Unreferenced dead clone in manifest:
 └── CreateEditViewStudentEmployeeDocumentActivity (0 incoming Java refs; actually clones LessonPlanPage UI!)
```

---

## Activities & Fragments

### 1. `EmployeeStudentDocumentsListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.EmployeeStudentDocumentsListActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/05-documents-and-dms-baseline/documents-list-student.png`
- **Layout XML:** `activity_base_1_list` (`Toolbar` + `SearchView` + `SwipeRefreshLayout` + `RecyclerView` + `FloatingActionButton` `fab_button_1`)
- **Intent Extras:**
  - `activity_title` (`String`)
  - `document_user_id` (`Int` — `student_id` or employee account ID)
  - `is_student` (`Int` — `1` for student documents, `0` for employee documents)
  - `user_name` (`String`)
- **Purpose & User Intent:** Lists uploaded documents (ID proofs, transfer certificates, medical records, appointment letters) attached to a specific student or employee profile.
- **11-Role + Staff-Tier Permissions Matrix:**

| Role | View | Upload / Edit / Delete | Notes |
|---|---|---|---|
| `SchoolAdmin`, `Principal`, `Trustee` | Yes (school users) | Intended (`fab_button_1` crashes in legacy APK because `CreateEditViewDocumentActivity` is omitted from `AndroidManifest.xml`) | Entry via `SchoolUsersStudentsFragment` / employee detail |
| `TeacherTypeA/B`, `StaffTypeA-D` | Own / assigned | Blocked in legacy APK by omitted manifest activity | Read-only list works |
| `Student`, `GuardianTypeA/B/C`, `JuniorKids`, `ExStudent`, `Guest` | No (or self-profile only when launched) | No | Not exposed in student/guardian/guest drawers |
| `Main` | Yes | Blocked by omitted manifest activity | Platform-level inspection |

- **UI Anatomy:**
  - Toolbar with back arrow, `activity_title` (`"Student Documents"`), and `SearchView` filter.
  - Card items displaying document title (`2`), large preview image area (note: renders a large blank white container above the date/description when image fails or is a non-image URL), timestamp (`6`), and description (`3`).
  - Bottom-right `+` FAB (`fab_button_1`) attempts to start `CreateEditViewDocumentActivity` (`ActivityNotFoundException` in legacy manifest!).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/document/listOfDocuments` (params: `document_user_id`, `is_student`) -> `DocumentsObjectModel` (`documents`: `List<DocumentsModel>`, `error_message`: `String`, `error`: `boolean`).
  - `DocumentsModel` `@SerializedName`: `1` (`documentId`: `int`), `2` (`title`: `String`), `3` (`description`: `String`), `4` (`link`: `String`), `5` (`documentUserId`: `int`), `6` (`dateCreated`: `String`).
  - Unused sibling endpoint in `AppConstants`: `POST /api/document/studentListDocument` (`used=false`).
  - **MySQL Schema Note:** `00_baseline_structure.sql` omitted legacy `student_documents` entirely; `stacks/db/mysql/migrations/001_aya_v1_reconcile.sql` (`line 135`) reconciles `student_documents` (`student_document_id`, `student_id`, `has_text`, `text`, `has_image`, `image_link`, `has_document`, `document_link`, `is_deleted`, `date_created`, `date_modified`), and `stacks/db/mysql/migrations/002_aya_dms.sql` introduces the modern Unified DMS tables:
    - `dms_folders` (`folder_id`, `school_id`, `parent_folder_id`, `school_class_id`, `school_div_id`, `name`, `category`, `visibility_scope`, `created_by_prime_id`, `is_deleted`, `created_at`, `updated_at`)
    - `dms_documents` (`document_id`, `school_id`, `folder_id`, `school_class_id`, `school_div_id`, `title`, `description`, `category`, `visibility_scope`, `current_version_id`, `version_count`, `created_by_user_id`, `created_by_prime_id`, `created_by_role`, `is_deleted`, `deleted_at`, `created_at`, `updated_at`)
    - `dms_document_versions` (`version_id`, `document_id`, `school_id`, `version_number`, `storage_driver` `local|s3`, `storage_key`, `original_filename`, `mime_type`, `byte_size`, `sha256_checksum`, `uploaded_by_user_id`, `uploaded_by_prime_id`, `created_at`)
- **Material 3 UX Modernization Notes:** Collapse the oversized white preview container into a compact file-type thumbnail chip (`PDF`, `JPG`, `DOCX`, byte size, SHA-256 verified badge), connect to `dms_documents` + `dms_document_versions` for version history and folder scoping (`school`/`staff`/`class`/`division`/`student`/`guardian`/`private`), and fix the missing upload screen route.

---

### 2. `CreateEditViewDocumentActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewDocumentActivity`
- **Capture Status:** `manifest_omitted_unwired` (Activity class exists in Java and is referenced by `EmployeeStudentDocumentsListActivity`, but `<activity>` is **missing from `AndroidManifest.xml`** — launching it throws `ActivityNotFoundException` at runtime).
- **Layout XML:** `activity_create_edit_view_document`
- **Intent Extras:** `type` (`"create"` | `"edit"`), `document_user_id` (`Int`), `is_student` (`Int`), `document_id` (`Int`), `activity_title` (`String`)
- **Purpose & User Intent:** Intended form to upload a PDF/document file to Firebase Storage, view it in an embedded Google Docs `WebView`, and save metadata (`title`, `description`, `link`, `is_deleted`) against a student or employee.
- **Permissions Matrix:** Same intended permissions as `EmployeeStudentDocumentsListActivity` (`SchoolAdmin`, `Principal`, `Main`, or `TeacherTypeA/B`), currently unreachable in the Android APK due to missing manifest registration.
- **UI Anatomy & Validation Rules (from `activity_create_edit_view_document` + Java source):**
  - `edit_text_title` (`hint: "Enter document title ..."`, `textMultiLine|textCapSentences`; required)
  - `edit_text_description` (`hint: "Enter document description ..."`, `textMultiLine|textCapSentences`)
  - `check_box_document_uploaded` (`text: "Assignment paper uploaded"` — legacy copy-paste string from Assignments!)
  - `text_view_document_paper_link` (`"Assignment paper link - "`), `button_select_document_paper_link` (`"Select document paper link"` -> opens file picker, validates `FILE_SIZE_LIMIT`, uploads to Firebase Storage)
  - `square_layout_document_paper` -> `web_view_document_paper` (`GOOGLE_DOCS_URL_PATH` + `link` preview)
  - `check_box_delete` (`"Delete document"`), `Created by` footer card, FABs: `fab_edit`, `fab_send`, `fab_notify`, `fab_list_of_students` (additional unused Assignment copy-paste FABs in XML).
- **Legacy API Contract & MySQL Tables:**
  - Fetch (`edit`): `POST /api/document/getIndividualDocument` (`document_id`) -> `IndividualDocumentObjectModel.individual_document` (`IndividualDocumentModel`: `1` `documentId`, `2` `isDeleted`, `3` `title`, `4` `description`, `5` `link`, `6` `documentUserId`, `7..b` creator details, `c` `dateCreated`, `d` `dateModified`, `e` `isCreator`).
  - Save: `POST /api/document/createUpdateDocument` (`type`, `document_id`, `document_user_id`, `is_student`, `title`, `description`, `link`, `is_deleted`) -> `ResponseObjectModel`.
  - Tables: `student_documents` (`001_aya_v1_reconcile.sql`), target modern `dms_documents` + `dms_document_versions` (`002_aya_dms.sql`).
- **Material 3 UX Modernization Notes:** Register/replace cleanly with a Unified DMS Upload sheet supporting multi-part upload straight to Aya's `local`/`s3` backend (`dms_document_versions`) instead of Firebase Storage + external `docs.google.com/viewer` WebView (which leaks private student PII URLs to a third-party viewer), and strip orphaned `"Assignment paper"` labels and `fab_list_of_students`/`fab_notify` copy-paste artifacts.

---

### 3. `CreateEditViewStudentEmployeeDocumentActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.manageUsers.CreateEditViewStudentEmployeeDocumentActivity`
- **Capture Status:** `captured` (`incomingJavaRefs=0`, dead clone registered in `AndroidManifest.xml`)
- **Screenshot:** `marketing/screenshots/android-atlas/05-documents-and-dms-baseline/create-edit-student-employee-document.png`
- **Layout XML:** `activity_create_edit_view_lesson_plan_page`
- **Intent Extras:** `type`, `lesson_plan_id` (`Int`), `lesson_plan_page_id` (`Int`), `has_image` (`Int`), `image_link` (`String`), `has_text` (`Int`), `text` (`String`), `is_deleted` (`Int`), `is_creator` (`Int`)
- **Purpose & User Intent:** Unreferenced copy-paste artifact of `CreateEditViewLessonPlanPageActivity`. Even though it sits under `createEditView/manageUsers/` and declares Student/Employee Document in its class name, its runtime screen title (`"Create a lesson plan page"`), widgets (`Page has image`, `Page has text`), intent extras (`lesson_plan_id`, `lesson_plan_page_id`), and API route are 100% identical to Lesson Plan Pages.
- **Permissions Matrix:** Registered in `AndroidManifest.xml` with 0 incoming Java callers (`incomingJavaRefs = 0`); unreachable via normal app navigation.
- **UI Anatomy:** Toolbar `"Create a lesson plan page"`, checkboxes `Page has image` and `Page has text` revealing image upload card (`ImageCropResultActivity`) and rich text box, plus `fab_send`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/lessonPlan/createUpdateLessonPlanPage` (`type`, `lesson_plan_id`, `has_text`, `text`, `image_link`, `has_image`, `is_deleted`, `lesson_plan_page_id`) -> `ResponseObjectModel`.
  - Table: `lesson_plan_pages` (not documents!).
- **Material 3 UX Modernization Notes:** Delete this dead duplicate class during migration and route all student/employee/school documents through the Unified DMS flow (`dms_folders`, `dms_documents`, `dms_document_versions`).

---

### 4. `SingleImageDialogFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.SingleImageDialogFragment`
- **Capture Status:** `requires_extras` (DialogFragment opened inline from list item image taps)
- **Layout XML:** `fragment_image_slider` (`ViewPager` + `lbl_count` + `title` + `date`)
- **Bundle Args:** `image` (`String` URL), `name` (`String`), `date` (`String`)
- **Purpose & User Intent:** Full-screen dark modal (`Theme_Black_NoTitleBar_Fullscreen`) displaying a single attached image with title and timestamp overlay when tapping an image card across Documents, Notices, Assignments, or Profile galleries.
- **Permissions Matrix:** Same as parent host screen (any role viewing an image attachment).
- **UI Anatomy:** Single-page `ViewPager` (`MyViewPagerAdapter`) loading URL via `Glide` (`DiskCacheStrategy.ALL`), bottom metadata overlay (`title`, `date`).
- **Legacy API Contract & MySQL Tables:** None (consumes URL already returned in parent list item).
- **Material 3 UX Modernization Notes:** Add pinch-to-zoom (`PhotoView` / Compose `pointerInput` zoom), share/download actions, and graceful support for PDF/non-image mime previews in Unified DMS.
