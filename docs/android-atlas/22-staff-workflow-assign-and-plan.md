# Domain 22: Staff Workflow, Assign & Plan

Covers school-wide and employee-level task delegation (`Assign`), multi-member institutional initiatives (`Plan`), step checklists, participant rosters, unassigned-staff tracking, and Firebase-backed task/plan chat rooms.

---

## Domain Inventory & Capture Summary

| Screen ID | Artifact | Type | FQCN | Capture Status & Screenshot |
|---|---|---|---|---|
| `22.1` | `WorkflowActivity` | Activity (6 Tabs) | `in.thinktek.aayaa.ui.activity.viewpager.WorkflowActivity` | `captured` (host shell across `workflow-*.png`) |
| `22.2` | `WorkflowUnassignedEmployeesFragment` | Fragment (Tab 0) | `in.thinktek.aayaa.ui.fragment.workflow.WorkflowUnassignedEmployeesFragment` | `captured` — `marketing/screenshots/android-atlas/22-staff-workflow-assign-and-plan/workflow-unassigned-employees.png` |
| `22.3` | `WorkflowTasksFragment` | Fragment (Tab 1) | `in.thinktek.aayaa.ui.fragment.workflow.WorkflowTasksFragment` | `captured` — `workflow-tasks-school.png` (SchoolAdmin) & `workflow-tasks-my.png` (TeacherTypeA) |
| `22.4` | `WorkflowPlansFragment` | Fragment (Tab 2) | `in.thinktek.aayaa.ui.fragment.workflow.WorkflowPlansFragment` | `captured` — `workflow-plans-school.png` (SchoolAdmin) & `workflow-plans-my.png` (TeacherTypeA) |
| `22.5` | `AssignPlanPeopleListActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.work.AssignPlanPeopleListActivity` | `captured` — `marketing/screenshots/android-atlas/22-staff-workflow-assign-and-plan/assign-plan-people-list.png` |
| `22.6` | `AssignPlanStepsListActivity` | Activity | `in.thinktek.aayaa.ui.activity.list.work.AssignPlanStepsListActivity` | `runtime_crash_null_view` (`AssignPlanStepsListSubItem.bindViewHolder:1336` throws `NullPointerException` on `holder.relativeLayoutLevel3ImageMain` when binding synthesized step items) |
| `22.7` | `CreateEditViewAssignActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.work.CreateEditViewAssignActivity` | `captured` — `marketing/screenshots/android-atlas/22-staff-workflow-assign-and-plan/create-edit-assign.png` |
| `22.8` | `CreateEditViewAssignStepActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.work.CreateEditViewAssignStepActivity` | `captured` — `marketing/screenshots/android-atlas/22-staff-workflow-assign-and-plan/create-edit-assign-step.png` |
| `22.9` | `CreateEditViewPlanActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.work.CreateEditViewPlanActivity` | `captured` — `marketing/screenshots/android-atlas/22-staff-workflow-assign-and-plan/create-edit-plan.png` |
| `22.10` | `CreateEditViewPlanStepActivity` | Form Activity | `in.thinktek.aayaa.ui.activity.createEditView.work.CreateEditViewPlanStepActivity` | `captured` — `marketing/screenshots/android-atlas/22-staff-workflow-assign-and-plan/create-edit-plan-step.png` |
| `22.11` | `AssignChatActivity` | Chat Activity | `in.thinktek.aayaa.ui.activity.chat.AssignChatActivity` | `captured` — `marketing/screenshots/android-atlas/22-staff-workflow-assign-and-plan/assign-chat.png` |
| `22.12` | `PlanChatActivity` | Chat Activity | `in.thinktek.aayaa.ui.activity.chat.PlanChatActivity` | `captured` — `marketing/screenshots/android-atlas/22-staff-workflow-assign-and-plan/plan-chat.png` |
| `22.13` | `WorkFragment` | Fragment (Legacy Prototype) | `in.thinktek.aayaa.ui.fragment.WorkFragment` | `dead_unwired` (2016 hardcoded dashboard prototype with `SingleSalaryFragment` containers; zero `ViewPager` or `Activity` callers) |

---

## Global Role Permissions Matrix (Domain 22)

`WorkflowActivity` is accessed via drawer item `R.id.workflow` (`SchoolAdmin`) or `R.id.work` / `R.id.assign` / `R.id.plan` (`TeacherTypeA/B`, `StaffTypeA/B/C/D`, `Principal`). `Trustee` reaches `WorkflowActivity` via personnel/workflow navigation.

