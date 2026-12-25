import 'dart:typed_data';

import 'package:aya_ui/aya_ui.dart';

import '../auth/session.dart';

enum DmsVisibilityScope {
  school('school', 'Whole School'),
  staff('staff', 'Staff Only'),
  classLevel('class', 'Class'),
  division('division', 'Division'),
  student('student', 'Student'),
  guardian('guardian', 'Guardian'),
  privateScope('private', 'Private'),
  admissionsOffice('admissions_office', 'Registrar & Admissions'),
  hrConfidential('hr_confidential', 'HR Confidential'),
  accountsFinance('accounts_finance', 'Accounts & Finance'),
  operationsCompliance('operations_compliance', 'Transport & Compliance'),
  examConfidential('exam_confidential', 'Exam Cell');

  const DmsVisibilityScope(this.wireValue, this.label);

  final String wireValue;
  final String label;

  bool get isDepartmentScope =>
      this == DmsVisibilityScope.admissionsOffice ||
      this == DmsVisibilityScope.hrConfidential ||
      this == DmsVisibilityScope.accountsFinance ||
      this == DmsVisibilityScope.operationsCompliance ||
      this == DmsVisibilityScope.examConfidential;

  AyaStaffDepartment? get staffDepartment =>
      AyaStaffDepartment.fromRbacScope(wireValue);

  static const List<DmsVisibilityScope> departmentScopes = <DmsVisibilityScope>[
    DmsVisibilityScope.admissionsOffice,
    DmsVisibilityScope.hrConfidential,
    DmsVisibilityScope.accountsFinance,
    DmsVisibilityScope.operationsCompliance,
    DmsVisibilityScope.examConfidential,
  ];

  static DmsVisibilityScope fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final v in DmsVisibilityScope.values) {
      if (v.wireValue == normalized) return v;
    }
    return DmsVisibilityScope.school;
  }
}

enum DmsEntityType {
  school('school', 'School'),
  classLevel('class', 'Class'),
  division('division', 'Division'),
  student('student', 'Student'),
  staff('staff', 'Staff'),
  notice('notice', 'Notice'),
  assignment('assignment', 'Assignment'),
  fee('fee', 'Fee'),
  exam('exam', 'Exam'),
  cashFlow('cash_flow', 'Cash Flow'),
  schoolBus('school_bus', 'School Bus'),
  leave('leave', 'Leave'),
  enquiry('enquiry', 'Enquiry'),
  application('application', 'Application'),
  gallery('gallery', 'Gallery');

  const DmsEntityType(this.wireValue, this.label);

  final String wireValue;
  final String label;

  static DmsEntityType fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final v in DmsEntityType.values) {
      if (v.wireValue == normalized) return v;
    }
    return DmsEntityType.school;
  }
}

enum DmsVerificationStatus {
  notRequired('not_required', 'Not Required'),
  pendingReview('pending_review', 'Pending Review'),
  verified('verified', 'Verified'),
  rejected('rejected', 'Rejected');

  const DmsVerificationStatus(this.wireValue, this.label);

  final String wireValue;
  final String label;

  static DmsVerificationStatus fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final status in DmsVerificationStatus.values) {
      if (status.wireValue == normalized) return status;
    }
    return DmsVerificationStatus.notRequired;
  }
}

/// Shared DMS 2.0 RBAC policy aligned with `DmsService.php` Pillar 3.
abstract final class DmsRbacPolicy {
  static bool canWriteDms(ActiveContext? context) {
    if (context == null) return false;
    final role = context.role;
    if (role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin ||
        role == AyaRole.teacher) {
      return true;
    }
    return role == AyaRole.staff &&
        resolveEffectiveStaffDepartment(context) != null;
  }

  static bool isBackOfficeOrAdmin(
    ActiveContext? context, {
    bool allowTrusteeReadAudit = false,
  }) {
    if (context == null) return false;
    final role = context.role;
    if (role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin) {
      return true;
    }
    if (role == AyaRole.staff &&
        resolveEffectiveStaffDepartment(context) != null) {
      return true;
    }
    if (allowTrusteeReadAudit && role == AyaRole.trustee) {
      return true;
    }
    return false;
  }

  static AyaStaffDepartment? resolveEffectiveStaffDepartment(
    ActiveContext context,
  ) {
    return context.staffDepartment;
  }

  static bool canManageAdmissionsCustody(ActiveContext? context) {
    if (context == null) return false;
    if (context.role.isAdminOrPrincipal) return true;
    return context.role == AyaRole.staff &&
        resolveEffectiveStaffDepartment(context) ==
            AyaStaffDepartment.registrar;
  }

  static bool canManageDispatch(ActiveContext? context) {
    if (context == null) return false;
    if (context.role.isAdminOrPrincipal) return true;
    final dept = resolveEffectiveStaffDepartment(context);
    return context.role == AyaRole.staff &&
        (dept == AyaStaffDepartment.registrar ||
            dept == AyaStaffDepartment.hrConfidential ||
            dept == AyaStaffDepartment.accountsFinance ||
            dept == AyaStaffDepartment.transportCompliance);
  }

  static bool canManageComplianceRadar(ActiveContext? context) {
    if (context == null) return false;
    if (context.role.isAdminOrPrincipal) return true;
    final dept = resolveEffectiveStaffDepartment(context);
    return context.role == AyaRole.staff &&
        (dept == AyaStaffDepartment.transportCompliance ||
            dept == AyaStaffDepartment.hrConfidential ||
            dept == AyaStaffDepartment.registrar);
  }

  static bool canAccessScope(ActiveContext? context, DmsVisibilityScope scope) {
    if (context == null) return false;
    final role = context.role;
    if (role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin ||
        role == AyaRole.trustee) {
      return true;
    }
    if (scope == DmsVisibilityScope.privateScope) {
      return true;
    }
    if (role == AyaRole.staff) {
      final dept = resolveEffectiveStaffDepartment(context);
      if (dept == null) return false;
      final allowed = switch (dept) {
        AyaStaffDepartment.registrar => const <DmsVisibilityScope>[
          DmsVisibilityScope.school,
          DmsVisibilityScope.staff,
          DmsVisibilityScope.classLevel,
          DmsVisibilityScope.division,
          DmsVisibilityScope.student,
          DmsVisibilityScope.guardian,
          DmsVisibilityScope.admissionsOffice,
        ],
        AyaStaffDepartment.hrConfidential => const <DmsVisibilityScope>[
          DmsVisibilityScope.school,
          DmsVisibilityScope.staff,
          DmsVisibilityScope.hrConfidential,
        ],
        AyaStaffDepartment.accountsFinance => const <DmsVisibilityScope>[
          DmsVisibilityScope.school,
          DmsVisibilityScope.staff,
          DmsVisibilityScope.accountsFinance,
        ],
        AyaStaffDepartment.transportCompliance => const <DmsVisibilityScope>[
          DmsVisibilityScope.school,
          DmsVisibilityScope.staff,
          DmsVisibilityScope.operationsCompliance,
        ],
        AyaStaffDepartment.examCell => const <DmsVisibilityScope>[
          DmsVisibilityScope.school,
          DmsVisibilityScope.staff,
          DmsVisibilityScope.examConfidential,
        ],
      };
      return allowed.contains(scope);
    }
    if (role == AyaRole.teacher) {
      return const <DmsVisibilityScope>[
        DmsVisibilityScope.school,
        DmsVisibilityScope.staff,
        DmsVisibilityScope.classLevel,
        DmsVisibilityScope.division,
        DmsVisibilityScope.student,
        DmsVisibilityScope.guardian,
      ].contains(scope);
    }
    return const <DmsVisibilityScope>[
      DmsVisibilityScope.school,
      DmsVisibilityScope.classLevel,
      DmsVisibilityScope.division,
      DmsVisibilityScope.student,
      DmsVisibilityScope.guardian,
    ].contains(scope);
  }

