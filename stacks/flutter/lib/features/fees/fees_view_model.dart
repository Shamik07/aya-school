import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:stacked/stacked.dart';

import '../../core/api/api_exception.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/finance/finance_payroll_api.dart';
import '../../core/finance/finance_payroll_models.dart';
import '../../core/finance/mock_finance_payroll_api.dart';
import '../../core/masters/masters_api.dart';
import '../../core/ops/ops_api.dart';

enum FinanceDomain { studentFees, cashFlow, staffPayroll }

enum StudentFeesTab {
  duesAndUpi,
  utrQueue,
  paidLedger,
  feePlans,
  yearlyFees,
  upiSettings,
}

enum PayrollTab { packages, runs, employeeSalaries, myPayslips }

class FeesViewModel extends BaseViewModel {
  FeesViewModel(
    this._authApi,
    // Kept in constructor signature for backward compatibility with existing callers.
    // ignore: avoid_unused_constructor_parameters
    OpsApi opsApi,
    this._diagnostics, {
    FinancePayrollApi? financePayrollApi,
    this.mastersApi,
  }) : _financeApi =
           financePayrollApi ?? MockFinancePayrollApi(authApi: _authApi);

  final MastersApi? mastersApi;

  final AuthApi _authApi;
  final FinancePayrollApi _financeApi;
  final Diagnostics _diagnostics;

  FinanceDomain domain = FinanceDomain.studentFees;
  StudentFeesTab feesTab = StudentFeesTab.duesAndUpi;
  PayrollTab payrollTab = PayrollTab.packages;

  // S3.1 state
  SchoolFinanceSettings feeSettings = const SchoolFinanceSettings(
    receiverUpiId: 'ayacampus@sbi',
    merchantName: 'Aya Campus',
  );
  List<PaymentGatewayProviderSpec> gatewayProviders =
      const <PaymentGatewayProviderSpec>[];
  SchoolPaymentGatewayConfig gatewayConfig = const SchoolPaymentGatewayConfig();
  List<GatewayOrderStatus> gatewayOrders = const <GatewayOrderStatus>[];
  String? activeGatewayOrderRef;
  GatewayOrderStatus? activeGatewayOrderStatus;
  String? returnPaymentStatus;
  String? returnOrderRef;
  bool _parsedInitialReturnUri = false;
  List<Stage3StudentFeeBill> studentFees = const <Stage3StudentFeeBill>[];
  List<SchoolFeePlan> feePlans = const <SchoolFeePlan>[];
  List<Stage3FeeStructure> feesCatalog = const <Stage3FeeStructure>[];
  final Map<int, FeeUpiIntent> upiIntentsByBill = <int, FeeUpiIntent>{};

  int? selectedFeeStudentId;
  int? selectedFeeVaultId;
  String paidLedgerQuery = '';

  // S3.2 CashFlow state
  String cashFlowMonthFilter = '';
  Stage3CashFlowBundle? cashflow;
  int? selectedCashflowVaultId;

  // S3.2 Staff Payroll state
  String payrollMonthFilter = _defaultCurrentMonth();
  List<SalaryPackageRecord> salaryPackages = const <SalaryPackageRecord>[];
  List<PayrollRunRecord> payrollRuns = const <PayrollRunRecord>[];
  List<EmployeeSalaryRecord> employeeSalaries = const <EmployeeSalaryRecord>[];
  List<EmployeeSalaryRecord> myPayslips = const <EmployeeSalaryRecord>[];

  final Set<int> loadingUpiIntentIds = <int>{};
  final Set<int> failedUpiIntentIds = <int>{};
  bool isAccessDenied = false;

  bool hasLoaded = false;
  bool isSaving = false;
  String? errorMessage;
  String? actionErrorMessage;
  int _loadCounter = 0;

  static String _defaultCurrentMonth() {
    final now = DateTime.now();
    return '${now.year}-${now.month.toString().padLeft(2, '0')}';
  }

  static String formatEditableAmount(double value) {
    if (!value.isFinite) return '';
    final rounded = (value * 100).round() / 100;
    if (rounded == rounded.truncateToDouble()) {
      return rounded.toInt().toString();
    }
    return rounded.toStringAsFixed(2);
  }

