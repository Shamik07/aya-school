# Domain 24: Alumni Management

Covers alumni graduation year groups, batch/division directories, alumni chat-room provisioning, and ex-student verification applications.

---

## Domain Inventory & Capture Summary

| Screen ID | Artifact | Type | FQCN | Capture Status & Screenshot |
|---|---|---|---|---|
| `24.1` | `AlumniManagementActivity` | Activity (3 Tabs) | `in.thinktek.aayaa.ui.activity.viewpager.AlumniManagementActivity` | `captured` (host shell across `alumni-*.png`) |
| `24.2` | `AlumniManagementYearFragment` | Fragment (Tab 0) | `in.thinktek.aayaa.ui.fragment.alumniManagement.AlumniManagementYearFragment` | `captured` — `marketing/screenshots/android-atlas/24-alumni-management/alumni-year.png` |
| `24.3` | `AlumniManagementBatchFragment` | Fragment (Tab 1) | `in.thinktek.aayaa.ui.fragment.alumniManagement.AlumniManagementBatchFragment` | `captured` — `marketing/screenshots/android-atlas/24-alumni-management/alumni-batch.png` |
| `24.4` | `AlumniManagementApplicationsFragment` | Fragment (Tab 2) | `in.thinktek.aayaa.ui.fragment.alumniManagement.AlumniManagementApplicationsFragment` | `captured` — `marketing/screenshots/android-atlas/24-alumni-management/alumni-applications.png` |
| `24.5` | `CreateEditViewExStudentClassActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.alumniManagement.CreateEditViewExStudentClassActivity` | `captured` — `marketing/screenshots/android-atlas/24-alumni-management/create-edit-ex-student-class.png` |
| `24.6` | `CreateEditViewExStudentDivisionActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.alumniManagement.CreateEditViewExStudentDivisionActivity` | `captured` — `marketing/screenshots/android-atlas/24-alumni-management/create-edit-ex-student-division.png` |
| `24.7` | `CreateEditViewExStudentApplicationActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.alumniManagement.CreateEditViewExStudentApplicationActivity` | `captured` — `marketing/screenshots/android-atlas/24-alumni-management/create-edit-ex-student-application.png` |

---

## Global Role Permissions Matrix (Domain 24)

`AlumniManagementActivity` is exclusively wired for `SchoolAdmin` (via `nav_menu_school_admin_drawer.xml` `R.id.alumni_management`) and `Main` in `ViewPagerAlumniManagementAdapter`. Alumni (`ExStudent`) and `Guest` users submit applications via `GuestSchoolAlumniFragment` -> `CreateEditViewExStudentApplicationActivity(type="create")` (Domain 28).

| Role / Sub-Tier | `AlumniManagementActivity` (Year / Batch / Applications) | `CreateEditViewExStudentClassActivity` | `CreateEditViewExStudentDivisionActivity` | `CreateEditViewExStudentApplicationActivity` |
|---|---|---|---|---|
| `JuniorKids` | — | — | — | — |
| `Student` | — | — | — | — |
| `TeacherTypeA/B` | — | — | — | — |
| `GuardianTypeA/B/C` | — | — | — | — |
| `StaffTypeA/B/C/D` | — | — | — | — |
| `Principal` | — | — | — | — |
| `SchoolAdmin` | Full (3 Tabs) | Create / Edit / Delete | Create / Edit / Delete | View / Approve / Reject / Set Requirements |
| `Trustee` | — | — | — | — |
| `ExStudent` | — | — | — | Create Application (`type="create"` via Microsite) |
| `Guest` | — | — | — | Create Application (`type="create"` via Microsite) |
| `Main` | Full (3 Tabs) | Create / Edit / Delete | Create / Edit / Delete | View / Approve / Reject |

---

## Screen Specifications

### `24.1` `AlumniManagementActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.AlumniManagementActivity`
- **Capture Status:** `captured` (host shell across `alumni-year.png`, `alumni-batch.png`, `alumni-applications.png`)
- **Purpose & Navigation Path:** Three-tab alumni directory and verification console (`ViewPagerAlumniManagementAdapter`). Accessed via `SchoolAdmin` drawer `R.id.alumni_management`. Accepts `pager_position: Int` (0–2).
- **UI Anatomy:** `activity_base_1` (`Toolbar`, `TabLayout #tab_layout`, `ViewPager`, `NavigationView` drawer, `menu_assign_frag`). Tabs: `YEAR` (Tab 0), `BATCH` (Tab 1), `APPLICATIONS` (Tab 2).
- **Legacy API Contract:** Host delegates API calls to the 3 child fragments.
- **Material 3 UX Modernization Notes:** Merge `Year` and `Batch` into an expandable hierarchy (`Graduation Year -> Batches / Sections`) and show a pending verification count badge on the `Applications` tab.

