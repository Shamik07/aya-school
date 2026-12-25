import 'dart:convert';
import 'dart:typed_data';

import '../api/api_exception.dart';
import '../auth/auth_api.dart';
import '../auth/session.dart';
import '../dms/dms_api.dart';
import '../dms/dms_models.dart';
import 'exam_eval_api.dart';
import 'exam_eval_models.dart';

/// Deterministic dev/test mock for Stage 2 Phase 2B Exams, Question Bank,
/// Question/Solution Paper `%PDF-1.4` Generator, Red-Pen Answer-Sheet Grader,
/// Exam Coach Goals, and 360-Degree 5-Dimension Evaluations.
final class MockExamEvalApi implements ExamEvalApi {
  MockExamEvalApi({
    required AuthApi authApi,
    DmsApi? dmsApi,
    this.latency = Duration.zero,
  }) : _authApi = authApi,
       _dmsApi = dmsApi {
    _seedInitialData();
  }

  final AuthApi _authApi;
  DmsApi? _dmsApi;
  final Duration latency;

  /// Links the active [DmsApi] so exported `%PDF-1.4` Question/Solution papers
  /// and annotated PNG answer sheets appear directly in DMS preview & vaults.
  void bindDmsIfUnset(DmsApi dmsApi) {
    _dmsApi ??= dmsApi;
  }

  final List<UnitExamRecord> _unitExams = <UnitExamRecord>[];
  final List<TermExamRecord> _termExams = <TermExamRecord>[];
  final List<PracticeExamRecord> _practiceExams = <PracticeExamRecord>[];
  final Map<int, List<Stage2ExamResultEntry>> _resultsByExam =
      <int, List<Stage2ExamResultEntry>>{};
  final List<QuestionBankItem> _questionBank = <QuestionBankItem>[];
  final List<QuestionPaperSummary> _questionPapers = <QuestionPaperSummary>[];
  final List<ExamSubmissionRecord> _submissions = <ExamSubmissionRecord>[];
  final List<ExamCoachGoalRecord> _goals = <ExamCoachGoalRecord>[];
  final List<EvaluationRecord> _evaluations = <EvaluationRecord>[];

  int _nextExamId = 110;
  int _nextTermId = 310;
  int _nextPracticeId = 410;
  int _nextResultId = 910;
  int _nextQuestionId = 510;
  int _nextPaperId = 610;
  int _nextSectionId = 650;
  int _nextSubmissionId = 710;
  int _nextGoalId = 810;
  int _nextEvaluationId = 950;
  int _nextMockDmsDocId = 4000;

  static String _subjectTitleFor(int? subjectId) => switch (subjectId) {
    1 => 'Mathematics',
    2 => 'Science',
    3 => 'English Language',
    _ => 'Subject #${subjectId ?? 1}',
  };

  static String _chapterTitleFor(int? chapterId) => switch (chapterId) {
    1 => 'Fractions & Decimals',
    2 => 'Photosynthesis & Plant Life',
    3 => 'Grammar & Comprehension',
    _ => 'Chapter #${chapterId ?? 1}',
  };

  static String _divisionNameFor(int? divId) => switch (divId) {
    1 => '5-A',
    2 => '6-A',
    _ => 'Div #${divId ?? 1}',
  };

  static String _studentNameFor(int studentId) => switch (studentId) {
    1001 => 'Asha Patel',
    1002 => 'Rohan Patel',
    _ => 'Student #$studentId',
  };

  static String _targetNameFor(EvaluationTargetType type, int targetId) {
    return switch (type) {
      EvaluationTargetType.student => _studentNameFor(targetId),
      EvaluationTargetType.teacher => switch (targetId) {
        3001 => 'Kabir Sharma',
        3002 => 'Ananya Verma',
        _ => 'Teacher #$targetId',
      },
      EvaluationTargetType.staff => switch (targetId) {
        4001 => 'Priya Kulkarni',
        4002 => 'Vikram Joshi',
        _ => 'Staff #$targetId',
      },
    };
  }

