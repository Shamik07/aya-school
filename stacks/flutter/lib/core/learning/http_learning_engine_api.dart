import '../api/aya_api_client.dart';
import 'learning_engine_api.dart';
import 'learning_engine_models.dart';

/// REST/OpenAPI implementation of [LearningEngineApi] backed by `/api/v1/*`.
final class HttpLearningEngineApi implements LearningEngineApi {
  const HttpLearningEngineApi(this._client);

  final AyaApiClient _client;

  // ---------------------------------------------------------------------------
  // S2.1 Quizzes & Leaderboard
  // ---------------------------------------------------------------------------

  @override
  Future<QuizListBundle> listQuizzes({int? subjectId, int? chapterId}) async {
    final res = await _client.getJson(
      '/api/v1/quizzes',
      query: <String, String>{
        if (subjectId != null) 'subject_id': '$subjectId',
        if (chapterId != null) 'chapter_id': '$chapterId',
      },
    );
    return QuizListBundle.fromJson(res);
  }

  @override
  Future<QuizDeckDetail> getQuiz(int quizId) async {
    final res = await _client.getJson('/api/v1/quizzes/$quizId');
    return QuizDeckDetail.fromJson(res);
  }

  @override
  Future<QuizDeckDetail> createQuiz({
    required int subjectId,
    required int chapterId,
    int? schoolDivId,
    required String title,
    String? description,
    int timeLimitSeconds = 120,
    bool isPublished = true,
    required List<QuizQuestionDraft> questions,
  }) async {
    final res = await _client.postJson('/api/v1/quizzes', <String, dynamic>{
      'subject_id': subjectId,
      'chapter_id': chapterId,
      if (schoolDivId != null) 'school_div_id': schoolDivId,
      'title': title.trim(),
      if (description != null && description.trim().isNotEmpty)
        'description': description.trim(),
      'time_limit_seconds': timeLimitSeconds,
      'is_published': isPublished,
      'questions': <Map<String, dynamic>>[
        for (final q in questions) q.toJson(),
      ],
    });
    return QuizDeckDetail.fromJson(res);
  }

  @override
  Future<QuizDeckDetail> updateQuiz(
    int quizId, {
    String? title,
    String? description,
    int? timeLimitSeconds,
    bool? isPublished,
    List<QuizQuestionDraft>? questions,
  }) async {
    final res = await _client.patchJson(
      '/api/v1/quizzes/$quizId',
      <String, dynamic>{
        if (title != null) 'title': title.trim(),
        if (description != null) 'description': description.trim(),
        if (timeLimitSeconds != null) 'time_limit_seconds': timeLimitSeconds,
        if (isPublished != null) 'is_published': isPublished,
        if (questions != null)
          'questions': <Map<String, dynamic>>[
            for (final q in questions) q.toJson(),
          ],
      },
    );
    return QuizDeckDetail.fromJson(res);
  }

  @override
  Future<void> deleteQuiz(int quizId) async {
    await _client.deleteJson('/api/v1/quizzes/$quizId');
  }

  @override
  Future<QuizAttemptOutcome> submitQuizAttempt(
    int quizId, {
    List<QuizAnswerSubmission>? answers,
    String? selectedOption,
    int durationSeconds = 0,
  }) async {
    final body = <String, dynamic>{
      'duration_seconds': durationSeconds,
      if (answers != null && answers.isNotEmpty)
        'answers': <Map<String, dynamic>>[for (final a in answers) a.toJson()]
      else if (selectedOption != null)
        'selected_option': selectedOption.trim().toLowerCase(),
    };
    final res = await _client.postJson('/api/v1/quizzes/$quizId/attempt', body);
    return QuizAttemptOutcome.fromJson(res);
  }

  @override
  Future<List<QuizLeaderboardRow>> getQuizLeaderboard({
    int? subjectId,
    int? chapterId,
    int? schoolDivId,
  }) async {
    final res = await _client.getJson(
      '/api/v1/quizzes/leaderboard',
      query: <String, String>{
        if (subjectId != null) 'subject_id': '$subjectId',
        if (chapterId != null) 'chapter_id': '$chapterId',
        if (schoolDivId != null) 'school_div_id': '$schoolDivId',
      },
    );
    final raw = res['leaderboard'] as List<dynamic>? ?? const <dynamic>[];
    return <QuizLeaderboardRow>[
      for (final item in raw)
        if (item is Map<String, dynamic>) QuizLeaderboardRow.fromJson(item),
    ];
  }

