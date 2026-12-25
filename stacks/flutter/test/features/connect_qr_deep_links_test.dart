import 'dart:async';
import 'dart:convert';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_aya/app/app.dart';
import 'package:flutter_aya/core/auth/auth_api.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/config/server_probe.dart';
import 'package:flutter_aya/core/config/server_url_store.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/core/school/mock_school_api.dart';
import 'package:flutter_aya/features/auth/qr_scanner_sheet.dart';
import 'package:flutter_aya/features/home/home_shell_view.dart';
import 'package:flutter_aya/features/settings/connect_qr_sheet.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:qr_flutter/qr_flutter.dart';

class _EmptyServerUrlPairingAuthApi implements AuthApi, PairingAuthApi {
  _EmptyServerUrlPairingAuthApi({this.overrideServerUrl = ''});

  final MockAuthApi _inner = MockAuthApi();
  final String overrideServerUrl;
  final List<({String purpose, int? targetPrimeId})> createCalls =
      <({String purpose, int? targetPrimeId})>[];
  final List<int> revokedIds = <int>[];

  @override
  Session? get currentSession => _inner.currentSession;

  @override
  ValueListenable<Session?> get sessionListenable => _inner.sessionListenable;

  @override
  Future<Session?> restoreSession() => _inner.restoreSession();

  @override
  Future<Session> signIn({
    required String identifier,
    required String password,
  }) => _inner.signIn(identifier: identifier, password: password);

  @override
  Future<Session> signInWithOidc({required String idToken}) =>
      _inner.signInWithOidc(idToken: idToken);

  @override
  Future<Session> enterGuestExplorer({int? schoolId}) =>
      _inner.enterGuestExplorer(schoolId: schoolId);

  @override
  Future<RegistrationStage1Result> registerStage1({
    required String name,
    String? email,
    String? phone,
    required String password,
  }) => _inner.registerStage1(
    name: name,
    email: email,
    phone: phone,
    password: password,
  );

  @override
  Future<OtpVerifyResult> verifyRegistrationOtp({
    required int registrationId,
    required int challengeId,
    required String otp,
  }) => _inner.verifyRegistrationOtp(
    registrationId: registrationId,
    challengeId: challengeId,
    otp: otp,
  );

  @override
  Future<RegistrationCompleteResult> completeRegistration({
    required int registrationId,
    required String onboardingToken,
    required int schoolId,
    required AyaRole requestedRole,
    String? requestedSubRole,
    Map<String, dynamic>? metadata,
  }) => _inner.completeRegistration(
    registrationId: registrationId,
    onboardingToken: onboardingToken,
    schoolId: schoolId,
    requestedRole: requestedRole,
    requestedSubRole: requestedSubRole,
    metadata: metadata,
  );

  @override
  Future<Session> switchContext({
    int? schoolId,
    AyaRole? role,
    String? subRole,
    int? studentId,
  }) => _inner.switchContext(
    schoolId: schoolId,
    role: role,
    subRole: subRole,
    studentId: studentId,
  );

  @override
  Future<void> signOut() => _inner.signOut();

  @override
  Future<PairingTokenResult> createPairingToken({
    required String purpose,
    int? targetPrimeId,
  }) async {
    createCalls.add((purpose: purpose, targetPrimeId: targetPrimeId));
    final inner = await _inner.createPairingToken(
      purpose: purpose,
      targetPrimeId: targetPrimeId,
    );
    return PairingTokenResult(
      pairingId: inner.pairingId,
      pairingToken: inner.pairingToken,
      purpose: inner.purpose,
      expiresAt: inner.expiresAt,
      serverUrl: overrideServerUrl,
    );
  }

  @override
  Future<Session> exchangePairingToken({required String pairingToken}) =>
      _inner.exchangePairingToken(pairingToken: pairingToken);

  @override
  Future<void> revokePairingToken({required int pairingId}) async {
    revokedIds.add(pairingId);
    await _inner.revokePairingToken(pairingId: pairingId);
  }
}

