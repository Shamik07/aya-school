# 04 — Manage Users & School Users (`04-manage-users-and-school-users`)

Platform-wide user directory (`ManageUsers` — 11 tabs for `Main` super-admin) and per-school user management (`SchoolUsersActivity` — 8 tabs for `SchoolAdmin`), reporting hierarchy (`SupervisorActivity`, `EmployeeSubordinatesListActivity`, `CreateEmployeeSubordinateActivity`), student/guardian quick directories (`StudentActivity`, `StudentParentsListActivity`), curriculum filter (`FilterActivity`), and all **11 `createEditView/manageUsers/` profile forms**. Covers **19 Activities**, **20 Fragments**, and **2 ViewPagerAdapters** (`ViewPagerManageUsersAdapter`, `ViewPagerSchoolUsersAdapter`).

---

## Domain Navigation & Wiring

```
MainActivity (Main super-admin drawer -> "Manage Users")
 └── ManageUsers (ViewPagerManageUsersAdapter, 11 tabs)
      ├── 0: ManageUsersUsersFragment          ──▶ CreateEditViewManageUsersUsersActivity (empty stub!)
      ├── 1: ManageUsersPrimeUsersFragment     ──▶ CreateEditViewManageUsersPrimeUserActivity (empty stub!)
      ├── 2: ManageUsersStudentFragment        ──▶ CreateEditViewManageUsersStudentActivity
      ├── 3: ManageUsersTeacherFragment        ──▶ CreateEditViewManageUsersTeacherActivity
      ├── 4: ManageUsersParentsFragment        ──▶ CreateEditViewManageUsersGuardianActivity
      ├── 5: ManageUsersStaffFragment          ──▶ CreateEditViewManageUsersStaffActivity
      ├── 6: ManageUsersPrincipalFragment      ──▶ CreateEditViewManageUsersPrincipalActivity
      ├── 7: ManageUsersExStudentsFragment     ──▶ CreateEditViewManageUsersExStudentActivity
      ├── 8: ManageUsersSchoolAdminFragment    ──▶ CreateEditViewManageUsersSchoolAdminActivity
      ├── 9: ManageUsersTrusteeFragment        ──▶ CreateEditViewManageUsersTrusteeActivity
      └── 10: ManageUsersMainFragment          ──▶ CreateEditViewManageUsersMainActivity (empty stub!)

MainActivity (SchoolAdmin drawer -> "School Users")
 └── SchoolUsersActivity (ViewPagerSchoolUsersAdapter, 8 tabs)
      ├── 0..7: SchoolUsers{Students,Guardians,Teachers,Staff,Principals,ExStudents,Trustees,SchoolAdmins}Fragment
      │          └──▶ CreateEditViewManageUsers*Activity
      └── Teacher/Staff/Principal forms ──▶ EmployeeSubordinatesListActivity ──▶ CreateEmployeeSubordinateActivity

Student / Guardian / Employee quick links:
 ├── Guardian / Student drawer -> StudentActivity / StudentParentsListActivity
 ├── Teacher / Staff drawer -> SupervisorActivity
 └── FilterActivity (Stream & Course filter dialog/activity, 9 callers)
```

---

## Activities & Containers

