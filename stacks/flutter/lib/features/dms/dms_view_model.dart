import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/config/org_vocabulary.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_download_adapter.dart';
import '../../core/dms/file_picker_adapter.dart';

enum DmsWorkspaceTab {
  vault('Vault Explorer'),
  verification('Verification Queue'),
  custody('Original Custody'),
  dispatch('Dak Dispatch'),
  studio('Certificate Studio'),
  radar('Compliance Radar');

  const DmsWorkspaceTab(this.label);

  final String label;
}

class DmsViewModel extends BaseViewModel {
  DmsViewModel(
    this._authApi,
    this._dmsApi,
    this._fileDownloader,
    this._diagnostics,
  );

  final AuthApi _authApi;
  final DmsApi _dmsApi;
  final FileDownloadAdapter _fileDownloader;
  final Diagnostics _diagnostics;

  DmsApi get dmsApi => _dmsApi;
  FileDownloadAdapter get fileDownloader => _fileDownloader;
  Diagnostics get diagnostics => _diagnostics;

  DmsWorkspaceTab activeTab = DmsWorkspaceTab.vault;

  List<DmsFolder> folders = const [];
  List<DmsFolder> folderTree = const [];
  List<DmsDocument> documents = const [];
  List<DmsRequirement> requirements = const [];
  DmsVerificationQueueResult? verificationQueue;
  List<DmsCustodyRecord> custodyRecords = const [];
  List<DmsDispatchEntry> dispatchEntries = const [];
  DmsExpiringRadarResult? expiringRadar;
  DmsGenerationResult? lastGeneratedResult;
  DmsPublicVerificationResult? lastVerifiedTokenResult;

  int? selectedFolderId;
  String? selectedCategory;
  DmsVisibilityScope? selectedScopeFilter;
  String searchQuery = '';
  bool includeLegacy = false;

  DmsDocument? inspectedDocument;
  DmsDocument? selectedPendingDoc;
  final Set<int> selectedDocIds = <int>{};

  DmsCustodyStatus? custodyFilter;
  DmsDispatchDirection? dispatchDirectionFilter;
  String? dispatchCategoryFilter;
  String radarBucketFilter = 'all';
  int radarWindowDays = 30;

  bool hasLoaded = false;
  bool isSubmitting = false;
  DmsStorageConfig? storageConfig;
  String? errorMessage;
  String? actionMessage;
  int _loadCounter = 0;
  int _custodyRequestId = 0;
  int _radarRequestId = 0;

  ActiveContext? get activeContext => _authApi.currentSession?.activeContext;

  bool get isReadAuditTrustee => activeContext?.role == AyaRole.trustee;

  bool get canWrite => DmsRbacPolicy.canWriteDms(activeContext);

  bool get canSelfSubmitChecklist =>
      (activeContext?.role.isStudentOrGuardian ?? false) &&
      requirements.isNotEmpty;

  bool get isBackOfficeOrAdminReader => DmsRbacPolicy.isBackOfficeOrAdmin(
    activeContext,
    allowTrusteeReadAudit: true,
  );

  bool get isBackOfficeOrAdminWriter =>
      DmsRbacPolicy.isBackOfficeOrAdmin(activeContext);

  bool get canManageCustodyTab =>
      isReadAuditTrustee ||
      DmsRbacPolicy.canManageAdmissionsCustody(activeContext);

  bool get canManageDispatchTab =>
      isReadAuditTrustee || DmsRbacPolicy.canManageDispatch(activeContext);

  bool get canManageRadarTab =>
      isReadAuditTrustee ||
      DmsRbacPolicy.canManageComplianceRadar(activeContext);

  List<DmsWorkspaceTab> get availableTabs {
    if (!isBackOfficeOrAdminReader) {
      return const <DmsWorkspaceTab>[DmsWorkspaceTab.vault];
    }
    final hasGeneratorTemplates = permittedTemplates.isNotEmpty;
    return <DmsWorkspaceTab>[
      DmsWorkspaceTab.vault,
      DmsWorkspaceTab.verification,
      if (canManageCustodyTab) DmsWorkspaceTab.custody,
      if (canManageDispatchTab) DmsWorkspaceTab.dispatch,
      if (hasGeneratorTemplates || isReadAuditTrustee) DmsWorkspaceTab.studio,
      if (canManageRadarTab) DmsWorkspaceTab.radar,
    ];
  }

