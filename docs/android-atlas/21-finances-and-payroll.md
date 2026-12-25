# Domain 21: Finances & Payroll

Covers monthly school cash flow ledgers, payroll cycles, employee salary packages (up to 10 earnings + 10 deductions components), personal payslip history, and the legacy 2016 hardcoded salary breakdown prototype.

---

## Domain Inventory & Capture Summary

| Screen ID | Artifact | Type | FQCN | Capture Status & Screenshot |
|---|---|---|---|---|
| `21.1` | `FinancesActivity` | Activity (4 Tabs) | `in.thinktek.aayaa.ui.activity.viewpager.FinancesActivity` | `captured` (tabs rendered below) |
| `21.2` | `CashFlowMonthlyFragment` | Fragment (Tab 0) | `in.thinktek.aayaa.ui.fragment.finances.CashFlowMonthlyFragment` | `captured` — `marketing/screenshots/android-atlas/21-finances-and-payroll/finances-cash-flow-monthly.png` |
| `21.3` | `SalariesMonthlyFragment` | Fragment (Tab 1) | `in.thinktek.aayaa.ui.fragment.finances.SalariesMonthlyFragment` | `captured` — `marketing/screenshots/android-atlas/21-finances-and-payroll/finances-salaries-monthly.png` |
| `21.4` | `SalariesPackagesFragment` | Fragment (Tab 2) | `in.thinktek.aayaa.ui.fragment.finances.SalariesPackagesFragment` | `captured` — `marketing/screenshots/android-atlas/21-finances-and-payroll/finances-salaries-packages.png` |
| `21.5` | `SalariesEmployeesFragment` | Fragment (Tab 3) | `in.thinktek.aayaa.ui.fragment.finances.SalariesEmployeesFragment` | `captured` — `marketing/screenshots/android-atlas/21-finances-and-payroll/finances-salaries-employees.png` |
| `21.6` | `SalariesMyFragment` | Fragment (Workflow Tab 5) | `in.thinktek.aayaa.ui.fragment.finances.SalariesMyFragment` | `captured` — `marketing/screenshots/android-atlas/21-finances-and-payroll/salaries-my.png` |
| `21.7` | `SalaryListActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.finances.SalaryListActivity` | `captured` — `marketing/screenshots/android-atlas/21-finances-and-payroll/salary-list-monthly.png` |
| `21.8` | `CreateEditViewSalaryActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.finances.CreateEditViewSalaryActivity` | `captured` — `marketing/screenshots/android-atlas/21-finances-and-payroll/create-edit-salary.png` |
| `21.9` | `CashFlowMonthlyListActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.finances.CashFlowMonthlyListActivity` | `captured` — `marketing/screenshots/android-atlas/21-finances-and-payroll/cash-flow-monthly-list.png` |
| `21.10` | `CreateEditViewCashFlowActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.finances.CreateEditViewCashFlowActivity` | `captured` — `marketing/screenshots/android-atlas/21-finances-and-payroll/create-edit-cash-flow.png` |
| `21.11` | `SingleSalaryFragment` | Fragment (Legacy Prototype) | `in.thinktek.aayaa.ui.fragment.SingleSalaryFragment` | `dead_unwired` (embedded only in unused `WorkFragment`; zero `ViewPager*Adapter` or `Activity` callers) |

---

## Global Role Permissions Matrix (Domain 21)

Drawer entry (`R.id.salaries` -> `FinancesActivity`) is present only in `nav_menu_school_admin_drawer.xml` and `nav_menu_staff_type_b_drawer.xml`. `StaffTypeC` and `StaffTypeD` receive `SalariesMonthlyFragment` directly on `MainActivity` Tab 3 (`ViewPagerMainActivityAdapter`). Employees (`TeacherTypeA/B`, `StaffTypeA/B/C/D`, `Principal`) view their own payslips in `WorkflowActivity` Tab 5 (`SalariesMyFragment`).