  List<String> get dynamicMonthChoices {
    final now = DateTime.now();
    final current = DateTime(now.year, now.month);
    final next = DateTime(now.year, now.month + 1);
    final prev = DateTime(now.year, now.month - 1);
    String fmt(DateTime d) => '${d.year}-${d.month.toString().padLeft(2, '0')}';
    return <String>{
        fmt(prev),
        fmt(current),
        fmt(next),
        if (payrollMonthFilter.isNotEmpty) payrollMonthFilter,
        for (final r in payrollRuns)
          if (r.month.isNotEmpty) r.month,
      }.toList()
      ..sort((a, b) => b.compareTo(a));
  }

  List<String> get dynamicCashflowMonthChoices {
    final now = DateTime.now();
    final current = DateTime(now.year, now.month);
    final next = DateTime(now.year, now.month + 1);
    String fmt(DateTime d) => '${d.year}-${d.month.toString().padLeft(2, '0')}';
    final set = <String>{
      '',
      fmt(current),
      fmt(next),
      if (cashFlowMonthFilter.isNotEmpty) cashFlowMonthFilter,
      for (final m in cashflow?.months ?? const <Stage3CashFlowMonthBucket>[])
        if (m.month.isNotEmpty) m.month,
    };
    final list = set.toList();
    list.sort((a, b) {
      if (a.isEmpty) return -1;
      if (b.isEmpty) return 1;
      return b.compareTo(a);
    });
    return list;
  }

  ActiveContext? get activeContext => _authApi.currentSession?.activeContext;

  bool get isPrincipal => activeContext?.role == AyaRole.principal;

  bool get isTrustee => activeContext?.role == AyaRole.trustee;

  bool get isAccountsStaff =>
      activeContext?.role == AyaRole.staff &&
      activeContext?.staffDepartment == AyaStaffDepartment.accountsFinance;

  bool get isHrStaff =>
      activeContext?.role == AyaRole.staff &&
      activeContext?.staffDepartment == AyaStaffDepartment.hrConfidential;

  bool get isExStudent => activeContext?.role == AyaRole.exStudent;

  /// Write access for fee settings, plans, structures, UTR approval, counter collection, and disbursements.
  /// Principal & Trustee are strictly read-only oversight.
  bool get canReconcileFees {
    final ctx = activeContext;
    if (ctx == null) return false;
    return ctx.role == AyaRole.schoolAdmin ||
        ctx.role == AyaRole.mainAdmin ||
        isAccountsStaff;
  }

  /// Backward-compatible alias.
  bool get canCollectFees => canReconcileFees;

  /// School-wide read oversight on Fees & Cash Flow (Accounts, Admin, Principal, Trustee).
  bool get canViewFinanceGovernance =>
      canReconcileFees || isPrincipal || isTrustee;

  /// Only payer and counter roles may request a UPI payment intent (`POST .../upi-intent`).
  /// Principal and Trustee receive read-only breakdowns without triggering 403 errors.
  bool get canCreateUpiIntent {
    final role = activeContext?.role;
    if (role == null) return false;
    return role == AyaRole.guardian ||
        role == AyaRole.student ||
        role == AyaRole.schoolAdmin ||
        isAccountsStaff;
  }

  bool get canAccessStudentFees {
    final role = activeContext?.role;
    if (role == null) return false;
    return canViewFinanceGovernance ||
        role == AyaRole.student ||
        role == AyaRole.guardian ||
        role == AyaRole.exStudent;
  }

  bool get canViewCashflow => canViewFinanceGovernance;

  bool get canManageCashflow => canReconcileFees;

  bool get canManagePayrollOrHr => canReconcileFees || isHrStaff;

  bool get canDisbursePayroll => canReconcileFees;

  bool get canViewPayrollOversight =>
      canManagePayrollOrHr || isPrincipal || isTrustee;

  bool get canAccessMyPayslips {
    final role = activeContext?.role;
    return role == AyaRole.teacher ||
        role == AyaRole.staff ||
        role == AyaRole.principal ||
        role == AyaRole.schoolAdmin;
  }

  bool get canViewPayroll => canViewPayrollOversight || canAccessMyPayslips;

  List<FinanceDomain> get visibleDomains => <FinanceDomain>[
    if (canAccessStudentFees) FinanceDomain.studentFees,
    if (canViewCashflow) FinanceDomain.cashFlow,
    if (canViewPayroll) FinanceDomain.staffPayroll,
  ];

