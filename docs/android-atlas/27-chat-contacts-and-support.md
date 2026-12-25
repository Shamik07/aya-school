# Domain 27: Chat, Contacts, Enquiries & Support

Covers 1:1 & group messaging (`ChatActivity`), contact directory (`ContactFragment`), school-to-parent/guest admission enquiries (`EnquiriesActivity`, `EnquiriesMyActivity`), self-service video help library (`HelpActivity`), and founder/platform support ticketing (`ClientShamikActivity`).

---

## Domain Inventory & Capture Summary

| Screen ID | Artifact | Type | FQCN | Capture Status & Screenshot |
|---|---|---|---|---|
| `27.1` | `ChatListFragment` | Fragment (`SocialActivity` Tab 1 / `ExStudent` `MainActivity` Tab 2) | `in.thinktek.aayaa.ui.fragment.social.ChatListFragment` | `captured` — `marketing/screenshots/android-atlas/27-chat-contacts-and-support/chat-list.png` |
| `27.2` | `ContactFragment` | Fragment (`SocialActivity` Tab 2) | `in.thinktek.aayaa.ui.fragment.social.ContactFragment` | `captured` — `marketing/screenshots/android-atlas/27-chat-contacts-and-support/contact-directory.png` |
| `27.3` | `ChatActivity` | Chat Activity | `in.thinktek.aayaa.ui.activity.chat.ChatActivity` | `captured` — `marketing/screenshots/android-atlas/27-chat-contacts-and-support/chat-room.png` |
| `27.4` | `ChatUsersListActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.social.ChatUsersListActivity` | `captured` — `marketing/screenshots/android-atlas/27-chat-contacts-and-support/chat-users-list.png` |
| `27.5` | `CreateEditViewChatActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.social.CreateEditViewChatActivity` | `captured` — `marketing/screenshots/android-atlas/27-chat-contacts-and-support/create-edit-chat.png` |
| `27.6` | `EnquiriesActivity` | Activity (8 Tabs) | `in.thinktek.aayaa.ui.activity.viewpager.EnquiriesActivity` | `captured` (host shell for `enquiries-school.png`) |
| `27.7` | `EnquiriesFragment` | Fragment (8 Tabs) | `in.thinktek.aayaa.ui.fragment.enquiries.EnquiriesFragment` | `captured` — `marketing/screenshots/android-atlas/27-chat-contacts-and-support/enquiries-school.png` |
| `27.8` | `EnquiriesMyActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.EnquiriesMyActivity` | `captured` — `marketing/screenshots/android-atlas/27-chat-contacts-and-support/enquiries-my.png` |
| `27.9` | `EnquiriesMyFragment` | Fragment (Helper/Orphaned) | `in.thinktek.aayaa.ui.fragment.enquiries.EnquiriesMyFragment` | `captured` (equivalent list UI in `enquiries-my.png`; unused by `ViewPager*Adapter`) |
| `27.10` | `EnquiriesMySchoolFragment` | Fragment (`SchoolActivity` Tab 9) | `in.thinktek.aayaa.ui.fragment.enquiries.EnquiriesMySchoolFragment` | `captured` — `marketing/screenshots/android-atlas/28-guest-school-microsites/school-tab-09-enquiries.png` |
| `27.11` | `CreateEditViewEnquiryActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewEnquiryActivity` | `captured` — `marketing/screenshots/android-atlas/27-chat-contacts-and-support/create-edit-enquiry.png` |
| `27.12` | `EnquiryChatActivity` | Chat Activity | `in.thinktek.aayaa.ui.activity.chat.EnquiryChatActivity` | `runtime_crash_null_view` (`EnquiryChatActivity.onCreate:402` sets `recyclerViewGifList = null;` with `recyclerViewBottomBar` uninitialized, then `onCreate:1005` calls `setupGifEmotionImages():2045` which invokes `recyclerViewBottomBar.addOnItemTouchListener(...)`, throwing `NullPointerException` on every launch) |
| `27.13` | `HelpActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.HelpActivity` | `captured` — `marketing/screenshots/android-atlas/27-chat-contacts-and-support/help-list.png` |
| `27.14` | `CreateEditViewHelpActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewHelpActivity` | `captured` — `marketing/screenshots/android-atlas/27-chat-contacts-and-support/create-edit-help.png` |
| `27.15` | `ClientShamikActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.ClientShamikActivity` | `captured` — `marketing/screenshots/android-atlas/27-chat-contacts-and-support/client-shamik-support.png` |
| `27.16` | `CreateEditClientShamikActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.CreateEditClientShamikActivity` | `captured` — `marketing/screenshots/android-atlas/27-chat-contacts-and-support/create-edit-client-shamik.png` |
| `27.17` | `ClientShamikChatActivity` | Chat Activity | `in.thinktek.aayaa.ui.activity.chat.ClientShamikChatActivity` | `captured` — `marketing/screenshots/android-atlas/27-chat-contacts-and-support/client-shamik-chat.png` |