  // ---------------------------------------------------------------------------
  // S2.2 Video Lectures & Timestamped Pop-Quizzes
  // ---------------------------------------------------------------------------

  @override
  Future<List<VideoLectureModel>> listVideoLectures({
    int? subjectId,
    int? chapterId,
    int? teacherId,
    bool mineOnly = false,
  }) async {
    final res = await _client.getJson(
      '/api/v1/video-lectures',
      query: <String, String>{
        if (subjectId != null) 'subject_id': '$subjectId',
        if (chapterId != null) 'chapter_id': '$chapterId',
        if (teacherId != null) 'teacher_id': '$teacherId',
        if (mineOnly) 'mine_only': 'true',
      },
    );
    final raw = res['video_lectures'] as List<dynamic>? ?? const <dynamic>[];
    return <VideoLectureModel>[
      for (final item in raw)
        if (item is Map<String, dynamic>) VideoLectureModel.fromJson(item),
    ];
  }

  @override
  Future<VideoLectureModel> getVideoLecture(int lectureId) async {
    final res = await _client.getJson('/api/v1/video-lectures/$lectureId');
    return VideoLectureModel.fromJson(res);
  }

  @override
  Future<VideoLectureModel> createVideoLecture({
    required int subjectId,
    required int chapterId,
    int? schoolDivId,
    required String title,
    String? description,
    String? youtubeVideoId,
    int? documentId,
    String? videoUrl,
    int durationSeconds = 300,
    bool isPublished = true,
    List<VideoPopQuizDraft> checkpoints = const <VideoPopQuizDraft>[],
  }) async {
    final res = await _client.postJson(
      '/api/v1/video-lectures',
      <String, dynamic>{
        'subject_id': subjectId,
        'chapter_id': chapterId,
        if (schoolDivId != null) 'school_div_id': schoolDivId,
        'title': title.trim(),
        if (description != null && description.trim().isNotEmpty)
          'description': description.trim(),
        if (youtubeVideoId != null && youtubeVideoId.trim().isNotEmpty)
          'youtube_video_id': youtubeVideoId.trim(),
        if (documentId != null) 'document_id': documentId,
        if (videoUrl != null && videoUrl.trim().isNotEmpty)
          'video_url': videoUrl.trim(),
        'duration_seconds': durationSeconds,
        'is_published': isPublished,
        'checkpoints': <Map<String, dynamic>>[
          for (final cp in checkpoints) cp.toJson(),
        ],
      },
    );
    return VideoLectureModel.fromJson(res);
  }

  @override
  Future<VideoLectureModel> updateVideoLecture(
    int lectureId, {
    String? title,
    String? description,
    String? youtubeVideoId,
    int? documentId,
    String? videoUrl,
    int? durationSeconds,
    bool? isPublished,
    List<VideoPopQuizDraft>? checkpoints,
  }) async {
    final res = await _client.patchJson(
      '/api/v1/video-lectures/$lectureId',
      <String, dynamic>{
        if (title != null) 'title': title.trim(),
        if (description != null) 'description': description.trim(),
        if (youtubeVideoId != null) 'youtube_video_id': youtubeVideoId.trim(),
        if (documentId != null) 'document_id': documentId,
        if (videoUrl != null) 'video_url': videoUrl.trim(),
        if (durationSeconds != null) 'duration_seconds': durationSeconds,
        if (isPublished != null) 'is_published': isPublished,
        if (checkpoints != null)
          'checkpoints': <Map<String, dynamic>>[
            for (final cp in checkpoints) cp.toJson(),
          ],
      },
    );
    return VideoLectureModel.fromJson(res);
  }

  @override
  Future<void> deleteVideoLecture(int lectureId) async {
    await _client.deleteJson('/api/v1/video-lectures/$lectureId');
  }

  @override
  Future<PopQuizAttemptOutcome> submitPopQuizAttempt(
    int lectureId, {
    required int popQuizId,
    required String selectedOption,
  }) async {
    final res = await _client.postJson(
      '/api/v1/video-lectures/$lectureId/pop-quiz-attempt',
      <String, dynamic>{
        'pop_quiz_id': popQuizId,
        'selected_option': selectedOption.trim().toLowerCase(),
      },
    );
    return PopQuizAttemptOutcome.fromJson(res);
  }

