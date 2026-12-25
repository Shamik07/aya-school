import 'package:aya_ui/aya_ui.dart';

import '../dms/dms_models.dart';

int _readInt(Object? raw) {
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim()) ?? 0;
  return 0;
}

int? _readNullableInt(Object? raw) {
  if (raw == null) return null;
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim());
  return null;
}

double _readDouble(Object? raw) {
  if (raw is double) return raw;
  if (raw is num) return raw.toDouble();
  if (raw is String) return double.tryParse(raw.trim()) ?? 0.0;
  return 0.0;
}

double? _readNullableDouble(Object? raw) {
  if (raw == null) return null;
  if (raw is double) return raw;
  if (raw is num) return raw.toDouble();
  if (raw is String) return double.tryParse(raw.trim());
  return null;
}

bool _readBool(Object? raw) {
  if (raw is bool) return raw;
  if (raw is num) return raw != 0;
  if (raw is String) {
    final v = raw.trim().toLowerCase();
    return v == 'true' || v == '1';
  }
  return false;
}

// =============================================================================
// S2.7 3-Tier Exam Center (`unit` | `term` | `practice`)
// =============================================================================

enum ExamTier {
  unit('unit', 'Unit Exams', 'Unit'),
  term('term', 'Term / Main', 'Term'),
  practice('practice', 'Practice', 'Practice');

  const ExamTier(this.wireValue, this.label, this.shortLabel);

  final String wireValue;
  final String label;
  final String shortLabel;

  static ExamTier fromWire(String? raw) {
    final norm = (raw ?? '').trim().toLowerCase();
    for (final tier in ExamTier.values) {
      if (tier.wireValue == norm) return tier;
    }
    return ExamTier.unit;
  }
}

final class UnitExamRecord {
  const UnitExamRecord({
    required this.examId,
    required this.schoolId,
    required this.subjectId,
    required this.subjectTitle,
    required this.schoolDivId,
    required this.divName,
    required this.examType,
    required this.title,
    required this.description,
    required this.maxScore,
    required this.passingScore,
    required this.examConducted,
    required this.resultsUploaded,
    this.questionPaperLink,
    this.examStartTime,
    this.examEndTime,
  });

  final int examId;
  final int schoolId;
  final int subjectId;
  final String subjectTitle;
  final int schoolDivId;
  final String divName;
  final String examType;
  final String title;
  final String description;
  final int maxScore;
  final int passingScore;
  final bool examConducted;
  final bool resultsUploaded;
  final String? questionPaperLink;
  final String? examStartTime;
  final String? examEndTime;

  UnitExamRecord copyWith({
    String? title,
    String? description,
    int? maxScore,
    int? passingScore,
    bool? examConducted,
    bool? resultsUploaded,
    String? questionPaperLink,
  }) => UnitExamRecord(
    examId: examId,
    schoolId: schoolId,
    subjectId: subjectId,
    subjectTitle: subjectTitle,
    schoolDivId: schoolDivId,
    divName: divName,
    examType: examType,
    title: title ?? this.title,
    description: description ?? this.description,
    maxScore: maxScore ?? this.maxScore,
    passingScore: passingScore ?? this.passingScore,
    examConducted: examConducted ?? this.examConducted,
    resultsUploaded: resultsUploaded ?? this.resultsUploaded,
    questionPaperLink: questionPaperLink ?? this.questionPaperLink,
    examStartTime: examStartTime,
    examEndTime: examEndTime,
  );

  factory UnitExamRecord.fromJson(Map<String, dynamic> json) => UnitExamRecord(
    examId: _readInt(json['exam_id']),
    schoolId: _readInt(json['school_id']),
    subjectId: _readInt(json['subject_id']),
    subjectTitle: (json['subject_title'] as String?) ?? '',
    schoolDivId: _readInt(json['school_div_id']),
    divName: (json['div_name'] as String?) ?? '',
    examType: (json['exam_type'] as String?) ?? 'teacher',
    title: (json['title'] as String?) ?? '',
    description: (json['description'] as String?) ?? '',
    maxScore: _readInt(json['max_score']),
    passingScore: _readInt(json['passing_score']),
    examConducted: _readBool(json['exam_conducted']),
    resultsUploaded: _readBool(json['results_uploaded']),
    questionPaperLink: json['question_paper_link'] as String?,
    examStartTime: json['exam_start_time'] as String?,
    examEndTime: json['exam_end_time'] as String?,
  );
}

final class TermExamRecord {
  const TermExamRecord({
    required this.examMainId,
    this.schoolId = 0,
    required this.schoolDivId,
    required this.title,
    required this.description,
    required this.maxScore,
    required this.passingScore,
    required this.conducted,
    required this.resultsUploaded,
    this.linkedExamIds = const <int>[],
    this.examStartDate,
    this.examEndDate,
  });

  final int examMainId;
  final int schoolId;
  final int schoolDivId;
  final String title;
  final String description;
  final int maxScore;
  final int passingScore;
  final bool conducted;
  final bool resultsUploaded;
  final List<int> linkedExamIds;
  final String? examStartDate;
  final String? examEndDate;

  TermExamRecord copyWith({
    String? title,
    String? description,
    int? maxScore,
    int? passingScore,
    bool? conducted,
    bool? resultsUploaded,
    List<int>? linkedExamIds,
  }) => TermExamRecord(
    examMainId: examMainId,
    schoolId: schoolId,
    schoolDivId: schoolDivId,
    title: title ?? this.title,
    description: description ?? this.description,
    maxScore: maxScore ?? this.maxScore,
    passingScore: passingScore ?? this.passingScore,
    conducted: conducted ?? this.conducted,
    resultsUploaded: resultsUploaded ?? this.resultsUploaded,
    linkedExamIds: linkedExamIds ?? this.linkedExamIds,
    examStartDate: examStartDate,
    examEndDate: examEndDate,
  );

  factory TermExamRecord.fromJson(Map<String, dynamic> json) {
    final rawLinks = json['linked_exam_ids'] as List<dynamic>? ?? const [];
    return TermExamRecord(
      examMainId: _readInt(json['exam_main_id']),
      schoolId: _readInt(json['school_id']),
      schoolDivId: _readInt(json['school_div_id']),
      title: (json['title'] as String?) ?? '',
      description: (json['description'] as String?) ?? '',
      maxScore: _readInt(json['max_score']),
      passingScore: _readInt(json['passing_score']),
      conducted: _readBool(json['conducted']),
      resultsUploaded: _readBool(json['results_uploaded']),
      linkedExamIds: [for (final id in rawLinks) _readInt(id)],
      examStartDate: json['exam_start_date'] as String?,
      examEndDate: json['exam_end_date'] as String?,
    );
  }
}

