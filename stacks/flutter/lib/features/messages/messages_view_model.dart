import 'package:aya_ui/aya_ui.dart';
import 'package:stacked/stacked.dart';

import '../../core/api/api_exception.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/social_messaging/social_messaging_api.dart';
import '../../core/social_messaging/social_messaging_models.dart';

/// Stacked ViewModel for Stage 4 (`S4.1`) Shared 12-Context Messaging Hub.
class MessagesViewModel extends BaseViewModel {
  MessagesViewModel({
    required AuthApi authApi,
    required SocialMessagingApi socialMessagingApi,
    required DmsApi dmsApi,
    required FilePickerAdapter filePicker,
    required Diagnostics diagnostics,
    AppThreadContextType? initialContextFilter,
  }) : _authApi = authApi,
       _api = socialMessagingApi,
       _dmsApi = dmsApi,
       _filePicker = filePicker,
       _diagnostics = diagnostics,
       _activeContextFilter = initialContextFilter;

  final AuthApi _authApi;
  final SocialMessagingApi _api;
  final DmsApi _dmsApi;
  final FilePickerAdapter _filePicker;
  final Diagnostics _diagnostics;

  AppThreadContextType? _activeContextFilter;
  String _searchQuery = '';
  List<ContextThreadSummary> _threads = const <ContextThreadSummary>[];
  ContextThreadSummary? _selectedThread;
  List<ContextThreadMessage> _messages = const <ContextThreadMessage>[];
  int _latestMessageId = 0;

  bool _refreshingMessages = false;
  bool _sendingMessage = false;
  bool _submittingThread = false;
  String? _errorMessage;
  String? _filterRoleNotice;

  int? _pendingAttachmentDocId;
  String? _pendingAttachmentLabel;
  final Map<int, DmsDocument> _cachedDmsDocs = <int, DmsDocument>{};

  Session? get session => _authApi.currentSession;
  ActiveContext? get activeContext => session?.activeContext;
  AyaRole get activeRole => activeContext?.role ?? AyaRole.student;
  int? get activePrimeId =>
      activeContext?.primeId ?? session?.memberships.firstOrNull?.primeId;

  bool get isJuniorKids => activeRole == AyaRole.juniorKids;

  bool get canCreateThreads => !isJuniorKids && activeRole != AyaRole.guest;

  bool get canModerateThreads =>
      activeRole == AyaRole.teacher ||
      activeRole == AyaRole.principal ||
      activeRole == AyaRole.schoolAdmin ||
      activeRole == AyaRole.mainAdmin;

  bool get isStaffOrFaculty =>
      activeRole == AyaRole.teacher ||
      activeRole == AyaRole.staff ||
      activeRole == AyaRole.principal ||
      activeRole == AyaRole.schoolAdmin ||
      activeRole == AyaRole.mainAdmin ||
      activeRole == AyaRole.trustee;

  bool get isAdminUser => activeRole.isAdminOrPrincipal;

  int get defaultContextEntityId =>
      (activeContext?.schoolId != null && activeContext!.schoolId! > 0)
          ? activeContext!.schoolId!
          : 0;

  bool canAccessContextType(AppThreadContextType type) {
    if (isJuniorKids) return false;
    if (type == AppThreadContextType.assignTask ||
        type == AppThreadContextType.projectPlan ||
        type == AppThreadContextType.vacancy ||
        type == AppThreadContextType.supportFounder) {
      return isStaffOrFaculty;
    }
    return true;
  }

  List<AppThreadContextType> get visibleContextTypes =>
      AppThreadContextType.values.where(canAccessContextType).toList();

  AppThreadContextType? get activeContextFilter => _activeContextFilter;
  String get searchQuery => _searchQuery;
  ContextThreadSummary? get selectedThread => _selectedThread;
  List<ContextThreadMessage> get messages => _messages;
  int get latestMessageId => _latestMessageId;
  bool get refreshingMessages => _refreshingMessages;
  bool get sendingMessage => _sendingMessage;
  bool get submittingThread => _submittingThread;
  String? get errorMessage => _errorMessage;
  String? get filterRoleNotice => _filterRoleNotice;
  int? get pendingAttachmentDocId => _pendingAttachmentDocId;
  String? get pendingAttachmentLabel => _pendingAttachmentLabel;

