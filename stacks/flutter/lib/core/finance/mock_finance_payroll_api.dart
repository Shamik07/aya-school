import 'dart:convert';
import 'dart:typed_data';

import 'package:aya_ui/aya_ui.dart';

import '../api/api_exception.dart';
import '../auth/auth_api.dart';
import '../auth/session.dart';
import '../dms/dms_api.dart';
import '../dms/dms_models.dart';
import 'finance_payroll_api.dart';
import 'finance_payroll_models.dart';

/// Deterministic dev/test mock for Stage 3 Phase 2A (`S3.1`, `S3.2`, `S3.3`):
/// Direct School UPI/QR Fees, 12-Digit NPCI UTR Verification, Monthly CashFlow,
/// 4-Tab Staff Payroll, SaaS Subscription Billing, and auto-archived `%PDF-1.4` DMS Receipts/Payslips.
final class MockFinancePayrollApi implements FinancePayrollApi {
  MockFinancePayrollApi({
    required AuthApi authApi,
    DmsApi? dmsApi,
    this.latency = Duration.zero,
  }) : _authApi = authApi,
       _dmsApi = dmsApi {
    _seedInitialData();
  }

  static final RegExp _utr12Pattern = RegExp(r'^\d{12}$');
  static final RegExp _vpaPattern = RegExp(r'^[A-Za-z0-9._-]+@[A-Za-z0-9.-]+$');
  static final RegExp _monthPattern = RegExp(r'^\d{4}-\d{2}$');

  final AuthApi _authApi;
  DmsApi? _dmsApi;
  final Duration latency;

  /// Links an active [DmsApi] instance when not supplied at construction time.
  void bindDmsIfUnset(DmsApi dmsApi) {
    _dmsApi ??= dmsApi;
  }

  final Map<int, SchoolFinanceSettings> _settingsBySchool =
      <int, SchoolFinanceSettings>{};
  final List<SchoolFeePlan> _feePlans = <SchoolFeePlan>[];
  final List<Stage3FeeStructure> _fees = <Stage3FeeStructure>[];
  final List<Stage3StudentFeeBill> _studentFees = <Stage3StudentFeeBill>[];
  final List<Stage3CashFlowEntry> _cashFlowEntries = <Stage3CashFlowEntry>[];
  final List<SalaryPackageRecord> _salaryPackages = <SalaryPackageRecord>[];
  final List<EmployeeSalaryRecord> _employeeSalaries = <EmployeeSalaryRecord>[];
  final Map<int, int> _salaryMonthIdByCode = <int, int>{};
  final List<String> _payrollMonths = <String>[];
  final List<SaasSubscriptionPlan> _saasPlans = <SaasSubscriptionPlan>[];
  final Map<int, List<SaasSubscriptionBill>> _saasBillsBySchool =
      <int, List<SaasSubscriptionBill>>{};
  final Map<int, int> _activePlanBySchool = <int, int>{};
  final List<AdminClientNote> _clientNotes = <AdminClientNote>[];

  int _nextPlanId = 20;
  int _nextFeeId = 20;
  int _nextFeeStudentId = 500;
  int _nextCashFlowId = 50;
  int _nextPackageId = 20;
  int _nextSalaryMonthId = 10;
  int _nextEmployeeSalaryId = 900;
  int _nextSaasPlanId = 10;
  int _nextSaasBillId = 700;
  int _nextClientNoteId = 50;
  int _nextFallbackDocId = 6000;

