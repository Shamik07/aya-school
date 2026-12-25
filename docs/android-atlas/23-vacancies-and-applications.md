# Domain 23: Vacancies & Teacher Applications

Covers school job postings, applicant replies, interview shortlisting, candidate reviews, near-me vacancy discovery, super-admin cross-school vacancy moderation (`ManageVacancies`), educator job profiles (Bio, PDF Resume, Subject/Rate tags), and Firebase-backed recruitment chat threads.

---

## Domain Inventory & Capture Summary

| Screen ID | Artifact | Type | FQCN | Capture Status & Screenshot |
|---|---|---|---|---|
| `23.1` | `VacanciesActivity` | Activity (5 Tabs) | `in.thinktek.aayaa.ui.activity.viewpager.VacanciesActivity` | `captured` (host shell across `vacancies-*.png`) |
| `23.2` | `VacanciesPostFragment` | Fragment (Tab 0) | `in.thinktek.aayaa.ui.fragment.vacancies.VacanciesPostFragment` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/vacancies-post.png` |
| `23.3` | `VacanciesRepliesFragment` | Fragment (Tab 1) | `in.thinktek.aayaa.ui.fragment.vacancies.VacanciesRepliesFragment` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/vacancies-replies.png` |
| `23.4` | `VacanciesShortlistedFragment` | Fragment (Tab 2) | `in.thinktek.aayaa.ui.fragment.vacancies.VacanciesShortlistedFragment` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/vacancies-shortlisted.png` |
| `23.5` | `VacancyMessagesFragment` | Fragment (Shared Tab) | `in.thinktek.aayaa.ui.fragment.vacancies.VacancyMessagesFragment` | `captured` — `vacancies-messages.png` (`isCandidate=0`) & `applications-messages.png` (`isCandidate=1`) |
| `23.6` | `VacanciesTeacherReviewsFragment` | Fragment (Tab 4) | `in.thinktek.aayaa.ui.fragment.vacancies.VacanciesTeacherReviewsFragment` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/vacancies-teacher-reviews.png` |
| `23.7` | `VacanciesNearMeFragment` | Fragment (`MainActivity` Guest Tab 2) | `in.thinktek.aayaa.ui.fragment.home.VacanciesNearMeFragment` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/vacancies-near-me.png` |
| `23.8` | `ManageVacancies` | Activity (5 Tabs, Super-Admin) | `in.thinktek.aayaa.ui.activity.viewpager.ManageVacancies` | `captured` (host shell for `manage-vacancies-prime-school.png`) |
| `23.9` | `VacanciesManageFragment` | Fragment (5 Tabs) | `in.thinktek.aayaa.ui.fragment.vacancies.VacanciesManageFragment` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/manage-vacancies-prime-school.png` |
| `23.10` | `ApplicationsActivity` | Activity (6 Tabs) | `in.thinktek.aayaa.ui.activity.viewpager.ApplicationsActivity` | `captured` (host shell across `applications-*.png`) |
| `23.11` | `ApplicationsPostsFragment` | Fragment (Tab 0) | `in.thinktek.aayaa.ui.fragment.applications.ApplicationsPostsFragment` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/applications-posts.png` |
| `23.12` | `ApplicationsBioFragment` | Fragment (Tab 2) | `in.thinktek.aayaa.ui.fragment.applications.ApplicationsBioFragment` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/applications-bio.png` |
| `23.13` | `ApplicationsResumeFragment` | Fragment (Tab 3) | `in.thinktek.aayaa.ui.fragment.applications.ApplicationsResumeFragment` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/applications-resume.png` |
| `23.14` | `ApplicationsSubjectsFragment` | Fragment (Tab 4) | `in.thinktek.aayaa.ui.fragment.applications.ApplicationsSubjectsFragment` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/applications-subjects.png` |
| `23.15` | `ApplicationsReviewsFragment` | Fragment (Tab 5) | `in.thinktek.aayaa.ui.fragment.applications.ApplicationsReviewsFragment` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/applications-reviews.png` |
| `23.16` | `CandidateProfileActivity` | Activity (3 Tabs) | `in.thinktek.aayaa.ui.activity.viewpager.CandidateProfileActivity` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/candidate-profile.png` |
| `23.17` | `CreateEditViewJobPostingActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewJobPostingActivity` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/create-edit-job-posting.png` |
| `23.18` | `CreateEditApplicationBioActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.applications.CreateEditApplicationBioActivity` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/create-edit-application-bio.png` |
| `23.19` | `CreateEditApplicationResumeActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.applications.CreateEditApplicationResumeActivity` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/create-edit-application-resume.png` |
| `23.20` | `CreateEditApplicationSubject` | Form Activity (**Inverted `GZipRequest`**) | `in.thinktek.aayaa.ui.activity.createEditView.applications.CreateEditApplicationSubject` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/create-edit-application-subject.png` |
| `23.21` | `CreateEditGuestTeacherReviewActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.CreateEditGuestTeacherReviewActivity` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/create-edit-guest-teacher-review.png` |
| `23.22` | `VacanciesChatActivity` | Chat Activity | `in.thinktek.aayaa.ui.activity.chat.VacanciesChatActivity` | `captured` — `marketing/screenshots/android-atlas/23-vacancies-and-applications/vacancies-chat.png` |

---

## Global Role Permissions Matrix (Domain 23)

Employer hiring (`VacanciesActivity`, `R.id.vacancies`) is exposed in `nav_menu_school_admin_drawer.xml` and `nav_menu_trustee_drawer.xml`. Job-seeker browsing & applications (`VacanciesNearMeFragment` on `MainActivity` Tab 2, `ApplicationsActivity` via `R.id.your_applications` / `R.id.vacancies`) are exposed in `nav_menu_guest_drawer.xml` (and `Teacher`/`Student`/`Guardian` profiles when applying to guest/tutoring vacancies). Super-Admin (`Main`) has exclusive access to `ManageVacancies` (`R.id.manage_vacancies`).

| Role / Sub-Tier | `VacanciesActivity` (School Hiring) | `VacanciesNearMeFragment` | `ApplicationsActivity` (Bio / Resume / Subjects / Posts) | `CandidateProfileActivity` | `CreateEditViewJobPostingActivity` | `CreateEditGuestTeacherReviewActivity` | `ManageVacancies` |
|---|---|---|---|---|---|---|---|
| `JuniorKids` | — | — | — | — | — | — | — |
| `Student` | — | View (microsite) | Apply (if tutoring) | — | — | — | — |
| `TeacherTypeA/B` | — | View | View / Edit / Apply | — | View & Apply | — | — |
| `GuardianTypeA/B/C` | — | View | — | — | Create (parent tutor) | — | — |
| `StaffTypeA/B/C/D` | — | — | — | — | — | — | — |
| `Principal` | — | View (microsite) | — | View | — | — | — |
| `SchoolAdmin` | View / Shortlist / Chat | View | — | View | Create / Edit / Close / Delete | Create / Edit / Delete | — |
| `Trustee` | View | View | — | View | View | View | — |
| `ExStudent` | — | — | — | — | — | — | — |
| `Guest` | — | View (`MainActivity` Tab 2) | Full (Bio, Resume, Subjects, Posts, Messages, Reviews) | — | View & Apply | — | — |
| `Main` | — | — | — | — | View / Moderate | — | Full (5 Channels) |

---

## Screen Specifications

### `23.1` `VacanciesActivity` & `23.2`–`23.6` Employer Tabs
- **Class FQCNs:** `VacanciesActivity` (`activity_vacancies`, `ViewPagerVacanciesAdapter`), `VacanciesPostFragment`, `VacanciesRepliesFragment`, `VacanciesShortlistedFragment`, `VacancyMessagesFragment(0)`, `VacanciesTeacherReviewsFragment`.
- **Screenshots:** `vacancies-post.png`, `vacancies-replies.png`, `vacancies-shortlisted.png`, `vacancies-messages.png`, `vacancies-teacher-reviews.png` (`captured`).
- **Purpose & Navigation Path:** School hiring workbench reached from `SchoolAdmin`/`Trustee` drawer (`R.id.vacancies`).
  - Tab 0 (`POST`): `VacanciesPostFragment` — active & closed job postings (`#fab_button_1` -> `CreateEditViewJobPostingActivity`).
  - Tab 1 (`REPLIES`): `VacanciesRepliesFragment` — applicant cards with experience, qualification, DOB/age, bio, resume link, and shortlist/reject actions.
  - Tab 2 (`SHORTLISTED`): `VacanciesShortlistedFragment` — scheduled interviews (`interviewDate`, `interviewTime`, `interviewNumber`, `isApproved`, `isDecline`).
  - Tab 3 (`MESSAGES`): `VacancyMessagesFragment` (`isCandidate=0`) — active recruitment chat threads launching `VacanciesChatActivity`.
  - Tab 4 (`REVIEWS`): `VacanciesTeacherReviewsFragment` — candidate reviews authored by this school.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/vacancy/listOfPostVacancies` -> `VacanciesPostObjectModel` (`list_of_post_vacancies: List<VacanciesPostModel>` keys `1..h`).
  - `POST /api/vacancy/listOfRepliesVacancies` -> `VacanciesRepliesObjectModel` (`list_of_replies_vacancies: List<VacanciesRepliesModel>` keys `1..g`).
  - `POST /api/vacancy/listOfShortlistedVacancies` -> `VacanciesShortlistedObjectModel` (`list_of_shortlisted_vacancies: List<VacanciesShortlistedModel>` keys `1..o`).
  - `POST /api/vacancy/listOfMessagesVacancies` -> `VacancyMessagesObjectModel` (`messages: List<VacancyMessagesModel>` keys `1..r`).
  - `POST /api/vacancy/listOfCandidateReviewsLeftByYou` -> `VacanciesTeacherReviewsObjectModel` (`list_of_candidate_reviews_left_by_you: List<VacanciesTeacherReviewsModel>` keys `1..9`).
  - MySQL Tables: `vacancy`, `vacancy_prime_school`, `vacancy_replies`, `vacancy_shortlisted`, `vacancy_messages_list`, `vacancy_messages`, `guest_teacher_reviews`.
- **Material 3 UX Modernization Notes:** Merge `REPLIES`, `SHORTLISTED`, and `MESSAGES` into a Kanban/pipeline view (`Applied -> Shortlisted -> Interviewing -> Hired`) per job posting instead of flat cross-job lists.

### `23.7` `VacanciesNearMeFragment`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.home.VacanciesNearMeFragment`
- **Screenshot:** `marketing/screenshots/android-atlas/23-vacancies-and-applications/vacancies-near-me.png` (`captured`)
- **Purpose & Navigation Path:** Geo-filtered job discovery feed on `Guest` `MainActivity` Tab 2 (`NEAR ME`). Tapping a card opens `CreateEditViewJobPostingActivity` in read/apply mode.
- **UI Anatomy:** `fragment_template_1`, search menu `menu_just_search_white`. Card displays school avatar, posting title, subject tag, salary range, experience range, distance (`km`), applicant count, and `"Applied"` badge.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/vacancy/listOfVacancies` (`user_lat`, `user_long`, `vacancy_type`, `stream_id`, `course_id`, `course_year_id`, `guest_school_id`)
  - Response (`VacanciesNearMeObjectModel`): `list_of_vacancies` (`List<VacanciesNearMeModel>` keys `1..o`, `z`).
  - MySQL Tables: `vacancy`, `vacancy_prime_school`, `vacancy_guest_school`, `vacancy_prime_guardian`, `vacancy_prime_student`, `vacancy_guest_parent`.
- **Material 3 UX Modernization Notes:** Add filter chips for Subject, Salary Range, Radius, and Job Type (`Full-Time`, `Guest Lecture`, `Home Tutor`).

### `23.8` `ManageVacancies` & `23.9` `VacanciesManageFragment`
- **Class FQCNs:** `in.thinktek.aayaa.ui.activity.viewpager.ManageVacancies` (`activity_manage_vacancies`, `ViewPagerManageVacanciesAdapter`), `VacanciesManageFragment`.
- **Screenshot:** `marketing/screenshots/android-atlas/23-vacancies-and-applications/manage-vacancies-prime-school.png` (`captured`)
- **Purpose & Navigation Path:** Super-Admin (`Main`) 5-tab moderation console (`R.id.manage_vacancies`) segmenting vacancies by `prime_school`, `prime_guardian`, `prime_student`, `guest_school`, and `guest_parent`.
- **Legacy API Contract & MySQL Tables:** `POST /api/vacancy/listOfVacancies` (`vacancy_type`) -> `VacanciesManageObjectModel` (`list_of_vacancies: List<VacanciesManageModel>` keys `1..l`). Tables: `vacancy*`.
- **Material 3 UX Modernization Notes:** Consolidate 5 separate tabs into one filterable table with channel chips (`Prime School`, `Guest School`, `Guardian`, `Student`).

### `23.10` `ApplicationsActivity` & `23.11`–`23.15` Candidate Tabs + `23.16` `CandidateProfileActivity`
- **Class FQCNs:** `ApplicationsActivity` (`activity_applications`, `ViewPagerApplicationsAdapter`), `ApplicationsPostsFragment`, `VacancyMessagesFragment(1)`, `ApplicationsBioFragment` (`fragment_applications_bio`), `ApplicationsResumeFragment` (`fragment_applications_resume`), `ApplicationsSubjectsFragment`, `ApplicationsReviewsFragment`; `CandidateProfileActivity` (`activity_base_3`, `ViewPagerCandidateProfileAdapter` hosting `Bio`, `Resume`, `Reviews` for hiring admins).
- **Screenshots:** `applications-posts.png`, `applications-messages.png`, `applications-bio.png`, `applications-resume.png`, `applications-subjects.png`, `applications-reviews.png`, `candidate-profile.png` (`captured`).
- **UI Anatomy:**
  - `ApplicationsPostsFragment`: applied job cards with status (`Approved`, `Rejected`, `Declined`, `Interview`).
  - `ApplicationsBioFragment`: read-only view of qualification, experience, DOB, last job, bio + `#fab_button_1` -> `CreateEditApplicationBioActivity`.
  - `ApplicationsResumeFragment`: `WebView #web_view` rendering PDF via Google Docs Viewer (`gview`) + `#fab_button_2` / `#fab_button_1` -> `CreateEditApplicationResumeActivity`.
  - `ApplicationsSubjectsFragment`: subject expertise + hourly/per-lecture fee cards + `#fab_button_1` -> `CreateEditApplicationSubject`.
  - `ApplicationsReviewsFragment`: ratings & reviews left by hiring schools.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/vacancy/listOfMyVacancyApplications` -> `ApplicationsPostsObjectModel` (`applications` keys `1..o`).
  - `POST /api/vacancy/listOfMyVacancyMessages` -> `VacancyMessagesObjectModel`.
  - `POST /api/vacancy/getIndividualJobProfile` -> `IndividualJobProfileObjectModel`.
  - `POST /api/vacancy/listOfSubjectsGuestTeacher` -> `GuestTeacherSubjectObjectModel` (`list_of_subjects_guest_teacher` keys `1..7`).
  - `POST /api/vacancy/listOfGuestTeacherReviews` (`candidate_user_id`) -> `GuestTeacherReviewObjectModel` (`list_of_guest_teacher_reviews` keys `1..b`).
  - MySQL Tables: `job_profile`, `guest_teacher_subjects`, `guest_teacher_reviews`, `vacancy_replies`.
- **Material 3 UX Modernization Notes:** Replace `WebView` `gview` external PDF rendering in `ApplicationsResumeFragment` with an in-app PDF viewer (`pdfx` / `syncfusion_flutter_pdfviewer`) and native file picker.

### `23.17` `CreateEditViewJobPostingActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewJobPostingActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/23-vacancies-and-applications/create-edit-job-posting.png` (`captured`)
- **Purpose & Navigation Path:** Create, edit, close, delete, or apply to a job posting (`type`: `"create"`, `"edit"`, `"view"`).
- **UI Anatomy:** `activity_create_edit_job_posting` (`menu_template`, `AlertDialog`).
  - Fields: `#check_box_has_image`, `#edit_text_title`, `#edit_text_description`, `#edit_text_salary_minimum`/`maximum` (`numberDecimal`), `#edit_text_experience_minimum`/`maximum`, `#edit_text_working_hours_starting`/`ending` (`time`), `#edit_text_number_of_hours` (`number`), cascade pickers (`Select stream`, `Select course`, `Select course year`, `#check_box_has_course_sem` + `Select course sem`, `#check_box_has_course_unit` + `Select course unit`, `Select subject`), `#check_box_is_school`, `#check_box_is_prime_school`, `Select school`, `#check_box_delete`, `#button_close_vacancy` (`"CLOSE VACANCY"`), `#button_vacancy_status` (`"Apply"`), `#fab_edit`, `#fab_send`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/vacancy/getIndividualVacancy` -> `IndividualVacancyObjectModel`
  - `POST /api/vacancy/createUpdateVacancy` -> `ResponseObjectModel`
  - `POST /api/vacancy/closeVacancy` -> `ResponseObjectModel`
  - `POST /api/vacancy/applyVacancy` (`vacancy_id`, `room`, `message_firebase_id`) -> `ResponseApplyVacancyObjectModel`
  - MySQL Tables: `vacancy`, `vacancy_prime_school`, `vacancy_guest_school`, `vacancy_replies`.
