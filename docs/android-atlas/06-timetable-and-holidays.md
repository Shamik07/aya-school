# 06 — Timetable & Holidays (`06-timetable-and-holidays`)

Master campus timetable scheduling (`TimetableActivity`, `TimetableUpcomingTemplateActivity`), daily period and recurring weekly template CRUD (`CreateEditViewTimetableDailyActivity`, `CreateEditViewTimetableTemplateActivity`), school/role holiday calendars (`HolidaysActivity`), and holiday/leave-creation forms (`CreateEditViewHolidayActivity`, `DateDialog`). Covers **6 Activities**, **5 Fragments** (including `DateDialog`), and **3 ViewPagerAdapters** (`ViewPagerTimetableAdapter`, `ViewPagerTimeTableUpcomingTemplateAdapter`, `ViewPagerHolidaysAdapter`).

---

## Domain Navigation & Wiring

```
MainActivity (SchoolAdmin / Principal / Trustee drawer -> "Timetable")
 └── TimetableActivity (ViewPagerTimetableAdapter, 3 tabs)
      ├── 0: TimetableSchoolUpcomingFragment (Today / school-wide upcoming schedule)
      ├── 1: SchoolStructureDivisionFragment (Tap division ──▶ TimetableUpcomingTemplateActivity)
      └── 2: SchoolUsersTeachersFragment (Tap teacher ──▶ TimetableUpcomingTemplateActivity)
           └── TimetableUpcomingTemplateActivity (ViewPagerTimeTableUpcomingTemplateAdapter)
                ├── timetableType="upcoming" -> 8 daily tabs ("Today", "+1d", ..., "+7d")
                │     └── TimetableFragment ──▶ CreateEditViewTimetableDailyActivity
                └── timetableType="template" -> 7 weekday tabs ("Mon" .. "Sun")
                      └── TimetableFragment ──▶ CreateEditViewTimetableTemplateActivity

DeskActivity (Student / Guardian / Teacher "Timetable" tab)
 └── TimetableMyTimetableFragment (Upcoming 8-day vs Template toggle)

MainActivity (drawer -> "Holidays") OR DeskActivity ("Holidays" tab)
 └── HolidaysActivity (ViewPagerHolidaysAdapter, 8 tabs: All, School, Class, Division, Students, Teachers, Staff, Individual)
      └── HolidaysFragment ──▶ CreateEditViewHolidayActivity ──▶ DateDialog (DatePickerDialog)
```

---

## 11-Role + Staff-Tier Permissions Matrix (Domain Summary)

| Role / Tier | Timetable Access | Holiday Access |
|---|---|---|
| `SchoolAdmin` | Full (`TimetableActivity` + `TimetableUpcomingTemplateActivity` + Create/Edit/Delete Daily & Template) | Full (`HolidaysActivity` 8 tabs + Create/Edit/Delete Holidays) |
| `TeacherTypeA`, `TeacherTypeB` | View personal `TimetableMyTimetableFragment` inside `DeskActivity`; inspect division timetable when assigned | View holidays in `DeskActivity` `"Holidays"` tab |
| `MaleStudentSr`, `FemaleStudentSr`, `GuardianTypeA`, `GuardianTypeB` | Personal upcoming/weekly timetable in `DeskActivity` `"Timetable"` tab *(see bug below)* | View applicable holidays in `DeskActivity` `"Holidays"` tab |
| `JuniorKids` (`MainKidsActivity`) | Simplified `"Timetable"` tile -> `TimetableMyTimetableFragment` / upcoming lectures | `"Holidays"` tile -> holidays list |
| `Principal`, `Trustee` | School oversight via `TimetableActivity` / `DeskActivity` (`Principal`) | `DeskActivity` `"Holidays"` tab (`Principal`) / read-only |
| `StaffTypeA`–`D` | `TandA` shift schedule only (`ClassFragment` / Home) | Holiday calendar read-only |
| `ExStudentMale/Female`, `Guest`, `Main` | Hidden (Guest school profile optionally exposes public calendar) | Read-only (`Guest`) / Hidden (`ExStudent`) |

---

## Activities