  @override
  Future<List<VideoLeaderboardRow>> getVideoLeaderboard({
    int? videoLectureId,
    int? subjectId,
  }) async {
    final res = await _client.getJson(
      '/api/v1/video-lectures/leaderboard',
      query: <String, String>{
        if (videoLectureId != null) 'video_lecture_id': '$videoLectureId',
        if (subjectId != null) 'subject_id': '$subjectId',
      },
    );
    final raw = res['leaderboard'] as List<dynamic>? ?? const <dynamic>[];
    return <VideoLeaderboardRow>[
      for (final item in raw)
        if (item is Map<String, dynamic>) VideoLeaderboardRow.fromJson(item),
    ];
  }

  // ---------------------------------------------------------------------------
  // S2.3 3D Flip-Card Flashcards & Favorites
  // ---------------------------------------------------------------------------

  @override
  Future<List<FlashcardDeckCard>> listFlashcards({
    int? subjectId,
    int? chapterId,
    bool favoritesOnly = false,
  }) async {
    final res = await _client.getJson(
      '/api/v1/review/flashcards',
      query: <String, String>{
        if (subjectId != null) 'subject_id': '$subjectId',
        if (chapterId != null) 'chapter_id': '$chapterId',
        if (favoritesOnly) 'favorites_only': 'true',
      },
    );
    final raw = res['flashcards'] as List<dynamic>? ?? const <dynamic>[];
    return <FlashcardDeckCard>[
      for (final item in raw)
        if (item is Map<String, dynamic>) FlashcardDeckCard.fromJson(item),
    ];
  }

  @override
  Future<FlashcardDeckCard> createFlashcard({
    required int subjectId,
    required int chapterId,
    required String frontText,
    required String backText,
    String? hint,
  }) async {
    final res = await _client
        .postJson('/api/v1/review/flashcards', <String, dynamic>{
          'subject_id': subjectId,
          'chapter_id': chapterId,
          'front_text': frontText.trim(),
          'back_text': backText.trim(),
          if (hint != null && hint.trim().isNotEmpty) 'hint': hint.trim(),
        });
    return FlashcardDeckCard.fromJson(res);
  }

  @override
  Future<void> deleteFlashcard(int reviewId) async {
    await _client.deleteJson('/api/v1/review/flashcards/$reviewId');
  }

  @override
  Future<FlashcardFavoriteResult> toggleFlashcardFavorite(
    int reviewId, {
    bool? isFavorite,
  }) async {
    final res = await _client.postJson(
      '/api/v1/review/flashcards/$reviewId/favorite',
      <String, dynamic>{if (isFavorite != null) 'is_favorite': isFavorite},
    );
    return FlashcardFavoriteResult.fromJson(res);
  }

  // ---------------------------------------------------------------------------
  // S2.4 Playable Turn-Based Conversation Games
  // ---------------------------------------------------------------------------

  @override
  Future<ConversationGamesBundle> listConversationGames() async {
    final res = await _client.getJson('/api/v1/conversations');
    return ConversationGamesBundle.fromJson(res);
  }

  @override
  Future<ConversationGameDetail> getConversationGame(int gameId) async {
    final res = await _client.getJson('/api/v1/conversations/$gameId');
    return ConversationGameDetail.fromJson(res);
  }

  @override
  Future<ConversationGameSummary> createConversationGame({
    required String title,
  }) async {
    final res = await _client.postJson(
      '/api/v1/conversations',
      <String, dynamic>{'title': title.trim()},
    );
    return ConversationGameSummary.fromJson(res);
  }

  @override
  Future<ConversationPromptItem> createConversationPrompt({
    required String word,
    String type = 'Vocabulary',
    String? hint,
    int? subjectId,
    int? chapterId,
  }) async {
    final res = await _client
        .postJson('/api/v1/conversations/questions', <String, dynamic>{
          'word': word.trim(),
          'type': type.trim(),
          if (hint != null && hint.trim().isNotEmpty) 'hint': hint.trim(),
          if (subjectId != null) 'subject_id': subjectId,
          if (chapterId != null) 'chapter_id': chapterId,
        });
    return ConversationPromptItem.fromJson(res);
  }

  @override
  Future<ConversationTurnOutcome> playConversationTurn(
    int gameId, {
    required String responseText,
  }) async {
    final res = await _client.postJson(
      '/api/v1/conversations/$gameId/turn',
      <String, dynamic>{'response_text': responseText.trim()},
    );
    return ConversationTurnOutcome.fromJson(res);
  }

