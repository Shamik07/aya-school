import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('AppContextThreadPanel & AppThreadContextType (S4.1 ADR-P04)', () {
    test(
      'maps all 12 wire values, enum names, and fallbacks deterministically',
      () {
        const expectedWirePairs = <(AppThreadContextType, String)>[
          (AppThreadContextType.directGroup, 'direct_group'),
          (AppThreadContextType.lectureDoubt, 'lecture_doubt'),
          (AppThreadContextType.liveSession, 'live_session'),
          (AppThreadContextType.enquiry, 'enquiry'),
          (AppThreadContextType.club, 'club'),
          (AppThreadContextType.event, 'event'),
          (AppThreadContextType.news, 'news'),
          (AppThreadContextType.discuss, 'discuss'),
          (AppThreadContextType.assignTask, 'assign_task'),
          (AppThreadContextType.projectPlan, 'project_plan'),
          (AppThreadContextType.vacancy, 'vacancy'),
          (AppThreadContextType.supportFounder, 'support_founder'),
        ];

        expect(AppThreadContextType.values.length, 12);

        for (final (contextType, wire) in expectedWirePairs) {
          expect(contextType.wireValue, wire);
          expect(contextType.label.trim(), isNotEmpty);
          expect(AppThreadContextType.fromWire(wire), contextType);
          expect(
            AppThreadContextType.fromWire('  ${wire.toUpperCase()}  '),
            contextType,
          );
          expect(AppThreadContextType.fromWire(contextType.name), contextType);
        }

        expect(
          AppThreadContextType.fromWire(null),
          AppThreadContextType.directGroup,
        );
        expect(
          AppThreadContextType.fromWire(''),
          AppThreadContextType.directGroup,
        );
        expect(
          AppThreadContextType.fromWire('unknown_future_channel'),
          AppThreadContextType.directGroup,
        );
      },
    );

    testWidgets(
      'renders peer & own bubbles, DMS attachment action, delta-sync refresh, composer send, and enforces chatActive: false child-safety lock + moderator toggle',
      (tester) async {
        var chatActive = true;
        var refreshCount = 0;
        var attachPickerCount = 0;
        var openedAttachmentCount = 0;
        final sentMessages = <String>[];

        var messages = <AppThreadMessageItem>[
          AppThreadMessageItem(
            messageId: 501,
            senderName: 'Aarav Sharma',
            senderRoleLabel: 'Student',
            senderRole: AyaRoleThemeId.student,
            body: 'Could you share the prism lab worksheet?',
            timestampLabel: '09:30 AM',
            attachmentLabel: 'Lab_Attempt_Page1.jpg',
            onOpenAttachment: () => openedAttachmentCount++,
          ),
          const AppThreadMessageItem(
            messageId: 502,
            senderName: 'Dr. Kavita Iyer',
            senderRoleLabel: 'Class Teacher',
            senderRole: AyaRoleThemeId.teacher,
            body: 'Uploaded the solved worksheet below.',
            timestampLabel: '09:34 AM',
            isMe: true,
            attachmentLabel: 'Prism_Worksheet_Solutions.pdf',
          ),
        ];

        await tester.pumpWidget(
          StatefulBuilder(
            builder:
                (context, setState) => MaterialApp(
                  theme: AppTheme.light,
                  home: Scaffold(
                    body: AppContextThreadPanel(
                      contextType: AppThreadContextType.lectureDoubt,
                      title: 'Grade 10 Optics Doubts',
                      subtitle: 'Physics · Section A',
                      activeComposerRole: AyaRoleThemeId.teacher,
                      messages: messages,
                      chatActive: chatActive,
                      canModerate: true,
                      onToggleChatActive:
                          (next) => setState(() => chatActive = next),
                      onRefresh: () => refreshCount++,
                      onAttachFile: () => attachPickerCount++,
                      onSendMessage: (body) {
                        sentMessages.add(body);
                        setState(() {
                          messages = [
                            ...messages,
                            AppThreadMessageItem(
                              messageId: 503,
                              senderName: 'Dr. Kavita Iyer',
                              senderRoleLabel: 'Class Teacher',
                              body: body,
                              timestampLabel: '09:36 AM',
                              isMe: true,
                            ),
                          ];
                        });
                      },
                    ),
                  ),
                ),
          ),
        );

        // Header context badge, count, messages, and attachments render.
        expect(find.text('Lecture Doubts'), findsOneWidget);
        expect(find.text('2 messages'), findsOneWidget);
        expect(find.text('Grade 10 Optics Doubts'), findsOneWidget);
        expect(
          find.text('Could you share the prism lab worksheet?'),
          findsOneWidget,
        );
        expect(find.text('Lab_Attempt_Page1.jpg'), findsOneWidget);
        expect(find.text('Prism_Worksheet_Solutions.pdf'), findsOneWidget);
        expect(find.byType(AppRoleAvatar), findsOneWidget);
        expect(
          find.byKey(const ValueKey<String>('aya_thread_replying_as')),
          findsOneWidget,
        );
        expect(find.text('Replying as'), findsOneWidget);
        expect(find.text('Teacher'), findsOneWidget);
        expect(find.text('Class Teacher'), findsOneWidget);

        // Open DMS attachment pill fires callback.
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_thread_attachment_501')),
        );
        await tester.pump();
        expect(openedAttachmentCount, 1);

        // Refresh and attach callbacks fire.
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_thread_refresh_button')),
        );
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_thread_attach_button')),
        );
        await tester.pump();
        expect(refreshCount, 1);
        expect(attachPickerCount, 1);

        // Enter text and send message -> trims payload, appends bubble, clears composer.
        final composerFinder = find.byKey(
          const ValueKey<String>('aya_thread_composer_input'),
        );
        final sendFinder = find.byKey(
          const ValueKey<String>('aya_thread_send_button'),
        );

        await tester.enterText(
          composerFinder,
          '  Review question 4 before lab!  ',
        );
        await tester.pump();
        await tester.tap(sendFinder);
        await tester.pumpAndSettle();

        expect(sentMessages, <String>['Review question 4 before lab!']);
        expect(find.text('3 messages'), findsOneWidget);
        expect(find.text('Review question 4 before lab!'), findsOneWidget);
        expect(
          tester.widget<TextField>(composerFinder).controller!.text,
          isEmpty,
        );

        // Moderator pauses thread (`chatActive: false`) -> shows child-safety banner & locks composer.
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_thread_moderate_switch')),
        );
        await tester.pumpAndSettle();

        expect(chatActive, isFalse);
        expect(
          find.byKey(const ValueKey<String>('aya_thread_paused_banner')),
          findsOneWidget,
        );
        expect(
          find.text('Messaging is paused by a moderator for this thread'),
          findsAtLeastNWidgets(1),
        );
        expect(tester.widget<TextField>(composerFinder).enabled, isFalse);
        expect(
          tester
              .widget<IconButton>(
                find.byKey(const ValueKey<String>('aya_thread_attach_button')),
              )
              .onPressed,
          isNull,
        );
        expect(tester.widget<IconButton>(sendFinder).onPressed, isNull);

        // Moderator re-enables thread -> banner disappears and composer unlocks.
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_thread_moderate_switch')),
        );
        await tester.pumpAndSettle();
        expect(chatActive, isTrue);
        expect(
          find.byKey(const ValueKey<String>('aya_thread_paused_banner')),
          findsNothing,
        );
        expect(tester.widget<TextField>(composerFinder).enabled, isTrue);
      },
    );

    testWidgets('renders calm empty state when thread has zero messages', (
      tester,
    ) async {
      await tester.pumpWidget(
        MaterialApp(
          theme: AppTheme.dark,
          home: const Scaffold(
            body: AppContextThreadPanel(
              contextType: AppThreadContextType.supportFounder,
              title: 'Principal Support Escalation',
              messages: <AppThreadMessageItem>[],
            ),
          ),
        ),
      );

      expect(find.text('Support & Founder Desk'), findsOneWidget);
      expect(find.text('0 messages'), findsOneWidget);
      expect(find.text('No messages yet'), findsOneWidget);
    });
  });

  group('AppFlipNewspaperReader (S4.3 Campus Buzz / School News)', () {
    const samplePages = <AppNewspaperPageData>[
      AppNewspaperPageData(
        pageNumber: 1,
        kicker: 'Cover Story',
        headline: 'Solar Microgrid Powers Science Block',
        authorByline: 'By Meera Krishnan · Grade 12',
        body: 'Students logged live kilowatt telemetry across 48 roof panels.',
        mediaPreview: SizedBox(
          height: 80,
          child: Center(child: Text('COVER_PHOTO_SLOT')),
        ),
      ),
      AppNewspaperPageData(
        pageNumber: 2,
        kicker: 'Sports Desk',
        headline: 'Inter-House Track Meet Sets Relay Record',
        authorByline: 'By Rohan Das · Grade 10',
        body: 'Agni House shaved 1.4 seconds off the 4x100m school record.',
      ),
      AppNewspaperPageData(
        pageNumber: 3,
        kicker: 'Editorial',
        headline: 'Library Opens Student Maker Corner',
        authorByline: 'By Editorial Board',
        body: '3D origami kits and electronics breadboards are now open daily.',
      ),
    ];

    testWidgets(
      'flips forward and backward across multi-page articles via buttons and arrow keys and fires like/favorite callbacks',
      (tester) async {
        var isLiked = false;
        var likeCount = 19;
        var isFavorite = false;
        final visitedPages = <int>[];

        await tester.pumpWidget(
          StatefulBuilder(
            builder:
                (context, setState) => MaterialApp(
                  theme: AppTheme.light,
                  home: Scaffold(
                    body: SingleChildScrollView(
                      child: AppFlipNewspaperReader(
                        autofocus: true,
                        editionTitle: 'CAMPUS BUZZ',
                        issueSubtitle: 'Issue #18 · Winter Edition',
                        statusLabel: 'Published',
                        pages: samplePages,
                        isLiked: isLiked,
                        likeCount: likeCount,
                        isFavorite: isFavorite,
                        onPageChanged: visitedPages.add,
                        onToggleLike: (next) {
                          setState(() {
                            isLiked = next;
                            likeCount += next ? 1 : -1;
                          });
                        },
                        onToggleFavorite:
                            (next) => setState(() => isFavorite = next),
                      ),
                    ),
                  ),
                ),
          ),
        );

        // Page 1 initial state.
        expect(find.text('CAMPUS BUZZ'), findsOneWidget);
        expect(find.text('Issue #18 · Winter Edition'), findsOneWidget);
        expect(find.text('Published'), findsOneWidget);
        expect(find.text('Page 1 of 3'), findsNWidgets(2));
        expect(
          find.text('Solar Microgrid Powers Science Block'),
          findsOneWidget,
        );
        expect(find.text('COVER_PHOTO_SLOT'), findsOneWidget);

        // Like and Bookmark callbacks toggle state.
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_newspaper_like_button')),
        );
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_newspaper_favorite_button')),
        );
        await tester.pump();
        expect(isLiked, isTrue);
        expect(likeCount, 20);
        expect(find.text('20'), findsOneWidget);
        expect(isFavorite, isTrue);

        // Flip forward to Page 2 via Next Page button (exercises 240ms 3D turn).
        final nextBtn = find.byKey(
          const ValueKey<String>('aya_newspaper_next_button'),
        );
        final prevBtn = find.byKey(
          const ValueKey<String>('aya_newspaper_prev_button'),
        );
        await tester.ensureVisible(nextBtn);
        await tester.tap(nextBtn);
        await tester.pump(const Duration(milliseconds: 120));
        await tester.pumpAndSettle();

        expect(visitedPages, <int>[1]);
        expect(find.text('Page 2 of 3'), findsNWidgets(2));
        expect(
          find.text('Inter-House Track Meet Sets Relay Record'),
          findsOneWidget,
        );

        // Flip forward to Page 3 via Right Arrow key.
        await tester.sendKeyEvent(LogicalKeyboardKey.arrowRight);
        await tester.pumpAndSettle();
        expect(visitedPages, <int>[1, 2]);
        expect(find.text('Page 3 of 3'), findsNWidgets(2));
        expect(find.text('Library Opens Student Maker Corner'), findsOneWidget);

        // Flip backward to Page 2 via Left Arrow key, then Page 1 via Previous Page button.
        await tester.sendKeyEvent(LogicalKeyboardKey.arrowLeft);
        await tester.pumpAndSettle();
        expect(visitedPages, <int>[1, 2, 1]);
        expect(find.text('Page 2 of 3'), findsNWidgets(2));

        await tester.ensureVisible(prevBtn);
        await tester.tap(prevBtn);
        await tester.pumpAndSettle();
        expect(visitedPages, <int>[1, 2, 1, 0]);
        expect(
          find.text('Solar Microgrid Powers Science Block'),
          findsOneWidget,
        );
      },
    );
  });

  group('AppPollCard (S4.3 Discuss & ReviewDiscuss)', () {
    const baseOptions = <AppPollOptionItem>[
      AppPollOptionItem(
        id: 'opt_astro',
        label: 'Night Sky Astronomy Camp',
        voteCount: 45,
        percentage: 45,
      ),
      AppPollOptionItem(
        id: 'opt_debate',
        label: 'Inter-School Parliamentary Debate',
        voteCount: 35,
        percentage: 35,
      ),
      AppPollOptionItem(
        id: 'opt_garden',
        label: 'Permaculture Kitchen Garden',
        voteCount: 20,
        percentage: 20,
      ),
    ];

    testWidgets(
      'votes on options, renders percentage bars, fires favorite/comments/flag, and executes ReviewDiscuss moderation actions at 360px mobile and 1200px desktop widths with zero overflow',
      (tester) async {
        String? selectedOptionId = 'opt_astro';
        var isFavorite = false;
        var commentOpens = 0;
        var flagCount = 0;
        var approveCount = 0;
        var hideCount = 0;
        final voteHistory = <String>[];

        Future<void> pumpSuiteAtWidth(double width) async {
          await tester.binding.setSurfaceSize(Size(width, 1100));
          addTearDown(() => tester.binding.setSurfaceSize(null));

          await tester.pumpWidget(
            StatefulBuilder(
              builder:
                  (context, setState) => MaterialApp(
                    theme: AppTheme.light,
                    home: Scaffold(
                      body: SingleChildScrollView(
                        padding: const EdgeInsets.all(16),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.stretch,
                          children: [
                            AppPollCard(
                              categoryLabel: 'Student Council',
                              authorLabel: 'Ananya Verma',
                              authorRoleKey: 'student',
                              dateLabel: 'Today',
                              questionTitle:
                                  'Which Saturday enrichment club should launch next month?',
                              body:
                                  'Select one option. Results guide Term 2 budget.',
                              options: baseOptions,
                              selectedOptionId: selectedOptionId,
                              isFavorite: isFavorite,
                              commentCount: 14,
                              isFlagged: true,
                              flagReasonLabel: 'Reported for duplicate topic',
                              showModerationActions: true,
                              onVote: (optionId) {
                                voteHistory.add(optionId);
                                setState(() => selectedOptionId = optionId);
                              },
                              onToggleFavorite:
                                  (next) => setState(() => isFavorite = next),
                              onOpenComments: () => commentOpens++,
                              onFlag: () => flagCount++,
                              onApproveModeration: () => approveCount++,
                              onHideModeration: () => hideCount++,
                            ),
                            const SizedBox(height: 16),
                            AppFlipNewspaperReader(
                              editionTitle: 'CAMPUS BUZZ',
                              issueSubtitle: 'Issue #18 · Winter Edition',
                              likeCount: 12,
                              onToggleLike: (_) {},
                              onToggleFavorite: (_) {},
                              pages: const <AppNewspaperPageData>[
                                AppNewspaperPageData(
                                  pageNumber: 1,
                                  kicker: 'Campus',
                                  headline:
                                      'Botanical Walk Catalogues 60 Native Trees',
                                  authorByline: 'By Eco Club',
                                  body:
                                      'QR plaques link each tree to student notes.',
                                ),
                              ],
                            ),
                            const SizedBox(height: 16),
                            AppContextThreadPanel(
                              contextType: AppThreadContextType.discuss,
                              title: 'Saturday Enrichment Club Poll Thread',
                              subtitle: 'Student Council · 14 replies',
                              chatActive: false,
                              canModerate: true,
                              onToggleChatActive: (_) {},
                              onRefresh: () {},
                              onAttachFile: () {},
                              onSendMessage: (_) {},
                              messages: const <AppThreadMessageItem>[
                                AppThreadMessageItem(
                                  messageId: 1,
                                  senderName:
                                      'Raghavendra Subramanian-Chodankar',
                                  senderRoleLabel: 'Senior Faculty Coordinator',
                                  body: 'Telescope trip logistics are ready.',
                                  timestampLabel: '11:20 AM',
                                  attachmentLabel:
                                      'Observatory_Safety_And_Consent_Circular_2026.pdf',
                                ),
                              ],
                            ),
                          ],
                        ),
                      ),
                    ),
                  ),
            ),
          );
          await tester.pumpAndSettle();
          expect(tester.takeException(), isNull);
        }

        // 1. Mobile 360px layout + ultra-narrow 300px check (zero RenderFlex overflow).
        await pumpSuiteAtWidth(300);
        await pumpSuiteAtWidth(360);

        // Percentage figures, total votes, and FractionallySizedBox widthFactors.
        expect(find.text('100 votes'), findsOneWidget);
        expect(find.text('45 · 45%'), findsOneWidget);
        expect(find.text('35 · 35%'), findsOneWidget);
        expect(find.text('20 · 20%'), findsOneWidget);

        final fillAstro = tester.widget<FractionallySizedBox>(
          find.byKey(const ValueKey<String>('aya_poll_fill_opt_astro')),
        );
        final fillDebate = tester.widget<FractionallySizedBox>(
          find.byKey(const ValueKey<String>('aya_poll_fill_opt_debate')),
        );
        expect(fillAstro.widthFactor, closeTo(0.45, 0.001));
        expect(fillDebate.widthFactor, closeTo(0.35, 0.001));
        expect(
          find.byKey(const ValueKey<String>('aya_poll_selected_opt_astro')),
          findsOneWidget,
        );

        // Vote on second option -> updates selection checkmark and callback.
        final debateOption = find.byKey(
          const ValueKey<String>('aya_poll_option_opt_debate'),
        );
        await tester.ensureVisible(debateOption);
        await tester.tap(debateOption);
        await tester.pumpAndSettle();
        expect(voteHistory, <String>['opt_debate']);
        expect(
          find.byKey(const ValueKey<String>('aya_poll_selected_opt_debate')),
          findsOneWidget,
        );

        // Footer actions: comments, favorite, flag.
        final commentsBtn = find.byKey(
          const ValueKey<String>('aya_poll_comments_button'),
        );
        await tester.ensureVisible(commentsBtn);
        await tester.tap(commentsBtn);
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_poll_favorite_button')),
        );
        await tester.tap(
          find.byKey(const ValueKey<String>('aya_poll_flag_button')),
        );
        await tester.pump();
        expect(commentOpens, 1);
        expect(isFavorite, isTrue);
        expect(flagCount, 1);

        // ReviewDiscuss moderation actions: Approve & Keep / Hide Flagged Post.
        final approveBtn = find.byKey(
          const ValueKey<String>('aya_poll_approve_button'),
        );
        final hideBtn = find.byKey(
          const ValueKey<String>('aya_poll_hide_button'),
        );
        expect(find.text('Approve & Keep'), findsOneWidget);
        expect(find.text('Hide Flagged Post'), findsOneWidget);

        await tester.ensureVisible(approveBtn);
        await tester.tap(approveBtn);
        await tester.ensureVisible(hideBtn);
        await tester.tap(hideBtn);
        await tester.pump();
        expect(approveCount, 1);
        expect(hideCount, 1);

        // 2. Desktop 1200px layout (zero RenderFlex overflow).
        await pumpSuiteAtWidth(1200);
        expect(find.text('Approve & Keep'), findsOneWidget);
        expect(find.text('Hide Flagged Post'), findsOneWidget);
      },
    );
  });
}
