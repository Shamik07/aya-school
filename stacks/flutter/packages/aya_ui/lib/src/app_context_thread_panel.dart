import 'package:flutter/material.dart';

import 'app_role_avatar.dart';
import 'app_role_palette.dart';
import 'app_states.dart';
import 'app_status_badge.dart';

/// Canonical 12 contextual thread channels unified under `ADR-P04` (`S4.1`).
enum AppThreadContextType {
  directGroup(
    wireValue: 'direct_group',
    label: 'Direct & Group Chat',
    icon: Icons.forum_outlined,
  ),
  lectureDoubt(
    wireValue: 'lecture_doubt',
    label: 'Lecture Doubts',
    icon: Icons.help_outline_rounded,
  ),
  liveSession(
    wireValue: 'live_session',
    label: 'Live Session Chat',
    icon: Icons.live_tv_outlined,
  ),
  enquiry(
    wireValue: 'enquiry',
    label: 'Enquiry Desk',
    icon: Icons.support_agent_outlined,
  ),
  club(wireValue: 'club', label: 'Club Thread', icon: Icons.groups_2_outlined),
  event(wireValue: 'event', label: 'Event Thread', icon: Icons.event_outlined),
  news(
    wireValue: 'news',
    label: 'Campus News Comments',
    icon: Icons.newspaper_outlined,
  ),
  discuss(
    wireValue: 'discuss',
    label: 'Forum Discussion',
    icon: Icons.poll_outlined,
  ),
  assignTask(
    wireValue: 'assign_task',
    label: 'Task Thread',
    icon: Icons.task_alt_outlined,
  ),
  projectPlan(
    wireValue: 'project_plan',
    label: 'Project Plan Thread',
    icon: Icons.account_tree_outlined,
  ),
  vacancy(
    wireValue: 'vacancy',
    label: 'Vacancy Enquiry',
    icon: Icons.work_outline_rounded,
  ),
  supportFounder(
    wireValue: 'support_founder',
    label: 'Support & Aya Helpdesk',
    icon: Icons.verified_user_outlined,
  );

  const AppThreadContextType({
    required this.wireValue,
    required this.label,
    required this.icon,
  });

  /// Canonical API wire segment in `/api/v1/threads/{context_type}/{context_id}/messages`.
  final String wireValue;

  /// Human-readable channel badge label.
  final String label;

  /// Semantic Material 3 icon for the channel badge and empty state.
  final IconData icon;

  /// Parses an API `context_type` wire string (or enum name/alias) into an
  /// [AppThreadContextType], defaulting to [AppThreadContextType.directGroup].
  static AppThreadContextType fromWire(String? raw) {
    if (raw == null) return AppThreadContextType.directGroup;
    final normalized = raw.trim().toLowerCase();
    if (normalized.isEmpty) return AppThreadContextType.directGroup;

    for (final value in AppThreadContextType.values) {
      if (value.wireValue == normalized ||
          value.name.toLowerCase() == normalized) {
        return value;
      }
    }

    return switch (normalized) {
      'chat' || 'direct' || 'group' => AppThreadContextType.directGroup,
      'doubt' || 'doubts' || 'lecture' => AppThreadContextType.lectureDoubt,
      'live' || 'session' => AppThreadContextType.liveSession,
      'enquiries' => AppThreadContextType.enquiry,
      'clubs' => AppThreadContextType.club,
      'events' => AppThreadContextType.event,
      'campus_news' || 'school_news' => AppThreadContextType.news,
      'forum' || 'poll' => AppThreadContextType.discuss,
      'assign' || 'task' => AppThreadContextType.assignTask,
      'plan' || 'project' => AppThreadContextType.projectPlan,
      'vacancies' || 'hiring' => AppThreadContextType.vacancy,
      'support' || 'founder' => AppThreadContextType.supportFounder,
      _ => AppThreadContextType.directGroup,
    };
  }
}

/// Immutable message item rendered inside [AppContextThreadPanel] (`S4.1`).
@immutable
class AppThreadMessageItem {
  const AppThreadMessageItem({
    required this.messageId,
    required this.senderName,
    required this.senderRoleLabel,
    required this.body,
    required this.timestampLabel,
    this.isMe = false,
    this.senderRole,
    this.senderAvatarUrl,
    this.attachmentLabel,
    this.onOpenAttachment,
  });

  final int messageId;
  final String senderName;
  final String senderRoleLabel;
  final String body;
  final String timestampLabel;
  final bool isMe;
  final AyaRoleThemeId? senderRole;
  final String? senderAvatarUrl;
  final String? attachmentLabel;
  final VoidCallback? onOpenAttachment;
}