---

## Global Role Permissions Matrix (Domain 27)

`ChatListFragment` & `ContactFragment` are accessible via `SocialActivity` Tabs 1–2 (all prime school roles except `SchoolAdmin` which uses `SchoolUsersActivity` for contacts) and `ExStudent` drawer. `EnquiriesActivity` (`R.id.enquiries`) is visible to `SchoolAdmin` and `Trustee`; `EnquiriesMyActivity` (`R.id.enquiries` for `Guest` or via `EnquiriesMySchoolFragment`) handles outbound user enquiries. `HelpActivity` (`R.id.help`) is available in all non-Kids drawers; `ClientShamikActivity` (`R.id.shamik` — "Contact Aya Support") is in `Student`, `SchoolAdmin`, `Trustee`, and `Guest` drawers.

| Role / Sub-Tier | `ChatList` / `ChatActivity` / `CreateEditViewChat` | `ContactFragment` | `EnquiriesActivity` (8-Tab School Inbox) | `EnquiriesMy` / `CreateEditViewEnquiry` | `HelpActivity` | `CreateEditViewHelpActivity` | `ClientShamikActivity` & `ClientShamikChat` |
|---|---|---|---|---|---|---|---|
| `JuniorKids` | — | — | — | — | — | — | — |
| `Student` | Full | View | — | View (Microsite Tab 9) | View | — | Full (`R.id.shamik`) |
| `TeacherTypeA/B` | Full | View | — | View (Microsite Tab 9) | View | — | — |
| `GuardianTypeA/B` | Full | View | — | View / Create (Microsite Tab 9) | View | — | — |
| `GuardianTypeC` (unwired) | — | — | — | — | — | — | — |
| `StaffTypeA/B/C/D` | Full | View | — | View (Microsite Tab 9) | View | — | — |
| `Principal` | Full | View | — | View (Microsite Tab 9) | View | — | — |
| `SchoolAdmin` | — (no Chat/Contacts tabs in `SchoolAdmin` `SocialActivity`) | — (`SchoolUsersActivity`) | Full (8 Role Tabs) | View | View | — | Full (`R.id.shamik`) |
| `Trustee` | Full | View | Full (8 Role Tabs) | View | View | — | Full (`R.id.shamik`) |
| `ExStudent` | Full | View | — | View (Microsite Tab 9) | View | — | — |
| `Guest` | — | — | — | Full (`R.id.enquiries` + Microsite Tab 9) | View | — | Full (`R.id.shamik`) |
| `Main` | — | — | — | — | View | Create / Edit / Delete | — (uses `ClientRequests` Domain 30) |

---

## Screen Specifications

### `27.1` `ChatListFragment` & `27.2` `ContactFragment`
- **Class FQCNs:** `ChatListFragment`, `ContactFragment`.
- **Screenshots:** `chat-list.png`, `contact-directory.png` (`captured`).
- **Purpose & Navigation Path:** `ChatListFragment` displays `FIXED CHATS` (school/class/division rooms) and `YOUR CHATS` (1:1 & group rooms) with green unread counters, mute icons, and `lastSeen`. `#fab_button_1` launches `CreateEditViewChatActivity`. `ContactFragment` lists verified school contacts with direct message / call affordances.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/chat/listOfChats` -> `ChatListMainObjectModel` (`chats: ChatListObjectModel`).
  - `POST /api/contacts/listOfMyContacts` -> `ContactsMainObjectModel` (`my_contacts: ContactsObjectModel`).
  - MySQL Tables: `chat`, `chat_users`, `chat_messages`, `fixed_chat_*`, `contacts`, `contact_chat`.
- **Material 3 UX Modernization Notes:** Clean up `"chatLastSeen_1"` formatting, hide duplicate rooms between `FIXED CHATS` and `YOUR CHATS`, and unify `ContactFragment` with `SchoolUsersActivity` search.

### `27.3` `ChatActivity`, `27.4` `ChatUsersListActivity`, `27.5` `CreateEditViewChatActivity`
- **Class FQCNs:** `ChatActivity`, `ChatUsersListActivity`, `CreateEditViewChatActivity`.
- **Screenshots:** `chat-room.png`, `chat-users-list.png`, `create-edit-chat.png` (`captured`).
- **UI Anatomy:**
  - `ChatActivity` (`activity_chat`): `#image_button_people` -> `ChatUsersListActivity`, `#image_button_info`, `#messagesList`, `#fab_mute`, `#btn_attach`, `#btn_gif`, `#btn_emoji`, `#message`, `#btn_send`.
  - `ChatUsersListActivity` (`activity_base_2_list`): participant list (`#fab_button_1`, `#fab_button_2` add participant).
  - `CreateEditViewChatActivity` (`activity_create_edit_view_chat`): `#edit_text_title`, `#edit_text_description`, 6 FABs (`#fab_edit`, `#fab_send`, `#fab_list_users`, `#fab_mute`, `#fab_block`, `#fab_leave`).
