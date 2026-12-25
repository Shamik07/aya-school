import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/exams_eval/exam_eval_api.dart';
import '../../core/exams_eval/exam_eval_models.dart';
import '../../core/exams_eval/mock_exam_eval_api.dart';
import '../../core/ops/ops_api.dart';
import 'evaluations_view_model.dart';

class EvaluationsView extends StatefulWidget {
  const EvaluationsView({
    required this.authApi,
    this.opsApi,
    this.examEvalApi,
    this.diagnostics = const NoopDiagnostics(),
    this.embedded = false,
    super.key,
  });

  final AuthApi authApi;
  final OpsApi? opsApi;
  final ExamEvalApi? examEvalApi;
  final Diagnostics diagnostics;
  final bool embedded;

  @override
  State<EvaluationsView> createState() => _EvaluationsViewState();
}

class _EvaluationsViewState extends State<EvaluationsView> {
  late final ExamEvalApi _examEvalApi =
      widget.examEvalApi ?? MockExamEvalApi(authApi: widget.authApi);

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<EvaluationsViewModel>.reactive(
      viewModelBuilder:
          () => EvaluationsViewModel(
            widget.authApi,
            widget.opsApi,
            _examEvalApi,
            widget.diagnostics,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        final body = LayoutBuilder(
          builder: (context, constraints) {
            final isWide = constraints.maxWidth >= 720;
            final isSplit =
                constraints.maxWidth >= AppMasterDetailScaffold.splitBreakpoint;

            final content = Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                _buildTopHeader(context, model, isWide: isWide),
                if (model.visibleSections.length > 1)
                  _buildSectionBar(context, model),
                Expanded(
                  child: _buildWorkspaceBody(context, model, isSplit: isSplit),
                ),
              ],
            );

            if (!constraints.maxHeight.isFinite) {
              return SizedBox(height: 820, child: content);
            }
            return content;
          },
        );

        if (widget.embedded) return body;

