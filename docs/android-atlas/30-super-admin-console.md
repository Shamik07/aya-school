# Domain 30 — Super Admin Console, Billing & API Telemetry

> **Domain ID:** `30-super-admin-console`  
> **Scope:** SaaS platform operator (`Main`) console covering school provisioning (`ManageSchools` 3-tab directory + Guest/Prime onboarding forms), SaaS billing & subscriptions (`ManageSubscriptions`, `BillingActivity`, `MakePaymentActivity`, Client/Bill/Plan forms), CRM notes & reminders (`ClientNotesActivity`, `CreateEditViewClientNoteActivity`, `ClientReminderNotesFragment`, `GoogleSchoolsFragment`), cross-tenant support inbox (`ClientRequests` 9-tab console), and API observability (`ApiActivity` 4-tab telemetry + `ApiLogViewActivity`).  
> **Source Inventory:** `ui-inventory.json` (14 Activities, 14 Fragments). *Note: `ManageSchoolsTrialSchoolsFragment` mentioned in early inventory notes does not exist in `ViewPagerManageSchoolsAdapter` or the Java source tree; the actual 3 tabs are `GuestSchools`, `PrimeSchools`, and `GuestSchoolEnquiries`.*  
> **Screenshot Root:** `marketing/screenshots/android-atlas/30-super-admin-console/`

---

## Domain Summary & Capture Ledger

