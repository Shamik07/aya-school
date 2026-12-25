import 'dart:async';
import 'dart:math' as math;

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/dms/mock_dms_api.dart';
import '../../core/workflows_hiring/mock_workflows_hiring_api.dart';
import '../../core/workflows_hiring/workflows_hiring_api.dart';
import '../../core/workflows_hiring/workflows_hiring_models.dart';
import '../dms/entity_document_vault.dart';
import 'workflows_view_model.dart';

/// Stage 3 (`S3.4`) Back-Office & Academic Staff Workflow Hub:
/// - Tab 1: `Task Assignments (Assign)`
/// - Tab 2: `Project Plans (Plan)`
/// - Tab 3: `Staff Workload & Unassigned Roster`
class WorkflowsView extends StatefulWidget {
  const WorkflowsView({
    required this.authApi,
    this.workflowsHiringApi,
    this.dmsApi,
    this.filePicker,
    this.fileDownloader,
    this.diagnostics = const NoopDiagnostics(),
    this.embedded = false,
    super.key,
  });

  final AuthApi authApi;
  final WorkflowsHiringApi? workflowsHiringApi;
  final DmsApi? dmsApi;
  final FilePickerAdapter? filePicker;
  final FileDownloadAdapter? fileDownloader;
  final Diagnostics diagnostics;
  final bool embedded;

  @override
  State<WorkflowsView> createState() => _WorkflowsViewState();
}

class _WorkflowsViewState extends State<WorkflowsView> {
  late final WorkflowsHiringApi _workflowsApi =
      widget.workflowsHiringApi ??
      MockWorkflowsHiringApi(authApi: widget.authApi);
  late final DmsApi _dmsApi =
      widget.dmsApi ?? MockDmsApi(authApi: widget.authApi);
  late final FilePickerAdapter _filePicker =
      widget.filePicker ?? MemoryFilePickerAdapter();
  late final FileDownloadAdapter _fileDownloader =
      widget.fileDownloader ?? MemoryFileDownloadAdapter();

  final TextEditingController _searchCtrl = TextEditingController();
  final TextEditingController _inlineTaskStepCtrl = TextEditingController();
  final TextEditingController _inlinePlanStepCtrl = TextEditingController();

