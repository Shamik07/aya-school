# Domain 18 — Library, Manage Content, Kids Shell & Achievements

> **Module Scope:** Student/guardian learning Library (`LibraryActivity` tabs for Videos, Apps, Books, Games alongside Quiz & Review), Admin/Teacher CMS (`ManageContentActivity` tabs for Videos, Apps, Games, Books, Quiz, Review, Conversation Words + all 8 `createEditView/manageContent/` forms), Junior Kids 12-tile shell (`MainKidsActivity` -> `KidsLibraryActivity`, `KidsAchievementsActivity`, `KidsFriendsTeachersActivity`, `KidsPhotosActivity`), and Student Achievement Badges (`AchievementsMyFragment`, `CreateEditViewAchievementActivity`).
> **Legacy Retirement Rule:** `ManageContentGifFragment`, `ManageContentGifCategoriesFragment`, `CreateEditViewManageContentGifActivity`, and `CreateEditViewManageContentGifCategoriesActivity` are **permanently retired** (`retired_excluded` per `SPEC.md` §2.1 & `MODULE_MIGRATION_PLAN.md` Bucket 4).

---

## Domain Role Permissions Matrix (11 Roles + Staff/Teacher/Guardian Tiers)

| Role / Tier | Entry Point & Navigation | Browse Library / Kids Content | Manage Content (CRUD) | Award / Create Achievements |
|---|---|---|---|---|
| **JuniorKids** (`MaleStudentJr`/`FemaleStudentJr`) | `MainKidsActivity` (12-tile grid: tiles `0..3` -> `KidsLibraryActivity`, `4..5` -> `KidsFriendsTeachersActivity`, `8` -> `KidsAchievementsActivity`, `9` -> `KidsPhotosActivity`) | Watch storybooks, kids videos, apps, games, class photos, badges | None | View own badges only |
| **Student** (`Student`/`MaleStudent`/`FemaleStudent`/`Sr`) | `LibraryActivity` (Tabs 2–5: `VIDEOS`, `APPS`, `BOOKS`, `GAMES`); `DeskActivity` -> `AchievementsMyFragment` | Browse & open library links (`itemClickCountLibrary`); view own rank & earned achievements | None | None |
| **TeacherTypeA** (`IS_CLASS_TEACHER=true`) | `LibraryActivity`; `ManageContentActivity` (`teacher` upload videos if `can_upload_videos`); `DeskActivity` / Drawer | Browse all school library content | Create/edit own videos/quizzes/reviews (role-scoped) | Create & award class achievements (`CreateEditViewAchievementActivity`) |
| **TeacherTypeB** (`IS_CLASS_TEACHER=false`) | Same (`LibraryActivity`, `ManageContentActivity`) | Browse all school library content | Create/edit own subject content | Create & award subject achievements |
| **GuardianTypeA / B / C** | `LibraryActivity` via Drawer -> `library` (`GuardianTypeC` unwired in `MainActivity`) | Browse ward's school library (`VIDEOS`/`APPS`/`BOOKS`/`GAMES`) | None | View ward achievements via `EvaluateDetailsActivity` |
| **StaffTypeA / B / C / D** | Excluded from `Library` & `ManageContent` in staff nav menus | None | None | None |
| **Principal** | `LibraryActivity`, `Desk` | Browse library & inspect achievements | Read-only oversight | Award/approve school-wide achievements |
| **SchoolAdmin** | Drawer `manage_content` -> `ManageContentActivity` | Full visibility of school CMS items & click analytics | Create/edit/delete school Videos, Apps, Books, Games, Quizzes, Reviews, Words | Create & award school achievements |
| **Trustee** | Optional `LibraryActivity` inspection | Read-only | None | None |
| **ExStudent** / **Guest** | Excluded | None | None | None |
| **Main** (Super Admin) | `ManageContentActivity` | Full cross-school global catalog | Publish `is_public=1` global library items & manage all content | Global achievement templates |

---

## `LibraryActivity` (Consumer Learning Catalog)

