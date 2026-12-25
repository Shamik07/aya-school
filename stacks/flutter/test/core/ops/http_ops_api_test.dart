import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_aya/core/api/aya_api_client.dart';
import 'package:flutter_aya/core/ops/http_ops_api.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  group('HttpOpsApi', () {
    test(
      'parses Wave B dashboard, finance, exams, feedback, learning, campus ops & settings',
      () async {
        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: MockClient((request) async {
            switch ('${request.method} ${request.url.path}') {
              case 'GET /api/v1/dashboard':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'school_name': 'Aya Demo Academy',
                    'school_abb': 'ADA',
                    'role': 'teacher',
                    'date': '2026-12-20',
                    'kpis': {
                      'students_total': 2,
                      'attendance_today_present': 2,
                      'attendance_today_total': 2,
                      'active_notices': 1,
                      'timetable_periods_today': 1,
                      'pending_assignments': 1,
                      'pending_fees_count': 2,
                      'pending_fees_amount': 6850.0,
                      'pending_requests': 1,
                      'upcoming_holidays': 1,
                    },
                    'recent_notices': <Map<String, dynamic>>[],
                    'recent_assignments': <Map<String, dynamic>>[],
                  }),
                  200,
                );
              case 'GET /api/v1/guest-schools':
                return http.Response(
                  jsonEncode({
                    'guest_schools': [
                      {
                        'guest_school_id': 1,
                        'school_id': 1,
                        'title': 'Aya Demo Academy',
                        'description': 'Demo',
                        'abb': 'ADA',
                        'is_prime': true,
                      },
                    ],
                  }),
                  200,
                );
              case 'GET /api/v1/guest-schools/1/results':
                return http.Response(
                  jsonEncode({
                    'guest_school': {
                      'guest_school_id': 1,
                      'title': 'Aya Demo Academy',
                      'abb': 'ADA',
                    },
                    'results': [
                      {
                        'guest_result_id': 1,
                        'title': 'Term 1 Summary',
                        'overall_percentage_average': 85,
                      },
                    ],
                  }),
                  200,
                );
              case 'POST /api/v1/fees/collect':
                return http.Response(
                  jsonEncode({
                    'fee_student': {
                      'fee_student_id': 2,
                      'fee_id': 1,
                      'school_id': 1,
                      'student_id': 1002,
                      'student_name': 'Rohan Patel',
                      'fee_title': 'Tuition',
                      'total_due': 6000,
                      'amount_paid': 6000,
                      'is_paid': true,
                      'collected_method': 'upi',
                    },
                  }),
                  200,
                );
              case 'GET /api/v1/finances/cashflow':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'summary': {
                      'total_income': 12000,
                      'total_expense': 4000,
                      'net': 8000,
                    },
                    'months': <Map<String, dynamic>>[],
                    'entries': <Map<String, dynamic>>[],
                  }),
                  200,
                );
              case 'POST /api/v1/quizzes/1/attempt':
                return http.Response(
                  jsonEncode({
                    'quiz_database_id': 1,
                    'selected_option': 'a',
                    'correct_option': 'a',
                    'is_correct': true,
                    'points_awarded': 10,
                  }),
                  200,
                );
              case 'PATCH /api/v1/settings':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'role': 'teacher',
                    'settings': [
                      {
                        'setting_id': 1,
                        'title': 'Push Alerts',
                        'type': 'Notifications',
                        'type_id': 'push',
                        'is_on': false,
                      },
                    ],
                  }),
                  200,
                );
              case 'GET /api/v1/subscription':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'subscription': {
                      'subscription_client_id': 1,
                      'is_active': true,
                      'plan_id': 1,
                      'plan_title': 'Aya Campus Standard',
                      'plan_abb': 'STD',
                      'number_of_days': 365,
                      'charge_per_student': 365,
                      'tax_title': 'GST',
                      'tax_rate': 18,
                    },
                    'bills': <Map<String, dynamic>>[],
                  }),
                  200,
                );
              default:
                return http.Response('{}', 404);
            }
          }),
        );
        await client.setToken('tok-ops');
        final api = HttpOpsApi(client);

        final dash = await api.getDashboard();
        expect(dash.schoolName, 'Aya Demo Academy');
        expect(dash.kpis.pendingFeesAmount, 6850.0);

        final guests = await api.listGuestSchools();
        expect(guests.first.title, 'Aya Demo Academy');
        final guestRes = await api.getGuestSchoolResults(1);
        expect(guestRes.results.first.overallAverage, 85);

        final fee = await api.collectFee(
          feeStudentId: 2,
          collectedMethod: 'upi',
          amountPaid: 6000,
        );
        expect(fee.isPaid, isTrue);

        final cf = await api.getCashflow();
        expect(cf.summary.net, 8000);

        final attempt = await api.attemptQuiz(1, selectedOption: 'a');
        expect(attempt.isCorrect, isTrue);
        expect(attempt.pointsAwarded, 10);

        final updatedSettings = await api.updateSetting(
          settingId: 1,
          isOn: false,
        );
        expect(updatedSettings.first.isOn, isFalse);

        final sub = await api.getSubscription();
        expect(sub.subscription.planTitle, 'Aya Campus Standard');
      },
    );
  });
}