final class PracticeExamRecord {
  const PracticeExamRecord({
    required this.examPracticeId,
    required this.schoolId,
    this.schoolDivId,
    this.courseYearId = 1,
    required this.subjectId,
    this.subjectTitle = '',
    required this.title,
    this.description = '',
    required this.maxMarks,
    required this.passingMarks,
    this.isLive = true,
    this.isPrivate = false,
    this.chapterIds = const <int>[],
    this.startTime,
    this.endTime,
  });

  final int examPracticeId;
  final int schoolId;
  final int? schoolDivId;
  final int courseYearId;
  final int subjectId;
  final String subjectTitle;
  final String title;
  final String description;
  final int maxMarks;
  final int passingMarks;
  final bool isLive;
  final bool isPrivate;
  final List<int> chapterIds;
  final String? startTime;
  final String? endTime;

  PracticeExamRecord copyWith({
    String? title,
    String? description,
    int? maxMarks,
    int? passingMarks,
    bool? isLive,
  }) => PracticeExamRecord(
    examPracticeId: examPracticeId,
    schoolId: schoolId,
    schoolDivId: schoolDivId,
    courseYearId: courseYearId,
    subjectId: subjectId,
    subjectTitle: subjectTitle,
    title: title ?? this.title,
    description: description ?? this.description,
    maxMarks: maxMarks ?? this.maxMarks,
    passingMarks: passingMarks ?? this.passingMarks,
    isLive: isLive ?? this.isLive,
    isPrivate: isPrivate,
    chapterIds: chapterIds,
    startTime: startTime,
    endTime: endTime,
  );

  factory PracticeExamRecord.fromJson(Map<String, dynamic> json) {
    final rawChapters = json['chapter_ids'] as List<dynamic>? ?? const [];
    return PracticeExamRecord(
      examPracticeId: _readInt(json['exam_practice_id']),
      schoolId: _readInt(json['school_id']),
      schoolDivId: _readNullableInt(json['school_div_id']),
      courseYearId:
          json['course_year_id'] != null ? _readInt(json['course_year_id']) : 1,
      subjectId: _readInt(json['subject_id']),
      subjectTitle: (json['subject_title'] as String?) ?? '',
      title: (json['title'] as String?) ?? '',
      description: (json['description'] as String?) ?? '',
      maxMarks:
          json['max_marks'] != null
              ? _readInt(json['max_marks'])
              : _readInt(json['max_score']),
      passingMarks:
          json['passing_marks'] != null
              ? _readInt(json['passing_marks'])
              : _readInt(json['passing_score']),
      isLive: json['is_live'] == null || _readBool(json['is_live']),
      isPrivate: _readBool(json['is_private']),
      chapterIds: [for (final id in rawChapters) _readInt(id)],
      startTime: json['start_time'] as String?,
      endTime: json['end_time'] as String?,
    );
  }
}

/// Normalized view item across `Unit`, `Term / Main`, and `Practice` tiers.
final class UnifiedExamSummary {
  const UnifiedExamSummary({
    required this.id,
    required this.tier,
    required this.schoolId,
    required this.title,
    required this.description,
    required this.maxScore,
    required this.passingScore,
    this.subjectId,
    this.subjectTitle = '',
    this.schoolDivId,
    this.divName = '',
    this.isConductedOrLive = false,
    this.resultsUploaded = false,
    this.questionPaperLink,
    this.linkedExamIds = const <int>[],
    this.chapterIds = const <int>[],
    this.startDateOrTime,
    this.endDateOrTime,
  });

  final int id;
  final ExamTier tier;
  final int schoolId;
  final String title;
  final String description;
  final int maxScore;
  final int passingScore;
  final int? subjectId;
  final String subjectTitle;
  final int? schoolDivId;
  final String divName;
  final bool isConductedOrLive;
  final bool resultsUploaded;
  final String? questionPaperLink;
  final List<int> linkedExamIds;
  final List<int> chapterIds;
  final String? startDateOrTime;
  final String? endDateOrTime;

  String get selectionKey => '${tier.wireValue}:$id';

  factory UnifiedExamSummary.fromUnit(UnitExamRecord e) => UnifiedExamSummary(
    id: e.examId,
    tier: ExamTier.unit,
    schoolId: e.schoolId,
    title: e.title,
    description: e.description,
    maxScore: e.maxScore,
    passingScore: e.passingScore,
    subjectId: e.subjectId,
    subjectTitle: e.subjectTitle,
    schoolDivId: e.schoolDivId,
    divName: e.divName,
    isConductedOrLive: e.examConducted,
    resultsUploaded: e.resultsUploaded,
    questionPaperLink: e.questionPaperLink,
    startDateOrTime: e.examStartTime,
    endDateOrTime: e.examEndTime,
  );

  factory UnifiedExamSummary.fromTerm(TermExamRecord m) => UnifiedExamSummary(
    id: m.examMainId,
    tier: ExamTier.term,
    schoolId: m.schoolId,
    title: m.title,
    description: m.description,
    maxScore: m.maxScore,
    passingScore: m.passingScore,
    schoolDivId: m.schoolDivId,
    divName: m.schoolDivId > 0 ? 'Div #${m.schoolDivId}' : '',
    isConductedOrLive: m.conducted,
    resultsUploaded: m.resultsUploaded,
    linkedExamIds: m.linkedExamIds,
    startDateOrTime: m.examStartDate,
    endDateOrTime: m.examEndDate,
  );

  factory UnifiedExamSummary.fromPractice(PracticeExamRecord p) =>
      UnifiedExamSummary(
        id: p.examPracticeId,
        tier: ExamTier.practice,
        schoolId: p.schoolId,
        title: p.title,
        description: p.description,
        maxScore: p.maxMarks,
        passingScore: p.passingMarks,
        subjectId: p.subjectId,
        subjectTitle: p.subjectTitle,
        schoolDivId: p.schoolDivId,
        divName: p.schoolDivId != null ? 'Div #${p.schoolDivId}' : 'Self-Study',
        isConductedOrLive: p.isLive,
        chapterIds: p.chapterIds,
        startDateOrTime: p.startTime,
        endDateOrTime: p.endTime,
      );
}

final class ThreeTierExamsBundle {
  const ThreeTierExamsBundle({
    required this.schoolId,
    this.tierFilter,
    required this.exams,
    required this.examMains,
    required this.examPractices,
  });

  final int schoolId;
  final ExamTier? tierFilter;
  final List<UnitExamRecord> exams;
  final List<TermExamRecord> examMains;
  final List<PracticeExamRecord> examPractices;

