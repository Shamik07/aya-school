import 'dart:convert';

import '../api/api_exception.dart';
import '../auth/auth_api.dart';
import '../auth/session.dart';
import '../ops/ops_api.dart';
import 'learning_engine_api.dart';
import 'learning_engine_models.dart';

/// Deterministic, stateful Stage 2 mock aligned with `04_demo_stage2.sql` and `InteractiveLearningService.php`.
final class MockLearningEngineApi implements LearningEngineApi {
  MockLearningEngineApi({
    required AuthApi authApi,
    OpsApi? opsApi,
    this.latency = Duration.zero,
  }) : _authApi = authApi,
       _opsApi = opsApi {
    _seed();
  }

  final AuthApi _authApi;
  final OpsApi? _opsApi;
  final Duration latency;

  int _nextId = 500;

  static const Map<int, String> _subjectTitles = <int, String>{
    1: 'Mathematics',
    2: 'Science',
    3: 'English Literature',
  };

  static const Map<int, String> _chapterTitles = <int, String>{
    1: 'Fractions & Decimals',
    2: 'Forces & Motion',
    3: 'Storytelling & Inference',
  };

  static const Map<int, String> _divisionNames = <int, String>{
    1: '5-A',
    2: '6-A',
  };

  final List<_StoredQuiz> _quizzes = <_StoredQuiz>[];
  final Map<int, Map<int, int>> _quizPointsBySchoolAndStudent =
      <int, Map<int, int>>{};
  final Map<int, List<QuizRecentAttempt>> _quizAttemptsByQuiz =
      <int, List<QuizRecentAttempt>>{};

  final List<_StoredVideoLecture> _videos = <_StoredVideoLecture>[];
  final Map<String, PopQuizAttemptOutcome> _popQuizAttempts =
      <String, PopQuizAttemptOutcome>{};

  final List<_StoredFlashcard> _flashcards = <_StoredFlashcard>[];
  final Map<int, Set<int>> _flashcardFavoritesByPrime = <int, Set<int>>{};

  final List<_StoredConvGame> _convGames = <_StoredConvGame>[];
  final List<ConversationPromptItem> _convPrompts = <ConversationPromptItem>[];

  final List<_StoredLibraryItem> _library = <_StoredLibraryItem>[];

  final List<LiveClassroomSession> _sessions = <LiveClassroomSession>[];
  final Map<int, List<SessionChatMessage>> _sessionMessages =
      <int, List<SessionChatMessage>>{};

  final List<LessonPlanDetailModel> _lessonPlans = <LessonPlanDetailModel>[];
  final List<LearningAchievementModel> _achievements =
      <LearningAchievementModel>[];

  final List<AssignmentRecord> _assignments = <AssignmentRecord>[];
  final Map<int, List<RosterAssignmentSubmission>> _assignmentRoster =
      <int, List<RosterAssignmentSubmission>>{};

  final List<_StoredFeedback> _feedbacks = <_StoredFeedback>[];
  final Map<int, List<DoubtThreadModel>> _doubtsByFeedback =
      <int, List<DoubtThreadModel>>{};

  Future<void> _wait() async {
    if (latency > Duration.zero) {
      await Future<void>.delayed(latency);
    }
  }

  Session _requireSession() {
    final s = _authApi.currentSession;
    if (s == null) {
      throw const ApiException(
        statusCode: 401,
        code: 'unauthenticated',
        message: 'Sign in required.',
      );
    }
    return s;
  }