  static List<DmsVisibilityScope> permittedVisibilityScopes(
    ActiveContext? context,
  ) {
    if (context == null) return const <DmsVisibilityScope>[];
    return <DmsVisibilityScope>[
      for (final scope in DmsVisibilityScope.values)
        if (canAccessScope(context, scope)) scope,
    ];
  }

  static List<AyaStaffDepartment> permittedDepartmentPills(
    ActiveContext? context,
  ) {
    if (context == null) return const <AyaStaffDepartment>[];
    final role = context.role;
    if (role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin ||
        role == AyaRole.trustee) {
      return AyaStaffDepartment.values;
    }
    if (role == AyaRole.staff) {
      final dept = resolveEffectiveStaffDepartment(context);
      if (dept == null) return const <AyaStaffDepartment>[];
      return <AyaStaffDepartment>[dept];
    }
    return const <AyaStaffDepartment>[];
  }

  static DmsVisibilityScope defaultUploadScope(ActiveContext? context) {
    if (context == null) return DmsVisibilityScope.school;
    if (context.role == AyaRole.staff) {
      final dept = resolveEffectiveStaffDepartment(context);
      if (dept == null) return DmsVisibilityScope.privateScope;
      return DmsVisibilityScope.fromWire(dept.rbacScope);
    }
    return DmsVisibilityScope.school;
  }

  static List<DmsOfficialTemplate> permittedTemplates(ActiveContext? context) {
    if (!isBackOfficeOrAdmin(context)) return const <DmsOfficialTemplate>[];
    return <DmsOfficialTemplate>[
      for (final tpl in DmsOfficialTemplate.values)
        if (canAccessScope(context, tpl.departmentScope)) tpl,
    ];
  }
}

final class DmsFolderBreadcrumb {
  const DmsFolderBreadcrumb({required this.folderId, required this.name});

  final int folderId;
  final String name;

  factory DmsFolderBreadcrumb.fromJson(Map<String, dynamic> json) {
    return DmsFolderBreadcrumb(
      folderId: _readInt(json['folder_id']),
      name: (json['name'] as String?) ?? 'Folder',
    );
  }
}

final class DmsFolder {
  const DmsFolder({
    required this.folderId,
    required this.schoolId,
    this.parentFolderId,
    this.schoolClassId,
    this.schoolDivId,
    required this.name,
    required this.category,
    required this.visibilityScope,
    required this.createdByPrimeId,
    this.depth = 0,
    this.path = '',
    this.breadcrumbs = const <DmsFolderBreadcrumb>[],
    this.childCount = 0,
    this.children = const <DmsFolder>[],
    this.createdAt = '',
    this.updatedAt = '',
  });

  final int folderId;
  final int schoolId;
  final int? parentFolderId;
  final int? schoolClassId;
  final int? schoolDivId;
  final String name;
  final String category;
  final DmsVisibilityScope visibilityScope;
  final int createdByPrimeId;
  final int depth;
  final String path;
  final List<DmsFolderBreadcrumb> breadcrumbs;
  final int childCount;
  final List<DmsFolder> children;
  final String createdAt;
  final String updatedAt;

  DmsFolder copyWith({
    int? parentFolderId,
    bool clearParentFolderId = false,
    String? name,
    String? category,
    DmsVisibilityScope? visibilityScope,
    int? depth,
    String? path,
    List<DmsFolderBreadcrumb>? breadcrumbs,
    int? childCount,
    List<DmsFolder>? children,
    String? updatedAt,
  }) {
    return DmsFolder(
      folderId: folderId,
      schoolId: schoolId,
      parentFolderId:
          clearParentFolderId ? null : (parentFolderId ?? this.parentFolderId),
      schoolClassId: schoolClassId,
      schoolDivId: schoolDivId,
      name: name ?? this.name,
      category: category ?? this.category,
      visibilityScope: visibilityScope ?? this.visibilityScope,
      createdByPrimeId: createdByPrimeId,
      depth: depth ?? this.depth,
      path: path ?? this.path,
      breadcrumbs: breadcrumbs ?? this.breadcrumbs,
      childCount: childCount ?? this.childCount,
      children: children ?? this.children,
      createdAt: createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
    );
  }

  factory DmsFolder.fromJson(Map<String, dynamic> json) {
    final rawCrumbs = json['breadcrumbs'] as List<dynamic>? ?? const [];
    final rawChildren = json['children'] as List<dynamic>? ?? const [];
    final parsedChildren = <DmsFolder>[
      for (final item in rawChildren)
        if (item is Map<String, dynamic>) DmsFolder.fromJson(item),
    ];
    final parsedChildCount =
        json['child_count'] != null
            ? _readInt(json['child_count'])
            : (json['children_count'] != null
                ? _readInt(json['children_count'])
                : parsedChildren.length);
    return DmsFolder(
      folderId: _readInt(json['folder_id']),
      schoolId: _readInt(json['school_id']),
      parentFolderId: _readNullableInt(json['parent_folder_id']),
      schoolClassId: _readNullableInt(json['school_class_id']),
      schoolDivId: _readNullableInt(json['school_div_id']),
      name: (json['name'] as String?) ?? 'Folder',
      category: (json['category'] as String?) ?? 'general',
      visibilityScope: DmsVisibilityScope.fromWire(
        json['visibility_scope'] as String?,
      ),
      createdByPrimeId: _readInt(json['created_by_prime_id']),
      depth: _readInt(json['depth']),
      path: (json['path'] as String?) ?? '',
      breadcrumbs: <DmsFolderBreadcrumb>[
        for (final item in rawCrumbs)
          if (item is Map<String, dynamic>) DmsFolderBreadcrumb.fromJson(item),
      ],
      childCount: parsedChildCount,
      children: parsedChildren,
      createdAt: (json['created_at'] as String?) ?? '',
      updatedAt: (json['updated_at'] as String?) ?? '',
    );
  }

  /// Builds a nested folder hierarchy from a flat [folders] list.
  static List<DmsFolder> buildTree(List<DmsFolder> folders) {
    final byId = <int, DmsFolder>{for (final f in folders) f.folderId: f};
    final childrenByParent = <int, List<int>>{};
    for (final folder in folders) {
      final pid =
          (folder.parentFolderId != null &&
                  byId.containsKey(folder.parentFolderId))
              ? folder.parentFolderId!
              : 0;
      childrenByParent.putIfAbsent(pid, () => <int>[]).add(folder.folderId);
    }

    List<DmsFolderBreadcrumb> computeBreadcrumbs(int folderId) {
      final chain = <DmsFolderBreadcrumb>[];
      var cursor = folderId;
      final seen = <int>{};
      while (byId.containsKey(cursor) && !seen.contains(cursor)) {
        seen.add(cursor);
        final current = byId[cursor]!;
        chain.insert(
          0,
          DmsFolderBreadcrumb(folderId: current.folderId, name: current.name),
        );
        if (current.parentFolderId == null) break;
        cursor = current.parentFolderId!;
      }
      return chain;
    }

    List<DmsFolder> buildNodes(int parentKey) {
      final ids = childrenByParent[parentKey] ?? const <int>[];
      final nodes = <DmsFolder>[];
      for (final id in ids) {
        final raw = byId[id];
        if (raw == null) continue;
        final crumbs =
            raw.breadcrumbs.isNotEmpty
                ? raw.breadcrumbs
                : computeBreadcrumbs(id);
        final sub = buildNodes(id);
        nodes.add(
          raw.copyWith(
            depth: crumbs.isEmpty ? 0 : crumbs.length - 1,
            path: '/${crumbs.map((c) => c.name).join('/')}',
            breadcrumbs: crumbs,
            childCount: sub.length,
            children: sub,
          ),
        );
      }
      return nodes;
    }

    return buildNodes(0);
  }
}

