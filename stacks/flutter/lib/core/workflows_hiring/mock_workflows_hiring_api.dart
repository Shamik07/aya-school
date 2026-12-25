import '../api/api_exception.dart';
import '../auth/auth_api.dart';
import '../auth/session.dart';
import 'workflows_hiring_api.dart';
import 'workflows_hiring_models.dart';

/// Deterministic in-memory mock aligned with `05_demo_stage3.sql` and
/// `Stage3WorkflowsHiringAlumniService.php` RBAC & business rules (`S3.4`–`S3.6`).
final class MockWorkflowsHiringApi implements WorkflowsHiringApi {
  MockWorkflowsHiringApi({
    required AuthApi authApi,
    this.latency = Duration.zero,
  }) : _authApi = authApi {
    _seedInitialData();
  }

  final AuthApi _authApi;
  final Duration latency;

  static const Map<int, String> demoSubjects = <int, String>{
    1: 'Mathematics',
    2: 'English & Reading',
    3: 'General Science',
    4: 'Social Studies',
    5: 'Computer Science & Robotics',
  };

  final List<_MutableRosterStaff> _roster = <_MutableRosterStaff>[];
  final List<_MutableAssignment> _assignments = <_MutableAssignment>[];
  final List<_MutablePlan> _plans = <_MutablePlan>[];
  final List<_MutableVacancy> _vacancies = <_MutableVacancy>[];
  final List<_MutableReply> _replies = <_MutableReply>[];
  final List<HiringReviewRecord> _reviews = <HiringReviewRecord>[];
  final List<VacancyMessageRecord> _messages = <VacancyMessageRecord>[];
  final Map<int, _MutableCandidateProfile> _profiles =
      <int, _MutableCandidateProfile>{};
  final List<_MutableAlumniBatch> _batches = <_MutableAlumniBatch>[];
  final List<_MutableAlumniApp> _alumniApps = <_MutableAlumniApp>[];
  final List<AlumniMemberRecord> _alumniDirectory = <AlumniMemberRecord>[];

  int _nextTaskId = 10;
  int _nextTaskStepId = 20;
  int _nextPlanId = 10;
  int _nextPlanStepId = 20;
  int _nextPeopleId = 50;
  int _nextVacancyId = 10;
  int _nextReplyId = 10;
  int _nextReviewId = 10;
  int _nextMessageId = 20;
  int _nextBatchId = 10;
  int _nextDivisionId = 10;
  int _nextAlumniAppId = 10;
  int _nextExStudentId = 8010;

