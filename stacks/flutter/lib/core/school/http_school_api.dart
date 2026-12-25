import '../api/aya_api_client.dart';
import 'school_api.dart';
import 'school_models.dart';

/// REST/OpenAPI implementation of [SchoolApi] backed by `/api/v1/*`.
final class HttpSchoolApi implements SchoolApi {
  HttpSchoolApi(this._client);

  final AyaApiClient _client;

  @override
  Future<List<SchoolClassOption>> getClasses(int schoolId) async {
    final res = await _client.getJson('/api/v1/schools/$schoolId/classes');
    final rawList = res['classes'] as List<dynamic>? ?? const <dynamic>[];
    return <SchoolClassOption>[
      for (final item in rawList)
        SchoolClassOption.fromJson(item as Map<String, dynamic>),
    ];
  }

  @override
  Future<AttendanceSheet> getAttendance({
    required AttendanceMode mode,
    required String date,
    int? schoolDivId,
    int? studentId,
  }) async {
    final query = <String, String>{
      'mode': mode.wireValue,
      'date': date,
      if (schoolDivId != null) 'school_div_id': '$schoolDivId',
      if (studentId != null) 'student_id': '$studentId',
    };
    final res = await _client.getJson('/api/v1/attendance', query: query);
    return AttendanceSheet.fromJson(res, fallbackMode: mode);
  }

  @override
  Future<AttendanceSheet> submitAttendance({
    required AttendanceMode mode,
    required String date,
    required int schoolDivId,
    int? timetableId,
    int? timetableDailyId,
    List<AttendanceEntryInput> entries = const <AttendanceEntryInput>[],
    String? quickFill,
    List<int>? exceptionStudentIds,
  }) async {
    final payload = <String, dynamic>{
      'mode': mode.wireValue,
      'date': date,
      'school_div_id': schoolDivId,
      if (timetableId != null) 'timetable_id': timetableId,
      if (timetableDailyId != null) 'timetable_daily_id': timetableDailyId,
      if (quickFill != null && quickFill.trim().isNotEmpty)
        'quick_fill': quickFill.trim(),
      if (exceptionStudentIds != null && exceptionStudentIds.isNotEmpty)
        'exception_student_ids': exceptionStudentIds,
      if (entries.isNotEmpty || quickFill == null)
        'entries': <Map<String, dynamic>>[
          for (final entry in entries) entry.toJson(),
        ],
    };
    final res = await _client.postJson('/api/v1/attendance', payload);
    return AttendanceSheet.fromJson(res, fallbackMode: mode);
  }

  @override
  Future<List<NoticeItem>> getNotices({bool includeExpired = false}) async {
    final res = await _client.getJson(
      '/api/v1/notices',
      query: <String, String>{
        'include_expired': includeExpired ? 'true' : 'false',
      },
    );
    final rawList = res['notices'] as List<dynamic>? ?? const <dynamic>[];
    return <NoticeItem>[
      for (final item in rawList)
        NoticeItem.fromJson(item as Map<String, dynamic>),
    ];
  }

  @override
  Future<NoticeItem> getNoticeDetail(int noticeId) async {
    final res = await _client.getJson('/api/v1/notices/$noticeId');
    final rawNotice = res['notice'] as Map<String, dynamic>? ?? res;
    return NoticeItem.fromJson(rawNotice);
  }

  @override
  Future<NoticeItem> createNotice({
    required NoticeTargetType targetType,
    int? targetId,
    required String title,
    required String description,
    required String expiresAt,
  }) async {
    final res = await _client.postJson('/api/v1/notices', <String, dynamic>{
      'target_type': targetType.wireValue,
      if (targetId != null) 'target_id': targetId,
      'title': title.trim(),
      'description': description.trim(),
      'expires_at': expiresAt,
    });
    final rawNotice = res['notice'] as Map<String, dynamic>? ?? res;
    return NoticeItem.fromJson(rawNotice);
  }

