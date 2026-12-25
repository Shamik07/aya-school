int _readInt(Object? raw) {
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim()) ?? 0;
  return 0;
}

int? _readNullableInt(Object? raw) {
  if (raw == null) return null;
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim());
  return null;
}

double _readDouble(Object? raw) {
  if (raw is double) return raw;
  if (raw is num) return raw.toDouble();
  if (raw is String) return double.tryParse(raw.trim()) ?? 0.0;
  return 0.0;
}

bool _readBool(Object? raw) {
  if (raw is bool) return raw;
  if (raw is num) return raw != 0;
  if (raw is String) {
    final v = raw.trim().toLowerCase();
    return v == 'true' || v == '1';
  }
  return false;
}

// ---------------------------------------------------------------------------
// Dashboard
// ---------------------------------------------------------------------------

final class DashboardKpis {
  const DashboardKpis({
    required this.studentsTotal,
    required this.attendanceTodayPresent,
    required this.attendanceTodayTotal,
    required this.activeNotices,
    required this.timetablePeriodsToday,
    required this.pendingAssignments,
    required this.pendingFeesCount,
    required this.pendingFeesAmount,
    required this.pendingRequests,
    required this.upcomingHolidays,
  });

  final int studentsTotal;
  final int attendanceTodayPresent;
  final int attendanceTodayTotal;
  final int activeNotices;
  final int timetablePeriodsToday;
  final int pendingAssignments;
  final int pendingFeesCount;
  final double pendingFeesAmount;
  final int pendingRequests;
  final int upcomingHolidays;

  factory DashboardKpis.fromJson(Map<String, dynamic> json) => DashboardKpis(
    studentsTotal: _readInt(json['students_total']),
    attendanceTodayPresent: _readInt(json['attendance_today_present']),
    attendanceTodayTotal: _readInt(json['attendance_today_total']),
    activeNotices: _readInt(json['active_notices']),
    timetablePeriodsToday: _readInt(json['timetable_periods_today']),
    pendingAssignments: _readInt(json['pending_assignments']),
    pendingFeesCount: _readInt(json['pending_fees_count']),
    pendingFeesAmount: _readDouble(json['pending_fees_amount']),
    pendingRequests: _readInt(json['pending_requests']),
    upcomingHolidays: _readInt(json['upcoming_holidays']),
  );
}

final class DashboardNoticeSummary {
  const DashboardNoticeSummary({
    required this.notifyId,
    required this.title,
    required this.targetType,
    this.createdAt = '',
  });

  final int notifyId;
  final String title;
  final String targetType;
  final String createdAt;

  factory DashboardNoticeSummary.fromJson(Map<String, dynamic> json) =>
      DashboardNoticeSummary(
        notifyId: _readInt(json['notify_id']),
        title: (json['title'] as String?) ?? '',
        targetType: (json['target_type'] as String?) ?? 'school',
        createdAt: (json['created_at'] as String?) ?? '',
      );
}

final class DashboardAssignmentSummary {
  const DashboardAssignmentSummary({
    required this.assignmentId,
    required this.title,
    required this.schoolDivId,
    this.expiryDate = '',
  });

  final int assignmentId;
  final String title;
  final int schoolDivId;
  final String expiryDate;

  factory DashboardAssignmentSummary.fromJson(Map<String, dynamic> json) =>
      DashboardAssignmentSummary(
        assignmentId: _readInt(json['assignment_id']),
        title: (json['title'] as String?) ?? '',
        schoolDivId: _readInt(json['school_div_id']),
        expiryDate: (json['expiry_date'] as String?) ?? '',
      );
}

final class DashboardOverview {
  const DashboardOverview({
    required this.schoolId,
    required this.schoolName,
    required this.schoolAbb,
    required this.role,
    this.activeStudentId,
    required this.date,
    required this.kpis,
    required this.recentNotices,
    required this.recentAssignments,
    this.executivePulse,
    this.quickStudy,
    this.todayPeriods = const <Map<String, dynamic>>[],
  });

  final int schoolId;
  final String schoolName;
  final String schoolAbb;
  final String role;
  final int? activeStudentId;
  final String date;
  final DashboardKpis kpis;
  final List<DashboardNoticeSummary> recentNotices;
  final List<DashboardAssignmentSummary> recentAssignments;
  final Map<String, dynamic>? executivePulse;
  final Map<String, dynamic>? quickStudy;
  final List<Map<String, dynamic>> todayPeriods;

  factory DashboardOverview.fromJson(Map<String, dynamic> json) {
    final notices = json['recent_notices'] as List<dynamic>? ?? const [];
    final assignments =
        json['recent_assignments'] as List<dynamic>? ?? const [];
    final rawPulse = json['executive_pulse'];
    final rawQuickStudy = json['quick_study'];
    final rawPeriods = json['today_periods'] as List<dynamic>? ?? const [];
    return DashboardOverview(
      schoolId: _readInt(json['school_id']),
      schoolName: (json['school_name'] as String?) ?? 'School',
      schoolAbb: (json['school_abb'] as String?) ?? '',
      role: (json['role'] as String?) ?? '',
      activeStudentId: _readNullableInt(json['active_student_id']),
      date: (json['date'] as String?) ?? '',
      kpis: DashboardKpis.fromJson(
        json['kpis'] as Map<String, dynamic>? ?? const {},
      ),
      recentNotices: [
        for (final item in notices)
          if (item is Map<String, dynamic>)
            DashboardNoticeSummary.fromJson(item),
      ],
      recentAssignments: [
        for (final item in assignments)
          if (item is Map<String, dynamic>)
            DashboardAssignmentSummary.fromJson(item),
      ],
      executivePulse: rawPulse is Map<String, dynamic> ? rawPulse : null,
      quickStudy: rawQuickStudy is Map<String, dynamic> ? rawQuickStudy : null,
      todayPeriods: [
        for (final item in rawPeriods)
          if (item is Map<String, dynamic>) item,
      ],
    );
  }
}

// ---------------------------------------------------------------------------
// Attendance Extended, School Structure, Directory & Guest Schools
// ---------------------------------------------------------------------------

final class AttendanceDefaulter {
  const AttendanceDefaulter({
    required this.defaultersListStudentId,
    required this.defaultersListId,
    required this.studentId,
    required this.studentName,
    this.rollNumber,
    required this.schoolClassId,
    required this.className,
    required this.isSubject,
    this.subjectId,
    this.subjectTitle,
    required this.totalLectures,
    required this.lecturesAttended,
    required this.attendancePercentage,
    required this.isFinal,
  });

  final int defaultersListStudentId;
  final int defaultersListId;
  final int studentId;
  final String studentName;
  final int? rollNumber;
  final int schoolClassId;
  final String className;
  final bool isSubject;
  final int? subjectId;
  final String? subjectTitle;
  final int totalLectures;
  final int lecturesAttended;
  final double attendancePercentage;
  final bool isFinal;

  factory AttendanceDefaulter.fromJson(Map<String, dynamic> json) =>
      AttendanceDefaulter(
        defaultersListStudentId: _readInt(json['defaulters_list_student_id']),
        defaultersListId: _readInt(json['defaulters_list_id']),
        studentId: _readInt(json['student_id']),
        studentName: (json['student_name'] as String?) ?? 'Student',
        rollNumber: _readNullableInt(json['roll_number']),
        schoolClassId: _readInt(json['school_class_id']),
        className: (json['class_name'] as String?) ?? '',
        isSubject: _readBool(json['is_subject']),
        subjectId: _readNullableInt(json['subject_id']),
        subjectTitle: json['subject_title'] as String?,
        totalLectures: _readInt(json['total_lectures']),
        lecturesAttended: _readInt(json['lectures_attended']),
        attendancePercentage: _readDouble(json['attendance_percentage']),
        isFinal: _readBool(json['is_final']),
      );
}

final class EmployeeAttendanceRecord {
  const EmployeeAttendanceRecord({
    required this.employeeAttendanceDailyId,
    required this.schoolId,
    required this.title,
    required this.date,
    required this.total,
    required this.present,
    required this.absent,
    required this.attendanceTaken,
  });

  final int employeeAttendanceDailyId;
  final int schoolId;
  final String title;
  final String date;
  final int total;
  final int present;
  final int absent;
  final bool attendanceTaken;

  factory EmployeeAttendanceRecord.fromJson(Map<String, dynamic> json) =>
      EmployeeAttendanceRecord(
        employeeAttendanceDailyId: _readInt(
          json['employee_attendance_daily_id'],
        ),
        schoolId: _readInt(json['school_id']),
        title: (json['title'] as String?) ?? '',
        date: (json['date'] as String?) ?? '',
        total: _readInt(json['total']),
        present: _readInt(json['present']),
        absent: _readInt(json['absent']),
        attendanceTaken: _readBool(json['attendance_taken']),
      );
}

final class EmployeeHourlyAttendanceRecord {
  const EmployeeHourlyAttendanceRecord({
    required this.employeeAttendanceHourlyId,
    required this.employeeAttendanceDailyId,
    required this.schoolId,
    required this.title,
    required this.date,
    this.timeStart,
    this.timeEnd,
    required this.total,
    required this.present,
    required this.absent,
    required this.attendanceTaken,
  });

  final int employeeAttendanceHourlyId;
  final int employeeAttendanceDailyId;
  final int schoolId;
  final String title;
  final String date;
  final String? timeStart;
  final String? timeEnd;
  final int total;
  final int present;
  final int absent;
  final bool attendanceTaken;

  factory EmployeeHourlyAttendanceRecord.fromJson(
    Map<String, dynamic> json,
  ) => EmployeeHourlyAttendanceRecord(
    employeeAttendanceHourlyId: _readInt(json['employee_attendance_hourly_id']),
    employeeAttendanceDailyId: _readInt(json['employee_attendance_daily_id']),
    schoolId: _readInt(json['school_id']),
    title: (json['title'] as String?) ?? '',
    date: (json['date'] as String?) ?? '',
    timeStart: json['time_start'] as String?,
    timeEnd: json['time_end'] as String?,
    total: _readInt(json['total']),
    present: _readInt(json['present']),
    absent: _readInt(json['absent']),
    attendanceTaken: _readBool(json['attendance_taken']),
  );
}

final class EmployeeSummary {
  const EmployeeSummary({
    required this.employeeId,
    required this.employeeRegId,
    required this.primeId,
    required this.role,
    required this.fullName,
    this.shiftStartTime,
    this.shiftEndTime,
    this.hasHourlyAttendance = false,
  });

  final int employeeId;
  final String employeeRegId;
  final int primeId;
  final String role;
  final String fullName;
  final String? shiftStartTime;
  final String? shiftEndTime;
  final bool hasHourlyAttendance;

  factory EmployeeSummary.fromJson(Map<String, dynamic> json) =>
      EmployeeSummary(
        employeeId: _readInt(json['employee_id']),
        employeeRegId: (json['employee_reg_id'] as String?) ?? '',
        primeId: _readInt(json['prime_id']),
        role: (json['role'] as String?) ?? 'staff',
        fullName: (json['full_name'] as String?) ?? '',
        shiftStartTime: json['shift_start_time'] as String?,
        shiftEndTime: json['shift_end_time'] as String?,
        hasHourlyAttendance: _readBool(json['has_hourly_attendance']),
      );
}

