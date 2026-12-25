# Bucket 9 Blueprint — Microsites, Transit & Super-Admin (School Discovery, Public Microsites, Bus Fleet, Infirmary & SaaS Console)

> **Design System:** [DESIGN.md](../../DESIGN.md) (v1.1, Approved)
> **Atlas Sources:** `28-guest-school-microsites.md` (12 Activities, 15 Fragments, 24 PNGs) + `29-bus-fleet-location-and-medical.md` (10 Activities, 3 Fragments, 14 PNGs) + `30-super-admin-console.md` (14 Activities, 14 Fragments, 24 PNGs) — total `62` PNGs.
> **Status:** v1.1 — Approved (All 10 Buckets Complete)
> **Coverage Check:** `36 / 36` Activities + `32 / 32` Fragments = `68 / 68` classes (`100%`). *(Shared `SchoolActivity` tabs are mapped in Bucket 1 `NoticesMyFragment` and Bucket 8 `NewsSchoolNewsViewFragment`, `EnquiriesMySchoolFragment`, and `DiscussFragment`.)*

---

## 1. JIT Screen Consolidation Map (`36 Activities + 32 Fragments` -> `4 URL-Synced Views`)

Legacy Android scattered public school microsites, bus safety, medical emergencies, and SaaS operations across 68 classes, 6 crash defects (`NoticeMySubItem:93`, `Home:962`, `Founder:1037`, `ContactPage:995`, `GalleryImage:165` `InflateException`, `SchoolStructureSchoolBusSimpleItem:166`), an unused Sydney `MapsActivity` template, a `ViewPagerMedicalEmergencyListAdapter` bug showing `Students` on the `Staff` tab, a 70-widget tenant mega-form storing plaintext DB/SSH passwords, 70+ raw billing fields, and in-app APM screens inside the client APK. Aya consolidates them into **4 URL-synced workspace routes** inside the persistent rail/sidebar (`>=600px`): **Find a School & School Page** (`/app/explore` & `/app/:role/schools`), **Buses, Bus Map & Health** (`/app/:role/transit`), **School Billing** (`/app/:role/billing`), and **`Main`-only Platform Console** (`/app/main/platform`, with `Performance` strictly web-only).

*Plain UI language rule:* Never expose internal ERP, GPS, or API terms in visible UI labels. Use **`Find a School`** (not `Guest Explorer`), **`Verified School`** (not `Aya Prime Verified Campus`), **`Edit School Page` / `Save Changes`** (never `Microsite CMS Editor (10 Sections)` or `PUT /api/v1/...`), **`School Page & Map Area`** / **`Draw Campus Area on Map` / `Pick Stop on Map`** (not `P1..P4 Lat/Lan` or `Polygon Map`), **`Buses` / `Bus Map` / `Health`** (not `Fleet` / `Locate` / `Infirmary`), **`Refresh Location`** (never dev button `Simulate / Refresh GPS Ping`), **`On the Way`** (not `in_transit`), **`Auto-clears in 24 hrs` / `Recent bus updates`** (not `24h del` / `Ping Log`), **`Search student by name`** (not `Student ID (1001)`), **`Plan Summary + Pay Now`** with **`Students & Staff`**, **`SMS Alerts`**, **`GST (18%)`** (not 70 raw metering fields), **`Unclaimed` / `Payment Due`** (not `Guest` / `Grace`), **`Follow-ups`** (not `CRM & Reminders`), **`Account Notes`** (not `Cc`), **`Performance`** (not `PREF`), **`School / Ticket`** (not `Tenant / Queue`), and **`Manufacturer`** (not `Manufacture name`).