/// Reusable Material 3 contextual messaging thread panel shared across all
/// 12 Aya chat and comment contexts (`S4.1` `ADR-P04`).
class AppContextThreadPanel extends StatefulWidget {
  const AppContextThreadPanel({
    required this.contextType,
    required this.title,
    this.subtitle,
    this.messages = const <AppThreadMessageItem>[],
    this.chatActive = true,
    this.canModerate = false,
    this.onToggleChatActive,
    this.onRefresh,
    this.isRefreshing = false,
    this.onSendMessage,
    this.isSending = false,
    this.onAttachFile,
    this.pendingAttachmentLabel,
    this.onClearPendingAttachment,
    this.activeComposerRole,
    this.activeComposerRoleLabel,
    this.composerHintText = 'Write a message...',
    this.pausedBannerText =
        'Messaging is paused by a moderator for this thread',
    this.emptyTitle = 'No messages yet',
    this.emptyMessage = 'Send the first message to start this conversation.',
    this.maxTimelineHeight,
    super.key,
  });

  /// One of the 12 unified thread context channels.
  final AppThreadContextType contextType;

  /// Thread subject or entity title.
  final String title;

  /// Optional secondary context caption (for example, class, club, or ticket ID).
  final String? subtitle;

  /// Chronological message items rendered in the thread timeline.
  final List<AppThreadMessageItem> messages;

  /// Child-safety & moderation switch (`false` pauses posting and shows banner).
  final bool chatActive;

  /// Whether moderator controls (`chatActive` toggle) should be exposed.
  final bool canModerate;

  /// Callback fired when a moderator toggles `chatActive`.
  final ValueChanged<bool>? onToggleChatActive;

  /// Optional `after_id` delta-sync refresh trigger.
  final VoidCallback? onRefresh;

  /// Whether a delta-sync refresh is currently in flight.
  final bool isRefreshing;

  /// Callback fired with trimmed message text when the user sends a message.
  final ValueChanged<String>? onSendMessage;

  /// Whether a message send request is currently in flight.
  final bool isSending;

  /// Optional callback to pick or attach a DMS file before sending.
  final VoidCallback? onAttachFile;

  /// Optional staged DMS attachment filename shown above the composer.
  final String? pendingAttachmentLabel;

  /// Optional callback to clear [pendingAttachmentLabel].
  final VoidCallback? onClearPendingAttachment;

  /// Active role used when the signed-in user posts a reply (for dual-role clarity).
  final AyaRoleThemeId? activeComposerRole;

  /// Optional display label override for the `"Replying as ..."` indicator.
  final String? activeComposerRoleLabel;

  /// Placeholder hint inside the composer `TextField`.
  final String composerHintText;

  /// Child-safety notice shown whenever [chatActive] is `false`.
  final String pausedBannerText;

  /// Heading shown when [messages] is empty.
  final String emptyTitle;

  /// Supporting prompt shown when [messages] is empty.
  final String emptyMessage;

  /// Optional max height constraint for the scrollable timeline when embedded
  /// inside an unbounded scroll parent.
  final double? maxTimelineHeight;

  @override
  State<AppContextThreadPanel> createState() => _AppContextThreadPanelState();
}

class _AppContextThreadPanelState extends State<AppContextThreadPanel> {
  late final TextEditingController _composerController;
  bool _hasDraftText = false;

  bool get _composerEnabled =>
      widget.chatActive && !widget.isSending && widget.onSendMessage != null;

  @override
  void initState() {
    super.initState();
    _composerController = TextEditingController();
    _composerController.addListener(_handleDraftChanged);
  }

  @override
  void dispose() {
    _composerController
      ..removeListener(_handleDraftChanged)
      ..dispose();
    super.dispose();
  }

  void _handleDraftChanged() {
    final nextHasText = _composerController.text.trim().isNotEmpty;
    if (nextHasText != _hasDraftText) {
      setState(() => _hasDraftText = nextHasText);
    }
  }