  @override
  void dispose() {
    _searchCtrl.dispose();
    _inlineTaskStepCtrl.dispose();
    _inlinePlanStepCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<WorkflowsViewModel>.reactive(
      viewModelBuilder:
          () => WorkflowsViewModel(
            widget.authApi,
            _workflowsApi,
            widget.diagnostics,
          ),
      onViewModelReady: (model) {
        final width =
            WidgetsBinding
                .instance
                .platformDispatcher
                .views
                .firstOrNull
                ?.physicalSize
                .width ??
            1280;
        final dpr =
            WidgetsBinding
                .instance
                .platformDispatcher
                .views
                .firstOrNull
                ?.devicePixelRatio ??
            1.0;
        final logicalWidth = width / (dpr <= 0 ? 1.0 : dpr);
        unawaited(
          model.load(
            autoSelectOnWide:
                logicalWidth >= AppMasterDetailScaffold.splitBreakpoint,
          ),
        );
      },
      builder: (context, model, _) {
        final body = LayoutBuilder(
          builder: (context, constraints) {
            final isWide = constraints.maxWidth >= 720;
            final content = Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                _buildTopHeader(context, model, isWide: isWide),
                _buildTabSwitcher(context, model),
                Expanded(child: _buildWorkspaceBody(context, model)),
              ],
            );

            if (!constraints.maxHeight.isFinite) {
              return SizedBox(
                height: (MediaQuery.sizeOf(context).height - 88).clamp(
                  600.0,
                  1040.0,
                ),
                child: content,
              );
            }
            return content;
          },
        );

        if (widget.embedded) return body;

        return Scaffold(
          appBar: AppBar(
            title: const Text('Staff Workflow Hub'),
            actions: [
              IconButton(
                tooltip: 'Refresh workflows',
                onPressed: model.isBusy ? null : () => unawaited(model.load()),
                icon: const Icon(Icons.refresh),
              ),
            ],
          ),
          body: SafeArea(child: body),
        );
      },
    );
  }

  Widget _buildTopHeader(
    BuildContext context,
    WorkflowsViewModel model, {
    required bool isWide,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    final primaryAction = switch (model.activeTab) {
      WorkflowHubTab.assignments =>
        model.canWriteWorkflows
            ? AppButton(
              key: const ValueKey<String>('new_task_assignment_btn'),
              label: 'New Task Assignment',
              icon: Icons.assignment_add,
              onPressed:
                  model.submitting
                      ? null
                      : () => unawaited(_openAssignmentSheet(context, model)),
            )
            : null,
      WorkflowHubTab.plans =>
        model.canWriteWorkflows
            ? AppButton(
              key: const ValueKey<String>('new_project_plan_btn'),
              label: 'New Project Plan',
              icon: Icons.playlist_add_check_circle_outlined,
              onPressed:
                  model.submitting
                      ? null
                      : () => unawaited(_openPlanSheet(context, model)),
            )
            : null,
      WorkflowHubTab.workload =>
        model.canWriteWorkflows
            ? AppButton(
              key: const ValueKey<String>('workload_quick_assign_btn'),
              label: 'Assign Task',
              icon: Icons.person_add_alt_1_outlined,
              onPressed:
                  model.submitting
                      ? null
                      : () => unawaited(
                        _openAssignmentSheet(
                          context,
                          model,
                          initialAssigneePrimeId:
                              model
                                  .workload
                                  ?.unassignedStaff
                                  .firstOrNull
                                  ?.primeId,
                        ),
                      ),
            )
            : null,
    };

    final metrics = Wrap(
      spacing: 8,
      runSpacing: 8,
      children: [
        AppStatusBadge(
          label:
              '${model.openAssignmentsCount} Open ${model.openAssignmentsCount == 1 ? 'Task' : 'Tasks'}',
          tone: AppStatusTone.primary,
          icon: Icons.task_alt_outlined,
        ),
        AppStatusBadge(
          label:
              '${model.activePlansCount} Active ${model.activePlansCount == 1 ? 'Plan' : 'Plans'}',
          tone: AppStatusTone.neutral,
          icon: Icons.account_tree_outlined,
        ),
        AppStatusBadge(
          label: '${model.unassignedStaffCount} Unassigned Staff',
          tone:
              model.unassignedStaffCount > 0
                  ? AppStatusTone.warning
                  : AppStatusTone.primary,
          icon: Icons.person_search_outlined,
        ),
      ],
    );

    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surface,
        border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
      ),
      child: Padding(
        padding: EdgeInsets.symmetric(
          horizontal: isWide ? 24 : 16,
          vertical: 12,
        ),
        child:
            isWide
                ? Row(
                  children: [
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          if (widget.embedded) ...[
                            Text(
                              'Staff Workflows & Project Plans',
                              style: theme.textTheme.titleLarge?.copyWith(
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                            const SizedBox(height: 6),
                          ],
                          metrics,
                        ],
                      ),
                    ),
                    if (primaryAction != null) ...[
                      const SizedBox(width: 16),
                      primaryAction,
                    ],
                  ],
                )
                : Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    if (widget.embedded) ...[
                      Text(
                        'Staff Workflows & Project Plans',
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      const SizedBox(height: 8),
                    ],
                    metrics,
                    if (primaryAction != null) ...[
                      const SizedBox(height: 12),
                      primaryAction,
                    ],
                  ],
                ),
      ),
    );
  }

  Widget _buildTabSwitcher(BuildContext context, WorkflowsViewModel model) {
    final scheme = Theme.of(context).colorScheme;
    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
      ),
      child: SingleChildScrollView(
        scrollDirection: Axis.horizontal,
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
        child: Row(
          children: [
            for (final tab in WorkflowHubTab.values) ...[
              ChoiceChip(
                key: ValueKey<String>('workflow_tab_${tab.name}'),
                label: Text(tab.label),
                selected: model.activeTab == tab,
                onSelected: (_) => model.setActiveTab(tab),
              ),
              const SizedBox(width: 8),
            ],
          ],
        ),
      ),
    );
  }

  Widget _buildWorkspaceBody(BuildContext context, WorkflowsViewModel model) {
    if (model.isBusy &&
        model.allAssignments.isEmpty &&
        model.allPlans.isEmpty &&
        model.workload == null) {
      return const Padding(
        padding: EdgeInsets.all(16),
        child: AppSkeletonList(label: 'Loading staff workflows and roster'),
      );
    }

    if (model.errorMessage != null &&
        model.allAssignments.isEmpty &&
        model.workload == null) {
      return AppErrorState(
        title: 'Workflows unavailable',
        message: model.errorMessage!,
        onRetry: model.load,
      );
    }

    return switch (model.activeTab) {
      WorkflowHubTab.assignments => _buildAssignmentsWorkspace(context, model),
      WorkflowHubTab.plans => _buildPlansWorkspace(context, model),
      WorkflowHubTab.workload => _buildWorkloadWorkspace(context, model),
    };
  }

  // ---------------------------------------------------------------------------
  // TAB 1: Task Assignments (`Assign`)
  // ---------------------------------------------------------------------------

  Widget _buildAssignmentsWorkspace(
    BuildContext context,
    WorkflowsViewModel model,
  ) {
    final selected = model.selectedAssignment;
    return AppMasterDetailScaffold(
      masterWidth: 400,
      hasSelection: selected != null,
      onClearSelection: () => model.selectAssignment(null),
      detailTitle: selected?.title ?? 'Task Details',
      emptyDetailTitle: 'Select a task assignment',
      emptyDetailMessage:
          'Inspect checklist progress, check off completed steps, or attach supporting documents.',
      emptyDetailIcon: Icons.checklist_rtl_outlined,
      master: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: AppSearchFilterBar(
              controller: _searchCtrl,
              hintText: 'Search tasks or assignees',
              onChanged: model.setSearchQuery,
              filters: [
                for (final chip in WorkflowFilterChipId.values)
                  FilterChip(
                    key: ValueKey<String>('assign_filter_${chip.name}'),
                    label: Text(chip.label),
                    selected: model.assignmentFilter == chip,
                    onSelected: (_) => model.setAssignmentFilter(chip),
                  ),
              ],
            ),
          ),
          Expanded(
            child:
                model.filteredAssignments.isEmpty
                    ? AppEmptyState(
                      title: 'No matching task assignments',
                      message:
                          'Create a multi-step assignment for faculty or back-office departments.',
                      icon: Icons.assignment_turned_in_outlined,
                      action:
                          model.canWriteWorkflows
                              ? AppButton(
                                label: 'New Task Assignment',
                                onPressed:
                                    () => unawaited(
                                      _openAssignmentSheet(context, model),
                                    ),
                              )
                              : null,
                    )
                    : ListView.separated(
                      padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
                      itemCount: model.filteredAssignments.length,
                      separatorBuilder: (_, _) => const SizedBox(height: 8),
                      itemBuilder: (context, index) {
                        final item = model.filteredAssignments[index];
                        final isSelected = selected?.taskId == item.taskId;
                        return _WorkflowMasterTile(
                          key: ValueKey<String>(
                            'assign_master_card_${item.taskId}',
                          ),
                          title: item.title,
                          subtitle: item.description,
                          priority: item.priority,
                          statusLabel: item.statusLabel,
                          statusTone: item.statusTone,
                          progressText:
                              '${item.completedSteps} / ${item.totalSteps} steps (${item.progressPercent}%)',
                          progressFraction:
                              item.totalSteps == 0
                                  ? 0.0
                                  : (item.completedSteps / item.totalSteps)
                                      .clamp(0.0, 1.0),
                          assigneesLabel:
                              item.assigneeLabels.isEmpty
                                  ? 'Unassigned'
                                  : item.assigneeLabels.join(', '),
                          dueLabel: item.formattedDueDate,
                          selected: isSelected,
                          onTap: () => model.selectAssignment(item.taskId),
                        );
                      },
                    ),
          ),
        ],
      ),
      detail:
          selected == null
              ? null
              : SingleChildScrollView(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    _ResponsiveChecklistFrame(
                      child: AppStepChecklistCard(
                        key: ValueKey<String>(
                          'assign_checklist_${selected.taskId}',
                        ),
                        title: selected.title,
                        subtitle: selected.description,
                        priorityLabel: '${selected.priority.label} Priority',
                        priorityTone: selected.priority.statusTone,
                        statusLabel: selected.statusLabel,
                        statusTone: selected.statusTone,
                        dueDateLabel: selected.formattedDueDate,
                        assignees: selected.assigneeLabels,
                        steps: selected.checklistItems,
                        onToggleStep:
                            model.canWriteWorkflows
                                ? (stepId, completed) {
                                  final parsed = int.tryParse(stepId);
                                  if (parsed != null) {
                                    unawaited(
                                      model.toggleAssignmentStep(
                                        selected.taskId,
                                        parsed,
                                        completed,
                                      ),
                                    );
                                  }
                                }
                                : null,
                        onAddStep: null,
                      ),
                    ),
                    if (model.canWriteWorkflows) ...[
                      const SizedBox(height: 12),
                      _InlineStepComposerCard(
                        controller: _inlineTaskStepCtrl,
                        hintText: 'Add next action step to this task...',
                        buttonKey: const ValueKey<String>(
                          'inline_add_task_step_btn',
                        ),
                        submitting: model.submitting,
                        onAdd: () async {
                          final text = _inlineTaskStepCtrl.text.trim();
                          if (text.isEmpty) return;
                          final ok = await model.addStepToAssignment(
                            selected.taskId,
                            text,
                          );
                          if (ok) {
                            _inlineTaskStepCtrl.clear();
                          }
                        },
                      ),
                    ],
                    const SizedBox(height: 12),
                    _AssigneesAndActionsCard(
                      assignees: selected.assignees,
                      isClosed: selected.isClosed,
                      canModify: model.canModifyAssignment(selected),
                      onToggleClosed:
                          () =>
                              unawaited(model.toggleAssignmentClosed(selected)),
                      onDelete: () async {
                        final confirmed =
                            await showDialog<bool>(
                              context: context,
                              builder:
                                  (dialogCtx) => AppConfirmationDialog(
                                    title: 'Delete Task Assignment?',
                                    message:
                                        'Remove "${selected.title}" from active campus workflows?',
                                    cancelLabel: 'Cancel',
                                    confirmLabel: 'Delete Task',
                                    isDestructive: true,
                                    onCancel:
                                        () =>
                                            Navigator.of(dialogCtx).pop(false),
                                    onConfirm:
                                        () => Navigator.of(dialogCtx).pop(true),
                                  ),
                            ) ??
                            false;
                        if (confirmed && context.mounted) {
                          await model.deleteAssignment(selected.taskId);
                        }
                      },
                    ),
                    const SizedBox(height: 12),
                    EntityDocumentVault(
                      authApi: widget.authApi,
                      dmsApi: _dmsApi,
                      filePicker: _filePicker,
                      fileDownloader: _fileDownloader,
                      entityType: 'assignment',
                      entityId: selected.taskId,
                      entityLabel: selected.title,
                      diagnostics: widget.diagnostics,
                      compact: true,
                    ),
                  ],
                ),
              ),
    );
  }

  // ---------------------------------------------------------------------------
  // TAB 2: Project Plans (`Plan`)
  // ---------------------------------------------------------------------------

  Widget _buildPlansWorkspace(BuildContext context, WorkflowsViewModel model) {
    final selected = model.selectedPlan;
    return AppMasterDetailScaffold(
      masterWidth: 400,
      hasSelection: selected != null,
      onClearSelection: () => model.selectPlan(null),
      detailTitle: selected?.title ?? 'Project Plan',
      emptyDetailTitle: 'Select a campus project plan',
      emptyDetailMessage:
          'Coordinate multi-step institutional milestones across academic and back-office teams.',
      emptyDetailIcon: Icons.account_tree_outlined,
      master: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: AppSearchFilterBar(
              controller: _searchCtrl,
              hintText: 'Search project plans',
              onChanged: model.setSearchQuery,
              filters: [
                for (final chip in WorkflowFilterChipId.values)
                  FilterChip(
                    key: ValueKey<String>('plan_filter_${chip.name}'),
                    label: Text(chip.label),
                    selected: model.planFilter == chip,
                    onSelected: (_) => model.setPlanFilter(chip),
                  ),
              ],
            ),
          ),
          Expanded(
            child:
                model.filteredPlans.isEmpty
                    ? AppEmptyState(
                      title: 'No project plans yet',
                      message:
                          'Launch an Annual Inspection Prep, Admissions Intake Plan, or Fleet Audit Plan.',
                      icon: Icons.playlist_add_check_outlined,
                      action:
                          model.canWriteWorkflows
                              ? AppButton(
                                label: 'New Project Plan',
                                onPressed:
                                    () => unawaited(
                                      _openPlanSheet(context, model),
                                    ),
                              )
                              : null,
                    )
                    : ListView.separated(
                      padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
                      itemCount: model.filteredPlans.length,
                      separatorBuilder: (_, _) => const SizedBox(height: 8),
                      itemBuilder: (context, index) {
                        final plan = model.filteredPlans[index];
                        final isSelected = selected?.planId == plan.planId;
                        return _WorkflowMasterTile(
                          key: ValueKey<String>(
                            'plan_master_card_${plan.planId}',
                          ),
                          title: plan.title,
                          subtitle: plan.description,
                          priority: plan.priority,
                          statusLabel: plan.statusLabel,
                          statusTone: plan.statusTone,
                          progressText:
                              '${plan.completedSteps} / ${plan.totalSteps} steps (${plan.progressPercent}%)',
                          progressFraction:
                              plan.totalSteps == 0
                                  ? 0.0
                                  : (plan.completedSteps / plan.totalSteps)
                                      .clamp(0.0, 1.0),
                          assigneesLabel:
                              plan.assigneeLabels.isEmpty
                                  ? 'Campus Team'
                                  : plan.assigneeLabels.join(', '),
                          dueLabel: plan.formattedDueDate,
                          selected: isSelected,
                          onTap: () => model.selectPlan(plan.planId),
                        );
                      },
                    ),
          ),
        ],
      ),
      detail:
          selected == null
              ? null
              : SingleChildScrollView(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    _ResponsiveChecklistFrame(
                      child: AppStepChecklistCard(
                        key: ValueKey<String>(
                          'plan_checklist_${selected.planId}',
                        ),
                        title: selected.title,
                        subtitle: selected.description,
                        priorityLabel: '${selected.priority.label} Priority',
                        priorityTone: selected.priority.statusTone,
                        statusLabel: selected.statusLabel,
                        statusTone: selected.statusTone,
                        dueDateLabel: selected.formattedDueDate,
                        assignees: selected.assigneeLabels,
                        steps: selected.checklistItems,
                        addStepLabel: 'Add Milestone',
                        onToggleStep:
                            model.canWriteWorkflows
                                ? (stepId, completed) {
                                  final parsed = int.tryParse(stepId);
                                  if (parsed != null) {
                                    unawaited(
                                      model.togglePlanStep(
                                        selected.planId,
                                        parsed,
                                        completed,
                                      ),
                                    );
                                  }
                                }
                                : null,
                        onAddStep: null,
                      ),
                    ),
                    if (model.canWriteWorkflows) ...[
                      const SizedBox(height: 12),
                      _InlineStepComposerCard(
                        controller: _inlinePlanStepCtrl,
                        hintText: 'Add milestone step to project plan...',
                        buttonKey: const ValueKey<String>(
                          'inline_add_plan_step_btn',
                        ),
                        submitting: model.submitting,
                        onAdd: () async {
                          final text = _inlinePlanStepCtrl.text.trim();
                          if (text.isEmpty) return;
                          final ok = await model.addStepToPlan(
                            selected.planId,
                            text,
                          );
                          if (ok) {
                            _inlinePlanStepCtrl.clear();
                          }
                        },
                      ),
                    ],
                    const SizedBox(height: 12),
                    _AssigneesAndActionsCard(
                      assignees: selected.assignees,
                      isClosed: selected.isClosed,
                      canModify: model.canModifyPlan(selected),
                      closeLabel: 'Mark Plan Completed',
                      reopenLabel: 'Reopen Plan',
                      onToggleClosed:
                          () => unawaited(model.togglePlanClosed(selected)),
                      onDelete: () async {
                        final confirmed =
                            await showDialog<bool>(
                              context: context,
                              builder:
                                  (dialogCtx) => AppConfirmationDialog(
                                    title: 'Delete Project Plan?',
                                    message:
                                        'Remove "${selected.title}" and its milestones?',
                                    cancelLabel: 'Cancel',
                                    confirmLabel: 'Delete Plan',
                                    isDestructive: true,
                                    onCancel:
                                        () =>
                                            Navigator.of(dialogCtx).pop(false),
                                    onConfirm:
                                        () => Navigator.of(dialogCtx).pop(true),
                                  ),
                            ) ??
                            false;
                        if (confirmed && context.mounted) {
                          await model.deletePlan(selected.planId);
                        }
                      },
                    ),
                  ],
                ),
              ),
    );
  }

  // ---------------------------------------------------------------------------
  // TAB 3: Staff Workload & Unassigned Roster
  // ---------------------------------------------------------------------------

  Widget _buildWorkloadWorkspace(
    BuildContext context,
    WorkflowsViewModel model,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final summary = model.workload?.summary;
    final selected = model.selectedStaff;

    return AppMasterDetailScaffold(
      masterWidth: 420,
      hasSelection: selected != null,
      onClearSelection: () => model.selectStaff(null),
      detailTitle: selected?.name ?? 'Staff Workload',
      emptyDetailTitle: 'Select a staff member',
      emptyDetailMessage:
          'Review active task & project load across Teachers, Registrar, HR, Accounts, and Fleet Operations.',
      emptyDetailIcon: Icons.groups_outlined,
      master: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Row(
            children: [
              Expanded(
                child: AppMetricCard(
                  label: 'Total Roster',
                  value: '${summary?.totalStaff ?? 0}',
                  icon: Icons.badge_outlined,
                ),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: AppMetricCard(
                  label: 'Unassigned',
                  value: '${summary?.unassignedCount ?? 0}',
                  icon: Icons.person_off_outlined,
                ),
              ),
            ],
          ),
          const SizedBox(height: 12),
          AppSearchFilterBar(
            controller: _searchCtrl,
            hintText: 'Search staff name or department',
            onChanged: model.setSearchQuery,
            filters: [
              FilterChip(
                key: const ValueKey<String>('unassigned_staff_filter_chip'),
                label: Text(
                  'Unassigned Only (${summary?.unassignedCount ?? 0})',
                ),
                selected: model.unassignedOnly,
                onSelected: model.setUnassignedOnly,
              ),
              FilterChip(
                label: const Text('All Depts'),
                selected: model.departmentFilter == null,
                onSelected: (_) => model.setDepartmentFilter(null),
              ),
              for (final dept in const [
                AyaStaffDepartment.registrar,
                AyaStaffDepartment.hrConfidential,
                AyaStaffDepartment.accountsFinance,
                AyaStaffDepartment.transportCompliance,
              ])
                FilterChip(
                  label: Text(dept.label),
                  selected: model.departmentFilter == dept,
                  onSelected:
                      (val) => model.setDepartmentFilter(val ? dept : null),
                ),
            ],
          ),
          const SizedBox(height: 12),
          if (model.filteredStaffWorkload.isEmpty)
            AppEmptyState(
              title:
                  model.unassignedOnly
                      ? 'Every staff member has active tasks'
                      : 'No matching staff members',
              message:
                  model.unassignedOnly
                      ? 'Disable Unassigned Only to view the full campus workload roster.'
                      : 'Adjust department or search filters.',
              icon: Icons.verified_outlined,
            )
          else
            for (final staff in model.filteredStaffWorkload) ...[
              Card(
                key: ValueKey<String>('workload_staff_card_${staff.primeId}'),
                color:
                    selected?.primeId == staff.primeId
                        ? scheme.secondaryContainer
                        : (staff.isUnassigned
                            ? scheme.surfaceContainerLow
                            : scheme.surface),
                child: InkWell(
                  borderRadius: BorderRadius.circular(16),
                  onTap: () => model.selectStaff(staff.primeId),
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            Expanded(
                              child: Text(
                                staff.name,
                                style: theme.textTheme.titleMedium?.copyWith(
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                            ),
                            AppStatusBadge(
                              label:
                                  staff.isUnassigned
                                      ? '0 Active Tasks'
                                      : '${staff.activeTasks} Active',
                              tone:
                                  staff.isUnassigned
                                      ? AppStatusTone.warning
                                      : AppStatusTone.primary,
                            ),
                          ],
                        ),
                        const SizedBox(height: 4),
                        Text(
                          '${staff.jobTitle} • ${staff.employeeRegId}',
                          style: theme.textTheme.bodySmall?.copyWith(
                            color: scheme.onSurfaceVariant,
                          ),
                        ),
                        const SizedBox(height: 8),
                        Wrap(
                          spacing: 8,
                          runSpacing: 8,
                          crossAxisAlignment: WrapCrossAlignment.center,
                          children: [
                            if (staff.staffDepartment != null)
                              AppDepartmentPill(
                                department: staff.staffDepartment!,
                              )
                            else
                              AppStatusBadge(
                                label: staff.subRoleDisplayLabel,
                                icon: Icons.co_present_outlined,
                              ),
                            if (model.canWriteWorkflows)
                              OutlinedButton.icon(
                                key: ValueKey<String>(
                                  'assign_task_shortcut_${staff.primeId}',
                                ),
                                onPressed:
                                    () => unawaited(
                                      _openAssignmentSheet(
                                        context,
                                        model,
                                        initialAssigneePrimeId: staff.primeId,
                                      ),
                                    ),
                                icon: const Icon(
                                  Icons.add_task_outlined,
                                  size: 16,
                                ),
                                label: const Text('Assign Task'),
                              ),
                          ],
                        ),
                      ],
                    ),
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
        ],
      ),
      detail:
          selected == null
              ? null
              : SingleChildScrollView(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Card(
                      child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Wrap(
                              spacing: 8,
                              runSpacing: 8,
                              alignment: WrapAlignment.spaceBetween,
                              children: [
                                Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Text(
                                      selected.name,
                                      style: theme.textTheme.titleLarge
                                          ?.copyWith(
                                            fontWeight: FontWeight.w700,
                                          ),
                                    ),
                                    const SizedBox(height: 4),
                                    Text(
                                      '${selected.jobTitle} (${selected.employeeRegId})',
                                      style: theme.textTheme.bodyMedium
                                          ?.copyWith(
                                            color: scheme.onSurfaceVariant,
                                          ),
                                    ),
                                  ],
                                ),
                                if (selected.staffDepartment != null)
                                  AppDepartmentPill(
                                    department: selected.staffDepartment!,
                                  ),
                              ],
                            ),
                            const SizedBox(height: 16),
                            Row(
                              children: [
                                Expanded(
                                  child: AppMetricCard(
                                    label: 'Assignments',
                                    value: '${selected.activeAssignments}',
                                    icon: Icons.task_alt_outlined,
                                  ),
                                ),
                                const SizedBox(width: 8),
                                Expanded(
                                  child: AppMetricCard(
                                    label: 'Project Plans',
                                    value: '${selected.activePlans}',
                                    icon: Icons.account_tree_outlined,
                                  ),
                                ),
                              ],
                            ),
                            if (model.canWriteWorkflows) ...[
                              const SizedBox(height: 16),
                              AppButton(
                                key: ValueKey<String>(
                                  'detail_assign_task_${selected.primeId}',
                                ),
                                label: 'Assign Task to ${selected.name}',
                                icon: Icons.assignment_add,
                                expand: true,
                                onPressed:
                                    () => unawaited(
                                      _openAssignmentSheet(
                                        context,
                                        model,
                                        initialAssigneePrimeId:
                                            selected.primeId,
                                      ),
                                    ),
                              ),
                            ],
                          ],
                        ),
                      ),
                    ),
                    const SizedBox(height: 16),
                    const AppSectionHeader(
                      title: 'Assigned Tasks & Project Plans',
                    ),
                    const SizedBox(height: 8),
                    ..._buildStaffAssignedItems(context, model, selected),
                  ],
                ),
              ),
    );
  }

  List<Widget> _buildStaffAssignedItems(
    BuildContext context,
    WorkflowsViewModel model,
    StaffWorkloadEntry staff,
  ) {
    final linkedTasks =
        model.allAssignments
            .where(
              (a) =>
                  !a.isClosed &&
                  a.assignees.any(
                    (p) => !p.isCreator && p.primeId == staff.primeId,
                  ),
            )
            .toList();
    final linkedPlans =
        model.allPlans
            .where(
              (p) =>
                  !p.isClosed &&
                  p.assignees.any(
                    (m) => !m.isCreator && m.primeId == staff.primeId,
                  ),
            )
            .toList();

    if (linkedTasks.isEmpty && linkedPlans.isEmpty) {
      return [
        Card(
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Text(
              '${staff.name} currently has 0 active task assignments or project plans.',
            ),
          ),
        ),
      ];
    }

    return [
      for (final task in linkedTasks) ...[
        ListTile(
          tileColor: Theme.of(context).colorScheme.surfaceContainerLow,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(12),
          ),
          leading: const Icon(Icons.task_alt_outlined),
          title: Text(task.title),
          subtitle: Text(
            '${task.completedSteps}/${task.totalSteps} steps (${task.progressPercent}%)',
          ),
          trailing: AppStatusBadge(
            label: task.priority.label,
            tone: task.priority.statusTone,
          ),
          onTap: () {
            model.selectAssignment(task.taskId);
            model.setActiveTab(WorkflowHubTab.assignments);
          },
        ),
        const SizedBox(height: 8),
      ],
      for (final plan in linkedPlans) ...[
        ListTile(
          tileColor: Theme.of(context).colorScheme.surfaceContainerLow,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(12),
          ),
          leading: const Icon(Icons.account_tree_outlined),
          title: Text(plan.title),
          subtitle: Text(
            'Plan • ${plan.completedSteps}/${plan.totalSteps} steps (${plan.progressPercent}%)',
          ),
          trailing: AppStatusBadge(
            label: plan.priority.label,
            tone: plan.priority.statusTone,
          ),
          onTap: () {
            model.selectPlan(plan.planId);
            model.setActiveTab(WorkflowHubTab.plans);
          },
        ),
        const SizedBox(height: 8),
      ],
    ];
  }

  // ---------------------------------------------------------------------------
  // Sheets: New Task Assignment, New Project Plan & Add Step
  // ---------------------------------------------------------------------------

  Future<void> _openAssignmentSheet(
    BuildContext context,
    WorkflowsViewModel model, {
    int? initialAssigneePrimeId,
  }) async {
    final titleCtrl = TextEditingController();
    final descCtrl = TextEditingController();
    final dueCtrl = TextEditingController(text: '2027-01-15');
    final stepsCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    var priority = WorkflowPriority.high;
    final selectedPrimeIds = <int>{
      if (initialAssigneePrimeId != null) initialAssigneePrimeId,
    };

    final created = await AppAdaptiveSheet.show<WorkflowAssignment?>(
      context: context,
      title: 'New Task Assignment',
      subtitle:
          'Assign a multi-step checklist to teachers or back-office staff',
      maxDialogWidth: 620,
      builder: (sheetCtx) {
        return _ControllersScope(
          controllers: [titleCtrl, descCtrl, dueCtrl, stepsCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Task Title',
                      controller: titleCtrl,
                      hintText: 'e.g. Fleet RTO Fitness Renewal Audit',
                      validator:
                          (v) =>
                              (v == null || v.trim().isEmpty)
                                  ? 'Task title is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Description & Instructions',
                      controller: descCtrl,
                      maxLines: 2,
                      hintText: 'Scope, rack codes, or compliance notes',
                    ),
                    const SizedBox(height: 12),
                    Text('Priority', style: Theme.of(ctx).textTheme.labelLarge),
                    const SizedBox(height: 6),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final p in WorkflowPriority.values)
                          ChoiceChip(
                            label: Text(p.label),
                            selected: priority == p,
                            onSelected:
                                (_) => setSheetState(() => priority = p),
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Due Date (YYYY-MM-DD)',
                      controller: dueCtrl,
                    ),
                    const SizedBox(height: 12),
                    Text(
                      'Assign Staff Members',
                      style: Theme.of(ctx).textTheme.labelLarge,
                    ),
                    const SizedBox(height: 6),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final staff in model.rosterStaff)
                          FilterChip(
                            key: ValueKey<String>(
                              'picker_staff_${staff.primeId}',
                            ),
                            label: Text(
                              '${staff.name} (${staff.isUnassigned ? "Unassigned" : "${staff.activeTasks} active"})',
                            ),
                            selected: selectedPrimeIds.contains(staff.primeId),
                            onSelected: (sel) {
                              setSheetState(() {
                                if (sel) {
                                  selectedPrimeIds.add(staff.primeId);
                                } else {
                                  selectedPrimeIds.remove(staff.primeId);
                                }
                              });
                            },
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Initial Checklist Steps (one per line)',
                      controller: stepsCtrl,
                      maxLines: 3,
                      hintText:
                          'Inspect bus PUC expiry dates\nUpload renewed RTO scan to DMS',
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      key: const ValueKey<String>('submit_task_assignment_btn'),
                      label: 'Create Task Assignment',
                      icon: Icons.check_circle_outline,
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final drafts =
                            stepsCtrl.text
                                .split(RegExp(r'\r?\n'))
                                .map((s) => s.trim())
                                .where((s) => s.isNotEmpty)
                                .map((s) => WorkflowStepDraft(title: s))
                                .toList();
                        final res = await model.createAssignment(
                          title: titleCtrl.text,
                          description: descCtrl.text,
                          priority: priority,
                          dueDate: dueCtrl.text.trim(),
                          assigneePrimeIds: selectedPrimeIds.toList(),
                          steps: drafts,
                        );
                        if (res != null && sheetCtx.mounted) {
                          Navigator.of(sheetCtx).pop(res);
                        }
                      },
                    ),
                  ],
                ),
              );
            },
          ),
        );
      },
    );

    if (created != null && context.mounted) {
      model.setActiveTab(WorkflowHubTab.assignments);
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(SnackBar(content: Text('Assigned "${created.title}".')));
    }
  }

  Future<void> _openPlanSheet(
    BuildContext context,
    WorkflowsViewModel model,
  ) async {
    final titleCtrl = TextEditingController();
    final descCtrl = TextEditingController();
    final dueCtrl = TextEditingController(text: '2027-02-01');
    final stepsCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    var priority = WorkflowPriority.high;
    final selectedPrimeIds = <int>{};

    const templates = <({String title, String desc, String steps})>[
      (
        title: 'Annual Inspection Prep',
        desc:
            'Statutory board dossier readiness across Registrar, HR, and Labs.',
        steps:
            'Audit statutory affiliation certificates\nVerify faculty POCSO clearances\nComplete fire & lab safety sign-off',
      ),
      (
        title: 'Admissions Intake Plan',
        desc: 'Term 2 parent enquiry tours, document checks, and seat offers.',
        steps:
            'Publish intake circular\nClear Registrar DMS verification queue\nIssue provisional fee plans',
      ),
      (
        title: 'Fleet Audit Plan',
        desc: 'Quarterly bus RTO fitness, PUC, and GPS route compliance audit.',
        steps:
            'Verify all bus RTO fitness dates\nInspect first-aid & speed governors\nArchive signed compliance sheet',
      ),
    ];

    final created = await AppAdaptiveSheet.show<WorkflowPlan?>(
      context: context,
      title: 'New Project Plan',
      subtitle: 'Multi-step institutional or back-office project plan',
      maxDialogWidth: 620,
      builder: (sheetCtx) {
        return _ControllersScope(
          controllers: [titleCtrl, descCtrl, dueCtrl, stepsCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Text(
                      'Quick Institutional Templates',
                      style: Theme.of(ctx).textTheme.labelLarge,
                    ),
                    const SizedBox(height: 6),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final tpl in templates)
                          ActionChip(
                            label: Text(tpl.title),
                            onPressed: () {
                              setSheetState(() {
                                titleCtrl.text = tpl.title;
                                descCtrl.text = tpl.desc;
                                stepsCtrl.text = tpl.steps;
                              });
                            },
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Project Plan Title',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              (v == null || v.trim().isEmpty)
                                  ? 'Plan title is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Project Scope & Outcome',
                      controller: descCtrl,
                      maxLines: 2,
                    ),
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final p in WorkflowPriority.values)
                          ChoiceChip(
                            label: Text(p.label),
                            selected: priority == p,
                            onSelected:
                                (_) => setSheetState(() => priority = p),
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Target Completion Date (YYYY-MM-DD)',
                      controller: dueCtrl,
                    ),
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final staff in model.rosterStaff)
                          FilterChip(
                            label: Text(staff.name),
                            selected: selectedPrimeIds.contains(staff.primeId),
                            onSelected: (sel) {
                              setSheetState(() {
                                if (sel) {
                                  selectedPrimeIds.add(staff.primeId);
                                } else {
                                  selectedPrimeIds.remove(staff.primeId);
                                }
                              });
                            },
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Plan Milestones (one per line)',
                      controller: stepsCtrl,
                      maxLines: 3,
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      key: const ValueKey<String>('submit_project_plan_btn'),
                      label: 'Create Project Plan',
                      icon: Icons.rocket_launch_outlined,
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final drafts =
                            stepsCtrl.text
                                .split(RegExp(r'\r?\n'))
                                .map((s) => s.trim())
                                .where((s) => s.isNotEmpty)
                                .map((s) => WorkflowStepDraft(title: s))
                                .toList();
                        final res = await model.createPlan(
                          title: titleCtrl.text,
                          description: descCtrl.text,
                          priority: priority,
                          dueDate: dueCtrl.text.trim(),
                          assigneePrimeIds: selectedPrimeIds.toList(),
                          steps: drafts,
                        );
                        if (res != null && sheetCtx.mounted) {
                          Navigator.of(sheetCtx).pop(res);
                        }
                      },
                    ),
                  ],
                ),
              );
            },
          ),
        );
      },
    );

    if (created != null && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Created plan "${created.title}".')),
      );
    }
  }
}

