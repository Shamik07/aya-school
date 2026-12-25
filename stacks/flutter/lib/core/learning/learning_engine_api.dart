import 'learning_engine_models.dart';

/// Stage 2 Interactive Learning Engines & Smile-Rating Feedback client contract.
abstract interface class LearningEngineApi {
  // ---------------------------------------------------------------------------
  // S2.1 Quizzes & Leaderboard
  // ---------------------------------------------------------------------------

  Future<QuizListBundle> listQuizzes({int? subjectId, int? chapterId});

  Future<QuizDeckDetail> getQuiz(int quizId);

  Future<QuizDeckDetail> createQuiz({
    required int subjectId,
    required int chapterId,
    int? schoolDivId,
    required String title,
    String? description,
    int timeLimitSeconds = 120,
    bool isPublished = true,
    required List<QuizQuestionDraft> questions,
  });

  Future<QuizDeckDetail> updateQuiz(
    int quizId, {
    String? title,
    String? description,
    int? timeLimitSeconds,
    bool? isPublished,
    List<QuizQuestionDraft>? questions,
  });

  Future<void> deleteQuiz(int quizId);

  Future<QuizAttemptOutcome> submitQuizAttempt(
    int quizId, {
    List<QuizAnswerSubmission>? answers,
    String? selectedOption,
    int durationSeconds = 0,
  });

  Future<List<QuizLeaderboardRow>> getQuizLeaderboard({
    int? subjectId,
    int? chapterId,
    int? schoolDivId,
  });

  // ---------------------------------------------------------------------------
  // S2.2 Video Lectures & Timestamped Pop-Quizzes
  // ---------------------------------------------------------------------------

  Future<List<VideoLectureModel>> listVideoLectures({
    int? subjectId,
    int? chapterId,
    int? teacherId,
    bool mineOnly = false,
  });

  Future<VideoLectureModel> getVideoLecture(int lectureId);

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
  });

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
  });

  Future<void> deleteVideoLecture(int lectureId);

  Future<PopQuizAttemptOutcome> submitPopQuizAttempt(
    int lectureId, {
    required int popQuizId,
    required String selectedOption,
  });

  Future<List<VideoLeaderboardRow>> getVideoLeaderboard({
    int? videoLectureId,
    int? subjectId,
  });

  // ---------------------------------------------------------------------------
  // S2.3 3D Flip-Card Flashcards & Favorites
  // ---------------------------------------------------------------------------

  Future<List<FlashcardDeckCard>> listFlashcards({
    int? subjectId,
    int? chapterId,
    bool favoritesOnly = false,
  });

  Future<FlashcardDeckCard> createFlashcard({
    required int subjectId,
    required int chapterId,
    required String frontText,
    required String backText,
    String? hint,
  });

  Future<void> deleteFlashcard(int reviewId);

  Future<FlashcardFavoriteResult> toggleFlashcardFavorite(
    int reviewId, {
    bool? isFavorite,
  });

  // ---------------------------------------------------------------------------
  // S2.4 Playable Turn-Based Conversation Games
  // ---------------------------------------------------------------------------

  Future<ConversationGamesBundle> listConversationGames();

  Future<ConversationGameDetail> getConversationGame(int gameId);

  Future<ConversationGameSummary> createConversationGame({
    required String title,
  });

  Future<ConversationPromptItem> createConversationPrompt({
    required String word,
    String type = 'Vocabulary',
    String? hint,
    int? subjectId,
    int? chapterId,
  });

  Future<ConversationTurnOutcome> playConversationTurn(
    int gameId, {
    required String responseText,
  });

  Future<List<ConversationLeaderboardRow>> getConversationLeaderboard();

  // ---------------------------------------------------------------------------
  // S2.5 4-Tab Digital Library & Content CMS
  // ---------------------------------------------------------------------------

  Future<List<LibraryContentItem>> listLibraryItems({
    String? type,
    String? query,
    bool? kidFriendly,
  });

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
  });

  Future<LibraryContentItem> updateLibraryItem(
    int itemId, {
    required String type,
    String? title,
    String? description,
    String? author,
    String? url,
    bool? kidFriendly,
  });

  Future<void> deleteLibraryItem(int itemId, {required String type});

  // ---------------------------------------------------------------------------
  // S2.6 Live Classrooms (`LiveKit` + External) & Multi-Page Lesson Planner
  // ---------------------------------------------------------------------------

  Future<List<LiveClassroomSession>> listSessions();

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
  });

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
  });

  Future<LiveKitTokenBundle> mintLiveKitToken(int sessionId);

  Future<SessionChatFeed> listSessionMessages(int sessionId, {int? afterId});

  Future<SessionChatMessage> postSessionMessage(
    int sessionId, {
    required String message,
  });

  Future<List<LessonPlanDetailModel>> listLessonPlans({
    int? subjectId,
    int? chapterId,
  });

  Future<LessonPlanDetailModel> getLessonPlan(int planId);

  Future<LessonPlanDetailModel> createLessonPlan({
    required int subjectId,
    required int chapterId,
    required String title,
    bool isPublic = true,
    List<Map<String, dynamic>> pages = const <Map<String, dynamic>>[],
  });

  Future<LessonPlanDetailModel> updateLessonPlan(
    int planId, {
    String? title,
    bool? isPublic,
  });

  Future<void> deleteLessonPlan(int planId);

  Future<LessonPlanDetailModel> createLessonPlanPage(
    int planId, {
    int? pageNumber,
    String? pageTitle,
    required String text,
    String? imageLink,
    int? documentId,
  });

  Future<LessonPlanDetailModel> updateLessonPlanPage(
    int planId,
    int pageId, {
    int? pageNumber,
    String? pageTitle,
    String? text,
    String? imageLink,
  });

  Future<LessonPlanDetailModel> deleteLessonPlanPage(int planId, int pageId);

  Future<List<LearningAchievementModel>> listAchievements();

  // ---------------------------------------------------------------------------
  // S2.9 4-Tab Assignments & 5-Level Smile-Rating Feedback
  // ---------------------------------------------------------------------------

  Future<List<AssignmentRecord>> listAssignments();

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
  });

  Future<StudentAssignmentSubmission> submitAssignment(
    int assignmentId, {
    String? submissionLink,
    int? documentId,
    int? studentId,
  });

  Future<AssignmentSubmissionsBundle> listAssignmentSubmissions(
    int assignmentId,
  );

  Future<RosterAssignmentSubmission> gradeAssignmentSubmission(
    int assignmentId,
    int submissionId, {
    required int marksObtained,
    int? maxMarks,
    String? gradeLabel,
    String? teacherFeedback,
    bool requestResubmission = false,
  });

  Future<List<SmileFeedbackSession>> listFeedback();

  Future<SmileFeedbackSubmitResult> submitFeedback({
    required int feedbackId,
    required int smileRating,
    bool? understood,
    int? studentId,
  });

  Future<List<DoubtThreadModel>> listFeedbackDoubts(int feedbackId);

  Future<DoubtThreadModel> createFeedbackDoubt(
    int feedbackId, {
    int? feedbackDoubtChatId,
    String? title,
    String? description,
    required String message,
  });

  Future<DoubtThreadModel> resolveFeedbackDoubt(
    int feedbackId,
    int doubtId, {
    bool isResolved = true,
    String? teacherReply,
  });
}
