import 'package:aya_ui/aya_ui.dart';
import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/microsite_transit/microsite_transit_api.dart';
import '../../core/microsite_transit/microsite_transit_models.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';

enum CampusOpsSection {
  holidays,
  requests,
  leaves,
  enquiries,
  transport,
  medicalProfiles,
  multiTierApprovals,
  founderSupport,
  apiDiagnostics,
}

final class CampusBusSummary {
  const CampusBusSummary({
    required this.schoolBusId,
    required this.registrationPlate,
    required this.routeName,
    required this.driverName,
  });

  final int schoolBusId;
  final String registrationPlate;
  final String routeName;
  final String driverName;
}

class CampusOpsViewModel extends BaseViewModel {
  CampusOpsViewModel(
    this._authApi,
    this._opsApi,
    this._micrositeTransitApi,
    this._diagnostics,
  );

  final AuthApi _authApi;
  final OpsApi _opsApi;
  final MicrositeTransitApi _micrositeTransitApi;
  final Diagnostics _diagnostics;

  static const List<CampusBusSummary> fleetBuses = <CampusBusSummary>[
    CampusBusSummary(
      schoolBusId: 1,
      registrationPlate: 'MH-02-AB-1024',
      routeName: 'Route 1 • North Campus Express',
      driverName: 'Suresh Jadhav',
    ),
    CampusBusSummary(
      schoolBusId: 2,
      registrationPlate: 'MH-02-AB-2048',
      routeName: 'Route 2 • Riverfront Corridor',
      driverName: 'Mahesh Kulkarni',
    ),
  ];

  CampusOpsSection section = CampusOpsSection.holidays;
  List<HolidayItem> holidays = const [];
  List<PrincipalRequestItem> requests = const [];
  List<LeaveRequestItem> leaves = const [];
  List<EnquiryItem> enquiries = const [];

  // Stage 4 S4.6 state
  DetailedMedicalProfilesBundle? detailedMedical;
  String selectedMedicalKey = 'student:1001';

  MultiTierApprovalTier selectedApprovalTier = MultiTierApprovalTier.all;
  MultiTierApprovalsBundle? approvalsBundle;

  List<SupportDeskTicket> supportDeskTickets = const [];
  int? selectedSupportTicketId;
  List<SupportThreadMessage> supportMessages = const [];
  bool supportThreadChatActive = true;
  bool isSendingSupportMessage = false;

  SystemDiagnosticsReport? diagnosticsReport;

  int? selectedLeaveVaultId;
  int? selectedEnquiryVaultId;
  int selectedBusVaultId = 1;

  bool hasLoaded = false;
  bool isSaving = false;
  String? errorMessage;
  int _loadCounter = 0;

  ActiveContext? get activeContext => _authApi.currentSession?.activeContext;

  bool get canWriteAcademic => activeContext?.role.canWriteAcademic ?? false;

  bool get canDecideRequests => activeContext?.role.isAdminOrPrincipal ?? false;

  bool get canViewApprovalsAndSupport {
    final role = activeContext?.role;
    if (role == null) return false;
    return role.isAdminOrPrincipal ||
        role == AyaRole.teacher ||
        role == AyaRole.staff ||
        role == AyaRole.trustee;
  }

  bool get canDecideMultiTierApprovals {
    final role = activeContext?.role;
    if (role == null) return false;
    return role.isAdminOrPrincipal ||
        role == AyaRole.teacher ||
        role == AyaRole.staff;
  }

  bool get canEditMedicalProfiles {
    final ctx = activeContext;
    if (ctx == null || ctx.subRole == 'junior_kids') return false;
    final isMedicalStaff =
        ctx.role == AyaRole.staff &&
        (ctx.staffDepartment == AyaStaffDepartment.registrar ||
            ctx.staffDepartment == AyaStaffDepartment.hrConfidential);
    return ctx.role == AyaRole.guardian ||
        ctx.role.isAdminOrPrincipal ||
        isMedicalStaff;
  }

  bool get canViewDiagnostics => activeContext?.role == AyaRole.mainAdmin;

  DetailedMedicalProfile? get selectedMedicalProfile {
    final all = detailedMedical?.allRecords ?? const <DetailedMedicalProfile>[];
    if (all.isEmpty) return null;
    return all
            .where(
              (p) => '${p.profileType}:${p.targetId}' == selectedMedicalKey,
            )
            .firstOrNull ??
        all.first;
  }

  SupportDeskTicket? get selectedSupportTicket {
    if (supportDeskTickets.isEmpty) return null;
    return supportDeskTickets
            .where((t) => t.ticketId == selectedSupportTicketId)
            .firstOrNull ??
        supportDeskTickets.first;
  }

