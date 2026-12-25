import 'package:flutter/material.dart';

import 'app_status_badge.dart';

/// Immutable step row inside [AppStepChecklistCard] (`S3.4` `Assign` & `Plan` workflows).
@immutable
class AppWorkflowStepItem {
  const AppWorkflowStepItem({
    required this.id,
    required this.title,
    this.subtitle,
    this.isCompleted = false,
    this.assigneeLabel,
  });

  final String id;
  final String title;
  final String? subtitle;
  final bool isCompleted;
  final String? assigneeLabel;

  AppWorkflowStepItem copyWith({
    String? id,
    String? title,
    String? subtitle,
    bool? isCompleted,
    String? assigneeLabel,
  }) => AppWorkflowStepItem(
    id: id ?? this.id,
    title: title ?? this.title,
    subtitle: subtitle ?? this.subtitle,
    isCompleted: isCompleted ?? this.isCompleted,
    assigneeLabel: assigneeLabel ?? this.assigneeLabel,
  );
}

/// Material 3 multi-step task and project checklist card (`S3.4` `Assign` & `Plan` parity).
class AppStepChecklistCard extends StatelessWidget {
  const AppStepChecklistCard({
    required this.title,
    this.steps = const <AppWorkflowStepItem>[],
    this.subtitle,
    this.statusLabel,
    this.statusTone = AppStatusTone.primary,
    this.priorityLabel,
    this.priorityTone = AppStatusTone.warning,
    this.badge,
    this.dueDateLabel,
    this.assignees = const <String>[],
    this.onToggleStep,
    this.onAddStep,
    this.addStepLabel = 'Add Step',
    this.onTap,
    super.key,
  });

  /// Primary task or project title.
  final String title;

  /// Ordered checklist steps.
  final List<AppWorkflowStepItem> steps;

  /// Optional task summary or project scope subtitle.
  final String? subtitle;

  /// Optional workflow state label (for example, `'In Progress'` or `'Completed'`).
  final String? statusLabel;

  /// Semantic tone for [statusLabel].
  final AppStatusTone statusTone;

  /// Optional priority pill label (for example, `'High Priority'` or `'Urgent'`).
  final String? priorityLabel;

  /// Semantic tone for [priorityLabel].
  final AppStatusTone priorityTone;

  /// Optional custom [AppStatusBadge] override.
  final AppStatusBadge? badge;

  /// Optional formatted due date caption (for example, `'Due 28 Dec 2026'`).
  final String? dueDateLabel;

  /// Assigned staff/team member display labels rendered as compact M3 chips.
  final List<String> assignees;

  /// Callback fired when a step checkbox is toggled (`(stepId, completed)`).
  final void Function(String stepId, bool completed)? onToggleStep;

  /// Optional callback to append a new workflow step.
  final VoidCallback? onAddStep;

  /// Button caption for [onAddStep].
  final String addStepLabel;

  /// Optional callback when the card header is tapped to inspect full details.
  final VoidCallback? onTap;

  /// Number of completed steps.
  int get completedCount => steps.where((step) => step.isCompleted).length;

  /// Total number of steps.
  int get totalCount => steps.length;

  /// Normalized completion ratio in `0.0..1.0`.
  double get progressFraction =>
      totalCount == 0 ? 0.0 : (completedCount / totalCount).clamp(0.0, 1.0);

  /// Rounded completion percentage in `0..100`.
  int get progressPercentage => (progressFraction * 100).round();

