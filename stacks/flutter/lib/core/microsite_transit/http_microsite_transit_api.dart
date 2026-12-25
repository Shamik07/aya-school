import 'dart:convert';

import 'package:http/http.dart' as http;

import '../api/api_exception.dart';
import '../api/aya_api_client.dart';
import '../config/app_config.dart';
import 'microsite_transit_api.dart';
import 'microsite_transit_models.dart';

/// Production REST/OpenAPI client for Stage 4 Phase 2B (`S4.4`, `S4.5`, `S4.6`).
final class HttpMicrositeTransitApi implements MicrositeTransitApi {
  const HttpMicrositeTransitApi(this._client, {http.Client? httpClient})
    : _putHttpClient = httpClient;

  final AyaApiClient _client;
  final http.Client? _putHttpClient;

  // ---------------------------------------------------------------------------
  // S4.4 — 14-Tab Guest School Microsite, 10 CMS Editors & `Google Schools` Leads
  // ---------------------------------------------------------------------------

  @override
  Future<GuestSchoolMicrosite> getGuestSchoolMicrosite(
    int guestSchoolId,
  ) async {
    final json = await _client.getJson(
      '/api/v1/guest-schools/$guestSchoolId/microsite',
      requireAuth: false,
    );
    return GuestSchoolMicrosite.fromJson(json);
  }

  @override
  Future<PublicEnquiryReceipt> submitPublicSchoolEnquiry(
    int guestSchoolId, {
    required String inquirerName,
    String? inquirerEmail,
    String? inquirerPhone,
    String? targetGrade,
    String? title,
    required String description,
  }) async {
    final body = <String, dynamic>{
      'inquirer_name': inquirerName.trim(),
      if (inquirerEmail != null && inquirerEmail.trim().isNotEmpty)
        'inquirer_email': inquirerEmail.trim(),
      if (inquirerPhone != null && inquirerPhone.trim().isNotEmpty)
        'inquirer_phone': inquirerPhone.trim(),
      if (targetGrade != null && targetGrade.trim().isNotEmpty)
        'target_grade': targetGrade.trim(),
      if (title != null && title.trim().isNotEmpty) 'title': title.trim(),
      'description': description.trim(),
    };
    final json = await _client.postJson(
      '/api/v1/guest-schools/$guestSchoolId/enquiries',
      body,
      requireAuth: false,
    );
    return PublicEnquiryReceipt.fromJson(json);
  }

  @override
  Future<MicrositeReviewSubmitResult> submitGuestSchoolReview(
    int guestSchoolId, {
    required int stars,
    required String title,
    required String description,
  }) async {
    final body = <String, dynamic>{
      'stars': stars,
      'title': title.trim(),
      'description': description.trim(),
    };
    final json = await _client.postJson(
      '/api/v1/guest-schools/$guestSchoolId/reviews',
      body,
    );
    return MicrositeReviewSubmitResult.fromJson(json);
  }

  @override
  Future<GuestSchoolMicrosite> updateMicrositeSection(
    int schoolId,
    String section,
    Map<String, dynamic> payload,
  ) async {
    final cleanSection = section.trim().toLowerCase();
    final json = await _putJson(
      '/api/v1/schools/$schoolId/microsite/$cleanSection',
      payload,
    );
    final inner =
        json['microsite'] is Map<String, dynamic>
            ? json['microsite'] as Map<String, dynamic>
            : json;
    return GuestSchoolMicrosite.fromJson(inner);
  }

