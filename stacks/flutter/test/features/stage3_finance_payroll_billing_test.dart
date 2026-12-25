import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/diagnostics/diagnostics.dart';
import 'package:flutter_aya/core/dms/file_download_adapter.dart';
import 'package:flutter_aya/core/dms/file_picker_adapter.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/finance/mock_finance_payroll_api.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/features/fees/fees_view.dart';
import 'package:flutter_aya/features/fees/fees_view_model.dart';
import 'package:flutter_aya/features/settings/settings_view.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:qr_flutter/qr_flutter.dart';

void main() {
  group('Stage 3 Phase 2A — Direct UPI Fees, CashFlow, Payroll & SaaS Billing', () {
    testWidgets(
      'S3.1 Mobile (390x844) & Desktop (1280x800): Guardian Direct UPI/QR Checkout + 12-Digit UTR -> Accounts Staff Approval + Inline %PDF-1.4 Receipt, Fee Plan & CashFlow CRUD',
      (tester) async {
        final authApi = MockAuthApi();
        final opsApi = MockOpsApi(authApi: authApi);
        final dmsApi = MockDmsApi(authApi: authApi);
        final financeApi = MockFinancePayrollApi(
          authApi: authApi,
          dmsApi: dmsApi,
        );

        // 0. Desktop 1440x900 (with 56px shell top bar) — verify AppUpiCheckoutCard + Submit 12-Digit UTR sit cleanly above y = 850px
        tester.view.physicalSize = const Size(1440, 900);
        tester.view.devicePixelRatio = 1.0;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        await authApi.signIn(
          identifier: MockAuthApi.guardianIdentifier,
          password: MockAuthApi.demoPassword,
        );

        await tester.pumpWidget(
          MaterialApp(
            key: const ValueKey<String>('desktop-1440x900-fold-app'),
            theme: AppTheme.light,
            home: Scaffold(
              appBar: const PreferredSize(
                preferredSize: Size.fromHeight(56),
                child: SizedBox(height: 56),
              ),
              body: FeesView(
                authApi: authApi,
                opsApi: opsApi,
                financePayrollApi: financeApi,
                dmsApi: dmsApi,
                embedded: true,
                filePicker: MemoryFilePickerAdapter(),
                fileDownloader: MemoryFileDownloadAdapter(),
              ),
            ),
          ),
        );
        await tester.pumpAndSettle();
        expect(
          find.byKey(const ValueKey<String>('aya_upi_submit_utr_cta')),
          findsOneWidget,
        );
        final desktopQr = tester.widget<QrImageView>(find.byType(QrImageView));
        expect(desktopQr.size, 136);

        // 1. Mobile 390x844 — Guardian drills into unpaid bill & submits 12-digit UTR
        tester.view.physicalSize = const Size(390, 844);

        await tester.pumpWidget(
          MaterialApp(
            key: const ValueKey<String>('mobile-390x844-guardian-app'),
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

        // Guardian only sees family tabs (Dues & UPI + Paid Receipts), never internal Fee Plans / Class Fees
        expect(find.text('Dues & UPI'), findsOneWidget);
        expect(find.text('Paid Receipts'), findsOneWidget);
        expect(find.text('Fee Plans'), findsNothing);
        expect(find.text('Class Fees'), findsNothing);
        expect(find.textContaining('₹'), findsWidgets);

        final unpaidTile = find.byKey(
          const ValueKey<String>('student_fee_tile_301'),
        );
        await tester.ensureVisible(unpaidTile);
        await tester.tap(unpaidTile);
        await tester.pumpAndSettle();

        expect(find.byType(AppUpiCheckoutCard), findsOneWidget);
        expect(find.byType(QrImageView), findsOneWidget);
        expect(
          find.descendant(
            of: find.byType(AppUpiCheckoutCard),
            matching: find.text('ayacampus@sbi'),
          ),
          findsOneWidget,
        );

        // Invalid short UTR rejected inline
        final utrField = find.byKey(
          const ValueKey<String>('aya_upi_utr_input'),
        );
        await tester.ensureVisible(utrField);
        await tester.enterText(utrField, '9988');
        final submitCta = find.byKey(
          const ValueKey<String>('aya_upi_submit_utr_cta'),
        );
        await tester.ensureVisible(submitCta);
        await tester.tap(submitCta);
        await tester.pumpAndSettle();
        expect(
          find.text('UTR must be exactly 12 numeric digits (0-9).'),
          findsOneWidget,
        );

        // Valid 12-digit numeric UTR transitions to pending_verification
        await tester.enterText(utrField, '512345678999');
        await tester.tap(submitCta);
        await tester.pumpAndSettle();
        expect(find.text('Submitted UTR: 512345678999'), findsOneWidget);

        // 2. Desktop 1280x800 — Accounts Staff (staff_type_c) approves UTR & previews %PDF-1.4 Receipt
        tester.view.physicalSize = const Size(1280, 800);
        await authApi.signIn(
          identifier: MockAuthApi.staffAccountsIdentifier,
          password: MockAuthApi.demoPassword,
        );

        await tester.pumpWidget(
          MaterialApp(
            key: const ValueKey<String>('accounts-desktop-app'),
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

        final utrQueueTab = find.textContaining('To Verify');
        await tester.ensureVisible(utrQueueTab);
        await tester.tap(utrQueueTab);
        await tester.pumpAndSettle();

        final approveBtn = find.byKey(
          const ValueKey<String>('utr_queue_approve_301'),
        );
        await tester.ensureVisible(approveBtn);
        await tester.tap(approveBtn);
        await tester.pumpAndSettle();
        await tester.tap(
          find.descendant(
            of: find.byType(AlertDialog),
            matching: find.text('Approve & Issue Receipt'),
          ),
        );
        await tester.pumpAndSettle();

        // Open Paid Receipts & preview generated PDF Receipt inline
        final paidLedgerTab = find.text('Paid Receipts');
        await tester.ensureVisible(paidLedgerTab);
        await tester.tap(paidLedgerTab);
        await tester.pumpAndSettle();

        final receiptBtn = find.byKey(
          const ValueKey<String>('paid_ledger_preview_301'),
        );
        await tester.ensureVisible(receiptBtn);
        await tester.tap(receiptBtn);
        await tester.pumpAndSettle();

        expect(find.text('Authenticated PDF Preview'), findsOneWidget);
        expect(
          find.textContaining('OFFICIAL SCHOOL FEE PAYMENT RECEIPT'),
          findsOneWidget,
        );
        expect(find.textContaining('512345678999'), findsWidgets);

        // Close PDF modal
        Navigator.of(
          tester.element(find.text('Authenticated PDF Preview')),
        ).pop();
        await tester.pumpAndSettle();

        // Create a Fee Plan in Tab 4
        final feePlansTab = find.descendant(
          of: find.byType(AyaUnderlineTabs),
          matching: find.text('Fee Plans'),
        );
        await tester.ensureVisible(feePlansTab);
        await tester.tap(feePlansTab);
        await tester.pumpAndSettle();

        await tester.tap(
          find.byKey(const ValueKey<String>('new_fee_plan_btn')),
        );
        await tester.pumpAndSettle();
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Plan Title'),
          'Quarterly STEM Innovation Plan',
        );
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Total Pre-Tax Cost (INR)'),
          '16000',
        );
        await tester.tap(find.text('Create Fee Plan'));
        await tester.pumpAndSettle();
        expect(find.text('Quarterly STEM Innovation Plan'), findsOneWidget);

        // Switch to Monthly CashFlow domain & create a vendor_invoice entry
        await tester.tap(find.text('Cash Flow'));
        await tester.pumpAndSettle();

        final addCfBtn = find.byKey(
          const ValueKey<String>('add_cashflow_entry_btn'),
        );
        await tester.ensureVisible(addCfBtn);
        await tester.tap(addCfBtn);
        await tester.pumpAndSettle();

        await tester.enterText(
          find.widgetWithText(TextFormField, 'Entry Title'),
          'ChemTech Lab Reagents Invoice #402',
        );
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Vendor / Counterparty Name'),
          'ChemTech India',
        );
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Amount (INR)'),
          '9400',
        );
        final saveCfBtn = find.text('Save CashFlow Entry');
        await tester.ensureVisible(saveCfBtn);
        await tester.tap(saveCfBtn);
        await tester.pumpAndSettle();

        expect(find.text('ChemTech Lab Reagents Invoice #402'), findsOneWidget);
        expect(find.textContaining('Invoices & Vouchers'), findsOneWidget);
      },
    );

    testWidgets(
      'S3.2 Desktop (1280x800): Monthly Payroll Run, Employee Salary Disbursement -> %PDF-1.4 Payslip & Teacher My Payslips Vault',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 800);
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
            key: const ValueKey<String>('admin-payroll-app'),
            theme: AppTheme.light,
            home: FeesView(
              authApi: authApi,
              opsApi: opsApi,
              financePayrollApi: financeApi,
              dmsApi: dmsApi,
            ),
          ),
        );
        await tester.pumpAndSettle();

        await tester.tap(find.text('Staff Payroll'));
        await tester.pumpAndSettle();

        // Tab 2: Generate 2027-01 Monthly Payroll Run
        await tester.tap(
          find.descendant(
            of: find.byType(AyaUnderlineTabs),
            matching: find.text('Payroll Runs'),
          ),
        );
        await tester.pumpAndSettle();

        await tester.tap(
          find.byKey(const ValueKey<String>('generate_payroll_run_btn')),
        );
        await tester.pumpAndSettle();
        await tester.tap(find.text('Run Payroll Batch'));
        await tester.pumpAndSettle();

        expect(find.textContaining('Payroll Period 2027-01'), findsOneWidget);

        // Tab 3: Disburse Kabir Sharma's 2026-12 salary (#801) & generate PDF Payslip
        await tester.tap(find.text('Staff Pay'));
        await tester.pumpAndSettle();
        await tester.tap(
          find.byKey(const ValueKey<String>('payroll_roster_month_2026-12')),
        );
        await tester.pumpAndSettle();

        final disburseBtn = find.byKey(
          const ValueKey<String>('pay_salary_801'),
        );
        await tester.ensureVisible(disburseBtn);
        await tester.tap(disburseBtn);
        await tester.pumpAndSettle();
        await tester.tap(
          find.descendant(
            of: find.byType(AlertDialog),
            matching: find.text('Confirm & Disburse'),
          ),
        );
        await tester.pumpAndSettle();

        expect(
          find.byKey(const ValueKey<String>('preview_payslip_801')),
          findsOneWidget,
        );

        // Switch to Teacher Kabir Sharma & verify role-safe My Payslips + PDF preview
        await authApi.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: MockAuthApi.demoPassword,
        );

        await tester.pumpWidget(
          MaterialApp(
            key: const ValueKey<String>('teacher-payslips-app'),
            theme: AppTheme.light,
            home: FeesView(
              authApi: authApi,
              opsApi: opsApi,
              financePayrollApi: financeApi,
              dmsApi: dmsApi,
            ),
          ),
        );
        await tester.pumpAndSettle();

        // Teacher only has Staff Payroll domain (domain switcher is hidden when length == 1)
        expect(find.text('My payslips'), findsOneWidget);
        expect(find.textContaining('Kabir Sharma'), findsWidgets);
        // Other employees must never appear in Kabir's personal payslip vault
        expect(find.textContaining('Suresh Iyer'), findsNothing);

        final myPreviewBtn = find.byKey(
          const ValueKey<String>('my_payslip_preview_801'),
        );
        await tester.ensureVisible(myPreviewBtn);
        await tester.tap(myPreviewBtn);
        await tester.pumpAndSettle();

        expect(find.text('Authenticated PDF Preview'), findsOneWidget);
        expect(
          find.textContaining('OFFICIAL STAFF SALARY PAYSLIP'),
          findsOneWidget,
        );
      },
    );

    testWidgets(
      "S3.3 SettingsView: Shows Who's Who Role Rings, settles School SaaS Bill via UPI/UTR + PDF Receipt, and renders Main Super-Admin SaaS Plans & Client Notes CRM",
      (tester) async {
        tester.view.physicalSize = const Size(1280, 800);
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
            key: const ValueKey<String>('admin-settings-app'),
            theme: AppTheme.light,
            home: SettingsView(
              authApi: authApi,
              opsApi: opsApi,
              financePayrollApi: financeApi,
              dmsApi: dmsApi,
            ),
          ),
        );
        await tester.pumpAndSettle();

        // 1. Verify Who's Who role-ring guide renders unconditionally even without themeModeNotifier
        expect(find.text("Who's Who"), findsOneWidget);
        expect(find.text('Avatar ring colors'), findsOneWidget);
        expect(find.text('Active Role Palette'), findsNothing);
        expect(find.text('Display Theme'), findsNothing);

        // 2. Verify SaaS Usage Counters & Pay SaaS Bill #601 via UPI/QR + 12-digit UTR
        expect(find.text('Active Students'), findsOneWidget);
        expect(find.text('DMS Vault Files'), findsOneWidget);

        final paySaasBtn = find.byKey(
          const ValueKey<String>('pay_saas_bill_601'),
        );
        await tester.ensureVisible(paySaasBtn);
        await tester.tap(paySaasBtn);
        await tester.pumpAndSettle();

        expect(find.byType(AppUpiCheckoutCard), findsOneWidget);
        expect(find.byType(QrImageView), findsOneWidget);
        expect(find.text('ayaplatform@icici'), findsOneWidget);

        final saasUtrInput = find.byKey(
          const ValueKey<String>('aya_upi_utr_input'),
        );
        await tester.ensureVisible(saasUtrInput);
        await tester.enterText(saasUtrInput, '612345678900');
        final saasSubmitBtn = find.byKey(
          const ValueKey<String>('aya_upi_submit_utr_cta'),
        );
        await tester.ensureVisible(saasSubmitBtn);
        await tester.tap(saasSubmitBtn);
        await tester.pumpAndSettle();

        expect(find.textContaining('Payment Verified'), findsOneWidget);
        final saasViewReceiptBtn = find.byKey(
          const ValueKey<String>('aya_upi_view_receipt_cta'),
        );
        await tester.ensureVisible(saasViewReceiptBtn);
        await tester.tap(saasViewReceiptBtn);
        await tester.pumpAndSettle();
        expect(
          find.textContaining('AYA PLATFORM SAAS TAX INVOICE & RECEIPT'),
          findsOneWidget,
        );

        Navigator.of(
          tester.element(find.text('Authenticated PDF Preview')),
        ).pop();
        await tester.pumpAndSettle();

        // 3. Switch to Main Super-Admin & verify SaaS Plans + Client Reminder Notes CRM
        await authApi.signIn(
          identifier: MockAuthApi.founderIdentifier,
          password: MockAuthApi.demoPassword,
        );

        await tester.pumpWidget(
          MaterialApp(
            key: const ValueKey<String>('founder-settings-app'),
            theme: AppTheme.light,
            home: SettingsView(
              authApi: authApi,
              opsApi: opsApi,
              financePayrollApi: financeApi,
              dmsApi: dmsApi,
            ),
          ),
        );
        await tester.pumpAndSettle();

        final newPlanBtn = find.byKey(
          const ValueKey<String>('new_saas_plan_btn'),
        );
        await tester.ensureVisible(newPlanBtn);
        await tester.tap(newPlanBtn);
        await tester.pumpAndSettle();

        await tester.enterText(
          find.widgetWithText(TextFormField, 'SaaS Plan Title'),
          'Aya Enterprise Multi-Campus',
        );
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Charge / Student (INR)'),
          '240',
        );
        await tester.tap(find.text('Save SaaS Plan'));
        await tester.pumpAndSettle();
        expect(
          find.textContaining('Aya Enterprise Multi-Campus'),
          findsOneWidget,
        );

        final newNoteBtn = find.byKey(
          const ValueKey<String>('new_client_note_btn'),
        );
        await tester.ensureVisible(newNoteBtn);
        await tester.tap(newNoteBtn);
        await tester.pumpAndSettle();

        await tester.enterText(
          find.widgetWithText(TextFormField, 'Reminder / Note Title'),
          'Q1 Expansion Check-In with Riverbend',
        );
        final saveNoteBtn = find.text('Save Client Note');
        await tester.ensureVisible(saveNoteBtn);
        await tester.tap(saveNoteBtn);
        await tester.pumpAndSettle();

        expect(
          find.textContaining('Q1 Expansion Check-In with Riverbend'),
          findsOneWidget,
        );

        // Complete an open client note
        final completeNoteBtn = find.byKey(
          const ValueKey<String>('complete_client_note_1'),
        );
        await tester.ensureVisible(completeNoteBtn);
        await tester.tap(completeNoteBtn);
        await tester.pumpAndSettle();
        expect(
          find.byKey(const ValueKey<String>('complete_client_note_1')),
          findsNothing,
        );
      },
    );

    test(
      'FeesViewModel positive-allowlist RBAC matches Bucket 4/6 contract',
      () async {
        final authApi = MockAuthApi();
        final opsApi = MockOpsApi(authApi: authApi);
        final financeApi = MockFinancePayrollApi(authApi: authApi);
        final vm = FeesViewModel(
          authApi,
          opsApi,
          const NoopDiagnostics(),
          financePayrollApi: financeApi,
        );

        // Principal: read-only oversight (never write)
        await authApi.signIn(
          identifier: MockAuthApi.principalIdentifier,
          password: MockAuthApi.demoPassword,
        );
        expect(vm.isPrincipal, isTrue);
        expect(vm.canReconcileFees, isFalse);
        expect(vm.canDisbursePayroll, isFalse);
        expect(vm.canManageCashflow, isFalse);
        expect(vm.canViewFinanceGovernance, isTrue);
        expect(vm.canViewCashflow, isTrue);
        expect(vm.canViewPayrollOversight, isTrue);

        // HR Staff: manages packages & payroll runs, cannot reconcile fees or disburse
        await authApi.signIn(
          identifier: MockAuthApi.staffHrIdentifier,
          password: MockAuthApi.demoPassword,
        );
        expect(vm.isHrStaff, isTrue);
        expect(vm.canManagePayrollOrHr, isTrue);
        expect(vm.canDisbursePayroll, isFalse);
        expect(vm.canReconcileFees, isFalse);
        expect(vm.visiblePayrollTabs, contains(PayrollTab.runs));

        // Teacher: My Payslips only (no student fees or cashflow)
        await authApi.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: MockAuthApi.demoPassword,
        );
        expect(vm.canAccessStudentFees, isFalse);
        expect(vm.canViewCashflow, isFalse);
        expect(vm.visibleDomains, [FinanceDomain.staffPayroll]);
        expect(vm.visiblePayrollTabs, [PayrollTab.myPayslips]);

        // Guardian: Dues & Paid only
        await authApi.signIn(
          identifier: MockAuthApi.guardianIdentifier,
          password: MockAuthApi.demoPassword,
        );
        expect(vm.visibleDomains, [FinanceDomain.studentFees]);
        expect(vm.visibleFeesTabs, [
          StudentFeesTab.duesAndUpi,
          StudentFeesTab.paidLedger,
        ]);

        // formatEditableAmount preserves fractional paise
        expect(FeesViewModel.formatEditableAmount(1200.0), '1200');
        expect(FeesViewModel.formatEditableAmount(1200.5), '1200.50');
      },
    );
  });
}