  @override
  Future<List<ConversationLeaderboardRow>> getConversationLeaderboard() async {
    final res = await _client.getJson('/api/v1/conversations/leaderboard');
    final raw = res['leaderboard'] as List<dynamic>? ?? const <dynamic>[];
    return <ConversationLeaderboardRow>[
      for (final item in raw)
        if (item is Map<String, dynamic>)
          ConversationLeaderboardRow.fromJson(item),
    ];
  }

  // ---------------------------------------------------------------------------
  // S2.5 4-Tab Digital Library & Content CMS
  // ---------------------------------------------------------------------------

  @override
  Future<List<LibraryContentItem>> listLibraryItems({
    String? type,
    String? query,
    bool? kidFriendly,
  }) async {
    final res = await _client.getJson(
      '/api/v1/library',
      query: <String, String>{
        if (type != null && type.trim().isNotEmpty)
          'type': type.trim().toLowerCase(),
        if (query != null && query.trim().isNotEmpty) 'q': query.trim(),
        if (kidFriendly != null) 'kid_friendly': kidFriendly ? 'true' : 'false',
      },
    );
    final raw = res['items'] as List<dynamic>? ?? const <dynamic>[];
    return <LibraryContentItem>[
      for (final item in raw)
        if (item is Map<String, dynamic>) LibraryContentItem.fromJson(item),
    ];
  }

  @override
  Future<LibraryContentItem> createLibraryItem({
    required String type,
    int? subjectId,
    required String title,
    String? description,
    String? author,
    String? url,
    int? documentId,
    String? meta,
    bool kidFriendly = true,
    bool isPublic = true,
  }) async {
    final res = await _client.postJson('/api/v1/library', <String, dynamic>{
      'type': type.trim().toLowerCase(),
      if (subjectId != null) 'subject_id': subjectId,
      'title': title.trim(),
      if (description != null && description.trim().isNotEmpty)
        'description': description.trim(),
      if (author != null && author.trim().isNotEmpty) 'author': author.trim(),
      if (url != null && url.trim().isNotEmpty) 'url': url.trim(),
      if (documentId != null) 'document_id': documentId,
      if (meta != null && meta.trim().isNotEmpty) 'meta': meta.trim(),
      'kid_friendly': kidFriendly,
      'is_public': isPublic,
    });
    return LibraryContentItem.fromJson(res);
  }

  @override
  Future<LibraryContentItem> updateLibraryItem(
    int itemId, {
    required String type,
    String? title,
    String? description,
    String? author,
    String? url,
    bool? kidFriendly,
  }) async {
    final normalizedType = type.trim().toLowerCase();
    final res = await _client
        .patchJson('/api/v1/library/$itemId', <String, dynamic>{
          'type': normalizedType,
          if (title != null) 'title': title.trim(),
          if (description != null) 'description': description.trim(),
          if (author != null) 'author': author.trim(),
          if (url != null) 'url': url.trim(),
          if (kidFriendly != null) 'kid_friendly': kidFriendly,
        });
    return LibraryContentItem.fromJson(res);
  }

  @override
  Future<void> deleteLibraryItem(int itemId, {required String type}) async {
    final normalizedType = type.trim().toLowerCase();
    await _client.deleteJson(
      '/api/v1/library/$itemId',
      query: <String, String>{'type': normalizedType},
      body: <String, dynamic>{'type': normalizedType},
    );
  }

  // ---------------------------------------------------------------------------
  // S2.6 Live Classrooms (`LiveKit` + External) & Multi-Page Lesson Planner
  // ---------------------------------------------------------------------------

  @override
  Future<List<LiveClassroomSession>> listSessions() async {
    final res = await _client.getJson('/api/v1/sessions');
    final raw = res['sessions'] as List<dynamic>? ?? const <dynamic>[];
    return <LiveClassroomSession>[
      for (final item in raw)
        if (item is Map<String, dynamic>) LiveClassroomSession.fromJson(item),
    ];
  }