        return Scaffold(
          appBar: AppBar(
            title: const Text('360° Evaluations'),
            actions: [
              IconButton(
                tooltip: 'Refresh evaluations',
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
    EvaluationsViewModel model, {
    required bool isWide,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    final actionButtons = <Widget>[
      if (model.canSubmitEvaluation)
        AppButton(
          key: const ValueKey<String>('new_360_evaluation_btn'),
          label: 'New Evaluation',
          icon: Icons.rate_review_outlined,
          onPressed:
              model.isBusy
                  ? null
                  : () => unawaited(
                    _openEvaluationComposer(
                      context,
                      model,
                      initialType:
                          model.activeSection.targetType ??
                          EvaluationTargetType.student,
                    ),
                  ),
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
                          Text(
                            '360-Degree 5-Dimension Evaluations',
                            style: theme.textTheme.titleLarge?.copyWith(
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          const SizedBox(height: 2),
                          Text(
                            'Holistic mastery, discipline, teamwork, communication & growth appraisals',
                            style: theme.textTheme.bodySmall?.copyWith(
                              color: scheme.onSurfaceVariant,
                            ),
                          ),
                        ],
                      ),
                    ),
                    if (actionButtons.isNotEmpty) ...[
                      const SizedBox(width: 16),
                      Wrap(spacing: 8, children: actionButtons),
                    ],
                  ],
                )
                : Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      '360-Degree 5-Dimension Evaluations',
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    if (actionButtons.isNotEmpty) ...[
                      const SizedBox(height: 8),
                      Wrap(spacing: 8, children: actionButtons),
                    ],
                  ],
                ),
      ),
    );
  }

  Widget _buildSectionBar(BuildContext context, EvaluationsViewModel model) {
    final scheme = Theme.of(context).colorScheme;
    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
        child: Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            for (final sec in model.visibleSections)
              ChoiceChip(
                label: Text(sec.label),
                selected: model.activeSection == sec,
                onSelected: (_) => unawaited(model.setSection(sec)),
              ),
          ],
        ),
      ),
    );
  }

  Widget _buildWorkspaceBody(
    BuildContext context,
    EvaluationsViewModel model, {
    required bool isSplit,
  }) {
    if (model.errorMessage != null) {
      return Padding(
        padding: const EdgeInsets.all(24),
        child: AppErrorState(
          title: 'Evaluations unavailable',
          message: model.errorMessage!,
          onRetry: model.load,
        ),
      );
    }

    if (model.isBusy && !model.hasLoaded) {
      return const Padding(
        padding: EdgeInsets.all(24),
        child: AppSkeletonList(label: 'Loading 360-degree evaluations'),
      );
    }

    if (model.activeSection == EvaluationsWorkspaceSection.hierarchy) {
      return _buildHierarchyWorkspace(context, model, isSplit: isSplit);
    }

    return _buildEvaluationsMasterDetail(context, model, isSplit: isSplit);
  }

  // ---------------------------------------------------------------------------
  // Target Type Master-Detail + 5-Segment AppRadialScoreGauge
  // ---------------------------------------------------------------------------

  Widget _buildEvaluationsMasterDetail(
    BuildContext context,
    EvaluationsViewModel model, {
    required bool isSplit,
  }) {
    final list = model.evaluations;
    final selected = model.selectedEvaluation;
    final showSelection = selected != null && (isSplit || model.detailOpen);

    final monthFilterBar = SingleChildScrollView(
      scrollDirection: Axis.horizontal,
      padding: const EdgeInsets.fromLTRB(16, 12, 16, 8),
      child: Row(
        children: [
          FilterChip(
            label: const Text('All Months'),
            selected: model.selectedMonth == null,
            onSelected: (_) => unawaited(model.setMonthFilter(null)),
          ),
          const SizedBox(width: 8),
          for (final month in const ['2026-12', '2026-11', '2026-10']) ...[
            FilterChip(
              label: Text(month),
              selected: model.selectedMonth == month,
              onSelected: (_) => unawaited(model.setMonthFilter(month)),
            ),
            const SizedBox(width: 8),
          ],
        ],
      ),
    );

    final master = Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        monthFilterBar,
        const Divider(height: 1),
        Expanded(
          child:
              list.isEmpty
                  ? SingleChildScrollView(
                    padding: const EdgeInsets.all(24),
                    child: AppEmptyState(
                      title: 'No evaluations recorded',
                      message:
                          'Record a 5-dimension 360° evaluation for this cohort and month.',
                      icon: Icons.donut_large_outlined,
                      action:
                          model.canSubmitEvaluation
                              ? AppButton(
                                label: 'New Evaluation',
                                icon: Icons.rate_review_outlined,
                                onPressed:
                                    () => unawaited(
                                      _openEvaluationComposer(
                                        context,
                                        model,
                                        initialType:
                                            model.activeSection.targetType ??
                                            EvaluationTargetType.student,
                                      ),
                                    ),
                              )
                              : null,
                    ),
                  )
                  : ListView.separated(
                    padding: const EdgeInsets.all(16),
                    itemCount: list.length,
                    separatorBuilder: (_, _) => const SizedBox(height: 8),
                    itemBuilder: (context, index) {
                      final ev = list[index];
                      final isSelected =
                          isSplit && selected?.evaluationId == ev.evaluationId;
                      return Card(
                        color:
                            isSelected
                                ? Theme.of(
                                  context,
                                ).colorScheme.secondaryContainer
                                : null,
                        child: ListTile(
                          title: Text(
                            ev.targetName,
                            style: const TextStyle(fontWeight: FontWeight.w600),
                          ),
                          subtitle: Text(
                            [
                              ev.evaluationMonth,
                              if (ev.subjectTitle.isNotEmpty) ev.subjectTitle,
                              'By ${ev.evaluatorName}',
                            ].join(' • '),
                          ),
                          trailing: AppStatusBadge(
                            label: '${ev.overallScore.toStringAsFixed(1)} / 5',
                            tone: AppStatusTone.primary,
                          ),
                          onTap: () => model.selectEvaluation(ev),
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
      onClearSelection: model.closeEvaluationDetail,
      detailTitle:
          selected != null
              ? '${selected.targetName} (${selected.evaluationMonth})'
              : '360° Evaluation',
      emptyDetailTitle: 'Select an evaluation',
      emptyDetailMessage:
          'Inspect the 5-dimension radial profile, strengths, and growth notes.',
      detail:
          selected == null
              ? null
              : _buildEvaluationInspector(context, model, selected),
    );
  }

  Widget _buildEvaluationInspector(
    BuildContext context,
    EvaluationsViewModel model,
    EvaluationRecord ev,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final history = model.historyForSelectedTarget();
    final dims = ev.dimensions;

    final dimensionRows = <({String label, int rating})>[
      (label: 'Academics / Mastery', rating: dims.academicsMastery),
      (label: 'Discipline & Punctuality', rating: dims.disciplinePunctuality),
      (label: 'Participation & Teamwork', rating: dims.participationTeamwork),
      (label: 'Communication', rating: dims.communication),
      (label: 'Initiative & Growth', rating: dims.initiativeGrowth),
    ];

    return SingleChildScrollView(
      padding: const EdgeInsets.all(20),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Card(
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
                            ev.targetName,
                            style: theme.textTheme.headlineSmall?.copyWith(
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          Text(
                            '${ev.targetType.singularLabel} • ${ev.evaluationMonth} • Evaluated by ${ev.evaluatorName}',
                            style: theme.textTheme.bodySmall?.copyWith(
                              color: scheme.onSurfaceVariant,
                            ),
                          ),
                        ],
                      ),
                      AppStatusBadge(
                        label:
                            '${ev.overallScore.toStringAsFixed(1)} / 5.0 (${ev.overallPercentage}%)',
                        tone: AppStatusTone.primary,
                      ),
                    ],
                  ),
                  const SizedBox(height: 24),
                  Center(
                    child: AppRadialScoreGauge(
                      key: ValueKey<String>(
                        'eval_5dim_gauge_${ev.evaluationId}',
                      ),
                      segments: dims.toGaugeSegments(),
                      centerLabel: '${ev.overallScore.toStringAsFixed(1)}/5',
                      subtitle: '360° Score',
                      size: 208,
                      semanticLabel:
                          '5-dimension 360 evaluation gauge for ${ev.targetName}',
                    ),
                  ),
                  const Divider(height: 32),
                  for (final row in dimensionRows) ...[
                    Padding(
                      padding: const EdgeInsets.symmetric(vertical: 6),
                      child: Row(
                        children: [
                          Expanded(
                            flex: 3,
                            child: Text(
                              row.label,
                              style: theme.textTheme.bodyMedium?.copyWith(
                                fontWeight: FontWeight.w600,
                              ),
                            ),
                          ),
                          Expanded(
                            flex: 4,
                            child: ClipRRect(
                              borderRadius: BorderRadius.circular(999),
                              child: LinearProgressIndicator(
                                value: (row.rating / 5.0).clamp(0.0, 1.0),
                                minHeight: 8,
                                backgroundColor: scheme.surfaceContainerHighest,
                              ),
                            ),
                          ),
                          const SizedBox(width: 12),
                          SizedBox(
                            width: 44,
                            child: Text(
                              '${row.rating} / 5',
                              textAlign: TextAlign.end,
                              style: theme.textTheme.labelLarge?.copyWith(
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ],
              ),
            ),
          ),
          const SizedBox(height: 16),
          Card(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Strengths & Improvement Notes History (${history.length})',
                    style: theme.textTheme.titleMedium?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 12),
                  for (final item in history) ...[
                    DecoratedBox(
                      decoration: BoxDecoration(
                        color: scheme.surfaceContainerLow,
                        borderRadius: BorderRadius.circular(12),
                        border: Border.all(color: scheme.outlineVariant),
                      ),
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
                                    '${item.evaluationMonth} • ${item.evaluatorName}',
                                    style: theme.textTheme.labelLarge?.copyWith(
                                      fontWeight: FontWeight.w700,
                                    ),
                                    overflow: TextOverflow.ellipsis,
                                  ),
                                ),
                                const SizedBox(width: 8),
                                AppStatusBadge(
                                  label:
                                      '${item.overallScore.toStringAsFixed(1)}/5',
                                ),
                              ],
                            ),
                            if (item.strengthsNote != null &&
                                item.strengthsNote!.isNotEmpty) ...[
                              const SizedBox(height: 8),
                              Text(
                                'Strengths: ${item.strengthsNote!}',
                                style: theme.textTheme.bodyMedium,
                              ),
                            ],
                            if (item.improvementNote != null &&
                                item.improvementNote!.isNotEmpty) ...[
                              const SizedBox(height: 4),
                              Text(
                                'Growth Focus: ${item.improvementNote!}',
                                style: theme.textTheme.bodyMedium?.copyWith(
                                  color: scheme.onSurfaceVariant,
                                ),
                              ),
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
        ],
      ),
    );
  }

  // ---------------------------------------------------------------------------
  // Supervisor & Reporting Tree (`GET /api/v1/evaluations/hierarchy`)
  // ---------------------------------------------------------------------------

  Widget _buildHierarchyWorkspace(
    BuildContext context,
    EvaluationsViewModel model, {
    required bool isSplit,
  }) {
    final bundle = model.hierarchyBundle;
    final roots = bundle?.reportingTree ?? const <ReportingHierarchyNode>[];
    final selectedNode = model.selectedHierarchyNode;
    final showSelection =
        selectedNode != null && (isSplit || model.hierarchyDetailOpen);

    final master =
        roots.isEmpty
            ? const SingleChildScrollView(
              padding: EdgeInsets.all(24),
              child: AppEmptyState(
                title: 'No supervisor hierarchy configured',
                message:
                    'Campus reporting lines from employee_supervisors appear here.',
                icon: Icons.account_tree_outlined,
              ),
            )
            : ListView(
              padding: const EdgeInsets.all(16),
              children: [
                for (final root in roots)
                  ..._buildTreeCards(
                    context,
                    model: model,
                    node: root,
                    depth: 0,
                    isSplit: isSplit,
                  ),
              ],
            );

    return AppMasterDetailScaffold(
      masterWidth: 420,
      master: master,
      hasSelection: showSelection,
      onClearSelection: model.closeHierarchyDetail,
      detailTitle: selectedNode?.name ?? 'Reporting Line',
      emptyDetailTitle: 'Select a reporting node',
      emptyDetailMessage:
          'Inspect direct reports, supervisor links, and 360° cohort summaries.',
      detail:
          selectedNode == null
              ? null
              : _buildHierarchyInspector(context, model, selectedNode, bundle!),
    );
  }

  List<Widget> _buildTreeCards(
    BuildContext context, {
    required EvaluationsViewModel model,
    required ReportingHierarchyNode node,
    required int depth,
    required bool isSplit,
  }) {
    final scheme = Theme.of(context).colorScheme;
    final isSelected =
        isSplit && model.selectedHierarchyNode?.employeeId == node.employeeId;

    return <Widget>[
      Padding(
        padding: EdgeInsets.only(left: depth * 20.0, bottom: 8),
        child: Card(
          color: isSelected ? scheme.secondaryContainer : null,
          child: ListTile(
            leading: AppRoleAvatar(
              name: node.name,
              roleKey: node.subRole.isNotEmpty ? node.subRole : node.targetType,
            ),
            title: Wrap(
              spacing: 8,
              runSpacing: 4,
              crossAxisAlignment: WrapCrossAlignment.center,
              children: [
                Text(
                  node.name,
                  style: const TextStyle(fontWeight: FontWeight.w600),
                ),
                AppRoleChip(
                  roleKey:
                      node.subRole.isNotEmpty ? node.subRole : node.targetType,
                ),
              ],
            ),
            subtitle: Text('${node.jobTitle} • ${node.employeeRegId}'),
            trailing:
                node.averageScore != null
                    ? AppStatusBadge(
                      label: '${node.averageScore!.toStringAsFixed(1)}/5',
                      tone: AppStatusTone.primary,
                    )
                    : AppStatusBadge(
                      label: '${node.subordinates.length} reports',
                    ),
            onTap: () => model.selectHierarchyNode(node),
          ),
        ),
      ),
      for (final child in node.subordinates)
        ..._buildTreeCards(
          context,
          model: model,
          node: child,
          depth: depth + 1,
          isSplit: isSplit,
        ),
    ];
  }

  Widget _buildHierarchyInspector(
    BuildContext context,
    EvaluationsViewModel model,
    ReportingHierarchyNode node,
    EvaluationHierarchyBundle bundle,
  ) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final canEvaluateNode =
        model.canSubmitEvaluation &&
        (node.targetType == 'teacher' || node.targetType == 'staff');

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
                      Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            node.name,
                            style: theme.textTheme.titleLarge?.copyWith(
                              fontWeight: FontWeight.w700,
                            ),
                          ),
                          Text(
                            '${node.jobTitle} • ${node.employeeRegId}',
                            style: theme.textTheme.bodyMedium?.copyWith(
                              color: scheme.onSurfaceVariant,
                            ),
                          ),
                        ],
                      ),
                      if (canEvaluateNode)
                        AppButton(
                          label: 'Evaluate ${node.name.split(' ').first}',
                          icon: Icons.rate_review_outlined,
                          onPressed:
                              () => unawaited(
                                _openEvaluationComposer(
                                  context,
                                  model,
                                  initialType: EvaluationTargetType.fromWire(
                                    node.targetType,
                                  ),
                                  initialTargetId: node.targetId,
                                  initialTargetName: node.name,
                                ),
                              ),
                        ),
                    ],
                  ),
                  const SizedBox(height: 16),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      AppStatusBadge(
                        label: '${node.subordinates.length} Direct Report(s)',
                        tone: AppStatusTone.primary,
                      ),
                      AppStatusBadge(
                        label: '${node.evaluationCount} Evaluation(s)',
                      ),
                      if (node.averageScore != null)
                        AppStatusBadge(
                          label:
                              'Avg ${node.averageScore!.toStringAsFixed(1)} / 5.0',
                          tone: AppStatusTone.primary,
                        ),
                    ],
                  ),
                  if (node.subordinates.isNotEmpty) ...[
                    const Divider(height: 24),
                    Text(
                      'Direct Subordinates',
                      style: theme.textTheme.titleSmall?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 8),
                    for (final sub in node.subordinates)
                      ListTile(
                        contentPadding: EdgeInsets.zero,
                        title: Text(sub.name),
                        subtitle: Text(
                          '${sub.jobTitle} (${sub.employeeRegId})',
                        ),
                        trailing: Text(
                          sub.averageScore != null
                              ? '${sub.averageScore!.toStringAsFixed(1)} / 5'
                              : 'Unrated',
                          style: theme.textTheme.labelLarge,
                        ),
                      ),
                  ],
                ],
              ),
            ),
          ),
          const SizedBox(height: 16),
          Card(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Campus 360° Coverage Summary',
                    style: theme.textTheme.titleMedium?.copyWith(
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 12),
                  for (final tt in EvaluationTargetType.values)
                    () {
                      final sum = bundle.summaryByTargetType[tt.wireValue];
                      return ListTile(
                        contentPadding: EdgeInsets.zero,
                        title: Text(tt.label),
                        subtitle: Text(
                          '${sum?.evaluatedTargets ?? 0} evaluated • ${sum?.evaluationCount ?? 0} total appraisals',
                        ),
                        trailing: AppStatusBadge(
                          label:
                              sum?.averageOverallScore != null
                                  ? '${sum!.averageOverallScore!.toStringAsFixed(1)} / 5'
                                  : 'No scores',
                          tone:
                              sum?.averageOverallScore != null
                                  ? AppStatusTone.primary
                                  : AppStatusTone.neutral,
                        ),
                      );
                    }(),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }

  // ---------------------------------------------------------------------------
  // 5-Dimension 360° Evaluation Composer Sheet (`POST /api/v1/evaluations`)
  // ---------------------------------------------------------------------------

  Future<void> _openEvaluationComposer(
    BuildContext context,
    EvaluationsViewModel model, {
    required EvaluationTargetType initialType,
    int? initialTargetId,
    String? initialTargetName,
  }) async {
    var targetType = initialType;
    var candidates = model.candidatesForType(targetType);
    var targetId =
        initialTargetId ?? (candidates.isNotEmpty ? candidates.first.id : 1001);

    final monthCtrl = TextEditingController(
      text: model.selectedMonth ?? '2026-12',
    );
    final strengthsCtrl = TextEditingController();
    final improvementCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();

    var d1Academics = 4;
    var d2Discipline = 4;
    var d3Participation = 4;
    var d4Communication = 4;
    var d5Initiative = 4;

    final saved = await AppAdaptiveSheet.show<EvaluationRecord>(
      context: context,
      title:
          initialTargetName != null
              ? 'New 360° Evaluation • $initialTargetName'
              : 'New 360° 5-Dimension Evaluation',
      subtitle: 'Rate all 5 dimensions (1..5) and record coaching notes',
      maxDialogWidth: 640,
      builder: (sheetCtx) {
        return _EvalControllersScope(
          controllers: [monthCtrl, strengthsCtrl, improvementCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              candidates = model.candidatesForType(targetType);
              if (!candidates.any((c) => c.id == targetId) &&
                  initialTargetId == null &&
                  candidates.isNotEmpty) {
                targetId = candidates.first.id;
              }

              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final tt in EvaluationTargetType.values)
                          ChoiceChip(
                            label: Text(tt.label),
                            selected: targetType == tt,
                            onSelected: (_) {
                              setSheetState(() {
                                targetType = tt;
                                final nextList = model.candidatesForType(tt);
                                if (nextList.isNotEmpty) {
                                  targetId = nextList.first.id;
                                }
                              });
                            },
                          ),
                      ],
                    ),
                    const SizedBox(height: 12),
                    Row(
                      children: [
                        Expanded(
                          child: DropdownButtonFormField<int>(
                            isExpanded: true,
                            initialValue:
                                candidates.any((c) => c.id == targetId)
                                    ? targetId
                                    : (candidates.isNotEmpty
                                        ? candidates.first.id
                                        : targetId),
                            decoration: InputDecoration(
                              labelText: targetType.singularLabel,
                            ),
                            items: [
                              for (final c in candidates)
                                DropdownMenuItem<int>(
                                  value: c.id,
                                  child: Text(
                                    '${c.name} (${c.subtitle})',
                                    overflow: TextOverflow.ellipsis,
                                  ),
                                ),
                              if (!candidates.any((c) => c.id == targetId))
                                DropdownMenuItem<int>(
                                  value: targetId,
                                  child: Text(
                                    initialTargetName ?? 'ID #$targetId',
                                  ),
                                ),
                            ],
                            onChanged: (val) {
                              if (val != null) {
                                setSheetState(() => targetId = val);
                              }
                            },
                          ),
                        ),
                        const SizedBox(width: 12),
                        SizedBox(
                          width: 132,
                          child: AppTextField(
                            label: 'Month (YYYY-MM)',
                            controller: monthCtrl,
                            validator: (v) {
                              if (!RegExp(
                                r'^\d{4}-\d{2}$',
                              ).hasMatch(v?.trim() ?? '')) {
                                return 'YYYY-MM';
                              }
                              return null;
                            },
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 16),
                    _DimensionRatingSelector(
                      dimensionKey: 'academics_mastery',
                      label: '1. Academics / Mastery',
                      value: d1Academics,
                      onChanged: (v) => setSheetState(() => d1Academics = v),
                    ),
                    const SizedBox(height: 10),
                    _DimensionRatingSelector(
                      dimensionKey: 'discipline_punctuality',
                      label: '2. Discipline & Punctuality',
                      value: d2Discipline,
                      onChanged: (v) => setSheetState(() => d2Discipline = v),
                    ),
                    const SizedBox(height: 10),
                    _DimensionRatingSelector(
                      dimensionKey: 'participation_teamwork',
                      label: '3. Participation & Teamwork',
                      value: d3Participation,
                      onChanged:
                          (v) => setSheetState(() => d3Participation = v),
                    ),
                    const SizedBox(height: 10),
                    _DimensionRatingSelector(
                      dimensionKey: 'communication',
                      label: '4. Communication',
                      value: d4Communication,
                      onChanged:
                          (v) => setSheetState(() => d4Communication = v),
                    ),
                    const SizedBox(height: 10),
                    _DimensionRatingSelector(
                      dimensionKey: 'initiative_growth',
                      label: '5. Initiative & Growth',
                      value: d5Initiative,
                      onChanged: (v) => setSheetState(() => d5Initiative = v),
                    ),
                    const SizedBox(height: 14),
                    AppTextField(
                      key: const ValueKey<String>('eval_strengths_input'),
                      label: 'Key Strengths',
                      controller: strengthsCtrl,
                      maxLines: 2,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      key: const ValueKey<String>('eval_improvement_input'),
                      label: 'Growth & Improvement Focus',
                      controller: improvementCtrl,
                      maxLines: 2,
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      key: const ValueKey<String>('submit_360_evaluation_btn'),
                      label: 'Submit 360° Evaluation',
                      icon: Icons.check_circle_outline,
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final created = await model.submitEvaluation(
                          targetType: targetType,
                          targetId: targetId,
                          evaluationMonth: monthCtrl.text.trim(),
                          dimensions: EvaluationDimensions(
                            academicsMastery: d1Academics,
                            disciplinePunctuality: d2Discipline,
                            participationTeamwork: d3Participation,
                            communication: d4Communication,
                            initiativeGrowth: d5Initiative,
                          ),
                          strengthsNote: strengthsCtrl.text.trim(),
                          improvementNote: improvementCtrl.text.trim(),
                        );
                        if (sheetCtx.mounted) {
                          Navigator.of(sheetCtx).pop(created);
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
        SnackBar(
          content: Text(
            'Submitted 360° evaluation for ${saved.targetName} (${saved.overallScore.toStringAsFixed(1)}/5.0).',
          ),
        ),
      );
    }
  }
}

class _DimensionRatingSelector extends StatelessWidget {
  const _DimensionRatingSelector({
    required this.dimensionKey,
    required this.label,
    required this.value,
    required this.onChanged,
  });

  final String dimensionKey;
  final String label;
  final int value;
  final ValueChanged<int> onChanged;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Wrap(
      alignment: WrapAlignment.spaceBetween,
      crossAxisAlignment: WrapCrossAlignment.center,
      spacing: 8,
      runSpacing: 6,
      children: [
        Text(
          label,
          style: theme.textTheme.labelLarge?.copyWith(
            fontWeight: FontWeight.w600,
          ),
        ),
        Wrap(
          spacing: 6,
          children: [
            for (var score = 1; score <= 5; score++)
              ChoiceChip(
                key: ValueKey<String>('eval_dim_${dimensionKey}_$score'),
                label: Text('$score'),
                selected: value == score,
                onSelected: (_) => onChanged(score),
              ),
          ],
        ),
      ],
    );
  }
}

class _EvalControllersScope extends StatefulWidget {
  const _EvalControllersScope({required this.controllers, required this.child});

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_EvalControllersScope> createState() => _EvalControllersScopeState();
}

class _EvalControllersScopeState extends State<_EvalControllersScope> {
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