  List<UnifiedExamSummary> forTier(ExamTier? tier) => switch (tier) {
    ExamTier.unit => [for (final e in exams) UnifiedExamSummary.fromUnit(e)],
    ExamTier.term => [
      for (final m in examMains) UnifiedExamSummary.fromTerm(m),
    ],
    ExamTier.practice => [
      for (final p in examPractices) UnifiedExamSummary.fromPractice(p),
    ],
    null => [
      for (final e in exams) UnifiedExamSummary.fromUnit(e),
      for (final m in examMains) UnifiedExamSummary.fromTerm(m),
      for (final p in examPractices) UnifiedExamSummary.fromPractice(p),
    ],
  };

  factory ThreeTierExamsBundle.fromJson(Map<String, dynamic> json) {
    final rawFilter = json['tier_filter'] as String?;
    final eRaw = json['exams'] as List<dynamic>? ?? const [];
    final mRaw = json['exam_mains'] as List<dynamic>? ?? const [];
    final pRaw = json['exam_practices'] as List<dynamic>? ?? const [];
    return ThreeTierExamsBundle(
      schoolId: _readInt(json['school_id']),
      tierFilter:
          (rawFilter == null || rawFilter.trim().isEmpty)
              ? null
              : ExamTier.fromWire(rawFilter),
      exams: [
        for (final e in eRaw)
          if (e is Map<String, dynamic>) UnitExamRecord.fromJson(e),
      ],
      examMains: [
        for (final m in mRaw)
          if (m is Map<String, dynamic>) TermExamRecord.fromJson(m),
      ],
      examPractices: [
        for (final p in pRaw)
          if (p is Map<String, dynamic>) PracticeExamRecord.fromJson(p),
      ],
    );
  }
}

final class Stage2ExamResultEntry {
  const Stage2ExamResultEntry({
    required this.examResultId,
    required this.studentId,
    required this.studentName,
    this.rollNumber,
    this.rank,
    this.obtainedScore,
    required this.maxScore,
    this.passingScore = 40,
    this.teacherCommentTitle,
    this.teacherComment,
    this.studentPaperLink,
  });

  final int examResultId;
  final int studentId;
  final String studentName;
  final int? rollNumber;
  final int? rank;
  final int? obtainedScore;
  final int maxScore;
  final int passingScore;
  final String? teacherCommentTitle;
  final String? teacherComment;
  final String? studentPaperLink;

  double get percentage =>
      (obtainedScore != null && maxScore > 0)
          ? ((obtainedScore! / maxScore) * 100.0).clamp(0.0, 100.0)
          : 0.0;

  factory Stage2ExamResultEntry.fromJson(Map<String, dynamic> json) =>
      Stage2ExamResultEntry(
        examResultId: _readInt(json['exam_result_id']),
        studentId: _readInt(json['student_id']),
        studentName: (json['student_name'] as String?) ?? '',
        rollNumber: _readNullableInt(json['roll_number']),
        rank: _readNullableInt(json['rank']),
        obtainedScore: _readNullableInt(json['obtained_score']),
        maxScore: _readInt(json['max_score']),
        passingScore:
            json['passing_score'] != null
                ? _readInt(json['passing_score'])
                : 40,
        teacherCommentTitle: json['teacher_comment_title'] as String?,
        teacherComment: json['teacher_comment'] as String?,
        studentPaperLink: json['student_paper_link'] as String?,
      );
}

final class Stage2ExamResultsBundle {
  const Stage2ExamResultsBundle({
    required this.examId,
    required this.schoolId,
    required this.subjectId,
    required this.subjectTitle,
    required this.title,
    required this.maxScore,
    required this.passingScore,
    required this.results,
  });

  final int examId;
  final int schoolId;
  final int subjectId;
  final String subjectTitle;
  final String title;
  final int maxScore;
  final int passingScore;
  final List<Stage2ExamResultEntry> results;

  double get classAveragePercentage {
    final scored = results.where((r) => r.obtainedScore != null).toList();
    if (scored.isEmpty || maxScore <= 0) return 0.0;
    var sum = 0.0;
    for (final r in scored) {
      sum += r.percentage;
    }
    return (sum / scored.length).clamp(0.0, 100.0);
  }

  factory Stage2ExamResultsBundle.fromJson(Map<String, dynamic> json) {
    final exam = json['exam'] as Map<String, dynamic>? ?? const {};
    final rRaw = json['results'] as List<dynamic>? ?? const [];
    return Stage2ExamResultsBundle(
      examId: _readInt(exam['exam_id']),
      schoolId: _readInt(exam['school_id']),
      subjectId: _readInt(exam['subject_id']),
      subjectTitle: (exam['subject_title'] as String?) ?? '',
      title: (exam['title'] as String?) ?? 'Exam',
      maxScore: _readInt(exam['max_score']),
      passingScore: _readInt(exam['passing_score']),
      results: [
        for (final r in rRaw)
          if (r is Map<String, dynamic>) Stage2ExamResultEntry.fromJson(r),
      ],
    );
  }
}

// =============================================================================
// S2.7 Question Bank CRUD
// =============================================================================

final class QuestionBankOptions {
  const QuestionBankOptions({
    required this.a,
    required this.b,
    required this.c,
    required this.d,
  });

  final String a;
  final String b;
  final String c;
  final String d;

  String forKey(String key) => switch (key.trim().toLowerCase()) {
    'a' => a,
    'b' => b,
    'c' => c,
    'd' => d,
    _ => a,
  };

  Map<String, String> toJson() => <String, String>{
    'a': a,
    'b': b,
    'c': c,
    'd': d,
  };

  factory QuestionBankOptions.fromJson(Map<String, dynamic> json) =>
      QuestionBankOptions(
        a: (json['a'] as String?) ?? '',
        b: (json['b'] as String?) ?? '',
        c: (json['c'] as String?) ?? '',
        d: (json['d'] as String?) ?? '',
      );
}

final class QuestionBankItem {
  const QuestionBankItem({
    required this.questionBankId,
    required this.schoolId,
    required this.subjectId,
    this.subjectTitle = '',
    required this.chapterId,
    this.chapterTitle = '',
    required this.difficulty,
    required this.marks,
    this.timeNeeded = 3,
    this.usedCount = 0,
    this.isPublic = true,
    required this.isMultipleChoice,
    required this.questionText,
    this.options,
    this.correctChoice,
    this.answerText,
  });

  final int questionBankId;
  final int schoolId;
  final int subjectId;
  final String subjectTitle;
  final int chapterId;
  final String chapterTitle;
  final int difficulty;
  final int marks;
  final int timeNeeded;
  final int usedCount;
  final bool isPublic;
  final bool isMultipleChoice;
  final String questionText;
  final QuestionBankOptions? options;
  final String? correctChoice;
  final String? answerText;