### 1.1 `28-guest-school-microsites.md` (12 Activities + 15 Fragments = 27)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 1 | `GuestMapOfSchoolsFragment` | Fragment | `Find a School` (`/app/explore`) | **Redesigned** | List/Map split view replacing blocking `"Getting your position..."` modal. |
| 2 | `GuestListOfSchoolsFragment` | Fragment | `Find a School` (List pane) | **Fixed & Merged** | Rounds `3.6000...` km -> `3.6 km`; instant `Near Me / Board / Verified` chips. |
| 3 | `SchoolActivity` | Activity | `School Page` (`/app/:role/schools/:id`) | **Redesigned** | Collapses **17 tabs** into Collapsing Header + **5 scrollable sections**: `About | Staff | Fees | Photos | Contact`. |
| 4 | `GuestSchoolHomeFragment` | Fragment | `School Page` -> `About` | **Fixed & Merged** | Unblocked from Tab 0 `NoticeMySubItem:93` NPE preload crash. |
| 5 | `GuestSchoolFoundersFragment` | Fragment | `School Page` -> `Staff` | **Merged** | Unified parameterized people showcase with role chips. |
| 6 | `GuestSchoolPrincipalsFragment` | Fragment | `School Page` -> `Staff` | **Merged** | Same unified people showcase. |
| 7 | `GuestSchoolTeachersFragment` | Fragment | `School Page` -> `Staff` | **Merged** | Same unified people showcase. |
| 8 | `GuestSchoolStaffFragment` | Fragment | `School Page` -> `Staff` | **Merged** | Same unified people showcase. |
| 9 | `GuestSchoolAlumniFragment` | Fragment | `School Page` -> `Staff` | **Merged** | Same unified people showcase (featured opt-in alumni). |
| 10 | `GuestSchoolCoursesOfferedFragment` | Fragment | `School Page` -> `Fees` | **Fixed & Merged** | Fixes GSTIN `27AABCS1429B1Z5` & broken GST math (`₹14,160/term incl. GST: ₹12,000 + ₹2,160`). |
| 11 | `GuestSchoolContactPageFragment` | Fragment | `School Page` -> `Contact` | **Merged** | Single-tap `Call`, `Email`, `Directions`, and `Ask Admissions` CTA. |
| 12 | `GuestSchoolLocationFragment` | Fragment | `School Page` -> `Contact` | **Merged** | Interactive map pin + `Directions`. |
| 13 | `GuestSchoolResultsFragment` | Fragment | `School Page` -> `Fees` (`Results`) | **Fixed & Merged** | Removes hardcoded `93/99/98/95` overwrite; clean board result cards. |
| 14 | `GuestSchoolVacanciesFragment` | Fragment | `School Page` -> `Contact` | **Merged** | Links adult job seekers directly to Bucket 7 `Find Jobs`. |
| 15 | `GuestSchoolReviewsFragment` | Fragment | `School Page` -> `Photos` (`Reviews`) | **Merged** | Verified star ratings & parent reviews. |
| 16 | `GuestSchoolGalleryFragment` | Fragment | `School Page` -> `Photos` | **Fixed & Merged** | Real 2-column photo grid + lightbox (not `ListTile` `"Photo #id"`). |
| 17 | `UpdateEditViewSchoolActivity` | Activity | `Edit School Page` -> `About` | **Redesigned** | Replaces `P1..P4 Lat/Lan` boxes with **`Draw Campus Area on Map`** + single `Save Changes`. |
| 18 | `CreateEditViewGuestSchoolHomeActivity` | Activity | `Edit School Page` (unified sheet) | **Fixed & Merged** | **Kills `:962` pre-hydration NPE** & Flutter 1-item data-loss overwrite bug. |
| 19 | `CreateEditViewGuestSchoolFounderActivity` | Activity | `Edit School Page` -> `Staff` | **Fixed & Merged** | **Kills `:1037` pre-hydration NPE**; item-level upsert/delete. |
| 20 | `CreateEditViewGuestSchoolPrincipalActivity` | Activity | `Edit School Page` -> `Staff` | **Merged** | Unified schema-driven People editor. |
| 21 | `CreateEditViewGuestSchoolTeacherActivity` | Activity | `Edit School Page` -> `Staff` | **Merged** | Unified schema-driven People editor. |
| 22 | `CreateEditViewGuestSchoolStaffActivity` | Activity | `Edit School Page` -> `Staff` | **Merged** | Unified schema-driven People editor. |
| 23 | `CreateEditViewGuestSchoolAlumniActivity` | Activity | `Edit School Page` -> `Staff` | **Merged** | Unified schema-driven People editor. |
| 24 | `CreateEditViewGuestSchoolCoursesOfferedActivity` | Activity | `Edit School Page` -> `Fees` | **Merged** | Tabular fee & installment editor with live GST preview. |
| 25 | `CreateEditViewGuestSchoolGalleryImageActivity` | Activity | `Edit School Page` -> `Photos` | **Fixed & Merged** | **Kills `InflateException` at layout line `#165` (`TextInputEditText`).** |
| 26 | `CreateEditViewGuestSchoolReviewActivity` | Activity | `Write Review` sheet | **Merged** | Clean star-rating + note sheet (kills `"Tab 14"` copy leak). |
| 27 | `CreateEditViewGuestSchoolContactPageActivity` | Activity | `Edit School Page` -> `Contact` | **Fixed & Merged** | **Kills `:995` pre-hydration NPE.** |

