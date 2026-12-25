import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('AyaBreakpoints', () {
    test('classifies compact, medium, and expanded tiers accurately', () {
      expect(AyaBreakpoints.tierFor(390), AyaViewportTier.compact);
      expect(AyaBreakpoints.tierFor(599), AyaViewportTier.compact);
      expect(AyaBreakpoints.tierFor(600), AyaViewportTier.medium);
      expect(AyaBreakpoints.tierFor(1199), AyaViewportTier.medium);
      expect(AyaBreakpoints.tierFor(1200), AyaViewportTier.expanded);
      expect(AyaBreakpoints.tierFor(1440), AyaViewportTier.expanded);
      expect(AyaBreakpoints.canSplitDetail(719), isFalse);
      expect(AyaBreakpoints.canSplitDetail(720), isTrue);
      expect(AyaBreakpoints.canShowWideInspector(1439), isFalse);
      expect(AyaBreakpoints.canShowWideInspector(1440), isTrue);
    });
  });

  group('AyaRoleThemeId.tryFromRoleKey', () {
    test('maps all 27 legacy USER_SUB_ACCOUNT_TYPE strings', () {
      const expected = <String, AyaRoleThemeId>{
        'MaleStudentJr': AyaRoleThemeId.juniorKids,
        'FemaleStudentJr': AyaRoleThemeId.juniorKids,
        'Student': AyaRoleThemeId.student,
        'MaleStudent': AyaRoleThemeId.student,
        'FemaleStudent': AyaRoleThemeId.student,
        'MaleStudentSr': AyaRoleThemeId.student,
        'FemaleStudentSr': AyaRoleThemeId.student,
        'Teacher': AyaRoleThemeId.teacher,
        'TeacherTypeA': AyaRoleThemeId.teacher,
        'TeacherTypeB': AyaRoleThemeId.teacher,
        'Guardian': AyaRoleThemeId.guardian,
        'GuardianTypeA': AyaRoleThemeId.guardian,
        'GuardianTypeB': AyaRoleThemeId.guardian,
        'GuardianTypeC': AyaRoleThemeId.guardian,
        'Staff': AyaRoleThemeId.staff,
        'StaffTypeA': AyaRoleThemeId.staff,
        'StaffTypeB': AyaRoleThemeId.staff,
        'StaffTypeC': AyaRoleThemeId.staff,
        'StaffTypeD': AyaRoleThemeId.staff,
        'Principal': AyaRoleThemeId.principal,
        'SchoolAdmin': AyaRoleThemeId.schoolAdmin,
        'Trustee': AyaRoleThemeId.trustee,
        'ExStudent': AyaRoleThemeId.exStudent,
        'ExStudentMale': AyaRoleThemeId.exStudent,
        'ExStudentFemale': AyaRoleThemeId.exStudent,
        'Guest': AyaRoleThemeId.guest,
        'Main': AyaRoleThemeId.mainAdmin,
      };
      expect(expected.length, 27);
      for (final entry in expected.entries) {
        expect(
          AyaRoleThemeId.tryFromRoleKey(entry.key),
          entry.value,
          reason: 'Expected ${entry.key} to map to ${entry.value}',
        );
      }
    });

    test('fails closed to null on unknown, empty, or null roles', () {
      expect(AyaRoleThemeId.tryFromRoleKey(null), isNull);
      expect(AyaRoleThemeId.tryFromRoleKey(''), isNull);
      expect(AyaRoleThemeId.tryFromRoleKey('   '), isNull);
      expect(AyaRoleThemeId.tryFromRoleKey('unknown_hacker_role'), isNull);
    });
  });

  group('AppPageScaffold nullable maxWidth', () {
    testWidgets('renders fluidly with maxWidth: null', (tester) async {
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: const Scaffold(
            body: AppPageScaffold(
              maxWidth: null,
              title: 'Fluid Desktop',
              body: Text('Full width content'),
            ),
          ),
        ),
      );
      expect(find.text('Fluid Desktop'), findsOneWidget);
      expect(find.text('Full width content'), findsOneWidget);
    });
  });

  group('AyaDesktopSidebar', () {
    testWidgets('toggles between expanded and collapsed states', (
      tester,
    ) async {
      var collapsed = false;
      String? selected;
      await tester.pumpWidget(
        StatefulBuilder(
          builder: (context, setState) {
            return MaterialApp(
              theme: AppTheme.light,
              home: Scaffold(
                body: Row(
                  children: [
                    AyaDesktopSidebar(
                      items: const [
                        AyaSidebarItem(
                          id: 'overview',
                          label: 'Overview',
                          icon: Icons.today_outlined,
                          group: 'Command',
                          shortcutHint: '1',
                        ),
                      ],
                      selectedId: 'overview',
                      onSelect: (id) => selected = id,
                      collapsed: collapsed,
                      onToggleCollapse:
                          () => setState(() => collapsed = !collapsed),
                    ),
                    const Expanded(child: SizedBox()),
                  ],
                ),
              ),
            );
          },
        ),
      );

      expect(find.text('Overview'), findsOneWidget);
      await tester.tap(find.text('Overview'));
      expect(selected, 'overview');
      await tester.tap(find.text('Collapse'));
      await tester.pumpAndSettle();
      expect(find.text('Overview'), findsNothing);
    });
  });
}
