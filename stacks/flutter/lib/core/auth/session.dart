import 'package:aya_ui/aya_ui.dart';

/// All 11 Aya role experiences (`ADR-P02`) with fail-closed resolution.
enum AyaRole {
  juniorKids('junior_kids', 'Young Kids'),
  student('student', 'Student'),
  guardian('guardian', 'Parent'),
  teacher('teacher', 'Educator'),
  staff('staff', 'Office Staff'),
  principal('principal', 'Leadership'),
  schoolAdmin('school_admin', 'School Admin'),
  trustee('trustee', 'Governance'),
  exStudent('ex_student', 'Alumni'),
  guest('guest', 'Explorer'),
  mainAdmin('main_admin', 'Platform Admin'),
  unknown('unknown', 'Unrecognized Role');

  const AyaRole(this.wireValue, this.displayLabel);

  final String wireValue;
  final String displayLabel;

  bool get isKnown => this != AyaRole.unknown;

  bool get canWriteAcademic =>
      this == AyaRole.teacher ||
      this == AyaRole.principal ||
      this == AyaRole.schoolAdmin ||
      this == AyaRole.mainAdmin;

  bool get isAdminOrPrincipal =>
      this == AyaRole.principal ||
      this == AyaRole.schoolAdmin ||
      this == AyaRole.mainAdmin;

  bool get isBackOfficeOrAdmin => isAdminOrPrincipal || this == AyaRole.staff;

  bool get isReadAuditGovernance => this == AyaRole.trustee;

  bool get isStudentOrGuardian =>
      this == AyaRole.juniorKids ||
      this == AyaRole.student ||
      this == AyaRole.guardian;

  AyaRoleThemeId get themeId =>
      AyaRoleThemeId.tryFromRoleKey(wireValue) ?? AyaRoleThemeId.guest;

  /// Fail-closed parser covering all 27 legacy `USER_SUB_ACCOUNT_TYPE` strings
  /// plus canonical snake_case wire values. Returns `null` for unknown/empty values.
  static AyaRole? tryFromWire(String? value) {
    final normalized = (value ?? '').trim().toLowerCase().replaceAll(
      RegExp(r'[\s_-]+'),
      '',
    );
    return switch (normalized) {
      'malestudentjr' ||
      'femalestudentjr' ||
      'juniorkids' ||
      'mainkids' ||
      'kids' => AyaRole.juniorKids,
      'student' ||
      'malestudent' ||
      'femalestudent' ||
      'malestudentsr' ||
      'femalestudentsr' ||
      'seniorstudent' => AyaRole.student,
      'teacher' || 'teachertypea' || 'teachertypeb' => AyaRole.teacher,
      'guardian' ||
      'parent' ||
      'guardiantypea' ||
      'guardiantypeb' ||
      'guardiantypec' => AyaRole.guardian,
      'staff' ||
      'stafftypea' ||
      'stafftypeb' ||
      'stafftypec' ||
      'stafftyped' => AyaRole.staff,
      'principal' => AyaRole.principal,
      'schooladmin' || 'admin' => AyaRole.schoolAdmin,
      'trustee' => AyaRole.trustee,
      'exstudent' ||
      'exstudentmale' ||
      'exstudentfemale' ||
      'alumni' => AyaRole.exStudent,
      'guest' => AyaRole.guest,
      'main' || 'mainadmin' || 'superadmin' => AyaRole.mainAdmin,
      _ => null,
    };
  }

  /// Parses [value] failing closed to [AyaRole.unknown] (never `student` or `teacher`).
  static AyaRole fromWire(String? value) =>
      tryFromWire(value) ?? AyaRole.unknown;
}

final class UserSummary {
  const UserSummary({
    required this.userId,
    required this.name,
    required this.email,
    this.phone = '',
    this.userBlocked = false,
    this.userBlockedMessage,
    this.schoolContact,
  });

  final int userId;
  final String name;
  final String email;
  final String phone;
  final bool userBlocked;
  final String? userBlockedMessage;
  final String? schoolContact;

