# Domain 29 — Bus Fleet, Location Tracking & Medical Emergencies

> **Domain ID:** `29-bus-fleet-location-and-medical`  
> **Scope:** School bus fleet & driver roster (`SchoolStructureActivity` Tabs 3–4, `SchoolBusStudentsListActivity`, `CreateEditViewSchoolBusActivity`, `CreateEditViewSchoolBusDriverActivity`), parent & admin GPS tracking (`LocateMyChildActivity`, `LocateStudentListActivity` + `LocationSchoolUsersFragment`, `LocateStudentActivity`, legacy `MapsActivity` template), and campus medical emergency records (`MedicalEmergencyListActivity`, `MedicalEmergencyDetailsActivity`, `MedicalEmergencyStudentDetailsActivity`).  
> **Source Inventory:** `ui-inventory.json` (9 Domain-29 Activities + 3 Domain-29 Fragments, plus shared `SchoolUsers*` tabs hosted in `MedicalEmergencyListActivity`)  
> **Screenshot Root:** `marketing/screenshots/android-atlas/29-bus-fleet-location-and-medical/`

---

## Domain Summary & Capture Ledger

| Screen / Tab | FQCN | Screenshot / `capture_status` | Notes |
|---|---|---|---|
| `SchoolStructureSchoolBusFragment` | `in.thinktek.aayaa.ui.fragment.schoolStructure.SchoolStructureSchoolBusFragment` | `runtime_crash_legacy` | `SchoolStructureSchoolBusSimpleItem.bindViewHolder:166` NPE (`CircleImageView.setVisibility(int)` on null view) |
| `SchoolStructureSchoolBusDriversFragment` | `in.thinktek.aayaa.ui.fragment.schoolStructure.SchoolStructureSchoolBusDriversFragment` | `runtime_crash_legacy` | `SchoolStructureActivity` Tab 4 preloads adjacent Tab 3 (`SchoolBusFragment`), triggering `:166` NPE |
| `SchoolBusStudentsListActivity` | `in.thinktek.aayaa.ui.activity.list.SchoolBusStudentsListActivity` | `school-bus-students-list.png` (`captured`) | Bus passenger list with attendance status pills and `REMOVE` controls |
| `CreateEditViewSchoolBusActivity` | `in.thinktek.aayaa.ui.activity.createEditView.schoolStructure.CreateEditViewSchoolBusActivity` | `create-edit-school-bus.png` (`captured`) | Bus vehicle registration, capacity, model & manufacturer editor |
| `CreateEditViewSchoolBusDriverActivity` | `in.thinktek.aayaa.ui.activity.createEditView.schoolStructure.CreateEditViewSchoolBusDriverActivity` | `create-edit-school-bus-driver.png` (`captured`) | Bus driver profile & vehicle assignment editor |
| `LocateMyChildActivity` | `in.thinktek.aayaa.ui.activity.LocateMyChildActivity` | `locate-my-child.png` (`captured`) | Parent live map showing opt-in confirmation alert (`Child tracking feature not enabled`) |
| `LocateStudentListActivity` (`pagerPosition=0`) | `in.thinktek.aayaa.ui.activity.viewpager.LocateStudentListActivity` | `locate-student-list-students.png` (`captured`) | Hosts `LocationSchoolUsersFragment.newInstance(1)` (`Students` tab) |
| `LocationSchoolUsersFragment` (`pagerPosition=1`) | `in.thinktek.aayaa.ui.fragment.LocationSchoolUsersFragment` | `locate-student-list-employees.png` (`captured`) | Hosts `LocationSchoolUsersFragment.newInstance(0)` (`Employees` tab for `SchoolAdmin`/`Trustee`) |
| `LocateStudentActivity` | `in.thinktek.aayaa.ui.activity.LocateStudentActivity` | `locate-student-map.png` (`captured`) | Single user map pin with Directions FAB |
| `MapsActivity` | `in.thinktek.aayaa.tools.MapsActivity` | `maps-template.png` (`captured`, `zero_caller_template`) | Unused Android Studio sample map (`Marker in Sydney`, 0 callers) |
| `MedicalEmergencyListActivity` (4 tabs) | `in.thinktek.aayaa.ui.activity.viewpager.MedicalEmergencyListActivity` | `medical-emergency-list-{students,teachers,staff,principals}.png` (`captured`) | 4-role infirmary & emergency contact lookup directory (`Students`, `Teachers`, `Staff`, `Principals`) |
| `MedicalEmergencyDetailsActivity` | `in.thinktek.aayaa.ui.activity.single.MedicalEmergencyDetailsActivity` | `medical-emergency-details.png` (`captured`) | Staff/faculty emergency & medical details (`Name`, `DOB`, `Phone`, `Email`, `Local address`) |
| `MedicalEmergencyStudentDetailsActivity` | `in.thinktek.aayaa.ui.activity.single.MedicalEmergencyStudentDetailsActivity` | `medical-emergency-student-details.png` (`captured`) | Student emergency & medical details (`Class`, `Division`, `DOB`, `Phone`, guardian contacts) |