  List<AyaStaffDepartment> get permittedDepartmentPills =>
      DmsRbacPolicy.permittedDepartmentPills(activeContext);

  List<DmsVisibilityScope> get permittedVisibilityScopes =>
      DmsRbacPolicy.permittedVisibilityScopes(activeContext);

  DmsVisibilityScope get defaultUploadScope =>
      DmsRbacPolicy.defaultUploadScope(activeContext);

  OrgVocabulary get vocabulary =>
      OrgVocabulary(AyaOrgProfile.fromWire(storageConfig?.orgProfile));

  int get maxUploadBytes => storageConfig?.maxUploadBytes ?? (10 * 1024 * 1024);

  int get maxUploadMiB =>
      (maxUploadBytes / (1024 * 1024)).round().clamp(1, 100);

  bool get isByoStorage => storageConfig?.isByoStorage ?? false;

  String get storageBadgeLabel {
    final cfg = storageConfig;
    if (cfg == null) return 'Aya Managed';
    if (cfg.displayLabel != null && cfg.displayLabel!.trim().isNotEmpty) {
      return cfg.displayLabel!.trim();
    }
    return switch (cfg.storageDriver) {
      'google_drive' => 'Google Drive',
      's3_custom' => 'Custom S3',
      _ => 'Aya Managed',
    };
  }

  List<DmsOfficialTemplate> get permittedTemplates {
    final base = DmsRbacPolicy.permittedTemplates(activeContext);
    if (vocabulary.isNgoGeneral) {
      return base
          .where((tpl) => tpl.isNgoTemplate || tpl.isSharedTemplate)
          .toList();
    }
    return base.where((tpl) => !tpl.isNgoTemplate).toList();
  }

  int get totalVersions =>
      documents.fold<int>(0, (sum, doc) => sum + doc.versionCount);

  List<DmsDocument> get filteredDocuments {
    if (selectedScopeFilter == null) return documents;
    return documents
        .where((d) => d.visibilityScope == selectedScopeFilter)
        .toList();
  }

  DmsFolder? get selectedFolder {
    if (selectedFolderId == null) return null;
    return folders.where((f) => f.folderId == selectedFolderId).firstOrNull;
  }

  List<AppBreadcrumbNode> get currentBreadcrumbs {
    final nodes = <AppBreadcrumbNode>[
      const AppBreadcrumbNode(
        id: 'root',
        label: 'All Documents',
        icon: Icons.folder_special_outlined,
      ),
    ];
    final current = selectedFolder;
    if (current != null) {
      if (current.breadcrumbs.isNotEmpty) {
        for (final crumb in current.breadcrumbs) {
          nodes.add(
            AppBreadcrumbNode(
              id: '${crumb.folderId}',
              label: crumb.name,
              icon: Icons.folder_outlined,
            ),
          );
        }
      } else {
        nodes.add(
          AppBreadcrumbNode(
            id: '${current.folderId}',
            label: current.name,
            icon: Icons.folder_outlined,
          ),
        );
      }
    }
    return nodes;
  }

  Future<void> setWorkspaceTab(DmsWorkspaceTab tab) async {
    if (activeTab == tab) return;
    activeTab = tab;
    notifyListeners();
    await load();
  }

