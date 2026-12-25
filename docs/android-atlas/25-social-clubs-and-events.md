# Domain 25: Social, Clubs & Events

Covers school social clubs (`ClubsFragment`, `ClubActivity` 6-tab workspace, gallery, members, club events, club chat), campus & public events (`EventsFragment`, `EventActivity` 5-tab workspace, itineraries, RSVPs, attendees), and the permanently retired `ContributeActivity`.

---

## Domain Inventory & Capture Summary

| Screen ID | Artifact | Type | FQCN | Capture Status & Screenshot |
|---|---|---|---|---|
| `25.1` | `SocialActivity` | Activity (3–6 Tabs) | `in.thinktek.aayaa.ui.activity.viewpager.SocialActivity` | `captured` (host shell across `social-*.png`, `chat-list.png`, `contact-directory.png`, `discuss-category.png`, `news-school-view.png`) |
| `25.2` | `ClubsFragment` | Fragment (`SocialActivity`) | `in.thinktek.aayaa.ui.fragment.social.ClubsFragment` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/social-clubs.png` |
| `25.3` | `ClubActivity` | Activity (6 Tabs) | `in.thinktek.aayaa.ui.activity.viewpager.ClubActivity` | `captured` (host shell across `club-*.png`) |
| `25.4` | `ClubAboutFragment` | Fragment (`ClubActivity` Tab 0) | `in.thinktek.aayaa.ui.fragment.social.club.ClubAboutFragment` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/club-about.png` |
| `25.5` | `ClubImagesFragment` | Fragment (`ClubActivity` Tab 1) | `in.thinktek.aayaa.ui.fragment.social.club.ClubImagesFragment` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/club-images.png` |
| `25.6` | `ClubMembersFragment` | Fragment (`ClubActivity` Tab 2) | `in.thinktek.aayaa.ui.fragment.social.club.ClubMembersFragment` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/club-members.png` |
| `25.7` | `ClubEventsFragment` | Fragment (`ClubActivity` Tab 3) | `in.thinktek.aayaa.ui.fragment.social.club.ClubEventsFragment` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/club-events.png` |
| `25.8` | `ClubChatFragment` | Fragment (`ClubActivity` Tab 4) | `in.thinktek.aayaa.ui.fragment.social.club.ClubChatFragment` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/club-chat-tab.png` |
| `25.9` | `CreateEditViewClubActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.social.club.CreateEditViewClubActivity` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/create-edit-club.png` |
| `25.10` | `CreateEditViewClubImageActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.social.club.CreateEditViewClubImageActivity` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/create-edit-club-image.png` |
| `25.11` | `ClubChatActivity` | Chat Activity | `in.thinktek.aayaa.ui.activity.chat.ClubChatActivity` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/club-chat.png` |
| `25.12` | `EventsFragment` | Fragment (`SocialActivity` / `MainActivity`) | `in.thinktek.aayaa.ui.fragment.social.EventsFragment` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/social-events.png` |
| `25.13` | `EventActivity` | Activity (5 Tabs) | `in.thinktek.aayaa.ui.activity.viewpager.EventActivity` | `captured` (Tabs 3 & 4 rendered; Tabs 0–2 trigger `EventItinerariesSubItem:194` `Resources$NotFoundException: String resource ID #0x1` when ViewPager preloads Tab 1) |
| `25.14` | `EventAboutFragment` | Fragment (`EventActivity` Tab 0) | `in.thinktek.aayaa.ui.fragment.social.event.EventAboutFragment` | `runtime_crash_res_id` (ViewPager preloads Tab 1 `EventItinerariesFragment` which hits `EventItinerariesSubItem:194` `TextView.setText(int)`) |
| `25.15` | `EventItinerariesFragment` | Fragment (`EventActivity` Tab 1) | `in.thinktek.aayaa.ui.fragment.social.event.EventItinerariesFragment` | `runtime_crash_res_id` (`EventItinerariesSubItem.bindViewHolder:194` passes integer `getIterator()` to `TextView.setText(int)` -> `Resources$NotFoundException`) |
| `25.16` | `EventImagesFragment` | Fragment (`EventActivity` Tab 2) | `in.thinktek.aayaa.ui.fragment.social.event.EventImagesFragment` | `runtime_crash_res_id` (ViewPager preloads adjacent Tab 1 `EventItinerariesFragment`) |
| `25.17` | `EventAttendeesFragment` | Fragment (`EventActivity` Tab 3) | `in.thinktek.aayaa.ui.fragment.social.event.EventAttendeesFragment` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/event-attendees.png` |
| `25.18` | `CreateEditViewEventActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.social.event.CreateEditViewEventActivity` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/create-edit-event.png` |
| `25.19` | `CreateEditViewEventImageActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.social.event.CreateEditViewEventImageActivity` | `requires_extras` (`setViews:1193` checks `!imageLink.equalsIgnoreCase("")` without null guard and reads `created_by_user_sub_account_type` even in `create` mode) |
| `25.20` | `CreateEditViewEventItineraryActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.social.event.CreateEditViewEventItineraryActivity` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/create-edit-event-itinerary.png` |
| `25.21` | `EventChatActivity` | Chat Activity (`0` Java refs) | `in.thinktek.aayaa.ui.activity.chat.EventChatActivity` | `captured` — `marketing/screenshots/android-atlas/25-social-clubs-and-events/event-chat.png` |
| `25.22` | `ContributeActivity` | Retired Activity | `in.thinktek.aayaa.ui.activity.ContributeActivity` | `retired_excluded` (per `ANDROID_100_PARITY_CHECKLIST.md` & `SPEC.md` §2.1) |

*(Note: `ClubActivity` Tab 5 `club-discuss.png` and `EventActivity` Tab 4 `event-discuss.png` host `DiscussFragment`, documented in Domain 26.)*

---

## Global Role Permissions Matrix (Domain 25)

`SocialActivity` (`ViewPagerSocialAdapter`) renders **6 tabs** (`News`, `Chat`, `Contacts`, `Events`, `Clubs`, `Discuss`) for `Student`, `TeacherTypeA/B`, `GuardianTypeA/B`, `StaffTypeA/B/C/D`, `Principal`, and `Trustee`, and **3 tabs** (`News`, `Events`, `Clubs`) for `SchoolAdmin` (via `R.id.manage_social`). `ExStudent` and `Guest` receive `EventsFragment` directly on `MainActivity` (`Tab 1` and `Tab 5`, respectively), while `ExStudent` / `Guest` switch branches in `ViewPagerSocialAdapter` return empty `null`. `ContributeActivity` is retired across all roles.

| Role / Sub-Tier | `SocialActivity` (`Events` & `Clubs`) | `ClubActivity` (6 Tabs) & `ClubChatActivity` | `CreateEditViewClub*` | `EventActivity` (5 Tabs) & `EventChatActivity` | `CreateEditViewEvent*` | `ContributeActivity` |
|---|---|---|---|---|---|---|
| `JuniorKids` | — | — | — | — | — | `retired_excluded` |
| `Student` | View (6 Tabs) | View / Join / Chat / Discuss | Create / Edit (`is_admin`) | View / RSVP / Discuss | — | `retired_excluded` |
| `TeacherTypeA/B` | View (6 Tabs) | View / Admin / Chat / Discuss | Create / Edit (`is_admin`) | View / RSVP / Coordinate | Create / Edit / Notify | `retired_excluded` |
| `GuardianTypeA/B` | View (6 Tabs) | View / Join / Chat / Discuss | — | View / RSVP / Discuss | — | `retired_excluded` |
| `GuardianTypeC` (unwired) | — | — | — | — | — | — |
| `StaffTypeA/B/C/D` | View (6 Tabs) | View / Admin / Chat / Discuss | Create / Edit (`is_admin`) | View / RSVP / Coordinate | Create / Edit | `retired_excluded` |
| `Principal` | View (6 Tabs) | View / Admin / Chat | Create / Edit / Delete | View / Coordinate | Create / Edit / Notify | `retired_excluded` |
| `SchoolAdmin` | Manage (3 Tabs: `News`, `Events`, `Clubs`) | Full Admin (6 Tabs) | Create / Edit / Delete | Full Admin (5 Tabs) | Create / Edit / Delete / Notify | `retired_excluded` |
| `Trustee` | View (6 Tabs) | View | — | View | — | `retired_excluded` |
| `ExStudent` | `EventsFragment` (`MainActivity` Tab 1) | — | — | View / RSVP | — | `retired_excluded` |
| `Guest` | `EventsFragment` (`MainActivity` Tab 5) | — | — | View (public events) | — | `retired_excluded` |
| `Main` | — | — | — | — | — | `retired_excluded` |

---

## Screen Specifications

### `25.1` `SocialActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.SocialActivity`
- **Capture Status:** `captured` (host shell across `social-events.png`, `social-clubs.png`, `chat-list.png`, `contact-directory.png`, `discuss-category.png`, `news-school-view.png`)
- **Purpose & Navigation Path:** Central campus community hub (`R.id.social` / `R.id.manage_social`). Accepts `pager_position: Int`.
- **UI Anatomy:** `activity_base_1` (`TabLayout #tab_layout`, `ViewPager`, `NavigationView`, `menu_assign_frag`).
- **Legacy API Contract:** Host delegates API calls to child fragments.
- **Material 3 UX Modernization Notes:** Merge `Events`, `Clubs`, and `News` into an M3 BottomNavigation / NavigationRail campus community workspace rather than a 6-tab horizontal strip.