| Screen / Tab | FQCN | Screenshot / `capture_status` | Notes |
|---|---|---|---|
| `ManageSchools` Tab 0: `ManageSchoolsGuestSchoolsFragment` | `in.thinktek.aayaa.ui.fragment.manageSchools.ManageSchoolsGuestSchoolsFragment` | `manage-schools-guest.png` (`captured`) | Unclaimed/public guest institute catalog (`Main`) |
| `ManageSchools` Tab 1: `ManageSchoolsPrimeSchoolsFragment` | `in.thinktek.aayaa.ui.fragment.manageSchools.ManageSchoolsPrimeSchoolsFragment` | `manage-schools-prime.png` (`captured`) | Active & deactivated Prime tenant schools (`Main`) |
| `ManageSchools` Tab 2: `ManageSchoolsGuestSchoolEnquiriesFragment` | `in.thinktek.aayaa.ui.fragment.manageSchools.ManageSchoolsGuestSchoolEnquiriesFragment` | `manage-schools-enquiries.png` (`captured`) | Cross-school guest enquiries queue (`Main`) |
| `CreateEditViewManageSchoolsGuestSchoolActivity` | `in.thinktek.aayaa.ui.activity.createEditView.manageSchools.CreateEditViewManageSchoolsGuestSchoolActivity` | `create-edit-manage-schools-guest.png` (`captured`) | Guest school + 5-point GPS geofence creator/editor |
| `CreateEditViewManageSchoolsPrimeSchoolActivity` | `in.thinktek.aayaa.ui.activity.createEditView.manageSchools.CreateEditViewManageSchoolsPrimeSchoolActivity` | `create-edit-manage-schools-prime.png` (`captured`) | Prime school conversion & feature flag editor |
| `ManageSubscriptions` Tab 0: `ManageSubscriptionsClientsFragment` | `in.thinktek.aayaa.ui.fragment.manageSubscriptions.ManageSubscriptionsClientsFragment` | `manage-subscriptions-clients.png` (`captured`) | Subscribed SaaS school clients with active student/user totals |
| `ManageSubscriptions` Tab 1: `ManageSubscriptionsBillsFragment` (`Pending`) | `in.thinktek.aayaa.ui.fragment.manageSubscriptions.ManageSubscriptionsBillsFragment` | `manage-subscriptions-bills-unpaid.png` (`captured`) | Unpaid SaaS invoices (`show_is_paid=0`) |
| `ManageSubscriptions` Tab 2: `ManageSubscriptionsBillsFragment` (`Paid`) | `in.thinktek.aayaa.ui.fragment.manageSubscriptions.ManageSubscriptionsBillsFragment` | `manage-subscriptions-bills-paid.png` (`captured`) | Settled SaaS invoices (`show_is_paid=1`) |
| `ManageSubscriptions` Tab 3: `ManageSubscriptionsPlansFragment` | `in.thinktek.aayaa.ui.fragment.manageSubscriptions.ManageSubscriptionsPlansFragment` | `manage-subscriptions-plans.png` (`captured`) | Per-student & SMS billing plan catalog |
| `BillingActivity` (`BillingCurrentPlanFragment` + Pending/Paid) | `in.thinktek.aayaa.ui.activity.viewpager.BillingActivity` | `billing-current-plan.png` (`captured`) | SchoolAdmin self-service SaaS billing & usage breakdown |
| `MakePaymentActivity` | `in.thinktek.aayaa.ui.activity.MakePaymentActivity` | `make-payment-subscription.png` (`captured`) | SchoolAdmin / Main SaaS invoice payment & UPI/manual checkout |
| `CreateEditManageSubscriptionsClientActivity` | `in.thinktek.aayaa.ui.activity.createEditView.manageSubscriptions.CreateEditManageSubscriptionsClientActivity` | `create-edit-subscription-client.png` (`captured`) | Mega-form provisioning tenant flags, SchoolAdmin, private server & live billing metrics |
| `CreateEditManageSubscriptionsBillActivity` | `in.thinktek.aayaa.ui.activity.createEditView.manageSubscriptions.CreateEditManageSubscriptionsBillActivity` | `create-edit-subscription-bill.png` (`captured`) | Generate / settle / mark-paid subscription invoice |
| `CreateEditManageSubscriptionsPlanActivity` | `in.thinktek.aayaa.ui.activity.createEditView.manageSubscriptions.CreateEditManageSubscriptionsPlanActivity` | `create-edit-subscription-plan.png` (`captured`) | Create/edit SaaS plan pricing, tax rate & grace window |
| `ClientNotesActivity` | `in.thinktek.aayaa.ui.activity.list.ClientNotesActivity` | `client-notes-list.png` (`captured`) | Per-school sales/onboarding CRM notes & reminders |
| `CreateEditViewClientNoteActivity` | `in.thinktek.aayaa.ui.activity.createEditView.manageSubscriptions.CreateEditViewClientNoteActivity` | `create-edit-client-note.png` (`captured`) | Create/edit CRM note with reminder date & notification toggle |
| `ClientRequests` (`ClientRequestsFragment`, 9 role tabs) | `in.thinktek.aayaa.ui.activity.viewpager.ClientRequests` | `client-requests.png` (`captured`) | Cross-tenant support inbox segmented by 9 user types |
| `ClientReminderNotesFragment` (`MainActivity` Tab 1) | `in.thinktek.aayaa.ui.fragment.home.ClientReminderNotesFragment` | `main-client-reminders.png` (`captured`) | Platform operator home feed of due CRM follow-ups |
| `GoogleSchoolsFragment` (`MainActivity` Tab 2) | `in.thinktek.aayaa.ui.fragment.home.GoogleSchoolsFragment` | `main-google-schools.png` (`captured`) | Platform operator institute directory & lead ingestion |
| `ApiActivity` Tab 0: `ApiLogFragment` | `in.thinktek.aayaa.ui.fragment.api.ApiLogFragment` | `api-log.png` (`captured`) | Request log stream (endpoint, latency, payload bytes, verification status) |
| `ApiActivity` Tab 1: `ApiStatsFragment` | `in.thinktek.aayaa.ui.fragment.api.ApiStatsFragment` | `api-stats.png` (`captured`) | Per-endpoint request counts & byte/time aggregates |
| `ApiActivity` Tab 2: `ApiHealthFragment` | `in.thinktek.aayaa.ui.fragment.api.ApiHealthFragment` | `api-health.png` (`captured`) | Per-role 30d/7d/today response time & size health cards |
| `ApiActivity` Tab 3: `ApiPerformanceFragment` | `in.thinktek.aayaa.ui.fragment.api.ApiPerformanceFragment` | `api-performance.png` (`captured`) | Server CPU/DB/memory/latency metrics |
| `ApiLogViewActivity` | `in.thinktek.aayaa.ui.activity.ApiLogViewActivity` | `api-log-view.png` (`captured`) | Single API call payload/timing inspector |

