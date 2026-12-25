# Domain 17 — Flashcards (Review) & Conversation Games

> **Module Scope:** Spaced-review question/answer flashcards (`ReviewMainFragment`, `ReviewActivity`, `ReviewSubjectFavoritesActivity`) and peer social vocabulary/English conversation games (`ConversationMyGamesActivity`, 3-tab `ConversationGameActivity`, `CreateEditViewConversationGameActivity`, `CreateEditViewConversationGameQuestionActivity`) where players earn points catching opponent assigned words in live speech.
> **Legacy Brand Note:** Retire `Aayaa` -> **Aya**.

---

## Domain Role Permissions Matrix (11 Roles + Staff/Teacher/Guardian Tiers)

| Role / Tier | Entry Point & Navigation | Use Flashcards (`Review`) | Play Conversation Games | Author Flashcards / Words |
|---|---|---|---|---|
| **JuniorKids** | `MainKidsActivity` (uses `KidsLibraryActivity` storybooks, not flashcards) | None | None | None |
| **Student** (`Student`/`MaleStudent`/`FemaleStudent`/`Sr`) | `LibraryActivity` Tab 1 (`REVIEW` -> `ReviewMainFragment`); `MainActivity` -> `ConversationMyGamesActivity` | Browse subjects, flip Q&A cards (`ReviewActivity`), favorite cards (`favReview`) | Create games, invite contacts, catch words (`wordCaught`), approve/reject claims (`wordCaughtApproved/Rejected`) | Cannot author `Review` flashcards; can play/create `Conversation` games |
| **TeacherTypeA / TeacherTypeB** | `LibraryActivity` Tab 1 (`REVIEW`); `ManageContentActivity` Tab 5 (`REVIEW`) & Tab 8 (`WORDS`) | Flip & favorite flashcards | Create/play conversation games with students or peers | Author flashcards (`CreateEditViewManageContentReview`) & school word bank (`CreateEditViewConversationGameQuestionActivity`) |
| **GuardianTypeA / B / C** | `LibraryActivity` Tab 1 (`REVIEW`, via Drawer -> `Library`; `GuardianTypeC` unwired in `MainActivity`) | Preview flashcards & favorites | Optional access via Contacts/Library | None |
| **StaffTypeA / B / C / D** | Staff drawer omits `Library`; optional social access | Excluded | Excluded unless social enabled | None |
| **Principal** | `LibraryActivity` / `ReviewMainFragment` | Preview flashcards | Preview | None |
| **SchoolAdmin** | `ManageContentActivity` Tab 5 (`REVIEW`) & Tab 8 (`WORDS`) | Preview flashcards | Administer school word pool | Create/edit/delete flashcards (`Review`) & conversation words |
| **Trustee** | `LibraryActivity` (if navigated) | Preview | None | None |
| **ExStudent** / **Guest** | Excluded | None | None | None |
| **Main** (Super Admin) | `ManageContentActivity` Tab 5 & 8 | Platform QA | Platform word pool curation | Create/curate global public flashcards & word categories |

---

## Flashcards (`Review`)

### Screen 17.1 — `ReviewMainFragment`
- **Screen ID:** `17.1` | **FQCN:** `in.thinktek.aayaa.ui.fragment.library.ReviewMainFragment`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/17-flashcards-and-conversation-games/review-main-fragment.png`
- **Purpose & Navigation Path:** `LibraryActivity` Tab 1 (`REVIEW`). Displays a top `FAVORITES` summary banner alongside school subjects (`ReviewMainSubjectListModel`) with chapter counts (`reviewMainNumberOfChapters`).
- **Tap Actions:** Tapping `FAVORITES` launches `ReviewActivity` (`show_favorites=1`, `type="favorites"`) or `ReviewSubjectFavoritesActivity`; tapping a Subject launches `ReviewActivity` (`select_id=subjectId`, `type="subject"`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/review/listOfReviewSubjects` -> `ReviewMainObjectModel` (`review_main`: `"1"` `List<ReviewMainSubjectListModel>`, `"2"` `ReviewMainFavoritesModel`).
  - **MySQL Tables:** `review`, `review_favorites`, `subjects`, `chapters`.

