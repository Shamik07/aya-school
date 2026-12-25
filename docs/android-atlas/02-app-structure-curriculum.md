# 02 — App Structure & Curriculum Hierarchy (`02-app-structure-curriculum`)

Global curriculum taxonomy managed by the platform `Main` (super-admin) role and exposed to schools as offered courses (`CoursesListOfferedBySchoolActivity`). Covers **9 Activities**, **7 Fragments**, **1 ViewPagerAdapter** (`ViewPagerAppStructureAdapter`), and **7 `createEditView/appStructure/` forms**.

> **Cross-cutting Legacy Note:** Every `CreateEditAppStructure*` form is locked to `USER_SUB_ACCOUNT_TYPE == "Main"` only via its parent `AppStructureActivity` tab shell, supports toggleable edit mode via `fab_edit` + `fab_send`, and renders `edit_text_abb` (`textPersonName`) + `check_box_has_image` + `check_box_delete` + `Created by` footer card. In `Edit` mode, Activities prepend `"Edit - "` to `activity_title` (producing `"Edit - Edit Subject"`, etc. when callers pass `"Edit ..."`). Notice also the bottom-left `fab_edit` overlaps the parent selector circle badge at the bottom of scroll cards.

---

## Domain Navigation & Hierarchy

```
MainActivity (Main super-admin drawer -> "App Structure")
 └── AppStructureActivity (ViewPagerAppStructureAdapter, 7 tabs)
      ├── Tab 0: AppStructureStreamFragment        ──▶ CreateEditAppStructureStreamActivity
      ├── Tab 1: AppStructureCoursesFragment       ──▶ CreateEditAppStructureCoursesActivity
      ├── Tab 2: AppStructureCourseYearFragment    ──▶ CreateEditAppStructureCourseYearActivity
      ├── Tab 3: AppStructureCourseSemFragment     ──▶ CreateEditAppStructureCourseSemActivity
      ├── Tab 4: AppStructureCourseUnitFragment    ──▶ CreateEditAppStructureCourseUnitActivity
      ├── Tab 5: AppStructureSubjectFragment       ──▶ CreateEditAppStructureSubjectActivity
      └── Tab 6: AppStructureChaptersFragment      ──▶ CreateEditAppStructureChaptersActivity

MainActivity (Guest / SchoolAdmin drawer -> "Courses offered")
 └── CoursesListOfferedBySchoolActivity            ──▶ CreateEditViewGuestSchoolCoursesOfferedActivity (domain `28-guest-school-microsites.md`)
```

---

## Activities & Fragments

### 1. `AppStructureActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.AppStructureActivity`
- **Capture Status:** `captured` (all 7 tabs captured; see per-tab fragments below)
- **Layout XML:** `activity_base_1` (`DrawerLayout` + `CoordinatorLayout` + `AppBarLayout` + `Toolbar` + scrollable `TabLayout` + `ViewPager`)
- **Adapter:** `ViewPagerAppStructureAdapter` (`FragmentPagerAdapter`)
- **Intent Extras:** `pager_position` (`Int`, optional initial tab `0..6`)
- **Purpose & User Intent:** Root 7-tab workspace for global curriculum taxonomy CRUD (`Stream` -> `Courses` -> `Course Year` -> `Course Sem` -> `Course Unit` -> `Subject` -> `Chapters`).
- **11-Role + Staff-Tier Permissions Matrix:**

| Role | View | Create / Edit / Delete | Notes |
|---|---|---|---|
| `Main` | Yes (7 tabs) | Yes | Only permitted role; `ViewPagerAppStructureAdapter.getItem()` switches on `"Main"` and `AppStructureActivity.onCreate()` restarts app on `default:` |
| `SchoolAdmin`, `Principal`, `Trustee`, `TeacherTypeA/B`, `StaffTypeA-D`, `JuniorKids`, `Student`, `GuardianTypeA/B/C`, `ExStudent`, `Guest` | No | No | Hard role guard triggers `ACTION_MAIN` / launch intent restart |

