import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../app/routes.dart';
import '../../core/learning/learning_engine_models.dart';
import 'learning_hub_view_model.dart';

/// Opens the 2-Pane In-App Live Classroom Stage (`S2.6`).
Future<void> showLiveClassroomStageSheet({
  required BuildContext context,
  required LiveClassroomSession session,
  required LearningHubViewModel model,
}) {
  return AppAdaptiveSheet.show<void>(
    context: context,
    title: 'Live Classroom • ${session.title}',
    subtitle:
        '${session.subjectTitle} • ${session.divName} • ${session.providerLabel}',
    maxDialogWidth: 920,
    builder:
        (_) => _LiveClassroomStageContent(
          rootContext: context,
          initialSession: session,
          model: model,
        ),
  );
}

class _LiveClassroomStageContent extends StatefulWidget {
  const _LiveClassroomStageContent({
    required this.rootContext,
    required this.initialSession,
    required this.model,
  });

  final BuildContext rootContext;
  final LiveClassroomSession initialSession;
  final LearningHubViewModel model;

  @override
  State<_LiveClassroomStageContent> createState() =>
      _LiveClassroomStageContentState();
}

class _LiveClassroomStageContentState
    extends State<_LiveClassroomStageContent> {
  final _msgCtrl = TextEditingController();
  late LiveClassroomSession _session;
  LiveKitTokenBundle? _tokenBundle;
  List<SessionChatMessage> _messages = const <SessionChatMessage>[];
  bool _chatActive = false;
  bool _loading = true;
  bool _sending = false;
  bool _micEnabled = true;
  bool _camEnabled = false;

  @override
  void initState() {
    super.initState();
    _session = widget.initialSession;
    _chatActive = _session.chatActive && !_session.isClosed;
    unawaited(_joinAndLoad());
  }

  @override
  void dispose() {
    _msgCtrl.dispose();
    super.dispose();
  }

  Future<void> _joinAndLoad() async {
    final token = await widget.model.mintLiveKitToken(_session.sessionId);
    final feed = await widget.model.loadSessionChat(_session.sessionId);
    if (!mounted) return;
    setState(() {
      _tokenBundle = token;
      if (feed != null) {
        _chatActive = feed.chatActive && !feed.isClosed;
        _messages = feed.messages;
      }
      _loading = false;
    });
  }

  Future<void> _toggleTeacherChatLock(bool unlocked) async {
    final updated = await widget.model.updateSessionSettings(
      _session.sessionId,
      chatActive: unlocked,
    );
    if (!mounted || updated == null) return;
    setState(() {
      _session = updated;
      _chatActive = updated.chatActive && !updated.isClosed;
    });
  }

  Future<void> _openPostClassPulseSheet(BuildContext context) async {
    String? choice;
    await AppAdaptiveSheet.show<void>(
      context: context,
      title: "Did today's lesson click?",
      subtitle: _session.title,
      builder: (sheetCtx) {
        return StatefulBuilder(
          builder: (ctx, setSheetState) {
            return Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Row(
                  children: [
                    Expanded(
                      child: Semantics(
                        selected: choice == 'got_it',
                        child: OutlinedButton.icon(
                          style: OutlinedButton.styleFrom(
                            minimumSize: const Size(48, 52),
                          ),
                          onPressed:
                              () => setSheetState(() => choice = 'got_it'),
                          icon: Icon(
                            choice == 'got_it'
                                ? Icons.check_circle
                                : Icons.thumb_up_outlined,
                          ),
                          label: const Text('Got it'),
                        ),
                      ),
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Semantics(
                        selected: choice == 'need_help',
                        child: OutlinedButton.icon(
                          style: OutlinedButton.styleFrom(
                            minimumSize: const Size(48, 52),
                          ),
                          onPressed:
                              () => setSheetState(() => choice = 'need_help'),
                          icon: Icon(
                            choice == 'need_help'
                                ? Icons.help
                                : Icons.help_outline,
                          ),
                          label: const Text('Need help'),
                        ),
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                AppButton(
                  label: 'Send Pulse',
                  expand: true,
                  onPressed:
                      choice == null
                          ? null
                          : () async {
                            if (choice == 'need_help') {
                              Navigator.of(sheetCtx).pop();
                              if (mounted) {
                                Navigator.of(context).pop();
                              }
                              if (widget.rootContext.mounted) {
                                unawaited(
                                  Navigator.of(
                                    widget.rootContext,
                                  ).pushNamed(AppRoutes.feedback),
                                );
                                ScaffoldMessenger.of(
                                  widget.rootContext,
                                ).showSnackBar(
                                  const SnackBar(
                                    content: Text(
                                      'Opened Doubts so you can privately message your teacher.',
                                    ),
                                  ),
                                );
                              }
                              return;
                            }
                            if (!_chatActive) {
                              if (!sheetCtx.mounted) return;
                              Navigator.of(sheetCtx).pop();
                              if (context.mounted) {
                                ScaffoldMessenger.of(context).showSnackBar(
                                  const SnackBar(
                                    content: Text(
                                      'Thanks! Your check-in was noted.',
                                    ),
                                  ),
                                );
                              }
                              return;
                            }
                            final posted = await widget.model
                                .postSessionChatMessage(
                                  _session.sessionId,
                                  'Post-class pulse: Got it',
                                );
                            if (!sheetCtx.mounted) return;
                            Navigator.of(sheetCtx).pop();
                            if (context.mounted) {
                              ScaffoldMessenger.of(context).showSnackBar(
                                SnackBar(
                                  content: Text(
                                    posted != null
                                        ? 'Check-in sent to your class.'
                                        : 'Could not send your check-in right now. Please try again.',
                                  ),
                                ),
                              );
                            }
                          },
                ),
              ],
            );
          },
        );
      },
    );
  }

  Future<void> _sendMessage() async {
    final text = _msgCtrl.text.trim();
    if (text.isEmpty || !_chatActive || _sending) return;
    setState(() => _sending = true);
    final posted = await widget.model.postSessionChatMessage(
      _session.sessionId,
      text,
    );
    if (!mounted) return;
    setState(() {
      _sending = false;
      if (posted != null) {
        _messages = <SessionChatMessage>[..._messages, posted];
        _msgCtrl.clear();
      }
    });
  }

  Future<void> _launchExternalMeeting() async {
    final url = _tokenBundle?.externalMeetingUrl ?? _session.externalMeetingUrl;
    if (url == null || url.trim().isEmpty) return;
    final uri = Uri.tryParse(url.trim());
    if (uri == null ||
        uri.scheme.toLowerCase() != 'https' ||
        uri.host.isEmpty) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text('Only secure https:// meeting links are allowed.'),
          ),
        );
      }
      return;
    }
    await launchUrl(uri, mode: LaunchMode.externalApplication);
  }

  @override
  Widget build(BuildContext context) {
    if (_loading) {
      return const Padding(
        padding: EdgeInsets.symmetric(vertical: 24),
        child: AppSkeletonList(label: 'Connecting to Live Classroom'),
      );
    }

    return LayoutBuilder(
      builder: (context, constraints) {
        final isTwoPane = constraints.maxWidth >= AyaBreakpoints.splitDetailMin;
        final stagePane = _buildStagePane(context);
        final chatPane = _buildChatPane(context);

        if (isTwoPane) {
          return Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(flex: 3, child: stagePane),
              const SizedBox(width: 16),
              Expanded(flex: 2, child: chatPane),
            ],
          );
        }

        return Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [stagePane, const SizedBox(height: 16), chatPane],
        );
      },
    );
  }

  Widget _buildStagePane(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final token = _tokenBundle;
    final externalUrl =
        token?.externalMeetingUrl ?? _session.externalMeetingUrl;

    return Material(
      color: scheme.surfaceContainerLow,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: BorderSide(color: scheme.outlineVariant),
      ),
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
                AppStatusBadge(
                  label: token != null ? 'Live Classroom' : 'External Meeting',
                  tone:
                      token != null
                          ? AppStatusTone.primary
                          : AppStatusTone.warning,
                  icon: Icons.videocam_outlined,
                ),
                if (token?.sandboxMode == true)
                  const AppStatusBadge(
                    label: 'Preview Mode',
                    tone: AppStatusTone.neutral,
                  ),
              ],
            ),
            const SizedBox(height: 16),
            DecoratedBox(
              decoration: BoxDecoration(
                color: scheme.inverseSurface,
                borderRadius: BorderRadius.circular(12),
              ),
              child: Padding(
                padding: const EdgeInsets.all(20),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        AppRoleAvatar(
                          name: token?.participantName ?? _session.title,
                          roleKey: token?.participantRole,
                          radius: 18,
                          brightness: ThemeData.estimateBrightnessForColor(
                            scheme.inverseSurface,
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                token?.participantName ?? _session.title,
                                style: theme.textTheme.titleMedium?.copyWith(
                                  color: scheme.onInverseSurface,
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                              Text(
                                token != null
                                    ? 'Classroom session active'
                                    : 'Open the external meeting link below to join',
                                style: theme.textTheme.bodySmall?.copyWith(
                                  color: scheme.onInverseSurface,
                                ),
                              ),
                            ],
                          ),
                        ),
                      ],
                    ),
                    if (token != null) ...[
                      const SizedBox(height: 16),
                      Wrap(
                        spacing: 8,
                        runSpacing: 8,
                        children: [
                          if (token.grants.canPublish)
                            const AppStatusBadge(
                              label: 'Can Present',
                              tone: AppStatusTone.primary,
                            ),
                          if (token.grants.canSubscribe)
                            const AppStatusBadge(
                              label: 'Audio & Video',
                              tone: AppStatusTone.primary,
                            ),
                          if (token.roomAdmin)
                            const AppStatusBadge(
                              label: 'Host',
                              tone: AppStatusTone.primary,
                            ),
                        ],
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
                FilterChip(
                  avatar: Icon(
                    _micEnabled ? Icons.mic : Icons.mic_off,
                    size: 16,
                  ),
                  label: Text(_micEnabled ? 'Mic On' : 'Mic Muted'),
                  selected: _micEnabled,
                  onSelected: (v) => setState(() => _micEnabled = v),
                ),
                FilterChip(
                  avatar: Icon(
                    _camEnabled ? Icons.videocam : Icons.videocam_off,
                    size: 16,
                  ),
                  label: Text(_camEnabled ? 'Stage Video On' : 'Audio Only'),
                  selected: _camEnabled,
                  onSelected: (v) => setState(() => _camEnabled = v),
                ),
                if (externalUrl != null && externalUrl.trim().isNotEmpty)
                  OutlinedButton.icon(
                    onPressed: () => unawaited(_launchExternalMeeting()),
                    icon: const Icon(Icons.open_in_new, size: 16),
                    label: Text('Open ${_session.providerLabel}'),
                  ),
                if (widget.model.canWriteAcademic)
                  OutlinedButton.icon(
                    onPressed: () {
                      Navigator.of(context).pop();
                      if (widget.rootContext.mounted) {
                        Navigator.of(
                          widget.rootContext,
                        ).pushNamed(AppRoutes.schoolOps);
                      }
                    },
                    icon: const Icon(Icons.fact_check_outlined, size: 16),
                    label: const Text('Period Roll-Call'),
                  ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildChatPane(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    return Material(
      color: scheme.surfaceContainerLow,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: BorderSide(color: scheme.outlineVariant),
      ),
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
                  'Live Session Chat',
                  style: theme.textTheme.titleSmall?.copyWith(
                    fontWeight: FontWeight.w700,
                  ),
                ),
                AppStatusBadge(
                  label: _chatActive ? 'Chat Active' : 'Locked (Child Safety)',
                  tone:
                      _chatActive
                          ? AppStatusTone.primary
                          : AppStatusTone.warning,
                  icon:
                      _chatActive
                          ? Icons.lock_open_outlined
                          : Icons.lock_outline,
                ),
              ],
            ),
            if (_tokenBundle?.roomAdmin ?? widget.model.canWriteAcademic) ...[
              const SizedBox(height: 6),
              Row(
                children: [
                  Expanded(
                    child: SwitchListTile.adaptive(
                      contentPadding: EdgeInsets.zero,
                      title: const Text('Allow Student Session Chat'),
                      value: _chatActive,
                      onChanged: (v) => unawaited(_toggleTeacherChatLock(v)),
                    ),
                  ),
                  IconButton(
                    tooltip: 'Mute chat now',
                    onPressed:
                        _chatActive
                            ? () => unawaited(_toggleTeacherChatLock(false))
                            : null,
                    icon: const Icon(Icons.volume_off_outlined, size: 18),
                  ),
                  IconButton(
                    tooltip: 'Report safety concern',
                    onPressed: () {
                      unawaited(
                        showDialog<void>(
                          context: context,
                          builder:
                              (ctx) => AlertDialog(
                                title: const Text('Report Safety Concern'),
                                content: const Text(
                                  'Pause student chat above to prevent further messages, then contact your School Admin directly to log a formal incident report.',
                                ),
                                actions: [
                                  TextButton(
                                    onPressed: () => Navigator.of(ctx).pop(),
                                    child: const Text('Close'),
                                  ),
                                ],
                              ),
                        ),
                      );
                    },
                    icon: const Icon(Icons.flag_outlined, size: 18),
                  ),
                ],
              ),
            ],
            if (!_chatActive && !widget.model.canWriteAcademic) ...[
              const SizedBox(height: 8),
              OutlinedButton.icon(
                onPressed: () {
                  Navigator.of(context).pop();
                  if (widget.rootContext.mounted) {
                    Navigator.of(
                      widget.rootContext,
                    ).pushNamed(AppRoutes.feedback);
                  }
                },
                icon: const Icon(Icons.lock_person_outlined, size: 16),
                label: const Text('Send a Private Doubt to Teacher'),
              ),
            ],
            const Divider(),
            if (_messages.isEmpty)
              Padding(
                padding: const EdgeInsets.symmetric(vertical: 12),
                child: Text(
                  'No classroom messages posted yet.',
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: scheme.onSurfaceVariant,
                  ),
                ),
              )
            else
              ConstrainedBox(
                constraints: BoxConstraints(
                  maxHeight: (MediaQuery.sizeOf(context).height * 0.35).clamp(
                    240.0,
                    420.0,
                  ),
                ),
                child: SingleChildScrollView(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      for (final msg in _messages) ...[
                        DecoratedBox(
                          decoration: BoxDecoration(
                            color: scheme.surface,
                            borderRadius: BorderRadius.circular(10),
                            border: Border.all(color: scheme.outlineVariant),
                          ),
                          child: Padding(
                            padding: const EdgeInsets.all(10),
                            child: Row(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                AppRoleAvatar(
                                  name: msg.senderName,
                                  roleKey: msg.senderRole,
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
                                            msg.senderName,
                                            style: theme.textTheme.labelSmall
                                                ?.copyWith(
                                                  color: scheme.primary,
                                                  fontWeight: FontWeight.w700,
                                                ),
                                          ),
                                          AppRoleChip(roleKey: msg.senderRole),
                                        ],
                                      ),
                                      const SizedBox(height: 4),
                                      Text(
                                        msg.message,
                                        style: theme.textTheme.bodyMedium,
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
                    ],
                  ),
                ),
              ),
            const SizedBox(height: 8),
            if (!_chatActive)
              Semantics(
                container: true,
                liveRegion: true,
                child: DecoratedBox(
                  decoration: BoxDecoration(
                    color: scheme.tertiaryContainer,
                    borderRadius: BorderRadius.circular(10),
                  ),
                  child: Padding(
                    padding: const EdgeInsets.all(10),
                    child: Text(
                      'Live classroom chat is locked by the teacher for child safety.',
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: scheme.onTertiaryContainer,
                      ),
                    ),
                  ),
                ),
              )
            else
              Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  AppTextField(
                    label: 'Session Chat Message',
                    controller: _msgCtrl,
                    onSubmitted: (_) => unawaited(_sendMessage()),
                  ),
                  const SizedBox(height: 8),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    alignment: WrapAlignment.end,
                    children: [
                      OutlinedButton.icon(
                        onPressed: () => _openPostClassPulseSheet(context),
                        icon: const Icon(Icons.thumb_up_outlined, size: 16),
                        label: const Text('End & Pulse'),
                      ),
                      AppButton(
                        label: 'Send',
                        icon: Icons.send_outlined,
                        isBusy: _sending,
                        onPressed: () => unawaited(_sendMessage()),
                      ),
                    ],
                  ),
                ],
              ),
          ],
        ),
      ),
    );
  }
}