  Session _requireTeacherOrAdmin() {
    final s = _requireSession();
    if (!s.activeContext.role.canWriteAcademic) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Teacher or administrator role required.',
      );
    }
    return s;
  }

  int _schoolIdOf(Session s) => s.activeContext.schoolId ?? 1;
  int _primeIdOf(Session s) => s.activeContext.primeId ?? s.user.userId;

  String _subjectTitle(int subjectId) =>
      _subjectTitles[subjectId] ?? 'Subject #$subjectId';
  String _chapterTitle(int chapterId) =>
      _chapterTitles[chapterId] ?? 'Chapter #$chapterId';
  String _divName(int divId) => _divisionNames[divId] ?? 'Div #$divId';

  void _seed() {
    // 1. S2.1 Quizzes
    _quizzes.addAll(<_StoredQuiz>[
      _StoredQuiz(
        quizId: 1,
        schoolId: 1,
        subjectId: 1,
        subjectTitle: 'Mathematics',
        chapterId: 1,
        chapterTitle: 'Fractions & Decimals',
        schoolDivId: 1,
        title: 'Fractions & Decimals Speed Challenge',
        description:
            'Timed 3-question check on equivalent fractions and decimal conversions.',
        timeLimitSeconds: 90,
        isPublished: true,
        questions: const <QuizQuestionModel>[
          QuizQuestionModel(
            questionId: 1,
            quizId: 1,
            subjectId: 1,
            subjectTitle: 'Mathematics',
            chapterId: 1,
            chapterTitle: 'Fractions & Decimals',
            question: 'Which fraction is equivalent to 1/2?',
            options: <String, String>{
              'a': '2/4',
              'b': '2/3',
              'c': '3/4',
              'd': '1/4',
            },
            difficulty: 1,
            timeLimitSeconds: 30,
            points: 10,
            usedCount: 12,
            correctlyAnsweredCount: 10,
            correctChoice: 'a',
            explanation:
                'Multiplying numerator and denominator of 1/2 by 2 gives 2/4.',
          ),
          QuizQuestionModel(
            questionId: 2,
            quizId: 1,
            subjectId: 1,
            subjectTitle: 'Mathematics',
            chapterId: 1,
            chapterTitle: 'Fractions & Decimals',
            question: 'Convert 0.75 into its simplest fraction form.',
            options: <String, String>{
              'a': '1/4',
              'b': '3/4',
              'c': '7/5',
              'd': '2/5',
            },
            difficulty: 1,
            timeLimitSeconds: 30,
            points: 10,
            usedCount: 9,
            correctlyAnsweredCount: 8,
            correctChoice: 'b',
            explanation:
                '0.75 = 75/100; dividing top and bottom by 25 simplifies to 3/4.',
          ),
          QuizQuestionModel(
            questionId: 4,
            quizId: 1,
            subjectId: 1,
            subjectTitle: 'Mathematics',
            chapterId: 1,
            chapterTitle: 'Fractions & Decimals',
            question: 'Which decimal is equal to 3/5?',
            options: <String, String>{
              'a': '0.35',
              'b': '0.53',
              'c': '0.60',
              'd': '0.65',
            },
            difficulty: 2,
            timeLimitSeconds: 30,
            points: 10,
            usedCount: 6,
            correctlyAnsweredCount: 5,
            correctChoice: 'c',
            explanation: '3/5 = 6/10 = 0.60.',
          ),
        ],
      ),
      _StoredQuiz(
        quizId: 2,
        schoolId: 1,
        subjectId: 3,
        subjectTitle: 'English Literature',
        chapterId: 3,
        chapterTitle: 'Storytelling & Inference',
        schoolDivId: 1,
        title: 'Storytelling & Inference Sprint',
        description: 'Reading comprehension and vocabulary in context.',
        timeLimitSeconds: 60,
        isPublished: true,
        questions: const <QuizQuestionModel>[
          QuizQuestionModel(
            questionId: 5,
            quizId: 2,
            subjectId: 3,
            subjectTitle: 'English Literature',
            chapterId: 3,
            chapterTitle: 'Storytelling & Inference',
            question:
                'What is the turning point of highest tension in a narrative called?',
            options: <String, String>{
              'a': 'Exposition',
              'b': 'Climax',
              'c': 'Prologue',
              'd': 'Glossary',
            },
            difficulty: 1,
            timeLimitSeconds: 30,
            points: 10,
            correctChoice: 'b',
            explanation:
                'The climax is the peak turning point of conflict in a story arc.',
          ),
          QuizQuestionModel(
            questionId: 6,
            quizId: 2,
            subjectId: 3,
            subjectTitle: 'English Literature',
            chapterId: 3,
            chapterTitle: 'Storytelling & Inference',
            question:
                'Drawing a conclusion from clues rather than direct statements is called:',
            options: <String, String>{
              'a': 'Inference',
              'b': 'Alliteration',
              'c': 'Dictation',
              'd': 'Summary',
            },
            difficulty: 2,
            timeLimitSeconds: 30,
            points: 10,
            correctChoice: 'a',
            explanation:
                'Readers infer unstated meaning by combining textual evidence and reasoning.',
          ),
        ],
      ),
      _StoredQuiz(
        quizId: 3,
        schoolId: 2,
        subjectId: 2,
        subjectTitle: 'Science',
        chapterId: 2,
        chapterTitle: 'Forces & Motion',
        schoolDivId: 2,
        title: 'Forces & Friction Check',
        description: 'Riverbend Grade 6 physics quiz.',
        timeLimitSeconds: 60,
        isPublished: true,
        questions: const <QuizQuestionModel>[
          QuizQuestionModel(
            questionId: 3,
            quizId: 3,
            subjectId: 2,
            subjectTitle: 'Science',
            chapterId: 2,
            chapterTitle: 'Forces & Motion',
            question: 'How does friction act relative to sliding motion?',
            options: <String, String>{
              'a': 'Opposes relative motion',
              'b': 'Accelerates sliding',
              'c': 'Acts vertically upward',
              'd': 'Removes mass',
            },
            difficulty: 1,
            timeLimitSeconds: 30,
            points: 10,
            correctChoice: 'a',
            explanation:
                'Friction acts parallel to surfaces in contact and opposes relative motion.',
          ),
        ],
      ),
    ]);
    _quizPointsBySchoolAndStudent[1] = <int, int>{1001: 120, 1002: 90};
    _quizPointsBySchoolAndStudent[2] = <int, int>{2001: 80};

    // 2. S2.2 Video Lectures + Pop-Quizzes
    _videos.addAll(<_StoredVideoLecture>[
      _StoredVideoLecture(
        createdByPrimeId: 104,
        lecture: const VideoLectureModel(
          videoLectureId: 1,
          schoolId: 1,
          subjectId: 1,
          subjectTitle: 'Mathematics',
          chapterId: 1,
          chapterTitle: 'Fractions & Decimals',
          schoolDivId: 1,
          teacherId: 3001,
          teacherName: 'Kabir Sharma',
          title: 'Visualizing Equivalent Fractions & Number Lines',
          description:
              'Interactive lesson pausing at 45s and 150s for quick comprehension checks.',
          sourceType: 'youtube',
          youtubeVideoId: 'M7lc1UVf-VE',
          videoUrl: 'https://www.youtube-nocookie.com/embed/M7lc1UVf-VE',
          durationSeconds: 360,
          isPublished: true,
          checkpoints: <VideoPopQuizCheckpoint>[
            VideoPopQuizCheckpoint(
              popQuizId: 1,
              checkpointSeconds: 45,
              question:
                  'If a fraction bar is split into 8 equal parts and 4 are shaded, which simpler fraction matches it?',
              options: <String, String>{
                'a': '1/3',
                'b': '1/2',
                'c': '3/4',
                'd': '2/5',
              },
              points: 10,
              correctOption: 'b',
              explanation:
                  '4 out of 8 equal parts covers exactly half (1/2) of the bar.',
            ),
            VideoPopQuizCheckpoint(
              popQuizId: 2,
              checkpointSeconds: 150,
              question: 'Where does 3/4 sit on a 0-to-1 number line?',
              options: <String, String>{
                'a': 'Halfway between 0 and 1/2',
                'b': 'At 0.25',
                'c': 'Halfway between 1/2 and 1',
                'd': 'Past 1',
              },
              points: 15,
              correctOption: 'c',
              explanation:
                  '3/4 equals 0.75, directly midway between 1/2 (0.50) and 1 (1.00).',
            ),
          ],
        ),
      ),
      _StoredVideoLecture(
        createdByPrimeId: 114,
        lecture: const VideoLectureModel(
          videoLectureId: 2,
          schoolId: 1,
          subjectId: 3,
          subjectTitle: 'English Literature',
          chapterId: 3,
          chapterTitle: 'Storytelling & Inference',
          schoolDivId: 1,
          teacherId: 3011,
          teacherName: 'Riya Deshmukh',
          title: 'Finding Story Clues & Making Inferences',
          description:
              'Guided reading walkthrough with mid-video inference pop-quiz.',
          sourceType: 'youtube',
          youtubeVideoId: 'aqz-KE-bpKQ',
          videoUrl: 'https://www.youtube-nocookie.com/embed/aqz-KE-bpKQ',
          durationSeconds: 300,
          isPublished: true,
          checkpoints: <VideoPopQuizCheckpoint>[
            VideoPopQuizCheckpoint(
              popQuizId: 3,
              checkpointSeconds: 90,
              question:
                  'When a character packs an umbrella after glancing out the window, we can infer:',
              options: <String, String>{
                'a': 'It is midnight',
                'b': 'Rain is likely',
                'c': 'Summer vacation started',
                'd': 'The umbrella is broken',
              },
              points: 10,
              correctOption: 'b',
              explanation:
                  'Packing an umbrella after checking the sky implies expected rain.',
            ),
          ],
        ),
      ),
      _StoredVideoLecture(
        createdByPrimeId: 202,
        lecture: const VideoLectureModel(
          videoLectureId: 3,
          schoolId: 2,
          subjectId: 2,
          subjectTitle: 'Science',
          chapterId: 2,
          chapterTitle: 'Forces & Motion',
          schoolDivId: 2,
          teacherId: 3002,
          teacherName: 'Ananya Rao',
          title: 'Riverbend Lab: Measuring Friction',
          description: 'Grade 6 physics experiment walkthrough.',
          sourceType: 'youtube',
          youtubeVideoId: 'M7lc1UVf-VE',
          videoUrl: 'https://www.youtube-nocookie.com/embed/M7lc1UVf-VE',
          durationSeconds: 240,
          isPublished: true,
          checkpoints: <VideoPopQuizCheckpoint>[],
        ),
      ),
    ]);

    // 3. S2.3 3D Flashcards
    _flashcards.addAll(<_StoredFlashcard>[
      const _StoredFlashcard(
        schoolId: 1,
        card: FlashcardDeckCard(
          reviewId: 1,
          subjectId: 1,
          subjectTitle: 'Mathematics',
          chapterId: 1,
          chapterTitle: 'Fractions & Decimals',
          frontText: 'What is a proper fraction?',
          backText:
              'A fraction whose numerator is strictly less than its denominator (for example, 3/4).',
          hint:
              'Compare the top number (numerator) to the bottom number (denominator).',
          favCount: 1,
        ),
      ),
      const _StoredFlashcard(
        schoolId: 1,
        card: FlashcardDeckCard(
          reviewId: 3,
          subjectId: 1,
          subjectTitle: 'Mathematics',
          chapterId: 1,
          chapterTitle: 'Fractions & Decimals',
          frontText: 'How do you convert a fraction to a percentage?',
          backText:
              'Divide the numerator by the denominator and multiply by 100.',
          hint: 'Percent means per hundred.',
          favCount: 0,
        ),
      ),
      const _StoredFlashcard(
        schoolId: 1,
        card: FlashcardDeckCard(
          reviewId: 4,
          subjectId: 3,
          subjectTitle: 'English Literature',
          chapterId: 3,
          chapterTitle: 'Storytelling & Inference',
          frontText:
              'What is the difference between a protagonist and an antagonist?',
          backText:
              'The protagonist is the central character driving the story; the antagonist opposes their goal.',
          hint: 'Focus on who drives vs resists the main goal.',
          favCount: 0,
        ),
      ),
      const _StoredFlashcard(
        schoolId: 2,
        card: FlashcardDeckCard(
          reviewId: 2,
          subjectId: 2,
          subjectTitle: 'Science',
          chapterId: 2,
          chapterTitle: 'Forces & Motion',
          frontText: 'State Newton’s First Law of Motion.',
          backText:
              'An object remains at rest or uniform straight-line motion unless acted upon by a net external force.',
          hint: 'Think about inertia when net external force is zero.',
          favCount: 0,
        ),
      ),
    ]);
    _flashcardFavoritesByPrime[104] = <int>{1};

    // 4. S2.4 Conversation Games
    _convPrompts.addAll(const <ConversationPromptItem>[
      ConversationPromptItem(
        conversationQuestionId: 1,
        schoolId: 1,
        subjectId: 1,
        chapterId: 1,
        type: 'Mathematics',
        word: 'Numerator',
        hint:
            'Use it in a sentence explaining how many parts of a pizza slice you have.',
        usedCount: 2,
      ),
      ConversationPromptItem(
        conversationQuestionId: 2,
        schoolId: 1,
        subjectId: 1,
        chapterId: 1,
        type: 'Mathematics',
        word: 'Denominator',
        hint: 'Explain how many equal slices the whole cake was divided into.',
        usedCount: 1,
      ),
      ConversationPromptItem(
        conversationQuestionId: 3,
        schoolId: 1,
        subjectId: 1,
        chapterId: 1,
        type: 'Mathematics',
        word: 'Equivalent',
        hint:
            'Describe two fractions that look different but represent the exact same amount.',
        usedCount: 1,
      ),
      ConversationPromptItem(
        conversationQuestionId: 4,
        schoolId: 1,
        subjectId: 3,
        chapterId: 3,
        type: 'English Literature',
        word: 'Foreshadowing',
        hint:
            'Give an example of a subtle story clue hinting at what happens later.',
        usedCount: 0,
      ),
    ]);
    _convGames.add(
      _StoredConvGame(
        conversationGameId: 1,
        schoolId: 1,
        title: 'Math Vocabulary Warmup',
        isClosed: false,
        players: <ConversationGamePlayer>[
          const ConversationGamePlayer(
            conversationPlayerId: 1,
            primeId: 104,
            role: 'teacher',
            fullName: 'Kabir Sharma',
            points: 20,
            isCreator: true,
          ),
          const ConversationGamePlayer(
            conversationPlayerId: 2,
            primeId: 101,
            role: 'student',
            fullName: 'Asha Patel',
            points: 15,
            isCreator: false,
          ),
        ],
        activeTurn: const ConversationActiveTurn(
          conversationWordId: 2,
          conversationQuestionId: 3,
          type: 'Mathematics',
          word: 'Equivalent',
          hint:
              'Describe two fractions that look different but represent the exact same amount.',
          activePlayerId: 2,
          activePrimeId: 101,
          activePlayerName: 'Asha Patel',
          opponentPlayerId: 1,
        ),
        turnHistory: <ConversationTurnHistoryEntry>[
          const ConversationTurnHistoryEntry(
            conversationWordId: 1,
            conversationQuestionId: 1,
            type: 'Mathematics',
            word: 'Numerator',
            hint:
                'Use it in a sentence explaining how many parts of a pizza slice you have.',
            playerId: 2,
            playerPrimeId: 101,
            playerName: 'Asha Patel',
            responseText:
                'In 3/4, the numerator 3 tells us three slices are shaded.',
            pointsAwarded: 15,
            playedAt: '2026-01-06T09:20:00Z',
          ),
        ],
      ),
    );

    // 5. S2.5 4-Tab Digital Library & Content CMS
    _library.addAll(<_StoredLibraryItem>[
      const _StoredLibraryItem(
        schoolId: 1,
        item: LibraryContentItem(
          itemId: 1,
          type: 'book',
          subjectId: 1,
          subjectTitle: 'Mathematics',
          title: 'Elementary Number Sense',
          description: 'Illustrated guide to fractions, ratios, and decimals.',
          author: 'N. K. Verma',
          url: 'https://aya.example.test/library/number-sense.pdf',
          meta: '140 pages',
          kidFriendly: true,
        ),
      ),
      const _StoredLibraryItem(
        schoolId: 1,
        item: LibraryContentItem(
          itemId: 3,
          type: 'book',
          subjectId: 1,
          subjectTitle: 'Mathematics',
          title: 'Upper-Middle Algebraic Proofs Reference',
          description:
              'Formal deductive proof exercises for senior middle schoolers.',
          author: 'Prof. A. Deshpande',
          url: 'https://aya.example.test/library/algebraic-proofs.pdf',
          meta: '128 pages',
          kidFriendly: false,
        ),
      ),
      const _StoredLibraryItem(
        schoolId: 1,
        item: LibraryContentItem(
          itemId: 2,
          type: 'video',
          subjectId: 1,
          subjectTitle: 'Mathematics',
          title: 'Visualizing Equivalent Fractions',
          description: 'Animated walkthrough using fraction bars.',
          author: 'Aya Studio',
          url: 'https://aya.example.test/library/fractions-video',
          meta: '08:40',
          kidFriendly: true,
        ),
      ),
      const _StoredLibraryItem(
        schoolId: 1,
        item: LibraryContentItem(
          itemId: 4,
          type: 'app',
          subjectId: 3,
          subjectTitle: 'English Literature',
          title: 'Phonics Sound Board',
          description:
              'Tap letters to hear phonics and build three-letter words.',
          author: 'Aya Kids Lab',
          url: 'https://aya.example.test/library/phonics-board',
          meta: 'Rating 4.9',
          kidFriendly: true,
        ),
      ),
      const _StoredLibraryItem(
        schoolId: 1,
        item: LibraryContentItem(
          itemId: 5,
          type: 'game',
          subjectId: 1,
          subjectTitle: 'Mathematics',
          title: 'Number Rocket Puzzle',
          description: 'Count, match shapes, and launch friendly rockets.',
          author: 'Aya Kids Lab',
          url: 'https://aya.example.test/library/number-rocket',
          meta: 'Rating 4.8',
          kidFriendly: true,
        ),
      ),
    ]);

    // 6. S2.6 Live Classrooms & Multi-Page Lesson Planner
    _sessions.addAll(const <LiveClassroomSession>[
      LiveClassroomSession(
        sessionId: 1,
        schoolId: 1,
        schoolDivId: 1,
        divName: '5-A',
        subjectId: 1,
        subjectTitle: 'Mathematics',
        chapterId: 1,
        chapterTitle: 'Fractions & Decimals',
        sessionDate: '2026-12-20',
        sessionNumber: 1,
        title: 'Equivalent Fractions',
        description: 'Visualizing fractions with number lines and area grids.',
        meetingProvider: 'livekit',
        livekitRoomName: 'aya-s1-div1-ses1',
        externalMeetingUrl: 'https://meet.jit.si/aya-demo-s1-div1-fractions',
        isLive: true,
        chatActive: true,
        isClosed: false,
        messageCount: 2,
      ),
      LiveClassroomSession(
        sessionId: 3,
        schoolId: 1,
        schoolDivId: 1,
        divName: '5-A',
        subjectId: 3,
        subjectTitle: 'English Literature',
        chapterId: 3,
        chapterTitle: 'Storytelling & Inference',
        sessionDate: '2026-12-20',
        sessionNumber: 2,
        title: 'Storytelling & Reading Fluency Workshop',
        description: 'Live reading circle with interactive Q&A.',
        meetingProvider: 'external_meet',
        livekitRoomName: 'aya-s1-div1-ses3',
        externalMeetingUrl: 'https://meet.google.com/aya-demo-eng',
        isLive: false,
        chatActive: false,
        isClosed: false,
        messageCount: 0,
      ),
    ]);
    _sessionMessages[1] = <SessionChatMessage>[
      const SessionChatMessage(
        messageId: 1,
        sessionId: 1,
        message:
            'Welcome to Live Math! Open your fraction strip sheet to Page 1.',
        senderPrimeId: 104,
        senderRole: 'teacher',
        senderName: 'Kabir Sharma',
        createdAt: '2026-12-20T08:31:15Z',
      ),
      const SessionChatMessage(
        messageId: 2,
        sessionId: 1,
        message: 'Ready sir! Sharing my number line sketch.',
        senderPrimeId: 101,
        senderRole: 'student',
        senderName: 'Asha Patel',
        createdAt: '2026-12-20T08:32:10Z',
      ),
    ];

    _lessonPlans.addAll(const <LessonPlanDetailModel>[
      LessonPlanDetailModel(
        lessonPlanId: 1,
        schoolId: 1,
        title: 'Equivalent Fractions Visual Models',
        subjectId: 1,
        subjectTitle: 'Mathematics',
        chapterId: 1,
        chapterTitle: 'Fractions & Decimals',
        isPublic: true,
        pages: <LessonPlanPageModel>[
          LessonPlanPageModel(
            lessonPlanPageId: 1,
            pageNumber: 1,
            pageTitle: 'Page 1: Concrete Paper-Strip Folding Warmup',
            text:
                'Fold a paper strip into halves, fourths, and eighths to compare shaded area equivalence.',
          ),
          LessonPlanPageModel(
            lessonPlanPageId: 3,
            pageNumber: 2,
            pageTitle: 'Page 2: Number Line Placement Guided Practice',
            text:
                'Plot 1/4, 2/4, 3/4, and 4/4 on a meter stick; highlight equivalence at 1/2 = 2/4 = 4/8.',
          ),
          LessonPlanPageModel(
            lessonPlanPageId: 4,
            pageNumber: 3,
            pageTitle: 'Page 3: Exit Ticket & Common Denominator Challenge',
            text:
                'Students complete 3 exit problems comparing 2/3 and 3/5 using a 15-cell area grid.',
          ),
        ],
      ),
      LessonPlanDetailModel(
        lessonPlanId: 2,
        schoolId: 2,
        title: 'Friction & Surface Texture Inquiry',
        subjectId: 2,
        subjectTitle: 'Science',
        chapterId: 2,
        chapterTitle: 'Forces & Motion',
        isPublic: true,
        pages: <LessonPlanPageModel>[
          LessonPlanPageModel(
            lessonPlanPageId: 2,
            pageNumber: 1,
            pageTitle: 'Page 1: Spring Scale Friction Lab',
            text:
                'Measure pull force across wood, sandpaper, and glass benches.',
          ),
        ],
      ),
    ]);

    _achievements.addAll(const <LearningAchievementModel>[
      LearningAchievementModel(
        achievementId: 1,
        schoolId: 1,
        type: 'academic',
        title: 'Fraction Master',
        description: 'Scored 90%+ across Unit 1 Mathematics quizzes.',
        points: 50,
        abb: 'FM',
        studentId: 1001,
        studentName: 'Asha Patel',
      ),
      LearningAchievementModel(
        achievementId: 2,
        schoolId: 1,
        type: 'participation',
        title: 'Curious Questioner',
        description: 'Contributed thoughtful examples in Conversation Games.',
        points: 30,
        abb: 'CQ',
        studentId: 1001,
        studentName: 'Asha Patel',
      ),
    ]);

    // 7. S2.9 4-Tab Assignments & Smile-Rating Feedback
    _assignments.addAll(const <AssignmentRecord>[
      AssignmentRecord(
        assignmentId: 1,
        schoolId: 1,
        schoolClassId: 1,
        schoolDivId: 1,
        divName: '5-A',
        subjectId: 1,
        subjectTitle: 'Mathematics',
        title: 'Fractions Worksheet A',
        description: 'Solve exercises 1 to 10 on equivalent fractions.',
        questionPaperId: 1,
        maxGrade: 100,
        passingGrade: 40,
        expiryDate: '2027-01-15T00:00:00Z',
      ),
      AssignmentRecord(
        assignmentId: 2,
        schoolId: 1,
        schoolClassId: 1,
        schoolDivId: 1,
        divName: '5-A',
        subjectId: 3,
        subjectTitle: 'English Literature',
        title: 'Story Clues & Inference Journal',
        description:
            'Identify three inference clues from Chapter 3 with supporting quotes.',
        maxGrade: 50,
        passingGrade: 20,
        expiryDate: '2027-01-18T00:00:00Z',
        submission: StudentAssignmentSubmission(
          assignmentResultId: 101,
          completed: true,
          checked: false,
          maxMarks: 50,
          submissionLink:
              'https://aya.example.test/submissions/asha-inference-journal.pdf',
          submissionDocumentId: 2,
        ),
      ),
      AssignmentRecord(
        assignmentId: 3,
        schoolId: 1,
        schoolClassId: 1,
        schoolDivId: 1,
        divName: '5-A',
        subjectId: 1,
        subjectTitle: 'Mathematics',
        title: 'Number Line Mastery Check',
        description: 'Plot benchmark fractions and decimals from 0 to 2.',
        maxGrade: 100,
        passingGrade: 40,
        expiryDate: '2027-01-10T00:00:00Z',
        submission: StudentAssignmentSubmission(
          assignmentResultId: 102,
          completed: true,
          checked: true,
          marksObtained: 92,
          maxMarks: 100,
          gradeLabel: 'A+',
          teacherComment: 'Clear visual benchmarks on every problem.',
          submissionLink:
              'https://aya.example.test/submissions/asha-number-line.pdf',
        ),
      ),
    ]);

    _assignmentRoster[1] = <RosterAssignmentSubmission>[
      const RosterAssignmentSubmission(
        submissionId: null,
        assignmentId: 1,
        studentId: 1001,
        studentName: 'Asha Patel',
        rollNumber: 1,
        status: 'not_submitted',
        completed: false,
        checked: false,
        maxMarks: 100,
      ),
      const RosterAssignmentSubmission(
        submissionId: 2,
        assignmentId: 1,
        studentId: 1002,
        studentName: 'Rohan Patel',
        rollNumber: 2,
        status: 'submitted',
        completed: true,
        checked: false,
        maxMarks: 100,
        submissionLink:
            'https://aya.example.test/submissions/rohan-fractions.pdf',
        submissionDocumentId: 21,
      ),
    ];
    _assignmentRoster[2] = <RosterAssignmentSubmission>[
      const RosterAssignmentSubmission(
        submissionId: 101,
        assignmentId: 2,
        studentId: 1001,
        studentName: 'Asha Patel',
        rollNumber: 1,
        status: 'submitted',
        completed: true,
        checked: false,
        maxMarks: 50,
        submissionLink:
            'https://aya.example.test/submissions/asha-inference-journal.pdf',
        submissionDocumentId: 2,
      ),
    ];
    _assignmentRoster[3] = <RosterAssignmentSubmission>[
      const RosterAssignmentSubmission(
        submissionId: 102,
        assignmentId: 3,
        studentId: 1001,
        studentName: 'Asha Patel',
        rollNumber: 1,
        status: 'graded',
        completed: true,
        checked: true,
        marksObtained: 92,
        maxMarks: 100,
        gradeLabel: 'A+',
        rank: 1,
        teacherFeedback: 'Clear visual benchmarks on every problem.',
        submissionLink:
            'https://aya.example.test/submissions/asha-number-line.pdf',
      ),
    ];

    _feedbacks.addAll(<_StoredFeedback>[
      _StoredFeedback(
        session: const SmileFeedbackSession(
          feedbackId: 1,
          schoolId: 1,
          schoolClassId: 1,
          schoolDivId: 1,
          divName: '5-A',
          subjectId: 1,
          subjectTitle: 'Mathematics',
          sessionId: 1,
          sessionTitle: 'Equivalent Fractions',
          teacherId: 3001,
          teacherName: 'Kabir Sharma',
          isLive: true,
          isExpired: false,
          feedbackDate: '2026-12-20',
          hasVoted: false,
          results: SmileFeedbackResults(
            maxValidVotes: 3,
            validYes: 2,
            validNo: 0,
            totalVotes: 2,
            totalYes: 2,
            totalNo: 0,
            avgSmileRating: 4.5,
            explicitDistribution: <int, int>{1: 0, 2: 0, 3: 0, 4: 1, 5: 1},
          ),
        ),
        ratingsByPrime: <int, int>{},
      ),
      _StoredFeedback(
        session: const SmileFeedbackSession(
          feedbackId: 3,
          schoolId: 1,
          schoolClassId: 1,
          schoolDivId: 1,
          divName: '5-A',
          subjectId: 3,
          subjectTitle: 'English Literature',
          sessionId: 3,
          sessionTitle: 'Storytelling & Reading Fluency Workshop',
          teacherId: 3011,
          teacherName: 'Riya Deshmukh',
          isLive: true,
          isExpired: false,
          feedbackDate: '2026-12-20',
          hasVoted: false,
          results: SmileFeedbackResults(
            maxValidVotes: 3,
            validYes: 1,
            validNo: 1,
            totalVotes: 2,
            totalYes: 1,
            totalNo: 1,
            avgSmileRating: 3.5,
            explicitDistribution: <int, int>{1: 0, 2: 1, 3: 0, 4: 0, 5: 1},
          ),
        ),
        ratingsByPrime: <int, int>{},
      ),
    ]);

    _doubtsByFeedback[1] = <DoubtThreadModel>[
      const DoubtThreadModel(
        feedbackDoubtChatId: 1,
        feedbackId: 1,
        title: 'Fraction simplification step',
        description: 'Should we always divide by the HCF?',
        lastMessage: 'Should we always divide by the HCF?',
        totalMessageCount: 1,
        isClosed: false,
        isResolved: false,
        messages: <DoubtChatMessageModel>[
          DoubtChatMessageModel(
            messageId: 1,
            message: 'Should we always divide by the HCF?',
            senderPrimeId: 101,
            senderRole: 'student',
            senderName: 'Asha Patel',
          ),
        ],
      ),
    ];
  }

  // ===========================================================================
  // S2.1 Quizzes
  // ===========================================================================

  @override
  Future<QuizListBundle> listQuizzes({int? subjectId, int? chapterId}) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final hideUnpublished = s.activeContext.role.isStudentOrGuardian;

    final filtered =
        _quizzes.where((q) {
          if (q.schoolId != sid) return false;
          if (hideUnpublished && !q.isPublished) return false;
          if (subjectId != null && q.subjectId != subjectId) return false;
          if (chapterId != null && q.chapterId != chapterId) return false;
          return true;
        }).toList();

    final summaries = <QuizDeckSummary>[
      for (final q in filtered) q.toSummary(),
    ];
    final questions = <QuizQuestionModel>[
      for (final q in filtered) ...q.questions,
    ];
    final lb = await getQuizLeaderboard(
      subjectId: subjectId,
      chapterId: chapterId,
    );

    return QuizListBundle(
      schoolId: sid,
      quizzes: summaries,
      questions: questions,
      leaderboard: lb,
    );
  }

  @override
  Future<QuizDeckDetail> getQuiz(int quizId) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final found =
        _quizzes
            .where((q) => q.quizId == quizId && q.schoolId == sid)
            .firstOrNull;
    if (found == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Quiz not found.',
      );
    }
    return QuizDeckDetail(
      summary: found.toSummary(),
      questions: List<QuizQuestionModel>.of(found.questions),
      recentAttempts: List<QuizRecentAttempt>.of(
        _quizAttemptsByQuiz[quizId] ?? const <QuizRecentAttempt>[],
      ),
    );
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
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final qid = _nextId++;
    final subTitle = _subjectTitle(subjectId);
    final chapTitle = _chapterTitle(chapterId);

    final builtQuestions = <QuizQuestionModel>[
      for (final draft in questions)
        QuizQuestionModel(
          questionId: _nextId++,
          quizId: qid,
          subjectId: subjectId,
          subjectTitle: subTitle,
          chapterId: chapterId,
          chapterTitle: chapTitle,
          question: draft.question.trim(),
          options: <String, String>{
            'a': (draft.options['a'] ?? '').trim(),
            'b': (draft.options['b'] ?? '').trim(),
            'c': (draft.options['c'] ?? '').trim(),
            'd': (draft.options['d'] ?? '').trim(),
          },
          difficulty: draft.difficulty,
          timeLimitSeconds: draft.timeLimitSeconds,
          points: draft.points,
          correctChoice: draft.correctChoice.trim().toLowerCase(),
          explanation: draft.explanation?.trim(),
        ),
    ];

    final stored = _StoredQuiz(
      quizId: qid,
      schoolId: sid,
      subjectId: subjectId,
      subjectTitle: subTitle,
      chapterId: chapterId,
      chapterTitle: chapTitle,
      schoolDivId: schoolDivId ?? 1,
      title: title.trim(),
      description: (description ?? '').trim(),
      timeLimitSeconds: timeLimitSeconds,
      isPublished: isPublished,
      questions: builtQuestions,
    );
    _quizzes.insert(0, stored);
    return QuizDeckDetail(
      summary: stored.toSummary(),
      questions: builtQuestions,
    );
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
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final idx = _quizzes.indexWhere(
      (q) => q.quizId == quizId && q.schoolId == sid,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Quiz not found.',
      );
    }
    final old = _quizzes[idx];
    final nextQuestions =
        questions == null
            ? old.questions
            : <QuizQuestionModel>[
              for (final draft in questions)
                QuizQuestionModel(
                  questionId: _nextId++,
                  quizId: quizId,
                  subjectId: old.subjectId,
                  subjectTitle: old.subjectTitle,
                  chapterId: old.chapterId,
                  chapterTitle: old.chapterTitle,
                  question: draft.question.trim(),
                  options: <String, String>{
                    'a': (draft.options['a'] ?? '').trim(),
                    'b': (draft.options['b'] ?? '').trim(),
                    'c': (draft.options['c'] ?? '').trim(),
                    'd': (draft.options['d'] ?? '').trim(),
                  },
                  difficulty: draft.difficulty,
                  timeLimitSeconds: draft.timeLimitSeconds,
                  points: draft.points,
                  correctChoice: draft.correctChoice.trim().toLowerCase(),
                  explanation: draft.explanation?.trim(),
                ),
            ];
    final updated = _StoredQuiz(
      quizId: old.quizId,
      schoolId: old.schoolId,
      subjectId: old.subjectId,
      subjectTitle: old.subjectTitle,
      chapterId: old.chapterId,
      chapterTitle: old.chapterTitle,
      schoolDivId: old.schoolDivId,
      title: title != null ? title.trim() : old.title,
      description: description != null ? description.trim() : old.description,
      timeLimitSeconds: timeLimitSeconds ?? old.timeLimitSeconds,
      isPublished: isPublished ?? old.isPublished,
      questions: nextQuestions,
    );
    _quizzes[idx] = updated;
    return QuizDeckDetail(
      summary: updated.toSummary(),
      questions: updated.questions,
    );
  }

  @override
  Future<void> deleteQuiz(int quizId) async {
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    _quizzes.removeWhere((q) => q.quizId == quizId && q.schoolId == sid);
  }

  @override
  Future<QuizAttemptOutcome> submitQuizAttempt(
    int quizId, {
    List<QuizAnswerSubmission>? answers,
    String? selectedOption,
    int durationSeconds = 0,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final studentId = s.activeContext.studentId ?? 1001;

    if (answers == null || answers.isEmpty) {
      // Single-question compatibility path
      QuizQuestionModel? targetQ;
      for (final qz in _quizzes.where((q) => q.schoolId == sid)) {
        for (final q in qz.questions) {
          if (q.questionId == quizId) {
            targetQ = q;
            break;
          }
        }
      }
      if (targetQ == null) {
        throw const ApiException(
          statusCode: 404,
          code: 'not_found',
          message: 'Question not found.',
        );
      }
      final sel = (selectedOption ?? 'a').trim().toLowerCase();
      final corr = (targetQ.correctChoice ?? 'a').toLowerCase();
      final isCorrect = sel == corr;
      final awarded = isCorrect ? targetQ.points : 0;
      final schoolLb = _quizPointsBySchoolAndStudent.putIfAbsent(
        sid,
        () => <int, int>{},
      );
      if (awarded > 0) {
        schoolLb[studentId] = (schoolLb[studentId] ?? 0) + awarded;
      }
      return QuizAttemptOutcome(
        attemptId: _nextId++,
        quizId: targetQ.quizId,
        quizDatabaseId: targetQ.questionId,
        scorePoints: awarded,
        maxPoints: targetQ.points,
        correctCount: isCorrect ? 1 : 0,
        totalQuestions: 1,
        percentage: isCorrect ? 100 : 0,
        durationSeconds: durationSeconds,
        leaderboardPoints: schoolLb[studentId],
        breakdown: <QuizQuestionBreakdown>[
          QuizQuestionBreakdown(
            questionId: targetQ.questionId,
            question: targetQ.question,
            selectedChoice: sel,
            correctChoice: corr,
            isCorrect: isCorrect,
            pointsAwarded: awarded,
            maxPoints: targetQ.points,
            explanation: targetQ.explanation,
          ),
        ],
      );
    }

    final quiz =
        _quizzes
            .where((q) => q.quizId == quizId && q.schoolId == sid)
            .firstOrNull;
    if (quiz == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Quiz deck not found.',
      );
    }

    final answerMap = <int, String>{
      for (final ans in answers)
        ans.questionId: ans.selectedChoice.trim().toLowerCase(),
    };

    var scorePoints = 0;
    var maxPoints = 0;
    var correctCount = 0;
    final breakdown = <QuizQuestionBreakdown>[];

    for (final q in quiz.questions) {
      maxPoints += q.points;
      final corr = (q.correctChoice ?? 'a').toLowerCase();
      final sel = answerMap[q.questionId];
      final isCor = sel != null && sel == corr;
      final awarded = isCor ? q.points : 0;
      if (isCor) {
        correctCount += 1;
        scorePoints += awarded;
      }
      breakdown.add(
        QuizQuestionBreakdown(
          questionId: q.questionId,
          question: q.question,
          selectedChoice: sel,
          correctChoice: corr,
          isCorrect: isCor,
          pointsAwarded: awarded,
          maxPoints: q.points,
          explanation: q.explanation,
        ),
      );
    }

    final pct = maxPoints > 0 ? ((scorePoints / maxPoints) * 100).round() : 0;
    final attemptId = _nextId++;
    _quizAttemptsByQuiz
        .putIfAbsent(quizId, () => <QuizRecentAttempt>[])
        .insert(
          0,
          QuizRecentAttempt(
            attemptId: attemptId,
            scorePoints: scorePoints,
            maxPoints: maxPoints,
            correctCount: correctCount,
            totalQuestions: quiz.questions.length,
            percentage: pct,
            durationSeconds: durationSeconds,
            createdAt: '2026-12-20T12:00:00Z',
          ),
        );

    final schoolLb = _quizPointsBySchoolAndStudent.putIfAbsent(
      sid,
      () => <int, int>{},
    );
    schoolLb[studentId] = (schoolLb[studentId] ?? 0) + scorePoints;

    return QuizAttemptOutcome(
      attemptId: attemptId,
      quizId: quizId,
      scorePoints: scorePoints,
      maxPoints: maxPoints,
      correctCount: correctCount,
      totalQuestions: quiz.questions.length,
      percentage: pct,
      durationSeconds: durationSeconds,
      leaderboardPoints: schoolLb[studentId],
      breakdown: breakdown,
    );
  }

  @override
  Future<List<QuizLeaderboardRow>> getQuizLeaderboard({
    int? subjectId,
    int? chapterId,
    int? schoolDivId,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final pointsMap = _quizPointsBySchoolAndStudent[sid] ?? const <int, int>{};
    final names = <int, String>{
      1001: 'Asha Patel',
      1002: 'Rohan Patel',
      1003: 'Aarav Patel',
      2001: 'Vikram Rao',
    };
    final entries =
        pointsMap.entries.toList()..sort((a, b) => b.value.compareTo(a.value));
    return <QuizLeaderboardRow>[
      for (var i = 0; i < entries.length; i++)
        QuizLeaderboardRow(
          rank: i + 1,
          studentId: entries[i].key,
          studentName: names[entries[i].key] ?? 'Student #${entries[i].key}',
          schoolDivId: sid == 2 ? 2 : 1,
          divName: sid == 2 ? '6-A' : '5-A',
          points: entries[i].value,
        ),
    ];
  }

  // ===========================================================================
  // S2.2 Video Lectures & Timestamped Pop-Quizzes
  // ===========================================================================

  VideoLectureModel _decorateVideoForPrime(VideoLectureModel raw, int primeId) {
    final decoratedCps = <VideoPopQuizCheckpoint>[
      for (final cp in raw.checkpoints)
        () {
          final outcome = _popQuizAttempts['$primeId:${cp.popQuizId}'];
          if (outcome == null) return cp;
          return cp.copyWith(
            answered: true,
            selectedOption: outcome.selectedOption,
            isCorrect: outcome.isCorrect,
            pointsAwarded: outcome.pointsAwarded,
            correctOption: outcome.correctOption,
            explanation: outcome.explanation,
          );
        }(),
    ];
    return raw.copyWith(checkpoints: decoratedCps);
  }

  @override
  Future<List<VideoLectureModel>> listVideoLectures({
    int? subjectId,
    int? chapterId,
    int? teacherId,
    bool mineOnly = false,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final pid = _primeIdOf(s);

    return <VideoLectureModel>[
      for (final entry in _videos)
        if (entry.lecture.schoolId == sid &&
            (subjectId == null || entry.lecture.subjectId == subjectId) &&
            (chapterId == null || entry.lecture.chapterId == chapterId) &&
            (teacherId == null || entry.lecture.teacherId == teacherId) &&
            (!mineOnly || entry.createdByPrimeId == pid))
          _decorateVideoForPrime(entry.lecture, pid),
    ];
  }

  @override
  Future<VideoLectureModel> getVideoLecture(int lectureId) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final pid = _primeIdOf(s);
    final found =
        _videos
            .where(
              (v) =>
                  v.lecture.videoLectureId == lectureId &&
                  v.lecture.schoolId == sid,
            )
            .firstOrNull;
    if (found == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Video lecture not found.',
      );
    }
    return _decorateVideoForPrime(found.lecture, pid);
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
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final pid = _primeIdOf(s);
    final lid = _nextId++;
    final cleanYt = youtubeVideoId?.trim();
    final resolvedUrl =
        (videoUrl != null && videoUrl.trim().isNotEmpty)
            ? videoUrl.trim()
            : (documentId != null
                ? '/api/v1/dms/documents/$documentId/preview'
                : 'https://www.youtube-nocookie.com/embed/${cleanYt ?? 'M7lc1UVf-VE'}');

    final builtCps = <VideoPopQuizCheckpoint>[
      for (final cp in checkpoints)
        VideoPopQuizCheckpoint(
          popQuizId: _nextId++,
          checkpointSeconds: cp.checkpointSeconds,
          question: cp.question.trim(),
          options: <String, String>{
            'a': (cp.options['a'] ?? '').trim(),
            'b': (cp.options['b'] ?? '').trim(),
            'c': (cp.options['c'] ?? '').trim(),
            'd': (cp.options['d'] ?? '').trim(),
          },
          points: cp.points,
          correctOption: cp.correctOption.trim().toLowerCase(),
          explanation: cp.explanation?.trim(),
        ),
    ]..sort((a, b) => a.checkpointSeconds.compareTo(b.checkpointSeconds));

    final lecture = VideoLectureModel(
      videoLectureId: lid,
      schoolId: sid,
      subjectId: subjectId,
      subjectTitle: _subjectTitle(subjectId),
      chapterId: chapterId,
      chapterTitle: _chapterTitle(chapterId),
      schoolDivId: schoolDivId ?? 1,
      teacherId: pid == 114 ? 3011 : 3001,
      teacherName: s.user.name,
      title: title.trim(),
      description: (description ?? '').trim(),
      sourceType: documentId != null ? 'dms' : 'youtube',
      youtubeVideoId: cleanYt,
      documentId: documentId,
      videoUrl: resolvedUrl,
      durationSeconds: durationSeconds,
      isPublished: isPublished,
      checkpoints: builtCps,
    );
    _videos.insert(
      0,
      _StoredVideoLecture(createdByPrimeId: pid, lecture: lecture),
    );
    return lecture;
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
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final idx = _videos.indexWhere(
      (v) => v.lecture.videoLectureId == lectureId && v.lecture.schoolId == sid,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Video lecture not found.',
      );
    }
    final old = _videos[idx];
    final nextCps =
        checkpoints == null
            ? old.lecture.checkpoints
            : (<VideoPopQuizCheckpoint>[
              for (final cp in checkpoints)
                VideoPopQuizCheckpoint(
                  popQuizId: _nextId++,
                  checkpointSeconds: cp.checkpointSeconds,
                  question: cp.question.trim(),
                  options: <String, String>{
                    'a': (cp.options['a'] ?? '').trim(),
                    'b': (cp.options['b'] ?? '').trim(),
                    'c': (cp.options['c'] ?? '').trim(),
                    'd': (cp.options['d'] ?? '').trim(),
                  },
                  points: cp.points,
                  correctOption: cp.correctOption.trim().toLowerCase(),
                  explanation: cp.explanation?.trim(),
                ),
            ]..sort(
              (a, b) => a.checkpointSeconds.compareTo(b.checkpointSeconds),
            ));
    final updated = old.lecture.copyWith(
      title: title?.trim(),
      description: description?.trim(),
      youtubeVideoId: youtubeVideoId?.trim(),
      documentId: documentId,
      videoUrl: videoUrl?.trim(),
      durationSeconds: durationSeconds,
      isPublished: isPublished,
      checkpoints: nextCps,
    );
    _videos[idx] = _StoredVideoLecture(
      createdByPrimeId: old.createdByPrimeId,
      lecture: updated,
    );
    return updated;
  }

  @override
  Future<void> deleteVideoLecture(int lectureId) async {
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    _videos.removeWhere(
      (v) => v.lecture.videoLectureId == lectureId && v.lecture.schoolId == sid,
    );
  }

  @override
  Future<PopQuizAttemptOutcome> submitPopQuizAttempt(
    int lectureId, {
    required int popQuizId,
    required String selectedOption,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final pid = _primeIdOf(s);
    final found =
        _videos
            .where(
              (v) =>
                  v.lecture.videoLectureId == lectureId &&
                  v.lecture.schoolId == sid,
            )
            .firstOrNull;
    if (found == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Video lecture not found.',
      );
    }
    final cp =
        found.lecture.checkpoints
            .where((c) => c.popQuizId == popQuizId)
            .firstOrNull;
    if (cp == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Pop-quiz checkpoint not found.',
      );
    }

    final sel = selectedOption.trim().toLowerCase();
    final corr = (cp.correctOption ?? 'a').toLowerCase();
    final isCorrect = sel == corr;
    final pts = isCorrect ? cp.points : 0;

    final prev = _popQuizAttempts['$pid:$popQuizId'];
    final bestPts =
        prev != null && prev.pointsAwarded > pts ? prev.pointsAwarded : pts;

    var lectureTotal = 0;
    for (final item in found.lecture.checkpoints) {
      if (item.popQuizId == popQuizId) {
        lectureTotal += bestPts;
      } else {
        lectureTotal +=
            _popQuizAttempts['$pid:${item.popQuizId}']?.pointsAwarded ?? 0;
      }
    }

    final outcome = PopQuizAttemptOutcome(
      videoLectureId: lectureId,
      popQuizId: popQuizId,
      checkpointSeconds: cp.checkpointSeconds,
      selectedOption: sel,
      correctOption: corr,
      isCorrect: isCorrect,
      pointsAwarded: pts,
      explanation: cp.explanation,
      lecturePointsEarned: lectureTotal,
    );
    _popQuizAttempts['$pid:$popQuizId'] = PopQuizAttemptOutcome(
      videoLectureId: lectureId,
      popQuizId: popQuizId,
      checkpointSeconds: cp.checkpointSeconds,
      selectedOption: sel,
      correctOption: corr,
      isCorrect: isCorrect,
      pointsAwarded: bestPts,
      explanation: cp.explanation,
      lecturePointsEarned: lectureTotal,
    );
    return outcome;
  }

  @override
  Future<List<VideoLeaderboardRow>> getVideoLeaderboard({
    int? videoLectureId,
    int? subjectId,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    if (sid != 1) return const <VideoLeaderboardRow>[];

    var ashaPoints = 10;
    var ashaAnswered = 1;
    var ashaCorrect = 1;
    for (final entry in _popQuizAttempts.entries) {
      if (entry.key.startsWith('101:')) {
        if (entry.key != '101:1') {
          ashaPoints += entry.value.pointsAwarded;
          ashaAnswered += 1;
          if (entry.value.isCorrect) ashaCorrect += 1;
        } else {
          ashaPoints =
              10 > entry.value.pointsAwarded ? 10 : entry.value.pointsAwarded;
        }
      }
    }

    final rows = <VideoLeaderboardRow>[
      VideoLeaderboardRow(
        rank: 1,
        primeId: 101,
        studentId: 1001,
        studentName: 'Asha Patel',
        points: ashaPoints,
        checkpointsAnswered: ashaAnswered,
        correctCount: ashaCorrect,
      ),
      const VideoLeaderboardRow(
        rank: 2,
        primeId: 102,
        studentId: 1002,
        studentName: 'Rohan Patel',
        points: 0,
        checkpointsAnswered: 1,
        correctCount: 0,
      ),
    ];
    return rows;
  }

  // ===========================================================================
  // S2.3 3D Flip-Card Flashcards & Favorites
  // ===========================================================================

  @override
  Future<List<FlashcardDeckCard>> listFlashcards({
    int? subjectId,
    int? chapterId,
    bool favoritesOnly = false,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final pid = _primeIdOf(s);
    final myFavs = _flashcardFavoritesByPrime[pid] ?? const <int>{};

    return <FlashcardDeckCard>[
      for (final f in _flashcards)
        if (f.schoolId == sid &&
            (subjectId == null || f.card.subjectId == subjectId) &&
            (chapterId == null || f.card.chapterId == chapterId) &&
            (!favoritesOnly || myFavs.contains(f.card.reviewId)))
          f.card.copyWith(isFavorite: myFavs.contains(f.card.reviewId)),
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
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final card = FlashcardDeckCard(
      reviewId: _nextId++,
      subjectId: subjectId,
      subjectTitle: _subjectTitle(subjectId),
      chapterId: chapterId,
      chapterTitle: _chapterTitle(chapterId),
      frontText: frontText.trim(),
      backText: backText.trim(),
      hint: (hint != null && hint.trim().isNotEmpty) ? hint.trim() : null,
    );
    _flashcards.add(_StoredFlashcard(schoolId: sid, card: card));
    return card;
  }

  @override
  Future<void> deleteFlashcard(int reviewId) async {
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    _flashcards.removeWhere(
      (f) => f.schoolId == sid && f.card.reviewId == reviewId,
    );
  }

  @override
  Future<FlashcardFavoriteResult> toggleFlashcardFavorite(
    int reviewId, {
    bool? isFavorite,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final pid = _primeIdOf(s);
    final idx = _flashcards.indexWhere(
      (f) => f.schoolId == sid && f.card.reviewId == reviewId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Flashcard not found.',
      );
    }

    final favSet = _flashcardFavoritesByPrime.putIfAbsent(pid, () => <int>{});
    final nextFav = isFavorite ?? !favSet.contains(reviewId);
    if (nextFav) {
      favSet.add(reviewId);
    } else {
      favSet.remove(reviewId);
    }

    var totalFavs = 0;
    for (final set in _flashcardFavoritesByPrime.values) {
      if (set.contains(reviewId)) totalFavs += 1;
    }
    final old = _flashcards[idx];
    _flashcards[idx] = _StoredFlashcard(
      schoolId: old.schoolId,
      card: old.card.copyWith(favCount: totalFavs, isFavorite: nextFav),
    );
    return FlashcardFavoriteResult(
      reviewId: reviewId,
      isFavorite: nextFav,
      favCount: totalFavs,
    );
  }

  // ===========================================================================
  // S2.4 Playable Turn-Based Conversation Games
  // ===========================================================================

  @override
  Future<ConversationGamesBundle> listConversationGames() async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    return ConversationGamesBundle(
      schoolId: sid,
      games: <ConversationGameSummary>[
        for (final g in _convGames)
          if (g.schoolId == sid) g.toSummary(),
      ],
      wordBank: <ConversationPromptItem>[
        for (final w in _convPrompts)
          if (w.schoolId == null || w.schoolId == sid) w,
      ],
    );
  }

  @override
  Future<ConversationGameDetail> getConversationGame(int gameId) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final found =
        _convGames
            .where((g) => g.conversationGameId == gameId && g.schoolId == sid)
            .firstOrNull;
    if (found == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Conversation game not found.',
      );
    }
    return found.toDetail();
  }

  @override
  Future<ConversationGameSummary> createConversationGame({
    required String title,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final pid = _primeIdOf(s);
    final playerId = _nextId++;
    final firstPrompt =
        _convPrompts
            .where((p) => p.schoolId == null || p.schoolId == sid)
            .firstOrNull;
    final game = _StoredConvGame(
      conversationGameId: _nextId++,
      schoolId: sid,
      title: title.trim(),
      isClosed: false,
      players: <ConversationGamePlayer>[
        ConversationGamePlayer(
          conversationPlayerId: playerId,
          primeId: pid,
          role: s.activeContext.role.wireValue,
          fullName: s.user.name,
          points: 0,
          isCreator: true,
        ),
      ],
      activeTurn:
          firstPrompt == null
              ? null
              : ConversationActiveTurn(
                conversationWordId: _nextId++,
                conversationQuestionId: firstPrompt.conversationQuestionId,
                type: firstPrompt.type,
                word: firstPrompt.word,
                hint: firstPrompt.hint,
                activePlayerId: playerId,
                activePrimeId: pid,
                activePlayerName: s.user.name,
                opponentPlayerId: playerId,
              ),
      turnHistory: <ConversationTurnHistoryEntry>[],
    );
    _convGames.insert(0, game);
    return game.toSummary();
  }

  @override
  Future<ConversationPromptItem> createConversationPrompt({
    required String word,
    String type = 'Vocabulary',
    String? hint,
    int? subjectId,
    int? chapterId,
  }) async {
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final prompt = ConversationPromptItem(
      conversationQuestionId: _nextId++,
      schoolId: sid,
      subjectId: subjectId,
      chapterId: chapterId,
      type: type.trim(),
      word: word.trim(),
      hint: (hint != null && hint.trim().isNotEmpty) ? hint.trim() : null,
      usedCount: 0,
    );
    _convPrompts.add(prompt);
    return prompt;
  }

  @override
  Future<ConversationTurnOutcome> playConversationTurn(
    int gameId, {
    required String responseText,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final pid = _primeIdOf(s);
    final game =
        _convGames
            .where((g) => g.conversationGameId == gameId && g.schoolId == sid)
            .firstOrNull;
    if (game == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Conversation game not found.',
      );
    }

    var pIdx = game.players.indexWhere((p) => p.primeId == pid);
    if (pIdx < 0) {
      game.players.add(
        ConversationGamePlayer(
          conversationPlayerId: _nextId++,
          primeId: pid,
          role: s.activeContext.role.wireValue,
          fullName: s.user.name,
          points: 0,
        ),
      );
      pIdx = game.players.length - 1;
    }
    final player = game.players[pIdx];
    final currentTurn =
        game.activeTurn ??
        ConversationActiveTurn(
          conversationWordId: _nextId++,
          conversationQuestionId: _convPrompts.first.conversationQuestionId,
          type: _convPrompts.first.type,
          word: _convPrompts.first.word,
          hint: _convPrompts.first.hint,
          activePlayerId: player.conversationPlayerId,
          activePrimeId: pid,
          activePlayerName: s.user.name,
        );

    final cleanText = responseText.trim();
    final matched =
        currentTurn.word.trim().isNotEmpty &&
        cleanText.toLowerCase().contains(currentTurn.word.trim().toLowerCase());
    final pts = matched ? 15 : 10;

    game.players[pIdx] = player.copyWith(points: player.points + pts);
    game.turnHistory.insert(
      0,
      ConversationTurnHistoryEntry(
        conversationWordId: currentTurn.conversationWordId,
        conversationQuestionId: currentTurn.conversationQuestionId,
        type: currentTurn.type,
        word: currentTurn.word,
        hint: currentTurn.hint,
        playerId: player.conversationPlayerId,
        playerPrimeId: pid,
        playerName: player.fullName,
        responseText: cleanText,
        pointsAwarded: pts,
        playedAt: '2026-12-20T12:15:00Z',
      ),
    );

    final nextPrompt =
        _convPrompts
            .where(
              (p) =>
                  (p.schoolId == null || p.schoolId == sid) &&
                  p.conversationQuestionId !=
                      currentTurn.conversationQuestionId,
            )
            .firstOrNull ??
        _convPrompts.firstOrNull;

    final nextPlayer =
        game.players
            .where((p) => p.conversationPlayerId != player.conversationPlayerId)
            .firstOrNull ??
        game.players[pIdx];

    if (nextPrompt != null) {
      game.activeTurn = ConversationActiveTurn(
        conversationWordId: _nextId++,
        conversationQuestionId: nextPrompt.conversationQuestionId,
        type: nextPrompt.type,
        word: nextPrompt.word,
        hint: nextPrompt.hint,
        activePlayerId: nextPlayer.conversationPlayerId,
        activePrimeId: nextPlayer.primeId,
        activePlayerName: nextPlayer.fullName,
        opponentPlayerId: player.conversationPlayerId,
      );
    }

    return ConversationTurnOutcome(
      conversationWordId: currentTurn.conversationWordId,
      word: currentTurn.word,
      responseText: cleanText,
      usedTargetWord: matched,
      pointsAwarded: pts,
      game: game.toDetail(),
    );
  }

  @override
  Future<List<ConversationLeaderboardRow>> getConversationLeaderboard() async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final agg = <int, (String name, String role, int points, int games)>{};

    for (final g in _convGames.where((g) => g.schoolId == sid)) {
      for (final p in g.players) {
        final existing = agg[p.primeId];
        if (existing == null) {
          agg[p.primeId] = (p.fullName, p.role, p.points, 1);
        } else {
          agg[p.primeId] = (
            existing.$1,
            existing.$2,
            existing.$3 + p.points,
            existing.$4 + 1,
          );
        }
      }
    }

    final sorted =
        agg.entries.toList()..sort((a, b) => b.value.$3.compareTo(a.value.$3));
    return <ConversationLeaderboardRow>[
      for (var i = 0; i < sorted.length; i++)
        ConversationLeaderboardRow(
          rank: i + 1,
          primeId: sorted[i].key,
          fullName: sorted[i].value.$1,
          role: sorted[i].value.$2,
          totalPoints: sorted[i].value.$3,
          gamesPlayed: sorted[i].value.$4,
        ),
    ];
  }

  // ===========================================================================
  // S2.5 4-Tab Digital Library & Content CMS
  // ===========================================================================

  @override
  Future<List<LibraryContentItem>> listLibraryItems({
    String? type,
    String? query,
    bool? kidFriendly,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final enforceKid = s.activeContext.isJuniorKids ? true : kidFriendly;
    final cleanType = type?.trim().toLowerCase();
    final cleanQ = query?.trim().toLowerCase() ?? '';

    return <LibraryContentItem>[
      for (final entry in _library)
        if (entry.schoolId == sid &&
            (cleanType == null ||
                cleanType.isEmpty ||
                entry.item.type == cleanType) &&
            (enforceKid == null || entry.item.kidFriendly == enforceKid) &&
            (cleanQ.isEmpty ||
                entry.item.title.toLowerCase().contains(cleanQ) ||
                entry.item.description.toLowerCase().contains(cleanQ)))
          entry.item,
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
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final subId = subjectId ?? 1;
    final item = LibraryContentItem(
      itemId: _nextId++,
      type: type.trim().toLowerCase(),
      subjectId: subId,
      subjectTitle: _subjectTitle(subId),
      title: title.trim(),
      description:
          (description != null && description.trim().isNotEmpty)
              ? description.trim()
              : title.trim(),
      author:
          (author != null && author.trim().isNotEmpty)
              ? author.trim()
              : 'Aya Faculty',
      url: (url != null && url.trim().isNotEmpty) ? url.trim() : null,
      documentId: documentId,
      meta: (meta != null && meta.trim().isNotEmpty) ? meta.trim() : null,
      kidFriendly: kidFriendly,
      isPublic: isPublic,
    );
    _library.insert(0, _StoredLibraryItem(schoolId: sid, item: item));
    return item;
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
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final cleanType = type.trim().toLowerCase();
    final idx = _library.indexWhere(
      (e) =>
          e.schoolId == sid &&
          e.item.itemId == itemId &&
          e.item.type == cleanType,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Library item not found.',
      );
    }
    final updated = _library[idx].item.copyWith(
      title: title?.trim(),
      description: description?.trim(),
      author: author?.trim(),
      url: url?.trim(),
      kidFriendly: kidFriendly,
    );
    _library[idx] = _StoredLibraryItem(schoolId: sid, item: updated);
    return updated;
  }

  @override
  Future<void> deleteLibraryItem(int itemId, {required String type}) async {
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final cleanType = type.trim().toLowerCase();
    _library.removeWhere(
      (e) =>
          e.schoolId == sid &&
          e.item.itemId == itemId &&
          e.item.type == cleanType,
    );
  }

  // ===========================================================================
  // S2.6 Live Classrooms (`LiveKit` + External) & Multi-Page Lesson Planner
  // ===========================================================================

  @override
  Future<List<LiveClassroomSession>> listSessions() async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    return _sessions.where((ses) => ses.schoolId == sid).toList();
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
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);

    final ops = _opsApi;
    if (ops != null) {
      try {
        await ops.createSession(
          schoolDivId: schoolDivId,
          subjectId: subjectId,
          chapterId: chapterId,
          title: title,
          description: description,
          sessionDate: sessionDate,
        );
      } on Object catch (_) {
        // Ignore partial test fakes that omit extra OpsApi methods.
      }
    }

    final sesId = _nextId++;
    final created = LiveClassroomSession(
      sessionId: sesId,
      schoolId: sid,
      schoolDivId: schoolDivId,
      divName: _divName(schoolDivId),
      subjectId: subjectId,
      subjectTitle: _subjectTitle(subjectId),
      chapterId: chapterId ?? 1,
      chapterTitle: _chapterTitle(chapterId ?? 1),
      sessionDate: sessionDate ?? '2026-12-20',
      sessionNumber: _sessions.where((item) => item.schoolId == sid).length + 1,
      title: title.trim(),
      description: description.trim(),
      meetingProvider: meetingProvider.trim().toLowerCase(),
      externalMeetingUrl:
          (externalMeetingUrl != null && externalMeetingUrl.trim().isNotEmpty)
              ? externalMeetingUrl.trim()
              : null,
      livekitRoomName:
          (livekitRoomName != null && livekitRoomName.trim().isNotEmpty)
              ? livekitRoomName.trim()
              : 'aya-s$sid-div$schoolDivId-ses$sesId',
      isLive: isLive,
      chatActive: chatActive,
    );
    _sessions.insert(0, created);
    return created;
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
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final idx = _sessions.indexWhere(
      (ses) => ses.sessionId == sessionId && ses.schoolId == sid,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Session not found.',
      );
    }
    final updated = _sessions[idx].copyWith(
      title: title?.trim(),
      description: description?.trim(),
      meetingProvider: meetingProvider?.trim().toLowerCase(),
      externalMeetingUrl: externalMeetingUrl?.trim(),
      livekitRoomName: livekitRoomName?.trim(),
      isLive: isLive,
      chatActive: chatActive,
      isClosed: isClosed,
    );
    _sessions[idx] = updated;
    return updated;
  }

  @override
  Future<LiveKitTokenBundle> mintLiveKitToken(int sessionId) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final pid = _primeIdOf(s);
    final ses =
        _sessions
            .where(
              (item) => item.sessionId == sessionId && item.schoolId == sid,
            )
            .firstOrNull;
    if (ses == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Session not found.',
      );
    }

    final room =
        ses.livekitRoomName ?? 'aya-s$sid-div${ses.schoolDivId}-ses$sessionId';
    final isAdmin = s.activeContext.role.canWriteAcademic;
    final payload = base64Url.encode(
      utf8.encode(
        jsonEncode(<String, dynamic>{
          'sub': 'prime_$pid',
          'name': s.user.name,
          'room': room,
          'roomAdmin': isAdmin,
        }),
      ),
    );

    return LiveKitTokenBundle(
      sessionId: sessionId,
      roomName: room,
      livekitUrl: 'wss://sandbox.livekit.aya.example.test',
      token: 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.$payload.mock_sig',
      expiresAt: '2026-12-21T00:00:00Z',
      sandboxMode: true,
      meetingProvider: ses.meetingProvider,
      externalMeetingUrl: ses.externalMeetingUrl,
      participantIdentity: 'prime_$pid',
      participantName: s.user.name,
      participantRole: s.activeContext.role.wireValue,
      roomAdmin: isAdmin,
      grants: LiveKitGrants(
        roomJoin: true,
        room: room,
        canPublish: true,
        canSubscribe: true,
        canPublishData: true,
        roomAdmin: isAdmin,
      ),
    );
  }

  @override
  Future<SessionChatFeed> listSessionMessages(
    int sessionId, {
    int? afterId,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final ses =
        _sessions
            .where(
              (item) => item.sessionId == sessionId && item.schoolId == sid,
            )
            .firstOrNull;
    if (ses == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Session not found.',
      );
    }
    final all = _sessionMessages[sessionId] ?? const <SessionChatMessage>[];
    final filtered =
        afterId == null
            ? List<SessionChatMessage>.of(all)
            : all.where((m) => m.messageId > afterId).toList();
    return SessionChatFeed(
      sessionId: sessionId,
      chatActive: ses.chatActive && !ses.isClosed,
      isClosed: ses.isClosed,
      messages: filtered,
    );
  }

  @override
  Future<SessionChatMessage> postSessionMessage(
    int sessionId, {
    required String message,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final pid = _primeIdOf(s);
    final idx = _sessions.indexWhere(
      (item) => item.sessionId == sessionId && item.schoolId == sid,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Session not found.',
      );
    }
    final ses = _sessions[idx];
    if (ses.isClosed || !ses.chatActive) {
      throw const ApiException(
        statusCode: 403,
        code: 'session_chat_disabled',
        message:
            'Live classroom chat is currently disabled by the teacher (child-safety control).',
      );
    }

    final msg = SessionChatMessage(
      messageId: _nextId++,
      sessionId: sessionId,
      message: message.trim(),
      senderPrimeId: pid,
      senderRole: s.activeContext.role.wireValue,
      senderName: s.user.name,
      createdAt: '2026-12-20T12:30:00Z',
    );
    final list = _sessionMessages.putIfAbsent(
      sessionId,
      () => <SessionChatMessage>[],
    )..add(msg);
    _sessions[idx] = ses.copyWith(messageCount: list.length);
    return msg;
  }

  @override
  Future<List<LessonPlanDetailModel>> listLessonPlans({
    int? subjectId,
    int? chapterId,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    return _lessonPlans.where((lp) {
      if (lp.schoolId != sid) return false;
      if (subjectId != null && lp.subjectId != subjectId) return false;
      if (chapterId != null && lp.chapterId != chapterId) return false;
      return true;
    }).toList();
  }

  @override
  Future<LessonPlanDetailModel> getLessonPlan(int planId) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final found =
        _lessonPlans
            .where((lp) => lp.lessonPlanId == planId && lp.schoolId == sid)
            .firstOrNull;
    if (found == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Lesson plan not found.',
      );
    }
    return found;
  }

  @override
  Future<LessonPlanDetailModel> createLessonPlan({
    required int subjectId,
    required int chapterId,
    required String title,
    bool isPublic = true,
    List<Map<String, dynamic>> pages = const <Map<String, dynamic>>[],
  }) async {
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final builtPages = <LessonPlanPageModel>[];
    var num = 1;
    for (final p in pages) {
      builtPages.add(
        LessonPlanPageModel(
          lessonPlanPageId: _nextId++,
          pageNumber: (p['page_number'] as int?) ?? num,
          pageTitle: (p['page_title'] as String?)?.trim(),
          text: ((p['text'] as String?) ?? '').trim(),
          imageLink: (p['image_link'] as String?)?.trim(),
          documentId: p['document_id'] as int?,
        ),
      );
      num += 1;
    }
    final plan = LessonPlanDetailModel(
      lessonPlanId: _nextId++,
      schoolId: sid,
      title: title.trim(),
      subjectId: subjectId,
      subjectTitle: _subjectTitle(subjectId),
      chapterId: chapterId,
      chapterTitle: _chapterTitle(chapterId),
      isPublic: isPublic,
      pages: builtPages,
    );
    _lessonPlans.insert(0, plan);
    return plan;
  }

  @override
  Future<LessonPlanDetailModel> updateLessonPlan(
    int planId, {
    String? title,
    bool? isPublic,
  }) async {
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final idx = _lessonPlans.indexWhere(
      (lp) => lp.lessonPlanId == planId && lp.schoolId == sid,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Lesson plan not found.',
      );
    }
    final updated = _lessonPlans[idx].copyWith(
      title: title?.trim(),
      isPublic: isPublic,
    );
    _lessonPlans[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteLessonPlan(int planId) async {
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    _lessonPlans.removeWhere(
      (lp) => lp.lessonPlanId == planId && lp.schoolId == sid,
    );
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
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final idx = _lessonPlans.indexWhere(
      (lp) => lp.lessonPlanId == planId && lp.schoolId == sid,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Lesson plan not found.',
      );
    }
    final old = _lessonPlans[idx];
    final nextNum =
        pageNumber ?? (old.pages.isEmpty ? 1 : (old.pages.last.pageNumber + 1));
    final nextPages = <LessonPlanPageModel>[
      ...old.pages,
      LessonPlanPageModel(
        lessonPlanPageId: _nextId++,
        pageNumber: nextNum,
        pageTitle:
            (pageTitle != null && pageTitle.trim().isNotEmpty)
                ? pageTitle.trim()
                : null,
        text: text.trim(),
        imageLink:
            (imageLink != null && imageLink.trim().isNotEmpty)
                ? imageLink.trim()
                : null,
        documentId: documentId,
      ),
    ]..sort((a, b) => a.pageNumber.compareTo(b.pageNumber));
    final updated = old.copyWith(pages: nextPages);
    _lessonPlans[idx] = updated;
    return updated;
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
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final idx = _lessonPlans.indexWhere(
      (lp) => lp.lessonPlanId == planId && lp.schoolId == sid,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Lesson plan not found.',
      );
    }
    final old = _lessonPlans[idx];
    final nextPages = <LessonPlanPageModel>[
      for (final p in old.pages)
        if (p.lessonPlanPageId == pageId)
          p.copyWith(
            pageNumber: pageNumber,
            pageTitle: pageTitle?.trim(),
            text: text?.trim(),
            imageLink: imageLink?.trim(),
          )
        else
          p,
    ]..sort((a, b) => a.pageNumber.compareTo(b.pageNumber));
    final updated = old.copyWith(pages: nextPages);
    _lessonPlans[idx] = updated;
    return updated;
  }

  @override
  Future<LessonPlanDetailModel> deleteLessonPlanPage(
    int planId,
    int pageId,
  ) async {
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final idx = _lessonPlans.indexWhere(
      (lp) => lp.lessonPlanId == planId && lp.schoolId == sid,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Lesson plan not found.',
      );
    }
    final old = _lessonPlans[idx];
    final nextPages =
        old.pages.where((p) => p.lessonPlanPageId != pageId).toList();
    final updated = old.copyWith(pages: nextPages);
    _lessonPlans[idx] = updated;
    return updated;
  }

  @override
  Future<List<LearningAchievementModel>> listAchievements() async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    return _achievements.where((a) => a.schoolId == sid).toList();
  }

  // ===========================================================================
  // S2.9 4-Tab Assignments & 5-Level Smile-Rating Feedback
  // ===========================================================================

  @override
  Future<List<AssignmentRecord>> listAssignments() async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    return _assignments.where((a) => a.schoolId == sid).toList();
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
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);

    final ops = _opsApi;
    if (ops != null) {
      try {
        await ops.createAssignment(
          schoolDivId: schoolDivId,
          subjectId: subjectId,
          title: title,
          description: description,
          expiryDate: expiryDate,
          maxGrade: maxGrade,
          passingGrade: passingGrade,
        );
      } on Object catch (_) {
        // Ignore partial test fakes that omit extra OpsApi methods.
      }
    }

    final aid = _nextId++;
    final record = AssignmentRecord(
      assignmentId: aid,
      schoolId: sid,
      schoolClassId: schoolDivId == 2 ? 2 : 1,
      schoolDivId: schoolDivId,
      divName: _divName(schoolDivId),
      subjectId: subjectId,
      subjectTitle: _subjectTitle(subjectId),
      title: title.trim(),
      description: description.trim(),
      questionPaperId: questionPaperId,
      documentId: documentId,
      link:
          link ??
          (documentId != null
              ? '/api/v1/dms/documents/$documentId/preview'
              : null),
      maxGrade: maxGrade,
      passingGrade: passingGrade,
      expiryDate: expiryDate ?? '2027-02-01T00:00:00Z',
    );
    _assignments.insert(0, record);
    return record;
  }

  @override
  Future<StudentAssignmentSubmission> submitAssignment(
    int assignmentId, {
    String? submissionLink,
    int? documentId,
    int? studentId,
  }) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final idx = _assignments.indexWhere(
      (a) => a.assignmentId == assignmentId && a.schoolId == sid,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Assignment not found.',
      );
    }

    final resolvedLink =
        (submissionLink != null && submissionLink.trim().isNotEmpty)
            ? submissionLink.trim()
            : '/api/v1/dms/documents/${documentId ?? 1}/preview';
    final subId = _nextId++;
    final sub = StudentAssignmentSubmission(
      assignmentResultId: subId,
      completed: true,
      checked: false,
      maxMarks: _assignments[idx].maxGrade,
      submissionLink: resolvedLink,
      submissionDocumentId: documentId,
    );
    _assignments[idx] = _assignments[idx].copyWith(submission: sub);

    final targetStuId = studentId ?? s.activeContext.studentId ?? 1001;
    final roster = _assignmentRoster.putIfAbsent(
      assignmentId,
      () => <RosterAssignmentSubmission>[],
    );
    final rIdx = roster.indexWhere((r) => r.studentId == targetStuId);
    final rosterEntry = RosterAssignmentSubmission(
      submissionId: subId,
      assignmentId: assignmentId,
      studentId: targetStuId,
      studentName: s.activeStudentName ?? s.user.name,
      rollNumber: 1,
      status: 'submitted',
      completed: true,
      checked: false,
      maxMarks: _assignments[idx].maxGrade,
      submissionLink: resolvedLink,
      submissionDocumentId: documentId,
    );
    if (rIdx >= 0) {
      roster[rIdx] = rosterEntry;
    } else {
      roster.insert(0, rosterEntry);
    }

    return sub;
  }

  @override
  Future<AssignmentSubmissionsBundle> listAssignmentSubmissions(
    int assignmentId,
  ) async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final assignment =
        _assignments
            .where((a) => a.assignmentId == assignmentId && a.schoolId == sid)
            .firstOrNull;
    if (assignment == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Assignment not found.',
      );
    }

    final roster = List<RosterAssignmentSubmission>.of(
      _assignmentRoster[assignmentId] ?? const <RosterAssignmentSubmission>[],
    );
    final submittedCount = roster.where((r) => r.completed).length;
    final gradedCount = roster.where((r) => r.checked).length;

    return AssignmentSubmissionsBundle(
      assignmentId: assignmentId,
      title: assignment.title,
      maxGrade: assignment.maxGrade,
      passingGrade: assignment.passingGrade,
      summary: RosterSubmissionSummary(
        totalStudents: roster.length,
        submitted: submittedCount,
        graded: gradedCount,
        pendingSubmission: roster.length - submittedCount,
      ),
      submissions: roster,
    );
  }

  static String _deriveGradeLabel(int marks, int maxMarks) {
    final pct = maxMarks > 0 ? (marks / maxMarks) * 100.0 : 0.0;
    if (pct >= 90) return 'A+';
    if (pct >= 80) return 'A';
    if (pct >= 70) return 'B+';
    if (pct >= 60) return 'B';
    if (pct >= 40) return 'C';
    return 'D';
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
    await _wait();
    final s = _requireTeacherOrAdmin();
    final sid = _schoolIdOf(s);
    final aIdx = _assignments.indexWhere(
      (a) => a.assignmentId == assignmentId && a.schoolId == sid,
    );
    if (aIdx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Assignment not found.',
      );
    }
    final roster = _assignmentRoster[assignmentId];
    final rIdx =
        roster?.indexWhere((r) => r.submissionId == submissionId) ?? -1;
    if (roster == null || rIdx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Submission not found.',
      );
    }

    final resolvedMax = maxMarks ?? _assignments[aIdx].maxGrade;
    final resolvedLabel =
        (gradeLabel != null && gradeLabel.trim().isNotEmpty)
            ? gradeLabel.trim()
            : _deriveGradeLabel(marksObtained, resolvedMax);

    final graded = roster[rIdx].copyWith(
      status: requestResubmission ? 'resubmission_requested' : 'graded',
      checked: !requestResubmission,
      marksObtained: marksObtained,
      maxMarks: resolvedMax,
      gradeLabel: resolvedLabel,
      rank: 1,
      teacherFeedback: teacherFeedback?.trim(),
    );
    roster[rIdx] = graded;

    if (graded.studentId == 1001) {
      _assignments[aIdx] = _assignments[aIdx].copyWith(
        submission: StudentAssignmentSubmission(
          assignmentResultId: submissionId,
          completed: true,
          checked: !requestResubmission,
          marksObtained: marksObtained,
          maxMarks: resolvedMax,
          gradeLabel: resolvedLabel,
          teacherComment: teacherFeedback?.trim(),
          submissionLink: graded.submissionLink,
          submissionDocumentId: graded.submissionDocumentId,
          isResubmission: requestResubmission,
        ),
      );
    }

    return graded;
  }

  @override
  Future<List<SmileFeedbackSession>> listFeedback() async {
    await _wait();
    final s = _requireSession();
    final sid = _schoolIdOf(s);
    final pid = _primeIdOf(s);
    return <SmileFeedbackSession>[
      for (final fb in _feedbacks)
        if (fb.session.schoolId == sid)
          fb.session.copyWith(
            hasVoted: fb.ratingsByPrime.containsKey(pid),
            smileRating: fb.ratingsByPrime[pid],
          ),
    ];
  }

  @override
  Future<SmileFeedbackSubmitResult> submitFeedback({
    required int feedbackId,
    required int smileRating,
    bool? understood,
    int? studentId,
  }) async {
    await _wait();
    final s = _requireSession();
    if (!s.activeContext.role.isStudentOrGuardian) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Only students and guardians may submit lecture feedback.',
      );
    }
    if (smileRating < 1 || smileRating > 5) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'smile_rating must be between 1 and 5.',
      );
    }

    final sid = _schoolIdOf(s);
    final pid = _primeIdOf(s);
    final idx = _feedbacks.indexWhere(
      (f) => f.session.feedbackId == feedbackId && f.session.schoolId == sid,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Feedback session not found.',
      );
    }

    final entry = _feedbacks[idx];
    entry.ratingsByPrime[pid] = smileRating;
    final isUnderstood = understood ?? (smileRating >= 3);
    final oldRes = entry.session.results;
    final nextDist = Map<int, int>.of(oldRes.toDistributionCounts());
    nextDist[smileRating] = (nextDist[smileRating] ?? 0) + 1;

    var totalVotes = 0;
    var weighted = 0;
    for (var r = 1; r <= 5; r++) {
      final c = nextDist[r] ?? 0;
      totalVotes += c;
      weighted += c * r;
    }
    final nextAvg =
        totalVotes > 0
            ? double.parse((weighted / totalVotes).toStringAsFixed(2))
            : smileRating.toDouble();

    final nextResults = SmileFeedbackResults(
      maxValidVotes: oldRes.maxValidVotes,
      validYes: isUnderstood ? oldRes.validYes + 1 : oldRes.validYes,
      validNo: isUnderstood ? oldRes.validNo : oldRes.validNo + 1,
      totalVotes: totalVotes,
      totalYes: isUnderstood ? oldRes.totalYes + 1 : oldRes.totalYes,
      totalNo: isUnderstood ? oldRes.totalNo : oldRes.totalNo + 1,
      avgSmileRating: nextAvg,
      explicitDistribution: nextDist,
    );

    final voteCharac = isUnderstood ? 'ca' : 'ba';
    final outcome = isUnderstood ? 'yes' : 'no';
    entry.session = entry.session.copyWith(
      hasVoted: true,
      smileRating: smileRating,
      voteCharac: voteCharac,
      effectiveOutcome: outcome,
      results: nextResults,
    );

    return SmileFeedbackSubmitResult(
      feedbackId: feedbackId,
      studentId: studentId ?? s.activeContext.studentId ?? 1001,
      submittedRole: s.activeContext.role.wireValue,
      smileRating: smileRating,
      understood: isUnderstood,
      voteCharac: voteCharac,
      effectiveOutcome: outcome,
      results: nextResults,
    );
  }

  @override
  Future<List<DoubtThreadModel>> listFeedbackDoubts(int feedbackId) async {
    await _wait();
    _requireSession();
    return List<DoubtThreadModel>.of(
      _doubtsByFeedback[feedbackId] ?? const <DoubtThreadModel>[],
    );
  }

  @override
  Future<DoubtThreadModel> createFeedbackDoubt(
    int feedbackId, {
    int? feedbackDoubtChatId,
    String? title,
    String? description,
    required String message,
  }) async {
    await _wait();
    final s = _requireSession();
    final pid = _primeIdOf(s);
    final list = _doubtsByFeedback.putIfAbsent(
      feedbackId,
      () => <DoubtThreadModel>[],
    );
    final msg = DoubtChatMessageModel(
      messageId: _nextId++,
      message: message.trim(),
      senderPrimeId: pid,
      senderRole: s.activeContext.role.wireValue,
      senderName: s.user.name,
    );

    if (feedbackDoubtChatId != null) {
      final idx = list.indexWhere(
        (d) => d.feedbackDoubtChatId == feedbackDoubtChatId,
      );
      if (idx < 0) {
        throw const ApiException(
          statusCode: 404,
          code: 'not_found',
          message: 'Doubt thread not found.',
        );
      }
      final old = list[idx];
      final updated = old.copyWith(
        lastMessage: msg.message,
        totalMessageCount: old.totalMessageCount + 1,
        messages: <DoubtChatMessageModel>[...old.messages, msg],
      );
      list[idx] = updated;
      return updated;
    }

    final created = DoubtThreadModel(
      feedbackDoubtChatId: _nextId++,
      feedbackId: feedbackId,
      title:
          (title != null && title.trim().isNotEmpty)
              ? title.trim()
              : 'Lecture Doubt',
      description:
          (description != null && description.trim().isNotEmpty)
              ? description.trim()
              : message.trim(),
      lastMessage: msg.message,
      totalMessageCount: 1,
      messages: <DoubtChatMessageModel>[msg],
    );
    list.insert(0, created);
    return created;
  }

  @override
  Future<DoubtThreadModel> resolveFeedbackDoubt(
    int feedbackId,
    int doubtId, {
    bool isResolved = true,
    String? teacherReply,
  }) async {
    await _wait();
    final s = _requireTeacherOrAdmin();
    final pid = _primeIdOf(s);
    final list = _doubtsByFeedback[feedbackId];
    final idx = list?.indexWhere((d) => d.feedbackDoubtChatId == doubtId) ?? -1;
    if (list == null || idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Doubt thread not found.',
      );
    }

    final old = list[idx];
    final cleanReply = teacherReply?.trim() ?? '';
    final nextMessages = <DoubtChatMessageModel>[
      ...old.messages,
      if (cleanReply.isNotEmpty)
        DoubtChatMessageModel(
          messageId: _nextId++,
          message: cleanReply,
          senderPrimeId: pid,
          senderRole: s.activeContext.role.wireValue,
          senderName: s.user.name,
        ),
    ];

    final updated = old.copyWith(
      isClosed: isResolved,
      isResolved: isResolved,
      lastMessage: cleanReply.isNotEmpty ? cleanReply : old.lastMessage,
      totalMessageCount: nextMessages.length,
      messages: nextMessages,
    );
    list[idx] = updated;
    return updated;
  }
}