| Role / Sub-Tier | `WorkflowUnassignedEmployeesFragment` | `WorkflowTasksFragment` (`my` vs `school`) | `WorkflowPlansFragment` (`my` vs `school`) | `CreateEditViewAssign*` & `CreateEditViewPlan*` | `AssignPlanPeopleListActivity` & `StepsListActivity` | `AssignChatActivity` & `PlanChatActivity` |
|---|---|---|---|---|---|---|
| `JuniorKids` | — | — | — | — | — | — |
| `Student` | — | — | — | — | — | — |
| `TeacherTypeA` | View | View (`my`) | View (`my`) | Create / Edit (`is_creator`) | View / Complete Step | Chat |
| `TeacherTypeB` | View | View (`my`) | View (`my`) | Create / Edit (`is_creator`) | View / Complete Step | Chat |
| `GuardianTypeA/B/C` | — | — | — | — | — | — |
| `StaffTypeA/B/C/D` | View | View (`my`) | View (`my`) | Create / Edit (`is_creator`) | View / Complete Step | Chat |
| `Principal` | View | View (`my`) | View (`my`) | Create / Edit (`is_creator`) | View / Complete Step | Chat |
| `SchoolAdmin` | View | View (`school`) | View (`school`) | Create / Edit / Close / Delete | View / Add People / Steps | Chat / Close / Mute |
| `Trustee` | View | View (`school`) | View (`school`) | View (`school`) | View | Chat |
| `ExStudent` | — | — | — | — | — | — |
| `Guest` | — | — | — | — | — | — |
| `Main` | — | — | — | — | — | — |

---

## Screen Specifications

### `22.1` `WorkflowActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.viewpager.WorkflowActivity`
- **Capture Status:** `captured` (host shell across `workflow-*.png`)
- **Purpose & Navigation Path:** Six-tab operations & HR hub (`ViewPagerWorkflowAdapter`). Accepts `pager_position: Int` (0–5).
- **UI Anatomy:**
  - `activity_base_1` (`TabLayout #tab_layout`, `ViewPager`, `NavigationView` drawer, `menu_assign_frag`).
  - Role-specific tab sets:
    - `TeacherTypeA/B`, `StaffTypeA/B/C/D`, `Principal`: `Unassigned` (`WorkflowUnassignedEmployeesFragment`), `Tasks` (`WorkflowTasksFragment(USER_ACCOUNT_ID, "my")`), `Plans` (`WorkflowPlansFragment(USER_ACCOUNT_ID, "my")`), `Reviews Given` (`EmployeePerformanceReviewsFragment("my_supervisor")`), `My Reviews` (`EmployeePerformanceReviewsFragment("my")`), `Salaries` (`SalariesMyFragment`).
    - `SchoolAdmin`, `Trustee`: `Unassigned` (`WorkflowUnassignedEmployeesFragment`), `Tasks` (`WorkflowTasksFragment(SCHOOL_ID, "school")`), `Plans` (`WorkflowPlansFragment(SCHOOL_ID, "school")`), `HR Requests` (`RequestsFragment`), `Leave` (`RequestsFragment`), `Performance Reviews` (`EmployeePerformanceReviewMonthsFragment`).
- **Legacy API Contract:** Host Activity delegates data loading to child tabs.
- **Material 3 UX Modernization Notes:** Split HR Requests/Leave/Performance Reviews/Salaries out of Workflow into dedicated HR tabs; keep Workflow focused on Tasks, Plans, and Staff Workload.

