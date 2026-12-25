# 03 — School Structure & Teacher/Student Bindings (`03-school-structure`)

Campus physical and academic organization (`Classroom`, `Class`, `Division`, `Division Images`, `Division Monitors`, `Teacher Classes/Subjects/Division-Subjects`, `Student Subjects`) plus the universal `SelectActivity` entity picker. Covers **15 Activities**, **4 Fragments**, **1 ViewPagerAdapter** (`ViewPagerSchoolStructureAdapter`), and **8 `createEditView/` forms**. *(Note: Tabs 3 & 4 of `SchoolStructureActivity` — `SchoolStructureSchoolBusFragment` & `SchoolStructureSchoolBusDriversFragment` — are documented in `29-bus-fleet-location-and-medical.md`.)*

---

## Domain Navigation & Wiring

```
MainActivity (SchoolAdmin drawer -> "School structure")
 └── SchoolStructureActivity (ViewPagerSchoolStructureAdapter, 5 tabs)
      ├── Tab 0: SchoolStructureClassroomsFragment ──▶ CreateEditViewClassroomActivity
      ├── Tab 1: SchoolStructureClassFragment      ──▶ CreateEditViewClassActivity
      ├── Tab 2: SchoolStructureDivisionFragment   ──▶ CreateEditViewDivisionActivity
      │                                                 ├── fab_quiz_groups ──▶ CreateEditViewDivisionImageActivity (or gallery list)
      │                                                 └── fab_division_monitors ──▶ DivisionMonitorsListActivity ──▶ CreateDivisionMonitorStudentActivity
      ├── Tab 3: SchoolStructureSchoolBusFragment  (see doc 29; crashes ViewPager adjacent preload on line 166!)
      └── Tab 4: SchoolStructureSchoolBusDriversFragment (see doc 29)

Teacher / Student profile FABs (from 04-manage-users-and-school-users):
 ├── TeacherClassesListActivity           ──▶ CreateTeacherClassActivity
 ├── TeacherDivisionSubjectsListActivity  ──▶ CreateTeacherDivisionSubjectActivity
 ├── TeacherSubjectsListActivity          ──▶ CreateTeacherSubjectActivity
 └── StudentSubjectsListActivity          ──▶ SelectActivity (select="subject", type="student_subjects")

Shared Entity Picker (63 incoming Java callers):
 └── SelectActivity (SelectFragment)
```

---

## Activities & Fragments

### 1. `SchoolStructureActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.SchoolStructureActivity`
- **Capture Status:** `captured` (`school-structure-classroom.png`, `school-structure-class.png`; Tab 2 blocked on ViewPager preload crash from Tab 3)
- **Layout XML:** `activity_base_1` (`DrawerLayout` + `Toolbar` + scrollable `TabLayout` + `ViewPager`)
- **Adapter:** `ViewPagerSchoolStructureAdapter` (`0` Classrooms, `1` Class, `2` Division, `3` School Bus, `4` Bus Drivers)
- **Intent Extras:** `pager_position` (`Int`)
- **Purpose & User Intent:** Campus structure setup workspace for `SchoolAdmin` managing rooms, classes/academic terms, divisions/sections, and campus buses.
- **11-Role + Staff-Tier Permissions Matrix:**

| Role | View | Create / Edit / Delete | Notes |
|---|---|---|---|
| `SchoolAdmin` | Yes | Yes | Primary owner (`MainActivity` drawer -> `School Structure`) |
| `Principal`, `Trustee`, `Main` | Drawer conditional | `SchoolAdmin` primary | `SchoolStructureActivity` routes `SchoolAdmin` directly |
| All other roles (`Student`, `TeacherTypeA/B`, `StaffTypeA-D`, `GuardianTypeA/B/C`, `JuniorKids`, `ExStudent`, `Guest`) | No | No | Locked to admin management |