- **UI Anatomy:** Toolbar title `"App Structure"`, search action (`SearchView` delegated to active fragment), 7 tabs (`Stream`, `Courses`, `Course Year`, `Course Sem`, `Course Unit`, `Subject`, `Chapters`), shared navigation drawer (`NavigationView`).
- **Legacy API Contract & MySQL Tables:** Container delegates API calls to each tab's service; tables touched across the hierarchy: `stream`, `stream_schools`, `courses`, `courses_offered_by_schools`, `course_year`, `course_sem`, `course_unit`, `subjects`, `subject_course_sem`, `subject_course_unit`, `chapters`, `exam_practice_chapters`.
- **Material 3 UX Modernization Notes:** Replace 7 horizontal text tabs in a `ViewPager` with a master-detail breadcrumb tree (Tree / Cascading Column Inspector in Web/Desktop, Stepper/Drill-down list on mobile) so admins don't hunt across 7 sibling lists without parent filtering.

---

### 2. Tab 0 — `AppStructureStreamFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.appStructure.AppStructureStreamFragment`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/app-structure-stream.png`
- **Layout XML:** `fragment_template_2` (`SwipeRefreshLayout` + `RecyclerView` + empty-state `image_view_instruct` / `text_view_instruct` + FAB)
- **Purpose & User Intent:** Lists top-level academic streams (e.g., `K12`, `Engineering`, `MBA`). Tapping a row opens `CreateEditAppStructureStreamActivity` in `edit` mode; tapping `+` FAB opens it in `create` mode.
- **Permissions:** `Main` only (view + create/edit/delete).
- **UI Anatomy:**
  - List row: circular monogram/image (`stream_abb` / `stream_image_link`), Stream title (`stream_title`), subtitle showing school count (`number_of_schools`), creator name (`created_by_user_name`).
  - Toolbar search filters locally via `AppFlexibleAdapter`; pull-to-refresh forces API sync; FAB launches create form.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/stream/appStructureListOfStreams` -> `AppStructureStreamsObjectModel` (`app_structure_streams`: `List<AppStructureStreamsModel>`, `error_message`: `String`, `error`: `boolean`).
  - `AppStructureStreamsModel` `@SerializedName`: `1` (`streamId`: `int`), `2` (`streamTitle`: `String`), `3` (`streamDescription`: `String`), `4` (`streamAbb`: `String`), `5` (`streamHasImage`: `int`), `6` (`streamImageLink`: `String`), `7` (`isDeleted`: `int`), `8` (`createdByUserName`: `String`), `9` (`numberOfSchools`: `int`).
  - Tables: `stream`, `stream_schools`.
- **Material 3 UX Modernization Notes:** Show active-school count chip and tap-to-drill into `Courses` filtered by `stream_id`.

---

### 3. Tab 1 — `AppStructureCoursesFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.appStructure.AppStructureCoursesFragment`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/app-structure-courses.png`
- **Layout XML:** `fragment_template_2`
- **Purpose & User Intent:** Lists global courses (e.g., `SSC`, `HSC-Science`, `EXTC`) linked to streams.
- **Permissions:** `Main` only.
- **UI Anatomy:** Circular monogram/image, course title, stream title (`a`), years badge (`7` `numberOfYears`), school count (`c`), creator (`b`), `+` FAB.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/course/appStructureListOfCourses` -> `AppStructureCoursesObjectModel` (`app_structure_courses`: `List<AppStructureCoursesModel>`).
  - `AppStructureCoursesModel` `@SerializedName`: `1` (`courseId`: `int`), `2` (`courseTitle`: `String`), `3` (`courseDescription`: `String`), `4` (`courseAbb`: `String`), `5` (`courseHasImage`: `int`), `6` (`courseImageLink`: `String`), `7` (`numberOfYears`: `int`), `a` (`streamTitle`: `String`), `b` (`createdByUserName`: `String`), `c` (`numberOfSchools`: `String`).
  - Tables: `courses`, `stream`.
- **Material 3 UX Modernization Notes:** Fix `numberOfSchools` type inconsistency (`String` here vs `int` on `StreamsModel`); add stream filter chips at top.

---

### 4. Tab 2 — `AppStructureCourseYearFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.appStructure.AppStructureCourseYearFragment`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/app-structure-course-year.png`
- **Layout XML:** `fragment_template_2`
- **Purpose & User Intent:** Lists academic years/grades within courses (`Grade 10`, `FY B.Tech`, etc.).
- **Permissions:** `Main` only.
- **UI Anatomy:** Circular monogram (`RD` + numeric sub-badge showing `course_year_id` / semesters), title, `"Course - <courseTitle>"` subtitle, `+` FAB.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/course/appStructureListOfCourseYears` -> `AppStructureCourseYearsObjectModel` (`app_structure_course_years`: `List<AppStructureCourseYearsModel>`).
  - `AppStructureCourseYearsModel` `@SerializedName`: `1` (`courseYearId`: `int`), `2` (`courseYearTitle`: `String`), `3` (`courseYearDescription`: `String`), `4` (`courseYearAbb`: `String`), `5` (`courseYearHasImage`: `int`), `6` (`courseYearImageLink`: `String`), `7` (`isDeleted`: `int`), `8` (`courseNumberOfSems`: `String`), `9` (`courseTitle`: `String`), `a` (`createdByUserName`: `String`).
  - Tables: `course_year`, `courses`.
- **Material 3 UX Modernization Notes:** Group rows under sticky `Course` headers or drill directly from `Courses`.

---

### 5. Tab 3 — `AppStructureCourseSemFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.appStructure.AppStructureCourseSemFragment`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/app-structure-course-sem.png`
- **Layout XML:** `fragment_template_2`
- **Purpose & User Intent:** Lists semesters/terms inside a `Course Year`.
- **Permissions:** `Main` only.
- **UI Anatomy:** Circular badge, semester title, parent `Course` & `Course Year`, unit count (`c`), `+` FAB.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/course/appStructureListOfCourseSems` -> `AppStructureCourseSemsObjectModel` (`app_structure_course_sems`: `List<AppStructureCourseSemsModel>`).
  - `AppStructureCourseSemsModel` `@SerializedName`: `1` (`courseSemId`: `int`), `2` (`courseSemTitle`: `String`), `3` (`courseSemDescription`: `String`), `4` (`courseSemAbb`: `String`), `5` (`courseSemHasImage`: `int`), `6` (`courseSemImageLink`: `String`), `7` (`isDeleted`: `int`), `8` (`courseYearId`: `int`), `9` (`courseYearTitle`: `String`), `a` (`courseId`: `int`), `b` (`courseTitle`: `String`), `c` (`semNumberOfUnits`: `int`), `d` (`createdByUserName`: `String`).
  - Tables: `course_sem`, `course_year`, `courses`.
- **Material 3 UX Modernization Notes:** Surface `"Set Current Sem"` bulk toggle inline rather than keeping `course/setCurrentCourseYearCourseSem` orphaned on backend.

---

### 6. Tab 4 — `AppStructureCourseUnitFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.appStructure.AppStructureCourseUnitFragment`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/app-structure-course-unit.png`
- **Layout XML:** `fragment_template_2`
- **Purpose & User Intent:** Lists sub-semester units/quarters under a `Course Sem`.
- **Permissions:** `Main` only.
- **UI Anatomy:** Circular badge, unit title, parent `Course Sem` (`8`) and `Course Year` (`9`), creator (`a`), `+` FAB.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/course/appStructureListOfCourseUnits` -> `AppStructureCourseUnitsObjectModel` (`app_structure_course_units`: `List<AppStructureCourseUnitsModel>`).
  - `AppStructureCourseUnitsModel` `@SerializedName`: `1` (`courseUnitId`: `int`), `2` (`courseUnitTitle`: `String`), `3` (`courseUnitDescription`: `String`), `4` (`courseUnitAbb`: `String`), `5` (`courseUnitHasImage`: `int`), `6` (`courseUnitImageLink`: `String`), `7` (`isDeleted`: `int`), `8` (`courseSemTitle`: `String`), `9` (`courseYearTitle`: `String`), `a` (`createdByUserName`: `String`).
  - Tables: `course_unit`, `course_sem`, `course_year`.
- **Material 3 UX Modernization Notes:** Make `Course Unit` optional in the UI hierarchy toggle (`has_course_unit`) so K-12 schools skip empty unit levels.

---

### 7. Tab 5 — `AppStructureSubjectFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.appStructure.AppStructureSubjectFragment`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/app-structure-subject.png`
- **Layout XML:** `fragment_template_2`
- **Purpose & User Intent:** Lists subjects across courses, years, optional semesters, and optional units, showing chapter counts (`12`).
- **Permissions:** `Main` only.
- **UI Anatomy:** Monogram/image, subject title (`2`), abbreviation (`3`), course/year/sem/unit labels (`6`..`b`), chapter count badge (`c`), `+` FAB.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/subjects/appStructureListOfSubjects` -> `AppStructureSubjectsObjectModel` (`app_structure_subjects`: `List<AppStructureSubjectsModel>`).
  - `AppStructureSubjectsModel` `@SerializedName`: `1` (`subjectId`: `int`), `2` (`subjectTitle`: `String`), `3` (`subjectAbb`: `String`), `4` (`subjectHasImage`: `int`), `5` (`subjectImageLink`: `String`), `6` (`courseTitle`: `String`), `7` (`courseYearTitle`: `String`), `8` (`courseHasSem`: `int`), `9` (`courseSemTitle`: `String`), `a` (`courseHasUnit`: `int`), `b` (`courseUnitTitle`: `String`), `c` (`numberOfChapters`: `int`).
  - Tables: `subjects`, `subject_course_sem`, `subject_course_unit`, `courses`, `course_year`.
- **Material 3 UX Modernization Notes:** Add filter pills for `Course` + `Optional vs Mandatory`; note `subjects.subject_abb` in SQL is `varchar(3)`!

---

### 8. Tab 6 — `AppStructureChaptersFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.appStructure.AppStructureChaptersFragment`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/app-structure-chapters.png`
- **Layout XML:** `fragment_template_2`
- **Purpose & User Intent:** Lists syllabus chapters ordered by `chapter_position` per subject.
- **Permissions:** `Main` only.
- **UI Anatomy:** Subject monogram/image, chapter title (`2`), position (`3`), parent subject/course/year (`4`..`9`), `+` FAB.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/chapter/appStructureListOfChapters` -> `AppStructureChaptersObjectModel` (`app_structure_chapters`: `List<AppStructureChaptersModel>`).
  - `AppStructureChaptersModel` `@SerializedName`: `1` (`chapterId`: `int`), `2` (`chapterTitle`: `String`), `3` (`chapterPosition`: `int`), `4` (`subjectTitle`: `String`), `5` (`subjectAbb`: `String`), `6` (`subjectHasImage`: `int`), `7` (`subjectImageLink`: `String`), `8` (`courseYearTitle`: `String`), `9` (`courseTitle`: `String`).
  - Tables: `chapters`, `subjects`.
- **Material 3 UX Modernization Notes:** Add drag-to-reorder `chapter_position` inside a subject view instead of manually typing integer position strings.

---

### 9. `CoursesListOfferedBySchoolActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.CoursesListOfferedBySchoolActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/courses-offered-by-school.png`
- **Layout XML:** `activity_base_1_list` (`Toolbar` + `SearchView` + `SwipeRefreshLayout` + `RecyclerView` + `FloatingActionButton` `fab_button_1`)
- **Purpose & User Intent:** Displays courses and fee plans (`total_post_tax`, installments, GST/tax breakdown) offered by the active or selected guest school. Tapping an entry or `+` FAB opens `CreateEditViewGuestSchoolCoursesOfferedActivity` (documented in `28-guest-school-microsites.md`).
- **11-Role + Staff-Tier Permissions Matrix:**

| Role | View | Create / Edit | Notes |
|---|---|---|---|
| `Guest`, `SchoolAdmin`, `Principal`, `Trustee`, `Main` | Yes | `SchoolAdmin` / `Main` (`fab_button_1` enabled via drawer & role) | Read-only catalog for `Guest`, editable fee-plan catalog for school management |
| `JuniorKids`, `Student`, `TeacherTypeA/B`, `GuardianTypeA/B/C`, `StaffTypeA-D`, `ExStudent` | Conditional | No | Accessible if linked in drawer (`Guest` primary) |

- **UI Anatomy:** Expandable course-year headers + fee-plan sub-cards displaying plan title, course title, pre-tax cost, tax label/rate/cost, total post-tax cost, and installment count. *(Sandbox visual note: legacy `defaultStringForField` generated `"27AABCS1429B1Z5"` GSTIN inside `totalPreTaxCost`/`taxRate` because `"tax"` substring triggered GSTIN generation.)*
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/school/courseAndFeesOfSchool` (params: `guest_school_id`, `databaseType="school"`) -> `GuestSchoolCoursesAndFeesMainObjectModel`.
  - `GuestSchoolCoursesAndFeesModel` `@SerializedName`: `1` (`coursesOfferedPrimeSchoolFeePlanId`: `int`), `2` (`courseTitle`: `String`), `3` (`totalPostTax`: `String`), `4` (`isPlan`: `int`), `5` (`lastUpdated`: `String`), `6` (`planTitle`: `String`), `7` (`planDescription`: `String`), `8` (`hasInstallments`: `int`), `9` (`numberOfInstallments`: `String`), `a` (`numberOfDaysBetweenInstallments`: `String`), `b` (`totalPreTaxCost`: `String`), `c` (`taxRate`: `String`), `d` (`taxTitle`: `String`), `e` (`taxCost`: `String`), `f` (`courseYearTitle`: `String`).
  - Tables: `courses_offered_by_schools`, `stream_schools`, `courses`, `course_year`.