  static Uint8List buildOfficialFinancePdfBytes({
    required String schoolName,
    required String heading,
    required String serialCode,
    required List<String> lines,
  }) {
    String esc(String s) =>
        s.replaceAll(r'\', r'\\').replaceAll('(', r'\(').replaceAll(')', r'\)');

    final stream =
        StringBuffer()
          ..writeln('BT')
          ..writeln('/F1 14 Tf')
          ..writeln('48 776 Td')
          ..writeln('(${esc(schoolName)}) Tj')
          ..writeln('0 -20 Td')
          ..writeln('(${esc(heading)} [ORIGINAL]) Tj')
          ..writeln('/F1 10 Tf')
          ..writeln('0 -16 Td')
          ..writeln('(Serial: ${esc(serialCode)}) Tj');
    for (final line in lines.take(34)) {
      if (line.trim().isEmpty) {
        stream.writeln('0 -8 Td');
      } else {
        stream
          ..writeln('0 -14 Td')
          ..writeln('(${esc(line)}) Tj');
      }
    }
    stream.writeln('ET');

    final content = stream.toString();
    final pdf =
        '%PDF-1.4\n'
        '1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n'
        '2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n'
        '3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] '
        '/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >> endobj\n'
        '4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n'
        '5 0 obj << /Length ${content.length} >>\nstream\n'
        '$content'
        'endstream\nendobj\n'
        'xref\n0 6\n0000000000 65535 f \n'
        'trailer << /Size 6 /Root 1 0 R >>\nstartxref\n0\n%%EOF\n';
    return Uint8List.fromList(utf8.encode(pdf));
  }

  void _seedInitialData() {
    _settingsBySchool[1] = const SchoolFinanceSettings(
      receiverUpiId: 'ayacampus@sbi',
      merchantName: 'Aya Demo Academy Trust',
      gstin: '27AABCA1001M1Z2',
      defaultTaxRate: 0.0,
      defaultTaxTitle: 'Education Exempt',
      lateFeeGraceDays: 7,
      lateFeeFlatAmount: 250.0,
      lateFeeRules: <String, dynamic>{
        'mode': 'flat_after_expiry',
        'grace_days': 7,
        'flat_amount': 250.0,
        'currency': 'INR',
      },
    );
    _settingsBySchool[2] = const SchoolFinanceSettings(
      receiverUpiId: 'riverbend@hdfcbank',
      merchantName: 'Riverbend Educational Society',
      gstin: '27AABCR2002N1Z8',
      defaultTaxRate: 0.0,
      defaultTaxTitle: 'Education Exempt',
      lateFeeGraceDays: 5,
      lateFeeFlatAmount: 200.0,
    );

    _feePlans.addAll(const <SchoolFeePlan>[
      SchoolFeePlan(
        feePlanId: 1,
        schoolId: 1,
        courseYearTitle: '2026-27',
        className: 'Grade 5',
        planTitle: 'Annual Composite Tuition Plan 2026-27',
        planDescription: 'Quarterly 4-installment composite academic plan.',
        hasInstallments: true,
        numberOfInstallments: 4,
        numberOfDaysBetweenInstallments: 90,
        totalPreTaxCost: 48000,
        taxRate: 0,
        taxTitle: 'Education Exempt',
        taxCost: 0,
        totalPostTax: 48000,
        lateFeeAmount: 250,
      ),
      SchoolFeePlan(
        feePlanId: 2,
        schoolId: 1,
        courseYearTitle: '2026-27',
        planTitle: 'STEM Robotics & Makerspace Kit Plan',
        planDescription: 'Optional STEM lab kit with 18% GST.',
        hasInstallments: false,
        numberOfInstallments: 1,
        totalPreTaxCost: 5000,
        taxRate: 18,
        taxTitle: 'GST',
        taxCost: 900,
        totalPostTax: 5900,
        lateFeeAmount: 150,
      ),
    ]);

    _fees.addAll(const <Stage3FeeStructure>[
      Stage3FeeStructure(
        feeId: 1,
        schoolId: 1,
        feePlanId: 1,
        schoolClassId: 1,
        feeType: 'class',
        title: 'Term 2 Tuition & Digital Library Fee',
        description: 'Grade 5 Term 2 academic tuition and digital library.',
        lineItems: <Stage3FeeLineItem>[
          Stage3FeeLineItem(title: 'Term 2 Academic Tuition', amount: 11000),
          Stage3FeeLineItem(
            title: 'Digital Library & Lab Access',
            amount: 1500,
          ),
        ],
        hasLateFee: true,
        lateFee: 250,
        totalPreTax: 12500,
        taxRate: 0,
        taxTitle: 'Education Exempt',
        taxAmount: 0,
        totalPostTax: 12500,
        isLive: true,
        isCompulsory: true,
        dateExpiry: '2027-01-15T00:00:00Z',
      ),
      Stage3FeeStructure(
        feeId: 2,
        schoolId: 1,
        feePlanId: 2,
        feeType: 'school',
        title: 'Robotics Workshop & Kit Fee',
        description: 'Annual robotics hardware kit (18% GST applicable).',
        lineItems: <Stage3FeeLineItem>[
          Stage3FeeLineItem(title: 'Arduino & Sensor Kit', amount: 5000),
        ],
        hasLateFee: true,
        lateFee: 150,
        totalPreTax: 5000,
        taxRate: 18,
        taxTitle: 'GST',
        taxAmount: 900,
        totalPostTax: 5900,
        isLive: true,
        isOverDue: true,
        isCompulsory: false,
        dateExpiry: '2026-12-01T00:00:00Z',
      ),
    ]);

    _studentFees.addAll(const <Stage3StudentFeeBill>[
      Stage3StudentFeeBill(
        feeStudentId: 301,
        feeId: 1,
        schoolId: 1,
        studentId: 1001,
        studentName: 'Asha Patel',
        rollNumber: 1,
        feeTitle: 'Term 2 Tuition & Digital Library Fee',
        baseAmount: 12500,
        taxRate: 0,
        taxAmount: 0,
        lateFeeApplied: false,
        lateFeeAmount: 0,
        totalDue: 12500,
        totalPayable: 12500,
        amountPaid: 0,
        isPaid: false,
        paymentStatus: 'pending',
        dateExpiry: '2027-01-15T00:00:00Z',
      ),
      Stage3StudentFeeBill(
        feeStudentId: 302,
        feeId: 2,
        schoolId: 1,
        studentId: 1002,
        studentName: 'Rohan Patel',
        rollNumber: 2,
        feeTitle: 'Robotics Workshop & Kit Fee',
        baseAmount: 5000,
        taxRate: 18,
        taxAmount: 900,
        lateFeeApplied: true,
        lateFeeAmount: 150,
        totalDue: 5900,
        totalPayable: 6050,
        amountPaid: 0,
        isPaid: false,
        paymentStatus: 'pending_verification',
        collectedMethod: 'upi',
        utrNumber: '412345678901',
        upiTxnRef: 'AYA-FEE-1-302-9F2A11',
        utrSubmittedAt: '2026-12-20T09:15:00Z',
        details: 'UPI UTR 412345678901 submitted for verification',
        dateExpiry: '2026-12-01T00:00:00Z',
      ),
      Stage3StudentFeeBill(
        feeStudentId: 303,
        feeId: 1,
        schoolId: 1,
        studentId: 1001,
        studentName: 'Asha Patel',
        rollNumber: 1,
        feeTitle: 'Term 1 Tuition Fee (Settled)',
        baseAmount: 12000,
        taxRate: 0,
        taxAmount: 0,
        lateFeeApplied: false,
        lateFeeAmount: 0,
        totalDue: 12000,
        totalPayable: 12000,
        amountPaid: 12000,
        isPaid: true,
        paymentStatus: 'paid',
        collectedMethod: 'upi',
        utrNumber: '398765432109',
        receiptDocumentId: 7,
        receiptPreviewUrl: '/api/v1/dms/documents/7/preview',
        datePaid: '2026-09-10T10:30:00Z',
      ),
    ]);

    _cashFlowEntries.addAll(const <Stage3CashFlowEntry>[
      Stage3CashFlowEntry(
        cashFlowId: 1,
        cashFlowMonthlyId: 1,
        month: '2026-12',
        isIncome: false,
        title: 'Apex Science Lab Equipment Purchase',
        type: 'vendor_invoice',
        vendorName: 'Apex Science Supplies Pvt Ltd',
        amount: 18400,
        documentId: 7,
        voucherPreviewUrl: '/api/v1/dms/documents/7/preview',
        notes: 'Invoice #INV-884 verified by Accounts',
        createdAt: '2026-12-06T10:00:00Z',
      ),
      Stage3CashFlowEntry(
        cashFlowId: 2,
        cashFlowMonthlyId: 1,
        month: '2026-12',
        isIncome: true,
        title: 'Term 1 Tuition Collections Batch',
        type: 'tuition_fee',
        vendorName: 'Campus Fee Counter',
        amount: 96000,
        notes: 'Consolidated verified student fee receipts',
        createdAt: '2026-12-08T14:30:00Z',
      ),
      Stage3CashFlowEntry(
        cashFlowId: 3,
        cashFlowMonthlyId: 1,
        month: '2026-12',
        isIncome: false,
        title: 'Campus Solar & Grid Electricity Bill',
        type: 'utilities',
        vendorName: 'State Power Distribution Co',
        amount: 11250,
        notes: 'Meter #MH-02-4410',
        createdAt: '2026-12-12T11:15:00Z',
      ),
    ]);

    _salaryPackages.addAll(const <SalaryPackageRecord>[
      SalaryPackageRecord(
        packageId: 1,
        schoolId: 1,
        employeeId: 1,
        employeeRegId: 'EMP-104',
        employeeName: 'Kabir Sharma',
        title: 'Senior Class Teacher Grade Band A',
        roleBand: 'teacher',
        baseSalary: 42000,
        earnings: <PayrollComponent>[
          PayrollComponent(
            code: 'HRA',
            label: 'House Rent Allowance',
            amount: 12000,
          ),
          PayrollComponent(
            code: 'DA',
            label: 'Dearness Allowance',
            amount: 4500,
          ),
          PayrollComponent(
            code: 'TA',
            label: 'Transport Allowance',
            amount: 2500,
          ),
        ],
        deductions: <PayrollComponent>[
          PayrollComponent(code: 'PF', label: 'Provident Fund', amount: 3600),
          PayrollComponent(code: 'TDS', label: 'Income Tax TDS', amount: 2400),
        ],
        grossEarnings: 61000,
        totalDeductions: 6000,
        netSalary: 55000,
      ),
      SalaryPackageRecord(
        packageId: 2,
        schoolId: 1,
        employeeId: 2,
        employeeRegId: 'EMP-123',
        employeeName: 'Suresh Iyer',
        title: 'Accounts & Finance Officer Band',
        roleBand: 'staff',
        baseSalary: 36000,
        earnings: <PayrollComponent>[
          PayrollComponent(
            code: 'HRA',
            label: 'House Rent Allowance',
            amount: 9000,
          ),
          PayrollComponent(
            code: 'TA',
            label: 'Transport Allowance',
            amount: 2000,
          ),
        ],
        deductions: <PayrollComponent>[
          PayrollComponent(code: 'PF', label: 'Provident Fund', amount: 2800),
          PayrollComponent(code: 'PT', label: 'Professional Tax', amount: 200),
        ],
        grossEarnings: 47000,
        totalDeductions: 3000,
        netSalary: 44000,
      ),
      SalaryPackageRecord(
        packageId: 3,
        schoolId: 1,
        employeeId: 3,
        employeeRegId: 'EMP-105',
        employeeName: 'Principal Nair',
        title: 'Campus Principal Leadership Band',
        roleBand: 'principal',
        baseSalary: 72000,
        earnings: <PayrollComponent>[
          PayrollComponent(
            code: 'HRA',
            label: 'House Rent Allowance',
            amount: 18000,
          ),
        ],
        deductions: <PayrollComponent>[
          PayrollComponent(code: 'PF', label: 'Provident Fund', amount: 5400),
          PayrollComponent(code: 'TDS', label: 'Income Tax TDS', amount: 6600),
        ],
        grossEarnings: 90000,
        totalDeductions: 12000,
        netSalary: 78000,
      ),
    ]);

    _payrollMonths.add('2026-12');
    _salaryMonthIdByCode[1] = 1;
    _employeeSalaries.addAll(<EmployeeSalaryRecord>[
      EmployeeSalaryRecord(
        employeeSalaryId: 801,
        salaryMonthId: 1,
        month: '2026-12',
        employeeId: 1,
        employeePrimeId: 104,
        employeeRegId: 'EMP-104',
        employeeName: 'Kabir Sharma',
        subRole: 'teacher_type_a',
        packageId: 1,
        baseSalary: 42000,
        earnings: 61000,
        earningsBreakdown: _salaryPackages[0].earnings,
        deductions: 6000,
        deductionsBreakdown: _salaryPackages[0].deductions,
        totalSalary: 55000,
        salaryReleased: false,
        paymentStatus: 'pending',
      ),
      EmployeeSalaryRecord(
        employeeSalaryId: 802,
        salaryMonthId: 1,
        month: '2026-12',
        employeeId: 2,
        employeePrimeId: 123,
        employeeRegId: 'EMP-123',
        employeeName: 'Suresh Iyer',
        subRole: 'staff_type_c',
        packageId: 2,
        baseSalary: 36000,
        earnings: 47000,
        earningsBreakdown: _salaryPackages[1].earnings,
        deductions: 3000,
        deductionsBreakdown: _salaryPackages[1].deductions,
        totalSalary: 44000,
        salaryReleased: true,
        paymentStatus: 'paid',
        paymentMode: 'bank_transfer',
        utrOrRef: 'NEFT-202612-802',
        paidAt: '2026-12-05T11:00:00Z',
        receiptDocumentId: 3,
        payslipPreviewUrl: '/api/v1/dms/documents/3/preview',
      ),
      EmployeeSalaryRecord(
        employeeSalaryId: 803,
        salaryMonthId: 1,
        month: '2026-12',
        employeeId: 3,
        employeePrimeId: 105,
        employeeRegId: 'EMP-105',
        employeeName: 'Principal Nair',
        subRole: 'principal',
        packageId: 3,
        baseSalary: 72000,
        earnings: 90000,
        earningsBreakdown: _salaryPackages[2].earnings,
        deductions: 12000,
        deductionsBreakdown: _salaryPackages[2].deductions,
        totalSalary: 78000,
        salaryReleased: false,
        paymentStatus: 'pending',
      ),
    ]);

    _saasPlans.addAll(const <SaasSubscriptionPlan>[
      SaasSubscriptionPlan(
        subscriptionPlanId: 1,
        planTitle: 'Aya Pro Campus Annual',
        planAbb: 'PRO365',
        numberOfDays: 365,
        numberOfGraceDays: 14,
        chargePerStudent: 180,
        prePaidNumberOfSms: 10000,
        taxTitle: 'GST',
        taxRate: 18,
      ),
      SaasSubscriptionPlan(
        subscriptionPlanId: 2,
        planTitle: 'Aya Growth Starter Semi-Annual',
        planAbb: 'GRW180',
        numberOfDays: 180,
        numberOfGraceDays: 10,
        chargePerStudent: 110,
        prePaidNumberOfSms: 5000,
        taxTitle: 'GST',
        taxRate: 18,
      ),
    ]);

    _activePlanBySchool[1] = 1;
    _activePlanBySchool[2] = 2;

    _saasBillsBySchool[1] = <SaasSubscriptionBill>[
      const SaasSubscriptionBill(
        subscriptionBillId: 601,
        billedSubscriptionPlanId: 1,
        planTitle: 'Aya Pro Campus Annual',
        billTitle: 'Aya Demo Academy - FY 2027 Renewal (250 Seats)',
        prePaidNumberOfStudents: 250,
        totalBillPreTax: 45000,
        taxedAmount: 8100,
        totalBillPostTax: 53100,
        numberOfPlanDaysLeft: 28,
        isPaid: false,
        paymentStatus: 'pending',
        isActive: true,
        dateOfCommencement: '2027-01-01T00:00:00Z',
        dateOfExpiry: '2027-12-31T23:59:59Z',
      ),
      const SaasSubscriptionBill(
        subscriptionBillId: 600,
        billedSubscriptionPlanId: 1,
        planTitle: 'Aya Pro Campus Annual',
        billTitle: 'Aya Demo Academy - FY 2026 Annual Subscription',
        prePaidNumberOfStudents: 220,
        totalBillPreTax: 39600,
        taxedAmount: 7128,
        totalBillPostTax: 46728,
        numberOfPlanDaysLeft: 340,
        isPaid: true,
        paymentStatus: 'paid',
        utrNumber: '219876543210',
        receiptDocumentId: 7,
        receiptPreviewUrl: '/api/v1/dms/documents/7/preview',
        isActive: true,
        dateOfCommencement: '2026-01-01T00:00:00Z',
        dateOfExpiry: '2026-12-31T23:59:59Z',
      ),
    ];

    _saasBillsBySchool[2] = <SaasSubscriptionBill>[
      const SaasSubscriptionBill(
        subscriptionBillId: 602,
        billedSubscriptionPlanId: 2,
        planTitle: 'Aya Growth Starter Semi-Annual',
        billTitle: 'Aya Vidyavihar Campus - H1 2027 Subscription',
        prePaidNumberOfStudents: 150,
        totalBillPreTax: 16500,
        taxedAmount: 2970,
        totalBillPostTax: 19470,
        numberOfPlanDaysLeft: 45,
        isPaid: false,
        paymentStatus: 'pending',
        isActive: true,
      ),
    ];

    _clientNotes.addAll(const <AdminClientNote>[
      AdminClientNote(
        clientNoteId: 1,
        guestSchoolId: 1,
        schoolId: 1,
        schoolTitle: 'Aya Demo Academy',
        title: 'Follow up on FY 2027 250-seat Pro renewal',
        description: 'Principal Nair confirmed UPI settlement before Jan 5.',
        isReminder: true,
        reminderDate: '2027-01-04T09:00:00Z',
        followUpStatus: 'open',
        createdByPrimeId: 199,
        createdAt: '2026-12-18T10:00:00Z',
      ),
      AdminClientNote(
        clientNoteId: 2,
        guestSchoolId: 2,
        schoolId: 2,
        schoolTitle: 'Aya Vidyavihar Campus',
        title: 'DMS 2.0 onboarding walkthrough completed',
        description: 'Registrar & Accounts team trained on UTR verification.',
        isReminder: false,
        followUpStatus: 'completed',
        createdByPrimeId: 199,
        createdAt: '2026-12-15T15:30:00Z',
      ),
    ]);
  }

  Future<void> _wait() async {
    if (latency > Duration.zero) {
      await Future<void>.delayed(latency);
    }
  }

  Session _requireSession() {
    final s = _authApi.currentSession;
    if (s == null) {
      throw const ApiException(
        statusCode: 401,
        code: 'unauthenticated',
        message: 'Sign in required.',
      );
    }
    return s;
  }

  int _requireSchoolId(Session session) {
    final sid = session.activeContext.schoolId;
    if (sid == null || sid <= 0) {
      if (session.activeContext.role == AyaRole.mainAdmin) {
        return 1;
      }
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_school_access',
        message: 'Active school context required.',
      );
    }
    return sid;
  }

  bool _isAccountsOrAdmin(ActiveContext ctx, {bool allowTrusteeRead = false}) {
    if (ctx.role.isAdminOrPrincipal) return true;
    if (allowTrusteeRead && ctx.role == AyaRole.trustee) return true;
    return ctx.role == AyaRole.staff &&
        ctx.staffDepartment == AyaStaffDepartment.accountsFinance;
  }

  bool _isPayrollOrHrOrAdmin(
    ActiveContext ctx, {
    bool allowTrusteeRead = false,
  }) {
    if (_isAccountsOrAdmin(ctx, allowTrusteeRead: allowTrusteeRead)) {
      return true;
    }
    return ctx.role == AyaRole.staff &&
        ctx.staffDepartment == AyaStaffDepartment.hrConfidential;
  }

