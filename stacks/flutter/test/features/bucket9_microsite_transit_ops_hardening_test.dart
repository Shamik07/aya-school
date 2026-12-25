import 'package:flutter/material.dart';
import 'package:flutter_aya/core/api/api_exception.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/diagnostics/diagnostics.dart';
import 'package:flutter_aya/core/microsite_transit/mock_microsite_transit_api.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/features/campus_ops/campus_ops_view_model.dart';
import 'package:flutter_aya/features/home/guest_explorer_view.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('Bucket 9 Security & RBAC Hardening', () {
    test(
      'Junior Kids are blocked from medical emergencies and GPS pings',
      () async {
        final authApi = MockAuthApi();
        await authApi.signIn(
          identifier: MockAuthApi.juniorIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final api = MockMicrositeTransitApi(authApi: authApi);

        await expectLater(
          () => api.listMedicalProfiles(),
          throwsA(
            isA<ApiException>().having((e) => e.statusCode, 'status', 403),
          ),
        );
        await expectLater(
          () => api.pingStudentLocation(1001, lat: 19.076, lng: 72.877),
          throwsA(
            isA<ApiException>().having((e) => e.statusCode, 'status', 403),
          ),
        );
      },
    );

    test('Transport staff (staff_type_d) cannot read medical PII', () async {
      final authApi = MockAuthApi();
      await authApi.signIn(
        identifier: MockAuthApi.staffTransportIdentifier,
        password: MockAuthApi.demoPassword,
      );
      final api = MockMicrositeTransitApi(authApi: authApi);

      await expectLater(
        () => api.listMedicalProfiles(),
        throwsA(isA<ApiException>().having((e) => e.statusCode, 'status', 403)),
      );
      await expectLater(
        () => api.getMedicalProfile('student', 1001),
        throwsA(isA<ApiException>().having((e) => e.statusCode, 'status', 403)),
      );
    });

    test('Guardian cannot emit student GPS pings', () async {
      final authApi = MockAuthApi();
      await authApi.signIn(
        identifier: MockAuthApi.guardianIdentifier,
        password: MockAuthApi.demoPassword,
      );
      final api = MockMicrositeTransitApi(authApi: authApi);

      await expectLater(
        () => api.pingStudentLocation(1001, lat: 19.076, lng: 72.877),
        throwsA(isA<ApiException>().having((e) => e.statusCode, 'status', 403)),
      );
    });

    test(
      'Diagnostics tab and API are restricted strictly to main_admin',
      () async {
        final authApi = MockAuthApi();
        await authApi.signIn(
          identifier: MockAuthApi.principalIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final principalMicrositeApi = MockMicrositeTransitApi(authApi: authApi);
        final principalVm = CampusOpsViewModel(
          authApi,
          MockOpsApi(authApi: authApi),
          principalMicrositeApi,
          const NoopDiagnostics(),
        );
        expect(principalVm.canViewDiagnostics, isFalse);
        await expectLater(
          () => principalMicrositeApi.getSystemDiagnostics(),
          throwsA(
            isA<ApiException>().having((e) => e.statusCode, 'status', 403),
          ),
        );

        await authApi.signIn(
          identifier: MockAuthApi.founderIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final founderMicrositeApi = MockMicrositeTransitApi(authApi: authApi);
        final founderVm = CampusOpsViewModel(
          authApi,
          MockOpsApi(authApi: authApi),
          founderMicrositeApi,
          const NoopDiagnostics(),
        );
        expect(founderVm.canViewDiagnostics, isTrue);
        final diag = await founderMicrositeApi.getSystemDiagnostics();
        expect(diag.status, 'ok');
      },
    );

    testWidgets('GuestExplorerView exposes View School Page link', (
      tester,
    ) async {
      await tester.binding.setSurfaceSize(const Size(1280, 800));
      addTearDown(() => tester.binding.setSurfaceSize(null));
      final authApi = MockAuthApi();
      await tester.pumpWidget(
        MaterialApp(
          home: GuestExplorerView(
            authApi: authApi,
            opsApi: MockOpsApi(authApi: authApi),
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.text('View School Page'), findsOneWidget);
    });
  });
}
