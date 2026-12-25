import '../auth/auth_api.dart';
import '../auth/session.dart';
import 'school_api.dart';
import 'school_models.dart';

/// Explicit dev-only stateful mock aligned with `01_demo_school.sql` and `aya-v1.yaml`.
final class MockSchoolApi implements SchoolApi {
  MockSchoolApi({required AuthApi authApi, this.latency = Duration.zero})
    : _authApi = authApi;

  final AuthApi _authApi;
  final Duration latency;

  final Map<String, Map<int, AttendanceStatus>> _attendanceOverrides = {};
  final Map<String, List<TimetablePeriod>> _dailyTimetableByKey = {};
  final List<TimetableTemplateSlot> _templates = <TimetableTemplateSlot>[
    const TimetableTemplateSlot(
      timetableTemplateId: 1,
      schoolDivId: 1,
      dayNumber: 1,
      periodNumber: 1,
      subjectId: 1,
      subjectTitle: 'Mathematics',
      subjectAbb: 'MTH',
      teacherId: 3001,
      teacherName: 'Kabir Sharma',
      startTime: '08:30',
      endTime: '09:15',
      classRoomLocationId: 1,
      roomTitle: 'Room 101',
    ),
    const TimetableTemplateSlot(
      timetableTemplateId: 2,
      schoolDivId: 2,
      dayNumber: 1,
      periodNumber: 1,
      subjectId: 2,
      subjectTitle: 'Science',
      subjectAbb: 'SCI',
      teacherId: 3002,
      teacherName: 'Ananya Rao',
      startTime: '09:00',
      endTime: '09:45',
      classRoomLocationId: 2,
      roomTitle: 'Lab 1',
    ),
  ];

  final List<NoticeItem> _notices = <NoticeItem>[
    const NoticeItem(
      notifyId: 1,
      schoolId: 1,
      title: 'Welcome to Aya Demo Academy',
      description:
          'Term 1 timetable and attendance tracking are active for Grade 5.',
      targetType: NoticeTargetType.school,
      targetId: 1,
      createdByPrimeId: 105,
      createdAt: '2026-01-01T00:00:00Z',
      expiresAt: '2027-01-20T00:00:00Z',
    ),
    const NoticeItem(
      notifyId: 2,
      schoolId: 2,
      title: 'Riverbend Science Fair Prep',
      description: 'Grade 6 lab groups meet Thursday afternoon.',
      targetType: NoticeTargetType.school,
      targetId: 2,
      createdByPrimeId: 107,
      createdAt: '2026-01-01T00:00:00Z',
      expiresAt: '2027-01-20T00:00:00Z',
    ),
    const NoticeItem(
      notifyId: 3,
      schoolId: 1,
      title: 'Archive: Term 1 Orientation',
      description: 'Completed orientation schedule for Term 1.',
      targetType: NoticeTargetType.school,
      targetId: 1,
      createdByPrimeId: 105,
      createdAt: '2026-10-01T08:00:00Z',
      expiresAt: '2026-10-15T23:59:59Z',
      isExpired: true,
    ),
  ];
  int _nextNoticeId = 4;
  int _nextTimetableId = 50;

  Session _requireSession() {
    final session = _authApi.currentSession;
    if (session == null) {
      throw StateError('No active session in MockSchoolApi.');
    }
    return session;
  }

  @override
  Future<List<SchoolClassOption>> getClasses(int schoolId) async {
    await _wait();
    if (schoolId == 2) {
      return const <SchoolClassOption>[
        SchoolClassOption(
          schoolClassId: 2,
          schoolId: 2,
          className: 'Grade 6',
          classAbb: 'G6',
          divisions: <SchoolDivisionOption>[
            SchoolDivisionOption(
              schoolDivId: 2,
              divName: '6-B',
              divAbb: '6B',
              className: 'Grade 6',
            ),
          ],
        ),
      ];
    }
    return const <SchoolClassOption>[
      SchoolClassOption(
        schoolClassId: 1,
        schoolId: 1,
        className: 'Grade 5',
        classAbb: 'G5',
        divisions: <SchoolDivisionOption>[
          SchoolDivisionOption(
            schoolDivId: 1,
            divName: '5-A',
            divAbb: '5A',
            className: 'Grade 5',
          ),
        ],
      ),
    ];
  }

