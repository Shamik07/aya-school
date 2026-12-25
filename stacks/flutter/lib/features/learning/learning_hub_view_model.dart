import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/learning/learning_engine_api.dart';
import '../../core/learning/learning_engine_models.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';

enum LearningSection {
  assignments,
  sessions,
  library,
  quizzes,
  videos,
  conversations,
  flashcards,
  plansAndBadges,
}

enum AssignmentLifecycleTab { active, submitted, graded, manageGrading }

final class LearningDivisionOption {
  const LearningDivisionOption({
    required this.schoolDivId,
    required this.label,
    required this.subjects,
  });

  final int schoolDivId;
  final String label;
  final List<StructureSubjectTeacher> subjects;
}

final class LearningChapterOption {
  const LearningChapterOption({
    required this.chapterId,
    required this.subjectId,
    required this.subjectTitle,
    required this.chapterTitle,
  });

  final int chapterId;
  final int subjectId;
  final String subjectTitle;
  final String chapterTitle;
}

class LearningHubViewModel extends BaseViewModel {
  LearningHubViewModel(
    this._authApi,
    this._opsApi,
    this._learningApi,
    this._diagnostics,
  );

  final AuthApi _authApi;
  final OpsApi _opsApi;
  final LearningEngineApi _learningApi;
  final Diagnostics _diagnostics;

  LearningSection section = LearningSection.assignments;

  // S2.9 Assignments (4-Tab Lifecycle)
  AssignmentLifecycleTab assignmentTab = AssignmentLifecycleTab.active;
  List<AssignmentRecord> assignments = const <AssignmentRecord>[];
  int? selectedGradingAssignmentId;
  AssignmentSubmissionsBundle? gradingBundle;
  bool isLoadingSubmissions = false;

  // S2.6 Live Classrooms & Multi-Page Lesson Planner
  List<LiveClassroomSession> sessions = const <LiveClassroomSession>[];
  List<LessonPlanDetailModel> lessonPlans = const <LessonPlanDetailModel>[];
  List<LearningAchievementModel> achievements =
      const <LearningAchievementModel>[];
  int? selectedLessonPlanId;
  int selectedLessonPlanPageIndex = 0;

  // S2.5 4-Tab Digital Library & Content CMS
  String libraryTypeTab = 'book';
  String libraryQuery = '';
  bool libraryKidFriendlyOnly = false;
  List<LibraryContentItem> libraryItems = const <LibraryContentItem>[];

  // S2.1 Timed Quizzes & Leaderboard
  int? quizSubjectFilter;
  int? quizChapterFilter;
  QuizListBundle? quizzesBundle;
  List<QuizLeaderboardRow> quizLeaderboard = const <QuizLeaderboardRow>[];

  // S2.2 Video Lectures + Timestamped Pop-Quizzes
  int? videoSubjectFilter;
  bool videoMineOnly = false;
  List<VideoLectureModel> videoLectures = const <VideoLectureModel>[];
  List<VideoLeaderboardRow> videoLeaderboard = const <VideoLeaderboardRow>[];

  // S2.4 Playable Turn-Based Conversation Games
  ConversationGamesBundle? conversationsBundle;
  ConversationGameDetail? activeConversationGame;
  ConversationTurnOutcome? lastTurnOutcome;
  List<ConversationLeaderboardRow> conversationLeaderboard =
      const <ConversationLeaderboardRow>[];

  // S2.3 3D Flip-Card Flashcard Study Deck
  List<FlashcardDeckCard> flashcards = const <FlashcardDeckCard>[];
  int flashcardIndex = 0;
  bool isCurrentFlashcardFlipped = false;
  bool flashcardFavoritesOnly = false;
  int? flashcardChapterFilter;

  // School structure cache for scoped creation forms
  List<StructureClass> structureClasses = const <StructureClass>[];
  int? _structureSchoolId;

  bool hasLoaded = false;
  bool isSaving = false;
  String? errorMessage;
  int _loadCounter = 0;

