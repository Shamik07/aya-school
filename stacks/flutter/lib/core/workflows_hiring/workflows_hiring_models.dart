import 'package:aya_ui/aya_ui.dart';

// =============================================================================
// S3.4 — STAFF WORKFLOW HUB (`Assign`, `Plan`, `Staff Workload`)
// =============================================================================

enum WorkflowPriority {
  low('low', 'Low'),
  medium('medium', 'Medium'),
  high('high', 'High'),
  urgent('urgent', 'Urgent');

  const WorkflowPriority(this.wireValue, this.label);

  final String wireValue;
  final String label;

  AppStatusTone get statusTone => switch (this) {
    WorkflowPriority.low => AppStatusTone.neutral,
    WorkflowPriority.medium => AppStatusTone.primary,
    WorkflowPriority.high => AppStatusTone.warning,
    WorkflowPriority.urgent => AppStatusTone.error,
  };

  static WorkflowPriority fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final p in WorkflowPriority.values) {
      if (p.wireValue == normalized) return p;
    }
    return WorkflowPriority.medium;
  }
}

final class WorkflowStepDraft {
  const WorkflowStepDraft({required this.title, this.isCompleted = false});

  final String title;
  final bool isCompleted;

  Map<String, dynamic> toJson() => <String, dynamic>{
    'step_title': title.trim(),
    'is_completed': isCompleted,
  };
}

final class WorkflowStepRecord {
  const WorkflowStepRecord({
    required this.stepId,
    required this.stepNumber,
    required this.stepTitle,
    required this.isCompleted,
    this.completedAt,
  });

  final int stepId;
  final int stepNumber;
  final String stepTitle;
  final bool isCompleted;
  final String? completedAt;

  AppWorkflowStepItem toChecklistItem() => AppWorkflowStepItem(
    id: '$stepId',
    title: stepTitle,
    subtitle:
        isCompleted && completedAt != null && completedAt!.isNotEmpty
            ? 'Completed ${_shortDate(completedAt!)}'
            : null,
    isCompleted: isCompleted,
  );

  WorkflowStepRecord copyWith({
    int? stepId,
    int? stepNumber,
    String? stepTitle,
    bool? isCompleted,
    String? completedAt,
  }) => WorkflowStepRecord(
    stepId: stepId ?? this.stepId,
    stepNumber: stepNumber ?? this.stepNumber,
    stepTitle: stepTitle ?? this.stepTitle,
    isCompleted: isCompleted ?? this.isCompleted,
    completedAt: completedAt ?? this.completedAt,
  );

  factory WorkflowStepRecord.fromJson(Map<String, dynamic> json) {
    return WorkflowStepRecord(
      stepId: _readInt(
        json['step_id'] ?? json['assign_step_id'] ?? json['plan_step_id'],
      ),
      stepNumber: _readInt(json['step_number'], fallback: 1),
      stepTitle:
          ((json['step_title'] ?? json['title']) as String?)?.trim() ?? '',
      isCompleted:
          json['is_completed'] == true ||
          json['is_completed'] == 1 ||
          json['is_step_completed'] == true ||
          json['is_step_completed'] == 1,
      completedAt: (json['completed_at'] as String?)?.trim(),
    );
  }
}

final class WorkflowAssigneeRecord {
  const WorkflowAssigneeRecord({
    required this.peopleId,
    required this.employeeId,
    required this.primeId,
    required this.name,
    this.subRole,
    this.isCreator = false,
  });

  final int peopleId;
  final int employeeId;
  final int primeId;
  final String name;
  final String? subRole;
  final bool isCreator;

  AyaStaffDepartment? get staffDepartment =>
      resolveDepartmentFromSubRole(subRole);

  factory WorkflowAssigneeRecord.fromJson(Map<String, dynamic> json) {
    return WorkflowAssigneeRecord(
      peopleId: _readInt(
        json['assign_task_people_id'] ??
            json['plan_people_id'] ??
            json['people_id'],
      ),
      employeeId: _readInt(json['employee_id']),
      primeId: _readInt(json['prime_id']),
      name: (json['name'] as String?)?.trim() ?? 'Staff Member',
      subRole: (json['sub_role'] as String?)?.trim(),
      isCreator: json['is_creator'] == true || json['is_creator'] == 1,
    );
  }
}

final class WorkflowAssignment {
  const WorkflowAssignment({
    required this.taskId,
    required this.schoolId,
    required this.title,
    required this.description,
    required this.priority,
    required this.isClosed,
    this.startDate,
    this.dueDate,
    this.assignees = const <WorkflowAssigneeRecord>[],
    this.steps = const <WorkflowStepRecord>[],
    required this.totalSteps,
    required this.completedSteps,
    required this.progressPercent,
  });

  final int taskId;
  final int schoolId;
  final String title;
  final String description;
  final WorkflowPriority priority;
  final bool isClosed;
  final String? startDate;
  final String? dueDate;
  final List<WorkflowAssigneeRecord> assignees;
  final List<WorkflowStepRecord> steps;
  final int totalSteps;
  final int completedSteps;
  final int progressPercent;

  String get statusLabel =>
      isClosed
          ? 'Closed'
          : (totalSteps > 0 && completedSteps == totalSteps
              ? 'Ready to Close'
              : 'Open');

  AppStatusTone get statusTone =>
      isClosed ? AppStatusTone.neutral : AppStatusTone.primary;

  String? get formattedDueDate =>
      dueDate == null || dueDate!.isEmpty
          ? null
          : 'Due ${_shortDate(dueDate!)}';

  List<String> get assigneeLabels => [
    for (final a in assignees)
      if (!a.isCreator || assignees.length == 1) a.name,
  ];

