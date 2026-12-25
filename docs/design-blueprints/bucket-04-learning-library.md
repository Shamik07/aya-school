# Bucket 4 Blueprint — Interactive Learning & Library (Quizzes, Video Pop-Quizzes, Flashcards, Conversation Games, Library & Content Studio)

> **Design System:** [DESIGN.md](../../DESIGN.md) (v1.1, Approved)
> **Atlas Sources:** `16-quizzes-and-video-pop-quizzes.md` (9 Activities, 1 Fragment, 7 PNGs) + `17-flashcards-and-conversation-games.md` (6 Activities, 4 Fragments, 9 PNGs) + `18-library-and-manage-content.md` (15 Activities, 14 Fragments, 23 PNGs)
> **Status:** Draft v1.1 — Round 2 Verified (Ready for Approval)
> **Coverage Check:** `30 / 30` Activities + `19 / 19` Fragments = `49 / 49` classes (`100%`).

---

## 1. JIT Screen Consolidation Map (`30 Activities + 19 Fragments` -> `3 URL-Synced Views + Focused Studios`)

Legacy Android scattered interactive learning across 49 classes, dual identical hamburger icons, deprecated `YouTubeAndroidPlayerApi`, 4 dead GIF modules, 2 manifest-omitted `ClubActivity` clones, a broken `ReviewSubjectFavoritesActivity` inflating `activity_settings`, client-trusted quiz scores, and copy-paste labels (`"You're Con-Versation games"`, `"Add an book to library"`, `"Help"` on teacher videos). Aya consolidates them into **3 URL-synced workspace views** mounted inside the persistent rail/sidebar (`>=600px`): **Learn** (`/app/:role/learn`), **Library** (`/app/:role/library`), and **Manage Content** (`/app/:role/manage-content`), plus the walled-garden **Junior Kids** tiles.

*Note on plain UI language:* Never expose internal flags in UI labels. Use **`"Share with younger kids (under 10)"`** (not `kidFriendly`), **`"Public to all schools (Aya team only)"`** (not `is_public=1`), **`"Saved draft"`** (not raw status enums), **`"Question stop"` / `"3 quiz stops"` / `"+ Add stop"`** (not `checkpoint pin`), **`"Privacy-safe video player"`** (not `youtube-nocookie.com` / `HLS`), and **`"Review stage (New · Practicing · Confident)"`** (not `Leitner`).

### 1.1 `16-quizzes-and-video-pop-quizzes.md` (9 Activities + 1 Fragment)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 1 | `QuizMainFragment` | Fragment | `Learn` (`/app/:role/learn?tab=quizzes`) | **Redesigned** | Replaces monolithic list with clean Subject -> Chapter cards (`<=3` data slots/row on `<600px`). |
| 2 | `QuizChapterListActivity` | Activity | `Learn` (`?tab=quizzes&subject=<id>`) | **Merged** | Inline chapter picker; fixes `chap / terN` wrapping & raw `schoolDivTag_1` keys. |
| 3 | `QuizActivity` | Activity | `Timed Quiz Arena` (`/app/:role/learn/quiz/:id`) | **Fixed & Redesigned** | **Kills client-trusted `final_score` tampering** & 2-calls/question spam via atomic server-graded `submitAttempt`. Restores 3-heart life HUD, haptics, `Practice Mode` (no timer), and `A–D` keys. |
| 4 | `QuizLeaderBoardActivity` | Activity | `Kind Class Leaderboard` sheet/pane | **Redesigned** | Top 3 podium + personal row + **`"Keep my score private"`** toggle; **zero public bottom ranks**. Non-`Student` roles excluded (`excludeFromLeaderboard: true`). Removes redundant orange Back FAB. |
| 5 | `YoutubeActivity` | Activity | `Video Pop-Quiz Studio` (`/app/:role/learn/video/:id`) | **Fixed & Redesigned** | **Replaces deprecated `YouTubeAndroidPlayerApi`** with privacy-safe video player (`youtube-nocookie.com` IFrame / HLS) + `-15s/+15s` seek + draggable quiz stops. |
| 6 | `YoutubeVideoActivity` | Activity | `Video Pop-Quiz Studio` (player pane) | **Merged** | Unified player view with `https://` allowlist & **Grown-up check** (Parental Gate) on any external link. |
| 7 | `TeacherListOfMyVideosActivity` | Activity | `Manage Content` (`?type=videos&owner=me`) | **Fixed & Merged** | **Replaces `"Help"` bug with `"My Videos"`** and removes raw `"Video link: https://..."` text; lists teacher-owned videos with quiz stop counts. |
| 8 | `PopQuizLeaderBoardActivity` | Activity | `Kind Class Leaderboard` (`?mode=video`) | **Merged** | Same podium + opt-out component scoped to video pop-quiz attempts. |
| 9 | `VideoLectureQuizGroupsActivity` | Activity | — | **Retired** | Manifest-omitted dead `ClubActivity` clone (never reachable). |
| 10 | `VideoQuizMainActivity` | Activity | — | **Retired** | Manifest-omitted dead `ClubActivity` clone (never reachable). |

