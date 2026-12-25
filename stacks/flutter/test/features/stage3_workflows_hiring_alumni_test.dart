import 'dart:typed_data';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter_aya/app/routes.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/dms/file_download_adapter.dart';
import 'package:flutter_aya/core/dms/file_picker_adapter.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/workflows_hiring/mock_workflows_hiring_api.dart';
import 'package:flutter_aya/features/alumni/alumni_view.dart';
import 'package:flutter_aya/features/dms/dms_inline_preview.dart';
import 'package:flutter_aya/features/dms/entity_document_vault.dart';
import 'package:flutter_aya/features/vacancies/vacancies_view.dart';
import 'package:flutter_aya/features/workflows/workflows_view.dart';
import 'package:flutter_test/flutter_test.dart';

Future<
  ({
    MockAuthApi authApi,
    MockDmsApi dmsApi,
    MockWorkflowsHiringApi workflowsApi,
    MemoryFilePickerAdapter picker,
    MemoryFileDownloadAdapter downloader,
  })
>
_buildHarness({String identifier = MockAuthApi.principalIdentifier}) async {
  final authApi = MockAuthApi();
  await authApi.signIn(
    identifier: identifier,
    password: MockAuthApi.demoPassword,
  );
  final dmsApi = MockDmsApi(authApi: authApi);
  final workflowsApi = MockWorkflowsHiringApi(authApi: authApi);
  final resumePdfBytes = MockDmsApi.buildMockPdfBytes(
    documentTitle: 'Candidate Resume - Kabir Sharma',
    serialCode: 'AYA-RESUME-104',
    copyBadge: 'ORIGINAL',
    schoolName: 'Aya Demo Academy',
    lines: const ['M.Sc. Mathematics, B.Ed.', '6 Years STEM Teaching'],
    verificationToken: 'verify-resume-104',
  );
  final picker = MemoryFilePickerAdapter(
    nextFile: PickedFileData(
      filename: 'kabir-sharma-resume.pdf',
      bytes: Uint8List.fromList(resumePdfBytes),
    ),
  );
  final downloader = MemoryFileDownloadAdapter();
  return (
    authApi: authApi,
    dmsApi: dmsApi,
    workflowsApi: workflowsApi,
    picker: picker,
    downloader: downloader,
  );
}

Widget _wrapScreen(Widget home) {
  return MaterialApp(
    theme: AppTheme.light,
    home: home,
    routes: <String, WidgetBuilder>{
      AppRoutes.dmsDetail:
          (_) => const Scaffold(body: Center(child: Text('DMS Detail Stub'))),
    },
  );
}

