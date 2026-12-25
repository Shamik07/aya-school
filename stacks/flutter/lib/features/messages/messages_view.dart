import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/role_labels.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/dms/mock_dms_api.dart';
import '../../core/social_messaging/mock_social_messaging_api.dart';
import '../../core/social_messaging/social_messaging_api.dart';
import '../../core/social_messaging/social_messaging_models.dart';
import '../dms/dms_inline_preview.dart';
import 'messages_view_model.dart';

/// Stage 4 (`S4.1`) Shared Self-Hosted 12-Context Material 3 Messaging Hub.
class MessagesView extends StatefulWidget {
  const MessagesView({
    required this.authApi,
    this.socialMessagingApi,
    this.dmsApi,
    this.filePicker,
    this.fileDownloader,
    this.initialContextFilter,
    this.diagnostics = const NoopDiagnostics(),
    this.embedded = false,
    super.key,
  });

  final AuthApi authApi;
  final SocialMessagingApi? socialMessagingApi;
  final DmsApi? dmsApi;
  final FilePickerAdapter? filePicker;
  final FileDownloadAdapter? fileDownloader;
  final AppThreadContextType? initialContextFilter;
  final Diagnostics diagnostics;
  final bool embedded;

  static String filterChipLabel(AppThreadContextType type) => switch (type) {
    AppThreadContextType.directGroup => 'Direct & Group Chat',
    AppThreadContextType.lectureDoubt => 'Lecture Doubts',
    AppThreadContextType.liveSession => 'Live Sessions',
    AppThreadContextType.enquiry => 'Admissions Enquiries',
    AppThreadContextType.club => 'Clubs',
    AppThreadContextType.event => 'Events',
    AppThreadContextType.news => 'Campus News',
    AppThreadContextType.discuss => 'Discussion Polls',
    AppThreadContextType.assignTask => 'Staff Tasks',
    AppThreadContextType.projectPlan => 'Project Plans',
    AppThreadContextType.vacancy => 'Hiring Vacancies',
    AppThreadContextType.supportFounder => 'Aya Support',
  };

  @override
  State<MessagesView> createState() => _MessagesViewState();
}

class _MessagesViewState extends State<MessagesView> {
  late final SocialMessagingApi _socialApi =
      widget.socialMessagingApi ??
      MockSocialMessagingApi(authApi: widget.authApi);
  late final DmsApi _dmsApi =
      widget.dmsApi ?? MockDmsApi(authApi: widget.authApi);
  late final FilePickerAdapter _filePicker =
      widget.filePicker ?? MemoryFilePickerAdapter();
  late final FileDownloadAdapter _fileDownloader =
      widget.fileDownloader ?? MemoryFileDownloadAdapter();

  final TextEditingController _searchCtrl = TextEditingController();