  List<StudentFeesTab> get visibleFeesTabs {
    if (!canAccessStudentFees) return const <StudentFeesTab>[];
    if (isExStudent) return const <StudentFeesTab>[StudentFeesTab.paidLedger];
    return <StudentFeesTab>[
      StudentFeesTab.duesAndUpi,
      if (canViewFinanceGovernance) StudentFeesTab.utrQueue,
      StudentFeesTab.paidLedger,
      if (canViewFinanceGovernance) StudentFeesTab.feePlans,
      if (canViewFinanceGovernance) StudentFeesTab.yearlyFees,
      if (canViewFinanceGovernance) StudentFeesTab.upiSettings,
    ];
  }

  List<PayrollTab> get visiblePayrollTabs => <PayrollTab>[
    if (canViewPayrollOversight) PayrollTab.packages,
    if (canViewPayrollOversight) PayrollTab.runs,
    if (canViewPayrollOversight) PayrollTab.employeeSalaries,
    if (canAccessMyPayslips) PayrollTab.myPayslips,
  ];

  List<Stage3StudentFeeBill> get pendingVerificationQueue =>
      studentFees
          .where((b) => b.paymentStatus == 'pending_verification')
          .toList();

  List<Stage3StudentFeeBill> get filteredPaidLedger {
    final q = paidLedgerQuery.trim().toLowerCase();
    return studentFees.where((b) {
      if (!b.isPaid && b.paymentStatus != 'paid') return false;
      if (q.isEmpty) return true;
      final hay =
          '${b.studentName} ${b.feeTitle} ${b.utrNumber ?? ''} ${b.collectedMethod ?? ''}'
              .toLowerCase();
      return hay.contains(q);
    }).toList();
  }

  double get totalReceivableAmount => studentFees
      .where((b) => !b.isPaid)
      .fold<double>(0.0, (sum, b) => sum + b.totalPayable);

  double get totalCollectedAmount => studentFees
      .where((b) => b.isPaid)
      .fold<double>(0.0, (sum, b) => sum + b.amountPaid);

  Stage3StudentFeeBill? get selectedStudentBill {
    final target = selectedFeeStudentId;
    if (target == null) return null;
    for (final b in studentFees) {
      if (b.feeStudentId == target) return b;
    }
    return null;
  }

  void setPaidLedgerQuery(String query) {
    paidLedgerQuery = query;
    notifyListeners();
  }

  Future<void> selectStudentBill(int? feeStudentId) async {
    selectedFeeStudentId = feeStudentId;
    if (feeStudentId != null) {
      final matched =
          studentFees.where((b) => b.feeStudentId == feeStudentId).firstOrNull;
      if (matched != null) {
        selectedFeeVaultId = matched.feeId;
      }
      notifyListeners();
      await ensureUpiIntent(feeStudentId);
    } else {
      notifyListeners();
    }
  }

  void selectFeeVault(int feeId) {
    selectedFeeVaultId = feeId;
    notifyListeners();
  }

  void selectCashflowVault(int cashFlowId) {
    selectedCashflowVaultId = cashFlowId;
    notifyListeners();
  }

  Future<void> ensureUpiIntent(int feeStudentId) async {
    if (!canCreateUpiIntent) return;
    if (upiIntentsByBill.containsKey(feeStudentId) ||
        loadingUpiIntentIds.contains(feeStudentId) ||
        failedUpiIntentIds.contains(feeStudentId)) {
      return;
    }
    loadingUpiIntentIds.add(feeStudentId);
    try {
      final intent = await _financeApi.createFeeUpiIntent(feeStudentId);
      upiIntentsByBill[feeStudentId] = intent;
      failedUpiIntentIds.remove(feeStudentId);
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      notifyListeners();
    } catch (error, stackTrace) {
      failedUpiIntentIds.add(feeStudentId);
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      notifyListeners();
    } finally {
      loadingUpiIntentIds.remove(feeStudentId);
    }
  }

  Future<void> retryUpiIntent(int feeStudentId) async {
    failedUpiIntentIds.remove(feeStudentId);
    upiIntentsByBill.remove(feeStudentId);
    notifyListeners();
    await ensureUpiIntent(feeStudentId);
  }

