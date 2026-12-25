# Domain 16 — Quizzes & Video Pop-Quizzes

> **Module Scope:** Gamified subject & chapter MCQ quiz engine (`QuizActivity` with 3-heart lives, 10-step streak bar, timed scoring), subject/chapter quiz browser (`QuizMainFragment`, `QuizChapterListActivity`), school vs app-wide leaderboards (`QuizLeaderBoardActivity`), lecture-embedded pop-quiz leaderboard (`PopQuizLeaderBoardActivity`), teacher video repository & YouTube playback (`TeacherListOfMyVideosActivity`, `YoutubeActivity`, `YoutubeVideoActivity`), plus audit documentation for the two manifest-omitted unwired video-quiz shells (`VideoLectureQuizGroupsActivity`, `VideoQuizMainActivity`).
> **Legacy Brand Note:** Retire `Aayaa` -> **Aya**.

---

## Domain Role Permissions Matrix (11 Roles + Staff/Teacher/Guardian Tiers)

| Role / Tier | Entry Point & Navigation | Play Quiz / Pop-Quiz | View Leaderboards & Videos | Author Quiz / Pop-Quiz Questions |
|---|---|---|---|---|
| **JuniorKids** (`MaleStudentJr`/`FemaleStudentJr`) | `MainKidsActivity` (tiles `0..3` open `KidsLibraryActivity`, not `QuizActivity`) | None via kids shell | None | None |
| **Student** (`Student`/`MaleStudent`/`FemaleStudent`/`Sr`) | `LibraryActivity` Tab 0 (`QUIZ` -> `QuizMainFragment`); `TandA` lecture pop-quiz trigger | Play Subject/Chapter Quizzes & live Lecture Pop-Quizzes (`QuizActivity`) | View School Rank, App Rank, Subject & Pop-Quiz Leaderboards; watch Library videos | None |
| **TeacherTypeA / TeacherTypeB** | `LibraryActivity` Tab 0 (`QUIZ`); `ManageContentActivity` Tab 4 (`QUIZ`); `TeacherListOfMyVideosActivity` | Test-play quizzes (`QuizActivity`) | View leaderboards & own video library | Create/edit/delete quizzes (`CreateEditViewManageContentQuizActivity` in Domain 18); view lecture pop-quiz scores (`PopQuizLeaderBoardActivity`) |
| **GuardianTypeA / B / C** | `LibraryActivity` Tab 0 (`QUIZ` when Drawer -> `Library`; `GuardianTypeC` unwired in `MainActivity`) | Browse/preview | View leaderboards (read-only) | None |
| **StaffTypeA / B / C / D** | No `Library`/`Quiz` drawer menu in staff nav XMLs | Excluded | Excluded | None |
| **Principal** | `LibraryActivity` / `PopQuizLeaderBoardActivity` | Preview | View school leaderboards & pop-quiz completion | None |
| **SchoolAdmin** | `ManageContentActivity` Tab 4 (`QUIZ`) -> `CreateEditViewManageContentQuizActivity`; `LibraryActivity` | Preview | View all leaderboards | Create/edit/delete school quiz bank |
| **Trustee** | `LibraryActivity` (if navigated) | Preview | View school leaderboards | None |
| **ExStudent** / **Guest** | Excluded | None | None | None |
| **Main** (Super Admin) | `ManageContentActivity` Tab 4 (`QUIZ`) | Platform QA | Platform-wide leaderboards | Create/curate app-wide public quiz database |

---

## Screen 16.1 — `QuizMainFragment`

