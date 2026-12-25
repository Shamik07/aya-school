import 'dart:convert';

import 'package:http/http.dart' as http;

import '../api/api_exception.dart';
import '../api/aya_api_client.dart';
import '../config/app_config.dart';
import 'workflows_hiring_api.dart';
import 'workflows_hiring_models.dart';

/// Production REST/OpenAPI client for Stage 3 Phase 2B (`S3.4`–`S3.6`):
/// Staff Workflow Hub (`Assign` & `Plan`), 6-Tab Vacancies & 5-Tab Candidate
/// Resume Portal, and Alumni Management.
final class HttpWorkflowsHiringApi implements WorkflowsHiringApi {
  const HttpWorkflowsHiringApi(this._client, {http.Client? httpClient})
    : _putHttpClient = httpClient;

  final AyaApiClient _client;
  final http.Client? _putHttpClient;

  // ---------------------------------------------------------------------------
  // S3.4 — Staff Workflows (`Assign`, `Plan`, `Staff Workload`)
  // ---------------------------------------------------------------------------

  @override
  Future<WorkflowAssignmentsBundle> listWorkflowAssignments() async {
    final json = await _client.getJson('/api/v1/workflows/assignments');
    return WorkflowAssignmentsBundle.fromJson(json);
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
    final body = <String, dynamic>{
      'title': title.trim(),
      'description':
          description.trim().isEmpty ? title.trim() : description.trim(),
      'priority': priority.wireValue,
      if (startDate != null && startDate.trim().isNotEmpty)
        'start_date': startDate.trim(),
      if (dueDate != null && dueDate.trim().isNotEmpty)
        'due_date': dueDate.trim(),
      if (assigneePrimeIds.isNotEmpty) 'assignee_prime_ids': assigneePrimeIds,
      if (steps.isNotEmpty) 'steps': [for (final s in steps) s.toJson()],
    };
    final json = await _client.postJson('/api/v1/workflows/assignments', body);
    return WorkflowAssignment.fromJson(_unwrap(json, 'assignment'));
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
    final body = <String, dynamic>{
      if (title != null) 'title': title.trim(),
      if (description != null) 'description': description.trim(),
      if (priority != null) 'priority': priority.wireValue,
      if (dueDate != null) 'due_date': dueDate.trim(),
      if (isClosed != null) 'is_closed': isClosed,
      if (assigneePrimeIds != null) 'assignee_prime_ids': assigneePrimeIds,
    };
    final json = await _client.patchJson(
      '/api/v1/workflows/assignments/$taskId',
      body,
    );
    return WorkflowAssignment.fromJson(_unwrap(json, 'assignment'));
  }

  @override
  Future<void> deleteWorkflowAssignment(int taskId) async {
    await _client.deleteJson('/api/v1/workflows/assignments/$taskId');
  }

  @override
  Future<WorkflowAssignment> addAssignmentStep(
    int taskId, {
    required String stepTitle,
    int? stepNumber,
  }) async {
    final body = <String, dynamic>{
      'step_title': stepTitle.trim(),
      if (stepNumber != null) 'step_number': stepNumber,
    };
    final json = await _client.postJson(
      '/api/v1/workflows/assignments/$taskId/steps',
      body,
    );
    return WorkflowAssignment.fromJson(_unwrap(json, 'assignment'));
  }

  @override
  Future<WorkflowAssignment> toggleAssignmentStep(
    int taskId,
    int stepId, {
    required bool isCompleted,
    String? stepTitle,
  }) async {
    final body = <String, dynamic>{
      'is_completed': isCompleted,
      if (stepTitle != null && stepTitle.trim().isNotEmpty)
        'step_title': stepTitle.trim(),
    };
    final json = await _client.patchJson(
      '/api/v1/workflows/assignments/$taskId/steps/$stepId',
      body,
    );
    return WorkflowAssignment.fromJson(_unwrap(json, 'assignment'));
  }