  @override
  Future<LiveClassroomSession> createSession({
    required int schoolDivId,
    required int subjectId,
    int? chapterId,
    required String title,
    String description = '',
    String? sessionDate,
    String meetingProvider = 'livekit',
    String? externalMeetingUrl,
    String? livekitRoomName,
    bool isLive = false,
    bool chatActive = false,
  }) async {
    final res = await _client.postJson('/api/v1/sessions', <String, dynamic>{
      'school_div_id': schoolDivId,
      'subject_id': subjectId,
      if (chapterId != null) 'chapter_id': chapterId,
      'title': title.trim(),
      'description': description.trim(),
      if (sessionDate != null && sessionDate.trim().isNotEmpty)
        'session_date': sessionDate.trim(),
      'meeting_provider': meetingProvider.trim().toLowerCase(),
      if (externalMeetingUrl != null && externalMeetingUrl.trim().isNotEmpty)
        'external_meeting_url': externalMeetingUrl.trim(),
      if (livekitRoomName != null && livekitRoomName.trim().isNotEmpty)
        'livekit_room_name': livekitRoomName.trim(),
      'is_live': isLive,
      'chat_active': chatActive,
    });
    return LiveClassroomSession.fromJson(res);
  }

  @override
  Future<LiveClassroomSession> updateSession(
    int sessionId, {
    String? title,
    String? description,
    String? meetingProvider,
    String? externalMeetingUrl,
    String? livekitRoomName,
    bool? isLive,
    bool? chatActive,
    bool? isClosed,
  }) async {
    final res = await _client
        .patchJson('/api/v1/sessions/$sessionId', <String, dynamic>{
          if (title != null) 'title': title.trim(),
          if (description != null) 'description': description.trim(),
          if (meetingProvider != null)
            'meeting_provider': meetingProvider.trim().toLowerCase(),
          if (externalMeetingUrl != null)
            'external_meeting_url': externalMeetingUrl.trim(),
          if (livekitRoomName != null)
            'livekit_room_name': livekitRoomName.trim(),
          if (isLive != null) 'is_live': isLive,
          if (chatActive != null) 'chat_active': chatActive,
          if (isClosed != null) 'is_closed': isClosed,
        });
    return LiveClassroomSession.fromJson(res);
  }

  @override
  Future<LiveKitTokenBundle> mintLiveKitToken(int sessionId) async {
    final res = await _client.postJson(
      '/api/v1/sessions/$sessionId/livekit-token',
      const <String, dynamic>{},
    );
    return LiveKitTokenBundle.fromJson(res);
  }

  @override
  Future<SessionChatFeed> listSessionMessages(
    int sessionId, {
    int? afterId,
  }) async {
    final res = await _client.getJson(
      '/api/v1/sessions/$sessionId/messages',
      query: <String, String>{if (afterId != null) 'after_id': '$afterId'},
    );
    return SessionChatFeed.fromJson(res);
  }

  @override
  Future<SessionChatMessage> postSessionMessage(
    int sessionId, {
    required String message,
  }) async {
    final res = await _client.postJson(
      '/api/v1/sessions/$sessionId/messages',
      <String, dynamic>{'message': message.trim()},
    );
    return SessionChatMessage.fromJson(res);
  }

  @override
  Future<List<LessonPlanDetailModel>> listLessonPlans({
    int? subjectId,
    int? chapterId,
  }) async {
    final res = await _client.getJson(
      '/api/v1/lesson-plans',
      query: <String, String>{
        if (subjectId != null) 'subject_id': '$subjectId',
        if (chapterId != null) 'chapter_id': '$chapterId',
      },
    );
    final raw = res['lesson_plans'] as List<dynamic>? ?? const <dynamic>[];
    return <LessonPlanDetailModel>[
      for (final item in raw)
        if (item is Map<String, dynamic>) LessonPlanDetailModel.fromJson(item),
    ];
  }

  @override
  Future<LessonPlanDetailModel> getLessonPlan(int planId) async {
    final res = await _client.getJson('/api/v1/lesson-plans/$planId');
    return LessonPlanDetailModel.fromJson(res);
  }

  @override
  Future<LessonPlanDetailModel> createLessonPlan({
    required int subjectId,
    required int chapterId,
    required String title,
    bool isPublic = true,
    List<Map<String, dynamic>> pages = const <Map<String, dynamic>>[],
  }) async {
    final res = await _client
        .postJson('/api/v1/lesson-plans', <String, dynamic>{
          'subject_id': subjectId,
          'chapter_id': chapterId,
          'title': title.trim(),
          'is_public': isPublic,
          if (pages.isNotEmpty) 'pages': pages,
        });
    return LessonPlanDetailModel.fromJson(res);
  }