### 1. `TimetableActivity` (`ViewPagerTimetableAdapter`, 3 Tabs)
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.TimetableActivity`
- **Capture Status:** `captured` *(all 3 tabs captured after sandbox polymorphic fix)*
- **Screenshots:**
  - `marketing/screenshots/android-atlas/06-timetable-and-holidays/timetable-upcoming.png`
  - `marketing/screenshots/android-atlas/06-timetable-and-holidays/timetable-division.png`
  - `marketing/screenshots/android-atlas/06-timetable-and-holidays/timetable-teacher.png`
- **Layout XML:** `activity_base_1`
- **Intent Extras:** `pager_position` (`Int`, `0..2`)
- **Purpose & User Intent:** Master scheduling hub allowing `SchoolAdmin` to switch between school-wide upcoming schedule, per-division timetables, and per-teacher timetables.
- **UI Anatomy:** Navigation drawer toolbar `"Timetable"`, `SearchView`, 3 tabs (`UPCOMING`, `DIVISION`, `TEACHER`). Tapping any division row (`MATHEMATICS DIVISION #1`, `SCIENCE DIVISION #2`, etc.) or teacher row launches `TimetableUpcomingTemplateActivity`.
- **Tab Fragments:**
  - `0`: `TimetableSchoolUpcomingFragment` (`POST /api/timetable/listOfUpcomingSchoolTimetable`)
  - `1`: `SchoolStructureDivisionFragment` (reused from Domain `03`; `division/listOfDivisions`, `school_div_id`)
  - `2`: `SchoolUsersTeachersFragment` (reused from Domain `04`; `teacher/listOfTeachers`, `teacher_id`)
- **Material 3 UX Modernization Notes:** Merge `Upcoming`, `By Division`, and `By Teacher` into a single interactive weekly/day grid with filter chips (`Division`, `Teacher`, `Room`) and conflict highlighting.

---

### 2. `TimetableUpcomingTemplateActivity` (`ViewPagerTimeTableUpcomingTemplateAdapter`, 7 or 8 Tabs)
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.TimetableUpcomingTemplateActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/06-timetable-and-holidays/timetable-upcoming-template.png`
- **Layout XML:** `activity_base_3` (back-arrow toolbar without drawer)
- **Intent Extras:** `timetable_type` (`"upcoming"` | `"template"`), `show_timetable_for` (`"division"` | `"teacher"`), `school_div_id` (`Int`), `division_name` (`String`), `teacher_id` (`Int`), `teacher_name` (`String`), `pager_position` (`Int`)
- **Purpose & User Intent:** Multi-day viewer and editor for either a rolling 8-day live schedule (`"Today"` plus next 7 formatted dates `d E, MMM`) or a 7-day recurring master template (`Mon`, `Tue`, `Wed`, `Thu`, `Fri`, `Sat`, `Sun`).
- **UI Anatomy:** Dynamic toolbar title (`"Upcoming lectures of <name>"` or `"Weekly timetable template of <name>"`), scrollable 7/8-day tabs hosting `TimetableFragment`, plus FABs to switch mode (`Upcoming` <-> `Template`) and add a period/break slot.
- **Material 3 UX Modernization Notes:** Replace 8 separate horizontal ViewPager tabs with a compact horizontal date-strip calendar header + unified day timeline so teachers can jump to any date rather than strictly +7 days.

---

### 3. `CreateEditViewTimetableDailyActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.timetable.CreateEditViewTimetableDailyActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/06-timetable-and-holidays/create-edit-timetable-daily.png`
- **Layout XML:** `activity_create_edit_view_timetable` (shared with template form)
- **Intent Extras:** `type` (`"create"` | `"view"` | `"edit"`), `timetable_type` (`String`), `position` (`Int`), `school_div_id` (`Int`), `division_name` (`String`), `teacher_id` (`Int`), `teacher_name` (`String`), `timetable_daily_id` (`Int`)
- **Purpose & User Intent:** Create, inspect, or edit a single dated lecture or break period (`timetable_daily`) without altering the recurring weekly template.
- **UI Anatomy & Form Fields:**
  - Division / Teacher summary cards (`linear_layout_main_division`, `linear_layout_main_teacher`, `linear_layout_main_subject`, `linear_layout_main_classroom`)
  - Time & slot card: `check_box_is_break` (`Is Break?`), `edit_text_period_number`, `edit_text_start_time`, `edit_text_end_time` (time picker dialogs), `text_view_total_time`
  - Flags & Status: `check_box_is_over`, `check_box_is_in_process`, `check_box_is_deleted`
  - Selector buttons launching `SelectActivity`: `button_select_subject`, `button_select_division`, `button_select_teacher`, `button_select_classroom`
  - `card_view_created_by` metadata + `fab_edit` / `fab_send`
- **Validation:** Period number > 0, valid start < end time, and subject + teacher + division required unless `is_break == 1`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/timetable/getIndividualTimetableDaily` (`timetable_daily_id`) -> `IndividualTimetableDailyModel` (`1`..`22`)
  - `POST /api/timetable/createUpdateTimetableDaily` (`timetable_daily_id`, `school_div_id`, `subject_id`, `teacher_id`, `class_room_location_id`, `period_number`, `start_time`, `end_time`, `is_break`, `is_deleted`, date/position)
  - Tables: `timetable`, `timetable_daily`
