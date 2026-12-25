// Stage 2 Phase 2A — Interactive Learning & Smile-Rating Feedback domain models.

int _asInt(Object? value, [int fallback = 0]) {
  if (value is int) return value;
  if (value is num) return value.toInt();
  if (value is String) return int.tryParse(value.trim()) ?? fallback;
  return fallback;
}

int? _asNullableInt(Object? value) {
  if (value == null) return null;
  if (value is int) return value;
  if (value is num) return value.toInt();
  if (value is String) return int.tryParse(value.trim());
  return null;
}

double? _asNullableDouble(Object? value) {
  if (value == null) return null;
  if (value is double) return value;
  if (value is num) return value.toDouble();
  if (value is String) return double.tryParse(value.trim());
  return null;
}

bool _asBool(Object? value, [bool fallback = false]) {
  if (value is bool) return value;
  if (value is num) return value != 0;
  if (value is String) {
    final normalized = value.trim().toLowerCase();
    if (normalized == '1' || normalized == 'true' || normalized == 'yes') {
      return true;
    }
    if (normalized == '0' || normalized == 'false' || normalized == 'no') {
      return false;
    }
  }
  return fallback;
}

Map<String, String> _asOptionsMap(Object? raw) {
  if (raw is Map) {
    return <String, String>{
      for (final entry in raw.entries)
        entry.key.toString().toLowerCase(): (entry.value ?? '').toString(),
    };
  }
  return const <String, String>{};
}

// =============================================================================
// S2.1 TIMED QUIZ GAMEPLAY ENGINE & LEADERBOARD
// =============================================================================

final class QuizDeckSummary {
  const QuizDeckSummary({
    required this.quizId,
    required this.schoolId,
    required this.subjectId,
    required this.subjectTitle,
    required this.chapterId,
    required this.chapterTitle,
    this.schoolDivId,
    required this.title,
    this.description = '',
    this.timeLimitSeconds = 120,
    this.totalPoints = 10,
    this.questionCount = 0,
    this.isPublished = true,
  });

  final int quizId;
  final int schoolId;
  final int subjectId;
  final String subjectTitle;
  final int chapterId;
  final String chapterTitle;
  final int? schoolDivId;
  final String title;
  final String description;
  final int timeLimitSeconds;
  final int totalPoints;
  final int questionCount;
  final bool isPublished;

