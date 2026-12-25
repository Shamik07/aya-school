# 08 — Notices & Requests (`08-notices-and-requests`)

Broadcast school notices (`NoticeActivity`, `CreateEditViewNoticeActivity`, `NoticesMyActivity`), personal & managerial leave/approval requests (`RequestsMyListActivity`, `CreateEditViewRequestActivity`, `RequestsFragment`), and the student counselor help screen (`CouncilorActivity`). Covers **6 Activities**, **3 Fragments**, and **1 ViewPagerAdapter** (`ViewPagerNoticeAdapter`).

---

## Domain Navigation & Wiring

```
MainActivity (SchoolAdmin / Teacher / Principal drawer -> "Notices")
 └── NoticeActivity (ViewPagerNoticeAdapter)
      ├── SchoolAdmin / Principal: 12 tabs (School, Class, Division, Students, Guardians, Teachers,
      │   Staff, Employees, Ex Students, Individual, All class teachers, All subject teachers)
      ├── Teacher (IS_CLASS_TEACHER=true): 2 tabs ("Subject teacher", "Class teacher")
      └── Teacher (IS_CLASS_TEACHER=false): 1 tab ("Subject teacher")
           └── NoticeSentFragment ──▶ CreateEditViewNoticeActivity

Student / Guardian / Staff / Guest / DeskActivity:
 ├── NoticesMyActivity ──▶ listOfMyNotices
 ├── DeskActivity ("Notices" tab) / SchoolActivity (`in.thinktek.aayaa.ui.activity.viewpager.SchoolActivity`) ──▶ NoticesMyFragment
 └── Drawer ("Requests" / "Leave Applications")
      ├── RequestsMyListActivity (request_type = my_principal_requests | my_hr_requests |
      │   my_hr_leave_requests | my_class_teacher_requests | my_supervisor_requests)
      │     └── CreateEditViewRequestActivity (create/view/edit + reply)
      │     └── fabDivisionImages (KidsPhotosActivity when request_type = my_class_teacher_requests)
      └── RequestsMyListActivity (`in.thinktek.aayaa.ui.activity.list.RequestsMyListActivity`) / Desk / HR ──▶ RequestsFragment

Drawer (Student / Guardian -> "Councilor")
 └── CouncilorActivity
```

---

## 11-Role + Staff-Tier Permissions Matrix (Domain Summary)

| Role / Tier | Notices | Requests & Approvals | Councilor |
|---|---|---|---|
| `SchoolAdmin` | Full 12-tab `NoticeActivity` + Create/Edit/Delete (`NoticeSentFragment`) | Manage HR/School requests via `RequestsFragment` / `RequestsMyListActivity` (`in.thinktek.aayaa.ui.activity.list.RequestsMyListActivity`) | View |
| `TeacherTypeA`, `TeacherTypeB` | Send Class/Subject notices (`NoticeActivity` 1–2 tabs) + View received notices (`NoticesMyActivity` / `DeskActivity`) | Submit HR / Leave / Supervisor / Principal requests (`RequestsMyListActivity`) + review student `request_class_teacher` | Hidden |
| `Principal` | Full 12-tab `NoticeActivity` + `DeskActivity` `"Notices"` | Approve/Reply `request_principal` + submit own | Hidden |
| `StaffTypeA`–`D` | Receive notices (`NoticesMyActivity` / `DeskActivity` — see crash bug) | Submit HR/Leave/Supervisor requests; HR tier (`Staff` with `IS_HR`) replies to `request_hr` & `request_hr_leave_application` | Hidden |
| `Trustee` | Receive & inspect notices (`NoticeActivity` / `NoticesMyActivity`) | Oversight | Hidden |
| `MaleStudentSr`, `FemaleStudentSr`, `GuardianTypeA`, `GuardianTypeB` | Read received notices (`NoticesMyActivity` / Home notifications) | Submit `request_class_teacher` & `request_principal` via `RequestsMyListActivity` (Guardian also gets `KidsPhotosActivity` shortcut) | Yes (`CouncilorActivity`) |
| `JuniorKids` (`MainKidsActivity`) | `"Notices"` tile -> `NoticesMyActivity` | `"Requests"` / `"Photos"` tiles | Yes |
| `ExStudentMale/Female`, `Guest`, `Main` | `Guest`: `NoticesMyFragment` in `SchoolActivity` (`in.thinktek.aayaa.ui.activity.viewpager.SchoolActivity`); `ExStudent`: receive alumni notices (`notify_ex_students`) | Hidden (`ExStudent` / `Guest`) | `Guest`: preview only |

---

## Activities (6)

