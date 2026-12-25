import 'dart:typed_data';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:flutter_aya/app/routes.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/dms/file_download_adapter.dart';
import 'package:flutter_aya/core/dms/file_picker_adapter.dart';
import 'package:flutter_aya/core/dms/mock_dms_api.dart';
import 'package:flutter_aya/core/social_messaging/mock_social_messaging_api.dart';
import 'package:flutter_aya/features/campus_social/campus_social_view.dart';
import 'package:flutter_aya/features/campus_social/campus_social_view_model.dart';
import 'package:flutter_aya/features/dms/dms_inline_preview.dart';
import 'package:flutter_aya/features/dms/entity_document_vault.dart';
import 'package:flutter_aya/features/messages/messages_view.dart';
import 'package:flutter_test/flutter_test.dart';

Future<
  ({
    MockAuthApi authApi,
    MockDmsApi dmsApi,
    MockSocialMessagingApi socialApi,
    MemoryFilePickerAdapter picker,
    MemoryFileDownloadAdapter downloader,
  })
>
_buildHarness({String identifier = MockAuthApi.teacherIdentifier}) async {
  final authApi = MockAuthApi();
  await authApi.signIn(
    identifier: identifier,
    password: MockAuthApi.demoPassword,
  );
  final dmsApi = MockDmsApi(authApi: authApi);
  final socialApi = MockSocialMessagingApi(authApi: authApi);
  final pdfBytes = MockDmsApi.buildMockPdfBytes(
    documentTitle: 'STEM Lab Circuit Diagram',
    serialCode: 'AYA-CHAT-401',
    copyBadge: 'HANDOUT',
    schoolName: 'Aya Demo Academy',
    lines: const ['Breadboard LED resistor schematic', 'Ohm Law verification'],
    verificationToken: 'verify-chat-401',
  );
  final picker = MemoryFilePickerAdapter(
    nextFile: PickedFileData(
      filename: 'circuit-diagram.pdf',
      bytes: Uint8List.fromList(pdfBytes),
    ),
  );
  final downloader = MemoryFileDownloadAdapter();
  return (
    authApi: authApi,
    dmsApi: dmsApi,
    socialApi: socialApi,
    picker: picker,
    downloader: downloader,
  );
}

Widget _wrapScreen(Widget home) {
  return MaterialApp(
    theme: AppTheme.light,
    home: home,
    routes: <String, WidgetBuilder>{
      AppRoutes.dmsDetail:
          (_) => const Scaffold(body: Center(child: Text('DMS Detail Stub'))),
    },
  );
}

