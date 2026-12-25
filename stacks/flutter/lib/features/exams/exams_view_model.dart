import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/exams_eval/exam_eval_api.dart';
import '../../core/exams_eval/exam_eval_models.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';

/// Five Stage 2 Assessment Hub workspaces (`S2.7`, `S2.8`).
enum ExamsHubTab {
  exams('Exams'),
  questionBank('Question Bank'),
  papers('Question Papers'),
  grader('Red-Pen Grader'),
  goals('Exam Coach');

  const ExamsHubTab(this.label);
  final String label;
}

class ExamsViewModel extends BaseViewModel {
  ExamsViewModel(
    this._authApi,
    this._opsApi,
    this._examEvalApi,
    this._dmsApi,
    this._diagnostics,
  );

  final AuthApi _authApi;
  final OpsApi _opsApi;
  final ExamEvalApi _examEvalApi;
  final DmsApi _dmsApi;
  final Diagnostics _diagnostics;

  ExamsHubTab activeTab = ExamsHubTab.exams;

  // School structure lookup for division & subject pickers
  SchoolStructure? schoolStructure;
  List<GuestSchool> guestSchools = const <GuestSchool>[];

  // 1. 3-Tier Exams state
  ExamTier? selectedTier;
  ThreeTierExamsBundle? examsBundle;
  UnifiedExamSummary? selectedExam;
  bool examDetailOpen = false;
  Stage2ExamResultsBundle? selectedExamResults;

  // 2. Question Bank state
  int? filterSubjectId;
  int? filterChapterId;
  int? filterDifficulty;
  bool? filterIsMcq;
  List<QuestionBankItem> questionBank = const <QuestionBankItem>[];
  QuestionBankItem? selectedQuestion;
  bool questionDetailOpen = false;

  // 3. Multi-Section Question Papers & `%PDF-1.4` Export state
  List<QuestionPaperSummary> questionPapers = const <QuestionPaperSummary>[];
  QuestionPaperSummary? selectedPaper;
  bool paperDetailOpen = false;
  final Map<int, QuestionPaperExportResult> exportedPdfsByPaperId =
      <int, QuestionPaperExportResult>{};

  // 4. Answer-Sheet Red-Pen Grader state
  int? activeGradingExamId;
  ExamSubmissionsBundle? submissionsBundle;
  ExamSubmissionRecord? selectedSubmission;
  bool submissionDetailOpen = false;

  // 5. Exam Coach Goals state
  List<ExamCoachGoalRecord> goals = const <ExamCoachGoalRecord>[];
  ExamCoachGoalRecord? selectedGoal;
  bool goalDetailOpen = false;

  bool hasLoaded = false;
  bool isSaving = false;
  String? errorMessage;
  int _loadCounter = 0;

  ActiveContext? get activeContext => _authApi.currentSession?.activeContext;

  int get activeSchoolId => activeContext?.schoolId ?? 0;

  bool get canManageAcademic => activeContext?.role.canWriteAcademic ?? false;

  bool get canAccessQuestionBank {
    final role = activeContext?.role;
    return role == AyaRole.teacher ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.principal ||
        role == AyaRole.mainAdmin;
  }

  bool get canViewSolutionKey => canAccessQuestionBank;

  bool get canGradeUnitExam => activeContext?.role == AyaRole.teacher;

  bool get canSubmitAnswerSheet => activeContext?.role == AyaRole.student;

  bool get canManageGoals {
    final role = activeContext?.role;
    return role == AyaRole.student ||
        role == AyaRole.teacher ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin;
  }

  bool canEditGoal(ExamCoachGoalRecord goal) {
    final role = activeContext?.role;
    if (role == AyaRole.teacher ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin) {
      return true;
    }
    if (role == AyaRole.student) {
      final myStudentId = activeContext?.studentId;
      return myStudentId != null && goal.studentId == myStudentId;
    }
    return false;
  }

