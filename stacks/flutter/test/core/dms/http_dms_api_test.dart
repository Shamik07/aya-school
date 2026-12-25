import 'dart:convert';
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_aya/core/api/aya_api_client.dart';
import 'package:flutter_aya/core/dms/dms_models.dart';
import 'package:flutter_aya/core/dms/file_picker_adapter.dart';
import 'package:flutter_aya/core/dms/http_dms_api.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  group('HttpDmsApi', () {
    test(
      'handles folders, list with include_legacy, multipart upload, version, download, links, patch, delete',
      () async {
        final calls = <String>[];
        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: MockClient((request) async {
            calls.add('${request.method} ${request.url.path}');
            if (request.method == 'GET' &&
                request.url.path == '/api/v1/dms/folders') {
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'folders': [
                    {
                      'folder_id': 1,
                      'school_id': 1,
                      'name': 'Circulars',
                      'category': 'circular',
                      'visibility_scope': 'school',
                      'created_by_prime_id': 105,
                    },
                  ],
                }),
                200,
              );
            }
            if (request.method == 'POST' &&
                request.url.path == '/api/v1/dms/folders') {
              return http.Response(
                jsonEncode({
                  'folder': {
                    'folder_id': 2,
                    'school_id': 1,
                    'name': 'Worksheets',
                    'category': 'worksheet',
                    'visibility_scope': 'division',
                    'created_by_prime_id': 104,
                  },
                }),
                201,
              );
            }
            if (request.method == 'GET' &&
                request.url.path == '/api/v1/dms/documents') {
              expect(request.url.queryParameters['include_legacy'], 'true');
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'documents': [
                    {
                      'document_id': 1,
                      'school_id': 1,
                      'title': '2026 Calendar',
                      'category': 'circular',
                      'visibility_scope': 'school',
                      'version_count': 1,
                    },
                    {
                      'document_id': 1,
                      'school_id': 1,
                      'title': 'Legacy TC',
                      'category': 'legacy_student_document',
                      'visibility_scope': 'student',
                      'source': 'legacy_student_document',
                      'read_only': true,
                      'external_url': 'https://aya.example.test/tc.pdf',
                      'version_count': 1,
                    },
                  ],
                }),
                200,
              );
            }
            if (request.method == 'POST' &&
                request.url.path == '/api/v1/dms/documents') {
              return http.Response(
                jsonEncode({
                  'document': {
                    'document_id': 10,
                    'school_id': 1,
                    'title': 'Fractions',
                    'category': 'worksheet',
                    'visibility_scope': 'division',
                    'version_count': 1,
                    'current_version': {
                      'version_id': 11,
                      'version_number': 1,
                      'storage_driver': 'local',
                      'original_filename': 'fractions.pdf',
                      'mime_type': 'application/pdf',
                      'byte_size': 12,
                      'sha256_checksum': 'abc123',
                    },
                  },
                }),
                201,
              );
            }
            if (request.method == 'PATCH' &&
                request.url.path == '/api/v1/dms/documents/10') {
              return http.Response(
                jsonEncode({
                  'document': {
                    'document_id': 10,
                    'school_id': 1,
                    'title': 'Fractions Rev 2',
                    'category': 'worksheet',
                    'visibility_scope': 'student',
                    'version_count': 1,
                  },
                }),
                200,
              );
            }
            if (request.method == 'POST' &&
                request.url.path == '/api/v1/dms/documents/10/versions') {
              return http.Response(
                jsonEncode({
                  'document': {
                    'document_id': 10,
                    'school_id': 1,
                    'title': 'Fractions Rev 2',
                    'category': 'worksheet',
                    'visibility_scope': 'student',
                    'version_count': 2,
                  },
                }),
                201,
              );
            }
            if (request.method == 'GET' &&
                request.url.path == '/api/v1/dms/documents/10/download') {
              return http.Response.bytes(
                Uint8List.fromList(utf8.encode('%PDF-1.4\n')),
                200,
                headers: {
                  'content-type': 'application/pdf',
                  'content-disposition': 'attachment; filename="fractions.pdf"',
                  'etag': '"deadbeef"',
                },
              );
            }
            if (request.method == 'POST' &&
                request.url.path == '/api/v1/dms/documents/10/links') {
              return http.Response(
                jsonEncode({
                  'link': {
                    'link_id': 55,
                    'entity_type': 'student',
                    'entity_id': 1001,
                    'created_by_prime_id': 104,
                  },
                }),
                201,
              );
            }
            if (request.method == 'DELETE' &&
                request.url.path == '/api/v1/dms/documents/10/links/55') {
              return http.Response(jsonEncode({'deleted': true}), 200);
            }
            if (request.method == 'DELETE' &&
                request.url.path == '/api/v1/dms/documents/10') {
              return http.Response(jsonEncode({'deleted': true}), 200);
            }
            return http.Response('{}', 404);
          }),
        );
        await client.setToken('tok-dms');
        final api = HttpDmsApi(client);

        final folders = await api.listFolders();
        expect(folders, hasLength(1));
        final createdFolder = await api.createFolder(
          name: 'Worksheets',
          category: 'worksheet',
          visibilityScope: DmsVisibilityScope.division,
        );
        expect(createdFolder.folderId, 2);

        final docs = await api.listDocuments(includeLegacy: true);
        expect(docs, hasLength(2));
        expect(docs.last.isLegacy, isTrue);

        final uploaded = await api.uploadDocument(
          title: 'Fractions',
          category: 'worksheet',
          visibilityScope: DmsVisibilityScope.division,
          filename: 'fractions.pdf',
          bytes: utf8.encode('%PDF-1.4\n'),
        );
        expect(uploaded.documentId, 10);
        expect(uploaded.currentVersion?.originalFilename, 'fractions.pdf');

        final patched = await api.updateDocument(
          10,
          title: 'Fractions Rev 2',
          visibilityScope: DmsVisibilityScope.student,
        );
        expect(patched.title, 'Fractions Rev 2');

        final ver = await api.uploadVersion(
          10,
          filename: 'fractions_v2.txt',
          bytes: utf8.encode('rev 2'),
        );
        expect(ver.versionCount, 2);

        final dl = await api.downloadDocument(10);
        expect(dl.filename, 'fractions.pdf');
        expect(dl.sha256, 'deadbeef');

        final link = await api.addLink(
          10,
          entityType: DmsEntityType.student,
          entityId: 1001,
        );
        expect(link.linkId, 55);
        await api.removeLink(10, 55);
        await api.deleteDocument(10);

        expect(calls, contains('POST /api/v1/dms/documents/10/versions'));
        expect(calls, contains('DELETE /api/v1/dms/documents/10'));
      },
    );

    test(
      'handles DMS 2.0 endpoints: batch upload/move, preview/presign, checklists, custody, Dak, generate, QR verify, expiring radar',
      () async {
        final calls = <String>[];
        final mockHttp = MockClient((request) async {
          calls.add('${request.method} ${request.url.path}');
          if (request.method == 'PATCH' &&
              request.url.path == '/api/v1/dms/folders/6') {
            return http.Response(
              jsonEncode({
                'folder': {
                  'folder_id': 6,
                  'school_id': 1,
                  'parent_folder_id': 1,
                  'name': 'Admissions 2026',
                  'category': 'admission',
                  'visibility_scope': 'admissions_office',
                  'depth': 1,
                  'path': '/Circulars/Admissions 2026',
                  'breadcrumbs': [
                    {'folder_id': 1, 'name': 'Circulars'},
                    {'folder_id': 6, 'name': 'Admissions 2026'},
                  ],
                  'child_count': 0,
                  'created_by_prime_id': 106,
                },
              }),
              200,
            );
          }
          if (request.method == 'POST' &&
              request.url.path == '/api/v1/dms/documents/batch') {
            return http.Response(
              jsonEncode({
                'count': 2,
                'documents': [
                  {
                    'document_id': 31,
                    'school_id': 1,
                    'title': 'Dossier #1',
                    'category': 'admission',
                    'visibility_scope': 'admissions_office',
                    'verification_status': 'pending_review',
                    'version_count': 1,
                  },
                  {
                    'document_id': 32,
                    'school_id': 1,
                    'title': 'Dossier #2',
                    'category': 'admission',
                    'visibility_scope': 'admissions_office',
                    'verification_status': 'pending_review',
                    'version_count': 1,
                  },
                ],
              }),
              201,
            );
          }
          if (request.method == 'POST' &&
              request.url.path == '/api/v1/dms/documents/batch-move') {
            return http.Response(
              jsonEncode({
                'moved_count': 2,
                'target_folder_id': 6,
                'document_ids': [31, 32],
              }),
              200,
            );
          }
          if (request.method == 'GET' &&
              request.url.path == '/api/v1/dms/documents/31/presign') {
            return http.Response(
              jsonEncode({
                'document_id': 31,
                'version_id': 41,
                'mime_type': 'application/pdf',
                'byte_size': 6291456,
                'expires_in_seconds': 300,
                'expires_at': '2026-12-20T19:00:00Z',
                'presign_token': 'tok-presign-31',
                'preview_path':
                    '/api/v1/dms/documents/31/preview?presign_token=tok-presign-31',
                'url':
                    '/api/v1/dms/documents/31/preview?presign_token=tok-presign-31',
              }),
              200,
            );
          }
          if (request.method == 'GET' &&
              request.url.path == '/api/v1/dms/documents/31/preview') {
            expect(
              request.url.queryParameters['presign_token'],
              'tok-presign-31',
            );
            return http.Response.bytes(
              Uint8List.fromList(utf8.encode('%PDF-1.4\n%%EOF')),
              200,
              headers: {
                'content-type': 'application/pdf',
                'content-disposition': 'inline; filename="dossier-31.pdf"',
                'etag': '"sha31"',
              },
            );
          }
          if (request.method == 'GET' &&
              request.url.path == '/api/v1/dms/verification-queue') {
            return http.Response(
              jsonEncode({
                'school_id': 1,
                'pending_count': 1,
                'missing_count': 1,
                'pending_documents': [
                  {
                    'document_id': 31,
                    'school_id': 1,
                    'title': 'Dossier #1',
                    'category': 'admission',
                    'visibility_scope': 'admissions_office',
                    'verification_status': 'pending_review',
                    'version_count': 1,
                  },
                ],
                'missing_requirements': [
                  {
                    'requirement_id': 1,
                    'requirement_title': 'Birth Certificate',
                    'department_scope': 'admissions_office',
                    'entity_type': 'student',
                    'entity_id': 1002,
                    'entity_name': 'Rohan Patel',
                  },
                ],
              }),
              200,
            );
          }
          if (request.method == 'POST' &&
              request.url.path == '/api/v1/dms/documents/31/verify') {
            return http.Response(
              jsonEncode({
                'document': {
                  'document_id': 31,
                  'school_id': 1,
                  'title': 'Dossier #1',
                  'category': 'admission',
                  'visibility_scope': 'admissions_office',
                  'verification_status': 'verified',
                  'version_count': 1,
                },
                'reminder_notice_id': 77,
              }),
              200,
            );
          }
          if (request.method == 'POST' &&
              request.url.path == '/api/v1/dms/custody') {
            return http.Response(
              jsonEncode({
                'custody': {
                  'custody_id': 5,
                  'school_id': 1,
                  'owner_entity_type': 'student',
                  'owner_entity_id': 1001,
                  'item_title': 'Original TC',
                  'custody_status': 'held_in_vault',
                  'vault_rack_code': 'ADM-R2-B4',
                  'received_by_prime_id': 106,
                },
              }),
              201,
            );
          }
          if (request.method == 'POST' &&
              request.url.path == '/api/v1/dms/dispatch') {
            return http.Response(
              jsonEncode({
                'dispatch': {
                  'dispatch_id': 9,
                  'school_id': 1,
                  'direction': 'inward',
                  'academic_year': '2026-27',
                  'sequence_number': 2,
                  'serial_code': 'AYA/2026-27/IN/0002',
                  'category': 'board_circular',
                  'subject': 'Board Exam Circular',
                  'counterparty_name': 'CBSE Regional Office',
                  'status': 'logged',
                  'created_by_prime_id': 106,
                },
              }),
              201,
            );
          }
          if (request.method == 'POST' &&
              request.url.path == '/api/v1/dms/generate') {
            return http.Response(
              jsonEncode({
                'generated_record': {
                  'generated_id': 12,
                  'school_id': 1,
                  'template_type': 'transfer_certificate',
                  'template_title': 'School Transfer / Leaving Certificate',
                  'target_entity_type': 'student',
                  'target_entity_id': 1001,
                  'issuance_number': 2,
                  'is_duplicate_copy': true,
                  'copy_label': 'DUPLICATE COPY #2',
                  'serial_code': 'AYA-S1-TRANSF-2026-27-0002-DUP2',
                  'verification_token': '0123456789abcdef0123456789abcdef',
                  'verification_url':
                      '/api/v1/dms/verify/0123456789abcdef0123456789abcdef',
                  'document_id': 40,
                  'dispatch_id': 10,
                },
                'document': {
                  'document_id': 40,
                  'school_id': 1,
                  'title':
                      'School Transfer / Leaving Certificate - Asha Patel (DUPLICATE COPY #2)',
                  'category': 'transfer_certificate',
                  'visibility_scope': 'student',
                  'verification_status': 'verified',
                  'version_count': 1,
                },
                'dispatch': {
                  'dispatch_id': 10,
                  'school_id': 1,
                  'direction': 'outward',
                  'academic_year': '2026-27',
                  'sequence_number': 2,
                  'serial_code': 'AYA/2026-27/OUT/0002',
                  'category': 'certificate_issued',
                  'subject': 'TC Duplicate',
                  'counterparty_name': 'Asha Patel',
                  'status': 'dispatched',
                  'created_by_prime_id': 106,
                },
              }),
              201,
            );
          }
          if (request.method == 'GET' &&
              request.url.path ==
                  '/api/v1/dms/verify/0123456789abcdef0123456789abcdef') {
            return http.Response(
              jsonEncode({
                'valid': true,
                'revoked': false,
                'school_id': 1,
                'school_name': 'Aya Demo Academy',
                'template_type': 'transfer_certificate',
                'template_title': 'School Transfer / Leaving Certificate',
                'serial_code': 'AYA-S1-TRANSF-2026-27-0002-DUP2',
                'issuance_number': 2,
                'is_duplicate_copy': true,
                'copy_label': 'DUPLICATE COPY #2',
              }),
              200,
            );
          }
          if (request.method == 'GET' &&
              request.url.path == '/api/v1/dms/expiring') {
            return http.Response(
              jsonEncode({
                'school_id': 1,
                'within_days': 30,
                'counts': {
                  'expired': 1,
                  'critical_7d': 1,
                  'warning_14d': 0,
                  'upcoming_30d': 0,
                  'total': 2,
                },
                'buckets': {
                  'expired': [
                    {
                      'document_id': 9,
                      'school_id': 1,
                      'title': 'Bus PUC',
                      'category': 'compliance',
                      'visibility_scope': 'operations_compliance',
                      'days_until_expiry': -3,
                      'version_count': 1,
                    },
                  ],
                  'critical_7d': [
                    {
                      'document_id': 8,
                      'school_id': 1,
                      'title': 'Bus Fitness',
                      'category': 'compliance',
                      'visibility_scope': 'operations_compliance',
                      'days_until_expiry': 4,
                      'version_count': 1,
                    },
                  ],
                  'warning_14d': <Map<String, dynamic>>[],
                  'upcoming_30d': <Map<String, dynamic>>[],
                },
              }),
              200,
            );
          }
          return http.Response('{}', 404);
        });

        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: mockHttp,
        );
        await client.setToken('tok-dms-v2');
        final api = HttpDmsApi(client, batchHttpClient: mockHttp);

        final movedFolder = await api.updateFolder(
          6,
          name: 'Admissions 2026',
          parentFolderId: 1,
        );
        expect(movedFolder.depth, 1);
        expect(movedFolder.breadcrumbs, hasLength(2));

        final batchDocs = await api.batchUploadDocuments(
          files: [
            PickedFileData(
              filename: 'scan1.pdf',
              bytes: Uint8List.fromList(utf8.encode('%PDF-1.4\n1')),
            ),
            PickedFileData(
              filename: 'scan2.pdf',
              bytes: Uint8List.fromList(utf8.encode('%PDF-1.4\n2')),
            ),
          ],
          titlePrefix: 'Dossier',
          visibilityScope: DmsVisibilityScope.admissionsOffice,
        );
        expect(batchDocs, hasLength(2));

        final batchMoved = await api.batchMoveDocuments(
          documentIds: [31, 32],
          targetFolderId: 6,
        );
        expect(batchMoved.movedCount, 2);

        final presign = await api.presignDocument(31);
        expect(presign.presignToken, 'tok-presign-31');
        final preview = await api.previewDocument(
          31,
          presignToken: presign.presignToken,
        );
        expect(preview.filename, 'dossier-31.pdf');

        final queue = await api.getVerificationQueue();
        expect(queue.pendingCount, 1);
        expect(queue.missingCount, 1);

        final verified = await api.verifyDocument(
          31,
          status: DmsVerificationStatus.verified,
          sendReminderNotice: true,
        );
        expect(
          verified.document.verificationStatus,
          DmsVerificationStatus.verified,
        );
        expect(verified.reminderNoticeId, 77);

        final custody = await api.createCustodyRecord(
          ownerEntityType: 'student',
          ownerEntityId: 1001,
          itemTitle: 'Original TC',
          vaultRackCode: 'ADM-R2-B4',
        );
        expect(custody.vaultRackCode, 'ADM-R2-B4');

        final dispatch = await api.createDispatch(
          direction: DmsDispatchDirection.inward,
          category: 'board_circular',
          subject: 'Board Exam Circular',
          counterpartyName: 'CBSE Regional Office',
        );
        expect(dispatch.serialCode, 'AYA/2026-27/IN/0002');

        final gen = await api.generateOfficialRecord(
          templateType: DmsOfficialTemplate.transferCertificate,
          targetEntityId: 1001,
        );
        expect(gen.generatedRecord.copyLabel, 'DUPLICATE COPY #2');

        final qrCheck = await api.verifyGeneratedRecord(
          gen.generatedRecord.verificationToken,
        );
        expect(qrCheck.valid, isTrue);
        expect(qrCheck.copyLabel, 'DUPLICATE COPY #2');

        final radar = await api.getExpiringDocuments(withinDays: 30);
        expect(radar.expiredCount, 1);
        expect(radar.critical7dCount, 1);
        expect(calls, contains('POST /api/v1/dms/documents/batch'));
      },
    );
  });
}