### 1.2 `17-flashcards-and-conversation-games.md` (6 Activities + 4 Fragments)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 11 | `ReviewMainFragment` | Fragment | `Learn` (`?tab=flashcards`) | **Redesigned** | Clean deck grid with mastery ring & due-today count (spaced-review queue). |
| 12 | `ReviewActivity` | Activity | `Flashcard Deck Studio` (`/app/:role/learn/deck/:id`) | **Redesigned** | Real `Space` flip (`150ms ease-out`), `←/→` nav, swipe `Still Learning` / `Got It` (`S`/`G` keys, `EditableText` guarded). |
| 13 | `ReviewSubjectFavoritesActivity` | Activity | `Learn` (`?tab=flashcards&filter=favorites`) | **Retired & Replaced** | **Legacy bug:** inflated `R.layout.activity_settings` verbatim. Replaced by a single `Favorites` filter chip. |
| 14 | `ConversationMyGamesActivity` | Activity | `Learn` (`?tab=conversations`) | **Fixed & Merged** | **Replaces `"You're Con-Versation games"` with `"Word Games"`.** Schema-gated until `conversations_*` migration lands; empty state: `"Word Games are coming soon — ask your teacher when your school turns them on."` |
| 15 | `ConversationGameActivity` | Activity | `Word Games` sheet/pane | **Redesigned** | Enforces **same-school contact allowlist** & blocks self-approval of `wordCaught`. |
| 16 | `CreateEditViewConversationGameActivity` | Activity | `New Word Game` sheet | **Merged** | Inline sheet composer; zero multi-FAB sprawl. |
| 17 | `CreateEditViewConversationGameQuestionActivity` | Activity | `Add Prompt Word` row | **Merged** | Inline word editor fixing duplicated `word_1..3` inputs. |
| 18 | `ConversationLeaderboardFragment` | Fragment | `Kind Class Leaderboard` (`?mode=words`) | **Merged** | Shared Top 3 podium + personal row + opt-out component. |
| 19 | `ConversationMyGameQuestionsFragment` | Fragment | `Word Games` (`My Words` tab) | **Merged** | Inline list inside game pane (blocks self-approval). |
| 20 | `ConversationPlayerGameQuestionsFragment` | Fragment | `Word Games` (`Caught Words` tab) | **Merged** | Safe peer-only word status tracker (strictly same-school). |

