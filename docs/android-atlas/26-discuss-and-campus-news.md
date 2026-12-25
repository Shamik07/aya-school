# Domain 26: Discuss Forums, Polls & Campus News

Covers categorized campus discussion forums with 5-option polls and teacher-answer threads, flagged-post moderation (`ReviewDiscuss`), school/public Campus Buzz news feeds, multi-page student article authoring, faculty editorial review, and article discussion rooms.

---

## Domain Inventory & Capture Summary

| Screen ID | Artifact | Type | FQCN | Capture Status & Screenshot |
|---|---|---|---|---|
| `26.1` | `DiscussCategoryFragment` | Fragment (`SocialActivity` Tab 5) | `in.thinktek.aayaa.ui.fragment.social.discuss.DiscussCategoryFragment` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/discuss-category.png` |
| `26.2` | `DiscussFragment` | Fragment (Club/Event/School Tab) | `in.thinktek.aayaa.ui.fragment.social.discuss.DiscussFragment` | `captured` — `25-social-clubs-and-events/event-discuss.png` & `28-guest-school-microsites/school-tab-16-discussions.png` |
| `26.3` | `DiscussListActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.social.discuss.DiscussListActivity` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/discuss-list.png` |
| `26.4` | `DiscussMyActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.social.discuss.DiscussMyActivity` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/discuss-my.png` |
| `26.5` | `DiscussFavActivity` | Activity (`0` Java refs) | `in.thinktek.aayaa.ui.activity.list.social.discuss.DiscussFavActivity` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/discuss-fav.png` |
| `26.6` | `CreateEditViewDiscussActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.social.CreateEditViewDiscussActivity` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/create-edit-discuss.png` |
| `26.7` | `DiscussCommentsChatActivity` | Chat Activity | `in.thinktek.aayaa.ui.activity.chat.DiscussCommentsChatActivity` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/discuss-comments-chat.png` |
| `26.8` | `ReviewDiscuss` | Activity (10 Tabs) | `in.thinktek.aayaa.ui.activity.viewpager.ReviewDiscuss` | `captured` (host shell for `review-discuss.png`) |
| `26.9` | `ReviewDiscussFragment` | Fragment (10 Tabs) | `in.thinktek.aayaa.ui.fragment.social.discuss.ReviewDiscussFragment` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/review-discuss.png` |
| `26.10` | `NewsSchoolNewsViewFragment` | Fragment (`SocialActivity` Tab 0 & `SchoolActivity` Tab 8) | `in.thinktek.aayaa.ui.fragment.social.NewsSchoolNewsViewFragment` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/news-school-view.png` |
| `26.11` | `NewsCampusBuzzViewFragment` | Fragment (`Guest` `MainActivity` Tab 4) | `in.thinktek.aayaa.ui.fragment.social.NewsCampusBuzzViewFragment` | `runtime_crash_layout_cast` (`Guest` `MainActivity` Tab 4 crashes during `RecyclerView` measure with `ClassCastException: LinearLayout$LayoutParams cannot be cast to RelativeLayout$LayoutParams`) |
| `26.12` | `NewsReadActivity` | Activity | `in.thinktek.aayaa.ui.activity.NewsReadActivity` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/news-read.png` |
| `26.13` | `NewsPagesListActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.social.NewsPagesListActivity` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/news-pages-list.png` |
| `26.14` | `NewsYourArticlesActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.social.NewsYourArticlesActivity` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/news-your-articles.png` |
| `26.15` | `NewsReviewArticlesActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.social.NewsReviewArticlesActivity` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/news-review-articles.png` |
| `26.16` | `NewsFavArticlesActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.social.NewsFavArticlesActivity` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/news-fav-articles.png` |
| `26.17` | `CreateEditViewNewsActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.social.news.CreateEditViewNewsActivity` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/create-edit-news.png` |
| `26.18` | `CreateEditViewNewsPageActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.social.news.CreateEditViewNewsPageActivity` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/create-edit-news-page.png` |
| `26.19` | `NewsChatActivity` | Chat Activity | `in.thinktek.aayaa.ui.activity.chat.NewsChatActivity` | `captured` — `marketing/screenshots/android-atlas/26-discuss-and-campus-news/news-chat.png` |

---

## Global Role Permissions Matrix (Domain 26)

`SocialActivity` hosts `NewsSchoolNewsViewFragment` (Tab 0) and `DiscussCategoryFragment` (Tab 5 for non-admin school roles). `SchoolAdmin` accesses `ReviewDiscuss` via `R.id.review_flagged_discuss`. `Student` drawer `R.id.news` opens `NewsYourArticlesActivity`; `DiscussMyActivity` opens via `R.id.discuss` for `Student`, `TeacherTypeA/B`, `GuardianTypeA/B`, `StaffTypeA/B/C/D`, `Principal`, and `ExStudent`.

| Role / Sub-Tier | `DiscussCategory` / `DiscussList` / `CreateEditViewDiscuss` | `DiscussMyActivity` & `DiscussCommentsChatActivity` | `ReviewDiscuss` (`ReviewDiscussFragment`) | `NewsSchoolNewsViewFragment` & `NewsReadActivity` | `NewsYourArticles` / `CreateEditViewNews*` | `NewsReviewArticlesActivity` |
|---|---|---|---|---|---|---|
| `JuniorKids` | — | — | — | — | — | — |
| `Student` | View / Create / Poll Vote | View / Comment | — | View / Like / Fav | Create / Submit (`R.id.news`) | Peer Review (if `STUDENT_CAN_REVIEW_NEWS=1`) |
| `TeacherTypeA/B` | View / Create / Teacher Answer | View / Teacher Answer | — | View / Like / Fav | View (via News FAB) | Review / Publish / Flag |
| `GuardianTypeA/B` | View / Create / Poll Vote | View / Comment | — | View / Like / Fav | — | — |
| `GuardianTypeC` (unwired) | — | — | — | — | — | — |
| `StaffTypeA/B/C/D` | View / Create / Poll Vote | View / Comment | — | View / Like / Fav | — | — |
| `Principal` | View / Create / Poll Vote | View / Comment | — | View / Like / Fav | — | Review / Publish |
| `SchoolAdmin` | Via School Microsite Tab 16 | — | Full (10 Categories) | View (`SocialActivity` Tab 0) | — | Review / Publish |
| `Trustee` | View / Create / Poll Vote | — | — | View / Like / Fav | — | — |
| `ExStudent` | Microsite Tab 16 (`ExStudent` Drawer `R.id.discuss`) | View / Comment | — | View (`MainActivity` Tab 0) | — | — |
| `Guest` | Microsite Tab 16 | — | — | Microsite Tab 8 (`CampusBuzz` Tab 4 crashes) | — | — |
| `Main` | — | — | — | — | — | — |

---

## Screen Specifications

### `26.1` `DiscussCategoryFragment`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.social.discuss.DiscussCategoryFragment`
- **Screenshot:** `marketing/screenshots/android-atlas/26-discuss-and-campus-news/discuss-category.png` (`captured`)
- **Purpose & Navigation Path:** Entry directory for school discussion channels (`Students`, `Subjects`, `Teachers`, `Staff`, `Employees`, `Alumni`, `Guardians`, `School`, `Events`, `Clubs`) in `SocialActivity` Tab 5. Tapping a category launches `DiscussListActivity` with `type`, `select_id`, `can_create`.
- **UI Anatomy:** `fragment_template_1` (`RecyclerView #recycler_view`, search menu `menu_just_search_white`).
- **Legacy API Contract & MySQL Tables:** `POST /api/discuss/listOfCategoriesDiscuss` -> `DiscussCategoryMainObjectModel` (`categories`). Tables: `discuss`, `discuss_students`, `discuss_teachers`, `discuss_staff`, `discuss_subjects`, `discuss_club`, `discuss_events`.
- **Material 3 UX Modernization Notes:** Replace nested category drilldown with an M3 `FilterChip` bar at the top of a unified Discussions feed.

