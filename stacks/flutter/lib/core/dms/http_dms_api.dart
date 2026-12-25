import 'dart:convert';

import 'package:http/http.dart' as http;

import '../api/api_exception.dart';
import '../api/aya_api_client.dart';
import '../config/app_config.dart';
import 'dms_api.dart';
import 'dms_models.dart';
import 'file_picker_adapter.dart';

/// REST/OpenAPI implementation of [DmsApi] backed by `/api/v1/dms/*`.
final class HttpDmsApi implements DmsApi {
  HttpDmsApi(this._client, {http.Client? batchHttpClient})
    : _batchHttpClient = batchHttpClient;

  final AyaApiClient _client;
  final http.Client? _batchHttpClient;

  @override
  Future<List<DmsFolder>> listFolders({
    int? parentFolderId,
    String? category,
  }) async {
    final query = <String, String>{
      if (parentFolderId != null) 'parent_folder_id': '$parentFolderId',
      if (category != null && category.trim().isNotEmpty)
        'category': category.trim(),
    };
    final res = await _client.getJson('/api/v1/dms/folders', query: query);
    final raw = res['folders'] as List<dynamic>? ?? const <dynamic>[];
    return <DmsFolder>[
      for (final item in raw)
        if (item is Map<String, dynamic>) DmsFolder.fromJson(item),
    ];
  }

  @override
  Future<DmsFolder> createFolder({
    required String name,
    String category = 'general',
    DmsVisibilityScope visibilityScope = DmsVisibilityScope.school,
    int? parentFolderId,
    int? schoolClassId,
    int? schoolDivId,
  }) async {
    final res = await _client.postJson('/api/v1/dms/folders', <String, dynamic>{
      'name': name.trim(),
      'category': category.trim(),
      'visibility_scope': visibilityScope.wireValue,
      if (parentFolderId != null) 'parent_folder_id': parentFolderId,
      if (schoolClassId != null) 'school_class_id': schoolClassId,
      if (schoolDivId != null) 'school_div_id': schoolDivId,
    });
    return DmsFolder.fromJson(res['folder'] as Map<String, dynamic>? ?? res);
  }

  @override
  Future<DmsFolder> updateFolder(
    int folderId, {
    String? name,
    String? category,
    DmsVisibilityScope? visibilityScope,
    int? parentFolderId,
    bool clearParentFolderId = false,
    bool isDeleted = false,
  }) async {
    final body = <String, dynamic>{
      if (name != null) 'name': name.trim(),
      if (category != null) 'category': category.trim(),
      if (visibilityScope != null)
        'visibility_scope': visibilityScope.wireValue,
      if (clearParentFolderId)
        'parent_folder_id': null
      else if (parentFolderId != null)
        'parent_folder_id': parentFolderId,
      if (isDeleted) 'is_deleted': true,
    };
    final res = await _client.patchJson('/api/v1/dms/folders/$folderId', body);
    return DmsFolder.fromJson(res['folder'] as Map<String, dynamic>? ?? res);
  }

  @override
  Future<List<DmsDocument>> listDocuments({
    int? folderId,
    String? category,
    String? entityType,
    int? entityId,
    String? query,
    bool includeLegacy = false,
    DmsVerificationStatus? verificationStatus,
  }) async {
    final q = <String, String>{
      if (folderId != null) 'folder_id': '$folderId',
      if (category != null && category.trim().isNotEmpty)
        'category': category.trim(),
      if (entityType != null && entityType.trim().isNotEmpty)
        'entity_type': entityType.trim(),
      if (entityId != null) 'entity_id': '$entityId',
      if (query != null && query.trim().isNotEmpty) 'q': query.trim(),
      if (includeLegacy) 'include_legacy': 'true',
      if (verificationStatus != null)
        'verification_status': verificationStatus.wireValue,
    };
    final res = await _client.getJson('/api/v1/dms/documents', query: q);
    final raw = res['documents'] as List<dynamic>? ?? const <dynamic>[];
    return <DmsDocument>[
      for (final item in raw)
        if (item is Map<String, dynamic>) DmsDocument.fromJson(item),
    ];
  }