### 1. `ManageUsers` (`ViewPagerManageUsersAdapter`, 11 Fragments)
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.ManageUsers`
- **Capture Status:** `captured` (`manage-users-{0..5,9,10}-*.png`; tabs 6–8 blocked by tab 7 preload crash)
- **Screenshots:** `marketing/screenshots/android-atlas/04-manage-users-and-school-users/manage-users-{0-users,1-prime-users,2-student,3-teacher,4-parents,5-staff,9-trustee,10-main}.png`
- **Layout XML:** `activity_base_1`
- **Intent Extras:** `pager_position` (`Int`, `0..10`)
- **Purpose & User Intent:** Global multi-tenant directory for `Main` super-admin to audit raw auth accounts (`Users`), `Prime Users`, and role profiles across every school in Aya.
- **11-Role + Staff-Tier Permissions Matrix:**

| Role | View | Create / Edit | Notes |
|---|---|---|---|
| `Main` | Yes (all 11 tabs) | Yes (`2..9` active; `0,1,10` stub forms) | Primary super-admin user console (`incomingJavaRefs = 34`) |
| `SchoolAdmin`, `Principal`, `Trustee` | No (`SchoolUsersActivity` instead) | No | Role guard redirects non-`Main` |
| All other roles | No | No | Locked |

- **UI Anatomy:** Toolbar displays legacy typo **"Mange users"** (missing `'a'`!), `SearchView`, 11 scrollable tabs (`USERS`, `PRIME USERS`, `STUDENT`, `TEACHER`, `PARENTS`, `STAFF`, `PRINCIPAL`, `EX-STUDENTS`, `SCHOOL ADMIN`, `TRUSTEE`, `MAIN`).
- **All 11 Tab Fragments & Capture Notes:**
  - Tab 0 `ManageUsersUsersFragment` (`captured` — `manage-users-0-users.png`): `POST /api/users/listOfUsers` -> `ManageUsersUsersModel` (`1`..`g`: userId, name, phone, email, abb, dateCreated, image, isOnline, isPrime, isBlocked, lastSeen, otpVerified, appVersion, primaryAccountType, schoolName). Displays active green check, phone/OTP verified icon (green vs red lock), and prime gold star.
  - Tab 1 `ManageUsersPrimeUsersFragment` (`captured` — `manage-users-1-prime-users.png`): `POST /api/users/listOfPrimeUsers` -> `ManageUsersPrimeUsersModel`.
  - Tab 2 `ManageUsersStudentFragment` (`captured` — `manage-users-2-student.png`): `POST /api/student/listOfPrimeStudents` -> `ManageUsersPrimeStudentsModel`.
  - Tab 3 `ManageUsersTeacherFragment` (`captured` — `manage-users-3-teacher.png`): `POST /api/teacher/listOfTeachers` -> `ManageUsersPrimeTeachersModel`.
  - Tab 4 `ManageUsersParentsFragment` (`captured` — `manage-users-4-parents.png`): `POST /api/guardian/listOfPrimeGuardians` -> `ManageUsersPrimeGuardiansModel`. *(Visual note: renders `"Student - null"` when `d` `studentName` is null.)*
  - Tab 5 `ManageUsersStaffFragment` (`captured` — `manage-users-5-staff.png`): `POST /api/staff/listOfStaff` -> `ManageUsersPrimeStaffModel`.
  - Tab 6 `ManageUsersPrincipalFragment` (`requires_extras` — blocked by adjacent Tab 7 preload crash): `POST /api/principal/listOfPrincipals` -> `ManageUsersPrimePrincipalsModel`.
  - Tab 7 `ManageUsersExStudentsFragment` (`requires_extras` — crashes on sandbox `exStudent/listOfExStudents` payload / ViewPager preload, blocking tabs 6, 7, 8): `POST /api/exStudent/listOfExStudents` -> `ManageUsersPrimeExStudentsModel`.
  - Tab 8 `ManageUsersSchoolAdminFragment` (`requires_extras` — blocked by adjacent Tab 7 preload crash): `POST /api/schoolAdmin/listOfSchoolAdmins` -> `ManageUsersPrimeSchoolAdminsModel`.
  - Tab 9 `ManageUsersTrusteeFragment` (`captured` — `manage-users-9-trustee.png`): `POST /api/trustee/listOfTrustees` -> `ManageUsersPrimeTrusteesModel`.
  - Tab 10 `ManageUsersMainFragment` (`captured` — `manage-users-10-main.png`): `POST /api/users/listOfPrimeMainUsers` -> `ManageUsersPrimeMainModel`.
- **MySQL Tables:** `users`, `prime_users`, `prime_students`, `prime_teachers`, `prime_guardians`, `prime_staff`, `prime_principals`, `prime_ex_students`, `prime_school_admin`, `prime_trustee`, `prime_main`.
- **Material 3 UX Modernization Notes:** Fix `"Mange users"` toolbar typo, replace 11 scrollable tabs with one searchable directory + Role filter chips (`All`, `Students`, `Teachers`, `Guardians`, `Staff`, `Leadership`, `Alumni`), and fix `"Student - null"` fallback formatting.

---

### 2. `SchoolUsersActivity` (`ViewPagerSchoolUsersAdapter`, 8 Fragments)
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.SchoolUsersActivity`
- **Capture Status:** `captured` *(all 8 tabs rendered cleanly after sandbox polymorphic dispatch fix across `ManageUsers*` vs `SchoolUsers*` endpoints)*
- **Screenshots:** `marketing/screenshots/android-atlas/04-manage-users-and-school-users/school-users-{0-students,1-guardians,2-teachers,3-staff,4-principals,5-ex-students,6-trustees,7-school-admins}.png`
- **Layout XML:** `activity_base_1`
- **Intent Extras:** `pager_position` (`Int`, `0..7`)
- **Purpose & User Intent:** Campus-scoped directory for `SchoolAdmin` to roster, inspect, edit, and onboard students, parents, teachers, staff, principals, alumni, trustees, and co-admins for `SCHOOL_ID`.
- **11-Role + Staff-Tier Permissions Matrix:** `SchoolAdmin` owns the standalone 8-tab activity (`incomingJavaRefs = 25`), while individual tab fragments are also embedded inside `DeskActivity`, `EvaluateActivity`, `FeesActivity`, `MedicalEmergencyListActivity`, and `TimetableActivity` for `TeacherTypeA/B`, `StaffTypeA-D`, `Principal`, and `Trustee`.
- **UI Anatomy & 8 Tab Fragments:** Toolbar `"School Users"`, search menu, scrollable tabs, swipe-to-refresh list, green `+` FAB, and per-row call button (`show_call_option`) + class section headers (`GRADE 10 - A`, `GRADE 10 - B`).
  - `0` `SchoolUsersStudentsFragment` (`captured` — `school-users-0-students.png`, `fragment_template_5`, `send_to` arg) -> `student/listOfPrimeStudents` (`SchoolUsersStudentListModel` + `SchoolUsersStudentHeadersModel`)
  - `1` `SchoolUsersGuardiansFragment` (`captured` — `school-users-1-guardians.png`, `fragment_template_1`, `send_to` arg) -> `guardian/listOfPrimeGuardians` (`SchoolUsersGuardianListModel` + `SchoolUsersGuardianHeadersModel`)
  - `2` `SchoolUsersTeachersFragment` (`captured` — `school-users-2-teachers.png`, `fragment_template_2`, `send_to`, `show_call_option`, `show_add_option`) -> `teacher/listOfTeachers` (`SchoolUsersTeachersModel` — displays job title, email, phone, and subjects)
  - `3` `SchoolUsersStaffFragment` (`captured` — `school-users-3-staff.png`, `fragment_template_2`, `send_to`) -> `staff/listOfStaff` (`SchoolUsersStaffModel`)
  - `4` `SchoolUsersPrincipalsFragment` (`captured` — `school-users-4-principals.png`, `fragment_template_2`, `send_to`) -> `principal/listOfPrincipals` (`SchoolUsersPrincipalsModel`)
  - `5` `SchoolUsersExStudentsFragment` (`captured` — `school-users-5-ex-students.png`, `fragment_template_2`, `send_to`) -> `exStudent/listOfExStudents` (`SchoolUsersExStudentListModel` + `SchoolUsersExStudentHeadersModel`)
  - `6` `SchoolUsersTrusteesFragment` (`captured` — `school-users-6-trustees.png`, `fragment_template_2`, `send_to`) -> `trustee/listOfTrustees` (`SchoolUsersTrusteesModel`)
  - `7` `SchoolUsersSchoolAdminsFragment` (`captured` — `school-users-7-school-admins.png`, `fragment_template_2`, `send_to`) -> `schoolAdmin/listOfSchoolAdmins` (`SchoolUsersSchoolAdminsModel`)