| Role / Sub-Tier | `FinancesActivity` (Cash Flow, Monthly Payroll, Packages, Employees) | `SalariesMonthlyFragment` (via `MainActivity` Tab 3) | `SalariesMyFragment` (`WorkflowActivity` Tab 5) | `SalaryListActivity` (Release / Notify) | `CreateEditViewSalaryActivity` | `CashFlowMonthlyListActivity` & `CreateEditViewCashFlowActivity` |
|---|---|---|---|---|---|---|
| `JuniorKids` | — | — | — | — | — | — |
| `Student` | — | — | — | — | — | — |
| `TeacherTypeA` | — | — | View | — | — | — |
| `TeacherTypeB` | — | — | View | — | — | — |
| `GuardianTypeA` | — | — | — | — | — | — |
| `GuardianTypeB` | — | — | — | — | — | — |
| `GuardianTypeC` (unwired) | — | — | — | — | — | — |
| `StaffTypeA` | — | — | View | — | — | — |
| `StaffTypeB` | View | — | View | View / Release / Notify | View / Edit | View / Create / Edit / Delete |
| `StaffTypeC` | — | View | View | View (read-only) | View | — |
| `StaffTypeD` | — | View | View | View (read-only) | View | — |
| `Principal` | — | — | View | — | — | — |
| `SchoolAdmin` | View | — | — | View / Release / Notify | View / Edit | View / Create / Edit / Delete |
| `Trustee` | — | — | — | — | — | — |
| `ExStudent` | — | — | — | — | — | — |
| `Guest` | — | — | — | — | — | — |
| `Main` | — | — | — | — | — | — |

---

## Screen Specifications

### `21.1` `FinancesActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.FinancesActivity`
- **Capture Status:** `captured` (host shell across `finances-cash-flow-monthly.png` .. `finances-salaries-employees.png`)
- **Purpose & Navigation Path:** Four-tab payroll and cash-flow hub. Reached from `MainActivity` left drawer (`R.id.salaries`) for `SchoolAdmin` and `StaffTypeB`. Accepts `pager_position: Int` (0–3).
- **UI Anatomy:**
  - Layout: `activity_base_1` (`Toolbar`, `TabLayout #tab_layout` with `ViewPagerFinanceAdapter`, `NavigationView` drawer).
  - Tabs (`ViewPagerFinanceAdapter`):
    - Tab 0 (`CASH FLOW`): `CashFlowMonthlyFragment`
    - Tab 1 (`SALARY MONTHLY`): `SalariesMonthlyFragment`
    - Tab 2 (`PACKAGES`): `SalariesPackagesFragment`
    - Tab 3 (`EMPLOYEES`): `SalariesEmployeesFragment`
  - Toolbar Menu: `menu_assign_frag` (search filter delegated to child fragments).
- **Legacy API Contract:** Host Activity delegates all API calls to child fragments.
- **Material 3 UX Modernization Notes:** Merge `SALARY MONTHLY`, `PACKAGES`, and `EMPLOYEES` into a unified Payroll workspace with a sticky current-month summary header and adaptive 2-pane detail on tablet/desktop (`stacks/flutter/`).