---

## 1. Tenant School Provisioning (`ManageSchools`)

### 1.1 `ManageSchools` (3 Tabs: `GuestSchools`, `PrimeSchools`, `GuestSchoolEnquiries`)
1. **Screen IDs & FQCNs:**
   - Host: `in.thinktek.aayaa.ui.activity.viewpager.ManageSchools` (`xml=activity_manage_schools`)
   - Tabs (`ViewPagerManageSchoolsAdapter`): `ManageSchoolsGuestSchoolsFragment` (`manage-schools-guest.png`), `ManageSchoolsPrimeSchoolsFragment` (`manage-schools-prime.png`), `ManageSchoolsGuestSchoolEnquiriesFragment` (`manage-schools-enquiries.png`) — all `capture_status: captured`.
2. **Purpose & Navigation Path:** Super-admin (`Main`) tenant registry accessed from Drawer -> `Manage Schools`. Lists unclaimed Guest listings, live Prime schools, and pending school claim enquiries; tapping `#fab_button_1` launches `CreateEditViewManageSchoolsGuestSchoolActivity` or `CreateEditViewManageSchoolsPrimeSchoolActivity`.
3. **11-Role + Staff-Tier Permissions Matrix:**

| Role / Tier | Access |
|---|---|
| `Main` (Super Admin) | **Exclusive full access** (ViewPager defaults all other roles to `Restart` app!) |
| `SchoolAdmin`, `Trustee`, `Principal`, `Teacher`, `Staff`, `Guardian`, `Student`, `ExStudent`, `Guest` | Hidden (hard restart guard on non-`Main`) |

4. **UI Anatomy:**
   - `ManageSchoolsPrimeSchoolsFragment`: `ACTIVE - 4` sticky bar, school cards showing circular `SPS` badge, school name (`Sunrise Public School`, `Riverbend Test School`), board/category, reference contact name & phone (`+910000000010`), `Reason for deactivation`, street address, yellow call FAB, dark-blue `Cc` CRM Notes button (`ClientNotesActivity`), creation date, and `#fab_button_1`.
5. **Exact Legacy API Endpoints, `@SerializedName` & MySQL Tables:**
   - `POST school/manageSchoolsListOfGuestSchools` (`ManageSchoolsGuestSchoolsObjectModel`: `1..9`)
   - `POST school/manageSchoolsListOfPrimeSchools` (`ManageSchoolsPrimeSchoolsObjectModel`: `1:primeSchoolId` .. `d:dateCreated`)
   - `POST enquiries/listOfEnquiries` (`EnquiriesObjectModel`)
   - **Tables:** `guest_schools`, `enquiries`, `enquiries_prime_users`
6. **Material 3 UX Modernization Notes:**
   - Unify Guest, Prime, and Claim-Enquiry views into a single searchable tenant table with M3 `FilterChip` states (`Prime`, `Guest`, `Grace`, `Suspended`) and inline quick-actions instead of tiny overlapping `Cc` + Call icons.

### 1.2 `CreateEditViewManageSchoolsGuestSchoolActivity` & `CreateEditViewManageSchoolsPrimeSchoolActivity`
1. **Screen IDs & FQCNs:**
   - `30-super-admin-console/create-edit-manage-schools-guest` (`CreateEditViewManageSchoolsGuestSchoolActivity`, `create-edit-manage-schools-guest.png`, `captured`)
   - `30-super-admin-console/create-edit-manage-schools-prime` (`CreateEditViewManageSchoolsPrimeSchoolActivity`, `create-edit-manage-schools-prime.png`, `captured`)
