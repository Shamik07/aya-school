import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';

int _asInt(Object? raw, [int fallback = 0]) {
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim()) ?? fallback;
  return fallback;
}

int? _asNullableInt(Object? raw) {
  if (raw == null) return null;
  final v = _asInt(raw, -1);
  return v > 0 ? v : null;
}

double _asDouble(Object? raw, [double fallback = 0.0]) {
  if (raw is double) return raw;
  if (raw is num) return raw.toDouble();
  if (raw is String) return double.tryParse(raw.trim()) ?? fallback;
  return fallback;
}

bool _asBool(Object? raw, [bool fallback = false]) {
  if (raw is bool) return raw;
  if (raw is num) return raw != 0;
  if (raw is String) {
    final lower = raw.trim().toLowerCase();
    if (lower == 'true' || lower == '1') return true;
    if (lower == 'false' || lower == '0') return false;
  }
  return fallback;
}

String? _asNullableString(Object? raw) {
  if (raw is String) {
    final trimmed = raw.trim();
    return trimmed.isEmpty ? null : trimmed;
  }
  return null;
}

// =============================================================================
// S3.1 — School UPI/GST Settings, 6-Tab Fees CRUD, UPI Intent & UTR Reconcile
// =============================================================================

@immutable
final class SchoolFinanceSettings {
  const SchoolFinanceSettings({
    required this.receiverUpiId,
    required this.merchantName,
    this.gstin,
    this.defaultTaxRate = 0.0,
    this.defaultTaxTitle = 'Education Exempt',
    this.lateFeeGraceDays = 7,
    this.lateFeeFlatAmount = 250.0,
    this.lateFeeRules = const <String, dynamic>{},
    this.directUpiCollectedInr = 0.0,
    this.mdrSavedInr = 0.0,
  });

  final String receiverUpiId;
  final String merchantName;
  final String? gstin;
  final double defaultTaxRate;
  final String defaultTaxTitle;
  final int lateFeeGraceDays;
  final double lateFeeFlatAmount;
  final Map<String, dynamic> lateFeeRules;
  final double directUpiCollectedInr;
  final double mdrSavedInr;

  factory SchoolFinanceSettings.fromJson(Map<String, dynamic> json) {
    final inner =
        json['settings'] is Map<String, dynamic>
            ? json['settings'] as Map<String, dynamic>
            : json;
    final rawRules = inner['late_fee_rules'];
    return SchoolFinanceSettings(
      receiverUpiId:
          (inner['receiver_upi_id'] as String?)?.trim() ?? 'ayacampus@sbi',
      merchantName:
          (inner['merchant_name'] as String?)?.trim() ?? 'Aya Demo Academy',
      gstin: _asNullableString(inner['gstin']),
      defaultTaxRate: _asDouble(inner['default_tax_rate']),
      defaultTaxTitle:
          (inner['default_tax_title'] as String?)?.trim() ?? 'Education Exempt',
      lateFeeGraceDays: _asInt(inner['late_fee_grace_days'], 7),
      lateFeeFlatAmount: _asDouble(inner['late_fee_flat_amount'], 250.0),
      lateFeeRules:
          rawRules is Map<String, dynamic>
              ? rawRules
              : const <String, dynamic>{},
      directUpiCollectedInr: _asDouble(inner['direct_upi_collected_inr']),
      mdrSavedInr: _asDouble(inner['mdr_saved_inr']),
    );
  }

  SchoolFinanceSettings copyWith({
    String? receiverUpiId,
    String? merchantName,
    String? gstin,
    bool clearGstin = false,
    double? defaultTaxRate,
    String? defaultTaxTitle,
    int? lateFeeGraceDays,
    double? lateFeeFlatAmount,
    Map<String, dynamic>? lateFeeRules,
  }) {
    return SchoolFinanceSettings(
      receiverUpiId: receiverUpiId ?? this.receiverUpiId,
      merchantName: merchantName ?? this.merchantName,
      gstin: clearGstin ? null : (gstin ?? this.gstin),
      defaultTaxRate: defaultTaxRate ?? this.defaultTaxRate,
      defaultTaxTitle: defaultTaxTitle ?? this.defaultTaxTitle,
      lateFeeGraceDays: lateFeeGraceDays ?? this.lateFeeGraceDays,
      lateFeeFlatAmount: lateFeeFlatAmount ?? this.lateFeeFlatAmount,
      lateFeeRules: lateFeeRules ?? this.lateFeeRules,
    );
  }
}

@immutable
final class SchoolFeePlan {
  const SchoolFeePlan({
    required this.feePlanId,
    required this.schoolId,
    this.courseYearId,
    this.courseYearTitle,
    this.schoolClassId,
    this.className,
    required this.planTitle,
    this.planDescription = '',
    this.isPublic = true,
    this.hasInstallments = false,
    this.numberOfInstallments = 1,
    this.numberOfDaysBetweenInstallments = 0,
    required this.totalPreTaxCost,
    this.taxRate = 0.0,
    this.taxTitle = 'Education Exempt',
    this.taxCost = 0.0,
    required this.totalPostTax,
    this.lateFeeAmount = 0.0,
  });

  final int feePlanId;
  final int schoolId;
  final int? courseYearId;
  final String? courseYearTitle;
  final int? schoolClassId;
  final String? className;
  final String planTitle;
  final String planDescription;
  final bool isPublic;
  final bool hasInstallments;
  final int numberOfInstallments;
  final int numberOfDaysBetweenInstallments;
  final double totalPreTaxCost;
  final double taxRate;
  final String taxTitle;
  final double taxCost;
  final double totalPostTax;
  final double lateFeeAmount;

  factory SchoolFeePlan.fromJson(Map<String, dynamic> json) {
    final pre = _asDouble(json['total_pre_tax_cost']);
    final rate = _asDouble(json['tax_rate']);
    final tax = _asDouble(json['tax_cost'], pre * (rate / 100.0));
    final post = _asDouble(json['total_post_tax'], pre + tax);
    return SchoolFeePlan(
      feePlanId: _asInt(
        json['fee_plan_id'] ?? json['prime_school_fee_plan_id'],
      ),
      schoolId: _asInt(json['school_id'], 1),
      courseYearId: _asNullableInt(json['course_year_id']),
      courseYearTitle: _asNullableString(json['course_year_title']),
      schoolClassId: _asNullableInt(json['school_class_id']),
      className: _asNullableString(json['class_name']),
      planTitle: (json['plan_title'] as String?)?.trim() ?? '',
      planDescription: (json['plan_description'] as String?)?.trim() ?? '',
      isPublic: _asBool(json['is_public'], true),
      hasInstallments: _asBool(json['has_installments']),
      numberOfInstallments: _asInt(json['number_of_installments'], 1),
      numberOfDaysBetweenInstallments: _asInt(
        json['number_of_days_between_installments'],
      ),
      totalPreTaxCost: pre,
      taxRate: rate,
      taxTitle:
          (json['tax_title'] as String?)?.trim() ??
          (rate > 0 ? 'GST' : 'Education Exempt'),
      taxCost: tax,
      totalPostTax: post,
      lateFeeAmount: _asDouble(json['late_fee_amount']),
    );
  }
}

@immutable
final class Stage3FeeLineItem {
  const Stage3FeeLineItem({required this.title, required this.amount});

  final String title;
  final double amount;

  factory Stage3FeeLineItem.fromJson(Map<String, dynamic> json) {
    return Stage3FeeLineItem(
      title:
          (json['title'] as String?)?.trim() ??
          (json['label'] as String?)?.trim() ??
          'Fee Component',
      amount: _asDouble(json['amount']),
    );
  }

  Map<String, dynamic> toJson() => <String, dynamic>{
    'title': title,
    'amount': amount,
  };
}

@immutable
final class Stage3FeeStructure {
  const Stage3FeeStructure({
    required this.feeId,
    required this.schoolId,
    this.feePlanId,
    this.courseYearId,
    this.schoolClassId,
    this.schoolDivId,
    this.feeType = 'school',
    required this.title,
    this.description = '',
    this.lineItems = const <Stage3FeeLineItem>[],
    this.hasLateFee = false,
    this.lateFee = 0.0,
    required this.totalPreTax,
    this.taxRate = 0.0,
    this.taxTitle = 'Education Exempt',
    this.taxAmount = 0.0,
    required this.totalPostTax,
    this.isLive = true,
    this.isOverDue = false,
    this.isCompulsory = true,
    this.dateExpiry,
  });

  final int feeId;
  final int schoolId;
  final int? feePlanId;
  final int? courseYearId;
  final int? schoolClassId;
  final int? schoolDivId;
  final String feeType;
  final String title;
  final String description;
  final List<Stage3FeeLineItem> lineItems;
  final bool hasLateFee;
  final double lateFee;
  final double totalPreTax;
  final double taxRate;
  final String taxTitle;
  final double taxAmount;
  final double totalPostTax;
  final bool isLive;
  final bool isOverDue;
  final bool isCompulsory;
  final String? dateExpiry;