  @override
  Future<WorkflowPlansBundle> listWorkflowPlans() async {
    final json = await _client.getJson('/api/v1/workflows/plans');
    return WorkflowPlansBundle.fromJson(json);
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
    final body = <String, dynamic>{
      'title': title.trim(),
      'description':
          description.trim().isEmpty ? title.trim() : description.trim(),
      'priority': priority.wireValue,
      if (startDate != null && startDate.trim().isNotEmpty)
        'start_date': startDate.trim(),
      if (dueDate != null && dueDate.trim().isNotEmpty)
        'due_date': dueDate.trim(),
      if (assigneePrimeIds.isNotEmpty) 'assignee_prime_ids': assigneePrimeIds,
      if (steps.isNotEmpty) 'steps': [for (final s in steps) s.toJson()],
    };
    final json = await _client.postJson('/api/v1/workflows/plans', body);
    return WorkflowPlan.fromJson(_unwrap(json, 'plan'));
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
    final body = <String, dynamic>{
      if (title != null) 'title': title.trim(),
      if (description != null) 'description': description.trim(),
      if (priority != null) 'priority': priority.wireValue,
      if (dueDate != null) 'due_date': dueDate.trim(),
      if (isClosed != null) 'is_closed': isClosed,
    };
    final json = await _client.patchJson(
      '/api/v1/workflows/plans/$planId',
      body,
    );
    return WorkflowPlan.fromJson(_unwrap(json, 'plan'));
  }

  @override
  Future<void> deleteWorkflowPlan(int planId) async {
    await _client.deleteJson('/api/v1/workflows/plans/$planId');
  }

  @override
  Future<WorkflowPlan> addPlanStep(
    int planId, {
    required String stepTitle,
    int? stepNumber,
  }) async {
    final body = <String, dynamic>{
      'step_title': stepTitle.trim(),
      if (stepNumber != null) 'step_number': stepNumber,
    };
    final json = await _client.postJson(
      '/api/v1/workflows/plans/$planId/steps',
      body,
    );
    return WorkflowPlan.fromJson(_unwrap(json, 'plan'));
  }

  @override
  Future<WorkflowPlan> togglePlanStep(
    int planId,
    int stepId, {
    required bool isCompleted,
    String? stepTitle,
  }) async {
    final body = <String, dynamic>{
      'is_completed': isCompleted,
      if (stepTitle != null && stepTitle.trim().isNotEmpty)
        'step_title': stepTitle.trim(),
    };
    final json = await _client.patchJson(
      '/api/v1/workflows/plans/$planId/steps/$stepId',
      body,
    );
    return WorkflowPlan.fromJson(_unwrap(json, 'plan'));
  }

  @override
  Future<StaffWorkloadBundle> getStaffWorkload() async {
    final json = await _client.getJson('/api/v1/workflows/staff-workload');
    return StaffWorkloadBundle.fromJson(json);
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
    final query = <String, String>{
      if (schoolId != null) 'school_id': '$schoolId',
      if (roleType != null) 'role_type': roleType.wireValue,
      if (isOpen != null) 'is_open': isOpen ? 'true' : 'false',
    };
    final json = await _client.getJson(
      '/api/v1/vacancies',
      query: query.isEmpty ? null : query,
    );
    return VacanciesBundle.fromJson(json);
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
    final body = <String, dynamic>{
      'title': title.trim(),
      'description': description.trim(),
      'role_type': roleType.wireValue,
      if (employmentType != null && employmentType.trim().isNotEmpty)
        'employment_type': employmentType.trim(),
      if (subjectId != null) 'subject_id': subjectId,
      'experience_years': experienceYears,
      if (salaryRange != null && salaryRange.trim().isNotEmpty)
        'salary_range': salaryRange.trim(),
      'is_open': isOpen,
    };
    final json = await _client.postJson('/api/v1/vacancies', body);
    return VacancyRecord.fromJson(_unwrap(json, 'vacancy'));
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
    final body = <String, dynamic>{
      if (title != null) 'title': title.trim(),
      if (description != null) 'description': description.trim(),
      if (roleType != null) 'role_type': roleType.wireValue,
      if (employmentType != null) 'employment_type': employmentType.trim(),
      if (experienceYears != null) 'experience_years': experienceYears,
      if (salaryRange != null) 'salary_range': salaryRange.trim(),
      if (isOpen != null) 'is_open': isOpen,
    };
    final json = await _client.patchJson('/api/v1/vacancies/$vacancyId', body);
    return VacancyRecord.fromJson(_unwrap(json, 'vacancy'));
  }

