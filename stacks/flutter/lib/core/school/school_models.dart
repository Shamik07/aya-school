enum AttendanceMode {
  daily('daily', 'Daily'),
  period('period', 'Period'),
  absentees('absentees', 'Absentees'),
  defaulters('defaulters', 'Defaulters');

  const AttendanceMode(this.wireValue, this.label);

  final String wireValue;
  final String label;

  static AttendanceMode fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final mode in AttendanceMode.values) {
      if (mode.wireValue == normalized) return mode;
    }
    return AttendanceMode.daily;
  }
}

enum AttendanceStatus {
  present('present', 'Present'),
  absent('absent', 'Absent'),
  late('late', 'Late');

  const AttendanceStatus(this.wireValue, this.label);

  final String wireValue;
  final String label;

  static AttendanceStatus fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final value in AttendanceStatus.values) {
      if (value.wireValue == normalized) return value;
    }
    return AttendanceStatus.present;
  }
}

final class SchoolDivisionOption {
  const SchoolDivisionOption({
    required this.schoolDivId,
    required this.divName,
    this.divAbb,
    this.className = '',
  });

  final int schoolDivId;
  final String divName;
  final String? divAbb;
  final String className;

  String get displayLabel =>
      className.isEmpty ? divName : '$className • $divName';

  factory SchoolDivisionOption.fromJson(
    Map<String, dynamic> json, {
    String fallbackClassName = '',
  }) {
    return SchoolDivisionOption(
      schoolDivId: _readInt(json['school_div_id'] ?? json['division_id']),
      divName:
          (json['div_name'] as String?) ??
          (json['division_name'] as String?) ??
          (json['school_div_name'] as String?) ??
          (json['name'] as String?) ??
          'Division',
      divAbb: json['div_abb'] as String?,
      className: (json['class_name'] as String?) ?? fallbackClassName,
    );
  }
}

final class SchoolClassOption {
  const SchoolClassOption({
    required this.schoolClassId,
    required this.schoolId,
    required this.className,
    required this.divisions,
    this.classAbb,
  });

  final int schoolClassId;
  final int schoolId;
  final String className;
  final String? classAbb;
  final List<SchoolDivisionOption> divisions;

  factory SchoolClassOption.fromJson(Map<String, dynamic> json) {
    final name =
        (json['class_name'] as String?) ??
        (json['school_class_name'] as String?) ??
        (json['name'] as String?) ??
        'Class';
    final rawDivisions =
        json['divisions'] as List<dynamic>? ?? const <dynamic>[];
    return SchoolClassOption(
      schoolClassId: _readInt(json['school_class_id'] ?? json['class_id']),
      schoolId: _readInt(json['school_id']),
      className: name,
      classAbb: json['class_abb'] as String?,
      divisions: <SchoolDivisionOption>[
        for (final item in rawDivisions)
          SchoolDivisionOption.fromJson(
            item as Map<String, dynamic>,
            fallbackClassName: name,
          ),
      ],
    );
  }
}

final class AttendanceEntryInput {
  const AttendanceEntryInput({required this.studentId, required this.status});

  final int studentId;
  final AttendanceStatus status;

  Map<String, dynamic> toJson() => <String, dynamic>{
    'student_id': studentId,
    'status': status.wireValue,
  };
}

final class AttendanceRecord {
  const AttendanceRecord({
    required this.studentId,
    required this.studentName,
    required this.status,
    this.rollNumber,
    this.schoolDivId = 0,
    this.date = '',
    this.timetableId,
    this.timetableDailyId,
    this.periodNumber,
  });

  final int studentId;
  final String studentName;
  final AttendanceStatus status;
  final int? rollNumber;
  final int schoolDivId;
  final String date;
  final int? timetableId;
  final int? timetableDailyId;
  final int? periodNumber;

  AttendanceRecord copyWith({AttendanceStatus? status}) {
    return AttendanceRecord(
      studentId: studentId,
      studentName: studentName,
      status: status ?? this.status,
      rollNumber: rollNumber,
      schoolDivId: schoolDivId,
      date: date,
      timetableId: timetableId,
      timetableDailyId: timetableDailyId,
      periodNumber: periodNumber,
    );
  }