final class DmsVersion {
  const DmsVersion({
    required this.versionId,
    required this.versionNumber,
    required this.storageDriver,
    required this.originalFilename,
    required this.mimeType,
    required this.byteSize,
    required this.sha256Checksum,
    this.uploadedByPrimeId,
    this.createdAt = '',
  });

  final int versionId;
  final int versionNumber;
  final String storageDriver;
  final String originalFilename;
  final String mimeType;
  final int byteSize;
  final String sha256Checksum;
  final int? uploadedByPrimeId;
  final String createdAt;

  static const int presignThresholdBytes = 5 * 1024 * 1024;

  bool get prefersPresignedStream => byteSize > presignThresholdBytes;

  String get formattedSize {
    if (byteSize < 1024) return '$byteSize B';
    final kb = byteSize / 1024;
    if (kb < 1024) return '${kb.toStringAsFixed(1)} KB';
    final mb = kb / 1024;
    return '${mb.toStringAsFixed(2)} MB';
  }

  factory DmsVersion.fromJson(Map<String, dynamic> json) {
    return DmsVersion(
      versionId: _readInt(json['version_id']),
      versionNumber: _readInt(json['version_number']),
      storageDriver: (json['storage_driver'] as String?) ?? 'local',
      originalFilename: (json['original_filename'] as String?) ?? 'document',
      mimeType: (json['mime_type'] as String?) ?? 'application/octet-stream',
      byteSize: _readInt(json['byte_size']),
      sha256Checksum: (json['sha256_checksum'] as String?) ?? '',
      uploadedByPrimeId: _readNullableInt(json['uploaded_by_prime_id']),
      createdAt: (json['created_at'] as String?) ?? '',
    );
  }
}

final class DmsEntityLink {
  const DmsEntityLink({
    required this.linkId,
    required this.entityType,
    required this.entityId,
    this.createdByPrimeId = 0,
    this.createdAt = '',
  });

  final int linkId;
  final DmsEntityType entityType;
  final int entityId;
  final int createdByPrimeId;
  final String createdAt;

  factory DmsEntityLink.fromJson(Map<String, dynamic> json) {
    return DmsEntityLink(
      linkId: _readInt(json['link_id']),
      entityType: DmsEntityType.fromWire(json['entity_type'] as String?),
      entityId: _readInt(json['entity_id']),
      createdByPrimeId: _readInt(json['created_by_prime_id']),
      createdAt: (json['created_at'] as String?) ?? '',
    );
  }
}

final class DmsAuditLog {
  const DmsAuditLog({
    required this.auditId,
    this.versionId,
    required this.actorUserId,
    required this.actorPrimeId,
    required this.actorRole,
    required this.action,
    this.detail = const <String, dynamic>{},
    this.createdAt = '',
  });

  final int auditId;
  final int? versionId;
  final int actorUserId;
  final int actorPrimeId;
  final String actorRole;
  final String action;
  final Map<String, dynamic> detail;
  final String createdAt;

  factory DmsAuditLog.fromJson(Map<String, dynamic> json) {
    return DmsAuditLog(
      auditId: _readInt(json['audit_id']),
      versionId: _readNullableInt(json['version_id']),
      actorUserId: _readInt(json['actor_user_id']),
      actorPrimeId: _readInt(json['actor_prime_id']),
      actorRole: (json['actor_role'] as String?) ?? '',
      action: (json['action'] as String?) ?? '',
      detail:
          json['detail'] is Map<String, dynamic>
              ? json['detail'] as Map<String, dynamic>
              : const <String, dynamic>{},
      createdAt: (json['created_at'] as String?) ?? '',
    );
  }
}

final class DmsDocument {
  const DmsDocument({
    required this.documentId,
    required this.schoolId,
    this.folderId,
    this.schoolClassId,
    this.schoolDivId,
    required this.title,
    this.description,
    required this.category,
    required this.visibilityScope,
    this.requirementId,
    this.ownerEntityType,
    this.ownerEntityId,
    this.verificationStatus = DmsVerificationStatus.notRequired,
    this.verifiedByPrimeId,
    this.verifiedAt,
    this.rejectionReason,
    this.expiresAt,
    this.reminderDaysBefore = 30,
    this.daysUntilExpiry,
    this.urgencyBucket,
    this.source = 'dms',
    this.readOnly = false,
    this.externalUrl,
    this.versionCount = 1,
    this.currentVersion,
    this.entityLinks = const <DmsEntityLink>[],
    this.versions = const <DmsVersion>[],
    this.auditLogs = const <DmsAuditLog>[],
    this.createdByPrimeId,
    this.createdByRole,
    this.createdAt = '',
    this.updatedAt = '',
  });

  final int documentId;
  final int schoolId;
  final int? folderId;
  final int? schoolClassId;
  final int? schoolDivId;
  final String title;
  final String? description;
  final String category;
  final DmsVisibilityScope visibilityScope;
  final int? requirementId;
  final String? ownerEntityType;
  final int? ownerEntityId;
  final DmsVerificationStatus verificationStatus;
  final int? verifiedByPrimeId;
  final String? verifiedAt;
  final String? rejectionReason;
  final String? expiresAt;
  final int reminderDaysBefore;
  final int? daysUntilExpiry;
  final String? urgencyBucket;
  final String source;
  final bool readOnly;
  final String? externalUrl;
  final int versionCount;
  final DmsVersion? currentVersion;
  final List<DmsEntityLink> entityLinks;
  final List<DmsVersion> versions;
  final List<DmsAuditLog> auditLogs;
  final int? createdByPrimeId;
  final String? createdByRole;
  final String createdAt;
  final String updatedAt;

  bool get isLegacy => source == 'legacy_student_document';

  DateTime? get parsedExpiresAt =>
      (expiresAt != null && expiresAt!.trim().isNotEmpty)
          ? DateTime.tryParse(expiresAt!.trim())
          : null;

  int? resolveDaysRemaining({DateTime? referenceDate}) {
    if (daysUntilExpiry != null) return daysUntilExpiry;
    final exp = parsedExpiresAt;
    if (exp == null) return null;
    return AppExpiryUrgency.daysBetween(referenceDate ?? DateTime.now(), exp);
  }

  DmsDocument copyWith({
    String? title,
    String? description,
    String? category,
    DmsVisibilityScope? visibilityScope,
    int? folderId,
    bool clearFolderId = false,
    int? requirementId,
    String? ownerEntityType,
    int? ownerEntityId,
    DmsVerificationStatus? verificationStatus,
    int? verifiedByPrimeId,
    String? verifiedAt,
    String? rejectionReason,
    bool clearRejectionReason = false,
    String? expiresAt,
    bool clearExpiresAt = false,
    int? reminderDaysBefore,
    int? daysUntilExpiry,
    String? urgencyBucket,
    int? versionCount,
    DmsVersion? currentVersion,
    List<DmsEntityLink>? entityLinks,
    List<DmsVersion>? versions,
    List<DmsAuditLog>? auditLogs,
    String? updatedAt,
  }) {
    return DmsDocument(
      documentId: documentId,
      schoolId: schoolId,
      folderId: clearFolderId ? null : (folderId ?? this.folderId),
      schoolClassId: schoolClassId,
      schoolDivId: schoolDivId,
      title: title ?? this.title,
      description: description ?? this.description,
      category: category ?? this.category,
      visibilityScope: visibilityScope ?? this.visibilityScope,
      requirementId: requirementId ?? this.requirementId,
      ownerEntityType: ownerEntityType ?? this.ownerEntityType,
      ownerEntityId: ownerEntityId ?? this.ownerEntityId,
      verificationStatus: verificationStatus ?? this.verificationStatus,
      verifiedByPrimeId: verifiedByPrimeId ?? this.verifiedByPrimeId,
      verifiedAt: verifiedAt ?? this.verifiedAt,
      rejectionReason:
          clearRejectionReason
              ? null
              : (rejectionReason ?? this.rejectionReason),
      expiresAt: clearExpiresAt ? null : (expiresAt ?? this.expiresAt),
      reminderDaysBefore: reminderDaysBefore ?? this.reminderDaysBefore,
      daysUntilExpiry: daysUntilExpiry ?? this.daysUntilExpiry,
      urgencyBucket: urgencyBucket ?? this.urgencyBucket,
      source: source,
      readOnly: readOnly,
      externalUrl: externalUrl,
      versionCount: versionCount ?? this.versionCount,
      currentVersion: currentVersion ?? this.currentVersion,
      entityLinks: entityLinks ?? this.entityLinks,
      versions: versions ?? this.versions,
      auditLogs: auditLogs ?? this.auditLogs,
      createdByPrimeId: createdByPrimeId,
      createdByRole: createdByRole,
      createdAt: createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
    );
  }