  factory Stage3FeeStructure.fromJson(Map<String, dynamic> json) {
    final rawItems = json['line_items'] as List<dynamic>? ?? const <dynamic>[];
    final pre = _asDouble(json['total_pre_tax']);
    final rate = _asDouble(json['tax_rate']);
    final taxAmt = _asDouble(json['tax_amount'], pre * (rate / 100.0));
    final post = _asDouble(json['total_post_tax'], pre + taxAmt);
    return Stage3FeeStructure(
      feeId: _asInt(json['fee_id']),
      schoolId: _asInt(json['school_id'], 1),
      feePlanId: _asNullableInt(json['fee_plan_id']),
      courseYearId: _asNullableInt(json['course_year_id']),
      schoolClassId: _asNullableInt(json['school_class_id']),
      schoolDivId: _asNullableInt(json['school_div_id']),
      feeType: (json['fee_type'] as String?)?.trim() ?? 'school',
      title: (json['title'] as String?)?.trim() ?? '',
      description: (json['description'] as String?)?.trim() ?? '',
      lineItems: <Stage3FeeLineItem>[
        for (final item in rawItems)
          if (item is Map<String, dynamic>) Stage3FeeLineItem.fromJson(item),
      ],
      hasLateFee: _asBool(json['has_late_fee']),
      lateFee: _asDouble(json['late_fee']),
      totalPreTax: pre,
      taxRate: rate,
      taxTitle: (json['tax_title'] as String?)?.trim() ?? 'Education Exempt',
      taxAmount: taxAmt,
      totalPostTax: post,
      isLive: _asBool(json['is_live'], true),
      isOverDue: _asBool(json['is_over_due']),
      isCompulsory: _asBool(json['is_compulsory'], true),
      dateExpiry: _asNullableString(json['date_expiry']),
    );
  }
}

@immutable
final class FeeCreateResult {
  const FeeCreateResult({
    required this.fee,
    required this.assignedStudentCount,
  });

  final Stage3FeeStructure fee;
  final int assignedStudentCount;

  factory FeeCreateResult.fromJson(Map<String, dynamic> json) {
    final feeMap = json['fee'] as Map<String, dynamic>? ?? json;
    return FeeCreateResult(
      fee: Stage3FeeStructure.fromJson(feeMap),
      assignedStudentCount: _asInt(
        json['assigned_student_count'] ?? json['assigned_students_count'],
      ),
    );
  }
}

@immutable
final class Stage3StudentFeeBill {
  const Stage3StudentFeeBill({
    required this.feeStudentId,
    required this.feeId,
    required this.schoolId,
    required this.studentId,
    required this.studentName,
    this.rollNumber,
    required this.feeTitle,
    required this.baseAmount,
    this.taxRate = 0.0,
    this.taxAmount = 0.0,
    this.lateFeeApplied = false,
    this.lateFeeAmount = 0.0,
    required this.totalDue,
    required this.totalPayable,
    this.amountPaid = 0.0,
    this.isPaid = false,
    this.paymentStatus = 'pending',
    this.collectedMethod,
    this.details,
    this.utrNumber,
    this.upiTxnRef,
    this.utrSubmittedAt,
    this.reconciledAt,
    this.reconciliationNote,
    this.receiptDocumentId,
    this.receiptPreviewUrl,
    this.datePaid,
    this.dateExpiry,
  });

  final int feeStudentId;
  final int feeId;
  final int schoolId;
  final int studentId;
  final String studentName;
  final int? rollNumber;
  final String feeTitle;
  final double baseAmount;
  final double taxRate;
  final double taxAmount;
  final bool lateFeeApplied;
  final double lateFeeAmount;
  final double totalDue;
  final double totalPayable;
  final double amountPaid;
  final bool isPaid;
  final String paymentStatus;
  final String? collectedMethod;
  final String? details;
  final String? utrNumber;
  final String? upiTxnRef;
  final String? utrSubmittedAt;
  final String? reconciledAt;
  final String? reconciliationNote;
  final int? receiptDocumentId;
  final String? receiptPreviewUrl;
  final String? datePaid;
  final String? dateExpiry;

  AppUpiPaymentStatus get upiStatus {
    if (isPaid || paymentStatus == 'paid') return AppUpiPaymentStatus.paid;
    return switch (paymentStatus.trim().toLowerCase()) {
      'pending_verification' => AppUpiPaymentStatus.pendingVerification,
      'rejected' => AppUpiPaymentStatus.rejected,
      _ => AppUpiPaymentStatus.unpaid,
    };
  }

  List<AppFeeLineItem> get checkoutLineItems => <AppFeeLineItem>[
    AppFeeLineItem(
      label: 'Base Tuition / Fee',
      amountLabel: 'INR ${baseAmount.toStringAsFixed(2)}',
    ),
    if (taxAmount > 0 || taxRate > 0)
      AppFeeLineItem(
        label: 'GST (${taxRate.toStringAsFixed(0)}%)',
        amountLabel: 'INR ${taxAmount.toStringAsFixed(2)}',
        isTax: true,
      ),
    if (lateFeeApplied && lateFeeAmount > 0)
      AppFeeLineItem(
        label: 'Late Fee Penalty',
        amountLabel: 'INR ${lateFeeAmount.toStringAsFixed(2)}',
        isPenalty: true,
      ),
  ];

  factory Stage3StudentFeeBill.fromJson(Map<String, dynamic> json) {
    final base = _asDouble(json['base_amount'] ?? json['total_due']);
    final taxAmt = _asDouble(json['tax_amount']);
    final lateAmt = _asDouble(json['late_fee_amount']);
    final due = _asDouble(json['total_due'], base + taxAmt);
    final payable = _asDouble(json['total_payable'], base + taxAmt + lateAmt);
    final paid = _asBool(json['is_paid']);
    return Stage3StudentFeeBill(
      feeStudentId: _asInt(json['fee_student_id']),
      feeId: _asInt(json['fee_id']),
      schoolId: _asInt(json['school_id'], 1),
      studentId: _asInt(json['student_id']),
      studentName: (json['student_name'] as String?)?.trim() ?? 'Student',
      rollNumber: _asNullableInt(json['roll_number']),
      feeTitle: (json['fee_title'] as String?)?.trim() ?? 'Student Fee',
      baseAmount: base,
      taxRate: _asDouble(json['tax_rate']),
      taxAmount: taxAmt,
      lateFeeApplied: _asBool(json['late_fee_applied']),
      lateFeeAmount: lateAmt,
      totalDue: due,
      totalPayable: payable,
      amountPaid: _asDouble(json['amount_paid']),
      isPaid: paid,
      paymentStatus:
          (json['payment_status'] as String?)?.trim() ??
          (paid ? 'paid' : 'pending'),
      collectedMethod: _asNullableString(json['collected_method']),
      details: _asNullableString(json['details']),
      utrNumber: _asNullableString(json['utr_number']),
      upiTxnRef: _asNullableString(json['upi_txn_ref']),
      utrSubmittedAt: _asNullableString(json['utr_submitted_at']),
      reconciledAt: _asNullableString(json['reconciled_at']),
      reconciliationNote: _asNullableString(json['reconciliation_note']),
      receiptDocumentId: _asNullableInt(json['receipt_document_id']),
      receiptPreviewUrl: _asNullableString(json['receipt_preview_url']),
      datePaid: _asNullableString(json['date_paid']),
      dateExpiry: _asNullableString(json['date_expiry']),
    );
  }

  Stage3StudentFeeBill copyWith({
    double? amountPaid,
    bool? isPaid,
    String? paymentStatus,
    String? collectedMethod,
    String? details,
    String? utrNumber,
    bool clearUtrNumber = false,
    String? upiTxnRef,
    String? utrSubmittedAt,
    String? reconciledAt,
    String? reconciliationNote,
    int? receiptDocumentId,
    String? receiptPreviewUrl,
    String? datePaid,
  }) {
    return Stage3StudentFeeBill(
      feeStudentId: feeStudentId,
      feeId: feeId,
      schoolId: schoolId,
      studentId: studentId,
      studentName: studentName,
      rollNumber: rollNumber,
      feeTitle: feeTitle,
      baseAmount: baseAmount,
      taxRate: taxRate,
      taxAmount: taxAmount,
      lateFeeApplied: lateFeeApplied,
      lateFeeAmount: lateFeeAmount,
      totalDue: totalDue,
      totalPayable: totalPayable,
      amountPaid: amountPaid ?? this.amountPaid,
      isPaid: isPaid ?? this.isPaid,
      paymentStatus: paymentStatus ?? this.paymentStatus,
      collectedMethod: collectedMethod ?? this.collectedMethod,
      details: details ?? this.details,
      utrNumber: clearUtrNumber ? null : (utrNumber ?? this.utrNumber),
      upiTxnRef: upiTxnRef ?? this.upiTxnRef,
      utrSubmittedAt: utrSubmittedAt ?? this.utrSubmittedAt,
      reconciledAt: reconciledAt ?? this.reconciledAt,
      reconciliationNote: reconciliationNote ?? this.reconciliationNote,
      receiptDocumentId: receiptDocumentId ?? this.receiptDocumentId,
      receiptPreviewUrl: receiptPreviewUrl ?? this.receiptPreviewUrl,
      datePaid: datePaid ?? this.datePaid,
      dateExpiry: dateExpiry,
    );
  }
}