### 1.2 `29-bus-fleet-location-and-medical.md` (10 Activities + 3 Fragments = 13)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 28 | `SchoolStructureSchoolBusFragment` | Fragment | `Buses` (`/app/:role/transit/fleet`) | **Fixed & Redesigned** | **Kills `SchoolStructureSchoolBusSimpleItem:166` NPE crashing Tabs 3–4.** Shows license/PUC expiry badges & route swap. |
| 29 | `SchoolStructureSchoolBusDriversFragment` | Fragment | `Buses` -> `Drivers` | **Fixed & Merged** | Unblocked by `:166` crash fix; driver compliance docs inline. |
| 30 | `SchoolBusStudentsListActivity` | Activity | `Buses` -> `Roll Call` | **Fixed & Redesigned** | Replaces aggressive red `REMOVE` buttons with overflow menu + bulk **`Mark All Boarded / Dropped`** + Undo & searchable student picker. |
| 31 | `CreateEditViewSchoolBusActivity` | Activity | `Bus Inspector` sheet | **Fixed & Merged** | **Fixes `"Manufacture name"` typo -> `"Manufacturer"`**; capacity `1..100` & compliance dates. |
| 32 | `CreateEditViewSchoolBusDriverActivity` | Activity | `Driver Inspector` sheet | **Merged** | Native date picker for license expiry + confirm delete. |
| 33 | `LocateMyChildActivity` | Activity | `Bus Alerts` (opt-in sheet) | **Fixed & Redesigned** | Replaces cold `"Child tracking feature not enabled"` alert with warm **vehicle-only opt-in consent sheet** (OFF by default, auto-clears in 24 hrs). |
| 34 | `LocateStudentListActivity` | Activity | `Bus Map` (`/app/:role/transit/locate`) | **Fixed & Merged** | Replaces blank empty canvas with `"No active bus updates right now."` + `Refresh`. |
| 35 | `LocationSchoolUsersFragment` | Fragment | `Bus Map` list pane | **Merged** | **`Recent bus updates`** grouped `Inside / Outside` campus. |
| 36 | `LocateStudentActivity` | Activity | `Bus Map` map pane | **Merged** | Last-seen timestamp + `Directions` + `Call Parent` (removes dev `"Simulate GPS"` button). |
| 37 | `MapsActivity` | Activity | — | **Retired** | Unused Android Studio Sydney sample template (`0` callers). Delete dead code. |
| 38 | `MedicalEmergencyListActivity` | Activity | `Health` (`/app/:role/transit/medical`) | **Fixed & Redesigned** | **Fixes `ViewPagerMedicalEmergencyListAdapter` always loading `Students` on `Staff` tab** & restarts; auto-focuses Blood/Allergy search (**<3s triage**). |
| 39 | `MedicalEmergencyDetailsActivity` | Activity | `Emergency Card` (Staff) | **Redesigned** | Pinned red/amber top banner (**Blood Group, Allergies, Call + Copy Phone**) — removes colliding FABs. |
| 40 | `MedicalEmergencyStudentDetailsActivity` | Activity | `Emergency Card` (Student) | **Redesigned** | **Offline-cached** banner with `"Last updated"` timestamp: **`O+ | SEVERE PEANUT ALLERGY (EpiPen in clinic)`** + **`Call Parent Now`** / **`Call School Doctor`** + **Copy phone**. |