  QuestionBankItem copyWith({
    String? questionText,
    String? answerText,
    int? difficulty,
    int? marks,
    int? usedCount,
  }) => QuestionBankItem(
    questionBankId: questionBankId,
    schoolId: schoolId,
    subjectId: subjectId,
    subjectTitle: subjectTitle,
    chapterId: chapterId,
    chapterTitle: chapterTitle,
    difficulty: difficulty ?? this.difficulty,
    marks: marks ?? this.marks,
    timeNeeded: timeNeeded,
    usedCount: usedCount ?? this.usedCount,
    isPublic: isPublic,
    isMultipleChoice: isMultipleChoice,
    questionText: questionText ?? this.questionText,
    options: options,
    correctChoice: correctChoice,
    answerText: answerText ?? this.answerText,
  );

  factory QuestionBankItem.fromJson(Map<String, dynamic> json) {
    final optsRaw = json['options'];
    return QuestionBankItem(
      questionBankId: _readInt(json['question_bank_id']),
      schoolId: _readInt(json['school_id']),
      subjectId: _readInt(json['subject_id']),
      subjectTitle: (json['subject_title'] as String?) ?? '',
      chapterId: _readInt(json['chapter_id']),
      chapterTitle: (json['chapter_title'] as String?) ?? '',
      difficulty: json['difficulty'] != null ? _readInt(json['difficulty']) : 1,
      marks: json['marks'] != null ? _readInt(json['marks']) : 2,
      timeNeeded:
          json['time_needed'] != null ? _readInt(json['time_needed']) : 3,
      usedCount: _readInt(json['used_count']),
      isPublic: _readBool(json['is_public']),
      isMultipleChoice: _readBool(json['is_multiple_choice']),
      questionText: (json['question_text'] as String?) ?? '',
      options:
          optsRaw is Map<String, dynamic>
              ? QuestionBankOptions.fromJson(optsRaw)
              : null,
      correctChoice: json['correct_choice'] as String?,
      answerText: json['answer_text'] as String?,
    );
  }
}

// =============================================================================
// S2.7 Multi-Section Question Paper & `%PDF-1.4` Exporter
// =============================================================================

final class PaperQuestionSelection {
  const PaperQuestionSelection({
    required this.questionBankId,
    required this.marks,
  });

  final int questionBankId;
  final int marks;

  Map<String, dynamic> toJson() => <String, dynamic>{
    'question_bank_id': questionBankId,
    'marks': marks,
  };
}

final class PaperSectionDraft {
  const PaperSectionDraft({
    required this.number,
    required this.title,
    this.instructions,
    this.hasMultipleChoice = false,
    this.timeNeeded = 15,
    required this.questions,
  });

  final int number;
  final String title;
  final String? instructions;
  final bool hasMultipleChoice;
  final int timeNeeded;
  final List<PaperQuestionSelection> questions;

  int get totalMarks {
    var sum = 0;
    for (final q in questions) {
      sum += q.marks;
    }
    return sum;
  }

  Map<String, dynamic> toJson() => <String, dynamic>{
    'number': number,
    'title': title,
    if (instructions != null && instructions!.trim().isNotEmpty)
      'instructions': instructions!.trim(),
    'has_multiple_choice': hasMultipleChoice,
    'time_needed': timeNeeded,
    'questions': [for (final q in questions) q.toJson()],
  };
}

final class QuestionPaperSection {
  const QuestionPaperSection({
    required this.questionPaperSectionId,
    required this.number,
    required this.title,
    this.instructions,
    this.hasMultipleChoice = false,
    required this.marks,
    this.timeNeeded = 15,
    required this.numberOfQuestions,
    this.questions = const <QuestionBankItem>[],
  });

  final int questionPaperSectionId;
  final int number;
  final String title;
  final String? instructions;
  final bool hasMultipleChoice;
  final int marks;
  final int timeNeeded;
  final int numberOfQuestions;
  final List<QuestionBankItem> questions;

  factory QuestionPaperSection.fromJson(Map<String, dynamic> json) {
    final qRaw = json['questions'] as List<dynamic>? ?? const [];
    return QuestionPaperSection(
      questionPaperSectionId: _readInt(json['question_paper_section_id']),
      number: json['number'] != null ? _readInt(json['number']) : 1,
      title: (json['title'] as String?) ?? 'Section 1',
      instructions: json['instructions'] as String?,
      hasMultipleChoice: _readBool(json['has_multiple_choice']),
      marks: _readInt(json['marks']),
      timeNeeded:
          json['time_needed'] != null ? _readInt(json['time_needed']) : 15,
      numberOfQuestions:
          json['number_of_questions'] != null
              ? _readInt(json['number_of_questions'])
              : qRaw.length,
      questions: [
        for (final q in qRaw)
          if (q is Map<String, dynamic>) QuestionBankItem.fromJson(q),
      ],
    );
  }
}

final class QuestionPaperSummary {
  const QuestionPaperSummary({
    required this.questionPaperId,
    required this.schoolId,
    this.subjectId,
    this.subjectTitle = '',
    this.examId,
    this.examPracticeId,
    this.examTitle,
    required this.title,
    this.instructions = '',
    this.durationMinutes = 60,
    required this.totalMarks,
    this.isFinal = true,
    this.questionPdfDocumentId,
    this.questionDownloadLink,
    this.solutionPdfDocumentId,
    this.solutionDownloadLink,
    this.sections = const <QuestionPaperSection>[],
  });

  final int questionPaperId;
  final int schoolId;
  final int? subjectId;
  final String subjectTitle;
  final int? examId;
  final int? examPracticeId;
  final String? examTitle;
  final String title;
  final String instructions;
  final int durationMinutes;
  final int totalMarks;
  final bool isFinal;
  final int? questionPdfDocumentId;
  final String? questionDownloadLink;
  final int? solutionPdfDocumentId;
  final String? solutionDownloadLink;
  final List<QuestionPaperSection> sections;

  QuestionPaperSummary copyWith({
    int? questionPdfDocumentId,
    String? questionDownloadLink,
    int? solutionPdfDocumentId,
    String? solutionDownloadLink,
    List<QuestionPaperSection>? sections,
    int? totalMarks,
  }) => QuestionPaperSummary(
    questionPaperId: questionPaperId,
    schoolId: schoolId,
    subjectId: subjectId,
    subjectTitle: subjectTitle,
    examId: examId,
    examPracticeId: examPracticeId,
    examTitle: examTitle,
    title: title,
    instructions: instructions,
    durationMinutes: durationMinutes,
    totalMarks: totalMarks ?? this.totalMarks,
    isFinal: isFinal,
    questionPdfDocumentId: questionPdfDocumentId ?? this.questionPdfDocumentId,
    questionDownloadLink: questionDownloadLink ?? this.questionDownloadLink,
    solutionPdfDocumentId: solutionPdfDocumentId ?? this.solutionPdfDocumentId,
    solutionDownloadLink: solutionDownloadLink ?? this.solutionDownloadLink,
    sections: sections ?? this.sections,
  );