  Future<void> load() async {
    final schoolId = _authApi.currentSession?.activeContext.schoolId;
    if (schoolId == null || schoolId <= 0) return;
    final requestId = ++_loadCounter;
    errorMessage = null;
    setBusy(true);
    try {
      final loadedFolders = await _dmsApi.listFolders();
      final loadedDocs = await _dmsApi.listDocuments(
        folderId: selectedFolderId,
        category: selectedCategory,
        query: searchQuery.trim().isEmpty ? null : searchQuery.trim(),
        includeLegacy: includeLegacy,
      );
      List<DmsRequirement> loadedReqs = const [];
      try {
        loadedReqs = await _dmsApi.listRequirements();
      } catch (_) {}

      DmsStorageConfig? loadedStorageConfig = storageConfig;
      try {
        loadedStorageConfig = await _dmsApi.getStorageConfig();
      } catch (_) {}

      DmsVerificationQueueResult? loadedQueue;
      List<DmsCustodyRecord> loadedCustody = custodyRecords;
      List<DmsDispatchEntry> loadedDispatches = dispatchEntries;
      DmsExpiringRadarResult? loadedRadar = expiringRadar;

      if (isBackOfficeOrAdminReader) {
        if (activeTab == DmsWorkspaceTab.verification ||
            verificationQueue == null) {
          loadedQueue = await _dmsApi.getVerificationQueue();
        } else {
          loadedQueue = verificationQueue;
        }
        if (canManageCustodyTab &&
            (activeTab == DmsWorkspaceTab.custody || custodyRecords.isEmpty)) {
          loadedCustody = await _dmsApi.listCustodyRecords(
            status: custodyFilter,
          );
        }
        if (canManageDispatchTab &&
            (activeTab == DmsWorkspaceTab.dispatch ||
                dispatchEntries.isEmpty)) {
          loadedDispatches = await _dmsApi.listDispatches(
            direction: dispatchDirectionFilter,
          );
        }
        if (canManageRadarTab &&
            (activeTab == DmsWorkspaceTab.radar || expiringRadar == null)) {
          loadedRadar = await _dmsApi.getExpiringDocuments(
            withinDays: radarWindowDays,
          );
        }
      }

      if (requestId != _loadCounter) return;
      folders = loadedFolders;
      folderTree = DmsFolder.buildTree(loadedFolders);
      documents = loadedDocs;
      requirements = loadedReqs;
      storageConfig = loadedStorageConfig;
      verificationQueue = loadedQueue;
      custodyRecords = loadedCustody;
      dispatchEntries = loadedDispatches;
      expiringRadar = loadedRadar;

      if (inspectedDocument != null) {
        inspectedDocument =
            loadedDocs
                .where((d) => d.documentId == inspectedDocument!.documentId)
                .firstOrNull;
      }
      if (loadedQueue != null) {
        if (selectedPendingDoc != null) {
          selectedPendingDoc =
              loadedQueue.pendingDocuments
                  .where((d) => d.documentId == selectedPendingDoc!.documentId)
                  .firstOrNull;
        }
        selectedPendingDoc ??= loadedQueue.pendingDocuments.firstOrNull;
      }
      selectedDocIds.removeWhere(
        (id) => !loadedDocs.any((d) => d.documentId == id),
      );

      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.dmsReadSucceeded);
    } catch (error, stackTrace) {
      if (requestId != _loadCounter) return;
      errorMessage = 'Could not load documents. Please try again.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (requestId == _loadCounter) setBusy(false);
    }
  }

  Future<void> selectFolder(int? folderId) async {
    if (selectedFolderId == folderId) return;
    selectedFolderId = folderId;
    selectedDocIds.clear();
    await load();
  }

  Future<void> selectCategory(String? category) async {
    if (selectedCategory == category) return;
    selectedCategory = category;
    await load();
  }

  void selectScopeFilter(DmsVisibilityScope? scope) {
    selectedScopeFilter = selectedScopeFilter == scope ? null : scope;
    notifyListeners();
  }

  Future<void> setSearchQuery(String query) async {
    if (searchQuery == query) return;
    searchQuery = query;
    await load();
  }

  Future<void> toggleIncludeLegacy(bool value) async {
    if (includeLegacy == value) return;
    includeLegacy = value;
    await load();
  }

  void toggleDocSelection(int documentId) {
    if (selectedDocIds.contains(documentId)) {
      selectedDocIds.remove(documentId);
    } else {
      selectedDocIds.add(documentId);
    }
    notifyListeners();
  }

  void clearDocSelection() {
    selectedDocIds.clear();
    notifyListeners();
  }

  Future<void> inspectDocument(DmsDocument? doc) async {
    if (doc == null) {
      inspectedDocument = null;
      notifyListeners();
      return;
    }
    if (doc.isLegacy) {
      inspectedDocument = doc;
      notifyListeners();
      return;
    }
    try {
      inspectedDocument = await _dmsApi.getDocument(doc.documentId);
      _diagnostics.record(DiagnosticEvent.dmsReadSucceeded);
    } catch (_) {
      inspectedDocument = doc;
    }
    notifyListeners();
  }

  void selectPendingDocument(DmsDocument? doc) {
    selectedPendingDoc = doc;
    notifyListeners();
  }

  Future<bool> createFolder({
    required String name,
    required String category,
    required DmsVisibilityScope visibilityScope,
    int? parentFolderId,
  }) async {
    if (!canWrite) return false;
    actionMessage = null;
    isSubmitting = true;
    notifyListeners();
    try {
      await _dmsApi.createFolder(
        name: name,
        category: category,
        visibilityScope: visibilityScope,
        parentFolderId: parentFolderId,
      );
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      await load();
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not create folder.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSubmitting = false;
      notifyListeners();
    }
  }

  Future<bool> updateFolder(
    int folderId, {
    String? name,
    int? parentFolderId,
    bool clearParentFolderId = false,
  }) async {
    if (!canWrite) return false;
    actionMessage = null;
    isSubmitting = true;
    notifyListeners();
    try {
      await _dmsApi.updateFolder(
        folderId,
        name: name,
        parentFolderId: parentFolderId,
        clearParentFolderId: clearParentFolderId,
      );
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      await load();
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not update folder.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSubmitting = false;
      notifyListeners();
    }
  }

  Future<bool> uploadDocument({
    required String title,
    String? description,
    required String category,
    required DmsVisibilityScope visibilityScope,
    int? folderId,
    String? entityType,
    int? entityId,
    int? requirementId,
    String? expiresAt,
    required String filename,
    required List<int> bytes,
  }) async {
    final allowWrite =
        canWrite ||
        ((activeContext?.role.isStudentOrGuardian ?? false) &&
            requirementId != null);
    if (!allowWrite) return false;
    actionMessage = null;
    isSubmitting = true;
    notifyListeners();
    try {
      await _dmsApi.uploadDocument(
        title: title,
        description: description,
        category: category,
        visibilityScope: visibilityScope,
        folderId: folderId,
        entityType: entityType,
        entityId: entityId,
        requirementId: requirementId,
        expiresAt: expiresAt,
        filename: filename,
        bytes: bytes,
      );
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      await load();
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not upload document. Check file type and size.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSubmitting = false;
      notifyListeners();
    }
  }

  Future<bool> batchUploadDocuments({
    required List<PickedFileData> files,
    String? titlePrefix,
    String? description,
    required String category,
    required DmsVisibilityScope visibilityScope,
    int? folderId,
    String? entityType,
    int? entityId,
    int? requirementId,
    String? expiresAt,
  }) async {
    if (!canWrite || files.isEmpty) return false;
    actionMessage = null;
    isSubmitting = true;
    notifyListeners();
    try {
      await _dmsApi.batchUploadDocuments(
        files: files,
        titlePrefix: titlePrefix,
        description: description,
        category: category,
        visibilityScope: visibilityScope,
        folderId: folderId,
        entityType: entityType,
        entityId: entityId,
        requirementId: requirementId,
        expiresAt: expiresAt,
      );
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      await load();
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not complete batch upload.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSubmitting = false;
      notifyListeners();
    }
  }

  Future<bool> batchMoveSelected(int? targetFolderId) async {
    if (!canWrite || selectedDocIds.isEmpty) return false;
    actionMessage = null;
    isSubmitting = true;
    notifyListeners();
    try {
      await _dmsApi.batchMoveDocuments(
        documentIds: selectedDocIds.toList(),
        targetFolderId: targetFolderId,
      );
      selectedDocIds.clear();
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      await load();
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not move selected documents.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSubmitting = false;
      notifyListeners();
    }
  }

  Future<bool> createRequirement({
    required String targetRole,
    required String title,
    required String category,
    required DmsVisibilityScope departmentScope,
    bool isMandatory = true,
    bool requiresExpiry = false,
    bool requiresPhysicalOriginal = false,
  }) async {
    if (!isBackOfficeOrAdminWriter) return false;
    isSubmitting = true;
    notifyListeners();
    try {
      await _dmsApi.createRequirement(
        targetRole: targetRole,
        title: title,
        category: category,
        departmentScope: departmentScope,
        isMandatory: isMandatory,
        requiresExpiry: requiresExpiry,
        requiresPhysicalOriginal: requiresPhysicalOriginal,
      );
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      await load();
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not create checklist requirement.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSubmitting = false;
      notifyListeners();
    }
  }

  Future<DmsVerificationOutcome?> verifyPendingDocument(
    int documentId, {
    required DmsVerificationStatus status,
    String? rejectionReason,
    bool sendReminderNotice = false,
  }) async {
    if (!isBackOfficeOrAdminWriter) return null;
    isSubmitting = true;
    notifyListeners();
    try {
      final outcome = await _dmsApi.verifyDocument(
        documentId,
        status: status,
        rejectionReason: rejectionReason,
        sendReminderNotice: sendReminderNotice,
      );
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      verificationQueue = await _dmsApi.getVerificationQueue();
      selectedPendingDoc = verificationQueue?.pendingDocuments.firstOrNull;
      await load();
      return outcome;
    } catch (error, stackTrace) {
      actionMessage = 'Could not verify document.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      isSubmitting = false;
      notifyListeners();
    }
  }

  Future<void> setCustodyFilter(DmsCustodyStatus? status) async {
    final prev = custodyFilter;
    final reqId = ++_custodyRequestId;
    custodyFilter = status;
    notifyListeners();
    try {
      final loaded = await _dmsApi.listCustodyRecords(status: status);
      if (reqId != _custodyRequestId) return;
      custodyRecords = loaded;
    } catch (error, stackTrace) {
      if (reqId != _custodyRequestId) return;
      custodyFilter = prev;
      actionMessage = 'Could not load custody records.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsReadFailed,
        error,
        stackTrace,
      );
    }
    notifyListeners();
  }

  Future<bool> createCustodyRecord({
    required String ownerEntityType,
    required int ownerEntityId,
    required String itemTitle,
    required String vaultRackCode,
    int? documentId,
    String? notes,
  }) async {
    if (!isBackOfficeOrAdminWriter) return false;
    isSubmitting = true;
    notifyListeners();
    try {
      await _dmsApi.createCustodyRecord(
        ownerEntityType: ownerEntityType,
        ownerEntityId: ownerEntityId,
        itemTitle: itemTitle,
        vaultRackCode: vaultRackCode,
        documentId: documentId,
        notes: notes,
      );
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      custodyRecords = await _dmsApi.listCustodyRecords(status: custodyFilter);
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not log physical custody intake.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSubmitting = false;
      notifyListeners();
    }
  }

  Future<bool> markCustodyReturned({
    required int custodyId,
    required String returnedToName,
    String? notes,
  }) async {
    if (!isBackOfficeOrAdminWriter) return false;
    isSubmitting = true;
    notifyListeners();
    try {
      await _dmsApi.updateCustodyRecord(
        custodyId,
        custodyStatus: DmsCustodyStatus.returned,
        returnedToName: returnedToName,
        notes: notes,
      );
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      custodyRecords = await _dmsApi.listCustodyRecords(status: custodyFilter);
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not mark physical original as returned.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSubmitting = false;
      notifyListeners();
    }
  }

  Future<void> setDispatchDirection(DmsDispatchDirection? direction) async {
    dispatchDirectionFilter = direction;
    notifyListeners();
    dispatchEntries = await _dmsApi.listDispatches(direction: direction);
    notifyListeners();
  }

  void setDispatchCategory(String? category) {
    dispatchCategoryFilter = category;
    notifyListeners();
  }

  List<DmsDispatchEntry> get filteredDispatches {
    if (dispatchCategoryFilter == null) return dispatchEntries;
    return dispatchEntries
        .where((e) => e.category == dispatchCategoryFilter)
        .toList();
  }

  Future<DmsDispatchEntry?> createDispatchEntry({
    required DmsDispatchDirection direction,
    required String category,
    required String subject,
    required String counterpartyName,
    String? counterpartyRef,
    int? documentId,
    String? dueDate,
  }) async {
    if (!isBackOfficeOrAdminWriter) return null;
    isSubmitting = true;
    notifyListeners();
    try {
      final created = await _dmsApi.createDispatch(
        direction: direction,
        category: category,
        subject: subject,
        counterpartyName: counterpartyName,
        counterpartyRef: counterpartyRef,
        documentId: documentId,
        dueDate: dueDate,
      );
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      dispatchEntries = await _dmsApi.listDispatches(
        direction: dispatchDirectionFilter,
      );
      return created;
    } catch (error, stackTrace) {
      actionMessage = 'Could not log dispatch register entry.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      isSubmitting = false;
      notifyListeners();
    }
  }

  Future<bool> updateDispatchStatus(
    int dispatchId,
    DmsDispatchStatus nextStatus,
  ) async {
    if (!isBackOfficeOrAdminWriter) return false;
    isSubmitting = true;
    notifyListeners();
    try {
      await _dmsApi.updateDispatch(dispatchId, status: nextStatus);
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      dispatchEntries = await _dmsApi.listDispatches(
        direction: dispatchDirectionFilter,
      );
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not update dispatch status.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSubmitting = false;
      notifyListeners();
    }
  }

  Future<DmsGenerationResult?> generateOfficialRecord({
    required DmsOfficialTemplate templateType,
    String? targetEntityType,
    required int targetEntityId,
    String academicYear = '2026-27',
    int? folderId,
    String? notes,
  }) async {
    if (!isBackOfficeOrAdminWriter) return null;
    actionMessage = null;
    isSubmitting = true;
    notifyListeners();
    try {
      final result = await _dmsApi.generateOfficialRecord(
        templateType: templateType,
        targetEntityType: targetEntityType,
        targetEntityId: targetEntityId,
        academicYear: academicYear,
        folderId: folderId,
        notes: notes,
      );
      lastGeneratedResult = result;
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      dispatchEntries = await _dmsApi.listDispatches(
        direction: dispatchDirectionFilter,
      );
      await load();
      return result;
    } catch (error, stackTrace) {
      actionMessage = 'Could not generate official school record.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      isSubmitting = false;
      notifyListeners();
    }
  }

  Future<DmsPublicVerificationResult?> verifyQrToken(String token) async {
    actionMessage = null;
    isSubmitting = true;
    notifyListeners();
    try {
      final result = await _dmsApi.verifyGeneratedRecord(token);
      lastVerifiedTokenResult = result;
      _diagnostics.record(DiagnosticEvent.dmsReadSucceeded);
      return result;
    } catch (error, stackTrace) {
      actionMessage = 'Token verification failed or record not found.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsReadFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      isSubmitting = false;
      notifyListeners();
    }
  }

  void setRadarBucketFilter(String bucket) {
    radarBucketFilter = bucket;
    notifyListeners();
  }

  Future<void> setRadarWindowDays(int days) async {
    if (!const <int>[7, 14, 30, 60].contains(days)) return;
    if (radarWindowDays == days) return;
    final prev = radarWindowDays;
    final reqId = ++_radarRequestId;
    radarWindowDays = days;
    notifyListeners();
    try {
      final loaded = await _dmsApi.getExpiringDocuments(withinDays: days);
      if (reqId != _radarRequestId) return;
      expiringRadar = loaded;
    } catch (error, stackTrace) {
      if (reqId != _radarRequestId) return;
      radarWindowDays = prev;
      actionMessage = 'Could not refresh renewal alerts.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsReadFailed,
        error,
        stackTrace,
      );
    }
    notifyListeners();
  }

  List<DmsDocument> get filteredRadarDocuments {
    final radar = expiringRadar;
    if (radar == null) return const <DmsDocument>[];
    return switch (radarBucketFilter) {
      'expired' => radar.expired,
      'critical_7d' => radar.critical7d,
      'warning_14d' => radar.warning14d,
      'upcoming_30d' => radar.upcoming30d,
      _ => radar.documents,
    };
  }

  Future<String?> downloadDocument(DmsDocument doc) async {
    if (doc.isLegacy) {
      return doc.externalUrl != null
          ? 'Legacy link: ${doc.externalUrl}'
          : 'Legacy document is read-only.';
    }
    try {
      final result = await _dmsApi.downloadDocument(doc.documentId);
      await _fileDownloader.saveBytes(
        filename: result.filename,
        bytes: result.bytes,
        mimeType: result.mimeType,
      );
      _diagnostics.record(DiagnosticEvent.dmsReadSucceeded);
      return 'Downloaded ${result.filename} (${result.bytes.length} B)';
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.dmsReadFailed,
        error,
        stackTrace,
      );
      return null;
    }
  }
}