  void _seedInitialData() {
    // 1. Staff Roster (aligned with MockAuthApi & 05_demo_stage3.sql;
    //    Harish Shetty `staff_type_d` primeId 124 intentionally unassigned!)
    _roster.addAll(<_MutableRosterStaff>[
      const _MutableRosterStaff(
        employeeId: 1,
        employeeRegId: 'EMP-S1-001',
        primeId: 104,
        schoolId: 1,
        name: 'Kabir Sharma',
        role: 'teacher',
        subRole: 'teacher_type_a',
        jobTitle: 'Grade 5-A Class Teacher & Mathematics Lead',
      ),
      const _MutableRosterStaff(
        employeeId: 11,
        employeeRegId: 'EMP-S1-011',
        primeId: 114,
        schoolId: 1,
        name: 'Riya Deshmukh',
        role: 'teacher',
        subRole: 'teacher_type_b',
        jobTitle: 'English & Literary Faculty',
      ),
      const _MutableRosterStaff(
        employeeId: 12,
        employeeRegId: 'EMP-S1-012',
        primeId: 121,
        schoolId: 1,
        name: 'Nikhil Joshi',
        role: 'staff',
        subRole: 'staff_type_a',
        jobTitle: 'Registrar & Admissions Coordinator',
      ),
      const _MutableRosterStaff(
        employeeId: 13,
        employeeRegId: 'EMP-S1-013',
        primeId: 122,
        schoolId: 1,
        name: 'Pooja Menon',
        role: 'staff',
        subRole: 'staff_type_b',
        jobTitle: 'HR & Faculty Onboarding Lead',
      ),
      const _MutableRosterStaff(
        employeeId: 14,
        employeeRegId: 'EMP-S1-014',
        primeId: 123,
        schoolId: 1,
        name: 'Suresh Iyer',
        role: 'staff',
        subRole: 'staff_type_c',
        jobTitle: 'Accounts & Fee Ledger Specialist',
      ),
      const _MutableRosterStaff(
        employeeId: 15,
        employeeRegId: 'EMP-S1-015',
        primeId: 124,
        schoolId: 1,
        name: 'Harish Shetty',
        role: 'staff',
        subRole: 'staff_type_d',
        jobTitle: 'Transport & Safety Compliance Officer',
      ),
    ]);

    // 2. Seeded Staff Assignments (`Assign`)
    _assignments.addAll(<_MutableAssignment>[
      _MutableAssignment(
        taskId: 1,
        schoolId: 1,
        title: 'Term 2 Admissions Dossier & TC Vault Audit',
        description:
            'Verify pending Grade 5 birth certificates and reconcile physical TC rack ADM-R2-B4.',
        priority: WorkflowPriority.high,
        isClosed: false,
        startDate: '2026-12-15T09:00:00Z',
        dueDate: '2026-12-30T18:00:00Z',
        assignees: <WorkflowAssigneeRecord>[
          const WorkflowAssigneeRecord(
            peopleId: 1,
            employeeId: 2,
            primeId: 105,
            name: 'Dr. Asha Nair',
            subRole: 'principal',
            isCreator: true,
          ),
          const WorkflowAssigneeRecord(
            peopleId: 2,
            employeeId: 12,
            primeId: 121,
            name: 'Nikhil Joshi',
            subRole: 'staff_type_a',
          ),
          const WorkflowAssigneeRecord(
            peopleId: 3,
            employeeId: 13,
            primeId: 122,
            name: 'Pooja Menon',
            subRole: 'staff_type_b',
          ),
        ],
        steps: <WorkflowStepRecord>[
          const WorkflowStepRecord(
            stepId: 1,
            stepNumber: 1,
            stepTitle: 'Export Grade 5 pending document checklist from DMS 2.0',
            isCompleted: true,
            completedAt: '2026-12-16T11:00:00Z',
          ),
          const WorkflowStepRecord(
            stepId: 2,
            stepNumber: 2,
            stepTitle:
                'Verify Rohan Patel birth certificate scan and log rack code',
            isCompleted: false,
          ),
          const WorkflowStepRecord(
            stepId: 3,
            stepNumber: 3,
            stepTitle: 'Sign off Registrar physical custody register with HR',
            isCompleted: false,
          ),
        ],
      ),
      _MutableAssignment(
        taskId: 2,
        schoolId: 1,
        title: 'December Vendor GST & UPI Fee Ledger Close',
        description:
            'Reconcile pending_verification student UTRs and archive utility vouchers.',
        priority: WorkflowPriority.urgent,
        isClosed: false,
        startDate: '2026-12-18T09:00:00Z',
        dueDate: '2026-12-28T18:00:00Z',
        assignees: <WorkflowAssigneeRecord>[
          const WorkflowAssigneeRecord(
            peopleId: 4,
            employeeId: 2,
            primeId: 105,
            name: 'Dr. Asha Nair',
            subRole: 'principal',
            isCreator: true,
          ),
          const WorkflowAssigneeRecord(
            peopleId: 5,
            employeeId: 14,
            primeId: 123,
            name: 'Suresh Iyer',
            subRole: 'staff_type_c',
          ),
        ],
        steps: <WorkflowStepRecord>[
          const WorkflowStepRecord(
            stepId: 4,
            stepNumber: 1,
            stepTitle:
                'Attach December electricity & lab invoices to CashFlow entries',
            isCompleted: true,
            completedAt: '2026-12-18T14:00:00Z',
          ),
          const WorkflowStepRecord(
            stepId: 5,
            stepNumber: 2,
            stepTitle: 'Reconcile pending 12-digit UPI UTR submissions',
            isCompleted: false,
          ),
        ],
      ),
    ]);

    // 3. Seeded Multi-Step Project Plans (`Plan`)
    _plans.addAll(<_MutablePlan>[
      _MutablePlan(
        planId: 1,
        schoolId: 1,
        title: 'Annual STEM & Literary Showcase 2027',
        description:
            'Cross-department project plan for Grade 5 exhibitions, parent invites, and rubric setup.',
        priority: WorkflowPriority.high,
        isClosed: false,
        startDate: '2026-12-10T09:00:00Z',
        dueDate: '2027-01-20T18:00:00Z',
        assignees: <WorkflowAssigneeRecord>[
          const WorkflowAssigneeRecord(
            peopleId: 1,
            employeeId: 2,
            primeId: 105,
            name: 'Dr. Asha Nair',
            subRole: 'principal',
            isCreator: true,
          ),
          const WorkflowAssigneeRecord(
            peopleId: 2,
            employeeId: 1,
            primeId: 104,
            name: 'Kabir Sharma',
            subRole: 'teacher_type_a',
          ),
          const WorkflowAssigneeRecord(
            peopleId: 3,
            employeeId: 11,
            primeId: 114,
            name: 'Riya Deshmukh',
            subRole: 'teacher_type_b',
          ),
        ],
        steps: <WorkflowStepRecord>[
          const WorkflowStepRecord(
            stepId: 1,
            stepNumber: 1,
            stepTitle: 'Finalize Mathematics & Reading showcase rubrics',
            isCompleted: true,
            completedAt: '2026-12-12T10:00:00Z',
          ),
          const WorkflowStepRecord(
            stepId: 2,
            stepNumber: 2,
            stepTitle: 'Assign student project teams in Grade 5-A',
            isCompleted: true,
            completedAt: '2026-12-14T12:00:00Z',
          ),
          const WorkflowStepRecord(
            stepId: 3,
            stepNumber: 3,
            stepTitle: 'Publish guardian invitation circular via Notices',
            isCompleted: false,
          ),
          const WorkflowStepRecord(
            stepId: 4,
            stepNumber: 4,
            stepTitle: 'Set up Room 101 demonstration stations',
            isCompleted: false,
          ),
        ],
      ),
    ]);

    // 4. Seeded Vacancies, Candidate Profile, Replies, Reviews & Q&A Messages
    //    Note: `resumeDocumentId: 6` points to a real `%PDF-1.4` document in `MockDmsApi`
    //    so inline DMS PDF preview works out of the box!
    _vacancies.addAll(<_MutableVacancy>[
      _MutableVacancy(
        vacancyId: 1,
        schoolId: 1,
        schoolTitle: 'Aya Demo Academy',
        title: 'Middle School Mathematics Faculty (Grades 5-7)',
        roleType: VacancyRoleType.teacher,
        employmentType: 'full_time',
        subjectId: 1,
        subjectTitle: 'Mathematics',
        experienceYears: 3,
        salaryRange: 'INR 42,000 - 52,000 / month',
        description:
            'Seeking an engaging Mathematics educator experienced in visual fractions, Olympiad coaching, and digital assessments.',
        isOpen: true,
        createdAt: '2026-12-05T09:00:00Z',
      ),
      _MutableVacancy(
        vacancyId: 2,
        schoolId: 1,
        schoolTitle: 'Aya Demo Academy',
        title: 'Assistant Registrar & Admissions Desk Coordinator',
        roleType: VacancyRoleType.staff,
        employmentType: 'full_time',
        experienceYears: 2,
        salaryRange: 'INR 28,000 - 34,000 / month',
        description:
            'Manage parent enquiries, DMS 2.0 admission verification queue, and statutory inward/outward Dak.',
        isOpen: true,
        createdAt: '2026-12-07T10:00:00Z',
      ),
      _MutableVacancy(
        vacancyId: 3,
        schoolId: 1,
        schoolTitle: 'Aya Demo Academy',
        title: 'After-School Science & Olympiad Visiting Tutor',
        roleType: VacancyRoleType.tutor,
        employmentType: 'visiting_tutor',
        subjectId: 3,
        subjectTitle: 'General Science',
        experienceYears: 2,
        salaryRange: 'INR 800 / session',
        description:
            'Evening hands-on STEM lab tutor for Grade 5 & 6 Olympiad cohorts.',
        isOpen: true,
        createdAt: '2026-12-08T10:00:00Z',
      ),
    ]);

    _profiles[130] = _MutableCandidateProfile(
      userId: 130,
      name: 'Aditi Kulkarni',
      email: 'candidate.aditi@aya.example.test',
      bio:
          '4 years teaching middle-school mathematics with hands-on manipulatives and Olympiad mentoring.',
      highestQualification: 'M.Sc. Mathematics, B.Ed.',
      experienceYears: 4,
      lastJob: 'Mathematics Teacher at Horizon Public School',
      preferredRoleType: VacancyRoleType.teacher,
      expectedSalaryRange: 'INR 45,000 - 50,000 / month',
      resumeDocumentId: 6,
      subjectIds: <int>[1],
    );

    _replies.add(
      _MutableReply(
        vacancyReplyId: 1,
        vacancyId: 1,
        candidateUserId: 130,
        candidateName: 'Aditi Kulkarni',
        candidateEmail: 'candidate.aditi@aya.example.test',
        candidatePhone: '+910000000030',
        coverNote:
            'Excited to bring visual fraction labs and timed quiz coaching to Aya Demo Academy Grade 5-7 students.',
        resumeDocumentId: 6,
        status: VacancyReplyStatus.shortlisted,
        interviewDate: '2026-12-26',
        interviewTime: '11:00:00',
        interviewNotes: 'Demo lecture scheduled with Principal Dr. Asha Nair.',
        appliedAt: '2026-12-10T10:35:00Z',
      ),
    );

    _reviews.add(
      const HiringReviewRecord(
        reviewId: 1,
        schoolId: 1,
        vacancyId: 1,
        candidateUserId: 130,
        candidateName: 'Aditi Kulkarni',
        reviewerUserId: 105,
        reviewerName: 'Dr. Asha Nair',
        subjectId: 1,
        subjectTitle: 'Mathematics',
        rating: 5,
        title: 'Strong Demo Lesson on Equivalent Fractions',
        description:
            'Clear board structure, warm student rapport, and crisp formative questioning.',
        createdAt: '2026-12-12T12:00:00Z',
      ),
    );

    _messages.addAll(const <VacancyMessageRecord>[
      VacancyMessageRecord(
        messageId: 1,
        threadId: 1,
        vacancyId: 1,
        senderUserId: 105,
        senderName: 'Dr. Asha Nair',
        isCandidate: false,
        message:
            'Hello Aditi, you are shortlisted for a 20-minute Grade 5 fractions demo lesson on Friday at 11:00 AM.',
        createdAt: '2026-12-11T09:06:00Z',
      ),
      VacancyMessageRecord(
        messageId: 2,
        threadId: 1,
        vacancyId: 1,
        senderUserId: 130,
        senderName: 'Aditi Kulkarni',
        isCandidate: true,
        message: 'Thank you! Looking forward to Friday 11:00 AM!',
        createdAt: '2026-12-11T09:15:00Z',
      ),
    ]);

    // 5. Seeded Alumni Batches, Pending Application, and Verified Directory (`S3.6`)
    _batches.addAll(<_MutableAlumniBatch>[
      _MutableAlumniBatch(
        batchId: 2,
        schoolId: 1,
        graduationYear: 2025,
        className: 'Class of 2025',
        description: 'Graduating Class of 2025 Alumni Cohort',
        classAbb: 'A25',
        divisions: const <AlumniDivisionRecord>[
          AlumniDivisionRecord(
            divisionId: 2,
            divisionName: 'Batch 2025 - Division A',
            divisionAbb: '25A',
          ),
        ],
      ),
      _MutableAlumniBatch(
        batchId: 1,
        schoolId: 1,
        graduationYear: 2024,
        className: 'Class of 2024',
        description: 'Graduating Class of 2024 Alumni Cohort',
        classAbb: 'A24',
        divisions: const <AlumniDivisionRecord>[
          AlumniDivisionRecord(
            divisionId: 1,
            divisionName: 'Batch 2024 - Division A',
            divisionAbb: '24A',
          ),
        ],
      ),
    ]);

    _alumniDirectory.addAll(const <AlumniMemberRecord>[
      AlumniMemberRecord(
        exStudentId: 8002,
        schoolId: 1,
        primeId: 131,
        name: 'Arjun Deshpande',
        graduationYear: 2025,
        batchId: 2,
        batchName: 'Class of 2025',
        divisionName: 'Batch 2025 - Division A',
        email: 'alumni.arjun@aya.example.test',
        phone: '+910000000031',
        isFeaturedAlumni: true,
        currentOccupation: 'Industrial Design Undergraduate',
        higherEducation: 'NID Ahmedabad',
        bio: 'Annual arts & robotics exhibition winner (Batch 2025).',
      ),
      AlumniMemberRecord(
        exStudentId: 8001,
        schoolId: 1,
        primeId: 132,
        name: 'Sana Qureshi',
        graduationYear: 2024,
        batchId: 1,
        batchName: 'Class of 2024',
        divisionName: 'Batch 2024 - Division A',
        email: 'alumni.sana@aya.example.test',
        phone: '+910000000032',
        isFeaturedAlumni: false,
        currentOccupation: 'B.Tech Computer Science Undergraduate',
        higherEducation: 'IIT Bombay',
        bio:
            'School math Olympiad captain (Batch 2024); mentors Grade 5 STEM club.',
      ),
    ]);

    _alumniApps.add(
      _MutableAlumniApp(
        applicationId: 1,
        schoolId: 1,
        userId: 135,
        applicantName: 'Riya Sawant',
        applicantEmail: 'applicant.riya@aya.example.test',
        applicantPhone: '+910000000035',
        graduationYear: 2025,
        batchId: 2,
        divisionId: 2,
        status: AlumniApplicationStatus.pending,
        note:
            'Graduated in March 2025 (Roll #14, Division A). Requesting verified Alumni Directory access.',
        currentOccupation: 'B.Com Honours Student, St. Xaviers College',
        proofDocumentId: 1,
        createdAt: '2026-12-16T10:00:00Z',
      ),
    );
  }