### 1.3 `18-library-and-manage-content.md` (15 Activities + 14 Fragments)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 21 | `LibraryActivity` | Activity | `Library` (`/app/:role/library`) | **Fixed & Redesigned** | **Kills dual identical hamburger icons** & persistent snackbar overlapping card #3. Single search + `Books | Videos | Apps | Games` chips. |
| 22 | `LibraryBooksFragment` | Fragment | `Library` (`?type=book`) | **Redesigned** | Kills raw `libraryBookAuthor_1` key; shows cover art, title, author, reading level + `#FAF9F6` Storybook Reader option. |
| 23 | `LibraryVideosFragment` | Fragment | `Library` (`?type=video`) | **Merged** | Privacy-safe video player preview with **Grown-up check** for external links. |
| 24 | `LibraryAppsFragment` | Fragment | `Library` (`?type=app`) | **Merged** | Verified `https://` allowlist + **Grown-up check** before launching store/web URL. |
| 25 | `LibraryGamesFragment` | Fragment | `Library` (`?type=game`) | **Merged** | Same safe launcher with age-rating tag and fail-closed under-10 safety gate. |
| 26 | `KidsLibraryActivity` | Activity | `Junior Kids` -> `Books & Games` | **Redesigned** | Large rounded picture cards (`#FAF9F6` cream surface, `56px` touch targets), **fail-closed `kidFriendly == true` filter**, zero external escapes without **Grown-up check**. |
| 27 | `KidsAchievementsActivity` | Activity | `Junior Kids` -> `My Badges` | **Redesigned** | Visual sticker badges (replaces plain white text bars) with OS-native read-aloud label; removes redundant orange Back FAB. |
| 28 | `KidsFriendsTeachersActivity` | Activity | `Junior Kids` -> `Teachers & Family` | **Fixed & Redesigned** | Keeps pre-verified `Mom`/`Dad` 1-tap photo calls (`DESIGN.md` §5.3) even when school chat is off; **peer/teacher chat gated strictly behind `chatActive > 0`**. Removes fake `"Aya Family Video Room invitation sent"` snackbar. |
| 29 | `KidsPhotosActivity` | Activity | `Junior Kids` -> `School Photos` | **Redesigned** | Safe read-only album grid scoped strictly to child's school/class; no camera biometrics or public sharing. |
| 30 | `ManageContentActivity` | Activity | `Manage Content` (`/app/:role/manage-content`) | **Fixed & Redesigned** | **Kills dual hamburger icons.** Unified 2-pane/3-pane studio with granular RBAC (`is_public=1` **`Main` only**). |
| 31 | `ManageContentVideosFragment` | Fragment | `Manage Content` (`?type=videos`) | **Merged** | Master list with publish badge, `"Share with younger kids (under 10)"` toggle (defaults `false`), and quiz stop count. |
| 32 | `ManageContentBooksFragment` | Fragment | `Manage Content` (`?type=books`) | **Merged** | Master list with cover preview, author, class tag, and confirmed delete. |
| 33 | `ManageContentAppsFragment` | Fragment | `Manage Content` (`?type=apps`) | **Merged** | Master list with `https://` validation badge and age band. |
| 34 | `ManageContentGamesFragment` | Fragment | `Manage Content` (`?type=games`) | **Fixed & Merged** | **Replaces copy-paste `"Add an app to library"` CTA with `"Add a Game"`.** |
| 35 | `ManageContentQuizFragment` | Fragment | `Manage Content` (`?type=quiz`) | **Merged** | Bank-backed quiz list with Edit & confirmed Delete (fixes 1-click silent delete). |
| 36 | `ManageContentReviewFragment` | Fragment | `Manage Content` (`?type=review`) | **Merged** | **Spreadsheet-like bulk flashcard proofreader** (fixes clicking Next 49 times for 50 cards). |
| 37 | `ManageContentConversationGameQuestionsFragment` | Fragment | `Manage Content` (`?type=words`) | **Merged** | Schema-gated word bank moderation queue (same-school only). |
| 38 | `CreateEditViewManageContentVideosActivity` | Activity | `Content Inspector` (`type=video`) | **Redesigned** | Slide-over/right pane with privacy-safe preview, under-10 flag default `false`, and real Subject/Chapter picker. |
| 39 | `CreateEditViewManageContentBooksActivity` | Activity | `Content Inspector` (`type=book`) | **Fixed & Redesigned** | **Replaces `"Add an book to library"` typo with `"Add a Book"`**; PDF/URL validator & real Subject picker (no `.first.$1`). |
| 40 | `CreateEditViewManageContentAppsActivity` | Activity | `Content Inspector` (`type=app`) | **Redesigned** | Enforces strict `https://` allowlist and age-band tag. |
| 41 | `CreateEditViewManageContentGamesActivity` | Activity | `Content Inspector` (`type=game`) | **Fixed & Redesigned** | **Replaces `"Add an app to library"` with `"Add a Game"`**; same `https://` + fail-closed defaults. |
| 42 | `CreateEditViewManageContentQuizActivity` | Activity | `Quiz Composer` (`type=quiz`) | **Redesigned** | Adds Edit support, `>=2` MCQ options, strips `correctChoice` from student payload, real Chapter picker. |
| 43 | `CreateEditViewManageContentReview` | Activity | `Flashcard Deck Editor` (`type=review`) | **Redesigned** | Inline bulk table (`Front | Back | Hint | Review stage | Status`) + keyboard `Enter`/`Tab` rapid entry. |
| 44 | `CreateEditViewAchievementActivity` | Activity | `Award Badge` console (`?sheet=award-badge`) | **Redesigned** | **Adds bulk `"Award badge to class"` multi-student roster**; fixes raw `achievementAwardedBy_1` and timestamp wrapping (`2026-1 / 2-18`). |
| 45 | `AchievementsMyFragment` | Fragment | `Learn` / `Profile` -> `My Badges` | **Merged** | Visual earned badge shelf with shareable card option (no public shaming). |
| 46 | `ManageContentGifFragment` | Fragment | — | **Retired** | Permanently retired dead GIF module (child-safety & bloat cleanup). |
| 47 | `ManageContentGifCategoriesFragment` | Fragment | — | **Retired** | Permanently retired dead GIF module. |
| 48 | `CreateEditViewManageContentGifActivity` | Activity | — | **Retired** | Permanently retired dead GIF module. |
| 49 | `CreateEditViewManageContentGifCategoriesActivity` | Activity | — | **Retired** | Permanently retired dead GIF module. |

---

## 2. 11-Role + Sub-Tier RBAC Matrix (Positive Allowlist — Fail-Closed)

