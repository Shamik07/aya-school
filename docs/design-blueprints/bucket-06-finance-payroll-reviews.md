# Bucket 6 Blueprint — Finance, Payroll & Reviews (Fees, UPI Checkout, Income & Expenses, Staff Pay & 360° Reviews)

> **Design System:** [DESIGN.md](../../DESIGN.md) (v1.1, Approved)
> **Atlas Sources:** `19-evaluations-and-performance.md` (4 Activities, 11 Fragments, 13 PNGs) + `20-fees-and-upi-checkout.md` (6 Activities, 6 Fragments, 11 PNGs) + `21-finances-and-payroll.md` (5 Activities, 6 Fragments, 9 PNGs) — total `33` PNGs.
> **Status:** Draft v1.1 — Round 2 Verified (Ready for Approval)
> **Coverage Check:** `15 / 15` Activities + `23 / 23` Fragments = `38 / 38` classes (`100%`).

---

## 1. JIT Screen Consolidation Map (`15 Activities + 23 Fragments` -> `3 URL-Synced Views`)

Legacy Android scattered billing, payroll, and reviews across 38 classes, a deterministic crash on opening employee reviews (`CreateEditViewEmployeePerformanceReviewActivity:409`), 2 dead stubs (`CollectFeeActivity`, `SingleSalaryFragment`), client-trusted `upi://pay` callbacks, double rupee bugs (`"₹88.50 ₹"`, `"TOTAL - ₹0 ₹"`), 20 copy-paste `"Has earnings component 1"` checkboxes, `"Create an fee"`, clipped `"Dec / em"` month badges, and 11–13 horizontal evaluation tabs. Aya consolidates them into **3 URL-synced workspace routes** inside the persistent rail/sidebar (`>=600px`): **Fees & Billing** (`/app/:role/fees`), **Accounts & Payroll** (`/app/:role/finance`), and **Student & Staff Reviews** (`/app/:role/evaluations`).

*Plain UI language rule:* Never expose internal finance, HR, or ERP terms in visible UI labels. Use **`UPI / Bank Payment ID`** (or **`UPI Payment ID (12 digits)`**, never `NPCI UTR`), **`School UPI ID`** (not `VPA` / `Receivers UPI id`), **`PDF Receipt`** (not `%PDF-1.4`), **`Fee Schedules`** (not `prime_school_fee_plan` / split `Fee Plans` vs `Yearly Fees`), **`To Verify` / `Verifying`** (not ambiguous `Confirm`), **`Income & Expenses`** (not raw `Cash Flow`), **`Staff Pay` / `Pay Staff`** (not `idempotent monthly payroll run`), **`Download Bank Payment Sheet`** (not `NEFT bank CSV`), **`PF (Provident Fund)`**, **`ESI (Health)`**, **`Professional Tax`**, **`TDS (Income Tax)`**, **`Salary Advance`**, **`Unpaid Leave Days`** (not `LOP`/`EPF`/`PT`), **`Student & Staff Reviews` / `Monthly Check-In` / `Overview` / `Progress`** (not `360-Degree 5-Dimension Evaluations` / `Appraisal` / `4-Pillar`), **`Reporting Team`** (not `employee_supervisors`), **`Dec 2026`** month picker (not typed `YYYY-MM`), **`Required Fee`** (not `Is compulsory - Yes`), and `en_IN` single-symbol tabular currency **`₹14,160.00`** (never `"₹88.50 ₹"`, `"14500.5 ₹"`, or `"₹4,200"` mixed with `.00`).