  List<AppWorkflowStepItem> get checklistItems => [
    for (final s in steps) s.toChecklistItem(),
  ];

  factory WorkflowAssignment.fromJson(Map<String, dynamic> json) {
    final rawAssignees = json['assignees'] as List<dynamic>? ?? const [];
    final rawSteps = json['steps'] as List<dynamic>? ?? const [];
    final steps = <WorkflowStepRecord>[
      for (final s in rawSteps)
        if (s is Map<String, dynamic>) WorkflowStepRecord.fromJson(s),
    ];
    final doneCount = steps.where((s) => s.isCompleted).length;
    final total =
        json['total_steps'] != null
            ? _readInt(json['total_steps'])
            : steps.length;
    final completed =
        json['completed_steps'] != null
            ? _readInt(json['completed_steps'])
            : doneCount;
    final closed = json['is_closed'] == true || json['is_closed'] == 1;
    final computedPct =
        total > 0 ? ((completed / total) * 100).round() : (closed ? 100 : 0);

    return WorkflowAssignment(
      taskId: _readInt(json['task_id'] ?? json['assign_task_id']),
      schoolId: _readInt(json['school_id'], fallback: 1),
      title: (json['title'] as String?)?.trim() ?? '',
      description: (json['description'] as String?)?.trim() ?? '',
      priority: WorkflowPriority.fromWire(json['priority'] as String?),
      isClosed: closed,
      startDate: (json['start_date'] as String?)?.trim(),
      dueDate: (json['due_date'] as String?)?.trim(),
      assignees: [
        for (final a in rawAssignees)
          if (a is Map<String, dynamic>) WorkflowAssigneeRecord.fromJson(a),
      ],
      steps: steps,
      totalSteps: total,
      completedSteps: completed,
      progressPercent:
          json['progress_percent'] != null
              ? _readInt(json['progress_percent'])
              : computedPct,
    );
  }
}

final class WorkflowAssignmentsBundle {
  const WorkflowAssignmentsBundle({
    required this.schoolId,
    required this.assignments,
  });

  final int schoolId;
  final List<WorkflowAssignment> assignments;

  factory WorkflowAssignmentsBundle.fromJson(Map<String, dynamic> json) {
    final raw = json['assignments'] as List<dynamic>? ?? const [];
    return WorkflowAssignmentsBundle(
      schoolId: _readInt(json['school_id'], fallback: 1),
      assignments: [
        for (final item in raw)
          if (item is Map<String, dynamic>) WorkflowAssignment.fromJson(item),
      ],
    );
  }
}

final class WorkflowPlan {
  const WorkflowPlan({
    required this.planId,
    required this.schoolId,
    required this.title,
    required this.description,
    required this.priority,
    required this.isClosed,
    this.startDate,
    this.dueDate,
    this.assignees = const <WorkflowAssigneeRecord>[],
    this.steps = const <WorkflowStepRecord>[],
    required this.totalSteps,
    required this.completedSteps,
    required this.progressPercent,
  });

  final int planId;
  final int schoolId;
  final String title;
  final String description;
  final WorkflowPriority priority;
  final bool isClosed;
  final String? startDate;
  final String? dueDate;
  final List<WorkflowAssigneeRecord> assignees;
  final List<WorkflowStepRecord> steps;
  final int totalSteps;
  final int completedSteps;
  final int progressPercent;

  String get statusLabel =>
      isClosed
          ? 'Completed'
          : (totalSteps > 0 && completedSteps == totalSteps
              ? 'All Milestones Done'
              : 'In Progress');

  AppStatusTone get statusTone =>
      isClosed ? AppStatusTone.neutral : AppStatusTone.primary;

  String? get formattedDueDate =>
      dueDate == null || dueDate!.isEmpty
          ? null
          : 'Target ${_shortDate(dueDate!)}';

  List<String> get assigneeLabels => [
    for (final a in assignees)
      if (!a.isCreator || assignees.length == 1) a.name,
  ];

  List<AppWorkflowStepItem> get checklistItems => [
    for (final s in steps) s.toChecklistItem(),
  ];

  factory WorkflowPlan.fromJson(Map<String, dynamic> json) {
    final rawAssignees = json['assignees'] as List<dynamic>? ?? const [];
    final rawSteps = json['steps'] as List<dynamic>? ?? const [];
    final steps = <WorkflowStepRecord>[
      for (final s in rawSteps)
        if (s is Map<String, dynamic>) WorkflowStepRecord.fromJson(s),
    ];
    final doneCount = steps.where((s) => s.isCompleted).length;
    final total =
        json['total_steps'] != null
            ? _readInt(json['total_steps'])
            : steps.length;
    final completed =
        json['completed_steps'] != null
            ? _readInt(json['completed_steps'])
            : doneCount;
    final closed = json['is_closed'] == true || json['is_closed'] == 1;
    final computedPct =
        total > 0 ? ((completed / total) * 100).round() : (closed ? 100 : 0);

    return WorkflowPlan(
      planId: _readInt(json['plan_id']),
      schoolId: _readInt(json['school_id'], fallback: 1),
      title: (json['title'] as String?)?.trim() ?? '',
      description: (json['description'] as String?)?.trim() ?? '',
      priority: WorkflowPriority.fromWire(json['priority'] as String?),
      isClosed: closed,
      startDate: (json['start_date'] as String?)?.trim(),
      dueDate: (json['due_date'] as String?)?.trim(),
      assignees: [
        for (final a in rawAssignees)
          if (a is Map<String, dynamic>) WorkflowAssigneeRecord.fromJson(a),
      ],
      steps: steps,
      totalSteps: total,
      completedSteps: completed,
      progressPercent:
          json['progress_percent'] != null
              ? _readInt(json['progress_percent'])
              : computedPct,
    );
  }
}

