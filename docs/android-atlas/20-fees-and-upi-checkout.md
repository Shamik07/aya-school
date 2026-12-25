# Domain 20 — Fees & UPI Checkout

> **Module Scope:** End-to-end school billing, ad-hoc & course-yearly installment fee plans (`FeesActivity`), per-student fee assignment & collection status (`FeeListOfStudentsActivity`), fee structure authoring (`CreateEditViewFeeActivity`, `CreateEditViewFeeCourseYearlyActivity`), student/guardian fee inbox, and UPI intent checkout / manual cash-cheque payment recording (`MakeFeePaymentActivity`, `CollectFeeActivity`).
> **Legacy Brand Note:** Retire `Aayaa` -> **Aya**.

---

## Domain Role Permissions Matrix (11 Roles + Staff/Teacher/Guardian Tiers)

| Role / Tier | Entry Point & Navigation | View Pending / Paid Fees | Create / Edit / Close Fee Plans | Collect / Pay Fees |
|---|---|---|---|---|
| **JuniorKids** | `MainKidsActivity` | No billing access (handled by Guardian) | None | None |
| **Student** (`Student`/`MaleStudent`/`FemaleStudent`/`Sr`) | Drawer `fees` -> `FeesActivity` (2 tabs: `PENDING`, `PAID`) | View own pending & paid fees | None | Launch UPI checkout (`MakeFeePaymentActivity`, `is_manual=false`) |
| **TeacherTypeA / TeacherTypeB** | Excluded from `Fees` drawer menu | None | None | None |
| **GuardianTypeA** | Drawer `fees` -> `FeesActivity` (`FeesStudentPendingFragment`, `FeesStudentPaidFragment`) | View ward's pending, overdue & paid receipts | None | Pay ward's fee via UPI Intent (`MakeFeePaymentActivity`, `is_manual=false`) |
| **GuardianTypeB / GuardianTypeC** | `nav_menu_guardian_type_b/c_drawer.xml` omit `fees` | Excluded (`GuardianTypeC` also unwired in `MainActivity`) | None | None |
| **StaffTypeA / B / C / D** | Staff drawer omits `fees` (Accountant/Admin ops handled under `SchoolAdmin` or explicit permission) | None | None | None |
| **Principal** | Drawer omits `fees` (Principal drawer focuses on academics/HR) | None unless granted | None | None |
| **SchoolAdmin** | Drawer `fees` -> `FeesActivity` (5 tabs: `PENDING`, `PAID`, `FEES`, `YEARLY FEES`, `STUDENTS`) | Full visibility of school pending, overdue, paid, fee structures & student balances | Create/edit/close/delete `CreateEditViewFeeActivity` & `CreateEditViewFeeCourseYearlyActivity`; add/remove students; send payment reminders (`notifyOfFeePayment`) | Record manual cash/cheque/NEFT fee receipts (`MakeFeePaymentActivity`, `is_manual=true`) |
| **Trustee** | Drawer `fees` -> `FeesActivity` (read-only oversight) | Full school billing & collection analytics | Read-only (no edit/collect actions) | None |
| **ExStudent** / **Guest** / **Main** | `Main` manages Aya SaaS subscription billing (`MakePaymentActivity`), not school student fees; `ExStudent`/`Guest` excluded | None | None | None |

---

## `FeesActivity` — SchoolAdmin / Trustee ViewPager Tabs

- **Host Activity:** `in.thinktek.aayaa.ui.activity.viewpager.FeesActivity` (`ViewPagerFeesAdapter`, `menu_assign_frag` Search + Drawer).

