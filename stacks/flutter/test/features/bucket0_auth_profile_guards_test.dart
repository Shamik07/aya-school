import 'dart:async';
import 'dart:convert';
import 'dart:io';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

import 'package:flutter_aya/app/app.dart';
import 'package:flutter_aya/app/demo_account.dart';
import 'package:flutter_aya/app/routes.dart';
import 'package:flutter_aya/core/api/api_exception.dart';
import 'package:flutter_aya/core/api/aya_api_client.dart';
import 'package:flutter_aya/core/api/aya_system_status.dart';
import 'package:flutter_aya/core/auth/auth_api.dart';
import 'package:flutter_aya/core/auth/auth_failure.dart';
import 'package:flutter_aya/core/auth/http_auth_api.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/dms/file_picker_adapter.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/core/ops/ops_api.dart';
import 'package:flutter_aya/core/ops/ops_models.dart';
import 'package:flutter_aya/core/profile/mock_profile_api.dart';
import 'package:flutter_aya/core/school/mock_school_api.dart';
import 'package:flutter_aya/features/auth/registration_flow_view.dart';
import 'package:flutter_aya/features/auth/registration_flow_view_model.dart';
import 'package:flutter_aya/features/auth/sign_in_view.dart';
import 'package:flutter_aya/features/onboarding/onboarding_carousel_view.dart';
import 'package:flutter_aya/features/profile/self_profile_view.dart';
import 'package:flutter_aya/features/profile/user_profile_view.dart';
import 'package:flutter_aya/features/settings/settings_view.dart';

