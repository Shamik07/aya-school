import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';

/// Dedicated `Leave & Requests` view extracted from `campus_ops_view.dart`
/// with WhatsApp-style threaded timeline and privacy-gated `Counseling & Well-Being`.
class LeaveRequestsView extends StatefulWidget {
  const LeaveRequestsView({
    required this.authApi,
    this.embedded = false,
    super.key,
  });

  final AuthApi authApi;
  final bool embedded;

  @override
  State<LeaveRequestsView> createState() => _LeaveRequestsViewState();
}

class _LeaveRequestsViewState extends State<LeaveRequestsView> {
  String _filter = 'pending';
  int _selectedIdx = 0;

  late final List<_RequestRecord> _requests = <_RequestRecord>[
    const _RequestRecord(
      id: 1,
      title: 'Medical Leave — Asha Patel (8A)',
      requester: 'Meera Patel (Parent)',
      dates: 'Fri, 22 Dec 2026 • 1 day',
      status: 'pending',
      routeLabel: 'Goes to Class Teacher',
      note: 'Mild fever. Resting at home and will catch up on homework.',
      timeline: ['Submitted by Parent • 8:05 AM', 'Waiting for Class Teacher'],
    ),
    const _RequestRecord(
      id: 2,
      title: 'Geometry Kit Replenishment',
      requester: 'Kabir Sharma (Educator)',
      dates: 'Mon, 21 Dec 2026',
      status: 'approved',
      routeLabel: 'Goes to School Office',
      note: 'Need 6 compass sets for Grade 8B lab session.',
      timeline: [
        'Submitted by Educator • 9:10 AM',
        'Approved by Principal • 10:02 AM',
      ],
    ),
    const _RequestRecord(
      id: 3,
      title: 'Personal Leave — Riya Deshmukh',
      requester: 'Riya Deshmukh (Educator)',
      dates: 'Wed, 24 Dec 2026 • 1 day',
      status: 'pending',
      routeLabel: 'Goes to HR',
      note: 'Family commitment. Free-period substitute requested for P2.',
      timeline: ['Submitted by Educator • 7:45 AM', 'Sent to HR Review'],
    ),
  ];

  bool get _isApprover {
    final role = widget.authApi.currentSession?.activeContext.role;
    return role == AyaRole.teacher ||
        role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin;
  }