  @override
  Future<TimetableSchedule> getTimetable({
    String? date,
    int? schoolDivId,
    int? studentId,
  }) async {
    final query = <String, String>{
      if (date != null && date.isNotEmpty) 'date': date,
      if (schoolDivId != null) 'school_div_id': '$schoolDivId',
      if (studentId != null) 'student_id': '$studentId',
    };
    final res = await _client.getJson('/api/v1/timetable', query: query);
    return TimetableSchedule.fromJson(res);
  }

  @override
  Future<TimetablePeriod> createDailyTimetablePeriod({
    required String date,
    required int schoolDivId,
    required int periodNumber,
    required String startTime,
    required String endTime,
    int? subjectId,
    String? subjectTitle,
    int? teacherId,
    String? teacherName,
    int? classRoomLocationId,
    String? roomTitle,
    bool isBreak = false,
  }) async {
    final res = await _client.postJson('/api/v1/timetable', <String, dynamic>{
      'date': date,
      'school_div_id': schoolDivId,
      'period_number': periodNumber,
      'start_time': startTime,
      'end_time': endTime,
      if (subjectId != null) 'subject_id': subjectId,
      if (teacherId != null) 'teacher_id': teacherId,
      if (classRoomLocationId != null)
        'class_room_location_id': classRoomLocationId,
      'is_break': isBreak,
    });
    return TimetablePeriod.fromJson(
      res['period'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<TimetablePeriod> updateDailyTimetablePeriod(
    int timetableDailyId, {
    int? periodNumber,
    String? startTime,
    String? endTime,
    int? subjectId,
    String? subjectTitle,
    int? teacherId,
    String? teacherName,
    int? classRoomLocationId,
    String? roomTitle,
    bool? isBreak,
  }) async {
    final res = await _client
        .patchJson('/api/v1/timetable/$timetableDailyId', <String, dynamic>{
          if (periodNumber != null) 'period_number': periodNumber,
          if (startTime != null) 'start_time': startTime,
          if (endTime != null) 'end_time': endTime,
          if (subjectId != null) 'subject_id': subjectId,
          if (teacherId != null) 'teacher_id': teacherId,
          if (classRoomLocationId != null)
            'class_room_location_id': classRoomLocationId,
          if (isBreak != null) 'is_break': isBreak,
        });
    return TimetablePeriod.fromJson(
      res['period'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<void> deleteDailyTimetablePeriod(int timetableDailyId) async {
    await _client.deleteJson('/api/v1/timetable/$timetableDailyId');
  }

  @override
  Future<List<TimetableTemplateSlot>> listTimetableTemplates({
    int? schoolDivId,
    int? dayNumber,
  }) async {
    final res = await _client.getJson(
      '/api/v1/timetable/templates',
      query: <String, String>{
        if (schoolDivId != null) 'school_div_id': '$schoolDivId',
        if (dayNumber != null) 'day_number': '$dayNumber',
      },
    );
    final raw = res['templates'] as List<dynamic>? ?? const <dynamic>[];
    return <TimetableTemplateSlot>[
      for (final item in raw)
        if (item is Map<String, dynamic>) TimetableTemplateSlot.fromJson(item),
    ];
  }

  @override
  Future<TimetableTemplateSlot> createTimetableTemplate({
    required int schoolDivId,
    required int dayNumber,
    required int periodNumber,
    required String startTime,
    required String endTime,
    int? subjectId,
    String? subjectTitle,
    int? teacherId,
    String? teacherName,
    int? classRoomLocationId,
    String? roomTitle,
    bool isBreak = false,
  }) async {
    final res = await _client
        .postJson('/api/v1/timetable/templates', <String, dynamic>{
          'school_div_id': schoolDivId,
          'day_number': dayNumber,
          'period_number': periodNumber,
          'start_time': startTime,
          'end_time': endTime,
          if (subjectId != null) 'subject_id': subjectId,
          if (teacherId != null) 'teacher_id': teacherId,
          if (classRoomLocationId != null)
            'class_room_location_id': classRoomLocationId,
          'is_break': isBreak,
        });
    return TimetableTemplateSlot.fromJson(
      res['template'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<TimetableTemplateSlot> updateTimetableTemplate(
    int templateId, {
    int? dayNumber,
    int? periodNumber,
    String? startTime,
    String? endTime,
    int? subjectId,
    String? subjectTitle,
    int? teacherId,
    String? teacherName,
    int? classRoomLocationId,
    String? roomTitle,
    bool? isBreak,
  }) async {
    final res = await _client
        .patchJson('/api/v1/timetable/templates/$templateId', <String, dynamic>{
          if (dayNumber != null) 'day_number': dayNumber,
          if (periodNumber != null) 'period_number': periodNumber,
          if (startTime != null) 'start_time': startTime,
          if (endTime != null) 'end_time': endTime,
          if (subjectId != null) 'subject_id': subjectId,
          if (teacherId != null) 'teacher_id': teacherId,
          if (classRoomLocationId != null)
            'class_room_location_id': classRoomLocationId,
          if (isBreak != null) 'is_break': isBreak,
        });
    return TimetableTemplateSlot.fromJson(
      res['template'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<void> deleteTimetableTemplate(int templateId) async {
    await _client.deleteJson('/api/v1/timetable/templates/$templateId');
  }

  @override
  Future<List<SubstituteCandidate>> findSubstitutes({
    required String date,
    required int periodNumber,
    int? subjectId,
  }) async {
    final json = await _client.getJson(
      '/api/v1/timetable/substitutes',
      query: {
        'date': date,
        'period_number': '$periodNumber',
        if (subjectId != null) 'subject_id': '$subjectId',
      },
    );
    final raw = json['candidates'];
    if (raw is! List) return const [];
    return raw
        .whereType<Map<String, dynamic>>()
        .map(SubstituteCandidate.fromJson)
        .toList();
  }

  @override
  Future<TimetablePeriod> assignSubstitute({
    required String date,
    required int schoolDivId,
    required int periodNumber,
    required int substituteTeacherId,
    int? subjectId,
    String? startTime,
    String? endTime,
    bool notifyTeacher = true,
  }) async {
    final json = await _client
        .postJson('/api/v1/timetable/substitutes/assign', {
          'date': date,
          'school_div_id': schoolDivId,
          'period_number': periodNumber,
          'substitute_teacher_id': substituteTeacherId,
          if (subjectId != null) 'subject_id': subjectId,
          if (startTime != null) 'start_time': startTime,
          if (endTime != null) 'end_time': endTime,
          'notify_teacher': notifyTeacher,
        });
    final period = json['period'];
    if (period is Map<String, dynamic>) {
      return TimetablePeriod.fromJson(period);
    }
    return TimetablePeriod(
      periodNumber: periodNumber,
      subjectTitle: 'Substitute Period',
    );
  }

  @override
  Future<NoticeReceiptPulse> markNoticeRead(int noticeId) async {
    final json = await _client.postJson(
      '/api/v1/notices/$noticeId/read',
      const <String, dynamic>{},
    );
    return NoticeReceiptPulse(
      notifyId: noticeId,
      seenCount: (json['seen_count'] as num?)?.toInt() ?? 1,
      totalRecipients: (json['total_recipients'] as num?)?.toInt() ?? 1,
      isRead: true,
    );
  }

  @override
  Future<NoticeReceiptPulse> acknowledgeNotice(int noticeId) async {
    final json = await _client.postJson(
      '/api/v1/notices/$noticeId/acknowledge',
      const <String, dynamic>{},
    );
    return NoticeReceiptPulse(
      notifyId: noticeId,
      seenCount: (json['seen_count'] as num?)?.toInt() ?? 1,
      totalRecipients: (json['total_recipients'] as num?)?.toInt() ?? 1,
      isRead: true,
      isAcknowledged: true,
    );
  }

  @override
  Future<NoticeReceiptPulse> remindUnseenNotice(int noticeId) async {
    final json = await _client.postJson(
      '/api/v1/notices/$noticeId/remind',
      const <String, dynamic>{},
    );
    return NoticeReceiptPulse(
      notifyId: noticeId,
      seenCount: (json['seen_count'] as num?)?.toInt() ?? 0,
      totalRecipients: (json['total_recipients'] as num?)?.toInt() ?? 0,
      remindedCount: (json['reminded_count'] as num?)?.toInt() ?? 0,
    );
  }
}
