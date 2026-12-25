import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_aya/core/api/aya_api_client.dart';
import 'package:flutter_aya/core/school/http_school_api.dart';
import 'package:flutter_aya/core/school/school_models.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  group('HttpSchoolApi', () {
    test(
      'parses exact aya-v1.yaml classes, attendance, notices, and timetable schemas',
      () async {
        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: MockClient((request) async {
            if (request.url.path == '/api/v1/schools/1/classes') {
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'classes': [
                    {
                      'school_class_id': 1,
                      'school_id': 1,
                      'class_name': 'Grade 5',
                      'class_abb': 'G5',
                      'divisions': [
                        {
                          'school_div_id': 1,
                          'div_name': '5-A',
                          'div_abb': '5A',
                        },
                      ],
                    },
                  ],
                }),
                200,
              );
            }
            if (request.url.path == '/api/v1/attendance' &&
                request.method == 'POST') {
              return http.Response(
                jsonEncode({
                  'attendance_id': 10,
                  'school_id': 1,
                  'school_div_id': 1,
                  'date': '2026-12-20',
                  'total': 2,
                  'present': 1,
                  'absent': 1,
                  'records': [
                    {
                      'student_id': 1001,
                      'student_name': 'Asha Patel',
                      'roll_number': 1,
                      'school_div_id': 1,
                      'status': 'present',
                      'student_is_present': true,
                      'student_is_late': false,
                      'student_is_expected': true,
                      'date': '2026-12-20',
                    },
                    {
                      'student_id': 1002,
                      'student_name': 'Rohan Patel',
                      'roll_number': 2,
                      'school_div_id': 1,
                      'status': 'absent',
                      'student_is_present': false,
                      'student_is_late': false,
                      'student_is_expected': true,
                      'date': '2026-12-20',
                    },
                  ],
                }),
                201,
              );
            }
            if (request.url.path == '/api/v1/notices' &&
                request.method == 'POST') {
              return http.Response(
                jsonEncode({
                  'notice': {
                    'notify_id': 9,
                    'school_id': 1,
                    'title': 'Exam Schedule',
                    'description': 'Mid-terms start Monday',
                    'target_type': 'school',
                    'target_id': 1,
                    'expires_at': '2026-12-30T23:59:59Z',
                    'is_expired': false,
                    'created_at': '2026-12-20T09:00:00Z',
                    'created_by_prime_id': 104,
                  },
                }),
                201,
              );
            }
            if (request.url.path == '/api/v1/timetable') {
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'school_div_id': 1,
                  'date': '2026-12-20',
                  'periods': [
                    {
                      'timetable_daily_id': 1,
                      'timetable_template_id': 1,
                      'period_number': 1,
                      'start_time': '08:30:00',
                      'end_time': '09:15:00',
                      'subject_id': 1,
                      'subject_title': 'Mathematics',
                      'subject_abb': 'MTH',
                      'teacher_id': 3001,
                      'teacher_name': 'Kabir Sharma',
                      'class_room_location_id': 1,
                      'room_title': 'Room 101',
                      'is_break': false,
                      'source': 'daily',
                    },
                  ],
                }),
                200,
              );
            }
            return http.Response('{}', 404);
          }),
        );
        await client.setToken('tok-1');
        final api = HttpSchoolApi(client);

        final classes = await api.getClasses(1);
        expect(classes.single.divisions.single.schoolDivId, 1);
        expect(classes.single.divisions.single.divName, '5-A');

        final sheet = await api.submitAttendance(
          mode: AttendanceMode.daily,
          date: '2026-12-20',
          schoolDivId: 1,
          entries: const [
            AttendanceEntryInput(
              studentId: 1001,
              status: AttendanceStatus.present,
            ),
            AttendanceEntryInput(
              studentId: 1002,
              status: AttendanceStatus.absent,
            ),
          ],
        );
        expect(sheet.absentCount, 1);
        expect(sheet.records.first.rollNumber, 1);

        final notice = await api.createNotice(
          targetType: NoticeTargetType.school,
          title: 'Exam Schedule',
          description: 'Mid-terms start Monday',
          expiresAt: '2026-12-30T23:59:59Z',
        );
        expect(notice.notifyId, 9);
        expect(notice.createdByPrimeId, 104);

        final timetable = await api.getTimetable(
          date: '2026-12-20',
          schoolDivId: 1,
        );
        expect(timetable.periods.single.subjectTitle, 'Mathematics');
        expect(timetable.periods.single.roomTitle, 'Room 101');
        expect(timetable.periods.single.source, 'daily');
      },
    );
  });
}