- **Legacy App Bug & Sandbox Note:** Identical URL paths (`guardian/listOfPrimeGuardians`, `teacher/listOfTeachers`, etc.) expect different JSON keys/types depending on whether `ManageUsers` or `SchoolUsersActivity` called them (`[]` vs `{}` vs `int`/`String`). On `school-users-0-students.png`, the bottom-right avatar badge `"Gr"` clips `"Grade 10"` at small badge width.
- **Material 3 UX Modernization Notes:** Standardize backend responses on a single canonical user-directory envelope schema (`{ items, groups, error }`) so `ManageUsers` and `SchoolUsersActivity` share one response contract, fix clipped grade-pill badges on student avatars, and replace raw `"Subjects - teacherSubjects_1"` keys with human-readable subject chips.

---

### 3–8. Companion Directory & Hierarchy Activities

#### 3. `StudentActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.StudentActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/04-manage-users-and-school-users/student-activity.png`)
- **Layout XML:** `activity_student`
- **Permissions:** `GuardianTypeA/B/C` (`incomingJavaRefs = 33`), `SchoolAdmin`.
- **UI Anatomy:** Displays linked child's read-only profile fields (`edit_text_name`, `edit_text_roll_number`, `edit_text_abb`, `edit_text_class_teacher`, `edit_text_division`, `edit_text_class`, `edit_text_phone_number` + `fab_call`, `edit_text_email_address` + `fab_email`, `edit_text_skype_id` + `fab_skype`, `fab_send`).
- **Legacy API & Tables:** Reads cached `registration_account_student` (`prime_students`, `school_class`, `school_div`).
- **Material 3 UX Notes:** Replace read-only `EditText` boxes + legacy Skype field with clean `ListItem` rows and single `Call` / `Email` / `Message Teacher` action pills.