### 1.1 `19-evaluations-and-performance.md` (4 Activities + 11 Fragments = 15)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 1 | `EvaluateActivity` | Activity | `Student & Staff Reviews` (`/app/:role/evaluations`) | **Redesigned** | Unified directory with `Students | Staff | Reporting Team` tabs and search. |
| 2 | `EvaluateDetailsActivity` | Activity | `Reviews` -> `Overview` | **Redesigned** | **Collapses 11–13 horizontal tabs into 4 clean sections:** `Academics`, `Attendance`, `Feedback & Doubts`, `Goals & Growth`. |
| 3 | `StudentGoalsEvaluationFragment` | Fragment | `Reviews` -> `Goals & Growth` | **Merged** | Warm target vs current summary (`"Goal: 75% (Almost there)"`). |
| 4 | `StudentSubjectEvaluationFragment` | Fragment | `Reviews` -> `Academics` | **Fixed & Merged** | Replaces demoralizing `"1 % Evaluation / Below average"` & contradictory rings with encouraging growth bands. |
| 5 | `StudentFeedbackEvaluationFragment` | Fragment | `Reviews` -> `Feedback & Doubts` | **Fixed & Merged** | Resolves polymorphic `feedback/evaluateFeedback` JSON collision. |
| 6 | `StudentAttendanceEvaluationFragment` | Fragment | `Reviews` -> `Attendance` | **Merged** | Clean `28 of 30 days (93%)` bar + subject breakdown. |
| 7 | `StudentNewsArticlesFragment` | Fragment | `Reviews` -> `Goals & Growth` | **Merged** | Highlights authored articles inline as portfolio evidence. |
| 8 | `TeacherSubjectEvaluationFragment` | Fragment | `Reviews` -> `Academics` | **Merged** | Class distribution bars replacing static `FitChart` rings. |
| 9 | `TeacherFeedbackEvaluationFragment` | Fragment | `Reviews` -> `Feedback & Doubts` | **Fixed & Merged** | **Fixes `"Could'nt find any feedback evaluations"` typo** & polymorphic JSON bug. |
| 10 | `TeacherGoalsEvaluationFragment` | Fragment | `Reviews` -> `Goals & Growth` | **Merged** | Grouped cleanly by Grade / Section / Subject. |
| 11 | `EmployeeAttendanceEvaluationFragment` | Fragment | `Reviews` -> `Attendance` | **Fixed & Merged** | **Fixes blank employee name (`"Total number of days attended by  - 28"`).** |
| 12 | `EmployeePerformanceReviewsFragment` | Fragment | `Reviews` -> `Staff` | **Merged** | Read-only history for employee; supervisor ratings side-by-side. |
| 13 | `EmployeePerformanceReviewMonthsFragment` | Fragment | `Reviews` -> `Monthly Check-In` | **Fixed & Merged** | **Replaces mid-word clipped circles (`Dec / em`, `Oct / ober`)** with clean `DEC '26` pills & dynamic month picker. |
| 14 | `EmployeePerformanceReviewsListActivity` | Activity | `Monthly Check-In` queue (`?month=`) | **Merged** | `Pending only` / `Completed` staff checklist with search. |
| 15 | `CreateEditViewEmployeePerformanceReviewActivity` | Activity | `Monthly Check-In` (10-item form) | **Fixed & Redesigned** | **Kills deterministic `NullPointerException` (`L409` reads `userSubAccountType` before `L947` parses extras).** Restores full 10-item rubric, live attendance context, draft autosave, and `Submit & Next Pending`. |

### 1.2 `20-fees-and-upi-checkout.md` (6 Activities + 6 Fragments = 12)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 16 | `FeesActivity` | Activity | `Fees & Billing` (`/app/:role/fees`) | **Redesigned** | Role-first tabs: Parents see **`Due` | `Paid`**; Admins/Accounts see **`Due` | `To Verify` | `Paid` | `Fee Schedules` | `Settings`**. |
| 17 | `FeesPendingFragment` | Fragment | `Fees` (`?tab=dues`) | **Redesigned** | Sortable table (desktop) / compact `<=3`-slot cards (mobile); bulk `"Remind Unpaid"`. |
| 18 | `FeesPaidFragment` | Fragment | `Fees` (`?tab=receipts`) | **Merged** | Searchable receipt ledger with 1-click **PDF Receipt** (`Tax Proof` inside PDF). |
| 19 | `FeesListFragment` | Fragment | `Fees` (`?tab=schedules`) | **Merged** | Unified **`Fee Schedules`** (replaces confusing split between `Fee Plans` and `Yearly Fees`). |
| 20 | `FeesCourseYearlyFragment` | Fragment | `Fees` (`?tab=schedules`) | **Merged** | Same **`Fee Schedules`** view with installment toggle. |
| 21 | `FeesStudentPendingFragment` | Fragment | `Fees` (Parent/Student `Due`) | **Fixed & Redesigned** | **Fixes mangled `"Due date - 2027-01-05 23:59:00 or in Due..."`, redundant `"Tax GST 18% ( 18 %)"`, raw `"14160.00 ₹"`, and `"Is compulsory - Yes"`.** |
| 22 | `FeesStudentPaidFragment` | Fragment | `Fees` (Parent/Student `Paid`) | **Merged** | Warm receipt cards with tabular `en_IN` ₹ + instant PDF download. |
| 23 | `FeeListOfStudentsActivity` | Activity | `Fee Schedule` -> `Students` pane | **Fixed & Merged** | Removes overlapping Send FAB; adds per-row `Collect` + TopAppBar `"Remind All Unpaid"`. |
| 24 | `CreateEditViewFeeActivity` | Activity | `Fee Schedule Composer` | **Fixed & Redesigned** | **Fixes `"Create an fee"` grammar bug**; supports 5–8 dynamic fee heads + concessions (not 2 hardcoded lines). |
| 25 | `CreateEditViewFeeCourseYearlyActivity` | Activity | `Fee Schedule Composer` (`installments`) | **Merged** | Same unified composer with installment schedule preview. |
| 26 | `CollectFeeActivity` | Activity | — | **Retired** | Empty 17-line legacy stub (`ConstraintLayout` with 0 views). |
| 27 | `MakeFeePaymentActivity` | Activity | `UPI / Offline Checkout Sheet` | **Fixed & Redesigned** | **Kills client-trusted `upi://pay` callback & `"Receivers UPI id"` typo.** Uses server-verified idempotent checkout (`client_tx_id`), reassuring sync-lag copy, partial payments, and cheque bounce/clearing lifecycle. |

