# Domain 28 — Guest School Microsites & Institute Discovery

> **Domain ID:** `28-guest-school-microsites`  
> **Scope:** Guest discovery (`GuestMapOfSchoolsFragment`, `GuestListOfSchoolsFragment`), the 17-tab `SchoolActivity` microsite (`ViewPagerSchoolAdapter`: 13 `guestSchool/*` fragments + `NoticesMyFragment` + `NewsSchoolNewsViewFragment` + `EnquiriesMySchoolFragment` + `DiscussFragment`), school settings (`UpdateEditViewSchoolActivity`), and 10 `CreateEditViewGuestSchool*Activity` CMS editors.  
> **Source Inventory:** `ui-inventory.json` (13 Activities, 15 Domain-28 Fragments + 4 shared tabs in `SchoolActivity` = 17 `ViewPagerSchoolAdapter` slots)  
> **Screenshot Root:** `marketing/screenshots/android-atlas/28-guest-school-microsites/`

---

## Domain Summary & Capture Ledger

| Screen / Tab | FQCN | Screenshot / `capture_status` | Notes |
|---|---|---|---|
| `GuestMapOfSchoolsFragment` | `in.thinktek.aayaa.ui.fragment.home.GuestMapOfSchoolsFragment` | `guest-map-of-schools.png` (`captured`) | `MainActivity` (`Guest` Tab 0) Google Map school discovery |
| `GuestListOfSchoolsFragment` | `in.thinktek.aayaa.ui.fragment.home.GuestListOfSchoolsFragment` | `guest-list-of-schools.png` (`captured`) | `MainActivity` (`Guest` Tab 1) proximity-sorted list + stream/course filter (`Getting your position...` dialog visible before location grant) |
| `SchoolActivity` (17-tab host) | `in.thinktek.aayaa.ui.activity.viewpager.SchoolActivity` | Tabs 2–16 (`captured`) | `ViewPagerSchoolAdapter` host for Prime & Guest school microsites |
| ↳ Tab 0: `NoticesMyFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.NoticesMyFragment` | `runtime_crash_legacy` | `NoticeMySubItem.bindViewHolder:93` NPE (`CardView.getVisibility()` on null view) |
| ↳ Tab 1: `GuestSchoolHomeFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolHomeFragment` | `runtime_crash_legacy` | ViewPager offscreen preload of adjacent Tab 0 (`NoticesMyFragment`) triggers `NoticeMySubItem:93` NPE |
| ↳ Tab 2: `GuestSchoolFoundersFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolFoundersFragment` | `school-tab-02-founders.png` (`captured`) | Founder profiles & founder messages |
| ↳ Tab 3: `GuestSchoolPrincipalsFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolPrincipalsFragment` | `school-tab-03-principal.png` (`captured`) | Principal & leadership profiles |
| ↳ Tab 4: `GuestSchoolTeachersFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolTeachersFragment` | `school-tab-04-teachers.png` (`captured`) | Public faculty showcase |
| ↳ Tab 5: `GuestSchoolStaffFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolStaffFragment` | `school-tab-05-staff.png` (`captured`) | Support staff directory showcase |
| ↳ Tab 6: `GuestSchoolAlumniFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolAlumniFragment` | `school-tab-06-alumni.png` (`captured`) | Featured alumni profiles |
| ↳ Tab 7: `GuestSchoolCoursesOfferedFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolCoursesOfferedFragment` | `school-tab-07-courses.png` (`captured`) | Courses, base fee, tax & installment breakdowns |
| ↳ Tab 8: `NewsSchoolNewsViewFragment` | `in.thinktek.aayaa.ui.fragment.social.NewsSchoolNewsViewFragment` | `school-tab-08-news.png` (`captured`) | School-scoped campus news feed |
| ↳ Tab 9: `EnquiriesMySchoolFragment` | `in.thinktek.aayaa.ui.fragment.enquiries.EnquiriesMySchoolFragment` | `school-tab-09-enquiries.png` (`captured`) | Admissions & public enquiry threads for this school |
| ↳ Tab 10: `GuestSchoolContactPageFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolContactPageFragment` | `school-tab-10-contact.png` (`captured`) | Phone, email, website & office contact entries |
| ↳ Tab 11: `GuestSchoolLocationFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolLocationFragment` | `school-tab-11-location.png` (`captured`) | School campus map pin & Directions FAB |
| ↳ Tab 12: `GuestSchoolResultsFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolResultsFragment` | `school-tab-12-results.png` (`captured`) | Board & competitive exam highlights |
| ↳ Tab 13: `GuestSchoolVacanciesFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolVacanciesFragment` | `school-tab-13-vacancies.png` (`captured`) | School-scoped teacher/staff job vacancies (`vacancy/listOfVacanciesNearMe`) |
| ↳ Tab 14: `GuestSchoolReviewsFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolReviewsFragment` | `school-tab-14-reviews.png` (`captured`) | Parent, student & alumni ratings and reviews |
| ↳ Tab 15: `GuestSchoolGalleryFragment` | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolGalleryFragment` | `school-tab-15-gallery.png` (`captured`) | Campus photo gallery stream |
| ↳ Tab 16: `DiscussFragment` (`guestschool`) | `in.thinktek.aayaa.ui.fragment.social.discuss.DiscussFragment` | `school-tab-16-discussions.png` (`captured`) | Public Q&A / polls (`DiscussFragment.newInstance("guestschool", ID)`) |
| `UpdateEditViewSchoolActivity` | `in.thinktek.aayaa.ui.activity.createEditView.UpdateEditViewSchoolActivity` | `update-edit-view-school.png` (`captured`) | Prime/Guest institute master profile & GPS geofence editor |
| `CreateEditViewGuestSchoolHomeActivity` | `in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolHomeActivity` | `runtime_crash_legacy` | Calls `setViews(this)` before intent/API hydration while `title`/`description`/`image` are `null` -> NPE at `:962` |
| `CreateEditViewGuestSchoolFounderActivity` | `in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolFounderActivity` | `runtime_crash_legacy` | Calls `setViews(this)` before intent/API hydration while `name`/`title`/`description`/`foundersMessage`/`image` are `null` -> NPE at `:1037` |
| `CreateEditViewGuestSchoolPrincipalActivity` | `in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolPrincipalActivity` | `create-edit-guest-school-principal.png` (`captured`) | Principal microsite entry editor |
| `CreateEditViewGuestSchoolTeacherActivity` | `in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolTeacherActivity` | `create-edit-guest-school-teacher.png` (`captured`) | Teacher showcase entry editor |
| `CreateEditViewGuestSchoolStaffActivity` | `in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolStaffActivity` | `create-edit-guest-school-staff.png` (`captured`) | Staff showcase entry editor |
| `CreateEditViewGuestSchoolAlumniActivity` | `in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolAlumniActivity` | `create-edit-guest-school-alumni.png` (`captured`) | Featured alumnus microsite entry editor |
| `CreateEditViewGuestSchoolCoursesOfferedActivity` | `in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolCoursesOfferedActivity` | `create-edit-guest-school-courses.png` (`captured`) | Course fee, tax & installment plan editor |
| `CreateEditViewGuestSchoolGalleryImageActivity` | `in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolGalleryImageActivity` | `runtime_crash_legacy` | `InflateException` at layout line #165 (`TextInputEditText` unqualified -> `ClassNotFoundException: android.view.TextInputEditText`) |
| `CreateEditViewGuestSchoolReviewActivity` | `in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolReviewActivity` | `create-edit-guest-school-review.png` (`captured`) | Verified review & star-rating submission/edit screen |
| `CreateEditViewGuestSchoolContactPageActivity` | `in.thinktek.aayaa.ui.activity.createEditView.guestSchool.CreateEditViewGuestSchoolContactPageActivity` | `runtime_crash_legacy` | Calls `setViews(this)` before intent/API hydration while `title`/`description`/`contactType` are `null` -> NPE at `:995` |

---

## 1. Guest Discovery (`MainActivity` Tabs 0–1 for `Guest`)

### 1.1 `GuestMapOfSchoolsFragment` & `GuestListOfSchoolsFragment`
1. **Screen ID & FQCN:** `28-guest-school-microsites/guest-map-of-schools` (`in.thinktek.aayaa.ui.fragment.home.GuestMapOfSchoolsFragment`) & `28-guest-school-microsites/guest-list-of-schools` (`in.thinktek.aayaa.ui.fragment.home.GuestListOfSchoolsFragment`)
   - **Screenshots:** `marketing/screenshots/android-atlas/28-guest-school-microsites/guest-map-of-schools.png`, `guest-list-of-schools.png` (`capture_status: captured`)
2. **Purpose & Navigation Path:** Entry discovery surface for unauthenticated/registered `Guest` accounts (`MainActivity` Tabs 0 and 1 via `ViewPagerMainActivityAdapter`), letting parents and prospective teachers locate Prime and Guest institutes by GPS proximity, stream, and course. Tapping any marker info-window or school card opens `SchoolActivity` with `GUEST_SCHOOL_ID`, `SCHOOL_ID`, and `IS_PRIME` set.
3. **11-Role + Staff-Tier Permissions Matrix:**

| Role / Tier | Visible / Accessible? | Capabilities |
|---|---|---|
| `Main` (Super Admin) | Hidden in main tabs (`ManageSchools` instead; `GoogleSchoolsFragment` on Tab 2) | Super Admin uses `ManageSchools` & `GoogleSchoolsFragment` |
| `SchoolAdmin` | Via Drawer -> `Schools` / `School Microsite` | Can browse directory and open own `SchoolActivity` |
| `Trustee`, `Principal`, `Teacher` (`TeacherTypeA`/`TeacherTypeB`), `Staff` (`StaffTypeA`..`D`), `Guardian` (`GuardianTypeA`/`B`), `Student` (`Male/Female Sr/Jr`), `ExStudent` (`Male/Female`) | Not in default `MainActivity` tabs (Prime users jump to `SchoolActivity` for their own school) | Read-only via `SchoolActivity` |
| `Guest` | **Primary (`MainActivity` Tabs 0–1)** | Browse map pins & proximity list, filter by stream/course (`#fab_button_1`), open `SchoolActivity` |

