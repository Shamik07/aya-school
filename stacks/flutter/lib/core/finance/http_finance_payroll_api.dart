import 'dart:convert';

import '../api/aya_api_client.dart';
import 'finance_payroll_api.dart';
import 'finance_payroll_models.dart';

/// REST/OpenAPI implementation of [FinancePayrollApi] backed by Stage 3 `/api/v1/*` endpoints.
final class HttpFinancePayrollApi implements FinancePayrollApi {
  HttpFinancePayrollApi(this._client);

  final AyaApiClient _client;

  // ---------------------------------------------------------------------------
  // S3.1 — 6-Tab Fees CRUD, Direct School UPI/QR Intent & UTR Reconciliation
  // ---------------------------------------------------------------------------

  @override
  Future<SchoolFinanceSettings> getFeeSettings() async {
    final res = await _client.getJson('/api/v1/fees/settings');
    return SchoolFinanceSettings.fromJson(res);
  }

  @override
  Future<SchoolFinanceSettings> updateFeeSettings({
    String? receiverUpiId,
    String? merchantName,
    String? gstin,
    double? defaultTaxRate,
    String? defaultTaxTitle,
    int? lateFeeGraceDays,
    double? lateFeeFlatAmount,
    Map<String, dynamic>? lateFeeRules,
  }) async {
    final res = await _client.patchJson('/api/v1/fees/settings', {
      if (receiverUpiId != null) 'receiver_upi_id': receiverUpiId.trim(),
      if (merchantName != null) 'merchant_name': merchantName.trim(),
      if (gstin != null) 'gstin': gstin.trim(),
      if (defaultTaxRate != null) 'default_tax_rate': defaultTaxRate,
      if (defaultTaxTitle != null) 'default_tax_title': defaultTaxTitle.trim(),
      if (lateFeeGraceDays != null) 'late_fee_grace_days': lateFeeGraceDays,
      if (lateFeeFlatAmount != null) 'late_fee_flat_amount': lateFeeFlatAmount,
      if (lateFeeRules != null) 'late_fee_rules': lateFeeRules,
    });
    return SchoolFinanceSettings.fromJson(res);
  }

  @override
  Future<List<SchoolFeePlan>> listFeePlans() async {
    final res = await _client.getJson('/api/v1/fees/plans');
    final raw = res['fee_plans'] as List<dynamic>? ?? const <dynamic>[];
    return <SchoolFeePlan>[
      for (final item in raw)
        if (item is Map<String, dynamic>) SchoolFeePlan.fromJson(item),
    ];
  }