- **Host Activity:** `in.thinktek.aayaa.ui.activity.viewpager.LibraryActivity` (`ViewPagerLibraryAdapter`, `menu_main` Search + right-edge Subject Filter drawer).

| ID | Tab & Fragment FQCN | Screenshot (`marketing/screenshots/android-atlas/18-library-and-manage-content/`) | Endpoint, Params & Model |
|---|---|---|---|
| **18.1** | Tab 2 `VIDEOS` (`LibraryVideosFragment`) | `library-videos-fragment.png` (`captured`) | `POST /api/library/listOfVideosLibrary` (`subject_id`) -> `LibraryVideosObjectModel` (`library_videos`: `"1".."8"`) |
| **18.2** | Tab 3 `APPS` (`LibraryAppsFragment`) | `library-apps-fragment.png` (`captured`) | `POST /api/library/listOfAppsLibrary` (`subject_id`) -> `LibraryAppsObjectModel` (`library_apps`: `"1".."8"`) |
| **18.3** | Tab 4 `BOOKS` (`LibraryBooksFragment`) | `library-books-fragment.png` (`captured`) | `POST /api/library/listOfBooksLibrary` (`subject_id`) -> `LibraryBooksObjectModel` (`library_books`: `"1".."8"`) |
| **18.4** | Tab 5 `GAMES` (`LibraryGamesFragment`) | `library-games-fragment.png` (`captured`) | `POST /api/library/listOfGamesLibrary` (`subject_id`) -> `LibraryGamesObjectModel` (`library_games`: `"1".."8"`) |

- **Shared Interaction:** Tapping any item posts `POST /api/library/itemClickCountLibrary` (`library_item_id`, `type`) and opens `YoutubeActivity` (videos), Play Store / package launch (apps/games), or `bookLink` browser/reader (books). Right-side drawer filters by `subject_id` fetched from `library/listOfSubjectsLibrary`.
- **MySQL Tables:** `library_videos`, `library_apps`, `library_books`, `library_games`, `subjects`.

---

## `ManageContentActivity` (CMS Tabs)

- **Host Activity:** `in.thinktek.aayaa.ui.activity.viewpager.ManageContentActivity` (`ViewPagerManageContentAdapter`, dual left-nav + right-filter drawers).

| ID | Tab & Fragment FQCN | Capture Status / Screenshot (`marketing/screenshots/android-atlas/18-library-and-manage-content/`) | Endpoint & Model |
|---|---|---|---|
| **18.5** | Tab 0 `VIDEOS` (`ManageContentVideosFragment`) | `captured`: `manage-content-videos-fragment.png` | `POST /api/library/manageContentListOfVideos` -> `ManageContentVideosObjectModel` |
| **18.6** | Tab 1 `APPS` (`ManageContentAppsFragment`) | `captured`: `manage-content-apps-fragment.png` | `POST /api/library/manageContentListOfApps` -> `ManageContentAppsObjectModel` |
| **18.7** | Tab 2 `GAMES` (`ManageContentGamesFragment`) | `captured`: `manage-content-games-fragment.png` | `POST /api/library/manageContentListOfGames` -> `ManageContentGamesObjectModel` |
| **18.8** | Tab 3 `BOOKS` (`ManageContentBooksFragment`) | `captured`: `manage-content-books-fragment.png` | `POST /api/library/manageContentListOfBooks` -> `ManageContentBooksObjectModel` |
| **18.9** | Tab 4 `QUIZ` (`ManageContentQuizFragment`) | `captured`: `manage-content-quiz-fragment.png` | `POST /api/quiz/manageContentListOfQuizzes` -> `ManageContentQuizObjectModel` |
| **18.10** | Tab 5 `REVIEW` (`ManageContentReviewFragment`) | `captured`: `manage-content-review-fragment.png` | `POST /api/review/manageContentListOfReviews` -> `ManageContentReviewObjectModel` |
| **18.11** | Tab 6 `GIF CATEGORIES` (`ManageContentGifCategoriesFragment`) | `retired_excluded` | *Retired Bucket 4 module — excluded from Flutter Track B* |
| **18.12** | Tab 7 `GIF` (`ManageContentGifFragment`) | `retired_excluded` | *Retired Bucket 4 module — excluded from Flutter Track B* |
| **18.13** | Tab 8 `WORDS` (`ManageContentConversationGameQuestionsFragment`) | `captured`: `manage-content-conversation-game-questions-fragment.png` | `POST /api/conversations/listOfAllQuestions` -> `ConversationAllQuestionsMainObjectModel` |

