import 'package:flutter_aya/core/auth/auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/diagnostics/diagnostics.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/workflows_hiring/mock_workflows_hiring_api.dart';
import 'package:flutter_aya/core/workflows_hiring/workflows_hiring_models.dart';
import 'package:flutter_aya/features/alumni/alumni_view_model.dart';
import 'package:flutter_aya/features/vacancies/vacancies_view_model.dart';
import 'package:flutter_aya/features/workflows/workflows_view_model.dart';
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
  int userId = 1,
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
    user: UserSummary(
      userId: userId,
      name: 'Test User',
      email: 'test@aya.example.test',
    ),
    activeContext: ctx,
    memberships: const <SchoolMembership>[],
  );
}

void main() {
  group('Bucket 7 Ops, Hiring & Alumni Hardening', () {
    test('WorkflowsViewModel restricts edits to creator or admin', () {
      final teacherAuth = _FakeAuthApi(
        _sessionFor(
          role: AyaRole.teacher,
          subRole: 'teacher_type_a',
          primeId: 42,
        ),
      );
      final teacherVm = WorkflowsViewModel(
        teacherAuth,
        MockWorkflowsHiringApi(authApi: teacherAuth),
        const NoopDiagnostics(),
      );
      const ownTask = WorkflowAssignment(
        taskId: 1,
        schoolId: 1,
        title: 'Own Task',
        description: 'Desc',
        priority: WorkflowPriority.medium,
        isClosed: false,
        totalSteps: 1,
        completedSteps: 0,
        progressPercent: 0,
        assignees: <WorkflowAssigneeRecord>[
          WorkflowAssigneeRecord(
            peopleId: 1,
            employeeId: 1,
            primeId: 42,
            name: 'Me',
            isCreator: true,
          ),
        ],
      );
      const otherTask = WorkflowAssignment(
        taskId: 2,
        schoolId: 1,
        title: 'Other Task',
        description: 'Desc',
        priority: WorkflowPriority.medium,
        isClosed: false,
        totalSteps: 1,
        completedSteps: 0,
        progressPercent: 0,
        assignees: <WorkflowAssigneeRecord>[
          WorkflowAssigneeRecord(
            peopleId: 2,
            employeeId: 2,
            primeId: 99,
            name: 'Other',
            isCreator: true,
          ),
        ],
      );
      expect(teacherVm.canModifyAssignment(ownTask), isTrue);
      expect(teacherVm.canModifyAssignment(otherTask), isFalse);

      final adminAuth = _FakeAuthApi(
        _sessionFor(
          role: AyaRole.schoolAdmin,
          subRole: 'school_admin',
          primeId: 10,
        ),
      );
      final adminVm = WorkflowsViewModel(
        adminAuth,
        MockWorkflowsHiringApi(authApi: adminAuth),
        const NoopDiagnostics(),
      );
      expect(adminVm.canModifyAssignment(otherTask), isTrue);
    });

    test(
      'VacanciesViewModel restricts hiring management to HR/admin and blocks minors',
      () {
        final registrarAuth = _FakeAuthApi(
          _sessionFor(
            role: AyaRole.staff,
            subRole: 'staff_type_a',
            primeId: 101,
          ),
        );
        final registrarVm = VacanciesViewModel(
          registrarAuth,
          MockWorkflowsHiringApi(authApi: registrarAuth),
          MockDmsApi(authApi: registrarAuth),
          const NoopDiagnostics(),
        );
        expect(registrarVm.canManageSchoolVacancies, isFalse);

        final hrAuth = _FakeAuthApi(
          _sessionFor(
            role: AyaRole.staff,
            subRole: 'staff_type_b',
            primeId: 102,
          ),
        );
        final hrVm = VacanciesViewModel(
          hrAuth,
          MockWorkflowsHiringApi(authApi: hrAuth),
          MockDmsApi(authApi: hrAuth),
          const NoopDiagnostics(),
        );
        expect(hrVm.canManageSchoolVacancies, isTrue);
        expect(hrVm.canApplyAsCandidate, isFalse);

        final studentAuth = _FakeAuthApi(
          _sessionFor(role: AyaRole.student, subRole: 'student', primeId: 201),
        );
        final studentVm = VacanciesViewModel(
          studentAuth,
          MockWorkflowsHiringApi(authApi: studentAuth),
          MockDmsApi(authApi: studentAuth),
          const NoopDiagnostics(),
        );
        expect(studentVm.canApplyAsCandidate, isFalse);
        expect(studentVm.canManageSchoolVacancies, isFalse);
      },
    );

    test('AlumniViewModel blocks minors and self-approval', () {
      final studentAuth = _FakeAuthApi(
        _sessionFor(
          role: AyaRole.student,
          subRole: 'student',
          userId: 20,
          primeId: 201,
        ),
      );
      final studentVm = AlumniViewModel(
        studentAuth,
        MockWorkflowsHiringApi(authApi: studentAuth),
        const NoopDiagnostics(),
      );
      expect(studentVm.canAccessAlumni, isFalse);

      final adminAuth = _FakeAuthApi(
        _sessionFor(
          role: AyaRole.schoolAdmin,
          subRole: 'school_admin',
          userId: 10,
          primeId: 10,
        ),
      );
      final adminVm = AlumniViewModel(
        adminAuth,
        MockWorkflowsHiringApi(authApi: adminAuth),
        const NoopDiagnostics(),
      );
      expect(adminVm.canAccessAlumni, isTrue);
      const ownApp = AlumniApplicationRecord(
        applicationId: 1,
        schoolId: 1,
        userId: 10,
        applicantName: 'Admin Self',
        graduationYear: 2022,
        note: 'Self request',
        status: AlumniApplicationStatus.pending,
      );
      const otherApp = AlumniApplicationRecord(
        applicationId: 2,
        schoolId: 1,
        userId: 77,
        applicantName: 'Alumni One',
        graduationYear: 2022,
        note: 'Alumni request',
        status: AlumniApplicationStatus.pending,
      );
      expect(adminVm.canDecideApplication(ownApp), isFalse);
      expect(adminVm.canDecideApplication(otherApp), isTrue);
    });
  });
}
