import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter_aya/app/routes.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/diagnostics/diagnostics.dart';
import 'package:flutter_aya/core/dms/file_download_adapter.dart';
import 'package:flutter_aya/core/dms/file_picker_adapter.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/exams_eval/mock_exam_eval_api.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/features/dms/dms_inline_preview.dart';
import 'package:flutter_aya/features/dms/entity_document_vault.dart';
import 'package:flutter_aya/features/evaluations/evaluations_view.dart';
import 'package:flutter_aya/features/exams/exams_sheets_and_grader.dart';
import 'package:flutter_aya/features/exams/exams_view.dart';
import 'package:flutter_aya/features/exams/exams_view_model.dart';
import 'package:flutter_test/flutter_test.dart';

Future<
  ({
    MockAuthApi authApi,
    MockOpsApi opsApi,
    MockDmsApi dmsApi,
    MockExamEvalApi examEvalApi,
    MemoryFilePickerAdapter picker,
    MemoryFileDownloadAdapter downloader,
  })
>
_buildTestHarness({String identifier = MockAuthApi.teacherIdentifier}) async {
  final authApi = MockAuthApi();
  await authApi.signIn(
    identifier: identifier,
    password: MockAuthApi.demoPassword,
  );
  final opsApi = MockOpsApi(authApi: authApi);
  final dmsApi = MockDmsApi(authApi: authApi);
  final examEvalApi = MockExamEvalApi(authApi: authApi, dmsApi: dmsApi);
  final picker = MemoryFilePickerAdapter(
    nextFile: PickedFileData(
      filename: 'handwritten_sheet_scan.png',
      bytes: MockDmsApi.samplePngBytes,
    ),
  );
  final downloader = MemoryFileDownloadAdapter();
  return (
    authApi: authApi,
    opsApi: opsApi,
    dmsApi: dmsApi,
    examEvalApi: examEvalApi,
    picker: picker,
    downloader: downloader,
  );
}

Widget _wrapApp({
  required MockAuthApi authApi,
  required MockOpsApi opsApi,
  required MockDmsApi dmsApi,
  required MockExamEvalApi examEvalApi,
  required MemoryFilePickerAdapter picker,
  required MemoryFileDownloadAdapter downloader,
  required Widget home,
}) {
  return MaterialApp(
    theme: AppTheme.light,
    home: home,
    routes: <String, WidgetBuilder>{
      AppRoutes.evaluations:
          (_) => EvaluationsView(
            authApi: authApi,
            opsApi: opsApi,
            examEvalApi: examEvalApi,
          ),
      AppRoutes.dmsDetail:
          (_) => const Scaffold(body: Center(child: Text('DMS Detail Stub'))),
    },
  );
}