### `26.2` `DiscussFragment`, `26.3` `DiscussListActivity`, `26.4` `DiscussMyActivity`, `26.5` `DiscussFavActivity`
- **Class FQCNs:** `DiscussFragment`, `DiscussListActivity`, `DiscussMyActivity`, `DiscussFavActivity` (`0` incoming Java refs — orphaned favorites view, renders cleanly when launched).
- **Screenshots:** `discuss-list.png`, `discuss-my.png`, `discuss-fav.png` (`captured`).
- **UI Anatomy:** `activity_base_1_list` / `fragment_template_2` (`RecyclerView`, `#fab_button_1` -> `CreateEditViewDiscussActivity`, search menu). Each card renders author avatar/initials, timestamp, message body, optional 5-option poll (`CheckBox` 1..5 + `"Show Results"` accordion), `"Teacher's answer"` accordion, like/favorite/comment footer, and delete/flag icons.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/discuss/listOfDiscuss` (`type`, `select_id`)
  - `POST /api/discuss/listOfMyDiscuss`
  - `POST /api/discuss/listOfFavDiscuss`
  - Response (`DiscussObjectModel`): `discuss` (`List<DiscussModel>` keys `0..9`, `a..z`, `A..Q`).
  - MySQL Tables: `discuss`, `discuss_polls`, `discuss_user_votes`, `discuss_user_messages`, `discuss_users`.
- **Material 3 UX Modernization Notes:** In `discuss-list.png`, the right-side timestamp (`2026-12-18 09:00:00`) wraps awkwardly across 3 narrow lines next to the trash icon, and polls use 5 checkboxes (`CheckBox`) instead of single-choice `RadioButton`s. Switch to relative timestamps (`2h ago`) and `RadioGroup` / M3 poll bars.

### `26.6` `CreateEditViewDiscussActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.social.CreateEditViewDiscussActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/26-discuss-and-campus-news/create-edit-discuss.png` (`captured`)
- **UI Anatomy:** `activity_create_edit_view_discuss` (`menu_template`, `AlertDialog`).
  - Form Fields: `#check_box_has_image`, `#check_box_has_message`, `#edit_text_message`, `#check_box_has_poll`, `#edit_text_end_date` (`date`), `#edit_text_end_time` (`time`), `#spinner_number_of_options` (2–5 options), `#edit_text_poll_option_1..5`, `#fab_send`.