@immutable
final class FeeUpiIntent {
  const FeeUpiIntent({
    required this.feeStudentId,
    required this.feeId,
    required this.studentId,
    required this.studentName,
    required this.feeTitle,
    required this.receiverUpiId,
    required this.merchantName,
    this.gstin,
    this.currency = 'INR',
    required this.baseAmount,
    this.taxRate = 0.0,
    this.taxAmount = 0.0,
    this.lateFeeApplied = false,
    this.lateFeeAmount = 0.0,
    required this.totalPayable,
    required this.txnRef,
    required this.transactionNote,
    required this.upiUri,
  });

  final int feeStudentId;
  final int feeId;
  final int studentId;
  final String studentName;
  final String feeTitle;
  final String receiverUpiId;
  final String merchantName;
  final String? gstin;
  final String currency;
  final double baseAmount;
  final double taxRate;
  final double taxAmount;
  final bool lateFeeApplied;
  final double lateFeeAmount;
  final double totalPayable;
  final String txnRef;
  final String transactionNote;
  final String upiUri;

  List<AppFeeLineItem> get checkoutLineItems => <AppFeeLineItem>[
    AppFeeLineItem(
      label: 'Base Tuition / Fee',
      amountLabel: 'INR ${baseAmount.toStringAsFixed(2)}',
    ),
    if (taxAmount > 0 || taxRate > 0)
      AppFeeLineItem(
        label: 'GST (${taxRate.toStringAsFixed(0)}%)',
        amountLabel: 'INR ${taxAmount.toStringAsFixed(2)}',
        isTax: true,
      ),
    if (lateFeeApplied && lateFeeAmount > 0)
      AppFeeLineItem(
        label: 'Late Fee Penalty',
        amountLabel: 'INR ${lateFeeAmount.toStringAsFixed(2)}',
        isPenalty: true,
      ),
  ];

  factory FeeUpiIntent.fromJson(Map<String, dynamic> json) {
    return FeeUpiIntent(
      feeStudentId: _asInt(json['fee_student_id']),
      feeId: _asInt(json['fee_id']),
      studentId: _asInt(json['student_id']),
      studentName: (json['student_name'] as String?)?.trim() ?? 'Student',
      feeTitle: (json['fee_title'] as String?)?.trim() ?? 'Student Fee',
      receiverUpiId:
          (json['receiver_upi_id'] as String?)?.trim() ?? 'ayacampus@sbi',
      merchantName:
          (json['merchant_name'] as String?)?.trim() ?? 'Aya Demo Academy',
      gstin: _asNullableString(json['gstin']),
      currency: (json['currency'] as String?)?.trim() ?? 'INR',
      baseAmount: _asDouble(json['base_amount']),
      taxRate: _asDouble(json['tax_rate']),
      taxAmount: _asDouble(json['tax_amount']),
      lateFeeApplied: _asBool(json['late_fee_applied']),
      lateFeeAmount: _asDouble(json['late_fee_amount']),
      totalPayable: _asDouble(json['total_payable']),
      txnRef: (json['txn_ref'] as String?)?.trim() ?? '',
      transactionNote: (json['transaction_note'] as String?)?.trim() ?? '',
      upiUri: (json['upi_uri'] as String?)?.trim() ?? '',
    );
  }
}

@immutable
final class FeeUtrSubmitResult {
  const FeeUtrSubmitResult({
    required this.idempotentReplay,
    required this.feeStudent,
  });

  final bool idempotentReplay;
  final Stage3StudentFeeBill feeStudent;

  factory FeeUtrSubmitResult.fromJson(Map<String, dynamic> json) {
    return FeeUtrSubmitResult(
      idempotentReplay: _asBool(json['idempotent_replay']),
      feeStudent: Stage3StudentFeeBill.fromJson(
        json['fee_student'] as Map<String, dynamic>? ?? json,
      ),
    );
  }
}

@immutable
final class FeeSettlementResult {
  const FeeSettlementResult({
    this.decision,
    required this.idempotentReplay,
    this.receiptDocumentId,
    this.cashFlowId,
    required this.feeStudent,
  });

  final String? decision;
  final bool idempotentReplay;
  final int? receiptDocumentId;
  final int? cashFlowId;
  final Stage3StudentFeeBill feeStudent;

  factory FeeSettlementResult.fromJson(Map<String, dynamic> json) {
    return FeeSettlementResult(
      decision: _asNullableString(json['decision']),
      idempotentReplay: _asBool(json['idempotent_replay']),
      receiptDocumentId: _asNullableInt(json['receipt_document_id']),
      cashFlowId: _asNullableInt(json['cash_flow_id']),
      feeStudent: Stage3StudentFeeBill.fromJson(
        json['fee_student'] as Map<String, dynamic>? ?? json,
      ),
    );
  }
}

// =============================================================================
// S3.2 — Monthly CashFlow CRUD & 4-Tab Staff Payroll
// =============================================================================

@immutable
final class Stage3CashFlowSummary {
  const Stage3CashFlowSummary({
    required this.totalIncome,
    required this.totalExpense,
    required this.net,
  });

  final double totalIncome;
  final double totalExpense;
  final double net;

  factory Stage3CashFlowSummary.fromJson(Map<String, dynamic> json) {
    final inc = _asDouble(json['total_income']);
    final exp = _asDouble(json['total_expense']);
    return Stage3CashFlowSummary(
      totalIncome: inc,
      totalExpense: exp,
      net: _asDouble(json['net'], inc - exp),
    );
  }
}

@immutable
final class Stage3CashFlowMonthBucket {
  const Stage3CashFlowMonthBucket({
    required this.cashFlowMonthlyId,
    required this.month,
    required this.income,
    required this.expense,
    required this.net,
  });

  final int cashFlowMonthlyId;
  final String month;
  final double income;
  final double expense;
  final double net;

  factory Stage3CashFlowMonthBucket.fromJson(Map<String, dynamic> json) {
    final inc = _asDouble(json['income']);
    final exp = _asDouble(json['expense']);
    return Stage3CashFlowMonthBucket(
      cashFlowMonthlyId: _asInt(json['cash_flow_monthly_id']),
      month: (json['month'] as String?)?.trim() ?? '',
      income: inc,
      expense: exp,
      net: _asDouble(json['net'], inc - exp),
    );
  }
}

@immutable
final class Stage3CashFlowEntry {
  const Stage3CashFlowEntry({
    required this.cashFlowId,
    this.cashFlowMonthlyId = 1,
    required this.month,
    required this.isIncome,
    required this.title,
    this.type = 'vendor_invoice',
    this.vendorName,
    required this.amount,
    this.documentId,
    this.voucherPreviewUrl,
    this.notes,
    this.createdAt,
  });

  final int cashFlowId;
  final int cashFlowMonthlyId;
  final String month;
  final bool isIncome;
  final String title;
  final String type;
  final String? vendorName;
  final double amount;
  final int? documentId;
  final String? voucherPreviewUrl;
  final String? notes;
  final String? createdAt;

  factory Stage3CashFlowEntry.fromJson(Map<String, dynamic> json) {
    return Stage3CashFlowEntry(
      cashFlowId: _asInt(json['cash_flow_id']),
      cashFlowMonthlyId: _asInt(json['cash_flow_monthly_id'], 1),
      month: (json['month'] as String?)?.trim() ?? '',
      isIncome: _asBool(json['is_income']),
      title: (json['title'] as String?)?.trim() ?? '',
      type: (json['type'] as String?)?.trim() ?? 'general',
      vendorName: _asNullableString(json['vendor_name']),
      amount: _asDouble(json['amount']),
      documentId: _asNullableInt(json['document_id']),
      voucherPreviewUrl: _asNullableString(json['voucher_preview_url']),
      notes: _asNullableString(json['notes']),
      createdAt: _asNullableString(json['created_at']),
    );
  }
}

@immutable
final class Stage3CashFlowBundle {
  const Stage3CashFlowBundle({
    required this.schoolId,
    required this.summary,
    required this.months,
    required this.entries,
  });

  final int schoolId;
  final Stage3CashFlowSummary summary;
  final List<Stage3CashFlowMonthBucket> months;
  final List<Stage3CashFlowEntry> entries;