void main() {
  group('Bucket 0 Auth, Onboarding, Settings, Profile & System Guards', () {
    testWidgets(
      'SignInView: wide split-card & compact card, hides Google in showcase, opens sample picker, handles blocked user, links to onboarding',
      (tester) async {
        // Wide split-card (>= 760px) in demo showcase mode
        tester.view.physicalSize = const Size(1280, 800);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final authApi = MockAuthApi();
        final blockedAuthApi = _BlockedMockAuthApi(authApi);
        final services = AppServices(
          authApi: blockedAuthApi,
          schoolApi: MockSchoolApi(authApi: blockedAuthApi),
          demoAccounts: DemoAccount.presets,
          isDemoShowcase: true,
        );

        await tester.pumpWidget(AyaApp(services: services));
        await tester.pumpAndSettle();

        // Split card renders branding + single Try a sample account pill; no dead Google dialog
        expect(find.text('TEACH. LEARN. MANAGE.'), findsOneWidget);
        expect(
          find.text('One calm place for every school day.'),
          findsOneWidget,
        );
        expect(find.text('Try a sample account'), findsOneWidget);
        expect(find.text('Continue with Google'), findsNothing);
        expect(find.text('Teacher (Kabir)'), findsNothing);

        // Password eye toggle switches obscureText on password field
        final pwFieldBefore = tester.widget<TextField>(
          find.descendant(
            of: find.widgetWithText(TextFormField, 'Password'),
            matching: find.byType(TextField),
          ),
        );
        expect(pwFieldBefore.obscureText, isTrue);
        await tester.tap(find.byTooltip('Show password'));
        await tester.pumpAndSettle();
        final pwFieldAfter = tester.widget<TextField>(
          find.descendant(
            of: find.widgetWithText(TextFormField, 'Password'),
            matching: find.byType(TextField),
          ),
        );
        expect(pwFieldAfter.obscureText, isFalse);

        // Sample picker opens and lists plain-English role badges
        await tester.tap(find.text('Try a sample account'));
        await tester.pumpAndSettle();
        expect(find.text('Educator'), findsWidgets);
        expect(find.text('Young Kids'), findsOneWidget);
        Navigator.of(tester.element(find.text('Educator').first)).pop();
        await tester.pumpAndSettle();

        // Blocked account error renders AyaSystemGuardCard(blocked) with school contact
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Email or phone'),
          'blocked@aya.example.test',
        );
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Password'),
          'AyaDemo!2026',
        );
        await tester.tap(find.text('Sign in'));
        await tester.pumpAndSettle();
        expect(find.byType(AyaSystemGuardCard), findsOneWidget);
        expect(find.text('Account Access Paused'), findsOneWidget);
        expect(find.textContaining('registrar@ayademo.edu'), findsOneWidget);
        await tester.tap(find.text('Try Another Account'));
        await tester.pumpAndSettle();
        expect(find.byType(AyaSystemGuardCard), findsNothing);

        // Onboarding link opens 3-slide OnboardingCarouselView
        final seeHowBtn = find.text('See how Aya works');
        await tester.ensureVisible(seeHowBtn);
        await tester.tap(seeHowBtn);
        await tester.pumpAndSettle();
        expect(find.byType(OnboardingCarouselView), findsOneWidget);
        expect(find.text('Teach.'), findsOneWidget);
        await tester.tap(find.text('Next'));
        await tester.pumpAndSettle();
        expect(find.text('Learn.'), findsOneWidget);
        await tester.tap(find.text('Next'));
        await tester.pumpAndSettle();
        expect(find.text('Play & Grow.'), findsOneWidget);
        await tester.tap(find.text('Next'));
        await tester.pumpAndSettle();
        expect(find.text('Stay in Sync.'), findsOneWidget);
        await tester.tap(find.text('Next'));
        await tester.pumpAndSettle();
        expect(find.text('Manage.'), findsOneWidget);
        await tester.tap(find.text('Get started'));
        await tester.pumpAndSettle();
        expect(find.byType(SignInView), findsOneWidget);

        // Compact single card (< 360px stacked Browse as Guest / Register)
        tester.view.physicalSize = const Size(340, 800);
        await tester.pumpAndSettle();
        expect(find.text('TEACH. LEARN. MANAGE.'), findsNothing);
        expect(find.text('Browse as Guest'), findsOneWidget);
        expect(find.text('Register'), findsOneWidget);
        expect(tester.takeException(), isNull);
      },
    );

    testWidgets(
      'RegistrationFlowView: eye toggle, Edit email or phone back step, 30s OTP resend, and school error retry',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final authApi = MockAuthApi();
        final flakyOpsApi = _FlakySchoolsOpsApi(MockOpsApi(authApi: authApi));

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: RegistrationFlowView(authApi: authApi, opsApi: flakyOpsApi),
          ),
        );
        await tester.pumpAndSettle();

        // Step 1: password eye toggle
        final pwBefore = tester.widget<TextField>(
          find.descendant(
            of: find.widgetWithText(TextFormField, 'Create Password'),
            matching: find.byType(TextField),
          ),
        );
        expect(pwBefore.obscureText, isTrue);
        await tester.tap(find.byTooltip('Show password'));
        await tester.pumpAndSettle();
        final pwAfter = tester.widget<TextField>(
          find.descendant(
            of: find.widgetWithText(TextFormField, 'Create Password'),
            matching: find.byType(TextField),
          ),
        );
        expect(pwAfter.obscureText, isFalse);

        await tester.enterText(
          find.widgetWithText(TextFormField, 'Full Name'),
          'Aarav Mehta',
        );
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Email or Phone'),
          'aarav.typo@aya.example.test',
        );
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Create Password'),
          'AyaDemo!2026',
        );
        await tester.tap(find.text('Send 6-Digit OTP'));
        await tester.pump();
        await tester.pump();

        // Step 2: Verify copy, Edit email or phone, and 30s resend countdown
        expect(
          find.textContaining('Verify your phone or email'),
          findsOneWidget,
        );
        expect(find.text('Edit email or phone'), findsOneWidget);
        expect(find.text('Resend code (30s)'), findsOneWidget);

        // Edit email or phone returns to Step 1 preserving values & updates registration in place
        await tester.tap(find.text('Edit email or phone'));
        await tester.pumpAndSettle();
        expect(find.text('Stage 1 of 4 • Account Details'), findsOneWidget);
        expect(
          tester
              .widget<TextFormField>(
                find.widgetWithText(TextFormField, 'Email or Phone'),
              )
              .controller!
              .text,
          'aarav.typo@aya.example.test',
        );
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Email or Phone'),
          'aarav.mehta@aya.example.test',
        );
        await tester.tap(find.text('Send 6-Digit OTP'));
        await tester.pump();
        await tester.pump();
        expect(
          find.textContaining('aarav.mehta@aya.example.test'),
          findsOneWidget,
        );
        expect(authApi.registrationRecords.length, 2); // 901 seed + 1 updated

        // Wait out 30s countdown and resend OTP
        for (var i = 0; i < 32; i++) {
          await tester.pump(const Duration(seconds: 1));
        }
        await tester.pumpAndSettle();
        expect(find.text('Resend code'), findsOneWidget);
        await tester.tap(find.text('Resend code'));
        await tester.pump();
        await tester.pump();
        expect(find.text('Resend code (30s)'), findsOneWidget);

        // Advance to Step 3 and verify school load error -> Retry -> real schools rendered
        await tester.enterText(
          find.widgetWithText(TextFormField, '6-Digit OTP'),
          MockAuthApi.syntheticOtp,
        );
        await tester.tap(find.text('Verify OTP'));
        await tester.pumpAndSettle();

        expect(find.text('Schools unavailable'), findsOneWidget);
        await tester.tap(find.text('Try again'));
        await tester.pumpAndSettle();
        expect(find.textContaining('Aya Demo Academy'), findsOneWidget);

        // HttpAuthApi preserves registration_id + edit_token across Step 2 -> Edit email -> Step 1 -> Step 2
        final capturedPayloads = <Map<String, dynamic>>[];
        final httpAuth = HttpAuthApi(
          AyaApiClient(
            baseUrl: 'https://aya.example.test',
            httpClient: MockClient((request) async {
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              capturedPayloads.add(body);
              return http.Response(
                jsonEncode({
                  'registration_id': 77,
                  'challenge_id': 88 + capturedPayloads.length,
                  'user_id': 77,
                  'stage': 'account_created',
                  'channel': 'email',
                  'destination': body['email'],
                  'edit_token': 'hmac-edit-token-77',
                }),
                201,
                headers: {'content-type': 'application/json'},
              );
            }),
          ),
        );
        await tester.pumpWidget(
          MaterialApp(
            key: const ValueKey('http-reg-flow-app'),
            theme: AppTheme.light,
            home: RegistrationFlowView(authApi: httpAuth, opsApi: flakyOpsApi),
          ),
        );
        await tester.pumpAndSettle();
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Full Name'),
          'Meera Rao',
        );
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Email or Phone'),
          'meera.typo@aya.example.test',
        );
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Create Password'),
          'AyaDemo!2026',
        );
        await tester.tap(find.text('Send 6-Digit OTP'));
        await tester.pump();
        await tester.pump();
        await tester.tap(find.text('Edit email or phone'));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Email or Phone'),
          'meera.rao@aya.example.test',
        );
        await tester.tap(find.text('Send 6-Digit OTP'));
        await tester.pump();
        await tester.pump();

        expect(capturedPayloads.length, 2);
        expect(capturedPayloads[1]['registration_id'], 77);
        expect(capturedPayloads[1]['edit_token'], 'hmac-edit-token-77');
        expect(capturedPayloads[1]['email'], 'meera.rao@aya.example.test');
      },
    );

    testWidgets(
      'SettingsView: role-scoped title, Profile summary card -> /profile, SegmentedButton theme, and unauthenticated guest skips /settings',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final authApi = MockAuthApi();
        await authApi.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final countingOps = _CountingSettingsOpsApi(
          MockOpsApi(authApi: authApi),
        );
        final profileApi = MockProfileApi(
          authApi: authApi,
          opsApi: countingOps,
        );
        final themeMode = ValueNotifier<ThemeMode>(ThemeMode.system);

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            routes: {
              AppRoutes.profile:
                  (_) =>
                      SelfProfileView(authApi: authApi, profileApi: profileApi),
            },
            home: SettingsView(
              authApi: authApi,
              opsApi: countingOps,
              themeModeNotifier: themeMode,
            ),
          ),
        );
        await tester.pumpAndSettle();

        // Non-admin header is strictly "Settings" + top Profile card links to /profile
        expect(find.text('Settings'), findsWidgets);
        expect(find.text('Settings & Billing'), findsNothing);
        expect(find.text('Edit profile'), findsOneWidget);
        expect(countingOps.settingsCallCount, 1);

        // SegmentedButton<ThemeMode> changes themeModeNotifier
        expect(find.text('Display Theme'), findsOneWidget);
        expect(find.byType(SegmentedButton<ThemeMode>), findsOneWidget);
        await tester.tap(find.text('Dark'));
        await tester.pumpAndSettle();
        expect(themeMode.value, ThemeMode.dark);

        // Who's Who role-ring guide replaces retired accent swatches
        expect(find.text("Who's Who"), findsOneWidget);
        expect(find.text('Avatar ring colors'), findsOneWidget);
        expect(find.text('Active Role Palette'), findsNothing);

        // Edit profile opens SelfProfileView
        await tester.tap(find.text('Edit profile'));
        await tester.pumpAndSettle();
        expect(find.byType(SelfProfileView), findsOneWidget);

        // Unauthenticated client-only guest (userId == 0) skips GET /api/v1/settings
        final anonGuestAuth = _AnonGuestAuthApi(authApi);
        await tester.pumpWidget(
          MaterialApp(
            key: const ValueKey('anon-settings-app'),
            theme: AppTheme.light,
            onGenerateRoute:
                (settings) => MaterialPageRoute<void>(
                  builder: (_) => const Scaffold(body: Text('SignInStub')),
                ),
            home: SettingsView(
              key: const ValueKey('anon-settings'),
              authApi: anonGuestAuth,
              opsApi: countingOps,
              themeModeNotifier: themeMode,
            ),
          ),
        );
        await tester.pumpAndSettle();
        expect(countingOps.settingsCallCount, 1); // unchanged!
        expect(find.text('Sign in to sync your preferences'), findsOneWidget);
        expect(find.text('Edit profile'), findsNothing);
      },
    );

    testWidgets(
      'SelfProfileView & UserProfileView: media crop upload, bio edit, and minor-student privacy guard',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        final authApi = MockAuthApi();
        await authApi.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final opsApi = MockOpsApi(authApi: authApi);
        final profileApi = MockProfileApi(authApi: authApi, opsApi: opsApi);
        final picker = _StubImagePickerAdapter();

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: SelfProfileView(
              authApi: authApi,
              profileApi: profileApi,
              filePicker: picker,
            ),
          ),
        );
        await tester.pumpAndSettle();

        expect(find.text('Kabir Sharma'), findsOneWidget);
        expect(find.text('teacher.kabir@aya.example.test'), findsOneWidget);

        // Upload avatar via inline crop sheet
        await tester.tap(find.text('Add photo'));
        await tester.pumpAndSettle();
        expect(find.text('Crop Profile Photo (1:1)'), findsOneWidget);
        await tester.tap(find.text('Use Photo'));
        await tester.pumpAndSettle();
        final updated = await profileApi.getSelfProfile();
        expect(updated.avatarUrl, startsWith('/api/v1/profile/media/'));
        expect(updated.avatarUrl!.length, lessThan(120));

        // Edit & save bio
        await tester.tap(find.text('Edit profile'));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.widgetWithText(TextFormField, 'Bio & Status'),
          'Science Department Coordinator',
        );
        final saveBtn = find.text('Save');
        await tester.ensureVisible(saveBtn);
        await tester.pumpAndSettle();
        await tester.tap(saveBtn);
        await tester.pumpAndSettle();
        expect(find.text('Science Department Coordinator'), findsOneWidget);

        // UserProfileView: unlinked student viewing minor student hides email/phone/Connect/Message
        await authApi.signIn(
          identifier: MockAuthApi.studentIdentifier,
          password: MockAuthApi.demoPassword,
        );
        await tester.pumpWidget(
          MaterialApp(
            key: const ValueKey('minor-profile-app'),
            theme: AppTheme.light,
            home: UserProfileView(
              authApi: authApi,
              profileApi: profileApi,
              schoolId: 1,
              primeId: 102, // Minor student Rohan Patel
            ),
          ),
        );
        await tester.pumpAndSettle();
        expect(find.text('Rohan Patel'), findsWidgets);
        expect(find.text('Connect'), findsNothing);
        expect(find.text('Message'), findsNothing);
        expect(
          find.text('Student contact details and direct chat are protected.'),
          findsOneWidget,
        );
        expect(find.text('Block'), findsNothing);

        // Viewing a teacher profile shows Connect, Message, Block
        await tester.pumpWidget(
          MaterialApp(
            key: const ValueKey('teacher-profile-app'),
            theme: AppTheme.light,
            home: UserProfileView(
              authApi: authApi,
              profileApi: profileApi,
              schoolId: 1,
              primeId: 1001, // Teacher Kabir
            ),
          ),
        );
        await tester.pumpAndSettle();
        expect(find.text('Connect'), findsOneWidget);
        expect(find.text('Message'), findsOneWidget);
        expect(find.text('Block'), findsOneWidget);
      },
    );

    testWidgets(
      'System Guards: Offline banner + cache wipe, 503 Maintenance, UpdateCheck (mandatory & optional), and 401 Re-auth sheet',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        // 1. AyaApiClient detects SocketException -> offline & 503 -> maintenance
        final status = AyaSystemStatusNotifier(currentBuildNumber: 100);
        var mode = 'offline';
        final mockHttp = MockClient((request) async {
          if (mode == 'offline') {
            throw const SocketException('No internet');
          }
          if (mode == 'maintenance') {
            return http.Response(
              jsonEncode({
                'error': {
                  'code': 'system_maintenance',
                  'message': 'Database migration in progress.',
                  'retry_after': 180,
                },
              }),
              503,
              headers: {
                'content-type': 'application/json',
                'x-aya-maintenance': 'true',
                'retry-after': '180',
              },
            );
          }
          return http.Response(
            jsonEncode({'status': 'ok'}),
            200,
            headers: {'content-type': 'application/json'},
          );
        });
        final apiClient = AyaApiClient(
          baseUrl: 'https://aya.example.test',
          httpClient: mockHttp,
          systemStatus: status,
        );
        await expectLater(
          apiClient.getJson('/api/v1/health', requireAuth: false),
          throwsA(isA<SocketException>()),
        );
        expect(status.isOffline, isTrue);

        mode = 'maintenance';
        await expectLater(
          apiClient.getJson('/api/v1/health', requireAuth: false),
          throwsA(isA<ApiException>()),
        );
        expect(status.isMaintenance, isTrue);
        expect(status.maintenanceMessage, 'Database migration in progress.');
        status.clearMaintenance();

        // 2. AyaApp renders Offline Banner, Optional Update Banner, Mandatory Update Card, Maintenance Card, and 401 Re-auth sheet
        final authApi = MockAuthApi();
        await authApi.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final expiredNotifier = ValueNotifier<int>(0);
        var healthPayload = <String, dynamic>{
          'status': 'ok',
          'min_app_version': 90,
          'current_app_version': 100,
          'maintenance': false,
        };
        status.writeCache(
          AyaSystemStatusNotifier.cacheScopeFor(authApi.currentSession),
          'dashboard',
          {'cached': true},
        );
        final services = AppServices(
          authApi: authApi,
          schoolApi: MockSchoolApi(authApi: authApi),
          systemStatus: status,
          healthFetcher: () async => healthPayload,
          sessionExpiredListenable: expiredNotifier,
        );

        await tester.pumpWidget(AyaApp(services: services));
        await tester.pumpAndSettle();

        // Offline banner shown
        status.markOffline();
        await tester.pumpAndSettle();
        expect(find.byType(AyaOfflineBanner), findsOneWidget);
        status.markOnline();
        await tester.pumpAndSettle();

        // Optional update banner (current=120 > build 100) + dismissible
        status.applyHealthPayload({
          'status': 'ok',
          'min_app_version': 90,
          'current_app_version': 120,
          'maintenance': false,
        });
        await tester.pumpAndSettle();
        expect(find.byType(AyaUpdateBanner), findsOneWidget);
        await tester.tap(find.text('Dismiss'));
        await tester.pumpAndSettle();
        expect(find.byType(AyaUpdateBanner), findsNothing);

        // Mandatory update card (min=130 > build 100)
        status.applyHealthPayload({
          'status': 'ok',
          'min_app_version': 130,
          'current_app_version': 130,
          'maintenance': false,
        });
        await tester.pumpAndSettle();
        expect(find.text('Update required'), findsOneWidget);
        status.applyHealthPayload(healthPayload);
        await tester.pumpAndSettle();

        // Maintenance card
        status.setMaintenance(
          'Quick maintenance window',
          retryAfterSeconds: 120,
        );
        await tester.pumpAndSettle();
        expect(find.text('Scheduled maintenance'), findsOneWidget);
        status.clearMaintenance();
        await tester.pumpAndSettle();

        // 401 Session Expired opens calm Re-authenticate Sheet preserving active route
        expiredNotifier.value += 1;
        await tester.pumpAndSettle();
        expect(find.text('Session expired'), findsOneWidget);
        expect(
          status.readCache<Map<String, dynamic>>(
            AyaSystemStatusNotifier.cacheScopeFor(authApi.currentSession),
            'dashboard',
          ),
          isNull,
        );

        await tester.enterText(
          find.widgetWithText(TextField, 'Password'),
          MockAuthApi.demoPassword,
        );
        await tester.tap(find.text('Sign in').last);
        await tester.pumpAndSettle();
        expect(find.text('Session expired'), findsNothing);
        expect(authApi.currentSession, isNotNull);

        // signOut wipes cache completely
        status.writeCache(
          AyaSystemStatusNotifier.cacheScopeFor(authApi.currentSession),
          'dashboard',
          {'cached': true},
        );
        await authApi.signOut();
        await tester.pumpAndSettle();
        expect(
          status.readCache<Map<String, dynamic>>(
            '1001:1:teacher:0',
            'dashboard',
          ),
          isNull,
        );
      },
    );

    testWidgets(
      'Route Guards: blocked junior_kids navigating to /kids sees Paused for now, and Student is denied /fees',
      (tester) async {
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        // 1. Blocked junior_kids navigating directly to AppRoutes.juniorKids still sees 'Paused for now'
        final baseAuth = MockAuthApi();
        final blockedKidsAuth = _BlockedKidsSessionAuthApi(baseAuth);
        final kidsServices = AppServices(
          authApi: blockedKidsAuth,
          schoolApi: MockSchoolApi(authApi: blockedKidsAuth),
        );
        await tester.pumpWidget(AyaApp(services: kidsServices));
        await tester.pumpAndSettle();

        final kidsNav = tester.state<NavigatorState>(
          find.byType(Navigator).first,
        );
        unawaited(kidsNav.pushNamed(AppRoutes.juniorKids));
        await tester.pumpAndSettle();
        expect(find.text('Paused for now'), findsWidgets);

        // 2. Student cannot navigate directly to AppRoutes.fees
        final studentAuth = MockAuthApi();
        await studentAuth.signIn(
          identifier: MockAuthApi.studentIdentifier,
          password: MockAuthApi.demoPassword,
        );
        final studentServices = AppServices(
          authApi: studentAuth,
          schoolApi: MockSchoolApi(authApi: studentAuth),
        );
        await tester.pumpWidget(
          AyaApp(
            key: const ValueKey('student-fees-guard'),
            services: studentServices,
          ),
        );
        await tester.pumpAndSettle();

        final studentNav = tester.state<NavigatorState>(
          find.byType(Navigator).first,
        );
        unawaited(studentNav.pushNamed(AppRoutes.fees));
        await tester.pumpAndSettle();
        expect(find.text('Fees & Cash Flow'), findsNothing);
        expect(find.text('Asha Patel'), findsWidgets);
      },
    );

    testWidgets(
      'Onboarding showcase role pills/CTAs, Sign-In QR button, and DPDP adult-only registration',
      (tester) async {
        // 1. DPDP Section 9: open self-registration excludes under-18 roles.
        expect(
          RegistrationFlowViewModel.selfRegistrableRoles,
          isNot(contains(AyaRole.student)),
        );
        expect(
          RegistrationFlowViewModel.selfRegistrableRoles,
          isNot(contains(AyaRole.juniorKids)),
        );

        // 2. OnboardingCarouselView: interactive role pills + Demo/QR CTAs on desktop & mobile.
        tester.view.physicalSize = const Size(1280, 900);
        tester.view.devicePixelRatio = 1;
        addTearDown(tester.view.resetPhysicalSize);
        addTearDown(tester.view.resetDevicePixelRatio);

        String? launchedRole;
        var qrTapped = false;
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: OnboardingCarouselView(
              isDemoAvailable: true,
              onTryDemoRole: (roleKey) async => launchedRole = roleKey,
              onScanQr: (_) async => qrTapped = true,
            ),
          ),
        );
        await tester.pumpAndSettle();
        expect(find.text('Teach.'), findsOneWidget);
        await tester.tap(find.text('Try Teacher Demo'));
        await tester.pumpAndSettle();
        expect(launchedRole, 'teacher');

        await tester.tap(find.text('02 Learn'));
        await tester.pumpAndSettle();
        expect(find.text('Learn.'), findsOneWidget);

        await tester.tap(find.text('03 Kids'));
        await tester.pumpAndSettle();
        expect(find.text('Play & Grow.'), findsOneWidget);

        await tester.tap(find.text('04 Parents'));
        await tester.pumpAndSettle();
        expect(find.text('Stay in Sync.'), findsOneWidget);

        await tester.tap(find.text('05 Manage'));
        await tester.pumpAndSettle();
        expect(find.text('Manage.'), findsOneWidget);
        await tester.tap(find.text('Scan School QR'));
        await tester.pumpAndSettle();
        expect(qrTapped, isTrue);

        // Mobile compact viewport renders cleanly with zero overflow.
        tester.view.physicalSize = const Size(390, 844);
        await tester.pumpAndSettle();
        expect(find.text('Manage.'), findsOneWidget);
        expect(tester.takeException(), isNull);

        // 3. SignInView surfaces Scan School QR button when QR + server switching are enabled.
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: SignInView(
              authApi: MockAuthApi(),
              onScanQr: (_) async => null,
              onChangeServerUrl:
                  (_, {allowInsecureLan = false, pairingToken}) async {},
            ),
          ),
        );
        await tester.pumpAndSettle();
        expect(find.text('Scan School QR or Pairing Code'), findsOneWidget);
        expect(tester.takeException(), isNull);
      },
    );
  });
}