### 1.3 `30-super-admin-console.md` (14 Activities + 14 Fragments = 28)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 41 | `ManageSchools` | Activity | `Platform` (`/app/main/platform/tenants`) | **Redesigned** | **`Main` only.** Single searchable table (`Verified | Unclaimed | Payment Due | Suspended`). |
| 42 | `ManageSchoolsGuestSchoolsFragment` | Fragment | `Platform` -> `Tenants` (`Unclaimed`) | **Merged** | Inline claim/onboard action. |
| 43 | `ManageSchoolsPrimeSchoolsFragment` | Fragment | `Platform` -> `Tenants` (`Verified`) | **Merged** | Replaces overlapping `Cc` + Call icons with clean `Account Notes` & action menu. |
| 44 | `ManageSchoolsGuestSchoolEnquiriesFragment` | Fragment | `Platform` -> `Tenants` (`Claims`) | **Merged** | Unified claim enquiry filter. |
| 45 | `CreateEditViewManageSchoolsGuestSchoolActivity` | Activity | `4-Step Onboarding Wizard` (`640px` drawer) | **Merged** | Replaces manual `P1..P4` GPS boxes with map area editor. |
| 46 | `CreateEditViewManageSchoolsPrimeSchoolActivity` | Activity | `4-Step Onboarding Wizard` (`640px` drawer) | **Merged** | Same unified wizard (`1. Info -> 2. Flags -> 3. Admin -> 4. Billing`). |
| 47 | `ManageSubscriptions` | Activity | `Platform` -> `Subscriptions` | **Redesigned** | **`Main` only.** Revenue, due countdown, and manual offline settlement (never `SchoolAdmin`!). |
| 48 | `ManageSubscriptionsClientsFragment` | Fragment | `Subscriptions` (`Clients`) | **Merged** | Clean active student/plan/due table. |
| 49 | `ManageSubscriptionsBillsFragment` | Fragment | `Subscriptions` (`Pending | Paid`) | **Merged** | Pre-payment GST Invoice PDF + settlement status. |
| 50 | `ManageSubscriptionsPlansFragment` | Fragment | `Subscriptions` (`Plans`) | **Merged** | Clean per-student/SMS pricing cards. |
| 51 | `BillingActivity` | Activity | `School Billing` (`/app/:role/billing`) | **Redesigned** | Prominent due-date banner (promoted out of `Settings` burial); `Trustee` gets read-only view. |
| 52 | `BillingCurrentPlanFragment` | Fragment | `School Billing` -> `Overview` | **Fixed & Redesigned** | **Collapses 70+ raw metering fields** into `Plan Summary + Pay Now` + **`Invoice PDF`** + collapsible `Students & Staff` / `SMS Alerts` / `GST (18%)`. |
| 53 | `MakePaymentActivity` | Activity | `SaaS Checkout Sheet` | **Fixed & Redesigned** | **Blocks `SchoolAdmin` self-settle `payment_method: "manual"` exploit!** Integer paise + server-verified idempotent checkout. |
| 54 | `CreateEditManageSubscriptionsClientActivity` | Activity | `4-Step Onboarding Wizard` (`640px` drawer) | **Fixed & Redesigned** | Splits 70+ widget scroll into 4 steps; **NEVER stores/displays plaintext private-server DB/SSH passwords!** |
| 55 | `CreateEditManageSubscriptionsBillActivity` | Activity | `Invoice Drawer` (`Main` only) | **Merged** | Integer paise + GST calculation. |
| 56 | `CreateEditManageSubscriptionsPlanActivity` | Activity | `Plan Drawer` (`Main` only) | **Merged** | Clean pricing & grace-day editor. |
| 57 | `ClientNotesActivity` | Activity | `Platform` -> `Follow-ups` | **Merged** | Unified **`Account Notes`** with `Due Today | Overdue | Done` chips. |
| 58 | `CreateEditViewClientNoteActivity` | Activity | `Add Account Note` sheet | **Merged** | Native reminder date picker + notify toggle. |
| 59 | `ClientReminderNotesFragment` | Fragment | `Follow-ups` (`Due Today`) | **Merged** | Same unified list with swipe `Mark Done`. |
| 60 | `GoogleSchoolsFragment` | Fragment | `Platform` -> `Tenants` (`Leads`) | **Merged** | Table view with 1-click `Start Onboarding` (replacing card list in `GuestMicrositeView`). |
| 61 | `ClientRequests` | Activity | `Platform` -> `Support` | **Redesigned** | Collapses **9 role tabs** into 1 priority/churn inbox (`School`, `Role`, `Urgency`, `Age`). |
| 62 | `ClientRequestsFragment` | Fragment | `Platform` -> `Support` queue | **Merged** | Direct reply thread pane + bulk assign/close. |
| 63 | `ApiActivity` | Activity | `Platform` -> `Performance` (**Web-only**) | **Fixed & Relocated** | **Fixes `PREF` typo -> `Performance`.** **Retired from client APK** (`Main`-only Web Console). |
| 64 | `ApiLogFragment` | Fragment | `Performance` -> `Logs` (Web-only) | **Merged** | Strictly `Main` Web Console (removed from `CampusOpsView`). |
| 65 | `ApiStatsFragment` | Fragment | `Performance` -> `Endpoints` (Web-only) | **Merged** | Strictly `Main` Web Console. |
| 66 | `ApiHealthFragment` | Fragment | `Performance` -> `Health` (Web-only) | **Merged** | Strictly `Main` Web Console. |
| 67 | `ApiPerformanceFragment` | Fragment | `Performance` -> `Resources` (Web-only) | **Merged** | Strictly `Main` Web Console. |
| 68 | `ApiLogViewActivity` | Activity | `Log Detail` drawer (Web-only) | **Merged** | Strictly `Main` Web Console. |

---

## 2. 11-Role + Sub-Tier RBAC Matrix (Positive Allowlist — Fail-Closed)

Covers all **27 verbatim legacy `USER_SUB_ACCOUNT_TYPE` strings** (`DESIGN.md` §5.1). **Strict fail-closed rule:** Default is **`403 Forbidden` / hidden**. *PHP prerequisite:* expose `user_sub_account_type` / permission scopes on `AuthenticatedSession` (currently `Stage4MicrositeTransitOpsService.php` checks coarse `requireRole()` only).
- **Medical PII Containment (CRITICAL):** `listMedicalEmergencies` & `getMedicalEmergencyProfile` allow ONLY `SchoolAdmin`, `Principal`, **`medical_desk`-scoped `Staff`/`StaffTypeA`/`StaffTypeB`**, **`Teacher`/`TeacherTypeA`/`TeacherTypeB` strictly for assigned classes**, and self/linked-ward read-only. **Server-side `403`** for `Guest`, `ExStudent`, `Trustee`, `StaffTypeC/D`, peer `Student`, unlinked `Guardian`, and `Main` (break-glass audit metadata only, no raw PII).
- **Vehicle-Only Bus GPS:** Live bus `lat/lng/speed` & driver phone allowed ONLY for `StaffTypeD` (Transport), `SchoolAdmin`, `Principal`, and `Guardian` whose linked ward rides that bus (`isGuardianOf`). **Server-side `403`** for `JuniorKids`, `Student`, `Teacher`, `Trustee`, `Main`, `ExStudent`, `Guest`, and unlinked `Guardian`. Reject `pingStudentLocation` from **all non-vehicle/attendant callers** (`403` for `JuniorKids`, senior `Student`, `ExStudent`, `Guest`, `Guardian`).
- **`Main`-Only Console & SaaS Integrity:** `ManageSchools`, `ManageSubscriptions`, `ClientNotes`, `ClientRequests`, and Web-only `Performance` (`ApiActivity`) are strictly **`Main`-only (`403` to all schools)**. `SchoolAdmin` pays own SaaS bill via server-verified gateway/bank reconciliation only (NEVER `payment_method: "manual"` self-settlement!).

