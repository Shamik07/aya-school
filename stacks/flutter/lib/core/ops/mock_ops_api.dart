import '../api/api_exception.dart';
import '../auth/auth_api.dart';
import '../auth/mock_auth_api.dart';
import '../auth/session.dart';
import 'ops_api.dart';
import 'ops_models.dart';

/// Stateful dev/test mock aligned with `02_demo_wave_b.sql` and backend RBAC rules.
final class MockOpsApi implements OpsApi {
  MockOpsApi({required AuthApi authApi, this.latency = Duration.zero})
    : _authApi = authApi;

  final AuthApi _authApi;
  final Duration latency;

  final List<EmployeeAttendanceRecord> _empRecords = [
    const EmployeeAttendanceRecord(
      employeeAttendanceDailyId: 1,
      schoolId: 1,
      title: 'Staff Daily Roll',
      date: '2026-12-20',
      total: 2,
      present: 2,
      absent: 0,
      attendanceTaken: true,
    ),
  ];

  final List<EmployeeHourlyAttendanceRecord> _empHourlyRecords = [
    const EmployeeHourlyAttendanceRecord(
      employeeAttendanceHourlyId: 1,
      employeeAttendanceDailyId: 1,
      schoolId: 1,
      title: 'Morning Shift Check-In (H1)',
      date: '2026-12-20',
      timeStart: '08:00:00',
      timeEnd: '09:00:00',
      total: 2,
      present: 2,
      absent: 0,
      attendanceTaken: true,
    ),
  ];

  final List<Map<String, dynamic>> _curriculumStreams = [
    {
      'stream_id': 1,
      'title': 'K-12 General Education',
      'abbreviation': 'K12',
      'description': 'Foundational through senior secondary curriculum.',
      'courses': <Map<String, dynamic>>[
        {
          'course_id': 1,
          'stream_id': 1,
          'title': 'Primary School Programme',
          'abbreviation': 'PRM',
          'description': 'Grades 1 through 5 core foundation.',
          'years': <Map<String, dynamic>>[
            {
              'course_year_id': 1,
              'course_id': 1,
              'title': 'Year 5 Foundation',
              'abbreviation': 'YR5',
              'description': 'Upper primary core academic year.',
              'sems': <Map<String, dynamic>>[
                {
                  'course_sem_id': 1,
                  'course_year_id': 1,
                  'title': 'Term 1',
                  'abbreviation': 'T1',
                  'description': 'First academic term.',
                  'units': <Map<String, dynamic>>[
                    {
                      'course_unit_id': 1,
                      'course_sem_id': 1,
                      'title': 'Unit 1: Numbers & Reasoning',
                      'abbreviation': 'U1',
                      'description': 'Arithmetic & number sense.',
                      'subjects': <Map<String, dynamic>>[
                        {
                          'subject_id': 1,
                          'course_id': 1,
                          'course_year_id': 1,
                          'course_sem_id': 1,
                          'course_unit_id': 1,
                          'title': 'Mathematics',
                          'abbreviation': 'MTH',
                          'description': 'Fractions, decimals & geometry.',
                          'is_optional': false,
                          'chapters': <Map<String, dynamic>>[
                            {
                              'chapter_id': 1,
                              'subject_id': 1,
                              'title': 'Fractions & Decimals',
                              'description': 'Equivalent fractions & grids.',
                              'position': 1,
                            },
                          ],
                        },
                      ],
                    },
                  ],
                },
              ],
            },
          ],
        },
      ],
    },
  ];

  late final Map<int, List<StructureClass>> _classesBySchool = {
    1: [
      const StructureClass(
        schoolClassId: 1,
        className: 'Grade 5',
        classAbb: 'G5',
        divisions: [
          StructureDivision(
            schoolDivId: 1,
            divName: '5-A',
            divAbb: '5A',
            classTeacherId: 3001,
            classTeacherName: 'Kabir Sharma',
            subjectTeachers: [
              StructureSubjectTeacher(
                subjectId: 1,
                subjectTitle: 'Mathematics',
                teacherId: 3001,
                teacherName: 'Kabir Sharma',
              ),
            ],
          ),
        ],
      ),
    ],
    2: [
      const StructureClass(
        schoolClassId: 2,
        className: 'Grade 6',
        classAbb: 'G6',
        divisions: [
          StructureDivision(
            schoolDivId: 2,
            divName: '6-A',
            divAbb: '6A',
            classTeacherId: 3002,
            classTeacherName: 'Ananya Rao',
            subjectTeachers: [
              StructureSubjectTeacher(
                subjectId: 2,
                subjectTitle: 'Science',
                teacherId: 3002,
                teacherName: 'Ananya Rao',
              ),
            ],
          ),
        ],
      ),
    ],
  };

  late final Map<int, List<ClassroomLocation>> _classroomsBySchool = {
    1: [
      const ClassroomLocation(
        classRoomLocationId: 1,
        title: 'Room 101 - Math Wing',
        description: 'Grade 5-A Homeroom',
        floor: '1',
        abb: '101',
        isOccupied: true,
      ),
    ],
    2: [
      const ClassroomLocation(
        classRoomLocationId: 2,
        title: 'Lab 201 - Riverbend',
        description: 'Grade 6-A Science Room',
        floor: '2',
        abb: '201',
        isOccupied: false,
      ),
    ],
  };

  late final Map<int, List<DivisionMonitorItem>> _monitorsBySchool = {
    1: [
      const DivisionMonitorItem(
        divisionMonitorId: 1,
        schoolId: 1,
        schoolClassId: 1,
        schoolDivId: 1,
        divName: '5-A',
        studentId: 1001,
        studentName: 'Asha Patel',
      ),
    ],
    2: [],
  };

  late final Map<int, List<TeacherAllocationItem>> _allocationsBySchool = {
    1: [
      const TeacherAllocationItem(
        allocationId: 1,
        allocationType: 'class_teacher',
        schoolClassId: 1,
        schoolDivId: 1,
        divName: '5-A',
        teacherId: 3001,
        teacherName: 'Kabir Sharma',
      ),
      const TeacherAllocationItem(
        allocationId: 2,
        allocationType: 'subject_teacher',
        schoolClassId: 1,
        schoolDivId: 1,
        divName: '5-A',
        teacherId: 3001,
        teacherName: 'Kabir Sharma',
        subjectId: 1,
        subjectTitle: 'Mathematics',
      ),
    ],
    2: [
      const TeacherAllocationItem(
        allocationId: 3,
        allocationType: 'class_teacher',
        schoolClassId: 2,
        schoolDivId: 2,
        divName: '6-A',
        teacherId: 3002,
        teacherName: 'Ananya Rao',
      ),
    ],
  };

  late final Map<int, List<SchoolUserDirectoryItem>> _usersBySchool = {
    1: [
      const SchoolUserDirectoryItem(
        primeId: 100,
        accountId: 1003,
        role: 'junior_kids',
        subRole: 'junior_kids',
        fullName: 'Aarav Patel',
        abb: 'AAP',
        email: 'junior.aarav@aya.example.test',
        schoolClassId: 1,
        schoolDivId: 1,
        rollNumber: 3,
      ),
      const SchoolUserDirectoryItem(
        primeId: 101,
        accountId: 1001,
        role: 'student',
        subRole: 'student',
        fullName: 'Asha Patel',
        abb: 'AP',
        email: 'student.asha@aya.example.test',
        schoolClassId: 1,
        schoolDivId: 1,
        rollNumber: 1,
      ),
      const SchoolUserDirectoryItem(
        primeId: 102,
        accountId: 1002,
        role: 'student',
        subRole: 'student',
        fullName: 'Rohan Patel',
        abb: 'RP',
        email: 'student.rohan@aya.example.test',
        schoolClassId: 1,
        schoolDivId: 1,
        rollNumber: 2,
      ),
      const SchoolUserDirectoryItem(
        primeId: 103,
        accountId: 2001,
        role: 'guardian',
        subRole: 'guardian_type_a',
        fullName: 'Meera Patel',
        abb: 'MP',
        email: 'guardian.meera@aya.example.test',
        phone: '+910000000003',
        studentId: 1001,
      ),
      const SchoolUserDirectoryItem(
        primeId: 104,
        accountId: 3001,
        role: 'teacher',
        subRole: 'teacher_type_a',
        fullName: 'Kabir Sharma',
        abb: 'KS',
        email: 'teacher.kabir@aya.example.test',
        jobTitle: 'Mathematics Teacher',
      ),
      const SchoolUserDirectoryItem(
        primeId: 114,
        accountId: 3003,
        role: 'teacher',
        subRole: 'teacher_type_b',
        fullName: 'Riya Deshmukh',
        abb: 'RD',
        email: 'teacher.subject@aya.example.test',
        jobTitle: 'English Subject Teacher',
      ),
      const SchoolUserDirectoryItem(
        primeId: 121,
        accountId: 4001,
        role: 'staff',
        subRole: 'staff_type_a',
        departmentScope: 'admissions_office',
        fullName: 'Nikhil Joshi',
        abb: 'NJ',
        email: 'staff.registrar@aya.example.test',
        jobTitle: 'Admissions & Registrar Officer',
      ),
      const SchoolUserDirectoryItem(
        primeId: 122,
        accountId: 4002,
        role: 'staff',
        subRole: 'staff_type_b',
        departmentScope: 'hr_confidential',
        fullName: 'Pooja Menon',
        abb: 'PM',
        email: 'staff.hr@aya.example.test',
        jobTitle: 'HR Manager',
      ),
      const SchoolUserDirectoryItem(
        primeId: 123,
        accountId: 4003,
        role: 'staff',
        subRole: 'staff_type_c',
        departmentScope: 'accounts_finance',
        fullName: 'Suresh Iyer',
        abb: 'SI',
        email: 'staff.accounts@aya.example.test',
        jobTitle: 'Senior Accountant',
      ),
      const SchoolUserDirectoryItem(
        primeId: 124,
        accountId: 4004,
        role: 'staff',
        subRole: 'staff_type_d',
        departmentScope: 'operations_compliance',
        fullName: 'Harish Shetty',
        abb: 'HS',
        email: 'staff.transport@aya.example.test',
        jobTitle: 'Transport & Fleet Officer',
      ),
      const SchoolUserDirectoryItem(
        primeId: 105,
        accountId: 6001,
        role: 'principal',
        subRole: 'principal',
        fullName: 'Dr. Asha Nair',
        abb: 'AN',
        email: 'principal.nair@aya.example.test',
        jobTitle: 'Campus Principal',
      ),
      const SchoolUserDirectoryItem(
        primeId: 106,
        accountId: 5001,
        role: 'school_admin',
        subRole: 'school_admin',
        fullName: 'Dev Mehta',
        abb: 'DVM',
        email: 'admin.dev@aya.example.test',
        jobTitle: 'Platform Operations Admin',
      ),
      const SchoolUserDirectoryItem(
        primeId: 131,
        accountId: 7001,
        role: 'trustee',
        subRole: 'trustee',
        fullName: 'Rajesh Kulkarni',
        abb: 'RK',
        email: 'trustee.kulkarni@aya.example.test',
        jobTitle: 'Board Trustee',
      ),
      const SchoolUserDirectoryItem(
        primeId: 132,
        accountId: 8001,
        role: 'ex_student',
        subRole: 'ex_student',
        fullName: 'Sana Qureshi',
        abb: 'SQ',
        email: 'alumni.sana@aya.example.test',
        jobTitle: 'Class of 2024 Alumni',
      ),
    ],
    2: [
      const SchoolUserDirectoryItem(
        primeId: 201,
        accountId: 2001,
        role: 'student',
        subRole: 'student',
        fullName: 'Vikram Rao',
        abb: 'VR',
        schoolClassId: 2,
        schoolDivId: 2,
        rollNumber: 1,
      ),
      const SchoolUserDirectoryItem(
        primeId: 202,
        accountId: 3002,
        role: 'teacher',
        subRole: 'teacher_type_a',
        fullName: 'Ananya Rao',
        abb: 'AR',
        jobTitle: 'Science Lead Teacher',
      ),
    ],
  };