final class _BlockedMockAuthApi implements AuthApi {
  _BlockedMockAuthApi(this._inner);
  final MockAuthApi _inner;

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
  }) async {
    if (identifier.trim().toLowerCase() == 'blocked@aya.example.test') {
      throw const AuthFailure(
        AuthFailureReason.userBlocked,
        message: 'Your access to Aya Demo Academy has been paused.',
        schoolContact: 'registrar@ayademo.edu',
      );
    }
    return _inner.signIn(identifier: identifier, password: password);
  }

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
}

final class _FlakySchoolsOpsApi extends Fake implements OpsApi {
  _FlakySchoolsOpsApi(this._inner);
  final MockOpsApi _inner;
  int _calls = 0;

  @override
  Future<List<GuestSchool>> listGuestSchools() async {
    _calls += 1;
    if (_calls == 1) {
      throw const ApiException(
        statusCode: 503,
        code: 'network_error',
        message: 'Temporary failure loading schools',
      );
    }
    return _inner.listGuestSchools();
  }
}

final class _CountingSettingsOpsApi extends Fake implements OpsApi {
  _CountingSettingsOpsApi(this._inner);
  final MockOpsApi _inner;
  int settingsCallCount = 0;

  @override
  Future<List<UserSettingItem>> getSettings() {
    settingsCallCount += 1;
    return _inner.getSettings();
  }