  factory UserSummary.fromJson(Map<String, dynamic> json) {
    final rawName = (json['name'] as String?)?.trim() ?? '';
    final rawEmail = (json['email'] as String?)?.trim() ?? '';
    final rawPhone = (json['phone'] as String?)?.trim() ?? '';
    return UserSummary(
      userId: _readInt(json['user_id']),
      name:
          rawName.isNotEmpty
              ? rawName
              : (rawEmail.isNotEmpty ? rawEmail : 'Aya User'),
      email: rawEmail,
      phone: rawPhone,
      userBlocked: json['user_blocked'] == true || json['user_blocked'] == 1,
      userBlockedMessage: _readNullableString(json['user_blocked_message']),
      schoolContact: _readNullableString(json['school_contact']),
    );
  }
}

final class SchoolMembership {
  const SchoolMembership({
    required this.schoolId,
    required this.schoolName,
    required this.primeId,
    required this.roles,
    this.defaultRole,
    this.subRoles = const <AyaRole, String>{},
    this.defaultSubRole,
    this.departmentScope,
  });

  final int schoolId;
  final String schoolName;
  final int primeId;
  final List<AyaRole> roles;
  final AyaRole? defaultRole;
  final Map<AyaRole, String> subRoles;
  final String? defaultSubRole;
  final String? departmentScope;

  String? subRoleFor(AyaRole role) => subRoles[role];

  factory SchoolMembership.fromJson(Map<String, dynamic> json) {
    final rawRoles = json['roles'] as List<dynamic>? ?? const <dynamic>[];
    final roles = <AyaRole>[
      for (final raw in rawRoles) AyaRole.fromWire(raw as String?),
    ];
    if (roles.isEmpty && json['role'] is String) {
      roles.add(AyaRole.fromWire(json['role'] as String?));
    }
    final rawSubRoles = json['sub_roles'];
    final parsedSubRoles = <AyaRole, String>{};
    if (rawSubRoles is Map) {
      for (final entry in rawSubRoles.entries) {
        final roleKey = AyaRole.fromWire(entry.key?.toString());
        final val = entry.value?.toString().trim() ?? '';
        if (val.isNotEmpty) {
          parsedSubRoles[roleKey] = val;
        }
      }
    }
    final rawDefault = json['default_role'] as String?;
    return SchoolMembership(
      schoolId: _readInt(json['school_id']),
      schoolName: (json['school_name'] as String?) ?? 'School',
      primeId: _readInt(json['prime_id']),
      roles: roles,
      defaultRole:
          rawDefault == null || rawDefault.isEmpty
              ? null
              : AyaRole.fromWire(rawDefault),
      subRoles: parsedSubRoles,
      defaultSubRole: (json['default_sub_role'] as String?)?.trim(),
      departmentScope: (json['department_scope'] as String?)?.trim(),
    );
  }
}

final class ChildSummary {
  const ChildSummary({
    required this.studentId,
    required this.fullName,
    this.guardianId = 0,
    this.schoolId = 0,
    this.schoolClassId = 0,
    this.schoolDivId,
    this.className = '',
    this.divName = '',
    this.rollNumber,
    this.guardianOnePhone,
    this.guardianTwoPhone,
  });

  final int studentId;
  final String fullName;
  final int guardianId;
  final int schoolId;
  final int schoolClassId;
  final int? schoolDivId;
  final String className;
  final String divName;
  final int? rollNumber;
  final String? guardianOnePhone;
  final String? guardianTwoPhone;

  String get subtitle {
    final parts = [
      if (className.isNotEmpty) className,
      if (divName.isNotEmpty) divName,
    ];
    return parts.join(' • ');
  }