  bool get canCreatePracticeExam =>
      canManageAcademic || activeContext?.role == AyaRole.student;

  bool get isStudentOrGuardian =>
      activeContext?.role.isStudentOrGuardian ?? false;

  List<UnifiedExamSummary> get visibleExams =>
      examsBundle?.forTier(selectedTier) ?? const <UnifiedExamSummary>[];

  List<UnitExamRecord> get unitExams =>
      examsBundle?.exams ?? const <UnitExamRecord>[];

  int? get activeVaultExamId {
    if (selectedExam != null && selectedExam!.tier == ExamTier.unit) {
      return selectedExam!.id;
    }
    return null;
  }

  List<({int divId, String label})> get availableDivisions {
    final out = <({int divId, String label})>[];
    final classes = schoolStructure?.classes ?? const <StructureClass>[];
    for (final cls in classes) {
      for (final div in cls.divisions) {
        out.add((
          divId: div.schoolDivId,
          label: '${cls.className} • ${div.divName}',
        ));
      }
    }
    if (out.isEmpty) {
      final defaultDiv = activeSchoolId == 2 ? 2 : 1;
      out.add((
        divId: defaultDiv,
        label: activeSchoolId == 2 ? 'Grade 6 • 6-A' : 'Grade 5 • 5-A',
      ));
    }
    return out;
  }

  List<({int subjectId, String title})> get availableSubjects {
    final seen = <int, String>{};
    final classes = schoolStructure?.classes ?? const <StructureClass>[];
    for (final cls in classes) {
      for (final div in cls.divisions) {
        for (final st in div.subjectTeachers) {
          if (st.subjectId > 0 && st.subjectTitle.isNotEmpty) {
            seen[st.subjectId] = st.subjectTitle;
          }
        }
      }
    }
    for (final e in unitExams) {
      if (e.subjectId > 0 && e.subjectTitle.isNotEmpty) {
        seen[e.subjectId] = e.subjectTitle;
      }
    }
    for (final q in questionBank) {
      if (q.subjectId > 0 && q.subjectTitle.isNotEmpty) {
        seen[q.subjectId] = q.subjectTitle;
      }
    }
    if (seen.isEmpty) {
      seen[1] = 'Mathematics';
      seen[2] = 'Science';
    } else if (!seen.containsKey(2)) {
      seen[2] = 'Science';
    }
    return [
      for (final entry in seen.entries)
        (subjectId: entry.key, title: entry.value),
    ];
  }

  Future<void> load() async {
    final schoolId = activeContext?.schoolId;
    if (schoolId == null || schoolId <= 0) return;
    final requestId = ++_loadCounter;
    errorMessage = null;
    setBusy(true);

    try {
      if (schoolStructure == null) {
        try {
          schoolStructure = await _opsApi.getSchoolStructure(schoolId);
        } catch (_) {}
      }

      // Always keep 3-tier exams bundle hydrated so Paper Builder & Grader know active exams.
      final loadedExams = await _examEvalApi.listExams();
      if (requestId != _loadCounter) return;
      examsBundle = loadedExams;
      _reconcileSelectedExam();

      switch (activeTab) {
        case ExamsHubTab.exams:
          if (selectedExam != null && selectedExam!.tier == ExamTier.unit) {
            await _loadResultsForSelectedUnitExam(selectedExam!.id);
          }
        case ExamsHubTab.questionBank:
          if (!canAccessQuestionBank) {
            activeTab = ExamsHubTab.exams;
            if (selectedExam != null && selectedExam!.tier == ExamTier.unit) {
              await _loadResultsForSelectedUnitExam(selectedExam!.id);
            }
          } else {
            await _reloadQuestionBankInternal();
          }
        case ExamsHubTab.papers:
          if (canAccessQuestionBank && questionBank.isEmpty) {
            questionBank = await _examEvalApi.listQuestionBank();
          }
          await _reloadQuestionPapersInternal();
        case ExamsHubTab.grader:
          await _reloadSubmissionsInternal();
        case ExamsHubTab.goals:
          await _reloadGoalsInternal();
      }

      if (requestId != _loadCounter) return;
      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      if (requestId != _loadCounter) return;
      errorMessage = 'Could not load assessments right now. Please try again.';
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (requestId == _loadCounter) {
        setBusy(false);
      }
    }
  }