  factory DmsDocument.fromJson(Map<String, dynamic> json) {
    final cvRaw = json['current_version'];
    final linksRaw = json['entity_links'] as List<dynamic>? ?? const [];
    final versionsRaw = json['versions'] as List<dynamic>? ?? const [];
    final auditRaw = json['audit_logs'] as List<dynamic>? ?? const [];

    return DmsDocument(
      documentId: _readInt(json['document_id']),
      schoolId: _readInt(json['school_id']),
      folderId: _readNullableInt(json['folder_id']),
      schoolClassId: _readNullableInt(json['school_class_id']),
      schoolDivId: _readNullableInt(json['school_div_id']),
      title: (json['title'] as String?) ?? 'Document',
      description: json['description'] as String?,
      category: (json['category'] as String?) ?? 'general',
      visibilityScope: DmsVisibilityScope.fromWire(
        json['visibility_scope'] as String?,
      ),
      requirementId: _readNullableInt(json['requirement_id']),
      ownerEntityType: json['owner_entity_type'] as String?,
      ownerEntityId: _readNullableInt(json['owner_entity_id']),
      verificationStatus: DmsVerificationStatus.fromWire(
        json['verification_status'] as String?,
      ),
      verifiedByPrimeId: _readNullableInt(json['verified_by_prime_id']),
      verifiedAt: json['verified_at'] as String?,
      rejectionReason: json['rejection_reason'] as String?,
      expiresAt: json['expires_at'] as String?,
      reminderDaysBefore:
          json['reminder_days_before'] != null
              ? _readInt(json['reminder_days_before'])
              : 30,
      daysUntilExpiry: _readNullableInt(json['days_until_expiry']),
      urgencyBucket: json['urgency_bucket'] as String?,
      source: (json['source'] as String?) ?? 'dms',
      readOnly: json['read_only'] == true || json['read_only'] == 1,
      externalUrl: json['external_url'] as String?,
      versionCount: _readInt(json['version_count']),
      currentVersion:
          cvRaw is Map<String, dynamic> ? DmsVersion.fromJson(cvRaw) : null,
      entityLinks: <DmsEntityLink>[
        for (final item in linksRaw)
          if (item is Map<String, dynamic>) DmsEntityLink.fromJson(item),
      ],
      versions: <DmsVersion>[
        for (final item in versionsRaw)
          if (item is Map<String, dynamic>) DmsVersion.fromJson(item),
      ],
      auditLogs: <DmsAuditLog>[
        for (final item in auditRaw)
          if (item is Map<String, dynamic>) DmsAuditLog.fromJson(item),
      ],
      createdByPrimeId: _readNullableInt(json['created_by_prime_id']),
      createdByRole: json['created_by_role'] as String?,
      createdAt: (json['created_at'] as String?) ?? '',
      updatedAt: (json['updated_at'] as String?) ?? '',
    );
  }
}

final class DmsDownloadResult {
  const DmsDownloadResult({
    required this.bytes,
    required this.filename,
    required this.mimeType,
    this.sha256 = '',
  });

  final Uint8List bytes;
  final String filename;
  final String mimeType;
  final String sha256;
}

final class DmsPresignResult {
  const DmsPresignResult({
    required this.documentId,
    required this.versionId,
    required this.mimeType,
    required this.byteSize,
    required this.expiresInSeconds,
    required this.expiresAt,
    required this.presignToken,
    required this.previewPath,
    required this.url,
  });

  final int documentId;
  final int versionId;
  final String mimeType;
  final int byteSize;
  final int expiresInSeconds;
  final String expiresAt;
  final String presignToken;
  final String previewPath;
  final String url;

  factory DmsPresignResult.fromJson(Map<String, dynamic> json) {
    return DmsPresignResult(
      documentId: _readInt(json['document_id']),
      versionId: _readInt(json['version_id']),
      mimeType: (json['mime_type'] as String?) ?? 'application/octet-stream',
      byteSize: _readInt(json['byte_size']),
      expiresInSeconds:
          json['expires_in_seconds'] != null
              ? _readInt(json['expires_in_seconds'])
              : 300,
      expiresAt: (json['expires_at'] as String?) ?? '',
      presignToken: (json['presign_token'] as String?) ?? '',
      previewPath: (json['preview_path'] as String?) ?? '',
      url: (json['url'] as String?) ?? '',
    );
  }
}

final class DmsBatchMoveResult {
  const DmsBatchMoveResult({
    required this.movedCount,
    this.targetFolderId,
    required this.documentIds,
  });

  final int movedCount;
  final int? targetFolderId;
  final List<int> documentIds;

  factory DmsBatchMoveResult.fromJson(Map<String, dynamic> json) {
    final rawIds = json['document_ids'] as List<dynamic>? ?? const [];
    return DmsBatchMoveResult(
      movedCount: _readInt(json['moved_count']),
      targetFolderId: _readNullableInt(json['target_folder_id']),
      documentIds: <int>[for (final raw in rawIds) _readInt(raw)],
    );
  }
}

final class DmsRequirement {
  const DmsRequirement({
    required this.requirementId,
    required this.schoolId,
    required this.targetRole,
    this.schoolClassId,
    required this.departmentScope,
    required this.title,
    required this.category,
    required this.isMandatory,
    required this.requiresExpiry,
    required this.requiresPhysicalOriginal,
    this.createdByPrimeId,
    this.createdAt = '',
    this.updatedAt = '',
  });

  final int requirementId;
  final int schoolId;
  final String targetRole;
  final int? schoolClassId;
  final DmsVisibilityScope departmentScope;
  final String title;
  final String category;
  final bool isMandatory;
  final bool requiresExpiry;
  final bool requiresPhysicalOriginal;
  final int? createdByPrimeId;
  final String createdAt;
  final String updatedAt;

  factory DmsRequirement.fromJson(Map<String, dynamic> json) {
    return DmsRequirement(
      requirementId: _readInt(json['requirement_id']),
      schoolId: _readInt(json['school_id']),
      targetRole: (json['target_role'] as String?) ?? 'student',
      schoolClassId: _readNullableInt(json['school_class_id']),
      departmentScope: DmsVisibilityScope.fromWire(
        json['department_scope'] as String?,
      ),
      title: (json['title'] as String?) ?? 'Requirement',
      category: (json['category'] as String?) ?? 'compliance',
      isMandatory: _readBool(json['is_mandatory'], fallback: true),
      requiresExpiry: _readBool(json['requires_expiry']),
      requiresPhysicalOriginal: _readBool(json['requires_physical_original']),
      createdByPrimeId: _readNullableInt(json['created_by_prime_id']),
      createdAt: (json['created_at'] as String?) ?? '',
      updatedAt: (json['updated_at'] as String?) ?? '',
    );
  }
}

final class DmsMissingRequirementItem {
  const DmsMissingRequirementItem({
    required this.requirementId,
    required this.requirementTitle,
    required this.departmentScope,
    required this.entityType,
    required this.entityId,
    required this.entityName,
  });

  final int requirementId;
  final String requirementTitle;
  final DmsVisibilityScope departmentScope;
  final String entityType;
  final int entityId;
  final String entityName;

