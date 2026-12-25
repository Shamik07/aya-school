import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/role_labels.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/dms/mock_dms_api.dart';
import '../../core/workflows_hiring/mock_workflows_hiring_api.dart';
import '../../core/workflows_hiring/workflows_hiring_api.dart';
import '../../core/workflows_hiring/workflows_hiring_models.dart';
import '../dms/dms_inline_preview.dart';
import '../dms/entity_document_vault.dart';
import 'vacancies_view_model.dart';

/// Stage 3 (`S3.5`) 6-Tab School Vacancies / Hire Tutor & 5-Tab Candidate
/// Application & DMS Resume Portal.
class VacanciesView extends StatefulWidget {
  const VacanciesView({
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
  State<VacanciesView> createState() => _VacanciesViewState();
}

class _VacanciesViewState extends State<VacanciesView> {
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
  final TextEditingController _messageCtrl = TextEditingController();

  // Candidate 5-Tab Bio form controllers
  final TextEditingController _bioCtrl = TextEditingController();
  final TextEditingController _qualCtrl = TextEditingController();
  final TextEditingController _expCtrl = TextEditingController();
  final TextEditingController _lastJobCtrl = TextEditingController();
  final TextEditingController _salaryCtrl = TextEditingController();
  VacancyRoleType _preferredRole = VacancyRoleType.teacher;
  int? _hydratedProfileUserId;

  @override
  void dispose() {
    _searchCtrl.dispose();
    _messageCtrl.dispose();
    _bioCtrl.dispose();
    _qualCtrl.dispose();
    _expCtrl.dispose();
    _lastJobCtrl.dispose();
    _salaryCtrl.dispose();
    super.dispose();
  }

  void _syncBioControllers(CandidateProfile? profile) {
    if (profile == null) return;
    if (_hydratedProfileUserId == profile.userId) return;
    _hydratedProfileUserId = profile.userId;
    _bioCtrl.text = profile.bio;
    _qualCtrl.text = profile.highestQualification;
    _expCtrl.text = '${profile.experienceYears}';
    _lastJobCtrl.text = profile.lastJob;
    _salaryCtrl.text = profile.expectedSalaryRange ?? '';
    _preferredRole = profile.preferredRoleType;
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<VacanciesViewModel>.reactive(
      viewModelBuilder:
          () => VacanciesViewModel(
            widget.authApi,
            _workflowsApi,
            _dmsApi,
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
        _syncBioControllers(model.candidateProfile);

        final body = LayoutBuilder(
          builder: (context, constraints) {
            final isWide = constraints.maxWidth >= 720;
            final content = Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                _buildTopWorkspaceHeader(context, model, isWide: isWide),
                _buildSubTabBar(context, model),
                Expanded(child: _buildActiveSurface(context, model)),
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

        final isCompact = MediaQuery.sizeOf(context).width < 600;
        return Scaffold(
          appBar: AppBar(
            title: Text(isCompact ? 'Hiring' : 'Vacancies & Candidate Portal'),
            actions: [
              IconButton(
                tooltip: 'Refresh recruitment hub',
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

  Widget _buildTopWorkspaceHeader(
    BuildContext context,
    VacanciesViewModel model, {
    required bool isWide,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    final modeSelector = Wrap(
      spacing: 8,
      runSpacing: 8,
      children: [
        ChoiceChip(
          key: const ValueKey<String>('mode_school_hiring_chip'),
          avatar: const Icon(Icons.work_outline, size: 18),
          label: const Text('Hiring Tools'),
          selected: model.mode == VacancyWorkspaceMode.schoolHiring,
          onSelected:
              (_) => model.setWorkspaceMode(VacancyWorkspaceMode.schoolHiring),
        ),
        if (model.canApplyAsCandidate)
          ChoiceChip(
            key: const ValueKey<String>('mode_candidate_portal_chip'),
            avatar: const Icon(Icons.badge_outlined, size: 18),
            label: const Text('Find Jobs'),
            selected: model.mode == VacancyWorkspaceMode.candidatePortal,
            onSelected:
                (_) => model.setWorkspaceMode(
                  VacancyWorkspaceMode.candidatePortal,
                ),
          ),
      ],
    );

    Widget? primaryAction;
    if (model.mode == VacancyWorkspaceMode.schoolHiring) {
      if (model.schoolTab == SchoolVacancyTab.hiringReviews &&
          model.canPostTutorVacancy) {
        primaryAction = AppButton(
          key: const ValueKey<String>('write_hiring_review_btn'),
          label: 'Write Review',
          icon: Icons.rate_review_outlined,
          onPressed:
              model.submitting
                  ? null
                  : () => unawaited(_openWriteReviewSheet(context, model)),
        );
      } else if (model.canPostTutorVacancy) {
        primaryAction = AppButton(
          key: const ValueKey<String>('post_vacancy_btn'),
          label: 'Post Vacancy',
          icon: Icons.post_add_outlined,
          onPressed:
              model.submitting
                  ? null
                  : () => unawaited(_openVacancyFormSheet(context, model)),
        );
      }
    }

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
                            'Faculty Recruitment, Visiting Tutors & Resume Vault',
                            style: theme.textTheme.titleLarge?.copyWith(
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          const SizedBox(height: 8),
                          modeSelector,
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
                      'Recruitment & Candidate Portal',
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 8),
                    modeSelector,
                    if (primaryAction != null) ...[
                      const SizedBox(height: 12),
                      primaryAction,
                    ],
                  ],
                ),
      ),
    );
  }

  Widget _buildSubTabBar(BuildContext context, VacanciesViewModel model) {
    final scheme = Theme.of(context).colorScheme;
    final chips =
        model.mode == VacancyWorkspaceMode.schoolHiring
            ? <Widget>[
              for (final tab in SchoolVacancyTab.values)
                ChoiceChip(
                  key: ValueKey<String>('school_vacancy_tab_${tab.name}'),
                  label: Text(tab.label),
                  selected: model.schoolTab == tab,
                  onSelected: (_) => model.setSchoolTab(tab),
                ),
            ]
            : <Widget>[
              for (final tab in CandidatePortalTab.values)
                ChoiceChip(
                  key: ValueKey<String>('candidate_portal_tab_${tab.name}'),
                  label: Text(tab.label),
                  selected: model.candidateTab == tab,
                  onSelected: (_) => model.setCandidateTab(tab),
                ),
            ];

    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
      ),
      child: LayoutBuilder(
        builder: (context, constraints) {
          if (constraints.maxWidth >= 840) {
            return Padding(
              padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 8),
              child: Wrap(spacing: 8, runSpacing: 6, children: chips),
            );
          }
          return SingleChildScrollView(
            scrollDirection: Axis.horizontal,
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
            child: Row(
              children: [
                for (var i = 0; i < chips.length; i++) ...[
                  if (i > 0) const SizedBox(width: 8),
                  chips[i],
                ],
              ],
            ),
          );
        },
      ),
    );
  }

  Widget _buildActiveSurface(BuildContext context, VacanciesViewModel model) {
    if (model.isBusy && model.allVacancies.isEmpty) {
      return const Padding(
        padding: EdgeInsets.all(16),
        child: AppSkeletonList(label: 'Loading vacancies and candidate portal'),
      );
    }

    if (model.errorMessage != null && model.allVacancies.isEmpty) {
      return AppErrorState(
        title: 'Vacancies unavailable',
        message: model.errorMessage!,
        onRetry: model.load,
      );
    }

    if (model.mode == VacancyWorkspaceMode.candidatePortal) {
      return switch (model.candidateTab) {
        CandidatePortalTab.bioQualifications => _buildCandidateBioTab(
          context,
          model,
        ),
        CandidatePortalTab.resumeVault => _buildCandidateResumeVaultTab(
          context,
          model,
        ),
        CandidatePortalTab.teachingSubjects => _buildCandidateSubjectsTab(
          context,
          model,
        ),
        CandidatePortalTab.appliedPosts => _buildCandidateAppliedPostsTab(
          context,
          model,
        ),
        CandidatePortalTab.candidateReviews => _buildCandidateReviewsTab(
          context,
          model,
        ),
      };
    }

    return switch (model.schoolTab) {
      SchoolVacancyTab.openVacancies => _buildOpenVacanciesTab(context, model),
      SchoolVacancyTab.manageVacancies => _buildManageVacanciesTab(
        context,
        model,
      ),
      SchoolVacancyTab.applicantReplies => _buildApplicantRepliesTab(
        context,
        model,
      ),
      SchoolVacancyTab.shortlistedInterviews => _buildShortlistedTab(
        context,
        model,
      ),
      SchoolVacancyTab.hiringReviews => _buildHiringReviewsTab(context, model),
      SchoolVacancyTab.qaMessages => _buildQaMessagesTab(context, model),
    };
  }

  // ===========================================================================
  // 6-TAB SCHOOL HIRING WORKSPACE
  // ===========================================================================

  Widget _buildOpenVacanciesTab(
    BuildContext context,
    VacanciesViewModel model,
  ) {
    final selected = model.selectedOpenVacancy;
    return AppMasterDetailScaffold(
      masterWidth: 400,
      hasSelection: selected != null,
      onClearSelection: () => model.selectOpenVacancy(null),
      detailTitle: selected?.title ?? 'Vacancy Details',
      emptyDetailTitle: 'Select an open role',
      emptyDetailMessage:
          'Inspect teaching, visiting tutor, or back-office requirements and apply with your DMS resume.',
      emptyDetailIcon: Icons.work_outline,
      master: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: AppSearchFilterBar(
              controller: _searchCtrl,
              hintText: 'Search vacancies or subjects',
              onChanged: model.setSearchQuery,
              filters: [
                FilterChip(
                  label: const Text('All Roles'),
                  selected: model.roleFilter == null,
                  onSelected: (_) => model.setRoleFilter(null),
                ),
                for (final r in VacancyRoleType.values)
                  FilterChip(
                    key: ValueKey<String>('vacancy_role_filter_${r.wireValue}'),
                    label: Text(r.label),
                    selected: model.roleFilter == r,
                    onSelected: (sel) => model.setRoleFilter(sel ? r : null),
                  ),
              ],
            ),
          ),
          Expanded(
            child:
                model.openFilteredVacancies.isEmpty
                    ? const AppEmptyState(
                      title: 'No open vacancies match your filter',
                      message:
                          'Switch role filters or check back for newly posted positions.',
                      icon: Icons.work_off_outlined,
                    )
                    : ListView.separated(
                      padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
                      itemCount: model.openFilteredVacancies.length,
                      separatorBuilder: (_, _) => const SizedBox(height: 8),
                      itemBuilder: (context, index) {
                        final vac = model.openFilteredVacancies[index];
                        return _VacancyListCard(
                          key: ValueKey<String>(
                            'open_vacancy_card_${vac.vacancyId}',
                          ),
                          vacancy: vac,
                          selected: selected?.vacancyId == vac.vacancyId,
                          onTap: () => model.selectOpenVacancy(vac.vacancyId),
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
                child: _buildVacancyDetailCard(
                  context,
                  model,
                  selected,
                  allowManageControls: false,
                ),
              ),
    );
  }

  Widget _buildManageVacanciesTab(
    BuildContext context,
    VacanciesViewModel model,
  ) {
    final selected = model.selectedManagedVacancy;
    return AppMasterDetailScaffold(
      masterWidth: 400,
      hasSelection: selected != null,
      onClearSelection: () => model.selectManagedVacancy(null),
      detailTitle: selected?.title ?? 'Manage Vacancy',
      emptyDetailTitle: 'Select a vacancy to edit or close',
      emptyDetailMessage:
          'Post new faculty/staff roles, update compensation bands, or close filled openings.',
      emptyDetailIcon: Icons.edit_note_outlined,
      master: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: AppSearchFilterBar(
              controller: _searchCtrl,
              hintText: 'Filter posted vacancies',
              onChanged: model.setSearchQuery,
            ),
          ),
          Expanded(
            child:
                model.managedFilteredVacancies.isEmpty
                    ? AppEmptyState(
                      title: 'No vacancies posted yet',
                      message:
                          'Publish your first teacher, tutor, or back-office opening.',
                      icon: Icons.post_add_outlined,
                      action:
                          model.canPostTutorVacancy
                              ? AppButton(
                                label: 'Post Vacancy',
                                onPressed:
                                    () => unawaited(
                                      _openVacancyFormSheet(context, model),
                                    ),
                              )
                              : null,
                    )
                    : ListView.separated(
                      padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
                      itemCount: model.managedFilteredVacancies.length,
                      separatorBuilder: (_, _) => const SizedBox(height: 8),
                      itemBuilder: (context, index) {
                        final vac = model.managedFilteredVacancies[index];
                        return _VacancyListCard(
                          key: ValueKey<String>(
                            'manage_vacancy_card_${vac.vacancyId}',
                          ),
                          vacancy: vac,
                          selected: selected?.vacancyId == vac.vacancyId,
                          onTap:
                              () => model.selectManagedVacancy(vac.vacancyId),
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
                child: _buildVacancyDetailCard(
                  context,
                  model,
                  selected,
                  allowManageControls: true,
                ),
              ),
    );
  }

  Widget _buildVacancyDetailCard(
    BuildContext context,
    VacanciesViewModel model,
    VacancyRecord vacancy, {
    required bool allowManageControls,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return Card(
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                AppStatusBadge(
                  label: vacancy.roleType.label,
                  tone: AppStatusTone.primary,
                  icon: Icons.work_outline,
                ),
                AppStatusBadge(label: vacancy.employmentLabel),
                AppStatusBadge(
                  label: vacancy.isOpen ? 'Accepting Applications' : 'Closed',
                  tone:
                      vacancy.isOpen
                          ? AppStatusTone.primary
                          : AppStatusTone.neutral,
                ),
                AppStatusBadge(
                  label: '${vacancy.numberOfApplicants} Applicants',
                  icon: Icons.people_outline,
                ),
              ],
            ),
            const SizedBox(height: 12),
            Text(
              vacancy.title,
              style: theme.textTheme.headlineSmall?.copyWith(
                fontWeight: FontWeight.w700,
              ),
            ),
            if (vacancy.schoolTitle.isNotEmpty) ...[
              const SizedBox(height: 4),
              Text(
                vacancy.schoolTitle,
                style: theme.textTheme.bodyMedium?.copyWith(
                  color: scheme.onSurfaceVariant,
                ),
              ),
            ],
            const SizedBox(height: 16),
            Wrap(
              spacing: 16,
              runSpacing: 8,
              children: [
                if (vacancy.subjectTitle.isNotEmpty)
                  Text('Subject: ${vacancy.subjectTitle}'),
                Text('Experience: ${vacancy.experienceYears}+ years'),
                if (vacancy.salaryRange != null &&
                    vacancy.salaryRange!.isNotEmpty)
                  Text('Compensation: ${vacancy.salaryRange}'),
              ],
            ),
            if (vacancy.description.isNotEmpty) ...[
              const SizedBox(height: 16),
              Text(vacancy.description, style: theme.textTheme.bodyMedium),
            ],
            const SizedBox(height: 20),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                if (vacancy.isOpen && model.canApplyAsCandidate)
                  AppButton(
                    key: ValueKey<String>(
                      'apply_vacancy_btn_${vacancy.vacancyId}',
                    ),
                    label: 'Apply Now',
                    icon: Icons.send_outlined,
                    onPressed:
                        model.submitting
                            ? null
                            : () => unawaited(
                              _openApplySheet(context, model, vacancy),
                            ),
                  ),
                OutlinedButton.icon(
                  onPressed: () {
                    unawaited(model.selectMessageVacancy(vacancy.vacancyId));
                    model.setSchoolTab(SchoolVacancyTab.qaMessages);
                  },
                  icon: const Icon(Icons.forum_outlined, size: 18),
                  label: const Text('Hiring Q&A'),
                ),
                if (allowManageControls && model.canPostTutorVacancy) ...[
                  OutlinedButton.icon(
                    onPressed:
                        () => unawaited(
                          _openVacancyFormSheet(
                            context,
                            model,
                            existing: vacancy,
                          ),
                        ),
                    icon: const Icon(Icons.edit_outlined, size: 18),
                    label: const Text('Edit'),
                  ),
                  OutlinedButton.icon(
                    onPressed:
                        () => unawaited(
                          model.createOrUpdateVacancy(
                            editingVacancyId: vacancy.vacancyId,
                            title: vacancy.title,
                            description: vacancy.description,
                            roleType: vacancy.roleType,
                            employmentType: vacancy.employmentType,
                            subjectId: vacancy.subjectId,
                            experienceYears: vacancy.experienceYears,
                            salaryRange: vacancy.salaryRange,
                            isOpen: !vacancy.isOpen,
                          ),
                        ),
                    icon: Icon(
                      vacancy.isOpen
                          ? Icons.lock_outline
                          : Icons.lock_open_outlined,
                      size: 18,
                    ),
                    label: Text(
                      vacancy.isOpen ? 'Close Vacancy' : 'Reopen Vacancy',
                    ),
                  ),
                  TextButton.icon(
                    onPressed: () async {
                      final ok =
                          await showDialog<bool>(
                            context: context,
                            builder:
                                (dialogCtx) => AppConfirmationDialog(
                                  title: 'Delete Vacancy?',
                                  message:
                                      'Remove "${vacancy.title}" from school postings?',
                                  cancelLabel: 'Cancel',
                                  confirmLabel: 'Delete Vacancy',
                                  isDestructive: true,
                                  onCancel:
                                      () => Navigator.of(dialogCtx).pop(false),
                                  onConfirm:
                                      () => Navigator.of(dialogCtx).pop(true),
                                ),
                          ) ??
                          false;
                      if (ok && context.mounted) {
                        await model.deleteVacancy(vacancy.vacancyId);
                      }
                    },
                    icon: const Icon(Icons.delete_outline, size: 18),
                    label: const Text('Delete'),
                  ),
                ],
              ],
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildApplicantRepliesTab(
    BuildContext context,
    VacanciesViewModel model,
  ) {
    if (!model.canInspectReplies) {
      return AppEmptyState(
        title: 'HR & Leadership Access Only',
        message:
            'Candidate applications and confidential resumes are restricted to HR Team, Principal, and School Admin. Track your own applications in Find Jobs.',
        icon: Icons.lock_person_outlined,
        action: AppButton(
          label: 'Open My Candidate Portal',
          onPressed:
              () =>
                  model.setWorkspaceMode(VacancyWorkspaceMode.candidatePortal),
        ),
      );
    }

    final selected = model.selectedReply;
    return AppMasterDetailScaffold(
      masterWidth: 400,
      hasSelection: selected != null,
      onClearSelection: () => model.selectReply(null),
      detailTitle: selected?.candidateName ?? 'Applicant Dossier',
      emptyDetailTitle: 'Select a candidate application',
      emptyDetailMessage:
          'Preview DMS PDF resumes inline and shortlist candidates for demo lessons.',
      emptyDetailIcon: Icons.assignment_ind_outlined,
      master: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: AppSearchFilterBar(
              controller: _searchCtrl,
              hintText: 'Search applicants or qualifications',
              onChanged: model.setSearchQuery,
              filters: [
                FilterChip(
                  label: const Text('All Stages'),
                  selected: model.replyStatusFilter == null,
                  onSelected: (_) => model.setReplyStatusFilter(null),
                ),
                for (final st in VacancyReplyStatus.values)
                  FilterChip(
                    label: Text(st.label),
                    selected: model.replyStatusFilter == st,
                    onSelected:
                        (sel) => model.setReplyStatusFilter(sel ? st : null),
                  ),
              ],
            ),
          ),
          Expanded(
            child:
                model.filteredReplies.isEmpty
                    ? const AppEmptyState(
                      title: 'No candidate applications yet',
                      message:
                          'Incoming applications for open school vacancies will appear here.',
                      icon: Icons.inbox_outlined,
                    )
                    : ListView.separated(
                      padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
                      itemCount: model.filteredReplies.length,
                      separatorBuilder: (_, _) => const SizedBox(height: 8),
                      itemBuilder: (context, index) {
                        final rep = model.filteredReplies[index];
                        return _ReplyMasterTile(
                          key: ValueKey<String>(
                            'reply_card_${rep.vacancyReplyId}',
                          ),
                          reply: rep,
                          selected:
                              selected?.vacancyReplyId == rep.vacancyReplyId,
                          onTap: () => model.selectReply(rep.vacancyReplyId),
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
                child: _buildReplyInspectorCard(context, model, selected),
              ),
    );
  }

  Widget _buildShortlistedTab(BuildContext context, VacanciesViewModel model) {
    if (!model.canInspectReplies) {
      return const AppEmptyState(
        title: 'Shortlisted Pipeline Restricted',
        message:
            'Only HR, Principal, School Admin, and Trustees can view interview pipelines.',
        icon: Icons.event_available_outlined,
      );
    }
    final list = model.shortlistedReplies;
    final selected = model.selectedShortlistedReply;

    return AppMasterDetailScaffold(
      masterWidth: 400,
      hasSelection: selected != null,
      onClearSelection: () => model.selectShortlistedReply(null),
      detailTitle: selected?.candidateName ?? 'Interview Schedule',
      emptyDetailTitle: 'Select a shortlisted candidate',
      emptyDetailMessage:
          'Review scheduled demo lesson dates, panel notes, and offer decisions.',
      emptyDetailIcon: Icons.event_note_outlined,
      master:
          list.isEmpty
              ? const AppEmptyState(
                title: 'No shortlisted candidates yet',
                message:
                    'Shortlist applicants from the Applicant Replies tab to schedule interviews.',
                icon: Icons.person_search_outlined,
              )
              : ListView.separated(
                padding: const EdgeInsets.all(16),
                itemCount: list.length,
                separatorBuilder: (_, _) => const SizedBox(height: 8),
                itemBuilder: (context, index) {
                  final rep = list[index];
                  return _ReplyMasterTile(
                    key: ValueKey<String>(
                      'shortlisted_card_${rep.vacancyReplyId}',
                    ),
                    reply: rep,
                    selected: selected?.vacancyReplyId == rep.vacancyReplyId,
                    onTap:
                        () => model.selectShortlistedReply(rep.vacancyReplyId),
                  );
                },
              ),
      detail:
          selected == null
              ? null
              : SingleChildScrollView(
                padding: const EdgeInsets.all(16),
                child: _buildReplyInspectorCard(context, model, selected),
              ),
    );
  }

  Widget _buildReplyInspectorCard(
    BuildContext context,
    VacanciesViewModel model,
    VacancyReplyRecord reply,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return Card(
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
                      reply.candidateName,
                      style: theme.textTheme.headlineSmall?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      'Applied for ${reply.vacancyTitle}',
                      style: theme.textTheme.bodyMedium?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ),
                AppStatusBadge(
                  label: reply.status.label,
                  tone: reply.status.statusTone,
                ),
              ],
            ),
            const SizedBox(height: 16),
            Wrap(
              spacing: 16,
              runSpacing: 8,
              children: [
                if (reply.highestQualification != null &&
                    reply.highestQualification!.isNotEmpty)
                  Text('Qualification: ${reply.highestQualification}'),
                Text('Experience: ${reply.experienceYears} yrs'),
                if (reply.candidateEmail != null)
                  Text('Email: ${reply.candidateEmail}'),
              ],
            ),
            const SizedBox(height: 16),
            DecoratedBox(
              decoration: BoxDecoration(
                color: scheme.surfaceContainerLow,
                borderRadius: BorderRadius.circular(12),
                border: Border.all(color: scheme.outlineVariant),
              ),
              child: Padding(
                padding: const EdgeInsets.all(12),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'Candidate Cover Note',
                      style: theme.textTheme.labelLarge?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(reply.coverNote),
                  ],
                ),
              ),
            ),
            if (reply.interviewDate != null ||
                (reply.interviewNotes != null &&
                    reply.interviewNotes!.isNotEmpty)) ...[
              const SizedBox(height: 12),
              DecoratedBox(
                decoration: BoxDecoration(
                  color: scheme.secondaryContainer,
                  borderRadius: BorderRadius.circular(12),
                ),
                child: Padding(
                  padding: const EdgeInsets.all(12),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        'Interview & Demo Schedule',
                        style: theme.textTheme.labelLarge?.copyWith(
                          color: scheme.onSecondaryContainer,
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      if (reply.interviewDate != null)
                        Text(
                          'Date: ${reply.interviewDate} • ${reply.interviewTime ?? "11:00:00"}',
                          style: theme.textTheme.bodyMedium?.copyWith(
                            color: scheme.onSecondaryContainer,
                          ),
                        ),
                      if (reply.interviewNotes != null &&
                          reply.interviewNotes!.isNotEmpty)
                        Text(
                          reply.interviewNotes!,
                          style: theme.textTheme.bodySmall?.copyWith(
                            color: scheme.onSecondaryContainer,
                          ),
                        ),
                    ],
                  ),
                ),
              ),
            ],
            if (reply.resumeDocumentId != null) ...[
              const SizedBox(height: 16),
              OutlinedButton.icon(
                key: ValueKey<String>(
                  'preview_resume_btn_${reply.vacancyReplyId}',
                ),
                onPressed:
                    () => unawaited(
                      _previewResumeById(context, reply.resumeDocumentId!),
                    ),
                icon: const Icon(Icons.picture_as_pdf_outlined),
                label: Text('Preview DMS Resume (#${reply.resumeDocumentId})'),
              ),
            ],
            if (model.canManageSchoolVacancies) ...[
              const SizedBox(height: 20),
              Text(
                'Advance Recruitment Stage',
                style: theme.textTheme.titleSmall?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  FilledButton.tonalIcon(
                    key: ValueKey<String>(
                      'shortlist_btn_${reply.vacancyReplyId}',
                    ),
                    onPressed:
                        model.submitting
                            ? null
                            : () => unawaited(
                              model.advanceReplyStage(
                                reply.vacancyReplyId,
                                status: VacancyReplyStatus.shortlisted,
                              ),
                            ),
                    icon: const Icon(Icons.fact_check_outlined, size: 18),
                    label: const Text('Shortlist'),
                  ),
                  OutlinedButton.icon(
                    key: ValueKey<String>(
                      'schedule_interview_btn_${reply.vacancyReplyId}',
                    ),
                    onPressed:
                        model.submitting
                            ? null
                            : () => unawaited(
                              _openInterviewScheduleSheet(
                                context,
                                model,
                                reply,
                              ),
                            ),
                    icon: const Icon(Icons.event_outlined, size: 18),
                    label: const Text('Schedule Interview'),
                  ),
                  OutlinedButton.icon(
                    key: ValueKey<String>(
                      'extend_offer_btn_${reply.vacancyReplyId}',
                    ),
                    onPressed:
                        model.submitting
                            ? null
                            : () => unawaited(
                              model.advanceReplyStage(
                                reply.vacancyReplyId,
                                status: VacancyReplyStatus.offered,
                              ),
                            ),
                    icon: const Icon(
                      Icons.workspace_premium_outlined,
                      size: 18,
                    ),
                    label: const Text('Extend Offer'),
                  ),
                  TextButton.icon(
                    key: ValueKey<String>('reject_btn_${reply.vacancyReplyId}'),
                    onPressed:
                        model.submitting
                            ? null
                            : () => unawaited(
                              model.advanceReplyStage(
                                reply.vacancyReplyId,
                                status: VacancyReplyStatus.rejected,
                              ),
                            ),
                    icon: const Icon(Icons.close, size: 18),
                    label: const Text('Reject'),
                  ),
                ],
              ),
            ],
          ],
        ),
      ),
    );
  }

  Widget _buildHiringReviewsTab(
    BuildContext context,
    VacanciesViewModel model,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 960),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              AppSmileRatingBar.distribution(
                counts: model.reviewRatingDistribution,
                semanticLabel: 'Demo lesson & candidate evaluation summary',
              ),
              const SizedBox(height: 16),
              if (model.reviews.isEmpty)
                const AppEmptyState(
                  title: 'No candidate reviews recorded yet',
                  message:
                      'Record 5-level demo lecture and interview evaluations.',
                  icon: Icons.reviews_outlined,
                )
              else
                for (final rev in model.reviews) ...[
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
                              Text(
                                rev.title,
                                style: theme.textTheme.titleMedium?.copyWith(
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                              AppStatusBadge(
                                label: '${rev.rating} / 5 Rating',
                                tone:
                                    rev.rating >= 4
                                        ? AppStatusTone.primary
                                        : AppStatusTone.warning,
                                icon: Icons.star_outline_rounded,
                              ),
                            ],
                          ),
                          const SizedBox(height: 4),
                          Text(
                            [
                              if (rev.candidateName.isNotEmpty)
                                'Candidate: ${rev.candidateName}',
                              if (rev.subjectTitle.isNotEmpty)
                                'Subject: ${rev.subjectTitle}',
                              if (rev.reviewerName.isNotEmpty)
                                'Reviewed by ${rev.reviewerName}',
                            ].join(' • '),
                            style: theme.textTheme.bodySmall?.copyWith(
                              color: scheme.onSurfaceVariant,
                            ),
                          ),
                          if (rev.description.isNotEmpty) ...[
                            const SizedBox(height: 8),
                            Text(rev.description),
                          ],
                        ],
                      ),
                    ),
                  ),
                  const SizedBox(height: 8),
                ],
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildQaMessagesTab(BuildContext context, VacanciesViewModel model) {
    final selectedVac = model.selectedMessageVacancy;
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return AppMasterDetailScaffold(
      masterWidth: 360,
      hasSelection: selectedVac != null,
      onClearSelection: () => unawaited(model.selectMessageVacancy(null)),
      detailTitle: selectedVac?.title ?? 'Hiring Q&A Thread',
      emptyDetailTitle: 'Select a vacancy thread',
      emptyDetailMessage:
          'Coordinate demo lesson timings and recruitment questions per vacancy.',
      emptyDetailIcon: Icons.forum_outlined,
      master:
          model.allVacancies.isEmpty
              ? const AppEmptyState(
                title: 'No vacancies available',
                message: 'Post a vacancy to open a recruitment Q&A room.',
                icon: Icons.chat_bubble_outline,
              )
              : ListView.separated(
                padding: const EdgeInsets.all(16),
                itemCount: model.allVacancies.length,
                separatorBuilder: (_, _) => const SizedBox(height: 8),
                itemBuilder: (context, index) {
                  final vac = model.allVacancies[index];
                  final isSelected = selectedVac?.vacancyId == vac.vacancyId;
                  return Card(
                    color:
                        isSelected ? scheme.secondaryContainer : scheme.surface,
                    child: ListTile(
                      key: ValueKey<String>('qa_vacancy_tile_${vac.vacancyId}'),
                      leading: const Icon(Icons.forum_outlined),
                      title: Text(
                        vac.title,
                        maxLines: 2,
                        overflow: TextOverflow.ellipsis,
                      ),
                      subtitle: Text(vac.roleType.label),
                      onTap:
                          () => unawaited(
                            model.selectMessageVacancy(vac.vacancyId),
                          ),
                    ),
                  );
                },
              ),
      detail:
          selectedVac == null
              ? null
              : Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Text(
                      'Recruitment Q&A • ${selectedVac.title}',
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 12),
                    Expanded(
                      child:
                          model.loadingMessages
                              ? const AppSkeletonList(
                                label: 'Loading Q&A thread',
                              )
                              : model.messages.isEmpty
                              ? const AppEmptyState(
                                title: 'No Q&A messages yet',
                                message:
                                    'Start the thread below to clarify demo topics or schedule.',
                                icon: Icons.mark_chat_unread_outlined,
                              )
                              : ListView.separated(
                                itemCount: model.messages.length,
                                separatorBuilder:
                                    (_, _) => const SizedBox(height: 8),
                                itemBuilder: (context, index) {
                                  final msg = model.messages[index];
                                  return Card(
                                    color:
                                        msg.isCandidate
                                            ? scheme.surfaceContainerLow
                                            : scheme.secondaryContainer,
                                    child: Padding(
                                      padding: const EdgeInsets.all(12),
                                      child: Column(
                                        crossAxisAlignment:
                                            CrossAxisAlignment.start,
                                        children: [
                                          Row(
                                            mainAxisAlignment:
                                                MainAxisAlignment.spaceBetween,
                                            children: [
                                              Text(
                                                msg.senderName,
                                                style: theme
                                                    .textTheme
                                                    .labelLarge
                                                    ?.copyWith(
                                                      fontWeight:
                                                          FontWeight.w700,
                                                    ),
                                              ),
                                              AppStatusBadge(
                                                label:
                                                    msg.isCandidate
                                                        ? 'Candidate'
                                                        : 'School Panel',
                                              ),
                                            ],
                                          ),
                                          const SizedBox(height: 6),
                                          Text(msg.message),
                                        ],
                                      ),
                                    ),
                                  );
                                },
                              ),
                    ),
                    const SizedBox(height: 12),
                    Row(
                      children: [
                        Expanded(
                          child: TextField(
                            key: const ValueKey<String>(
                              'vacancy_qa_message_input',
                            ),
                            controller: _messageCtrl,
                            textInputAction: TextInputAction.send,
                            onSubmitted: (_) async {
                              if (model.submitting) return;
                              final text = _messageCtrl.text.trim();
                              if (text.isEmpty) return;
                              final ok = await model.sendVacancyMessage(text);
                              if (ok) {
                                _messageCtrl.clear();
                              }
                            },
                            decoration: const InputDecoration(
                              labelText: 'Hiring message',
                              hintText:
                                  'Ask a question or confirm demo lesson details...',
                              border: OutlineInputBorder(),
                            ),
                          ),
                        ),
                        const SizedBox(width: 8),
                        AppButton(
                          key: const ValueKey<String>(
                            'send_vacancy_message_btn',
                          ),
                          label: 'Send',
                          icon: Icons.send_outlined,
                          onPressed:
                              model.submitting
                                  ? null
                                  : () async {
                                    final text = _messageCtrl.text.trim();
                                    if (text.isEmpty) return;
                                    final ok = await model.sendVacancyMessage(
                                      text,
                                    );
                                    if (ok) {
                                      _messageCtrl.clear();
                                    }
                                  },
                        ),
                      ],
                    ),
                  ],
                ),
              ),
    );
  }

  // ===========================================================================
  // 5-TAB CANDIDATE RESUME & APPLICATION PORTAL
  // ===========================================================================

  Widget _buildCandidateBioTab(BuildContext context, VacanciesViewModel model) {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 760),
          child: Card(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  const AppSectionHeader(
                    title: 'Candidate Bio & Qualifications',
                    subtitle:
                        'Shared across 1-click applications to Aya schools and tutor postings.',
                  ),
                  const SizedBox(height: 16),
                  AppTextField(
                    label: 'Highest Qualification',
                    controller: _qualCtrl,
                    hintText: 'e.g. M.Sc. Mathematics, B.Ed.',
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Years of Experience',
                    controller: _expCtrl,
                    keyboardType: TextInputType.number,
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Most Recent School / Role',
                    controller: _lastJobCtrl,
                    hintText:
                        'e.g. Senior Mathematics Teacher at Horizon School',
                  ),
                  const SizedBox(height: 12),
                  Text(
                    'Preferred Role Type',
                    style: Theme.of(context).textTheme.labelLarge,
                  ),
                  const SizedBox(height: 6),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      for (final r in VacancyRoleType.values)
                        ChoiceChip(
                          label: Text(r.label),
                          selected: _preferredRole == r,
                          onSelected: (_) => setState(() => _preferredRole = r),
                        ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Expected Compensation Range',
                    controller: _salaryCtrl,
                    hintText: 'e.g. INR 45,000 - 55,000 / month',
                  ),
                  const SizedBox(height: 12),
                  AppTextField(
                    label: 'Educator Bio & Teaching Philosophy',
                    controller: _bioCtrl,
                    maxLines: 3,
                  ),
                  const SizedBox(height: 16),
                  AppButton(
                    key: const ValueKey<String>('save_candidate_profile_btn'),
                    label: 'Save Candidate Profile',
                    icon: Icons.save_outlined,
                    isBusy: model.submitting,
                    onPressed: () async {
                      final saved = await model.saveCandidateProfile(
                        bio: _bioCtrl.text,
                        highestQualification: _qualCtrl.text,
                        experienceYears:
                            int.tryParse(_expCtrl.text.trim()) ?? 0,
                        lastJob: _lastJobCtrl.text,
                        preferredRoleType: _preferredRole,
                        expectedSalaryRange: _salaryCtrl.text,
                      );
                      if (saved != null && context.mounted) {
                        ScaffoldMessenger.of(context).showSnackBar(
                          const SnackBar(
                            content: Text('Candidate profile saved.'),
                          ),
                        );
                      }
                    },
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildCandidateResumeVaultTab(
    BuildContext context,
    VacanciesViewModel model,
  ) {
    final profile = model.candidateProfile;
    final uid = profile?.userId ?? model.session?.user.userId ?? 1;
    final linkedDocId = profile?.resumeDocumentId;
    final theme = Theme.of(context);

    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 820),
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
                          Text(
                            linkedDocId != null
                                ? 'Official Linked Resume: Document #$linkedDocId'
                                : 'No Official Resume Linked Yet',
                            style: theme.textTheme.titleMedium?.copyWith(
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          AppStatusBadge(
                            label: linkedDocId != null ? 'Linked' : 'Unlinked',
                            tone:
                                linkedDocId != null
                                    ? AppStatusTone.primary
                                    : AppStatusTone.warning,
                          ),
                        ],
                      ),
                      const SizedBox(height: 12),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          AppButton(
                            key: const ValueKey<String>(
                              'upload_link_resume_btn',
                            ),
                            label: 'Upload & Link Resume PDF',
                            icon: Icons.upload_file_outlined,
                            onPressed:
                                () => unawaited(
                                  _uploadAndLinkCandidateResume(
                                    context,
                                    model,
                                    uid,
                                  ),
                                ),
                          ),
                          if (linkedDocId != null)
                            OutlinedButton.icon(
                              key: const ValueKey<String>(
                                'preview_my_linked_resume_btn',
                              ),
                              onPressed:
                                  () => unawaited(
                                    _previewResumeById(context, linkedDocId),
                                  ),
                              icon: const Icon(Icons.visibility_outlined),
                              label: const Text('Preview Resume'),
                            ),
                        ],
                      ),
                      if (model.applicationVaultDocs.isNotEmpty) ...[
                        const SizedBox(height: 12),
                        Wrap(
                          spacing: 8,
                          runSpacing: 8,
                          children: [
                            for (final doc in model.applicationVaultDocs)
                              ChoiceChip(
                                label: Text(
                                  'Use ${doc.title} (#${doc.documentId})',
                                ),
                                selected: linkedDocId == doc.documentId,
                                onSelected: (_) {
                                  unawaited(
                                    model.saveCandidateProfile(
                                      resumeDocumentId: doc.documentId,
                                      includeResumeDocumentId: true,
                                    ),
                                  );
                                },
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
                entityId: uid,
                entityLabel: profile?.name ?? 'Candidate Resume Vault',
                diagnostics: widget.diagnostics,
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildCandidateSubjectsTab(
    BuildContext context,
    VacanciesViewModel model,
  ) {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 760),
          child: Card(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  const AppSectionHeader(
                    title: 'Teaching Subject Expertise',
                    subtitle:
                        'Select all curriculum subjects you are qualified to teach or tutor.',
                  ),
                  const SizedBox(height: 16),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      for (final entry in model.availableSubjects.entries)
                        FilterChip(
                          key: ValueKey<String>(
                            'candidate_subject_chip_${entry.key}',
                          ),
                          label: Text(entry.value),
                          selected: model.draftSubjectIds.contains(entry.key),
                          onSelected:
                              (sel) => model.toggleDraftSubject(entry.key, sel),
                        ),
                    ],
                  ),
                  const SizedBox(height: 20),
                  AppButton(
                    key: const ValueKey<String>('save_candidate_subjects_btn'),
                    label: 'Save Teaching Subjects',
                    icon: Icons.check_circle_outline,
                    isBusy: model.submitting,
                    onPressed: () async {
                      final saved = await model.saveCandidateProfile(
                        subjectIds: model.draftSubjectIds.toList(),
                      );
                      if (saved != null && context.mounted) {
                        ScaffoldMessenger.of(context).showSnackBar(
                          const SnackBar(
                            content: Text('Teaching subjects updated.'),
                          ),
                        );
                      }
                    },
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildCandidateAppliedPostsTab(
    BuildContext context,
    VacanciesViewModel model,
  ) {
    final posts =
        model.candidateProfile?.appliedPosts ?? const <CandidateAppliedPost>[];
    final theme = Theme.of(context);

    if (posts.isEmpty) {
      return AppEmptyState(
        title: 'No submitted applications yet',
        message:
            'Browse Open Vacancies and tap Apply Now to submit your profile.',
        icon: Icons.outbox_outlined,
        action: AppButton(
          label: 'Browse Open Vacancies',
          onPressed: () {
            model.setWorkspaceMode(VacancyWorkspaceMode.schoolHiring);
            model.setSchoolTab(SchoolVacancyTab.openVacancies);
          },
        ),
      );
    }

    return ListView.separated(
      padding: const EdgeInsets.all(16),
      itemCount: posts.length,
      separatorBuilder: (_, _) => const SizedBox(height: 8),
      itemBuilder: (context, index) {
        final app = posts[index];
        return Card(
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
                    Text(
                      app.vacancyTitle,
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    AppStatusBadge(
                      label: app.status.label,
                      tone: app.status.statusTone,
                    ),
                  ],
                ),
                const SizedBox(height: 4),
                Text('${app.schoolTitle} • ${app.roleType.label}'),
                if (app.interviewDate != null) ...[
                  const SizedBox(height: 6),
                  AppStatusBadge(
                    label: 'Interview: ${app.interviewDate}',
                    tone: AppStatusTone.warning,
                    icon: Icons.event_outlined,
                  ),
                ],
                if (app.coverNote.isNotEmpty) ...[
                  const SizedBox(height: 8),
                  Text(app.coverNote, style: theme.textTheme.bodySmall),
                ],
              ],
            ),
          ),
        );
      },
    );
  }

  Widget _buildCandidateReviewsTab(
    BuildContext context,
    VacanciesViewModel model,
  ) {
    final list =
        model.candidateProfile?.reviews ?? const <HiringReviewRecord>[];
    if (list.isEmpty) {
      return const AppEmptyState(
        title: 'No candidate evaluations yet',
        message:
            'Feedback from school demo lessons and tutor engagements appears here.',
        icon: Icons.star_outline_rounded,
      );
    }
    return ListView.separated(
      padding: const EdgeInsets.all(16),
      itemCount: list.length,
      separatorBuilder: (_, _) => const SizedBox(height: 8),
      itemBuilder: (context, index) {
        final rev = list[index];
        return Card(
          child: ListTile(
            leading: const Icon(Icons.workspace_premium_outlined),
            title: Text(rev.title),
            subtitle: Text(rev.description),
            trailing: AppStatusBadge(
              label: '${rev.rating}/5',
              tone: AppStatusTone.primary,
            ),
          ),
        );
      },
    );
  }

  // ===========================================================================
  // SHEETS & INLINE DMS PREVIEW HELPERS
  // ===========================================================================

  Future<void> _previewResumeById(BuildContext context, int documentId) async {
    try {
      final doc = await _dmsApi.getDocument(documentId);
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
        SnackBar(
          content: Text('Could not preview resume document #$documentId.'),
        ),
      );
    }
  }

  Future<void> _uploadAndLinkCandidateResume(
    BuildContext context,
    VacanciesViewModel model,
    int userId,
  ) async {
    final picked = await _filePicker.pickDocument(
      allowedExtensions: const ['pdf', 'png', 'jpg', 'txt'],
    );
    if (picked == null) return;
    try {
      final uploaded = await _dmsApi.uploadDocument(
        title: 'Candidate Resume - ${model.session?.user.name ?? "Applicant"}',
        category: 'resume',
        visibilityScope: DmsVisibilityScope.hrConfidential,
        entityType: 'application',
        entityId: userId,
        filename: picked.filename,
        bytes: picked.bytes,
      );
      await model.refreshApplicationVaultDocs();
      await model.saveCandidateProfile(
        resumeDocumentId: uploaded.documentId,
        includeResumeDocumentId: true,
      );
      if (!context.mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            'Uploaded & linked resume (${uploaded.title} #${uploaded.documentId}).',
          ),
        ),
      );
    } catch (_) {
      if (!context.mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Could not upload resume to DMS vault.')),
      );
    }
  }

  Future<void> _openVacancyFormSheet(
    BuildContext context,
    VacanciesViewModel model, {
    VacancyRecord? existing,
  }) async {
    final titleCtrl = TextEditingController(text: existing?.title ?? '');
    final descCtrl = TextEditingController(text: existing?.description ?? '');
    final expCtrl = TextEditingController(
      text: '${existing?.experienceYears ?? 2}',
    );
    final salaryCtrl = TextEditingController(text: existing?.salaryRange ?? '');
    final formKey = GlobalKey<FormState>();
    var roleType = existing?.roleType ?? VacancyRoleType.teacher;
    var empType = existing?.employmentType ?? 'full_time';
    var subjectId = existing?.subjectId ?? 1;
    var isOpen = existing?.isOpen ?? true;

    final saved = await AppAdaptiveSheet.show<VacancyRecord?>(
      context: context,
      title: existing == null ? 'Post School Vacancy' : 'Edit Vacancy',
      subtitle: 'Publish open Teacher, Visiting Tutor, or Back-Office roles',
      maxDialogWidth: 620,
      builder: (sheetCtx) {
        return _VacancyControllersScope(
          controllers: [titleCtrl, descCtrl, expCtrl, salaryCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Vacancy Title',
                      controller: titleCtrl,
                      hintText: 'e.g. Grade 6 Science & Robotics Teacher',
                      validator:
                          (v) =>
                              (v == null || v.trim().isEmpty)
                                  ? 'Vacancy title is required'
                                  : null,
                    ),
                    const SizedBox(height: 10),
                    Wrap(
                      spacing: 8,
                      runSpacing: 6,
                      children: [
                        for (final r in VacancyRoleType.values)
                          ChoiceChip(
                            label: Text(r.label),
                            selected: roleType == r,
                            onSelected: (_) {
                              setSheetState(() {
                                roleType = r;
                                if (r == VacancyRoleType.tutor) {
                                  empType = 'visiting_tutor';
                                }
                              });
                            },
                          ),
                      ],
                    ),
                    if (roleType != VacancyRoleType.staff) ...[
                      const SizedBox(height: 10),
                      Wrap(
                        spacing: 8,
                        runSpacing: 6,
                        children: [
                          for (final entry in model.availableSubjects.entries)
                            ChoiceChip(
                              label: Text(entry.value),
                              selected: subjectId == entry.key,
                              onSelected:
                                  (_) => setSheetState(
                                    () => subjectId = entry.key,
                                  ),
                            ),
                        ],
                      ),
                    ],
                    const SizedBox(height: 10),
                    Row(
                      children: [
                        Expanded(
                          child: AppTextField(
                            label: 'Required Experience (Years)',
                            controller: expCtrl,
                            keyboardType: TextInputType.number,
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: AppTextField(
                            label: 'Compensation / Salary Range',
                            controller: salaryCtrl,
                            hintText: 'INR 45,000 - 55,000',
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 10),
                    AppTextField(
                      label: 'Role Description',
                      controller: descCtrl,
                      maxLines: 2,
                    ),
                    SwitchListTile(
                      contentPadding: EdgeInsets.zero,
                      title: const Text('Open for Applications'),
                      value: isOpen,
                      onChanged: (val) => setSheetState(() => isOpen = val),
                    ),
                    const SizedBox(height: 8),
                    AppButton(
                      key: const ValueKey<String>('submit_vacancy_form_btn'),
                      label:
                          existing == null ? 'Publish Vacancy' : 'Save Changes',
                      icon: Icons.publish_outlined,
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final res = await model.createOrUpdateVacancy(
                          editingVacancyId: existing?.vacancyId,
                          title: titleCtrl.text,
                          description: descCtrl.text,
                          roleType: roleType,
                          employmentType: empType,
                          subjectId:
                              roleType == VacancyRoleType.staff
                                  ? null
                                  : subjectId,
                          experienceYears:
                              int.tryParse(expCtrl.text.trim()) ?? 0,
                          salaryRange: salaryCtrl.text,
                          isOpen: isOpen,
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

    if (saved != null && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Saved vacancy "${saved.title}".')),
      );
    }
  }

  Future<void> _openApplySheet(
    BuildContext context,
    VacanciesViewModel model,
    VacancyRecord vacancy,
  ) async {
    final coverCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    var selectedDocId =
        model.candidateProfile?.resumeDocumentId ??
        model.applicationVaultDocs.firstOrNull?.documentId;

    final applied = await AppAdaptiveSheet.show<VacancyReplyRecord?>(
      context: context,
      title: 'Apply • ${vacancy.title}',
      subtitle:
          'Submit your cover note and linked ${AyaLabels.dmsLabel('DMS 2.0')} resume',
      maxDialogWidth: 560,
      builder: (sheetCtx) {
        return _VacancyControllersScope(
          controllers: [coverCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    AppTextField(
                      label: 'Cover Note',
                      controller: coverCtrl,
                      maxLines: 3,
                      hintText:
                          'Highlight classroom outcomes, subject expertise, and availability...',
                      validator:
                          (v) =>
                              (v == null || v.trim().isEmpty)
                                  ? 'Cover note is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    Text(
                      'Attach DMS Resume',
                      style: Theme.of(ctx).textTheme.labelLarge,
                    ),
                    const SizedBox(height: 6),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        if (model.candidateProfile?.resumeDocumentId != null)
                          ChoiceChip(
                            label: Text(
                              'Profile Resume (#${model.candidateProfile!.resumeDocumentId})',
                            ),
                            selected:
                                selectedDocId ==
                                model.candidateProfile!.resumeDocumentId,
                            onSelected:
                                (_) => setSheetState(
                                  () =>
                                      selectedDocId =
                                          model
                                              .candidateProfile!
                                              .resumeDocumentId,
                                ),
                          ),
                        for (final doc in model.applicationVaultDocs)
                          if (doc.documentId !=
                              model.candidateProfile?.resumeDocumentId)
                            ChoiceChip(
                              label: Text('${doc.title} (#${doc.documentId})'),
                              selected: selectedDocId == doc.documentId,
                              onSelected:
                                  (_) => setSheetState(
                                    () => selectedDocId = doc.documentId,
                                  ),
                            ),
                      ],
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      key: const ValueKey<String>('submit_vacancy_apply_btn'),
                      label: 'Submit Application',
                      icon: Icons.send_outlined,
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final res = await model.applyToVacancy(
                          vacancy.vacancyId,
                          coverNote: coverCtrl.text,
                          resumeDocumentId: selectedDocId,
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

    if (applied != null && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Application sent for "${vacancy.title}".')),
      );
    }
  }

  Future<void> _openInterviewScheduleSheet(
    BuildContext context,
    VacanciesViewModel model,
    VacancyReplyRecord reply,
  ) async {
    final dateCtrl = TextEditingController(
      text: reply.interviewDate ?? '2026-12-28',
    );
    final timeCtrl = TextEditingController(
      text: reply.interviewTime ?? '11:00:00',
    );
    final notesCtrl = TextEditingController(text: reply.interviewNotes ?? '');

    await AppAdaptiveSheet.show<bool>(
      context: context,
      title: 'Schedule Interview • ${reply.candidateName}',
      builder: (sheetCtx) {
        return _VacancyControllersScope(
          controllers: [dateCtrl, timeCtrl, notesCtrl],
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              AppTextField(
                label: 'Interview Date (YYYY-MM-DD)',
                controller: dateCtrl,
              ),
              const SizedBox(height: 12),
              AppTextField(
                label: 'Interview Time (HH:MM:SS)',
                controller: timeCtrl,
              ),
              const SizedBox(height: 12),
              AppTextField(
                label: 'Demo Topic & Panel Notes',
                controller: notesCtrl,
                maxLines: 2,
              ),
              const SizedBox(height: 16),
              AppButton(
                key: const ValueKey<String>('confirm_interview_schedule_btn'),
                label: 'Confirm Interview Slot',
                icon: Icons.event_available_outlined,
                expand: true,
                onPressed: () async {
                  final updated = await model.advanceReplyStage(
                    reply.vacancyReplyId,
                    status: VacancyReplyStatus.interview,
                    interviewDate: dateCtrl.text.trim(),
                    interviewTime: timeCtrl.text.trim(),
                    interviewNotes: notesCtrl.text.trim(),
                  );
                  if (updated != null && sheetCtx.mounted) {
                    Navigator.of(sheetCtx).pop(true);
                  }
                },
              ),
            ],
          ),
        );
      },
    );
  }

  Future<void> _openWriteReviewSheet(
    BuildContext context,
    VacanciesViewModel model,
  ) async {
    final titleCtrl = TextEditingController();
    final descCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    var rating = 5;
    var candidateUserId = model.allReplies.firstOrNull?.candidateUserId ?? 130;
    var vacancyId = model.allVacancies.firstOrNull?.vacancyId;

    final created = await AppAdaptiveSheet.show<HiringReviewRecord?>(
      context: context,
      title: 'Write Candidate / Demo Lesson Review',
      maxDialogWidth: 560,
      builder: (sheetCtx) {
        return _VacancyControllersScope(
          controllers: [titleCtrl, descCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    if (model.allReplies.isNotEmpty) ...[
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          for (final rep in model.allReplies)
                            ChoiceChip(
                              label: Text(rep.candidateName),
                              selected: candidateUserId == rep.candidateUserId,
                              onSelected: (_) {
                                setSheetState(() {
                                  candidateUserId = rep.candidateUserId;
                                  vacancyId = rep.vacancyId;
                                });
                              },
                            ),
                        ],
                      ),
                      const SizedBox(height: 12),
                    ],
                    AppSmileRatingBar(
                      selectedRating: rating,
                      onRatingChanged:
                          (val) => setSheetState(() => rating = val),
                      semanticLabel: 'Candidate demo lesson rating',
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Review Headline',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              (v == null || v.trim().isEmpty)
                                  ? 'Headline is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Evaluation Notes',
                      controller: descCtrl,
                      maxLines: 3,
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      key: const ValueKey<String>('submit_hiring_review_btn'),
                      label: 'Publish Evaluation',
                      icon: Icons.check_circle_outline,
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final res = await model.submitReview(
                          candidateUserId: candidateUserId,
                          vacancyId: vacancyId,
                          rating: rating,
                          title: titleCtrl.text,
                          description: descCtrl.text,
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
        const SnackBar(content: Text('Candidate evaluation published.')),
      );
    }
  }
}

class _VacancyListCard extends StatelessWidget {
  const _VacancyListCard({
    required this.vacancy,
    required this.selected,
    required this.onTap,
    super.key,
  });

  final VacancyRecord vacancy;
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
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Expanded(
                    child: Text(
                      vacancy.title,
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                  ),
                  const SizedBox(width: 8),
                  AppStatusBadge(
                    label: vacancy.roleType.label,
                    tone: AppStatusTone.primary,
                  ),
                ],
              ),
              const SizedBox(height: 6),
              Text(
                [
                  vacancy.employmentLabel,
                  if (vacancy.subjectTitle.isNotEmpty) vacancy.subjectTitle,
                  '${vacancy.experienceYears}+ yrs',
                ].join(' • '),
                style: theme.textTheme.bodySmall?.copyWith(
                  color: scheme.onSurfaceVariant,
                ),
              ),
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                runSpacing: 4,
                children: [
                  if (vacancy.salaryRange != null &&
                      vacancy.salaryRange!.isNotEmpty)
                    FittedBox(
                      fit: BoxFit.scaleDown,
                      alignment: Alignment.centerLeft,
                      child: AppStatusBadge(label: vacancy.salaryRange!),
                    ),
                  AppStatusBadge(
                    label:
                        '${vacancy.numberOfApplicants} ${vacancy.numberOfApplicants == 1 ? 'applicant' : 'applicants'}',
                  ),
                  if (!vacancy.isOpen)
                    const AppStatusBadge(
                      label: 'Closed',
                      tone: AppStatusTone.warning,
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

class _ReplyMasterTile extends StatelessWidget {
  const _ReplyMasterTile({
    required this.reply,
    required this.selected,
    required this.onTap,
    super.key,
  });

  final VacancyReplyRecord reply;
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
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                children: [
                  Expanded(
                    child: Text(
                      reply.candidateName,
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                  ),
                  AppStatusBadge(
                    label: reply.status.label,
                    tone: reply.status.statusTone,
                  ),
                ],
              ),
              const SizedBox(height: 4),
              Text(
                reply.vacancyTitle,
                style: theme.textTheme.bodySmall?.copyWith(
                  color: scheme.onSurfaceVariant,
                ),
              ),
              if (reply.interviewDate != null) ...[
                const SizedBox(height: 6),
                Text(
                  'Interview: ${reply.interviewDate}',
                  style: theme.textTheme.labelMedium?.copyWith(
                    color: scheme.primary,
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }
}

class _VacancyControllersScope extends StatefulWidget {
  const _VacancyControllersScope({
    required this.controllers,
    required this.child,
  });

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_VacancyControllersScope> createState() =>
      _VacancyControllersScopeState();
}

class _VacancyControllersScopeState extends State<_VacancyControllersScope> {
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