### Screen 20.1 — `FeesPendingFragment`
- **Screen ID:** `20.1` | **FQCN:** `in.thinktek.aayaa.ui.fragment.fees.FeesPendingFragment`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/20-fees-and-upi-checkout/fees-pending-fragment.png`
- **Purpose & UI Anatomy:** Displays school-wide unpaid student fees grouped under `OVERDUE` (`feeState == 1`) and `DUE` (`feeState == 0`), showing title (`Science Lab & Robotics Fee`), `Total - 14410.00 ₹`, `Base fee - 12000.00 ₹`, `Tax - GST 18%( 18 %) 2160.00 ₹`, `Late fee (Applicable !) - 250.00 ₹`, `Due date`, Student avatar (`AP`, `Asha Patel`), Fee creator (`MB`, `Manoj Bhatt`), and full-width blue `"COLLECT PAYMENT"` CTA -> `MakeFeePaymentActivity` (`is_manual=true`).
- **API & Tables:** `POST /api/fees/listOfMyPendingFees` (`type="admin"`, `student_id=0`) -> `FeesPendingObjectModel` (`pending_fees`: `"1".."t"` including `receiverUpiId`, `gstin`). Tables: `fee_students`, `fees`, `fee_school`, `fee_class`, `fee_division`.

### Screen 20.2 — `FeesPaidFragment`
- **Screen ID:** `20.2` | **FQCN:** `in.thinktek.aayaa.ui.fragment.fees.FeesPaidFragment`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/20-fees-and-upi-checkout/fees-paid-fragment.png`
- **Purpose & UI Anatomy:** Chronological payment receipt ledger (`Term 2 Tuition Fee`) displaying `Total amount - 14160.00`, `Is compulsory - Yes/No`, `Base fee - ₹`, `Tax - ₹`, `Late fee (Applicable!)`, `Due date` vs `Paid date`, Student avatar (`RD`, `Rohan Deshmukh`), `"Paid/Collected by -"` (`Collected method`, `Collected method details`), and timestamp (`2026-12-18 09:00:00`).
- **API & Tables:** `POST /api/fees/listOfMyPaidFees` (`type="admin"`) -> `FeesPaidObjectModel` (`paid_fees`: `"1".."w"`). Tables: `fee_students`, `fees`.

### Screen 20.3 — `FeesListFragment`
- **Screen ID:** `20.3` | **FQCN:** `in.thinktek.aayaa.ui.fragment.fees.FeesListFragment`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/20-fees-and-upi-checkout/fees-list-fragment.png`
- **Purpose & UI Anatomy:** Catalog of ad-hoc / term fee definitions (`FeesListModel` `"1".."n"`) grouped under `LIVE` / `UPCOMING` / `CLOSED`, showing collection progress (`numberOfPaidStudents / numberOfStudents`), compulsory flag, and FAB `+` -> `CreateEditViewFeeActivity` (`type="create"`). Tapping a fee opens `FeeListOfStudentsActivity`.
- **API & Tables:** `POST /api/fees/listOfFees` -> `FeesListObjectModel`. Tables: `fees`, `fee_class`, `fee_division`, `fee_school`.

### Screen 20.4 — `FeesCourseYearlyFragment`
- **Screen ID:** `20.4` | **FQCN:** `in.thinktek.aayaa.ui.fragment.fees.FeesCourseYearlyFragment`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/20-fees-and-upi-checkout/fees-course-yearly-fragment.png`
- **Purpose & UI Anatomy:** Lists multi-installment course-year fee plans grouped by Course & Course Year (`MATHEMATICS FEES #1`, `SCIENCE FEES #2`, showing `Total - 14160.00 ₹`, `Base fee - 12000.00 ₹`, `Tax - GST 18%`, `Is public - Yes`, `Number of installments`, `Days between installments`, `Number of students`, `Number of paid students`), with `+` FAB -> `CreateEditViewFeeCourseYearlyActivity` and tap -> `FeeListOfStudentsActivity` (`is_yearly_fee=1`).
- **API & Tables:** `POST /api/fees/listOfCourseYearFees` -> `FeesCourseYearlyMainObjectModel` (`course_year_fees`: `plans` + `headers`). Tables: `prime_school_fee_plans`, `fee_plan_fee`, `prime_school_fee_plan_students`.

---

## `FeesActivity` — Student & Guardian ViewPager Tabs

### Screen 20.5 — `FeesStudentPendingFragment`
- **Screen ID:** `20.5` | **FQCN:** `in.thinktek.aayaa.ui.fragment.fees.FeesStudentPendingFragment`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/20-fees-and-upi-checkout/fees-student-pending-fragment.png`
- **Purpose & UI Anatomy:** Student/Guardian unpaid invoice feed grouped under `OVERDUE` / `DUE`, featuring green countdown badge (`15 Days left`), title (`Term 3 Tuition Fee`), `Total - 14160.00 ₹`, `Base fee - 12000.00 ₹`, `Tax GST 18% - 2160.00 ₹`, description, `"Fee for - MB Manoj Bhatt"`, and blue `"PAY NOW"` CTA opening `MakeFeePaymentActivity` (`is_manual=false`).
- **API & Tables:** `POST /api/fees/listOfMyPendingFees` (`type="student"`, `student_id`) -> `FeesPendingStudentObjectModel`.

### Screen 20.6 — `FeesStudentPaidFragment`
- **Screen ID:** `20.6` | **FQCN:** `in.thinktek.aayaa.ui.fragment.fees.FeesStudentPaidFragment`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/20-fees-and-upi-checkout/fees-student-paid-fragment.png`
- **Purpose & UI Anatomy:** Student/Guardian historical payment receipts (`Total amount - 12500`, `Is compulsory - Yes`, `Base fee`, tax, late fee, `feeDatePaid`, `feeMedium`, paid-by user badge).
- **API & Tables:** `POST /api/fees/listOfMyPaidFees` (`type="student"`, `student_id`) -> `FeesPaidStudentObjectModel`.

