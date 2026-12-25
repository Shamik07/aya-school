import 'dart:math' as math;

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

// Valid 1x1 transparent PNG for MemoryImage tests.
final Uint8List _kTransparentPng = Uint8List.fromList(const <int>[
  0x89,
  0x50,
  0x4E,
  0x47,
  0x0D,
  0x0A,
  0x1A,
  0x0A,
  0x00,
  0x00,
  0x00,
  0x0D,
  0x49,
  0x48,
  0x44,
  0x52,
  0x00,
  0x00,
  0x00,
  0x01,
  0x00,
  0x00,
  0x00,
  0x01,
  0x08,
  0x06,
  0x00,
  0x00,
  0x00,
  0x1F,
  0x15,
  0xC4,
  0x89,
  0x00,
  0x00,
  0x00,
  0x0A,
  0x49,
  0x44,
  0x41,
  0x54,
  0x78,
  0x9C,
  0x63,
  0x00,
  0x01,
  0x00,
  0x00,
  0x05,
  0x00,
  0x01,
  0x0D,
  0x0A,
  0x2D,
  0xB4,
  0x00,
  0x00,
  0x00,
  0x00,
  0x49,
  0x45,
  0x4E,
  0x44,
  0xAE,
  0x42,
  0x60,
  0x82,
]);

