import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('AppUpiCheckoutCard (S3.1 & S3.3)', () {
    testWidgets(
      'renders itemized breakdown, high-contrast QR slot, VPA copy, mobile UPI CTA, and validates exact 12-digit numeric UTR',
      (tester) async {
        String? copiedClipboardText;
        tester.binding.defaultBinaryMessenger.setMockMethodCallHandler(
          SystemChannels.platform,
          (call) async {
            if (call.method == 'Clipboard.setData') {
              final args = call.arguments as Map<dynamic, dynamic>;
              copiedClipboardText = args['text'] as String?;
            }
            return null;
          },
        );
        addTearDown(() {
          tester.binding.defaultBinaryMessenger.setMockMethodCallHandler(
            SystemChannels.platform,
            null,
          );
        });

        var upiLaunched = false;
        var vpaCopiedCallback = false;
        final submittedUtrs = <String>[];

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.dark,
            home: Scaffold(
              body: SingleChildScrollView(
                child: AppUpiCheckoutCard(
                  payeeName: 'Aya Demo Academy',
                  receiverUpiId: 'aya.fees@axisbank',
                  title: 'Term 2 Tuition & Lab Fee',
                  subtitle: 'Invoice #INV-2026-204 · Due 31 Dec 2026',
                  gstin: '27AABCA1234F1Z5',
                  totalPayableLabel: '₹14,680.00',
                  lineItems: const <AppFeeLineItem>[
                    AppFeeLineItem(
                      label: 'Base Amount',
                      amountLabel: '₹12,500.00',
                    ),
                    AppFeeLineItem(
                      label: 'GST (18%)',
                      amountLabel: '₹2,250.00',
                      isTax: true,
                    ),
                    AppFeeLineItem(
                      label: 'Late Fee',
                      amountLabel: '₹430.00',
                      isPenalty: true,
                    ),
                    AppFeeLineItem(
                      label: 'Sibling Scholarship',
                      amountLabel: '-₹500.00',
                      isDiscount: true,
                    ),
                  ],
                  qrCodeWidget: const SizedBox.square(
                    key: ValueKey<String>('mock_qr_widget'),
                    dimension: 140,
                    child: Center(child: Text('QR_PAYLOAD')),
                  ),
                  onLaunchUpiApp: () => upiLaunched = true,
                  onCopyUpiId: () => vpaCopiedCallback = true,
                  onSubmitUtr: submittedUtrs.add,
                ),
              ),
            ),
          ),
        );

        // Header, GSTIN, Unpaid badge, and itemized breakdown rows.
        expect(find.text('Aya Demo Academy'), findsOneWidget);
        expect(find.text('aya.fees@axisbank'), findsOneWidget);
        expect(find.text('GSTIN: 27AABCA1234F1Z5'), findsOneWidget);
        expect(find.text('Unpaid'), findsOneWidget);
        expect(find.text('Base Amount'), findsOneWidget);
        expect(find.text('₹12,500.00'), findsOneWidget);
        expect(find.text('GST (18%)'), findsOneWidget);
        expect(find.text('₹2,250.00'), findsOneWidget);
        expect(find.text('Late Fee'), findsNWidgets(2)); // row label + pill tag
        expect(find.text('₹430.00'), findsOneWidget);
        expect(find.text('Sibling Scholarship'), findsOneWidget);
        expect(find.text('Discount'), findsOneWidget);
        expect(find.text('Total Payable'), findsOneWidget);
        expect(find.text('₹14,680.00'), findsOneWidget);

        // QR slot renders on a crisp white scan mat even in dark mode.
        expect(
          find.byKey(const ValueKey<String>('mock_qr_widget')),
          findsOneWidget,
        );
        final qrMat = tester.widget<DecoratedBox>(
          find.byKey(const ValueKey<String>('aya_upi_qr_scan_mat')),
        );
        expect(
          (qrMat.decoration as BoxDecoration).color,
          const Color(0xFFFFFFFF),
        );

        // Copy VPA action copies receiverUpiId to system clipboard.
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_upi_copy_vpa_button')),
        );
        await tester.pump();
        expect(copiedClipboardText, 'aya.fees@axisbank');
        expect(vpaCopiedCallback, isTrue);
        expect(find.text('Copied'), findsOneWidget);

        // Launch UPI App deep-link CTA fires.
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_upi_launch_app_cta')),
        );
        await tester.pump();
        expect(upiLaunched, isTrue);

        // 12-Digit UTR Validation:
        final utrInput = find.byKey(
          const ValueKey<String>('aya_upi_utr_input'),
        );
        final submitCta = find.byKey(
          const ValueKey<String>('aya_upi_submit_utr_cta'),
        );
        await tester.ensureVisible(submitCta);

        // 1) Empty submission rejected.
        await tester.tap(submitCta);
        await tester.pump();
        expect(submittedUtrs, isEmpty);
        expect(
          find.text('Enter the 12-digit numeric UTR from your UPI app.'),
          findsOneWidget,
        );

        // 2) < 12 digits rejected.
        await tester.enterText(utrInput, '41234567');
        await tester.tap(submitCta);
        await tester.pump();
        expect(submittedUtrs, isEmpty);
        expect(
          find.text('UTR must be exactly 12 numeric digits (0-9).'),
          findsOneWidget,
        );

        // 3) 12-character non-numeric string rejected.
        await tester.enterText(utrInput, '4123456789AB');
        await tester.tap(submitCta);
        await tester.pump();
        expect(submittedUtrs, isEmpty);
        expect(
          find.text('UTR must be exactly 12 numeric digits (0-9).'),
          findsOneWidget,
        );

        // 4) > 12 digits rejected.
        await tester.enterText(utrInput, '41234567890123');
        await tester.tap(submitCta);
        await tester.pump();
        expect(submittedUtrs, isEmpty);

        // 5) Exact 12-digit numeric NPCI UTR accepted and clears error.
        await tester.enterText(utrInput, '412345678901');
        await tester.pump();
        expect(
          find.text('UTR must be exactly 12 numeric digits (0-9).'),
          findsNothing,
        );

        await tester.tap(submitCta);
        await tester.pump();
        expect(submittedUtrs, <String>['412345678901']);
      },
    );

    testWidgets(
      'supports pendingVerification Admin Approve/Reject reconciliation, rejected resubmission, and paid PDF receipt callback',
      (tester) async {
        var status = AppUpiPaymentStatus.pendingVerification;
        var adminApproved = 0;
        var adminRejected = 0;
        var receiptViewed = 0;

        await tester.pumpWidget(
          StatefulBuilder(
            builder:
                (context, setState) => MaterialApp(
                  theme: AppTheme.light,
                  home: Scaffold(
                    body: SingleChildScrollView(
                      child: AppUpiCheckoutCard(
                        payeeName: 'Aya Platform Billing',
                        receiverUpiId: 'billing@icici',
                        totalPayableLabel: '₹29,500.00',
                        status: status,
                        submittedUtr: '498765432109',
                        rejectionReason: 'UTR did not match credit ledger.',
                        receiptNumber: 'RCPT-2026-0089',
                        showAdminReconcileActions: true,
                        onAdminApprove: () {
                          adminApproved++;
                          setState(() => status = AppUpiPaymentStatus.paid);
                        },
                        onAdminReject: () {
                          adminRejected++;
                          setState(() => status = AppUpiPaymentStatus.rejected);
                        },
                        onSubmitUtr: (_) {
                          setState(
                            () =>
                                status =
                                    AppUpiPaymentStatus.pendingVerification,
                          );
                        },
                        onViewReceipt: () => receiptViewed++,
                      ),
                    ),
                  ),
                ),
          ),
        );

        // Pending verification state with Admin actions visible.
        expect(find.text('UTR Pending Verification'), findsOneWidget);
        expect(find.text('Submitted UTR: 498765432109'), findsOneWidget);
        expect(find.text('Approve & Issue Receipt'), findsOneWidget);
        expect(find.text('Reject UTR'), findsOneWidget);

        // Admin rejects UTR -> transitions to rejected state with reason & input.
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_upi_admin_reject_cta')),
        );
        await tester.pumpAndSettle();
        expect(adminRejected, 1);
        expect(find.text('UTR Rejected'), findsOneWidget);
        expect(find.text('UTR did not match credit ledger.'), findsOneWidget);

        // Payer resubmits valid 12-digit UTR -> back to pendingVerification.
        await tester.enterText(
          find.byKey(const ValueKey<String>('aya_upi_utr_input')),
          '498765432100',
        );
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_upi_submit_utr_cta')),
        );
        await tester.pumpAndSettle();
        expect(find.text('UTR Pending Verification'), findsOneWidget);

        // Admin approves UTR -> transitions to paid state with PDF receipt CTA.
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_upi_admin_approve_cta')),
        );
        await tester.pumpAndSettle();
        expect(adminApproved, 1);
        expect(find.text('Verified & Paid'), findsOneWidget);
        expect(
          find.text('Payment Verified · Receipt RCPT-2026-0089'),
          findsOneWidget,
        );

        await tester.tap(
          find.byKey(const ValueKey<String>('aya_upi_view_receipt_cta')),
        );
        await tester.pump();
        expect(receiptViewed, 1);
      },
    );
  });

  group('AppStepChecklistCard (S3.4 Assign & Plan)', () {
    testWidgets(
      'computes progress percentage accurately and fires onToggleStep, onAddStep, and onTap callbacks',
      (tester) async {
        var steps = <AppWorkflowStepItem>[
          const AppWorkflowStepItem(
            id: 's1',
            title: 'Draft CBSE compliance circular',
            isCompleted: true,
            assigneeLabel: 'Principal',
          ),
          const AppWorkflowStepItem(
            id: 's2',
            title: 'Review fee concession roster',
            subtitle: 'Accounts & Registrar check',
            assigneeLabel: 'Accounts',
          ),
          const AppWorkflowStepItem(id: 's3', title: 'Publish parent notice'),
          const AppWorkflowStepItem(
            id: 's4',
            title: 'Archive signed copy in vault',
          ),
        ];
        final toggleEvents = <(String, bool)>[];
        var addStepCount = 0;
        var headerTapCount = 0;

        await tester.pumpWidget(
          StatefulBuilder(
            builder:
                (context, setState) => MaterialApp(
                  theme: AppTheme.light,
                  home: Scaffold(
                    body: SingleChildScrollView(
                      child: AppStepChecklistCard(
                        title: 'Term 2 Admissions Rollout',
                        subtitle: 'Registrar & Accounts milestone plan',
                        priorityLabel: 'High Priority',
                        statusLabel: 'Active',
                        dueDateLabel: 'Due 30 Dec 2026',
                        assignees: const <String>['Anita Rao', 'Vikram Joshi'],
                        steps: steps,
                        onTap: () => headerTapCount++,
                        onAddStep: () => addStepCount++,
                        onToggleStep: (stepId, completed) {
                          toggleEvents.add((stepId, completed));
                          setState(() {
                            steps = [
                              for (final s in steps)
                                if (s.id == stepId)
                                  s.copyWith(isCompleted: completed)
                                else
                                  s,
                            ];
                          });
                        },
                      ),
                    ),
                  ),
                ),
          ),
        );

        // Initial state: 1 of 4 completed -> 25%.
        expect(find.text('Term 2 Admissions Rollout'), findsOneWidget);
        expect(find.text('High Priority'), findsOneWidget);
        expect(find.text('Active'), findsOneWidget);
        expect(find.text('Due 30 Dec 2026'), findsOneWidget);
        expect(find.text('Anita Rao'), findsOneWidget);
        expect(find.text('Vikram Joshi'), findsOneWidget);
        expect(find.text('1 / 4 steps (25%)'), findsOneWidget);

        // Toggle step s2 complete -> 2 / 4 steps (50%).
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_workflow_checkbox_s2')),
        );
        await tester.pumpAndSettle();
        expect(toggleEvents.last, ('s2', true));
        expect(find.text('2 / 4 steps (50%)'), findsOneWidget);

        // Toggle step s3 via step row tap -> 3 / 4 steps (75%).
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_workflow_step_s3')),
        );
        await tester.pumpAndSettle();
        expect(toggleEvents.last, ('s3', true));
        expect(find.text('3 / 4 steps (75%)'), findsOneWidget);

        // Toggle step s1 incomplete -> 2 / 4 steps (50%).
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_workflow_checkbox_s1')),
        );
        await tester.pumpAndSettle();
        expect(toggleEvents.last, ('s1', false));
        expect(find.text('2 / 4 steps (50%)'), findsOneWidget);

        // Add step and card header tap callbacks fire independently.
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_workflow_add_step_button')),
        );
        await tester.pump();
        expect(addStepCount, 1);

        await tester.tap(find.text('Term 2 Admissions Rollout'));
        await tester.pump();
        expect(headerTapCount, 1);
      },
    );
  });

  group('AppFinancialSummaryStrip (S3.1, S3.2, S3.3)', () {
    const ledgerItems = <AppFinancialKpiItem>[
      AppFinancialKpiItem(
        label: 'Total Invoiced',
        value: '₹24,00,000',
        deltaLabel: 'FY 2026-27',
        icon: Icons.receipt_long_outlined,
      ),
      AppFinancialKpiItem(
        label: 'Collected',
        value: '₹19,80,000',
        deltaLabel: '+12.4% MoM',
        icon: Icons.account_balance_wallet_outlined,
        tone: AppGaugeTone.secondary,
      ),
      AppFinancialKpiItem(
        label: 'Pending UTR Verification',
        value: '₹2,40,000',
        deltaLabel: '8 UTRs',
        icon: Icons.hourglass_top_rounded,
        tone: AppGaugeTone.tertiary,
      ),
      AppFinancialKpiItem(
        label: 'Vendor & Payroll Outflow',
        value: '₹11,10,000',
        deltaLabel: 'On budget',
        icon: Icons.payments_outlined,
        tone: AppGaugeTone.error,
      ),
    ];

    testWidgets(
      'adapts cleanly between 2-column mobile grid at 390px and 4-column desktop strip at 1280px',
      (tester) async {
        int? tappedIndex;

        Future<void> pumpAtWidth(double width) async {
          await tester.binding.setSurfaceSize(Size(width, 900));
          addTearDown(() => tester.binding.setSurfaceSize(null));
          await tester.pumpWidget(
            MaterialApp(
              theme: AppTheme.light,
              home: Scaffold(
                body: Padding(
                  padding: const EdgeInsets.all(16),
                  child: AppFinancialSummaryStrip(
                    items: ledgerItems,
                    onItemTap: (index) => tappedIndex = index,
                  ),
                ),
              ),
            ),
          );
          await tester.pumpAndSettle();
        }

        // 1. Mobile viewport (390px < 600px): 2-column grid (2 rows x 2 columns).
        await pumpAtWidth(390);
        expect(find.text('Total Invoiced'), findsOneWidget);
        expect(find.text('₹24,00,000'), findsOneWidget);
        expect(find.text('Pending UTR Verification'), findsOneWidget);

        final m0 = tester.getTopLeft(
          find.byKey(const ValueKey<String>('aya_financial_kpi_0')),
        );
        final m1 = tester.getTopLeft(
          find.byKey(const ValueKey<String>('aya_financial_kpi_1')),
        );
        final m2 = tester.getTopLeft(
          find.byKey(const ValueKey<String>('aya_financial_kpi_2')),
        );
        final m3 = tester.getTopLeft(
          find.byKey(const ValueKey<String>('aya_financial_kpi_3')),
        );

        // Row 1 holds KPI 0 and KPI 1 side-by-side.
        expect(m0.dy, closeTo(m1.dy, 0.1));
        expect(m1.dx, greaterThan(m0.dx));
        // Row 2 holds KPI 2 and KPI 3 below Row 1, aligned to columns 0 and 1.
        expect(m2.dy, greaterThan(m0.dy));
        expect(m2.dy, closeTo(m3.dy, 0.1));
        expect(m2.dx, closeTo(m0.dx, 0.1));
        expect(m3.dx, closeTo(m1.dx, 0.1));

        await tester.tap(find.text('Pending UTR Verification'));
        await tester.pump();
        expect(tappedIndex, 2);

        // 2. Wide viewport (1280px >= 840px): 4-column single horizontal strip.
        await pumpAtWidth(1280);
        final d0 = tester.getTopLeft(
          find.byKey(const ValueKey<String>('aya_financial_kpi_0')),
        );
        final d1 = tester.getTopLeft(
          find.byKey(const ValueKey<String>('aya_financial_kpi_1')),
        );
        final d2 = tester.getTopLeft(
          find.byKey(const ValueKey<String>('aya_financial_kpi_2')),
        );
        final d3 = tester.getTopLeft(
          find.byKey(const ValueKey<String>('aya_financial_kpi_3')),
        );

        expect(d0.dy, closeTo(d1.dy, 0.1));
        expect(d1.dy, closeTo(d2.dy, 0.1));
        expect(d2.dy, closeTo(d3.dy, 0.1));
        expect(d1.dx, greaterThan(d0.dx));
        expect(d2.dx, greaterThan(d1.dx));
        expect(d3.dx, greaterThan(d2.dx));
      },
    );
  });
}