final class WorkflowPlansBundle {
  const WorkflowPlansBundle({required this.schoolId, required this.plans});

  final int schoolId;
  final List<WorkflowPlan> plans;

  factory WorkflowPlansBundle.fromJson(Map<String, dynamic> json) {
    final raw = json['plans'] as List<dynamic>? ?? const [];
    return WorkflowPlansBundle(
      schoolId: _readInt(json['school_id'], fallback: 1),
      plans: [
        for (final item in raw)
          if (item is Map<String, dynamic>) WorkflowPlan.fromJson(item),
      ],
    );
  }
}

final class StaffWorkloadSummary {
  const StaffWorkloadSummary({
    required this.totalStaff,
    required this.assignedCount,
    required this.unassignedCount,
  });

  final int totalStaff;
  final int assignedCount;
  final int unassignedCount;

  factory StaffWorkloadSummary.fromJson(Map<String, dynamic> json) {
    return StaffWorkloadSummary(
      totalStaff: _readInt(json['total_staff']),
      assignedCount: _readInt(json['assigned_count']),
      unassignedCount: _readInt(json['unassigned_count']),
    );
  }
}

final class StaffWorkloadEntry {
  const StaffWorkloadEntry({
    required this.employeeId,
    required this.employeeRegId,
    required this.primeId,
    required this.name,
    required this.role,
    required this.subRole,
    required this.jobTitle,
    required this.activeAssignments,
    required this.activePlans,
    required this.activeTasks,
    required this.isUnassigned,
  });

  final int employeeId;
  final String employeeRegId;
  final int primeId;
  final String name;
  final String role;
  final String subRole;
  final String jobTitle;
  final int activeAssignments;
  final int activePlans;
  final int activeTasks;
  final bool isUnassigned;

  AyaStaffDepartment? get staffDepartment =>
      resolveDepartmentFromSubRole(subRole);

  String get subRoleDisplayLabel => switch (subRole.toLowerCase()) {
    'staff_type_a' => 'Registrar (StaffTypeA)',
    'staff_type_b' => 'HR Office (StaffTypeB)',
    'staff_type_c' => 'Accounts (StaffTypeC)',
    'staff_type_d' => 'Operations & Fleet (StaffTypeD)',
    'teacher_type_a' => 'Class Teacher',
    'teacher_type_b' => 'Subject Faculty',
    _ => jobTitle,
  };

  factory StaffWorkloadEntry.fromJson(Map<String, dynamic> json) {
    final activeAssignments = _readInt(json['active_assignments']);
    final activePlans = _readInt(json['active_plans']);
    final activeTasks =
        json['active_tasks'] != null
            ? _readInt(json['active_tasks'])
            : (activeAssignments + activePlans);
    return StaffWorkloadEntry(
      employeeId: _readInt(json['employee_id']),
      employeeRegId: (json['employee_reg_id'] as String?)?.trim() ?? '',
      primeId: _readInt(json['prime_id']),
      name: (json['name'] as String?)?.trim() ?? 'Staff Member',
      role: (json['role'] as String?)?.trim() ?? 'staff',
      subRole: (json['sub_role'] as String?)?.trim() ?? 'staff',
      jobTitle: (json['job_title'] as String?)?.trim() ?? 'Campus Staff',
      activeAssignments: activeAssignments,
      activePlans: activePlans,
      activeTasks: activeTasks,
      isUnassigned:
          json['is_unassigned'] == true ||
          json['is_unassigned'] == 1 ||
          activeTasks == 0,
    );
  }
}

final class StaffWorkloadBundle {
  const StaffWorkloadBundle({
    required this.schoolId,
    required this.summary,
    required this.staff,
    required this.unassignedStaff,
  });

  final int schoolId;
  final StaffWorkloadSummary summary;
  final List<StaffWorkloadEntry> staff;
  final List<StaffWorkloadEntry> unassignedStaff;

  factory StaffWorkloadBundle.fromJson(Map<String, dynamic> json) {
    final rawStaff = json['staff'] as List<dynamic>? ?? const [];
    final rawUnassigned =
        json['unassigned_staff'] as List<dynamic>? ?? const [];
    final staff = <StaffWorkloadEntry>[
      for (final item in rawStaff)
        if (item is Map<String, dynamic>) StaffWorkloadEntry.fromJson(item),
    ];
    final unassigned =
        rawUnassigned.isNotEmpty
            ? <StaffWorkloadEntry>[
              for (final item in rawUnassigned)
                if (item is Map<String, dynamic>)
                  StaffWorkloadEntry.fromJson(item),
            ]
            : staff.where((s) => s.isUnassigned).toList();
    final summaryMap =
        json['summary'] is Map<String, dynamic>
            ? json['summary'] as Map<String, dynamic>
            : <String, dynamic>{
              'total_staff': staff.length,
              'assigned_count': staff.length - unassigned.length,
              'unassigned_count': unassigned.length,
            };

    return StaffWorkloadBundle(
      schoolId: _readInt(json['school_id'], fallback: 1),
      summary: StaffWorkloadSummary.fromJson(summaryMap),
      staff: staff,
      unassignedStaff: unassigned,
    );
  }
}

// =============================================================================
// S3.5 — 6-TAB VACANCIES / HIRE TUTOR & 5-TAB CANDIDATE PORTAL
// =============================================================================