  void selectLeaveVault(int leaveId) {
    selectedLeaveVaultId = leaveId;
    notifyListeners();
  }

  void selectEnquiryVault(int enquiryId) {
    selectedEnquiryVaultId = enquiryId;
    notifyListeners();
  }

  void selectBusVault(int schoolBusId) {
    selectedBusVaultId = schoolBusId;
    notifyListeners();
  }

  void selectMedicalProfile(DetailedMedicalProfile profile) {
    selectedMedicalKey = '${profile.profileType}:${profile.targetId}';
    notifyListeners();
  }

  Future<void> load() async {
    final context = activeContext;
    final schoolId = context?.schoolId;
    final isGlobalAdmin = context?.role == AyaRole.mainAdmin;
    if (context == null ||
        (!isGlobalAdmin && (schoolId == null || schoolId <= 0))) {
      return;
    }
    final requestId = ++_loadCounter;
    errorMessage = null;
    setBusy(true);
    try {
      switch (section) {
        case CampusOpsSection.holidays:
          final res = await _opsApi.listHolidays();
          if (requestId != _loadCounter) return;
          holidays = res;
        case CampusOpsSection.requests:
          final res = await _opsApi.listRequests();
          if (requestId != _loadCounter) return;
          requests = res;
        case CampusOpsSection.leaves:
          final res = await _opsApi.listLeaves();
          if (requestId != _loadCounter) return;
          leaves = res;
          selectedLeaveVaultId ??= res.firstOrNull?.leaveId;
        case CampusOpsSection.enquiries:
          final res = await _opsApi.listEnquiries();
          if (requestId != _loadCounter) return;
          enquiries = res;
          selectedEnquiryVaultId ??= res.firstOrNull?.enquiryId;
        case CampusOpsSection.transport:
          break;
        case CampusOpsSection.medicalProfiles:
          final res = await _micrositeTransitApi.listMedicalProfiles(
            studentId:
                context.role.isStudentOrGuardian ? context.studentId : null,
          );
          if (requestId != _loadCounter) return;
          detailedMedical = res;
          final all = res.allRecords;
          if (all.isNotEmpty &&
              !all.any(
                (p) => '${p.profileType}:${p.targetId}' == selectedMedicalKey,
              )) {
            selectedMedicalKey =
                '${all.first.profileType}:${all.first.targetId}';
          }
        case CampusOpsSection.multiTierApprovals:
          final res = await _micrositeTransitApi.listMultiTierApprovals(
            tier: selectedApprovalTier,
          );
          if (requestId != _loadCounter) return;
          approvalsBundle = res;
        case CampusOpsSection.founderSupport:
          final tickets = await _micrositeTransitApi.listSupportDeskTickets();
          if (requestId != _loadCounter) return;
          supportDeskTickets = tickets;
          if (tickets.isNotEmpty &&
              (selectedSupportTicketId == null ||
                  !tickets.any((t) => t.ticketId == selectedSupportTicketId))) {
            selectedSupportTicketId = tickets.first.ticketId;
          }
          if (selectedSupportTicketId != null) {
            await _loadSupportMessages(selectedSupportTicketId!);
          }
        case CampusOpsSection.apiDiagnostics:
          final report = await _micrositeTransitApi.getSystemDiagnostics();
          if (requestId != _loadCounter) return;
          diagnosticsReport = report;
      }
      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      if (requestId != _loadCounter) return;
      errorMessage = 'Could not load campus operations.';
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (requestId == _loadCounter) setBusy(false);
    }
  }

  Future<void> setSection(CampusOpsSection next) async {
    if (section == next) return;
    section = next;
    await load();
  }

  // ---------------------------------------------------------------------------
  // Existing Wave B / Stage 1 Actions (100% preserved)
  // ---------------------------------------------------------------------------