  bool get canWriteAcademic =>
      _authApi.currentSession?.activeContext.role.canWriteAcademic ?? false;

  bool get canManageSchoolContent {
    final role = _authApi.currentSession?.activeContext.role;
    return role == AyaRole.schoolAdmin || role == AyaRole.mainAdmin;
  }

  bool get canManageOwnContent {
    final role = _authApi.currentSession?.activeContext.role;
    return role == AyaRole.teacher ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin;
  }

  bool get canPublishGlobalContent =>
      _authApi.currentSession?.activeContext.role == AyaRole.mainAdmin;

  bool get canAwardBadges {
    final role = _authApi.currentSession?.activeContext.role;
    return role == AyaRole.teacher ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin;
  }

  bool get canPlayTimedQuizzes {
    final ctx = _authApi.currentSession?.activeContext;
    if (ctx == null || ctx.isJuniorKids) return false;
    return ctx.role != AyaRole.guest &&
        ctx.role != AyaRole.staff &&
        ctx.role != AyaRole.trustee &&
        ctx.role != AyaRole.exStudent;
  }

  bool get canPlayConversationGames => canPlayTimedQuizzes;

  bool get effectiveLibraryKidFriendlyOnly =>
      isJuniorKids || libraryKidFriendlyOnly;

  bool canEditLessonPlan(LessonPlanDetailModel plan) {
    final role = _authApi.currentSession?.activeContext.role;
    if (role == null) return false;
    if (role.isAdminOrPrincipal) return true;
    if (role == AyaRole.teacher) return plan.isCreator ?? true;
    return false;
  }

  bool get canSubmitAssignment =>
      _authApi.currentSession?.activeContext.role.isStudentOrGuardian ?? false;

  bool get isJuniorKids =>
      _authApi.currentSession?.activeContext.isJuniorKids ?? false;

  List<AssignmentRecord> get filteredAssignments {
    return switch (assignmentTab) {
      AssignmentLifecycleTab.active =>
        canWriteAcademic
            ? assignments.where((a) => !a.isClosed).toList()
            : assignments.where((a) => a.isActive).toList(),
      AssignmentLifecycleTab.submitted =>
        assignments.where((a) => a.isSubmitted).toList(),
      AssignmentLifecycleTab.graded =>
        assignments.where((a) => a.isGraded).toList(),
      AssignmentLifecycleTab.manageGrading => assignments,
    };
  }

  LessonPlanDetailModel? get activeLessonPlan {
    if (lessonPlans.isEmpty) return null;
    if (selectedLessonPlanId != null) {
      final match =
          lessonPlans
              .where((p) => p.lessonPlanId == selectedLessonPlanId)
              .firstOrNull;
      if (match != null) return match;
    }
    return lessonPlans.first;
  }

  FlashcardDeckCard? get currentFlashcard {
    if (flashcards.isEmpty) return null;
    final safeIdx = flashcardIndex.clamp(0, flashcards.length - 1);
    return flashcards[safeIdx];
  }

  List<LearningChapterOption> get availableChapters {
    final seen = <int, LearningChapterOption>{};
    for (final q in quizzesBundle?.quizzes ?? const <QuizDeckSummary>[]) {
      if (q.chapterId > 0) {
        seen[q.chapterId] = LearningChapterOption(
          chapterId: q.chapterId,
          subjectId: q.subjectId,
          subjectTitle: q.subjectTitle,
          chapterTitle: q.chapterTitle,
        );
      }
    }
    for (final v in videoLectures) {
      if (v.chapterId > 0) {
        seen[v.chapterId] = LearningChapterOption(
          chapterId: v.chapterId,
          subjectId: v.subjectId,
          subjectTitle: v.subjectTitle,
          chapterTitle: v.chapterTitle,
        );
      }
    }
    for (final f in flashcards) {
      if (f.chapterId > 0) {
        seen[f.chapterId] = LearningChapterOption(
          chapterId: f.chapterId,
          subjectId: f.subjectId,
          subjectTitle: f.subjectTitle,
          chapterTitle: f.chapterTitle,
        );
      }
    }
    for (final lp in lessonPlans) {
      if (lp.chapterId > 0) {
        seen[lp.chapterId] = LearningChapterOption(
          chapterId: lp.chapterId,
          subjectId: lp.subjectId,
          subjectTitle: lp.subjectTitle,
          chapterTitle: lp.chapterTitle,
        );
      }
    }
    return seen.values.toList(growable: false);
  }