  @override
  Future<AttendanceSheet> getAttendance({
    required AttendanceMode mode,
    required String date,
    int? schoolDivId,
    int? studentId,
  }) async {
    await _wait();
    final session = _requireSession();
    final schoolId = session.activeContext.schoolId ?? 1;
    final resolvedDivId = schoolDivId ?? (schoolId == 2 ? 2 : 1);
    final storageMode =
        mode == AttendanceMode.period
            ? AttendanceMode.period
            : AttendanceMode.daily;
    final key = '${schoolId}_${resolvedDivId}_${storageMode.wireValue}_$date';
    final saved = _attendanceOverrides[key];

    var roster = _defaultRoster(resolvedDivId, date);

    if (saved != null) {
      roster = <AttendanceRecord>[
        for (final r in roster)
          saved.containsKey(r.studentId)
              ? r.copyWith(status: saved[r.studentId])
              : r,
      ];
    }

    if (!session.activeContext.role.canWriteAcademic &&
        session.activeContext.role != AyaRole.trustee &&
        session.activeContext.role != AyaRole.staff) {
      final targetStudentId = studentId ?? session.activeContext.studentId;
      roster = roster.where((r) => r.studentId == targetStudentId).toList();
    }

    if (mode == AttendanceMode.absentees) {
      roster =
          roster.where((r) => r.status != AttendanceStatus.present).toList();
    }

    final presentCount =
        roster
            .where(
              (r) =>
                  r.status == AttendanceStatus.present ||
                  r.status == AttendanceStatus.late,
            )
            .length;
    final absentCount =
        roster.where((r) => r.status == AttendanceStatus.absent).length;
    final lateCount =
        roster.where((r) => r.status == AttendanceStatus.late).length;

    return AttendanceSheet(
      attendanceId: 1,
      schoolId: schoolId,
      schoolDivId: resolvedDivId,
      date: date,
      mode: mode,
      records: roster,
      total: roster.length,
      presentCount: presentCount,
      absentCount: absentCount,
      lateCount: lateCount,
    );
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
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.canWriteAcademic) {
      throw StateError('Only teachers or school admins can submit attendance.');
    }
    final schoolId = session.activeContext.schoolId ?? 1;
    final storageMode =
        mode == AttendanceMode.period
            ? AttendanceMode.period
            : AttendanceMode.daily;
    final key = '${schoolId}_${schoolDivId}_${storageMode.wireValue}_$date';
    final map = _attendanceOverrides.putIfAbsent(
      key,
      () => <int, AttendanceStatus>{},
    );

    if (quickFill != null && quickFill.trim().isNotEmpty) {
      final norm = quickFill.trim().toLowerCase();
      final baseStatus =
          (norm == 'all_absent' ||
                  norm == 'mark_all_absent' ||
                  norm == 'absent')
              ? AttendanceStatus.absent
              : AttendanceStatus.present;
      final flipped =
          baseStatus == AttendanceStatus.absent
              ? AttendanceStatus.present
              : AttendanceStatus.absent;
      final exceptions = (exceptionStudentIds ?? const <int>[]).toSet();
      for (final st in _defaultRoster(schoolDivId, date)) {
        map[st.studentId] =
            exceptions.contains(st.studentId) ? flipped : baseStatus;
      }
    }