final class EmployeeAttendanceBundle {
  const EmployeeAttendanceBundle({
    required this.schoolId,
    this.mode = 'daily',
    required this.records,
    this.hourlyRecords = const [],
    required this.employees,
  });

  final int schoolId;
  final String mode;
  final List<EmployeeAttendanceRecord> records;
  final List<EmployeeHourlyAttendanceRecord> hourlyRecords;
  final List<EmployeeSummary> employees;

  factory EmployeeAttendanceBundle.fromJson(Map<String, dynamic> json) {
    final recRaw = json['records'] as List<dynamic>? ?? const [];
    final hourlyRaw = json['hourly_records'] as List<dynamic>? ?? const [];
    final empRaw = json['employees'] as List<dynamic>? ?? const [];
    return EmployeeAttendanceBundle(
      schoolId: _readInt(json['school_id']),
      mode: (json['mode'] as String?) ?? 'daily',
      records: [
        for (final r in recRaw)
          if (r is Map<String, dynamic>) EmployeeAttendanceRecord.fromJson(r),
      ],
      hourlyRecords: [
        for (final h in hourlyRaw)
          if (h is Map<String, dynamic>)
            EmployeeHourlyAttendanceRecord.fromJson(h),
      ],
      employees: [
        for (final e in empRaw)
          if (e is Map<String, dynamic>) EmployeeSummary.fromJson(e),
      ],
    );
  }
}

final class StructureSubjectTeacher {
  const StructureSubjectTeacher({
    required this.subjectId,
    required this.subjectTitle,
    required this.teacherId,
    required this.teacherName,
  });

  final int subjectId;
  final String subjectTitle;
  final int teacherId;
  final String teacherName;

  factory StructureSubjectTeacher.fromJson(Map<String, dynamic> json) =>
      StructureSubjectTeacher(
        subjectId: _readInt(json['subject_id']),
        subjectTitle: (json['subject_title'] as String?) ?? '',
        teacherId: _readInt(json['teacher_id']),
        teacherName: (json['teacher_name'] as String?) ?? '',
      );
}

final class StructureDivision {
  const StructureDivision({
    required this.schoolDivId,
    required this.divName,
    this.divAbb,
    this.classTeacherId,
    this.classTeacherName,
    this.subjectTeachers = const [],
  });

  final int schoolDivId;
  final String divName;
  final String? divAbb;
  final int? classTeacherId;
  final String? classTeacherName;
  final List<StructureSubjectTeacher> subjectTeachers;

  factory StructureDivision.fromJson(Map<String, dynamic> json) {
    final stRaw = json['subject_teachers'] as List<dynamic>? ?? const [];
    return StructureDivision(
      schoolDivId: _readInt(json['school_div_id']),
      divName: (json['div_name'] as String?) ?? '',
      divAbb: json['div_abb'] as String?,
      classTeacherId: _readNullableInt(json['class_teacher_id']),
      classTeacherName: json['class_teacher_name'] as String?,
      subjectTeachers: [
        for (final s in stRaw)
          if (s is Map<String, dynamic>) StructureSubjectTeacher.fromJson(s),
      ],
    );
  }
}

final class StructureClass {
  const StructureClass({
    required this.schoolClassId,
    required this.className,
    this.classAbb,
    this.divisions = const [],
  });

  final int schoolClassId;
  final String className;
  final String? classAbb;
  final List<StructureDivision> divisions;

  factory StructureClass.fromJson(Map<String, dynamic> json) {
    final dRaw = json['divisions'] as List<dynamic>? ?? const [];
    return StructureClass(
      schoolClassId: _readInt(json['school_class_id']),
      className: (json['class_name'] as String?) ?? '',
      classAbb: json['class_abb'] as String?,
      divisions: [
        for (final d in dRaw)
          if (d is Map<String, dynamic>) StructureDivision.fromJson(d),
      ],
    );
  }
}

final class ClassroomLocation {
  const ClassroomLocation({
    required this.classRoomLocationId,
    required this.title,
    this.description,
    required this.floor,
    this.abb,
    required this.isOccupied,
  });

  final int classRoomLocationId;
  final String title;
  final String? description;
  final String floor;
  final String? abb;
  final bool isOccupied;

  factory ClassroomLocation.fromJson(Map<String, dynamic> json) =>
      ClassroomLocation(
        classRoomLocationId: _readInt(json['class_room_location_id']),
        title: (json['title'] as String?) ?? '',
        description: json['description'] as String?,
        floor: (json['floor'] as String?) ?? '',
        abb: json['abb'] as String?,
        isOccupied: _readBool(json['is_occupied']),
      );
}

final class SchoolStructure {
  const SchoolStructure({
    required this.schoolId,
    required this.classes,
    required this.classrooms,
  });

  final int schoolId;
  final List<StructureClass> classes;
  final List<ClassroomLocation> classrooms;

  factory SchoolStructure.fromJson(Map<String, dynamic> json) {
    final cRaw = json['classes'] as List<dynamic>? ?? const [];
    final rRaw = json['classrooms'] as List<dynamic>? ?? const [];
    return SchoolStructure(
      schoolId: _readInt(json['school_id']),
      classes: [
        for (final c in cRaw)
          if (c is Map<String, dynamic>) StructureClass.fromJson(c),
      ],
      classrooms: [
        for (final r in rRaw)
          if (r is Map<String, dynamic>) ClassroomLocation.fromJson(r),
      ],
    );
  }
}

final class SchoolUserDirectoryItem {
  const SchoolUserDirectoryItem({
    required this.primeId,
    required this.accountId,
    required this.role,
    this.subRole,
    this.departmentScope,
    required this.fullName,
    this.abb,
    this.email,
    this.phone,
    this.userBlocked = false,
    this.schoolClassId,
    this.schoolDivId,
    this.rollNumber,
    this.studentId,
    this.jobTitle,
    this.apaarId,
    this.udisePen,
  });

  final int primeId;
  final int accountId;
  final String role;
  final String? subRole;
  final String? departmentScope;
  final String fullName;
  final String? abb;
  final String? email;
  final String? phone;
  final bool userBlocked;
  final int? schoolClassId;
  final int? schoolDivId;
  final int? rollNumber;
  final int? studentId;
  final String? jobTitle;
  final String? apaarId;
  final String? udisePen;

  bool get isStudentProfile => role == 'student' || role == 'junior_kids';

  bool get isStaffOrEducatorProfile =>
      role == 'teacher' ||
      role == 'staff' ||
      role == 'principal' ||
      role == 'school_admin';

  SchoolUserDirectoryItem copyWith({
    String? role,
    String? subRole,
    String? departmentScope,
    String? fullName,
    String? email,
    String? phone,
    bool? userBlocked,
    String? jobTitle,
    int? studentId,
    String? apaarId,
    String? udisePen,
  }) => SchoolUserDirectoryItem(
    primeId: primeId,
    accountId: accountId,
    role: role ?? this.role,
    subRole: subRole ?? this.subRole,
    departmentScope: departmentScope ?? this.departmentScope,
    fullName: fullName ?? this.fullName,
    abb: abb,
    email: email ?? this.email,
    phone: phone ?? this.phone,
    userBlocked: userBlocked ?? this.userBlocked,
    schoolClassId: schoolClassId,
    schoolDivId: schoolDivId,
    rollNumber: rollNumber,
    studentId: studentId ?? this.studentId,
    jobTitle: jobTitle ?? this.jobTitle,
    apaarId: apaarId ?? this.apaarId,
    udisePen: udisePen ?? this.udisePen,
  );

  factory SchoolUserDirectoryItem.fromJson(Map<String, dynamic> json) =>
      SchoolUserDirectoryItem(
        primeId: _readInt(json['prime_id']),
        accountId: _readInt(json['account_id'] ?? json['role_record_id']),
        role: (json['role'] as String?) ?? '',
        subRole: json['sub_role'] as String?,
        departmentScope: json['department_scope'] as String?,
        fullName:
            (json['full_name'] as String?) ?? (json['name'] as String?) ?? '',
        abb: json['abb'] as String?,
        email: json['email'] as String?,
        phone: json['phone'] as String?,
        userBlocked: _readBool(json['user_blocked']),
        schoolClassId: _readNullableInt(json['school_class_id']),
        schoolDivId: _readNullableInt(json['school_div_id']),
        rollNumber: _readNullableInt(json['roll_number']),
        studentId: _readNullableInt(json['student_id']),
        jobTitle: json['job_title'] as String?,
        apaarId: json['apaar_id'] as String?,
        udisePen: json['udise_pen'] as String?,
      );
}

final class GuestSchool {
  const GuestSchool({
    required this.guestSchoolId,
    this.schoolId,
    required this.title,
    required this.description,
    required this.abb,
    this.website,
    required this.isPrime,
  });

  final int guestSchoolId;
  final int? schoolId;
  final String title;
  final String description;
  final String abb;
  final String? website;
  final bool isPrime;

  factory GuestSchool.fromJson(Map<String, dynamic> json) => GuestSchool(
    guestSchoolId: _readInt(json['guest_school_id']),
    schoolId: _readNullableInt(json['school_id']),
    title: (json['title'] as String?) ?? '',
    description: (json['description'] as String?) ?? '',
    abb: (json['abb'] as String?) ?? '',
    website: json['website'] as String?,
    isPrime: _readBool(json['is_prime']),
  );
}

final class GuestSchoolResult {
  const GuestSchoolResult({
    required this.guestResultId,
    required this.title,
    this.dateConducted,
    this.overallAverage,
    this.overallFirst,
    this.overallSecond,
    this.overallThird,
  });

  final int guestResultId;
  final String title;
  final String? dateConducted;
  final int? overallAverage;
  final int? overallFirst;
  final int? overallSecond;
  final int? overallThird;

  factory GuestSchoolResult.fromJson(Map<String, dynamic> json) =>
      GuestSchoolResult(
        guestResultId: _readInt(json['guest_result_id']),
        title: (json['title'] as String?) ?? '',
        dateConducted: json['date_conducted'] as String?,
        overallAverage: _readNullableInt(json['overall_percentage_average']),
        overallFirst: _readNullableInt(json['overall_percentage_first']),
        overallSecond: _readNullableInt(json['overall_percentage_second']),
        overallThird: _readNullableInt(json['overall_percentage_third']),
      );
}

final class GuestSchoolResultsBundle {
  const GuestSchoolResultsBundle({
    required this.guestSchool,
    required this.results,
  });

  final GuestSchool guestSchool;
  final List<GuestSchoolResult> results;

  factory GuestSchoolResultsBundle.fromJson(Map<String, dynamic> json) {
    final rRaw = json['results'] as List<dynamic>? ?? const [];
    return GuestSchoolResultsBundle(
      guestSchool: GuestSchool.fromJson(
        json['guest_school'] as Map<String, dynamic>? ?? const {},
      ),
      results: [
        for (final r in rRaw)
          if (r is Map<String, dynamic>) GuestSchoolResult.fromJson(r),
      ],
    );
  }
}

// ---------------------------------------------------------------------------
// Fees, Cashflow & Salaries
// ---------------------------------------------------------------------------