final class _StoredQuiz {
  _StoredQuiz({
    required this.quizId,
    required this.schoolId,
    required this.subjectId,
    required this.subjectTitle,
    required this.chapterId,
    required this.chapterTitle,
    this.schoolDivId,
    required this.title,
    required this.description,
    required this.timeLimitSeconds,
    required this.isPublished,
    required this.questions,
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
  final bool isPublished;
  final List<QuizQuestionModel> questions;

  int get totalPoints {
    var sum = 0;
    for (final q in questions) {
      sum += q.points;
    }
    return sum;
  }

  QuizDeckSummary toSummary() => QuizDeckSummary(
    quizId: quizId,
    schoolId: schoolId,
    subjectId: subjectId,
    subjectTitle: subjectTitle,
    chapterId: chapterId,
    chapterTitle: chapterTitle,
    schoolDivId: schoolDivId,
    title: title,
    description: description,
    timeLimitSeconds: timeLimitSeconds,
    totalPoints: totalPoints,
    questionCount: questions.length,
    isPublished: isPublished,
  );
}

final class _StoredVideoLecture {
  const _StoredVideoLecture({
    required this.createdByPrimeId,
    required this.lecture,
  });

  final int createdByPrimeId;
  final VideoLectureModel lecture;
}

final class _StoredFlashcard {
  const _StoredFlashcard({required this.schoolId, required this.card});

  final int schoolId;
  final FlashcardDeckCard card;
}

final class _StoredConvGame {
  _StoredConvGame({
    required this.conversationGameId,
    required this.schoolId,
    required this.title,
    required this.isClosed,
    required this.players,
    required this.activeTurn,
    required this.turnHistory,
  });

  final int conversationGameId;
  final int schoolId;
  final String title;
  final bool isClosed;
  final List<ConversationGamePlayer> players;
  ConversationActiveTurn? activeTurn;
  final List<ConversationTurnHistoryEntry> turnHistory;

  ConversationGameSummary toSummary() => ConversationGameSummary(
    conversationGameId: conversationGameId,
    schoolId: schoolId,
    title: title,
    isClosed: isClosed,
    players: List<ConversationGamePlayer>.of(players),
  );

  ConversationGameDetail toDetail() => ConversationGameDetail(
    conversationGameId: conversationGameId,
    schoolId: schoolId,
    title: title,
    isClosed: isClosed,
    players: List<ConversationGamePlayer>.of(players),
    activeTurn: activeTurn,
    turnHistory: List<ConversationTurnHistoryEntry>.of(turnHistory),
  );
}

final class _StoredLibraryItem {
  const _StoredLibraryItem({required this.schoolId, required this.item});

  final int schoolId;
  final LibraryContentItem item;
}

final class _StoredFeedback {
  _StoredFeedback({required this.session, required this.ratingsByPrime});

  SmileFeedbackSession session;
  final Map<int, int> ratingsByPrime;
}