Covers all **27 legacy `USER_SUB_ACCOUNT_TYPE` strings** (`DESIGN.md` §5.1). **Replaces single boolean `canWriteAcademic`** with granular fail-closed server-enforced capabilities: `canPublishGlobalContent` (`Main` only), `canManageSchoolContent`, `canManageOwnContent`, `canUploadVideos` (**defaults `false` when unset**), `canAwardBadges`, `canUseKidsSafeLibrary`, `canPlayConversationGame`. Default is **`403 Forbidden` / hidden**.

| Role & Legacy Sub-Types | Learn (Quizzes, Videos, Flashcards, Word Games) | Library (`Books/Videos/Apps/Games`) | Manage Content (`is_public=1`) | Achievements & Leaderboard |
|---|---|---|---|---|
| **1. Junior Kids** (`MaleStudentJr`, `FemaleStudentJr`) | Read-only **kid-safe** decks/videos (`kidFriendly == true` only). **`Timed Quiz Arena` & `Word Games` (`canPlayConversationGame: false`) hidden (`403`).** **Grown-up check** on `Switch to parent view`, `Leave Kids mode`, and external links | `canUseKidsSafeLibrary` (`kidFriendly == true` fail-closed); **NO** raw external URL launch without **Grown-up check** | Hidden (`403`) | Own visual sticker badges; `Teachers & Family` preserves `Mom`/`Dad` 1-tap calls while **peer/teacher chat gates on `chatActive > 0`** |
| **2. Student (Sr)** (`Student`, `Male/FemaleStudent`, `Male/FemaleStudentSr`) | Play Quizzes, Video Pop-Quizzes, Flashcards; Word Games (same-school only, no self-approve) | Browse/open school library + public items (`https://` allowlist) | Hidden (`403`) | Eligible for **Kind Class Leaderboard** (`"Keep my score private"` toggle); view own badges |
| **3a. Teacher Type A** (`Teacher`, `TeacherTypeA`, `IS_CLASS_TEACHER=true`) | Preview & assign; **test attempts set `excludeFromLeaderboard: true`** | Browse & bookmark for class | **Own-item CRUD** (`canManageOwnContent`) + `canUploadVideos` (default `false`); **`is_public=1` denied (`403`)** | Bulk **Award Badge to Class** (`canAwardBadges`); view class leaderboard |
| **3b. Teacher Type B** (`TeacherTypeB`, `IS_CLASS_TEACHER=false`) | Same (`excludeFromLeaderboard: true`) | Browse & bookmark | Own-subject CRUD + `canUploadVideos` (default `false`); **`is_public=1` denied (`403`)** | Award badges to assigned students (`canAwardBadges`) |
| **4a–4c. Guardian Type A–C** (`Guardian`, `GuardianTypeA/B/C`) | Read-only ward progress & assigned decks (optional `?student=<id>`) | Read-only safe library recommendations | Hidden (`403`) | Read-only ward badges & streaks |
| **5a–5d. Staff Type A–D** (`Staff`, `StaffTypeA–D`) | Hidden (`403`) | Hidden (`403`) unless future Librarian scope | Hidden (`403`) | Hidden (`403`) |
| **6. Principal** (`Principal`) | Read-only oversight (`excludeFromLeaderboard: true`) | Read-only oversight | **Read-only oversight** (no silent edits) | Read-only badge & engagement summary |
| **7. School Admin** (`SchoolAdmin`) | Read-only oversight + preview (`excludeFromLeaderboard: true`) | Full school library browse | **Full school content CRUD** (`canManageSchoolContent`); **`is_public=1` denied (`403`)** | Manage school badge catalog & award (`canAwardBadges`) |
| **8. Trustee** (`Trustee`) | **Hidden (`403`)** | Read-only aggregate summary | **Hidden (`403`)** | **Hidden (`403`)** (aggregate report only) |
| **9. Ex-Student** (`ExStudent`, `ExStudentMale/Female`) | Hidden (`403`) | Hidden (`403`) | Hidden (`403`) | Read-only historical earned badges |
| **10. Guest** (`Guest`) | Hidden (`403`) | Public showcase only (if enabled on microsite) | Hidden (`403`) | Hidden (`403`) |
| **11. Main** (`Main`) | Tenant-scoped audit (`excludeFromLeaderboard: true`) | Tenant-scoped audit | **Exclusive `is_public=1` global publishing** + cross-school moderation | Audit only |

---

## 3. Side-by-Side 3-Platform Layout Blueprints

*Shared tokens across all 3 platforms:* `8px` spacing grid, max `5` font sizes per screen, `150ms ease-out` transitions (tabs, cards, quiz states, flashcard flip), `minTouchTargetHeight: 52px` (`56px` for Junior Kids), and `Wrap` for multi-chip bars at large OS font scales.

