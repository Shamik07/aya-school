import 'dart:math' as math;

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('AppTheme Material 3 tokens & contrast', () {
    test('light and dark themes configure M3 tokens and typography', () {
      final light = AppTheme.light;
      final dark = AppTheme.dark;

      expect(light.useMaterial3, isTrue);
      expect(dark.useMaterial3, isTrue);
      expect(light.brightness, Brightness.light);
      expect(dark.brightness, Brightness.dark);
      expect(light.colorScheme.surface, const Color(0xFFFAF9F6));
      expect(dark.colorScheme.surface, const Color(0xFF141715));
      expect(AppTheme.kidsLight().colorScheme.surface, const Color(0xFFFFFBF5));
      expect(
        AppTheme.lightFor(role: AyaRoleThemeId.teacher).colorScheme.primary,
        AppTheme.lightFor(role: AyaRoleThemeId.guardian).colorScheme.primary,
      );
      expect(dark.colorScheme.primary, const Color(0xFFA3C2B0));
      expect(dark.colorScheme.primaryContainer, const Color(0xFF1A2E25));
      expect(dark.colorScheme.inversePrimary, const Color(0xFF1F362B));
      expect(light.colorScheme.tertiary, const Color(0xFF865B39));
      expect(light.colorScheme.tertiaryContainer, const Color(0xFFF3E6D8));
      expect(dark.colorScheme.tertiary, const Color(0xFFD8A575));
      expect(dark.colorScheme.tertiaryContainer, const Color(0xFF3E2918));

      expect(
        light.textTheme.displaySmall?.fontFamily,
        'packages/aya_ui/PlusJakartaSans',
      );
      expect(light.textTheme.bodySmall?.fontFamily, 'packages/aya_ui/Inter');
      expect(
        AppTheme.kidsLight().textTheme.displaySmall?.fontFamily,
        'packages/aya_ui/Nunito',
      );
      final tabularStyle = AppTheme.dataTextStyle(light.textTheme.titleLarge);
      expect(tabularStyle?.fontFamily, 'packages/aya_ui/Inter');
      expect(
        tabularStyle?.fontFeatures,
        contains(const FontFeature.tabularFigures()),
      );
      expect(
        light.extension<AyaSurfaceTokens>()?.canvas,
        const Color(0xFFFAF9F6),
      );
      expect(
        dark.extension<AyaSurfaceTokens>()?.canvas,
        const Color(0xFF141715),
      );

      expect(light.textTheme.bodyLarge?.color, light.colorScheme.onSurface);
      expect(dark.textTheme.bodyLarge?.color, dark.colorScheme.onSurface);
      expect(
        light.textTheme.bodySmall?.color,
        light.colorScheme.onSurfaceVariant,
      );
      expect(
        dark.textTheme.bodySmall?.color,
        dark.colorScheme.onSurfaceVariant,
      );

      for (final theme in [light, dark]) {
        expect(theme.appBarTheme.scrolledUnderElevation, 0);
        expect(theme.appBarTheme.surfaceTintColor, Colors.transparent);
        expect(theme.navigationBarTheme.backgroundColor, isNotNull);
        expect(theme.navigationRailTheme.backgroundColor, isNotNull);
        expect(theme.navigationDrawerTheme.backgroundColor, isNotNull);
        expect(theme.searchBarTheme.backgroundColor, isNotNull);
        expect(theme.segmentedButtonTheme.style, isNotNull);
        expect(theme.chipTheme.selectedColor, isNotNull);
        expect(
          theme.dialogTheme.shape,
          isA<RoundedRectangleBorder>().having(
            (s) => s.borderRadius,
            'borderRadius',
            BorderRadius.circular(20),
          ),
        );
        expect(theme.bottomSheetTheme.showDragHandle, isTrue);
        expect(
          theme.bottomSheetTheme.shape,
          const RoundedRectangleBorder(
            borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
          ),
        );
        expect(theme.snackBarTheme.behavior, SnackBarBehavior.floating);
        expect(theme.listTileTheme.textColor, theme.colorScheme.onSurface);
        expect(theme.dividerTheme.color, theme.colorScheme.outlineVariant);
        expect(
          theme.floatingActionButtonTheme.backgroundColor,
          theme.colorScheme.primaryContainer,
        );
      }
    });

    test(
      'all 11 roles meet WCAG AA >= 4.5:1 in light and dark on unified chrome',
      () {
        final themesToCheck = <ThemeData>[
          AppTheme.light,
          AppTheme.dark,
          AppTheme.kidsLight(),
          for (final role in AyaRoleThemeId.values) ...[
            AppTheme.lightFor(role: role),
            AppTheme.darkFor(role: role),
          ],
        ];
        for (final theme in themesToCheck) {
          final s = theme.colorScheme;
          final pairs = <(String, Color, Color)>[
            ('onSurface / surface', s.onSurface, s.surface),
            ('onSurfaceVariant / surface', s.onSurfaceVariant, s.surface),
            (
              'onSurfaceVariant / surfaceContainerLow',
              s.onSurfaceVariant,
              s.surfaceContainerLow,
            ),
            (
              'onSurfaceVariant / surfaceContainerHighest',
              s.onSurfaceVariant,
              s.surfaceContainerHighest,
            ),
            ('onPrimary / primary', s.onPrimary, s.primary),
            (
              'primary / surfaceContainerLowest',
              s.primary,
              s.surfaceContainerLowest,
            ),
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
            (
              'onInverseSurface / inverseSurface',
              s.onInverseSurface,
              s.inverseSurface,
            ),
          ];
          for (final (name, fg, bg) in pairs) {
            final ratio = _contrastRatio(fg, bg);
            expect(
              ratio,
              greaterThanOrEqualTo(4.5),
              reason: '${theme.brightness.name} $name contrast $ratio < 4.5',
            );
          }
        }
      },
    );
  });

  group('Existing primitives', () {
    testWidgets('busy button disables its action and exposes progress', (
      tester,
    ) async {
      var called = false;
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: Scaffold(
            body: AppButton(
              label: 'Save changes',
              isBusy: true,
              onPressed: () => called = true,
            ),
          ),
        ),
      );

      await tester.tap(find.text('Save changes'));
      expect(called, isFalse);
      expect(find.byType(CircularProgressIndicator), findsOneWidget);
    });

    testWidgets(
      'text field uses caller validator and obscures sensitive input',
      (tester) async {
        final formKey = GlobalKey<FormState>();
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: Form(
                key: formKey,
                child: const AppTextField(
                  label: 'Passphrase',
                  obscureText: true,
                  validator: _required,
                ),
              ),
            ),
          ),
        );

        expect(
          tester.widget<EditableText>(find.byType(EditableText)).obscureText,
          isTrue,
        );
        formKey.currentState!.validate();
        await tester.pump();
        expect(find.text('Enter a value.'), findsOneWidget);
      },
    );

    testWidgets('confirmation dialog reports confirm and cancel actions', (
      tester,
    ) async {
      var confirmed = false;
      var cancelled = false;
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: Scaffold(
            body: AppConfirmationDialog(
              title: 'Delete this item?',
              message: 'This item will be removed.',
              cancelLabel: 'Keep item',
              confirmLabel: 'Delete',
              onCancel: () => cancelled = true,
              onConfirm: () => confirmed = true,
            ),
          ),
        ),
      );

      await tester.tap(find.text('Keep item'));
      expect(cancelled, isTrue);
      expect(confirmed, isFalse);

      await tester.tap(find.text('Delete'));
      expect(confirmed, isTrue);
    });

    testWidgets('status badge renders label and optional icon across tones', (
      tester,
    ) async {
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: const Scaffold(
            body: Wrap(
              children: [
                AppStatusBadge(
                  label: 'Present',
                  tone: AppStatusTone.primary,
                  icon: Icons.check_circle_outline,
                ),
                AppStatusBadge(label: 'Late', tone: AppStatusTone.warning),
                AppStatusBadge(label: 'Absent', tone: AppStatusTone.error),
              ],
            ),
          ),
        ),
      );

      expect(find.text('Present'), findsOneWidget);
      expect(find.text('Late'), findsOneWidget);
      expect(find.text('Absent'), findsOneWidget);
      expect(find.byIcon(Icons.check_circle_outline), findsOneWidget);
    });
  });

  group('New Material 3 primitives', () {
    testWidgets(
      'AppPageScaffold adapts padding at 720px and triggers onRefresh',
      (tester) async {
        var refreshed = false;

        Future<void> pumpWithSize(Size size) async {
          await tester.binding.setSurfaceSize(size);
          addTearDown(() => tester.binding.setSurfaceSize(null));
          await tester.pumpWidget(
            MaterialApp(
              theme: AppTheme.light,
              home: Scaffold(
                body: AppPageScaffold(
                  title: 'Documents',
                  subtitle: 'School files and records',
                  actions: [AppButton(label: 'Upload', onPressed: () {})],
                  onRefresh: () async {
                    refreshed = true;
                  },
                  body: const Text('Document list'),
                ),
              ),
            ),
          );
        }

        await pumpWithSize(const Size(1280, 800));
        expect(find.text('Documents'), findsOneWidget);
        expect(find.text('School files and records'), findsOneWidget);
        expect(find.text('Upload'), findsOneWidget);
        expect(find.byType(RefreshIndicator), findsOneWidget);
        final widePadding = tester.widget<Padding>(
          find
              .ancestor(
                of: find.text('Document list'),
                matching: find.byType(Padding),
              )
              .first,
        );
        expect(widePadding.padding, const EdgeInsets.all(24));

        await pumpWithSize(const Size(390, 800));
        final compactPadding = tester.widget<Padding>(
          find
              .ancestor(
                of: find.text('Document list'),
                matching: find.byType(Padding),
              )
              .first,
        );
        expect(compactPadding.padding, const EdgeInsets.all(16));

        await tester.fling(
          find.text('Document list'),
          const Offset(0, 300),
          1000,
        );
        await tester.pumpAndSettle();
        expect(refreshed, isTrue);
      },
    );

    testWidgets(
      'AppSearchFilterBar renders SearchBar, filters, and clear button',
      (tester) async {
        final controller = TextEditingController();
        addTearDown(controller.dispose);
        var latestQuery = '';
        var cleared = false;

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.dark,
            home: Scaffold(
              body: Padding(
                padding: const EdgeInsets.all(16),
                child: AppSearchFilterBar(
                  controller: controller,
                  hintText: 'Search notices',
                  onChanged: (value) => latestQuery = value,
                  onClear: () => cleared = true,
                  filters: [
                    FilterChip(
                      label: const Text('All'),
                      selected: true,
                      onSelected: (_) {},
                    ),
                    FilterChip(
                      label: const Text('Urgent'),
                      selected: false,
                      onSelected: (_) {},
                    ),
                  ],
                ),
              ),
            ),
          ),
        );

        expect(find.byType(SearchBar), findsOneWidget);
        expect(find.text('All'), findsOneWidget);
        expect(find.text('Urgent'), findsOneWidget);
        expect(find.byIcon(Icons.close), findsNothing);

        await tester.enterText(find.byType(SearchBar), 'Term 2');
        await tester.pump();
        expect(latestQuery, 'Term 2');
        expect(find.byIcon(Icons.close), findsOneWidget);

        await tester.tap(find.byIcon(Icons.close));
        await tester.pump();
        expect(controller.text, isEmpty);
        expect(latestQuery, '');
        expect(cleared, isTrue);
      },
    );

    testWidgets(
      'AppMetricCard displays KPI, badge, subtitle, and tap callback',
      (tester) async {
        var tapped = false;
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: SizedBox(
                width: 280,
                child: AppMetricCard(
                  label: 'Attendance rate',
                  value: '96.4%',
                  icon: Icons.fact_check_outlined,
                  subtitle: '28 of 29 marked',
                  badge: const AppStatusBadge(
                    label: 'On track',
                    tone: AppStatusTone.primary,
                  ),
                  onTap: () => tapped = true,
                ),
              ),
            ),
          ),
        );

        expect(find.text('96.4%'), findsOneWidget);
        expect(find.text('Attendance rate'), findsOneWidget);
        expect(find.text('28 of 29 marked'), findsOneWidget);
        expect(find.text('On track'), findsOneWidget);
        expect(find.byIcon(Icons.fact_check_outlined), findsOneWidget);

        await tester.tap(find.byType(AppMetricCard));
        expect(tapped, isTrue);
      },
    );

    testWidgets(
      'AppAdaptiveSheet shows ModalBottomSheet below 720px and Dialog at >= 720px',
      (tester) async {
        Future<void> openSheetAt(Size size) async {
          tester.view.devicePixelRatio = 1.0;
          tester.view.physicalSize = size;
          addTearDown(tester.view.resetPhysicalSize);
          addTearDown(tester.view.resetDevicePixelRatio);
          await tester.pumpWidget(
            MaterialApp(
              theme: AppTheme.light,
              home: Scaffold(
                body: Builder(
                  builder:
                      (context) => AppButton(
                        label: 'Open sheet',
                        onPressed:
                            () => AppAdaptiveSheet.show<void>(
                              context: context,
                              title: 'Switch context',
                              subtitle: 'Choose active school',
                              builder: (_) => const Text('Sheet body'),
                            ),
                      ),
                ),
              ),
            ),
          );
          await tester.tap(find.text('Open sheet'));
          await tester.pumpAndSettle();
        }

        await openSheetAt(const Size(400, 800));
        expect(find.text('Switch context'), findsOneWidget);
        expect(find.text('Sheet body'), findsOneWidget);
        expect(find.byType(Dialog), findsNothing);
        expect(find.byType(BottomSheet), findsOneWidget);
        await tester.tap(find.byIcon(Icons.close));
        await tester.pumpAndSettle();
        expect(find.text('Sheet body'), findsNothing);

        await openSheetAt(const Size(1024, 800));
        expect(find.byType(Dialog), findsOneWidget);
        expect(find.byType(BottomSheet), findsNothing);
        expect(find.text('Switch context'), findsOneWidget);
        expect(find.text('Sheet body'), findsOneWidget);
        await tester.tap(find.byIcon(Icons.close));
        await tester.pumpAndSettle();
        expect(find.text('Sheet body'), findsNothing);
      },
    );

    testWidgets(
      'AppSectionHeader renders title, subtitle, and trailing widget',
      (tester) async {
        var actionTapped = false;
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: AppSectionHeader(
                title: 'Recent files',
                subtitle: 'Uploaded this term',
                trailing: TextButton(
                  onPressed: () => actionTapped = true,
                  child: const Text('View all'),
                ),
              ),
            ),
          ),
        );

        expect(find.text('Recent files'), findsOneWidget);
        expect(find.text('Uploaded this term'), findsOneWidget);
        await tester.tap(find.text('View all'));
        expect(actionTapped, isTrue);
      },
    );

    testWidgets(
      'AppFileTile renders MIME icon, metadata, status badge, and actions',
      (tester) async {
        var downloaded = false;
        var opened = false;
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.dark,
            home: Scaffold(
              body: AppFileTile(
                title: 'Term 2 Syllabus.pdf',
                subtitle: 'Science department',
                mimeType: 'application/pdf',
                versionLabel: 'v2',
                sizeLabel: '1.4 MB',
                dateLabel: 'Dec 20, 2026',
                badge: const AppStatusBadge(
                  label: 'Verified',
                  tone: AppStatusTone.primary,
                ),
                actions: [
                  IconButton(
                    tooltip: 'Download',
                    onPressed: () => downloaded = true,
                    icon: const Icon(Icons.download_outlined),
                  ),
                ],
                onTap: () => opened = true,
              ),
            ),
          ),
        );

        expect(find.text('Term 2 Syllabus.pdf'), findsOneWidget);
        expect(find.text('Science department'), findsOneWidget);
        expect(find.text('v2 · 1.4 MB · Dec 20, 2026'), findsOneWidget);
        expect(find.text('Verified'), findsOneWidget);
        expect(find.byIcon(Icons.picture_as_pdf_outlined), findsOneWidget);

        await tester.tap(find.byTooltip('Download'));
        expect(downloaded, isTrue);

        await tester.tap(find.text('Term 2 Syllabus.pdf'));
        expect(opened, isTrue);

        expect(AppFileTile.iconForMimeType('image/png'), Icons.image_outlined);
        expect(
          AppFileTile.iconForMimeType('text/csv'),
          Icons.table_chart_outlined,
        );
        expect(
          AppFileTile.iconForMimeType(
            'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
          ),
          Icons.description_outlined,
        );

        // Compact (< 520px) 2-row layout gives long document titles full width above badge + actions.
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: Center(
                child: SizedBox(
                  width: 358,
                  child: AppFileTile(
                    title:
                        'Pediatric Allergy & Inhaler Action Plan - Rohan Patel',
                    subtitle: 'Heavy Motor Vehicle License - Mahesh Kadam',
                    mimeType: 'application/pdf',
                    versionLabel: 'v1',
                    sizeLabel: '420 KB',
                    badge: const AppStatusBadge(
                      label: 'Verified',
                      tone: AppStatusTone.primary,
                    ),
                    actions: [
                      IconButton(
                        tooltip: 'Preview inline',
                        onPressed: () {},
                        icon: const Icon(Icons.visibility_outlined),
                      ),
                      IconButton(
                        tooltip: 'Download',
                        onPressed: () {},
                        icon: const Icon(Icons.download_outlined),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ),
        );
        await tester.pumpAndSettle();

        final titleTopLeft = tester.getTopLeft(
          find.text('Pediatric Allergy & Inhaler Action Plan - Rohan Patel'),
        );
        final badgeTopLeft = tester.getTopLeft(find.text('Verified'));
        final downloadTopLeft = tester.getTopLeft(find.byTooltip('Download'));
        expect(badgeTopLeft.dy, greaterThan(titleTopLeft.dy));
        expect(downloadTopLeft.dy, greaterThan(titleTopLeft.dy));
        expect(AppUpiCheckoutCard.formatInr(19850), '₹19,850');
        expect(AppUpiCheckoutCard.formatInr(6000), '₹6,000');
        expect(AppUpiCheckoutCard.formatInr(125500), '₹1,25,500');
      },
    );
  });

  group('Design System v2.0 components', () {
    test('AyaBreakpoints exposes v2.0 density constants', () {
      expect(AyaBreakpoints.desktopKpiStripMaxHeight, 84);
      expect(AyaBreakpoints.mobileRowMinHeight, 56);
      expect(AyaBreakpoints.mobileRowTargetHeight, 64);
      expect(AyaBreakpoints.mobileLeadingWellSize, 40);
    });

    testWidgets('AyaCompactKpiTile stays <= 84px height and fires onTap', (
      tester,
    ) async {
      var tapped = false;
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: Scaffold(
            body: SizedBox(
              width: 260,
              child: AyaCompactKpiTile(
                label: 'Present today',
                value: '94%',
                icon: Icons.fact_check_outlined,
                deltaLabel: '+2% vs 14d',
                deltaTone: AppStatusTone.primary,
                onTap: () => tapped = true,
              ),
            ),
          ),
        ),
      );

      final size = tester.getSize(find.byType(AyaCompactKpiTile));
      expect(size.height, lessThanOrEqualTo(84));
      expect(find.text('Present today'), findsOneWidget);
      expect(find.text('94%'), findsOneWidget);
      expect(find.text('+2% vs 14d'), findsOneWidget);

      await tester.tap(find.byType(AyaCompactKpiTile));
      expect(tapped, isTrue);
    });

    testWidgets(
      'AppKidsIllustration renders all 16 vector kinds inside AppKidsTileCard',
      (tester) async {
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.kidsLight(),
            home: Scaffold(
              body: SingleChildScrollView(
                child: Column(
                  children: [
                    AppKidsTileCard(
                      title: 'Videos',
                      icon: Icons.play_circle_outline,
                      palette: AppKidsTilePalette.peach,
                      illustration: const AppKidsIllustration(
                        kind: AppKidsIllustrationKind.videos,
                      ),
                      onTap: () {},
                    ),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final kind in AppKidsIllustrationKind.values)
                          AppKidsIllustration(kind: kind),
                      ],
                    ),
                  ],
                ),
              ),
            ),
          ),
        );

        expect(find.byType(AppKidsIllustration), findsNWidgets(17));
        expect(find.text('Videos'), findsOneWidget);
      },
    );

    testWidgets(
      'AyaUpdateBanner and AyaSystemGuardKind.sessionExpired render actions',
      (tester) async {
        var updated = false;
        var dismissed = false;
        var signedIn = false;
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: Column(
                children: [
                  AyaUpdateBanner(
                    message: 'Aya v2.0 is ready.',
                    onUpdate: () => updated = true,
                    onDismiss: () => dismissed = true,
                  ),
                  Expanded(
                    child: AyaSystemGuardCard(
                      kind: AyaSystemGuardKind.sessionExpired,
                      title: 'Session expired',
                      message: 'Sign in again to continue.',
                      primaryLabel: 'Sign in',
                      onPrimary: () => signedIn = true,
                    ),
                  ),
                ],
              ),
            ),
          ),
        );

        await tester.tap(find.text('Update'));
        await tester.tap(find.text('Dismiss'));
        await tester.tap(find.text('Sign in'));
        expect(updated, isTrue);
        expect(dismissed, isTrue);
        expect(signedIn, isTrue);
      },
    );

    testWidgets('AyaScannableRow supports showDivider and 40px leading well', (
      tester,
    ) async {
      var tapped = false;
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: Scaffold(
            body: AyaScannableRow(
              title: 'Grade 8B Attendance',
              subtitle: 'Due 10:00 AM',
              leading: const CircleAvatar(child: Text('8B')),
              trailing: const Text('Open'),
              showDivider: true,
              unread: true,
              onTap: () => tapped = true,
            ),
          ),
        ),
      );

      expect(find.text('Grade 8B Attendance'), findsOneWidget);
      expect(find.text('Due 10:00 AM'), findsOneWidget);
      final size = tester.getSize(find.byType(AyaScannableRow));
      expect(size.height, greaterThanOrEqualTo(56));
      await tester.tap(find.byType(AyaScannableRow));
      expect(tapped, isTrue);
    });

    testWidgets(
      'AppKidsTileCard badge pills do not truncate at 170px 2-column mobile width',
      (tester) async {
        final nunitoLoader =
            FontLoader('packages/aya_ui/Nunito')
              ..addFont(
                rootBundle.load(
                  'packages/aya_ui/assets/fonts/Nunito-Regular.ttf',
                ),
              )
              ..addFont(
                rootBundle.load(
                  'packages/aya_ui/assets/fonts/Nunito-SemiBold.ttf',
                ),
              )
              ..addFont(
                rootBundle.load('packages/aya_ui/assets/fonts/Nunito-Bold.ttf'),
              )
              ..addFont(
                rootBundle.load(
                  'packages/aya_ui/assets/fonts/Nunito-ExtraBold.ttf',
                ),
              );
        await nunitoLoader.load();

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.kidsLight(),
            home: Scaffold(
              body: Row(
                children: [
                  SizedBox(
                    width: 170,
                    child: AppKidsTileCard(
                      title: 'Videos',
                      badgeLabel: 'Watch',
                      icon: Icons.play_circle_outline,
                      palette: AppKidsTilePalette.peach,
                      illustration: const AppKidsIllustration(
                        kind: AppKidsIllustrationKind.videos,
                      ),
                      onTap: () {},
                    ),
                  ),
                  const SizedBox(width: 12),
                  SizedBox(
                    width: 170,
                    child: AppKidsTileCard(
                      title: 'Apps',
                      badgeLabel: 'Explore',
                      icon: Icons.apps_outlined,
                      palette: AppKidsTilePalette.sun,
                      illustration: const AppKidsIllustration(
                        kind: AppKidsIllustrationKind.apps,
                      ),
                      onTap: () {},
                    ),
                  ),
                ],
              ),
            ),
          ),
        );

        for (final badge in const <String>['Watch', 'Explore']) {
          final finder = find.text(badge);
          expect(finder, findsOneWidget);
          final paragraph = tester.renderObject<RenderParagraph>(finder);
          expect(
            paragraph.didExceedMaxLines,
            isFalse,
            reason: 'Badge "$badge" truncated on 170px mobile card',
          );
        }
      },
    );

    testWidgets(
      'bundled OFL static font assets load cleanly from packages/aya_ui',
      (tester) async {
        const fontAssets = <String>[
          'packages/aya_ui/assets/fonts/PlusJakartaSans-Regular.ttf',
          'packages/aya_ui/assets/fonts/PlusJakartaSans-Medium.ttf',
          'packages/aya_ui/assets/fonts/PlusJakartaSans-SemiBold.ttf',
          'packages/aya_ui/assets/fonts/PlusJakartaSans-Bold.ttf',
          'packages/aya_ui/assets/fonts/Inter-Regular.ttf',
          'packages/aya_ui/assets/fonts/Inter-Medium.ttf',
          'packages/aya_ui/assets/fonts/Inter-SemiBold.ttf',
          'packages/aya_ui/assets/fonts/Inter-Bold.ttf',
          'packages/aya_ui/assets/fonts/Nunito-Regular.ttf',
          'packages/aya_ui/assets/fonts/Nunito-SemiBold.ttf',
          'packages/aya_ui/assets/fonts/Nunito-Bold.ttf',
          'packages/aya_ui/assets/fonts/Nunito-ExtraBold.ttf',
        ];
        for (final asset in fontAssets) {
          final data = await rootBundle.load(asset);
          expect(
            data.lengthInBytes,
            greaterThan(1024),
            reason: '$asset should contain valid TTF bytes',
          );
          final header = data.getUint32(0);
          expect(header, 0x00010000, reason: '$asset is not a valid TTF');
        }
      },
    );
  });

  group('AyaMotion v2.3 & micro-interactions', () {
    testWidgets('durationOf returns Duration.zero under reduced motion', (
      tester,
    ) async {
      late Duration normalDuration;
      late Duration reducedDuration;
      late Duration safeNoMqDuration;

      await tester.pumpWidget(
        Builder(
          builder: (context) {
            safeNoMqDuration = AyaMotion.durationOf(context, AyaMotion.context);
            return MediaQuery(
              data: const MediaQueryData(disableAnimations: false),
              child: Builder(
                builder: (normalCtx) {
                  normalDuration = AyaMotion.durationOf(
                    normalCtx,
                    AyaMotion.state,
                  );
                  return MediaQuery(
                    data: const MediaQueryData(disableAnimations: true),
                    child: Builder(
                      builder: (reducedCtx) {
                        reducedDuration = AyaMotion.durationOf(
                          reducedCtx,
                          AyaMotion.state,
                        );
                        return const SizedBox.shrink();
                      },
                    ),
                  );
                },
              ),
            );
          },
        ),
      );

      expect(safeNoMqDuration, AyaMotion.context);
      expect(normalDuration, AyaMotion.state);
      expect(reducedDuration, Duration.zero);
    });

    testWidgets('AyaUnderlineTabs slides selection without errors', (
      tester,
    ) async {
      String selected = 'all';
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.light,
          home: Scaffold(
            body: StatefulBuilder(
              builder:
                  (context, setState) => AyaUnderlineTabs(
                    selectedKey: selected,
                    onSelected: (key) => setState(() => selected = key),
                    tabs: const [
                      AyaUnderlineTab(key: 'all', label: 'All', count: 3),
                      AyaUnderlineTab(key: 'unread', label: 'Unread', count: 1),
                      AyaUnderlineTab(key: 'urgent', label: 'Urgent'),
                    ],
                  ),
            ),
          ),
        ),
      );
      await tester.pumpAndSettle();
      await tester.tap(find.text('Unread'));
      await tester.pumpAndSettle();
      expect(selected, 'unread');
    });

    testWidgets('AppKidsTileCard taps cleanly under reduced motion', (
      tester,
    ) async {
      var tapped = 0;
      for (final disableAnimations in [false, true]) {
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.kidsLight(),
            home: MediaQuery(
              data: MediaQueryData(disableAnimations: disableAnimations),
              child: Scaffold(
                body: SingleChildScrollView(
                  child: AppKidsTileCard(
                    title: 'Books',
                    subtitle: 'Picture stories',
                    icon: Icons.auto_stories_outlined,
                    palette: AppKidsTilePalette.sky,
                    onTap: () => tapped++,
                  ),
                ),
              ),
            ),
          ),
        );
        await tester.pumpAndSettle();
        await tester.tap(find.text('Books'));
        await tester.pumpAndSettle();
      }
      expect(tapped, 2);
    });
  });
}

String? _required(String? value) =>
    value == null || value.isEmpty ? 'Enter a value.' : null;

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
