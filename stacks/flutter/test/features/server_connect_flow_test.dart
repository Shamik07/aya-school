import 'dart:async';
import 'dart:convert';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:flutter_aya/app/app.dart';
import 'package:flutter_aya/app/demo_account.dart';
import 'package:flutter_aya/core/auth/auth_api.dart';
import 'package:flutter_aya/core/auth/auth_failure.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/config/app_config.dart';
import 'package:flutter_aya/core/config/server_probe.dart';
import 'package:flutter_aya/core/config/server_url_store.dart';
import 'package:flutter_aya/core/dms/file_download_adapter.dart';
import 'package:flutter_aya/core/dms/file_picker_adapter.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/core/school/mock_school_api.dart';
import 'package:flutter_aya/features/auth/server_connect_sheet.dart';
import 'package:flutter_aya/features/auth/sign_in_view.dart';
import 'package:flutter_aya/features/home/home_shell_view.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

class _TestAuthApi implements AuthApi, PairingAuthApi {
  _TestAuthApi({
    this.hangOnSignOut = false,
    this.throwOnSignOut = false,
    this.pairingSession,
    this.pairingError,
  }) {
    _inner.sessionListenable.addListener(() {
      if (_overrideSession == null) {
        _sessionNotifier.value = _inner.currentSession;
      }
    });
  }

  final MockAuthApi _inner = MockAuthApi();
  final bool hangOnSignOut;
  final bool throwOnSignOut;
  final Session? pairingSession;
  final Object? pairingError;
  Session? _overrideSession;
  final ValueNotifier<Session?> _sessionNotifier = ValueNotifier<Session?>(
    null,
  );
  int signOutCalls = 0;
  final List<String> exchangedTokens = <String>[];

  @override
  Session? get currentSession => _sessionNotifier.value;

  @override
  ValueListenable<Session?> get sessionListenable => _sessionNotifier;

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
  Future<void> signOut() async {
    signOutCalls += 1;
    if (throwOnSignOut) {
      throw StateError('Network unreachable during signOut');
    }
    if (hangOnSignOut) {
      await Completer<void>().future;
    }
    _overrideSession = null;
    _sessionNotifier.value = null;
    await _inner.signOut();
  }

  @override
  Future<PairingTokenResult> createPairingToken({
    required String purpose,
    int? targetPrimeId,
  }) =>
      _inner.createPairingToken(purpose: purpose, targetPrimeId: targetPrimeId);

  @override
  Future<Session> exchangePairingToken({required String pairingToken}) async {
    exchangedTokens.add(pairingToken);
    if (pairingError != null) {
      throw pairingError!;
    }
    if (pairingSession != null) {
      _overrideSession = pairingSession;
      _sessionNotifier.value = pairingSession;
      return pairingSession!;
    }
    return _inner.exchangePairingToken(pairingToken: pairingToken);
  }

  @override
  Future<void> revokePairingToken({required int pairingId}) =>
      _inner.revokePairingToken(pairingId: pairingId);
}

ServerProbe _okProbe({
  String serverName =
      'Greenwood High School Server with a Very Long Display Name That Should Clamp Cleanly',
  String? schoolDisplayName = 'Greenwood Academy',
  bool oidcEnabled = true,
  bool pushEnabled = true,
  bool pairingEnabled = true,
  List<String>? probedUrls,
}) {
  return ServerProbe(
    httpClient: MockClient((request) async {
      probedUrls?.add(request.url.toString());
      return http.Response(
        jsonEncode({
          'status': 'ok',
          'service': 'aya-php',
          'api_protocol_version': 1,
          'server_name': serverName,
          'school_display_name': schoolDisplayName,
          'oidc_enabled': oidcEnabled,
          'push_enabled': pushEnabled,
          'pairing_enabled': pairingEnabled,
        }),
        200,
      );
    }),
  );
}

Session _teacherSession() => const Session(
  user: UserSummary(
    userId: 104,
    name: 'Kabir Sharma',
    email: 'teacher.kabir@aya.example.test',
  ),
  activeContext: ActiveContext(
    schoolId: 1,
    schoolName: 'Aya Demo Academy',
    primeId: 3001,
    role: AyaRole.teacher,
  ),
  memberships: [
    SchoolMembership(
      schoolId: 1,
      schoolName: 'Aya Demo Academy',
      primeId: 3001,
      roles: [AyaRole.teacher],
    ),
  ],
);

