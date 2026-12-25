# 00 — Role Shells & Global Navigation (`00-role-shells`)

Master entry points, role switching, theme system, ViewPager tab configurations, navigation drawers, and shared shell fragments across all **11 Aya user roles** and **sub-tiers**. Covers **7 Activities**, **4 Fragments**, and **1 ViewPagerAdapter** (`ViewPagerMainActivityAdapter`).

---

## 11-Role + Sub-Tier Shell Matrix

| Role Key | `USER_SUB_ACCOUNT_TYPE` | `USER_ACCOUNT_TYPE` | Home Shell Activity | Tabs (`MainActivity` / `ViewPagerMainActivityAdapter`) | Drawer Menu (`General.set*NavigationHeader`) | Capture Status & Screenshot |
|---|---|---|---|---|---|---|
| **1. Junior Kids** | `MaleStudentJr`, `FemaleStudentJr` | `student` | `MainKidsActivity` | N/A — 12-tile visual OS grid | None (tile-based OS) | `captured` — `kids-home-male.png`, `kids-home-female.png` |
| **2. Student (Sr)** | `Student`, `MaleStudent`, `FemaleStudent`, `MaleStudentSr`, `FemaleStudentSr` | `student` | `MainActivity` | 5: `T & A`, `Feedback`, `Assignments`, `E & R`, `Notifications` | `nav_menu_student_drawer` (27 items) | `captured` — `student-sr-home.png`, `student-sr-female-home.png`, `student-sr-drawer.png` |
| **3a. Teacher (Type A)** | `Teacher`, `TeacherTypeA` | `teacher` | `MainActivity` | 7: `T & A`, `Class`, `Feedback`, `Doubts`, `Assignments`, `E & R`, `Notifications` | `nav_menu_teacher_drawer` (27 items) | `captured` — `teacher-type-a-home.png`, `teacher-type-a-class-tab.png`, `teacher-type-a-drawer.png` |
| **3b. Teacher (Type B)** | `TeacherTypeB` | `teacher` | `MainActivity` | 6: `T & A`, `Feedback`, `Doubts`, `Assignments`, `E & R`, `Notifications` | `nav_menu_teacher_drawer` (27 items) | `captured` — `teacher-type-b-home.png` |
| **4a. Guardian (Type A)** | `Guardian`, `GuardianTypeA` | `guardian` | `MainActivity` | 5: `T & A`, `Feedback`, `Assignments`, `E & R`, `Notifications` | `nav_menu_guardian_type_a_drawer` (25 items) | `captured` — `guardian-type-a-home.png`, `guardian-type-a-drawer.png` |
| **4b. Guardian (Type B)** | `GuardianTypeB` | `guardian` | `MainActivity` | 4: `T & A`, `Assignments` *(broken!)*, `E & R`, `Notifications` | `nav_menu_guardian_type_b_drawer` (23 items) | `requires_extras` *(Legacy bug: `ViewPagerMainActivityAdapter` omits `case 1` -> `ErrorFragment` at tab 1, tab 2 `AssignmentsReceiveFragment` instantiated without `Bundle` args, and `GuardianTypeB` crashes on sandbox launch)* |
| **4c. Guardian (Type C)** | `GuardianTypeC` | `guardian` | `MainActivity` *(loops!)* | **NONE — unwired in `MainActivity` & `ViewPagerMainActivityAdapter`** | `nav_menu_guardian_type_c_drawer` (24 items, unwired) | `retired_excluded` *(Legacy defect: `General.getUserAccountTypeFromUserSubAccountType` maps `guardiantypec` -> `"guardian"`, but `MainActivity`'s theme/pager `switch` omits `"GuardianTypeC"`, hitting `default:` and infinitely restarting via `ACTION_MAIN`. `DemoSessionBootstrap` falls back to `GuardianTypeA`.)* |
| **5a. Staff (Type A)** | `Staff`, `StaffTypeA` | `staff` | `MainActivity` | 4: `Attendance`, `Notice`, `Holidays`, `Notifications` | `nav_menu_staff_drawer` (`nav_menu_staff_type_a_drawer`) | `requires_extras` *(Legacy bug: preloaded tab 1 `NoticesMyFragment` crashes in `NoticeMySubItem.java:93` because `list_item_notice_my.xml` uses `@+id/root_layout` while `NoticeMySubItem` looks up `R.id.view_news_root_layout` -> NPE)* |
| **5b. Staff (Type B)** | `StaffTypeB` | `staff` | `MainActivity` | 7: `Attendance`, `Notice`, `Holidays`, `HR`, `Leave applications`, `Performance Evaluation`, `Notifications` | `nav_menu_staff_type_b_drawer` | `requires_extras` *(Same `NoticeMySubItem.java:93` NPE on preloaded `NoticesMyFragment`)* |
| **5c. Staff (Type C)** | `StaffTypeC` | `staff` | `MainActivity` | 5: `Attendance`, `Notice`, `Holidays`, `Salaries`, `Notifications` | `nav_menu_staff_type_c_drawer` (22 items) | `requires_extras` *(Same `NoticeMySubItem.java:93` NPE on preloaded `NoticesMyFragment`)* |
| **5d. Staff (Type D)** | `StaffTypeD` | `staff` | `MainActivity` | 8: `Attendance`, `Notice`, `Holidays`, `Salaries`, `HR`, `Leave applications`, `Performance Evaluation`, `Notifications` | `nav_menu_staff_type_d_drawer` (21 items) | `requires_extras` *(Same `NoticeMySubItem.java:93` NPE on preloaded `NoticesMyFragment`)* |
| **6. Principal** | `Principal` | `principal` | `MainActivity` | 4: `Timetable`, `E & R`, `Absentees`, `Notifications` | `nav_menu_principal_drawer` (25 items) | `captured` — `principal-home.png`, `principal-drawer.png` |
| **7. Ex-Student (Alumni)** | `ExStudent`, `ExStudentMale`, `ExStudentFemale` | `exstudent` | `MainActivity` | 5: `News`, `Events`, `Chat`, `Results`, `Notifications` | `nav_menu_ex_student_drawer` (16 items) | `captured` — `ex-student-home.png`, `ex-student-female-home.png`, `ex-student-drawer.png` |
| **8. Guest** | `Guest` | `guest` | `MainActivity` | 6: `Map`, `Institutes`, `Vacancies`, `Notifications`, `Campus Buzz`, `Events` | `nav_menu_guest_drawer` (13 items) | `captured` — `guest-home-map.png`, `guest-home-institutes.png`, `guest-drawer.png` |
| **9. School Admin** | `SchoolAdmin` | `schooladmin` | `MainActivity` | 3 (fixed centered): `Overview`, `Dashboard`, `Notifications` | `nav_menu_school_admin_drawer` | `captured` — `school-admin-home.png`, `school-admin-dashboard-tab.png`, `school-admin-notifications-tab.png`, `school-admin-drawer.png` |
| **10. Trustee** | `Trustee` | `trustee` | `MainActivity` | 4: `Overview`, `E & R`, `Absentees`, `Notifications` | `nav_menu_trustee_drawer` (25 items) | `captured` — `trustee-home.png`, `trustee-drawer.png` |
| **11. Main (Super-Admin)** | `Main` | `main` | `MainActivity` | 5: `Client Requests`, `Reminders`, `Google Schools`, `Overview`, `Notifications` | `nav_menu_main_drawer` (20 items) | `captured` — `main-super-admin-home.png`, `main-super-admin-drawer.png` |

---

## Activities

### 1. `MainActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.MainActivity`
- **Capture Status:** `captured` (across `Student`, `TeacherTypeA/B`, `GuardianTypeA`, `Principal`, `SchoolAdmin`, `Trustee`, `ExStudent`, `Guest`, `Main`)
- **Screenshots:** `marketing/screenshots/android-atlas/00-role-shells/{student-sr-home,teacher-type-a-home,guardian-type-a-home,principal-home,school-admin-home,trustee-home,ex-student-home,guest-home-map,main-super-admin-home}.png` (and `*-drawer.png`)
- **Layout XML:** `activity_base_1` (`DrawerLayout` + `CoordinatorLayout` + `AppBarLayout` + `Toolbar` + `TabLayout` + `ViewPager` + `NavigationView`)
- **Adapter:** `ViewPagerMainActivityAdapter` (`FragmentPagerAdapter`, `BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT`)
- **Intent Extras:** `pager_position` (`Int`, initial tab index), `open_drawer` (`Boolean`, debug auto-open drawer)
- **Purpose & User Intent:** Universal role-adaptive tabbed workspace and side-drawer navigator for 10 non-junior roles. Dynamically styles theme (`MaleStudentTheme`, `FemaleStudentTheme`, `TeacherTheme`, `GuardianTheme`, `StaffTheme`, `PrincipalTheme`, `ExStudentMaleTheme`, `ExStudentFemaleTheme`, `SchoolAdmin`, `GuestTheme`, `MainTheme`, `TrusteeTheme`), toolbar school title, tab strip (`MODE_FIXED` for `SchoolAdmin`, `MODE_SCROLLABLE` for all others), and drawer items.
- **Permissions Matrix:** All non-junior roles except `GuardianTypeC` (which falls into `default:` and restarts the app in an infinite loop). Drawer visibility and `switch`-gated target activities enforce module RBAC.
- **UI Anatomy:**
  - `Toolbar`: Hamburger menu toggle (`ActionBarDrawerToggle`), school/brand title (`Sunrise Public School`), contextual `SearchView` menu item on searchable tabs.
  - `TabLayout` + `ViewPager`: Per-role tabs per table above.
  - `NavigationView`: Role-specific header (user avatar/monogram, name, role badge, school) + grouped navigation items (`Home`, role modules, `Settings`, `Aayaa`, `Thinktek`, `Help`, `Switch Account`, `Logout`, `Exit`, `App Version`).
  - Side effects on create: optional `GpsService` background location tracking if `gps_record == true`, `General.setResetUserOnline(this, "main_activity")` (`POST /api/users/setResetUserOnline`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/users/setResetUserOnline` (params: `is_online`, `activity_tag`) -> `ResponseObjectModel`.
  - Delegates tab data calls to tab fragments (`timetableAndAttendanceStudent`, `timetableAndAttendanceTeacher`, `listOfNotifications`, `schoolAdmin/overview`, `schoolAdmin/dashboard`, etc.).
- **Material 3 UX Modernization Notes:**
  - Replace 20-27 item legacy `NavigationDrawer` + 6-8 horizontally scrolled tabs with Material 3 `NavigationBar` (top 4-5 primary destinations) + compact overflow sheet (`More`), matching each persona's daily job rather than dumping 25 admin links in one list.
  - Fix `GuardianTypeC` missing `switch` branch and `GuardianTypeB` tab-1 index skip (`ErrorFragment`) + unparameterized `AssignmentsReceiveFragment`.
  - Fix `NoticeMySubItem` (`R.id.view_news_root_layout` vs `R.id.root_layout`) so `StaffTypeA-D` homes stop crashing on load.
  - Retire `ExStudent` / `Student` gender-based pink vs blue theme split (`MaleStudentTheme` / `FemaleStudentTheme`) in favor of cohesive Aya Material 3 role color tokens.

---

### 2. `MainKidsActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.MainKidsActivity`
- **Capture Status:** `captured`
- **Screenshots:** `marketing/screenshots/android-atlas/00-role-shells/kids-home-male.png`, `marketing/screenshots/android-atlas/00-role-shells/kids-home-female.png`
- **Layout XML:** `activity_main_kids_activity` (`RecyclerView` grid)
- **Intent Extras:** None (reads `registration_account_student` JSON from `SharedPreferences`)
- **Purpose & User Intent:** Simplified, child-safe 12-tile visual launcher for `MaleStudentJr` / `FemaleStudentJr` (`is_junior > 0`), eliminating text-heavy drawers and ERP modules in favor of large illustrated tap targets (`Videos`, `Games`, `Books`, `Apps`, `Friends`, `Teachers`, `Mom`, `Dad`, `Badges`, `Photos`, `Switch`, `Exit`).
- **Permissions Matrix:** `JuniorKids` (`MaleStudentJr`, `FemaleStudentJr`) only.
- **UI Anatomy:** 2-column / 3-column `RecyclerView` (`GalleryAdapter`) displaying 12 tiles:
  - `0` **Videos** -> `KidsLibraryActivity(type="videos")`
  - `1` **Games** -> `KidsLibraryActivity(type="games")`
  - `2` **Books** -> `KidsLibraryActivity(type="books")`
  - `3` **Apps** -> `KidsLibraryActivity(type="apps")`
  - `4` **Friends** -> classmates chat list (active if `chatActive > 0`)
  - `5` **Teachers** -> mentors chat list
  - `6` **Mom** (`hasGuardianOne`) -> 1-tap phone/Skype call (`guardianOnePhoneNumber`/`guardianOneSkypeId`)
  - `7` **Dad** (`hasGuardianTwo`) -> 1-tap phone/Skype call
  - `8` **Badges** -> Achievements
  - `9` **Photos** -> `My Memories` gallery
  - `10` **Switch** -> `AccountSelectionActivity` / `LoginActivity`
  - `11` **Exit** -> closes app
- **Legacy API Contract & MySQL Tables:** Reads cached `registration_account_student` (`RegistrationAccountStudent`), launches `student/listOfMyFriendsAndTeachers` when tapping Friends/Teachers.
- **Material 3 UX Modernization Notes:** Replace remote `tileUrl` generated bitmaps with crisp vector illustrations and accessible `contentDescription` labels; remove Skype ID fallback; enforce parental PIN/biometric gate on `Switch Account` and `Exit`, and follow the strict Aya safety rule: disable consumer Gemini / camera biometrics for under-18 child flows.

---

### 3. `AccountSelectionActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.AccountSelectionActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/00-role-shells/account-selection.png`
- **Layout XML:** `activity_account_selection` (`TextView` `text_view_app_title` `@string/title_select_an_account` + `RecyclerView`)
- **Intent Extras:** `switch_accounts` (`Boolean`)
- **Purpose & User Intent:** Multi-role / multi-persona account switcher displayed after Google Sign-In (`LoginActivity` / `registration/stage1`) or when tapping `"Switch account"` in the drawer, letting one `prime_user` pick which role (`Student`, `Teacher`, `Guardian`, `Staff`, `Principal`, `SchoolAdmin`, `Trustee`, `ExStudent`, `Guest`, `Main`) and school context to enter.
- **Permissions Matrix:** All authenticated users (populated dynamically from `RegistrationPrimeAccountsModel` & `RegistrationAccountsModel`).
- **UI Anatomy:** Full-screen dark/chalkboard grid listing role cards with colored circular icon/initials (`10` roles + debug persona launcher).
- **Legacy API Contract & MySQL Tables:** Reads `registration_prime_accounts` and `registration_accounts` saved from `POST /api/registration/stage1` (tables: `prime_users`, `users`, `prime_students`, `prime_teachers`, `prime_guardians`, `prime_staff`, `prime_principals`, `prime_school_admin`, `prime_trustee`, `prime_ex_students`).
- **Material 3 UX Modernization Notes:** Show school logo + role chip + unread count badge per persona card so users holding multiple roles (e.g., Teacher who is also a Parent at Sunrise Public School) distinguish accounts immediately.

---

### 4. `AccountStudentSelectionActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.AccountStudentSelectionActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/00-role-shells/account-student-selection.png`
- **Layout XML:** `activity_account_student_selection` (`text_view_app_title`: `"Select Student"` + `RecyclerView`)
- **Purpose & User Intent:** Child selector shown when a `Guardian` holds multiple enrolled children across classes/schools, binding `USER_ACCOUNT_ID` and `SCHOOL_ID` to the chosen student before opening `MainActivity`.
- **Permissions Matrix:** `GuardianTypeA`, `GuardianTypeB` (multi-child guardians).
- **UI Anatomy:** Header `"Select Student"` with vertical/grid list of linked child profiles (student name, class/division, school name, avatar/monogram).
- **Legacy API Contract & MySQL Tables:** Consumes `accounts` guardian child array from `POST /api/registration/stage1`; tables: `prime_guardians`, `prime_students`.
- **Material 3 UX Modernization Notes:** Support quick child switching via a persistent bottom sheet or TopAppBar dropdown inside the Guardian shell instead of requiring a full logout/re-login flow.

---

### 5. `AccountSchoolSelectionActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.start.AccountSchoolSelectionActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/00-role-shells/account-school-selection.png`
- **Layout XML:** `activity_base_list` (`Toolbar` + `SearchView` + `RecyclerView`)
- **Purpose & User Intent:** Multi-school picker for `Trustee`, `Main`, or multi-school admins/staff/teachers to select the active `SCHOOL_ID` (`prime_schools`) before entering `MainActivity`.
- **Permissions Matrix:** `Trustee`, `Main`, `SchoolAdmin`, multi-branch `Principal`/`Staff`.
- **UI Anatomy:** Toolbar, search bar, scrollable school cards displaying school monogram, school title, address/city, active status.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/registration/stage2` -> `AccountSchoolSelectionListObjectModel` (`schools`: `List<AccountSchoolSelectionListModel>`, `error_message`: `String`, `error`: `boolean`).
  - Table: `prime_schools`.
- **Material 3 UX Modernization Notes:** Surface school switcher inline in the drawer header (`SchoolAdmin` / `Trustee`) and show summary KPIs (active students, today's attendance %) per campus card.

---

### 6. `DashboardActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.DashboardActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/00-role-shells/dashboard-activity.png`
- **Layout XML:** `activity_dashboard` (minimal stub / empty `ConstraintLayout` container)
- **Purpose & User Intent:** Standalone analytics destination referenced by drawers (`SchoolAdmin`, `Main`, `Trustee`; `incomingJavaRefs = 28`), currently rendered as a mostly empty shell while live KPI cards reside in `DashboardFragment` (tab 1 of `SchoolAdmin`).
- **Permissions Matrix:** `SchoolAdmin`, `Trustee`, `Main`.
- **UI Anatomy:** Empty white container in current APK (`activity_dashboard.xml` has 0 interactive widgets; analytics actually live in `DashboardFragment`).
- **Legacy API Contract & MySQL Tables:** None directly on `DashboardActivity` (see `DashboardFragment`).
- **Material 3 UX Modernization Notes:** Consolidate `DashboardActivity` and `DashboardFragment` into one responsive KPI dashboard route so drawer navigation does not land on an empty screen.

---

### 7. `BaseActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.single.BaseActivity`
- **Capture Status:** `retired_excluded` (`layoutXml = null`, base/legacy template helper, `incomingJavaRefs = 1`)
- **Purpose & User Intent:** Empty legacy template superclass/stub not launched as a user screen.
- **Permissions Matrix:** Not user-reachable.
- **Material 3 UX Modernization Notes:** Remove unused template stub during migration.

---

## Shared Shell Fragments (4 Fragments)

### 8. `OverviewFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.home.OverviewFragment`
- **Capture Status:** `captured`
- **Screenshots:** `marketing/screenshots/android-atlas/00-role-shells/school-admin-home.png`, `trustee-home.png`
- **Layout XML:** `fragment_template_overview` (`SwipeRefreshLayout` + `RecyclerView` + FAB)
- **Used In:** `ViewPagerMainActivityAdapter` (`SchoolAdmin` tab 0, `Trustee` tab 0, `Main` tab 3)
- **Purpose & User Intent:** Primary executive health summary card stack for school leadership (`ACTIVE` subscription badge, activation date, notification hand-break toggle, `Exams today` / `Main exams` / `Pending results` / `Students results pending` counts, `Total lectures today` / `Ongoing` / `Upcoming` counters).
- **Permissions Matrix:** `SchoolAdmin`, `Trustee`, `Main`.
- **UI Anatomy:** 3+ stacked Material cards with centered `"ACTIVE"` green pill badge, boolean checkmark toggle (`"Stop all notifications -"`), and right-aligned pill count badges; edit FAB (`fab_edit`) opens `UpdateEditViewSchoolActivity` (`28-guest-school-microsites`).
- **Legacy API Contract & MySQL Tables:** `DatabaseSchoolAdminOverviewService` (`POST /api/subscription/overview` / `schoolAdmin/overview` -> `prime_schools`, `subscription_bill_paid`, `exams`, `timetable`).
- **Material 3 UX Modernization Notes:** Replace placeholder-like multi-line strings (`"Date activate - 2026-12-18 or Activated Jan 2026"`) and raw `"12 / 12 / 12"` badges with tappable KPI metric tiles that deep-link straight to Exams, Lectures, and Subscription Billing.

### 9. `DashboardFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.home.DashboardFragment`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/00-role-shells/school-admin-dashboard-tab.png`
- **Layout XML:** `fragment_template_1`
- **Used In:** `ViewPagerMainActivityAdapter` (`SchoolAdmin` tab 1)
- **Purpose & User Intent:** Displays school-wide operational metrics and counts (attendance rates, active counts, daily activity rollup) via `DatabaseSchoolAdminDashboardService`.
- **Permissions Matrix:** `SchoolAdmin`.
- **UI Anatomy:** Pull-to-refresh `RecyclerView` metric cards with colored category headers and tabular counters.
- **Legacy API Contract & MySQL Tables:** `DatabaseSchoolAdminDashboardService` (`schoolAdmin/dashboard`).
- **Material 3 UX Modernization Notes:** Upgrade static number rows to sparkline/donut attendance & fee collection charts (`aya_ui` analytics cards).

### 10. `NotificationsFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.fragment.home.NotificationsFragment`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/00-role-shells/school-admin-notifications-tab.png`
- **Layout XML:** `fragment_template_2` (with `fabDelete` bottom-right trash/clear FAB)
- **Used In:** `ViewPagerMainActivityAdapter` (last tab for 10 non-junior roles)
- **Purpose & User Intent:** Unified inbox for school/class/exam/attendance/notice push notifications with bulk dismiss action.
- **Permissions Matrix:** All 10 non-junior roles (scoped to current `USER_SUB_ACCOUNT_TYPE` + `USER_ACCOUNT_ID`).
- **UI Anatomy:** Notification cards with category icon/monogram, title, message, timestamp, and bottom-right `fabDelete` (`"Clear all dismissible notifications"`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/notification/listOfNotifications` -> `NotificationsObjectModel`
  - `POST /api/notification/deleteAllDismissibleNotifications` -> `ResponseObjectModel`
  - Tables: `notifications_students`, `notifications_teachers`, `notifications_guardians`, `notifications_staff`, `notifications_principals`, `notifications_school_admin`, `notifications_trustees`, `notifications_ex_students`.
- **Material 3 UX Modernization Notes:** Consolidate the 8 per-role `notifications_*` MySQL tables into a single indexed `notifications` feed with swipe-to-dismiss, unread indicator dots, and notification deep-links.

### 11. `ErrorFragment`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.ErrorFragment`
- **Capture Status:** `requires_extras` *(Reached only via `ViewPagerMainActivityAdapter` fallthrough bug on `GuardianTypeB` tab 1 (`"Assignments"`); `GuardianTypeB` crashes on sandbox launch due to the adapter mismatch)*
- **Layout XML:** `fragment_error` (`RelativeLayout` + centered `TextView` `@string/error_unformed_view_reached`)
- **Used In:** `ViewPagerMainActivityAdapter.getItem()` line 317 (`default` return)
- **Purpose & User Intent:** Fallback placeholder fragment when `ViewPagerMainActivityAdapter` has an unhandled `(USER_SUB_ACCOUNT_TYPE, position)` pair.
- **Material 3 UX Modernization Notes:** Eliminate `ErrorFragment` entirely by making tab definitions type-safe (`enum`/`sealed class` pairing tab label directly with target screen).
