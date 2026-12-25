import 'dart:convert';
import 'dart:typed_data';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_aya/app/app.dart';
import 'package:flutter_aya/core/api/api_exception.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/diagnostics/diagnostics.dart';
import 'package:flutter_aya/core/dms/file_download_adapter.dart';
import 'package:flutter_aya/core/dms/file_picker_adapter.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/core/ops/ops_api.dart';
import 'package:flutter_aya/core/ops/ops_models.dart';
import 'package:flutter_aya/features/learning/learning_hub_view.dart';
import 'package:flutter_aya/features/settings/settings_view_model.dart';

void main() {
  testWidgets(
    'multi-school admin sees Select a School to Continue before picking a school',
    (tester) async {
      final services = AppServices.mock();
      await tester.pumpWidget(AyaApp(services: services));
      await tester.pumpAndSettle();

      final samplePicker = find.text('Try a sample account');
      await tester.ensureVisible(samplePicker);
      await tester.pumpAndSettle();
      await tester.tap(samplePicker);
      await tester.pumpAndSettle();
      final adminChip = find.text('School Admin (Dev)');
      await tester.ensureVisible(adminChip);
      await tester.pumpAndSettle();
      await tester.tap(adminChip);
      await tester.pumpAndSettle();

      expect(find.text('Select a School to Continue'), findsOneWidget);
      expect(find.text('Select School'), findsOneWidget);
      expect(find.text('Attendance unavailable'), findsNothing);

      await tester.tap(find.text('Select School'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Aya Demo Academy'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Done').last);
      await tester.pumpAndSettle();

      expect(find.text('Aya Demo Academy'), findsWidgets);
      expect(find.text('Overview'), findsWidgets);
    },
  );

  testWidgets(
    'DMS upload, legacy toggle, download, and detail metadata/links work end-to-end',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 900);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final picker = MemoryFilePickerAdapter(
        nextFile: PickedFileData(
          filename: 'fractions_guide.pdf',
          bytes: Uint8List.fromList(utf8.encode('%PDF-1.4\n%%EOF\n')),
        ),
      );
      final downloader = MemoryFileDownloadAdapter();
      final services = AppServices.mock(
        filePicker: picker,
        fileDownloader: downloader,
      );

      await tester.pumpWidget(AyaApp(services: services));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Sign in'));
      await tester.pumpAndSettle();

      await tester.tap(find.text('Docs'));
      await tester.pumpAndSettle();
      expect(find.text('2026 Academic Calendar'), findsOneWidget);

      // Toggle legacy compatibility records
      await tester.tap(find.text('Include archived'));
      await tester.pumpAndSettle();
      await tester.ensureVisible(find.text('Legacy Transfer Certificate'));
      await tester.pumpAndSettle();
      expect(find.text('Legacy Transfer Certificate'), findsOneWidget);

      // Upload a new document via MemoryFilePickerAdapter
      await tester.ensureVisible(find.text('Upload Document'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Upload Document'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Select File'));
      await tester.pumpAndSettle();
      expect(find.textContaining('fractions_guide.pdf'), findsOneWidget);

      final uploadBtn = find.text('Upload');
      await tester.ensureVisible(uploadBtn);
      await tester.tap(uploadBtn);
      await tester.pumpAndSettle();

      await tester.ensureVisible(find.text('fractions_guide'));
      await tester.pumpAndSettle();
      expect(find.text('fractions_guide'), findsOneWidget);

      // Open detail view and download
      await tester.tap(find.text('fractions_guide'));
      await tester.pumpAndSettle();
      expect(find.text('Version History (1)'), findsOneWidget);
      await tester.tap(find.byTooltip('Download latest'));
      await tester.pumpAndSettle();
      expect(downloader.savedFilenames, contains('fractions_guide.pdf'));
    },
  );

  testWidgets(
    'Wave B parity modules render across desktop NavigationRail and mobile Workspace hub',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 900);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final services = AppServices.mock();
      await tester.pumpWidget(AyaApp(services: services));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Sign in'));
      await tester.pumpAndSettle();

      // Today / Overview tab is Tab 0 (3-zone desktop workstation, zero teacher fee leakage)
      expect(find.text('Attendance'), findsWidgets);
      expect(find.text('Live Action Queue'), findsOneWidget);
      expect(find.text('Pending Fees'), findsNothing);
      expect(find.text('Campus Modules'), findsNothing);
      expect(
        find.descendant(
          of: find.byType(AyaDesktopSidebar),
          matching: find.text('School Setup'),
        ),
        findsNothing,
      );

      // Learning tab
      await tester.tap(find.text('Classes & Tasks'));
      await tester.pumpAndSettle();
      expect(find.text('Fractions Worksheet A'), findsOneWidget);

      // Settings tab
      await tester.tap(find.text('Settings'));
      await tester.pumpAndSettle();
      expect(find.text('Notice Push Alerts'), findsOneWidget);

      // Switch to mobile viewport and verify More / Workspace hub
      tester.view.physicalSize = const Size(390, 844);
      await tester.pumpAndSettle();
      expect(find.byType(NavigationBar), findsOneWidget);
      expect(find.text('More'), findsWidgets);

      await tester.tap(find.text('More').last);
      await tester.pumpAndSettle();
      expect(find.text('Fees & Cash Flow'), findsNothing);
      expect(find.text('Exams & Coach'), findsOneWidget);
      expect(find.text('Feedback & Doubts'), findsOneWidget);
      expect(find.text('Campus Ops'), findsOneWidget);

      await tester.ensureVisible(find.text('Campus Ops'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Campus Ops'));
      await tester.pumpAndSettle();
      expect(find.text('Winter Break'), findsOneWidget);
      await tester.tap(find.text('Requests'));
      await tester.pumpAndSettle();
      expect(find.text('Geometry Kit Replenishment'), findsOneWidget);
      await tester.pageBack();
      await tester.pumpAndSettle();

      await tester.ensureVisible(find.text('Exams & Coach'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Exams & Coach'));
      await tester.pumpAndSettle();
      expect(find.text('Exams & Coach'), findsWidgets);
    },
  );

  testWidgets(
    'LearningHub resolves active school division and subject IDs instead of hardcoding 1',
    (tester) async {
      final authApi = MockAuthApi();
      await authApi.signIn(
        identifier: 'admin.dev@aya.example.test',
        password: 'AyaDemo!2026',
      );
      await authApi.switchContext(schoolId: 2, role: AyaRole.schoolAdmin);

      final opsApi = _RecordingOpsApi(MockOpsApi(authApi: authApi));
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: LearningHubView(authApi: authApi, opsApi: opsApi),
        ),
      );
      await tester.pumpAndSettle();

      await tester.tap(find.text('New Assignment'));
      await tester.pumpAndSettle();
      expect(find.text('Grade 6 • 6-A'), findsOneWidget);
      expect(find.text('Science'), findsOneWidget);

      await tester.enterText(
        find.widgetWithText(TextFormField, 'Title'),
        'Ecosystem Lab',
      );
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Description'),
        'Observe Pond Water',
      );
      await tester.tap(find.text('Publish Assignment'));
      await tester.pumpAndSettle();

      expect(opsApi.lastAssignmentSchoolDivId, 2);
      expect(opsApi.lastAssignmentSubjectId, 2);

      await tester.tap(find.text('Sessions'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('New Session'));
      await tester.pumpAndSettle();
      expect(find.text('Grade 6 • 6-A'), findsOneWidget);

      await tester.enterText(
        find.widgetWithText(TextFormField, 'Title'),
        'Riverbank Ecology',
      );
      await tester.tap(find.text('Create Session'));
      await tester.pumpAndSettle();

      expect(opsApi.lastSessionSchoolDivId, 2);
      expect(opsApi.lastSessionSubjectId, 2);
    },
  );

  test(
    'SettingsViewModel keeps preferences loaded when subscription returns 404',
    () async {
      final authApi = MockAuthApi();
      await authApi.signIn(
        identifier: 'admin.dev@aya.example.test',
        password: 'AyaDemo!2026',
      );
      await authApi.switchContext(schoolId: 2, role: AyaRole.schoolAdmin);

      final opsApi = _MissingSubscriptionOpsApi(MockOpsApi(authApi: authApi));
      final vm = SettingsViewModel(authApi, opsApi, const NoopDiagnostics());
      await vm.load();

      expect(vm.errorMessage, isNull);
      expect(vm.hasLoaded, isTrue);
      expect(vm.settings, isNotEmpty);
      expect(vm.subscription, isNull);
    },
  );

  testWidgets(
    'ContextSwitcher opens as ModalBottomSheet below 720px and Dialog at >=720px',
    (tester) async {
      final services = AppServices.mock();

      // Compact viewport (< 720px)
      tester.view.physicalSize = const Size(390, 844);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      await tester.pumpWidget(AyaApp(services: services));
      await tester.pumpAndSettle();

      final samplePicker = find.text('Try a sample account');
      await tester.ensureVisible(samplePicker);
      await tester.pumpAndSettle();
      await tester.tap(samplePicker);
      await tester.pumpAndSettle();
      final guardianChip = find.text('Guardian (Meera)');
      await tester.ensureVisible(guardianChip);
      await tester.pumpAndSettle();
      await tester.tap(guardianChip);
      await tester.pumpAndSettle();

      await tester.tap(find.text('Asha Patel').first);
      await tester.pumpAndSettle();
      expect(find.byType(BottomSheet), findsOneWidget);
      expect(find.byType(AppAdaptiveSheet), findsOneWidget);

      await tester.tap(find.text('Rohan Patel'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Done').last);
      await tester.pumpAndSettle();
      expect(find.text('Rohan Patel'), findsWidgets);

      // Wide viewport (>= 720px)
      tester.view.physicalSize = const Size(1280, 900);
      await tester.pumpAndSettle();

      await tester.tap(find.text('Rohan Patel ▾'));
      await tester.pumpAndSettle();
      expect(find.byType(Dialog), findsOneWidget);
      expect(find.byType(BottomSheet), findsNothing);
      expect(find.byType(AppAdaptiveSheet), findsOneWidget);

      await tester.tap(find.text('Asha Patel'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Done').last);
      await tester.pumpAndSettle();
      expect(find.text('Asha Patel ▾'), findsOneWidget);
    },
  );
}

final class _RecordingOpsApi extends Fake implements OpsApi {
  _RecordingOpsApi(this._inner);

  final MockOpsApi _inner;
  int? lastAssignmentSchoolDivId;
  int? lastAssignmentSubjectId;
  int? lastSessionSchoolDivId;
  int? lastSessionSubjectId;

  @override
  Future<SchoolStructure> getSchoolStructure(int schoolId) =>
      _inner.getSchoolStructure(schoolId);

  @override
  Future<List<AssignmentItem>> listAssignments() => _inner.listAssignments();

  @override
  Future<List<LearningSessionItem>> listSessions() => _inner.listSessions();

  @override
  Future<AssignmentItem> createAssignment({
    required int schoolDivId,
    required int subjectId,
    required String title,
    required String description,
    String? expiryDate,
    int maxGrade = 100,
    int passingGrade = 40,
  }) {
    lastAssignmentSchoolDivId = schoolDivId;
    lastAssignmentSubjectId = subjectId;
    return _inner.createAssignment(
      schoolDivId: schoolDivId,
      subjectId: subjectId,
      title: title,
      description: description,
      expiryDate: expiryDate,
      maxGrade: maxGrade,
      passingGrade: passingGrade,
    );
  }

  @override
  Future<LearningSessionItem> createSession({
    required int schoolDivId,
    required int subjectId,
    int? chapterId,
    required String title,
    required String description,
    String? sessionDate,
  }) {
    lastSessionSchoolDivId = schoolDivId;
    lastSessionSubjectId = subjectId;
    return _inner.createSession(
      schoolDivId: schoolDivId,
      subjectId: subjectId,
      chapterId: chapterId,
      title: title,
      description: description,
      sessionDate: sessionDate,
    );
  }
}

final class _MissingSubscriptionOpsApi extends Fake implements OpsApi {
  _MissingSubscriptionOpsApi(this._inner);

  final MockOpsApi _inner;

  @override
  Future<List<UserSettingItem>> getSettings() => _inner.getSettings();

  @override
  Future<SubscriptionBundle> getSubscription() async {
    throw const ApiException(
      statusCode: 404,
      code: 'not_found',
      message: 'No active subscription record found.',
    );
  }
}
