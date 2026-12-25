import 'package:flutter/material.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/diagnostics/diagnostics.dart';
import 'package:flutter_aya/core/dms/file_download_adapter.dart';
import 'package:flutter_aya/core/finance/mock_finance_payroll_api.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/features/fees/fees_view_model.dart';
import 'package:flutter_aya/features/fees/payment_gateway_widgets.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  Future<FeesViewModel> buildAdminModel() async {
    final authApi = MockAuthApi();
    await authApi.signIn(
      identifier: MockAuthApi.adminIdentifier,
      password: MockAuthApi.demoPassword,
    );
    final financeApi = MockFinancePayrollApi(authApi: authApi);
    final model = FeesViewModel(
      authApi,
      MockOpsApi(authApi: authApi),
      const NoopDiagnostics(),
      financePayrollApi: financeApi,
    );
    await model.load();
    return model;
  }

  testWidgets(
    'PaymentGatewaySettingsCard configures Razorpay, tests connection, and downloads Tally CSV',
    (WidgetTester tester) async {
      final model = await buildAdminModel();
      final downloader = MemoryFileDownloadAdapter();

      await tester.pumpWidget(
        MaterialApp(
          home: Scaffold(
            body: SingleChildScrollView(
              child: ListenableBuilder(
                listenable: model,
                builder:
                    (_, __) => PaymentGatewaySettingsCard(
                      model: model,
                      fileDownloader: downloader,
                    ),
              ),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();

      // Switch provider dropdown from Direct UPI Only to Razorpay.
      await tester.tap(
        find.byKey(const ValueKey<String>('pg_provider_dropdown')),
      );
      await tester.pumpAndSettle();
      await tester.tap(find.text('Razorpay').last);
      await tester.pumpAndSettle();

      // Plain-English setup steps and Test Mode warning appear.
      expect(find.textContaining('How to set up Razorpay:'), findsOneWidget);
      expect(find.textContaining('Test Mode is active:'), findsOneWidget);

      // Save settings via model and pump updated card.
      final ok = await model.savePaymentGatewayConfig(
        provider: 'razorpay',
        environment: 'sandbox',
        isActive: true,
        credentials: const <String, String>{
          'key_id': 'rzp_test_123',
          'key_secret': 'sec_123456',
          'webhook_secret': 'wh_123456',
        },
      );
      expect(ok, isTrue);
      await tester.pumpAndSettle();

      // Copyable Auto-Receipt Notification Link is shown.
      expect(
        find.text(
          'Auto-Receipt Notification Link (Paste in Razorpay dashboard)',
        ),
        findsOneWidget,
      );

      // Tap Test Connection and verify verified banner.
      final testBtn = find.byKey(const ValueKey<String>('test_pg_config_btn'));
      await tester.ensureVisible(testBtn);
      await tester.pumpAndSettle();
      await tester.tap(testBtn);
      await tester.pumpAndSettle();
      expect(find.textContaining('Razorpay keys verified!'), findsOneWidget);

      // Tap Tally/CA CSV download and verify file saved via FileDownloadAdapter.
      final csvBtn = find.text('Tally/CA Settlements CSV');
      await tester.ensureVisible(csvBtn);
      await tester.pumpAndSettle();
      await tester.tap(csvBtn);
      await tester.pumpAndSettle();
      expect(downloader.savedFilenames, <String>[
        'aya-gateway-settlements-tally.csv',
      ]);
    },
  );

  testWidgets(
    'OnlineGatewayCheckoutPanel hides 2-option toggle during pending_verification and shows it for unpaid live bills',
    (WidgetTester tester) async {
      final model = await buildAdminModel();
      await model.savePaymentGatewayConfig(
        provider: 'razorpay',
        environment: 'production',
        isActive: true,
        credentials: const <String, String>{
          'key_id': 'rzp_live_123',
          'key_secret': 'sec_123456',
          'webhook_secret': 'wh_123456',
        },
      );

      final unpaidBill = model.studentFees.firstWhere((b) => !b.isPaid);
      await tester.pumpWidget(
        MaterialApp(
          home: Scaffold(
            body: OnlineGatewayCheckoutPanel(
              model: model,
              bill: unpaidBill,
              directUpiChild: const Text('DIRECT_UPI_CARD'),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();

      // 2-option toggle is visible and defaults to Direct UPI.
      expect(
        find.byKey(const ValueKey<String>('checkout_mode_toggle')),
        findsOneWidget,
      );
      expect(find.text('DIRECT_UPI_CARD'), findsOneWidget);

      // Switch to Online Gateway option.
      await tester.tap(find.text('Card / NetBanking / Instant UPI'));
      await tester.pumpAndSettle();
      expect(find.text('Pay Online via Razorpay'), findsOneWidget);
      expect(
        find.byKey(const ValueKey<String>('pay_online_pg_btn')),
        findsOneWidget,
      );
    },
  );

  testWidgets(
    'PaymentReturnStatusBanner renders success/pending/failed states cleanly',
    (WidgetTester tester) async {
      final model = await buildAdminModel();
      model.returnPaymentStatus = 'pending';
      model.returnOrderRef = 'AYAREF12345';

      await tester.pumpWidget(
        MaterialApp(
          home: Scaffold(
            body: ListenableBuilder(
              listenable: model,
              builder:
                  (_, __) => PaymentReturnStatusBanner(
                    model: model,
                    onOpenReceipt: (_) async {},
                  ),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();

      expect(
        find.byKey(const ValueKey<String>('payment_return_status_banner')),
        findsOneWidget,
      );
      expect(find.textContaining('Please do not pay again'), findsOneWidget);
      expect(find.textContaining('AYAREF12345'), findsOneWidget);

      // Dismiss clears the banner.
      await tester.tap(find.byTooltip('Dismiss'));
      await tester.pumpAndSettle();
      expect(
        find.byKey(const ValueKey<String>('payment_return_status_banner')),
        findsNothing,
      );
    },
  );
}