| Role & Verbatim Legacy Sub-Types | School Page (`/schools`) | Buses & Bus Map (`/transit`) | Health / Medical PII | Billing & Platform Console |
|---|---|---|---|---|
| **1. Junior Kids** (`MaleStudentJr`, `FemaleStudentJr`) | Hidden (`403`) | **Server-side `403`** (zero GPS/pings) | **Server-side `403`** | Hidden (`403`) |
| **2. Student (Sr)** (`Student`, `MaleStudent`, `FemaleStudent`, `MaleStudentSr`, `FemaleStudentSr`) | Read public/own school page | **Server-side `403`** on live GPS/driver phone | Read-only **own** record (`student_id == auth.uid`) | Hidden (`403`) |
| **3a–3b. Teacher A/B** (`Teacher`, `TeacherTypeA`, `TeacherTypeB`) | Read school page | **Server-side `403`** on live GPS/driver phone | **Assigned classes only** (`403` on other students/staff) | Hidden (`403`) |
| **4a–4c. Guardian A–C** (`Guardian`, `GuardianTypeA`, `GuardianTypeB`, `GuardianTypeC`) | Read + submit verified review | **Linked ward's bus only** (`isGuardianOf`, opt-in consent) | **Linked ward only** (`isGuardianOf`) | Hidden (`403`) |
| **5. Generic Staff** (`Staff`) | Read school page | Hidden (`403`) | **`medical_desk`-scoped only** (else `403`) | Hidden (`403`) |
| **5a–5b. Staff Type A–B** (`StaffTypeA`, `StaffTypeB`) | Read school page | Hidden (`403`) | **`medical_desk`-scoped only** (else `403`) | Hidden (`403`) |
| **5c. Staff Type C — Accounts** (`StaffTypeC`) | Read school page | Hidden (`403`) | **Server-side `403`** | Hidden (`403`; school fees in Bucket 6) |
| **5d. Staff Type D — Operations** (`StaffTypeD`) | Read school page | **Full Buses, Roll Call & Expiry ops** | **Server-side `403`** (no medical PII!) | Hidden (`403`) |
| **6. Principal** (`Principal`) | Read oversight | Read buses & live map | Full school read-only oversight | Hidden (`403`) |
| **7. School Admin** (`SchoolAdmin`) | Full **Edit School Page** CRUD | Full Buses, Roll Call & Consent config | Full school emergency read/edit | **Own School Billing** (server-verified pay only; **NO manual self-settle**) |
| **8. Trustee** (`Trustee`) | Read oversight | **Route counts only** (`403` on live GPS/driver phone) | **Server-side `403`** | **Read-only** School Billing (`/app/trustee/billing`) |
| **9. Ex-Student** (`ExStudent`, `ExStudentMale`, `ExStudentFemale`) | Read + submit verified review | **Server-side `403`** | **Server-side `403`** | Hidden (`403`) |
| **10. Guest** (`Guest`) | Public **`Find a School`** + `Ask Admissions` | **Server-side `403`** | **Server-side `403`** | Hidden (`403`) |
| **11. Main** (`Main`) | Cross-school audit & provision | **`403`** on live child/bus GPS | **`403`** (break-glass audit metadata only) | **Exclusive Platform Console** (Tenants, Subscriptions, Follow-ups, Support, **Web-only Performance**, manual settlement) |

---

## 3. Side-by-Side 3-Platform Layout Blueprints

*Shared tokens:* `8px` grid (`4px` micro-gap), `16/12/20px` radii, max `5` font sizes, `150ms ease-out`, `minTouchTargetHeight: 52px` (including chips & dropdowns), `1` primary headline + `1` primary CTA, `<=3` data slots/row, `FontFeature.tabularFigures()`, flat master rows (`outlineVariant` dividers).

**Async State Contract (all 4 views):** Shimmer skeletons, plain Empty / Empty Search (`"No schools match your search. Try another area."` / `"No active bus updates right now."` + `Refresh`), slim non-blocking Offline top banner (**offline-cached Emergency Card stays readable with `"Last updated"` timestamp!**), `401` silent refresh -> re-auth sheet preserving draft edits, `(userId, schoolId, role, studentId)` cache wipe on sign-out, `UpdateCheck`, `503`/`UserBlocked`, warm `403`, and Error + **`Try again`** (aligned to `DESIGN.md` §4.5).

### 3.1 Mobile Compact (`<600px`) — Separate Role-Gated Views