  @override
  void dispose() {
    _searchCtrl.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ViewModelBuilder<MessagesViewModel>.reactive(
      viewModelBuilder:
          () => MessagesViewModel(
            authApi: widget.authApi,
            socialMessagingApi: _socialApi,
            dmsApi: _dmsApi,
            filePicker: _filePicker,
            diagnostics: widget.diagnostics,
            initialContextFilter: widget.initialContextFilter,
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
        final body = LayoutBuilder(
          builder: (context, constraints) {
            final isWide = constraints.maxWidth >= 720;
            final autoSelectOnWide =
                constraints.maxWidth >= AppMasterDetailScaffold.splitBreakpoint;
            final content = Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                _buildTopHeader(context, model, isWide: isWide),
                _buildContextFilterStrip(
                  context,
                  model,
                  isWide: isWide,
                  autoSelectOnWide: autoSelectOnWide,
                ),
                if (model.errorMessage != null)
                  Padding(
                    padding: const EdgeInsets.fromLTRB(16, 8, 16, 0),
                    child: _buildInlineNotice(
                      context,
                      message: model.errorMessage!,
                      isError: true,
                    ),
                  ),
                Expanded(child: _buildWorkspace(context, model)),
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
            title: const Text('Campus Messaging Hub'),
            actions: [
              IconButton(
                tooltip: 'Refresh threads',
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
    MessagesViewModel model, {
    required bool isWide,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;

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
        child: Wrap(
          alignment: WrapAlignment.spaceBetween,
          crossAxisAlignment: WrapCrossAlignment.center,
          spacing: 12,
          runSpacing: 12,
          children: [
            Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              mainAxisSize: MainAxisSize.min,
              children: [
                if (widget.embedded) ...[
                  Text(
                    'Messages',
                    style: theme.textTheme.titleLarge?.copyWith(
                      fontWeight: FontWeight.w700,
                      color: scheme.onSurface,
                    ),
                  ),
                  const SizedBox(height: 4),
                ],
                Text(
                  'Conversations across classes, clubs, events, and school desks',
                  style: theme.textTheme.bodyMedium?.copyWith(
                    color: scheme.onSurfaceVariant,
                  ),
                ),
              ],
            ),
            if (model.canCreateThreads)
              AppButton(
                key: const ValueKey<String>('new_chat_thread_btn'),
                label: 'New chat',
                icon: Icons.add_comment_outlined,
                onPressed:
                    model.submittingThread
                        ? null
                        : () => unawaited(_openNewThreadSheet(context, model)),
              ),
          ],
        ),
      ),
    );
  }

  Widget _buildContextFilterStrip(
    BuildContext context,
    MessagesViewModel model, {
    required bool isWide,
    required bool autoSelectOnWide,
  }) {
    final scheme = Theme.of(context).colorScheme;
    final chips = <Widget>[
      ChoiceChip(
        key: const ValueKey<String>('messages_context_chip_all'),
        visualDensity: VisualDensity.standard,
        materialTapTargetSize: MaterialTapTargetSize.padded,
        label: const Text('All'),
        selected: model.activeContextFilter == null,
        onSelected:
            (_) => unawaited(
              model.setContextFilter(null, autoSelectOnWide: autoSelectOnWide),
            ),
      ),
      for (final type in model.visibleContextTypes)
        ChoiceChip(
          key: ValueKey<String>('messages_context_chip_${type.wireValue}'),
          visualDensity: VisualDensity.standard,
          materialTapTargetSize: MaterialTapTargetSize.padded,
          avatar: Icon(type.icon, size: 16),
          label: Text(MessagesView.filterChipLabel(type)),
          selected: model.activeContextFilter == type,
          onSelected:
              (_) => unawaited(
                model.setContextFilter(
                  type,
                  autoSelectOnWide: autoSelectOnWide,
                ),
              ),
        ),
    ];

    return DecoratedBox(
      decoration: BoxDecoration(
        color: scheme.surfaceContainerLow,
        border: Border(bottom: BorderSide(color: scheme.outlineVariant)),
      ),
      child: SingleChildScrollView(
        scrollDirection: Axis.horizontal,
        padding: EdgeInsets.symmetric(
          horizontal: isWide ? 24 : 16,
          vertical: 8,
        ),
        child: Row(
          children: [
            for (var i = 0; i < chips.length; i++) ...[
              if (i > 0) const SizedBox(width: 8),
              chips[i],
            ],
          ],
        ),
      ),
    );
  }

  Widget _buildWorkspace(BuildContext context, MessagesViewModel model) {
    final selected = model.selectedThread;
    return AppMasterDetailScaffold(
      masterWidth: 384,
      hasSelection: selected != null,
      onClearSelection: model.clearSelection,
      detailTitle: selected?.title,
      emptyDetailIcon: Icons.forum_outlined,
      emptyDetailTitle: 'Select a conversation thread',
      emptyDetailMessage:
          'Choose any contextual channel on the left to read replies, attach files, or moderate child-safe chat.',
      master: _buildMasterList(context, model),
      detail:
          selected == null
              ? null
              : _buildThreadDetail(context, model, selected),
    );
  }

  Widget _buildMasterList(BuildContext context, MessagesViewModel model) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final threads = model.filteredThreads;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 12, 16, 8),
          child: SearchBar(
            key: const ValueKey<String>('messages_search_bar'),
            controller: _searchCtrl,
            hintText: 'Search threads or previews...',
            leading: const Icon(Icons.search),
            elevation: const WidgetStatePropertyAll<double>(0),
            onChanged: model.setSearchQuery,
          ),
        ),
        const Divider(height: 1),
        Expanded(
          child:
              model.isBusy
                  ? const Padding(
                    padding: EdgeInsets.all(16),
                    child: AppSkeletonList(label: 'Loading campus threads'),
                  )
                  : model.filterRoleNotice != null
                  ? AppEmptyState(
                    icon: Icons.lock_outline_rounded,
                    title: 'Staff & Faculty Context',
                    message: model.filterRoleNotice!,
                  )
                  : threads.isEmpty
                  ? AppEmptyState(
                    icon: Icons.chat_bubble_outline_rounded,
                    title: 'No threads in this channel',
                    message:
                        'Start a new conversation or switch context chips above.',
                    action:
                        model.canCreateThreads
                            ? AppButton(
                              label: 'New Chat Thread',
                              icon: Icons.add_comment_outlined,
                              onPressed:
                                  () => unawaited(
                                    _openNewThreadSheet(context, model),
                                  ),
                            )
                            : null,
                  )
                  : ListView.separated(
                    padding: const EdgeInsets.all(12),
                    itemCount: threads.length,
                    separatorBuilder: (_, _) => const SizedBox(height: 8),
                    itemBuilder: (context, index) {
                      final thread = threads[index];
                      final isSelected =
                          model.selectedThread?.contextType ==
                              thread.contextType &&
                          model.selectedThread?.contextId == thread.contextId;
                      return Card(
                        key: ValueKey<String>(
                          'thread_tile_${thread.contextType.wireValue}_${thread.contextId}',
                        ),
                        color:
                            isSelected
                                ? scheme.secondaryContainer
                                : scheme.surfaceContainerLow,
                        clipBehavior: Clip.antiAlias,
                        child: InkWell(
                          onTap: () => unawaited(model.selectThread(thread)),
                          child: Padding(
                            padding: const EdgeInsets.all(12),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Wrap(
                                  spacing: 8,
                                  runSpacing: 4,
                                  crossAxisAlignment: WrapCrossAlignment.center,
                                  children: [
                                    AppStatusBadge(
                                      label: MessagesView.filterChipLabel(
                                        thread.contextType,
                                      ),
                                      icon: thread.contextType.icon,
                                      tone: AppStatusTone.primary,
                                    ),
                                    AppStatusBadge(
                                      label: '${thread.messageCount}',
                                      icon: Icons.chat_bubble_outline_rounded,
                                    ),
                                    if (!thread.chatActive)
                                      const AppStatusBadge(
                                        label: 'Paused',
                                        tone: AppStatusTone.warning,
                                        icon: Icons.pause_circle_outline,
                                      ),
                                  ],
                                ),
                                const SizedBox(height: 8),
                                Text(
                                  thread.title,
                                  maxLines: 2,
                                  overflow: TextOverflow.ellipsis,
                                  style: theme.textTheme.titleSmall?.copyWith(
                                    fontWeight: FontWeight.w700,
                                    color:
                                        isSelected
                                            ? scheme.onSecondaryContainer
                                            : scheme.onSurface,
                                  ),
                                ),
                                if (thread.lastMessagePreview != null &&
                                    thread.lastMessagePreview!
                                        .trim()
                                        .isNotEmpty) ...[
                                  const SizedBox(height: 4),
                                  Text(
                                    thread.lastMessagePreview!,
                                    maxLines: 2,
                                    overflow: TextOverflow.ellipsis,
                                    style: theme.textTheme.bodySmall?.copyWith(
                                      color:
                                          isSelected
                                              ? scheme.onSecondaryContainer
                                              : scheme.onSurfaceVariant,
                                    ),
                                  ),
                                ],
                              ],
                            ),
                          ),
                        ),
                      );
                    },
                  ),
        ),
      ],
    );
  }

  Widget _buildThreadDetail(
    BuildContext context,
    MessagesViewModel model,
    ContextThreadSummary selected,
  ) {
    final myPrimeId = model.activePrimeId;
    final uiMessages = <AppThreadMessageItem>[
      for (final msg in model.messages)
        AppThreadMessageItem(
          messageId: msg.messageId,
          senderName: msg.senderName,
          senderRole: AyaRoleThemeId.tryFromRoleKey(msg.senderRole),
          senderRoleLabel: _formatRoleLabel(msg.senderRole),
          body: msg.body,
          timestampLabel: _formatTimestamp(msg.createdAt),
          isMe: myPrimeId != null && msg.senderPrimeId == myPrimeId,
          attachmentLabel:
              msg.attachmentDocumentId == null
                  ? null
                  : model.attachmentLabelFor(msg.attachmentDocumentId!),
          onOpenAttachment:
              msg.attachmentDocumentId == null
                  ? null
                  : () => unawaited(
                    _openAttachmentPreview(
                      context,
                      model,
                      msg.attachmentDocumentId!,
                    ),
                  ),
        ),
    ];

    return Padding(
      padding: const EdgeInsets.all(16),
      child: LayoutBuilder(
        builder: (context, detailConstraints) {
          final useCompactScroll =
              detailConstraints.maxWidth < 600 ||
              (detailConstraints.maxHeight.isFinite &&
                  detailConstraints.maxHeight < 480);
          final panel = AppContextThreadPanel(
            key: ValueKey<String>(
              'active_thread_panel_${selected.contextType.wireValue}_${selected.contextId}',
            ),
            contextType: selected.contextType,
            title: selected.title,
            subtitle: MessagesView.filterChipLabel(selected.contextType),
            messages: uiMessages,
            activeComposerRole: AppTheme.roleOf(context),
            chatActive: selected.chatActive,
            canModerate: model.canModerateThreads,
            onToggleChatActive:
                (nextActive) =>
                    unawaited(model.toggleSelectedModeration(nextActive)),
            onRefresh: () => unawaited(model.deltaSyncSelectedThread()),
            isRefreshing: model.refreshingMessages,
            onSendMessage:
                model.activeRole.wireValue == 'guest'
                    ? null
                    : (text) => unawaited(model.sendMessage(text)),
            isSending: model.sendingMessage,
            onAttachFile:
                model.activeRole.wireValue == 'guest'
                    ? null
                    : () => unawaited(_handleAttachFile(context, model)),
            pendingAttachmentLabel: model.pendingAttachmentLabel,
            onClearPendingAttachment: model.clearPendingAttachment,
            maxTimelineHeight: null,
          );

          if (useCompactScroll) {
            return SingleChildScrollView(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  if (model.pendingAttachmentDocId != null &&
                      selected.chatActive)
                    Padding(
                      padding: const EdgeInsets.only(bottom: 8),
                      child: Align(
                        alignment: Alignment.centerRight,
                        child: FilledButton.tonalIcon(
                          key: const ValueKey<String>(
                            'send_staged_attachment_btn',
                          ),
                          onPressed:
                              model.sendingMessage
                                  ? null
                                  : () => unawaited(model.sendMessage('')),
                          icon: const Icon(
                            Icons.cloud_upload_outlined,
                            size: 18,
                          ),
                          label: const Text('Send File'),
                        ),
                      ),
                    ),
                  panel,
                ],
              ),
            );
          }

          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              if (model.pendingAttachmentDocId != null && selected.chatActive)
                Padding(
                  padding: const EdgeInsets.only(bottom: 8),
                  child: Align(
                    alignment: Alignment.centerRight,
                    child: FilledButton.tonalIcon(
                      key: const ValueKey<String>('send_staged_attachment_btn'),
                      onPressed:
                          model.sendingMessage
                              ? null
                              : () => unawaited(model.sendMessage('')),
                      icon: const Icon(Icons.cloud_upload_outlined, size: 18),
                      label: const Text('Send File'),
                    ),
                  ),
                ),
              Expanded(child: panel),
            ],
          );
        },
      ),
    );
  }

  Future<void> _handleAttachFile(
    BuildContext context,
    MessagesViewModel model,
  ) async {
    final ok = await model.pickAndStageAttachment();
    if (!context.mounted) return;
    if (ok) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('File attached. Type a note or send attachment.'),
        ),
      );
    }
  }

  Future<void> _openAttachmentPreview(
    BuildContext context,
    MessagesViewModel model,
    int documentId,
  ) async {
    final doc = await model.resolveAttachmentDocument(documentId);
    if (!context.mounted) return;
    if (doc == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Could not load attachment preview.')),
      );
      return;
    }
    await showDmsInlinePreviewModal(
      context: context,
      document: doc,
      dmsApi: _dmsApi,
      fileDownloader: _fileDownloader,
      diagnostics: widget.diagnostics,
    );
  }

  Future<void> _openNewThreadSheet(
    BuildContext context,
    MessagesViewModel model,
  ) async {
    final titleCtrl = TextEditingController();
    final contextIdCtrl = TextEditingController(
      text: '${model.defaultContextEntityId}',
    );
    final initialMsgCtrl = TextEditingController();
    final formKey = GlobalKey<FormState>();
    var chosenType =
        model.activeContextFilter != null &&
                model.canAccessContextType(model.activeContextFilter!)
            ? model.activeContextFilter!
            : AppThreadContextType.directGroup;

    final availableTypes =
        AppThreadContextType.values.where(model.canAccessContextType).toList();

    await AppAdaptiveSheet.show<void>(
      context: context,
      title: 'Start New Conversation',
      subtitle: 'Conversations across classes, clubs, events, and school desks',
      builder: (sheetCtx) {
        return _ControllersDisposeScope(
          controllers: [titleCtrl, contextIdCtrl, initialMsgCtrl],
          child: StatefulBuilder(
            builder: (ctx, setSheetState) {
              return Form(
                key: formKey,
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    DropdownMenu<AppThreadContextType>(
                      initialSelection: chosenType,
                      label: const Text('Thread Channel'),
                      dropdownMenuEntries: [
                        for (final t in availableTypes)
                          DropdownMenuEntry<AppThreadContextType>(
                            value: t,
                            label: MessagesView.filterChipLabel(t),
                          ),
                      ],
                      onSelected: (next) {
                        if (next != null) {
                          setSheetState(() => chosenType = next);
                        }
                      },
                    ),
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Thread Subject',
                      controller: titleCtrl,
                      validator:
                          (v) =>
                              v == null || v.trim().isEmpty
                                  ? 'Thread subject is required'
                                  : null,
                    ),
                    if (model.isAdminUser &&
                        chosenType != AppThreadContextType.directGroup) ...[
                      const SizedBox(height: 12),
                      AppTextField(
                        label: 'Linked Entity ID',
                        controller: contextIdCtrl,
                        keyboardType: TextInputType.number,
                        validator: (v) {
                          final parsed = int.tryParse((v ?? '').trim());
                          if (parsed == null || parsed <= 0) {
                            return 'Enter a valid positive entity ID';
                          }
                          return null;
                        },
                      ),
                    ],
                    const SizedBox(height: 12),
                    AppTextField(
                      label: 'Opening Message (optional)',
                      controller: initialMsgCtrl,
                      maxLines: 3,
                    ),
                    const SizedBox(height: 16),
                    AppButton(
                      key: const ValueKey<String>('submit_new_thread_btn'),
                      label: 'Create Thread',
                      icon: Icons.send_outlined,
                      expand: true,
                      onPressed: () async {
                        if (!formKey.currentState!.validate()) return;
                        final parsedCtxId =
                            chosenType == AppThreadContextType.directGroup
                                ? null
                                : (model.isAdminUser
                                    ? int.tryParse(contextIdCtrl.text.trim())
                                    : model.defaultContextEntityId);
                        final created = await model.createNewThread(
                          contextType: chosenType,
                          title: titleCtrl.text,
                          contextId: parsedCtxId,
                          initialMessage: initialMsgCtrl.text,
                        );
                        if (created != null && sheetCtx.mounted) {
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

  Widget _buildInlineNotice(
    BuildContext context, {
    required String message,
    bool isError = false,
  }) {
    final theme = Theme.of(context);
    final scheme = theme.colorScheme;
    final bg = isError ? scheme.errorContainer : scheme.secondaryContainer;
    final fg = isError ? scheme.onErrorContainer : scheme.onSecondaryContainer;
    return Semantics(
      container: true,
      liveRegion: true,
      child: DecoratedBox(
        decoration: BoxDecoration(
          color: bg,
          borderRadius: BorderRadius.circular(12),
        ),
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
          child: Text(
            message,
            style: theme.textTheme.bodySmall?.copyWith(
              color: fg,
              fontWeight: FontWeight.w600,
            ),
          ),
        ),
      ),
    );
  }

  static String _formatRoleLabel(String rawRole) {
    final normalized = rawRole
        .trim()
        .toLowerCase()
        .replaceAll('-', '_')
        .replaceAll(' ', '_');
    if (normalized.isEmpty) return 'Member';
    return switch (normalized) {
      'main_admin' || 'main' || 'super_admin' || 'superadmin' => 'Aya Support',
      'ex_student' || 'exstudent' || 'alumni' => 'Alumni',
      'staff_type_a' ||
      'stafftypea' ||
      'admissions_office' => AyaLabels.roleLabel('staff_type_a'),
      'staff_type_b' ||
      'stafftypeb' ||
      'hr_confidential' => AyaLabels.roleLabel('staff_type_b'),
      'staff_type_c' ||
      'stafftypec' ||
      'accounts_finance' => AyaLabels.roleLabel('staff_type_c'),
      'staff_type_d' ||
      'stafftyped' ||
      'operations_compliance' => AyaLabels.roleLabel('staff_type_d'),
      'teacher_type_a' ||
      'teachertypea' => AyaLabels.roleLabel('teacher_type_a'),
      'teacher_type_b' ||
      'teachertypeb' => AyaLabels.roleLabel('teacher_type_b'),
      _ =>
        AyaRoleThemeId.tryFromRoleKey(normalized)?.chipLabel ??
            rawRole
                .trim()
                .split(RegExp(r'[_\s-]+'))
                .where((part) => part.isNotEmpty)
                .map(
                  (part) =>
                      '${part[0].toUpperCase()}${part.substring(1).toLowerCase()}',
                )
                .join(' '),
    };
  }

  static String _formatTimestamp(String? iso) {
    if (iso == null || iso.isEmpty) return 'Just now';
    final parsed = DateTime.tryParse(iso);
    if (parsed == null) return iso;
    final hh = parsed.hour.toString().padLeft(2, '0');
    final mm = parsed.minute.toString().padLeft(2, '0');
    return '${parsed.year}-${parsed.month.toString().padLeft(2, '0')}-${parsed.day.toString().padLeft(2, '0')} $hh:$mm';
  }
}

class _ControllersDisposeScope extends StatefulWidget {
  const _ControllersDisposeScope({
    required this.controllers,
    required this.child,
  });

  final List<TextEditingController> controllers;
  final Widget child;

  @override
  State<_ControllersDisposeScope> createState() =>
      _ControllersDisposeScopeState();
}

class _ControllersDisposeScopeState extends State<_ControllersDisposeScope> {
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