  Future<void> setDomain(FinanceDomain next) async {
    if (domain == next) return;
    domain = next;
    actionErrorMessage = null;
    if (next == FinanceDomain.staffPayroll) {
      final allowed = visiblePayrollTabs;
      if (allowed.isNotEmpty && !allowed.contains(payrollTab)) {
        payrollTab = allowed.first;
      }
    }
    await load();
  }

  Future<void> setFeesTab(StudentFeesTab next) async {
    if (feesTab == next) return;
    feesTab = next;
    actionErrorMessage = null;
    notifyListeners();
  }

  Future<void> setPayrollTab(PayrollTab next) async {
    if (payrollTab == next) return;
    payrollTab = next;
    actionErrorMessage = null;
    notifyListeners();
  }

  Future<void> setCashFlowMonth(String month) async {
    cashFlowMonthFilter = month.trim();
    selectedCashflowVaultId = null;
    await load();
  }

  Future<void> setPayrollMonth(String month) async {
    payrollMonthFilter = month.trim();
    await load();
  }

  Future<void> load() async {
    final ctx = activeContext;
    final schoolId = ctx?.schoolId;
    if (ctx == null ||
        ((schoolId == null || schoolId <= 0) &&
            ctx.role != AyaRole.mainAdmin)) {
      return;
    }

    final allowedDomains = visibleDomains;
    if (allowedDomains.isEmpty) {
      isAccessDenied = true;
      errorMessage = null;
      hasLoaded = true;
      setBusy(false);
      return;
    }
    isAccessDenied = false;
    if (!allowedDomains.contains(domain)) {
      domain = allowedDomains.first;
    }

    final allowedFeeTabs = visibleFeesTabs;
    if (allowedFeeTabs.isNotEmpty && !allowedFeeTabs.contains(feesTab)) {
      feesTab = allowedFeeTabs.first;
    }
    final allowedPayrollTabs = visiblePayrollTabs;
    if (allowedPayrollTabs.isNotEmpty &&
        !allowedPayrollTabs.contains(payrollTab)) {
      payrollTab = allowedPayrollTabs.first;
    }

    final requestId = ++_loadCounter;
    errorMessage = null;
    setBusy(true);
    try {
      if (domain == FinanceDomain.studentFees) {
        final results = await Future.wait<Object>([
          _financeApi.getFeeSettings(),
          _financeApi.listStudentFees(
            studentId: ctx.role.isStudentOrGuardian ? ctx.studentId : null,
          ),
          if (canViewFinanceGovernance)
            _financeApi.listFeePlans()
          else
            Future<List<SchoolFeePlan>>.value(const <SchoolFeePlan>[]),
          if (canViewFinanceGovernance)
            _financeApi.listFees()
          else
            Future<List<Stage3FeeStructure>>.value(
              const <Stage3FeeStructure>[],
            ),
          _financeApi.getPaymentGatewayConfig().catchError(
            (_) => const SchoolPaymentGatewayConfig(),
          ),
          if (canViewFinanceGovernance)
            _financeApi.listPaymentGatewayProviders().catchError(
              (_) => const <PaymentGatewayProviderSpec>[],
            )
          else
            Future<List<PaymentGatewayProviderSpec>>.value(
              const <PaymentGatewayProviderSpec>[],
            ),
          if (canReconcileFees)
            _financeApi.listGatewayOrders().catchError(
              (_) => const <GatewayOrderStatus>[],
            )
          else
            Future<List<GatewayOrderStatus>>.value(
              const <GatewayOrderStatus>[],
            ),
        ]);
        if (requestId != _loadCounter) return;
        feeSettings = results[0] as SchoolFinanceSettings;
        studentFees = results[1] as List<Stage3StudentFeeBill>;
        feePlans = results[2] as List<SchoolFeePlan>;
        feesCatalog = results[3] as List<Stage3FeeStructure>;
        gatewayConfig = results[4] as SchoolPaymentGatewayConfig;
        gatewayProviders = results[5] as List<PaymentGatewayProviderSpec>;
        gatewayOrders = results[6] as List<GatewayOrderStatus>;
        _parseReturnPaymentQueryOnce();

        selectedFeeVaultId ??=
            studentFees.firstOrNull?.feeId ?? feesCatalog.firstOrNull?.feeId;
        if (selectedFeeStudentId != null &&
            !studentFees.any((b) => b.feeStudentId == selectedFeeStudentId)) {
          selectedFeeStudentId = null;
        }
        final preloadBillId =
            selectedFeeStudentId ?? studentFees.firstOrNull?.feeStudentId;
        if (preloadBillId != null && !isExStudent) {
          unawaited(ensureUpiIntent(preloadBillId));
        }
      } else if (domain == FinanceDomain.cashFlow) {
        final loaded = await _financeApi.listCashFlow(
          month: cashFlowMonthFilter.isEmpty ? null : cashFlowMonthFilter,
        );
        if (requestId != _loadCounter) return;
        cashflow = loaded;
        selectedCashflowVaultId =
            loaded.entries.any((e) => e.cashFlowId == selectedCashflowVaultId)
                ? selectedCashflowVaultId
                : loaded.entries.firstOrNull?.cashFlowId;
      } else {
        if (canViewPayrollOversight) {
          salaryPackages = await _financeApi.listSalaryPackages();
          payrollRuns = await _financeApi.listPayrollRuns();
          employeeSalaries = await _financeApi.listEmployeeSalaries(
            month: payrollMonthFilter.isEmpty ? null : payrollMonthFilter,
          );
        }
        if (canAccessMyPayslips) {
          myPayslips = await _financeApi.listMyPayslips();
        }
        if (requestId != _loadCounter) return;
      }
      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      if (requestId != _loadCounter) return;
      errorMessage = 'Could not load campus finance & payroll records.';
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (requestId == _loadCounter) setBusy(false);
    }
  }