**5-State Async Contract (every Learn / Library / Studio view):**
- **Loading:** Shimmer skeleton cards matching row/grid geometry (never blank spinners).
- **Empty:** What belongs here + 1 clear CTA (e.g., `"Word Games are coming soon..."`).
- **Offline:** Banner + cached flashcards/books remain readable; **quiz submission disabled offline** (`"Reconnect to submit your score"`).
- **`403` Denied:** Calm role-boundary message + `Back to Home` button.
- **Error + Retry:** Plain-English error + 1-tap `Retry` (never silent catch or fake snackbar).

### 3.1 Mobile Compact (`<600px`) — Instagram Stories / WhatsApp JIT

```text
Learn (<600px):                           Video Pop-Quiz (<600px):
+------------------------------------+    +------------------------------------+
| [Sunrise High v]       [Bell] (MK) |    | [X]  Cell Division Quiz   [1:42]   |
+------------------------------------+    +------------------------------------+
| Learn                              |    | [ Privacy-safe video player 16:9 ] |
| [Quizzes][Videos][Cards][Words] →  |    | ──●─────────●──────────●─────────  |
| ────────────────────────────────── |    |   [-15s]   [▶ Play]   [+15s]       |
|  🔥 5-day streak · 1 freeze left   |    +------------------------------------+
|                                    |    | Bottom Sheet · Question stop 2/3   |
| [📐] Fractions Sprint      12 Qs   |    | Which phase splits chromatids?     |
|      Chapter 4 · Best 9 of 12      |    | [A] Prophase        (52px min)     |
|------------------------------------|    | [B] Anaphase        (52px min)     |
| [▶]  Cell Division Quiz   3 stops  |    | [  Check answer  ]                 |
|      Science · 4:15                |    +------------------------------------+
+------------------------------------+
```

- **Learn (`<600px`):** Horizontally scrollable / `Wrap` chip bar prevents overflow at large OS font scales. Strictly `<=3` slots per row (leading icon, title + compact subtitle, trailing count — zero redundant `"Play →"` text).
- **Flashcard Flip (`<600px`):** Full-screen focus view, `150ms ease-out` flip, swipe left/right with **Undo toast** for accidental swipes, auto-save progress on `[X]`. Primary filled **`Got It →`** (`52px`) + secondary outlined **`← Still Learning`** (`52px`).
- **Quiz Arena (`<600px`):** Full-screen focus view with 3-heart life HUD, optional timer toggle (**Practice Mode**), `>=52px` option cards, haptics on tap, **`Submit Quiz` hidden until final question**, and calm **`"Practice missed questions"`** summary.
- **Library (`<600px`):** Single TopAppBar (**no dual hamburger icons**), search bar, `Wrap`/scrollable `Books | Videos | Apps | Games` chips, 2-column cover grid. External links validate `https://` and trigger **Grown-up check** for Junior Kids.
- **Junior Kids (`<600px`):** Warm `#FAF9F6` cream surface, `56px` min touch targets (`Books & Games`, `My Badges`, `School Photos`, `Teachers & Family` keeping `Mom`/`Dad` calls while peer chat requires `chatActive > 0`), **zero `FittedBox(fit: BoxFit.fill)`**, **zero orange Back FABs**, and **Grown-up check** on **`Switch to parent view`**, **`Leave Kids mode`**, and any external link.

### 3.2 Web Medium (`600–1199px`) — WhatsApp Web 2-Pane Split

*Persistent `72px` compact icon-only `NavigationRail`. Strictly 2-pane (`>= 720px` inner `LayoutBuilder`, i.e., viewport `>= 792px`; single-pane push below `792px`).*

```text
+------+-----------------------------------------------------------------------+
| 72px | [Sunrise • Student v]     [Search / ⌘K]                   [Bell] (MK) |
| Rail +-------------------------+---------------------------------------------+
|      | Learn (Quizzes | Videos | Fractions Sprint                   [Play →] |
| [🏠] |        Cards   | Words) | 12 Questions · Practice or Timed (15 min)   |
| [🎮]*+-------------------------+─────────────────────────────────────────────+
| [📚] | ▸ Fractions Sprint      |  Top 3 Podium (Kind Class Leaderboard)      |
| [🛠] |   12 Qs · Best 9 of 12  |   [2] Urvi 92%  [1] Aarav 98%  [3] Dev 89%  |
|      |   Cell Division Video   |  Your best: 9 of 12 · Keep going!           |
| ──── |   3 stops · 4:15        |  [Keep my score private: ○] (teacher only)  |
| [⌘K] |   Algebra Deck          |  ─────────────────────────────────────────  |
|      |   5 due today           |  URL: /app/student/learn?tab=quizzes&id=14  |
+------+-------------------------+---------------------------------------------+
```