### `25.2` `ClubsFragment` & `25.3`–`25.8` `ClubActivity` (6 Tabs)
- **Class FQCNs:** `ClubsFragment`, `ClubActivity` (`activity_base_3`, `ViewPagerClubAdapter`), `ClubAboutFragment`, `ClubImagesFragment`, `ClubMembersFragment`, `ClubEventsFragment`, `ClubChatFragment`, `DiscussFragment("club", clubId)`.
- **Screenshots:** `social-clubs.png`, `club-about.png`, `club-images.png`, `club-members.png`, `club-events.png`, `club-chat-tab.png`, `club-discuss.png` (`captured`).
- **Purpose & Navigation Path:** `ClubsFragment` lists clubs grouped under `YOURS` / `OTHERS` with hero cover image, initials badge, unread badge, member count, and `#fab_button_1` -> `CreateEditViewClubActivity`. Tapping a club opens `ClubActivity` (`club_id`, `is_admin`, `club_model` JSON) with 6 tabs: `About`, `Images`, `Members`, `Events`, `Chat`, `Discuss`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/club/listOfClubs` -> `ClubMainObjectModel` (`clubs`)
  - `POST /api/club/deleteClub`, `POST /api/club/leaveMemberClub` (`ClubAboutFragment`)
  - `POST /api/club/listOfImagesClub` -> `ClubImagesObjectModel` (`club_images` keys `1..c`)
  - `POST /api/club/listOfMembersClub` -> `ClubMembersObjectModel` (`club_members` keys `1..f`)
  - `POST /api/events/listOfClubEvents` -> `EventUserObjectModel`
  - `POST /api/club/listOfChatsClub` -> `ClubChatsObjectModel` (`club_chats` keys `1..b`)
  - MySQL Tables: `club`, `club_admins`, `club_members`, `club_pending_members`, `club_images`, `club_events`, `club_chat_messages`, `discuss_club`.
- **Material 3 UX Modernization Notes:** In `social-clubs.png`, the `"No of Members"` right-column label wraps `"Member / s"` onto two lines and overlaps `#fab_button_1`. Replace with an icon+count pill (`28 members`).

