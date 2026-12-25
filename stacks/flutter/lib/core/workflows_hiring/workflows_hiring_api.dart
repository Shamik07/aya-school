import 'workflows_hiring_models.dart';

/// Stage 3 Phase 2B API contract covering:
/// - `S3.4` Back-Office & Academic Staff Workflow Hub (`Assign`, `Plan`, `Staff Workload`)
/// - `S3.5` 6-Tab Teacher Vacancies / Hire Tutor & 5-Tab Candidate Resume Portal
/// - `S3.6` Alumni Management (`Directory`, `Graduation Batches`, `Join Applications`)
abstract interface class WorkflowsHiringApi {
  // ---------------------------------------------------------------------------
  // S3.4 — Staff Workflows (`Assign`, `Plan`, `Staff Workload`)
  // ---------------------------------------------------------------------------
  Future<WorkflowAssignmentsBundle> listWorkflowAssignments();

  Future<WorkflowAssignment> createWorkflowAssignment({
    required String title,
    String description = '',
    WorkflowPriority priority = WorkflowPriority.medium,
    String? startDate,
    String? dueDate,
    List<int> assigneePrimeIds = const <int>[],
    List<WorkflowStepDraft> steps = const <WorkflowStepDraft>[],
  });

  Future<WorkflowAssignment> updateWorkflowAssignment(
    int taskId, {
    String? title,
    String? description,
    WorkflowPriority? priority,
    String? dueDate,
    bool? isClosed,
    List<int>? assigneePrimeIds,
  });

  Future<void> deleteWorkflowAssignment(int taskId);

  Future<WorkflowAssignment> addAssignmentStep(
    int taskId, {
    required String stepTitle,
    int? stepNumber,
  });

  Future<WorkflowAssignment> toggleAssignmentStep(
    int taskId,
    int stepId, {
    required bool isCompleted,
    String? stepTitle,
  });

  Future<WorkflowPlansBundle> listWorkflowPlans();

  Future<WorkflowPlan> createWorkflowPlan({
    required String title,
    String description = '',
    WorkflowPriority priority = WorkflowPriority.medium,
    String? startDate,
    String? dueDate,
    List<int> assigneePrimeIds = const <int>[],
    List<WorkflowStepDraft> steps = const <WorkflowStepDraft>[],
  });

  Future<WorkflowPlan> updateWorkflowPlan(
    int planId, {
    String? title,
    String? description,
    WorkflowPriority? priority,
    String? dueDate,
    bool? isClosed,
  });

  Future<void> deleteWorkflowPlan(int planId);

  Future<WorkflowPlan> addPlanStep(
    int planId, {
    required String stepTitle,
    int? stepNumber,
  });

  Future<WorkflowPlan> togglePlanStep(
    int planId,
    int stepId, {
    required bool isCompleted,
    String? stepTitle,
  });

  Future<StaffWorkloadBundle> getStaffWorkload();

  // ---------------------------------------------------------------------------
  // S3.5 — 6-Tab Teacher Vacancies & 5-Tab Candidate Resume Portal
  // ---------------------------------------------------------------------------
  Future<VacanciesBundle> listVacancies({
    int? schoolId,
    VacancyRoleType? roleType,
    bool? isOpen,
  });

  Future<VacancyRecord> createVacancy({
    required String title,
    String description = '',
    VacancyRoleType roleType = VacancyRoleType.teacher,
    String? employmentType,
    int? subjectId,
    int experienceYears = 0,
    String? salaryRange,
    bool isOpen = true,
  });

  Future<VacancyRecord> updateVacancy(
    int vacancyId, {
    String? title,
    String? description,
    VacancyRoleType? roleType,
    String? employmentType,
    int? experienceYears,
    String? salaryRange,
    bool? isOpen,
  });

  Future<void> deleteVacancy(int vacancyId);

  Future<VacancyRepliesBundle> listVacancyReplies({
    int? vacancyId,
    VacancyReplyStatus? status,
  });

  Future<VacancyReplyRecord> applyToVacancy(
    int vacancyId, {
    required String coverNote,
    int? resumeDocumentId,
  });

  Future<VacancyReplyRecord> shortlistApplicant(
    int replyId, {
    VacancyReplyStatus status = VacancyReplyStatus.shortlisted,
    String? interviewDate,
    String? interviewTime,
    String? interviewNotes,
  });

  Future<List<HiringReviewRecord>> listHiringReviews({int? vacancyId});

  Future<HiringReviewRecord> createHiringReview({
    required int candidateUserId,
    int? vacancyId,
    int? subjectId,
    required int rating,
    required String title,
    String description = '',
  });

  Future<VacancyMessagesBundle> listVacancyMessages(int vacancyId);

  Future<VacancyMessageRecord> postVacancyMessage(
    int vacancyId, {
    required String message,
    int? vacancyReplyId,
  });

  Future<CandidateProfile> getCandidateProfile();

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
  });

  // ---------------------------------------------------------------------------
  // S3.6 — Alumni Management (`Directory`, `Batches`, `Join Applications`)
  // ---------------------------------------------------------------------------
  Future<AlumniBatchesBundle> listAlumniBatches({int? schoolId});

  Future<AlumniBatchRecord> createAlumniBatch({
    required int graduationYear,
    String? className,
    String description = '',
    String? classAbb,
    List<AlumniDivisionDraft>? divisions,
  });

  Future<AlumniBatchRecord> updateAlumniBatch(
    int batchId, {
    int? graduationYear,
    String? className,
    String? description,
  });

  Future<AlumniApplicationsBundle> listAlumniApplications({
    AlumniApplicationStatus? status,
  });

  Future<AlumniApplicationRecord> submitAlumniApplication({
    int? schoolId,
    required int graduationYear,
    int? batchId,
    int? divisionId,
    required String note,
    String? currentOccupation,
    int? proofDocumentId,
  });

  Future<AlumniApplicationDecisionResult> decideAlumniApplication(
    int applicationId, {
    required String decision,
    int? graduationYear,
    int? batchId,
    int? divisionId,
    String? higherEducation,
    bool isFeaturedAlumni = false,
    String? reasonRejected,
  });

  Future<AlumniDirectoryBundle> listAlumniDirectory({
    int? graduationYear,
    String? query,
    int? schoolId,
  });
}
