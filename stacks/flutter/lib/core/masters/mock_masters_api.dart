import 'masters_api.dart';
import 'masters_models.dart';

final class MockMastersApi implements MastersApi {
  MockMastersApi() {
    _values.addAll(<MasterValueItem>[
      const MasterValueItem(
        id: 1,
        category: 'leave_type',
        code: 'sick',
        label: 'Sick Leave',
        sortOrder: 10,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 2,
        category: 'leave_type',
        code: 'casual',
        label: 'Casual Leave',
        sortOrder: 20,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 3,
        category: 'payment_mode',
        code: 'upi',
        label: 'UPI / QR',
        sortOrder: 10,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 4,
        category: 'payment_mode',
        code: 'bank_transfer',
        label: 'Bank Transfer (NEFT/RTGS)',
        sortOrder: 20,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 5,
        category: 'dms_category',
        code: 'certificate',
        label: 'Certificates & TCs',
        sortOrder: 10,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 6,
        category: 'dms_category',
        code: 'general',
        label: 'General',
        sortOrder: 5,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 7,
        category: 'dms_category',
        code: 'identity',
        label: 'Identity & Admission',
        sortOrder: 15,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 8,
        category: 'dms_category',
        code: 'academic',
        label: 'Academic Records',
        sortOrder: 20,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 9,
        category: 'dms_category',
        code: 'finance',
        label: 'Fees & Accounts',
        sortOrder: 25,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 10,
        category: 'dms_category',
        code: 'hr',
        label: 'Staff & HR',
        sortOrder: 30,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 11,
        category: 'dms_category',
        code: 'compliance',
        label: 'Compliance & Fleet',
        sortOrder: 35,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 12,
        category: 'cashflow_category',
        code: 'vendor_invoice',
        label: 'Vendor Invoice',
        sortOrder: 10,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 13,
        category: 'cashflow_category',
        code: 'tuition_fee',
        label: 'Tuition Fee',
        sortOrder: 20,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 14,
        category: 'cashflow_category',
        code: 'payroll',
        label: 'Payroll',
        sortOrder: 30,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 15,
        category: 'cashflow_category',
        code: 'utilities',
        label: 'Utilities',
        sortOrder: 40,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 16,
        category: 'cashflow_category',
        code: 'petty_cash',
        label: 'Petty Cash',
        sortOrder: 50,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 17,
        category: 'enquiry_source',
        code: 'walk_in',
        label: 'Walk-in',
        sortOrder: 10,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 18,
        category: 'enquiry_source',
        code: 'website',
        label: 'Website',
        sortOrder: 20,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 19,
        category: 'enquiry_source',
        code: 'referral',
        label: 'Parent Referral',
        sortOrder: 30,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 20,
        category: 'enquiry_source',
        code: 'phone',
        label: 'Phone Call',
        sortOrder: 40,
        isSystem: true,
      ),
      const MasterValueItem(
        id: 21,
        category: 'enquiry_source',
        code: 'social',
        label: 'Social Media',
        sortOrder: 50,
        isSystem: true,
      ),
    ]);

    _academicYears.addAll(<AcademicYearItem>[
      const AcademicYearItem(
        academicYearId: 1,
        schoolId: 1,
        code: '2025-26',
        label: 'Academic Year 2025–26',
        startDate: '2025-06-01',
        endDate: '2026-04-30',
        status: 'closed',
        isCurrent: false,
      ),
      const AcademicYearItem(
        academicYearId: 2,
        schoolId: 1,
        code: '2026-27',
        label: 'Academic Year 2026–27',
        startDate: '2026-06-01',
        endDate: '2027-04-30',
        status: 'active',
        isCurrent: true,
      ),
    ]);

    _feeHeads.addAll(<FeeHeadItem>[
      const FeeHeadItem(
        feeHeadId: 1,
        schoolId: 1,
        code: 'tuition',
        name: 'Tuition Fee',
        defaultAmount: 4500,
        taxRate: 0,
        frequency: 'term',
      ),
      const FeeHeadItem(
        feeHeadId: 2,
        schoolId: 1,
        code: 'transport',
        name: 'School Bus Transport',
        defaultAmount: 1800,
        taxRate: 0,
        frequency: 'monthly',
        isOptional: true,
      ),
    ]);
  }

  final List<MasterValueItem> _values = <MasterValueItem>[];
  final List<AcademicYearItem> _academicYears = <AcademicYearItem>[];
  final List<FeeHeadItem> _feeHeads = <FeeHeadItem>[];
  int _nextId = 100;