  factory DmsMissingRequirementItem.fromJson(Map<String, dynamic> json) {
    return DmsMissingRequirementItem(
      requirementId: _readInt(json['requirement_id']),
      requirementTitle: (json['requirement_title'] as String?) ?? 'Checklist',
      departmentScope: DmsVisibilityScope.fromWire(
        json['department_scope'] as String?,
      ),
      entityType: (json['entity_type'] as String?) ?? 'student',
      entityId: _readInt(json['entity_id']),
      entityName: (json['entity_name'] as String?) ?? 'Entity',
    );
  }
}

final class DmsVerificationQueueResult {
  const DmsVerificationQueueResult({
    required this.schoolId,
    required this.pendingCount,
    required this.missingCount,
    required this.pendingDocuments,
    required this.missingRequirements,
  });

  final int schoolId;
  final int pendingCount;
  final int missingCount;
  final List<DmsDocument> pendingDocuments;
  final List<DmsMissingRequirementItem> missingRequirements;

  factory DmsVerificationQueueResult.fromJson(Map<String, dynamic> json) {
    final rawPending = json['pending_documents'] as List<dynamic>? ?? const [];
    final rawMissing =
        json['missing_requirements'] as List<dynamic>? ?? const [];
    final pendingDocs = <DmsDocument>[
      for (final item in rawPending)
        if (item is Map<String, dynamic>) DmsDocument.fromJson(item),
    ];
    final missingItems = <DmsMissingRequirementItem>[
      for (final item in rawMissing)
        if (item is Map<String, dynamic>)
          DmsMissingRequirementItem.fromJson(item),
    ];
    return DmsVerificationQueueResult(
      schoolId: _readInt(json['school_id']),
      pendingCount:
          json['pending_count'] != null
              ? _readInt(json['pending_count'])
              : pendingDocs.length,
      missingCount:
          json['missing_count'] != null
              ? _readInt(json['missing_count'])
              : missingItems.length,
      pendingDocuments: pendingDocs,
      missingRequirements: missingItems,
    );
  }
}

final class DmsVerificationOutcome {
  const DmsVerificationOutcome({required this.document, this.reminderNoticeId});

  final DmsDocument document;
  final int? reminderNoticeId;

  factory DmsVerificationOutcome.fromJson(Map<String, dynamic> json) {
    final docMap = json['document'] as Map<String, dynamic>? ?? json;
    return DmsVerificationOutcome(
      document: DmsDocument.fromJson(docMap),
      reminderNoticeId: _readNullableInt(json['reminder_notice_id']),
    );
  }
}

enum DmsCustodyStatus {
  heldInVault('held_in_vault', 'Held in Vault'),
  returned('returned', 'Returned'),
  lostReported('lost_reported', 'Lost Reported');

  const DmsCustodyStatus(this.wireValue, this.label);

  final String wireValue;
  final String label;

  static DmsCustodyStatus fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final status in DmsCustodyStatus.values) {
      if (status.wireValue == normalized) return status;
    }
    return DmsCustodyStatus.heldInVault;
  }
}

final class DmsCustodyRecord {
  const DmsCustodyRecord({
    required this.custodyId,
    required this.schoolId,
    this.documentId,
    required this.ownerEntityType,
    required this.ownerEntityId,
    required this.itemTitle,
    required this.custodyStatus,
    required this.vaultRackCode,
    required this.receivedByPrimeId,
    this.receivedAt = '',
    this.returnedToName,
    this.returnedByPrimeId,
    this.returnedAt,
    this.notes,
    this.createdAt = '',
    this.updatedAt = '',
  });

  final int custodyId;
  final int schoolId;
  final int? documentId;
  final String ownerEntityType;
  final int ownerEntityId;
  final String itemTitle;
  final DmsCustodyStatus custodyStatus;
  final String vaultRackCode;
  final int receivedByPrimeId;
  final String receivedAt;
  final String? returnedToName;
  final int? returnedByPrimeId;
  final String? returnedAt;
  final String? notes;
  final String createdAt;
  final String updatedAt;

  DmsCustodyRecord copyWith({
    DmsCustodyStatus? custodyStatus,
    String? vaultRackCode,
    String? returnedToName,
    int? returnedByPrimeId,
    String? returnedAt,
    String? notes,
    String? updatedAt,
  }) {
    return DmsCustodyRecord(
      custodyId: custodyId,
      schoolId: schoolId,
      documentId: documentId,
      ownerEntityType: ownerEntityType,
      ownerEntityId: ownerEntityId,
      itemTitle: itemTitle,
      custodyStatus: custodyStatus ?? this.custodyStatus,
      vaultRackCode: vaultRackCode ?? this.vaultRackCode,
      receivedByPrimeId: receivedByPrimeId,
      receivedAt: receivedAt,
      returnedToName: returnedToName ?? this.returnedToName,
      returnedByPrimeId: returnedByPrimeId ?? this.returnedByPrimeId,
      returnedAt: returnedAt ?? this.returnedAt,
      notes: notes ?? this.notes,
      createdAt: createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
    );
  }

  factory DmsCustodyRecord.fromJson(Map<String, dynamic> json) {
    return DmsCustodyRecord(
      custodyId: _readInt(json['custody_id']),
      schoolId: _readInt(json['school_id']),
      documentId: _readNullableInt(json['document_id']),
      ownerEntityType: (json['owner_entity_type'] as String?) ?? 'student',
      ownerEntityId: _readInt(json['owner_entity_id']),
      itemTitle: (json['item_title'] as String?) ?? 'Physical Original',
      custodyStatus: DmsCustodyStatus.fromWire(
        json['custody_status'] as String?,
      ),
      vaultRackCode: (json['vault_rack_code'] as String?) ?? 'VAULT',
      receivedByPrimeId: _readInt(json['received_by_prime_id']),
      receivedAt: (json['received_at'] as String?) ?? '',
      returnedToName: json['returned_to_name'] as String?,
      returnedByPrimeId: _readNullableInt(json['returned_by_prime_id']),
      returnedAt: json['returned_at'] as String?,
      notes: json['notes'] as String?,
      createdAt: (json['created_at'] as String?) ?? '',
      updatedAt: (json['updated_at'] as String?) ?? '',
    );
  }
}

enum DmsDispatchDirection {
  inward('inward', 'Inward'),
  outward('outward', 'Outward');

  const DmsDispatchDirection(this.wireValue, this.label);

  final String wireValue;
  final String label;

  static DmsDispatchDirection fromWire(String? raw) {
    return (raw ?? '').trim().toLowerCase() == 'outward'
        ? DmsDispatchDirection.outward
        : DmsDispatchDirection.inward;
  }
}

enum DmsDispatchStatus {
  logged('logged', 'Logged'),
  actionPending('action_pending', 'Action Pending'),
  completed('completed', 'Completed'),
  dispatched('dispatched', 'Dispatched');

  const DmsDispatchStatus(this.wireValue, this.label);

  final String wireValue;
  final String label;

  static DmsDispatchStatus fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final status in DmsDispatchStatus.values) {
      if (status.wireValue == normalized) return status;
    }
    return DmsDispatchStatus.logged;
  }
}

final class DmsDispatchEntry {
  const DmsDispatchEntry({
    required this.dispatchId,
    required this.schoolId,
    required this.direction,
    required this.academicYear,
    required this.sequenceNumber,
    required this.serialCode,
    required this.category,
    required this.subject,
    required this.counterpartyName,
    this.counterpartyRef,
    this.documentId,
    this.assignedToPrimeId,
    this.dueDate,
    required this.status,
    required this.createdByPrimeId,
    this.createdAt = '',
    this.updatedAt = '',
  });