  // ---------------------------------------------------------------------------
  // S3.4 — Staff Workflows (`Assign`, `Plan`, `Staff Workload`)
  // ---------------------------------------------------------------------------

  @override
  Future<WorkflowAssignmentsBundle> listWorkflowAssignments() async {
    await _wait();
    final session = _requireSession();
    _requireWorkflowReader(session);
    final schoolId = _resolveSchoolId(session);
    final items =
        _assignments
            .where((a) => !a.isDeleted && a.schoolId == schoolId)
            .toList()
          ..sort((a, b) => b.taskId.compareTo(a.taskId));
    return WorkflowAssignmentsBundle(
      schoolId: schoolId,
      assignments: [for (final item in items) item.toModel()],
    );
  }

  @override
  Future<WorkflowAssignment> createWorkflowAssignment({
    required String title,
    String description = '',
    WorkflowPriority priority = WorkflowPriority.medium,
    String? startDate,
    String? dueDate,
    List<int> assigneePrimeIds = const <int>[],
    List<WorkflowStepDraft> steps = const <WorkflowStepDraft>[],
  }) async {
    await _wait();
    final session = _requireSession();
    _requireWorkflowWriter(session);
    final schoolId = _resolveSchoolId(session);
    final cleanTitle = title.trim();
    if (cleanTitle.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Task title is required.',
      );
    }

    final taskId = _nextTaskId++;
    final creatorPrimeId = session.activeContext.primeId ?? session.user.userId;
    final assignees = <WorkflowAssigneeRecord>[
      WorkflowAssigneeRecord(
        peopleId: _nextPeopleId++,
        employeeId: _employeeIdForPrime(creatorPrimeId),
        primeId: creatorPrimeId,
        name: session.user.name,
        subRole:
            session.activeContext.subRole ??
            session.activeContext.role.wireValue,
        isCreator: true,
      ),
    ];

    for (final pid in assigneePrimeIds.toSet()) {
      if (pid == creatorPrimeId) continue;
      final staff = _findOrCreateStaff(schoolId, pid);
      assignees.add(
        WorkflowAssigneeRecord(
          peopleId: _nextPeopleId++,
          employeeId: staff.employeeId,
          primeId: staff.primeId,
          name: staff.name,
          subRole: staff.subRole,
        ),
      );
    }

    final stepRecords = <WorkflowStepRecord>[];
    for (var i = 0; i < steps.length; i++) {
      final st = steps[i];
      if (st.title.trim().isEmpty) continue;
      stepRecords.add(
        WorkflowStepRecord(
          stepId: _nextTaskStepId++,
          stepNumber: i + 1,
          stepTitle: st.title.trim(),
          isCompleted: st.isCompleted,
          completedAt: st.isCompleted ? _nowIso() : null,
        ),
      );
    }

