import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/microsite_transit/microsite_transit_api.dart';
import '../../core/microsite_transit/microsite_transit_models.dart';

class GuestMicrositeViewModel extends BaseViewModel {
  GuestMicrositeViewModel({
    required AuthApi authApi,
    required MicrositeTransitApi micrositeTransitApi,
    required Diagnostics diagnostics,
    int? initialGuestSchoolId,
  }) : _authApi = authApi,
       _api = micrositeTransitApi,
       _diagnostics = diagnostics,
       selectedGuestSchoolId = initialGuestSchoolId ?? 1;

  final AuthApi _authApi;
  final MicrositeTransitApi _api;
  final Diagnostics _diagnostics;

  int selectedGuestSchoolId;
  GuestMicrositeTab activeTab = GuestMicrositeTab.home;
  bool showGoogleLeadsPipeline = false;

  List<PublicSchoolMapPin> availableSchools = const <PublicSchoolMapPin>[];
  GuestSchoolMicrosite? microsite;

  List<GoogleSchoolLead> googleLeads = const <GoogleSchoolLead>[];
  GoogleSchoolLeadStatus? leadStatusFilter;
  String leadSearchQuery = '';

  PublicEnquiryReceipt? latestEnquiryReceipt;
  bool hasLoaded = false;
  bool isSaving = false;
  String? errorMessage;
  int _loadGeneration = 0;

  ActiveContext? get activeContext => _authApi.currentSession?.activeContext;

  bool get isSignedIn => _authApi.currentSession != null;

  bool get isMainAdmin => activeContext?.role == AyaRole.mainAdmin;

  bool get canEditCms {
    final ctx = activeContext;
    if (ctx == null) return false;
    if (ctx.role == AyaRole.mainAdmin) {
      return microsite?.schoolId != null;
    }
    if (ctx.role == AyaRole.schoolAdmin || ctx.role == AyaRole.principal) {
      final targetSchoolId = microsite?.schoolId;
      return targetSchoolId != null && ctx.schoolId == targetSchoolId;
    }
    return false;
  }

  MicrositeCmsSection get defaultCmsSection =>
      activeTab.cmsSection ?? MicrositeCmsSection.home;

  Future<void> load() async {
    final gen = ++_loadGeneration;
    errorMessage = null;
    setBusy(true);
    try {
      final mapBundle = await _api.getPublicSchoolsMap();
      if (gen != _loadGeneration) return;
      availableSchools = mapBundle.pins;
      if (availableSchools.isNotEmpty &&
          !availableSchools.any(
            (p) => p.guestSchoolId == selectedGuestSchoolId,
          )) {
        selectedGuestSchoolId = availableSchools.first.guestSchoolId;
      }

      final loadedMicrosite = await _api.getGuestSchoolMicrosite(
        selectedGuestSchoolId,
      );
      if (gen != _loadGeneration) return;
      microsite = loadedMicrosite;

      if (isMainAdmin) {
        googleLeads = await _api.listGoogleSchoolLeads(
          leadStatus: leadStatusFilter,
          query: leadSearchQuery.isEmpty ? null : leadSearchQuery,
        );
      }

      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      if (gen != _loadGeneration) return;
      errorMessage = 'Could not load guest school microsite.';
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (gen == _loadGeneration) setBusy(false);
    }
  }

  Future<void> selectSchool(int guestSchoolId) async {
    if (selectedGuestSchoolId == guestSchoolId && microsite != null) return;
    selectedGuestSchoolId = guestSchoolId;
    latestEnquiryReceipt = null;
    await load();
  }

  void setTab(GuestMicrositeTab tab) {
    if (activeTab == tab && !showGoogleLeadsPipeline) return;
    showGoogleLeadsPipeline = false;
    activeTab = tab;
    notifyListeners();
  }

  Future<void> toggleGoogleLeadsPipeline(bool open) async {
    if (!isMainAdmin) return;
    showGoogleLeadsPipeline = open;
    notifyListeners();
    if (open) {
      await refreshGoogleLeads();
    }
  }

  Future<void> setLeadFilter({
    GoogleSchoolLeadStatus? status,
    bool clearStatus = false,
    String? query,
  }) async {
    if (clearStatus) {
      leadStatusFilter = null;
    } else if (status != null) {
      leadStatusFilter = status;
    }
    if (query != null) {
      leadSearchQuery = query.trim();
    }
    await refreshGoogleLeads();
  }

  Future<void> refreshGoogleLeads() async {
    if (!isMainAdmin) return;
    try {
      googleLeads = await _api.listGoogleSchoolLeads(
        leadStatus: leadStatusFilter,
        query: leadSearchQuery.isEmpty ? null : leadSearchQuery,
      );
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      notifyListeners();
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    }
  }

  Future<PublicEnquiryReceipt?> submitPublicEnquiry({
    required String inquirerName,
    String? inquirerEmail,
    String? inquirerPhone,
    String? targetGrade,
    String? title,
    required String description,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      final receipt = await _api.submitPublicSchoolEnquiry(
        selectedGuestSchoolId,
        inquirerName: inquirerName,
        inquirerEmail: inquirerEmail,
        inquirerPhone: inquirerPhone,
        targetGrade: targetGrade,
        title: title,
        description: description,
      );
      latestEnquiryReceipt = receipt;
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return receipt;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> submitReview({
    required int stars,
    required String title,
    required String description,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _api.submitGuestSchoolReview(
        selectedGuestSchoolId,
        stars: stars,
        title: title,
        description: description,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      microsite = await _api.getGuestSchoolMicrosite(selectedGuestSchoolId);
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> saveCmsSection(
    MicrositeCmsSection section,
    Map<String, dynamic> payload,
  ) async {
    final schoolId = microsite?.schoolId;
    if (schoolId == null) return false;
    isSaving = true;
    notifyListeners();
    try {
      microsite = await _api.updateMicrositeSection(
        schoolId,
        section.wireValue,
        payload,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> createGoogleLead({
    required String schoolName,
    required String city,
    String? address,
    String? phone,
    String? website,
    GoogleSchoolLeadStatus status = GoogleSchoolLeadStatus.discovered,
    String? notes,
  }) async {
    if (!isMainAdmin) return false;
    isSaving = true;
    notifyListeners();
    try {
      await _api.createGoogleSchoolLead(
        schoolName: schoolName,
        city: city,
        address: address,
        phone: phone,
        website: website,
        leadStatus: status,
        notes: notes,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await refreshGoogleLeads();
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> advanceGoogleLeadStatus(
    int leadId,
    GoogleSchoolLeadStatus nextStatus,
  ) async {
    if (!isMainAdmin) return false;
    isSaving = true;
    notifyListeners();
    try {
      await _api.updateGoogleSchoolLead(leadId, leadStatus: nextStatus);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await refreshGoogleLeads();
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }
}
