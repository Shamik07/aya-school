import 'finance_payroll_models.dart';

/// Unified Stage 3 (`S3.1`, `S3.2`, `S3.3`) Campus Finance, Direct UPI/UTR,
/// Monthly CashFlow, 4-Tab Staff Payroll, and SaaS Subscription Billing API.
abstract interface class FinancePayrollApi {
  // ---------------------------------------------------------------------------
  // S3.1 — 6-Tab Fees CRUD, Direct School UPI/QR Intent & UTR Reconciliation
  // ---------------------------------------------------------------------------

  Future<SchoolFinanceSettings> getFeeSettings();

  Future<SchoolFinanceSettings> updateFeeSettings({
    String? receiverUpiId,
    String? merchantName,
    String? gstin,
    double? defaultTaxRate,
    String? defaultTaxTitle,
    int? lateFeeGraceDays,
    double? lateFeeFlatAmount,
    Map<String, dynamic>? lateFeeRules,
  });

  Future<List<SchoolFeePlan>> listFeePlans();

  Future<SchoolFeePlan> createFeePlan({
    required String planTitle,
    String? planDescription,
    required double totalPreTaxCost,
    double taxRate = 0.0,
    String? taxTitle,
    bool hasInstallments = false,
    int? numberOfInstallments,
    int? numberOfDaysBetweenInstallments,
    double lateFeeAmount = 0.0,
    bool isPublic = true,
    int? courseYearId,
    int? schoolClassId,
  });

  Future<SchoolFeePlan> updateFeePlan(
    int planId, {
    String? planTitle,
    String? planDescription,
    double? totalPreTaxCost,
    double? taxRate,
    bool? hasInstallments,
    int? numberOfInstallments,
    double? lateFeeAmount,
  });

  Future<void> deleteFeePlan(int planId);

  Future<List<Stage3FeeStructure>> listFees();

  Future<FeeCreateResult> createFee({
    required String title,
    String? description,
    String feeType = 'school',
    int? feePlanId,
    int? courseYearId,
    int? schoolClassId,
    int? schoolDivId,
    List<Stage3FeeLineItem> lineItems = const <Stage3FeeLineItem>[],
    double? totalPreTax,
    double? taxRate,
    String? taxTitle,
    bool hasLateFee = false,
    double? lateFee,
    bool isCompulsory = true,
    bool isLive = true,
    bool isOverDue = false,
    String? dateExpiry,
    bool assignToStudents = false,
    List<int>? studentIds,
  });

  Future<Stage3FeeStructure> updateFee(
    int feeId, {
    String? title,
    String? description,
    List<Stage3FeeLineItem>? lineItems,
    double? totalPreTax,
    double? taxRate,
    bool? hasLateFee,
    double? lateFee,
    bool? isLive,
    bool? isOverDue,
    String? dateExpiry,
  });

  Future<void> deleteFee(int feeId);

  Future<List<Stage3StudentFeeBill>> listStudentFees({
    int? studentId,
    String? status,
  });

  Future<FeeUpiIntent> createFeeUpiIntent(int feeStudentId);

  Future<FeeUtrSubmitResult> submitFeeUtr(
    int feeStudentId, {
    required String utrNumber,
  });

  Future<FeeSettlementResult> collectCounterFee({
    required int feeStudentId,
    required String collectedMethod,
    required double amountPaid,
    String? details,
    String? utrNumber,
  });

  Future<FeeSettlementResult> reconcileFeeUtr(
    int feeStudentId, {
    required bool approve,
    String? note,
    double? amountPaid,
  });

  Future<BankCsvReconcileResult> reconcileBankStatementCsv({
    required String csvText,
    String filename = 'bank-statement.csv',
    bool dryRun = true,
  });

  // ---------------------------------------------------------------------------
  // S3.2 — Monthly CashFlow CRUD & 4-Tab Staff Payroll
  // ---------------------------------------------------------------------------

  Future<Stage3CashFlowBundle> listCashFlow({String? month});

  Future<Stage3CashFlowEntry> createCashFlowEntry({
    required String month,
    required bool isIncome,
    required String title,
    String type = 'vendor_invoice',
    required double amount,
    String? vendorName,
    int? documentId,
    String? notes,
  });

  Future<Stage3CashFlowEntry> updateCashFlowEntry(
    int cashFlowId, {
    bool? isIncome,
    String? title,
    String? type,
    double? amount,
    String? vendorName,
    int? documentId,
    String? notes,
  });

  Future<void> deleteCashFlowEntry(int cashFlowId);

  Future<List<SalaryPackageRecord>> listSalaryPackages();