- **Legacy API Contract & MySQL Tables:** `POST /api/chat/chatMessage`, `POST /api/chat/iAmInThisChat`, `POST /api/chat/muteChat`, `POST /api/chat/listOfChatUsers`, `POST /api/chat/addChatUser`, `POST /api/chat/createUpdateChat`, `POST /api/chat/individualChat`, `POST /api/chat/blockChat`, `POST /api/chat/leaveChat`, `POST /api/gif/listOfGifs`. Tables: `chat`, `chat_users`, `chat_messages`.
- **Material 3 UX Modernization Notes:** Replace the 6-FAB cluster on `CreateEditViewChatActivity` with a Material 3 Group Info sheet (`Mute` switch, `Block`, `Leave Group`, `Add Members` list tile).

### `27.6` `EnquiriesActivity`, `27.7` `EnquiriesFragment`, `27.8` `EnquiriesMyActivity`, `27.9` `EnquiriesMyFragment`, `27.10` `EnquiriesMySchoolFragment`
- **Class FQCNs:** `EnquiriesActivity` (`ViewPagerEnquiriesAdapter`), `EnquiriesFragment`, `EnquiriesMyActivity`, `EnquiriesMyFragment` (unused wrapper), `EnquiriesMySchoolFragment` (`SchoolActivity` Tab 9).
- **Screenshots:** `enquiries-school.png`, `enquiries-my.png`, `28-guest-school-microsites/school-tab-09-enquiries.png` (`captured`).
- **Purpose & Navigation Path:** `EnquiriesActivity` segments incoming school enquiries across **8 tabs** (`Guest`, `Trustee`, `Principal`, `Student`, `Parents`, `Teacher`, `Staff`, `Ex Students`), grouped under `OPEN` / `CLOSED` headers with category pills (`Business`, `Admission`, etc.). `EnquiriesMyActivity` and `EnquiriesMySchoolFragment` show outbound enquiries with `#fab_button_1` -> `CreateEditViewEnquiryActivity`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/enquiries/listOfEnquiries` (`type`, `guest_school_id`) -> `EnquiriesObjectModel` (`enquiries: List<EnquiriesModel>` keys `1..l`).
  - `POST /api/enquiries/checkForActiveEnquiry` -> `ResponseEnquiriesCheckForActiveEnquiryObjectModel` (`active_enquiry: boolean`).
  - MySQL Tables: `enquiries`, `enquiries_prime_users`, `enquiry_users`, `enquiry_chat_messages`.
- **Material 3 UX Modernization Notes:** Replace 8 redundant tabs in `EnquiriesActivity` with role filter chips and a unified Inbox.

### `27.11` `CreateEditViewEnquiryActivity` & `27.12` `EnquiryChatActivity`
- **Class FQCNs:** `CreateEditViewEnquiryActivity`, `EnquiryChatActivity`.
- **Capture Status:** `create-edit-enquiry.png` (`captured`); `EnquiryChatActivity` -> `runtime_crash_null_view` (`EnquiryChatActivity.java:402` sets `recyclerViewGifList = null;` while `recyclerViewBottomBar` stays uninitialized, then `onCreate:1005` calls `setupGifEmotionImages()` and crashes at `:2045` on `recyclerViewBottomBar.addOnItemTouchListener(...)`).
- **UI Anatomy:** `CreateEditViewEnquiryActivity` reuses `activity_create_edit_client_shamik` (`#check_box_has_image` `"Support request has image"`, `#edit_text_title`, `#edit_text_description`, `#spinner_urgency`, `#fab_send`). `EnquiryChatActivity` uses `activity_enquiry_chat` (`#btn_pinned`, `#messagesList`, `#fab_mute`, `#btn_attach`, `#btn_gif`, `#btn_emoji`, `#message`, `#btn_send`).
- **Legacy API Contract & MySQL Tables:** `POST /api/enquiries/createEnquiry`, `POST /api/enquiries/chatMessageEnquiry`, `POST /api/enquiries/closeEnquiry`, `POST /api/enquiries/muteChatEnquiry`, `POST /api/enquiries/setMessageReadCountChatEnquiry`. Tables: `enquiries`, `enquiry_chat_messages`, `enquiry_users`.
- **Material 3 UX Modernization Notes:** Fix the `EnquiryChatActivity` null `recyclerViewBottomBar` / `recyclerViewGifList` crash and fix the copied `"Support request..."` labels in `CreateEditViewEnquiryActivity`.

