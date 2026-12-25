import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/config/org_vocabulary.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/features/settings/dms_storage_settings_sheet.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('OrgVocabulary switches labels cleanly for General NGO profile', () {
    const schoolVocab = OrgVocabulary(AyaOrgProfile.school);
    const ngoVocab = OrgVocabulary(AyaOrgProfile.ngoGeneral);

    expect(schoolVocab.vaultTitle, 'Document Management');
    expect(ngoVocab.vaultTitle, 'NGO Document Vault');
    expect(
      ngoVocab.departmentLabel('accounts_finance', 'Accounts & Finance'),
      'Grants, Donors & Finance',
    );
    expect(
      ngoVocab.departmentLabel(
        'operations_compliance',
        'Transport & Compliance',
      ),
      'Statutory & FCRA Compliance',
    );
  });

  testWidgets(
    'DmsStorageSettingsSheet switches to Google Drive, updates upload limit, and seeds NGO starter pack',
    (tester) async {
      final authApi = MockAuthApi(latency: Duration.zero);
      await authApi.signIn(
        identifier: 'admin.dev@aya.example.test',
        password: 'AyaDemo!2026',
      );
      await authApi.switchContext(schoolId: 2, role: AyaRole.schoolAdmin);
      final dmsApi = MockDmsApi(authApi: authApi, latency: Duration.zero);

      await tester.pumpWidget(
        MaterialApp(
          home: Scaffold(body: DmsStorageSettingsSheet(dmsApi: dmsApi)),
        ),
      );
      await tester.pumpAndSettle();

      expect(
        find.text('Document Storage & Organization Profile'),
        findsOneWidget,
      );

      // Switch to General NGO / Trust and seed starter pack
      await tester.tap(find.text('General NGO / Trust'));
      await tester.pumpAndSettle();
      await tester.tap(
        find.text('Load NGO Statutory Starter Pack (12A / 80G / FCRA)'),
      );
      await tester.pumpAndSettle();
      expect(find.textContaining('NGO Starter Pack ready'), findsOneWidget);

      // Switch to Google Drive and select 50 MiB upload limit
      await tester.tap(find.text('Google Drive'));
      await tester.pumpAndSettle();
      expect(find.text('Google Shared Drive ID'), findsOneWidget);

      await tester.enterText(
        find.widgetWithText(TextField, 'Google Shared Drive ID'),
        '0ABcDeFgHiJkLmNoPqR',
      );
      await tester.scrollUntilVisible(
        find.text('50 MiB'),
        200,
        scrollable: find.byType(Scrollable).first,
      );
      await tester.tap(find.text('50 MiB'));
      await tester.pumpAndSettle();

      await tester.scrollUntilVisible(
        find.text('Save Configuration'),
        200,
        scrollable: find.byType(Scrollable).first,
      );
      await tester.tap(find.text('Save Configuration'));
      await tester.pumpAndSettle();

      expect(
        find.textContaining('Google Workspace Shared Drive (max 50 MiB/file)'),
        findsOneWidget,
      );

      final saved = await dmsApi.getStorageConfig();
      expect(saved.storageDriver, 'google_drive');
      expect(saved.orgProfile, 'ngo_general');
      expect(saved.maxUploadBytes, 50 * 1024 * 1024);
    },
  );
}