  factory AttendanceRecord.fromJson(Map<String, dynamic> json) {
    final statusRaw = json['status'] as String?;
    AttendanceStatus resolvedStatus;
    if (statusRaw != null && statusRaw.isNotEmpty) {
      resolvedStatus = AttendanceStatus.fromWire(statusRaw);
    } else {
      final isPresent = _readBool(json['student_is_present']);
      final isLate = _readBool(json['student_is_late']);
      resolvedStatus =
          !isPresent
              ? AttendanceStatus.absent
              : isLate
              ? AttendanceStatus.late
              : AttendanceStatus.present;
    }
    final rawRoll = json['roll_number'];
    final rawTt = json['timetable_id'];
    final rawTtd = json['timetable_daily_id'];
    final rawPeriod = json['period_number'];

    return AttendanceRecord(
      studentId: _readInt(json['student_id']),
      studentName:
          (json['student_name'] as String?) ??
          (json['name'] as String?) ??
          'Student #${_readInt(json['student_id'])}',
      status: resolvedStatus,
      rollNumber: rawRoll == null ? null : _readInt(rawRoll),
      schoolDivId: _readInt(json['school_div_id']),
      date: (json['date'] as String?) ?? '',
      timetableId: rawTt == null ? null : _readInt(rawTt),
      timetableDailyId: rawTtd == null ? null : _readInt(rawTtd),
      periodNumber: rawPeriod == null ? null : _readInt(rawPeriod),
    );
  }
}

final class AttendanceSheet {
  const AttendanceSheet({
    this.attendanceId,
    required this.schoolId,
    this.schoolDivId,
    required this.date,
    required this.mode,
    required this.records,
    this.total = 0,
    this.presentCount = 0,
    this.absentCount = 0,
    this.lateCount = 0,
  });

  final int? attendanceId;
  final int schoolId;
  final int? schoolDivId;
  final String date;
  final AttendanceMode mode;
  final List<AttendanceRecord> records;
  final int total;
  final int presentCount;
  final int absentCount;
  final int lateCount;

  factory AttendanceSheet.fromJson(
    Map<String, dynamic> json, {
    AttendanceMode fallbackMode = AttendanceMode.daily,
  }) {
    final rawRecords = json['records'] as List<dynamic>? ?? const <dynamic>[];
    final parsed = <AttendanceRecord>[
      for (final item in rawRecords)
        AttendanceRecord.fromJson(item as Map<String, dynamic>),
    ];
    final present =
        parsed
            .where(
              (r) =>
                  r.status == AttendanceStatus.present ||
                  r.status == AttendanceStatus.late,
            )
            .length;
    final absent =
        parsed.where((r) => r.status == AttendanceStatus.absent).length;
    final late = parsed.where((r) => r.status == AttendanceStatus.late).length;
    final rawAttId = json['attendance_id'];
    final rawDivId = json['school_div_id'] ?? parsed.firstOrNull?.schoolDivId;

    return AttendanceSheet(
      attendanceId: rawAttId == null ? null : _readInt(rawAttId),
      schoolId: _readInt(json['school_id']),
      schoolDivId: rawDivId == null ? null : _readInt(rawDivId),
      date: (json['date'] as String?) ?? '',
      mode:
          json['mode'] is String
              ? AttendanceMode.fromWire(json['mode'] as String?)
              : fallbackMode,
      records: parsed,
      total: json['total'] != null ? _readInt(json['total']) : parsed.length,
      presentCount:
          json['present'] != null ? _readInt(json['present']) : present,
      absentCount: json['absent'] != null ? _readInt(json['absent']) : absent,
      lateCount: json['late'] != null ? _readInt(json['late']) : late,
    );
  }
}

enum NoticeTargetType {
  school('school', 'Whole School'),
  classLevel('class', 'Class'),
  division('division', 'Division'),
  students('students', 'Students'),
  guardians('guardians', 'Guardians'),
  teachers('teachers', 'Teachers');

  const NoticeTargetType(this.wireValue, this.label);

  final String wireValue;
  final String label;

  static NoticeTargetType fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final value in NoticeTargetType.values) {
      if (value.wireValue == normalized) return value;
    }
    return NoticeTargetType.school;
  }
}

final class NoticeItem {
  const NoticeItem({
    required this.notifyId,
    required this.schoolId,
    required this.title,
    required this.description,
    required this.targetType,
    this.targetId,
    this.createdByPrimeId,
    this.createdAt = '',
    this.expiresAt = '',
    this.isExpired = false,
  });

  final int notifyId;
  final int schoolId;
  final String title;
  final String description;
  final NoticeTargetType targetType;
  final int? targetId;
  final int? createdByPrimeId;
  final String createdAt;
  final String expiresAt;
  final bool isExpired;