### `24.2` `AlumniManagementYearFragment`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.alumniManagement.AlumniManagementYearFragment`
- **Screenshot:** `marketing/screenshots/android-atlas/24-alumni-management/alumni-year.png` (`captured`)
- **Purpose & Navigation Path:** Lists alumni graduation year cohorts (`ex_student_class`). FAB (`#fab_button_1`) opens `CreateEditViewExStudentClassActivity(type="create")`; tapping a row opens it for editing/viewing.
- **UI Anatomy:** `fragment_template_2` (`RecyclerView #recycler_view`, `#fab_button_1`, search menu `menu_just_search_white`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/exStudent/listOfExStudentClass` (`school_id`)
  - Response (`AlumniManagementYearObjectModel`): `school_years` (`List<AlumniManagementYearModel>`: `1:exStudentClassId`, `2:exStudentClassName`, `3:exStudentClassAbb`, `4:exStudentClassHasImage`, `5:exStudentClassImageLink`, `6:numberOfExStudents`, `7:numberOfExStudentDivisions`, `8:hasExStudentClassChatRoom`, `9:exStudentClassChatRoom`).
  - MySQL Tables: `ex_student_class`, `fixed_chat_ex_student_class`.
- **Material 3 UX Modernization Notes:** Show member count and active chat room indicators on clean M3 list cards; allow auto-promotion of graduating Grade 12 classes.

### `24.3` `AlumniManagementBatchFragment`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.alumniManagement.AlumniManagementBatchFragment`
- **Screenshot:** `marketing/screenshots/android-atlas/24-alumni-management/alumni-batch.png` (`captured`)
- **Purpose & Navigation Path:** Lists alumni batch divisions grouped under their parent graduation years (`ex_student_division`). FAB (`#fab_button_1`) opens `CreateEditViewExStudentDivisionActivity(type="create")`.
- **UI Anatomy:** `fragment_template_2` (`RecyclerView #recycler_view`, `#fab_button_1`, `menu_just_search_white`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/exStudent/listOfExStudentDivision` (`type`, `select_id`)
  - Response (`AlumniManagementBatchMainObjectModel`): `batches` (`AlumniManagementBatchObjectModel`).
  - MySQL Tables: `ex_student_division`, `fixed_chat_ex_student_division`.
- **Material 3 UX Modernization Notes:** Nest divisions under each Year detail view instead of maintaining a separate flat tab.

### `24.4` `AlumniManagementApplicationsFragment`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.alumniManagement.AlumniManagementApplicationsFragment`
- **Screenshot:** `marketing/screenshots/android-atlas/24-alumni-management/alumni-applications.png` (`captured`)
- **Purpose & Navigation Path:** Lists pending and processed alumni verification applications (`ExStudent` / `Guest` requests to join an alumni cohort). Tapping a row opens `CreateEditViewExStudentApplicationActivity`.
- **UI Anatomy:** `fragment_template_1` (`RecyclerView #recycler_view`, `menu_just_search_white`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/exStudent/listOfExStudentApplications` (`school_id`)
  - Response (`AlumniManagementApplicationsObjectModel`): `applications` (`List<AlumniManagementApplicationsModel>`: `1:exStudentApplicationId` .. `h:yearBatchTag`).
  - MySQL Tables: `ex_student_application`, `ex_student_application_approved`, `prime_ex_students`.
- **Material 3 UX Modernization Notes:** Provide one-tap `Approve` / `Reject` actions directly on pending application cards with optional rejection-reason dialog.

### `24.5` `CreateEditViewExStudentClassActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.alumniManagement.CreateEditViewExStudentClassActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/24-alumni-management/create-edit-ex-student-class.png` (`captured`)
- **Purpose & Navigation Path:** Create, edit, or delete an alumni graduation year cohort, optionally linked to an active school class for promotion (`is_promoted`) and a class-wide alumni chat room.
- **UI Anatomy:** `activity_create_edit_view_ex_student_class` (`menu_template`, `AlertDialog`).
  - Form Fields: `#check_box_has_image` (`"Year has image"`), `#edit_text_title`, `#edit_text_abb`, `#check_box_has_student_chat_room` (`"Has division wide student chat room"`), `#check_box_is_promoted` (`"Is promoted"`), `#button_select_class` (`"Select class"`), `#check_box_delete` (`"Delete year"`), `#fab_edit`, `#fab_send`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/exStudent/getIndividualExStudentClass` (`ex_student_class_id`) -> `IndividualExStudentClassObjectModel`
  - `POST /api/exStudent/createUpdateExStudentClass` (`type`, `school_class_id`, `ex_student_class_id`, `ex_student_class_name`, `ex_student_class_abb`, `has_ex_student_class_chat_room`, `ex_student_class_chat_room`, `is_promoted`, `is_deleted`, image/firebase params) -> `ResponseObjectModel`.
  - MySQL Tables: `ex_student_class`, `fixed_chat_ex_student_class`, `school_class`.
- **Material 3 UX Modernization Notes:** Replace checkbox `"Has division wide student chat room"` (mislabeled for Year) with an M3 `SwitchListTile` `"Enable cohort chat room"`.

### `24.6` `CreateEditViewExStudentDivisionActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.alumniManagement.CreateEditViewExStudentDivisionActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/24-alumni-management/create-edit-ex-student-division.png` (`captured`)
- **Purpose & Navigation Path:** Create, edit, or delete a specific alumni batch/section (`ex_student_division`) linked to a parent graduation year (`ex_student_class_id`).
- **UI Anatomy:** `activity_create_edit_view_ex_student_division` (`menu_template`, `AlertDialog`).
  - Form Fields: `#check_box_has_image` (`"Batch has image"`), `#edit_text_title`, `#edit_text_abb`, `#check_box_has_student_chat_room` (`"Has batch wide ex-student chat room"`), `#button_select_class` (`"Select year"`), `#check_box_delete` (`"Delete batch"`), `#fab_edit`, `#fab_send`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/exStudent/getIndividualExStudentDivision` -> `IndividualExStudentDivisionObjectModel`
  - `POST /api/exStudent/createUpdateExStudentDivision` -> `ResponseObjectModel`
  - MySQL Tables: `ex_student_division`, `fixed_chat_ex_student_division`.
- **Material 3 UX Modernization Notes:** Combine Year and Batch creation into a single wizard or nested sheet.

### `24.7` `CreateEditViewExStudentApplicationActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.alumniManagement.CreateEditViewExStudentApplicationActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/24-alumni-management/create-edit-ex-student-application.png` (`captured`)
- **Purpose & Navigation Path:** Dual-purpose screen: (1) `Guest`/`ExStudent` submits proof of graduation from `GuestSchoolAlumniFragment`, and (2) `SchoolAdmin` configures alumni verification requirements (`requirements_title`, `requirements_description`) or approves/rejects an applicant.
- **UI Anatomy:** `activity_create_edit_view_ex_student_application` (`menu_template`, `AlertDialog`).
  - Form Fields: `#text_input_edit_text_requirements_title` (max 150), `#text_input_edit_text_requirements_description` (max 500), `#check_box_has_image`, `#check_box_has_text`, `#text_input_edit_text_title`, `#button_select_class`, `#button_select_division`, `#text_input_edit_text_reply_title`, `#button_accept` (`"Accept"`), `#button_reject` (`"Reject"`), `#fab_edit`, `#fab_send`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/exStudent/exStudentApplicationRequirements` (`guest_school_id`) -> `ExStudentApplicationRequirementsObjectModel`
  - `POST /api/exStudent/createExStudentApplication` (`type`, `text`, `guest_school_id`, `has_image`, `has_text`, `image_link`, `ex_student_class_id`, `ex_student_division_id`) -> `ResponseObjectModel`
  - `POST /api/exStudent/approveRejectExStudentApplication` (`ex_student_application_id`, `is_approved`, `reason_rejected`) -> `ResponseObjectModel`
  - MySQL Tables: `ex_student_application`, `ex_student_application_approved`, `prime_ex_students`, `guest_alumni_ex_student`.
- **Material 3 UX Modernization Notes:** Separate "Configure Alumni Verification Requirements" (School Admin settings) from "Review Alumni Application" and "Apply for Alumni Access" into distinct, focused views.
