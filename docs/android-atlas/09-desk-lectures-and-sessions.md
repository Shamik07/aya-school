# 09 — Desk, Lectures & Sessions (`09-desk-lectures-and-sessions`)

Role-polymorphic `"Desk"` workspace (`DeskActivity`), interactive lecture & session planning (`SessionPlannerActivity`, `CreateEditViewSessionActivity`), Firebase/SQL session chat (`SessionChatActivity`), conference wrappers (`MeetActivity`, `VideoCallActivity`, `VideoCallHandlerActivity`), and the retired video fragment (`VideoFragment`). Covers **7 Activities**, **4 Fragments**, and **2 ViewPagerAdapters** (`ViewPagerDeskAdapter`, `ViewPagerSessionPlannerAdapter`).

---

## Domain Navigation & Wiring

```
MainActivity (drawer -> "Desk")
 └── DeskActivity (ViewPagerDeskAdapter, role-polymorphic 4 / 7 / 8 tabs)
      ├── Student / Guardian (7 tabs):
      │    0: TimetableMyTimetableFragment  ("Timetable")
      │    1: AttendanceStudentFragment     ("Attendance")
      │    2: AchievementsFragment          ("Achievements")
      │    3: LecturesMyFragment            ("Lectures")
      │    4: SessionsMyFragment            ("Sessions")
      │    5: HolidaysFragment              ("Holidays")
      │    6: AttendanceDefaultersListFragment ("Defaulters List")
      ├── TeacherTypeA (8 tabs) / TeacherTypeB (7 tabs — omits Tab 7):
      │    0: NoticesMyFragment             ("Notices")  [Note: NoticeMySubItem NPE when non-empty]
      │    1: TimetableMyTimetableFragment  ("Timetable")
      │    2: LecturesMyFragment            ("Lectures")
      │    3: SessionsMyFragment            ("Sessions")
      │    4: AttendanceEmployeeFragment    ("My Attendance")
      │    5: AchievementsFragment          ("Achievements")
      │    6: HolidaysFragment              ("Holidays")
      │    7: EvaluateTeacherFragment       ("Evaluate Student", TeacherTypeA only)
      └── Principal (4 tabs):
           0: NoticesMyFragment             ("Notices")
           1: AttendanceEmployeeFragment    ("My Attendance")
           2: HolidaysFragment              ("Holidays")
           3: AttendanceDefaultersListFragment ("Defaulters List")

Teacher / Admin drawer ("Session Planner")
 └── SessionPlannerActivity (ViewPagerSessionPlannerAdapter, dynamic subject-division tabs)
      └── SessionPlannerFragment ──▶ CreateEditViewSessionActivity
                                       ├── ──▶ SessionChatActivity
                                       ├── ──▶ LessonPlanListActivity (Domain 10)
                                       ├── ──▶ PopQuizListActivity / VideoLectureQuiz
                                       └── ──▶ MeetActivity / VideoCallActivity (CustomTabs Jitsi/Conference)
```

---

## 11-Role + Staff-Tier Permissions Matrix (Domain Summary)

| Role / Tier | Desk & Lectures | Session Planner & Chat | Video Conferencing |
|---|---|---|---|
| `TeacherTypeA` | 8-tab `DeskActivity` (`Notices`..`Evaluate Student`) + `LecturesMyFragment` + `SessionsMyFragment` | Full `SessionPlannerActivity` (per assigned subject/division tab) + Create/Edit Sessions + `SessionChatActivity` | Launch conference room from lecture/session (`MeetActivity` / `VideoCallActivity`) |
| `TeacherTypeB` | 7-tab `DeskActivity` (omits `Evaluate Student`) | Same Session Planner & Chat access when assigned subjects/divisions | Launch conference room |
| `MaleStudentSr`, `FemaleStudentSr`, `GuardianTypeA`, `GuardianTypeB` | 7-tab `DeskActivity` (`Timetable`, `Attendance`, `Achievements`, `Lectures`, `Sessions`, `Holidays`, `Defaulters List`) | Read-only session details + `SessionChatActivity` participation (`Student` / `Guardian`) | Join session conference room (`MeetActivity`) |
| `JuniorKids` (`MainKidsActivity`) | `"Lectures"` & `"Sessions"` tiles | Read-only / guided | Join via Guardian/Student tile |
| `Principal` | 4-tab `DeskActivity` (`Notices`, `My Attendance`, `Holidays`, `Defaulters List`) | Oversight / Chat read | Direct conference launch |
| `SchoolAdmin`, `Trustee`, `StaffTypeA-D` | `SchoolAdmin` manages via `TimetableActivity` / `NoticeActivity`; `StaffTypeA-D` & `Trustee` do not have a `DeskActivity` case in `ViewPagerDeskAdapter` | `SchoolAdmin` can inspect via timetable/subject drill-downs | Optional |
| `ExStudentMale/Female`, `Guest`, `Main` | Hidden | Hidden | Hidden |

---

## Activities (7)