    final record = _MutableAssignment(
      taskId: taskId,
      schoolId: schoolId,
      title: cleanTitle,
      description: description.trim().isEmpty ? cleanTitle : description.trim(),
      priority: priority,
      isClosed: false,
      startDate: startDate ?? _nowIso(),
      dueDate: dueDate ?? '2027-01-15T18:00:00Z',
      assignees: assignees,
      steps: stepRecords,
    );
    _assignments.add(record);
    return record.toModel();
  }

  @override
  Future<WorkflowAssignment> updateWorkflowAssignment(
    int taskId, {
    String? title,
    String? description,
    WorkflowPriority? priority,
    String? dueDate,
    bool? isClosed,
    List<int>? assigneePrimeIds,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireWorkflowWriter(session);
    final schoolId = _resolveSchoolId(session);
    final record = _findAssignmentOrFail(taskId, schoolId);

    if (title != null && title.trim().isNotEmpty) {
      record.title = title.trim();
    }
    if (description != null) {
      record.description = description.trim();
    }
    if (priority != null) {
      record.priority = priority;
    }
    if (dueDate != null && dueDate.trim().isNotEmpty) {
      record.dueDate = dueDate.trim();
    }
    if (isClosed != null) {
      record.isClosed = isClosed;
    }
    if (assigneePrimeIds != null) {
      final creators = record.assignees.where((a) => a.isCreator).toList();
      final creatorIds = creators.map((a) => a.primeId).toSet();
      final updated = List<WorkflowAssigneeRecord>.of(creators);
      for (final pid in assigneePrimeIds.toSet()) {
        if (creatorIds.contains(pid)) continue;
        final staff = _findOrCreateStaff(schoolId, pid);
        updated.add(
          WorkflowAssigneeRecord(
            peopleId: _nextPeopleId++,
            employeeId: staff.employeeId,
            primeId: staff.primeId,
            name: staff.name,
            subRole: staff.subRole,
          ),
        );
      }
      record.assignees = updated;
    }
    return record.toModel();
  }

  @override
  Future<void> deleteWorkflowAssignment(int taskId) async {
    await _wait();
    final session = _requireSession();
    _requireWorkflowWriter(session);
    final schoolId = _resolveSchoolId(session);
    final record = _findAssignmentOrFail(taskId, schoolId);
    record.isDeleted = true;
  }

  @override
  Future<WorkflowAssignment> addAssignmentStep(
    int taskId, {
    required String stepTitle,
    int? stepNumber,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireWorkflowWriter(session);
    final schoolId = _resolveSchoolId(session);
    final record = _findAssignmentOrFail(taskId, schoolId);
    final clean = stepTitle.trim();
    if (clean.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Step title is required.',
      );
    }
    record.steps.add(
      WorkflowStepRecord(
        stepId: _nextTaskStepId++,
        stepNumber: stepNumber ?? (record.steps.length + 1),
        stepTitle: clean,
        isCompleted: false,
      ),
    );
    return record.toModel();
  }

  @override
  Future<WorkflowAssignment> toggleAssignmentStep(
    int taskId,
    int stepId, {
    required bool isCompleted,
    String? stepTitle,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireWorkflowWriter(session);
    final schoolId = _resolveSchoolId(session);
    final record = _findAssignmentOrFail(taskId, schoolId);
    final idx = record.steps.indexWhere((s) => s.stepId == stepId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Assignment step not found.',
      );
    }
    final existing = record.steps[idx];
    record.steps[idx] = existing.copyWith(
      stepTitle:
          (stepTitle != null && stepTitle.trim().isNotEmpty)
              ? stepTitle.trim()
              : existing.stepTitle,
      isCompleted: isCompleted,
      completedAt: isCompleted ? _nowIso() : '',
    );
    return record.toModel();
  }

  @override
  Future<WorkflowPlansBundle> listWorkflowPlans() async {
    await _wait();
    final session = _requireSession();
    _requireWorkflowReader(session);
    final schoolId = _resolveSchoolId(session);
    final items =
        _plans.where((p) => !p.isDeleted && p.schoolId == schoolId).toList()
          ..sort((a, b) => b.planId.compareTo(a.planId));
    return WorkflowPlansBundle(
      schoolId: schoolId,
      plans: [for (final item in items) item.toModel()],
    );
  }

  @override
  Future<WorkflowPlan> createWorkflowPlan({
    required String title,
    String description = '',
    WorkflowPriority priority = WorkflowPriority.medium,
    String? startDate,
    String? dueDate,
    List<int> assigneePrimeIds = const <int>[],
    List<WorkflowStepDraft> steps = const <WorkflowStepDraft>[],
  }) async {
    await _wait();
    final session = _requireSession();
    _requireWorkflowWriter(session);
    final schoolId = _resolveSchoolId(session);
    final cleanTitle = title.trim();
    if (cleanTitle.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Plan title is required.',
      );
    }

    final planId = _nextPlanId++;
    final creatorPrimeId = session.activeContext.primeId ?? session.user.userId;
    final assignees = <WorkflowAssigneeRecord>[
      WorkflowAssigneeRecord(
        peopleId: _nextPeopleId++,
        employeeId: _employeeIdForPrime(creatorPrimeId),
        primeId: creatorPrimeId,
        name: session.user.name,
        subRole:
            session.activeContext.subRole ??
            session.activeContext.role.wireValue,
        isCreator: true,
      ),
    ];
    for (final pid in assigneePrimeIds.toSet()) {
      if (pid == creatorPrimeId) continue;
      final staff = _findOrCreateStaff(schoolId, pid);
      assignees.add(
        WorkflowAssigneeRecord(
          peopleId: _nextPeopleId++,
          employeeId: staff.employeeId,
          primeId: staff.primeId,
          name: staff.name,
          subRole: staff.subRole,
        ),
      );
    }

    final stepRecords = <WorkflowStepRecord>[];
    for (var i = 0; i < steps.length; i++) {
      final st = steps[i];
      if (st.title.trim().isEmpty) continue;
      stepRecords.add(
        WorkflowStepRecord(
          stepId: _nextPlanStepId++,
          stepNumber: i + 1,
          stepTitle: st.title.trim(),
          isCompleted: st.isCompleted,
          completedAt: st.isCompleted ? _nowIso() : null,
        ),
      );
    }

    final record = _MutablePlan(
      planId: planId,
      schoolId: schoolId,
      title: cleanTitle,
      description: description.trim().isEmpty ? cleanTitle : description.trim(),
      priority: priority,
      isClosed: false,
      startDate: startDate ?? _nowIso(),
      dueDate: dueDate ?? '2027-02-01T18:00:00Z',
      assignees: assignees,
      steps: stepRecords,
    );
    _plans.add(record);
    return record.toModel();
  }

  @override
  Future<WorkflowPlan> updateWorkflowPlan(
    int planId, {
    String? title,
    String? description,
    WorkflowPriority? priority,
    String? dueDate,
    bool? isClosed,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireWorkflowWriter(session);
    final schoolId = _resolveSchoolId(session);
    final record = _findPlanOrFail(planId, schoolId);
    if (title != null && title.trim().isNotEmpty) {
      record.title = title.trim();
    }
    if (description != null) {
      record.description = description.trim();
    }
    if (priority != null) {
      record.priority = priority;
    }
    if (dueDate != null && dueDate.trim().isNotEmpty) {
      record.dueDate = dueDate.trim();
    }
    if (isClosed != null) {
      record.isClosed = isClosed;
    }
    return record.toModel();
  }

  @override
  Future<void> deleteWorkflowPlan(int planId) async {
    await _wait();
    final session = _requireSession();
    _requireWorkflowWriter(session);
    final schoolId = _resolveSchoolId(session);
    final record = _findPlanOrFail(planId, schoolId);
    record.isDeleted = true;
  }

  @override
  Future<WorkflowPlan> addPlanStep(
    int planId, {
    required String stepTitle,
    int? stepNumber,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireWorkflowWriter(session);
    final schoolId = _resolveSchoolId(session);
    final record = _findPlanOrFail(planId, schoolId);
    final clean = stepTitle.trim();
    if (clean.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Plan step title is required.',
      );
    }
    record.steps.add(
      WorkflowStepRecord(
        stepId: _nextPlanStepId++,
        stepNumber: stepNumber ?? (record.steps.length + 1),
        stepTitle: clean,
        isCompleted: false,
      ),
    );
    return record.toModel();
  }

  @override
  Future<WorkflowPlan> togglePlanStep(
    int planId,
    int stepId, {
    required bool isCompleted,
    String? stepTitle,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireWorkflowWriter(session);
    final schoolId = _resolveSchoolId(session);
    final record = _findPlanOrFail(planId, schoolId);
    final idx = record.steps.indexWhere((s) => s.stepId == stepId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Plan step not found.',
      );
    }
    final existing = record.steps[idx];
    record.steps[idx] = existing.copyWith(
      stepTitle:
          (stepTitle != null && stepTitle.trim().isNotEmpty)
              ? stepTitle.trim()
              : existing.stepTitle,
      isCompleted: isCompleted,
      completedAt: isCompleted ? _nowIso() : '',
    );
    return record.toModel();
  }

  @override
  Future<StaffWorkloadBundle> getStaffWorkload() async {
    await _wait();
    final session = _requireSession();
    _requireWorkflowReader(session);
    final schoolId = _resolveSchoolId(session);

    final staffEntries = <StaffWorkloadEntry>[];
    final unassignedEntries = <StaffWorkloadEntry>[];

    for (final s in _roster.where((r) => r.schoolId == schoolId)) {
      if (s.subRole == 'principal') continue;
      final activeAssignCount =
          _assignments
              .where(
                (a) =>
                    !a.isDeleted &&
                    !a.isClosed &&
                    a.schoolId == schoolId &&
                    a.assignees.any(
                      (p) => !p.isCreator && p.primeId == s.primeId,
                    ),
              )
              .length;
      final activePlanCount =
          _plans
              .where(
                (p) =>
                    !p.isDeleted &&
                    !p.isClosed &&
                    p.schoolId == schoolId &&
                    p.assignees.any(
                      (m) => !m.isCreator && m.primeId == s.primeId,
                    ),
              )
              .length;
      final totalActive = activeAssignCount + activePlanCount;
      final entry = StaffWorkloadEntry(
        employeeId: s.employeeId,
        employeeRegId: s.employeeRegId,
        primeId: s.primeId,
        name: s.name,
        role: s.role,
        subRole: s.subRole,
        jobTitle: s.jobTitle,
        activeAssignments: activeAssignCount,
        activePlans: activePlanCount,
        activeTasks: totalActive,
        isUnassigned: totalActive == 0,
      );
      staffEntries.add(entry);
      if (entry.isUnassigned) {
        unassignedEntries.add(entry);
      }
    }

    return StaffWorkloadBundle(
      schoolId: schoolId,
      summary: StaffWorkloadSummary(
        totalStaff: staffEntries.length,
        assignedCount: staffEntries.length - unassignedEntries.length,
        unassignedCount: unassignedEntries.length,
      ),
      staff: staffEntries,
      unassignedStaff: unassignedEntries,
    );
  }

  // ---------------------------------------------------------------------------
  // S3.5 — 6-Tab Teacher Vacancies & 5-Tab Candidate Resume Portal
  // ---------------------------------------------------------------------------

  @override
  Future<VacanciesBundle> listVacancies({
    int? schoolId,
    VacancyRoleType? roleType,
    bool? isOpen,
  }) async {
    await _wait();
    final session = _requireSession();
    final targetSchool = schoolId ?? session.activeContext.schoolId;
    final filtered =
        _vacancies.where((v) {
            if (v.isDeleted) return false;
            if (targetSchool != null &&
                targetSchool > 0 &&
                v.schoolId != targetSchool) {
              return false;
            }
            if (roleType != null && v.roleType != roleType) return false;
            if (isOpen != null && v.isOpen != isOpen) return false;
            return true;
          }).toList()
          ..sort((a, b) => b.vacancyId.compareTo(a.vacancyId));

    return VacanciesBundle(
      schoolId: targetSchool,
      vacancies: [
        for (final v in filtered)
          v.toModel(
            applicantCount:
                _replies
                    .where((r) => !r.isDeleted && r.vacancyId == v.vacancyId)
                    .length,
          ),
      ],
    );
  }

  @override
  Future<VacancyRecord> createVacancy({
    required String title,
    String description = '',
    VacancyRoleType roleType = VacancyRoleType.teacher,
    String? employmentType,
    int? subjectId,
    int experienceYears = 0,
    String? salaryRange,
    bool isOpen = true,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireVacancyManager(
      session,
      allowGuardianTutor: roleType == VacancyRoleType.tutor,
    );
    final schoolId = _resolveSchoolId(session);
    final cleanTitle = title.trim();
    if (cleanTitle.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Vacancy title is required.',
      );
    }

    final record = _MutableVacancy(
      vacancyId: _nextVacancyId++,
      schoolId: schoolId,
      schoolTitle: session.activeSchoolName,
      title: cleanTitle,
      roleType: roleType,
      employmentType:
          (employmentType != null && employmentType.trim().isNotEmpty)
              ? employmentType.trim()
              : (roleType == VacancyRoleType.tutor
                  ? 'visiting_tutor'
                  : 'full_time'),
      subjectId: subjectId,
      subjectTitle: subjectId != null ? (demoSubjects[subjectId] ?? '') : '',
      experienceYears: experienceYears,
      salaryRange: salaryRange?.trim(),
      description: description.trim(),
      isOpen: isOpen,
      createdAt: _nowIso(),
    );
    _vacancies.add(record);
    return record.toModel(applicantCount: 0);
  }

  @override
  Future<VacancyRecord> updateVacancy(
    int vacancyId, {
    String? title,
    String? description,
    VacancyRoleType? roleType,
    String? employmentType,
    int? experienceYears,
    String? salaryRange,
    bool? isOpen,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireVacancyManager(session, allowGuardianTutor: true);
    final schoolId = _resolveSchoolId(session);
    final record = _findVacancyOrFail(vacancyId, schoolId);
    if (title != null && title.trim().isNotEmpty) record.title = title.trim();
    if (description != null) record.description = description.trim();
    if (roleType != null) record.roleType = roleType;
    if (employmentType != null && employmentType.trim().isNotEmpty) {
      record.employmentType = employmentType.trim();
    }
    if (experienceYears != null) record.experienceYears = experienceYears;
    if (salaryRange != null) {
      record.salaryRange =
          salaryRange.trim().isEmpty ? null : salaryRange.trim();
    }
    if (isOpen != null) record.isOpen = isOpen;
    return record.toModel(
      applicantCount:
          _replies
              .where((r) => !r.isDeleted && r.vacancyId == record.vacancyId)
              .length,
    );
  }

  @override
  Future<void> deleteVacancy(int vacancyId) async {
    await _wait();
    final session = _requireSession();
    _requireVacancyManager(session, allowGuardianTutor: true);
    final schoolId = _resolveSchoolId(session);
    final record = _findVacancyOrFail(vacancyId, schoolId);
    record.isDeleted = true;
  }

  @override
  Future<VacancyRepliesBundle> listVacancyReplies({
    int? vacancyId,
    VacancyReplyStatus? status,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireVacancyManager(
      session,
      allowGuardianTutor: false,
      allowTrusteeRead: true,
    );
    final schoolId = _resolveSchoolId(session);
    final schoolVacancyIds =
        _vacancies
            .where((v) => !v.isDeleted && v.schoolId == schoolId)
            .map((v) => v.vacancyId)
            .toSet();

    final items =
        _replies.where((r) {
            if (r.isDeleted || !schoolVacancyIds.contains(r.vacancyId)) {
              return false;
            }
            if (vacancyId != null && r.vacancyId != vacancyId) return false;
            if (status != null && r.status != status) return false;
            return true;
          }).toList()
          ..sort((a, b) => b.vacancyReplyId.compareTo(a.vacancyReplyId));

    return VacancyRepliesBundle(
      schoolId: schoolId,
      replies: [for (final r in items) _hydrateReply(r)],
    );
  }

  @override
  Future<VacancyReplyRecord> applyToVacancy(
    int vacancyId, {
    required String coverNote,
    int? resumeDocumentId,
  }) async {
    await _wait();
    final session = _requireSession();
    if (session.activeContext.role == AyaRole.student ||
        session.activeContext.role == AyaRole.juniorKids) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Student accounts cannot apply to faculty/staff vacancies.',
      );
    }
    final vac = _findVacancyOrFail(vacancyId, null);
    if (!vac.isOpen) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'This vacancy is closed for new applications.',
      );
    }
    final cleanNote = coverNote.trim();
    if (cleanNote.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Cover note is required.',
      );
    }

    final profile = _profiles[session.user.userId];
    final resolvedDocId = resumeDocumentId ?? profile?.resumeDocumentId;

    final existingIdx = _replies.indexWhere(
      (r) =>
          r.vacancyId == vacancyId && r.candidateUserId == session.user.userId,
    );
    if (existingIdx >= 0) {
      final existing = _replies[existingIdx];
      existing.coverNote = cleanNote;
      if (resolvedDocId != null) existing.resumeDocumentId = resolvedDocId;
      existing.isDeleted = false;
      return _hydrateReply(existing);
    }

    final reply = _MutableReply(
      vacancyReplyId: _nextReplyId++,
      vacancyId: vacancyId,
      candidateUserId: session.user.userId,
      candidateName: session.user.name,
      candidateEmail: session.user.email,
      candidatePhone: session.user.phone,
      coverNote: cleanNote,
      resumeDocumentId: resolvedDocId,
      status: VacancyReplyStatus.applied,
      appliedAt: _nowIso(),
    );
    _replies.add(reply);
    return _hydrateReply(reply);
  }

  @override
  Future<VacancyReplyRecord> shortlistApplicant(
    int replyId, {
    VacancyReplyStatus status = VacancyReplyStatus.shortlisted,
    String? interviewDate,
    String? interviewTime,
    String? interviewNotes,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireVacancyManager(session, allowGuardianTutor: false);
    final schoolId = _resolveSchoolId(session);
    final idx = _replies.indexWhere(
      (r) => !r.isDeleted && r.vacancyReplyId == replyId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Vacancy application reply not found.',
      );
    }
    final reply = _replies[idx];
    _findVacancyOrFail(reply.vacancyId, schoolId);

    reply.status = status;
    if (interviewDate != null && interviewDate.trim().isNotEmpty) {
      reply.interviewDate = interviewDate.trim();
    }
    if (interviewTime != null && interviewTime.trim().isNotEmpty) {
      reply.interviewTime = interviewTime.trim();
    }
    if (interviewNotes != null && interviewNotes.trim().isNotEmpty) {
      reply.interviewNotes = interviewNotes.trim();
    }
    return _hydrateReply(reply);
  }

  @override
  Future<List<HiringReviewRecord>> listHiringReviews({int? vacancyId}) async {
    await _wait();
    _requireSession();
    return _reviews
        .where((r) => vacancyId == null || r.vacancyId == vacancyId)
        .toList()
      ..sort((a, b) => b.reviewId.compareTo(a.reviewId));
  }

  @override
  Future<HiringReviewRecord> createHiringReview({
    required int candidateUserId,
    int? vacancyId,
    int? subjectId,
    required int rating,
    required String title,
    String description = '',
  }) async {
    await _wait();
    final session = _requireSession();
    _requireVacancyManager(session, allowGuardianTutor: true);
    final schoolId = _resolveSchoolId(session);
    if (title.trim().isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Review title is required.',
      );
    }
    final candidateName =
        _replies
            .where((r) => r.candidateUserId == candidateUserId)
            .map((r) => r.candidateName)
            .firstOrNull ??
        _profiles[candidateUserId]?.name ??
        'Candidate #$candidateUserId';
    final resolvedSubId =
        subjectId ??
        (vacancyId != null
            ? _vacancies
                .where((v) => v.vacancyId == vacancyId)
                .map((v) => v.subjectId)
                .firstOrNull
            : null);

    final review = HiringReviewRecord(
      reviewId: _nextReviewId++,
      schoolId: schoolId,
      vacancyId: vacancyId,
      candidateUserId: candidateUserId,
      candidateName: candidateName,
      reviewerUserId: session.user.userId,
      reviewerName: session.user.name,
      subjectId: resolvedSubId,
      subjectTitle:
          resolvedSubId != null ? (demoSubjects[resolvedSubId] ?? '') : '',
      rating: rating.clamp(1, 5),
      title: title.trim(),
      description: description.trim(),
      createdAt: _nowIso(),
    );
    _reviews.insert(0, review);
    return review;
  }

  @override
  Future<VacancyMessagesBundle> listVacancyMessages(int vacancyId) async {
    await _wait();
    _requireSession();
    final vac = _findVacancyOrFail(vacancyId, null);
    final msgs =
        _messages.where((m) => m.vacancyId == vacancyId).toList()
          ..sort((a, b) => a.messageId.compareTo(b.messageId));
    return VacancyMessagesBundle(
      vacancyId: vacancyId,
      vacancyTitle: vac.title,
      messages: msgs,
    );
  }

  @override
  Future<VacancyMessageRecord> postVacancyMessage(
    int vacancyId, {
    required String message,
    int? vacancyReplyId,
  }) async {
    await _wait();
    final session = _requireSession();
    final vac = _findVacancyOrFail(vacancyId, null);
    final clean = message.trim();
    if (clean.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Message text is required.',
      );
    }
    final role = session.activeContext.role;
    final isSchoolStaff =
        session.activeContext.schoolId == vac.schoolId &&
        (role == AyaRole.principal ||
            role == AyaRole.schoolAdmin ||
            role == AyaRole.mainAdmin ||
            role == AyaRole.staff);

    final record = VacancyMessageRecord(
      messageId: _nextMessageId++,
      threadId: vacancyReplyId ?? 1,
      vacancyId: vacancyId,
      senderUserId: session.user.userId,
      senderName: session.user.name,
      isCandidate: !isSchoolStaff,
      message: clean,
      createdAt: _nowIso(),
    );
    _messages.add(record);
    return record;
  }

  @override
  Future<CandidateProfile> getCandidateProfile() async {
    await _wait();
    final session = _requireSession();
    return _buildCandidateProfile(session);
  }

  @override
  Future<CandidateProfile> saveCandidateProfile({
    String bio = '',
    String highestQualification = '',
    int experienceYears = 0,
    String lastJob = '',
    VacancyRoleType preferredRoleType = VacancyRoleType.teacher,
    String? expectedSalaryRange,
    int? resumeDocumentId,
    bool includeResumeDocumentId = false,
    List<int>? subjectIds,
  }) async {
    await _wait();
    final session = _requireSession();
    if (session.activeContext.role == AyaRole.student ||
        session.activeContext.role == AyaRole.juniorKids) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Student accounts cannot create candidate hiring profiles.',
      );
    }
    final uid = session.user.userId;
    final existing = _profiles[uid];
    final nextDocId =
        (includeResumeDocumentId || resumeDocumentId != null)
            ? resumeDocumentId
            : existing?.resumeDocumentId;
    final nextSubjects =
        subjectIds != null
            ? List<int>.of(subjectIds.toSet())
            : (existing?.subjectIds ?? const <int>[]);

    _profiles[uid] = _MutableCandidateProfile(
      userId: uid,
      name: session.user.name,
      email: session.user.email,
      bio: bio.trim(),
      highestQualification: highestQualification.trim(),
      experienceYears: experienceYears,
      lastJob: lastJob.trim(),
      preferredRoleType: preferredRoleType,
      expectedSalaryRange:
          (expectedSalaryRange != null && expectedSalaryRange.trim().isNotEmpty)
              ? expectedSalaryRange.trim()
              : null,
      resumeDocumentId: nextDocId,
      subjectIds: nextSubjects,
    );
    return _buildCandidateProfile(session);
  }

  // ---------------------------------------------------------------------------
  // S3.6 — Alumni Management (`Directory`, `Batches`, `Join Applications`)
  // ---------------------------------------------------------------------------

  @override
  Future<AlumniBatchesBundle> listAlumniBatches({int? schoolId}) async {
    await _wait();
    final session = _requireSession();
    final targetSchool = schoolId ?? _resolveSchoolId(session);
    final items =
        _batches.where((b) => b.schoolId == targetSchool).toList()
          ..sort((a, b) {
            final gyCmp = (b.graduationYear ?? 0).compareTo(
              a.graduationYear ?? 0,
            );
            return gyCmp != 0 ? gyCmp : b.batchId.compareTo(a.batchId);
          });
    return AlumniBatchesBundle(
      schoolId: targetSchool,
      batches: [
        for (final b in items)
          b.toModel(
            alumniCount:
                _alumniDirectory
                    .where(
                      (m) =>
                          m.schoolId == targetSchool && m.batchId == b.batchId,
                    )
                    .length,
          ),
      ],
    );
  }

  @override
  Future<AlumniBatchRecord> createAlumniBatch({
    required int graduationYear,
    String? className,
    String description = '',
    String? classAbb,
    List<AlumniDivisionDraft>? divisions,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireAlumniAdmin(session);
    final schoolId = _resolveSchoolId(session);
    if (graduationYear < 1950 || graduationYear > 2100) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Graduation year must be between 1950 and 2100.',
      );
    }

    final resolvedName =
        (className != null && className.trim().isNotEmpty)
            ? className.trim()
            : 'Class of $graduationYear';
    final resolvedAbb =
        (classAbb != null && classAbb.trim().isNotEmpty)
            ? classAbb.trim().toUpperCase()
            : 'A${'$graduationYear'.substring(2)}';
    final divRecords = <AlumniDivisionRecord>[];
    if (divisions != null && divisions.isNotEmpty) {
      for (final d in divisions) {
        if (d.divisionName.trim().isEmpty) continue;
        divRecords.add(
          AlumniDivisionRecord(
            divisionId: _nextDivisionId++,
            divisionName: d.divisionName.trim(),
            divisionAbb:
                (d.divisionAbb != null && d.divisionAbb!.trim().isNotEmpty)
                    ? d.divisionAbb!.trim().toUpperCase()
                    : '${'$graduationYear'.substring(2)}A',
          ),
        );
      }
    } else {
      divRecords.add(
        AlumniDivisionRecord(
          divisionId: _nextDivisionId++,
          divisionName: 'Batch $graduationYear - Division A',
          divisionAbb: '${'$graduationYear'.substring(2)}A',
        ),
      );
    }

    final batch = _MutableAlumniBatch(
      batchId: _nextBatchId++,
      schoolId: schoolId,
      graduationYear: graduationYear,
      className: resolvedName,
      description: description.trim(),
      classAbb: resolvedAbb,
      divisions: divRecords,
    );
    _batches.add(batch);
    return batch.toModel(alumniCount: 0);
  }

  @override
  Future<AlumniBatchRecord> updateAlumniBatch(
    int batchId, {
    int? graduationYear,
    String? className,
    String? description,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireAlumniAdmin(session);
    final schoolId = _resolveSchoolId(session);
    final batch = _batches.firstWhere(
      (b) => b.batchId == batchId && b.schoolId == schoolId,
      orElse:
          () =>
              throw const ApiException(
                statusCode: 404,
                code: 'not_found',
                message: 'Alumni batch not found.',
              ),
    );
    if (graduationYear != null) batch.graduationYear = graduationYear;
    if (className != null && className.trim().isNotEmpty) {
      batch.className = className.trim();
    }
    if (description != null) batch.description = description.trim();
    return batch.toModel(
      alumniCount:
          _alumniDirectory
              .where(
                (m) => m.schoolId == schoolId && m.batchId == batch.batchId,
              )
              .length,
    );
  }

  @override
  Future<AlumniApplicationsBundle> listAlumniApplications({
    AlumniApplicationStatus? status,
  }) async {
    await _wait();
    final session = _requireSession();
    final isAdmin = _isAlumniAdminOrTrustee(session);
    final schoolId = _resolveSchoolId(session);

    final filtered =
        _alumniApps.where((a) {
            if (isAdmin) {
              if (a.schoolId != schoolId) return false;
            } else {
              if (a.userId != session.user.userId) return false;
            }
            if (status != null && a.status != status) return false;
            return true;
          }).toList()
          ..sort((a, b) => b.applicationId.compareTo(a.applicationId));

    return AlumniApplicationsBundle(
      schoolId: schoolId,
      applications: [for (final a in filtered) _hydrateAlumniApp(a)],
    );
  }

  @override
  Future<AlumniApplicationRecord> submitAlumniApplication({
    int? schoolId,
    required int graduationYear,
    int? batchId,
    int? divisionId,
    required String note,
    String? currentOccupation,
    int? proofDocumentId,
  }) async {
    await _wait();
    final session = _requireSession();
    final targetSchool = schoolId ?? _resolveSchoolId(session);
    if (note.trim().isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Verification note is required.',
      );
    }

    final matchedBatch =
        batchId != null
            ? _batches.where((b) => b.batchId == batchId).firstOrNull
            : _batches
                .where(
                  (b) =>
                      b.schoolId == targetSchool &&
                      b.graduationYear == graduationYear,
                )
                .firstOrNull;

    final app = _MutableAlumniApp(
      applicationId: _nextAlumniAppId++,
      schoolId: targetSchool,
      userId: session.user.userId,
      applicantName: session.user.name,
      applicantEmail: session.user.email,
      applicantPhone: session.user.phone,
      graduationYear: graduationYear,
      batchId: matchedBatch?.batchId ?? batchId,
      divisionId: divisionId ?? matchedBatch?.divisions.firstOrNull?.divisionId,
      status: AlumniApplicationStatus.pending,
      note: note.trim(),
      currentOccupation: currentOccupation?.trim(),
      proofDocumentId: proofDocumentId,
      createdAt: _nowIso(),
    );
    _alumniApps.insert(0, app);
    return _hydrateAlumniApp(app);
  }

  @override
  Future<AlumniApplicationDecisionResult> decideAlumniApplication(
    int applicationId, {
    required String decision,
    int? graduationYear,
    int? batchId,
    int? divisionId,
    String? higherEducation,
    bool isFeaturedAlumni = false,
    String? reasonRejected,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireAlumniAdmin(session);
    final schoolId = _resolveSchoolId(session);

    final app = _alumniApps.firstWhere(
      (a) => a.applicationId == applicationId && a.schoolId == schoolId,
      orElse:
          () =>
              throw const ApiException(
                statusCode: 404,
                code: 'not_found',
                message: 'Alumni application not found.',
              ),
    );

    final normalized = decision.trim().toLowerCase();
    if (normalized == 'reject') {
      app.status = AlumniApplicationStatus.rejected;
      app.reasonRejected =
          (reasonRejected != null && reasonRejected.trim().isNotEmpty)
              ? reasonRejected.trim()
              : 'Graduation record could not be verified';
      return AlumniApplicationDecisionResult(
        decision: 'reject',
        exStudentId: null,
        application: _hydrateAlumniApp(app),
      );
    }

    app.status = AlumniApplicationStatus.approved;
    app.reasonRejected = null;
    if (graduationYear != null) app.graduationYear = graduationYear;
    if (batchId != null) app.batchId = batchId;
    if (divisionId != null) app.divisionId = divisionId;

    final resolvedBatch =
        app.batchId != null
            ? _batches.where((b) => b.batchId == app.batchId).firstOrNull
            : _batches
                .where(
                  (b) =>
                      b.schoolId == schoolId &&
                      b.graduationYear == app.graduationYear,
                )
                .firstOrNull;
    final resolvedDivName =
        resolvedBatch?.divisions
            .where(
              (d) => app.divisionId == null || d.divisionId == app.divisionId,
            )
            .map((d) => d.divisionName)
            .firstOrNull ??
        '';

    final existingIdx = _alumniDirectory.indexWhere(
      (m) => m.schoolId == schoolId && m.email == app.applicantEmail,
    );
    final exId =
        existingIdx >= 0
            ? _alumniDirectory[existingIdx].exStudentId
            : _nextExStudentId++;
    final member = AlumniMemberRecord(
      exStudentId: exId,
      schoolId: schoolId,
      primeId: app.userId,
      name: app.applicantName,
      graduationYear: app.graduationYear ?? resolvedBatch?.graduationYear,
      batchId: resolvedBatch?.batchId ?? app.batchId,
      batchName: resolvedBatch?.className ?? '',
      divisionName: resolvedDivName,
      email: app.applicantEmail,
      phone: app.applicantPhone,
      isFeaturedAlumni: isFeaturedAlumni,
      currentOccupation: app.currentOccupation,
      higherEducation: higherEducation?.trim(),
      bio: app.note,
    );
    if (existingIdx >= 0) {
      _alumniDirectory[existingIdx] = member;
    } else {
      _alumniDirectory.insert(0, member);
    }

    return AlumniApplicationDecisionResult(
      decision: 'approve',
      exStudentId: exId,
      application: _hydrateAlumniApp(app),
    );
  }

  @override
  Future<AlumniDirectoryBundle> listAlumniDirectory({
    int? graduationYear,
    String? query,
    int? schoolId,
  }) async {
    await _wait();
    final session = _requireSession();
    final targetSchool = schoolId ?? _resolveSchoolId(session);
    final needle = (query ?? '').trim().toLowerCase();

    final items =
        _alumniDirectory.where((m) {
            if (m.schoolId != targetSchool) return false;
            if (graduationYear != null && m.graduationYear != graduationYear) {
              return false;
            }
            if (needle.isNotEmpty) {
              final hay =
                  [
                    m.name,
                    m.currentOccupation ?? '',
                    m.higherEducation ?? '',
                    m.batchName,
                  ].join(' ').toLowerCase();
              if (!hay.contains(needle)) return false;
            }
            return true;
          }).toList()
          ..sort((a, b) {
            final gyCmp = (b.graduationYear ?? 0).compareTo(
              a.graduationYear ?? 0,
            );
            return gyCmp != 0 ? gyCmp : b.exStudentId.compareTo(a.exStudentId);
          });

    return AlumniDirectoryBundle(schoolId: targetSchool, alumni: items);
  }

  // ---------------------------------------------------------------------------
  // Internal Hydration & RBAC Helpers
  // ---------------------------------------------------------------------------

  VacancyReplyRecord _hydrateReply(_MutableReply r) {
    final vac = _vacancies.where((v) => v.vacancyId == r.vacancyId).firstOrNull;
    final prof = _profiles[r.candidateUserId];
    final docId = r.resumeDocumentId ?? prof?.resumeDocumentId;
    return VacancyReplyRecord(
      vacancyReplyId: r.vacancyReplyId,
      vacancyId: r.vacancyId,
      vacancyTitle: vac?.title ?? 'Vacancy #${r.vacancyId}',
      roleType: vac?.roleType ?? VacancyRoleType.teacher,
      candidateUserId: r.candidateUserId,
      candidateName: r.candidateName,
      candidateEmail: r.candidateEmail,
      candidatePhone: r.candidatePhone,
      highestQualification: prof?.highestQualification,
      experienceYears: prof?.experienceYears ?? 0,
      coverNote: r.coverNote,
      resumeDocumentId: docId,
      resumePreviewUrl:
          docId != null ? '/api/v1/dms/documents/$docId/preview' : null,
      status: r.status,
      interviewDate: r.interviewDate,
      interviewTime: r.interviewTime,
      interviewNotes: r.interviewNotes,
      appliedAt: r.appliedAt,
    );
  }

  CandidateProfile _buildCandidateProfile(Session session) {
    final uid = session.user.userId;
    final prof = _profiles[uid];
    final subIds = prof?.subjectIds ?? const <int>[];
    final subjects = <CandidateSubjectExpertise>[
      for (final sid in subIds)
        CandidateSubjectExpertise(
          subjectId: sid,
          subjectTitle: demoSubjects[sid] ?? 'Subject #$sid',
          experienceYears: prof?.experienceYears ?? 0,
        ),
    ];
    final applied =
        _replies.where((r) => !r.isDeleted && r.candidateUserId == uid).map((
            r,
          ) {
            final vac =
                _vacancies.where((v) => v.vacancyId == r.vacancyId).firstOrNull;
            return CandidateAppliedPost(
              vacancyReplyId: r.vacancyReplyId,
              vacancyId: r.vacancyId,
              schoolId: vac?.schoolId,
              schoolTitle: vac?.schoolTitle ?? 'Aya Demo Academy',
              vacancyTitle: vac?.title ?? 'Vacancy #${r.vacancyId}',
              roleType: vac?.roleType ?? VacancyRoleType.teacher,
              status: r.status,
              coverNote: r.coverNote,
              resumeDocumentId: r.resumeDocumentId,
              interviewDate: r.interviewDate,
              appliedAt: r.appliedAt,
            );
          }).toList()
          ..sort((a, b) => b.vacancyReplyId.compareTo(a.vacancyReplyId));
    final candidateReviews =
        _reviews.where((rv) => rv.candidateUserId == uid).toList();
    final resumeDocId = prof?.resumeDocumentId;

    return CandidateProfile(
      userId: uid,
      name: session.user.name,
      email: session.user.email,
      bio: prof?.bio ?? '',
      highestQualification: prof?.highestQualification ?? '',
      experienceYears: prof?.experienceYears ?? 0,
      lastJob: prof?.lastJob ?? '',
      preferredRoleType: prof?.preferredRoleType ?? VacancyRoleType.teacher,
      expectedSalaryRange: prof?.expectedSalaryRange,
      resumeDocumentId: resumeDocId,
      resumeDocument:
          resumeDocId == null
              ? null
              : CandidateResumeSummary(
                documentId: resumeDocId,
                title: 'Candidate Resume • ${session.user.name}',
                category: 'resume',
                previewUrl: '/api/v1/dms/documents/$resumeDocId/preview',
              ),
      subjectIds: subIds,
      subjects: subjects,
      appliedPosts: applied,
      reviews: candidateReviews,
    );
  }

  AlumniApplicationRecord _hydrateAlumniApp(_MutableAlumniApp a) {
    final batch =
        a.batchId != null
            ? _batches.where((b) => b.batchId == a.batchId).firstOrNull
            : null;
    return AlumniApplicationRecord(
      applicationId: a.applicationId,
      schoolId: a.schoolId,
      userId: a.userId,
      applicantName: a.applicantName,
      applicantEmail: a.applicantEmail,
      applicantPhone: a.applicantPhone,
      graduationYear: a.graduationYear,
      batchId: a.batchId,
      batchName: batch?.className ?? '',
      divisionId: a.divisionId,
      status: a.status,
      note: a.note,
      currentOccupation: a.currentOccupation,
      proofDocumentId: a.proofDocumentId,
      reasonRejected: a.reasonRejected,
      createdAt: a.createdAt,
    );
  }

  _MutableAssignment _findAssignmentOrFail(int taskId, int schoolId) {
    return _assignments.firstWhere(
      (a) => !a.isDeleted && a.taskId == taskId && a.schoolId == schoolId,
      orElse:
          () =>
              throw const ApiException(
                statusCode: 404,
                code: 'not_found',
                message: 'Workflow assignment not found.',
              ),
    );
  }

  _MutablePlan _findPlanOrFail(int planId, int schoolId) {
    return _plans.firstWhere(
      (p) => !p.isDeleted && p.planId == planId && p.schoolId == schoolId,
      orElse:
          () =>
              throw const ApiException(
                statusCode: 404,
                code: 'not_found',
                message: 'Workflow plan not found.',
              ),
    );
  }

  _MutableVacancy _findVacancyOrFail(int vacancyId, int? schoolId) {
    final vac = _vacancies.firstWhere(
      (v) => !v.isDeleted && v.vacancyId == vacancyId,
      orElse:
          () =>
              throw const ApiException(
                statusCode: 404,
                code: 'not_found',
                message: 'Vacancy not found.',
              ),
    );
    if (schoolId != null && vac.schoolId != schoolId) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_school_access',
        message: 'Vacancy belongs to another school.',
      );
    }
    return vac;
  }

  int _employeeIdForPrime(int primeId) {
    return _roster
            .where((r) => r.primeId == primeId)
            .map((r) => r.employeeId)
            .firstOrNull ??
        2;
  }

  _MutableRosterStaff _findOrCreateStaff(int schoolId, int primeId) {
    final existing =
        _roster
            .where((r) => r.schoolId == schoolId && r.primeId == primeId)
            .firstOrNull;
    if (existing != null) return existing;
    final created = _MutableRosterStaff(
      employeeId: 100 + primeId,
      employeeRegId: 'EMP-S$schoolId-P$primeId',
      primeId: primeId,
      schoolId: schoolId,
      name: 'Staff #$primeId',
      role: 'staff',
      subRole: 'staff_type_a',
      jobTitle: 'Campus Staff',
    );
    _roster.add(created);
    return created;
  }

  Session _requireSession() {
    final s = _authApi.currentSession;
    if (s == null) {
      throw const ApiException(
        statusCode: 401,
        code: 'unauthenticated',
        message: 'Sign in required.',
      );
    }
    return s;
  }

  int _resolveSchoolId(Session session) {
    return session.activeContext.schoolId ??
        session.memberships.firstOrNull?.schoolId ??
        1;
  }

  void _requireWorkflowReader(Session session) {
    final role = session.activeContext.role;
    if (role == AyaRole.teacher ||
        role == AyaRole.staff ||
        role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin ||
        role == AyaRole.trustee) {
      return;
    }
    throw const ApiException(
      statusCode: 403,
      code: 'forbidden_role',
      message: 'Staff workflows require faculty or back-office privileges.',
    );
  }

  void _requireWorkflowWriter(Session session) {
    final role = session.activeContext.role;
    if (role == AyaRole.teacher ||
        role == AyaRole.staff ||
        role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin) {
      return;
    }
    throw const ApiException(
      statusCode: 403,
      code: 'forbidden_role',
      message: 'Modifying workflows requires faculty or admin privileges.',
    );
  }

  void _requireVacancyManager(
    Session session, {
    required bool allowGuardianTutor,
    bool allowTrusteeRead = false,
  }) {
    final role = session.activeContext.role;
    final sub = (session.activeContext.subRole ?? '').toLowerCase();
    if (role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin) {
      return;
    }
    if (role == AyaRole.staff &&
        (sub == 'staff_type_b' ||
            sub == 'staff_type_d' ||
            sub == 'staff_type_a')) {
      return;
    }
    if (allowGuardianTutor && role == AyaRole.guardian) return;
    if (allowTrusteeRead && role == AyaRole.trustee) return;
    throw const ApiException(
      statusCode: 403,
      code: 'forbidden_role',
      message: 'Insufficient privileges to manage school vacancies.',
    );
  }

  bool _isAlumniAdminOrTrustee(Session session) {
    final role = session.activeContext.role;
    final sub = (session.activeContext.subRole ?? '').toLowerCase();
    return role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin ||
        role == AyaRole.trustee ||
        (role == AyaRole.staff && sub == 'staff_type_a');
  }

  void _requireAlumniAdmin(Session session) {
    final role = session.activeContext.role;
    final sub = (session.activeContext.subRole ?? '').toLowerCase();
    if (role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin ||
        (role == AyaRole.staff && sub == 'staff_type_a')) {
      return;
    }
    throw const ApiException(
      statusCode: 403,
      code: 'forbidden_role',
      message:
          'Managing alumni batches and approvals requires Registrar (StaffTypeA), Principal, or School Admin.',
    );
  }

  Future<void> _wait() async {
    if (latency > Duration.zero) {
      await Future<void>.delayed(latency);
    }
  }

  static String _nowIso() => DateTime.now().toUtc().toIso8601String();
}

