# Domain 12 — Feedback & Doubts

> **Module Scope:** End-of-lecture Yes/No comprehension polls (`Give Feedback`), student doubt creation linked to live timetable sessions, teacher session feedback analytics (`FeedbackResults`), cross-class doubt inbox (`FeedbackDoubts`), per-session doubt & poll drill-down (`FeedbackReceiveDoubtsActivity`), and real-time Teacher–Student doubt resolution chat (`FeedbackChatActivity`).
> **Legacy Brand Note:** Retire all user-facing `Aayaa` strings in favor of **Aya**.

---

## Domain Role Permissions Matrix (11 Roles + Staff/Teacher/Guardian Tiers)

| Role / Tier | Entry Point & Tab Index | Poll Vote & Raise Doubt | View Results / Analytics | Reply / Mute / Close Doubt Chat |
|---|---|---|---|---|
| **JuniorKids** (`MaleStudentJr`/`FemaleStudentJr`) | `MainKidsActivity` | None | None | None |
| **Student** (`Student`/`MaleStudent`/`FemaleStudent`/`Sr`) | `MainActivity` Tab 1 (`FEEDBACK`) -> `FeedbackGiveFragment` | Vote Yes/No (`giveFeedback`), submit doubt form (`giveFeedbackForm`) | View own poll vote & open/closed doubts | Chat inside own doubt thread (`FeedbackChatActivity`); cannot mute/close others |
| **TeacherTypeA** (Class Teacher, `IS_CLASS_TEACHER=true`) | `MainActivity` Tab 2 (`FEEDBACK` -> `FeedbackResultsFragment`), Tab 3 (`DOUBTS` -> `FeedbackDoubtsFragment`) | View-only on polls | View Yes/No counts & doubt totals for own sessions | Reply, attach media, mute (`muteChatFeedback`), close (`closeChatFeedback`) student doubts |
| **TeacherTypeB** (Subject Teacher, `IS_CLASS_TEACHER=false`) | `MainActivity` Tab 1 (`FEEDBACK` -> `FeedbackResultsFragment`), Tab 2 (`DOUBTS` -> `FeedbackDoubtsFragment`) | View-only on polls | View Yes/No counts & doubt totals for own subject sessions | Reply, mute, close student doubts in own sessions |
| **GuardianTypeA** | `MainActivity` -> `Evaluate` ward feedback or ward `FeedbackGiveFragment` (if mirrored) | Read-only | View ward's feedback & doubt history via `StudentFeedbackEvaluationFragment` | Read-only |
| **GuardianTypeB** | Read-only via `Evaluate` | None | View ward's feedback compliance | None |
| **GuardianTypeC** | *Unwired in `MainActivity` switch* | None | Intended read-only via `Evaluate` | None |
| **StaffTypeA / B / C / D** | No classroom feedback/doubt tabs | None | None | None |
| **Principal** | `EvaluateActivity` -> `EvaluateDetailsActivity` (`type="student"` Tab 4 / `type="teacher"` Tab 1) | None | Inspect teacher/student feedback analytics | Read-only |
| **SchoolAdmin** | `EvaluateActivity` -> `EvaluateDetailsActivity` | None | Inspect teacher/student feedback analytics | Read-only |
| **Trustee** | Executive analytics via `Evaluate` | None | Aggregated school/teacher feedback metrics | None |
| **ExStudent** / **Guest** / **Main** | Excluded | None | None | None |

---

## Screen 12.1 — `FeedbackGiveFragment`

- **Screen ID:** `12.1`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.feedback.FeedbackGiveFragment`
- **Capture Status:** `captured` (after `server.ts` fix for `TandATimetableLecturesModel` & `e_and_r`)
- **Screenshot:** `../../marketing/screenshots/android-atlas/12-feedback-and-doubts/feedback-give-fragment.png`
- **Purpose & Navigation Path:** Student feedback and doubt portal reached at `MainActivity` Tab 1 (`FEEDBACK`). Organizes lecture polls & student doubts into 4 chronological/status groups: `TODAY`, `PENDING`, `OPEN DOUBTS`, and `CLOSED DOUBTS`.
- **Role Permissions:** `Student` (active vote/ask/chat); `GuardianTypeA/B` (optional inspection via `Evaluate`).
- **UI Anatomy:**
  - **Sticky Section Headers (`FlexibleAdapter`):** `TODAY`, `PENDING`, `OPEN DOUBTS`, `CLOSED DOUBTS`.
  - **Card Fields (`Today`/`Pending` items):** Subject circular badge (`MTH`, `SCI`, `ENG`) with green badge counter (`28`, `29`, `30`), Title (`Mathematics Feedback #1`), `"Teacher - Meera Kulkarni"`, `"Chapter - 1 - Mathematics Feedback #1"`, module description, right-aligned lecture ordinal (`"1 st lec"`, `"2 nd lec"`, `"Expires <n>"`) + green checkmark icon if poll submitted.
  - **Card Fields (`Open/Closed Doubts`):** Doubt title, last message preview, unread message badge, closed-by attribution.
  - **Tap Action:** Opens `FeedbackGiveActivity` (for poll/new doubt) or `FeedbackChatActivity` (when doubt thread already exists).