4. **Full UI Anatomy, Forms, Validation & Dialogs:**
   - **Map (`fragment_guest_map_schools`):** Full-bleed Google `SupportMapFragment`, floating Filter FAB (`#fab_button_1` + badge `#text_view_filter_tag`), GPS/location modal (`Getting your position...`).
   - **List (`fragment_guest_list_of_schools`):** Sticky stream group header (`TEACHING`), `RecyclerView` rows displaying circular school monogram (`SPS`, `RTS`, `MJS`) with Prime star badge, school title, course/board subtitle (`CBSE K-12`, `Pre-Primary`), address, green distance pill (`1.2 km`), and `#fab_button_1` stream/course filter dialog (`All` badge).
   - **Dialog:** `ProgressDialog` (`Getting your position...`) and stream/course picker `AlertDialog`.
5. **Exact Legacy API Endpoint, `@SerializedName` Contract & MySQL Tables:**
   - **Endpoint:** `POST school/listOfSchools`
   - **Request params:** `user_id`, `user_prime_id`, `user_account_id`, `user_sub_account_type`, `public_api_token`, `is_prime`, `is_compressed`, `school_id`, `type` (`"map"` / `"list"`), `user_lat`, `user_lan`, `stream_id`, `course_id`
   - **`GuestListOfSchoolsObjectModel`:** `list_of_schools` -> `List<GuestListOfSchoolsModel>`, `error`, `error_message`
   - **`GuestListOfSchoolsModel` (`@SerializedName` keys):** `1:guestSchoolId(int)`, `2:schoolHasImage(int)`, `3:schoolImage(String)`, `4:schoolAbb(String)`, `5:courseId(int)`, `6:isPrime(int)`, `7:address(String)`, `8:isCoaching(int)`, `9:schoolTitle(String)`, `a:distanceTag(String)`, `b:courseTitle(String)`, `c:schoolLat(String)`, `d:schoolLng(String)`
   - **`GuestMapOfSchoolsObjectModel` / `GuestMapOfSchoolsModel`:** `1:guestSchoolId(int)`, `2:courseId(int)`, `3:isPrime(int)`, `4:address(String)`, `5:isCoaching(int)`, `6:schoolTitle(String)`, `7:schoolLat(double)`, `8:schoolLan(double)`, `9:courseImageLink(String)` (note `c/d` `String` on list vs `7/8` `double` `schoolLat`/`schoolLan` on map!)
   - **MySQL tables:** `guest_schools`, `courses_offered_by_schools`
