# 07 — Attendance (`07-attendance`)

Daily and period-wise student roll call, daily and hourly employee attendance, absentee & defaulter tracking, home Timetable & Attendance (`T&A`) cards, and personal attendance drill-downs. Covers **7 Activities**, **11 Fragments**, and **1 ViewPagerAdapter** (`ViewPagerAttendanceAdapter`).

---

## Domain Navigation & Wiring

```
MainActivity (SchoolAdmin / Teacher / Staff drawer -> "Attendance")
 └── AttendanceActivity (ViewPagerAttendanceAdapter, 3–6 role-gated tabs)
      ├── AttendanceStudentDailyFragment       ──▶ AttendanceDailyStudentsListActivity
      ├── AttendanceStudentLectureFragment     ──▶ AttendancePeriodStudentsListActivity
      ├── AttendanceEmployeeDailyFragment      ──▶ AttendanceDailyEmployeesListActivity
      ├── AttendanceEmployeeHourlyFragment     ──▶ AttendanceHourlyEmployeesListActivity
      ├── AttendanceAbsenteeFragment           ──▶ AttendanceDaily/Period Students/Employees List
      └── AttendanceDefaultersListFragment     ──▶ AttendanceDefaulterStudentsListActivity

Home Screen (MainActivity ViewPager):
 ├── Student / Guardian Home Tab ──▶ TandAStudentFragment (today's lectures, 7-day strip, next holiday/exam)
 ├── Teacher Home Tab            ──▶ TandATeacherFragment + ClassFragment ("My Class" class-teacher card)
 └── Staff / Principal Home      ──▶ ClassFragment / TandATeacherFragment

DeskActivity ("Attendance" / "My Attendance" / "Defaulters List" tabs):
 ├── AttendanceStudentFragment (Student / Guardian personal daily + lecture history)
 └── AttendanceEmployeeFragment (Teacher / Principal personal daily + hourly shift logs)

Orphaned / Stub:
 └── AttendanceWandActivity (empty activity_attendance_magic ConstraintLayout stub)
```

---

## 11-Role + Staff-Tier Permissions Matrix (Domain Summary)

| Role / Tier | Attendance Access |
|---|---|
| `SchoolAdmin` | Full 6-tab `AttendanceActivity` (`Student Daily`, `Student Lecture`, `Employee Daily`, `Employee Hourly`, `Absentees`, `Defaulters List`) + take/edit any roster |
| `TeacherTypeA` | If `IS_CLASS_TEACHER`: 4 tabs (`Student Daily`, `Student Lecture`, `Absentees`, `Defaulters List`); otherwise 3 tabs (no `Student Daily`) + `TandATeacherFragment` + `ClassFragment` + `DeskActivity` `"My Attendance"` (`AttendanceEmployeeFragment`) |
| `TeacherTypeB` | Same 3 or 4 `AttendanceActivity` tabs (based on `IS_CLASS_TEACHER`) + `TandATeacherFragment` + `DeskActivity` `"My Attendance"` |
| `StaffTypeA`–`D` | 4-tab `AttendanceActivity` (`Employee Daily`, `Employee Hourly`, `Absentees`, `Defaulters List`) for HR/admin oversight + Home shift status |
| `Principal` | `DeskActivity` `"My Attendance"` (`AttendanceEmployeeFragment`) + `"Defaulters List"` (`AttendanceDefaultersListFragment`); direct `AttendanceActivity` drawer is absent |
| `Trustee` | High-level KPIs in `OverviewFragment` / `DashboardFragment` (drawer omits `AttendanceActivity`) |
| `MaleStudentSr`, `FemaleStudentSr`, `GuardianTypeA`, `GuardianTypeB` | View personal attendance summary in `TandAStudentFragment`, full history in `DeskActivity` -> `"Attendance"` (`AttendanceStudentFragment`), and defaulters status in `DeskActivity` -> `"Defaulters List"` |
| `JuniorKids` (`MainKidsActivity`) | `"Attendance"` tile -> personal child attendance (`AttendanceStudentFragment`) |
| `ExStudentMale/Female`, `Guest`, `Main` | Hidden (launching `AttendanceActivity` as an unsupported role triggers its `switch` `default` app-restart branch!) |