---

## 1. Bus Fleet & Driver Management

### 1.1 `SchoolStructureSchoolBusFragment` & `SchoolStructureSchoolBusDriversFragment`
1. **Screen IDs & FQCNs:**
   - `29-bus-fleet-location-and-medical/school-structure-school-bus` (`in.thinktek.aayaa.ui.fragment.schoolStructure.SchoolStructureSchoolBusFragment`) — `SchoolStructureActivity` Tab 3 (`capture_status: runtime_crash_legacy`)
   - `29-bus-fleet-location-and-medical/school-structure-bus-drivers` (`in.thinktek.aayaa.ui.fragment.schoolStructure.SchoolStructureSchoolBusDriversFragment`) — `SchoolStructureActivity` Tab 4 (`capture_status: runtime_crash_legacy`)
2. **Purpose & Navigation Path:** Accessed from Navigation Drawer -> `School Structure` -> `School Bus` (Tab 3) & `Bus Drivers` (Tab 4). Lists all school buses (route name, capacity, assigned driver, GPS tag) and bus drivers; tapping a bus opens `SchoolBusStudentsListActivity`, while `#fab_button_1` launches `CreateEditViewSchoolBusActivity` or `CreateEditViewSchoolBusDriverActivity`.
3. **11-Role + Staff-Tier Permissions Matrix:**

| Role / Tier | Access | Capabilities |
|---|---|---|
| `SchoolAdmin`, `Trustee` | Full Tab 3–4 access | View buses/drivers, create/edit vehicles & drivers, manage bus student rosters |
| `Principal` | Read + roster view | Inspect bus routes & passengers |
| `Teacher` (`TeacherTypeA`/`B`) | Read-only (when permitted in `SchoolStructureActivity`) | View student bus assignments |
| `Staff` (`StaffTypeA`..`D`) | `StaffTypeB`/`D` fleet ops view; `StaffTypeA`/`C` hidden | Driver/transport staff coordination |
| `Guardian` (`A`/`B`), `Student` (`Sr`/`Jr`), `ExStudent`, `Guest`, `Main` | Hidden | Parents view bus ETA/location via `LocateMyChildActivity` |

4. **UI Anatomy & Legacy Failure Cause:**
   - Uses `fragment_template_2` (`SwipeRefreshLayout` + `RecyclerView #recycler_view` + `#fab_button_1` + `menu_just_search_white`).
   - **Root Defect:** `SchoolStructureSchoolBusSimpleItem.bindViewHolder:166` invokes `CircleImageView.setVisibility(int)` on an uninitialized/null `CircleImageView` field whose ID is absent or mismatched in its row XML layout, throwing `NullPointerException` on Tab 3 and any adjacent ViewPager tab (`Tab 4`).
5. **Exact Legacy API Endpoints, `@SerializedName` & MySQL Tables:**
   - **Endpoints:** `POST schoolStructure/listOfSchoolBus` (`SchoolStructureSchoolBusObjectModel` -> `school_bus:List<SchoolStructureSchoolBusModel>`), `POST schoolStructure/listOfSchoolBusDrivers` (`SchoolStructureSchoolBusDriversObjectModel`)
   - **Tables:** `school_bus`, `school_bus_drivers`, `school_bus_students`
