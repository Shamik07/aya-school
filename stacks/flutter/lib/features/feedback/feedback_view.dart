import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/learning/learning_engine_api.dart';
import '../../core/learning/learning_engine_models.dart';
import '../../core/learning/mock_learning_engine_api.dart';
import '../../core/ops/ops_api.dart';
import 'feedback_view_model.dart';

class FeedbackView extends StatefulWidget {
  const FeedbackView({
    required this.authApi,
    required this.opsApi,
    this.learningEngineApi,
    this.diagnostics = const NoopDiagnostics(),
    this.embedded = false,
    super.key,
  });

  final AuthApi authApi;
  final OpsApi opsApi;
  final LearningEngineApi? learningEngineApi;
  final Diagnostics diagnostics;
  final bool embedded;

  @override
  State<FeedbackView> createState() => _FeedbackViewState();
}

class _FeedbackViewState extends State<FeedbackView> {
  late final LearningEngineApi _learningApi =
      widget.learningEngineApi ??
      MockLearningEngineApi(authApi: widget.authApi, opsApi: widget.opsApi);
  String _viewMode = 'polls';

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<FeedbackViewModel>.reactive(
      viewModelBuilder:
          () => FeedbackViewModel(
            widget.authApi,
            _learningApi,
            widget.diagnostics,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        return AppPageScaffold(
          appBar:
              widget.embedded
                  ? null
                  : AppBar(title: const Text('Feedback & Doubts')),
          title: 'Feedback & Doubts',
          subtitle:
              '5-level lesson smile ratings, aggregate distribution, and teacher doubt resolution',
          onRefresh: model.load,
          body:
              model.errorMessage != null
                  ? AppErrorState(
                    title: 'Feedback unavailable',
                    message: model.errorMessage!,
                    onRetry: model.load,
                  )
                  : model.isBusy && !model.hasLoaded
                  ? const AppSkeletonList(label: 'Loading feedback')
                  : model.items.isEmpty
                  ? const AppEmptyState(
                    title: 'No lecture polls active',
                    message:
                        'Lecture comprehension polls and doubt discussions appear here.',
                    icon: Icons.thumbs_up_down_outlined,
                  )
                  : Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      AyaUnderlineTabs(
                        horizontalPadding: 0,
                        selectedKey: _viewMode,
                        onSelected: (key) => setState(() => _viewMode = key),
                        tabs: [
                          AyaUnderlineTab(
                            key: 'polls',
                            label: 'Session Polls',
                            count: model.items.length,
                          ),
                          const AyaUnderlineTab(
                            key: 'doubts',
                            label: 'My Doubts',
                          ),
                          const AyaUnderlineTab(
                            key: 'understanding',
                            label: 'Class Understanding',
                          ),
                        ],
                      ),
                      const SizedBox(height: 16),
                      if (_viewMode == 'doubts')
                        DecoratedBox(
                          decoration: BoxDecoration(
                            color: AppTheme.surfaceOf(context).card,
                            borderRadius: BorderRadius.circular(12),
                            border: Border.all(
                              color: AppTheme.surfaceOf(context).cardBorder,
                            ),
                            boxShadow: AppTheme.surfaceOf(context).cardShadows,
                          ),
                          child: ClipRRect(
                            borderRadius: BorderRadius.circular(12),
                            child: Column(
                              children: [
                                for (var i = 0; i < model.items.length; i++)
                                  AyaScannableRow(
                                    title: model.items[i].subjectTitle,
                                    subtitle:
                                        '${model.items[i].sessionTitle.isNotEmpty ? model.items[i].sessionTitle : "Class session"} • ${model.items[i].teacherName.isNotEmpty ? model.items[i].teacherName : "Educator"}',
                                    showDivider: i < model.items.length - 1,
                                    leading: AppRoleAvatar(
                                      name:
                                          model.items[i].teacherName.isNotEmpty
                                              ? model.items[i].teacherName
                                              : 'Teacher',
                                      role: AyaRoleThemeId.teacher,
                                      radius: 18,
                                    ),
                                    trailing: OutlinedButton(
                                      onPressed:
                                          () => unawaited(
                                            _openDoubtsSheet(
                                              context,
                                              model,
                                              model.items[i],
                                            ),
                                          ),
                                      child: const Text('Open Chat'),
                                    ),
                                  ),
                              ],
                            ),
                          ),
                        )
                      else if (_viewMode == 'understanding')
                        _buildUnderstandingView(context, model)
                      else
                        for (final item in model.items) ...[
                          _SmileFeedbackCard(
                            item: item,
                            model: model,
                            onSubmitSmile:
                                (rating) => unawaited(
                                  _submitSmile(context, model, item, rating),
                                ),
                            onOpenDoubts:
                                () => unawaited(
                                  _openDoubtsSheet(context, model, item),
                                ),
                          ),
                          const SizedBox(height: 12),
                        ],
                    ],
                  ),
        );
      },
    );
  }

  Widget _buildUnderstandingView(
    BuildContext context,
    FeedbackViewModel model,
  ) {
    final surfaces = AppTheme.surfaceOf(context);
    return DecoratedBox(
      decoration: BoxDecoration(
        color: surfaces.card,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: surfaces.cardBorder),
        boxShadow: surfaces.cardShadows,
      ),
      child: ClipRRect(
        borderRadius: BorderRadius.circular(12),
        child: Column(
          children: [
            for (var i = 0; i < model.items.length; i++)
              () {
                final item = model.items[i];
                final total = item.results.validYes + item.results.validNo;
                final positive = item.results.validYes;
                final pct = total > 0 ? ((positive * 100) / total).round() : 0;
                final tone =
                    total == 0
                        ? AppStatusTone.neutral
                        : (pct >= 80
                            ? AppStatusTone.positive
                            : (pct >= 70
                                ? AppStatusTone.warning
                                : AppStatusTone.error));
                return AyaScannableRow(
                  title:
                      item.sessionTitle.isNotEmpty
                          ? item.sessionTitle
                          : item.subjectTitle,
                  subtitle:
                      '${item.subjectTitle} • ${item.teacherName.isNotEmpty ? item.teacherName : "Educator"} • $total ${total == 1 ? "response" : "responses"}',
                  showDivider: i < model.items.length - 1,
                  trailing: AppStatusBadge(
                    label: total > 0 ? '$pct% understood' : 'No votes yet',
                    tone: tone,
                  ),
                  onTap:
                      () => unawaited(_openDoubtsSheet(context, model, item)),
                );
              }(),
          ],
        ),
      ),
    );
  }

  Future<void> _submitSmile(
    BuildContext context,
    FeedbackViewModel model,
    SmileFeedbackSession item,
    int rating,
  ) async {
    final ok = await model.submitSmileRating(item.feedbackId, rating);
    if (!context.mounted) return;
    final tier = AppSmileRatingLevel.fromRating(rating)?.label ?? '$rating/5';
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          ok
              ? 'Feedback recorded: $tier ($rating/5).'
              : 'Could not submit rating (may already be recorded).',
        ),
      ),
    );
  }

  Future<void> _openDoubtsSheet(
    BuildContext context,
    FeedbackViewModel model,
    SmileFeedbackSession item,
  ) async {
    var threads = await model.loadDoubts(item.feedbackId);
    if (!context.mounted) return;
    final titleCtrl = TextEditingController();
    final msgCtrl = TextEditingController();
    int? activeThreadId = threads.firstOrNull?.feedbackDoubtChatId;
    var isSubmitting = false;

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Doubts • ${item.sessionTitle}',
      subtitle: '${item.subjectTitle} • ${item.teacherName}',
      maxDialogWidth: 680,
      builder: (sheetCtx) {
        return _FeedbackControllersScope(
          controllers: [titleCtrl, msgCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              DoubtThreadModel? selectedThread;
              for (final t in threads) {
                if (t.feedbackDoubtChatId == activeThreadId) {
                  selectedThread = t;
                  break;
                }
              }

              return Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  if (threads.isEmpty)
                    const Padding(
                      padding: EdgeInsets.symmetric(vertical: 8),
                      child: Text('No doubt threads started yet.'),
                    )
                  else
                    for (final thread in threads) ...[
                      Card(
                        child: Padding(
                          padding: const EdgeInsets.all(12),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Wrap(
                                alignment: WrapAlignment.spaceBetween,
                                crossAxisAlignment: WrapCrossAlignment.center,
                                spacing: 8,
                                runSpacing: 8,
                                children: [
                                  Row(
                                    mainAxisSize: MainAxisSize.min,
                                    children: [
                                      Flexible(
                                        child: Text(
                                          thread.title,
                                          style: Theme.of(
                                            ctx,
                                          ).textTheme.titleSmall?.copyWith(
                                            fontWeight: FontWeight.w700,
                                          ),
                                        ),
                                      ),
                                      const SizedBox(width: 8),
                                      AppStatusBadge(
                                        label:
                                            thread.effectivelyResolved
                                                ? 'Resolved'
                                                : 'Open Doubt',
                                        tone:
                                            thread.effectivelyResolved
                                                ? AppStatusTone.primary
                                                : AppStatusTone.warning,
                                        icon:
                                            thread.effectivelyResolved
                                                ? Icons.check_circle_outline
                                                : Icons.help_outline,
                                      ),
                                    ],
                                  ),
                                  Wrap(
                                    spacing: 8,
                                    children: [
                                      TextButton(
                                        onPressed:
                                            () => setSheetState(
                                              () =>
                                                  activeThreadId =
                                                      thread
                                                          .feedbackDoubtChatId,
                                            ),
                                        child: Text(
                                          activeThreadId ==
                                                  thread.feedbackDoubtChatId
                                              ? 'Selected'
                                              : 'Select Thread',
                                        ),
                                      ),
                                      if (model.canResolveDoubts &&
                                          !thread.effectivelyResolved)
                                        OutlinedButton.icon(
                                          onPressed:
                                              isSubmitting
                                                  ? null
                                                  : () async {
                                                    final reply =
                                                        activeThreadId ==
                                                                thread
                                                                    .feedbackDoubtChatId
                                                            ? msgCtrl.text
                                                                .trim()
                                                            : '';
                                                    setSheetState(
                                                      () => isSubmitting = true,
                                                    );
                                                    final updated = await model
                                                        .resolveDoubt(
                                                          item.feedbackId,
                                                          thread
                                                              .feedbackDoubtChatId,
                                                          isResolved: true,
                                                          teacherReply:
                                                              reply.isEmpty
                                                                  ? null
                                                                  : reply,
                                                        );
                                                    if (!ctx.mounted) return;
                                                    if (updated == null) {
                                                      setSheetState(
                                                        () =>
                                                            isSubmitting =
                                                                false,
                                                      );
                                                      if (context.mounted) {
                                                        ScaffoldMessenger.of(
                                                          context,
                                                        ).showSnackBar(
                                                          const SnackBar(
                                                            content: Text(
                                                              'Could not mark doubt as resolved. Please try again.',
                                                            ),
                                                          ),
                                                        );
                                                      }
                                                      return;
                                                    }
                                                    final refreshed =
                                                        await model.loadDoubts(
                                                          item.feedbackId,
                                                        );
                                                    if (!ctx.mounted) return;
                                                    if (reply.isNotEmpty) {
                                                      msgCtrl.clear();
                                                    }
                                                    threads = refreshed;
                                                    setSheetState(
                                                      () =>
                                                          isSubmitting = false,
                                                    );
                                                  },
                                          icon: const Icon(
                                            Icons.task_alt_outlined,
                                            size: 16,
                                          ),
                                          label: const Text('Mark Resolved'),
                                        ),
                                    ],
                                  ),
                                ],
                              ),
                              for (final m in thread.messages)
                                Padding(
                                  padding: const EdgeInsets.only(top: 6),
                                  child: Row(
                                    crossAxisAlignment:
                                        CrossAxisAlignment.start,
                                    children: [
                                      AppRoleAvatar(
                                        name: m.senderName,
                                        roleKey: m.senderRole,
                                        radius: 14,
                                      ),
                                      const SizedBox(width: 8),
                                      Expanded(
                                        child: Column(
                                          crossAxisAlignment:
                                              CrossAxisAlignment.start,
                                          children: [
                                            Wrap(
                                              spacing: 6,
                                              runSpacing: 2,
                                              crossAxisAlignment:
                                                  WrapCrossAlignment.center,
                                              children: [
                                                Text(
                                                  m.senderName,
                                                  style: Theme.of(ctx)
                                                      .textTheme
                                                      .labelSmall
                                                      ?.copyWith(
                                                        fontWeight:
                                                            FontWeight.w700,
                                                      ),
                                                ),
                                                AppRoleChip(
                                                  roleKey: m.senderRole,
                                                ),
                                              ],
                                            ),
                                            const SizedBox(height: 2),
                                            Text(
                                              m.message,
                                              style:
                                                  Theme.of(
                                                    ctx,
                                                  ).textTheme.bodySmall,
                                            ),
                                          ],
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                            ],
                          ),
                        ),
                      ),
                      const SizedBox(height: 8),
                    ],
                  const SizedBox(height: 12),
                  if (model.canPostDoubt) ...[
                    if (activeThreadId == null) ...[
                      AppTextField(label: 'Doubt Topic', controller: titleCtrl),
                      const SizedBox(height: 8),
                    ],
                    AppTextField(
                      label:
                          activeThreadId == null
                              ? 'Question'
                              : 'Reply to "${selectedThread?.title ?? 'thread'}"',
                      controller: msgCtrl,
                      maxLines: 2,
                    ),
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        AppButton(
                          label:
                              activeThreadId == null
                                  ? 'Post Doubt'
                                  : 'Send Reply',
                          isBusy: isSubmitting,
                          onPressed:
                              isSubmitting
                                  ? null
                                  : () async {
                                    final text = msgCtrl.text.trim();
                                    if (text.isEmpty) return;
                                    final titleText = titleCtrl.text.trim();
                                    setSheetState(() => isSubmitting = true);
                                    final created = await model.createDoubt(
                                      item.feedbackId,
                                      chatId: activeThreadId,
                                      title:
                                          activeThreadId == null
                                              ? (titleText.isEmpty
                                                  ? 'Lecture Doubt'
                                                  : titleText)
                                              : null,
                                      description:
                                          activeThreadId == null ? text : null,
                                      message: text,
                                    );
                                    if (!ctx.mounted) return;
                                    if (created == null) {
                                      setSheetState(() => isSubmitting = false);
                                      if (context.mounted) {
                                        ScaffoldMessenger.of(
                                          context,
                                        ).showSnackBar(
                                          const SnackBar(
                                            content: Text(
                                              'Could not send your message. Your draft was kept.',
                                            ),
                                          ),
                                        );
                                      }
                                      return;
                                    }
                                    final refreshed = await model.loadDoubts(
                                      item.feedbackId,
                                    );
                                    if (!ctx.mounted) return;
                                    threads = refreshed;
                                    titleCtrl.clear();
                                    msgCtrl.clear();
                                    setSheetState(() {
                                      isSubmitting = false;
                                      activeThreadId ??=
                                          threads
                                              .firstOrNull
                                              ?.feedbackDoubtChatId;
                                    });
                                  },
                        ),
                        if (model.canResolveDoubts &&
                            selectedThread != null &&
                            !selectedThread.effectivelyResolved)
                          AppButton(
                            label: 'Reply & Mark Resolved',
                            variant: AppButtonVariant.outlined,
                            icon: Icons.verified_outlined,
                            onPressed:
                                isSubmitting
                                    ? null
                                    : () async {
                                      final reply = msgCtrl.text.trim();
                                      setSheetState(() => isSubmitting = true);
                                      final updated = await model.resolveDoubt(
                                        item.feedbackId,
                                        selectedThread!.feedbackDoubtChatId,
                                        isResolved: true,
                                        teacherReply:
                                            reply.isEmpty ? null : reply,
                                      );
                                      if (!ctx.mounted) return;
                                      if (updated == null) {
                                        setSheetState(
                                          () => isSubmitting = false,
                                        );
                                        if (context.mounted) {
                                          ScaffoldMessenger.of(
                                            context,
                                          ).showSnackBar(
                                            const SnackBar(
                                              content: Text(
                                                'Could not resolve doubt. Your draft was kept.',
                                              ),
                                            ),
                                          );
                                        }
                                        return;
                                      }
                                      final refreshed = await model.loadDoubts(
                                        item.feedbackId,
                                      );
                                      if (!ctx.mounted) return;
                                      msgCtrl.clear();
                                      threads = refreshed;
                                      setSheetState(() => isSubmitting = false);
                                    },
                          ),
                        if (activeThreadId != null)
                          OutlinedButton(
                            onPressed:
                                isSubmitting
                                    ? null
                                    : () => setSheetState(
                                      () => activeThreadId = null,
                                    ),
                            child: const Text('New Thread'),
                          ),
                      ],
                    ),
                  ] else
                    Padding(
                      padding: const EdgeInsets.only(top: 8),
                      child: Text(
                        'Doubt threads are read-only for your role.',
                        style: Theme.of(ctx).textTheme.bodySmall,
                      ),
                    ),
                ],
              );
            },
          ),
        );
      },
    );
  }
}