enum VacancyRoleType {
  teacher('teacher', 'Teacher'),
  tutor('tutor', 'Visiting Tutor'),
  staff('staff', 'Back-Office Staff');

  const VacancyRoleType(this.wireValue, this.label);

  final String wireValue;
  final String label;

  static VacancyRoleType fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final r in VacancyRoleType.values) {
      if (r.wireValue == normalized) return r;
    }
    return VacancyRoleType.teacher;
  }
}

enum VacancyReplyStatus {
  applied('applied', 'Applied'),
  shortlisted('shortlisted', 'Shortlisted'),
  interview('interview', 'Interview Scheduled'),
  offered('offered', 'Offer Extended'),
  rejected('rejected', 'Rejected');

  const VacancyReplyStatus(this.wireValue, this.label);

  final String wireValue;
  final String label;

  AppStatusTone get statusTone => switch (this) {
    VacancyReplyStatus.applied => AppStatusTone.neutral,
    VacancyReplyStatus.shortlisted => AppStatusTone.primary,
    VacancyReplyStatus.interview => AppStatusTone.warning,
    VacancyReplyStatus.offered => AppStatusTone.primary,
    VacancyReplyStatus.rejected => AppStatusTone.error,
  };

  bool get isShortlistedPipeline =>
      this == VacancyReplyStatus.shortlisted ||
      this == VacancyReplyStatus.interview ||
      this == VacancyReplyStatus.offered;

  static VacancyReplyStatus fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final s in VacancyReplyStatus.values) {
      if (s.wireValue == normalized) return s;
    }
    return VacancyReplyStatus.applied;
  }
}

final class VacancyRecord {
  const VacancyRecord({
    required this.vacancyId,
    this.schoolId,
    this.schoolTitle = '',
    required this.title,
    required this.roleType,
    required this.employmentType,
    this.subjectId,
    this.subjectTitle = '',
    this.experienceYears = 0,
    this.salaryRange,
    this.description = '',
    this.isOpen = true,
    this.numberOfApplicants = 0,
    this.createdAt,
  });

  final int vacancyId;
  final int? schoolId;
  final String schoolTitle;
  final String title;
  final VacancyRoleType roleType;
  final String employmentType;
  final int? subjectId;
  final String subjectTitle;
  final int experienceYears;
  final String? salaryRange;
  final String description;
  final bool isOpen;
  final int numberOfApplicants;
  final String? createdAt;

  String get employmentLabel => switch (employmentType.toLowerCase()) {
    'full_time' => 'Full-Time',
    'part_time' => 'Part-Time',
    'visiting_tutor' => 'Visiting Tutor',
    'contract' => 'Contract',
    _ => employmentType.replaceAll('_', ' '),
  };

  factory VacancyRecord.fromJson(Map<String, dynamic> json) {
    return VacancyRecord(
      vacancyId: _readInt(json['vacancy_id']),
      schoolId: _readNullablePositiveInt(json['school_id']),
      schoolTitle: (json['school_title'] as String?)?.trim() ?? '',
      title: (json['title'] as String?)?.trim() ?? '',
      roleType: VacancyRoleType.fromWire(json['role_type'] as String?),
      employmentType:
          (json['employment_type'] as String?)?.trim() ?? 'full_time',
      subjectId: _readNullablePositiveInt(json['subject_id']),
      subjectTitle: (json['subject_title'] as String?)?.trim() ?? '',
      experienceYears: _readInt(json['experience_years']),
      salaryRange: (json['salary_range'] as String?)?.trim(),
      description: (json['description'] as String?)?.trim() ?? '',
      isOpen:
          json['is_open'] == null
              ? !(json['is_closed'] == true || json['is_closed'] == 1)
              : (json['is_open'] == true || json['is_open'] == 1),
      numberOfApplicants: _readInt(json['number_of_applicants']),
      createdAt: (json['created_at'] as String?)?.trim(),
    );
  }
}

final class VacanciesBundle {
  const VacanciesBundle({this.schoolId, required this.vacancies});

  final int? schoolId;
  final List<VacancyRecord> vacancies;

  factory VacanciesBundle.fromJson(Map<String, dynamic> json) {
    final raw = json['vacancies'] as List<dynamic>? ?? const [];
    return VacanciesBundle(
      schoolId: _readNullablePositiveInt(json['school_id']),
      vacancies: [
        for (final item in raw)
          if (item is Map<String, dynamic>) VacancyRecord.fromJson(item),
      ],
    );
  }
}

final class VacancyReplyRecord {
  const VacancyReplyRecord({
    required this.vacancyReplyId,
    required this.vacancyId,
    required this.vacancyTitle,
    required this.roleType,
    required this.candidateUserId,
    required this.candidateName,
    this.candidateEmail,
    this.candidatePhone,
    this.highestQualification,
    this.experienceYears = 0,
    required this.coverNote,
    this.resumeDocumentId,
    this.resumePreviewUrl,
    required this.status,
    this.interviewDate,
    this.interviewTime,
    this.interviewNotes,
    this.appliedAt,
  });

  final int vacancyReplyId;
  final int vacancyId;
  final String vacancyTitle;
  final VacancyRoleType roleType;
  final int candidateUserId;
  final String candidateName;
  final String? candidateEmail;
  final String? candidatePhone;
  final String? highestQualification;
  final int experienceYears;
  final String coverNote;
  final int? resumeDocumentId;
  final String? resumePreviewUrl;
  final VacancyReplyStatus status;
  final String? interviewDate;
  final String? interviewTime;
  final String? interviewNotes;
  final String? appliedAt;

