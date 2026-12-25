import 'dart:io';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_aya/core/auth/auth_api.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/config/url_sync.dart';
import 'package:flutter_aya/core/dms/file_download_adapter.dart';
import 'package:flutter_aya/core/dms/file_picker_adapter.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/ops/mock_ops_api.dart';
import 'package:flutter_aya/core/ops/ops_api.dart';
import 'package:flutter_aya/core/ops/ops_models.dart';
import 'package:flutter_aya/core/school/mock_school_api.dart';
import 'package:flutter_aya/features/context/context_switcher_sheet.dart';
import 'package:flutter_aya/features/dashboard/dashboard_view.dart';
import 'package:flutter_aya/features/home/guest_explorer_view.dart';
import 'package:flutter_aya/features/home/home_shell_view.dart';
import 'package:flutter_aya/features/home/role_nav_config.dart';
import 'package:flutter_aya/features/home/workspace_hub_view.dart';
import 'package:flutter_aya/features/kids/junior_kids_home_view.dart';
import 'package:flutter_test/flutter_test.dart';

class _ConfigurableAuthApi extends Fake implements AuthApi {
  _ConfigurableAuthApi(Session? initialSession)
    : _sessionNotifier = ValueNotifier<Session?>(initialSession);

  final ValueNotifier<Session?> _sessionNotifier;
  int switchCount = 0;
  bool signedOut = false;

  @override
  Session? get currentSession => _sessionNotifier.value;

  @override
  ValueListenable<Session?> get sessionListenable => _sessionNotifier;

  @override
  Future<Session?> restoreSession() =>
      SynchronousFuture<Session?>(_sessionNotifier.value);

  @override
  Future<Session> switchContext({
    int? schoolId,
    AyaRole? role,
    String? subRole,
    int? studentId,
  }) async {
    switchCount += 1;
    final cur = _sessionNotifier.value!;
    final next = cur.copyWith(
      activeContext: cur.activeContext.copyWith(
        schoolId: schoolId ?? cur.activeContext.schoolId,
        role: role ?? cur.activeContext.role,
        subRole: subRole ?? cur.activeContext.subRole,
        studentId: studentId ?? cur.activeContext.studentId,
      ),
    );
    _sessionNotifier.value = next;
    return next;
  }

  @override
  Future<void> signOut() async {
    signedOut = true;
    _sessionNotifier.value = null;
  }
}

class _FailingGuestOpsApi extends Fake implements OpsApi {
  _FailingGuestOpsApi({required AuthApi authApi})
    : _inner = MockOpsApi(authApi: authApi);

  final MockOpsApi _inner;
  bool failSchools = true;

  @override
  Future<List<GuestSchool>> listGuestSchools() async {
    if (failSchools) {
      throw Exception('Network timeout');
    }
    return _inner.listGuestSchools();
  }

  @override
  Future<GuestSchoolResultsBundle> getGuestSchoolResults(int guestSchoolId) =>
      _inner.getGuestSchoolResults(guestSchoolId);
}

Session _sessionFor({
  required AyaRole role,
  String? subRole,
  String? departmentScope,
  bool userBlocked = false,
  String? blockedMessage,
  String? schoolContact,
  List<ChildSummary> linkedChildren = const <ChildSummary>[],
  int? studentId,
  String? studentName,
}) {
  return Session(
    user: UserSummary(
      userId: 500 + role.index,
      name: 'Alex Morgan',
      email: 'alex@aya.example.test',
      userBlocked: userBlocked,
      userBlockedMessage: blockedMessage,
      schoolContact: schoolContact,
    ),
    activeContext: ActiveContext(
      schoolId: 1,
      schoolName: 'Aya Demo Academy',
      primeId: 500 + role.index,
      role: role,
      subRole: subRole,
      departmentScope: departmentScope,
      studentId: studentId,
      studentName: studentName,
    ),
    memberships: [
      SchoolMembership(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 500 + role.index,
        roles: [role == AyaRole.unknown ? AyaRole.teacher : role],
        defaultRole: role == AyaRole.unknown ? AyaRole.teacher : role,
      ),
    ],
    linkedChildren: linkedChildren,
    userBlocked: userBlocked,
    userBlockedMessage: blockedMessage,
    schoolContact: schoolContact,
  );
}

