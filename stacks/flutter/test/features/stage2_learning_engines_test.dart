import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/diagnostics/diagnostics.dart';
import 'package:flutter_aya/core/learning/learning_engine_models.dart';
import 'package:flutter_aya/core/learning/mock_learning_engine_api.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/features/feedback/feedback_view.dart';
import 'package:flutter_aya/features/feedback/feedback_view_model.dart';
import 'package:flutter_aya/features/learning/learning_hub_view.dart';
import 'package:flutter_aya/features/learning/learning_hub_view_model.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  Future<(MockAuthApi, MockOpsApi, MockLearningEngineApi)>
  buildSignedInServices(String identifier) async {
    final authApi = MockAuthApi();
    await authApi.signIn(
      identifier: identifier,
      password: MockAuthApi.demoPassword,
    );
    final opsApi = MockOpsApi(authApi: authApi);
    final learningApi = MockLearningEngineApi(authApi: authApi, opsApi: opsApi);
    return (authApi, opsApi, learningApi);
  }

  testWidgets(
    'S2.1 Timed Quiz Gameplay Arena plays end-to-end with AppCountdownTimerPill, AppRadialScoreGauge breakdown, and leaderboard on mobile (390x844)',
    (tester) async {
      tester.view.physicalSize = const Size(390, 844);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final (authApi, opsApi, learningApi) = await buildSignedInServices(
        MockAuthApi.studentIdentifier,
      );

      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: LearningHubView(
            authApi: authApi,
            opsApi: opsApi,
            learningEngineApi: learningApi,
          ),
        ),
      );
      await tester.pumpAndSettle();

      await tester.ensureVisible(find.text('Quizzes'));
      await tester.tap(find.text('Quizzes'));
      await tester.pumpAndSettle();

      expect(find.text('Fractions & Decimals Speed Challenge'), findsOneWidget);

      final playBtn = find.text('Play Timed Quiz').first;
      await tester.ensureVisible(playBtn);
      await tester.tap(playBtn);
      await tester.pumpAndSettle();

      // Verify live countdown pill and Question 1 of 3
      expect(find.byType(AppCountdownTimerPill), findsOneWidget);
      expect(find.textContaining('Question 1 of 3'), findsOneWidget);
      expect(find.text('Which fraction is equivalent to 1/2?'), findsOneWidget);

      // Q1 -> A (2/4)
      await tester.tap(find.byKey(const ValueKey<String>('quiz_option_a')));
      await tester.pumpAndSettle();
      await tester.ensureVisible(find.text('Next Question'));
      await tester.tap(find.text('Next Question'));
      await tester.pumpAndSettle();

      // Q2 -> B (3/4)
      expect(find.textContaining('Question 2 of 3'), findsOneWidget);
      await tester.tap(find.byKey(const ValueKey<String>('quiz_option_b')));
      await tester.pumpAndSettle();
      await tester.ensureVisible(find.text('Next Question'));
      await tester.tap(find.text('Next Question'));
      await tester.pumpAndSettle();

      // Q3 -> C (0.60) & Submit Quiz
      expect(find.textContaining('Question 3 of 3'), findsOneWidget);
      await tester.tap(find.byKey(const ValueKey<String>('quiz_option_c')));
      await tester.pumpAndSettle();
      await tester.ensureVisible(find.text('Submit Quiz'));
      await tester.tap(find.text('Submit Quiz'));
      await tester.pumpAndSettle();

      // Result gauge + explanations + leaderboard
      expect(find.byType(AppRadialScoreGauge), findsOneWidget);
      expect(find.text('30 / 30 pts'), findsOneWidget);
      expect(find.text('3 / 3 Correct'), findsOneWidget);
      expect(
        find.textContaining('Multiplying numerator and denominator of 1/2'),
        findsOneWidget,
      );

      await tester.ensureVisible(find.text('View Quiz Leaderboard'));
      await tester.tap(find.text('View Quiz Leaderboard'));
      await tester.pumpAndSettle();

      expect(find.text('Quiz Leaderboard'), findsWidgets);
      expect(find.text('150 pts'), findsWidgets);
    },
  );

  testWidgets(
    'S2.2 Video Lecture Player pauses at timestamped Pop-Quiz checkpoint, scores answer, and unlocks playback continuation (390x844)',
    (tester) async {
      tester.view.physicalSize = const Size(390, 844);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final (authApi, opsApi, learningApi) = await buildSignedInServices(
        MockAuthApi.studentIdentifier,
      );

      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: LearningHubView(
            authApi: authApi,
            opsApi: opsApi,
            learningEngineApi: learningApi,
          ),
        ),
      );
      await tester.pumpAndSettle();

      await tester.ensureVisible(find.text('Videos & Pop-Quizzes'));
      await tester.tap(find.text('Videos & Pop-Quizzes'));
      await tester.pumpAndSettle();

      expect(
        find.text('Visualizing Equivalent Fractions & Number Lines'),
        findsOneWidget,
      );

      final watchBtn = find.text('Watch & Answer Checkpoints').first;
      await tester.ensureVisible(watchBtn);
      await tester.tap(watchBtn);
      await tester.pumpAndSettle();

      // Jump to first unanswered checkpoint (45s) -> auto-pauses and pops quiz
      await tester.tap(find.text('Next Checkpoint'));
      await tester.pumpAndSettle();

      expect(find.text('Paused at Pop-Quiz Checkpoint'), findsOneWidget);
      expect(find.byType(AppCountdownTimerPill), findsOneWidget);
      expect(
        find.textContaining('split into 8 equal parts and 4 are shaded'),
        findsOneWidget,
      );

      final optB = find.byKey(const ValueKey<String>('pop_quiz_option_b'));
      await tester.ensureVisible(optB);
      await tester.tap(optB);
      await tester.pumpAndSettle();

      final submitBtn = find.text('Submit Checkpoint Answer');
      await tester.ensureVisible(submitBtn);
      await tester.tap(submitBtn);
      await tester.pumpAndSettle();

      expect(find.text('Correct! +10 pts'), findsOneWidget);
      expect(
        find.textContaining('covers exactly half (1/2) of the bar'),
        findsOneWidget,
      );
      expect(find.text('Continue Video'), findsOneWidget);

      // Close modal cleanly so no playback timer stays active
      await tester.tap(find.byIcon(Icons.close));
      await tester.pumpAndSettle();
    },
  );

  testWidgets(
    'S2.3 3D Flip-Card Flashcard deck flips AppFlipCard3D and toggles Star Favorite filter on desktop (1280x800)',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final (authApi, opsApi, learningApi) = await buildSignedInServices(
        MockAuthApi.studentIdentifier,
      );

      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: LearningHubView(
            authApi: authApi,
            opsApi: opsApi,
            learningEngineApi: learningApi,
          ),
        ),
      );
      await tester.pumpAndSettle();

      await tester.ensureVisible(find.text('Flashcards'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Flashcards'));
      await tester.pumpAndSettle();

      expect(find.byType(AppFlipCard3D), findsOneWidget);
      expect(find.text('What is a proper fraction?'), findsOneWidget);

      // Flip 3D flashcard to reveal answer
      await tester.tap(find.text('Flip Card'));
      await tester.pumpAndSettle();
      expect(
        find.textContaining('numerator is strictly less than its denominator'),
        findsOneWidget,
      );

      // Star as favorite via AppFlipCard3D header star button
      await tester.tap(find.byTooltip('Add to favorites'));
      await tester.pumpAndSettle();
      expect(find.byTooltip('Remove from favorites'), findsOneWidget);

      // Filter by Favorites Only
      await tester.tap(find.text('Favorites Only'));
      await tester.pumpAndSettle();
      expect(find.text('1 / 1'), findsOneWidget);
      expect(find.text('What is a proper fraction?'), findsOneWidget);
    },
  );

  testWidgets(
    'S2.4 Turn-Based Conversation Game scores word-match bonus turn and renders leaderboard (390x844)',
    (tester) async {
      tester.view.physicalSize = const Size(390, 844);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final (authApi, opsApi, learningApi) = await buildSignedInServices(
        MockAuthApi.studentIdentifier,
      );

      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: LearningHubView(
            authApi: authApi,
            opsApi: opsApi,
            learningEngineApi: learningApi,
          ),
        ),
      );
      await tester.pumpAndSettle();

      await tester.ensureVisible(find.text('Conversations'));
      await tester.tap(find.text('Conversations'));
      await tester.pumpAndSettle();

      expect(find.text('Target Word: Equivalent'), findsOneWidget);

      final input = find.widgetWithText(
        TextFormField,
        'Compose Sentence Using Target Word',
      );
      await tester.ensureVisible(input);
      await tester.enterText(
        input,
        'Two-fourths and one-half are equivalent fractions on a number line.',
      );
      await tester.ensureVisible(find.text('Play Turn'));
      await tester.tap(find.text('Play Turn'));
      await tester.pumpAndSettle();

      expect(find.text('Word-Match Bonus! +15 pts'), findsOneWidget);
      expect(
        find.text(
          'Two-fourths and one-half are equivalent fractions on a number line.',
        ),
        findsOneWidget,
      );

      final lbBtn = find.text('Game Leaderboard');
      await tester.ensureVisible(lbBtn);
      await tester.tap(lbBtn);
      await tester.pumpAndSettle();

      expect(find.text('Conversation Game Leaderboard'), findsOneWidget);
      expect(find.text('30 pts'), findsOneWidget);
    },
  );

  testWidgets(
    'S2.5, S2.6 & S2.9 Teacher joins LiveKit Classroom + posts Session Chat, adds Lesson Plan page, manages 4-Tab Library CMS, and grades student assignment on desktop (1280x800)',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final (authApi, opsApi, learningApi) = await buildSignedInServices(
        MockAuthApi.teacherIdentifier,
      );

      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: LearningHubView(
            authApi: authApi,
            opsApi: opsApi,
            learningEngineApi: learningApi,
          ),
        ),
      );
      await tester.pumpAndSettle();

      // 1. S2.9 Per-Student Assignment Grading
      await tester.tap(find.text('Manage / Grade Submissions'));
      await tester.pumpAndSettle();
      expect(find.text('Rohan Patel'), findsOneWidget);
      await tester.tap(find.text('Grade'));
      await tester.pumpAndSettle();
      await tester.enterText(find.widgetWithText(TextFormField, 'Marks'), '94');
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Teacher Feedback'),
        'Great fraction models!',
      );
      await tester.tap(find.text('Save Grade'));
      await tester.pumpAndSettle();
      expect(find.textContaining('Score: 94/100 (A+)'), findsOneWidget);

      // 2. S2.6 LiveKit Classroom Stage + Side-by-Side Live Session Chat
      await tester.tap(find.text('Sessions'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Join Live Classroom').first);
      await tester.pumpAndSettle();

      expect(find.text('Live Classroom'), findsOneWidget);
      expect(find.text('Host'), findsOneWidget);
      expect(find.text('Live Session Chat'), findsOneWidget);

      await tester.enterText(
        find.widgetWithText(TextFormField, 'Session Chat Message'),
        'Let us compare 3/4 and 6/8 on the board!',
      );
      await tester.tap(find.text('Send'));
      await tester.pumpAndSettle();
      expect(
        find.text('Let us compare 3/4 and 6/8 on the board!'),
        findsOneWidget,
      );

      await tester.tap(find.byIcon(Icons.close));
      await tester.pumpAndSettle();

      // 3. S2.6 Multi-Page Lesson Planner — Add Page 4
      await tester.ensureVisible(find.text('Plans & Badges'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Plans & Badges'));
      await tester.pumpAndSettle();
      expect(find.text('Page 1'), findsOneWidget);
      expect(find.text('Page 3'), findsOneWidget);

      await tester.tap(find.text('Add Page'));
      await tester.pumpAndSettle();
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Page Content & Instructions'),
        'Homework extension: compare 5/6 and 7/8 with number lines.',
      );
      await tester.tap(find.text('Save Page'));
      await tester.pumpAndSettle();

      expect(find.text('Page 4'), findsOneWidget);
      expect(
        find.text('Homework extension: compare 5/6 and 7/8 with number lines.'),
        findsOneWidget,
      );

      // 4. S2.5 4-Tab Digital Library Content CMS
      await tester.tap(find.text('Library'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Games'));
      await tester.pumpAndSettle();
      expect(find.text('Number Rocket Puzzle'), findsOneWidget);
      expect(find.text('Kid-Friendly'), findsWidgets);
    },
  );

  testWidgets(
    'S2.9 Student submits 5-level AppSmileRatingBar rating and views distribution on mobile (390x844)',
    (tester) async {
      tester.view.physicalSize = const Size(390, 844);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final (authApi, opsApi, learningApi) = await buildSignedInServices(
        MockAuthApi.studentIdentifier,
      );

      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: FeedbackView(
            authApi: authApi,
            opsApi: opsApi,
            learningEngineApi: learningApi,
          ),
        ),
      );
      await tester.pumpAndSettle();

      expect(find.byType(AppSmileRatingBar), findsWidgets);
      final lovedItTile =
          find.byKey(const ValueKey<String>('aya_smile_rating_5')).first;
      await tester.ensureVisible(lovedItTile);
      await tester.tap(lovedItTile);
      await tester.pumpAndSettle();

      final submitBtn = find.text('Submit Rating');
      await tester.ensureVisible(submitBtn);
      await tester.tap(submitBtn);
      await tester.pumpAndSettle();

      expect(find.text('Your rating: Loved It (5/5)'), findsOneWidget);
      expect(find.text('3 responses'), findsOneWidget);
    },
  );

  testWidgets(
    'S2.9 Teacher replies and marks student doubt resolved on desktop (1280x800)',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final (authApi, opsApi, learningApi) = await buildSignedInServices(
        MockAuthApi.teacherIdentifier,
      );

      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: FeedbackView(
            authApi: authApi,
            opsApi: opsApi,
            learningEngineApi: learningApi,
          ),
        ),
      );
      await tester.pumpAndSettle();

      await tester.tap(find.text('Doubts & Teacher Replies').first);
      await tester.pumpAndSettle();

      expect(find.text('Fraction simplification step'), findsOneWidget);
      expect(find.text('Open Doubt'), findsOneWidget);

      await tester.enterText(
        find.widgetWithText(
          TextFormField,
          'Reply to "Fraction simplification step"',
        ),
        'Yes! Dividing numerator and denominator by HCF simplifies in one step.',
      );
      await tester.tap(find.text('Reply & Mark Resolved'));
      await tester.pumpAndSettle();

      expect(find.text('Resolved'), findsOneWidget);
      expect(
        find.textContaining('Dividing numerator and denominator by HCF'),
        findsOneWidget,
      );
    },
  );

  test(
    'FeedbackViewModel RBAC restricts voting and doubt posting by role',
    () async {
      final (guardianAuth, _, guardianLearning) = await buildSignedInServices(
        MockAuthApi.guardianIdentifier,
      );
      final guardianVm = FeedbackViewModel(
        guardianAuth,
        guardianLearning,
        const NoopDiagnostics(),
      );
      expect(guardianVm.canVote, isFalse);
      expect(guardianVm.canPostDoubt, isFalse);
      expect(guardianVm.canResolveDoubts, isFalse);

      final (studentAuth, _, studentLearning) = await buildSignedInServices(
        MockAuthApi.studentIdentifier,
      );
      final studentVm = FeedbackViewModel(
        studentAuth,
        studentLearning,
        const NoopDiagnostics(),
      );
      expect(studentVm.canVote, isTrue);
      expect(studentVm.canPostDoubt, isTrue);
      expect(studentVm.canResolveDoubts, isFalse);

      final (teacherAuth, _, teacherLearning) = await buildSignedInServices(
        MockAuthApi.teacherIdentifier,
      );
      final teacherVm = FeedbackViewModel(
        teacherAuth,
        teacherLearning,
        const NoopDiagnostics(),
      );
      expect(teacherVm.canVote, isFalse);
      expect(teacherVm.canPostDoubt, isTrue);
      expect(teacherVm.canResolveDoubts, isTrue);
    },
  );

  test('LessonPlanDetailModel.isCreator governs teacher edit access', () async {
    const otherTeacherPlan = LessonPlanDetailModel(
      lessonPlanId: 10,
      schoolId: 1,
      title: 'Shared Fractions Guide',
      subjectId: 1,
      chapterId: 1,
      isCreator: false,
    );
    const ownPlan = LessonPlanDetailModel(
      lessonPlanId: 11,
      schoolId: 1,
      title: 'My Geometry Guide',
      subjectId: 1,
      chapterId: 2,
      isCreator: true,
    );

    final (
      teacherAuth,
      teacherOps,
      teacherLearning,
    ) = await buildSignedInServices(MockAuthApi.teacherIdentifier);
    final teacherVm = LearningHubViewModel(
      teacherAuth,
      teacherOps,
      teacherLearning,
      const NoopDiagnostics(),
    );
    expect(teacherVm.canEditLessonPlan(otherTeacherPlan), isFalse);
    expect(teacherVm.canEditLessonPlan(ownPlan), isTrue);

    final (
      principalAuth,
      principalOps,
      principalLearning,
    ) = await buildSignedInServices(MockAuthApi.principalIdentifier);
    final principalVm = LearningHubViewModel(
      principalAuth,
      principalOps,
      principalLearning,
      const NoopDiagnostics(),
    );
    expect(principalVm.canEditLessonPlan(otherTeacherPlan), isTrue);
    expect(principalVm.canEditLessonPlan(ownPlan), isTrue);
  });
}