  factory VacancyReplyRecord.fromJson(Map<String, dynamic> json) {
    return VacancyReplyRecord(
      vacancyReplyId: _readInt(json['vacancy_reply_id']),
      vacancyId: _readInt(json['vacancy_id']),
      vacancyTitle: (json['vacancy_title'] as String?)?.trim() ?? '',
      roleType: VacancyRoleType.fromWire(json['role_type'] as String?),
      candidateUserId: _readInt(json['candidate_user_id']),
      candidateName: (json['candidate_name'] as String?)?.trim() ?? 'Applicant',
      candidateEmail: (json['candidate_email'] as String?)?.trim(),
      candidatePhone: (json['candidate_phone'] as String?)?.trim(),
      highestQualification: (json['highest_qualification'] as String?)?.trim(),
      experienceYears: _readInt(json['experience_years']),
      coverNote: (json['cover_note'] as String?)?.trim() ?? '',
      resumeDocumentId: _readNullablePositiveInt(json['resume_document_id']),
      resumePreviewUrl: (json['resume_preview_url'] as String?)?.trim(),
      status: VacancyReplyStatus.fromWire(json['status'] as String?),
      interviewDate: (json['interview_date'] as String?)?.trim(),
      interviewTime: (json['interview_time'] as String?)?.trim(),
      interviewNotes: (json['interview_notes'] as String?)?.trim(),
      appliedAt: (json['applied_at'] as String?)?.trim(),
    );
  }
}

final class VacancyRepliesBundle {
  const VacancyRepliesBundle({this.schoolId, required this.replies});

  final int? schoolId;
  final List<VacancyReplyRecord> replies;

  factory VacancyRepliesBundle.fromJson(Map<String, dynamic> json) {
    final raw = json['replies'] as List<dynamic>? ?? const [];
    return VacancyRepliesBundle(
      schoolId: _readNullablePositiveInt(json['school_id']),
      replies: [
        for (final item in raw)
          if (item is Map<String, dynamic>) VacancyReplyRecord.fromJson(item),
      ],
    );
  }
}

final class HiringReviewRecord {
  const HiringReviewRecord({
    required this.reviewId,
    this.schoolId,
    this.vacancyId,
    this.candidateUserId = 0,
    this.candidateName = '',
    this.reviewerUserId = 0,
    this.reviewerName = '',
    this.subjectId,
    this.subjectTitle = '',
    required this.rating,
    required this.title,
    this.description = '',
    this.createdAt,
  });

  final int reviewId;
  final int? schoolId;
  final int? vacancyId;
  final int candidateUserId;
  final String candidateName;
  final int reviewerUserId;
  final String reviewerName;
  final int? subjectId;
  final String subjectTitle;
  final int rating;
  final String title;
  final String description;
  final String? createdAt;

  factory HiringReviewRecord.fromJson(Map<String, dynamic> json) {
    return HiringReviewRecord(
      reviewId: _readInt(json['review_id']),
      schoolId: _readNullablePositiveInt(json['school_id']),
      vacancyId: _readNullablePositiveInt(json['vacancy_id']),
      candidateUserId: _readInt(json['candidate_user_id']),
      candidateName: (json['candidate_name'] as String?)?.trim() ?? '',
      reviewerUserId: _readInt(json['reviewer_user_id']),
      reviewerName: (json['reviewer_name'] as String?)?.trim() ?? '',
      subjectId: _readNullablePositiveInt(json['subject_id']),
      subjectTitle: (json['subject_title'] as String?)?.trim() ?? '',
      rating: _readInt(json['rating'], fallback: 5).clamp(1, 5),
      title: (json['title'] as String?)?.trim() ?? '',
      description: (json['description'] as String?)?.trim() ?? '',
      createdAt: (json['created_at'] as String?)?.trim(),
    );
  }
}

final class VacancyMessageRecord {
  const VacancyMessageRecord({
    required this.messageId,
    required this.threadId,
    required this.vacancyId,
    required this.senderUserId,
    required this.senderName,
    required this.isCandidate,
    required this.message,
    this.messageType = 'text',
    this.createdAt,
  });

  final int messageId;
  final int threadId;
  final int vacancyId;
  final int senderUserId;
  final String senderName;
  final bool isCandidate;
  final String message;
  final String messageType;
  final String? createdAt;

  factory VacancyMessageRecord.fromJson(Map<String, dynamic> json) {
    return VacancyMessageRecord(
      messageId: _readInt(json['message_id']),
      threadId: _readInt(json['thread_id']),
      vacancyId: _readInt(json['vacancy_id']),
      senderUserId: _readInt(json['sender_user_id']),
      senderName: (json['sender_name'] as String?)?.trim() ?? 'Participant',
      isCandidate: json['is_candidate'] == true || json['is_candidate'] == 1,
      message: (json['message'] as String?)?.trim() ?? '',
      messageType: (json['message_type'] as String?)?.trim() ?? 'text',
      createdAt: (json['created_at'] as String?)?.trim(),
    );
  }
}

final class VacancyMessagesBundle {
  const VacancyMessagesBundle({
    required this.vacancyId,
    required this.vacancyTitle,
    required this.messages,
  });

  final int vacancyId;
  final String vacancyTitle;
  final List<VacancyMessageRecord> messages;

  factory VacancyMessagesBundle.fromJson(Map<String, dynamic> json) {
    final raw = json['messages'] as List<dynamic>? ?? const [];
    return VacancyMessagesBundle(
      vacancyId: _readInt(json['vacancy_id']),
      vacancyTitle: (json['vacancy_title'] as String?)?.trim() ?? '',
      messages: [
        for (final item in raw)
          if (item is Map<String, dynamic>) VacancyMessageRecord.fromJson(item),
      ],
    );
  }
}

