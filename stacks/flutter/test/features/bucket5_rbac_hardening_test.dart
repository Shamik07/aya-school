import 'package:flutter_aya/core/auth/auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/diagnostics/diagnostics.dart';
import 'package:flutter_aya/core/dms/dms_models.dart';
import 'package:flutter_aya/core/dms/file_download_adapter.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/core/ops/ops_models.dart';
import 'package:flutter_aya/features/dms/dms_detail_view_model.dart';
import 'package:flutter_aya/features/dms/dms_view_model.dart';
import 'package:flutter_aya/features/school_ops/school_ops_view_model.dart';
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

DmsDocument _doc({
  required int documentId,
  required int createdByPrimeId,
  DmsVisibilityScope scope = DmsVisibilityScope.classLevel,
}) {
  return DmsDocument(
    documentId: documentId,
    schoolId: 1,
    title: 'Sample Doc',
    category: 'general',
    visibilityScope: scope,
    createdByPrimeId: createdByPrimeId,
  );
}

SchoolUserDirectoryItem _dirUser({
  required int primeId,
  required String role,
  String? subRole,
}) {
  return SchoolUserDirectoryItem(
    primeId: primeId,
    accountId: primeId,
    role: role,
    subRole: subRole,
    fullName: 'User $primeId',
  );
}

void main() {
  group('Bucket 5 RBAC Hardening', () {
    test('DmsRbacPolicy fails closed for unassigned staff', () {
      final ctx = _sessionFor(role: AyaRole.staff, subRole: '').activeContext;

      expect(DmsRbacPolicy.resolveEffectiveStaffDepartment(ctx), isNull);
      expect(DmsRbacPolicy.canWriteDms(ctx), isFalse);
      expect(DmsRbacPolicy.isBackOfficeOrAdmin(ctx), isFalse);
      expect(
        DmsRbacPolicy.canAccessScope(ctx, DmsVisibilityScope.school),
        isFalse,
      );
      expect(
        DmsRbacPolicy.canAccessScope(ctx, DmsVisibilityScope.admissionsOffice),
        isFalse,
      );
      expect(DmsRbacPolicy.permittedDepartmentPills(ctx), isEmpty);
      expect(
        DmsRbacPolicy.defaultUploadScope(ctx),
        DmsVisibilityScope.privateScope,
      );
    });

    test(
      'DmsDetailViewModel restricts teachers to own docs and validates expiry',
      () async {
        final auth = _FakeAuthApi(
          _sessionFor(
            role: AyaRole.teacher,
            subRole: 'teacher_type_a',
            primeId: 77,
          ),
        );
        final vm = DmsDetailViewModel(
          auth,
          MockDmsApi(authApi: auth),
          MemoryFileDownloadAdapter(),
          const NoopDiagnostics(),
          documentId: 1,
        );

        vm.document = _doc(documentId: 1, createdByPrimeId: 77);
        expect(vm.canWrite, isTrue);

        vm.document = _doc(documentId: 2, createdByPrimeId: 99);
        expect(vm.canWrite, isFalse);

        vm.document = _doc(documentId: 1, createdByPrimeId: 77);
        final ok = await vm.updateMeta(
          title: 'Lesson Plan',
          category: 'syllabus',
          visibilityScope: DmsVisibilityScope.classLevel,
          expiresAt: '22-12-2026',
        );
        expect(ok, isFalse);
        expect(vm.actionMessage, 'Expiry date must use YYYY-MM-DD.');
      },
    );

    test(
      'SchoolOpsViewModel enforces target-role privilege ceilings and self-block guard',
      () {
        final registrarAuth = _FakeAuthApi(
          _sessionFor(
            role: AyaRole.staff,
            subRole: 'staff_type_a',
            primeId: 101,
          ),
        );
        final registrarVm = SchoolOpsViewModel(
          registrarAuth,
          MockOpsApi(authApi: registrarAuth),
          const NoopDiagnostics(),
        );
        expect(registrarVm.canProvisionRole('student'), isTrue);
        expect(registrarVm.canProvisionRole('guardian'), isTrue);
        expect(registrarVm.canProvisionRole('teacher'), isFalse);
        expect(registrarVm.canProvisionRole('school_admin'), isFalse);

        final hrAuth = _FakeAuthApi(
          _sessionFor(
            role: AyaRole.staff,
            subRole: 'staff_type_b',
            primeId: 102,
          ),
        );
        final hrVm = SchoolOpsViewModel(
          hrAuth,
          MockOpsApi(authApi: hrAuth),
          const NoopDiagnostics(),
        );
        expect(hrVm.canProvisionRole('teacher'), isTrue);
        expect(hrVm.canProvisionRole('staff'), isTrue);
        expect(hrVm.canProvisionRole('student'), isFalse);
        expect(hrVm.canProvisionRole('principal'), isFalse);
        expect(
          hrVm.canToggleUserStatus(_dirUser(primeId: 102, role: 'staff')),
          isFalse,
        );

        final adminAuth = _FakeAuthApi(
          _sessionFor(
            role: AyaRole.schoolAdmin,
            subRole: 'school_admin',
            primeId: 10,
          ),
        );
        final adminVm = SchoolOpsViewModel(
          adminAuth,
          MockOpsApi(authApi: adminAuth),
          const NoopDiagnostics(),
        );
        expect(adminVm.canProvisionRole('teacher'), isTrue);
        expect(adminVm.canProvisionRole('main_admin'), isFalse);
        expect(
          adminVm.canToggleUserStatus(
            _dirUser(primeId: 10, role: 'school_admin'),
          ),
          isFalse,
        );
        expect(
          adminVm.canToggleUserStatus(_dirUser(primeId: 1, role: 'main_admin')),
          isFalse,
        );
      },
    );

    test(
      'DmsViewModel hides Original Custody for HR staff and shows it for Registrar',
      () {
        final hrAuth = _FakeAuthApi(
          _sessionFor(
            role: AyaRole.staff,
            subRole: 'staff_type_b',
            primeId: 102,
          ),
        );
        final hrVm = DmsViewModel(
          hrAuth,
          MockDmsApi(authApi: hrAuth),
          MemoryFileDownloadAdapter(),
          const NoopDiagnostics(),
        );
        expect(hrVm.availableTabs, isNot(contains(DmsWorkspaceTab.custody)));
        expect(hrVm.availableTabs, contains(DmsWorkspaceTab.dispatch));
        expect(hrVm.availableTabs, contains(DmsWorkspaceTab.radar));

        final registrarAuth = _FakeAuthApi(
          _sessionFor(
            role: AyaRole.staff,
            subRole: 'staff_type_a',
            primeId: 101,
          ),
        );
        final registrarVm = DmsViewModel(
          registrarAuth,
          MockDmsApi(authApi: registrarAuth),
          MemoryFileDownloadAdapter(),
          const NoopDiagnostics(),
        );
        expect(registrarVm.availableTabs, contains(DmsWorkspaceTab.custody));
      },
    );
  });
}