- **Screen ID:** `16.1`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.library.QuizMainFragment`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/16-quizzes-and-video-pop-quizzes/quiz-main-fragment.png`
- **Purpose & Navigation Path:** `LibraryActivity` Tab 0 (`QUIZ` — also reachable via `MainActivity` Drawer -> `Library`). Displays user's overall Quiz Leaderboard summary banner at the top plus the list of school subjects for quiz selection.
- **Role Permissions:** `Student`, `TeacherTypeA/B`, `GuardianTypeA/B`, `SchoolAdmin`, `Principal`.
- **UI Anatomy:**
  - **Top Section (`LEADER BOARD`):** User avatar, Class Rank, App Rank, total quiz points, Rank 1 details; tapping opens `QuizLeaderBoardActivity` (`is_subject=0`).
  - **Subject List (`SUBJECTS`):** Subject circular badge (`MTH`, `SCI`), Subject title, user's rank & top scorer details; tapping opens `QuizChapterListActivity` (`subject_id`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/quiz/listOfQuizCategory` -> `QuizMainObjectModel` (`quiz_category`: `"1"` `List<QuizMainSubjectListModel>`, `"2"` `QuizMainLeaderBoardModel`).
  - **MySQL Tables:** `quiz_database`, `quiz_overall_leaderboard`, `quiz_overall_weekly_leaderboard`, `quiz_subject_leaderboard`, `quiz_subject_weekly_leaderboard`, `subjects`.
- **Material 3 UX Modernization Notes:** Merge the overall leaderboard banner into a compact M3 `ElevatedCard` hero widget (`"Your Rank #12 • 85 pts"`) with a `"View Full Rankings"` button, above a 2-column Subject grid with quiz count & completion progress.

---

## Screen 16.2 — `QuizChapterListActivity`

- **Screen ID:** `16.2`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.list.quiz.QuizChapterListActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/16-quizzes-and-video-pop-quizzes/quiz-chapter-list-activity.png`
- **Purpose & Navigation Path:** Subject-level quiz hub opened from `QuizMainFragment` (`subject_id`). Displays a `SUBJECT LEADER BOARD` header card (`"Rank one - 12"`, user's rank), followed by an `"All"` (full-subject quiz) row and individual chapter rows (`CHAPTERS`).
- **UI Anatomy & Actions:**
  - Tapping `SUBJECT LEADER BOARD` -> `QuizLeaderBoardActivity` (`subject_id`, `is_subject=1`).
  - Tapping `"All"` -> `QuizActivity` (`type="subject"`, `subject_id`).
  - Tapping a chapter card -> `QuizActivity` (`type="chapter"`, `chapter_id`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/quiz/listOfQuizSubjectCategory` (`subject_id`) -> `QuizChapterListMainObjectModel` (`quiz`: `"1"` `List<ChaptersModel>`, `"2"` `QuizChapterListLeaderBoardModel`).
  - **MySQL Tables:** `chapters`, `subjects`, `quiz_database`, `quiz_subject_leaderboard`.
- **Material 3 UX Modernization Notes:** Highlight `"All Chapters Mixed Quiz"` as a top `FilledTonalButton` CTA instead of burying `"All"` inside the chapter RecyclerView; add question count & best score per chapter row.

---

## Screen 16.3 — `QuizActivity`

