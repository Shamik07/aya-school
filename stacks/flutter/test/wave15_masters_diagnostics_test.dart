import 'dart:convert';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/diagnostics/diagnostics.dart';
import 'package:flutter_aya/core/diagnostics/sentry_diagnostics.dart';
import 'package:flutter_aya/core/dms/file_download_adapter.dart';
import 'package:flutter_aya/core/dms/file_picker_adapter.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/masters/masters_lookup.dart';
import 'package:flutter_aya/core/masters/mock_masters_api.dart';
import 'package:flutter_aya/features/dms/dms_upload_sheet.dart';
import 'package:flutter_aya/features/dms/dms_view_model.dart';
import 'package:flutter_aya/features/settings/school_masters_sheet.dart';

void main() {
  test(
    'SentryDiagnostics parses DSN, buffers breadcrumbs, and scrubs PII',
    () async {
      http.Request? captured;
      final client = MockClient((req) async {
        captured = req;
        return http.Response('{"id":"1"}', 200);
      });

      final diag = SentryDiagnostics.fromDsn(
        'https://abc123@o1.ingest.sentry.io/99',
        environment: 'production',
        release: '1.5.0',
        client: client,
      );
      expect(diag, isNotNull);

      diag!.record(DiagnosticEvent.authSignInSucceeded);
      final ok = await diag.sendError(
        DiagnosticEvent.appError,
        StateError('Oops for student@aya.example.test +919876543210'),
        StackTrace.current,
      );

      expect(ok, isTrue);
      expect(captured, isNotNull);
      expect(
        captured!.url.toString(),
        'https://o1.ingest.sentry.io/api/99/store/',
      );
      expect(captured!.body, isNot(contains('student@aya.example.test')));
      expect(captured!.body, contains('[redacted-email]'));
      final body = jsonDecode(captured!.body) as Map<String, dynamic>;
      final crumbs =
          ((body['breadcrumbs'] as Map<String, dynamic>)['values'] as List);
      expect(crumbs.length, 1);
    },
  );

  test('MockMastersApi supports override and revert', () async {
    final api = MockMastersApi();
    final created = await api.upsertMasterValue(
      category: 'leave_type',
      code: 'sick',
      label: 'Medical Leave',
    );
    expect(created.isSchoolOverride, isTrue);

    final action = await api.deleteMasterValue(
      category: 'leave_type',
      id: created.id,
    );
    expect(action, 'reverted_to_global');
  });

  testWidgets('SchoolMastersSheet renders all 3 tabs and activates year', (
    tester,
  ) async {
    final api = MockMastersApi();
    await tester.pumpWidget(
      MaterialApp(
        theme: AppTheme.light,
        home: Scaffold(body: SchoolMastersSheet(mastersApi: api)),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.text('Academic Years'), findsOneWidget);
    expect(find.text('Fee Heads'), findsOneWidget);
    expect(find.text('Dropdown Lists'), findsOneWidget);
    expect(find.text('Activate'), findsOneWidget);

    await tester.tap(find.text('Activate'));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Fee Heads'));
    await tester.pumpAndSettle();
    expect(find.text('Tuition Fee'), findsOneWidget);

    await tester.tap(find.text('Dropdown Lists'));
    await tester.pumpAndSettle();
    expect(find.text('Sick Leave'), findsOneWidget);
  });

  test('MastersLookup caches values and refreshes after invalidate', () async {
    final api = MockMastersApi();
    final lookup = MastersLookup(api);
    final fallback = MastersLookup.fallbackItems('dms_category', const [
      ('general', 'General Fallback'),
    ]);

    final initial = await lookup.getCategory(
      'dms_category',
      fallback: fallback,
    );
    expect(initial.any((i) => i.code == 'medical_clearance'), isFalse);

    await api.upsertMasterValue(
      category: 'dms_category',
      code: 'medical_clearance',
      label: 'Medical Clearance',
    );
    final stillCached = await lookup.getCategory(
      'dms_category',
      fallback: fallback,
    );
    expect(stillCached.any((i) => i.code == 'medical_clearance'), isFalse);

    lookup.invalidate('dms_category');
    final refreshed = await lookup.getCategory(
      'dms_category',
      fallback: fallback,
    );
    expect(refreshed.any((i) => i.code == 'medical_clearance'), isTrue);
  });

  testWidgets('DMS upload sheet displays live custom master category', (
    tester,
  ) async {
    final auth = MockAuthApi();
    await auth.signIn(
      identifier: MockAuthApi.adminIdentifier,
      password: MockAuthApi.demoPassword,
    );
    final dmsApi = MockDmsApi(authApi: auth);
    final mastersApi = MockMastersApi();
    await mastersApi.upsertMasterValue(
      category: 'dms_category',
      code: 'medical_clearance',
      label: 'Medical Clearance',
    );
    final model = DmsViewModel(
      auth,
      dmsApi,
      MemoryFileDownloadAdapter(),
      const NoopDiagnostics(),
    );

    await tester.pumpWidget(
      MaterialApp(
        theme: AppTheme.light,
        home: Builder(
          builder:
              (context) => Scaffold(
                body: ElevatedButton(
                  onPressed:
                      () => showDmsUploadSheet(
                        context: context,
                        model: model,
                        filePicker: MemoryFilePickerAdapter(),
                        mastersApi: mastersApi,
                      ),
                  child: const Text('Open Upload'),
                ),
              ),
        ),
      ),
    );
    await tester.tap(find.text('Open Upload'));
    await tester.pumpAndSettle();

    expect(find.text('Medical Clearance'), findsOneWidget);
  });
}