6. **Material 3 UX Modernization Notes:**
   - Replace blocking `ProgressDialog` ("Getting your position...") with non-blocking `LinearProgressIndicator` and an M3 `SearchBar` + `FilterChip` row (`Near Me`, `CBSE`, `Pre-Primary`, `Prime Verified`) above a toggleable List/Map split view (`SegmentedButton`).
   - Normalize `school_lat`/`school_lng` into consistent `double` ISO-JSON fields in `spec/openapi/` instead of overloading `school/listOfSchools` with `String` vs `double` response schemas.

---

## 2. `SchoolActivity` — Full 17-Tab Institute Microsite (`ViewPagerSchoolAdapter`)

**Host Activity:** `in.thinktek.aayaa.ui.activity.viewpager.SchoolActivity` (`xml=activity_base_1`, scrollable `TabLayout #tab_layout`, `ViewPager #view_pager`, `menu_just_search_white`, `NavigationView` drawer).  
**Entry & Context Switching:** Opens with `SCHOOL_ID`, `GUEST_SCHOOL_ID`, and `IS_PRIME` determining whether tabs fetch live Prime school records or public `guest_schools` CMS entries. All 17 adapter positions in `ViewPagerSchoolAdapter` are documented below.

### 2.1 Tab-by-Tab Matrix (All 17 Tabs: `0`..`16`)