  factory QuestionPaperSummary.fromJson(Map<String, dynamic> json) {
    final secRaw = json['sections'] as List<dynamic>? ?? const [];
    return QuestionPaperSummary(
      questionPaperId: _readInt(json['question_paper_id']),
      schoolId: _readInt(json['school_id']),
      subjectId: _readNullableInt(json['subject_id']),
      subjectTitle: (json['subject_title'] as String?) ?? '',
      examId: _readNullableInt(json['exam_id']),
      examPracticeId: _readNullableInt(json['exam_practice_id']),
      examTitle: json['exam_title'] as String?,
      title: (json['title'] as String?) ?? 'Question Paper',
      instructions: (json['instructions'] as String?) ?? '',
      durationMinutes:
          json['duration_minutes'] != null
              ? _readInt(json['duration_minutes'])
              : 60,
      totalMarks: _readInt(json['total_marks']),
      isFinal: json['is_final'] == null || _readBool(json['is_final']),
      questionPdfDocumentId: _readNullableInt(json['question_pdf_document_id']),
      questionDownloadLink: json['question_download_link'] as String?,
      solutionPdfDocumentId: _readNullableInt(json['solution_pdf_document_id']),
      solutionDownloadLink: json['solution_download_link'] as String?,
      sections: [
        for (final s in secRaw)
          if (s is Map<String, dynamic>) QuestionPaperSection.fromJson(s),
      ],
    );
  }
}

final class ExportedPaperDocumentRef {
  const ExportedPaperDocumentRef({
    required this.documentId,
    required this.versionId,
    required this.title,
    required this.category,
    required this.visibilityScope,
    required this.mimeType,
    required this.byteSize,
    this.sha256Checksum = '',
    this.previewUrl = '',
    this.downloadUrl = '',
  });

  final int documentId;
  final int versionId;
  final String title;
  final String category;
  final DmsVisibilityScope visibilityScope;
  final String mimeType;
  final int byteSize;
  final String sha256Checksum;
  final String previewUrl;
  final String downloadUrl;

  DmsDocument toDmsDocument({required int schoolId, String? filename}) {
    final resolvedFilename =
        filename ??
        '${category.replaceAll('_', '-')}-$documentId.${mimeType.contains('pdf') ? 'pdf' : 'bin'}';
    final version = DmsVersion(
      versionId: versionId > 0 ? versionId : documentId,
      versionNumber: 1,
      storageDriver: 's3',
      originalFilename: resolvedFilename,
      mimeType: mimeType,
      byteSize: byteSize,
      sha256Checksum: sha256Checksum,
    );
    return DmsDocument(
      documentId: documentId,
      schoolId: schoolId,
      title: title,
      category: category,
      visibilityScope: visibilityScope,
      verificationStatus: DmsVerificationStatus.verified,
      versionCount: 1,
      currentVersion: version,
      versions: [version],
    );
  }

  factory ExportedPaperDocumentRef.fromJson(Map<String, dynamic> json) =>
      ExportedPaperDocumentRef(
        documentId: _readInt(json['document_id']),
        versionId:
            json['version_id'] != null
                ? _readInt(json['version_id'])
                : _readInt(json['document_id']),
        title: (json['title'] as String?) ?? 'Exam Paper PDF',
        category: (json['category'] as String?) ?? 'question_paper',
        visibilityScope: DmsVisibilityScope.fromWire(
          json['visibility_scope'] as String?,
        ),
        mimeType: (json['mime_type'] as String?) ?? 'application/pdf',
        byteSize: _readInt(json['byte_size']),
        sha256Checksum: (json['sha256_checksum'] as String?) ?? '',
        previewUrl: (json['preview_url'] as String?) ?? '',
        downloadUrl: (json['download_url'] as String?) ?? '',
      );
}

final class QuestionPaperExportResult {
  const QuestionPaperExportResult({
    required this.questionPaperId,
    this.examId,
    required this.totalMarks,
    this.exportedByRole = '',
    required this.questionPaperDocument,
    required this.solutionPaperDocument,
  });

  final int questionPaperId;
  final int? examId;
  final int totalMarks;
  final String exportedByRole;
  final ExportedPaperDocumentRef questionPaperDocument;
  final ExportedPaperDocumentRef solutionPaperDocument;

  factory QuestionPaperExportResult.fromJson(Map<String, dynamic> json) =>
      QuestionPaperExportResult(
        questionPaperId: _readInt(json['question_paper_id']),
        examId: _readNullableInt(json['exam_id']),
        totalMarks: _readInt(json['total_marks']),
        exportedByRole: (json['exported_by_role'] as String?) ?? '',
        questionPaperDocument: ExportedPaperDocumentRef.fromJson(
          json['question_paper_document'] as Map<String, dynamic>? ?? const {},
        ),
        solutionPaperDocument: ExportedPaperDocumentRef.fromJson(
          json['solution_paper_document'] as Map<String, dynamic>? ?? const {},
        ),
      );
}

// =============================================================================
// S2.8 Handwritten Answer-Sheet Submission & Red-Pen Canvas Grader
// =============================================================================

final class ExamSubmissionRecord {
  const ExamSubmissionRecord({
    required this.submissionId,
    required this.schoolId,
    required this.examId,
    required this.studentId,
    required this.studentName,
    this.rollNumber,
    required this.status,
    this.documentIds = const <int>[],
    this.primaryDocumentId,
    this.primaryPreviewUrl,
    this.annotatedDocumentId,
    this.annotatedPreviewUrl,
    this.annotationsJson = const <Map<String, dynamic>>[],
    this.marksObtained,
    required this.maxMarks,
    this.teacherRemarks,
    this.submittedAt,
    this.gradedAt,
  });

  final int submissionId;
  final int schoolId;
  final int examId;
  final int studentId;
  final String studentName;
  final int? rollNumber;
  final String status;
  final List<int> documentIds;
  final int? primaryDocumentId;
  final String? primaryPreviewUrl;
  final int? annotatedDocumentId;
  final String? annotatedPreviewUrl;
  final List<Map<String, dynamic>> annotationsJson;
  final double? marksObtained;
  final double maxMarks;
  final String? teacherRemarks;
  final String? submittedAt;
  final String? gradedAt;

  bool get isGraded => status == 'graded' || marksObtained != null;

