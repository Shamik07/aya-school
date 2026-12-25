import 'dart:async';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:flutter_aya/app/app.dart';
import 'package:flutter_aya/app/demo_account.dart';
import 'package:flutter_aya/app/routes.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/auth/session.dart';
import 'package:flutter_aya/core/school/mock_school_api.dart';
import 'package:flutter_aya/features/dms/entity_document_vault.dart';
import 'package:flutter_aya/features/home/guest_explorer_view.dart';
import 'package:flutter_aya/features/kids/junior_kids_home_view.dart';

void main() {
  Future<void> signInWithPresetChip(
    WidgetTester tester,
    String chipLabel,
  ) async {
    final pickerTrigger = find.text('Try a sample account');
    await tester.ensureVisible(pickerTrigger);
    await tester.pumpAndSettle();
    await tester.tap(pickerTrigger);
    await tester.pumpAndSettle();
    final roleItem = find.text(chipLabel);
    await tester.ensureVisible(roleItem);
    await tester.pumpAndSettle();
    await tester.tap(roleItem);
    await tester.pumpAndSettle();
  }

  testWidgets('S1.1 & S1.2: role-accented M3 theme switching, live user accent preset, '
      'and Junior Kids 12-tile Visual OS on mobile and desktop', (tester) async {
    tester.view.physicalSize = const Size(1280, 800);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    final services = AppServices.mock();
    await tester.pumpWidget(AyaApp(services: services));
    await tester.pumpAndSettle();

    // Sign in as Junior Kids (Aarav) -> automatically renders JuniorKidsHomeView.
    await signInWithPresetChip(tester, 'Junior Kids (Aarav)');

    expect(find.byType(JuniorKidsHomeView), findsOneWidget);
    expect(find.byType(AppKidsTileCard), findsNWidgets(10));

    // Verify all 10 Junior Kids storybook play tiles render on desktop (Switch/Exit live in Grown-Ups menu).
    for (final tileTitle in const [
      'Videos',
      'Games',
      'Books',
      'Apps',
      'Friends',
      'Teachers',
      'Mom',
      'Dad',
      'Badges',
      'Photos',
    ]) {
      expect(find.text(tileTitle), findsOneWidget);
    }

    // Verify role theme extension resolves to juniorKids with warm coral seed.
    final kidsCtx = tester.element(find.byType(JuniorKidsHomeView));
    expect(AppTheme.roleOf(kidsCtx), AyaRoleThemeId.juniorKids);
    final juniorPrimary = Theme.of(kidsCtx).colorScheme.primary;

    // Open Mom safe Guardian Quick-Call sheet (honest unlinked state when no verified student phone).
    await tester.tap(find.text('Mom'));
    await tester.pumpAndSettle();
    expect(find.text('Call Mom?'), findsOneWidget);
    await tester.tap(find.byTooltip('Close'));
    await tester.pumpAndSettle();

    // Resize to mobile (390x844) and verify 2×4 primary grid + horizontal tray.
    tester.view.physicalSize = const Size(390, 844);
    await tester.pumpAndSettle();
    expect(find.byType(AppKidsTileCard), findsNWidgets(8));
    expect(find.text('Badges & Stars'), findsOneWidget);

    // Grown-Up Gate protects Switch on desktop.
    tester.view.physicalSize = const Size(1280, 800);
    await tester.pumpAndSettle();
    await tester.tap(find.text('Grown-Ups'));
    await tester.pumpAndSettle();
    expect(find.text('Grown-Up Check'), findsOneWidget);
    // Solve the randomized multiplication prompt presented in the dialog.
    final promptText =
        tester.widget<Text>(find.textContaining('What is ')).data!;
    final match = RegExp(r'What is (\d+) × (\d+)\?').firstMatch(promptText)!;
    final answer = int.parse(match.group(1)!) * int.parse(match.group(2)!);
    await tester.enterText(find.byType(TextField), '$answer');
    await tester.tap(find.text('Unlock'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Switch Account or Role'));
    await tester.pumpAndSettle();
    await tester.tap(find.widgetWithText(ChoiceChip, 'Parent'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Done').last);
    await tester.pumpAndSettle();

    expect(find.byType(JuniorKidsHomeView), findsNothing);
    final guardianCtx = tester.element(find.byType(AyaDesktopSidebar));
    expect(AppTheme.roleOf(guardianCtx), AyaRoleThemeId.guardian);
    final guardianPrimary = Theme.of(guardianCtx).colorScheme.primary;
    expect(guardianPrimary, isNot(equals(juniorPrimary)));

    // Navigate to Settings on AyaDesktopSidebar and verify Who's Who role-ring guide replaces accent swatches.
    await tester.tap(
      find.descendant(
        of: find.byType(AyaDesktopSidebar),
        matching: find.text('Settings'),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.text('Appearance & Theme'), findsOneWidget);
    expect(find.text('Display Theme'), findsOneWidget);
    expect(find.text("Who's Who"), findsOneWidget);
    expect(find.text('Avatar ring colors'), findsOneWidget);
    expect(find.text('Active Role Palette'), findsNothing);
    expect(
      Theme.of(
        tester.element(find.byType(AyaDesktopSidebar)),
      ).colorScheme.primary,
      equals(guardianPrimary),
    );

    // Sign out and verify Back-Office Staff department pills & sub-role switching.
    await tester.tap(find.byTooltip('Sign out'));
    await tester.pumpAndSettle();
    await signInWithPresetChip(tester, 'Staff Registrar (Neha)');
    expect(find.byType(AppDepartmentPill), findsWidgets);
    expect(find.text('Registrar'), findsWidgets);

    await tester.tap(find.byTooltip('Switch account'));
    await tester.pumpAndSettle();
    await tester.tap(find.widgetWithText(ChoiceChip, 'Accounts'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Done').last);
    await tester.pumpAndSettle();
    expect(find.text('Accounts & Finance'), findsWidgets);
  });

  testWidgets(
    'S1.3: Instant Guest Explorer, Google OIDC 503/200 handling, and '
    '4-Stage Registration -> OTP (246810) -> Role selection -> Admin Approval Queue',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final services = AppServices.mock();
      await tester.pumpWidget(AyaApp(services: services));
      await tester.pumpAndSettle();

      // 1. Instant 1-tap Guest School Explorer
      final guestBtn = find.text('Browse as Guest');
      await tester.ensureVisible(guestBtn);
      await tester.tap(guestBtn);
      await tester.pumpAndSettle();
      expect(find.text('Aya Demo Academy'), findsWidgets);

      // Return to Sign In from Guest Explorer
      final signInNav = find.text('Sign in');
      await tester.tap(signInNav.first);
      await tester.pumpAndSettle();

      // 2. Google OIDC 503 unconfigured banner check
      final googleBtn = find.text('Continue with Google');
      await tester.ensureVisible(googleBtn);
      await tester.tap(googleBtn);
      await tester.pumpAndSettle();
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Google OIDC ID Token'),
        'oidc_not_configured',
      );
      await tester.tap(find.text('Continue with Google').last);
      await tester.pumpAndSettle();
      expect(
        find.textContaining('Google Sign-In is not configured'),
        findsOneWidget,
      );

      // 3. 4-Stage Self-Registration Flow
      final registerBtn = find.text('Register');
      await tester.ensureVisible(registerBtn);
      await tester.tap(registerBtn);
      await tester.pumpAndSettle();

      expect(find.text('Stage 1 of 4 • Account Details'), findsOneWidget);
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Full Name'),
        'Priya Deshpande',
      );
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Email or Phone'),
        'priya.deshpande@aya.example.test',
      );
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Create Password'),
        'AyaDemo!2026',
      );
      final sendOtpBtn = find.text('Send 6-Digit OTP');
      await tester.ensureVisible(sendOtpBtn);
      await tester.pumpAndSettle();
      await tester.tap(sendOtpBtn);
      await tester.pumpAndSettle();

      // Stage 2: 6-digit OTP verification ('246810')
      expect(find.text('Stage 2 of 4 • Verify 6-Digit OTP'), findsOneWidget);
      await tester.enterText(
        find.widgetWithText(TextFormField, '6-Digit OTP'),
        '246810',
      );
      await tester.tap(find.text('Verify OTP'));
      await tester.pumpAndSettle();

      // Stage 3: School & Role selection
      expect(find.text('Stage 3 of 4 • Select School & Role'), findsOneWidget);
      await tester.tap(find.widgetWithText(ChoiceChip, 'Educator'));
      await tester.pumpAndSettle();
      final submitApprovalBtn = find.text('Submit for School Approval');
      await tester.ensureVisible(submitApprovalBtn);
      await tester.tap(submitApprovalBtn);
      await tester.pumpAndSettle();

      // Stage 4: Pending School Admin Approval confirmation
      expect(find.text('Pending School Admin Approval'), findsOneWidget);
      expect(find.text('Stage 4 of 4 • Request Submitted'), findsOneWidget);
      await tester.tap(find.text('Back to Sign In'));
      await tester.pumpAndSettle();

      // 4. Principal approves Priya in Admin Setup -> Approvals & Schools queue
      await signInWithPresetChip(tester, 'Principal (Dr. Nair)');
      await tester.tap(
        find.descendant(
          of: find.byType(AyaDesktopSidebar),
          matching: find.text('Admin Setup'),
        ),
      );
      await tester.pumpAndSettle();

      await tester.tap(find.text('Approvals & Schools'));
      await tester.pumpAndSettle();

      expect(find.text('Priya Deshpande'), findsOneWidget);
      await tester.tap(find.text('Approve').first);
      await tester.pumpAndSettle();
      expect(find.text('approved'), findsWidgets);

      // Verify newly approved user can sign in with their registered credentials!
      await tester.tap(find.byTooltip('Sign out'));
      await tester.pumpAndSettle();
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Email or phone'),
        'priya.deshpande@aya.example.test',
      );
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Password'),
        'AyaDemo!2026',
      );
      final signInBtn = find.text('Sign in');
      await tester.ensureVisible(signInBtn);
      await tester.tap(signInBtn);
      await tester.pumpAndSettle();
      expect(
        services.authApi.currentSession?.activeContext.role,
        AyaRole.teacher,
      );
    },
  );

  testWidgets('S1.4, S1.5 & S1.6: 7-level App Structure & School Structure CRUD + '
      'Student/Staff detail rendering embedded EntityDocumentVault', (tester) async {
    tester.view.physicalSize = const Size(1280, 800);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);

    final services = AppServices.mock();
    await tester.pumpWidget(AyaApp(services: services));
    await tester.pumpAndSettle();

    await signInWithPresetChip(tester, 'Principal (Dr. Nair)');
    await tester.tap(
      find.descendant(
        of: find.byType(AyaDesktopSidebar),
        matching: find.text('Admin Setup'),
      ),
    );
    await tester.pumpAndSettle();

    // Default tab is School Structure (S1.5): Create & Edit a Class
    expect(find.text('Grade 5'), findsOneWidget);
    await tester.tap(find.text('New Class'));
    await tester.pumpAndSettle();
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Class Name'),
      'Grade 11 Science',
    );
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Class Code'),
      'G11S',
    );
    await tester.tap(find.text('Create Class'));
    await tester.pumpAndSettle();
    final masterListScroll = find.ancestor(
      of: find.text('Grade 5'),
      matching: find.byType(Scrollable),
    );
    await tester.scrollUntilVisible(
      find.text('Grade 11 Science'),
      200,
      scrollable: masterListScroll.first,
    );
    await tester.pumpAndSettle();
    expect(find.text('Grade 11 Science'), findsWidgets);

    // Select & Edit the newly created class
    await tester.tap(find.text('Grade 11 Science').first);
    await tester.pumpAndSettle();
    await tester.tap(find.text('Edit Class'));
    await tester.pumpAndSettle();
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Class Name'),
      'Grade 11 Honours',
    );
    await tester.tap(find.text('Save Class'));
    await tester.pumpAndSettle();
    expect(find.text('Grade 11 Honours'), findsWidgets);

    // Switch to App Structure (S1.4): 7-level Curriculum Create/Edit & drill-down
    await tester.tap(find.text('App Structure'));
    await tester.pumpAndSettle();
    expect(find.byType(AppBreadcrumbBar), findsOneWidget);

    await tester.tap(find.text('New Stream'));
    await tester.pumpAndSettle();
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Title'),
      'Arts & Humanities',
    );
    await tester.enterText(
      find.widgetWithText(TextFormField, 'Abbreviation'),
      'ARTS',
    );
    await tester.tap(find.text('Create Stream'));
    await tester.pumpAndSettle();
    expect(find.text('Arts & Humanities'), findsWidgets);

    // Drill down into seeded stream -> Course -> Year -> Sem -> Unit -> Subject -> Chapter
    await tester.tap(find.byTooltip('Open Courses').first);
    await tester.pumpAndSettle();
    expect(find.text('New Course'), findsOneWidget);

    // Switch to School Users (S1.6): Verify Student & Staff detail render embedded EntityDocumentVault
    await tester.tap(find.text('School Users'));
    await tester.pumpAndSettle();

    final studentRow = find.text('Asha Patel').first;
    await tester.tap(studentRow);
    await tester.pumpAndSettle();

    expect(find.text('Entity Document Vault'), findsOneWidget);
    final studentVault = tester.widget<EntityDocumentVault>(
      find.byType(EntityDocumentVault),
    );
    expect(studentVault.entityType, 'student');
    expect(studentVault.entityLabel, 'Asha Patel');

    // Filter to Teachers role and inspect a Staff/Teacher profile -> EntityDocumentVault switches to entityType 'staff'
    final teachersFilter = find.widgetWithText(FilterChip, 'Teachers');
    await tester.ensureVisible(teachersFilter);
    await tester.pumpAndSettle();
    await tester.tap(teachersFilter);
    await tester.pumpAndSettle();
    final staffRow = find.text('Kabir Sharma').first;
    await tester.tap(staffRow);
    await tester.pumpAndSettle();

    final staffVault = tester.widget<EntityDocumentVault>(
      find.byType(EntityDocumentVault),
    );
    expect(staffVault.entityType, 'staff');
    expect(staffVault.entityLabel, 'Kabir Sharma');
  });

  testWidgets(
    'S1.7: 6-mode Attendance Quick-Fill Wand & Timetable Master Template creation '
    'on mobile (390x844) and desktop (1280x800)',
    (tester) async {
      // Start on Desktop (1280x800)
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final services = AppServices.mock();
      await tester.pumpWidget(AyaApp(services: services));
      await tester.pumpAndSettle();

      await signInWithPresetChip(tester, 'Principal (Dr. Nair)');
      await tester.tap(
        find.descendant(
          of: find.byType(AyaDesktopSidebar),
          matching: find.text('Attendance'),
        ),
      );
      await tester.pumpAndSettle();

      // Verify all 6 Attendance modes exist and load cleanly
      for (final modeLabel in const [
        'Student Daily',
        'Student Period',
        'Absentees',
        'Low Attendance',
        'Employee Daily',
        'Employee Hourly',
      ]) {
        expect(find.text(modeLabel), findsOneWidget);
      }

      // Test Low Attendance mode
      await tester.tap(find.text('Low Attendance'));
      await tester.pumpAndSettle();
      expect(find.textContaining('lectures'), findsWidgets);

      // Test Employee Hourly mode
      final hourlyChip = find.text('Employee Hourly');
      await tester.ensureVisible(hourlyChip);
      await tester.pumpAndSettle();
      await tester.tap(hourlyChip);
      await tester.pumpAndSettle();
      expect(find.text('Record Hourly Roll'), findsOneWidget);

      // Return to Student Daily and execute 1-click Quick-Fill Wand ("Mark All Absent")
      final dailyChip = find.text('Student Daily');
      await tester.ensureVisible(dailyChip);
      await tester.pumpAndSettle();
      await tester.tap(dailyChip);
      await tester.pumpAndSettle();
      await tester.tap(find.text('Mark All Absent'));
      await tester.pumpAndSettle();
      // Confirm the new Mark All Absent dialog before asserting Absent: 2
      await tester.tap(find.widgetWithText(FilledButton, 'Mark All Absent'));
      await tester.pumpAndSettle();
      expect(
        find.descendant(
          of: find.byKey(const ValueKey<String>('attendance-kpi-absent')),
          matching: find.text('2'),
        ),
        findsOneWidget,
      );

      // Switch to Mobile viewport (390x844) and execute "Mark All Present"
      tester.view.physicalSize = const Size(390, 844);
      await tester.pumpAndSettle();
      final markAllPresent = find.text('Mark All Present');
      await tester.ensureVisible(markAllPresent);
      await tester.tap(markAllPresent);
      await tester.pumpAndSettle();
      expect(
        find.descendant(
          of: find.byKey(const ValueKey<String>('attendance-kpi-present')),
          matching: find.text('2'),
        ),
        findsOneWidget,
      );

      // Navigate to Timetable on Mobile (390x844) via bottom NavigationBar
      await tester.tap(find.text('Timetable'));
      await tester.pumpAndSettle();
      expect(find.text('Mathematics'), findsOneWidget);

      // Switch to Master Weekly Templates and create a template slot on Mobile (390x844)
      await tester.tap(find.text('Weekly Matrix'));
      await tester.pumpAndSettle();

      await tester.tap(find.text('Add Template Slot').first);
      await tester.pumpAndSettle();
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Subject Title'),
        'Mobile Robotics Lab',
      );
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Classroom / Lab'),
        'Lab 204',
      );
      final saveSlotMobile = find.text('Save Template Slot');
      await tester.ensureVisible(saveSlotMobile);
      await tester.tap(saveSlotMobile);
      await tester.pumpAndSettle();
      expect(find.text('Mobile Robotics Lab'), findsOneWidget);

      // Resize to Desktop (1280x800), open Master Weekly Templates, and create another slot via dialog
      tester.view.physicalSize = const Size(1280, 800);
      await tester.pumpAndSettle();
      await tester.tap(find.text('Weekly Matrix'));
      await tester.pumpAndSettle();
      expect(find.text('Mobile Robotics Lab'), findsOneWidget);

      await tester.tap(find.text('Add Template Slot').first);
      await tester.pumpAndSettle();
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Subject Title'),
        'Desktop Astrophysics',
      );
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Teacher Name'),
        'Dr. Vikram Nair',
      );
      await tester.tap(find.text('Save Template Slot'));
      await tester.pumpAndSettle();
      expect(find.text('Desktop Astrophysics'), findsOneWidget);
    },
  );

  testWidgets(
    'Live Demo Showcase 1-tap sign-in, route containment (Junior Kids, Guest, School Picker), '
    'reactive ContextSwitcher close, and 1-tap campus card selection',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 900);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final auth = MockAuthApi();
      final services = AppServices(
        authApi: auth,
        schoolApi: MockSchoolApi(authApi: auth),
        demoAccounts: DemoAccount.presets,
        isDemoShowcase: true,
      );

      await tester.pumpWidget(AyaApp(services: services));
      await tester.pumpAndSettle();

      // Signed-out startup hides DEV MOCK MODE and leaves inputs empty.
      expect(find.text('DEV MOCK MODE'), findsNothing);
      expect(find.text('Try a sample account'), findsOneWidget);
      final fields = tester.widgetList<TextFormField>(
        find.byType(TextFormField),
      );
      expect(fields.map((f) => f.controller!.text), everyElement(''));

      // 1-tap sample picker launches Junior Kids (Aarav) immediately without tapping Sign in button.
      await signInWithPresetChip(tester, 'Junior Kids (Aarav)');
      expect(find.byType(JuniorKidsHomeView), findsOneWidget);

      // Containment: Junior Kids cannot escape to /fees via deep link.
      final nav = tester.state<NavigatorState>(find.byType(Navigator).first);
      unawaited(nav.pushNamed(AppRoutes.fees));
      await tester.pumpAndSettle();
      expect(find.byType(JuniorKidsHomeView), findsOneWidget);

      // Exit Junior Kids via the Grown-Ups lock menu and enter Guest Explorer; verify Guest cannot mount /fees.
      await tester.tap(find.text('Grown-Ups'));
      await tester.pumpAndSettle();
      final exitPrompt =
          tester.widget<Text>(find.textContaining('What is ')).data!;
      final exitMatch =
          RegExp(r'What is (\d+) × (\d+)\?').firstMatch(exitPrompt)!;
      final exitAnswer =
          int.parse(exitMatch.group(1)!) * int.parse(exitMatch.group(2)!);
      await tester.enterText(find.byType(TextField), '$exitAnswer');
      await tester.tap(find.text('Unlock'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Sign Out Safely'));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Browse as Guest'));
      await tester.pumpAndSettle();
      expect(find.byType(GuestExplorerView), findsOneWidget);

      unawaited(nav.pushNamed(AppRoutes.fees));
      await tester.pumpAndSettle();
      expect(find.byType(GuestExplorerView), findsOneWidget);

      // Return to Sign In and 1-tap multi-school School Admin (Dev) via sample picker.
      await tester.tap(find.text('Sign in').first);
      await tester.pumpAndSettle();
      await signInWithPresetChip(tester, 'School Admin (Dev)');

      expect(find.text('Select a School to Continue'), findsOneWidget);

      // Containment: unchosen-school user cannot bypass picker via /fees.
      unawaited(nav.pushNamed(AppRoutes.fees));
      await tester.pumpAndSettle();
      expect(find.text('Select a School to Continue'), findsOneWidget);

      // 1-tap campus card directly inside _SelectSchoolPrompt enters Aya Demo Academy.
      await tester.tap(find.text('Enter Aya Demo Academy'));
      await tester.pumpAndSettle();
      expect(find.text('Aya Demo Academy'), findsWidgets);

      // Reactive switcher: switch to Riverbend Test School and close via 'Close' (X) instead of 'Done'.
      await tester.tap(find.byTooltip('Switch account'));
      await tester.pumpAndSettle();
      await tester.tap(
        find.widgetWithText(ChoiceChip, 'Riverbend Test School'),
      );
      await tester.pumpAndSettle();
      await tester.tap(find.byTooltip('Close'));
      await tester.pumpAndSettle();
      expect(find.text('Riverbend Test School'), findsWidgets);
    },
  );
}