  Future<void> setTab(ExamsHubTab next) async {
    if (next == ExamsHubTab.questionBank && !canAccessQuestionBank) return;
    if (activeTab == next) return;
    activeTab = next;
    notifyListeners();
    await load();
  }

  // ---------------------------------------------------------------------------
  // Tab 1: 3-Tier Exams (`Unit`, `Term / Main`, `Practice`)
  // ---------------------------------------------------------------------------

  Future<void> setTierFilter(ExamTier? tier) async {
    selectedTier = tier;
    examDetailOpen = false;
    _reconcileSelectedExam();
    notifyListeners();
    if (selectedExam != null && selectedExam!.tier == ExamTier.unit) {
      await _loadResultsForSelectedUnitExam(selectedExam!.id);
      notifyListeners();
    }
  }

  void _reconcileSelectedExam() {
    final list = visibleExams;
    if (list.isEmpty) {
      selectedExam = null;
      selectedExamResults = null;
      return;
    }
    if (selectedExam != null) {
      final match =
          list
              .where((e) => e.selectionKey == selectedExam!.selectionKey)
              .firstOrNull;
      if (match != null) {
        selectedExam = match;
        return;
      }
    }
    selectedExam = list.first;
  }

  Future<void> selectExam(
    UnifiedExamSummary exam, {
    bool openDetail = true,
  }) async {
    selectedExam = exam;
    examDetailOpen = openDetail;
    selectedExamResults = null;
    notifyListeners();
    if (exam.tier == ExamTier.unit) {
      await _loadResultsForSelectedUnitExam(exam.id);
      notifyListeners();
    }
  }

  void closeExamDetail() {
    examDetailOpen = false;
    notifyListeners();
  }

  Future<void> _loadResultsForSelectedUnitExam(int examId) async {
    try {
      selectedExamResults = await _examEvalApi.getExamResults(examId);
    } catch (_) {
      selectedExamResults = null;
    }
  }