  static Uint8List buildExamPaperPdfBytes({
    required String schoolName,
    required String paperTitle,
    required String badgeLabel,
    required String subjectTitle,
    required int durationMinutes,
    required int totalMarks,
    required List<String> lines,
  }) {
    String esc(String s) =>
        s.replaceAll(r'\', r'\\').replaceAll('(', r'\(').replaceAll(')', r'\)');

    final stream =
        StringBuffer()
          ..writeln('BT')
          ..writeln('/F1 14 Tf')
          ..writeln('48 780 Td')
          ..writeln('(${esc(schoolName)} - ${esc(badgeLabel)}) Tj')
          ..writeln('0 -20 Td')
          ..writeln('(${esc(paperTitle)}) Tj')
          ..writeln('/F1 10 Tf')
          ..writeln('0 -16 Td')
          ..writeln(
            '(Subject: ${esc(subjectTitle)} | Duration: $durationMinutes mins | Max Marks: $totalMarks) Tj',
          );
    for (final line in lines.take(36)) {
      if (line.trim().isEmpty) {
        stream.writeln('0 -8 Td');
      } else {
        stream
          ..writeln('0 -14 Td')
          ..writeln('(${esc(line)}) Tj');
      }
    }
    stream.writeln('ET');

    final content = stream.toString();
    final rawPdf =
        '%PDF-1.4\n'
        '1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n'
        '2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n'
        '3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] '
        '/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >> endobj\n'
        '4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n'
        '5 0 obj << /Length ${content.length} >>\nstream\n'
        '$content'
        'endstream\nendobj\n'
        'xref\n0 6\n0000000000 65535 f \n'
        'trailer << /Size 6 /Root 1 0 R >>\nstartxref\n0\n%%EOF\n';
    return Uint8List.fromList(utf8.encode(rawPdf));
  }

  void _seedInitialData() {
    _unitExams.addAll(const <UnitExamRecord>[
      UnitExamRecord(
        examId: 101,
        schoolId: 1,
        subjectId: 1,
        subjectTitle: 'Mathematics',
        schoolDivId: 1,
        divName: '5-A',
        examType: 'teacher',
        title: 'Unit 1 Fractions & Decimals Test',
        description:
            'Equivalent fractions, LCM steps, and decimal conversions.',
        maxScore: 50,
        passingScore: 20,
        examConducted: true,
        resultsUploaded: true,
        examStartTime: '2026-12-15T09:00:00Z',
        examEndTime: '2026-12-15T10:30:00Z',
      ),
      UnitExamRecord(
        examId: 102,
        schoolId: 1,
        subjectId: 2,
        subjectTitle: 'Science',
        schoolDivId: 1,
        divName: '5-A',
        examType: 'school',
        title: 'Unit 2 Plant Biology Assessment',
        description: 'Photosynthesis cycle, leaf anatomy, and plant nutrition.',
        maxScore: 40,
        passingScore: 16,
        examConducted: false,
        resultsUploaded: false,
        examStartTime: '2026-12-28T09:00:00Z',
        examEndTime: '2026-12-28T10:15:00Z',
      ),
      UnitExamRecord(
        examId: 201,
        schoolId: 2,
        subjectId: 2,
        subjectTitle: 'Science',
        schoolDivId: 2,
        divName: '6-A',
        examType: 'teacher',
        title: 'Riverbend Ecology Checkpoint',
        description: 'Freshwater ecosystems and food webs.',
        maxScore: 50,
        passingScore: 20,
        examConducted: true,
        resultsUploaded: true,
      ),
    ]);

    _termExams.add(
      const TermExamRecord(
        examMainId: 301,
        schoolId: 1,
        schoolDivId: 1,
        title: 'Term 1 Half-Yearly Examination',
        description: 'Consolidated Grade 5-A mid-year board assessment.',
        maxScore: 100,
        passingScore: 40,
        conducted: true,
        resultsUploaded: true,
        linkedExamIds: <int>[101, 102],
        examStartDate: '2026-12-10T09:00:00Z',
        examEndDate: '2026-12-18T12:00:00Z',
      ),
    );

    _practiceExams.add(
      const PracticeExamRecord(
        examPracticeId: 401,
        schoolId: 1,
        schoolDivId: 1,
        courseYearId: 1,
        subjectId: 1,
        subjectTitle: 'Mathematics',
        title: 'Fractions Speed Drill',
        description: 'Self-paced chapter practice set on equivalent fractions.',
        maxMarks: 25,
        passingMarks: 10,
        isLive: true,
        chapterIds: <int>[1],
        startTime: '2026-12-01T00:00:00Z',
        endTime: '2027-01-01T00:00:00Z',
      ),
    );

    _resultsByExam[101] = <Stage2ExamResultEntry>[
      const Stage2ExamResultEntry(
        examResultId: 901,
        studentId: 1001,
        studentName: 'Asha Patel',
        rollNumber: 1,
        rank: 1,
        obtainedScore: 46,
        maxScore: 50,
        passingScore: 20,
        teacherCommentTitle: 'Red-Pen Graded',
        teacherComment: 'Clear denominator steps and neat working!',
      ),
      const Stage2ExamResultEntry(
        examResultId: 902,
        studentId: 1002,
        studentName: 'Rohan Patel',
        rollNumber: 2,
        rank: 2,
        obtainedScore: 39,
        maxScore: 50,
        passingScore: 20,
        teacherCommentTitle: 'Good Effort',
        teacherComment: 'Review simplifying improper fractions.',
      ),
    ];

    const q1 = QuestionBankItem(
      questionBankId: 501,
      schoolId: 1,
      subjectId: 1,
      subjectTitle: 'Mathematics',
      chapterId: 1,
      chapterTitle: 'Fractions & Decimals',
      difficulty: 2,
      marks: 2,
      timeNeeded: 2,
      usedCount: 1,
      isMultipleChoice: true,
      questionText: 'Which fraction is equivalent to 3/4?',
      options: QuestionBankOptions(a: '6/8', b: '5/8', c: '4/6', d: '2/5'),
      correctChoice: 'a',
      answerText: 'Multiply numerator and denominator by 2 to obtain 6/8.',
    );
    const q2 = QuestionBankItem(
      questionBankId: 502,
      schoolId: 1,
      subjectId: 1,
      subjectTitle: 'Mathematics',
      chapterId: 1,
      chapterTitle: 'Fractions & Decimals',
      difficulty: 3,
      marks: 2,
      timeNeeded: 3,
      usedCount: 1,
      isMultipleChoice: true,
      questionText: 'Convert 0.75 into its simplest fraction.',
      options: QuestionBankOptions(a: '1/4', b: '3/4', c: '7/5', d: '3/5'),
      correctChoice: 'b',
      answerText: '0.75 = 75/100 = 3/4 after dividing by 25.',
    );
    const q3 = QuestionBankItem(
      questionBankId: 503,
      schoolId: 1,
      subjectId: 1,
      subjectTitle: 'Mathematics',
      chapterId: 1,
      chapterTitle: 'Fractions & Decimals',
      difficulty: 4,
      marks: 5,
      timeNeeded: 8,
      usedCount: 1,
      isMultipleChoice: false,
      questionText:
          'Show step-by-step how to add 2/3 and 3/4 using a common denominator.',
      answerText:
          'LCM(3, 4) = 12. 2/3 = 8/12, 3/4 = 9/12. Sum = 17/12 = 1 5/12.',
    );
    const q4 = QuestionBankItem(
      questionBankId: 504,
      schoolId: 1,
      subjectId: 2,
      subjectTitle: 'Science',
      chapterId: 2,
      chapterTitle: 'Photosynthesis & Plant Life',
      difficulty: 3,
      marks: 4,
      timeNeeded: 6,
      usedCount: 0,
      isMultipleChoice: false,
      questionText: 'Explain the role of chlorophyll during photosynthesis.',
      answerText:
          'Chlorophyll captures solar energy in chloroplasts to synthesize glucose from carbon dioxide and water.',
    );

    _questionBank.addAll(const <QuestionBankItem>[q1, q2, q3, q4]);

    _questionPapers.add(
      const QuestionPaperSummary(
        questionPaperId: 601,
        schoolId: 1,
        subjectId: 1,
        subjectTitle: 'Mathematics',
        examId: 101,
        examTitle: 'Unit 1 Fractions & Decimals Test',
        title: 'Unit 1 Fractions & Decimals Paper',
        instructions: 'Show all working steps clearly in ink.',
        durationMinutes: 45,
        totalMarks: 9,
        isFinal: true,
        sections: <QuestionPaperSection>[
          QuestionPaperSection(
            questionPaperSectionId: 641,
            number: 1,
            title: 'Section A: Concept MCQs',
            instructions: 'Choose the single best option.',
            hasMultipleChoice: true,
            marks: 4,
            timeNeeded: 15,
            numberOfQuestions: 2,
            questions: <QuestionBankItem>[q1, q2],
          ),
          QuestionPaperSection(
            questionPaperSectionId: 642,
            number: 2,
            title: 'Section B: Stepwise Problem Solving',
            instructions: 'Write each LCM step explicitly.',
            hasMultipleChoice: false,
            marks: 5,
            timeNeeded: 30,
            numberOfQuestions: 1,
            questions: <QuestionBankItem>[q3],
          ),
        ],
      ),
    );

    _submissions.addAll(<ExamSubmissionRecord>[
      const ExamSubmissionRecord(
        submissionId: 701,
        schoolId: 1,
        examId: 101,
        studentId: 1001,
        studentName: 'Asha Patel',
        rollNumber: 1,
        status: 'graded',
        documentIds: <int>[1],
        primaryDocumentId: 1,
        primaryPreviewUrl: '/api/v1/dms/documents/1/preview',
        annotationsJson: <Map<String, dynamic>>[
          <String, dynamic>{
            'id': 'stamp_1',
            'tool': 'checkStamp',
            'x': 96.0,
            'y': 84.0,
            'size': 28.0,
          },
          <String, dynamic>{
            'id': 'callout_2',
            'tool': 'textCallout',
            'x': 140.0,
            'y': 112.0,
            'label': '+4 Neat LCM steps',
          },
        ],
        marksObtained: 46,
        maxMarks: 50,
        teacherRemarks: 'Clear denominator steps and neat working!',
        submittedAt: '2026-12-15T10:35:00Z',
        gradedAt: '2026-12-16T14:10:00Z',
      ),
      const ExamSubmissionRecord(
        submissionId: 702,
        schoolId: 1,
        examId: 101,
        studentId: 1002,
        studentName: 'Rohan Patel',
        rollNumber: 2,
        status: 'submitted',
        documentIds: <int>[2],
        primaryDocumentId: 2,
        primaryPreviewUrl: '/api/v1/dms/documents/2/preview',
        maxMarks: 50,
        submittedAt: '2026-12-15T10:38:00Z',
      ),
    ]);

    _goals.addAll(const <ExamCoachGoalRecord>[
      ExamCoachGoalRecord(
        studentGoalId: 801,
        studentId: 1001,
        studentName: 'Asha Patel',
        subjectId: 1,
        subjectTitle: 'Mathematics',
        target: 95,
        predicted: 91,
        studentLevel: 5,
        studentAverage: 92,
        dateGoal: '2027-03-15',
      ),
      ExamCoachGoalRecord(
        studentGoalId: 802,
        studentId: 1002,
        studentName: 'Rohan Patel',
        subjectId: 1,
        subjectTitle: 'Mathematics',
        target: 88,
        predicted: 78,
        studentLevel: 4,
        studentAverage: 78,
        dateGoal: '2027-03-15',
      ),
    ]);

    _evaluations.addAll(const <EvaluationRecord>[
      EvaluationRecord(
        evaluationId: 921,
        schoolId: 1,
        targetType: EvaluationTargetType.student,
        targetId: 1001,
        targetPrimeId: 101,
        targetName: 'Asha Patel',
        subjectId: 1,
        subjectTitle: 'Mathematics',
        evaluationMonth: '2026-12',
        dimensions: EvaluationDimensions(
          academicsMastery: 5,
          disciplinePunctuality: 5,
          participationTeamwork: 4,
          communication: 5,
          initiativeGrowth: 5,
        ),
        overallScore: 4.8,
        overallPercentage: 96,
        strengthsNote: 'Consistently leads peer problem-solving groups.',
        improvementNote: 'Continue challenging Olympiad extension sets.',
        evaluatorPrimeId: 104,
        evaluatorName: 'Kabir Sharma',
        evaluatorRole: 'teacher',
        createdAt: '2026-12-18T11:00:00Z',
        updatedAt: '2026-12-18T11:00:00Z',
      ),
      EvaluationRecord(
        evaluationId: 922,
        schoolId: 1,
        targetType: EvaluationTargetType.student,
        targetId: 1002,
        targetPrimeId: 102,
        targetName: 'Rohan Patel',
        subjectId: 1,
        subjectTitle: 'Mathematics',
        evaluationMonth: '2026-12',
        dimensions: EvaluationDimensions(
          academicsMastery: 4,
          disciplinePunctuality: 4,
          participationTeamwork: 5,
          communication: 4,
          initiativeGrowth: 4,
        ),
        overallScore: 4.2,
        overallPercentage: 84,
        strengthsNote: 'Active collaborator during lab activities.',
        improvementNote:
            'Double-check fraction simplification before submitting.',
        evaluatorPrimeId: 104,
        evaluatorName: 'Kabir Sharma',
        evaluatorRole: 'teacher',
        createdAt: '2026-12-18T11:15:00Z',
        updatedAt: '2026-12-18T11:15:00Z',
      ),
      EvaluationRecord(
        evaluationId: 923,
        schoolId: 1,
        targetType: EvaluationTargetType.teacher,
        targetId: 3001,
        targetPrimeId: 104,
        targetName: 'Kabir Sharma',
        subjectId: 1,
        subjectTitle: 'Mathematics',
        evaluationMonth: '2026-12',
        dimensions: EvaluationDimensions(
          academicsMastery: 5,
          disciplinePunctuality: 5,
          participationTeamwork: 5,
          communication: 4,
          initiativeGrowth: 5,
        ),
        overallScore: 4.8,
        overallPercentage: 96,
        strengthsNote:
            'Exemplary red-pen feedback turnaround and lesson pacing.',
        improvementNote: 'Share multi-section paper templates across Grade 6.',
        evaluatorPrimeId: 105,
        evaluatorName: 'Principal Nair',
        evaluatorRole: 'principal',
        createdAt: '2026-12-19T09:00:00Z',
        updatedAt: '2026-12-19T09:00:00Z',
      ),
      EvaluationRecord(
        evaluationId: 924,
        schoolId: 1,
        targetType: EvaluationTargetType.staff,
        targetId: 4001,
        targetPrimeId: 106,
        targetName: 'Priya Kulkarni',
        evaluationMonth: '2026-12',
        dimensions: EvaluationDimensions(
          academicsMastery: 5,
          disciplinePunctuality: 5,
          participationTeamwork: 4,
          communication: 5,
          initiativeGrowth: 4,
        ),
        overallScore: 4.6,
        overallPercentage: 92,
        strengthsNote: 'Zero backlog in admissions dossier verification.',
        improvementNote: 'Automate monthly outward dispatch summary.',
        evaluatorPrimeId: 105,
        evaluatorName: 'Principal Nair',
        evaluatorRole: 'principal',
        createdAt: '2026-12-19T09:30:00Z',
        updatedAt: '2026-12-19T09:30:00Z',
      ),
    ]);
  }

  Session _requireSession() {
    final session = _authApi.currentSession;
    if (session == null) {
      throw const ApiException(
        statusCode: 401,
        code: 'unauthenticated',
        message: 'Sign in required.',
      );
    }
    return session;
  }

  int _requireSchoolId(Session session) => session.activeContext.schoolId ?? 1;

  int? _scopedStudentId(Session session, int? requestedStudentId) {
    final ctx = session.activeContext;
    if (ctx.role.isStudentOrGuardian) {
      return requestedStudentId ?? ctx.studentId ?? 1001;
    }
    return requestedStudentId;
  }

  Future<void> _wait() async {
    if (latency > Duration.zero) {
      await Future<void>.delayed(latency);
    }
  }

  // ---------------------------------------------------------------------------
  // 3-Tier Exam Center
  // ---------------------------------------------------------------------------

  @override
  Future<ThreeTierExamsBundle> listExams({ExamTier? tier}) async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    return ThreeTierExamsBundle(
      schoolId: schoolId,
      tierFilter: tier,
      exams:
          (tier == null || tier == ExamTier.unit)
              ? _unitExams.where((e) => e.schoolId == schoolId).toList()
              : const <UnitExamRecord>[],
      examMains:
          (tier == null || tier == ExamTier.term)
              ? _termExams.where((m) => m.schoolId == schoolId).toList()
              : const <TermExamRecord>[],
      examPractices:
          (tier == null || tier == ExamTier.practice)
              ? _practiceExams.where((p) => p.schoolId == schoolId).toList()
              : const <PracticeExamRecord>[],
    );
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
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    final divId = schoolDivId ?? (schoolId == 2 ? 2 : 1);
    final subId = subjectId ?? (schoolId == 2 ? 2 : 1);

    if (tier == ExamTier.term) {
      final created = TermExamRecord(
        examMainId: _nextTermId++,
        schoolId: schoolId,
        schoolDivId: divId,
        title: title.trim(),
        description: description.trim(),
        maxScore: maxScore,
        passingScore: passingScore,
        conducted: false,
        resultsUploaded: false,
        linkedExamIds: linkedExamIds ?? const <int>[],
        examStartDate: startTime,
        examEndDate: endTime,
      );
      _termExams.insert(0, created);
      return UnifiedExamSummary.fromTerm(created);
    }

    if (tier == ExamTier.practice) {
      final created = PracticeExamRecord(
        examPracticeId: _nextPracticeId++,
        schoolId: schoolId,
        schoolDivId: divId,
        subjectId: subId,
        subjectTitle: _subjectTitleFor(subId),
        title: title.trim(),
        description: description.trim(),
        maxMarks: maxScore,
        passingMarks: passingScore,
        isLive: true,
        chapterIds: chapterIds ?? const <int>[1],
        startTime: startTime,
        endTime: endTime,
      );
      _practiceExams.insert(0, created);
      return UnifiedExamSummary.fromPractice(created);
    }

    final created = UnitExamRecord(
      examId: _nextExamId++,
      schoolId: schoolId,
      subjectId: subId,
      subjectTitle: _subjectTitleFor(subId),
      schoolDivId: divId,
      divName: _divisionNameFor(divId),
      examType: examType,
      title: title.trim(),
      description: description.trim(),
      maxScore: maxScore,
      passingScore: passingScore,
      examConducted: false,
      resultsUploaded: false,
      examStartTime: startTime,
      examEndTime: endTime,
    );
    _unitExams.insert(0, created);
    return UnifiedExamSummary.fromUnit(created);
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
    await _wait();
    _requireSession();
    if (tier == ExamTier.term) {
      final idx = _termExams.indexWhere((e) => e.examMainId == examId);
      if (idx < 0) {
        throw const ApiException(
          statusCode: 404,
          code: 'not_found',
          message: 'Term exam not found.',
        );
      }
      final updated = _termExams[idx].copyWith(
        title: title?.trim(),
        description: description?.trim(),
        maxScore: maxScore,
        passingScore: passingScore,
        conducted: conductedOrLive,
      );
      _termExams[idx] = updated;
      return UnifiedExamSummary.fromTerm(updated);
    }

    if (tier == ExamTier.practice) {
      final idx = _practiceExams.indexWhere((e) => e.examPracticeId == examId);
      if (idx < 0) {
        throw const ApiException(
          statusCode: 404,
          code: 'not_found',
          message: 'Practice exam not found.',
        );
      }
      final updated = _practiceExams[idx].copyWith(
        title: title?.trim(),
        description: description?.trim(),
        maxMarks: maxScore,
        passingMarks: passingScore,
        isLive: conductedOrLive,
      );
      _practiceExams[idx] = updated;
      return UnifiedExamSummary.fromPractice(updated);
    }

    final idx = _unitExams.indexWhere((e) => e.examId == examId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Unit exam not found.',
      );
    }
    final updated = _unitExams[idx].copyWith(
      title: title?.trim(),
      description: description?.trim(),
      maxScore: maxScore,
      passingScore: passingScore,
      examConducted: conductedOrLive,
    );
    _unitExams[idx] = updated;
    return UnifiedExamSummary.fromUnit(updated);
  }

  @override
  Future<void> deleteExam(int examId, {required ExamTier tier}) async {
    await _wait();
    _requireSession();
    switch (tier) {
      case ExamTier.unit:
        _unitExams.removeWhere((e) => e.examId == examId);
      case ExamTier.term:
        _termExams.removeWhere((e) => e.examMainId == examId);
      case ExamTier.practice:
        _practiceExams.removeWhere((e) => e.examPracticeId == examId);
    }
  }

  @override
  Future<Stage2ExamResultsBundle> getExamResults(int examId) async {
    await _wait();
    final session = _requireSession();
    final exam = _unitExams.firstWhere(
      (e) => e.examId == examId,
      orElse: () => _unitExams.first,
    );
    final scopedStudent = _scopedStudentId(session, null);
    final rows =
        (_resultsByExam[exam.examId] ?? const <Stage2ExamResultEntry>[])
            .where((r) => scopedStudent == null || r.studentId == scopedStudent)
            .toList();
    return Stage2ExamResultsBundle(
      examId: exam.examId,
      schoolId: exam.schoolId,
      subjectId: exam.subjectId,
      subjectTitle: exam.subjectTitle,
      title: exam.title,
      maxScore: exam.maxScore,
      passingScore: exam.passingScore,
      results: rows,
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
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    return _questionBank.where((q) {
      if (q.schoolId != schoolId && !q.isPublic) return false;
      if (subjectId != null && q.subjectId != subjectId) return false;
      if (chapterId != null && q.chapterId != chapterId) return false;
      if (difficulty != null && q.difficulty != difficulty) return false;
      if (isMultipleChoice != null && q.isMultipleChoice != isMultipleChoice) {
        return false;
      }
      return true;
    }).toList();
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
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    final created = QuestionBankItem(
      questionBankId: _nextQuestionId++,
      schoolId: schoolId,
      subjectId: subjectId,
      subjectTitle: _subjectTitleFor(subjectId),
      chapterId: chapterId,
      chapterTitle: _chapterTitleFor(chapterId),
      difficulty: difficulty.clamp(1, 10),
      marks: marks.clamp(1, 100),
      timeNeeded: timeNeeded.clamp(1, 120),
      isPublic: isPublic,
      isMultipleChoice: isMultipleChoice,
      questionText: questionText.trim(),
      options: isMultipleChoice ? options : null,
      correctChoice:
          isMultipleChoice ? (correctChoice ?? 'a').trim().toLowerCase() : null,
      answerText:
          (answerText != null && answerText.trim().isNotEmpty)
              ? answerText.trim()
              : null,
    );
    _questionBank.insert(0, created);
    return created;
  }

  @override
  Future<QuestionBankItem> updateQuestionBankItem(
    int questionId, {
    String? questionText,
    String? answerText,
    int? difficulty,
    int? marks,
  }) async {
    await _wait();
    _requireSession();
    final idx = _questionBank.indexWhere((q) => q.questionBankId == questionId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Question not found.',
      );
    }
    final updated = _questionBank[idx].copyWith(
      questionText: questionText?.trim(),
      answerText: answerText?.trim(),
      difficulty: difficulty,
      marks: marks,
    );
    _questionBank[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteQuestionBankItem(int questionId) async {
    await _wait();
    _requireSession();
    _questionBank.removeWhere((q) => q.questionBankId == questionId);
  }

  // ---------------------------------------------------------------------------
  // Multi-Section Question & Solution Papers + `%PDF-1.4` Export
  // ---------------------------------------------------------------------------

  @override
  Future<List<QuestionPaperSummary>> listQuestionPapers({
    int? examId,
    int? subjectId,
  }) async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    return _questionPapers.where((p) {
      if (p.schoolId != schoolId) return false;
      if (examId != null && p.examId != examId) return false;
      if (subjectId != null && p.subjectId != subjectId) return false;
      return true;
    }).toList();
  }

  @override
  Future<QuestionPaperSummary> getQuestionPaper(int paperId) async {
    await _wait();
    _requireSession();
    return _questionPapers.firstWhere(
      (p) => p.questionPaperId == paperId,
      orElse:
          () =>
              throw const ApiException(
                statusCode: 404,
                code: 'not_found',
                message: 'Question paper not found.',
              ),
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
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    final linkedExam =
        examId == null
            ? null
            : _unitExams.where((e) => e.examId == examId).firstOrNull;
    final resolvedSubjectId = subjectId ?? linkedExam?.subjectId ?? 1;

    final builtSections = <QuestionPaperSection>[];
    var totalMarks = 0;
    for (final draft in sections) {
      final secQuestions = <QuestionBankItem>[];
      var secMarks = 0;
      for (final sel in draft.questions) {
        final qbIdx = _questionBank.indexWhere(
          (q) => q.questionBankId == sel.questionBankId,
        );
        if (qbIdx >= 0) {
          final base = _questionBank[qbIdx];
          _questionBank[qbIdx] = base.copyWith(usedCount: base.usedCount + 1);
          secQuestions.add(base.copyWith(marks: sel.marks));
          secMarks += sel.marks;
        }
      }
      totalMarks += secMarks;
      builtSections.add(
        QuestionPaperSection(
          questionPaperSectionId: _nextSectionId++,
          number: draft.number,
          title: draft.title,
          instructions: draft.instructions,
          hasMultipleChoice: draft.hasMultipleChoice,
          marks: secMarks,
          timeNeeded: draft.timeNeeded,
          numberOfQuestions: secQuestions.length,
          questions: secQuestions,
        ),
      );
    }

    final created = QuestionPaperSummary(
      questionPaperId: _nextPaperId++,
      schoolId: schoolId,
      subjectId: resolvedSubjectId,
      subjectTitle: _subjectTitleFor(resolvedSubjectId),
      examId: examId,
      examPracticeId: examPracticeId,
      examTitle: linkedExam?.title,
      title: title.trim(),
      instructions: instructions.trim(),
      durationMinutes: durationMinutes,
      totalMarks: totalMarks,
      isFinal: isFinal,
      sections: builtSections,
    );
    _questionPapers.insert(0, created);
    return created;
  }

  @override
  Future<QuestionPaperExportResult> exportQuestionPaperPdf(
    int paperId, {
    String? questionPaperVisibility,
  }) async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    final idx = _questionPapers.indexWhere((p) => p.questionPaperId == paperId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Question paper not found.',
      );
    }
    final paper = _questionPapers[idx];
    final qLines = <String>[];
    final sLines = <String>[];
    if (paper.instructions.isNotEmpty) {
      qLines.add('Instructions: ${paper.instructions}');
      sLines.add('Instructions: ${paper.instructions}');
    }
    var qNum = 1;
    for (final sec in paper.sections) {
      final header = 'SECTION ${sec.number}: ${sec.title} (${sec.marks} Marks)';
      qLines.add(header);
      sLines.add(header);
      for (final q in sec.questions) {
        final line = 'Q$qNum. ${q.questionText} [${q.marks} Marks]';
        qLines.add(line);
        sLines.add(line);
        if (q.isMultipleChoice && q.options != null) {
          final opts =
              '(A) ${q.options!.a}  (B) ${q.options!.b}  (C) ${q.options!.c}  (D) ${q.options!.d}';
          qLines.add(opts);
          sLines.add(opts);
          final corr = (q.correctChoice ?? 'a').toUpperCase();
          sLines.add('[ANSWER KEY]: Option ($corr) ${q.options!.forKey(corr)}');
        }
        if (q.answerText != null && q.answerText!.isNotEmpty) {
          sLines.add('[SOLUTION]: ${q.answerText!}');
        }
        qNum += 1;
      }
    }

    final qPdfBytes = buildExamPaperPdfBytes(
      schoolName: session.activeSchoolName,
      paperTitle: paper.title,
      badgeLabel: 'QUESTION PAPER',
      subjectTitle: paper.subjectTitle,
      durationMinutes: paper.durationMinutes,
      totalMarks: paper.totalMarks,
      lines: qLines,
    );
    final sPdfBytes = buildExamPaperPdfBytes(
      schoolName: session.activeSchoolName,
      paperTitle: '${paper.title} - Solution Key',
      badgeLabel: 'CONFIDENTIAL KEY',
      subjectTitle: paper.subjectTitle,
      durationMinutes: paper.durationMinutes,
      totalMarks: paper.totalMarks,
      lines: sLines,
    );

    final ctx = session.activeContext;
    final desiredQScope =
        questionPaperVisibility != null
            ? DmsVisibilityScope.fromWire(questionPaperVisibility)
            : DmsVisibilityScope.classLevel;
    final effectiveQScope =
        DmsRbacPolicy.canAccessScope(ctx, desiredQScope)
            ? desiredQScope
            : DmsVisibilityScope.division;
    final effectiveSScope =
        DmsRbacPolicy.canAccessScope(ctx, DmsVisibilityScope.examConfidential)
            ? DmsVisibilityScope.examConfidential
            : DmsVisibilityScope.staff;

    late final ExportedPaperDocumentRef qRef;
    late final ExportedPaperDocumentRef sRef;

    if (_dmsApi != null) {
      final qUploaded = await _dmsApi!.uploadDocument(
        title: '${paper.title} (Printable Question Paper)',
        description:
            'Printable Question Paper PDF (${paper.totalMarks} Marks, ${paper.durationMinutes} mins)',
        category: 'question_paper',
        visibilityScope: effectiveQScope,
        entityType: paper.examId != null ? 'exam' : 'school',
        entityId: paper.examId ?? schoolId,
        filename: 'question-paper-$paperId.pdf',
        bytes: qPdfBytes,
      );
      final sUploaded = await _dmsApi!.uploadDocument(
        title: '${paper.title} (Teacher Solution Key)',
        description:
            'Confidential Solution Key & Marking Scheme PDF (${paper.totalMarks} Marks)',
        category: 'solution_paper',
        visibilityScope: effectiveSScope,
        entityType: paper.examId != null ? 'exam' : 'school',
        entityId: paper.examId ?? schoolId,
        filename: 'solution-paper-$paperId.pdf',
        bytes: sPdfBytes,
      );
      qRef = ExportedPaperDocumentRef(
        documentId: qUploaded.documentId,
        versionId: qUploaded.currentVersion?.versionId ?? qUploaded.documentId,
        title: qUploaded.title,
        category: 'question_paper',
        visibilityScope: qUploaded.visibilityScope,
        mimeType: 'application/pdf',
        byteSize: qPdfBytes.length,
        previewUrl: '/api/v1/dms/documents/${qUploaded.documentId}/preview',
        downloadUrl: '/api/v1/dms/documents/${qUploaded.documentId}/download',
      );
      sRef = ExportedPaperDocumentRef(
        documentId: sUploaded.documentId,
        versionId: sUploaded.currentVersion?.versionId ?? sUploaded.documentId,
        title: sUploaded.title,
        category: 'solution_paper',
        visibilityScope: sUploaded.visibilityScope,
        mimeType: 'application/pdf',
        byteSize: sPdfBytes.length,
        previewUrl: '/api/v1/dms/documents/${sUploaded.documentId}/preview',
        downloadUrl: '/api/v1/dms/documents/${sUploaded.documentId}/download',
      );
    } else {
      final qId = _nextMockDmsDocId++;
      final sId = _nextMockDmsDocId++;
      qRef = ExportedPaperDocumentRef(
        documentId: qId,
        versionId: qId,
        title: '${paper.title} (Printable Question Paper)',
        category: 'question_paper',
        visibilityScope: effectiveQScope,
        mimeType: 'application/pdf',
        byteSize: qPdfBytes.length,
        previewUrl: '/api/v1/dms/documents/$qId/preview',
        downloadUrl: '/api/v1/dms/documents/$qId/download',
      );
      sRef = ExportedPaperDocumentRef(
        documentId: sId,
        versionId: sId,
        title: '${paper.title} (Teacher Solution Key)',
        category: 'solution_paper',
        visibilityScope: effectiveSScope,
        mimeType: 'application/pdf',
        byteSize: sPdfBytes.length,
        previewUrl: '/api/v1/dms/documents/$sId/preview',
        downloadUrl: '/api/v1/dms/documents/$sId/download',
      );
    }

    _questionPapers[idx] = paper.copyWith(
      questionPdfDocumentId: qRef.documentId,
      questionDownloadLink: qRef.previewUrl,
      solutionPdfDocumentId: sRef.documentId,
      solutionDownloadLink: sRef.previewUrl,
    );

    return QuestionPaperExportResult(
      questionPaperId: paperId,
      examId: paper.examId,
      totalMarks: paper.totalMarks,
      exportedByRole: ctx.role.wireValue,
      questionPaperDocument: qRef,
      solutionPaperDocument: sRef,
    );
  }

  // ---------------------------------------------------------------------------
  // Answer-Sheet Submissions & Red-Pen Canvas Grading
  // ---------------------------------------------------------------------------

  @override
  Future<ExamSubmissionsBundle> listExamSubmissions(int examId) async {
    await _wait();
    final session = _requireSession();
    final exam = _unitExams.firstWhere(
      (e) => e.examId == examId,
      orElse: () => _unitExams.first,
    );
    final scopedStudent = _scopedStudentId(session, null);
    final rows =
        _submissions.where((s) {
          if (s.examId != exam.examId) return false;
          if (scopedStudent != null && s.studentId != scopedStudent) {
            return false;
          }
          return true;
        }).toList();
    return ExamSubmissionsBundle(exam: exam, submissions: rows);
  }

  @override
  Future<ExamSubmissionRecord> submitAnswerSheets(
    int examId, {
    int? studentId,
    required List<int> documentIds,
  }) async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    final resolvedStudentId = _scopedStudentId(session, studentId) ?? 1001;
    final exam = _unitExams.firstWhere(
      (e) => e.examId == examId,
      orElse: () => _unitExams.first,
    );
    final primaryId = documentIds.isNotEmpty ? documentIds.first : null;
    final existingIdx = _submissions.indexWhere(
      (s) => s.examId == examId && s.studentId == resolvedStudentId,
    );
    final now = DateTime.now().toUtc().toIso8601String();
    if (existingIdx >= 0) {
      final updated = _submissions[existingIdx].copyWith(
        documentIds: documentIds,
        primaryDocumentId: primaryId,
        primaryPreviewUrl:
            primaryId != null
                ? '/api/v1/dms/documents/$primaryId/preview'
                : null,
      );
      _submissions[existingIdx] = updated;
      return updated;
    }

    final created = ExamSubmissionRecord(
      submissionId: _nextSubmissionId++,
      schoolId: schoolId,
      examId: examId,
      studentId: resolvedStudentId,
      studentName: _studentNameFor(resolvedStudentId),
      rollNumber: resolvedStudentId == 1001 ? 1 : 2,
      status: 'submitted',
      documentIds: documentIds,
      primaryDocumentId: primaryId,
      primaryPreviewUrl:
          primaryId != null ? '/api/v1/dms/documents/$primaryId/preview' : null,
      maxMarks: exam.maxScore.toDouble(),
      submittedAt: now,
    );
    _submissions.add(created);
    return created;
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
    await _wait();
    final session = _requireSession();
    final subIdx = _submissions.indexWhere(
      (s) => s.submissionId == submissionId && s.examId == examId,
    );
    if (subIdx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Exam submission not found.',
      );
    }
    final existing = _submissions[subIdx];
    final resolvedMax = maxMarks ?? existing.maxMarks;
    final resolvedRemarks =
        (teacherRemarks != null && teacherRemarks.trim().isNotEmpty)
            ? teacherRemarks.trim()
            : 'Graded with Red-Pen Canvas annotations.';

    int? annotatedDocId = existing.annotatedDocumentId;
    if (annotatedPngBase64 != null &&
        annotatedPngBase64.trim().isNotEmpty &&
        _dmsApi != null &&
        DmsRbacPolicy.canWriteDms(session.activeContext)) {
      var clean = annotatedPngBase64.trim();
      if (clean.startsWith('data:image/png;base64,')) {
        clean = clean.substring('data:image/png;base64,'.length);
      }
      try {
        final pngBytes = base64Decode(clean);
        final uploaded = await _dmsApi!.uploadDocument(
          title: 'Graded Answer Sheet (${existing.studentName})',
          description:
              'Red-Pen annotated answer sheet ($marksObtained/$resolvedMax): $resolvedRemarks',
          category: 'annotated_answer_sheet',
          visibilityScope: DmsVisibilityScope.student,
          entityType: 'exam',
          entityId: examId,
          filename: 'graded-exam-$examId-student-${existing.studentId}.png',
          bytes: pngBytes,
        );
        annotatedDocId = uploaded.documentId;
      } catch (_) {}
    }

    final updatedSub = existing.copyWith(
      status: 'graded',
      marksObtained: marksObtained,
      maxMarks: resolvedMax,
      teacherRemarks: resolvedRemarks,
      annotationsJson: annotationsJson ?? existing.annotationsJson,
      annotatedDocumentId: annotatedDocId,
      annotatedPreviewUrl:
          annotatedDocId != null
              ? '/api/v1/dms/documents/$annotatedDocId/preview'
              : null,
      gradedAt: DateTime.now().toUtc().toIso8601String(),
    );
    _submissions[subIdx] = updatedSub;

    final examIdx = _unitExams.indexWhere((e) => e.examId == examId);
    if (examIdx >= 0) {
      _unitExams[examIdx] = _unitExams[examIdx].copyWith(
        examConducted: true,
        resultsUploaded: true,
      );
    }

    final currentResults = List<Stage2ExamResultEntry>.of(
      _resultsByExam[examId] ?? const <Stage2ExamResultEntry>[],
    );
    final obtainedInt = marksObtained.round();
    final maxInt = resolvedMax.round();
    final resIdx = currentResults.indexWhere(
      (r) => r.studentId == existing.studentId,
    );
    final entry = Stage2ExamResultEntry(
      examResultId:
          resIdx >= 0 ? currentResults[resIdx].examResultId : _nextResultId++,
      studentId: existing.studentId,
      studentName: existing.studentName,
      rollNumber: existing.rollNumber,
      rank: 1,
      obtainedScore: obtainedInt,
      maxScore: maxInt,
      teacherCommentTitle: 'Red-Pen Graded',
      teacherComment: resolvedRemarks,
      studentPaperLink:
          updatedSub.annotatedPreviewUrl ?? updatedSub.primaryPreviewUrl,
    );
    if (resIdx >= 0) {
      currentResults[resIdx] = entry;
    } else {
      currentResults.add(entry);
    }
    currentResults.sort(
      (a, b) => (b.obtainedScore ?? 0).compareTo(a.obtainedScore ?? 0),
    );
    final ranked = <Stage2ExamResultEntry>[
      for (var i = 0; i < currentResults.length; i++)
        Stage2ExamResultEntry(
          examResultId: currentResults[i].examResultId,
          studentId: currentResults[i].studentId,
          studentName: currentResults[i].studentName,
          rollNumber: currentResults[i].rollNumber,
          rank: i + 1,
          obtainedScore: currentResults[i].obtainedScore,
          maxScore: currentResults[i].maxScore,
          passingScore: currentResults[i].passingScore,
          teacherCommentTitle: currentResults[i].teacherCommentTitle,
          teacherComment: currentResults[i].teacherComment,
          studentPaperLink: currentResults[i].studentPaperLink,
        ),
    ];
    _resultsByExam[examId] = ranked;
    final savedEntry = ranked.firstWhere(
      (r) => r.studentId == existing.studentId,
    );

    return GradedSubmissionResult(
      submission: updatedSub,
      examResult: savedEntry,
    );
  }

  // ---------------------------------------------------------------------------
  // Exam Coach Student Goals CRUD
  // ---------------------------------------------------------------------------

  @override
  Future<List<ExamCoachGoalRecord>> listExamCoachGoals({int? studentId}) async {
    await _wait();
    final session = _requireSession();
    final scoped = _scopedStudentId(session, studentId);
    return _goals
        .where((g) => scoped == null || g.studentId == scoped)
        .toList();
  }

  @override
  Future<ExamCoachGoalRecord> createExamCoachGoal({
    int? studentId,
    required int subjectId,
    required int target,
    String? dateGoal,
  }) async {
    await _wait();
    final session = _requireSession();
    final resolvedStudent = _scopedStudentId(session, studentId) ?? 1001;
    final clampedTarget = target.clamp(1, 100);
    final predicted = (clampedTarget - 4).clamp(40, 100);
    final existingIdx = _goals.indexWhere(
      (g) => g.studentId == resolvedStudent && g.subjectId == subjectId,
    );
    if (existingIdx >= 0) {
      final updated = _goals[existingIdx].copyWith(
        target: clampedTarget,
        predicted: predicted,
        dateGoal: dateGoal ?? _goals[existingIdx].dateGoal,
      );
      _goals[existingIdx] = updated;
      return updated;
    }
    final created = ExamCoachGoalRecord(
      studentGoalId: _nextGoalId++,
      studentId: resolvedStudent,
      studentName: _studentNameFor(resolvedStudent),
      subjectId: subjectId,
      subjectTitle: _subjectTitleFor(subjectId),
      target: clampedTarget,
      predicted: predicted,
      studentLevel: 4,
      studentAverage: predicted,
      dateGoal: dateGoal ?? '2027-03-31',
    );
    _goals.insert(0, created);
    return created;
  }

  @override
  Future<ExamCoachGoalRecord> updateExamCoachGoal(
    int goalId, {
    int? target,
    String? dateGoal,
  }) async {
    await _wait();
    _requireSession();
    final idx = _goals.indexWhere((g) => g.studentGoalId == goalId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Exam Coach goal not found.',
      );
    }
    final updated = _goals[idx].copyWith(
      target: target?.clamp(1, 100),
      dateGoal: dateGoal,
    );
    _goals[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteExamCoachGoal(int goalId) async {
    await _wait();
    _requireSession();
    _goals.removeWhere((g) => g.studentGoalId == goalId);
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
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    final ctx = session.activeContext;

    final filtered =
        _evaluations.where((ev) {
          if (ev.schoolId != schoolId) return false;
          if (ctx.role.isStudentOrGuardian) {
            final ownStudent = ctx.studentId ?? 1001;
            if (ev.targetType != EvaluationTargetType.student ||
                ev.targetId != ownStudent) {
              return false;
            }
          }
          if (targetType != null && ev.targetType != targetType) return false;
          if (targetId != null && ev.targetId != targetId) return false;
          if (evaluationMonth != null &&
              evaluationMonth.trim().isNotEmpty &&
              ev.evaluationMonth != evaluationMonth.trim()) {
            return false;
          }
          return true;
        }).toList();

    return EvaluationsBundle(
      schoolId: schoolId,
      evaluations: filtered,
      dimensionAverages: _computeAverages(filtered),
    );
  }

  EvaluationDimensionAverages _computeAverages(List<EvaluationRecord> list) {
    if (list.isEmpty) {
      return const EvaluationDimensionAverages(count: 0);
    }
    var d1 = 0.0;
    var d2 = 0.0;
    var d3 = 0.0;
    var d4 = 0.0;
    var d5 = 0.0;
    var overall = 0.0;
    for (final ev in list) {
      d1 += ev.dimensions.academicsMastery;
      d2 += ev.dimensions.disciplinePunctuality;
      d3 += ev.dimensions.participationTeamwork;
      d4 += ev.dimensions.communication;
      d5 += ev.dimensions.initiativeGrowth;
      overall += ev.overallScore;
    }
    final n = list.length;
    return EvaluationDimensionAverages(
      count: n,
      academicsMastery: double.parse((d1 / n).toStringAsFixed(2)),
      disciplinePunctuality: double.parse((d2 / n).toStringAsFixed(2)),
      participationTeamwork: double.parse((d3 / n).toStringAsFixed(2)),
      communication: double.parse((d4 / n).toStringAsFixed(2)),
      initiativeGrowth: double.parse((d5 / n).toStringAsFixed(2)),
      overallScore: double.parse((overall / n).toStringAsFixed(2)),
    );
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
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    final ctx = session.activeContext;
    final now = DateTime.now().toUtc().toIso8601String();
    final created = EvaluationRecord(
      evaluationId: _nextEvaluationId++,
      schoolId: schoolId,
      targetType: targetType,
      targetId: targetId,
      targetName: _targetNameFor(targetType, targetId),
      subjectId: subjectId,
      subjectTitle: subjectId != null ? _subjectTitleFor(subjectId) : '',
      evaluationMonth: evaluationMonth.trim(),
      dimensions: dimensions,
      overallScore: double.parse(dimensions.overallScore.toStringAsFixed(2)),
      overallPercentage: dimensions.overallPercentage,
      strengthsNote:
          (strengthsNote != null && strengthsNote.trim().isNotEmpty)
              ? strengthsNote.trim()
              : null,
      improvementNote:
          (improvementNote != null && improvementNote.trim().isNotEmpty)
              ? improvementNote.trim()
              : null,
      evaluatorPrimeId: ctx.primeId ?? 105,
      evaluatorName: session.user.name,
      evaluatorRole: ctx.role.wireValue,
      createdAt: now,
      updatedAt: now,
    );
    _evaluations.insert(0, created);
    return created;
  }

  @override
  Future<EvaluationHierarchyBundle> getEvaluationHierarchy() async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);

    final summary = <String, TargetTypeEvaluationSummary>{};
    for (final tt in EvaluationTargetType.values) {
      final matching =
          _evaluations
              .where((e) => e.schoolId == schoolId && e.targetType == tt)
              .toList();
      final distinctTargets = matching.map((e) => e.targetId).toSet().length;
      final avg = _computeAverages(matching).overallScore;
      summary[tt.wireValue] = TargetTypeEvaluationSummary(
        targetType: tt.wireValue,
        evaluationCount: matching.length,
        evaluatedTargets: distinctTargets,
        averageOverallScore: avg,
      );
    }

    return EvaluationHierarchyBundle(
      schoolId: schoolId,
      reportingTree: const <ReportingHierarchyNode>[
        ReportingHierarchyNode(
          employeeId: 1,
          employeeRegId: 'EMP-101',
          primeId: 105,
          targetType: 'leadership',
          targetId: 5001,
          subRole: 'principal',
          name: 'Principal Nair',
          jobTitle: 'Campus Principal',
          evaluationCount: 0,
          subordinates: <ReportingHierarchyNode>[
            ReportingHierarchyNode(
              employeeId: 2,
              employeeRegId: 'EMP-104',
              primeId: 104,
              targetType: 'teacher',
              targetId: 3001,
              subRole: 'teacher_type_a',
              name: 'Kabir Sharma',
              jobTitle: 'Senior Mathematics Lead (5-A)',
              evaluationCount: 1,
              averageScore: 4.8,
              subordinates: <ReportingHierarchyNode>[
                ReportingHierarchyNode(
                  employeeId: 3,
                  employeeRegId: 'EMP-108',
                  primeId: 108,
                  targetType: 'teacher',
                  targetId: 3002,
                  subRole: 'teacher_type_b',
                  name: 'Ananya Verma',
                  jobTitle: 'Subject Teacher (Science)',
                  evaluationCount: 1,
                  averageScore: 4.4,
                ),
              ],
            ),
            ReportingHierarchyNode(
              employeeId: 4,
              employeeRegId: 'EMP-106',
              primeId: 106,
              targetType: 'staff',
              targetId: 4001,
              subRole: 'staff_type_a',
              name: 'Priya Kulkarni',
              jobTitle: 'Head Registrar & Admissions',
              evaluationCount: 1,
              averageScore: 4.6,
              subordinates: <ReportingHierarchyNode>[
                ReportingHierarchyNode(
                  employeeId: 5,
                  employeeRegId: 'EMP-109',
                  primeId: 109,
                  targetType: 'staff',
                  targetId: 4002,
                  subRole: 'staff_type_d',
                  name: 'Vikram Joshi',
                  jobTitle: 'Transport & Safety Coordinator',
                  evaluationCount: 1,
                  averageScore: 4.4,
                ),
              ],
            ),
          ],
        ),
      ],
      supervisorLinks: const <SupervisorLinkRecord>[
        SupervisorLinkRecord(
          employeeSupervisorId: 1,
          supervisorEmployeeId: 1,
          supervisorName: 'Principal Nair',
          subordinateEmployeeId: 2,
          subordinateName: 'Kabir Sharma',
        ),
        SupervisorLinkRecord(
          employeeSupervisorId: 2,
          supervisorEmployeeId: 2,
          supervisorName: 'Kabir Sharma',
          subordinateEmployeeId: 3,
          subordinateName: 'Ananya Verma',
        ),
        SupervisorLinkRecord(
          employeeSupervisorId: 3,
          supervisorEmployeeId: 1,
          supervisorName: 'Principal Nair',
          subordinateEmployeeId: 4,
          subordinateName: 'Priya Kulkarni',
        ),
        SupervisorLinkRecord(
          employeeSupervisorId: 4,
          supervisorEmployeeId: 4,
          supervisorName: 'Priya Kulkarni',
          subordinateEmployeeId: 5,
          subordinateName: 'Vikram Joshi',
        ),
      ],
      summaryByTargetType: summary,
    );
  }
}