  factory ChildSummary.fromJson(Map<String, dynamic> json) {
    final rawDiv = json['school_div_id'];
    final rawRoll = json['roll_number'];
    return ChildSummary(
      studentId: _readInt(json['student_id']),
      fullName:
          (json['full_name'] as String?) ??
          (json['name'] as String?) ??
          (json['student_name'] as String?) ??
          'Student',
      guardianId: _readInt(json['guardian_id']),
      schoolId: _readInt(json['school_id']),
      schoolClassId: _readInt(json['school_class_id']),
      schoolDivId: rawDiv == null ? null : _readInt(rawDiv),
      className: (json['class_name'] as String?) ?? '',
      divName:
          (json['div_name'] as String?) ??
          (json['division_name'] as String?) ??
          '',
      rollNumber: rawRoll == null ? null : _readInt(rawRoll),
      guardianOnePhone: _readNullableString(json['guardian_one_phone']),
      guardianTwoPhone: _readNullableString(json['guardian_two_phone']),
    );
  }
}

final class ActiveContext {
  const ActiveContext({
    this.schoolId,
    this.primeId,
    required this.role,
    this.subRole,
    this.departmentScope,
    this.schoolName = '',
    this.studentId,
    this.studentName,
  });

  final int? schoolId;
  final int? primeId;
  final AyaRole role;
  final String? subRole;
  final String? departmentScope;
  final String schoolName;
  final int? studentId;
  final String? studentName;

  bool get hasSchool =>
      (schoolId != null && schoolId! > 0) ||
      role == AyaRole.guest ||
      role == AyaRole.mainAdmin;

  bool get isJuniorKids =>
      role == AyaRole.juniorKids ||
      (subRole ?? '').toLowerCase() == 'junior_kids';

  AyaRoleThemeId get roleThemeId =>
      isJuniorKids ? AyaRoleThemeId.juniorKids : role.themeId;

  AyaStaffDepartment? get staffDepartment =>
      AyaStaffDepartment.fromRbacScope(departmentScope) ??
      switch ((subRole ?? '').toLowerCase()) {
        'staff_type_a' => AyaStaffDepartment.registrar,
        'staff_type_b' => AyaStaffDepartment.hrConfidential,
        'staff_type_c' => AyaStaffDepartment.accountsFinance,
        'staff_type_d' => AyaStaffDepartment.transportCompliance,
        _ => null,
      };

  String get roleBadgeLabel {
    final dept = staffDepartment;
    if (role == AyaRole.staff && dept != null) {
      return 'Staff • ${dept.label}';
    }
    final normalizedSub = (subRole ?? '').toLowerCase();
    if (role == AyaRole.teacher) {
      if (normalizedSub == 'teacher_type_a') return 'Class Teacher';
      if (normalizedSub == 'teacher_type_b') return 'Subject Teacher';
    }
    return role.displayLabel;
  }

  factory ActiveContext.fromJson(
    Map<String, dynamic> json, {
    String fallbackSchoolName = '',
    String? fallbackStudentName,
  }) {
    final rawSchoolId = _readNullablePositiveInt(
      json['school_id'] ?? json['active_school_id'],
    );
    final rawPrimeId = _readNullablePositiveInt(
      json['prime_id'] ?? json['active_prime_id'],
    );
    final rawStudentId = _readNullablePositiveInt(
      json['student_id'] ?? json['active_student_id'],
    );
    final rawSubRole =
        ((json['sub_role'] ?? json['active_sub_role']) as String?)?.trim();
    final rawDept = (json['department_scope'] as String?)?.trim();
    return ActiveContext(
      schoolId: rawSchoolId,
      primeId: rawPrimeId,
      role: AyaRole.fromWire((json['role'] ?? json['active_role']) as String?),
      subRole:
          (rawSubRole != null && rawSubRole.isNotEmpty) ? rawSubRole : null,
      departmentScope: (rawDept != null && rawDept.isNotEmpty) ? rawDept : null,
      schoolName: (json['school_name'] as String?) ?? fallbackSchoolName,
      studentId: rawStudentId,
      studentName: (json['student_name'] as String?) ?? fallbackStudentName,
    );
  }

