<?php

declare(strict_types=1);

namespace Aya\Tests;

use Aya\AppBootstrap;
use Aya\Config\AppConfig;
use Aya\Service\LearningService;
use dbconnect;
use PDO;
use PHPUnit\Framework\TestCase;
use Psr\Http\Message\ResponseInterface;
use Slim\App;
use Slim\Psr7\Factory\ServerRequestFactory;
use Slim\Psr7\Factory\StreamFactory;

require_once dirname(__DIR__) . '/app/api/dbconnect.php';

final class WaveBParityTest extends TestCase
{
    private App $app;
    private PDO $pdo;

    protected function setUp(): void
    {
        parent::setUp();
        dbconnect::reset();

        $config = new AppConfig(
            env: 'test',
            debug: false,
            authSecret: 'aya-test-secret-key-at-least-32-bytes-long',
            sessionTtlSeconds: 3600,
            allowedOrigins: ['https://app.aya.shamik.app', 'http://localhost:5173']
        );

        $this->pdo = (new dbconnect())->pdoConnect();
        $this->app = AppBootstrap::create($config, $this->pdo);
    }

    public function testPublicGuestSchoolsAndAggregateResults(): void
    {
        $schools = $this->request('GET', '/api/v1/guest-schools');
        $this->assertSame(200, $schools->getStatusCode());
        $schoolsJson = $this->decodeJson($schools);
        $this->assertNotEmpty($schoolsJson['guest_schools']);
        $this->assertSame('Aya Demo Academy', $schoolsJson['guest_schools'][0]['title']);

        $results = $this->request('GET', '/api/v1/guest-schools/1/results');
        $this->assertSame(200, $results->getStatusCode());
        $resJson = $this->decodeJson($results);
        $this->assertSame(1, $resJson['guest_school']['guest_school_id']);
        $this->assertNotEmpty($resJson['results']);
        $this->assertSame(85, $resJson['results'][0]['overall_percentage_average']);

        $missing = $this->request('GET', '/api/v1/guest-schools/99999/results');
        $this->assertSame(404, $missing->getStatusCode());
        $this->assertSame('not_found', $this->decodeJson($missing)['error']['code']);
    }

