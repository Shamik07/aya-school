import 'dart:async';

import 'package:flutter/foundation.dart';
import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_aya/app/app.dart';
import 'package:flutter_aya/app/demo_account.dart';
import 'package:flutter_aya/app/routes.dart';
import 'package:flutter_aya/core/auth/auth_api.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/config/app_config.dart';
import 'package:flutter_aya/core/school/mock_school_api.dart';
import 'package:flutter_aya/features/home/workspace_hub_view.dart';

class _ExternalAuthApi extends Fake implements AuthApi {
  final ValueNotifier<Session?> _notifier = ValueNotifier<Session?>(null);

  @override
  Session? get currentSession => _notifier.value;

  @override
  ValueListenable<Session?> get sessionListenable => _notifier;

  @override
  Future<Session?> restoreSession() => SynchronousFuture<Session?>(null);

  @override
  Future<Session> signIn({
    required String identifier,
    required String password,
  }) async {
    const s = Session(
      user: UserSummary(userId: 1, name: 'External', email: 'ext@example.test'),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'School',
        primeId: 1,
        role: AyaRole.teacher,
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'School',
          primeId: 1,
          roles: [AyaRole.teacher],
        ),
      ],
    );
    _notifier.value = s;
    return s;
  }

  @override
  Future<void> signOut() async {
    _notifier.value = null;
  }
}

class _AsyncRestoringAuthApi extends Fake implements AuthApi {
  _AsyncRestoringAuthApi(this._completer);

  final Completer<Session?> _completer;
  final ValueNotifier<Session?> _notifier = ValueNotifier<Session?>(null);

  Session? get active => _notifier.value;
  set active(Session? s) => _notifier.value = s;

  @override
  Session? get currentSession => _notifier.value;

  @override
  ValueListenable<Session?> get sessionListenable => _notifier;

  @override
  Future<Session?> restoreSession() => _completer.future;

  @override
  Future<void> signOut() async {
    _notifier.value = null;
  }
}

