import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:stacked/stacked.dart';

import '../../app/routes.dart';
import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/school/school_api.dart';
import '../../core/school/school_models.dart';
import 'notices_view_model.dart';

class NoticesView extends StatefulWidget {
  const NoticesView({
    required this.authApi,
    required this.schoolApi,
    this.diagnostics = const NoopDiagnostics(),
    super.key,
  });

  final AuthApi authApi;
  final SchoolApi schoolApi;
  final Diagnostics diagnostics;

  @override
  State<NoticesView> createState() => _NoticesViewState();
}

class _NoticesViewState extends State<NoticesView> {
  final _searchCtrl = TextEditingController();
  String _audienceFilter = 'all';
  NoticeItem? _selectedNotice;
  final Map<int, NoticeReceiptPulse> _receipts = <int, NoticeReceiptPulse>{};
  bool _reminding = false;

  @override
  void dispose() {
    _searchCtrl.dispose();
    super.dispose();
  }

  Future<void> _selectNotice(NoticeItem notice) async {
    setState(() => _selectedNotice = notice);
    try {
      final pulse = await widget.schoolApi.markNoticeRead(notice.notifyId);
      if (!mounted) return;
      setState(() => _receipts[notice.notifyId] = pulse);
    } catch (_) {
      // Keep reading pane usable even if receipt update fails
    }
  }

