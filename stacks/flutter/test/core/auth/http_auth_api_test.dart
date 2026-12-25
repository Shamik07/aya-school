import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_aya/core/api/api_exception.dart';
import 'package:flutter_aya/core/api/aya_api_client.dart';
import 'package:flutter_aya/core/auth/auth_api.dart';
import 'package:flutter_aya/core/auth/auth_failure.dart';
import 'package:flutter_aya/core/auth/http_auth_api.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/school/http_school_api.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  group('HttpAuthApi', () {
    test('parses exact aya-v1.yaml login/me/switch/logout payloads', () async {
      final calls = <String>[];
      final client = AyaApiClient(
        baseUrl: 'http://127.0.0.1:8080',
        httpClient: MockClient((request) async {
          calls.add('${request.method} ${request.url.path}');
          if (request.url.path == '/api/v1/auth/login') {
            return http.Response(
              jsonEncode({
                'access_token': 'bearer-abc',
                'token_type': 'Bearer',
                'expires_at': '2026-12-21T00:00:00Z',
                'user': {
                  'user_id': 103,
                  'name': 'Meera Patel',
                  'email': 'guardian.meera@aya.example.test',
                  'phone': '+910000000003',
                  'user_blocked': false,
                },
                'active_context': {
                  'school_id': 1,
                  'prime_id': 103,
                  'role': 'guardian',
                  'student_id': 1001,
                },
                'memberships': [
                  {
                    'school_id': 1,
                    'school_name': 'Aya Demo Academy',
                    'prime_id': 103,
                    'roles': ['guardian'],
                    'default_role': 'guardian',
                  },
                ],
                'linked_children': [
                  {
                    'student_id': 1001,
                    'guardian_id': 2001,
                    'school_id': 1,
                    'school_class_id': 1,
                    'school_div_id': 1,
                    'class_name': 'Grade 5',
                    'div_name': '5-A',
                    'roll_number': 1,
                    'full_name': 'Asha Patel',
                  },
                  {
                    'student_id': 1002,
                    'guardian_id': 2002,
                    'school_id': 1,
                    'school_class_id': 1,
                    'school_div_id': 1,
                    'class_name': 'Grade 5',
                    'div_name': '5-A',
                    'roll_number': 2,
                    'full_name': 'Rohan Patel',
                  },
                ],
              }),
              200,
            );
          }
          if (request.url.path == '/api/v1/context/switch') {
            return http.Response(
              jsonEncode({
                'active_context': {
                  'school_id': 1,
                  'prime_id': 103,
                  'role': 'guardian',
                  'student_id': 1002,
                },
                'linked_children': [
                  {
                    'student_id': 1001,
                    'guardian_id': 2001,
                    'school_id': 1,
                    'school_class_id': 1,
                    'school_div_id': 1,
                    'class_name': 'Grade 5',
                    'div_name': '5-A',
                    'roll_number': 1,
                    'full_name': 'Asha Patel',
                  },
                  {
                    'student_id': 1002,
                    'guardian_id': 2002,
                    'school_id': 1,
                    'school_class_id': 1,
                    'school_div_id': 1,
                    'class_name': 'Grade 5',
                    'div_name': '5-A',
                    'roll_number': 2,
                    'full_name': 'Rohan Patel',
                  },
                ],
              }),
              200,
            );
          }
          if (request.url.path == '/api/v1/auth/logout') {
            return http.Response(jsonEncode({'logged_out': true}), 200);
          }
          return http.Response('{}', 404);
        }),
      );

      final auth = HttpAuthApi(client);
      final session = await auth.signIn(
        identifier: 'guardian.meera@aya.example.test',
        password: 'secret',
      );
      expect(session.activeContext.studentId, 1001);
      expect(session.activeSchoolName, 'Aya Demo Academy');
      expect(session.activeStudentName, 'Asha Patel');
      expect(session.linkedChildren, hasLength(2));
      expect(session.linkedChildren.first.divName, '5-A');
      expect(session.linkedChildren.first.rollNumber, 1);

      final switched = await auth.switchContext(
        schoolId: 1,
        role: AyaRole.guardian,
        studentId: 1002,
      );
      expect(switched.activeContext.studentId, 1002);
      expect(switched.activeStudentName, 'Rohan Patel');

      await auth.signOut();
      expect(auth.currentSession, isNull);
      expect(calls, [
        'POST /api/v1/auth/login',
        'POST /api/v1/context/switch',
        'POST /api/v1/auth/logout',
      ]);
    });

    test('maps 403 user_blocked to AuthFailureReason.userBlocked', () async {
      final client = AyaApiClient(
        baseUrl: 'http://127.0.0.1:8080',
        httpClient: MockClient((_) async {
          return http.Response(
            jsonEncode({
              'error': {
                'code': 'user_blocked',
                'message': 'Account blocked',
                'details': <String, dynamic>{},
              },
            }),
            403,
          );
        }),
      );
      final auth = HttpAuthApi(client);

      await expectLater(
        auth.signIn(identifier: 'blocked@aya.example.test', password: 'x'),
        throwsA(
          isA<AuthFailure>().having(
            (e) => e.reason,
            'reason',
            AuthFailureReason.userBlocked,
          ),
        ),
      );
    });

    test(
      'clears HttpAuthApi cached session when HttpSchoolApi receives 401',
      () async {
        var expiredCallbacks = 0;
        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          onSessionExpired: () => expiredCallbacks += 1,
          httpClient: MockClient((request) async {
            if (request.url.path == '/api/v1/auth/login') {
              return http.Response(
                jsonEncode({
                  'access_token': 'bearer-live-token',
                  'token_type': 'Bearer',
                  'expires_at': '2026-12-21T00:00:00Z',
                  'user': {
                    'user_id': 104,
                    'name': 'Kabir Sharma',
                    'email': 'teacher.kabir@aya.example.test',
                    'phone': '+910000000004',
                    'user_blocked': false,
                  },
                  'active_context': {
                    'school_id': 1,
                    'prime_id': 104,
                    'role': 'teacher',
                    'student_id': null,
                  },
                  'memberships': [
                    {
                      'school_id': 1,
                      'school_name': 'Aya Demo Academy',
                      'prime_id': 104,
                      'roles': ['teacher'],
                      'default_role': 'teacher',
                    },
                  ],
                }),
                200,
              );
            }
            if (request.url.path == '/api/v1/schools/1/classes') {
              return http.Response(
                jsonEncode({
                  'error': {
                    'code': 'session_expired',
                    'message': 'Session expired',
                    'details': <String, dynamic>{},
                  },
                }),
                401,
              );
            }
            return http.Response('{}', 404);
          }),
        );

        final auth = HttpAuthApi(client);
        final school = HttpSchoolApi(client);

        final session = await auth.signIn(
          identifier: 'teacher.kabir@aya.example.test',
          password: 'secret',
        );
        expect(session.activeContext.schoolId, 1);
        expect(auth.currentSession, isNotNull);

        await expectLater(
          school.getClasses(1),
          throwsA(
            isA<ApiException>().having((e) => e.statusCode, 'statusCode', 401),
          ),
        );
        expect(auth.currentSession, isNull);
        expect(await client.readStoredToken(), isNull);
        expect(expiredCallbacks, 1);
      },
    );

    test(
      'supports pairing create, exchange, revoke, and local-only clearLocalSession',
      () async {
        final calls = <String>[];
        final client = AyaApiClient(
          baseUrl: 'https://school.example.edu',
          httpClient: MockClient((request) async {
            calls.add('${request.method} ${request.url.path}');
            if (request.url.path == '/api/v1/auth/pair/create') {
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              expect(body['purpose'], 'onboarding');
              expect(body['target_prime_id'], 103);
              return http.Response(
                jsonEncode({
                  'pairing_id': 42,
                  'pairing_token': 'pair_tok_0123456789abcdef0123456789abcdef',
                  'purpose': 'onboarding',
                  'expires_at': '2026-12-24T12:30:00Z',
                  'server_url': 'https://school.example.edu',
                }),
                201,
              );
            }
            if (request.url.path == '/api/v1/auth/pair/exchange') {
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              final tok = body['pairing_token'] as String?;
              if (tok == 'blocked_tok') {
                return http.Response(
                  jsonEncode({
                    'error': {
                      'code': 'user_blocked',
                      'message': 'Account blocked',
                      'details': {'school_contact': 'office@school.edu'},
                    },
                  }),
                  403,
                );
              }
              if (tok == 'expired_tok') {
                return http.Response(
                  jsonEncode({
                    'error': {
                      'code': 'pairing_token_invalid',
                      'message': 'Pairing code expired or already used.',
                      'details': <String, dynamic>{},
                    },
                  }),
                  401,
                );
              }
              return http.Response(
                jsonEncode({
                  'access_token': 'paired-bearer-xyz',
                  'token_type': 'Bearer',
                  'expires_at': '2026-12-25T00:00:00Z',
                  'user': {
                    'user_id': 103,
                    'name': 'Meera Patel',
                    'email': 'guardian.meera@aya.example.test',
                    'phone': '+910000000003',
                    'user_blocked': false,
                  },
                  'active_context': {
                    'school_id': 1,
                    'prime_id': 103,
                    'role': 'guardian',
                    'student_id': 1002,
                  },
                  'memberships': [
                    {
                      'school_id': 1,
                      'school_name': 'Aya Demo Academy',
                      'prime_id': 103,
                      'roles': ['guardian'],
                      'default_role': 'guardian',
                    },
                  ],
                  'linked_children': [
                    {
                      'student_id': 1002,
                      'guardian_id': 2002,
                      'school_id': 1,
                      'school_class_id': 1,
                      'school_div_id': 1,
                      'class_name': 'Grade 5',
                      'div_name': '5-A',
                      'roll_number': 2,
                      'full_name': 'Rohan Patel',
                    },
                  ],
                }),
                200,
              );
            }
            if (request.url.path == '/api/v1/auth/pair/42/revoke') {
              return http.Response(
                jsonEncode({'pairing_id': 42, 'revoked': true}),
                200,
              );
            }
            return http.Response('{}', 404);
          }),
        );

        final auth = HttpAuthApi(client);
        final session = await auth.exchangePairingToken(
          pairingToken: 'pair_tok_0123456789abcdef0123456789abcdef',
        );
        expect(session.activeContext.studentId, 1002);
        expect(await client.readStoredToken(), 'paired-bearer-xyz');

        final created = await auth.createPairingToken(
          purpose: 'onboarding',
          targetPrimeId: 103,
        );
        expect(created.pairingId, 42);
        expect(created.purpose, 'onboarding');
        expect(created.serverUrl, 'https://school.example.edu');

        await auth.revokePairingToken(pairingId: 42);

        // clearLocalSession wipes local state without making any logout call.
        await auth.clearLocalSession();
        expect(auth.currentSession, isNull);
        expect(await client.readStoredToken(), isNull);
        expect(calls, [
          'POST /api/v1/auth/pair/exchange',
          'POST /api/v1/auth/pair/create',
          'POST /api/v1/auth/pair/42/revoke',
        ]);

        // Verify error mapping on exchange failures.
        await expectLater(
          auth.exchangePairingToken(pairingToken: 'expired_tok'),
          throwsA(
            isA<AuthFailure>().having(
              (e) => e.reason,
              'reason',
              AuthFailureReason.invalidCredentials,
            ),
          ),
        );
        await expectLater(
          auth.exchangePairingToken(pairingToken: 'blocked_tok'),
          throwsA(
            isA<AuthFailure>()
                .having(
                  (e) => e.reason,
                  'reason',
                  AuthFailureReason.userBlocked,
                )
                .having(
                  (e) => e.schoolContact,
                  'schoolContact',
                  'office@school.edu',
                ),
          ),
        );
      },
    );

    test(
      'MockAuthApi enforces pairing RBAC, single-use replay, and revoke',
      () async {
        final mockAuth = MockAuthApi();
        // Teacher can create self_device token.
        await mockAuth.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final AuthApi asBase = mockAuth;
        final selfPair = await asBase.createPairingToken(
          purpose: 'self_device',
        );
        expect(selfPair, isA<PairingTokenResult>());
        expect(selfPair.pairingToken, isNotEmpty);

        // Principal cannot onboard multi-school user 106 (admin.dev).
        await mockAuth.signIn(
          identifier: MockAuthApi.principalIdentifier,
          password: MockAuthApi.demoPassword,
        );
        await expectLater(
          asBase.createPairingToken(purpose: 'onboarding', targetPrimeId: 106),
          throwsA(
            isA<AuthFailure>().having(
              (e) => e.reason,
              'reason',
              AuthFailureReason.forbiddenContext,
            ),
          ),
        );

        // Principal can onboard single-school teacher 104, and exchange is single-use.
        final onboard = await asBase.createPairingToken(
          purpose: 'onboarding',
          targetPrimeId: 104,
        );
        await mockAuth.signOut();

        final exchanged = await asBase.exchangePairingToken(
          pairingToken: onboard.pairingToken,
        );
        expect(exchanged.user.userId, 104);
        expect(exchanged.activeContext.schoolId, 1);

        // Second replay fails.
        await expectLater(
          asBase.exchangePairingToken(pairingToken: onboard.pairingToken),
          throwsA(
            isA<AuthFailure>().having(
              (e) => e.reason,
              'reason',
              AuthFailureReason.invalidCredentials,
            ),
          ),
        );

        // Revoked token cannot be exchanged.
        final revocable = await asBase.createPairingToken(
          purpose: 'self_device',
        );
        await asBase.revokePairingToken(pairingId: revocable.pairingId);
        await expectLater(
          asBase.exchangePairingToken(pairingToken: revocable.pairingToken),
          throwsA(
            isA<AuthFailure>().having(
              (e) => e.reason,
              'reason',
              AuthFailureReason.invalidCredentials,
            ),
          ),
        );
      },
    );

    test(
      'multi-school login with null active_context.role auto-switches cleanly without sessionExpired',
      () async {
        final calls = <String>[];
        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: MockClient((request) async {
            calls.add('${request.method} ${request.url.path}');
            if (request.url.path == '/api/v1/auth/login') {
              return http.Response(
                jsonEncode({
                  'access_token': 'bearer-multi',
                  'token_type': 'Bearer',
                  'expires_at': '2026-12-21T00:00:00Z',
                  'user': {
                    'user_id': 106,
                    'name': 'Dev Mehta',
                    'email': 'admin.dev@aya.example.test',
                    'phone': '+910000000006',
                    'user_blocked': false,
                  },
                  'active_context': {
                    'school_id': null,
                    'prime_id': null,
                    'role': null,
                  },
                  'memberships': [
                    {
                      'school_id': 1,
                      'school_name': 'Aya Demo Academy',
                      'prime_id': 106,
                      'roles': ['school_admin', 'teacher'],
                      'default_role': 'school_admin',
                    },
                    {
                      'school_id': 2,
                      'school_name': 'Aya Vidyavihar Campus',
                      'prime_id': 107,
                      'roles': ['school_admin'],
                      'default_role': 'school_admin',
                    },
                  ],
                }),
                200,
              );
            }
            if (request.url.path == '/api/v1/context/switch') {
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              expect(body['school_id'], 1);
              expect(body['role'], 'school_admin');
              return http.Response(
                jsonEncode({
                  'active_context': {
                    'school_id': 1,
                    'prime_id': 106,
                    'role': 'school_admin',
                  },
                }),
                200,
              );
            }
            return http.Response('{}', 404);
          }),
        );

        final api = HttpAuthApi(client);
        final session = await api.signIn(
          identifier: 'admin.dev@aya.example.test',
          password: MockAuthApi.demoPassword,
        );

        expect(calls, [
          'POST /api/v1/auth/login',
          'POST /api/v1/context/switch',
        ]);
        expect(session.activeContext.schoolId, 1);
        expect(session.activeContext.role, AyaRole.schoolAdmin);
        expect(api.currentSession?.activeContext.role, AyaRole.schoolAdmin);
      },
    );

    test(
      'login with unknown non-empty active_context.role stays fail-closed and skips auto-switch',
      () async {
        final calls = <String>[];
        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: MockClient((request) async {
            calls.add('${request.method} ${request.url.path}');
            if (request.url.path == '/api/v1/auth/login') {
              return http.Response(
                jsonEncode({
                  'access_token': 'bearer-unknown',
                  'token_type': 'Bearer',
                  'expires_at': '2026-12-21T00:00:00Z',
                  'user': {
                    'user_id': 106,
                    'name': 'Dev Mehta',
                    'email': 'admin.dev@aya.example.test',
                    'user_blocked': false,
                  },
                  'active_context': {
                    'school_id': 1,
                    'prime_id': 106,
                    'role': 'unrecognized_future_role',
                  },
                  'memberships': [
                    {
                      'school_id': 1,
                      'school_name': 'Aya Demo Academy',
                      'prime_id': 106,
                      'roles': ['school_admin'],
                      'default_role': 'school_admin',
                    },
                  ],
                }),
                200,
              );
            }
            return http.Response('{}', 404);
          }),
        );

        final api = HttpAuthApi(client);
        final session = await api.signIn(
          identifier: 'admin.dev@aya.example.test',
          password: MockAuthApi.demoPassword,
        );

        expect(calls, ['POST /api/v1/auth/login']);
        expect(session.activeContext.role, AyaRole.unknown);
      },
    );
  });
}
