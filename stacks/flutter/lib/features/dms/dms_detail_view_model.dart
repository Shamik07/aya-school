import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_download_adapter.dart';

class DmsDetailViewModel extends BaseViewModel {
  DmsDetailViewModel(
    this._authApi,
    this._dmsApi,
    this._fileDownloader,
    this._diagnostics, {
    required this.documentId,
  });

  final AuthApi _authApi;
  final DmsApi _dmsApi;
  final FileDownloadAdapter _fileDownloader;
  final Diagnostics _diagnostics;
  final int documentId;

  DmsDocument? document;
  String? errorMessage;
  String? actionMessage;
  bool isMutating = false;
  bool didChange = false;

  DmsApi get dmsApi => _dmsApi;
  FileDownloadAdapter get fileDownloader => _fileDownloader;
  Diagnostics get diagnostics => _diagnostics;
  ActiveContext? get activeContext => _authApi.currentSession?.activeContext;

  bool get canWrite {
    final session = _authApi.currentSession;
    final doc = document;
    if (session == null || doc == null || doc.isLegacy) return false;
    final ctx = session.activeContext;
    if (!DmsRbacPolicy.canWriteDms(ctx)) return false;
    if (ctx.role.isAdminOrPrincipal) return true;
    if (doc.visibilityScope == DmsVisibilityScope.privateScope) {
      return doc.createdByPrimeId == ctx.primeId;
    }
    if (ctx.role == AyaRole.teacher) {
      return doc.createdByPrimeId == ctx.primeId &&
          DmsRbacPolicy.canAccessScope(ctx, doc.visibilityScope);
    }
    return DmsRbacPolicy.canAccessScope(ctx, doc.visibilityScope);
  }

  bool get canVerify {
    final ctx = activeContext;
    final doc = document;
    if (ctx == null || doc == null || doc.isLegacy) return false;
    if (!DmsRbacPolicy.isBackOfficeOrAdmin(ctx)) return false;
    return DmsRbacPolicy.canAccessScope(ctx, doc.visibilityScope);
  }

  List<DmsVisibilityScope> get permittedVisibilityScopes =>
      DmsRbacPolicy.permittedVisibilityScopes(activeContext);

  Future<void> load() async {
    errorMessage = null;
    setBusy(true);
    try {
      document = await _dmsApi.getDocument(documentId);
      _diagnostics.record(DiagnosticEvent.dmsReadSucceeded);
    } catch (error, stackTrace) {
      errorMessage = 'Could not load document details.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      setBusy(false);
    }
  }

  Future<String?> download({int? versionId}) async {
    try {
      final result = await _dmsApi.downloadDocument(
        documentId,
        versionId: versionId,
      );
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

  Future<bool> updateMeta({
    required String title,
    String? description,
    required String category,
    required DmsVisibilityScope visibilityScope,
    String? expiresAt,
    bool clearExpiresAt = false,
  }) async {
    if (!canWrite) return false;
    final trimmedExpiry = expiresAt?.trim() ?? '';
    if (!clearExpiresAt &&
        trimmedExpiry.isNotEmpty &&
        !RegExp(r'^\d{4}-\d{2}-\d{2}$').hasMatch(trimmedExpiry)) {
      actionMessage = 'Expiry date must use YYYY-MM-DD.';
      notifyListeners();
      return false;
    }
    actionMessage = null;
    isMutating = true;
    notifyListeners();
    try {
      document = await _dmsApi.updateDocument(
        documentId,
        title: title,
        description: description,
        category: category,
        visibilityScope: visibilityScope,
        expiresAt: expiresAt,
        clearExpiresAt: clearExpiresAt,
      );
      didChange = true;
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not update metadata.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isMutating = false;
      notifyListeners();
    }
  }

  Future<bool> verify({
    required DmsVerificationStatus status,
    String? rejectionReason,
    bool sendReminderNotice = false,
  }) async {
    if (!canVerify) return false;
    actionMessage = null;
    isMutating = true;
    notifyListeners();
    try {
      final res = await _dmsApi.verifyDocument(
        documentId,
        status: status,
        rejectionReason: rejectionReason,
        sendReminderNotice: sendReminderNotice,
      );
      document = res.document;
      didChange = true;
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not update verification status.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isMutating = false;
      notifyListeners();
    }
  }

  Future<bool> uploadNewVersion({
    required String filename,
    required List<int> bytes,
  }) async {
    if (!canWrite) return false;
    actionMessage = null;
    isMutating = true;
    notifyListeners();
    try {
      document = await _dmsApi.uploadVersion(
        documentId,
        filename: filename,
        bytes: bytes,
      );
      didChange = true;
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not upload new version.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isMutating = false;
      notifyListeners();
    }
  }

  Future<bool> addLink({
    required DmsEntityType entityType,
    required int entityId,
  }) async {
    if (!canWrite) return false;
    actionMessage = null;
    isMutating = true;
    notifyListeners();
    try {
      await _dmsApi.addLink(
        documentId,
        entityType: entityType,
        entityId: entityId,
      );
      document = await _dmsApi.getDocument(documentId);
      didChange = true;
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not link document.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isMutating = false;
      notifyListeners();
    }
  }

  Future<bool> removeLink(int linkId) async {
    if (!canWrite) return false;
    actionMessage = null;
    isMutating = true;
    notifyListeners();
    try {
      await _dmsApi.removeLink(documentId, linkId);
      document = await _dmsApi.getDocument(documentId);
      didChange = true;
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not remove link.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isMutating = false;
      notifyListeners();
    }
  }

  Future<bool> deleteDocument() async {
    if (!canWrite) return false;
    actionMessage = null;
    isMutating = true;
    notifyListeners();
    try {
      await _dmsApi.deleteDocument(documentId);
      didChange = true;
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      actionMessage = 'Could not delete document.';
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isMutating = false;
      notifyListeners();
    }
  }
}