```text
School Page (<600px):            Emergency Card (<600px):          School Billing / Main Alerts:
+----------------------------+   +----------------------------+    +----------------------------+
|<- Sunrise Public    [Share]|   |<- Emergency · Aarav S. (5A)|    | [Sunrise v]     [Bell](Av) |
+----------------------------+   +----------------------------+    | School Billing             |
|[SPS] CBSE · 4.8★ · 1.2k std|   |[!] O+ · PEANUT ALLERGY     |    | Aya Pro · Due 4 Jan (14d)  |
|[   Ask Admissions (52px)  ]|   |    EpiPen in clinic        |    | ₹48,000.00   [Invoice PDF] |
|(Call) (Directions) (Site)  |   |    Last updated 9:05 AM    |    | [    Pay Now (52px CTA)  ] |
|About|Staff|Fees|Photos|Cont|   |[Call Parent · Meera (52px)]|    |----------------------------|
|> Tuition ₹14,160/term incl.|   |[Call School Doctor  (52px)]|    | > Students & Staff (312)   |
|> Results 96% Avg · 2026    |   +----------------------------+    | > SMS Alerts   · GST (18%) |
+----------------------------+   (Bus B2 · Live is separate)       +----------------------------+
```

- **Mobile `Bus B2 · Live` (separate from Emergency Card so `StaffTypeD`/`medical_desk` stay isolated):** Live route map + `Stop 4 · On the Way`.
- **Warm Bus Consent Sheet (`52px` buttons):** *"Only you and authorized school staff can see pickup alerts — bus location only, never your child's phone. Auto-clears in 24 hrs. Pause anytime."* Buttons: **`Turn On Bus Alerts`** / **`Not Now`**.
- **Mobile `Main` Alerts Feed (`<=3` slots/row):** Calm list of `Due Today` Follow-ups + high-urgency support tickets (`School · Issue · Age`). 70-field provisioning & API `Performance` stay **Web/Desktop-only**.

### 3.2 Web Medium (`600–1199px`) — WhatsApp Web 2-Pane Split

*Persistent `72px` compact icon-only `NavigationRail`. Strictly 2-pane via `LayoutBuilder >= 720px` (`>=792px` viewport; `300–340px` flat master + fluid detail; never 3rd column `<1440px`). `640px` Onboarding & School Page drawers keep the rail.*

**Deep-Link URL Contracts** *(disambiguate `guestSchoolId` vs `schoolId`; preserve `&student=<id>` strictly for Guardian ward context; `Back` clears `:id`/sheet)*:
- Guest: `/app/explore/:guestSchoolId?section=about|staff|fees|photos|contact&city=&q=`
- Schools: `/app/:role/schools/:schoolId?section=&sheet=edit|review|enquiry`
- Buses & Health: `/app/:role/transit/:tab(fleet|drivers|roll-call|locate|medical)/:id?school=<id>[&student=<id>&q=&filter=&sheet=]`
- Billing & Platform: **`/app/:role/billing/:tab(overview|pending|paid)/:billId?school=<id>`** (supports `SchoolAdmin` + `Trustee` read-only) & `Main`-only `/app/main/platform/:module(tenants|subscriptions|follow-ups|support|performance)/:id?filter=&q=&sheet=`

**Keyboard Shortcuts** *(`1–5` global rail only; suppressed inside `EditableText`)*: `Cmd/Ctrl+K` palette, `/` search (**auto-focused on Health/Infirmary open for `<3s` triage!**), `j/k` or `↑/↓` row nav, `Space` bulk-select (8-bus roll call & Ops tables), `Enter` open, `Esc` close sheet or clear selection.

### 3.3 Desktop Expanded (`>=1200px`) — Buses, School Page & Control Tower

*Persistent collapsible `248↔64px` `AyaDesktopSidebar` (`Cmd/Ctrl+B`). Fluid `maxWidth: null`. Strictly 2-pane on `1200–1439px` (inspector replaces right pane; `Esc` restores; preserve scroll/selection across `Cmd/Ctrl+B` `2↔3` pane toggle). **3-pane (`220px` + `>=560px` + `360px`) opens ONLY at `>=1440px`** (or `>=1256px` with collapsed `64px` sidebar).*

**A. Buses, Roll Call & Health Station** *(`StaffTypeD` sees Buses/Drivers/Roll Call only — Health/Medical hidden `403`; bulk `Mark All Boarded / Dropped` + Undo + Compliance Expiry & Route Swap inspector; Nurse gets `<3s` Emergency Card with **Copy phone number** beside `tel:` + clinic-visit log `B9-4`)*
```text
+------+------------+----------------------------+-------------------------+
|248/64|Buses/Health| Map + Roster/Dir (>=560)   | Inspector (360px)       |
|      |Buses|Health| 40% Live Bus Route Map     | RED: O+ | PEANUT ALLERGY|
|      |• B2  [Live]|----------------------------| EpiPen · Last upd 9:05  |
|      |• B4  [Idle]| 60% Roll Call / Health     | [Call Parent][Copy #]   |
|      |Blood|Allrgy| [Mark All Boarded · Undo]  | (or Bus Expiry/Swap)    |
+------+------------+----------------------------+-------------------------+
```