  @override
  Future<LessonPlanDetailModel> updateLessonPlan(
    int planId, {
    String? title,
    bool? isPublic,
  }) async {
    final res = await _client
        .patchJson('/api/v1/lesson-plans/$planId', <String, dynamic>{
          if (title != null) 'title': title.trim(),
          if (isPublic != null) 'is_public': isPublic,
        });
    return LessonPlanDetailModel.fromJson(res);
  }

  @override
  Future<void> deleteLessonPlan(int planId) async {
    await _client.deleteJson('/api/v1/lesson-plans/$planId');
  }

  @override
  Future<LessonPlanDetailModel> createLessonPlanPage(
    int planId, {
    int? pageNumber,
    String? pageTitle,
    required String text,
    String? imageLink,
    int? documentId,
  }) async {
    final res = await _client
        .postJson('/api/v1/lesson-plans/$planId/pages', <String, dynamic>{
          if (pageNumber != null) 'page_number': pageNumber,
          if (pageTitle != null && pageTitle.trim().isNotEmpty)
            'page_title': pageTitle.trim(),
          'text': text.trim(),
          if (imageLink != null && imageLink.trim().isNotEmpty)
            'image_link': imageLink.trim(),
          if (documentId != null) 'document_id': documentId,
        });
    return LessonPlanDetailModel.fromJson(res);
  }

  @override
  Future<LessonPlanDetailModel> updateLessonPlanPage(
    int planId,
    int pageId, {
    int? pageNumber,
    String? pageTitle,
    String? text,
    String? imageLink,
  }) async {
    final res = await _client.patchJson(
      '/api/v1/lesson-plans/$planId/pages/$pageId',
      <String, dynamic>{
        if (pageNumber != null) 'page_number': pageNumber,
        if (pageTitle != null) 'page_title': pageTitle.trim(),
        if (text != null) 'text': text.trim(),
        if (imageLink != null) 'image_link': imageLink.trim(),
      },
    );
    return LessonPlanDetailModel.fromJson(res);
  }

  @override
  Future<LessonPlanDetailModel> deleteLessonPlanPage(
    int planId,
    int pageId,
  ) async {
    final res = await _client.deleteJson(
      '/api/v1/lesson-plans/$planId/pages/$pageId',
    );
    return LessonPlanDetailModel.fromJson(res);
  }

  @override
  Future<List<LearningAchievementModel>> listAchievements() async {
    final res = await _client.getJson('/api/v1/achievements');
    final raw = res['achievements'] as List<dynamic>? ?? const <dynamic>[];
    return <LearningAchievementModel>[
      for (final item in raw)
        if (item is Map<String, dynamic>)
          LearningAchievementModel.fromJson(item),
    ];
  }

  // ---------------------------------------------------------------------------
  // S2.9 4-Tab Assignments & 5-Level Smile-Rating Feedback
  // ---------------------------------------------------------------------------

  @override
  Future<List<AssignmentRecord>> listAssignments() async {
    final res = await _client.getJson('/api/v1/assignments');
    final raw = res['assignments'] as List<dynamic>? ?? const <dynamic>[];
    return <AssignmentRecord>[
      for (final item in raw)
        if (item is Map<String, dynamic>) AssignmentRecord.fromJson(item),
    ];
  }

  @override
  Future<AssignmentRecord> createAssignment({
    required int schoolDivId,
    required int subjectId,
    required String title,
    required String description,
    String? expiryDate,
    int maxGrade = 100,
    int passingGrade = 40,
    int? questionPaperId,
    int? documentId,
    String? link,
  }) async {
    final res = await _client.postJson('/api/v1/assignments', <String, dynamic>{
      'school_div_id': schoolDivId,
      'subject_id': subjectId,
      'title': title.trim(),
      'description': description.trim(),
      if (expiryDate != null && expiryDate.trim().isNotEmpty)
        'expiry_date': expiryDate.trim(),
      'max_grade': maxGrade,
      'passing_grade': passingGrade,
      if (questionPaperId != null) 'question_paper_id': questionPaperId,
      if (documentId != null) 'document_id': documentId,
      if (link != null && link.trim().isNotEmpty) 'link': link.trim(),
    });
    return AssignmentRecord.fromJson(res);
  }