  void _handleSend() {
    if (!_composerEnabled) return;
    final trimmed = _composerController.text.trim();
    if (trimmed.isEmpty) return;
    widget.onSendMessage!(trimmed);
    _composerController.clear();
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final count = widget.messages.length;
    final countLabel = '$count ${count == 1 ? 'message' : 'messages'}';

    return LayoutBuilder(
      builder: (context, constraints) {
        final hasBoundedHeight = constraints.hasBoundedHeight;
        final timelineBody = _buildTimelineBody(theme, scheme);

        return Card(
          clipBehavior: Clip.antiAlias,
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              mainAxisSize:
                  hasBoundedHeight ? MainAxisSize.max : MainAxisSize.min,
              children: [
                _buildHeader(theme, scheme, countLabel),
                if (!widget.chatActive) ...[
                  const SizedBox(height: 12),
                  _buildPausedSafetyBanner(theme, scheme),
                ],
                const SizedBox(height: 12),
                const Divider(height: 1),
                const SizedBox(height: 12),
                if (hasBoundedHeight)
                  Expanded(
                    child: SingleChildScrollView(
                      key: const ValueKey<String>('aya_thread_timeline_scroll'),
                      child: timelineBody,
                    ),
                  )
                else if (widget.maxTimelineHeight != null)
                  ConstrainedBox(
                    constraints: BoxConstraints(
                      maxHeight: widget.maxTimelineHeight!,
                    ),
                    child: SingleChildScrollView(
                      key: const ValueKey<String>('aya_thread_timeline_scroll'),
                      child: timelineBody,
                    ),
                  )
                else
                  timelineBody,
                const SizedBox(height: 12),
                const Divider(height: 1),
                const SizedBox(height: 12),
                _buildComposer(theme, scheme),
              ],
            ),
          ),
        );
      },
    );
  }

  static String _cleanSubtitle(String raw) {
    final stripped = raw.replaceAll(RegExp(r'\s*•\s*after_id=\S+'), '').trim();
    return stripped;
  }

  Widget _buildHeader(ThemeData theme, ColorScheme scheme, String countLabel) {
    final cleanedSubtitle =
        widget.subtitle == null ? '' : _cleanSubtitle(widget.subtitle!);
    final hasSubtitle = cleanedSubtitle.isNotEmpty;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      mainAxisSize: MainAxisSize.min,
      children: [
        Wrap(
          spacing: 8,
          runSpacing: 8,
          crossAxisAlignment: WrapCrossAlignment.center,
          children: [
            AppStatusBadge(
              label: widget.contextType.label,
              tone: AppStatusTone.primary,
              icon: widget.contextType.icon,
            ),
            AppStatusBadge(
              label: countLabel,
              tone: AppStatusTone.neutral,
              icon: Icons.chat_bubble_outline_rounded,
            ),
            if (!widget.chatActive)
              const AppStatusBadge(
                label: 'Paused',
                tone: AppStatusTone.warning,
                icon: Icons.pause_circle_outline_rounded,
              ),
          ],
        ),
        const SizedBox(height: 12),
        Row(
          crossAxisAlignment: CrossAxisAlignment.center,
          children: [
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisSize: MainAxisSize.min,
                children: [
                  Text(
                    widget.title,
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                    style: theme.textTheme.titleMedium?.copyWith(
                      fontWeight: FontWeight.w700,
                      color: scheme.onSurface,
                    ),
                  ),
                  if (hasSubtitle) ...[
                    const SizedBox(height: 2),
                    Text(
                      cleanedSubtitle,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: theme.textTheme.bodySmall?.copyWith(
                        color: scheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ],
              ),
            ),
            if (widget.onRefresh != null) ...[
              const SizedBox(width: 8),
              IconButton(
                key: const ValueKey<String>('aya_thread_refresh_button'),
                tooltip: 'Sync latest messages',
                onPressed: widget.isRefreshing ? null : widget.onRefresh,
                icon:
                    widget.isRefreshing
                        ? const SizedBox.square(
                          dimension: 18,
                          child: CircularProgressIndicator(strokeWidth: 2),
                        )
                        : const Icon(Icons.sync_rounded),
              ),
            ],
          ],
        ),
        if (widget.canModerate) ...[
          const SizedBox(height: 12),
          DecoratedBox(
            decoration: BoxDecoration(
              color: scheme.surfaceContainerLow,
              borderRadius: BorderRadius.circular(12),
              border: Border.all(color: scheme.outlineVariant),
            ),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
              child: Row(
                children: [
                  Icon(
                    Icons.shield_outlined,
                    size: 18,
                    color: scheme.onSurfaceVariant,
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: Text(
                      widget.chatActive
                          ? 'Moderator: Thread replies active'
                          : 'Moderator: Thread replies paused',
                      maxLines: 2,
                      overflow: TextOverflow.ellipsis,
                      style: theme.textTheme.labelMedium?.copyWith(
                        color: scheme.onSurface,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ),
                  Switch(
                    key: const ValueKey<String>('aya_thread_moderate_switch'),
                    value: widget.chatActive,
                    onChanged: widget.onToggleChatActive,
                  ),
                ],
              ),
            ),
          ),
        ],
      ],
    );
  }

  Widget _buildPausedSafetyBanner(ThemeData theme, ColorScheme scheme) =>
      Semantics(
        liveRegion: true,
        child: DecoratedBox(
          key: const ValueKey<String>('aya_thread_paused_banner'),
          decoration: BoxDecoration(
            color: scheme.tertiaryContainer,
            borderRadius: BorderRadius.circular(12),
          ),
          child: Padding(
            padding: const EdgeInsets.all(12),
            child: Row(
              children: [
                Icon(
                  Icons.gpp_good_outlined,
                  size: 20,
                  color: scheme.onTertiaryContainer,
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: Text(
                    widget.pausedBannerText,
                    style: theme.textTheme.bodyMedium?.copyWith(
                      color: scheme.onTertiaryContainer,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
      );

  Widget _buildTimelineBody(ThemeData theme, ColorScheme scheme) {
    if (widget.messages.isEmpty) {
      return AppEmptyState(
        icon: widget.contextType.icon,
        title: widget.emptyTitle,
        message: widget.emptyMessage,
      );
    }

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      mainAxisSize: MainAxisSize.min,
      children: [
        for (var i = 0; i < widget.messages.length; i++) ...[
          if (i > 0) const SizedBox(height: 12),
          _ThreadMessageBubble(item: widget.messages[i]),
        ],
      ],
    );
  }

  Widget _buildComposer(ThemeData theme, ColorScheme scheme) {
    final hasPendingAttachment =
        widget.pendingAttachmentLabel != null &&
        widget.pendingAttachmentLabel!.trim().isNotEmpty;
    final canAttach =
        widget.chatActive && !widget.isSending && widget.onAttachFile != null;
    final canSend = _composerEnabled && _hasDraftText;
    final composerRoleLabel =
        (widget.activeComposerRoleLabel != null &&
                widget.activeComposerRoleLabel!.trim().isNotEmpty)
            ? widget.activeComposerRoleLabel!.trim()
            : widget.activeComposerRole?.chipLabel;
    final showReplyingAs =
        widget.chatActive &&
        widget.onSendMessage != null &&
        composerRoleLabel != null &&
        composerRoleLabel.isNotEmpty;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      mainAxisSize: MainAxisSize.min,
      children: [
        if (showReplyingAs) ...[
          Padding(
            key: const ValueKey<String>('aya_thread_replying_as'),
            padding: const EdgeInsets.only(bottom: 8),
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  'Replying as',
                  style: theme.textTheme.labelSmall?.copyWith(
                    color: scheme.onSurfaceVariant,
                  ),
                ),
                const SizedBox(width: 6),
                Flexible(
                  child: AppRoleChip(
                    role: widget.activeComposerRole,
                    roleKey: widget.activeComposerRoleLabel,
                    labelOverride: composerRoleLabel,
                  ),
                ),
              ],
            ),
          ),
        ],
        if (hasPendingAttachment) ...[
          Align(
            alignment: Alignment.centerLeft,
            child: InputChip(
              key: const ValueKey<String>('aya_thread_pending_attachment_chip'),
              avatar: const Icon(Icons.attach_file_rounded, size: 16),
              label: Text(
                widget.pendingAttachmentLabel!.trim(),
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
              ),
              onDeleted:
                  widget.chatActive ? widget.onClearPendingAttachment : null,
            ),
          ),
          const SizedBox(height: 8),
        ],
        Row(
          crossAxisAlignment: CrossAxisAlignment.end,
          children: [
            if (widget.onAttachFile != null) ...[
              IconButton(
                key: const ValueKey<String>('aya_thread_attach_button'),
                tooltip: 'Attach file',
                onPressed: canAttach ? widget.onAttachFile : null,
                icon: const Icon(Icons.attach_file_rounded),
              ),
              const SizedBox(width: 4),
            ],
            Expanded(
              child: TextField(
                key: const ValueKey<String>('aya_thread_composer_input'),
                controller: _composerController,
                enabled: widget.chatActive && !widget.isSending,
                minLines: 1,
                maxLines: 4,
                textInputAction: TextInputAction.send,
                onSubmitted: (_) => _handleSend(),
                decoration: InputDecoration(
                  hintText:
                      widget.chatActive
                          ? widget.composerHintText
                          : widget.pausedBannerText,
                  isDense: true,
                  contentPadding: const EdgeInsets.symmetric(
                    horizontal: 16,
                    vertical: 12,
                  ),
                ),
              ),
            ),
            const SizedBox(width: 8),
            SizedBox(
              height: 48,
              width: 48,
              child: IconButton.filled(
                key: const ValueKey<String>('aya_thread_send_button'),
                tooltip: 'Send message',
                onPressed: canSend ? _handleSend : null,
                icon:
                    widget.isSending
                        ? SizedBox.square(
                          dimension: 18,
                          child: CircularProgressIndicator(
                            strokeWidth: 2,
                            color: scheme.onPrimary,
                          ),
                        )
                        : const Icon(Icons.send_rounded, size: 20),
              ),
            ),
          ],
        ),
      ],
    );
  }
}

class _ThreadMessageBubble extends StatelessWidget {
  const _ThreadMessageBubble({required this.item});

  final AppThreadMessageItem item;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

    final bubbleBg =
        item.isMe ? scheme.primaryContainer : scheme.surfaceContainerHigh;
    final bubbleFg = item.isMe ? scheme.onPrimaryContainer : scheme.onSurface;
    final metaFg =
        item.isMe
            ? scheme.onPrimaryContainer.withValues(alpha: 0.84)
            : scheme.onSurfaceVariant;
    final trimmedRoleLabel = item.senderRoleLabel.trim();
    final showRoleChip = item.senderRole != null || trimmedRoleLabel.isNotEmpty;

    final borderRadius = BorderRadius.only(
      topLeft: const Radius.circular(16),
      topRight: const Radius.circular(16),
      bottomLeft: Radius.circular(item.isMe ? 16 : 4),
      bottomRight: Radius.circular(item.isMe ? 4 : 16),
    );

    final hasAttachment =
        item.attachmentLabel != null && item.attachmentLabel!.trim().isNotEmpty;

    final bubble = DecoratedBox(
      key: ValueKey<String>('aya_thread_bubble_${item.messageId}'),
      decoration: BoxDecoration(
        color: bubbleBg,
        borderRadius: borderRadius,
        border: item.isMe ? null : Border.all(color: scheme.outlineVariant),
      ),
      child: Padding(
        padding: const EdgeInsets.all(12),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          mainAxisSize: MainAxisSize.min,
          children: [
            Wrap(
              spacing: 8,
              runSpacing: 4,
              crossAxisAlignment: WrapCrossAlignment.center,
              children: [
                Text(
                  item.senderName,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: theme.textTheme.labelLarge?.copyWith(
                    color: bubbleFg,
                    fontWeight: FontWeight.w700,
                  ),
                ),
                if (showRoleChip)
                  AppRoleChip(
                    role: item.senderRole,
                    roleKey: trimmedRoleLabel,
                    labelOverride:
                        trimmedRoleLabel.isNotEmpty ? trimmedRoleLabel : null,
                  ),
                Text(
                  item.timestampLabel,
                  style: theme.textTheme.labelSmall?.copyWith(color: metaFg),
                ),
              ],
            ),
            const SizedBox(height: 8),
            Text(
              item.body,
              style: theme.textTheme.bodyMedium?.copyWith(
                color: bubbleFg,
                height: 1.4,
              ),
            ),
            if (hasAttachment) ...[
              const SizedBox(height: 8),
              Material(
                color:
                    item.isMe
                        ? scheme.surfaceContainerLowest
                        : scheme.secondaryContainer,
                borderRadius: BorderRadius.circular(12),
                clipBehavior: Clip.antiAlias,
                child: InkWell(
                  key: ValueKey<String>(
                    'aya_thread_attachment_${item.messageId}',
                  ),
                  borderRadius: BorderRadius.circular(12),
                  onTap: item.onOpenAttachment,
                  child: Padding(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 10,
                      vertical: 8,
                    ),
                    child: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Icon(
                          Icons.attach_file_rounded,
                          size: 16,
                          color:
                              item.isMe
                                  ? scheme.onSurface
                                  : scheme.onSecondaryContainer,
                        ),
                        const SizedBox(width: 6),
                        Flexible(
                          child: Text(
                            item.attachmentLabel!.trim(),
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                            style: theme.textTheme.labelMedium?.copyWith(
                              color:
                                  item.isMe
                                      ? scheme.onSurface
                                      : scheme.onSecondaryContainer,
                              fontWeight: FontWeight.w600,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ],
          ],
        ),
      ),
    );

    return Align(
      alignment: item.isMe ? Alignment.centerRight : Alignment.centerLeft,
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 560),
        child:
            item.isMe
                ? bubble
                : Row(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Padding(
                      padding: const EdgeInsets.only(top: 2),
                      child: AppRoleAvatar(
                        name: item.senderName,
                        role: item.senderRole,
                        roleKey: trimmedRoleLabel,
                        imageUrl: item.senderAvatarUrl,
                        radius: 14,
                      ),
                    ),
                    const SizedBox(width: 8),
                    Flexible(child: bubble),
                  ],
                ),
      ),
    );
  }
}