  final int dispatchId;
  final int schoolId;
  final DmsDispatchDirection direction;
  final String academicYear;
  final int sequenceNumber;
  final String serialCode;
  final String category;
  final String subject;
  final String counterpartyName;
  final String? counterpartyRef;
  final int? documentId;
  final int? assignedToPrimeId;
  final String? dueDate;
  final DmsDispatchStatus status;
  final int createdByPrimeId;
  final String createdAt;
  final String updatedAt;

  DmsDispatchEntry copyWith({
    String? subject,
    int? documentId,
    int? assignedToPrimeId,
    String? dueDate,
    DmsDispatchStatus? status,
    String? updatedAt,
  }) {
    return DmsDispatchEntry(
      dispatchId: dispatchId,
      schoolId: schoolId,
      direction: direction,
      academicYear: academicYear,
      sequenceNumber: sequenceNumber,
      serialCode: serialCode,
      category: category,
      subject: subject ?? this.subject,
      counterpartyName: counterpartyName,
      counterpartyRef: counterpartyRef,
      documentId: documentId ?? this.documentId,
      assignedToPrimeId: assignedToPrimeId ?? this.assignedToPrimeId,
      dueDate: dueDate ?? this.dueDate,
      status: status ?? this.status,
      createdByPrimeId: createdByPrimeId,
      createdAt: createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
    );
  }

  factory DmsDispatchEntry.fromJson(Map<String, dynamic> json) {
    return DmsDispatchEntry(
      dispatchId: _readInt(json['dispatch_id']),
      schoolId: _readInt(json['school_id']),
      direction: DmsDispatchDirection.fromWire(json['direction'] as String?),
      academicYear: (json['academic_year'] as String?) ?? '2026-27',
      sequenceNumber: _readInt(json['sequence_number']),
      serialCode: (json['serial_code'] as String?) ?? '',
      category: (json['category'] as String?) ?? 'general',
      subject: (json['subject'] as String?) ?? '',
      counterpartyName: (json['counterparty_name'] as String?) ?? '',
      counterpartyRef: json['counterparty_ref'] as String?,
      documentId: _readNullableInt(json['document_id']),
      assignedToPrimeId: _readNullableInt(json['assigned_to_prime_id']),
      dueDate: json['due_date'] as String?,
      status: DmsDispatchStatus.fromWire(json['status'] as String?),
      createdByPrimeId: _readInt(json['created_by_prime_id']),
      createdAt: (json['created_at'] as String?) ?? '',
      updatedAt: (json['updated_at'] as String?) ?? '',
    );
  }
}

/// All 14 Official School Certificate, HR Letter & Finance Voucher templates (`S1.10`).
enum DmsOfficialTemplate {
  bonafideCertificate(
    wireValue: 'bonafide_certificate',
    title: 'Bonafide Student Certificate',
    shortLabel: 'Bonafide Certificate',
    officeGroup: 'Registrar & Admissions',
    departmentScope: DmsVisibilityScope.admissionsOffice,
    defaultEntityType: DmsEntityType.student,
  ),
  characterCertificate(
    wireValue: 'character_certificate',
    title: 'Student Character & Conduct Certificate',
    shortLabel: 'Character Certificate',
    officeGroup: 'Registrar & Admissions',
    departmentScope: DmsVisibilityScope.admissionsOffice,
    defaultEntityType: DmsEntityType.student,
  ),
  transferCertificate(
    wireValue: 'transfer_certificate',
    title: 'School Transfer / Leaving Certificate',
    shortLabel: 'Transfer Certificate (TC)',
    officeGroup: 'Registrar & Admissions',
    departmentScope: DmsVisibilityScope.admissionsOffice,
    defaultEntityType: DmsEntityType.student,
  ),
  admissionConfirmation(
    wireValue: 'admission_confirmation',
    title: 'Official Admission Confirmation Letter',
    shortLabel: 'Admission Confirmation',
    officeGroup: 'Registrar & Admissions',
    departmentScope: DmsVisibilityScope.admissionsOffice,
    defaultEntityType: DmsEntityType.student,
  ),
  feeReceipt(
    wireValue: 'fee_receipt',
    title: 'Official School Fee Payment Receipt',
    shortLabel: 'Fee Payment Receipt',
    officeGroup: 'Accounts & Finance',
    departmentScope: DmsVisibilityScope.accountsFinance,
    defaultEntityType: DmsEntityType.student,
  ),
  tuitionTax80c(
    wireValue: 'tuition_tax_80c',
    title: 'Annual Tuition Fee Tax (Section 80C) Certificate',
    shortLabel: '80C Tuition Tax Certificate',
    officeGroup: 'Accounts & Finance',
    departmentScope: DmsVisibilityScope.accountsFinance,
    defaultEntityType: DmsEntityType.student,
  ),
  noDuesCertificate(
    wireValue: 'no_dues_certificate',
    title: 'No-Dues & Accounts Clearance Certificate',
    shortLabel: 'No-Dues Certificate',
    officeGroup: 'Accounts & Finance',
    departmentScope: DmsVisibilityScope.accountsFinance,
    defaultEntityType: DmsEntityType.student,
  ),
  cashflowVoucher(
    wireValue: 'cashflow_voucher',
    title: 'Accounts Payment & Expense Cashflow Voucher',
    shortLabel: 'Cashflow Payment Voucher',
    officeGroup: 'Accounts & Finance',
    departmentScope: DmsVisibilityScope.accountsFinance,
    defaultEntityType: DmsEntityType.cashFlow,
  ),
  staffOfferLetter(
    wireValue: 'staff_offer_letter',
    title: 'Staff Offer & Appointment Letter',
    shortLabel: 'Staff Offer Letter',
    officeGroup: 'HR & Establishment',
    departmentScope: DmsVisibilityScope.hrConfidential,
    defaultEntityType: DmsEntityType.staff,
  ),
  staffConfirmationLetter(
    wireValue: 'staff_confirmation_letter',
    title: 'Staff Probation Confirmation Letter',
    shortLabel: 'Probation Confirmation',
    officeGroup: 'HR & Establishment',
    departmentScope: DmsVisibilityScope.hrConfidential,
    defaultEntityType: DmsEntityType.staff,
  ),
  staffExperienceLetter(
    wireValue: 'staff_experience_letter',
    title: 'Staff Experience & Relieving Certificate',
    shortLabel: 'Experience & Relieving Letter',
    officeGroup: 'HR & Establishment',
    departmentScope: DmsVisibilityScope.hrConfidential,
    defaultEntityType: DmsEntityType.staff,
  ),
  reportCard(
    wireValue: 'report_card',
    title: 'Official Academic Progress Report Card',
    shortLabel: 'Official Report Card',
    officeGroup: 'Academic & Exam Cell',
    departmentScope: DmsVisibilityScope.admissionsOffice,
    defaultEntityType: DmsEntityType.student,
  ),
  hallTicket(
    wireValue: 'hall_ticket',
    title: 'Examination Hall Ticket / Admit Card',
    shortLabel: 'Exam Hall Ticket',
    officeGroup: 'Academic & Exam Cell',
    departmentScope: DmsVisibilityScope.admissionsOffice,
    defaultEntityType: DmsEntityType.student,
  ),
  nepHolisticProgressCard(
    wireValue: 'nep_holistic_progress_card',
    title: 'NEP 2020 360° Holistic Progress Card',
    shortLabel: 'NEP 2020 Holistic Progress Card',
    officeGroup: 'Academic & Exam Cell',
    departmentScope: DmsVisibilityScope.admissionsOffice,
    defaultEntityType: DmsEntityType.student,
  ),
  ngo80gDonationReceipt(
    wireValue: 'ngo_80g_donation_receipt',
    title: 'Section 80G Donation Tax Receipt',
    shortLabel: '80G Donation Receipt',
    officeGroup: 'Grants, Donors & Finance',
    departmentScope: DmsVisibilityScope.accountsFinance,
    defaultEntityType: DmsEntityType.school,
  ),
  ngoGrantUtilizationCert(
    wireValue: 'ngo_grant_utilization_cert',
    title: 'Grant / CSR Fund Utilization Certificate (UC)',
    shortLabel: 'Grant Utilization Cert',
    officeGroup: 'Grants, Donors & Finance',
    departmentScope: DmsVisibilityScope.accountsFinance,
    defaultEntityType: DmsEntityType.school,
  ),
  ngoBeneficiaryEnrollment(
    wireValue: 'ngo_beneficiary_enrollment',
    title: 'Beneficiary Enrollment & Aid Verification Letter',
    shortLabel: 'Beneficiary Enrollment',
    officeGroup: 'Programs & Beneficiaries',
    departmentScope: DmsVisibilityScope.admissionsOffice,
    defaultEntityType: DmsEntityType.school,
  ),
  ngoVolunteerCertificate(
    wireValue: 'ngo_volunteer_certificate',
    title: 'Volunteer / Intern Service & Appreciation Certificate',
    shortLabel: 'Volunteer Certificate',
    officeGroup: 'Staff & Volunteers HR',
    departmentScope: DmsVisibilityScope.hrConfidential,
    defaultEntityType: DmsEntityType.staff,
  ),
  ngoBoardResolution(
    wireValue: 'ngo_board_resolution',
    title: 'Governing Body / Trustee Board Resolution',
    shortLabel: 'Board Resolution',
    officeGroup: 'Statutory & FCRA Compliance',
    departmentScope: DmsVisibilityScope.operationsCompliance,
    defaultEntityType: DmsEntityType.school,
  ),
  ngoExpenseVoucher(
    wireValue: 'ngo_expense_voucher',
    title: 'Program & Field Expense Payment Voucher',
    shortLabel: 'Program Expense Voucher',
    officeGroup: 'Grants, Donors & Finance',
    departmentScope: DmsVisibilityScope.accountsFinance,
    defaultEntityType: DmsEntityType.cashFlow,
  );