---

## Activities (7)

### 1. `AttendanceActivity` (`ViewPagerAttendanceAdapter`, 3–6 Tabs)
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.AttendanceActivity`
- **Capture Status:** `captured` *(all 6 tabs captured as `SchoolAdmin`)*
- **Screenshots:**
  - `marketing/screenshots/android-atlas/07-attendance/attendance-student-daily.png`
  - `marketing/screenshots/android-atlas/07-attendance/attendance-student-lecture.png`
  - `marketing/screenshots/android-atlas/07-attendance/attendance-employee-daily.png`
  - `marketing/screenshots/android-atlas/07-attendance/attendance-employee-hourly.png`
  - `marketing/screenshots/android-atlas/07-attendance/attendance-absentees.png`
  - `marketing/screenshots/android-atlas/07-attendance/attendance-defaulters.png`
- **Layout XML:** `activity_base_1`
- **Intent Extras:** `pager_position` (`Int`, `0..5`)
- **Purpose & User Intent:** Central attendance operations console for taking, auditing, and reviewing student and employee roll calls, absent rosters, and attendance-shortage defaulters.
- **UI Anatomy:** Navigation drawer toolbar `"Attendance"`, `SearchView`, and dynamic role-filtered tabs (`Student Daily`, `Student Lecture`, `Employee Daily`, `Employee Hourly`, `Absentees`, `Defaulters List`). Each list card shows session title, division/shift window (`08:00 - 09:00`), present/absent/total counters, and completion status (`Taken` vs `Pending`).
- **Material 3 UX Modernization Notes:** Split Student Roll Call, Staff Timekeeping, and Compliance/Defaulters into clear role-specific navigation destinations instead of restarting the entire app when an unsupported role hits `AttendanceActivity`'s `switch` default.

---

### 2. `AttendanceDailyStudentsListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.attendance.AttendanceDailyStudentsListActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/07-attendance/attendance-daily-students-list.png`
- **Layout XML:** `activity_base_attendance_list` (`Toolbar`, `SearchView`, `SwipeRefreshLayout`, `RecyclerView`, `AVLoadingIndicatorView`, `fab_button_1` submit FAB, `fab_button_2`)
- **Intent Extras:** `activity_title` (`String`), `attendance_daily_id` (`Int`), `attendance_taken` (`Int`)
- **Purpose & User Intent:** Interactive daily homeroom roll call for a division's students.
- **UI Anatomy:** Renders student rows (`Rohan Deshmukh`, `Asha Patel`, etc.) with roll number, avatar/monogram, interactive 10-day historical attendance dot/letter strip (`studentDayAttendance1..10` + `studentDayTag1..10`), and Present/Absent toggle switch/checkbox (`studentIsPresent`, `studentIsExpected`). Tapping `fab_button_1` submits bulk attendance.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/attendance/listOfStudentsForDailyAttendance` (`attendance_daily_id`) -> `AttendanceDailyStudentListModel` (`1`..`a` 10-day letters, `b`..`k` tags, `l` name, `m` abb, `o` image, `p` subAccountType, `q` isExpected, `r` rollNo, `s` attendanceDailyStudentListId, `t` taken, `u` isPresent)
  - `POST /api/attendance/submitDailyStudentAttendance` -> `ResponseAttendanceModel` (`result`, `message`)
  - Tables: `attendance_daily`, `attendance_daily_student_list`
- **Material 3 UX Modernization Notes:** Add `"Mark All Present"` quick-chip in the toolbar, offline optimistic queue with sync badge, and instant undo snackbar before finalizing.

---

### 3. `AttendancePeriodStudentsListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.attendance.AttendancePeriodStudentsListActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/07-attendance/attendance-period-students-list.png`
- **Layout XML:** `activity_base_attendance_list`
- **Intent Extras:** `activity_title` (`String`), `attendance_period_id` (`Int`), `attendance_taken` (`Int`)
- **Purpose & User Intent:** Per-lecture roll call used by subject teachers during a specific scheduled period (`attendance_period`).
- **UI Anatomy:** Identical roll-call pattern to `AttendanceDailyStudentsListActivity`, showing the past 10 lecture marks (`studentDayAttendance1..10`, `numberOfLectures`) and Present toggle + submit FAB (`fab_button_1`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/attendance/listOfStudentsForPeriodAttendance` (`attendance_period_id`) -> `AttendancePeriodStudentListModel` (`1`..`a`, `b` id, `c` isPresent, `d` isExpected, `e` name, `i` rollNumber, `k` taken, `l` numberOfLectures)
  - `POST /api/attendance/submitPeriodStudentAttendance` -> `ResponseAttendanceModel`
  - Tables: `attendance_period`, `attendance_period_student_list`
- **Material 3 UX Modernization Notes:** Pre-fill expected absences from approved leave requests (`request_class_teacher`) and daily homeroom attendance so subject teachers only confirm exceptions.

---

### 4. `AttendanceDailyEmployeesListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.attendance.AttendanceDailyEmployeesListActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/07-attendance/attendance-daily-employees-list.png`
- **Layout XML:** `activity_base_attendance_list`
- **Intent Extras:** `activity_title` (`String`), `employee_attendance_daily_id` (`Int`), `attendance_taken` (`Int`)
- **Purpose & User Intent:** Daily staff & teacher attendance verification for HR / `StaffTypeA-D` / `SchoolAdmin`.
- **UI Anatomy:** Employee rows showing name, job title, shift start (`shiftStartFinal`), online indicator (`userIsOnline`), status flags (`isExpired`, `isPending`, `isLive`, `isLate`), 10-day attendance strip (`employeeDayAttendance1..10`, `employeeDayTag1..10`), and Present toggle + submit FAB.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/attendance/listOfEmployeesForDailyAttendance` (`employee_attendance_daily_id`) -> `AttendanceDailyEmployeeListModel` (`1`..`0`)
  - `POST /api/attendance/submitDailyEmployeeAttendance` -> `ResponseAttendanceModel`
  - Tables: `employee_attendance_daily`, `employee_list_daily_attendance`
- **Material 3 UX Modernization Notes:** Separate geofenced/QR self-check-in badges from manual HR overrides clearly, and surface `isLate` / `check_in_submitted` times inline.

---

### 5. `AttendanceHourlyEmployeesListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.attendance.AttendanceHourlyEmployeesListActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/07-attendance/attendance-hourly-employees-list.png`
- **Layout XML:** `activity_base_attendance_list`
- **Intent Extras:** `activity_title` (`String`), `employee_attendance_hourly_id` (`Int`), `attendance_taken` (`Int`)
- **Purpose & User Intent:** Hourly employee time-slot attendance audit and override screen.
- **UI Anatomy:** Similar to `AttendanceDailyEmployeesListActivity`, displaying `attendanceHour` and `numberOfShiftHours` alongside Present toggle and submit FAB.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/attendance/listOfEmployeesForHourlyAttendance` (`employee_attendance_hourly_id`) -> `AttendanceHourlyEmployeeListModel` (`1`..`y`)
  - `POST /api/attendance/submitHourlyEmployeeAttendance` -> `ResponseAttendanceModel`
  - Tables: `employee_attendance_hourly`, `employee_list_hourly_attendance`
- **Material 3 UX Modernization Notes:** Collapse daily and hourly staff attendance into one staff timesheet view with expandable hourly punch logs.

---

### 6. `AttendanceDefaulterStudentsListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.attendance.AttendanceDefaulterStudentsListActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/07-attendance/attendance-defaulter-students-list.png`
- **Layout XML:** `activity_base_1_list`
- **Intent Extras:** `defaulters_list_id` (`Int`), `activity_title` (`String`)
- **Purpose & User Intent:** Drill-down roster listing every student below minimum attendance threshold for a published defaulters batch, with quick parent/student call action.
- **UI Anatomy:** List items showing student avatar, name, `lecturesAttended / totalLectures`, attendance percentage badge (`attendancePercentage%`), and phone call button (`studentPhoneNumber`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/attendance/listOfStudentsForDefaultersList` (`defaulters_list_id`) -> `AttendanceDefaulterStudentsModel` (`1`..`b`: defaultersListStudentId, studentId, totalLectures, lecturesAttended, studentName, subAccountType, abb, hasImage, imageLink, phoneNumber, attendancePercentage)
  - Tables: `attendance_defaulters_list`, `attendance_defaulters_list_students`
- **Material 3 UX Modernization Notes:** Add bulk `"Notify Guardians"` button (respecting parent notification preferences) and threshold filter slider (`<75%`, `<65%`).

---

### 7. `AttendanceWandActivity` *(Empty Stub)*
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.single.AttendanceWandActivity`
- **Capture Status:** `captured` *(blank empty stub render confirmed via visual inspection)*
- **Screenshot:** `marketing/screenshots/android-atlas/07-attendance/attendance-wand.png`
- **Layout XML:** `activity_attendance_magic` *(empty `ConstraintLayout` with 0 child views!)*
- **Intent Extras:** None (`incomingJavaRefs = 0` — unused unreferenced prototype for quick-magic/BLE/QR attendance)
- **Purpose & User Intent:** Abandoned quick-attendance ("magic wand") prototype (`onCreate` only calls `setContentView(R.layout.activity_attendance_magic)`).
- **Material 3 UX Modernization Notes:** Retire/remove `AttendanceWandActivity`; if automated check-in is desired in Aya v1+, build an explicit QR/NFC/manual roll-call mode without under-18 child camera biometrics.

---

## Fragments (11)

| # | Fragment FQCN | Layout XML & Args | Capture & Usage | API & `@SerializedName` Model Fields |
|---|---|---|---|---|
| **1** | `in.thinktek.aayaa.ui.fragment.attendance.AttendanceStudentDailyFragment` | `fragment_template_1` (`[]`) | `captured` — `attendance-student-daily.png` (`AttendanceActivity` Tab) | `POST /api/attendance/listOfStudentDailyAttendance` -> `AttendanceStudentDailyModel` (`1`..`d`: id, title, division, total, present, absent, taken, start/end, isToday) |
| **2** | `in.thinktek.aayaa.ui.fragment.attendance.AttendanceStudentLectureFragment` | `fragment_template_1` (`[]`) | `captured` — `attendance-student-lecture.png` | `POST /api/attendance/listOfStudentLectureAttendance` -> `AttendanceStudentLectureModel` (`1`..`f`: id, title, division, periodNumber, subjectTitle, total/present/absent) |
| **3** | `in.thinktek.aayaa.ui.fragment.attendance.AttendanceEmployeeDailyFragment` | `fragment_template_1` (`[]`) | `captured` — `attendance-employee-daily.png` | `POST /api/attendance/listOfEmployeeDailyAttendance` -> `AttendanceEmployeeDailyModel` (`1`..`d`) |
| **4** | `in.thinktek.aayaa.ui.fragment.attendance.AttendanceEmployeeHourlyFragment` | `fragment_template_1` (`[]`) | `captured` — `attendance-employee-hourly.png` | `POST /api/attendance/listOfEmployeeHourlyAttendance` -> `AttendanceEmployeeHourlyModel` (`1`..`b`) |
| **5** | `in.thinktek.aayaa.ui.fragment.attendance.AttendanceAbsenteeFragment` | `fragment_template_1` (`[]`) | `captured` — `attendance-absentees.png` | `POST /api/attendance/listOfAbsenteeAttendance` -> `AttendanceAbsenteesHeadersModel` (`1`: `headerTitle`) + daily/period/employee absentee cards |
| **6** | `in.thinktek.aayaa.ui.fragment.attendance.AttendanceDefaultersListFragment` | `fragment_template_1` (`[]`) | `captured` — `attendance-defaulters.png` (also embedded in `DeskActivity` `"Defaulters List"` tab) | `POST /api/attendance/listOfDefaultersList` -> `AttendanceDefaultersListModel` (`1`..`7`: defaultersListId, isFinal, startTime, endTime, numberOfStudents, title, studentExistsInDefaultersList) |
| **7** | `in.thinktek.aayaa.ui.fragment.attendance.my.AttendanceEmployeeFragment` | `fragment_template_1` (`select_id`, `type`) | `captured` — `marketing/screenshots/android-atlas/09-desk-lectures-and-sessions/desk-teacher-my-attendance.png` | `POST /api/attendance/studentAttendance` *(polymorphic employee payload: sets `AttendanceMyEmployeeHourlyModel."a"` (`isToday`) + `"4"` headers + `AttendanceMyEmployeeDailyModel`)* |
| **8** | `in.thinktek.aayaa.ui.fragment.attendance.my.AttendanceStudentFragment` | `fragment_template_1` (`select_id`) | `requires_extras` *(embedded inside `DeskActivity` `"Attendance"` tab for Student/Guardian & `StudentActivity` `in.thinktek.aayaa.ui.activity.StudentActivity`)* | `POST /api/attendance/studentAttendance` -> `AttendanceMyStudentDailyModel` (`2`..`f`), `AttendanceMyStudentLectureModel` (`2`..`m`), `AttendanceMyStudentLectureHeadersModel` (`1`..`2`) |
| **9** | `in.thinktek.aayaa.ui.fragment.home.TandAStudentFragment` | `fragment_template_1` (`[]`) | `captured` — `marketing/screenshots/android-atlas/00-role-shells/student-sr-home.png`, `marketing/screenshots/android-atlas/00-role-shells/guardian-type-a-home.png` | `POST /api/student/timetableAndAttendanceStudent` -> `TandATodayAttendanceModel`, `TandATimetableLecturesModel`, `TandAWeeksAttendanceDaysModel` (7-day strip `t_and_a["3"]["1"]`), `NextHoliday`, `NextExam` |
| **10** | `in.thinktek.aayaa.ui.fragment.home.TandATeacherFragment` | `fragment_template_1` (`[]`) | `captured` — `marketing/screenshots/android-atlas/00-role-shells/teacher-type-a-home.png`, `marketing/screenshots/android-atlas/00-role-shells/teacher-type-b-home.png` | `POST /api/teacher/timetableAndAttendanceTeacher` -> `TandATodayAttendanceModel`, `TandATimetableLecturesModel`, 7-day strip, `NextHoliday`, `NextExam` |
| **11** | `in.thinktek.aayaa.ui.fragment.home.ClassFragment` | `fragment_template_2` (`[]`) | `captured` — `marketing/screenshots/android-atlas/00-role-shells/teacher-type-a-class-tab.png` | `POST /api/teacher/myClass` / `student/myClass` -> Homeroom class teacher card, class monitor roster, daily roll-call summary, and linked student overview |

> **Legacy NPE Trap (`DatabaseAttendanceEmployeeService` lines 761 & 794):** `AttendanceEmployeeFragment` crashes with a `NullPointerException` when `AttendanceMyEmployeeHourlyModel."a"` (`isToday`) is `1` and expected current-day hourly/header keys are missing, or when `attendance/studentAttendance` omits `"4"` date headers alongside hourly rows.