### 1.3 `21-finances-and-payroll.md` (5 Activities + 6 Fragments = 11)

| # | Legacy Class | Type | New Destination | Disposition | Key Fix / Modernization |
|---:|---|---|---|---|---|
| 28 | `FinancesActivity` | Activity | `Accounts & Payroll` (`/app/:role/finance`) | **Redesigned** | Unified **`Income & Expenses` | `Staff Pay` | `Pay Structures` | `My Payslips`** tabs. |
| 29 | `CashFlowMonthlyFragment` | Fragment | `Accounts` (`?tab=ledger`) | **Fixed & Redesigned** | **Kills `"₹88.50 ₹"` double rupee bug** and empty grey `FitChart` rings; tabular `en_IN` charts. |
| 30 | `SalariesMonthlyFragment` | Fragment | `Accounts` (`?tab=payroll`) | **Merged** | Clean `Draft | Ready | Locked | Paid` chips with `Dec 2026` month picker (grants `StaffTypeB` HR access). |
| 31 | `SalariesPackagesFragment` | Fragment | `Accounts` (`?tab=structures`) | **Merged** | Dynamic template list with live `Gross − Deductions = Net` + clone-last-month. |
| 32 | `SalariesEmployeesFragment` | Fragment | `People` / `Staff Pay` roster | **Merged** | Reuses unified People Directory (stops duplicating `employee/listOfEmployees`). |
| 33 | `SalariesMyFragment` | Fragment | `Accounts` (`?tab=payslips`) | **Fixed & Redesigned** | **Fixes `"TOTAL - ₹0 ₹"` and hidden `Workflow > SALARIES` burial.** Shows latest Net Pay + downloadable PDF payslip. |
| 34 | `SalaryListActivity` | Activity | `Staff Pay` run table | **Fixed & Merged** | **Kills 4 overlapping FABs**; adds unpaid-leave sync, pre-flight blocker checks, bulk `Pay Staff`, **Download Bank Payment Sheet**, and confirmation dialog. |
| 35 | `CreateEditViewSalaryActivity` | Activity | `Pay Structure Slide-Over` | **Fixed & Redesigned** | **Kills 20 copy-paste `"Has earnings/deductions component 1"` checkboxes.** Dynamic `+ Add Earning` / `+ Add Deduction` repeater (`PF (Provident Fund)`, `ESI (Health)`, `Professional Tax`, `TDS (Income Tax)`, `Salary Advance`) with pinned Net Pay. |
| 36 | `CashFlowMonthlyListActivity` | Activity | `Income & Expenses` ledger table | **Fixed & Merged** | Splits polymorphic `cashFlow/listOfCashFlow` into `/months` and `/entries`; adds exact date, payment mode, vendor GSTIN/invoice #, duplicate invoice warning, and **Export for Accountant (Tally / Excel)**. |
| 37 | `CreateEditViewCashFlowActivity` | Activity | `Add Entry` slide-over | **Fixed & Redesigned** | Replaces `"Is income"` + `"Delete record"` checkboxes with `Income | Expense` segmented button, category dropdown, **`Save & Add Another`**, **inline invoice scan**, and confirm delete. |
| 38 | `SingleSalaryFragment` | Fragment | — | **Retired** | Dead 2016 prototype (0 active callers). |

---

## 2. 11-Role + Sub-Tier RBAC Matrix (Positive Allowlist — Fail-Closed)

Covers all **27 verbatim legacy `USER_SUB_ACCOUNT_TYPE` strings** (`DESIGN.md` §5.1). **Strict fail-closed rule:** Default is **`403 Forbidden` / hidden**.
- **Anti-self-dealing:** Self-check-in (`targetEmployeeId == actorEmployeeId`) is **always forbidden (`403`)**. `StaffTypeB` **cannot edit/approve their own pay structure**. `StaffTypeC` **cannot waive/reconcile their own paycheck or their own ward's fee invoice** without a second approver.
- **Server-side IDOR scoping:** Guardians MUST pass `isGuardianOf(auth.uid, student_id)` (`403` on tampered query params). Ex-Students & Students MUST match `student_id == auth.uid` (`403` otherwise).