  Future<void> _acknowledgeNotice(NoticeItem notice) async {
    try {
      final pulse = await widget.schoolApi.acknowledgeNotice(notice.notifyId);
      if (!mounted) return;
      setState(() => _receipts[notice.notifyId] = pulse);
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(const SnackBar(content: Text('Notice acknowledged.')));
    } catch (_) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Could not acknowledge notice right now.'),
        ),
      );
    }
  }

  Future<void> _remindUnseen(NoticeItem notice) async {
    if (_reminding) return;
    setState(() => _reminding = true);
    try {
      final pulse = await widget.schoolApi.remindUnseenNotice(notice.notifyId);
      if (!mounted) return;
      setState(() => _receipts[notice.notifyId] = pulse);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            'Sent reminder to ${pulse.remindedCount} unseen ${pulse.remindedCount == 1 ? "recipient" : "recipients"}.',
          ),
        ),
      );
    } catch (_) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Could not send reminder right now.')),
      );
    } finally {
      if (mounted) setState(() => _reminding = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<NoticesViewModel>.reactive(
      viewModelBuilder:
          () => NoticesViewModel(
            widget.authApi,
            widget.schoolApi,
            widget.diagnostics,
          ),
      onViewModelReady: (model) => unawaited(model.load()),
      builder: (context, model, _) {
        final filtered =
            model.notices.where((n) {
              if (_audienceFilter == 'all') return true;
              final type = n.targetType.name.toLowerCase();
              return switch (_audienceFilter) {
                'school' => type.contains('school'),
                'class' => type.contains('class') || type.contains('division'),
                'parents' =>
                  type.contains('guardian') || type.contains('parent'),
                'staff' => type.contains('teacher') || type.contains('staff'),
                _ => true,
              };
            }).toList();

        final activeNotice =
            _selectedNotice != null &&
                    filtered.any((n) => n.notifyId == _selectedNotice!.notifyId)
                ? _selectedNotice
                : (filtered.isNotEmpty ? filtered.first : null);

        return AppPageScaffold(
          maxWidth: null,
          title: 'Notices',
          subtitle:
              'School, class, and parent announcements with read receipts',
          onRefresh: model.load,
          actions: [
            if (model.canCreateNotice)
              AppButton(
                label: 'New Notice',
                icon: Icons.campaign_outlined,
                onPressed: () => _openComposer(context, model),
              ),
          ],
          body: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              AyaUnderlineTabs(
                horizontalPadding: 0,
                selectedKey: _audienceFilter,
                onSelected: (key) => setState(() => _audienceFilter = key),
                tabs: const [
                  AyaUnderlineTab(key: 'all', label: 'All'),
                  AyaUnderlineTab(key: 'school', label: 'School'),
                  AyaUnderlineTab(key: 'class', label: 'My Class'),
                  AyaUnderlineTab(key: 'parents', label: 'Parents'),
                  AyaUnderlineTab(key: 'staff', label: 'Staff'),
                ],
              ),
              const SizedBox(height: 10),
              AppSearchFilterBar(
                controller: _searchCtrl,
                hintText: 'Search notices',
                onChanged: model.setSearchQuery,
                filters: [
                  FilterChip(
                    label: const Text('Include expired'),
                    selected: model.includeExpired,
                    onSelected:
                        model.isBusy
                            ? null
                            : (value) =>
                                unawaited(model.toggleIncludeExpired(value)),
                  ),
                ],
              ),
              const SizedBox(height: 16),
              if (model.errorMessage != null)
                AppErrorState(
                  title: 'Notices unavailable',
                  message: model.errorMessage!,
                  onRetry: model.load,
                )
              else if (model.isBusy && !model.hasLoaded)
                const AppSkeletonList(label: 'Loading notices')
              else if (filtered.isEmpty)
                AppEmptyState(
                  title: 'No notices right now',
                  message:
                      'Announcements matching this audience filter appear here.',
                  icon: Icons.notifications_none_outlined,
                  action:
                      model.canCreateNotice
                          ? AppButton(
                            label: 'Publish First Notice',
                            icon: Icons.add,
                            onPressed: () => _openComposer(context, model),
                          )
                          : null,
                )
              else
                LayoutBuilder(
                  builder: (context, constraints) {
                    final canSplit = AyaBreakpoints.canSplitDetail(
                      constraints.maxWidth,
                    );
                    if (!canSplit) {
                      return Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        children: [
                          for (
                            var index = 0;
                            index < filtered.length;
                            index++
                          ) ...[
                            if (index > 0) const SizedBox(height: 8),
                            _NoticeCard(
                              notice: filtered[index],
                              isUnread:
                                  !(_receipts[filtered[index].notifyId]
                                          ?.isRead ??
                                      false),
                              onTap: () {
                                unawaited(_selectNotice(filtered[index]));
                                _openDetail(context, filtered[index].notifyId);
                              },
                            ),
                          ],
                        ],
                      );
                    }
                    return Row(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        SizedBox(
                          width: 340,
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.stretch,
                            children: [
                              for (
                                var index = 0;
                                index < filtered.length;
                                index++
                              ) ...[
                                if (index > 0) const SizedBox(height: 8),
                                _NoticeCard(
                                  notice: filtered[index],
                                  selected:
                                      activeNotice?.notifyId ==
                                      filtered[index].notifyId,
                                  isUnread:
                                      !(_receipts[filtered[index].notifyId]
                                              ?.isRead ??
                                          false),
                                  onTap:
                                      () => unawaited(
                                        _selectNotice(filtered[index]),
                                      ),
                                ),
                              ],
                            ],
                          ),
                        ),
                        const SizedBox(width: 16),
                        Expanded(
                          child:
                              activeNotice == null
                                  ? const AppEmptyState(
                                    title: 'Select a notice',
                                    message:
                                        'Choose a notice from the list to read it and view read receipts.',
                                    icon: Icons.mark_email_read_outlined,
                                  )
                                  : AnimatedSwitcher(
                                    duration: AyaMotion.durationOf(
                                      context,
                                      AyaMotion.state,
                                    ),
                                    child: _NoticeReadingPane(
                                      key: ValueKey<int>(activeNotice.notifyId),
                                      notice: activeNotice,
                                      pulse: _receipts[activeNotice.notifyId],
                                      canRemind: model.canCreateNotice,
                                      isReminding: _reminding,
                                      onAcknowledge:
                                          () => unawaited(
                                            _acknowledgeNotice(activeNotice),
                                          ),
                                      onRemindUnseen:
                                          () => unawaited(
                                            _remindUnseen(activeNotice),
                                          ),
                                    ),
                                  ),
                        ),
                      ],
                    );
                  },
                ),
            ],
          ),
        );
      },
    );
  }

  void _openDetail(BuildContext context, int noticeId) {
    unawaited(
      Navigator.of(
        context,
      ).pushNamed(AppRoutes.noticeDetail, arguments: noticeId),
    );
  }

  void _openComposer(BuildContext context, NoticesViewModel model) {
    unawaited(
      Navigator.of(context).pushNamed(AppRoutes.createNotice).then((created) {
        if (created == true && context.mounted) {
          unawaited(model.load());
        }
      }),
    );
  }
}