  factory QuizDeckSummary.fromJson(Map<String, dynamic> json) =>
      QuizDeckSummary(
        quizId: _asInt(json['quiz_id']),
        schoolId: _asInt(json['school_id'], 1),
        subjectId: _asInt(json['subject_id']),
        subjectTitle: (json['subject_title'] as String?) ?? '',
        chapterId: _asInt(json['chapter_id']),
        chapterTitle: (json['chapter_title'] as String?) ?? '',
        schoolDivId: _asNullableInt(json['school_div_id']),
        title: (json['title'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
        timeLimitSeconds: _asInt(json['time_limit_seconds'], 120),
        totalPoints: _asInt(json['total_points'], 10),
        questionCount: _asInt(json['question_count']),
        isPublished: _asBool(json['is_published'], true),
      );
}

final class QuizQuestionModel {
  const QuizQuestionModel({
    required this.questionId,
    this.quizId,
    required this.subjectId,
    this.subjectTitle = '',
    required this.chapterId,
    this.chapterTitle = '',
    required this.question,
    required this.options,
    this.difficulty = 1,
    this.timeLimitSeconds = 30,
    this.points = 10,
    this.usedCount = 0,
    this.correctlyAnsweredCount = 0,
    this.correctChoice,
    this.explanation,
  });

  final int questionId;
  final int? quizId;
  final int subjectId;
  final String subjectTitle;
  final int chapterId;
  final String chapterTitle;
  final String question;
  final Map<String, String> options;
  final int difficulty;
  final int timeLimitSeconds;
  final int points;
  final int usedCount;
  final int correctlyAnsweredCount;
  final String? correctChoice;
  final String? explanation;

  int get quizDatabaseId => questionId;

  factory QuizQuestionModel.fromJson(Map<String, dynamic> json) =>
      QuizQuestionModel(
        questionId: _asInt(
          json['question_id'] ??
              json['quiz_database_id'] ??
              json['quiz_question_id'],
        ),
        quizId: _asNullableInt(json['quiz_id']),
        subjectId: _asInt(json['subject_id']),
        subjectTitle: (json['subject_title'] as String?) ?? '',
        chapterId: _asInt(json['chapter_id']),
        chapterTitle: (json['chapter_title'] as String?) ?? '',
        question: (json['question'] as String?) ?? '',
        options: _asOptionsMap(json['options']),
        difficulty: _asInt(json['difficulty'], 1),
        timeLimitSeconds: _asInt(json['time_limit_seconds'], 30),
        points: _asInt(json['points'], 10),
        usedCount: _asInt(json['used_count']),
        correctlyAnsweredCount: _asInt(json['correctly_answered_count']),
        correctChoice:
            (json['correct_choice'] ?? json['correct_option']) as String?,
        explanation: json['explanation'] as String?,
      );
}

final class QuizQuestionDraft {
  const QuizQuestionDraft({
    required this.question,
    required this.options,
    required this.correctChoice,
    this.points = 10,
    this.timeLimitSeconds = 30,
    this.difficulty = 1,
    this.explanation,
  });

  final String question;
  final Map<String, String> options;
  final String correctChoice;
  final int points;
  final int timeLimitSeconds;
  final int difficulty;
  final String? explanation;

  Map<String, dynamic> toJson() => <String, dynamic>{
    'question': question.trim(),
    'options': <String, String>{
      'a': (options['a'] ?? '').trim(),
      'b': (options['b'] ?? '').trim(),
      'c': (options['c'] ?? '').trim(),
      'd': (options['d'] ?? '').trim(),
    },
    'correct_choice': correctChoice.trim().toLowerCase(),
    'points': points,
    'time_limit_seconds': timeLimitSeconds,
    'difficulty': difficulty,
    if (explanation != null && explanation!.trim().isNotEmpty)
      'explanation': explanation!.trim(),
  };
}

final class QuizRecentAttempt {
  const QuizRecentAttempt({
    required this.attemptId,
    required this.scorePoints,
    required this.maxPoints,
    required this.correctCount,
    required this.totalQuestions,
    required this.percentage,
    required this.durationSeconds,
    this.createdAt,
  });

  final int attemptId;
  final int scorePoints;
  final int maxPoints;
  final int correctCount;
  final int totalQuestions;
  final int percentage;
  final int durationSeconds;
  final String? createdAt;

  factory QuizRecentAttempt.fromJson(Map<String, dynamic> json) =>
      QuizRecentAttempt(
        attemptId: _asInt(json['attempt_id']),
        scorePoints: _asInt(json['score_points']),
        maxPoints: _asInt(json['max_points'], 10),
        correctCount: _asInt(json['correct_count']),
        totalQuestions: _asInt(json['total_questions'], 1),
        percentage: _asInt(json['percentage']),
        durationSeconds: _asInt(json['duration_seconds']),
        createdAt: json['created_at'] as String?,
      );
}

final class QuizDeckDetail {
  const QuizDeckDetail({
    required this.summary,
    required this.questions,
    this.recentAttempts = const <QuizRecentAttempt>[],
  });

  final QuizDeckSummary summary;
  final List<QuizQuestionModel> questions;
  final List<QuizRecentAttempt> recentAttempts;

  int get quizId => summary.quizId;
  String get title => summary.title;
  String get description => summary.description;
  int get timeLimitSeconds => summary.timeLimitSeconds;
  int get totalPoints => summary.totalPoints;

  factory QuizDeckDetail.fromJson(Map<String, dynamic> json) {
    final inner =
        json['quiz'] is Map<String, dynamic>
            ? json['quiz'] as Map<String, dynamic>
            : json;
    final rawQuestions =
        inner['questions'] as List<dynamic>? ?? const <dynamic>[];
    final rawAttempts =
        inner['recent_attempts'] as List<dynamic>? ?? const <dynamic>[];
    final questions = <QuizQuestionModel>[
      for (final q in rawQuestions)
        if (q is Map<String, dynamic>) QuizQuestionModel.fromJson(q),
    ];
    return QuizDeckDetail(
      summary: QuizDeckSummary.fromJson(<String, dynamic>{
        ...inner,
        'question_count': inner['question_count'] ?? questions.length,
      }),
      questions: questions,
      recentAttempts: <QuizRecentAttempt>[
        for (final a in rawAttempts)
          if (a is Map<String, dynamic>) QuizRecentAttempt.fromJson(a),
      ],
    );
  }
}

final class QuizLeaderboardRow {
  const QuizLeaderboardRow({
    required this.rank,
    required this.studentId,
    this.primeId,
    required this.studentName,
    this.schoolDivId,
    this.divName = '',
    required this.points,
  });

  final int rank;
  final int studentId;
  final int? primeId;
  final String studentName;
  final int? schoolDivId;
  final String divName;
  final int points;

  factory QuizLeaderboardRow.fromJson(Map<String, dynamic> json) =>
      QuizLeaderboardRow(
        rank: _asInt(json['rank'], 1),
        studentId: _asInt(json['student_id']),
        primeId: _asNullableInt(json['prime_id']),
        studentName: (json['student_name'] as String?) ?? '',
        schoolDivId: _asNullableInt(json['school_div_id']),
        divName: (json['div_name'] as String?) ?? '',
        points: _asInt(json['points']),
      );
}

final class QuizListBundle {
  const QuizListBundle({
    required this.schoolId,
    required this.quizzes,
    required this.questions,
    required this.leaderboard,
  });

  final int schoolId;
  final List<QuizDeckSummary> quizzes;
  final List<QuizQuestionModel> questions;
  final List<QuizLeaderboardRow> leaderboard;

  factory QuizListBundle.fromJson(Map<String, dynamic> json) {
    final rawQuizzes = json['quizzes'] as List<dynamic>? ?? const <dynamic>[];
    final rawQuestions =
        json['questions'] as List<dynamic>? ?? const <dynamic>[];
    final rawLb = json['leaderboard'] as List<dynamic>? ?? const <dynamic>[];
    return QuizListBundle(
      schoolId: _asInt(json['school_id'], 1),
      quizzes: <QuizDeckSummary>[
        for (final item in rawQuizzes)
          if (item is Map<String, dynamic>) QuizDeckSummary.fromJson(item),
      ],
      questions: <QuizQuestionModel>[
        for (final item in rawQuestions)
          if (item is Map<String, dynamic>) QuizQuestionModel.fromJson(item),
      ],
      leaderboard: <QuizLeaderboardRow>[
        for (final item in rawLb)
          if (item is Map<String, dynamic>) QuizLeaderboardRow.fromJson(item),
      ],
    );
  }
}

final class QuizAnswerSubmission {
  const QuizAnswerSubmission({
    required this.questionId,
    required this.selectedChoice,
  });

  final int questionId;
  final String selectedChoice;

  Map<String, dynamic> toJson() => <String, dynamic>{
    'question_id': questionId,
    'selected_choice': selectedChoice.trim().toLowerCase(),
  };
}

final class QuizQuestionBreakdown {
  const QuizQuestionBreakdown({
    required this.questionId,
    required this.question,
    this.selectedChoice,
    required this.correctChoice,
    required this.isCorrect,
    required this.pointsAwarded,
    required this.maxPoints,
    this.explanation,
  });

  final int questionId;
  final String question;
  final String? selectedChoice;
  final String correctChoice;
  final bool isCorrect;
  final int pointsAwarded;
  final int maxPoints;
  final String? explanation;

  factory QuizQuestionBreakdown.fromJson(Map<String, dynamic> json) =>
      QuizQuestionBreakdown(
        questionId: _asInt(json['question_id'] ?? json['quiz_database_id']),
        question: (json['question'] as String?) ?? '',
        selectedChoice:
            (json['selected_choice'] ?? json['selected_option']) as String?,
        correctChoice:
            ((json['correct_choice'] ?? json['correct_option']) as String?) ??
            'a',
        isCorrect: _asBool(json['is_correct']),
        pointsAwarded: _asInt(json['points_awarded']),
        maxPoints: _asInt(json['max_points'], 10),
        explanation: json['explanation'] as String?,
      );
}

final class QuizAttemptOutcome {
  const QuizAttemptOutcome({
    this.attemptId,
    this.quizId,
    this.quizDatabaseId,
    required this.scorePoints,
    required this.maxPoints,
    required this.correctCount,
    required this.totalQuestions,
    required this.percentage,
    this.durationSeconds = 0,
    this.leaderboardPoints,
    required this.breakdown,
  });

  final int? attemptId;
  final int? quizId;
  final int? quizDatabaseId;
  final int scorePoints;
  final int maxPoints;
  final int correctCount;
  final int totalQuestions;
  final int percentage;
  final int durationSeconds;
  final int? leaderboardPoints;
  final List<QuizQuestionBreakdown> breakdown;

  factory QuizAttemptOutcome.fromJson(Map<String, dynamic> json) {
    final rawBreakdown =
        json['breakdown'] as List<dynamic>? ?? const <dynamic>[];
    final breakdown = <QuizQuestionBreakdown>[
      for (final b in rawBreakdown)
        if (b is Map<String, dynamic>) QuizQuestionBreakdown.fromJson(b),
    ];
    final singleScore = _asInt(json['score_points'] ?? json['points_awarded']);
    final singleMax = _asInt(
      json['max_points'],
      breakdown.isNotEmpty ? breakdown.first.maxPoints : 10,
    );
    final isSingleCorrect = _asBool(json['is_correct']);
    final resolvedCorrectCount =
        json.containsKey('correct_count')
            ? _asInt(json['correct_count'])
            : (isSingleCorrect ? 1 : 0);
    final resolvedTotal =
        json.containsKey('total_questions')
            ? _asInt(json['total_questions'], 1)
            : (breakdown.isNotEmpty ? breakdown.length : 1);
    final resolvedPct =
        json.containsKey('percentage')
            ? _asInt(json['percentage'])
            : (singleMax > 0 ? ((singleScore / singleMax) * 100).round() : 0);

    return QuizAttemptOutcome(
      attemptId: _asNullableInt(json['attempt_id']),
      quizId: _asNullableInt(json['quiz_id']),
      quizDatabaseId: _asNullableInt(json['quiz_database_id']),
      scorePoints: singleScore,
      maxPoints: singleMax,
      correctCount: resolvedCorrectCount,
      totalQuestions: resolvedTotal,
      percentage: resolvedPct,
      durationSeconds: _asInt(json['duration_seconds']),
      leaderboardPoints: _asNullableInt(json['leaderboard_points']),
      breakdown:
          breakdown.isNotEmpty
              ? breakdown
              : <QuizQuestionBreakdown>[
                if (json.containsKey('correct_option') ||
                    json.containsKey('correct_choice'))
                  QuizQuestionBreakdown.fromJson(json),
              ],
    );
  }
}

// =============================================================================
// S2.2 VIDEO LECTURES + TIMESTAMPED POP-QUIZZES
// =============================================================================

final class VideoPopQuizCheckpoint {
  const VideoPopQuizCheckpoint({
    required this.popQuizId,
    required this.checkpointSeconds,
    required this.question,
    required this.options,
    this.points = 10,
    this.answered = false,
    this.selectedOption,
    this.isCorrect,
    this.pointsAwarded = 0,
    this.correctOption,
    this.explanation,
  });

  final int popQuizId;
  final int checkpointSeconds;
  final String question;
  final Map<String, String> options;
  final int points;
  final bool answered;
  final String? selectedOption;
  final bool? isCorrect;
  final int pointsAwarded;
  final String? correctOption;
  final String? explanation;

  VideoPopQuizCheckpoint copyWith({
    bool? answered,
    String? selectedOption,
    bool? isCorrect,
    int? pointsAwarded,
    String? correctOption,
    String? explanation,
  }) => VideoPopQuizCheckpoint(
    popQuizId: popQuizId,
    checkpointSeconds: checkpointSeconds,
    question: question,
    options: options,
    points: points,
    answered: answered ?? this.answered,
    selectedOption: selectedOption ?? this.selectedOption,
    isCorrect: isCorrect ?? this.isCorrect,
    pointsAwarded: pointsAwarded ?? this.pointsAwarded,
    correctOption: correctOption ?? this.correctOption,
    explanation: explanation ?? this.explanation,
  );

  factory VideoPopQuizCheckpoint.fromJson(Map<String, dynamic> json) =>
      VideoPopQuizCheckpoint(
        popQuizId: _asInt(json['pop_quiz_id']),
        checkpointSeconds: _asInt(json['checkpoint_seconds']),
        question: (json['question'] as String?) ?? '',
        options: _asOptionsMap(json['options']),
        points: _asInt(json['points'], 10),
        answered: _asBool(json['answered']),
        selectedOption: json['selected_option'] as String?,
        isCorrect:
            json['is_correct'] == null ? null : _asBool(json['is_correct']),
        pointsAwarded: _asInt(json['points_awarded']),
        correctOption: json['correct_option'] as String?,
        explanation: json['explanation'] as String?,
      );
}

final class VideoPopQuizDraft {
  const VideoPopQuizDraft({
    required this.checkpointSeconds,
    required this.question,
    required this.options,
    required this.correctOption,
    this.points = 10,
    this.explanation,
  });

  final int checkpointSeconds;
  final String question;
  final Map<String, String> options;
  final String correctOption;
  final int points;
  final String? explanation;

  Map<String, dynamic> toJson() => <String, dynamic>{
    'checkpoint_seconds': checkpointSeconds,
    'question': question.trim(),
    'options': <String, String>{
      'a': (options['a'] ?? '').trim(),
      'b': (options['b'] ?? '').trim(),
      'c': (options['c'] ?? '').trim(),
      'd': (options['d'] ?? '').trim(),
    },
    'correct_option': correctOption.trim().toLowerCase(),
    'points': points,
    if (explanation != null && explanation!.trim().isNotEmpty)
      'explanation': explanation!.trim(),
  };
}

final class VideoLectureModel {
  const VideoLectureModel({
    required this.videoLectureId,
    required this.schoolId,
    required this.subjectId,
    this.subjectTitle = '',
    required this.chapterId,
    this.chapterTitle = '',
    this.schoolDivId,
    this.teacherId = 0,
    this.teacherName = '',
    required this.title,
    this.description = '',
    this.sourceType = 'youtube',
    this.youtubeVideoId,
    this.documentId,
    this.videoUrl,
    this.durationSeconds = 300,
    this.isPublished = true,
    this.checkpoints = const <VideoPopQuizCheckpoint>[],
    this.createdAt,
  });

  final int videoLectureId;
  final int schoolId;
  final int subjectId;
  final String subjectTitle;
  final int chapterId;
  final String chapterTitle;
  final int? schoolDivId;
  final int teacherId;
  final String teacherName;
  final String title;
  final String description;
  final String sourceType;
  final String? youtubeVideoId;
  final int? documentId;
  final String? videoUrl;
  final int durationSeconds;
  final bool isPublished;
  final List<VideoPopQuizCheckpoint> checkpoints;
  final String? createdAt;

  String? get externalLaunchUrl {
    if (videoUrl != null && videoUrl!.trim().isNotEmpty) {
      return videoUrl!.trim();
    }
    if (youtubeVideoId != null && youtubeVideoId!.trim().isNotEmpty) {
      return 'https://www.youtube.com/watch?v=${youtubeVideoId!.trim()}';
    }
    return null;
  }

  VideoLectureModel copyWith({
    String? title,
    String? description,
    int? durationSeconds,
    String? youtubeVideoId,
    int? documentId,
    String? videoUrl,
    bool? isPublished,
    List<VideoPopQuizCheckpoint>? checkpoints,
  }) => VideoLectureModel(
    videoLectureId: videoLectureId,
    schoolId: schoolId,
    subjectId: subjectId,
    subjectTitle: subjectTitle,
    chapterId: chapterId,
    chapterTitle: chapterTitle,
    schoolDivId: schoolDivId,
    teacherId: teacherId,
    teacherName: teacherName,
    title: title ?? this.title,
    description: description ?? this.description,
    sourceType: sourceType,
    youtubeVideoId: youtubeVideoId ?? this.youtubeVideoId,
    documentId: documentId ?? this.documentId,
    videoUrl: videoUrl ?? this.videoUrl,
    durationSeconds: durationSeconds ?? this.durationSeconds,
    isPublished: isPublished ?? this.isPublished,
    checkpoints: checkpoints ?? this.checkpoints,
    createdAt: createdAt,
  );

  factory VideoLectureModel.fromJson(Map<String, dynamic> json) {
    final inner =
        json['video_lecture'] is Map<String, dynamic>
            ? json['video_lecture'] as Map<String, dynamic>
            : json;
    final rawCps =
        (inner['checkpoints'] ?? inner['pop_quizzes']) as List<dynamic>? ??
        const <dynamic>[];
    final checkpoints = <VideoPopQuizCheckpoint>[
      for (final cp in rawCps)
        if (cp is Map<String, dynamic>) VideoPopQuizCheckpoint.fromJson(cp),
    ]..sort((a, b) => a.checkpointSeconds.compareTo(b.checkpointSeconds));

    return VideoLectureModel(
      videoLectureId: _asInt(inner['video_lecture_id']),
      schoolId: _asInt(inner['school_id'], 1),
      subjectId: _asInt(inner['subject_id']),
      subjectTitle: (inner['subject_title'] as String?) ?? '',
      chapterId: _asInt(inner['chapter_id']),
      chapterTitle: (inner['chapter_title'] as String?) ?? '',
      schoolDivId: _asNullableInt(inner['school_div_id']),
      teacherId: _asInt(inner['teacher_id']),
      teacherName: (inner['teacher_name'] as String?) ?? '',
      title: (inner['title'] as String?) ?? '',
      description: (inner['description'] as String?) ?? '',
      sourceType: (inner['source_type'] as String?) ?? 'youtube',
      youtubeVideoId: inner['youtube_video_id'] as String?,
      documentId: _asNullableInt(inner['document_id']),
      videoUrl: inner['video_url'] as String?,
      durationSeconds: _asInt(inner['duration_seconds'], 300),
      isPublished: _asBool(inner['is_published'], true),
      checkpoints: checkpoints,
      createdAt: inner['created_at'] as String?,
    );
  }
}

final class PopQuizAttemptOutcome {
  const PopQuizAttemptOutcome({
    required this.videoLectureId,
    required this.popQuizId,
    required this.checkpointSeconds,
    required this.selectedOption,
    required this.correctOption,
    required this.isCorrect,
    required this.pointsAwarded,
    this.explanation,
    required this.lecturePointsEarned,
  });

  final int videoLectureId;
  final int popQuizId;
  final int checkpointSeconds;
  final String selectedOption;
  final String correctOption;
  final bool isCorrect;
  final int pointsAwarded;
  final String? explanation;
  final int lecturePointsEarned;

  factory PopQuizAttemptOutcome.fromJson(Map<String, dynamic> json) =>
      PopQuizAttemptOutcome(
        videoLectureId: _asInt(json['video_lecture_id']),
        popQuizId: _asInt(json['pop_quiz_id']),
        checkpointSeconds: _asInt(json['checkpoint_seconds']),
        selectedOption: (json['selected_option'] as String?) ?? '',
        correctOption: (json['correct_option'] as String?) ?? 'a',
        isCorrect: _asBool(json['is_correct']),
        pointsAwarded: _asInt(json['points_awarded']),
        explanation: json['explanation'] as String?,
        lecturePointsEarned: _asInt(json['lecture_points_earned']),
      );
}

final class VideoLeaderboardRow {
  const VideoLeaderboardRow({
    required this.rank,
    required this.primeId,
    this.studentId,
    required this.studentName,
    required this.points,
    this.checkpointsAnswered = 0,
    this.correctCount = 0,
  });

  final int rank;
  final int primeId;
  final int? studentId;
  final String studentName;
  final int points;
  final int checkpointsAnswered;
  final int correctCount;

  factory VideoLeaderboardRow.fromJson(Map<String, dynamic> json) =>
      VideoLeaderboardRow(
        rank: _asInt(json['rank'], 1),
        primeId: _asInt(json['prime_id']),
        studentId: _asNullableInt(json['student_id']),
        studentName: (json['student_name'] as String?) ?? '',
        points: _asInt(json['points']),
        checkpointsAnswered: _asInt(json['checkpoints_answered']),
        correctCount: _asInt(json['correct_count']),
      );
}

// =============================================================================
// S2.3 3D FLIP-CARD FLASHCARDS & FAVORITES
// =============================================================================

final class FlashcardDeckCard {
  const FlashcardDeckCard({
    required this.reviewId,
    required this.subjectId,
    this.subjectTitle = '',
    required this.chapterId,
    this.chapterTitle = '',
    required this.frontText,
    required this.backText,
    this.hint,
    this.favCount = 0,
    this.isFavorite = false,
  });

  final int reviewId;
  final int subjectId;
  final String subjectTitle;
  final int chapterId;
  final String chapterTitle;
  final String frontText;
  final String backText;
  final String? hint;
  final int favCount;
  final bool isFavorite;

  FlashcardDeckCard copyWith({int? favCount, bool? isFavorite}) =>
      FlashcardDeckCard(
        reviewId: reviewId,
        subjectId: subjectId,
        subjectTitle: subjectTitle,
        chapterId: chapterId,
        chapterTitle: chapterTitle,
        frontText: frontText,
        backText: backText,
        hint: hint,
        favCount: favCount ?? this.favCount,
        isFavorite: isFavorite ?? this.isFavorite,
      );

  factory FlashcardDeckCard.fromJson(Map<String, dynamic> json) {
    final inner =
        json['flashcard'] is Map<String, dynamic>
            ? json['flashcard'] as Map<String, dynamic>
            : json;
    return FlashcardDeckCard(
      reviewId: _asInt(inner['review_id']),
      subjectId: _asInt(inner['subject_id']),
      subjectTitle: (inner['subject_title'] as String?) ?? '',
      chapterId: _asInt(inner['chapter_id']),
      chapterTitle: (inner['chapter_title'] as String?) ?? '',
      frontText:
          ((inner['front_text'] ?? inner['question_text']) as String?) ?? '',
      backText: ((inner['back_text'] ?? inner['answer_text']) as String?) ?? '',
      hint: inner['hint'] as String?,
      favCount: _asInt(inner['fav_count']),
      isFavorite: _asBool(inner['is_favorite']),
    );
  }
}

final class FlashcardFavoriteResult {
  const FlashcardFavoriteResult({
    required this.reviewId,
    required this.isFavorite,
    required this.favCount,
  });

  final int reviewId;
  final bool isFavorite;
  final int favCount;

  factory FlashcardFavoriteResult.fromJson(Map<String, dynamic> json) =>
      FlashcardFavoriteResult(
        reviewId: _asInt(json['review_id']),
        isFavorite: _asBool(json['is_favorite']),
        favCount: _asInt(json['fav_count']),
      );
}

// =============================================================================
// S2.4 PLAYABLE TURN-BASED CONVERSATION GAMES
// =============================================================================

final class ConversationGamePlayer {
  const ConversationGamePlayer({
    required this.conversationPlayerId,
    required this.primeId,
    this.role = '',
    required this.fullName,
    this.points = 0,
    this.isCreator = false,
  });

  final int conversationPlayerId;
  final int primeId;
  final String role;
  final String fullName;
  final int points;
  final bool isCreator;

  ConversationGamePlayer copyWith({int? points}) => ConversationGamePlayer(
    conversationPlayerId: conversationPlayerId,
    primeId: primeId,
    role: role,
    fullName: fullName,
    points: points ?? this.points,
    isCreator: isCreator,
  );

  factory ConversationGamePlayer.fromJson(Map<String, dynamic> json) =>
      ConversationGamePlayer(
        conversationPlayerId: _asInt(json['conversation_player_id']),
        primeId: _asInt(json['prime_id']),
        role: (json['role'] as String?) ?? '',
        fullName: (json['full_name'] as String?) ?? '',
        points: _asInt(json['points']),
        isCreator: _asBool(json['is_creator']),
      );
}

final class ConversationPromptItem {
  const ConversationPromptItem({
    required this.conversationQuestionId,
    this.schoolId,
    this.subjectId,
    this.chapterId,
    required this.type,
    required this.word,
    this.hint,
    this.usedCount = 0,
  });

  final int conversationQuestionId;
  final int? schoolId;
  final int? subjectId;
  final int? chapterId;
  final String type;
  final String word;
  final String? hint;
  final int usedCount;

  factory ConversationPromptItem.fromJson(Map<String, dynamic> json) {
    final inner =
        json['question'] is Map<String, dynamic>
            ? json['question'] as Map<String, dynamic>
            : json;
    return ConversationPromptItem(
      conversationQuestionId: _asInt(inner['conversation_question_id']),
      schoolId: _asNullableInt(inner['school_id']),
      subjectId: _asNullableInt(inner['subject_id']),
      chapterId: _asNullableInt(inner['chapter_id']),
      type: (inner['type'] as String?) ?? 'Vocabulary',
      word: (inner['word'] as String?) ?? '',
      hint: inner['hint'] as String?,
      usedCount: _asInt(inner['used_count']),
    );
  }
}

final class ConversationActiveTurn {
  const ConversationActiveTurn({
    required this.conversationWordId,
    required this.conversationQuestionId,
    required this.type,
    required this.word,
    this.hint,
    required this.activePlayerId,
    required this.activePrimeId,
    required this.activePlayerName,
    this.opponentPlayerId = 0,
  });

  final int conversationWordId;
  final int conversationQuestionId;
  final String type;
  final String word;
  final String? hint;
  final int activePlayerId;
  final int activePrimeId;
  final String activePlayerName;
  final int opponentPlayerId;

  factory ConversationActiveTurn.fromJson(Map<String, dynamic> json) =>
      ConversationActiveTurn(
        conversationWordId: _asInt(json['conversation_word_id']),
        conversationQuestionId: _asInt(json['conversation_question_id']),
        type: (json['type'] as String?) ?? 'Vocabulary',
        word: (json['word'] as String?) ?? '',
        hint: json['hint'] as String?,
        activePlayerId: _asInt(json['active_player_id']),
        activePrimeId: _asInt(json['active_prime_id']),
        activePlayerName: (json['active_player_name'] as String?) ?? '',
        opponentPlayerId: _asInt(json['opponent_player_id']),
      );
}

final class ConversationTurnHistoryEntry {
  const ConversationTurnHistoryEntry({
    required this.conversationWordId,
    required this.conversationQuestionId,
    required this.type,
    required this.word,
    this.hint,
    required this.playerId,
    required this.playerPrimeId,
    required this.playerName,
    required this.responseText,
    required this.pointsAwarded,
    this.playedAt,
  });

  final int conversationWordId;
  final int conversationQuestionId;
  final String type;
  final String word;
  final String? hint;
  final int playerId;
  final int playerPrimeId;
  final String playerName;
  final String responseText;
  final int pointsAwarded;
  final String? playedAt;

  bool get earnedWordMatchBonus =>
      word.trim().isNotEmpty &&
      responseText.toLowerCase().contains(word.trim().toLowerCase());

  factory ConversationTurnHistoryEntry.fromJson(Map<String, dynamic> json) =>
      ConversationTurnHistoryEntry(
        conversationWordId: _asInt(json['conversation_word_id']),
        conversationQuestionId: _asInt(json['conversation_question_id']),
        type: (json['type'] as String?) ?? 'Vocabulary',
        word: (json['word'] as String?) ?? '',
        hint: json['hint'] as String?,
        playerId: _asInt(json['player_id']),
        playerPrimeId: _asInt(json['player_prime_id']),
        playerName: (json['player_name'] as String?) ?? '',
        responseText: (json['response_text'] as String?) ?? '',
        pointsAwarded: _asInt(json['points_awarded']),
        playedAt: json['played_at'] as String?,
      );
}

final class ConversationGameSummary {
  const ConversationGameSummary({
    required this.conversationGameId,
    required this.schoolId,
    required this.title,
    this.isClosed = false,
    this.createdAt,
    this.players = const <ConversationGamePlayer>[],
  });

  final int conversationGameId;
  final int schoolId;
  final String title;
  final bool isClosed;
  final String? createdAt;
  final List<ConversationGamePlayer> players;

  factory ConversationGameSummary.fromJson(Map<String, dynamic> json) {
    final inner =
        json['game'] is Map<String, dynamic>
            ? json['game'] as Map<String, dynamic>
            : json;
    final rawPlayers = inner['players'] as List<dynamic>? ?? const <dynamic>[];
    return ConversationGameSummary(
      conversationGameId: _asInt(inner['conversation_game_id']),
      schoolId: _asInt(inner['school_id'], 1),
      title: (inner['title'] as String?) ?? '',
      isClosed: _asBool(inner['is_closed']),
      createdAt: inner['created_at'] as String?,
      players: <ConversationGamePlayer>[
        for (final p in rawPlayers)
          if (p is Map<String, dynamic>) ConversationGamePlayer.fromJson(p),
      ],
    );
  }
}

final class ConversationGameDetail {
  const ConversationGameDetail({
    required this.conversationGameId,
    required this.schoolId,
    required this.title,
    this.isClosed = false,
    this.createdAt,
    this.players = const <ConversationGamePlayer>[],
    this.activeTurn,
    this.turnHistory = const <ConversationTurnHistoryEntry>[],
  });

  final int conversationGameId;
  final int schoolId;
  final String title;
  final bool isClosed;
  final String? createdAt;
  final List<ConversationGamePlayer> players;
  final ConversationActiveTurn? activeTurn;
  final List<ConversationTurnHistoryEntry> turnHistory;

  factory ConversationGameDetail.fromJson(Map<String, dynamic> json) {
    final inner =
        json['game'] is Map<String, dynamic>
            ? json['game'] as Map<String, dynamic>
            : json;
    final rawPlayers = inner['players'] as List<dynamic>? ?? const <dynamic>[];
    final rawHistory =
        inner['turn_history'] as List<dynamic>? ?? const <dynamic>[];
    final rawActive = inner['active_turn'];
    return ConversationGameDetail(
      conversationGameId: _asInt(inner['conversation_game_id']),
      schoolId: _asInt(inner['school_id'], 1),
      title: (inner['title'] as String?) ?? '',
      isClosed: _asBool(inner['is_closed']),
      createdAt: inner['created_at'] as String?,
      players: <ConversationGamePlayer>[
        for (final p in rawPlayers)
          if (p is Map<String, dynamic>) ConversationGamePlayer.fromJson(p),
      ],
      activeTurn:
          rawActive is Map<String, dynamic>
              ? ConversationActiveTurn.fromJson(rawActive)
              : null,
      turnHistory: <ConversationTurnHistoryEntry>[
        for (final h in rawHistory)
          if (h is Map<String, dynamic>)
            ConversationTurnHistoryEntry.fromJson(h),
      ],
    );
  }
}

final class ConversationGamesBundle {
  const ConversationGamesBundle({
    required this.schoolId,
    required this.games,
    required this.wordBank,
  });

  final int schoolId;
  final List<ConversationGameSummary> games;
  final List<ConversationPromptItem> wordBank;

  factory ConversationGamesBundle.fromJson(Map<String, dynamic> json) {
    final rawGames = json['games'] as List<dynamic>? ?? const <dynamic>[];
    final rawWords = json['word_bank'] as List<dynamic>? ?? const <dynamic>[];
    return ConversationGamesBundle(
      schoolId: _asInt(json['school_id'], 1),
      games: <ConversationGameSummary>[
        for (final g in rawGames)
          if (g is Map<String, dynamic>) ConversationGameSummary.fromJson(g),
      ],
      wordBank: <ConversationPromptItem>[
        for (final w in rawWords)
          if (w is Map<String, dynamic>) ConversationPromptItem.fromJson(w),
      ],
    );
  }
}

final class ConversationTurnOutcome {
  const ConversationTurnOutcome({
    required this.conversationWordId,
    required this.word,
    required this.responseText,
    required this.usedTargetWord,
    required this.pointsAwarded,
    required this.game,
  });

  final int conversationWordId;
  final String word;
  final String responseText;
  final bool usedTargetWord;
  final int pointsAwarded;
  final ConversationGameDetail game;

  factory ConversationTurnOutcome.fromJson(Map<String, dynamic> json) {
    final tr =
        json['turn_result'] as Map<String, dynamic>? ??
        const <String, dynamic>{};
    return ConversationTurnOutcome(
      conversationWordId: _asInt(tr['conversation_word_id']),
      word: (tr['word'] as String?) ?? '',
      responseText: (tr['response_text'] as String?) ?? '',
      usedTargetWord: _asBool(tr['used_target_word']),
      pointsAwarded: _asInt(tr['points_awarded']),
      game: ConversationGameDetail.fromJson(json),
    );
  }
}

final class ConversationLeaderboardRow {
  const ConversationLeaderboardRow({
    required this.rank,
    required this.primeId,
    required this.fullName,
    this.role = '',
    required this.totalPoints,
    this.gamesPlayed = 0,
  });

  final int rank;
  final int primeId;
  final String fullName;
  final String role;
  final int totalPoints;
  final int gamesPlayed;

  factory ConversationLeaderboardRow.fromJson(Map<String, dynamic> json) =>
      ConversationLeaderboardRow(
        rank: _asInt(json['rank'], 1),
        primeId: _asInt(json['prime_id']),
        fullName: (json['full_name'] as String?) ?? '',
        role: (json['role'] as String?) ?? '',
        totalPoints: _asInt(json['total_points']),
        gamesPlayed: _asInt(json['games_played']),
      );
}

// =============================================================================
// S2.5 4-TAB DIGITAL LIBRARY & CONTENT CMS
// =============================================================================

final class LibraryContentItem {
  const LibraryContentItem({
    required this.itemId,
    required this.type,
    this.subjectId = 1,
    this.subjectTitle = '',
    required this.title,
    this.description = '',
    this.author = '',
    this.url,
    this.documentId,
    this.meta,
    this.kidFriendly = true,
    this.isPublic = true,
  });

  final int itemId;
  final String type;
  final int subjectId;
  final String subjectTitle;
  final String title;
  final String description;
  final String author;
  final String? url;
  final int? documentId;
  final String? meta;
  final bool kidFriendly;
  final bool isPublic;

  LibraryContentItem copyWith({
    String? title,
    String? description,
    String? author,
    String? url,
    bool? kidFriendly,
  }) => LibraryContentItem(
    itemId: itemId,
    type: type,
    subjectId: subjectId,
    subjectTitle: subjectTitle,
    title: title ?? this.title,
    description: description ?? this.description,
    author: author ?? this.author,
    url: url ?? this.url,
    documentId: documentId,
    meta: meta,
    kidFriendly: kidFriendly ?? this.kidFriendly,
    isPublic: isPublic,
  );

  factory LibraryContentItem.fromJson(Map<String, dynamic> json) {
    final inner =
        json['item'] is Map<String, dynamic>
            ? json['item'] as Map<String, dynamic>
            : json;
    return LibraryContentItem(
      itemId: _asInt(inner['item_id']),
      type: (inner['type'] as String?) ?? 'book',
      subjectId: _asInt(inner['subject_id'], 1),
      subjectTitle: (inner['subject_title'] as String?) ?? '',
      title: (inner['title'] as String?) ?? '',
      description: (inner['description'] as String?) ?? '',
      author: (inner['author'] as String?) ?? '',
      url: inner['url'] as String?,
      documentId: _asNullableInt(inner['document_id']),
      meta: inner['meta'] as String?,
      kidFriendly: _asBool(inner['kid_friendly'], true),
      isPublic: _asBool(inner['is_public'], true),
    );
  }
}

// =============================================================================
// S2.6 LIVE CLASSROOMS (`LiveKit` + EXTERNAL) & MULTI-PAGE LESSON PLANNER
// =============================================================================

final class LiveClassroomSession {
  const LiveClassroomSession({
    required this.sessionId,
    required this.schoolId,
    required this.schoolDivId,
    this.divName = '',
    required this.subjectId,
    this.subjectTitle = '',
    this.chapterId,
    this.chapterTitle,
    this.sessionDate,
    this.sessionNumber = 1,
    required this.title,
    this.description = '',
    this.meetingProvider = 'livekit',
    this.externalMeetingUrl,
    this.livekitRoomName,
    this.isLive = false,
    this.chatActive = false,
    this.isClosed = false,
    this.messageCount = 0,
  });

  final int sessionId;
  final int schoolId;
  final int schoolDivId;
  final String divName;
  final int subjectId;
  final String subjectTitle;
  final int? chapterId;
  final String? chapterTitle;
  final String? sessionDate;
  final int sessionNumber;
  final String title;
  final String description;
  final String meetingProvider;
  final String? externalMeetingUrl;
  final String? livekitRoomName;
  final bool isLive;
  final bool chatActive;
  final bool isClosed;
  final int messageCount;

  String get providerLabel => switch (meetingProvider) {
    'livekit' => 'Built-in Classroom',
    'external_meet' => 'Google Meet',
    'external_zoom' => 'Zoom',
    'external_jitsi' => 'Jitsi Meet',
    _ => meetingProvider,
  };

  LiveClassroomSession copyWith({
    String? title,
    String? description,
    String? meetingProvider,
    String? externalMeetingUrl,
    String? livekitRoomName,
    bool? isLive,
    bool? chatActive,
    bool? isClosed,
    int? messageCount,
  }) => LiveClassroomSession(
    sessionId: sessionId,
    schoolId: schoolId,
    schoolDivId: schoolDivId,
    divName: divName,
    subjectId: subjectId,
    subjectTitle: subjectTitle,
    chapterId: chapterId,
    chapterTitle: chapterTitle,
    sessionDate: sessionDate,
    sessionNumber: sessionNumber,
    title: title ?? this.title,
    description: description ?? this.description,
    meetingProvider: meetingProvider ?? this.meetingProvider,
    externalMeetingUrl: externalMeetingUrl ?? this.externalMeetingUrl,
    livekitRoomName: livekitRoomName ?? this.livekitRoomName,
    isLive: isLive ?? this.isLive,
    chatActive: chatActive ?? this.chatActive,
    isClosed: isClosed ?? this.isClosed,
    messageCount: messageCount ?? this.messageCount,
  );

  factory LiveClassroomSession.fromJson(Map<String, dynamic> json) {
    final inner =
        json['session'] is Map<String, dynamic>
            ? json['session'] as Map<String, dynamic>
            : json;
    return LiveClassroomSession(
      sessionId: _asInt(inner['session_id']),
      schoolId: _asInt(inner['school_id'], 1),
      schoolDivId: _asInt(inner['school_div_id'], 1),
      divName: (inner['div_name'] as String?) ?? '',
      subjectId: _asInt(inner['subject_id'], 1),
      subjectTitle: (inner['subject_title'] as String?) ?? '',
      chapterId: _asNullableInt(inner['chapter_id']),
      chapterTitle: inner['chapter_title'] as String?,
      sessionDate: inner['session_date'] as String?,
      sessionNumber: _asInt(inner['session_number'], 1),
      title: (inner['title'] as String?) ?? '',
      description: (inner['description'] as String?) ?? '',
      meetingProvider: (inner['meeting_provider'] as String?) ?? 'livekit',
      externalMeetingUrl: inner['external_meeting_url'] as String?,
      livekitRoomName: inner['livekit_room_name'] as String?,
      isLive: _asBool(inner['is_live']),
      chatActive: _asBool(inner['chat_active']),
      isClosed: _asBool(inner['is_closed']),
      messageCount: _asInt(inner['message_count']),
    );
  }
}

final class LiveKitGrants {
  const LiveKitGrants({
    this.roomJoin = true,
    this.room = '',
    this.canPublish = true,
    this.canSubscribe = true,
    this.canPublishData = true,
    this.roomAdmin = false,
  });

  final bool roomJoin;
  final String room;
  final bool canPublish;
  final bool canSubscribe;
  final bool canPublishData;
  final bool roomAdmin;

  factory LiveKitGrants.fromJson(Map<String, dynamic> json) => LiveKitGrants(
    roomJoin: _asBool(json['roomJoin'], true),
    room: (json['room'] as String?) ?? '',
    canPublish: _asBool(json['canPublish'], true),
    canSubscribe: _asBool(json['canSubscribe'], true),
    canPublishData: _asBool(json['canPublishData'], true),
    roomAdmin: _asBool(json['roomAdmin']),
  );
}

final class LiveKitTokenBundle {
  const LiveKitTokenBundle({
    required this.sessionId,
    required this.roomName,
    required this.livekitUrl,
    required this.token,
    this.expiresAt = '',
    this.sandboxMode = false,
    this.meetingProvider = 'livekit',
    this.externalMeetingUrl,
    required this.participantIdentity,
    required this.participantName,
    this.participantRole = '',
    this.roomAdmin = false,
    this.grants = const LiveKitGrants(),
  });

  final int sessionId;
  final String roomName;
  final String livekitUrl;
  final String token;
  final String expiresAt;
  final bool sandboxMode;
  final String meetingProvider;
  final String? externalMeetingUrl;
  final String participantIdentity;
  final String participantName;
  final String participantRole;
  final bool roomAdmin;
  final LiveKitGrants grants;

  factory LiveKitTokenBundle.fromJson(Map<String, dynamic> json) {
    final participant =
        json['participant'] as Map<String, dynamic>? ??
        const <String, dynamic>{};
    final grantsMap =
        json['grants'] as Map<String, dynamic>? ?? const <String, dynamic>{};
    final grants = LiveKitGrants.fromJson(grantsMap);
    return LiveKitTokenBundle(
      sessionId: _asInt(json['session_id']),
      roomName: (json['room_name'] as String?) ?? '',
      livekitUrl: (json['livekit_url'] as String?) ?? '',
      token: (json['token'] as String?) ?? '',
      expiresAt: (json['expires_at'] as String?) ?? '',
      sandboxMode: _asBool(json['sandbox_mode']),
      meetingProvider: (json['meeting_provider'] as String?) ?? 'livekit',
      externalMeetingUrl: json['external_meeting_url'] as String?,
      participantIdentity:
          (json['participant_identity'] ?? participant['identity'])
              as String? ??
          '',
      participantName:
          (json['participant_name'] ?? participant['name']) as String? ?? '',
      participantRole: (participant['role'] as String?) ?? '',
      roomAdmin: _asBool(participant['room_admin'], grants.roomAdmin),
      grants: grants,
    );
  }
}

final class SessionChatMessage {
  const SessionChatMessage({
    required this.messageId,
    this.sessionId = 0,
    required this.message,
    this.messageType = 'text',
    required this.senderPrimeId,
    required this.senderRole,
    required this.senderName,
    this.createdAt,
  });

  final int messageId;
  final int sessionId;
  final String message;
  final String messageType;
  final int senderPrimeId;
  final String senderRole;
  final String senderName;
  final String? createdAt;

  factory SessionChatMessage.fromJson(Map<String, dynamic> json) {
    final inner =
        json['message'] is Map<String, dynamic>
            ? json['message'] as Map<String, dynamic>
            : json;
    return SessionChatMessage(
      messageId: _asInt(inner['message_id']),
      sessionId: _asInt(inner['session_id']),
      message: (inner['message'] as String?) ?? '',
      messageType: (inner['message_type'] as String?) ?? 'text',
      senderPrimeId: _asInt(inner['sender_prime_id']),
      senderRole: (inner['sender_role'] as String?) ?? '',
      senderName: (inner['sender_name'] as String?) ?? '',
      createdAt: inner['created_at'] as String?,
    );
  }
}

final class SessionChatFeed {
  const SessionChatFeed({
    required this.sessionId,
    required this.chatActive,
    required this.isClosed,
    required this.messages,
  });

  final int sessionId;
  final bool chatActive;
  final bool isClosed;
  final List<SessionChatMessage> messages;

  factory SessionChatFeed.fromJson(Map<String, dynamic> json) {
    final rawMsgs = json['messages'] as List<dynamic>? ?? const <dynamic>[];
    return SessionChatFeed(
      sessionId: _asInt(json['session_id']),
      chatActive: _asBool(json['chat_active']),
      isClosed: _asBool(json['is_closed']),
      messages: <SessionChatMessage>[
        for (final m in rawMsgs)
          if (m is Map<String, dynamic>) SessionChatMessage.fromJson(m),
      ],
    );
  }
}

final class LessonPlanPageModel {
  const LessonPlanPageModel({
    required this.lessonPlanPageId,
    this.pageNumber = 1,
    this.pageTitle,
    required this.text,
    this.imageLink,
    this.documentId,
  });

  final int lessonPlanPageId;
  final int pageNumber;
  final String? pageTitle;
  final String text;
  final String? imageLink;
  final int? documentId;

  String get displayHeading =>
      (pageTitle != null && pageTitle!.trim().isNotEmpty)
          ? pageTitle!.trim()
          : 'Page $pageNumber';

  LessonPlanPageModel copyWith({
    int? pageNumber,
    String? pageTitle,
    String? text,
    String? imageLink,
    int? documentId,
  }) => LessonPlanPageModel(
    lessonPlanPageId: lessonPlanPageId,
    pageNumber: pageNumber ?? this.pageNumber,
    pageTitle: pageTitle ?? this.pageTitle,
    text: text ?? this.text,
    imageLink: imageLink ?? this.imageLink,
    documentId: documentId ?? this.documentId,
  );

  factory LessonPlanPageModel.fromJson(Map<String, dynamic> json) =>
      LessonPlanPageModel(
        lessonPlanPageId: _asInt(json['lesson_plan_page_id']),
        pageNumber: _asInt(json['page_number'], 1),
        pageTitle: json['page_title'] as String?,
        text: (json['text'] as String?) ?? '',
        imageLink: json['image_link'] as String?,
        documentId: _asNullableInt(json['document_id']),
      );
}

final class LessonPlanDetailModel {
  const LessonPlanDetailModel({
    required this.lessonPlanId,
    required this.schoolId,
    required this.title,
    required this.subjectId,
    this.subjectTitle = '',
    required this.chapterId,
    this.chapterTitle = '',
    this.isPublic = true,
    this.isCreator,
    this.pages = const <LessonPlanPageModel>[],
  });

  final int lessonPlanId;
  final int schoolId;
  final String title;
  final int subjectId;
  final String subjectTitle;
  final int chapterId;
  final String chapterTitle;
  final bool isPublic;
  final bool? isCreator;
  final List<LessonPlanPageModel> pages;

  int get pageCount => pages.length;

  LessonPlanDetailModel copyWith({
    String? title,
    bool? isPublic,
    bool? isCreator,
    List<LessonPlanPageModel>? pages,
  }) => LessonPlanDetailModel(
    lessonPlanId: lessonPlanId,
    schoolId: schoolId,
    title: title ?? this.title,
    subjectId: subjectId,
    subjectTitle: subjectTitle,
    chapterId: chapterId,
    chapterTitle: chapterTitle,
    isPublic: isPublic ?? this.isPublic,
    isCreator: isCreator ?? this.isCreator,
    pages: pages ?? this.pages,
  );

  factory LessonPlanDetailModel.fromJson(Map<String, dynamic> json) {
    final inner =
        json['lesson_plan'] is Map<String, dynamic>
            ? json['lesson_plan'] as Map<String, dynamic>
            : json;
    final rawPages = inner['pages'] as List<dynamic>? ?? const <dynamic>[];
    final pages = <LessonPlanPageModel>[
      for (final p in rawPages)
        if (p is Map<String, dynamic>) LessonPlanPageModel.fromJson(p),
    ]..sort((a, b) => a.pageNumber.compareTo(b.pageNumber));

    return LessonPlanDetailModel(
      lessonPlanId: _asInt(inner['lesson_plan_id']),
      schoolId: _asInt(inner['school_id'], 1),
      title: (inner['title'] as String?) ?? '',
      subjectId: _asInt(inner['subject_id'], 1),
      subjectTitle: (inner['subject_title'] as String?) ?? '',
      chapterId: _asInt(inner['chapter_id'], 1),
      chapterTitle: (inner['chapter_title'] as String?) ?? '',
      isPublic: _asBool(inner['is_public'], true),
      isCreator:
          inner.containsKey('is_creator') ? _asBool(inner['is_creator']) : null,
      pages: pages,
    );
  }
}

final class LearningAchievementModel {
  const LearningAchievementModel({
    required this.achievementId,
    required this.schoolId,
    this.schoolClassId = 1,
    this.schoolDivId = 1,
    this.type = '',
    required this.title,
    this.description = '',
    required this.points,
    this.abb,
    this.isAwarded = true,
    this.studentId,
    this.studentName,
  });

  final int achievementId;
  final int schoolId;
  final int schoolClassId;
  final int schoolDivId;
  final String type;
  final String title;
  final String description;
  final int points;
  final String? abb;
  final bool isAwarded;
  final int? studentId;
  final String? studentName;

  factory LearningAchievementModel.fromJson(Map<String, dynamic> json) =>
      LearningAchievementModel(
        achievementId: _asInt(json['achievement_id']),
        schoolId: _asInt(json['school_id'], 1),
        schoolClassId: _asInt(json['school_class_id'], 1),
        schoolDivId: _asInt(json['school_div_id'], 1),
        type: (json['type'] as String?) ?? '',
        title: (json['title'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
        points: _asInt(json['points']),
        abb: json['abb'] as String?,
        isAwarded: _asBool(json['is_awarded'], true),
        studentId: _asNullableInt(json['student_id']),
        studentName: json['student_name'] as String?,
      );
}

// =============================================================================
// S2.9 4-TAB ASSIGNMENT LIFECYCLE & 5-LEVEL SMILE-RATING FEEDBACK
// =============================================================================

final class StudentAssignmentSubmission {
  const StudentAssignmentSubmission({
    required this.assignmentResultId,
    required this.completed,
    this.checked = false,
    this.marksObtained,
    this.maxMarks = 100,
    this.gradeLabel,
    this.teacherComment,
    this.submissionLink,
    this.submissionDocumentId,
    this.isResubmission = false,
  });

  final int assignmentResultId;
  final bool completed;
  final bool checked;
  final int? marksObtained;
  final int maxMarks;
  final String? gradeLabel;
  final String? teacherComment;
  final String? submissionLink;
  final int? submissionDocumentId;
  final bool isResubmission;

  factory StudentAssignmentSubmission.fromJson(Map<String, dynamic> json) {
    final inner =
        json['submission'] is Map<String, dynamic>
            ? json['submission'] as Map<String, dynamic>
            : json;
    return StudentAssignmentSubmission(
      assignmentResultId: _asInt(inner['assignment_result_id']),
      completed: _asBool(inner['completed']),
      checked: _asBool(inner['checked']),
      marksObtained: _asNullableInt(inner['marks_obtained'] ?? inner['grade']),
      maxMarks: _asInt(inner['max_marks'], 100),
      gradeLabel: inner['grade_label'] as String?,
      teacherComment:
          (inner['teacher_comment'] ?? inner['teacher_feedback']) as String?,
      submissionLink: inner['submission_link'] as String?,
      submissionDocumentId: _asNullableInt(inner['submission_document_id']),
      isResubmission: _asBool(inner['is_resubmission']),
    );
  }
}

final class AssignmentRecord {
  const AssignmentRecord({
    required this.assignmentId,
    required this.schoolId,
    this.schoolClassId = 1,
    required this.schoolDivId,
    this.divName = '',
    required this.subjectId,
    this.subjectTitle = '',
    required this.title,
    required this.description,
    this.link,
    this.questionPaperId,
    this.documentId,
    this.maxGrade = 100,
    this.passingGrade = 40,
    this.isClosed = false,
    this.startDate,
    this.expiryDate,
    this.submission,
  });

  final int assignmentId;
  final int schoolId;
  final int schoolClassId;
  final int schoolDivId;
  final String divName;
  final int subjectId;
  final String subjectTitle;
  final String title;
  final String description;
  final String? link;
  final int? questionPaperId;
  final int? documentId;
  final int maxGrade;
  final int passingGrade;
  final bool isClosed;
  final String? startDate;
  final String? expiryDate;
  final StudentAssignmentSubmission? submission;

  bool get isSubmitted =>
      (submission?.completed ?? false) && !(submission?.checked ?? false);
  bool get isGraded => submission?.checked ?? false;
  bool get isActive => !(submission?.completed ?? false);

  AssignmentRecord copyWith({StudentAssignmentSubmission? submission}) =>
      AssignmentRecord(
        assignmentId: assignmentId,
        schoolId: schoolId,
        schoolClassId: schoolClassId,
        schoolDivId: schoolDivId,
        divName: divName,
        subjectId: subjectId,
        subjectTitle: subjectTitle,
        title: title,
        description: description,
        link: link,
        questionPaperId: questionPaperId,
        documentId: documentId,
        maxGrade: maxGrade,
        passingGrade: passingGrade,
        isClosed: isClosed,
        startDate: startDate,
        expiryDate: expiryDate,
        submission: submission ?? this.submission,
      );

  factory AssignmentRecord.fromJson(Map<String, dynamic> json) {
    final inner =
        json['assignment'] is Map<String, dynamic>
            ? json['assignment'] as Map<String, dynamic>
            : json;
    final rawSub = inner['submission'];
    return AssignmentRecord(
      assignmentId: _asInt(inner['assignment_id']),
      schoolId: _asInt(inner['school_id'], 1),
      schoolClassId: _asInt(inner['school_class_id'], 1),
      schoolDivId: _asInt(inner['school_div_id'], 1),
      divName: (inner['div_name'] as String?) ?? '',
      subjectId: _asInt(inner['subject_id'], 1),
      subjectTitle: (inner['subject_title'] as String?) ?? '',
      title: (inner['title'] as String?) ?? '',
      description: (inner['description'] as String?) ?? '',
      link: inner['link'] as String?,
      questionPaperId: _asNullableInt(inner['question_paper_id']),
      documentId: _asNullableInt(inner['document_id']),
      maxGrade: _asInt(inner['max_grade'], 100),
      passingGrade: _asInt(inner['passing_grade'], 40),
      isClosed: _asBool(inner['is_closed']),
      startDate: inner['start_date'] as String?,
      expiryDate: inner['expiry_date'] as String?,
      submission:
          rawSub is Map<String, dynamic>
              ? StudentAssignmentSubmission.fromJson(rawSub)
              : null,
    );
  }
}

final class RosterSubmissionSummary {
  const RosterSubmissionSummary({
    required this.totalStudents,
    required this.submitted,
    required this.graded,
    required this.pendingSubmission,
  });

  final int totalStudents;
  final int submitted;
  final int graded;
  final int pendingSubmission;

  factory RosterSubmissionSummary.fromJson(Map<String, dynamic> json) =>
      RosterSubmissionSummary(
        totalStudents: _asInt(json['total_students']),
        submitted: _asInt(json['submitted']),
        graded: _asInt(json['graded']),
        pendingSubmission: _asInt(json['pending_submission']),
      );
}

final class RosterAssignmentSubmission {
  const RosterAssignmentSubmission({
    this.submissionId,
    required this.assignmentId,
    required this.studentId,
    required this.studentName,
    this.rollNumber,
    required this.status,
    required this.completed,
    required this.checked,
    this.marksObtained,
    this.maxMarks = 100,
    this.gradeLabel,
    this.rank,
    this.teacherFeedback,
    this.submissionLink,
    this.submissionDocumentId,
    this.updatedAt,
  });

  final int? submissionId;
  final int assignmentId;
  final int studentId;
  final String studentName;
  final int? rollNumber;
  final String status;
  final bool completed;
  final bool checked;
  final int? marksObtained;
  final int maxMarks;
  final String? gradeLabel;
  final int? rank;
  final String? teacherFeedback;
  final String? submissionLink;
  final int? submissionDocumentId;
  final String? updatedAt;

  RosterAssignmentSubmission copyWith({
    int? submissionId,
    String? status,
    bool? completed,
    bool? checked,
    int? marksObtained,
    int? maxMarks,
    String? gradeLabel,
    int? rank,
    String? teacherFeedback,
    String? submissionLink,
    int? submissionDocumentId,
  }) => RosterAssignmentSubmission(
    submissionId: submissionId ?? this.submissionId,
    assignmentId: assignmentId,
    studentId: studentId,
    studentName: studentName,
    rollNumber: rollNumber,
    status: status ?? this.status,
    completed: completed ?? this.completed,
    checked: checked ?? this.checked,
    marksObtained: marksObtained ?? this.marksObtained,
    maxMarks: maxMarks ?? this.maxMarks,
    gradeLabel: gradeLabel ?? this.gradeLabel,
    rank: rank ?? this.rank,
    teacherFeedback: teacherFeedback ?? this.teacherFeedback,
    submissionLink: submissionLink ?? this.submissionLink,
    submissionDocumentId: submissionDocumentId ?? this.submissionDocumentId,
    updatedAt: updatedAt,
  );

  factory RosterAssignmentSubmission.fromJson(Map<String, dynamic> json) {
    final inner =
        json['submission'] is Map<String, dynamic>
            ? json['submission'] as Map<String, dynamic>
            : json;
    return RosterAssignmentSubmission(
      submissionId: _asNullableInt(
        inner['submission_id'] ?? inner['assignment_result_id'],
      ),
      assignmentId: _asInt(inner['assignment_id']),
      studentId: _asInt(inner['student_id']),
      studentName: (inner['student_name'] as String?) ?? '',
      rollNumber: _asNullableInt(inner['roll_number']),
      status: (inner['status'] as String?) ?? 'not_submitted',
      completed: _asBool(inner['completed']),
      checked: _asBool(inner['checked'] ?? inner['checked_by_teacher']),
      marksObtained: _asNullableInt(inner['marks_obtained'] ?? inner['grade']),
      maxMarks: _asInt(inner['max_marks'], 100),
      gradeLabel: inner['grade_label'] as String?,
      rank: _asNullableInt(inner['rank']),
      teacherFeedback:
          (inner['teacher_feedback'] ?? inner['teacher_comment']) as String?,
      submissionLink: inner['submission_link'] as String?,
      submissionDocumentId: _asNullableInt(inner['submission_document_id']),
      updatedAt: inner['updated_at'] as String?,
    );
  }
}

final class AssignmentSubmissionsBundle {
  const AssignmentSubmissionsBundle({
    required this.assignmentId,
    required this.title,
    this.maxGrade = 100,
    this.passingGrade = 40,
    required this.summary,
    required this.submissions,
  });

  final int assignmentId;
  final String title;
  final int maxGrade;
  final int passingGrade;
  final RosterSubmissionSummary summary;
  final List<RosterAssignmentSubmission> submissions;

  factory AssignmentSubmissionsBundle.fromJson(Map<String, dynamic> json) {
    final a =
        json['assignment'] as Map<String, dynamic>? ??
        const <String, dynamic>{};
    final sRaw = json['submissions'] as List<dynamic>? ?? const <dynamic>[];
    return AssignmentSubmissionsBundle(
      assignmentId: _asInt(a['assignment_id']),
      title: (a['title'] as String?) ?? '',
      maxGrade: _asInt(a['max_grade'], 100),
      passingGrade: _asInt(a['passing_grade'], 40),
      summary: RosterSubmissionSummary.fromJson(
        json['summary'] as Map<String, dynamic>? ?? const <String, dynamic>{},
      ),
      submissions: <RosterAssignmentSubmission>[
        for (final s in sRaw)
          if (s is Map<String, dynamic>) RosterAssignmentSubmission.fromJson(s),
      ],
    );
  }
}

final class SmileFeedbackResults {
  const SmileFeedbackResults({
    required this.maxValidVotes,
    required this.validYes,
    required this.validNo,
    required this.totalVotes,
    required this.totalYes,
    required this.totalNo,
    this.avgSmileRating,
    this.explicitDistribution,
  });

  final int maxValidVotes;
  final int validYes;
  final int validNo;
  final int totalVotes;
  final int totalYes;
  final int totalNo;
  final double? avgSmileRating;
  final Map<int, int>? explicitDistribution;

  /// Synthesizes or returns 5-tier counts (`1..5`) for `AppSmileRatingBar.distribution`.
  Map<int, int> toDistributionCounts({int? mySmileRating}) {
    if (explicitDistribution != null && explicitDistribution!.isNotEmpty) {
      return <int, int>{
        for (var r = 1; r <= 5; r++) r: explicitDistribution![r] ?? 0,
      };
    }
    if (totalVotes <= 0) {
      if (mySmileRating != null && mySmileRating >= 1 && mySmileRating <= 5) {
        return <int, int>{
          for (var r = 1; r <= 5; r++) r: r == mySmileRating ? 1 : 0,
        };
      }
      return const <int, int>{1: 0, 2: 0, 3: 0, 4: 0, 5: 0};
    }
    final counts = <int, int>{1: 0, 2: 0, 3: 0, 4: 0, 5: 0};
    final avg = avgSmileRating;
    if (totalVotes == 1 && avg != null) {
      final tier = avg.round().clamp(1, 5);
      counts[tier] = 1;
      return counts;
    }
    // Distribute positive (`totalYes`) across 3..5 and negative (`totalNo`) across 1..2
    // so total responses and directional sentiment match the aggregate truth table.
    final yesBucket =
        (avg != null && avg >= 4.5) ? 5 : ((avg != null && avg < 3.6) ? 3 : 4);
    final noBucket = (avg != null && avg < 1.6) ? 1 : 2;
    counts[yesBucket] = totalYes;
    counts[noBucket] = totalNo;
    final assigned = totalYes + totalNo;
    if (assigned < totalVotes) {
      counts[3] = (counts[3] ?? 0) + (totalVotes - assigned);
    }
    if (mySmileRating != null &&
        mySmileRating >= 1 &&
        mySmileRating <= 5 &&
        (counts[mySmileRating] ?? 0) == 0 &&
        totalVotes > 0) {
      final donor = mySmileRating >= 3 ? yesBucket : noBucket;
      if ((counts[donor] ?? 0) > 0) {
        counts[donor] = counts[donor]! - 1;
        counts[mySmileRating] = 1;
      }
    }
    return counts;
  }

  factory SmileFeedbackResults.fromJson(Map<String, dynamic> json) {
    Map<int, int>? dist;
    final rawDist = json['distribution'] ?? json['smile_counts'];
    if (rawDist is Map) {
      dist = <int, int>{
        for (final e in rawDist.entries)
          if (int.tryParse(e.key.toString()) != null)
            int.parse(e.key.toString()): _asInt(e.value),
      };
    }
    return SmileFeedbackResults(
      maxValidVotes: _asInt(json['max_valid_votes']),
      validYes: _asInt(json['valid_yes']),
      validNo: _asInt(json['valid_no']),
      totalVotes: _asInt(json['total_votes']),
      totalYes: _asInt(json['total_yes']),
      totalNo: _asInt(json['total_no']),
      avgSmileRating: _asNullableDouble(json['avg_smile_rating']),
      explicitDistribution: dist,
    );
  }
}

final class SmileFeedbackSession {
  const SmileFeedbackSession({
    required this.feedbackId,
    required this.schoolId,
    this.schoolClassId = 1,
    required this.schoolDivId,
    this.divName = '',
    required this.subjectId,
    this.subjectTitle = '',
    this.sessionId = 1,
    this.sessionTitle = '',
    this.teacherId = 0,
    this.teacherName = '',
    this.isLive = true,
    this.isExpired = false,
    this.feedbackDate,
    this.expiryDate,
    required this.hasVoted,
    this.smileRating,
    this.voteCharac,
    this.effectiveOutcome,
    required this.results,
  });

  final int feedbackId;
  final int schoolId;
  final int schoolClassId;
  final int schoolDivId;
  final String divName;
  final int subjectId;
  final String subjectTitle;
  final int sessionId;
  final String sessionTitle;
  final int teacherId;
  final String teacherName;
  final bool isLive;
  final bool isExpired;
  final String? feedbackDate;
  final String? expiryDate;
  final bool hasVoted;
  final int? smileRating;
  final String? voteCharac;
  final String? effectiveOutcome;
  final SmileFeedbackResults results;

  SmileFeedbackSession copyWith({
    bool? hasVoted,
    int? smileRating,
    String? voteCharac,
    String? effectiveOutcome,
    SmileFeedbackResults? results,
  }) => SmileFeedbackSession(
    feedbackId: feedbackId,
    schoolId: schoolId,
    schoolClassId: schoolClassId,
    schoolDivId: schoolDivId,
    divName: divName,
    subjectId: subjectId,
    subjectTitle: subjectTitle,
    sessionId: sessionId,
    sessionTitle: sessionTitle,
    teacherId: teacherId,
    teacherName: teacherName,
    isLive: isLive,
    isExpired: isExpired,
    feedbackDate: feedbackDate,
    expiryDate: expiryDate,
    hasVoted: hasVoted ?? this.hasVoted,
    smileRating: smileRating ?? this.smileRating,
    voteCharac: voteCharac ?? this.voteCharac,
    effectiveOutcome: effectiveOutcome ?? this.effectiveOutcome,
    results: results ?? this.results,
  );

  factory SmileFeedbackSession.fromJson(Map<String, dynamic> json) =>
      SmileFeedbackSession(
        feedbackId: _asInt(json['feedback_id']),
        schoolId: _asInt(json['school_id'], 1),
        schoolClassId: _asInt(json['school_class_id'], 1),
        schoolDivId: _asInt(json['school_div_id'], 1),
        divName: (json['div_name'] as String?) ?? '',
        subjectId: _asInt(json['subject_id'], 1),
        subjectTitle: (json['subject_title'] as String?) ?? '',
        sessionId: _asInt(json['session_id']),
        sessionTitle: (json['session_title'] as String?) ?? '',
        teacherId: _asInt(json['teacher_id']),
        teacherName: (json['teacher_name'] as String?) ?? '',
        isLive: _asBool(json['is_live'], true),
        isExpired: _asBool(json['is_expired']),
        feedbackDate: json['feedback_date'] as String?,
        expiryDate: json['expiry_date'] as String?,
        hasVoted: _asBool(json['has_voted']),
        smileRating: _asNullableInt(json['smile_rating']),
        voteCharac: json['vote_charac'] as String?,
        effectiveOutcome: json['effective_outcome'] as String?,
        results: SmileFeedbackResults.fromJson(
          json['results'] as Map<String, dynamic>? ?? const <String, dynamic>{},
        ),
      );
}

final class SmileFeedbackSubmitResult {
  const SmileFeedbackSubmitResult({
    required this.feedbackId,
    required this.studentId,
    required this.submittedRole,
    required this.smileRating,
    required this.understood,
    this.voteCharac,
    this.effectiveOutcome,
    required this.results,
  });

  final int feedbackId;
  final int studentId;
  final String submittedRole;
  final int smileRating;
  final bool understood;
  final String? voteCharac;
  final String? effectiveOutcome;
  final SmileFeedbackResults results;

  factory SmileFeedbackSubmitResult.fromJson(Map<String, dynamic> json) =>
      SmileFeedbackSubmitResult(
        feedbackId: _asInt(json['feedback_id']),
        studentId: _asInt(json['student_id']),
        submittedRole: (json['submitted_role'] as String?) ?? 'student',
        smileRating: _asInt(json['smile_rating'], 5),
        understood: _asBool(json['understood'], true),
        voteCharac: json['vote_charac'] as String?,
        effectiveOutcome: json['effective_outcome'] as String?,
        results: SmileFeedbackResults.fromJson(
          json['results'] as Map<String, dynamic>? ?? const <String, dynamic>{},
        ),
      );
}

final class DoubtChatMessageModel {
  const DoubtChatMessageModel({
    required this.messageId,
    required this.message,
    this.messageType = 'text',
    required this.senderPrimeId,
    required this.senderRole,
    required this.senderName,
    this.createdAt,
  });

  final int messageId;
  final String message;
  final String messageType;
  final int senderPrimeId;
  final String senderRole;
  final String senderName;
  final String? createdAt;

  factory DoubtChatMessageModel.fromJson(Map<String, dynamic> json) =>
      DoubtChatMessageModel(
        messageId: _asInt(json['message_id']),
        message: (json['message'] as String?) ?? '',
        messageType: (json['message_type'] as String?) ?? 'text',
        senderPrimeId: _asInt(json['sender_prime_id']),
        senderRole: (json['sender_role'] as String?) ?? '',
        senderName: (json['sender_name'] as String?) ?? '',
        createdAt: json['created_at'] as String?,
      );
}

final class DoubtThreadModel {
  const DoubtThreadModel({
    required this.feedbackDoubtChatId,
    required this.feedbackId,
    required this.title,
    this.description = '',
    this.lastMessage,
    this.totalMessageCount = 0,
    this.isClosed = false,
    this.isResolved = false,
    this.createdAt,
    this.messages = const <DoubtChatMessageModel>[],
  });

  final int feedbackDoubtChatId;
  final int feedbackId;
  final String title;
  final String description;
  final String? lastMessage;
  final int totalMessageCount;
  final bool isClosed;
  final bool isResolved;
  final String? createdAt;
  final List<DoubtChatMessageModel> messages;

  bool get effectivelyResolved => isResolved || isClosed;

  DoubtThreadModel copyWith({
    String? lastMessage,
    int? totalMessageCount,
    bool? isClosed,
    bool? isResolved,
    List<DoubtChatMessageModel>? messages,
  }) => DoubtThreadModel(
    feedbackDoubtChatId: feedbackDoubtChatId,
    feedbackId: feedbackId,
    title: title,
    description: description,
    lastMessage: lastMessage ?? this.lastMessage,
    totalMessageCount: totalMessageCount ?? this.totalMessageCount,
    isClosed: isClosed ?? this.isClosed,
    isResolved: isResolved ?? this.isResolved,
    createdAt: createdAt,
    messages: messages ?? this.messages,
  );

  factory DoubtThreadModel.fromJson(Map<String, dynamic> json) {
    final inner =
        json['doubt'] is Map<String, dynamic>
            ? json['doubt'] as Map<String, dynamic>
            : json;
    final rawMsgs = inner['messages'] as List<dynamic>? ?? const <dynamic>[];
    final closed = _asBool(inner['is_closed']);
    final resolved = _asBool(inner['is_resolved'], closed);
    return DoubtThreadModel(
      feedbackDoubtChatId: _asInt(inner['feedback_doubt_chat_id']),
      feedbackId: _asInt(inner['feedback_id']),
      title: (inner['title'] as String?) ?? '',
      description: (inner['description'] as String?) ?? '',
      lastMessage: inner['last_message'] as String?,
      totalMessageCount: _asInt(inner['total_message_count']),
      isClosed: closed || resolved,
      isResolved: resolved || closed,
      createdAt: inner['created_at'] as String?,
      messages: <DoubtChatMessageModel>[
        for (final m in rawMsgs)
          if (m is Map<String, dynamic>) DoubtChatMessageModel.fromJson(m),
      ],
    );
  }
}