---

## Fee Student Roster, Forms & Checkout Flow

### Screen 20.7 — `FeeListOfStudentsActivity`
- **Screen ID:** `20.7` | **FQCN:** `in.thinktek.aayaa.ui.activity.list.FeeListOfStudentsActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/20-fees-and-upi-checkout/fee-list-of-students-activity.png`
- **Purpose & Navigation Path:** Student billing roster for a single fee (`fee_id`) or yearly fee plan (`prime_school_fee_plan_id`), grouped into `PAID` and `PENDING`/`OVERDUE`.
- **UI Anatomy:** Student row (`RD`, roll `14`, `Rohan Deshmukh`), red `REMOVE` button (`fees/removeStudentFromFee` when `canRemove == 1`), `Total - ₹`, `Date paid`, `Is compulsory - Yes`, `Base fee / Tax / Late fee`, full-width blue `"COLLECT PAYMENT"` button (`MakeFeePaymentActivity`, `is_manual=true`), plus bottom-right send/add FABs.
- **API & Tables:** `POST /api/fees/listOfStudentsOfFee` (`fee_id`, `is_yearly_fee`, `prime_school_fee_plan_id`) -> `FeesStudentsObjectModel` (`fee_students`: `"1".."v"`), `POST /api/fees/removeStudentFromFee` (`fee_student_id`). Tables: `fee_students`, `prime_school_fee_plan_students`.

### Screen 20.8 — `CreateEditViewFeeActivity`
- **Screen ID:** `20.8` | **FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.fees.CreateEditViewFeeActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/20-fees-and-upi-checkout/create-edit-view-fee.png`
- **Purpose & UI Anatomy (`activity_create_edit_fee.xml`):**
  - Toolbar `"Create an fee"` *(grammar defect)*; CheckBoxes `Is compulsory`, `Has late fee`; `TextInputLayout`s: `#text_input_layout_title` (`max=150`), `#text_input_layout_description` (`max=500`), `#text_input_layout_total_pre_tax`, `#text_input_layout_tax_title`, `#text_input_layout_tax_rate` (auto-computes `tax_amount` & `total_post_tax`), `#text_input_layout_late_fee`, Start/Expiry Date & Time pickers, `fee_type` (`individual`/`division`/`class`/`school`) & recipient picker.
  - **4 FABs:** `#fab_list_of_students` -> `FeeListOfStudentsActivity`, `#fab_notify` (`fees/notifyOfFeePayment`), `#fab_edit`, `#fab_send` (`fees/createUpdateFee`, `fees/closeFee` for closing fee).
- **API & Tables:** `fees/getIndividualFee`, `fees/createUpdateFee`, `fees/closeFee`, `fees/notifyOfFeePayment`. Tables: `fees`, `fee_school`, `fee_class`, `fee_division`, `fee_students`.

### Screen 20.9 — `CreateEditViewFeeCourseYearlyActivity`
- **Screen ID:** `20.9` | **FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.fees.CreateEditViewFeeCourseYearlyActivity`
- **Capture Status:** `captured`
- **Screenshot:** `../../marketing/screenshots/android-atlas/20-fees-and-upi-checkout/create-edit-view-fee-course-yearly.png`
- **Purpose & UI Anatomy (`activity_create_edit_view_fee_course_yearly.xml`):** Course & Course Year fee plan builder with `Is public`, `Has installments`, `Plan title` (`150`), `Plan description` (`500`), `Total pre-tax cost`, `Tax title` & `Tax rate %`, `Number of installments`, `Days between installments`, `#fab_list_of_students`, `#fab_edit`, `#fab_send`.
- **API & Tables:** `fees/getIndividualFeePlan`, `fees/createUpdateFeePlan` -> `IndividualFeePlanObjectModel` / `ResponseObjectModel`. Tables: `prime_school_fee_plans`, `fee_plan_fee`.