- **Material 3 UX Modernization Notes:** Format currency/percentages cleanly with localized tabular numerals (`₹ 18,000.00`, `18% GST`), collapse multi-line metadata into a clear fee-plan comparison card, and merge with Admissions/Fees onboarding.

---

## `createEditView/appStructure/` Forms (7 Screens)

All 7 forms below share the `Main`-only permission gate, `fab_edit` (toggle read/edit mode in `edit` type), `fab_send` (validate + submit), `ImageCropResultActivity` crop pipeline (`check_box_has_image`), `Created by` footer card, and soft-delete confirmation via `check_box_delete`.

### 10. `CreateEditAppStructureStreamActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureStreamActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/create-edit-stream.png`
- **Layout XML:** `activity_create_edit_app_structure_stream`
- **Intent Extras:** `type` (`"create"` | `"edit"`), `stream_id` (`Int`), `activity_title` (`String`)
- **Purpose:** Create, view, edit, or soft-delete a global `stream` record.
- **UI Anatomy & Validation:**
  - `check_box_has_image` (`"Stream has image"`) -> reveals image preview + upload/crop card (`ImageCropResultActivity`)
  - `edit_text_title` (`hint: "Enter stream title ..."`, `textMultiLine|textCapSentences`, max 100 chars; required)
  - `edit_text_abb` (`hint: "Enter stream abb ..."`, `textPersonName`, max 10 chars; required)
  - `edit_text_description` (`hint: "Enter stream description ..."`, `textMultiLine|textCapSentences`, max 500 chars)
  - `check_box_delete` (`"Delete stream"`, edit mode only), `fab_edit`, `fab_send`