  @override
  Future<List<UserSettingItem>> updateSetting({
    int? settingId,
    String? typeId,
    required bool isOn,
  }) => _inner.updateSetting(settingId: settingId, typeId: typeId, isOn: isOn);

  @override
  Future<SubscriptionBundle> getSubscription() => _inner.getSubscription();
}

final class _AnonGuestAuthApi implements AuthApi {
  _AnonGuestAuthApi(this._inner);
  final MockAuthApi _inner;

  final ValueNotifier<Session?> _anon = ValueNotifier<Session?>(
    const Session(
      user: UserSummary(userId: 0, name: 'Guest Visitor', email: '', phone: ''),
      activeContext: ActiveContext(
        role: AyaRole.guest,
        subRole: 'guest',
        schoolName: 'Aya School Explorer',
      ),
      memberships: [],
      expiresAt: '',
    ),
  );

  @override
  Session? get currentSession => _anon.value;

  @override
  ValueListenable<Session?> get sessionListenable => _anon;

  @override
  Future<Session?> restoreSession() async => _anon.value;

  @override
  Future<Session> signIn({
    required String identifier,
    required String password,
  }) => _inner.signIn(identifier: identifier, password: password);

  @override
  Future<Session> signInWithOidc({required String idToken}) =>
      _inner.signInWithOidc(idToken: idToken);