final class CandidateResumeSummary {
  const CandidateResumeSummary({
    required this.documentId,
    required this.title,
    required this.category,
    this.previewUrl,
  });

  final int documentId;
  final String title;
  final String category;
  final String? previewUrl;

  factory CandidateResumeSummary.fromJson(Map<String, dynamic> json) {
    return CandidateResumeSummary(
      documentId: _readInt(json['document_id']),
      title: (json['title'] as String?)?.trim() ?? 'Candidate Resume',
      category: (json['category'] as String?)?.trim() ?? 'resume',
      previewUrl: (json['preview_url'] as String?)?.trim(),
    );
  }
}

final class CandidateSubjectExpertise {
  const CandidateSubjectExpertise({
    required this.subjectId,
    required this.subjectTitle,
    this.experienceYears = 0,
  });

  final int subjectId;
  final String subjectTitle;
  final int experienceYears;

  factory CandidateSubjectExpertise.fromJson(Map<String, dynamic> json) {
    return CandidateSubjectExpertise(
      subjectId: _readInt(json['subject_id']),
      subjectTitle: (json['subject_title'] as String?)?.trim() ?? 'Subject',
      experienceYears: _readInt(json['experience_years']),
    );
  }
}

final class CandidateAppliedPost {
  const CandidateAppliedPost({
    required this.vacancyReplyId,
    required this.vacancyId,
    this.schoolId,
    this.schoolTitle = '',
    required this.vacancyTitle,
    required this.roleType,
    required this.status,
    this.coverNote = '',
    this.resumeDocumentId,
    this.interviewDate,
    this.appliedAt,
  });

  final int vacancyReplyId;
  final int vacancyId;
  final int? schoolId;
  final String schoolTitle;
  final String vacancyTitle;
  final VacancyRoleType roleType;
  final VacancyReplyStatus status;
  final String coverNote;
  final int? resumeDocumentId;
  final String? interviewDate;
  final String? appliedAt;

  factory CandidateAppliedPost.fromJson(Map<String, dynamic> json) {
    return CandidateAppliedPost(
      vacancyReplyId: _readInt(json['vacancy_reply_id']),
      vacancyId: _readInt(json['vacancy_id']),
      schoolId: _readNullablePositiveInt(json['school_id']),
      schoolTitle: (json['school_title'] as String?)?.trim() ?? '',
      vacancyTitle: (json['vacancy_title'] as String?)?.trim() ?? '',
      roleType: VacancyRoleType.fromWire(json['role_type'] as String?),
      status: VacancyReplyStatus.fromWire(json['status'] as String?),
      coverNote: (json['cover_note'] as String?)?.trim() ?? '',
      resumeDocumentId: _readNullablePositiveInt(json['resume_document_id']),
      interviewDate: (json['interview_date'] as String?)?.trim(),
      appliedAt: (json['applied_at'] as String?)?.trim(),
    );
  }
}