### Screen 20.10 — `CollectFeeActivity`
- **Screen ID:** `20.10` | **FQCN:** `in.thinktek.aayaa.ui.activity.CollectFeeActivity`
- **Capture Status:** `requires_extras` *(empty legacy stub)*
- **Diagnosis:** `CollectFeeActivity.java` is a 17-line boilerplate Activity setting `R.layout.activity_collect_fee` (`ConstraintLayout` with zero child views!). Superseded entirely by `MakeFeePaymentActivity` (`is_manual=true`). **Retire in Flutter Track B.**

### Screen 20.11 — `MakeFeePaymentActivity` (UPI & Manual Checkout)
- **Screen ID:** `20.11` (`20.11a` UPI & `20.11b` Manual) | **FQCN:** `in.thinktek.aayaa.ui.activity.MakeFeePaymentActivity` *(Note: sibling `MakePaymentActivity` handles Aya B2B school SaaS `subscription_bill_id` using the same `activity_make_payment.xml`)*
- **Capture Status:** `captured`
- **Screenshots:**
  - UPI Mode (`is_manual=false`): `../../marketing/screenshots/android-atlas/20-fees-and-upi-checkout/make-fee-payment-upi.png`
  - Manual Mode (`is_manual=true`): `../../marketing/screenshots/android-atlas/20-fees-and-upi-checkout/make-fee-payment-manual.png`
- **Purpose & Navigation Path:** Dual-mode checkout screen invoked by Students/Guardians (UPI Intent payment) or `SchoolAdmin` (offline cash/cheque/NEFT recording).
- **UI Anatomy (`activity_make_payment.xml`):**
  - Read-only invoice fields: `Payment for` (`Term 3 Tuition Fee`), `GSTIN` (`27AABCS1429B1Z5`), `Receivers UPI id` (`sunrise.fees@okicici`), `Amount` (`14500.5 ₹`).
  - **UPI Mode (`is_manual=false`):** Blue `"PAY"` button constructs `upi://pay?pa=<receiver_upi_id>&pn=...&am=<fee_amount>&cu=INR` Android `Intent.ACTION_VIEW` chooser (`startActivityForResult`), parses UPI response query string (`Status=SUCCESS` & `ApprovalRefNo`), and confirms to Aya backend (`collected_method="UPI"`, `collected_method_details=<txnRef>`).
  - **Manual Mode (`is_manual=true`):** Reveals `#text_input_layout_collected_method` (`"Collected Method"`, `max=150`, required) and `#text_input_layout_collected_details` (`"Collected Method Details"`, `max=500`) + `"RECORD PAYMENT"` CTA.
  - **Critical Error Recovery Dialogs:** `"Payment cancelled by user"` (retry prompt), `"Transaction failed"`, and **critical reconciliation alert** `"Transaction completed but Aya error encountered"` (*"Your transaction reference number is `<approvalRefNo>`. Please note it down and get in touch with us"*).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/fees/collectPaymentOfFee` (`fee_student_id`, `collected_method`, `collected_method_details`, `amount_paid`, `late_fee_applied`) -> `ResponseObjectModel`.
  - **MySQL Tables:** `fee_students`, `fees`, `prime_school_fee_plan_students`.

---

## Domain 20 Material 3 UX Modernization Notes
1. **UPI Intent Security & Idempotency (High Priority):** Legacy Android trusts client-side `upi://pay` `Intent` callback parameters directly without server-side gateway verification or idempotency keys, forcing an error-prone manual recovery dialog if `collectPaymentOfFee` times out after money leaves the bank! For Flutter Web & Mobile, integrate server-verified **Razorpay / Cashfree / UPI Intent + Webhook reconciliation** with an idempotency key (`fee_student_id` + `client_tx_id`) and queued retry-with-backoff.
2. **Receipt Formatting & Grammar Polish:** Fix `"Create an fee"` -> `"Create Fee"`; format timestamps (`2026-12-18 09:00:00`) and INR currency (`₹14,500.50` using `NumberFormat.currency(locale: 'en_IN')`) cleanly instead of raw unformatted numbers (`12500`, `14500.5 ₹`).
3. **Remove Dead Stubs & Overlapping FABs:** Retire empty `CollectFeeActivity`; replace overlapping Send FAB on `FeeListOfStudentsActivity` with a `TopAppBar` `"Remind All Unpaid"` button and clean per-row `"Collect"` `FilledTonalButton`.