| Role & Verbatim Legacy Sub-Types | Fees & Billing (`/fees`) | Accounts & Payroll (`/finance`) | Student & Staff Reviews (`/evaluations`) |
|---|---|---|---|
| **1. Junior Kids** (`MaleStudentJr`, `FemaleStudentJr`) | Hidden (`403`) | Hidden (`403`) | Hidden (`403`) |
| **2. Student (Sr)** (`Student`, `MaleStudent`, `FemaleStudent`, `MaleStudentSr`, `FemaleStudentSr`) | Own `Due` & `Paid` (**server-enforced `student_id == auth.uid` — never `null`**) | Hidden (`403`) | Own Progress & Goal only |
| **3a–3b. Teacher A/B** (`Teacher`, `TeacherTypeA`, `TeacherTypeB`) | **Hidden (`403`)** (no school dues) | **Own `My Payslips` only** (read-only PDF) | Own Progress + own class students; **no peer salaries/reviews**; supervisor check-in **only** if `isSupervisorOf(targetId)` |
| **4a–4c. Guardian A–C** (`Guardian`, `GuardianTypeA`, `GuardianTypeB`, `GuardianTypeC`) | Ward `Due` & `Paid` when policy-enabled (`?student=` -> API **`?student_id=<linkedChild>`**, server checks `isGuardianOf`) | Hidden (`403`) | Read-only ward Progress |
| **5. Generic Staff** (`Staff`) | Hidden (`403`) | Own `My Payslips` only | Own received check-ins only |
| **5a. Staff Type A — Admissions** (`StaffTypeA`) | Hidden (`403`) | Own `My Payslips` only | Own received check-ins only |
| **5b. Staff Type B — HR Staff** (`StaffTypeB`) | Read-only unless explicitly granted | **HR Payroll owner:** `canManagePayroll`, `canManageSalaryStructures` (**cannot edit/approve own pay**); own `My Payslips` | **`canConductAppraisals`** (manage cycles & submit non-self check-ins; **no self-review**) |
| **5c. Staff Type C — Accounts** (`StaffTypeC`) | **Primary Fees owner:** `canManageFees`, `canReconcilePayments` (**cannot waive/reconcile own ward's fee without 2nd approver**) | **Primary Income/Expenses owner:** `canManageCashFlow`, `canDisbursePayroll` (post-HR approval; **cannot reconcile own paycheck**); own `My Payslips` | Own received check-ins only (no editing others' ratings) |
| **5d. Staff Type D — Operations** (`StaffTypeD`) | Hidden (`403`) | Own `My Payslips` only | Own received check-ins only |
| **6. Principal** (`Principal`) | **Read-only oversight** (removes live Flutter over-privileged `canReconcileFees` write) | Read-only oversight | Full read oversight + check-ins for direct reports (`isSupervisorOf`, **no self-review**) |
| **7. School Admin** (`SchoolAdmin`) | Full school fee config & audit | Full school finance/payroll config & audit | Full review oversight & cycle admin (**no self-review**) |
| **8. Trustee** (`Trustee`) | Read-only executive KPIs | **Read-only executive summaries** (fixes legacy exclusion from Finances/Payroll) | Read-only executive oversight |
| **9. Ex-Student** (`ExStudent`, `ExStudentMale`, `ExStudentFemale`) | Read-only historical receipts (**server checks `student_id == auth.uid`**) | Hidden (`403`) | Hidden (`403`) |
| **10. Guest** (`Guest`) | Public microsite fee schedule preview only | Hidden (`403`) | Hidden (`403`) |
| **11. Main** (`Main`) | Tenant-scoped read audit (explicit `schoolId`, never `?? 1`; SaaS billing in Bucket 9) | Tenant-scoped read audit | Audit only |

---

## 3. Side-by-Side 3-Platform Layout Blueprints

*Shared tokens across all 3 platforms:* `8px` grid (`4px` micro-gap), `16/12/20px` corner radii, max `5` font sizes per screen, `150ms ease-out` transitions, `minTouchTargetHeight: 52px` (including chips & dropdowns), `FontFeature.tabularFigures()` on ALL money/date/score columns, and `en_IN` single-symbol INR formatting (`₹14,160.00` — always 2 decimals).

**Async State Contract (every Fees / Finance / Reviews view):**
- **Loading:** Shimmer skeleton cards/rows matching final layout (never blank spinners).
- **Empty / Empty Search:** Plain explanation + 1 clear CTA.
- **Offline:** Slim non-blocking top banner: `"You're offline. Viewing saved receipts and payslips works; payments and edits pause until you reconnect. Your saved receipts are safe."` + `Retry`. Mid-UPI-handoff offline preserves the saved reference ID.
- **Session Expired (`401`):** Attempts silent token refresh first; preserves in-progress **Monthly Check-In notes**, **CashFlow entries**, **UPI Payment ID inputs**, and multi-head fee drafts across re-auth.
- **Sign-Out Cache Wipe:** Clears `(userId, schoolId, role, studentId)` scoped cache on sign-out.
- **System Guards:** Explicit `503` maintenance and `UserBlocked` escape screens.
- **`403` Denied:** `"You don't have permission to view this. Your school office can enable it if needed."` + `Back to Home`.
- **Error + Retry:** Plain-English error + 1-tap `Retry` (never silent `catch (_) {}`).

### 3.1 Mobile Compact (`<600px`) — 1-Tap UPI & Calm Cards

*Includes standard `NavigationBar` (`4–5` tabs), `56dp` top bar (`Context/Child Pill`, `Bell`, `Avatar`), `<=3` slots per card/row, and `1` primary headline + `1` primary CTA per screen.*