- **UI Anatomy (CMS Cards):** Show item title, Subject & Chapter/School tags, Public flag (`is_public`), Click count / Used count / Correctly answered count, creation timestamp, right-edge subject filter drawer (`Showing content of all subjects` snackbar), and bottom-right `+` FAB opening the corresponding `CreateEditViewManageContent*` form.

---

## All 8 `createEditView/manageContent/` Forms

| ID | Form Class FQCN | Capture Status / Screenshot (`18-library-and-manage-content/`) | Form Fields, Validation & Endpoints |
|---|---|---|---|
| **18.14** | `CreateEditViewManageContentAppsActivity` | `captured`: `create-edit-view-manage-content-apps.png` | `title` (150), `author`, `description`, `app_link`, `app_package_name`, `image_link`, `rating`, `is_public`, `subject_id`, `is_deleted`, `#fab_edit`, `#fab_send`. API: `library/createUpdateAppLibrary`, `library/getIndividualApp` (`IndividualAppObjectModel`). |
| **18.15** | `CreateEditViewManageContentBooksActivity` | `captured`: `create-edit-view-manage-content-books.png` | Title typo `"Add an book to library"`; `title` (150), `author`, `description`, `book_link`, `book_store_id`, `image_link`, `numberOfPages`, `is_public`, `subject_id`. API: `library/createUpdateBookLibrary`, `library/getIndividualBook` (`IndividualBookObjectModel`). |
| **18.16** | `CreateEditViewManageContentGamesActivity` | `captured`: `create-edit-view-manage-content-games.png` | Copy-paste typo `"Add an app to library"`; `title` (150), `author`, `description`, `game_link`, `game_package_name`, `image_link`, `rating`, `is_public`, `subject_id`. API: `library/createUpdateGameLibrary`, `library/getIndividualGame` (`IndividualGameObjectModel`). |
| **18.17** | `CreateEditViewManageContentQuizActivity` | `captured`: `create-edit-view-manage-content-quiz.png` | `question_has_text`, `question`, `question_has_image`, `question_image_link`, `number_of_options` (`2..4`), `option_a..d`, `option_a..d_is_answer`, `subject_id`, `chapter_id`, `#fab_edit`, `#fab_send`. API: `quiz/createUpdateQuiz`, `quiz/getIndividualQuiz` (`IndividualQuizObjectModel`). |
| **18.18** | `CreateEditViewManageContentVideosActivity` | `captured`: `create-edit-view-manage-content-videos.png` | `title` (150), `author`, `description`, `video_link`, `youtube_id`, `image_link`, `duration`, `is_public`, `subject_id`. API: `library/createUpdateVideoLibrary`, `library/getIndividualVideo` (`IndividualVideoObjectModel`). |
| **18.19** | `CreateEditViewManageContentReview` *(note missing `Activity` suffix in FQCN)* | `captured`: `create-edit-view-manage-content-review.png` | 4 content toggles (`question_has_image/text`, `answer_has_image/text`), cascading selectors (`SELECT STREAM` -> `COURSE` -> `COURSE YEAR` -> `SUBJECT` -> `CHAPTER`), question/answer text & UCrop image pickers, `#fab_edit`, `#fab_send`. API: `review/createUpdateReview`, `review/getIndividualReview` (`IndividualReviewObjectModel`). |
| **18.20** | `CreateEditViewManageContentGifActivity` | `retired_excluded` | *Retired Bucket 4 module (`gif_title`, `gif_link`, `gif_category_id`) — excluded from Flutter Track B* |
| **18.21** | `CreateEditViewManageContentGifCategoriesActivity` | `retired_excluded` | *Retired Bucket 4 module (`gif_category_title`, `gif_category_icon_link`) — excluded from Flutter Track B* |