  // ---------------------------------------------------------------------------
  // S3.1 Actions
  // ---------------------------------------------------------------------------

  Future<bool> submitStudentUtr(int feeStudentId, String utrNumber) async {
    return _runWrite(() async {
      final res = await _financeApi.submitFeeUtr(
        feeStudentId,
        utrNumber: utrNumber,
      );
      _replaceStudentBill(res.feeStudent);
    });
  }

  Future<FeeSettlementResult?> reconcileStudentUtr(
    int feeStudentId, {
    required bool approve,
    String? note,
  }) async {
    FeeSettlementResult? outcome;
    final ok = await _runWrite(() async {
      outcome = await _financeApi.reconcileFeeUtr(
        feeStudentId,
        approve: approve,
        note: note,
      );
      _replaceStudentBill(outcome!.feeStudent);
    });
    return ok ? outcome : null;
  }

  Future<BankCsvReconcileResult?> reconcileBankCsv({
    required String csvText,
    String filename = 'bank-statement.csv',
    bool dryRun = true,
  }) async {
    BankCsvReconcileResult? outcome;
    final ok = await _runWrite(() async {
      outcome = await _financeApi.reconcileBankStatementCsv(
        csvText: csvText,
        filename: filename,
        dryRun: dryRun,
      );
      if (!dryRun) {
        studentFees = await _financeApi.listStudentFees(
          studentId:
              (activeContext?.role.isStudentOrGuardian ?? false)
                  ? activeContext?.studentId
                  : null,
        );
      }
    });
    return ok ? outcome : null;
  }

  Future<FeeSettlementResult?> collectCounterPayment({
    required int feeStudentId,
    required String method,
    required double amountPaid,
    String? details,
    String? utrNumber,
  }) async {
    FeeSettlementResult? outcome;
    final ok = await _runWrite(() async {
      outcome = await _financeApi.collectCounterFee(
        feeStudentId: feeStudentId,
        collectedMethod: method,
        amountPaid: amountPaid,
        details: details,
        utrNumber: utrNumber,
      );
      _replaceStudentBill(outcome!.feeStudent);
    });
    return ok ? outcome : null;
  }