void main() {
  testWidgets(
    'S3.4 Desktop (1280x800) & Mobile (390x844): Staff Workflow Hub Assign, AppStepChecklistCard progress %, Plan creation, and Unassigned Staff filter',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final h = await _buildHarness();
      await tester.pumpWidget(
        _wrapScreen(
          WorkflowsView(
            authApi: h.authApi,
            workflowsHiringApi: h.workflowsApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
          ),
        ),
      );
      await tester.pumpAndSettle();

      // 1. Verify initial seeded Task Assignments & AppStepChecklistCard
      expect(
        find.text('December Vendor GST & UPI Fee Ledger Close'),
        findsWidgets,
      );
      expect(find.byType(AppStepChecklistCard), findsOneWidget);
      expect(find.text('1 / 2 steps (50%)'), findsWidgets);

      // Toggle step #5 in AppStepChecklistCard -> updates progress to 2 / 2 steps (100%)
      await tester.tap(
        find.byKey(const ValueKey<String>('aya_workflow_checkbox_5')),
      );
      await tester.pumpAndSettle();
      expect(find.text('2 / 2 steps (100%)'), findsWidgets);

      // 2. Check Unassigned Staff Roster (Harish Shetty `staff_type_d` starts with 0 active tasks)
      await tester.tap(
        find.byKey(const ValueKey<String>('workflow_tab_workload')),
      );
      await tester.pumpAndSettle();

      await tester.tap(
        find.byKey(const ValueKey<String>('unassigned_staff_filter_chip')),
      );
      await tester.pumpAndSettle();
      expect(find.text('Harish Shetty'), findsWidgets);
      expect(find.text('Nikhil Joshi'), findsNothing);

      // 1-tap Assign Task shortcut from unassigned staff card -> assigns Harish Shetty
      final shortcutBtn = find.byKey(
        const ValueKey<String>('assign_task_shortcut_124'),
      );
      await tester.ensureVisible(shortcutBtn);
      await tester.pumpAndSettle();
      await tester.tap(shortcutBtn);
      await tester.pumpAndSettle();

      await tester.enterText(
        find.widgetWithText(TextFormField, 'Task Title'),
        'Fleet RTO & GPS Audit Q1',
      );
      final stepsInput = find.widgetWithText(
        TextFormField,
        'Initial Checklist Steps (one per line)',
      );
      await tester.ensureVisible(stepsInput);
      await tester.pumpAndSettle();
      await tester.enterText(
        stepsInput,
        'Inspect Bus 1024 RTO scan\nVerify GPS route beacons',
      );
      final submitTaskBtn = find.byKey(
        const ValueKey<String>('submit_task_assignment_btn'),
      );
      await tester.ensureVisible(submitTaskBtn);
      await tester.pumpAndSettle();
      await tester.tap(submitTaskBtn);
      await tester.pumpAndSettle();

      expect(find.text('Fleet RTO & GPS Audit Q1'), findsWidgets);
      expect(find.text('0 / 2 steps (0%)'), findsWidgets);

      // 3. Switch to Project Plans tab and create an institutional plan
      await tester.tap(
        find.byKey(const ValueKey<String>('workflow_tab_plans')),
      );
      await tester.pumpAndSettle();
      expect(find.text('Annual STEM & Literary Showcase 2027'), findsWidgets);

      await tester.tap(
        find.byKey(const ValueKey<String>('new_project_plan_btn')),
      );
      await tester.pumpAndSettle();

      await tester.tap(
        find.widgetWithText(ActionChip, 'Annual Inspection Prep'),
      );
      await tester.pumpAndSettle();

      final submitPlanBtn = find.byKey(
        const ValueKey<String>('submit_project_plan_btn'),
      );
      await tester.ensureVisible(submitPlanBtn);
      await tester.pumpAndSettle();
      await tester.tap(submitPlanBtn);
      await tester.pumpAndSettle();
      expect(find.text('Annual Inspection Prep'), findsWidgets);
      expect(find.text('0 / 3 steps (0%)'), findsWidgets);

      // 4. Verify Mobile (390x844) compact single-pane navigation
      tester.view.physicalSize = const Size(390, 844);
      await tester.pumpAndSettle();
      expect(find.byTooltip('Back to list'), findsOneWidget);
      await tester.tap(find.byTooltip('Back to list'));
      await tester.pumpAndSettle();
      expect(find.text('Annual Inspection Prep'), findsOneWidget);
    },
  );

  testWidgets(
    'S3.5 Desktop (1280x800): Post Teacher Vacancy, Candidate 5-Tab Profile + DMS Resume application, HR inline resume preview, shortlisting, Q&A & Review',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      // Start as Principal to post a new Teacher Vacancy
      final h = await _buildHarness(
        identifier: MockAuthApi.principalIdentifier,
      );
      await tester.pumpWidget(
        _wrapScreen(
          VacanciesView(
            authApi: h.authApi,
            workflowsHiringApi: h.workflowsApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
          ),
        ),
      );
      await tester.pumpAndSettle();

      await tester.tap(find.byKey(const ValueKey<String>('post_vacancy_btn')));
      await tester.pumpAndSettle();

      await tester.enterText(
        find.widgetWithText(TextFormField, 'Vacancy Title'),
        'Grade 6 Robotics & Coding Faculty',
      );
      final salaryField = find.widgetWithText(
        TextFormField,
        'Compensation / Salary Range',
      );
      await tester.ensureVisible(salaryField);
      await tester.pumpAndSettle();
      await tester.enterText(salaryField, 'INR 48,000 - 58,000 / month');
      final submitVacBtn = find.byKey(
        const ValueKey<String>('submit_vacancy_form_btn'),
      );
      await tester.ensureVisible(submitVacBtn);
      await tester.pumpAndSettle();
      await tester.tap(submitVacBtn);
      await tester.pumpAndSettle();
      expect(find.text('Grade 6 Robotics & Coding Faculty'), findsWidgets);

      // Sign in as Teacher candidate (Kabir Sharma) to update 5-Tab Profile, upload DMS resume, and apply
      await h.authApi.signIn(
        identifier: MockAuthApi.teacherIdentifier,
        password: MockAuthApi.demoPassword,
      );
      await tester.pumpWidget(
        _wrapScreen(
          VacanciesView(
            key: const ValueKey<String>('candidate_vacancies_view'),
            authApi: h.authApi,
            workflowsHiringApi: h.workflowsApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
          ),
        ),
      );
      await tester.pumpAndSettle();

      // Switch to 5-Tab Candidate Portal
      await tester.tap(
        find.byKey(const ValueKey<String>('mode_candidate_portal_chip')),
      );
      await tester.pumpAndSettle();

      // Clear any lingering SnackBar before tapping bottom form buttons
      ScaffoldMessenger.of(
        tester.element(find.byType(Scaffold).first),
      ).clearSnackBars();
      await tester.pumpAndSettle();

      // Tab 1: Bio & Qualifications
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Highest Qualification'),
        'M.Sc. Mathematics & Robotics, B.Ed.',
      );
      final saveBioBtn = find.byKey(
        const ValueKey<String>('save_candidate_profile_btn'),
      );
      await tester.ensureVisible(saveBioBtn);
      await tester.pumpAndSettle();
      await tester.tap(saveBioBtn);
      await tester.pumpAndSettle();
      expect(
        (await h.workflowsApi.getCandidateProfile()).highestQualification,
        'M.Sc. Mathematics & Robotics, B.Ed.',
      );

      // Tab 2: DMS Resume Vault (<EntityDocumentVault /> + Upload & Link PDF)
      await tester.tap(
        find.byKey(const ValueKey<String>('candidate_portal_tab_resumeVault')),
      );
      await tester.pumpAndSettle();
      expect(find.byType(EntityDocumentVault), findsOneWidget);

      await tester.tap(
        find.byKey(const ValueKey<String>('upload_link_resume_btn')),
      );
      await tester.pumpAndSettle();
      expect(find.text('Linked'), findsOneWidget);

      // Tab 3: Teaching Subjects
      await tester.tap(
        find.byKey(
          const ValueKey<String>('candidate_portal_tab_teachingSubjects'),
        ),
      );
      await tester.pumpAndSettle();
      await tester.tap(
        find.byKey(const ValueKey<String>('candidate_subject_chip_5')),
      );
      await tester.pumpAndSettle();
      await tester.tap(
        find.byKey(const ValueKey<String>('save_candidate_subjects_btn')),
      );
      await tester.pumpAndSettle();

      // Switch back to Open Vacancies and apply to the new Robotics vacancy
      await tester.tap(
        find.byKey(const ValueKey<String>('mode_school_hiring_chip')),
      );
      await tester.pumpAndSettle();

      final applyVacBtn = find.byKey(
        const ValueKey<String>('apply_vacancy_btn_10'),
      );
      await tester.ensureVisible(applyVacBtn);
      await tester.pumpAndSettle();
      await tester.tap(applyVacBtn);
      await tester.pumpAndSettle();

      await tester.enterText(
        find.widgetWithText(TextFormField, 'Cover Note'),
        'Built our Grade 5 STEM maker club and ready to lead Grade 6 Robotics.',
      );
      final submitApplyBtn = find.byKey(
        const ValueKey<String>('submit_vacancy_apply_btn'),
      );
      await tester.ensureVisible(submitApplyBtn);
      await tester.pumpAndSettle();
      await tester.tap(submitApplyBtn);
      await tester.pumpAndSettle();

      // Verify Applied Posts tab shows the submitted application
      await tester.tap(
        find.byKey(const ValueKey<String>('mode_candidate_portal_chip')),
      );
      await tester.pumpAndSettle();
      await tester.tap(
        find.byKey(const ValueKey<String>('candidate_portal_tab_appliedPosts')),
      );
      await tester.pumpAndSettle();
      expect(find.text('Grade 6 Robotics & Coding Faculty'), findsWidgets);

      // Switch back to Principal / HR to inspect reply, preview DMS resume inline, shortlist, Q&A, and review
      await h.authApi.signIn(
        identifier: MockAuthApi.principalIdentifier,
        password: MockAuthApi.demoPassword,
      );
      await tester.pumpWidget(
        _wrapScreen(
          VacanciesView(
            key: const ValueKey<String>('principal_review_vacancies_view'),
            authApi: h.authApi,
            workflowsHiringApi: h.workflowsApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
          ),
        ),
      );
      await tester.pumpAndSettle();

      await tester.tap(
        find.byKey(
          const ValueKey<String>('school_vacancy_tab_applicantReplies'),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.text('Kabir Sharma'), findsWidgets);

      // Preview candidate's uploaded DMS PDF resume inline
      final previewBtn = find.byKey(
        const ValueKey<String>('preview_resume_btn_10'),
      );
      await tester.ensureVisible(previewBtn);
      await tester.pumpAndSettle();
      await tester.tap(previewBtn);
      await tester.pumpAndSettle();
      expect(find.byType(DmsInlinePreview), findsOneWidget);
      Navigator.of(tester.element(find.byType(DmsInlinePreview))).pop();
      await tester.pumpAndSettle();

      // Shortlist the applicant
      final shortlistBtn = find.byKey(
        const ValueKey<String>('shortlist_btn_10'),
      );
      await tester.ensureVisible(shortlistBtn);
      await tester.pumpAndSettle();
      await tester.tap(shortlistBtn);
      await tester.pumpAndSettle();
      expect(find.text('Shortlisted'), findsWidgets);

      // Post a Hiring Q&A message
      await tester.tap(
        find.byKey(const ValueKey<String>('school_vacancy_tab_qaMessages')),
      );
      await tester.pumpAndSettle();
      ScaffoldMessenger.of(
        tester.element(find.byType(Scaffold).first),
      ).clearSnackBars();
      await tester.pumpAndSettle();
      await tester.enterText(
        find.byKey(const ValueKey<String>('vacancy_qa_message_input')),
        'Please bring your Arduino starter kit for Monday demo.',
      );
      await tester.tap(
        find.byKey(const ValueKey<String>('send_vacancy_message_btn')),
      );
      await tester.pumpAndSettle();
      expect(
        find.text('Please bring your Arduino starter kit for Monday demo.'),
        findsOneWidget,
      );

      // Publish a 5-tier Candidate Review
      await tester.tap(
        find.byKey(const ValueKey<String>('school_vacancy_tab_hiringReviews')),
      );
      await tester.pumpAndSettle();
      await tester.tap(
        find.byKey(const ValueKey<String>('write_hiring_review_btn')),
      );
      await tester.pumpAndSettle();
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Review Headline'),
        'Outstanding Robotics Lab Demo',
      );
      final submitRevBtn = find.byKey(
        const ValueKey<String>('submit_hiring_review_btn'),
      );
      await tester.ensureVisible(submitRevBtn);
      await tester.pumpAndSettle();
      await tester.tap(submitRevBtn);
      await tester.pumpAndSettle();
      expect(find.text('Outstanding Robotics Lab Demo'), findsOneWidget);
    },
  );

  testWidgets(
    'S3.6 Desktop (1280x800) & Mobile (390x844): Create Alumni Batch, Approve Ex-Student Application as Featured Alumni, and Search Directory',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      // Registrar (StaffTypeA) has full Alumni Batch & Verification privileges
      final h = await _buildHarness(
        identifier: MockAuthApi.staffRegistrarIdentifier,
      );
      await tester.pumpWidget(
        _wrapScreen(
          AlumniView(
            authApi: h.authApi,
            workflowsHiringApi: h.workflowsApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
          ),
        ),
      );
      await tester.pumpAndSettle();

      // 1. Verify seeded Alumni Directory
      expect(find.text('Arjun Deshpande'), findsWidgets);
      expect(find.text('Featured Alumni'), findsWidgets);

      // 2. Switch to Graduation Batches & create Class of 2026
      await tester.tap(
        find.byKey(const ValueKey<String>('alumni_tab_batches')),
      );
      await tester.pumpAndSettle();
      expect(find.text('Class of 2025'), findsWidgets);

      await tester.tap(
        find.byKey(const ValueKey<String>('create_alumni_batch_btn')),
      );
      await tester.pumpAndSettle();
      await tester.tap(
        find.byKey(const ValueKey<String>('submit_alumni_batch_btn')),
      );
      await tester.pumpAndSettle();
      expect(find.text('Class of 2026'), findsWidgets);

      // 3. Switch to Join Applications & approve pending Riya Sawant as Featured Alumni
      await tester.tap(
        find.byKey(const ValueKey<String>('alumni_tab_applications')),
      );
      await tester.pumpAndSettle();
      expect(find.text('Riya Sawant'), findsWidgets);
      expect(find.byType(EntityDocumentVault), findsOneWidget);

      await tester.tap(
        find.byKey(const ValueKey<String>('approve_featured_alumni_toggle')),
      );
      await tester.pumpAndSettle();

      final approveBtn = find.byKey(
        const ValueKey<String>('approve_alumni_app_btn_1'),
      );
      await tester.ensureVisible(approveBtn);
      await tester.tap(approveBtn);
      await tester.pumpAndSettle();
      expect(find.text('Approved'), findsWidgets);

      // 4. Switch to Alumni Directory and search for newly enrolled Riya Sawant
      await tester.tap(
        find.byKey(const ValueKey<String>('alumni_tab_directory')),
      );
      await tester.pumpAndSettle();

      await tester.enterText(find.byType(SearchBar), 'St. Xaviers');
      await tester.pumpAndSettle();
      expect(find.text('Riya Sawant'), findsWidgets);
      expect(find.text('Sana Qureshi'), findsNothing);

      // 5. Verify Mobile (390x844) layout renders cleanly without overflow
      tester.view.physicalSize = const Size(390, 844);
      await tester.pumpAndSettle();
      expect(tester.takeException(), isNull);
    },
  );

  testWidgets(
    'Standalone constructor ergonomics: WorkflowsView, VacanciesView, and AlumniView work with only authApi passed',
    (tester) async {
      tester.view.physicalSize = const Size(390, 844);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final authApi = MockAuthApi();
      await authApi.signIn(
        identifier: MockAuthApi.principalIdentifier,
        password: MockAuthApi.demoPassword,
      );

      await tester.pumpWidget(_wrapScreen(WorkflowsView(authApi: authApi)));
      await tester.pumpAndSettle();
      expect(find.text('Staff Workflow Hub'), findsOneWidget);

      await tester.pumpWidget(_wrapScreen(VacanciesView(authApi: authApi)));
      await tester.pumpAndSettle();
      expect(find.text('Hiring'), findsOneWidget);

      await tester.pumpWidget(_wrapScreen(AlumniView(authApi: authApi)));
      await tester.pumpAndSettle();
      expect(find.text('Alumni Management'), findsOneWidget);
    },
  );
}
