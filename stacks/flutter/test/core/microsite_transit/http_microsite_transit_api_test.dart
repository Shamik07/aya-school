import 'dart:convert';

import 'package:flutter_aya/core/api/api_exception.dart';
import 'package:flutter_aya/core/api/aya_api_client.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/microsite_transit/http_microsite_transit_api.dart';
import 'package:flutter_aya/core/microsite_transit/microsite_transit_models.dart';
import 'package:flutter_aya/core/microsite_transit/mock_microsite_transit_api.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  group('HttpMicrositeTransitApi & MockMicrositeTransitApi (S4.4, S4.5, S4.6)', () {
    test(
      'verifies S4.4 14-Tab Guest Microsite, Public Enquiry, Review, PUT CMS Section, and Google Schools Leads',
      () async {
        String? putAuthHeader;
        Map<String, dynamic>? capturedCmsPut;
        Map<String, dynamic>? capturedEnquiryPost;

        final mockHttp = MockClient((request) async {
          final route = '${request.method} ${request.url.path}';
          switch (route) {
            case 'GET /api/v1/guest-schools/1/microsite':
              expect(request.headers.containsKey('authorization'), isFalse);
              return http.Response(
                jsonEncode({
                  'guest_school_id': 1,
                  'school_id': 1,
                  'home': {
                    'title': 'Aya Demo Academy',
                    'abb': 'ADA',
                    'description': 'CBSE Campus',
                    'city': 'Pune',
                    'board': 'CBSE',
                    'is_prime': true,
                    'highlights': [
                      {
                        'item_id': 1,
                        'title': 'Robotics Lab',
                        'description': 'STEM',
                      },
                    ],
                  },
                  'founders': [
                    {
                      'founder_id': 1,
                      'name': 'Dr. Kulkarni',
                      'title': 'Chair',
                      'description': 'Educator',
                      'founder_message': 'Welcome',
                    },
                  ],
                  'principal': [
                    {
                      'principal_entry_id': 1,
                      'name': 'Dr. Asha Nair',
                      'title': 'Principal',
                      'description': 'Ph.D.',
                      'principal_message': 'Joyful learning',
                    },
                  ],
                  'teachers': [
                    {
                      'guest_teacher_id': 1,
                      'name': 'Kabir Sharma',
                      'title': 'Math Lead',
                      'description': 'M.Sc.',
                    },
                  ],
                  'staff': [
                    {
                      'guest_staff_id': 1,
                      'name': 'Nikhil Joshi',
                      'title': 'Registrar',
                      'description': 'Admissions',
                    },
                  ],
                  'alumni': [
                    {
                      'guest_alumni_id': 1,
                      'name': 'Sana Qureshi',
                      'occupation': 'Engineer',
                      'batch': 2019,
                      'description': 'Gold Medalist',
                    },
                  ],
                  'courses_and_fees': {
                    'board': 'CBSE',
                    'fee_band': 'INR 54,000/yr',
                    'public_fee_plans': [
                      {
                        'fee_plan_id': 1,
                        'title': 'Primary Annual',
                        'description': 'Grades 1-5',
                        'installments': 3,
                        'annual_total_inr': 54000,
                      },
                    ],
                  },
                  'results': [
                    {
                      'guest_result_id': 1,
                      'title': 'CBSE X 2026',
                      'overall_percentage_average': 92,
                      'overall_percentage_first': 99,
                    },
                  ],
                  'gallery': [
                    {
                      'gallery_id': 1,
                      'title': 'Science Fair',
                      'description': '2026',
                    },
                  ],
                  'reviews': {
                    'rating_avg': 5.0,
                    'review_count': 1,
                    'items': [
                      {
                        'review_id': 1,
                        'reviewer_display_name': 'Meera P.',
                        'title': 'Great',
                        'description': 'Warm faculty',
                        'stars': 5,
                      },
                    ],
                  },
                  'vacancies': [
                    {
                      'vacancy_id': 1,
                      'title': 'Math Teacher',
                      'role_type': 'teacher',
                      'employment_type': 'full_time',
                      'experience_years': 3,
                      'description': 'Middle school',
                    },
                  ],
                  'location_map': {
                    'lat': 18.5204,
                    'lng': 73.8567,
                    'city': 'Pune',
                  },
                  'contact': {
                    'address': '14 Knowledge Park',
                    'phone': '+91-20-2543-0100',
                    'contacts': [
                      {
                        'contact_id': 1,
                        'type': 'admissions',
                        'name': 'Admissions Desk',
                        'description': 'Ext 101',
                      },
                    ],
                  },
                  'enquire_config': {
                    'accepts_enquiries': true,
                    'response_sla_hours': 24,
                  },
                }),
                200,
              );

            case 'POST /api/v1/guest-schools/1/enquiries':
              expect(request.headers.containsKey('authorization'), isFalse);
              capturedEnquiryPost =
                  jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'enquiry': {
                    'enquiry_id': 42,
                    'guest_school_id': 1,
                    'school_id': 1,
                    'inquirer_name': capturedEnquiryPost!['inquirer_name'],
                    'target_grade': capturedEnquiryPost!['target_grade'],
                    'title': 'Microsite Admission Enquiry',
                    'description': capturedEnquiryPost!['description'],
                    'status': 'open',
                  },
                }),
                201,
              );

            case 'POST /api/v1/guest-schools/1/reviews':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'review': {
                    'review_id': 9,
                    'guest_school_id': 1,
                    'stars': body['stars'],
                    'title': body['title'],
                    'description': body['description'],
                  },
                  'rating_avg': 4.9,
                  'review_count': 2,
                }),
                201,
              );

            case 'PUT /api/v1/schools/1/microsite/home':
              putAuthHeader = request.headers['authorization'];
              capturedCmsPut = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'guest_school_id': 1,
                  'section': 'home',
                  'microsite': {
                    'guest_school_id': 1,
                    'school_id': 1,
                    'home': {
                      'title': 'Aya Demo Academy',
                      'abb': 'ADA',
                      'description': capturedCmsPut!['description'],
                      'highlights': capturedCmsPut!['items'],
                    },
                  },
                }),
                200,
              );

            case 'GET /api/v1/admin/google-schools':
              expect(request.url.queryParameters['city'], 'Pune');
              return http.Response(
                jsonEncode({
                  'leads': [
                    {
                      'lead_id': 1,
                      'school_name': 'Sahyadri Heritage Vidyalaya',
                      'city': 'Pune',
                      'lead_status': 'discovered',
                    },
                  ],
                }),
                200,
              );

            case 'POST /api/v1/admin/google-schools':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'lead': {
                    'lead_id': 2,
                    'school_name': body['school_name'],
                    'city': body['city'],
                    'lead_status': body['lead_status'],
                  },
                }),
                201,
              );

            case 'PATCH /api/v1/admin/google-schools/2':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'lead': {
                    'lead_id': 2,
                    'school_name': 'Lotus Public School',
                    'city': 'Pune',
                    'lead_status': body['lead_status'],
                  },
                }),
                200,
              );
          }
          return http.Response('Unhandled $route', 500);
        });

        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: mockHttp,
        );
        await client.setToken('stage4-bearer-token');
        final api = HttpMicrositeTransitApi(client, httpClient: mockHttp);

        final ms = await api.getGuestSchoolMicrosite(1);
        expect(ms.home.title, 'Aya Demo Academy');
        expect(ms.founders.single.name, 'Dr. Kulkarni');
        expect(ms.principals.single.name, 'Dr. Asha Nair');
        expect(ms.teachers.single.name, 'Kabir Sharma');
        expect(ms.staff.single.name, 'Nikhil Joshi');
        expect(ms.alumni.single.batch, 2019);
        expect(ms.coursesAndFees.publicFeePlans.single.annualTotalInr, 54000);
        expect(ms.results.single.overallAverage, 92);
        expect(ms.gallery.single.title, 'Science Fair');
        expect(ms.reviews.reviewCount, 1);
        expect(ms.vacancies.single.title, 'Math Teacher');
        expect(ms.locationMap.lat, 18.5204);
        expect(ms.contact.contacts.single.name, 'Admissions Desk');
        expect(ms.enquireConfig.responseSlaHours, 24);

        final receipt = await api.submitPublicSchoolEnquiry(
          1,
          inquirerName: 'Anjali Deshmukh',
          inquirerEmail: 'anjali@aya.example.test',
          targetGrade: 'Grade 1-4',
          description: 'Requesting Saturday campus tour.',
        );
        expect(receipt.enquiryId, 42);
        expect(capturedEnquiryPost!['target_grade'], 'Grade 1-4');

        final reviewRes = await api.submitGuestSchoolReview(
          1,
          stars: 5,
          title: 'Wonderful STEM labs',
          description: 'Caring teachers.',
        );
        expect(reviewRes.reviewCount, 2);

        final updatedMs = await api.updateMicrositeSection(
          1,
          'home',
          <String, dynamic>{
            'description': 'Updated CBSE & Robotics Campus',
            'items': [
              {'title': 'Solar Astronomy Dome', 'description': 'Night sky lab'},
            ],
          },
        );
        expect(putAuthHeader, 'Bearer stage4-bearer-token');
        expect(updatedMs.home.description, 'Updated CBSE & Robotics Campus');

        final leads = await api.listGoogleSchoolLeads(city: 'Pune');
        expect(leads.single.schoolName, 'Sahyadri Heritage Vidyalaya');

        final createdLead = await api.createGoogleSchoolLead(
          schoolName: 'Lotus Public School',
          city: 'Pune',
        );
        expect(createdLead.leadStatus, GoogleSchoolLeadStatus.discovered);

        final promotedLead = await api.updateGoogleSchoolLead(
          2,
          leadStatus: GoogleSchoolLeadStatus.demoScheduled,
        );
        expect(promotedLead.leadStatus, GoogleSchoolLeadStatus.demoScheduled);
      },
    );

    test(
      'verifies S4.5 Maps, Bus Fleet CRUD, 403 location_tracking_not_opted_in, Guardian-only opt-in, and 24h rolling ping expiry',
      () async {
        final mockHttp = MockClient((request) async {
          final route = '${request.method} ${request.url.path}';
          switch (route) {
            case 'GET /api/v1/guest-schools/map':
              return http.Response(
                jsonEncode({
                  'pins': [
                    {
                      'guest_school_id': 1,
                      'school_id': 1,
                      'title': 'Aya Demo Academy',
                      'abb': 'ADA',
                      'city': 'Pune',
                      'lat': 18.5204,
                      'lng': 73.8567,
                      'is_prime': true,
                    },
                  ],
                }),
                200,
              );
            case 'GET /api/v1/transit/buses':
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'buses': [
                    {
                      'bus_id': 1,
                      'school_id': 1,
                      'bus_name': 'North Express',
                      'registration_number': 'MH-02-AB-1024',
                      'capacity': 40,
                      'is_operational': true,
                    },
                  ],
                }),
                200,
              );
            case 'POST /api/v1/transit/buses':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'bus': {
                    'bus_id': 3,
                    'school_id': 1,
                    'bus_name': body['bus_name'],
                    'registration_number': body['registration_number'],
                    'capacity': body['capacity'],
                  },
                }),
                201,
              );
            case 'POST /api/v1/transit/buses/3/drivers':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'driver': {
                    'driver_id': 11,
                    'bus_id': 3,
                    'driver_name': body['driver_name'],
                  },
                }),
                201,
              );
            case 'POST /api/v1/transit/buses/3/stops':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'stop': {
                    'stop_id': 21,
                    'bus_id': 3,
                    'stop_order': body['stop_order'],
                    'stop_name': body['stop_name'],
                    'lat': body['lat'],
                    'lng': body['lng'],
                  },
                }),
                201,
              );
            case 'GET /api/v1/transit/locate/1001':
              return http.Response(
                jsonEncode({
                  'error': {
                    'code': 'location_tracking_not_opted_in',
                    'message': 'Guardian opt-in is disabled.',
                  },
                }),
                403,
              );
          }
          return http.Response(jsonEncode({'ok': true}), 200);
        });

        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: mockHttp,
        );
        await client.setToken('transit-token');
        final httpApi = HttpMicrositeTransitApi(client, httpClient: mockHttp);

        final mapBundle = await httpApi.getPublicSchoolsMap();
        expect(mapBundle.pins.single.title, 'Aya Demo Academy');

        final buses = await httpApi.listBuses();
        expect(buses.single.registrationNumber, 'MH-02-AB-1024');

        final createdBus = await httpApi.createBus(
          busName: 'South Campus Shuttle',
          registrationNumber: 'MH-12-XY-9090',
        );
        expect(createdBus.busId, 3);

        final addedDriver = await httpApi.addBusDriver(
          3,
          driverName: 'Ganesh Pawar',
        );
        expect(addedDriver.driverId, 11);

        final addedStop = await httpApi.addBusStop(
          3,
          stopName: 'Karve Nagar Chowk',
          stopOrder: 1,
          lat: 18.4890,
          lng: 73.8200,
        );
        expect(addedStop.stopName, 'Karve Nagar Chowk');

        await expectLater(
          httpApi.locateStudent(1001),
          throwsA(
            isA<ApiException>()
                .having((e) => e.statusCode, 'statusCode', 403)
                .having(
                  (e) => e.code,
                  'code',
                  'location_tracking_not_opted_in',
                ),
          ),
        );

        // Verify deterministic MockMicrositeTransitApi privacy & 24h rolling retention
        var simulatedNow = DateTime.utc(2026, 12, 21, 8, 0, 0);
        final auth = MockAuthApi();
        final mockTransit = MockMicrositeTransitApi(
          authApi: auth,
          clock: () => simulatedNow,
        );

        // School Admin CANNOT opt a student IN (403 forbidden_role)
        await auth.signIn(
          identifier: MockAuthApi.adminIdentifier,
          password: MockAuthApi.demoPassword,
        );
        await auth.switchContext(schoolId: 1, role: AyaRole.schoolAdmin);
        await expectLater(
          mockTransit.setStudentLocationConsent(1001, optIn: true),
          throwsA(
            isA<ApiException>().having((e) => e.code, 'code', 'forbidden_role'),
          ),
        );

        // Default OFF -> locateStudent throws 403 location_tracking_not_opted_in
        await expectLater(
          mockTransit.locateStudent(1001),
          throwsA(
            isA<ApiException>().having(
              (e) => e.code,
              'code',
              'location_tracking_not_opted_in',
            ),
          ),
        );

        // Linked Guardian (Meera) opts Asha (#1001) IN -> succeeds & records ping
        await auth.signIn(
          identifier: MockAuthApi.guardianIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final optedIn = await mockTransit.setStudentLocationConsent(
          1001,
          optIn: true,
        );
        expect(optedIn.optIn, isTrue);

        final locatedFresh = await mockTransit.locateStudent(1001);
        expect(locatedFresh.recentPingsCount, 1);
        expect(locatedFresh.studentLocation, isNotNull);

        // Advance clock by 25 hours (>24h retention window) -> expired ping auto-purged!
        simulatedNow = simulatedNow.add(const Duration(hours: 25));
        final locatedAfter25h = await mockTransit.locateStudent(1001);
        expect(locatedAfter25h.purgedExpiredPings, 1);
        expect(locatedAfter25h.recentPingsCount, 0);
        expect(locatedAfter25h.studentLocation, isNull);
      },
    );

    test(
      'verifies S4.6 Medical Emergencies, Multi-Tier Approvals, Founder Support Thread, and System Diagnostics',
      () async {
        final mockHttp = MockClient((request) async {
          final route = '${request.method} ${request.url.path}';
          switch (route) {
            case 'GET /api/v1/medical-emergencies':
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'student_records': [
                    {
                      'medical_emergency_student_id': 1,
                      'student_id': 1001,
                      'student_name': 'Asha Patel',
                      'blood_group': 'O+',
                      'allergies': 'Peanuts',
                    },
                  ],
                  'employee_records': const <Map<String, dynamic>>[],
                }),
                200,
              );
            case 'PATCH /api/v1/medical-emergencies/student/1001':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'profile_type': 'student',
                  'profile': {
                    'medical_emergency_student_id': 1,
                    'student_id': 1001,
                    'student_name': 'Asha Patel',
                    'blood_group': body['blood_group'],
                    'medications': body['medications'],
                  },
                }),
                200,
              );
            case 'GET /api/v1/approvals':
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'tier': 'all',
                  'counts_by_tier': {'principal': 1, 'total_pending': 1},
                  'items': [
                    {
                      'tier': 'principal',
                      'item_id': 1,
                      'school_id': 1,
                      'title': 'Lab Microscope',
                      'description': 'Optical microscope',
                      'status': 'pending',
                    },
                  ],
                }),
                200,
              );
            case 'POST /api/v1/approvals/principal/1/decide':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'item': {
                    'tier': 'principal',
                    'item_id': 1,
                    'school_id': 1,
                    'status':
                        body['decision'] == 'approve' ? 'approved' : 'rejected',
                    'reply_description': body['note'],
                  },
                }),
                200,
              );
            case 'GET /api/v1/support-desk':
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'tickets': [
                    {
                      'ticket_id': 1,
                      'school_id': 1,
                      'category': 'founder_desk',
                      'title': 'Logo alignment',
                      'description': 'Help',
                      'urgency_level': 3,
                      'status': 'open',
                    },
                  ],
                }),
                200,
              );
            case 'POST /api/v1/threads/support_founder/1/messages':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'message': {
                    'message_id': 5,
                    'thread_id': 701,
                    'sender_name': 'Devika Kulkarni',
                    'sender_role': 'school_admin',
                    'body': body['body'],
                  },
                }),
                201,
              );
            case 'GET /api/v1/diagnostics':
              return http.Response(
                jsonEncode({
                  'status': 'ok',
                  'service': 'aya-php',
                  'version': '1.4.0',
                  'environment': 'production',
                  'db': {
                    'connected': true,
                    'mysql_version': '8.4.3',
                    'character_set': 'utf8mb4',
                    'collation': 'utf8mb4_0900_ai_ci',
                    'utf8mb4_healthy': true,
                    'table_count': 334,
                  },
                  'schema_migrations': ['001_aya_v1_reconcile.sql'],
                  'dms_storage': {'driver': 's3', 'max_upload_bytes': 10485760},
                  'route_domains': [
                    {'domain': 'dms_v2', 'prefix': '/api/v1/dms/*'},
                  ],
                }),
                200,
              );
          }
          return http.Response('Unhandled $route', 500);
        });

        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: mockHttp,
        );
        await client.setToken('ops-token');
        final api = HttpMicrositeTransitApi(client, httpClient: mockHttp);

        final med = await api.listMedicalProfiles();
        expect(med.studentRecords.single.bloodGroup, 'O+');

        final updatedMed = await api.upsertMedicalProfile(
          profileType: 'student',
          targetId: 1001,
          bloodGroup: 'O+',
          medications: 'Spacer Inhaler',
        );
        expect(updatedMed.medications, 'Spacer Inhaler');

        final approvals = await api.listMultiTierApprovals();
        expect(approvals.totalPending, 1);

        final decided = await api.decideMultiTierApproval(
          'principal',
          1,
          approved: true,
          note: 'Approved for Term 2',
        );
        expect(decided.status, 'approved');

        final tickets = await api.listSupportDeskTickets();
        expect(tickets.single.category, 'founder_desk');

        final postedMsg = await api.postSupportTicketMessage(
          1,
          body: 'Confirmed crest vector works!',
        );
        expect(postedMsg.body, 'Confirmed crest vector works!');

        final diag = await api.getSystemDiagnostics();
        expect(diag.db.mysqlVersion, '8.4.3');
        expect(diag.db.collation, 'utf8mb4_0900_ai_ci');
        expect(diag.db.tableCount, 334);
        expect(diag.dmsStorage.isCloudflareR2OrS3, isTrue);
      },
    );
  });
}