  ExamSubmissionRecord copyWith({
    String? status,
    List<int>? documentIds,
    int? primaryDocumentId,
    String? primaryPreviewUrl,
    int? annotatedDocumentId,
    String? annotatedPreviewUrl,
    List<Map<String, dynamic>>? annotationsJson,
    double? marksObtained,
    double? maxMarks,
    String? teacherRemarks,
    String? gradedAt,
  }) => ExamSubmissionRecord(
    submissionId: submissionId,
    schoolId: schoolId,
    examId: examId,
    studentId: studentId,
    studentName: studentName,
    rollNumber: rollNumber,
    status: status ?? this.status,
    documentIds: documentIds ?? this.documentIds,
    primaryDocumentId: primaryDocumentId ?? this.primaryDocumentId,
    primaryPreviewUrl: primaryPreviewUrl ?? this.primaryPreviewUrl,
    annotatedDocumentId: annotatedDocumentId ?? this.annotatedDocumentId,
    annotatedPreviewUrl: annotatedPreviewUrl ?? this.annotatedPreviewUrl,
    annotationsJson: annotationsJson ?? this.annotationsJson,
    marksObtained: marksObtained ?? this.marksObtained,
    maxMarks: maxMarks ?? this.maxMarks,
    teacherRemarks: teacherRemarks ?? this.teacherRemarks,
    submittedAt: submittedAt,
    gradedAt: gradedAt ?? this.gradedAt,
  );

  factory ExamSubmissionRecord.fromJson(Map<String, dynamic> json) {
    final rawDocs = json['document_ids'];
    final docsRaw = rawDocs is List ? rawDocs : const <dynamic>[];
    final rawAnn = json['annotations_json'];
    final annRaw =
        rawAnn is List
            ? rawAnn
            : (rawAnn is Map ? <dynamic>[rawAnn] : const <dynamic>[]);
    final parsedAnnotations = <Map<String, dynamic>>[];
    for (final item in annRaw) {
      if (item is Map<String, dynamic>) {
        parsedAnnotations.add(item);
      } else if (item is Map) {
        parsedAnnotations.add(item.map((k, v) => MapEntry(k.toString(), v)));
      }
    }
    return ExamSubmissionRecord(
      submissionId: _readInt(json['submission_id']),
      schoolId: _readInt(json['school_id']),
      examId: _readInt(json['exam_id']),
      studentId: _readInt(json['student_id']),
      studentName: (json['student_name'] as String?) ?? 'Student',
      rollNumber: _readNullableInt(json['roll_number']),
      status: (json['status'] as String?) ?? 'submitted',
      documentIds: [for (final id in docsRaw) _readInt(id)],
      primaryDocumentId: _readNullableInt(json['primary_document_id']),
      primaryPreviewUrl: json['primary_preview_url'] as String?,
      annotatedDocumentId: _readNullableInt(json['annotated_document_id']),
      annotatedPreviewUrl: json['annotated_preview_url'] as String?,
      annotationsJson: parsedAnnotations,
      marksObtained: _readNullableDouble(json['marks_obtained']),
      maxMarks:
          json['max_marks'] != null ? _readDouble(json['max_marks']) : 100.0,
      teacherRemarks: json['teacher_remarks'] as String?,
      submittedAt: json['submitted_at'] as String?,
      gradedAt: json['graded_at'] as String?,
    );
  }
}

final class ExamSubmissionsBundle {
  const ExamSubmissionsBundle({required this.exam, required this.submissions});

  final UnitExamRecord exam;
  final List<ExamSubmissionRecord> submissions;

  factory ExamSubmissionsBundle.fromJson(Map<String, dynamic> json) {
    final sRaw = json['submissions'] as List<dynamic>? ?? const [];
    return ExamSubmissionsBundle(
      exam: UnitExamRecord.fromJson(
        json['exam'] as Map<String, dynamic>? ?? const {},
      ),
      submissions: [
        for (final s in sRaw)
          if (s is Map<String, dynamic>) ExamSubmissionRecord.fromJson(s),
      ],
    );
  }
}

final class GradedSubmissionResult {
  const GradedSubmissionResult({this.submission, required this.examResult});

  final ExamSubmissionRecord? submission;
  final Stage2ExamResultEntry examResult;

  factory GradedSubmissionResult.fromJson(Map<String, dynamic> json) {
    final subRaw = json['submission'];
    return GradedSubmissionResult(
      submission:
          subRaw is Map<String, dynamic>
              ? ExamSubmissionRecord.fromJson(subRaw)
              : null,
      examResult: Stage2ExamResultEntry.fromJson(
        json['exam_result'] as Map<String, dynamic>? ?? const {},
      ),
    );
  }
}

// =============================================================================
// S2.8 Exam Coach Student Goals
// =============================================================================

final class ExamCoachGoalRecord {
  const ExamCoachGoalRecord({
    required this.studentGoalId,
    required this.studentId,
    required this.studentName,
    required this.subjectId,
    required this.subjectTitle,
    required this.target,
    required this.predicted,
    this.studentLevel,
    this.studentAverage,
    this.dateGoal,
  });

  final int studentGoalId;
  final int studentId;
  final String studentName;
  final int subjectId;
  final String subjectTitle;
  final int target;
  final int predicted;
  final int? studentLevel;
  final int? studentAverage;
  final String? dateGoal;

  double get readinessPercentage =>
      target > 0 ? ((predicted / target) * 100.0).clamp(0.0, 100.0) : 0.0;

  ExamCoachGoalRecord copyWith({
    int? target,
    int? predicted,
    String? dateGoal,
  }) => ExamCoachGoalRecord(
    studentGoalId: studentGoalId,
    studentId: studentId,
    studentName: studentName,
    subjectId: subjectId,
    subjectTitle: subjectTitle,
    target: target ?? this.target,
    predicted: predicted ?? this.predicted,
    studentLevel: studentLevel,
    studentAverage: studentAverage,
    dateGoal: dateGoal ?? this.dateGoal,
  );

  factory ExamCoachGoalRecord.fromJson(Map<String, dynamic> json) =>
      ExamCoachGoalRecord(
        studentGoalId: _readInt(json['student_goal_id']),
        studentId: _readInt(json['student_id']),
        studentName: (json['student_name'] as String?) ?? '',
        subjectId: _readInt(json['subject_id']),
        subjectTitle: (json['subject_title'] as String?) ?? '',
        target: _readInt(json['target']),
        predicted: _readInt(json['predicted']),
        studentLevel: _readNullableInt(json['student_level']),
        studentAverage: _readNullableInt(json['student_average']),
        dateGoal: json['date_goal'] as String?,
      );
}

// =============================================================================
// S2.10 360-Degree 5-Dimension Evaluations & Reporting Hierarchy
// =============================================================================

enum EvaluationTargetType {
  student('student', 'Students', 'Student'),
  teacher('teacher', 'Teachers', 'Teacher'),
  staff('staff', 'Back-Office & Campus Staff', 'Staff Member');

  const EvaluationTargetType(this.wireValue, this.label, this.singularLabel);