- **Material 3 UX Modernization Notes:** Show real-time room & teacher overlap warnings when picking time slots, and use Material `TimePicker` rather than text `EditText` clicks.

---

### 4. `CreateEditViewTimetableTemplateActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.timetable.CreateEditViewTimetableTemplateActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/06-timetable-and-holidays/create-edit-timetable-template.png`
- **Layout XML:** `activity_create_edit_view_timetable`
- **Intent Extras:** Same as `CreateEditViewTimetableDailyActivity` except `timetable_template_id` (`Int`)
- **Purpose & User Intent:** Configure recurring weekday template slots (`Mon`..`Sun`, `day_number` 1..7) that auto-generate daily `timetable_daily` rows.
- **UI Anatomy:** Identical layout to `CreateEditViewTimetableDailyActivity`, hiding live `is_over`/`is_in_process` statuses.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/timetable/getIndividualTimetableTemplate` (`timetable_template_id`) -> `IndividualTimetableTemplateModel` (`1`..`17`)
  - `POST /api/timetable/createUpdateTimetableTemplate`
  - Tables: `timetable_template`, `timetable_daily_template`
- **Material 3 UX Modernization Notes:** Add bulk `"Copy Monday to Tue–Fri"` and `"Auto-apply template to next week"` actions.

---

### 5. `HolidaysActivity` (`ViewPagerHolidaysAdapter`, 8 Tabs)
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.HolidaysActivity`
- **Capture Status:** `captured`
- **Screenshots:**
  - `marketing/screenshots/android-atlas/06-timetable-and-holidays/holidays-all.png`
  - `marketing/screenshots/android-atlas/06-timetable-and-holidays/holidays-school.png`
- **Layout XML:** `activity_base_1`
- **Intent Extras:** `pager_position` (`Int`, `0..7`)
- **Purpose & User Intent:** School-wide holiday & targeted closure management console segmented by recipient scope.
- **UI Anatomy:** Toolbar `"Holidays"`, `SearchView`, 8 scrollable tabs (`ALL`, `SCHOOL`, `CLASS`, `DIVISION`, `STUDENTS`, `TEACHERS`, `STAFF`, `INDIVIDUAL`) all hosting `HolidaysFragment(position)`. `holidays-all.png` renders crisp cards showing title (`"Winter Break"`), description, holiday monogram/banner, from-to dates, duration days, and scope badges.
- **Material 3 UX Modernization Notes:** Replace 8 horizontal scope tabs with a clean visual calendar month view + single `Scope` filter chip bar (`All`, `School`, `Students`, `Staff/Teachers`, `Individual Leaves`).

---