  factory NoticeItem.fromJson(Map<String, dynamic> json) {
    final rawTargetId = json['target_id'];
    final rawCreator = json['created_by_prime_id'];
    return NoticeItem(
      notifyId: _readInt(json['notify_id'] ?? json['notice_id'] ?? json['id']),
      schoolId: _readInt(json['school_id']),
      title:
          (json['title'] as String?) ??
          (json['notify_title'] as String?) ??
          'Notice',
      description:
          (json['description'] as String?) ??
          (json['notify_description'] as String?) ??
          '',
      targetType: NoticeTargetType.fromWire(json['target_type'] as String?),
      targetId: rawTargetId == null ? null : _readInt(rawTargetId),
      createdByPrimeId: rawCreator == null ? null : _readInt(rawCreator),
      createdAt: (json['created_at'] as String?) ?? '',
      expiresAt:
          (json['expires_at'] as String?) ??
          (json['notify_expiry_date'] as String?) ??
          '',
      isExpired: _readBool(json['is_expired']),
    );
  }
}

final class SubstituteCandidate {
  const SubstituteCandidate({
    required this.teacherId,
    required this.teacherName,
    required this.subjectMatch,
    required this.periodsToday,
    required this.statusLabel,
  });

  final int teacherId;
  final String teacherName;
  final bool subjectMatch;
  final int periodsToday;
  final String statusLabel;

  factory SubstituteCandidate.fromJson(Map<String, dynamic> json) =>
      SubstituteCandidate(
        teacherId: _readInt(json['teacher_id']),
        teacherName: (json['teacher_name'] as String?) ?? '',
        subjectMatch: _readBool(json['subject_match']),
        periodsToday: _readInt(json['periods_today']),
        statusLabel: (json['status_label'] as String?) ?? 'Free period',
      );
}

final class NoticeReceiptPulse {
  const NoticeReceiptPulse({
    required this.notifyId,
    required this.seenCount,
    required this.totalRecipients,
    this.remindedCount = 0,
    this.isRead = false,
    this.isAcknowledged = false,
  });

  final int notifyId;
  final int seenCount;
  final int totalRecipients;
  final int remindedCount;
  final bool isRead;
  final bool isAcknowledged;
}

final class TimetablePeriod {
  const TimetablePeriod({
    required this.periodNumber,
    required this.subjectTitle,
    this.subjectAbb = '',
    this.teacherName = '',
    this.startTime = '',
    this.endTime = '',
    this.roomTitle = '',
    this.isBreak = false,
    this.source = 'daily',
    this.timetableDailyId,
    this.timetableTemplateId,
    this.subjectId,
    this.teacherId,
    this.classRoomLocationId,
  });

  final int periodNumber;
  final String subjectTitle;
  final String subjectAbb;
  final String teacherName;
  final String startTime;
  final String endTime;
  final String roomTitle;
  final bool isBreak;
  final String source;
  final int? timetableDailyId;
  final int? timetableTemplateId;
  final int? subjectId;
  final int? teacherId;
  final int? classRoomLocationId;

  String get timeRange {
    if (startTime.isEmpty && endTime.isEmpty) return '';
    if (startTime.isNotEmpty && endTime.isNotEmpty) {
      return '$startTime – $endTime';
    }
    return startTime.isNotEmpty ? startTime : endTime;
  }

  factory TimetablePeriod.fromJson(Map<String, dynamic> json) {
    final isBreak = _readBool(json['is_break']);
    final title =
        (json['subject_title'] as String?) ??
        (json['subject_name'] as String?) ??
        (json['subject'] as String?) ??
        (isBreak ? 'Break' : 'Subject');
    return TimetablePeriod(
      periodNumber: _readInt(
        json['period_number'] ?? json['lecture_number'] ?? json['slot'],
      ),
      subjectTitle: title,
      subjectAbb: (json['subject_abb'] as String?) ?? '',
      teacherName: (json['teacher_name'] as String?) ?? '',
      startTime: (json['start_time'] as String?) ?? '',
      endTime: (json['end_time'] as String?) ?? '',
      roomTitle:
          (json['room_title'] as String?) ??
          (json['room_name'] as String?) ??
          (json['classroom'] as String?) ??
          '',
      isBreak: isBreak,
      source: (json['source'] as String?) ?? 'daily',
      timetableDailyId:
          json['timetable_daily_id'] == null
              ? null
              : _readInt(json['timetable_daily_id']),
      timetableTemplateId:
          json['timetable_template_id'] == null
              ? null
              : _readInt(json['timetable_template_id']),
      subjectId:
          json['subject_id'] == null ? null : _readInt(json['subject_id']),
      teacherId:
          json['teacher_id'] == null ? null : _readInt(json['teacher_id']),
      classRoomLocationId:
          json['class_room_location_id'] == null
              ? null
              : _readInt(json['class_room_location_id']),
    );
  }
}

