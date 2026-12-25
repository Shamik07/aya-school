import 'dart:convert';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('AppAnnotationCanvas & AppAnnotationController (S2.8)', () {
    testWidgets(
      'draws strokes, places stamps & draggable callouts, handles undo/redo/clear, JSON round-trip, and PNG export',
      (tester) async {
        final controller = AppAnnotationController();
        addTearDown(controller.dispose);
        var changeEvents = 0;

        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: SizedBox(
                width: 720,
                height: 520,
                child: AppAnnotationCanvas(
                  controller: controller,
                  backgroundChild: const Center(
                    child: Text('Student Handwritten Solution Page 1'),
                  ),
                  onChanged: (_) => changeEvents++,
                ),
              ),
            ),
          ),
        );

        expect(
          find.text('Student Handwritten Solution Page 1'),
          findsOneWidget,
        );
        expect(controller.isEmpty, isTrue);
        expect(controller.canUndo, isFalse);

        final padFinder = find.byKey(
          const ValueKey<String>('aya_annotation_gesture_pad'),
        );
        final padTopLeft = tester.getTopLeft(padFinder);

        // 1. Draw a red-pen stroke across the answer sheet.
        await tester.tap(find.text('8px'));
        await tester.pump();
        expect(controller.strokeWidth, 8.0);

        await tester.dragFrom(
          padTopLeft + const Offset(60, 80),
          const Offset(120, 40),
        );
        await tester.pump();

        expect(controller.itemCount, 1);
        expect(controller.strokes, hasLength(1));
        expect(controller.strokes.first.tool, AppAnnotationTool.redPen);
        expect(controller.strokes.first.strokeWidth, 8.0);
        expect(controller.strokes.first.points.length, greaterThanOrEqualTo(2));
        expect(changeEvents, 1);

        // 2. Switch to Highlighter and draw a second stroke.
        await tester.tap(find.byTooltip('Highlighter'));
        await tester.pump();
        expect(controller.activeTool, AppAnnotationTool.highlighter);

        await tester.dragFrom(
          padTopLeft + const Offset(80, 140),
          const Offset(140, 0),
        );
        await tester.pump();
        expect(controller.itemCount, 2);
        expect(controller.strokes.last.tool, AppAnnotationTool.highlighter);

        // 3. Place Check (✓) and Cross (✗) stamps.
        await tester.tap(find.byTooltip('Check stamp'));
        await tester.pump();
        await tester.tapAt(padTopLeft + const Offset(220, 90));
        await tester.pump();

        await tester.tap(find.byTooltip('Cross stamp'));
        await tester.pump();
        await tester.tapAt(padTopLeft + const Offset(260, 130));
        await tester.pump();

        expect(controller.itemCount, 4);
        final stamps =
            controller.items.whereType<AppAnnotationStamp>().toList();
        expect(stamps, hasLength(2));
        expect(stamps.first.tool, AppAnnotationTool.checkStamp);
        expect(stamps.last.tool, AppAnnotationTool.crossStamp);

        // 4. Enter callout mark/comment text, stamp it, and drag it.
        await tester.tap(find.byTooltip('Text callout'));
        await tester.pump();

        final calloutInput = find.byKey(
          const ValueKey<String>('aya_annotation_callout_input'),
        );
        expect(calloutInput, findsOneWidget);
        await tester.enterText(calloutInput, '+4 Good step');
        await tester.pump();

        await tester.tapAt(padTopLeft + const Offset(100, 200));
        await tester.pump();

        expect(controller.itemCount, 5);
        expect(find.text('+4 Good step'), findsWidgets);
        final initialCallout =
            controller.items.whereType<AppAnnotationCallout>().single;
        final initialPos = initialCallout.position;

        // Drag the placed callout chip by (+30, +20).
        await tester.drag(
          find.byKey(ValueKey<String>('callout_${initialCallout.id}')),
          const Offset(30, 20),
        );
        await tester.pump();

        final movedCallout =
            controller.items.whereType<AppAnnotationCallout>().single;
        expect(movedCallout.position.dx, closeTo(initialPos.dx + 30, 1.0));
        expect(movedCallout.position.dy, closeTo(initialPos.dy + 20, 1.0));

        // 5. JSON round-trip serialization (toJson -> jsonEncode -> loadFromJson).
        final encodedJson = jsonEncode(controller.toJson());
        final decodedList = jsonDecode(encodedJson) as List<dynamic>;

        final restoredController = AppAnnotationController();
        addTearDown(restoredController.dispose);
        restoredController.loadFromJson(decodedList);

        expect(restoredController.itemCount, 5);
        expect(restoredController.strokes, hasLength(2));
        expect(
          restoredController.items
              .whereType<AppAnnotationCallout>()
              .single
              .label,
          '+4 Good step',
        );
        expect(
          restoredController.items
              .whereType<AppAnnotationCallout>()
              .single
              .position
              .dx,
          closeTo(movedCallout.position.dx, 0.001),
        );

        // 6. Export annotated canvas to PNG bytes via attached RepaintBoundary.
        final pngBytes = await tester.runAsync(
          () => controller.exportPngBytes(pixelRatio: 1.0),
        );
        expect(pngBytes, isNotNull);
        expect(pngBytes!.length, greaterThan(64));
        // PNG file signature: 89 50 4E 47.
        expect(pngBytes.sublist(0, 4), <int>[0x89, 0x50, 0x4E, 0x47]);

        // 7. Undo, Redo, and Clear workflow.
        // Undo callout drag -> reverts position to initialPos.
        await tester.tap(find.byTooltip('Undo annotation'));
        await tester.pump();
        expect(
          controller.items.whereType<AppAnnotationCallout>().single.position.dx,
          closeTo(initialPos.dx, 0.5),
        );

        // Undo callout placement -> 4 items remain.
        await tester.tap(find.byTooltip('Undo annotation'));
        await tester.pump();
        expect(controller.itemCount, 4);
        expect(controller.canRedo, isTrue);

        // Redo callout placement -> 5 items restored.
        await tester.tap(find.byTooltip('Redo annotation'));
        await tester.pump();
        expect(controller.itemCount, 5);

        // Clear all -> 0 items, and undo restores all 5 items.
        await tester.tap(find.byTooltip('Clear annotations'));
        await tester.pump();
        expect(controller.isEmpty, isTrue);
        expect(controller.itemCount, 0);

        controller.undo();
        await tester.pump();
        expect(controller.itemCount, 5);
      },
    );
  });

  group('AppFlipCard3D (S2.3)', () {
    testWidgets(
      'flips smoothly between front and un-mirrored back via tap & Space, and toggles favorite independently',
      (tester) async {
        var favorite = false;
        final flipHistory = <bool>[];

        await tester.pumpWidget(
          StatefulBuilder(
            builder:
                (context, setState) => MaterialApp(
                  theme: AppTheme.light,
                  home: Scaffold(
                    body: Padding(
                      padding: const EdgeInsets.all(16),
                      child: AppFlipCard3D(
                        autofocus: true,
                        subjectLabel: 'Physics',
                        chapterLabel: 'Ch. 2 Kinematics',
                        cardIndexLabel: '4 / 15',
                        isFavorite: favorite,
                        onFavoriteChanged:
                            (next) => setState(() => favorite = next),
                        onFlipChanged: flipHistory.add,
                        front: const Text('State Newton First Law of Motion.'),
                        back: const Text(
                          'A body stays at rest or uniform velocity unless acted upon by a net external force.',
                        ),
                      ),
                    ),
                  ),
                ),
          ),
        );

        expect(find.text('Physics'), findsOneWidget);
        expect(find.text('Ch. 2 Kinematics'), findsOneWidget);
        expect(find.text('4 / 15'), findsOneWidget);
        expect(find.text('State Newton First Law of Motion.'), findsOneWidget);
        expect(
          find.text(
            'A body stays at rest or uniform velocity unless acted upon by a net external force.',
          ),
          findsNothing,
        );

        // Tapping favorite star toggles favorite WITHOUT flipping the card.
        await tester.tap(find.byTooltip('Add to favorites'));
        await tester.pumpAndSettle();
        expect(favorite, isTrue);
        expect(flipHistory, isEmpty);
        expect(find.byTooltip('Remove from favorites'), findsOneWidget);
        expect(find.text('State Newton First Law of Motion.'), findsOneWidget);

        // Tapping the card flips to the back face over 240ms.
        await tester.tap(find.text('State Newton First Law of Motion.'));
        await tester.pumpAndSettle();

        expect(flipHistory, <bool>[true]);
        expect(find.text('State Newton First Law of Motion.'), findsNothing);
        expect(
          find.text(
            'A body stays at rest or uniform velocity unless acted upon by a net external force.',
          ),
          findsOneWidget,
        );

        // Verify resting back-face transform has positive X scale (un-mirrored).
        final transformWidget = tester.widget<Transform>(
          find.descendant(
            of: find.byType(AppFlipCard3D),
            matching: find.byType(Transform),
          ),
        );
        expect(transformWidget.transform.entry(0, 0), closeTo(1.0, 0.001));

        // Pressing Space flips back to the front face.
        await tester.sendKeyEvent(LogicalKeyboardKey.space);
        await tester.pumpAndSettle();
        expect(flipHistory, <bool>[true, false]);
        expect(find.text('State Newton First Law of Motion.'), findsOneWidget);
      },
    );

    testWidgets('supports controlled isFlipped mode', (tester) async {
      var controlledFlipped = false;

      await tester.pumpWidget(
        StatefulBuilder(
          builder:
              (context, setState) => MaterialApp(
                theme: AppTheme.light,
                home: Scaffold(
                  body: AppFlipCard3D(
                    isFlipped: controlledFlipped,
                    onFlipChanged:
                        (next) => setState(() => controlledFlipped = next),
                    front: const Text('Controlled Prompt'),
                    back: const Text('Controlled Answer'),
                  ),
                ),
              ),
        ),
      );

      expect(find.text('Controlled Prompt'), findsOneWidget);
      await tester.tap(find.text('Controlled Prompt'));
      await tester.pumpAndSettle();
      expect(controlledFlipped, isTrue);
      expect(find.text('Controlled Answer'), findsOneWidget);
    });
  });

  group('AppSmileRatingBar (S2.9)', () {
    testWidgets(
      'selects all 5 tiers (1..5), supports keyboard arrows, and renders distribution summary',
      (tester) async {
        int? selected;

        await tester.pumpWidget(
          StatefulBuilder(
            builder:
                (context, setState) => MaterialApp(
                  theme: AppTheme.light,
                  home: Scaffold(
                    body: Padding(
                      padding: const EdgeInsets.all(16),
                      child: Column(
                        children: [
                          AppSmileRatingBar(
                            selectedRating: selected,
                            onRatingChanged:
                                (rating) => setState(() => selected = rating),
                          ),
                          const SizedBox(height: 24),
                          const AppSmileRatingBar.distribution(
                            counts: <int, int>{5: 10, 4: 6, 3: 4, 2: 0, 1: 0},
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
          ),
        );

        const expectedLabels = <int, String>{
          1: 'Needs Help',
          2: 'Unclear',
          3: 'Okay',
          4: 'Good',
          5: 'Loved It',
        };

        for (final entry in expectedLabels.entries) {
          await tester.tap(
            find.byKey(ValueKey<String>('aya_smile_rating_${entry.key}')),
          );
          await tester.pumpAndSettle();
          expect(selected, entry.key);
          // Tier label appears once in selector and once in distribution summary.
          expect(find.text(entry.value), findsNWidgets(2));
        }

        // Distribution summary computes weighted average (10*5 + 6*4 + 4*3)/20 = 86/20 = 4.3.
        expect(find.text('4.3 / 5.0'), findsOneWidget);
        expect(find.text('20 responses'), findsOneWidget);
      },
    );
  });

  group('AppRadialScoreGauge (S2.1, S2.7, S2.10)', () {
    testWidgets(
      'renders single-ring percentage and multi-segment 5-dimension 360° evaluation gauges',
      (tester) async {
        await tester.pumpWidget(
          MaterialApp(
            theme: AppTheme.light,
            home: Scaffold(
              body: SingleChildScrollView(
                child: Column(
                  children: [
                    const AppRadialScoreGauge(
                      percentage: 92,
                      subtitle: 'Quiz Mastery',
                      semanticLabel: 'Quiz mastery gauge',
                    ),
                    AppRadialScoreGauge(
                      centerLabel: '4.5 / 5',
                      subtitle: '360° Evaluation',
                      semanticLabel: 'Teacher 360 evaluation',
                      segments: <AppGaugeSegment>[
                        AppGaugeSegment.fromPercentage(
                          label: 'Pedagogy',
                          percentage: 94,
                        ),
                        AppGaugeSegment.fromPercentage(
                          label: 'Engagement',
                          percentage: 90,
                          tone: AppGaugeTone.secondary,
                        ),
                        AppGaugeSegment.fromPercentage(
                          label: 'Feedback',
                          percentage: 86,
                          tone: AppGaugeTone.tertiary,
                        ),
                        const AppGaugeSegment(label: 'Mentorship', value: 0.88),
                        const AppGaugeSegment(
                          label: 'Punctuality',
                          value: 0.92,
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
          ),
        );
        await tester.pumpAndSettle();

        expect(find.text('92%'), findsOneWidget);
        expect(find.text('Quiz Mastery'), findsOneWidget);
        expect(find.text('4.5 / 5'), findsOneWidget);
        expect(find.text('360° Evaluation'), findsOneWidget);
        expect(find.text('Pedagogy (94%)'), findsOneWidget);
        expect(find.text('Engagement (90%)'), findsOneWidget);
        expect(find.text('Feedback (86%)'), findsOneWidget);
        expect(find.text('Mentorship (88%)'), findsOneWidget);
        expect(find.text('Punctuality (92%)'), findsOneWidget);

        final multiGaugeSemantics = tester.getSemantics(
          find.byType(AppRadialScoreGauge).last,
        );
        expect(multiGaugeSemantics.label, contains('Teacher 360 evaluation'));
        expect(multiGaugeSemantics.value, contains('Pedagogy: 94%'));
      },
    );
  });

  group('AppCountdownTimerPill (S2.1, S2.2)', () {
    testWidgets(
      'formats MM:SS cleanly and transitions from normal to urgent errorContainer styling',
      (tester) async {
        final theme = AppTheme.light;
        var remaining = 125;

        await tester.pumpWidget(
          StatefulBuilder(
            builder:
                (context, setState) => MaterialApp(
                  theme: theme,
                  home: Scaffold(
                    body: Column(
                      children: [
                        AppCountdownTimerPill(
                          remainingSeconds: remaining,
                          totalSeconds: 300,
                          urgentThresholdSeconds: 10,
                          label: 'Left',
                        ),
                        ElevatedButton(
                          onPressed: () => setState(() => remaining = 9),
                          child: const Text('Drop to 9s'),
                        ),
                      ],
                    ),
                  ),
                ),
          ),
        );

        // Normal state (02:05 > 10s).
        expect(find.text('02:05'), findsOneWidget);
        expect(find.text('Left'), findsOneWidget);
        expect(find.byIcon(Icons.timer_outlined), findsOneWidget);

        final normalContainer = tester.widget<AnimatedContainer>(
          find.descendant(
            of: find.byType(AppCountdownTimerPill),
            matching: find.byType(AnimatedContainer),
          ),
        );
        final normalDecoration = normalContainer.decoration! as BoxDecoration;
        expect(normalDecoration.color, theme.colorScheme.secondaryContainer);

        // Urgent state (00:09 <= 10s).
        await tester.tap(find.text('Drop to 9s'));
        await tester.pumpAndSettle();

        expect(find.text('00:09'), findsOneWidget);
        expect(find.byIcon(Icons.alarm_rounded), findsOneWidget);

        final urgentContainer = tester.widget<AnimatedContainer>(
          find.descendant(
            of: find.byType(AppCountdownTimerPill),
            matching: find.byType(AnimatedContainer),
          ),
        );
        final urgentDecoration = urgentContainer.decoration! as BoxDecoration;
        expect(urgentDecoration.color, theme.colorScheme.errorContainer);

        final urgentSemantics = tester.getSemantics(
          find.byType(AppCountdownTimerPill),
        );
        expect(urgentSemantics.label, contains('Urgent'));
        expect(urgentSemantics.value, '00:09');
      },
    );
  });
}