2. **Purpose & Navigation Path:** Super-admin forms to onboard or edit a Guest school directory listing (with 5-point campus GPS geofence) or upgrade/configure a Prime tenant school.
3. **11-Role Permissions:** Exclusive to `Main`.
4. **UI Anatomy & Validation:**
   - **Guest School Form:** `CheckBox #check_box_has_image`, Title, Abbreviation (`3` chars), Description, Phone, Website, Address, Principal, Vice Principal, `Is coaching`, `Is prime`, `Select stream`, GPS `Center` + `P1..P4` Lat/Lan fields (`78.45`/`18.45` defaults) with `Record` buttons, `#check_box_delete`, plus `#fab_note`, `#fab_school`, `#fab_edit`, `#fab_send`. *(Runtime trap observed: triggers Android fine-location runtime permission popup on first open.)*
   - **Prime School Form:** `Select guest school`, School Doctor Name & Phone, `Ex-student proof title` & `description`, `Start time`, `End time`, `Total working hours`, chat room toggles (`Employee`, `Ex-student`, `Staff`, `Teacher`), `#check_box_delete`, `#fab_edit`, `#fab_send`.
5. **API & MySQL Tables:**
   - `POST school/getIndividualGuestSchool`, `school/createUpdateGuestSchool` (`IndividualGuestSchoolObjectModel`, `ResponseObjectModel`)
   - `POST school/createUpdatePrimeSchool` (upgrades `guest_schools` -> Prime tenant).
6. **Material 3 UX Modernization Notes:**
   - Replace manual `P1..P4` decimal lat/lng entry boxes with a touch-draggable map polygon fence; move permission requests to `Record` button click instead of `onCreate`.

---

## 2. SaaS Subscriptions, School Billing & UPI/Manual Checkout

### 2.1 `ManageSubscriptions` (4 Tabs) & `BillingActivity` (3 Tabs)
1. **Screen IDs & FQCNs:**
   - `ManageSubscriptions` (`in.thinktek.aayaa.ui.activity.viewpager.ManageSubscriptions` via `in.thinktek.aayaa.adapter.viewPagerAdapter.ViewPagerManageSubscriptionsAdapter`, `Main` only):
     - Tab 0: `ManageSubscriptionsClientsFragment` (`manage-subscriptions-clients.png`, `captured`)
     - Tab 1: `ManageSubscriptionsBillsFragment.newInstance(0)` — `Pending` (`manage-subscriptions-bills-unpaid.png`, `captured`)
     - Tab 2: `ManageSubscriptionsBillsFragment.newInstance(1)` — `Paid` (`manage-subscriptions-bills-paid.png`, `captured`)
     - Tab 3: `ManageSubscriptionsPlansFragment` (`manage-subscriptions-plans.png`, `captured`)
   - `BillingActivity` (`in.thinktek.aayaa.ui.activity.viewpager.BillingActivity` via `in.thinktek.aayaa.adapter.viewPagerAdapter.ViewPagerBillingAdapter`, `SchoolAdmin` only):
     - Tab 0: `BillingCurrentPlanFragment` (`billing-current-plan.png`, `captured`)
     - Tab 1–2: Reuses `ManageSubscriptionsBillsFragment.newInstance(0)` (`Pending`) & `ManageSubscriptionsBillsFragment.newInstance(1)` (`Paid`) scoped to `SCHOOL_ID`.
2. **Purpose & Navigation Path:** `ManageSubscriptions` is the SaaS operator (`Main`) revenue console (Drawer -> `Subscriptions`); `BillingActivity` is the tenant `SchoolAdmin` self-service billing console (Drawer -> `Billing`).
3. **11-Role Permissions:**
   - `ManageSubscriptions`: `Main` only (non-`Main` triggers app restart).
   - `BillingActivity`: `SchoolAdmin` only (`Trustee` / `Principal` / `StaffTypeB` cannot access despite overlapping finance roles).