  List<(int subjectId, String title)> get availableSubjects {
    final map = <int, String>{};
    for (final div in availableDivisions) {
      for (final sub in div.subjects) {
        map[sub.subjectId] = sub.subjectTitle;
      }
    }
    for (final ch in availableChapters) {
      if (ch.subjectId > 0 && ch.subjectTitle.isNotEmpty) {
        map.putIfAbsent(ch.subjectId, () => ch.subjectTitle);
      }
    }
    return <(int, String)>[for (final e in map.entries) (e.key, e.value)];
  }

  List<LearningDivisionOption> get availableDivisions {
    final fallbackSubjects = <int, StructureSubjectTeacher>{};
    for (final cls in structureClasses) {
      for (final div in cls.divisions) {
        for (final subject in div.subjectTeachers) {
          fallbackSubjects.putIfAbsent(subject.subjectId, () => subject);
        }
      }
    }
    final fallbackList = fallbackSubjects.values.toList(growable: false);
    final options = <LearningDivisionOption>[];
    for (final cls in structureClasses) {
      for (final div in cls.divisions) {
        final divLabel =
            cls.className.isEmpty
                ? div.divName
                : '${cls.className} • ${div.divName}';
        options.add(
          LearningDivisionOption(
            schoolDivId: div.schoolDivId,
            label: divLabel,
            subjects:
                div.subjectTeachers.isNotEmpty
                    ? div.subjectTeachers
                    : fallbackList,
          ),
        );
      }
    }
    return options;
  }

  List<StructureSubjectTeacher> subjectsForDivision(int? schoolDivId) {
    if (schoolDivId == null) return const <StructureSubjectTeacher>[];
    for (final div in availableDivisions) {
      if (div.schoolDivId == schoolDivId) return div.subjects;
    }
    return const <StructureSubjectTeacher>[];
  }

  Future<void> ensureStructureLoaded({bool force = false}) async {
    final schoolId = _authApi.currentSession?.activeContext.schoolId;
    if (schoolId == null || schoolId <= 0) return;
    if (!force &&
        _structureSchoolId == schoolId &&
        structureClasses.isNotEmpty) {
      return;
    }
    try {
      final structure = await _opsApi.getSchoolStructure(schoolId);
      structureClasses = structure.classes;
      _structureSchoolId = schoolId;
      notifyListeners();
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    }
  }