- **Screen ID:** `16.3`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.QuizActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/16-quizzes-and-video-pop-quizzes/quiz-activity.png`
- **Purpose & Navigation Path:** Interactive 10-question timed quiz engine supporting Subject Quiz (`type="subject"`), Chapter Quiz (`type="chapter"`), and Lecture Pop-Quiz (`is_pop_quiz=1`, `session_id`).
- **Role Permissions:** `Student` (earns points persisted to leaderboards); teachers/admins preview without rank inflation.
- **UI Anatomy (`activity_quiz.xml`):**
  - **Top HUD:** Toolbar with quiz/chapter title (`"Quadratic Equations Quiz"`), `Quit` button (with exit confirmation), live score counter (`0`), and **3 red heart life icons** (`<3 <3 <3`).
  - **Progress Strip:** 10-node step indicator (circles/squares tracking questions 1–10 answered/remaining).
  - **Question Card:** Text question (`"If 2x + 6 = 18, what is the value of x?"`) + optional `question_image_link` (`Glide`).
  - **Answer Options (A–D) & CTA:** Dynamic option cards (`A: 6`, `B: 4`, `C: 8`, `D: 12` rendered for `numberOfOptions` in `2..4`), plus bottom full-width `"SELECT"` / `"NEXT"` button (`#button_select`).
  - **Dialogs:** `"Fetching questions ...."` (`"Preparing quiz"`), `"Please wait ...."` on final score sync, Quit confirmation, Quiz Complete / Game Over summary modal.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/quiz/getSubjectQuiz` (`subject_id`) or `POST /api/quiz/getChapterQuiz` (`chapter_id`) -> `QuizDataSetMainObjectModel` (`quiz`: `"1"` `List<QuizDataSetModel>`, `"2"` `quizDifficultyGradient`).
  - `POST /api/quiz/submitQuestionUsed` (`quiz_database_id`, `subject_id`, `chapter_id`, `final_score`, `type`) -> `ResponseObjectModel`.
  - `POST /api/quiz/submitCorrectAnswer` (`quiz_database_id`) -> `ResponseObjectModel` / next question batch.
  - `POST /api/quiz/submitFinalScore` (`subject_id`, `chapter_id`, `final_score`, `type`, `is_pop_quiz`, `session_id`) -> `ResponseObjectModel`.
  - **MySQL Tables:** `quiz_database`, `quiz_overall_leaderboard`, `quiz_overall_weekly_leaderboard`, `quiz_subject_leaderboard`, `quiz_subject_weekly_leaderboard`.
- **Material 3 UX Modernization Notes:**
  - *Pain Points:* Switching `numberOfOptions` only handles `2..4` silently (no fallback if malformed); uses blocking `ProgressDialog` mid-game and fires 2 HTTP calls per question (`submitQuestionUsed` + `submitCorrectAnswer`) causing latency spikes.
  - *M3 Target:* Preload the 10-question session atomically, track answers locally with a single atomic `submitAttempt` payload at completion (preventing client-side score tampering), animate option feedback (`primaryContainer` / `errorContainer` with check/cross icons), and add haptic feedback + 60fps progress ring.

---

## Screen 16.4 — `QuizLeaderBoardActivity`

- **Screen ID:** `16.4`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.list.quiz.QuizLeaderBoardActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/16-quizzes-and-video-pop-quizzes/quiz-leaderboard-activity.png`
- **Purpose & Navigation Path:** Overall or subject-specific quiz leaderboard (`is_subject=0/1`, `subject_id`) opened from `QuizMainFragment` or `QuizChapterListActivity`.
- **UI Anatomy:** Sticky sections `YOUR SCHOOL RANK`, `YOUR APP RANK`, `CLASS WIDE` (and App Wide), displaying student avatar (`You`, `RD`, `AP`, `AV`), roll/rank badge (`12`, `15`), `Points - 85/88/91`, `schoolDivTag`, and orange back FAB.
- **Legacy API Contract & MySQL Tables:** `POST /api/quiz/listOfQuizLeaderboard` (`subject_id`, `is_subject`) -> `QuizLeaderboardMainObjectModel` (`leaderboard`: `"1"` `quizLeaderboardYouSchoolModel`, `"2"` `quizLeaderboardYouAppModel`, `"3"` school students, `"4"` app students). Tables: `quiz_overall_leaderboard`, `quiz_subject_leaderboard`, `quiz_*_weekly_leaderboard`.
- **Material 3 UX Modernization Notes:** Replace sticky section list with a 2-tab `SegmentedButton` (`My School` | `All Aya`) + Weekly/All-Time toggle and top-3 podium header.

---

## Screen 16.5 — `PopQuizLeaderBoardActivity`