### Screen 17.2 — `ReviewActivity`
- **Screen ID:** `17.2` | **FQCN:** `in.thinktek.aayaa.ui.activity.ReviewActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/17-flashcards-and-conversation-games/review-activity.png`
- **Purpose & Navigation Path:** Interactive flashcard deck viewer launched from `ReviewMainFragment`.
- **UI Anatomy (`activity_review.xml`):**
  - Toolbar (`"Mathematics Flashcards"`), centered large elevated card showing `"Question"` (taps/flips to `"Answer"` showing `answerText` / `answerImageLink`), top-right amber Star FAB (`#fab_fav` -> toggles `POST /api/review/favReview`), bottom-center circular green deck counter (`1`), and bottom-right amber Next FAB (`>`). Also exposes `#fab_start` / `#fab_end` controls for jumping across deck.
  - **Dialogs:** `"Downloading ...."` / `"Fetching reviews"`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/review/getReview` (`select_id`, `show_favorites`, `type`) -> `ReviewListObjectModel` (`reviews`: `"1"` `reviewId`, `"2"` `questionHasText`, `"3"` `questionText`, `"4"` `questionHasImage`, `"5"` `questionImageLink`, `"6"` `answerHasText`, `"7"` `answerText`, `"8"` `answerHasImage`, `"9"` `answerImageLink`, `"a"` `isFav`).
  - `POST /api/review/favReview` (`review_id`) -> `ResponseObjectModel`.
  - **MySQL Tables:** `review`, `review_favorites`.

### Screen 17.3 — `ReviewSubjectFavoritesActivity`
- **Screen ID:** `17.3` | **FQCN:** `in.thinktek.aayaa.ui.activity.ReviewSubjectFavoritesActivity`
- **Capture Status:** `captured` *(unfinished legacy stub)*
- **Screenshot:** `../../marketing/screenshots/android-atlas/17-flashcards-and-conversation-games/review-subject-favorites-activity.png`
- **Purpose & Defect Note:** Intended to filter favorite flashcards by subject, but `ReviewSubjectFavoritesActivity.java` inflates `R.layout.activity_settings` unmodified — rendering `"Settings / Select theme / Light theme / Normal theme / Dark theme / Notifications - "`! **Retire or replace** with a `"Favorites"` filter chip inside `ReviewMainFragment` / `ReviewActivity`.

---

## Conversation Games ("Con-Versation")

### Screen 17.4 — `ConversationMyGamesActivity`
- **Screen ID:** `17.4` | **FQCN:** `in.thinktek.aayaa.ui.activity.list.ConversationMyGamesActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/17-flashcards-and-conversation-games/conversation-my-games-activity.png`
- **Purpose & Navigation Path:** User's active and completed Conversation Games lobby (`"You're Con-Versation games"`, sic). Reached from Desk/Library/Social shortcuts.
- **UI Anatomy:** Sticky headers `ACTIVE` / `CLOSED - 1`, game cards (`Mathematics Conversations #1 - Created by you`), circular game avatar, `"Your points - "` + blue `85` badge, `"You are leading in this game"`, creation timestamp (`2026-12-18 09:00:00`), Search menu, and bottom-right amber `+` FAB -> `CreateEditViewConversationGameActivity`. Tapping a game opens `ConversationGameActivity`.
- **Legacy API Contract & Schema Gap:**
  - `POST /api/conversations/listOfMyGames` -> `ConversationMyGamesObjectModel` (`games`: `"1".."g"`).
  - **Schema Gap Note:** `conversations_*` tables are **absent from `00_baseline_structure.sql`** (`candidateTables: []` in catalog); if retained in Flutter Track B, requires adding `conversation_games`, `conversation_players`, `conversation_questions`, and `conversation_assigned_words` tables via migration, or retiring the legacy game in favor of Classroom Vocabulary Challenges.

