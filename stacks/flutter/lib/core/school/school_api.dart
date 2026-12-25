import 'school_models.dart';

abstract interface class SchoolApi {
  Future<List<SchoolClassOption>> getClasses(int schoolId);

  Future<AttendanceSheet> getAttendance({
    required AttendanceMode mode,
    required String date,
    int? schoolDivId,
    int? studentId,
  });

  Future<AttendanceSheet> submitAttendance({
    required AttendanceMode mode,
    required String date,
    required int schoolDivId,
    int? timetableId,
    int? timetableDailyId,
    List<AttendanceEntryInput> entries = const <AttendanceEntryInput>[],
    String? quickFill,
    List<int>? exceptionStudentIds,
  });

  Future<List<NoticeItem>> getNotices({bool includeExpired = false});

  Future<NoticeItem> getNoticeDetail(int noticeId);

  Future<NoticeItem> createNotice({
    required NoticeTargetType targetType,
    int? targetId,
    required String title,
    required String description,
    required String expiresAt,
  });

  Future<TimetableSchedule> getTimetable({
    String? date,
    int? schoolDivId,
    int? studentId,
  });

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
  });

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
  });

  Future<void> deleteDailyTimetablePeriod(int timetableDailyId);

  Future<List<TimetableTemplateSlot>> listTimetableTemplates({
    int? schoolDivId,
    int? dayNumber,
  });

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
  });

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
  });

  Future<void> deleteTimetableTemplate(int templateId);

  Future<List<SubstituteCandidate>> findSubstitutes({
    required String date,
    required int periodNumber,
    int? subjectId,
  });

  Future<TimetablePeriod> assignSubstitute({
    required String date,
    required int schoolDivId,
    required int periodNumber,
    required int substituteTeacherId,
    int? subjectId,
    String? startTime,
    String? endTime,
    bool notifyTeacher = true,
  });

  Future<NoticeReceiptPulse> markNoticeRead(int noticeId);

  Future<NoticeReceiptPulse> acknowledgeNotice(int noticeId);

  Future<NoticeReceiptPulse> remindUnseenNotice(int noticeId);
}
