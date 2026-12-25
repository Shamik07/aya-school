import 'dart:async';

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
import '../dms/dms_inline_preview.dart';
import '../dms/entity_document_vault.dart';
import 'alumni_view_model.dart';

/// Stage 3 (`S3.6`) Alumni Management Workspace:
/// - Tab 1: `Alumni Directory`
/// - Tab 2: `Graduation Batches`
/// - Tab 3: `Join Applications`
class AlumniView extends StatefulWidget {
  const AlumniView({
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
  State<AlumniView> createState() => _AlumniViewState();
}

class _AlumniViewState extends State<AlumniView> {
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
  final TextEditingController _higherEdCtrl = TextEditingController();

  @override
  void dispose() {
    _searchCtrl.dispose();
    _higherEdCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<AlumniViewModel>.reactive(
      viewModelBuilder:
          () => AlumniViewModel(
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
                _buildTabBar(context, model),
                Expanded(child: _buildActiveTab(context, model)),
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
            title: const Text('Alumni Management'),
            actions: [
              IconButton(
                tooltip: 'Refresh alumni directory',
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
    AlumniViewModel model, {
    required bool isWide,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    final primaryAction = switch (model.activeTab) {
      AlumniWorkspaceTab.batches =>
        model.canManageAlumni
            ? AppButton(
              key: const ValueKey<String>('create_alumni_batch_btn'),
              label: 'Create Graduation Batch',
              icon: Icons.school_outlined,
              onPressed:
                  model.submitting
                      ? null
                      : () => unawaited(_openBatchSheet(context, model)),
            )
            : null,
      AlumniWorkspaceTab.applications ||
      AlumniWorkspaceTab.directory => AppButton(
        key: const ValueKey<String>('open_alumni_join_sheet_btn'),
        label: model.canManageAlumni ? 'Add Graduate' : 'Join Your Class',
        icon: Icons.how_to_reg_outlined,
        onPressed:
            model.submitting
                ? null
                : () => unawaited(_openJoinApplicationSheet(context, model)),
      ),
    };

    final summaryPills = Wrap(
      spacing: 8,
      runSpacing: 8,
      children: [
        AppStatusBadge(
          label: '${model.allDirectory.length} Verified Alumni',
          tone: AppStatusTone.primary,
          icon: Icons.diversity_3_outlined,
        ),
        AppStatusBadge(
          label: '${model.featuredAlumniCount} Featured',
          icon: Icons.auto_awesome_outlined,
        ),
        AppStatusBadge(
          label: '${model.batches.length} Batches',
          icon: Icons.calendar_today_outlined,
        ),
        if (model.pendingApplicationsCount > 0)
          AppStatusBadge(
            label: '${model.pendingApplicationsCount} Pending Verification',
            tone: AppStatusTone.warning,
            icon: Icons.pending_actions_outlined,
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
                          Text(
                            'Alumni Network, Graduation Batches & Verification',
                            style: theme.textTheme.titleLarge?.copyWith(
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          const SizedBox(height: 6),
                          summaryPills,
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
                    Text(
                      'Alumni Network & Batches',
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 8),
                    summaryPills,
                    if (primaryAction != null) ...[
                      const SizedBox(height: 12),
                      primaryAction,
                    ],
                  ],
                ),
      ),
    );
  }

  Widget _buildTabBar(BuildContext context, AlumniViewModel model) {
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
            for (final tab in AlumniWorkspaceTab.values) ...[
              ChoiceChip(
                key: ValueKey<String>('alumni_tab_${tab.name}'),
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

  Widget _buildActiveTab(BuildContext context, AlumniViewModel model) {
    if (model.isBusy &&
        model.allDirectory.isEmpty &&
        model.batches.isEmpty &&
        model.allApplications.isEmpty) {
      return const Padding(
        padding: EdgeInsets.all(16),
        child: AppSkeletonList(label: 'Loading alumni directory and batches'),
      );
    }

    if (model.errorMessage != null &&
        model.allDirectory.isEmpty &&
        model.batches.isEmpty) {
      return AppErrorState(
        title: 'Alumni directory unavailable',
        message: model.errorMessage!,
        onRetry: model.load,
      );
    }

    return switch (model.activeTab) {
      AlumniWorkspaceTab.directory => _buildDirectoryTab(context, model),
      AlumniWorkspaceTab.batches => _buildBatchesTab(context, model),
      AlumniWorkspaceTab.applications => _buildApplicationsTab(context, model),
    };
  }

  // ---------------------------------------------------------------------------
  // TAB 1: Alumni Directory
  // ---------------------------------------------------------------------------

  Widget _buildDirectoryTab(BuildContext context, AlumniViewModel model) {
    final selected = model.selectedAlumni;
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return AppMasterDetailScaffold(
      masterWidth: 400,
      hasSelection: selected != null,
      onClearSelection: () => model.selectAlumni(null),
      detailTitle: selected?.name ?? 'Alumni Profile',
      emptyDetailTitle: 'Select an alumni member',
      emptyDetailMessage:
          'Explore university placements, careers, and featured alumni mentors.',
      emptyDetailIcon: Icons.diversity_3_outlined,
      master: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: AppSearchFilterBar(
              controller: _searchCtrl,
              hintText: 'Search name, company, or university',
              onChanged: model.setSearchQuery,
              onSubmitted: (val) => unawaited(model.searchDirectoryRemote(val)),
              filters: [
                FilterChip(
                  label: const Text('All Years'),
                  selected: model.graduationYearFilter == null,
                  onSelected: (_) => model.setGraduationYearFilter(null),
                ),
                for (final year in model.availableGraduationYears)
                  FilterChip(
                    key: ValueKey<String>('alumni_year_chip_$year'),
                    label: Text('Class of $year'),
                    selected: model.graduationYearFilter == year,
                    onSelected:
                        (sel) =>
                            model.setGraduationYearFilter(sel ? year : null),
                  ),
                FilterChip(
                  key: const ValueKey<String>('featured_alumni_filter_chip'),
                  label: const Text('Featured Alumni'),
                  selected: model.featuredOnly,
                  onSelected: model.setFeaturedOnly,
                ),
              ],
            ),
          ),
          Expanded(
            child:
                model.filteredDirectory.isEmpty
                    ? const AppEmptyState(
                      title: 'No alumni match your search',
                      message:
                          'Clear graduation year or keyword filters to see the full directory.',
                      icon: Icons.person_search_outlined,
                    )
                    : ListView.separated(
                      padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
                      itemCount: model.filteredDirectory.length,
                      separatorBuilder: (_, _) => const SizedBox(height: 8),
                      itemBuilder: (context, index) {
                        final member = model.filteredDirectory[index];
                        final isSelected =
                            selected?.exStudentId == member.exStudentId;
                        return Card(
                          key: ValueKey<String>(
                            'alumni_member_card_${member.exStudentId}',
                          ),
                          color:
                              isSelected
                                  ? scheme.secondaryContainer
                                  : scheme.surface,
                          child: InkWell(
                            borderRadius: BorderRadius.circular(16),
                            onTap: () => model.selectAlumni(member.exStudentId),
                            child: Padding(
                              padding: const EdgeInsets.all(16),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Row(
                                    children: [
                                      AppRoleAvatar(
                                        name: member.name,
                                        role: AyaRoleThemeId.exStudent,
                                        radius: 18,
                                      ),
                                      const SizedBox(width: 12),
                                      Expanded(
                                        child: Text(
                                          member.name,
                                          style: theme.textTheme.titleMedium
                                              ?.copyWith(
                                                fontWeight: FontWeight.w700,
                                              ),
                                        ),
                                      ),
                                      if (member.graduationYear != null)
                                        AppStatusBadge(
                                          label: '${member.graduationYear}',
                                        ),
                                    ],
                                  ),
                                  if (member.currentOccupation != null ||
                                      member.higherEducation != null) ...[
                                    const SizedBox(height: 4),
                                    Text(
                                      [
                                        if (member.currentOccupation != null &&
                                            member
                                                .currentOccupation!
                                                .isNotEmpty)
                                          member.currentOccupation!,
                                        if (member.higherEducation != null &&
                                            member.higherEducation!.isNotEmpty)
                                          member.higherEducation!,
                                      ].join(' • '),
                                      style: theme.textTheme.bodySmall
                                          ?.copyWith(
                                            color: scheme.onSurfaceVariant,
                                          ),
                                    ),
                                  ],
                                  if (member.isFeaturedAlumni) ...[
                                    const SizedBox(height: 8),
                                    const AppStatusBadge(
                                      label: 'Featured Alumni',
                                      tone: AppStatusTone.primary,
                                      icon: Icons.auto_awesome_outlined,
                                    ),
                                  ],
                                ],
                              ),
                            ),
                          ),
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
                child: Card(
                  child: Padding(
                    padding: const EdgeInsets.all(20),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Wrap(
                          spacing: 8,
                          runSpacing: 8,
                          children: [
                            if (selected.graduationYear != null)
                              AppStatusBadge(
                                label: 'Class of ${selected.graduationYear}',
                                tone: AppStatusTone.primary,
                                icon: Icons.school_outlined,
                              ),
                            if (selected.batchName.isNotEmpty)
                              AppStatusBadge(label: selected.batchName),
                            if (selected.divisionName.isNotEmpty)
                              AppStatusBadge(label: selected.divisionName),
                            if (selected.isFeaturedAlumni)
                              const AppStatusBadge(
                                label: 'Featured Alumni',
                                tone: AppStatusTone.primary,
                                icon: Icons.auto_awesome_outlined,
                              ),
                          ],
                        ),
                        const SizedBox(height: 16),
                        Text(
                          selected.name,
                          style: theme.textTheme.headlineSmall?.copyWith(
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                        if (selected.currentOccupation != null &&
                            selected.currentOccupation!.isNotEmpty) ...[
                          const SizedBox(height: 12),
                          ListTile(
                            contentPadding: EdgeInsets.zero,
                            leading: const Icon(Icons.work_outline),
                            title: const Text('Current Role / Pursuit'),
                            subtitle: Text(selected.currentOccupation!),
                          ),
                        ],
                        if (selected.higherEducation != null &&
                            selected.higherEducation!.isNotEmpty)
                          ListTile(
                            contentPadding: EdgeInsets.zero,
                            leading: const Icon(Icons.account_balance_outlined),
                            title: const Text('University / Higher Education'),
                            subtitle: Text(selected.higherEducation!),
                          ),
                        if (selected.email != null &&
                            selected.email!.isNotEmpty)
                          ListTile(
                            contentPadding: EdgeInsets.zero,
                            leading: const Icon(Icons.mail_outline),
                            title: const Text('Verified Alumni Contact'),
                            subtitle: Text(selected.email!),
                          ),
                        if (selected.bio != null &&
                            selected.bio!.isNotEmpty) ...[
                          const Divider(height: 24),
                          Text(
                            'Campus Highlights & Mentorship Bio',
                            style: theme.textTheme.labelLarge?.copyWith(
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          const SizedBox(height: 6),
                          Text(selected.bio!),
                        ],
                      ],
                    ),
                  ),
                ),
              ),
    );
  }

  // ---------------------------------------------------------------------------
  // TAB 2: Graduation Batches
  // ---------------------------------------------------------------------------

  Widget _buildBatchesTab(BuildContext context, AlumniViewModel model) {
    final selected = model.selectedBatch;
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return AppMasterDetailScaffold(
      masterWidth: 400,
      hasSelection: selected != null,
      onClearSelection: () => model.selectBatch(null),
      detailTitle: selected?.className ?? 'Graduation Batch',
      emptyDetailTitle: 'Select a graduation batch',
      emptyDetailMessage:
          'Manage graduating cohorts, divisions, and enrolled alumni counts.',
      emptyDetailIcon: Icons.school_outlined,
      master:
          model.batches.isEmpty
              ? AppEmptyState(
                title: 'No graduation batches configured',
                message:
                    'Create graduation batches such as Class of 2025 or Class of 2026.',
                icon: Icons.school_outlined,
                action:
                    model.canManageAlumni
                        ? AppButton(
                          label: 'Create Graduation Batch',
                          onPressed:
                              () => unawaited(_openBatchSheet(context, model)),
                        )
                        : null,
              )
              : ListView.separated(
                padding: const EdgeInsets.all(16),
                itemCount: model.batches.length,
                separatorBuilder: (_, _) => const SizedBox(height: 8),
                itemBuilder: (context, index) {
                  final batch = model.batches[index];
                  final isSelected = selected?.batchId == batch.batchId;
                  return Card(
                    key: ValueKey<String>('alumni_batch_card_${batch.batchId}'),
                    color:
                        isSelected ? scheme.secondaryContainer : scheme.surface,
                    child: ListTile(
                      leading: CircleAvatar(
                        backgroundColor: scheme.primaryContainer,
                        foregroundColor: scheme.onPrimaryContainer,
                        child: Text(
                          batch.classAbb.isEmpty ? 'ALM' : batch.classAbb,
                          style: theme.textTheme.labelSmall?.copyWith(
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ),
                      title: Text(
                        batch.className,
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      subtitle: Text(
                        'Year ${batch.graduationYear ?? "—"} • ${batch.divisions.length} division(s)',
                      ),
                      trailing: AppStatusBadge(
                        label: '${batch.alumniCount} Alumni',
                        tone: AppStatusTone.primary,
                      ),
                      onTap: () => model.selectBatch(batch.batchId),
                    ),
                  );
                },
              ),
      detail:
          selected == null
              ? null
              : SingleChildScrollView(
                padding: const EdgeInsets.all(16),
                child: Card(
                  child: Padding(
                    padding: const EdgeInsets.all(20),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            Expanded(
                              child: Text(
                                selected.className,
                                style: theme.textTheme.headlineSmall?.copyWith(
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                            ),
                            if (selected.graduationYear != null)
                              AppStatusBadge(
                                label: 'Graduated ${selected.graduationYear}',
                                tone: AppStatusTone.primary,
                              ),
                          ],
                        ),
                        if (selected.description.isNotEmpty) ...[
                          const SizedBox(height: 8),
                          Text(selected.description),
                        ],
                        const SizedBox(height: 16),
                        Text(
                          'Cohort Divisions',
                          style: theme.textTheme.titleSmall?.copyWith(
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                        const SizedBox(height: 8),
                        Wrap(
                          spacing: 8,
                          runSpacing: 8,
                          children: [
                            for (final div in selected.divisions)
                              Chip(
                                avatar: const Icon(
                                  Icons.groups_2_outlined,
                                  size: 16,
                                ),
                                label: Text(
                                  '${div.divisionName} (${div.divisionAbb})',
                                ),
                              ),
                          ],
                        ),
                        const SizedBox(height: 20),
                        Wrap(
                          spacing: 8,
                          runSpacing: 8,
                          children: [
                            FilledButton.tonalIcon(
                              onPressed: () {
                                model.setGraduationYearFilter(
                                  selected.graduationYear,
                                );
                                model.setActiveTab(
                                  AlumniWorkspaceTab.directory,
                                );
                              },
                              icon: const Icon(
                                Icons.diversity_3_outlined,
                                size: 18,
                              ),
                              label: Text(
                                'View ${selected.alumniCount} Enrolled Alumni',
                              ),
                            ),
                            if (model.canManageAlumni)
                              OutlinedButton.icon(
                                key: ValueKey<String>(
                                  'edit_alumni_batch_btn_${selected.batchId}',
                                ),
                                onPressed:
                                    () => unawaited(
                                      _openBatchSheet(
                                        context,
                                        model,
                                        existing: selected,
                                      ),
                                    ),
                                icon: const Icon(Icons.edit_outlined, size: 18),
                                label: const Text('Edit Batch'),
                              ),
                          ],
                        ),
                      ],
                    ),
                  ),
                ),
              ),
    );
  }

  // ---------------------------------------------------------------------------
  // TAB 3: Join Applications & Registrar Approval Queue
  // ---------------------------------------------------------------------------

  Widget _buildApplicationsTab(BuildContext context, AlumniViewModel model) {
    final selected = model.selectedApplication;
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return AppMasterDetailScaffold(
      masterWidth: 400,
      hasSelection: selected != null,
      onClearSelection: () => model.selectApplication(null),
      detailTitle: selected?.applicantName ?? 'Alumni Application',
      emptyDetailTitle: 'Select a join application',
      emptyDetailMessage:
          'Verify ex-student graduation details and DMS proof documents before enrolling.',
      emptyDetailIcon: Icons.verified_user_outlined,
      master: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                FilterChip(
                  label: const Text('All'),
                  selected: model.appStatusFilter == null,
                  onSelected: (_) => model.setApplicationStatusFilter(null),
                ),
                for (final st in AlumniApplicationStatus.values)
                  FilterChip(
                    label: Text(st.label),
                    selected: model.appStatusFilter == st,
                    onSelected:
                        (sel) =>
                            model.setApplicationStatusFilter(sel ? st : null),
                  ),
              ],
            ),
          ),
          Expanded(
            child:
                model.filteredApplications.isEmpty
                    ? AppEmptyState(
                      title: 'No alumni join applications',
                      message:
                          'Ex-students can apply to join the verified school alumni directory.',
                      icon: Icons.how_to_reg_outlined,
                      action: AppButton(
                        label:
                            model.canManageAlumni
                                ? 'Add Graduate'
                                : 'Join Your Class',
                        onPressed:
                            () => unawaited(
                              _openJoinApplicationSheet(context, model),
                            ),
                      ),
                    )
                    : ListView.separated(
                      padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
                      itemCount: model.filteredApplications.length,
                      separatorBuilder: (_, _) => const SizedBox(height: 8),
                      itemBuilder: (context, index) {
                        final app = model.filteredApplications[index];
                        final isSelected =
                            selected?.applicationId == app.applicationId;
                        return Card(
                          key: ValueKey<String>(
                            'alumni_app_card_${app.applicationId}',
                          ),
                          color:
                              isSelected
                                  ? scheme.secondaryContainer
                                  : scheme.surface,
                          child: ListTile(
                            title: Text(
                              app.applicantName,
                              style: theme.textTheme.titleMedium?.copyWith(
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                            subtitle: Text(
                              'Class of ${app.graduationYear ?? "—"} • ${app.currentOccupation ?? app.note}',
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                            ),
                            trailing: AppStatusBadge(
                              label: app.status.label,
                              tone: app.status.statusTone,
                            ),
                            onTap:
                                () =>
                                    model.selectApplication(app.applicationId),
                          ),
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
                    Card(
                      child: Padding(
                        padding: const EdgeInsets.all(20),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.stretch,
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
                                      selected.applicantName,
                                      style: theme.textTheme.headlineSmall
                                          ?.copyWith(
                                            fontWeight: FontWeight.w700,
                                          ),
                                    ),
                                    if (selected.applicantEmail != null)
                                      Text(
                                        selected.applicantEmail!,
                                        style: theme.textTheme.bodySmall
                                            ?.copyWith(
                                              color: scheme.onSurfaceVariant,
                                            ),
                                      ),
                                  ],
                                ),
                                AppStatusBadge(
                                  label: selected.status.label,
                                  tone: selected.status.statusTone,
                                ),
                              ],
                            ),
                            const SizedBox(height: 12),
                            Text(
                              'Graduation Year: ${selected.graduationYear ?? "—"}${selected.batchName.isNotEmpty ? " (${selected.batchName})" : ""}',
                            ),
                            if (selected.currentOccupation != null &&
                                selected.currentOccupation!.isNotEmpty) ...[
                              const SizedBox(height: 4),
                              Text(
                                'Occupation / University: ${selected.currentOccupation}',
                              ),
                            ],
                            const SizedBox(height: 12),
                            DecoratedBox(
                              decoration: BoxDecoration(
                                color: scheme.surfaceContainerLow,
                                borderRadius: BorderRadius.circular(12),
                                border: Border.all(
                                  color: scheme.outlineVariant,
                                ),
                              ),
                              child: Padding(
                                padding: const EdgeInsets.all(12),
                                child: Text(selected.note),
                              ),
                            ),
                            if (selected.proofDocumentId != null) ...[
                              const SizedBox(height: 12),
                              OutlinedButton.icon(
                                onPressed:
                                    () => unawaited(
                                      _previewProofDoc(
                                        context,
                                        selected.proofDocumentId!,
                                      ),
                                    ),
                                icon: const Icon(Icons.visibility_outlined),
                                label: Text(
                                  'Preview Graduation Proof (#${selected.proofDocumentId})',
                                ),
                              ),
                            ],
                            if (selected.reasonRejected != null &&
                                selected.reasonRejected!.isNotEmpty) ...[
                              const SizedBox(height: 12),
                              Text(
                                'Rejection Reason: ${selected.reasonRejected}',
                                style: theme.textTheme.bodySmall?.copyWith(
                                  color: scheme.error,
                                ),
                              ),
                            ],
                            if (model.canDecideApplication(selected) &&
                                selected.status ==
                                    AlumniApplicationStatus.pending) ...[
                              const Divider(height: 28),
                              Text(
                                'Registrar & Leadership Verification',
                                style: theme.textTheme.titleSmall?.copyWith(
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                              const SizedBox(height: 8),
                              AppTextField(
                                label:
                                    'Verified University / Higher Education (optional)',
                                controller: _higherEdCtrl,
                                hintText: 'e.g. St. Xaviers College',
                              ),
                              const SizedBox(height: 8),
                              SwitchListTile(
                                key: const ValueKey<String>(
                                  'approve_featured_alumni_toggle',
                                ),
                                contentPadding: EdgeInsets.zero,
                                title: const Text(
                                  'Highlight as Featured Alumni Mentor',
                                ),
                                value: model.approveAsFeatured,
                                onChanged: model.setApproveAsFeatured,
                              ),
                              const SizedBox(height: 8),
                              Wrap(
                                spacing: 8,
                                runSpacing: 8,
                                children: [
                                  AppButton(
                                    key: ValueKey<String>(
                                      'approve_alumni_app_btn_${selected.applicationId}',
                                    ),
                                    label: 'Approve & Enroll Alumni',
                                    icon: Icons.verified_outlined,
                                    isBusy: model.submitting,
                                    onPressed: () async {
                                      final res = await model.decideApplication(
                                        selected.applicationId,
                                        decision: 'approve',
                                        higherEducation: _higherEdCtrl.text,
                                      );
                                      if (res != null && context.mounted) {
                                        _higherEdCtrl.clear();
                                        ScaffoldMessenger.of(
                                          context,
                                        ).showSnackBar(
                                          SnackBar(
                                            content: Text(
                                              'Approved ${selected.applicantName} into Alumni Directory.',
                                            ),
                                          ),
                                        );
                                      }
                                    },
                                  ),
                                  OutlinedButton.icon(
                                    key: ValueKey<String>(
                                      'reject_alumni_app_btn_${selected.applicationId}',
                                    ),
                                    onPressed:
                                        model.submitting
                                            ? null
                                            : () async {
                                              await model.decideApplication(
                                                selected.applicationId,
                                                decision: 'reject',
                                                reasonRejected:
                                                    'Roll number or graduation year could not be verified.',
                                              );
                                            },
                                    icon: const Icon(Icons.close, size: 18),
                                    label: const Text('Reject'),
                                  ),
                                ],
                              ),
                            ],
                          ],
                        ),
                      ),
                    ),
                    const SizedBox(height: 12),
                    EntityDocumentVault(
                      authApi: widget.authApi,
                      dmsApi: _dmsApi,
                      filePicker: _filePicker,
                      fileDownloader: _fileDownloader,
                      entityType: 'application',
                      entityId: selected.applicationId,
                      entityLabel: 'Alumni Proof • ${selected.applicantName}',
                      diagnostics: widget.diagnostics,
                      compact: true,
                    ),
                  ],
                ),
              ),
    );
  }

  // ---------------------------------------------------------------------------
  // Sheets & DMS Preview
  // ---------------------------------------------------------------------------

  Future<void> _previewProofDoc(BuildContext context, int docId) async {
    try {
      final doc = await _dmsApi.getDocument(docId);
      if (!context.mounted) return;
      await showDmsInlinePreviewModal(
        context: context,
        document: doc,
        dmsApi: _dmsApi,
        fileDownloader: _fileDownloader,
        diagnostics: widget.diagnostics,
      );
    } catch (_) {
      if (!context.mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Could not preview proof document #$docId.')),
      );
    }
  }

  Future<void> _openBatchSheet(
    BuildContext context,
    AlumniViewModel model, {
    AlumniBatchRecord? existing,
  }) async {
    final yearCtrl = TextEditingController(
      text: '${existing?.graduationYear ?? 2026}',
    );
    final nameCtrl = TextEditingController(
      text: existing?.className ?? 'Class of 2026',
    );
    final descCtrl = TextEditingController(
      text: existing?.description ?? 'Graduating Class of 2026 Alumni Cohort',
    );
    final divCtrl = TextEditingController(
      text:
          existing == null
              ? 'Batch 2026 - Division A'
              : existing.divisions.map((d) => d.divisionName).join('\n'),
    );
    final formKey = GlobalKey<FormState>();

    final saved = await AppAdaptiveSheet.show<AlumniBatchRecord?>(
      context: context,
      title:
          existing == null
              ? 'Create Graduation Batch'
              : 'Edit Graduation Batch',
      maxDialogWidth: 560,
      builder: (sheetCtx) {
        return _AlumniControllersScope(
          controllers: [yearCtrl, nameCtrl, descCtrl, divCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(
                  label: 'Graduation Year (YYYY)',
                  controller: yearCtrl,
                  keyboardType: TextInputType.number,
                  validator: (v) {
                    final parsed = int.tryParse((v ?? '').trim());
                    if (parsed == null || parsed < 1950 || parsed > 2100) {
                      return 'Enter a valid 4-digit graduation year';
                    }
                    return null;
                  },
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Batch Title',
                  controller: nameCtrl,
                  validator:
                      (v) =>
                          (v == null || v.trim().isEmpty)
                              ? 'Batch title is required'
                              : null,
                ),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Description',
                  controller: descCtrl,
                  maxLines: 2,
                ),
                if (existing == null) ...[
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Divisions (one per line)',
                    controller: divCtrl,
                    maxLines: 2,
                  ),
                ],
                const SizedBox(height: 16),
                AppButton(
                  key: const ValueKey<String>('submit_alumni_batch_btn'),
                  label:
                      existing == null ? 'Create Batch' : 'Save Batch Changes',
                  icon: Icons.school_outlined,
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final year = int.parse(yearCtrl.text.trim());
                    final divs =
                        divCtrl.text
                            .split(RegExp(r'\r?\n'))
                            .map((s) => s.trim())
                            .where((s) => s.isNotEmpty)
                            .map((s) => AlumniDivisionDraft(divisionName: s))
                            .toList();
                    final res = await model.createOrUpdateBatch(
                      editingBatchId: existing?.batchId,
                      graduationYear: year,
                      className: nameCtrl.text,
                      description: descCtrl.text,
                      divisions: divs,
                    );
                    if (res != null && sheetCtx.mounted) {
                      Navigator.of(sheetCtx).pop(res);
                    }
                  },
                ),
              ],
            ),
          ),
        );
      },
    );

    if (saved != null && context.mounted) {
      model.setActiveTab(AlumniWorkspaceTab.batches);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Saved graduation batch "${saved.className}".')),
      );
    }
  }

  Future<void> _openJoinApplicationSheet(
    BuildContext context,
    AlumniViewModel model,
  ) async {
    final firstBatch = model.batches.firstOrNull;
    final yearCtrl = TextEditingController(
      text: '${firstBatch?.graduationYear ?? 2025}',
    );
    final occCtrl = TextEditingController();
    final noteCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    var selectedBatchId = firstBatch?.batchId;

    final created = await AppAdaptiveSheet.show<AlumniApplicationRecord?>(
      context: context,
      title: 'Join School Alumni Directory',
      subtitle: 'Submit graduation details & DMS proof for Registrar approval',
      maxDialogWidth: 600,
      builder: (sheetCtx) {
        return _AlumniControllersScope(
          controllers: [yearCtrl, occCtrl, noteCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Graduation Year',
                      controller: yearCtrl,
                      keyboardType: TextInputType.number,
                      validator: (v) {
                        final parsed = int.tryParse((v ?? '').trim());
                        if (parsed == null || parsed < 1950 || parsed > 2100) {
                          return 'Enter a valid graduation year';
                        }
                        return null;
                      },
                    ),
                    if (model.batches.isNotEmpty) ...[
                      const SizedBox(height: 12),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          for (final b in model.batches)
                            ChoiceChip(
                              label: Text(b.className),
                              selected: selectedBatchId == b.batchId,
                              onSelected: (_) {
                                setSheetState(() {
                                  selectedBatchId = b.batchId;
                                  if (b.graduationYear != null) {
                                    yearCtrl.text = '${b.graduationYear}';
                                  }
                                });
                              },
                            ),
                        ],
                      ),
                    ],
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Current Occupation or University',
                      controller: occCtrl,
                      hintText: 'e.g. Software Engineer / IIT Bombay',
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Roll Number & Verification Note',
                      controller: noteCtrl,
                      maxLines: 3,
                      validator:
                          (v) =>
                              (v == null || v.trim().isEmpty)
                                  ? 'Verification note is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    if ((widget.authApi.currentSession?.user.userId ?? 0) > 0)
                      EntityDocumentVault(
                        authApi: widget.authApi,
                        dmsApi: _dmsApi,
                        filePicker: _filePicker,
                        fileDownloader: _fileDownloader,
                        entityType: 'application',
                        entityId: widget.authApi.currentSession!.user.userId,
                        entityLabel: 'Graduation Proof',
                        diagnostics: widget.diagnostics,
                        compact: true,
                      ),
                    const SizedBox(height: 16),
                    AppButton(
                      key: const ValueKey<String>('submit_alumni_join_app_btn'),
                      label: 'Submit Alumni Application',
                      icon: Icons.send_outlined,
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final res = await model.submitJoinApplication(
                          graduationYear: int.parse(yearCtrl.text.trim()),
                          batchId: selectedBatchId,
                          currentOccupation: occCtrl.text,
                          note: noteCtrl.text,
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
      model.setActiveTab(AlumniWorkspaceTab.applications);
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text(
            'Alumni join application submitted for Registrar verification.',
          ),
        ),
      );
    }
  }
}

class _AlumniControllersScope extends StatefulWidget {
  const _AlumniControllersScope({
    required this.controllers,
    required this.child,
  });

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_AlumniControllersScope> createState() =>
      _AlumniControllersScopeState();
}

class _AlumniControllersScopeState extends State<_AlumniControllersScope> {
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