6. **Material 3 UX Modernization Notes:**
   - Replace ViewHolder view lookup with ViewBinding (`@NonNull` `ShapeableImageView` monogram fallback) and add an M3 `TopAppBar` route badge showing `Active` / `En Route` / `Idle` telemetry chips.

### 1.2 `SchoolBusStudentsListActivity`
1. **Screen ID & FQCN:** `29-bus-fleet-location-and-medical/school-bus-students-list` (`in.thinktek.aayaa.ui.activity.list.SchoolBusStudentsListActivity`)
   - **Screenshot:** `marketing/screenshots/android-atlas/29-bus-fleet-location-and-medical/school-bus-students-list.png` (`capture_status: captured`)
2. **Purpose & Navigation Path:** Shows all students enrolled on a specific bus (`school_bus_id` extra), opened by tapping a bus card in `SchoolStructureSchoolBusFragment`.
3. **11-Role Permissions:** `SchoolAdmin` & `Trustee` (add/remove students via `#fab_button_1` & `REMOVE`); `Principal` / `StaffTypeD` (read-only/roll-call); hidden for `Student`, `Guardian`, `Guest`.
4. **Full UI Anatomy:**
   - `activity_base_2_list`: Dark header toolbar (`Bus Route B2 - Morning`) + search icon (`menu_just_search_white`), `RecyclerView`, and `#fab_button_1` (gold `+` FAB to add students).
   - **Populated Row Card:** Blue monogram circle (`RD`, `AP`, `AV`, `DK`) with online status dot, student/route title, class/division subtitle (`Class - Grade 10, Division - Grade ...`), color-coded attendance chip (`Absent` red, `Present` green, `Late` amber, `Pending` purple), home pickup address, and right-aligned destructive red `REMOVE` button (`#button_remove`).
5. **API & MySQL Tables:**
   - **Endpoints:** `POST schoolStructure/listOfSchoolBusStudents` (params: `school_bus_id`, standard auth envelope), `POST schoolStructure/addRemoveSchoolBusStudent` (`school_bus_id`, `student_id`, `type`)
   - **Models:** `SchoolBusStudentsObjectModel` (`students:List<SchoolBusStudentsModel>`)
   - **Tables:** `school_bus_students`, `school_bus`, `prime_students`
6. **Material 3 UX Modernization Notes:**
   - Replace aggressive full-width red `REMOVE` buttons on every list row with an overflow `MoreVert` menu (`Remove from route`, `Call guardian`, `Board / Alight toggle`) and add swipe-down summary chips (`18 Boarded · 2 Absent`).

### 1.3 `CreateEditViewSchoolBusActivity` & `CreateEditViewSchoolBusDriverActivity`
1. **Screen IDs & FQCNs:**
   - `29-bus-fleet-location-and-medical/create-edit-school-bus` (`in.thinktek.aayaa.ui.activity.createEditView.schoolStructure.CreateEditViewSchoolBusActivity`, `create-edit-school-bus.png`, `captured`)
   - `29-bus-fleet-location-and-medical/create-edit-school-bus-driver` (`in.thinktek.aayaa.ui.activity.createEditView.schoolStructure.CreateEditViewSchoolBusDriverActivity`, `create-edit-school-bus-driver.png`, `captured`)
2. **Purpose & Navigation Path:** Launched from `#fab_button_1` (create) or row tap (edit/view) in Tabs 3 & 4 of `SchoolStructureActivity`.
3. **11-Role Permissions:** Create/Edit/Delete for `SchoolAdmin` & `Trustee`; View-only for `Principal`; inaccessible to all other roles.
4. **Full UI Anatomy & Validation:**
   - **Bus Form (`activity_create_edit_school_bus`):** `CheckBox #check_box_has_image` (`Bus has image`), `EditText #edit_text_bus_name` (`0/150`), `EditText #edit_text_abb` (`0/3`), `EditText #edit_text_capacity` (`0/3` numeric), `EditText #edit_text_model_name` (`0/150`), `EditText #edit_text_manufacturer_name`, registration plate & route notes, driver selector button, `#check_box_delete`, `#fab_edit` + `#fab_send`.
   - **Driver Form (`activity_create_edit_school_bus_driver`):** Driver photo (`circle_image_view`), `first_name`, `middle_name`, `last_name`, `abb`, `phone_number`, `email_address`, `local_address`, `date_of_birth`, `sex` spinner, license number, `#check_box_activate_app`, `#check_box_receive_sms_notification`, `#fab_edit` + `#fab_send`.