### `22.2` `WorkflowUnassignedEmployeesFragment`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.workflow.WorkflowUnassignedEmployeesFragment`
- **Screenshot:** `marketing/screenshots/android-atlas/22-staff-workflow-assign-and-plan/workflow-unassigned-employees.png` (`captured`)
- **Purpose & Navigation Path:** Lists school employees who currently have zero or minimal active tasks (`WorkflowActivity` Tab 0) so managers can balance workload.
- **UI Anatomy:** `fragment_template_1`, `RecyclerView #recycler_view`, search menu `menu_just_search_white`. Card displays avatar/initials, name, job title, online/attendance status, and active task count badge.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/assign/listOfUnAssignedEmployees` (`school_id`) -> `WorkflowUnAssignedEmployeesObjectModel` (`employees: List<WorkflowUnAssignedEmployeesModel>` keys `1..f`).
  - MySQL Tables: `assign_task`, `assign_task_people`, `assign_subordinates`, `prime_users`.
- **Material 3 UX Modernization Notes:** Add workload filter chips (`0 Tasks`, `1–3 Tasks`, `Overloaded`) and a direct `"Assign Task"` quick action per employee card.

### `22.3` `WorkflowTasksFragment`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.workflow.WorkflowTasksFragment`
- **Screenshots:** `workflow-tasks-school.png` & `workflow-tasks-my.png` (`captured`)
- **Purpose & Navigation Path:** Lists delegated tasks grouped under `PROPOSED`, `EXPIRED`, and `CLOSED` expandable headers (`WorkflowActivity` Tab 1). Card tap opens `AssignChatActivity`; secondary actions open `AssignPlanStepsListActivity`, `AssignPlanPeopleListActivity`, or `CreateEditViewAssignActivity`.
- **UI Anatomy:** `fragment_template_2`, `#fab_button_1` (`CreateEditViewAssignActivity`), search menu `menu_just_search_white`. Card shows creator avatar, green unread count badge, title, description, truncated `"Number of step..."` / `"Completed step..."` labels, right-side `"No of people"` badge, start/expiry timestamps, and a 0–100% progress bar.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/assign/listOfAssign` (`type`: `"my"` or `"school"`, `select_id`)
  - Response (`WorkflowAssignObjectModel`): `assigns` (`List<WorkflowAssignModel>`: `1:assignTaskId`, `2:assignTaskTitle`, `3:assignTaskAbb`, `4:assignTaskHasImage`, `5:assignTaskImageLink`, `6:assignTaskStartDate`, `7:assignTaskExpiryDate`, `8:assignTaskHasSteps`, `9:assignTaskTotalNumberOfSteps`, `a:assignTaskTotalNumberOfCompletedSteps`, `b:assignTaskRoom`, `c:assignTaskState`, `d:assignTaskTotalMessageCount`, `e:assignTaskLastMessage`, `f:userName`, `g..i:userImage`, `j:numberOfPeopleAssignTask`, `k:assignTaskUserSubAccountType`, `l:assignTaskDescription`, `m:isCreator`, `n:isMute`).
  - MySQL Tables: `assign_task`, `assign_task_people`, `assign_steps`, `assign_subordinates`, `assign_chat_messages`.
- **Material 3 UX Modernization Notes:** Live screenshot reveals truncated `"Number of step..."` / `"Completed step..."` labels and an overly saturated neon green progress bar. Replace with `"2/5 steps · 12 people"` metadata chips and an M3 `LinearProgressIndicator`.

### `22.4` `WorkflowPlansFragment`
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.workflow.WorkflowPlansFragment`
- **Screenshots:** `workflow-plans-school.png` & `workflow-plans-my.png` (`captured`)
- **Purpose & Navigation Path:** Lists multi-step institutional plans (`WorkflowActivity` Tab 2) grouped by status.
- **UI Anatomy:** Mirrors `WorkflowTasksFragment` (`fragment_template_2`, `#fab_button_1` -> `CreateEditViewPlanActivity`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/plan/listOfPlans` (`type`, `select_id`) -> `WorkflowPlansObjectModel` (`plans: List<WorkflowPlansModel>` keys `1..n`).
  - MySQL Tables: `plan`, `plan_people`, `plan_steps`, `plan_chat_messages`.
- **Material 3 UX Modernization Notes:** Unify Tasks and Plans into a single parameterized Work Item component (`kind = task | initiative`) rather than duplicating two identical fragments and adapters.

### `22.5` `AssignPlanPeopleListActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.list.work.AssignPlanPeopleListActivity`
- **Screenshot:** `marketing/screenshots/android-atlas/22-staff-workflow-assign-and-plan/assign-plan-people-list.png` (`captured`)
- **Purpose & Navigation Path:** Displays and adds assignees/participants on a task (`is_plan=0`) or plan (`is_plan=1`). Reached from `CreateEditViewAssignActivity` / `CreateEditViewPlanActivity` (`#fab_list_users`) or `AssignChatActivity` / `PlanChatActivity` (`#image_button_people`).
- **UI Anatomy:** `activity_base_2_list` (`RecyclerView #recycler_view`, `#fab_button_1` back/done, `#fab_button_2` add participant, search menu `menu_just_search_white`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/assign/listOfPeopleOfAssign`, `POST /api/assign/addSubordinateToAssign` (`assign_task_id`, `employee_id`)
  - `POST /api/plan/listOfPlanPeople`, `POST /api/plan/addToPlan` (`plan_id`, `employee_id`)
  - Response: `AssignPlanPeopleListObjectModel` (`people: List<AssignPlanPeopleListModel>` keys `1..d`), `ResponseObjectModel`.
  - MySQL Tables: `assign_task_people`, `assign_subordinates`, `plan_people`.
- **Material 3 UX Modernization Notes:** Add multi-select employee chips and role badges (`Lead`, `Contributor`) instead of single-tap add.

### `22.6` `AssignPlanStepsListActivity`
- **Class FQCN:** `in.thinktek.aayaa.ui.activity.list.work.AssignPlanStepsListActivity`
- **Capture Status:** `runtime_crash_null_view` (`AssignPlanStepsListSubItem.bindViewHolder:1336` dereferences `holder.relativeLayoutLevel3ImageMain` cleanly only if present in bound layout; throws `NullPointerException` when binding synthesized step items).
- **Purpose & Navigation Path:** Ordered checklist of steps for an Assign (`is_plan=0`) or Plan (`is_plan=1`), grouped into `Pending` and `Completed` sections. `#fab_button_2` launches `CreateEditViewAssignStepActivity` or `CreateEditViewPlanStepActivity`.
- **UI Anatomy:** `activity_base_2_list` (`RecyclerView #recycler_view`, `#fab_button_1` close/back, `#fab_button_2` add step, `menu_just_search_white`).
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/assign/listOfStepsAssign` / `POST /api/plan/listOfStepsPlan` (`select_id` / `assign_task_id` / `plan_id`)
  - Response (`AssignPlanStepsListObjectModel`): `steps` (`List<AssignPlanStepsListModel>` keys `1..n` including `stepTitle`, `stepNumber`, `isStepCompleted`, creator/completer metadata).
  - MySQL Tables: `assign_steps`, `plan_steps`.
- **Material 3 UX Modernization Notes:** Support inline checkbox completion directly in the step list with optimistic UI updates instead of forcing a full screen transition per step.

### `22.7` `CreateEditViewAssignActivity` & `22.9` `CreateEditViewPlanActivity`
- **Class FQCNs:** `in.thinktek.aayaa.ui.activity.createEditView.work.CreateEditViewAssignActivity` / `CreateEditViewPlanActivity`
- **Screenshots:** `create-edit-assign.png` & `create-edit-plan.png` (`captured`)
- **Purpose & Navigation Path:** Create, edit, close, or delete a Task (`assign_task_id`) or Plan (`plan_id`). Opened via `WorkflowTasksFragment` / `WorkflowPlansFragment` FAB (`type="create"`) or card menu (`type="view"`/`"edit"`).
- **UI Anatomy:** Shared layout `activity_create_edit_view_assign_plan` (`menu_template`, confirmation `AlertDialog`).
  - Form Fields: `#check_box_has_image` (`"Assign has image"`), `#edit_text_title`, `#edit_text_abb`, `#edit_text_description`, `#check_box_has_steps` (`"Has steps"`), `#edit_text_start_date` (`type=date`), `#edit_text_start_time` (`type=time`), `#edit_text_end_date` (`type=date`), `#edit_text_end_time` (`type=time`), `#button_close` (`"Close"`), `#check_box_delete` (`"Delete assign"`).
  - 5 FABs: `#fab_steps`, `#fab_list_users`, `#fab_chat_room`, `#fab_edit`, `#fab_send`.
  - Note: Legacy copy-paste in `CreateEditViewPlanActivity` reuses `activity_create_edit_view_assign_plan` so Plan forms display `"Assign has image"`, `"Assign start date"`, and `"Delete assign"` labels.
- **Legacy API Contract & MySQL Tables:**
  - `POST /api/assign/createUpdateAssign`, `POST /api/assign/getIndividualAssign`, `POST /api/assign/closeAssign` -> `ResponseWithIdObjectModel` / `IndividualAssignObjectModel` / `ResponseObjectModel`.
  - `POST /api/plan/createUpdatePlan`, `POST /api/plan/getIndividualPlan`, `POST /api/plan/closePlan` -> `ResponseWithIdObjectModel` / `IndividualPlanObjectModel` / `ResponseObjectModel`.
  - MySQL Tables: `assign_task`, `assign_steps`, `assign_task_people`, `plan`, `plan_steps`, `plan_people`.
- **Material 3 UX Modernization Notes:** Fix hardcoded `"Assign"` labels when in Plan mode, replace 5 floating FABs with a clean top-bar action row (`Steps`, `People`, `Chat`) + single bottom `Save` button, and use M3 DateRangePicker / TimePicker dialogs.

### `22.8` `CreateEditViewAssignStepActivity` & `22.10` `CreateEditViewPlanStepActivity`
- **Class FQCNs:** `in.thinktek.aayaa.ui.activity.createEditView.work.CreateEditViewAssignStepActivity` / `CreateEditViewPlanStepActivity`
- **Screenshots:** `create-edit-assign-step.png` & `create-edit-plan-step.png` (`captured`)
- **Purpose & Navigation Path:** Create, edit, delete, complete, or undo completion of an individual task/plan step. Opened from `AssignPlanStepsListActivity`.
- **UI Anatomy:** Shared layout `activity_create_edit_view_assign_plan_step` (`#edit_text_title`, `#edit_text_step_number` `type=number`, `#button_complete` `"Complete"` / `"Undo"`, `#check_box_delete` `"Delete step"`, `#fab_edit`, `#fab_send`).
- **Legacy API Contract & MySQL Tables:**
  - Assign: `POST /api/assign/createUpdateStepAssign`, `POST /api/assign/completeAssignStepId`, `POST /api/assign/undoCompleteAssignStepId`.
  - Plan: `POST /api/plan/createUpdateStepPlan`, `POST /api/plan/completeStepPlan`, `POST /api/plan/undoCompleteStepPlan`.
  - MySQL Tables: `assign_steps`, `plan_steps`.
- **Material 3 UX Modernization Notes:** Move step ordering to drag-and-drop handles in the step checklist and remove manual `step_number` integer entry.

### `22.11` `AssignChatActivity` & `22.12` `PlanChatActivity`
- **Class FQCNs:** `in.thinktek.aayaa.ui.activity.chat.AssignChatActivity` / `PlanChatActivity`
- **Screenshots:** `assign-chat.png` & `plan-chat.png` (`captured`)
- **Purpose & Navigation Path:** Real-time Firebase Realtime Database discussion room scoped to a task (`guest_school_id_<id>/assign/<room>`) or plan (`.../plan/<room>`), with quick access to Steps, People, Pinned Info/Close drawer, GIFs, Emojis, and Image attachments.
- **UI Anatomy:** Shared layout `activity_assign_plan_chat` (`Toolbar` with `#image_button_steps`, `#image_button_people`, `#image_button_info`; collapsible `#linear_layout_pinned` containing `#edit_text_title`, `#edit_text_description`, `#button_close`; `#messagesList`; `#fab_mute`; `#btn_attach`, `#btn_gif`, `#btn_emoji`, `#message`, `#btn_send`).
- **Legacy API Contract & MySQL Tables:**
  - Assign: `POST /api/assign/chatMessageAssign`, `POST /api/assign/closeAssign`, `POST /api/assign/muteChatAssign`, `POST /api/assign/setMessageReadCountChatAssign`, `POST /api/chat/muteChat`, `POST /api/gif/listOfGifs`.
  - Plan: `POST /api/plan/chatMessagePlan`, `POST /api/plan/closePlan`, `POST /api/plan/muteChatPlan`, `POST /api/plan/setMessageReadCountChatPlan`, `POST /api/chat/muteChat`, `POST /api/gif/listOfGifs`.
  - MySQL Tables: `assign_chat_messages`, `assign_task`, `plan_chat_messages`, `plan`.
- **Material 3 UX Modernization Notes:** Notice `ColorProvider.ColorPrimary(assignUserSubAccountType)` throws `NullPointerException` if `assign_user_sub_account_type` / `plan_user_sub_account_type` extra is missing; guard with a non-null fallback and consolidate all 12 chat Activities into one parameterized `ThreadChatScreen`.

### `22.13` `WorkFragment` (Legacy 2016 Prototype)
- **Class FQCN:** `in.thinktek.aayaa.ui.fragment.WorkFragment`
- **Capture Status:** `dead_unwired` (zero `ViewPager*Adapter` or `Activity` callers).
- **Purpose & Navigation Path:** Abandoned 2016 employee overview card layout (`fragment_work`) embedding two hardcoded `SingleSalaryFragment` widgets, static leave/holiday counters, a no-op `#buttonApplyForLeave`, and `#fab_salary_list` -> `SalaryListActivity`.
- **Legacy API Contract & MySQL Tables:** None (hardcoded arrays).
- **Material 3 UX Modernization Notes:** Delete from codebase; fully replaced by `WorkflowActivity`.
