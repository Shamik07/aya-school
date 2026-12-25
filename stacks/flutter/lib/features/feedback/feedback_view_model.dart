import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/learning/learning_engine_api.dart';
import '../../core/learning/learning_engine_models.dart';

class FeedbackViewModel extends BaseViewModel {
  FeedbackViewModel(this._authApi, this._learningApi, this._diagnostics);

  final AuthApi _authApi;
  final LearningEngineApi _learningApi;
  final Diagnostics _diagnostics;

  List<SmileFeedbackSession> items = const <SmileFeedbackSession>[];
  final Map<int, int> pendingSmileRatings = <int, int>{};

  bool hasLoaded = false;
  bool isSaving = false;
  String? errorMessage;
  int _loadCounter = 0;

  bool get canVote {
    final role = _authApi.currentSession?.activeContext.role;
    return role == AyaRole.student || role == AyaRole.juniorKids;
  }

  bool get canPostDoubt => canVote || canResolveDoubts;

  bool get canResolveDoubts =>
      _authApi.currentSession?.activeContext.role.canWriteAcademic ?? false;

  void selectPendingSmile(int feedbackId, int rating) {
    pendingSmileRatings[feedbackId] = rating.clamp(1, 5);
    notifyListeners();
  }

  Future<void> load() async {
    final schoolId = _authApi.currentSession?.activeContext.schoolId;
    if (schoolId == null || schoolId <= 0) return;
    final requestId = ++_loadCounter;
    errorMessage = null;
    setBusy(true);
    try {
      final loaded = await _learningApi.listFeedback();
      if (requestId != _loadCounter) return;
      items = loaded;
      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      if (requestId != _loadCounter) return;
      errorMessage = 'Could not load lecture feedback.';
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (requestId == _loadCounter) setBusy(false);
    }
  }

  Future<bool> submitSmileRating(int feedbackId, int smileRating) async {
    if (!canVote) return false;
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.submitFeedback(
        feedbackId: feedbackId,
        smileRating: smileRating.clamp(1, 5),
        studentId: _authApi.currentSession?.activeContext.studentId,
      );
      pendingSmileRatings.remove(feedbackId);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<List<DoubtThreadModel>> loadDoubts(int feedbackId) async {
    try {
      final list = await _learningApi.listFeedbackDoubts(feedbackId);
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      return list;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      return const <DoubtThreadModel>[];
    }
  }

  Future<DoubtThreadModel?> createDoubt(
    int feedbackId, {
    int? chatId,
    String? title,
    String? description,
    required String message,
  }) async {
    if (!canPostDoubt) return null;
    isSaving = true;
    notifyListeners();
    try {
      final created = await _learningApi.createFeedbackDoubt(
        feedbackId,
        feedbackDoubtChatId: chatId,
        title: title,
        description: description,
        message: message,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return created;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<DoubtThreadModel?> resolveDoubt(
    int feedbackId,
    int doubtId, {
    bool isResolved = true,
    String? teacherReply,
  }) async {
    if (!canResolveDoubts) return null;
    isSaving = true;
    notifyListeners();
    try {
      final updated = await _learningApi.resolveFeedbackDoubt(
        feedbackId,
        doubtId,
        isResolved: isResolved,
        teacherReply: teacherReply,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return updated;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }
}