5. **API & MySQL Tables:**
   - `POST schoolStructure/createUpdateSchoolBus`, `schoolStructure/getIndividualSchoolBus` (`IndividualSchoolBusObjectModel`)
   - `POST schoolStructure/createUpdateSchoolBusDriver`, `schoolStructure/getIndividualSchoolBusDriver` (`IndividualSchoolBusDriverObjectModel`)
   - **Tables:** `school_bus`, `school_bus_drivers`
6. **Material 3 UX Modernization Notes:**
   - Fix typo `"Manufacture name"` -> `"Manufacturer"`; validate vehicle capacity (`1..100`) and license expiry date with `MaterialDatePicker` instead of raw text input.

---

## 2. Live Location & Geofence Tracking

### 2.1 `LocateMyChildActivity`
1. **Screen ID & FQCN:** `29-bus-fleet-location-and-medical/locate-my-child` (`in.thinktek.aayaa.ui.activity.LocateMyChildActivity`)
   - **Screenshot:** `marketing/screenshots/android-atlas/29-bus-fleet-location-and-medical/locate-my-child.png` (`capture_status: captured`)
2. **Purpose & Navigation Path:** Accessed from Guardian Navigation Drawer -> `Locate My Child`. Displays child's last-known / live GPS position relative to campus and bus route.
3. **11-Role Permissions:** Exclusively `GuardianTypeA` & `GuardianTypeB` (plus linked children only); hidden from all other roles.
4. **UI Anatomy & Dialogs:**
   - `activity_locate_my_child`: Appbar (`Locate my child`), full-screen Google `SupportMapFragment`, zoom `+`/`-` controls, `#fab_directions` (blue bottom-left), child marker toggle FAB (blue smiley icon), recenter/target FAB (maroon top-right).
   - **Opt-In / Privacy Gate Dialog:** Immediately displays an `AlertDialog` titled `"Child tracking feature not enabled"` — *"You have not enabled the child tracking feature. Would you like to enable it right now ?"* with `NO` / `YES` buttons (gates location polling behind explicit guardian opt-in!).
5. **API & MySQL Tables:**
   - Reads/toggles guardian tracking preference (`PREFERENCE_FILE` / `users/updateLocationPreference` & `location/getChildLocation` / Firebase `location` node).
   - **Tables:** `location_students`, `prime_guardians`, `prime_students`, `school_bus`
6. **Material 3 UX Modernization Notes:**
   - Replace bare alert popup with an M3 `ModalBottomSheet` explaining battery usage, geofence alerts ("Arrived at campus", "Boarded Bus B2"), and privacy controls before requesting background/fine location consent. Enforce strict child-guardian consent & zero continuous background tracking without explicit school+guardian opt-in.

### 2.2 `LocateStudentListActivity` & `LocationSchoolUsersFragment`
1. **Screen IDs & FQCNs:**
   - Host & Adapter: `in.thinktek.aayaa.ui.activity.viewpager.LocateStudentListActivity` (`in.thinktek.aayaa.adapter.viewPagerAdapter.ViewPagerLocationSchoolUsersAdapter`)
   - `29-bus-fleet-location-and-medical/locate-student-list-students` (`LocationSchoolUsersFragment.newInstance(1)`, `locate-student-list-students.png`, `captured`)
   - `29-bus-fleet-location-and-medical/locate-student-list-employees` (`LocationSchoolUsersFragment.newInstance(0)`, `locate-student-list-employees.png`, `captured`)
