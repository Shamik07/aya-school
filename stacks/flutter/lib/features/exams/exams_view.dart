import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/dms/mock_dms_api.dart';
import '../../core/exams_eval/exam_eval_api.dart';
import '../../core/exams_eval/exam_eval_models.dart';
import '../../core/exams_eval/mock_exam_eval_api.dart';
import '../../core/ops/ops_api.dart';
import '../dms/dms_inline_preview.dart';
import '../dms/entity_document_vault.dart';
import 'exams_sheets_and_grader.dart';
import 'exams_view_model.dart';

class ExamsView extends StatefulWidget {
  const ExamsView({
    required this.authApi,
    required this.opsApi,
    this.examEvalApi,
    this.dmsApi,
    this.filePicker,
    this.fileDownloader,
    this.diagnostics = const NoopDiagnostics(),
    this.embedded = false,
    super.key,
  });

  final AuthApi authApi;
  final OpsApi opsApi;
  final ExamEvalApi? examEvalApi;
  final DmsApi? dmsApi;
  final FilePickerAdapter? filePicker;
  final FileDownloadAdapter? fileDownloader;
  final Diagnostics diagnostics;
  final bool embedded;

  @override
  State<ExamsView> createState() => _ExamsViewState();
}

class _ExamsViewState extends State<ExamsView> {
  late final DmsApi _dmsApi =
      widget.dmsApi ?? MockDmsApi(authApi: widget.authApi);
  late final ExamEvalApi _examEvalApi = _resolveExamEvalApi();
  late final FilePickerAdapter _filePicker =
      widget.filePicker ?? MemoryFilePickerAdapter();
  late final FileDownloadAdapter _fileDownloader =
      widget.fileDownloader ?? MemoryFileDownloadAdapter();