  Future<bool> saveFeePlan({
    int? existingPlanId,
    required String planTitle,
    required String planDescription,
    required double totalPreTaxCost,
    required double taxRate,
    required bool hasInstallments,
    required int numberOfInstallments,
    required double lateFeeAmount,
  }) async {
    return _runWrite(() async {
      if (existingPlanId == null) {
        await _financeApi.createFeePlan(
          planTitle: planTitle,
          planDescription: planDescription,
          totalPreTaxCost: totalPreTaxCost,
          taxRate: taxRate,
          hasInstallments: hasInstallments,
          numberOfInstallments: numberOfInstallments,
          lateFeeAmount: lateFeeAmount,
        );
      } else {
        await _financeApi.updateFeePlan(
          existingPlanId,
          planTitle: planTitle,
          planDescription: planDescription,
          totalPreTaxCost: totalPreTaxCost,
          taxRate: taxRate,
          hasInstallments: hasInstallments,
          numberOfInstallments: numberOfInstallments,
          lateFeeAmount: lateFeeAmount,
        );
      }
      feePlans = await _financeApi.listFeePlans();
    });
  }

  Future<bool> removeFeePlan(int planId) async {
    return _runWrite(() async {
      await _financeApi.deleteFeePlan(planId);
      feePlans = await _financeApi.listFeePlans();
    });
  }

  Future<bool> saveFeeStructure({
    int? existingFeeId,
    required String title,
    required String description,
    required String feeType,
    required List<Stage3FeeLineItem> lineItems,
    required double totalPreTax,
    required double taxRate,
    required bool hasLateFee,
    required double lateFee,
    required bool assignToStudents,
  }) async {
    return _runWrite(() async {
      if (existingFeeId == null) {
        await _financeApi.createFee(
          title: title,
          description: description,
          feeType: feeType,
          lineItems: lineItems,
          totalPreTax: totalPreTax,
          taxRate: taxRate,
          hasLateFee: hasLateFee,
          lateFee: lateFee,
          assignToStudents: assignToStudents,
        );
      } else {
        await _financeApi.updateFee(
          existingFeeId,
          title: title,
          description: description,
          lineItems: lineItems,
          totalPreTax: totalPreTax,
          taxRate: taxRate,
          hasLateFee: hasLateFee,
          lateFee: lateFee,
        );
      }
      feesCatalog = await _financeApi.listFees();
      studentFees = await _financeApi.listStudentFees(
        studentId:
            (activeContext?.role.isStudentOrGuardian ?? false)
                ? activeContext?.studentId
                : null,
      );
    });
  }

  Future<bool> removeFeeStructure(int feeId) async {
    return _runWrite(() async {
      await _financeApi.deleteFee(feeId);
      feesCatalog = await _financeApi.listFees();
    });
  }

  Future<bool> saveUpiAndGstSettings({
    required String receiverUpiId,
    required String merchantName,
    String? gstin,
    required double defaultTaxRate,
    required String defaultTaxTitle,
    required int lateFeeGraceDays,
    required double lateFeeFlatAmount,
  }) async {
    return _runWrite(() async {
      feeSettings = await _financeApi.updateFeeSettings(
        receiverUpiId: receiverUpiId,
        merchantName: merchantName,
        gstin: gstin,
        defaultTaxRate: defaultTaxRate,
        defaultTaxTitle: defaultTaxTitle,
        lateFeeGraceDays: lateFeeGraceDays,
        lateFeeFlatAmount: lateFeeFlatAmount,
      );
      upiIntentsByBill.clear();
    });
  }

  // ---------------------------------------------------------------------------
  // S3.2 CashFlow & Payroll Actions
  // ---------------------------------------------------------------------------

  Future<bool> saveCashFlowEntry({
    int? existingCashFlowId,
    required String month,
    required bool isIncome,
    required String title,
    required String type,
    required double amount,
    String? vendorName,
    String? notes,
  }) async {
    return _runWrite(() async {
      if (existingCashFlowId == null) {
        final created = await _financeApi.createCashFlowEntry(
          month: month,
          isIncome: isIncome,
          title: title,
          type: type,
          amount: amount,
          vendorName: vendorName,
          notes: notes,
        );
        selectedCashflowVaultId = created.cashFlowId;
      } else {
        await _financeApi.updateCashFlowEntry(
          existingCashFlowId,
          isIncome: isIncome,
          title: title,
          type: type,
          amount: amount,
          vendorName: vendorName,
          notes: notes,
        );
      }
      cashflow = await _financeApi.listCashFlow(
        month: cashFlowMonthFilter.isEmpty ? null : cashFlowMonthFilter,
      );
    });
  }

