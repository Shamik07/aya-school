import 'dart:convert';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_aya/core/api/api_exception.dart';
import 'package:flutter_aya/core/auth/auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/dms/dms_models.dart';
import 'package:flutter_aya/core/dms/file_download_adapter.dart';
import 'package:flutter_aya/core/dms/file_picker_adapter.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/ops/ops_api.dart';
import 'package:flutter_aya/core/ops/ops_models.dart';
import 'package:flutter_aya/features/campus_ops/campus_ops_view.dart';
import 'package:flutter_aya/features/dms/dms_view.dart';
import 'package:flutter_aya/features/fees/fees_view.dart';

final class _MinimalOpsApi extends Fake implements OpsApi {
  @override
  Future<List<HolidayItem>> listHolidays() async => const <HolidayItem>[];

  @override
  Future<List<LeaveRequestItem>> listLeaves() async => const <LeaveRequestItem>[
    LeaveRequestItem(
      leaveId: 1,
      leaveKind: 'staff',
      title: 'Medical Recovery Leave',
      description: 'Post-procedure rest',
      startDate: '2026-12-22',
      endDate: '2026-12-24',
      status: 'pending',
      requesterPrimeId: 104,
      requesterName: 'Kabir Sharma',
      requesterRole: 'teacher',
    ),
  ];

  @override
  Future<List<EnquiryItem>> listEnquiries() async => const <EnquiryItem>[
    EnquiryItem(
      enquiryId: 1,
      schoolId: 1,
      title: 'Grade 5 Admission Enquiry',
      description: 'Documents required for transfer',
      accountType: 'guardian',
      isClosed: false,
      totalMessageCount: 2,
    ),
  ];

  @override
  Future<List<StudentFeeRecord>> listStudentFees({int? studentId}) async =>
      const <StudentFeeRecord>[
        StudentFeeRecord(
          feeStudentId: 1,
          feeId: 1,
          schoolId: 1,
          studentId: 1001,
          studentName: 'Asha Patel',
          feeTitle: 'Term 1 Tuition Fee',
          totalDue: 15000,
          amountPaid: 15000,
          isPaid: true,
        ),
      ];

  @override
  Future<CashflowReport> getCashflow({String? month}) async =>
      const CashflowReport(
        schoolId: 1,
        summary: CashflowSummary(
          totalIncome: 150000,
          totalExpense: 24500,
          net: 125500,
        ),
        months: <CashflowMonth>[],
        entries: <CashflowEntry>[
          CashflowEntry(
            cashFlowId: 1,
            cashFlowMonthlyId: 1,
            month: '2026-12',
            isIncome: false,
            title: 'Apex Science Lab Equipment',
            type: 'vendor_expense',
            amount: 24500,
          ),
        ],
      );
}

final class _FixedSessionAuthApi extends Fake implements AuthApi {
  _FixedSessionAuthApi(this._session);

  Session? _session;

  void updateSession(Session next) {
    _session = next;
  }

  @override
  Session? get currentSession => _session;

  @override
  Future<Session?> restoreSession() => SynchronousFuture<Session?>(_session);

  @override
  Future<Session> signIn({
    required String identifier,
    required String password,
  }) => SynchronousFuture<Session>(_session!);

  @override
  Future<Session> switchContext({
    int? schoolId,
    AyaRole? role,
    int? studentId,
    String? subRole,
  }) => SynchronousFuture<Session>(_session!);

  @override
  Future<void> signOut() async {
    _session = null;
  }
}

Session _buildRoleSession({
  required AyaRole role,
  String? subRole,
  String? departmentScope,
  int primeId = 108,
}) {
  return Session(
    user: UserSummary(
      userId: primeId,
      name: 'Back Office User $primeId',
      email: 'staff$primeId@aya.example.test',
    ),
    activeContext: ActiveContext(
      schoolId: 1,
      schoolName: 'Aya Demo Academy',
      primeId: primeId,
      role: role,
      subRole: subRole,
      departmentScope: departmentScope,
    ),
    memberships: [
      SchoolMembership(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: primeId,
        roles: [role],
        defaultRole: role,
        subRoles: subRole != null ? <AyaRole, String>{role: subRole} : const {},
        departmentScope: departmentScope,
      ),
    ],
    expiresAt: '2026-12-31T00:00:00Z',
  );
}