| Pos | Tab Label | Fragment FQCN | Screenshot / `capture_status` | Endpoint & Primary `@SerializedName` Model | Key MySQL Tables |
|---|---|---|---|---|---|
| `0` | Notice | `in.thinktek.aayaa.ui.fragment.guestSchool.NoticesMyFragment` | `runtime_crash_legacy` (`NoticeMySubItem:93` NPE) | `POST notice/listOfMyNotices` (`NoticesMyObjectModel` / `NoticesMyModel`) | `notice`, `notice_prime_users`, `guest_schools` |
| `1` | School (Home) | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolHomeFragment` | `runtime_crash_legacy` (ViewPager preloads Tab 0 -> NPE) | `POST school/homeOfSchool` (`GuestSchoolHomeObjectModel` / `GuestSchoolHomeModel`) | `guest_schools`, `guest_school_home` |
| `2` | Founders | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolFoundersFragment` | `school-tab-02-founders.png` (`captured`) | `POST school/foundersOfSchool` (`GuestSchoolFounderObjectModel` / `GuestSchoolFounderModel`) | `guest_schools`, `guest_school_founders` |
| `3` | Principal | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolPrincipalsFragment` | `school-tab-03-principal.png` (`captured`) | `POST school/principalsOfSchool` (`GuestSchoolPrincipalObjectModel` / `GuestSchoolPrincipalModel`) | `guest_schools`, `guest_school_principals` |
| `4` | Teachers | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolTeachersFragment` | `school-tab-04-teachers.png` (`captured`) | `POST school/teachersOfSchool` (`GuestSchoolTeacherObjectModel` / `GuestSchoolTeacherModel`) | `guest_schools`, `guest_school_teachers` |
| `5` | Staff | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolStaffFragment` | `school-tab-05-staff.png` (`captured`) | `POST school/staffOfSchool` (`GuestSchoolStaffObjectModel` / `GuestSchoolStaffModel`) | `guest_schools`, `guest_school_staff` |
| `6` | Alumni | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolAlumniFragment` | `school-tab-06-alumni.png` (`captured`) | `POST school/alumniOfSchool` (`GuestSchoolAlumniObjectModel` / `GuestSchoolAlumniModel`) | `guest_schools`, `guest_school_alumni` |
| `7` | Courses and Fees | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolCoursesOfferedFragment` | `school-tab-07-courses.png` (`captured`) | `POST school/coursesOfferedOfSchool` (`GuestSchoolCoursesOfferedObjectModel`) | `courses_offered_by_schools`, `fee_school` |
| `8` | News | `in.thinktek.aayaa.ui.fragment.social.NewsSchoolNewsViewFragment` | `school-tab-08-news.png` (`captured`) | `POST news/listOfSchoolNews` (`NewsSchoolObjectModel` / `NewsModel`) | `news`, `news_like_prime_users`, `news_comments_users` |
| `9` | Enquiries | `in.thinktek.aayaa.ui.fragment.enquiries.EnquiriesMySchoolFragment` | `school-tab-09-enquiries.png` (`captured`) | `POST enquiries/listOfEnquiries` (`EnquiriesObjectModel` / `EnquiriesModel`) | `enquiries`, `enquiries_prime_users` |
| `10` | Contact | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolContactPageFragment` | `school-tab-10-contact.png` (`captured`) | `POST school/contactsOfSchool` (`GuestSchoolContactObjectModel` / `GuestSchoolContactModel`) | `guest_schools`, `guest_school_contact` |
| `11` | Location | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolLocationFragment` | `school-tab-11-location.png` (`captured`) | `POST school/locationOfSchool` (`GuestSchoolLocationObjectModel` / `GuestSchoolLocationModel`) | `guest_schools` |
| `12` | Results | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolResultsFragment` | `school-tab-12-results.png` (`captured`) | `POST school/resultsOfSchool` (`GuestSchoolResultsObjectModel` / `GuestSchoolResultsModel`) | `guest_schools`, `exam_school` |
| `13` | Vacancies | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolVacanciesFragment` | `school-tab-13-vacancies.png` (`captured`) | `POST vacancy/listOfVacanciesNearMe` (`VacanciesNearMeObjectModel` / `VacanciesNearMeModel`) | `vacancy`, `guest_schools` |
| `14` | Reviews | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolReviewsFragment` | `school-tab-14-reviews.png` (`captured`) | `POST school/reviewsOfSchool` (`GuestSchoolReviewsObjectModel` / `GuestSchoolReviewsModel`) | `guest_schools`, `discuss_guest_schools` |
| `15` | Gallery | `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolGalleryFragment` | `school-tab-15-gallery.png` (`captured`) | `POST school/galleryOfSchool` (`GuestSchoolGalleryObjectModel` / `GuestSchoolGalleryModel`) | `guest_school_gallery`, `guest_schools` |
| `16` | Discussions | `in.thinktek.aayaa.ui.fragment.social.discuss.DiscussFragment` | `school-tab-16-discussions.png` (`captured`) | `POST discuss/listOfDiscuss` (`DiscussObjectModel` / `DiscussModel`) | `discuss_guest_schools`, `discuss` |