  const DmsOfficialTemplate({
    required this.wireValue,
    required this.title,
    required this.shortLabel,
    required this.officeGroup,
    required this.departmentScope,
    required this.defaultEntityType,
  });

  final String wireValue;
  final String title;
  final String shortLabel;
  final String officeGroup;
  final DmsVisibilityScope departmentScope;
  final DmsEntityType defaultEntityType;

  bool get isNgoTemplate => wireValue.startsWith('ngo_');

  bool get isSharedTemplate =>
      this == DmsOfficialTemplate.cashflowVoucher ||
      this == DmsOfficialTemplate.staffOfferLetter ||
      this == DmsOfficialTemplate.staffConfirmationLetter ||
      this == DmsOfficialTemplate.staffExperienceLetter;

  static DmsOfficialTemplate fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final tpl in DmsOfficialTemplate.values) {
      if (tpl.wireValue == normalized) return tpl;
    }
    return DmsOfficialTemplate.bonafideCertificate;
  }
}

final class DmsGeneratedRecord {
  const DmsGeneratedRecord({
    required this.generatedId,
    required this.schoolId,
    required this.templateType,
    required this.templateTitle,
    required this.targetEntityType,
    required this.targetEntityId,
    required this.issuanceNumber,
    required this.isDuplicateCopy,
    required this.copyLabel,
    required this.serialCode,
    required this.verificationToken,
    required this.verificationUrl,
    required this.documentId,
    required this.dispatchId,
  });

  final int generatedId;
  final int schoolId;
  final DmsOfficialTemplate templateType;
  final String templateTitle;
  final String targetEntityType;
  final int targetEntityId;
  final int issuanceNumber;
  final bool isDuplicateCopy;
  final String copyLabel;
  final String serialCode;
  final String verificationToken;
  final String verificationUrl;
  final int documentId;
  final int dispatchId;

  factory DmsGeneratedRecord.fromJson(Map<String, dynamic> json) {
    final tpl = DmsOfficialTemplate.fromWire(json['template_type'] as String?);
    return DmsGeneratedRecord(
      generatedId: _readInt(json['generated_id']),
      schoolId: _readInt(json['school_id']),
      templateType: tpl,
      templateTitle: (json['template_title'] as String?) ?? tpl.title,
      targetEntityType:
          (json['target_entity_type'] as String?) ??
          tpl.defaultEntityType.wireValue,
      targetEntityId: _readInt(json['target_entity_id']),
      issuanceNumber:
          json['issuance_number'] != null
              ? _readInt(json['issuance_number'])
              : 1,
      isDuplicateCopy: _readBool(json['is_duplicate_copy']),
      copyLabel: (json['copy_label'] as String?) ?? 'ORIGINAL',
      serialCode: (json['serial_code'] as String?) ?? '',
      verificationToken: (json['verification_token'] as String?) ?? '',
      verificationUrl: (json['verification_url'] as String?) ?? '',
      documentId: _readInt(json['document_id']),
      dispatchId: _readInt(json['dispatch_id']),
    );
  }
}

final class DmsGenerationResult {
  const DmsGenerationResult({
    required this.generatedRecord,
    required this.document,
    required this.dispatch,
  });

  final DmsGeneratedRecord generatedRecord;
  final DmsDocument document;
  final DmsDispatchEntry dispatch;

  factory DmsGenerationResult.fromJson(Map<String, dynamic> json) {
    return DmsGenerationResult(
      generatedRecord: DmsGeneratedRecord.fromJson(
        json['generated_record'] as Map<String, dynamic>? ?? const {},
      ),
      document: DmsDocument.fromJson(
        json['document'] as Map<String, dynamic>? ?? const {},
      ),
      dispatch: DmsDispatchEntry.fromJson(
        json['dispatch'] as Map<String, dynamic>? ?? const {},
      ),
    );
  }
}

final class DmsPublicVerificationResult {
  const DmsPublicVerificationResult({
    required this.valid,
    required this.revoked,
    required this.schoolId,
    required this.schoolName,
    required this.templateType,
    required this.templateTitle,
    required this.serialCode,
    required this.issuanceNumber,
    required this.isDuplicateCopy,
    required this.copyLabel,
    this.issuedAt,
  });

  final bool valid;
  final bool revoked;
  final int schoolId;
  final String schoolName;
  final String templateType;
  final String templateTitle;
  final String serialCode;
  final int issuanceNumber;
  final bool isDuplicateCopy;
  final String copyLabel;
  final String? issuedAt;

  factory DmsPublicVerificationResult.fromJson(Map<String, dynamic> json) {
    return DmsPublicVerificationResult(
      valid: _readBool(json['valid'], fallback: true),
      revoked: _readBool(json['revoked']),
      schoolId: _readInt(json['school_id']),
      schoolName: (json['school_name'] as String?) ?? 'Aya School',
      templateType: (json['template_type'] as String?) ?? '',
      templateTitle:
          (json['template_title'] as String?) ??
          (json['template_label'] as String?) ??
          'Official School Record',
      serialCode: (json['serial_code'] as String?) ?? '',
      issuanceNumber:
          json['issuance_number'] != null
              ? _readInt(json['issuance_number'])
              : 1,
      isDuplicateCopy: _readBool(json['is_duplicate_copy']),
      copyLabel:
          (json['copy_label'] as String?) ??
          (json['copy_status'] as String?) ??
          'ORIGINAL',
      issuedAt: json['issued_at'] as String?,
    );
  }
}

final class DmsExpiringRadarResult {
  const DmsExpiringRadarResult({
    required this.schoolId,
    required this.withinDays,
    required this.expiredCount,
    required this.critical7dCount,
    required this.warning14dCount,
    required this.upcoming30dCount,
    required this.totalCount,
    required this.expired,
    required this.critical7d,
    required this.warning14d,
    required this.upcoming30d,
    required this.documents,
  });

  final int schoolId;
  final int withinDays;
  final int expiredCount;
  final int critical7dCount;
  final int warning14dCount;
  final int upcoming30dCount;
  final int totalCount;
  final List<DmsDocument> expired;
  final List<DmsDocument> critical7d;
  final List<DmsDocument> warning14d;
  final List<DmsDocument> upcoming30d;
  final List<DmsDocument> documents;