- **URL Contract** (replaces monolithic 8-chip `LearningHubView`; preserves optional `?school=<id>&student=<id>` strictly for multi-campus & Guardian ward context):
  - `/app/:role/learn?tab=quizzes|videos|flashcards|conversations&subject=<id>&id=<itemId>&filter=favorites` (path aliases `/learn/quiz/:id`, `/learn/video/:id`, `/learn/deck/:id` push focus views and restore exact parent `?tab=...&id=<itemId>` on Back/Forward).
  - `/app/:role/library?type=book|video|app|game&subject=<id>&q=<search>&id=<itemId>`
  - `/app/:role/manage-content?type=videos|apps|games|books|quiz|review|words&owner=me|school|public&filter=pending|draft|kidFriendly&q=<search>&id=<itemId>&pin=<pinId>&sheet=award-badge`
- **Keyboard** (`1–5` reserved for global rail/sidebar nav; ALL single-key shortcuts disabled inside `EditableText` and when a button/slider has focus):
  - *Lists / Tables:* `j/k` move row, `Enter` open, `/` focus search, `Cmd/Ctrl+K` command palette.
  - *Quiz Arena (`/learn/quiz/:id`):* `A–D` select option.
  - *Flashcards (`/learn/deck/:id`):* `Space` flip (`150ms`), `←/→` previous/next card, `S` = `Still Learning`, `G` = `Got It`.
  - *Video Pop-Quiz (`/learn/video/:id`):* `Space` play/pause, `←/→` seek `-15s / +15s`, `Esc` close focus mode/sheet.

### 3.3 Desktop Expanded (`>=1200px`) — Studios & Bulk Consoles

*Persistent collapsible `248px ↔ 64px` `AyaDesktopSidebar` (`Cmd/Ctrl+B`). Fluid `maxWidth: null` canvas. On **`1200–1439px`**, use strictly **2 panes** (Items List + Player/Editor; the `300px` Question Stop Inspector opens as a slide-over drawer). **3rd persistent column opens only at `>= AyaBreakpoints.wideInspectorMin (1440)`** (or when `Cmd/Ctrl+B` collapses the sidebar to `64px`).*

```text
+---------------+-----------------------------------------------------------------------------+
| Sidebar (248) | Manage Content · Videos  [All] [Mine] [Saved draft]    [+ Add Video]        |
|  Learn        +--------------------+-----------------------------------+--------------------+
|  Library      | Items List (260px) | VIDEO POP-QUIZ STUDIO (≥1440 3-col)| Question Stop (300)|
|  Manage*      | ▸ Cell Division    | [ Privacy-safe video player 16:9 ]| Time: [01:42] ±1s  |
|               |   3 stops · School | ──●─────────●──────────●───────── | Question: ________ |
|  [⌘B Collapse]|   Fractions Intro  |   0:45     1:42       3:10        | [A] [B*] [C] [D]   |
|               |   2 stops · Draft  | [-15s][▶ Play][+15s][+ Add stop]  | [Save] [Delete]    |
+---------------+--------------------+-----------------------------------+--------------------+
```

- **Video Pop-Quiz Studio (`>=1200px`):** Embedded privacy-safe video player + **draggable quiz stop markers** + inline **`mm:ss` / `±1s` keyboard stepping** (accessibility & precision), timestamp-overlap warning/snap, and **Undo** on drag/delete.
- **Bulk Flashcard Proofreader (`?type=review`):** Sticky-header inline table (`Checkbox | Front | Back | Hint | Review stage | Status`) with bulk tag/delete, **CSV/TSV paste import**, and **unsaved-changes/autosave guard** so 50 edits survive reload or `401` refresh.
- **Achievements Award Console (`?sheet=award-badge`):** Class/section filter, multi-student roster with `"Select All Present"`, **already-awarded duplicate/skip indicator** (idempotent batch award), badge icon picker, `"Award to 18 Students"` CTA, and reversible post-award summary toast.

---

## 4. Safety, Anti-Cheat & Schema Contract

1. **Atomic Server-Graded Quizzes (Zero Score Tampering):** Remove client-trusted `final_score` and 2-calls/question spam (`submitQuestionUsed`/`submitCorrectAnswer`). Pre-attempt payloads **strip `correctChoice` and `explanation`**. Client sends `submitAttempt(quizId, answers[])` once (idempotent key); server grades atomically, enforces `excludeFromLeaderboard: true` for non-`Student` roles, and **never fabricates `selectedChoice: 'a'` or `durationSeconds: 12` on timeout** (timeouts submit unanswered items as `null`).
2. **Strict Under-18 Child Safety & Grown-up Check (Parental Gate):**
   - **Zero consumer Gemini API** and **zero camera biometrics** across quizzes, stories, flashcards, badges, and kids photos.
   - **Grown-up check** (simple adult math/PIN prompt) required before **`Switch to parent view`**, **`Leave Kids mode`**, or **any** external URL launch.
   - **Fail-closed under-10 safety default:** New content items default to `kidFriendly = false` (`"Share with younger kids (under 10)"` unchecked until explicitly reviewed).
   - **Strict `https://` allowlist** before calling `launchUrl` (reject `javascript:`, `http://`, unknown schemes).
   - **Remove fake snackbars:** Replace fake `"Aya Family Video Room invitation sent"` and `"Opening ..."` snackbars with real backend calls or honest disabled states.