final class _MutableRosterStaff {
  const _MutableRosterStaff({
    required this.employeeId,
    required this.employeeRegId,
    required this.primeId,
    required this.schoolId,
    required this.name,
    required this.role,
    required this.subRole,
    required this.jobTitle,
  });

  final int employeeId;
  final String employeeRegId;
  final int primeId;
  final int schoolId;
  final String name;
  final String role;
  final String subRole;
  final String jobTitle;
}

final class _MutableAssignment {
  _MutableAssignment({
    required this.taskId,
    required this.schoolId,
    required this.title,
    required this.description,
    required this.priority,
    required this.isClosed,
    this.startDate,
    this.dueDate,
    required this.assignees,
    required this.steps,
  });

  final int taskId;
  final int schoolId;
  String title;
  String description;
  WorkflowPriority priority;
  bool isClosed;
  bool isDeleted = false;
  String? startDate;
  String? dueDate;
  List<WorkflowAssigneeRecord> assignees;
  final List<WorkflowStepRecord> steps;

  WorkflowAssignment toModel() {
    final total = steps.length;
    final done = steps.where((s) => s.isCompleted).length;
    final pct =
        total > 0 ? ((done / total) * 100).round() : (isClosed ? 100 : 0);
    return WorkflowAssignment(
      taskId: taskId,
      schoolId: schoolId,
      title: title,
      description: description,
      priority: priority,
      isClosed: isClosed,
      startDate: startDate,
      dueDate: dueDate,
      assignees: List<WorkflowAssigneeRecord>.unmodifiable(assignees),
      steps: List<WorkflowStepRecord>.unmodifiable(steps),
      totalSteps: total,
      completedSteps: done,
      progressPercent: pct,
    );
  }
}

