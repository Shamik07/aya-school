import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_aya/core/auth/auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/diagnostics/diagnostics.dart';
import 'package:flutter_aya/core/learning/mock_learning_engine_api.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/features/learning/learning_hub_view_model.dart';
import 'package:flutter_test/flutter_test.dart';

class _FakeAuthApi implements AuthApi {
  _FakeAuthApi(this._session);

  final Session? _session;

  @override
  Session? get currentSession => _session;

  @override
  dynamic noSuchMethod(Invocation invocation) => super.noSuchMethod(invocation);
}

Session _sessionFor({
  required AyaRole role,
  required String subRole,
  int primeId = 500,
  int schoolId = 1,
}) {
  final ctx = ActiveContext(
    schoolId: schoolId,
    schoolName: 'Demo School',
    role: role,
    subRole: subRole,
    primeId: primeId,
  );
  return Session(
    user: const UserSummary(
      userId: 1,
      name: 'Test User',
      email: 'test@aya.example.test',
    ),
    activeContext: ctx,
    memberships: const <SchoolMembership>[],
  );
}

void main() {
  group('Bucket 4 Learning & Library Hardening', () {
    test('LearningHubViewModel enforces granular RBAC capabilities', () {
      final kidsAuth = _FakeAuthApi(
        _sessionFor(role: AyaRole.juniorKids, subRole: 'junior_kids'),
      );
      final kidsVm = LearningHubViewModel(
        kidsAuth,
        MockOpsApi(authApi: kidsAuth),
        MockLearningEngineApi(authApi: kidsAuth),
        const NoopDiagnostics(),
      );
      expect(kidsVm.canPlayTimedQuizzes, isFalse);
      expect(kidsVm.canPlayConversationGames, isFalse);
      expect(kidsVm.effectiveLibraryKidFriendlyOnly, isTrue);
      expect(kidsVm.canManageOwnContent, isFalse);
      expect(kidsVm.canPublishGlobalContent, isFalse);

      final teacherAuth = _FakeAuthApi(
        _sessionFor(role: AyaRole.teacher, subRole: 'teacher_type_a'),
      );
      final teacherVm = LearningHubViewModel(
        teacherAuth,
        MockOpsApi(authApi: teacherAuth),
        MockLearningEngineApi(authApi: teacherAuth),
        const NoopDiagnostics(),
      );
      expect(teacherVm.canManageOwnContent, isTrue);
      expect(teacherVm.canManageSchoolContent, isFalse);
      expect(teacherVm.canPublishGlobalContent, isFalse);
      expect(teacherVm.canAwardBadges, isTrue);

      final mainAuth = _FakeAuthApi(
        _sessionFor(role: AyaRole.mainAdmin, subRole: 'main_admin'),
      );
      final mainVm = LearningHubViewModel(
        mainAuth,
        MockOpsApi(authApi: mainAuth),
        MockLearningEngineApi(authApi: mainAuth),
        const NoopDiagnostics(),
      );
      expect(mainVm.canPublishGlobalContent, isTrue);
      expect(mainVm.canManageSchoolContent, isTrue);
    });

    testWidgets('AppFlipCard3D flips on Space key press', (tester) async {
      bool flipped = false;
      await tester.pumpWidget(
        MaterialApp(
          home: Scaffold(
            body: AppFlipCard3D(
              autofocus: true,
              front: const Text('Front Prompt'),
              back: const Text('Back Answer'),
              onFlipChanged: (next) => flipped = next,
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();

      await tester.sendKeyEvent(LogicalKeyboardKey.space);
      await tester.pumpAndSettle();

      expect(flipped, isTrue);
    });
  });
}