  @override
  Future<Session> enterGuestExplorer({int? schoolId}) async => _anon.value!;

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
  }) async => _anon.value!;

  @override
  Future<void> signOut() async {}
}

final class _StubImagePickerAdapter implements FilePickerAdapter {
  @override
  Future<PickedFileData?> pickDocument({
    List<String>? allowedExtensions,
  }) async {
    return PickedFileData(
      filename: 'avatar.png',
      bytes: Uint8List.fromList(<int>[137, 80, 78, 71, 13, 10, 26, 10]),
    );
  }

  @override
  Future<List<PickedFileData>> pickMultipleDocuments({
    List<String>? allowedExtensions,
  }) async => const [];
}

final class _BlockedKidsSessionAuthApi implements AuthApi {
  _BlockedKidsSessionAuthApi(this._inner);
  final MockAuthApi _inner;

  final ValueNotifier<Session?> _blocked = ValueNotifier<Session?>(
    const Session(
      user: UserSummary(
        userId: 1003,
        name: 'Aarav Patel',
        email: MockAuthApi.juniorIdentifier,
        phone: '+910000001003',
        userBlocked: true,
        userBlockedMessage: 'Your account is paused by school admin.',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        primeId: 1003,
        role: AyaRole.juniorKids,
        subRole: 'junior_kids',
        schoolName: 'Aya Demo Academy',
        studentId: 1003,
        studentName: 'Aarav Patel',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 1003,
          roles: [AyaRole.juniorKids],
          defaultRole: AyaRole.juniorKids,
        ),
      ],
      expiresAt: '2026-12-21T00:00:00Z',
      userBlocked: true,
      userBlockedMessage: 'Your account is paused by school admin.',
    ),
  );

  @override
  Session? get currentSession => _blocked.value;

  @override
  ValueListenable<Session?> get sessionListenable => _blocked;

  @override
  Future<Session?> restoreSession() async => _blocked.value;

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
  }) async => _blocked.value!;

  @override
  Future<void> signOut() async => _inner.signOut();
}