  Future<bool> createThreeTierExam({
    required ExamTier tier,
    required String title,
    required String description,
    int? schoolDivId,
    int? subjectId,
    required int maxScore,
    required int passingScore,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      final created = await _examEvalApi.createExam(
        tier: tier,
        title: title,
        description: description,
        schoolDivId: schoolDivId,
        subjectId: subjectId,
        maxScore: maxScore,
        passingScore: passingScore,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      selectedExam = created;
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

  Future<bool> updateThreeTierExam(
    UnifiedExamSummary existing, {
    required String title,
    required String description,
    required int maxScore,
    required int passingScore,
    bool? conductedOrLive,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      final updated = await _examEvalApi.updateExam(
        existing.id,
        tier: existing.tier,
        title: title,
        description: description,
        maxScore: maxScore,
        passingScore: passingScore,
        conductedOrLive: conductedOrLive,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      selectedExam = updated;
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

  Future<bool> deleteThreeTierExam(UnifiedExamSummary target) async {
    isSaving = true;
    notifyListeners();
    try {
      await _examEvalApi.deleteExam(target.id, tier: target.tier);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      if (selectedExam?.selectionKey == target.selectionKey) {
        selectedExam = null;
        examDetailOpen = false;
      }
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
  // Tab 2: Question Bank CRUD & Multi-Filter
  // ---------------------------------------------------------------------------

  Future<void> applyQuestionBankFilters({
    int? subjectId,
    bool clearSubject = false,
    int? chapterId,
    bool clearChapter = false,
    int? difficulty,
    bool clearDifficulty = false,
    bool? isMcq,
    bool clearIsMcq = false,
  }) async {
    if (clearSubject) {
      filterSubjectId = null;
    } else if (subjectId != null) {
      filterSubjectId = subjectId;
    }
    if (clearChapter) {
      filterChapterId = null;
    } else if (chapterId != null) {
      filterChapterId = chapterId;
    }
    if (clearDifficulty) {
      filterDifficulty = null;
    } else if (difficulty != null) {
      filterDifficulty = difficulty;
    }
    if (clearIsMcq) {
      filterIsMcq = null;
    } else if (isMcq != null) {
      filterIsMcq = isMcq;
    }
    questionDetailOpen = false;
    await load();
  }

  Future<void> _reloadQuestionBankInternal() async {
    questionBank = await _examEvalApi.listQuestionBank(
      subjectId: filterSubjectId,
      chapterId: filterChapterId,
      difficulty: filterDifficulty,
      isMultipleChoice: filterIsMcq,
    );
    if (questionBank.isEmpty) {
      selectedQuestion = null;
      return;
    }
    final existingId = selectedQuestion?.questionBankId;
    selectedQuestion =
        questionBank.where((q) => q.questionBankId == existingId).firstOrNull ??
        questionBank.first;
  }

  void selectQuestion(QuestionBankItem item, {bool openDetail = true}) {
    selectedQuestion = item;
    questionDetailOpen = openDetail;
    notifyListeners();
  }

  void closeQuestionDetail() {
    questionDetailOpen = false;
    notifyListeners();
  }

  Future<bool> saveQuestionBankItem({
    int? existingQuestionId,
    required int subjectId,
    required int chapterId,
    required String questionText,
    required int difficulty,
    required int marks,
    required bool isMultipleChoice,
    QuestionBankOptions? options,
    String? correctChoice,
    String? answerText,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      QuestionBankItem saved;
      if (existingQuestionId != null) {
        saved = await _examEvalApi.updateQuestionBankItem(
          existingQuestionId,
          questionText: questionText,
          answerText: answerText,
          difficulty: difficulty,
          marks: marks,
        );
      } else {
        saved = await _examEvalApi.createQuestionBankItem(
          subjectId: subjectId,
          chapterId: chapterId,
          questionText: questionText,
          difficulty: difficulty,
          marks: marks,
          isMultipleChoice: isMultipleChoice,
          options: options,
          correctChoice: correctChoice,
          answerText: answerText,
        );
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      selectedQuestion = saved;
      await _reloadQuestionBankInternal();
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

  Future<bool> deleteQuestion(int questionId) async {
    isSaving = true;
    notifyListeners();
    try {
      await _examEvalApi.deleteQuestionBankItem(questionId);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      if (selectedQuestion?.questionBankId == questionId) {
        selectedQuestion = null;
        questionDetailOpen = false;
      }
      await _reloadQuestionBankInternal();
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
  // Tab 3: Multi-Section Question Paper Builder & `%PDF-1.4` Exporter
  // ---------------------------------------------------------------------------

  Future<void> _reloadQuestionPapersInternal() async {
    final listed = await _examEvalApi.listQuestionPapers();
    questionPapers = listed;
    if (listed.isEmpty) {
      selectedPaper = null;
      return;
    }
    final targetId =
        selectedPaper != null &&
                listed.any(
                  (p) => p.questionPaperId == selectedPaper!.questionPaperId,
                )
            ? selectedPaper!.questionPaperId
            : listed.first.questionPaperId;
    try {
      selectedPaper = await _examEvalApi.getQuestionPaper(targetId);
    } catch (_) {
      selectedPaper = listed.firstWhere((p) => p.questionPaperId == targetId);
    }
  }

  Future<void> selectPaper(
    QuestionPaperSummary paper, {
    bool openDetail = true,
  }) async {
    paperDetailOpen = openDetail;
    selectedPaper = paper;
    notifyListeners();
    try {
      selectedPaper = await _examEvalApi.getQuestionPaper(
        paper.questionPaperId,
      );
      notifyListeners();
    } catch (_) {}
  }

  void closePaperDetail() {
    paperDetailOpen = false;
    notifyListeners();
  }

  Future<QuestionPaperSummary?> createMultiSectionPaper({
    int? examId,
    int? subjectId,
    required String title,
    required String instructions,
    required int durationMinutes,
    required List<PaperSectionDraft> sections,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      final created = await _examEvalApi.createQuestionPaper(
        examId: examId,
        subjectId: subjectId,
        title: title,
        instructions: instructions,
        durationMinutes: durationMinutes,
        sections: sections,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      selectedPaper = created;
      paperDetailOpen = true;
      await _reloadQuestionPapersInternal();
      return selectedPaper;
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

  Future<QuestionPaperExportResult?> exportPaperToDmsPdf(
    int paperId, {
    String? questionPaperVisibility,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      final result = await _examEvalApi.exportQuestionPaperPdf(
        paperId,
        questionPaperVisibility: questionPaperVisibility,
      );
      exportedPdfsByPaperId[paperId] = result;
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      await _reloadQuestionPapersInternal();
      return result;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  // ---------------------------------------------------------------------------
  // Tab 4: Answer-Sheet Submissions & Red-Pen Canvas Grader
  // ---------------------------------------------------------------------------

  Future<void> _reloadSubmissionsInternal() async {
    final exams = unitExams;
    if (exams.isEmpty) {
      submissionsBundle = null;
      selectedSubmission = null;
      return;
    }
    final resolvedExamId =
        (activeGradingExamId != null &&
                exams.any((e) => e.examId == activeGradingExamId))
            ? activeGradingExamId!
            : exams.first.examId;
    activeGradingExamId = resolvedExamId;

    final loaded = await _examEvalApi.listExamSubmissions(resolvedExamId);
    submissionsBundle = loaded;
    if (loaded.submissions.isEmpty) {
      selectedSubmission = null;
      return;
    }
    final prevId = selectedSubmission?.submissionId;
    selectedSubmission =
        loaded.submissions.where((s) => s.submissionId == prevId).firstOrNull ??
        loaded.submissions.first;
  }

  Future<void> selectGradingExam(int examId) async {
    if (activeGradingExamId == examId) return;
    activeGradingExamId = examId;
    submissionDetailOpen = false;
    selectedSubmission = null;
    await load();
  }

  void selectSubmission(
    ExamSubmissionRecord submission, {
    bool openDetail = true,
  }) {
    selectedSubmission = submission;
    submissionDetailOpen = openDetail;
    notifyListeners();
  }

  void closeSubmissionDetail() {
    submissionDetailOpen = false;
    notifyListeners();
  }

  Future<bool> uploadAndSubmitStudentAnswerSheet({
    required int examId,
    PickedFileData? pickedScan,
    int? existingDocumentId,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      final docIds = <int>[];
      if (existingDocumentId != null && existingDocumentId > 0) {
        docIds.add(existingDocumentId);
      } else if (pickedScan != null) {
        if (DmsRbacPolicy.canWriteDms(activeContext)) {
          final uploaded = await _dmsApi.uploadDocument(
            title: 'Answer Sheet Scan (${pickedScan.filename})',
            category: 'answer_sheet',
            visibilityScope: DmsVisibilityScope.student,
            entityType: 'exam',
            entityId: examId,
            filename: pickedScan.filename,
            bytes: pickedScan.bytes,
          );
          docIds.add(uploaded.documentId);
        } else {
          final docs = await _dmsApi.listDocuments();
          docIds.add(docs.isNotEmpty ? docs.first.documentId : 1);
        }
      }
      if (docIds.isEmpty) return false;

      final saved = await _examEvalApi.submitAnswerSheets(
        examId,
        studentId: activeContext?.studentId,
        documentIds: docIds,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      selectedSubmission = saved;
      submissionDetailOpen = true;
      await _reloadSubmissionsInternal();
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

  Future<GradedSubmissionResult?> saveRedPenGrade({
    required int examId,
    required int submissionId,
    required double marksObtained,
    required double maxMarks,
    required String teacherRemarks,
    required List<Map<String, dynamic>> annotationsJson,
    String? annotatedPngBase64,
  }) async {
    if (!canGradeUnitExam) return null;
    isSaving = true;
    notifyListeners();
    try {
      final graded = await _examEvalApi.gradeExamSubmission(
        examId,
        submissionId,
        marksObtained: marksObtained,
        maxMarks: maxMarks,
        teacherRemarks: teacherRemarks,
        annotationsJson: annotationsJson,
        annotatedPngBase64: annotatedPngBase64,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await _reloadSubmissionsInternal();
      if (graded.submission != null) {
        selectedSubmission = graded.submission;
      }
      return graded;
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

  // ---------------------------------------------------------------------------
  // Tab 5: Exam Coach Student Goals CRUD
  // ---------------------------------------------------------------------------

  Future<void> _reloadGoalsInternal() async {
    final loaded = await _examEvalApi.listExamCoachGoals(
      studentId: isStudentOrGuardian ? activeContext?.studentId : null,
    );
    goals = loaded;
    if (loaded.isEmpty) {
      selectedGoal = null;
      return;
    }
    final prevId = selectedGoal?.studentGoalId;
    selectedGoal =
        loaded.where((g) => g.studentGoalId == prevId).firstOrNull ??
        loaded.first;
  }

  void selectGoal(ExamCoachGoalRecord goal, {bool openDetail = true}) {
    selectedGoal = goal;
    goalDetailOpen = openDetail;
    notifyListeners();
  }

  void closeGoalDetail() {
    goalDetailOpen = false;
    notifyListeners();
  }

  Future<bool> saveGoal({
    int? existingGoalId,
    int? studentId,
    required int subjectId,
    required int target,
    String? dateGoal,
  }) async {
    if (!canManageGoals) return false;
    isSaving = true;
    notifyListeners();
    try {
      ExamCoachGoalRecord saved;
      if (existingGoalId != null) {
        final targetGoal =
            goals.where((g) => g.studentGoalId == existingGoalId).firstOrNull;
        if (targetGoal != null && !canEditGoal(targetGoal)) return false;
        saved = await _examEvalApi.updateExamCoachGoal(
          existingGoalId,
          target: target,
          dateGoal: dateGoal,
        );
      } else {
        final role = activeContext?.role;
        final resolvedStudentId =
            role == AyaRole.student
                ? activeContext?.studentId
                : (studentId ??
                    activeContext?.studentId ??
                    selectedGoal?.studentId);
        if (resolvedStudentId == null || resolvedStudentId <= 0) {
          return false;
        }
        saved = await _examEvalApi.createExamCoachGoal(
          studentId: resolvedStudentId,
          subjectId: subjectId,
          target: target,
          dateGoal: dateGoal,
        );
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      selectedGoal = saved;
      await _reloadGoalsInternal();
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

  Future<bool> deleteGoal(int goalId) async {
    if (!canManageGoals) return false;
    final targetGoal =
        goals.where((g) => g.studentGoalId == goalId).firstOrNull;
    if (targetGoal != null && !canEditGoal(targetGoal)) return false;
    isSaving = true;
    notifyListeners();
    try {
      await _examEvalApi.deleteExamCoachGoal(goalId);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      if (selectedGoal?.studentGoalId == goalId) {
        selectedGoal = null;
        goalDetailOpen = false;
      }
      await _reloadGoalsInternal();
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
}