```text
Parent Fees (<600px):                  My Payslips (Staff/Teacher):         My Progress (<600px):
+------------------------------------+ +----------------------------------+ +--------------------------------+
| [Rohan v]              [Bell] (AV) | | [Sunrise v]          [Bell] (AV) | | [Sunrise v]        [Bell] (AV) |
| Fees                               | | My Payslips                      | | Progress · [Dec 2026 v]        |
| [ Due (2) ]    Paid                | | +------------------------------+ | | +------------+ +-------------+ |
| +--------------------------------+ | | | Dec 2026 · Credited          | | | | Academics  | | Attendance  | |
| | Term 3 Tuition · Due Jan 5     | | | | ₹48,500.00                   | | | | 88.5% Good | | 93% (28/30) | |
| | ₹14,160.00                 [>] | | | +------------------------------+ | | +------------+ +-------------+ |
| +--------------------------------+ | | | Nov 2026 · Credited          | | | +------------+ +-------------+ |
| | Bus Fee · 15 days left         | | | | ₹48,500.00               [>] | | | | Questions  | | Goal        | |
| | ₹4,200.00                  [>] | | | +------------------------------+ | | | 2 open     | | 75% (Close) | |
| +--------------------------------+ | | [  Download Latest PDF (52px)  ] | | +------------+ +-------------+ |
| (Tap row -> Breakdown & Pay sheet) | |                                  | | [   Update Term Goal (52px)  ] |
+------------------------------------+ +----------------------------------+ +--------------------------------+
```

- **Checkout & Payment ID Sheet (`<600px`):** Tapping `Term 3 Tuition` opens a calm bottom sheet with **`Breakdown`** (base + GST + `GSTIN` tucked cleanly away), optional **partial-payment toggle**, **`Pay ₹14,160.00 for Rohan`** CTA (*"Verified school UPI: sunrise.fees@okicici. Opens GPay, PhonePe, or Paytm."*), and **`UPI Payment ID (12 digits)`** entry. If confirmation lags: **`"Payment received — updating your receipt now. Safe to close; please don't pay again. Reference: #123456."`**
- **Staff / Admin Mobile Sheets (`<600px`):** Dedicated bottom sheets for **Verifying UPI Payment IDs** (`StaffTypeC`, swipe right = Approve / left = Reject), **Pending Staff Pay Approval** (`StaffTypeB` with confirmation gate), **Income/Expense Receipt Camera Scan**, and a **10-step Monthly Check-In stepper** with **`DEC '26`** pills.

### 3.2 Web Medium (`600–1199px`) — WhatsApp Web 2-Pane Split

*Persistent `72px` compact icon-only `NavigationRail`. Strictly 2-pane (`>= 720px` inner `LayoutBuilder`, i.e., viewport `>= 792px`; single-pane push below `792px`). **Never show a 3rd column below `1440px`.** Independent pane scroll (no outer `AppPageScaffold(scrollable: true)`).*

- **Fees & Billing:** Role-gated tabs (`Due`, `To Verify`, `Paid`, `Fee Schedules`, `Settings`). Flat `280–340px` master + fluid detail (`UPI / Bank Payment ID` submit/verify, PDF receipt preview, inline documents).
- **Accounts & Payroll:** 4 tabs (`Income & Expenses`, `Staff Pay`, `Pay Structures`, `My Payslips`).
- **Student & Staff Reviews:** 4 detail sections (`Academics`, `Attendance`, `Feedback & Doubts`, `Goals & Growth`) + `Monthly Check-In` & `Reporting Team`.

**Deep-Link URL Contracts** *(frontend router uses `?school=<id>&student=<id>`, mapped to backend API **`?student_id=<linkedChild>`**; `Back` clears `:id` / `?sheet=`)*:
- `/app/:role/fees[/:tab/:id]?school=<id>&student=<id>&month=YYYY-MM&from=<d>&to=<d>&filter=<key>&q=<term>&sheet=create|collect|csv|reconcile` (`dues|verify|receipts|schedules|settings`)
- `/app/:role/finance[/:tab/:id]?school=<id>&month=YYYY-MM&from=<d>&to=<d>&filter=<key>&q=<term>&sheet=entry|package|release|neft` (`ledger|payroll|structures|payslips`)
- `/app/:role/evaluations[/:tab/:id]?school=<id>&student=<id>&month=YYYY-MM&filter=<key>&q=<term>&sheet=review|goal` (`students|staff|check-ins|hierarchy`)

**Keyboard Shortcuts** *(`1–5` reserved for global rail/sidebar nav; ALL single-key shortcuts suppressed inside `EditableText`)*:
- `Cmd/Ctrl+K` palette, `/` pane search, `j/k` or `↑/↓` row nav, `Enter` open detail, `Tab`+Arrow/stepper in Monthly Check-In, **`Cmd/Ctrl+Enter` Save & Next Pending**, `Esc` close sheet -> clear search -> clear selection -> restore `Today's Pulse` on `1200–1439px`.

