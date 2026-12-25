import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/diagnostics/diagnostics.dart';
import 'package:flutter_aya/core/dms/dms_models.dart';
import 'package:flutter_aya/core/dms/file_download_adapter.dart';
import 'package:flutter_aya/core/dms/file_picker_adapter.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/finance/mock_finance_payroll_api.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/features/dms/dms_backoffice_tabs.dart';
import 'package:flutter_aya/features/dms/dms_view_model.dart';
import 'package:flutter_aya/features/fees/fees_view.dart';
import 'package:flutter_aya/features/school_ops/school_ops_view.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('200% Matching Flutter Upgrades', () {
    testWidgets(
      'Upgrade A: Bank Statement CSV Auto-Matcher dry-run, reconcile & Section 80C vault filing',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1.0;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final authApi = MockAuthApi();
        final opsApi = MockOpsApi(authApi: authApi);
        final dmsApi = MockDmsApi(authApi: authApi);
        final financeApi = MockFinancePayrollApi(
          authApi: authApi,
          dmsApi: dmsApi,
        );

        await authApi.signIn(
          identifier: MockAuthApi.adminIdentifier,
          password: MockAuthApi.demoPassword,
        );
        await authApi.switchContext(schoolId: 1);

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: FeesView(
              authApi: authApi,
              opsApi: opsApi,
              financePayrollApi: financeApi,
              dmsApi: dmsApi,
              filePicker: MemoryFilePickerAdapter(),
              fileDownloader: MemoryFileDownloadAdapter(),
            ),
          ),
        );
        await tester.pumpAndSettle();

        await tester.tap(
          find.descendant(
            of: find.byType(AyaUnderlineTabs),
            matching: find.textContaining('To Verify'),
          ),
        );
        await tester.pumpAndSettle();

        final autoMatchBtn = find.byKey(
          const ValueKey<String>('auto_match_bank_csv_btn'),
        );
        expect(autoMatchBtn, findsOneWidget);
        await tester.tap(autoMatchBtn);
        await tester.pumpAndSettle();

        await tester.tap(
          find.byKey(const ValueKey<String>('bank_csv_load_sample_btn')),
        );
        await tester.pumpAndSettle();

        await tester.tap(
          find.byKey(const ValueKey<String>('bank_csv_preview_btn')),
        );
        await tester.pumpAndSettle();

        expect(find.text('1 Matched'), findsOneWidget);
        expect(find.text('1 Amount Mismatch'), findsOneWidget);
        expect(find.text('1 Unmatched'), findsOneWidget);

        await tester.tap(
          find.byKey(const ValueKey<String>('bank_csv_reconcile_btn')),
        );
        await tester.pumpAndSettle();
        final confirmBtn = find.descendant(
          of: find.byType(AlertDialog),
          matching: find.text('Confirm Reconcile'),
        );
        expect(confirmBtn, findsOneWidget);
        await tester.tap(confirmBtn);
        await tester.pumpAndSettle();

        expect(find.textContaining('Reconciled 1 payment(s)'), findsOneWidget);
        expect(
          find.textContaining('Annual Section 80C Tuition Tax Certificate'),
          findsOneWidget,
        );
      },
    );

    testWidgets(
      'Upgrade B: Certificate Studio includes NEP 2020 360° Holistic Progress Card & generates PDF',
      (tester) async {
        expect(DmsOfficialTemplate.values.length, 20);
        expect(
          DmsOfficialTemplate.fromWire('nep_holistic_progress_card'),
          DmsOfficialTemplate.nepHolisticProgressCard,
        );

        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1.0;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final authApi = MockAuthApi();
        final dmsApi = MockDmsApi(authApi: authApi);
        await authApi.signIn(
          identifier: MockAuthApi.principalIdentifier,
          password: MockAuthApi.demoPassword,
        );

        final model = DmsViewModel(
          authApi,
          dmsApi,
          MemoryFileDownloadAdapter(),
          const NoopDiagnostics(),
        );
        await model.load();

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(body: DmsGeneratorStudioTab(model: model)),
          ),
        );
        await tester.pumpAndSettle();

        final chip = find.text('NEP 2020 Holistic Progress Card');
        expect(chip, findsOneWidget);
        await tester.ensureVisible(chip);
        await tester.tap(chip);
        await tester.pumpAndSettle();

        expect(
          find.textContaining(
            'Combines APAAR ID, attendance, exam scores, 360° evaluations, and club participation',
          ),
          findsOneWidget,
        );

        final genBtn = find.text('Generate Official PDF');
        await tester.ensureVisible(genBtn);
        await tester.tap(genBtn);
        await tester.pumpAndSettle();

        expect(model.lastGeneratedResult, isNotNull);
        expect(
          model.lastGeneratedResult!.generatedRecord.templateType,
          DmsOfficialTemplate.nepHolisticProgressCard,
        );
        expect(
          model.lastGeneratedResult!.generatedRecord.copyLabel,
          'ORIGINAL',
        );
      },
    );

    testWidgets(
      'Upgrade C: School Ops UDISE+ dry-run, campus roster import & APAAR CSV export',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1.0;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final authApi = MockAuthApi();
        final opsApi = MockOpsApi(authApi: authApi);
        final downloader = MemoryFileDownloadAdapter();

        await authApi.signIn(
          identifier: MockAuthApi.principalIdentifier,
          password: MockAuthApi.demoPassword,
        );

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: SchoolOpsView(
              authApi: authApi,
              opsApi: opsApi,
              filePicker: MemoryFilePickerAdapter(),
              fileDownloader: downloader,
            ),
          ),
        );
        await tester.pumpAndSettle();

        await tester.tap(
          find.byKey(const ValueKey<String>('udise_apaar_open_btn')),
        );
        await tester.pumpAndSettle();

        await tester.tap(
          find.byKey(const ValueKey<String>('udise_load_sample_btn')),
        );
        await tester.pumpAndSettle();

        await tester.tap(
          find.byKey(const ValueKey<String>('udise_preview_btn')),
        );
        await tester.pumpAndSettle();

        expect(find.text('Dry-Run Import Preview'), findsOneWidget);
        expect(find.text('5 Students'), findsOneWidget);
        expect(find.text('2 Classes'), findsOneWidget);

        await tester.tap(
          find.byKey(const ValueKey<String>('udise_import_btn')),
        );
        await tester.pumpAndSettle();

        expect(find.text('Campus Roster Imported'), findsOneWidget);
        expect(find.text('5 Students Upserted'), findsOneWidget);

        await tester.tap(
          find.byKey(const ValueKey<String>('apaar_export_btn')),
        );
        await tester.pumpAndSettle();

        expect(
          downloader.savedFilenames,
          contains('school-1-apaar-export.csv'),
        );
        expect(
          find.textContaining('Exported school-1-apaar-export.csv'),
          findsOneWidget,
        );
      },
    );
  });
}