- **Legacy API Contract & MySQL Tables:**
  - **Endpoint:** `POST /api/feedback/listOfFeedback` (`type="give"`, `select_id=0`).
  - **Response Model:** `FeedbackGiveMainObjectModel` (`result`: `FeedbackGiveObjectModel` -> `"1"` `int canLeaveFeedback`, `"2"` `List<FeedbackGiveTodayPendingModel> listOfFeedbackGiveToday`, `"3"` `List<FeedbackGiveTodayPendingModel> listOfFeedbackGivePending`, `"4"` `List<FeedbackGiveDoubtsModel> listOfFeedbackGiveOpenDoubts`, `"5"` `List<FeedbackGiveDoubtsModel> listOfFeedbackGiveClosedDoubts`).
  - **MySQL Tables:** `feedback`, `feedback_polls`, `feedback_doubt_chat`, `feedback_chat_users`, `feedback_results`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* Ordinal formatting `"1 st lec"` / `"2 nd lec"` has stray whitespace; right-edge `"Expires 12500"` collides with unformatted numbers; single huge scrollable list blends quick 1-tap polls with long-lived doubt Q&A threads.
  - *M3 Target:* Split into 2 crisp segmented sub-views (`Session Polls` with inline thumbs-up/down Yes/No quick-vote buttons on cards, and `My Doubts` threaded inbox with unread badge + resolved chip).

---

## Screen 12.2 — `FeedbackGiveActivity`