- **UI Anatomy:** Toolbar `"School Structure"`, search icon, 5 scrollable tabs (`CLASSROOM | CLASS | DIVISION | SCHOOL BUS | ...`), navigation drawer.
- **Legacy API Contract & MySQL Tables:** Container delegates to tab fragments (`classroom/listOfClassrooms`, `class/listOfClass`, `division/listOfDivisions`).
- **Material 3 UX Modernization Notes:** Replace overloaded 5-tab `SchoolStructureActivity` by keeping Academic Structure (`Classes -> Divisions -> Classrooms`) together and moving Transport (`School Buses -> Drivers`) into its own Fleet domain.

---

### 2. Tab 0 — `SchoolStructureClassroomsFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.schoolStructure.SchoolStructureClassroomsFragment`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/03-school-structure/school-structure-classroom.png`
- **Layout XML:** `fragment_template_2`
- **Purpose & User Intent:** Lists physical campus rooms with floor, occupancy status, and GPS geofence center/corners (`classroom_lat`/`lan`, `x1..x4`).
- **Permissions:** `SchoolAdmin`.
- **UI Anatomy:** Classroom monogram/image, title, floor label, occupied badge (`isOccupied` / `occupiedBy`), `+` FAB -> `CreateEditViewClassroomActivity`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/classroom/listOfClassrooms` -> `SchoolStructureClassroomsObjectModel` (`classrooms`: `List<SchoolStructureClassroomsModel>`).
  - `SchoolStructureClassroomsModel` `@SerializedName`: `1` `classroomId`:`int`, `2` `classroomTitle`:`String`, `3` `classroomFloor`:`String`, `4` `classroomAbb`:`String`, `5` `isOccupied`:`int`, `6` `occupiedBy`:`String`, `7` `classroomHasImage`:`int`, `8` `classroomImageLink`:`String`.
  - Tables: `classroom_location`, `classroom_occupied`.
- **Material 3 UX Modernization Notes:** Replace raw GPS 4-corner lat/lng coordinate capture inside classroom creation with a simple building/floor/capacity picker (unless BLE/beacon geofencing is explicitly enabled).

---

### 3. Tab 1 — `SchoolStructureClassFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.schoolStructure.SchoolStructureClassFragment`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/03-school-structure/school-structure-class.png`
- **Layout XML:** `fragment_template_2`
- **Purpose & User Intent:** Lists school classes (e.g., `Grade 10`) linked to a global `Course` & `Course Year`, displaying academic year dates, division count, student/teacher counts, and expiry state. *(Sandbox note: renders empty-state `"No classes found / Press the add button to add a new class."` because `sunrise-school.ts` returns array/object mismatch under `school_classes` or empty items.)*
- **Permissions:** `SchoolAdmin`.
- **UI Anatomy:** Expandable/grouped active vs expired classes, monogram, division/student/teacher counts, chat room indicators, `+` FAB -> `CreateEditViewClassActivity`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/class/listOfClass` (`type`) -> `SchoolStructureClassMainObjectModel` (`school_classes`: `SchoolStructureClassObjectModel`).
  - `SchoolStructureClassListModel` `@SerializedName`: `1` `schoolClassId`:`int`, `2` `schoolClassHeaderType`:`String`, `3` `schoolClassName`:`String`, `4` `schoolClassHasImage`:`int`, `5` `schoolClassImage`:`String`, `6` `schoolClassAbb`:`String`, `7` `numberOfDivisions`:`String`, `8` `numberOfStudents`:`int`, `9` `numberOfTeachers`:`String`, `a` `hasStudentChat`:`int`, `b` `hasGuardianChat`:`int`, `c` `expiringOn`:`String`, `d` `isClassExpired`:`int`.
  - Table: `school_class` (plus `school_class_teachers`, `class_teacher`).
- **Material 3 UX Modernization Notes:** Show academic term badge (`2026-27`), capacity/student rollup bar, and inline `"Add Division"` shortcut per class card.

---

### 4. Tab 2 — `SchoolStructureDivisionFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.schoolStructure.SchoolStructureDivisionFragment`
- **Capture Status:** `requires_extras` *(Crash blocked via `SchoolStructureActivity` `pagerPosition=2` because Android `ViewPager` (`offscreenPageLimit=1`) preloads Tab 3 `SchoolStructureSchoolBusFragment`, whose `SchoolStructureSchoolBusSimpleItem.bindViewHolder:166` throws `NullPointerException: CircleImageView.setVisibility` on a null `circle_image_view_user_pic` view lookup. Also reused in `ViewPagerTimetableAdapter` tab 1 (`timetable-division`), which hits `SchoolUsersTeachersFragment` preload crash on tab 2!)*
- **Layout XML:** `fragment_template_2`
- **Bundle Args:** `send_to` (`Int` — `0` opens `CreateEditViewDivisionActivity`, timetable mode opens `TimetableUpcomingTemplateActivity`)
- **Purpose & User Intent:** Lists school divisions/sections (`Grade 10 - A`), showing class teacher, division monitor, current lecture, student/teacher counts, and chat flags.
- **Permissions:** `SchoolAdmin`, `Principal`, `Trustee` (when invoked from Timetable).
- **UI Anatomy:** Sticky class headers (`SchoolStructureDivisionHeadersModel`), division monogram/photo, student count, teacher count, class teacher & monitor chips, `+` FAB -> `CreateEditViewDivisionActivity`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/division/listOfDivisions` (`type`, `school_class_id`) -> `SchoolStructureDivisionMainObjectModel`.
  - `SchoolStructureDivisionListModel` `@SerializedName`: `1` `schoolDivisionId`:`int`, `2` `schoolDivisionHeaderType`:`String`, `3` `schoolDivisionName`:`String`, `4` `schoolDivisionHasImage`:`int`, `5` `schoolDivisionImage`:`String`, `6` `schoolDivisionAbb`:`String`, `7` `numberOfStudents`:`int`, `8` `numberOfTeachers`:`String`, `9` `hasStudentChat`:`int`, `a` `hasGuardianChat`:`int`, `b` `hasCurrentLecture`:`int`, `c` `currentLectureTitle`:`String`, `d` `hasClassTeacher`:`int`, `e` `classTeacherName`:`String`, `f` `hasDivisionMonitor`:`int`, `g` `divisionMonitorName`:`String`.
  - Tables: `school_div`, `division_monitor`, `school_div_teachers`, `class_teacher`.
