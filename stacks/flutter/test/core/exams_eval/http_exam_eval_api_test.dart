import 'dart:convert';

import 'package:flutter_aya/core/api/aya_api_client.dart';
import 'package:flutter_aya/core/dms/dms_models.dart';
import 'package:flutter_aya/core/exams_eval/exam_eval_models.dart';
import 'package:flutter_aya/core/exams_eval/http_exam_eval_api.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  group('HttpExamEvalApi', () {
    test(
      'verifies 3-tier exams, question bank, paper %PDF-1.4 export, red-pen grading, exam coach CRUD, and 360 evaluations',
      () async {
        Map<String, dynamic>? capturedGradeBody;
        Map<String, dynamic>? capturedPaperBody;
        Map<String, dynamic>? capturedEvalBody;
        String? capturedDeleteExamTierQuery;

        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: MockClient((request) async {
            final routeKey = '${request.method} ${request.url.path}';
            switch (routeKey) {
              case 'GET /api/v1/exams':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'tier_filter': request.url.queryParameters['tier'],
                    'exams': [
                      {
                        'exam_id': 101,
                        'tier': 'unit',
                        'school_id': 1,
                        'subject_id': 1,
                        'subject_title': 'Mathematics',
                        'school_div_id': 1,
                        'div_name': '5-A',
                        'exam_type': 'teacher',
                        'title': 'Unit 1 Fractions Test',
                        'description': 'Fractions & LCM',
                        'max_score': 50,
                        'passing_score': 20,
                        'exam_conducted': true,
                        'results_uploaded': true,
                      },
                    ],
                    'exam_mains': [
                      {
                        'exam_main_id': 301,
                        'tier': 'term',
                        'school_div_id': 1,
                        'title': 'Term 1 Half-Yearly',
                        'description': 'Term board exam',
                        'max_score': 100,
                        'passing_score': 40,
                        'conducted': false,
                        'results_uploaded': false,
                        'linked_exam_ids': [101],
                      },
                    ],
                    'exam_practices': [
                      {
                        'exam_practice_id': 401,
                        'tier': 'practice',
                        'school_id': 1,
                        'school_div_id': 1,
                        'course_year_id': 1,
                        'subject_id': 1,
                        'subject_title': 'Mathematics',
                        'title': 'Fractions Drill',
                        'max_marks': 25,
                        'passing_marks': 10,
                        'is_live': true,
                        'chapter_ids': [1],
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/exams':
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'tier': body['tier'],
                    'exam_practice': {
                      'exam_practice_id': 402,
                      'tier': 'practice',
                      'school_id': 1,
                      'school_div_id': body['school_div_id'],
                      'subject_id': body['subject_id'],
                      'title': body['title'],
                      'description': body['description'],
                      'max_marks': body['max_marks'],
                      'passing_marks': body['passing_marks'],
                      'is_live': true,
                    },
                  }),
                  201,
                );

              case 'PATCH /api/v1/exams/101':
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'tier': 'unit',
                    'exam': {
                      'exam_id': 101,
                      'school_id': 1,
                      'subject_id': 1,
                      'subject_title': 'Mathematics',
                      'school_div_id': 1,
                      'div_name': '5-A',
                      'title': body['title'] ?? 'Updated Unit 1',
                      'description': 'Updated',
                      'max_score': 50,
                      'passing_score': 20,
                      'exam_conducted': true,
                      'results_uploaded': true,
                    },
                  }),
                  200,
                );

              case 'DELETE /api/v1/exams/101':
                capturedDeleteExamTierQuery =
                    request.url.queryParameters['tier'];
                return http.Response(
                  jsonEncode({'deleted': true, 'tier': 'unit', 'exam_id': 101}),
                  200,
                );

              case 'GET /api/v1/exams/101/results':
                return http.Response(
                  jsonEncode({
                    'exam': {
                      'exam_id': 101,
                      'school_id': 1,
                      'subject_id': 1,
                      'subject_title': 'Mathematics',
                      'title': 'Unit 1 Fractions Test',
                      'max_score': 50,
                      'passing_score': 20,
                    },
                    'results': [
                      {
                        'exam_result_id': 901,
                        'student_id': 1001,
                        'student_name': 'Asha Patel',
                        'roll_number': 1,
                        'rank': 1,
                        'obtained_score': 46,
                        'max_score': 50,
                        'passing_score': 20,
                        'teacher_comment': 'Excellent steps',
                      },
                    ],
                  }),
                  200,
                );

              case 'GET /api/v1/question-bank':
                expect(request.url.queryParameters['subject_id'], '1');
                expect(
                  request.url.queryParameters['is_multiple_choice'],
                  'true',
                );
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'questions': [
                      {
                        'question_bank_id': 501,
                        'school_id': 1,
                        'subject_id': 1,
                        'subject_title': 'Mathematics',
                        'chapter_id': 1,
                        'chapter_title': 'Fractions',
                        'difficulty': 2,
                        'marks': 2,
                        'is_public': true,
                        'is_multiple_choice': true,
                        'question_text': 'Which fraction equals 3/4?',
                        'options': {
                          'a': '6/8',
                          'b': '5/8',
                          'c': '4/6',
                          'd': '2/5',
                        },
                        'correct_choice': 'a',
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/question-bank':
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'question': {
                      'question_bank_id': 509,
                      'school_id': 1,
                      'subject_id': body['subject_id'],
                      'chapter_id': body['chapter_id'],
                      'difficulty': body['difficulty'],
                      'marks': body['marks'],
                      'is_multiple_choice': body['is_multiple_choice'],
                      'question_text': body['question_text'],
                      'options': body['options'],
                      'correct_choice': body['correct_choice'],
                    },
                  }),
                  201,
                );

              case 'PATCH /api/v1/question-bank/509':
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'question': {
                      'question_bank_id': 509,
                      'school_id': 1,
                      'subject_id': 1,
                      'chapter_id': 1,
                      'difficulty': body['difficulty'] ?? 3,
                      'marks': body['marks'] ?? 4,
                      'is_multiple_choice': true,
                      'question_text': body['question_text'] ?? 'Updated Q',
                    },
                  }),
                  200,
                );

              case 'DELETE /api/v1/question-bank/509':
                return http.Response(
                  jsonEncode({'deleted': true, 'question_bank_id': 509}),
                  200,
                );

              case 'GET /api/v1/question-papers':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'question_papers': [
                      {
                        'question_paper_id': 601,
                        'school_id': 1,
                        'subject_id': 1,
                        'subject_title': 'Mathematics',
                        'exam_id': 101,
                        'title': 'Unit 1 Official Paper',
                        'duration_minutes': 45,
                        'total_marks': 9,
                        'is_final': true,
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/question-papers':
                capturedPaperBody =
                    jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'question_paper': {
                      'question_paper_id': 602,
                      'school_id': 1,
                      'subject_id': 1,
                      'exam_id': 101,
                      'title': capturedPaperBody!['title'],
                      'duration_minutes':
                          capturedPaperBody!['duration_minutes'],
                      'total_marks': 7,
                      'is_final': true,
                      'sections': [
                        {
                          'question_paper_section_id': 651,
                          'number': 1,
                          'title': 'Section A',
                          'marks': 7,
                          'number_of_questions': 2,
                          'questions': <Map<String, dynamic>>[],
                        },
                      ],
                    },
                  }),
                  201,
                );

              case 'GET /api/v1/question-papers/602':
                return http.Response(
                  jsonEncode({
                    'question_paper': {
                      'question_paper_id': 602,
                      'school_id': 1,
                      'subject_id': 1,
                      'title': 'Mid-Term Multi-Section Paper',
                      'duration_minutes': 60,
                      'total_marks': 7,
                      'sections': <Map<String, dynamic>>[],
                    },
                  }),
                  200,
                );

              case 'POST /api/v1/question-papers/602/export-pdf':
                return http.Response(
                  jsonEncode({
                    'question_paper_id': 602,
                    'exam_id': 101,
                    'total_marks': 7,
                    'exported_by_role': 'teacher',
                    'question_paper_document': {
                      'document_id': 45,
                      'version_id': 45,
                      'title': 'Mid-Term Paper (Printable Question Paper)',
                      'category': 'question_paper',
                      'visibility_scope': 'class',
                      'mime_type': 'application/pdf',
                      'byte_size': 1840,
                      'preview_url': '/api/v1/dms/documents/45/preview',
                    },
                    'solution_paper_document': {
                      'document_id': 46,
                      'version_id': 46,
                      'title': 'Mid-Term Paper (Teacher Solution Key)',
                      'category': 'solution_paper',
                      'visibility_scope': 'exam_confidential',
                      'mime_type': 'application/pdf',
                      'byte_size': 2120,
                      'preview_url': '/api/v1/dms/documents/46/preview',
                    },
                  }),
                  201,
                );

              case 'GET /api/v1/exams/101/submissions':
                return http.Response(
                  jsonEncode({
                    'exam': {
                      'exam_id': 101,
                      'school_id': 1,
                      'subject_id': 1,
                      'school_div_id': 1,
                      'title': 'Unit 1 Fractions Test',
                      'max_score': 50,
                      'passing_score': 20,
                    },
                    'submissions': [
                      {
                        'submission_id': 702,
                        'school_id': 1,
                        'exam_id': 101,
                        'student_id': 1002,
                        'student_name': 'Rohan Patel',
                        'roll_number': 2,
                        'status': 'submitted',
                        'document_ids': [12],
                        'primary_document_id': 12,
                        'max_marks': 50,
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/exams/101/submissions':
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'submission': {
                      'submission_id': 703,
                      'school_id': 1,
                      'exam_id': 101,
                      'student_id': body['student_id'] ?? 1001,
                      'student_name': 'Asha Patel',
                      'status': 'submitted',
                      'document_ids': body['document_ids'],
                      'max_marks': 50,
                    },
                  }),
                  201,
                );

              case 'POST /api/v1/exams/101/submissions/702/grade':
                capturedGradeBody =
                    jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'submission': {
                      'submission_id': 702,
                      'school_id': 1,
                      'exam_id': 101,
                      'student_id': 1002,
                      'student_name': 'Rohan Patel',
                      'status': 'graded',
                      'document_ids': [12],
                      'annotated_document_id': 88,
                      'annotations_json':
                          capturedGradeBody!['annotations_json'],
                      'marks_obtained': capturedGradeBody!['marks_obtained'],
                      'max_marks': capturedGradeBody!['max_marks'],
                      'teacher_remarks': capturedGradeBody!['teacher_remarks'],
                    },
                    'exam_result': {
                      'exam_result_id': 915,
                      'exam_id': 101,
                      'student_id': 1002,
                      'student_name': 'Rohan Patel',
                      'obtained_score': 44,
                      'max_score': 50,
                      'rank': 2,
                      'teacher_comment': capturedGradeBody!['teacher_remarks'],
                    },
                  }),
                  200,
                );

              case 'GET /api/v1/exam-coach/goals':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'goals': [
                      {
                        'student_goal_id': 801,
                        'student_id': 1001,
                        'student_name': 'Asha Patel',
                        'subject_id': 1,
                        'subject_title': 'Mathematics',
                        'target': 95,
                        'predicted': 90,
                        'date_goal': '2027-03-15',
                      },
                    ],
                  }),
                  200,
                );

              case 'POST /api/v1/exam-coach/goals':
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'goal': {
                      'student_goal_id': 805,
                      'student_id': 1001,
                      'student_name': 'Asha Patel',
                      'subject_id': body['subject_id'],
                      'subject_title': 'Science',
                      'target': body['target'],
                      'predicted': 88,
                      'date_goal': body['date_goal'],
                    },
                  }),
                  201,
                );

              case 'PATCH /api/v1/exam-coach/goals/805':
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'goal': {
                      'student_goal_id': 805,
                      'student_id': 1001,
                      'student_name': 'Asha Patel',
                      'subject_id': 2,
                      'subject_title': 'Science',
                      'target': body['target'],
                      'predicted': 90,
                      'date_goal': '2027-04-01',
                    },
                  }),
                  200,
                );

              case 'DELETE /api/v1/exam-coach/goals/805':
                return http.Response(
                  jsonEncode({'deleted': true, 'student_goal_id': 805}),
                  200,
                );

              case 'GET /api/v1/evaluations':
                expect(request.url.queryParameters['target_type'], 'staff');
                expect(
                  request.url.queryParameters['evaluation_month'],
                  '2026-12',
                );
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'evaluations': [
                      {
                        'evaluation_id': 924,
                        'school_id': 1,
                        'target_type': 'staff',
                        'target_id': 4001,
                        'target_name': 'Priya Kulkarni',
                        'evaluation_month': '2026-12',
                        'dimensions': {
                          'academics_mastery': 5,
                          'discipline_punctuality': 5,
                          'participation_teamwork': 4,
                          'communication': 5,
                          'initiative_growth': 4,
                        },
                        'overall_score': 4.6,
                        'overall_percentage': 92,
                        'strengths_note': 'Zero admissions backlog',
                        'evaluator_prime_id': 105,
                        'evaluator_name': 'Principal Nair',
                        'evaluator_role': 'principal',
                      },
                    ],
                    'dimension_averages': {
                      'count': 1,
                      'academics_mastery': 5.0,
                      'discipline_punctuality': 5.0,
                      'participation_teamwork': 4.0,
                      'communication': 5.0,
                      'initiative_growth': 4.0,
                      'overall_score': 4.6,
                    },
                  }),
                  200,
                );

              case 'POST /api/v1/evaluations':
                capturedEvalBody =
                    jsonDecode(request.body) as Map<String, dynamic>;
                return http.Response(
                  jsonEncode({
                    'evaluation': {
                      'evaluation_id': 930,
                      'school_id': 1,
                      'target_type': capturedEvalBody!['target_type'],
                      'target_id': capturedEvalBody!['target_id'],
                      'target_name': 'Kabir Sharma',
                      'evaluation_month': capturedEvalBody!['evaluation_month'],
                      'dimensions': capturedEvalBody!['dimensions'],
                      'overall_score': 4.8,
                      'overall_percentage': 96,
                      'strengths_note': capturedEvalBody!['strengths_note'],
                      'improvement_note': capturedEvalBody!['improvement_note'],
                      'evaluator_prime_id': 105,
                      'evaluator_name': 'Principal Nair',
                      'evaluator_role': 'principal',
                    },
                  }),
                  201,
                );

              case 'GET /api/v1/evaluations/hierarchy':
                return http.Response(
                  jsonEncode({
                    'school_id': 1,
                    'reporting_tree': [
                      {
                        'employee_id': 1,
                        'employee_reg_id': 'EMP-101',
                        'prime_id': 105,
                        'target_type': 'leadership',
                        'target_id': 5001,
                        'sub_role': 'principal',
                        'name': 'Principal Nair',
                        'job_title': 'Campus Principal',
                        'evaluation_count': 0,
                        'subordinates': [
                          {
                            'employee_id': 2,
                            'employee_reg_id': 'EMP-104',
                            'prime_id': 104,
                            'target_type': 'teacher',
                            'target_id': 3001,
                            'sub_role': 'teacher_type_a',
                            'name': 'Kabir Sharma',
                            'job_title': 'Senior Mathematics Lead',
                            'evaluation_count': 1,
                            'average_score': 4.8,
                            'subordinates': <Map<String, dynamic>>[],
                          },
                        ],
                      },
                    ],
                    'supervisor_links': [
                      {
                        'employee_supervisor_id': 1,
                        'supervisor_employee_id': 1,
                        'supervisor_name': 'Principal Nair',
                        'subordinate_employee_id': 2,
                        'subordinate_name': 'Kabir Sharma',
                      },
                    ],
                    'summary_by_target_type': {
                      'teacher': {
                        'target_type': 'teacher',
                        'evaluation_count': 1,
                        'evaluated_targets': 1,
                        'average_overall_score': 4.8,
                      },
                    },
                  }),
                  200,
                );

              default:
                return http.Response('{}', 404);
            }
          }),
        );
        await client.setToken('tok-stage2b');
        final api = HttpExamEvalApi(client);

        // 1. 3-Tier Exams
        final exams = await api.listExams();
        expect(exams.exams.single.title, 'Unit 1 Fractions Test');
        expect(exams.examMains.single.linkedExamIds, [101]);
        expect(exams.examPractices.single.maxMarks, 25);

        final createdPractice = await api.createExam(
          tier: ExamTier.practice,
          title: 'Decimal Speed Quiz',
          schoolDivId: 1,
          subjectId: 1,
          maxScore: 30,
          passingScore: 12,
        );
        expect(createdPractice.tier, ExamTier.practice);
        expect(createdPractice.maxScore, 30);

        final updatedUnit = await api.updateExam(
          101,
          tier: ExamTier.unit,
          title: 'Unit 1 Fractions Final',
        );
        expect(updatedUnit.title, 'Unit 1 Fractions Final');

        await api.deleteExam(101, tier: ExamTier.unit);
        expect(capturedDeleteExamTierQuery, 'unit');

        final results = await api.getExamResults(101);
        expect(results.results.single.obtainedScore, 46);
        expect(results.classAveragePercentage, 92.0);

        // 2. Question Bank
        final qb = await api.listQuestionBank(
          subjectId: 1,
          isMultipleChoice: true,
        );
        expect(qb.single.options?.a, '6/8');
        expect(qb.single.correctChoice, 'a');

        final createdQ = await api.createQuestionBankItem(
          subjectId: 1,
          chapterId: 1,
          questionText: 'What is 1/2 + 1/4?',
          difficulty: 2,
          marks: 2,
          isMultipleChoice: true,
          options: const QuestionBankOptions(
            a: '3/4',
            b: '2/6',
            c: '1/8',
            d: '5/4',
          ),
          correctChoice: 'a',
        );
        expect(createdQ.questionBankId, 509);

        final updatedQ = await api.updateQuestionBankItem(
          509,
          marks: 3,
          questionText: 'Compute 1/2 + 1/4 in simplest terms.',
        );
        expect(updatedQ.marks, 3);
        await api.deleteQuestionBankItem(509);

        // 3. Question Papers & %PDF-1.4 Export
        final papers = await api.listQuestionPapers();
        expect(papers.single.totalMarks, 9);

        final builtPaper = await api.createQuestionPaper(
          examId: 101,
          subjectId: 1,
          title: 'Mid-Term Multi-Section Paper',
          durationMinutes: 60,
          sections: const [
            PaperSectionDraft(
              number: 1,
              title: 'Section A',
              hasMultipleChoice: true,
              questions: [
                PaperQuestionSelection(questionBankId: 501, marks: 2),
                PaperQuestionSelection(questionBankId: 503, marks: 5),
              ],
            ),
          ],
        );
        expect(builtPaper.questionPaperId, 602);
        expect((capturedPaperBody!['sections'] as List).length, 1);

        final fetchedPaper = await api.getQuestionPaper(602);
        expect(fetchedPaper.durationMinutes, 60);

        final exported = await api.exportQuestionPaperPdf(602);
        expect(exported.questionPaperDocument.documentId, 45);
        expect(
          exported.solutionPaperDocument.visibilityScope,
          DmsVisibilityScope.examConfidential,
        );
        expect(
          exported.questionPaperDocument
              .toDmsDocument(schoolId: 1)
              .currentVersion
              ?.mimeType,
          'application/pdf',
        );

        // 4. Answer-Sheet Submissions & Red-Pen Grading
        final subs = await api.listExamSubmissions(101);
        expect(subs.submissions.single.studentName, 'Rohan Patel');

        final submitted = await api.submitAnswerSheets(
          101,
          studentId: 1001,
          documentIds: const [15],
        );
        expect(submitted.documentIds, [15]);

        final graded = await api.gradeExamSubmission(
          101,
          702,
          marksObtained: 44,
          maxMarks: 50,
          teacherRemarks: 'Strong LCM working!',
          annotationsJson: const [
            {'id': 'stamp_1', 'tool': 'checkStamp', 'x': 40.0, 'y': 50.0},
          ],
          annotatedPngBase64:
              'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==',
        );
        expect(graded.submission?.isGraded, isTrue);
        expect(graded.examResult.obtainedScore, 44);
        expect(capturedGradeBody!['annotations_json'], isA<List<dynamic>>());
        expect(capturedGradeBody!['annotated_png_base64'], isNotEmpty);

        // 5. Exam Coach Goals CRUD
        final goals = await api.listExamCoachGoals();
        expect(goals.single.target, 95);

        final createdGoal = await api.createExamCoachGoal(
          subjectId: 2,
          target: 92,
          dateGoal: '2027-03-31',
        );
        expect(createdGoal.studentGoalId, 805);

        final updatedGoal = await api.updateExamCoachGoal(805, target: 96);
        expect(updatedGoal.target, 96);
        await api.deleteExamCoachGoal(805);

        // 6. 360-Degree Evaluations & Hierarchy
        final evals = await api.listEvaluations(
          targetType: EvaluationTargetType.staff,
          evaluationMonth: '2026-12',
        );
        expect(evals.evaluations.single.targetName, 'Priya Kulkarni');
        expect(evals.dimensionAverages.overallScore, 4.6);

        final createdEval = await api.createEvaluation(
          targetType: EvaluationTargetType.teacher,
          targetId: 3001,
          evaluationMonth: '2026-12',
          dimensions: const EvaluationDimensions(
            academicsMastery: 5,
            disciplinePunctuality: 5,
            participationTeamwork: 5,
            communication: 4,
            initiativeGrowth: 5,
          ),
          strengthsNote: 'Prompt red-pen grading',
          improvementNote: 'Expand peer mentoring',
        );
        expect(createdEval.overallScore, 4.8);
        expect(capturedEvalBody!['academics_mastery'], 5);

        final hierarchy = await api.getEvaluationHierarchy();
        expect(hierarchy.reportingTree.single.name, 'Principal Nair');
        expect(
          hierarchy.reportingTree.single.subordinates.single.name,
          'Kabir Sharma',
        );
        expect(
          hierarchy.supervisorLinks.single.subordinateName,
          'Kabir Sharma',
        );
      },
    );
  });
}