final class _MutablePlan {
  _MutablePlan({
    required this.planId,
    required this.schoolId,
    required this.title,
    required this.description,
    required this.priority,
    required this.isClosed,
    this.startDate,
    this.dueDate,
    required this.assignees,
    required this.steps,
  });

  final int planId;
  final int schoolId;
  String title;
  String description;
  WorkflowPriority priority;
  bool isClosed;
  bool isDeleted = false;
  String? startDate;
  String? dueDate;
  List<WorkflowAssigneeRecord> assignees;
  final List<WorkflowStepRecord> steps;

  WorkflowPlan toModel() {
    final total = steps.length;
    final done = steps.where((s) => s.isCompleted).length;
    final pct =
        total > 0 ? ((done / total) * 100).round() : (isClosed ? 100 : 0);
    return WorkflowPlan(
      planId: planId,
      schoolId: schoolId,
      title: title,
      description: description,
      priority: priority,
      isClosed: isClosed,
      startDate: startDate,
      dueDate: dueDate,
      assignees: List<WorkflowAssigneeRecord>.unmodifiable(assignees),
      steps: List<WorkflowStepRecord>.unmodifiable(steps),
      totalSteps: total,
      completedSteps: done,
      progressPercent: pct,
    );
  }
}

final class _MutableVacancy {
  _MutableVacancy({
    required this.vacancyId,
    required this.schoolId,
    required this.schoolTitle,
    required this.title,
    required this.roleType,
    required this.employmentType,
    this.subjectId,
    this.subjectTitle = '',
    required this.experienceYears,
    this.salaryRange,
    required this.description,
    required this.isOpen,
    this.createdAt,
  });