4. **UI Anatomy:**
   - **Clients (`manage-subscriptions-clients.png`):** School monogram, school title, stream & active plan badge, active students/users counts, total paid ₹ amount, creation date, `#fab_button_1`.
   - **Bills (`Pending` / `Paid` / `BillingCurrentPlanFragment`):** Expandable/detailed invoice cards showing plan badge, grace days left, bill period (`dateOfCommencement`..`dateOfExpiry`), usage metering (`numberOfActiveStudents` × `chargePerActiveStudent`, `numberOfSmsSent` × `chargePerSmsSent`, `numberOfApiCalls`, `numberOfFirebaseMessages`), pre-tax total, GST rate/amount (`billTaxTitle`, `billTaxedAmount`), `totalBillPostTax`, `PAY` button -> `MakePaymentActivity`, and per-role user breakdowns (`b5..d3`).
5. **Exact Legacy API Endpoints, `@SerializedName` & MySQL Tables:**
   - `POST subscription/listOfSubscriptionClients` (`ManageSubscriptionsClientsObjectModel`)
   - `POST subscription/listOfSubscriptionBills` (`SubscriptionsBillsObjectModel` -> `SubscriptionsBillsModel`, keys `0..d5`)
   - `POST subscription/listOfSubscriptionPlans` (`ManageSubscriptionsPlansObjectModel`)
   - `POST subscription/currentPlanBill` (`BillingCurrentPlanObjectModel` -> `BillingCurrentPlanModel`, keys `0..d7`)
   - **Tables:** `subscription_clients`, `subscription_bills`, `subscription_bill_paid`, `subscription_plans`, `subscription_users_counter`, `subscription_individual_user_counter`, `subscription_sms_counter`, `subscription_firebase_notification_counter`
6. **Material 3 UX Modernization Notes:**
   - `SubscriptionsBillsModel` and `BillingCurrentPlanModel` pack 70+ raw fields (`0..d7`) into a single flat card. Modernize into an M3 Summary Banner (`Current Plan: Aya Pro · ₹48,000 · Due in 14 days` + `Pay Now` primary button) with collapsible usage accordions (`Active Users`, `SMS & Push Metering`, `GST Invoice Details`).

### 2.2 `MakePaymentActivity` & Subscription Forms (`Client`, `Bill`, `Plan`)
1. **Screen IDs & FQCNs:**
   - `MakePaymentActivity` (`make-payment-subscription.png`, `captured`)
   - `CreateEditManageSubscriptionsClientActivity` (`create-edit-subscription-client.png`, `captured`)
   - `CreateEditManageSubscriptionsBillActivity` (`create-edit-subscription-bill.png`, `captured`)
   - `CreateEditManageSubscriptionsPlanActivity` (`create-edit-subscription-plan.png`, `captured`)