final class FeeItem {
  const FeeItem({
    required this.feeId,
    required this.schoolId,
    required this.feeType,
    required this.title,
    required this.description,
    required this.hasLateFee,
    required this.lateFee,
    required this.totalPreTax,
    required this.taxRate,
    required this.taxAmount,
    required this.totalPostTax,
    required this.isLive,
    required this.isOverDue,
    required this.isCompulsory,
    this.dateExpiry,
  });

  final int feeId;
  final int schoolId;
  final String feeType;
  final String title;
  final String description;
  final bool hasLateFee;
  final double lateFee;
  final double totalPreTax;
  final double taxRate;
  final double taxAmount;
  final double totalPostTax;
  final bool isLive;
  final bool isOverDue;
  final bool isCompulsory;
  final String? dateExpiry;

  factory FeeItem.fromJson(Map<String, dynamic> json) => FeeItem(
    feeId: _readInt(json['fee_id']),
    schoolId: _readInt(json['school_id']),
    feeType: (json['fee_type'] as String?) ?? 'school',
    title: (json['title'] as String?) ?? '',
    description: (json['description'] as String?) ?? '',
    hasLateFee: _readBool(json['has_late_fee']),
    lateFee: _readDouble(json['late_fee']),
    totalPreTax: _readDouble(json['total_pre_tax']),
    taxRate: _readDouble(json['tax_rate']),
    taxAmount: _readDouble(json['tax_amount']),
    totalPostTax: _readDouble(json['total_post_tax']),
    isLive: _readBool(json['is_live']),
    isOverDue: _readBool(json['is_over_due']),
    isCompulsory: _readBool(json['is_compulsory']),
    dateExpiry: json['date_expiry'] as String?,
  );
}

final class StudentFeeRecord {
  const StudentFeeRecord({
    required this.feeStudentId,
    required this.feeId,
    required this.schoolId,
    required this.studentId,
    required this.studentName,
    this.rollNumber,
    required this.feeTitle,
    required this.totalDue,
    required this.amountPaid,
    required this.isPaid,
    this.collectedMethod,
    this.details,
    this.datePaid,
    this.dateExpiry,
  });

  final int feeStudentId;
  final int feeId;
  final int schoolId;
  final int studentId;
  final String studentName;
  final int? rollNumber;
  final String feeTitle;
  final double totalDue;
  final double amountPaid;
  final bool isPaid;
  final String? collectedMethod;
  final String? details;
  final String? datePaid;
  final String? dateExpiry;

  double get balanceDue =>
      (totalDue - amountPaid) > 0 ? (totalDue - amountPaid) : 0.0;

  factory StudentFeeRecord.fromJson(Map<String, dynamic> json) =>
      StudentFeeRecord(
        feeStudentId: _readInt(json['fee_student_id']),
        feeId: _readInt(json['fee_id']),
        schoolId: _readInt(json['school_id']),
        studentId: _readInt(json['student_id']),
        studentName: (json['student_name'] as String?) ?? '',
        rollNumber: _readNullableInt(json['roll_number']),
        feeTitle: (json['fee_title'] as String?) ?? '',
        totalDue: _readDouble(json['total_due']),
        amountPaid: _readDouble(json['amount_paid']),
        isPaid: _readBool(json['is_paid']),
        collectedMethod: json['collected_method'] as String?,
        details: json['details'] as String?,
        datePaid: json['date_paid'] as String?,
        dateExpiry: json['date_expiry'] as String?,
      );
}

final class CashflowSummary {
  const CashflowSummary({
    required this.totalIncome,
    required this.totalExpense,
    required this.net,
  });

  final double totalIncome;
  final double totalExpense;
  final double net;

  factory CashflowSummary.fromJson(Map<String, dynamic> json) =>
      CashflowSummary(
        totalIncome: _readDouble(json['total_income']),
        totalExpense: _readDouble(json['total_expense']),
        net: _readDouble(json['net']),
      );
}

final class CashflowMonth {
  const CashflowMonth({
    required this.cashFlowMonthlyId,
    required this.month,
    required this.income,
    required this.expense,
    required this.net,
  });

  final int cashFlowMonthlyId;
  final String month;
  final double income;
  final double expense;
  final double net;

  factory CashflowMonth.fromJson(Map<String, dynamic> json) => CashflowMonth(
    cashFlowMonthlyId: _readInt(json['cash_flow_monthly_id']),
    month: (json['month'] as String?) ?? '',
    income: _readDouble(json['income']),
    expense: _readDouble(json['expense']),
    net: _readDouble(json['net']),
  );
}

final class CashflowEntry {
  const CashflowEntry({
    required this.cashFlowId,
    required this.cashFlowMonthlyId,
    required this.month,
    required this.isIncome,
    required this.title,
    required this.type,
    required this.amount,
    this.createdAt,
  });

  final int cashFlowId;
  final int cashFlowMonthlyId;
  final String month;
  final bool isIncome;
  final String title;
  final String type;
  final double amount;
  final String? createdAt;

  factory CashflowEntry.fromJson(Map<String, dynamic> json) => CashflowEntry(
    cashFlowId: _readInt(json['cash_flow_id']),
    cashFlowMonthlyId: _readInt(json['cash_flow_monthly_id']),
    month: (json['month'] as String?) ?? '',
    isIncome: _readBool(json['is_income']),
    title: (json['title'] as String?) ?? '',
    type: (json['type'] as String?) ?? '',
    amount: _readDouble(json['amount']),
    createdAt: json['created_at'] as String?,
  );
}

final class CashflowReport {
  const CashflowReport({
    required this.schoolId,
    required this.summary,
    required this.months,
    required this.entries,
  });

  final int schoolId;
  final CashflowSummary summary;
  final List<CashflowMonth> months;
  final List<CashflowEntry> entries;

  factory CashflowReport.fromJson(Map<String, dynamic> json) {
    final mRaw = json['months'] as List<dynamic>? ?? const [];
    final eRaw = json['entries'] as List<dynamic>? ?? const [];
    return CashflowReport(
      schoolId: _readInt(json['school_id']),
      summary: CashflowSummary.fromJson(
        json['summary'] as Map<String, dynamic>? ?? const {},
      ),
      months: [
        for (final m in mRaw)
          if (m is Map<String, dynamic>) CashflowMonth.fromJson(m),
      ],
      entries: [
        for (final e in eRaw)
          if (e is Map<String, dynamic>) CashflowEntry.fromJson(e),
      ],
    );
  }
}

final class SalaryRecord {
  const SalaryRecord({
    required this.salaryId,
    required this.salaryMonthId,
    required this.month,
    required this.employeeId,
    required this.employeeRegId,
    required this.employeeName,
    required this.earnings,
    required this.deductions,
    required this.totalSalary,
    required this.salaryReleased,
  });

  final int salaryId;
  final int salaryMonthId;
  final String month;
  final int employeeId;
  final String employeeRegId;
  final String employeeName;
  final double earnings;
  final double deductions;
  final double totalSalary;
  final bool salaryReleased;

  factory SalaryRecord.fromJson(Map<String, dynamic> json) => SalaryRecord(
    salaryId: _readInt(json['salary_id']),
    salaryMonthId: _readInt(json['salary_month_id']),
    month: (json['month'] as String?) ?? '',
    employeeId: _readInt(json['employee_id']),
    employeeRegId: (json['employee_reg_id'] as String?) ?? '',
    employeeName: (json['employee_name'] as String?) ?? '',
    earnings: _readDouble(json['earnings']),
    deductions: _readDouble(json['deductions']),
    totalSalary: _readDouble(json['total_salary']),
    salaryReleased: _readBool(json['salary_released']),
  );
}

// ---------------------------------------------------------------------------
// Exams & Exam Coach
// ---------------------------------------------------------------------------

final class ExamItem {
  const ExamItem({
    required this.examId,
    required this.schoolId,
    required this.subjectId,
    required this.subjectTitle,
    required this.schoolDivId,
    required this.divName,
    required this.examType,
    required this.title,
    required this.description,
    required this.maxScore,
    required this.passingScore,
    required this.examConducted,
    required this.resultsUploaded,
    this.examStartTime,
    this.examEndTime,
  });

  final int examId;
  final int schoolId;
  final int subjectId;
  final String subjectTitle;
  final int schoolDivId;
  final String divName;
  final String examType;
  final String title;
  final String description;
  final int maxScore;
  final int passingScore;
  final bool examConducted;
  final bool resultsUploaded;
  final String? examStartTime;
  final String? examEndTime;

  factory ExamItem.fromJson(Map<String, dynamic> json) => ExamItem(
    examId: _readInt(json['exam_id']),
    schoolId: _readInt(json['school_id']),
    subjectId: _readInt(json['subject_id']),
    subjectTitle: (json['subject_title'] as String?) ?? '',
    schoolDivId: _readInt(json['school_div_id']),
    divName: (json['div_name'] as String?) ?? '',
    examType: (json['exam_type'] as String?) ?? 'teacher',
    title: (json['title'] as String?) ?? '',
    description: (json['description'] as String?) ?? '',
    maxScore: _readInt(json['max_score']),
    passingScore: _readInt(json['passing_score']),
    examConducted: _readBool(json['exam_conducted']),
    resultsUploaded: _readBool(json['results_uploaded']),
    examStartTime: json['exam_start_time'] as String?,
    examEndTime: json['exam_end_time'] as String?,
  );
}

final class ExamMainItem {
  const ExamMainItem({
    required this.examMainId,
    required this.schoolDivId,
    required this.title,
    required this.description,
    required this.maxScore,
    required this.passingScore,
    required this.conducted,
    required this.resultsUploaded,
  });

  final int examMainId;
  final int schoolDivId;
  final String title;
  final String description;
  final int maxScore;
  final int passingScore;
  final bool conducted;
  final bool resultsUploaded;

  factory ExamMainItem.fromJson(Map<String, dynamic> json) => ExamMainItem(
    examMainId: _readInt(json['exam_main_id']),
    schoolDivId: _readInt(json['school_div_id']),
    title: (json['title'] as String?) ?? '',
    description: (json['description'] as String?) ?? '',
    maxScore: _readInt(json['max_score']),
    passingScore: _readInt(json['passing_score']),
    conducted: _readBool(json['conducted']),
    resultsUploaded: _readBool(json['results_uploaded']),
  );
}

final class ExamsBundle {
  const ExamsBundle({
    required this.schoolId,
    required this.exams,
    required this.examMains,
  });

  final int schoolId;
  final List<ExamItem> exams;
  final List<ExamMainItem> examMains;

  factory ExamsBundle.fromJson(Map<String, dynamic> json) {
    final eRaw = json['exams'] as List<dynamic>? ?? const [];
    final mRaw = json['exam_mains'] as List<dynamic>? ?? const [];
    return ExamsBundle(
      schoolId: _readInt(json['school_id']),
      exams: [
        for (final e in eRaw)
          if (e is Map<String, dynamic>) ExamItem.fromJson(e),
      ],
      examMains: [
        for (final m in mRaw)
          if (m is Map<String, dynamic>) ExamMainItem.fromJson(m),
      ],
    );
  }
}

final class ExamResultItem {
  const ExamResultItem({
    required this.examResultId,
    required this.studentId,
    required this.studentName,
    this.rollNumber,
    this.rank,
    this.obtainedScore,
    required this.maxScore,
    required this.passingScore,
    this.teacherCommentTitle,
    this.teacherComment,
  });