  @override
  Future<StudentAssignmentSubmission> submitAssignment(
    int assignmentId, {
    String? submissionLink,
    int? documentId,
    int? studentId,
  }) async {
    final res = await _client
        .postJson('/api/v1/assignments/$assignmentId/submit', <String, dynamic>{
          if (submissionLink != null && submissionLink.trim().isNotEmpty)
            'submission_link': submissionLink.trim(),
          if (documentId != null) 'document_id': documentId,
          if (studentId != null) 'student_id': studentId,
        });
    return StudentAssignmentSubmission.fromJson(res);
  }

  @override
  Future<AssignmentSubmissionsBundle> listAssignmentSubmissions(
    int assignmentId,
  ) async {
    final res = await _client.getJson(
      '/api/v1/assignments/$assignmentId/submissions',
    );
    return AssignmentSubmissionsBundle.fromJson(res);
  }

  @override
  Future<RosterAssignmentSubmission> gradeAssignmentSubmission(
    int assignmentId,
    int submissionId, {
    required int marksObtained,
    int? maxMarks,
    String? gradeLabel,
    String? teacherFeedback,
    bool requestResubmission = false,
  }) async {
    final res = await _client.postJson(
      '/api/v1/assignments/$assignmentId/submissions/$submissionId/grade',
      <String, dynamic>{
        'marks_obtained': marksObtained,
        if (maxMarks != null) 'max_marks': maxMarks,
        if (gradeLabel != null && gradeLabel.trim().isNotEmpty)
          'grade_label': gradeLabel.trim(),
        if (teacherFeedback != null && teacherFeedback.trim().isNotEmpty)
          'teacher_feedback': teacherFeedback.trim(),
        'request_resubmission': requestResubmission,
      },
    );
    return RosterAssignmentSubmission.fromJson(res);
  }

  @override
  Future<List<SmileFeedbackSession>> listFeedback() async {
    final res = await _client.getJson('/api/v1/feedback');
    final raw = res['feedback'] as List<dynamic>? ?? const <dynamic>[];
    return <SmileFeedbackSession>[
      for (final item in raw)
        if (item is Map<String, dynamic>) SmileFeedbackSession.fromJson(item),
    ];
  }

  @override
  Future<SmileFeedbackSubmitResult> submitFeedback({
    required int feedbackId,
    required int smileRating,
    bool? understood,
    int? studentId,
  }) async {
    final res = await _client.postJson('/api/v1/feedback', <String, dynamic>{
      'feedback_id': feedbackId,
      'smile_rating': smileRating,
      'understood': understood ?? (smileRating >= 3),
      if (studentId != null) 'student_id': studentId,
    });
    return SmileFeedbackSubmitResult.fromJson(res);
  }

  @override
  Future<List<DoubtThreadModel>> listFeedbackDoubts(int feedbackId) async {
    final res = await _client.getJson('/api/v1/feedback/$feedbackId/doubts');
    final raw = res['doubts'] as List<dynamic>? ?? const <dynamic>[];
    return <DoubtThreadModel>[
      for (final item in raw)
        if (item is Map<String, dynamic>) DoubtThreadModel.fromJson(item),
    ];
  }

  @override
  Future<DoubtThreadModel> createFeedbackDoubt(
    int feedbackId, {
    int? feedbackDoubtChatId,
    String? title,
    String? description,
    required String message,
  }) async {
    final res = await _client
        .postJson('/api/v1/feedback/$feedbackId/doubts', <String, dynamic>{
          if (feedbackDoubtChatId != null)
            'feedback_doubt_chat_id': feedbackDoubtChatId,
          if (title != null && title.trim().isNotEmpty) 'title': title.trim(),
          if (description != null && description.trim().isNotEmpty)
            'description': description.trim(),
          'message': message.trim(),
        });
    return DoubtThreadModel.fromJson(res);
  }

  @override
  Future<DoubtThreadModel> resolveFeedbackDoubt(
    int feedbackId,
    int doubtId, {
    bool isResolved = true,
    String? teacherReply,
  }) async {
    final res = await _client.patchJson(
      '/api/v1/feedback/$feedbackId/doubts/$doubtId',
      <String, dynamic>{
        'is_resolved': isResolved,
        if (teacherReply != null && teacherReply.trim().isNotEmpty)
          'teacher_reply': teacherReply.trim(),
      },
    );
    return DoubtThreadModel.fromJson(res);
  }
}