  @override
  Future<void> deleteVacancy(int vacancyId) async {
    await _client.deleteJson('/api/v1/vacancies/$vacancyId');
  }

  @override
  Future<VacancyRepliesBundle> listVacancyReplies({
    int? vacancyId,
    VacancyReplyStatus? status,
  }) async {
    final query = <String, String>{
      if (vacancyId != null) 'vacancy_id': '$vacancyId',
      if (status != null) 'status': status.wireValue,
    };
    final json = await _client.getJson(
      '/api/v1/vacancies/replies',
      query: query.isEmpty ? null : query,
    );
    return VacancyRepliesBundle.fromJson(json);
  }

  @override
  Future<VacancyReplyRecord> applyToVacancy(
    int vacancyId, {
    required String coverNote,
    int? resumeDocumentId,
  }) async {
    final body = <String, dynamic>{
      'cover_note': coverNote.trim(),
      if (resumeDocumentId != null) 'resume_document_id': resumeDocumentId,
    };
    final json = await _client.postJson(
      '/api/v1/vacancies/$vacancyId/apply',
      body,
    );
    return VacancyReplyRecord.fromJson(_unwrap(json, 'reply'));
  }

  @override
  Future<VacancyReplyRecord> shortlistApplicant(
    int replyId, {
    VacancyReplyStatus status = VacancyReplyStatus.shortlisted,
    String? interviewDate,
    String? interviewTime,
    String? interviewNotes,
  }) async {
    final body = <String, dynamic>{
      'status': status.wireValue,
      if (interviewDate != null && interviewDate.trim().isNotEmpty)
        'interview_date': interviewDate.trim(),
      if (interviewTime != null && interviewTime.trim().isNotEmpty)
        'interview_time': interviewTime.trim(),
      if (interviewNotes != null && interviewNotes.trim().isNotEmpty)
        'interview_notes': interviewNotes.trim(),
    };
    final json = await _client.postJson(
      '/api/v1/vacancies/replies/$replyId/shortlist',
      body,
    );
    return VacancyReplyRecord.fromJson(_unwrap(json, 'reply'));
  }

  @override
  Future<List<HiringReviewRecord>> listHiringReviews({int? vacancyId}) async {
    final json = await _client.getJson(
      '/api/v1/vacancies/reviews',
      query:
          vacancyId == null
              ? null
              : <String, String>{'vacancy_id': '$vacancyId'},
    );
    final raw = json['reviews'] as List<dynamic>? ?? const [];
    return [
      for (final item in raw)
        if (item is Map<String, dynamic>) HiringReviewRecord.fromJson(item),
    ];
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
    final body = <String, dynamic>{
      'candidate_user_id': candidateUserId,
      if (vacancyId != null) 'vacancy_id': vacancyId,
      if (subjectId != null) 'subject_id': subjectId,
      'rating': rating,
      'title': title.trim(),
      'description': description.trim(),
    };
    final json = await _client.postJson('/api/v1/vacancies/reviews', body);
    return HiringReviewRecord.fromJson(_unwrap(json, 'review'));
  }

  @override
  Future<VacancyMessagesBundle> listVacancyMessages(int vacancyId) async {
    final json = await _client.getJson('/api/v1/vacancies/$vacancyId/messages');
    return VacancyMessagesBundle.fromJson(json);
  }