    public function testDashboardOpsStructureAndEmployeeAttendance(): void
    {
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $guardianToken = $this->login('guardian.meera@aya.example.test', 'AyaDemo!2026')['access_token'];
        $adminToken = $this->loginAdminSchool1();
        $s2Token = $this->login('teacher.s2@aya.example.test', 'AyaDemo!2026')['access_token'];

        $dash = $this->request('GET', '/api/v1/dashboard', null, ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(200, $dash->getStatusCode());
        $dashJson = $this->decodeJson($dash);
        $this->assertSame(1, $dashJson['school_id']);
        $this->assertArrayHasKey('students_total', $dashJson['kpis']);
        $this->assertGreaterThan(0, (int) $dashJson['kpis']['timetable_periods_today']);

        // Verify unmaterialized day fallback uses non-break timetable_template periods instead of dropping to 0
        $todayDate = (string) $dashJson['date'];
        $savedDateStmt = $this->pdo->prepare('SELECT timetable_id, timetable_date FROM timetable WHERE school_id = 1 AND timetable_date = :d');
        $savedDateStmt->execute([':d' => $todayDate]);
        $savedRows = $savedDateStmt->fetchAll(PDO::FETCH_ASSOC);
        try {
            if ($savedRows !== []) {
                $this->pdo->prepare('UPDATE timetable SET timetable_date = "2020-01-01" WHERE school_id = 1 AND timetable_date = :d')
                    ->execute([':d' => $todayDate]);
            }
            $fallbackDash = $this->decodeJson(
                $this->request('GET', '/api/v1/dashboard', null, ['Authorization' => 'Bearer ' . $teacherToken])
            );
            $this->assertGreaterThan(0, (int) $fallbackDash['kpis']['timetable_periods_today']);
        } finally {
            foreach ($savedRows as $sr) {
                $this->pdo->prepare('UPDATE timetable SET timetable_date = :d WHERE timetable_id = :id')
                    ->execute([':d' => $sr['timetable_date'], ':id' => (int) $sr['timetable_id']]);
            }
        }

        $gDash = $this->request('GET', '/api/v1/dashboard', null, ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(200, $gDash->getStatusCode());
        $this->assertSame(1001, $this->decodeJson($gDash)['active_student_id']);

        $defaulters = $this->request('GET', '/api/v1/attendance/defaulters', null, ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(200, $defaulters->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($defaulters)['defaulters']);

        $empList = $this->request('GET', '/api/v1/attendance/employees', null, ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(200, $empList->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($empList)['employees']);

        // Teacher cannot write employee attendance; school_admin can idempotently
        $tEmpWrite = $this->request('POST', '/api/v1/attendance/employees', [
            'date' => '2026-12-20',
            'present' => 2,
            'absent' => 0,
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(403, $tEmpWrite->getStatusCode());
        $this->assertSame('forbidden_role', $this->decodeJson($tEmpWrite)['error']['code']);

        $this->pdo->prepare('DELETE FROM employee_attendance_daily WHERE school_id = 1 AND attendance_date = :d')->execute([':d' => '2026-12-20']);
        $aEmpWrite1 = $this->request('POST', '/api/v1/attendance/employees', [
            'date' => '2026-12-20',
            'present' => 2,
            'absent' => 0,
            'title' => 'Dec 20 Staff Roll',
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(201, $aEmpWrite1->getStatusCode());

        $aEmpWrite2 = $this->request('POST', '/api/v1/attendance/employees', [
            'date' => '2026-12-20',
            'present' => 1,
            'absent' => 1,
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(200, $aEmpWrite2->getStatusCode());
        $this->assertSame(1, $this->decodeJson($aEmpWrite2)['record']['absent']);

        $empCountStmt = $this->pdo->prepare(
            'SELECT COUNT(*) FROM employee_attendance_daily WHERE school_id = 1 AND attendance_date = :d AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $empCountStmt->execute([':d' => '2026-12-20']);
        $this->assertSame(1, (int) $empCountStmt->fetchColumn());
        $this->pdo->prepare('DELETE FROM employee_attendance_daily WHERE school_id = 1 AND attendance_date = :d')->execute([':d' => '2026-12-20']);

        $structure = $this->request('GET', '/api/v1/schools/1/structure', null, ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(200, $structure->getStatusCode());
        $structJson = $this->decodeJson($structure);
        $this->assertNotEmpty($structJson['classes']);
        $this->assertNotEmpty($structJson['classrooms']);

        $users = $this->request('GET', '/api/v1/schools/1/users', null, ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(200, $users->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($users)['users']);

        // Cross-tenant isolation
        $s2Struct = $this->request('GET', '/api/v1/schools/1/structure', null, ['Authorization' => 'Bearer ' . $s2Token]);
        $this->assertSame(403, $s2Struct->getStatusCode());
        $this->assertSame('forbidden_school_access', $this->decodeJson($s2Struct)['error']['code']);
    }

    public function testFeesCashflowSalariesAndExams(): void
    {
        $adminToken = $this->loginAdminSchool1();
        $guardianToken = $this->login('guardian.meera@aya.example.test', 'AyaDemo!2026')['access_token'];
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $s2Token = $this->login('teacher.s2@aya.example.test', 'AyaDemo!2026')['access_token'];

        $fees = $this->request('GET', '/api/v1/fees', null, ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(200, $fees->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($fees)['fees']);

        $studentFees = $this->request('GET', '/api/v1/fees/students', null, ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(200, $studentFees->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($studentFees)['fee_students']);

        // Guardian cannot collect fees or view school cashflow
        $gCollect = $this->request('POST', '/api/v1/fees/collect', [
            'fee_student_id' => 2,
            'collected_method' => 'upi',
            'amount_paid' => 6000,
        ], ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(403, $gCollect->getStatusCode());

        $gCash = $this->request('GET', '/api/v1/finances/cashflow', null, ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(403, $gCash->getStatusCode());

        // Admin collects fee_student_id = 2 and verifies cashflow entry created
        $collect = $this->request('POST', '/api/v1/fees/collect', [
            'fee_student_id' => 2,
            'collected_method' => 'upi',
            'amount_paid' => 6000,
            'details' => 'PHPUnit Receipt #2',
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(200, $collect->getStatusCode());
        $this->assertTrue($this->decodeJson($collect)['fee_student']['is_paid']);

        $cashflow = $this->request('GET', '/api/v1/finances/cashflow', null, ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(200, $cashflow->getStatusCode());
        $cfJson = $this->decodeJson($cashflow);
        $this->assertGreaterThanOrEqual(12000.0, $cfJson['summary']['total_income']);

        // Restore fee_student_id = 2 back to unpaid for test cleanliness
        $this->pdo->prepare('DELETE FROM cash_flow_fees WHERE fee_student_id = 2')->execute();
        $this->pdo->prepare('DELETE FROM cash_flow WHERE school_id = 1 AND title LIKE "%Rohan Patel%"')->execute();
        $this->pdo->prepare('UPDATE fee_students SET is_paid = 0, amount_paid = 0.00, collected_method = NULL, collected_method_details = NULL, date_paid = NULL WHERE fee_student_id = 2')->execute();

        $salaries = $this->request('GET', '/api/v1/salaries', null, ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(200, $salaries->getStatusCode());
        $this->assertCount(1, $this->decodeJson($salaries)['salaries']);

        $exams = $this->request('GET', '/api/v1/exams', null, ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(200, $exams->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($exams)['exams']);

        $examRes = $this->request('GET', '/api/v1/exams/1/results', null, ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(200, $examRes->getStatusCode());
        $this->assertCount(1, $this->decodeJson($examRes)['results']);
        $this->assertSame(1001, $this->decodeJson($examRes)['results'][0]['student_id']);

        $s2ExamRes = $this->request('GET', '/api/v1/exams/1/results', null, ['Authorization' => 'Bearer ' . $s2Token]);
        $this->assertSame(403, $s2ExamRes->getStatusCode());
        $this->assertSame('forbidden_school_access', $this->decodeJson($s2ExamRes)['error']['code']);

        $goals = $this->request('GET', '/api/v1/exam-coach/goals', null, ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(200, $goals->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($goals)['goals']);

        $saveGoal = $this->request('POST', '/api/v1/exam-coach/goals', [
            'subject_id' => 1,
            'target' => 97,
            'date_goal' => '2027-03-01',
        ], ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(201, $saveGoal->getStatusCode());
        $this->assertSame(97, $this->decodeJson($saveGoal)['goal']['target']);
    }

    public function testFeedbackGuardianOverrideTruthTableAndDoubts(): void
    {
        $this->assertSame(1, LearningService::evaluateVoteCharacOutcome('ca'));
        $this->assertSame(0, LearningService::evaluateVoteCharacOutcome('cb'));
        $this->assertSame(1, LearningService::evaluateVoteCharacOutcome('bc'));
        $this->assertSame(0, LearningService::evaluateVoteCharacOutcome('ba'));

        // Reset feedback 1 state cleanly before test
        $this->pdo->prepare('DELETE FROM feedback_polls WHERE feedback_id = 1')->execute();
        $this->pdo->prepare('UPDATE feedback_student_list SET vote_charac = "aa" WHERE feedback_id = 1')->execute();
        $this->pdo->prepare('UPDATE feedback_results SET valid_yes = 0, valid_no = 0, total_votes = 0, total_yes = 0, total_no = 0 WHERE feedback_id = 1')->execute();

        $studentToken = $this->login('student.asha@aya.example.test', 'AyaDemo!2026')['access_token'];
        $guardianToken = $this->login('guardian.meera@aya.example.test', 'AyaDemo!2026')['access_token'];
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $s2Token = $this->login('teacher.s2@aya.example.test', 'AyaDemo!2026')['access_token'];

        // 1. Student votes YES -> 'ca' -> effective_outcome = 'yes', valid_yes = 1
        $sVote = $this->request('POST', '/api/v1/feedback', [
            'feedback_id' => 1,
            'understood' => true,
        ], ['Authorization' => 'Bearer ' . $studentToken]);
        $this->assertSame(201, $sVote->getStatusCode(), (string) $sVote->getBody());
        $sJson = $this->decodeJson($sVote);
        $this->assertSame('ca', $sJson['vote_charac']);
        $this->assertSame('yes', $sJson['effective_outcome']);
        $this->assertSame(1, $sJson['results']['valid_yes']);
        $this->assertSame(0, $sJson['results']['valid_no']);

        // 2. Duplicate vote by same student is rejected (422)
        $sDup = $this->request('POST', '/api/v1/feedback', [
            'feedback_id' => 1,
            'understood' => false,
        ], ['Authorization' => 'Bearer ' . $studentToken]);
        $this->assertSame(422, $sDup->getStatusCode());

        // 3. Guardian votes NO -> 'cb' -> overrides student's YES -> effective_outcome = 'no', valid_yes = 0, valid_no = 1
        $gVote = $this->request('POST', '/api/v1/feedback', [
            'feedback_id' => 1,
            'understood' => false,
            'student_id' => 1001,
        ], ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(201, $gVote->getStatusCode(), (string) $gVote->getBody());
        $gJson = $this->decodeJson($gVote);
        $this->assertSame('cb', $gJson['vote_charac']);
        $this->assertSame('no', $gJson['effective_outcome']);
        $this->assertSame(0, $gJson['results']['valid_yes']);
        $this->assertSame(1, $gJson['results']['valid_no']);

        // 4. Teacher cannot vote in feedback polls
        $tVote = $this->request('POST', '/api/v1/feedback', [
            'feedback_id' => 1,
            'understood' => true,
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(403, $tVote->getStatusCode());

        // 5. Doubts list, create thread, and teacher reply
        $doubts = $this->request('GET', '/api/v1/feedback/1/doubts', null, ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(200, $doubts->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($doubts)['doubts']);

        $newDoubt = $this->request('POST', '/api/v1/feedback/1/doubts', [
            'title' => 'Decimal conversion question',
            'description' => 'How to convert 3/8 to decimal?',
            'message' => 'Can we divide 3 by 8 step-by-step?',
        ], ['Authorization' => 'Bearer ' . $studentToken]);
        $this->assertSame(201, $newDoubt->getStatusCode());
        $chatId = (int) $this->decodeJson($newDoubt)['doubt']['feedback_doubt_chat_id'];

        $reply = $this->request('POST', '/api/v1/feedback/1/doubts', [
            'feedback_doubt_chat_id' => $chatId,
            'message' => 'Yes: 3 / 8 = 0.375 by long division.',
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(201, $reply->getStatusCode());
        $this->assertCount(2, $this->decodeJson($reply)['doubt']['messages']);

        // Cross-tenant feedback denial
        $s2Doubts = $this->request('GET', '/api/v1/feedback/1/doubts', null, ['Authorization' => 'Bearer ' . $s2Token]);
        $this->assertSame(403, $s2Doubts->getStatusCode());

        // Clean up test doubt & reset feedback 1
        $this->pdo->prepare('DELETE fcm FROM feedback_chat_messages fcm INNER JOIN feedback_chat_users fcu ON fcu.feedback_chat_user_id = fcm.feedback_chat_user_id WHERE fcu.feedback_doubt_chat_id = :cid')->execute([':cid' => $chatId]);
        $this->pdo->prepare('UPDATE feedback_doubt_chat SET created_by_feedback_chat_user_id = NULL WHERE feedback_doubt_chat_id = :cid')->execute([':cid' => $chatId]);
        $this->pdo->prepare('DELETE FROM feedback_chat_users WHERE feedback_doubt_chat_id = :cid')->execute([':cid' => $chatId]);
        $this->pdo->prepare('DELETE FROM feedback_doubt_chat WHERE feedback_doubt_chat_id = :cid')->execute([':cid' => $chatId]);
        $this->pdo->prepare('DELETE FROM feedback_polls WHERE feedback_id = 1')->execute();
        $this->pdo->prepare('UPDATE feedback_student_list SET vote_charac = "aa" WHERE feedback_id = 1')->execute();
        $this->pdo->prepare('UPDATE feedback_results SET valid_yes = 0, valid_no = 0, total_votes = 0, total_yes = 0, total_no = 0 WHERE feedback_id = 1')->execute();
    }

    public function testLearningAndCampusOpsAndSettings(): void
    {
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $studentToken = $this->login('student.asha@aya.example.test', 'AyaDemo!2026')['access_token'];
        $guardianToken = $this->login('guardian.meera@aya.example.test', 'AyaDemo!2026')['access_token'];
        $principalToken = $this->login('principal.nair@aya.example.test', 'AyaDemo!2026')['access_token'];
        $s2Token = $this->login('teacher.s2@aya.example.test', 'AyaDemo!2026')['access_token'];

        // Assignments create + submit
        $newAssign = $this->request('POST', '/api/v1/assignments', [
            'school_div_id' => 1,
            'subject_id' => 1,
            'title' => 'Decimal Drills',
            'description' => 'Complete worksheet B.',
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(201, $newAssign->getStatusCode());
        $assignId = (int) $this->decodeJson($newAssign)['assignment']['assignment_id'];

        $submit = $this->request('POST', "/api/v1/assignments/{$assignId}/submit", [
            'submission_link' => 'https://aya.example.test/submissions/asha-decimals.pdf',
        ], ['Authorization' => 'Bearer ' . $studentToken]);
        $this->assertSame(201, $submit->getStatusCode());
        $this->assertTrue($this->decodeJson($submit)['submission']['completed']);

        // Sessions, Library, Quizzes, Conversations, Flashcards, Lesson Plans, Achievements
        $sesCreate = $this->request('POST', '/api/v1/sessions', [
            'school_div_id' => 1,
            'subject_id' => 1,
            'chapter_id' => 1,
            'title' => 'Comparing Decimals',
            'description' => 'Place value alignment practice.',
            'session_date' => '2026-12-20',
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(201, $sesCreate->getStatusCode());
        $createdSesId = (int) $this->decodeJson($sesCreate)['session']['session_id'];

        // Session chapter_id validation regressions: malformed, non-existent, cross-school, wrong-subject
        $sesBadChap = $this->request('POST', '/api/v1/sessions', [
            'school_div_id' => 1,
            'subject_id' => 1,
            'chapter_id' => 'invalid',
            'title' => 'Bad Chapter Type',
            'session_date' => '2026-12-20',
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(422, $sesBadChap->getStatusCode());

        $sesMissingChap = $this->request('POST', '/api/v1/sessions', [
            'school_div_id' => 1,
            'subject_id' => 1,
            'chapter_id' => 99999,
            'title' => 'Missing Chapter',
            'session_date' => '2026-12-20',
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(404, $sesMissingChap->getStatusCode());
        $this->assertSame('not_found', $this->decodeJson($sesMissingChap)['error']['code']);

        $sesCrossSchoolChap = $this->request('POST', '/api/v1/sessions', [
            'school_div_id' => 1,
            'subject_id' => 2,
            'chapter_id' => 2,
            'title' => 'Cross-School Chapter',
            'session_date' => '2026-12-20',
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(403, $sesCrossSchoolChap->getStatusCode());
        $this->assertSame('forbidden_school_access', $this->decodeJson($sesCrossSchoolChap)['error']['code']);

        $this->pdo->prepare(
            'INSERT INTO chapters (chapter_title, chapter_description, subject_id, chapter_position, is_deleted, quiz_difficulty_gradient, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, date_created, date_modified)
             VALUES ("Temp Subject 2 Chapter", "Wrong subject regression", 2, 1, 0, 925, 104, 3001, "teacher", NOW(6), NOW(6))'
        )->execute();
        $wrongSubjChapId = (int) $this->pdo->lastInsertId();
        try {
            $sesWrongSubjChap = $this->request('POST', '/api/v1/sessions', [
                'school_div_id' => 1,
                'subject_id' => 1,
                'chapter_id' => $wrongSubjChapId,
                'title' => 'Wrong Subject Chapter',
                'session_date' => '2026-12-20',
            ], ['Authorization' => 'Bearer ' . $teacherToken]);
            $this->assertSame(422, $sesWrongSubjChap->getStatusCode());
            $this->assertSame('validation_error', $this->decodeJson($sesWrongSubjChap)['error']['code']);
        } finally {
            $this->pdo->prepare('DELETE FROM chapters WHERE chapter_id = :id')->execute([':id' => $wrongSubjChapId]);
        }

        $lib = $this->request('GET', '/api/v1/library', null, ['Authorization' => 'Bearer ' . $studentToken]);
        $this->assertSame(200, $lib->getStatusCode());
        $this->assertGreaterThanOrEqual(4, count($this->decodeJson($lib)['items']));

        $quizzes = $this->request('GET', '/api/v1/quizzes', null, ['Authorization' => 'Bearer ' . $studentToken]);
        $this->assertSame(200, $quizzes->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($quizzes)['questions']);

        $attempt = $this->request('POST', '/api/v1/quizzes/1/attempt', [
            'selected_option' => 'a',
        ], ['Authorization' => 'Bearer ' . $studentToken]);
        $this->assertSame(200, $attempt->getStatusCode());
        $this->assertTrue($this->decodeJson($attempt)['is_correct']);

        $conv = $this->request('POST', '/api/v1/conversations', [
            'title' => 'Geometry Terms Round',
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(201, $conv->getStatusCode());
        $convGameId = (int) $this->decodeJson($conv)['game']['conversation_game_id'];

        $this->assertSame(200, $this->request('GET', '/api/v1/review/flashcards', null, ['Authorization' => 'Bearer ' . $studentToken])->getStatusCode());
        $this->assertSame(200, $this->request('GET', '/api/v1/lesson-plans', null, ['Authorization' => 'Bearer ' . $teacherToken])->getStatusCode());
        $this->assertSame(200, $this->request('GET', '/api/v1/achievements', null, ['Authorization' => 'Bearer ' . $studentToken])->getStatusCode());

        // Campus ops: holidays, requests + decide, leaves, enquiries, medical, support
        $hol = $this->request('POST', '/api/v1/holidays', [
            'title' => 'Science Day',
            'description' => 'Annual science showcase',
            'from_date' => '2027-02-28',
            'to_date' => '2027-02-28',
            'holiday_type' => 'school',
        ], ['Authorization' => 'Bearer ' . $principalToken]);
        $this->assertSame(201, $hol->getStatusCode());
        $holId = (int) $this->decodeJson($hol)['holiday']['holiday_id'];

        $reqCreate = $this->request('POST', '/api/v1/requests', [
            'title' => 'Extra Math Markers',
            'description' => 'Need 2 packs of whiteboard markers for Room 101.',
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(201, $reqCreate->getStatusCode());
        $reqId = (int) $this->decodeJson($reqCreate)['request']['request_principal_id'];

        // Teacher cannot decide principal requests; principal can
        $tDecide = $this->request('POST', "/api/v1/requests/{$reqId}/decide", [
            'approved' => true,
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(403, $tDecide->getStatusCode());

        $pDecide = $this->request('POST', "/api/v1/requests/{$reqId}/decide", [
            'approved' => true,
            'reply_title' => 'Approved for pickup',
            'reply_description' => 'Collect from supply office.',
        ], ['Authorization' => 'Bearer ' . $principalToken]);
        $this->assertSame(200, $pDecide->getStatusCode());
        $this->assertSame('approved', $this->decodeJson($pDecide)['request']['status']);

        $leaveCreate = $this->request('POST', '/api/v1/leaves', [
            'title' => 'Dental Checkup',
            'description' => 'Morning appointment.',
            'start_date' => '2027-01-12',
            'end_date' => '2027-01-12',
        ], ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(201, $leaveCreate->getStatusCode());
        $leaveId = (int) $this->decodeJson($leaveCreate)['leave']['leave_id'];

        $enqCreate = $this->request('POST', '/api/v1/enquiries', [
            'title' => 'Library Card Renewal',
            'description' => 'How do students renew library cards for Term 2?',
        ], ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(201, $enqCreate->getStatusCode());
        $enqId = (int) $this->decodeJson($enqCreate)['enquiry']['enquiry_id'];

        $med = $this->request('GET', '/api/v1/medical-emergencies', null, ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(200, $med->getStatusCode());
        $this->assertCount(1, $this->decodeJson($med)['student_records']);

        $medDenied = $this->request('GET', '/api/v1/medical-emergencies?student_id=99999', null, ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(403, $medDenied->getStatusCode());

        $ticketCreate = $this->request('POST', '/api/v1/support-tickets', [
            'title' => 'Sync Check',
            'description' => 'Confirming DMS backup schedule.',
            'urgency_level' => 2,
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(201, $ticketCreate->getStatusCode());
        $ticketId = (int) $this->decodeJson($ticketCreate)['ticket']['ticket_id'];

        // Settings & Subscription
        $settings = $this->request('GET', '/api/v1/settings', null, ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(200, $settings->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($settings)['settings']);

        $patchSetting = $this->request('PATCH', '/api/v1/settings', [
            'setting_id' => 1,
            'is_on' => false,
        ], ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(200, $patchSetting->getStatusCode());
        $this->assertFalse($this->decodeJson($patchSetting)['settings'][0]['is_on']);
        $this->request('PATCH', '/api/v1/settings', ['setting_id' => 1, 'is_on' => true], ['Authorization' => 'Bearer ' . $guardianToken]);

        $subDenied = $this->request('GET', '/api/v1/subscription', null, ['Authorization' => 'Bearer ' . $studentToken]);
        $this->assertSame(403, $subDenied->getStatusCode());

        $subOk = $this->request('GET', '/api/v1/subscription', null, ['Authorization' => 'Bearer ' . $principalToken]);
        $this->assertSame(200, $subOk->getStatusCode());
        $this->assertSame('Aya Campus Standard', $this->decodeJson($subOk)['subscription']['plan_title']);

        // Cross-tenant isolation: School 2 teacher denied School 1 request decision
        $s2Decide = $this->request('POST', "/api/v1/requests/{$reqId}/decide", [
            'approved' => false,
        ], ['Authorization' => 'Bearer ' . $s2Token]);
        $this->assertSame(403, $s2Decide->getStatusCode());

        // Cleanup created test rows
        $this->pdo->prepare('DELETE FROM assignment_results WHERE assignment_id = :id')->execute([':id' => $assignId]);
        $this->pdo->prepare('DELETE FROM assignments WHERE assignment_id = :id')->execute([':id' => $assignId]);
        $this->pdo->prepare('DELETE FROM session WHERE session_id = :id')->execute([':id' => $createdSesId]);
        $this->pdo->prepare('DELETE FROM conversation_players WHERE conversation_game_id = :id')->execute([':id' => $convGameId]);
        $this->pdo->prepare('DELETE FROM conversation_games WHERE conversation_game_id = :id')->execute([':id' => $convGameId]);
        $this->pdo->prepare('DELETE FROM holiday_school WHERE holiday_id = :id')->execute([':id' => $holId]);
        $this->pdo->prepare('DELETE FROM holidays WHERE holiday_id = :id')->execute([':id' => $holId]);
        $this->pdo->prepare('DELETE FROM request_principal WHERE request_principal_id = :id')->execute([':id' => $reqId]);
        $this->pdo->prepare('DELETE FROM request_class_teacher WHERE request_class_teacher_id = :id')->execute([':id' => $leaveId]);
        $this->pdo->prepare('DELETE FROM enquiry_chat_messages WHERE enquiry_id = :id')->execute([':id' => $enqId]);
        $this->pdo->prepare('DELETE FROM enquiries_prime_users WHERE enquiry_id = :id')->execute([':id' => $enqId]);
        $this->pdo->prepare('UPDATE enquiries SET created_by_enquiry_user_id = NULL WHERE enquiry_id = :id')->execute([':id' => $enqId]);
        $this->pdo->prepare('DELETE FROM enquiry_users WHERE enquiry_id = :id')->execute([':id' => $enqId]);
        $this->pdo->prepare('DELETE FROM enquiries WHERE enquiry_id = :id')->execute([':id' => $enqId]);
        $this->pdo->prepare('DELETE FROM client_support_messages WHERE client_support_id = :id')->execute([':id' => $ticketId]);
        $this->pdo->prepare('DELETE FROM client_support_prime_users WHERE client_support_id = :id')->execute([':id' => $ticketId]);
        $this->pdo->prepare('UPDATE client_support SET created_by_client_support_user_id = NULL WHERE client_support_id = :id')->execute([':id' => $ticketId]);
        $this->pdo->prepare('DELETE FROM client_support_users WHERE client_support_id = :id')->execute([':id' => $ticketId]);
        $this->pdo->prepare('DELETE FROM client_support WHERE client_support_id = :id')->execute([':id' => $ticketId]);
    }

    private function loginAdminSchool1(): string
    {
        $token = $this->login('admin.dev@aya.example.test', 'AyaDemo!2026')['access_token'];
        $res = $this->request('POST', '/api/v1/context/switch', [
            'school_id' => 1,
            'role' => 'school_admin',
        ], ['Authorization' => 'Bearer ' . $token]);
        $this->assertSame(200, $res->getStatusCode(), (string) $res->getBody());
        return $token;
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
}
