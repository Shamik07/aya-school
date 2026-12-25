<?php

declare(strict_types=1);

namespace Aya\Tests;

use Aya\AppBootstrap;
use Aya\Config\AppConfig;
use dbconnect;
use PDO;
use PHPUnit\Framework\TestCase;
use Psr\Http\Message\ResponseInterface;
use Slim\App;
use Slim\Psr7\Factory\ServerRequestFactory;
use Slim\Psr7\Factory\StreamFactory;

require_once dirname(__DIR__) . '/app/api/dbconnect.php';

final class Stage2LearningExamsEvalsTest extends TestCase
{
    private App $app;
    private PDO $pdo;
    private string $storageRoot;
    /** @var list<int> */
    private array $createdDocIds = [];

    protected function setUp(): void
    {
        parent::setUp();
        dbconnect::reset();

        $this->storageRoot = sys_get_temp_dir() . '/aya_stage2_test_' . bin2hex(random_bytes(6));
        mkdir($this->storageRoot, 0750, true);

        $config = new AppConfig(
            env: 'test',
            debug: false,
            authSecret: 'aya-test-secret-key-at-least-32-bytes-long',
            sessionTtlSeconds: 3600,
            allowedOrigins: ['https://aya.shamik.app', 'https://app.aya.shamik.app'],
            appVersion: '1.0.0',
            dmsStorageDriver: 'local',
            dmsLocalRoot: $this->storageRoot,
            dmsMaxUploadBytes: 2 * 1024 * 1024,
            googleOidcClientId: '',
            publicBaseUrl: 'https://aya.shamik.app',
            livekitUrl: 'wss://livekit.aya.example.test',
            livekitApiKey: 'APIKeyStage2Test123',
            livekitApiSecret: 'APISecretStage2TestKeyMustBe32BytesMin!'
        );

        $this->pdo = (new dbconnect())->pdoConnect();
        $this->app = AppBootstrap::create($config, $this->pdo);
    }

    protected function tearDown(): void
    {
        foreach ($this->createdDocIds as $docId) {
            $this->pdo->prepare('DELETE FROM dms_entity_links WHERE document_id = :id')->execute([':id' => $docId]);
            $this->pdo->prepare('DELETE FROM dms_audit_logs WHERE document_id = :id')->execute([':id' => $docId]);
            $this->pdo->prepare('DELETE FROM dms_document_versions WHERE document_id = :id')->execute([':id' => $docId]);
            $this->pdo->prepare('DELETE FROM dms_documents WHERE document_id = :id')->execute([':id' => $docId]);
        }
        $this->removeDir($this->storageRoot);
        parent::tearDown();
    }