### 1. `DeskActivity` (`ViewPagerDeskAdapter`, 4 / 7 / 8 Role-Polymorphic Tabs)
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.DeskActivity`
- **Capture Status:** `captured` *(Teacher tabs captured; Student tabs 0–1 currently blocked by `TimetableMyTimetableFragment` `BEGIN_ARRAY` vs `BEGIN_OBJECT` fixture mismatch)*
- **Screenshots:**
  - `marketing/screenshots/android-atlas/09-desk-lectures-and-sessions/desk-teacher-lectures.png`
  - `marketing/screenshots/android-atlas/09-desk-lectures-and-sessions/desk-teacher-sessions.png`
  - `marketing/screenshots/android-atlas/09-desk-lectures-and-sessions/desk-teacher-my-attendance.png`
- **Layout XML:** `activity_base_1`
- **Intent Extras:** `pager_position` (`Int`, `0..7`)
- **Purpose & User Intent:** Unified personal day-to-day workspace combining timetable, roll-call history, live lectures, lesson sessions, holidays, notices, and achievements in one tabbed shell.
- **UI Anatomy:** Navigation drawer toolbar `"Desk"`, `SearchView`, scrollable tab bar rendering role-specific fragments via `ViewPagerDeskAdapter`.
- **Legacy App Bugs Observed:**
  1. Teacher/Principal Tab 0 (`NoticesMyFragment`) crashes on non-empty notice lists due to `NoticeMySubItem.java:93,268` missing `R.id.view_news_root_layout`.
  2. Student Tab 0 (`TimetableMyTimetableFragment`) crashes on fixture `list_of_timetables` object vs array type mismatch.
- **Material 3 UX Modernization Notes:** Fix both fragment binding bugs and replace the overloaded 8-tab horizontal `DeskActivity` drawer entry with a focused 3-tab `"My Day"` (`Schedule & Lectures`, `Sessions & Chat`, `Notices & Holidays`) hub.

---

### 2. `SessionPlannerActivity` (`ViewPagerSessionPlannerAdapter`, Dynamic Subject-Division Tabs)
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.SessionPlannerActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/09-desk-lectures-and-sessions/session-planner.png`
- **Layout XML:** `activity_base_3`
- **Intent Extras:** `pager_position` (`Int`)
- **Purpose & User Intent:** Allows teachers to organize multi-session curriculum plans per assigned Subject + Division before linking sessions to live timetable lectures.
- **UI Anatomy:** Bootstraps tabs dynamically by calling `POST /api/subjects/listOfSubjectsDivisions` (`SubjectsDivisionsTeachersObjectModel` -> `SubjectsDivisionsTeachersModel`), creating one scrollable tab per subject-division pair hosting `SessionPlannerFragment(school_div_id, subject_id, teacher_id)`.
- **Legacy Bug Note:** On API error, `SessionPlannerActivity:356` displays legacy copy-paste snackbar `"Error when trying to set up game. Exit and try again !"`.
- **Material 3 UX Modernization Notes:** Replace dynamic multi-tab bar with a clean Subject/Division selector chip bar above a single timeline of sessions, and fix the stray `"set up game"` error copy.

---

### 3. `CreateEditViewSessionActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.desk.CreateEditViewSessionActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/09-desk-lectures-and-sessions/create-edit-session.png`
- **Layout XML:** `activity_create_edit_view_session`
- **Intent Extras:** `type` (`"create"` | `"view"` | `"edit"`), `session_id` (`Int`), `activity_title` (`String`)
- **Purpose & User Intent:** Central session authoring & classroom execution hub linking lesson content, discussions, quizzes, and video lectures to a scheduled class.
- **UI Anatomy & Form Fields:**
  - Header & toggles: `edit_text_title`, `edit_text_description`, `check_box_activate_session_chat`, `check_box_has_pop_quiz`, `check_box_has_video_lecture`, `check_box_has_video_lecture_quiz`, `edit_text_number_of_questions_video_lecture_quiz`
  - Linked metadata cards: `Subject`, `Chapter` (`button_select_chapter` -> `SelectActivity`), `Teacher`, `Division`, `Classroom` (with floor)
  - Nested action buttons (opening linked modules): `button_open_session_chat` (`SessionChatActivity`), `button_view_lesson_plans` (`LessonPlanListActivity`), `button_pop_quiz`, `button_video_lecture`, `button_video_lecture_quiz`
  - `fab_edit`, `fab_send`
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/session/getIndividualSession` (`session_id`) -> `IndividualSessionModel`
  - `POST /api/session/createUpdateSession` (`session_id`, `title`, `description`, `school_div_id`, `subject_id`, `chapter_id`, `teacher_id`, `timetable_daily_id`, `activate_session_chat`, `is_closed`, `is_deleted`)
  - Tables: `session`, `session_chat_users`
- **Material 3 UX Modernization Notes:** Group toggles and linked modules (`Lesson Plans`, `Session Chat`, `Pop Quiz`, `Video Lecture`) into clear Material 3 segmented sections rather than stacking 10 separate `CardView` blocks inside one scroll view.

---

### 4. `SessionChatActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.chat.SessionChatActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/09-desk-lectures-and-sessions/session-chat.png`
- **Layout XML:** `activity_session_chat`
- **Intent Extras:** `session_id` (`Int`), `session_chat_room` (`String`), `session_title` (`String`), `session_description` (`String`), `subject_title` (`String`), `division_name` (`String`), `session_name` (`Int`)
- **Purpose & User Intent:** Real-time Q&A and discussion thread attached to a specific teaching session between the teacher and enrolled students.
- **UI Anatomy:** Toolbar showing session/subject/division context, message list (`RecyclerView`) synchronized over Firebase Realtime Database (`session_chat_room`) + SQL metadata, message input field, and send button.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/sessionChat/listOfMessages` / `sendMessage` / `muteChat` + Firebase `session_chat_room`
  - Tables: `session_chat_messages` (`session_chat_message_id`, `session_chat_user_id`, `firebase_message_id`, `message`, `message_type`), `session_chat_users`, `session`