  Future<void> load() async {
    final schoolId = _authApi.currentSession?.activeContext.schoolId;
    if (schoolId == null || schoolId <= 0) return;
    final requestId = ++_loadCounter;
    errorMessage = null;
    setBusy(true);
    try {
      switch (section) {
        case LearningSection.assignments:
          final res = await _learningApi.listAssignments();
          if (requestId != _loadCounter) return;
          assignments = res;
          if (assignmentTab == AssignmentLifecycleTab.manageGrading &&
              assignments.isNotEmpty) {
            final targetId =
                selectedGradingAssignmentId ?? assignments.first.assignmentId;
            selectedGradingAssignmentId = targetId;
            gradingBundle = await _learningApi.listAssignmentSubmissions(
              targetId,
            );
          }
        case LearningSection.sessions:
          final res = await _learningApi.listSessions();
          if (requestId != _loadCounter) return;
          sessions = res;
        case LearningSection.library:
          final res = await _learningApi.listLibraryItems(
            type: libraryTypeTab,
            query: libraryQuery.trim().isEmpty ? null : libraryQuery.trim(),
            kidFriendly:
                isJuniorKids ? true : (libraryKidFriendlyOnly ? true : null),
          );
          if (requestId != _loadCounter) return;
          libraryItems = res;
        case LearningSection.quizzes:
          final bundle = await _learningApi.listQuizzes(
            subjectId: quizSubjectFilter,
            chapterId: quizChapterFilter,
          );
          final lb = await _learningApi.getQuizLeaderboard(
            subjectId: quizSubjectFilter,
            chapterId: quizChapterFilter,
          );
          if (requestId != _loadCounter) return;
          quizzesBundle = bundle;
          quizLeaderboard = lb.isNotEmpty ? lb : bundle.leaderboard;
        case LearningSection.videos:
          final list = await _learningApi.listVideoLectures(
            subjectId: videoSubjectFilter,
            mineOnly: videoMineOnly && canWriteAcademic,
          );
          final lb = await _learningApi.getVideoLeaderboard(
            subjectId: videoSubjectFilter,
          );
          if (requestId != _loadCounter) return;
          videoLectures = list;
          videoLeaderboard = lb;
        case LearningSection.conversations:
          final bundle = await _learningApi.listConversationGames();
          final lb = await _learningApi.getConversationLeaderboard();
          ConversationGameDetail? detail;
          final preferredId =
              activeConversationGame?.conversationGameId ??
              bundle.games.firstOrNull?.conversationGameId;
          if (preferredId != null) {
            detail = await _learningApi.getConversationGame(preferredId);
          }
          if (requestId != _loadCounter) return;
          conversationsBundle = bundle;
          conversationLeaderboard = lb;
          activeConversationGame = detail;
        case LearningSection.flashcards:
          final cards = await _learningApi.listFlashcards(
            chapterId: flashcardChapterFilter,
            favoritesOnly: flashcardFavoritesOnly,
          );
          if (requestId != _loadCounter) return;
          flashcards = cards;
          if (flashcardIndex >= flashcards.length) {
            flashcardIndex = 0;
          }
          isCurrentFlashcardFlipped = false;
        case LearningSection.plansAndBadges:
          final plans = await _learningApi.listLessonPlans();
          final badges = await _learningApi.listAchievements();
          if (requestId != _loadCounter) return;
          lessonPlans = plans;
          achievements = badges;
          if (lessonPlans.isNotEmpty &&
              (selectedLessonPlanId == null ||
                  !lessonPlans.any(
                    (p) => p.lessonPlanId == selectedLessonPlanId,
                  ))) {
            selectedLessonPlanId = lessonPlans.first.lessonPlanId;
            selectedLessonPlanPageIndex = 0;
          }
      }
      if (canWriteAcademic && _structureSchoolId != schoolId) {
        await ensureStructureLoaded();
        if (requestId != _loadCounter) return;
      }
      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      if (requestId != _loadCounter) return;
      errorMessage = 'Could not load learning module.';
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (requestId == _loadCounter) setBusy(false);
    }
  }

  Future<void> setSection(LearningSection next) async {
    if (section == next) return;
    section = next;
    await load();
  }

  // ---------------------------------------------------------------------------
  // S2.9 4-Tab Assignments & Grading
  // ---------------------------------------------------------------------------

  Future<void> setAssignmentTab(AssignmentLifecycleTab tab) async {
    assignmentTab = tab;
    notifyListeners();
    if (tab == AssignmentLifecycleTab.manageGrading && assignments.isNotEmpty) {
      final targetId =
          selectedGradingAssignmentId ?? assignments.first.assignmentId;
      await selectGradingAssignment(targetId);
    }
  }

  Future<void> selectGradingAssignment(int assignmentId) async {
    selectedGradingAssignmentId = assignmentId;
    isLoadingSubmissions = true;
    notifyListeners();
    try {
      gradingBundle = await _learningApi.listAssignmentSubmissions(
        assignmentId,
      );
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      isLoadingSubmissions = false;
      notifyListeners();
    }
  }