  Future<bool> removeCashFlowEntry(int cashFlowId) async {
    return _runWrite(() async {
      await _financeApi.deleteCashFlowEntry(cashFlowId);
      cashflow = await _financeApi.listCashFlow(
        month: cashFlowMonthFilter.isEmpty ? null : cashFlowMonthFilter,
      );
    });
  }

  Future<bool> saveSalaryPackage({
    int? existingPackageId,
    required String title,
    required String roleBand,
    required double baseSalary,
    required List<PayrollComponent> earnings,
    required List<PayrollComponent> deductions,
  }) async {
    return _runWrite(() async {
      if (existingPackageId == null) {
        await _financeApi.createSalaryPackage(
          title: title,
          roleBand: roleBand,
          baseSalary: baseSalary,
          earnings: earnings,
          deductions: deductions,
        );
      } else {
        await _financeApi.updateSalaryPackage(
          existingPackageId,
          title: title,
          baseSalary: baseSalary,
          earnings: earnings,
          deductions: deductions,
        );
      }
      salaryPackages = await _financeApi.listSalaryPackages();
    });
  }

  Future<bool> removeSalaryPackage(int packageId) async {
    return _runWrite(() async {
      await _financeApi.deleteSalaryPackage(packageId);
      salaryPackages = await _financeApi.listSalaryPackages();
    });
  }

  Future<PayrollRunCreateResult?> generateMonthlyPayrollRun(
    String month,
  ) async {
    PayrollRunCreateResult? created;
    final ok = await _runWrite(() async {
      created = await _financeApi.createPayrollRun(month: month);
      payrollMonthFilter = month.trim();
      payrollRuns = await _financeApi.listPayrollRuns();
      employeeSalaries = await _financeApi.listEmployeeSalaries(
        month: payrollMonthFilter,
      );
      if (canAccessMyPayslips) {
        myPayslips = await _financeApi.listMyPayslips();
      }
    });
    return ok ? created : null;
  }

  Future<EmployeeSalaryPayResult?> disburseEmployeeSalary(
    int employeeSalaryId, {
    String paymentMode = 'bank_transfer',
    String? utrOrRef,
  }) async {
    EmployeeSalaryPayResult? result;
    final ok = await _runWrite(() async {
      result = await _financeApi.payEmployeeSalary(
        employeeSalaryId,
        paymentMode: paymentMode,
        utrOrRef: utrOrRef,
      );
      employeeSalaries = await _financeApi.listEmployeeSalaries(
        month: payrollMonthFilter.isEmpty ? null : payrollMonthFilter,
      );
      if (canReconcileFees) {
        payrollRuns = await _financeApi.listPayrollRuns();
      }
      if (canAccessMyPayslips) {
        myPayslips = await _financeApi.listMyPayslips();
      }
    });
    return ok ? result : null;
  }

  void _replaceStudentBill(Stage3StudentFeeBill updated) {
    final idx = studentFees.indexWhere(
      (b) => b.feeStudentId == updated.feeStudentId,
    );
    if (idx < 0) {
      studentFees = <Stage3StudentFeeBill>[updated, ...studentFees];
    } else {
      final copy = List<Stage3StudentFeeBill>.of(studentFees);
      copy[idx] = updated;
      studentFees = copy;
    }
  }