  final int examResultId;
  final int studentId;
  final String studentName;
  final int? rollNumber;
  final int? rank;
  final int? obtainedScore;
  final int maxScore;
  final int passingScore;
  final String? teacherCommentTitle;
  final String? teacherComment;

  factory ExamResultItem.fromJson(Map<String, dynamic> json) => ExamResultItem(
    examResultId: _readInt(json['exam_result_id']),
    studentId: _readInt(json['student_id']),
    studentName: (json['student_name'] as String?) ?? '',
    rollNumber: _readNullableInt(json['roll_number']),
    rank: _readNullableInt(json['rank']),
    obtainedScore: _readNullableInt(json['obtained_score']),
    maxScore: _readInt(json['max_score']),
    passingScore: _readInt(json['passing_score']),
    teacherCommentTitle: json['teacher_comment_title'] as String?,
    teacherComment: json['teacher_comment'] as String?,
  );
}

final class ExamResultsBundle {
  const ExamResultsBundle({
    required this.examId,
    required this.title,
    required this.subjectTitle,
    required this.maxScore,
    required this.passingScore,
    required this.results,
  });

  final int examId;
  final String title;
  final String subjectTitle;
  final int maxScore;
  final int passingScore;
  final List<ExamResultItem> results;

  factory ExamResultsBundle.fromJson(Map<String, dynamic> json) {
    final exam = json['exam'] as Map<String, dynamic>? ?? const {};
    final rRaw = json['results'] as List<dynamic>? ?? const [];
    return ExamResultsBundle(
      examId: _readInt(exam['exam_id']),
      title: (exam['title'] as String?) ?? 'Exam',
      subjectTitle: (exam['subject_title'] as String?) ?? '',
      maxScore: _readInt(exam['max_score']),
      passingScore: _readInt(exam['passing_score']),
      results: [
        for (final r in rRaw)
          if (r is Map<String, dynamic>) ExamResultItem.fromJson(r),
      ],
    );
  }
}

final class ExamCoachGoal {
  const ExamCoachGoal({
    required this.studentGoalId,
    required this.studentId,
    required this.studentName,
    required this.subjectId,
    required this.subjectTitle,
    required this.target,
    required this.predicted,
    this.studentLevel,
    this.studentAverage,
    this.dateGoal,
  });

  final int studentGoalId;
  final int studentId;
  final String studentName;
  final int subjectId;
  final String subjectTitle;
  final int target;
  final int predicted;
  final int? studentLevel;
  final int? studentAverage;
  final String? dateGoal;

  factory ExamCoachGoal.fromJson(Map<String, dynamic> json) => ExamCoachGoal(
    studentGoalId: _readInt(json['student_goal_id']),
    studentId: _readInt(json['student_id']),
    studentName: (json['student_name'] as String?) ?? '',
    subjectId: _readInt(json['subject_id']),
    subjectTitle: (json['subject_title'] as String?) ?? '',
    target: _readInt(json['target']),
    predicted: _readInt(json['predicted']),
    studentLevel: _readNullableInt(json['student_level']),
    studentAverage: _readNullableInt(json['student_average']),
    dateGoal: json['date_goal'] as String?,
  );
}

// ---------------------------------------------------------------------------
// Feedback & Doubts
// ---------------------------------------------------------------------------

final class FeedbackResults {
  const FeedbackResults({
    required this.maxValidVotes,
    required this.validYes,
    required this.validNo,
    required this.totalVotes,
    required this.totalYes,
    required this.totalNo,
  });

  final int maxValidVotes;
  final int validYes;
  final int validNo;
  final int totalVotes;
  final int totalYes;
  final int totalNo;

  factory FeedbackResults.fromJson(Map<String, dynamic> json) =>
      FeedbackResults(
        maxValidVotes: _readInt(json['max_valid_votes']),
        validYes: _readInt(json['valid_yes']),
        validNo: _readInt(json['valid_no']),
        totalVotes: _readInt(json['total_votes']),
        totalYes: _readInt(json['total_yes']),
        totalNo: _readInt(json['total_no']),
      );
}

final class FeedbackItem {
  const FeedbackItem({
    required this.feedbackId,
    required this.schoolId,
    required this.schoolClassId,
    required this.schoolDivId,
    required this.divName,
    required this.subjectId,
    required this.subjectTitle,
    required this.sessionId,
    required this.sessionTitle,
    required this.teacherId,
    required this.teacherName,
    required this.isLive,
    required this.isExpired,
    this.feedbackDate,
    this.expiryDate,
    required this.hasVoted,
    this.voteCharac,
    this.effectiveOutcome,
    required this.results,
  });

  final int feedbackId;
  final int schoolId;
  final int schoolClassId;
  final int schoolDivId;
  final String divName;
  final int subjectId;
  final String subjectTitle;
  final int sessionId;
  final String sessionTitle;
  final int teacherId;
  final String teacherName;
  final bool isLive;
  final bool isExpired;
  final String? feedbackDate;
  final String? expiryDate;
  final bool hasVoted;
  final String? voteCharac;
  final String? effectiveOutcome;
  final FeedbackResults results;

  factory FeedbackItem.fromJson(Map<String, dynamic> json) => FeedbackItem(
    feedbackId: _readInt(json['feedback_id']),
    schoolId: _readInt(json['school_id']),
    schoolClassId: _readInt(json['school_class_id']),
    schoolDivId: _readInt(json['school_div_id']),
    divName: (json['div_name'] as String?) ?? '',
    subjectId: _readInt(json['subject_id']),
    subjectTitle: (json['subject_title'] as String?) ?? '',
    sessionId: _readInt(json['session_id']),
    sessionTitle: (json['session_title'] as String?) ?? '',
    teacherId: _readInt(json['teacher_id']),
    teacherName: (json['teacher_name'] as String?) ?? '',
    isLive: _readBool(json['is_live']),
    isExpired: _readBool(json['is_expired']),
    feedbackDate: json['feedback_date'] as String?,
    expiryDate: json['expiry_date'] as String?,
    hasVoted: _readBool(json['has_voted']),
    voteCharac: json['vote_charac'] as String?,
    effectiveOutcome: json['effective_outcome'] as String?,
    results: FeedbackResults.fromJson(
      json['results'] as Map<String, dynamic>? ?? const {},
    ),
  );
}

final class FeedbackDoubtMessage {
  const FeedbackDoubtMessage({
    required this.messageId,
    required this.message,
    required this.messageType,
    required this.senderPrimeId,
    required this.senderRole,
    required this.senderName,
    this.createdAt,
  });

  final int messageId;
  final String message;
  final String messageType;
  final int senderPrimeId;
  final String senderRole;
  final String senderName;
  final String? createdAt;

  factory FeedbackDoubtMessage.fromJson(Map<String, dynamic> json) =>
      FeedbackDoubtMessage(
        messageId: _readInt(json['message_id']),
        message: (json['message'] as String?) ?? '',
        messageType: (json['message_type'] as String?) ?? 'text',
        senderPrimeId: _readInt(json['sender_prime_id']),
        senderRole: (json['sender_role'] as String?) ?? '',
        senderName: (json['sender_name'] as String?) ?? '',
        createdAt: json['created_at'] as String?,
      );
}

final class FeedbackDoubtThread {
  const FeedbackDoubtThread({
    required this.feedbackDoubtChatId,
    required this.feedbackId,
    required this.title,
    required this.description,
    this.lastMessage,
    required this.totalMessageCount,
    required this.isClosed,
    this.createdAt,
    this.messages = const [],
  });

  final int feedbackDoubtChatId;
  final int feedbackId;
  final String title;
  final String description;
  final String? lastMessage;
  final int totalMessageCount;
  final bool isClosed;
  final String? createdAt;
  final List<FeedbackDoubtMessage> messages;

  factory FeedbackDoubtThread.fromJson(Map<String, dynamic> json) {
    final mRaw = json['messages'] as List<dynamic>? ?? const [];
    return FeedbackDoubtThread(
      feedbackDoubtChatId: _readInt(json['feedback_doubt_chat_id']),
      feedbackId: _readInt(json['feedback_id']),
      title: (json['title'] as String?) ?? '',
      description: (json['description'] as String?) ?? '',
      lastMessage: json['last_message'] as String?,
      totalMessageCount: _readInt(json['total_message_count']),
      isClosed: _readBool(json['is_closed']),
      createdAt: json['created_at'] as String?,
      messages: [
        for (final m in mRaw)
          if (m is Map<String, dynamic>) FeedbackDoubtMessage.fromJson(m),
      ],
    );
  }
}

// ---------------------------------------------------------------------------
// Learning Hub
// ---------------------------------------------------------------------------

final class AssignmentSubmission {
  const AssignmentSubmission({
    required this.assignmentResultId,
    required this.completed,
    this.checked = false,
    this.grade,
    this.teacherComment,
    this.submissionLink,
  });

  final int assignmentResultId;
  final bool completed;
  final bool checked;
  final int? grade;
  final String? teacherComment;
  final String? submissionLink;

  factory AssignmentSubmission.fromJson(Map<String, dynamic> json) =>
      AssignmentSubmission(
        assignmentResultId: _readInt(json['assignment_result_id']),
        completed: _readBool(json['completed']),
        checked: _readBool(json['checked']),
        grade: _readNullableInt(json['grade']),
        teacherComment: json['teacher_comment'] as String?,
        submissionLink: json['submission_link'] as String?,
      );
}

final class AssignmentItem {
  const AssignmentItem({
    required this.assignmentId,
    required this.schoolId,
    required this.schoolClassId,
    required this.schoolDivId,
    required this.divName,
    required this.subjectId,
    required this.subjectTitle,
    required this.title,
    required this.description,
    this.link,
    required this.maxGrade,
    required this.passingGrade,
    required this.isClosed,
    this.startDate,
    this.expiryDate,
    this.submission,
  });

  final int assignmentId;
  final int schoolId;
  final int schoolClassId;
  final int schoolDivId;
  final String divName;
  final int subjectId;
  final String subjectTitle;
  final String title;
  final String description;
  final String? link;
  final int maxGrade;
  final int passingGrade;
  final bool isClosed;
  final String? startDate;
  final String? expiryDate;
  final AssignmentSubmission? submission;

  factory AssignmentItem.fromJson(Map<String, dynamic> json) {
    final subRaw = json['submission'];
    return AssignmentItem(
      assignmentId: _readInt(json['assignment_id']),
      schoolId: _readInt(json['school_id']),
      schoolClassId: _readInt(json['school_class_id']),
      schoolDivId: _readInt(json['school_div_id']),
      divName: (json['div_name'] as String?) ?? '',
      subjectId: _readInt(json['subject_id']),
      subjectTitle: (json['subject_title'] as String?) ?? '',
      title: (json['title'] as String?) ?? '',
      description: (json['description'] as String?) ?? '',
      link: json['link'] as String?,
      maxGrade: _readInt(json['max_grade']),
      passingGrade: _readInt(json['passing_grade']),
      isClosed: _readBool(json['is_closed']),
      startDate: json['start_date'] as String?,
      expiryDate: json['expiry_date'] as String?,
      submission:
          subRaw is Map<String, dynamic>
              ? AssignmentSubmission.fromJson(subRaw)
              : null,
    );
  }
}