  List<ContextThreadSummary> get filteredThreads {
    final q = _searchQuery.trim().toLowerCase();
    if (q.isEmpty) return _threads;
    return _threads.where((t) {
      return t.title.toLowerCase().contains(q) ||
          t.contextType.label.toLowerCase().contains(q) ||
          (t.lastMessagePreview?.toLowerCase().contains(q) ?? false);
    }).toList();
  }

  String attachmentLabelFor(int documentId) {
    final cached = _cachedDmsDocs[documentId];
    if (cached != null) return cached.title;
    return 'Attachment #$documentId';
  }

  Future<void> load({bool autoSelectOnWide = true}) async {
    setBusy(true);
    _errorMessage = null;
    _filterRoleNotice = null;
    notifyListeners();

    try {
      final list = await _api.listThreads(contextType: _activeContextFilter);
      _threads = list;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);

      if (_selectedThread != null) {
        final match =
            _threads
                .where(
                  (t) =>
                      t.contextType == _selectedThread!.contextType &&
                      t.contextId == _selectedThread!.contextId,
                )
                .firstOrNull;
        if (match != null) {
          await selectThread(match, silentBusy: true);
        } else if (autoSelectOnWide && _threads.isNotEmpty) {
          await selectThread(_threads.first, silentBusy: true);
        } else {
          _clearThreadSelectionInternal();
        }
      } else if (autoSelectOnWide && _threads.isNotEmpty) {
        await selectThread(_threads.first, silentBusy: true);
      }
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      if (error.isForbidden) {
        _threads = const <ContextThreadSummary>[];
        _clearThreadSelectionInternal();
        _filterRoleNotice = error.message;
      } else {
        _errorMessage = error.message;
      }
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      _errorMessage = 'Could not load campus messaging threads.';
    } finally {
      setBusy(false);
    }
  }

  Future<void> setContextFilter(
    AppThreadContextType? filter, {
    bool autoSelectOnWide = true,
  }) async {
    if (_activeContextFilter == filter) return;
    _activeContextFilter = filter;
    _clearThreadSelectionInternal();
    await load(autoSelectOnWide: autoSelectOnWide);
  }

  void setSearchQuery(String query) {
    _searchQuery = query;
    notifyListeners();
  }

  void clearSelection() {
    _clearThreadSelectionInternal();
    notifyListeners();
  }

  void _clearThreadSelectionInternal() {
    _selectedThread = null;
    _messages = const <ContextThreadMessage>[];
    _latestMessageId = 0;
    _pendingAttachmentDocId = null;
    _pendingAttachmentLabel = null;
  }

  Future<void> selectThread(
    ContextThreadSummary thread, {
    bool silentBusy = false,
  }) async {
    _selectedThread = thread;
    _messages = const <ContextThreadMessage>[];
    _latestMessageId = 0;
    _pendingAttachmentDocId = null;
    _pendingAttachmentLabel = null;
    if (!silentBusy) {
      _refreshingMessages = true;
      notifyListeners();
    }

    try {
      final page = await _api.listThreadMessages(
        contextType: thread.contextType,
        contextId: thread.contextId,
        afterId: 0,
        limit: 100,
      );
      _selectedThread = page.thread;
      _messages = page.messages;
      _latestMessageId = page.latestId;
      _syncSummaryIntoList(page.thread);
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      _errorMessage = 'Could not load thread messages.';
    } finally {
      _refreshingMessages = false;
      notifyListeners();
    }
  }

  /// Incremental `after_id` delta-sync fetching only messages newer than [_latestMessageId].
  Future<void> deltaSyncSelectedThread() async {
    final current = _selectedThread;
    if (current == null || _refreshingMessages) return;
    _refreshingMessages = true;
    notifyListeners();

    try {
      final page = await _api.listThreadMessages(
        contextType: current.contextType,
        contextId: current.contextId,
        afterId: _latestMessageId,
        limit: 100,
      );
      _selectedThread = page.thread;
      if (page.messages.isNotEmpty) {
        final existingIds = _messages.map((m) => m.messageId).toSet();
        _messages = <ContextThreadMessage>[
          ..._messages,
          for (final m in page.messages)
            if (!existingIds.contains(m.messageId)) m,
        ];
      }
      if (page.latestId > _latestMessageId) {
        _latestMessageId = page.latestId;
      }
      _syncSummaryIntoList(page.thread);
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      _refreshingMessages = false;
      notifyListeners();
    }
  }

  Future<bool> pickAndStageAttachment() async {
    final current = _selectedThread;
    if (current == null || !current.chatActive) return false;
    try {
      final picked = await _filePicker.pickDocument();
      if (picked == null) return false;
      final scope = DmsRbacPolicy.defaultUploadScope(activeContext);
      final uploaded = await _dmsApi.uploadDocument(
        title: picked.filename,
        category: 'general',
        visibilityScope: scope,
        filename: picked.filename,
        bytes: picked.bytes,
      );
      _cachedDmsDocs[uploaded.documentId] = uploaded;
      _pendingAttachmentDocId = uploaded.documentId;
      _pendingAttachmentLabel = picked.filename;
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      notifyListeners();
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    }
  }

  void clearPendingAttachment() {
    _pendingAttachmentDocId = null;
    _pendingAttachmentLabel = null;
    notifyListeners();
  }

  Future<DmsDocument?> resolveAttachmentDocument(int documentId) async {
    final cached = _cachedDmsDocs[documentId];
    if (cached != null) return cached;
    try {
      final doc = await _dmsApi.getDocument(documentId);
      _cachedDmsDocs[documentId] = doc;
      _diagnostics.record(DiagnosticEvent.dmsReadSucceeded);
      return doc;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.dmsReadFailed,
        error,
        stackTrace,
      );
      return null;
    }
  }

  Future<bool> sendMessage(String rawBody) async {
    final current = _selectedThread;
    if (current == null || _sendingMessage || !current.chatActive) return false;
    final trimmed = rawBody.trim();
    if (trimmed.isEmpty && _pendingAttachmentDocId == null) return false;

    _sendingMessage = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final result = await _api.postThreadMessage(
        contextType: current.contextType,
        contextId: current.contextId,
        body: trimmed,
        attachmentDocumentId: _pendingAttachmentDocId,
      );
      _pendingAttachmentDocId = null;
      _pendingAttachmentLabel = null;
      _selectedThread = result.thread;
      final existingIds = _messages.map((m) => m.messageId).toSet();
      if (!existingIds.contains(result.message.messageId)) {
        _messages = <ContextThreadMessage>[..._messages, result.message];
      }
      if (result.latestId > _latestMessageId) {
        _latestMessageId = result.latestId;
      }
      _syncSummaryIntoList(result.thread);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      if (error.code == 'thread_chat_disabled') {
        _selectedThread = current.copyWith(chatActive: false);
        _syncSummaryIntoList(_selectedThread!);
      }
      return false;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = 'Could not send message.';
      return false;
    } finally {
      _sendingMessage = false;
      notifyListeners();
    }
  }

  Future<bool> toggleSelectedModeration(bool chatActive) async {
    final current = _selectedThread;
    if (current == null || !canModerateThreads) return false;
    try {
      final updated = await _api.setThreadModeration(
        contextType: current.contextType,
        contextId: current.contextId,
        chatActive: chatActive,
      );
      _selectedThread = updated;
      _syncSummaryIntoList(updated);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      notifyListeners();
      return true;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      notifyListeners();
      return false;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = 'Could not update thread moderation state.';
      notifyListeners();
      return false;
    }
  }

  Future<ContextThreadSummary?> createNewThread({
    required AppThreadContextType contextType,
    required String title,
    int? contextId,
    String? initialMessage,
  }) async {
    if (_submittingThread) return null;
    _submittingThread = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final created = await _api.createThread(
        contextType: contextType,
        title: title,
        contextId: contextId,
        initialMessage: initialMessage,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      if (_activeContextFilter != null &&
          _activeContextFilter != created.contextType) {
        _activeContextFilter = null;
      }
      final list = await _api.listThreads(contextType: _activeContextFilter);
      _threads = list;
      await selectThread(created, silentBusy: true);
      return created;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return null;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = 'Could not create thread.';
      return null;
    } finally {
      _submittingThread = false;
      notifyListeners();
    }
  }

  void _syncSummaryIntoList(ContextThreadSummary updated) {
    final idx = _threads.indexWhere(
      (t) =>
          t.contextType == updated.contextType &&
          t.contextId == updated.contextId,
    );
    if (idx >= 0) {
      final copy = List<ContextThreadSummary>.of(_threads);
      copy[idx] = updated;
      _threads = copy;
    } else if (_activeContextFilter == null ||
        _activeContextFilter == updated.contextType) {
      _threads = <ContextThreadSummary>[updated, ..._threads];
    }
  }
}