2. **Purpose & Navigation Path:** Staff safety & attendance verification directory ("Locate students" / "Locate students and employees"), opened from Navigation Drawer -> `Locate`. `ViewPagerLocationSchoolUsersAdapter` binds `LocationSchoolUsersFragment.newInstance(1)` (`Students`) at position 0 and `LocationSchoolUsersFragment.newInstance(0)` (`Employees`) at position 1. Tapping any row launches `LocateStudentActivity` with that user's coordinates.
3. **11-Role Permissions (`LocateStudentListActivity` & `ViewPagerLocationSchoolUsersAdapter` switch):**
   - `Teacher`, `TeacherTypeA`, `Principal`: 1 tab (`Students`, title `"Locate students"`)
   - `Trustee`, `SchoolAdmin`: 2 tabs (`Students`, `Employees`, title `"Locate students and employees"`)
   - `TeacherTypeB`, `Staff`, `Guardian`, `Student`, `ExStudent`, `Guest`, `Main`: Not accessible (defaults to app restart!)
4. **UI Anatomy:** `activity_base_1` (`TabLayout` + `ViewPager` via `ViewPagerLocationSchoolUsersAdapter`) hosting `fragment_template_1` (`SwipeRefreshLayout` + sticky headers `"Outside"` / `"Inside"` campus geofence + `RecyclerView`). *(In offline/sandbox screenshot, the loading indicator completed against an empty location list leaving blank body area without an empty-state illustration.)*
5. **API & MySQL Tables:**
   - **Endpoint:** `POST location/listOfSchoolUsersLocation` (params: `is_students` `1`/`0`, standard auth envelope)
   - **Models:** `LocationStudentListObjectModel` -> `LocationStudentListModel`
   - **Tables:** `location_students`, `location_employees`, `geofence_schools`
6. **Material 3 UX Modernization Notes:**
   - Add a designed empty state (`"No active GPS pings in the last 15 minutes"` + `Refresh` CTA) instead of an empty white canvas when `listOfSchoolUsersLocation` returns zero rows. Add a campus boundary `Inside / Outside` summary header chip bar.

### 2.3 `LocateStudentActivity` & `MapsActivity`
1. **Screen IDs & FQCNs:**
   - `29-bus-fleet-location-and-medical/locate-student-map` (`in.thinktek.aayaa.ui.activity.LocateStudentActivity`, `locate-student-map.png`, `captured`)
   - `29-bus-fleet-location-and-medical/maps-template` (`in.thinktek.aayaa.tools.MapsActivity`, `maps-template.png`, `captured`, `zero_caller_template`)
2. **Purpose & Navigation Path:** `LocateStudentActivity` renders a single student/employee pin (`Locate student - Rohan Deshmukh`) from `LocationSchoolUsersFragment` row click (`locate_student_latitude`, `locate_student_longitude`, `locate_student_name`) with `#fab` launching external Google Maps navigation. `MapsActivity` is an unused IDE scaffold template (`Sydney -34, 151`) with zero callers (`zero_caller_template`).
3. **11-Role Permissions:** `LocateStudentActivity` matches `LocateStudentListActivity` (`SchoolAdmin`, `Trustee`, `Principal`, `TeacherTypeA`). `MapsActivity` should be deleted as dead code.
4. **Material 3 UX Modernization Notes:**
   - Add an M3 bottom sheet card on `LocateStudentActivity` showing last-seen timestamp, battery/accuracy indicator, distance from school geofence, and quick `Call Guardian` button alongside `Directions`. Delete `MapsActivity.java` and `activity_maps.xml` from target stacks.

---

## 3. Medical Emergency Records

### 3.1 `MedicalEmergencyListActivity`
1. **Screen ID & FQCN:** `29-bus-fleet-location-and-medical/medical-emergency-list` (`in.thinktek.aayaa.ui.activity.viewpager.MedicalEmergencyListActivity`)
   - **Screenshots:** `marketing/screenshots/android-atlas/29-bus-fleet-location-and-medical/medical-emergency-list-students.png`, `medical-emergency-list-teachers.png`, `medical-emergency-list-staff.png`, `medical-emergency-list-principals.png` (`capture_status: captured`)