    public function testQuizDeckGameplayHidesAnswersBeforeAttemptAndUpdatesLeaderboard(): void
    {
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $studentToken = $this->login('student.asha@aya.example.test', 'AyaDemo!2026')['access_token'];

        $createRes = $this->request('POST', '/api/v1/quizzes', [
            'subject_id' => 1,
            'chapter_id' => 1,
            'school_div_id' => 1,
            'title' => 'Stage 2 PHPUnit Fraction Blitz',
            'description' => 'Timed 2-question interactive fraction deck.',
            'time_limit_seconds' => 90,
            'questions' => [
                [
                    'question' => 'What is 1/2 + 1/4?',
                    'time_limit_seconds' => 30,
                    'points' => 15,
                    'options' => ['a' => '1/6', 'b' => '2/6', 'c' => '3/4', 'd' => '4/4'],
                    'correct_choice' => 'c',
                    'explanation' => '1/2 = 2/4, and 2/4 + 1/4 = 3/4.',
                ],
                [
                    'question' => 'Which fraction equals 0.25?',
                    'time_limit_seconds' => 30,
                    'points' => 10,
                    'options' => ['a' => '1/4', 'b' => '1/5', 'c' => '2/5', 'd' => '3/4'],
                    'correct_choice' => 'a',
                    'explanation' => '25/100 simplifies to 1/4.',
                ],
            ],
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $createRes->getStatusCode(), (string) $createRes->getBody());
        $created = $this->decodeJson($createRes)['quiz'];
        $quizId = (int) $created['quiz_id'];
        $this->assertCount(2, $created['questions']);
        $this->assertSame('c', $created['questions'][0]['correct_choice']);

        // Student fetches playable quiz BEFORE attempt -> correct_choice & explanation MUST be hidden!
        $stuGetRes = $this->request('GET', "/api/v1/quizzes/{$quizId}", null, [
            'Authorization' => "Bearer {$studentToken}",
        ]);
        $this->assertSame(200, $stuGetRes->getStatusCode());
        $stuQuiz = $this->decodeJson($stuGetRes)['quiz'];
        foreach ($stuQuiz['questions'] as $q) {
            $this->assertArrayNotHasKey('correct_choice', $q);
            $this->assertArrayNotHasKey('explanation', $q);
        }

        $q1Id = (int) $stuQuiz['questions'][0]['quiz_question_id'];
        $q2Id = (int) $stuQuiz['questions'][1]['quiz_question_id'];

        // Student submits deck attempt (Q1 correct = 15 pts, Q2 wrong = 0 pts)
        $attemptRes = $this->request('POST', "/api/v1/quizzes/{$quizId}/attempt", [
            'duration_seconds' => 28,
            'answers' => [
                ['question_id' => $q1Id, 'selected_choice' => 'c'],
                ['question_id' => $q2Id, 'selected_choice' => 'b'],
            ],
        ], ['Authorization' => "Bearer {$studentToken}"]);
        $this->assertSame(200, $attemptRes->getStatusCode(), (string) $attemptRes->getBody());
        $attempt = $this->decodeJson($attemptRes);
        $this->assertSame(15, $attempt['score_points']);
        $this->assertSame(25, $attempt['max_points']);
        $this->assertSame(1, $attempt['correct_count']);
        $this->assertSame(2, $attempt['total_questions']);
        $this->assertSame(60, $attempt['percentage']);
        $this->assertCount(2, $attempt['breakdown']);
        $this->assertTrue($attempt['breakdown'][0]['is_correct']);
        $this->assertSame('c', $attempt['breakdown'][0]['correct_choice']);
        $this->assertStringContainsString('3/4', $attempt['breakdown'][0]['explanation']);
        $this->assertFalse($attempt['breakdown'][1]['is_correct']);
        $this->assertSame('a', $attempt['breakdown'][1]['correct_choice']);

        // Leaderboard reflects Asha's updated points
        $lbRes = $this->request('GET', '/api/v1/quizzes/leaderboard?subject_id=1', null, [
            'Authorization' => "Bearer {$studentToken}",
        ]);
        $this->assertSame(200, $lbRes->getStatusCode());
        $lb = $this->decodeJson($lbRes)['leaderboard'];
        $this->assertNotEmpty($lb);
        $ashaEntry = array_values(array_filter($lb, static fn (array $e): bool => (int) ($e['prime_id'] ?? 0) === 101));
        $this->assertNotEmpty($ashaEntry);
        $this->assertGreaterThanOrEqual(15, (int) $ashaEntry[0]['points']);

        // Cleanup created quiz
        $delRes = $this->request('DELETE', "/api/v1/quizzes/{$quizId}", null, [
            'Authorization' => "Bearer {$teacherToken}",
        ]);
        $this->assertSame(200, $delRes->getStatusCode());
    }

    public function testVideoLecturePopQuizCheckpointsFlashcardsLibraryCmsAndConversations(): void
    {
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $studentToken = $this->login('student.asha@aya.example.test', 'AyaDemo!2026')['access_token'];
        $juniorToken = $this->login('junior.aarav@aya.example.test', 'AyaDemo!2026')['access_token'];

        // S2.2 Video Lecture + Timestamped Pop-Quiz
        $vlCreate = $this->request('POST', '/api/v1/video-lectures', [
            'subject_id' => 1,
            'chapter_id' => 1,
            'school_div_id' => 1,
            'title' => 'Decimal Place Value Interactive Video',
            'youtube_video_id' => 'dQw4w9WgXcQ',
            'duration_seconds' => 420,
            'pop_quizzes' => [
                [
                    'checkpoint_seconds' => 95,
                    'question' => 'In 4.72, which digit is in the tenths place?',
                    'options' => ['a' => '4', 'b' => '7', 'c' => '2', 'd' => '0'],
                    'correct_option' => 'b',
                    'points' => 15,
                    'explanation' => '7 is immediately right of the decimal point (tenths).',
                ],
            ],
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $vlCreate->getStatusCode(), (string) $vlCreate->getBody());
        $lecture = $this->decodeJson($vlCreate)['video_lecture'];
        $lectureId = (int) $lecture['video_lecture_id'];
        $popQuizId = (int) $lecture['pop_quizzes'][0]['pop_quiz_id'];

        // Student sees checkpoint without correct_option leaked before attempt
        $stuVl = $this->decodeJson($this->request('GET', "/api/v1/video-lectures/{$lectureId}", null, [
            'Authorization' => "Bearer {$studentToken}",
        ]))['video_lecture'];
        $this->assertArrayNotHasKey('correct_option', $stuVl['pop_quizzes'][0]);

        $popAttempt = $this->request('POST', "/api/v1/video-lectures/{$lectureId}/pop-quiz-attempt", [
            'pop_quiz_id' => $popQuizId,
            'selected_option' => 'b',
        ], ['Authorization' => "Bearer {$studentToken}"]);
        $this->assertSame(200, $popAttempt->getStatusCode(), (string) $popAttempt->getBody());
        $popBody = $this->decodeJson($popAttempt);
        $this->assertTrue($popBody['is_correct']);
        $this->assertSame(15, $popBody['points_awarded']);

        $vlLb = $this->request('GET', "/api/v1/video-lectures/leaderboard?video_lecture_id={$lectureId}", null, [
            'Authorization' => "Bearer {$studentToken}",
        ]);
        $this->assertSame(200, $vlLb->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($vlLb)['leaderboard']);

        $this->assertSame(200, $this->request('DELETE', "/api/v1/video-lectures/{$lectureId}", null, [
            'Authorization' => "Bearer {$teacherToken}",
        ])->getStatusCode());

        // S2.3 3D Flip-Card Flashcards & Favorite Toggle
        $fcCreate = $this->request('POST', '/api/v1/review/flashcards', [
            'subject_id' => 1,
            'chapter_id' => 1,
            'front_text' => 'What is a reciprocal fraction?',
            'back_text' => 'Flip numerator and denominator so a/b becomes b/a (product = 1).',
            'hint' => 'Think multiplicative inverse.',
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $fcCreate->getStatusCode(), (string) $fcCreate->getBody());
        $reviewId = (int) $this->decodeJson($fcCreate)['flashcard']['review_id'];

        $favToggle = $this->request('POST', "/api/v1/review/flashcards/{$reviewId}/favorite", [], [
            'Authorization' => "Bearer {$studentToken}",
        ]);
        $this->assertSame(200, $favToggle->getStatusCode());
        $this->assertTrue($this->decodeJson($favToggle)['is_favorite']);

        $favList = $this->decodeJson($this->request('GET', '/api/v1/review/flashcards?favorites_only=true', null, [
            'Authorization' => "Bearer {$studentToken}",
        ]))['flashcards'];
        $favIds = array_map(static fn (array $c): int => (int) $c['review_id'], $favList);
        $this->assertContains($reviewId, $favIds);

        $this->assertSame(200, $this->request('DELETE', "/api/v1/review/flashcards/{$reviewId}", null, [
            'Authorization' => "Bearer {$teacherToken}",
        ])->getStatusCode());

        // S2.5 4-Tab Library CMS + Junior Kids OS kid_friendly guard
        $libCreate = $this->request('POST', '/api/v1/library', [
            'type' => 'book',
            'title' => 'Senior Calculus Reference Manual',
            'author' => 'Dr. S. Raman',
            'url' => 'https://aya.example.test/library/senior-calculus.pdf',
            'kid_friendly' => false,
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $libCreate->getStatusCode(), (string) $libCreate->getBody());
        $libItemId = (int) $this->decodeJson($libCreate)['item']['item_id'];

        $juniorLib = $this->decodeJson($this->request('GET', '/api/v1/library?kid_friendly=false', null, [
            'Authorization' => "Bearer {$juniorToken}",
        ]))['items'];
        foreach ($juniorLib as $li) {
            $this->assertTrue((bool) $li['kid_friendly'], 'junior_kids must never receive non-kid_friendly library items');
        }

        $this->assertSame(200, $this->request('DELETE', "/api/v1/library/{$libItemId}?type=book", null, [
            'Authorization' => "Bearer {$teacherToken}",
        ])->getStatusCode());

        // S2.4 Playable Conversation Game Turn & Leaderboard
        $cqRes = $this->request('POST', '/api/v1/conversations/questions', [
            'word' => 'Denominator',
            'hint' => 'Bottom number of a fraction showing equal parts.',
            'subject_id' => 1,
            'chapter_id' => 1,
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $cqRes->getStatusCode());

        $gameState = $this->decodeJson($this->request('GET', '/api/v1/conversations/1', null, [
            'Authorization' => "Bearer {$studentToken}",
        ]))['game'];
        $this->assertIsArray($gameState['active_turn']);
        $promptWord = (string) $gameState['active_turn']['word'];

        $turnRes = $this->request('POST', '/api/v1/conversations/1/turn', [
            'response_text' => "In our math project we explained {$promptWord} clearly to the class.",
        ], ['Authorization' => "Bearer {$studentToken}"]);
        $this->assertSame(200, $turnRes->getStatusCode(), (string) $turnRes->getBody());
        $turnBody = $this->decodeJson($turnRes);
        $this->assertSame(15, $turnBody['turn_result']['points_awarded']);

        $convLb = $this->request('GET', '/api/v1/conversations/leaderboard', null, [
            'Authorization' => "Bearer {$studentToken}",
        ]);
        $this->assertSame(200, $convLb->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($convLb)['leaderboard']);
    }

    public function testLivekitHs256JwtProductionFailClosedSessionChatSafetyAndMultiPageLessonPlans(): void
    {
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $studentToken = $this->login('student.asha@aya.example.test', 'AyaDemo!2026')['access_token'];

        // Teacher LiveKit JWT has roomAdmin = true and valid HS256 signature
        $tkRes = $this->request('POST', '/api/v1/sessions/1/livekit-token', [], [
            'Authorization' => "Bearer {$teacherToken}",
        ]);
        $this->assertSame(200, $tkRes->getStatusCode(), (string) $tkRes->getBody());
        $tkBody = $this->decodeJson($tkRes);
        $this->assertSame('wss://livekit.aya.example.test', $tkBody['livekit_url']);
        $this->assertFalse($tkBody['sandbox_mode']);

        $jwtParts = explode('.', (string) $tkBody['token']);
        $this->assertCount(3, $jwtParts);
        $expectedSig = rtrim(strtr(base64_encode(hash_hmac(
            'sha256',
            $jwtParts[0] . '.' . $jwtParts[1],
            'APISecretStage2TestKeyMustBe32BytesMin!',
            true
        )), '+/', '-_'), '=');
        $this->assertSame($expectedSig, $jwtParts[2]);
        $claims = json_decode((string) base64_decode(strtr($jwtParts[1], '-_', '+/')), true, 512, JSON_THROW_ON_ERROR);
        $this->assertSame('APIKeyStage2Test123', $claims['iss']);
        $this->assertSame('prime_104', $claims['sub']);
        $this->assertTrue($claims['video']['roomJoin']);
        $this->assertTrue($claims['video']['roomAdmin']);

        // Student LiveKit JWT has roomAdmin = false
        $stuTk = $this->decodeJson($this->request('POST', '/api/v1/sessions/1/livekit-token', [], [
            'Authorization' => "Bearer {$studentToken}",
        ]));
        $this->assertFalse($stuTk['grants']['roomAdmin']);

        // Production fail-closed (`503 livekit_not_configured` with external_meeting_url fallback) when keys absent
        $prodNoKeysApp = AppBootstrap::create(new AppConfig(
            env: 'production',
            debug: false,
            authSecret: 'aya-test-secret-key-at-least-32-bytes-long',
            sessionTtlSeconds: 3600,
            allowedOrigins: ['https://aya.shamik.app'],
            appVersion: '1.0.0',
            dmsStorageDriver: 'local',
            dmsLocalRoot: $this->storageRoot,
            livekitUrl: '',
            livekitApiKey: '',
            livekitApiSecret: ''
        ), $this->pdo);
        $prodReq = (new ServerRequestFactory())
            ->createServerRequest('POST', '/api/v1/sessions/3/livekit-token')
            ->withHeader('Authorization', "Bearer {$studentToken}");
        $prodRes = $prodNoKeysApp->handle($prodReq);
        $this->assertSame(503, $prodRes->getStatusCode(), (string) $prodRes->getBody());
        $prodErr = $this->decodeJson($prodRes)['error'];
        $this->assertSame('livekit_not_configured', $prodErr['code']);
        $this->assertSame('https://meet.google.com/aya-demo-eng', $prodErr['details']['external_meeting_url']);

        // Session 3 starts with chat_active = false -> student chat blocked (403 session_chat_disabled)
        $this->request('PATCH', '/api/v1/sessions/3', ['chat_active' => false], [
            'Authorization' => "Bearer {$teacherToken}",
        ]);
        $blockedChat = $this->request('POST', '/api/v1/sessions/3/messages', [
            'message' => 'Can I ask a question while chat is off?',
        ], ['Authorization' => "Bearer {$studentToken}"]);
        $this->assertSame(403, $blockedChat->getStatusCode());
        $this->assertSame('session_chat_disabled', $this->decodeJson($blockedChat)['error']['code']);

        // Teacher activates chat -> student posts message -> reset chat_active = false
        $this->assertSame(200, $this->request('PATCH', '/api/v1/sessions/3', ['chat_active' => true, 'is_live' => true], [
            'Authorization' => "Bearer {$teacherToken}",
        ])->getStatusCode());
        $okChat = $this->request('POST', '/api/v1/sessions/3/messages', [
            'message' => 'Excited for the reading fluency circle!',
        ], ['Authorization' => "Bearer {$studentToken}"]);
        $this->assertSame(201, $okChat->getStatusCode(), (string) $okChat->getBody());
        $msgs = $this->decodeJson($this->request('GET', '/api/v1/sessions/3/messages', null, [
            'Authorization' => "Bearer {$studentToken}",
        ]))['messages'];
        $this->assertNotEmpty($msgs);
        $this->request('PATCH', '/api/v1/sessions/3', ['chat_active' => false, 'is_live' => false], [
            'Authorization' => "Bearer {$teacherToken}",
        ]);

        // Multi-Page Lesson Planner CRUD
        $lpCreate = $this->request('POST', '/api/v1/lesson-plans', [
            'subject_id' => 1,
            'chapter_id' => 1,
            'title' => 'Multi-Page Geometry Exploration',
            'pages' => [
                ['page_number' => 1, 'page_title' => 'Hook', 'text' => 'Compare classroom angles using paper corners.'],
            ],
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $lpCreate->getStatusCode(), (string) $lpCreate->getBody());
        $planId = (int) $this->decodeJson($lpCreate)['lesson_plan']['lesson_plan_id'];

        $addPage = $this->request('POST', "/api/v1/lesson-plans/{$planId}/pages", [
            'page_number' => 2,
            'page_title' => 'Guided Protractor Practice',
            'text' => 'Measure 45, 90, and 120 degree angles.',
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $addPage->getStatusCode());
        $pages = $this->decodeJson($addPage)['lesson_plan']['pages'];
        $this->assertCount(2, $pages);
        $page2Id = (int) $pages[1]['lesson_plan_page_id'];

        $updPage = $this->request('PATCH', "/api/v1/lesson-plans/{$planId}/pages/{$page2Id}", [
            'page_title' => 'Guided Protractor & Reflex Angle Lab',
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(200, $updPage->getStatusCode());

        $this->assertSame(200, $this->request('DELETE', "/api/v1/lesson-plans/{$planId}/pages/{$page2Id}", null, [
            'Authorization' => "Bearer {$teacherToken}",
        ])->getStatusCode());
        $this->assertSame(200, $this->request('DELETE', "/api/v1/lesson-plans/{$planId}", null, [
            'Authorization' => "Bearer {$teacherToken}",
        ])->getStatusCode());
    }

    public function testThreeTierExamsQuestionPaperPdfExportIntoDmsAndRedPenAnswerSheetGrader(): void
    {
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $studentToken = $this->login('student.asha@aya.example.test', 'AyaDemo!2026')['access_token'];

        // 1. 3-Tier Exam CRUD (`unit`, `term`, `practice`)
        $unitRes = $this->request('POST', '/api/v1/exams', [
            'tier' => 'unit',
            'school_div_id' => 1,
            'subject_id' => 1,
            'title' => 'Unit Test 2 — Decimals',
            'max_score' => 50,
            'passing_score' => 20,
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $unitRes->getStatusCode(), (string) $unitRes->getBody());
        $unitExamId = (int) $this->decodeJson($unitRes)['exam']['exam_id'];

        $termRes = $this->request('POST', '/api/v1/exams', [
            'tier' => 'term',
            'school_div_id' => 1,
            'title' => 'Annual Final Examination 2027',
            'max_score' => 100,
            'passing_score' => 40,
            'linked_exam_ids' => [$unitExamId],
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $termRes->getStatusCode(), (string) $termRes->getBody());
        $termExamId = (int) $this->decodeJson($termRes)['exam_main']['exam_main_id'];

        $pracRes = $this->request('POST', '/api/v1/exams', [
            'tier' => 'practice',
            'school_div_id' => 1,
            'subject_id' => 1,
            'title' => 'Weekend Fractions Practice Drill',
            'max_marks' => 30,
            'passing_marks' => 12,
            'chapter_ids' => [1],
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $pracRes->getStatusCode(), (string) $pracRes->getBody());
        $pracExamId = (int) $this->decodeJson($pracRes)['exam_practice']['exam_practice_id'];

        $allTiers = $this->decodeJson($this->request('GET', '/api/v1/exams', null, [
            'Authorization' => "Bearer {$studentToken}",
        ]));
        $this->assertNotEmpty($allTiers['exams']);
        $this->assertNotEmpty($allTiers['exam_mains']);
        $this->assertNotEmpty($allTiers['exam_practices']);

        // 2. Question Bank + Multi-Section Question Paper + `%PDF-1.4` Export into Unified DMS
        $qbMcq = $this->request('POST', '/api/v1/question-bank', [
            'subject_id' => 1,
            'chapter_id' => 1,
            'is_multiple_choice' => true,
            'difficulty' => 2,
            'marks' => 2,
            'question_text' => 'Convert 3/5 into a decimal.',
            'options' => ['a' => '0.35', 'b' => '0.53', 'c' => '0.60', 'd' => '0.65'],
            'correct_choice' => 'c',
            'answer_text' => '3 / 5 = 6 / 10 = 0.60.',
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $qbMcq->getStatusCode(), (string) $qbMcq->getBody());
        $mcqId = (int) $this->decodeJson($qbMcq)['question']['question_bank_id'];

        $qbDesc = $this->request('POST', '/api/v1/question-bank', [
            'subject_id' => 1,
            'chapter_id' => 1,
            'is_multiple_choice' => false,
            'difficulty' => 4,
            'marks' => 5,
            'question_text' => 'Prove that 4/6 and 6/9 represent the same point on the number line.',
            'answer_text' => 'Both divide by their GCD (2 and 3 respectively) to equal 2/3.',
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $qbDesc->getStatusCode(), (string) $qbDesc->getBody());
        $descId = (int) $this->decodeJson($qbDesc)['question']['question_bank_id'];

        $qpCreate = $this->request('POST', '/api/v1/question-papers', [
            'exam_id' => $unitExamId,
            'subject_id' => 1,
            'title' => 'Decimals Unit Test 2 Paper',
            'duration_minutes' => 45,
            'sections' => [
                [
                    'number' => 1,
                    'title' => 'Section A — MCQ',
                    'has_multiple_choice' => true,
                    'questions' => [['question_bank_id' => $mcqId, 'marks' => 2]],
                ],
                [
                    'number' => 2,
                    'title' => 'Section B — Descriptive',
                    'has_multiple_choice' => false,
                    'questions' => [['question_bank_id' => $descId, 'marks' => 5]],
                ],
            ],
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $qpCreate->getStatusCode(), (string) $qpCreate->getBody());
        $paperId = (int) $this->decodeJson($qpCreate)['question_paper']['question_paper_id'];

        // Student view of question paper hides solutions & correct_choice
        $stuPaper = $this->decodeJson($this->request('GET', "/api/v1/question-papers/{$paperId}", null, [
            'Authorization' => "Bearer {$studentToken}",
        ]))['question_paper'];
        $this->assertArrayNotHasKey('solution_pdf_document_id', $stuPaper);
        $this->assertArrayNotHasKey('correct_choice', $stuPaper['sections'][0]['questions'][0]);
        $this->assertArrayNotHasKey('answer_text', $stuPaper['sections'][1]['questions'][0]);

        $pdfExport = $this->request('POST', "/api/v1/question-papers/{$paperId}/export-pdf", [], [
            'Authorization' => "Bearer {$teacherToken}",
        ]);
        $this->assertSame(201, $pdfExport->getStatusCode(), (string) $pdfExport->getBody());
        $exported = $this->decodeJson($pdfExport);
        $qDocId = (int) $exported['question_paper_document']['document_id'];
        $sDocId = (int) $exported['solution_paper_document']['document_id'];
        $this->createdDocIds[] = $qDocId;
        $this->createdDocIds[] = $sDocId;
        $this->assertSame('class', $exported['question_paper_document']['visibility_scope']);
        $this->assertSame('exam_confidential', $exported['solution_paper_document']['visibility_scope']);

        // Student CAN preview Printable Question Paper `%PDF-1.4`, but is DENIED Teacher Solution Key (`403`)
        $stuQPdf = $this->request('GET', "/api/v1/dms/documents/{$qDocId}/preview", null, [
            'Authorization' => "Bearer {$studentToken}",
        ]);
        $this->assertSame(200, $stuQPdf->getStatusCode());
        $this->assertStringStartsWith('%PDF-1.4', (string) $stuQPdf->getBody());

        $stuSPdf = $this->request('GET', "/api/v1/dms/documents/{$sDocId}/preview", null, [
            'Authorization' => "Bearer {$studentToken}",
        ]);
        $this->assertSame(403, $stuSPdf->getStatusCode());

        $teaSPdf = $this->request('GET', "/api/v1/dms/documents/{$sDocId}/preview", null, [
            'Authorization' => "Bearer {$teacherToken}",
        ]);
        $this->assertSame(200, $teaSPdf->getStatusCode());
        $this->assertStringStartsWith('%PDF-1.4', (string) $teaSPdf->getBody());

        // 3. S2.8 Answer-Sheet Submission & Red-Pen Canvas Grader updating exam_results
        $subCreate = $this->request('POST', "/api/v1/exams/{$unitExamId}/submissions", [
            'document_ids' => [20],
        ], ['Authorization' => "Bearer {$studentToken}"]);
        $this->assertSame(201, $subCreate->getStatusCode(), (string) $subCreate->getBody());
        $submissionId = (int) $this->decodeJson($subCreate)['submission']['submission_id'];

        $onePxRedPngBase64 = 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==';
        $gradeRes = $this->request('POST', "/api/v1/exams/{$unitExamId}/submissions/{$submissionId}/grade", [
            'marks_obtained' => 47,
            'max_marks' => 50,
            'teacher_remarks' => 'Crisp decimal conversion and number-line proof!',
            'annotations_json' => [
                'strokes' => [['tool' => 'red_pen', 'color' => '#D32F2F', 'width' => 3, 'points' => [[10, 20], [40, 55]]]],
                'stamps' => [['text' => '+5 Full Credit', 'x' => 80, 'y' => 60]],
            ],
            'annotated_png_base64' => $onePxRedPngBase64,
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(200, $gradeRes->getStatusCode(), (string) $gradeRes->getBody());
        $gradedBody = $this->decodeJson($gradeRes);
        $this->assertSame('graded', $gradedBody['submission']['status']);
        $this->assertEquals(47.0, $gradedBody['submission']['marks_obtained']);
        $annDocId = (int) $gradedBody['submission']['annotated_document_id'];
        $this->assertGreaterThan(0, $annDocId);
        $this->createdDocIds[] = $annDocId;
        $this->assertSame(47, $gradedBody['exam_result']['obtained_score']);

        // Student can preview their Red-Pen annotated PNG in DMS and see updated exam_results
        $stuAnnPreview = $this->request('GET', "/api/v1/dms/documents/{$annDocId}/preview", null, [
            'Authorization' => "Bearer {$studentToken}",
        ]);
        $this->assertSame(200, $stuAnnPreview->getStatusCode());
        $this->assertSame('image/png', $stuAnnPreview->getHeaderLine('Content-Type'));

        $resultsBody = $this->decodeJson($this->request('GET', "/api/v1/exams/{$unitExamId}/results", null, [
            'Authorization' => "Bearer {$studentToken}",
        ]));
        $this->assertSame(47, $resultsBody['results'][0]['obtained_score']);

        // Exam Coach goal PATCH & DELETE
        $goalCreate = $this->request('POST', '/api/v1/exam-coach/goals', [
            'subject_id' => 3,
            'target' => 88,
            'date_goal' => '2027-03-15',
        ], ['Authorization' => "Bearer {$studentToken}"]);
        $this->assertSame(201, $goalCreate->getStatusCode());
        $goalId = (int) $this->decodeJson($goalCreate)['goal']['student_goal_id'];

        $goalPatch = $this->request('PATCH', "/api/v1/exam-coach/goals/{$goalId}", [
            'target' => 94,
        ], ['Authorization' => "Bearer {$studentToken}"]);
        $this->assertSame(200, $goalPatch->getStatusCode());
        $this->assertSame(94, $this->decodeJson($goalPatch)['goal']['target']);

        $this->assertSame(200, $this->request('DELETE', "/api/v1/exam-coach/goals/{$goalId}", null, [
            'Authorization' => "Bearer {$studentToken}",
        ])->getStatusCode());

        // Cleanup temporary exams & question bank rows
        $this->pdo->prepare('DELETE FROM exam_results WHERE exam_id = :id')->execute([':id' => $unitExamId]);
        $this->pdo->prepare('DELETE FROM aya_exam_submissions WHERE exam_id = :id')->execute([':id' => $unitExamId]);
        $this->pdo->prepare('DELETE FROM question_paper_questions WHERE question_paper_id = :id')->execute([':id' => $paperId]);
        $this->pdo->prepare('DELETE FROM question_paper_sections WHERE question_paper_id = :id')->execute([':id' => $paperId]);
        $this->pdo->prepare('DELETE FROM question_paper WHERE question_paper_id = :id')->execute([':id' => $paperId]);
        $this->pdo->prepare('DELETE FROM exam_main_exam WHERE exam_main_id = :id')->execute([':id' => $termExamId]);
        $this->pdo->prepare('DELETE FROM exam_main WHERE exam_main_id = :id')->execute([':id' => $termExamId]);
        $this->pdo->prepare('DELETE FROM exam_practice_chapters WHERE exam_practice_id = :id')->execute([':id' => $pracExamId]);
        $this->pdo->prepare('DELETE FROM exam_practice WHERE exam_practice_id = :id')->execute([':id' => $pracExamId]);
        $this->pdo->prepare('DELETE FROM exam WHERE exam_id = :id')->execute([':id' => $unitExamId]);
        $this->pdo->prepare('DELETE FROM question_bank WHERE question_bank_id IN (:a, :b)')->execute([':a' => $mcqId, ':b' => $descId]);
    }

    public function testAssignmentGradingSmileRatingFeedbackDoubtResolutionAnd360Evaluations(): void
    {
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $studentToken = $this->login('student.asha@aya.example.test', 'AyaDemo!2026')['access_token'];
        $guardianToken = $this->login('guardian.meera@aya.example.test', 'AyaDemo!2026')['access_token'];
        $principalToken = $this->login('principal.nair@aya.example.test', 'AyaDemo!2026')['access_token'];
        $hrToken = $this->login('staff.hr@aya.example.test', 'AyaDemo!2026')['access_token'];

        // S2.9 Assignment per-student submissions & grading
        $subsRes = $this->request('GET', '/api/v1/assignments/1/submissions', null, [
            'Authorization' => "Bearer {$teacherToken}",
        ]);
        $this->assertSame(200, $subsRes->getStatusCode());
        $subs = $this->decodeJson($subsRes)['submissions'];
        $this->assertGreaterThanOrEqual(2, count($subs));

        $gradeAsg = $this->request('POST', '/api/v1/assignments/1/submissions/2/grade', [
            'marks_obtained' => 89,
            'max_marks' => 100,
            'grade_label' => 'A',
            'teacher_feedback' => 'Well-drawn fraction bars on every problem!',
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(200, $gradeAsg->getStatusCode(), (string) $gradeAsg->getBody());
        $gradedAsg = $this->decodeJson($gradeAsg)['submission'];
        $this->assertSame(89, $gradedAsg['grade']);
        $this->assertSame('A', $gradedAsg['grade_label']);
        $this->assertTrue($gradedAsg['checked_by_teacher']);

        // S2.9 5-Level Smile-Rating Feedback (`feedback_id = 3`) + Doubt Resolution
        $smileVote = $this->request('POST', '/api/v1/feedback', [
            'feedback_id' => 3,
            'smile_rating' => 2,
            'student_id' => 1001,
        ], ['Authorization' => "Bearer {$guardianToken}"]);
        $this->assertSame(201, $smileVote->getStatusCode(), (string) $smileVote->getBody());
        $smileBody = $this->decodeJson($smileVote);
        $this->assertSame(2, $smileBody['smile_rating']);
        // Student rated 5 ('c') in seed 04, guardian rated 2 ('b' -> not understood) -> guardian override 'cb' => 'no'
        $this->assertSame('cb', $smileBody['vote_charac']);
        $this->assertSame('no', $smileBody['effective_outcome']);
        $this->assertEqualsWithDelta(3.5, (float) $smileBody['results']['avg_smile_rating'], 0.01);

        $doubtCreate = $this->request('POST', '/api/v1/feedback/3/doubts', [
            'title' => 'Pacing question on stanza 2',
            'description' => 'Could we review metaphor examples in stanza 2?',
        ], ['Authorization' => "Bearer {$studentToken}"]);
        $this->assertSame(201, $doubtCreate->getStatusCode());
        $doubtId = (int) $this->decodeJson($doubtCreate)['doubt']['feedback_doubt_chat_id'];

        $doubtResolve = $this->request('PATCH', "/api/v1/feedback/3/doubts/{$doubtId}", [
            'is_resolved' => true,
            'teacher_reply' => 'Great question! Added 3 metaphor flashcards to Chapter 1.',
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(200, $doubtResolve->getStatusCode(), (string) $doubtResolve->getBody());
        $this->assertTrue($this->decodeJson($doubtResolve)['is_resolved']);

        // Reset feedback_id = 3 guardian smile rating so reruns stay deterministic
        $this->pdo->exec("DELETE FROM feedback_polls WHERE feedback_id = 3 AND user_sub_account_type = 'guardian'");
        $this->pdo->exec("UPDATE feedback_student_list SET vote_charac = 'ca', guardian_smile_rating = NULL WHERE feedback_student_list_id = 3");
        $this->pdo->exec('UPDATE feedback_results SET valid_yes = 1, valid_no = 0, avg_smile_rating = 5.00 WHERE feedback_id = 3');

        // S2.10 360-Degree 5-Dimension Evaluations & Reporting Hierarchy
        $stuEval = $this->request('POST', '/api/v1/evaluations', [
            'target_type' => 'student',
            'target_id' => 1001,
            'subject_id' => 1,
            'evaluation_month' => '2027-01',
            'academics_mastery' => 5,
            'discipline_punctuality' => 5,
            'participation_teamwork' => 5,
            'communication' => 4,
            'initiative_growth' => 5,
            'strengths_note' => 'Leads peer study groups with clarity.',
            'improvement_note' => 'Explore enrichment proof puzzles.',
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(201, $stuEval->getStatusCode(), (string) $stuEval->getBody());
        $evalObj = $this->decodeJson($stuEval)['evaluation'];
        $this->assertEquals(4.8, $evalObj['overall_score']);
        $this->assertSame(96, $evalObj['overall_percentage']);

        // Teacher cannot evaluate a non-subordinate staff member (6001 reports to HR 13, not Teacher 1)
        $forbiddenStaffEval = $this->request('POST', '/api/v1/evaluations', [
            'target_type' => 'staff',
            'target_id' => 6001,
            'evaluation_month' => '2027-01',
            'academics_mastery' => 4,
            'discipline_punctuality' => 4,
            'participation_teamwork' => 4,
            'communication' => 4,
            'initiative_growth' => 4,
        ], ['Authorization' => "Bearer {$teacherToken}"]);
        $this->assertSame(403, $forbiddenStaffEval->getStatusCode());

        // Principal evaluates teacher 3001; HR evaluates staff 6001
        $this->assertSame(201, $this->request('POST', '/api/v1/evaluations', [
            'target_type' => 'teacher',
            'target_id' => 3001,
            'subject_id' => 1,
            'evaluation_month' => '2027-01',
            'academics_mastery' => 5,
            'discipline_punctuality' => 5,
            'participation_teamwork' => 4,
            'communication' => 5,
            'initiative_growth' => 5,
            'strengths_note' => 'Outstanding interactive quiz engagement.',
        ], ['Authorization' => "Bearer {$principalToken}"])->getStatusCode());

        $this->assertSame(201, $this->request('POST', '/api/v1/evaluations', [
            'target_type' => 'staff',
            'target_id' => 6001,
            'evaluation_month' => '2027-01',
            'academics_mastery' => 5,
            'discipline_punctuality' => 5,
            'participation_teamwork' => 5,
            'communication' => 4,
            'initiative_growth' => 4,
            'strengths_note' => 'Fast admissions document verification turnaround.',
        ], ['Authorization' => "Bearer {$hrToken}"])->getStatusCode());

        // Student sees ONLY own student evaluations and is denied reporting hierarchy
        $stuList = $this->decodeJson($this->request('GET', '/api/v1/evaluations', null, [
            'Authorization' => "Bearer {$studentToken}",
        ]))['evaluations'];
        $this->assertNotEmpty($stuList);
        foreach ($stuList as $ev) {
            $this->assertSame('student', $ev['target_type']);
            $this->assertSame(1001, $ev['target_id']);
        }
        $this->assertSame(403, $this->request('GET', '/api/v1/evaluations/hierarchy', null, [
            'Authorization' => "Bearer {$studentToken}",
        ])->getStatusCode());

        // Principal fetches Supervisor -> Subordinate reporting tree & target-type summaries
        $hierRes = $this->request('GET', '/api/v1/evaluations/hierarchy', null, [
            'Authorization' => "Bearer {$principalToken}",
        ]);
        $this->assertSame(200, $hierRes->getStatusCode(), (string) $hierRes->getBody());
        $hier = $this->decodeJson($hierRes);
        $this->assertNotEmpty($hier['reporting_tree']);
        $this->assertNotEmpty($hier['supervisor_links']);
        $this->assertGreaterThan(0, $hier['summary_by_target_type']['student']['evaluation_count']);
        $this->assertGreaterThan(0, $hier['summary_by_target_type']['teacher']['evaluation_count']);
        $this->assertGreaterThan(0, $hier['summary_by_target_type']['staff']['evaluation_count']);

        $this->pdo->exec("DELETE FROM aya_evaluations WHERE evaluation_month = '2027-01'");
    }

    /**
     * @return array<string, mixed>
     */
    private function login(string $identifier, string $password): array
    {
        $res = $this->request('POST', '/api/v1/auth/login', [
            'identifier' => $identifier,
            'password' => $password,
        ]);
        $this->assertSame(200, $res->getStatusCode(), (string) $res->getBody());
        return $this->decodeJson($res);
    }

    /**
     * @param array<string, mixed>|null $jsonBody
     * @param array<string, string> $headers
     */
    private function request(string $method, string $path, ?array $jsonBody = null, array $headers = []): ResponseInterface
    {
        $factory = new ServerRequestFactory();
        $uriParts = explode('?', $path, 2);
        $req = $factory->createServerRequest($method, $uriParts[0]);
        if (isset($uriParts[1])) {
            parse_str($uriParts[1], $query);
            $req = $req->withQueryParams($query);
        }

        foreach ($headers as $k => $v) {
            $req = $req->withHeader($k, $v);
        }

        if ($jsonBody !== null) {
            $encoded = json_encode($jsonBody, JSON_THROW_ON_ERROR);
            $stream = (new StreamFactory())->createStream($encoded);
            $req = $req->withHeader('Content-Type', 'application/json')->withBody($stream);
        }

        return $this->app->handle($req);
    }

    /**
     * @return array<string, mixed>
     */
    private function decodeJson(ResponseInterface $response): array
    {
        $decoded = json_decode((string) $response->getBody(), true, 512, JSON_THROW_ON_ERROR);
        $this->assertIsArray($decoded);
        return $decoded;
    }

    private function removeDir(string $dir): void
    {
        if (!is_dir($dir)) {
            return;
        }
        $items = scandir($dir);
        if (!is_array($items)) {
            return;
        }
        foreach ($items as $item) {
            if ($item === '.' || $item === '..') {
                continue;
            }
            $path = $dir . DIRECTORY_SEPARATOR . $item;
            if (is_dir($path)) {
                $this->removeDir($path);
            } else {
                @unlink($path);
            }
        }
        @rmdir($dir);
    }
}