### 1. `NoticeActivity` (`ViewPagerNoticeAdapter`, 1 / 2 / 12 Tabs)
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.NoticeActivity`
- **Capture Status:** `captured`
- **Screenshots:**
  - `marketing/screenshots/android-atlas/08-notices-and-requests/notice-all.png` *(Subject-teacher / sent notice feed)*
  - `marketing/screenshots/android-atlas/08-notices-and-requests/notice-school.png` *(`School` notice tab for `SchoolAdmin`)*
- **Layout XML:** `activity_base_1`
- **Intent Extras:** `pager_position` (`Int`, `0..11`)
- **Purpose & User Intent:** Outbound notice dispatch and broadcast history console partitioned by target audience.
- **UI Anatomy:** Toolbar `"Notices"`, `SearchView`, scrollable tabs hosting `NoticeSentFragment(position)`. For `SchoolAdmin`, displays 12 granular audience tabs (`School`, `Class`, `Division`, `Students`, `Guardians`, `Teachers`, `Staff`, `Employees`, `Ex Students`, `Individual`, `All class teachers`, `All subject teachers`).
- **Material 3 UX Modernization Notes:** Collapse 12 separate tabs into one unified `"Notices"` composer + audience filter pills (`Everyone`, `Class/Division`, `Faculty`, `Parents`, `Individual`).

---

### 2. `NoticesMyActivity` *(Legacy `NoticeMySubItem` Crash Bug)*
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.NoticesMyActivity`
- **Capture Status:** `requires_extras` *(Verified crash when `POST /api/notify/listOfMyNotices` returns >=1 item: `NoticeMySubItem.java:93,268` looks up `R.id.view_news_root_layout` inside `list_item_notice_my.xml`, whose actual XML root ID is `@+id/root_layout`, throwing a `NullPointerException` during RecyclerView bind)*
- **Layout XML:** `activity_base_1_list`
- **Intent Extras:** None
- **Purpose & User Intent:** Inbound personal notices inbox for Students, Guardians, Staff, Teachers, and Ex-Students.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/notify/listOfMyNotices` -> `NoticeMyModel` (`1`..`9`: notifyId, title, description, hasImage, imageLink, sentDate, sentDateTag, expiryDate, isExpired) + `NoticeMyHeadersModel`
  - Tables: `notify`, `notify_*`
- **Material 3 UX Modernization Notes:** Fix the `R.id.root_layout` binding mismatch immediately and unify inbound notices with `NotificationsFragment` so users don't check two separate notice inboxes.

---

### 3. `CreateEditViewNoticeActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewNoticeActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/08-notices-and-requests/create-edit-notice.png`
- **Layout XML:** `activity_create_edit_view_notice`
- **Intent Extras:** `type` (`"create"` | `"view"` | `"edit"`), `notice_type` (`String`), `notify_id` (`Int`), `activity_title` (`String`)
- **Purpose & User Intent:** Compose, schedule, target, and send/edit rich notices with optional image attachments and expiry windows.
- **UI Anatomy & Form Fields:**
  - Banner attachment (`check_box_has_image`, UCrop preview)
  - Content card: `edit_text_title`, `edit_text_description`
  - Schedule card: `edit_text_send_date` + `edit_text_send_time`, `edit_text_expiry_date` + `edit_text_expiry_time` (`DateDialog` + time picker)
  - Audience targeting card: `spinner_notice_type` (`CustomSpinnerNoticeForAdapter`), `check_box_send_to_students`, `check_box_send_to_guardians`, `check_box_send_to_teachers`, plus `button_select_notice_for` -> `SelectActivity`
  - `card_view_created_by` + `fab_edit` + `fab_send`
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/notify/getIndividualNotice` (`notify_id`, `notice_type`)
  - `POST /api/notify/createUpdateNotice` (`notify_id`, `title`, `description`, `notify_type`, `send_date`, `expiry_date`, `send_to_students`, `send_to_guardians`, `send_to_teachers`, target IDs)
  - Tables: `notify`, `notify_school`, `notify_class`, `notify_div`, `notify_students`, `notify_guardians`, `notify_teachers`, `notify_staff`, `notify_employees`, `notify_ex_students`, `notify_individual`, `notify_class_teacher`, `notify_subject_teacher`, `notify_all_class_teachers`, `notify_all_subject_teachers`
- **Material 3 UX Modernization Notes:** Replace 13 separate `notify_*` join tables with a single `notice_targets(notice_id, target_type, target_id, audience_mask)` model and support multi-select recipient chips + push-preview.

---