- **Legacy API Contract & MySQL Tables:** `POST /api/discuss/createDiscuss` (`select_id`, `discuss_type`, `has_message`, `message`, `has_image`, `image_link`, `has_poll`, `number_of_option`, `poll_expiry_date`, `poll_one..five_title`, `teacher_answer_room`, `answer_room`) -> `ResponseObjectModel`. Tables: `discuss`, `discuss_polls`.
- **Material 3 UX Modernization Notes:** Use dynamic `+ Add Poll Option` chips instead of 5 static inputs toggled by a spinner.

### `26.7` `DiscussCommentsChatActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.chat.DiscussCommentsChatActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/26-discuss-and-campus-news/discuss-comments-chat.png` (`captured`)
- **Purpose & Navigation Path:** Dual-mode discussion comment stream (`is_teacher_answer=0` peer comments vs `is_teacher_answer=1` verified teacher answer thread).
- **UI Anatomy:** `activity_discuss_comments_chat` (`#edit_text_message` header prompt, `#messagesList`, `#fab_mute`, `#btn_attach`, `#btn_gif`, `#btn_emoji`, `#message`, `#btn_send`).
- **Legacy API Contract & MySQL Tables:** `POST /api/discuss/chatMessageDiscuss`, `POST /api/discuss/iAmInThisDiscussion`, `POST /api/discuss/muteCommentsDiscuss`, `POST /api/chat/iAmInThisChat`, `POST /api/chat/muteChat`, `POST /api/gif/listOfGifs`. Tables: `discuss_user_messages`, `discuss_users`.
- **Material 3 UX Modernization Notes:** Support nested/threaded replies and highlight verified Teacher Answers with an M3 badge inside the same detail sheet.

### `26.8` `ReviewDiscuss` & `26.9` `ReviewDiscussFragment`
- **Class FQCNs:** `ReviewDiscuss` (`activity_base_1`, `ViewPagerReviewDiscussAdapter`), `ReviewDiscussFragment`.
- **Screenshot:** `marketing/screenshots/android-atlas/26-discuss-and-campus-news/review-discuss.png` (`captured`)
- **Purpose & Navigation Path:** 10-tab moderation queue (`Student`, `Subject`, `Teacher`, `Staff`, `Employees`, `Ex Student`, `Guardians`, `Guest School`, `Event`, `Club`) for `SchoolAdmin` (`R.id.review_flagged_discuss`).
- **Legacy API Contract & MySQL Tables:** `POST /api/discuss/listOfFlaggedDiscuss` (`type`) -> `DiscussObjectModel`. Tables: `discuss`, `discuss_*`.
- **Material 3 UX Modernization Notes:** Replace 10 tabs with a single Moderation Queue sorted by `flagCount` and a category filter chip.

### `26.10` `NewsSchoolNewsViewFragment` & `26.11` `NewsCampusBuzzViewFragment`
- **Class FQCNs:** `NewsSchoolNewsViewFragment`, `NewsCampusBuzzViewFragment`.
- **Screenshots:** `news-school-view.png` (`captured`); `NewsCampusBuzzViewFragment` -> `runtime_crash_layout_cast` on `Guest` `MainActivity` Tab 4 (`ClassCastException: LinearLayout$LayoutParams cannot be cast to RelativeLayout$LayoutParams` in `RecyclerView` measure).
- **UI Anatomy:** `fragment_template_7` (`NewsSchoolNewsViewFragment` has 3 corner FABs: `#fab_fav`, `#fab_my`, `#fab_review`) / `fragment_template_2` (`NewsCampusBuzzViewFragment`). Card shows headline banner, hero image, author avatar, class/division, timestamp, and like/comment/favorite counts.
- **Legacy API Contract & MySQL Tables:** `POST /api/news/listOfNewsArticles` (`type`, `user_lat`, `user_long`, `guest_school_id`) -> `NewsViewObjectModel` (`news_articles: List<NewsViewModel>` keys `1..21`, `a..j`). Tables: `news`, `news_published`, `news_likes`, `news_favorites`.
- **Material 3 UX Modernization Notes:** In `news-school-view.png`, `#fab_fav` and `#fab_review` sit directly over the author avatar and footer on the bottom card. Move `My Articles`, `Favorites`, and `Review` to top-bar filter chips or segmented tabs.

