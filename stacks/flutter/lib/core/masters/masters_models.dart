final class MasterValueItem {
  const MasterValueItem({
    required this.id,
    required this.category,
    required this.code,
    required this.label,
    this.sortOrder = 0,
    this.isSystem = false,
    this.isActive = true,
    this.isSchoolOverride = false,
    this.scope = 'global',
  });

  factory MasterValueItem.fromJson(Map<String, dynamic> json) {
    return MasterValueItem(
      id: (json['id'] as num?)?.toInt() ?? 0,
      category: json['category']?.toString() ?? '',
      code: json['code']?.toString() ?? '',
      label: json['label']?.toString() ?? '',
      sortOrder: (json['sort_order'] as num?)?.toInt() ?? 0,
      isSystem: json['is_system'] == true,
      isActive: json['is_active'] != false,
      isSchoolOverride: json['is_school_override'] == true,
      scope: json['scope']?.toString() ?? 'global',
    );
  }

  final int id;
  final String category;
  final String code;
  final String label;
  final int sortOrder;
  final bool isSystem;
  final bool isActive;
  final bool isSchoolOverride;
  final String scope;

  bool get isGlobal => scope == 'global';

  MasterValueItem copyWith({
    int? id,
    String? label,
    int? sortOrder,
    bool? isActive,
    bool? isSchoolOverride,
    String? scope,
  }) {
    return MasterValueItem(
      id: id ?? this.id,
      category: category,
      code: code,
      label: label ?? this.label,
      sortOrder: sortOrder ?? this.sortOrder,
      isSystem: isSystem,
      isActive: isActive ?? this.isActive,
      isSchoolOverride: isSchoolOverride ?? this.isSchoolOverride,
      scope: scope ?? this.scope,
    );
  }
}

final class AcademicYearItem {
  const AcademicYearItem({
    required this.academicYearId,
    required this.schoolId,
    required this.code,
    required this.label,
    required this.startDate,
    required this.endDate,
    required this.status,
    required this.isCurrent,
  });

  factory AcademicYearItem.fromJson(Map<String, dynamic> json) {
    return AcademicYearItem(
      academicYearId: (json['academic_year_id'] as num?)?.toInt() ?? 0,
      schoolId: (json['school_id'] as num?)?.toInt() ?? 0,
      code: json['code']?.toString() ?? '',
      label: json['label']?.toString() ?? '',
      startDate: json['start_date']?.toString() ?? '',
      endDate: json['end_date']?.toString() ?? '',
      status: json['status']?.toString() ?? 'planned',
      isCurrent: json['is_current'] == true,
    );
  }

  final int academicYearId;
  final int schoolId;
  final String code;
  final String label;
  final String startDate;
  final String endDate;
  final String status;
  final bool isCurrent;

  AcademicYearItem copyWith({String? label, String? status, bool? isCurrent}) {
    return AcademicYearItem(
      academicYearId: academicYearId,
      schoolId: schoolId,
      code: code,
      label: label ?? this.label,
      startDate: startDate,
      endDate: endDate,
      status: status ?? this.status,
      isCurrent: isCurrent ?? this.isCurrent,
    );
  }
}

final class FeeHeadItem {
  const FeeHeadItem({
    required this.feeHeadId,
    required this.schoolId,
    required this.code,
    required this.name,
    required this.defaultAmount,
    required this.taxRate,
    this.taxTitle,
    required this.frequency,
    this.isOptional = false,
    this.isActive = true,
  });

  factory FeeHeadItem.fromJson(Map<String, dynamic> json) {
    return FeeHeadItem(
      feeHeadId: (json['fee_head_id'] as num?)?.toInt() ?? 0,
      schoolId: (json['school_id'] as num?)?.toInt() ?? 0,
      code: json['code']?.toString() ?? '',
      name: json['name']?.toString() ?? '',
      defaultAmount: (json['default_amount'] as num?)?.toDouble() ?? 0,
      taxRate: (json['tax_rate'] as num?)?.toDouble() ?? 0,
      taxTitle: json['tax_title']?.toString(),
      frequency: json['frequency']?.toString() ?? 'term',
      isOptional: json['is_optional'] == true,
      isActive: json['is_active'] != false,
    );
  }

  final int feeHeadId;
  final int schoolId;
  final String code;
  final String name;
  final double defaultAmount;
  final double taxRate;
  final String? taxTitle;
  final String frequency;
  final bool isOptional;
  final bool isActive;

  FeeHeadItem copyWith({String? name, double? defaultAmount, bool? isActive}) {
    return FeeHeadItem(
      feeHeadId: feeHeadId,
      schoolId: schoolId,
      code: code,
      name: name ?? this.name,
      defaultAmount: defaultAmount ?? this.defaultAmount,
      taxRate: taxRate,
      taxTitle: taxTitle,
      frequency: frequency,
      isOptional: isOptional,
      isActive: isActive ?? this.isActive,
    );
  }
}