class _ResponsiveChecklistFrame extends StatelessWidget {
  const _ResponsiveChecklistFrame({required this.child});

  final Widget child;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        if (constraints.maxWidth >= 460 || !constraints.maxWidth.isFinite) {
          return child;
        }
        final targetWidth = math.max(constraints.maxWidth, 460.0);
        return FittedBox(
          fit: BoxFit.scaleDown,
          alignment: Alignment.topCenter,
          child: SizedBox(width: targetWidth, child: child),
        );
      },
    );
  }
}

class _WorkflowMasterTile extends StatelessWidget {
  const _WorkflowMasterTile({
    required this.title,
    required this.subtitle,
    required this.priority,
    required this.statusLabel,
    required this.statusTone,
    required this.progressText,
    required this.progressFraction,
    required this.assigneesLabel,
    this.dueLabel,
    required this.selected,
    required this.onTap,
    super.key,
  });

  final String title;
  final String subtitle;
  final WorkflowPriority priority;
  final String statusLabel;
  final AppStatusTone statusTone;
  final String progressText;
  final double progressFraction;
  final String assigneesLabel;
  final String? dueLabel;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return Card(
      color: selected ? scheme.secondaryContainer : scheme.surface,
      child: InkWell(
        borderRadius: BorderRadius.circular(16),
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Expanded(
                    child: Text(
                      title,
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                  ),
                  const SizedBox(width: 8),
                  AppStatusBadge(
                    label: priority.label,
                    tone: priority.statusTone,
                  ),
                ],
              ),
              if (subtitle.isNotEmpty) ...[
                const SizedBox(height: 4),
                Text(
                  subtitle,
                  maxLines: 2,
                  overflow: TextOverflow.ellipsis,
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: scheme.onSurfaceVariant,
                  ),
                ),
              ],
              const SizedBox(height: 12),
              Wrap(
                alignment: WrapAlignment.spaceBetween,
                crossAxisAlignment: WrapCrossAlignment.center,
                spacing: 8,
                runSpacing: 4,
                children: [
                  Text(
                    progressText,
                    style: theme.textTheme.labelMedium?.copyWith(
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                  AppStatusBadge(label: statusLabel, tone: statusTone),
                ],
              ),
              const SizedBox(height: 6),
              ClipRRect(
                borderRadius: BorderRadius.circular(999),
                child: LinearProgressIndicator(
                  value: progressFraction,
                  minHeight: 6,
                  semanticsLabel: '$title progress: $progressText',
                  backgroundColor: scheme.surfaceContainerHighest,
                  valueColor: AlwaysStoppedAnimation<Color>(scheme.primary),
                ),
              ),
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                runSpacing: 4,
                children: [
                  Text(
                    assigneesLabel,
                    style: theme.textTheme.labelSmall?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                  if (dueLabel != null)
                    Text(
                      '• $dueLabel',
                      style: theme.textTheme.labelSmall?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _InlineStepComposerCard extends StatelessWidget {
  const _InlineStepComposerCard({
    required this.controller,
    required this.hintText,
    required this.buttonKey,
    required this.submitting,
    required this.onAdd,
  });

  final TextEditingController controller;
  final String hintText;
  final Key buttonKey;
  final bool submitting;
  final VoidCallback onAdd;

  @override
  Widget build(BuildContext context) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(12),
        child: Row(
          children: [
            Expanded(
              child: TextField(
                controller: controller,
                textInputAction: TextInputAction.done,
                decoration: InputDecoration(
                  labelText: 'Next action step',
                  hintText: hintText,
                  isDense: true,
                  border: const OutlineInputBorder(),
                ),
                onSubmitted: (_) => onAdd(),
              ),
            ),
            const SizedBox(width: 8),
            FilledButton.tonalIcon(
              key: buttonKey,
              onPressed: submitting ? null : onAdd,
              icon: const Icon(Icons.add, size: 18),
              label: const Text('Add'),
            ),
          ],
        ),
      ),
    );
  }
}

class _AssigneesAndActionsCard extends StatelessWidget {
  const _AssigneesAndActionsCard({
    required this.assignees,
    required this.isClosed,
    required this.canModify,
    required this.onToggleClosed,
    required this.onDelete,
    this.closeLabel = 'Close Task',
    this.reopenLabel = 'Reopen Task',
  });

  final List<WorkflowAssigneeRecord> assignees;
  final bool isClosed;
  final bool canModify;
  final VoidCallback onToggleClosed;
  final VoidCallback onDelete;
  final String closeLabel;
  final String reopenLabel;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Text(
              'Team & Workflow Controls',
              style: theme.textTheme.titleSmall?.copyWith(
                fontWeight: FontWeight.w700,
              ),
            ),
            const SizedBox(height: 8),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                for (final person in assignees)
                  if (person.staffDepartment != null)
                    Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Chip(
                          avatar: const Icon(Icons.person_outline, size: 16),
                          label: Text(person.name),
                        ),
                        const SizedBox(width: 4),
                        AppDepartmentPill(department: person.staffDepartment!),
                      ],
                    )
                  else
                    Chip(
                      avatar: const Icon(Icons.person_outline, size: 16),
                      label: Text(
                        person.isCreator
                            ? '${person.name} (Creator)'
                            : person.name,
                      ),
                    ),
              ],
            ),
            if (canModify) ...[
              const SizedBox(height: 12),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  OutlinedButton.icon(
                    onPressed: onToggleClosed,
                    icon: Icon(
                      isClosed
                          ? Icons.replay_outlined
                          : Icons.check_circle_outline,
                      size: 18,
                    ),
                    label: Text(isClosed ? reopenLabel : closeLabel),
                  ),
                  TextButton.icon(
                    onPressed: onDelete,
                    icon: const Icon(Icons.delete_outline, size: 18),
                    label: const Text('Delete'),
                  ),
                ],
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _ControllersScope extends StatefulWidget {
  const _ControllersScope({required this.controllers, required this.child});

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_ControllersScope> createState() => _ControllersScopeState();
}

class _ControllersScopeState extends State<_ControllersScope> {
  @override
  void dispose() {
    for (final c in widget.controllers) {
      c.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => widget.child;
}