- **Material 3 UX Modernization Notes:** Split employer "Create/Edit Posting" from candidate "Job Detail & Apply" into two distinct M3 screens instead of toggling 25+ form inputs read-only in one XML layout.

### `23.18` `CreateEditApplicationBioActivity`, `23.19` `CreateEditApplicationResumeActivity`, `23.20` `CreateEditApplicationSubject` (**Inverted `GZipRequest`**)
- **Class FQCNs:** `CreateEditApplicationBioActivity`, `CreateEditApplicationResumeActivity`, `CreateEditApplicationSubject`.
- **Screenshots:** `create-edit-application-bio.png`, `create-edit-application-resume.png`, `create-edit-application-subject.png` (`captured`).
- **UI Anatomy & Validation:**
  - `CreateEditApplicationBioActivity` (`activity_create_edit_application_bio`): `#edit_text_highest_qualification`, `#edit_text_teaching_experience_in_years` (`number`), `#edit_text_date_of_birth` (`date`), `#edit_text_last_job`, `#edit_text_about_you`, `#check_box_set_current_location_as_home`, `#fab_edit`, `#fab_send`.
  - `CreateEditApplicationResumeActivity` (`activity_create_edit_application_resume`): `WebView #web_view`, `#button_resume` (labeled `"Select course"` in XML copy-paste bug — triggers file/URL upload), `#fab_button_1`.
  - `CreateEditApplicationSubject` (`activity_create_edit_application_subject`): `#edit_text_salary_per_lecture` (`numberDecimal`), `#edit_text_subject_experience_in_years` (`number`), stream/course/year/sem/unit/subject cascade pickers, `#check_box_delete`, `#fab_edit`, `#fab_send`.