  Future<bool> createAssignment({
    required int schoolDivId,
    required int subjectId,
    required String title,
    required String description,
    int maxGrade = 100,
    int passingGrade = 40,
    int? questionPaperId,
    int? documentId,
    String? link,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.createAssignment(
        schoolDivId: schoolDivId,
        subjectId: subjectId,
        title: title,
        description: description,
        maxGrade: maxGrade,
        passingGrade: passingGrade,
        questionPaperId: questionPaperId,
        documentId: documentId,
        link: link,
      );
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

  Future<bool> submitAssignment(
    int assignmentId, {
    String? submissionLink,
    int? documentId,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.submitAssignment(
        assignmentId,
        submissionLink: submissionLink,
        documentId: documentId,
        studentId: _authApi.currentSession?.activeContext.studentId,
      );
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

  Future<bool> gradeSubmission({
    required int assignmentId,
    required int submissionId,
    required int marksObtained,
    required int maxMarks,
    String? gradeLabel,
    String? teacherFeedback,
    bool requestResubmission = false,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.gradeAssignmentSubmission(
        assignmentId,
        submissionId,
        marksObtained: marksObtained,
        maxMarks: maxMarks,
        gradeLabel: gradeLabel,
        teacherFeedback: teacherFeedback,
        requestResubmission: requestResubmission,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await selectGradingAssignment(assignmentId);
      assignments = await _learningApi.listAssignments();
      notifyListeners();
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

  // ---------------------------------------------------------------------------
  // S2.6 Live Classrooms & Multi-Page Lesson Planner
  // ---------------------------------------------------------------------------

  Future<bool> createSession({
    required int schoolDivId,
    required int subjectId,
    required String title,
    required String description,
    String meetingProvider = 'livekit',
    String? externalMeetingUrl,
    bool isLive = true,
    bool chatActive = true,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.createSession(
        schoolDivId: schoolDivId,
        subjectId: subjectId,
        title: title,
        description: description,
        meetingProvider: meetingProvider,
        externalMeetingUrl: externalMeetingUrl,
        isLive: isLive,
        chatActive: chatActive,
      );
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

  Future<LiveClassroomSession?> updateSessionSettings(
    int sessionId, {
    bool? isLive,
    bool? chatActive,
    bool? isClosed,
  }) async {
    try {
      final updated = await _learningApi.updateSession(
        sessionId,
        isLive: isLive,
        chatActive: chatActive,
        isClosed: isClosed,
      );
      final idx = sessions.indexWhere((s) => s.sessionId == sessionId);
      if (idx >= 0) {
        final copy = List<LiveClassroomSession>.of(sessions);
        copy[idx] = updated;
        sessions = copy;
        notifyListeners();
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return updated;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    }
  }

  Future<LiveKitTokenBundle?> mintLiveKitToken(int sessionId) async {
    try {
      final token = await _learningApi.mintLiveKitToken(sessionId);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return token;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    }
  }

  Future<SessionChatFeed?> loadSessionChat(int sessionId) async {
    try {
      return await _learningApi.listSessionMessages(sessionId);
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      return null;
    }
  }

  Future<SessionChatMessage?> postSessionChatMessage(
    int sessionId,
    String message,
  ) async {
    try {
      final posted = await _learningApi.postSessionMessage(
        sessionId,
        message: message,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return posted;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    }
  }

  void selectLessonPlan(int planId) {
    selectedLessonPlanId = planId;
    selectedLessonPlanPageIndex = 0;
    notifyListeners();
  }

  void setLessonPlanPageIndex(int index) {
    final plan = activeLessonPlan;
    if (plan == null || plan.pages.isEmpty) return;
    selectedLessonPlanPageIndex = index.clamp(0, plan.pages.length - 1);
    notifyListeners();
  }

  Future<bool> createLessonPlan({
    required int subjectId,
    required int chapterId,
    required String title,
    String? initialPageTitle,
    String? initialPageText,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      final created = await _learningApi.createLessonPlan(
        subjectId: subjectId,
        chapterId: chapterId,
        title: title,
        pages:
            (initialPageText != null && initialPageText.trim().isNotEmpty)
                ? <Map<String, dynamic>>[
                  <String, dynamic>{
                    'page_number': 1,
                    if (initialPageTitle != null &&
                        initialPageTitle.trim().isNotEmpty)
                      'page_title': initialPageTitle.trim(),
                    'text': initialPageText.trim(),
                  },
                ]
                : const <Map<String, dynamic>>[],
      );
      selectedLessonPlanId = created.lessonPlanId;
      selectedLessonPlanPageIndex = 0;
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

  Future<bool> updateLessonPlanTitle(int planId, String title) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.updateLessonPlan(planId, title: title);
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

  Future<bool> deleteLessonPlan(int planId) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.deleteLessonPlan(planId);
      if (selectedLessonPlanId == planId) {
        selectedLessonPlanId = null;
        selectedLessonPlanPageIndex = 0;
      }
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

  Future<bool> addLessonPlanPage(
    int planId, {
    String? pageTitle,
    required String text,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      final updated = await _learningApi.createLessonPlanPage(
        planId,
        pageTitle: pageTitle,
        text: text,
      );
      _replacePlanInMemory(updated);
      selectedLessonPlanPageIndex =
          updated.pages.isEmpty ? 0 : updated.pages.length - 1;
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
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

  Future<bool> updateLessonPlanPage(
    int planId,
    int pageId, {
    String? pageTitle,
    required String text,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      final updated = await _learningApi.updateLessonPlanPage(
        planId,
        pageId,
        pageTitle: pageTitle,
        text: text,
      );
      _replacePlanInMemory(updated);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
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

  Future<bool> deleteLessonPlanPage(int planId, int pageId) async {
    isSaving = true;
    notifyListeners();
    try {
      final updated = await _learningApi.deleteLessonPlanPage(planId, pageId);
      _replacePlanInMemory(updated);
      if (selectedLessonPlanPageIndex >= updated.pages.length) {
        selectedLessonPlanPageIndex =
            updated.pages.isEmpty ? 0 : updated.pages.length - 1;
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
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

  void _replacePlanInMemory(LessonPlanDetailModel updated) {
    final idx = lessonPlans.indexWhere(
      (p) => p.lessonPlanId == updated.lessonPlanId,
    );
    if (idx >= 0) {
      final copy = List<LessonPlanDetailModel>.of(lessonPlans);
      copy[idx] = updated;
      lessonPlans = copy;
    }
  }

  // ---------------------------------------------------------------------------
  // S2.5 4-Tab Digital Library & Content CMS
  // ---------------------------------------------------------------------------

  Future<void> setLibraryFilter({
    String? type,
    String? query,
    bool? kidFriendlyOnly,
  }) async {
    if (type != null) libraryTypeTab = type;
    if (query != null) libraryQuery = query;
    if (kidFriendlyOnly != null) libraryKidFriendlyOnly = kidFriendlyOnly;
    await load();
  }

  Future<bool> saveLibraryItem({
    int? existingItemId,
    required String type,
    int? subjectId,
    required String title,
    required String description,
    required String author,
    String? url,
    String? meta,
    required bool kidFriendly,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      if (existingItemId == null) {
        await _learningApi.createLibraryItem(
          type: type,
          subjectId: subjectId,
          title: title,
          description: description,
          author: author,
          url: url,
          meta: meta,
          kidFriendly: kidFriendly,
        );
      } else {
        await _learningApi.updateLibraryItem(
          existingItemId,
          type: type,
          title: title,
          description: description,
          author: author,
          url: url,
          kidFriendly: kidFriendly,
        );
      }
      libraryTypeTab = type;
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

  Future<bool> deleteLibraryItem(LibraryContentItem item) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.deleteLibraryItem(item.itemId, type: item.type);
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

  // ---------------------------------------------------------------------------
  // S2.1 Timed Quizzes & Leaderboard
  // ---------------------------------------------------------------------------

  Future<void> setQuizFilters({
    int? subjectId,
    bool clearSubject = false,
    int? chapterId,
    bool clearChapter = false,
  }) async {
    if (clearSubject) {
      quizSubjectFilter = null;
    } else if (subjectId != null) {
      quizSubjectFilter = subjectId;
    }
    if (clearChapter) {
      quizChapterFilter = null;
    } else if (chapterId != null) {
      quizChapterFilter = chapterId;
    }
    await load();
  }

  Future<QuizDeckDetail?> fetchQuizDetail(int quizId) async {
    try {
      final detail = await _learningApi.getQuiz(quizId);
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      return detail;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      return null;
    }
  }

  Future<QuizAttemptOutcome?> submitQuizDeckAttempt(
    int quizId, {
    required List<QuizAnswerSubmission> answers,
    required int durationSeconds,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      final outcome = await _learningApi.submitQuizAttempt(
        quizId,
        answers: answers,
        durationSeconds: durationSeconds,
      );
      quizLeaderboard = await _learningApi.getQuizLeaderboard(
        subjectId: quizSubjectFilter,
        chapterId: quizChapterFilter,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return outcome;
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

  Future<bool> createQuizDeck({
    required int subjectId,
    required int chapterId,
    int? schoolDivId,
    required String title,
    String? description,
    required int timeLimitSeconds,
    required List<QuizQuestionDraft> questions,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.createQuiz(
        subjectId: subjectId,
        chapterId: chapterId,
        schoolDivId: schoolDivId,
        title: title,
        description: description,
        timeLimitSeconds: timeLimitSeconds,
        questions: questions,
      );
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

  Future<bool> deleteQuizDeck(int quizId) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.deleteQuiz(quizId);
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

  // ---------------------------------------------------------------------------
  // S2.2 Video Lectures + Timestamped Pop-Quizzes
  // ---------------------------------------------------------------------------

  Future<void> setVideoFilters({
    int? subjectId,
    bool clearSubject = false,
    bool? mineOnly,
  }) async {
    if (clearSubject) {
      videoSubjectFilter = null;
    } else if (subjectId != null) {
      videoSubjectFilter = subjectId;
    }
    if (mineOnly != null) videoMineOnly = mineOnly;
    await load();
  }

  Future<VideoLectureModel?> fetchVideoDetail(int lectureId) async {
    try {
      return await _learningApi.getVideoLecture(lectureId);
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      return null;
    }
  }

  Future<PopQuizAttemptOutcome?> submitPopQuizAttempt(
    int lectureId, {
    required int popQuizId,
    required String selectedOption,
  }) async {
    try {
      final outcome = await _learningApi.submitPopQuizAttempt(
        lectureId,
        popQuizId: popQuizId,
        selectedOption: selectedOption,
      );
      videoLeaderboard = await _learningApi.getVideoLeaderboard(
        subjectId: videoSubjectFilter,
      );
      final refreshed = await _learningApi.getVideoLecture(lectureId);
      final idx = videoLectures.indexWhere(
        (v) => v.videoLectureId == lectureId,
      );
      if (idx >= 0) {
        final copy = List<VideoLectureModel>.of(videoLectures);
        copy[idx] = refreshed;
        videoLectures = copy;
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      notifyListeners();
      return outcome;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    }
  }

  Future<bool> createVideoLecture({
    required int subjectId,
    required int chapterId,
    required String title,
    String? description,
    String? youtubeVideoId,
    String? videoUrl,
    required int durationSeconds,
    required List<VideoPopQuizDraft> checkpoints,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.createVideoLecture(
        subjectId: subjectId,
        chapterId: chapterId,
        title: title,
        description: description,
        youtubeVideoId: youtubeVideoId,
        videoUrl: videoUrl,
        durationSeconds: durationSeconds,
        checkpoints: checkpoints,
      );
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

  Future<bool> deleteVideoLecture(int lectureId) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.deleteVideoLecture(lectureId);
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

  // ---------------------------------------------------------------------------
  // S2.3 3D Flip-Card Flashcard Study Deck
  // ---------------------------------------------------------------------------

  Future<void> setFlashcardFilters({
    bool? favoritesOnly,
    int? chapterId,
    bool clearChapter = false,
  }) async {
    if (favoritesOnly != null) flashcardFavoritesOnly = favoritesOnly;
    if (clearChapter) {
      flashcardChapterFilter = null;
    } else if (chapterId != null) {
      flashcardChapterFilter = chapterId;
    }
    flashcardIndex = 0;
    isCurrentFlashcardFlipped = false;
    await load();
  }

  void setCurrentFlashcardFlipped(bool flipped) {
    isCurrentFlashcardFlipped = flipped;
    notifyListeners();
  }

  void nextFlashcard() {
    if (flashcards.isEmpty) return;
    flashcardIndex = (flashcardIndex + 1) % flashcards.length;
    isCurrentFlashcardFlipped = false;
    notifyListeners();
  }

  void previousFlashcard() {
    if (flashcards.isEmpty) return;
    flashcardIndex =
        (flashcardIndex - 1 + flashcards.length) % flashcards.length;
    isCurrentFlashcardFlipped = false;
    notifyListeners();
  }

  Future<bool> toggleFlashcardFavorite(
    int reviewId, {
    bool? desiredFavorite,
  }) async {
    try {
      final res = await _learningApi.toggleFlashcardFavorite(
        reviewId,
        isFavorite: desiredFavorite,
      );
      final idx = flashcards.indexWhere((c) => c.reviewId == reviewId);
      if (idx >= 0) {
        final copy = List<FlashcardDeckCard>.of(flashcards);
        if (flashcardFavoritesOnly && !res.isFavorite) {
          copy.removeAt(idx);
          if (flashcardIndex >= copy.length) {
            flashcardIndex = copy.isEmpty ? 0 : copy.length - 1;
          }
          isCurrentFlashcardFlipped = false;
        } else {
          copy[idx] = copy[idx].copyWith(
            isFavorite: res.isFavorite,
            favCount: res.favCount,
          );
        }
        flashcards = copy;
        notifyListeners();
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return res.isFavorite;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    }
  }

  Future<bool> createFlashcard({
    required int subjectId,
    required int chapterId,
    required String frontText,
    required String backText,
    String? hint,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.createFlashcard(
        subjectId: subjectId,
        chapterId: chapterId,
        frontText: frontText,
        backText: backText,
        hint: hint,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
      flashcardIndex = flashcards.isEmpty ? 0 : flashcards.length - 1;
      notifyListeners();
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

  Future<bool> deleteFlashcard(int reviewId) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.deleteFlashcard(reviewId);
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

  // ---------------------------------------------------------------------------
  // S2.4 Playable Turn-Based Conversation Games
  // ---------------------------------------------------------------------------

  Future<void> selectConversationGame(int gameId) async {
    try {
      activeConversationGame = await _learningApi.getConversationGame(gameId);
      lastTurnOutcome = null;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      notifyListeners();
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    }
  }

  Future<bool> createConversation(String title) async {
    isSaving = true;
    notifyListeners();
    try {
      final created = await _learningApi.createConversationGame(title: title);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
      await selectConversationGame(created.conversationGameId);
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

  Future<bool> createConversationPrompt({
    required String word,
    required String type,
    String? hint,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _learningApi.createConversationPrompt(
        word: word,
        type: type,
        hint: hint,
      );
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

  Future<ConversationTurnOutcome?> submitConversationTurn(
    int gameId,
    String responseText,
  ) async {
    isSaving = true;
    notifyListeners();
    try {
      final outcome = await _learningApi.playConversationTurn(
        gameId,
        responseText: responseText,
      );
      activeConversationGame = outcome.game;
      lastTurnOutcome = outcome;
      conversationLeaderboard = await _learningApi.getConversationLeaderboard();
      conversationsBundle = await _learningApi.listConversationGames();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return outcome;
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