### Screen 17.5 — `ConversationGameActivity` (3-Tab Game Arena)
- **Screen ID:** `17.5` (`17.5.0`..`17.5.2`) | **FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.ConversationGameActivity` (+ `ViewPagerConversationGameAdapter`)
- **Child Fragments & Captures:**
  - Tab 0 `LEADERBOARD` (`ConversationLeaderboardFragment`, `17.5.0`) — `captured`: `../../marketing/screenshots/android-atlas/17-flashcards-and-conversation-games/conversation-leaderboard-fragment.png`
  - Tab 1 `WORDS` / Assigned to Me (`ConversationMyGameQuestionsFragment`, `17.5.1`) — `captured`: `../../marketing/screenshots/android-atlas/17-flashcards-and-conversation-games/conversation-my-game-questions-fragment.png`
  - Tab 2 `PLAYER WORDS` (`ConversationPlayerGameQuestionsFragment`, `17.5.2`) — `captured`: `../../marketing/screenshots/android-atlas/17-flashcards-and-conversation-games/conversation-player-game-questions-fragment.png`
- **Purpose & UI Anatomy:**
  - **Tab 0 (`LEADERBOARD`):** Lists all players ranked by points (`ConversationsLeaderboardModel`), creator actions to add player from contacts (`addConversationUser`), remove player (`removeConversationUser`), or close game (`closeConversation`).
  - **Tab 1 (`WORDS` — My Words / Approvals):** Lists words assigned to players for the creator/player to approve (`wordCaughtApproved`) or reject (`wordCaughtRejected`) claims (`"No words found."` when unseeded).
  - **Tab 2 (`PLAYER WORDS`):** Lists other players' secret assigned words (`listOfOtherPlayers` -> `listOfPlayerGameQuestions`) with a `"Caught!"` trigger (`wordCaught`) when you catch a classmate saying their target word.
- **Legacy API Contract:** `listOfLeaderboard`, `addConversationUser`, `removeConversationUser`, `closeConversation`, `listOfOtherPlayers`, `listOfMyGameQuestions`, `listOfPlayerGameQuestions`, `wordCaught`, `wordCaughtApproved`, `wordCaughtRejected`.

### Screen 17.6 — `CreateEditViewConversationGameActivity`
- **Screen ID:** `17.6` | **FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.conversation.CreateEditViewConversationGameActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/17-flashcards-and-conversation-games/create-edit-view-conversation-game.png`
- **UI Anatomy & API (`activity_create_conversation_game.xml`):** Single `#text_input_layout_title` (`"Game title"`, `max=240`, non-blank validation) + `#fab_send` -> `POST /api/conversations/createConversation` (`title`) -> `ResponseWithIdObjectModel`, then opens `ConversationGameActivity`.

### Screen 17.7 — `CreateEditViewConversationGameQuestionActivity`
- **Screen ID:** `17.7` | **FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.conversation.CreateEditViewConversationGameQuestionActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/17-flashcards-and-conversation-games/create-edit-view-conversation-game-question.png`
- **UI Anatomy & API (`activity_create_conversation_game_question.xml`):**
  - CheckBox `Word has an image`, `#text_input_layout_title` (`Word`, `max=150`), `Category - ` spinner/picker (`Admission`, etc. -> `word_type`), `Delete word` button (`is_deleted=1`), `#fab_edit`, `#fab_send` -> `POST /api/conversations/createUpdateConversationQuestion`.

---

## Domain 17 Material 3 UX Modernization Notes
1. **Flashcard Ergonomics (`ReviewActivity`):** Add 3D card flip animation on tap + swipe-left/right gestures (`"Still Learning"` vs `"Got It"`) for true spaced repetition instead of a flat single next `>` FAB, and retire `ReviewSubjectFavoritesActivity` (currently a broken `SettingsActivity` clone).
2. **Grammar & Date Polish:** Fix `"You're Con-Versation games"` -> `"Conversation Games"` and format wrapped timestamps (`2026-1 / 2-18 09:...`) as concise `"18 Dec"`.
3. **Collapse Game Creation Modal:** Turn `CreateEditViewConversationGameActivity` (single 1-field Activity) into an inline M3 `AlertDialog` inside `ConversationMyGames`.