final class CandidateProfile {
  const CandidateProfile({
    required this.userId,
    required this.name,
    required this.email,
    this.bio = '',
    this.highestQualification = '',
    this.experienceYears = 0,
    this.lastJob = '',
    this.preferredRoleType = VacancyRoleType.teacher,
    this.expectedSalaryRange,
    this.resumeDocumentId,
    this.resumeDocument,
    this.subjectIds = const <int>[],
    this.subjects = const <CandidateSubjectExpertise>[],
    this.appliedPosts = const <CandidateAppliedPost>[],
    this.reviews = const <HiringReviewRecord>[],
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
  final CandidateResumeSummary? resumeDocument;
  final List<int> subjectIds;
  final List<CandidateSubjectExpertise> subjects;
  final List<CandidateAppliedPost> appliedPosts;
  final List<HiringReviewRecord> reviews;

  factory CandidateProfile.fromJson(Map<String, dynamic> json) {
    final rawSubIds = json['subject_ids'] as List<dynamic>? ?? const [];
    final rawSubs = json['subjects'] as List<dynamic>? ?? const [];
    final rawApplied = json['applied_posts'] as List<dynamic>? ?? const [];
    final rawReviews = json['reviews'] as List<dynamic>? ?? const [];

    return CandidateProfile(
      userId: _readInt(json['user_id']),
      name: (json['name'] as String?)?.trim() ?? '',
      email: (json['email'] as String?)?.trim() ?? '',
      bio: (json['bio'] as String?)?.trim() ?? '',
      highestQualification:
          (json['highest_qualification'] as String?)?.trim() ?? '',
      experienceYears: _readInt(json['experience_years']),
      lastJob: (json['last_job'] as String?)?.trim() ?? '',
      preferredRoleType: VacancyRoleType.fromWire(
        json['preferred_role_type'] as String?,
      ),
      expectedSalaryRange: (json['expected_salary_range'] as String?)?.trim(),
      resumeDocumentId: _readNullablePositiveInt(json['resume_document_id']),
      resumeDocument:
          json['resume_document'] is Map<String, dynamic>
              ? CandidateResumeSummary.fromJson(
                json['resume_document'] as Map<String, dynamic>,
              )
              : null,
      subjectIds: [
        for (final id in rawSubIds)
          if (_readNullablePositiveInt(id) != null)
            _readNullablePositiveInt(id)!,
      ],
      subjects: [
        for (final s in rawSubs)
          if (s is Map<String, dynamic>) CandidateSubjectExpertise.fromJson(s),
      ],
      appliedPosts: [
        for (final a in rawApplied)
          if (a is Map<String, dynamic>) CandidateAppliedPost.fromJson(a),
      ],
      reviews: [
        for (final r in rawReviews)
          if (r is Map<String, dynamic>) HiringReviewRecord.fromJson(r),
      ],
    );
  }
}

// =============================================================================
// S3.6 — ALUMNI MANAGEMENT (`Directory`, `Batches`, `Join Applications`)
// =============================================================================

enum AlumniApplicationStatus {
  pending('pending', 'Pending Verification'),
  approved('approved', 'Approved'),
  rejected('rejected', 'Rejected');

  const AlumniApplicationStatus(this.wireValue, this.label);

  final String wireValue;
  final String label;

  AppStatusTone get statusTone => switch (this) {
    AlumniApplicationStatus.pending => AppStatusTone.warning,
    AlumniApplicationStatus.approved => AppStatusTone.primary,
    AlumniApplicationStatus.rejected => AppStatusTone.error,
  };

  static AlumniApplicationStatus fromWire(String? raw) {
    final normalized = (raw ?? '').trim().toLowerCase();
    for (final s in AlumniApplicationStatus.values) {
      if (s.wireValue == normalized) return s;
    }
    return AlumniApplicationStatus.pending;
  }
}

final class AlumniDivisionDraft {
  const AlumniDivisionDraft({required this.divisionName, this.divisionAbb});

  final String divisionName;
  final String? divisionAbb;

  Map<String, dynamic> toJson() => <String, dynamic>{
    'division_name': divisionName.trim(),
    if (divisionAbb != null && divisionAbb!.trim().isNotEmpty)
      'division_abb': divisionAbb!.trim(),
  };
}

final class AlumniDivisionRecord {
  const AlumniDivisionRecord({
    required this.divisionId,
    required this.divisionName,
    required this.divisionAbb,
  });

  final int divisionId;
  final String divisionName;
  final String divisionAbb;

  factory AlumniDivisionRecord.fromJson(Map<String, dynamic> json) {
    return AlumniDivisionRecord(
      divisionId: _readInt(
        json['ex_student_division_id'] ?? json['division_id'],
      ),
      divisionName: (json['division_name'] as String?)?.trim() ?? '',
      divisionAbb: (json['division_abb'] as String?)?.trim() ?? '',
    );
  }
}

final class AlumniBatchRecord {
  const AlumniBatchRecord({
    required this.batchId,
    required this.schoolId,
    this.graduationYear,
    required this.className,
    this.description = '',
    this.classAbb = '',
    this.alumniCount = 0,
    this.divisions = const <AlumniDivisionRecord>[],
  });

  final int batchId;
  final int schoolId;
  final int? graduationYear;
  final String className;
  final String description;
  final String classAbb;
  final int alumniCount;
  final List<AlumniDivisionRecord> divisions;

  factory AlumniBatchRecord.fromJson(Map<String, dynamic> json) {
    final rawDivs = json['divisions'] as List<dynamic>? ?? const [];
    return AlumniBatchRecord(
      batchId: _readInt(json['batch_id'] ?? json['ex_student_class_id']),
      schoolId: _readInt(json['school_id'], fallback: 1),
      graduationYear: _readNullablePositiveInt(json['graduation_year']),
      className: (json['class_name'] as String?)?.trim() ?? '',
      description: (json['description'] as String?)?.trim() ?? '',
      classAbb: (json['class_abb'] as String?)?.trim() ?? '',
      alumniCount: _readInt(json['alumni_count']),
      divisions: [
        for (final d in rawDivs)
          if (d is Map<String, dynamic>) AlumniDivisionRecord.fromJson(d),
      ],
    );
  }
}

final class AlumniBatchesBundle {
  const AlumniBatchesBundle({required this.schoolId, required this.batches});

  final int schoolId;
  final List<AlumniBatchRecord> batches;

  factory AlumniBatchesBundle.fromJson(Map<String, dynamic> json) {
    final raw = json['batches'] as List<dynamic>? ?? const [];
    return AlumniBatchesBundle(
      schoolId: _readInt(json['school_id'], fallback: 1),
      batches: [
        for (final item in raw)
          if (item is Map<String, dynamic>) AlumniBatchRecord.fromJson(item),
      ],
    );
  }
}

final class AlumniApplicationRecord {
  const AlumniApplicationRecord({
    required this.applicationId,
    required this.schoolId,
    required this.userId,
    required this.applicantName,
    this.applicantEmail,
    this.applicantPhone,
    this.graduationYear,
    this.batchId,
    this.batchName = '',
    this.divisionId,
    required this.status,
    required this.note,
    this.currentOccupation,
    this.proofDocumentId,
    this.reasonRejected,
    this.createdAt,
  });

  final int applicationId;
  final int schoolId;
  final int userId;
  final String applicantName;
  final String? applicantEmail;
  final String? applicantPhone;
  final int? graduationYear;
  final int? batchId;
  final String batchName;
  final int? divisionId;
  final AlumniApplicationStatus status;
  final String note;
  final String? currentOccupation;
  final int? proofDocumentId;
  final String? reasonRejected;
  final String? createdAt;

  factory AlumniApplicationRecord.fromJson(Map<String, dynamic> json) {
    return AlumniApplicationRecord(
      applicationId: _readInt(
        json['application_id'] ?? json['ex_student_application_id'],
      ),
      schoolId: _readInt(json['school_id'], fallback: 1),
      userId: _readInt(json['user_id']),
      applicantName:
          (json['applicant_name'] as String?)?.trim() ?? 'Ex-Student Applicant',
      applicantEmail: (json['applicant_email'] as String?)?.trim(),
      applicantPhone: (json['applicant_phone'] as String?)?.trim(),
      graduationYear: _readNullablePositiveInt(json['graduation_year']),
      batchId: _readNullablePositiveInt(
        json['ex_student_class_id'] ?? json['batch_id'],
      ),
      batchName: (json['batch_name'] as String?)?.trim() ?? '',
      divisionId: _readNullablePositiveInt(json['ex_student_division_id']),
      status: AlumniApplicationStatus.fromWire(json['status'] as String?),
      note: ((json['note'] ?? json['text']) as String?)?.trim() ?? '',
      currentOccupation: (json['current_occupation'] as String?)?.trim(),
      proofDocumentId: _readNullablePositiveInt(json['proof_document_id']),
      reasonRejected: (json['reason_rejected'] as String?)?.trim(),
      createdAt: (json['created_at'] as String?)?.trim(),
    );
  }
}

final class AlumniApplicationsBundle {
  const AlumniApplicationsBundle({this.schoolId, required this.applications});

  final int? schoolId;
  final List<AlumniApplicationRecord> applications;

  factory AlumniApplicationsBundle.fromJson(Map<String, dynamic> json) {
    final raw = json['applications'] as List<dynamic>? ?? const [];
    return AlumniApplicationsBundle(
      schoolId: _readNullablePositiveInt(json['school_id']),
      applications: [
        for (final item in raw)
          if (item is Map<String, dynamic>)
            AlumniApplicationRecord.fromJson(item),
      ],
    );
  }
}

final class AlumniApplicationDecisionResult {
  const AlumniApplicationDecisionResult({
    required this.decision,
    this.exStudentId,
    required this.application,
  });

  final String decision;
  final int? exStudentId;
  final AlumniApplicationRecord application;

  factory AlumniApplicationDecisionResult.fromJson(Map<String, dynamic> json) {
    final appMap =
        json['application'] is Map<String, dynamic>
            ? json['application'] as Map<String, dynamic>
            : json;
    return AlumniApplicationDecisionResult(
      decision: (json['decision'] as String?)?.trim() ?? 'approve',
      exStudentId: _readNullablePositiveInt(json['ex_student_id']),
      application: AlumniApplicationRecord.fromJson(appMap),
    );
  }
}

final class AlumniMemberRecord {
  const AlumniMemberRecord({
    required this.exStudentId,
    required this.schoolId,
    required this.primeId,
    required this.name,
    this.graduationYear,
    this.batchId,
    this.batchName = '',
    this.divisionName = '',
    this.email,
    this.phone,
    this.isFeaturedAlumni = false,
    this.currentOccupation,
    this.higherEducation,
    this.bio,
  });

  final int exStudentId;
  final int schoolId;
  final int primeId;
  final String name;
  final int? graduationYear;
  final int? batchId;
  final String batchName;
  final String divisionName;
  final String? email;
  final String? phone;
  final bool isFeaturedAlumni;
  final String? currentOccupation;
  final String? higherEducation;
  final String? bio;

  factory AlumniMemberRecord.fromJson(Map<String, dynamic> json) {
    return AlumniMemberRecord(
      exStudentId: _readInt(json['ex_student_id']),
      schoolId: _readInt(json['school_id'], fallback: 1),
      primeId: _readInt(json['prime_id']),
      name: (json['name'] as String?)?.trim() ?? 'Alumni Member',
      graduationYear: _readNullablePositiveInt(json['graduation_year']),
      batchId: _readNullablePositiveInt(json['ex_student_class_id']),
      batchName: (json['batch_name'] as String?)?.trim() ?? '',
      divisionName: (json['division_name'] as String?)?.trim() ?? '',
      email: (json['email'] as String?)?.trim(),
      phone: (json['phone'] as String?)?.trim(),
      isFeaturedAlumni:
          json['is_featured_alumni'] == true || json['is_featured_alumni'] == 1,
      currentOccupation: (json['current_occupation'] as String?)?.trim(),
      higherEducation: (json['higher_education'] as String?)?.trim(),
      bio: (json['bio'] as String?)?.trim(),
    );
  }
}

final class AlumniDirectoryBundle {
  const AlumniDirectoryBundle({required this.schoolId, required this.alumni});

  final int schoolId;
  final List<AlumniMemberRecord> alumni;

  factory AlumniDirectoryBundle.fromJson(Map<String, dynamic> json) {
    final raw = json['alumni'] as List<dynamic>? ?? const [];
    return AlumniDirectoryBundle(
      schoolId: _readInt(json['school_id'], fallback: 1),
      alumni: [
        for (final item in raw)
          if (item is Map<String, dynamic>) AlumniMemberRecord.fromJson(item),
      ],
    );
  }
}

// =============================================================================
// SHARED HELPERS
// =============================================================================

AyaStaffDepartment? resolveDepartmentFromSubRole(String? subRole) {
  return switch ((subRole ?? '').trim().toLowerCase()) {
    'staff_type_a' => AyaStaffDepartment.registrar,
    'staff_type_b' => AyaStaffDepartment.hrConfidential,
    'staff_type_c' => AyaStaffDepartment.accountsFinance,
    'staff_type_d' => AyaStaffDepartment.transportCompliance,
    _ => null,
  };
}

String _shortDate(String iso) {
  final trimmed = iso.trim();
  if (trimmed.length >= 10) {
    return trimmed.substring(0, 10);
  }
  return trimmed;
}

int _readInt(Object? raw, {int fallback = 0}) {
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim()) ?? fallback;
  return fallback;
}

int? _readNullablePositiveInt(Object? raw) {
  if (raw == null) return null;
  final parsed = _readInt(raw);
  return parsed > 0 ? parsed : null;
}