**B. School Page & Map Area Studio** *(and separate 2-pane **School Billing**: Invoice list + inline **GST Invoice PDF preview** + `Pay Now`)*
```text
+------+------------+----------------------------+-------------------------+
|248/64|5 Sections  | School Page & Map Area>=560| Live Preview (360px)    |
|      |1. About    | Structured Form + Draggable| Mobile / Web Card       |
|      |2. Staff    | Draw Campus Area on Map    | Instant Diff + Publish  |
|      |3. Fees&Res | Tabular Fee / Installment  | /app/explore/:schoolId  |
|      |4. Photos   | 2-Col Grid + Attachments   |                         |
+------+------------+----------------------------+-------------------------+
```

**C. Founder (`Main`) SaaS Control Tower** *(4-Step Onboarding Wizard opens in a **`640px` drawer** — never squished into `360px`! Includes bulk Support/Follow-up actions & Web-only `Performance` log drawer filters)*
```text
+------+------------+----------------------------+-------------------------+
|248/64|Tower (220) | Unified Ops Table (>=560)  | School / Ticket (360px) |
|      |Tenants/Bill|[Verified|Unclmd|Due|Susp]  | Quick Actions / Notes   |
|      |Follow-ups  | School|Plan|Stdnts|Due ₹   | [+ Open 640px Wizard]   |
|      |Support (15)| Urgency|School|Role|Age    | Reply / Bulk Assign     |
|      |Performance | Web-only Latency & Errors  | (no plaintext pass)     |
+------+------------+----------------------------+-------------------------+
```

---

## 4. Safety, Medical PII, Billing Integrity & Data Hygiene Contract

1. **Zero Passive Child-Device GPS & Strict Consent:** Bus tracking uses **vehicle/attendant GPS only** (zero continuous background child-device GPS, zero `junior_kids` pings). Require school + guardian opt-in (OFF by default, auto-clears in 24 hrs). Delete `"Simulate / Refresh GPS Ping"` dev button (`transit_map_view.dart:1103`). Zero child camera biometrics; zero consumer Gemini API on under-18 flows.
2. **Strict Medical PII Isolation:** Positive allowlist on `listMedicalEmergencies` & `getMedicalEmergencyProfile` (`403` for `Guest`, `ExStudent`, `Trustee`, `StaffTypeC/D`, peer `Student`, unlinked `Guardian`, `Main`); Teachers scoped strictly to assigned classes; fix mock medical RBAC (`mock_microsite_transit_api.dart:1705–1778`).
3. **SaaS Billing & Super-Admin Security:** Block `SchoolAdmin` from `payment_method: "manual"` self-settlement (`Stage3FinancePayrollService.php:2734`); require server/bank verification on UTR & integer paise math + `Idempotency-Key`; **never store/return plaintext private-server DB/SSH passwords**; restrict `Performance` (`ApiActivity`)/diagnostics strictly to `Main`-only Web Console (remove from client APK & `CampusOpsView`).
4. **CMS Data-Loss, Fallback & Runtime Hygiene:** Fix 1-item soft-delete overwrite bug in `guest_microsite_view.dart:1412–1681` + `Stage4MicrositeTransitOpsService.php:650, 675` (item-level upsert/delete; remove hardcoded `93/99/98/95` results); ban all `?? 1` / `?? 106` / `1001` / `1002` fallbacks; confirm dialogs on bus/driver/stop/student deletes; fix `schoolId` vs `guestSchoolId` conflation (`guest_explorer_view.dart:179, 316`); delete dead `MapsActivity` & silent `Mock*Api` production fallbacks.

---

## 5. Concrete Delta vs. Current `stacks/flutter/` & `stacks/backend/php/`

