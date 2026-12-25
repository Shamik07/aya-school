import 'dart:convert';
import 'dart:typed_data';

import 'package:aya_ui/aya_ui.dart';

import '../api/api_exception.dart';
import '../auth/auth_api.dart';
import '../auth/session.dart';
import 'dms_api.dart';
import 'dms_models.dart';
import 'file_picker_adapter.dart';

/// Stateful dev/test mock aligned with `02_demo_dms.sql`, `004_aya_dms_v2.sql`, and `DmsService.php` RBAC.
final class MockDmsApi implements DmsApi {
  MockDmsApi({required AuthApi authApi, this.latency = Duration.zero})
    : _authApi = authApi {
    _seedInitialData();
  }

  final AuthApi _authApi;
  final Duration latency;

  /// Valid 1x1 blue-gray PNG image bytes for deterministic inline scan previews.
  static final Uint8List samplePngBytes = base64Decode(
    'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==',
  );

  final List<DmsFolder> _folders = <DmsFolder>[];
  final List<DmsDocument> _documents = <DmsDocument>[];
  final Map<int, Uint8List> _versionBytes = <int, Uint8List>{};
  final List<DmsRequirement> _requirements = <DmsRequirement>[];
  final List<DmsCustodyRecord> _custodyRecords = <DmsCustodyRecord>[];
  final List<DmsDispatchEntry> _dispatches = <DmsDispatchEntry>[];
  final List<_StoredGeneratedRecord> _generatedRecords =
      <_StoredGeneratedRecord>[];
  final Map<String, _PresignedEntry> _presignedTokens =
      <String, _PresignedEntry>{};

  int _nextFolderId = 20;
  int _nextDocId = 30;
  int _nextVersionId = 30;
  int _nextLinkId = 40;
  int _nextAuditId = 40;
  int _nextRequirementId = 10;
  int _nextCustodyId = 10;
  int _nextDispatchId = 10;
  int _nextGeneratedId = 10;
  int _nextReminderNoticeId = 500;

  static String _isoDateOffset(int daysDelta) {
    final dt = DateTime.now().toUtc().add(Duration(days: daysDelta));
    final y = dt.year.toString().padLeft(4, '0');
    final m = dt.month.toString().padLeft(2, '0');
    final d = dt.day.toString().padLeft(2, '0');
    return '$y-$m-$d';
  }