### 3.3 Desktop Expanded (`>=1200px`) — Finance & Review Workstations

*Persistent collapsible `248↔64px` `AyaDesktopSidebar` (`Cmd/Ctrl+B`). Fluid `maxWidth: null` tables. On **`1200–1439px`**, strictly **2 panes** (in Monthly Check-In, Attendance/School Avg/Previous Score appear in a collapsible header strip or drawer so laptop principals never score blind). **3-pane (`220px` + `>=560px` + `360px`) opens ONLY at `>=1440px`** (or `>=1264px` with collapsed `64px` sidebar).*

**A. Fee Collection & Verification Console**
```text
+-------+----------------------------------------+-----------------------+
|248/64 | [Due | To Verify | Paid | Schedules]   | Inspector (360px)     |
| Fees* | [/Search] [Class v] [Status v] [Remind]| Asha P. · Term 3      |
| Accts | [x] Student | Plan | Due     | Status  | [Cash|Cheque|UPI][Amt]|
| Review| [x] Asha P. | T3   | ₹14,410 | Overdue | [Full Due] [Sibling+] |
|       | [ ] Rohan D | T3   | ₹14,160 | Verify  | [Attached Proof Doc]  |
|       | [ ] Kabir S | Lab  |  ₹2,500 | Paid PDF| [Save & Print Receipt]|
+-------+----------------------------------------+-----------------------+
```
*Term Day counter fixes:* Always targets the **selected** student (never `unpaidBills.first`); keyboard-only collect loop (`Full Due` fill, `Save & Print & Next`), sibling bundle checkout, partial payments, cheque clearing/bounce lifecycle (with confirm gate), void/reverse receipt, and day-end cash/cheque/UPI closing tally.

**B. Monthly Staff Pay Run & Separate Income/Expenses Ledger**
```text
+-------+----------------------------------------+-----------------------+
|248/64 | [Income & Exp | Staff Pay | Structures]| Slide-Over (360–400px)|
|       | Dec 2026: 45 Staff · Ready · ₹21.4L    | Rohan D. · Sr. Math   |
|       | [Clone Last] [Check Blockers][Pay 45]  | Earnings   [+ Add]    |
|       | Staff Name  | Gross  | Ded    | Net    |  Basic 40k · HRA 10k  |
|       | Rohan D.    | ₹55.0k | ₹5.0k  | ₹50.0k | Deductions [+ Add]    |
|       | Meera K.    | ₹48.0k | ₹4.5k  | ₹43.5k |  PF / ESI / PT / TDS  |
|       | [Download Bank Payment Sheet]          | Sticky: Net ₹50,000   |
+-------+----------------------------------------+-----------------------+
```
*Separate `Income & Expenses` tab:* Exact-date entries, petty-cash float balance, `Save & Add Another` (retains date/mode), duplicate invoice #/GSTIN warning, inline invoice scan, and **Export for Accountant (Tally XML / Excel CSV)** with ledger mapping. *`Staff Pay` close:* Pre-flight blocker check (missing IFSC/account, negative net, unapproved unpaid leave), Locked/Reopen audit state, partial-bounce retry, and bulk `Pay Staff` confirm dialog.

**C. Student & Staff Reviews + Monthly Check-In Station**
```text
+-------+-----------------+---------------------+-----------------------+
|248/64 | Cohort (220px)  | Monthly Check-In    | Context (>=1440px)    |
|       | [Pending only]  | 1. Punctuality[1-5] | Att: 25/28 (89.3%)    |
|       | Dec 2026 (28)   | ..10. Judgement [5] | School Avg: 88.5%     |
|       | > Rohan D [Wait]| Notes (Saved 4s ago)| Prev: 4.4 -> 4.6      |
|       |   Meera K [4.6] | [Submit & Next ⌘↵]  | Past Check-Ins        |
+-------+-----------------+---------------------+-----------------------+
```

---

## 4. Financial Integrity, Idempotency, Privacy & Safety Contract