- **Critical Transport Defect (`CreateEditApplicationSubject.java:1155-1266`):**
  - Unlike all 795 other `GZipRequest` blocks in the app, line 1155 inverts the compression check: `if (IS_COMPRESSED > 0)` executes `StringRequest` while the `else` branch (lines 1224–1225, active when `IS_COMPRESSED = 0`) executes `GZipRequest` (`InflaterInputStream`). Consequently, `POST /api/vacancy/getIndividualGuestTeacherSubject` **requires zlib-deflated bytes** when `is_compressed=0` (and plain UTF-8 JSON when `is_compressed=1`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/vacancy/createUpdateJobProfile`, `POST /api/vacancy/getIndividualJobProfile` (`job_profile`)
  - `POST /api/vacancy/resumeLink` (`job_profile_id`, `resume_link`)
  - `POST /api/vacancy/getIndividualGuestTeacherSubject` (**inverted GZip**), `POST /api/vacancy/addSubjectGuestTeacher`, `POST /api/vacancy/removeSubjectGuestTeacher` (`guest_teacher_subjects`)
- **Material 3 UX Modernization Notes:** Fix the `"Select course"` button text bug on `CreateEditApplicationResumeActivity`, remove the inverted `GZipRequest` branch in favor of standard HTTP `Accept-Encoding: gzip` / JSON, and replace cascade picker dialogs with searchable M3 dropdowns.

### `23.21` `CreateEditGuestTeacherReviewActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.CreateEditGuestTeacherReviewActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/23-vacancies-and-applications/create-edit-guest-teacher-review.png` (`captured`)
- **UI Anatomy:** `activity_create_edit_guest_teacher_review` (`#edit_text_title`, `#edit_text_description`, `#check_box_delete`, `#fab_edit`, `#fab_send`, `menu_template`, `AlertDialog`).
- **Legacy API Contract & MySQL Tables:** `POST /api/vacancy/getIndividualGuestTeacherReview`, `POST /api/vacancy/leaveGuestTeacherReview` -> `guest_teacher_reviews`.
- **Material 3 UX Modernization Notes:** Add explicit star-rating bar control and tie reviews directly to completed interview/hire records.

### `23.22` `VacanciesChatActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.chat.VacanciesChatActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/23-vacancies-and-applications/vacancies-chat.png` (`captured`)
- **Purpose & Navigation Path:** Interview/recruitment chat thread (`vacancy/chat/.../<room>` in Firebase Realtime DB). `vacancy_type` **must** be one of `prime_school`, `prime_student`, `prime_guardian`, `guest_school`, `guest_parent` (otherwise `onCreate` calls `finish()` leaving `databaseReferenceVacancy` null and crashes at line 400).
- **UI Anatomy:** `activity_vacancies_chat` (`#btn_pinned`, collapsible title/description + `#button_close_chat`, `#messagesList`, `#fab_mute`, `#btn_attach`, `#btn_gif`, `#btn_emoji`, `#message`, `#btn_send`). Note: legacy XML hints say `"Enter support request title ..."` (copied from `ClientShamikChatActivity`).
- **Legacy API Contract & MySQL Tables:** `POST /api/vacancy/messageChatVacancy`, `POST /api/vacancy/iAmInThisVacancyMessage`, `POST /api/vacancy/muteChatVacancy`, `POST /api/vacancy/cancelApplication`, `POST /api/chat/muteChat`, `POST /api/gif/listOfGifs`. Tables: `vacancy_messages`, `vacancy_messages_list`, `vacancy_message_users*`.
- **Material 3 UX Modernization Notes:** Add inline `"Schedule Interview"` and `"View Resume"` action chips in the chat header and fix the copied `"support request"` hints.
