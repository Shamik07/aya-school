import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_aya/core/auth/auth_failure.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';

void main() {
  group('MockAuthApi', () {
    test(
      'signs in teacher, guardian with 2 children, and multi-school admin',
      () async {
        final auth = MockAuthApi();

        final teacher = await auth.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: MockAuthApi.demoPassword,
        );
        expect(teacher.activeContext.role, AyaRole.teacher);
        expect(teacher.activeContext.schoolId, 1);

        final guardian = await auth.signIn(
          identifier: MockAuthApi.guardianIdentifier,
          password: MockAuthApi.demoPassword,
        );
        expect(guardian.linkedChildren, hasLength(2));
        expect(guardian.activeContext.studentId, 1001);

        final switched = await auth.switchContext(
          schoolId: 1,
          role: AyaRole.guardian,
          studentId: 1002,
        );
        expect(switched.activeContext.studentId, 1002);
        expect(switched.activeStudentName, 'Rohan Patel');

        final admin = await auth.signIn(
          identifier: MockAuthApi.adminIdentifier,
          password: MockAuthApi.demoPassword,
        );
        expect(admin.memberships, hasLength(2));
        final school2 = await auth.switchContext(schoolId: 2);
        expect(school2.activeContext.schoolId, 2);
      },
    );

    test('rejects invalid password and clears session on signOut', () async {
      final auth = MockAuthApi();
      await expectLater(
        auth.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: 'wrong-password',
        ),
        throwsA(
          isA<AuthFailure>().having(
            (e) => e.reason,
            'reason',
            AuthFailureReason.invalidCredentials,
          ),
        ),
      );

      await auth.signIn(
        identifier: MockAuthApi.teacherIdentifier,
        password: MockAuthApi.demoPassword,
      );
      expect(auth.currentSession, isNotNull);
      await auth.signOut();
      expect(auth.currentSession, isNull);
    });
  });
}