class _NoticeCard extends StatelessWidget {
  const _NoticeCard({
    required this.notice,
    required this.onTap,
    this.selected = false,
    this.isUnread = false,
  });

  final NoticeItem notice;
  final VoidCallback onTap;
  final bool selected;
  final bool isUnread;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    return Card(
      color:
          selected
              ? scheme.primaryContainer.withValues(alpha: 0.35)
              : scheme.surfaceContainerLow,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(14),
        side: BorderSide(
          color: selected ? scheme.primary : scheme.outlineVariant,
        ),
      ),
      clipBehavior: Clip.antiAlias,
      child: Semantics(
        button: true,
        selected: selected,
        label: '${isUnread ? 'Unread: ' : ''}${notice.title}',
        onTap: onTap,
        child: InkWell(
          onTap: onTap,
          child: Padding(
            padding: const EdgeInsets.all(14),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    if (isUnread) ...[
                      DecoratedBox(
                        decoration: BoxDecoration(
                          color: scheme.primary,
                          shape: BoxShape.circle,
                        ),
                        child: const SizedBox.square(dimension: 8),
                      ),
                      const SizedBox(width: 8),
                    ],
                    Expanded(
                      child: Text(
                        notice.title,
                        style: theme.textTheme.titleSmall?.copyWith(
                          fontWeight:
                              isUnread ? FontWeight.w700 : FontWeight.w600,
                        ),
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                      ),
                    ),
                    const SizedBox(width: 8),
                    AppStatusBadge(
                      label:
                          notice.isExpired
                              ? 'Expired'
                              : notice.targetType.label,
                      tone:
                          notice.isExpired
                              ? AppStatusTone.neutral
                              : AppStatusTone.primary,
                    ),
                  ],
                ),
                if (notice.description.isNotEmpty) ...[
                  const SizedBox(height: 6),
                  Text(
                    notice.description,
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                    style: theme.textTheme.bodySmall?.copyWith(
                      color: scheme.onSurfaceVariant,
                    ),
                  ),
                ],
                if (notice.expiresAt.isNotEmpty) ...[
                  const SizedBox(height: 6),
                  Text(
                    'Valid until ${notice.expiresAt.split('T').first}',
                    style: AppTheme.tabular(
                      theme.textTheme.labelSmall?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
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

class _NoticeReadingPane extends StatelessWidget {
  const _NoticeReadingPane({
    super.key,
    required this.notice,
    required this.pulse,
    required this.canRemind,
    required this.isReminding,
    required this.onAcknowledge,
    required this.onRemindUnseen,
  });

  final NoticeItem notice;
  final NoticeReceiptPulse? pulse;
  final bool canRemind;
  final bool isReminding;
  final VoidCallback onAcknowledge;
  final VoidCallback onRemindUnseen;

  Future<void> _copyWhatsAppSummary(BuildContext context) async {
    final summary = [
      '*${notice.title}*',
      if (notice.description.isNotEmpty) notice.description,
      if (notice.expiresAt.isNotEmpty)
        'Valid until ${notice.expiresAt.split('T').first}',
      '— Sent via Aya',
    ].join('\n');
    try {
      await Clipboard.setData(ClipboardData(text: summary));
      if (!context.mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('WhatsApp-ready summary copied')),
      );
    } catch (_) {
      if (!context.mounted) return;
      await showDialog<void>(
        context: context,
        builder:
            (dialogCtx) => AlertDialog(
              title: const Text('Copy for WhatsApp'),
              content: SelectableText(summary),
              actions: [
                TextButton(
                  onPressed: () => Navigator.of(dialogCtx).pop(),
                  child: const Text('Close'),
                ),
              ],
            ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final seenCount = pulse?.seenCount ?? 0;
    final total = pulse?.totalRecipients ?? 0;
    final isAck = pulse?.isAcknowledged ?? false;
    final ratio = total > 0 ? (seenCount / total).clamp(0.0, 1.0) : 0.0;

    return Material(
      color: scheme.surfaceContainerLow,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: BorderSide(color: scheme.outlineVariant),
      ),
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 720),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Row(
                children: [
                  AppStatusBadge(
                    label:
                        notice.isExpired ? 'Expired' : notice.targetType.label,
                    tone:
                        notice.isExpired
                            ? AppStatusTone.neutral
                            : AppStatusTone.primary,
                  ),
                  const SizedBox(width: 8),
                  if (notice.expiresAt.isNotEmpty)
                    Text(
                      'Valid until ${notice.expiresAt.split('T').first}',
                      style: AppTheme.tabular(
                        theme.textTheme.labelMedium?.copyWith(
                          color: scheme.onSurfaceVariant,
                        ),
                      ),
                    ),
                ],
              ),
              const SizedBox(height: 12),
              Text(
                notice.title,
                style: theme.textTheme.headlineSmall?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 16),
              Text(
                notice.description.isNotEmpty
                    ? notice.description
                    : 'No additional details provided for this notice.',
                style: theme.textTheme.bodyLarge,
              ),
              const SizedBox(height: 24),
              // B1-3 Read-Receipt Pulse bar
              Material(
                color: scheme.surface,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(12),
                  side: BorderSide(color: scheme.outlineVariant),
                ),
                child: Padding(
                  padding: const EdgeInsets.all(14),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      Row(
                        children: [
                          Icon(Icons.done_all, size: 18, color: scheme.primary),
                          const SizedBox(width: 8),
                          Expanded(
                            child: Text(
                              total > 0
                                  ? 'Read by $seenCount/$total recipients'
                                  : 'Read receipts load when opened',
                              style: AppTheme.tabular(
                                theme.textTheme.labelLarge?.copyWith(
                                  fontWeight: FontWeight.w600,
                                ),
                              ),
                            ),
                          ),
                          if (canRemind && total > seenCount)
                            FilledButton.tonal(
                              onPressed: isReminding ? null : onRemindUnseen,
                              child: Text(
                                isReminding ? 'Sending…' : 'Remind Unseen',
                              ),
                            ),
                        ],
                      ),
                      if (total > 0) ...[
                        const SizedBox(height: 8),
                        LinearProgressIndicator(
                          value: ratio,
                          semanticsLabel: 'Read receipts',
                          semanticsValue:
                              '$seenCount of $total recipients seen',
                        ),
                      ],
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 16),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: [
                  FilledButton.icon(
                    onPressed: isAck ? null : onAcknowledge,
                    icon: Icon(
                      isAck ? Icons.check_circle : Icons.verified_outlined,
                      size: 18,
                    ),
                    label: Text(isAck ? 'Acknowledged' : 'Acknowledge'),
                  ),
                  OutlinedButton.icon(
                    onPressed: () => unawaited(_copyWhatsAppSummary(context)),
                    icon: const Icon(Icons.share_outlined, size: 18),
                    label: const Text('Copy for WhatsApp'),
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