  factory Stage3CashFlowBundle.fromJson(Map<String, dynamic> json) {
    final rawSummary =
        json['summary'] as Map<String, dynamic>? ?? const <String, dynamic>{};
    final rawMonths = json['months'] as List<dynamic>? ?? const <dynamic>[];
    final rawEntries = json['entries'] as List<dynamic>? ?? const <dynamic>[];
    return Stage3CashFlowBundle(
      schoolId: _asInt(json['school_id'], 1),
      summary: Stage3CashFlowSummary.fromJson(rawSummary),
      months: <Stage3CashFlowMonthBucket>[
        for (final m in rawMonths)
          if (m is Map<String, dynamic>) Stage3CashFlowMonthBucket.fromJson(m),
      ],
      entries: <Stage3CashFlowEntry>[
        for (final e in rawEntries)
          if (e is Map<String, dynamic>) Stage3CashFlowEntry.fromJson(e),
      ],
    );
  }
}

@immutable
final class PayrollComponent {
  const PayrollComponent({
    required this.code,
    required this.label,
    required this.amount,
  });

  final String code;
  final String label;
  final double amount;

  factory PayrollComponent.fromJson(Map<String, dynamic> json) {
    final lbl =
        (json['label'] as String?)?.trim() ??
        (json['title'] as String?)?.trim() ??
        'Component';
    return PayrollComponent(
      code:
          (json['code'] as String?)?.trim() ??
          lbl.toUpperCase().replaceAll(' ', '_'),
      label: lbl,
      amount: _asDouble(json['amount']),
    );
  }

  Map<String, dynamic> toJson() => <String, dynamic>{
    'code': code,
    'label': label,
    'amount': amount,
  };
}

@immutable
final class SalaryPackageRecord {
  const SalaryPackageRecord({
    required this.packageId,
    required this.schoolId,
    this.employeeId,
    this.employeeRegId,
    this.employeeName,
    required this.title,
    this.roleBand = 'teacher',
    required this.baseSalary,
    this.earnings = const <PayrollComponent>[],
    this.deductions = const <PayrollComponent>[],
    required this.grossEarnings,
    required this.totalDeductions,
    required this.netSalary,
    this.isActive = true,
  });

  final int packageId;
  final int schoolId;
  final int? employeeId;
  final String? employeeRegId;
  final String? employeeName;
  final String title;
  final String roleBand;
  final double baseSalary;
  final List<PayrollComponent> earnings;
  final List<PayrollComponent> deductions;
  final double grossEarnings;
  final double totalDeductions;
  final double netSalary;
  final bool isActive;

  factory SalaryPackageRecord.fromJson(Map<String, dynamic> json) {
    final rawEarn = json['earnings'] as List<dynamic>? ?? const <dynamic>[];
    final rawDed = json['deductions'] as List<dynamic>? ?? const <dynamic>[];
    final earn = <PayrollComponent>[
      for (final c in rawEarn)
        if (c is Map<String, dynamic>) PayrollComponent.fromJson(c),
    ];
    final ded = <PayrollComponent>[
      for (final c in rawDed)
        if (c is Map<String, dynamic>) PayrollComponent.fromJson(c),
    ];
    final base = _asDouble(json['base_salary']);
    final earnSum = earn.fold<double>(0.0, (acc, e) => acc + e.amount);
    final dedSum = ded.fold<double>(0.0, (acc, d) => acc + d.amount);
    final gross = _asDouble(json['gross_earnings'], base + earnSum);
    final totalDed = _asDouble(json['total_deductions'], dedSum);
    return SalaryPackageRecord(
      packageId: _asInt(json['package_id']),
      schoolId: _asInt(json['school_id'], 1),
      employeeId: _asNullableInt(json['employee_id']),
      employeeRegId: _asNullableString(json['employee_reg_id']),
      employeeName: _asNullableString(json['employee_name']),
      title: (json['title'] as String?)?.trim() ?? '',
      roleBand: (json['role_band'] as String?)?.trim() ?? 'teacher',
      baseSalary: base,
      earnings: earn,
      deductions: ded,
      grossEarnings: gross,
      totalDeductions: totalDed,
      netSalary: _asDouble(
        json['net_salary'],
        (gross - totalDed).clamp(0, double.infinity),
      ),
      isActive: _asBool(json['is_active'], true),
    );
  }
}

@immutable
final class PayrollRunRecord {
  const PayrollRunRecord({
    required this.salaryMonthId,
    required this.schoolId,
    required this.month,
    required this.employeeCount,
    required this.totalGross,
    required this.totalDeductions,
    required this.totalNet,
    required this.paidCount,
    required this.pendingCount,
    this.isReleased = false,
    this.createdAt,
  });

  final int salaryMonthId;
  final int schoolId;
  final String month;
  final int employeeCount;
  final double totalGross;
  final double totalDeductions;
  final double totalNet;
  final int paidCount;
  final int pendingCount;
  final bool isReleased;
  final String? createdAt;

  factory PayrollRunRecord.fromJson(Map<String, dynamic> json) {
    return PayrollRunRecord(
      salaryMonthId: _asInt(json['salary_month_id']),
      schoolId: _asInt(json['school_id'], 1),
      month: (json['month'] as String?)?.trim() ?? '',
      employeeCount: _asInt(json['employee_count']),
      totalGross: _asDouble(json['total_gross']),
      totalDeductions: _asDouble(json['total_deductions']),
      totalNet: _asDouble(json['total_net']),
      paidCount: _asInt(json['paid_count']),
      pendingCount: _asInt(json['pending_count']),
      isReleased: _asBool(json['is_released']),
      createdAt: _asNullableString(json['created_at']),
    );
  }
}

@immutable
final class PayrollRunCreateResult {
  const PayrollRunCreateResult({
    this.run,
    required this.generatedCount,
    required this.existingCount,
  });

  final PayrollRunRecord? run;
  final int generatedCount;
  final int existingCount;

  factory PayrollRunCreateResult.fromJson(Map<String, dynamic> json) {
    final rawRun = json['run'];
    return PayrollRunCreateResult(
      run:
          rawRun is Map<String, dynamic>
              ? PayrollRunRecord.fromJson(rawRun)
              : null,
      generatedCount: _asInt(json['generated_count']),
      existingCount: _asInt(json['existing_count']),
    );
  }
}

@immutable
final class EmployeeSalaryRecord {
  const EmployeeSalaryRecord({
    required this.employeeSalaryId,
    required this.salaryMonthId,
    required this.month,
    required this.employeeId,
    required this.employeePrimeId,
    required this.employeeRegId,
    required this.employeeName,
    this.subRole,
    this.packageId,
    required this.baseSalary,
    required this.earnings,
    this.earningsBreakdown = const <PayrollComponent>[],
    required this.deductions,
    this.deductionsBreakdown = const <PayrollComponent>[],
    required this.totalSalary,
    this.salaryReleased = false,
    this.paymentStatus = 'pending',
    this.paymentMode,
    this.utrOrRef,
    this.paidAt,
    this.receiptDocumentId,
    this.payslipPreviewUrl,
  });

  final int employeeSalaryId;
  final int salaryMonthId;
  final String month;
  final int employeeId;
  final int employeePrimeId;
  final String employeeRegId;
  final String employeeName;
  final String? subRole;
  final int? packageId;
  final double baseSalary;
  final double earnings;
  final List<PayrollComponent> earningsBreakdown;
  final double deductions;
  final List<PayrollComponent> deductionsBreakdown;
  final double totalSalary;
  final bool salaryReleased;
  final String paymentStatus;
  final String? paymentMode;
  final String? utrOrRef;
  final String? paidAt;
  final int? receiptDocumentId;
  final String? payslipPreviewUrl;

  bool get isPaid => salaryReleased || paymentStatus == 'paid';

