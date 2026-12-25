<?php

declare(strict_types=1);

namespace Aya\Tests;

use Aya\AppBootstrap;
use Aya\Config\AppConfig;
use dbconnect;
use DateTimeImmutable;
use DateTimeZone;
use PDO;
use PHPUnit\Framework\TestCase;
use Psr\Http\Message\ResponseInterface;
use Slim\App;
use Slim\Psr7\Factory\ServerRequestFactory;
use Slim\Psr7\Factory\StreamFactory;

require_once dirname(__DIR__) . '/app/api/dbconnect.php';

final class CoreSliceAppTest extends TestCase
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

    public function testHealthAndRequestScopedDbPooling(): void
    {
        $dbA = new dbconnect();
        $dbB = new dbconnect();
        $this->assertSame($dbA->pdoConnect(), $dbB->pdoConnect());
        $this->assertSame($dbA->connect(), $dbB->connect());

        $res = $this->request('GET', '/api/v1/health');
        $this->assertSame(200, $res->getStatusCode());
        $body = $this->decodeJson($res);
        $this->assertSame('ok', $body['status']);
        $this->assertSame('aya-php', $body['service']);
        $this->assertSame('ok', $body['db']);
    }

    public function testHealthFailsClosedWhenDbEnvMissing(): void
    {
        $prevHost = getenv('AYA_DB_HOST');
        $prevEnvHost = $_ENV['AYA_DB_HOST'] ?? null;
        putenv('AYA_DB_HOST=');
        unset($_ENV['AYA_DB_HOST'], $_SERVER['AYA_DB_HOST']);
        dbconnect::reset();

        try {
            $config = new AppConfig(
                env: 'production',
                debug: false,
                authSecret: 'aya-test-secret-key-at-least-32-bytes-long',
                sessionTtlSeconds: 3600,
                allowedOrigins: ['https://app.aya.shamik.app']
            );
            $app = AppBootstrap::create($config);
            $res = $app->handle((new ServerRequestFactory())->createServerRequest('GET', '/api/v1/health'));
            $this->assertSame(503, $res->getStatusCode());
            $raw = (string) $res->getBody();
            $this->assertStringNotContainsString('aya_dev_password', $raw);
            $this->assertStringNotContainsString('mysql:dbname', $raw);
            $json = json_decode($raw, true, 512, JSON_THROW_ON_ERROR);
            $this->assertSame('db_unavailable', $json['error']['code']);
        } finally {
            if (is_string($prevHost) && $prevHost !== '') {
                putenv('AYA_DB_HOST=' . $prevHost);
            }
            if ($prevEnvHost !== null) {
                $_ENV['AYA_DB_HOST'] = $prevEnvHost;
            }
            dbconnect::reset();
        }
    }

    public function testCorsPreflightAndOriginEnforcement(): void
    {
        $allowed = $this->request('OPTIONS', '/api/v1/health', null, [
            'Origin' => 'https://app.aya.shamik.app',
        ]);
        $this->assertSame(204, $allowed->getStatusCode());
        $this->assertSame('https://app.aya.shamik.app', $allowed->getHeaderLine('Access-Control-Allow-Origin'));
        $this->assertSame('Origin', $allowed->getHeaderLine('Vary'));

        $denied = $this->request('OPTIONS', '/api/v1/health', null, [
            'Origin' => 'https://evil.example',
        ]);
        $this->assertSame(204, $denied->getStatusCode());
        $this->assertSame('', $denied->getHeaderLine('Access-Control-Allow-Origin'));
        $this->assertSame('Origin', $denied->getHeaderLine('Vary'));
    }

    public function testRetiredAndUnmigratedRoutesAreDenyByDefault404(): void
    {
        $paths = [
            ['GET', '/hello/world'],
            ['POST', '/api/registration/generateTestApiToken'],
            ['POST', '/api/registration/verifyTestApiToken'],
            ['POST', '/api/fileUpload'],
            ['GET', '/api/tasks/1minTask'],
            ['POST', '/api/updateToken'],
            ['POST', '/api/gif/listOfGifs'],
            ['POST', '/api/attendance/listOfDailyAttendance'],
        ];

        foreach ($paths as [$method, $path]) {
            $res = $this->request($method, $path);
            $this->assertSame(404, $res->getStatusCode(), "Expected 404 for {$method} {$path}");
            $json = $this->decodeJson($res);
            $this->assertSame('not_found', $json['error']['code']);
        }
    }

    public function testLoginFailuresLogoutAndExpiredSessions(): void
    {
        $bad = $this->request('POST', '/api/v1/auth/login', [
            'identifier' => 'teacher.kabir@aya.example.test',
            'password' => 'WrongPassword!',
        ]);
        $this->assertSame(401, $bad->getStatusCode());
        $this->assertSame('invalid_credentials', $this->decodeJson($bad)['error']['code']);

        $jsonArrayBody = $this->app->handle(
            (new ServerRequestFactory())
                ->createServerRequest('POST', '/api/v1/auth/login')
                ->withHeader('Content-Type', 'application/json')
                ->withBody((new StreamFactory())->createStream('[]'))
        );
        $this->assertSame(400, $jsonArrayBody->getStatusCode());
        $this->assertSame('bad_request', $this->decodeJson($jsonArrayBody)['error']['code']);

        $login = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026');
        $token = $login['access_token'];

        $me = $this->request('GET', '/api/v1/auth/me', null, ['Authorization' => 'Bearer ' . $token]);
        $this->assertSame(200, $me->getStatusCode());
        $meJson = $this->decodeJson($me);
        $this->assertSame(1, $meJson['active_context']['school_id']);
        $this->assertSame('teacher', $meJson['active_context']['role']);

        $logout = $this->request('POST', '/api/v1/auth/logout', [], ['Authorization' => 'Bearer ' . $token]);
        $this->assertSame(200, $logout->getStatusCode());
        $this->assertTrue($this->decodeJson($logout)['logged_out']);

        $afterLogout = $this->request('GET', '/api/v1/auth/me', null, ['Authorization' => 'Bearer ' . $token]);
        $this->assertSame(401, $afterLogout->getStatusCode());
        $this->assertSame('session_revoked', $this->decodeJson($afterLogout)['error']['code']);

        // Force an expired session in DB and confirm 401 session_expired
        $login2 = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026');
        $token2 = $login2['access_token'];
        $upd = $this->pdo->prepare('UPDATE aya_sessions SET expires_at = DATE_SUB(NOW(6), INTERVAL 1 HOUR) WHERE token_hash = :h');
        $upd->execute([':h' => hash('sha256', $token2)]);

        $expired = $this->request('GET', '/api/v1/auth/me', null, ['Authorization' => 'Bearer ' . $token2]);
        $this->assertSame(401, $expired->getStatusCode());
        $this->assertSame('session_expired', $this->decodeJson($expired)['error']['code']);
    }

    public function testAttendanceIdempotentUpsertGuardianSwitchingAndCrossTenantIsolation(): void
    {
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $guardianToken = $this->login('guardian.meera@aya.example.test', 'AyaDemo!2026')['access_token'];
        $s2Token = $this->login('teacher.s2@aya.example.test', 'AyaDemo!2026')['access_token'];

        $date = '2026-12-20';

        // Clean any prior test attendance for 2026-12-20 so 201 vs 200 assertion is deterministic
        $this->pdo->prepare('DELETE FROM attendance_daily_student_list WHERE date = :d')->execute([':d' => $date]);
        $this->pdo->prepare(
            'DELETE ad FROM attendance_daily ad
             INNER JOIN timetable t ON t.timetable_id = ad.timetable_id
             WHERE t.timetable_date = :d'
        )->execute([':d' => $date]);

        // 1. Teacher records daily attendance (new -> 201)
        $mark1 = $this->request('POST', '/api/v1/attendance', [
            'mode' => 'daily',
            'date' => $date,
            'school_div_id' => 1,
            'entries' => [
                ['student_id' => 1001, 'status' => 'late'],
                ['student_id' => 1002, 'status' => 'absent'],
            ],
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(201, $mark1->getStatusCode());
        $mark1Json = $this->decodeJson($mark1);
        $this->assertSame(2, $mark1Json['total']);
        $this->assertSame(1, $mark1Json['present']);
        $this->assertSame(1, $mark1Json['absent']);

        // 2. Teacher updates same date/division idempotently (update -> 200, zero duplicates)
        $mark2 = $this->request('POST', '/api/v1/attendance', [
            'mode' => 'daily',
            'date' => $date,
            'school_div_id' => 1,
            'entries' => [
                ['student_id' => 1002, 'status' => 'present'],
            ],
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(200, $mark2->getStatusCode());
        $mark2Json = $this->decodeJson($mark2);
        $this->assertSame(2, $mark2Json['total']);
        $this->assertSame(2, $mark2Json['present']);
        $this->assertSame(0, $mark2Json['absent']);
        $this->assertSame($mark1Json['attendance_id'], $mark2Json['attendance_id']);

        // 3. Guardian defaults to first child (1001 -> late), then switches to second child (1002 -> present)
        $gRead1 = $this->request('GET', "/api/v1/attendance?date={$date}", null, [
            'Authorization' => 'Bearer ' . $guardianToken,
        ]);
        $this->assertSame(200, $gRead1->getStatusCode());
        $gRecords1 = $this->decodeJson($gRead1)['records'];
        $this->assertCount(1, $gRecords1);
        $this->assertSame(1001, $gRecords1[0]['student_id']);
        $this->assertSame('late', $gRecords1[0]['status']);

        $switch = $this->request('POST', '/api/v1/context/switch', [
            'student_id' => 1002,
        ], ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(200, $switch->getStatusCode());
        $this->assertSame(1002, $this->decodeJson($switch)['active_context']['student_id']);

        $gRead2 = $this->request('GET', "/api/v1/attendance?date={$date}", null, [
            'Authorization' => 'Bearer ' . $guardianToken,
        ]);
        $this->assertSame(200, $gRead2->getStatusCode());
        $gRecords2 = $this->decodeJson($gRead2)['records'];
        $this->assertCount(1, $gRecords2);
        $this->assertSame(1002, $gRecords2[0]['student_id']);
        $this->assertSame('present', $gRecords2[0]['status']);

        // 4. Guardian cannot access unlinked student or write attendance
        $unlinked = $this->request('GET', "/api/v1/attendance?date={$date}&student_id=99999", null, [
            'Authorization' => 'Bearer ' . $guardianToken,
        ]);
        $this->assertSame(403, $unlinked->getStatusCode());
        $this->assertSame('forbidden_child_link', $this->decodeJson($unlinked)['error']['code']);

        $gWrite = $this->request('POST', '/api/v1/attendance', [
            'mode' => 'daily',
            'date' => $date,
            'school_div_id' => 1,
            'entries' => [['student_id' => 1001, 'status' => 'present']],
        ], ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(403, $gWrite->getStatusCode());
        $this->assertSame('forbidden_role', $this->decodeJson($gWrite)['error']['code']);

        // 5. Cross-tenant isolation: School 2 teacher denied read/write on School 1
        $s2Classes = $this->request('GET', '/api/v1/schools/1/classes', null, [
            'Authorization' => 'Bearer ' . $s2Token,
        ]);
        $this->assertSame(403, $s2Classes->getStatusCode());
        $this->assertSame('forbidden_school_access', $this->decodeJson($s2Classes)['error']['code']);

        $s2ReadAtt = $this->request('GET', "/api/v1/attendance?date={$date}&school_div_id=1", null, [
            'Authorization' => 'Bearer ' . $s2Token,
        ]);
        $this->assertSame(403, $s2ReadAtt->getStatusCode());

        $s2WriteAtt = $this->request('POST', '/api/v1/attendance', [
            'mode' => 'daily',
            'date' => $date,
            'school_div_id' => 1,
            'entries' => [['student_id' => 1001, 'status' => 'present']],
        ], ['Authorization' => 'Bearer ' . $s2Token]);
        $this->assertSame(403, $s2WriteAtt->getStatusCode());
    }

    public function testNoticesTimetableAndMultiSchoolSwitch(): void
    {
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $guardianToken = $this->login('guardian.meera@aya.example.test', 'AyaDemo!2026')['access_token'];
        $s2Token = $this->login('teacher.s2@aya.example.test', 'AyaDemo!2026')['access_token'];
        $adminToken = $this->login('admin.dev@aya.example.test', 'AyaDemo!2026')['access_token'];

        // Admin has 2 schools -> switch between School 1 and School 2
        $sw1 = $this->request('POST', '/api/v1/context/switch', ['school_id' => 1], [
            'Authorization' => 'Bearer ' . $adminToken,
        ]);
        $this->assertSame(200, $sw1->getStatusCode());
        $cls1 = $this->request('GET', '/api/v1/schools/1/classes', null, ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(200, $cls1->getStatusCode());
        $this->assertSame('Grade 5', $this->decodeJson($cls1)['classes'][0]['class_name']);

        $sw2 = $this->request('POST', '/api/v1/context/switch', ['school_id' => 2], [
            'Authorization' => 'Bearer ' . $adminToken,
        ]);
        $this->assertSame(200, $sw2->getStatusCode());
        $cls2 = $this->request('GET', '/api/v1/schools/2/classes', null, ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(200, $cls2->getStatusCode());
        $this->assertSame('Grade 6', $this->decodeJson($cls2)['classes'][0]['class_name']);

        // Teacher creates a division notice in School 1
        $expires = (new DateTimeImmutable('+7 days', new DateTimeZone('UTC')))->format(DateTimeImmutable::ATOM);
        $createNotice = $this->request('POST', '/api/v1/notices', [
            'target_type' => 'division',
            'target_id' => 1,
            'title' => 'Grade 5-A Field Trip',
            'description' => 'Bring signed permission slip.',
            'expires_at' => $expires,
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(201, $createNotice->getStatusCode());
        $createdId = (int) $this->decodeJson($createNotice)['notice']['notify_id'];

        // Guardian sees it, School 2 teacher is denied
        $gNotices = $this->request('GET', '/api/v1/notices', null, ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(200, $gNotices->getStatusCode());
        $ids = array_column($this->decodeJson($gNotices)['notices'], 'notify_id');
        $this->assertContains($createdId, $ids);

        $s2NoticeDetail = $this->request('GET', "/api/v1/notices/{$createdId}", null, [
            'Authorization' => 'Bearer ' . $s2Token,
        ]);
        $this->assertSame(403, $s2NoticeDetail->getStatusCode());

        // Guardian cannot create notices
        $gCreate = $this->request('POST', '/api/v1/notices', [
            'target_type' => 'school',
            'title' => 'Blocked',
            'description' => 'Should fail',
            'expires_at' => $expires,
        ], ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(403, $gCreate->getStatusCode());

        // Timetable: today (daily) and Monday template fallback
        $today = (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m-d');
        $ttDaily = $this->request('GET', "/api/v1/timetable?date={$today}", null, [
            'Authorization' => 'Bearer ' . $guardianToken,
        ]);
        $this->assertSame(200, $ttDaily->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($ttDaily)['periods']);

        $ttTemplate = $this->request('GET', '/api/v1/timetable?date=2030-01-07', null, [
            'Authorization' => 'Bearer ' . $guardianToken,
        ]);
        $this->assertSame(200, $ttTemplate->getStatusCode());
        $templatePeriods = $this->decodeJson($ttTemplate)['periods'];
        $this->assertNotEmpty($templatePeriods);
        $this->assertSame('template', $templatePeriods[0]['source']);

        // Cross-tenant timetable denied
        $s2Tt = $this->request('GET', '/api/v1/timetable?school_div_id=1', null, [
            'Authorization' => 'Bearer ' . $s2Token,
        ]);
        $this->assertSame(403, $s2Tt->getStatusCode());
    }

    public function testNotificationsFcmDisabledByDefault(): void
    {
        require_once dirname(__DIR__) . '/app/api/tools/notifications.php';
        $notifications = new \notifications();
        $this->assertFalse($notifications->sendFirebaseNotificationTest('dummy-token', ['title' => 'test']));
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