### 4. `RequestsMyListActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.list.RequestsMyListActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/08-notices-and-requests/requests-my-hr.png`
- **Layout XML:** `activity_base_2_list`
- **Intent Extras:** `activity_title` (`String`), `request_type` (`String`: `"my_principal_requests"` | `"my_hr_requests"` | `"my_hr_leave_requests"` | `"my_class_teacher_requests"` | `"my_supervisor_requests"`)
- **Purpose & User Intent:** Personal outbox where Students, Guardians, Teachers, and Staff track submitted inquiries, grievances, or leave applications and their approval status.
- **UI Anatomy:** Toolbar with dynamic `activity_title`, `SearchView`, `SwipeRefreshLayout` + `RecyclerView` listing request cards (title, message snippet, status badge Pending / Approved / Rejected, reply preview), green `+` `fab_button_1` -> `CreateEditViewRequestActivity`, and mini gallery `fab_button_2` -> `KidsPhotosActivity` (visible strictly when `request_type == "my_class_teacher_requests"`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/request/listOfMyRequests` (`request_type`) -> `RequestModel`
  - Tables: `request_principal`, `request_hr`, `request_hr_leave_application`, `request_class_teacher`, `request_supervisor`
- **Material 3 UX Modernization Notes:** Add filter tabs (`Pending`, `Approved`, `Replied`) and replace the hidden-condition `fab_button_2` photo shortcut inside Requests with a proper Gallery entry point.

---

### 5. `CreateEditViewRequestActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewRequestActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/08-notices-and-requests/create-edit-request.png`
- **Layout XML:** `activity_create_edit_view_request`
- **Intent Extras:** `type` (`"create"` | `"view"` | `"edit"`), `request_type` (`String`), `request_id` (`Int`), `activity_title` (`String`)
- **Purpose & User Intent:** Dual-purpose screen: requesters submit/edit requests & leave date ranges; approvers (Principal, HR, Supervisor, Class Teacher) inspect, approve/reject, and post `reply_title` + `reply_description`.
- **UI Anatomy & Form Fields:**
  - Recipient card (`Class Teacher` / `Supervisor` / `HR` / `Principal` selector)
  - Leave fields (shown for leave types): `check_box_is_leave_application`, `edit_text_start_date`, `edit_text_end_date` (`DateDialog`)
  - Request content: `edit_text_title`, `edit_text_description`
  - Approver reply card (`card_view_reply`): `check_box_is_approved`, `text_input_edit_text_reply_title`, `text_input_edit_text_reply_description`, `button_reply`
  - Audit cards (`card_view_created_by`, `card_view_replied_by`) + `fab_edit` / `fab_send`
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/request/getIndividualRequest` (`request_id`, `request_type`)
  - `POST /api/request/createUpdateRequest` / `POST /api/request/replyToRequest`
  - Tables: `request_principal`, `request_hr`, `request_hr_leave_application`, `request_class_teacher`, `request_supervisor`
- **Material 3 UX Modernization Notes:** Show a threaded timeline (`Submitted` -> `Reviewed` -> `Approved/Rejected`) instead of two parallel static cards (`Created By` / `Replied By`) and separate requester vs approver actions clearly.

---

### 6. `CouncilorActivity`
- **Screen ID / Class FQCN:** `in.thinktek.aayaa.ui.activity.CouncilorActivity`
- **Capture Status:** `captured`
- **Screenshot:** `marketing/screenshots/android-atlas/08-notices-and-requests/councilor-activity.png`
- **Layout XML:** `activity_councilor`
- **Intent Extras:** None (`incomingJavaRefs = 12` from Student/Guardian navigation drawers)
- **Purpose & User Intent:** Dedicated student/parent counselor information & outreach screen for contacting school counseling support.
- **UI Anatomy:** Navigation-themed header (`text_view_app_title`), counselor guidance card/content, and primary contact `FloatingActionButton` (`fab`).
- **Legacy API Contract & MySQL Tables:** Static/profile school counselor details from `schools` / `prime_staff`.
- **Material 3 UX Modernization Notes:** Upgrade into a private, age-appropriate `"Counseling & Well-Being"` appointment booking sheet with confidentiality notice and guardian consent rules for under-18 students.

---

## Fragments (3)

| # | Fragment FQCN | Layout XML & Args | Capture Status & Usage | API & `@SerializedName` Model Fields |
|---|---|---|---|---|
| **1** | `in.thinktek.aayaa.ui.fragment.desk.NoticeSentFragment` | `fragment_template_2` (`position`) | `captured` — `notice-all.png`, `notice-school.png` (inside `NoticeActivity`) | `POST /api/notify/listOfSentNotices` (`position`) -> `NoticeSentModel` (`1`..`10`: notifyId, title, description, sendDate, expiryDate, isExpired, sendCount, targetSummary) |
| **2** | `in.thinktek.aayaa.ui.fragment.guestSchool.NoticesMyFragment` | `fragment_template_2` (`[]`) | `requires_extras` *(Crash on bind: shares `NoticeMySubItem.java:93,268` NPE against `list_item_notice_my.xml`; blocks `DeskActivity` Teacher/Principal tab 0 & `SchoolActivity` (`in.thinktek.aayaa.ui.activity.viewpager.SchoolActivity`) Notices)* | `POST /api/notify/listOfMyNotices` -> `NoticeMyModel`, `NoticeMyHeadersModel` |
| **3** | `in.thinktek.aayaa.ui.fragment.desk.RequestsFragment` | `fragment_template_1` (`position`, `request_type`) | `requires_extras` *(Embedded in `RequestsMyListActivity` (`in.thinktek.aayaa.ui.activity.list.RequestsMyListActivity`) / management tabs for Principal, HR, Supervisor, and Class Teacher)* | `POST /api/request/listOfRequests` (`position`, `request_type`) -> `RequestModel` (`requestId`, `title`, `description`, `isReplied`, `isApproved`, `startDate`, `endDate`, requester name/abb/image) |