  factory EmployeeSalaryRecord.fromJson(Map<String, dynamic> json) {
    final rawEarn =
        json['earnings_breakdown'] as List<dynamic>? ?? const <dynamic>[];
    final rawDed =
        json['deductions_breakdown'] as List<dynamic>? ?? const <dynamic>[];
    final released = _asBool(json['salary_released']);
    return EmployeeSalaryRecord(
      employeeSalaryId: _asInt(json['employee_salary_id'] ?? json['salary_id']),
      salaryMonthId: _asInt(json['salary_month_id']),
      month: (json['month'] as String?)?.trim() ?? '',
      employeeId: _asInt(json['employee_id']),
      employeePrimeId: _asInt(json['employee_prime_id']),
      employeeRegId: (json['employee_reg_id'] as String?)?.trim() ?? '',
      employeeName: (json['employee_name'] as String?)?.trim() ?? 'Employee',
      subRole: _asNullableString(json['sub_role']),
      packageId: _asNullableInt(json['package_id']),
      baseSalary: _asDouble(json['base_salary']),
      earnings: _asDouble(json['earnings']),
      earningsBreakdown: <PayrollComponent>[
        for (final c in rawEarn)
          if (c is Map<String, dynamic>) PayrollComponent.fromJson(c),
      ],
      deductions: _asDouble(json['deductions']),
      deductionsBreakdown: <PayrollComponent>[
        for (final c in rawDed)
          if (c is Map<String, dynamic>) PayrollComponent.fromJson(c),
      ],
      totalSalary: _asDouble(json['total_salary']),
      salaryReleased: released,
      paymentStatus:
          (json['payment_status'] as String?)?.trim() ??
          (released ? 'paid' : 'pending'),
      paymentMode: _asNullableString(json['payment_mode']),
      utrOrRef: _asNullableString(json['utr_or_ref']),
      paidAt: _asNullableString(json['paid_at']),
      receiptDocumentId: _asNullableInt(json['receipt_document_id']),
      payslipPreviewUrl: _asNullableString(json['payslip_preview_url']),
    );
  }

  EmployeeSalaryRecord copyWith({
    bool? salaryReleased,
    String? paymentStatus,
    String? paymentMode,
    String? utrOrRef,
    String? paidAt,
    int? receiptDocumentId,
    String? payslipPreviewUrl,
  }) {
    return EmployeeSalaryRecord(
      employeeSalaryId: employeeSalaryId,
      salaryMonthId: salaryMonthId,
      month: month,
      employeeId: employeeId,
      employeePrimeId: employeePrimeId,
      employeeRegId: employeeRegId,
      employeeName: employeeName,
      subRole: subRole,
      packageId: packageId,
      baseSalary: baseSalary,
      earnings: earnings,
      earningsBreakdown: earningsBreakdown,
      deductions: deductions,
      deductionsBreakdown: deductionsBreakdown,
      totalSalary: totalSalary,
      salaryReleased: salaryReleased ?? this.salaryReleased,
      paymentStatus: paymentStatus ?? this.paymentStatus,
      paymentMode: paymentMode ?? this.paymentMode,
      utrOrRef: utrOrRef ?? this.utrOrRef,
      paidAt: paidAt ?? this.paidAt,
      receiptDocumentId: receiptDocumentId ?? this.receiptDocumentId,
      payslipPreviewUrl: payslipPreviewUrl ?? this.payslipPreviewUrl,
    );
  }
}

@immutable
final class EmployeeSalaryPayResult {
  const EmployeeSalaryPayResult({
    required this.idempotentReplay,
    this.receiptDocumentId,
    this.cashFlowId,
    this.employeeSalary,
  });

  final bool idempotentReplay;
  final int? receiptDocumentId;
  final int? cashFlowId;
  final EmployeeSalaryRecord? employeeSalary;

  factory EmployeeSalaryPayResult.fromJson(Map<String, dynamic> json) {
    final rawSal = json['employee_salary'];
    return EmployeeSalaryPayResult(
      idempotentReplay: _asBool(json['idempotent_replay']),
      receiptDocumentId: _asNullableInt(json['receipt_document_id']),
      cashFlowId: _asNullableInt(json['cash_flow_id']),
      employeeSalary:
          rawSal is Map<String, dynamic>
              ? EmployeeSalaryRecord.fromJson(rawSal)
              : null,
    );
  }
}

// =============================================================================
// S3.3 — SaaS Subscriptions, Bill UPI/UTR Checkout & Main Super-Admin CRM
// =============================================================================

@immutable
final class SaasSubscriptionPlan {
  const SaasSubscriptionPlan({
    required this.subscriptionPlanId,
    required this.planTitle,
    this.planAbb = '',
    this.numberOfDays = 365,
    this.numberOfGraceDays = 14,
    required this.chargePerStudent,
    this.isSmsFree = true,
    this.prePaidNumberOfSms = 5000,
    this.taxTitle = 'GST',
    this.taxRate = 18.0,
  });

  final int subscriptionPlanId;
  final String planTitle;
  final String planAbb;
  final int numberOfDays;
  final int numberOfGraceDays;
  final double chargePerStudent;
  final bool isSmsFree;
  final int prePaidNumberOfSms;
  final String taxTitle;
  final double taxRate;

  factory SaasSubscriptionPlan.fromJson(Map<String, dynamic> json) {
    return SaasSubscriptionPlan(
      subscriptionPlanId: _asInt(
        json['subscription_plan_id'] ?? json['plan_id'],
      ),
      planTitle: (json['plan_title'] as String?)?.trim() ?? 'Aya Campus Plan',
      planAbb: (json['plan_abb'] as String?)?.trim() ?? 'AYA',
      numberOfDays: _asInt(json['number_of_days'], 365),
      numberOfGraceDays: _asInt(json['number_of_grace_days'], 14),
      chargePerStudent: _asDouble(json['charge_per_student']),
      isSmsFree: _asBool(json['is_sms_free'], true),
      prePaidNumberOfSms: _asInt(json['pre_paid_number_of_sms'], 5000),
      taxTitle: (json['tax_title'] as String?)?.trim() ?? 'GST',
      taxRate: _asDouble(json['tax_rate'], 18.0),
    );
  }
}

@immutable
final class SaasUsageCounters {
  const SaasUsageCounters({
    required this.activeStudents,
    required this.activeTeachers,
    required this.activeStaff,
    required this.dmsDocumentsCount,
    this.smsQuota = 5000,
  });

  final int activeStudents;
  final int activeTeachers;
  final int activeStaff;
  final int dmsDocumentsCount;
  final int smsQuota;

  factory SaasUsageCounters.fromJson(Map<String, dynamic> json) {
    return SaasUsageCounters(
      activeStudents: _asInt(json['active_students']),
      activeTeachers: _asInt(json['active_teachers']),
      activeStaff: _asInt(json['active_staff']),
      dmsDocumentsCount: _asInt(json['dms_documents_count']),
      smsQuota: _asInt(json['sms_quota'], 5000),
    );
  }
}

@immutable
final class SaasSubscriptionBill {
  const SaasSubscriptionBill({
    required this.subscriptionBillId,
    required this.billedSubscriptionPlanId,
    this.planTitle,
    required this.billTitle,
    required this.prePaidNumberOfStudents,
    required this.totalBillPreTax,
    required this.taxedAmount,
    required this.totalBillPostTax,
    this.numberOfPlanDaysLeft = 365,
    this.isPaid = false,
    this.paymentStatus = 'pending',
    this.utrNumber,
    this.receiptDocumentId,
    this.receiptPreviewUrl,
    this.isActive = true,
    this.isOverdue = false,
    this.dateOfCommencement,
    this.dateOfExpiry,
  });

  final int subscriptionBillId;
  final int billedSubscriptionPlanId;
  final String? planTitle;
  final String billTitle;
  final int prePaidNumberOfStudents;
  final double totalBillPreTax;
  final double taxedAmount;
  final double totalBillPostTax;
  final int numberOfPlanDaysLeft;
  final bool isPaid;
  final String paymentStatus;
  final String? utrNumber;
  final int? receiptDocumentId;
  final String? receiptPreviewUrl;
  final bool isActive;
  final bool isOverdue;
  final String? dateOfCommencement;
  final String? dateOfExpiry;

  AppUpiPaymentStatus get upiStatus =>
      (isPaid || paymentStatus == 'paid')
          ? AppUpiPaymentStatus.paid
          : AppUpiPaymentStatus.unpaid;

  List<AppFeeLineItem> get checkoutLineItems => <AppFeeLineItem>[
    AppFeeLineItem(
      label: 'Campus Seats ($prePaidNumberOfStudents students)',
      amountLabel: 'INR ${totalBillPreTax.toStringAsFixed(2)}',
    ),
    if (taxedAmount > 0)
      AppFeeLineItem(
        label: 'GST Tax',
        amountLabel: 'INR ${taxedAmount.toStringAsFixed(2)}',
        isTax: true,
      ),
  ];

  factory SaasSubscriptionBill.fromJson(Map<String, dynamic> json) {
    final paid = _asBool(json['is_paid']);
    return SaasSubscriptionBill(
      subscriptionBillId: _asInt(json['subscription_bill_id']),
      billedSubscriptionPlanId: _asInt(json['billed_subscription_plan_id'], 1),
      planTitle: _asNullableString(json['plan_title']),
      billTitle: (json['bill_title'] as String?)?.trim() ?? 'SaaS Invoice',
      prePaidNumberOfStudents: _asInt(json['pre_paid_number_of_students']),
      totalBillPreTax: _asDouble(json['total_bill_pre_tax']),
      taxedAmount: _asDouble(json['taxed_amount']),
      totalBillPostTax: _asDouble(json['total_bill_post_tax']),
      numberOfPlanDaysLeft: _asInt(json['number_of_plan_days_left']),
      isPaid: paid,
      paymentStatus:
          (json['payment_status'] as String?)?.trim() ??
          (paid ? 'paid' : 'pending'),
      utrNumber: _asNullableString(json['utr_number']),
      receiptDocumentId: _asNullableInt(json['receipt_document_id']),
      receiptPreviewUrl: _asNullableString(json['receipt_preview_url']),
      isActive: _asBool(json['is_active'], true),
      isOverdue: _asBool(json['is_overdue']),
      dateOfCommencement: _asNullableString(json['date_of_commencement']),
      dateOfExpiry: _asNullableString(json['date_of_expiry']),
    );
  }