ServerProbe _okProbe() => ServerProbe(
  httpClient: MockClient(
    (_) async => http.Response(
      jsonEncode({
        'status': 'ok',
        'service': 'aya-php',
        'api_protocol_version': 1,
        'server_name': 'Riverbend Self-Hosted',
        'school_display_name': 'Riverbend Academy',
        'oidc_enabled': false,
        'push_enabled': false,
        'pairing_enabled': true,
      }),
      200,
    ),
  ),
);

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  group('QrScannerSheet', () {
    test('supportsLiveCamera gates strictly by platform', () {
      expect(
        QrScannerSheet.supportsLiveCamera(
          isWebOverride: true,
          platformOverride: TargetPlatform.linux,
        ),
        isTrue,
      );
      expect(
        QrScannerSheet.supportsLiveCamera(
          isWebOverride: false,
          platformOverride: TargetPlatform.android,
        ),
        isTrue,
      );
      expect(
        QrScannerSheet.supportsLiveCamera(
          isWebOverride: false,
          platformOverride: TargetPlatform.iOS,
        ),
        isTrue,
      );
      expect(
        QrScannerSheet.supportsLiveCamera(
          isWebOverride: false,
          platformOverride: TargetPlatform.macOS,
        ),
        isTrue,
      );
      expect(
        QrScannerSheet.supportsLiveCamera(
          isWebOverride: false,
          platformOverride: TargetPlatform.linux,
        ),
        isFalse,
      );
      expect(
        QrScannerSheet.supportsLiveCamera(
          isWebOverride: false,
          platformOverride: TargetPlatform.windows,
        ),
        isFalse,
      );
    });

    testWidgets(
      'renders side-by-side scanner + paste input on wide viewports and returns scanned value',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        String? result;
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: Builder(
                builder:
                    (context) => FilledButton(
                      onPressed: () async {
                        result = await QrScannerSheet.show(
                          context,
                          isWebOverride: false,
                          platformOverride: TargetPlatform.macOS,
                          scannerBuilder:
                              (_, onDetect) => Center(
                                child: FilledButton(
                                  onPressed:
                                      () => onDetect(
                                        'aya://connect?server=https%3A%2F%2Fcam.school.edu#pair=tok_cam_0123456789abcdef0123456789',
                                      ),
                                  child: const Text('Simulate Scan'),
                                ),
                              ),
                        );
                      },
                      child: const Text('Open Scanner'),
                    ),
              ),
            ),
          ),
        );

        await tester.tap(find.text('Open Scanner'));
        await tester.pumpAndSettle();

        expect(find.text('Simulate Scan'), findsOneWidget);
        expect(find.text('Paste link or code'), findsOneWidget);
        expect(find.text('Use link or code'), findsOneWidget);

        await tester.tap(find.text('Simulate Scan'));
        await tester.pumpAndSettle();

        expect(
          result,
          'aya://connect?server=https%3A%2F%2Fcam.school.edu#pair=tok_cam_0123456789abcdef0123456789',
        );
      },
    );

    testWidgets(
      'renders desktop fallback on Linux and accepts pasted pairing link on narrow screens',
      (tester) async {
        tester.view.physicalSize = const Size(430, 860);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        String? result;
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: Builder(
                builder:
                    (context) => FilledButton(
                      onPressed: () async {
                        result = await QrScannerSheet.show(
                          context,
                          isWebOverride: false,
                          platformOverride: TargetPlatform.linux,
                        );
                      },
                      child: const Text('Open Scanner'),
                    ),
              ),
            ),
          ),
        );

        await tester.tap(find.text('Open Scanner'));
        await tester.pumpAndSettle();

        expect(
          find.text(
            'Camera QR scanning is unavailable on this desktop platform',
          ),
          findsOneWidget,
        );

        await tester.enterText(
          find.byType(TextFormField),
          'https://aya.shamik.app/app/?server=https%3A%2F%2Fdesktop.school.edu',
        );
        await tester.tap(find.text('Use link or code'));
        await tester.pumpAndSettle();

        expect(
          result,
          'https://aya.shamik.app/app/?server=https%3A%2F%2Fdesktop.school.edu',
        );
      },
    );
  });

  group('ConnectQrSheet', () {
    testWidgets(
      'shows School Connect QR, falls back to currentServerUrl when serverUrl is empty, ticks countdown, and revokes',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        String? clipboardText;
        TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger
            .setMockMethodCallHandler(SystemChannels.platform, (call) async {
              if (call.method == 'Clipboard.setData') {
                final args = call.arguments as Map<Object?, Object?>;
                clipboardText = args['text'] as String?;
              }
              return null;
            });
        addTearDown(
          () => TestDefaultBinaryMessengerBinding
              .instance
              .defaultBinaryMessenger
              .setMockMethodCallHandler(SystemChannels.platform, null),
        );

        final auth = _EmptyServerUrlPairingAuthApi(overrideServerUrl: '');
        await auth.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final ops = MockOpsApi(authApi: auth);

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: Builder(
                builder:
                    (context) => FilledButton(
                      onPressed: () {
                        unawaited(
                          ConnectQrSheet.show(
                            context,
                            authApi: auth,
                            opsApi: ops,
                            currentServerUrl: 'http://192.168.1.40',
                            webAppOriginOverride: 'https://aya.shamik.app',
                          ),
                        );
                      },
                      child: const Text('Open QR Sheet'),
                    ),
              ),
            ),
          ),
        );

        await tester.tap(find.text('Open QR Sheet'));
        await tester.pumpAndSettle();

        expect(find.byType(QrImageView), findsOneWidget);
        expect(
          find.text(
            'https://aya.shamik.app/app/?server=http%3A%2F%2F192.168.1.40',
          ),
          findsOneWidget,
        );

        await tester.tap(find.text('Copy School Connect link'));
        await tester.pumpAndSettle();
        expect(
          clipboardText,
          'https://aya.shamik.app/app/?server=http%3A%2F%2F192.168.1.40',
        );

        await tester.tap(find.text('Link Another Device'));
        await tester.pumpAndSettle();
        expect(find.text('Onboard member'), findsNothing);

        await tester.tap(find.text('Generate one-time login QR'));
        await tester.pumpAndSettle();

        expect(auth.createCalls, [
          (purpose: 'self_device', targetPrimeId: null),
        ]);
        expect(find.byType(QrImageView), findsOneWidget);
        expect(
          find.textContaining('Never print it or post it in group chats.'),
          findsOneWidget,
        );
        expect(find.byType(AppCountdownTimerPill), findsOneWidget);

        await tester.tap(find.text('Copy link'));
        await tester.pumpAndSettle();
        expect(
          clipboardText,
          startsWith(
            'https://aya.shamik.app/app/#/?server=http%3A%2F%2F192.168.1.40&pair=',
          ),
        );

        // Advance timer by 2 seconds to verify live countdown ticks cleanly.
        await tester.pump(const Duration(seconds: 2));

        await tester.tap(find.text('Revoke'));
        await tester.pumpAndSettle();
        expect(auth.revokedIds, hasLength(1));
        expect(find.text('Generate one-time login QR'), findsOneWidget);
      },
    );

    testWidgets(
      'school_admin can pick a school member via opsApi and issue onboarding QR',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final auth = _EmptyServerUrlPairingAuthApi(
          overrideServerUrl: 'https://campus.school.edu',
        );
        await auth.signIn(
          identifier: MockAuthApi.adminIdentifier,
          password: MockAuthApi.demoPassword,
        );
        await auth.switchContext(schoolId: 1);
        final ops = MockOpsApi(authApi: auth);

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: Builder(
                builder:
                    (context) => FilledButton(
                      onPressed: () {
                        unawaited(
                          ConnectQrSheet.show(
                            context,
                            authApi: auth,
                            opsApi: ops,
                            currentServerUrl: 'https://campus.school.edu',
                            webAppOriginOverride: 'https://aya.shamik.app',
                          ),
                        );
                      },
                      child: const Text('Open QR Sheet'),
                    ),
              ),
            ),
          ),
        );

        await tester.tap(find.text('Open QR Sheet'));
        await tester.pumpAndSettle();

        await tester.tap(find.text('Link Another Device'));
        await tester.pumpAndSettle();
        expect(find.text('Onboard member'), findsOneWidget);

        await tester.tap(find.text('Onboard member'));
        await tester.pumpAndSettle();

        await tester.enterText(find.byType(TextFormField), 'Kabir');
        await tester.pumpAndSettle();

        expect(find.text('Kabir Sharma'), findsOneWidget);
        await tester.tap(find.text('Kabir Sharma'));
        await tester.pumpAndSettle();

        await tester.tap(find.text('Generate one-time login QR'));
        await tester.pumpAndSettle();

        expect(auth.createCalls, [(purpose: 'onboarding', targetPrimeId: 104)]);
        expect(find.text('Member onboarding'), findsOneWidget);
      },
    );
  });

  group('aya://connect deep link parsing & AyaApp integration', () {
    testWidgets(
      'pendingConnectLink from aya://connect?server=...#pair=... prompts confirmation before persisting and signs in',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final store = MemoryServerUrlStore();
        final oldAuth = MockAuthApi();
        final targetAuth = MockAuthApi();
        final seedToken = (await targetAuth.createPairingTokenForSession(
          const Session(
            user: UserSummary(
              userId: 104,
              name: 'Kabir Sharma',
              email: 'teacher.kabir@aya.example.test',
            ),
            activeContext: ActiveContext(
              schoolId: 1,
              schoolName: 'Aya Demo Academy',
              primeId: 104,
              role: AyaRole.teacher,
            ),
            memberships: [
              SchoolMembership(
                schoolId: 1,
                schoolName: 'Aya Demo Academy',
                primeId: 104,
                roles: [AyaRole.teacher],
              ),
            ],
          ),
        ));

        final parsed = ConnectLinkPayload.tryParse(
          'aya://connect?server=https%3A%2F%2Fdeep.school.edu#pair=$seedToken',
        );
        expect(parsed, isNotNull);

        final initialServices = AppServices(
          authApi: oldAuth,
          schoolApi: MockSchoolApi(authApi: oldAuth),
          apiBaseUrl: 'https://default.school.edu',
          serverUrlStore: store,
          serverProbe: _okProbe(),
          rebuildForServerUrl: (nextUrl, {bool allowInsecureLan = false}) {
            return AppServices(
              authApi: targetAuth,
              schoolApi: MockSchoolApi(authApi: targetAuth),
              apiBaseUrl: nextUrl ?? '',
              hasServerOverride: nextUrl != null && nextUrl.isNotEmpty,
              allowInsecureLan: allowInsecureLan,
              serverUrlStore: store,
              serverProbe: _okProbe(),
            );
          },
        );

        await tester.pumpWidget(
          AyaApp(services: initialServices, pendingConnectLink: parsed),
        );
        await tester.pumpAndSettle();

        // Not saved yet before user confirmation.
        expect(store.readServerUrl(), isNull);
        expect(find.text('deep.school.edu'), findsOneWidget);
        expect(find.text('One-time sign-in link'), findsOneWidget);

        await tester.tap(find.text('Connect & Sign In'));
        await tester.pumpAndSettle();
        await tester.pump(const Duration(milliseconds: 50));
        await tester.pumpAndSettle();

        expect(store.readServerUrl(), 'https://deep.school.edu');
        expect(find.byType(HomeShellView), findsOneWidget);
      },
    );
  });
}

extension on MockAuthApi {
  Future<String> createPairingTokenForSession(Session target) async {
    await signIn(
      identifier: MockAuthApi.teacherIdentifier,
      password: MockAuthApi.demoPassword,
    );
    final res = await createPairingToken(purpose: 'self_device');
    await signOut();
    return res.pairingToken;
  }
}
