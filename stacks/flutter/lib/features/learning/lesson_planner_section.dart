import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../core/learning/learning_engine_models.dart';
import 'learning_hub_view_model.dart';

/// Multi-Page Lesson Plan Editor & Achievements section (`S2.6`).
class LessonPlannerAndBadgesSection extends StatelessWidget {
  const LessonPlannerAndBadgesSection({required this.model, super.key});

  final LearningHubViewModel model;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final activePlan = model.activeLessonPlan;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 8,
          runSpacing: 8,
          children: [
            const AppSectionHeader(title: 'Multi-Page Lesson Plans'),
            if (model.canWriteAcademic)
              AppButton(
                label: 'New Lesson Plan',
                icon: Icons.add,
                onPressed: () => unawaited(_openCreatePlan(context)),
              ),
          ],
        ),
        const SizedBox(height: 12),
        if (model.lessonPlans.isEmpty)
          const AppEmptyState(
            title: 'No lesson plans published',
            message:
                'Structured multi-page teaching guides and notes appear here.',
            icon: Icons.menu_book_outlined,
          )
        else ...[
          AyaUnderlineTabs(
            horizontalPadding: 0,
            selectedKey: '${activePlan?.lessonPlanId ?? ""}',
            onSelected: (key) {
              final id = int.tryParse(key);
              if (id != null) model.selectLessonPlan(id);
            },
            tabs: [
              for (final lp in model.lessonPlans)
                AyaUnderlineTab(
                  key: '${lp.lessonPlanId}',
                  label: lp.title,
                  count: lp.pages.length,
                ),
            ],
          ),
          const SizedBox(height: 12),
          if (activePlan != null)
            _buildActivePlanCard(context, activePlan, theme, scheme),
        ],
      ],
    );
  }

  Widget _buildActivePlanCard(
    BuildContext context,
    LessonPlanDetailModel plan,
    ThemeData theme,
    ColorScheme scheme,
  ) {
    final pages = plan.pages;
    final safePageIdx =
        pages.isEmpty
            ? 0
            : model.selectedLessonPlanPageIndex.clamp(0, pages.length - 1);
    final currentPage = pages.isEmpty ? null : pages[safePageIdx];

    final surfaces = AppTheme.surfaceOf(context);
    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Wrap(
              alignment: WrapAlignment.spaceBetween,
              crossAxisAlignment: WrapCrossAlignment.center,
              spacing: 8,
              runSpacing: 8,
              children: [
                Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      plan.title,
                      style: theme.textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 2),
                    Text(
                      '${plan.subjectTitle} • ${plan.chapterTitle} • ${pages.length} ${pages.length == 1 ? 'page' : 'pages'}',
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ),
                if (model.canEditLessonPlan(plan))
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      OutlinedButton.icon(
                        onPressed:
                            () => unawaited(_openPageComposer(context, plan)),
                        icon: const Icon(Icons.note_add_outlined, size: 16),
                        label: const Text('Add Page'),
                      ),
                      IconButton(
                        tooltip: 'Edit Lesson Plan Title',
                        onPressed:
                            () => unawaited(_openEditPlan(context, plan)),
                        icon: const Icon(Icons.edit_outlined),
                      ),
                      IconButton(
                        tooltip: 'Delete Lesson Plan',
                        onPressed: () async {
                          final confirmed = await showDialog<bool>(
                            context: context,
                            builder:
                                (dialogCtx) => AlertDialog(
                                  title: const Text('Delete lesson plan?'),
                                  content: Text(
                                    'Remove "${plan.title}" and all its pages? This cannot be undone.',
                                  ),
                                  actions: [
                                    TextButton(
                                      onPressed:
                                          () => Navigator.of(
                                            dialogCtx,
                                          ).pop(false),
                                      child: const Text('Cancel'),
                                    ),
                                    FilledButton(
                                      onPressed:
                                          () =>
                                              Navigator.of(dialogCtx).pop(true),
                                      child: const Text('Delete'),
                                    ),
                                  ],
                                ),
                          );
                          if (confirmed == true) {
                            await model.deleteLessonPlan(plan.lessonPlanId);
                          }
                        },
                        icon: Icon(Icons.delete_outline, color: scheme.error),
                      ),
                    ],
                  ),
              ],
            ),
            const SizedBox(height: 12),
            if (pages.isEmpty)
              DecoratedBox(
                decoration: BoxDecoration(
                  color: scheme.surfaceContainerLow,
                  borderRadius: BorderRadius.circular(12),
                ),
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Text(
                    'This lesson plan has no pages yet. Click "Add Page" to author Page 1.',
                    style: theme.textTheme.bodyMedium?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                ),
              )
            else ...[
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  for (var i = 0; i < pages.length; i++)
                    ChoiceChip(
                      label: Text('Page ${pages[i].pageNumber}'),
                      selected: safePageIdx == i,
                      onSelected: (_) => model.setLessonPlanPageIndex(i),
                    ),
                ],
              ),
              const SizedBox(height: 12),
              if (currentPage != null)
                AnimatedSwitcher(
                  duration: AyaMotion.durationOf(context, AyaMotion.state),
                  child: DecoratedBox(
                    key: ValueKey<int>(currentPage.lessonPlanPageId),
                    decoration: BoxDecoration(
                      color: scheme.surfaceContainerLow,
                      borderRadius: BorderRadius.circular(12),
                      border: Border.all(color: surfaces.cardBorder),
                    ),
                    child: Padding(
                      padding: const EdgeInsets.all(16),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        children: [
                          Row(
                            children: [
                              Expanded(
                                child: Text(
                                  currentPage.displayHeading,
                                  style: theme.textTheme.titleSmall?.copyWith(
                                    fontWeight: FontWeight.w700,
                                  ),
                                ),
                              ),
                              if (model.canEditLessonPlan(plan)) ...[
                                IconButton(
                                  tooltip: 'Edit Page',
                                  onPressed:
                                      () => unawaited(
                                        _openPageComposer(
                                          context,
                                          plan,
                                          existing: currentPage,
                                        ),
                                      ),
                                  icon: const Icon(Icons.edit_note_outlined),
                                ),
                                IconButton(
                                  tooltip: 'Delete Page',
                                  onPressed: () async {
                                    final confirmed = await showDialog<bool>(
                                      context: context,
                                      builder:
                                          (dialogCtx) => AlertDialog(
                                            title: const Text('Delete page?'),
                                            content: Text(
                                              'Remove "${currentPage.displayHeading}" from this lesson plan?',
                                            ),
                                            actions: [
                                              TextButton(
                                                onPressed:
                                                    () => Navigator.of(
                                                      dialogCtx,
                                                    ).pop(false),
                                                child: const Text('Cancel'),
                                              ),
                                              FilledButton(
                                                onPressed:
                                                    () => Navigator.of(
                                                      dialogCtx,
                                                    ).pop(true),
                                                child: const Text('Delete'),
                                              ),
                                            ],
                                          ),
                                    );
                                    if (confirmed == true) {
                                      await model.deleteLessonPlanPage(
                                        plan.lessonPlanId,
                                        currentPage.lessonPlanPageId,
                                      );
                                    }
                                  },
                                  icon: Icon(
                                    Icons.delete_sweep_outlined,
                                    color: scheme.error,
                                  ),
                                ),
                              ],
                            ],
                          ),
                          if (currentPage.imageLink != null &&
                              currentPage.imageLink!.trim().startsWith(
                                'https://',
                              )) ...[
                            const SizedBox(height: 12),
                            ClipRRect(
                              borderRadius: BorderRadius.circular(8),
                              child: Image.network(
                                currentPage.imageLink!.trim(),
                                height: 200,
                                fit: BoxFit.cover,
                                semanticLabel:
                                    '${currentPage.displayHeading} illustration',
                                errorBuilder:
                                    (_, _, _) => const SizedBox.shrink(),
                              ),
                            ),
                          ],
                          const SizedBox(height: 10),
                          Text(
                            currentPage.text,
                            style: theme.textTheme.bodyMedium,
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              const SizedBox(height: 12),
              Wrap(
                alignment: WrapAlignment.spaceBetween,
                crossAxisAlignment: WrapCrossAlignment.center,
                spacing: 8,
                runSpacing: 8,
                children: [
                  OutlinedButton.icon(
                    onPressed:
                        safePageIdx > 0
                            ? () =>
                                model.setLessonPlanPageIndex(safePageIdx - 1)
                            : null,
                    icon: const Icon(Icons.chevron_left),
                    label: const Text('Previous Page'),
                  ),
                  Semantics(
                    container: true,
                    liveRegion: true,
                    child: Text(
                      'Page ${safePageIdx + 1} of ${pages.length}',
                      style: AppTheme.dataTextStyle(
                        theme.textTheme.labelMedium?.copyWith(
                          color: surfaces.mutedInk,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ),
                  OutlinedButton.icon(
                    onPressed:
                        safePageIdx < pages.length - 1
                            ? () =>
                                model.setLessonPlanPageIndex(safePageIdx + 1)
                            : null,
                    icon: const Icon(Icons.chevron_right),
                    label: const Text('Next Page'),
                  ),
                ],
              ),
            ],
          ],
        ),
      ),
    );
  }

  Future<void> _openCreatePlan(BuildContext context) async {
    final chapters = model.availableChapters;
    if (chapters.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Add a subject chapter first before creating a plan.'),
        ),
      );
      return;
    }
    var selectedChapter = chapters.first;
    final titleCtrl = TextEditingController();
    final pageTitleCtrl = TextEditingController(
      text: 'Page 1: Warmup & Learning Objective',
    );
    final pageTextCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Create Multi-Page Lesson Plan',
      builder: (sheetCtx) {
        return _PlanControllersScope(
          controllers: [titleCtrl, pageTitleCtrl, pageTextCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    DropdownButtonFormField<int>(
                      initialValue: selectedChapter.chapterId,
                      decoration: const InputDecoration(
                        labelText: 'Subject & Chapter',
                      ),
                      items: [
                        for (final ch in chapters)
                          DropdownMenuItem<int>(
                            value: ch.chapterId,
                            child: Text(
                              '${ch.subjectTitle} • ${ch.chapterTitle}',
                            ),
                          ),
                      ],
                      onChanged: (nextId) {
                        if (nextId == null) return;
                        setSheetState(() {
                          selectedChapter = chapters.firstWhere(
                            (c) => c.chapterId == nextId,
                          );
                        });
                      },
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Lesson Plan Title',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Title is required'
                                  : null,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Page 1 Heading',
                      controller: pageTitleCtrl,
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Page 1 Teaching Notes',
                      controller: pageTextCtrl,
                      maxLines: 3,
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      label: 'Save Lesson Plan',
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final ok = await model.createLessonPlan(
                          subjectId: selectedChapter.subjectId,
                          chapterId: selectedChapter.chapterId,
                          title: titleCtrl.text,
                          initialPageTitle: pageTitleCtrl.text,
                          initialPageText: pageTextCtrl.text,
                        );
                        if (ok && sheetCtx.mounted) {
                          Navigator.of(sheetCtx).pop();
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
  }

  Future<void> _openEditPlan(
    BuildContext context,
    LessonPlanDetailModel plan,
  ) async {
    final titleCtrl = TextEditingController(text: plan.title);
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Edit Lesson Plan',
      builder: (sheetCtx) {
        return _PlanControllersScope(
          controllers: [titleCtrl],
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              AppTextField(label: 'Lesson Plan Title', controller: titleCtrl),
              const SizedBox(height: 16),
              AppButton(
                label: 'Update Plan',
                expand: true,
                onPressed: () async {
                  if (titleCtrl.text.trim().isEmpty) return;
                  final ok = await model.updateLessonPlanTitle(
                    plan.lessonPlanId,
                    titleCtrl.text,
                  );
                  if (ok && sheetCtx.mounted) Navigator.of(sheetCtx).pop();
                },
              ),
            ],
          ),
        );
      },
    );
  }

  Future<void> _openPageComposer(
    BuildContext context,
    LessonPlanDetailModel plan, {
    LessonPlanPageModel? existing,
  }) async {
    final nextPageNum = existing?.pageNumber ?? (plan.pages.length + 1);
    final headingCtrl = TextEditingController(
      text: existing?.pageTitle ?? 'Page $nextPageNum: Guided Activity',
    );
    final bodyCtrl = TextEditingController(text: existing?.text ?? '');
    final formKey = GlobalKey<FormState>();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title:
          existing == null
              ? 'Add Page $nextPageNum • ${plan.title}'
              : 'Edit Page ${existing.pageNumber}',
      builder: (sheetCtx) {
        return _PlanControllersScope(
          controllers: [headingCtrl, bodyCtrl],
          child: Form(
            key: formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                AppTextField(label: 'Page Heading', controller: headingCtrl),
                const SizedBox(height: 12),
                AppTextField(
                  label: 'Page Content & Instructions',
                  controller: bodyCtrl,
                  maxLines: 4,
                  validator:
                      (v) =>
                          v == null || v.trim().isEmpty
                              ? 'Enter page content'
                              : null,
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: existing == null ? 'Save Page' : 'Update Page',
                  icon: Icons.save_outlined,
                  expand: true,
                  onPressed: () async {
                    if (!formKey.currentState!.validate()) return;
                    final ok =
                        existing == null
                            ? await model.addLessonPlanPage(
                              plan.lessonPlanId,
                              pageTitle: headingCtrl.text,
                              text: bodyCtrl.text,
                            )
                            : await model.updateLessonPlanPage(
                              plan.lessonPlanId,
                              existing.lessonPlanPageId,
                              pageTitle: headingCtrl.text,
                              text: bodyCtrl.text,
                            );
                    if (ok && sheetCtx.mounted) Navigator.of(sheetCtx).pop();
                  },
                ),
              ],
            ),
          ),
        );
      },
    );
  }
}

class _PlanControllersScope extends StatefulWidget {
  const _PlanControllersScope({required this.controllers, required this.child});

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_PlanControllersScope> createState() => _PlanControllersScopeState();
}

class _PlanControllersScopeState extends State<_PlanControllersScope> {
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