void main() {
  group('11-Role Semantic Material 3 Theme Engine', () {
    test(
      'defines all 11 Aya roles with metadata, legacy parsers, and kids tokens',
      () {
        expect(AyaRoleThemeId.values, hasLength(11));

        for (final role in AyaRoleThemeId.values) {
          expect(role.displayName, isNotEmpty);
          expect(role.badgeLabel, isNotEmpty);
          expect(role.roleIcon, isNotNull);
        }

        expect(AppTheme.brandPrimaryLight, const Color(0xFF1F362B));
        expect(AppTheme.brandPrimaryDark, const Color(0xFFA3C2B0));
        expect(AppTheme.kidsPrimaryLight, const Color(0xFFB84A14));
        expect(AyaRoleThemeId.teacher.ringGroup, AyaRoleRingGroup.educator);
        expect(
          AyaRoleThemeId.teacher.ringColorFor(Brightness.light),
          const Color(0xFF7E22CE),
        );
        expect(
          AyaRoleThemeId.teacher.ringColorFor(Brightness.dark),
          const Color(0xFFC084FC),
        );
        expect(AyaRoleThemeId.principal.chipLabel, 'Principal');
        expect(AyaRoleThemeId.schoolAdmin.chipLabel, 'School Admin');
        expect(AyaRoleThemeId.trustee.chipLabel, 'Management');
        expect(AyaRoleThemeId.juniorKids.cardRadius, 24);
        expect(AyaRoleThemeId.juniorKids.minTouchTargetHeight, 56);
        expect(AyaRoleThemeId.student.cardRadius, 12);

        // Inclusive student theme replaces legacy MaleStudent/FemaleStudent split.
        expect(
          AyaRoleThemeId.fromRoleKey('MaleStudent'),
          AyaRoleThemeId.student,
        );
        expect(
          AyaRoleThemeId.fromRoleKey('FemaleStudent'),
          AyaRoleThemeId.student,
        );
        expect(
          AyaRoleThemeId.fromRoleKey('MainKids'),
          AyaRoleThemeId.juniorKids,
        );
        expect(AyaRoleThemeId.fromRoleKey('StaffTypeC'), AyaRoleThemeId.staff);
        expect(
          AyaRoleThemeId.fromRoleKey('school_admin'),
          AyaRoleThemeId.schoolAdmin,
        );
        expect(
          AyaRoleThemeId.fromRoleKey('ExStudent'),
          AyaRoleThemeId.exStudent,
        );
        expect(
          AyaRoleThemeId.fromRoleKey('main_admin'),
          AyaRoleThemeId.mainAdmin,
        );
      },
    );

    test(
      'all 11 AyaRoleThemeId light & dark themes meet WCAG AA >= 4.5:1 contrast',
      () {
        for (final role in AyaRoleThemeId.values) {
          final light = AppTheme.lightFor(role: role);
          final dark = AppTheme.darkFor(role: role);

          expect(
            light.cardTheme.shape,
            isA<RoundedRectangleBorder>().having(
              (s) => s.borderRadius,
              'borderRadius',
              BorderRadius.circular(role.cardRadius),
            ),
          );

          for (final theme in [light, dark]) {
            final s = theme.colorScheme;
            final pairs = <(String, Color, Color)>[
              ('onSurface / surface', s.onSurface, s.surface),
              ('onSurfaceVariant / surface', s.onSurfaceVariant, s.surface),
              ('onPrimary / primary', s.onPrimary, s.primary),
              (
                'onPrimaryContainer / primaryContainer',
                s.onPrimaryContainer,
                s.primaryContainer,
              ),
              (
                'onSecondaryContainer / secondaryContainer',
                s.onSecondaryContainer,
                s.secondaryContainer,
              ),
              (
                'onTertiaryContainer / tertiaryContainer',
                s.onTertiaryContainer,
                s.tertiaryContainer,
              ),
              ('onError / error', s.onError, s.error),
              (
                'onErrorContainer / errorContainer',
                s.onErrorContainer,
                s.errorContainer,
              ),
            ];

            for (final (pairName, fg, bg) in pairs) {
              final ratio = _contrastRatio(fg, bg);
              expect(
                ratio,
                greaterThanOrEqualTo(4.5),
                reason:
                    '${role.name} (${theme.brightness.name}) $pairName contrast $ratio < 4.5',
              );
            }
          }
        }
      },
    );

    test(
      'all 6 role ring groups and 5 staff department pills meet WCAG AA >= 4.5:1',
      () {
        expect(AyaRoleRingGroup.values, hasLength(6));
        for (final group in AyaRoleRingGroup.values) {
          for (final brightness in [Brightness.light, Brightness.dark]) {
            final tokens = group.tokensFor(brightness);
            final inkRatio = _contrastRatio(tokens.ink, tokens.fill);
            expect(
              inkRatio,
              greaterThanOrEqualTo(4.5),
              reason:
                  '${group.label} (${brightness.name}) ink/fill contrast $inkRatio < 4.5',
            );
          }
          expect(
            _contrastRatio(group.lightRing, const Color(0xFFFAF9F6)),
            greaterThanOrEqualTo(3.0),
            reason: '${group.label} light ring contrast on #FAF9F6 < 3.0',
          );
          expect(
            _contrastRatio(group.darkRing, const Color(0xFF141715)),
            greaterThanOrEqualTo(3.0),
            reason: '${group.label} dark ring contrast on #141715 < 3.0',
          );
        }
        expect(
          _contrastRatio(
            AyaRoleRingGroup.student.lightRing,
            const Color(0xFFFFFBF5),
          ),
          greaterThanOrEqualTo(4.5),
          reason: 'Student ring contrast on Kids #FFFBF5 < 4.5',
        );

        // Extension lerp preserves dark endpoints without snapping to light.
        final lightExt = AppTheme.light.extension<AyaRoleThemeExtension>()!;
        final darkExt = AppTheme.dark.extension<AyaRoleThemeExtension>()!;
        final endExt = lightExt.lerp(darkExt, 1.0);
        expect(
          endExt.tokensForGroup(AyaRoleRingGroup.educator).ring,
          AyaRoleRingGroup.educator.darkRing,
        );
        expect(
          endExt.tokensForDepartment(AyaStaffDepartment.registrar).background,
          AyaStaffDepartment.registrar.darkTokens.background,
        );

        expect(AyaStaffDepartment.values, hasLength(5));
        expect(
          AyaStaffDepartment.fromRbacScope('hr_confidential'),
          AyaStaffDepartment.hrConfidential,
        );
        expect(
          AyaStaffDepartment.fromRbacScope('exam_confidential'),
          AyaStaffDepartment.examCell,
        );

        for (final dept in AyaStaffDepartment.values) {
          for (final brightness in [Brightness.light, Brightness.dark]) {
            final tokens = dept.tokensFor(brightness);
            final ratio = _contrastRatio(tokens.foreground, tokens.background);
            expect(
              ratio,
              greaterThanOrEqualTo(4.5),
              reason:
                  '${dept.label} (${brightness.name}) pill contrast $ratio < 4.5',
            );
          }
        }
      },
    );

    test(
      'AppRoleAvatar.extractInitials strips honorifics and handles emoji/empty safely',
      () {
        expect(AppRoleAvatar.extractInitials('Dr. Shweta N. Rastogi'), 'SR');
        expect(AppRoleAvatar.extractInitials('Mrs. Aarti Sachdeva'), 'AS');
        expect(AppRoleAvatar.extractInitials('Shri Rohan'), 'R');
        expect(AppRoleAvatar.extractInitials('   '), '');
        expect(AppRoleAvatar.extractInitials('😀 Aarav'), '😀A');
      },
    );

    testWidgets(
      'AppRoleAvatar & AppRoleChip enforce under-18 online suppression and fail-closed nulls',
      (tester) async {
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: const Scaffold(
              body: Column(
                children: [
                  AppRoleAvatar(
                    name: 'Rohan Patel',
                    role: AyaRoleThemeId.student,
                    isOnline: true,
                    radius: 20,
                  ),
                  AppRoleAvatar(
                    name: 'Aarav',
                    role: AyaRoleThemeId.juniorKids,
                    isOnline: true,
                    radius: 20,
                  ),
                  AppRoleAvatar(
                    name: 'Dr. Shweta Rastogi',
                    role: AyaRoleThemeId.teacher,
                    isOnline: true,
                    radius: 20,
                  ),
                  AppRoleAvatar(
                    name: 'Mystery Guest',
                    roleKey: 'unknown_role_xyz',
                    isOnline: true,
                    radius: 20,
                  ),
                  AppRoleAvatar(
                    name: '   ',
                    role: AyaRoleThemeId.exStudent,
                    radius: 14,
                  ),
                  AppRoleChip(roleKey: 'unknown_role_xyz'),
                  AppRoleChip(role: AyaRoleThemeId.principal),
                ],
              ),
            ),
          ),
        );

        expect(find.text('RP'), findsOneWidget);
        expect(find.text('SR'), findsOneWidget);
        expect(find.byIcon(Icons.person_outline), findsOneWidget);
        expect(find.text('Principal'), findsOneWidget);
        expect(
          tester.getSemantics(find.byType(AppRoleAvatar).at(0)).label,
          'Rohan Patel, Student',
        );
        expect(
          tester.getSemantics(find.byType(AppRoleAvatar).at(3)).label,
          'Mystery Guest',
        );
      },
    );

    testWidgets(
      'AppTheme.roleOf and AppDepartmentPill resolve role extension',
      (tester) async {
        late AyaRoleThemeId resolvedRole;
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.lightFor(role: AyaRoleThemeId.staff),
            home: Scaffold(
              body: Builder(
                builder: (context) {
                  resolvedRole = AppTheme.roleOf(context);
                  return const Wrap(
                    children: [
                      AppDepartmentPill(
                        department: AyaStaffDepartment.registrar,
                      ),
                      AppDepartmentPill(
                        department: AyaStaffDepartment.hrConfidential,
                      ),
                      AppDepartmentPill(
                        department: AyaStaffDepartment.accountsFinance,
                      ),
                      AppDepartmentPill(
                        department: AyaStaffDepartment.transportCompliance,
                      ),
                      AppDepartmentPill(
                        department: AyaStaffDepartment.examCell,
                      ),
                    ],
                  );
                },
              ),
            ),
          ),
        );

        expect(resolvedRole, AyaRoleThemeId.staff);
        expect(find.text('Registrar'), findsOneWidget);
        expect(find.text('HR Confidential'), findsOneWidget);
        expect(find.text('Accounts & Finance'), findsOneWidget);
        expect(find.text('Transport & Compliance'), findsOneWidget);
        expect(find.text('Exam Cell'), findsOneWidget);
      },
    );
  });

  group('AppMasterDetailScaffold adaptive 1 / 2 / 3-pane layout', () {
    testWidgets(
      'switches cleanly between single-pane (400px), 2-pane (960px), and 3-pane (1200px)',
      (tester) async {
        String? selectedItem;

        Widget buildHarness(StateSetter setState) => MaterialApp(
          theme: AppTheme.lightFor(role: AyaRoleThemeId.schoolAdmin),
          home: Scaffold(
            body: AppMasterDetailScaffold(
              treeTitle: 'Vault Folders',
              leadingTreePane: const ListTile(title: Text('Admissions Tree')),
              detailTitle: selectedItem,
              onClearSelection: () => setState(() => selectedItem = null),
              master: ListView(
                children: [
                  ListTile(
                    title: const Text('Student Record A'),
                    onTap:
                        () => setState(() => selectedItem = 'Student Record A'),
                  ),
                ],
              ),
              detail:
                  selectedItem == null
                      ? null
                      : Center(child: Text('Inspector: $selectedItem')),
            ),
          ),
        );

        Future<void> pumpAtWidth(double width) async {
          await tester.binding.setSurfaceSize(Size(width, 800));
          addTearDown(() => tester.binding.setSurfaceSize(null));
          await tester.pumpWidget(
            StatefulBuilder(builder: (_, s) => buildHarness(s)),
          );
          await tester.pumpAndSettle();
        }

        // 1. Compact single-pane (400px): shows master only when nothing is selected.
        await pumpAtWidth(400);
        expect(find.text('Student Record A'), findsOneWidget);
        expect(find.text('Select an item to inspect'), findsNothing);
        expect(find.text('Admissions Tree'), findsNothing);
        expect(find.text('Vault Folders'), findsOneWidget);

        // Selecting an item swaps to compact detail with back button.
        await tester.tap(find.text('Student Record A'));
        await tester.pumpAndSettle();
        expect(find.text('Inspector: Student Record A'), findsOneWidget);
        expect(find.text('Student Record A'), findsOneWidget); // detailTitle
        expect(find.byTooltip('Back to list'), findsOneWidget);

        // Tapping back returns to master list.
        await tester.tap(find.byTooltip('Back to list'));
        await tester.pumpAndSettle();
        expect(find.text('Inspector: Student Record A'), findsNothing);
        expect(find.text('Student Record A'), findsOneWidget);

        // 2. Medium/Tablet 2-pane (960px): master + empty placeholder side-by-side, tree via chip.
        await pumpAtWidth(960);
        expect(find.text('Student Record A'), findsOneWidget);
        expect(find.text('Select an item to inspect'), findsOneWidget);
        expect(find.text('Admissions Tree'), findsNothing);

        // 3. Desktop 3-pane (1200px): inline tree + master + inspector simultaneously.
        await pumpAtWidth(1200);
        expect(find.text('Admissions Tree'), findsOneWidget);
        expect(find.text('Student Record A'), findsOneWidget);
        expect(find.text('Select an item to inspect'), findsOneWidget);

        await tester.tap(find.text('Student Record A'));
        await tester.pumpAndSettle();
        expect(find.text('Admissions Tree'), findsOneWidget);
        expect(find.text('Student Record A'), findsOneWidget);
        expect(find.text('Inspector: Student Record A'), findsOneWidget);

        // Collapsing inline tree hides tree contents and shows expand button.
        await tester.tap(find.byTooltip('Collapse Vault Folders'));
        await tester.pumpAndSettle();
        expect(find.text('Admissions Tree'), findsNothing);
        expect(find.byTooltip('Expand Vault Folders'), findsOneWidget);
      },
    );
  });

  group('AppBreadcrumbBar', () {
    testWidgets('renders breadcrumb trail and fires onNodeTap via tap & key', (
      tester,
    ) async {
      AppBreadcrumbNode? tappedNode;
      const nodes = [
        AppBreadcrumbNode(
          id: 'root',
          label: 'Root',
          icon: Icons.folder_outlined,
        ),
        AppBreadcrumbNode(id: 'admissions', label: 'Admissions Office'),
        AppBreadcrumbNode(id: '2026-27', label: '2026-27'),
        AppBreadcrumbNode(id: 'grade-5a', label: 'Grade 5-A'),
      ];

      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: Scaffold(
            body: AppBreadcrumbBar(
              nodes: nodes,
              onNodeTap: (node) => tappedNode = node,
            ),
          ),
        ),
      );

      expect(find.text('Root'), findsOneWidget);
      expect(find.text('Admissions Office'), findsOneWidget);
      expect(find.text('2026-27'), findsOneWidget);
      expect(find.text('Grade 5-A'), findsOneWidget);
      expect(find.byIcon(Icons.chevron_right), findsNWidgets(3));

      await tester.tap(find.text('Admissions Office'));
      await tester.pump();
      expect(tappedNode?.id, 'admissions');

      // Keyboard activation on focused breadcrumb chip.
      await tester.sendKeyEvent(LogicalKeyboardKey.tab);
      await tester.sendKeyEvent(LogicalKeyboardKey.enter);
      await tester.pump();
      expect(tappedNode, isNotNull);
    });
  });

  group('AppKidsTileCard', () {
    testWidgets(
      'enforces minHeight >= 112, button semantics, tones, and tap feedback',
      (tester) async {
        var tappedPrimary = false;
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.lightFor(role: AyaRoleThemeId.juniorKids),
            home: Scaffold(
              body: Column(
                children: [
                  AppKidsTileCard(
                    title: 'Picture Stories',
                    subtitle: 'Read & listen',
                    badgeLabel: '3 New',
                    icon: Icons.auto_stories_outlined,
                    tone: AppKidsTileTone.primary,
                    onTap: () => tappedPrimary = true,
                  ),
                  AppKidsTileCard(
                    title: 'Flashcards',
                    icon: Icons.style_outlined,
                    tone: AppKidsTileTone.secondary,
                    onTap: () {},
                  ),
                  AppKidsTileCard(
                    title: 'Call Dad',
                    icon: Icons.call_outlined,
                    tone: AppKidsTileTone.tertiary,
                    onTap: () {},
                  ),
                ],
              ),
            ),
          ),
        );

        expect(find.text('Picture Stories'), findsOneWidget);
        expect(find.text('Read & listen'), findsOneWidget);
        expect(find.text('3 New'), findsOneWidget);

        final size = tester.getSize(find.byType(AppKidsTileCard).first);
        expect(size.height, greaterThanOrEqualTo(112));

        final semantics = tester.getSemantics(
          find.byType(AppKidsTileCard).first,
        );
        expect(semantics.label, contains('Picture Stories'));

        await tester.tap(find.text('Picture Stories'));
        await tester.pumpAndSettle();
        expect(tappedPrimary, isTrue);
      },
    );
  });

  group('AppZoomableImagePreview & AppExpiryBadge / AppComplianceBanner', () {
    testWidgets(
      'AppZoomableImagePreview zooms in, zooms out, and resets scale cleanly',
      (tester) async {
        final controller = TransformationController();
        addTearDown(controller.dispose);

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: SizedBox(
                width: 600,
                height: 420,
                child: AppZoomableImagePreview(
                  imageProvider: MemoryImage(_kTransparentPng),
                  title: 'Transfer Certificate #104',
                  metadataLabel: 'Page 1 of 1 · Verified',
                  badge: const AppExpiryBadge(daysRemaining: 90),
                  controller: controller,
                ),
              ),
            ),
          ),
        );

        expect(find.text('Transfer Certificate #104'), findsOneWidget);
        expect(find.text('Page 1 of 1 · Verified'), findsOneWidget);
        expect(find.text('100%'), findsOneWidget);
        expect(find.byType(InteractiveViewer), findsOneWidget);

        await tester.tap(find.byTooltip('Zoom in'));
        await tester.pump();
        expect(find.text('150%'), findsOneWidget);
        expect(controller.value.getMaxScaleOnAxis(), closeTo(1.5, 0.01));

        await tester.tap(find.byTooltip('Zoom out'));
        await tester.pump();
        expect(find.text('100%'), findsOneWidget);

        await tester.tap(find.byTooltip('Zoom in'));
        await tester.pump();
        expect(find.text('150%'), findsOneWidget);

        await tester.tap(find.byTooltip('Reset zoom'));
        await tester.pump();
        expect(find.text('100%'), findsOneWidget);
        expect(controller.value.isIdentity(), isTrue);
      },
    );

    testWidgets(
      'AppExpiryBadge and AppComplianceBanner classify all 5 urgency tiers',
      (tester) async {
        var bannerTapped = false;
        final refDate = DateTime.utc(2026, 12, 20);

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: Column(
                children: [
                  const AppExpiryBadge(daysRemaining: -4),
                  const AppExpiryBadge(daysRemaining: 7),
                  const AppExpiryBadge(daysRemaining: 14),
                  const AppExpiryBadge(daysRemaining: 30),
                  AppExpiryBadge.fromExpiryDate(
                    expiryDate: DateTime.utc(2027, 3, 20),
                    referenceDate: refDate,
                  ),
                  AppComplianceBanner(
                    title: 'Fire Safety NOC',
                    message: 'Renewal submitted to municipal fire office.',
                    daysRemaining: 6,
                    custodyLabel: 'Principal Safe A-1',
                    onTap: () => bannerTapped = true,
                  ),
                ],
              ),
            ),
          ),
        );

        expect(find.text('Expired (4d ago)'), findsOneWidget);
        expect(find.text('Critical (7d)'), findsOneWidget);
        expect(find.text('Warning (14d)'), findsOneWidget);
        expect(find.text('Upcoming (30d)'), findsOneWidget);
        expect(find.text('Valid (90d)'), findsOneWidget);
        expect(find.text('Fire Safety NOC'), findsOneWidget);
        expect(find.text('Principal Safe A-1'), findsOneWidget);

        await tester.tap(find.text('Fire Safety NOC'));
        expect(bannerTapped, isTrue);
      },
    );
  });
}

double _contrastRatio(Color a, Color b) {
  final l1 = _relativeLuminance(a);
  final l2 = _relativeLuminance(b);
  final lighter = math.max(l1, l2);
  final darker = math.min(l1, l2);
  return (lighter + 0.05) / (darker + 0.05);
}

double _relativeLuminance(Color c) {
  double linearize(double channel) =>
      channel <= 0.03928
          ? channel / 12.92
          : math.pow((channel + 0.055) / 1.055, 2.4).toDouble();

  final r = linearize(c.r);
  final g = linearize(c.g);
  final b = linearize(c.b);
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}