### `26.12` `NewsReadActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.NewsReadActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/26-discuss-and-campus-news/news-read.png` (`captured`)
- **Purpose & Navigation Path:** Multi-page magazine-style article reader launched when tapping any article card.
- **UI Anatomy:** `activity_news_read` (paged article body/gallery + 6 FABs: `#fab_start`, `#fab_like`, `#fab_comment` -> `NewsChatActivity`, `#fab_end`, `#fab_back`, `#fab_gallery`).
- **Legacy API Contract & MySQL Tables:** `POST /api/news/getIndividualNewsArticle` (`news_published_id`) -> `NewsPagesListObjectModel`; `POST /api/news/likeNewsArticle`. Tables: `news_published`, `news_pages`, `news_likes`, `news_image_gallery`.
- **Material 3 UX Modernization Notes:** Replace 6 floating circular FABs around the article reader with a clean reading bottom bar (`Like`, `Comments`, `Gallery`, `Page 1/N`).

### `26.13` `NewsPagesListActivity`, `26.14` `NewsYourArticlesActivity`, `26.15` `NewsReviewArticlesActivity`, `26.16` `NewsFavArticlesActivity`
- **Class FQCNs:** `NewsPagesListActivity`, `NewsYourArticlesActivity`, `NewsReviewArticlesActivity`, `NewsFavArticlesActivity`.
- **Screenshots:** `news-pages-list.png`, `news-your-articles.png`, `news-review-articles.png`, `news-fav-articles.png` (`captured`).
- **UI Anatomy:** All share `activity_base_1_list` (`RecyclerView`, `#fab_button_1`, `menu_just_search_white`).
- **Legacy API Contract & MySQL Tables:** `POST /api/news/listOfNewsPages`, `POST /api/news/listOfMyNewsArticles`, `POST /api/news/listOfReviewNewsArticles`, `POST /api/news/listOfFavNewsArticles`. Tables: `news`, `news_pages`, `news_published`, `news_favorites`, `news_authorisers*`.
- **Material 3 UX Modernization Notes:** Consolidate into one `ArticlesScreen` with scope tabs (`Feed`, `My Drafts`, `Review Queue`, `Saved`).

### `26.17` `CreateEditViewNewsActivity` & `26.18` `CreateEditViewNewsPageActivity`
- **Class FQCNs:** `CreateEditViewNewsActivity`, `CreateEditViewNewsPageActivity`.
- **Screenshots:** `create-edit-news.png`, `create-edit-news-page.png` (`captured`).
- **UI Anatomy:**
  - `CreateEditViewNewsActivity` (`activity_create_edit_news`): `#edit_text_headline`, `#edit_text_reason`, `#button_submit`, `#button_resubmit`, `#button_approved`, `#check_box_delete`, `#fab_pages` -> `NewsPagesListActivity`, `#fab_edit`, `#fab_send`.
  - `CreateEditViewNewsPageActivity` (`activity_create_edit_view_news_page`): `#check_box_has_image`, `#check_box_has_text`, `#edit_text_description`, `#check_box_flag`, `#edit_text_flag`, `#button_flag`, `#check_box_delete`, `#fab_edit`, `#fab_send`.
- **Legacy API Contract & MySQL Tables:** `POST /api/news/createUpdateNewsArticle`, `POST /api/news/submitNewsArticle`, `POST /api/news/reviewNewsArticle`, `POST /api/news/createUpdateNewsPage`, `POST /api/news/flagNewsPage`. Tables: `news`, `news_pages`, `news_published`.
- **Material 3 UX Modernization Notes:** Replace separate article-header + page-list + page-editor Activities with a rich multi-block Markdown/Rich-Text composer with inline image blocks and a clean editorial review bar.

### `26.19` `NewsChatActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.chat.NewsChatActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/26-discuss-and-campus-news/news-chat.png` (`captured`)
- **UI Anatomy:** `activity_news_chat` (article header, collapsible `#linear_layout_pinned`, `#messagesList`, `#fab_mute`, `#btn_attach`, `#btn_gif`, `#btn_emoji`, `#message`, `#btn_send`).
- **Legacy API Contract & MySQL Tables:** `POST /api/news/chatMessageNewsArticle`, `POST /api/news/iAmInThisNewsArticle`, `POST /api/news/muteCommentNewsArticle`, `POST /api/chat/muteChat`, `POST /api/gif/listOfGifs`. Tables: `news_comment_message`, `news_comments_users`.
- **Material 3 UX Modernization Notes:** Dock article comments in a modal bottom sheet inside `NewsReadActivity` instead of opening a full-screen Firebase chat Activity.