2. **Purpose & Navigation Path:** Campus infirmary / emergency lookup directory opened from Navigation Drawer -> `Medical Emergency`. Reuses `SchoolUsersStudentsFragment`, `SchoolUsersTeachersFragment`, `SchoolUsersStaffFragment`, and `SchoolUsersPrincipalsFragment` in picker mode (`"MedicalEmergencyDetailsActivity"`) so row taps open emergency profile details.
3. **11-Role Permissions (`MedicalEmergencyListActivity` switch):**
   - `SchoolAdmin`: 4 tabs (`Students`, `Teachers`, `Staff`, `Principals`)
   - `Teacher`: 1 tab (`Students`)
   - `Staff`: 1 tab titled `Staff` *(legacy adapter bug: `ViewPagerMedicalEmergencyListAdapter.getItem(0)` ignores role and always instantiates `SchoolUsersStudentsFragment`!)*
   - `Guardian`, `Student`, `ExStudent`, `Guest`, `Main`, `Trustee`, `Principal`: Not wired in switch (triggers `Restart` fallback!)
4. **API & MySQL Tables:**
   - `POST schoolUsers/listOfStudents`, `schoolUsers/listOfTeachers`, `schoolUsers/listOfStaff`, `schoolUsers/listOfPrincipals`
   - **Tables:** `prime_students`, `prime_teachers`, `prime_staff`, `prime_principals`
5. **Material 3 UX Modernization Notes:**
   - Fix `ViewPagerMedicalEmergencyListAdapter` so `Staff` role actually renders `SchoolUsersStaffFragment`; add instant emergency quick-search across blood group (`O+`, `AB-`), allergy flags, and guardian ICE phone directly from the directory list without extra taps.

### 3.2 `MedicalEmergencyDetailsActivity` & `MedicalEmergencyStudentDetailsActivity`
1. **Screen IDs & FQCNs:**
   - `29-bus-fleet-location-and-medical/medical-emergency-details` (`in.thinktek.aayaa.ui.activity.single.MedicalEmergencyDetailsActivity`, `medical-emergency-details.png`, `captured`)
   - `29-bus-fleet-location-and-medical/medical-emergency-student-details` (`in.thinktek.aayaa.ui.activity.single.MedicalEmergencyStudentDetailsActivity`, `medical-emergency-student-details.png`, `captured`)
2. **Purpose & Navigation Path:** Read-only emergency responder dossier for a staff/faculty member (`MedicalEmergencyDetailsActivity`) or student (`MedicalEmergencyStudentDetailsActivity`), navigated from `MedicalEmergencyListActivity` row selection (`emergency_user_account_id`, `emergency_user_sub_account_type`, `emergency_user_name`, `emergency_user_image_link`, `emergency_user_has_image`).
3. **11-Role Permissions:** `SchoolAdmin`, `Teacher` (students), `Staff` (campus medical desk). Protected PII — never exposed to `Guest`, `ExStudent`, or peer `Student` accounts.
4. **Full UI Anatomy:**
   - Both render white `CardView` inside dark-themed scroll container with read-only `TextInputLayout` fields and inline quick-action gold circular FABs next to `Phone number` (dialer intent) and `Email address` (email intent), plus bottom-right `#fab` (send/SMS alert) and school doctor call button.
   - **Student fields (`medical-emergency-student-details.png`):** `Name` (`Rohan Deshmukh`), `Class` (`Grade 10`), `Division` (`Grade 10 - A`), `Date of birth` (`2026-12-20`), `Phone number` (`+910000000010`), `Blood group`, `Medical conditions / Allergies`, `Emergency contact 1 & 2`, `Family doctor`.
   - **Staff/Employee fields (`medical-emergency-details.png`):** `Name` (`Meera Kulkarni`), `Date of birth` (`2026-12-20`), `Phone number` (`+910000000010`), `Email address` (`student.rohan@aya.example.test`), `Local address` (`100 Sunrise Campus Road, Academic Park, Pune 411001`), `Blood group`, `Medical notes`, `Emergency contact`.
5. **API & MySQL Tables:**
   - **Endpoints:** `POST school/getMedicalDetails` (staff/employee) & `POST school/getMedicalStudentDetails` (student)
   - **Tables:** `prime_students_medical`, `prime_employees_medical`, `prime_guardians`
6. **Material 3 UX Modernization Notes:**
   - Promote **Blood Group**, **Critical Allergies / Conditions** (e.g., `"Peanut Allergy — EpiPen in Clinic"`), and **1-Tap Call Guardian / Call School Doctor** into a high-contrast red/amber M3 Emergency Banner pinned at the top of the screen instead of burying critical medical info below 6 address/email text inputs.
