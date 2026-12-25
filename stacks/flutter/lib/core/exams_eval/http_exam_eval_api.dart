import '../api/aya_api_client.dart';
import 'exam_eval_api.dart';
import 'exam_eval_models.dart';

/// Production REST/OpenAPI client for Stage 2 Phase 2B Exams, Question Bank,
/// Question/Solution Paper `%PDF-1.4` Export, Red-Pen Answer-Sheet Grading,
/// Exam Coach Goals CRUD, and 360-Degree 5-Dimension Evaluations.
final class HttpExamEvalApi implements ExamEvalApi {
  const HttpExamEvalApi(this._client);

  final AyaApiClient _client;

  // ---------------------------------------------------------------------------
  // 3-Tier Exam Center (`unit` | `term` | `practice`)
  // ---------------------------------------------------------------------------

  @override
  Future<ThreeTierExamsBundle> listExams({ExamTier? tier}) async {
    final json = await _client.getJson(
      '/api/v1/exams',
      query: tier == null ? null : <String, String>{'tier': tier.wireValue},
    );
    return ThreeTierExamsBundle.fromJson(json);
  }

  @override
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
  }) async {
    final body = <String, dynamic>{
      'tier': tier.wireValue,
      'title': title.trim(),
      'description': description.trim(),
      'max_score': maxScore,
      'passing_score': passingScore,
      if (tier == ExamTier.practice) ...<String, dynamic>{
        'max_marks': maxScore,
        'passing_marks': passingScore,
      },
      if (schoolDivId != null) 'school_div_id': schoolDivId,
      if (subjectId != null) 'subject_id': subjectId,
      if (tier == ExamTier.unit) 'exam_type': examType,
      if (examMainId != null) 'exam_main_id': examMainId,
      if (linkedExamIds != null && linkedExamIds.isNotEmpty)
        'linked_exam_ids': linkedExamIds,
      if (chapterIds != null && chapterIds.isNotEmpty)
        'chapter_ids': chapterIds,
      if (startTime != null &&
          startTime.trim().isNotEmpty) ...<String, dynamic>{
        'exam_start_time': startTime.trim(),
        'exam_start_date': startTime.trim(),
      },
      if (endTime != null && endTime.trim().isNotEmpty) ...<String, dynamic>{
        'exam_end_time': endTime.trim(),
        'exam_end_date': endTime.trim(),
      },
    };
    final json = await _client.postJson('/api/v1/exams', body);
    return _parseCreatedOrUpdatedExam(json, fallbackTier: tier);
  }

  @override
  Future<UnifiedExamSummary> updateExam(
    int examId, {
    required ExamTier tier,
    String? title,
    String? description,
    int? maxScore,
    int? passingScore,
    bool? conductedOrLive,
  }) async {
    final body = <String, dynamic>{
      'tier': tier.wireValue,
      if (title != null) 'title': title.trim(),
      if (description != null) 'description': description.trim(),
      if (maxScore != null) ...<String, dynamic>{
        'max_score': maxScore,
        if (tier == ExamTier.practice) 'max_marks': maxScore,
      },
      if (passingScore != null) ...<String, dynamic>{
        'passing_score': passingScore,
        if (tier == ExamTier.practice) 'passing_marks': passingScore,
      },
      if (conductedOrLive != null) ...<String, dynamic>{
        if (tier == ExamTier.unit) 'exam_conducted': conductedOrLive,
        if (tier == ExamTier.term) 'conducted': conductedOrLive,
        if (tier == ExamTier.practice) 'is_live': conductedOrLive,
      },
    };
    final json = await _client.patchJson('/api/v1/exams/$examId', body);
    return _parseCreatedOrUpdatedExam(json, fallbackTier: tier);
  }

  @override
  Future<void> deleteExam(int examId, {required ExamTier tier}) async {
    await _client.deleteJson(
      '/api/v1/exams/$examId',
      query: <String, String>{'tier': tier.wireValue},
      body: <String, dynamic>{'tier': tier.wireValue},
    );
  }

  @override
  Future<Stage2ExamResultsBundle> getExamResults(int examId) async {
    final json = await _client.getJson('/api/v1/exams/$examId/results');
    return Stage2ExamResultsBundle.fromJson(json);
  }

  UnifiedExamSummary _parseCreatedOrUpdatedExam(
    Map<String, dynamic> json, {
    required ExamTier fallbackTier,
  }) {
    final resolvedTier =
        json['tier'] is String
            ? ExamTier.fromWire(json['tier'] as String?)
            : fallbackTier;
    if (resolvedTier == ExamTier.term &&
        json['exam_main'] is Map<String, dynamic>) {
      return UnifiedExamSummary.fromTerm(
        TermExamRecord.fromJson(json['exam_main'] as Map<String, dynamic>),
      );
    }
    if (resolvedTier == ExamTier.practice &&
        json['exam_practice'] is Map<String, dynamic>) {
      return UnifiedExamSummary.fromPractice(
        PracticeExamRecord.fromJson(
          json['exam_practice'] as Map<String, dynamic>,
        ),
      );
    }
    return UnifiedExamSummary.fromUnit(
      UnitExamRecord.fromJson(
        json['exam'] as Map<String, dynamic>? ?? const {},
      ),
    );
  }

  // ---------------------------------------------------------------------------
  // Question Bank CRUD
  // ---------------------------------------------------------------------------

  @override
  Future<List<QuestionBankItem>> listQuestionBank({
    int? subjectId,
    int? chapterId,
    int? difficulty,
    bool? isMultipleChoice,
  }) async {
    final query = <String, String>{
      if (subjectId != null) 'subject_id': '$subjectId',
      if (chapterId != null) 'chapter_id': '$chapterId',
      if (difficulty != null) 'difficulty': '$difficulty',
      if (isMultipleChoice != null)
        'is_multiple_choice': isMultipleChoice ? 'true' : 'false',
    };
    final json = await _client.getJson(
      '/api/v1/question-bank',
      query: query.isEmpty ? null : query,
    );
    final raw = json['questions'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) QuestionBankItem.fromJson(item),
    ];
  }

  @override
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
  }) async {
    final json = await _client.postJson('/api/v1/question-bank', {
      'subject_id': subjectId,
      'chapter_id': chapterId,
      'question_text': questionText.trim(),
      'difficulty': difficulty,
      'marks': marks,
      'time_needed': timeNeeded,
      'is_public': isPublic,
      'is_multiple_choice': isMultipleChoice,
      if (isMultipleChoice && options != null) 'options': options.toJson(),
      if (isMultipleChoice &&
          correctChoice != null &&
          correctChoice.trim().isNotEmpty)
        'correct_choice': correctChoice.trim().toLowerCase(),
      if (answerText != null && answerText.trim().isNotEmpty)
        'answer_text': answerText.trim(),
    });
    return QuestionBankItem.fromJson(
      json['question'] as Map<String, dynamic>? ?? const {},
    );
  }

  @override
  Future<QuestionBankItem> updateQuestionBankItem(
    int questionId, {
    String? questionText,
    String? answerText,
    int? difficulty,
    int? marks,
  }) async {
    final json = await _client.patchJson('/api/v1/question-bank/$questionId', {
      if (questionText != null) 'question_text': questionText.trim(),
      if (answerText != null) 'answer_text': answerText.trim(),
      if (difficulty != null) 'difficulty': difficulty,
      if (marks != null) 'marks': marks,
    });
    return QuestionBankItem.fromJson(
      json['question'] as Map<String, dynamic>? ?? const {},
    );
  }

  @override
  Future<void> deleteQuestionBankItem(int questionId) async {
    await _client.deleteJson('/api/v1/question-bank/$questionId');
  }

  // ---------------------------------------------------------------------------
  // Multi-Section Question & Solution Papers + `%PDF-1.4` Export
  // ---------------------------------------------------------------------------

  @override
  Future<List<QuestionPaperSummary>> listQuestionPapers({
    int? examId,
    int? subjectId,
  }) async {
    final query = <String, String>{
      if (examId != null) 'exam_id': '$examId',
      if (subjectId != null) 'subject_id': '$subjectId',
    };
    final json = await _client.getJson(
      '/api/v1/question-papers',
      query: query.isEmpty ? null : query,
    );
    final raw = json['question_papers'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) QuestionPaperSummary.fromJson(item),
    ];
  }

  @override
  Future<QuestionPaperSummary> getQuestionPaper(int paperId) async {
    final json = await _client.getJson('/api/v1/question-papers/$paperId');
    return QuestionPaperSummary.fromJson(
      json['question_paper'] as Map<String, dynamic>? ?? const {},
    );
  }

  @override
  Future<QuestionPaperSummary> createQuestionPaper({
    int? examId,
    int? examPracticeId,
    int? subjectId,
    required String title,
    String instructions = 'Answer all questions clearly.',
    int durationMinutes = 60,
    bool isFinal = true,
    required List<PaperSectionDraft> sections,
  }) async {
    final json = await _client.postJson('/api/v1/question-papers', {
      if (examId != null) 'exam_id': examId,
      if (examPracticeId != null) 'exam_practice_id': examPracticeId,
      if (subjectId != null) 'subject_id': subjectId,
      'title': title.trim(),
      'instructions': instructions.trim(),
      'duration_minutes': durationMinutes,
      'is_final': isFinal,
      'sections': [for (final s in sections) s.toJson()],
    });
    return QuestionPaperSummary.fromJson(
      json['question_paper'] as Map<String, dynamic>? ?? const {},
    );
  }

  @override
  Future<QuestionPaperExportResult> exportQuestionPaperPdf(
    int paperId, {
    String? questionPaperVisibility,
  }) async {
    final json = await _client
        .postJson('/api/v1/question-papers/$paperId/export-pdf', {
          if (questionPaperVisibility != null &&
              questionPaperVisibility.trim().isNotEmpty)
            'question_paper_visibility': questionPaperVisibility.trim(),
        });
    return QuestionPaperExportResult.fromJson(json);
  }

  // ---------------------------------------------------------------------------
  // Answer-Sheet Submissions & Red-Pen Canvas Grading
  // ---------------------------------------------------------------------------

  @override
  Future<ExamSubmissionsBundle> listExamSubmissions(int examId) async {
    final json = await _client.getJson('/api/v1/exams/$examId/submissions');
    return ExamSubmissionsBundle.fromJson(json);
  }

  @override
  Future<ExamSubmissionRecord> submitAnswerSheets(
    int examId, {
    int? studentId,
    required List<int> documentIds,
  }) async {
    final json = await _client.postJson('/api/v1/exams/$examId/submissions', {
      if (studentId != null) 'student_id': studentId,
      'document_ids': documentIds,
    });
    return ExamSubmissionRecord.fromJson(
      json['submission'] as Map<String, dynamic>? ?? const {},
    );
  }

  @override
  Future<GradedSubmissionResult> gradeExamSubmission(
    int examId,
    int submissionId, {
    required double marksObtained,
    double? maxMarks,
    String? teacherRemarks,
    List<Map<String, dynamic>>? annotationsJson,
    String? annotatedPngBase64,
  }) async {
    final json = await _client.postJson(
      '/api/v1/exams/$examId/submissions/$submissionId/grade',
      {
        'marks_obtained': marksObtained,
        if (maxMarks != null) 'max_marks': maxMarks,
        if (teacherRemarks != null && teacherRemarks.trim().isNotEmpty)
          'teacher_remarks': teacherRemarks.trim(),
        if (annotationsJson != null) 'annotations_json': annotationsJson,
        if (annotatedPngBase64 != null && annotatedPngBase64.trim().isNotEmpty)
          'annotated_png_base64': annotatedPngBase64.trim(),
      },
    );
    return GradedSubmissionResult.fromJson(json);
  }

  // ---------------------------------------------------------------------------
  // Exam Coach Student Goals CRUD
  // ---------------------------------------------------------------------------

  @override
  Future<List<ExamCoachGoalRecord>> listExamCoachGoals({int? studentId}) async {
    final json = await _client.getJson(
      '/api/v1/exam-coach/goals',
      query:
          studentId == null
              ? null
              : <String, String>{'student_id': '$studentId'},
    );
    final raw = json['goals'] as List<dynamic>? ?? const [];
    return [
      for (final g in raw)
        if (g is Map<String, dynamic>) ExamCoachGoalRecord.fromJson(g),
    ];
  }

  @override
  Future<ExamCoachGoalRecord> createExamCoachGoal({
    int? studentId,
    required int subjectId,
    required int target,
    String? dateGoal,
  }) async {
    final json = await _client.postJson('/api/v1/exam-coach/goals', {
      if (studentId != null) 'student_id': studentId,
      'subject_id': subjectId,
      'target': target,
      if (dateGoal != null && dateGoal.trim().isNotEmpty)
        'date_goal': dateGoal.trim(),
    });
    return ExamCoachGoalRecord.fromJson(
      json['goal'] as Map<String, dynamic>? ?? const {},
    );
  }

  @override
  Future<ExamCoachGoalRecord> updateExamCoachGoal(
    int goalId, {
    int? target,
    String? dateGoal,
  }) async {
    final json = await _client.patchJson('/api/v1/exam-coach/goals/$goalId', {
      if (target != null) 'target': target,
      if (dateGoal != null && dateGoal.trim().isNotEmpty)
        'date_goal': dateGoal.trim(),
    });
    return ExamCoachGoalRecord.fromJson(
      json['goal'] as Map<String, dynamic>? ?? const {},
    );
  }

  @override
  Future<void> deleteExamCoachGoal(int goalId) async {
    await _client.deleteJson('/api/v1/exam-coach/goals/$goalId');
  }

  // ---------------------------------------------------------------------------
  // 360-Degree 5-Dimension Evaluations & Reporting Hierarchy
  // ---------------------------------------------------------------------------

  @override
  Future<EvaluationsBundle> listEvaluations({
    EvaluationTargetType? targetType,
    int? targetId,
    String? evaluationMonth,
  }) async {
    final query = <String, String>{
      if (targetType != null) 'target_type': targetType.wireValue,
      if (targetId != null) 'target_id': '$targetId',
      if (evaluationMonth != null && evaluationMonth.trim().isNotEmpty)
        'evaluation_month': evaluationMonth.trim(),
    };
    final json = await _client.getJson(
      '/api/v1/evaluations',
      query: query.isEmpty ? null : query,
    );
    return EvaluationsBundle.fromJson(json);
  }

  @override
  Future<EvaluationRecord> createEvaluation({
    required EvaluationTargetType targetType,
    required int targetId,
    int? subjectId,
    required String evaluationMonth,
    required EvaluationDimensions dimensions,
    String? strengthsNote,
    String? improvementNote,
  }) async {
    final dimsMap = dimensions.toJson();
    final json = await _client.postJson('/api/v1/evaluations', {
      'target_type': targetType.wireValue,
      'target_id': targetId,
      if (subjectId != null) 'subject_id': subjectId,
      'evaluation_month': evaluationMonth.trim(),
      'dimensions': dimsMap,
      ...dimsMap,
      if (strengthsNote != null && strengthsNote.trim().isNotEmpty)
        'strengths_note': strengthsNote.trim(),
      if (improvementNote != null && improvementNote.trim().isNotEmpty)
        'improvement_note': improvementNote.trim(),
    });
    return EvaluationRecord.fromJson(
      json['evaluation'] as Map<String, dynamic>? ?? const {},
    );
  }

  @override
  Future<EvaluationHierarchyBundle> getEvaluationHierarchy() async {
    final json = await _client.getJson('/api/v1/evaluations/hierarchy');
    return EvaluationHierarchyBundle.fromJson(json);
  }
}
