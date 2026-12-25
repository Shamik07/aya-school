import 'dart:convert';

import 'package:flutter_aya/core/api/aya_api_client.dart';
import 'package:flutter_aya/core/workflows_hiring/http_workflows_hiring_api.dart';
import 'package:flutter_aya/core/workflows_hiring/workflows_hiring_models.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  group('HttpWorkflowsHiringApi (S3.4, S3.5, S3.6)', () {
    test(
      'verifies S3.4 Staff Workflows (Assign, Plan, Step Toggles, and Staff Workload)',
      () async {
        Map<String, dynamic>? capturedCreateAssign;
        Map<String, dynamic>? capturedStepPatch;
        Map<String, dynamic>? capturedCreatePlan;
        var deletedTask = false;
        var deletedPlan = false;

        final mockHttp = MockClient((request) async {
          final route = '${request.method} ${request.url.path}';
          switch (route) {
            case 'GET /api/v1/workflows/assignments':
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'assignments': [
                    {
                      'task_id': 1,
                      'school_id': 1,
                      'title': 'Term 2 Admissions Audit',
                      'description': 'Verify dossiers',
                      'priority': 'high',
                      'is_closed': false,
                      'due_date': '2026-12-30T18:00:00Z',
                      'assignees': [
                        {
                          'assign_task_people_id': 2,
                          'employee_id': 12,
                          'prime_id': 121,
                          'name': 'Nikhil Joshi',
                          'sub_role': 'staff_type_a',
                          'is_creator': false,
                        },
                      ],
                      'steps': [
                        {
                          'step_id': 1,
                          'step_number': 1,
                          'step_title': 'Export checklist',
                          'is_completed': true,
                        },
                        {
                          'step_id': 2,
                          'step_number': 2,
                          'step_title': 'Verify TC rack',
                          'is_completed': false,
                        },
                      ],
                      'total_steps': 2,
                      'completed_steps': 1,
                      'progress_percent': 50,
                    },
                  ],
                }),
                200,
              );

            case 'POST /api/v1/workflows/assignments':
              capturedCreateAssign =
                  jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'assignment': {
                    'task_id': 10,
                    'school_id': 1,
                    'title': capturedCreateAssign!['title'],
                    'description': capturedCreateAssign!['description'],
                    'priority': capturedCreateAssign!['priority'],
                    'is_closed': false,
                    'steps': [
                      {
                        'step_id': 21,
                        'step_number': 1,
                        'step_title': 'Check RTO scan',
                        'is_completed': false,
                      },
                    ],
                    'total_steps': 1,
                    'completed_steps': 0,
                    'progress_percent': 0,
                  },
                }),
                201,
              );

            case 'PATCH /api/v1/workflows/assignments/10':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'assignment': {
                    'task_id': 10,
                    'school_id': 1,
                    'title': body['title'] ?? 'Fleet Compliance Check',
                    'description': 'Updated',
                    'priority': 'urgent',
                    'is_closed': body['is_closed'] == true,
                    'steps': const <Map<String, dynamic>>[],
                    'total_steps': 0,
                    'completed_steps': 0,
                    'progress_percent': body['is_closed'] == true ? 100 : 0,
                  },
                }),
                200,
              );

            case 'DELETE /api/v1/workflows/assignments/10':
              deletedTask = true;
              return http.Response(
                jsonEncode({'deleted': true, 'task_id': 10}),
                200,
              );

            case 'POST /api/v1/workflows/assignments/10/steps':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'step_id': 22,
                  'progress_percent': 50,
                  'assignment': {
                    'task_id': 10,
                    'school_id': 1,
                    'title': 'Fleet Compliance Check',
                    'description': 'Desc',
                    'priority': 'urgent',
                    'is_closed': false,
                    'steps': [
                      {
                        'step_id': 21,
                        'step_number': 1,
                        'step_title': 'Check RTO scan',
                        'is_completed': true,
                      },
                      {
                        'step_id': 22,
                        'step_number': 2,
                        'step_title': body['step_title'],
                        'is_completed': false,
                      },
                    ],
                    'total_steps': 2,
                    'completed_steps': 1,
                    'progress_percent': 50,
                  },
                }),
                201,
              );

            case 'PATCH /api/v1/workflows/assignments/10/steps/22':
              capturedStepPatch =
                  jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'step_id': 22,
                  'is_completed': capturedStepPatch!['is_completed'],
                  'progress_percent': 100,
                  'assignment': {
                    'task_id': 10,
                    'school_id': 1,
                    'title': 'Fleet Compliance Check',
                    'description': 'Desc',
                    'priority': 'urgent',
                    'is_closed': false,
                    'steps': [
                      {
                        'step_id': 21,
                        'step_number': 1,
                        'step_title': 'Check RTO scan',
                        'is_completed': true,
                      },
                      {
                        'step_id': 22,
                        'step_number': 2,
                        'step_title': 'Sign off register',
                        'is_completed': true,
                      },
                    ],
                    'total_steps': 2,
                    'completed_steps': 2,
                    'progress_percent': 100,
                  },
                }),
                200,
              );

            case 'GET /api/v1/workflows/plans':
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'plans': [
                    {
                      'plan_id': 1,
                      'school_id': 1,
                      'title': 'Annual STEM Showcase',
                      'description': 'Plan',
                      'priority': 'high',
                      'is_closed': false,
                      'steps': const <Map<String, dynamic>>[],
                      'total_steps': 0,
                      'completed_steps': 0,
                      'progress_percent': 0,
                    },
                  ],
                }),
                200,
              );

            case 'POST /api/v1/workflows/plans':
              capturedCreatePlan =
                  jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'plan': {
                    'plan_id': 5,
                    'school_id': 1,
                    'title': capturedCreatePlan!['title'],
                    'description': capturedCreatePlan!['description'],
                    'priority': capturedCreatePlan!['priority'],
                    'is_closed': false,
                    'steps': [
                      {
                        'step_id': 31,
                        'step_number': 1,
                        'step_title': 'Audit statutory files',
                        'is_completed': false,
                      },
                    ],
                    'total_steps': 1,
                    'completed_steps': 0,
                    'progress_percent': 0,
                  },
                }),
                201,
              );

            case 'PATCH /api/v1/workflows/plans/5':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'plan': {
                    'plan_id': 5,
                    'school_id': 1,
                    'title': 'Annual Inspection Prep',
                    'description': 'Scope',
                    'priority': 'high',
                    'is_closed': body['is_closed'] == true,
                    'steps': const <Map<String, dynamic>>[],
                    'total_steps': 0,
                    'completed_steps': 0,
                    'progress_percent': 100,
                  },
                }),
                200,
              );

            case 'POST /api/v1/workflows/plans/5/steps':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'plan': {
                    'plan_id': 5,
                    'school_id': 1,
                    'title': 'Annual Inspection Prep',
                    'description': 'Scope',
                    'priority': 'high',
                    'is_closed': false,
                    'steps': [
                      {
                        'step_id': 32,
                        'step_number': 1,
                        'step_title': body['step_title'],
                        'is_completed': false,
                      },
                    ],
                    'total_steps': 1,
                    'completed_steps': 0,
                    'progress_percent': 0,
                  },
                }),
                201,
              );

            case 'PATCH /api/v1/workflows/plans/5/steps/32':
              return http.Response(
                jsonEncode({
                  'plan': {
                    'plan_id': 5,
                    'school_id': 1,
                    'title': 'Annual Inspection Prep',
                    'description': 'Scope',
                    'priority': 'high',
                    'is_closed': false,
                    'steps': [
                      {
                        'step_id': 32,
                        'step_number': 1,
                        'step_title': 'Lab safety sign-off',
                        'is_completed': true,
                      },
                    ],
                    'total_steps': 1,
                    'completed_steps': 1,
                    'progress_percent': 100,
                  },
                }),
                200,
              );

            case 'DELETE /api/v1/workflows/plans/5':
              deletedPlan = true;
              return http.Response(
                jsonEncode({'deleted': true, 'plan_id': 5}),
                200,
              );

            case 'GET /api/v1/workflows/staff-workload':
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'summary': {
                    'total_staff': 2,
                    'assigned_count': 1,
                    'unassigned_count': 1,
                  },
                  'staff': [
                    {
                      'employee_id': 12,
                      'employee_reg_id': 'EMP-S1-012',
                      'prime_id': 121,
                      'name': 'Nikhil Joshi',
                      'role': 'staff',
                      'sub_role': 'staff_type_a',
                      'job_title': 'Registrar',
                      'active_assignments': 1,
                      'active_plans': 0,
                      'active_tasks': 1,
                      'is_unassigned': false,
                    },
                    {
                      'employee_id': 15,
                      'employee_reg_id': 'EMP-S1-015',
                      'prime_id': 124,
                      'name': 'Harish Shetty',
                      'role': 'staff',
                      'sub_role': 'staff_type_d',
                      'job_title': 'Fleet Officer',
                      'active_assignments': 0,
                      'active_plans': 0,
                      'active_tasks': 0,
                      'is_unassigned': true,
                    },
                  ],
                  'unassigned_staff': [
                    {
                      'employee_id': 15,
                      'employee_reg_id': 'EMP-S1-015',
                      'prime_id': 124,
                      'name': 'Harish Shetty',
                      'role': 'staff',
                      'sub_role': 'staff_type_d',
                      'job_title': 'Fleet Officer',
                      'active_assignments': 0,
                      'active_plans': 0,
                      'active_tasks': 0,
                      'is_unassigned': true,
                    },
                  ],
                }),
                200,
              );
          }
          return http.Response('Unhandled $route', 500);
        });

        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: mockHttp,
        );
        await client.setToken('stage3-test-token');
        final api = HttpWorkflowsHiringApi(client, httpClient: mockHttp);

        final assignBundle = await api.listWorkflowAssignments();
        expect(assignBundle.assignments.single.progressPercent, 50);

        final createdAssign = await api.createWorkflowAssignment(
          title: 'Fleet Compliance Check',
          description: 'Inspect PUC and RTO fitness',
          priority: WorkflowPriority.urgent,
          assigneePrimeIds: const [124],
          steps: const [WorkflowStepDraft(title: 'Check RTO scan')],
        );
        expect(createdAssign.taskId, 10);
        expect(capturedCreateAssign!['assignee_prime_ids'], [124]);

        final withAddedStep = await api.addAssignmentStep(
          10,
          stepTitle: 'Sign off register',
        );
        expect(withAddedStep.totalSteps, 2);

        final completedAssign = await api.toggleAssignmentStep(
          10,
          22,
          isCompleted: true,
        );
        expect(completedAssign.progressPercent, 100);
        expect(capturedStepPatch!['is_completed'], isTrue);

        final closedAssign = await api.updateWorkflowAssignment(
          10,
          isClosed: true,
        );
        expect(closedAssign.isClosed, isTrue);

        await api.deleteWorkflowAssignment(10);
        expect(deletedTask, isTrue);

        final planBundle = await api.listWorkflowPlans();
        expect(planBundle.plans.single.title, 'Annual STEM Showcase');

        final createdPlan = await api.createWorkflowPlan(
          title: 'Annual Inspection Prep',
          priority: WorkflowPriority.high,
          steps: const [WorkflowStepDraft(title: 'Audit statutory files')],
        );
        expect(createdPlan.planId, 5);
        expect(capturedCreatePlan!['priority'], 'high');

        final stepAddedPlan = await api.addPlanStep(
          5,
          stepTitle: 'Lab safety sign-off',
        );
        expect(stepAddedPlan.steps.single.stepId, 32);

        final toggledPlan = await api.togglePlanStep(5, 32, isCompleted: true);
        expect(toggledPlan.progressPercent, 100);

        final closedPlan = await api.updateWorkflowPlan(5, isClosed: true);
        expect(closedPlan.isClosed, isTrue);

        await api.deleteWorkflowPlan(5);
        expect(deletedPlan, isTrue);

        final workload = await api.getStaffWorkload();
        expect(workload.summary.unassignedCount, 1);
        expect(workload.unassignedStaff.single.name, 'Harish Shetty');
      },
    );

    test(
      'verifies S3.5 Vacancies, Applications, Shortlisting, Reviews, Messages, and PUT /applications/profile',
      () async {
        Map<String, dynamic>? capturedProfilePut;
        Map<String, dynamic>? capturedShortlist;
        String? capturedAuthHeaderOnPut;
        var deletedVacancy = false;

        final mockHttp = MockClient((request) async {
          final route = '${request.method} ${request.url.path}';
          switch (route) {
            case 'GET /api/v1/vacancies':
              expect(request.url.queryParameters['role_type'], 'teacher');
              expect(request.url.queryParameters['is_open'], 'true');
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'vacancies': [
                    {
                      'vacancy_id': 1,
                      'school_id': 1,
                      'school_title': 'Aya Demo Academy',
                      'title': 'Mathematics Teacher',
                      'role_type': 'teacher',
                      'employment_type': 'full_time',
                      'subject_id': 1,
                      'subject_title': 'Mathematics',
                      'experience_years': 3,
                      'salary_range': 'INR 42,000 - 52,000',
                      'is_open': true,
                      'number_of_applicants': 1,
                    },
                  ],
                }),
                200,
              );

            case 'POST /api/v1/vacancies':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'vacancy': {
                    'vacancy_id': 7,
                    'school_id': 1,
                    'title': body['title'],
                    'role_type': body['role_type'],
                    'employment_type': 'visiting_tutor',
                    'experience_years': body['experience_years'],
                    'is_open': true,
                    'number_of_applicants': 0,
                  },
                }),
                201,
              );

            case 'PATCH /api/v1/vacancies/7':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'vacancy': {
                    'vacancy_id': 7,
                    'school_id': 1,
                    'title': 'Physics Tutor',
                    'role_type': 'tutor',
                    'employment_type': 'visiting_tutor',
                    'is_open': body['is_open'] ?? false,
                    'number_of_applicants': 1,
                  },
                }),
                200,
              );

            case 'DELETE /api/v1/vacancies/7':
              deletedVacancy = true;
              return http.Response(
                jsonEncode({'deleted': true, 'vacancy_id': 7}),
                200,
              );

            case 'POST /api/v1/vacancies/1/apply':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'reply': {
                    'vacancy_reply_id': 14,
                    'vacancy_id': 1,
                    'vacancy_title': 'Mathematics Teacher',
                    'role_type': 'teacher',
                    'candidate_user_id': 104,
                    'candidate_name': 'Kabir Sharma',
                    'cover_note': body['cover_note'],
                    'resume_document_id': body['resume_document_id'],
                    'status': 'applied',
                  },
                }),
                201,
              );

            case 'GET /api/v1/vacancies/replies':
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'replies': [
                    {
                      'vacancy_reply_id': 14,
                      'vacancy_id': 1,
                      'vacancy_title': 'Mathematics Teacher',
                      'role_type': 'teacher',
                      'candidate_user_id': 104,
                      'candidate_name': 'Kabir Sharma',
                      'cover_note': 'Olympiad coach',
                      'resume_document_id': 6,
                      'status': 'applied',
                    },
                  ],
                }),
                200,
              );

            case 'POST /api/v1/vacancies/replies/14/shortlist':
              capturedShortlist =
                  jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'reply': {
                    'vacancy_reply_id': 14,
                    'vacancy_id': 1,
                    'vacancy_title': 'Mathematics Teacher',
                    'role_type': 'teacher',
                    'candidate_user_id': 104,
                    'candidate_name': 'Kabir Sharma',
                    'cover_note': 'Olympiad coach',
                    'resume_document_id': 6,
                    'status': capturedShortlist!['status'],
                    'interview_date': capturedShortlist!['interview_date'],
                  },
                }),
                200,
              );

            case 'GET /api/v1/vacancies/reviews':
              return http.Response(
                jsonEncode({
                  'reviews': [
                    {
                      'review_id': 1,
                      'vacancy_id': 1,
                      'candidate_user_id': 104,
                      'candidate_name': 'Kabir Sharma',
                      'rating': 5,
                      'title': 'Excellent Demo',
                      'description': 'Clear fractions lesson',
                    },
                  ],
                }),
                200,
              );

            case 'POST /api/v1/vacancies/reviews':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'review': {
                    'review_id': 2,
                    'vacancy_id': body['vacancy_id'],
                    'candidate_user_id': body['candidate_user_id'],
                    'rating': body['rating'],
                    'title': body['title'],
                    'description': body['description'],
                  },
                }),
                201,
              );

            case 'GET /api/v1/vacancies/1/messages':
              return http.Response(
                jsonEncode({
                  'vacancy_id': 1,
                  'vacancy_title': 'Mathematics Teacher',
                  'messages': [
                    {
                      'message_id': 1,
                      'thread_id': 1,
                      'vacancy_id': 1,
                      'sender_user_id': 105,
                      'sender_name': 'Dr. Asha Nair',
                      'is_candidate': false,
                      'message': 'Welcome!',
                    },
                  ],
                }),
                200,
              );

            case 'POST /api/v1/vacancies/1/messages':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'message': {
                    'message_id': 2,
                    'thread_id': 1,
                    'vacancy_id': 1,
                    'sender_user_id': 104,
                    'sender_name': 'Kabir Sharma',
                    'is_candidate': true,
                    'message': body['message'],
                  },
                }),
                201,
              );

            case 'GET /api/v1/applications/profile':
              return http.Response(
                jsonEncode({
                  'user_id': 104,
                  'name': 'Kabir Sharma',
                  'email': 'teacher.kabir@aya.example.test',
                  'bio': 'Math lead',
                  'highest_qualification': 'M.Sc., B.Ed.',
                  'experience_years': 5,
                  'preferred_role_type': 'teacher',
                  'resume_document_id': 6,
                  'subject_ids': [1],
                }),
                200,
              );

            case 'PUT /api/v1/applications/profile':
              capturedAuthHeaderOnPut = request.headers['authorization'];
              capturedProfilePut =
                  jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'profile': {
                    'user_id': 104,
                    'name': 'Kabir Sharma',
                    'email': 'teacher.kabir@aya.example.test',
                    'bio': capturedProfilePut!['bio'],
                    'highest_qualification':
                        capturedProfilePut!['highest_qualification'],
                    'experience_years': capturedProfilePut!['experience_years'],
                    'preferred_role_type':
                        capturedProfilePut!['preferred_role_type'],
                    'resume_document_id':
                        capturedProfilePut!['resume_document_id'],
                    'subject_ids': capturedProfilePut!['subject_ids'],
                  },
                }),
                200,
              );
          }
          return http.Response('Unhandled $route', 500);
        });

        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: mockHttp,
        );
        await client.setToken('bearer-hiring-token');
        final api = HttpWorkflowsHiringApi(client, httpClient: mockHttp);

        final vacs = await api.listVacancies(
          roleType: VacancyRoleType.teacher,
          isOpen: true,
        );
        expect(vacs.vacancies.single.title, 'Mathematics Teacher');

        final createdVac = await api.createVacancy(
          title: 'Physics Tutor',
          roleType: VacancyRoleType.tutor,
          experienceYears: 2,
        );
        expect(createdVac.vacancyId, 7);

        final closedVac = await api.updateVacancy(7, isOpen: false);
        expect(closedVac.isOpen, isFalse);

        await api.deleteVacancy(7);
        expect(deletedVacancy, isTrue);

        final applied = await api.applyToVacancy(
          1,
          coverNote: 'Olympiad coach',
          resumeDocumentId: 6,
        );
        expect(applied.resumeDocumentId, 6);

        final replies = await api.listVacancyReplies();
        expect(replies.replies.single.candidateName, 'Kabir Sharma');

        final shortlisted = await api.shortlistApplicant(
          14,
          status: VacancyReplyStatus.interview,
          interviewDate: '2026-12-28',
        );
        expect(shortlisted.status, VacancyReplyStatus.interview);
        expect(capturedShortlist!['interview_date'], '2026-12-28');

        final revs = await api.listHiringReviews();
        expect(revs.single.rating, 5);

        final createdRev = await api.createHiringReview(
          candidateUserId: 104,
          vacancyId: 1,
          rating: 5,
          title: 'Great Lesson',
          description: 'Engaging delivery',
        );
        expect(createdRev.reviewId, 2);

        final msgs = await api.listVacancyMessages(1);
        expect(msgs.messages.single.message, 'Welcome!');

        final postedMsg = await api.postVacancyMessage(
          1,
          message: 'Confirming 11 AM demo.',
        );
        expect(postedMsg.message, 'Confirming 11 AM demo.');

        final profile = await api.getCandidateProfile();
        expect(profile.highestQualification, 'M.Sc., B.Ed.');

        final updatedProfile = await api.saveCandidateProfile(
          bio: 'Updated educator bio',
          highestQualification: 'M.Sc. Mathematics, B.Ed.',
          experienceYears: 6,
          preferredRoleType: VacancyRoleType.teacher,
          resumeDocumentId: 6,
          includeResumeDocumentId: true,
          subjectIds: const [1, 3],
        );
        expect(capturedAuthHeaderOnPut, 'Bearer bearer-hiring-token');
        expect(updatedProfile.subjectIds, [1, 3]);
      },
    );

    test(
      'verifies S3.6 Alumni Batches, Join Applications, Approval Decision, and Directory Search',
      () async {
        Map<String, dynamic>? capturedDecision;

        final mockHttp = MockClient((request) async {
          final route = '${request.method} ${request.url.path}';
          switch (route) {
            case 'GET /api/v1/alumni/batches':
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'batches': [
                    {
                      'batch_id': 2,
                      'school_id': 1,
                      'graduation_year': 2025,
                      'class_name': 'Class of 2025',
                      'class_abb': 'A25',
                      'alumni_count': 1,
                      'divisions': [
                        {
                          'ex_student_division_id': 2,
                          'division_name': 'Batch 2025 - Division A',
                          'division_abb': '25A',
                        },
                      ],
                    },
                  ],
                }),
                200,
              );

            case 'POST /api/v1/alumni/batches':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'batch': {
                    'batch_id': 9,
                    'school_id': 1,
                    'graduation_year': body['graduation_year'],
                    'class_name': body['class_name'],
                    'class_abb': 'A26',
                    'alumni_count': 0,
                    'divisions': const <Map<String, dynamic>>[],
                  },
                }),
                201,
              );

            case 'PATCH /api/v1/alumni/batches/9':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'batch': {
                    'batch_id': 9,
                    'school_id': 1,
                    'graduation_year': 2026,
                    'class_name': body['class_name'] ?? 'Class of 2026 Honours',
                    'class_abb': 'A26',
                    'alumni_count': 0,
                    'divisions': const <Map<String, dynamic>>[],
                  },
                }),
                200,
              );

            case 'GET /api/v1/alumni/applications':
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'applications': [
                    {
                      'application_id': 1,
                      'school_id': 1,
                      'user_id': 135,
                      'applicant_name': 'Riya Sawant',
                      'graduation_year': 2025,
                      'status': 'pending',
                      'note': 'Roll #14',
                    },
                  ],
                }),
                200,
              );

            case 'POST /api/v1/alumni/applications':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'application': {
                    'application_id': 5,
                    'school_id': 1,
                    'user_id': 132,
                    'applicant_name': 'Sana Qureshi',
                    'graduation_year': body['graduation_year'],
                    'status': 'pending',
                    'note': body['note'],
                  },
                }),
                201,
              );

            case 'POST /api/v1/alumni/applications/1/decide':
              capturedDecision =
                  jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'decision': 'approve',
                  'ex_student_id': 8012,
                  'application': {
                    'application_id': 1,
                    'school_id': 1,
                    'user_id': 135,
                    'applicant_name': 'Riya Sawant',
                    'graduation_year': 2025,
                    'status': 'approved',
                    'note': 'Roll #14',
                  },
                }),
                200,
              );

            case 'GET /api/v1/alumni/directory':
              expect(request.url.queryParameters['graduation_year'], '2025');
              expect(request.url.queryParameters['q'], 'NID');
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'alumni': [
                    {
                      'ex_student_id': 8002,
                      'school_id': 1,
                      'prime_id': 131,
                      'name': 'Arjun Deshpande',
                      'graduation_year': 2025,
                      'is_featured_alumni': true,
                      'higher_education': 'NID Ahmedabad',
                    },
                  ],
                }),
                200,
              );
          }
          return http.Response('Unhandled $route', 500);
        });

        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: mockHttp,
        );
        final api = HttpWorkflowsHiringApi(client, httpClient: mockHttp);

        final batches = await api.listAlumniBatches();
        expect(batches.batches.single.className, 'Class of 2025');

        final createdBatch = await api.createAlumniBatch(
          graduationYear: 2026,
          className: 'Class of 2026',
        );
        expect(createdBatch.batchId, 9);

        final updatedBatch = await api.updateAlumniBatch(
          9,
          className: 'Class of 2026 Honours',
        );
        expect(updatedBatch.className, 'Class of 2026 Honours');

        final apps = await api.listAlumniApplications();
        expect(apps.applications.single.applicantName, 'Riya Sawant');

        final submitted = await api.submitAlumniApplication(
          graduationYear: 2024,
          note: 'Graduated Batch 2024',
        );
        expect(submitted.applicationId, 5);

        final decided = await api.decideAlumniApplication(
          1,
          decision: 'approve',
          isFeaturedAlumni: true,
        );
        expect(decided.exStudentId, 8012);
        expect(capturedDecision!['is_featured_alumni'], isTrue);

        final dir = await api.listAlumniDirectory(
          graduationYear: 2025,
          query: 'NID',
        );
        expect(dir.alumni.single.isFeaturedAlumni, isTrue);
      },
    );
  });
}