final class TimetableTemplateSlot {
  const TimetableTemplateSlot({
    required this.timetableTemplateId,
    required this.schoolDivId,
    required this.dayNumber,
    required this.periodNumber,
    required this.subjectTitle,
    this.subjectAbb = '',
    this.teacherName = '',
    this.startTime = '',
    this.endTime = '',
    this.roomTitle = '',
    this.isBreak = false,
    this.subjectId,
    this.teacherId,
    this.classRoomLocationId,
  });

  final int timetableTemplateId;
  final int schoolDivId;
  final int dayNumber;
  final int periodNumber;
  final String subjectTitle;
  final String subjectAbb;
  final String teacherName;
  final String startTime;
  final String endTime;
  final String roomTitle;
  final bool isBreak;
  final int? subjectId;
  final int? teacherId;
  final int? classRoomLocationId;

  static const List<String> weekdayLabels = <String>[
    'Monday',
    'Tuesday',
    'Wednesday',
    'Thursday',
    'Friday',
    'Saturday',
    'Sunday',
  ];

  String get dayLabel =>
      (dayNumber >= 1 && dayNumber <= 7)
          ? weekdayLabels[dayNumber - 1]
          : 'Day $dayNumber';

  String get timeRange {
    if (startTime.isEmpty && endTime.isEmpty) return '';
    if (startTime.isNotEmpty && endTime.isNotEmpty) {
      return '$startTime – $endTime';
    }
    return startTime.isNotEmpty ? startTime : endTime;
  }

  factory TimetableTemplateSlot.fromJson(Map<String, dynamic> json) {
    final isBreak = _readBool(json['is_break']);
    final title =
        (json['subject_title'] as String?) ??
        (json['subject_name'] as String?) ??
        (isBreak ? 'Break' : 'Subject');
    return TimetableTemplateSlot(
      timetableTemplateId: _readInt(
        json['timetable_template_id'] ?? json['template_id'] ?? json['id'],
      ),
      schoolDivId: _readInt(json['school_div_id']),
      dayNumber: _readInt(json['day_number'] ?? 1),
      periodNumber: _readInt(json['period_number'] ?? 1),
      subjectTitle: title,
      subjectAbb: (json['subject_abb'] as String?) ?? '',
      teacherName: (json['teacher_name'] as String?) ?? '',
      startTime: (json['start_time'] as String?) ?? '',
      endTime: (json['end_time'] as String?) ?? '',
      roomTitle: (json['room_title'] as String?) ?? '',
      isBreak: isBreak,
      subjectId:
          json['subject_id'] == null ? null : _readInt(json['subject_id']),
      teacherId:
          json['teacher_id'] == null ? null : _readInt(json['teacher_id']),
      classRoomLocationId:
          json['class_room_location_id'] == null
              ? null
              : _readInt(json['class_room_location_id']),
    );
  }
}

final class TimetableSchedule {
  const TimetableSchedule({
    required this.schoolId,
    required this.schoolDivId,
    required this.date,
    required this.periods,
  });

  final int schoolId;
  final int schoolDivId;
  final String date;
  final List<TimetablePeriod> periods;

  factory TimetableSchedule.fromJson(Map<String, dynamic> json) {
    final rawPeriods = json['periods'] as List<dynamic>? ?? const <dynamic>[];
    final periods = <TimetablePeriod>[
      for (final item in rawPeriods)
        TimetablePeriod.fromJson(item as Map<String, dynamic>),
    ]..sort((a, b) => a.periodNumber.compareTo(b.periodNumber));

    return TimetableSchedule(
      schoolId: _readInt(json['school_id']),
      schoolDivId: _readInt(json['school_div_id']),
      date: (json['date'] as String?) ?? '',
      periods: periods,
    );
  }
}

int _readInt(Object? raw) {
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim()) ?? 0;
  return 0;
}

bool _readBool(Object? raw) {
  if (raw is bool) return raw;
  if (raw is num) return raw != 0;
  if (raw is String) {
    final normalized = raw.trim().toLowerCase();
    return normalized == 'true' || normalized == '1';
  }
  return false;
}