### `21.2` `CashFlowMonthlyFragment`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.finances.CashFlowMonthlyFragment`
- **Screenshot:** `marketing/screenshots/android-atlas/21-finances-and-payroll/finances-cash-flow-monthly.png` (`captured`)
- **Purpose & Navigation Path:** Displays monthly income vs. expense summaries grouped under `CURRENT MONTH` and `PREVIOUS` expandable headers; tapping a month card navigates to `CashFlowMonthlyListActivity`.
- **UI Anatomy:**
  - Layout: `fragment_template_1` (`SwipeRefreshLayout`, `RecyclerView #recycler_view`, `AVLoadingIndicatorView`, `text_view_instruct` / `image_view_instruct`).
  - Card fields (`CashFlowMonthsSubItem`): Header banner (`for_the_month_of` + net `Total`), dual `FitChart` donut dials (`Earnings` vs `Deductions`), and up to 10 category breakdown rows (`Student fee`, `Salaries`, etc.).
  - Empty / Error State: `General.setPullDownToRefreshImageAndText` or `General.setServerErrorImageAndText`.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/cashFlow/listOfCashFlow` via `DatabaseCashFlowMonthsService`
  - Request params: `user_id`, `user_prime_id`, `user_account_id`, `user_sub_account_type`, `public_api_token`, `is_prime`, `is_compressed`, `school_id`, `type` (`"monthly"`), `cash_flow_monthly_id` (`0`).
  - Response (`CashFlowMonthsObjectModel`): `error` (`boolean`), `error_message` (`String`), `cash_flow` (`List<CashFlowMonthsModel>`: `1:cashFlowMonthlyId(int)`, `2:forTheMonthOf(String)`, `3:earnings(double)`, `4:deductions(double)`, `5:forTheMonthOfAbb(String)`, `6:listOfCashFlowMonthEarningsHeadersModel`, `7:listOfCashFlowMonthDeductionsHeadersModel`).
  - MySQL Tables: `cash_flow_monthly`, `cash_flow` (note: missing from 2019 `00_baseline_structure.sql`; reconciled in `stacks/db/mysql/migrations/003_aya_wave_b_reconcile.sql`).
- **Material 3 UX Modernization Notes:** Live capture shows `"₹88.50 ₹"` double currency symbol bug (`NumberFormat` + literal `" ₹"` suffix) and empty gray `FitChart` rings until tapped. Replace with `fl_chart` or native M3 bar comparison, single `₹` currency formatting, and interactive month drilldown.

### `21.3` `SalariesMonthlyFragment`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.finances.SalariesMonthlyFragment`
- **Screenshot:** `marketing/screenshots/android-atlas/21-finances-and-payroll/finances-salaries-monthly.png` (`captured`)
- **Purpose & Navigation Path:** Lists payroll months with release/upload counts (`Uploaded X / Y employees`). Rendered in `FinancesActivity` Tab 1 (`SchoolAdmin`/`StaffTypeB`) and `MainActivity` Tab 3 (`StaffTypeC`/`StaffTypeD`). Tapping a row opens `SalaryListActivity` with `type="salary_month"`, `select_id=salaryMonthId`, `is_released`, `is_uploaded`.
- **UI Anatomy:** `fragment_template_1`, search menu `menu_just_search_white`, expandable `CURRENT MONTH` / `PREVIOUS` sections.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/salary/listOfMonthsOfSalary` via `DatabaseSalaryMonthsService`
  - Request params: `user_id`, `user_prime_id`, `user_account_id`, `user_sub_account_type`, `public_api_token`, `is_prime`, `is_compressed`, `school_id`.
  - Response (`SalaryMonthsObjectModel`): `error`, `error_message`, `months` (`List<SalaryMonthsModel>`: `1:salaryMonthId(int)`, `2:forTheMonthOf(String)`, `3:isUpload(int)`, `4:isReleased(int)`, `5:dateSalaryReleased(String)`, `6:forTheMonthOfAbb(String)`, `7:totalNumberOfEmployees(int)`, `8:totalNumberOfSalaryUploadedEmployees(int)`).
  - MySQL Tables: `salary_month`, `salary`.
- **Material 3 UX Modernization Notes:** Add status chips (`Draft`, `Uploaded`, `Released`) with clear release date metadata instead of plain integer counts.

### `21.4` `SalariesPackagesFragment`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.finances.SalariesPackagesFragment`
- **Screenshot:** `marketing/screenshots/android-atlas/21-finances-and-payroll/finances-salaries-packages.png` (`captured`)
- **Purpose & Navigation Path:** Lists reusable/assigned employee salary package cards in `FinancesActivity` Tab 2. Tapping a card opens `CreateEditViewSalaryActivity` with serialized `salary_model` JSON and `salary_id`.
- **UI Anatomy:** `fragment_template_1`, search filter (`menu_just_search_white`). Card displays employee avatar/initials (`RD`), name, job title, `TOTAL` net band, and dual `FitChart` Earnings vs Deductions dials.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/salary/listOfSalaries` (`type="packages"`) via `DatabaseSalaryListService`
  - Response (`SalaryObjectModel`): `salaries` (`List<SalaryModel>`: `1:salaryId` .. `b8:isTemplate`).
  - MySQL Tables: `salary`, `salary_earnings`, `salary_deductions`.
- **Material 3 UX Modernization Notes:** Replace fixed 10+10 component slots (`earningsTitleOne..Ten`) with dynamic line-item chips and show `Net Pay = Earnings - Deductions` prominently.

### `21.5` `SalariesEmployeesFragment`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.finances.SalariesEmployeesFragment`
- **Screenshot:** `marketing/screenshots/android-atlas/21-finances-and-payroll/finances-salaries-employees.png` (`captured`)
- **Purpose & Navigation Path:** Directory of school employees in `FinancesActivity` Tab 3; tapping an employee opens `SalaryListActivity` (`type="employee"`, `select_id=employeeId`) to view or manage that employee's salary history.
- **UI Anatomy:** `fragment_template_1` with employee cards (`userName`, `jobTitle`, online/present indicator, avatar/initials, active tasks count).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/employee/listOfEmployees` via `DatabaseSalariesEmployeesService`
  - Request params: standard auth + `type`.
  - Response (`WorkflowUnAssignedEmployeesObjectModel`): `employees` (`List<WorkflowUnAssignedEmployeesModel>`: `1:employeeId`, `2:userName`, `3:userAbb`, `4:userLastSeen`, `5:employeeUserSubAccountType`, `6:userHasImage`, `7:userImageLink`, `8:userIsOnline`, `9:employeeIsPresentTodayText`, `a:jobTitle`, `b:numberOfActiveTasks`, `c:contactExists`, `d:contactId`, `e:employeeUserPrimeId`, `f:employeeUserAccountId`).
  - MySQL Tables: `employee_supervisors`, `prime_users`, `school_teachers`, `school_staff`.
- **Material 3 UX Modernization Notes:** Unify with `SchoolUsers` directory using a role-filtered search list instead of duplicating `employee/listOfEmployees` calls across Finance and Workflow modules.

### `21.6` `SalariesMyFragment`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.finances.SalariesMyFragment`
- **Screenshot:** `marketing/screenshots/android-atlas/21-finances-and-payroll/salaries-my.png` (`captured`)
- **Purpose & Navigation Path:** Employee self-service payslip history hosted in `WorkflowActivity` Tab 5 (`SALARIES`) for `TeacherTypeA/B`, `StaffTypeA/B/C/D`, and `Principal`.
- **UI Anatomy:** `fragment_template_1`, renders `SalaryModel` cards showing `Package` / month header, net total, and Earnings vs Deductions dials.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/salary/listOfSalaries` (`type="my"`, `select_id=USER_ACCOUNT_ID`) via `DatabaseSalaryListService`.
  - Response (`SalaryObjectModel`) / MySQL Tables: `salary`, `salary_earnings`, `salary_deductions`, `salary_month`.
- **Material 3 UX Modernization Notes:** Provide downloadable PDF payslip export and hide `CreateEditViewSalaryActivity` edit affordances when opened from read-only self-service context.

### `21.7` `SalaryListActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.list.finances.SalaryListActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/21-finances-and-payroll/salary-list-monthly.png` (`captured`)
- **Purpose & Navigation Path:** Displays all employee salary records for a selected month (`type="salary_month"`) or all monthly slips for a selected employee (`type="employee"`). Reached from `SalariesMonthlyFragment`, `SalariesEmployeesFragment`, or employee profile forms.
- **UI Anatomy:**
  - Layout: `activity_base_attendance_list` (`RecyclerView #recycler_view`, `SwipeRefreshLayout`, search menu `menu_just_search_white`).
  - Action FAB Stack (4 FABs): `#fab_button_1` (`fabSend` / back), `#fab_button_2` (`fabLock` — release payroll), `#fab_button_3` (`fabNotify` — push salary notification), `#fab_button_4`.
  - Dialogs: Two confirmation `AlertDialog`s (`"Release salaries"` and `"Salary notification"`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/salary/listOfSalaries` (`select_id`, `type`)
  - `POST /api/salary/notifySalarySent` (`salary_month_id`, `employee_attendance_daily_id`) -> `ResponseObjectModel`.
  - MySQL Tables: `salary`, `salary_month`, `salary_earnings`, `salary_deductions`.
- **Material 3 UX Modernization Notes:** Replace 4 stacked raw FABs (which overlap list cards in `salary-list-monthly.png`) with a clean M3 top app bar action (`Release & Notify`) or bottom sheet confirmation.

### `21.8` `CreateEditViewSalaryActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.finances.CreateEditViewSalaryActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/21-finances-and-payroll/create-edit-salary.png` (`captured`)
- **Purpose & Navigation Path:** Full payroll line-item editor for creating or updating an employee's salary structure. Opened from `SalariesPackagesFragment`, `SalaryListActivity`, or `SalariesMyFragment` with `salary_id`, `activity_title`, `salary_model` (JSON), and `show_employee`.
- **UI Anatomy:**
  - Layout: `activity_create_edit_view_salary` (scroll of 20 component cards + employee header card).
  - Form Fields:
    - Employee card (`#card_view_employee`: avatar/initials, name, job title).
    - 10 Earnings blocks (`#check_box_has_earnings_one..ten`, `#edit_text_title_earnings_one..ten` `textCapSentences` max 150 chars, `#edit_text_amount_earnings_one..ten` `numberDecimal` max 10 chars).
    - 10 Deductions blocks (`#check_box_has_deductions_one..ten`, `#edit_text_title_deductions_one..ten`, `#edit_text_amount_deductions_one..ten`).
  - Note: Legacy XML copy-paste bug labels checkboxes 2–10 as `"Has earnings component 1"` / `"Has deductions component 1"`.
  - Dual FABs: `#fab_edit` (toggle edit mode) and `#fab_send` (submit).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/salary/createUpdateSalary`
  - Request params: standard auth + `salary_id`, `number_of_earnings_components`, `number_of_deductions_components`, `earnings_title_one..ten`, `earnings_amount_one..ten`, `deductions_title_one..ten`, `deductions_amount_one..ten`.
  - Response: `ResponseObjectModel` (`response`, `error`, `error_message`).
  - MySQL Tables: `salary`, `salary_earnings`, `salary_deductions`.
- **Material 3 UX Modernization Notes:** Replace 20 hardcoded checkbox/input pairs with a dynamic `+ Add Earning` / `+ Add Deduction` repeater list with live calculated Gross, Deductions, and Net Pay summary pinned at the bottom.

### `21.9` `CashFlowMonthlyListActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.list.finances.CashFlowMonthlyListActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/21-finances-and-payroll/cash-flow-monthly-list.png` (`captured`)
- **Purpose & Navigation Path:** Line-item income and expense ledger for a selected month (`cash_flow_monthly_id`). Tapping an item opens `CreateEditViewCashFlowActivity` in edit/view mode; FAB (`#fab_button_1`) opens it in `type="create"` mode for `SchoolAdmin` and `StaffTypeB`. *(Initial polymorphic fixture issue where `POST /api/cashFlow/listOfCashFlow` returned `CashFlowMonthsObjectModel` for detail requests was resolved on the sandbox.)*
- **UI Anatomy:** `activity_base_1_list` (`RecyclerView #recycler_view`, `SwipeRefreshLayout`, `#fab_button_1` add/back toggle, search menu `menu_just_search_white`, expandable `Income` / `Expense` sections via `CashFlowSubItem`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/cashFlow/listOfCashFlow` (`cash_flow_monthly_id`, `type`, `user_sub_account_type`)
  - Expected Response (`CashFlowObjectModel`): `cash_flow` (`List<CashFlowModel>`: `1:cashFlowId(int)`, `2:isIncome(int)`, `3:type(String)`, `4:amount(double)`, `5:cashFlowTitle(String)`, `6:createdByUserName(String)`, `7:createdByUserHasImage(int)`, `8:createdByUserImageLink(String)`, `9:createdByUserAbb(String)`, `a:createdByUserSubAccountType(String)`, `b:dateCreated(String)`).
  - MySQL Tables: `cash_flow`, `cash_flow_monthly`, `cash_flow_fees`, `cash_flow_salaries` (`003_aya_wave_b_reconcile.sql`).
- **Material 3 UX Modernization Notes:** Split `listOfCashFlow` into separate OpenAPI endpoints (`GET /api/v1/finance/cash-flow/months` and `GET /api/v1/finance/cash-flow/entries?month_id=`) so two incompatible models never collide on one route.

### `21.10` `CreateEditViewCashFlowActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.createEditView.finances.CreateEditViewCashFlowActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/21-finances-and-payroll/create-edit-cash-flow.png` (`captured`)
- **Purpose & Navigation Path:** Create, edit, or soft-delete an income/expense entry under a `cash_flow_monthly_id`. Opened from `CashFlowMonthlyListActivity` (`type="create"` or `"view"`).
- **UI Anatomy:**
  - Layout: `activity_create_edit_view_cash_flow` (`menu_template`, `AlertDialog` discard/delete confirmation).
  - Form Fields: `#check_box_is_income` (`"Is income"`), `#edit_text_cash_flow_type` (`"Enter cash flow type ..."`), `#edit_text_title` (`"Enter title ..."`), `#edit_text_amount` (`numberDecimal`), `#check_box_delete` (`"Delete record"`), dual FABs (`#fab_edit`, `#fab_send`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/cashFlow/createUpdateCashFlow`
  - Request params: standard auth + `type`, `cash_flow_id`, `cash_flow_monthly_id`, `is_income`, `cash_flow_type`, `title`, `amount`, `is_deleted`.
  - Response: `ResponseObjectModel`.
  - MySQL Tables: `cash_flow`, `cash_flow_monthly` (`003_aya_wave_b_reconcile.sql`).
- **Material 3 UX Modernization Notes:** Replace the `"Is income"` checkbox and free-text `cash_flow_type` input with an M3 `SegmentedButton` (`Income` / `Expense`) and a category dropdown (`Tuition Fee`, `Payroll`, `Maintenance`, `Utilities`, `Other`), plus a proper destructive `Delete` button instead of a `"Delete record"` checkbox.

### `21.11` `SingleSalaryFragment` (Legacy 2016 Prototype)
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.SingleSalaryFragment`
- **Capture Status:** `dead_unwired` (instantiated only by unused `WorkFragment`; zero `ViewPager` or `Activity` callers).
- **Purpose & Navigation Path:** Early 2016 prototype fragment displaying static/argument-passed salary breakdown (`String[] data` of 14 elements) with hardcoded `FitChart` dials.
- **UI Anatomy:** `fragment_single_salary` (CardView with 8 earnings labels, 5 deductions labels, dual `FitChart` dials).
- **Legacy API Contract & MySQL Tables:** None (reads `Bundle.getStringArray("data")`).
- **Material 3 UX Modernization Notes:** Retire completely; superseded by `SalariesMyFragment` + `CreateEditViewSalaryActivity`.