  final List<Map<String, dynamic>> _fallbackRegistrations = [
    {
      'registration_id': 901,
      'user_id': 901,
      'user_name': 'Neha Verma',
      'user_email': 'neha.parent@aya.example.test',
      'user_phone': '+910000000091',
      'otp_verified': true,
      'stage': 'school_role_selected',
      'status': 'pending_approval',
      'school_id': 1,
      'requested_role': 'guardian',
      'requested_sub_role': 'guardian_type_a',
      'created_at': '2026-12-20T08:00:00Z',
    },
  ];

  final List<StudentFeeRecord> _studentFees = [
    const StudentFeeRecord(
      feeStudentId: 1,
      feeId: 1,
      schoolId: 1,
      studentId: 1001,
      studentName: 'Asha Patel',
      rollNumber: 1,
      feeTitle: 'Term 1 Tuition Fee',
      totalDue: 6000,
      amountPaid: 6000,
      isPaid: true,
      collectedMethod: 'upi',
      details: 'Synthetic Receipt #ADA-1001',
      datePaid: '2026-01-05T10:00:00Z',
    ),
    const StudentFeeRecord(
      feeStudentId: 2,
      feeId: 1,
      schoolId: 1,
      studentId: 1002,
      studentName: 'Rohan Patel',
      rollNumber: 2,
      feeTitle: 'Term 1 Tuition Fee',
      totalDue: 6000,
      amountPaid: 0,
      isPaid: false,
    ),
    const StudentFeeRecord(
      feeStudentId: 3,
      feeId: 2,
      schoolId: 1,
      studentId: 1001,
      studentName: 'Asha Patel',
      rollNumber: 1,
      feeTitle: 'Grade 5-A Activity Kit',
      totalDue: 850,
      amountPaid: 0,
      isPaid: false,
    ),
  ];

  final List<ExamCoachGoal> _goals = [
    const ExamCoachGoal(
      studentGoalId: 1,
      studentId: 1001,
      studentName: 'Asha Patel',
      subjectId: 1,
      subjectTitle: 'Mathematics',
      target: 92,
      predicted: 88,
      studentLevel: 4,
      studentAverage: 88,
      dateGoal: '2027-02-01T00:00:00Z',
    ),
  ];

  final List<FeedbackItem> _feedback = [
    const FeedbackItem(
      feedbackId: 1,
      schoolId: 1,
      schoolClassId: 1,
      schoolDivId: 1,
      divName: '5-A',
      subjectId: 1,
      subjectTitle: 'Mathematics',
      sessionId: 1,
      sessionTitle: 'Equivalent Fractions',
      teacherId: 3001,
      teacherName: 'Kabir Sharma',
      isLive: true,
      isExpired: false,
      feedbackDate: '2026-12-20',
      hasVoted: false,
      results: FeedbackResults(
        maxValidVotes: 2,
        validYes: 1,
        validNo: 0,
        totalVotes: 1,
        totalYes: 1,
        totalNo: 0,
      ),
    ),
  ];

  final List<FeedbackDoubtThread> _doubts = [
    const FeedbackDoubtThread(
      feedbackDoubtChatId: 1,
      feedbackId: 1,
      title: 'Fraction simplification step',
      description: 'Should we always divide by the HCF?',
      lastMessage: 'Yes, dividing numerator and denominator by HCF works.',
      totalMessageCount: 2,
      isClosed: false,
      messages: [
        FeedbackDoubtMessage(
          messageId: 1,
          message: 'Should we always divide by the HCF?',
          messageType: 'text',
          senderPrimeId: 101,
          senderRole: 'student',
          senderName: 'Asha Patel',
        ),
        FeedbackDoubtMessage(
          messageId: 2,
          message: 'Yes, dividing numerator and denominator by HCF works.',
          messageType: 'text',
          senderPrimeId: 104,
          senderRole: 'teacher',
          senderName: 'Kabir Sharma',
        ),
      ],
    ),
  ];

  final List<AssignmentItem> _assignments = [
    const AssignmentItem(
      assignmentId: 1,
      schoolId: 1,
      schoolClassId: 1,
      schoolDivId: 1,
      divName: '5-A',
      subjectId: 1,
      subjectTitle: 'Mathematics',
      title: 'Fractions Worksheet A',
      description: 'Solve exercises 1 to 10 on equivalent fractions.',
      maxGrade: 100,
      passingGrade: 40,
      isClosed: false,
      expiryDate: '2027-01-15T00:00:00Z',
    ),
  ];

  final List<LearningSessionItem> _sessions = [
    const LearningSessionItem(
      sessionId: 1,
      schoolId: 1,
      schoolDivId: 1,
      divName: '5-A',
      subjectId: 1,
      subjectTitle: 'Mathematics',
      chapterId: 1,
      chapterTitle: 'Fractions & Decimals',
      sessionDate: '2026-12-20',
      sessionNumber: 1,
      title: 'Equivalent Fractions',
      description: 'Visualizing fractions with number lines and area grids.',
    ),
  ];

  final List<ConversationGame> _conversations = [
    const ConversationGame(
      conversationGameId: 1,
      schoolId: 1,
      title: 'Math Vocabulary Warmup',
      isClosed: false,
      players: [
        ConversationPlayer(
          conversationPlayerId: 1,
          primeId: 104,
          role: 'teacher',
          fullName: 'Kabir Sharma',
          points: 20,
          isCreator: true,
        ),
      ],
    ),
  ];

  final List<HolidayItem> _holidays = [
    const HolidayItem(
      holidayId: 1,
      schoolId: 1,
      title: 'Winter Break',
      description: 'Annual winter recess for students and staff.',
      fromDate: '2026-12-24',
      toDate: '2027-01-03',
      holidayType: 'school',
      numberOfDays: 11,
    ),
  ];

  final List<PrincipalRequestItem> _requests = [
    const PrincipalRequestItem(
      requestPrincipalId: 1,
      schoolId: 1,
      title: 'Geometry Kit Replenishment',
      description: 'Requesting 15 geometry sets for Grade 5-A.',
      status: 'pending',
      isReplied: false,
      requesterPrimeId: 104,
      requesterName: 'Kabir Sharma',
      requesterRole: 'teacher',
    ),
  ];

  final List<LeaveRequestItem> _leaves = [
    const LeaveRequestItem(
      leaveId: 1,
      leaveKind: 'student',
      title: 'Family Travel',
      description: 'Out of town for two days.',
      startDate: '2027-01-10',
      endDate: '2027-01-11',
      status: 'pending',
      requesterPrimeId: 103,
      requesterName: 'Meera Patel',
      requesterRole: 'guardian',
    ),
  ];

  final List<EnquiryItem> _enquiries = [
    const EnquiryItem(
      enquiryId: 1,
      schoolId: 1,
      title: 'Science Fair Registration',
      description: 'Can parents attend the afternoon showcase?',
      accountType: 'guardian',
      isClosed: false,
      lastMessage: 'Yes, visitors are welcome from 2:00 PM.',
      totalMessageCount: 2,
    ),
  ];

  final List<SupportTicketItem> _tickets = [
    const SupportTicketItem(
      ticketId: 1,
      schoolId: 1,
      title: 'DMS Archive Export',
      description: 'Verify weekly document backup completion.',
      urgencyLevel: 2,
      isClosed: false,
      lastMessage: 'Scheduled nightly at 02:00 UTC.',
      totalMessageCount: 1,
    ),
  ];

  List<UserSettingItem> _settings = [
    const UserSettingItem(
      settingId: 1,
      title: 'Notice Push Alerts',
      type: 'Notifications',
      typeId: 'notice_push',
      isOn: true,
    ),
    const UserSettingItem(
      settingId: 2,
      title: 'Attendance Reminders',
      type: 'Notifications',
      typeId: 'attendance_alerts',
      isOn: true,
    ),
  ];

  int _nextId = 100;