  @override
  Future<DmsDocument> uploadDocument({
    required String title,
    String? description,
    String category = 'general',
    DmsVisibilityScope visibilityScope = DmsVisibilityScope.school,
    int? folderId,
    int? schoolClassId,
    int? schoolDivId,
    String? entityType,
    int? entityId,
    int? requirementId,
    String? expiresAt,
    int? reminderDaysBefore,
    required String filename,
    required List<int> bytes,
  }) async {
    final fields = <String, String>{
      'title': title.trim(),
      'category': category.trim(),
      'visibility_scope': visibilityScope.wireValue,
      if (description != null && description.trim().isNotEmpty)
        'description': description.trim(),
      if (folderId != null) 'folder_id': '$folderId',
      if (schoolClassId != null) 'school_class_id': '$schoolClassId',
      if (schoolDivId != null) 'school_div_id': '$schoolDivId',
      if (entityType != null && entityType.trim().isNotEmpty)
        'entity_type': entityType.trim(),
      if (entityId != null) 'entity_id': '$entityId',
      if (requirementId != null) 'requirement_id': '$requirementId',
      if (expiresAt != null && expiresAt.trim().isNotEmpty)
        'expires_at': expiresAt.trim(),
      if (reminderDaysBefore != null)
        'reminder_days_before': '$reminderDaysBefore',
    };
    final res = await _client.postMultipart(
      '/api/v1/dms/documents',
      fileField: 'file',
      filename: filename,
      bytes: bytes,
      fields: fields,
    );
    return DmsDocument.fromJson(
      res['document'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<List<DmsDocument>> batchUploadDocuments({
    required List<PickedFileData> files,
    String? titlePrefix,
    String? description,
    String category = 'general',
    DmsVisibilityScope visibilityScope = DmsVisibilityScope.school,
    int? folderId,
    int? schoolClassId,
    int? schoolDivId,
    String? entityType,
    int? entityId,
    int? requirementId,
    String? expiresAt,
    int? reminderDaysBefore,
  }) async {
    if (files.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'At least one file is required for batch upload.',
      );
    }

    final fields = <String, String>{
      'category': category.trim(),
      'visibility_scope': visibilityScope.wireValue,
      if (titlePrefix != null && titlePrefix.trim().isNotEmpty)
        'title_prefix': titlePrefix.trim(),
      if (description != null && description.trim().isNotEmpty)
        'description': description.trim(),
      if (folderId != null) 'folder_id': '$folderId',
      if (schoolClassId != null) 'school_class_id': '$schoolClassId',
      if (schoolDivId != null) 'school_div_id': '$schoolDivId',
      if (entityType != null && entityType.trim().isNotEmpty)
        'entity_type': entityType.trim(),
      if (entityId != null) 'entity_id': '$entityId',
      if (requirementId != null) 'requirement_id': '$requirementId',
      if (expiresAt != null && expiresAt.trim().isNotEmpty)
        'expires_at': expiresAt.trim(),
      if (reminderDaysBefore != null)
        'reminder_days_before': '$reminderDaysBefore',
    };

    if (files.length == 1 && _batchHttpClient == null) {
      final single = files.first;
      final res = await _client.postMultipart(
        '/api/v1/dms/documents/batch',
        fileField: 'files[]',
        filename: single.filename,
        bytes: single.bytes,
        fields: fields,
      );
      final raw = res['documents'] as List<dynamic>? ?? const <dynamic>[];
      return <DmsDocument>[
        for (final item in raw)
          if (item is Map<String, dynamic>) DmsDocument.fromJson(item),
      ];
    }

    final uri = AppConfig.buildApiUri(
      _client.baseUrl,
      '/api/v1/dms/documents/batch',
    );
    final request = http.MultipartRequest('POST', uri);
    request.headers['accept'] = 'application/json';
    final token = await _client.readStoredToken();
    if (token != null && token.isNotEmpty) {
      request.headers['authorization'] = 'Bearer $token';
    }
    request.fields.addAll(fields);
    for (final item in files) {
      request.files.add(
        http.MultipartFile.fromBytes(
          'files[]',
          item.bytes,
          filename: item.filename,
        ),
      );
    }

    final httpClient = _batchHttpClient ?? http.Client();
    try {
      final streamed = await httpClient
          .send(request)
          .timeout(const Duration(seconds: 45));
      final response = await http.Response.fromStream(streamed);
      final decoded = _decodeMap(response.body);
      if (response.statusCode < 200 || response.statusCode >= 300) {
        final err = decoded['error'];
        if (err is Map<String, dynamic>) {
          throw ApiException(
            statusCode: response.statusCode,
            code: (err['code'] as String?) ?? 'request_failed',
            message:
                (err['message'] as String?) ??
                'Batch upload failed (${response.statusCode}).',
          );
        }
        throw ApiException(
          statusCode: response.statusCode,
          code: 'request_failed',
          message: 'Batch upload failed (${response.statusCode}).',
        );
      }
      final raw = decoded['documents'] as List<dynamic>? ?? const <dynamic>[];
      return <DmsDocument>[
        for (final item in raw)
          if (item is Map<String, dynamic>) DmsDocument.fromJson(item),
      ];
    } finally {
      if (_batchHttpClient == null) {
        httpClient.close();
      }
    }
  }

  @override
  Future<DmsBatchMoveResult> batchMoveDocuments({
    required List<int> documentIds,
    int? targetFolderId,
  }) async {
    final res = await _client.postJson(
      '/api/v1/dms/documents/batch-move',
      <String, dynamic>{
        'document_ids': documentIds,
        'target_folder_id': targetFolderId,
      },
    );
    return DmsBatchMoveResult.fromJson(res);
  }

  @override
  Future<DmsDocument> getDocument(int documentId) async {
    final res = await _client.getJson('/api/v1/dms/documents/$documentId');
    return DmsDocument.fromJson(
      res['document'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<DmsDocument> updateDocument(
    int documentId, {
    String? title,
    String? description,
    String? category,
    DmsVisibilityScope? visibilityScope,
    int? folderId,
    bool clearFolderId = false,
    String? expiresAt,
    bool clearExpiresAt = false,
    int? reminderDaysBefore,
  }) async {
    final body = <String, dynamic>{
      if (title != null) 'title': title.trim(),
      if (description != null) 'description': description.trim(),
      if (category != null) 'category': category.trim(),
      if (visibilityScope != null)
        'visibility_scope': visibilityScope.wireValue,
      if (clearFolderId)
        'folder_id': null
      else if (folderId != null)
        'folder_id': folderId,
      if (clearExpiresAt)
        'expires_at': null
      else if (expiresAt != null)
        'expires_at': expiresAt.trim(),
      if (reminderDaysBefore != null)
        'reminder_days_before': reminderDaysBefore,
    };
    final res = await _client.patchJson(
      '/api/v1/dms/documents/$documentId',
      body,
    );
    return DmsDocument.fromJson(
      res['document'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<void> deleteDocument(int documentId) async {
    await _client.deleteJson('/api/v1/dms/documents/$documentId');
  }

  @override
  Future<DmsDocument> uploadVersion(
    int documentId, {
    required String filename,
    required List<int> bytes,
  }) async {
    final res = await _client.postMultipart(
      '/api/v1/dms/documents/$documentId/versions',
      fileField: 'file',
      filename: filename,
      bytes: bytes,
    );
    return DmsDocument.fromJson(
      res['document'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<DmsDownloadResult> downloadDocument(
    int documentId, {
    int? versionId,
  }) async {
    final res = await _client.getBytes(
      '/api/v1/dms/documents/$documentId/download',
      query: <String, String>{
        if (versionId != null) 'version_id': '$versionId',
      },
    );
    return _mapBytesResult(res, documentId);
  }

  @override
  Future<DmsDownloadResult> previewDocument(
    int documentId, {
    int? versionId,
    String? presignToken,
  }) async {
    final useToken = presignToken != null && presignToken.trim().isNotEmpty;
    final res = await _client.getBytes(
      '/api/v1/dms/documents/$documentId/preview',
      query: <String, String>{
        if (versionId != null) 'version_id': '$versionId',
        if (useToken) 'presign_token': presignToken.trim(),
      },
      requireAuth: !useToken,
    );
    return _mapBytesResult(res, documentId);
  }

  @override
  Future<DmsPresignResult> presignDocument(
    int documentId, {
    int? versionId,
  }) async {
    final res = await _client.getJson(
      '/api/v1/dms/documents/$documentId/presign',
      query: <String, String>{
        if (versionId != null) 'version_id': '$versionId',
      },
    );
    return DmsPresignResult.fromJson(res);
  }

  @override
  Future<DmsEntityLink> addLink(
    int documentId, {
    required DmsEntityType entityType,
    required int entityId,
  }) async {
    final res = await _client.postJson(
      '/api/v1/dms/documents/$documentId/links',
      <String, dynamic>{
        'entity_type': entityType.wireValue,
        'entity_id': entityId,
      },
    );
    return DmsEntityLink.fromJson(res['link'] as Map<String, dynamic>? ?? res);
  }

  @override
  Future<void> removeLink(int documentId, int linkId) async {
    await _client.deleteJson('/api/v1/dms/documents/$documentId/links/$linkId');
  }

  @override
  Future<List<DmsRequirement>> listRequirements({
    String? targetRole,
    int? schoolClassId,
    DmsVisibilityScope? departmentScope,
  }) async {
    final res = await _client.getJson(
      '/api/v1/dms/requirements',
      query: <String, String>{
        if (targetRole != null && targetRole.trim().isNotEmpty)
          'target_role': targetRole.trim(),
        if (schoolClassId != null) 'school_class_id': '$schoolClassId',
        if (departmentScope != null)
          'department_scope': departmentScope.wireValue,
      },
    );
    final raw = res['requirements'] as List<dynamic>? ?? const <dynamic>[];
    return <DmsRequirement>[
      for (final item in raw)
        if (item is Map<String, dynamic>) DmsRequirement.fromJson(item),
    ];
  }

  @override
  Future<DmsRequirement> createRequirement({
    required String targetRole,
    required String title,
    String category = 'compliance',
    DmsVisibilityScope departmentScope = DmsVisibilityScope.admissionsOffice,
    int? schoolClassId,
    bool isMandatory = true,
    bool requiresExpiry = false,
    bool requiresPhysicalOriginal = false,
  }) async {
    final res = await _client
        .postJson('/api/v1/dms/requirements', <String, dynamic>{
          'target_role': targetRole.trim().toLowerCase(),
          'title': title.trim(),
          'category': category.trim(),
          'department_scope': departmentScope.wireValue,
          if (schoolClassId != null) 'school_class_id': schoolClassId,
          'is_mandatory': isMandatory,
          'requires_expiry': requiresExpiry,
          'requires_physical_original': requiresPhysicalOriginal,
        });
    return DmsRequirement.fromJson(
      res['requirement'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<DmsVerificationQueueResult> getVerificationQueue() async {
    final res = await _client.getJson('/api/v1/dms/verification-queue');
    return DmsVerificationQueueResult.fromJson(res);
  }

  @override
  Future<DmsVerificationOutcome> verifyDocument(
    int documentId, {
    required DmsVerificationStatus status,
    String? rejectionReason,
    bool sendReminderNotice = false,
  }) async {
    final res = await _client
        .postJson('/api/v1/dms/documents/$documentId/verify', <String, dynamic>{
          'status': status.wireValue,
          if (rejectionReason != null && rejectionReason.trim().isNotEmpty)
            'rejection_reason': rejectionReason.trim(),
          'send_reminder_notice': sendReminderNotice,
        });
    return DmsVerificationOutcome.fromJson(res);
  }

  @override
  Future<List<DmsCustodyRecord>> listCustodyRecords({
    DmsCustodyStatus? status,
    String? ownerEntityType,
    int? ownerEntityId,
  }) async {
    final res = await _client.getJson(
      '/api/v1/dms/custody',
      query: <String, String>{
        if (status != null) 'custody_status': status.wireValue,
        if (ownerEntityType != null && ownerEntityType.trim().isNotEmpty)
          'owner_entity_type': ownerEntityType.trim(),
        if (ownerEntityId != null) 'owner_entity_id': '$ownerEntityId',
      },
    );
    final raw = res['custody_records'] as List<dynamic>? ?? const <dynamic>[];
    return <DmsCustodyRecord>[
      for (final item in raw)
        if (item is Map<String, dynamic>) DmsCustodyRecord.fromJson(item),
    ];
  }

  @override
  Future<DmsCustodyRecord> createCustodyRecord({
    required String ownerEntityType,
    required int ownerEntityId,
    required String itemTitle,
    required String vaultRackCode,
    int? documentId,
    String? notes,
  }) async {
    final res = await _client.postJson('/api/v1/dms/custody', <String, dynamic>{
      'owner_entity_type': ownerEntityType.trim(),
      'owner_entity_id': ownerEntityId,
      'item_title': itemTitle.trim(),
      'vault_rack_code': vaultRackCode.trim(),
      if (documentId != null) 'document_id': documentId,
      if (notes != null && notes.trim().isNotEmpty) 'notes': notes.trim(),
    });
    return DmsCustodyRecord.fromJson(
      res['custody'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<DmsCustodyRecord> updateCustodyRecord(
    int custodyId, {
    DmsCustodyStatus? custodyStatus,
    String? vaultRackCode,
    String? returnedToName,
    String? notes,
  }) async {
    final res = await _client
        .patchJson('/api/v1/dms/custody/$custodyId', <String, dynamic>{
          if (custodyStatus != null) 'custody_status': custodyStatus.wireValue,
          if (vaultRackCode != null && vaultRackCode.trim().isNotEmpty)
            'vault_rack_code': vaultRackCode.trim(),
          if (returnedToName != null && returnedToName.trim().isNotEmpty)
            'returned_to_name': returnedToName.trim(),
          if (notes != null) 'notes': notes.trim(),
        });
    return DmsCustodyRecord.fromJson(
      res['custody'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<List<DmsDispatchEntry>> listDispatches({
    DmsDispatchDirection? direction,
    DmsDispatchStatus? status,
    String? academicYear,
  }) async {
    final res = await _client.getJson(
      '/api/v1/dms/dispatch',
      query: <String, String>{
        if (direction != null) 'direction': direction.wireValue,
        if (status != null) 'status': status.wireValue,
        if (academicYear != null && academicYear.trim().isNotEmpty)
          'academic_year': academicYear.trim(),
      },
    );
    final raw = res['dispatch_entries'] as List<dynamic>? ?? const <dynamic>[];
    return <DmsDispatchEntry>[
      for (final item in raw)
        if (item is Map<String, dynamic>) DmsDispatchEntry.fromJson(item),
    ];
  }

  @override
  Future<DmsDispatchEntry> createDispatch({
    required DmsDispatchDirection direction,
    required String subject,
    required String counterpartyName,
    String academicYear = '2026-27',
    String category = 'general',
    String? counterpartyRef,
    int? documentId,
    int? assignedToPrimeId,
    String? dueDate,
    DmsDispatchStatus? status,
  }) async {
    final res = await _client
        .postJson('/api/v1/dms/dispatch', <String, dynamic>{
          'direction': direction.wireValue,
          'academic_year': academicYear.trim(),
          'category': category.trim(),
          'subject': subject.trim(),
          'counterparty_name': counterpartyName.trim(),
          if (counterpartyRef != null && counterpartyRef.trim().isNotEmpty)
            'counterparty_ref': counterpartyRef.trim(),
          if (documentId != null) 'document_id': documentId,
          if (assignedToPrimeId != null)
            'assigned_to_prime_id': assignedToPrimeId,
          if (dueDate != null && dueDate.trim().isNotEmpty)
            'due_date': dueDate.trim(),
          if (status != null) 'status': status.wireValue,
        });
    return DmsDispatchEntry.fromJson(
      res['dispatch'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<DmsDispatchEntry> updateDispatch(
    int dispatchId, {
    DmsDispatchStatus? status,
    String? subject,
    int? assignedToPrimeId,
    String? dueDate,
    int? documentId,
  }) async {
    final res = await _client
        .patchJson('/api/v1/dms/dispatch/$dispatchId', <String, dynamic>{
          if (status != null) 'status': status.wireValue,
          if (subject != null && subject.trim().isNotEmpty)
            'subject': subject.trim(),
          if (assignedToPrimeId != null)
            'assigned_to_prime_id': assignedToPrimeId,
          if (dueDate != null) 'due_date': dueDate.trim(),
          if (documentId != null) 'document_id': documentId,
        });
    return DmsDispatchEntry.fromJson(
      res['dispatch'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<DmsGenerationResult> generateOfficialRecord({
    required DmsOfficialTemplate templateType,
    String? targetEntityType,
    required int targetEntityId,
    String academicYear = '2026-27',
    int? folderId,
    String? notes,
    bool forceDuplicate = false,
  }) async {
    final res = await _client
        .postJson('/api/v1/dms/generate', <String, dynamic>{
          'template_type': templateType.wireValue,
          'target_entity_type':
              (targetEntityType != null && targetEntityType.trim().isNotEmpty)
                  ? targetEntityType.trim()
                  : templateType.defaultEntityType.wireValue,
          'target_entity_id': targetEntityId,
          'academic_year': academicYear.trim(),
          if (folderId != null) 'folder_id': folderId,
          if (notes != null && notes.trim().isNotEmpty) 'notes': notes.trim(),
          if (forceDuplicate) 'force_duplicate': true,
        });
    return DmsGenerationResult.fromJson(res);
  }

  @override
  Future<DmsPublicVerificationResult> verifyGeneratedRecord(
    String verificationToken,
  ) async {
    final clean = verificationToken.trim();
    final res = await _client.getJson(
      '/api/v1/dms/verify/$clean',
      requireAuth: false,
    );
    return DmsPublicVerificationResult.fromJson(res);
  }

  @override
  Future<DmsExpiringRadarResult> getExpiringDocuments({
    int withinDays = 30,
  }) async {
    final res = await _client.getJson(
      '/api/v1/dms/expiring',
      query: <String, String>{'within_days': '$withinDays'},
    );
    return DmsExpiringRadarResult.fromJson(res);
  }

  @override
  Future<DmsStorageConfig> getStorageConfig() async {
    final res = await _client.getJson('/api/v1/dms/storage/config');
    return DmsStorageConfig.fromJson(res);
  }

  @override
  Future<DmsStorageConfig> updateStorageConfig(
    Map<String, dynamic> payload,
  ) async {
    final res = await _client.putJson('/api/v1/dms/storage/config', payload);
    return DmsStorageConfig.fromJson(res);
  }

  @override
  Future<DmsStorageTestResult> testStorageConnection([
    Map<String, dynamic>? payload,
  ]) async {
    final res = await _client.postJson(
      '/api/v1/dms/storage/test',
      payload ?? const <String, dynamic>{},
    );
    return DmsStorageTestResult.fromJson(res);
  }

  @override
  Future<DmsStorageIntegrityResult> verifyStorageIntegrity({
    int limit = 50,
  }) async {
    final res = await _client.postJson(
      '/api/v1/dms/storage/verify-integrity?limit=$limit',
      const <String, dynamic>{},
    );
    return DmsStorageIntegrityResult.fromJson(res);
  }

  @override
  Future<DmsNgoStarterResult> seedNgoStarterPack() async {
    final res = await _client.postJson(
      '/api/v1/dms/org-profile/seed-ngo-starter',
      const <String, dynamic>{},
    );
    return DmsNgoStarterResult.fromJson(res);
  }

  DmsDownloadResult _mapBytesResult(ApiBytesResponse res, int documentId) {
    final disposition = res.header('content-disposition') ?? '';
    final match = RegExp(r'filename="([^"]+)"').firstMatch(disposition);
    final filename = match?.group(1) ?? 'document_$documentId';
    final mimeType = res.header('content-type') ?? 'application/octet-stream';
    final etag = (res.header('etag') ?? '').replaceAll('"', '');
    return DmsDownloadResult(
      bytes: res.bytes,
      filename: filename,
      mimeType: mimeType,
      sha256: etag,
    );
  }

  Map<String, dynamic> _decodeMap(String body) {
    if (body.trim().isEmpty) return const <String, dynamic>{};
    try {
      final decoded = jsonDecode(body);
      if (decoded is Map<String, dynamic>) return decoded;
    } catch (_) {}
    return const <String, dynamic>{};
  }
}