3. **Missing Schema Flag (`conversations_*`):** `conversations_*` tables are **absent from `stacks/db/mysql/migrations/00_baseline_structure.sql`**. Gate Word Games behind a feature flag / designed empty state until a reviewed migration lands; enforce **same-school contact allowlist** and **no self-approval of `wordCaught`**.
4. **Zero Cross-Tenant Fallback IDs:** Ban `schoolId ?? 1`, fabricated `chapterId`/`subjectId` (`1`/`3`), and unguarded `.first` / `.first.$1` calls. Abort cleanly with a designed empty state when pickers are empty.
5. **Retired / Dead Legacy Classes:** Permanently retire the 4 GIF modules (`ManageContentGif*`, `CreateEditViewManageContentGif*`), the 2 manifest-omitted dead `ClubActivity` clones (`VideoLectureQuizGroupsActivity`, `VideoQuizMainActivity`), and the broken `ReviewSubjectFavoritesActivity` (inflates `activity_settings`). Replace deprecated `YouTubeAndroidPlayerApi` with a privacy-safe video player.
6. **Delete Confirmation & Undo:** Every content delete (Library, Quizzes, Videos, Flashcards, Word Games) requires a confirmation dialog or reversible snackbar `Undo`.

---

## 5. Concrete Delta vs. Current `stacks/flutter/`

*Package feasibility notes (`pubspec.yaml`):* No WebView, YouTube, HLS, or TTS packages are currently installed. Plan `youtube_player_iframe` (or Web `HtmlElementView` + YouTube IFrame `postMessage` `enablejsapi=1`) for pause/seek sync, `webview_flutter` + `video_player` for mobile HLS, and `flutter_tts` / Web `SpeechSynthesis` adapter for `B4-4`. Note that `LearningHubView`'s existing extra chips (`Assignments`, `Sessions`, `Plans & Badges` at `L119–128`) route to **Bucket 2** views when splitting `LearningHubView`.

| File | Current Issue / Gap | Required Change After Approval |
|---|---|---|
| `lib/features/learning/learning_hub_view.dart` | Monolithic 8-chip view (`L115–138`, includes Bucket 2 chips `Assignments`, `Sessions`, `Plans & Badges`); `launchUrl(externalApplication)` lacks Grown-up check & `https://` allowlist (`L657–670, 1880–1891`); defaults new items to **`kidFriendly = true`** (`L1905`); `_openLibraryCmsSheet` hardcodes `subjectId: model.availableSubjects.first.$1` (`L1999`); unconfirmed 1-click deletes (`L811/813, 980, 1141, 1560`) & missing Edit on **Quizzes (`L978–985`), Videos (`L1139–1149`), Flashcards (`L1558–1564`)** *(Library already has Edit at `L797–808`)*; `_buildFlashcardsSection` (`L1416–1576`) forces clicking Next 49x; `FittedBox(fit: BoxFit.scaleDown)` on badges (`L1087, 1254, 1265, 1295, 1364`). | Split into 3 URL-synced routes (`/learn`, `/library`, `/manage-content`) + move Bucket 2 chips; enforce Grown-up check + `https://` allowlist; fail-closed `kidFriendly = false`; guard empty subjects; add Edit (Quizzes/Videos/Flashcards) + confirm/Undo delete; bulk Flashcard Proofreader table; replace `FittedBox` with `Wrap` + tabular badges. |
| `lib/features/learning/learning_hub_view_model.dart` | Single boolean `canWriteAcademic` (`L120–121`); fabricates `chapterId`/`subjectId` `1`/`3` when empty (`L203–216, 232–235`). | Split into granular positive capabilities (`is_public=1` **`Main` only**, `canManageSchoolContent`, `canManageOwnContent`, `canUploadVideos` default `false`, `canAwardBadges`); fail closed on empty chapters/subjects. |
| `lib/features/learning/timed_quiz_arena_sheet.dart` | **Timeout with 0 answers silently fabricates `selectedChoice: 'a'` and `durationSeconds: 12`** (`L107–114, 119`); unguarded `availableChapters.first` (`L545`); drops 3-heart life HUD & haptics; `Submit Quiz` sits beside `Next` on Q1; `FittedBox(fit: BoxFit.scaleDown)` (`L159, 298`). | Submit unanswered items as `null` to atomic server-graded `submitAttempt`; guard empty chapters; restore 3-heart HUD + Practice Mode + `A–D` keys + haptics; show `Submit Quiz` only on final question; **replace `FittedBox` (`L159, 298`) with `Wrap` + tabular badges**. |
| `lib/features/learning/video_pop_quiz_player_sheet.dart` | Simulated `Timer.periodic` playback; bare `Slider` with zero stop markers; raw `Pause @ sec` integer input (`L605, 743–747`); hardcoded `'M7lc1UVf-VE'` (`L602`); no `-15s` rewind; trapped in `maxDialogWidth: 740`; `launchUrl` lacks Grown-up check/`https://` (`L229–236`); unguarded `availableChapters.first` (`L621`); `FittedBox` (`L266, 426, 513, 527`). | Real privacy-safe player in Video Pop-Quiz Studio; draggable quiz stops + `mm:ss` / `±1s` stepping; `-15s/+15s` controls; remove hardcoded video ID; add Grown-up check + `https://` allowlist; guard empty chapters; **replace `FittedBox` (`L266, 426, 513, 527`) with `Wrap` + tabular badges**. |
| `lib/features/kids/junior_kids_home_view.dart` | `Friends` tile unconditional (missing `chatActive > 0`, `L74–85`); `Switch`/`Exit` lack Grown-up check (`L622–655`); fake `"Aya Family Video Room invitation sent"` (`L485–500`) & `"Opening ..."` (`L308–313`) snackbars; `schoolId ?? 1` (`L329, 570`); banned `FittedBox(fit: BoxFit.fill)` (`L243`). | Keep `Mom`/`Dad` 1-tap calls while gating peer/teacher chat behind `chatActive > 0`; add Grown-up check to `Switch to parent view`/`Leave Kids mode`/external links; remove fake snackbars; remove `schoolId ?? 1`; replace `FittedBox(fit: BoxFit.fill)` with `56px` responsive card layout. |
| `packages/aya_ui/lib/src/app_flip_card_3d.dart` | Class `AppFlipCard3D` falsely claims `"via tap, Space, or Enter"` (`L41`) & `"Tap or press Space to reveal"` (`L247–248`) with **zero** keyboard handlers or swipe gestures; `flipDuration: 240ms`. | Wire `Space` flip + `←/→` nav + `S`/`G` + swipe `Still Learning`/`Got It` (strictly guarded against focused `EditableText` and rail `1–5`); tighten flip duration to `150ms ease-out`. |