  factory DmsExpiringRadarResult.fromJson(Map<String, dynamic> json) {
    final counts = json['counts'] as Map<String, dynamic>? ?? const {};
    final buckets = json['buckets'] as Map<String, dynamic>? ?? const {};

    List<DmsDocument> parseList(Object? raw) {
      final list = raw as List<dynamic>? ?? const [];
      return <DmsDocument>[
        for (final item in list)
          if (item is Map<String, dynamic>) DmsDocument.fromJson(item),
      ];
    }

    final expired = parseList(buckets['expired']);
    final critical7d = parseList(buckets['critical_7d']);
    final warning14d = parseList(buckets['warning_14d']);
    final upcoming30d = parseList(buckets['upcoming_30d']);
    final allDocs =
        json['documents'] != null
            ? parseList(json['documents'])
            : <DmsDocument>[
              ...expired,
              ...critical7d,
              ...warning14d,
              ...upcoming30d,
            ];

    return DmsExpiringRadarResult(
      schoolId: _readInt(json['school_id']),
      withinDays:
          json['within_days'] != null ? _readInt(json['within_days']) : 30,
      expiredCount:
          counts['expired'] != null
              ? _readInt(counts['expired'])
              : expired.length,
      critical7dCount:
          counts['critical_7d'] != null
              ? _readInt(counts['critical_7d'])
              : critical7d.length,
      warning14dCount:
          counts['warning_14d'] != null
              ? _readInt(counts['warning_14d'])
              : warning14d.length,
      upcoming30dCount:
          counts['upcoming_30d'] != null
              ? _readInt(counts['upcoming_30d'])
              : upcoming30d.length,
      totalCount:
          counts['total'] != null ? _readInt(counts['total']) : allDocs.length,
      expired: expired,
      critical7d: critical7d,
      warning14d: warning14d,
      upcoming30d: upcoming30d,
      documents: allDocs,
    );
  }
}

int _readInt(Object? raw) {
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim()) ?? 0;
  return 0;
}

int? _readNullableInt(Object? raw) {
  if (raw == null) return null;
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim());
  return null;
}

final class DmsStorageConfig {
  const DmsStorageConfig({
    required this.schoolId,
    required this.orgProfile,
    required this.storageDriver,
    required this.effectiveDriver,
    required this.isByoStorage,
    required this.maxUploadBytes,
    required this.minUploadBytes,
    required this.serverMaxUploadCeilingBytes,
    required this.usedBytes,
    required this.versionCount,
    required this.missingRemoteCount,
    required this.connectionStatus,
    required this.canManage,
    this.displayLabel,
    this.schoolQuotaBytes,
    this.lastTestedAt,
    this.lastError,
    this.providerConfig = const <String, dynamic>{},
  });

  final int schoolId;
  final String orgProfile;
  final String storageDriver;
  final String effectiveDriver;
  final bool isByoStorage;
  final String? displayLabel;
  final int maxUploadBytes;
  final int minUploadBytes;
  final int serverMaxUploadCeilingBytes;
  final int? schoolQuotaBytes;
  final int usedBytes;
  final int versionCount;
  final int missingRemoteCount;
  final String connectionStatus;
  final String? lastTestedAt;
  final String? lastError;
  final Map<String, dynamic> providerConfig;
  final bool canManage;

  int get maxUploadMiB => (maxUploadBytes / (1024 * 1024)).round();
  int get ceilingMiB => (serverMaxUploadCeilingBytes / (1024 * 1024)).round();

  String get driverDisplayLabel => switch (storageDriver) {
    'google_drive' => 'Google Workspace Shared Drive',
    's3_custom' => 'Custom S3 Bucket',
    _ => 'Aya Managed Storage',
  };

  factory DmsStorageConfig.fromJson(Map<String, dynamic> json) {
    return DmsStorageConfig(
      schoolId: _readInt(json['school_id']),
      orgProfile: (json['org_profile'] as String?) ?? 'school',
      storageDriver: (json['storage_driver'] as String?) ?? 'default',
      effectiveDriver: (json['effective_driver'] as String?) ?? 'local',
      isByoStorage: _readBool(json['is_byo_storage']),
      displayLabel: json['display_label'] as String?,
      maxUploadBytes: _readInt(json['max_upload_bytes']),
      minUploadBytes: _readInt(json['min_upload_bytes']),
      serverMaxUploadCeilingBytes: _readInt(
        json['server_max_upload_ceiling_bytes'],
      ),
      schoolQuotaBytes: _readNullableInt(json['school_quota_bytes']),
      usedBytes: _readInt(json['used_bytes']),
      versionCount: _readInt(json['version_count']),
      missingRemoteCount: _readInt(json['missing_remote_count']),
      connectionStatus: (json['connection_status'] as String?) ?? 'default',
      lastTestedAt: json['last_tested_at'] as String?,
      lastError: json['last_error'] as String?,
      providerConfig:
          json['provider_config'] is Map<String, dynamic>
              ? json['provider_config'] as Map<String, dynamic>
              : const <String, dynamic>{},
      canManage: _readBool(json['can_manage']),
    );
  }
}

final class DmsStorageTestResult {
  const DmsStorageTestResult({
    required this.ok,
    required this.storageDriver,
    required this.message,
    this.testedAt,
  });

  final bool ok;
  final String storageDriver;
  final String message;
  final String? testedAt;

  factory DmsStorageTestResult.fromJson(Map<String, dynamic> json) {
    return DmsStorageTestResult(
      ok: _readBool(json['ok']),
      storageDriver: (json['storage_driver'] as String?) ?? 'default',
      message: (json['message'] as String?) ?? '',
      testedAt: json['tested_at'] as String?,
    );
  }
}

final class DmsStorageIntegrityResult {
  const DmsStorageIntegrityResult({
    required this.checkedCount,
    required this.healthyCount,
    required this.missingCount,
    required this.missingDocuments,
    this.checkedAt,
  });

  final int checkedCount;
  final int healthyCount;
  final int missingCount;
  final List<Map<String, dynamic>> missingDocuments;
  final String? checkedAt;

  factory DmsStorageIntegrityResult.fromJson(Map<String, dynamic> json) {
    final rawMissing = json['missing_documents'];
    final list = <Map<String, dynamic>>[];
    if (rawMissing is List) {
      for (final item in rawMissing) {
        if (item is Map<String, dynamic>) {
          list.add(item);
        }
      }
    }
    return DmsStorageIntegrityResult(
      checkedCount: _readInt(json['checked_count']),
      healthyCount: _readInt(json['healthy_count']),
      missingCount: _readInt(json['missing_count']),
      missingDocuments: list,
      checkedAt: json['checked_at'] as String?,
    );
  }
}

final class DmsNgoStarterResult {
  const DmsNgoStarterResult({
    required this.orgProfile,
    required this.foldersCreated,
    required this.requirementsCreated,
  });

  final String orgProfile;
  final int foldersCreated;
  final int requirementsCreated;

  factory DmsNgoStarterResult.fromJson(Map<String, dynamic> json) {
    return DmsNgoStarterResult(
      orgProfile: (json['org_profile'] as String?) ?? 'ngo_general',
      foldersCreated: _readInt(json['folders_created']),
      requirementsCreated: _readInt(json['requirements_created']),
    );
  }
}

bool _readBool(Object? raw, {bool fallback = false}) {
  if (raw == null) return fallback;
  if (raw is bool) return raw;
  if (raw is num) return raw != 0;
  if (raw is String) {
    final norm = raw.trim().toLowerCase();
    if (norm == 'true' || norm == '1' || norm == 'yes') return true;
    if (norm == 'false' || norm == '0' || norm == 'no') return false;
  }
  return fallback;
}