  final String wireValue;
  final String label;
  final String singularLabel;

  static EvaluationTargetType fromWire(String? raw) {
    final norm = (raw ?? '').trim().toLowerCase();
    for (final t in EvaluationTargetType.values) {
      if (t.wireValue == norm) return t;
    }
    return EvaluationTargetType.student;
  }
}

final class EvaluationDimensions {
  const EvaluationDimensions({
    required this.academicsMastery,
    required this.disciplinePunctuality,
    required this.participationTeamwork,
    required this.communication,
    required this.initiativeGrowth,
  });

  final int academicsMastery;
  final int disciplinePunctuality;
  final int participationTeamwork;
  final int communication;
  final int initiativeGrowth;

  double get overallScore =>
      (academicsMastery +
          disciplinePunctuality +
          participationTeamwork +
          communication +
          initiativeGrowth) /
      5.0;

  int get overallPercentage => (overallScore * 20.0).round();

  List<AppGaugeSegment> toGaugeSegments() => <AppGaugeSegment>[
    AppGaugeSegment.fromPercentage(
      label: 'Mastery',
      percentage: academicsMastery * 20.0,
      tone: AppGaugeTone.primary,
    ),
    AppGaugeSegment.fromPercentage(
      label: 'Discipline',
      percentage: disciplinePunctuality * 20.0,
      tone: AppGaugeTone.secondary,
    ),
    AppGaugeSegment.fromPercentage(
      label: 'Teamwork',
      percentage: participationTeamwork * 20.0,
      tone: AppGaugeTone.tertiary,
    ),
    AppGaugeSegment.fromPercentage(
      label: 'Communication',
      percentage: communication * 20.0,
      tone: AppGaugeTone.primary,
    ),
    AppGaugeSegment.fromPercentage(
      label: 'Growth',
      percentage: initiativeGrowth * 20.0,
      tone: AppGaugeTone.secondary,
    ),
  ];

  Map<String, int> toJson() => <String, int>{
    'academics_mastery': academicsMastery,
    'discipline_punctuality': disciplinePunctuality,
    'participation_teamwork': participationTeamwork,
    'communication': communication,
    'initiative_growth': initiativeGrowth,
  };

  factory EvaluationDimensions.fromJson(Map<String, dynamic> json) {
    final nested =
        json['dimensions'] is Map<String, dynamic>
            ? json['dimensions'] as Map<String, dynamic>
            : json;
    return EvaluationDimensions(
      academicsMastery: _readInt(nested['academics_mastery']).clamp(1, 5),
      disciplinePunctuality: _readInt(
        nested['discipline_punctuality'],
      ).clamp(1, 5),
      participationTeamwork: _readInt(
        nested['participation_teamwork'],
      ).clamp(1, 5),
      communication: _readInt(nested['communication']).clamp(1, 5),
      initiativeGrowth: _readInt(nested['initiative_growth']).clamp(1, 5),
    );
  }
}

final class EvaluationDimensionAverages {
  const EvaluationDimensionAverages({
    required this.count,
    this.academicsMastery,
    this.disciplinePunctuality,
    this.participationTeamwork,
    this.communication,
    this.initiativeGrowth,
    this.overallScore,
  });

  final int count;
  final double? academicsMastery;
  final double? disciplinePunctuality;
  final double? participationTeamwork;
  final double? communication;
  final double? initiativeGrowth;
  final double? overallScore;

  double get resolvedOverallPercentage =>
      overallScore != null ? (overallScore! * 20.0).clamp(0.0, 100.0) : 0.0;

  List<AppGaugeSegment> toGaugeSegments() => <AppGaugeSegment>[
    AppGaugeSegment.fromPercentage(
      label: 'Mastery',
      percentage: (academicsMastery ?? 0.0) * 20.0,
      tone: AppGaugeTone.primary,
    ),
    AppGaugeSegment.fromPercentage(
      label: 'Discipline',
      percentage: (disciplinePunctuality ?? 0.0) * 20.0,
      tone: AppGaugeTone.secondary,
    ),
    AppGaugeSegment.fromPercentage(
      label: 'Teamwork',
      percentage: (participationTeamwork ?? 0.0) * 20.0,
      tone: AppGaugeTone.tertiary,
    ),
    AppGaugeSegment.fromPercentage(
      label: 'Communication',
      percentage: (communication ?? 0.0) * 20.0,
      tone: AppGaugeTone.primary,
    ),
    AppGaugeSegment.fromPercentage(
      label: 'Growth',
      percentage: (initiativeGrowth ?? 0.0) * 20.0,
      tone: AppGaugeTone.secondary,
    ),
  ];

  factory EvaluationDimensionAverages.fromJson(
    Map<String, dynamic> json,
  ) => EvaluationDimensionAverages(
    count: _readInt(json['count']),
    academicsMastery: _readNullableDouble(json['academics_mastery']),
    disciplinePunctuality: _readNullableDouble(json['discipline_punctuality']),
    participationTeamwork: _readNullableDouble(json['participation_teamwork']),
    communication: _readNullableDouble(json['communication']),
    initiativeGrowth: _readNullableDouble(json['initiative_growth']),
    overallScore: _readNullableDouble(json['overall_score']),
  );
}

final class EvaluationRecord {
  const EvaluationRecord({
    required this.evaluationId,
    required this.schoolId,
    required this.targetType,
    required this.targetId,
    this.targetPrimeId,
    required this.targetName,
    this.subjectId,
    this.subjectTitle = '',
    required this.evaluationMonth,
    required this.dimensions,
    required this.overallScore,
    required this.overallPercentage,
    this.strengthsNote,
    this.improvementNote,
    required this.evaluatorPrimeId,
    required this.evaluatorName,
    required this.evaluatorRole,
    this.createdAt,
    this.updatedAt,
  });

  final int evaluationId;
  final int schoolId;
  final EvaluationTargetType targetType;
  final int targetId;
  final int? targetPrimeId;
  final String targetName;
  final int? subjectId;
  final String subjectTitle;
  final String evaluationMonth;
  final EvaluationDimensions dimensions;
  final double overallScore;
  final int overallPercentage;
  final String? strengthsNote;
  final String? improvementNote;
  final int evaluatorPrimeId;
  final String evaluatorName;
  final String evaluatorRole;
  final String? createdAt;
  final String? updatedAt;