### `25.9` `CreateEditViewClubActivity`, `25.10` `CreateEditViewClubImageActivity`, `25.11` `ClubChatActivity`
- **Class FQCNs:** `CreateEditViewClubActivity`, `CreateEditViewClubImageActivity`, `ClubChatActivity`.
- **Screenshots:** `create-edit-club.png`, `create-edit-club-image.png`, `club-chat.png` (`captured`).
- **UI Anatomy:**
  - `CreateEditViewClubActivity` (`activity_create_edit_view_club`): `#check_box_has_image`, `#check_box_has_title_image`, `#edit_text_title`, `#edit_text_abb`, `#edit_text_description`, `#check_box_delete`, `#fab_edit`, `#fab_send`.
  - `CreateEditViewClubImageActivity` (`activity_create_edit_view_club_image`): `#edit_text_title`, `#fab_delete`, `#fab_send`.
  - `ClubChatActivity` (`activity_club_chat`): `#image_button_steps`, `#image_button_people`, `#image_button_info`, `#button_leave`, `#messagesList`, `#fab_mute`, `#btn_attach`, `#btn_gif`, `#btn_emoji`, `#message`, `#btn_send`.
- **Legacy API Contract & MySQL Tables:** `POST /api/club/createUpdateClub`, `POST /api/club/getIndividualClub`, `POST /api/club/deleteClub`, `POST /api/club/addImageClub`, `POST /api/club/removeImageClub`, `POST /api/club/chatMessageClub`, `POST /api/club/iAmInThisClub`, `POST /api/club/muteCommentClub`. Tables: `club*`.
- **Material 3 UX Modernization Notes:** Remove redundant `ClubChatFragment` + `ClubChatActivity` split; embed chat directly in the `Chat` tab.