### 2.2 Detailed Tab Specifications

#### Tabs 0–1: `NoticesMyFragment` & `GuestSchoolHomeFragment`
- **Screen IDs & FQCNs:** `in.thinktek.aayaa.ui.fragment.guestSchool.NoticesMyFragment` (`capture_status: runtime_crash_legacy`), `in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolHomeFragment` (`capture_status: runtime_crash_legacy`)
- **Purpose & Navigation Path:** Tab 0 shows public school notices (only visible/useful for Prime-backed microsites or Guest notices); Tab 1 shows hero cards ("About Our Campus", vision/mission posts, campus banner photos).
- **11-Role Permissions:** Read-only for `Guest`, `Guardian`, `Student`, `ExStudent`, `Teacher`, `Staff`, `Principal`, `Trustee`; Create/Edit/Delete via `#fab_button_1` -> `CreateEditViewNoticeActivity` (Tab 0) / `CreateEditViewGuestSchoolHomeActivity` (Tab 1) for `SchoolAdmin`, `Main`, and delegated Prime managers.
- **UI Anatomy & Root Failure Cause:** Both use `fragment_template_2` (`RecyclerView #recycler_view` + `SwipeRefreshLayout` + `#fab_button_1`). `NoticeMySubItem.bindViewHolder:93` dereferences a `CardView` field that resolves to `null` on its inflated row layout, throwing `NullPointerException` whenever Tab 0 is active or preloaded by adjacent Tab 1 (`ViewPager` default `offscreenPageLimit=1`).
- **API & Models:** `notice/listOfMyNotices` (`NoticesMyObjectModel`: `notices:List<NoticesMyModel>`), `school/homeOfSchool` (`GuestSchoolHomeObjectModel`: `home:List<GuestSchoolHomeModel>` with `1:guestHomeId`, `2:title`, `3:image`, `4:description`).
- **M3 Notes:** Convert `SchoolActivity` into a single scrollable Collapsing Profile Header + compact section pills (`Overview`, `People`, `Academics & Fees`, `Campus & Gallery`, `Community`) rather than a 17-tab horizontal strip. Fix `NoticeMySubItem` view binding with null-safe Kotlin/ViewBinding or Flutter widgets.

#### Tabs 2–6: People Showcases (`Founders`, `Principal`, `Teachers`, `Staff`, `Alumni`)
- **Screenshots:** `school-tab-02-founders.png`, `school-tab-03-principal.png`, `school-tab-04-teachers.png`, `school-tab-05-staff.png`, `school-tab-06-alumni.png` (`capture_status: captured`)
- **Purpose & Navigation Path:** Publicly curated leadership, faculty, support staff, and notable alumni directories for prospective families. Row tap opens the corresponding `CreateEditViewGuestSchool*Activity` in view/edit mode; `#fab_button_1` creates a new entry (admin roles).
- **11-Role Permissions:** Read for all roles; Create/Edit/Delete restricted to `SchoolAdmin` (`IS_PRIME` owner) and `Main` (Super Admin).
- **UI Anatomy:** `fragment_template_2` (`RecyclerView` + search action `menu_just_search_white` + `#fab_button_1`). Cards display avatar monogram/photo, role subtitle, biography, and quote/message (`foundersMessage`, `principalsMessage`).
- **API & Models:** `school/foundersOfSchool`, `school/principalsOfSchool`, `school/teachersOfSchool`, `school/staffOfSchool`, `school/alumniOfSchool` using compact keyed models (`1:id`, `2:name`, `3:title`, `4:image`, `5:description`, plus `6:foundersMessage` / `principalsMessage` / `batchYear`).
- **M3 Notes:** Unify all 5 redundant people fragments/adapters into a single parameterized `PeopleShowcaseFragment(category)` backed by one M3 `ListItem` / `Card` layout with role filter chips.