  Future<bool> createHoliday({
    required String title,
    required String description,
    required String fromDate,
    required String toDate,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _opsApi.createHoliday(
        title: title,
        description: description,
        fromDate: fromDate,
        toDate: toDate,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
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

  Future<bool> createRequest({
    required String title,
    required String description,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _opsApi.createRequest(title: title, description: description);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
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

  Future<bool> decideRequest(int requestId, {required bool approved}) async {
    if (!canDecideRequests) return false;
    isSaving = true;
    notifyListeners();
    try {
      await _opsApi.decideRequest(requestId, approved: approved);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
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

  Future<bool> createLeave({
    required String title,
    required String description,
    required String startDate,
    required String endDate,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _opsApi.createLeave(
        title: title,
        description: description,
        startDate: startDate,
        endDate: endDate,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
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

  Future<bool> createEnquiry({
    required String title,
    required String description,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _opsApi.createEnquiry(title: title, description: description);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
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

  // ---------------------------------------------------------------------------
  // Stage 4 S4.6 — Detailed Medical Emergencies
  // ---------------------------------------------------------------------------

  Future<bool> saveMedicalProfile({
    required String profileType,
    required int targetId,
    String? bloodGroup,
    String? allergies,
    String? chronicConditions,
    String? medications,
    String? emergencyInstructions,
    String? primaryContactName,
    String? primaryContactPhone,
    String? secondaryContactName,
    String? secondaryContactPhone,
    String? familyDoctorName,
    String? familyDoctorPhoneNumber,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _micrositeTransitApi.upsertMedicalProfile(
        profileType: profileType,
        targetId: targetId,
        bloodGroup: bloodGroup,
        allergies: allergies,
        chronicConditions: chronicConditions,
        medications: medications,
        emergencyInstructions: emergencyInstructions,
        primaryContactName: primaryContactName,
        primaryContactPhone: primaryContactPhone,
        secondaryContactName: secondaryContactName,
        secondaryContactPhone: secondaryContactPhone,
        familyDoctorName: familyDoctorName,
        familyDoctorPhoneNumber: familyDoctorPhoneNumber,
      );
      selectedMedicalKey = '$profileType:$targetId';
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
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

  // ---------------------------------------------------------------------------
  // Stage 4 S4.6 — Multi-Tier Approval Center
  // ---------------------------------------------------------------------------

  Future<void> setApprovalTierFilter(MultiTierApprovalTier tier) async {
    if (selectedApprovalTier == tier) return;
    selectedApprovalTier = tier;
    await load();
  }

  Future<bool> createMultiTierApproval({
    required MultiTierApprovalTier tier,
    required String title,
    required String description,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _micrositeTransitApi.createMultiTierApproval(
        tier: tier,
        title: title,
        description: description,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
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

  Future<bool> decideMultiTierApproval(
    MultiTierApprovalItem item, {
    required bool approved,
    String? note,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _micrositeTransitApi.decideMultiTierApproval(
        item.tier.wireValue,
        item.itemId,
        approved: approved,
        note: note,
        leaveKind: item.leaveKind,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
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

  // ---------------------------------------------------------------------------
  // Stage 4 S4.6 — `ClientShamik` Founder Support Desk & `support_founder` Thread
  // ---------------------------------------------------------------------------

  Future<void> selectSupportTicket(int ticketId) async {
    if (selectedSupportTicketId == ticketId) return;
    selectedSupportTicketId = ticketId;
    notifyListeners();
    await _loadSupportMessages(ticketId);
    notifyListeners();
  }

  Future<void> _loadSupportMessages(int ticketId) async {
    try {
      final bundle = await _micrositeTransitApi.listSupportTicketMessages(
        ticketId,
      );
      supportMessages = bundle.messages;
      supportThreadChatActive = bundle.thread?.chatActive ?? true;
    } catch (_) {}
  }

  Future<void> refreshSupportMessages() async {
    final ticketId = selectedSupportTicket?.ticketId;
    if (ticketId == null) return;
    await _loadSupportMessages(ticketId);
    notifyListeners();
  }

  Future<bool> createFounderSupportTicket({
    required String title,
    required String description,
    String category = 'founder_desk',
    int urgency = 3,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      final created = await _micrositeTransitApi.createSupportDeskTicket(
        title: title,
        description: description,
        category: category,
        urgencyLevel: urgency,
      );
      selectedSupportTicketId = created.ticketId;
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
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

  Future<void> sendSupportThreadMessage(String text) async {
    final ticketId = selectedSupportTicket?.ticketId;
    if (ticketId == null || text.trim().isEmpty) return;
    isSendingSupportMessage = true;
    notifyListeners();
    try {
      await _micrositeTransitApi.postSupportTicketMessage(
        ticketId,
        body: text.trim(),
      );
      await _loadSupportMessages(ticketId);
      supportDeskTickets = await _micrositeTransitApi.listSupportDeskTickets();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
    } finally {
      isSendingSupportMessage = false;
      notifyListeners();
    }
  }

  Future<void> toggleSupportThreadModeration(bool active) async {
    final ticketId = selectedSupportTicket?.ticketId;
    if (ticketId == null) return;
    try {
      final summary = await _micrositeTransitApi.moderateSupportTicketThread(
        ticketId,
        chatActive: active,
      );
      supportThreadChatActive = summary.chatActive;
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      notifyListeners();
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
    }
  }

  Future<void> toggleSupportTicketResolved(SupportDeskTicket ticket) async {
    isSaving = true;
    notifyListeners();
    try {
      await _micrositeTransitApi.updateSupportDeskTicket(
        ticket.ticketId,
        status: ticket.isClosed ? 'open' : 'resolved',
        isClosed: !ticket.isClosed,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }
}