  SaasSubscriptionBill copyWith({
    bool? isPaid,
    String? paymentStatus,
    String? utrNumber,
    int? receiptDocumentId,
    String? receiptPreviewUrl,
    bool? isOverdue,
  }) {
    return SaasSubscriptionBill(
      subscriptionBillId: subscriptionBillId,
      billedSubscriptionPlanId: billedSubscriptionPlanId,
      planTitle: planTitle,
      billTitle: billTitle,
      prePaidNumberOfStudents: prePaidNumberOfStudents,
      totalBillPreTax: totalBillPreTax,
      taxedAmount: taxedAmount,
      totalBillPostTax: totalBillPostTax,
      numberOfPlanDaysLeft: numberOfPlanDaysLeft,
      isPaid: isPaid ?? this.isPaid,
      paymentStatus: paymentStatus ?? this.paymentStatus,
      utrNumber: utrNumber ?? this.utrNumber,
      receiptDocumentId: receiptDocumentId ?? this.receiptDocumentId,
      receiptPreviewUrl: receiptPreviewUrl ?? this.receiptPreviewUrl,
      isActive: isActive,
      isOverdue: isOverdue ?? this.isOverdue,
      dateOfCommencement: dateOfCommencement,
      dateOfExpiry: dateOfExpiry,
    );
  }
}

@immutable
final class Stage3SubscriptionBundle {
  const Stage3SubscriptionBundle({
    required this.schoolId,
    required this.platformUpiId,
    required this.platformMerchantName,
    required this.platformGstin,
    required this.currentPlan,
    required this.usageCounters,
    required this.subscriptionClientId,
    required this.isActive,
    this.dateActivated,
    required this.bills,
  });

  final int schoolId;
  final String platformUpiId;
  final String platformMerchantName;
  final String platformGstin;
  final SaasSubscriptionPlan currentPlan;
  final SaasUsageCounters usageCounters;
  final int subscriptionClientId;
  final bool isActive;
  final String? dateActivated;
  final List<SaasSubscriptionBill> bills;

  factory Stage3SubscriptionBundle.fromJson(Map<String, dynamic> json) {
    final subMap =
        json['subscription'] as Map<String, dynamic>? ??
        const <String, dynamic>{};
    final planMap = json['current_plan'] as Map<String, dynamic>? ?? subMap;
    final usageMap =
        json['usage_counters'] as Map<String, dynamic>? ??
        const <String, dynamic>{};
    final rawBills = json['bills'] as List<dynamic>? ?? const <dynamic>[];
    return Stage3SubscriptionBundle(
      schoolId: _asInt(json['school_id'], 1),
      platformUpiId:
          (json['platform_upi_id'] as String?)?.trim() ?? 'ayaplatform@icici',
      platformMerchantName:
          (json['platform_merchant_name'] as String?)?.trim() ??
          'Aya Education Platform',
      platformGstin:
          (json['platform_gstin'] as String?)?.trim() ?? '27AABCA2026K1Z5',
      currentPlan: SaasSubscriptionPlan.fromJson(planMap),
      usageCounters: SaasUsageCounters.fromJson(usageMap),
      subscriptionClientId: _asInt(subMap['subscription_client_id'], 1),
      isActive: _asBool(subMap['is_active'], true),
      dateActivated: _asNullableString(subMap['date_activated']),
      bills: <SaasSubscriptionBill>[
        for (final b in rawBills)
          if (b is Map<String, dynamic>) SaasSubscriptionBill.fromJson(b),
      ],
    );
  }
}

@immutable
final class SubscriptionBillUpiIntent {
  const SubscriptionBillUpiIntent({
    required this.subscriptionBillId,
    required this.schoolId,
    required this.billTitle,
    required this.platformUpiId,
    required this.platformMerchantName,
    required this.platformGstin,
    this.currency = 'INR',
    required this.baseAmount,
    required this.taxRate,
    required this.taxAmount,
    required this.totalPayable,
    required this.txnRef,
    required this.upiUri,
  });

  final int subscriptionBillId;
  final int schoolId;
  final String billTitle;
  final String platformUpiId;
  final String platformMerchantName;
  final String platformGstin;
  final String currency;
  final double baseAmount;
  final double taxRate;
  final double taxAmount;
  final double totalPayable;
  final String txnRef;
  final String upiUri;

  List<AppFeeLineItem> get checkoutLineItems => <AppFeeLineItem>[
    AppFeeLineItem(
      label: 'Taxable SaaS Subtotal',
      amountLabel: 'INR ${baseAmount.toStringAsFixed(2)}',
    ),
    if (taxAmount > 0 || taxRate > 0)
      AppFeeLineItem(
        label: 'GST (${taxRate.toStringAsFixed(0)}%)',
        amountLabel: 'INR ${taxAmount.toStringAsFixed(2)}',
        isTax: true,
      ),
  ];

  factory SubscriptionBillUpiIntent.fromJson(Map<String, dynamic> json) {
    return SubscriptionBillUpiIntent(
      subscriptionBillId: _asInt(json['subscription_bill_id']),
      schoolId: _asInt(json['school_id'], 1),
      billTitle: (json['bill_title'] as String?)?.trim() ?? 'SaaS Invoice',
      platformUpiId:
          (json['platform_upi_id'] as String?)?.trim() ?? 'ayaplatform@icici',
      platformMerchantName:
          (json['platform_merchant_name'] as String?)?.trim() ??
          'Aya Education Platform',
      platformGstin:
          (json['platform_gstin'] as String?)?.trim() ?? '27AABCA2026K1Z5',
      currency: (json['currency'] as String?)?.trim() ?? 'INR',
      baseAmount: _asDouble(json['base_amount']),
      taxRate: _asDouble(json['tax_rate'], 18.0),
      taxAmount: _asDouble(json['tax_amount']),
      totalPayable: _asDouble(json['total_payable']),
      txnRef: (json['txn_ref'] as String?)?.trim() ?? '',
      upiUri: (json['upi_uri'] as String?)?.trim() ?? '',
    );
  }
}

@immutable
final class SubscriptionBillPayResult {
  const SubscriptionBillPayResult({
    required this.idempotentReplay,
    this.receiptDocumentId,
    required this.bill,
  });

  final bool idempotentReplay;
  final int? receiptDocumentId;
  final SaasSubscriptionBill bill;

  factory SubscriptionBillPayResult.fromJson(Map<String, dynamic> json) {
    return SubscriptionBillPayResult(
      idempotentReplay: _asBool(json['idempotent_replay']),
      receiptDocumentId: _asNullableInt(json['receipt_document_id']),
      bill: SaasSubscriptionBill.fromJson(
        json['bill'] as Map<String, dynamic>? ?? json,
      ),
    );
  }
}

@immutable
final class AdminSubscriptionClientSummary {
  const AdminSubscriptionClientSummary({
    required this.subscriptionClientId,
    required this.schoolId,
    required this.schoolTitle,
    required this.isActive,
    required this.currentSubscriptionPlanId,
    required this.planTitle,
  });

  final int subscriptionClientId;
  final int schoolId;
  final String schoolTitle;
  final bool isActive;
  final int currentSubscriptionPlanId;
  final String planTitle;

  factory AdminSubscriptionClientSummary.fromJson(Map<String, dynamic> json) {
    return AdminSubscriptionClientSummary(
      subscriptionClientId: _asInt(json['subscription_client_id']),
      schoolId: _asInt(json['school_id']),
      schoolTitle: (json['school_title'] as String?)?.trim() ?? 'Campus',
      isActive: _asBool(json['is_active'], true),
      currentSubscriptionPlanId: _asInt(json['current_subscription_plan_id']),
      planTitle: (json['plan_title'] as String?)?.trim() ?? '',
    );
  }
}

@immutable
final class AdminSubscriptionPlansBundle {
  const AdminSubscriptionPlansBundle({
    required this.plans,
    required this.clients,
  });

  final List<SaasSubscriptionPlan> plans;
  final List<AdminSubscriptionClientSummary> clients;