2. **Purpose & Navigation Path:** `MakePaymentActivity` launches from a `Pending` bill's `PAY` action (`subscription_bill_id`, `bill_title`, `bill_amount`, `receiver_upi_id`, `gstin`, `is_manual`); the 3 CRUD forms launch from `#fab_button_1` or row tap in `ManageSubscriptions`.
3. **11-Role Permissions:** `MakePaymentActivity` is shared by `SchoolAdmin` (UPI self-pay) & `Main` (manual collection recording); the 3 `CreateEditManageSubscriptions*` forms are `Main`-only.
4. **Full UI Anatomy & Validation:**
   - **`MakePaymentActivity`:** Read-only `edit_text_title`, `edit_text_gstin`, `edit_text_receiver_upi_id`, `edit_text_amount`, plus manual fields `edit_text_collected_method`, `edit_text_collected_details`, and `Button #button_pay_now` (`PAY NOW`) triggering `upi://pay` intent or manual confirmation.
   - **`CreateEditManageSubscriptionsClientActivity` (70+ widgets):** Tenant activation (`is_active`, `reason_for_deactivation`), private server (`has_private_server`, IP/user/pass), module toggles (`has_chat`, `has_contacts`, `has_news`, `school_bus_service`, `has_alumni_management`, location auto-confirm attendance, employee performance review toggles & interval), UPI/GSTIN, doctor & ex-student proof config, chat room flags, **embedded SchoolAdmin onboarding sub-form** (`first_name`, `middle_name`, `last_name`, `abb`, `job_title`, `email`, `phone`, `address`, `dob`, `sex`, `activate_app`, `receive_sms`), reference contact, and read-only billing telemetry summary!
   - **`CreateEditManageSubscriptionsBillActivity`:** `pre_paid_number_of_students`, `Select subscription plan`, `Select subscription client`, `Is paid`, `Spinner #spinner_collection_method`, `collection_method_details`, `PAY` button, `Delete bill`.
   - **`CreateEditManageSubscriptionsPlanActivity`:** `Plan has image`, `title`, `abb`, `number_of_days`, `number_of_grace_days`, `charge_per_student`, `is_sms_free`, `charge_per_sms`, `pre_paid_number_of_sms`, `is_prepaid`, `tax_title`, `tax_rate`, `Delete subscription plan`.
5. **API Endpoints & Tables:** `subscription/collectMakePaymentBillSubscription`, `subscription/createUpdateSubscriptionClient`, `subscription/getIndividualSubscriptionClient`, `subscription/createUpdateSubscriptionBill`, `subscription/createUpdateSubscriptionPlan`, `subscription/getIndividualSubscriptionPlan`.
6. **Material 3 UX Modernization Notes:**
   - Break `CreateEditManageSubscriptionsClientActivity` (currently 70+ stacked inputs in one vertical scroll!) into a 4-step M3 Wizard (`1. School & Plan` -> `2. Module Entitlements` -> `3. Primary SchoolAdmin Account` -> `4. Private Server & Billing`).

---

## 3. Operator CRM, Cross-Tenant Support & API Telemetry

### 3.1 `ClientNotesActivity`, `CreateEditViewClientNoteActivity`, `ClientReminderNotesFragment` & `GoogleSchoolsFragment`
1. **Screen IDs & FQCNs:**
   - `ClientNotesActivity` (`client-notes-list.png`, `captured`) & `CreateEditViewClientNoteActivity` (`create-edit-client-note.png`, `captured`)
   - `MainActivity` (`Main` Tab 1): `ClientReminderNotesFragment` (`main-client-reminders.png`, `captured`)
   - `MainActivity` (`Main` Tab 2): `GoogleSchoolsFragment` (`main-google-schools.png`, `captured`)
2. **Purpose & Navigation Path:** `ClientReminderNotesFragment` shows due follow-up reminders across all school accounts; `ClientNotesActivity` shows notes for a specific school (opened from the `Cc` badge on `ManageSchools`); `GoogleSchoolsFragment` lists mapped/unclaimed prospect schools (`MainActivity` Tab 2; Tab 0 of `MainActivity` for `Main` is `GuestMapOfSchoolsFragment`).
3. **11-Role Permissions:** Exclusive to `Main`.
4. **API & MySQL Tables:**
   - `POST subscription/listOfClientNotes`, `subscription/listOfClientReminderNotes`, `subscription/createUpdateClientNote` (`ClientNotesObjectModel` -> `ClientNotesModel`: `1..h`)
   - `POST school/listOfSchools` (`GoogleSchoolsFragment`)
   - **Tables:** `subscription_clients`, `guest_schools`
5. **Material 3 UX Modernization Notes:**
   - Merge `ClientReminderNotesFragment` and `ClientNotesActivity` with a `Due Today` / `Upcoming` / `Completed` filter chip strip and `Mark Done` swipe gesture.