- **Screen ID:** `16.5`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.list.quiz.PopQuizLeaderBoardActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/16-quizzes-and-video-pop-quizzes/pop-quiz-leaderboard-activity.png`
- **Purpose & Navigation Path:** Session-scoped pop-quiz results (`session_id`, e.g., `"Session 4 Pop Quiz Leaderboard"`), launched from live lecture/T&A session cards after a pop quiz ends.
- **UI Anatomy:** Lists participating students (`RD`, `AP`), rank/roll pill (`12`, `15`), `Points - 85`, quiz completion status (`quizTaken`), SearchView filter.
- **Legacy API Contract & MySQL Tables:** `POST /api/quiz/listOfPopQuizStudents` (`session_id`) -> `PopQuizLeaderBoardObjectModel` (`students`: `List<PopQuizLeaderBoardModel>` `"1".."a"`). Tables: `quiz_database`, `sessions`.
- **Material 3 UX Modernization Notes:** Add summary KPI strip (`Participated: 24/28 • Class Avg: 78%`) above the ranked list.

---

## Screen 16.6 — `TeacherListOfMyVideosActivity`

- **Screen ID:** `16.6`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.list.TeacherListOfMyVideosActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/16-quizzes-and-video-pop-quizzes/teacher-list-of-my-videos.png`
- **Purpose & Navigation Path:** Teacher's uploaded/linked lecture video catalog linked to video quizzes/library (`"Help"`, subject/school metadata `"Sub - Mathematics"`, `"Sch - Sunrise Public School"`).
- **Legacy API Contract & MySQL Tables:** `POST /api/library/teacherListOfMyVideos` -> `LibraryVideosObjectModel` / `ManageContentVideosObjectModel`. Table: `library_videos`.

---

## Screen 16.7 — `YoutubeActivity` & Screen 16.8 — `YoutubeVideoActivity`

- **Screen IDs:** `16.7` (`YoutubeActivity`) and `16.8` (`YoutubeVideoActivity`)
- **Class FQCNs:**
  - `in.thinktek.aayaa.ui.activity.YoutubeActivity` — `captured`: `../../marketing/screenshots/android-atlas/16-quizzes-and-video-pop-quizzes/youtube-activity.png`
  - `in.thinktek.aayaa.ui.activity.YoutubeVideoActivity` — `capture_status`: `external_intent_only` *(landscape `YouTubePlayerView` surface renders 1-color solid black frame `1280x720` in headless/no-GMS emulator without official YouTube Android Player service)*
- **Purpose & Navigation Path:** Plays embedded YouTube lecture videos (`youtube_id` / `video_link`) from Library Videos (`LibraryVideosSimpleItem`) or Video Lecture quizzes.
- **UI Anatomy:** `YoutubeActivity` displays centered fallback string `"Video link: https://www.youtube.com/watch?v=M7lc1UVf-VE"` over `YouTubePlayerView` fragment; `YoutubeVideoActivity` forces landscape full-screen `YouTubeBaseActivity`.
- **Material 3 UX Modernization Notes:** Legacy `YouTubeAndroidPlayerApi` (`com.google.android.youtube.player`) was deprecated by Google and breaks without legacy YouTube APK installed. Replace with official **YouTube IFrame Player API** / WebView embed or native ExoPlayer/Chewie HLS video player for self-hosted lecture MP4s.

---

## Screens 16.9 & 16.10 — Unwired Video Lecture Quiz Shells (`manifest_omitted_unwired`)

### Screen 16.9 — `VideoLectureQuizGroupsActivity`
- **Screen ID:** `16.9` | **FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.VideoLectureQuizGroupsActivity`
- **Capture Status:** `manifest_omitted_unwired` (`manifestDeclared: false` in `AndroidManifest.xml`, cannot be launched via Intent)
- **Code Inspection:** Unfinished legacy stub copy-pasted from `ClubActivity`; uses `activity_base_1`, `menu_assign_frag`, and contains no active video-quiz adapter logic.

### Screen 16.10 — `VideoQuizMainActivity`
- **Screen ID:** `16.10` | **FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.VideoQuizMainActivity`
- **Capture Status:** `manifest_omitted_unwired` (`manifestDeclared: false` in `AndroidManifest.xml`, cannot be launched via Intent)
- **Code Inspection:** Unfinished copy-paste from `ClubActivity` (`/*TODO*/`, `ViewPagerClubAdapter` returning 6 hardcoded club tabs `"About","Images","Members","Events","Chat","Discuss"`, `extras`: `club_model`, `session_id`, `is_admin`, and calls `finish()` immediately if `session_id == 0`).
- **Material 3 UX Modernization Notes:** Do NOT port these two dead `ClubActivity` clones verbatim. Instead, implement Video Pop-Quizzes in Flutter Track B as **timestamped interactive MCQ checkpoints** overlaid on the video player timeline (sharing `QuizDataSetModel` & `PopQuizLeaderBoard` contracts).