- **Legacy API Contract & MySQL Tables:**
  - Fetch (`edit`): `POST /api/stream/getIndividualStream` (`stream_id`) -> `IndividualStreamObjectModel.individual_stream` (`IndividualStreamModel`: `1` `streamId`, `2` `streamTitle`, `3` `streamDescription`, `4` `streamAbb`, `5` `streamHasImage`, `6` `streamImageLink`, `7` `isDeleted`, `8..e` creator audit + timestamps).
  - Save: `POST /api/stream/createUpdateStream` (`type`, `stream_title`, `stream_description`, `stream_has_image`, `stream_image_link`, `stream_abb`, `is_deleted`, `stream_id`) -> `ResponseObjectModel`.
  - Table: `stream`.
- **Material 3 UX Modernization Notes:** Replace dual floating `fab_edit`/`fab_send` with a single TopAppBar `Edit` action and bottom `Save` `FilledButton`, and enforce `stream_abb` uppercase 2-10 chars.

---

### 11. `CreateEditAppStructureCoursesActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureCoursesActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/create-edit-courses.png`
- **Layout XML:** `activity_create_edit_app_structure_courses`
- **Intent Extras:** `type`, `course_id` (`Int`), `activity_title`
- **Purpose:** Create/edit a `courses` record and bind its parent `stream_id`.
- **UI Anatomy & Validation:** Same core fields (`check_box_has_image`, `edit_text_title`, `edit_text_abb`, `edit_text_description`, `check_box_delete`) plus parent selector card `button_select_stream` (`"Select stream"`, opens `SelectActivity` with `select="stream"` -> `/api/stream/selectStream`; required `stream_id > 0`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/course/getIndividualCourse` (`course_id`) -> `IndividualCourseObjectModel.individual_course` (`IndividualCourseModel`: `1..7` course fields, `8..e` creator/dates, `f..j` parent stream).
  - `POST /api/course/createUpdateCourse` (`type`, `course_title`, `course_description`, `course_has_image`, `course_image_link`, `course_abb`, `is_deleted`, `stream_id`, `course_id`).
  - Table: `courses` (`stream_id` FK -> `stream.stream_id`).
- **Material 3 UX Modernization Notes:** Replace full-screen `SelectActivity` round-trip with an inline Material 3 `ExposedDropdownMenuBox` for `Stream`.

---

### 12. `CreateEditAppStructureCourseYearActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureCourseYearActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/create-edit-course-year.png`
- **Layout XML:** `activity_create_edit_app_structure_course_year`
- **Intent Extras:** `type`, `course_year_id` (`Int`), `activity_title`
- **Purpose:** Create/edit a `course_year` under `stream` + `course`, optionally pointing to `current_course_sem_id`.
- **UI Anatomy & Validation:** `check_box_has_image`, `edit_text_title` (100), `edit_text_abb` (10), `edit_text_description` (500), cascading selectors `button_select_stream` -> `button_select_course` (`/api/course/selectCourse`), `check_box_has_current_course_sem` -> reveals `button_select_current_course_sem` (`/api/course/selectCourseSem`), `check_box_delete`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/course/getIndividualCourseYear` (`course_year_id`) -> `IndividualCourseYearModel` (`1..7` fields, `8..e` creator/dates, `f..j` stream, `k..o` course, `p` `hasCourseSem`, `q..u` currentCourseSem).
  - `POST /api/course/createUpdateCourseYear` (`type`, `course_year_title`, `course_year_description`, `course_year_has_image`, `course_year_image_link`, `course_year_abb`, `is_deleted`, `course_id`, `course_year_id`, `has_course_sem`, `current_course_sem_id`).
  - Table: `course_year`.
- **Material 3 UX Modernization Notes:** Auto-clear child `course_id` when `stream_id` changes to prevent stale parent pairs.

---

### 13. `CreateEditAppStructureCourseSemActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureCourseSemActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/create-edit-course-sem.png`
- **Layout XML:** `activity_create_edit_app_structure_course_sem`
- **Intent Extras:** `type`, `course_sem_id` (`Int`), `activity_title`
- **Purpose:** Create/edit a `course_sem` record under `course_year`, optionally pointing to `current_course_unit_id`.
- **UI Anatomy & Validation:** `check_box_has_image`, `edit_text_title`, `edit_text_abb`, `edit_text_description`, cascading selectors `button_select_stream`, `button_select_course`, `button_select_course_year` (`/api/course/selectCourseYear`), `check_box_has_current_course_unit` -> reveals `button_select_current_course_unit` (`/api/course/selectCourseUnit`), `check_box_delete`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/course/getIndividualCourseSem` (`course_sem_id`) -> `IndividualCourseSemModel` (`1..7`, `8..e` creator/dates, `f..j` stream, `k..o` course, `p..t` courseYear, `u` `hasCourseUnit`, `v..z` currentCourseUnit).
  - `POST /api/course/createUpdateCourseSem` (`type`, `course_sem_title`, `course_sem_description`, `course_sem_has_image`, `course_sem_image_link`, `course_sem_abb`, `has_course_unit`, `current_course_unit_id`, `course_year_id`, `is_deleted`, `course_sem_id`).
  - Table: `course_sem`.
- **Material 3 UX Modernization Notes:** Derive `stream` and `course` read-only from selected `course_year_id` instead of making the admin pick all 3 levels separately.

---

### 14. `CreateEditAppStructureCourseUnitActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureCourseUnitActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/create-edit-course-unit.png`
- **Layout XML:** `activity_create_edit_app_structure_course_unit`
- **Intent Extras:** `type`, `course_unit_id` (`Int`), `activity_title`
- **Purpose:** Create/edit a `course_unit` under a `course_sem`.
- **UI Anatomy & Validation:** `check_box_has_image`, `edit_text_title` (255), `edit_text_abb` (10), `edit_text_description` (500), 4 parent selector buttons (`stream` -> `course` -> `course_year` -> `course_sem`), `check_box_delete`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/course/getIndividualCourseUnit` (`course_unit_id`) -> `IndividualCourseUnitModel` (`1..7`, `8..e` creator/dates, `f..j` stream, `k..o` course, `p..t` courseYear, `u..y` courseSem).
  - `POST /api/course/createUpdateCourseUnit` (`type`, `course_unit_title`, `course_unit_description`, `course_unit_has_image`, `course_unit_image_link`, `course_unit_abb`, `course_sem_id`, `is_deleted`, `course_unit_id`).
  - Table: `course_unit`.
- **Material 3 UX Modernization Notes:** Consolidate `Year` / `Sem` / `Unit` into a single configurable "Academic Term" tree editor rather than 3 near-identical 1,000-line Java Activities.

---

### 15. `CreateEditAppStructureSubjectActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureSubjectActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/create-edit-subject.png`
- **Layout XML:** `activity_create_edit_app_structure_subject`
- **Intent Extras:** `type`, `subject_id` (`Int`), `activity_title`
- **Purpose:** Create/edit a `subjects` record, displaying computed exam stats (`Low` / `Average` / `High`) in edit mode and linking to course/year and optional sem/unit join tables.
- **UI Anatomy & Validation:**
  - `check_box_has_image`, `edit_text_title` (255), `edit_text_abb` (DB `varchar(3)` — truncated beyond 3 chars if unvalidated!), `edit_text_description` (TEXT)
  - Read-only Exam Stats card (`text_view_low`, `text_view_average`, `text_view_high`)
  - Cascading selectors: `stream` -> `course` -> `course_year`, `check_box_has_course_sem` -> `button_select_course_sem`, `check_box_has_course_unit` -> `button_select_course_unit`, `check_box_is_optional` (`"Is optional"`), `check_box_delete`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/subjects/getIndividualSubject` (`subject_id`) -> `IndividualSubjectModel` (`1..8`, `9..f` creator/dates, `g..u` stream/course/year, `v..a1` optional sem, `a2..a7` optional unit, `a8` `quizDifficultyGradient`, `a9`/`b1`/`b2` `aayaaExamAverage`/`High`/`Low`).
  - `POST /api/subjects/createUpdateSubject` (`type`, `subject_title`, `subject_description`, `subject_has_image`, `subject_image_link`, `subject_abb`, `is_optional`, `course_id`, `course_year_id`, `has_course_sem`, `course_sem_id`, `has_course_unit`, `course_unit_id`, `is_deleted`, `subject_id`).
  - Tables: `subjects`, `subject_course_sem`, `subject_course_unit`.
- **Material 3 UX Modernization Notes:** Fix double `"Edit - Edit Subject"` header prefix, enforce `maxLength=3` visually on `edit_text_abb` (matching `subjects.subject_abb varchar(3)`), and prevent bottom-left `fab_edit` overlap with the `Stream` badge.

---

### 16. `CreateEditAppStructureChaptersActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureChaptersActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/02-app-structure-curriculum/create-edit-chapters.png`
- **Layout XML:** `activity_create_edit_app_structure_chapters`
- **Intent Extras:** `type`, `chapter_id` (`Int`), `activity_title`
- **Purpose:** Create/edit a syllabus `chapters` row under a subject with explicit integer ordering (`chapter_position`).
- **UI Anatomy & Validation:**
  - `edit_text_title` (`hint: "Enter chapter title ..."`), `edit_text_position` (`hint: "Enter chapter position ..."`, `inputType="textPersonName"` instead of numeric!), `edit_text_description` (`hint: "Enter chapter description ..."`)
  - Cascading selectors: `stream` -> `course` -> `course_year` -> `has_course_sem` -> `has_course_unit` -> `button_select_subject` (`/api/subjects/selectSubject`)
  - `check_box_delete` (`"Delete chapter"`), `fab_edit`, `fab_send`
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/chapter/getIndividualChapter` (`chapter_id`) -> `IndividualChapterModel` (`1` `chapterId`, `2` `chapterTitle`, `3` `chapterDescription`, `4` `chapterPosition`:`String`, `5` `quizDifficultyGradient`, `6` `isDeleted`, `7..d` creator/dates, `e..i` subject, `j..b1` stream/course/year/sem/unit).
  - `POST /api/chapter/createUpdateChapter` (`type`, `chapter_title`, `chapter_description`, `chapter_position`, `is_deleted`, `subject_id`, `chapter_id`) -> `ResponseObjectModel` / `IndividualChapterObjectModel`.
  - Table: `chapters` (`chapter_position` `int(2)`).
- **Material 3 UX Modernization Notes:** Change `edit_text_position` from `textPersonName` to numeric/drag-sort order, and allow selecting `Subject` directly with search instead of traversing 5 mandatory parent steps.
