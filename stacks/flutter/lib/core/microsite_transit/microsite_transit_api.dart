import 'microsite_transit_models.dart';

/// Shared OpenAPI v1 contract for Stage 4 Phase 2B (`S4.4`, `S4.5`, `S4.6`):
/// - 14-Tab Guest School Microsite, 10 CMS Section Editors & `Google Schools` Leads
/// - $0 OpenStreetMap Discovery, School Bus Fleet CRUD & Guardian-Opt-In `Locate My Child`
/// - Detailed Medical Emergency Profiles, Multi-Tier Approval Center,
///   `ClientShamik` Founder Support Desk & API Diagnostics Dashboard.
abstract interface class MicrositeTransitApi {
  // ---------------------------------------------------------------------------
  // S4.4 — 14-Tab Guest School Microsite, 10 CMS Editors & `Google Schools` Leads
  // ---------------------------------------------------------------------------

  Future<GuestSchoolMicrosite> getGuestSchoolMicrosite(int guestSchoolId);

  Future<PublicEnquiryReceipt> submitPublicSchoolEnquiry(
    int guestSchoolId, {
    required String inquirerName,
    String? inquirerEmail,
    String? inquirerPhone,
    String? targetGrade,
    String? title,
    required String description,
  });

  Future<MicrositeReviewSubmitResult> submitGuestSchoolReview(
    int guestSchoolId, {
    required int stars,
    required String title,
    required String description,
  });

  Future<GuestSchoolMicrosite> updateMicrositeSection(
    int schoolId,
    String section,
    Map<String, dynamic> payload,
  );

  Future<List<GoogleSchoolLead>> listGoogleSchoolLeads({
    String? city,
    GoogleSchoolLeadStatus? leadStatus,
    String? query,
  });

  Future<GoogleSchoolLead> createGoogleSchoolLead({
    required String schoolName,
    required String city,
    String? address,
    double? lat,
    double? lng,
    String? phone,
    String? website,
    GoogleSchoolLeadStatus leadStatus = GoogleSchoolLeadStatus.discovered,
    String? notes,
  });

  Future<GoogleSchoolLead> updateGoogleSchoolLead(
    int leadId, {
    String? schoolName,
    String? city,
    String? address,
    double? lat,
    double? lng,
    String? phone,
    String? website,
    GoogleSchoolLeadStatus? leadStatus,
    String? notes,
    int? convertedGuestSchoolId,
  });

  // ---------------------------------------------------------------------------
  // S4.5 — $0 Map Discovery, Bus Fleet CRUD & Guardian-Opt-In `Locate My Child`
  // ---------------------------------------------------------------------------

  Future<PublicSchoolsMapBundle> getPublicSchoolsMap({
    String? city,
    String? query,
  });

  Future<List<SchoolBusDetail>> listBuses();

  Future<SchoolBusDetail> getBus(int busId);

  Future<SchoolBusDetail> createBus({
    required String busName,
    String? busAbb,
    String? registrationNumber,
    String? routeTitle,
    int capacity = 40,
    String? manufactureName,
    String? modelName,
    double? lat,
    double? lng,
  });

  Future<SchoolBusDetail> updateBus(
    int busId, {
    String? busName,
    String? registrationNumber,
    String? routeTitle,
    int? capacity,
    bool? isOperational,
  });

  Future<void> deleteBus(int busId);

  Future<BusDriverRecord> addBusDriver(
    int busId, {
    int? staffId,
    required String driverName,
    String? driverPhone,
    String? licenseNumber,
    int? licenseDocumentId,
  });

  Future<void> removeBusDriver(int busId, int driverId);

  Future<BusStopRecord> addBusStop(
    int busId, {
    required String stopName,
    int stopOrder = 1,
    required double lat,
    required double lng,
    String? pickupTime,
    String? dropTime,
  });

  Future<void> removeBusStop(int busId, int stopId);

  Future<BusStudentAssignment> assignStudentToBus(
    int busId, {
    required int studentId,
    int? stopId,
  });

  Future<void> removeStudentFromBus(int busId, int studentId);

  Future<StudentLocationConsent> getStudentLocationConsent(int studentId);

  Future<StudentLocationConsent> setStudentLocationConsent(
    int studentId, {
    required bool optIn,
  });

  Future<LocationPingRecord> pingBusLocation(
    int busId, {
    required double lat,
    required double lng,
    double? speedKmh,
    double? heading,
    String? routeStatus,
  });

  Future<LocationPingRecord> pingStudentLocation(
    int studentId, {
    required double lat,
    required double lng,
    double? speedKmh,
    double? heading,
    String? routeStatus,
  });

  Future<LocateStudentBundle> locateStudent(int studentId);

  // ---------------------------------------------------------------------------
  // S4.6 — Detailed Medical Profiles, Multi-Tier Approvals, Support & Diagnostics
  // ---------------------------------------------------------------------------

  Future<DetailedMedicalProfilesBundle> listMedicalProfiles({
    int? studentId,
    int? employeeId,
  });

  Future<DetailedMedicalProfile> getMedicalProfile(
    String profileType,
    int targetId,
  );

  Future<DetailedMedicalProfile> upsertMedicalProfile({
    required String profileType,
    required int targetId,
    String? bloodGroup,
    String? allergies,
    String? specialNeeds,
    String? chronicConditions,
    String? medications,
    String? emergencyInstructions,
    String? primaryContactName,
    String? primaryContactPhone,
    String? secondaryContactName,
    String? secondaryContactPhone,
    String? familyDoctorName,
    String? familyDoctorPhoneNumber,
    int? actionPlanDocumentId,
  });

  Future<MultiTierApprovalsBundle> listMultiTierApprovals({
    MultiTierApprovalTier tier = MultiTierApprovalTier.all,
    String? status,
  });

  Future<MultiTierApprovalItem> createMultiTierApproval({
    required MultiTierApprovalTier tier,
    required String title,
    required String description,
    int? classTeacherId,
    int? supervisorEmployeeId,
  });

  Future<MultiTierApprovalItem> decideMultiTierApproval(
    String tier,
    int itemId, {
    required bool approved,
    String? note,
    String? replyTitle,
    String? leaveKind,
  });

  Future<List<SupportDeskTicket>> listSupportDeskTickets({int? schoolId});

  Future<SupportDeskTicket> createSupportDeskTicket({
    required String title,
    required String description,
    String category = 'founder_desk',
    int urgencyLevel = 2,
  });

  Future<SupportDeskTicket> updateSupportDeskTicket(
    int ticketId, {
    String? status,
    int? urgencyLevel,
    bool? isClosed,
    String? replyMessage,
  });

  Future<SupportThreadMessagesBundle> listSupportTicketMessages(
    int ticketId, {
    int afterId = 0,
  });

  Future<SupportThreadMessage> postSupportTicketMessage(
    int ticketId, {
    required String body,
    int? attachmentDocumentId,
  });

  Future<SupportThreadSummary> moderateSupportTicketThread(
    int ticketId, {
    required bool chatActive,
  });

  Future<SystemDiagnosticsReport> getSystemDiagnostics();
}