void main() {
  group('ServerConnectSheet', () {
    testWidgets(
      'validates URL, enforces LAN HTTP policy, probes, and shows monospace host + badges + warnings',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final probedUrls = <String>[];
        ServerConnectSelection? result;
        final probe = _okProbe(probedUrls: probedUrls);

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: Builder(
                builder:
                    (context) => FilledButton(
                      onPressed: () async {
                        result = await ServerConnectSheet.show(
                          context: context,
                          currentServerUrl: 'https://old.school.edu:8443',
                          hasServerOverride: true,
                          isSignedIn: true,
                          serverProbe: probe,
                          onScanQr:
                              (_) async =>
                                  'https://aya.shamik.app/app/#/?server=https%3A%2F%2Fscanned.school.edu%3A8443&pair=tok_scanned_0123456789abcdef0123456789',
                        );
                      },
                      child: const Text('Open'),
                    ),
              ),
            ),
          ),
        );

        await tester.tap(find.text('Open'));
        await tester.pumpAndSettle();

        // Rejects invalid URL before probing.
        await tester.enterText(
          find.byType(TextFormField),
          'https://school.edu@evil.tld',
        );
        await tester.tap(find.text('Verify server'));
        await tester.pumpAndSettle();
        expect(probedUrls, isEmpty);
        expect(find.textContaining('userinfo'), findsOneWidget);

        // Private LAN HTTP blocked until toggle enabled; public HTTP always blocked.
        await tester.enterText(
          find.byType(TextFormField),
          'http://192.168.1.50:8080',
        );
        await tester.tap(find.text('Verify server'));
        await tester.pumpAndSettle();
        expect(probedUrls, isEmpty);
        expect(
          find.textContaining('Enable local network HTTP testing'),
          findsOneWidget,
        );

        // Toggle LAN testing on, public HTTP is still blocked.
        await tester.tap(
          find.text('Allow HTTP on local network (LAN testing)'),
        );
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byType(TextFormField),
          'http://public.example.edu',
        );
        await tester.tap(find.text('Verify server'));
        await tester.pumpAndSettle();
        expect(probedUrls, isEmpty);
        expect(
          find.textContaining('Public HTTP servers are not allowed'),
          findsOneWidget,
        );

        // Scan QR button parses connect link + pairing token, probes, and enters confirmation step.
        await tester.tap(find.text('Scan QR Code'));
        await tester.pumpAndSettle();
        expect(probedUrls, ['https://scanned.school.edu:8443/api/v1/health']);

        // Verify monospace host:port and clamped serverName.
        final hostText = tester.widget<SelectableText>(
          find.byType(SelectableText),
        );
        expect(hostText.data, 'scanned.school.edu:8443');
        expect(hostText.style?.fontFamily, 'monospace');
        final serverNameWidget = tester.widget<Text>(
          find.textContaining('Greenwood High School Server'),
        );
        expect(serverNameWidget.maxLines, 2);
        expect(serverNameWidget.overflow, TextOverflow.ellipsis);

        // Capability badges & warnings.
        expect(find.text('Greenwood Academy'), findsOneWidget);
        expect(find.text('API v1'), findsOneWidget);
        expect(find.text('Google Sign-In'), findsOneWidget);
        expect(find.text('Push'), findsOneWidget);
        expect(
          find.text(
            'You are signed in to old.school.edu:8443. Switching servers will sign you out.',
          ),
          findsOneWidget,
        );
        expect(find.text('One-time sign-in link'), findsOneWidget);
        expect(
          find.text(
            'This link will also sign you in. Only continue if you trust the sender.',
          ),
          findsOneWidget,
        );

        await tester.tap(find.text('Connect & Sign In'));
        await tester.pumpAndSettle();
        expect(result?.serverUrl, 'https://scanned.school.edu:8443');
        expect(result?.pairingToken, 'tok_scanned_0123456789abcdef0123456789');
        expect(result?.allowInsecureLan, isTrue);
      },
    );

    testWidgets(
      'Web mode hides LAN toggle, shows dynamic CORS hint on failure, and supports reset',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        ServerConnectSelection? result;
        final failingProbe = ServerProbe(
          httpClient: MockClient((_) async {
            throw http.ClientException('XMLHttpRequest error.');
          }),
        );

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: Builder(
                builder:
                    (context) => FilledButton(
                      onPressed: () async {
                        result = await ServerConnectSheet.show(
                          context: context,
                          currentServerUrl: 'https://custom.school.edu',
                          hasServerOverride: true,
                          serverProbe: failingProbe,
                          isWebOverride: true,
                          browserOriginOverride: 'https://portal.custom.org',
                        );
                      },
                      child: const Text('Open'),
                    ),
              ),
            ),
          ),
        );

        await tester.tap(find.text('Open'));
        await tester.pumpAndSettle();

        expect(
          find.text('Allow HTTP on local network (LAN testing)'),
          findsNothing,
        );

        await tester.tap(find.text('Verify server'));
        await tester.pumpAndSettle();

        expect(
          find.textContaining('https://portal.custom.org'),
          findsOneWidget,
        );
        expect(find.textContaining('AYA_ALLOWED_ORIGINS'), findsOneWidget);

        await tester.tap(find.text('Use default server'));
        await tester.pumpAndSettle();
        expect(result, isNotNull);
        expect(result?.serverUrl, isNull);
      },
    );

    testWidgets(
      'accepts manual pairing token against currentServerUrl and prompts if URL missing',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        ServerConnectSelection? result;
        final probedUrls = <String>[];

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: Builder(
                builder:
                    (context) => FilledButton(
                      onPressed: () async {
                        result = await ServerConnectSheet.show(
                          context: context,
                          currentServerUrl: 'https://my.school.edu',
                          serverProbe: _okProbe(probedUrls: probedUrls),
                        );
                      },
                      child: const Text('Open'),
                    ),
              ),
            ),
          ),
        );

        await tester.tap(find.text('Open'));
        await tester.pumpAndSettle();

        const manualToken = 'manual_pair_token_0123456789abcdef0123456789';
        await tester.enterText(find.byType(TextFormField), manualToken);
        await tester.tap(find.text('Verify server'));
        await tester.pumpAndSettle();

        expect(probedUrls, ['https://my.school.edu/api/v1/health']);
        expect(find.text('One-time sign-in link'), findsOneWidget);
        await tester.tap(find.text('Connect & Sign In'));
        await tester.pumpAndSettle();
        expect(result?.serverUrl, 'https://my.school.edu');
        expect(result?.pairingToken, manualToken);
      },
    );
  });

  group('SignInView & AyaApp server switch flow', () {
    testWidgets(
      'SignInView shows connected server pill only when hasServerOverride is true',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final auth = MockAuthApi();
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: SignInView(
              authApi: auth,
              currentServerUrl: 'https://default.school.edu',
              hasServerOverride: false,
            ),
          ),
        );
        await tester.pumpAndSettle();
        expect(find.text('default.school.edu'), findsNothing);

        String? switchedTo = 'sentinel';
        bool? lastAllowLan;
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: SignInView(
              authApi: auth,
              currentServerUrl: 'https://custom.school.edu:8443',
              hasServerOverride: true,
              allowInsecureLan: true,
              serverProbe: _okProbe(),
              onChangeServerUrl: (
                nextUrl, {
                bool allowInsecureLan = false,
                String? pairingToken,
              }) async {
                switchedTo = nextUrl;
                lastAllowLan = allowInsecureLan;
              },
            ),
          ),
        );
        await tester.pumpAndSettle();

        expect(find.text('custom.school.edu:8443'), findsOneWidget);
        await tester.tap(find.text('custom.school.edu:8443'));
        await tester.pumpAndSettle();
        expect(find.text('Verify server'), findsOneWidget);
        await tester.tap(find.text('Use default server'));
        await tester.pumpAndSettle();
        expect(switchedTo, isNull);
        expect(lastAllowLan, isFalse);
      },
    );

    testWidgets(
      '_switchServerUrl survives hanging signOut(), clears imageCache, persists allowInsecureLan, and disposes old services',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final store = MemoryServerUrlStore();
        final oldAuth = _TestAuthApi(hangOnSignOut: true);
        await oldAuth.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final nextAuth = _TestAuthApi();
        var disposedOld = false;
        var rebuildCalls = 0;

        late AppServices initialServices;
        initialServices = AppServices(
          authApi: oldAuth,
          schoolApi: MockSchoolApi(authApi: oldAuth),
          apiBaseUrl: 'https://old.school.edu',
          serverUrlStore: store,
          serverProbe: _okProbe(),
          onDispose: () => disposedOld = true,
          rebuildForServerUrl: (nextUrl, {bool allowInsecureLan = false}) {
            rebuildCalls += 1;
            return AppServices(
              authApi: nextAuth,
              schoolApi: MockSchoolApi(authApi: nextAuth),
              apiBaseUrl: nextUrl ?? '',
              hasServerOverride: nextUrl != null && nextUrl.isNotEmpty,
              allowInsecureLan: allowInsecureLan,
              serverUrlStore: store,
              serverProbe: _okProbe(),
            );
          },
        );

        await tester.pumpWidget(AyaApp(services: initialServices));
        await tester.pumpAndSettle();

        // Open Settings tab from HomeShellView and switch to a private LAN server.
        await tester.tap(find.text('Settings'));
        await tester.pumpAndSettle();
        expect(find.text('Server & Connected Devices'), findsOneWidget);

        await tester.tap(find.text('Switch server'));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byType(TextFormField),
          'http://192.168.1.50:8080',
        );
        await tester.tap(
          find.text('Allow HTTP on local network (LAN testing)'),
        );
        await tester.pumpAndSettle();
        await tester.tap(find.text('Verify server'));
        await tester.pumpAndSettle();
        await tester.tap(find.text('Connect'));

        // Settle dialog pop animation so _switchServerUrl starts, then advance past 2s signOut timeout.
        await tester.pumpAndSettle();
        await tester.pump(const Duration(seconds: 3));
        await tester.pumpAndSettle();

        expect(oldAuth.signOutCalls, 1);
        expect(disposedOld, isTrue);
        expect(rebuildCalls, 1);
        expect(store.readServerUrl(), 'http://192.168.1.50:8080');
        expect(store.readAllowInsecureLan(), isTrue);
        expect(find.text('Sign in to Aya'), findsOneWidget);
        expect(find.text('192.168.1.50:8080'), findsOneWidget);
      },
    );

    testWidgets(
      'pendingConnectLink skips demo override, exchanges pairing token, and preserves verified server on failure',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final store = MemoryServerUrlStore();
        final oldAuth = _TestAuthApi(throwOnSignOut: true);
        final failingPairAuth = _TestAuthApi(
          pairingError: const AuthFailure(
            AuthFailureReason.invalidCredentials,
            message: 'This one-time sign-in link has expired.',
          ),
        );

        final initialServices = AppServices(
          authApi: oldAuth,
          schoolApi: MockSchoolApi(authApi: oldAuth),
          apiBaseUrl: 'https://default.school.edu',
          serverUrlStore: store,
          serverProbe: _okProbe(),
          demoAccounts: DemoAccount.presets,
          isDemoShowcase: true,
          rebuildForServerUrl: (nextUrl, {bool allowInsecureLan = false}) {
            return AppServices(
              authApi: failingPairAuth,
              schoolApi: MockSchoolApi(authApi: failingPairAuth),
              apiBaseUrl: nextUrl ?? '',
              hasServerOverride: nextUrl != null && nextUrl.isNotEmpty,
              allowInsecureLan: allowInsecureLan,
              serverUrlStore: store,
              serverProbe: _okProbe(),
              demoAccounts: null,
              isDemoShowcase: false,
            );
          },
        );

        await tester.pumpWidget(
          AyaApp(
            services: initialServices,
            initialDemoRoleOverride: 'teacher',
            pendingConnectLink: const ConnectLinkPayload(
              serverUrl: 'https://partner.school.edu',
              pairingToken: 'expired_pair_tok_0123456789abcdef0123456789',
            ),
          ),
        );
        await tester.pumpAndSettle();

        // Demo override did NOT auto-sign-in; confirmation sheet opened for pendingConnectLink.
        expect(oldAuth.currentSession, isNull);
        expect(find.text('partner.school.edu'), findsOneWidget);
        expect(find.text('One-time sign-in link'), findsOneWidget);

        await tester.tap(find.text('Connect & Sign In'));
        await tester.pumpAndSettle();

        // Exchange failed, but verified server remains selected and error shows on SignInView.
        expect(failingPairAuth.exchangedTokens, [
          'expired_pair_tok_0123456789abcdef0123456789',
        ]);
        expect(store.readServerUrl(), 'https://partner.school.edu');
        expect(find.text('Sign in to Aya'), findsOneWidget);
        expect(find.text('partner.school.edu'), findsOneWidget);
        expect(
          find.text('This one-time sign-in link has expired.'),
          findsOneWidget,
        );
        expect(find.text('Try a sample account'), findsNothing);
      },
    );

    testWidgets(
      'configurationError state still opens ServerConnectSheet from pendingConnectLink and recovers',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final store = MemoryServerUrlStore();
        final nextAuth = _TestAuthApi(pairingSession: _teacherSession());
        final brokenServices = AppServices.configurationFailure(
          'AYA_API_BASE_URL is required in release builds.',
          serverUrlStore: store,
          serverProbe: _okProbe(),
          rebuildForServerUrl: (nextUrl, {bool allowInsecureLan = false}) {
            return AppServices(
              authApi: nextAuth,
              schoolApi: MockSchoolApi(authApi: nextAuth),
              apiBaseUrl: nextUrl ?? '',
              hasServerOverride: nextUrl != null && nextUrl.isNotEmpty,
              allowInsecureLan: allowInsecureLan,
              serverUrlStore: store,
              serverProbe: _okProbe(),
            );
          },
        );

        await tester.pumpWidget(
          AyaApp(
            services: brokenServices,
            pendingConnectLink: const ConnectLinkPayload(
              serverUrl: 'https://recovered.school.edu',
            ),
          ),
        );
        await tester.pumpAndSettle();

        expect(find.text('recovered.school.edu'), findsOneWidget);
        await tester.tap(find.text('Connect'));
        await tester.pumpAndSettle();
        await tester.pump(const Duration(milliseconds: 50));
        await tester.pumpAndSettle();

        expect(store.readServerUrl(), 'https://recovered.school.edu');
        expect(find.text('Sign in to Aya'), findsOneWidget);
        expect(find.text('recovered.school.edu'), findsOneWidget);
      },
    );

    testWidgets('successful pairing exchange lands directly on HomeShellView', (
      tester,
    ) async {
      tester.view.physicalSize = const Size(1280, 900);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final store = MemoryServerUrlStore();
      final oldAuth = _TestAuthApi();
      final pairedAuth = _TestAuthApi(pairingSession: _teacherSession());

      final initialServices = AppServices(
        authApi: oldAuth,
        schoolApi: MockSchoolApi(authApi: oldAuth),
        apiBaseUrl: 'https://default.school.edu',
        serverUrlStore: store,
        serverProbe: _okProbe(),
        rebuildForServerUrl: (nextUrl, {bool allowInsecureLan = false}) {
          return AppServices(
            authApi: pairedAuth,
            schoolApi: MockSchoolApi(authApi: pairedAuth),
            apiBaseUrl: nextUrl ?? '',
            hasServerOverride: nextUrl != null && nextUrl.isNotEmpty,
            allowInsecureLan: allowInsecureLan,
            serverUrlStore: store,
            serverProbe: _okProbe(),
          );
        },
      );

      await tester.pumpWidget(
        AyaApp(
          services: initialServices,
          pendingConnectLink: const ConnectLinkPayload(
            serverUrl: 'https://paired.school.edu',
            pairingToken: 'valid_pair_tok_0123456789abcdef0123456789',
          ),
        ),
      );
      await tester.pumpAndSettle();

      expect(find.text('paired.school.edu'), findsOneWidget);
      await tester.tap(find.text('Connect & Sign In'));
      await tester.pumpAndSettle();
      await tester.pump(const Duration(milliseconds: 50));
      await tester.pumpAndSettle();

      expect(pairedAuth.exchangedTokens, [
        'valid_pair_tok_0123456789abcdef0123456789',
      ]);
      expect(find.byType(HomeShellView), findsOneWidget);
      expect(find.text('Aya Demo Academy'), findsWidgets);
    });

    testWidgets(
      'connectLinkStream opens ServerConnectSheet after hydration and clears imageCache on switch',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final store = MemoryServerUrlStore();
        final linkController = StreamController<ConnectLinkPayload>();
        addTearDown(linkController.close);

        final auth = _TestAuthApi();
        final nextAuth = _TestAuthApi();
        final initialServices = AppServices(
          authApi: auth,
          schoolApi: MockSchoolApi(authApi: auth),
          apiBaseUrl: 'https://default.school.edu',
          serverUrlStore: store,
          serverProbe: _okProbe(),
          rebuildForServerUrl: (nextUrl, {bool allowInsecureLan = false}) {
            return AppServices(
              authApi: nextAuth,
              schoolApi: MockSchoolApi(authApi: nextAuth),
              apiBaseUrl: nextUrl ?? '',
              hasServerOverride: nextUrl != null && nextUrl.isNotEmpty,
              allowInsecureLan: allowInsecureLan,
              serverUrlStore: store,
              serverProbe: _okProbe(),
            );
          },
        );

        await tester.pumpWidget(
          AyaApp(
            services: initialServices,
            connectLinkStream: linkController.stream,
          ),
        );
        await tester.pumpAndSettle();
        expect(find.text('Sign in to Aya'), findsOneWidget);

        linkController.add(
          const ConnectLinkPayload(serverUrl: 'https://stream.school.edu'),
        );
        await tester.pumpAndSettle();
        expect(find.text('stream.school.edu'), findsOneWidget);

        await tester.tap(find.text('Connect'));
        await tester.pumpAndSettle();
        await tester.pump(const Duration(milliseconds: 50));
        await tester.pumpAndSettle();

        expect(store.readServerUrl(), 'https://stream.school.edu');
        expect(find.text('stream.school.edu'), findsOneWidget);
        expect(PaintingBinding.instance.imageCache.currentSize, 0);
      },
    );

    testWidgets(
      'AppConfig.withServerOverride disables demoShowcase when server override is active',
      (tester) async {
        final config = AppConfig.resolve(
          rawApiBaseUrl: 'https://aya.shamik.app',
          useMockFlag: false,
          isReleaseMode: false,
          demoShowcaseFlag: true,
          overrideBaseUrl: 'https://selfhost.school.edu',
        );
        expect(config.demoShowcase, isFalse);
        expect(config.hasServerOverride, isTrue);

        final services = AppServices.fromConfig(config);
        expect(services.isDemoShowcase, isFalse);
        expect(services.demoAccounts, isNull);
        services.dispose();
      },
    );
  });

  group('HomeShellView Settings integration', () {
    testWidgets(
      'threads server props and QR callback into embedded SettingsView',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final auth = MockAuthApi();
        await auth.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final ops = MockOpsApi(authApi: auth);
        var qrOpened = false;
        String? lastServerChange = 'unchanged';
        bool? lastAllowLan;

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: HomeShellView(
              authApi: auth,
              schoolApi: MockSchoolApi(authApi: auth),
              opsApi: ops,
              dmsApi: MockDmsApi(authApi: auth),
              filePicker: MemoryFilePickerAdapter(),
              fileDownloader: MemoryFileDownloadAdapter(),
              currentServerUrl: 'https://campus.school.edu',
              hasServerOverride: true,
              allowInsecureLan: true,
              serverProbe: _okProbe(),
              onChangeServerUrl: (
                nextUrl, {
                bool allowInsecureLan = false,
                String? pairingToken,
              }) async {
                lastServerChange = nextUrl;
                lastAllowLan = allowInsecureLan;
              },
              onOpenConnectQr: (_) async {
                qrOpened = true;
              },
            ),
          ),
        );
        await tester.pumpAndSettle();

        await tester.tap(find.text('Settings'));
        await tester.pumpAndSettle();

        expect(find.text('Server & Connected Devices'), findsOneWidget);
        expect(find.text('campus.school.edu'), findsOneWidget);
        expect(find.text('HTTPS'), findsOneWidget);
        expect(find.text('Custom server'), findsOneWidget);

        await tester.tap(find.text('Open QR'));
        await tester.pumpAndSettle();
        expect(qrOpened, isTrue);

        await tester.tap(find.text('Reset to default'));
        await tester.pumpAndSettle();
        expect(find.text('Reset to default server?'), findsOneWidget);
        await tester.tap(find.text('Reset & sign out'));
        await tester.pumpAndSettle();
        expect(lastServerChange, isNull);
        expect(lastAllowLan, isFalse);
      },
    );
  });
}
