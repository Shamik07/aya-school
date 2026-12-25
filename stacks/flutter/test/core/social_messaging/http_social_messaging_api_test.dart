import 'dart:convert';

import 'package:aya_ui/aya_ui.dart';
import 'package:flutter_aya/core/api/api_exception.dart';
import 'package:flutter_aya/core/api/aya_api_client.dart';
import 'package:flutter_aya/core/auth/mock_auth_api.dart';
import 'package:flutter_aya/core/social_messaging/http_social_messaging_api.dart';
import 'package:flutter_aya/core/social_messaging/mock_social_messaging_api.dart';
import 'package:flutter_aya/core/social_messaging/social_messaging_models.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  group('HttpSocialMessagingApi (S4.1, S4.2, S4.3)', () {
    test(
      'verifies S4.1 12-Context Thread Engine (list, create, after_id delta-sync, post + attachment, moderation & 403 thread_chat_disabled)',
      () async {
        String? capturedContextQuery;
        String? capturedAfterId;
        Map<String, dynamic>? capturedCreateBody;
        Map<String, dynamic>? capturedPostBody;
        Map<String, dynamic>? capturedModerationBody;
        var chatPaused = false;

        final mockHttp = MockClient((request) async {
          final route = '${request.method} ${request.url.path}';
          switch (route) {
            case 'GET /api/v1/threads':
              capturedContextQuery =
                  request.url.queryParameters['context_type'];
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'threads': [
                    {
                      'thread_id': 11,
                      'school_id': 1,
                      'context_type': capturedContextQuery ?? 'lecture_doubt',
                      'context_id': 101,
                      'title': 'Fractions Doubt #101',
                      'chat_active': true,
                      'message_count': 2,
                      'last_message_preview': 'Multiply by 10^n',
                      'updated_at': '2026-12-21T09:00:00Z',
                    },
                  ],
                }),
                200,
              );

            case 'POST /api/v1/threads':
              capturedCreateBody =
                  jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'thread': {
                    'thread_id': 25,
                    'school_id': 1,
                    'context_type': capturedCreateBody!['context_type'],
                    'context_id': 901,
                    'title': capturedCreateBody!['title'],
                    'chat_active': true,
                    'message_count': 1,
                    'last_message_preview':
                        capturedCreateBody!['initial_message'],
                  },
                }),
                201,
              );

            case 'GET /api/v1/threads/lecture_doubt/101/messages':
              capturedAfterId = request.url.queryParameters['after_id'];
              return http.Response(
                jsonEncode({
                  'thread': {
                    'thread_id': 11,
                    'school_id': 1,
                    'context_type': 'lecture_doubt',
                    'context_id': 101,
                    'title': 'Fractions Doubt #101',
                    'chat_active': !chatPaused,
                    'message_count': 3,
                  },
                  'messages': [
                    {
                      'message_id': 503,
                      'thread_id': 11,
                      'sender_prime_id': 104,
                      'sender_name': 'Kabir Sharma',
                      'sender_role': 'teacher',
                      'body': 'Check worksheet page 4.',
                      'attachment_document_id': 77,
                      'created_at': '2026-12-21T09:10:00Z',
                    },
                  ],
                  'latest_id': 503,
                }),
                200,
              );

            case 'POST /api/v1/threads/lecture_doubt/101/messages':
              if (chatPaused) {
                return http.Response(
                  jsonEncode({
                    'error': {
                      'code': 'thread_chat_disabled',
                      'message':
                          'Messaging is currently disabled on this thread',
                    },
                  }),
                  403,
                );
              }
              capturedPostBody =
                  jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'thread': {
                    'thread_id': 11,
                    'school_id': 1,
                    'context_type': 'lecture_doubt',
                    'context_id': 101,
                    'title': 'Fractions Doubt #101',
                    'chat_active': true,
                    'message_count': 4,
                    'last_message_preview': capturedPostBody!['body'],
                  },
                  'message': {
                    'message_id': 504,
                    'thread_id': 11,
                    'sender_prime_id': 101,
                    'sender_name': 'Asha Patel',
                    'sender_role': 'student',
                    'body': capturedPostBody!['body'],
                    'attachment_document_id':
                        capturedPostBody!['attachment_document_id'],
                    'created_at': '2026-12-21T09:12:00Z',
                  },
                  'latest_id': 504,
                }),
                201,
              );

            case 'PATCH /api/v1/threads/lecture_doubt/101/moderation':
              capturedModerationBody =
                  jsonDecode(request.body) as Map<String, dynamic>;
              chatPaused = !(capturedModerationBody!['chat_active'] as bool);
              return http.Response(
                jsonEncode({
                  'thread': {
                    'thread_id': 11,
                    'school_id': 1,
                    'context_type': 'lecture_doubt',
                    'context_id': 101,
                    'title': 'Fractions Doubt #101',
                    'chat_active': !chatPaused,
                    'message_count': 4,
                  },
                }),
                200,
              );
          }
          return http.Response('Not Found: $route', 404);
        });

        final client = AyaApiClient(
          baseUrl: 'https://aya.example.test',
          httpClient: mockHttp,
        );
        await client.setToken('test-jwt');
        final api = HttpSocialMessagingApi(client);

        for (final ctx in AppThreadContextType.values) {
          final list = await api.listThreads(contextType: ctx);
          expect(capturedContextQuery, ctx.wireValue);
          expect(list.single.contextType, ctx);
        }

        final created = await api.createThread(
          contextType: AppThreadContextType.directGroup,
          title: 'Grade 5 Science Coordinators',
          participantPrimeIds: const [104, 114],
          initialMessage: 'Lab schedule ready.',
        );
        expect(created.threadId, 25);
        expect(capturedCreateBody!['participant_prime_ids'], [104, 114]);

        final page = await api.listThreadMessages(
          contextType: AppThreadContextType.lectureDoubt,
          contextId: 101,
          afterId: 502,
        );
        expect(capturedAfterId, '502');
        expect(page.latestId, 503);
        expect(page.messages.single.attachmentDocumentId, 77);

        final posted = await api.postThreadMessage(
          contextType: AppThreadContextType.lectureDoubt,
          contextId: 101,
          body: 'Thank you, solved it!',
          attachmentDocumentId: 88,
        );
        expect(posted.latestId, 504);
        expect(capturedPostBody!['attachment_document_id'], 88);

        final moderated = await api.setThreadModeration(
          contextType: AppThreadContextType.lectureDoubt,
          contextId: 101,
          chatActive: false,
        );
        expect(moderated.chatActive, isFalse);
        expect(capturedModerationBody!['chat_active'], isFalse);

        await expectLater(
          () => api.postThreadMessage(
            contextType: AppThreadContextType.lectureDoubt,
            contextId: 101,
            body: 'Blocked reply',
          ),
          throwsA(
            isA<ApiException>()
                .having((e) => e.statusCode, 'statusCode', 403)
                .having((e) => e.code, 'code', 'thread_chat_disabled'),
          ),
        );
      },
    );

    test(
      'verifies S4.2 5-Tab Clubs & 5-Tab Events + Itineraries HTTP contracts',
      () async {
        var deletedClub = false;
        var deletedEvent = false;
        var deletedItinerary = false;
        String? capturedClubFilter;

        final mockHttp = MockClient((request) async {
          final route = '${request.method} ${request.url.path}';
          switch (route) {
            case 'GET /api/v1/clubs':
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'clubs': [
                    {
                      'club_id': 1,
                      'school_id': 1,
                      'title': 'Robotics Club',
                      'category': 'stem',
                      'club_abb': 'RMC',
                      'description': 'Arduino makers',
                      'number_of_members': 12,
                      'is_member': true,
                      'is_admin': false,
                    },
                  ],
                }),
                200,
              );

            case 'GET /api/v1/clubs/1':
            case 'POST /api/v1/clubs':
            case 'PATCH /api/v1/clubs/1':
              return http.Response(
                jsonEncode({
                  'club': {
                    'club_id': 1,
                    'school_id': 1,
                    'title': 'Robotics & AI Club',
                    'category': 'stem',
                    'club_abb': 'RAI',
                    'description': 'Sensors and bots',
                    'number_of_members': 13,
                    'is_member': true,
                    'is_admin': true,
                    'members': [
                      {
                        'club_member_id': 10,
                        'prime_id': 101,
                        'full_name': 'Asha Patel',
                        'role': 'student',
                        'is_admin': false,
                      },
                    ],
                    'linked_events': [
                      {
                        'event_id': 7,
                        'title': 'Bot Arena 2027',
                        'event_type': 'stem',
                        'location': 'Courtyard',
                        'attendees_count': 42,
                      },
                    ],
                    'gallery_documents': [
                      {
                        'gallery_item_id': 1,
                        'document_id': 5,
                        'title': 'Bot Photo',
                        'preview_url': '/api/v1/dms/documents/5/preview',
                      },
                    ],
                  },
                }),
                request.method == 'POST' ? 201 : 200,
              );

            case 'DELETE /api/v1/clubs/1':
              deletedClub = true;
              return http.Response(
                jsonEncode({'deleted': true, 'club_id': 1}),
                200,
              );

            case 'POST /api/v1/clubs/1/join':
              return http.Response(
                jsonEncode({
                  'club_id': 1,
                  'number_of_members': 14,
                  'member': {
                    'prime_id': 101,
                    'full_name': 'Asha Patel',
                    'role': 'student',
                    'is_admin': false,
                  },
                }),
                200,
              );

            case 'DELETE /api/v1/clubs/1/members/101':
              return http.Response(
                jsonEncode({
                  'removed': true,
                  'club_id': 1,
                  'prime_id': 101,
                  'number_of_members': 13,
                }),
                200,
              );

            case 'GET /api/v1/events':
              capturedClubFilter = request.url.queryParameters['club_id'];
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'events': [
                    {
                      'event_id': 7,
                      'school_id': 1,
                      'title': 'Bot Arena 2027',
                      'event_type': 'stem',
                      'location': 'Courtyard',
                      'attendees_count': 42,
                      'my_rsvp_status': 'going',
                    },
                  ],
                }),
                200,
              );

            case 'GET /api/v1/events/7':
            case 'POST /api/v1/events':
            case 'PATCH /api/v1/events/7':
              return http.Response(
                jsonEncode({
                  'event': {
                    'event_id': 7,
                    'school_id': 1,
                    'title': 'Bot Arena 2027',
                    'event_type': 'stem',
                    'location': 'Courtyard',
                    'attendees_count': 43,
                    'my_rsvp_status': 'going',
                    'attendees': [
                      {
                        'attendee_id': 1,
                        'user_id': 101,
                        'prime_id': 101,
                        'full_name': 'Asha Patel',
                        'role': 'student',
                        'rsvp_status': 'going',
                        'is_coordinator': false,
                      },
                    ],
                    'itineraries': [
                      {
                        'itinerary_id': 91,
                        'event_id': 7,
                        'title': 'Opening Parade',
                        'description': 'Team check-in',
                        'location': 'Hall A',
                        'sort_order': 1,
                      },
                    ],
                    'gallery_documents': const <Object?>[],
                  },
                }),
                request.method == 'POST' ? 201 : 200,
              );

            case 'DELETE /api/v1/events/7':
              deletedEvent = true;
              return http.Response(
                jsonEncode({'deleted': true, 'event_id': 7}),
                200,
              );

            case 'POST /api/v1/events/7/rsvp':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'event_id': 7,
                  'rsvp_status': body['status'],
                  'attendees_count': 44,
                }),
                200,
              );

            case 'POST /api/v1/events/7/itineraries':
            case 'PATCH /api/v1/events/7/itineraries/91':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              return http.Response(
                jsonEncode({
                  'itinerary': {
                    'itinerary_id': 91,
                    'event_id': 7,
                    'title': body['title'] ?? 'Finals',
                    'description': body['description'] ?? '',
                    'location': body['location'] ?? 'Arena',
                    'sort_order': body['sort_order'] ?? 2,
                  },
                }),
                request.method == 'POST' ? 201 : 200,
              );

            case 'DELETE /api/v1/events/7/itineraries/91':
              deletedItinerary = true;
              return http.Response(
                jsonEncode({'deleted': true, 'itinerary_id': 91}),
                200,
              );
          }
          return http.Response('Not Found: $route', 404);
        });

        final client = AyaApiClient(
          baseUrl: 'https://aya.example.test',
          httpClient: mockHttp,
        );
        await client.setToken('test-jwt');
        final api = HttpSocialMessagingApi(client);

        final clubs = await api.listClubs();
        expect(clubs.single.title, 'Robotics Club');

        final clubDetail = await api.getClub(1);
        expect(clubDetail.members.single.fullName, 'Asha Patel');
        expect(clubDetail.linkedEvents.single.eventId, 7);
        expect(clubDetail.galleryDocuments.single.documentId, 5);

        await api.createClub(
          title: 'Robotics & AI Club',
          description: 'Sensors and bots',
        );
        await api.updateClub(1, title: 'Robotics & AI Club');
        final joined = await api.joinClub(1);
        expect(joined.numberOfMembers, 14);
        final removed = await api.removeClubMember(1, 101);
        expect(removed.removed, isTrue);
        await api.deleteClub(1);
        expect(deletedClub, isTrue);

        final events = await api.listEvents(clubId: 1);
        expect(capturedClubFilter, '1');
        expect(events.single.myRsvpStatus, EventRsvpStatus.going);

        final evDetail = await api.getEvent(7);
        expect(evDetail.itineraries.single.title, 'Opening Parade');
        await api.createEvent(title: 'Bot Arena 2027');
        await api.updateEvent(7, location: 'Main Quad');
        final rsvp = await api.rsvpEvent(7, EventRsvpStatus.interested);
        expect(rsvp.rsvpStatus, EventRsvpStatus.interested);

        final slot = await api.createEventItinerary(
          7,
          title: 'Awards Ceremony',
          sortOrder: 2,
        );
        expect(slot.title, 'Awards Ceremony');
        final updatedSlot = await api.updateEventItinerary(
          7,
          91,
          title: 'Closing Awards',
        );
        expect(updatedSlot.title, 'Closing Awards');
        await api.deleteEventItinerary(7, 91);
        expect(deletedItinerary, isTrue);
        await api.deleteEvent(7);
        expect(deletedEvent, isTrue);
      },
    );

    test(
      'verifies S4.3 Discussion Polls + ReviewDiscuss Moderation & 3D Flip-News HTTP contracts',
      () async {
        String? capturedModerationAction;
        String? capturedNewsDecision;
        List<dynamic>? capturedNewsPages;

        final mockHttp = MockClient((request) async {
          final route = '${request.method} ${request.url.path}';
          switch (route) {
            case 'GET /api/v1/discuss':
            case 'GET /api/v1/discuss/flagged':
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'discussions': [
                    {
                      'discuss_id': 12,
                      'school_id': 1,
                      'title': 'Best Saturday Club?',
                      'message': 'Pick one!',
                      'category': 'academics',
                      'has_poll': true,
                      'total_vote_count': 10,
                      'my_vote_option_id': 1,
                      'is_flagged': route.endsWith('/flagged'),
                      'options': [
                        {
                          'option_id': 1,
                          'label': 'Astronomy',
                          'vote_count': 6,
                          'percentage': 60.0,
                        },
                        {
                          'option_id': 2,
                          'label': 'Robotics',
                          'vote_count': 4,
                          'percentage': 40.0,
                        },
                      ],
                    },
                  ],
                }),
                200,
              );

            case 'GET /api/v1/discuss/12':
            case 'POST /api/v1/discuss':
            case 'POST /api/v1/discuss/12/vote':
            case 'POST /api/v1/discuss/12/flag':
              return http.Response(
                jsonEncode({
                  'discuss': {
                    'discuss_id': 12,
                    'school_id': 1,
                    'title': 'Best Saturday Club?',
                    'category': 'academics',
                    'has_poll': true,
                    'total_vote_count': 11,
                    'my_vote_option_id': 2,
                    'is_flagged': route.endsWith('/flag'),
                    'flag_reason': 'Off-topic',
                    'options': [
                      {
                        'option_id': 1,
                        'label': 'Astronomy',
                        'vote_count': 6,
                        'percentage': 54.5,
                      },
                      {
                        'option_id': 2,
                        'label': 'Robotics',
                        'vote_count': 5,
                        'percentage': 45.5,
                      },
                    ],
                  },
                }),
                route == 'POST /api/v1/discuss' ? 201 : 200,
              );

            case 'POST /api/v1/discuss/12/favorite':
              return http.Response(
                jsonEncode({
                  'discuss_id': 12,
                  'is_favorite': true,
                  'fav_count': 3,
                }),
                200,
              );

            case 'POST /api/v1/discuss/12/moderate':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              capturedModerationAction = body['action'] as String?;
              return http.Response(
                jsonEncode({
                  'discuss': {
                    'discuss_id': 12,
                    'school_id': 1,
                    'title': 'Best Saturday Club?',
                    'moderation_status': 'approved_kept',
                    'is_flagged': false,
                  },
                }),
                200,
              );

            case 'DELETE /api/v1/discuss/12':
              return http.Response(
                jsonEncode({'deleted': true, 'discuss_id': 12}),
                200,
              );

            case 'GET /api/v1/news':
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'articles': [
                    {
                      'news_id': 31,
                      'school_id': 1,
                      'edition': 'campus_buzz',
                      'status': 'published',
                      'headline': 'Solar Weather Mast Live',
                      'likes_count': 5,
                      'favorites_count': 2,
                      'is_liked': true,
                      'is_favorite': false,
                      'pages': [
                        {
                          'page_id': 1,
                          'page_number': 1,
                          'headline': 'Page 1',
                          'body': 'Story text 1',
                        },
                      ],
                    },
                  ],
                }),
                200,
              );

            case 'GET /api/v1/news/31':
            case 'POST /api/v1/news':
            case 'PATCH /api/v1/news/31':
              if (request.method == 'POST') {
                final body = jsonDecode(request.body) as Map<String, dynamic>;
                capturedNewsPages = body['pages'] as List<dynamic>?;
              }
              return http.Response(
                jsonEncode({
                  'article': {
                    'news_id': 31,
                    'school_id': 1,
                    'edition': 'campus_buzz',
                    'status': 'pending_review',
                    'headline': 'Student Science Dispatch',
                    'pages': [
                      {
                        'page_id': 1,
                        'page_number': 1,
                        'headline': 'Lead Page',
                        'body': 'First folio',
                      },
                      {
                        'page_id': 2,
                        'page_number': 2,
                        'headline': 'Second Page',
                        'body': 'Second folio',
                      },
                    ],
                  },
                }),
                request.method == 'POST' ? 201 : 200,
              );

            case 'POST /api/v1/news/31/moderate':
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              capturedNewsDecision = body['decision'] as String?;
              return http.Response(
                jsonEncode({
                  'article': {
                    'news_id': 31,
                    'school_id': 1,
                    'edition': 'campus_buzz',
                    'status': 'published',
                    'headline': 'Student Science Dispatch',
                    'pages': const <Object?>[],
                  },
                }),
                200,
              );

            case 'POST /api/v1/news/31/like':
              return http.Response(
                jsonEncode({'news_id': 31, 'is_liked': true, 'likes_count': 6}),
                200,
              );

            case 'POST /api/v1/news/31/favorite':
              return http.Response(
                jsonEncode({
                  'news_id': 31,
                  'is_favorite': true,
                  'favorites_count': 3,
                }),
                200,
              );

            case 'DELETE /api/v1/news/31':
              return http.Response(
                jsonEncode({'deleted': true, 'news_id': 31}),
                200,
              );
          }
          return http.Response('Not Found: $route', 404);
        });

        final client = AyaApiClient(
          baseUrl: 'https://aya.example.test',
          httpClient: mockHttp,
        );
        await client.setToken('test-jwt');
        final api = HttpSocialMessagingApi(client);

        final discussions = await api.listDiscussions(
          category: 'academics',
          favoritesOnly: true,
        );
        expect(discussions.single.options.length, 2);

        final flagged = await api.listFlaggedDiscussions();
        expect(flagged.single.isFlagged, isTrue);

        await api.createDiscussion(
          title: 'Best Saturday Club?',
          options: const ['Astronomy', 'Robotics'],
        );
        final voted = await api.voteDiscussionPoll(12, optionId: 2);
        expect(voted.myVoteOptionId, 2);

        final fav = await api.toggleDiscussionFavorite(12);
        expect(fav.isFavorite, isTrue);

        final reported = await api.flagDiscussion(12, reason: 'Off-topic');
        expect(reported.isFlagged, isTrue);

        final moderated = await api.moderateDiscussion(
          12,
          action: DiscussionModerationAction.approveKeep,
        );
        expect(capturedModerationAction, 'approve_keep');
        expect(moderated.moderationStatus, 'approved_kept');
        await api.deleteDiscussion(12);

        final articles = await api.listNewsArticles(
          edition: NewsEdition.campusBuzz,
          status: NewsArticleStatus.published,
        );
        expect(articles.single.headline, 'Solar Weather Mast Live');

        final submitted = await api.createNewsArticle(
          headline: 'Student Science Dispatch',
          pages: const [
            NewsPageDraft(
              pageNumber: 1,
              headline: 'Lead Page',
              body: 'First folio',
            ),
            NewsPageDraft(
              pageNumber: 2,
              headline: 'Second Page',
              body: 'Second folio',
            ),
          ],
        );
        expect(capturedNewsPages?.length, 2);
        expect(submitted.status, NewsArticleStatus.pendingReview);
        expect(submitted.pageCount, 2);

        final published = await api.moderateNewsArticle(
          31,
          decision: NewsModerationDecision.publish,
        );
        expect(capturedNewsDecision, 'publish');
        expect(published.status, NewsArticleStatus.published);

        final liked = await api.toggleNewsLike(31);
        expect(liked.likesCount, 6);
        final bookmarked = await api.toggleNewsFavorite(31);
        expect(bookmarked.isFavorite, isTrue);
        await api.updateNewsArticle(31, headline: 'Updated Headline');
        await api.deleteNewsArticle(31);
      },
    );
  });

  group('MockSocialMessagingApi RBAC & child-safety invariants', () {
    test(
      'enforces staff-only thread contexts, 403 thread_chat_disabled, and student news pending_review',
      () async {
        final auth = MockAuthApi();
        final mockApi = MockSocialMessagingApi(authApi: auth);

        // Sign in as Student -> blocked from staff-only contexts & news forced to pending_review
        await auth.signIn(
          identifier: MockAuthApi.studentIdentifier,
          password: MockAuthApi.demoPassword,
        );

        await expectLater(
          () =>
              mockApi.listThreads(contextType: AppThreadContextType.assignTask),
          throwsA(
            isA<ApiException>().having((e) => e.statusCode, 'statusCode', 403),
          ),
        );

        final studentArticle = await mockApi.createNewsArticle(
          headline: 'Grade 5 Botanical Walk',
          status: NewsArticleStatus.published,
          pages: const [
            NewsPageDraft(
              pageNumber: 1,
              headline: 'Garden Discovery',
              body: 'We catalogued 18 native plant species.',
            ),
          ],
        );
        expect(studentArticle.status, NewsArticleStatus.pendingReview);

        // Sign in as Teacher -> pause chatActive on lecture_doubt #101 -> blocks student reply
        await auth.signIn(
          identifier: MockAuthApi.teacherIdentifier,
          password: MockAuthApi.demoPassword,
        );
        await mockApi.setThreadModeration(
          contextType: AppThreadContextType.lectureDoubt,
          contextId: 101,
          chatActive: false,
        );

        await auth.signIn(
          identifier: MockAuthApi.studentIdentifier,
          password: MockAuthApi.demoPassword,
        );
        await expectLater(
          () => mockApi.postThreadMessage(
            contextType: AppThreadContextType.lectureDoubt,
            contextId: 101,
            body: 'Trying to reply while paused',
          ),
          throwsA(
            isA<ApiException>().having(
              (e) => e.code,
              'code',
              'thread_chat_disabled',
            ),
          ),
        );
      },
    );
  });
}