  Future<bool> _runWrite(Future<void> Function() action) async {
    isSaving = true;
    actionErrorMessage = null;
    notifyListeners();
    try {
      await action();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on ApiException catch (error, stackTrace) {
      actionErrorMessage = error.message;
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } catch (error, stackTrace) {
      actionErrorMessage = 'Could not complete finance update.';
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  // ---------------------------------------------------------------------------
  // BYO Bharatiya Payment Gateways, Signed /p/{token} Links & Tally Export
  // ---------------------------------------------------------------------------

  Future<bool> savePaymentGatewayConfig({
    required String provider,
    required String environment,
    required bool isActive,
    Map<String, String> credentials = const <String, String>{},
  }) async {
    return _runWrite(() async {
      gatewayConfig = await _financeApi.updatePaymentGatewayConfig(
        provider: provider,
        environment: environment,
        isActive: isActive,
        credentials: credentials,
      );
    });
  }

  Future<PaymentGatewayTestResult?> testPaymentGatewayConnection() async {
    isSaving = true;
    actionErrorMessage = null;
    notifyListeners();
    try {
      final res = await _financeApi.testPaymentGatewayConfig();
      gatewayConfig = await _financeApi.getPaymentGatewayConfig();
      return res;
    } on ApiException catch (error, stackTrace) {
      actionErrorMessage = error.message;
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } catch (error, stackTrace) {
      actionErrorMessage = 'Could not test payment gateway connection.';
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<GatewayCheckoutSession?> startOnlineGatewayCheckout(
    int feeStudentId,
  ) async {
    isSaving = true;
    actionErrorMessage = null;
    notifyListeners();
    try {
      final session = await _financeApi.createFeeGatewayCheckout(feeStudentId);
      activeGatewayOrderRef = session.orderRef;
      activeGatewayOrderStatus = GatewayOrderStatus(
        orderRef: session.orderRef,
        provider: session.provider,
        environment: session.environment,
        status: 'pending',
        amountInr: session.amountInr,
      );
      return session;
    } on ApiException catch (error, stackTrace) {
      actionErrorMessage = error.message;
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } catch (error, stackTrace) {
      actionErrorMessage = 'Could not start online payment right now.';
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<GatewayOrderStatus?> syncActiveGatewayOrder({
    bool forceSync = false,
  }) async {
    final ref = activeGatewayOrderRef;
    if (ref == null || ref.isEmpty) return null;
    try {
      final st = await _financeApi.syncGatewayOrderStatus(
        ref,
        forceSync: forceSync,
      );
      activeGatewayOrderStatus = st;
      if (st.status == 'paid') {
        activeGatewayOrderRef = null;
        await load();
      } else {
        notifyListeners();
      }
      return st;
    } catch (_) {
      return null;
    }
  }

  void clearActiveGatewayOrder() {
    activeGatewayOrderRef = null;
    activeGatewayOrderStatus = null;
    notifyListeners();
  }

  Future<PublicFeePaymentLink?> createSignedPaymentLink(
    int feeStudentId,
  ) async {
    try {
      return await _financeApi.createPublicFeePaymentLink(feeStudentId);
    } catch (_) {
      return null;
    }
  }

  List<GatewayOrderStatus> get gatewayAlertOrders =>
      gatewayOrders
          .where(
            (o) =>
                o.status == 'duplicate_paid_needs_refund' ||
                o.status == 'needs_manual_review',
          )
          .toList();

  void _parseReturnPaymentQueryOnce() {
    if (_parsedInitialReturnUri) return;
    _parsedInitialReturnUri = true;
    final params = <String, String>{...Uri.base.queryParameters};
    final frag = Uri.base.fragment;
    final qIdx = frag.indexOf('?');
    if (qIdx >= 0 && qIdx + 1 < frag.length) {
      params.addAll(Uri.splitQueryString(frag.substring(qIdx + 1)));
    }
    final status = params['payment_status']?.trim().toLowerCase();
    final ref = params['order_ref']?.trim();
    if (status == 'success' || status == 'pending' || status == 'failed') {
      returnPaymentStatus = status;
      returnOrderRef = (ref != null && ref.isNotEmpty) ? ref : null;
      if (status == 'pending' && returnOrderRef != null) {
        activeGatewayOrderRef = returnOrderRef;
        unawaited(syncActiveGatewayOrder(forceSync: false));
      }
    }
  }

  void dismissReturnPaymentBanner() {
    returnPaymentStatus = null;
    returnOrderRef = null;
    notifyListeners();
  }

  Future<Map<String, dynamic>?> reconcileGatewaySettlementBatch({
    required String settlementUtr,
    required List<Map<String, dynamic>> items,
  }) async {
    Map<String, dynamic>? result;
    final ok = await _runWrite(() async {
      result = await _financeApi.reconcileGatewaySettlements(
        settlementUtr: settlementUtr,
        items: items,
      );
      if (canReconcileFees) {
        gatewayOrders = await _financeApi.listGatewayOrders();
      }
    });
    return ok ? result : null;
  }

  Future<String?> exportSettlementsTallyCsv() async {
    try {
      return await _financeApi.exportSettlementsTallyCsv();
    } catch (_) {
      return null;
    }
  }
}