1. **Integer Paise Arithmetic & Finite Bounds:** Store/compute all money as **integer paise** (`int`, e.g., `1416000` = `₹14,160.00`) across API and Dart models; **ban `.toStringAsFixed(0)`** paise truncation. Validate finite non-negative bounds (`0 <= taxRate <= 100`, `0 < installments <= 24`, `0 <= lateFee`, `0 < payment <= balanceDue` unless excess-credit flow, `deductions <= gross`).
2. **Idempotency & Zero Double-Charge:** **Every** financial mutation — `createFeeUpiIntent`, `submitFeeUtr`, `collectCounterFee`, `reconcileFeeUtr`, `reconcileBankStatementCsv`, `createPayrollRun`, `payEmployeeSalary`, `createUpdateCashFlow`, **fee schedule create/edit**, **salary package create/edit**, **cheque bounce/clearing transitions**, **fee reminders**, and **delete actions** — sends a deterministic **`Idempotency-Key` / `client_tx_id`** with capped exponential backoff + jitter on transient network failures. **Ban client-forged unsigned `upi://pay` QR fallbacks** and **`addPostFrameCallback` retry storms**. **Ban trusting raw Android `upi://pay` `Status=SUCCESS`** without server verification/webhook/payment-ID reconciliation.
3. **Mandatory Confirmation Gates & Anti-Self-Dealing:** Explicit confirmation dialog (showing employee count + total ₹ amount, or irreversible impact) required for **Payroll Release/Disbursement**, **Payment Verification Approval**, **Cheque Bounce / Reversal**, and **all Fee/CashFlow/Package deletes**. Server enforces `targetEmployeeId != actorEmployeeId` and `isSupervisorOf(target)` on check-ins/approvals, blocks `StaffTypeB` from editing/approving their own pay structure, and blocks `StaffTypeC` from waiving/reconciling their own paycheck or ward's fee invoice without a second approver.
4. **Zero Cross-Tenant `?? 1` / `1001` Fallbacks & Zero Silent Mocks:** Ban `school_id ?? 1`, `studentId ?? 1001`, `entityId: 1`, and `studentId: null` for non-admin roles. Enforce server-side `isGuardianOf(auth.uid, student_id)` and `student_id == auth.uid` (`403` on tampered query params). Delete silent `Mock*Api` production fallbacks. Zero consumer Gemini API on under-18 reviews/goals; zero child camera biometrics.

---

## 5. Concrete Delta vs. Current `stacks/flutter/`

| File | Current Issue / Gap | Required Change After Approval |
|---|---|---|
| `lib/core/finance/finance_payroll_models.dart` & `http_finance_payroll_api.dart` | IEEE-754 `double` money (`L152, 155–157, 360–367, 833–838`; *note: `L153` `taxRate` is `%` and `L154` `taxTitle` is `String`*); `?? 1` fallbacks (`L168, 272, 420, 725, 760, 859, 910, 1244, 1333, 1343, 1402, 1558`); **zero `Idempotency-Key`/`client_tx_id`** on all **7** `postJson` write mutations (`http_finance_payroll_api.dart:242–312, 461–503`). | Migrate currency fields to integer paise; delete `?? 1` fallbacks; attach deterministic `Idempotency-Key` + backoff with jitter on every mutation. |
| `lib/features/fees/fees_view.dart` | Silent `Mock*Api` (`L56–73`); `MediaQuery.sizeOf` (`L137, 1101`); `addPostFrameCallback` retry storm (`L607–612`); client-forged unsigned `upi://pay` fallback (`L779–780`); raw `gstin` upfront (`L788`); `dateExpiry!.substring(0, 10)` `RangeError` (`L792`); unconfirmed approve/delete/disburse (`L820–831, 1004–1029, 1195–1202, 1286–1293, 1615–1622, 1778–1785, 1978–1998`); Counter Collection grabs `unpaidBills.first` (`L940`); `%PDF-1.4` jargon (`L1013, 2027`); stale controllers in `_UpiGstSettingsTabState` (`L1319–1343`); `.toStringAsFixed(0)` truncation (`L1336, 1341`); unvalidated inputs (`L1412–1461`); `1001` fallback (`L1513`); `ListTile.trailing` overflow (`L1582`). | Delete silent mock, retry storm, forged QR & `1001`; guard `dateExpiry` length; add confirmation dialogs + Payment ID input; collect **selected** student; plain `"PDF Receipt"`; `didUpdateWidget` controller sync; remove `.toStringAsFixed(0)`; add bounds checks; split into URL-synced 2-pane/3-pane consoles. |
| `lib/features/fees/fees_view_model.dart` | Silent `Mock*Api` (`L37`); hardcoded `2026-12`/`2027-01` (`L69`); grants `Principal` `canReconcileFees` (`L85–91`); hides Payroll Runs from HR (`visiblePayrollTabs`, **`L130`**); `visibleFeesTabs` leaks `duesAndUpi`/`paidLedger` to teachers/staff (`L119–126`); passes `studentId: null` (`L279`); `?? 1`/`1001` fallbacks (`L290–293, 312`); swallowed error (`L304`). | Dynamic month picker; Principal read-only; HR Payroll access; fail-closed `visibleFeesTabs` & `studentId` scoping; remove fallbacks & surface real errors. |
| `lib/features/fees/fees_sheets.dart` | `.toStringAsFixed(0)` truncation (`L60, 216, 219, 225, 363, 375, 380, 384, 620, 754, 779–782`); unguarded `.first` (`L68`); allows overpayments/`Infinity` (`L103–107`); negative tax/lateFee/`installments <= 0`/`deductions > gross` (`L278–329, 485–572, 839–891`); hardcoded 2 fee items & 4 salary fields. | Integer paise + finite range validation; guard empty lists; dynamic 5–8 fee heads + `+ Add Earning`/`+ Add Deduction` repeater with live Net Pay; inline voucher scan. |
| `lib/features/evaluations/evaluations_view.dart` & `evaluations_view_model.dart` | Silent `Mock*Api` (`L36–37`); header `720` vs split `840` mismatch (`L53–55`); fixed `height: 820` (`L70`); hardcoded months (`L262`); `masterWidth: 420` & uncapped `depth * 20` (`L603, 631`); **any teacher/staff can rate anyone incl. self** (`view_model:67–82`, `view:678–680, 886–938`); `?? 1`/`1001` (`view_model:107–132`, `view:841`); swallowed errors (`view_model:182, 313–319`). | Delete mock & fallbacks; `Overview` + 10-item `Monthly Check-In` with autosave, `Pending only` & attendance context; dynamic months; enforce `isSupervisorOf` + anti-self-review; cap tree indent; surface real errors. |
| `lib/features/campus_ops/campus_ops_view.dart` & `campus_ops_view_model.dart` | Silent `Mock*Api` (`L53–57`); `entityId: 1` fallbacks (`view:308, 357`; `view_model:73, 88`); any teacher/staff can approve all multi-tier requests (`view_model:110–125`); ad-hoc `<680` breakpoint (`L929`); unguarded `.first` (`L1540, 1663`); swallowed errors (`view_model:283–644, 540`). | Delete mock & fallbacks; strict tier RBAC; 2-pane split; guard `.first`; surface real errors. |
| `packages/aya_ui/lib/src/app_master_detail_scaffold.dart` & `app_page_scaffold.dart` | `splitBreakpoint=840` (`L45`), `assert(maxWidth <= 1120)` (`L18`). | Align to `splitDetailMin (720)`, `wideInspectorMin (1440)`, and fluid `maxWidth: null` tables. |