  /// Formatted progress counter (`'completed / total steps (XX%)'`).
  String get progressSummaryLabel =>
      '$completedCount / $totalCount steps ($progressPercentage%)';

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    final headerContent = Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    title,
                    style: theme.textTheme.titleMedium?.copyWith(
                      fontWeight: FontWeight.w700,
                      color: scheme.onSurface,
                    ),
                  ),
                  if (subtitle != null && subtitle!.trim().isNotEmpty) ...[
                    const SizedBox(height: 4),
                    Text(
                      subtitle!.trim(),
                      style: theme.textTheme.bodyMedium?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ],
              ),
            ),
            if (badge != null ||
                (priorityLabel != null && priorityLabel!.trim().isNotEmpty) ||
                (statusLabel != null && statusLabel!.trim().isNotEmpty)) ...[
              const SizedBox(width: 12),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                alignment: WrapAlignment.end,
                children: [
                  if (priorityLabel != null && priorityLabel!.trim().isNotEmpty)
                    AppStatusBadge(
                      label: priorityLabel!.trim(),
                      tone: priorityTone,
                      icon: Icons.flag_outlined,
                    ),
                  if (statusLabel != null && statusLabel!.trim().isNotEmpty)
                    AppStatusBadge(
                      label: statusLabel!.trim(),
                      tone: statusTone,
                    ),
                  if (badge != null) badge!,
                ],
              ),
            ],
          ],
        ),
        if ((dueDateLabel != null && dueDateLabel!.trim().isNotEmpty) ||
            assignees.isNotEmpty) ...[
          const SizedBox(height: 12),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            crossAxisAlignment: WrapCrossAlignment.center,
            children: [
              if (dueDateLabel != null && dueDateLabel!.trim().isNotEmpty)
                _MetadataChip(
                  icon: Icons.event_outlined,
                  label: dueDateLabel!.trim(),
                ),
              for (final assignee in assignees)
                if (assignee.trim().isNotEmpty)
                  _MetadataChip(
                    icon: Icons.person_outline_rounded,
                    label: assignee.trim(),
                  ),
            ],
          ),
        ],
      ],
    );

    return Card(
      clipBehavior: Clip.antiAlias,
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          mainAxisSize: MainAxisSize.min,
          children: [
            if (onTap != null)
              InkWell(
                borderRadius: BorderRadius.circular(12),
                onTap: onTap,
                child: Padding(
                  padding: const EdgeInsets.symmetric(vertical: 2),
                  child: headerContent,
                ),
              )
            else
              headerContent,
            const SizedBox(height: 16),
            _buildProgressSection(theme, scheme),
            if (steps.isNotEmpty) ...[
              const SizedBox(height: 12),
              for (var i = 0; i < steps.length; i++) ...[
                _WorkflowStepTile(
                  step: steps[i],
                  onChanged:
                      onToggleStep == null
                          ? null
                          : (completed) =>
                              onToggleStep!(steps[i].id, completed),
                ),
                if (i < steps.length - 1) const SizedBox(height: 8),
              ],
            ],
            if (onAddStep != null) ...[
              const SizedBox(height: 12),
              Align(
                alignment: Alignment.centerLeft,
                child: TextButton.icon(
                  key: const ValueKey<String>('aya_workflow_add_step_button'),
                  onPressed: onAddStep,
                  icon: const Icon(Icons.add_rounded, size: 18),
                  label: Text(addStepLabel),
                ),
              ),
            ],
          ],
        ),
      ),
    );
  }

  Widget _buildProgressSection(ThemeData theme, ColorScheme scheme) => Column(
    crossAxisAlignment: CrossAxisAlignment.stretch,
    children: [
      Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            'Workflow Progress',
            style: theme.textTheme.labelMedium?.copyWith(
              color: scheme.onSurfaceVariant,
              fontWeight: FontWeight.w600,
            ),
          ),
          Text(
            progressSummaryLabel,
            style: theme.textTheme.labelMedium?.copyWith(
              color: scheme.onSurface,
              fontWeight: FontWeight.w700,
              fontFeatures: const <FontFeature>[FontFeature.tabularFigures()],
            ),
          ),
        ],
      ),
      const SizedBox(height: 8),
      TweenAnimationBuilder<double>(
        tween: Tween<double>(begin: progressFraction, end: progressFraction),
        duration: const Duration(milliseconds: 150),
        curve: Curves.easeOut,
        builder:
            (context, animatedValue, _) => ClipRRect(
              borderRadius: BorderRadius.circular(999),
              child: LinearProgressIndicator(
                value: animatedValue,
                minHeight: 8,
                backgroundColor: scheme.surfaceContainerHighest,
                valueColor: AlwaysStoppedAnimation<Color>(scheme.primary),
                semanticsLabel: '$title completion progress',
                semanticsValue: '$progressPercentage%',
              ),
            ),
      ),
    ],
  );
}

class _MetadataChip extends StatelessWidget {
  const _MetadataChip({required this.icon, required this.label});

  final IconData icon;
  final String label;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.secondaryContainer,
        borderRadius: BorderRadius.circular(12),
      ),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(icon, size: 14, color: scheme.onSecondaryContainer),
            const SizedBox(width: 6),
            Text(
              label,
              style: theme.textTheme.labelMedium?.copyWith(
                color: scheme.onSecondaryContainer,
                fontWeight: FontWeight.w600,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _WorkflowStepTile extends StatelessWidget {
  const _WorkflowStepTile({required this.step, required this.onChanged});

  final AppWorkflowStepItem step;
  final ValueChanged<bool>? onChanged;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final hasSubtitle =
        step.subtitle != null && step.subtitle!.trim().isNotEmpty;
    final hasAssignee =
        step.assigneeLabel != null && step.assigneeLabel!.trim().isNotEmpty;

    return AnimatedContainer(
      duration: const Duration(milliseconds: 150),
      curve: Curves.easeOut,
      decoration: BoxDecoration(
        color:
            step.isCompleted
                ? scheme.surfaceContainerLow
                : scheme.surfaceContainerLowest,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: scheme.outlineVariant),
      ),
      child: InkWell(
        key: ValueKey<String>('aya_workflow_step_${step.id}'),
        borderRadius: BorderRadius.circular(12),
        onTap: onChanged == null ? null : () => onChanged!(!step.isCompleted),
        child: ConstrainedBox(
          constraints: const BoxConstraints(minHeight: 48),
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 6),
            child: Row(
              children: [
                Checkbox(
                  key: ValueKey<String>('aya_workflow_checkbox_${step.id}'),
                  value: step.isCompleted,
                  onChanged:
                      onChanged == null
                          ? null
                          : (checked) => onChanged!(checked ?? false),
                ),
                const SizedBox(width: 4),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text(
                        step.title,
                        style: theme.textTheme.bodyMedium?.copyWith(
                          fontWeight: FontWeight.w600,
                          color:
                              step.isCompleted
                                  ? scheme.onSurfaceVariant
                                  : scheme.onSurface,
                          decoration:
                              step.isCompleted
                                  ? TextDecoration.lineThrough
                                  : TextDecoration.none,
                        ),
                      ),
                      if (hasSubtitle) ...[
                        const SizedBox(height: 2),
                        Text(
                          step.subtitle!.trim(),
                          style: theme.textTheme.bodySmall?.copyWith(
                            color: scheme.onSurfaceVariant,
                          ),
                        ),
                      ],
                    ],
                  ),
                ),
                if (hasAssignee) ...[
                  const SizedBox(width: 8),
                  AppStatusBadge(
                    label: step.assigneeLabel!.trim(),
                    tone: AppStatusTone.neutral,
                    icon: Icons.person_outline_rounded,
                  ),
                ],
              ],
            ),
          ),
        ),
      ),
    );
  }
}