#### 4. `StudentParentsListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.StudentParentsListActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/04-manage-users-and-school-users/student-parents-list.png`)
- **Layout XML:** `activity_base_1_list`
- **Permissions:** `Student` (`MaleStudentSr`, `FemaleStudentSr`; `incomingJavaRefs = 32`), `SchoolAdmin`.
- **UI Anatomy:** List of linked parents/guardians showing monogram/photo, name, relationship/sub-account type, phone, email, and app-activated indicator.
- **Legacy API & Tables:** `POST /api/student/myParents` (`student_id`) -> `StudentParentsListObjectModel` (`parents`: `List<StudentParentsListModel>`); tables `prime_guardians`, `prime_students`.
- **Material 3 UX Notes:** Add quick-call / emergency contact priority indicator.

#### 5. `SupervisorActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.SupervisorActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/04-manage-users-and-school-users/supervisor-activity.png`)
- **Layout XML:** `activity_supervisor` (`text_view_app_title`: `"Supervisor"`, `FloatingActionButton` `fab`)
- **Permissions:** `TeacherTypeA/B`, `StaffTypeA-D` (when `has_supervisor == 1`).
- **UI Anatomy:** Displays assigned reporting manager details + `fab` to message/request supervisor.
- **Legacy API & Tables:** Reads employee profile supervisor metadata (`employee_supervisors`).
- **Material 3 UX Notes:** Fold `"My Supervisor"` into the employee's `Profile / HR` screen alongside subordinates and review history.

#### 6. `EmployeeSubordinatesListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.EmployeeSubordinatesListActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/04-manage-users-and-school-users/employee-subordinates-list.png`)
- **Layout XML:** `activity_base_2_list`
- **Intent Extras:** `activity_title`, `employee_user_account_id` (`Int`), `employee_user_account_type` (`String`), `employee_name`, `employee_abb`, `employee_has_image`, `employee_image_link`
- **Permissions:** `SchoolAdmin`, `Principal` (accessed from `fab_subordinates` in Principal/Staff edit forms).
- **UI Anatomy:** List of reporting staff/teachers under the employee with `REMOVE` action and green `+` `fab_button_1` -> `CreateEmployeeSubordinateActivity`.
- **Legacy API & Tables:** `POST /api/employee/listOfEmployees` / `assign/listOfSubordinates`; table `employee_supervisors`.
- **Material 3 UX Notes:** Display interactive org-chart tree view for Principal -> Department Heads -> Teachers/Staff.

#### 7. `CreateEmployeeSubordinateActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.CreateEmployeeSubordinateActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/04-manage-users-and-school-users/create-employee-subordinate.png`)
- **Layout XML:** `activity_create_teacher_class` *(reused layout!)*
- **Intent Extras:** Same `employee_*` extras as `EmployeeSubordinatesListActivity`
- **Permissions:** `SchoolAdmin`.
- **UI Anatomy:** Reuses `activity_create_teacher_class` (`Teacher -` / `Class -` widgets dynamically relabeled for Manager + Subordinate picker + `fab_send`).
- **Legacy API & Tables:** `POST /api/assign/addSubordinate`; table `employee_supervisors`.
- **Material 3 UX Notes:** Allow multi-select subordinates directly inside `EmployeeSubordinatesListActivity` bottom sheet.