### 3.2 `ClientRequests` (`ClientRequestsFragment`, 9 Role Tabs)
1. **Screen ID & FQCN:** `30-super-admin-console/client-requests` (`in.thinktek.aayaa.ui.activity.viewpager.ClientRequests` via `in.thinktek.aayaa.adapter.viewPagerAdapter.ViewPagerClientRequestsAdapter` + `in.thinktek.aayaa.ui.fragment.ClientRequestsFragment`, `client-requests.png`, `captured`)
2. **Purpose & Navigation Path:** Cross-tenant escalation inbox for `Main` (Drawer -> `Client Requests`), segmented across **9 fixed role tabs**: `Student`, `Teacher`, `Parents`, `Staff`, `Principal`, `Ex Students`, `School Admin`, `Trustee`, `Guest`. Row tap opens `ClientShamikChatActivity` (Domain 27).
3. **11-Role Permissions:** Exclusive to `Main`.
4. **API & MySQL Tables:** `POST clientSupport/listOfClientSupportRequest` (`ClientRequestsObjectModel` -> `ClientRequestsModel`: `1..z` including `clientSupportUrgencyLevel`, `clientSupportIsClosed`, `schoolName`). Tables: `client_support`, `client_support_messages`, `client_support_prime_users`, `client_support_users`.
5. **Material 3 UX Modernization Notes:**
   - Replace 9 separate role tabs with one unified SLA-sorted inbox featuring `Urgency` (`High` / `Normal`), `School`, and `Role` M3 filter chips.

### 3.3 `ApiActivity` (4 Tabs) & `ApiLogViewActivity`
1. **Screen IDs & FQCNs:**
   - Host: `in.thinktek.aayaa.ui.activity.viewpager.ApiActivity` (`Main` only; Tabs: `Log`, `Stats`, `Health`, `PREF`)
   - Tabs (`ViewPagerApiAdapter`): `ApiLogFragment` (`api-log.png`), `ApiStatsFragment` (`api-stats.png`), `ApiHealthFragment` (`api-health.png`), `ApiPerformanceFragment` (`api-performance.png`)
   - Detail: `ApiLogViewActivity` (`api-log-view.png`) — all 5 `capture_status: captured`.
2. **Purpose & Navigation Path:** Built-in mobile APM / API health console accessed by `Main` from Drawer -> `API`. Monitors production endpoints, response sizes, verification success, and latency per role (`30d` / `7d` / `today`).
3. **11-Role Permissions:** Exclusive to `Main` (`USER_ACCOUNT_TYPE == "main"`, else app restart).
4. **UI Anatomy:**
   - `ApiLogFragment`: Chronological call cards (`apiLogName`, `apiLogProcessingTime` ms, `apiLogResponseSize` bytes, user monogram, `apiLogVerificationSuccessful` badge).
   - `ApiStatsFragment`: Per-endpoint aggregated telemetry rows (`api-stats.png` populated cleanly).
   - `ApiHealthFragment`: Per-role cards (`apiHealth` model `1..a3` summarizing today / 7d / 30d avg/max/min latency & response size).
   - `ApiPerformanceFragment` & `ApiLogViewActivity`: Server resource stats (`activity_base_1`) and single-call detail inspection.
5. **Exact Legacy API Endpoints & `@SerializedName`:**
   - `POST users/apiLogList` (`ApiLogObjectModel` -> `ApiLogModel`: `1..h`)
   - `POST users/apiStats` (`ApiStatsMainObjectModel` -> `ApiStatsObjectModel`)
   - `POST users/apiHealth` (`ApiHealthObjectModel` -> `ApiHealthModel`: `1..a3`)
   - `POST users/apiPerformance` (`ApiPerformanceMainObjectModel` -> `ApiPerformanceObjectModel`)
6. **Material 3 UX Modernization Notes:**
   - Retire in-app mobile APM screens from the client APK in favor of server-side observability (Cloudflare Analytics / Grafana / OpenTelemetry on `hosted-server`) or gate behind a web-only operator dashboard, removing internal endpoint metrics exposure from client apps.