| File | Current Issue / Gap | Required Change After Approval |
|---|---|---|
| `stacks/backend/php/src/Service/Stage4MicrositeTransitOpsService.php` | Bus GPS + driver PII leaked to all roles (`L1189–1224, 3217–3224`); `updateStudentLocationConsent` lacks school co-consent (`L1634–1660`); `pingStudentLocation` accepts `junior_kids` GPS pings (`L1787`); **full-school medical PII dump** (`L1972–2004, 2066`) & overbroad teacher/staff scope (`L2026, 2076`); APM exposed to tenants (`L2888–2950`); 1-item CMS soft-delete (`L650, 675`); `?? 106` (`L636`). | Expose sub-roles on `AuthenticatedSession`; vehicle-only GPS allowlist; ban non-vehicle/`junior_kids` pings + dual consent; strict Medical PII allowlist; `Main`-only Web `Performance`; item-level CMS upsert/delete; remove `?? 106`. |
| `stacks/backend/php/src/Service/Stage3FinancePayrollService.php` | Free-SaaS exploit: `school_admin` self-settles via `payment_method: "manual"` (`L2734`), trusts client 12-digit UTR (`L2731`), uses `float` money/`tax_rate` (`L2612, 2615, 2669–2671`). | Block `SchoolAdmin` manual self-settle; server-verified UTR/gateway + integer paise + `Idempotency-Key`. |
| `lib/core/microsite_transit/mock_microsite_transit_api.dart` | `getMedicalProfile`/`upsertMedicalProfile` omit RBAC (`L1705–1715, 1736–1778`); `?? 1` / `106` fallbacks (`L1231, 1241, 1268, 1478, 1543, 1683, 1703, 1844, 1867, 1938, 1971`). | Mirror strict Medical PII RBAC; delete hardcoded fallbacks. |
| `lib/features/microsite/guest_microsite_view.dart` & `guest_microsite_view_model.dart` | Silent mocks (`L57–61`); `?? 1` (`vm:18`); 14 wrapped chips (`L163–238`); fixed `300px` map (`L876`); `pushNamed` drops rail (`L850, 953`); **1-item CMS overwrite & hardcoded `93/99/98/95`** (`L1412–1415, 1601–1681`, `95` at `L1666`); leaks `PUT /api/v1/...` (`L1435`). | 5-section School Page + live preview + map area + item-level CRUD; remove mocks, `?? 1` & raw endpoint text. |
| `lib/features/transit_map/transit_map_view.dart` & `transit_map_view_model.dart` | Silent mocks (`L57–61`); `physicalSize` (`L86–108`); `SizedBox(height: 760)` (`L424`); unconfirmed deletes (`L560, 709, 781, 853`); **dev `"Simulate / Refresh GPS Ping"`** (`L1103`, `vm:592–607`); hardcoded `1001/1002` & `?? 1` (`vm:138–149, 547`); missing Health/Infirmary & roll call. | Remove dev ping, mocks & fallbacks; `LayoutBuilder` 2-pane/3-pane; bulk boarding roll call + expiry badges + **<3s Emergency Card** + confirm deletes. |
| `lib/features/home/guest_explorer_view.dart` | Standalone `Scaffold` (no rail); AppBar overflow (`L155–191`); auto-selects `loaded.first` (`L64`); conflates `schoolId` vs `guestSchoolId` (`L179–180, 316–319`). | Unify with `/app/explore` List/Map split; fix AppBar & `guestSchoolId` param. |
| `lib/features/campus_ops/campus_ops_view.dart` & `campus_ops_view_model.dart` | Silent mock (`L55–57`); exposes APM/diagnostics to `school_admin`/`principal` (`L162`, `vm:127–128`). | Remove APM from client APK/`CampusOpsView`; relocate strictly to `Main`-only Web Console. |

---

## 6. Ranked 200% Product Upgrades & Moonshots (Bucket 9 -> Logged in `IDEAS_LEDGER.md`)

| ID | Upgrade | Effort | Impact | Summary |
|---|---|---|---|---|
| `B9-1` | **Live Web Microsite & Fee Estimator** | `M` | Pitch-Winner | Turns 17-tab `SchoolActivity` into a shareable `aya.shamik.app/s/<slug>` site + 5-section profile, merges 5 people editors, fixes 6 crashes, and adds an installment estimator + `Ask Admissions`. |
| `B9-2` | **Split Map/List Finder & Compare** | `S` | High | Replaces blocking GPS modal with Map/List split view, instant filter chips (`Near Me`, `Board`, `Verified`, `Bus`, `Fee`), and side-by-side 3-school comparison (fees, results, distance, reviews). |
| `B9-3` | **Bus Roll Call & Vehicle-Only ETA** | `M` | Pitch-Winner | Fixes `SchoolBusFragment` NPE, replaces `REMOVE` with `Boarded/Dropped/Absent` roll call, and uses opt-in bus/attendant GPS only (zero child GPS) for deterministic stop-milestone parent ETAs. |
| `B9-4` | **Red-Alert Infirmary Card & Log** | `S` | Pitch-Winner | Fixes `MedicalEmergencyList` role bug, pins Blood Group, critical allergies, and 1-tap Call Parent/Doctor on top, caches offline for outages, and logs clinic visits with parent alerts. |
| `B9-5` | **4-Step Tenant Wizard & Billing** | `M` | Pitch-Winner | Splits 70-widget `SubscriptionClient` into a 4-step wizard (`640px` drawer) with draggable map area, and condenses 70-field bills into live metered cards with grace countdown and idempotent UPI checkout. |
| `B9-6` | **Founder SLA Console & Web APM** | `S` | High | Merges 9-tab `ClientRequests`, 3-tab `ManageSchools`, and Follow-ups into one priority/churn inbox; moves `Performance` to web-only `Main` health view and deletes dead `MapsActivity`. |
| `B9-M1` | **Moonshot: Zero-GPS Safe-Handover Pass** | `L` | Pitch-Winner | Rotating signed QR/PIN guardian pickup pass + offline attendant check-off + bus-only stop geofences (`Boarded -> Campus -> Handed Over`), zero child GPS or biometrics. |
| `B9-M2` | **Moonshot: 5-Minute "Claim My School"** | `L` | Pitch-Winner | Principals tap `"Claim This School"` on any public `guest_schools` microsite, verify via OTP, auto-provision a trial tenant, and activate via UPI with zero manual onboarding. |

*Recommended top 2 to build first:* **`B9-3` (Bus Roll Call & Vehicle-Only ETA)** and **`B9-1` (Live Web Microsite & Fee Estimator)** — added to `IDEAS_LEDGER.md` under **Proposed (Pending User Pick)**.