---

## Junior Kids Shell Targets (`MainKidsActivity` Tiles) & Achievements

- **18.22 `KidsLibraryActivity`** (`in.thinktek.aayaa.ui.activity.list.kids.KidsLibraryActivity`) — `captured`: `kids-library-activity.png`
  - **Navigation:** `MainKidsActivity` tiles `0..3` (`type="books"`, `"videos"`, `"apps"`, `"games"`). Visualizes large thumbnail cards (`Story Books`) + orange back FAB. Calls `POST /api/library/listOf*Library`.
- **18.23 `KidsAchievementsActivity`** (`in.thinktek.aayaa.ui.activity.list.kids.KidsAchievementsActivity`) — `captured`: `kids-achievements-activity.png`
  - **Navigation:** `MainKidsActivity` tile `8`. Displays `"My Badges"` cards (`KidsAchievementsObjectModel`) via `POST /api/achievement/listOfAchievements`.
- **18.24 `KidsFriendsTeachersActivity`** (`in.thinktek.aayaa.ui.activity.list.kids.KidsFriendsTeachersActivity`) — `captured`: `kids-friends-teachers-activity.png`
  - **Navigation:** `MainKidsActivity` tiles `4..5`. Lists kid-safe peers & teachers (`"My Friends"`, `Meera Kulkarni`).
- **18.25 `KidsPhotosActivity`** (`in.thinktek.aayaa.ui.activity.list.kids.KidsPhotosActivity`) — `captured`: `kids-photos-activity.png`
  - **Navigation:** `MainKidsActivity` tile `9`. Displays `"Class Photos"` (`Mathematics Division #1`) without child camera biometrics.
- **18.26 `AchievementsMyFragment`** (`in.thinktek.aayaa.ui.fragment.desk.AchievementsMyFragment`) — `captured`: `achievements-my-fragment.png`
  - **Navigation:** `DeskActivity` Tab 1 (`ACHIEVEMENTS`) / `EvaluateDetailsActivity`. Top `POINTS` summary (`RD`, `Rank - 12`, `Points - 12`) + `ACHIEVEMENTS` badge cards (`AchievementsMyMainObjectModel`, `achievement/listOfAchievements`). Tables: `achievements`, `achievement_students`, `achievement_teachers`.
- **18.27 `CreateEditViewAchievementActivity`** (`in.thinktek.aayaa.ui.activity.createEditView.desk.CreateEditViewAchievementActivity`) — `captured`: `create-edit-view-achievement.png`
  - **UI Anatomy & Validation:** Title (`max=150`), Abbreviation (`max=3`), Points, Description, `Achievement has title image` & `Achievement has image` UCrop uploads, `school_class_id`/`school_div_id`, `awardAchievement` (`student_id`), exit warning `"You have selected the student to award this achievement to but you haven't awarded the achievement yet. Do you want to exit achievement without awarding it ?"`. API: `achievement/createUpdateAchievement`, `achievement/awardAchievement`, `achievement/getIndividualAchievement`.

---

## Domain 18 Material 3 UX Modernization Notes
1. **CMS Navigation & Dual Hamburger Defect:** `ManageContentActivity` renders two identical hamburger icons side by side in the TopAppBar (left = navigation drawer, right = subject filter!). Replace the right icon with a labeled `FilterList` icon or horizontal Subject `FilterChip` bar, and remove the retired `GIF` / `GIF CATEGORIES` tabs completely.
2. **Copy-Paste Labels & Unreadable Kids Cards:** Fix `"Add an book to library"` (`BooksActivity`), `"Add an app to library"` (`GamesActivity`), and `KidsLibraryActivity` blank purple cards (show book/video title, author, and duration/pages overlaid on clean rounded thumbnails + eliminate redundant Back FAB).
3. **Cascading Taxonomy Selectors:** In `CreateEditViewManageContentReview` / `Quiz`, replace 5 full-width stacked `SELECT STREAM`..`SELECT CHAPTER` buttons with a searchable M3 breadcrumb picker (`Subject -> Chapter`, pre-scoped to the school's active curriculum).