  void _requireAccountsOrAdmin(
    Session session, {
    bool allowTrusteeRead = false,
  }) {
    if (!_isAccountsOrAdmin(
      session.activeContext,
      allowTrusteeRead: allowTrusteeRead,
    )) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'Accounts (staff_type_c), Principal, or School Admin privileges required.',
      );
    }
  }

  void _requirePayrollOrHrOrAdmin(
    Session session, {
    bool allowTrusteeRead = false,
  }) {
    if (!_isPayrollOrHrOrAdmin(
      session.activeContext,
      allowTrusteeRead: allowTrusteeRead,
    )) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'Payroll/Accounts, HR, Principal, or School Admin privileges required.',
      );
    }
  }

  void _requireMainSuperAdmin(Session session) {
    if (session.activeContext.role != AyaRole.mainAdmin) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Main Super-Admin privileges required.',
      );
    }
  }

  void _assertUtrNotDuplicate(
    String utr, {
    int? ignoreFeeStudentId,
    int? ignoreSubscriptionBillId,
  }) {
    for (final fs in _studentFees) {
      if (fs.feeStudentId != ignoreFeeStudentId && fs.utrNumber == utr) {
        throw const ApiException(
          statusCode: 409,
          code: 'duplicate_utr',
          message:
              'This 12-digit NPCI UTR has already been submitted on another fee bill.',
        );
      }
    }
    for (final bills in _saasBillsBySchool.values) {
      for (final b in bills) {
        if (b.subscriptionBillId != ignoreSubscriptionBillId &&
            b.utrNumber == utr) {
          throw const ApiException(
            statusCode: 409,
            code: 'duplicate_utr',
            message:
                'This 12-digit NPCI UTR has already been submitted on another SaaS subscription bill.',
          );
        }
      }
    }
  }

  Future<int> _archiveGeneratedPdf({
    required Session session,
    required String title,
    required String heading,
    required String category,
    required DmsVisibilityScope visibilityScope,
    required String primaryEntityType,
    required int primaryEntityId,
    required String serialCode,
    required List<String> lines,
    List<(DmsEntityType, int)> extraLinks = const <(DmsEntityType, int)>[],
  }) async {
    final pdfBytes = buildOfficialFinancePdfBytes(
      schoolName:
          session.activeSchoolName.isEmpty
              ? 'Aya Demo Academy'
              : session.activeSchoolName,
      heading: heading,
      serialCode: serialCode,
      lines: lines,
    );

    if (_dmsApi == null) {
      return _nextFallbackDocId++;
    }

    final cleanFilename =
        '${serialCode.toLowerCase().replaceAll(RegExp(r'[^a-z0-9-]+'), '-')}.pdf';
    final doc = await _dmsApi!.uploadDocument(
      title: title,
      description: 'Auto-generated ORIGINAL ($serialCode)',
      category: category,
      visibilityScope: visibilityScope,
      entityType: primaryEntityType,
      entityId: primaryEntityId,
      filename: cleanFilename,
      bytes: pdfBytes,
    );
    for (final (linkType, linkId) in extraLinks) {
      try {
        await _dmsApi!.addLink(
          doc.documentId,
          entityType: linkType,
          entityId: linkId,
        );
      } catch (_) {}
    }
    return doc.documentId;
  }

  // ---------------------------------------------------------------------------
  // S3.1 — 6-Tab Fees CRUD, Direct School UPI/QR Intent & UTR Reconciliation
  // ---------------------------------------------------------------------------

  @override
  Future<SchoolFinanceSettings> getFeeSettings() async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    return _settingsBySchool[schoolId] ??
        SchoolFinanceSettings(
          receiverUpiId: 'school$schoolId@upi',
          merchantName: session.activeSchoolName,
        );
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
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    final current = await getFeeSettings();
    final nextVpa =
        receiverUpiId != null ? receiverUpiId.trim() : current.receiverUpiId;
    if (nextVpa.isEmpty || !_vpaPattern.hasMatch(nextVpa)) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message:
            'receiver_upi_id must be a valid VPA handle (e.g. ayacampus@sbi).',
      );
    }
    final nextMerchant =
        merchantName != null ? merchantName.trim() : current.merchantName;
    if (nextMerchant.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'merchant_name is required.',
      );
    }
    final updated = current.copyWith(
      receiverUpiId: nextVpa,
      merchantName: nextMerchant,
      gstin:
          gstin != null
              ? (gstin.trim().isEmpty ? null : gstin.trim().toUpperCase())
              : current.gstin,
      clearGstin: gstin != null && gstin.trim().isEmpty,
      defaultTaxRate: defaultTaxRate,
      defaultTaxTitle: defaultTaxTitle?.trim(),
      lateFeeGraceDays: lateFeeGraceDays,
      lateFeeFlatAmount: lateFeeFlatAmount,
      lateFeeRules: lateFeeRules,
    );
    _settingsBySchool[schoolId] = updated;
    return updated;
  }

  @override
  Future<List<SchoolFeePlan>> listFeePlans() async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    return _feePlans.where((p) => p.schoolId == schoolId).toList();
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
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    final cleanTitle = planTitle.trim();
    if (cleanTitle.isEmpty || totalPreTaxCost <= 0) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Plan title and positive base cost are required.',
      );
    }
    final taxCost = double.parse(
      (totalPreTaxCost * (taxRate / 100.0)).toStringAsFixed(2),
    );
    final created = SchoolFeePlan(
      feePlanId: _nextPlanId++,
      schoolId: schoolId,
      courseYearId: courseYearId,
      courseYearTitle: '2026-27',
      schoolClassId: schoolClassId,
      className: schoolClassId != null ? 'Grade 5' : null,
      planTitle: cleanTitle,
      planDescription: planDescription?.trim() ?? '',
      isPublic: isPublic,
      hasInstallments: hasInstallments,
      numberOfInstallments: numberOfInstallments ?? (hasInstallments ? 2 : 1),
      numberOfDaysBetweenInstallments:
          numberOfDaysBetweenInstallments ?? (hasInstallments ? 90 : 0),
      totalPreTaxCost: totalPreTaxCost,
      taxRate: taxRate,
      taxTitle:
          (taxTitle != null && taxTitle.trim().isNotEmpty)
              ? taxTitle.trim()
              : (taxRate > 0 ? 'GST' : 'Education Exempt'),
      taxCost: taxCost,
      totalPostTax: totalPreTaxCost + taxCost,
      lateFeeAmount: lateFeeAmount,
    );
    _feePlans.insert(0, created);
    return created;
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
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    final idx = _feePlans.indexWhere(
      (p) => p.feePlanId == planId && p.schoolId == schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Fee plan not found.',
      );
    }
    final existing = _feePlans[idx];
    final pre = totalPreTaxCost ?? existing.totalPreTaxCost;
    final rate = taxRate ?? existing.taxRate;
    final taxCost = double.parse((pre * (rate / 100.0)).toStringAsFixed(2));
    final updated = SchoolFeePlan(
      feePlanId: existing.feePlanId,
      schoolId: existing.schoolId,
      courseYearId: existing.courseYearId,
      courseYearTitle: existing.courseYearTitle,
      schoolClassId: existing.schoolClassId,
      className: existing.className,
      planTitle: planTitle?.trim() ?? existing.planTitle,
      planDescription: planDescription?.trim() ?? existing.planDescription,
      isPublic: existing.isPublic,
      hasInstallments: hasInstallments ?? existing.hasInstallments,
      numberOfInstallments:
          numberOfInstallments ?? existing.numberOfInstallments,
      numberOfDaysBetweenInstallments: existing.numberOfDaysBetweenInstallments,
      totalPreTaxCost: pre,
      taxRate: rate,
      taxTitle: rate > 0 ? 'GST' : existing.taxTitle,
      taxCost: taxCost,
      totalPostTax: pre + taxCost,
      lateFeeAmount: lateFeeAmount ?? existing.lateFeeAmount,
    );
    _feePlans[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteFeePlan(int planId) async {
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    _feePlans.removeWhere(
      (p) => p.feePlanId == planId && p.schoolId == schoolId,
    );
  }

  @override
  Future<List<Stage3FeeStructure>> listFees() async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    return _fees.where((f) => f.schoolId == schoolId).toList();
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
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    final settings = await getFeeSettings();

    final itemsSum = lineItems.fold<double>(0.0, (acc, i) => acc + i.amount);
    final pre = totalPreTax ?? itemsSum;
    if (title.trim().isEmpty || pre <= 0) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Title and positive amount are required.',
      );
    }
    final effRate = taxRate ?? settings.defaultTaxRate;
    final taxAmt = double.parse((pre * (effRate / 100.0)).toStringAsFixed(2));
    final effItems =
        lineItems.isNotEmpty
            ? lineItems
            : <Stage3FeeLineItem>[
              Stage3FeeLineItem(title: title.trim(), amount: pre),
            ];
    final effLate = hasLateFee ? (lateFee ?? settings.lateFeeFlatAmount) : 0.0;
    final fee = Stage3FeeStructure(
      feeId: _nextFeeId++,
      schoolId: schoolId,
      feePlanId: feePlanId,
      courseYearId: courseYearId,
      schoolClassId: schoolClassId,
      schoolDivId: schoolDivId,
      feeType: feeType,
      title: title.trim(),
      description: description?.trim() ?? '',
      lineItems: effItems,
      hasLateFee: hasLateFee,
      lateFee: effLate,
      totalPreTax: pre,
      taxRate: effRate,
      taxTitle:
          (taxTitle != null && taxTitle.trim().isNotEmpty)
              ? taxTitle.trim()
              : settings.defaultTaxTitle,
      taxAmount: taxAmt,
      totalPostTax: pre + taxAmt,
      isLive: isLive,
      isOverDue: isOverDue,
      isCompulsory: isCompulsory,
      dateExpiry: dateExpiry ?? '2027-02-15T00:00:00Z',
    );
    _fees.insert(0, fee);

    var assigned = 0;
    if (assignToStudents || (studentIds != null && studentIds.isNotEmpty)) {
      final targets = studentIds ?? const <int>[1001, 1002];
      for (final sid in targets) {
        final sName = sid == 1002 ? 'Rohan Patel' : 'Asha Patel';
        final lateApp = hasLateFee && isOverDue && effLate > 0;
        _studentFees.insert(
          0,
          Stage3StudentFeeBill(
            feeStudentId: _nextFeeStudentId++,
            feeId: fee.feeId,
            schoolId: schoolId,
            studentId: sid,
            studentName: sName,
            rollNumber: sid == 1002 ? 2 : 1,
            feeTitle: fee.title,
            baseAmount: pre,
            taxRate: effRate,
            taxAmount: taxAmt,
            lateFeeApplied: lateApp,
            lateFeeAmount: lateApp ? effLate : 0,
            totalDue: fee.totalPostTax,
            totalPayable: fee.totalPostTax + (lateApp ? effLate : 0),
            paymentStatus: 'pending',
            dateExpiry: fee.dateExpiry,
          ),
        );
        assigned++;
      }
    }

    return FeeCreateResult(fee: fee, assignedStudentCount: assigned);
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
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    final idx = _fees.indexWhere(
      (f) => f.feeId == feeId && f.schoolId == schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Fee structure not found.',
      );
    }
    final existing = _fees[idx];
    final items = lineItems ?? existing.lineItems;
    final itemsSum = items.fold<double>(0.0, (acc, i) => acc + i.amount);
    final pre =
        totalPreTax ??
        (lineItems != null && itemsSum > 0 ? itemsSum : existing.totalPreTax);
    final rate = taxRate ?? existing.taxRate;
    final taxAmt = double.parse((pre * (rate / 100.0)).toStringAsFixed(2));
    final updated = Stage3FeeStructure(
      feeId: existing.feeId,
      schoolId: existing.schoolId,
      feePlanId: existing.feePlanId,
      courseYearId: existing.courseYearId,
      schoolClassId: existing.schoolClassId,
      schoolDivId: existing.schoolDivId,
      feeType: existing.feeType,
      title: title?.trim() ?? existing.title,
      description: description?.trim() ?? existing.description,
      lineItems: items,
      hasLateFee: hasLateFee ?? existing.hasLateFee,
      lateFee: lateFee ?? existing.lateFee,
      totalPreTax: pre,
      taxRate: rate,
      taxTitle: existing.taxTitle,
      taxAmount: taxAmt,
      totalPostTax: pre + taxAmt,
      isLive: isLive ?? existing.isLive,
      isOverDue: isOverDue ?? existing.isOverDue,
      isCompulsory: existing.isCompulsory,
      dateExpiry: dateExpiry ?? existing.dateExpiry,
    );
    _fees[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteFee(int feeId) async {
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    _fees.removeWhere((f) => f.feeId == feeId && f.schoolId == schoolId);
  }

  @override
  Future<List<Stage3StudentFeeBill>> listStudentFees({
    int? studentId,
    String? status,
  }) async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    final ctx = session.activeContext;

    int? scopedStudent = studentId;
    if (ctx.role == AyaRole.student || ctx.role == AyaRole.juniorKids) {
      scopedStudent = ctx.studentId ?? 1001;
    } else if (ctx.role == AyaRole.guardian) {
      final linkedIds = session.linkedChildren.map((c) => c.studentId).toSet();
      if (scopedStudent != null &&
          linkedIds.isNotEmpty &&
          !linkedIds.contains(scopedStudent)) {
        throw const ApiException(
          statusCode: 403,
          code: 'forbidden_student_scope',
          message: 'Guardian cannot view fees for an unlinked student.',
        );
      }
      scopedStudent ??= ctx.studentId;
    }

    final normStatus = status?.trim().toLowerCase();
    return _studentFees.where((fs) {
      if (fs.schoolId != schoolId) return false;
      if (scopedStudent != null && fs.studentId != scopedStudent) return false;
      if (normStatus != null &&
          normStatus.isNotEmpty &&
          fs.paymentStatus != normStatus) {
        return false;
      }
      return true;
    }).toList();
  }

  @override
  Future<FeeUpiIntent> createFeeUpiIntent(int feeStudentId) async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    final idx = _studentFees.indexWhere(
      (fs) => fs.feeStudentId == feeStudentId && fs.schoolId == schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Student fee bill not found.',
      );
    }
    final bill = _studentFees[idx];
    final settings = await getFeeSettings();
    final txnRef = bill.upiTxnRef ?? 'AYA-FEE-$schoolId-$feeStudentId-A1B2C3';
    _studentFees[idx] = bill.copyWith(upiTxnRef: txnRef);

    final note = '${bill.feeTitle} - ${bill.studentName} (#$feeStudentId)';
    final amt = bill.totalPayable.toStringAsFixed(2);
    final upiUri =
        'upi://pay?pa=${settings.receiverUpiId}'
        '&pn=${Uri.encodeComponent(settings.merchantName)}'
        '&am=$amt&cu=INR'
        '&tn=${Uri.encodeComponent(note)}'
        '&tr=${Uri.encodeComponent(txnRef)}';

    return FeeUpiIntent(
      feeStudentId: bill.feeStudentId,
      feeId: bill.feeId,
      studentId: bill.studentId,
      studentName: bill.studentName,
      feeTitle: bill.feeTitle,
      receiverUpiId: settings.receiverUpiId,
      merchantName: settings.merchantName,
      gstin: settings.gstin,
      baseAmount: bill.baseAmount,
      taxRate: bill.taxRate,
      taxAmount: bill.taxAmount,
      lateFeeApplied: bill.lateFeeApplied,
      lateFeeAmount: bill.lateFeeAmount,
      totalPayable: bill.totalPayable,
      txnRef: txnRef,
      transactionNote: note,
      upiUri: upiUri,
    );
  }

  @override
  Future<FeeUtrSubmitResult> submitFeeUtr(
    int feeStudentId, {
    required String utrNumber,
  }) async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    final cleanUtr = utrNumber.trim();
    if (!_utr12Pattern.hasMatch(cleanUtr)) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'utr_number must be an exact 12-digit numeric NPCI UTR.',
      );
    }

    final idx = _studentFees.indexWhere(
      (fs) => fs.feeStudentId == feeStudentId && fs.schoolId == schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Student fee bill not found.',
      );
    }
    final existing = _studentFees[idx];
    if (existing.utrNumber == cleanUtr &&
        (existing.paymentStatus == 'pending_verification' || existing.isPaid)) {
      return FeeUtrSubmitResult(idempotentReplay: true, feeStudent: existing);
    }
    if (existing.isPaid) {
      throw const ApiException(
        statusCode: 409,
        code: 'fee_already_paid',
        message: 'This fee bill has already been reconciled as paid.',
      );
    }

    _assertUtrNotDuplicate(cleanUtr, ignoreFeeStudentId: feeStudentId);

    final updated = existing.copyWith(
      paymentStatus: 'pending_verification',
      collectedMethod: 'upi',
      utrNumber: cleanUtr,
      utrSubmittedAt: DateTime.now().toUtc().toIso8601String(),
      details: 'UPI UTR $cleanUtr submitted for verification',
    );
    _studentFees[idx] = updated;
    return FeeUtrSubmitResult(idempotentReplay: false, feeStudent: updated);
  }

  @override
  Future<FeeSettlementResult> collectCounterFee({
    required int feeStudentId,
    required String collectedMethod,
    required double amountPaid,
    String? details,
    String? utrNumber,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);

    final cleanUtr =
        (utrNumber != null && utrNumber.trim().isNotEmpty)
            ? utrNumber.trim()
            : null;
    if (cleanUtr != null) {
      if (!_utr12Pattern.hasMatch(cleanUtr)) {
        throw const ApiException(
          statusCode: 422,
          code: 'validation_error',
          message: 'utr_number must be an exact 12-digit numeric NPCI UTR.',
        );
      }
      _assertUtrNotDuplicate(cleanUtr, ignoreFeeStudentId: feeStudentId);
    }
    if (amountPaid <= 0) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'amount_paid must be greater than 0.',
      );
    }

    return _settleStudentFee(
      session: session,
      schoolId: schoolId,
      feeStudentId: feeStudentId,
      method: collectedMethod.trim().toLowerCase(),
      overrideAmount: amountPaid,
      utrNumber: cleanUtr,
      note: details,
    );
  }

  @override
  Future<FeeSettlementResult> reconcileFeeUtr(
    int feeStudentId, {
    required bool approve,
    String? note,
    double? amountPaid,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    final idx = _studentFees.indexWhere(
      (fs) => fs.feeStudentId == feeStudentId && fs.schoolId == schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Student fee bill not found.',
      );
    }
    final existing = _studentFees[idx];

    if (!approve) {
      if (existing.isPaid) {
        throw const ApiException(
          statusCode: 409,
          code: 'fee_already_paid',
          message: 'Cannot reject an already paid fee bill.',
        );
      }
      final prevUtr = existing.utrNumber ?? '';
      final rejReason =
          (note != null && note.trim().isNotEmpty)
              ? note.trim()
              : (prevUtr.isNotEmpty
                  ? 'Rejected UTR $prevUtr (unmatched in bank statement)'
                  : 'UTR rejected during verification');
      final rejected = existing.copyWith(
        isPaid: false,
        paymentStatus: 'rejected',
        clearUtrNumber: true,
        reconciledAt: DateTime.now().toUtc().toIso8601String(),
        reconciliationNote: rejReason,
      );
      _studentFees[idx] = rejected;
      return FeeSettlementResult(
        decision: 'reject',
        idempotentReplay: false,
        feeStudent: rejected,
      );
    }

    final result = await _settleStudentFee(
      session: session,
      schoolId: schoolId,
      feeStudentId: feeStudentId,
      method: existing.collectedMethod ?? 'upi',
      overrideAmount: amountPaid,
      utrNumber: existing.utrNumber,
      note:
          note ??
          (existing.utrNumber != null
              ? 'Verified UPI UTR ${existing.utrNumber}'
              : 'Verified via Accounts Reconciliation'),
    );
    return FeeSettlementResult(
      decision: 'approve',
      idempotentReplay: result.idempotentReplay,
      receiptDocumentId: result.receiptDocumentId,
      cashFlowId: result.cashFlowId,
      feeStudent: result.feeStudent,
    );
  }

  @override
  Future<BankCsvReconcileResult> reconcileBankStatementCsv({
    required String csvText,
    String filename = 'bank-statement.csv',
    bool dryRun = true,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    final lines =
        csvText
            .split(RegExp(r'\r?\n'))
            .map((l) => l.trim())
            .where((l) => l.isNotEmpty)
            .toList();
    if (lines.length < 2) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'CSV must include a header row and at least one credit row.',
      );
    }

    final headerLine = lines.first.toLowerCase();
    final bankFormat =
        headerLine.contains('txn date') || headerLine.contains('sbi')
            ? 'sbi'
            : headerLine.contains('hdfc') || headerLine.contains('narration')
            ? 'hdfc'
            : 'generic';

    final headers =
        lines.first.split(',').map((h) => h.trim().toLowerCase()).toList();
    int colIndex(List<String> keys) {
      for (final k in keys) {
        final idx = headers.indexWhere((h) => h.contains(k));
        if (idx >= 0) return idx;
      }
      return -1;
    }

    final dateIdx = colIndex(const ['date']);
    final descIdx = colIndex(const ['desc', 'narration', 'particular']);
    final utrIdx = colIndex(const ['utr', 'ref', 'chq']);
    final creditIdx = colIndex(const ['credit', 'deposit', 'amount']);

    final utrRegex = RegExp(r'\b(\d{12})\b');
    final billRefRegex = RegExp(r'AYA-B(\d+)', caseSensitive: false);

    final matchedRows = <BankCsvMatchRow>[];
    final tax80cDocIds = <int>[];
    var matchedCount = 0;
    var reconciledCount = 0;
    var mismatchCount = 0;
    var unmatchedCount = 0;
    var alreadyPaidCount = 0;

    for (var i = 1; i < lines.length; i++) {
      final cols = _parseSimpleCsvLine(lines[i]);
      String pick(int idx) =>
          (idx >= 0 && idx < cols.length) ? cols[idx].trim() : '';

      final txnDate = pick(dateIdx);
      final desc = pick(descIdx);
      var utr = pick(utrIdx);
      if (!_utr12Pattern.hasMatch(utr)) {
        final m = utrRegex.firstMatch('$utr $desc');
        utr = m?.group(1) ?? '';
      }
      final billRefMatch = billRefRegex.firstMatch(desc);
      final billRefId =
          billRefMatch != null ? int.tryParse(billRefMatch.group(1)!) : null;
      final amountRaw =
          pick(creditIdx).replaceAll(RegExp(r'[^0-9.-]'), '').trim();
      final creditAmount = double.tryParse(amountRaw) ?? 0.0;
      if (creditAmount <= 0) continue;

      Stage3StudentFeeBill? bill;
      for (final fs in _studentFees) {
        if (fs.schoolId != schoolId) continue;
        if (utr.isNotEmpty && fs.utrNumber == utr) {
          bill = fs;
          break;
        }
        if (billRefId != null && fs.feeStudentId == billRefId) {
          bill = fs;
          break;
        }
      }

      if (bill == null) {
        unmatchedCount += 1;
        matchedRows.add(
          BankCsvMatchRow(
            rowNumber: i + 1,
            txnDate: txnDate,
            description: desc,
            utrNumber: utr.isEmpty ? null : utr,
            billRefId: billRefId,
            creditAmount: creditAmount,
            status: 'unmatched',
          ),
        );
        continue;
      }

      if (bill.isPaid) {
        alreadyPaidCount += 1;
        matchedRows.add(
          BankCsvMatchRow(
            rowNumber: i + 1,
            txnDate: txnDate,
            description: desc,
            utrNumber: utr.isEmpty ? bill.utrNumber : utr,
            billRefId: billRefId ?? bill.feeStudentId,
            creditAmount: creditAmount,
            expectedAmount: bill.totalPayable,
            status: 'already_paid',
            feeStudentId: bill.feeStudentId,
            studentName: bill.studentName,
            feeTitle: bill.feeTitle,
            receiptDocumentId: bill.receiptDocumentId,
          ),
        );
        continue;
      }

      final diff = (creditAmount - bill.totalPayable).abs();
      if (diff > 1.0) {
        mismatchCount += 1;
        matchedRows.add(
          BankCsvMatchRow(
            rowNumber: i + 1,
            txnDate: txnDate,
            description: desc,
            utrNumber: utr.isEmpty ? bill.utrNumber : utr,
            billRefId: billRefId ?? bill.feeStudentId,
            creditAmount: creditAmount,
            expectedAmount: bill.totalPayable,
            status: 'amount_mismatch',
            feeStudentId: bill.feeStudentId,
            studentName: bill.studentName,
            feeTitle: bill.feeTitle,
          ),
        );
        continue;
      }

      matchedCount += 1;
      int? receiptDocId;
      int? taxDocId;
      if (!dryRun) {
        final settled = await _settleStudentFee(
          session: session,
          schoolId: schoolId,
          feeStudentId: bill.feeStudentId,
          method: 'upi',
          overrideAmount: creditAmount,
          utrNumber: utr.isNotEmpty ? utr : bill.utrNumber,
          note: 'Auto-matched from $filename',
        );
        receiptDocId = settled.receiptDocumentId;
        reconciledCount += 1;
        taxDocId = await _archiveGeneratedPdf(
          session: session,
          title: 'Section 80C Tuition Tax Certificate - ${bill.studentName}',
          heading: 'Annual Tuition Fee Tax (Section 80C) Certificate',
          category: 'tax_80c',
          visibilityScope: DmsVisibilityScope.student,
          primaryEntityType: 'student',
          primaryEntityId: bill.studentId,
          serialCode: 'AYA-80C-S$schoolId-${bill.feeStudentId}',
          lines: <String>[
            'Student: ${bill.studentName}',
            'Fee Head: ${bill.feeTitle}',
            'Settled Amount: INR ${creditAmount.toStringAsFixed(2)}',
            if (utr.isNotEmpty) 'Bank UTR: $utr',
          ],
          extraLinks: <(DmsEntityType, int)>[(DmsEntityType.fee, bill.feeId)],
        );
        tax80cDocIds.add(taxDocId);
      }

      matchedRows.add(
        BankCsvMatchRow(
          rowNumber: i + 1,
          txnDate: txnDate,
          description: desc,
          utrNumber: utr.isEmpty ? bill.utrNumber : utr,
          billRefId: billRefId ?? bill.feeStudentId,
          creditAmount: creditAmount,
          expectedAmount: bill.totalPayable,
          status: 'matched',
          feeStudentId: bill.feeStudentId,
          studentName: bill.studentName,
          feeTitle: bill.feeTitle,
          receiptDocumentId: receiptDocId,
          tax80cDocumentId: taxDocId,
        ),
      );
    }

    return BankCsvReconcileResult(
      dryRun: dryRun,
      batchId: dryRun ? null : (_nextFeeId + 900),
      bankFormat: bankFormat,
      rowsParsed: matchedRows.length,
      matchedCount: matchedCount,
      reconciledCount: reconciledCount,
      mismatchCount: mismatchCount,
      unmatchedCount: unmatchedCount,
      alreadyPaidCount: alreadyPaidCount,
      tax80cGeneratedCount: tax80cDocIds.length,
      tax80cDocumentIds: tax80cDocIds,
      rows: matchedRows,
    );
  }

  static List<String> _parseSimpleCsvLine(String line) {
    final result = <String>[];
    final current = StringBuffer();
    var inQuotes = false;
    for (var i = 0; i < line.length; i++) {
      final ch = line[i];
      if (ch == '"') {
        inQuotes = !inQuotes;
      } else if (ch == ',' && !inQuotes) {
        result.add(current.toString());
        current.clear();
      } else {
        current.write(ch);
      }
    }
    result.add(current.toString());
    return result;
  }

  Future<FeeSettlementResult> _settleStudentFee({
    required Session session,
    required int schoolId,
    required int feeStudentId,
    required String method,
    double? overrideAmount,
    String? utrNumber,
    String? note,
  }) async {
    final idx = _studentFees.indexWhere(
      (fs) => fs.feeStudentId == feeStudentId && fs.schoolId == schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Student fee bill not found.',
      );
    }
    final existing = _studentFees[idx];
    if (existing.isPaid && existing.receiptDocumentId != null) {
      return FeeSettlementResult(
        idempotentReplay: true,
        receiptDocumentId: existing.receiptDocumentId,
        feeStudent: existing,
      );
    }

    final settings = await getFeeSettings();
    final finalAmount =
        (overrideAmount != null && overrideAmount > 0)
            ? overrideAmount
            : existing.totalPayable;
    final effectiveUtr = utrNumber ?? existing.utrNumber;
    final nowIso = DateTime.now().toUtc().toIso8601String();
    final monthCode = nowIso.substring(0, 7);
    final cashFlowId = _nextCashFlowId++;
    final serialCode = 'AYA-S$schoolId-FEEREC-2026-$feeStudentId';

    final receiptDocId = await _archiveGeneratedPdf(
      session: session,
      title:
          'Official Fee Receipt - ${existing.feeTitle} (${existing.studentName})',
      heading: 'OFFICIAL SCHOOL FEE PAYMENT RECEIPT',
      category: 'fee_receipt',
      visibilityScope: DmsVisibilityScope.school,
      primaryEntityType: 'fee',
      primaryEntityId: existing.feeId,
      serialCode: serialCode,
      extraLinks: <(DmsEntityType, int)>[
        (DmsEntityType.student, existing.studentId),
        (DmsEntityType.cashFlow, cashFlowId),
      ],
      lines: <String>[
        'Student Name: ${existing.studentName}   |   Student ID: S-${existing.studentId}',
        'Fee Head: ${existing.feeTitle} (Bill #$feeStudentId)',
        'Merchant / Trust: ${settings.merchantName}'
            '${settings.gstin != null ? '   |   GSTIN: ${settings.gstin}' : ''}',
        'Payment Mode: ${method.toUpperCase()}'
            '${effectiveUtr != null ? '   |   NPCI UTR: $effectiveUtr' : ''}',
        '',
        'Base Fee Amount: INR ${existing.baseAmount.toStringAsFixed(2)}',
        'GST (${existing.taxRate.toStringAsFixed(0)}%): INR ${existing.taxAmount.toStringAsFixed(2)}',
        'Late Fee Applied: INR ${existing.lateFeeAmount.toStringAsFixed(2)}',
        'TOTAL AMOUNT RECEIVED: INR ${finalAmount.toStringAsFixed(2)}',
        if (note != null && note.trim().isNotEmpty) 'Remarks: ${note.trim()}',
      ],
    );

    _cashFlowEntries.insert(
      0,
      Stage3CashFlowEntry(
        cashFlowId: cashFlowId,
        month: monthCode,
        isIncome: true,
        title: '${existing.feeTitle} - ${existing.studentName}',
        type: 'student_fee',
        vendorName: existing.studentName,
        amount: finalAmount,
        documentId: receiptDocId,
        voucherPreviewUrl: '/api/v1/dms/documents/$receiptDocId/preview',
        notes: note,
        createdAt: nowIso,
      ),
    );

    final updated = existing.copyWith(
      isPaid: true,
      paymentStatus: 'paid',
      amountPaid: finalAmount,
      collectedMethod: method,
      details: note,
      utrNumber: effectiveUtr,
      reconciledAt: nowIso,
      reconciliationNote: note,
      receiptDocumentId: receiptDocId,
      receiptPreviewUrl: '/api/v1/dms/documents/$receiptDocId/preview',
      datePaid: nowIso,
    );
    _studentFees[idx] = updated;

    return FeeSettlementResult(
      idempotentReplay: false,
      receiptDocumentId: receiptDocId,
      cashFlowId: cashFlowId,
      feeStudent: updated,
    );
  }

  // ---------------------------------------------------------------------------
  // S3.2 — Monthly CashFlow CRUD & 4-Tab Staff Payroll
  // ---------------------------------------------------------------------------

  @override
  Future<Stage3CashFlowBundle> listCashFlow({String? month}) async {
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session, allowTrusteeRead: true);
    final schoolId = _requireSchoolId(session);

    final cleanMonth =
        (month != null && month.trim().isNotEmpty) ? month.trim() : null;
    if (cleanMonth != null && !_monthPattern.hasMatch(cleanMonth)) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'month must be YYYY-MM.',
      );
    }

    final filtered =
        _cashFlowEntries
            .where((e) => cleanMonth == null || e.month == cleanMonth)
            .toList();

    var totalInc = 0.0;
    var totalExp = 0.0;
    final byMonth = <String, List<Stage3CashFlowEntry>>{};
    for (final e in filtered) {
      if (e.isIncome) {
        totalInc += e.amount;
      } else {
        totalExp += e.amount;
      }
      byMonth.putIfAbsent(e.month, () => <Stage3CashFlowEntry>[]).add(e);
    }

    final months = <Stage3CashFlowMonthBucket>[];
    var mIdx = 1;
    for (final entry in byMonth.entries) {
      final inc = entry.value
          .where((e) => e.isIncome)
          .fold<double>(0.0, (a, b) => a + b.amount);
      final exp = entry.value
          .where((e) => !e.isIncome)
          .fold<double>(0.0, (a, b) => a + b.amount);
      months.add(
        Stage3CashFlowMonthBucket(
          cashFlowMonthlyId: mIdx++,
          month: entry.key,
          income: inc,
          expense: exp,
          net: inc - exp,
        ),
      );
    }

    return Stage3CashFlowBundle(
      schoolId: schoolId,
      summary: Stage3CashFlowSummary(
        totalIncome: totalInc,
        totalExpense: totalExp,
        net: totalInc - totalExp,
      ),
      months: months,
      entries: filtered,
    );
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
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    _requireSchoolId(session);
    final cleanMonth = month.trim();
    if (!_monthPattern.hasMatch(cleanMonth) ||
        title.trim().isEmpty ||
        amount <= 0) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Valid YYYY-MM month, title, and positive amount required.',
      );
    }
    final created = Stage3CashFlowEntry(
      cashFlowId: _nextCashFlowId++,
      month: cleanMonth,
      isIncome: isIncome,
      title: title.trim(),
      type: type.trim(),
      vendorName:
          (vendorName != null && vendorName.trim().isNotEmpty)
              ? vendorName.trim()
              : null,
      amount: amount,
      documentId: documentId,
      voucherPreviewUrl:
          documentId != null
              ? '/api/v1/dms/documents/$documentId/preview'
              : null,
      notes: (notes != null && notes.trim().isNotEmpty) ? notes.trim() : null,
      createdAt: DateTime.now().toUtc().toIso8601String(),
    );
    _cashFlowEntries.insert(0, created);
    return created;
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
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final idx = _cashFlowEntries.indexWhere((e) => e.cashFlowId == cashFlowId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'CashFlow entry not found.',
      );
    }
    final existing = _cashFlowEntries[idx];
    final nextDocId = documentId ?? existing.documentId;
    final updated = Stage3CashFlowEntry(
      cashFlowId: existing.cashFlowId,
      cashFlowMonthlyId: existing.cashFlowMonthlyId,
      month: existing.month,
      isIncome: isIncome ?? existing.isIncome,
      title: title?.trim() ?? existing.title,
      type: type?.trim() ?? existing.type,
      vendorName: vendorName != null ? vendorName.trim() : existing.vendorName,
      amount: amount ?? existing.amount,
      documentId: nextDocId,
      voucherPreviewUrl:
          nextDocId != null ? '/api/v1/dms/documents/$nextDocId/preview' : null,
      notes: notes != null ? notes.trim() : existing.notes,
      createdAt: existing.createdAt,
    );
    _cashFlowEntries[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteCashFlowEntry(int cashFlowId) async {
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    _cashFlowEntries.removeWhere((e) => e.cashFlowId == cashFlowId);
  }

  @override
  Future<List<SalaryPackageRecord>> listSalaryPackages() async {
    await _wait();
    final session = _requireSession();
    _requirePayrollOrHrOrAdmin(session, allowTrusteeRead: true);
    final schoolId = _requireSchoolId(session);
    return _salaryPackages.where((p) => p.schoolId == schoolId).toList();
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
    await _wait();
    final session = _requireSession();
    _requirePayrollOrHrOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    if (title.trim().isEmpty || baseSalary <= 0) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Package title and positive base salary are required.',
      );
    }
    final earnSum = earnings.fold<double>(0.0, (a, b) => a + b.amount);
    final dedSum = deductions.fold<double>(0.0, (a, b) => a + b.amount);
    final gross = baseSalary + earnSum;
    final net = (gross - dedSum).clamp(0.0, double.infinity);
    final created = SalaryPackageRecord(
      packageId: _nextPackageId++,
      schoolId: schoolId,
      employeeId: employeeId,
      employeeRegId: employeeId != null ? 'EMP-$employeeId' : null,
      title: title.trim(),
      roleBand: roleBand.trim(),
      baseSalary: baseSalary,
      earnings: earnings,
      deductions: deductions,
      grossEarnings: gross,
      totalDeductions: dedSum,
      netSalary: net,
    );
    _salaryPackages.insert(0, created);
    return created;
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
    await _wait();
    final session = _requireSession();
    _requirePayrollOrHrOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    final idx = _salaryPackages.indexWhere(
      (p) => p.packageId == packageId && p.schoolId == schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Salary package not found.',
      );
    }
    final existing = _salaryPackages[idx];
    final nextBase = baseSalary ?? existing.baseSalary;
    final nextEarn = earnings ?? existing.earnings;
    final nextDed = deductions ?? existing.deductions;
    final gross = nextBase + nextEarn.fold<double>(0.0, (a, b) => a + b.amount);
    final totalDed = nextDed.fold<double>(0.0, (a, b) => a + b.amount);
    final updated = SalaryPackageRecord(
      packageId: existing.packageId,
      schoolId: existing.schoolId,
      employeeId: employeeId ?? existing.employeeId,
      employeeRegId: existing.employeeRegId,
      employeeName: existing.employeeName,
      title: title?.trim() ?? existing.title,
      roleBand: existing.roleBand,
      baseSalary: nextBase,
      earnings: nextEarn,
      deductions: nextDed,
      grossEarnings: gross,
      totalDeductions: totalDed,
      netSalary: (gross - totalDed).clamp(0.0, double.infinity),
    );
    _salaryPackages[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteSalaryPackage(int packageId) async {
    await _wait();
    final session = _requireSession();
    _requirePayrollOrHrOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    _salaryPackages.removeWhere(
      (p) => p.packageId == packageId && p.schoolId == schoolId,
    );
  }

  @override
  Future<List<PayrollRunRecord>> listPayrollRuns() async {
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session, allowTrusteeRead: true);
    final schoolId = _requireSchoolId(session);
    return _computePayrollRuns(schoolId);
  }

  List<PayrollRunRecord> _computePayrollRuns(int schoolId) {
    final months =
        <String>{
            ..._payrollMonths,
            for (final s in _employeeSalaries) s.month,
          }.toList()
          ..sort((a, b) => b.compareTo(a));

    var fallbackId = 1;
    return <PayrollRunRecord>[
      for (final m in months)
        () {
          final rows = _employeeSalaries.where((s) => s.month == m).toList();
          final gross = rows.fold<double>(0.0, (a, b) => a + b.earnings);
          final ded = rows.fold<double>(0.0, (a, b) => a + b.deductions);
          final net = rows.fold<double>(0.0, (a, b) => a + b.totalSalary);
          final paid = rows.where((r) => r.isPaid).length;
          final pending = rows.length - paid;
          return PayrollRunRecord(
            salaryMonthId: rows.firstOrNull?.salaryMonthId ?? fallbackId++,
            schoolId: schoolId,
            month: m,
            employeeCount: rows.length,
            totalGross: gross,
            totalDeductions: ded,
            totalNet: net,
            paidCount: paid,
            pendingCount: pending,
            isReleased: rows.isNotEmpty && pending == 0,
            createdAt: '$m-01T00:00:00Z',
          );
        }(),
    ];
  }

  @override
  Future<PayrollRunCreateResult> createPayrollRun({
    required String month,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    final cleanMonth = month.trim();
    if (!_monthPattern.hasMatch(cleanMonth)) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'month must be YYYY-MM (e.g. 2027-01).',
      );
    }

    if (!_payrollMonths.contains(cleanMonth)) {
      _payrollMonths.add(cleanMonth);
    }
    final existingForMonth =
        _employeeSalaries.where((s) => s.month == cleanMonth).toList();
    final smId =
        existingForMonth.firstOrNull?.salaryMonthId ?? _nextSalaryMonthId++;

    const roster = <(int, int, String, String, String, String)>[
      (1, 104, 'EMP-104', 'Kabir Sharma', 'teacher_type_a', 'teacher'),
      (2, 123, 'EMP-123', 'Suresh Iyer', 'staff_type_c', 'staff'),
      (3, 105, 'EMP-105', 'Principal Nair', 'principal', 'principal'),
      (4, 122, 'EMP-122', 'Pooja Menon', 'staff_type_b', 'staff'),
    ];

    var generated = 0;
    var existing = 0;
    for (final (empId, primeId, regId, empName, subRole, band) in roster) {
      final already = _employeeSalaries.any(
        (s) => s.month == cleanMonth && s.employeeId == empId,
      );
      if (already) {
        existing++;
        continue;
      }
      final pkg =
          _salaryPackages.where((p) => p.employeeId == empId).firstOrNull ??
          _salaryPackages.where((p) => p.roleBand == band).firstOrNull;
      _employeeSalaries.insert(
        0,
        EmployeeSalaryRecord(
          employeeSalaryId: _nextEmployeeSalaryId++,
          salaryMonthId: smId,
          month: cleanMonth,
          employeeId: empId,
          employeePrimeId: primeId,
          employeeRegId: regId,
          employeeName: empName,
          subRole: subRole,
          packageId: pkg?.packageId,
          baseSalary: pkg?.baseSalary ?? 35000,
          earnings: pkg?.grossEarnings ?? 42000,
          earningsBreakdown: pkg?.earnings ?? const <PayrollComponent>[],
          deductions: pkg?.totalDeductions ?? 2500,
          deductionsBreakdown: pkg?.deductions ?? const <PayrollComponent>[],
          totalSalary: pkg?.netSalary ?? 39500,
          salaryReleased: false,
          paymentStatus: 'pending',
        ),
      );
      generated++;
    }

    final matched =
        _computePayrollRuns(schoolId).where((r) => r.month == cleanMonth).first;
    return PayrollRunCreateResult(
      run: matched,
      generatedCount: generated,
      existingCount: existing,
    );
  }

  @override
  Future<List<EmployeeSalaryRecord>> listEmployeeSalaries({
    String? month,
    String? paymentStatus,
  }) async {
    await _wait();
    final session = _requireSession();
    _requirePayrollOrHrOrAdmin(session, allowTrusteeRead: true);
    _requireSchoolId(session);
    final cleanMonth = month?.trim();
    final cleanStatus = paymentStatus?.trim().toLowerCase();
    return _employeeSalaries.where((s) {
      if (cleanMonth != null &&
          cleanMonth.isNotEmpty &&
          s.month != cleanMonth) {
        return false;
      }
      if (cleanStatus != null &&
          cleanStatus.isNotEmpty &&
          s.paymentStatus != cleanStatus) {
        return false;
      }
      return true;
    }).toList();
  }

  @override
  Future<EmployeeSalaryPayResult> payEmployeeSalary(
    int employeeSalaryId, {
    String paymentMode = 'bank_transfer',
    String? utrOrRef,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);

    final idx = _employeeSalaries.indexWhere(
      (s) => s.employeeSalaryId == employeeSalaryId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Employee salary record not found.',
      );
    }
    final existing = _employeeSalaries[idx];
    if (existing.isPaid && existing.receiptDocumentId != null) {
      return EmployeeSalaryPayResult(
        idempotentReplay: true,
        receiptDocumentId: existing.receiptDocumentId,
        employeeSalary: existing,
      );
    }

    final cleanMode = paymentMode.trim().toLowerCase();
    final ref =
        (utrOrRef != null && utrOrRef.trim().isNotEmpty)
            ? utrOrRef.trim()
            : 'PAY-$schoolId-$employeeSalaryId';
    final nowIso = DateTime.now().toUtc().toIso8601String();
    final cashFlowId = _nextCashFlowId++;
    final serialCode =
        'AYA-S$schoolId-PAYSLIP-${existing.month.replaceAll('-', '')}-$employeeSalaryId';

    final receiptDocId = await _archiveGeneratedPdf(
      session: session,
      title: 'Official Payslip - ${existing.month} - ${existing.employeeName}',
      heading: 'OFFICIAL STAFF SALARY PAYSLIP',
      category: 'payslip',
      visibilityScope: DmsVisibilityScope.staff,
      primaryEntityType: 'staff',
      primaryEntityId: existing.employeePrimeId,
      serialCode: serialCode,
      extraLinks: <(DmsEntityType, int)>[(DmsEntityType.cashFlow, cashFlowId)],
      lines: <String>[
        'Employee Name: ${existing.employeeName}   |   Employee ID: ${existing.employeeRegId}',
        'Payroll Period: ${existing.month}   |   Mode: ${cleanMode.toUpperCase()} ($ref)',
        '',
        'Base Salary: INR ${existing.baseSalary.toStringAsFixed(2)}',
        for (final c in existing.earningsBreakdown)
          'Allowance - ${c.label} (${c.code}): INR ${c.amount.toStringAsFixed(2)}',
        'Gross Earnings: INR ${existing.earnings.toStringAsFixed(2)}',
        for (final d in existing.deductionsBreakdown)
          'Deduction - ${d.label} (${d.code}): INR ${d.amount.toStringAsFixed(2)}',
        'Total Deductions: INR ${existing.deductions.toStringAsFixed(2)}',
        'NET SALARY DISBURSED: INR ${existing.totalSalary.toStringAsFixed(2)}',
      ],
    );

    _cashFlowEntries.insert(
      0,
      Stage3CashFlowEntry(
        cashFlowId: cashFlowId,
        month: existing.month,
        isIncome: false,
        title:
            'Payroll (${existing.month}) - ${existing.employeeName} (${existing.employeeRegId})',
        type: 'payroll',
        vendorName: existing.employeeName,
        amount: existing.totalSalary,
        documentId: receiptDocId,
        voucherPreviewUrl: '/api/v1/dms/documents/$receiptDocId/preview',
        notes: 'Mode: $cleanMode | Ref: $ref',
        createdAt: nowIso,
      ),
    );

    final updated = existing.copyWith(
      salaryReleased: true,
      paymentStatus: 'paid',
      paymentMode: cleanMode,
      utrOrRef: ref,
      paidAt: nowIso,
      receiptDocumentId: receiptDocId,
      payslipPreviewUrl: '/api/v1/dms/documents/$receiptDocId/preview',
    );
    _employeeSalaries[idx] = updated;

    return EmployeeSalaryPayResult(
      idempotentReplay: false,
      receiptDocumentId: receiptDocId,
      cashFlowId: cashFlowId,
      employeeSalary: updated,
    );
  }

  @override
  Future<List<EmployeeSalaryRecord>> listMyPayslips() async {
    await _wait();
    final session = _requireSession();
    final ctx = session.activeContext;
    if (ctx.role != AyaRole.teacher &&
        ctx.role != AyaRole.staff &&
        ctx.role != AyaRole.principal &&
        ctx.role != AyaRole.schoolAdmin) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Only school employees may access My Payslips.',
      );
    }
    _requireSchoolId(session);
    final myPrimeId = ctx.primeId ?? session.user.userId;
    return _employeeSalaries
        .where((s) => s.employeePrimeId == myPrimeId)
        .toList();
  }

  // ---------------------------------------------------------------------------
  // S3.3 — SaaS Subscriptions, Bill UPI/UTR Checkout & Main Super-Admin CRM
  // ---------------------------------------------------------------------------

  @override
  Future<Stage3SubscriptionBundle> getSubscriptionBundle() async {
    await _wait();
    final session = _requireSession();
    final ctx = session.activeContext;
    if (!_isAccountsOrAdmin(ctx, allowTrusteeRead: true)) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'Only Principal, School Admin, Accounts, or Trustee may view SaaS subscription.',
      );
    }
    final schoolId = _requireSchoolId(session);
    final planId = _activePlanBySchool[schoolId];
    if (planId == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Subscription not configured for this school.',
      );
    }
    final plan = _saasPlans.firstWhere(
      (p) => p.subscriptionPlanId == planId,
      orElse: () => _saasPlans.first,
    );
    final bills = List<SaasSubscriptionBill>.of(
      _saasBillsBySchool[schoolId] ?? const <SaasSubscriptionBill>[],
    );
    return Stage3SubscriptionBundle(
      schoolId: schoolId,
      platformUpiId: 'ayaplatform@icici',
      platformMerchantName: 'Aya Education Platform',
      platformGstin: '27AABCA2026K1Z5',
      currentPlan: plan,
      usageCounters: SaasUsageCounters(
        activeStudents: schoolId == 1 ? 242 : 138,
        activeTeachers: schoolId == 1 ? 18 : 11,
        activeStaff: schoolId == 1 ? 9 : 6,
        dmsDocumentsCount: schoolId == 1 ? 164 : 72,
        smsQuota: plan.prePaidNumberOfSms,
      ),
      subscriptionClientId: schoolId,
      isActive: true,
      dateActivated: '2026-01-01T00:00:00Z',
      bills: bills,
    );
  }

  @override
  Future<SubscriptionBillUpiIntent> createSubscriptionBillUpiIntent(
    int billId,
  ) async {
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    final (billSchoolId, billIdx, bill) = _findSaasBillOrFail(
      billId,
      session.activeContext.role == AyaRole.mainAdmin ? null : schoolId,
    );
    final plan = _saasPlans.firstWhere(
      (p) => p.subscriptionPlanId == bill.billedSubscriptionPlanId,
      orElse: () => _saasPlans.first,
    );
    final txnRef = 'AYA-SAAS-$billSchoolId-$billId-P9Q8R7';
    final upiUri =
        'upi://pay?pa=ayaplatform@icici'
        '&pn=${Uri.encodeComponent('Aya Education Platform')}'
        '&am=${bill.totalBillPostTax.toStringAsFixed(2)}&cu=INR'
        '&tn=${Uri.encodeComponent(bill.billTitle)}'
        '&tr=${Uri.encodeComponent(txnRef)}';

    return SubscriptionBillUpiIntent(
      subscriptionBillId: bill.subscriptionBillId,
      schoolId: billSchoolId,
      billTitle: bill.billTitle,
      platformUpiId: 'ayaplatform@icici',
      platformMerchantName: 'Aya Education Platform',
      platformGstin: '27AABCA2026K1Z5',
      baseAmount: bill.totalBillPreTax,
      taxRate: plan.taxRate,
      taxAmount: bill.taxedAmount,
      totalPayable: bill.totalBillPostTax,
      txnRef: txnRef,
      upiUri: upiUri,
    );
  }

  @override
  Future<SubscriptionBillPayResult> paySubscriptionBill(
    int billId, {
    String paymentMethod = 'upi_utr',
    String? utrNumber,
    String? notes,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireAccountsOrAdmin(session);
    final schoolId = _requireSchoolId(session);
    final (billSchoolId, billIdx, existing) = _findSaasBillOrFail(
      billId,
      session.activeContext.role == AyaRole.mainAdmin ? null : schoolId,
    );

    final cleanMethod = paymentMethod.trim().toLowerCase();
    final cleanUtr =
        (utrNumber != null && utrNumber.trim().isNotEmpty)
            ? utrNumber.trim()
            : null;
    if (cleanMethod == 'upi_utr' &&
        (cleanUtr == null || !_utr12Pattern.hasMatch(cleanUtr))) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'utr_number must be an exact 12-digit numeric NPCI UTR.',
      );
    }
    if (cleanUtr != null) {
      _assertUtrNotDuplicate(cleanUtr, ignoreSubscriptionBillId: billId);
    }

    if (existing.isPaid && existing.receiptDocumentId != null) {
      return SubscriptionBillPayResult(
        idempotentReplay: true,
        receiptDocumentId: existing.receiptDocumentId,
        bill: existing,
      );
    }

    final serialCode = 'AYA-SAAS-INV-2026-$billId';
    final receiptDocId = await _archiveGeneratedPdf(
      session: session,
      title: 'Aya SaaS Tax Invoice Receipt - ${existing.billTitle}',
      heading: 'AYA PLATFORM SAAS TAX INVOICE & RECEIPT',
      category: 'subscription_invoice',
      visibilityScope: DmsVisibilityScope.accountsFinance,
      primaryEntityType: 'school',
      primaryEntityId: billSchoolId,
      serialCode: serialCode,
      lines: <String>[
        'Billed Institution: ${session.activeSchoolName} (School #$billSchoolId)',
        'Invoice Title: ${existing.billTitle}',
        'Platform Merchant: Aya Education Platform   |   GSTIN: 27AABCA2026K1Z5',
        'Platform UPI: ayaplatform@icici   |   Method: ${cleanMethod.toUpperCase()}'
            '${cleanUtr != null ? '   |   NPCI UTR: $cleanUtr' : ''}',
        '',
        'Active Student Seats Billed: ${existing.prePaidNumberOfStudents}',
        'Taxable Subtotal: INR ${existing.totalBillPreTax.toStringAsFixed(2)}',
        'GST Tax: INR ${existing.taxedAmount.toStringAsFixed(2)}',
        'TOTAL INVOICE PAID: INR ${existing.totalBillPostTax.toStringAsFixed(2)}',
        if (notes != null && notes.trim().isNotEmpty) 'Notes: ${notes.trim()}',
      ],
    );

    final updated = existing.copyWith(
      isPaid: true,
      paymentStatus: 'paid',
      isOverdue: false,
      utrNumber: cleanUtr,
      receiptDocumentId: receiptDocId,
      receiptPreviewUrl: '/api/v1/dms/documents/$receiptDocId/preview',
    );
    _saasBillsBySchool[billSchoolId]![billIdx] = updated;
    _activePlanBySchool[billSchoolId] = updated.billedSubscriptionPlanId;

    return SubscriptionBillPayResult(
      idempotentReplay: false,
      receiptDocumentId: receiptDocId,
      bill: updated,
    );
  }

  (int, int, SaasSubscriptionBill) _findSaasBillOrFail(
    int billId,
    int? restrictSchoolId,
  ) {
    for (final entry in _saasBillsBySchool.entries) {
      final idx = entry.value.indexWhere((b) => b.subscriptionBillId == billId);
      if (idx >= 0) {
        if (restrictSchoolId != null && entry.key != restrictSchoolId) {
          throw const ApiException(
            statusCode: 403,
            code: 'forbidden_school_access',
            message: 'Subscription bill belongs to another school.',
          );
        }
        return (entry.key, idx, entry.value[idx]);
      }
    }
    throw const ApiException(
      statusCode: 404,
      code: 'not_found',
      message: 'Subscription bill not found.',
    );
  }

  @override
  Future<AdminSubscriptionPlansBundle> listAdminSubscriptionPlans() async {
    await _wait();
    final session = _requireSession();
    _requireMainSuperAdmin(session);
    final clients = <AdminSubscriptionClientSummary>[
      for (final sid in const <int>[1, 2])
        () {
          final plId = _activePlanBySchool[sid] ?? 1;
          final plan = _saasPlans.firstWhere(
            (p) => p.subscriptionPlanId == plId,
            orElse: () => _saasPlans.first,
          );
          return AdminSubscriptionClientSummary(
            subscriptionClientId: sid,
            schoolId: sid,
            schoolTitle:
                sid == 2 ? 'Aya Vidyavihar Campus' : 'Aya Demo Academy',
            isActive: true,
            currentSubscriptionPlanId: plId,
            planTitle: plan.planTitle,
          );
        }(),
    ];
    return AdminSubscriptionPlansBundle(
      plans: List<SaasSubscriptionPlan>.of(_saasPlans),
      clients: clients,
    );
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
    await _wait();
    final session = _requireSession();
    _requireMainSuperAdmin(session);

    if (generateInvoiceOnly) {
      if (subscriptionPlanId == null || generateForSchoolId == null) {
        throw const ApiException(
          statusCode: 422,
          code: 'validation_error',
          message: 'subscriptionPlanId and generateForSchoolId required.',
        );
      }
      final plan = _saasPlans.firstWhere(
        (p) => p.subscriptionPlanId == subscriptionPlanId,
        orElse: () => _saasPlans.first,
      );
      final bill = _mintSchoolSaasBill(
        plan: plan,
        schoolId: generateForSchoolId,
        studentCount: studentCount,
        customTitle: billTitle,
      );
      return AdminPlanUpsertResult(generatedBill: bill);
    }

    final cleanTitle = (planTitle ?? '').trim();
    if (cleanTitle.isEmpty || (chargePerStudent ?? 0) <= 0) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Plan title and positive charge per student are required.',
      );
    }
    final cps = chargePerStudent!;
    final abb =
        (planAbb != null && planAbb.trim().isNotEmpty)
            ? planAbb.trim().toUpperCase()
            : cleanTitle
                .replaceAll(RegExp(r'[^A-Za-z0-9]'), '')
                .toUpperCase()
                .padRight(3, 'X')
                .substring(0, 3);
    final created = SaasSubscriptionPlan(
      subscriptionPlanId: _nextSaasPlanId++,
      planTitle: cleanTitle,
      planAbb: abb,
      numberOfDays: numberOfDays,
      numberOfGraceDays: numberOfGraceDays,
      chargePerStudent: cps,
      prePaidNumberOfSms: prePaidNumberOfSms,
      taxTitle: taxTitle.trim(),
      taxRate: taxRate,
    );
    _saasPlans.insert(0, created);

    SaasSubscriptionBill? generated;
    if (generateForSchoolId != null) {
      generated = _mintSchoolSaasBill(
        plan: created,
        schoolId: generateForSchoolId,
        studentCount: studentCount,
        customTitle: billTitle,
      );
    }
    return AdminPlanUpsertResult(plan: created, generatedBill: generated);
  }

  SaasSubscriptionBill _mintSchoolSaasBill({
    required SaasSubscriptionPlan plan,
    required int schoolId,
    required int studentCount,
    String? customTitle,
  }) {
    final pre = double.parse(
      (plan.chargePerStudent * studentCount).toStringAsFixed(2),
    );
    final tax = double.parse((pre * (plan.taxRate / 100.0)).toStringAsFixed(2));
    final schoolName =
        schoolId == 2 ? 'Aya Vidyavihar Campus' : 'Aya Demo Academy';
    final bill = SaasSubscriptionBill(
      subscriptionBillId: _nextSaasBillId++,
      billedSubscriptionPlanId: plan.subscriptionPlanId,
      planTitle: plan.planTitle,
      billTitle:
          (customTitle != null && customTitle.trim().isNotEmpty)
              ? customTitle.trim()
              : '$schoolName - ${plan.planTitle} ($studentCount Seats)',
      prePaidNumberOfStudents: studentCount,
      totalBillPreTax: pre,
      taxedAmount: tax,
      totalBillPostTax: pre + tax,
      numberOfPlanDaysLeft: plan.numberOfDays,
      isPaid: false,
      paymentStatus: 'pending',
    );
    _saasBillsBySchool
        .putIfAbsent(schoolId, () => <SaasSubscriptionBill>[])
        .insert(0, bill);
    return bill;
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
    await _wait();
    final session = _requireSession();
    _requireMainSuperAdmin(session);
    final idx = _saasPlans.indexWhere((p) => p.subscriptionPlanId == planId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Subscription plan not found.',
      );
    }
    final existing = _saasPlans[idx];
    final updated = SaasSubscriptionPlan(
      subscriptionPlanId: existing.subscriptionPlanId,
      planTitle: planTitle?.trim() ?? existing.planTitle,
      planAbb: existing.planAbb,
      numberOfDays: numberOfDays ?? existing.numberOfDays,
      numberOfGraceDays: existing.numberOfGraceDays,
      chargePerStudent: chargePerStudent ?? existing.chargePerStudent,
      isSmsFree: existing.isSmsFree,
      prePaidNumberOfSms: existing.prePaidNumberOfSms,
      taxTitle: existing.taxTitle,
      taxRate: taxRate ?? existing.taxRate,
    );
    _saasPlans[idx] = updated;

    SaasSubscriptionBill? generated;
    if (generateForSchoolId != null) {
      generated = _mintSchoolSaasBill(
        plan: updated,
        schoolId: generateForSchoolId,
        studentCount: studentCount,
        customTitle: billTitle,
      );
    }
    return AdminPlanUpsertResult(plan: updated, generatedBill: generated);
  }

  @override
  Future<List<AdminClientNote>> listAdminClientNotes({
    int? schoolId,
    int? guestSchoolId,
    String? followUpStatus,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireMainSuperAdmin(session);
    final normStatus = followUpStatus?.trim().toLowerCase();
    return _clientNotes.where((n) {
      if (schoolId != null && n.schoolId != schoolId) return false;
      if (guestSchoolId != null && n.guestSchoolId != guestSchoolId) {
        return false;
      }
      if (normStatus != null &&
          normStatus.isNotEmpty &&
          n.followUpStatus != normStatus) {
        return false;
      }
      return true;
    }).toList();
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
    await _wait();
    final session = _requireSession();
    _requireMainSuperAdmin(session);
    if (title.trim().isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Client note title is required.',
      );
    }
    final resolvedSid = schoolId ?? guestSchoolId ?? 1;
    final created = AdminClientNote(
      clientNoteId: _nextClientNoteId++,
      guestSchoolId: guestSchoolId ?? resolvedSid,
      schoolId: resolvedSid,
      schoolTitle:
          resolvedSid == 2 ? 'Aya Vidyavihar Campus' : 'Aya Demo Academy',
      title: title.trim(),
      description: description.trim(),
      isReminder:
          isReminder || (reminderDate != null && reminderDate.isNotEmpty),
      reminderDate:
          (reminderDate != null && reminderDate.trim().isNotEmpty)
              ? reminderDate.trim()
              : null,
      followUpStatus: followUpStatus.trim(),
      createdByPrimeId: session.activeContext.primeId ?? 199,
      createdAt: DateTime.now().toUtc().toIso8601String(),
    );
    _clientNotes.insert(0, created);
    return created;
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
    await _wait();
    final session = _requireSession();
    _requireMainSuperAdmin(session);
    final idx = _clientNotes.indexWhere((n) => n.clientNoteId == noteId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Client note not found.',
      );
    }
    final existing = _clientNotes[idx];
    final updated = existing.copyWith(
      title: title?.trim(),
      description: description?.trim(),
      isReminder: isReminder,
      reminderDate: reminderDate?.trim(),
      clearReminderDate: reminderDate != null && reminderDate.trim().isEmpty,
      followUpStatus: followUpStatus?.trim(),
    );
    _clientNotes[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteAdminClientNote(int noteId) async {
    await _wait();
    final session = _requireSession();
    _requireMainSuperAdmin(session);
    _clientNotes.removeWhere((n) => n.clientNoteId == noteId);
  }

  // ---------------------------------------------------------------------------
  // BYO Bharatiya Payment Gateways (Mock)
  // ---------------------------------------------------------------------------

  final Map<int, SchoolPaymentGatewayConfig> _gatewayBySchool =
      <int, SchoolPaymentGatewayConfig>{};
  final Map<String, GatewayOrderStatus> _gatewayOrders =
      <String, GatewayOrderStatus>{};

  static const List<PaymentGatewayProviderSpec>
  _mockProviders = <PaymentGatewayProviderSpec>[
    PaymentGatewayProviderSpec(
      provider: 'razorpay',
      label: 'Razorpay',
      tagline: 'Cards, NetBanking, Wallets & UPI via Razorpay Payment Links',
      setupSteps: <String>[
        'In Razorpay Dashboard: Settings -> API Keys -> copy Key ID and Key Secret.',
        'In Settings -> Webhooks: paste the Auto-Receipt Notification Link and set Webhook Secret.',
      ],
      supportsWhatsappDirectLink: true,
      supportsLivePing: true,
      fields: <PaymentGatewayFieldSpec>[
        PaymentGatewayFieldSpec(
          key: 'key_id',
          label: 'Key ID',
          placeholder: 'rzp_test_... or rzp_live_...',
        ),
        PaymentGatewayFieldSpec(
          key: 'key_secret',
          label: 'Key Secret',
          placeholder: 'Enter Key Secret',
          secret: true,
        ),
        PaymentGatewayFieldSpec(
          key: 'webhook_secret',
          label: 'Webhook Secret',
          placeholder: 'Secret set in Razorpay Webhooks',
          secret: true,
        ),
      ],
    ),
    PaymentGatewayProviderSpec(
      provider: 'cashfree',
      label: 'Cashfree Payments',
      tagline: 'Cards, NetBanking, Wallets & UPI via Cashfree Payment Links',
      supportsWhatsappDirectLink: true,
      supportsLivePing: true,
      fields: <PaymentGatewayFieldSpec>[
        PaymentGatewayFieldSpec(
          key: 'app_id',
          label: 'Client ID (App ID)',
          placeholder: 'TEST... or CF...',
        ),
        PaymentGatewayFieldSpec(
          key: 'secret_key',
          label: 'Client Secret',
          placeholder: 'Enter Client Secret',
          secret: true,
        ),
      ],
    ),
    PaymentGatewayProviderSpec(
      provider: 'phonepe',
      label: 'PhonePe PG',
      tagline: 'UPI, Cards & NetBanking via PhonePe Business PG',
      supportsWhatsappDirectLink: true,
      supportsLivePing: true,
      fields: <PaymentGatewayFieldSpec>[
        PaymentGatewayFieldSpec(
          key: 'api_version',
          label: 'Account Type (v2 = New Account, v1 = Older Salt Key)',
          placeholder: 'v2',
        ),
        PaymentGatewayFieldSpec(
          key: 'client_id',
          label: 'Client ID (v2) / Merchant ID (v1)',
          placeholder: 'Enter Client ID',
        ),
        PaymentGatewayFieldSpec(
          key: 'client_secret',
          label: 'Client Secret (v2) / Salt Key (v1)',
          placeholder: 'Enter Client Secret',
          secret: true,
        ),
      ],
    ),
    PaymentGatewayProviderSpec(
      provider: 'payu',
      label: 'PayU India',
      tagline: 'Cards, NetBanking, Wallets & UPI via PayU Hosted Checkout',
      fields: <PaymentGatewayFieldSpec>[
        PaymentGatewayFieldSpec(
          key: 'merchant_key',
          label: 'Merchant Key',
          placeholder: 'Enter PayU Merchant Key',
        ),
        PaymentGatewayFieldSpec(
          key: 'merchant_salt',
          label: 'Merchant Salt',
          placeholder: 'Enter PayU Salt',
          secret: true,
        ),
      ],
    ),
    PaymentGatewayProviderSpec(
      provider: 'easebuzz',
      label: 'Easebuzz',
      tagline: 'Popular Indian school fee gateway (UPI, Cards, NetBanking)',
      supportsWhatsappDirectLink: true,
      fields: <PaymentGatewayFieldSpec>[
        PaymentGatewayFieldSpec(
          key: 'merchant_key',
          label: 'Merchant Key',
          placeholder: 'Enter Easebuzz Key',
        ),
        PaymentGatewayFieldSpec(
          key: 'merchant_salt',
          label: 'Salt',
          placeholder: 'Enter Easebuzz Salt',
          secret: true,
        ),
      ],
    ),
    PaymentGatewayProviderSpec(
      provider: 'instamojo',
      label: 'Instamojo',
      tagline: 'Simple payment links for Indian schools & coaching',
      requiresDashboardWebhookUrl: false,
      supportsWhatsappDirectLink: true,
      supportsLivePing: true,
      fields: <PaymentGatewayFieldSpec>[
        PaymentGatewayFieldSpec(
          key: 'client_id',
          label: 'Client ID',
          placeholder: 'Enter Client ID',
        ),
        PaymentGatewayFieldSpec(
          key: 'client_secret',
          label: 'Client Secret',
          placeholder: 'Enter Client Secret',
          secret: true,
        ),
        PaymentGatewayFieldSpec(
          key: 'salt',
          label: 'Private Salt',
          placeholder: 'Enter Private Salt',
          secret: true,
        ),
      ],
    ),
    PaymentGatewayProviderSpec(
      provider: 'paytm',
      label: 'Paytm PG',
      tagline: 'Paytm UPI, Wallet, Cards & NetBanking',
      fields: <PaymentGatewayFieldSpec>[
        PaymentGatewayFieldSpec(
          key: 'merchant_id',
          label: 'Merchant ID (MID)',
          placeholder: 'Enter Paytm MID',
        ),
        PaymentGatewayFieldSpec(
          key: 'merchant_key',
          label: 'Merchant Key',
          placeholder: '16-char Merchant Key',
          secret: true,
        ),
        PaymentGatewayFieldSpec(
          key: 'website',
          label: 'Website Name',
          placeholder: 'WEBSTAGING or DEFAULT',
        ),
      ],
    ),
    PaymentGatewayProviderSpec(
      provider: 'ccavenue',
      label: 'CCAvenue',
      tagline: 'Wide Indian bank & NetBanking coverage via CCAvenue',
      requiresDashboardWebhookUrl: false,
      requiresDashboardReturnUrl: true,
      fields: <PaymentGatewayFieldSpec>[
        PaymentGatewayFieldSpec(
          key: 'merchant_id',
          label: 'Merchant ID',
          placeholder: 'Enter Merchant ID',
        ),
        PaymentGatewayFieldSpec(
          key: 'access_code',
          label: 'Access Code',
          placeholder: 'Enter Access Code',
        ),
        PaymentGatewayFieldSpec(
          key: 'working_key',
          label: 'Working Key',
          placeholder: '32-char Working Key',
          secret: true,
        ),
      ],
    ),
    PaymentGatewayProviderSpec(
      provider: 'billdesk',
      label: 'BillDesk',
      tagline: 'Enterprise Indian school & university fee collection',
      supportsWhatsappDirectLink: true,
      fields: <PaymentGatewayFieldSpec>[
        PaymentGatewayFieldSpec(
          key: 'merchant_id',
          label: 'Merchant ID',
          placeholder: 'Enter Merchant ID',
        ),
        PaymentGatewayFieldSpec(
          key: 'client_id',
          label: 'Client ID',
          placeholder: 'Enter Client ID',
        ),
        PaymentGatewayFieldSpec(
          key: 'secret_key',
          label: 'HMAC Secret Key',
          placeholder: 'Enter Secret Key',
          secret: true,
        ),
      ],
    ),
  ];

  @override
  Future<List<PaymentGatewayProviderSpec>> listPaymentGatewayProviders() async {
    await _wait();
    return _mockProviders;
  }

  @override
  Future<SchoolPaymentGatewayConfig> getPaymentGatewayConfig() async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    return _gatewayBySchool[schoolId] ?? const SchoolPaymentGatewayConfig();
  }

  @override
  Future<SchoolPaymentGatewayConfig> updatePaymentGatewayConfig({
    required String provider,
    required String environment,
    required bool isActive,
    Map<String, String> credentials = const <String, String>{},
  }) async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    if (provider == 'none' || provider.trim().isEmpty) {
      const disabled = SchoolPaymentGatewayConfig();
      _gatewayBySchool[schoolId] = disabled;
      return disabled;
    }
    final spec = _mockProviders.firstWhere(
      (p) => p.provider == provider,
      orElse: () => _mockProviders.first,
    );
    final masked = <String, String>{};
    credentials.forEach((k, v) {
      final isSecret = spec.fields.any((f) => f.key == k && f.secret);
      masked[k] =
          isSecret && v.length > 4
              ? '••••••${v.substring(v.length - 4)}'
              : (isSecret ? '••••••' : v);
    });
    final cfg = SchoolPaymentGatewayConfig(
      configured: true,
      isActive: isActive,
      provider: provider,
      providerLabel: spec.label,
      environment: environment,
      connectionStatus: 'configured',
      webhookUrl:
          'https://aya.shamik.app/api/v1/webhooks/payments/$provider/$schoolId/$environment',
      returnUrl:
          'https://aya.shamik.app/api/v1/payments/return/$provider/$schoolId/$environment',
      requiresDashboardWebhookUrl: spec.requiresDashboardWebhookUrl,
      requiresDashboardReturnUrl: spec.requiresDashboardReturnUrl,
      supportsWhatsappDirectLink: spec.supportsWhatsappDirectLink,
      maskedCredentials: masked,
      canParentPayOnline: isActive && environment == 'production',
      canAdminTestOnline: isActive,
    );
    _gatewayBySchool[schoolId] = cfg;
    return cfg;
  }

  @override
  Future<PaymentGatewayTestResult> testPaymentGatewayConfig() async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    final cur = _gatewayBySchool[schoolId];
    if (cur == null || !cur.configured) {
      return const PaymentGatewayTestResult(
        ok: false,
        mode: 'credential_probe',
        connectionStatus: 'error',
        message: 'No payment gateway configured yet.',
      );
    }
    return PaymentGatewayTestResult(
      ok: true,
      mode: 'live_api',
      connectionStatus: 'verified',
      message:
          '${cur.providerLabel} keys verified! Make sure you pasted the Auto-Receipt Notification Link.',
    );
  }

  @override
  Future<GatewayCheckoutSession> createFeeGatewayCheckout(
    int feeStudentId, {
    String? purpose,
  }) async {
    await _wait();
    final session = _requireSession();
    final schoolId = _requireSchoolId(session);
    final cfg =
        _gatewayBySchool[schoolId] ?? const SchoolPaymentGatewayConfig();
    final bill = _studentFees.firstWhere(
      (b) => b.feeStudentId == feeStudentId,
      orElse:
          () =>
              throw const ApiException(
                statusCode: 404,
                code: 'not_found',
                message: 'Fee bill not found.',
              ),
    );
    final orderRef = 'AYAMOCK${feeStudentId}0001';
    _gatewayOrders[orderRef] = GatewayOrderStatus(
      orderRef: orderRef,
      provider: cfg.provider,
      environment: cfg.environment,
      status: 'pending',
      amountInr: bill.totalPayable,
      studentName: bill.studentName,
      feeTitle: bill.feeTitle,
    );
    return GatewayCheckoutSession(
      orderRef: orderRef,
      provider: cfg.provider,
      providerLabel: cfg.providerLabel,
      environment: cfg.environment,
      checkoutUrl: 'https://aya.shamik.app/api/v1/mock-checkout/$orderRef',
      amountInr: bill.totalPayable,
    );
  }

  @override
  Future<GatewayOrderStatus> syncGatewayOrderStatus(
    String orderRef, {
    bool forceSync = false,
  }) async {
    await _wait();
    return _gatewayOrders[orderRef] ??
        GatewayOrderStatus(
          orderRef: orderRef,
          provider: 'razorpay',
          environment: 'sandbox',
          status: 'pending',
          amountInr: 0,
        );
  }

  @override
  Future<List<GatewayOrderStatus>> listGatewayOrders({String? status}) async {
    await _wait();
    return _gatewayOrders.values
        .where((o) => status == null || o.status == status)
        .toList();
  }

  @override
  Future<PublicFeePaymentLink> createPublicFeePaymentLink(
    int feeStudentId,
  ) async {
    await _wait();
    final bill = _studentFees.firstWhere(
      (b) => b.feeStudentId == feeStudentId,
      orElse:
          () =>
              throw const ApiException(
                statusCode: 404,
                code: 'not_found',
                message: 'Fee bill not found.',
              ),
    );
    final url = 'https://aya.shamik.app/api/v1/p/mocktoken$feeStudentId';
    return PublicFeePaymentLink(
      url: url,
      expiresAt: DateTime.now().add(const Duration(days: 7)).toIso8601String(),
      feeStudentId: feeStudentId,
      amountInr: bill.totalPayable,
      whatsappText:
          "Hello! Friendly reminder for ${bill.studentName}'s ${bill.feeTitle} (INR ${bill.totalPayable.toStringAsFixed(2)}). Pay via Direct UPI (Rs 0 fee) or online: $url",
    );
  }

  @override
  Future<Map<String, dynamic>> reconcileGatewaySettlements({
    required String settlementUtr,
    required List<Map<String, dynamic>> items,
  }) async {
    await _wait();
    var matched = 0;
    for (final item in items) {
      final ref = (item['order_ref'] as String?)?.trim() ?? '';
      if (ref.isNotEmpty && _gatewayOrders.containsKey(ref)) {
        matched++;
      }
    }
    return <String, dynamic>{
      'settlement_utr': settlementUtr.trim(),
      'matched_count': matched,
      'unmatched_count': items.length - matched,
    };
  }

  @override
  Future<String> exportSettlementsTallyCsv({String? settlementUtr}) async {
    await _wait();
    return 'VoucherDate,SettlementUTR,Gateway,OrderRef,GatewayPaymentId,ReceiptDocId,StudentName,FeeTitle,GrossFeeINR,ConvenienceFeeINR,GatewayMDRFeeINR,GatewayGSTINR,NetBankCreditINR,ReconciliationStatus\n';
  }
}
