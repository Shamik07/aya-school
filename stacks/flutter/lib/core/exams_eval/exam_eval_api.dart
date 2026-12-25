import 'exam_eval_models.dart';

/// Stage 2 Phase 2B API contract covering 3-Tier Exams, Question Bank,
/// Multi-Section Question/Solution Paper `%PDF-1.4` Exporter, Answer-Sheet
/// Red-Pen Grader, Exam Coach Goals CRUD, and 360-Degree Evaluations.
abstract interface class ExamEvalApi {
  // ---------------------------------------------------------------------------
  // 3-Tier Exam Center (`unit` | `term` | `practice`)
  // ---------------------------------------------------------------------------
  Future<ThreeTierExamsBundle> listExams({ExamTier? tier});

  Future<UnifiedExamSummary> createExam({
    required ExamTier tier,
    required String title,
    String description = '',
    int? schoolDivId,
    int? subjectId,
    int maxScore = 100,
    int passingScore = 40,
    String examType = 'teacher',
    int? examMainId,
    List<int>? linkedExamIds,
    List<int>? chapterIds,
    String? startTime,
    String? endTime,
  });

  Future<UnifiedExamSummary> updateExam(
    int examId, {
    required ExamTier tier,
    String? title,
    String? description,
    int? maxScore,
    int? passingScore,
    bool? conductedOrLive,
  });

  Future<void> deleteExam(int examId, {required ExamTier tier});

  Future<Stage2ExamResultsBundle> getExamResults(int examId);

  // ---------------------------------------------------------------------------
  // Question Bank CRUD
  // ---------------------------------------------------------------------------
  Future<List<QuestionBankItem>> listQuestionBank({
    int? subjectId,
    int? chapterId,
    int? difficulty,
    bool? isMultipleChoice,
  });

  Future<QuestionBankItem> createQuestionBankItem({
    required int subjectId,
    required int chapterId,
    required String questionText,
    int difficulty = 2,
    int marks = 2,
    int timeNeeded = 3,
    bool isPublic = true,
    bool isMultipleChoice = true,
    QuestionBankOptions? options,
    String? correctChoice,
    String? answerText,
  });

  Future<QuestionBankItem> updateQuestionBankItem(
    int questionId, {
    String? questionText,
    String? answerText,
    int? difficulty,
    int? marks,
  });

  Future<void> deleteQuestionBankItem(int questionId);

  // ---------------------------------------------------------------------------
  // Multi-Section Question & Solution Papers + `%PDF-1.4` Export
  // ---------------------------------------------------------------------------
  Future<List<QuestionPaperSummary>> listQuestionPapers({
    int? examId,
    int? subjectId,
  });

  Future<QuestionPaperSummary> getQuestionPaper(int paperId);

  Future<QuestionPaperSummary> createQuestionPaper({
    int? examId,
    int? examPracticeId,
    int? subjectId,
    required String title,
    String instructions = 'Answer all questions clearly.',
    int durationMinutes = 60,
    bool isFinal = true,
    required List<PaperSectionDraft> sections,
  });

  Future<QuestionPaperExportResult> exportQuestionPaperPdf(
    int paperId, {
    String? questionPaperVisibility,
  });

  // ---------------------------------------------------------------------------
  // Answer-Sheet Submissions & Red-Pen Canvas Grading
  // ---------------------------------------------------------------------------
  Future<ExamSubmissionsBundle> listExamSubmissions(int examId);

  Future<ExamSubmissionRecord> submitAnswerSheets(
    int examId, {
    int? studentId,
    required List<int> documentIds,
  });

  Future<GradedSubmissionResult> gradeExamSubmission(
    int examId,
    int submissionId, {
    required double marksObtained,
    double? maxMarks,
    String? teacherRemarks,
    List<Map<String, dynamic>>? annotationsJson,
    String? annotatedPngBase64,
  });

  // ---------------------------------------------------------------------------
  // Exam Coach Student Goals CRUD
  // ---------------------------------------------------------------------------
  Future<List<ExamCoachGoalRecord>> listExamCoachGoals({int? studentId});

  Future<ExamCoachGoalRecord> createExamCoachGoal({
    int? studentId,
    required int subjectId,
    required int target,
    String? dateGoal,
  });

  Future<ExamCoachGoalRecord> updateExamCoachGoal(
    int goalId, {
    int? target,
    String? dateGoal,
  });

  Future<void> deleteExamCoachGoal(int goalId);

  // ---------------------------------------------------------------------------
  // 360-Degree 5-Dimension Evaluations & Reporting Hierarchy
  // ---------------------------------------------------------------------------
  Future<EvaluationsBundle> listEvaluations({
    EvaluationTargetType? targetType,
    int? targetId,
    String? evaluationMonth,
  });

  Future<EvaluationRecord> createEvaluation({
    required EvaluationTargetType targetType,
    required int targetId,
    int? subjectId,
    required String evaluationMonth,
    required EvaluationDimensions dimensions,
    String? strengthsNote,
    String? improvementNote,
  });

  Future<EvaluationHierarchyBundle> getEvaluationHierarchy();
}