  ExamEvalApi _resolveExamEvalApi() {
    final provided = widget.examEvalApi;
    if (provided != null) {
      if (provided is MockExamEvalApi) {
        provided.bindDmsIfUnset(_dmsApi);
      }
      return provided;
    }
    return MockExamEvalApi(authApi: widget.authApi, dmsApi: _dmsApi);
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<ExamsViewModel>.reactive(
      viewModelBuilder:
          () => ExamsViewModel(
            widget.authApi,
            widget.opsApi,
            _examEvalApi,
            _dmsApi,
            widget.diagnostics,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        final scaffoldBody = LayoutBuilder(
          builder: (context, constraints) {
            final isWide =
                constraints.maxWidth >= AyaBreakpoints.splitDetailMin;
            final isSplit =
                constraints.maxWidth >= AppMasterDetailScaffold.splitBreakpoint;

            final content = Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                _buildTopHeader(context, model, isWide: isWide),
                _buildFiveTabStrip(context, model),
                Expanded(
                  child: _buildActiveWorkspace(
                    context,
                    model,
                    isSplit: isSplit,
                  ),
                ),
              ],
            );

            if (!constraints.maxHeight.isFinite) {
              return SizedBox(height: 820, child: content);
            }
            return content;
          },
        );

        if (widget.embedded) {
          return scaffoldBody;
        }

        return Scaffold(
          appBar: AppBar(
            title: const Text('Exams & Coach'),
            actions: [
              IconButton(
                tooltip: 'Refresh assessments',
                onPressed: model.isBusy ? null : () => unawaited(model.load()),
                icon: const Icon(Icons.refresh),
              ),
            ],
          ),
          body: SafeArea(child: scaffoldBody),
        );
      },
    );
  }

  Widget _buildTopHeader(
    BuildContext context,
    ExamsViewModel model, {
    required bool isWide,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    final actions = <Widget>[
      OutlinedButton.icon(
        onPressed: () {
          unawaited(Navigator.of(context).pushNamed(AppRoutes.evaluations));
        },
        icon: const Icon(Icons.donut_large_outlined, size: 18),
        label: const Text('360° Evaluations'),
      ),
      if (model.activeTab == ExamsHubTab.exams && model.canCreatePracticeExam)
        AppButton(
          label: 'New Exam',
          icon: Icons.add_task_outlined,
          onPressed:
              model.isBusy
                  ? null
                  : () async {
                    final saved = await showThreeTierExamComposerSheet(
                      context: context,
                      model: model,
                    );
                    if (saved == true && context.mounted) {
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(content: Text('Assessment saved.')),
                      );
                    }
                  },
        ),
      if (model.activeTab == ExamsHubTab.questionBank &&
          model.canManageAcademic)
        AppButton(
          label: 'New Question',
          icon: Icons.quiz_outlined,
          onPressed:
              model.isBusy
                  ? null
                  : () async {
                    final saved = await showQuestionBankComposerSheet(
                      context: context,
                      model: model,
                    );
                    if (saved == true && context.mounted) {
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(
                          content: Text('Question added to Question Bank.'),
                        ),
                      );
                    }
                  },
        ),
      if (model.activeTab == ExamsHubTab.papers && model.canManageAcademic)
        AppButton(
          label: 'Build Paper',
          icon: Icons.description_outlined,
          onPressed:
              model.isBusy
                  ? null
                  : () async {
                    final created = await showMultiSectionPaperBuilderSheet(
                      context: context,
                      model: model,
                    );
                    if (created != null && context.mounted) {
                      ScaffoldMessenger.of(context).showSnackBar(
                        SnackBar(
                          content: Text(
                            'Created "${created.title}" (${created.totalMarks} Marks).',
                          ),
                        ),
                      );
                    }
                  },
        ),
      if (model.activeTab == ExamsHubTab.grader &&
          model.canSubmitAnswerSheet &&
          model.activeGradingExamId != null)
        AppButton(
          label: 'Submit Answer Sheet',
          icon: Icons.upload_file_outlined,
          onPressed:
              model.isBusy
                  ? null
                  : () =>
                      unawaited(_openStudentSubmissionSheet(context, model)),
        ),
      if (model.activeTab == ExamsHubTab.goals && model.canManageGoals)
        AppButton(
          label: 'Set Goal',
          icon: Icons.flag_outlined,
          onPressed:
              model.isBusy
                  ? null
                  : () async {
                    final saved = await showExamCoachGoalSheet(
                      context: context,
                      model: model,
                    );
                    if (saved == true && context.mounted) {
                      ScaffoldMessenger.of(context).showSnackBar(
                        const SnackBar(content: Text('Exam Coach goal saved.')),
                      );
                    }
                  },
        ),
    ];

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
                          Semantics(
                            header: true,
                            child: Text(
                              'Assessment & Grading Studio',
                              style: theme.textTheme.titleLarge?.copyWith(
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                          ),
                          const SizedBox(height: 2),
                          Text(
                            'Exams, question bank, printable papers, red-pen grading, and study goals',
                            style: theme.textTheme.bodySmall?.copyWith(
                              color: scheme.onSurfaceVariant,
                            ),
                          ),
                        ],
                      ),
                    ),
                    const SizedBox(width: 16),
                    Wrap(spacing: 8, runSpacing: 8, children: actions),
                  ],
                )
                : Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Semantics(
                      header: true,
                      child: Text(
                        'Assessment & Grading Studio',
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                    ),
                    const SizedBox(height: 8),
                    Wrap(spacing: 8, runSpacing: 8, children: actions),
                  ],
                ),
      ),
    );
  }

  Widget _buildFiveTabStrip(BuildContext context, ExamsViewModel model) {
    final visibleTabs = <ExamsHubTab>[
      ExamsHubTab.exams,
      if (model.canAccessQuestionBank) ExamsHubTab.questionBank,
      ExamsHubTab.papers,
      ExamsHubTab.grader,
      ExamsHubTab.goals,
    ];
    final effectiveTab =
        visibleTabs.contains(model.activeTab)
            ? model.activeTab
            : ExamsHubTab.exams;

    return AyaUnderlineTabs(
      selectedKey: effectiveTab.name,
      onSelected: (key) {
        final next = visibleTabs.where((t) => t.name == key).firstOrNull;
        if (next != null) unawaited(model.setTab(next));
      },
      tabs: [
        for (final tab in visibleTabs)
          AyaUnderlineTab(key: tab.name, label: tab.label),
      ],
    );
  }

  Widget _buildActiveWorkspace(
    BuildContext context,
    ExamsViewModel model, {
    required bool isSplit,
  }) {
    if (model.errorMessage != null) {
      return Padding(
        padding: const EdgeInsets.all(24),
        child: Semantics(
          container: true,
          liveRegion: true,
          child: AppErrorState(
            title: 'Exams unavailable',
            message: model.errorMessage!,
            onRetry: model.load,
          ),
        ),
      );
    }

    if (model.isBusy && !model.hasLoaded) {
      return const Padding(
        padding: EdgeInsets.all(24),
        child: AppSkeletonList(label: 'Loading assessment workspace'),
      );
    }

    return switch (model.activeTab) {
      ExamsHubTab.exams => _buildThreeTierExamsTab(
        context,
        model,
        isSplit: isSplit,
      ),
      ExamsHubTab.questionBank => _buildQuestionBankTab(
        context,
        model,
        isSplit: isSplit,
      ),
      ExamsHubTab.papers => _buildQuestionPapersTab(
        context,
        model,
        isSplit: isSplit,
      ),
      ExamsHubTab.grader => _buildRedPenGraderTab(
        context,
        model,
        isSplit: isSplit,
      ),
      ExamsHubTab.goals => _buildExamCoachTab(context, model, isSplit: isSplit),
    };
  }

  // ---------------------------------------------------------------------------
  // Tab 1: 3-Tier Exams (`Unit`, `Term / Main`, `Practice`) + Document Vault
  // ---------------------------------------------------------------------------

  Widget _buildThreeTierExamsTab(
    BuildContext context,
    ExamsViewModel model, {
    required bool isSplit,
  }) {
    final exams = model.visibleExams;
    final selected = model.selectedExam;
    final showSelection = selected != null && (isSplit || model.examDetailOpen);

    final master = Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 12, 16, 8),
          child: Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              FilterChip(
                label: const Text('All Tiers'),
                selected: model.selectedTier == null,
                onSelected: (_) => unawaited(model.setTierFilter(null)),
              ),
              for (final tier in ExamTier.values)
                FilterChip(
                  label: Text(tier.shortLabel),
                  selected: model.selectedTier == tier,
                  onSelected: (_) => unawaited(model.setTierFilter(tier)),
                ),
            ],
          ),
        ),
        const Divider(height: 1),
        Expanded(
          child:
              exams.isEmpty
                  ? const SingleChildScrollView(
                    padding: EdgeInsets.all(24),
                    child: AppEmptyState(
                      title: 'No assessments in this tier',
                      message:
                          'Switch tier filters or schedule a Unit, Term, or Practice assessment.',
                      icon: Icons.quiz_outlined,
                    ),
                  )
                  : ListView.separated(
                    padding: const EdgeInsets.all(16),
                    itemCount: exams.length,
                    separatorBuilder: (_, _) => const SizedBox(height: 8),
                    itemBuilder: (context, index) {
                      final item = exams[index];
                      final isSelected =
                          isSplit &&
                          selected?.selectionKey == item.selectionKey;
                      final scheme = Theme.of(context).colorScheme;
                      final surfaces = AppTheme.surfaceOf(context);
                      return Card(
                        color: isSelected ? scheme.secondaryContainer : null,
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(12),
                          side: BorderSide(
                            color:
                                isSelected
                                    ? scheme.primary
                                    : surfaces.cardBorder,
                            width: isSelected ? 1.5 : 1,
                          ),
                        ),
                        child: ListTile(
                          selected: isSelected,
                          title: Text(
                            item.title,
                            style: const TextStyle(fontWeight: FontWeight.w600),
                          ),
                          subtitle: Text(
                            [
                              item.tier.shortLabel,
                              if (item.subjectTitle.isNotEmpty)
                                item.subjectTitle,
                              if (item.divName.isNotEmpty) item.divName,
                              'Max ${item.maxScore}',
                            ].join(' • '),
                          ),
                          trailing: AppStatusBadge(
                            label:
                                item.resultsUploaded
                                    ? 'Results Ready'
                                    : (item.isConductedOrLive
                                        ? 'Active'
                                        : 'Scheduled'),
                            tone:
                                item.resultsUploaded
                                    ? AppStatusTone.positive
                                    : AppStatusTone.neutral,
                          ),
                          onTap: () => unawaited(model.selectExam(item)),
                        ),
                      );
                    },
                  ),
        ),
      ],
    );

    return AppMasterDetailScaffold(
      master: master,
      hasSelection: showSelection,
      onClearSelection: model.closeExamDetail,
      detailTitle: selected?.title ?? 'Assessment Detail',
      emptyDetailTitle: 'Select an assessment',
      emptyDetailMessage:
          'Inspect scorecards, rankings, and attached Exam Papers Vault documents.',
      detail:
          selected == null
              ? null
              : _buildExamDetailPane(context, model, selected),
    );
  }

  Widget _buildExamDetailPane(
    BuildContext context,
    ExamsViewModel model,
    UnifiedExamSummary exam,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final resultsBundle =
        exam.tier == ExamTier.unit &&
                model.selectedExamResults?.examId == exam.id
            ? model.selectedExamResults
            : null;
    final gaugePercent =
        resultsBundle != null && resultsBundle.results.isNotEmpty
            ? resultsBundle.classAveragePercentage
            : (exam.maxScore > 0
                ? ((exam.passingScore / exam.maxScore) * 100.0).clamp(
                  0.0,
                  100.0,
                )
                : 0.0);

    return SingleChildScrollView(
      padding: const EdgeInsets.all(20),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Card(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Wrap(
                    alignment: WrapAlignment.spaceBetween,
                    crossAxisAlignment: WrapCrossAlignment.center,
                    spacing: 12,
                    runSpacing: 8,
                    children: [
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          AppStatusBadge(
                            label: exam.tier.label,
                            tone: AppStatusTone.primary,
                          ),
                          AppStatusBadge(
                            label:
                                'Passing ${exam.passingScore}/${exam.maxScore}',
                          ),
                        ],
                      ),
                      if (model.canManageAcademic)
                        Wrap(
                          spacing: 8,
                          children: [
                            OutlinedButton.icon(
                              onPressed: () async {
                                await showThreeTierExamComposerSheet(
                                  context: context,
                                  model: model,
                                  existing: exam,
                                );
                              },
                              icon: const Icon(Icons.edit_outlined, size: 16),
                              label: const Text('Edit'),
                            ),
                            OutlinedButton.icon(
                              onPressed: () async {
                                final ok = await model.deleteThreeTierExam(
                                  exam,
                                );
                                if (ok && context.mounted) {
                                  ScaffoldMessenger.of(context).showSnackBar(
                                    const SnackBar(
                                      content: Text('Assessment deleted.'),
                                    ),
                                  );
                                }
                              },
                              icon: const Icon(Icons.delete_outline, size: 16),
                              label: const Text('Delete'),
                            ),
                          ],
                        ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  Text(
                    exam.title,
                    style: theme.textTheme.titleLarge?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  if (exam.description.isNotEmpty) ...[
                    const SizedBox(height: 4),
                    Text(
                      exam.description,
                      style: theme.textTheme.bodyMedium?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                  const SizedBox(height: 16),
                  if (resultsBundle != null && resultsBundle.results.isNotEmpty)
                    Center(
                      child: AppRadialScoreGauge(
                        percentage: gaugePercent,
                        size: 152,
                        subtitle: 'Class Average',
                        semanticLabel: 'Exam mastery gauge for ${exam.title}',
                      ),
                    )
                  else
                    DecoratedBox(
                      decoration: BoxDecoration(
                        color: AppTheme.surfaceOf(context).canvas,
                        borderRadius: BorderRadius.circular(12),
                        border: Border.all(
                          color: AppTheme.surfaceOf(context).cardBorder,
                        ),
                      ),
                      child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: Row(
                          children: [
                            Icon(
                              exam.resultsUploaded
                                  ? Icons.check_circle_outline
                                  : Icons.hourglass_empty_outlined,
                              color:
                                  exam.resultsUploaded
                                      ? scheme.primary
                                      : scheme.onSurfaceVariant,
                            ),
                            const SizedBox(width: 12),
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(
                                    exam.resultsUploaded
                                        ? 'Results published'
                                        : 'Results pending',
                                    style: theme.textTheme.titleSmall?.copyWith(
                                      fontWeight: FontWeight.w700,
                                    ),
                                  ),
                                  Text(
                                    exam.resultsUploaded
                                        ? 'View the official marks register for full student scores.'
                                        : 'Marks will appear here once published.',
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      color: scheme.onSurfaceVariant,
                                    ),
                                  ),
                                ],
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                  if (resultsBundle != null &&
                      resultsBundle.results.isNotEmpty) ...[
                    const Divider(height: 24),
                    Semantics(
                      header: true,
                      child: Text(
                        'Scorecard & Division Rankings',
                        style: theme.textTheme.titleMedium?.copyWith(
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                    ),
                    const SizedBox(height: 8),
                    for (final r in resultsBundle.results)
                      ListTile(
                        contentPadding: EdgeInsets.zero,
                        leading: AppStatusBadge(
                          label: '#${r.rank ?? '-'}',
                          tone: AppStatusTone.primary,
                        ),
                        title: Text(r.studentName),
                        subtitle: Text(
                          r.teacherComment ?? 'Roll ${r.rollNumber ?? '-'}',
                        ),
                        trailing: Text(
                          '${r.obtainedScore ?? '-'}/${r.maxScore}',
                          style: theme.textTheme.titleMedium?.copyWith(
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ),
                  ],
                ],
              ),
            ),
          ),
          if (model.activeVaultExamId != null) ...[
            const SizedBox(height: 16),
            EntityDocumentVault(
              authApi: widget.authApi,
              dmsApi: _dmsApi,
              filePicker: _filePicker,
              fileDownloader: _fileDownloader,
              entityType: 'exam',
              entityId: model.activeVaultExamId!,
              entityLabel: 'Exam Papers & Answer Sheets',
              defaultScope: DmsVisibilityScope.division,
              diagnostics: widget.diagnostics,
            ),
          ],
        ],
      ),
    );
  }

  // ---------------------------------------------------------------------------
  // Tab 2: Question Bank (`Subject`, `Chapter`, `Difficulty`, `MCQ vs Desc`)
  // ---------------------------------------------------------------------------

  Widget _buildQuestionBankTab(
    BuildContext context,
    ExamsViewModel model, {
    required bool isSplit,
  }) {
    final questions = model.questionBank;
    final selected = model.selectedQuestion;
    final showSelection =
        selected != null && (isSplit || model.questionDetailOpen);

    final master = Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 12, 16, 8),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              SingleChildScrollView(
                scrollDirection: Axis.horizontal,
                child: Row(
                  children: [
                    FilterChip(
                      label: const Text('All Subjects'),
                      selected: model.filterSubjectId == null,
                      onSelected:
                          (_) => unawaited(
                            model.applyQuestionBankFilters(clearSubject: true),
                          ),
                    ),
                    const SizedBox(width: 8),
                    for (final sub in model.availableSubjects) ...[
                      FilterChip(
                        label: Text(sub.title),
                        selected: model.filterSubjectId == sub.subjectId,
                        onSelected:
                            (_) => unawaited(
                              model.applyQuestionBankFilters(
                                subjectId: sub.subjectId,
                              ),
                            ),
                      ),
                      const SizedBox(width: 8),
                    ],
                  ],
                ),
              ),
              const SizedBox(height: 8),
              SingleChildScrollView(
                scrollDirection: Axis.horizontal,
                child: Row(
                  children: [
                    FilterChip(
                      label: const Text('All Types'),
                      selected: model.filterIsMcq == null,
                      onSelected:
                          (_) => unawaited(
                            model.applyQuestionBankFilters(clearIsMcq: true),
                          ),
                    ),
                    const SizedBox(width: 8),
                    FilterChip(
                      label: const Text('MCQ'),
                      selected: model.filterIsMcq == true,
                      onSelected:
                          (_) => unawaited(
                            model.applyQuestionBankFilters(isMcq: true),
                          ),
                    ),
                    const SizedBox(width: 8),
                    FilterChip(
                      label: const Text('Descriptive'),
                      selected: model.filterIsMcq == false,
                      onSelected:
                          (_) => unawaited(
                            model.applyQuestionBankFilters(isMcq: false),
                          ),
                    ),
                    const SizedBox(width: 12),
                    FilterChip(
                      label: const Text('All Chapters'),
                      selected: model.filterChapterId == null,
                      onSelected:
                          (_) => unawaited(
                            model.applyQuestionBankFilters(clearChapter: true),
                          ),
                    ),
                    const SizedBox(width: 6),
                    for (final ch in const [1, 2]) ...[
                      FilterChip(
                        label: Text('Ch $ch'),
                        selected: model.filterChapterId == ch,
                        onSelected:
                            (_) => unawaited(
                              model.applyQuestionBankFilters(chapterId: ch),
                            ),
                      ),
                      const SizedBox(width: 6),
                    ],
                    const SizedBox(width: 8),
                    FilterChip(
                      label: const Text('Any Diff'),
                      selected: model.filterDifficulty == null,
                      onSelected:
                          (_) => unawaited(
                            model.applyQuestionBankFilters(
                              clearDifficulty: true,
                            ),
                          ),
                    ),
                    const SizedBox(width: 6),
                    for (var d = 1; d <= 5; d++) ...[
                      FilterChip(
                        label: Text('D$d'),
                        selected: model.filterDifficulty == d,
                        onSelected:
                            (_) => unawaited(
                              model.applyQuestionBankFilters(difficulty: d),
                            ),
                      ),
                      const SizedBox(width: 6),
                    ],
                  ],
                ),
              ),
            ],
          ),
        ),
        const Divider(height: 1),
        Expanded(
          child:
              questions.isEmpty
                  ? const SingleChildScrollView(
                    padding: EdgeInsets.all(24),
                    child: AppEmptyState(
                      title: 'No matching Question Bank items',
                      message:
                          'Clear filters or add an MCQ or descriptive question.',
                      icon: Icons.help_outline,
                    ),
                  )
                  : ListView.separated(
                    padding: const EdgeInsets.all(16),
                    itemCount: questions.length,
                    separatorBuilder: (_, _) => const SizedBox(height: 8),
                    itemBuilder: (context, index) {
                      final q = questions[index];
                      final isSelected =
                          isSplit &&
                          selected?.questionBankId == q.questionBankId;
                      final scheme = Theme.of(context).colorScheme;
                      final surfaces = AppTheme.surfaceOf(context);
                      return Card(
                        color: isSelected ? scheme.secondaryContainer : null,
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(12),
                          side: BorderSide(
                            color:
                                isSelected
                                    ? scheme.primary
                                    : surfaces.cardBorder,
                            width: isSelected ? 1.5 : 1,
                          ),
                        ),
                        child: ListTile(
                          selected: isSelected,
                          title: Text(
                            q.questionText,
                            maxLines: 2,
                            overflow: TextOverflow.ellipsis,
                          ),
                          subtitle: Text(
                            '${q.subjectTitle} • Ch ${q.chapterId} • Difficulty L${q.difficulty} • ${q.marks} Marks',
                          ),
                          trailing: AppStatusBadge(
                            label: q.isMultipleChoice ? 'MCQ' : 'Descriptive',
                            tone:
                                q.isMultipleChoice
                                    ? AppStatusTone.primary
                                    : AppStatusTone.neutral,
                          ),
                          onTap: () => model.selectQuestion(q),
                        ),
                      );
                    },
                  ),
        ),
      ],
    );

    return AppMasterDetailScaffold(
      master: master,
      hasSelection: showSelection,
      onClearSelection: model.closeQuestionDetail,
      detailTitle: 'Question #${selected?.questionBankId ?? ''}',
      emptyDetailTitle: 'Select a question',
      emptyDetailMessage:
          'Inspect MCQ choices, answer keys, and marking rubrics.',
      detail:
          selected == null
              ? null
              : _buildQuestionDetailPane(context, model, selected),
    );
  }

  Widget _buildQuestionDetailPane(
    BuildContext context,
    ExamsViewModel model,
    QuestionBankItem q,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return SizedBox.expand(
      child: SingleChildScrollView(
        padding: const EdgeInsets.all(20),
        child: Card(
          child: Padding(
            padding: const EdgeInsets.all(20),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Wrap(
                  alignment: WrapAlignment.spaceBetween,
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppStatusBadge(
                          label:
                              q.isMultipleChoice
                                  ? 'MCQ (4 Choices)'
                                  : 'Descriptive',
                          tone: AppStatusTone.primary,
                        ),
                        AppStatusBadge(label: '${q.marks} Marks'),
                        AppStatusBadge(label: 'Difficulty L${q.difficulty}'),
                      ],
                    ),
                    if (model.canManageAcademic)
                      Wrap(
                        spacing: 8,
                        children: [
                          OutlinedButton.icon(
                            onPressed: () async {
                              await showQuestionBankComposerSheet(
                                context: context,
                                model: model,
                                existing: q,
                              );
                            },
                            icon: const Icon(Icons.edit_outlined, size: 16),
                            label: const Text('Edit'),
                          ),
                          OutlinedButton.icon(
                            onPressed: () async {
                              final ok = await model.deleteQuestion(
                                q.questionBankId,
                              );
                              if (ok && context.mounted) {
                                ScaffoldMessenger.of(context).showSnackBar(
                                  const SnackBar(
                                    content: Text('Question deleted.'),
                                  ),
                                );
                              }
                            },
                            icon: const Icon(Icons.delete_outline, size: 16),
                            label: const Text('Delete'),
                          ),
                        ],
                      ),
                  ],
                ),
                const SizedBox(height: 12),
                Text(
                  '${q.subjectTitle} • ${q.chapterTitle.isNotEmpty ? q.chapterTitle : 'Chapter #${q.chapterId}'}',
                  style: theme.textTheme.labelLarge?.copyWith(
                    color: scheme.primary,
                  ),
                ),
                const SizedBox(height: 8),
                Text(
                  q.questionText,
                  style: theme.textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.w700,
                  ),
                ),
                if (q.isMultipleChoice && q.options != null) ...[
                  const SizedBox(height: 16),
                  for (final key in const ['a', 'b', 'c', 'd'])
                    Padding(
                      padding: const EdgeInsets.only(bottom: 8),
                      child: DecoratedBox(
                        decoration: BoxDecoration(
                          color:
                              q.correctChoice == key
                                  ? scheme.primaryContainer
                                  : scheme.surfaceContainerLow,
                          borderRadius: BorderRadius.circular(10),
                          border: Border.all(
                            color:
                                q.correctChoice == key
                                    ? scheme.primary
                                    : scheme.outlineVariant,
                          ),
                        ),
                        child: ListTile(
                          dense: true,
                          leading: CircleAvatar(
                            radius: 14,
                            backgroundColor:
                                q.correctChoice == key
                                    ? scheme.primary
                                    : scheme.surfaceContainerHighest,
                            foregroundColor:
                                q.correctChoice == key
                                    ? scheme.onPrimary
                                    : scheme.onSurface,
                            child: Text(key.toUpperCase()),
                          ),
                          title: Text(q.options!.forKey(key)),
                          trailing:
                              q.correctChoice == key
                                  ? const AppStatusBadge(
                                    label: 'Correct Key',
                                    tone: AppStatusTone.positive,
                                  )
                                  : null,
                        ),
                      ),
                    ),
                ],
                if (q.answerText != null && q.answerText!.isNotEmpty) ...[
                  const Divider(height: 24),
                  Text(
                    'Model Solution / Marking Rubric',
                    style: theme.textTheme.labelLarge?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 6),
                  Text(q.answerText!, style: theme.textTheme.bodyMedium),
                ],
              ],
            ),
          ),
        ),
      ),
    );
  }

  // ---------------------------------------------------------------------------
  // Tab 3: Question & Solution Paper Builder + `%PDF-1.4` Exporter
  // ---------------------------------------------------------------------------

  Widget _buildQuestionPapersTab(
    BuildContext context,
    ExamsViewModel model, {
    required bool isSplit,
  }) {
    final papers = model.questionPapers;
    final selected = model.selectedPaper;
    final showSelection =
        selected != null && (isSplit || model.paperDetailOpen);

    final master =
        papers.isEmpty
            ? const SingleChildScrollView(
              padding: EdgeInsets.all(24),
              child: AppEmptyState(
                title: 'No question papers created',
                message:
                    'Use Build Paper to assemble multi-section papers and export printable PDFs.',
                icon: Icons.description_outlined,
              ),
            )
            : ListView.separated(
              padding: const EdgeInsets.all(16),
              itemCount: papers.length,
              separatorBuilder: (_, _) => const SizedBox(height: 8),
              itemBuilder: (context, index) {
                final p = papers[index];
                final isSelected =
                    isSplit && selected?.questionPaperId == p.questionPaperId;
                final hasPdf =
                    p.questionPdfDocumentId != null ||
                    model.exportedPdfsByPaperId.containsKey(p.questionPaperId);
                final scheme = Theme.of(context).colorScheme;
                final surfaces = AppTheme.surfaceOf(context);
                return Card(
                  color: isSelected ? scheme.secondaryContainer : null,
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                    side: BorderSide(
                      color: isSelected ? scheme.primary : surfaces.cardBorder,
                      width: isSelected ? 1.5 : 1,
                    ),
                  ),
                  child: ListTile(
                    selected: isSelected,
                    title: Text(
                      p.title,
                      style: const TextStyle(fontWeight: FontWeight.w600),
                    ),
                    subtitle: Text(
                      '${p.subjectTitle} • ${p.totalMarks} Marks • ${p.durationMinutes} mins',
                    ),
                    trailing: AppStatusBadge(
                      label: hasPdf ? 'PDF Exported' : 'Draft Ready',
                      tone:
                          hasPdf
                              ? AppStatusTone.positive
                              : AppStatusTone.neutral,
                    ),
                    onTap: () => unawaited(model.selectPaper(p)),
                  ),
                );
              },
            );

    return AppMasterDetailScaffold(
      master: master,
      hasSelection: showSelection,
      onClearSelection: model.closePaperDetail,
      detailTitle: selected?.title ?? 'Question Paper',
      emptyDetailTitle: 'Select a question paper',
      emptyDetailMessage:
          'Inspect multi-section questions and export printable Question & Solution Key PDFs.',
      detail:
          selected == null
              ? null
              : _buildPaperDetailPane(context, model, selected),
    );
  }

  Widget _buildPaperDetailPane(
    BuildContext context,
    ExamsViewModel model,
    QuestionPaperSummary paper,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final exported = model.exportedPdfsByPaperId[paper.questionPaperId];
    final qDocId =
        exported?.questionPaperDocument.documentId ??
        paper.questionPdfDocumentId;
    final sDocId =
        exported?.solutionPaperDocument.documentId ??
        paper.solutionPdfDocumentId;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(20),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Card(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Wrap(
                    alignment: WrapAlignment.spaceBetween,
                    crossAxisAlignment: WrapCrossAlignment.center,
                    spacing: 12,
                    runSpacing: 8,
                    children: [
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          AppStatusBadge(
                            label: '${paper.totalMarks} Marks',
                            tone: AppStatusTone.primary,
                          ),
                          AppStatusBadge(
                            label: '${paper.durationMinutes} mins',
                          ),
                          if (paper.subjectTitle.isNotEmpty)
                            AppStatusBadge(label: paper.subjectTitle),
                        ],
                      ),
                      if (model.canManageAcademic)
                        AppButton(
                          key: const ValueKey<String>(
                            'export_paper_pdfs_button',
                          ),
                          label: 'Export Question & Solution PDFs',
                          icon: Icons.picture_as_pdf_outlined,
                          isBusy: model.isSaving,
                          onPressed: () async {
                            final res = await model.exportPaperToDmsPdf(
                              paper.questionPaperId,
                            );
                            if (res != null && context.mounted) {
                              ScaffoldMessenger.of(context).showSnackBar(
                                const SnackBar(
                                  content: Text(
                                    'Printable Question Paper & Confidential Solution Key PDFs exported to DMS.',
                                  ),
                                ),
                              );
                            }
                          },
                        ),
                    ],
                  ),
                  const SizedBox(height: 12),
                  Text(
                    paper.title,
                    style: theme.textTheme.titleLarge?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  if (paper.instructions.isNotEmpty) ...[
                    const SizedBox(height: 4),
                    Text(
                      paper.instructions,
                      style: theme.textTheme.bodyMedium?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                  if (qDocId != null || sDocId != null) ...[
                    const SizedBox(height: 16),
                    DecoratedBox(
                      decoration: BoxDecoration(
                        color: scheme.secondaryContainer,
                        borderRadius: BorderRadius.circular(12),
                      ),
                      child: Padding(
                        padding: const EdgeInsets.all(12),
                        child: Wrap(
                          spacing: 12,
                          runSpacing: 8,
                          crossAxisAlignment: WrapCrossAlignment.center,
                          children: [
                            Icon(
                              Icons.verified_outlined,
                              color: scheme.onSecondaryContainer,
                              size: 20,
                            ),
                            Text(
                              'PDF Ready:',
                              style: theme.textTheme.labelLarge?.copyWith(
                                color: scheme.onSecondaryContainer,
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                            if (qDocId != null)
                              OutlinedButton.icon(
                                key: const ValueKey<String>(
                                  'preview_question_pdf_btn',
                                ),
                                onPressed:
                                    () => unawaited(
                                      _openExportedPdfPreview(
                                        context,
                                        model: model,
                                        docId: qDocId,
                                        fallbackRef:
                                            exported?.questionPaperDocument,
                                        fallbackTitle:
                                            '${paper.title} (Printable Question Paper)',
                                      ),
                                    ),
                                icon: const Icon(
                                  Icons.visibility_outlined,
                                  size: 18,
                                ),
                                label: const Text('Preview Question Paper PDF'),
                              ),
                            if (sDocId != null && model.canViewSolutionKey)
                              OutlinedButton.icon(
                                key: const ValueKey<String>(
                                  'preview_solution_pdf_btn',
                                ),
                                onPressed:
                                    () => unawaited(
                                      _openExportedPdfPreview(
                                        context,
                                        model: model,
                                        docId: sDocId,
                                        fallbackRef:
                                            exported?.solutionPaperDocument,
                                        fallbackTitle:
                                            '${paper.title} (Teacher Solution Key)',
                                      ),
                                    ),
                                icon: const Icon(Icons.key_outlined, size: 18),
                                label: const Text('Preview Solution Key PDF'),
                              ),
                          ],
                        ),
                      ),
                    ),
                  ],
                ],
              ),
            ),
          ),
          const SizedBox(height: 16),
          for (final sec in paper.sections) ...[
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        Expanded(
                          child: Text(
                            sec.title.toLowerCase().startsWith('section ')
                                ? sec.title
                                : 'Section ${sec.number}: ${sec.title}',
                            style: theme.textTheme.titleMedium?.copyWith(
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                        ),
                        AppStatusBadge(
                          label: '${sec.marks} Marks',
                          tone: AppStatusTone.primary,
                        ),
                      ],
                    ),
                    if (sec.instructions != null &&
                        sec.instructions!.isNotEmpty) ...[
                      const SizedBox(height: 4),
                      Text(
                        sec.instructions!,
                        style: theme.textTheme.bodySmall?.copyWith(
                          color: scheme.onSurfaceVariant,
                        ),
                      ),
                    ],
                    const Divider(height: 20),
                    for (var i = 0; i < sec.questions.length; i++)
                      ListTile(
                        contentPadding: EdgeInsets.zero,
                        leading: CircleAvatar(
                          radius: 14,
                          child: Text('${i + 1}'),
                        ),
                        title: Text(sec.questions[i].questionText),
                        subtitle:
                            sec.questions[i].isMultipleChoice &&
                                    sec.questions[i].options != null
                                ? Text(
                                  '(A) ${sec.questions[i].options!.a} • '
                                  '(B) ${sec.questions[i].options!.b} • '
                                  '(C) ${sec.questions[i].options!.c} • '
                                  '(D) ${sec.questions[i].options!.d}',
                                )
                                : null,
                        trailing: Text(
                          '[${sec.questions[i].marks}M]',
                          style: theme.textTheme.labelLarge,
                        ),
                      ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 12),
          ],
        ],
      ),
    );
  }

  Future<void> _openExportedPdfPreview(
    BuildContext context, {
    required ExamsViewModel model,
    required int docId,
    ExportedPaperDocumentRef? fallbackRef,
    required String fallbackTitle,
  }) async {
    DmsDocument doc;
    try {
      doc = await _dmsApi.getDocument(docId);
    } catch (_) {
      doc =
          fallbackRef?.toDmsDocument(schoolId: model.activeSchoolId) ??
          DmsDocument(
            documentId: docId,
            schoolId: model.activeSchoolId,
            title: fallbackTitle,
            category: 'question_paper',
            visibilityScope: DmsVisibilityScope.classLevel,
          );
    }
    if (!context.mounted) return;
    await showDmsInlinePreviewModal(
      context: context,
      document: doc,
      dmsApi: _dmsApi,
      fileDownloader: _fileDownloader,
      diagnostics: widget.diagnostics,
    );
  }

  // ---------------------------------------------------------------------------
  // Tab 4: Answer-Sheet Red-Pen Grader (`AnswerImageEditorActivity` parity)
  // ---------------------------------------------------------------------------

  Widget _buildRedPenGraderTab(
    BuildContext context,
    ExamsViewModel model, {
    required bool isSplit,
  }) {
    final unitExams = model.unitExams;
    if (unitExams.isEmpty) {
      return const Padding(
        padding: EdgeInsets.all(24),
        child: AppEmptyState(
          title: 'No unit exams for answer-sheet grading',
          message: 'Schedule a Unit Exam first to collect and grade scripts.',
          icon: Icons.draw_outlined,
        ),
      );
    }

    final activeExam = unitExams.firstWhere(
      (e) => e.examId == model.activeGradingExamId,
      orElse: () => unitExams.first,
    );
    final submissions =
        model.submissionsBundle?.submissions ?? const <ExamSubmissionRecord>[];
    final selected = model.selectedSubmission;

    final examPickerBar = AyaUnderlineTabs(
      selectedKey: '${activeExam.examId}',
      onSelected: (key) {
        final examId = int.tryParse(key);
        if (examId != null) unawaited(model.selectGradingExam(examId));
      },
      tabs: [
        for (final ex in unitExams)
          AyaUnderlineTab(key: '${ex.examId}', label: ex.title),
      ],
    );

    if (model.isStudentOrGuardian) {
      return Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          examPickerBar,
          Expanded(
            child:
                submissions.isEmpty
                    ? SingleChildScrollView(
                      padding: const EdgeInsets.all(24),
                      child: AppEmptyState(
                        title: 'No answer sheet submitted yet',
                        message:
                            'Attach your handwritten scan for ${activeExam.title}.',
                        icon: Icons.upload_file_outlined,
                        action:
                            model.canSubmitAnswerSheet
                                ? AppButton(
                                  label: 'Submit Answer Sheet',
                                  icon: Icons.upload_file_outlined,
                                  onPressed:
                                      () => unawaited(
                                        _openStudentSubmissionSheet(
                                          context,
                                          model,
                                        ),
                                      ),
                                )
                                : null,
                      ),
                    )
                    : AnswerSheetGradingStudio(
                      submission: selected ?? submissions.first,
                      examTitle: activeExam.title,
                      readOnly: true,
                      isSaving: model.isSaving,
                      onSubmitScan:
                          model.canSubmitAnswerSheet
                              ? () => unawaited(
                                _openStudentSubmissionSheet(context, model),
                              )
                              : null,
                    ),
          ),
        ],
      );
    }

    final showSelection =
        selected != null && (isSplit || model.submissionDetailOpen);

    final masterList =
        submissions.isEmpty
            ? const SingleChildScrollView(
              padding: EdgeInsets.all(24),
              child: AppEmptyState(
                title: 'No student submissions yet',
                message:
                    'Student answer-sheet scans for this exam appear here for red-pen grading.',
                icon: Icons.inbox_outlined,
              ),
            )
            : ListView.separated(
              padding: const EdgeInsets.all(16),
              itemCount: submissions.length,
              separatorBuilder: (_, _) => const SizedBox(height: 8),
              itemBuilder: (context, index) {
                final sub = submissions[index];
                final isSelected =
                    isSplit && selected?.submissionId == sub.submissionId;
                final scheme = Theme.of(context).colorScheme;
                final surfaces = AppTheme.surfaceOf(context);
                return Card(
                  color: isSelected ? scheme.secondaryContainer : null,
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                    side: BorderSide(
                      color: isSelected ? scheme.primary : surfaces.cardBorder,
                      width: isSelected ? 1.5 : 1,
                    ),
                  ),
                  child: ListTile(
                    selected: isSelected,
                    title: Text(
                      sub.studentName,
                      style: const TextStyle(fontWeight: FontWeight.w600),
                    ),
                    subtitle: Text(
                      'Roll #${sub.rollNumber ?? '-'} • ${sub.documentIds.length} ${sub.documentIds.length == 1 ? 'scan' : 'scans'}',
                    ),
                    trailing: AppStatusBadge(
                      label:
                          sub.isGraded
                              ? '${formatMark(sub.marksObtained ?? 0)}/${formatMark(sub.maxMarks)}'
                              : 'Pending',
                      tone:
                          sub.isGraded
                              ? AppStatusTone.positive
                              : AppStatusTone.warning,
                    ),
                    onTap: () => model.selectSubmission(sub),
                  ),
                );
              },
            );

    return AppMasterDetailScaffold(
      topBar: examPickerBar,
      masterWidth: 320,
      master: masterList,
      hasSelection: showSelection,
      onClearSelection: model.closeSubmissionDetail,
      detailTitle:
          selected != null
              ? '${selected.studentName} • Red-Pen Grader'
              : 'Red-Pen Grader',
      emptyDetailTitle: 'Select a student submission',
      emptyDetailMessage:
          'Choose a student script on the left to annotate with red-pen strokes, stamps, and marks.',
      detail:
          selected == null
              ? null
              : AnswerSheetGradingStudio(
                submission: selected,
                examTitle: activeExam.title,
                readOnly: !model.canGradeUnitExam,
                isSaving: model.isSaving,
                onSaveGrade: ({
                  required marksObtained,
                  required maxMarks,
                  required teacherRemarks,
                  required annotationsJson,
                  annotatedPngBase64,
                }) async {
                  final res = await model.saveRedPenGrade(
                    examId: activeExam.examId,
                    submissionId: selected.submissionId,
                    marksObtained: marksObtained,
                    maxMarks: maxMarks,
                    teacherRemarks: teacherRemarks,
                    annotationsJson: annotationsJson,
                    annotatedPngBase64: annotatedPngBase64,
                  );
                  if (res != null && context.mounted) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(
                        content: Text(
                          'Saved grade for ${selected.studentName} (${res.examResult.obtainedScore}/${res.examResult.maxScore}, Rank #${res.examResult.rank}).',
                        ),
                      ),
                    );
                  }
                },
              ),
    );
  }

  Future<void> _openStudentSubmissionSheet(
    BuildContext context,
    ExamsViewModel model,
  ) async {
    final unitExams = model.unitExams;
    if (unitExams.isEmpty) return;
    final activeExam = unitExams.firstWhere(
      (e) => e.examId == model.activeGradingExamId,
      orElse: () => unitExams.first,
    );
    final ok = await showStudentAnswerSheetUploadSheet(
      context: context,
      model: model,
      filePicker: _filePicker,
      examId: activeExam.examId,
      examTitle: activeExam.title,
    );
    if (ok == true && context.mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Handwritten answer sheet submitted.')),
      );
    }
  }

  // ---------------------------------------------------------------------------
  // Tab 5: Exam Coach Goals (`AppRadialScoreGauge` + CRUD)
  // ---------------------------------------------------------------------------

  Widget _buildExamCoachTab(
    BuildContext context,
    ExamsViewModel model, {
    required bool isSplit,
  }) {
    final goals = model.goals;
    final selected = model.selectedGoal;
    final showSelection = selected != null && (isSplit || model.goalDetailOpen);

    final master =
        goals.isEmpty
            ? const SingleChildScrollView(
              padding: EdgeInsets.all(24),
              child: AppEmptyState(
                title: 'No Exam Coach goals set',
                message:
                    'Set target scores per subject to track predicted Exam Coach readiness.',
                icon: Icons.flag_outlined,
              ),
            )
            : ListView.separated(
              padding: const EdgeInsets.all(16),
              itemCount: goals.length,
              separatorBuilder: (_, _) => const SizedBox(height: 8),
              itemBuilder: (context, index) {
                final g = goals[index];
                final isSelected =
                    isSplit && selected?.studentGoalId == g.studentGoalId;
                final scheme = Theme.of(context).colorScheme;
                final surfaces = AppTheme.surfaceOf(context);
                return Card(
                  color: isSelected ? scheme.secondaryContainer : null,
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                    side: BorderSide(
                      color: isSelected ? scheme.primary : surfaces.cardBorder,
                      width: isSelected ? 1.5 : 1,
                    ),
                  ),
                  child: ListTile(
                    selected: isSelected,
                    title: Text(
                      '${g.subjectTitle} • ${g.studentName}',
                      style: const TextStyle(fontWeight: FontWeight.w600),
                    ),
                    subtitle: Text(
                      'Predicted ${g.predicted}% • Average ${g.studentAverage ?? '-'}%',
                    ),
                    trailing: AppStatusBadge(
                      label: 'Target ${g.target}%',
                      tone: AppStatusTone.primary,
                    ),
                    onTap: () => model.selectGoal(g),
                  ),
                );
              },
            );

    return AppMasterDetailScaffold(
      master: master,
      hasSelection: showSelection,
      onClearSelection: model.closeGoalDetail,
      detailTitle:
          selected != null
              ? '${selected.subjectTitle} • Exam Coach'
              : 'Exam Coach Goal',
      emptyDetailTitle: 'Select an Exam Coach goal',
      emptyDetailMessage:
          'Inspect target vs predicted score progress rings and update study targets.',
      detail:
          selected == null
              ? null
              : _buildGoalDetailPane(context, model, selected),
    );
  }

  Widget _buildGoalDetailPane(
    BuildContext context,
    ExamsViewModel model,
    ExamCoachGoalRecord goal,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return SizedBox.expand(
      child: SingleChildScrollView(
        padding: const EdgeInsets.all(20),
        child: Card(
          child: Padding(
            padding: const EdgeInsets.all(24),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Wrap(
                  alignment: WrapAlignment.spaceBetween,
                  crossAxisAlignment: WrapCrossAlignment.center,
                  spacing: 12,
                  runSpacing: 8,
                  children: [
                    Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          '${goal.subjectTitle} • ${goal.studentName}',
                          style: theme.textTheme.titleLarge?.copyWith(
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                        if (goal.dateGoal != null)
                          Text(
                            'Milestone Date: ${goal.dateGoal!.split('T').first}',
                            style: theme.textTheme.bodySmall?.copyWith(
                              color: scheme.onSurfaceVariant,
                            ),
                          ),
                      ],
                    ),
                    if (model.canEditGoal(goal))
                      Wrap(
                        spacing: 8,
                        children: [
                          OutlinedButton.icon(
                            onPressed: () async {
                              final ok = await showExamCoachGoalSheet(
                                context: context,
                                model: model,
                                existing: goal,
                              );
                              if (ok == true && context.mounted) {
                                ScaffoldMessenger.of(context).showSnackBar(
                                  const SnackBar(
                                    content: Text('Exam Coach goal updated.'),
                                  ),
                                );
                              }
                            },
                            icon: const Icon(Icons.edit_outlined, size: 16),
                            label: const Text('Edit Goal'),
                          ),
                          OutlinedButton.icon(
                            onPressed: () async {
                              final ok = await model.deleteGoal(
                                goal.studentGoalId,
                              );
                              if (ok && context.mounted) {
                                ScaffoldMessenger.of(context).showSnackBar(
                                  const SnackBar(
                                    content: Text('Exam Coach goal deleted.'),
                                  ),
                                );
                              }
                            },
                            icon: const Icon(Icons.delete_outline, size: 16),
                            label: const Text('Delete'),
                          ),
                        ],
                      ),
                  ],
                ),
                const SizedBox(height: 24),
                Center(
                  child: AppRadialScoreGauge(
                    percentage: goal.readinessPercentage,
                    centerLabel: '${goal.predicted}% / ${goal.target}%',
                    subtitle: 'Predicted vs Target',
                    size: 184,
                    semanticLabel:
                        'Exam Coach readiness for ${goal.subjectTitle}: predicted ${goal.predicted}% towards ${goal.target}% target',
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