### `27.13` `HelpActivity` & `27.14` `CreateEditViewHelpActivity`
- **Class FQCNs:** `HelpActivity`, `CreateEditViewHelpActivity`.
- **Screenshots:** `help-list.png`, `create-edit-help.png` (`captured`).
- **UI Anatomy:** `HelpActivity` (`activity_base_1_list`) shows collapsible help/tutorial chapters (`YouTube` / video links). `CreateEditViewHelpActivity` (`activity_create_edit_view_help`) provides `#edit_text_title`, `#edit_text_description`, `#edit_text_video_link`, `#edit_text_youtube_id`, `#edit_text_parent`, `#spinner_user` (role target), `#check_box_delete`, `#fab_edit`, `#fab_send`.
- **Legacy API Contract & MySQL Tables:** `POST /api/help/listOfHelp` (`HelpMainObjectModel`), `POST /api/help/createUpdateHelp` (`ResponseObjectModel`). Note: `help` table is absent from `00_baseline_structure.sql` (uses synthetic/deleted legacy schema).
- **Material 3 UX Modernization Notes:** Pair video help tutorials with searchable FAQ articles and contextual deep-links per screen.

### `27.15` `ClientShamikActivity`, `27.16` `CreateEditClientShamikActivity`, `27.17` `ClientShamikChatActivity`
- **Class FQCNs:** `ClientShamikActivity`, `CreateEditClientShamikActivity`, `ClientShamikChatActivity`.
- **Screenshots:** `client-shamik-support.png`, `create-edit-client-shamik.png`, `client-shamik-chat.png` (`captured`).
- **Purpose & Navigation Path:** Customer support ticketing channel to Aya platform operators (`Main` handles replies via `ClientRequests` in Domain 30). Reached via drawer `R.id.shamik` ("Contact Aya"). `CreateEditClientShamikActivity` accepts `pre_select_billing: Boolean` for direct billing-dispute escalation.
- **UI Anatomy:** `ClientShamikActivity` (`activity_base_1_list`, `#fab_button_1` create ticket), `CreateEditClientShamikActivity` (`activity_create_edit_client_shamik` with image checkbox, title, description, urgency spinner, `#fab_send`), `ClientShamikChatActivity` (`activity_client_shamik_chat` with `#btn_pinned`, `#button_close_chat`, `#messagesList`, media/GIF/emoji input bar).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/clientSupport/listOfClientSupportRequest` (`type`) -> `ClientRequestsObjectModel` (`client_requests: List<ClientRequestsModel>` keys `1..o`, `z`).
  - `POST /api/clientSupport/createSupportRequest` -> `ResponseObjectModel`.
  - `POST /api/clientSupport/chatMessageSupportRequest`, `POST /api/clientSupport/closeSupportRequest`, `POST /api/clientSupport/iAmInThisClientSupportChat`.
  - MySQL Tables: `client_support`, `client_support_messages`, `client_support_prime_users`, `client_support_users`.
- **Material 3 UX Modernization Notes:** Rename internal class/IDs (`ClientShamik*`) to `PlatformSupport*` in Flutter/React, auto-attach app version & active school context to support tickets, and replace urgency integers with clear SLA priority chips (`Billing`, `Bug`, `Urgent Outage`).