class _FeedbackControllersScope extends StatefulWidget {
  const _FeedbackControllersScope({
    required this.controllers,
    required this.child,
  });

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_FeedbackControllersScope> createState() =>
      _FeedbackControllersScopeState();
}

class _FeedbackControllersScopeState extends State<_FeedbackControllersScope> {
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

class _SmileFeedbackCard extends StatelessWidget {
  const _SmileFeedbackCard({
    required this.item,
    required this.model,
    required this.onSubmitSmile,
    required this.onOpenDoubts,
  });

  final SmileFeedbackSession item;
  final FeedbackViewModel model;
  final ValueChanged<int> onSubmitSmile;
  final VoidCallback onOpenDoubts;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final selectedRating =
        item.smileRating ?? model.pendingSmileRatings[item.feedbackId];
    final myLevel = AppSmileRatingLevel.fromRating(item.smileRating);

    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Wrap(
              alignment: WrapAlignment.spaceBetween,
              crossAxisAlignment: WrapCrossAlignment.center,
              spacing: 8,
              runSpacing: 8,
              children: [
                Text(
                  item.sessionTitle.isEmpty
                      ? item.subjectTitle
                      : item.sessionTitle,
                  style: theme.textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.w700,
                  ),
                ),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    () {
                      final validTotal =
                          item.results.validYes + item.results.validNo;
                      return AppStatusBadge(
                        label:
                            validTotal == 0
                                ? 'No votes yet'
                                : 'Yes ${item.results.validYes} / No ${item.results.validNo}',
                        tone:
                            validTotal == 0
                                ? AppStatusTone.neutral
                                : (item.results.validYes / validTotal) < 0.7
                                ? AppStatusTone.warning
                                : AppStatusTone.primary,
                      );
                    }(),
                    if (item.results.avgSmileRating != null &&
                        (item.results.validYes + item.results.validNo) > 0)
                      AppStatusBadge(
                        label:
                            'Avg ${item.results.avgSmileRating!.toStringAsFixed(1)} / 5',
                        tone:
                            item.results.avgSmileRating! < 3.5
                                ? AppStatusTone.warning
                                : AppStatusTone.primary,
                        icon: Icons.sentiment_satisfied_alt_outlined,
                      ),
                  ],
                ),
              ],
            ),
            const SizedBox(height: 4),
            Text(
              '${item.subjectTitle} • ${item.divName} • ${item.teacherName}',
              style: theme.textTheme.bodySmall?.copyWith(
                color: theme.colorScheme.onSurfaceVariant,
              ),
            ),
            if (item.effectiveOutcome != null || myLevel != null) ...[
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  if (myLevel != null)
                    AppStatusBadge(
                      label:
                          'Your rating: ${myLevel.label} (${myLevel.rating}/5)',
                      tone: AppStatusTone.primary,
                    ),
                  if (item.effectiveOutcome != null)
                    AppStatusBadge(
                      label:
                          item.effectiveOutcome == 'yes'
                              ? 'Lesson clicked'
                              : 'Needs recap',
                      tone:
                          item.effectiveOutcome == 'yes'
                              ? AppStatusTone.primary
                              : AppStatusTone.warning,
                    ),
                ],
              ),
            ],
            if (model.canVote) ...[
              const SizedBox(height: 16),
              Text(
                item.hasVoted
                    ? 'Submitted Lesson Smile Rating'
                    : 'How well did you understand this lesson?',
                style: theme.textTheme.labelLarge?.copyWith(
                  fontWeight: FontWeight.w600,
                ),
              ),
              const SizedBox(height: 8),
              AppSmileRatingBar(
                selectedRating: selectedRating,
                readOnly: item.hasVoted || model.isSaving,
                onRatingChanged:
                    item.hasVoted
                        ? null
                        : (r) => model.selectPendingSmile(item.feedbackId, r),
                semanticLabel: 'Rate ${item.sessionTitle}',
              ),
              if (!item.hasVoted && selectedRating != null) ...[
                const SizedBox(height: 12),
                Align(
                  alignment: Alignment.centerRight,
                  child: AppButton(
                    label: 'Submit Rating',
                    icon: Icons.send_outlined,
                    isBusy: model.isSaving,
                    onPressed: () => onSubmitSmile(selectedRating),
                  ),
                ),
              ],
            ],
            const SizedBox(height: 16),
            AppSmileRatingBar.distribution(
              counts: item.results.toDistributionCounts(
                mySmileRating: item.smileRating,
              ),
              semanticLabel:
                  'Class rating distribution for ${item.sessionTitle}',
            ),
            const SizedBox(height: 12),
            Align(
              alignment: Alignment.centerLeft,
              child: OutlinedButton.icon(
                onPressed: onOpenDoubts,
                icon: const Icon(Icons.forum_outlined, size: 18),
                label: const Text('Doubts & Teacher Replies'),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
