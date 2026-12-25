import '../api/aya_api_client.dart';
import 'ops_api.dart';
import 'ops_models.dart';

/// REST/OpenAPI implementation of [OpsApi] backed by Wave B `/api/v1/*` endpoints.
final class HttpOpsApi implements OpsApi {
  HttpOpsApi(this._client);

  final AyaApiClient _client;

  @override
  Future<DashboardOverview> getDashboard() async {
    final res = await _client.getJson('/api/v1/dashboard');
    return DashboardOverview.fromJson(res);
  }

  @override
  Future<List<AttendanceDefaulter>> getAttendanceDefaulters({
    int? schoolClassId,
    int? studentId,
  }) async {
    final res = await _client.getJson(
      '/api/v1/attendance/defaulters',
      query: {
        if (schoolClassId != null) 'school_class_id': '$schoolClassId',
        if (studentId != null) 'student_id': '$studentId',
      },
    );
    final raw = res['defaulters'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) AttendanceDefaulter.fromJson(item),
    ];
  }

  @override
  Future<EmployeeAttendanceBundle> getEmployeeAttendance({
    String? date,
    String mode = 'daily',
  }) async {
    final res = await _client.getJson(
      '/api/v1/attendance/employees',
      query: {
        if (date != null && date.isNotEmpty) 'date': date,
        if (mode.isNotEmpty && mode != 'daily') 'mode': mode,
      },
    );
    return EmployeeAttendanceBundle.fromJson(res);
  }

  @override
  Future<EmployeeAttendanceRecord> recordEmployeeAttendance({
    required String date,
    required int present,
    required int absent,
    String? title,
    String mode = 'daily',
    int? hour,
    String? quickFill,
  }) async {
    final res = await _client.postJson('/api/v1/attendance/employees', {
      'date': date,
      'mode': mode,
      if (hour != null) 'hour': hour,
      'present': present,
      'absent': absent,
      if (quickFill != null && quickFill.trim().isNotEmpty)
        'quick_fill': quickFill.trim(),
      if (title != null && title.trim().isNotEmpty) 'title': title.trim(),
    });
    return EmployeeAttendanceRecord.fromJson(
      res['record'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<CurriculumTree> getCurriculumTree() async {
    final res = await _client.getJson('/api/v1/curriculum/tree');
    return CurriculumTree.fromJson(res);
  }

  @override
  Future<CurriculumNode> createCurriculumItem(
    CurriculumLevel level,
    Map<String, dynamic> body,
  ) async {
    final res = await _client.postJson(
      '/api/v1/curriculum/${level.wireValue}',
      body,
    );
    return CurriculumNode.fromJson(
      level,
      res['item'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<CurriculumNode> updateCurriculumItem(
    CurriculumLevel level,
    int itemId,
    Map<String, dynamic> body,
  ) async {
    final res = await _client.patchJson(
      '/api/v1/curriculum/${level.wireValue}/$itemId',
      body,
    );
    return CurriculumNode.fromJson(
      level,
      res['item'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<void> deleteCurriculumItem(CurriculumLevel level, int itemId) async {
    await _client.deleteJson('/api/v1/curriculum/${level.wireValue}/$itemId');
  }

  @override
  Future<SchoolStructure> getSchoolStructure(int schoolId) async {
    final res = await _client.getJson('/api/v1/schools/$schoolId/structure');
    return SchoolStructure.fromJson(res);
  }

  @override
  Future<StructureClass> createSchoolClass(
    int schoolId, {
    required String className,
    String? classAbb,
    int? courseYearId,
    String? description,
  }) async {
    final res = await _client.postJson('/api/v1/schools/$schoolId/classes', {
      'class_name': className.trim(),
      if (classAbb != null && classAbb.trim().isNotEmpty)
        'class_abb': classAbb.trim(),
      if (courseYearId != null) 'course_year_id': courseYearId,
      if (description != null && description.trim().isNotEmpty)
        'class_description': description.trim(),
    });
    final inner =
        res['class'] as Map<String, dynamic>? ??
        res['school_class'] as Map<String, dynamic>? ??
        res;
    return StructureClass.fromJson(inner);
  }

  @override
  Future<StructureClass> updateSchoolClass(
    int schoolId,
    int classId, {
    String? className,
    String? classAbb,
    String? description,
  }) async {
    final res = await _client
        .patchJson('/api/v1/schools/$schoolId/classes/$classId', {
          if (className != null && className.trim().isNotEmpty)
            'class_name': className.trim(),
          if (classAbb != null && classAbb.trim().isNotEmpty)
            'class_abb': classAbb.trim(),
          if (description != null) 'class_description': description.trim(),
        });
    final inner =
        res['class'] as Map<String, dynamic>? ??
        res['school_class'] as Map<String, dynamic>? ??
        res;
    return StructureClass.fromJson(inner);
  }

  @override
  Future<void> deleteSchoolClass(int schoolId, int classId) async {
    await _client.deleteJson('/api/v1/schools/$schoolId/classes/$classId');
  }

  @override
  Future<StructureDivision> createSchoolDivision(
    int schoolId, {
    required int schoolClassId,
    required String divName,
    String? divAbb,
    String? description,
  }) async {
    final res = await _client.postJson('/api/v1/schools/$schoolId/divisions', {
      'school_class_id': schoolClassId,
      'div_name': divName.trim(),
      if (divAbb != null && divAbb.trim().isNotEmpty) 'div_abb': divAbb.trim(),
      if (description != null && description.trim().isNotEmpty)
        'div_description': description.trim(),
    });
    return StructureDivision.fromJson(
      res['division'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<StructureDivision> updateSchoolDivision(
    int schoolId,
    int divisionId, {
    String? divName,
    String? divAbb,
    String? description,
  }) async {
    final res = await _client
        .patchJson('/api/v1/schools/$schoolId/divisions/$divisionId', {
          if (divName != null && divName.trim().isNotEmpty)
            'div_name': divName.trim(),
          if (divAbb != null && divAbb.trim().isNotEmpty)
            'div_abb': divAbb.trim(),
          if (description != null) 'div_description': description.trim(),
        });
    return StructureDivision.fromJson(
      res['division'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<void> deleteSchoolDivision(int schoolId, int divisionId) async {
    await _client.deleteJson('/api/v1/schools/$schoolId/divisions/$divisionId');
  }

  @override
  Future<List<DivisionMonitorItem>> listDivisionMonitors(
    int schoolId, {
    int? schoolDivId,
  }) async {
    final res = await _client.getJson(
      '/api/v1/schools/$schoolId/monitors',
      query: {if (schoolDivId != null) 'school_div_id': '$schoolDivId'},
    );
    final raw = res['monitors'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) DivisionMonitorItem.fromJson(item),
    ];
  }

  @override
  Future<DivisionMonitorItem> createDivisionMonitor(
    int schoolId, {
    required int schoolDivId,
    required int studentId,
  }) async {
    final res = await _client.postJson('/api/v1/schools/$schoolId/monitors', {
      'school_div_id': schoolDivId,
      'student_id': studentId,
    });
    return DivisionMonitorItem.fromJson(
      res['monitor'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<DivisionMonitorItem> updateDivisionMonitor(
    int schoolId,
    int monitorId, {
    required int studentId,
  }) async {
    final res = await _client.patchJson(
      '/api/v1/schools/$schoolId/monitors/$monitorId',
      {'student_id': studentId},
    );
    return DivisionMonitorItem.fromJson(
      res['monitor'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<void> deleteDivisionMonitor(int schoolId, int monitorId) async {
    await _client.deleteJson('/api/v1/schools/$schoolId/monitors/$monitorId');
  }

  @override
  Future<ClassroomLocation> createClassroom(
    int schoolId, {
    required String title,
    String floor = '1',
    String? abb,
    String? description,
    int? schoolDivId,
    bool isOccupied = false,
  }) async {
    final res = await _client.postJson('/api/v1/schools/$schoolId/classrooms', {
      'title': title.trim(),
      'floor': floor.trim(),
      if (abb != null && abb.trim().isNotEmpty) 'abb': abb.trim(),
      if (description != null && description.trim().isNotEmpty)
        'description': description.trim(),
      if (schoolDivId != null) 'school_div_id': schoolDivId,
      'is_occupied': isOccupied,
    });
    return ClassroomLocation.fromJson(
      res['classroom'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<ClassroomLocation> updateClassroom(
    int schoolId,
    int classroomId, {
    String? title,
    String? floor,
    String? abb,
    String? description,
    bool? isOccupied,
  }) async {
    final res = await _client
        .patchJson('/api/v1/schools/$schoolId/classrooms/$classroomId', {
          if (title != null && title.trim().isNotEmpty) 'title': title.trim(),
          if (floor != null && floor.trim().isNotEmpty) 'floor': floor.trim(),
          if (abb != null && abb.trim().isNotEmpty) 'abb': abb.trim(),
          if (description != null) 'description': description.trim(),
          if (isOccupied != null) 'is_occupied': isOccupied,
        });
    return ClassroomLocation.fromJson(
      res['classroom'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<void> deleteClassroom(int schoolId, int classroomId) async {
    await _client.deleteJson(
      '/api/v1/schools/$schoolId/classrooms/$classroomId',
    );
  }

  @override
  Future<List<TeacherAllocationItem>> listTeacherAllocations(
    int schoolId,
  ) async {
    final res = await _client.getJson('/api/v1/schools/$schoolId/allocations');
    final raw = res['allocations'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) TeacherAllocationItem.fromJson(item),
    ];
  }

  @override
  Future<TeacherAllocationItem> createTeacherAllocation(
    int schoolId, {
    required String allocationType,
    required int schoolDivId,
    required int teacherId,
    int? subjectId,
  }) async {
    final res = await _client
        .postJson('/api/v1/schools/$schoolId/allocations', {
          'allocation_type': allocationType,
          'school_div_id': schoolDivId,
          'teacher_id': teacherId,
          if (subjectId != null) 'subject_id': subjectId,
        });
    return TeacherAllocationItem.fromJson(
      res['allocation'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<TeacherAllocationItem> updateTeacherAllocation(
    int schoolId,
    int allocationId, {
    required String allocationType,
    required int teacherId,
    int? subjectId,
  }) async {
    final res = await _client
        .patchJson('/api/v1/schools/$schoolId/allocations/$allocationId', {
          'allocation_type': allocationType,
          'teacher_id': teacherId,
          if (subjectId != null) 'subject_id': subjectId,
        });
    return TeacherAllocationItem.fromJson(
      res['allocation'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<void> deleteTeacherAllocation(
    int schoolId,
    int allocationId, {
    String allocationType = 'subject_teacher',
  }) async {
    await _client.deleteJson(
      '/api/v1/schools/$schoolId/allocations/$allocationId',
      query: {'allocation_type': allocationType},
    );
  }

  @override
  Future<List<SchoolUserDirectoryItem>> getSchoolUsers(
    int schoolId, {
    String? role,
  }) async {
    final res = await _client.getJson(
      '/api/v1/schools/$schoolId/users',
      query: {if (role != null && role.isNotEmpty) 'role': role},
    );
    final raw = res['users'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>)
          SchoolUserDirectoryItem.fromJson(item),
    ];
  }

  @override
  Future<SchoolUserDirectoryItem> createSchoolUser(
    int schoolId, {
    required String name,
    required String role,
    String? subRole,
    String? email,
    String? phone,
    String? jobTitle,
    int? schoolDivId,
    int? studentId,
  }) async {
    final res = await _client.postJson('/api/v1/schools/$schoolId/users', {
      'name': name.trim(),
      'role': role,
      if (subRole != null && subRole.trim().isNotEmpty)
        'sub_role': subRole.trim(),
      if (email != null && email.trim().isNotEmpty) 'email': email.trim(),
      if (phone != null && phone.trim().isNotEmpty) 'phone': phone.trim(),
      if (jobTitle != null && jobTitle.trim().isNotEmpty)
        'job_title': jobTitle.trim(),
      if (schoolDivId != null) 'school_div_id': schoolDivId,
      if (studentId != null) 'student_id': studentId,
    });
    return SchoolUserDirectoryItem.fromJson(
      res['user'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<SchoolUserDirectoryItem> updateSchoolUser(
    int schoolId,
    int primeId, {
    String? name,
    String? subRole,
    String? jobTitle,
    bool? userBlocked,
    String? userBlockedMessage,
  }) async {
    final res = await _client.patchJson(
      '/api/v1/schools/$schoolId/users/$primeId',
      {
        if (name != null && name.trim().isNotEmpty) 'name': name.trim(),
        if (subRole != null && subRole.trim().isNotEmpty)
          'sub_role': subRole.trim(),
        if (jobTitle != null) 'job_title': jobTitle.trim(),
        if (userBlocked != null) 'user_blocked': userBlocked,
        if (userBlockedMessage != null && userBlockedMessage.trim().isNotEmpty)
          'user_blocked_message': userBlockedMessage.trim(),
      },
    );
    return SchoolUserDirectoryItem.fromJson(
      res['user'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<GuardianLinkResult> linkGuardianToStudent(
    int schoolId, {
    required int guardianPrimeId,
    int? guardianId,
    required int studentId,
    String subRole = 'guardian_type_a',
  }) async {
    final res = await _client
        .postJson('/api/v1/schools/$schoolId/guardian-links', {
          'guardian_prime_id': guardianPrimeId,
          if (guardianId != null && guardianId > 0) 'guardian_id': guardianId,
          'student_id': studentId,
          'sub_role': subRole,
        });
    return GuardianLinkResult.fromJson(res);
  }

  @override
  Future<UdiseImportResult> importUdiseRoster({
    required int schoolId,
    required String csvText,
    String filename = 'udise-roster.csv',
    bool dryRun = true,
  }) async {
    final res = await _client
        .postJson('/api/v1/schools/$schoolId/imports/udise', {
          'csv_text': csvText,
          'filename':
              filename.trim().isEmpty ? 'udise-roster.csv' : filename.trim(),
          'dry_run': dryRun,
        });
    return UdiseImportResult.fromJson(res);
  }

  @override
  Future<ApaarExportResult> exportApaarCsv({required int schoolId}) async {
    final res = await _client.getJson('/api/v1/schools/$schoolId/apaar-export');
    return ApaarExportResult.fromJson(res);
  }

  @override
  Future<List<RegistrationQueueItem>> listRegistrations({
    String? stage,
    int? schoolId,
  }) async {
    final res = await _client.getJson(
      '/api/v1/registrations',
      query: {
        if (stage != null && stage.isNotEmpty) 'stage': stage,
        if (schoolId != null) 'school_id': '$schoolId',
      },
    );
    final raw = res['registrations'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) RegistrationQueueItem.fromJson(item),
    ];
  }

  @override
  Future<RegistrationQueueItem> decideRegistration(
    int registrationId, {
    required bool approve,
    String? reviewerNotes,
    int? schoolClassId,
    int? schoolDivId,
    int? linkedStudentId,
  }) async {
    final res = await _client
        .postJson('/api/v1/registrations/$registrationId/decide', {
          'decision': approve ? 'approve' : 'reject',
          if (reviewerNotes != null && reviewerNotes.trim().isNotEmpty)
            'reviewer_notes': reviewerNotes.trim(),
          if (schoolClassId != null) 'school_class_id': schoolClassId,
          if (schoolDivId != null) 'school_div_id': schoolDivId,
          if (linkedStudentId != null) 'linked_student_id': linkedStudentId,
        });
    return RegistrationQueueItem.fromJson(
      res['registration'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<AdminSchoolsOverview> listAdminSchools() async {
    final res = await _client.getJson('/api/v1/admin/schools');
    return AdminSchoolsOverview.fromJson(res);
  }

  @override
  Future<List<GuestSchool>> listGuestSchools() async {
    final res = await _client.getJson(
      '/api/v1/guest-schools',
      requireAuth: false,
    );
    final raw = res['guest_schools'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) GuestSchool.fromJson(item),
    ];
  }

  @override
  Future<GuestSchoolResultsBundle> getGuestSchoolResults(
    int guestSchoolId,
  ) async {
    final res = await _client.getJson(
      '/api/v1/guest-schools/$guestSchoolId/results',
      requireAuth: false,
    );
    return GuestSchoolResultsBundle.fromJson(res);
  }

  @override
  Future<List<FeeItem>> listFees() async {
    final res = await _client.getJson('/api/v1/fees');
    final raw = res['fees'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) FeeItem.fromJson(item),
    ];
  }

  @override
  Future<List<StudentFeeRecord>> listStudentFees({int? studentId}) async {
    final res = await _client.getJson(
      '/api/v1/fees/students',
      query: {if (studentId != null) 'student_id': '$studentId'},
    );
    final raw = res['fee_students'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) StudentFeeRecord.fromJson(item),
    ];
  }

  @override
  Future<StudentFeeRecord> collectFee({
    required int feeStudentId,
    required String collectedMethod,
    required double amountPaid,
    String? details,
  }) async {
    final res = await _client.postJson('/api/v1/fees/collect', {
      'fee_student_id': feeStudentId,
      'collected_method': collectedMethod,
      'amount_paid': amountPaid,
      if (details != null && details.trim().isNotEmpty)
        'details': details.trim(),
    });
    return StudentFeeRecord.fromJson(
      res['fee_student'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<CashflowReport> getCashflow({String? month}) async {
    final res = await _client.getJson(
      '/api/v1/finances/cashflow',
      query: {if (month != null && month.isNotEmpty) 'month': month},
    );
    return CashflowReport.fromJson(res);
  }

  @override
  Future<List<SalaryRecord>> listSalaries() async {
    final res = await _client.getJson('/api/v1/salaries');
    final raw = res['salaries'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) SalaryRecord.fromJson(item),
    ];
  }

  @override
  Future<ExamsBundle> listExams() async {
    final res = await _client.getJson('/api/v1/exams');
    return ExamsBundle.fromJson(res);
  }

  @override
  Future<ExamResultsBundle> getExamResults(int examId) async {
    final res = await _client.getJson('/api/v1/exams/$examId/results');
    return ExamResultsBundle.fromJson(res);
  }

  @override
  Future<List<ExamCoachGoal>> listExamCoachGoals({int? studentId}) async {
    final res = await _client.getJson(
      '/api/v1/exam-coach/goals',
      query: {if (studentId != null) 'student_id': '$studentId'},
    );
    final raw = res['goals'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) ExamCoachGoal.fromJson(item),
    ];
  }

  @override
  Future<ExamCoachGoal> upsertExamCoachGoal({
    int? studentId,
    required int subjectId,
    required int target,
    String? dateGoal,
  }) async {
    final res = await _client.postJson('/api/v1/exam-coach/goals', {
      if (studentId != null) 'student_id': studentId,
      'subject_id': subjectId,
      'target': target,
      if (dateGoal != null && dateGoal.isNotEmpty) 'date_goal': dateGoal,
    });
    return ExamCoachGoal.fromJson(res['goal'] as Map<String, dynamic>? ?? res);
  }

  @override
  Future<List<FeedbackItem>> listFeedback() async {
    final res = await _client.getJson('/api/v1/feedback');
    final raw = res['feedback'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) FeedbackItem.fromJson(item),
    ];
  }

  @override
  Future<FeedbackItem> submitFeedback({
    required int feedbackId,
    required bool understood,
    int? studentId,
  }) async {
    final res = await _client.postJson('/api/v1/feedback', {
      'feedback_id': feedbackId,
      'understood': understood,
      if (studentId != null) 'student_id': studentId,
    });
    final list = await listFeedback();
    for (final item in list) {
      if (item.feedbackId == feedbackId) return item;
    }
    return FeedbackItem.fromJson(res);
  }

  @override
  Future<List<FeedbackDoubtThread>> listFeedbackDoubts(int feedbackId) async {
    final res = await _client.getJson('/api/v1/feedback/$feedbackId/doubts');
    final raw = res['doubts'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) FeedbackDoubtThread.fromJson(item),
    ];
  }

  @override
  Future<FeedbackDoubtThread> createFeedbackDoubt(
    int feedbackId, {
    int? feedbackDoubtChatId,
    String? title,
    String? description,
    String? message,
  }) async {
    final res = await _client.postJson('/api/v1/feedback/$feedbackId/doubts', {
      if (feedbackDoubtChatId != null)
        'feedback_doubt_chat_id': feedbackDoubtChatId,
      if (title != null && title.trim().isNotEmpty) 'title': title.trim(),
      if (description != null && description.trim().isNotEmpty)
        'description': description.trim(),
      if (message != null && message.trim().isNotEmpty)
        'message': message.trim(),
    });
    return FeedbackDoubtThread.fromJson(
      res['doubt'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<List<AssignmentItem>> listAssignments() async {
    final res = await _client.getJson('/api/v1/assignments');
    final raw = res['assignments'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) AssignmentItem.fromJson(item),
    ];
  }

  @override
  Future<AssignmentItem> createAssignment({
    required int schoolDivId,
    required int subjectId,
    required String title,
    required String description,
    String? expiryDate,
    int maxGrade = 100,
    int passingGrade = 40,
  }) async {
    final res = await _client.postJson('/api/v1/assignments', {
      'school_div_id': schoolDivId,
      'subject_id': subjectId,
      'title': title.trim(),
      'description': description.trim(),
      if (expiryDate != null && expiryDate.isNotEmpty)
        'expiry_date': expiryDate,
      'max_grade': maxGrade,
      'passing_grade': passingGrade,
    });
    return AssignmentItem.fromJson(
      res['assignment'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<AssignmentSubmission> submitAssignment(
    int assignmentId, {
    required String submissionLink,
    int? studentId,
  }) async {
    final res = await _client
        .postJson('/api/v1/assignments/$assignmentId/submit', {
          'submission_link': submissionLink.trim(),
          if (studentId != null) 'student_id': studentId,
        });
    return AssignmentSubmission.fromJson(
      res['submission'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<List<LearningSessionItem>> listSessions() async {
    final res = await _client.getJson('/api/v1/sessions');
    final raw = res['sessions'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) LearningSessionItem.fromJson(item),
    ];
  }

  @override
  Future<LearningSessionItem> createSession({
    required int schoolDivId,
    required int subjectId,
    int? chapterId,
    required String title,
    required String description,
    String? sessionDate,
  }) async {
    final res = await _client.postJson('/api/v1/sessions', {
      'school_div_id': schoolDivId,
      'subject_id': subjectId,
      if (chapterId != null) 'chapter_id': chapterId,
      'title': title.trim(),
      'description': description.trim(),
      if (sessionDate != null && sessionDate.isNotEmpty)
        'session_date': sessionDate,
    });
    return LearningSessionItem.fromJson(
      res['session'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<List<LibraryItem>> listLibrary({String? type, String? query}) async {
    final res = await _client.getJson(
      '/api/v1/library',
      query: {
        if (type != null && type.isNotEmpty) 'type': type,
        if (query != null && query.trim().isNotEmpty) 'q': query.trim(),
      },
    );
    final raw = res['items'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) LibraryItem.fromJson(item),
    ];
  }

  @override
  Future<QuizzesBundle> listQuizzes() async {
    final res = await _client.getJson('/api/v1/quizzes');
    return QuizzesBundle.fromJson(res);
  }

  @override
  Future<QuizAttemptResult> attemptQuiz(
    int quizId, {
    required String selectedOption,
  }) async {
    final res = await _client.postJson('/api/v1/quizzes/$quizId/attempt', {
      'selected_option': selectedOption,
    });
    return QuizAttemptResult.fromJson(res);
  }

  @override
  Future<ConversationsBundle> listConversations() async {
    final res = await _client.getJson('/api/v1/conversations');
    return ConversationsBundle.fromJson(res);
  }

  @override
  Future<ConversationGame> createConversation({required String title}) async {
    final res = await _client.postJson('/api/v1/conversations', {
      'title': title.trim(),
    });
    return ConversationGame.fromJson(
      res['game'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<List<FlashcardItem>> listFlashcards() async {
    final res = await _client.getJson('/api/v1/review/flashcards');
    final raw = res['flashcards'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) FlashcardItem.fromJson(item),
    ];
  }

  @override
  Future<List<LessonPlanItem>> listLessonPlans() async {
    final res = await _client.getJson('/api/v1/lesson-plans');
    final raw = res['lesson_plans'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) LessonPlanItem.fromJson(item),
    ];
  }

  @override
  Future<List<AchievementItem>> listAchievements() async {
    final res = await _client.getJson('/api/v1/achievements');
    final raw = res['achievements'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) AchievementItem.fromJson(item),
    ];
  }

  @override
  Future<List<HolidayItem>> listHolidays() async {
    final res = await _client.getJson('/api/v1/holidays');
    final raw = res['holidays'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) HolidayItem.fromJson(item),
    ];
  }

  @override
  Future<HolidayItem> createHoliday({
    required String title,
    String description = '',
    required String fromDate,
    required String toDate,
    String holidayType = 'school',
    int? schoolClassId,
  }) async {
    final res = await _client.postJson('/api/v1/holidays', {
      'title': title.trim(),
      'description': description.trim(),
      'from_date': fromDate,
      'to_date': toDate,
      'holiday_type': holidayType,
      if (schoolClassId != null) 'school_class_id': schoolClassId,
    });
    return HolidayItem.fromJson(res['holiday'] as Map<String, dynamic>? ?? res);
  }

  @override
  Future<List<PrincipalRequestItem>> listRequests() async {
    final res = await _client.getJson('/api/v1/requests');
    final raw = res['requests'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) PrincipalRequestItem.fromJson(item),
    ];
  }

  @override
  Future<PrincipalRequestItem> createRequest({
    required String title,
    required String description,
  }) async {
    final res = await _client.postJson('/api/v1/requests', {
      'title': title.trim(),
      'description': description.trim(),
    });
    return PrincipalRequestItem.fromJson(
      res['request'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<PrincipalRequestItem> decideRequest(
    int requestId, {
    required bool approved,
    String? replyTitle,
    String? replyDescription,
  }) async {
    final res = await _client.postJson('/api/v1/requests/$requestId/decide', {
      'approved': approved,
      if (replyTitle != null && replyTitle.trim().isNotEmpty)
        'reply_title': replyTitle.trim(),
      if (replyDescription != null && replyDescription.trim().isNotEmpty)
        'reply_description': replyDescription.trim(),
    });
    return PrincipalRequestItem.fromJson(
      res['request'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<List<LeaveRequestItem>> listLeaves() async {
    final res = await _client.getJson('/api/v1/leaves');
    final raw = res['leaves'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) LeaveRequestItem.fromJson(item),
    ];
  }

  @override
  Future<LeaveRequestItem> createLeave({
    required String title,
    required String description,
    required String startDate,
    required String endDate,
  }) async {
    final res = await _client.postJson('/api/v1/leaves', {
      'title': title.trim(),
      'description': description.trim(),
      'start_date': startDate,
      'end_date': endDate,
    });
    return LeaveRequestItem.fromJson(
      res['leave'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<List<EnquiryItem>> listEnquiries() async {
    final res = await _client.getJson('/api/v1/enquiries');
    final raw = res['enquiries'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) EnquiryItem.fromJson(item),
    ];
  }

  @override
  Future<EnquiryItem> createEnquiry({
    required String title,
    required String description,
  }) async {
    final res = await _client.postJson('/api/v1/enquiries', {
      'title': title.trim(),
      'description': description.trim(),
    });
    return EnquiryItem.fromJson(res['enquiry'] as Map<String, dynamic>? ?? res);
  }

  @override
  Future<MedicalEmergenciesBundle> listMedicalEmergencies({
    int? studentId,
  }) async {
    final res = await _client.getJson(
      '/api/v1/medical-emergencies',
      query: {if (studentId != null) 'student_id': '$studentId'},
    );
    return MedicalEmergenciesBundle.fromJson(res);
  }

  @override
  Future<List<SupportTicketItem>> listSupportTickets() async {
    final res = await _client.getJson('/api/v1/support-tickets');
    final raw = res['tickets'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) SupportTicketItem.fromJson(item),
    ];
  }

  @override
  Future<SupportTicketItem> createSupportTicket({
    required String title,
    required String description,
    int urgencyLevel = 2,
  }) async {
    final res = await _client.postJson('/api/v1/support-tickets', {
      'title': title.trim(),
      'description': description.trim(),
      'urgency_level': urgencyLevel,
    });
    return SupportTicketItem.fromJson(
      res['ticket'] as Map<String, dynamic>? ?? res,
    );
  }

  @override
  Future<List<UserSettingItem>> getSettings() async {
    final res = await _client.getJson('/api/v1/settings');
    final raw = res['settings'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) UserSettingItem.fromJson(item),
    ];
  }

  @override
  Future<List<UserSettingItem>> updateSetting({
    int? settingId,
    String? typeId,
    required bool isOn,
  }) async {
    final res = await _client.patchJson('/api/v1/settings', {
      if (settingId != null) 'setting_id': settingId,
      if (typeId != null) 'type_id': typeId,
      'is_on': isOn,
    });
    final raw = res['settings'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) UserSettingItem.fromJson(item),
    ];
  }

  @override
  Future<SubscriptionBundle> getSubscription() async {
    final res = await _client.getJson('/api/v1/subscription');
    return SubscriptionBundle.fromJson(res);
  }
}