  Session _requireSession() {
    final s = _authApi.currentSession;
    if (s == null || !s.activeContext.hasSchool) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_school_access',
        message: 'Active school context required.',
      );
    }
    return s;
  }

  @override
  Future<DashboardOverview> getDashboard() async {
    await _wait();
    final session = _requireSession();
    final sid = session.activeContext.schoolId ?? 1;
    return DashboardOverview(
      schoolId: sid,
      schoolName: session.activeSchoolName,
      schoolAbb: sid == 2 ? 'RTS' : 'ADA',
      role: session.activeContext.role.wireValue,
      activeStudentId: session.activeContext.studentId,
      date: '2026-12-22',
      kpis: DashboardKpis(
        studentsTotal: session.activeContext.schoolId == 2 ? 42 : 324,
        attendanceTodayPresent: session.activeContext.schoolId == 2 ? 40 : 312,
        attendanceTodayTotal: session.activeContext.schoolId == 2 ? 42 : 324,
        activeNotices: 4,
        timetablePeriodsToday: 6,
        pendingAssignments: _assignments.length,
        pendingFeesCount: _studentFees.where((f) => !f.isPaid).length,
        pendingFeesAmount: _studentFees
            .where((f) => !f.isPaid)
            .fold(0.0, (sum, f) => sum + f.balanceDue),
        pendingRequests: _requests.where((r) => !r.isReplied).length,
        upcomingHolidays: _holidays.length,
      ),
      recentNotices: const [
        DashboardNoticeSummary(
          notifyId: 1,
          title: 'Annual Sports Day practice starts Thursday',
          targetType: 'school',
          createdAt: '2026-12-21T09:00:00Z',
        ),
        DashboardNoticeSummary(
          notifyId: 2,
          title: 'Grade 5 parent-teacher meeting on Saturday',
          targetType: 'class',
          createdAt: '2026-12-20T11:30:00Z',
        ),
        DashboardNoticeSummary(
          notifyId: 3,
          title: 'Bus Route 3 arrives 10 minutes early this week',
          targetType: 'school',
          createdAt: '2026-12-19T14:15:00Z',
        ),
        DashboardNoticeSummary(
          notifyId: 4,
          title: 'Welcome to Aya Demo Academy',
          targetType: 'school',
          createdAt: '2026-12-15T08:00:00Z',
        ),
      ],
      recentAssignments: [
        for (final a in _assignments)
          DashboardAssignmentSummary(
            assignmentId: a.assignmentId,
            title: a.title,
            schoolDivId: a.schoolDivId,
            expiryDate: a.expiryDate ?? '',
          ),
      ],
    );
  }

  @override
  Future<List<AttendanceDefaulter>> getAttendanceDefaulters({
    int? schoolClassId,
    int? studentId,
  }) async {
    await _wait();
    _requireSession();
    return const [
      AttendanceDefaulter(
        defaultersListStudentId: 1,
        defaultersListId: 1,
        studentId: 1002,
        studentName: 'Rohan Patel',
        rollNumber: 2,
        schoolClassId: 1,
        className: 'Grade 5',
        isSubject: false,
        totalLectures: 24,
        lecturesAttended: 15,
        attendancePercentage: 62.5,
        isFinal: true,
      ),
    ];
  }

  @override
  Future<EmployeeAttendanceBundle> getEmployeeAttendance({
    String? date,
    String mode = 'daily',
  }) async {
    await _wait();
    final session = _requireSession();
    final role = session.activeContext.role;
    final isHrStaff =
        role == AyaRole.staff &&
        session.activeContext.subRole == 'staff_type_b';
    if (!role.canWriteAcademic && role != AyaRole.trustee && !isHrStaff) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Staff attendance requires educator, HR, or admin role.',
      );
    }
    final sid = session.activeContext.schoolId ?? 1;
    return EmployeeAttendanceBundle(
      schoolId: sid,
      mode: mode,
      records: List.of(_empRecords),
      hourlyRecords: mode == 'hourly' ? List.of(_empHourlyRecords) : const [],
      employees: const [
        EmployeeSummary(
          employeeId: 1,
          employeeRegId: 'EMP-S1-001',
          primeId: 104,
          role: 'teacher',
          fullName: 'Kabir Sharma',
          shiftStartTime: '08:15:00',
          shiftEndTime: '15:00:00',
          hasHourlyAttendance: true,
        ),
        EmployeeSummary(
          employeeId: 2,
          employeeRegId: 'EMP-S1-002',
          primeId: 105,
          role: 'principal',
          fullName: 'Dr. Asha Nair',
          shiftStartTime: '08:00:00',
          shiftEndTime: '16:00:00',
          hasHourlyAttendance: true,
        ),
      ],
    );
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
    await _wait();
    final session = _requireSession();
    final role = session.activeContext.role;
    final isHrStaff =
        role == AyaRole.staff &&
        session.activeContext.subRole == 'staff_type_b';
    if (!role.isAdminOrPrincipal && !isHrStaff) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Admin or HR role required.',
      );
    }
    final sid = session.activeContext.schoolId ?? 1;
    var resolvedPresent = present;
    var resolvedAbsent = absent;
    if (quickFill != null && quickFill.trim().isNotEmpty) {
      final isAbsent = quickFill.toLowerCase().contains('absent');
      resolvedPresent = isAbsent ? 0 : 2;
      resolvedAbsent = isAbsent ? 2 : 0;
    }
    final recTitle =
        (title != null && title.trim().isNotEmpty)
            ? title.trim()
            : (mode == 'hourly'
                ? 'Staff Hourly Roll $date H${hour ?? 1}'
                : 'Staff Roll $date');
    final rec = EmployeeAttendanceRecord(
      employeeAttendanceDailyId: _nextId++,
      schoolId: sid,
      title: recTitle,
      date: date,
      total: resolvedPresent + resolvedAbsent,
      present: resolvedPresent,
      absent: resolvedAbsent,
      attendanceTaken: true,
    );
    if (mode == 'hourly') {
      final h = hour ?? 1;
      final startHour = (7 + h).clamp(0, 22).toString().padLeft(2, '0');
      final endHour = (8 + h).clamp(1, 23).toString().padLeft(2, '0');
      _empHourlyRecords.insert(
        0,
        EmployeeHourlyAttendanceRecord(
          employeeAttendanceHourlyId: _nextId++,
          employeeAttendanceDailyId: rec.employeeAttendanceDailyId,
          schoolId: sid,
          title: recTitle,
          date: date,
          timeStart: '$startHour:00:00',
          timeEnd: '$endHour:00:00',
          total: rec.total,
          present: rec.present,
          absent: rec.absent,
          attendanceTaken: true,
        ),
      );
    } else {
      _empRecords.insert(0, rec);
    }
    return rec;
  }

  @override
  Future<CurriculumTree> getCurriculumTree() async {
    await _wait();
    _requireSession();
    return CurriculumTree.fromJson({'streams': _curriculumStreams});
  }

  @override
  Future<CurriculumNode> createCurriculumItem(
    CurriculumLevel level,
    Map<String, dynamic> body,
  ) async {
    await _wait();
    _requireSession();
    final id = _nextId++;
    final title = (body['title'] as String?)?.trim() ?? level.singularLabel;
    final abb =
        ((body['abbreviation'] ?? body['abb']) as String?)?.trim() ?? '';
    final desc = (body['description'] as String?)?.trim();
    final created = <String, dynamic>{
      level.idKey: id,
      'id': id,
      'title': title,
      'abbreviation': abb,
      if (desc != null && desc.isNotEmpty) 'description': desc,
      if (body['stream_id'] != null) 'stream_id': body['stream_id'],
      if (body['course_id'] != null) 'course_id': body['course_id'],
      if (body['course_year_id'] != null)
        'course_year_id': body['course_year_id'],
      if (body['course_sem_id'] != null) 'course_sem_id': body['course_sem_id'],
      if (body['course_unit_id'] != null)
        'course_unit_id': body['course_unit_id'],
      if (body['subject_id'] != null) 'subject_id': body['subject_id'],
      if (body['is_optional'] != null) 'is_optional': body['is_optional'],
      if (body['position'] != null) 'position': body['position'],
      if (level.childLevel != null)
        level.childLevel!.wireValue: <Map<String, dynamic>>[],
    };
    _insertCurriculumMap(level, created);
    return CurriculumNode.fromJson(level, created);
  }

  @override
  Future<CurriculumNode> updateCurriculumItem(
    CurriculumLevel level,
    int itemId,
    Map<String, dynamic> body,
  ) async {
    await _wait();
    _requireSession();
    final found = _findCurriculumMap(level, itemId);
    if (found == null) {
      throw ApiException(
        statusCode: 404,
        code: 'not_found',
        message: '${level.singularLabel} #$itemId not found.',
      );
    }
    if (body['title'] is String &&
        (body['title'] as String).trim().isNotEmpty) {
      found['title'] = (body['title'] as String).trim();
    }
    final rawAbb = body['abbreviation'] ?? body['abb'];
    if (rawAbb is String) {
      found['abbreviation'] = rawAbb.trim();
    }
    if (body.containsKey('description')) {
      found['description'] = (body['description'] as String?)?.trim();
    }
    return CurriculumNode.fromJson(level, found);
  }

  @override
  Future<void> deleteCurriculumItem(CurriculumLevel level, int itemId) async {
    await _wait();
    _requireSession();
    _removeCurriculumMap(level, itemId);
  }

  void _insertCurriculumMap(CurriculumLevel level, Map<String, dynamic> item) {
    if (level == CurriculumLevel.streams) {
      _curriculumStreams.add(item);
      return;
    }
    final parentLevel =
        CurriculumLevel.values[CurriculumLevel.values.indexOf(level) - 1];
    final rawParentId =
        level == CurriculumLevel.subjects
            ? (item['course_unit_id'] ?? item['course_year_id'])
            : item[level.parentIdKey];
    final parentId = rawParentId is int ? rawParentId : 1;
    final parent =
        (level == CurriculumLevel.subjects && item['course_unit_id'] == null)
            ? (_firstCurriculumMapOfLevel(CurriculumLevel.units) ??
                _findCurriculumMap(parentLevel, parentId))
            : (_findCurriculumMap(parentLevel, parentId) ??
                _firstCurriculumMapOfLevel(parentLevel));
    if (parent != null) {
      final list =
          (parent[level.wireValue] as List<dynamic>?) ??
          <Map<String, dynamic>>[];
      list.add(item);
      parent[level.wireValue] = list;
    }
  }

  Map<String, dynamic>? _firstCurriculumMapOfLevel(CurriculumLevel target) {
    Map<String, dynamic>? search(CurriculumLevel current, List<dynamic> nodes) {
      for (final raw in nodes) {
        if (raw is! Map<String, dynamic>) continue;
        if (current == target) return raw;
        final next = current.childLevel;
        if (next != null) {
          final hit = search(
            next,
            raw[next.wireValue] as List<dynamic>? ?? const [],
          );
          if (hit != null) return hit;
        }
      }
      return null;
    }

    return search(CurriculumLevel.streams, _curriculumStreams);
  }

  Map<String, dynamic>? _findCurriculumMap(CurriculumLevel target, int id) {
    Map<String, dynamic>? search(CurriculumLevel current, List<dynamic> nodes) {
      for (final raw in nodes) {
        if (raw is! Map<String, dynamic>) continue;
        if (current == target && (raw[target.idKey] == id || raw['id'] == id)) {
          return raw;
        }
        final next = current.childLevel;
        if (next != null) {
          final hit = search(
            next,
            raw[next.wireValue] as List<dynamic>? ?? const [],
          );
          if (hit != null) return hit;
        }
      }
      return null;
    }

    return search(CurriculumLevel.streams, _curriculumStreams);
  }

  void _removeCurriculumMap(CurriculumLevel target, int id) {
    if (target == CurriculumLevel.streams) {
      _curriculumStreams.removeWhere(
        (s) => s['stream_id'] == id || s['id'] == id,
      );
      return;
    }
    void sweep(CurriculumLevel current, List<dynamic> nodes) {
      final next = current.childLevel;
      if (next == null) return;
      for (final raw in nodes) {
        if (raw is! Map<String, dynamic>) continue;
        final children = raw[next.wireValue] as List<dynamic>?;
        if (children == null) continue;
        if (next == target) {
          children.removeWhere(
            (c) =>
                c is Map<String, dynamic> &&
                (c[target.idKey] == id || c['id'] == id),
          );
        } else {
          sweep(next, children);
        }
      }
    }

    sweep(CurriculumLevel.streams, _curriculumStreams);
  }

  @override
  Future<SchoolStructure> getSchoolStructure(int schoolId) async {
    await _wait();
    _requireSession();
    return SchoolStructure(
      schoolId: schoolId,
      classes: List.of(_classesBySchool[schoolId] ?? const []),
      classrooms: List.of(_classroomsBySchool[schoolId] ?? const []),
    );
  }

  @override
  Future<StructureClass> createSchoolClass(
    int schoolId, {
    required String className,
    String? classAbb,
    int? courseYearId,
    String? description,
  }) async {
    await _wait();
    _requireSession();
    final created = StructureClass(
      schoolClassId: _nextId++,
      className: className.trim(),
      classAbb:
          (classAbb != null && classAbb.trim().isNotEmpty)
              ? classAbb.trim()
              : className
                  .trim()
                  .substring(
                    0,
                    className.trim().length >= 3 ? 3 : className.trim().length,
                  )
                  .toUpperCase(),
      divisions: const [],
    );
    _classesBySchool.putIfAbsent(schoolId, () => []).add(created);
    return created;
  }

  @override
  Future<StructureClass> updateSchoolClass(
    int schoolId,
    int classId, {
    String? className,
    String? classAbb,
    String? description,
  }) async {
    await _wait();
    _requireSession();
    final list = _classesBySchool.putIfAbsent(schoolId, () => []);
    final idx = list.indexWhere((c) => c.schoolClassId == classId);
    if (idx == -1) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Class not found.',
      );
    }
    final old = list[idx];
    final updated = StructureClass(
      schoolClassId: old.schoolClassId,
      className:
          (className != null && className.trim().isNotEmpty)
              ? className.trim()
              : old.className,
      classAbb:
          (classAbb != null && classAbb.trim().isNotEmpty)
              ? classAbb.trim()
              : old.classAbb,
      divisions: old.divisions,
    );
    list[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteSchoolClass(int schoolId, int classId) async {
    await _wait();
    _requireSession();
    _classesBySchool[schoolId]?.removeWhere((c) => c.schoolClassId == classId);
  }

  @override
  Future<StructureDivision> createSchoolDivision(
    int schoolId, {
    required int schoolClassId,
    required String divName,
    String? divAbb,
    String? description,
  }) async {
    await _wait();
    _requireSession();
    final list = _classesBySchool.putIfAbsent(schoolId, () => []);
    final idx = list.indexWhere((c) => c.schoolClassId == schoolClassId);
    final div = StructureDivision(
      schoolDivId: _nextId++,
      divName: divName.trim(),
      divAbb:
          (divAbb != null && divAbb.trim().isNotEmpty)
              ? divAbb.trim()
              : divName.trim(),
    );
    if (idx != -1) {
      final cls = list[idx];
      list[idx] = StructureClass(
        schoolClassId: cls.schoolClassId,
        className: cls.className,
        classAbb: cls.classAbb,
        divisions: [...cls.divisions, div],
      );
    }
    return div;
  }

  @override
  Future<StructureDivision> updateSchoolDivision(
    int schoolId,
    int divisionId, {
    String? divName,
    String? divAbb,
    String? description,
  }) async {
    await _wait();
    _requireSession();
    final list = _classesBySchool.putIfAbsent(schoolId, () => []);
    for (var i = 0; i < list.length; i++) {
      final cls = list[i];
      final dIdx = cls.divisions.indexWhere((d) => d.schoolDivId == divisionId);
      if (dIdx != -1) {
        final old = cls.divisions[dIdx];
        final updated = StructureDivision(
          schoolDivId: old.schoolDivId,
          divName:
              (divName != null && divName.trim().isNotEmpty)
                  ? divName.trim()
                  : old.divName,
          divAbb:
              (divAbb != null && divAbb.trim().isNotEmpty)
                  ? divAbb.trim()
                  : old.divAbb,
          classTeacherId: old.classTeacherId,
          classTeacherName: old.classTeacherName,
          subjectTeachers: old.subjectTeachers,
        );
        final divs = List<StructureDivision>.of(cls.divisions);
        divs[dIdx] = updated;
        list[i] = StructureClass(
          schoolClassId: cls.schoolClassId,
          className: cls.className,
          classAbb: cls.classAbb,
          divisions: divs,
        );
        return updated;
      }
    }
    throw const ApiException(
      statusCode: 404,
      code: 'not_found',
      message: 'Division not found.',
    );
  }

  @override
  Future<void> deleteSchoolDivision(int schoolId, int divisionId) async {
    await _wait();
    _requireSession();
    final list = _classesBySchool.putIfAbsent(schoolId, () => []);
    for (var i = 0; i < list.length; i++) {
      final cls = list[i];
      if (cls.divisions.any((d) => d.schoolDivId == divisionId)) {
        list[i] = StructureClass(
          schoolClassId: cls.schoolClassId,
          className: cls.className,
          classAbb: cls.classAbb,
          divisions:
              cls.divisions.where((d) => d.schoolDivId != divisionId).toList(),
        );
      }
    }
  }

  @override
  Future<List<DivisionMonitorItem>> listDivisionMonitors(
    int schoolId, {
    int? schoolDivId,
  }) async {
    await _wait();
    _requireSession();
    final list = _monitorsBySchool[schoolId] ?? const [];
    if (schoolDivId == null) return List.of(list);
    return list.where((m) => m.schoolDivId == schoolDivId).toList();
  }

  @override
  Future<DivisionMonitorItem> createDivisionMonitor(
    int schoolId, {
    required int schoolDivId,
    required int studentId,
  }) async {
    await _wait();
    _requireSession();
    final student =
        (_usersBySchool[schoolId] ?? const [])
            .where((u) => u.isStudentProfile && u.accountId == studentId)
            .firstOrNull;
    final item = DivisionMonitorItem(
      divisionMonitorId: _nextId++,
      schoolId: schoolId,
      schoolClassId: student?.schoolClassId ?? 1,
      schoolDivId: schoolDivId,
      divName: _divNameFor(schoolId, schoolDivId),
      studentId: studentId,
      studentName: student?.fullName ?? 'Student #$studentId',
    );
    _monitorsBySchool.putIfAbsent(schoolId, () => []).add(item);
    return item;
  }

  @override
  Future<DivisionMonitorItem> updateDivisionMonitor(
    int schoolId,
    int monitorId, {
    required int studentId,
  }) async {
    await _wait();
    _requireSession();
    final list = _monitorsBySchool.putIfAbsent(schoolId, () => []);
    final idx = list.indexWhere((m) => m.divisionMonitorId == monitorId);
    if (idx == -1) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Monitor not found.',
      );
    }
    final old = list[idx];
    final student =
        (_usersBySchool[schoolId] ?? const [])
            .where((u) => u.isStudentProfile && u.accountId == studentId)
            .firstOrNull;
    final updated = DivisionMonitorItem(
      divisionMonitorId: old.divisionMonitorId,
      schoolId: old.schoolId,
      schoolClassId: old.schoolClassId,
      schoolDivId: old.schoolDivId,
      divName: old.divName,
      studentId: studentId,
      studentName: student?.fullName ?? 'Student #$studentId',
    );
    list[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteDivisionMonitor(int schoolId, int monitorId) async {
    await _wait();
    _requireSession();
    _monitorsBySchool[schoolId]?.removeWhere(
      (m) => m.divisionMonitorId == monitorId,
    );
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
    await _wait();
    _requireSession();
    final room = ClassroomLocation(
      classRoomLocationId: _nextId++,
      title: title.trim(),
      description: description?.trim(),
      floor: floor.trim().isEmpty ? '1' : floor.trim(),
      abb: abb?.trim(),
      isOccupied: isOccupied || schoolDivId != null,
    );
    _classroomsBySchool.putIfAbsent(schoolId, () => []).add(room);
    return room;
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
    await _wait();
    _requireSession();
    final list = _classroomsBySchool.putIfAbsent(schoolId, () => []);
    final idx = list.indexWhere((r) => r.classRoomLocationId == classroomId);
    if (idx == -1) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Classroom not found.',
      );
    }
    final old = list[idx];
    final updated = ClassroomLocation(
      classRoomLocationId: old.classRoomLocationId,
      title:
          (title != null && title.trim().isNotEmpty) ? title.trim() : old.title,
      description: description ?? old.description,
      floor:
          (floor != null && floor.trim().isNotEmpty) ? floor.trim() : old.floor,
      abb: (abb != null && abb.trim().isNotEmpty) ? abb.trim() : old.abb,
      isOccupied: isOccupied ?? old.isOccupied,
    );
    list[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteClassroom(int schoolId, int classroomId) async {
    await _wait();
    _requireSession();
    _classroomsBySchool[schoolId]?.removeWhere(
      (r) => r.classRoomLocationId == classroomId,
    );
  }

  @override
  Future<List<TeacherAllocationItem>> listTeacherAllocations(
    int schoolId,
  ) async {
    await _wait();
    _requireSession();
    return List.of(_allocationsBySchool[schoolId] ?? const []);
  }

  @override
  Future<TeacherAllocationItem> createTeacherAllocation(
    int schoolId, {
    required String allocationType,
    required int schoolDivId,
    required int teacherId,
    int? subjectId,
  }) async {
    await _wait();
    _requireSession();
    final teacher =
        (_usersBySchool[schoolId] ?? const [])
            .where((u) => u.role == 'teacher' && u.accountId == teacherId)
            .firstOrNull;
    final subject =
        CurriculumTree.fromJson({
          'streams': _curriculumStreams,
        }).allSubjects.where((s) => s.id == subjectId).firstOrNull;
    final item = TeacherAllocationItem(
      allocationId: _nextId++,
      allocationType: allocationType,
      schoolClassId: 1,
      schoolDivId: schoolDivId,
      divName: _divNameFor(schoolId, schoolDivId),
      teacherId: teacherId,
      teacherName: teacher?.fullName ?? 'Teacher #$teacherId',
      subjectId: allocationType == 'class_teacher' ? null : (subjectId ?? 1),
      subjectTitle:
          allocationType == 'class_teacher'
              ? null
              : (subject?.title ?? 'Mathematics'),
    );
    _allocationsBySchool.putIfAbsent(schoolId, () => []).add(item);
    return item;
  }

  @override
  Future<TeacherAllocationItem> updateTeacherAllocation(
    int schoolId,
    int allocationId, {
    required String allocationType,
    required int teacherId,
    int? subjectId,
  }) async {
    await _wait();
    _requireSession();
    final list = _allocationsBySchool.putIfAbsent(schoolId, () => []);
    final idx = list.indexWhere((a) => a.allocationId == allocationId);
    if (idx == -1) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Allocation not found.',
      );
    }
    final old = list[idx];
    final teacher =
        (_usersBySchool[schoolId] ?? const [])
            .where((u) => u.role == 'teacher' && u.accountId == teacherId)
            .firstOrNull;
    final updated = TeacherAllocationItem(
      allocationId: old.allocationId,
      allocationType: allocationType,
      schoolClassId: old.schoolClassId,
      schoolDivId: old.schoolDivId,
      divName: old.divName,
      teacherId: teacherId,
      teacherName: teacher?.fullName ?? old.teacherName,
      subjectId: subjectId ?? old.subjectId,
      subjectTitle: old.subjectTitle,
    );
    list[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteTeacherAllocation(
    int schoolId,
    int allocationId, {
    String allocationType = 'subject_teacher',
  }) async {
    await _wait();
    _requireSession();
    _allocationsBySchool[schoolId]?.removeWhere(
      (a) => a.allocationId == allocationId,
    );
  }

  @override
  Future<List<SchoolUserDirectoryItem>> getSchoolUsers(
    int schoolId, {
    String? role,
  }) async {
    await _wait();
    final session = _requireSession();
    final activeRole = session.activeContext.role;
    if (!activeRole.canWriteAcademic &&
        activeRole != AyaRole.staff &&
        activeRole != AyaRole.trustee &&
        activeRole != AyaRole.juniorKids) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Directory access requires staff, educator, or admin role.',
      );
    }
    final all = List<SchoolUserDirectoryItem>.of(
      _usersBySchool[schoolId] ?? const <SchoolUserDirectoryItem>[],
    );
    if (role == null || role.isEmpty) return all;
    if (role.startsWith('staff_type_')) {
      return all.where((u) => u.subRole == role).toList();
    }
    if (role == 'student') {
      return all
          .where((u) => u.role == 'student' || u.role == 'junior_kids')
          .toList();
    }
    return all.where((u) => u.role == role).toList();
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
    await _wait();
    _requireSession();
    final resolvedSub =
        (subRole != null && subRole.trim().isNotEmpty) ? subRole.trim() : role;
    final item = SchoolUserDirectoryItem(
      primeId: _nextId++,
      accountId: _nextId++,
      role: role,
      subRole: resolvedSub,
      departmentScope:
          role == 'staff'
              ? switch (resolvedSub) {
                'staff_type_b' => 'hr_confidential',
                'staff_type_c' => 'accounts_finance',
                'staff_type_d' => 'operations_compliance',
                _ => 'admissions_office',
              }
              : null,
      fullName: name.trim(),
      email: email?.trim(),
      phone: phone?.trim(),
      jobTitle: jobTitle?.trim(),
      schoolClassId: (role == 'student' || role == 'junior_kids') ? 1 : null,
      schoolDivId:
          (role == 'student' || role == 'junior_kids')
              ? (schoolDivId ?? 1)
              : null,
      studentId: role == 'guardian' ? (studentId ?? 1001) : null,
    );
    _usersBySchool.putIfAbsent(schoolId, () => []).insert(0, item);
    return item;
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
    await _wait();
    _requireSession();
    final list = _usersBySchool.putIfAbsent(schoolId, () => []);
    final idx = list.indexWhere((u) => u.primeId == primeId);
    if (idx == -1) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'School user not found.',
      );
    }
    final old = list[idx];
    final nextSub =
        (subRole != null && subRole.trim().isNotEmpty)
            ? subRole.trim()
            : old.subRole;
    final updated = old.copyWith(
      fullName:
          (name != null && name.trim().isNotEmpty) ? name.trim() : old.fullName,
      subRole: nextSub,
      jobTitle: jobTitle ?? old.jobTitle,
      userBlocked: userBlocked ?? old.userBlocked,
    );
    list[idx] = updated;
    return updated;
  }

  @override
  Future<GuardianLinkResult> linkGuardianToStudent(
    int schoolId, {
    required int guardianPrimeId,
    int? guardianId,
    required int studentId,
    String subRole = 'guardian_type_a',
  }) async {
    await _wait();
    _requireSession();
    final list = _usersBySchool.putIfAbsent(schoolId, () => []);
    final gIdx = list.indexWhere((u) => u.primeId == guardianPrimeId);
    final student =
        list
            .where((u) => u.isStudentProfile && u.accountId == studentId)
            .firstOrNull;
    if (gIdx != -1) {
      list[gIdx] = list[gIdx].copyWith(studentId: studentId, subRole: subRole);
    }
    return GuardianLinkResult(
      guardianId: guardianId ?? (gIdx != -1 ? list[gIdx].accountId : _nextId++),
      guardianPrimeId: guardianPrimeId,
      studentId: studentId,
      studentName: student?.fullName ?? 'Student #$studentId',
      schoolId: schoolId,
      subRole: subRole,
    );
  }

  @override
  Future<UdiseImportResult> importUdiseRoster({
    required int schoolId,
    required String csvText,
    String filename = 'udise-roster.csv',
    bool dryRun = true,
  }) async {
    await _wait();
    _requireSession();
    final lines =
        csvText
            .split(RegExp(r'\r?\n'))
            .map((l) => l.trim())
            .where((l) => l.isNotEmpty)
            .toList();
    if (lines.length < 2) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'UDISE+ CSV must contain a header row and student rows.',
      );
    }

    final headers =
        lines.first.split(',').map((h) => h.trim().toLowerCase()).toList();
    int col(List<String> keys) {
      for (final k in keys) {
        final idx = headers.indexWhere((h) => h.contains(k));
        if (idx >= 0) return idx;
      }
      return -1;
    }

    final nameIdx = col(const ['student_name', 'name']);
    final classIdx = col(const ['class', 'grade']);
    final divIdx = col(const ['division', 'section', 'div']);
    final guardianIdx = col(const ['guardian', 'parent', 'father']);
    final phoneIdx = col(const ['phone', 'mobile']);
    final apaarIdx = col(const ['apaar']);
    final penIdx = col(const ['pen', 'udise']);

    final existingClasses = _classesBySchool.putIfAbsent(schoolId, () => []);
    final newClasses = <String>{};
    final newDivisions = <String>{};
    final sampleRows = <Map<String, dynamic>>[];
    final errors = <String>[];
    var validRows = 0;
    var guardiansCount = 0;
    var classesCreated = 0;
    var divisionsCreated = 0;
    var studentsUpserted = 0;
    var guardiansUpserted = 0;

    for (var i = 1; i < lines.length; i++) {
      final cols = lines[i].split(',').map((c) => c.trim()).toList();
      String pick(int idx) => (idx >= 0 && idx < cols.length) ? cols[idx] : '';
      final studentName = pick(nameIdx);
      final className = pick(classIdx).isEmpty ? 'Grade 5' : pick(classIdx);
      final divName = pick(divIdx).isEmpty ? 'A' : pick(divIdx);
      final guardianName = pick(guardianIdx);
      final phone = pick(phoneIdx);
      final apaar = pick(apaarIdx);
      final pen = pick(penIdx);

      if (studentName.isEmpty) {
        errors.add('Row ${i + 1}: Missing student name.');
        continue;
      }
      validRows += 1;
      if (guardianName.isNotEmpty) guardiansCount += 1;

      final existingCls =
          existingClasses
              .where(
                (c) => c.className.toLowerCase() == className.toLowerCase(),
              )
              .firstOrNull;
      if (existingCls == null) newClasses.add(className);
      final divKey = '$className::$divName';
      final existingDiv =
          existingCls?.divisions
              .where((d) => d.divName.toLowerCase() == divName.toLowerCase())
              .firstOrNull;
      if (existingDiv == null) newDivisions.add(divKey);

      if (sampleRows.length < 5) {
        sampleRows.add(<String, dynamic>{
          'student_name': studentName,
          'class_name': className,
          'division': divName,
          'guardian_name': guardianName,
          'apaar_id': apaar,
          'udise_pen': pen,
        });
      }

      if (!dryRun) {
        var targetCls =
            existingClasses
                .where(
                  (c) => c.className.toLowerCase() == className.toLowerCase(),
                )
                .firstOrNull;
        if (targetCls == null) {
          targetCls = StructureClass(
            schoolClassId: _nextId++,
            className: className,
            classAbb: className.replaceAll(RegExp(r'[^A-Za-z0-9]'), ''),
            divisions: const [],
          );
          existingClasses.add(targetCls);
          classesCreated += 1;
        }
        var targetDiv =
            targetCls.divisions
                .where((d) => d.divName.toLowerCase() == divName.toLowerCase())
                .firstOrNull;
        if (targetDiv == null) {
          targetDiv = StructureDivision(
            schoolDivId: _nextId++,
            divName: divName,
            divAbb: divName,
          );
          final clsIdx = existingClasses.indexOf(targetCls);
          existingClasses[clsIdx] = StructureClass(
            schoolClassId: targetCls.schoolClassId,
            className: targetCls.className,
            classAbb: targetCls.classAbb,
            divisions: [...targetCls.divisions, targetDiv],
          );
          divisionsCreated += 1;
        }
        final userList = _usersBySchool.putIfAbsent(schoolId, () => []);
        final studentAccountId = _nextId++;
        userList.insert(
          0,
          SchoolUserDirectoryItem(
            primeId: _nextId++,
            accountId: studentAccountId,
            role: 'student',
            subRole: 'student',
            fullName: studentName,
            schoolClassId: targetCls.schoolClassId,
            schoolDivId: targetDiv.schoolDivId,
            apaarId: apaar.isEmpty ? null : apaar,
            udisePen: pen.isEmpty ? null : pen,
          ),
        );
        studentsUpserted += 1;
        if (guardianName.isNotEmpty) {
          userList.insert(
            0,
            SchoolUserDirectoryItem(
              primeId: _nextId++,
              accountId: _nextId++,
              role: 'guardian',
              subRole: 'guardian_type_a',
              fullName: guardianName,
              phone: phone.isEmpty ? null : phone,
              studentId: studentAccountId,
            ),
          );
          guardiansUpserted += 1;
        }
      }
    }

    const checklists = 3;
    return UdiseImportResult(
      dryRun: dryRun,
      batchId: dryRun ? null : _nextId++,
      sourceFilename: filename,
      rowsParsed: validRows + errors.length,
      validRows: validRows,
      invalidRows: errors.length,
      classesToCreate: newClasses.length,
      divisionsToCreate: newDivisions.length,
      studentsToUpsert: validRows,
      guardiansToUpsert: guardiansCount,
      checklistsToSeed: checklists,
      classesCreated: dryRun ? 0 : classesCreated,
      divisionsCreated: dryRun ? 0 : divisionsCreated,
      studentsUpserted: dryRun ? 0 : studentsUpserted,
      guardiansUpserted: dryRun ? 0 : guardiansUpserted,
      checklistsCreated: dryRun ? 0 : checklists,
      sampleRows: sampleRows,
      errors: errors,
    );
  }

  @override
  Future<ApaarExportResult> exportApaarCsv({required int schoolId}) async {
    await _wait();
    _requireSession();
    final students =
        (_usersBySchool[schoolId] ?? const <SchoolUserDirectoryItem>[])
            .where((u) => u.isStudentProfile)
            .toList();
    final csv = StringBuffer(
      'student_id,full_name,class_id,division_id,apaar_id,udise_pen\n',
    );
    final rows = <Map<String, dynamic>>[];
    var populated = 0;
    for (final s in students) {
      final apaar =
          (s.apaarId != null && s.apaarId!.isNotEmpty)
              ? s.apaarId!
              : '91${(1000000000 + s.accountId).toString().substring(0, 10)}';
      final pen =
          (s.udisePen != null && s.udisePen!.isNotEmpty)
              ? s.udisePen!
              : '2725${s.accountId.toString().padLeft(7, '0')}';
      populated += 1;
      csv.writeln(
        '${s.accountId},"${s.fullName}",${s.schoolClassId ?? ''},${s.schoolDivId ?? ''},$apaar,$pen',
      );
      rows.add(<String, dynamic>{
        'student_id': s.accountId,
        'full_name': s.fullName,
        'apaar_id': apaar,
        'udise_pen': pen,
      });
    }
    return ApaarExportResult(
      csv: csv.toString(),
      filename: 'school-$schoolId-apaar-export.csv',
      studentCount: students.length,
      apaarPopulatedCount: populated,
      rows: rows,
    );
  }

  @override
  Future<List<RegistrationQueueItem>> listRegistrations({
    String? stage,
    int? schoolId,
  }) async {
    await _wait();
    final session = _requireSession();
    final targetSchool = schoolId ?? session.activeContext.schoolId ?? 1;
    final auth = _authApi;
    final records =
        auth is MockAuthApi ? auth.registrationRecords : _fallbackRegistrations;
    return [
      for (final raw in records)
        if ((raw['school_id'] == null || raw['school_id'] == targetSchool) &&
            (stage == null || stage.isEmpty || raw['stage'] == stage))
          RegistrationQueueItem.fromJson(raw),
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
    await _wait();
    final session = _requireSession();
    final auth = _authApi;
    final records =
        auth is MockAuthApi ? auth.registrationRecords : _fallbackRegistrations;
    final record = records.firstWhere(
      (r) => r['registration_id'] == registrationId,
      orElse:
          () =>
              throw const ApiException(
                statusCode: 404,
                code: 'not_found',
                message: 'Registration request not found.',
              ),
    );
    record['stage'] = approve ? 'approved' : 'rejected';
    record['status'] = approve ? 'approved' : 'rejected';
    record['reviewer_notes'] = reviewerNotes;
    record['decided_at'] = '2026-12-20T12:00:00Z';
    if (approve) {
      final targetSchool =
          (record['school_id'] as int?) ?? session.activeContext.schoolId ?? 1;
      final primeId = _nextId++;
      final accountId = _nextId++;
      record['approved_prime_id'] = primeId;
      final role = (record['requested_role'] as String?) ?? 'student';
      final subRole = (record['requested_sub_role'] as String?) ?? role;
      _usersBySchool
          .putIfAbsent(targetSchool, () => [])
          .insert(
            0,
            SchoolUserDirectoryItem(
              primeId: primeId,
              accountId: accountId,
              role: role,
              subRole: subRole,
              fullName: (record['user_name'] as String?) ?? 'Approved Member',
              email: record['user_email'] as String?,
              phone: record['user_phone'] as String?,
              schoolClassId: schoolClassId ?? 1,
              schoolDivId: schoolDivId ?? 1,
              studentId: linkedStudentId,
            ),
          );
      final auth = _authApi;
      if (auth is MockAuthApi) {
        auth.activateApprovedMockRegistration(record);
      }
    }
    return RegistrationQueueItem.fromJson(record);
  }

  @override
  Future<AdminSchoolsOverview> listAdminSchools() async {
    await _wait();
    final session = _requireSession();
    if (session.activeContext.role != AyaRole.mainAdmin) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Founder main_admin role required.',
      );
    }
    final school1Users = _usersBySchool[1] ?? const [];
    final school2Users = _usersBySchool[2] ?? const [];
    final s1Students = school1Users.where((u) => u.isStudentProfile).length;
    final s2Students = school2Users.where((u) => u.isStudentProfile).length;
    final s1Teachers = school1Users.where((u) => u.role == 'teacher').length;
    final s2Teachers = school2Users.where((u) => u.role == 'teacher').length;
    final s1Staff = school1Users.where((u) => u.role == 'staff').length;
    final s2Staff = school2Users.where((u) => u.role == 'staff').length;

    return AdminSchoolsOverview(
      totalSchools: 2,
      totalStudents: s1Students + s2Students,
      totalTeachers: s1Teachers + s2Teachers,
      totalStaff: s1Staff + s2Staff,
      totalDocuments: 8,
      totalPendingRegistrations: 1,
      schools: [
        AdminSchoolSummary(
          schoolId: 1,
          guestSchoolId: 1,
          title: 'Aya Demo Academy',
          abb: 'ADA',
          schoolActive: true,
          address: 'Demo Campus Road, Bengaluru',
          studentCount: s1Students,
          teacherCount: s1Teachers,
          staffCount: s1Staff,
          documentCount: 6,
          pendingRegistrations: 1,
        ),
        AdminSchoolSummary(
          schoolId: 2,
          guestSchoolId: 2,
          title: 'Aya Vidyavihar Campus',
          abb: 'RTS',
          schoolActive: true,
          address: 'Riverbend Tech Park, Pune',
          studentCount: s2Students,
          teacherCount: s2Teachers,
          staffCount: s2Staff,
          documentCount: 2,
          pendingRegistrations: 0,
        ),
      ],
    );
  }

  String _divNameFor(int schoolId, int schoolDivId) {
    for (final cls in _classesBySchool[schoolId] ?? const <StructureClass>[]) {
      for (final div in cls.divisions) {
        if (div.schoolDivId == schoolDivId) return div.divName;
      }
    }
    return '5-A';
  }

  @override
  Future<List<GuestSchool>> listGuestSchools() async {
    await _wait();
    return const [
      GuestSchool(
        guestSchoolId: 1,
        schoolId: 1,
        title: 'Aya Demo Academy',
        description: 'K-12 demonstration campus',
        abb: 'ADA',
        isPrime: true,
      ),
      GuestSchool(
        guestSchoolId: 2,
        schoolId: 2,
        title: 'Aya Vidyavihar Campus',
        description: 'Secondary STEM academy',
        abb: 'RTS',
        isPrime: true,
      ),
    ];
  }

  @override
  Future<GuestSchoolResultsBundle> getGuestSchoolResults(
    int guestSchoolId,
  ) async {
    await _wait();
    return GuestSchoolResultsBundle(
      guestSchool: GuestSchool(
        guestSchoolId: guestSchoolId,
        schoolId: guestSchoolId,
        title:
            guestSchoolId == 2 ? 'Aya Vidyavihar Campus' : 'Aya Demo Academy',
        description: 'Aggregate published board results',
        abb: guestSchoolId == 2 ? 'RTS' : 'ADA',
        isPrime: true,
      ),
      results: const [
        GuestSchoolResult(
          guestResultId: 1,
          title: 'Annual Academic Summary 2026',
          dateConducted: '2026-04-01T00:00:00Z',
          overallAverage: 85,
          overallFirst: 97,
          overallSecond: 95,
          overallThird: 93,
        ),
      ],
    );
  }

  @override
  Future<List<FeeItem>> listFees() async {
    await _wait();
    final session = _requireSession();
    return [
      FeeItem(
        feeId: 1,
        schoolId: session.activeContext.schoolId!,
        feeType: 'school',
        title: 'Term 1 Tuition Fee',
        description: 'Academic Term 1 tuition and lab fee.',
        hasLateFee: true,
        lateFee: 250,
        totalPreTax: 6000,
        taxRate: 0,
        taxAmount: 0,
        totalPostTax: 6000,
        isLive: true,
        isOverDue: false,
        isCompulsory: true,
      ),
      FeeItem(
        feeId: 2,
        schoolId: session.activeContext.schoolId!,
        feeType: 'division',
        title: 'Grade 5-A Activity Kit',
        description: 'Mathematics manipulatives and workbook pack.',
        hasLateFee: false,
        lateFee: 0,
        totalPreTax: 850,
        taxRate: 0,
        taxAmount: 0,
        totalPostTax: 850,
        isLive: true,
        isOverDue: false,
        isCompulsory: true,
      ),
    ];
  }

  @override
  Future<List<StudentFeeRecord>> listStudentFees({int? studentId}) async {
    await _wait();
    final session = _requireSession();
    final sid =
        studentId ??
        (session.activeContext.role.isStudentOrGuardian
            ? session.activeContext.studentId
            : null);
    if (sid != null) {
      return _studentFees.where((f) => f.studentId == sid).toList();
    }
    return List.of(_studentFees);
  }

  @override
  Future<StudentFeeRecord> collectFee({
    required int feeStudentId,
    required String collectedMethod,
    required double amountPaid,
    String? details,
  }) async {
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.isAdminOrPrincipal) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Admin role required to collect fees.',
      );
    }
    final idx = _studentFees.indexWhere((f) => f.feeStudentId == feeStudentId);
    final old = _studentFees[idx];
    final updated = StudentFeeRecord(
      feeStudentId: old.feeStudentId,
      feeId: old.feeId,
      schoolId: old.schoolId,
      studentId: old.studentId,
      studentName: old.studentName,
      rollNumber: old.rollNumber,
      feeTitle: old.feeTitle,
      totalDue: old.totalDue,
      amountPaid: amountPaid,
      isPaid: true,
      collectedMethod: collectedMethod,
      details: details,
      datePaid: DateTime.now().toUtc().toIso8601String(),
    );
    _studentFees[idx] = updated;
    return updated;
  }

  @override
  Future<CashflowReport> getCashflow({String? month}) async {
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.isAdminOrPrincipal) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Admin role required.',
      );
    }
    return CashflowReport(
      schoolId: session.activeContext.schoolId!,
      summary: const CashflowSummary(
        totalIncome: 12000,
        totalExpense: 4200,
        net: 7800,
      ),
      months: const [
        CashflowMonth(
          cashFlowMonthlyId: 1,
          month: '2026-12',
          income: 12000,
          expense: 4200,
          net: 7800,
        ),
      ],
      entries: const [
        CashflowEntry(
          cashFlowId: 1,
          cashFlowMonthlyId: 1,
          month: '2026-12',
          isIncome: true,
          title: 'Term 1 Tuition Fee - Asha Patel',
          type: 'student_fee',
          amount: 6000,
        ),
        CashflowEntry(
          cashFlowId: 2,
          cashFlowMonthlyId: 1,
          month: '2026-12',
          isIncome: false,
          title: 'Lab Supplies & Maintenance',
          type: 'expense',
          amount: 4200,
        ),
      ],
    );
  }

  @override
  Future<List<SalaryRecord>> listSalaries() async {
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.canWriteAcademic) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Teacher or admin role required.',
      );
    }
    return const [
      SalaryRecord(
        salaryId: 1,
        salaryMonthId: 1,
        month: '2026-12',
        employeeId: 1,
        employeeRegId: 'EMP-S1-001',
        employeeName: 'Kabir Sharma',
        earnings: 45000,
        deductions: 3500,
        totalSalary: 41500,
        salaryReleased: true,
      ),
    ];
  }

  @override
  Future<ExamsBundle> listExams() async {
    await _wait();
    final session = _requireSession();
    return ExamsBundle(
      schoolId: session.activeContext.schoolId!,
      exams: const [
        ExamItem(
          examId: 1,
          schoolId: 1,
          subjectId: 1,
          subjectTitle: 'Mathematics',
          schoolDivId: 1,
          divName: '5-A',
          examType: 'teacher',
          title: 'Mid-Term Fractions Quiz',
          description: 'Unit 1 assessment on equivalent fractions.',
          maxScore: 50,
          passingScore: 20,
          examConducted: true,
          resultsUploaded: true,
        ),
      ],
      examMains: const [
        ExamMainItem(
          examMainId: 1,
          schoolDivId: 1,
          title: 'Term 1 Consolidated Assessment',
          description: 'Combined mid-term academic grading.',
          maxScore: 100,
          passingScore: 35,
          conducted: true,
          resultsUploaded: true,
        ),
      ],
    );
  }

  @override
  Future<ExamResultsBundle> getExamResults(int examId) async {
    await _wait();
    _requireSession();
    return ExamResultsBundle(
      examId: examId,
      title: 'Mid-Term Fractions Quiz',
      subjectTitle: 'Mathematics',
      maxScore: 50,
      passingScore: 20,
      results: const [
        ExamResultItem(
          examResultId: 1,
          studentId: 1001,
          studentName: 'Asha Patel',
          rollNumber: 1,
          rank: 1,
          obtainedScore: 46,
          maxScore: 50,
          passingScore: 20,
          teacherCommentTitle: 'Strong work',
          teacherComment: 'Clear step-by-step working.',
        ),
      ],
    );
  }

  @override
  Future<List<ExamCoachGoal>> listExamCoachGoals({int? studentId}) async {
    await _wait();
    _requireSession();
    return List.of(_goals);
  }

  @override
  Future<ExamCoachGoal> upsertExamCoachGoal({
    int? studentId,
    required int subjectId,
    required int target,
    String? dateGoal,
  }) async {
    await _wait();
    final session = _requireSession();
    final goal = ExamCoachGoal(
      studentGoalId: _nextId++,
      studentId: studentId ?? session.activeContext.studentId ?? 1001,
      studentName: session.activeStudentName ?? 'Asha Patel',
      subjectId: subjectId,
      subjectTitle: 'Mathematics',
      target: target,
      predicted: 88,
      studentLevel: 4,
      studentAverage: 88,
      dateGoal: dateGoal ?? '2027-03-01T00:00:00Z',
    );
    _goals.insert(0, goal);
    return goal;
  }

  @override
  Future<List<FeedbackItem>> listFeedback() async {
    await _wait();
    _requireSession();
    return List.of(_feedback);
  }

  @override
  Future<FeedbackItem> submitFeedback({
    required int feedbackId,
    required bool understood,
    int? studentId,
  }) async {
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.isStudentOrGuardian) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Only students or guardians can vote in lecture feedback.',
      );
    }
    final idx = _feedback.indexWhere((f) => f.feedbackId == feedbackId);
    final old = _feedback[idx];
    final updated = FeedbackItem(
      feedbackId: old.feedbackId,
      schoolId: old.schoolId,
      schoolClassId: old.schoolClassId,
      schoolDivId: old.schoolDivId,
      divName: old.divName,
      subjectId: old.subjectId,
      subjectTitle: old.subjectTitle,
      sessionId: old.sessionId,
      sessionTitle: old.sessionTitle,
      teacherId: old.teacherId,
      teacherName: old.teacherName,
      isLive: old.isLive,
      isExpired: old.isExpired,
      feedbackDate: old.feedbackDate,
      hasVoted: true,
      voteCharac: understood ? 'ca' : 'cb',
      effectiveOutcome: understood ? 'yes' : 'no',
      results: FeedbackResults(
        maxValidVotes: old.results.maxValidVotes,
        validYes: understood ? old.results.validYes + 1 : old.results.validYes,
        validNo: understood ? old.results.validNo : old.results.validNo + 1,
        totalVotes: old.results.totalVotes + 1,
        totalYes: understood ? old.results.totalYes + 1 : old.results.totalYes,
        totalNo: understood ? old.results.totalNo : old.results.totalNo + 1,
      ),
    );
    _feedback[idx] = updated;
    return updated;
  }

  @override
  Future<List<FeedbackDoubtThread>> listFeedbackDoubts(int feedbackId) async {
    await _wait();
    _requireSession();
    return _doubts.where((d) => d.feedbackId == feedbackId).toList();
  }

  @override
  Future<FeedbackDoubtThread> createFeedbackDoubt(
    int feedbackId, {
    int? feedbackDoubtChatId,
    String? title,
    String? description,
    String? message,
  }) async {
    await _wait();
    final session = _requireSession();
    if (feedbackDoubtChatId != null) {
      final idx = _doubts.indexWhere(
        (d) => d.feedbackDoubtChatId == feedbackDoubtChatId,
      );
      final old = _doubts[idx];
      final msg = FeedbackDoubtMessage(
        messageId: _nextId++,
        message: message ?? '',
        messageType: 'text',
        senderPrimeId: session.activeContext.primeId ?? 0,
        senderRole: session.activeContext.role.wireValue,
        senderName: session.user.name,
      );
      final updated = FeedbackDoubtThread(
        feedbackDoubtChatId: old.feedbackDoubtChatId,
        feedbackId: old.feedbackId,
        title: old.title,
        description: old.description,
        lastMessage: msg.message,
        totalMessageCount: old.totalMessageCount + 1,
        isClosed: old.isClosed,
        messages: [...old.messages, msg],
      );
      _doubts[idx] = updated;
      return updated;
    }
    final thread = FeedbackDoubtThread(
      feedbackDoubtChatId: _nextId++,
      feedbackId: feedbackId,
      title: title ?? 'Doubt',
      description: description ?? message ?? '',
      lastMessage: message ?? description ?? '',
      totalMessageCount: 1,
      isClosed: false,
      messages: [
        FeedbackDoubtMessage(
          messageId: _nextId++,
          message: message ?? description ?? '',
          messageType: 'text',
          senderPrimeId: session.activeContext.primeId ?? 0,
          senderRole: session.activeContext.role.wireValue,
          senderName: session.user.name,
        ),
      ],
    );
    _doubts.insert(0, thread);
    return thread;
  }

  @override
  Future<List<AssignmentItem>> listAssignments() async {
    await _wait();
    _requireSession();
    return List.of(_assignments);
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
    await _wait();
    final session = _requireSession();
    final item = AssignmentItem(
      assignmentId: _nextId++,
      schoolId: session.activeContext.schoolId!,
      schoolClassId: 1,
      schoolDivId: schoolDivId,
      divName: '5-A',
      subjectId: subjectId,
      subjectTitle: 'Mathematics',
      title: title.trim(),
      description: description.trim(),
      maxGrade: maxGrade,
      passingGrade: passingGrade,
      isClosed: false,
      expiryDate: expiryDate ?? '2027-02-01T00:00:00Z',
    );
    _assignments.insert(0, item);
    return item;
  }

  @override
  Future<AssignmentSubmission> submitAssignment(
    int assignmentId, {
    required String submissionLink,
    int? studentId,
  }) async {
    await _wait();
    _requireSession();
    final sub = AssignmentSubmission(
      assignmentResultId: _nextId++,
      completed: true,
      submissionLink: submissionLink,
    );
    final idx = _assignments.indexWhere((a) => a.assignmentId == assignmentId);
    if (idx >= 0) {
      final a = _assignments[idx];
      _assignments[idx] = AssignmentItem(
        assignmentId: a.assignmentId,
        schoolId: a.schoolId,
        schoolClassId: a.schoolClassId,
        schoolDivId: a.schoolDivId,
        divName: a.divName,
        subjectId: a.subjectId,
        subjectTitle: a.subjectTitle,
        title: a.title,
        description: a.description,
        maxGrade: a.maxGrade,
        passingGrade: a.passingGrade,
        isClosed: a.isClosed,
        expiryDate: a.expiryDate,
        submission: sub,
      );
    }
    return sub;
  }

  @override
  Future<List<LearningSessionItem>> listSessions() async {
    await _wait();
    _requireSession();
    return List.of(_sessions);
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
    await _wait();
    final session = _requireSession();
    final item = LearningSessionItem(
      sessionId: _nextId++,
      schoolId: session.activeContext.schoolId!,
      schoolDivId: schoolDivId,
      divName: '5-A',
      subjectId: subjectId,
      subjectTitle: 'Mathematics',
      chapterId: chapterId,
      chapterTitle: 'Fractions & Decimals',
      sessionDate: sessionDate ?? '2026-12-20',
      sessionNumber: _sessions.length + 1,
      title: title.trim(),
      description: description.trim(),
    );
    _sessions.insert(0, item);
    return item;
  }

  @override
  Future<List<LibraryItem>> listLibrary({String? type, String? query}) async {
    await _wait();
    _requireSession();
    const items = [
      LibraryItem(
        itemId: 1,
        type: 'book',
        title: 'Elementary Number Sense',
        description: 'Illustrated guide to fractions, ratios, and decimals.',
        author: 'N. K. Verma',
        url: 'https://aya.example.test/library/number-sense.pdf',
        subjectTitle: 'Mathematics',
        meta: '140 pages',
      ),
      LibraryItem(
        itemId: 2,
        type: 'video',
        title: 'Visualizing Equivalent Fractions',
        description: 'Animated walkthrough using fraction bars.',
        author: 'Aya Studio',
        url: 'https://aya.example.test/library/fractions-video',
        subjectTitle: 'Mathematics',
        meta: '08:40',
      ),
      LibraryItem(
        itemId: 3,
        type: 'game',
        title: 'Number Rocket Puzzle',
        description: 'Count, match shapes, and launch friendly rockets.',
        author: 'Aya Kids Lab',
        url: 'https://aya.example.test/library/number-rocket',
        subjectTitle: 'Early Math',
        meta: 'Interactive',
      ),
      LibraryItem(
        itemId: 4,
        type: 'app',
        title: 'Phonics Sound Board',
        description:
            'Tap letters to hear phonics and build three-letter words.',
        author: 'Aya Kids Lab',
        url: 'https://aya.example.test/library/phonics-board',
        subjectTitle: 'Reading',
        meta: 'Activity App',
      ),
    ];
    final q = query?.trim().toLowerCase() ?? '';
    return items.where((item) {
      if (type != null && type.isNotEmpty && item.type != type) return false;
      if (q.isNotEmpty &&
          !item.title.toLowerCase().contains(q) &&
          !item.description.toLowerCase().contains(q)) {
        return false;
      }
      return true;
    }).toList();
  }

  @override
  Future<QuizzesBundle> listQuizzes() async {
    await _wait();
    final session = _requireSession();
    return QuizzesBundle(
      schoolId: session.activeContext.schoolId!,
      questions: const [
        QuizQuestion(
          quizDatabaseId: 1,
          subjectId: 1,
          subjectTitle: 'Mathematics',
          chapterId: 1,
          chapterTitle: 'Fractions & Decimals',
          question: 'Which fraction is equivalent to 3/4?',
          options: {'a': '6/8', 'b': '5/8', 'c': '9/16', 'd': '4/6'},
          difficulty: 1,
          usedCount: 12,
          correctlyAnsweredCount: 10,
        ),
      ],
      leaderboard: const [
        QuizLeaderboardEntry(
          rank: 1,
          studentId: 1001,
          studentName: 'Asha Patel',
          points: 120,
        ),
        QuizLeaderboardEntry(
          rank: 2,
          studentId: 1002,
          studentName: 'Rohan Patel',
          points: 90,
        ),
      ],
    );
  }

  @override
  Future<QuizAttemptResult> attemptQuiz(
    int quizId, {
    required String selectedOption,
  }) async {
    await _wait();
    _requireSession();
    final isCorrect = selectedOption == 'a';
    return QuizAttemptResult(
      quizDatabaseId: quizId,
      selectedOption: selectedOption,
      correctOption: 'a',
      isCorrect: isCorrect,
      pointsAwarded: isCorrect ? 10 : 0,
    );
  }

  @override
  Future<ConversationsBundle> listConversations() async {
    await _wait();
    final session = _requireSession();
    return ConversationsBundle(
      schoolId: session.activeContext.schoolId!,
      games: _conversations,
      wordBank: const [
        ConversationWord(
          conversationQuestionId: 1,
          type: 'noun',
          word: 'Denominator',
          usedCount: 4,
        ),
        ConversationWord(
          conversationQuestionId: 2,
          type: 'verb',
          word: 'Simplify',
          usedCount: 6,
        ),
      ],
    );
  }

  @override
  Future<ConversationGame> createConversation({required String title}) async {
    await _wait();
    final session = _requireSession();
    final game = ConversationGame(
      conversationGameId: _nextId++,
      schoolId: session.activeContext.schoolId!,
      title: title.trim(),
      isClosed: false,
      players: [
        ConversationPlayer(
          conversationPlayerId: _nextId++,
          primeId: session.activeContext.primeId ?? 0,
          role: session.activeContext.role.wireValue,
          fullName: session.user.name,
          points: 0,
          isCreator: true,
        ),
      ],
    );
    _conversations.insert(0, game);
    return game;
  }

  @override
  Future<List<FlashcardItem>> listFlashcards() async {
    await _wait();
    _requireSession();
    return const [
      FlashcardItem(
        reviewId: 1,
        subjectId: 1,
        subjectTitle: 'Mathematics',
        chapterId: 1,
        chapterTitle: 'Fractions & Decimals',
        questionText: 'What is the decimal value of 3/8?',
        answerText: '0.375',
        favCount: 5,
        isFavorite: true,
      ),
    ];
  }

  @override
  Future<List<LessonPlanItem>> listLessonPlans() async {
    await _wait();
    final session = _requireSession();
    return [
      LessonPlanItem(
        lessonPlanId: 1,
        schoolId: session.activeContext.schoolId!,
        title: 'Fractions Mastery Week 1',
        subjectId: 1,
        subjectTitle: 'Mathematics',
        chapterId: 1,
        chapterTitle: 'Fractions & Decimals',
        isPublic: true,
        pages: const [
          LessonPlanPage(
            lessonPlanPageId: 1,
            text: 'Introduce equivalent fractions using folded paper strips.',
          ),
        ],
      ),
    ];
  }

  @override
  Future<List<AchievementItem>> listAchievements() async {
    await _wait();
    final session = _requireSession();
    return [
      AchievementItem(
        achievementId: 1,
        schoolId: session.activeContext.schoolId!,
        schoolClassId: 1,
        schoolDivId: 1,
        type: 'academic',
        title: 'Math Olympiad Merit',
        description: 'Top 5% in Term 1 problem solving.',
        points: 50,
        abb: 'MOM',
        isAwarded: true,
        studentId: 1001,
        studentName: 'Asha Patel',
      ),
    ];
  }

  @override
  Future<List<HolidayItem>> listHolidays() async {
    await _wait();
    _requireSession();
    return List.of(_holidays);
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
    await _wait();
    final session = _requireSession();
    final item = HolidayItem(
      holidayId: _nextId++,
      schoolId: session.activeContext.schoolId!,
      title: title.trim(),
      description: description.trim(),
      fromDate: fromDate,
      toDate: toDate,
      holidayType: holidayType,
      numberOfDays: 1,
      schoolClassId: schoolClassId,
    );
    _holidays.insert(0, item);
    return item;
  }

  @override
  Future<List<PrincipalRequestItem>> listRequests() async {
    await _wait();
    _requireSession();
    return List.of(_requests);
  }

  @override
  Future<PrincipalRequestItem> createRequest({
    required String title,
    required String description,
  }) async {
    await _wait();
    final session = _requireSession();
    final item = PrincipalRequestItem(
      requestPrincipalId: _nextId++,
      schoolId: session.activeContext.schoolId!,
      title: title.trim(),
      description: description.trim(),
      status: 'pending',
      isReplied: false,
      requesterPrimeId: session.activeContext.primeId ?? 0,
      requesterName: session.user.name,
      requesterRole: session.activeContext.role.wireValue,
    );
    _requests.insert(0, item);
    return item;
  }

  @override
  Future<PrincipalRequestItem> decideRequest(
    int requestId, {
    required bool approved,
    String? replyTitle,
    String? replyDescription,
  }) async {
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.isAdminOrPrincipal) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Principal or admin role required.',
      );
    }
    final idx = _requests.indexWhere((r) => r.requestPrincipalId == requestId);
    final old = _requests[idx];
    final updated = PrincipalRequestItem(
      requestPrincipalId: old.requestPrincipalId,
      schoolId: old.schoolId,
      title: old.title,
      description: old.description,
      status: approved ? 'approved' : 'rejected',
      isReplied: true,
      isApproved: approved,
      replyTitle: replyTitle ?? (approved ? 'Approved' : 'Declined'),
      replyDescription: replyDescription,
      requesterPrimeId: old.requesterPrimeId,
      requesterName: old.requesterName,
      requesterRole: old.requesterRole,
    );
    _requests[idx] = updated;
    return updated;
  }

  @override
  Future<List<LeaveRequestItem>> listLeaves() async {
    await _wait();
    _requireSession();
    return List.of(_leaves);
  }

  @override
  Future<LeaveRequestItem> createLeave({
    required String title,
    required String description,
    required String startDate,
    required String endDate,
  }) async {
    await _wait();
    final session = _requireSession();
    final item = LeaveRequestItem(
      leaveId: _nextId++,
      leaveKind:
          session.activeContext.role.isStudentOrGuardian ? 'student' : 'staff',
      title: title.trim(),
      description: description.trim(),
      startDate: startDate,
      endDate: endDate,
      status: 'pending',
      requesterPrimeId: session.activeContext.primeId ?? 0,
      requesterName: session.user.name,
      requesterRole: session.activeContext.role.wireValue,
    );
    _leaves.insert(0, item);
    return item;
  }

  @override
  Future<List<EnquiryItem>> listEnquiries() async {
    await _wait();
    _requireSession();
    return List.of(_enquiries);
  }

  @override
  Future<EnquiryItem> createEnquiry({
    required String title,
    required String description,
  }) async {
    await _wait();
    final session = _requireSession();
    final item = EnquiryItem(
      enquiryId: _nextId++,
      schoolId: session.activeContext.schoolId!,
      title: title.trim(),
      description: description.trim(),
      accountType: session.activeContext.role.wireValue,
      isClosed: false,
      lastMessage: description.trim(),
      totalMessageCount: 1,
    );
    _enquiries.insert(0, item);
    return item;
  }

  @override
  Future<MedicalEmergenciesBundle> listMedicalEmergencies({
    int? studentId,
  }) async {
    await _wait();
    final session = _requireSession();
    return MedicalEmergenciesBundle(
      schoolId: session.activeContext.schoolId!,
      studentRecords: const [
        StudentMedicalRecord(
          medicalEmergencyStudentId: 1,
          studentId: 1001,
          studentName: 'Asha Patel',
          familyDoctorName: 'Dr. R. Kulkarni',
          familyDoctorPhoneNumber: '+910000000099',
          bloodGroup: 'O+',
          allergies: 'None',
          specialNeeds: 'None',
        ),
      ],
      employeeRecords:
          session.activeContext.role.canWriteAcademic
              ? const [
                EmployeeMedicalRecord(
                  medicalEmergencyEmployeeId: 1,
                  employeeId: 1,
                  employeeName: 'Kabir Sharma',
                  bloodGroup: 'B+',
                  allergies: 'None',
                  emergencyContactName: 'Sunita Sharma',
                  emergencyContactPhoneNumber: '+910000000088',
                ),
              ]
              : const [],
    );
  }

  @override
  Future<List<SupportTicketItem>> listSupportTickets() async {
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.canWriteAcademic) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Teacher or admin role required.',
      );
    }
    return List.of(_tickets);
  }

  @override
  Future<SupportTicketItem> createSupportTicket({
    required String title,
    required String description,
    int urgencyLevel = 2,
  }) async {
    await _wait();
    final session = _requireSession();
    final item = SupportTicketItem(
      ticketId: _nextId++,
      schoolId: session.activeContext.schoolId!,
      title: title.trim(),
      description: description.trim(),
      urgencyLevel: urgencyLevel,
      isClosed: false,
      lastMessage: description.trim(),
      totalMessageCount: 1,
    );
    _tickets.insert(0, item);
    return item;
  }

  @override
  Future<List<UserSettingItem>> getSettings() async {
    await _wait();
    _requireSession();
    return List.of(_settings);
  }

  @override
  Future<List<UserSettingItem>> updateSetting({
    int? settingId,
    String? typeId,
    required bool isOn,
  }) async {
    await _wait();
    _requireSession();
    _settings = [
      for (final s in _settings)
        (settingId != null && s.settingId == settingId) ||
                (typeId != null && s.typeId == typeId)
            ? s.copyWith(isOn: isOn)
            : s,
    ];
    return List.of(_settings);
  }

  @override
  Future<SubscriptionBundle> getSubscription() async {
    await _wait();
    final session = _requireSession();
    if (!session.activeContext.role.isAdminOrPrincipal) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Principal or admin role required.',
      );
    }
    return SubscriptionBundle(
      schoolId: session.activeContext.schoolId!,
      subscription: const SubscriptionInfo(
        subscriptionClientId: 1,
        isActive: true,
        planId: 1,
        planTitle: 'Aya Campus Standard',
        planAbb: 'STD',
        numberOfDays: 365,
        chargePerStudent: 365,
        taxTitle: 'GST',
        taxRate: 18,
      ),
      bills: const [
        SubscriptionBill(
          subscriptionBillId: 1,
          billTitle: 'Annual Campus Subscription 2026',
          prePaidNumberOfStudents: 100,
          totalBillPreTax: 36500,
          taxedAmount: 6570,
          totalBillPostTax: 43070,
          numberOfPlanDaysLeft: 300,
          isPaid: true,
          isActive: true,
          isOverdue: false,
        ),
      ],
    );
  }

  Future<void> _wait() async {
    if (latency > Duration.zero) {
      await Future<void>.delayed(latency);
    }
  }
}