  @override
  Future<List<GoogleSchoolLead>> listGoogleSchoolLeads({
    String? city,
    GoogleSchoolLeadStatus? leadStatus,
    String? query,
  }) async {
    final q = <String, String>{
      if (city != null && city.trim().isNotEmpty) 'city': city.trim(),
      if (leadStatus != null) 'lead_status': leadStatus.wireValue,
      if (query != null && query.trim().isNotEmpty) 'q': query.trim(),
    };
    final json = await _client.getJson(
      '/api/v1/admin/google-schools',
      query: q.isEmpty ? null : q,
    );
    final raw = json['leads'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) GoogleSchoolLead.fromJson(item),
    ];
  }

  @override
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
  }) async {
    final body = <String, dynamic>{
      'school_name': schoolName.trim(),
      'city': city.trim(),
      if (address != null && address.trim().isNotEmpty)
        'address': address.trim(),
      if (lat != null) 'lat': lat,
      if (lng != null) 'lng': lng,
      if (phone != null && phone.trim().isNotEmpty) 'phone': phone.trim(),
      if (website != null && website.trim().isNotEmpty)
        'website': website.trim(),
      'lead_status': leadStatus.wireValue,
      if (notes != null && notes.trim().isNotEmpty) 'notes': notes.trim(),
    };
    final json = await _client.postJson('/api/v1/admin/google-schools', body);
    return GoogleSchoolLead.fromJson(json);
  }

  @override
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
  }) async {
    final body = <String, dynamic>{
      if (schoolName != null) 'school_name': schoolName.trim(),
      if (city != null) 'city': city.trim(),
      if (address != null) 'address': address.trim(),
      if (lat != null) 'lat': lat,
      if (lng != null) 'lng': lng,
      if (phone != null) 'phone': phone.trim(),
      if (website != null) 'website': website.trim(),
      if (leadStatus != null) 'lead_status': leadStatus.wireValue,
      if (notes != null) 'notes': notes.trim(),
      if (convertedGuestSchoolId != null)
        'converted_guest_school_id': convertedGuestSchoolId,
    };
    final json = await _client.patchJson(
      '/api/v1/admin/google-schools/$leadId',
      body,
    );
    return GoogleSchoolLead.fromJson(json);
  }

  // ---------------------------------------------------------------------------
  // S4.5 — $0 Map Discovery, Bus Fleet CRUD & Guardian-Opt-In `Locate My Child`
  // ---------------------------------------------------------------------------

  @override
  Future<PublicSchoolsMapBundle> getPublicSchoolsMap({
    String? city,
    String? query,
  }) async {
    final q = <String, String>{
      if (city != null && city.trim().isNotEmpty) 'city': city.trim(),
      if (query != null && query.trim().isNotEmpty) 'q': query.trim(),
    };
    final json = await _client.getJson(
      '/api/v1/guest-schools/map',
      query: q.isEmpty ? null : q,
      requireAuth: false,
    );
    return PublicSchoolsMapBundle.fromJson(json);
  }

  @override
  Future<List<SchoolBusDetail>> listBuses() async {
    final json = await _client.getJson('/api/v1/transit/buses');
    final raw = json['buses'] as List<dynamic>? ?? const [];
    return [
      for (final b in raw)
        if (b is Map<String, dynamic>) SchoolBusDetail.fromJson(b),
    ];
  }

  @override
  Future<SchoolBusDetail> getBus(int busId) async {
    final json = await _client.getJson('/api/v1/transit/buses/$busId');
    return SchoolBusDetail.fromJson(json);
  }

  @override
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
  }) async {
    final body = <String, dynamic>{
      'bus_name': busName.trim(),
      if (busAbb != null && busAbb.trim().isNotEmpty) 'bus_abb': busAbb.trim(),
      if (registrationNumber != null && registrationNumber.trim().isNotEmpty)
        'registration_number': registrationNumber.trim(),
      if (routeTitle != null && routeTitle.trim().isNotEmpty)
        'route_title': routeTitle.trim(),
      'capacity': capacity,
      if (manufactureName != null && manufactureName.trim().isNotEmpty)
        'manufacture_name': manufactureName.trim(),
      if (modelName != null && modelName.trim().isNotEmpty)
        'model_name': modelName.trim(),
      if (lat != null) 'lat': lat,
      if (lng != null) 'lng': lng,
    };
    final json = await _client.postJson('/api/v1/transit/buses', body);
    return SchoolBusDetail.fromJson(json);
  }

  @override
  Future<SchoolBusDetail> updateBus(
    int busId, {
    String? busName,
    String? registrationNumber,
    String? routeTitle,
    int? capacity,
    bool? isOperational,
  }) async {
    final body = <String, dynamic>{
      if (busName != null) 'bus_name': busName.trim(),
      if (registrationNumber != null)
        'registration_number': registrationNumber.trim(),
      if (routeTitle != null) 'route_title': routeTitle.trim(),
      if (capacity != null) 'capacity': capacity,
      if (isOperational != null) 'is_operational': isOperational,
    };
    final json = await _client.patchJson('/api/v1/transit/buses/$busId', body);
    return SchoolBusDetail.fromJson(json);
  }

  @override
  Future<void> deleteBus(int busId) async {
    await _client.deleteJson('/api/v1/transit/buses/$busId');
  }

  @override
  Future<BusDriverRecord> addBusDriver(
    int busId, {
    int? staffId,
    required String driverName,
    String? driverPhone,
    String? licenseNumber,
    int? licenseDocumentId,
  }) async {
    final body = <String, dynamic>{
      if (staffId != null) 'staff_id': staffId,
      'driver_name': driverName.trim(),
      if (driverPhone != null && driverPhone.trim().isNotEmpty)
        'driver_phone': driverPhone.trim(),
      if (licenseNumber != null && licenseNumber.trim().isNotEmpty)
        'license_number': licenseNumber.trim(),
      if (licenseDocumentId != null) 'license_document_id': licenseDocumentId,
    };
    final json = await _client.postJson(
      '/api/v1/transit/buses/$busId/drivers',
      body,
    );
    return BusDriverRecord.fromJson(json);
  }

  @override
  Future<void> removeBusDriver(int busId, int driverId) async {
    await _client.deleteJson('/api/v1/transit/buses/$busId/drivers/$driverId');
  }

  @override
  Future<BusStopRecord> addBusStop(
    int busId, {
    required String stopName,
    int stopOrder = 1,
    required double lat,
    required double lng,
    String? pickupTime,
    String? dropTime,
  }) async {
    final body = <String, dynamic>{
      'stop_name': stopName.trim(),
      'stop_order': stopOrder,
      'lat': lat,
      'lng': lng,
      if (pickupTime != null && pickupTime.trim().isNotEmpty)
        'pickup_time': pickupTime.trim(),
      if (dropTime != null && dropTime.trim().isNotEmpty)
        'drop_time': dropTime.trim(),
    };
    final json = await _client.postJson(
      '/api/v1/transit/buses/$busId/stops',
      body,
    );
    return BusStopRecord.fromJson(json);
  }

  @override
  Future<void> removeBusStop(int busId, int stopId) async {
    await _client.deleteJson('/api/v1/transit/buses/$busId/stops/$stopId');
  }

  @override
  Future<BusStudentAssignment> assignStudentToBus(
    int busId, {
    required int studentId,
    int? stopId,
  }) async {
    final body = <String, dynamic>{
      'student_id': studentId,
      if (stopId != null) 'stop_id': stopId,
    };
    final json = await _client.postJson(
      '/api/v1/transit/buses/$busId/students',
      body,
    );
    return BusStudentAssignment.fromJson(json);
  }

  @override
  Future<void> removeStudentFromBus(int busId, int studentId) async {
    await _client.deleteJson(
      '/api/v1/transit/buses/$busId/students/$studentId',
    );
  }

  @override
  Future<StudentLocationConsent> getStudentLocationConsent(
    int studentId,
  ) async {
    final json = await _client.getJson(
      '/api/v1/transit/students/$studentId/location-consent',
    );
    return StudentLocationConsent.fromJson(json);
  }

  @override
  Future<StudentLocationConsent> setStudentLocationConsent(
    int studentId, {
    required bool optIn,
  }) async {
    final json = await _client.patchJson(
      '/api/v1/transit/students/$studentId/location-consent',
      <String, dynamic>{'opt_in': optIn},
    );
    return StudentLocationConsent.fromJson(json);
  }

  @override
  Future<LocationPingRecord> pingBusLocation(
    int busId, {
    required double lat,
    required double lng,
    double? speedKmh,
    double? heading,
    String? routeStatus,
  }) async {
    final body = <String, dynamic>{
      'lat': lat,
      'lng': lng,
      if (speedKmh != null) 'speed_kmh': speedKmh,
      if (heading != null) 'heading': heading,
      if (routeStatus != null && routeStatus.trim().isNotEmpty)
        'route_status': routeStatus.trim(),
    };
    final json = await _client.postJson(
      '/api/v1/transit/buses/$busId/ping',
      body,
    );
    return LocationPingRecord.fromJson(json);
  }

  @override
  Future<LocationPingRecord> pingStudentLocation(
    int studentId, {
    required double lat,
    required double lng,
    double? speedKmh,
    double? heading,
    String? routeStatus,
  }) async {
    final body = <String, dynamic>{
      'lat': lat,
      'lng': lng,
      if (speedKmh != null) 'speed_kmh': speedKmh,
      if (heading != null) 'heading': heading,
      if (routeStatus != null && routeStatus.trim().isNotEmpty)
        'route_status': routeStatus.trim(),
    };
    final json = await _client.postJson(
      '/api/v1/transit/students/$studentId/ping',
      body,
    );
    return LocationPingRecord.fromJson(json);
  }

  @override
  Future<LocateStudentBundle> locateStudent(int studentId) async {
    final json = await _client.getJson('/api/v1/transit/locate/$studentId');
    return LocateStudentBundle.fromJson(json);
  }

  // ---------------------------------------------------------------------------
  // S4.6 — Detailed Medical Profiles, Multi-Tier Approvals, Support & Diagnostics
  // ---------------------------------------------------------------------------

  @override
  Future<DetailedMedicalProfilesBundle> listMedicalProfiles({
    int? studentId,
    int? employeeId,
  }) async {
    final q = <String, String>{
      if (studentId != null) 'student_id': '$studentId',
      if (employeeId != null) 'employee_id': '$employeeId',
    };
    final json = await _client.getJson(
      '/api/v1/medical-emergencies',
      query: q.isEmpty ? null : q,
    );
    return DetailedMedicalProfilesBundle.fromJson(json);
  }

  @override
  Future<DetailedMedicalProfile> getMedicalProfile(
    String profileType,
    int targetId,
  ) async {
    final cleanType = profileType.trim().toLowerCase();
    final json = await _client.getJson(
      '/api/v1/medical-emergencies/$cleanType/$targetId',
    );
    return DetailedMedicalProfile.fromJson(json, explicitType: cleanType);
  }

  @override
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
  }) async {
    final cleanType = profileType.trim().toLowerCase();
    final body = <String, dynamic>{
      'profile_type': cleanType,
      'target_id': targetId,
      if (bloodGroup != null) 'blood_group': bloodGroup.trim(),
      if (allergies != null) 'allergies': allergies.trim(),
      if (specialNeeds != null) 'special_needs': specialNeeds.trim(),
      if (chronicConditions != null)
        'chronic_conditions': chronicConditions.trim(),
      if (medications != null) 'medications': medications.trim(),
      if (emergencyInstructions != null)
        'emergency_instructions': emergencyInstructions.trim(),
      if (primaryContactName != null)
        'primary_contact_name': primaryContactName.trim(),
      if (primaryContactPhone != null)
        'primary_contact_phone': primaryContactPhone.trim(),
      if (secondaryContactName != null)
        'secondary_contact_name': secondaryContactName.trim(),
      if (secondaryContactPhone != null)
        'secondary_contact_phone': secondaryContactPhone.trim(),
      if (familyDoctorName != null)
        'family_doctor_name': familyDoctorName.trim(),
      if (familyDoctorPhoneNumber != null)
        'family_doctor_phone_number': familyDoctorPhoneNumber.trim(),
      if (actionPlanDocumentId != null)
        'action_plan_document_id': actionPlanDocumentId,
    };
    final json = await _client.patchJson(
      '/api/v1/medical-emergencies/$cleanType/$targetId',
      body,
    );
    return DetailedMedicalProfile.fromJson(json, explicitType: cleanType);
  }

  @override
  Future<MultiTierApprovalsBundle> listMultiTierApprovals({
    MultiTierApprovalTier tier = MultiTierApprovalTier.all,
    String? status,
  }) async {
    final q = <String, String>{
      'tier': tier.wireValue,
      if (status != null && status.trim().isNotEmpty) 'status': status.trim(),
    };
    final json = await _client.getJson('/api/v1/approvals', query: q);
    return MultiTierApprovalsBundle.fromJson(json);
  }

  @override
  Future<MultiTierApprovalItem> createMultiTierApproval({
    required MultiTierApprovalTier tier,
    required String title,
    required String description,
    int? classTeacherId,
    int? supervisorEmployeeId,
  }) async {
    final body = <String, dynamic>{
      'tier': tier.wireValue,
      'title': title.trim(),
      'description': description.trim(),
      if (classTeacherId != null) 'class_teacher_id': classTeacherId,
      if (supervisorEmployeeId != null)
        'supervisor_employee_id': supervisorEmployeeId,
    };
    final json = await _client.postJson('/api/v1/approvals', body);
    return MultiTierApprovalItem.fromJson(json);
  }

  @override
  Future<MultiTierApprovalItem> decideMultiTierApproval(
    String tier,
    int itemId, {
    required bool approved,
    String? note,
    String? replyTitle,
    String? leaveKind,
  }) async {
    final cleanTier = tier.trim().toLowerCase();
    final body = <String, dynamic>{
      'decision': approved ? 'approve' : 'reject',
      'approved': approved,
      if (note != null && note.trim().isNotEmpty) 'note': note.trim(),
      if (replyTitle != null && replyTitle.trim().isNotEmpty)
        'reply_title': replyTitle.trim(),
      if (leaveKind != null && leaveKind.trim().isNotEmpty)
        'leave_kind': leaveKind.trim(),
    };
    final json = await _client.postJson(
      '/api/v1/approvals/$cleanTier/$itemId/decide',
      body,
    );
    return MultiTierApprovalItem.fromJson(json);
  }

  @override
  Future<List<SupportDeskTicket>> listSupportDeskTickets({
    int? schoolId,
  }) async {
    final json = await _client.getJson(
      '/api/v1/support-desk',
      query:
          schoolId == null ? null : <String, String>{'school_id': '$schoolId'},
    );
    final raw = json['tickets'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) SupportDeskTicket.fromJson(item),
    ];
  }

  @override
  Future<SupportDeskTicket> createSupportDeskTicket({
    required String title,
    required String description,
    String category = 'founder_desk',
    int urgencyLevel = 2,
  }) async {
    final body = <String, dynamic>{
      'title': title.trim(),
      'description': description.trim(),
      'category': category.trim(),
      'urgency_level': urgencyLevel,
    };
    final json = await _client.postJson('/api/v1/support-desk', body);
    return SupportDeskTicket.fromJson(json);
  }

  @override
  Future<SupportDeskTicket> updateSupportDeskTicket(
    int ticketId, {
    String? status,
    int? urgencyLevel,
    bool? isClosed,
    String? replyMessage,
  }) async {
    final body = <String, dynamic>{
      if (status != null) 'status': status.trim(),
      if (urgencyLevel != null) 'urgency_level': urgencyLevel,
      if (isClosed != null) 'is_closed': isClosed,
      if (replyMessage != null && replyMessage.trim().isNotEmpty)
        'reply_message': replyMessage.trim(),
    };
    final json = await _client.patchJson(
      '/api/v1/support-desk/$ticketId',
      body,
    );
    return SupportDeskTicket.fromJson(json);
  }

  @override
  Future<SupportThreadMessagesBundle> listSupportTicketMessages(
    int ticketId, {
    int afterId = 0,
  }) async {
    final json = await _client.getJson(
      '/api/v1/threads/support_founder/$ticketId/messages',
      query: <String, String>{'after_id': '$afterId'},
    );
    return SupportThreadMessagesBundle.fromJson(json);
  }

  @override
  Future<SupportThreadMessage> postSupportTicketMessage(
    int ticketId, {
    required String body,
    int? attachmentDocumentId,
  }) async {
    final json = await _client.postJson(
      '/api/v1/threads/support_founder/$ticketId/messages',
      <String, dynamic>{
        'body': body.trim(),
        if (attachmentDocumentId != null)
          'attachment_document_id': attachmentDocumentId,
      },
    );
    return SupportThreadMessage.fromJson(json);
  }

  @override
  Future<SupportThreadSummary> moderateSupportTicketThread(
    int ticketId, {
    required bool chatActive,
  }) async {
    final json = await _client.patchJson(
      '/api/v1/threads/support_founder/$ticketId/moderation',
      <String, dynamic>{'chat_active': chatActive},
    );
    final inner =
        json['thread'] is Map<String, dynamic>
            ? json['thread'] as Map<String, dynamic>
            : json;
    return SupportThreadSummary.fromJson(inner);
  }

  @override
  Future<SystemDiagnosticsReport> getSystemDiagnostics() async {
    final json = await _client.getJson('/api/v1/diagnostics');
    return SystemDiagnosticsReport.fromJson(json);
  }

  // ---------------------------------------------------------------------------
  // Internal PUT helper (`PUT /api/v1/schools/{school_id}/microsite/{section}`)
  // ---------------------------------------------------------------------------

  Future<Map<String, dynamic>> _putJson(
    String path,
    Map<String, dynamic> body,
  ) async {
    final headers = <String, String>{
      'accept': 'application/json',
      'content-type': 'application/json',
    };
    final token = await _client.readStoredToken();
    if (token != null && token.isNotEmpty) {
      headers['authorization'] = 'Bearer $token';
    }
    final uri = AppConfig.buildApiUri(_client.baseUrl, path);
    final ownsClient = _putHttpClient == null;
    final activeClient = _putHttpClient ?? http.Client();
    late final http.Response response;
    try {
      response = await activeClient
          .put(uri, headers: headers, body: jsonEncode(body))
          .timeout(const Duration(seconds: 10));
    } finally {
      if (ownsClient) {
        activeClient.close();
      }
    }

    Map<String, dynamic> decoded = const <String, dynamic>{};
    if (response.body.trim().isNotEmpty) {
      try {
        final raw = jsonDecode(response.body);
        if (raw is Map<String, dynamic>) {
          decoded = raw;
        }
      } catch (_) {}
    }

    if (response.statusCode == 401) {
      await _client.setToken(null);
      throw _buildException(response.statusCode, decoded, 'unauthenticated');
    }
    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw _buildException(response.statusCode, decoded, 'request_failed');
    }
    return decoded;
  }

  ApiException _buildException(
    int statusCode,
    Map<String, dynamic> payload,
    String fallbackCode,
  ) {
    final err = payload['error'];
    if (err is Map<String, dynamic>) {
      return ApiException(
        statusCode: statusCode,
        code: (err['code'] as String?) ?? fallbackCode,
        message: (err['message'] as String?) ?? 'Request failed ($statusCode).',
        details:
            err['details'] is Map<String, dynamic>
                ? err['details'] as Map<String, dynamic>
                : const <String, dynamic>{},
      );
    }
    return ApiException(
      statusCode: statusCode,
      code: fallbackCode,
      message: 'Request failed ($statusCode).',
    );
  }
}