void main() {
  testWidgets(
    'Desktop (1280x800): 3-tier Exam switching, EntityDocumentVault, Question Bank creation, and Multi-Section Paper %PDF-1.4 export + inline preview',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final h = await _buildTestHarness();
      await tester.pumpWidget(
        _wrapApp(
          authApi: h.authApi,
          opsApi: h.opsApi,
          dmsApi: h.dmsApi,
          examEvalApi: h.examEvalApi,
          picker: h.picker,
          downloader: h.downloader,
          home: ExamsView(
            authApi: h.authApi,
            opsApi: h.opsApi,
            examEvalApi: h.examEvalApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
          ),
        ),
      );
      await tester.pumpAndSettle();

      // 1. Verify 3-tier exam switching (Unit -> Term -> Practice) & EntityDocumentVault
      expect(find.text('Unit 1 Fractions & Decimals Test'), findsWidgets);
      expect(find.byType(EntityDocumentVault), findsOneWidget);
      expect(find.byType(AppRadialScoreGauge), findsOneWidget);

      await tester.tap(find.widgetWithText(FilterChip, 'Term'));
      await tester.pumpAndSettle();
      expect(find.text('Term 1 Half-Yearly Examination'), findsWidgets);

      await tester.tap(find.widgetWithText(FilterChip, 'Practice'));
      await tester.pumpAndSettle();
      expect(find.text('Fractions Speed Drill'), findsWidgets);

      await tester.tap(find.widgetWithText(FilterChip, 'Unit'));
      await tester.pumpAndSettle();
      expect(find.text('Unit 1 Fractions & Decimals Test'), findsWidgets);

      // 2. Switch to Question Bank tab and create a new 4-choice MCQ Question Bank item
      await tester.tap(find.text('Question Bank'));
      await tester.pumpAndSettle();
      expect(find.text('Which fraction is equivalent to 3/4?'), findsWidgets);

      await tester.tap(find.text('New Question'));
      await tester.pumpAndSettle();

      await tester.enterText(
        find.widgetWithText(TextFormField, 'Question Prompt'),
        'What is the LCM of 4 and 6?',
      );
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Choice A'),
        '8',
      );
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Choice B'),
        '12',
      );
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Choice C'),
        '18',
      );
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Choice D'),
        '24',
      );
      final optBChip = find.widgetWithText(ChoiceChip, 'Option B');
      await tester.ensureVisible(optBChip);
      await tester.tap(optBChip);
      await tester.pumpAndSettle();

      final saveQuestionBtn = find.text('Save Question');
      await tester.ensureVisible(saveQuestionBtn);
      await tester.tap(saveQuestionBtn);
      await tester.pumpAndSettle();

      expect(find.text('What is the LCM of 4 and 6?'), findsWidgets);

      // 3. Switch to Question Papers tab, build a Multi-Section Paper, and export Question & Solution %PDF-1.4 into DMS
      await tester.tap(find.text('Question Papers'));
      await tester.pumpAndSettle();

      await tester.tap(find.text('Build Paper'));
      await tester.pumpAndSettle();

      await tester.enterText(
        find.widgetWithText(TextFormField, 'Question Paper Title'),
        'Grade 5 Fractions Multi-Section Paper',
      );
      final createPaperBtn = find.text('Create Question Paper');
      await tester.ensureVisible(createPaperBtn);
      await tester.tap(createPaperBtn);
      await tester.pumpAndSettle();

      expect(find.text('Grade 5 Fractions Multi-Section Paper'), findsWidgets);

      final exportBtn = find.byKey(
        const ValueKey<String>('export_paper_pdfs_button'),
      );
      await tester.ensureVisible(exportBtn);
      await tester.tap(exportBtn);
      await tester.pumpAndSettle();

      final previewQuestionBtn = find.byKey(
        const ValueKey<String>('preview_question_pdf_btn'),
      );
      final previewSolutionBtn = find.byKey(
        const ValueKey<String>('preview_solution_pdf_btn'),
      );
      expect(previewQuestionBtn, findsOneWidget);
      expect(previewSolutionBtn, findsOneWidget);

      // Open generated Question Paper %PDF-1.4 inside showDmsInlinePreviewModal
      await tester.tap(previewQuestionBtn);
      await tester.pumpAndSettle();
      expect(find.byType(DmsInlinePreview), findsOneWidget);
      expect(find.text('Authenticated PDF Preview'), findsOneWidget);
    },
  );

  testWidgets(
    'Desktop (1280x800) & Mobile (390x844): Red-Pen Answer-Sheet Canvas Grader places stroke, stamp, and text callout and saves grade + Exam Coach CRUD',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final h = await _buildTestHarness();
      await tester.pumpWidget(
        _wrapApp(
          authApi: h.authApi,
          opsApi: h.opsApi,
          dmsApi: h.dmsApi,
          examEvalApi: h.examEvalApi,
          picker: h.picker,
          downloader: h.downloader,
          home: ExamsView(
            authApi: h.authApi,
            opsApi: h.opsApi,
            examEvalApi: h.examEvalApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
          ),
        ),
      );
      await tester.pumpAndSettle();

      // Open Red-Pen Grader tab and select Rohan Patel's ungraded submission
      await tester.tap(find.text('Red-Pen Grader'));
      await tester.pumpAndSettle();

      await tester.tap(find.text('Rohan Patel'));
      await tester.pumpAndSettle();

      expect(find.byType(AppAnnotationCanvas), findsOneWidget);
      final gesturePad = find.byKey(
        const ValueKey<String>('aya_annotation_gesture_pad'),
      );
      expect(gesturePad, findsOneWidget);

      // 1) Draw a Red-Pen stroke
      await tester.drag(gesturePad, const Offset(60, 35));
      await tester.pumpAndSettle();

      // 2) Select Check Stamp tool and tap canvas
      await tester.tap(find.byTooltip('Check stamp'));
      await tester.pumpAndSettle();
      await tester.tapAt(tester.getCenter(gesturePad));
      await tester.pumpAndSettle();

      // 3) Select Text Callout tool and place '+4 Good step' callout
      await tester.tap(find.byTooltip('Text callout'));
      await tester.pumpAndSettle();
      await tester.tapAt(tester.getTopLeft(gesturePad) + const Offset(110, 90));
      await tester.pumpAndSettle();
      expect(find.text('+4 Good step'), findsWidgets);

      // 4) Enter marks & remarks and save Red-Pen Grade
      final marksInput = find.byKey(
        const ValueKey<String>('grader_marks_input'),
      );
      await tester.ensureVisible(marksInput);
      await tester.enterText(marksInput, '44');

      final remarksInput = find.byKey(
        const ValueKey<String>('grader_remarks_input'),
      );
      await tester.enterText(
        remarksInput,
        'Great fraction steps; check final simplification.',
      );

      final saveGradeBtn = find.byKey(
        const ValueKey<String>('save_red_pen_grade_btn'),
      );
      await tester.ensureVisible(saveGradeBtn);
      await tester.tap(saveGradeBtn);
      await tester.pumpAndSettle();

      expect(find.text('44/50'), findsWidgets);
      expect(find.text('Graded 44/50'), findsOneWidget);

      // 5) Resize to Mobile (390x844) and test Exam Coach Goal Create & Update
      tester.view.physicalSize = const Size(390, 844);
      await tester.pumpAndSettle();

      final coachSegment = find.text('Exam Coach');
      await tester.ensureVisible(coachSegment);
      await tester.tap(coachSegment);
      await tester.pumpAndSettle();

      expect(find.text('Mathematics • Asha Patel'), findsOneWidget);

      // Create new Exam Coach Goal for Science
      await tester.tap(find.text('Set Goal'));
      await tester.pumpAndSettle();

      await tester.tap(find.byType(DropdownButtonFormField<int>));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Science').last);
      await tester.pumpAndSettle();

      await tester.enterText(
        find.widgetWithText(TextFormField, 'Target Score (%)'),
        '94',
      );
      await tester.tap(find.text('Save Goal'));
      await tester.pumpAndSettle();

      expect(find.text('Target 94%'), findsOneWidget);

      // Drill down on Mobile (390x844) into Goal Detail and update target to 97%
      await tester.tap(find.text('Target 94%'));
      await tester.pumpAndSettle();
      expect(find.byType(AppRadialScoreGauge), findsOneWidget);

      await tester.tap(find.text('Edit Goal'));
      await tester.pumpAndSettle();
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Target Score (%)'),
        '97',
      );
      await tester.tap(find.text('Update Goal'));
      await tester.pumpAndSettle();

      expect(find.text('90% / 97%'), findsOneWidget);
    },
  );

  testWidgets(
    'Mobile (390x844) & Desktop (1280x800): 360-Degree 5-Dimension Evaluations Hub gauge, Supervisor Reporting Tree, and new 360° evaluation composer',
    (tester) async {
      // Start on Desktop (1280x800) via shortcut from ExamsView -> AppRoutes.evaluations
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final h = await _buildTestHarness(
        identifier: MockAuthApi.principalIdentifier,
      );
      await tester.pumpWidget(
        _wrapApp(
          authApi: h.authApi,
          opsApi: h.opsApi,
          dmsApi: h.dmsApi,
          examEvalApi: h.examEvalApi,
          picker: h.picker,
          downloader: h.downloader,
          home: ExamsView(
            authApi: h.authApi,
            opsApi: h.opsApi,
            examEvalApi: h.examEvalApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
          ),
        ),
      );
      await tester.pumpAndSettle();

      // Navigate to EvaluationsView via named route shortcut
      await tester.tap(find.text('360° Evaluations'));
      await tester.pumpAndSettle();

      expect(find.text('360-Degree 5-Dimension Evaluations'), findsOneWidget);
      expect(find.byType(AppRadialScoreGauge), findsOneWidget);
      expect(find.text('Academics / Mastery'), findsOneWidget);
      expect(find.text('Discipline & Punctuality'), findsOneWidget);
      expect(find.text('Participation & Teamwork'), findsOneWidget);
      expect(find.text('Communication'), findsOneWidget);
      expect(find.text('Initiative & Growth'), findsOneWidget);

      // Switch to Supervisor & Reporting Tree tab
      await tester.tap(find.text('Supervisor & Reporting Tree'));
      await tester.pumpAndSettle();

      expect(find.text('Principal Nair'), findsWidgets);
      expect(find.text('Kabir Sharma'), findsWidgets);
      expect(find.text('Ananya Verma'), findsWidgets);
      expect(find.text('Priya Kulkarni'), findsWidgets);
      expect(find.text('Campus 360° Coverage Summary'), findsOneWidget);

      // Switch to Mobile (390x844) and submit a new 5-dimension 360° Staff evaluation
      tester.view.physicalSize = const Size(390, 844);
      await tester.pumpAndSettle();

      final newEvalBtn = find.byKey(
        const ValueKey<String>('new_360_evaluation_btn'),
      );
      await tester.tap(newEvalBtn);
      await tester.pumpAndSettle();

      final staffChip = find.descendant(
        of: find.byType(AppAdaptiveSheet),
        matching: find.widgetWithText(ChoiceChip, 'Back-Office & Campus Staff'),
      );
      await tester.tap(staffChip);
      await tester.pumpAndSettle();

      // Rate all 5 dimensions at 5/5
      for (final dimKey in const [
        'academics_mastery',
        'discipline_punctuality',
        'participation_teamwork',
        'communication',
        'initiative_growth',
      ]) {
        final chip = find.byKey(ValueKey<String>('eval_dim_${dimKey}_5'));
        await tester.ensureVisible(chip);
        await tester.tap(chip);
        await tester.pumpAndSettle();
      }

      final strengthsField = find.byKey(
        const ValueKey<String>('eval_strengths_input'),
      );
      await tester.ensureVisible(strengthsField);
      await tester.enterText(
        strengthsField,
        'Outstanding registrar accuracy and parent communication.',
      );

      final improvementField = find.byKey(
        const ValueKey<String>('eval_improvement_input'),
      );
      await tester.ensureVisible(improvementField);
      await tester.enterText(
        improvementField,
        'Mentor incoming front-office coordinator.',
      );

      final submitBtn = find.byKey(
        const ValueKey<String>('submit_360_evaluation_btn'),
      );
      await tester.ensureVisible(submitBtn);
      await tester.tap(submitBtn);
      await tester.pumpAndSettle();

      // Mobile drill-down opens the newly created 5.0/5 evaluation with 5-segment radial gauge!
      expect(find.text('5.0/5'), findsWidgets);
      expect(
        find.textContaining(
          'Outstanding registrar accuracy and parent communication.',
        ),
        findsOneWidget,
      );
      expect(find.byType(AppRadialScoreGauge), findsOneWidget);
    },
  );

  testWidgets(
    'Mobile (390x844) Student view: inspects read-only graded AppAnnotationCanvas and submits handwritten answer-sheet scan',
    (tester) async {
      tester.view.physicalSize = const Size(390, 844);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final h = await _buildTestHarness(
        identifier: MockAuthApi.studentIdentifier,
      );
      await tester.pumpWidget(
        _wrapApp(
          authApi: h.authApi,
          opsApi: h.opsApi,
          dmsApi: h.dmsApi,
          examEvalApi: h.examEvalApi,
          picker: h.picker,
          downloader: h.downloader,
          home: ExamsView(
            authApi: h.authApi,
            opsApi: h.opsApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
          ),
        ),
      );
      await tester.pumpAndSettle();

      // Switch to Red-Pen Grader tab as Student (Asha Patel)
      await tester.ensureVisible(find.text('Red-Pen Grader'));
      await tester.tap(find.text('Red-Pen Grader'));
      await tester.pumpAndSettle();

      final canvasWidget = tester.widget<AppAnnotationCanvas>(
        find.byType(AppAnnotationCanvas),
      );
      expect(canvasWidget.readOnly, isTrue);
      expect(find.text('+4 Neat LCM steps'), findsOneWidget);
      expect(
        find.text('Clear denominator steps and neat working!'),
        findsOneWidget,
      );

      // Switch to Exam #102 (unsubmitted) and attach handwritten scan
      await tester.ensureVisible(find.text('Unit 2 Plant Biology Assessment'));
      await tester.tap(find.text('Unit 2 Plant Biology Assessment'));
      await tester.pumpAndSettle();
      expect(find.text('No answer sheet submitted yet'), findsOneWidget);

      await tester.tap(find.text('Submit Answer Sheet').first);
      await tester.pumpAndSettle();

      await tester.tap(find.text('Select Answer-Sheet Scan'));
      await tester.pumpAndSettle();
      expect(find.textContaining('handwritten_sheet_scan.png'), findsOneWidget);

      final submitScanBtn = find.descendant(
        of: find.byType(AppAdaptiveSheet),
        matching: find.text('Submit Answer Sheet'),
      );
      await tester.tap(submitScanBtn);
      await tester.pumpAndSettle();

      expect(find.text('Pending Red-Pen Grade'), findsOneWidget);
    },
  );

  test(
    'ExamsViewModel enforces positive-allowlist RBAC and decimal mark formatting',
    () async {
      expect(formatMark(7.5), '7.5');
      expect(formatMark(44.0), '44');
      expect(formatMark(double.nan), '0');

      final guardian = await _buildTestHarness(
        identifier: MockAuthApi.guardianIdentifier,
      );
      final guardianVm = ExamsViewModel(
        guardian.authApi,
        guardian.opsApi,
        guardian.examEvalApi,
        guardian.dmsApi,
        const NoopDiagnostics(),
      );
      expect(guardianVm.canAccessQuestionBank, isFalse);
      expect(guardianVm.canViewSolutionKey, isFalse);
      expect(guardianVm.canGradeUnitExam, isFalse);
      expect(guardianVm.canSubmitAnswerSheet, isFalse);
      expect(guardianVm.canManageGoals, isFalse);

      final principal = await _buildTestHarness(
        identifier: MockAuthApi.principalIdentifier,
      );
      final principalVm = ExamsViewModel(
        principal.authApi,
        principal.opsApi,
        principal.examEvalApi,
        principal.dmsApi,
        const NoopDiagnostics(),
      );
      expect(principalVm.canAccessQuestionBank, isTrue);
      expect(principalVm.canGradeUnitExam, isFalse);

      final teacher = await _buildTestHarness(
        identifier: MockAuthApi.teacherIdentifier,
      );
      final teacherVm = ExamsViewModel(
        teacher.authApi,
        teacher.opsApi,
        teacher.examEvalApi,
        teacher.dmsApi,
        const NoopDiagnostics(),
      );
      expect(teacherVm.canAccessQuestionBank, isTrue);
      expect(teacherVm.canViewSolutionKey, isTrue);
      expect(teacherVm.canGradeUnitExam, isTrue);
      expect(teacherVm.canManageGoals, isTrue);
    },
  );
}