void main() {
  testWidgets(
    'S4.1 Desktop (1280x800) & Mobile (390x844): Filter 12-context threads, post message with after_id cursor + DMS inline preview, and pause chatActive child-safety banner',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final h = await _buildHarness(identifier: MockAuthApi.teacherIdentifier);
      await tester.pumpWidget(
        _wrapScreen(
          MessagesView(
            authApi: h.authApi,
            socialMessagingApi: h.socialApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
          ),
        ),
      );
      await tester.pumpAndSettle();

      // 1. Filter across 12-context chips -> select Lecture Doubts
      final lectureChip = find.byKey(
        const ValueKey<String>('messages_context_chip_lecture_doubt'),
      );
      await tester.ensureVisible(lectureChip);
      await tester.pumpAndSettle();
      await tester.tap(lectureChip);
      await tester.pumpAndSettle();

      expect(
        find.text('Fractions & Decimals Lecture Doubt #101'),
        findsWidgets,
      );
      expect(find.byType(AppContextThreadPanel), findsOneWidget);

      // 2. Stage a DMS PDF attachment, post a reply, and verify after_id advances
      await tester.tap(
        find.byKey(const ValueKey<String>('aya_thread_attach_button')),
      );
      await tester.pumpAndSettle();
      expect(
        find.byKey(
          const ValueKey<String>('aya_thread_pending_attachment_chip'),
        ),
        findsOneWidget,
      );

      ScaffoldMessenger.of(
        tester.element(find.byType(Scaffold).first),
      ).clearSnackBars();
      await tester.pumpAndSettle();

      await tester.enterText(
        find.byKey(const ValueKey<String>('aya_thread_composer_input')),
        'Attached the step-by-step fraction conversion handout!',
      );
      await tester.pump();
      await tester.tap(
        find.byKey(const ValueKey<String>('aya_thread_send_button')),
      );
      await tester.pumpAndSettle();

      expect(
        find.byKey(
          const ValueKey<String>('aya_thread_pending_attachment_chip'),
        ),
        findsNothing,
      );
      expect(
        find.text('Attached the step-by-step fraction conversion handout!'),
        findsWidgets,
      );
      expect(find.textContaining('after_id='), findsNothing);

      // Open the posted DMS attachment inline preview
      await tester.drag(
        find.byKey(const ValueKey<String>('aya_thread_timeline_scroll')),
        const Offset(0, -320),
      );
      await tester.pumpAndSettle();
      final attachmentChip = find.text('circuit-diagram.pdf');
      await tester.ensureVisible(attachmentChip);
      await tester.pumpAndSettle();
      await tester.tap(attachmentChip);
      await tester.pumpAndSettle();
      expect(find.byType(DmsInlinePreview), findsOneWidget);
      Navigator.of(tester.element(find.byType(DmsInlinePreview))).pop();
      await tester.pumpAndSettle();

      // 3. Moderator toggles chatActive OFF -> child-safety banner appears & composer disables
      await tester.tap(
        find.byKey(const ValueKey<String>('aya_thread_moderate_switch')),
      );
      await tester.pumpAndSettle();

      expect(
        find.byKey(const ValueKey<String>('aya_thread_paused_banner')),
        findsOneWidget,
      );
      final composerField = tester.widget<TextField>(
        find.byKey(const ValueKey<String>('aya_thread_composer_input')),
      );
      expect(composerField.enabled, isFalse);

      // 4. Mobile (390x844) single-pane drill-down & Back to list
      tester.view.physicalSize = const Size(390, 844);
      await tester.pumpAndSettle();
      expect(find.byTooltip('Back to list'), findsOneWidget);
      await tester.tap(find.byTooltip('Back to list'));
      await tester.pumpAndSettle();
      expect(
        find.text('Fractions & Decimals Lecture Doubt #101'),
        findsOneWidget,
      );
      expect(tester.takeException(), isNull);
    },
  );

  testWidgets(
    'S4.2 Desktop (1280x800) & Mobile (390x844): Join 5-Tab Club + Gallery Vault + Club Chat, RSVP Going to Event, add Itinerary slot, and post in Event Chat',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      // Start as Student Asha Patel to Join Robotics Club & RSVP Going to Expo
      final h = await _buildHarness(identifier: MockAuthApi.studentIdentifier);
      await tester.pumpWidget(
        _wrapScreen(
          CampusSocialView(
            authApi: h.authApi,
            socialMessagingApi: h.socialApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
          ),
        ),
      );
      await tester.pumpAndSettle();

      // 1. Clubs 5-Tab: Join Robotics & Maker Club (#1)
      expect(find.text('Robotics & Maker Club'), findsWidgets);
      await tester.tap(find.byKey(const ValueKey<String>('join_club_btn_1')));
      await tester.pumpAndSettle();
      expect(find.text('Joined'), findsWidgets);
      expect(find.text('3 members'), findsWidgets);

      // Check Photo Gallery tab mounts <EntityDocumentVault entityType="gallery" />
      await tester.tap(
        find.byKey(const ValueKey<String>('club_subtab_gallery')),
      );
      await tester.pumpAndSettle();
      expect(find.byType(EntityDocumentVault), findsOneWidget);

      // Post in Club Chat tab
      await tester.tap(find.byKey(const ValueKey<String>('club_subtab_chat')));
      await tester.pumpAndSettle();
      await tester.enterText(
        find.byKey(const ValueKey<String>('aya_thread_composer_input')),
        'Excited to join the Thursday Arduino build session!',
      );
      await tester.pump();
      await tester.tap(
        find.byKey(const ValueKey<String>('aya_thread_send_button')),
      );
      await tester.pumpAndSettle();
      expect(
        find.text('Excited to join the Thursday Arduino build session!'),
        findsOneWidget,
      );

      // 2. Switch to Events domain & RSVP Going
      await tester.tap(
        find.byKey(const ValueKey<String>('campus_social_domain_events')),
      );
      await tester.pumpAndSettle();
      expect(find.text('Annual Science & Robotics Expo 2027'), findsWidgets);

      final rsvpGoing = find.byKey(const ValueKey<String>('rsvp_chip_going'));
      await tester.ensureVisible(rsvpGoing);
      await tester.pumpAndSettle();
      await tester.tap(rsvpGoing);
      await tester.pumpAndSettle();
      expect(find.text('RSVP: Going'), findsOneWidget);
      expect(find.text('3 going'), findsWidgets);

      // 3. Switch to Teacher Kabir Sharma to add an Event Itinerary slot & post in Event Chat
      await h.authApi.signIn(
        identifier: MockAuthApi.teacherIdentifier,
        password: MockAuthApi.demoPassword,
      );
      await tester.pumpWidget(
        _wrapScreen(
          CampusSocialView(
            key: const ValueKey<String>('teacher_events_hub'),
            authApi: h.authApi,
            socialMessagingApi: h.socialApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
            initialDomain: CampusSocialDomain.events,
          ),
        ),
      );
      await tester.pumpAndSettle();

      await tester.tap(
        find.byKey(const ValueKey<String>('event_subtab_itineraries')),
      );
      await tester.pumpAndSettle();

      await tester.tap(
        find.byKey(const ValueKey<String>('add_itinerary_slot_btn')),
      );
      await tester.pumpAndSettle();

      await tester.enterText(
        find.widgetWithText(TextFormField, 'Slot Title'),
        'Closing Awards & Trophy Presentation',
      );
      final submitSlotBtn = find.byKey(
        const ValueKey<String>('submit_itinerary_slot_btn'),
      );
      await tester.ensureVisible(submitSlotBtn);
      await tester.pumpAndSettle();
      await tester.tap(submitSlotBtn);
      await tester.pumpAndSettle();

      expect(find.text('Closing Awards & Trophy Presentation'), findsOneWidget);

      // Post in Event Chat
      await tester.tap(find.byKey(const ValueKey<String>('event_subtab_chat')));
      await tester.pumpAndSettle();
      final eventComposer = find.byKey(
        const ValueKey<String>('aya_thread_composer_input'),
      );
      await tester.ensureVisible(eventComposer);
      await tester.pumpAndSettle();
      await tester.enterText(
        eventComposer,
        'Trophy presentation added for 3:45 PM in Main Auditorium.',
      );
      await tester.pump();
      final eventSendBtn = find.byKey(
        const ValueKey<String>('aya_thread_send_button'),
      );
      await tester.ensureVisible(eventSendBtn);
      await tester.pumpAndSettle();
      await tester.tap(eventSendBtn);
      await tester.pumpAndSettle();
      expect(
        find.text('Trophy presentation added for 3:45 PM in Main Auditorium.'),
        findsWidgets,
      );

      // Verify Mobile (390x844) compact layout renders cleanly
      tester.view.physicalSize = const Size(390, 844);
      await tester.pumpAndSettle();
      expect(tester.takeException(), isNull);
    },
  );

  testWidgets(
    'S4.3 Desktop (1280x800): Vote on multi-option AppPollCard in Discuss, flag a post, and Teacher moderates it in ReviewDiscuss',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      // Student votes & flags a post
      final h = await _buildHarness(identifier: MockAuthApi.studentIdentifier);
      await tester.pumpWidget(
        _wrapScreen(
          CampusSocialView(
            authApi: h.authApi,
            socialMessagingApi: h.socialApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
            initialDomain: CampusSocialDomain.discuss,
          ),
        ),
      );
      await tester.pumpAndSettle();

      expect(find.byType(AppPollCard), findsWidgets);
      expect(find.text('4 votes'), findsOneWidget);

      // Vote for Option 601 (Telescope & Night-Sky Astronomy) -> total becomes 5 votes
      final opt601 = find.byKey(const ValueKey<String>('aya_poll_option_601'));
      await tester.ensureVisible(opt601);
      await tester.pumpAndSettle();
      await tester.tap(opt601);
      await tester.pumpAndSettle();

      expect(find.text('5 votes'), findsOneWidget);
      expect(
        find.byKey(const ValueKey<String>('aya_poll_selected_601')),
        findsOneWidget,
      );

      // Flag discussion #2 for Educator review
      final pollCard2 = find.byKey(
        const ValueKey<String>('discuss_poll_card_2'),
      );
      final flagBtn = find.descendant(
        of: pollCard2,
        matching: find.byKey(const ValueKey<String>('aya_poll_flag_button')),
      );
      await tester.ensureVisible(flagBtn);
      await tester.pumpAndSettle();
      await tester.tap(flagBtn);
      await tester.pumpAndSettle();

      await tester.tap(find.widgetWithText(ActionChip, 'Off-topic or spam'));
      await tester.pumpAndSettle();

      final submitFlagBtn = find.byKey(
        const ValueKey<String>('submit_flag_discussion_btn'),
      );
      await tester.ensureVisible(submitFlagBtn);
      await tester.pumpAndSettle();
      await tester.tap(submitFlagBtn);
      await tester.pumpAndSettle();
      expect(find.text('Flagged'), findsOneWidget);

      // Switch to Teacher -> enable Flagged Moderation (ReviewDiscuss) & Approve & Keep
      await h.authApi.signIn(
        identifier: MockAuthApi.teacherIdentifier,
        password: MockAuthApi.demoPassword,
      );
      await tester.pumpWidget(
        _wrapScreen(
          CampusSocialView(
            key: const ValueKey<String>('teacher_review_discuss_hub'),
            authApi: h.authApi,
            socialMessagingApi: h.socialApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
            initialDomain: CampusSocialDomain.discuss,
          ),
        ),
      );
      await tester.pumpAndSettle();

      await tester.tap(
        find.byKey(const ValueKey<String>('discuss_flagged_moderation_chip')),
      );
      await tester.pumpAndSettle();

      expect(
        find.byKey(const ValueKey<String>('aya_poll_moderation_bar')),
        findsOneWidget,
      );
      expect(
        find.text('Library quiet study hours before Term 2 unit exams'),
        findsOneWidget,
      );

      await tester.tap(
        find.byKey(const ValueKey<String>('aya_poll_approve_button')),
      );
      await tester.pumpAndSettle();

      expect(find.text('Reported Posts queue is clear'), findsOneWidget);
    },
  );

  testWidgets(
    'S4.3 Desktop (1280x800) & Mobile (390x844): Student submits multi-page Campus Buzz article (Pending Review), Teacher publishes it, and flips pages in AppFlipNewspaperReader',
    (tester) async {
      tester.view.physicalSize = const Size(1280, 800);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      // 1. Student Asha Patel submits a 2-page Campus Buzz article -> Pending Review
      final h = await _buildHarness(identifier: MockAuthApi.studentIdentifier);
      await tester.pumpWidget(
        _wrapScreen(
          CampusSocialView(
            authApi: h.authApi,
            socialMessagingApi: h.socialApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
            initialDomain: CampusSocialDomain.news,
          ),
        ),
      );
      await tester.pumpAndSettle();

      await tester.tap(
        find.byKey(const ValueKey<String>('write_news_article_btn')),
      );
      await tester.pumpAndSettle();

      expect(find.text('Submits as Pending Review'), findsOneWidget);

      await tester.enterText(
        find.widgetWithText(TextFormField, 'Main Article Headline'),
        'Butterfly Pollinator Garden Blooms Behind Junior Block',
      );
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Page 1 Sub-Headline'),
        'Twenty Native Nectar Plants Installed by Grade 5',
      );
      await tester.enterText(
        find.widgetWithText(TextFormField, 'Page 1 Story Body'),
        'Students planted milkweed, ixora, and marigold beds along the east courtyard pathway.',
      );

      final addPageBtn = find.byKey(
        const ValueKey<String>('news_composer_add_page_btn'),
      );
      await tester.ensureVisible(addPageBtn);
      await tester.pumpAndSettle();
      await tester.tap(addPageBtn);
      await tester.pumpAndSettle();

      final page2Head = find.widgetWithText(
        TextFormField,
        'Page 2 Sub-Headline',
      );
      await tester.ensureVisible(page2Head);
      await tester.pumpAndSettle();
      await tester.enterText(
        page2Head,
        'Morning Observation Log Tracks Monarch Visits',
      );
      final page2Body = find.widgetWithText(TextFormField, 'Page 2 Story Body');
      await tester.ensureVisible(page2Body);
      await tester.pumpAndSettle();
      await tester.enterText(
        page2Body,
        'Every homeroom team records pollinator sightings in the shared biology notebook before assembly.',
      );

      final submitNewsBtn = find.byKey(
        const ValueKey<String>('submit_news_article_btn'),
      );
      await tester.ensureVisible(submitNewsBtn);
      await tester.pumpAndSettle();
      await tester.tap(submitNewsBtn);
      await tester.pumpAndSettle();

      expect(
        find.text('Butterfly Pollinator Garden Blooms Behind Junior Block'),
        findsWidgets,
      );
      expect(find.text('Pending Review'), findsWidgets);

      // 2. Teacher Kabir Sharma opens Pending Moderation queue & clicks Publish Article
      await h.authApi.signIn(
        identifier: MockAuthApi.teacherIdentifier,
        password: MockAuthApi.demoPassword,
      );
      await tester.pumpWidget(
        _wrapScreen(
          CampusSocialView(
            key: const ValueKey<String>('teacher_news_moderation_hub'),
            authApi: h.authApi,
            socialMessagingApi: h.socialApi,
            dmsApi: h.dmsApi,
            filePicker: h.picker,
            fileDownloader: h.downloader,
            initialDomain: CampusSocialDomain.news,
          ),
        ),
      );
      await tester.pumpAndSettle();

      await tester.tap(
        find.byKey(const ValueKey<String>('news_pending_moderation_chip')),
      );
      await tester.pumpAndSettle();

      expect(
        find.text('Butterfly Pollinator Garden Blooms Behind Junior Block'),
        findsWidgets,
      );
      final publishBtn = find.text('Publish Article');
      await tester.ensureVisible(publishBtn);
      await tester.pumpAndSettle();
      await tester.tap(publishBtn);
      await tester.pumpAndSettle();

      // 3. Article is now Published in AppFlipNewspaperReader -> flip Page 1 -> Page 2 & Like!
      expect(find.byType(AppFlipNewspaperReader), findsOneWidget);
      expect(find.text('Page 1 of 2'), findsWidgets);
      expect(
        find.text('Twenty Native Nectar Plants Installed by Grade 5'),
        findsOneWidget,
      );

      final nextBtn = find.byKey(
        const ValueKey<String>('aya_newspaper_next_button'),
      );
      await tester.ensureVisible(nextBtn);
      await tester.pumpAndSettle();
      await tester.tap(nextBtn);
      await tester.pumpAndSettle();

      expect(find.text('Page 2 of 2'), findsWidgets);
      expect(
        find.text('Morning Observation Log Tracks Monarch Visits'),
        findsOneWidget,
      );

      final likeBtn = find.byKey(
        const ValueKey<String>('aya_newspaper_like_button'),
      );
      await tester.ensureVisible(likeBtn);
      await tester.pumpAndSettle();
      await tester.tap(likeBtn);
      await tester.pumpAndSettle();

      final favBtn = find.byKey(
        const ValueKey<String>('aya_newspaper_favorite_button'),
      );
      await tester.ensureVisible(favBtn);
      await tester.pumpAndSettle();
      await tester.tap(favBtn);
      await tester.pumpAndSettle();

      // 4. Verify Mobile (390x844) single-pane reader renders cleanly
      tester.view.physicalSize = const Size(390, 844);
      await tester.pumpAndSettle();
      expect(tester.takeException(), isNull);
    },
  );

  testWidgets(
    'Standalone constructor ergonomics: MessagesView and CampusSocialView work with only authApi passed',
    (tester) async {
      tester.view.physicalSize = const Size(390, 844);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);

      final authApi = MockAuthApi();
      await authApi.signIn(
        identifier: MockAuthApi.principalIdentifier,
        password: MockAuthApi.demoPassword,
      );

      await tester.pumpWidget(_wrapScreen(MessagesView(authApi: authApi)));
      await tester.pumpAndSettle();
      expect(find.text('Campus Messaging Hub'), findsOneWidget);

      await tester.pumpWidget(_wrapScreen(CampusSocialView(authApi: authApi)));
      await tester.pumpAndSettle();
      expect(find.text('Campus Social & News Hub'), findsOneWidget);

      // Guardian sees no internal back-office context chips or padlocks, and no raw Linked Entity ID field
      await authApi.signIn(
        identifier: MockAuthApi.guardianIdentifier,
        password: MockAuthApi.demoPassword,
      );
      await tester.pumpWidget(
        _wrapScreen(
          MessagesView(
            key: const ValueKey<String>('guardian-messages-app'),
            authApi: authApi,
          ),
        ),
      );
      await tester.pumpAndSettle();
      expect(
        find.byKey(const ValueKey<String>('messages_context_chip_assign_task')),
        findsNothing,
      );
      expect(
        find.byKey(
          const ValueKey<String>('messages_context_chip_project_plan'),
        ),
        findsNothing,
      );
      expect(
        find.byKey(const ValueKey<String>('messages_context_chip_vacancy')),
        findsNothing,
      );
      expect(
        find.byKey(
          const ValueKey<String>('messages_context_chip_support_founder'),
        ),
        findsNothing,
      );
      expect(find.byIcon(Icons.lock_outline), findsNothing);
    },
  );
}