  @override
  Future<Map<String, List<MasterValueItem>>> listMasters({
    List<String> categories = const <String>[],
    bool includeInactive = false,
  }) async {
    final grouped = <String, Map<String, MasterValueItem>>{};
    for (final item in _values) {
      if (categories.isNotEmpty && !categories.contains(item.category)) {
        continue;
      }
      final catMap = grouped.putIfAbsent(
        item.category,
        () => <String, MasterValueItem>{},
      );
      final existing = catMap[item.code];
      if (existing == null || item.scope == 'school') {
        catMap[item.code] = item;
      }
    }

    final result = <String, List<MasterValueItem>>{};
    grouped.forEach((cat, byCode) {
      final list = byCode.values
          .where((v) => includeInactive || v.isActive)
          .toList(growable: false)
        ..sort((a, b) => a.sortOrder.compareTo(b.sortOrder));
      result[cat] = list;
    });
    return result;
  }

  @override
  Future<MasterValueItem> upsertMasterValue({
    required String category,
    required String code,
    required String label,
    int sortOrder = 0,
    bool isActive = true,
  }) async {
    final hasGlobal = _values.any(
      (v) => v.category == category && v.code == code && v.scope == 'global',
    );
    _values.removeWhere(
      (v) => v.category == category && v.code == code && v.scope == 'school',
    );
    final created = MasterValueItem(
      id: _nextId++,
      category: category,
      code: code,
      label: label,
      sortOrder: sortOrder,
      isSystem: false,
      isActive: isActive,
      isSchoolOverride: hasGlobal,
      scope: 'school',
    );
    _values.add(created);
    return created;
  }

  @override
  Future<String> deleteMasterValue({
    required String category,
    required int id,
  }) async {
    final idx = _values.indexWhere((v) => v.category == category && v.id == id);
    if (idx < 0) return 'deactivated';
    final target = _values[idx];
    if (target.isSchoolOverride) {
      _values.removeAt(idx);
      return 'reverted_to_global';
    }
    _values[idx] = target.copyWith(isActive: false);
    return 'deactivated';
  }

  @override
  Future<List<AcademicYearItem>> listAcademicYears() async =>
      List<AcademicYearItem>.unmodifiable(_academicYears);

  @override
  Future<AcademicYearItem> createAcademicYear({
    required String code,
    required String label,
    required String startDate,
    required String endDate,
  }) async {
    final created = AcademicYearItem(
      academicYearId: _nextId++,
      schoolId: 1,
      code: code,
      label: label,
      startDate: startDate,
      endDate: endDate,
      status: 'planned',
      isCurrent: false,
    );
    _academicYears.add(created);
    return created;
  }

  @override
  Future<AcademicYearItem> activateAcademicYear(int id) async {
    AcademicYearItem? activated;
    for (var i = 0; i < _academicYears.length; i++) {
      final y = _academicYears[i];
      if (y.academicYearId == id) {
        final next = y.copyWith(isCurrent: true, status: 'active');
        _academicYears[i] = next;
        activated = next;
      } else if (y.isCurrent) {
        _academicYears[i] = y.copyWith(isCurrent: false);
      }
    }
    return activated ?? _academicYears.first;
  }

  @override
  Future<List<FeeHeadItem>> listFeeHeads({
    bool includeInactive = false,
  }) async => _feeHeads
      .where((h) => includeInactive || h.isActive)
      .toList(growable: false);

  @override
  Future<FeeHeadItem> createFeeHead({
    required String code,
    required String name,
    required double defaultAmount,
    double taxRate = 0,
    String frequency = 'term',
    bool isOptional = false,
  }) async {
    final created = FeeHeadItem(
      feeHeadId: _nextId++,
      schoolId: 1,
      code: code,
      name: name,
      defaultAmount: defaultAmount,
      taxRate: taxRate,
      frequency: frequency,
      isOptional: isOptional,
    );
    _feeHeads.add(created);
    return created;
  }

  @override
  Future<FeeHeadItem> updateFeeHead({
    required int id,
    String? name,
    double? defaultAmount,
    bool? isActive,
  }) async {
    final idx = _feeHeads.indexWhere((h) => h.feeHeadId == id);
    final updated = _feeHeads[idx].copyWith(
      name: name,
      defaultAmount: defaultAmount,
      isActive: isActive,
    );
    _feeHeads[idx] = updated;
    return updated;
  }
}