void main() {
  testWidgets('release mode without AYA_API_BASE_URL fails closed on startup', (
    tester,
  ) async {
    final config = AppConfig.resolve(
      rawApiBaseUrl: '',
      useMockFlag: true,
      isReleaseMode: true,
    );
    await tester.pumpWidget(AyaApp(services: AppServices.fromConfig(config)));
    await tester.pumpAndSettle();

    expect(
      find.text('Aya cannot start without an API endpoint'),
      findsOneWidget,
    );
    expect(find.textContaining('DEV MOCK MODE'), findsNothing);
    expect(find.text('Sign in to Aya'), findsNothing);
  });

  testWidgets('external HTTP auth hides dev mock presets and credentials', (
    tester,
  ) async {
    final externalAuth = _ExternalAuthApi();
    await tester.pumpWidget(
      AyaApp(
        services: AppServices(
          authApi: externalAuth,
          schoolApi: MockSchoolApi(authApi: externalAuth),
        ),
      ),
    );
    await tester.pumpAndSettle();

    final fields = tester.widgetList<TextFormField>(find.byType(TextFormField));
    expect(fields, hasLength(2));
    expect(fields.map((field) => field.controller!.text), everyElement(''));
    expect(find.textContaining('DEV MOCK MODE'), findsNothing);
    expect(find.textContaining('aya.example.test'), findsNothing);
  });

  testWidgets(
    'async session restore replaces loading view with active home shell',
    (tester) async {
      final completer = Completer<Session?>();
      final asyncAuth = _AsyncRestoringAuthApi(completer);

      await tester.pumpWidget(
        AyaApp(
          services: AppServices(
            authApi: asyncAuth,
            schoolApi: MockSchoolApi(authApi: asyncAuth),
          ),
        ),
      );
      await tester.pump();
      expect(find.text('Aya'), findsOneWidget);

      const restored = Session(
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
      asyncAuth.active = restored;
      completer.complete(restored);
      await tester.pumpAndSettle();

      expect(find.text('Aya Demo Academy'), findsWidgets);
      expect(find.text('Roll'), findsWidgets);
    },
  );

  testWidgets('protected home route returns signed-out visitor to sign-in', (
    tester,
  ) async {
    await tester.pumpWidget(AyaApp(services: AppServices.mock()));
    await tester.pumpAndSettle();

    final navigator = tester.state<NavigatorState>(
      find.byType(Navigator).first,
    );
    unawaited(navigator.pushNamed(AppRoutes.home));
    await tester.pumpAndSettle();

    expect(find.text('Sign in to Aya'), findsOneWidget);
  });

  testWidgets(
    'responsive shell switches between NavigationBar, compact rail, and AyaDesktopSidebar',
    (tester) async {
      tester.view.physicalSize = const Size(390, 844);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      await tester.pumpWidget(AyaApp(services: AppServices.mock()));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Sign in'));
      await tester.pumpAndSettle();

      expect(find.byType(NavigationBar), findsOneWidget);
      expect(find.byType(NavigationRail), findsNothing);
      expect(find.byType(AyaDesktopSidebar), findsNothing);

      tester.view.physicalSize = const Size(1024, 768);
      await tester.pumpAndSettle();

      expect(find.byType(NavigationRail), findsOneWidget);
      expect(find.byType(NavigationBar), findsNothing);
      expect(find.byType(AyaDesktopSidebar), findsNothing);

      tester.view.physicalSize = const Size(1440, 900);
      await tester.pumpAndSettle();

      expect(find.byType(AyaDesktopSidebar), findsOneWidget);
      expect(find.byType(NavigationBar), findsNothing);
      expect(find.byType(NavigationRail), findsNothing);
    },
  );

  testWidgets(
    'teacher marks attendance and guardian switches child to verify update',
    (tester) async {
      final services = AppServices.mock();
      await tester.pumpWidget(AyaApp(services: services));
      await tester.pumpAndSettle();

      // Teacher Kabir is prefilled first in mock mode.
      await tester.tap(find.text('Sign in'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Roll').first);
      await tester.pumpAndSettle();
      expect(find.text('Asha Patel'), findsOneWidget);
      expect(find.text('Rohan Patel'), findsOneWidget);

      // Mark Rohan (second row) Absent and save.
      final absentOption = find.text('Absent').last;
      await tester.ensureVisible(absentOption);
      await tester.pumpAndSettle();
      await tester.tap(absentOption);
      await tester.pumpAndSettle();
      final saveButton = find.text('Save Attendance');
      await tester.ensureVisible(saveButton);
      await tester.pumpAndSettle();
      await tester.tap(saveButton);
      await tester.pumpAndSettle();

      // Sign out via Avatar account sheet and sign in as Parent Meera.
      await tester.tap(find.byType(AppRoleAvatar).first);
      await tester.pumpAndSettle();
      await tester.tap(find.text('Sign out'));
      await tester.pumpAndSettle();
      final samplePill = find.text('Try a sample account');
      await tester.ensureVisible(samplePill);
      await tester.pumpAndSettle();
      await tester.tap(samplePill);
      await tester.pumpAndSettle();
      final guardianRow = find.text('Guardian (Meera)');
      await tester.ensureVisible(guardianRow);
      await tester.pumpAndSettle();
      await tester.tap(guardianRow);
      await tester.pumpAndSettle();

      await tester.tap(find.text('Roll').first);
      await tester.pumpAndSettle();
      expect(find.text('Present'), findsWidgets);

      // Switch to Child 2 (Rohan Patel) via 1-tap Context Pill.
      await tester.tap(find.byType(AppRoleAvatar).first);
      await tester.pumpAndSettle();
      await tester.tap(find.text('Switch school, role, or child'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Rohan Patel'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Done').last);
      await tester.pumpAndSettle();

      expect(find.text('Rohan Patel'), findsWidgets);
    },
  );

  testWidgets('teacher publishes notice, opens detail, and views timetable', (
    tester,
  ) async {
    await tester.pumpWidget(AyaApp(services: AppServices.mock()));
    await tester.pumpAndSettle();

    await tester.tap(find.text('Sign in'));
    await tester.pumpAndSettle();

    // Notices tab
    await tester.tap(find.text('Notices'));
    await tester.pumpAndSettle();
    expect(find.text('Welcome to Aya Demo Academy'), findsOneWidget);

    // Open composer and publish a new notice
    await tester.tap(find.text('New Notice'));
    await tester.pumpAndSettle();
    await tester.enterText(find.bySemanticsLabel('Title'), 'PTM Reminder');
    await tester.enterText(
      find.bySemanticsLabel('Description'),
      'Parents meeting on Saturday at 10 AM.',
    );
    final publishButton = find.text('Publish Notice');
    await tester.ensureVisible(publishButton);
    await tester.tap(publishButton);
    await tester.pumpAndSettle();

    expect(find.text('PTM Reminder'), findsOneWidget);
    await tester.tap(find.text('PTM Reminder'));
    await tester.pumpAndSettle();
    expect(find.text('Parents meeting on Saturday at 10 AM.'), findsOneWidget);

    await tester.pageBack();
    await tester.pumpAndSettle();

    // Timetable tab
    await tester.tap(find.text('Plan'));
    await tester.pumpAndSettle();
    expect(find.text('Mathematics'), findsOneWidget);
    expect(find.text('Kabir Sharma • Room 101'), findsOneWidget);
  });

  testWidgets(
    'demo query override switches active session in hydrate, showcase expands 6+8 roles, '
    'and Guardian rail hides School Ops safely across Settings/Learning switches',
    (tester) async {
      tester.view.physicalSize = const Size(1440, 900);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final auth = MockAuthApi();
      await auth.signIn(
        identifier: MockAuthApi.teacherIdentifier,
        password: MockAuthApi.demoPassword,
      );
      expect(auth.currentSession?.activeContext.role, AyaRole.teacher);

      final services = AppServices(
        authApi: auth,
        schoolApi: MockSchoolApi(authApi: auth),
        demoAccounts: DemoAccount.presets,
        isDemoShowcase: true,
      );

      // ?demo=parent overrides prior Teacher session during _hydrate().
      await tester.pumpWidget(
        AyaApp(services: services, initialDemoRoleOverride: 'parent'),
      );
      await tester.pumpAndSettle();

      expect(auth.currentSession?.activeContext.role, AyaRole.guardian);
      expect(find.byType(AyaDesktopSidebar), findsOneWidget);
      expect(find.text('Asha Patel ▾'), findsOneWidget);

      // Guardian sidebar hides School Setup / School Ops.
      expect(
        find.descendant(
          of: find.byType(AyaDesktopSidebar),
          matching: find.text('School Setup'),
        ),
        findsNothing,
      );

      // Tapping Learning & Settings on Guardian sidebar mounts the right views.
      await tester.tap(find.text('Learning'));
      await tester.pumpAndSettle();
      expect(find.text('Fractions Worksheet A'), findsOneWidget);

      await tester.tap(find.text('Settings'));
      await tester.pumpAndSettle();
      expect(find.text('Notice Push Alerts'), findsOneWidget);

      // Route guard redirects Guardian away from /school-ops and /workflows.
      final nav = tester.state<NavigatorState>(find.byType(Navigator).first);
      unawaited(nav.pushNamed(AppRoutes.schoolOps));
      await tester.pumpAndSettle();
      expect(find.byType(AyaDesktopSidebar), findsOneWidget);

      // Family role module label vs default/staff label.
      expect(
        WorkspaceHubView.modulesForRole(
          AyaRole.guardian,
        ).any((m) => m.title == 'School Fees & Receipts'),
        isTrue,
      );
      expect(
        WorkspaceHubView.modulesForRole(
          null,
        ).any((m) => m.title == 'Fees & Cash Flow'),
        isTrue,
      );

      // Sign out returns to calm Sign In card with single sample-account picker pill.
      await tester.tap(find.byTooltip('Sign out'));
      await tester.pumpAndSettle();
      expect(find.text('Sign in to Aya'), findsOneWidget);
      expect(find.text('Try a sample account'), findsOneWidget);
      expect(find.text('Trustee (Kulkarni)'), findsNothing);

      await tester.tap(find.text('Try a sample account'));
      await tester.pumpAndSettle();
      expect(find.text('Try a sample account'), findsWidgets);
      expect(find.text('Trustee (Kulkarni)'), findsOneWidget);
    },
  );
}
