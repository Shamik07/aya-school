<?php

declare(strict_types=1);

namespace Aya\Tests;

use Aya\AppBootstrap;
use Aya\Config\AppConfig;
use Aya\Service\Stage4MessagingSocialService;
use dbconnect;
use PDO;
use PHPUnit\Framework\TestCase;
use Psr\Http\Message\ResponseInterface;
use Slim\App;
use Slim\Psr7\Factory\ServerRequestFactory;
use Slim\Psr7\Factory\StreamFactory;

require_once dirname(__DIR__) . '/app/api/dbconnect.php';

final class Stage4MessagingSocialMapsTest extends TestCase
{
    private App $app;
    private PDO $pdo;
    private string $storageRoot;

    /** @var list<int> */
    private array $createdThreadIds = [];
    /** @var list<int> */
    private array $createdChatIds = [];
    /** @var list<int> */
    private array $createdClubIds = [];
    /** @var list<int> */
    private array $createdEventIds = [];
    /** @var list<int> */
    private array $createdDiscussIds = [];
    /** @var list<int> */
    private array $createdNewsIds = [];
    /** @var list<int> */
    private array $createdEnquiryIds = [];
    /** @var list<int> */
    private array $createdReviewIds = [];
    /** @var list<int> */
    private array $createdLeadIds = [];
    /** @var list<int> */
    private array $createdBusIds = [];
    /** @var list<int> */
    private array $createdPrincipalReqIds = [];
    /** @var list<int> */
    private array $createdHrReqIds = [];
    /** @var list<int> */
    private array $createdSupportTicketIds = [];

    protected function setUp(): void
    {
        parent::setUp();
        dbconnect::reset();

        $this->storageRoot = sys_get_temp_dir() . '/aya_stage4_test_' . bin2hex(random_bytes(6));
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
            dmsMaxUploadBytes: 2 * 1024 * 1024
        );