#### Tab 7: `GuestSchoolCoursesOfferedFragment`
- **Screenshot:** `school-tab-07-courses.png` (`capture_status: captured`)
- **Purpose & Navigation Path:** Displays academic programs, board affiliations, tuition fees, tax breakdowns, and installment schedules for prospective admissions.
- **11-Role Permissions:** Read for all roles; `#fab_button_1` (`CreateEditViewGuestSchoolCoursesOfferedActivity`) for `SchoolAdmin`, `Main`.
- **UI Anatomy:** Sticky section headers (`MATHEMATICS SCHOOL #1`, `LAST UPDATED -2026-12-18 09:00:00`), raised white `CardView` displaying total fee, installment availability (`Has installments - Yes`, count, interval days), base fee, tax line, plan title, and program description, plus `#fab_button_1`. *(Observed fixture quirk: sandbox returned GSTIN string `27AABCS1429B1Z5` in numeric fee fields, visible cleanly in card rows.)*
- **API & Models:** `POST school/coursesOfferedOfSchool` (`GuestSchoolCoursesOfferedObjectModel` -> `courses_offered`). Tables: `courses_offered_by_schools`, `fee_school`.
- **M3 Notes:** Format monetary fee breakdown in an M3 `DataTable` / two-column key-value card with currency prefix (`₹`) and expandable installment schedule accordion.

#### Tabs 8–9: `NewsSchoolNewsViewFragment` & `EnquiriesMySchoolFragment`
- **Screenshots:** `school-tab-08-news.png`, `school-tab-09-enquiries.png` (`capture_status: captured`)
- **Purpose & Navigation Path:** Tab 8 shows public campus news bulletins; Tab 9 displays the user's open/closed enquiry threads with this school (or all incoming school enquiries for `SchoolAdmin`), linking into `EnquiryChatActivity` (Domain 27) and `CreateEditViewEnquiryActivity`.
- **11-Role Permissions:** All roles read News; `Guest`, `Guardian`, `ExStudent`, `Teacher`, `Staff` create/view their own enquiries; `SchoolAdmin` / `Principal` manage incoming school enquiries.
- **API & Models:** `news/listOfSchoolNews`, `enquiries/listOfEnquiries` (`type="school"`). Tables: `news`, `enquiries`, `enquiries_prime_users`.
- **M3 Notes:** Add an explicit `"Ask Admissions"` M3 Extended FAB on Tab 9 for `Guest` users instead of an unlabeled `+` circle.

#### Tabs 10–11: `GuestSchoolContactPageFragment` & `GuestSchoolLocationFragment`
- **Screenshots:** `school-tab-10-contact.png`, `school-tab-11-location.png` (`capture_status: captured`)
- **Purpose & Navigation Path:** Tab 10 lists admissions office phone numbers, email aliases, websites, and hours; Tab 11 renders the campus boundary/marker on Google Maps with `#fab_directions` launching external Maps turn-by-turn intent.
- **11-Role Permissions:** Public read for all roles; `#fab_button_1` (`CreateEditViewGuestSchoolContactPageActivity`) and campus lat/lng editing (`UpdateEditViewSchoolActivity`) for `SchoolAdmin`, `Main`.
- **API & Models:** `school/contactsOfSchool` (`GuestSchoolContactObjectModel`: `1:guestContactId`, `2:name`, `3:type`, `4:description`), `school/locationOfSchool` (`GuestSchoolLocationObjectModel`: `location`).
- **M3 Notes:** Make phone numbers, email addresses, and street address single-tap `AssistChip` actions (`Call`, `Email`, `Directions`) directly inside a unified "Overview & Contact" tab.

#### Tabs 12–14: `GuestSchoolResultsFragment`, `GuestSchoolVacanciesFragment`, `GuestSchoolReviewsFragment`
- **Screenshots:** `school-tab-12-results.png`, `school-tab-13-vacancies.png`, `school-tab-14-reviews.png` (`capture_status: captured`)
- **Purpose & Navigation Path:** Tab 12 displays board/competitive exam highlights; Tab 13 displays open teaching/staff jobs at this school (`VacanciesNearMeModel` with school address, experience tag, reply count, hourly/salary pay, and posted timestamp); Tab 14 displays star ratings and parent/alumni reviews (`CreateEditViewGuestSchoolReviewActivity`).
- **11-Role Permissions:** All roles read Results & Vacancies; `SchoolAdmin` manages Results/Vacancies; `Guest`/`Guardian`/`ExStudent` submit Reviews via `#fab_button_1` on Tab 14.
- **M3 Notes:** Unify Vacancies cards with Domain 23's job cards (`MaterialCardView` + distance/pay pills), and isolate tab fetch failures to per-tab `UiState.Error` cards so one malformed payload cannot crash adjacent ViewPager tabs.