- **Material 3 UX Modernization Notes:** Migrate legacy Firebase Realtime DB chat to WebSockets / Firestore or Supabase Realtime with message moderation/mute controls for K-12 student safety and teacher `"Lock Chat"` toggle (`is_closed`).

---

### 5–7. Conference Wrapper Activities (`external_intent_only`)

> **Architecture Note:** All three activities immediately delegate to `AyaConferenceAdapter.launchConference(this, room)` (opening an external browser / Chrome Custom Tab targeting Aya's Jitsi/WebRTC conference URL) and call `finish()`, so they have no persistent Android Activity screen to screenshot.

| # | Activity FQCN | Capture Status | Layout XML & Intent Extras | Behavior & Modernization Note |
|---|---|---|---|---|
| **5** | `in.thinktek.aayaa.ui.activity.MeetActivity` | `external_intent_only` | `null` (`room`: `String`) | Calls `AyaConferenceAdapter.launchConference(this, getIntent().getStringExtra("room"))` and calls `finish()`. Modernize into an authenticated in-app WebRTC / LiveKit / Jitsi SDK sheet with attendance auto-logging. |
| **6** | `in.thinktek.aayaa.ui.activity.VideoCallActivity` | `external_intent_only` | `activity_video_call` *(defined in code/XML, immediately bypassed)* (`room`: `String`) | Calls `AyaConferenceAdapter.launchConference(...)` + `finish()` before user interacts with `activity_video_call`. Consolidate duplicate entry points (`MeetActivity`, `VideoCallActivity`, `VideoCallHandlerActivity`) into one `ConferenceLauncher`. |
| **7** | `in.thinktek.aayaa.ui.activity.VideoCallHandlerActivity` | `external_intent_only` | `null` (`[]`) | Generates/reads room ID, opens `AyaConferenceAdapter.launchConference(...)`, and calls `finish()`. Remove redundant wrapper. |

---

## Fragments (4)

| # | Fragment FQCN | Layout XML & Args | Capture Status & Usage | API & `@SerializedName` Model Fields |
|---|---|---|---|---|
| **1** | `in.thinktek.aayaa.ui.fragment.desk.LecturesMyFragment` | `fragment_template_2` (`[]`) | `captured` — `desk-teacher-lectures.png` (inside `DeskActivity` `"Lectures"` tab) | `POST /api/lectures/listOfMyLectures` -> `LecturesMyModel` (`1`..`q`: lectureId, subjectTitle, divisionName, periodNumber, startTime, endTime, sessionCreated, sessionId, teacherName) |
| **2** | `in.thinktek.aayaa.ui.fragment.desk.SessionsMyFragment` | `fragment_template_2` (`[]`) | `captured` — `desk-teacher-sessions.png` (inside `DeskActivity` `"Sessions"` tab) | `POST /api/session/listOfMySessions` -> `SessionsMyModel` (`1`..`p`: sessionId, sessionNumber, title, description, sessionDate, subjectTitle, divisionName, isClosed, activateSessionChat, chatMessageCount) |
| **3** | `in.thinktek.aayaa.ui.fragment.desk.SessionPlannerFragment` | `fragment_template_1` (`school_div_id`, `subject_id`, `teacher_id`) | `captured` — `session-planner.png` (inside `SessionPlannerActivity`) | `POST /api/session/listOfSessions` (`school_div_id`, `subject_id`, `teacher_id`) -> `SessionPlannerModel` (`sessionId`, `sessionNumber`, `title`, `description`, `chapterTitle`, `sessionDate`, `isClosed`) |
| **4** | `in.thinktek.aayaa.ui.fragment.VideoFragment` | `null` (`[]`) | `retired_excluded` *(Fallback empty `Fragment` stub preserving `setVideoId`/`getVideoId`/`backnormal` method signatures after retiring legacy `YouTubeAndroidPlayerApi.jar`)* | None — replace with modern ExoPlayer / Media3 or embedded web player in Domain `11` Video Library. |