  final int vacancyId;
  final int schoolId;
  final String schoolTitle;
  String title;
  VacancyRoleType roleType;
  String employmentType;
  int? subjectId;
  String subjectTitle;
  int experienceYears;
  String? salaryRange;
  String description;
  bool isOpen;
  bool isDeleted = false;
  final String? createdAt;

  VacancyRecord toModel({required int applicantCount}) => VacancyRecord(
    vacancyId: vacancyId,
    schoolId: schoolId,
    schoolTitle: schoolTitle,
    title: title,
    roleType: roleType,
    employmentType: employmentType,
    subjectId: subjectId,
    subjectTitle: subjectTitle,
    experienceYears: experienceYears,
    salaryRange: salaryRange,
    description: description,
    isOpen: isOpen,
    numberOfApplicants: applicantCount,
    createdAt: createdAt,
  );
}

final class _MutableReply {
  _MutableReply({
    required this.vacancyReplyId,
    required this.vacancyId,
    required this.candidateUserId,
    required this.candidateName,
    this.candidateEmail,
    this.candidatePhone,
    required this.coverNote,
    this.resumeDocumentId,
    required this.status,
    this.interviewDate,
    this.interviewTime,
    this.interviewNotes,
    this.appliedAt,
  });

  final int vacancyReplyId;
  final int vacancyId;
  final int candidateUserId;
  final String candidateName;
  final String? candidateEmail;
  final String? candidatePhone;
  String coverNote;
  int? resumeDocumentId;
  VacancyReplyStatus status;
  String? interviewDate;
  String? interviewTime;
  String? interviewNotes;
  bool isDeleted = false;
  final String? appliedAt;
}