  @override
  Future<VacancyMessageRecord> postVacancyMessage(
    int vacancyId, {
    required String message,
    int? vacancyReplyId,
  }) async {
    final body = <String, dynamic>{
      'message': message.trim(),
      if (vacancyReplyId != null) 'vacancy_reply_id': vacancyReplyId,
    };
    final json = await _client.postJson(
      '/api/v1/vacancies/$vacancyId/messages',
      body,
    );
    return VacancyMessageRecord.fromJson(_unwrap(json, 'message'));
  }

  @override
  Future<CandidateProfile> getCandidateProfile() async {
    final json = await _client.getJson('/api/v1/applications/profile');
    return CandidateProfile.fromJson(_unwrap(json, 'profile'));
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
    final body = <String, dynamic>{
      'bio': bio.trim(),
      'highest_qualification': highestQualification.trim(),
      'experience_years': experienceYears,
      'last_job': lastJob.trim(),
      'preferred_role_type': preferredRoleType.wireValue,
      if (expectedSalaryRange != null && expectedSalaryRange.trim().isNotEmpty)
        'expected_salary_range': expectedSalaryRange.trim(),
      if (includeResumeDocumentId || resumeDocumentId != null)
        'resume_document_id': resumeDocumentId,
      if (subjectIds != null) 'subject_ids': subjectIds,
    };
    final json = await _putJson('/api/v1/applications/profile', body);
    return CandidateProfile.fromJson(_unwrap(json, 'profile'));
  }

  // ---------------------------------------------------------------------------
  // S3.6 — Alumni Management (`Directory`, `Batches`, `Join Applications`)
  // ---------------------------------------------------------------------------

  @override
  Future<AlumniBatchesBundle> listAlumniBatches({int? schoolId}) async {
    final json = await _client.getJson(
      '/api/v1/alumni/batches',
      query:
          schoolId == null ? null : <String, String>{'school_id': '$schoolId'},
    );
    return AlumniBatchesBundle.fromJson(json);
  }

  @override
  Future<AlumniBatchRecord> createAlumniBatch({
    required int graduationYear,
    String? className,
    String description = '',
    String? classAbb,
    List<AlumniDivisionDraft>? divisions,
  }) async {
    final body = <String, dynamic>{
      'graduation_year': graduationYear,
      if (className != null && className.trim().isNotEmpty)
        'class_name': className.trim(),
      'description': description.trim(),
      if (classAbb != null && classAbb.trim().isNotEmpty)
        'class_abb': classAbb.trim(),
      if (divisions != null && divisions.isNotEmpty)
        'divisions': [for (final d in divisions) d.toJson()],
    };
    final json = await _client.postJson('/api/v1/alumni/batches', body);
    return AlumniBatchRecord.fromJson(_unwrap(json, 'batch'));
  }

  @override
  Future<AlumniBatchRecord> updateAlumniBatch(
    int batchId, {
    int? graduationYear,
    String? className,
    String? description,
  }) async {
    final body = <String, dynamic>{
      if (graduationYear != null) 'graduation_year': graduationYear,
      if (className != null) 'class_name': className.trim(),
      if (description != null) 'description': description.trim(),
    };
    final json = await _client.patchJson(
      '/api/v1/alumni/batches/$batchId',
      body,
    );
    return AlumniBatchRecord.fromJson(_unwrap(json, 'batch'));
  }