  factory AdminSubscriptionPlansBundle.fromJson(Map<String, dynamic> json) {
    final rawPlans = json['plans'] as List<dynamic>? ?? const <dynamic>[];
    final rawClients = json['clients'] as List<dynamic>? ?? const <dynamic>[];
    return AdminSubscriptionPlansBundle(
      plans: <SaasSubscriptionPlan>[
        for (final p in rawPlans)
          if (p is Map<String, dynamic>) SaasSubscriptionPlan.fromJson(p),
      ],
      clients: <AdminSubscriptionClientSummary>[
        for (final c in rawClients)
          if (c is Map<String, dynamic>)
            AdminSubscriptionClientSummary.fromJson(c),
      ],
    );
  }
}

@immutable
final class AdminPlanUpsertResult {
  const AdminPlanUpsertResult({this.plan, this.generatedBill});

  final SaasSubscriptionPlan? plan;
  final SaasSubscriptionBill? generatedBill;

  factory AdminPlanUpsertResult.fromJson(Map<String, dynamic> json) {
    final rawPlan = json['plan'];
    final rawBill = json['generated_bill'];
    return AdminPlanUpsertResult(
      plan:
          rawPlan is Map<String, dynamic>
              ? SaasSubscriptionPlan.fromJson(rawPlan)
              : null,
      generatedBill:
          rawBill is Map<String, dynamic>
              ? SaasSubscriptionBill.fromJson(rawBill)
              : null,
    );
  }
}

@immutable
final class AdminClientNote {
  const AdminClientNote({
    required this.clientNoteId,
    required this.guestSchoolId,
    this.schoolId,
    this.schoolTitle = '',
    required this.title,
    this.description = '',
    this.isReminder = false,
    this.reminderDate,
    this.followUpStatus = 'open',
    this.createdByPrimeId,
    this.createdAt,
  });

  final int clientNoteId;
  final int guestSchoolId;
  final int? schoolId;
  final String schoolTitle;
  final String title;
  final String description;
  final bool isReminder;
  final String? reminderDate;
  final String followUpStatus;
  final int? createdByPrimeId;
  final String? createdAt;

  bool get isCompleted => followUpStatus == 'completed';

  factory AdminClientNote.fromJson(Map<String, dynamic> json) {
    return AdminClientNote(
      clientNoteId: _asInt(json['client_note_id']),
      guestSchoolId: _asInt(json['guest_school_id'], 1),
      schoolId: _asNullableInt(json['school_id']),
      schoolTitle: (json['school_title'] as String?)?.trim() ?? '',
      title: (json['title'] as String?)?.trim() ?? '',
      description: (json['description'] as String?)?.trim() ?? '',
      isReminder: _asBool(json['is_reminder']),
      reminderDate: _asNullableString(json['reminder_date']),
      followUpStatus: (json['follow_up_status'] as String?)?.trim() ?? 'open',
      createdByPrimeId: _asNullableInt(json['created_by_prime_id']),
      createdAt: _asNullableString(json['created_at']),
    );
  }

  AdminClientNote copyWith({
    String? title,
    String? description,
    bool? isReminder,
    String? reminderDate,
    bool clearReminderDate = false,
    String? followUpStatus,
  }) {
    return AdminClientNote(
      clientNoteId: clientNoteId,
      guestSchoolId: guestSchoolId,
      schoolId: schoolId,
      schoolTitle: schoolTitle,
      title: title ?? this.title,
      description: description ?? this.description,
      isReminder: isReminder ?? this.isReminder,
      reminderDate:
          clearReminderDate ? null : (reminderDate ?? this.reminderDate),
      followUpStatus: followUpStatus ?? this.followUpStatus,
      createdByPrimeId: createdByPrimeId,
      createdAt: createdAt,
    );
  }
}

// =============================================================================
// Bank Statement CSV Auto-Matcher & Auto-Filed 80C Tax Vault
// =============================================================================

@immutable
final class BankCsvMatchRow {
  const BankCsvMatchRow({
    required this.rowNumber,
    this.txnDate = '',
    this.description = '',
    this.utrNumber,
    this.billRefId,
    required this.creditAmount,
    this.expectedAmount,
    required this.status,
    this.feeStudentId,
    this.studentName,
    this.feeTitle,
    this.receiptDocumentId,
    this.tax80cDocumentId,
  });

  final int rowNumber;
  final String txnDate;
  final String description;
  final String? utrNumber;
  final int? billRefId;
  final double creditAmount;
  final double? expectedAmount;
  final String status; // matched | amount_mismatch | already_paid | unmatched
  final int? feeStudentId;
  final String? studentName;
  final String? feeTitle;
  final int? receiptDocumentId;
  final int? tax80cDocumentId;

  bool get isMatched => status == 'matched';
  bool get isMismatch => status == 'amount_mismatch';
  bool get isAlreadyPaid => status == 'already_paid';

  factory BankCsvMatchRow.fromJson(Map<String, dynamic> json) {
    final expRaw = json['expected_amount'];
    return BankCsvMatchRow(
      rowNumber: _asInt(json['row_number']),
      txnDate: (json['txn_date'] as String?)?.trim() ?? '',
      description: (json['description'] as String?)?.trim() ?? '',
      utrNumber: _asNullableString(json['utr_number']),
      billRefId: _asNullableInt(json['bill_ref_id']),
      creditAmount: _asDouble(json['credit_amount']),
      expectedAmount: expRaw == null ? null : _asDouble(expRaw),
      status: (json['status'] as String?)?.trim().toLowerCase() ?? 'unmatched',
      feeStudentId: _asNullableInt(json['fee_student_id']),
      studentName: _asNullableString(json['student_name']),
      feeTitle: _asNullableString(json['fee_title']),
      receiptDocumentId: _asNullableInt(json['receipt_document_id']),
      tax80cDocumentId: _asNullableInt(json['tax_80c_document_id']),
    );
  }
}

@immutable
final class BankCsvReconcileResult {
  const BankCsvReconcileResult({
    required this.dryRun,
    this.batchId,
    this.bankFormat = 'generic',
    required this.rowsParsed,
    required this.matchedCount,
    required this.reconciledCount,
    required this.mismatchCount,
    required this.unmatchedCount,
    required this.alreadyPaidCount,
    required this.tax80cGeneratedCount,
    this.tax80cDocumentIds = const <int>[],
    this.rows = const <BankCsvMatchRow>[],
  });

  final bool dryRun;
  final int? batchId;
  final String bankFormat;
  final int rowsParsed;
  final int matchedCount;
  final int reconciledCount;
  final int mismatchCount;
  final int unmatchedCount;
  final int alreadyPaidCount;
  final int tax80cGeneratedCount;
  final List<int> tax80cDocumentIds;
  final List<BankCsvMatchRow> rows;

  factory BankCsvReconcileResult.fromJson(Map<String, dynamic> json) {
    final rawRows = json['rows'] as List<dynamic>? ?? const <dynamic>[];
    final raw80c =
        json['tax_80c_document_ids'] as List<dynamic>? ?? const <dynamic>[];
    return BankCsvReconcileResult(
      dryRun: _asBool(json['dry_run'], true),
      batchId: _asNullableInt(json['batch_id']),
      bankFormat: (json['bank_format'] as String?)?.trim() ?? 'generic',
      rowsParsed: _asInt(json['rows_parsed']),
      matchedCount: _asInt(json['matched_count']),
      reconciledCount: _asInt(json['reconciled_count']),
      mismatchCount: _asInt(json['mismatch_count']),
      unmatchedCount: _asInt(json['unmatched_count']),
      alreadyPaidCount: _asInt(json['already_paid_count']),
      tax80cGeneratedCount: _asInt(json['tax_80c_generated_count']),
      tax80cDocumentIds: <int>[for (final id in raw80c) _asInt(id)],
      rows: <BankCsvMatchRow>[
        for (final r in rawRows)
          if (r is Map<String, dynamic>) BankCsvMatchRow.fromJson(r),
      ],
    );
  }
}

// =============================================================================
// BYO Bharatiya Payment Gateways (9 Providers), /p/{token} & T+1 Settlements
// =============================================================================

@immutable
final class PaymentGatewayFieldSpec {
  const PaymentGatewayFieldSpec({
    required this.key,
    required this.label,
    required this.placeholder,
    this.secret = false,
    this.required = true,
  });

  final String key;
  final String label;
  final String placeholder;
  final bool secret;
  final bool required;

  factory PaymentGatewayFieldSpec.fromJson(Map<String, dynamic> json) {
    return PaymentGatewayFieldSpec(
      key: (json['key'] as String?)?.trim() ?? '',
      label: (json['label'] as String?)?.trim() ?? '',
      placeholder: (json['placeholder'] as String?)?.trim() ?? '',
      secret: _asBool(json['secret']),
      required: _asBool(json['required'], true),
    );
  }
}