  Future<void> _openCounselingSheet(BuildContext context) async {
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Counseling & Well-Being',
      subtitle: 'Private support with your school Counselor',
      builder: (sheetCtx) {
        final theme = Theme.of(sheetCtx);
        final scheme = theme.colorScheme;
        return Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Material(
              color: scheme.primaryContainer.withValues(alpha: 0.4),
              borderRadius: BorderRadius.circular(12),
              child: const Padding(
                padding: EdgeInsets.all(14),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'Ms. Kavita Menon — School Counselor',
                      style: TextStyle(fontWeight: FontWeight.w700),
                    ),
                    SizedBox(height: 4),
                    Text('Office Hours: Mon–Fri, 9:00 AM – 3:00 PM • Room 108'),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 12),
            Text(
              'Who can see this?',
              style: theme.textTheme.titleSmall?.copyWith(
                fontWeight: FontWeight.w700,
              ),
            ),
            const SizedBox(height: 4),
            Text(
              'Notes shared with the Counselor stay private and are never shown in general notices or staff feeds. For students under 18, guardian consent and child-safety reporting rules apply. No AI chatbot is used on under-18 well-being requests.',
              style: theme.textTheme.bodySmall?.copyWith(
                color: scheme.onSurfaceVariant,
              ),
            ),
          ],
        );
      },
    );
  }

  Future<void> _openReportAbsenceSheet(BuildContext context) async {
    String reason = 'Sick';
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Report Absence',
      subtitle: 'Goes to Class Teacher before morning roll call',
      builder: (sheetCtx) {
        return StatefulBuilder(
          builder: (ctx, setSheetState) {
            return Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Wrap(
                  spacing: 8,
                  children: [
                    for (final option in const ['Sick', 'Family', 'Other'])
                      ChoiceChip(
                        label: Text(option),
                        selected: reason == option,
                        onSelected: (_) => setSheetState(() => reason = option),
                      ),
                  ],
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Send Absence Note',
                  icon: Icons.send_outlined,
                  expand: true,
                  onPressed: () {
                    Navigator.of(sheetCtx).pop();
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(
                        content: Text(
                          'Sent ($reason) — Class Teacher will see this before morning roll call.',
                        ),
                      ),
                    );
                  },
                ),
              ],
            );
          },
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final filtered =
        _requests
            .where((r) => _filter == 'all' || r.status == _filter)
            .toList();
    final selected =
        filtered.isNotEmpty
            ? filtered[_selectedIdx.clamp(0, filtered.length - 1)]
            : null;

    return AppPageScaffold(
      maxWidth: null,
      appBar:
          widget.embedded
              ? null
              : AppBar(title: const Text('Leave & Requests')),
      title: 'Leave & Requests',
      subtitle: 'Unified approval queue and threaded absence notes',
      actions: [
        OutlinedButton.icon(
          onPressed: () => _openCounselingSheet(context),
          icon: const Icon(Icons.favorite_outline, size: 16),
          label: const Text('Counselor'),
        ),
        AppButton(
          label: 'Report Absence',
          icon: Icons.event_busy_outlined,
          onPressed: () => _openReportAbsenceSheet(context),
        ),
      ],
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          AyaUnderlineTabs(
            horizontalPadding: 0,
            selectedKey: _filter,
            onSelected:
                (key) => setState(() {
                  _filter = key;
                  _selectedIdx = 0;
                }),
            tabs: [
              AyaUnderlineTab(
                key: 'pending',
                label: 'Pending',
                count:
                    _requests.where((r) => r.status == 'pending').isNotEmpty
                        ? _requests.where((r) => r.status == 'pending').length
                        : null,
              ),
              const AyaUnderlineTab(key: 'approved', label: 'Approved'),
              const AyaUnderlineTab(key: 'closed', label: 'Closed'),
              const AyaUnderlineTab(key: 'all', label: 'All'),
            ],
          ),
          const SizedBox(height: 16),
          if (filtered.isEmpty)
            const AppEmptyState(
              title: 'No requests in this view',
              message: 'Switch filter chips or submit a new absence note.',
              icon: Icons.inbox_outlined,
            )
          else
            LayoutBuilder(
              builder: (context, constraints) {
                final canSplit = AyaBreakpoints.canSplitDetail(
                  constraints.maxWidth,
                );
                final surfaces = AppTheme.surfaceOf(context);
                final listWidget = DecoratedBox(
                  decoration: BoxDecoration(
                    color: surfaces.card,
                    borderRadius: BorderRadius.circular(12),
                    border: Border.all(color: surfaces.cardBorder),
                    boxShadow: surfaces.cardShadows,
                  ),
                  child: ClipRRect(
                    borderRadius: BorderRadius.circular(12),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.stretch,
                      children: [
                        for (var i = 0; i < filtered.length; i++)
                          AyaScannableRow(
                            title: filtered[i].title,
                            subtitle:
                                '${filtered[i].requester} • ${filtered[i].dates}',
                            selected:
                                selected?.id == filtered[i].id && canSplit,
                            unread: filtered[i].status == 'pending',
                            showDivider: i < filtered.length - 1,
                            trailing: AppStatusBadge(
                              label: filtered[i].status.toUpperCase(),
                              tone:
                                  filtered[i].status == 'approved'
                                      ? AppStatusTone.positive
                                      : (filtered[i].status == 'pending'
                                          ? AppStatusTone.warning
                                          : AppStatusTone.neutral),
                            ),
                            onTap: () => setState(() => _selectedIdx = i),
                          ),
                      ],
                    ),
                  ),
                );

                final detailWidget =
                    selected == null
                        ? const SizedBox.shrink()
                        : AnimatedSwitcher(
                          duration: AyaMotion.durationOf(
                            context,
                            AyaMotion.state,
                          ),
                          child: Material(
                            key: ValueKey<int>(selected.id),
                            color: surfaces.card,
                            shape: RoundedRectangleBorder(
                              borderRadius: BorderRadius.circular(12),
                              side: BorderSide(color: surfaces.cardBorder),
                            ),
                            child: Padding(
                              padding: const EdgeInsets.all(20),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.stretch,
                                children: [
                                  Text(
                                    selected.title,
                                    style: theme.textTheme.titleLarge?.copyWith(
                                      fontWeight: FontWeight.w700,
                                    ),
                                  ),
                                  const SizedBox(height: 4),
                                  Text(
                                    '${selected.requester} • ${selected.dates} • ${selected.routeLabel}',
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      color: scheme.onSurfaceVariant,
                                    ),
                                  ),
                                  const SizedBox(height: 16),
                                  Text(
                                    selected.note,
                                    style: theme.textTheme.bodyMedium,
                                  ),
                                  const SizedBox(height: 16),
                                  const Divider(),
                                  const SizedBox(height: 8),
                                  Text(
                                    'Timeline',
                                    style: theme.textTheme.titleSmall?.copyWith(
                                      fontWeight: FontWeight.w700,
                                    ),
                                  ),
                                  const SizedBox(height: 8),
                                  for (final step in selected.timeline)
                                    Padding(
                                      padding: const EdgeInsets.only(bottom: 6),
                                      child: Row(
                                        children: [
                                          Icon(
                                            Icons.check_circle_outline,
                                            size: 16,
                                            color: scheme.primary,
                                          ),
                                          const SizedBox(width: 8),
                                          Expanded(child: Text(step)),
                                        ],
                                      ),
                                    ),
                                  if (_isApprover &&
                                      selected.status == 'pending') ...[
                                    const SizedBox(height: 16),
                                    Row(
                                      children: [
                                        FilledButton(
                                          onPressed: () {
                                            ScaffoldMessenger.of(
                                              context,
                                            ).showSnackBar(
                                              SnackBar(
                                                content: Text(
                                                  'Approved: ${selected.title}',
                                                ),
                                              ),
                                            );
                                          },
                                          child: const Text('Approve'),
                                        ),
                                        const SizedBox(width: 8),
                                        OutlinedButton(
                                          onPressed: () {
                                            ScaffoldMessenger.of(
                                              context,
                                            ).showSnackBar(
                                              SnackBar(
                                                content: Text(
                                                  'Declined with reason prompt: ${selected.title}',
                                                ),
                                              ),
                                            );
                                          },
                                          child: const Text('Decline'),
                                        ),
                                      ],
                                    ),
                                  ],
                                ],
                              ),
                            ),
                          ),
                        );

                if (!canSplit) {
                  return Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      listWidget,
                      const SizedBox(height: 16),
                      detailWidget,
                    ],
                  );
                }
                return Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    SizedBox(width: 340, child: listWidget),
                    const SizedBox(width: 16),
                    Expanded(child: detailWidget),
                  ],
                );
              },
            ),
        ],
      ),
    );
  }
}

class _RequestRecord {
  const _RequestRecord({
    required this.id,
    required this.title,
    required this.requester,
    required this.dates,
    required this.status,
    required this.routeLabel,
    required this.note,
    required this.timeline,
  });

  final int id;
  final String title;
  final String requester;
  final String dates;
  final String status;
  final String routeLabel;
  final String note;
  final List<String> timeline;
}
