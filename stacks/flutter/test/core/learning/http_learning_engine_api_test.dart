import 'dart:convert';

import 'package:flutter_aya/core/api/aya_api_client.dart';
import 'package:flutter_aya/core/learning/http_learning_engine_api.dart';
import 'package:flutter_aya/core/learning/learning_engine_models.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

void main() {
  group('HttpLearningEngineApi', () {
    test(
      'verifies Quizzes, Video Pop-Quizzes, 3D Flashcards, and Conversation Game HTTP contracts',
      () async {
        final calls = <String>[];
        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: MockClient((request) async {
            calls.add('${request.method} ${request.url.path}');
            final path = request.url.path;
            final method = request.method;

            // S2.1 Quizzes
            if (method == 'GET' && path == '/api/v1/quizzes') {
              expect(request.url.queryParameters['subject_id'], '1');
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'quizzes': [
                    {
                      'quiz_id': 1,
                      'school_id': 1,
                      'subject_id': 1,
                      'subject_title': 'Mathematics',
                      'chapter_id': 1,
                      'chapter_title': 'Fractions',
                      'title': 'Speed Quiz',
                      'time_limit_seconds': 90,
                      'total_points': 20,
                      'question_count': 2,
                      'is_published': true,
                    },
                  ],
                  'questions': <dynamic>[],
                  'leaderboard': [
                    {
                      'rank': 1,
                      'student_id': 1001,
                      'student_name': 'Asha Patel',
                      'points': 120,
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'GET' && path == '/api/v1/quizzes/1') {
              return http.Response(
                jsonEncode({
                  'quiz': {
                    'quiz_id': 1,
                    'school_id': 1,
                    'subject_id': 1,
                    'chapter_id': 1,
                    'title': 'Speed Quiz',
                    'time_limit_seconds': 90,
                    'total_points': 10,
                    'questions': [
                      {
                        'question_id': 10,
                        'subject_id': 1,
                        'chapter_id': 1,
                        'question': '1/2 equals?',
                        'options': {
                          'a': '2/4',
                          'b': '1/3',
                          'c': '3/4',
                          'd': '1/5',
                        },
                        'points': 10,
                      },
                    ],
                  },
                }),
                200,
              );
            }
            if (method == 'POST' && path == '/api/v1/quizzes') {
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              expect(body['title'], 'Decimal Sprint');
              expect((body['questions'] as List<dynamic>).length, 1);
              return http.Response(
                jsonEncode({
                  'quiz': {
                    'quiz_id': 9,
                    'school_id': 1,
                    'subject_id': 1,
                    'chapter_id': 1,
                    'title': 'Decimal Sprint',
                    'time_limit_seconds': 60,
                    'total_points': 10,
                    'questions': body['questions'],
                  },
                }),
                201,
              );
            }
            if (method == 'PATCH' && path == '/api/v1/quizzes/9') {
              return http.Response(
                jsonEncode({
                  'quiz': {
                    'quiz_id': 9,
                    'school_id': 1,
                    'subject_id': 1,
                    'chapter_id': 1,
                    'title': 'Decimal Sprint v2',
                    'time_limit_seconds': 75,
                    'total_points': 10,
                    'questions': <dynamic>[],
                  },
                }),
                200,
              );
            }
            if (method == 'POST' && path == '/api/v1/quizzes/1/attempt') {
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              expect(body['duration_seconds'], 24);
              expect((body['answers'] as List<dynamic>).first, {
                'question_id': 10,
                'selected_choice': 'a',
              });
              return http.Response(
                jsonEncode({
                  'attempt_id': 77,
                  'quiz_id': 1,
                  'score_points': 10,
                  'max_points': 10,
                  'correct_count': 1,
                  'total_questions': 1,
                  'percentage': 100,
                  'duration_seconds': 24,
                  'leaderboard_points': 130,
                  'breakdown': [
                    {
                      'question_id': 10,
                      'question': '1/2 equals?',
                      'selected_choice': 'a',
                      'correct_choice': 'a',
                      'is_correct': true,
                      'points_awarded': 10,
                      'max_points': 10,
                      'explanation': '1/2 * 2/2 = 2/4.',
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'GET' && path == '/api/v1/quizzes/leaderboard') {
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'leaderboard': [
                    {
                      'rank': 1,
                      'student_id': 1001,
                      'student_name': 'Asha Patel',
                      'points': 130,
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'DELETE' && path == '/api/v1/quizzes/9') {
              return http.Response(jsonEncode({'deleted': true}), 200);
            }

            // S2.2 Video Lectures & Pop-Quizzes
            if (method == 'GET' && path == '/api/v1/video-lectures') {
              expect(request.url.queryParameters['mine_only'], 'true');
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'video_lectures': [
                    {
                      'video_lecture_id': 1,
                      'school_id': 1,
                      'subject_id': 1,
                      'chapter_id': 1,
                      'title': 'Fractions Video',
                      'youtube_video_id': 'M7lc1UVf-VE',
                      'duration_seconds': 360,
                      'checkpoints': [
                        {
                          'pop_quiz_id': 1,
                          'checkpoint_seconds': 45,
                          'question': '4/8 simplifies to?',
                          'options': {
                            'a': '1/3',
                            'b': '1/2',
                            'c': '3/4',
                            'd': '2/5',
                          },
                          'points': 10,
                        },
                      ],
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'GET' && path == '/api/v1/video-lectures/1') {
              return http.Response(
                jsonEncode({
                  'video_lecture': {
                    'video_lecture_id': 1,
                    'school_id': 1,
                    'subject_id': 1,
                    'chapter_id': 1,
                    'title': 'Fractions Video',
                    'duration_seconds': 360,
                    'checkpoints': <dynamic>[],
                  },
                }),
                200,
              );
            }
            if (method == 'POST' && path == '/api/v1/video-lectures') {
              return http.Response(
                jsonEncode({
                  'video_lecture': {
                    'video_lecture_id': 5,
                    'school_id': 1,
                    'subject_id': 1,
                    'chapter_id': 1,
                    'title': 'Decimals Video',
                    'duration_seconds': 240,
                    'checkpoints': <dynamic>[],
                  },
                }),
                201,
              );
            }
            if (method == 'PATCH' && path == '/api/v1/video-lectures/5') {
              return http.Response(
                jsonEncode({
                  'video_lecture': {
                    'video_lecture_id': 5,
                    'school_id': 1,
                    'subject_id': 1,
                    'chapter_id': 1,
                    'title': 'Decimals Video Updated',
                    'duration_seconds': 250,
                    'checkpoints': <dynamic>[],
                  },
                }),
                200,
              );
            }
            if (method == 'POST' &&
                path == '/api/v1/video-lectures/1/pop-quiz-attempt') {
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              expect(body['pop_quiz_id'], 1);
              expect(body['selected_option'], 'b');
              return http.Response(
                jsonEncode({
                  'video_lecture_id': 1,
                  'pop_quiz_id': 1,
                  'checkpoint_seconds': 45,
                  'selected_option': 'b',
                  'correct_option': 'b',
                  'is_correct': true,
                  'points_awarded': 10,
                  'explanation': '4/8 = 1/2.',
                  'lecture_points_earned': 10,
                }),
                200,
              );
            }
            if (method == 'GET' &&
                path == '/api/v1/video-lectures/leaderboard') {
              return http.Response(
                jsonEncode({
                  'leaderboard': [
                    {
                      'rank': 1,
                      'prime_id': 101,
                      'student_id': 1001,
                      'student_name': 'Asha Patel',
                      'points': 25,
                      'checkpoints_answered': 2,
                      'correct_count': 2,
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'DELETE' && path == '/api/v1/video-lectures/5') {
              return http.Response(jsonEncode({'deleted': true}), 200);
            }

            // S2.3 3D Flashcards
            if (method == 'GET' && path == '/api/v1/review/flashcards') {
              expect(request.url.queryParameters['favorites_only'], 'true');
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'flashcards': [
                    {
                      'review_id': 1,
                      'subject_id': 1,
                      'chapter_id': 1,
                      'front_text': 'Proper fraction?',
                      'back_text': 'Numerator < Denominator.',
                      'fav_count': 1,
                      'is_favorite': true,
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'POST' && path == '/api/v1/review/flashcards') {
              return http.Response(
                jsonEncode({
                  'flashcard': {
                    'review_id': 7,
                    'subject_id': 1,
                    'chapter_id': 1,
                    'front_text': 'Unit fraction?',
                    'back_text': 'Numerator is 1.',
                  },
                }),
                201,
              );
            }
            if (method == 'POST' &&
                path == '/api/v1/review/flashcards/7/favorite') {
              return http.Response(
                jsonEncode({
                  'review_id': 7,
                  'is_favorite': true,
                  'fav_count': 1,
                }),
                200,
              );
            }
            if (method == 'DELETE' && path == '/api/v1/review/flashcards/7') {
              return http.Response(jsonEncode({'deleted': true}), 200);
            }

            // S2.4 Conversation Games
            if (method == 'GET' && path == '/api/v1/conversations') {
              return http.Response(
                jsonEncode({
                  'school_id': 1,
                  'games': [
                    {
                      'conversation_game_id': 1,
                      'school_id': 1,
                      'title': 'Math Warmup',
                      'is_closed': false,
                      'players': <dynamic>[],
                    },
                  ],
                  'word_bank': [
                    {
                      'conversation_question_id': 3,
                      'type': 'Mathematics',
                      'word': 'Equivalent',
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'GET' && path == '/api/v1/conversations/1') {
              return http.Response(
                jsonEncode({
                  'game': {
                    'conversation_game_id': 1,
                    'school_id': 1,
                    'title': 'Math Warmup',
                    'is_closed': false,
                    'players': <dynamic>[],
                    'active_turn': {
                      'conversation_word_id': 2,
                      'conversation_question_id': 3,
                      'type': 'Mathematics',
                      'word': 'Equivalent',
                      'hint': 'Same value',
                      'active_player_id': 2,
                      'active_prime_id': 101,
                      'active_player_name': 'Asha Patel',
                    },
                    'turn_history': <dynamic>[],
                  },
                }),
                200,
              );
            }
            if (method == 'POST' && path == '/api/v1/conversations') {
              return http.Response(
                jsonEncode({
                  'game': {
                    'conversation_game_id': 4,
                    'school_id': 1,
                    'title': 'New Vocab Arena',
                    'is_closed': false,
                    'players': <dynamic>[],
                  },
                }),
                201,
              );
            }
            if (method == 'POST' && path == '/api/v1/conversations/questions') {
              return http.Response(
                jsonEncode({
                  'question': {
                    'conversation_question_id': 12,
                    'type': 'Science',
                    'word': 'Friction',
                    'hint': 'Resists sliding',
                  },
                }),
                201,
              );
            }
            if (method == 'POST' && path == '/api/v1/conversations/1/turn') {
              return http.Response(
                jsonEncode({
                  'turn_result': {
                    'conversation_word_id': 2,
                    'word': 'Equivalent',
                    'response_text': '1/2 and 2/4 are equivalent fractions.',
                    'used_target_word': true,
                    'points_awarded': 15,
                  },
                  'game': {
                    'conversation_game_id': 1,
                    'school_id': 1,
                    'title': 'Math Warmup',
                    'is_closed': false,
                    'players': <dynamic>[],
                    'turn_history': <dynamic>[],
                  },
                }),
                200,
              );
            }
            if (method == 'GET' &&
                path == '/api/v1/conversations/leaderboard') {
              return http.Response(
                jsonEncode({
                  'leaderboard': [
                    {
                      'rank': 1,
                      'prime_id': 101,
                      'full_name': 'Asha Patel',
                      'role': 'student',
                      'total_points': 30,
                      'games_played': 1,
                    },
                  ],
                }),
                200,
              );
            }

            return http.Response('{}', 404);
          }),
        );
        await client.setToken('tok-stage2');
        final api = HttpLearningEngineApi(client);

        final qzList = await api.listQuizzes(subjectId: 1);
        expect(qzList.quizzes.single.title, 'Speed Quiz');
        final qzDetail = await api.getQuiz(1);
        expect(qzDetail.questions.single.question, '1/2 equals?');
        final createdQz = await api.createQuiz(
          subjectId: 1,
          chapterId: 1,
          title: 'Decimal Sprint',
          questions: const [
            QuizQuestionDraft(
              question: '0.5 equals?',
              options: {'a': '1/2', 'b': '1/3', 'c': '1/4', 'd': '1/5'},
              correctChoice: 'a',
            ),
          ],
        );
        expect(createdQz.quizId, 9);
        final patchedQz = await api.updateQuiz(9, title: 'Decimal Sprint v2');
        expect(patchedQz.title, 'Decimal Sprint v2');
        final attempt = await api.submitQuizAttempt(
          1,
          answers: const [
            QuizAnswerSubmission(questionId: 10, selectedChoice: 'a'),
          ],
          durationSeconds: 24,
        );
        expect(attempt.percentage, 100);
        expect(attempt.breakdown.single.explanation, '1/2 * 2/2 = 2/4.');
        final qzLb = await api.getQuizLeaderboard();
        expect(qzLb.single.points, 130);
        await api.deleteQuiz(9);

        final videos = await api.listVideoLectures(mineOnly: true);
        expect(videos.single.checkpoints.single.checkpointSeconds, 45);
        await api.getVideoLecture(1);
        final createdVid = await api.createVideoLecture(
          subjectId: 1,
          chapterId: 1,
          title: 'Decimals Video',
          youtubeVideoId: 'M7lc1UVf-VE',
        );
        expect(createdVid.videoLectureId, 5);
        await api.updateVideoLecture(5, title: 'Decimals Video Updated');
        final pq = await api.submitPopQuizAttempt(
          1,
          popQuizId: 1,
          selectedOption: 'b',
        );
        expect(pq.isCorrect, isTrue);
        expect(pq.pointsAwarded, 10);
        final vidLb = await api.getVideoLeaderboard();
        expect(vidLb.single.points, 25);
        await api.deleteVideoLecture(5);

        final cards = await api.listFlashcards(favoritesOnly: true);
        expect(cards.single.isFavorite, isTrue);
        final createdCard = await api.createFlashcard(
          subjectId: 1,
          chapterId: 1,
          frontText: 'Unit fraction?',
          backText: 'Numerator is 1.',
        );
        final fav = await api.toggleFlashcardFavorite(createdCard.reviewId);
        expect(fav.isFavorite, isTrue);
        await api.deleteFlashcard(createdCard.reviewId);

        final convs = await api.listConversationGames();
        expect(convs.wordBank.single.word, 'Equivalent');
        final convDetail = await api.getConversationGame(1);
        expect(convDetail.activeTurn?.word, 'Equivalent');
        await api.createConversationGame(title: 'New Vocab Arena');
        final prompt = await api.createConversationPrompt(
          word: 'Friction',
          type: 'Science',
          hint: 'Resists sliding',
        );
        expect(prompt.word, 'Friction');
        final turn = await api.playConversationTurn(
          1,
          responseText: '1/2 and 2/4 are equivalent fractions.',
        );
        expect(turn.usedTargetWord, isTrue);
        expect(turn.pointsAwarded, 15);
        final convLb = await api.getConversationLeaderboard();
        expect(convLb.single.totalPoints, 30);

        expect(
          calls,
          containsAll(<String>[
            'POST /api/v1/quizzes/1/attempt',
            'POST /api/v1/video-lectures/1/pop-quiz-attempt',
            'POST /api/v1/review/flashcards/7/favorite',
            'POST /api/v1/conversations/1/turn',
          ]),
        );
      },
    );

    test(
      'verifies Library CMS, LiveKit Token + Session Chat, Multi-Page Lesson Plans, Assignment Grading, and Smile-Rating Feedback contracts',
      () async {
        final calls = <String>[];
        final client = AyaApiClient(
          baseUrl: 'http://127.0.0.1:8080',
          httpClient: MockClient((request) async {
            calls.add('${request.method} ${request.url.path}');
            final path = request.url.path;
            final method = request.method;

            // S2.5 Library CMS
            if (method == 'GET' && path == '/api/v1/library') {
              expect(request.url.queryParameters['type'], 'game');
              expect(request.url.queryParameters['kid_friendly'], 'true');
              return http.Response(
                jsonEncode({
                  'items': [
                    {
                      'item_id': 5,
                      'type': 'game',
                      'title': 'Number Rocket',
                      'kid_friendly': true,
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'POST' && path == '/api/v1/library') {
              return http.Response(
                jsonEncode({
                  'item': {
                    'item_id': 8,
                    'type': 'book',
                    'title': 'Geometry Guide',
                    'kid_friendly': true,
                  },
                }),
                201,
              );
            }
            if (method == 'PATCH' && path == '/api/v1/library/8') {
              return http.Response(
                jsonEncode({
                  'item': {
                    'item_id': 8,
                    'type': 'book',
                    'title': 'Geometry Guide Rev 2',
                    'kid_friendly': false,
                  },
                }),
                200,
              );
            }
            if (method == 'DELETE' && path == '/api/v1/library/8') {
              expect(request.url.queryParameters['type'], 'book');
              return http.Response(jsonEncode({'deleted': true}), 200);
            }

            // S2.6 Live Classrooms & Lesson Plans
            if (method == 'GET' && path == '/api/v1/sessions') {
              return http.Response(
                jsonEncode({
                  'sessions': [
                    {
                      'session_id': 1,
                      'school_id': 1,
                      'school_div_id': 1,
                      'subject_id': 1,
                      'title': 'Live Fractions',
                      'meeting_provider': 'livekit',
                      'is_live': true,
                      'chat_active': true,
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'POST' && path == '/api/v1/sessions') {
              return http.Response(
                jsonEncode({
                  'session': {
                    'session_id': 2,
                    'school_id': 1,
                    'school_div_id': 1,
                    'subject_id': 1,
                    'title': 'Meet Backup',
                    'meeting_provider': 'external_meet',
                  },
                }),
                201,
              );
            }
            if (method == 'PATCH' && path == '/api/v1/sessions/1') {
              return http.Response(
                jsonEncode({
                  'session': {
                    'session_id': 1,
                    'school_id': 1,
                    'school_div_id': 1,
                    'subject_id': 1,
                    'title': 'Live Fractions',
                    'chat_active': false,
                  },
                }),
                200,
              );
            }
            if (method == 'POST' &&
                path == '/api/v1/sessions/1/livekit-token') {
              return http.Response(
                jsonEncode({
                  'session_id': 1,
                  'room_name': 'aya-s1-div1-ses1',
                  'livekit_url': 'wss://sandbox.livekit.aya.example.test',
                  'token': 'jwt.token.sig',
                  'sandbox_mode': true,
                  'participant_identity': 'prime_104',
                  'participant_name': 'Kabir Sharma',
                  'grants': {
                    'roomJoin': true,
                    'room': 'aya-s1-div1-ses1',
                    'canPublish': true,
                    'canSubscribe': true,
                    'roomAdmin': true,
                  },
                }),
                200,
              );
            }
            if (method == 'GET' && path == '/api/v1/sessions/1/messages') {
              return http.Response(
                jsonEncode({
                  'session_id': 1,
                  'chat_active': true,
                  'is_closed': false,
                  'messages': [
                    {
                      'message_id': 1,
                      'message': 'Hello class!',
                      'sender_prime_id': 104,
                      'sender_role': 'teacher',
                      'sender_name': 'Kabir Sharma',
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'POST' && path == '/api/v1/sessions/1/messages') {
              return http.Response(
                jsonEncode({
                  'message': {
                    'message_id': 2,
                    'session_id': 1,
                    'message': 'Ready!',
                    'sender_prime_id': 101,
                    'sender_role': 'student',
                    'sender_name': 'Asha Patel',
                  },
                }),
                201,
              );
            }
            if (method == 'GET' && path == '/api/v1/lesson-plans') {
              return http.Response(
                jsonEncode({
                  'lesson_plans': [
                    {
                      'lesson_plan_id': 1,
                      'school_id': 1,
                      'subject_id': 1,
                      'chapter_id': 1,
                      'title': 'Fractions Plan',
                      'pages': [
                        {
                          'lesson_plan_page_id': 1,
                          'page_number': 1,
                          'text': 'Fold paper strips.',
                        },
                      ],
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'GET' && path == '/api/v1/lesson-plans/1') {
              return http.Response(
                jsonEncode({
                  'lesson_plan': {
                    'lesson_plan_id': 1,
                    'school_id': 1,
                    'subject_id': 1,
                    'chapter_id': 1,
                    'title': 'Fractions Plan',
                    'pages': <dynamic>[],
                  },
                }),
                200,
              );
            }
            if (method == 'POST' && path == '/api/v1/lesson-plans') {
              return http.Response(
                jsonEncode({
                  'lesson_plan': {
                    'lesson_plan_id': 3,
                    'school_id': 1,
                    'subject_id': 1,
                    'chapter_id': 1,
                    'title': 'Decimals Plan',
                    'pages': <dynamic>[],
                  },
                }),
                201,
              );
            }
            if (method == 'PATCH' && path == '/api/v1/lesson-plans/3') {
              return http.Response(
                jsonEncode({
                  'lesson_plan': {
                    'lesson_plan_id': 3,
                    'school_id': 1,
                    'subject_id': 1,
                    'chapter_id': 1,
                    'title': 'Decimals Plan v2',
                    'pages': <dynamic>[],
                  },
                }),
                200,
              );
            }
            if (method == 'POST' && path == '/api/v1/lesson-plans/3/pages') {
              return http.Response(
                jsonEncode({
                  'lesson_plan': {
                    'lesson_plan_id': 3,
                    'school_id': 1,
                    'subject_id': 1,
                    'chapter_id': 1,
                    'title': 'Decimals Plan v2',
                    'pages': [
                      {
                        'lesson_plan_page_id': 11,
                        'page_number': 1,
                        'page_title': 'Page 1',
                        'text': 'Place value grid',
                      },
                    ],
                  },
                }),
                201,
              );
            }
            if (method == 'PATCH' &&
                path == '/api/v1/lesson-plans/3/pages/11') {
              return http.Response(
                jsonEncode({
                  'lesson_plan': {
                    'lesson_plan_id': 3,
                    'school_id': 1,
                    'subject_id': 1,
                    'chapter_id': 1,
                    'title': 'Decimals Plan v2',
                    'pages': [
                      {
                        'lesson_plan_page_id': 11,
                        'page_number': 1,
                        'page_title': 'Page 1 Updated',
                        'text': 'Tenths and hundredths',
                      },
                    ],
                  },
                }),
                200,
              );
            }
            if (method == 'DELETE' &&
                path == '/api/v1/lesson-plans/3/pages/11') {
              return http.Response(
                jsonEncode({
                  'lesson_plan': {
                    'lesson_plan_id': 3,
                    'school_id': 1,
                    'subject_id': 1,
                    'chapter_id': 1,
                    'title': 'Decimals Plan v2',
                    'pages': <dynamic>[],
                  },
                }),
                200,
              );
            }
            if (method == 'DELETE' && path == '/api/v1/lesson-plans/3') {
              return http.Response(jsonEncode({'deleted': true}), 200);
            }
            if (method == 'GET' && path == '/api/v1/achievements') {
              return http.Response(
                jsonEncode({
                  'achievements': [
                    {
                      'achievement_id': 1,
                      'school_id': 1,
                      'title': 'Fraction Master',
                      'points': 50,
                    },
                  ],
                }),
                200,
              );
            }

            // S2.9 Assignments & Smile-Rating Feedback
            if (method == 'GET' && path == '/api/v1/assignments') {
              return http.Response(
                jsonEncode({
                  'assignments': [
                    {
                      'assignment_id': 1,
                      'school_id': 1,
                      'school_div_id': 1,
                      'subject_id': 1,
                      'title': 'Fractions Worksheet A',
                      'description': 'Exercises 1-10',
                      'question_paper_id': 1,
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'POST' && path == '/api/v1/assignments') {
              return http.Response(
                jsonEncode({
                  'assignment': {
                    'assignment_id': 2,
                    'school_id': 1,
                    'school_div_id': 1,
                    'subject_id': 1,
                    'title': 'Worksheet B',
                    'description': 'Decimals',
                    'question_paper_id': 1,
                    'document_id': 10,
                  },
                }),
                201,
              );
            }
            if (method == 'POST' && path == '/api/v1/assignments/1/submit') {
              return http.Response(
                jsonEncode({
                  'submission': {
                    'assignment_result_id': 5,
                    'completed': true,
                    'submission_document_id': 20,
                  },
                }),
                201,
              );
            }
            if (method == 'GET' &&
                path == '/api/v1/assignments/1/submissions') {
              return http.Response(
                jsonEncode({
                  'assignment': {'assignment_id': 1, 'title': 'Worksheet A'},
                  'summary': {
                    'total_students': 2,
                    'submitted': 1,
                    'graded': 0,
                    'pending_submission': 1,
                  },
                  'submissions': [
                    {
                      'submission_id': 5,
                      'assignment_id': 1,
                      'student_id': 1002,
                      'student_name': 'Rohan Patel',
                      'status': 'submitted',
                      'completed': true,
                      'checked': false,
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'POST' &&
                path == '/api/v1/assignments/1/submissions/5/grade') {
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              expect(body['marks_obtained'], 88);
              expect(body['grade_label'], 'A');
              return http.Response(
                jsonEncode({
                  'submission': {
                    'submission_id': 5,
                    'assignment_id': 1,
                    'student_id': 1002,
                    'student_name': 'Rohan Patel',
                    'status': 'graded',
                    'completed': true,
                    'checked': true,
                    'marks_obtained': 88,
                    'max_marks': 100,
                    'grade_label': 'A',
                    'teacher_feedback': 'Neat steps!',
                  },
                }),
                200,
              );
            }
            if (method == 'GET' && path == '/api/v1/feedback') {
              return http.Response(
                jsonEncode({
                  'feedback': [
                    {
                      'feedback_id': 1,
                      'school_id': 1,
                      'school_div_id': 1,
                      'subject_id': 1,
                      'session_title': 'Equivalent Fractions',
                      'has_voted': false,
                      'results': {
                        'max_valid_votes': 2,
                        'valid_yes': 1,
                        'valid_no': 0,
                        'total_votes': 1,
                        'total_yes': 1,
                        'total_no': 0,
                        'avg_smile_rating': 5.0,
                      },
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'POST' && path == '/api/v1/feedback') {
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              expect(body['smile_rating'], 5);
              expect(body['understood'], isTrue);
              return http.Response(
                jsonEncode({
                  'feedback_id': 1,
                  'student_id': 1001,
                  'submitted_role': 'student',
                  'smile_rating': 5,
                  'understood': true,
                  'effective_outcome': 'yes',
                  'results': {
                    'max_valid_votes': 2,
                    'valid_yes': 2,
                    'valid_no': 0,
                    'total_votes': 2,
                    'total_yes': 2,
                    'total_no': 0,
                    'avg_smile_rating': 5.0,
                  },
                }),
                201,
              );
            }
            if (method == 'GET' && path == '/api/v1/feedback/1/doubts') {
              return http.Response(
                jsonEncode({
                  'doubts': [
                    {
                      'feedback_doubt_chat_id': 1,
                      'feedback_id': 1,
                      'title': 'HCF step',
                      'is_closed': false,
                      'is_resolved': false,
                      'messages': <dynamic>[],
                    },
                  ],
                }),
                200,
              );
            }
            if (method == 'POST' && path == '/api/v1/feedback/1/doubts') {
              return http.Response(
                jsonEncode({
                  'doubt': {
                    'feedback_doubt_chat_id': 2,
                    'feedback_id': 1,
                    'title': 'LCM Doubt',
                    'is_closed': false,
                    'messages': <dynamic>[],
                  },
                }),
                201,
              );
            }
            if (method == 'PATCH' && path == '/api/v1/feedback/1/doubts/1') {
              final body = jsonDecode(request.body) as Map<String, dynamic>;
              expect(body['is_resolved'], isTrue);
              expect(body['teacher_reply'], 'Divide top and bottom by HCF.');
              return http.Response(
                jsonEncode({
                  'is_resolved': true,
                  'doubt': {
                    'feedback_doubt_chat_id': 1,
                    'feedback_id': 1,
                    'title': 'HCF step',
                    'is_closed': true,
                    'is_resolved': true,
                    'messages': <dynamic>[],
                  },
                }),
                200,
              );
            }

            return http.Response('{}', 404);
          }),
        );
        await client.setToken('tok-stage2-b');
        final api = HttpLearningEngineApi(client);

        final lib = await api.listLibraryItems(type: 'game', kidFriendly: true);
        expect(lib.single.title, 'Number Rocket');
        final libCreated = await api.createLibraryItem(
          type: 'book',
          title: 'Geometry Guide',
        );
        expect(libCreated.itemId, 8);
        final libUpdated = await api.updateLibraryItem(
          8,
          type: 'book',
          title: 'Geometry Guide Rev 2',
          kidFriendly: false,
        );
        expect(libUpdated.kidFriendly, isFalse);
        await api.deleteLibraryItem(8, type: 'book');

        final sessions = await api.listSessions();
        expect(sessions.single.meetingProvider, 'livekit');
        await api.createSession(
          schoolDivId: 1,
          subjectId: 1,
          title: 'Meet Backup',
          meetingProvider: 'external_meet',
        );
        final lockedSes = await api.updateSession(1, chatActive: false);
        expect(lockedSes.chatActive, isFalse);
        final lkToken = await api.mintLiveKitToken(1);
        expect(lkToken.roomName, 'aya-s1-div1-ses1');
        expect(lkToken.grants.roomAdmin, isTrue);
        final feed = await api.listSessionMessages(1);
        expect(feed.messages.single.message, 'Hello class!');
        final postedMsg = await api.postSessionMessage(1, message: 'Ready!');
        expect(postedMsg.message, 'Ready!');

        final plans = await api.listLessonPlans();
        expect(plans.single.pages.single.text, 'Fold paper strips.');
        await api.getLessonPlan(1);
        final createdPlan = await api.createLessonPlan(
          subjectId: 1,
          chapterId: 1,
          title: 'Decimals Plan',
        );
        await api.updateLessonPlan(
          createdPlan.lessonPlanId,
          title: 'Decimals Plan v2',
        );
        final withPage = await api.createLessonPlanPage(
          createdPlan.lessonPlanId,
          pageTitle: 'Page 1',
          text: 'Place value grid',
        );
        expect(withPage.pages, hasLength(1));
        final updatedPage = await api.updateLessonPlanPage(
          createdPlan.lessonPlanId,
          11,
          pageTitle: 'Page 1 Updated',
          text: 'Tenths and hundredths',
        );
        expect(updatedPage.pages.single.text, 'Tenths and hundredths');
        await api.deleteLessonPlanPage(createdPlan.lessonPlanId, 11);
        await api.deleteLessonPlan(createdPlan.lessonPlanId);
        final badges = await api.listAchievements();
        expect(badges.single.points, 50);

        final assignments = await api.listAssignments();
        expect(assignments.single.questionPaperId, 1);
        await api.createAssignment(
          schoolDivId: 1,
          subjectId: 1,
          title: 'Worksheet B',
          description: 'Decimals',
          questionPaperId: 1,
          documentId: 10,
        );
        await api.submitAssignment(1, documentId: 20);
        final subBundle = await api.listAssignmentSubmissions(1);
        expect(subBundle.summary.submitted, 1);
        final graded = await api.gradeAssignmentSubmission(
          1,
          5,
          marksObtained: 88,
          gradeLabel: 'A',
          teacherFeedback: 'Neat steps!',
        );
        expect(graded.checked, isTrue);
        expect(graded.gradeLabel, 'A');

        final fb = await api.listFeedback();
        expect(fb.single.results.avgSmileRating, 5.0);
        final rated = await api.submitFeedback(feedbackId: 1, smileRating: 5);
        expect(rated.smileRating, 5);
        final doubts = await api.listFeedbackDoubts(1);
        expect(doubts.single.effectivelyResolved, isFalse);
        await api.createFeedbackDoubt(
          1,
          title: 'LCM Doubt',
          message: 'When do we use LCM?',
        );
        final resolved = await api.resolveFeedbackDoubt(
          1,
          1,
          teacherReply: 'Divide top and bottom by HCF.',
        );
        expect(resolved.effectivelyResolved, isTrue);

        expect(
          calls,
          containsAll(<String>[
            'POST /api/v1/sessions/1/livekit-token',
            'POST /api/v1/lesson-plans/3/pages',
            'POST /api/v1/assignments/1/submissions/5/grade',
            'PATCH /api/v1/feedback/1/doubts/1',
          ]),
        );
      },
    );
  });
}