- **Screen ID:** `12.2`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.single.FeedbackGiveActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/12-feedback-and-doubts/feedback-give-activity.png`
- **Purpose & Navigation Path:** Session feedback form where a student views lecture/chapter context, submits a binary comprehension poll (`YES` / `NO`), and optionally opens a doubt thread with title and description. Launched from `FeedbackGiveFragment`.
- **Role Permissions:** `Student` (only if `feedback_is_expired == 0`).
- **UI Anatomy (`activity_feedback_give.xml`):**
  - **Toolbar:** `"Feedback form for <subject>'s session number <n>"`.
  - **Session Context Card (Read-only `TextInputLayout`s):** `#text_input_layout_session_number`, `#text_input_layout_teacher` (`Meera Kulkarni`), `#text_input_layout_subject` (`Mathematics`), `#text_input_layout_chapter` (`4 - Quadratic Equations`), `#text_input_layout_chapter_description` (`Chapter 4`), `#text_input_layout_session_title`, `#text_input_layout_session_description`.
  - **Poll Card:** Question prompt (`Did you understand this session?`), two buttons: `#button_yes` (`YES`) and `#button_no` (`NO`), locked once `feedback_poll_submitted == 1`.
  - **Doubt Creation Card:** `#text_input_layout_title` (`Doubt title`, non-empty validation), `#text_input_layout_description` (`Doubt description`, non-empty validation), `#button_submit` (`SUBMIT`), `#fab_send` (quick shortcut to open `FeedbackChatActivity` if doubt already created).
  - **Dialogs:** Confirmation / progress (`"Submitting feedback..."`, `"Creating doubt chat..."`) + Firebase room seed (`first_message_firebase_id`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/feedback/giveFeedback` (`feedback_id`, `answer_feedback` `1`/`0`) -> `ResponseObjectModel`.
  - `POST /api/feedback/giveFeedbackForm` (`feedback_id`, `title`, `description`, `feedback_room`, `first_message_firebase_id`) -> `ResponseObjectModel`.
  - **MySQL Tables:** `feedback`, `feedback_polls`, `feedback_doubt_chat`, `feedback_chat_messages`, `feedback_chat_users`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* 7 read-only underlined `EditText` boxes waste an entire screen height pushing the `YES`/`NO` poll and `Ask a Doubt` form completely off-screen!
  - *M3 Target:* Compact `SessionContextCard` header (3 lines: Subject pill + Session # + Teacher/Chapter), immediate full-width segmented `"Understood / Need Help"` poll buttons, and expandable `"Ask a Question"` M3 `OutlinedTextField` sheet below.

---

## Screen 12.3 — `FeedbackResultsFragment`

- **Screen ID:** `12.3`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.feedback.FeedbackResultsFragment`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/12-feedback-and-doubts/feedback-results-fragment.png`
- **Purpose & Navigation Path:** Teacher feedback analytics dashboard (`MainActivity` Tab 2 for `TeacherTypeA`, Tab 1 for `TeacherTypeB`). Groups sessions into `LIVE` and `EXPIRED`, summarizing comprehension poll scores and active doubt counts per lecture.
- **Role Permissions:** `TeacherTypeA` and `TeacherTypeB` only.
- **UI Anatomy:**
  - **Section Headers:** `LIVE`, `EXPIRED`.
  - **List Card Fields (`FeedbackResultsModel`):** Subject badge (`MTH`, `SCI`), Session/Chapter title, Division tag, Session number, Yes vs No poll breakdown (`validYes` / `maxValidVotes`), active/total doubt counts (`numberOfActiveDoubts` / `numberOfDoubts`), expiry timestamp.
  - **Tap Action:** Opens `FeedbackReceiveDoubtsActivity` (`feedback_id`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/feedback/listOfFeedback` (`type`, `select_id`) -> `FeedbackResultsObjectModel` (`result`: `List<FeedbackResultsModel>` `"1".."p"`).
  - **MySQL Tables:** `feedback`, `feedback_results`, `feedback_polls`, `feedback_doubt_chat`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* Dense key-value strings lack immediate visual signal for low-comprehension lectures.
  - *M3 Target:* Sentiment progress bar (`"88% Yes • 3 open doubts"`) with color-coded `Badge` highlights when `<70%` Yes or unread doubts > 0.

---

## Screen 12.4 — `FeedbackDoubtsFragment`

- **Screen ID:** `12.4`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.feedback.FeedbackDoubtsFragment`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/12-feedback-and-doubts/feedback-doubts-fragment.png`
- **Purpose & Navigation Path:** Teacher unified doubts inbox across all classes and sessions (`MainActivity` Tab 3 for `TeacherTypeA`, Tab 2 for `TeacherTypeB`, or Drawer -> `Doubts`). Grouped chronologically (`TODAY`, `EARLIER` / `CLOSED`).
- **Role Permissions:** `TeacherTypeA` and `TeacherTypeB`.
- **UI Anatomy:**
  - **Section Headers:** `TODAY`, earlier date groups.
  - **List Card Fields (`FeedbackDoubtsModel`):** Student circular avatar + green unread message badge (`2`, `3`, `4`), Doubt Title, Session Title, Description preview, 4 stacked metadata lines (`Subject - ...`, `Chapter - ...`, `Division - ...`, `Session - ...`), and right-aligned timestamp (`2026-12-18 09:00:00`).
  - **Tap Action:** Opens `FeedbackChatActivity` (`feedback_doubt_chat_id`, `room`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/feedback/listOfFeedbackDoubts` (`type`, `select_id`) -> `FeedbackDoubtsObjectModel` (`doubts`: `List<FeedbackDoubtsModel>` `"1".."n"`).
  - **MySQL Tables:** `feedback_doubt_chat`, `feedback_chat_messages`, `feedback_chat_users`, `feedback`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* **Confirmed in screenshot:** Timestamp (`2026-1 / 2-18 0 / 9:00:00`) wraps awkwardly across 3 narrow vertical lines on the right; 4 multiline `Subject/Chapter/Division/Session` labels bloat every row height.
  - *M3 Target:* Compact chat-inbox row (Avatar + Online dot, Student + Doubt Title + relative time `"10:15 AM"`, 1-line last message preview, compact Subject/Division chip + unread pill).

---

## Screen 12.5 — `FeedbackReceiveDoubtsActivity`

- **Screen ID:** `12.5`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.list.FeedbackReceiveDoubtsActivity`
- **Capture Status:** `requires_extras` / **Legacy App Crash Bug (`IndexOutOfBoundsException`)**
- **Screenshot:** *Not captured — deterministic legacy client crash on launch (`DatabaseFeedbackReceiveDoubtsService.java:701`).*
- **Purpose & Navigation Path:** Per-session drill-down screen reached when tapping a lecture in `FeedbackResultsFragment`. Displays the lecture's poll outcome header (`evaluation`, `numberOfDoubts`, `numberOfActiveDoubts`, expiry countdown) and the list of doubts raised during that specific lecture.
- **Role Permissions:** `TeacherTypeA` and `TeacherTypeB`.
- **Verified Legacy Crash Defect (`DatabaseFeedbackReceiveDoubtsService.java:701`):**
  - Loop condition `for (int i = 0; i <= listSize; i++)` uses `<=` instead of `<`, throwing `java.lang.IndexOutOfBoundsException: Index 3 out of bounds for length 3` (even on `listSize == 0`, index 0 throws). Requires fixing `<` in `DatabaseFeedbackReceiveDoubtsService.java` (outside shard write scope) before any live capture is possible.
- **UI Anatomy (Code Inspection):**
  - Toolbar (`"Session <n> Doubts & Poll"`), Search menu, Poll evaluation summary header item (`FeedbackDoubtsListObjectModel` fields `"2".."7"`), student doubt cards (`FeedbackDoubtsListModel` `"1".."k"`) tapping through to `FeedbackChatActivity`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/feedback/receiveDoubtsFeedback` (`feedback_id`) -> `FeedbackDoubtsListMainObjectModel` (`receive_doubts_feedback`: `FeedbackDoubtsListObjectModel` -> `"1"` `List<FeedbackDoubtsListModel>`, `"2"` `evaluation`, `"3"` `numberOfDoubts`, `"4"` `numberOfActiveDoubts`, `"5"` `feedbackIsExpired`, `"6"` `feedbackExpiryDateTag`, `"7"` `startTimeMilli`).
  - **MySQL Tables:** `feedback`, `feedback_doubt_chat`, `feedback_results`, `feedback_polls`.
- **Material 3 UX Modernization Notes:** Merge this screen into an expandable session detail header / adaptive right pane inside `FeedbackResults` instead of an isolated sub-activity; guard array bounds cleanly in Dart/TypeScript.

---

## Screen 12.6 — `FeedbackChatActivity`

- **Screen ID:** `12.6`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.chat.FeedbackChatActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/12-feedback-and-doubts/feedback-chat-activity.png`
- **Purpose & Navigation Path:** 1-on-1 Teacher–Student doubt resolution chat room backed by Firebase Realtime Database (`feedback_doubt_room`) synced with MySQL metadata, mute/close controls, and unread counters. Reached from `FeedbackDoubtsFragment`, `FeedbackGiveFragment`, `FeedbackGiveActivity`, or `FeedbackReceiveDoubtsActivity`.
- **Role Permissions:** Doubt creator (`Student`) and session teacher (`TeacherTypeA/B`) can message & upload attachments; `Teacher` additionally gets **Mute** (`muteChatFeedback`) and **Close Doubt** (`closeChatFeedback`) actions.
- **UI Anatomy:**
  - **Toolbar:** Opposite user's circular avatar (`RD`), user name/last-seen status, doubt title (`Mathematics Feedback #1`), overflow/action buttons (Session context info, Mute toggle, Close Thread button, Report Abuse (`feedback_abuse`)).
  - **Message Stream:** Outgoing & incoming chat bubbles (`message`, timestamp, author `"Shamik"`), image/attachment preview, GIF attachment hook (retire GIF picker in M3/Flutter Track B!).
  - **Composer Bar:** Text input (`EditText`), attachment button, Send button.
  - **Dialogs:** Close Doubt confirmation (`closeChatFeedback` locks composer), Mute toggle confirmation.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/feedback/getIndividualFeedbackChat` (`feedback_doubt_id`) -> `IndividualFeedbackChatObjectModel` (`individual_feedback_chat`: `"1".."a4"` including `doubtTitle`, `doubtDescription`, `isClosed`, `feedbackDoubtRoom`, `pollSubmitted`, `vote`, `feedbackOppositeUserName`, `isMute`, `sessionNumber`).
  - `POST /api/feedback/messageChatFeedback` (`feedback_doubt_id`, `message_firebase_id`, `message`, `message_type`) -> `ResponseObjectModel`.
  - `POST /api/feedback/setMessageReadCountChatFeedback` (`feedback_doubt_id`) -> `ResponseObjectModel`.
  - `POST /api/feedback/muteChatFeedback` (`feedback_doubt_id`, `is_mute`) -> `ResponseObjectModel`.
  - `POST /api/feedback/closeChatFeedback` (`feedback_doubt_id`) -> `ResponseObjectModel`.
  - **MySQL Tables:** `feedback_doubt_chat`, `feedback_chat_messages`, `feedback_chat_users`, `feedback_abuse`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* **Visual QA defect in screenshot:** Header displays raw numeric string `"12500\n12500"` where user status/subtitle should render; dual Firebase RTDB + Volley PHP sync introduces read-receipt drift; Giphy/GIF sheet violates child-safety minimalism.
  - *M3 Target:* Replace dual-write chat with unified WebSocket/SSE or server-persisted thread API; pin collapsible `"Doubt Context (Subject • Chapter • Session)"` banner at top; provide a single `"Mark Resolved"` tonal chip in the header and remove GIFs.