- **Material 3 UX Modernization Notes:** Decouple from `SchoolStructureSchoolBusFragment` and fix `SchoolStructureSchoolBusSimpleItem`'s mismatched layout view ID (`circle_image_view_user_pic`) so `SchoolStructureActivity` Tab 2/3 never crashes.

---

### 5–8. Structure `createEditView/` Forms (`Class`, `Division`, `DivisionImage`, `Classroom`)

#### 5. `CreateEditViewClassActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.schoolStructure.CreateEditViewClassActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/03-school-structure/create-edit-class.png`)
- **Layout XML:** `activity_create_edit_view_school_structure_class`
- **Intent Extras:** `type` (`"create"`|`"`edit"`), `school_class_id` (`Int`), `activity_title` (`String`)
- **Permissions:** `SchoolAdmin` (create/edit/delete).
- **UI Anatomy & Validation:**
  - `check_box_has_image` (`"Class has image"`), `edit_text_title`, `edit_text_abb`, `edit_text_description`
  - Parent selectors: `button_select_course` (`"Select course"`), `button_select_course_year` (`"Select course year"`)
  - Academic dates: `edit_text_academic_year_start_time`, `edit_text_academic_year_end_time`
  - Chat controls: `check_box_has_student_chat_room`, `check_box_has_guardian_chat_room`, `check_box_chat_has_time_limit` -> `edit_text_chat_time_limit_start_time`, `edit_text_chat_time_limit_end_time`
  - Defaulters policy: `check_box_has_defaulter_list`, `check_box_subject_wise_defaulter_list`, `edit_text_defaulter_list_interval`, `edit_text_defaulter_list_cut_off`
  - `check_box_delete`, `fab_edit` *(visual overlap defect: bottom-left `fab_edit` overlaps `Course` circular monogram)*, `fab_send`.
- **Legacy API & Tables:** `POST /api/class/getIndividualClass` (`IndividualClassModel`: `1..a5`) & `POST /api/class/createUpdateClass`; table `school_class`.
- **Material 3 UX Notes:** Split 16+ settings into structured accordion sections (`Basics`, `Academic Dates`, `Chat Guardrails`, `Attendance Defaulter Thresholds`).

#### 6. `CreateEditViewDivisionActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.schoolStructure.CreateEditViewDivisionActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/03-school-structure/create-edit-division.png`)
- **Layout XML:** `activity_create_edit_view_school_structure_division`
- **Intent Extras:** `type`, `school_div_id` (`Int`), `activity_title`
- **Permissions:** `SchoolAdmin`.
- **UI Anatomy & Validation:**
  - `check_box_has_image`, `edit_text_title`, `edit_text_abb`, `edit_text_description`, `button_select_class`
  - 7 policy checkboxes: `check_box_has_student_chat_room`, `check_box_has_guardian_chat_room`, `check_box_auto_attendance`, `check_box_track_student_location_during_school_hours`, `check_box_has_lecture_attendance`, `check_box_division_monitors_can_review_news`, `check_box_roll_numbers_based_on_last_name`, `check_box_default_attendance_is_present`
  - `edit_text_send_daily_timetable_notification_before_hours`
  - `check_box_has_class_teacher` -> `button_select_class_teacher`
  - Stacked FABs visible in screenshot: `fab_quiz_groups` (top), `fab_division_monitors` (shield icon -> `DivisionMonitorsListActivity`), `fab_send` (bottom-right), `fab_edit` (bottom-left, overlaps `Class` monogram).
- **Legacy API & Tables:** `POST /api/division/getIndividualDivision` (`IndividualDivisionModel`: `1..a4`) & `POST /api/division/createUpdateDivision`; tables `school_div`, `class_teacher`, `division_monitor`.
- **Material 3 UX Notes:** Move `Division Monitors` and `Class Gallery` into dedicated tabs/sub-cards instead of stacking 4 floating FABs over form content.

#### 7. `CreateEditViewDivisionImageActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.schoolStructure.CreateEditViewDivisionImageActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/03-school-structure/create-edit-division-image.png`)
- **Layout XML:** `activity_create_edit_view_division_image`
- **Intent Extras:** `type`, `school_div_id` (`Int`), `school_div_image_id` (`Int`), `image` (`String`), `title` (`String`)
- **Permissions:** `SchoolAdmin`, `TeacherTypeA` (class teacher), division monitor (if granted).
- **UI Anatomy:** Square image preview card, `edit_text_title` (`hint: "Enter image title ..."`), `check_box_delete` (`"Delete page"`), `fab_edit`, `fab_send`.
- **Legacy API & Tables:** `POST /api/division/createUpdateDivisionImage` (`type`, `school_div_id`, `title`, `image_link`, `is_deleted`, `school_div_image_id`), `POST /api/division/listOfDivisionImages`. Table: `school_div` / division gallery table.
- **Material 3 UX Notes:** Support multi-photo album upload and remove legacy `"Delete page"` label typo.

#### 8. `CreateEditViewClassroomActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.schoolStructure.CreateEditViewClassroomActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/03-school-structure/create-edit-classroom.png`)
- **Layout XML:** `activity_create_edit_view_classroom`
- **Intent Extras:** `type`, `classroom_id` (`Int`), `activity_title`
- **Permissions:** `SchoolAdmin`.
- **UI Anatomy & Validation:**
  - `check_box_has_image`, `edit_text_title`, `edit_text_abb`, `edit_text_floor`, `edit_text_description`
  - 5 GPS coordinate triplets (`Location center`, `Location point 1..4`: `lat`, `lan`, `"Record"` button reading device GPS for geofence polygon auto-attendance!)
  - `check_box_delete`, `fab_edit`, `fab_send`.
- **Legacy API & Tables:** `POST /api/classroom/getIndividualClassroom` (`IndividualClassroomModel`: `1..a1`) & `POST /api/classroom/createUpdateClassroom`; table `classroom_location`.
- **Material 3 UX Notes:** Replace manual 5-point lat/lng form with an optional interactive map polygon picker only when geofence attendance is turned on.

---

### 9–17. Monitors, Teacher Assignments & Student Subjects (9 Activities)

#### 9. `DivisionMonitorsListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.DivisionMonitorsListActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/03-school-structure/division-monitors-list.png`)
- **Layout XML:** `activity_base_2_list` (dual FABs: green `+` `fab_button_1` -> `CreateDivisionMonitorStudentActivity`, gold `fab_button_2`)
- **Intent Extras:** `activity_title`, `school_div_id` (`Int`), `division_has_image` (`Int`), `division_name`, `division_abb`, `division_image_link`
- **Permissions:** `SchoolAdmin`, `Principal`, `TeacherTypeA` (class teacher).
- **UI Anatomy:** Student rows (`RD Rohan Deshmukh`, `AP Asha Patel`, `AV Aarav Verma`, `DK Diya Kulkarni`) with right-aligned red `REMOVE` button (`division/addRemoveDivisionMonitor`).
- **Legacy API & Tables:** `POST /api/division/listOfDivisionMonitors` (`school_div_id`, `type`) & `POST /api/division/addRemoveDivisionMonitor`; table `division_monitor`.
- **Material 3 UX Notes:** Confirm destructive `REMOVE` tap with an undo snackbar or dialog.

#### 10. `CreateDivisionMonitorStudentActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.schoolStructure.CreateDivisionMonitorStudentActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/03-school-structure/create-division-monitor-student.png`)
- **Layout XML:** `activity_create_division_monitor`
- **Intent Extras:** `division_name`, `division_abb`, `division_has_image`, `division_image_link`, `school_div_id`
- **Permissions:** `SchoolAdmin`.
- **UI Anatomy & Validation:** Read-only `Division` card, `button_select_student` (`"Select student"` -> opens `SelectActivity(select="student", type="students_for_division_monitor", id=schoolDivId)`), validates `studentId > 0`, submits via `fab_send`.
- **Legacy API & Tables:** `POST /api/division/addRemoveDivisionMonitor` (`school_div_id`, `student_id`, `division_monitor_id`); table `division_monitor`.
- **Material 3 UX Notes:** Allow multi-select student checkboxes directly in a bottom sheet instead of opening two sequential Activities to assign one monitor.

#### 11. `TeacherClassesListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.teacher.TeacherClassesListActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/03-school-structure/teacher-classes-list.png`)
- **Layout XML:** `activity_base_2_list`
- **Intent Extras:** `activity_title`, `teacher_id` (`Int`), `teacher_name`, `teacher_abb`, `teacher_has_image`, `teacher_image_link`
- **Permissions:** `SchoolAdmin`.
- **UI Anatomy:** List of classes assigned to teacher (`G10 Grade 10`, `KG-2`) with red `REMOVE` button, green `+` FAB -> `CreateTeacherClassActivity`.
- **Legacy API & Tables:** `POST /api/teacher/listOfTeacherClasses` (`teacher_id`), `POST /api/teacher/addRemoveSchoolClassTeacher`; tables `school_class_teachers`, `class_teacher`.
- **Material 3 UX Notes:** Display Teacher context chip in AppBar subtitle and unify class/subject assignments into one Teacher Workload matrix.

#### 12. `CreateTeacherClassActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.teacher.CreateTeacherClassActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/03-school-structure/create-teacher-class.png`)
- **Layout XML:** `activity_create_teacher_class`
- **Intent Extras:** `teacher_name`, `teacher_abb`, `teacher_has_image`, `teacher_image_link`, `teacher_id`
- **Permissions:** `SchoolAdmin`.
- **UI Anatomy:** Read-only Teacher header card, `button_select_class` (`"Select class"`), `fab_send`.
- **Legacy API & Tables:** `POST /api/teacher/addRemoveSchoolClassTeacher` (`teacher_id`, `school_class_id`, `school_class_is`); table `school_class_teachers`.
- **Material 3 UX Notes:** Replace single-item picker with a class multi-select chip sheet on Teacher Profile.

#### 13. `TeacherDivisionSubjectsListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.teacher.TeacherDivisionSubjectsListActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/03-school-structure/teacher-division-subjects-list.png`)
- **Layout XML:** `activity_base_2_list`
- **Intent Extras:** `activity_title`, `teacher_id`, `teacher_name`, `teacher_abb`, `teacher_has_image`, `teacher_image_link`
- **Permissions:** `SchoolAdmin`.
- **UI Anatomy:** Division + Subject assignment cards with `REMOVE` button, green `+` FAB -> `CreateTeacherDivisionSubjectActivity`.
- **Legacy API & Tables:** `POST /api/teacher/listOfTeacherSchoolDivSubjects` (`teacher_id`), `POST /api/teacher/addRemoveSchoolDivSubjectTeacher`; table `school_div_teachers`.
- **Material 3 UX Notes:** Show Timetable weekly hours next to each Division+Subject pair to spot over-allocation.

#### 14. `CreateTeacherDivisionSubjectActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.teacher.CreateTeacherDivisionSubjectActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/03-school-structure/create-teacher-division-subject.png`)
- **Layout XML:** `activity_create_teacher_division_subject`
- **Intent Extras:** `teacher_id`, `teacher_name`, `teacher_abb`, `teacher_has_image`, `teacher_image_link`
- **Permissions:** `SchoolAdmin`.
- **UI Anatomy:** Read-only Teacher card, 3 cascading selectors (`button_select_class`, `button_select_division`, `button_select_subject` — *note UI bug: `text_view_subject_tag` reads `"Class - "` instead of `"Subject - "`!*), `fab_send`.
- **Legacy API & Tables:** `POST /api/teacher/addRemoveSchoolDivSubjectTeacher` (`type`, `teacher_id`, `school_div_id`, `subject_id`); table `school_div_teachers`.
- **Material 3 UX Notes:** Fix `"Class - "` copy-paste label bug and only show Subjects belonging to the chosen Class's `course_year_id`.

#### 15. `TeacherSubjectsListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.teacher.TeacherSubjectsListActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/03-school-structure/teacher-subjects-list.png`)
- **Layout XML:** `activity_base_2_list`
- **Intent Extras:** `activity_title`, `teacher_id`, `teacher_name`, `teacher_abb`, `teacher_has_image`, `teacher_image_link`
- **Permissions:** `SchoolAdmin`.
- **UI Anatomy:** Subject proficiency rows with `REMOVE` button, `+` FAB -> `CreateTeacherSubjectActivity`.
- **Legacy API & Tables:** `POST /api/teacher/listOfTeacherSubjects` (`teacher_id`), `POST /api/teacher/addRemoveSubjectTeacher`; table `subject_teachers`.
- **Material 3 UX Notes:** Merge eligible Subjects with Division-Subject teaching assignments into one filterable matrix.

#### 16. `CreateTeacherSubjectActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.teacher.CreateTeacherSubjectActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/03-school-structure/create-teacher-subject.png`)
- **Layout XML:** `activity_create_teacher_class` *(reused layout!)*
- **Intent Extras:** `teacher_id`, `teacher_name`, `teacher_abb`, `teacher_has_image`, `teacher_image_link`
- **Permissions:** `SchoolAdmin`.
- **UI Anatomy:** Reuses `activity_create_teacher_class`, dynamically relabeling `button_select_class` / tags for Subject selection + `fab_send`.
- **Legacy API & Tables:** `POST /api/teacher/addRemoveSubjectTeacher` (`teacher_id`, `subject_id`); table `subject_teachers`.
- **Material 3 UX Notes:** Use dedicated inline multi-select Subject picker rather than dynamically mutating a Class layout.

#### 17. `StudentSubjectsListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.StudentSubjectsListActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/03-school-structure/student-subjects-list.png`)
- **Layout XML:** `activity_base_2_list`
- **Intent Extras:** `activity_title`, `student_id` (`Int`)
- **Permissions:** `SchoolAdmin`, `Student` (optional subjects), `GuardianTypeA`.
- **UI Anatomy:** Enrolled subjects (core + optional `subjectIsOptional` badge), `REMOVE` button on electives, `+` FAB -> `SelectActivity`.
- **Legacy API & Tables:**
  - `POST /api/subjects/listOfStudentSubjects` (`student_id`) -> `StudentSubjectsObjectModel` (`StudentSubjectsModel`: `1` `subjectStudentId`, `2` `subjectTitle`, `3` `subjectIsOptional`, `4` `subjectHasImage`, `5` `subjectImageLink`, `6` `subjectAbb`, `7` `isDeleted`).
  - `POST /api/subjects/addRemoveStudentSubject` (`subject_student_id`). Table: `subject_students`.
- **Material 3 UX Modernization Notes:** Clearly separate Mandatory Curriculum Subjects (inherited from `course_year`) from Optional/Elective Subjects toggled by the student/admin.

---

### 18. Shared Entity Picker — `SelectActivity` & `SelectFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.SelectActivity` + `in.thinktek.aayaa.ui.fragment.select.SelectFragment`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/03-school-structure/select-activity.png`
- **Layout XML:** `activity_select` + `fragment_template_1`
- **Intent Extras / Bundle Args:** `activity_title` (`String`), `select` (`String` — entity domain key: `"stream"`, `"course"`, `"course_year"`, `"course_sem"`, `"course_unit"`, `"subject"`, `"chapter"`, `"class"`, `"division"`, `"classroom"`, `"student"`, `"teacher"`, `"staff"`, `"contact"`, `"session"`, `"exam"`, `"main_exam"`, `"ex_student_class"`, `"ex_student_division"`, `"bus"`, `"club"`, `"assignment_student"`), `type` (`String`), `id` (`Int` -> `select_id`), `extra_id` (`Int`)
- **Purpose & User Intent:** Universal full-screen searchable entity selector invoked across **63 Java callers** for picking foreign-key records (`stream`, `class`, `division`, `student`, `teacher`, `supervisor`, `subject`, `session`, `exam`, etc.) and returning `select_id` + `select_name` + `select_abb` via `startActivityForResult`.
- **Permissions:** Inherited from calling form (`Main`, `SchoolAdmin`, `TeacherTypeA/B`, `Principal`, etc.).
- **UI Anatomy:** Toolbar with optional circle monogram/subtitle (`text_view_abb_select_activity`, `text_view_title_select_activity`, `text_view_sub_title_select_activity`) + `SearchView` + `SelectFragment` list showing avatar ring, online indicator dot, item title, description, and status pill (`Absent` / `Present` / `Late` / `Pending` when `selectAttendanceToday` is populated).
- **Legacy API Contract & MySQL Tables:** Dispatches `POST` to `/api/<selectDomain>/select<Entity>` (e.g. `student/selectStudent`, `class/selectClass`, `division/selectDivision`, `teacher/selectTeacher`, `staff/selectStaff`, `stream/selectStream`) with `{ type, select_id, extra_id }` -> `SelectObjectModel` (`select`: `List<SelectModel>`: `1` `selectId`, `2` `selectName`, `3` `selectDescription`, `4` `selectHasPic`, `5` `selectImageLink`, `6` `selectAbb`, `7` `selectUserSubAccountType`, `8` `selectUserIsOnline`, `9` `selectAttendanceToday`).
- **Material 3 UX Modernization Notes:** Replace full-screen `startActivityForResult` `SelectActivity` round-trips with a reusable Material 3 `ModalBottomSheet` searchable picker (`aya_ui`) with pagination and chips for multi-select flows.
