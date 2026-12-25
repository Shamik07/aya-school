import 'dms_models.dart';
import 'file_picker_adapter.dart';

abstract interface class DmsApi {
  Future<List<DmsFolder>> listFolders({int? parentFolderId, String? category});

  Future<DmsFolder> createFolder({
    required String name,
    String category = 'general',
    DmsVisibilityScope visibilityScope = DmsVisibilityScope.school,
    int? parentFolderId,
    int? schoolClassId,
    int? schoolDivId,
  });

  Future<DmsFolder> updateFolder(
    int folderId, {
    String? name,
    String? category,
    DmsVisibilityScope? visibilityScope,
    int? parentFolderId,
    bool clearParentFolderId = false,
    bool isDeleted = false,
  });

  Future<List<DmsDocument>> listDocuments({
    int? folderId,
    String? category,
    String? entityType,
    int? entityId,
    String? query,
    bool includeLegacy = false,
    DmsVerificationStatus? verificationStatus,
  });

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
  });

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
  });

  Future<DmsBatchMoveResult> batchMoveDocuments({
    required List<int> documentIds,
    int? targetFolderId,
  });

  Future<DmsDocument> getDocument(int documentId);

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
  });

  Future<void> deleteDocument(int documentId);

  Future<DmsDocument> uploadVersion(
    int documentId, {
    required String filename,
    required List<int> bytes,
  });

  Future<DmsDownloadResult> downloadDocument(int documentId, {int? versionId});

  Future<DmsDownloadResult> previewDocument(
    int documentId, {
    int? versionId,
    String? presignToken,
  });

  Future<DmsPresignResult> presignDocument(int documentId, {int? versionId});

  Future<DmsEntityLink> addLink(
    int documentId, {
    required DmsEntityType entityType,
    required int entityId,
  });

  Future<void> removeLink(int documentId, int linkId);

  Future<List<DmsRequirement>> listRequirements({
    String? targetRole,
    int? schoolClassId,
    DmsVisibilityScope? departmentScope,
  });

  Future<DmsRequirement> createRequirement({
    required String targetRole,
    required String title,
    String category = 'compliance',
    DmsVisibilityScope departmentScope = DmsVisibilityScope.admissionsOffice,
    int? schoolClassId,
    bool isMandatory = true,
    bool requiresExpiry = false,
    bool requiresPhysicalOriginal = false,
  });

  Future<DmsVerificationQueueResult> getVerificationQueue();

  Future<DmsVerificationOutcome> verifyDocument(
    int documentId, {
    required DmsVerificationStatus status,
    String? rejectionReason,
    bool sendReminderNotice = false,
  });

  Future<List<DmsCustodyRecord>> listCustodyRecords({
    DmsCustodyStatus? status,
    String? ownerEntityType,
    int? ownerEntityId,
  });

  Future<DmsCustodyRecord> createCustodyRecord({
    required String ownerEntityType,
    required int ownerEntityId,
    required String itemTitle,
    required String vaultRackCode,
    int? documentId,
    String? notes,
  });

  Future<DmsCustodyRecord> updateCustodyRecord(
    int custodyId, {
    DmsCustodyStatus? custodyStatus,
    String? vaultRackCode,
    String? returnedToName,
    String? notes,
  });

  Future<List<DmsDispatchEntry>> listDispatches({
    DmsDispatchDirection? direction,
    DmsDispatchStatus? status,
    String? academicYear,
  });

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
  });

  Future<DmsDispatchEntry> updateDispatch(
    int dispatchId, {
    DmsDispatchStatus? status,
    String? subject,
    int? assignedToPrimeId,
    String? dueDate,
    int? documentId,
  });

  Future<DmsGenerationResult> generateOfficialRecord({
    required DmsOfficialTemplate templateType,
    String? targetEntityType,
    required int targetEntityId,
    String academicYear = '2026-27',
    int? folderId,
    String? notes,
    bool forceDuplicate = false,
  });

  Future<DmsPublicVerificationResult> verifyGeneratedRecord(
    String verificationToken,
  );

  Future<DmsExpiringRadarResult> getExpiringDocuments({int withinDays = 30});

  Future<DmsStorageConfig> getStorageConfig();

  Future<DmsStorageConfig> updateStorageConfig(Map<String, dynamic> payload);

  Future<DmsStorageTestResult> testStorageConnection([
    Map<String, dynamic>? payload,
  ]);

  Future<DmsStorageIntegrityResult> verifyStorageIntegrity({int limit = 50});

  Future<DmsNgoStarterResult> seedNgoStarterPack();
}