  factory EvaluationRecord.fromJson(Map<String, dynamic> json) {
    final dims = EvaluationDimensions.fromJson(json);
    final rawOverall =
        json['overall_score'] != null
            ? _readDouble(json['overall_score'])
            : dims.overallScore;
    return EvaluationRecord(
      evaluationId: _readInt(json['evaluation_id']),
      schoolId: _readInt(json['school_id']),
      targetType: EvaluationTargetType.fromWire(json['target_type'] as String?),
      targetId: _readInt(json['target_id']),
      targetPrimeId: _readNullableInt(json['target_prime_id']),
      targetName: (json['target_name'] as String?) ?? 'Member',
      subjectId: _readNullableInt(json['subject_id']),
      subjectTitle: (json['subject_title'] as String?) ?? '',
      evaluationMonth: (json['evaluation_month'] as String?) ?? '',
      dimensions: dims,
      overallScore: rawOverall,
      overallPercentage:
          json['overall_percentage'] != null
              ? _readInt(json['overall_percentage'])
              : (rawOverall * 20.0).round(),
      strengthsNote: json['strengths_note'] as String?,
      improvementNote: json['improvement_note'] as String?,
      evaluatorPrimeId: _readInt(json['evaluator_prime_id']),
      evaluatorName: (json['evaluator_name'] as String?) ?? '',
      evaluatorRole: (json['evaluator_role'] as String?) ?? '',
      createdAt: json['created_at'] as String?,
      updatedAt: json['updated_at'] as String?,
    );
  }
}

final class EvaluationsBundle {
  const EvaluationsBundle({
    required this.schoolId,
    required this.evaluations,
    required this.dimensionAverages,
  });

  final int schoolId;
  final List<EvaluationRecord> evaluations;
  final EvaluationDimensionAverages dimensionAverages;

  factory EvaluationsBundle.fromJson(Map<String, dynamic> json) {
    final evRaw = json['evaluations'] as List<dynamic>? ?? const [];
    return EvaluationsBundle(
      schoolId: _readInt(json['school_id']),
      evaluations: [
        for (final e in evRaw)
          if (e is Map<String, dynamic>) EvaluationRecord.fromJson(e),
      ],
      dimensionAverages: EvaluationDimensionAverages.fromJson(
        json['dimension_averages'] as Map<String, dynamic>? ?? const {},
      ),
    );
  }
}

final class ReportingHierarchyNode {
  const ReportingHierarchyNode({
    required this.employeeId,
    required this.employeeRegId,
    required this.primeId,
    required this.targetType,
    required this.targetId,
    required this.subRole,
    required this.name,
    required this.jobTitle,
    this.evaluationCount = 0,
    this.averageScore,
    this.subordinates = const <ReportingHierarchyNode>[],
  });

  final int employeeId;
  final String employeeRegId;
  final int primeId;
  final String targetType;
  final int targetId;
  final String subRole;
  final String name;
  final String jobTitle;
  final int evaluationCount;
  final double? averageScore;
  final List<ReportingHierarchyNode> subordinates;

  factory ReportingHierarchyNode.fromJson(Map<String, dynamic> json) {
    final subRaw = json['subordinates'] as List<dynamic>? ?? const [];
    return ReportingHierarchyNode(
      employeeId: _readInt(json['employee_id']),
      employeeRegId: (json['employee_reg_id'] as String?) ?? '',
      primeId: _readInt(json['prime_id']),
      targetType: (json['target_type'] as String?) ?? 'staff',
      targetId: _readInt(json['target_id']),
      subRole: (json['sub_role'] as String?) ?? '',
      name: (json['name'] as String?) ?? '',
      jobTitle: (json['job_title'] as String?) ?? '',
      evaluationCount: _readInt(json['evaluation_count']),
      averageScore: _readNullableDouble(json['average_score']),
      subordinates: [
        for (final s in subRaw)
          if (s is Map<String, dynamic>) ReportingHierarchyNode.fromJson(s),
      ],
    );
  }
}

final class SupervisorLinkRecord {
  const SupervisorLinkRecord({
    required this.employeeSupervisorId,
    required this.supervisorEmployeeId,
    required this.supervisorName,
    required this.subordinateEmployeeId,
    required this.subordinateName,
  });

  final int employeeSupervisorId;
  final int supervisorEmployeeId;
  final String supervisorName;
  final int subordinateEmployeeId;
  final String subordinateName;

  factory SupervisorLinkRecord.fromJson(Map<String, dynamic> json) =>
      SupervisorLinkRecord(
        employeeSupervisorId: _readInt(json['employee_supervisor_id']),
        supervisorEmployeeId: _readInt(json['supervisor_employee_id']),
        supervisorName: (json['supervisor_name'] as String?) ?? '',
        subordinateEmployeeId: _readInt(json['subordinate_employee_id']),
        subordinateName: (json['subordinate_name'] as String?) ?? '',
      );
}

final class TargetTypeEvaluationSummary {
  const TargetTypeEvaluationSummary({
    required this.targetType,
    required this.evaluationCount,
    required this.evaluatedTargets,
    this.averageOverallScore,
  });

  final String targetType;
  final int evaluationCount;
  final int evaluatedTargets;
  final double? averageOverallScore;

  factory TargetTypeEvaluationSummary.fromJson(Map<String, dynamic> json) =>
      TargetTypeEvaluationSummary(
        targetType: (json['target_type'] as String?) ?? '',
        evaluationCount: _readInt(json['evaluation_count']),
        evaluatedTargets: _readInt(json['evaluated_targets']),
        averageOverallScore: _readNullableDouble(json['average_overall_score']),
      );
}

final class EvaluationHierarchyBundle {
  const EvaluationHierarchyBundle({
    required this.schoolId,
    required this.reportingTree,
    required this.supervisorLinks,
    required this.summaryByTargetType,
  });

  final int schoolId;
  final List<ReportingHierarchyNode> reportingTree;
  final List<SupervisorLinkRecord> supervisorLinks;
  final Map<String, TargetTypeEvaluationSummary> summaryByTargetType;

  factory EvaluationHierarchyBundle.fromJson(Map<String, dynamic> json) {
    final treeRaw = json['reporting_tree'] as List<dynamic>? ?? const [];
    final linksRaw = json['supervisor_links'] as List<dynamic>? ?? const [];
    final sumRaw =
        json['summary_by_target_type'] as Map<String, dynamic>? ?? const {};
    final summaries = <String, TargetTypeEvaluationSummary>{};
    for (final entry in sumRaw.entries) {
      if (entry.value is Map<String, dynamic>) {
        summaries[entry.key] = TargetTypeEvaluationSummary.fromJson(
          entry.value as Map<String, dynamic>,
        );
      }
    }
    return EvaluationHierarchyBundle(
      schoolId: _readInt(json['school_id']),
      reportingTree: [
        for (final n in treeRaw)
          if (n is Map<String, dynamic>) ReportingHierarchyNode.fromJson(n),
      ],
      supervisorLinks: [
        for (final l in linksRaw)
          if (l is Map<String, dynamic>) SupervisorLinkRecord.fromJson(l),
      ],
      summaryByTargetType: summaries,
    );
  }
}