@immutable
final class PaymentGatewayProviderSpec {
  const PaymentGatewayProviderSpec({
    required this.provider,
    required this.label,
    required this.tagline,
    this.setupSteps = const <String>[],
    this.requiresDashboardWebhookUrl = true,
    this.requiresDashboardReturnUrl = false,
    this.supportsWhatsappDirectLink = false,
    this.supportsLivePing = false,
    this.fields = const <PaymentGatewayFieldSpec>[],
  });

  final String provider;
  final String label;
  final String tagline;
  final List<String> setupSteps;
  final bool requiresDashboardWebhookUrl;
  final bool requiresDashboardReturnUrl;
  final bool supportsWhatsappDirectLink;
  final bool supportsLivePing;
  final List<PaymentGatewayFieldSpec> fields;

  factory PaymentGatewayProviderSpec.fromJson(Map<String, dynamic> json) {
    final rawSteps = json['setup_steps'] as List<dynamic>? ?? const <dynamic>[];
    final rawFields = json['fields'] as List<dynamic>? ?? const <dynamic>[];
    return PaymentGatewayProviderSpec(
      provider: (json['provider'] as String?)?.trim() ?? '',
      label: (json['label'] as String?)?.trim() ?? '',
      tagline: (json['tagline'] as String?)?.trim() ?? '',
      setupSteps: <String>[
        for (final s in rawSteps)
          if (s is String && s.trim().isNotEmpty) s.trim(),
      ],
      requiresDashboardWebhookUrl: _asBool(
        json['requires_dashboard_webhook_url'],
        true,
      ),
      requiresDashboardReturnUrl: _asBool(
        json['requires_dashboard_return_url'],
      ),
      supportsWhatsappDirectLink: _asBool(
        json['supports_whatsapp_direct_link'],
      ),
      supportsLivePing: _asBool(json['supports_live_ping']),
      fields: <PaymentGatewayFieldSpec>[
        for (final f in rawFields)
          if (f is Map<String, dynamic>) PaymentGatewayFieldSpec.fromJson(f),
      ],
    );
  }
}

@immutable
final class SchoolPaymentGatewayConfig {
  const SchoolPaymentGatewayConfig({
    this.configured = false,
    this.isActive = false,
    this.provider = 'none',
    this.providerLabel = 'Direct School UPI Only',
    this.environment = 'sandbox',
    this.connectionStatus = 'unconfigured',
    this.publicUrlReady = true,
    this.publicUrlWarning,
    this.webhookUrl,
    this.returnUrl,
    this.requiresDashboardWebhookUrl = true,
    this.requiresDashboardReturnUrl = false,
    this.supportsWhatsappDirectLink = false,
    this.maskedCredentials = const <String, String>{},
    this.lastTestedAt,
    this.lastError,
    this.canParentPayOnline = false,
    this.canAdminTestOnline = false,
  });

  final bool configured;
  final bool isActive;
  final String provider;
  final String providerLabel;
  final String environment;
  final String connectionStatus;
  final bool publicUrlReady;
  final String? publicUrlWarning;
  final String? webhookUrl;
  final String? returnUrl;
  final bool requiresDashboardWebhookUrl;
  final bool requiresDashboardReturnUrl;
  final bool supportsWhatsappDirectLink;
  final Map<String, String> maskedCredentials;
  final String? lastTestedAt;
  final String? lastError;
  final bool canParentPayOnline;
  final bool canAdminTestOnline;

  factory SchoolPaymentGatewayConfig.fromJson(Map<String, dynamic> json) {
    final rawMasked = json['masked_credentials'];
    final masked = <String, String>{};
    if (rawMasked is Map) {
      rawMasked.forEach((k, v) {
        if (k is String && v != null) {
          masked[k] = v.toString();
        }
      });
    }
    return SchoolPaymentGatewayConfig(
      configured: _asBool(json['configured']),
      isActive: _asBool(json['is_active']),
      provider: (json['provider'] as String?)?.trim() ?? 'none',
      providerLabel:
          (json['provider_label'] as String?)?.trim() ??
          'Direct School UPI Only',
      environment: (json['environment'] as String?)?.trim() ?? 'sandbox',
      connectionStatus:
          (json['connection_status'] as String?)?.trim() ?? 'unconfigured',
      publicUrlReady: _asBool(json['public_url_ready'], true),
      publicUrlWarning: _asNullableString(json['public_url_warning']),
      webhookUrl: _asNullableString(json['webhook_url']),
      returnUrl: _asNullableString(json['return_url']),
      requiresDashboardWebhookUrl: _asBool(
        json['requires_dashboard_webhook_url'],
        true,
      ),
      requiresDashboardReturnUrl: _asBool(
        json['requires_dashboard_return_url'],
      ),
      supportsWhatsappDirectLink: _asBool(
        json['supports_whatsapp_direct_link'],
      ),
      maskedCredentials: masked,
      lastTestedAt: _asNullableString(json['last_tested_at']),
      lastError: _asNullableString(json['last_error']),
      canParentPayOnline: _asBool(json['can_parent_pay_online']),
      canAdminTestOnline: _asBool(json['can_admin_test_online']),
    );
  }
}

@immutable
final class PaymentGatewayTestResult {
  const PaymentGatewayTestResult({
    required this.ok,
    required this.mode,
    required this.connectionStatus,
    required this.message,
  });

  final bool ok;
  final String mode;
  final String connectionStatus;
  final String message;

  factory PaymentGatewayTestResult.fromJson(Map<String, dynamic> json) {
    return PaymentGatewayTestResult(
      ok: _asBool(json['ok']),
      mode: (json['mode'] as String?)?.trim() ?? 'credential_probe',
      connectionStatus:
          (json['connection_status'] as String?)?.trim() ?? 'error',
      message: (json['message'] as String?)?.trim() ?? '',
    );
  }
}

@immutable
final class GatewayCheckoutSession {
  const GatewayCheckoutSession({
    required this.orderRef,
    required this.provider,
    required this.providerLabel,
    required this.environment,
    required this.checkoutUrl,
    required this.amountInr,
    this.reused = false,
  });

  final String orderRef;
  final String provider;
  final String providerLabel;
  final String environment;
  final String checkoutUrl;
  final double amountInr;
  final bool reused;

  factory GatewayCheckoutSession.fromJson(Map<String, dynamic> json) {
    return GatewayCheckoutSession(
      orderRef: (json['order_ref'] as String?)?.trim() ?? '',
      provider: (json['provider'] as String?)?.trim() ?? '',
      providerLabel: (json['provider_label'] as String?)?.trim() ?? '',
      environment: (json['environment'] as String?)?.trim() ?? 'sandbox',
      checkoutUrl: (json['checkout_url'] as String?)?.trim() ?? '',
      amountInr: _asDouble(json['amount_inr']),
      reused: _asBool(json['reused']),
    );
  }
}

@immutable
final class GatewayOrderStatus {
  const GatewayOrderStatus({
    required this.orderRef,
    required this.provider,
    required this.environment,
    required this.status,
    required this.amountInr,
    this.providerPaymentId,
    this.settlementUtr,
    this.receiptDocumentId,
    this.studentName,
    this.feeTitle,
  });

  final String orderRef;
  final String provider;
  final String environment;
  final String status;
  final double amountInr;
  final String? providerPaymentId;
  final String? settlementUtr;
  final int? receiptDocumentId;
  final String? studentName;
  final String? feeTitle;

  factory GatewayOrderStatus.fromJson(Map<String, dynamic> json) {
    return GatewayOrderStatus(
      orderRef: (json['order_ref'] as String?)?.trim() ?? '',
      provider: (json['provider'] as String?)?.trim() ?? '',
      environment: (json['environment'] as String?)?.trim() ?? 'sandbox',
      status: (json['status'] as String?)?.trim() ?? 'pending',
      amountInr: _asDouble(json['amount_inr']),
      providerPaymentId: _asNullableString(json['provider_payment_id']),
      settlementUtr: _asNullableString(json['settlement_utr']),
      receiptDocumentId: _asNullableInt(json['receipt_document_id']),
      studentName: _asNullableString(json['student_name']),
      feeTitle: _asNullableString(json['fee_title']),
    );
  }
}

@immutable
final class PublicFeePaymentLink {
  const PublicFeePaymentLink({
    required this.url,
    required this.expiresAt,
    required this.feeStudentId,
    required this.amountInr,
    required this.whatsappText,
  });

  final String url;
  final String expiresAt;
  final int feeStudentId;
  final double amountInr;
  final String whatsappText;

  factory PublicFeePaymentLink.fromJson(Map<String, dynamic> json) {
    return PublicFeePaymentLink(
      url: (json['url'] as String?)?.trim() ?? '',
      expiresAt: (json['expires_at'] as String?)?.trim() ?? '',
      feeStudentId: _asInt(json['fee_student_id']),
      amountInr: _asDouble(json['amount_inr']),
      whatsappText: (json['whatsapp_text'] as String?)?.trim() ?? '',
    );
  }
}