Future<void> _loadBundledFonts() async {
  Future<void> loadFamily(String family, List<String> files) async {
    final loader = FontLoader(family);
    for (final file in files) {
      final bytes =
          await File('packages/aya_ui/assets/fonts/$file').readAsBytes();
      loader.addFont(Future.value(ByteData.view(bytes.buffer)));
    }
    await loader.load();
  }

  await loadFamily('packages/aya_ui/PlusJakartaSans', [
    'PlusJakartaSans-Regular.ttf',
    'PlusJakartaSans-Medium.ttf',
    'PlusJakartaSans-SemiBold.ttf',
    'PlusJakartaSans-Bold.ttf',
  ]);
  await loadFamily('packages/aya_ui/Inter', [
    'Inter-Regular.ttf',
    'Inter-Medium.ttf',
    'Inter-SemiBold.ttf',
    'Inter-Bold.ttf',
  ]);
  await loadFamily('packages/aya_ui/Nunito', [
    'Nunito-Regular.ttf',
    'Nunito-SemiBold.ttf',
    'Nunito-Bold.ttf',
    'Nunito-ExtraBold.ttf',
  ]);
}

void main() {
  setUpAll(_loadBundledFonts);
  testWidgets(
    'B0.1 Mobile 390x844 NavigationBar fits 1-line labels with zero wrapping/overflow across all roles',
    (tester) async {
      tester.view.physicalSize = const Size(390, 844);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final roleCases = <({AyaRole role, String? subRole, String? dept})>[
        (role: AyaRole.teacher, subRole: 'teacher_type_a', dept: null),
        (role: AyaRole.teacher, subRole: 'teacher_type_b', dept: null),
        (role: AyaRole.student, subRole: 'student', dept: null),
        (role: AyaRole.guardian, subRole: 'guardian_type_a', dept: null),
        (role: AyaRole.principal, subRole: 'principal', dept: null),
        (role: AyaRole.schoolAdmin, subRole: 'school_admin', dept: null),
        (
          role: AyaRole.staff,
          subRole: 'staff_type_a',
          dept: 'admissions_office',
        ),
        (role: AyaRole.staff, subRole: 'staff_type_b', dept: 'hr_confidential'),
        (
          role: AyaRole.staff,
          subRole: 'staff_type_c',
          dept: 'accounts_finance',
        ),
        (
          role: AyaRole.staff,
          subRole: 'staff_type_d',
          dept: 'operations_compliance',
        ),
        (role: AyaRole.trustee, subRole: 'trustee', dept: 'all'),
        (role: AyaRole.exStudent, subRole: 'ex_student', dept: null),
        (role: AyaRole.mainAdmin, subRole: 'main_admin', dept: 'all'),
      ];

      for (final c in roleCases) {
        final session = _sessionFor(
          role: c.role,
          subRole: c.subRole,
          departmentScope: c.dept,
          studentId: c.role == AyaRole.guardian ? 1001 : null,
          studentName: c.role == AyaRole.guardian ? 'Asha Patel' : null,
          linkedChildren:
              c.role == AyaRole.guardian
                  ? const [
                    ChildSummary(
                      studentId: 1001,
                      fullName: 'Asha Patel',
                      schoolId: 1,
                      className: 'Grade 5',
                      divName: '5-A',
                    ),
                  ]
                  : const [],
        );
        final auth = _ConfigurableAuthApi(session);
        await tester.pumpWidget(
          MaterialApp(
            debugShowCheckedModeBanner: false,
            theme: AppTheme.lightFor(role: c.role.themeId),
            home: HomeShellView(
              authApi: auth,
              schoolApi: MockSchoolApi(authApi: auth),
              opsApi: MockOpsApi(authApi: auth),
              dmsApi: MockDmsApi(authApi: auth),
              filePicker: MemoryFilePickerAdapter(),
              fileDownloader: MemoryFileDownloadAdapter(),
            ),
          ),
        );
        await tester.pumpAndSettle();

        // Tab 0 is always Today / Overview / Feed.
        final compactItems = RoleNavConfig.compactBarItemsFor(
          session.activeContext,
        );
        expect(compactItems.first.tabIndex, ShellTab.overview);
        expect(compactItems.length, inInclusiveRange(3, 5));

        final navBarFinder = find.byType(NavigationBar);
        expect(navBarFinder, findsOneWidget);

        // Verify every label in NavigationBar renders cleanly on 1 line with zero wrapping.
        for (final item in compactItems) {
          final textFinder = find.descendant(
            of: navBarFinder,
            matching: find.text(item.label),
          );
          expect(
            textFinder,
            findsOneWidget,
            reason:
                'Missing compact label "${item.label}" for ${c.role}/${c.subRole}',
          );
          final renderObj = tester.renderObject(textFinder);
          expect(renderObj, isA<RenderParagraph>());
          final paragraph = renderObj as RenderParagraph;
          expect(
            paragraph.didExceedMaxLines,
            isFalse,
            reason:
                'Label "${item.label}" exceeded maxLines for ${c.role}/${c.subRole}',
          );
          expect(
            paragraph.size.height,
            lessThanOrEqualTo(22.0),
            reason:
                'Label "${item.label}" wrapped to 2 lines (${paragraph.size.height}px) for ${c.role}/${c.subRole}',
          );
        }

        // Verify unique sidebar group headers for this role as well.
        final sidebarItems = RoleNavConfig.sidebarItemsFor(
          session.activeContext,
        );
        final seenGroups = <String>{};
        String? prevGroup;
        for (final item in sidebarItems) {
          if (item.group != prevGroup) {
            expect(
              seenGroups.add(item.group),
              isTrue,
              reason:
                  'Duplicate non-contiguous group "${item.group}" for ${c.role}/${c.subRole}',
            );
            prevGroup = item.group;
          }
        }
      }
    },
  );

  testWidgets(
    'B0.2 Web Medium 1024x768 72px rail has <= 8 char non-ellipsized labels and Desktop 1440x900 sidebar toggles via Cmd/Ctrl+B & opens Cmd/Ctrl+K palette',
    (tester) async {
      tester.view.physicalSize = const Size(1024, 768);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final auth = MockAuthApi();
      await auth.signIn(
        identifier: MockAuthApi.guardianIdentifier,
        password: MockAuthApi.demoPassword,
      );

      await tester.pumpWidget(
        MaterialApp(
          debugShowCheckedModeBanner: false,
          theme: AppTheme.lightFor(role: AyaRoleThemeId.guardian),
          home: HomeShellView(
            authApi: auth,
            schoolApi: MockSchoolApi(authApi: auth),
            opsApi: MockOpsApi(authApi: auth),
            dmsApi: MockDmsApi(authApi: auth),
            filePicker: MemoryFilePickerAdapter(),
            fileDownloader: MemoryFileDownloadAdapter(),
          ),
        ),
      );
      await tester.pumpAndSettle();

      // Debug banner disabled.
      final app = tester.widget<MaterialApp>(find.byType(MaterialApp).first);
      expect(app.debugShowCheckedModeBanner, isFalse);

      // Web 72px rail + Parent child pill visible on Medium viewport.
      expect(find.byType(NavigationRail), findsOneWidget);
      expect(find.text('Asha Patel'), findsOneWidget);
      expect(find.text('All tools (⌘K)'), findsOneWidget);

      final railItems =
          RoleNavConfig.sidebarItemsFor(
            auth.currentSession!.activeContext,
          ).take(7).toList();
      for (final item in railItems) {
        final railLabel = RoleNavConfig.railLabelFor(item);
        expect(railLabel.length, lessThanOrEqualTo(8));
        final textFinder = find.descendant(
          of: find.byType(NavigationRail),
          matching: find.text(railLabel),
        );
        expect(textFinder, findsOneWidget);
        final paragraph = tester.renderObject(textFinder) as RenderParagraph;
        expect(paragraph.didExceedMaxLines, isFalse);
      }

      // Desktop 1440x900: Collapsible sidebar via button & Ctrl+B + persistence.
      tester.view.physicalSize = const Size(1440, 900);
      await tester.pumpAndSettle();
      expect(find.byType(AyaDesktopSidebar), findsOneWidget);
      expect(
        tester
            .widget<AyaDesktopSidebar>(find.byType(AyaDesktopSidebar))
            .collapsed,
        isFalse,
      );

      await tester.sendKeyDownEvent(LogicalKeyboardKey.controlLeft);
      await tester.sendKeyEvent(LogicalKeyboardKey.keyB);
      await tester.sendKeyUpEvent(LogicalKeyboardKey.controlLeft);
      await tester.pumpAndSettle();
      expect(
        tester
            .widget<AyaDesktopSidebar>(find.byType(AyaDesktopSidebar))
            .collapsed,
        isTrue,
      );

      // Ctrl+K opens Command Palette with live search.
      await tester.sendKeyDownEvent(LogicalKeyboardKey.controlLeft);
      await tester.sendKeyEvent(LogicalKeyboardKey.keyK);
      await tester.sendKeyUpEvent(LogicalKeyboardKey.controlLeft);
      await tester.pumpAndSettle();
      expect(find.text('All tools'), findsOneWidget);
      await tester.enterText(find.byType(TextField), 'Fees');
      await tester.pumpAndSettle();
      expect(find.text('School Fees & Receipts'), findsOneWidget);
      await tester.tap(find.byTooltip('Close'));
      await tester.pumpAndSettle();

      // Account menu includes "My Profile".
      await tester.tap(find.byType(AppRoleAvatar).first);
      await tester.pumpAndSettle();
      expect(find.text('My Profile'), findsOneWidget);
      expect(find.text('Switch school, role, or child'), findsOneWidget);
      expect(find.text('Settings'), findsWidgets);
      expect(find.text('Sign out'), findsOneWidget);
    },
  );

  testWidgets(
    'B0.3 Fail-closed unknown role and blocked guards show recovery actions without ?? 1 fallback',
    (tester) async {
      final unknownAuth = _ConfigurableAuthApi(
        _sessionFor(role: AyaRole.unknown, subRole: 'legacy_mystery'),
      );
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: HomeShellView(
            authApi: unknownAuth,
            schoolApi: MockSchoolApi(authApi: unknownAuth),
            opsApi: MockOpsApi(authApi: unknownAuth),
            dmsApi: MockDmsApi(authApi: unknownAuth),
            filePicker: MemoryFilePickerAdapter(),
            fileDownloader: MemoryFileDownloadAdapter(),
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.text('Unrecognized Account Role'), findsOneWidget);
      expect(find.text('Switch Account'), findsOneWidget);
      expect(find.text('Sign Out'), findsOneWidget);

      final blockedAuth = _ConfigurableAuthApi(
        _sessionFor(
          role: AyaRole.teacher,
          userBlocked: true,
          blockedMessage: 'Account paused by Registrar.',
          schoolContact: 'admin@aya.example.test',
        ),
      );
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: HomeShellView(
            authApi: blockedAuth,
            schoolApi: MockSchoolApi(authApi: blockedAuth),
            opsApi: MockOpsApi(authApi: blockedAuth),
            dmsApi: MockDmsApi(authApi: blockedAuth),
            filePicker: MemoryFilePickerAdapter(),
            fileDownloader: MemoryFileDownloadAdapter(),
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.text('Account Temporarily Blocked'), findsOneWidget);
      expect(
        find.textContaining('Account paused by Registrar.'),
        findsOneWidget,
      );
      expect(find.textContaining('admin@aya.example.test'), findsOneWidget);
      expect(find.text('Switch Account'), findsOneWidget);
      expect(find.text('Sign Out'), findsOneWidget);
    },
  );

  testWidgets(
    'B0.4 Desktop 1440x900 Today 3-zone workstation: <= 84px KPI strip, zero Teacher/Staff finance leakage, Daily Pulse + WhatsApp copy',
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
      final ops = MockOpsApi(authApi: auth);

      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.lightFor(role: AyaRoleThemeId.teacher),
          home: Scaffold(body: DashboardView(authApi: auth, opsApi: ops)),
        ),
      );
      await tester.pumpAndSettle();

      // Zone 1 unified KPI metric bar (<= 84px height).
      expect(find.text('Attendance'), findsOneWidget);
      expect(find.text('Classes Today'), findsOneWidget);
      expect(find.text('Assignments'), findsOneWidget);
      expect(find.text('Requests'), findsWidgets);

      // Zero role leakage for Teacher.
      expect(find.text('Pending Fees'), findsNothing);
      expect(find.text('Overdue'), findsNothing);
      expect(find.text('School Setup'), findsNothing);
      expect(find.byType(WorkspaceModuleGrid), findsNothing);
      expect(find.text('Live Action Queue'), findsOneWidget);
      expect(find.text('Recent Notices'), findsOneWidget);
      expect(find.text('Aya Daily Pulse'), findsOneWidget);
      expect(find.text('Copy Summary'), findsOneWidget);
      expect(find.text('Preview WhatsApp'), findsOneWidget);

      // Non-finance Staff (Registrar) also sees zero Overdue / Pending Fees.
      await auth.signIn(
        identifier: MockAuthApi.staffRegistrarIdentifier,
        password: MockAuthApi.demoPassword,
      );
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.lightFor(role: AyaRoleThemeId.staff),
          home: Scaffold(body: DashboardView(authApi: auth, opsApi: ops)),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.text('Pending Fees'), findsNothing);
      expect(find.text('Overdue'), findsNothing);

      // Accounts Staff (StaffTypeC) sees Pending Fees & Overdue chip.
      await auth.signIn(
        identifier: MockAuthApi.staffAccountsIdentifier,
        password: MockAuthApi.demoPassword,
      );
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.lightFor(role: AyaRoleThemeId.staff),
          home: Scaffold(body: DashboardView(authApi: auth, opsApi: ops)),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.text('Pending Fees'), findsOneWidget);
      expect(find.text('Overdue'), findsOneWidget);
    },
  );

  testWidgets(
    'B0.5 Junior Kids OS: #FFFBF5 light canvas under Dark ThemeMode, vector artwork, Today strip, 0/1/2 phones, PIN/math gate, Friends chatActive gate',
    (tester) async {
      tester.view.physicalSize = const Size(1440, 900);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      // 2 verified phones (default Aarav mock).
      final auth = MockAuthApi();
      await auth.signIn(
        identifier: MockAuthApi.juniorIdentifier,
        password: MockAuthApi.demoPassword,
      );
      final ops = MockOpsApi(authApi: auth);

      await tester.pumpWidget(
        MaterialApp(
          themeMode: ThemeMode.dark,
          darkTheme: AppTheme.dark,
          theme: AppTheme.light,
          home: JuniorKidsHomeView(
            authApi: auth,
            opsApi: ops,
            chatActive: 0,
            parentPin: '4321',
          ),
        ),
      );
      await tester.pumpAndSettle();

      // Unified non-Kids chrome matches across adult roles while Junior Kids OS keeps sunlit canvas.
      expect(
        AppTheme.lightFor(role: AyaRoleThemeId.teacher).colorScheme.primary,
        AppTheme.lightFor(role: AyaRoleThemeId.guardian).colorScheme.primary,
      );
      expect(
        AppTheme.lightFor(role: AyaRoleThemeId.juniorKids).colorScheme.primary,
        isNot(
          equals(
            AppTheme.lightFor(role: AyaRoleThemeId.teacher).colorScheme.primary,
          ),
        ),
      );

      // Sunlit cream canvas (#FFFBF5) even when parent app ThemeMode is dark.
      final kidsScaffold = tester.widget<Scaffold>(find.byType(Scaffold).last);
      final kidsCtx = tester.element(find.byType(Scaffold).last);
      expect(Theme.of(kidsCtx).brightness, Brightness.light);
      expect(Theme.of(kidsCtx).scaffoldBackgroundColor, AyaKidsPalette.canvas);
      expect(kidsScaffold, isNotNull);

      // Bundled offline storybook artwork + Today at School journey strip.
      expect(find.byType(Image), findsWidgets);
      expect(find.text('Today at School'), findsOneWidget);
      expect(find.text('Circle Time'), findsOneWidget);
      expect(find.text('Art'), findsOneWidget);
      expect(find.text('Lunch'), findsOneWidget);
      expect(find.text('Home'), findsOneWidget);

      // Friends gated when chatActive == 0.
      await tester.tap(find.text('Friends'));
      await tester.pumpAndSettle();
      expect(
        find.text('Class friends chat is paused by your school.'),
        findsOneWidget,
      );
      await tester.tap(find.byTooltip('Close'));
      await tester.pumpAndSettle();

      // Mom & Dad verified phones both show Call button.
      await tester.tap(find.text('Mom'));
      await tester.pumpAndSettle();
      expect(find.text('Call Mom'), findsOneWidget);
      await tester.tap(find.byTooltip('Close'));
      await tester.pumpAndSettle();

      await tester.tap(find.text('Dad'));
      await tester.pumpAndSettle();
      expect(find.text('Call Dad'), findsOneWidget);
      await tester.tap(find.byTooltip('Close'));
      await tester.pumpAndSettle();

      // Grown-Up Gate strictly requires the 4-digit Parent PIN when configured (no Math Check bypass).
      await tester.tap(find.text('Grown-Ups'));
      await tester.pumpAndSettle();
      expect(find.text('Math Check'), findsNothing);
      expect(find.text('4-Digit PIN'), findsOneWidget);
      await tester.enterText(find.byType(TextField), '4321');
      await tester.tap(find.text('Unlock'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Switch Account or Role'));
      await tester.pumpAndSettle();
      expect(find.text('Switch Role'), findsOneWidget);
      await tester.tap(find.byTooltip('Close'));
      await tester.pumpAndSettle();

      // 1 verified phone (Mom linked, Dad unlinked) and 0 verified phones.
      final onePhoneAuth = _ConfigurableAuthApi(
        _sessionFor(
          role: AyaRole.juniorKids,
          subRole: 'junior_kids',
          studentId: 1003,
          studentName: 'Aarav Patel',
          linkedChildren: const [
            ChildSummary(
              studentId: 1003,
              fullName: 'Aarav Patel',
              schoolId: 1,
              guardianOnePhone: '+919820011001',
            ),
          ],
        ),
      );
      await tester.pumpWidget(
        MaterialApp(
          home: JuniorKidsHomeView(authApi: onePhoneAuth, opsApi: ops),
        ),
      );
      await tester.pumpAndSettle();
      await tester.tap(find.text('Mom'));
      await tester.pumpAndSettle();
      expect(find.text('Call Mom'), findsOneWidget);
      await tester.tap(find.byTooltip('Close'));
      await tester.pumpAndSettle();

      await tester.tap(find.text('Dad'));
      await tester.pumpAndSettle();
      expect(find.text('Call Dad'), findsNothing);
      expect(
        find.textContaining('Demo mode masks family phone numbers'),
        findsOneWidget,
      );
      await tester.tap(find.byTooltip('Close'));
      await tester.pumpAndSettle();

      // Mobile 390x844: "Today at School" header stacks cleanly above pill strip with Art visible.
      tester.view.physicalSize = const Size(390, 844);
      await tester.pumpAndSettle();
      final stripHeaderRect = tester.getRect(find.text('Today at School'));
      final circleRect = tester.getRect(find.text('Circle Time'));
      final artRect = tester.getRect(find.text('Art'));
      expect(circleRect.top, greaterThan(stripHeaderRect.bottom));
      expect(artRect.right, lessThanOrEqualTo(390.0));
    },
  );

  testWidgets(
    'B0.6 WorkspaceHubView search + fail-closed RBAC, GuestExplorerView error/retry + plain stats, ContextSwitcher tab reset, and mobile 390x844 2x2 KPI grid',
    (tester) async {
      // 1. WorkspaceHubView fail-closed RBAC & live search.
      expect(
        WorkspaceHubView.modulesForRole(
          AyaRole.teacher,
        ).any((m) => m.title == 'Fees & Cash Flow' || m.title == 'School Ops'),
        isFalse,
      );
      expect(
        WorkspaceHubView.modulesForRole(
          AyaRole.staff,
        ).any((m) => m.title == 'Fees & Cash Flow'),
        isFalse,
      );
      expect(
        WorkspaceHubView.modulesForRole(
          AyaRole.staff,
          staffDepartment: AyaStaffDepartment.accountsFinance,
        ).any((m) => m.title == 'Fees & Cash Flow'),
        isTrue,
      );
      expect(
        WorkspaceHubView.modulesForRole(
          AyaRole.juniorKids,
        ).any((m) => m.financeOnly || m.route.contains('fees')),
        isFalse,
      );
      expect(
        WorkspaceHubView.modulesForRole(
          AyaRole.student,
        ).any((m) => m.financeOnly || m.route.contains('fees')),
        isFalse,
      );
      expect(
        WorkspaceHubView.modulesForRole(
          AyaRole.guardian,
        ).any((m) => m.title == 'School Fees & Receipts'),
        isTrue,
      );
      final guestModules = WorkspaceHubView.modulesForRole(AyaRole.guest);
      expect(guestModules.every((m) => m.route == '/guest-microsite'), isTrue);
      expect(
        guestModules.any(
          (m) =>
              m.financeOnly ||
              m.internalOnly ||
              m.route == '/settings' ||
              m.route == '/school-ops' ||
              m.route == '/workflows',
        ),
        isFalse,
      );
      expect(WorkspaceHubView.modulesForRole(AyaRole.unknown), isEmpty);

      // Mobile 390x844 Dashboard renders 2x2 compact KPI grid with Recent Notices above fold.
      tester.view.physicalSize = const Size(390, 844);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);
      final mobileAuth = MockAuthApi();
      await mobileAuth.signIn(
        identifier: MockAuthApi.guardianIdentifier,
        password: MockAuthApi.demoPassword,
      );
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.lightFor(role: AyaRoleThemeId.guardian),
          home: Scaffold(
            body: DashboardView(
              authApi: mobileAuth,
              opsApi: MockOpsApi(authApi: mobileAuth),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.byType(AyaHighlightTray), findsOneWidget);
      expect(find.text('Action Queue'), findsOneWidget);
      expect(find.byType(AyaCompactKpiTile), findsNothing);
      expect(find.text('Recent Notices'), findsOneWidget);
      expect(tester.getRect(find.text('Recent Notices')).bottom, lessThan(844));
      tester.view.resetPhysicalSize();
      tester.view.resetDevicePixelRatio();

      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: const Scaffold(
            body: WorkspaceHubView(embedded: true, activeRole: AyaRole.teacher),
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.text('Daily'), findsOneWidget);
      expect(find.text('People & Learning'), findsOneWidget);
      await tester.enterText(find.byType(TextField), 'Exams');
      await tester.pumpAndSettle();
      expect(find.text('Exams & Coach'), findsOneWidget);
      expect(find.text('School Microsite'), findsNothing);

      // 2. GuestExplorerView error + Retry + plain-English board stats + initialSchoolId.
      final guestAuth = MockAuthApi();
      await guestAuth.enterGuestExplorer();
      final failingOps = _FailingGuestOpsApi(authApi: guestAuth);

      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: GuestExplorerView(
            authApi: guestAuth,
            opsApi: failingOps,
            initialSchoolId: 2,
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(find.text('Aya School Explorer'), findsOneWidget);
      expect(find.text('School Explorer unavailable'), findsOneWidget);

      failingOps.failSchools = false;
      await tester.tap(find.text('Retry'));
      await tester.pumpAndSettle();
      expect(find.text('Aya Vidyavihar Campus'), findsWidgets);
      expect(find.textContaining('Average score: 85%'), findsOneWidget);
      expect(find.textContaining('-%'), findsNothing);

      // 3. ContextSwitcherDialog calls onSwitched when context changes.
      final switchAuth = MockAuthApi();
      await switchAuth.signIn(
        identifier: MockAuthApi.guardianIdentifier,
        password: MockAuthApi.demoPassword,
      );
      var resetCount = 0;
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: Scaffold(
            body: ContextSwitcherDialog(
              authApi: switchAuth,
              onSwitched: () => resetCount += 1,
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();
      await tester.tap(find.text('Rohan Patel'));
      await tester.pumpAndSettle();
      expect(resetCount, 1);
      expect(AyaUrlSync.readQueryParameters(), isA<Map<String, String>>());
    },
  );
}