  @override
  Future<AlumniApplicationsBundle> listAlumniApplications({
    AlumniApplicationStatus? status,
  }) async {
    final json = await _client.getJson(
      '/api/v1/alumni/applications',
      query:
          status == null ? null : <String, String>{'status': status.wireValue},
    );
    return AlumniApplicationsBundle.fromJson(json);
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
    final body = <String, dynamic>{
      if (schoolId != null) 'school_id': schoolId,
      'graduation_year': graduationYear,
      if (batchId != null) 'ex_student_class_id': batchId,
      if (divisionId != null) 'ex_student_division_id': divisionId,
      'note': note.trim(),
      if (currentOccupation != null && currentOccupation.trim().isNotEmpty)
        'current_occupation': currentOccupation.trim(),
      if (proofDocumentId != null) 'proof_document_id': proofDocumentId,
    };
    final json = await _client.postJson('/api/v1/alumni/applications', body);
    return AlumniApplicationRecord.fromJson(_unwrap(json, 'application'));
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
    final body = <String, dynamic>{
      'decision': decision.trim().toLowerCase(),
      if (graduationYear != null) 'graduation_year': graduationYear,
      if (batchId != null) 'ex_student_class_id': batchId,
      if (divisionId != null) 'ex_student_division_id': divisionId,
      if (higherEducation != null && higherEducation.trim().isNotEmpty)
        'higher_education': higherEducation.trim(),
      'is_featured_alumni': isFeaturedAlumni,
      if (reasonRejected != null && reasonRejected.trim().isNotEmpty)
        'reason_rejected': reasonRejected.trim(),
    };
    final json = await _client.postJson(
      '/api/v1/alumni/applications/$applicationId/decide',
      body,
    );
    return AlumniApplicationDecisionResult.fromJson(json);
  }

  @override
  Future<AlumniDirectoryBundle> listAlumniDirectory({
    int? graduationYear,
    String? query,
    int? schoolId,
  }) async {
    final q = <String, String>{
      if (graduationYear != null) 'graduation_year': '$graduationYear',
      if (query != null && query.trim().isNotEmpty) 'q': query.trim(),
      if (schoolId != null) 'school_id': '$schoolId',
    };
    final json = await _client.getJson(
      '/api/v1/alumni/directory',
      query: q.isEmpty ? null : q,
    );
    return AlumniDirectoryBundle.fromJson(json);
  }

  // ---------------------------------------------------------------------------
  // Internal PUT helper (`PUT /api/v1/applications/profile`)
  // ---------------------------------------------------------------------------

  Future<Map<String, dynamic>> _putJson(
    String path,
    Map<String, dynamic> body,
  ) async {
    final headers = <String, String>{
      'accept': 'application/json',
      'content-type': 'application/json',
    };
    final token = await _client.readStoredToken();
    if (token != null && token.isNotEmpty) {
      headers['authorization'] = 'Bearer $token';
    }
    final uri = AppConfig.buildApiUri(_client.baseUrl, path);
    final ownsClient = _putHttpClient == null;
    final activeClient = _putHttpClient ?? http.Client();
    late final http.Response response;
    try {
      response = await activeClient
          .put(uri, headers: headers, body: jsonEncode(body))
          .timeout(const Duration(seconds: 10));
    } finally {
      if (ownsClient) {
        activeClient.close();
      }
    }

    Map<String, dynamic> decoded = const <String, dynamic>{};
    if (response.body.trim().isNotEmpty) {
      try {
        final raw = jsonDecode(response.body);
        if (raw is Map<String, dynamic>) {
          decoded = raw;
        }
      } catch (_) {}
    }

    if (response.statusCode == 401) {
      await _client.setToken(null);
      throw _buildPutException(response.statusCode, decoded, 'unauthenticated');
    }
    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw _buildPutException(response.statusCode, decoded, 'request_failed');
    }
    return decoded;
  }

  ApiException _buildPutException(
    int statusCode,
    Map<String, dynamic> payload,
    String fallbackCode,
  ) {
    final err = payload['error'];
    if (err is Map<String, dynamic>) {
      return ApiException(
        statusCode: statusCode,
        code: (err['code'] as String?) ?? fallbackCode,
        message: (err['message'] as String?) ?? 'Request failed ($statusCode).',
        details:
            err['details'] is Map<String, dynamic>
                ? err['details'] as Map<String, dynamic>
                : const <String, dynamic>{},
      );
    }
    return ApiException(
      statusCode: statusCode,
      code: fallbackCode,
      message: 'Request failed ($statusCode).',
    );
  }

  static Map<String, dynamic> _unwrap(Map<String, dynamic> json, String key) {
    final nested = json[key];
    if (nested is Map<String, dynamic>) {
      return nested;
    }
    return json;
  }
}