  @override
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
  }) async {
    final res = await _client.postJson('/api/v1/fees/plans', {
      'plan_title': planTitle.trim(),
      if (planDescription != null && planDescription.trim().isNotEmpty)
        'plan_description': planDescription.trim(),
      'total_pre_tax_cost': totalPreTaxCost,
      'tax_rate': taxRate,
      if (taxTitle != null && taxTitle.trim().isNotEmpty)
        'tax_title': taxTitle.trim(),
      'has_installments': hasInstallments,
      if (numberOfInstallments != null)
        'number_of_installments': numberOfInstallments,
      if (numberOfDaysBetweenInstallments != null)
        'number_of_days_between_installments': numberOfDaysBetweenInstallments,
      'late_fee_amount': lateFeeAmount,
      'is_public': isPublic,
      if (courseYearId != null) 'course_year_id': courseYearId,
      if (schoolClassId != null) 'school_class_id': schoolClassId,
    });
    return SchoolFeePlan.fromJson(
      res['fee_plan'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<SchoolFeePlan> updateFeePlan(
    int planId, {
    String? planTitle,
    String? planDescription,
    double? totalPreTaxCost,
    double? taxRate,
    bool? hasInstallments,
    int? numberOfInstallments,
    double? lateFeeAmount,
  }) async {
    final res = await _client.patchJson('/api/v1/fees/plans/$planId', {
      if (planTitle != null) 'plan_title': planTitle.trim(),
      if (planDescription != null) 'plan_description': planDescription.trim(),
      if (totalPreTaxCost != null) 'total_pre_tax_cost': totalPreTaxCost,
      if (taxRate != null) 'tax_rate': taxRate,
      if (hasInstallments != null) 'has_installments': hasInstallments,
      if (numberOfInstallments != null)
        'number_of_installments': numberOfInstallments,
      if (lateFeeAmount != null) 'late_fee_amount': lateFeeAmount,
    });
    return SchoolFeePlan.fromJson(
      res['fee_plan'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<void> deleteFeePlan(int planId) async {
    await _client.deleteJson('/api/v1/fees/plans/$planId');
  }

  @override
  Future<List<Stage3FeeStructure>> listFees() async {
    final res = await _client.getJson('/api/v1/fees');
    final raw = res['fees'] as List<dynamic>? ?? const <dynamic>[];
    return <Stage3FeeStructure>[
      for (final item in raw)
        if (item is Map<String, dynamic>) Stage3FeeStructure.fromJson(item),
    ];
  }

  @override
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
  }) async {
    final res = await _client.postJson('/api/v1/fees', {
      'title': title.trim(),
      if (description != null && description.trim().isNotEmpty)
        'description': description.trim(),
      'fee_type': feeType,
      if (feePlanId != null) 'fee_plan_id': feePlanId,
      if (courseYearId != null) 'course_year_id': courseYearId,
      if (schoolClassId != null) 'school_class_id': schoolClassId,
      if (schoolDivId != null) 'school_div_id': schoolDivId,
      if (lineItems.isNotEmpty)
        'line_items': [for (final item in lineItems) item.toJson()],
      if (totalPreTax != null) 'total_pre_tax': totalPreTax,
      if (taxRate != null) 'tax_rate': taxRate,
      if (taxTitle != null && taxTitle.trim().isNotEmpty)
        'tax_title': taxTitle.trim(),
      'has_late_fee': hasLateFee,
      if (lateFee != null) 'late_fee': lateFee,
      'is_compulsory': isCompulsory,
      'is_live': isLive,
      'is_over_due': isOverDue,
      if (dateExpiry != null && dateExpiry.trim().isNotEmpty)
        'date_expiry': dateExpiry.trim(),
      'assign_to_students': assignToStudents,
      if (studentIds != null && studentIds.isNotEmpty)
        'student_ids': studentIds,
    });
    return FeeCreateResult.fromJson(res);
  }

  @override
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
  }) async {
    final res = await _client.patchJson('/api/v1/fees/$feeId', {
      if (title != null) 'title': title.trim(),
      if (description != null) 'description': description.trim(),
      if (lineItems != null)
        'line_items': [for (final item in lineItems) item.toJson()],
      if (totalPreTax != null) 'total_pre_tax': totalPreTax,
      if (taxRate != null) 'tax_rate': taxRate,
      if (hasLateFee != null) 'has_late_fee': hasLateFee,
      if (lateFee != null) 'late_fee': lateFee,
      if (isLive != null) 'is_live': isLive,
      if (isOverDue != null) 'is_over_due': isOverDue,
      if (dateExpiry != null) 'date_expiry': dateExpiry.trim(),
    });
    return Stage3FeeStructure.fromJson(
      res['fee'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<void> deleteFee(int feeId) async {
    await _client.deleteJson('/api/v1/fees/$feeId');
  }

  @override
  Future<List<Stage3StudentFeeBill>> listStudentFees({
    int? studentId,
    String? status,
  }) async {
    final res = await _client.getJson(
      '/api/v1/fees/students',
      query: {
        if (studentId != null) 'student_id': '$studentId',
        if (status != null && status.trim().isNotEmpty) 'status': status.trim(),
      },
    );
    final raw = res['fee_students'] as List<dynamic>? ?? const <dynamic>[];
    return <Stage3StudentFeeBill>[
      for (final item in raw)
        if (item is Map<String, dynamic>) Stage3StudentFeeBill.fromJson(item),
    ];
  }

  @override
  Future<FeeUpiIntent> createFeeUpiIntent(int feeStudentId) async {
    final res = await _client.postJson(
      '/api/v1/fees/students/$feeStudentId/upi-intent',
      const <String, dynamic>{},
    );
    return FeeUpiIntent.fromJson(res);
  }

  @override
  Future<FeeUtrSubmitResult> submitFeeUtr(
    int feeStudentId, {
    required String utrNumber,
  }) async {
    final res = await _client.postJson(
      '/api/v1/fees/students/$feeStudentId/submit-utr',
      {'utr_number': utrNumber.trim()},
    );
    return FeeUtrSubmitResult.fromJson(res);
  }

  @override
  Future<FeeSettlementResult> collectCounterFee({
    required int feeStudentId,
    required String collectedMethod,
    required double amountPaid,
    String? details,
    String? utrNumber,
  }) async {
    final res = await _client.postJson('/api/v1/fees/collect', {
      'fee_student_id': feeStudentId,
      'collected_method': collectedMethod.trim(),
      'amount_paid': amountPaid,
      if (details != null && details.trim().isNotEmpty)
        'details': details.trim(),
      if (utrNumber != null && utrNumber.trim().isNotEmpty)
        'utr_number': utrNumber.trim(),
    });
    return FeeSettlementResult.fromJson(res);
  }

  @override
  Future<FeeSettlementResult> reconcileFeeUtr(
    int feeStudentId, {
    required bool approve,
    String? note,
    double? amountPaid,
  }) async {
    final res = await _client
        .postJson('/api/v1/fees/students/$feeStudentId/reconcile', {
          'decision': approve ? 'approve' : 'reject',
          if (note != null && note.trim().isNotEmpty) 'note': note.trim(),
          if (amountPaid != null && amountPaid > 0) 'amount_paid': amountPaid,
        });
    return FeeSettlementResult.fromJson(res);
  }

  @override
  Future<BankCsvReconcileResult> reconcileBankStatementCsv({
    required String csvText,
    String filename = 'bank-statement.csv',
    bool dryRun = true,
  }) async {
    final res = await _client
        .postJson('/api/v1/fees/bank-statement/reconcile', {
          'csv_text': csvText,
          'filename':
              filename.trim().isEmpty ? 'bank-statement.csv' : filename.trim(),
          'dry_run': dryRun,
        });
    return BankCsvReconcileResult.fromJson(res);
  }

  // ---------------------------------------------------------------------------
  // S3.2 — Monthly CashFlow CRUD & 4-Tab Staff Payroll
  // ---------------------------------------------------------------------------

  @override
  Future<Stage3CashFlowBundle> listCashFlow({String? month}) async {
    final res = await _client.getJson(
      '/api/v1/finances/cashflow',
      query: {
        if (month != null && month.trim().isNotEmpty) 'month': month.trim(),
      },
    );
    return Stage3CashFlowBundle.fromJson(res);
  }

  @override
  Future<Stage3CashFlowEntry> createCashFlowEntry({
    required String month,
    required bool isIncome,
    required String title,
    String type = 'vendor_invoice',
    required double amount,
    String? vendorName,
    int? documentId,
    String? notes,
  }) async {
    final res = await _client.postJson('/api/v1/finances/cashflow', {
      'month': month.trim(),
      'is_income': isIncome,
      'title': title.trim(),
      'type': type.trim(),
      'amount': amount,
      if (vendorName != null && vendorName.trim().isNotEmpty)
        'vendor_name': vendorName.trim(),
      if (documentId != null) 'document_id': documentId,
      if (notes != null && notes.trim().isNotEmpty) 'notes': notes.trim(),
    });
    return Stage3CashFlowEntry.fromJson(
      res['entry'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<Stage3CashFlowEntry> updateCashFlowEntry(
    int cashFlowId, {
    bool? isIncome,
    String? title,
    String? type,
    double? amount,
    String? vendorName,
    int? documentId,
    String? notes,
  }) async {
    final res = await _client
        .patchJson('/api/v1/finances/cashflow/$cashFlowId', {
          if (isIncome != null) 'is_income': isIncome,
          if (title != null) 'title': title.trim(),
          if (type != null) 'type': type.trim(),
          if (amount != null) 'amount': amount,
          if (vendorName != null) 'vendor_name': vendorName.trim(),
          if (documentId != null) 'document_id': documentId,
          if (notes != null) 'notes': notes.trim(),
        });
    return Stage3CashFlowEntry.fromJson(
      res['entry'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<void> deleteCashFlowEntry(int cashFlowId) async {
    await _client.deleteJson('/api/v1/finances/cashflow/$cashFlowId');
  }

  @override
  Future<List<SalaryPackageRecord>> listSalaryPackages() async {
    final res = await _client.getJson('/api/v1/salaries/packages');
    final raw = res['packages'] as List<dynamic>? ?? const <dynamic>[];
    return <SalaryPackageRecord>[
      for (final item in raw)
        if (item is Map<String, dynamic>) SalaryPackageRecord.fromJson(item),
    ];
  }

  @override
  Future<SalaryPackageRecord> createSalaryPackage({
    required String title,
    String roleBand = 'teacher',
    int? employeeId,
    required double baseSalary,
    List<PayrollComponent> earnings = const <PayrollComponent>[],
    List<PayrollComponent> deductions = const <PayrollComponent>[],
  }) async {
    final res = await _client.postJson('/api/v1/salaries/packages', {
      'title': title.trim(),
      'role_band': roleBand.trim(),
      if (employeeId != null) 'employee_id': employeeId,
      'base_salary': baseSalary,
      'earnings': [for (final c in earnings) c.toJson()],
      'deductions': [for (final c in deductions) c.toJson()],
    });
    return SalaryPackageRecord.fromJson(
      res['package'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<SalaryPackageRecord> updateSalaryPackage(
    int packageId, {
    String? title,
    int? employeeId,
    double? baseSalary,
    List<PayrollComponent>? earnings,
    List<PayrollComponent>? deductions,
  }) async {
    final res = await _client.patchJson(
      '/api/v1/salaries/packages/$packageId',
      {
        if (title != null) 'title': title.trim(),
        if (employeeId != null) 'employee_id': employeeId,
        if (baseSalary != null) 'base_salary': baseSalary,
        if (earnings != null)
          'earnings': [for (final c in earnings) c.toJson()],
        if (deductions != null)
          'deductions': [for (final c in deductions) c.toJson()],
      },
    );
    return SalaryPackageRecord.fromJson(
      res['package'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<void> deleteSalaryPackage(int packageId) async {
    await _client.deleteJson('/api/v1/salaries/packages/$packageId');
  }

  @override
  Future<List<PayrollRunRecord>> listPayrollRuns() async {
    final res = await _client.getJson('/api/v1/salaries/runs');
    final raw = res['runs'] as List<dynamic>? ?? const <dynamic>[];
    return <PayrollRunRecord>[
      for (final item in raw)
        if (item is Map<String, dynamic>) PayrollRunRecord.fromJson(item),
    ];
  }

  @override
  Future<PayrollRunCreateResult> createPayrollRun({
    required String month,
  }) async {
    final res = await _client.postJson('/api/v1/salaries/runs', {
      'month': month.trim(),
    });
    return PayrollRunCreateResult.fromJson(res);
  }

  @override
  Future<List<EmployeeSalaryRecord>> listEmployeeSalaries({
    String? month,
    String? paymentStatus,
  }) async {
    final res = await _client.getJson(
      '/api/v1/salaries/employees',
      query: {
        if (month != null && month.trim().isNotEmpty) 'month': month.trim(),
        if (paymentStatus != null && paymentStatus.trim().isNotEmpty)
          'payment_status': paymentStatus.trim(),
      },
    );
    final raw = res['employee_salaries'] as List<dynamic>? ?? const <dynamic>[];
    return <EmployeeSalaryRecord>[
      for (final item in raw)
        if (item is Map<String, dynamic>) EmployeeSalaryRecord.fromJson(item),
    ];
  }

  @override
  Future<EmployeeSalaryPayResult> payEmployeeSalary(
    int employeeSalaryId, {
    String paymentMode = 'bank_transfer',
    String? utrOrRef,
  }) async {
    final res = await _client
        .postJson('/api/v1/salaries/employees/$employeeSalaryId/pay', {
          'payment_mode': paymentMode.trim(),
          if (utrOrRef != null && utrOrRef.trim().isNotEmpty)
            'utr_or_ref': utrOrRef.trim(),
        });
    return EmployeeSalaryPayResult.fromJson(res);
  }

  @override
  Future<List<EmployeeSalaryRecord>> listMyPayslips() async {
    final res = await _client.getJson('/api/v1/salaries/my-payslips');
    final raw = res['payslips'] as List<dynamic>? ?? const <dynamic>[];
    return <EmployeeSalaryRecord>[
      for (final item in raw)
        if (item is Map<String, dynamic>) EmployeeSalaryRecord.fromJson(item),
    ];
  }

  // ---------------------------------------------------------------------------
  // S3.3 — SaaS Subscriptions, Bill UPI/UTR Checkout & Main Super-Admin CRM
  // ---------------------------------------------------------------------------

  @override
  Future<Stage3SubscriptionBundle> getSubscriptionBundle() async {
    final res = await _client.getJson('/api/v1/subscription');
    return Stage3SubscriptionBundle.fromJson(res);
  }

  @override
  Future<SubscriptionBillUpiIntent> createSubscriptionBillUpiIntent(
    int billId,
  ) async {
    final res = await _client.postJson(
      '/api/v1/subscription/bills/$billId/upi-intent',
      const <String, dynamic>{},
    );
    return SubscriptionBillUpiIntent.fromJson(res);
  }

  @override
  Future<SubscriptionBillPayResult> paySubscriptionBill(
    int billId, {
    String paymentMethod = 'upi_utr',
    String? utrNumber,
    String? notes,
  }) async {
    final res = await _client
        .postJson('/api/v1/subscription/bills/$billId/pay', {
          'payment_method': paymentMethod.trim(),
          if (utrNumber != null && utrNumber.trim().isNotEmpty)
            'utr_number': utrNumber.trim(),
          if (notes != null && notes.trim().isNotEmpty) 'notes': notes.trim(),
        });
    return SubscriptionBillPayResult.fromJson(res);
  }

  @override
  Future<AdminSubscriptionPlansBundle> listAdminSubscriptionPlans() async {
    final res = await _client.getJson('/api/v1/admin/subscription-plans');
    return AdminSubscriptionPlansBundle.fromJson(res);
  }

  @override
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
  }) async {
    final res = await _client.postJson('/api/v1/admin/subscription-plans', {
      if (generateInvoiceOnly) 'generate_invoice_only': true,
      if (subscriptionPlanId != null)
        'subscription_plan_id': subscriptionPlanId,
      if (planTitle != null && planTitle.trim().isNotEmpty)
        'plan_title': planTitle.trim(),
      if (planAbb != null && planAbb.trim().isNotEmpty)
        'plan_abb': planAbb.trim(),
      'number_of_days': numberOfDays,
      'number_of_grace_days': numberOfGraceDays,
      if (chargePerStudent != null) 'charge_per_student': chargePerStudent,
      'pre_paid_number_of_sms': prePaidNumberOfSms,
      'tax_title': taxTitle.trim(),
      'tax_rate': taxRate,
      if (generateForSchoolId != null)
        'generate_for_school_id': generateForSchoolId,
      'student_count': studentCount,
      if (billTitle != null && billTitle.trim().isNotEmpty)
        'bill_title': billTitle.trim(),
    });
    return AdminPlanUpsertResult.fromJson(res);
  }

  @override
  Future<AdminPlanUpsertResult> updateAdminSubscriptionPlan(
    int planId, {
    String? planTitle,
    double? chargePerStudent,
    int? numberOfDays,
    double? taxRate,
    int? generateForSchoolId,
    int studentCount = 100,
    String? billTitle,
  }) async {
    final res = await _client
        .patchJson('/api/v1/admin/subscription-plans/$planId', {
          if (planTitle != null && planTitle.trim().isNotEmpty)
            'plan_title': planTitle.trim(),
          if (chargePerStudent != null) 'charge_per_student': chargePerStudent,
          if (numberOfDays != null) 'number_of_days': numberOfDays,
          if (taxRate != null) 'tax_rate': taxRate,
          if (generateForSchoolId != null)
            'generate_for_school_id': generateForSchoolId,
          if (generateForSchoolId != null) 'student_count': studentCount,
          if (billTitle != null && billTitle.trim().isNotEmpty)
            'bill_title': billTitle.trim(),
        });
    return AdminPlanUpsertResult.fromJson(res);
  }

  @override
  Future<List<AdminClientNote>> listAdminClientNotes({
    int? schoolId,
    int? guestSchoolId,
    String? followUpStatus,
  }) async {
    final res = await _client.getJson(
      '/api/v1/admin/client-notes',
      query: {
        if (schoolId != null) 'school_id': '$schoolId',
        if (guestSchoolId != null) 'guest_school_id': '$guestSchoolId',
        if (followUpStatus != null && followUpStatus.trim().isNotEmpty)
          'follow_up_status': followUpStatus.trim(),
      },
    );
    final raw = res['client_notes'] as List<dynamic>? ?? const <dynamic>[];
    return <AdminClientNote>[
      for (final item in raw)
        if (item is Map<String, dynamic>) AdminClientNote.fromJson(item),
    ];
  }

  @override
  Future<AdminClientNote> createAdminClientNote({
    int? schoolId,
    int? guestSchoolId,
    required String title,
    String description = '',
    bool isReminder = false,
    String? reminderDate,
    String followUpStatus = 'open',
  }) async {
    final res = await _client.postJson('/api/v1/admin/client-notes', {
      if (schoolId != null) 'school_id': schoolId,
      if (guestSchoolId != null) 'guest_school_id': guestSchoolId,
      'title': title.trim(),
      'description': description.trim(),
      'is_reminder': isReminder,
      if (reminderDate != null && reminderDate.trim().isNotEmpty)
        'reminder_date': reminderDate.trim(),
      'follow_up_status': followUpStatus.trim(),
    });
    return AdminClientNote.fromJson(
      res['client_note'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<AdminClientNote> updateAdminClientNote(
    int noteId, {
    String? title,
    String? description,
    bool? isReminder,
    String? reminderDate,
    String? followUpStatus,
  }) async {
    final res = await _client.patchJson('/api/v1/admin/client-notes/$noteId', {
      if (title != null) 'title': title.trim(),
      if (description != null) 'description': description.trim(),
      if (isReminder != null) 'is_reminder': isReminder,
      if (reminderDate != null) 'reminder_date': reminderDate.trim(),
      if (followUpStatus != null) 'follow_up_status': followUpStatus.trim(),
    });
    return AdminClientNote.fromJson(
      res['client_note'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<void> deleteAdminClientNote(int noteId) async {
    await _client.deleteJson('/api/v1/admin/client-notes/$noteId');
  }

  // ---------------------------------------------------------------------------
  // BYO Bharatiya Payment Gateways, Signed /p/{token} Links & T+1 Settlements
  // ---------------------------------------------------------------------------

  @override
  Future<List<PaymentGatewayProviderSpec>> listPaymentGatewayProviders() async {
    final res = await _client.getJson('/api/v1/fees/gateway/providers');
    final raw = res['providers'] as List<dynamic>? ?? const <dynamic>[];
    return <PaymentGatewayProviderSpec>[
      for (final item in raw)
        if (item is Map<String, dynamic>)
          PaymentGatewayProviderSpec.fromJson(item),
    ];
  }

  @override
  Future<SchoolPaymentGatewayConfig> getPaymentGatewayConfig() async {
    final res = await _client.getJson('/api/v1/fees/gateway/config');
    return SchoolPaymentGatewayConfig.fromJson(res);
  }

  @override
  Future<SchoolPaymentGatewayConfig> updatePaymentGatewayConfig({
    required String provider,
    required String environment,
    required bool isActive,
    Map<String, String> credentials = const <String, String>{},
  }) async {
    final res = await _client.putJson('/api/v1/fees/gateway/config', {
      'provider': provider.trim(),
      'environment': environment.trim(),
      'is_active': isActive,
      'credentials': credentials,
    });
    return SchoolPaymentGatewayConfig.fromJson(res);
  }

  @override
  Future<PaymentGatewayTestResult> testPaymentGatewayConfig() async {
    final res = await _client.postJson(
      '/api/v1/fees/gateway/test',
      const <String, dynamic>{},
    );
    return PaymentGatewayTestResult.fromJson(res);
  }

  @override
  Future<GatewayCheckoutSession> createFeeGatewayCheckout(
    int feeStudentId, {
    String? purpose,
  }) async {
    final res = await _client.postJson(
      '/api/v1/fees/students/$feeStudentId/gateway-checkout',
      <String, dynamic>{if (purpose != null) 'purpose': purpose},
    );
    return GatewayCheckoutSession.fromJson(res);
  }

  @override
  Future<GatewayOrderStatus> syncGatewayOrderStatus(
    String orderRef, {
    bool forceSync = false,
  }) async {
    final res =
        forceSync
            ? await _client.postJson(
              '/api/v1/fees/gateway/orders/$orderRef/sync',
              const <String, dynamic>{},
            )
            : await _client.getJson('/api/v1/fees/gateway/orders/$orderRef');
    return GatewayOrderStatus.fromJson(res);
  }

  @override
  Future<List<GatewayOrderStatus>> listGatewayOrders({String? status}) async {
    final res = await _client.getJson(
      '/api/v1/fees/gateway/orders',
      query: <String, String>{
        if (status != null && status.trim().isNotEmpty) 'status': status.trim(),
      },
    );
    final raw = res['orders'] as List<dynamic>? ?? const <dynamic>[];
    return <GatewayOrderStatus>[
      for (final item in raw)
        if (item is Map<String, dynamic>) GatewayOrderStatus.fromJson(item),
    ];
  }

  @override
  Future<PublicFeePaymentLink> createPublicFeePaymentLink(
    int feeStudentId,
  ) async {
    final res = await _client.postJson(
      '/api/v1/fees/students/$feeStudentId/payment-link',
      const <String, dynamic>{},
    );
    return PublicFeePaymentLink.fromJson(res);
  }

  @override
  Future<Map<String, dynamic>> reconcileGatewaySettlements({
    required String settlementUtr,
    required List<Map<String, dynamic>> items,
  }) async {
    return _client.postJson('/api/v1/fees/gateway/settlements/reconcile', {
      'settlement_utr': settlementUtr.trim(),
      'items': items,
    });
  }

  @override
  Future<String> exportSettlementsTallyCsv({String? settlementUtr}) async {
    final resp = await _client.getBytes(
      '/api/v1/fees/gateway/settlements/export-tally',
      query: <String, String>{
        if (settlementUtr != null && settlementUtr.trim().isNotEmpty)
          'settlement_utr': settlementUtr.trim(),
      },
    );
    return utf8.decode(resp.bytes, allowMalformed: true);
  }
}