  ActiveContext copyWith({
    int? schoolId,
    int? primeId,
    AyaRole? role,
    String? subRole,
    String? departmentScope,
    String? schoolName,
    int? studentId,
    String? studentName,
    bool clearStudent = false,
  }) {
    return ActiveContext(
      schoolId: schoolId ?? this.schoolId,
      primeId: primeId ?? this.primeId,
      role: role ?? this.role,
      subRole: subRole ?? this.subRole,
      departmentScope: departmentScope ?? this.departmentScope,
      schoolName: schoolName ?? this.schoolName,
      studentId: clearStudent ? null : (studentId ?? this.studentId),
      studentName: clearStudent ? null : (studentName ?? this.studentName),
    );
  }
}

final class Session {
  const Session({
    required this.user,
    required this.activeContext,
    required this.memberships,
    this.linkedChildren = const <ChildSummary>[],
    this.expiresAt = '',
    this.userBlocked = false,
    this.userBlockedMessage,
    this.schoolContact,
    this.isSamplePersona = false,
  });

  final UserSummary user;
  final ActiveContext activeContext;
  final List<SchoolMembership> memberships;
  final List<ChildSummary> linkedChildren;
  final String expiresAt;
  final bool userBlocked;
  final String? userBlockedMessage;
  final String? schoolContact;
  final bool isSamplePersona;

  bool get isUserBlocked => userBlocked || user.userBlocked;

  String? get resolvedBlockedMessage =>
      userBlockedMessage ?? user.userBlockedMessage;

  String? get resolvedSchoolContact => schoolContact ?? user.schoolContact;

  String get activeSchoolName {
    if (activeContext.role == AyaRole.guest) return 'Aya School Explorer';
    if (activeContext.role == AyaRole.mainAdmin &&
        (activeContext.schoolId == null || activeContext.schoolId! <= 0)) {
      return 'Aya Founder Console';
    }
    if (activeContext.schoolId == null || activeContext.schoolId! <= 0) {
      return 'Aya';
    }
    if (activeContext.schoolName.isNotEmpty) return activeContext.schoolName;
    for (final membership in memberships) {
      if (membership.schoolId == activeContext.schoolId) {
        return membership.schoolName;
      }
    }
    return 'Aya';
  }

  String? get activeStudentName {
    if (activeContext.studentName != null &&
        activeContext.studentName!.isNotEmpty) {
      return activeContext.studentName;
    }
    final child = activeChild;
    if (child != null) return child.fullName;
    if (activeContext.role == AyaRole.student ||
        activeContext.role == AyaRole.juniorKids) {
      return user.name;
    }
    return null;
  }

  Session copyWith({
    UserSummary? user,
    ActiveContext? activeContext,
    List<SchoolMembership>? memberships,
    List<ChildSummary>? linkedChildren,
    String? expiresAt,
    bool? userBlocked,
    String? userBlockedMessage,
    String? schoolContact,
    bool? isSamplePersona,
  }) {
    return Session(
      user: user ?? this.user,
      activeContext: activeContext ?? this.activeContext,
      memberships: memberships ?? this.memberships,
      linkedChildren: linkedChildren ?? this.linkedChildren,
      expiresAt: expiresAt ?? this.expiresAt,
      userBlocked: userBlocked ?? this.userBlocked,
      userBlockedMessage: userBlockedMessage ?? this.userBlockedMessage,
      schoolContact: schoolContact ?? this.schoolContact,
      isSamplePersona: isSamplePersona ?? this.isSamplePersona,
    );
  }

  ChildSummary? get activeChild {
    final targetId = activeContext.studentId;
    if (targetId == null) return null;
    for (final child in linkedChildren) {
      if (child.studentId == targetId) return child;
    }
    return null;
  }
}

int _readInt(Object? raw) {
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim()) ?? 0;
  return 0;
}

int? _readNullablePositiveInt(Object? raw) {
  if (raw == null) return null;
  final parsed = _readInt(raw);
  return parsed > 0 ? parsed : null;
}

String? _readNullableString(Object? raw) {
  if (raw is! String) return null;
  final trimmed = raw.trim();
  return trimmed.isEmpty ? null : trimmed;
}