### `25.12` `EventsFragment` & `25.13`–`25.17` `EventActivity` (5 Tabs)
- **Class FQCNs:** `EventsFragment`, `EventActivity` (`activity_base_3`, `ViewPagerEventAdapter`), `EventAboutFragment`, `EventItinerariesFragment`, `EventImagesFragment`, `EventAttendeesFragment`, `DiscussFragment("event", eventId)`.
- **Screenshots:** `social-events.png`, `event-attendees.png`, `event-discuss.png` (`captured`); `EventAboutFragment` / `EventItinerariesFragment` / `EventImagesFragment` -> `runtime_crash_res_id` (ViewPager preloading Tab 1 triggers `EventItinerariesSubItem.java:194` `TextView.setText(getIterator())` -> `Resources$NotFoundException: String resource ID #0x1`).
- **UI Anatomy:** `EventsFragment` (`fragment_template_5`) renders two FABs (`#fab_button_1`, `#fab_button_2`) and event cards with `Event is LIVE!` banner, date range (`Fr:`/`To:`), and public flag. `EventActivity` (`event_user_model` JSON) exposes 5 tabs: `About`, `Itinerary`, `Images`, `Attendees`, `Discuss`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/events/listOfEvents` -> `EventUserObjectModel` (`events: List<EventUserModel>` keys `1..s`)
  - `POST /api/events/rsvpEvent`, `POST /api/events/cancelRsvpEvent` (`EventAboutFragment`)
  - `POST /api/events/listOfItineraryEvent` -> `EventItinerariesObjectModel` (`event_itineraries` keys `1..n`)
  - `POST /api/events/listOfImagesEvent` -> `EventImagesObjectModel` (`event_images` keys `1..c`)
  - `POST /api/events/listOfEventCoordinatorsAndAttendees` -> `EventAttendeesObjectModel` (`event_attendees` keys `1..e`)
  - MySQL Tables: `aya_events`, `event_itineraries`, `event_images`, `event_attendees`, `event_coordinators`, `event_prime_attendees`, `discuss_events`.
- **Material 3 UX Modernization Notes:** Fix `String.valueOf(getIterator())` in `EventItinerariesSubItem:194` and replace `Fr:`/`To:` raw timestamp lines in `social-events.png` with an M3 calendar badge (`Dec 21 · 09:00–17:00`).

### `25.18` `CreateEditViewEventActivity`, `25.19` `CreateEditViewEventImageActivity`, `25.20` `CreateEditViewEventItineraryActivity`, `25.21` `EventChatActivity`
- **Class FQCNs:** `CreateEditViewEventActivity`, `CreateEditViewEventImageActivity`, `CreateEditViewEventItineraryActivity`, `EventChatActivity` (`0` incoming Java refs).
- **Screenshots:** `create-edit-event.png`, `create-edit-event-itinerary.png`, `event-chat.png` (`captured`); `CreateEditViewEventImageActivity` -> `requires_extras` (`setViews:1193` + `cardViewCreatedBy` requires non-null `image_link` and creator extras).
- **UI Anatomy:**
  - `CreateEditViewEventActivity` (`activity_create_edit_view_event`): image checkbox, title, abb, location, short/full description, from/to dates, `#check_box_has_itinerary`, `#check_box_is_public`, `#check_box_has_entry_fee` + `#edit_text_entry_fee`, `#check_box_is_club` + `#button_select_club`, `#check_box_delete`, 4 FABs (`#fab_itinerary`, `#fab_notify`, `#fab_edit`, `#fab_send`).
  - `CreateEditViewEventItineraryActivity` (`activity_create_edit_view_event_itinerary`): image checkbox, title, description, start/end dates & times, entry fee checkbox & amount, delete checkbox, `#fab_notify`, `#fab_edit`, `#fab_send`.
  - `EventChatActivity` (`activity_event_chat`): mirrors `ClubChatActivity` (GIF list, emoji, attach, mute).
- **Legacy API Contract & MySQL Tables:** `POST /api/events/createUpdateEvent`, `POST /api/events/individualEventDetails`, `POST /api/events/deleteEvent`, `POST /api/events/notifyEvent`, `POST /api/events/uploadEventImage`, `POST /api/events/deletedEventImage`, `POST /api/events/createUpdateItineraryEvent`, `POST /api/events/notifyItineraryEvent`, `POST /api/gif/listOfGifs`. Tables: `aya_events`, `event_images`, `event_itineraries`.
- **Material 3 UX Modernization Notes:** Merge `CreateEditViewEventActivity` and `CreateEditViewEventItineraryActivity` into a multi-step Event Builder with inline schedule sessions and proper null-safe image handling.

### `25.22` `ContributeActivity` (`retired_excluded`)
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.ContributeActivity`
- **Capture Status:** `retired_excluded` (explicitly retired per `ANDROID_100_PARITY_CHECKLIST.md` and `SPEC.md` §2.1; drawer `R.id.contribute` remains declared in `Main`/`Trustee` menus but excluded from Aya v1 parity).
- **Material 3 UX Modernization Notes:** Do not port to Flutter/React; remove dead `R.id.contribute` menu item.