        $this->pdo = (new dbconnect())->pdoConnect();
        $this->app = AppBootstrap::create($config, $this->pdo);
    }

    protected function tearDown(): void
    {
        // Always restore Student 1001 location_tracking = 0 privacy baseline
        $this->pdo->prepare(
            'UPDATE prime_students SET location_tracking = 0, location_consent_by_prime_id = NULL, location_consent_updated_at = NULL WHERE student_id = 1001'
        )->execute();
        $this->pdo->prepare('DELETE FROM location_log WHERE student_id = 1001')->execute();

        // Restore seeded discuss #2 flagged state if moderated
        $this->pdo->prepare(
            'UPDATE discuss SET is_flagged = 1, flag_reviewed = 0, moderation_status = "flagged_pending", moderation_note = NULL WHERE discuss_id = 2'
        )->execute();

        foreach ($this->createdThreadIds as $tid) {
            $this->pdo->prepare('DELETE FROM aya_context_messages WHERE thread_id = :id')->execute([':id' => $tid]);
            $this->pdo->prepare('DELETE FROM aya_context_threads WHERE thread_id = :id')->execute([':id' => $tid]);
        }
        foreach ($this->createdChatIds as $cid) {
            $this->pdo->prepare('DELETE FROM chat_users WHERE chat_id = :id')->execute([':id' => $cid]);
            $this->pdo->prepare('DELETE FROM chat WHERE chat_id = :id')->execute([':id' => $cid]);
        }
        foreach ($this->createdClubIds as $cid) {
            $this->pdo->prepare('DELETE FROM aya_context_threads WHERE context_type = "club" AND context_id = :id')->execute([':id' => $cid]);
            $this->pdo->prepare('DELETE FROM club_images WHERE club_id = :id')->execute([':id' => $cid]);
            $this->pdo->prepare('DELETE FROM club_events WHERE club_id = :id')->execute([':id' => $cid]);
            $this->pdo->prepare('DELETE FROM club_admins WHERE club_id = :id')->execute([':id' => $cid]);
            $this->pdo->prepare('DELETE FROM club_members WHERE club_id = :id')->execute([':id' => $cid]);
            $this->pdo->prepare('DELETE FROM club WHERE club_id = :id')->execute([':id' => $cid]);
        }
        foreach ($this->createdEventIds as $eid) {
            $this->pdo->prepare('DELETE FROM aya_context_threads WHERE context_type = "event" AND context_id = :id')->execute([':id' => $eid]);
            $this->pdo->prepare('DELETE FROM event_images WHERE event_id = :id')->execute([':id' => $eid]);
            $this->pdo->prepare('DELETE FROM event_itineraries WHERE event_id = :id')->execute([':id' => $eid]);
            $this->pdo->prepare('DELETE FROM event_prime_attendees WHERE event_id = :id')->execute([':id' => $eid]);
            $this->pdo->prepare('DELETE FROM event_attendees WHERE event_id = :id')->execute([':id' => $eid]);
            $this->pdo->prepare('DELETE FROM club_events WHERE event_id = :id')->execute([':id' => $eid]);
            $this->pdo->prepare('DELETE FROM aya_events WHERE event_id = :id')->execute([':id' => $eid]);
        }
        foreach ($this->createdDiscussIds as $did) {
            $this->pdo->prepare('DELETE FROM aya_context_threads WHERE context_type = "discuss" AND context_id = :id')->execute([':id' => $did]);
            $this->pdo->prepare('DELETE duv FROM discuss_user_votes duv INNER JOIN discuss_polls dp ON dp.discuss_poll_id = duv.discuss_poll_id WHERE dp.discuss_id = :id')->execute([':id' => $did]);
            $this->pdo->prepare('DELETE FROM discuss_polls WHERE discuss_id = :id')->execute([':id' => $did]);
            $this->pdo->prepare('DELETE FROM discuss_user_prime WHERE discuss_id = :id')->execute([':id' => $did]);
            $this->pdo->prepare('UPDATE discuss SET created_by_discuss_user_id = NULL WHERE discuss_id = :id')->execute([':id' => $did]);
            $this->pdo->prepare('DELETE FROM discuss_users WHERE discuss_id = :id')->execute([':id' => $did]);
            $this->pdo->prepare('DELETE FROM discuss WHERE discuss_id = :id')->execute([':id' => $did]);
        }
        foreach ($this->createdNewsIds as $nid) {
            $this->pdo->prepare('DELETE FROM aya_context_threads WHERE context_type = "news" AND context_id = :id')->execute([':id' => $nid]);
            $this->pdo->prepare('DELETE nl FROM news_likes nl INNER JOIN news_published np ON np.news_published_id = nl.news_published_id WHERE np.news_id = :id')->execute([':id' => $nid]);
            $this->pdo->prepare('DELETE nf FROM news_favorites nf INNER JOIN news_published np ON np.news_published_id = nf.news_published_id WHERE np.news_id = :id')->execute([':id' => $nid]);
            $this->pdo->prepare('DELETE FROM news_published WHERE news_id = :id')->execute([':id' => $nid]);
            $this->pdo->prepare('DELETE FROM news_pages WHERE news_id = :id')->execute([':id' => $nid]);
            $this->pdo->prepare('DELETE FROM news WHERE news_id = :id')->execute([':id' => $nid]);
        }
        foreach ($this->createdEnquiryIds as $enqId) {
            $this->pdo->prepare('DELETE FROM aya_context_threads WHERE context_type = "enquiry" AND context_id = :id')->execute([':id' => $enqId]);
            $this->pdo->prepare('DELETE FROM enquiries WHERE enquiry_id = :id')->execute([':id' => $enqId]);
        }
        foreach ($this->createdReviewIds as $rid) {
            $this->pdo->prepare('DELETE FROM guest_review_user_prime WHERE guest_review_id = :id')->execute([':id' => $rid]);
            $this->pdo->prepare('DELETE FROM guest_reviews WHERE guest_review_id = :id')->execute([':id' => $rid]);
        }
        foreach ($this->createdLeadIds as $lid) {
            $this->pdo->prepare('DELETE FROM aya_google_school_leads WHERE lead_id = :id')->execute([':id' => $lid]);
        }
        foreach ($this->createdBusIds as $bid) {
            $this->pdo->prepare('DELETE FROM location_log WHERE school_bus_id = :id')->execute([':id' => $bid]);
            $this->pdo->prepare('DELETE FROM school_bus_students WHERE school_bus_id = :id')->execute([':id' => $bid]);
            $this->pdo->prepare('DELETE FROM aya_school_bus_stops WHERE school_bus_id = :id')->execute([':id' => $bid]);
            $this->pdo->prepare('DELETE FROM school_bus_drivers WHERE school_bus_id = :id')->execute([':id' => $bid]);
            $this->pdo->prepare('DELETE FROM school_bus WHERE school_bus_id = :id')->execute([':id' => $bid]);
        }
        foreach ($this->createdPrincipalReqIds as $id) {
            $this->pdo->prepare('DELETE FROM request_principal WHERE request_principal_id = :id')->execute([':id' => $id]);
        }
        foreach ($this->createdHrReqIds as $id) {
            $this->pdo->prepare('DELETE FROM request_hr WHERE hr_request_id = :id')->execute([':id' => $id]);
        }
        foreach ($this->createdSupportTicketIds as $tid) {
            $this->pdo->prepare('DELETE FROM aya_context_threads WHERE context_type = "support_founder" AND context_id = :id')->execute([':id' => $tid]);
            $this->pdo->prepare('DELETE FROM client_support_messages WHERE client_support_id = :id')->execute([':id' => $tid]);
            $this->pdo->prepare('DELETE FROM client_support_prime_users WHERE client_support_id = :id')->execute([':id' => $tid]);
            $this->pdo->prepare('UPDATE client_support SET created_by_client_support_user_id = NULL WHERE client_support_id = :id')->execute([':id' => $tid]);
            $this->pdo->prepare('DELETE FROM client_support_users WHERE client_support_id = :id')->execute([':id' => $tid]);
            $this->pdo->prepare('DELETE FROM client_support WHERE client_support_id = :id')->execute([':id' => $tid]);
        }

        if (is_dir($this->storageRoot)) {
            @rmdir($this->storageRoot);
        }
        parent::tearDown();
    }

    public function testS41Unified12ContextThreadEngineDeltaSyncAndChildSafetyModeration(): void
    {
        $principalToken = $this->login('principal.nair@aya.example.test')['access_token'];
        $studentLogin = $this->login('student.asha@aya.example.test');
        $studentToken = $studentLogin['access_token'];
        $studentPrimeId = (int) ($studentLogin['active_context']['prime_id'] ?? 0);
        $this->assertGreaterThan(0, $studentPrimeId);
        $s2TeacherToken = $this->login('teacher.s2@aya.example.test')['access_token'];

        // Principal sees seeded threads across all 12 Native Android contexts
        $listRes = $this->request('GET', '/api/v1/threads', null, $this->bearer($principalToken));
        $this->assertSame(200, $listRes->getStatusCode(), (string) $listRes->getBody());
        $threads = $this->decodeJson($listRes)['threads'];
        $presentTypes = array_values(array_unique(array_column($threads, 'context_type')));
        foreach (Stage4MessagingSocialService::CONTEXT_TYPES as $expectedCtx) {
            $this->assertContains($expectedCtx, $presentTypes, "Seeded thread missing context_type={$expectedCtx}");
        }

        // Student cannot access back-office staff_only threads (assign_task / vacancy / support_founder)
        $stuStaffCtx = $this->request('GET', '/api/v1/threads?context_type=assign_task', null, $this->bearer($studentToken));
        $this->assertSame(403, $stuStaffCtx->getStatusCode());
        $stuVacCtx = $this->request('GET', '/api/v1/threads?context_type=vacancy', null, $this->bearer($studentToken));
        $this->assertSame(403, $stuVacCtx->getStatusCode());

        // Create a new direct_group thread with explicit participant list and test after_id delta-sync
        $createRes = $this->request('POST', '/api/v1/threads', [
            'context_type' => 'direct_group',
            'title' => 'PHPUnit Grade 5 Olympiad Study Group',
            'initial_message' => 'First study problem posted!',
            'participant_prime_ids' => [$studentPrimeId],
        ], $this->bearer($principalToken));
        $this->assertSame(201, $createRes->getStatusCode(), (string) $createRes->getBody());
        $thread = $this->decodeJson($createRes)['thread'];
        $this->createdThreadIds[] = (int) $thread['thread_id'];
        $chatCtxId = (int) $thread['context_id'];
        $this->createdChatIds[] = $chatCtxId;

        $feed1 = $this->request('GET', "/api/v1/threads/direct_group/{$chatCtxId}/messages?after_id=0", null, $this->bearer($studentToken));
        $this->assertSame(200, $feed1->getStatusCode());
        $feed1Json = $this->decodeJson($feed1);
        $this->assertCount(1, $feed1Json['messages']);
        $cursor1 = (int) $feed1Json['latest_id'];
        $this->assertGreaterThan(0, $cursor1);

        // Student posts second message
        $post2 = $this->request('POST', "/api/v1/threads/direct_group/{$chatCtxId}/messages", [
            'body' => 'Solved question #1 using fraction bars!',
            'attachment_document_id' => 40,
        ], $this->bearer($studentToken));
        $this->assertSame(201, $post2->getStatusCode(), (string) $post2->getBody());

        // Delta-sync with after_id = cursor1 returns ONLY the 1 new message
        $delta = $this->request('GET', "/api/v1/threads/direct_group/{$chatCtxId}/messages?after_id={$cursor1}", null, $this->bearer($principalToken));
        $this->assertSame(200, $delta->getStatusCode());
        $deltaJson = $this->decodeJson($delta);
        $this->assertCount(1, $deltaJson['messages']);
        $this->assertSame(40, $deltaJson['messages'][0]['attachment_document_id']);
        $this->assertGreaterThan($cursor1, (int) $deltaJson['latest_id']);

        // Cross-tenant School 2 teacher blocked from School 1 thread
        $crossTenant = $this->request('GET', "/api/v1/threads/direct_group/{$chatCtxId}/messages", null, $this->bearer($s2TeacherToken));
        $this->assertSame(403, $crossTenant->getStatusCode());
        $this->assertSame('forbidden_school_access', $this->decodeJson($crossTenant)['error']['code']);

        // Student cannot toggle moderation (`403 forbidden_role`)
        $stuMod = $this->request('PATCH', "/api/v1/threads/direct_group/{$chatCtxId}/moderation", [
            'chat_active' => false,
        ], $this->bearer($studentToken));
        $this->assertSame(403, $stuMod->getStatusCode());

        // Principal disables chat_active -> student post rejected with `403 thread_chat_disabled`!
        $modOff = $this->request('PATCH', "/api/v1/threads/direct_group/{$chatCtxId}/moderation", [
            'chat_active' => false,
        ], $this->bearer($principalToken));
        $this->assertSame(200, $modOff->getStatusCode());
        $this->assertFalse($this->decodeJson($modOff)['thread']['chat_active']);

        $blockedPost = $this->request('POST', "/api/v1/threads/direct_group/{$chatCtxId}/messages", [
            'body' => 'Trying to post while chat is muted',
        ], $this->bearer($studentToken));
        $this->assertSame(403, $blockedPost->getStatusCode());
        $this->assertSame('thread_chat_disabled', $this->decodeJson($blockedPost)['error']['code']);
    }

    public function testS42ClubsAndEventsHubsWithItinerariesRsvpAndDmsGallery(): void
    {
        $teacherToken = $this->login('teacher.kabir@aya.example.test')['access_token'];
        $studentRohanToken = $this->login('student.rohan@aya.example.test')['access_token'];

        $createClub = $this->request('POST', '/api/v1/clubs', [
            'title' => 'Astronomy & Skywatch Club',
            'category' => 'science',
            'club_abb' => 'AST',
            'description' => 'Telescope observation nights andlunar crater mapping.',
            'meeting_schedule' => 'Fridays 5:30 PM',
            'cover_document_id' => 40,
            'gallery_document_ids' => [40],
        ], $this->bearer($teacherToken));
        $this->assertSame(201, $createClub->getStatusCode(), (string) $createClub->getBody());
        $club = $this->decodeJson($createClub)['club'];
        $clubId = (int) $club['club_id'];
        $this->createdClubIds[] = $clubId;
        $this->assertArrayHasKey('about', $club);
        $this->assertArrayHasKey('members', $club);
        $this->assertArrayHasKey('linked_events', $club);
        $this->assertArrayHasKey('gallery_documents', $club);
        $this->assertArrayHasKey('thread_summary', $club);

        // Rohan joins club
        $joinRes = $this->request('POST', "/api/v1/clubs/{$clubId}/join", [], $this->bearer($studentRohanToken));
        $this->assertSame(200, $joinRes->getStatusCode());
        $this->assertSame(2, $this->decodeJson($joinRes)['number_of_members']);

        // Create Event linked to club with initial itinerary + add/update/delete itinerary + RSVP
        $createEvent = $this->request('POST', '/api/v1/events', [
            'title' => 'Winter Telescope Observation Night',
            'event_type' => 'astronomy',
            'location' => 'Rooftop Solar Terrace',
            'description' => 'Jupiter moons and Orion nebula observation.',
            'start_date' => '2027-01-25T18:00:00Z',
            'end_date' => '2027-01-25T20:30:00Z',
            'club_id' => $clubId,
            'gallery_document_ids' => [41],
            'itineraries' => [
                ['title' => 'Telescope Alignment Briefing', 'location' => 'Room 101', 'sort_order' => 1],
            ],
        ], $this->bearer($teacherToken));
        $this->assertSame(201, $createEvent->getStatusCode(), (string) $createEvent->getBody());
        $event = $this->decodeJson($createEvent)['event'];
        $eventId = (int) $event['event_id'];
        $this->createdEventIds[] = $eventId;
        $this->assertCount(1, $event['itineraries']);

        $addSlot = $this->request('POST', "/api/v1/events/{$eventId}/itineraries", [
            'title' => 'Jupiter & Galilean Moons Viewing',
            'description' => 'Live eyepiece rotation by division.',
            'location' => 'Terrace West',
            'sort_order' => 2,
        ], $this->bearer($teacherToken));
        $this->assertSame(201, $addSlot->getStatusCode());
        $slotId = (int) $this->decodeJson($addSlot)['itinerary']['itinerary_id'];

        $patchSlot = $this->request('PATCH', "/api/v1/events/{$eventId}/itineraries/{$slotId}", [
            'title' => 'Jupiter & Saturn Viewing Session',
        ], $this->bearer($teacherToken));
        $this->assertSame(200, $patchSlot->getStatusCode());
        $this->assertSame('Jupiter & Saturn Viewing Session', $this->decodeJson($patchSlot)['itinerary']['title']);

        $rsvp = $this->request('POST', "/api/v1/events/{$eventId}/rsvp", [
            'status' => 'going',
        ], $this->bearer($studentRohanToken));
        $this->assertSame(200, $rsvp->getStatusCode());
        $this->assertSame(2, $this->decodeJson($rsvp)['attendees_count']);

        // Verify club detail now lists the linked event
        $clubShow = $this->request('GET', "/api/v1/clubs/{$clubId}", null, $this->bearer($studentRohanToken));
        $this->assertNotEmpty($this->decodeJson($clubShow)['club']['linked_events']);

        $delSlot = $this->request('DELETE', "/api/v1/events/{$eventId}/itineraries/{$slotId}", null, $this->bearer($teacherToken));
        $this->assertSame(200, $delSlot->getStatusCode());
    }

    public function testS43DiscussionPollsFlaggedReviewDiscussAndFlipNewsModeration(): void
    {
        $teacherToken = $this->login('teacher.kabir@aya.example.test')['access_token'];
        $studentAshaToken = $this->login('student.asha@aya.example.test')['access_token'];
        $studentRohanToken = $this->login('student.rohan@aya.example.test')['access_token'];

        // Create 3-option poll
        $pollCreate = $this->request('POST', '/api/v1/discuss', [
            'title' => 'Best Workshop Topic for Mathematics Week?',
            'message' => 'Pick one interactive workshop for Friday afternoon.',
            'category' => 'academics',
            'options' => ['Origami Geometry', ' Abacus Speed Arena', ' Cryptology Puzzles'],
        ], $this->bearer($teacherToken));
        $this->assertSame(201, $pollCreate->getStatusCode(), (string) $pollCreate->getBody());
        $poll = $this->decodeJson($pollCreate)['discuss'];
        $discussId = (int) $poll['discuss_id'];
        $this->createdDiscussIds[] = $discussId;
        $opt1 = (int) $poll['options'][0]['option_id'];
        $opt2 = (int) $poll['options'][1]['option_id'];

        // Asha votes opt1, Rohan votes opt2 -> 1 + 1 = 2 total votes (50% / 50%)
        $this->assertSame(200, $this->request('POST', "/api/v1/discuss/{$discussId}/vote", ['option_id' => $opt1], $this->bearer($studentAshaToken))->getStatusCode());
        $v2 = $this->request('POST', "/api/v1/discuss/{$discussId}/vote", ['option_id' => $opt2], $this->bearer($studentRohanToken));
        $this->assertSame(200, $v2->getStatusCode());
        $this->assertSame(2, $this->decodeJson($v2)['discuss']['total_vote_count']);

        // Asha re-votes opt2 -> idempotently moves vote so total stays 2 and opt2 has 2 votes (100%)!
        $reVote = $this->request('POST', "/api/v1/discuss/{$discussId}/vote", ['option_id' => $opt2], $this->bearer($studentAshaToken));
        $this->assertSame(200, $reVote->getStatusCode());
        $reVoteDiscuss = $this->decodeJson($reVote)['discuss'];
        $this->assertSame(2, $reVoteDiscuss['total_vote_count']);
        $this->assertSame(0, $reVoteDiscuss['options'][0]['vote_count']);
        $this->assertSame(2, $reVoteDiscuss['options'][1]['vote_count']);
        $this->assertSame(100.0, (float) $reVoteDiscuss['options'][1]['percentage']);

        // Flagged ReviewDiscuss queue & hide_remove moderation
        $flaggedQueue = $this->request('GET', '/api/v1/discuss/flagged', null, $this->bearer($teacherToken));
        $this->assertSame(200, $flaggedQueue->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($flaggedQueue)['discussions']);

        $flagIt = $this->request('POST', "/api/v1/discuss/{$discussId}/flag", [
            'reason' => 'Testing ReviewDiscuss moderator workflow',
        ], $this->bearer($studentRohanToken));
        $this->assertSame(200, $flagIt->getStatusCode());
        $this->assertSame('flagged_pending', $this->decodeJson($flagIt)['discuss']['moderation_status']);

        $modHide = $this->request('POST', "/api/v1/discuss/{$discussId}/moderate", [
            'action' => 'hide_remove',
            'note' => 'Hidden during PHPUnit moderation check',
        ], $this->bearer($teacherToken));
        $this->assertSame(200, $modHide->getStatusCode());
        $this->assertSame('hidden_removed', $this->decodeJson($modHide)['discuss']['moderation_status']);

        // Hidden post no longer appears in active student feed
        $studentFeed = $this->decodeJson($this->request('GET', '/api/v1/discuss', null, $this->bearer($studentAshaToken)))['discussions'];
        $this->assertNotContains($discussId, array_column($studentFeed, 'discuss_id'));

        // Flip-News: Student submission defaults to pending_review -> Teacher publishes -> Student likes & favorites
        $stuNews = $this->request('POST', '/api/v1/news', [
            'headline' => 'Student Solar Oven Experiment Reaches 92C',
            'edition' => 'campus_buzz',
            'status' => 'published', // even if student asks for published, backend enforces pending_review!
            'pages' => [
                ['page_number' => 1, 'headline' => 'Foil Reflector Setup', 'body' => 'Cardboard reflector box lined with aluminum foil.', 'image_document_id' => 40],
                ['page_number' => 2, 'headline' => 'Thermal Curve', 'body' => 'Reached 92 Celsius at 12:30 PM solar noon.'],
            ],
        ], $this->bearer($studentAshaToken));
        $this->assertSame(201, $stuNews->getStatusCode(), (string) $stuNews->getBody());
        $article = $this->decodeJson($stuNews)['article'];
        $newsId = (int) $article['news_id'];
        $this->createdNewsIds[] = $newsId;
        $this->assertSame('pending_review', $article['status']);
        $this->assertCount(2, $article['pages']);

        // Student cannot self-publish (`403 forbidden_role`)
        $stuSelfPub = $this->request('POST', "/api/v1/news/{$newsId}/moderate", ['decision' => 'publish'], $this->bearer($studentAshaToken));
        $this->assertSame(403, $stuSelfPub->getStatusCode());

        // Teacher publishes
        $pubRes = $this->request('POST', "/api/v1/news/{$newsId}/moderate", [
            'decision' => 'publish',
            'editor_note' => 'Great measurements, Asha! Published to Campus Buzz.',
        ], $this->bearer($teacherToken));
        $this->assertSame(200, $pubRes->getStatusCode());
        $this->assertSame('published', $this->decodeJson($pubRes)['article']['status']);

        $likeRes = $this->request('POST', "/api/v1/news/{$newsId}/like", [], $this->bearer($studentRohanToken));
        $this->assertSame(200, $likeRes->getStatusCode());
        $this->assertTrue($this->decodeJson($likeRes)['is_liked']);
        $this->assertSame(1, $this->decodeJson($likeRes)['likes_count']);
    }

    public function testS44Public14TabMicrositeCmsEditorsAndMainGoogleSchoolsPipeline(): void
    {
        // Public unauthenticated 14-Tab Microsite check
        $microRes = $this->request('GET', '/api/v1/guest-schools/1/microsite');
        $this->assertSame(200, $microRes->getStatusCode(), (string) $microRes->getBody());
        $microRaw = (string) $microRes->getBody();
        $micro = $this->decodeJson($microRes);

        $expected14Tabs = [
            'home', 'founders', 'principal', 'teachers', 'staff', 'alumni',
            'courses_and_fees', 'results', 'gallery', 'reviews', 'vacancies',
            'location_map', 'contact', 'enquire_config',
        ];
        foreach ($expected14Tabs as $tabKey) {
            $this->assertArrayHasKey($tabKey, $micro['tabs'], "Missing microsite tab: {$tabKey}");
        }
        // Zero private student/guardian email PII leak
        $this->assertStringNotContainsString('student.asha@aya.example.test', $microRaw);
        $this->assertStringNotContainsString('guardian.meera@aya.example.test', $microRaw);

        // Public enquiry lead submission
        $enqRes = $this->request('POST', '/api/v1/guest-schools/1/enquiries', [
            'inquirer_name' => 'Pooja Kulkarni',
            'inquirer_phone' => '+910000000555',
            'target_grade' => 'Grade 5',
            'description' => 'Requesting Grade 5 campus tour and scholarship details.',
        ]);
        $this->assertSame(201, $enqRes->getStatusCode(), (string) $enqRes->getBody());
        $this->createdEnquiryIds[] = (int) $this->decodeJson($enqRes)['enquiry']['enquiry_id'];

        // Authenticated CMS Section Editor (`contact_location`)
        $adminToken = $this->loginAdminSchool1();
        $cmsRes = $this->request('PUT', '/api/v1/schools/1/microsite/contact_location', [
            'lat' => 19.076090,
            'lng' => 72.877426,
            'city' => 'Mumbai',
            'office_hours' => 'Mon - Sat, 8:00 AM - 4:30 PM IST',
        ], $this->bearer($adminToken));
        $this->assertSame(200, $cmsRes->getStatusCode(), (string) $cmsRes->getBody());
        $this->assertSame('Mon - Sat, 8:00 AM - 4:30 PM IST', $this->decodeJson($cmsRes)['microsite']['contact']['office_hours']);

        // Authenticated review
        $guardianToken = $this->login('guardian.meera@aya.example.test')['access_token'];
        $revRes = $this->request('POST', '/api/v1/guest-schools/1/reviews', [
            'stars' => 5,
            'title' => 'Responsive Faculty & Safe Bus Fleet',
            'description' => 'Very happy with Grade 5-A communication.',
        ], $this->bearer($guardianToken));
        $this->assertSame(201, $revRes->getStatusCode());
        $this->createdReviewIds[] = (int) $this->decodeJson($revRes)['review']['review_id'];

        // Main Super-Admin Google Schools Lead Pipeline
        $mainToken = $this->login('founder.main@aya.example.test')['access_token'];
        $teacherToken = $this->login('teacher.kabir@aya.example.test')['access_token'];
        $this->assertSame(403, $this->request('GET', '/api/v1/admin/google-schools', null, $this->bearer($teacherToken))->getStatusCode());

        $leadCreate = $this->request('POST', '/api/v1/admin/google-schools', [
            'school_name' => 'Konkan Coastal Public School',
            'city' => 'Mumbai',
            'lat' => 19.0596,
            'lng' => 72.8295,
            'lead_status' => 'discovered',
        ], $this->bearer($mainToken));
        $this->assertSame(201, $leadCreate->getStatusCode());
        $leadId = (int) $this->decodeJson($leadCreate)['lead']['lead_id'];
        $this->createdLeadIds[] = $leadId;

        $leadPatch = $this->request('PATCH', "/api/v1/admin/google-schools/{$leadId}", [
            'lead_status' => 'demo_scheduled',
            'notes' => 'Live demo booked with trustee.',
        ], $this->bearer($mainToken));
        $this->assertSame(200, $leadPatch->getStatusCode());
        $this->assertSame('demo_scheduled', $this->decodeJson($leadPatch)['lead']['lead_status']);
    }

    public function testS45PublicMapBusFleetCrudAndStrictGuardianOptInLocateMyChild24hRetention(): void
    {
        // 1. Public Map of Schools
        $mapRes = $this->request('GET', '/api/v1/guest-schools/map?city=Mumbai');
        $this->assertSame(200, $mapRes->getStatusCode());
        $pins = $this->decodeJson($mapRes)['pins'];
        $this->assertNotEmpty($pins);
        $this->assertSame('Mumbai', $pins[0]['city']);

        // 2. Transport Officer (`staff_type_d` Rajesh Sawant) Bus Fleet CRUD
        $transportToken = $this->login('staff.transport@aya.example.test')['access_token'];
        $guardianToken = $this->login('guardian.meera@aya.example.test')['access_token'];
        $teacherToken = $this->login('teacher.kabir@aya.example.test')['access_token'];
        $studentToken = $this->login('student.asha@aya.example.test')['access_token'];
        $s2TeacherToken = $this->login('teacher.s2@aya.example.test')['access_token'];

        $busCreate = $this->request('POST', '/api/v1/transit/buses', [
            'bus_name' => 'Bus 03 - West Garden Shuttle',
            'registration_number' => 'MH-03-AB-3099',
            'route_title' => 'West Garden - Campus Gate',
            'capacity' => 32,
        ], $this->bearer($transportToken));
        $this->assertSame(201, $busCreate->getStatusCode(), (string) $busCreate->getBody());
        $busId = (int) $this->decodeJson($busCreate)['bus']['bus_id'];
        $this->createdBusIds[] = $busId;

        $drvRes = $this->request('POST', "/api/v1/transit/buses/{$busId}/drivers", [
            'staff_id' => 6004,
            'license_number' => 'MH03-20160098123',
            'license_document_id' => 42,
        ], $this->bearer($transportToken));
        $this->assertSame(201, $drvRes->getStatusCode());

        $stopRes = $this->request('POST', "/api/v1/transit/buses/{$busId}/stops", [
            'stop_order' => 1,
            'stop_name' => 'West Garden Plaza',
            'lat' => 19.0790,
            'lng' => 72.8720,
            'pickup_time' => '07:50',
        ], $this->bearer($transportToken));
        $this->assertSame(201, $stopRes->getStatusCode());

        // 3. Locate My Child Privacy Invariants (`ADR-P07`):
        // Default `location_tracking == 0` -> locate returns `403 location_tracking_not_opted_in`!
        $defaultLocate = $this->request('GET', '/api/v1/transit/locate/1001', null, $this->bearer($guardianToken));
        $this->assertSame(403, $defaultLocate->getStatusCode());
        $this->assertSame('location_tracking_not_opted_in', $this->decodeJson($defaultLocate)['error']['code']);

        // Vehicle-only GPS: student device pings are unconditionally rejected with `403 forbidden_role`
        $defaultPing = $this->request('POST', '/api/v1/transit/students/1001/ping', [
            'lat' => 19.0825,
            'lng' => 72.8812,
        ], $this->bearer($studentToken));
        $this->assertSame(403, $defaultPing->getStatusCode());
        $this->assertSame('forbidden_role', $this->decodeJson($defaultPing)['error']['code']);

        // Teacher & Student CANNOT self-enable location tracking (`403 forbidden_role`)!
        $this->assertSame(
            403,
            $this->request('PATCH', '/api/v1/transit/students/1001/location-consent', ['opt_in' => true], $this->bearer($teacherToken))->getStatusCode()
        );
        $this->assertSame(
            403,
            $this->request('PATCH', '/api/v1/transit/students/1001/location-consent', ['opt_in' => true], $this->bearer($studentToken))->getStatusCode()
        );

        // Unlinked child (Student 1010 Aarav is NOT linked to Guardian Meera!) -> `403 forbidden_child_link`!
        $unlinkedOptIn = $this->request('PATCH', '/api/v1/transit/students/1010/location-consent', [
            'opt_in' => true,
        ], $this->bearer($guardianToken));
        $this->assertSame(403, $unlinkedOptIn->getStatusCode());
        $this->assertSame('forbidden_child_link', $this->decodeJson($unlinkedOptIn)['error']['code']);

        // Verified linked Guardian Meera opts IN for Student 1001
        $optInRes = $this->request('PATCH', '/api/v1/transit/students/1001/location-consent', [
            'opt_in' => true,
        ], $this->bearer($guardianToken));
        $this->assertSame(200, $optInRes->getStatusCode());
        $this->assertTrue($this->decodeJson($optInRes)['opt_in']);

        // Insert a stale >24h ping row (26 hours old) directly in `location_log` to prove rolling 24h auto-purge!
        $this->pdo->prepare(
            'INSERT INTO location_log (user_id, school_id, target_type, student_id, location_lat, location_lan, route_status, date_created)
             VALUES (101, 1, "student", 1001, 18.999900, 72.800000, "stale_expired", DATE_SUB(NOW(6), INTERVAL 26 HOUR))'
        )->execute();

        // Vehicle-only GPS: student-level pings are disabled even for transport staff (`403 forbidden_role`)
        $freshPing = $this->request('POST', '/api/v1/transit/students/1001/ping', [
            'lat' => 19.082500,
            'lng' => 72.881200,
            'speed_kmh' => 22.0,
            'route_status' => 'approaching_stop',
        ], $this->bearer($transportToken));
        $this->assertSame(403, $freshPing->getStatusCode(), (string) $freshPing->getBody());
        $this->assertSame('forbidden_role', $this->decodeJson($freshPing)['error']['code']);

        // Linked Guardian locates Student 1001 -> `200`, purges >24h pings, returns vehicle-only assigned bus (no student_location)!
        $locateOk = $this->request('GET', '/api/v1/transit/locate/1001', null, $this->bearer($guardianToken));
        $this->assertSame(200, $locateOk->getStatusCode(), (string) $locateOk->getBody());
        $locateJson = $this->decodeJson($locateOk);
        $this->assertTrue($locateJson['opt_in']);
        $this->assertGreaterThanOrEqual(1, $locateJson['purged_expired_pings']);
        $this->assertSame(0, $locateJson['recent_pings_count']);
        $this->assertNull($locateJson['student_location']);
        $this->assertNotNull($locateJson['assigned_bus']);
        $this->assertNotEmpty($locateJson['assigned_bus']['stops']);

        $staleCountStmt = $this->pdo->query(
            'SELECT COUNT(*) FROM location_log WHERE date_created < DATE_SUB(NOW(6), INTERVAL 24 HOUR)'
        );
        $this->assertSame(0, (int) ($staleCountStmt !== false ? $staleCountStmt->fetchColumn() : -1));

        // Other-school user (`teacher.s2`) & regular School 1 teacher (`teacher.kabir`) both get `403`!
        $this->assertSame(403, $this->request('GET', '/api/v1/transit/locate/1001', null, $this->bearer($s2TeacherToken))->getStatusCode());
        $this->assertSame(403, $this->request('GET', '/api/v1/transit/locate/1001', null, $this->bearer($teacherToken))->getStatusCode());

        // Guardian opts OUT -> immediately returns `403 location_tracking_not_opted_in` and wipes student pings!
        $optOutRes = $this->request('PATCH', '/api/v1/transit/students/1001/location-consent', [
            'opt_in' => false,
        ], $this->bearer($guardianToken));
        $this->assertSame(200, $optOutRes->getStatusCode());
        $this->assertFalse($this->decodeJson($optOutRes)['opt_in']);

        $afterOptOut = $this->request('GET', '/api/v1/transit/locate/1001', null, $this->bearer($guardianToken));
        $this->assertSame(403, $afterOptOut->getStatusCode());
        $this->assertSame('location_tracking_not_opted_in', $this->decodeJson($afterOptOut)['error']['code']);
    }

    public function testS46DetailedMedicalEmergenciesMultiTierApprovalsSupportDeskAndDiagnostics(): void
    {
        $guardianToken = $this->login('guardian.meera@aya.example.test')['access_token'];
        $principalToken = $this->login('principal.nair@aya.example.test')['access_token'];
        $hrToken = $this->login('staff.hr@aya.example.test')['access_token'];
        $teacherToken = $this->login('teacher.kabir@aya.example.test')['access_token'];
        $studentToken = $this->login('student.asha@aya.example.test')['access_token'];

        // Detailed Medical Emergency profile upsert by linked Guardian
        $medPatch = $this->request('PATCH', '/api/v1/medical-emergencies/student/1001', [
            'blood_group' => 'O+',
            'allergies' => 'Seasonal pollen (mild)',
            'chronic_conditions' => 'None',
            'medications' => 'Cetirizine PRN',
            'emergency_instructions' => 'Call Mother Meera Patel first; campus nurse observation.',
            'primary_contact_name' => 'Meera Patel',
            'primary_contact_phone' => '+910000000003',
            'action_plan_document_id' => 10,
        ], $this->bearer($guardianToken));
        $this->assertSame(200, $medPatch->getStatusCode(), (string) $medPatch->getBody());
        $medProfile = $this->decodeJson($medPatch)['profile'];
        $this->assertSame('Cetirizine PRN', $medProfile['medications']);
        $this->assertSame(10, $medProfile['action_plan_document_id']);

        // Wave 2: invalid blood group -> 422
        $badBg = $this->request('PATCH', '/api/v1/medical-emergencies/student/1001', [
            'blood_group' => 'INVALID',
        ], $this->bearer($guardianToken));
        $this->assertSame(422, $badBg->getStatusCode());

        // Wave 2: explicit empty string clears allergies while omitted blood_group stays intact
        $clearAllergies = $this->request('PATCH', '/api/v1/medical-emergencies/student/1001', [
            'allergies' => '',
        ], $this->bearer($guardianToken));
        $this->assertSame(200, $clearAllergies->getStatusCode(), (string) $clearAllergies->getBody());
        $clearedProfile = $this->decodeJson($clearAllergies)['profile'];
        $this->assertNull($clearedProfile['allergies']);
        $this->assertSame('O+', $clearedProfile['blood_group']);

        // Wave 2: guardian cannot attach another student's or confidential DMS document -> 403
        $otherDocStmt = $this->pdo->query(
            "SELECT document_id FROM dms_documents
             WHERE school_id = 1 AND is_deleted = 0
               AND visibility_scope IN ('hr_confidential', 'accounts_finance')
             LIMIT 1"
        );
        $restrictedDocId = $otherDocStmt !== false ? $otherDocStmt->fetchColumn() : false;
        if ($restrictedDocId !== false) {
            $forbDoc = $this->request('PATCH', '/api/v1/medical-emergencies/student/1001', [
                'action_plan_document_id' => (int) $restrictedDocId,
            ], $this->bearer($guardianToken));
            $this->assertSame(403, $forbDoc->getStatusCode());
            $this->assertSame('forbidden_document_access', $this->decodeJson($forbDoc)['error']['code']);
        }

        // Multi-Tier Approvals: submit HR & Principal items, verify RBAC & decisions
        $hrReq = $this->request('POST', '/api/v1/approvals', [
            'tier' => 'hr',
            'title' => 'Salary Bank Account Update Verification',
            'description' => 'Updated IFSC code for monthly payroll.',
        ], $this->bearer($teacherToken));
        $this->assertSame(201, $hrReq->getStatusCode());
        $hrItemId = (int) $this->decodeJson($hrReq)['item']['item_id'];
        $this->createdHrReqIds[] = $hrItemId;

        $approvals = $this->request('GET', '/api/v1/approvals?tier=all', null, $this->bearer($principalToken));
        $this->assertSame(200, $approvals->getStatusCode());
        $this->assertGreaterThan(0, $this->decodeJson($approvals)['counts_by_tier']['total_pending']);

        // Teacher cannot decide HR tier (`403 forbidden_role`)
        $this->assertSame(
            403,
            $this->request('POST', "/api/v1/approvals/hr/{$hrItemId}/decide", ['decision' => 'approve'], $this->bearer($teacherToken))->getStatusCode()
        );

        // HR Officer (`staff_type_b`) approves HR tier item
        $hrDecide = $this->request('POST', "/api/v1/approvals/hr/{$hrItemId}/decide", [
            'decision' => 'approve',
            'note' => 'Verified cancelled cheque in DMS.',
        ], $this->bearer($hrToken));
        $this->assertSame(200, $hrDecide->getStatusCode());
        $this->assertSame('approved', $this->decodeJson($hrDecide)['item']['status']);

        // Founder Support Desk ticket wired to `support_founder` thread
        $deskCreate = $this->request('POST', '/api/v1/support-desk', [
            'title' => 'ClientShamik Support: Term 2 Report Card Crest Layout',
            'description' => 'Need crest alignment check on A4 generated report cards.',
            'urgency_level' => 3,
        ], $this->bearer($principalToken));
        $this->assertSame(201, $deskCreate->getStatusCode(), (string) $deskCreate->getBody());
        $ticket = $this->decodeJson($deskCreate)['ticket'];
        $ticketId = (int) $ticket['ticket_id'];
        $this->createdSupportTicketIds[] = $ticketId;
        $this->assertSame('support_founder', $ticket['thread_summary']['context_type']);

        $mainToken = $this->login('founder.main@aya.example.test')['access_token'];
        $deskPatch = $this->request('PATCH', "/api/v1/support-desk/{$ticketId}", [
            'status' => 'resolved',
            'reply_message' => 'Crest alignment verified on `%PDF-1.4` generator!',
        ], $this->bearer($mainToken));
        $this->assertSame(200, $deskPatch->getStatusCode());
        $this->assertSame('resolved', $this->decodeJson($deskPatch)['ticket']['status']);

        // API Diagnostics Dashboard (`main_admin` only)
        $this->assertSame(403, $this->request('GET', '/api/v1/diagnostics', null, $this->bearer($studentToken))->getStatusCode());
        $this->assertSame(403, $this->request('GET', '/api/v1/diagnostics', null, $this->bearer($principalToken))->getStatusCode());
        $mainAdminToken = $this->login('founder.main@aya.example.test')['access_token'];
        $diagRes = $this->request('GET', '/api/v1/diagnostics', null, $this->bearer($mainAdminToken));
        $this->assertSame(200, $diagRes->getStatusCode(), (string) $diagRes->getBody());
        $diag = $this->decodeJson($diagRes);
        $this->assertSame('ok', $diag['status']);
        $this->assertTrue($diag['db']['connected']);
        $this->assertGreaterThanOrEqual(330, $diag['db']['table_count']);
        $this->assertContains('007_aya_stage4_messaging_social_microsites_maps', $diag['schema_migrations']);
    }

    private function loginAdminSchool1(): string
    {
        $token = $this->login('admin.dev@aya.example.test')['access_token'];
        $res = $this->request('POST', '/api/v1/context/switch', [
            'school_id' => 1,
            'role' => 'school_admin',
        ], $this->bearer($token));
        $this->assertSame(200, $res->getStatusCode());
        return $token;
    }

    /**
     * @return array<string, string>
     */
    private function bearer(string $token): array
    {
        return ['Authorization' => 'Bearer ' . $token];
    }

    /**
     * @return array<string, mixed>
     */
    private function login(string $identifier, string $password = 'AyaDemo!2026'): array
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
}