final class _MutableCandidateProfile {
  _MutableCandidateProfile({
    required this.userId,
    required this.name,
    required this.email,
    required this.bio,
    required this.highestQualification,
    required this.experienceYears,
    required this.lastJob,
    required this.preferredRoleType,
    this.expectedSalaryRange,
    this.resumeDocumentId,
    required this.subjectIds,
  });

  final int userId;
  final String name;
  final String email;
  final String bio;
  final String highestQualification;
  final int experienceYears;
  final String lastJob;
  final VacancyRoleType preferredRoleType;
  final String? expectedSalaryRange;
  final int? resumeDocumentId;
  final List<int> subjectIds;
}

final class _MutableAlumniBatch {
  _MutableAlumniBatch({
    required this.batchId,
    required this.schoolId,
    this.graduationYear,
    required this.className,
    required this.description,
    required this.classAbb,
    required this.divisions,
  });

  final int batchId;
  final int schoolId;
  int? graduationYear;
  String className;
  String description;
  String classAbb;
  final List<AlumniDivisionRecord> divisions;

  AlumniBatchRecord toModel({required int alumniCount}) => AlumniBatchRecord(
    batchId: batchId,
    schoolId: schoolId,
    graduationYear: graduationYear,
    className: className,
    description: description,
    classAbb: classAbb,
    alumniCount: alumniCount,
    divisions: List<AlumniDivisionRecord>.unmodifiable(divisions),
  );
}

final class _MutableAlumniApp {
  _MutableAlumniApp({
    required this.applicationId,
    required this.schoolId,
    required this.userId,
    required this.applicantName,
    this.applicantEmail,
    this.applicantPhone,
    this.graduationYear,
    this.batchId,
    this.divisionId,
    required this.status,
    required this.note,
    this.currentOccupation,
    this.proofDocumentId,
    this.createdAt,
  });

  final int applicationId;
  final int schoolId;
  final int userId;
  final String applicantName;
  final String? applicantEmail;
  final String? applicantPhone;
  int? graduationYear;
  int? batchId;
  int? divisionId;
  AlumniApplicationStatus status;
  final String note;
  final String? currentOccupation;
  final int? proofDocumentId;
  String? reasonRejected;
  final String? createdAt;
}