---

## 6. Ranked 200% Product Upgrades & Moonshots (Bucket 6 -> Logged in `IDEAS_LEDGER.md`)

*UI copy note:* In user-facing screens, label these simply as **`Zero-fee school UPI`**, **`Upload Bank Statement`**, and **`Export for Accountant (Tally / Excel)`** (keep internal terms like `Zero-MDR`, `BYO`, `MT940`, and `idempotently` in engineering docs only).

| ID | Upgrade | Effort | Impact | Summary |
|---|---|---|---|---|
| `B6-1` | **Zero-MDR UPI QR + Optional Gateway Checkout** | `M` | Pitch-Winner | Invoice-tagged UPI QR/link works with zero-fee school UPI or optional BYO Razorpay/Cashfree, using `fee_student_id + client_tx_id` idempotency keys and backoff retry to prevent double-charges. |
| `B6-2` | **Instant 80C/GST Receipt PDF + Family Bundles** | `M` | Pitch-Winner | Combines sibling dues into one checkout with deterministic scholarship/sibling waivers, generating numbered QR-verified PDF receipts (tuition 80C + GST split, `en_IN` ₹) for 1-tap WhatsApp share. |
| `B6-3` | **Fee Aging Radar & Throttled Reminders** | `S` | High | Replaces raw pending lists with 0–15 / 16–30 / 31–60 / 60+ day aging buckets, class collection %, and 1-tap idempotent WhatsApp/push reminders skipping paid or waived accounts. |
| `B6-4` | **1-Click Attendance-Synced Payroll & NEFT Export** | `M` | Pitch-Winner | Replaces 20-checkbox forms with dynamic templates, pulls deterministic unpaid leave from leaves, calculates PF/ESI/PT/TDS, locks months atomically, and exports **Download Bank Payment Sheet** + PDF payslips. |
| `B6-5` | **Auto-Posted Income/Expenses & Tally/CA Export** | `S` | High | Auto-posts collected fees and released payroll idempotently into monthly ledgers with single-`₹` charts, category budgets, and 1-click **Export for Accountant (Tally / Excel)**. |
| `B6-6` | **4-Pillar Evidence-Backed Appraisal Studio** | `M` | High | Collapses 11–13 evaluation tabs into `Academics / Attendance / Feedback / Goals`, fixes the review NPE crash, and pre-fills 10-item **Monthly Check-In** forms with deterministic metrics. |
| `B6-M1` | **Moonshot: Zero-MDR Bank Statement Auto-Reconciler** | `L` | Pitch-Winner | Drop any Indian bank CSV/MT940 statement; deterministic rules match payment reference, amount, and invoice tag to clear 500+ UPI/NEFT fees idempotently, saving ₹2–5L/year in gateway fees. |
| `B6-M2` | **Moonshot: Deterministic 12-Month Cash-Runway Simulator** | `L` | Pitch-Winner | Boardroom slider model projecting monthly surplus/deficit from fee installments, collection curves, payroll packages, and planned hires; 100% deterministic, zero AI. |

*Recommended top 2 to build first:* **`B6-1` (Zero-fee school UPI QR + Optional Gateway Checkout)** and **`B6-4` (1-Click Attendance-Synced Payroll & Bank Payment Sheet)** — added to `IDEAS_LEDGER.md` under **Proposed (Pending User Pick)**.