### 6. `CreateEditViewHolidayActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewHolidayActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/06-timetable-and-holidays/create-edit-holiday.png`
- **Layout XML:** `activity_create_edit_view_holiday`
- **Intent Extras:** `type` (`"create"` | `"view"` | `"edit"`), `position` (`Int`), `holiday_id` (`Int`), `activity_title` (`String`)
- **Purpose & User Intent:** Create, view, or update school holidays, targeted class/division closures, or individual leave records with banner art and date ranges.
- **UI Anatomy & Form Fields:**
  - Holiday banner picker (`check_box_has_image`, `image_view_holiday` via `ImageCropResultActivity`)
  - Details: `edit_text_holiday_title`, `edit_text_holiday_description`, `edit_text_from_date` & `edit_text_to_date` (launches `DateDialog`), `text_view_number_of_days` (auto-calculated), `check_box_holiday_done`, `check_box_is_deleted`
  - Target card: `spinner_holiday_type` (`all`, `school`, `class`, `division`, `students`, `teachers`, `staff`, `individual`) + `button_select_holiday_for` -> `SelectActivity`
  - `card_view_created_by` + `fab_edit` + `fab_send`
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/holidays/getIndividualHoliday` (`holiday_id`) -> `IndividualHolidayModel` (`1`..`22`)
  - `POST /api/holidays/createUpdateHoliday` (`holiday_id`, `holiday_title`, `holiday_description`, `holiday_from_date`, `holiday_to_date`, `holiday_type`, `holiday_has_image`, `holiday_done`, `is_deleted`, target IDs) -> `ResponseHolidaysModel` (`result`, `message`)
  - Tables: `holidays`, `holiday_all`, `holiday_school`, `holiday_class`, `holiday_division`, `holiday_students`, `holiday_teachers`, `holiday_staff`, `holiday_individual`
- **Material 3 UX Modernization Notes:** Replace `DateDialog` with Material 3 `MaterialDatePicker.Builder.dateRangePicker()` so start/end selection and day-count calculation happen in one tap.

---

## Fragments (5)

| # | Fragment FQCN | Layout XML & Args | Capture & Usage | API & `@SerializedName` Model Fields |
|---|---|---|---|---|
| **1** | `in.thinktek.aayaa.ui.fragment.timetable.TimetableFragment` | `fragment_template_6` (`timetableType`, `position`, `teacherId`, `schoolDivId`, `teacherName`, `divisionName`, `showTimetableFor`) | `captured` — `timetable-upcoming-template.png` (inside `TimetableUpcomingTemplateActivity`) | `POST /api/timetable/listOfUpcomingDivisionTimetable`, `listOfUpcomingTeacherTimetable`, `listOfTemplateDivisionTimetable`, `listOfTemplateTeacherTimetable` -> `TimetableDailyModel` (`1`..`n`: id, periodNumber, startTime, endTime, subjectTitle, teacherName, classroomTitle, isBreak, isOver, isInProcess) & `TimetableTemplateModel` (`1`..`p`) |
| **2** | `in.thinktek.aayaa.ui.fragment.timetable.TimetableMyTimetableFragment` | `fragment_template_2` (`[]`) | `requires_extras` *(embedded in `DeskActivity` `"Timetable"` tab; see bug note below)* | `POST /api/timetable/listOfUpcomingTimetable`, `POST /api/timetable/listOfTemplateTimetable` -> `TimetableMyTimetableUpcomingObjectModel` (`list_of_timetables`), `TimetableMyTimetableDailyModel` (`1`..`o`), `TimetableMyTimetableTemplateModel` (`1`..`n`) |
| **3** | `in.thinktek.aayaa.ui.fragment.timetable.TimetableSchoolUpcomingFragment` | `fragment_template_1` (`[]`) | `captured` — `timetable-upcoming.png` (Tab 0 of `TimetableActivity`) | `POST /api/timetable/listOfUpcomingSchoolTimetable` -> `TimetableUpcomingSchoolModel` (`1`..`f`: divisionName, lectures count, start/end times, hasStarted, isHoliday, classTeacherName) |
| **4** | `in.thinktek.aayaa.ui.fragment.desk.HolidaysFragment` | `fragment_template_5` (`position`) | `captured` — `holidays-all.png`, `holidays-school.png` (also embedded in `DeskActivity` `"Holidays"` tab) | `POST /api/holidays/listOfHolidays` (`position`, `show_regular`) -> `HolidaysModel` (`1`..`17`: holidayId, title, description, fromDate, toDate, numberOfDays, holidayType, holidayDone, image, icon) + `HolidaysHeadersModel` (`1`: `headerTitle`) |
| **5** | `in.thinktek.aayaa.tools.DateDialog` | `null` (system `DatePickerDialog`) | `requires_extras` *(programmatic `android.app.DialogFragment` taking an `EditText` view and formatting `d-M-yyyy`)* | None (local UI picker helper) |

> **Legacy App / Sandbox Bug (`TimetableMyTimetableFragment`):** For `MaleStudentSr` / `FemaleStudentSr`, `TimetableMyTimetableUpcomingObjectModel` expects `list_of_timetables` as a JSON array (`BEGIN_ARRAY`) while the sandbox `timetable/listOfUpcomingTimetable` / `listOfTemplateTimetable` endpoint returns an object (`BEGIN_OBJECT`), crashing `DeskActivity` on tab 0 (`Timetable`) for Student roles.