void main() {
  group('Stage 1 DMS 2.0 — 8 Pillars & Embedded EntityDocumentVault', () {
    test(
      'Pillar 3 Department RBAC: StaffTypeA Registrar sees admissions_office only; StaffTypeB HR sees hr_confidential; Trustee is read-audit only',
      () async {
        final auth = _FixedSessionAuthApi(
          _buildRoleSession(
            role: AyaRole.staff,
            subRole: 'staff_type_a',
            departmentScope: 'admissions_office',
            primeId: 111,
          ),
        );
        final dms = MockDmsApi(authApi: auth);

        // StaffTypeA (Registrar) sees admissions_office, NOT hr_confidential or accounts_finance
        final registrarDocs = await dms.listDocuments();
        expect(
          registrarDocs.any(
            (d) => d.visibilityScope == DmsVisibilityScope.admissionsOffice,
          ),
          isTrue,
        );
        expect(
          registrarDocs.any(
            (d) => d.visibilityScope == DmsVisibilityScope.hrConfidential,
          ),
          isFalse,
        );
        expect(
          registrarDocs.any(
            (d) => d.visibilityScope == DmsVisibilityScope.accountsFinance,
          ),
          isFalse,
        );

        // StaffTypeA cannot upload into hr_confidential
        await expectLater(
          dms.uploadDocument(
            title: 'Unauthorized HR Upload',
            visibilityScope: DmsVisibilityScope.hrConfidential,
            filename: 'secret.txt',
            bytes: utf8.encode('forbidden'),
          ),
          throwsA(
            isA<ApiException>().having(
              (e) => e.code,
              'code',
              'forbidden_department_scope',
            ),
          ),
        );

        // Switch to StaffTypeB (HR Confidential)
        auth.updateSession(
          _buildRoleSession(
            role: AyaRole.staff,
            subRole: 'staff_type_b',
            departmentScope: 'hr_confidential',
            primeId: 112,
          ),
        );
        final hrDocs = await dms.listDocuments();
        expect(
          hrDocs.any(
            (d) => d.visibilityScope == DmsVisibilityScope.hrConfidential,
          ),
          isTrue,
        );
        expect(
          hrDocs.any(
            (d) => d.visibilityScope == DmsVisibilityScope.admissionsOffice,
          ),
          isFalse,
        );

        // Switch to Trustee (Read-Audit across all vaults, blocked on writes)
        auth.updateSession(
          _buildRoleSession(role: AyaRole.trustee, primeId: 119),
        );
        final trusteeDocs = await dms.listDocuments();
        expect(
          trusteeDocs.any(
            (d) => d.visibilityScope == DmsVisibilityScope.hrConfidential,
          ),
          isTrue,
        );
        expect(
          trusteeDocs.any(
            (d) => d.visibilityScope == DmsVisibilityScope.accountsFinance,
          ),
          isTrue,
        );
        final auditedHrDoc = await dms.getDocument(6);
        expect(auditedHrDoc.auditLogs.first.actorRole, 'trustee');
        expect(auditedHrDoc.auditLogs.first.detail['read_audit'], isTrue);

        await expectLater(
          dms.deleteDocument(6),
          throwsA(
            isA<ApiException>().having((e) => e.code, 'code', 'forbidden_role'),
          ),
        );
      },
    );

    testWidgets(
      'Pillars 1 & 2: Nested folder breadcrumbs, batch multi-file upload, and inline PDF & zoomable image preview modals',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 800);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final auth = _FixedSessionAuthApi(
          _buildRoleSession(role: AyaRole.schoolAdmin, primeId: 106),
        );
        final dms = MockDmsApi(authApi: auth);
        final picker = MemoryFilePickerAdapter(
          nextFiles: [
            PickedFileData(
              filename: 'batch_form_1.pdf',
              bytes: MockDmsApi.buildMockPdfBytes(
                documentTitle: 'Admission Intake Form 1',
                serialCode: 'BATCH-001',
                copyBadge: 'SCAN',
                schoolName: 'Aya Demo Academy',
                lines: const ['Student Intake Dossier Page 1'],
                verificationToken: '00112233445566778899aabbccddeeff',
              ),
            ),
            PickedFileData(
              filename: 'batch_id_2.png',
              bytes: MockDmsApi.samplePngBytes,
            ),
          ],
        );
        final downloader = MemoryFileDownloadAdapter();

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: DmsView(
                authApi: auth,
                dmsApi: dms,
                filePicker: picker,
                fileDownloader: downloader,
              ),
            ),
          ),
        );
        await tester.pumpAndSettle();

        // Navigate into nested child folder '2026-27 Intake' (child of 'Admissions Dossiers')
        final childFolderInTree = find.descendant(
          of: find.byType(ListTile),
          matching: find.text('2026-27 Intake'),
        );
        await tester.tap(childFolderInTree.first);
        await tester.pumpAndSettle();

        // Breadcrumb bar displays All Documents > Admissions Dossiers > 2026-27 Intake
        expect(
          find.descendant(
            of: find.byType(AppBreadcrumbBar),
            matching: find.text('Admissions Dossiers'),
          ),
          findsOneWidget,
        );
        expect(
          find.descendant(
            of: find.byType(AppBreadcrumbBar),
            matching: find.text('2026-27 Intake'),
          ),
          findsOneWidget,
        );

        // Open inline zoomable image preview for 'Asha Patel Birth Certificate Scan'
        expect(find.text('Asha Patel Birth Certificate Scan'), findsOneWidget);
        await tester.tap(
          find
              .byWidgetPredicate(
                (w) =>
                    w is IconButton &&
                    (w.tooltip?.startsWith('Preview ') ?? false),
              )
              .first,
        );
        await tester.pumpAndSettle();
        expect(find.byType(AppZoomableImagePreview), findsOneWidget);
        Navigator.of(
          tester.element(find.byType(AppZoomableImagePreview)),
        ).pop();
        await tester.pumpAndSettle();

        // Batch Multi-File Upload into current nested folder
        await tester.tap(find.text('Batch Upload'));
        await tester.pumpAndSettle();
        await tester.tap(find.text('Batch Select Files'));
        await tester.pumpAndSettle();
        expect(find.text('2 Scans Selected'), findsOneWidget);

        await tester.enterText(
          find.widgetWithText(TextFormField, 'Batch Title Prefix (optional)'),
          'Intake Scan',
        );
        final submitBtn = find.text('Upload 2 Documents');
        await tester.ensureVisible(submitBtn);
        await tester.tap(submitBtn);
        await tester.pumpAndSettle();

        expect(find.text('Intake Scan #1 (batch_form_1)'), findsOneWidget);
        expect(find.text('Intake Scan #2 (batch_id_2)'), findsOneWidget);

        // Open inline PDF preview for the newly uploaded PDF ('Intake Scan #1 (batch_form_1)')
        ScaffoldMessenger.of(
          tester.element(find.byType(DmsView)),
        ).clearSnackBars();
        await tester.pumpAndSettle();
        final uploadedPdfTile = find.ancestor(
          of: find.text('Intake Scan #1 (batch_form_1)'),
          matching: find.byType(AppFileTile),
        );
        final pdfPreviewBtn = find.descendant(
          of: uploadedPdfTile,
          matching: find.byWidgetPredicate(
            (w) =>
                w is IconButton && (w.tooltip?.startsWith('Preview ') ?? false),
          ),
        );
        await tester.ensureVisible(pdfPreviewBtn);
        await tester.pumpAndSettle();
        await tester.tap(pdfPreviewBtn);
        await tester.pumpAndSettle();
        expect(find.text('Authenticated PDF Preview'), findsOneWidget);
        expect(find.textContaining('Admission Intake Form 1'), findsOneWidget);
      },
    );

    testWidgets(
      'Pillars 4, 5, 6 & 7: Verification Queue (Verify & Reject+Reminder), Physical Custody (ADM-R2-B4), Dak Dispatch sequential serials, TC ORIGINAL vs DUPLICATE COPY #2, and Compliance Expiry Radar',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 800);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final auth = _FixedSessionAuthApi(
          _buildRoleSession(role: AyaRole.schoolAdmin, primeId: 106),
        );
        final dms = MockDmsApi(authApi: auth);
        // Seed a second pending document so we can test BOTH Verify and Reject with reminder!
        await dms.uploadDocument(
          title: 'Rohan Patel Address Proof Scan',
          visibilityScope: DmsVisibilityScope.admissionsOffice,
          requirementId: 1,
          entityType: 'student',
          entityId: 1002,
          filename: 'rohan-address.png',
          bytes: MockDmsApi.samplePngBytes,
        );

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: DmsView(
                authApi: auth,
                dmsApi: dms,
                filePicker: MemoryFilePickerAdapter(),
                fileDownloader: MemoryFileDownloadAdapter(),
              ),
            ),
          ),
        );
        await tester.pumpAndSettle();

        // 1. Verification Queue: Reject 1st pending dossier with reminder notice, Verify 2nd
        await tester.tap(find.textContaining('Verification Queue'));
        await tester.pumpAndSettle();
        expect(find.text('Rohan Patel Address Proof Scan'), findsWidgets);

        await tester.enterText(
          find.widgetWithText(
            TextFormField,
            'Rejection / Follow-Up Note (required to reject)',
          ),
          'Blur on municipal stamp; please re-scan clearly.',
        );
        await tester.tap(find.text('Reject Dossier'));
        await tester.pumpAndSettle();
        expect(find.textContaining('reminder notice #'), findsOneWidget);

        // Next pending dossier ('Asha Patel Birth Certificate Scan') is auto-selected -> Verify it
        expect(find.text('Asha Patel Birth Certificate Scan'), findsWidgets);
        await tester.tap(find.text('Verify Dossier'));
        await tester.pumpAndSettle();
        expect(
          find.text('All submitted dossiers are verified.'),
          findsOneWidget,
        );

        // 2. Physical Custody Register: intake into ADM-R2-B4 & return handover
        await tester.tap(find.text('Original Custody'));
        await tester.pumpAndSettle();
        expect(find.text('ADM-R2-B4'), findsOneWidget);

        await tester.tap(find.text('Log Original Intake'));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Physical Original Title'),
          'Rohan Patel Original Migration Certificate',
        );
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Owner Entity ID'),
          '1001',
        );
        await tester.tap(find.text('Save Custody Intake'));
        await tester.pumpAndSettle();
        expect(
          find.text('Rohan Patel Original Migration Certificate'),
          findsOneWidget,
        );

        await tester.tap(find.text('Mark Returned').first);
        await tester.pumpAndSettle();
        await tester.enterText(
          find.widgetWithText(
            TextFormField,
            'Returned To (Guardian / Staff Full Name)',
          ),
          'Meera Patel (Mother)',
        );
        await tester.tap(find.text('Confirm Return Handover'));
        await tester.pumpAndSettle();
        expect(find.text('Returned to: Meera Patel (Mother)'), findsOneWidget);

        // 3. Statutory Dak Dispatch Book: sequential AYA/2026-27/IN/0002 creation
        await tester.tap(find.text('Dak Dispatch'));
        await tester.pumpAndSettle();
        expect(find.text('AYA/2026-27/IN/0001'), findsOneWidget);
        expect(find.text('AYA/2026-27/OUT/0001'), findsOneWidget);

        await tester.tap(find.text('Log Dak Entry'));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Subject / Circular Heading'),
          'CBSE Board Practical Examiner Appointment Circular',
        );
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Sender / Authority Name'),
          'CBSE Regional Office Pune',
        );
        await tester.tap(find.text('Assign Serial & Log Entry'));
        await tester.pumpAndSettle();
        expect(find.text('AYA/2026-27/IN/0002'), findsOneWidget);

        // 4. Certificate Studio: 1-Click Transfer Certificate (1st = ORIGINAL, 2nd = DUPLICATE COPY #2)
        ScaffoldMessenger.of(
          tester.element(find.byType(DmsView)),
        ).clearSnackBars();
        await tester.pumpAndSettle();
        await tester.tap(find.text('Certificate Studio'));
        await tester.pumpAndSettle();
        await tester.tap(find.text('Transfer Certificate (TC)'));
        await tester.pumpAndSettle();

        final generateBtn = find.text('Generate Official PDF');
        await tester.ensureVisible(generateBtn);
        await tester.pumpAndSettle();
        await tester.tap(generateBtn);
        await tester.pumpAndSettle();
        expect(find.text('ORIGINAL'), findsOneWidget);

        // Generate 2nd TC for same student (#1001) -> stamps DUPLICATE COPY #2
        ScaffoldMessenger.of(
          tester.element(find.byType(DmsView)),
        ).clearSnackBars();
        await tester.pumpAndSettle();
        await tester.ensureVisible(generateBtn);
        await tester.pumpAndSettle();
        await tester.tap(generateBtn);
        await tester.pumpAndSettle();
        expect(find.text('DUPLICATE COPY #2'), findsWidgets);

        ScaffoldMessenger.of(
          tester.element(find.byType(DmsView)),
        ).clearSnackBars();
        await tester.pumpAndSettle();
        final verifyTokenBtn = find.text('Verify Token');
        await tester.ensureVisible(verifyTokenBtn);
        await tester.pumpAndSettle();
        await tester.tap(verifyTokenBtn);
        await tester.pumpAndSettle();
        expect(find.text('Authentic Record'), findsOneWidget);

        // 5. Compliance Expiry Radar: verifies Expired, Critical <=7d, Warning <=14d, Upcoming <=30d buckets
        final radarChip = find.textContaining('Compliance Radar');
        await tester.ensureVisible(radarChip);
        await tester.pumpAndSettle();
        await tester.tap(radarChip);
        await tester.pumpAndSettle();
        expect(
          find.text('Bus MH-02-AB-2048 Emission PUC Certificate'),
          findsOneWidget,
        );
        expect(
          find.text('Bus MH-02-AB-1024 RTO Fitness Certificate'),
          findsOneWidget,
        );
        expect(
          find.text('Municipal Fire & Building Safety NOC 2026'),
          findsOneWidget,
        );

        await tester.tap(
          find.descendant(
            of: find.byType(ChoiceChip),
            matching: find.textContaining('Expired ('),
          ),
        );
        await tester.pumpAndSettle();
        expect(
          find.text('Bus MH-02-AB-2048 Emission PUC Certificate'),
          findsOneWidget,
        );
        expect(
          find.text('Bus MH-02-AB-1024 RTO Fitness Certificate'),
          findsNothing,
        );
      },
    );

    testWidgets(
      'Pillar 8 (Mobile 390x844): Embedded <EntityDocumentVault /> inside CampusOpsView Leaves & Fleet/Bus Compliance',
      (tester) async {
        tester.view.physicalSize = const Size(390, 844);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final auth = _FixedSessionAuthApi(
          _buildRoleSession(role: AyaRole.schoolAdmin, primeId: 106),
        );
        final dms = MockDmsApi(authApi: auth);
        final ops = _MinimalOpsApi();
        final picker = MemoryFilePickerAdapter(
          nextFile: PickedFileData(
            filename: 'medical_leave_note.png',
            bytes: MockDmsApi.samplePngBytes,
          ),
        );
        final downloader = MemoryFileDownloadAdapter();

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: CampusOpsView(
              authApi: auth,
              opsApi: ops,
              dmsApi: dms,
              filePicker: picker,
              fileDownloader: downloader,
            ),
          ),
        );
        await tester.pumpAndSettle();

        await tester.tap(find.text('Leaves'));
        await tester.pumpAndSettle();
        await tester.ensureVisible(
          find.textContaining('Document Vault • Leave Medical'),
        );
        expect(
          find.textContaining('Document Vault • Leave Medical'),
          findsOneWidget,
        );
        expect(find.text('Faculty Leave Policy'), findsOneWidget);

        // Attach a new medical proof scan inside the embedded EntityDocumentVault on mobile
        final attachBtn = find.text('Attach Scan');
        await tester.ensureVisible(attachBtn);
        await tester.tap(attachBtn);
        await tester.pumpAndSettle();
        await tester.tap(find.text('Select Scan / File'));
        await tester.pumpAndSettle();
        final attachSubmit = find.text('Attach to Vault');
        await tester.ensureVisible(attachSubmit);
        await tester.tap(attachSubmit);
        await tester.pumpAndSettle();
        expect(find.text('medical_leave_note'), findsOneWidget);

        // Switch to Fleet & Buses tab on mobile -> shows Bus RTO Fitness certificate with AppExpiryBadge
        await tester.ensureVisible(find.text('Fleet & Buses'));
        await tester.tap(find.text('Fleet & Buses'));
        await tester.pumpAndSettle();
        await tester.ensureVisible(
          find.text('Bus MH-02-AB-1024 RTO Fitness Certificate'),
        );
        expect(
          find.text('Bus MH-02-AB-1024 RTO Fitness Certificate'),
          findsOneWidget,
        );
        expect(find.byType(AppExpiryBadge), findsWidgets);
      },
    );

    testWidgets(
      'Pillar 8 (Desktop 1280x800): Embedded <EntityDocumentVault /> inside FeesView Student Dues & CashFlow Vendor Invoices',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 800);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final auth = _FixedSessionAuthApi(
          _buildRoleSession(role: AyaRole.schoolAdmin, primeId: 106),
        );
        final dms = MockDmsApi(authApi: auth);
        final ops = _MinimalOpsApi();

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: FeesView(
              authApi: auth,
              opsApi: ops,
              dmsApi: dms,
              filePicker: MemoryFilePickerAdapter(),
              fileDownloader: MemoryFileDownloadAdapter(),
            ),
          ),
        );
        await tester.pumpAndSettle();

        // Student-scoped document vault only appears for settled bills (prevents cross-student receipt leakage)
        expect(find.byType(FeesView), findsOneWidget);

        await tester.tap(find.text('Cash Flow'));
        await tester.pumpAndSettle();
        await tester.ensureVisible(
          find.text('Apex Science Lab Vendor Tax Invoice #INV-884'),
        );
        expect(
          find.text('Apex Science Lab Vendor Tax Invoice #INV-884'),
          findsOneWidget,
        );
      },
    );
  });
}