  Future<SalaryPackageRecord> createSalaryPackage({
    required String title,
    String roleBand = 'teacher',
    int? employeeId,
    required double baseSalary,
    List<PayrollComponent> earnings = const <PayrollComponent>[],
    List<PayrollComponent> deductions = const <PayrollComponent>[],
  });

  Future<SalaryPackageRecord> updateSalaryPackage(
    int packageId, {
    String? title,
    int? employeeId,
    double? baseSalary,
    List<PayrollComponent>? earnings,
    List<PayrollComponent>? deductions,
  });

  Future<void> deleteSalaryPackage(int packageId);

  Future<List<PayrollRunRecord>> listPayrollRuns();

  Future<PayrollRunCreateResult> createPayrollRun({required String month});

  Future<List<EmployeeSalaryRecord>> listEmployeeSalaries({
    String? month,
    String? paymentStatus,
  });

  Future<EmployeeSalaryPayResult> payEmployeeSalary(
    int employeeSalaryId, {
    String paymentMode = 'bank_transfer',
    String? utrOrRef,
  });

  Future<List<EmployeeSalaryRecord>> listMyPayslips();

  // ---------------------------------------------------------------------------
  // S3.3 — SaaS Subscriptions, Bill UPI/UTR Checkout & Main Super-Admin CRM
  // ---------------------------------------------------------------------------

  Future<Stage3SubscriptionBundle> getSubscriptionBundle();

  Future<SubscriptionBillUpiIntent> createSubscriptionBillUpiIntent(int billId);

  Future<SubscriptionBillPayResult> paySubscriptionBill(
    int billId, {
    String paymentMethod = 'upi_utr',
    String? utrNumber,
    String? notes,
  });

  Future<AdminSubscriptionPlansBundle> listAdminSubscriptionPlans();

  Future<AdminPlanUpsertResult> createAdminSubscriptionPlan({
    String? planTitle,
    String? planAbb,
    int numberOfDays = 365,
    int numberOfGraceDays = 14,
    double? chargePerStudent,
    int prePaidNumberOfSms = 5000,
    String taxTitle = 'GST',
    double taxRate = 18.0,
    bool generateInvoiceOnly = false,
    int? subscriptionPlanId,
    int? generateForSchoolId,
    int studentCount = 100,
    String? billTitle,
  });

  Future<AdminPlanUpsertResult> updateAdminSubscriptionPlan(
    int planId, {
    String? planTitle,
    double? chargePerStudent,
    int? numberOfDays,
    double? taxRate,
    int? generateForSchoolId,
    int studentCount = 100,
    String? billTitle,
  });

  Future<List<AdminClientNote>> listAdminClientNotes({
    int? schoolId,
    int? guestSchoolId,
    String? followUpStatus,
  });

  Future<AdminClientNote> createAdminClientNote({
    int? schoolId,
    int? guestSchoolId,
    required String title,
    String description = '',
    bool isReminder = false,
    String? reminderDate,
    String followUpStatus = 'open',
  });

  Future<AdminClientNote> updateAdminClientNote(
    int noteId, {
    String? title,
    String? description,
    bool? isReminder,
    String? reminderDate,
    String? followUpStatus,
  });

  Future<void> deleteAdminClientNote(int noteId);

  // ---------------------------------------------------------------------------
  // BYO Bharatiya Payment Gateways, Signed /p/{token} Links & T+1 Settlements
  // ---------------------------------------------------------------------------

  Future<List<PaymentGatewayProviderSpec>> listPaymentGatewayProviders();

  Future<SchoolPaymentGatewayConfig> getPaymentGatewayConfig();

  Future<SchoolPaymentGatewayConfig> updatePaymentGatewayConfig({
    required String provider,
    required String environment,
    required bool isActive,
    Map<String, String> credentials = const <String, String>{},
  });

  Future<PaymentGatewayTestResult> testPaymentGatewayConfig();

  Future<GatewayCheckoutSession> createFeeGatewayCheckout(
    int feeStudentId, {
    String? purpose,
  });

  Future<GatewayOrderStatus> syncGatewayOrderStatus(
    String orderRef, {
    bool forceSync = false,
  });

  Future<List<GatewayOrderStatus>> listGatewayOrders({String? status});

  Future<PublicFeePaymentLink> createPublicFeePaymentLink(int feeStudentId);

  Future<Map<String, dynamic>> reconcileGatewaySettlements({
    required String settlementUtr,
    required List<Map<String, dynamic>> items,
  });

  Future<String> exportSettlementsTallyCsv({String? settlementUtr});
}