    for (final entry in entries) {
      map[entry.studentId] = entry.status;
    }
    return getAttendance(
      mode: storageMode,
      date: date,
      schoolDivId: schoolDivId,
    );
  }

  @override
  Future<List<NoticeItem>> getNotices({bool includeExpired = false}) async {
    await _wait();
    final session = _requireSession();
    final schoolId = session.activeContext.schoolId ?? 1;
    return _notices
        .where(
          (n) => n.schoolId == schoolId && (includeExpired || !n.isExpired),
        )
        .toList();
  }

  @override
  Future<NoticeItem> getNoticeDetail(int noticeId) async {
    await _wait();
    final session = _requireSession();
    final schoolId = session.activeContext.schoolId ?? 1;
    return _notices.firstWhere(
      (n) => n.notifyId == noticeId && n.schoolId == schoolId,
    );
  }

  @override
  Future<NoticeItem> createNotice({
    required NoticeTargetType targetType,
    int? targetId,
    required String title,
    required String description,
    required String expiresAt,
  }) async {
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.canWriteAcademic) {
      throw StateError('Only teachers or school admins can create notices.');
    }
    final item = NoticeItem(
      notifyId: _nextNoticeId++,
      schoolId: session.activeContext.schoolId ?? 1,
      title: title.trim(),
      description: description.trim(),
      targetType: targetType,
      targetId: targetId,
      createdByPrimeId: session.activeContext.primeId,
      createdAt: DateTime.now().toUtc().toIso8601String(),
      expiresAt: expiresAt,
    );
    _notices.insert(0, item);
    return item;
  }

  @override
  Future<TimetableSchedule> getTimetable({
    String? date,
    int? schoolDivId,
    int? studentId,
  }) async {
    await _wait();
    final session = _requireSession();
    final schoolId = session.activeContext.schoolId ?? 1;
    final resolvedDivId = schoolDivId ?? (schoolId == 2 ? 2 : 1);
    final resolvedDate = date ?? '2026-12-20';
    final key = '${schoolId}_${resolvedDivId}_$resolvedDate';
    final existing = _dailyTimetableByKey[key];
    if (existing != null) {
      return TimetableSchedule(
        schoolId: schoolId,
        schoolDivId: resolvedDivId,
        date: resolvedDate,
        periods: List<TimetablePeriod>.of(existing)
          ..sort((a, b) => a.periodNumber.compareTo(b.periodNumber)),
      );
    }

    final seeded = _defaultDailyPeriods(schoolId, resolvedDivId);
    _dailyTimetableByKey[key] = List<TimetablePeriod>.of(seeded);
    return TimetableSchedule(
      schoolId: schoolId,
      schoolDivId: resolvedDivId,
      date: resolvedDate,
      periods: seeded,
    );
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
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.canWriteAcademic) {
      throw StateError('Only teachers or admins can modify timetable.');
    }
    final schoolId = session.activeContext.schoolId ?? 1;
    final key = '${schoolId}_${schoolDivId}_$date';
    final list = _dailyTimetableByKey.putIfAbsent(
      key,
      () =>
          List<TimetablePeriod>.of(_defaultDailyPeriods(schoolId, schoolDivId)),
    );
    final created = TimetablePeriod(
      timetableDailyId: _nextTimetableId++,
      periodNumber: periodNumber,
      subjectId: isBreak ? null : (subjectId ?? 1),
      subjectTitle:
          isBreak
              ? 'Break'
              : ((subjectTitle != null && subjectTitle.trim().isNotEmpty)
                  ? subjectTitle.trim()
                  : _subjectTitleFor(subjectId ?? 1)),
      teacherId: isBreak ? null : (teacherId ?? 3001),
      teacherName:
          isBreak
              ? ''
              : ((teacherName != null && teacherName.trim().isNotEmpty)
                  ? teacherName.trim()
                  : _teacherNameFor(teacherId ?? 3001)),
      startTime: startTime.trim(),
      endTime: endTime.trim(),
      classRoomLocationId: classRoomLocationId ?? 1,
      roomTitle:
          (roomTitle != null && roomTitle.trim().isNotEmpty)
              ? roomTitle.trim()
              : _roomTitleFor(classRoomLocationId ?? 1),
      isBreak: isBreak,
      source: 'daily',
    );
    list.add(created);
    return created;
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
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.canWriteAcademic) {
      throw StateError('Only teachers or admins can modify timetable.');
    }
    for (final list in _dailyTimetableByKey.values) {
      final idx = list.indexWhere(
        (p) => p.timetableDailyId == timetableDailyId,
      );
      if (idx != -1) {
        final old = list[idx];
        final nextBreak = isBreak ?? old.isBreak;
        final updated = TimetablePeriod(
          timetableDailyId: old.timetableDailyId,
          timetableTemplateId: old.timetableTemplateId,
          periodNumber: periodNumber ?? old.periodNumber,
          subjectId: nextBreak ? null : (subjectId ?? old.subjectId),
          subjectTitle:
              nextBreak
                  ? 'Break'
                  : (subjectTitle?.trim().isNotEmpty == true
                      ? subjectTitle!.trim()
                      : (subjectId != null
                          ? _subjectTitleFor(subjectId)
                          : old.subjectTitle)),
          subjectAbb: old.subjectAbb,
          teacherId: nextBreak ? null : (teacherId ?? old.teacherId),
          teacherName:
              nextBreak
                  ? ''
                  : (teacherName?.trim().isNotEmpty == true
                      ? teacherName!.trim()
                      : (teacherId != null
                          ? _teacherNameFor(teacherId)
                          : old.teacherName)),
          startTime: startTime ?? old.startTime,
          endTime: endTime ?? old.endTime,
          classRoomLocationId: classRoomLocationId ?? old.classRoomLocationId,
          roomTitle:
              roomTitle?.trim().isNotEmpty == true
                  ? roomTitle!.trim()
                  : (classRoomLocationId != null
                      ? _roomTitleFor(classRoomLocationId)
                      : old.roomTitle),
          isBreak: nextBreak,
          source: 'daily',
        );
        list[idx] = updated;
        return updated;
      }
    }
    throw StateError('Daily timetable period #$timetableDailyId not found.');
  }

  @override
  Future<void> deleteDailyTimetablePeriod(int timetableDailyId) async {
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.canWriteAcademic) {
      throw StateError('Only teachers or admins can modify timetable.');
    }
    for (final list in _dailyTimetableByKey.values) {
      list.removeWhere((p) => p.timetableDailyId == timetableDailyId);
    }
  }

  @override
  Future<List<TimetableTemplateSlot>> listTimetableTemplates({
    int? schoolDivId,
    int? dayNumber,
  }) async {
    await _wait();
    _requireSession();
    return _templates
        .where(
          (t) =>
              (schoolDivId == null || t.schoolDivId == schoolDivId) &&
              (dayNumber == null || t.dayNumber == dayNumber),
        )
        .toList()
      ..sort((a, b) {
        final d = a.dayNumber.compareTo(b.dayNumber);
        return d != 0 ? d : a.periodNumber.compareTo(b.periodNumber);
      });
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
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.canWriteAcademic) {
      throw StateError('Only teachers or admins can modify templates.');
    }
    final slot = TimetableTemplateSlot(
      timetableTemplateId: _nextTimetableId++,
      schoolDivId: schoolDivId,
      dayNumber: dayNumber,
      periodNumber: periodNumber,
      subjectId: isBreak ? null : (subjectId ?? 1),
      subjectTitle:
          isBreak
              ? 'Break'
              : ((subjectTitle != null && subjectTitle.trim().isNotEmpty)
                  ? subjectTitle.trim()
                  : _subjectTitleFor(subjectId ?? 1)),
      teacherId: isBreak ? null : (teacherId ?? 3001),
      teacherName:
          isBreak
              ? ''
              : ((teacherName != null && teacherName.trim().isNotEmpty)
                  ? teacherName.trim()
                  : _teacherNameFor(teacherId ?? 3001)),
      startTime: startTime.trim(),
      endTime: endTime.trim(),
      classRoomLocationId: classRoomLocationId ?? 1,
      roomTitle:
          (roomTitle != null && roomTitle.trim().isNotEmpty)
              ? roomTitle.trim()
              : _roomTitleFor(classRoomLocationId ?? 1),
      isBreak: isBreak,
    );
    _templates.add(slot);
    return slot;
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
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.canWriteAcademic) {
      throw StateError('Only teachers or admins can modify templates.');
    }
    final idx = _templates.indexWhere(
      (t) => t.timetableTemplateId == templateId,
    );
    if (idx == -1) {
      throw StateError('Timetable template #$templateId not found.');
    }
    final old = _templates[idx];
    final nextBreak = isBreak ?? old.isBreak;
    final updated = TimetableTemplateSlot(
      timetableTemplateId: old.timetableTemplateId,
      schoolDivId: old.schoolDivId,
      dayNumber: dayNumber ?? old.dayNumber,
      periodNumber: periodNumber ?? old.periodNumber,
      subjectId: nextBreak ? null : (subjectId ?? old.subjectId),
      subjectTitle:
          nextBreak
              ? 'Break'
              : (subjectTitle?.trim().isNotEmpty == true
                  ? subjectTitle!.trim()
                  : (subjectId != null
                      ? _subjectTitleFor(subjectId)
                      : old.subjectTitle)),
      subjectAbb: old.subjectAbb,
      teacherId: nextBreak ? null : (teacherId ?? old.teacherId),
      teacherName:
          nextBreak
              ? ''
              : (teacherName?.trim().isNotEmpty == true
                  ? teacherName!.trim()
                  : (teacherId != null
                      ? _teacherNameFor(teacherId)
                      : old.teacherName)),
      startTime: startTime ?? old.startTime,
      endTime: endTime ?? old.endTime,
      classRoomLocationId: classRoomLocationId ?? old.classRoomLocationId,
      roomTitle:
          roomTitle?.trim().isNotEmpty == true
              ? roomTitle!.trim()
              : (classRoomLocationId != null
                  ? _roomTitleFor(classRoomLocationId)
                  : old.roomTitle),
      isBreak: nextBreak,
    );
    _templates[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteTimetableTemplate(int templateId) async {
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.canWriteAcademic) {
      throw StateError('Only teachers or admins can modify templates.');
    }
    _templates.removeWhere((t) => t.timetableTemplateId == templateId);
  }

  List<AttendanceRecord> _defaultRoster(int schoolDivId, String date) {
    if (schoolDivId == 2) {
      return <AttendanceRecord>[
        AttendanceRecord(
          studentId: 2001,
          studentName: 'Vikram Rao',
          status: AttendanceStatus.present,
          rollNumber: 1,
          schoolDivId: 2,
          date: date,
        ),
      ];
    }
    return <AttendanceRecord>[
      AttendanceRecord(
        studentId: 1001,
        studentName: 'Asha Patel',
        status: AttendanceStatus.present,
        rollNumber: 1,
        schoolDivId: 1,
        date: date,
      ),
      AttendanceRecord(
        studentId: 1002,
        studentName: 'Rohan Patel',
        status: AttendanceStatus.present,
        rollNumber: 2,
        schoolDivId: 1,
        date: date,
      ),
    ];
  }

  List<TimetablePeriod> _defaultDailyPeriods(int schoolId, int schoolDivId) {
    if (schoolId == 2 || schoolDivId == 2) {
      return const <TimetablePeriod>[
        TimetablePeriod(
          timetableDailyId: 2,
          timetableTemplateId: 2,
          periodNumber: 1,
          subjectId: 2,
          subjectTitle: 'Science',
          subjectAbb: 'SCI',
          teacherId: 3002,
          teacherName: 'Ananya Rao',
          startTime: '09:00',
          endTime: '09:45',
          roomTitle: 'Lab 1',
          source: 'daily',
        ),
      ];
    }
    return const <TimetablePeriod>[
      TimetablePeriod(
        timetableDailyId: 1,
        timetableTemplateId: 1,
        periodNumber: 1,
        subjectId: 1,
        subjectTitle: 'Mathematics',
        subjectAbb: 'MTH',
        teacherId: 3001,
        teacherName: 'Kabir Sharma',
        startTime: '08:30',
        endTime: '09:15',
        roomTitle: 'Room 101',
        source: 'daily',
      ),
    ];
  }

  static String _subjectTitleFor(int id) => switch (id) {
    2 => 'Science',
    3 => 'English Literature',
    _ => 'Mathematics',
  };

  static String _teacherNameFor(int id) => switch (id) {
    3002 => 'Ananya Rao',
    3003 => 'Riya Deshmukh',
    _ => 'Kabir Sharma',
  };

  static String _roomTitleFor(int id) => switch (id) {
    2 => 'Lab 201',
    _ => 'Room 101',
  };

  final Set<int> _readNotices = <int>{};
  final Set<int> _ackNotices = <int>{};

  @override
  Future<List<SubstituteCandidate>> findSubstitutes({
    required String date,
    required int periodNumber,
    int? subjectId,
  }) async {
    await _wait();
    return const <SubstituteCandidate>[
      SubstituteCandidate(
        teacherId: 3002,
        teacherName: 'Ananya Rao',
        subjectMatch: true,
        periodsToday: 2,
        statusLabel: 'Subject match • Free',
      ),
      SubstituteCandidate(
        teacherId: 3003,
        teacherName: 'Riya Deshmukh',
        subjectMatch: false,
        periodsToday: 3,
        statusLabel: 'Free period',
      ),
      SubstituteCandidate(
        teacherId: 3004,
        teacherName: 'Vikram Joshi',
        subjectMatch: false,
        periodsToday: 4,
        statusLabel: 'Free period',
      ),
    ];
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
    await _wait();
    final key = '${date}_$schoolDivId';
    final subName = _teacherNameFor(substituteTeacherId);
    final updated = TimetablePeriod(
      timetableDailyId: 9000 + periodNumber,
      periodNumber: periodNumber,
      subjectId: subjectId ?? 1,
      subjectTitle: _subjectTitleFor(subjectId ?? 1),
      teacherId: substituteTeacherId,
      teacherName: subName,
      startTime: startTime ?? '09:15',
      endTime: endTime ?? '10:00',
      roomTitle: 'Room 101',
      source: 'daily',
    );
    final session = _requireSession();
    final schoolId = session.activeContext.schoolId ?? 1;
    final list = _dailyTimetableByKey.putIfAbsent(
      key,
      () => _defaultDailyPeriods(schoolId, schoolDivId),
    );
    final idx = list.indexWhere((p) => p.periodNumber == periodNumber);
    if (idx >= 0) {
      list[idx] = updated;
    } else {
      list.add(updated);
    }
    return updated;
  }

  @override
  Future<NoticeReceiptPulse> markNoticeRead(int noticeId) async {
    await _wait();
    _readNotices.add(noticeId);
    return NoticeReceiptPulse(
      notifyId: noticeId,
      seenCount: 18 + _readNotices.length,
      totalRecipients: 24,
      isRead: true,
      isAcknowledged: _ackNotices.contains(noticeId),
    );
  }

  @override
  Future<NoticeReceiptPulse> acknowledgeNotice(int noticeId) async {
    await _wait();
    _readNotices.add(noticeId);
    _ackNotices.add(noticeId);
    return NoticeReceiptPulse(
      notifyId: noticeId,
      seenCount: 18 + _readNotices.length,
      totalRecipients: 24,
      isRead: true,
      isAcknowledged: true,
    );
  }

  @override
  Future<NoticeReceiptPulse> remindUnseenNotice(int noticeId) async {
    await _wait();
    final seen = 18 + _readNotices.length;
    return NoticeReceiptPulse(
      notifyId: noticeId,
      seenCount: seen,
      totalRecipients: 24,
      remindedCount: (24 - seen).clamp(0, 24),
    );
  }

  Future<void> _wait() async {
    if (latency > Duration.zero) {
      await Future<void>.delayed(latency);
    }
  }
}