  static Uint8List buildMockPdfBytes({
    required String documentTitle,
    required String serialCode,
    required String copyBadge,
    required String schoolName,
    required List<String> lines,
    required String verificationToken,
  }) {
    String esc(String s) =>
        s.replaceAll(r'\', r'\\').replaceAll('(', r'\(').replaceAll(')', r'\)');

    final streamBuffer =
        StringBuffer()
          ..writeln('BT')
          ..writeln('/F1 14 Tf')
          ..writeln('48 760 Td')
          ..writeln('(${esc(schoolName)}) Tj')
          ..writeln('0 -22 Td')
          ..writeln('(${esc(documentTitle)} [$copyBadge]) Tj')
          ..writeln('/F1 10 Tf')
          ..writeln('0 -18 Td')
          ..writeln('(Serial: ${esc(serialCode)}) Tj');
    for (final line in lines) {
      streamBuffer
        ..writeln('0 -16 Td')
        ..writeln('(${esc(line)}) Tj');
    }
    streamBuffer
      ..writeln('0 -22 Td')
      ..writeln('(QR Verify Token: ${esc(verificationToken)}) Tj')
      ..writeln('ET');

    final content = streamBuffer.toString();
    final pdf =
        '%PDF-1.4\n'
        '1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n'
        '2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n'
        '3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] '
        '/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >> endobj\n'
        '4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n'
        '5 0 obj << /Length ${content.length} >>\nstream\n'
        '$content'
        'endstream\nendobj\n'
        'xref\n0 6\n0000000000 65535 f \n'
        'trailer << /Size 6 /Root 1 0 R >>\nstartxref\n0\n%%EOF\n';
    return Uint8List.fromList(utf8.encode(pdf));
  }

  void _seedInitialData() {
    _folders.addAll(<DmsFolder>[
      const DmsFolder(
        folderId: 1,
        schoolId: 1,
        name: 'Academic Circulars',
        category: 'circular',
        visibilityScope: DmsVisibilityScope.school,
        createdByPrimeId: 105,
        createdAt: '2026-01-01T00:00:00Z',
        updatedAt: '2026-01-01T00:00:00Z',
      ),
      const DmsFolder(
        folderId: 2,
        schoolId: 1,
        schoolClassId: 1,
        schoolDivId: 1,
        name: 'Grade 5-A Resources',
        category: 'syllabus',
        visibilityScope: DmsVisibilityScope.division,
        createdByPrimeId: 104,
        createdAt: '2026-01-01T00:00:00Z',
        updatedAt: '2026-01-01T00:00:00Z',
      ),
      const DmsFolder(
        folderId: 3,
        schoolId: 1,
        name: 'Staff Policies',
        category: 'policy',
        visibilityScope: DmsVisibilityScope.staff,
        createdByPrimeId: 106,
        createdAt: '2026-01-01T00:00:00Z',
        updatedAt: '2026-01-01T00:00:00Z',
      ),
      const DmsFolder(
        folderId: 4,
        schoolId: 2,
        schoolClassId: 2,
        schoolDivId: 2,
        name: 'Riverbend Grade 6-B',
        category: 'syllabus',
        visibilityScope: DmsVisibilityScope.division,
        createdByPrimeId: 201,
        createdAt: '2026-01-01T00:00:00Z',
        updatedAt: '2026-01-01T00:00:00Z',
      ),
      const DmsFolder(
        folderId: 5,
        schoolId: 1,
        parentFolderId: 2,
        schoolClassId: 1,
        schoolDivId: 1,
        name: 'Term 1 Worksheets',
        category: 'worksheet',
        visibilityScope: DmsVisibilityScope.division,
        createdByPrimeId: 104,
        createdAt: '2026-01-02T00:00:00Z',
        updatedAt: '2026-01-02T00:00:00Z',
      ),
      const DmsFolder(
        folderId: 6,
        schoolId: 1,
        name: 'Admissions Dossiers',
        category: 'admission',
        visibilityScope: DmsVisibilityScope.admissionsOffice,
        createdByPrimeId: 106,
        createdAt: '2026-01-03T00:00:00Z',
        updatedAt: '2026-01-03T00:00:00Z',
      ),
      const DmsFolder(
        folderId: 7,
        schoolId: 1,
        parentFolderId: 6,
        name: '2026-27 Intake',
        category: 'admission',
        visibilityScope: DmsVisibilityScope.admissionsOffice,
        createdByPrimeId: 106,
        createdAt: '2026-01-03T00:00:00Z',
        updatedAt: '2026-01-03T00:00:00Z',
      ),
      const DmsFolder(
        folderId: 8,
        schoolId: 1,
        name: 'HR Personnel Files',
        category: 'hr',
        visibilityScope: DmsVisibilityScope.hrConfidential,
        createdByPrimeId: 106,
        createdAt: '2026-01-03T00:00:00Z',
        updatedAt: '2026-01-03T00:00:00Z',
      ),
      const DmsFolder(
        folderId: 9,
        schoolId: 1,
        name: 'Accounts & Vendor Vouchers',
        category: 'finance',
        visibilityScope: DmsVisibilityScope.accountsFinance,
        createdByPrimeId: 106,
        createdAt: '2026-01-03T00:00:00Z',
        updatedAt: '2026-01-03T00:00:00Z',
      ),
      const DmsFolder(
        folderId: 10,
        schoolId: 1,
        name: 'Fleet & Safety Compliance',
        category: 'compliance',
        visibilityScope: DmsVisibilityScope.operationsCompliance,
        createdByPrimeId: 106,
        createdAt: '2026-01-03T00:00:00Z',
        updatedAt: '2026-01-03T00:00:00Z',
      ),
      const DmsFolder(
        folderId: 11,
        schoolId: 1,
        name: 'Sealed Exam Papers',
        category: 'exam',
        visibilityScope: DmsVisibilityScope.examConfidential,
        createdByPrimeId: 105,
        createdAt: '2026-01-03T00:00:00Z',
        updatedAt: '2026-01-03T00:00:00Z',
      ),
    ]);

    _documents.addAll(<DmsDocument>[
      const DmsDocument(
        documentId: 1,
        schoolId: 1,
        folderId: 1,
        title: '2026 Academic Calendar',
        description: 'School-wide term schedule and holiday dates.',
        category: 'circular',
        visibilityScope: DmsVisibilityScope.school,
        versionCount: 1,
        currentVersion: DmsVersion(
          versionId: 1,
          versionNumber: 1,
          storageDriver: 'local',
          originalFilename: 'academic-calendar-2026.txt',
          mimeType: 'text/plain',
          byteSize: 56,
          sha256Checksum:
              'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855',
          uploadedByPrimeId: 105,
          createdAt: '2026-01-01T00:00:00Z',
        ),
        versions: [
          DmsVersion(
            versionId: 1,
            versionNumber: 1,
            storageDriver: 'local',
            originalFilename: 'academic-calendar-2026.txt',
            mimeType: 'text/plain',
            byteSize: 56,
            sha256Checksum:
                'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855',
            uploadedByPrimeId: 105,
            createdAt: '2026-01-01T00:00:00Z',
          ),
        ],
        entityLinks: [
          DmsEntityLink(
            linkId: 1,
            entityType: DmsEntityType.school,
            entityId: 1,
            createdByPrimeId: 105,
            createdAt: '2026-01-01T00:00:00Z',
          ),
        ],
        auditLogs: [
          DmsAuditLog(
            auditId: 1,
            versionId: 1,
            actorUserId: 105,
            actorPrimeId: 105,
            actorRole: 'principal',
            action: 'upload',
            createdAt: '2026-01-01T00:00:00Z',
          ),
        ],
        createdByPrimeId: 105,
        createdByRole: 'principal',
        createdAt: '2026-01-01T00:00:00Z',
        updatedAt: '2026-01-01T00:00:00Z',
      ),
      const DmsDocument(
        documentId: 2,
        schoolId: 1,
        folderId: 2,
        schoolClassId: 1,
        schoolDivId: 1,
        title: 'Grade 5-A Mathematics Syllabus',
        description: 'Term 1 and Term 2 mathematics learning plan.',
        category: 'syllabus',
        visibilityScope: DmsVisibilityScope.division,
        versionCount: 1,
        currentVersion: DmsVersion(
          versionId: 2,
          versionNumber: 1,
          storageDriver: 'local',
          originalFilename: 'grade5a-math-syllabus.txt',
          mimeType: 'text/plain',
          byteSize: 54,
          sha256Checksum:
              'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855',
          uploadedByPrimeId: 104,
          createdAt: '2026-01-01T00:00:00Z',
        ),
        versions: [
          DmsVersion(
            versionId: 2,
            versionNumber: 1,
            storageDriver: 'local',
            originalFilename: 'grade5a-math-syllabus.txt',
            mimeType: 'text/plain',
            byteSize: 54,
            sha256Checksum:
                'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855',
            uploadedByPrimeId: 104,
            createdAt: '2026-01-01T00:00:00Z',
          ),
        ],
        entityLinks: [
          DmsEntityLink(
            linkId: 2,
            entityType: DmsEntityType.division,
            entityId: 1,
            createdByPrimeId: 104,
            createdAt: '2026-01-01T00:00:00Z',
          ),
          DmsEntityLink(
            linkId: 21,
            entityType: DmsEntityType.assignment,
            entityId: 1,
            createdByPrimeId: 104,
            createdAt: '2026-01-01T00:00:00Z',
          ),
          DmsEntityLink(
            linkId: 22,
            entityType: DmsEntityType.exam,
            entityId: 1,
            createdByPrimeId: 104,
            createdAt: '2026-01-01T00:00:00Z',
          ),
        ],
        auditLogs: [
          DmsAuditLog(
            auditId: 2,
            versionId: 2,
            actorUserId: 104,
            actorPrimeId: 104,
            actorRole: 'teacher',
            action: 'upload',
            createdAt: '2026-01-01T00:00:00Z',
          ),
        ],
        createdByPrimeId: 104,
        createdByRole: 'teacher',
        createdAt: '2026-01-01T00:00:00Z',
        updatedAt: '2026-01-01T00:00:00Z',
      ),
      const DmsDocument(
        documentId: 3,
        schoolId: 1,
        folderId: 3,
        title: 'Faculty Leave Policy',
        description: 'Internal staff leave and substitution procedures.',
        category: 'policy',
        visibilityScope: DmsVisibilityScope.staff,
        versionCount: 1,
        currentVersion: DmsVersion(
          versionId: 3,
          versionNumber: 1,
          storageDriver: 'local',
          originalFilename: 'faculty-leave-policy.txt',
          mimeType: 'text/plain',
          byteSize: 48,
          sha256Checksum:
              'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855',
          uploadedByPrimeId: 106,
          createdAt: '2026-01-01T00:00:00Z',
        ),
        versions: [
          DmsVersion(
            versionId: 3,
            versionNumber: 1,
            storageDriver: 'local',
            originalFilename: 'faculty-leave-policy.txt',
            mimeType: 'text/plain',
            byteSize: 48,
            sha256Checksum:
                'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855',
            uploadedByPrimeId: 106,
            createdAt: '2026-01-01T00:00:00Z',
          ),
        ],
        entityLinks: [
          DmsEntityLink(
            linkId: 23,
            entityType: DmsEntityType.leave,
            entityId: 1,
            createdByPrimeId: 106,
            createdAt: '2026-01-01T00:00:00Z',
          ),
        ],
        createdByPrimeId: 106,
        createdByRole: 'school_admin',
        createdAt: '2026-01-01T00:00:00Z',
        updatedAt: '2026-01-01T00:00:00Z',
      ),
      const DmsDocument(
        documentId: 4,
        schoolId: 2,
        folderId: 4,
        schoolClassId: 2,
        schoolDivId: 2,
        title: 'Riverbend Grade 6 Lab Guide',
        description: 'Science lab safety rules for School 2.',
        category: 'syllabus',
        visibilityScope: DmsVisibilityScope.division,
        versionCount: 1,
        currentVersion: DmsVersion(
          versionId: 4,
          versionNumber: 1,
          storageDriver: 'local',
          originalFilename: 'grade6-lab-guide.txt',
          mimeType: 'text/plain',
          byteSize: 42,
          sha256Checksum:
              'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855',
          uploadedByPrimeId: 201,
          createdAt: '2026-01-01T00:00:00Z',
        ),
        versions: [
          DmsVersion(
            versionId: 4,
            versionNumber: 1,
            storageDriver: 'local',
            originalFilename: 'grade6-lab-guide.txt',
            mimeType: 'text/plain',
            byteSize: 42,
            sha256Checksum:
                'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855',
            uploadedByPrimeId: 201,
            createdAt: '2026-01-01T00:00:00Z',
          ),
        ],
        createdByPrimeId: 201,
        createdByRole: 'teacher',
        createdAt: '2026-01-01T00:00:00Z',
        updatedAt: '2026-01-01T00:00:00Z',
      ),
      // Department-scoped DMS 2.0 documents
      DmsDocument(
        documentId: 5,
        schoolId: 1,
        folderId: 7,
        requirementId: 1,
        ownerEntityType: 'student',
        ownerEntityId: 1001,
        title: 'Asha Patel Birth Certificate Scan',
        description:
            'Submitted by guardian for admission dossier verification.',
        category: 'admission',
        visibilityScope: DmsVisibilityScope.admissionsOffice,
        verificationStatus: DmsVerificationStatus.pendingReview,
        versionCount: 1,
        currentVersion: DmsVersion(
          versionId: 5,
          versionNumber: 1,
          storageDriver: 's3',
          originalFilename: 'asha-birth-certificate.png',
          mimeType: 'image/png',
          byteSize: samplePngBytes.length,
          sha256Checksum:
              '01a2b3c4d5e6f708192a3b4c5d6e7f8091a2b3c4d5e6f708192a3b4c5d6e7f80',
          uploadedByPrimeId: 103,
          createdAt: '2026-01-05T00:00:00Z',
        ),
        versions: [
          DmsVersion(
            versionId: 5,
            versionNumber: 1,
            storageDriver: 's3',
            originalFilename: 'asha-birth-certificate.png',
            mimeType: 'image/png',
            byteSize: samplePngBytes.length,
            sha256Checksum:
                '01a2b3c4d5e6f708192a3b4c5d6e7f8091a2b3c4d5e6f708192a3b4c5d6e7f80',
            uploadedByPrimeId: 103,
            createdAt: '2026-01-05T00:00:00Z',
          ),
        ],
        entityLinks: const [
          DmsEntityLink(
            linkId: 24,
            entityType: DmsEntityType.student,
            entityId: 1001,
            createdByPrimeId: 103,
            createdAt: '2026-01-05T00:00:00Z',
          ),
          DmsEntityLink(
            linkId: 25,
            entityType: DmsEntityType.enquiry,
            entityId: 1,
            createdByPrimeId: 103,
            createdAt: '2026-01-05T00:00:00Z',
          ),
        ],
        createdByPrimeId: 103,
        createdByRole: 'guardian',
        createdAt: '2026-01-05T00:00:00Z',
        updatedAt: '2026-01-05T00:00:00Z',
      ),
      DmsDocument(
        documentId: 6,
        schoolId: 1,
        folderId: 8,
        requirementId: 3,
        ownerEntityType: 'staff',
        ownerEntityId: 104,
        title: 'Kabir Sharma POCSO & Police Verification',
        description: 'Mandatory faculty background clearance dossier.',
        category: 'hr',
        visibilityScope: DmsVisibilityScope.hrConfidential,
        verificationStatus: DmsVerificationStatus.verified,
        verifiedByPrimeId: 106,
        verifiedAt: '2026-01-04T00:00:00Z',
        expiresAt: _isoDateOffset(24),
        reminderDaysBefore: 30,
        versionCount: 1,
        currentVersion: const DmsVersion(
          versionId: 6,
          versionNumber: 1,
          storageDriver: 's3',
          originalFilename: 'kabir-pocso-clearance.pdf',
          mimeType: 'application/pdf',
          byteSize: 420,
          sha256Checksum:
              '11223344556677889900aabbccddeeff11223344556677889900aabbccddeeff',
          uploadedByPrimeId: 106,
          createdAt: '2026-01-04T00:00:00Z',
        ),
        versions: const [
          DmsVersion(
            versionId: 6,
            versionNumber: 1,
            storageDriver: 's3',
            originalFilename: 'kabir-pocso-clearance.pdf',
            mimeType: 'application/pdf',
            byteSize: 420,
            sha256Checksum:
                '11223344556677889900aabbccddeeff11223344556677889900aabbccddeeff',
            uploadedByPrimeId: 106,
            createdAt: '2026-01-04T00:00:00Z',
          ),
        ],
        entityLinks: const [
          DmsEntityLink(
            linkId: 26,
            entityType: DmsEntityType.staff,
            entityId: 104,
            createdByPrimeId: 106,
            createdAt: '2026-01-04T00:00:00Z',
          ),
        ],
        createdByPrimeId: 106,
        createdByRole: 'school_admin',
        createdAt: '2026-01-04T00:00:00Z',
        updatedAt: '2026-01-04T00:00:00Z',
      ),
      const DmsDocument(
        documentId: 7,
        schoolId: 1,
        folderId: 9,
        ownerEntityType: 'cash_flow',
        ownerEntityId: 1,
        title: 'Apex Science Lab Vendor Tax Invoice #INV-884',
        description: 'Supporting GST tax invoice for CashFlow ledger audit.',
        category: 'finance',
        visibilityScope: DmsVisibilityScope.accountsFinance,
        verificationStatus: DmsVerificationStatus.verified,
        verifiedByPrimeId: 106,
        verifiedAt: '2026-01-06T00:00:00Z',
        versionCount: 1,
        currentVersion: DmsVersion(
          versionId: 7,
          versionNumber: 1,
          storageDriver: 's3',
          originalFilename: 'apex-lab-invoice-884.pdf',
          mimeType: 'application/pdf',
          byteSize: 410,
          sha256Checksum:
              '22334455667788990011aabbccddeeff22334455667788990011aabbccddeeff',
          uploadedByPrimeId: 106,
          createdAt: '2026-01-06T00:00:00Z',
        ),
        versions: [
          DmsVersion(
            versionId: 7,
            versionNumber: 1,
            storageDriver: 's3',
            originalFilename: 'apex-lab-invoice-884.pdf',
            mimeType: 'application/pdf',
            byteSize: 410,
            sha256Checksum:
                '22334455667788990011aabbccddeeff22334455667788990011aabbccddeeff',
            uploadedByPrimeId: 106,
            createdAt: '2026-01-06T00:00:00Z',
          ),
        ],
        entityLinks: [
          DmsEntityLink(
            linkId: 27,
            entityType: DmsEntityType.cashFlow,
            entityId: 1,
            createdByPrimeId: 106,
            createdAt: '2026-01-06T00:00:00Z',
          ),
          DmsEntityLink(
            linkId: 28,
            entityType: DmsEntityType.fee,
            entityId: 1,
            createdByPrimeId: 106,
            createdAt: '2026-01-06T00:00:00Z',
          ),
        ],
        createdByPrimeId: 106,
        createdByRole: 'school_admin',
        createdAt: '2026-01-06T00:00:00Z',
        updatedAt: '2026-01-06T00:00:00Z',
      ),
      DmsDocument(
        documentId: 8,
        schoolId: 1,
        folderId: 10,
        requirementId: 4,
        ownerEntityType: 'school_bus',
        ownerEntityId: 1,
        title: 'Bus MH-02-AB-1024 RTO Fitness Certificate',
        description:
            'Annual school transport RTO fitness inspection certificate.',
        category: 'compliance',
        visibilityScope: DmsVisibilityScope.operationsCompliance,
        verificationStatus: DmsVerificationStatus.verified,
        verifiedByPrimeId: 106,
        expiresAt: _isoDateOffset(4),
        reminderDaysBefore: 30,
        versionCount: 1,
        currentVersion: const DmsVersion(
          versionId: 8,
          versionNumber: 1,
          storageDriver: 's3',
          originalFilename: 'bus-1024-rto-fitness.pdf',
          mimeType: 'application/pdf',
          byteSize: 430,
          sha256Checksum:
              '33445566778899001122aabbccddeeff33445566778899001122aabbccddeeff',
          uploadedByPrimeId: 106,
          createdAt: '2026-01-06T00:00:00Z',
        ),
        versions: const [
          DmsVersion(
            versionId: 8,
            versionNumber: 1,
            storageDriver: 's3',
            originalFilename: 'bus-1024-rto-fitness.pdf',
            mimeType: 'application/pdf',
            byteSize: 430,
            sha256Checksum:
                '33445566778899001122aabbccddeeff33445566778899001122aabbccddeeff',
            uploadedByPrimeId: 106,
            createdAt: '2026-01-06T00:00:00Z',
          ),
        ],
        entityLinks: const [
          DmsEntityLink(
            linkId: 29,
            entityType: DmsEntityType.schoolBus,
            entityId: 1,
            createdByPrimeId: 106,
            createdAt: '2026-01-06T00:00:00Z',
          ),
        ],
        createdByPrimeId: 106,
        createdByRole: 'school_admin',
        createdAt: '2026-01-06T00:00:00Z',
        updatedAt: '2026-01-06T00:00:00Z',
      ),
      DmsDocument(
        documentId: 9,
        schoolId: 1,
        folderId: 10,
        ownerEntityType: 'school_bus',
        ownerEntityId: 2,
        title: 'Bus MH-02-AB-2048 Emission PUC Certificate',
        description: 'Fleet emission check certificate overdue for renewal.',
        category: 'compliance',
        visibilityScope: DmsVisibilityScope.operationsCompliance,
        verificationStatus: DmsVerificationStatus.verified,
        expiresAt: _isoDateOffset(-3),
        reminderDaysBefore: 30,
        versionCount: 1,
        currentVersion: const DmsVersion(
          versionId: 9,
          versionNumber: 1,
          storageDriver: 's3',
          originalFilename: 'bus-2048-puc-expired.pdf',
          mimeType: 'application/pdf',
          byteSize: 405,
          sha256Checksum:
              '44556677889900112233aabbccddeeff44556677889900112233aabbccddeeff',
          uploadedByPrimeId: 106,
          createdAt: '2026-01-06T00:00:00Z',
        ),
        versions: const [
          DmsVersion(
            versionId: 9,
            versionNumber: 1,
            storageDriver: 's3',
            originalFilename: 'bus-2048-puc-expired.pdf',
            mimeType: 'application/pdf',
            byteSize: 405,
            sha256Checksum:
                '44556677889900112233aabbccddeeff44556677889900112233aabbccddeeff',
            uploadedByPrimeId: 106,
            createdAt: '2026-01-06T00:00:00Z',
          ),
        ],
        entityLinks: const [
          DmsEntityLink(
            linkId: 30,
            entityType: DmsEntityType.schoolBus,
            entityId: 2,
            createdByPrimeId: 106,
            createdAt: '2026-01-06T00:00:00Z',
          ),
        ],
        createdByPrimeId: 106,
        createdByRole: 'school_admin',
        createdAt: '2026-01-06T00:00:00Z',
        updatedAt: '2026-01-06T00:00:00Z',
      ),
      DmsDocument(
        documentId: 10,
        schoolId: 1,
        folderId: 10,
        ownerEntityType: 'school',
        ownerEntityId: 1,
        title: 'Municipal Fire & Building Safety NOC 2026',
        description:
            'Annual campus fire hydrant & structural safety clearance.',
        category: 'compliance',
        visibilityScope: DmsVisibilityScope.operationsCompliance,
        verificationStatus: DmsVerificationStatus.verified,
        expiresAt: _isoDateOffset(11),
        reminderDaysBefore: 30,
        versionCount: 1,
        currentVersion: const DmsVersion(
          versionId: 10,
          versionNumber: 1,
          storageDriver: 's3',
          originalFilename: 'fire-safety-noc-2026.pdf',
          mimeType: 'application/pdf',
          byteSize: 418,
          sha256Checksum:
              '55667788990011223344aabbccddeeff55667788990011223344aabbccddeeff',
          uploadedByPrimeId: 106,
          createdAt: '2026-01-06T00:00:00Z',
        ),
        versions: const [
          DmsVersion(
            versionId: 10,
            versionNumber: 1,
            storageDriver: 's3',
            originalFilename: 'fire-safety-noc-2026.pdf',
            mimeType: 'application/pdf',
            byteSize: 418,
            sha256Checksum:
                '55667788990011223344aabbccddeeff55667788990011223344aabbccddeeff',
            uploadedByPrimeId: 106,
            createdAt: '2026-01-06T00:00:00Z',
          ),
        ],
        entityLinks: const [
          DmsEntityLink(
            linkId: 31,
            entityType: DmsEntityType.school,
            entityId: 1,
            createdByPrimeId: 106,
            createdAt: '2026-01-06T00:00:00Z',
          ),
        ],
        createdByPrimeId: 106,
        createdByRole: 'school_admin',
        createdAt: '2026-01-06T00:00:00Z',
        updatedAt: '2026-01-06T00:00:00Z',
      ),
    ]);

    _versionBytes.addAll(<int, Uint8List>{
      1: Uint8List.fromList(utf8.encode('2026 Academic Calendar demo file.\n')),
      2: Uint8List.fromList(
        utf8.encode('Grade 5-A Mathematics Syllabus demo.\n'),
      ),
      3: Uint8List.fromList(utf8.encode('Faculty Leave Policy demo file.\n')),
      4: Uint8List.fromList(utf8.encode('Riverbend Grade 6 Lab Guide.\n')),
      5: samplePngBytes,
      6: buildMockPdfBytes(
        documentTitle: 'Kabir Sharma POCSO & Police Verification',
        serialCode: 'AYA-HR-2026-0001',
        copyBadge: 'VERIFIED',
        schoolName: 'Aya Demo Academy',
        lines: const [
          'Employee: Kabir Sharma (Prime #104)',
          'Clearance: Police & POCSO Verification Valid',
        ],
        verificationToken: '00112233445566778899aabbccddeeff',
      ),
      7: buildMockPdfBytes(
        documentTitle: 'Apex Science Lab Vendor Tax Invoice #INV-884',
        serialCode: 'INV-884',
        copyBadge: 'AUDITED',
        schoolName: 'Aya Demo Academy',
        lines: const [
          'Vendor: Apex Science Lab Supplies Pvt Ltd',
          'Ledger Link: CashFlow #1 (INR 24,500)',
        ],
        verificationToken: '11223344556677889900aabbccddeeff',
      ),
      8: buildMockPdfBytes(
        documentTitle: 'Bus MH-02-AB-1024 RTO Fitness Certificate',
        serialCode: 'RTO-MH02-1024',
        copyBadge: 'ORIGINAL',
        schoolName: 'Aya Demo Academy',
        lines: const ['Vehicle: MH-02-AB-1024 (School Bus #1)'],
        verificationToken: '22334455667788990011aabbccddeeff',
      ),
      9: buildMockPdfBytes(
        documentTitle: 'Bus MH-02-AB-2048 Emission PUC Certificate',
        serialCode: 'PUC-MH02-2048',
        copyBadge: 'EXPIRED',
        schoolName: 'Aya Demo Academy',
        lines: const ['Vehicle: MH-02-AB-2048 (School Bus #2)'],
        verificationToken: '33445566778899001122aabbccddeeff',
      ),
      10: buildMockPdfBytes(
        documentTitle: 'Municipal Fire & Building Safety NOC 2026',
        serialCode: 'FIRE-NOC-2026',
        copyBadge: 'ORIGINAL',
        schoolName: 'Aya Demo Academy',
        lines: const ['Campus: Aya Demo Academy Main Block'],
        verificationToken: '44556677889900112233aabbccddeeff',
      ),
    });

    _requirements.addAll(const <DmsRequirement>[
      DmsRequirement(
        requirementId: 1,
        schoolId: 1,
        targetRole: 'student',
        departmentScope: DmsVisibilityScope.admissionsOffice,
        title: 'Municipal Birth Certificate',
        category: 'admission',
        isMandatory: true,
        requiresExpiry: false,
        requiresPhysicalOriginal: false,
        createdByPrimeId: 106,
        createdAt: '2026-01-01T00:00:00Z',
        updatedAt: '2026-01-01T00:00:00Z',
      ),
      DmsRequirement(
        requirementId: 2,
        schoolId: 1,
        targetRole: 'student',
        departmentScope: DmsVisibilityScope.admissionsOffice,
        title: 'Previous School Original Transfer Certificate',
        category: 'admission',
        isMandatory: true,
        requiresExpiry: false,
        requiresPhysicalOriginal: true,
        createdByPrimeId: 106,
        createdAt: '2026-01-01T00:00:00Z',
        updatedAt: '2026-01-01T00:00:00Z',
      ),
      DmsRequirement(
        requirementId: 3,
        schoolId: 1,
        targetRole: 'staff',
        departmentScope: DmsVisibilityScope.hrConfidential,
        title: 'POCSO & Police Background Verification',
        category: 'hr',
        isMandatory: true,
        requiresExpiry: true,
        requiresPhysicalOriginal: false,
        createdByPrimeId: 106,
        createdAt: '2026-01-01T00:00:00Z',
        updatedAt: '2026-01-01T00:00:00Z',
      ),
      DmsRequirement(
        requirementId: 4,
        schoolId: 1,
        targetRole: 'school_bus',
        departmentScope: DmsVisibilityScope.operationsCompliance,
        title: 'RTO Bus Fitness & Insurance Certificate',
        category: 'compliance',
        isMandatory: true,
        requiresExpiry: true,
        requiresPhysicalOriginal: true,
        createdByPrimeId: 106,
        createdAt: '2026-01-01T00:00:00Z',
        updatedAt: '2026-01-01T00:00:00Z',
      ),
    ]);

    _custodyRecords.addAll(const <DmsCustodyRecord>[
      DmsCustodyRecord(
        custodyId: 1,
        schoolId: 1,
        documentId: 5,
        ownerEntityType: 'student',
        ownerEntityId: 1001,
        itemTitle: 'Asha Patel Original Previous School TC',
        custodyStatus: DmsCustodyStatus.heldInVault,
        vaultRackCode: 'ADM-R2-B4',
        receivedByPrimeId: 106,
        receivedAt: '2026-01-04T09:30:00Z',
        notes: 'Verified seal at admission intake counter.',
        createdAt: '2026-01-04T09:30:00Z',
        updatedAt: '2026-01-04T09:30:00Z',
      ),
    ]);

    _dispatches.addAll(const <DmsDispatchEntry>[
      DmsDispatchEntry(
        dispatchId: 1,
        schoolId: 1,
        direction: DmsDispatchDirection.inward,
        academicYear: '2026-27',
        sequenceNumber: 1,
        serialCode: 'AYA/2026-27/IN/0001',
        category: 'board_circular',
        subject: 'State Education Dept Annual Academic Inspection Schedule',
        counterpartyName: 'Directorate of School Education',
        counterpartyRef: 'DSE/2026/CIR-44',
        documentId: 1,
        assignedToPrimeId: 105,
        dueDate: '2026-12-30',
        status: DmsDispatchStatus.actionPending,
        createdByPrimeId: 106,
        createdAt: '2026-01-05T10:00:00Z',
        updatedAt: '2026-01-05T10:00:00Z',
      ),
      DmsDispatchEntry(
        dispatchId: 2,
        schoolId: 1,
        direction: DmsDispatchDirection.outward,
        academicYear: '2026-27',
        sequenceNumber: 1,
        serialCode: 'AYA/2026-27/OUT/0001',
        category: 'education_dept',
        subject: 'UDISE+ Enrollment & RTE Compliance Return 2026-27',
        counterpartyName: 'Block Education Officer',
        counterpartyRef: 'UDISE-2026-S1',
        status: DmsDispatchStatus.dispatched,
        createdByPrimeId: 106,
        createdAt: '2026-01-06T14:00:00Z',
        updatedAt: '2026-01-06T14:00:00Z',
      ),
    ]);
  }

  Session _requireSession() {
    final s = _authApi.currentSession;
    if (s == null ||
        s.activeContext.schoolId == null ||
        s.activeContext.schoolId! <= 0) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_school_access',
        message: 'Active school context required.',
      );
    }
    return s;
  }

  void _requireDmsWriter(Session session) {
    if (session.activeContext.role == AyaRole.trustee) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Trustee accounts hold read-audit privileges only.',
      );
    }
    if (!DmsRbacPolicy.canWriteDms(session.activeContext)) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'This action requires staff, teacher, or school administrator privileges.',
      );
    }
  }

  void _requireBackOfficeOrAdmin(
    Session session, {
    bool allowTrusteeReadAudit = false,
  }) {
    if (!allowTrusteeReadAudit &&
        session.activeContext.role == AyaRole.trustee) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Trustee accounts hold read-audit privileges only.',
      );
    }
    if (!DmsRbacPolicy.isBackOfficeOrAdmin(
      session.activeContext,
      allowTrusteeReadAudit: allowTrusteeReadAudit,
    )) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'This action requires back-office staff or school administrator privileges.',
      );
    }
  }

  void _assertCanUseVisibilityScope(Session session, DmsVisibilityScope scope) {
    if (session.activeContext.role == AyaRole.trustee) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Trustee accounts hold read-audit privileges only.',
      );
    }
    if (!DmsRbacPolicy.canAccessScope(session.activeContext, scope)) {
      throw ApiException(
        statusCode: 403,
        code: 'forbidden_department_scope',
        message:
            "Your active department scope does not permit access to '${scope.wireValue}' vault records.",
      );
    }
  }

  bool _isFolderVisible(DmsFolder folder, Session session) {
    final ctx = session.activeContext;
    if (folder.schoolId != ctx.schoolId) return false;
    final role = ctx.role;
    if (role.isAdminOrPrincipal || role == AyaRole.trustee) return true;
    if (folder.visibilityScope == DmsVisibilityScope.privateScope) {
      return folder.createdByPrimeId == ctx.primeId;
    }
    return DmsRbacPolicy.canAccessScope(ctx, folder.visibilityScope);
  }

  bool _canViewDocument(DmsDocument doc, Session session) {
    final ctx = session.activeContext;
    if (doc.schoolId != ctx.schoolId) return false;
    final role = ctx.role;
    if (role.isAdminOrPrincipal || role == AyaRole.trustee) return true;
    if (doc.visibilityScope == DmsVisibilityScope.privateScope) {
      return doc.createdByPrimeId == ctx.primeId;
    }
    if (doc.visibilityScope.isDepartmentScope) {
      if (doc.visibilityScope == DmsVisibilityScope.examConfidential &&
          role == AyaRole.teacher &&
          doc.createdByPrimeId == ctx.primeId) {
        return true;
      }
      if (doc.visibilityScope == DmsVisibilityScope.hrConfidential &&
          doc.category == 'resume' &&
          doc.createdByPrimeId == ctx.primeId) {
        return true;
      }
      return DmsRbacPolicy.canAccessScope(ctx, doc.visibilityScope);
    }
    if (role == AyaRole.staff || role == AyaRole.teacher) {
      return DmsRbacPolicy.canAccessScope(ctx, doc.visibilityScope);
    }
    if (doc.visibilityScope == DmsVisibilityScope.staff) {
      return false;
    }
    final studentLinks =
        doc.entityLinks
            .where((l) => l.entityType == DmsEntityType.student)
            .map((l) => l.entityId)
            .toList();
    if (studentLinks.isNotEmpty && ctx.role.isStudentOrGuardian) {
      final allowedIds =
          ctx.role == AyaRole.guardian
              ? session.linkedChildren.map((c) => c.studentId).toSet()
              : <int>{if (ctx.studentId != null) ctx.studentId!};
      if (allowedIds.isNotEmpty) {
        return studentLinks.any(allowedIds.contains);
      }
    }
    return true;
  }

  void _assertCanModifyDocument(DmsDocument doc, Session session) {
    _requireDmsWriter(session);
    final ctx = session.activeContext;
    if (ctx.role.isAdminOrPrincipal) return;
    if (doc.visibilityScope == DmsVisibilityScope.privateScope) {
      if (doc.createdByPrimeId != ctx.primeId) {
        throw const ApiException(
          statusCode: 403,
          code: 'forbidden_role',
          message:
              'Only the owner or an administrator can modify a private document.',
        );
      }
      return;
    }
    if (ctx.role == AyaRole.staff) {
      _assertCanUseVisibilityScope(session, doc.visibilityScope);
      return;
    }
    if (ctx.role == AyaRole.teacher && doc.visibilityScope.isDepartmentScope) {
      if (doc.visibilityScope == DmsVisibilityScope.examConfidential &&
          doc.createdByPrimeId == ctx.primeId) {
        return;
      }
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_department_scope',
        message: 'Teacher cannot modify confidential department documents.',
      );
    }
  }

  List<DmsFolder> _decorateFoldersWithLineage(List<DmsFolder> visible) {
    final byId = <int, DmsFolder>{for (final f in visible) f.folderId: f};
    final childCounts = <int, int>{};
    for (final f in visible) {
      if (f.parentFolderId != null && byId.containsKey(f.parentFolderId)) {
        childCounts[f.parentFolderId!] =
            (childCounts[f.parentFolderId!] ?? 0) + 1;
      }
    }

    return <DmsFolder>[
      for (final folder in visible)
        () {
          final crumbs = <DmsFolderBreadcrumb>[];
          var cursor = folder.folderId;
          final seen = <int>{};
          while (byId.containsKey(cursor) && !seen.contains(cursor)) {
            seen.add(cursor);
            final node = byId[cursor]!;
            crumbs.insert(
              0,
              DmsFolderBreadcrumb(folderId: node.folderId, name: node.name),
            );
            if (node.parentFolderId == null) break;
            cursor = node.parentFolderId!;
          }
          return folder.copyWith(
            depth: crumbs.isEmpty ? 0 : crumbs.length - 1,
            path: '/${crumbs.map((c) => c.name).join('/')}',
            breadcrumbs: crumbs,
            childCount: childCounts[folder.folderId] ?? 0,
          );
        }(),
    ];
  }

  void _recordAuditOnDoc(
    int documentId,
    Session session,
    String action, {
    int? versionId,
    Map<String, dynamic> detail = const <String, dynamic>{},
  }) {
    final idx = _documents.indexWhere((d) => d.documentId == documentId);
    if (idx < 0) return;
    final doc = _documents[idx];
    final log = DmsAuditLog(
      auditId: _nextAuditId++,
      versionId: versionId ?? doc.currentVersion?.versionId,
      actorUserId: session.user.userId,
      actorPrimeId: session.activeContext.primeId ?? 0,
      actorRole: session.activeContext.role.wireValue,
      action: action,
      detail: <String, dynamic>{
        ...detail,
        if (session.activeContext.role == AyaRole.trustee) 'read_audit': true,
      },
      createdAt: DateTime.now().toUtc().toIso8601String(),
    );
    _documents[idx] = doc.copyWith(auditLogs: [log, ...doc.auditLogs]);
  }

  @override
  Future<List<DmsFolder>> listFolders({
    int? parentFolderId,
    String? category,
  }) async {
    await _wait();
    final session = _requireSession();
    final visible =
        _folders.where((f) => _isFolderVisible(f, session)).toList();
    final decorated = _decorateFoldersWithLineage(visible);
    return decorated.where((f) {
      if (parentFolderId != null && f.parentFolderId != parentFolderId) {
        return false;
      }
      if (category != null && category.isNotEmpty && f.category != category) {
        return false;
      }
      return true;
    }).toList();
  }

  @override
  Future<DmsFolder> createFolder({
    required String name,
    String category = 'general',
    DmsVisibilityScope visibilityScope = DmsVisibilityScope.school,
    int? parentFolderId,
    int? schoolClassId,
    int? schoolDivId,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireDmsWriter(session);
    _assertCanUseVisibilityScope(session, visibilityScope);

    if (parentFolderId != null) {
      final parent =
          _folders
              .where(
                (f) =>
                    f.folderId == parentFolderId &&
                    f.schoolId == session.activeContext.schoolId,
              )
              .firstOrNull;
      if (parent == null) {
        throw const ApiException(
          statusCode: 404,
          code: 'not_found',
          message: 'Parent folder not found.',
        );
      }
      _assertCanUseVisibilityScope(session, parent.visibilityScope);
    }

    final now = DateTime.now().toUtc().toIso8601String();
    final folder = DmsFolder(
      folderId: _nextFolderId++,
      schoolId: session.activeContext.schoolId!,
      parentFolderId: parentFolderId,
      schoolClassId: schoolClassId,
      schoolDivId: schoolDivId,
      name: name.trim(),
      category: category.trim(),
      visibilityScope: visibilityScope,
      createdByPrimeId: session.activeContext.primeId ?? 0,
      createdAt: now,
      updatedAt: now,
    );
    _folders.add(folder);
    final all = await listFolders();
    return all.firstWhere(
      (f) => f.folderId == folder.folderId,
      orElse: () => folder,
    );
  }

  @override
  Future<DmsFolder> updateFolder(
    int folderId, {
    String? name,
    String? category,
    DmsVisibilityScope? visibilityScope,
    int? parentFolderId,
    bool clearParentFolderId = false,
    bool isDeleted = false,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireDmsWriter(session);
    final idx = _folders.indexWhere(
      (f) =>
          f.folderId == folderId &&
          f.schoolId == session.activeContext.schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Folder not found.',
      );
    }
    final existing = _folders[idx];
    _assertCanUseVisibilityScope(session, existing.visibilityScope);
    if (visibilityScope != null) {
      _assertCanUseVisibilityScope(session, visibilityScope);
    }
    if (!clearParentFolderId && parentFolderId != null) {
      if (parentFolderId == folderId) {
        throw const ApiException(
          statusCode: 422,
          code: 'validation_error',
          message: 'A folder cannot be moved inside itself.',
        );
      }
      var cursor = parentFolderId;
      final byId = <int, DmsFolder>{for (final f in _folders) f.folderId: f};
      final seen = <int>{};
      while (byId.containsKey(cursor) && !seen.contains(cursor)) {
        if (cursor == folderId) {
          throw const ApiException(
            statusCode: 422,
            code: 'validation_error',
            message: 'Cannot move folder into its own descendant.',
          );
        }
        seen.add(cursor);
        final p = byId[cursor]!.parentFolderId;
        if (p == null) break;
        cursor = p;
      }
    }

    if (isDeleted) {
      _folders.removeAt(idx);
      return existing;
    }

    final updated = existing.copyWith(
      name: name?.trim(),
      category: category?.trim(),
      visibilityScope: visibilityScope,
      parentFolderId: parentFolderId,
      clearParentFolderId: clearParentFolderId,
      updatedAt: DateTime.now().toUtc().toIso8601String(),
    );
    _folders[idx] = updated;
    final all = await listFolders();
    return all.firstWhere((f) => f.folderId == folderId, orElse: () => updated);
  }

  @override
  Future<List<DmsDocument>> listDocuments({
    int? folderId,
    String? category,
    String? entityType,
    int? entityId,
    String? query,
    bool includeLegacy = false,
    DmsVerificationStatus? verificationStatus,
  }) async {
    await _wait();
    final session = _requireSession();
    final normalizedQuery = query?.trim().toLowerCase() ?? '';
    final list =
        _documents.where((doc) {
          if (!_canViewDocument(doc, session)) return false;
          if (folderId != null && doc.folderId != folderId) return false;
          if (category != null &&
              category.isNotEmpty &&
              doc.category != category) {
            return false;
          }
          if (verificationStatus != null &&
              doc.verificationStatus != verificationStatus) {
            return false;
          }
          if (entityType != null) {
            final matchesLink = doc.entityLinks.any(
              (l) =>
                  l.entityType.wireValue == entityType &&
                  (entityId == null || l.entityId == entityId),
            );
            final matchesOwner =
                doc.ownerEntityType == entityType &&
                (entityId == null || doc.ownerEntityId == entityId);
            if (!matchesLink && !matchesOwner) return false;
          }
          if (normalizedQuery.isNotEmpty) {
            final hay =
                '${doc.title} ${doc.description ?? ''} ${doc.currentVersion?.originalFilename ?? ''}'
                    .toLowerCase();
            if (!hay.contains(normalizedQuery)) return false;
          }
          return true;
        }).toList();

    if (includeLegacy &&
        folderId == null &&
        session.activeContext.schoolId == 1 &&
        (entityType == null || entityType == 'student')) {
      list.add(
        const DmsDocument(
          documentId: 9001,
          schoolId: 1,
          schoolClassId: 1,
          schoolDivId: 1,
          title: 'Legacy Transfer Certificate',
          category: 'legacy_student_document',
          visibilityScope: DmsVisibilityScope.student,
          source: 'legacy_student_document',
          readOnly: true,
          externalUrl: 'https://aya.example.test/legacy/asha-tc.pdf',
          entityLinks: [
            DmsEntityLink(
              linkId: 0,
              entityType: DmsEntityType.student,
              entityId: 1001,
            ),
          ],
          createdAt: '2026-01-01T00:00:00Z',
          updatedAt: '2026-01-01T00:00:00Z',
        ),
      );
    }

    return list;
  }

  @override
  Future<DmsDocument> uploadDocument({
    required String title,
    String? description,
    String category = 'general',
    DmsVisibilityScope visibilityScope = DmsVisibilityScope.school,
    int? folderId,
    int? schoolClassId,
    int? schoolDivId,
    String? entityType,
    int? entityId,
    int? requirementId,
    String? expiresAt,
    int? reminderDaysBefore,
    required String filename,
    required List<int> bytes,
  }) async {
    await _wait();
    final session = _requireSession();
    final ctx = session.activeContext;
    final isSelfChecklist =
        ctx.role.isStudentOrGuardian && requirementId != null;
    final isSelfResumeUpload =
        category.trim().toLowerCase() == 'resume' &&
        entityType == 'application' &&
        entityId == session.user.userId &&
        visibilityScope == DmsVisibilityScope.hrConfidential &&
        ctx.role != AyaRole.student &&
        ctx.role != AyaRole.juniorKids &&
        ctx.role != AyaRole.trustee &&
        ctx.subRole != 'junior_kids';

    if (!isSelfChecklist && !isSelfResumeUpload) {
      _requireDmsWriter(session);
      _assertCanUseVisibilityScope(session, visibilityScope);
    }

    final effectiveScope =
        isSelfChecklist ? DmsVisibilityScope.student : visibilityScope;
    final effectiveEntityType = isSelfChecklist ? 'student' : entityType;
    final effectiveEntityId =
        isSelfChecklist ? (entityId ?? ctx.studentId ?? 1001) : entityId;
    final verification =
        requirementId != null
            ? DmsVerificationStatus.pendingReview
            : DmsVerificationStatus.notRequired;

    final now = DateTime.now().toUtc().toIso8601String();
    final verId = _nextVersionId++;
    _versionBytes[verId] = Uint8List.fromList(bytes);
    final version = DmsVersion(
      versionId: verId,
      versionNumber: 1,
      storageDriver: 'local',
      originalFilename: filename,
      mimeType: _guessMime(filename),
      byteSize: bytes.length,
      sha256Checksum: 'mocksha256${verId.toString().padLeft(54, '0')}',
      uploadedByPrimeId: ctx.primeId,
      createdAt: now,
    );
    final links = <DmsEntityLink>[
      if (effectiveEntityType != null && effectiveEntityId != null)
        DmsEntityLink(
          linkId: _nextLinkId++,
          entityType: DmsEntityType.fromWire(effectiveEntityType),
          entityId: effectiveEntityId,
          createdByPrimeId: ctx.primeId ?? 0,
          createdAt: now,
        ),
    ];
    final doc = DmsDocument(
      documentId: _nextDocId++,
      schoolId: ctx.schoolId!,
      folderId: isSelfResumeUpload ? null : folderId,
      schoolClassId: schoolClassId,
      schoolDivId: schoolDivId,
      title: title.trim(),
      description:
          (description != null && description.trim().isNotEmpty)
              ? description.trim()
              : null,
      category: category.trim(),
      visibilityScope: effectiveScope,
      requirementId: requirementId,
      ownerEntityType: effectiveEntityType,
      ownerEntityId: effectiveEntityId,
      verificationStatus: verification,
      expiresAt:
          (expiresAt != null && expiresAt.trim().isNotEmpty)
              ? expiresAt.trim()
              : null,
      reminderDaysBefore: reminderDaysBefore ?? 30,
      versionCount: 1,
      currentVersion: version,
      versions: [version],
      entityLinks: links,
      auditLogs: [
        DmsAuditLog(
          auditId: _nextAuditId++,
          versionId: verId,
          actorUserId: session.user.userId,
          actorPrimeId: ctx.primeId ?? 0,
          actorRole: ctx.role.wireValue,
          action: 'upload',
          createdAt: now,
        ),
      ],
      createdByPrimeId: ctx.primeId,
      createdByRole: ctx.role.wireValue,
      createdAt: now,
      updatedAt: now,
    );
    _documents.insert(0, doc);
    return doc;
  }

  @override
  Future<List<DmsDocument>> batchUploadDocuments({
    required List<PickedFileData> files,
    String? titlePrefix,
    String? description,
    String category = 'general',
    DmsVisibilityScope visibilityScope = DmsVisibilityScope.school,
    int? folderId,
    int? schoolClassId,
    int? schoolDivId,
    String? entityType,
    int? entityId,
    int? requirementId,
    String? expiresAt,
    int? reminderDaysBefore,
  }) async {
    final session = _requireSession();
    _requireDmsWriter(session);
    if (files.isEmpty || files.length > 25) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Batch upload requires 1..25 files.',
      );
    }

    final prefix =
        (titlePrefix != null && titlePrefix.trim().isNotEmpty)
            ? titlePrefix.trim()
            : null;
    final created = <DmsDocument>[];
    for (var i = 0; i < files.length; i++) {
      final f = files[i];
      final base = f.filename.replaceFirst(RegExp(r'\.[^.]+$'), '');
      final resolvedTitle =
          prefix == null
              ? base
              : (files.length == 1 ? prefix : '$prefix #${i + 1} ($base)');
      final doc = await uploadDocument(
        title: resolvedTitle,
        description: description,
        category: category,
        visibilityScope: visibilityScope,
        folderId: folderId,
        schoolClassId: schoolClassId,
        schoolDivId: schoolDivId,
        entityType: entityType,
        entityId: entityId,
        requirementId: requirementId,
        expiresAt: expiresAt,
        reminderDaysBefore: reminderDaysBefore,
        filename: f.filename,
        bytes: f.bytes,
      );
      created.add(doc);
    }
    return created;
  }

  @override
  Future<DmsBatchMoveResult> batchMoveDocuments({
    required List<int> documentIds,
    int? targetFolderId,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireDmsWriter(session);
    if (documentIds.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Select at least one document to move.',
      );
    }
    if (targetFolderId != null) {
      final target =
          _folders
              .where(
                (f) =>
                    f.folderId == targetFolderId &&
                    f.schoolId == session.activeContext.schoolId,
              )
              .firstOrNull;
      if (target == null) {
        throw const ApiException(
          statusCode: 404,
          code: 'not_found',
          message: 'Target folder not found.',
        );
      }
      _assertCanUseVisibilityScope(session, target.visibilityScope);
    }

    final uniqueIds = documentIds.toSet().toList();
    final now = DateTime.now().toUtc().toIso8601String();
    for (final docId in uniqueIds) {
      final idx = _documents.indexWhere(
        (d) =>
            d.documentId == docId &&
            d.schoolId == session.activeContext.schoolId,
      );
      if (idx < 0) {
        throw const ApiException(
          statusCode: 404,
          code: 'not_found',
          message: 'Document not found.',
        );
      }
      final existing = _documents[idx];
      _assertCanModifyDocument(existing, session);
      _documents[idx] = existing.copyWith(
        folderId: targetFolderId,
        clearFolderId: targetFolderId == null,
        updatedAt: now,
      );
      _recordAuditOnDoc(
        docId,
        session,
        'move_folder',
        detail: <String, dynamic>{'target_folder_id': targetFolderId},
      );
    }
    return DmsBatchMoveResult(
      movedCount: uniqueIds.length,
      targetFolderId: targetFolderId,
      documentIds: uniqueIds,
    );
  }

  @override
  Future<DmsDocument> getDocument(int documentId) async {
    await _wait();
    final session = _requireSession();
    final idx = _documents.indexWhere((d) => d.documentId == documentId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Document not found.',
      );
    }
    final doc = _documents[idx];
    if (!_canViewDocument(doc, session)) {
      throw ApiException(
        statusCode: 403,
        code:
            doc.visibilityScope.isDepartmentScope
                ? 'forbidden_department_scope'
                : 'forbidden_role',
        message: 'You do not have access to this document.',
      );
    }
    _recordAuditOnDoc(documentId, session, 'view');
    return _documents[idx];
  }

  @override
  Future<DmsDocument> updateDocument(
    int documentId, {
    String? title,
    String? description,
    String? category,
    DmsVisibilityScope? visibilityScope,
    int? folderId,
    bool clearFolderId = false,
    String? expiresAt,
    bool clearExpiresAt = false,
    int? reminderDaysBefore,
  }) async {
    await _wait();
    final session = _requireSession();
    final idx = _documents.indexWhere(
      (d) =>
          d.documentId == documentId &&
          d.schoolId == session.activeContext.schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Document not found.',
      );
    }
    final existing = _documents[idx];
    _assertCanModifyDocument(existing, session);
    if (visibilityScope != null) {
      _assertCanUseVisibilityScope(session, visibilityScope);
    }

    final now = DateTime.now().toUtc().toIso8601String();
    final updated = existing.copyWith(
      title: title,
      description: description,
      category: category,
      visibilityScope: visibilityScope,
      folderId: folderId,
      clearFolderId: clearFolderId,
      expiresAt: expiresAt,
      clearExpiresAt: clearExpiresAt,
      reminderDaysBefore: reminderDaysBefore,
      updatedAt: now,
      auditLogs: [
        DmsAuditLog(
          auditId: _nextAuditId++,
          versionId: existing.currentVersion?.versionId,
          actorUserId: session.user.userId,
          actorPrimeId: session.activeContext.primeId ?? 0,
          actorRole: session.activeContext.role.wireValue,
          action: 'update_meta',
          createdAt: now,
        ),
        ...existing.auditLogs,
      ],
    );
    _documents[idx] = updated;
    return updated;
  }

  @override
  Future<void> deleteDocument(int documentId) async {
    await _wait();
    final session = _requireSession();
    final idx = _documents.indexWhere(
      (d) =>
          d.documentId == documentId &&
          d.schoolId == session.activeContext.schoolId,
    );
    if (idx < 0) return;
    _assertCanModifyDocument(_documents[idx], session);
    _documents.removeAt(idx);
  }

  @override
  Future<DmsDocument> uploadVersion(
    int documentId, {
    required String filename,
    required List<int> bytes,
  }) async {
    await _wait();
    final session = _requireSession();
    final idx = _documents.indexWhere(
      (d) =>
          d.documentId == documentId &&
          d.schoolId == session.activeContext.schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Document not found.',
      );
    }
    final existing = _documents[idx];
    _assertCanModifyDocument(existing, session);
    final now = DateTime.now().toUtc().toIso8601String();
    final verId = _nextVersionId++;
    _versionBytes[verId] = Uint8List.fromList(bytes);
    final ver = DmsVersion(
      versionId: verId,
      versionNumber: existing.versionCount + 1,
      storageDriver: 'local',
      originalFilename: filename,
      mimeType: _guessMime(filename),
      byteSize: bytes.length,
      sha256Checksum: 'mocksha256${verId.toString().padLeft(54, '0')}',
      uploadedByPrimeId: session.activeContext.primeId,
      createdAt: now,
    );
    final updated = existing.copyWith(
      versionCount: ver.versionNumber,
      currentVersion: ver,
      versions: [ver, ...existing.versions],
      updatedAt: now,
      auditLogs: [
        DmsAuditLog(
          auditId: _nextAuditId++,
          versionId: verId,
          actorUserId: session.user.userId,
          actorPrimeId: session.activeContext.primeId ?? 0,
          actorRole: session.activeContext.role.wireValue,
          action: 'new_version',
          createdAt: now,
        ),
        ...existing.auditLogs,
      ],
    );
    _documents[idx] = updated;
    return updated;
  }

  @override
  Future<DmsDownloadResult> downloadDocument(
    int documentId, {
    int? versionId,
  }) async {
    await _wait();
    final session = _requireSession();
    final doc = await getDocument(documentId);
    final target =
        versionId == null
            ? doc.currentVersion
            : doc.versions.where((v) => v.versionId == versionId).firstOrNull;
    if (target == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Version not found.',
      );
    }
    _recordAuditOnDoc(
      documentId,
      session,
      'download',
      versionId: target.versionId,
    );
    final bytes =
        _versionBytes[target.versionId] ??
        Uint8List.fromList(utf8.encode(doc.title));
    return DmsDownloadResult(
      bytes: bytes,
      filename: target.originalFilename,
      mimeType: target.mimeType,
      sha256: target.sha256Checksum,
    );
  }

  @override
  Future<DmsDownloadResult> previewDocument(
    int documentId, {
    int? versionId,
    String? presignToken,
  }) async {
    await _wait();
    if (presignToken != null && presignToken.trim().isNotEmpty) {
      final entry = _presignedTokens[presignToken.trim()];
      if (entry == null || entry.documentId != documentId) {
        throw const ApiException(
          statusCode: 401,
          code: 'invalid_presign_token',
          message: 'Invalid or expired presign token.',
        );
      }
      final doc = _documents.firstWhere((d) => d.documentId == documentId);
      final target =
          doc.versions
              .where((v) => v.versionId == entry.versionId)
              .firstOrNull ??
          doc.currentVersion!;
      final bytes =
          _versionBytes[target.versionId] ??
          Uint8List.fromList(utf8.encode(doc.title));
      return DmsDownloadResult(
        bytes: bytes,
        filename: target.originalFilename,
        mimeType: target.mimeType,
        sha256: target.sha256Checksum,
      );
    }

    final doc = await getDocument(documentId);
    final target =
        versionId == null
            ? doc.currentVersion
            : doc.versions.where((v) => v.versionId == versionId).firstOrNull;
    if (target == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Version not found.',
      );
    }
    final bytes =
        _versionBytes[target.versionId] ??
        Uint8List.fromList(utf8.encode(doc.title));
    return DmsDownloadResult(
      bytes: bytes,
      filename: target.originalFilename,
      mimeType: target.mimeType,
      sha256: target.sha256Checksum,
    );
  }

  @override
  Future<DmsPresignResult> presignDocument(
    int documentId, {
    int? versionId,
  }) async {
    await _wait();
    final session = _requireSession();
    final doc = await getDocument(documentId);
    final target =
        versionId == null
            ? doc.currentVersion
            : doc.versions.where((v) => v.versionId == versionId).firstOrNull;
    if (target == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Version not found.',
      );
    }
    final exp = DateTime.now().toUtc().add(const Duration(minutes: 5));
    final token = base64Url.encode(
      utf8.encode(
        '${doc.schoolId}:$documentId:${target.versionId}:${exp.millisecondsSinceEpoch}',
      ),
    );
    _presignedTokens[token] = _PresignedEntry(
      documentId: documentId,
      versionId: target.versionId,
    );
    _recordAuditOnDoc(
      documentId,
      session,
      'presign',
      versionId: target.versionId,
    );
    final previewPath =
        '/api/v1/dms/documents/$documentId/preview?presign_token=$token';
    return DmsPresignResult(
      documentId: documentId,
      versionId: target.versionId,
      mimeType: target.mimeType,
      byteSize: target.byteSize,
      expiresInSeconds: 300,
      expiresAt: exp.toIso8601String(),
      presignToken: token,
      previewPath: previewPath,
      url: previewPath,
    );
  }

  @override
  Future<DmsEntityLink> addLink(
    int documentId, {
    required DmsEntityType entityType,
    required int entityId,
  }) async {
    await _wait();
    final session = _requireSession();
    final idx = _documents.indexWhere(
      (d) =>
          d.documentId == documentId &&
          d.schoolId == session.activeContext.schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Document not found.',
      );
    }
    final existing = _documents[idx];
    _assertCanModifyDocument(existing, session);
    final dup =
        existing.entityLinks
            .where((l) => l.entityType == entityType && l.entityId == entityId)
            .firstOrNull;
    if (dup != null) return dup;
    final now = DateTime.now().toUtc().toIso8601String();
    final link = DmsEntityLink(
      linkId: _nextLinkId++,
      entityType: entityType,
      entityId: entityId,
      createdByPrimeId: session.activeContext.primeId ?? 0,
      createdAt: now,
    );
    _documents[idx] = existing.copyWith(
      entityLinks: [...existing.entityLinks, link],
      auditLogs: [
        DmsAuditLog(
          auditId: _nextAuditId++,
          versionId: existing.currentVersion?.versionId,
          actorUserId: session.user.userId,
          actorPrimeId: session.activeContext.primeId ?? 0,
          actorRole: session.activeContext.role.wireValue,
          action: 'link',
          createdAt: now,
        ),
        ...existing.auditLogs,
      ],
    );
    return link;
  }

  @override
  Future<void> removeLink(int documentId, int linkId) async {
    await _wait();
    final session = _requireSession();
    final idx = _documents.indexWhere(
      (d) =>
          d.documentId == documentId &&
          d.schoolId == session.activeContext.schoolId,
    );
    if (idx < 0) return;
    final existing = _documents[idx];
    _assertCanModifyDocument(existing, session);
    _documents[idx] = existing.copyWith(
      entityLinks:
          existing.entityLinks.where((l) => l.linkId != linkId).toList(),
    );
  }

  @override
  Future<List<DmsRequirement>> listRequirements({
    String? targetRole,
    int? schoolClassId,
    DmsVisibilityScope? departmentScope,
  }) async {
    await _wait();
    final session = _requireSession();
    final ctx = session.activeContext;
    return _requirements.where((req) {
      if (req.schoolId != ctx.schoolId) return false;
      if (targetRole != null &&
          targetRole.isNotEmpty &&
          req.targetRole != targetRole) {
        return false;
      }
      if (schoolClassId != null &&
          req.schoolClassId != null &&
          req.schoolClassId != schoolClassId) {
        return false;
      }
      if (departmentScope != null && req.departmentScope != departmentScope) {
        return false;
      }
      if (ctx.role == AyaRole.staff &&
          req.departmentScope.isDepartmentScope &&
          !DmsRbacPolicy.canAccessScope(ctx, req.departmentScope)) {
        return false;
      }
      return true;
    }).toList();
  }

  @override
  Future<DmsRequirement> createRequirement({
    required String targetRole,
    required String title,
    String category = 'compliance',
    DmsVisibilityScope departmentScope = DmsVisibilityScope.admissionsOffice,
    int? schoolClassId,
    bool isMandatory = true,
    bool requiresExpiry = false,
    bool requiresPhysicalOriginal = false,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireBackOfficeOrAdmin(session);
    _assertCanUseVisibilityScope(session, departmentScope);
    final now = DateTime.now().toUtc().toIso8601String();
    final created = DmsRequirement(
      requirementId: _nextRequirementId++,
      schoolId: session.activeContext.schoolId!,
      targetRole: targetRole.trim().toLowerCase(),
      schoolClassId: schoolClassId,
      departmentScope: departmentScope,
      title: title.trim(),
      category: category.trim(),
      isMandatory: isMandatory,
      requiresExpiry: requiresExpiry,
      requiresPhysicalOriginal: requiresPhysicalOriginal,
      createdByPrimeId: session.activeContext.primeId,
      createdAt: now,
      updatedAt: now,
    );
    _requirements.add(created);
    return created;
  }

  @override
  Future<DmsVerificationQueueResult> getVerificationQueue() async {
    await _wait();
    final session = _requireSession();
    _requireBackOfficeOrAdmin(session, allowTrusteeReadAudit: true);
    final pending = await listDocuments(
      verificationStatus: DmsVerificationStatus.pendingReview,
    );
    final reqs = await listRequirements();

    final covered = <String>{};
    for (final doc in _documents) {
      if (doc.schoolId == session.activeContext.schoolId &&
          doc.requirementId != null &&
          doc.ownerEntityType != null &&
          doc.ownerEntityId != null &&
          (doc.verificationStatus == DmsVerificationStatus.pendingReview ||
              doc.verificationStatus == DmsVerificationStatus.verified)) {
        covered.add(
          '${doc.requirementId}:${doc.ownerEntityType}:${doc.ownerEntityId}',
        );
      }
    }

    const demoStudents = <(int, String)>[
      (1001, 'Asha Patel'),
      (1002, 'Rohan Patel'),
    ];
    final missing = <DmsMissingRequirementItem>[];
    for (final req in reqs) {
      if (!req.isMandatory) continue;
      if (req.targetRole == 'student') {
        for (final st in demoStudents) {
          final key = '${req.requirementId}:student:${st.$1}';
          if (!covered.contains(key)) {
            missing.add(
              DmsMissingRequirementItem(
                requirementId: req.requirementId,
                requirementTitle: req.title,
                departmentScope: req.departmentScope,
                entityType: 'student',
                entityId: st.$1,
                entityName: st.$2,
              ),
            );
          }
        }
      }
    }

    return DmsVerificationQueueResult(
      schoolId: session.activeContext.schoolId!,
      pendingCount: pending.length,
      missingCount: missing.length,
      pendingDocuments: pending,
      missingRequirements: missing,
    );
  }

  @override
  Future<DmsVerificationOutcome> verifyDocument(
    int documentId, {
    required DmsVerificationStatus status,
    String? rejectionReason,
    bool sendReminderNotice = false,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireBackOfficeOrAdmin(session);
    final idx = _documents.indexWhere(
      (d) =>
          d.documentId == documentId &&
          d.schoolId == session.activeContext.schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Document not found.',
      );
    }
    final existing = _documents[idx];
    _assertCanUseVisibilityScope(session, existing.visibilityScope);
    if (status == DmsVerificationStatus.rejected &&
        (rejectionReason == null || rejectionReason.trim().isEmpty)) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Rejection reason is required when rejecting a document.',
      );
    }

    final now = DateTime.now().toUtc().toIso8601String();
    final noticeId = sendReminderNotice ? _nextReminderNoticeId++ : null;
    final updated = existing.copyWith(
      verificationStatus: status,
      verifiedByPrimeId: session.activeContext.primeId,
      verifiedAt: now,
      rejectionReason:
          status == DmsVerificationStatus.rejected
              ? rejectionReason?.trim()
              : null,
      clearRejectionReason: status == DmsVerificationStatus.verified,
      updatedAt: now,
    );
    _documents[idx] = updated;
    _recordAuditOnDoc(
      documentId,
      session,
      status == DmsVerificationStatus.verified ? 'verify' : 'reject',
      detail: <String, dynamic>{
        'verification_status': status.wireValue,
        if (rejectionReason != null) 'rejection_reason': rejectionReason.trim(),
        if (noticeId != null) 'reminder_notice_id': noticeId,
      },
    );
    return DmsVerificationOutcome(
      document: _documents[idx],
      reminderNoticeId: noticeId,
    );
  }

  @override
  Future<List<DmsCustodyRecord>> listCustodyRecords({
    DmsCustodyStatus? status,
    String? ownerEntityType,
    int? ownerEntityId,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireBackOfficeOrAdmin(session, allowTrusteeReadAudit: true);
    return _custodyRecords.where((rec) {
      if (rec.schoolId != session.activeContext.schoolId) return false;
      if (status != null && rec.custodyStatus != status) return false;
      if (ownerEntityType != null &&
          ownerEntityType.isNotEmpty &&
          rec.ownerEntityType != ownerEntityType) {
        return false;
      }
      if (ownerEntityId != null && rec.ownerEntityId != ownerEntityId) {
        return false;
      }
      return true;
    }).toList();
  }

  @override
  Future<DmsCustodyRecord> createCustodyRecord({
    required String ownerEntityType,
    required int ownerEntityId,
    required String itemTitle,
    required String vaultRackCode,
    int? documentId,
    String? notes,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireBackOfficeOrAdmin(session);
    final now = DateTime.now().toUtc().toIso8601String();
    final record = DmsCustodyRecord(
      custodyId: _nextCustodyId++,
      schoolId: session.activeContext.schoolId!,
      documentId: documentId,
      ownerEntityType: ownerEntityType.trim(),
      ownerEntityId: ownerEntityId,
      itemTitle: itemTitle.trim(),
      custodyStatus: DmsCustodyStatus.heldInVault,
      vaultRackCode: vaultRackCode.trim(),
      receivedByPrimeId: session.activeContext.primeId ?? 0,
      receivedAt: now,
      notes: (notes != null && notes.trim().isNotEmpty) ? notes.trim() : null,
      createdAt: now,
      updatedAt: now,
    );
    _custodyRecords.insert(0, record);
    return record;
  }

  @override
  Future<DmsCustodyRecord> updateCustodyRecord(
    int custodyId, {
    DmsCustodyStatus? custodyStatus,
    String? vaultRackCode,
    String? returnedToName,
    String? notes,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireBackOfficeOrAdmin(session);
    final idx = _custodyRecords.indexWhere(
      (r) =>
          r.custodyId == custodyId &&
          r.schoolId == session.activeContext.schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Custody record not found.',
      );
    }
    final existing = _custodyRecords[idx];
    final nextStatus = custodyStatus ?? existing.custodyStatus;
    final nextReturnedTo =
        (returnedToName != null && returnedToName.trim().isNotEmpty)
            ? returnedToName.trim()
            : existing.returnedToName;
    if (nextStatus == DmsCustodyStatus.returned &&
        (nextReturnedTo == null || nextReturnedTo.isEmpty)) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message:
            'Recipient name is required when returning physical originals.',
      );
    }
    final now = DateTime.now().toUtc().toIso8601String();
    final updated = existing.copyWith(
      custodyStatus: nextStatus,
      vaultRackCode:
          (vaultRackCode != null && vaultRackCode.trim().isNotEmpty)
              ? vaultRackCode.trim()
              : existing.vaultRackCode,
      returnedToName: nextReturnedTo,
      returnedByPrimeId:
          nextStatus == DmsCustodyStatus.returned
              ? (session.activeContext.primeId ?? 0)
              : existing.returnedByPrimeId,
      returnedAt:
          nextStatus == DmsCustodyStatus.returned
              ? (existing.returnedAt ?? now)
              : existing.returnedAt,
      notes: notes ?? existing.notes,
      updatedAt: now,
    );
    _custodyRecords[idx] = updated;
    return updated;
  }

  @override
  Future<List<DmsDispatchEntry>> listDispatches({
    DmsDispatchDirection? direction,
    DmsDispatchStatus? status,
    String? academicYear,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireBackOfficeOrAdmin(session, allowTrusteeReadAudit: true);
    return _dispatches.where((d) {
      if (d.schoolId != session.activeContext.schoolId) return false;
      if (direction != null && d.direction != direction) return false;
      if (status != null && d.status != status) return false;
      if (academicYear != null &&
          academicYear.isNotEmpty &&
          d.academicYear != academicYear) {
        return false;
      }
      return true;
    }).toList();
  }

  @override
  Future<DmsDispatchEntry> createDispatch({
    required DmsDispatchDirection direction,
    required String subject,
    required String counterpartyName,
    String academicYear = '2026-27',
    String category = 'general',
    String? counterpartyRef,
    int? documentId,
    int? assignedToPrimeId,
    String? dueDate,
    DmsDispatchStatus? status,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireBackOfficeOrAdmin(session);
    return _insertDispatchInternal(
      schoolId: session.activeContext.schoolId!,
      primeId: session.activeContext.primeId ?? 0,
      direction: direction,
      academicYear: academicYear.trim(),
      category: category.trim(),
      subject: subject.trim(),
      counterpartyName: counterpartyName.trim(),
      counterpartyRef: counterpartyRef?.trim(),
      documentId: documentId,
      assignedToPrimeId: assignedToPrimeId,
      dueDate: dueDate?.trim(),
      status:
          status ??
          (direction == DmsDispatchDirection.outward
              ? DmsDispatchStatus.dispatched
              : DmsDispatchStatus.logged),
    );
  }

  DmsDispatchEntry _insertDispatchInternal({
    required int schoolId,
    required int primeId,
    required DmsDispatchDirection direction,
    required String academicYear,
    required String category,
    required String subject,
    required String counterpartyName,
    String? counterpartyRef,
    int? documentId,
    int? assignedToPrimeId,
    String? dueDate,
    required DmsDispatchStatus status,
  }) {
    var maxSeq = 0;
    for (final existing in _dispatches) {
      if (existing.schoolId == schoolId &&
          existing.academicYear == academicYear &&
          existing.direction == direction &&
          existing.sequenceNumber > maxSeq) {
        maxSeq = existing.sequenceNumber;
      }
    }
    final nextSeq = maxSeq + 1;
    final dirTag = direction == DmsDispatchDirection.inward ? 'IN' : 'OUT';
    final serialCode =
        'AYA/$academicYear/$dirTag/${nextSeq.toString().padLeft(4, '0')}';
    final now = DateTime.now().toUtc().toIso8601String();
    final created = DmsDispatchEntry(
      dispatchId: _nextDispatchId++,
      schoolId: schoolId,
      direction: direction,
      academicYear: academicYear,
      sequenceNumber: nextSeq,
      serialCode: serialCode,
      category: category,
      subject: subject,
      counterpartyName: counterpartyName,
      counterpartyRef:
          (counterpartyRef != null && counterpartyRef.isNotEmpty)
              ? counterpartyRef
              : null,
      documentId: documentId,
      assignedToPrimeId: assignedToPrimeId,
      dueDate: (dueDate != null && dueDate.isNotEmpty) ? dueDate : null,
      status: status,
      createdByPrimeId: primeId,
      createdAt: now,
      updatedAt: now,
    );
    _dispatches.insert(0, created);
    return created;
  }

  @override
  Future<DmsDispatchEntry> updateDispatch(
    int dispatchId, {
    DmsDispatchStatus? status,
    String? subject,
    int? assignedToPrimeId,
    String? dueDate,
    int? documentId,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireBackOfficeOrAdmin(session);
    final idx = _dispatches.indexWhere(
      (d) =>
          d.dispatchId == dispatchId &&
          d.schoolId == session.activeContext.schoolId,
    );
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Dispatch entry not found.',
      );
    }
    final updated = _dispatches[idx].copyWith(
      status: status,
      subject: subject?.trim(),
      assignedToPrimeId: assignedToPrimeId,
      dueDate: dueDate,
      documentId: documentId,
      updatedAt: DateTime.now().toUtc().toIso8601String(),
    );
    _dispatches[idx] = updated;
    return updated;
  }

  @override
  Future<DmsGenerationResult> generateOfficialRecord({
    required DmsOfficialTemplate templateType,
    String? targetEntityType,
    required int targetEntityId,
    String academicYear = '2026-27',
    int? folderId,
    String? notes,
    bool forceDuplicate = false,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireBackOfficeOrAdmin(session);
    _assertCanUseVisibilityScope(session, templateType.departmentScope);

    final schoolId = session.activeContext.schoolId!;
    final primeId = session.activeContext.primeId ?? 0;
    final resolvedEntityType =
        (targetEntityType != null && targetEntityType.trim().isNotEmpty)
            ? targetEntityType.trim().toLowerCase()
            : templateType.defaultEntityType.wireValue;

    var maxIssuance = 0;
    var tplCount = 0;
    for (final rec in _generatedRecords) {
      if (rec.record.schoolId == schoolId &&
          rec.record.templateType == templateType) {
        tplCount += 1;
        if (rec.record.targetEntityType == resolvedEntityType &&
            rec.record.targetEntityId == targetEntityId &&
            rec.record.issuanceNumber > maxIssuance) {
          maxIssuance = rec.record.issuanceNumber;
        }
      }
    }

    final issuanceNumber = maxIssuance + 1;
    final isDuplicate =
        (templateType == DmsOfficialTemplate.transferCertificate &&
            issuanceNumber > 1) ||
        forceDuplicate;
    final copyLabel =
        isDuplicate ? 'DUPLICATE COPY #$issuanceNumber' : 'ORIGINAL';
    final tplSeq = tplCount + 1;
    final cleanCode = templateType.wireValue.replaceAll('_', '').toUpperCase();
    final tplCode =
        cleanCode.length > 6 ? cleanCode.substring(0, 6) : cleanCode;
    var serialCode =
        'AYA-S$schoolId-$tplCode-$academicYear-${tplSeq.toString().padLeft(4, '0')}';
    if (isDuplicate) {
      serialCode = '$serialCode-DUP$issuanceNumber';
    }

    final genId = _nextGeneratedId++;
    final tokenSeed =
        '${schoolId.toRadixString(16)}${genId.toRadixString(16)}${issuanceNumber.toRadixString(16)}a9f4c2e8b1d7';
    final verificationToken = tokenSeed.padLeft(32, '0').substring(0, 32);
    final verificationUrl = '/api/v1/dms/verify/$verificationToken';

    final entityLabel = _resolveDemoEntityLabel(
      resolvedEntityType,
      targetEntityId,
    );
    final schoolName = session.activeSchoolName;
    final pdfBytes = buildMockPdfBytes(
      documentTitle: templateType.title,
      serialCode: serialCode,
      copyBadge: copyLabel,
      schoolName: schoolName,
      lines: <String>[
        'Target: $entityLabel ($resolvedEntityType #$targetEntityId)',
        'Academic Year: $academicYear',
        if (notes != null && notes.trim().isNotEmpty) 'Notes: ${notes.trim()}',
      ],
      verificationToken: verificationToken,
    );

    final docVisibility =
        (resolvedEntityType == 'student' &&
                templateType.departmentScope !=
                    DmsVisibilityScope.hrConfidential)
            ? DmsVisibilityScope.student
            : templateType.departmentScope;
    final docTitle =
        '${templateType.title} - $entityLabel${isDuplicate ? ' ($copyLabel)' : ''}';
    final filename =
        '${templateType.wireValue.replaceAll('_', '-')}-${serialCode.toLowerCase()}.pdf';

    final now = DateTime.now().toUtc().toIso8601String();
    final verId = _nextVersionId++;
    _versionBytes[verId] = pdfBytes;
    final version = DmsVersion(
      versionId: verId,
      versionNumber: 1,
      storageDriver: 's3',
      originalFilename: filename,
      mimeType: 'application/pdf',
      byteSize: pdfBytes.length,
      sha256Checksum: 'genpdfsha256${verId.toString().padLeft(52, '0')}',
      uploadedByPrimeId: primeId,
      createdAt: now,
    );
    final docId = _nextDocId++;
    final doc = DmsDocument(
      documentId: docId,
      schoolId: schoolId,
      folderId: folderId,
      title: docTitle,
      description: 'Auto-generated $copyLabel ($serialCode)',
      category: templateType.wireValue,
      visibilityScope: docVisibility,
      ownerEntityType: resolvedEntityType,
      ownerEntityId: targetEntityId,
      verificationStatus: DmsVerificationStatus.verified,
      verifiedByPrimeId: primeId,
      verifiedAt: now,
      versionCount: 1,
      currentVersion: version,
      versions: [version],
      entityLinks: [
        DmsEntityLink(
          linkId: _nextLinkId++,
          entityType: DmsEntityType.fromWire(resolvedEntityType),
          entityId: targetEntityId,
          createdByPrimeId: primeId,
          createdAt: now,
        ),
      ],
      auditLogs: [
        DmsAuditLog(
          auditId: _nextAuditId++,
          versionId: verId,
          actorUserId: session.user.userId,
          actorPrimeId: primeId,
          actorRole: session.activeContext.role.wireValue,
          action: 'generate_record',
          detail: <String, dynamic>{
            'template_type': templateType.wireValue,
            'serial_code': serialCode,
            'copy_label': copyLabel,
          },
          createdAt: now,
        ),
      ],
      createdByPrimeId: primeId,
      createdByRole: session.activeContext.role.wireValue,
      createdAt: now,
      updatedAt: now,
    );
    _documents.insert(0, doc);

    final dispatch = _insertDispatchInternal(
      schoolId: schoolId,
      primeId: primeId,
      direction: DmsDispatchDirection.outward,
      academicYear: academicYear,
      category: 'certificate_issued',
      subject: '${templateType.title} ($copyLabel) - $serialCode',
      counterpartyName: entityLabel,
      counterpartyRef: serialCode,
      documentId: docId,
      status: DmsDispatchStatus.dispatched,
    );

    final generated = DmsGeneratedRecord(
      generatedId: genId,
      schoolId: schoolId,
      templateType: templateType,
      templateTitle: templateType.title,
      targetEntityType: resolvedEntityType,
      targetEntityId: targetEntityId,
      issuanceNumber: issuanceNumber,
      isDuplicateCopy: isDuplicate,
      copyLabel: copyLabel,
      serialCode: serialCode,
      verificationToken: verificationToken,
      verificationUrl: verificationUrl,
      documentId: docId,
      dispatchId: dispatch.dispatchId,
    );
    _generatedRecords.add(
      _StoredGeneratedRecord(
        record: generated,
        schoolName: schoolName,
        issuedAt: now,
      ),
    );

    return DmsGenerationResult(
      generatedRecord: generated,
      document: doc,
      dispatch: dispatch,
    );
  }

  @override
  Future<DmsPublicVerificationResult> verifyGeneratedRecord(
    String verificationToken,
  ) async {
    await _wait();
    final clean = verificationToken.trim().toLowerCase();
    final found =
        _generatedRecords
            .where((r) => r.record.verificationToken.toLowerCase() == clean)
            .firstOrNull;
    if (found == null) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Verification record not found.',
      );
    }
    final stillExists = _documents.any(
      (d) => d.documentId == found.record.documentId,
    );
    return DmsPublicVerificationResult(
      valid: stillExists,
      revoked: !stillExists,
      schoolId: found.record.schoolId,
      schoolName: found.schoolName,
      templateType: found.record.templateType.wireValue,
      templateTitle: found.record.templateTitle,
      serialCode: found.record.serialCode,
      issuanceNumber: found.record.issuanceNumber,
      isDuplicateCopy: found.record.isDuplicateCopy,
      copyLabel: found.record.copyLabel,
      issuedAt: found.issuedAt,
    );
  }

  @override
  Future<DmsExpiringRadarResult> getExpiringDocuments({
    int withinDays = 30,
  }) async {
    await _wait();
    final session = _requireSession();
    _requireBackOfficeOrAdmin(session, allowTrusteeReadAudit: true);
    final now = DateTime.now().toUtc();

    final expired = <DmsDocument>[];
    final critical7d = <DmsDocument>[];
    final warning14d = <DmsDocument>[];
    final upcoming30d = <DmsDocument>[];
    final all = <DmsDocument>[];

    final sorted =
        _documents.where((d) {
            if (!_canViewDocument(d, session)) return false;
            final exp = d.parsedExpiresAt;
            if (exp == null) return false;
            final days = AppExpiryUrgency.daysBetween(now, exp);
            return days <= withinDays;
          }).toList()
          ..sort((a, b) => (a.expiresAt ?? '').compareTo(b.expiresAt ?? ''));

    for (final doc in sorted) {
      final days = AppExpiryUrgency.daysBetween(now, doc.parsedExpiresAt!);
      final bucket =
          days < 0
              ? 'expired'
              : days <= 7
              ? 'critical_7d'
              : days <= 14
              ? 'warning_14d'
              : 'upcoming_30d';
      final enriched = doc.copyWith(
        daysUntilExpiry: days,
        urgencyBucket: bucket,
      );
      all.add(enriched);
      if (days < 0) {
        expired.add(enriched);
      } else if (days <= 7) {
        critical7d.add(enriched);
      } else if (days <= 14) {
        warning14d.add(enriched);
      } else {
        upcoming30d.add(enriched);
      }
    }

    return DmsExpiringRadarResult(
      schoolId: session.activeContext.schoolId!,
      withinDays: withinDays,
      expiredCount: expired.length,
      critical7dCount: critical7d.length,
      warning14dCount: warning14d.length,
      upcoming30dCount: upcoming30d.length,
      totalCount: all.length,
      expired: expired,
      critical7d: critical7d,
      warning14d: warning14d,
      upcoming30d: upcoming30d,
      documents: all,
    );
  }

  String _resolveDemoEntityLabel(String entityType, int entityId) {
    if (entityType == 'student') {
      return switch (entityId) {
        1001 => 'Asha Patel',
        1002 => 'Rohan Patel',
        _ => 'Student #$entityId',
      };
    }
    if (entityType == 'staff') {
      return switch (entityId) {
        104 => 'Kabir Sharma',
        105 => 'Principal Rao',
        106 => 'Dev Mehta',
        _ => 'Staff #$entityId',
      };
    }
    if (entityType == 'cash_flow') {
      return 'Cashflow Entry #$entityId';
    }
    if (entityType == 'fee') {
      return 'Fee Schedule #$entityId';
    }
    return '${entityType.toUpperCase()} #$entityId';
  }

  String _guessMime(String filename) {
    final lower = filename.toLowerCase();
    if (lower.endsWith('.pdf')) return 'application/pdf';
    if (lower.endsWith('.png')) return 'image/png';
    if (lower.endsWith('.jpg') || lower.endsWith('.jpeg')) return 'image/jpeg';
    if (lower.endsWith('.webp')) return 'image/webp';
    if (lower.endsWith('.csv')) return 'text/csv';
    if (lower.endsWith('.docx')) {
      return 'application/vnd.openxmlformats-officedocument.wordprocessingml.document';
    }
    if (lower.endsWith('.xlsx')) {
      return 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet';
    }
    return 'text/plain';
  }

  String _mockOrgProfile = 'school';
  String _mockStorageDriver = 'default';
  int _mockMaxUploadBytes = 10485760;
  String? _mockDisplayLabel;
  Map<String, dynamic> _mockProviderConfig = const <String, dynamic>{};
  String _mockConnectionStatus = 'default';

  @override
  Future<DmsStorageConfig> getStorageConfig() async {
    await _wait();
    final session = _requireSession();
    final isAdmin =
        session.activeContext.role == AyaRole.schoolAdmin ||
        session.activeContext.role == AyaRole.principal;
    return DmsStorageConfig(
      schoolId: session.activeContext.schoolId ?? 1,
      orgProfile: _mockOrgProfile,
      storageDriver: _mockStorageDriver,
      effectiveDriver:
          _mockStorageDriver == 'default' ? 's3' : _mockStorageDriver,
      isByoStorage:
          _mockStorageDriver == 'google_drive' ||
          _mockStorageDriver == 's3_custom',
      displayLabel: _mockDisplayLabel,
      maxUploadBytes: _mockMaxUploadBytes,
      minUploadBytes: 1048576,
      serverMaxUploadCeilingBytes: 104857600,
      schoolQuotaBytes: _mockStorageDriver == 'default' ? 262144000 : null,
      usedBytes: 4200000,
      versionCount: _documents.length,
      missingRemoteCount: 0,
      connectionStatus: _mockConnectionStatus,
      providerConfig: isAdmin ? _mockProviderConfig : const <String, dynamic>{},
      canManage: isAdmin,
    );
  }

  @override
  Future<DmsStorageConfig> updateStorageConfig(
    Map<String, dynamic> payload,
  ) async {
    await _wait();
    if (payload['org_profile'] is String) {
      _mockOrgProfile = payload['org_profile'] as String;
    }
    if (payload['storage_driver'] is String) {
      _mockStorageDriver = payload['storage_driver'] as String;
    }
    if (payload['max_upload_bytes'] is int) {
      _mockMaxUploadBytes = payload['max_upload_bytes'] as int;
    }
    if (payload['display_label'] is String) {
      _mockDisplayLabel = payload['display_label'] as String;
    }
    if (_mockStorageDriver == 'google_drive') {
      _mockProviderConfig = <String, dynamic>{
        'drive_id': payload['drive_id'] ?? '',
        'root_folder_id':
            payload['root_folder_id'] ?? payload['drive_id'] ?? '',
        'client_email': payload['client_email'] ?? '',
        'has_private_key': true,
      };
      _mockConnectionStatus = 'verified';
    } else if (_mockStorageDriver == 's3_custom') {
      _mockProviderConfig = <String, dynamic>{
        'endpoint': payload['endpoint'] ?? '',
        'bucket': payload['bucket'] ?? '',
        'region': payload['region'] ?? 'auto',
        'has_secret_key': true,
      };
      _mockConnectionStatus = 'verified';
    } else {
      _mockProviderConfig = const <String, dynamic>{};
      _mockConnectionStatus = 'default';
    }
    return getStorageConfig();
  }

  @override
  Future<DmsStorageTestResult> testStorageConnection([
    Map<String, dynamic>? payload,
  ]) async {
    await _wait();
    final driver =
        (payload?['storage_driver'] as String?) ?? _mockStorageDriver;
    _mockConnectionStatus = 'verified';
    return DmsStorageTestResult(
      ok: true,
      storageDriver: driver,
      message:
          driver == 'google_drive'
              ? 'Connected to Google Shared Drive (read/write/delete verified).'
              : driver == 's3_custom'
              ? 'Connected to custom S3 bucket (read/write/delete verified).'
              : 'Aya managed storage is active and ready.',
      testedAt: DateTime.now().toUtc().toIso8601String(),
    );
  }

  @override
  Future<DmsStorageIntegrityResult> verifyStorageIntegrity({
    int limit = 50,
  }) async {
    await _wait();
    return DmsStorageIntegrityResult(
      checkedCount: _documents.length,
      healthyCount: _documents.length,
      missingCount: 0,
      missingDocuments: const <Map<String, dynamic>>[],
      checkedAt: DateTime.now().toUtc().toIso8601String(),
    );
  }

  @override
  Future<DmsNgoStarterResult> seedNgoStarterPack() async {
    await _wait();
    _mockOrgProfile = 'ngo_general';
    return const DmsNgoStarterResult(
      orgProfile: 'ngo_general',
      foldersCreated: 5,
      requirementsCreated: 6,
    );
  }

  Future<void> _wait() async {
    if (latency > Duration.zero) {
      await Future<void>.delayed(latency);
    }
  }
}

final class _StoredGeneratedRecord {
  const _StoredGeneratedRecord({
    required this.record,
    required this.schoolName,
    required this.issuedAt,
  });

  final DmsGeneratedRecord record;
  final String schoolName;
  final String issuedAt;
}

final class _PresignedEntry {
  const _PresignedEntry({required this.documentId, required this.versionId});

  final int documentId;
  final int versionId;
}