---

## 6. Ranked 200% Product Upgrades & Moonshots (Bucket 4 -> Logged in `IDEAS_LEDGER.md`)

| ID | Upgrade | Effort | Impact | Summary |
|---|---|---|---|---|
| `B4-1` | **Spaced-Review Flashcards** | `S` | Pitch-Winner | 5-stage review schedule, swipe `Still Learning`/`Got It`, `Space` + `←/→` + `S`/`G` shortcuts (`150ms` flip). |
| `B4-2` | **Interactive Video Pop-Quiz Timeline Studio** | `M` | Pitch-Winner | Draggable quiz stops directly on scrubber + `mm:ss` stepping + 2-pane/3-pane studio. |
| `B4-3` | **Daily Streak & Kind Class Leaderboard** | `S` | Pitch-Winner | Effort streak + 1 free freeze/week + Top 3 podium + no public bottom ranks + `"Keep my score private"` toggle. |
| `B4-4` | **Kid-Safe Illustrated Storybook & On-Device Audio Reader** | `M` | Pitch-Winner | `#FAF9F6` cream spread, offline vector art, OS-native TTS (`flutter_tts` / Web `SpeechSynthesis`, zero cloud AI). |
| `B4-5` | **Quiz "Zero-Panic" Focus Arena** | `S` | High | `A–D` keys, Practice Mode (no timer), 3-heart HUD, and `"Practice missed questions"`. |
| `B4-6` | **One-Tap Content-to-Class Linker + Cleanup** | `S` | High | Assign library items to classes in 1 tap; retires 4 GIF classes + 2 dead stubs + `activity_settings` clone. |
| `B4-M1` | **Moonshot: Deterministic "5-Minute Daily Quest"** | `L` | Pitch-Winner | 3 due flashcards + 2 weak-chapter quiz Qs + 1 short video clip, deterministic with zero AI. |
| `B4-M2` | **Moonshot: Offline Classroom "Quiz Live!" Host Mode** | `L` | Pitch-Winner | Teacher projects QR/PIN for live team rounds over local/low-bandwidth sync (zero AI/biometrics). |

*Recommended top 2 to build first:* **`B4-1` (Spaced-Review Flashcards)** and **`B4-2` (Interactive Video Pop-Quiz Timeline Studio)** — added to `IDEAS_LEDGER.md` under **Proposed (Pending User Pick)**.