#### 8. `FilterActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.single.FilterActivity`
- **Capture Status:** `captured` (`marketing/screenshots/android-atlas/04-manage-users-and-school-users/filter-activity.png`)
- **Layout XML:** `activity_filter`
- **Permissions:** Shared helper (`incomingJavaRefs = 9`: `Guest`, `SchoolAdmin`, `Main` discovery/directory filters).
- **UI Anatomy:** Two cascading picker cards (`Stream` -> `button_select_stream` `"Select stream"`, `Course` -> `button_select_course` `"Select course"`). *(Layout bug: `text_view_stream_tag` literally says `"Course - "` instead of `"Stream - "`.)*
- **Legacy API & Tables:** Delegates to `SelectActivity` (`stream/selectStream`, `course/selectCourse`).
- **Material 3 UX Notes:** Replace separate `FilterActivity` screen with an in-place Material 3 `FilterChip` bar + bottom sheet.

#### 9. `FragmentDialogError` (DialogFragment)
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.FragmentDialogError`
- **Capture Status:** `requires_extras` *(Programmatic `DialogFragment` displayed on user/form validation or error dialogs)*
- **Layout XML:** `null` (built via `AlertDialog.Builder` / dialog helper)
- **Material 3 UX Notes:** Standardize error dialogs into `MaterialAlertDialogBuilder` with actionable retry/dismiss buttons.

---

## `createEditView/manageUsers/` Profile Forms (11 Activities)

> **Shared Form Pattern:** Active profile forms (`Student`, `Teacher`, `Guardian`, `Staff`, `Principal`, `ExStudent`, `Trustee`, `SchoolAdmin`) share `fab_edit` + `fab_send`, `check_box_has_image` (UCrop via `ImageCropResultActivity`), `first/middle/last_name`, `abb` (`<=3` chars), `date_of_birth`, `phone_number`, `email_address`, `local_address`, `skype_id`, `receive_sms_notification`, `activate_app`, `check_box_delete`, and the `Created by` footer card. Notice `fab_edit` overlaps the bottom-left input label in `Edit` mode across forms, and **all employee forms retain `edit_text_skype_id`**.

| # | Form Activity FQCN | Capture Status & Screenshot | Layout XML & Key Sections / Unique Fields | Exact API Endpoints & MySQL Tables |
|---|---|---|---|---|
| **10** | `CreateEditViewManageUsersStudentActivity` (`...manageUsers.CreateEditViewManageUsersStudentActivity`) | `captured` — `create-edit-mu-student.png` | `activity_create_edit_view_manage_users_student` — Registration ID, DOB, Sex spinner, Course/Year/School/Class/Division (`button_select_class`, `button_select_division`), Monitor & Roll #, `check_box_enable_location_tracking`, `check_box_is_junior`, Medical card (Blood group, Family doctor, Allergies, Special needs), **4 nested Guardian blocks** (Guardian 1–4 full PII + relationship + feedback/SMS/app toggles), FABs (`fab_documents` -> `EmployeeStudentDocumentsListActivity`, `fab_student_subjects` -> `StudentSubjectsListActivity`, `fab_send`, `fab_edit`) | `student/getIndividualStudent` (`student_id` -> `IndividualStudentModel` `1..k8`), `student/createUpdateStudentGuardianMedicalInformation` -> `ResponseObjectLimitModel` (`limit_reached`); tables: `prime_students`, `prime_guardians` |
| **11** | `CreateEditViewManageUsersTeacherActivity` | `captured` — `create-edit-mu-teacher.png` | `activity_create_edit_manage_users_teacher` — Bio (`is_public`, `job_title`, `qualification`, `bio`, `employed_since`), `check_box_can_upload_videos` *(bug: XML label literally says `"Teacher activate app"`!)*, Medical card, Employee reg ID, Shift start/end/working hours, `enable_auto_attendance`, `has_hourly_attendance`, `has_performance_reviews`, Supervisor selector, `fab_documents` | `teacher/getIndividualTeacher` (`IndividualTeacherModel`), `teacher/createUpdateTeacherEmployeeMedicalInformation`; tables: `prime_teachers`, `employee_supervisors` |
| **12** | `CreateEditViewManageUsersGuardianActivity` | `captured` — `create-edit-mu-guardian.png` | `activity_create_edit_view_manage_users_guardian` — Relationship, `can_leave_feedback`, linked `Student Class -> Division -> Student` selectors, SMS/app flags | `guardian/getIndividualGuardian` (`IndividualGuardianModel`), `guardian/createUpdateGuardian`; table: `prime_guardians` |
| **13** | `CreateEditViewManageUsersStaffActivity` | `captured` — `create-edit-mu-staff.png` | `activity_create_edit_view_manage_users_staff` — Same Bio + Medical + Shift/Attendance + Supervisor blocks as Teacher plus `spinner_employee_user_account_type` (`StaffTypeA/B/C/D`), plus `fab_documents`, `fab_salaries`, `fab_subordinates` | `staff/getIndividualStaff` (`IndividualStaffModel`), `staff/createUpdateStaffEmployeeMedicalInformation`; table: `prime_staff` |
| **14** | `CreateEditViewManageUsersPrincipalActivity` | `captured` — `create-edit-mu-principal.png` | `activity_create_edit_view_manage_users_principal` — Same Bio + Medical + Shift + Supervisor blocks plus Principal public welcome block (`edit_text_title`, `edit_text_message`, `edit_text_description`) and `fab_documents`, `fab_salaries`, `fab_subordinates` | `principal/getIndividualPrincipal` (`IndividualPrincipalModel`), `principal/createUpdatePrincipalEmployeeMedicalInformation`; table: `prime_principals` |
| **15** | `CreateEditViewManageUsersExStudentActivity` | `captured` — `create-edit-mu-ex-student.png` | `activity_create_edit_manage_users_ex_students` — Alumni `Ex Student class` / `Ex Student division` selectors, Sex spinner, DOB, SMS/app flags | `exStudent/getIndividualExStudent` (`IndividualExStudentModel`), `exStudent/createUpdateExStudent`; table: `prime_ex_students` |
| **16** | `CreateEditViewManageUsersTrusteeActivity` | `captured` — `create-edit-mu-trustee.png` | `activity_create_edit_manage_users_trustee` — Name, abb, DOB, `job_title`, sex spinner, contact/address/Skype, SMS/app flags | `trustee/getIndividualTrustee` (`IndividualTrusteeModel`), `trustee/createUpdateTrustee`; table: `prime_trustee` |
| **17** | `CreateEditViewManageUsersSchoolAdminActivity` | `captured` — `create-edit-mu-school-admin.png` | `activity_create_edit_manage_users_school_admin` — Name, abb, DOB, contact/address/Skype, `job_title`, sex spinner, SMS/app flags | `schoolAdmin/getIndividualSchoolAdmin` (`IndividualSchoolAdminModel`), `schoolAdmin/createUpdateSchoolAdmin`; table: `prime_school_admin` |
| **18** | `CreateEditViewManageUsersUsersActivity` | `captured` — `create-edit-mu-users.png` *(empty XML stub)* | `activity_create_edit_manage_users_users` — Empty `ConstraintLayout` stub (0 widgets; `onCreate` only calls `setContentView`) | Unused (`users/createUpdateUser` `used=false`) |
| **19** | `CreateEditViewManageUsersPrimeUserActivity` | `captured` — `create-edit-mu-prime-user.png` *(empty XML stub)* | `activity_create_edit_manage_users_prime_users` — Empty `ConstraintLayout` stub (0 widgets) | None |
| **20** | `CreateEditViewManageUsersMainActivity` | `captured` — `create-edit-mu-main.png` *(empty XML stub)* | `activity_create_edit_manage_users_main` — Empty `ConstraintLayout` stub (0 widgets) | Unused (`users/createUpdateMainUser` `used=false`) |

**Material 3 UX Modernization Notes (Forms 10–20):**
- Break the monolithic `CreateEditViewManageUsersStudentActivity` (with 4 inline Guardian sub-forms totaling ~75 fields in one `ScrollView`) into a 3-step Wizard (`Student Info` -> `Medical & Safety` -> `Linked Guardians`) backed by shared guardian records.
- Remove dead Skype inputs, fix `check_box_can_upload_videos`'s `"Teacher activate app"` copy-paste label, delete the 3 empty stub Activities (`Users`, `PrimeUser`, `Main`), and honor Aya's child safety rule by disabling student location-tracking / camera biometric prompts by default.