final class LearningSessionItem {
  const LearningSessionItem({
    required this.sessionId,
    required this.schoolId,
    required this.schoolDivId,
    required this.divName,
    required this.subjectId,
    required this.subjectTitle,
    this.chapterId,
    this.chapterTitle,
    this.sessionDate,
    required this.sessionNumber,
    required this.title,
    required this.description,
  });

  final int sessionId;
  final int schoolId;
  final int schoolDivId;
  final String divName;
  final int subjectId;
  final String subjectTitle;
  final int? chapterId;
  final String? chapterTitle;
  final String? sessionDate;
  final int sessionNumber;
  final String title;
  final String description;

  factory LearningSessionItem.fromJson(Map<String, dynamic> json) =>
      LearningSessionItem(
        sessionId: _readInt(json['session_id']),
        schoolId: _readInt(json['school_id']),
        schoolDivId: _readInt(json['school_div_id']),
        divName: (json['div_name'] as String?) ?? '',
        subjectId: _readInt(json['subject_id']),
        subjectTitle: (json['subject_title'] as String?) ?? '',
        chapterId: _readNullableInt(json['chapter_id']),
        chapterTitle: json['chapter_title'] as String?,
        sessionDate: json['session_date'] as String?,
        sessionNumber: _readInt(json['session_number']),
        title: (json['title'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
      );
}

final class LibraryItem {
  const LibraryItem({
    required this.itemId,
    required this.type,
    required this.title,
    required this.description,
    required this.author,
    this.url,
    required this.subjectTitle,
    this.meta,
  });

  final int itemId;
  final String type;
  final String title;
  final String description;
  final String author;
  final String? url;
  final String subjectTitle;
  final String? meta;

  factory LibraryItem.fromJson(Map<String, dynamic> json) => LibraryItem(
    itemId: _readInt(json['item_id']),
    type: (json['type'] as String?) ?? 'book',
    title: (json['title'] as String?) ?? '',
    description: (json['description'] as String?) ?? '',
    author: (json['author'] as String?) ?? '',
    url: json['url'] as String?,
    subjectTitle: (json['subject_title'] as String?) ?? '',
    meta: json['meta'] as String?,
  );
}

final class QuizQuestion {
  const QuizQuestion({
    required this.quizDatabaseId,
    required this.subjectId,
    required this.subjectTitle,
    required this.chapterId,
    required this.chapterTitle,
    required this.question,
    required this.options,
    required this.difficulty,
    required this.usedCount,
    required this.correctlyAnsweredCount,
  });

  final int quizDatabaseId;
  final int subjectId;
  final String subjectTitle;
  final int chapterId;
  final String chapterTitle;
  final String question;
  final Map<String, String> options;
  final int difficulty;
  final int usedCount;
  final int correctlyAnsweredCount;

  factory QuizQuestion.fromJson(Map<String, dynamic> json) {
    final rawOpts = json['options'] as Map<String, dynamic>? ?? const {};
    return QuizQuestion(
      quizDatabaseId: _readInt(json['quiz_database_id']),
      subjectId: _readInt(json['subject_id']),
      subjectTitle: (json['subject_title'] as String?) ?? '',
      chapterId: _readInt(json['chapter_id']),
      chapterTitle: (json['chapter_title'] as String?) ?? '',
      question: (json['question'] as String?) ?? '',
      options: <String, String>{
        for (final entry in rawOpts.entries)
          entry.key: (entry.value as String?) ?? '',
      },
      difficulty: _readInt(json['difficulty']),
      usedCount: _readInt(json['used_count']),
      correctlyAnsweredCount: _readInt(json['correctly_answered_count']),
    );
  }
}

final class QuizLeaderboardEntry {
  const QuizLeaderboardEntry({
    required this.rank,
    required this.studentId,
    required this.studentName,
    required this.points,
  });

  final int rank;
  final int studentId;
  final String studentName;
  final int points;

  factory QuizLeaderboardEntry.fromJson(Map<String, dynamic> json) =>
      QuizLeaderboardEntry(
        rank: _readInt(json['rank']),
        studentId: _readInt(json['student_id']),
        studentName: (json['student_name'] as String?) ?? '',
        points: _readInt(json['points']),
      );
}

final class QuizzesBundle {
  const QuizzesBundle({
    required this.schoolId,
    required this.questions,
    required this.leaderboard,
  });

  final int schoolId;
  final List<QuizQuestion> questions;
  final List<QuizLeaderboardEntry> leaderboard;

  factory QuizzesBundle.fromJson(Map<String, dynamic> json) {
    final qRaw = json['questions'] as List<dynamic>? ?? const [];
    final lRaw = json['leaderboard'] as List<dynamic>? ?? const [];
    return QuizzesBundle(
      schoolId: _readInt(json['school_id']),
      questions: [
        for (final q in qRaw)
          if (q is Map<String, dynamic>) QuizQuestion.fromJson(q),
      ],
      leaderboard: [
        for (final l in lRaw)
          if (l is Map<String, dynamic>) QuizLeaderboardEntry.fromJson(l),
      ],
    );
  }
}

final class QuizAttemptResult {
  const QuizAttemptResult({
    required this.quizDatabaseId,
    required this.selectedOption,
    required this.correctOption,
    required this.isCorrect,
    required this.pointsAwarded,
  });

  final int quizDatabaseId;
  final String selectedOption;
  final String correctOption;
  final bool isCorrect;
  final int pointsAwarded;

  factory QuizAttemptResult.fromJson(Map<String, dynamic> json) =>
      QuizAttemptResult(
        quizDatabaseId: _readInt(json['quiz_database_id']),
        selectedOption: (json['selected_option'] as String?) ?? '',
        correctOption: (json['correct_option'] as String?) ?? '',
        isCorrect: _readBool(json['is_correct']),
        pointsAwarded: _readInt(json['points_awarded']),
      );
}

final class ConversationPlayer {
  const ConversationPlayer({
    required this.conversationPlayerId,
    required this.primeId,
    required this.role,
    required this.fullName,
    required this.points,
    required this.isCreator,
  });

  final int conversationPlayerId;
  final int primeId;
  final String role;
  final String fullName;
  final int points;
  final bool isCreator;

  factory ConversationPlayer.fromJson(Map<String, dynamic> json) =>
      ConversationPlayer(
        conversationPlayerId: _readInt(json['conversation_player_id']),
        primeId: _readInt(json['prime_id']),
        role: (json['role'] as String?) ?? '',
        fullName: (json['full_name'] as String?) ?? '',
        points: _readInt(json['points']),
        isCreator: _readBool(json['is_creator']),
      );
}

final class ConversationGame {
  const ConversationGame({
    required this.conversationGameId,
    required this.schoolId,
    required this.title,
    required this.isClosed,
    this.createdAt,
    this.players = const [],
  });

  final int conversationGameId;
  final int schoolId;
  final String title;
  final bool isClosed;
  final String? createdAt;
  final List<ConversationPlayer> players;

  factory ConversationGame.fromJson(Map<String, dynamic> json) {
    final pRaw = json['players'] as List<dynamic>? ?? const [];
    return ConversationGame(
      conversationGameId: _readInt(json['conversation_game_id']),
      schoolId: _readInt(json['school_id']),
      title: (json['title'] as String?) ?? '',
      isClosed: _readBool(json['is_closed']),
      createdAt: json['created_at'] as String?,
      players: [
        for (final p in pRaw)
          if (p is Map<String, dynamic>) ConversationPlayer.fromJson(p),
      ],
    );
  }
}

final class ConversationWord {
  const ConversationWord({
    required this.conversationQuestionId,
    required this.type,
    required this.word,
    required this.usedCount,
  });

  final int conversationQuestionId;
  final String type;
  final String word;
  final int usedCount;

  factory ConversationWord.fromJson(Map<String, dynamic> json) =>
      ConversationWord(
        conversationQuestionId: _readInt(json['conversation_question_id']),
        type: (json['type'] as String?) ?? '',
        word: (json['word'] as String?) ?? '',
        usedCount: _readInt(json['used_count']),
      );
}

final class ConversationsBundle {
  const ConversationsBundle({
    required this.schoolId,
    required this.games,
    required this.wordBank,
  });

  final int schoolId;
  final List<ConversationGame> games;
  final List<ConversationWord> wordBank;

  factory ConversationsBundle.fromJson(Map<String, dynamic> json) {
    final gRaw = json['games'] as List<dynamic>? ?? const [];
    final wRaw = json['word_bank'] as List<dynamic>? ?? const [];
    return ConversationsBundle(
      schoolId: _readInt(json['school_id']),
      games: [
        for (final g in gRaw)
          if (g is Map<String, dynamic>) ConversationGame.fromJson(g),
      ],
      wordBank: [
        for (final w in wRaw)
          if (w is Map<String, dynamic>) ConversationWord.fromJson(w),
      ],
    );
  }
}

final class FlashcardItem {
  const FlashcardItem({
    required this.reviewId,
    required this.subjectId,
    required this.subjectTitle,
    required this.chapterId,
    required this.chapterTitle,
    required this.questionText,
    required this.answerText,
    required this.favCount,
    required this.isFavorite,
  });

  final int reviewId;
  final int subjectId;
  final String subjectTitle;
  final int chapterId;
  final String chapterTitle;
  final String questionText;
  final String answerText;
  final int favCount;
  final bool isFavorite;

  factory FlashcardItem.fromJson(Map<String, dynamic> json) => FlashcardItem(
    reviewId: _readInt(json['review_id']),
    subjectId: _readInt(json['subject_id']),
    subjectTitle: (json['subject_title'] as String?) ?? '',
    chapterId: _readInt(json['chapter_id']),
    chapterTitle: (json['chapter_title'] as String?) ?? '',
    questionText: (json['question_text'] as String?) ?? '',
    answerText: (json['answer_text'] as String?) ?? '',
    favCount: _readInt(json['fav_count']),
    isFavorite: _readBool(json['is_favorite']),
  );
}

final class LessonPlanPage {
  const LessonPlanPage({
    required this.lessonPlanPageId,
    required this.text,
    this.imageLink,
  });

  final int lessonPlanPageId;
  final String text;
  final String? imageLink;

  factory LessonPlanPage.fromJson(Map<String, dynamic> json) => LessonPlanPage(
    lessonPlanPageId: _readInt(json['lesson_plan_page_id']),
    text: (json['text'] as String?) ?? '',
    imageLink: json['image_link'] as String?,
  );
}

final class LessonPlanItem {
  const LessonPlanItem({
    required this.lessonPlanId,
    required this.schoolId,
    required this.title,
    required this.subjectId,
    required this.subjectTitle,
    required this.chapterId,
    required this.chapterTitle,
    required this.isPublic,
    this.pages = const [],
  });

  final int lessonPlanId;
  final int schoolId;
  final String title;
  final int subjectId;
  final String subjectTitle;
  final int chapterId;
  final String chapterTitle;
  final bool isPublic;
  final List<LessonPlanPage> pages;

  factory LessonPlanItem.fromJson(Map<String, dynamic> json) {
    final pRaw = json['pages'] as List<dynamic>? ?? const [];
    return LessonPlanItem(
      lessonPlanId: _readInt(json['lesson_plan_id']),
      schoolId: _readInt(json['school_id']),
      title: (json['title'] as String?) ?? '',
      subjectId: _readInt(json['subject_id']),
      subjectTitle: (json['subject_title'] as String?) ?? '',
      chapterId: _readInt(json['chapter_id']),
      chapterTitle: (json['chapter_title'] as String?) ?? '',
      isPublic: _readBool(json['is_public']),
      pages: [
        for (final p in pRaw)
          if (p is Map<String, dynamic>) LessonPlanPage.fromJson(p),
      ],
    );
  }
}

final class AchievementItem {
  const AchievementItem({
    required this.achievementId,
    required this.schoolId,
    required this.schoolClassId,
    required this.schoolDivId,
    required this.type,
    required this.title,
    required this.description,
    required this.points,
    this.abb,
    required this.isAwarded,
    this.studentId,
    this.studentName,
  });

  final int achievementId;
  final int schoolId;
  final int schoolClassId;
  final int schoolDivId;
  final String type;
  final String title;
  final String description;
  final int points;
  final String? abb;
  final bool isAwarded;
  final int? studentId;
  final String? studentName;

  factory AchievementItem.fromJson(Map<String, dynamic> json) =>
      AchievementItem(
        achievementId: _readInt(json['achievement_id']),
        schoolId: _readInt(json['school_id']),
        schoolClassId: _readInt(json['school_class_id']),
        schoolDivId: _readInt(json['school_div_id']),
        type: (json['type'] as String?) ?? '',
        title: (json['title'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
        points: _readInt(json['points']),
        abb: json['abb'] as String?,
        isAwarded: _readBool(json['is_awarded']),
        studentId: _readNullableInt(json['student_id']),
        studentName: json['student_name'] as String?,
      );
}

// ---------------------------------------------------------------------------
// Campus Ops (Holidays, Requests, Leaves, Enquiries, Medical, Support)
// ---------------------------------------------------------------------------

final class HolidayItem {
  const HolidayItem({
    required this.holidayId,
    required this.schoolId,
    required this.title,
    required this.description,
    required this.fromDate,
    required this.toDate,
    required this.holidayType,
    required this.numberOfDays,
    this.schoolClassId,
  });

  final int holidayId;
  final int schoolId;
  final String title;
  final String description;
  final String fromDate;
  final String toDate;
  final String holidayType;
  final int numberOfDays;
  final int? schoolClassId;

  factory HolidayItem.fromJson(Map<String, dynamic> json) => HolidayItem(
    holidayId: _readInt(json['holiday_id']),
    schoolId: _readInt(json['school_id']),
    title: (json['title'] as String?) ?? '',
    description: (json['description'] as String?) ?? '',
    fromDate: (json['from_date'] as String?) ?? '',
    toDate: (json['to_date'] as String?) ?? '',
    holidayType: (json['holiday_type'] as String?) ?? 'school',
    numberOfDays: _readInt(json['number_of_days']),
    schoolClassId: _readNullableInt(json['school_class_id']),
  );
}

final class PrincipalRequestItem {
  const PrincipalRequestItem({
    required this.requestPrincipalId,
    required this.schoolId,
    required this.title,
    required this.description,
    required this.status,
    required this.isReplied,
    this.isApproved,
    this.replyTitle,
    this.replyDescription,
    required this.requesterPrimeId,
    required this.requesterName,
    required this.requesterRole,
    this.dateReplied,
    this.createdAt,
  });

  final int requestPrincipalId;
  final int schoolId;
  final String title;
  final String description;
  final String status;
  final bool isReplied;
  final bool? isApproved;
  final String? replyTitle;
  final String? replyDescription;
  final int requesterPrimeId;
  final String requesterName;
  final String requesterRole;
  final String? dateReplied;
  final String? createdAt;

  factory PrincipalRequestItem.fromJson(Map<String, dynamic> json) =>
      PrincipalRequestItem(
        requestPrincipalId: _readInt(json['request_principal_id']),
        schoolId: _readInt(json['school_id']),
        title: (json['title'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
        status: (json['status'] as String?) ?? 'pending',
        isReplied: _readBool(json['is_replied']),
        isApproved:
            json['is_approved'] == null ? null : _readBool(json['is_approved']),
        replyTitle: json['reply_title'] as String?,
        replyDescription: json['reply_description'] as String?,
        requesterPrimeId: _readInt(json['requester_prime_id']),
        requesterName: (json['requester_name'] as String?) ?? '',
        requesterRole: (json['requester_role'] as String?) ?? '',
        dateReplied: json['date_replied'] as String?,
        createdAt: json['created_at'] as String?,
      );
}

final class LeaveRequestItem {
  const LeaveRequestItem({
    required this.leaveId,
    required this.leaveKind,
    required this.title,
    required this.description,
    required this.startDate,
    required this.endDate,
    required this.status,
    this.replyTitle,
    required this.requesterPrimeId,
    this.requesterName = '',
    required this.requesterRole,
    this.createdAt,
  });

  final int leaveId;
  final String leaveKind;
  final String title;
  final String description;
  final String startDate;
  final String endDate;
  final String status;
  final String? replyTitle;
  final int requesterPrimeId;
  final String requesterName;
  final String requesterRole;
  final String? createdAt;

  factory LeaveRequestItem.fromJson(Map<String, dynamic> json) =>
      LeaveRequestItem(
        leaveId: _readInt(json['leave_id']),
        leaveKind: (json['leave_kind'] as String?) ?? 'student',
        title: (json['title'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
        startDate: (json['start_date'] as String?) ?? '',
        endDate: (json['end_date'] as String?) ?? '',
        status: (json['status'] as String?) ?? 'pending',
        replyTitle: json['reply_title'] as String?,
        requesterPrimeId: _readInt(json['requester_prime_id']),
        requesterName: (json['requester_name'] as String?) ?? '',
        requesterRole: (json['requester_role'] as String?) ?? '',
        createdAt: json['created_at'] as String?,
      );
}

final class EnquiryItem {
  const EnquiryItem({
    required this.enquiryId,
    required this.schoolId,
    required this.title,
    required this.description,
    required this.accountType,
    required this.isClosed,
    this.lastMessage,
    required this.totalMessageCount,
    this.createdAt,
  });

  final int enquiryId;
  final int schoolId;
  final String title;
  final String description;
  final String accountType;
  final bool isClosed;
  final String? lastMessage;
  final int totalMessageCount;
  final String? createdAt;

  factory EnquiryItem.fromJson(Map<String, dynamic> json) => EnquiryItem(
    enquiryId: _readInt(json['enquiry_id']),
    schoolId: _readInt(json['school_id']),
    title: (json['title'] as String?) ?? '',
    description: (json['description'] as String?) ?? '',
    accountType: (json['account_type'] as String?) ?? '',
    isClosed: _readBool(json['is_closed']),
    lastMessage: json['last_message'] as String?,
    totalMessageCount: _readInt(json['total_message_count']),
    createdAt: json['created_at'] as String?,
  );
}

final class StudentMedicalRecord {
  const StudentMedicalRecord({
    required this.medicalEmergencyStudentId,
    required this.studentId,
    required this.studentName,
    this.familyDoctorName,
    this.familyDoctorPhoneNumber,
    this.bloodGroup,
    this.allergies,
    this.specialNeeds,
  });

  final int medicalEmergencyStudentId;
  final int studentId;
  final String studentName;
  final String? familyDoctorName;
  final String? familyDoctorPhoneNumber;
  final String? bloodGroup;
  final String? allergies;
  final String? specialNeeds;

  factory StudentMedicalRecord.fromJson(Map<String, dynamic> json) =>
      StudentMedicalRecord(
        medicalEmergencyStudentId: _readInt(
          json['medical_emergency_student_id'],
        ),
        studentId: _readInt(json['student_id']),
        studentName: (json['student_name'] as String?) ?? '',
        familyDoctorName: json['family_doctor_name'] as String?,
        familyDoctorPhoneNumber: json['family_doctor_phone_number'] as String?,
        bloodGroup: json['blood_group'] as String?,
        allergies: json['allergies'] as String?,
        specialNeeds: json['special_needs'] as String?,
      );
}

final class EmployeeMedicalRecord {
  const EmployeeMedicalRecord({
    required this.medicalEmergencyEmployeeId,
    required this.employeeId,
    required this.employeeName,
    this.bloodGroup,
    this.allergies,
    this.specialNeeds,
    this.emergencyContactName,
    this.emergencyContactPhoneNumber,
  });

  final int medicalEmergencyEmployeeId;
  final int employeeId;
  final String employeeName;
  final String? bloodGroup;
  final String? allergies;
  final String? specialNeeds;
  final String? emergencyContactName;
  final String? emergencyContactPhoneNumber;

  factory EmployeeMedicalRecord.fromJson(Map<String, dynamic> json) =>
      EmployeeMedicalRecord(
        medicalEmergencyEmployeeId: _readInt(
          json['medical_emergency_employee_id'],
        ),
        employeeId: _readInt(json['employee_id']),
        employeeName: (json['employee_name'] as String?) ?? '',
        bloodGroup: json['blood_group'] as String?,
        allergies: json['allergies'] as String?,
        specialNeeds: json['special_needs'] as String?,
        emergencyContactName: json['emergency_contact_name'] as String?,
        emergencyContactPhoneNumber:
            json['emergency_contact_phone_number'] as String?,
      );
}

final class MedicalEmergenciesBundle {
  const MedicalEmergenciesBundle({
    required this.schoolId,
    required this.studentRecords,
    required this.employeeRecords,
  });

  final int schoolId;
  final List<StudentMedicalRecord> studentRecords;
  final List<EmployeeMedicalRecord> employeeRecords;

  factory MedicalEmergenciesBundle.fromJson(Map<String, dynamic> json) {
    final sRaw = json['student_records'] as List<dynamic>? ?? const [];
    final eRaw = json['employee_records'] as List<dynamic>? ?? const [];
    return MedicalEmergenciesBundle(
      schoolId: _readInt(json['school_id']),
      studentRecords: [
        for (final s in sRaw)
          if (s is Map<String, dynamic>) StudentMedicalRecord.fromJson(s),
      ],
      employeeRecords: [
        for (final e in eRaw)
          if (e is Map<String, dynamic>) EmployeeMedicalRecord.fromJson(e),
      ],
    );
  }
}

final class SupportTicketItem {
  const SupportTicketItem({
    required this.ticketId,
    required this.schoolId,
    required this.title,
    required this.description,
    required this.urgencyLevel,
    required this.isClosed,
    this.lastMessage,
    required this.totalMessageCount,
    this.createdAt,
  });

  final int ticketId;
  final int schoolId;
  final String title;
  final String description;
  final int urgencyLevel;
  final bool isClosed;
  final String? lastMessage;
  final int totalMessageCount;
  final String? createdAt;

  factory SupportTicketItem.fromJson(Map<String, dynamic> json) =>
      SupportTicketItem(
        ticketId: _readInt(json['ticket_id']),
        schoolId: _readInt(json['school_id']),
        title: (json['title'] as String?) ?? '',
        description: (json['description'] as String?) ?? '',
        urgencyLevel: _readInt(json['urgency_level']),
        isClosed: _readBool(json['is_closed']),
        lastMessage: json['last_message'] as String?,
        totalMessageCount: _readInt(json['total_message_count']),
        createdAt: json['created_at'] as String?,
      );
}

// ---------------------------------------------------------------------------
// Settings & Subscription
// ---------------------------------------------------------------------------

final class UserSettingItem {
  const UserSettingItem({
    required this.settingId,
    required this.title,
    required this.type,
    required this.typeId,
    required this.isOn,
  });

  final int settingId;
  final String title;
  final String type;
  final String typeId;
  final bool isOn;

  UserSettingItem copyWith({bool? isOn}) => UserSettingItem(
    settingId: settingId,
    title: title,
    type: type,
    typeId: typeId,
    isOn: isOn ?? this.isOn,
  );

  factory UserSettingItem.fromJson(Map<String, dynamic> json) =>
      UserSettingItem(
        settingId: _readInt(json['setting_id']),
        title: (json['title'] as String?) ?? '',
        type: (json['type'] as String?) ?? '',
        typeId: (json['type_id'] as String?) ?? '',
        isOn: _readBool(json['is_on']),
      );
}

final class SubscriptionInfo {
  const SubscriptionInfo({
    required this.subscriptionClientId,
    required this.isActive,
    required this.planId,
    required this.planTitle,
    required this.planAbb,
    required this.numberOfDays,
    required this.chargePerStudent,
    required this.taxTitle,
    required this.taxRate,
    this.dateActivated,
  });

  final int subscriptionClientId;
  final bool isActive;
  final int planId;
  final String planTitle;
  final String planAbb;
  final int numberOfDays;
  final double chargePerStudent;
  final String taxTitle;
  final double taxRate;
  final String? dateActivated;

  factory SubscriptionInfo.fromJson(Map<String, dynamic> json) =>
      SubscriptionInfo(
        subscriptionClientId: _readInt(json['subscription_client_id']),
        isActive: _readBool(json['is_active']),
        planId: _readInt(json['plan_id']),
        planTitle: (json['plan_title'] as String?) ?? '',
        planAbb: (json['plan_abb'] as String?) ?? '',
        numberOfDays: _readInt(json['number_of_days']),
        chargePerStudent: _readDouble(json['charge_per_student']),
        taxTitle: (json['tax_title'] as String?) ?? '',
        taxRate: _readDouble(json['tax_rate']),
        dateActivated: json['date_activated'] as String?,
      );
}

final class SubscriptionBill {
  const SubscriptionBill({
    required this.subscriptionBillId,
    required this.billTitle,
    required this.prePaidNumberOfStudents,
    required this.totalBillPreTax,
    required this.taxedAmount,
    required this.totalBillPostTax,
    required this.numberOfPlanDaysLeft,
    required this.isPaid,
    required this.isActive,
    required this.isOverdue,
    this.dateOfCommencement,
    this.dateOfExpiry,
  });

  final int subscriptionBillId;
  final String billTitle;
  final int prePaidNumberOfStudents;
  final double totalBillPreTax;
  final double taxedAmount;
  final double totalBillPostTax;
  final int numberOfPlanDaysLeft;
  final bool isPaid;
  final bool isActive;
  final bool isOverdue;
  final String? dateOfCommencement;
  final String? dateOfExpiry;

  factory SubscriptionBill.fromJson(Map<String, dynamic> json) =>
      SubscriptionBill(
        subscriptionBillId: _readInt(json['subscription_bill_id']),
        billTitle: (json['bill_title'] as String?) ?? '',
        prePaidNumberOfStudents: _readInt(json['pre_paid_number_of_students']),
        totalBillPreTax: _readDouble(json['total_bill_pre_tax']),
        taxedAmount: _readDouble(json['taxed_amount']),
        totalBillPostTax: _readDouble(json['total_bill_post_tax']),
        numberOfPlanDaysLeft: _readInt(json['number_of_plan_days_left']),
        isPaid: _readBool(json['is_paid']),
        isActive: _readBool(json['is_active']),
        isOverdue: _readBool(json['is_overdue']),
        dateOfCommencement: json['date_of_commencement'] as String?,
        dateOfExpiry: json['date_of_expiry'] as String?,
      );
}

final class SubscriptionBundle {
  const SubscriptionBundle({
    required this.schoolId,
    required this.subscription,
    required this.bills,
  });

  final int schoolId;
  final SubscriptionInfo subscription;
  final List<SubscriptionBill> bills;

  factory SubscriptionBundle.fromJson(Map<String, dynamic> json) {
    final bRaw = json['bills'] as List<dynamic>? ?? const [];
    return SubscriptionBundle(
      schoolId: _readInt(json['school_id']),
      subscription: SubscriptionInfo.fromJson(
        json['subscription'] as Map<String, dynamic>? ?? const {},
      ),
      bills: [
        for (final b in bRaw)
          if (b is Map<String, dynamic>) SubscriptionBill.fromJson(b),
      ],
    );
  }
}

// ---------------------------------------------------------------------------
// Stage 1 — 7-Level Master Curriculum, School Structure CRUD, Users & Approvals
// ---------------------------------------------------------------------------

enum CurriculumLevel {
  streams('streams', 'Stream', 'Streams', 'stream_id', null),
  courses('courses', 'Course', 'Courses', 'course_id', 'stream_id'),
  years('years', 'Course Year', 'Years', 'course_year_id', 'course_id'),
  sems('sems', 'Semester', 'Semesters', 'course_sem_id', 'course_year_id'),
  units('units', 'Unit', 'Units', 'course_unit_id', 'course_sem_id'),
  subjects('subjects', 'Subject', 'Subjects', 'subject_id', 'course_year_id'),
  chapters('chapters', 'Chapter', 'Chapters', 'chapter_id', 'subject_id');

  const CurriculumLevel(
    this.wireValue,
    this.singularLabel,
    this.pluralLabel,
    this.idKey,
    this.parentIdKey,
  );

  final String wireValue;
  final String singularLabel;
  final String pluralLabel;
  final String idKey;
  final String? parentIdKey;

  CurriculumLevel? get childLevel => switch (this) {
    CurriculumLevel.streams => CurriculumLevel.courses,
    CurriculumLevel.courses => CurriculumLevel.years,
    CurriculumLevel.years => CurriculumLevel.sems,
    CurriculumLevel.sems => CurriculumLevel.units,
    CurriculumLevel.units => CurriculumLevel.subjects,
    CurriculumLevel.subjects => CurriculumLevel.chapters,
    CurriculumLevel.chapters => null,
  };

  static CurriculumLevel fromWire(String? raw) {
    final clean = (raw ?? '').trim().toLowerCase();
    for (final level in CurriculumLevel.values) {
      if (level.wireValue == clean) return level;
    }
    return CurriculumLevel.streams;
  }
}

final class CurriculumNode {
  const CurriculumNode({
    required this.id,
    required this.level,
    required this.title,
    this.abbreviation = '',
    this.description,
    this.parentId,
    this.courseId,
    this.courseYearId,
    this.courseSemId,
    this.courseUnitId,
    this.isOptional = false,
    this.position,
    this.children = const <CurriculumNode>[],
  });

  final int id;
  final CurriculumLevel level;
  final String title;
  final String abbreviation;
  final String? description;
  final int? parentId;
  final int? courseId;
  final int? courseYearId;
  final int? courseSemId;
  final int? courseUnitId;
  final bool isOptional;
  final int? position;
  final List<CurriculumNode> children;

  factory CurriculumNode.fromJson(
    CurriculumLevel level,
    Map<String, dynamic> json, {
    List<dynamic>? fallbackYearSubjects,
  }) {
    final id = _readInt(json[level.idKey] ?? json['id']);
    final childLvl = level.childLevel;
    var rawChildren =
        childLvl == null
            ? const <dynamic>[]
            : (json[childLvl.wireValue] as List<dynamic>? ?? const <dynamic>[]);

    // Units may either carry linked subjects directly or inherit year/sem subjects.
    if (level == CurriculumLevel.units &&
        rawChildren.isEmpty &&
        fallbackYearSubjects != null) {
      rawChildren = fallbackYearSubjects;
    }

    final yearSubjects =
        level == CurriculumLevel.years
            ? (json['subjects'] as List<dynamic>? ?? fallbackYearSubjects)
            : level == CurriculumLevel.sems
            ? ((json['subjects'] as List<dynamic>?)?.isNotEmpty == true
                ? json['subjects'] as List<dynamic>
                : fallbackYearSubjects)
            : fallbackYearSubjects;

    return CurriculumNode(
      id: id,
      level: level,
      title: (json['title'] as String?) ?? '',
      abbreviation:
          (json['abbreviation'] as String?) ?? (json['abb'] as String?) ?? '',
      description: json['description'] as String?,
      parentId:
          level.parentIdKey == null
              ? null
              : _readNullableInt(json[level.parentIdKey!]),
      courseId: _readNullableInt(json['course_id']),
      courseYearId: _readNullableInt(json['course_year_id']),
      courseSemId: _readNullableInt(json['course_sem_id']),
      courseUnitId: _readNullableInt(json['course_unit_id']),
      isOptional: _readBool(json['is_optional']),
      position: _readNullableInt(json['position']),
      children:
          childLvl == null
              ? const <CurriculumNode>[]
              : <CurriculumNode>[
                for (final item in rawChildren)
                  if (item is Map<String, dynamic>)
                    CurriculumNode.fromJson(
                      childLvl,
                      item,
                      fallbackYearSubjects: yearSubjects,
                    ),
              ],
    );
  }
}

final class CurriculumTree {
  const CurriculumTree({required this.streams});

  final List<CurriculumNode> streams;

  List<CurriculumNode> get allYears => <CurriculumNode>[
    for (final s in streams)
      for (final c in s.children) ...c.children,
  ];

  List<CurriculumNode> get allSubjects {
    final byId = <int, CurriculumNode>{};
    void visit(CurriculumNode node) {
      if (node.level == CurriculumLevel.subjects) {
        byId[node.id] = node;
      }
      for (final child in node.children) {
        visit(child);
      }
    }

    for (final s in streams) {
      visit(s);
    }
    return byId.values.toList();
  }

  factory CurriculumTree.fromJson(Map<String, dynamic> json) {
    final raw = json['streams'] as List<dynamic>? ?? const <dynamic>[];
    return CurriculumTree(
      streams: <CurriculumNode>[
        for (final item in raw)
          if (item is Map<String, dynamic>)
            CurriculumNode.fromJson(CurriculumLevel.streams, item),
      ],
    );
  }
}

final class DivisionMonitorItem {
  const DivisionMonitorItem({
    required this.divisionMonitorId,
    required this.schoolId,
    required this.schoolClassId,
    required this.schoolDivId,
    this.divName,
    required this.studentId,
    required this.studentName,
  });

  final int divisionMonitorId;
  final int schoolId;
  final int schoolClassId;
  final int schoolDivId;
  final String? divName;
  final int studentId;
  final String studentName;

  factory DivisionMonitorItem.fromJson(Map<String, dynamic> json) =>
      DivisionMonitorItem(
        divisionMonitorId: _readInt(
          json['division_monitor_id'] ?? json['monitor_id'] ?? json['id'],
        ),
        schoolId: _readInt(json['school_id']),
        schoolClassId: _readInt(json['school_class_id']),
        schoolDivId: _readInt(json['school_div_id']),
        divName: json['div_name'] as String?,
        studentId: _readInt(json['student_id']),
        studentName: (json['student_name'] as String?) ?? 'Student',
      );
}

final class TeacherAllocationItem {
  const TeacherAllocationItem({
    required this.allocationId,
    required this.allocationType,
    required this.schoolClassId,
    required this.schoolDivId,
    this.divName = '',
    required this.teacherId,
    this.teacherName = '',
    this.subjectId,
    this.subjectTitle,
  });

  final int allocationId;
  final String allocationType;
  final int schoolClassId;
  final int schoolDivId;
  final String divName;
  final int teacherId;
  final String teacherName;
  final int? subjectId;
  final String? subjectTitle;

  bool get isClassTeacher => allocationType == 'class_teacher';

  factory TeacherAllocationItem.fromJson(Map<String, dynamic> json) =>
      TeacherAllocationItem(
        allocationId: _readInt(json['allocation_id'] ?? json['id']),
        allocationType:
            (json['allocation_type'] as String?) ?? 'subject_teacher',
        schoolClassId: _readInt(json['school_class_id']),
        schoolDivId: _readInt(json['school_div_id']),
        divName: (json['div_name'] as String?) ?? '',
        teacherId: _readInt(json['teacher_id']),
        teacherName: (json['teacher_name'] as String?) ?? '',
        subjectId: _readNullableInt(json['subject_id']),
        subjectTitle: json['subject_title'] as String?,
      );
}

final class GuardianLinkResult {
  const GuardianLinkResult({
    required this.guardianId,
    required this.guardianPrimeId,
    required this.studentId,
    this.studentName = '',
    required this.schoolId,
    this.subRole = 'guardian_type_a',
  });

  final int guardianId;
  final int guardianPrimeId;
  final int studentId;
  final String studentName;
  final int schoolId;
  final String subRole;

  factory GuardianLinkResult.fromJson(Map<String, dynamic> json) {
    final inner = json['guardian_link'] as Map<String, dynamic>? ?? json;
    return GuardianLinkResult(
      guardianId: _readInt(inner['guardian_id']),
      guardianPrimeId: _readInt(inner['guardian_prime_id']),
      studentId: _readInt(inner['student_id']),
      studentName: (inner['student_name'] as String?) ?? '',
      schoolId: _readInt(inner['school_id']),
      subRole: (inner['sub_role'] as String?) ?? 'guardian_type_a',
    );
  }
}

final class RegistrationQueueItem {
  const RegistrationQueueItem({
    required this.registrationId,
    required this.userId,
    required this.userName,
    this.userEmail,
    this.userPhone,
    this.otpVerified = true,
    required this.stage,
    required this.status,
    this.schoolId,
    this.requestedRole,
    this.requestedSubRole,
    this.reviewerNotes,
    this.approvedPrimeId,
    this.createdAt = '',
    this.decidedAt,
  });

  final int registrationId;
  final int userId;
  final String userName;
  final String? userEmail;
  final String? userPhone;
  final bool otpVerified;
  final String stage;
  final String status;
  final int? schoolId;
  final String? requestedRole;
  final String? requestedSubRole;
  final String? reviewerNotes;
  final int? approvedPrimeId;
  final String createdAt;
  final String? decidedAt;

  bool get isPendingApproval =>
      stage == 'school_role_selected' || status == 'pending_approval';

  factory RegistrationQueueItem.fromJson(
    Map<String, dynamic> json,
  ) => RegistrationQueueItem(
    registrationId: _readInt(json['registration_id']),
    userId: _readInt(json['user_id']),
    userName:
        (json['user_name'] as String?) ??
        (json['name'] as String?) ??
        'Applicant',
    userEmail: (json['user_email'] as String?) ?? (json['email'] as String?),
    userPhone: (json['user_phone'] as String?) ?? (json['phone'] as String?),
    otpVerified: _readBool(json['otp_verified']),
    stage: (json['stage'] as String?) ?? 'school_role_selected',
    status: (json['status'] as String?) ?? 'pending_approval',
    schoolId: _readNullableInt(json['school_id']),
    requestedRole: json['requested_role'] as String?,
    requestedSubRole: json['requested_sub_role'] as String?,
    reviewerNotes: json['reviewer_notes'] as String?,
    approvedPrimeId: _readNullableInt(json['approved_prime_id']),
    createdAt: (json['created_at'] as String?) ?? '',
    decidedAt: json['decided_at'] as String?,
  );
}

final class AdminSchoolSummary {
  const AdminSchoolSummary({
    required this.schoolId,
    required this.guestSchoolId,
    required this.title,
    required this.abb,
    required this.schoolActive,
    this.address,
    this.phone,
    this.website,
    required this.studentCount,
    required this.teacherCount,
    required this.staffCount,
    required this.documentCount,
    required this.pendingRegistrations,
  });

  final int schoolId;
  final int guestSchoolId;
  final String title;
  final String abb;
  final bool schoolActive;
  final String? address;
  final String? phone;
  final String? website;
  final int studentCount;
  final int teacherCount;
  final int staffCount;
  final int documentCount;
  final int pendingRegistrations;

  factory AdminSchoolSummary.fromJson(Map<String, dynamic> json) =>
      AdminSchoolSummary(
        schoolId: _readInt(json['school_id']),
        guestSchoolId: _readInt(json['guest_school_id']),
        title: (json['title'] as String?) ?? 'School',
        abb: (json['abb'] as String?) ?? '',
        schoolActive: _readBool(json['school_active'] ?? true),
        address: json['address'] as String?,
        phone: json['phone'] as String?,
        website: json['website'] as String?,
        studentCount: _readInt(json['student_count']),
        teacherCount: _readInt(json['teacher_count']),
        staffCount: _readInt(json['staff_count']),
        documentCount: _readInt(json['document_count']),
        pendingRegistrations: _readInt(json['pending_registrations']),
      );
}

final class AdminSchoolsOverview {
  const AdminSchoolsOverview({
    required this.totalSchools,
    required this.totalStudents,
    required this.totalTeachers,
    required this.totalStaff,
    required this.totalDocuments,
    required this.totalPendingRegistrations,
    required this.schools,
  });

  final int totalSchools;
  final int totalStudents;
  final int totalTeachers;
  final int totalStaff;
  final int totalDocuments;
  final int totalPendingRegistrations;
  final List<AdminSchoolSummary> schools;

  factory AdminSchoolsOverview.fromJson(Map<String, dynamic> json) {
    final totals = json['totals'] as Map<String, dynamic>? ?? const {};
    final rawSchools = json['schools'] as List<dynamic>? ?? const [];
    final schools = <AdminSchoolSummary>[
      for (final item in rawSchools)
        if (item is Map<String, dynamic>) AdminSchoolSummary.fromJson(item),
    ];
    return AdminSchoolsOverview(
      totalSchools: _readInt(totals['schools'] ?? schools.length),
      totalStudents: _readInt(totals['students']),
      totalTeachers: _readInt(totals['teachers']),
      totalStaff: _readInt(totals['staff']),
      totalDocuments: _readInt(totals['documents']),
      totalPendingRegistrations: _readInt(totals['pending_registrations']),
      schools: schools,
    );
  }
}

// ---------------------------------------------------------------------------
// UDISE+ Onboarding Dropzone & APAAR Export
// ---------------------------------------------------------------------------

final class UdiseImportResult {
  const UdiseImportResult({
    required this.dryRun,
    this.batchId,
    this.sourceFilename = 'udise-roster.csv',
    required this.rowsParsed,
    required this.validRows,
    required this.invalidRows,
    required this.classesToCreate,
    required this.divisionsToCreate,
    required this.studentsToUpsert,
    required this.guardiansToUpsert,
    required this.checklistsToSeed,
    required this.classesCreated,
    required this.divisionsCreated,
    required this.studentsUpserted,
    required this.guardiansUpserted,
    required this.checklistsCreated,
    this.sampleRows = const <Map<String, dynamic>>[],
    this.errors = const <String>[],
  });

  final bool dryRun;
  final int? batchId;
  final String sourceFilename;
  final int rowsParsed;
  final int validRows;
  final int invalidRows;
  final int classesToCreate;
  final int divisionsToCreate;
  final int studentsToUpsert;
  final int guardiansToUpsert;
  final int checklistsToSeed;
  final int classesCreated;
  final int divisionsCreated;
  final int studentsUpserted;
  final int guardiansUpserted;
  final int checklistsCreated;
  final List<Map<String, dynamic>> sampleRows;
  final List<String> errors;

  factory UdiseImportResult.fromJson(Map<String, dynamic> json) {
    final rawSamples = json['sample_rows'] as List<dynamic>? ?? const [];
    final rawErrors = json['errors'] as List<dynamic>? ?? const [];
    return UdiseImportResult(
      dryRun: json['dry_run'] == null ? true : _readBool(json['dry_run']),
      batchId: _readNullableInt(json['batch_id']),
      sourceFilename:
          (json['source_filename'] as String?)?.trim() ?? 'udise-roster.csv',
      rowsParsed: _readInt(json['rows_parsed']),
      validRows: _readInt(json['valid_rows']),
      invalidRows: _readInt(json['invalid_rows']),
      classesToCreate: _readInt(json['classes_to_create']),
      divisionsToCreate: _readInt(json['divisions_to_create']),
      studentsToUpsert: _readInt(json['students_to_upsert']),
      guardiansToUpsert: _readInt(json['guardians_to_upsert']),
      checklistsToSeed: _readInt(json['checklists_to_seed']),
      classesCreated: _readInt(json['classes_created']),
      divisionsCreated: _readInt(json['divisions_created']),
      studentsUpserted: _readInt(json['students_upserted']),
      guardiansUpserted: _readInt(json['guardians_upserted']),
      checklistsCreated: _readInt(json['checklists_created']),
      sampleRows: <Map<String, dynamic>>[
        for (final row in rawSamples)
          if (row is Map<String, dynamic>) row,
      ],
      errors: <String>[for (final err in rawErrors) err.toString()],
    );
  }
}

final class ApaarExportResult {
  const ApaarExportResult({
    required this.csv,
    required this.filename,
    required this.studentCount,
    required this.apaarPopulatedCount,
    this.rows = const <Map<String, dynamic>>[],
  });

  final String csv;
  final String filename;
  final int studentCount;
  final int apaarPopulatedCount;
  final List<Map<String, dynamic>> rows;

  factory ApaarExportResult.fromJson(Map<String, dynamic> json) {
    final rawRows = json['rows'] as List<dynamic>? ?? const [];
    return ApaarExportResult(
      csv: (json['csv'] as String?) ?? '',
      filename: (json['filename'] as String?) ?? 'apaar-export.csv',
      studentCount: _readInt(json['student_count']),
      apaarPopulatedCount: _readInt(json['apaar_populated_count']),
      rows: <Map<String, dynamic>>[
        for (final row in rawRows)
          if (row is Map<String, dynamic>) row,
      ],
    );
  }
}