#### Tabs 15–16: `GuestSchoolGalleryFragment` & `DiscussFragment` (`guestschool`)
- **Screenshots:** `school-tab-15-gallery.png`, `school-tab-16-discussions.png` (`capture_status: captured`)
- **Purpose & Navigation Path:** Tab 15 displays curated campus photography; Tab 16 (`DiscussFragment.newInstance("guestschool", ID)`) embeds school-level public Q&A, checklists/polls (shown with interactive checkboxes, `Show Results`, `Teacher's answer`, heart/star/comment counters, delete icon, and `#fab_button_1`).
- **11-Role Permissions:** All roles view Gallery & Discussions, react, and vote/comment on Discussions; `SchoolAdmin`/`Main` add/delete Gallery items; `SchoolAdmin`/`Principal`/`Teachers` post & moderate Discussion topics.
- **API & Models:** `school/galleryOfSchool` (`GuestSchoolGalleryObjectModel`), `discuss/listOfDiscuss` (`DiscussObjectModel`). Tables: `guest_school_gallery`, `discuss_guest_schools`.
- **M3 Notes:** Replace static full-width card lists on Gallery with a 2-column M3 responsive photo grid (`RecyclerView` / `LazyVerticalStaggeredGrid`) supporting pinch-to-zoom lightbox preview; replace `Lorem ipsum` fallback checklist items with real poll option strings.

---

## 3. Institute Profile & Guest School CMS Editors

### 3.1 `UpdateEditViewSchoolActivity`
1. **Screen ID & FQCN:** `28-guest-school-microsites/update-edit-view-school` (`in.thinktek.aayaa.ui.activity.createEditView.UpdateEditViewSchoolActivity`)
   - **Screenshot:** `marketing/screenshots/android-atlas/28-guest-school-microsites/update-edit-view-school.png` (`capture_status: captured`)
2. **Purpose & Navigation Path:** Master institute settings & geofence boundary editor opened from Drawer -> `School Settings` or `SchoolActivity` options menu (`menu_update_school`).
3. **11-Role Permissions:** `SchoolAdmin` (own school edit), `Trustee` / `Principal` (read/view), `Main` (create/edit via `ManageSchools`); hidden from `Teacher`, `Staff`, `Guardian`, `Student`, `ExStudent`, `Guest`.
4. **UI Anatomy & Forms:** Vertical `ScrollView` of `CardView` sections:
   - Logo image checkbox (`#check_box_has_image`) & picker
   - Core metadata: `Is coaching` (`#check_box_is_coaching`), `Institute title` (`150` chars), `Institute abbreviation` (`3` chars, e.g. `SPS`), `Institute description`, phone, website, postal address, `Principal`, `Vice Principal`, `School doctor name` & emergency phone
   - GPS geofence coordinate matrix (`Center` + 4 polygon corners `P1`..`P4`, each with `Lat`, `Lan` decimal `EditText` and live `Record` button)
   - Overlapping bottom FAB cluster: `#fab_edit` (pencil toggle, left), `#fab_send` (submit, bottom right), and `#fab_note` / notification bell mute toggle above `#fab_send`.
5. **API & MySQL Tables:** `POST school/getIndividualSchool`, `POST school/updateSchool` (`IndividualSchoolObjectModel`, `ResponseObjectModel`). Tables: `guest_schools`, `school_details`.
6. **M3 Notes:** Move `Record` GPS corners onto an interactive map polygon vertex editor; eliminate the overlapping red bell + yellow send FAB collision in the bottom-right corner (`Scaffold` `TopAppBar` action + single primary `Save` button).

### 3.2 `CreateEditViewGuestSchool*Activity` (10 CMS Form Screens)
All 10 editors sit under `in.thinktek.aayaa.ui.activity.createEditView.guestSchool.*` and share `type` (`"create"` / `"edit"` / `"view"`), `fabEdit` + `fabSend` pattern, `checkBoxDelete` soft-delete confirmation, `createdBy` attribution card, and `menu_template`:

| Form Activity | Screenshot / `capture_status` | Widgets & Extra Keys | API Endpoints & `@SerializedName` |
|---|---|---|---|
| `CreateEditViewGuestSchoolHomeActivity` | `runtime_crash_legacy` (`:962` NPE) | `title`, `description`, square `imageView`; extra `guest_home_id` | `school/getIndividualGuestSchoolHome`, `school/createUpdateGuestSchoolHome` (`IndividualGuestSchoolHomeObjectModel`) |
| `CreateEditViewGuestSchoolFounderActivity` | `runtime_crash_legacy` (`:1037` NPE) | `name`, `title`, `description`, `founder_message`, `image`; extra `guest_founder_id` | `school/getIndividualGuestSchoolFounder`, `school/createUpdateGuestSchoolFounder` (`IndividualGuestSchoolFounderObjectModel`) |
| `CreateEditViewGuestSchoolPrincipalActivity` | `create-edit-guest-school-principal.png` (`captured`) | `name`, `title`, `description`, `principal_message`, `image`; extra `guest_principal_id` | `school/getIndividualGuestSchoolPrincipal`, `school/createUpdateGuestSchoolPrincipal` |
| `CreateEditViewGuestSchoolTeacherActivity` | `create-edit-guest-school-teacher.png` (`captured`) | `name`, `title`, `description`, `subject_tag`, `image`; extra `guest_teacher_id` | `school/getIndividualGuestSchoolTeacher`, `school/createUpdateGuestSchoolTeacher` |
| `CreateEditViewGuestSchoolStaffActivity` | `create-edit-guest-school-staff.png` (`captured`) | `name`, `title`, `description`, `department_tag`, `image`; extra `guest_staff_id` | `school/getIndividualGuestSchoolStaff`, `school/createUpdateGuestSchoolStaff` |
| `CreateEditViewGuestSchoolAlumniActivity` | `create-edit-guest-school-alumni.png` (`captured`) | `name`, `title`, `description`, `batch_year`, `image`; extra `guest_alumni_id` | `school/getIndividualGuestSchoolAlumni`, `school/createUpdateGuestSchoolAlumni` |
| `CreateEditViewGuestSchoolCoursesOfferedActivity` | `create-edit-guest-school-courses.png` (`captured`) | `button_select_course`, `edit_text_title`, `edit_text_description`, `edit_text_base_fee`, `edit_text_tax_rate`, `edit_text_tax_title`, `check_box_has_installments`, `edit_text_number_of_installments`, `edit_text_days_between_installments`; extra `course_offered_id` | `school/getIndividualCourseOffered`, `school/createUpdateCourseOffered` (`IndividualCourseOfferedObjectModel`) |
| `CreateEditViewGuestSchoolGalleryImageActivity` | `runtime_crash_legacy` (`InflateException` line #165 `android.view.TextInputEditText`) | `imageView`, `edit_text_title`, `edit_text_description`, `check_box_delete`; extra `guest_school_gallery_id` | `school/getIndividualGuestSchoolGalleryImage`, `school/createUpdateGuestSchoolGalleryImage` |
| `CreateEditViewGuestSchoolReviewActivity` | `create-edit-guest-school-review.png` (`captured`) | `RatingBar #rating_bar`, `edit_text_title`, `edit_text_description`, `check_box_delete`; extra `guest_review_id` | `school/getIndividualGuestSchoolReview`, `school/createUpdateGuestSchoolReview` (`IndividualGuestSchoolReviewObjectModel`) |
| `CreateEditViewGuestSchoolContactPageActivity` | `runtime_crash_legacy` (`:995` NPE) | `Spinner #spinner_contact_type` (`Phone`, `Email`, `Website`, `Address`), `edit_text_title`, `edit_text_description`; extra `guest_contact_id` | `school/getIndividualGuestSchoolContact`, `school/createUpdateGuestSchoolContact` (`IndividualGuestSchoolContactObjectModel`) |

**Shared M3 Modernization Notes for Guest School CMS:**
- Consolidate the 4 identical profile CMS activities (`Founder`, `Principal`, `Teacher`, `Staff`, plus `Alumni`) into a single parameterized M3 form screen driven by schema metadata.
- Always initialize intent-backed String fields to `""` before calling `setViews()` (fixes the 3 NPE crashes in `Home`, `Founder`, and `ContactPage`), and qualify `com.google.android.material.textfield.TextInputEditText` in `activity_create_edit_view_guest_school_gallery_image.xml`.
- Replace dual `fabEdit` + `fabSend` lock/unlock toggle with an M3 `TopAppBar` `Edit` action that transforms into `Save` + `Delete` overflow menu.
