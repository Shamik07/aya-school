<?php

declare(strict_types=1);

namespace Aya\Tests;

use Aya\AppBootstrap;
use Aya\Config\AppConfig;
use Aya\Security\AuthContextService;
use dbconnect;
use PDO;
use PHPUnit\Framework\TestCase;
use Psr\Http\Message\ResponseInterface;
use Slim\App;
use Slim\Psr7\Factory\ServerRequestFactory;
use Slim\Psr7\Factory\StreamFactory;
use Slim\Psr7\UploadedFile;

require_once dirname(__DIR__) . '/app/api/dbconnect.php';

final class Bucket0RbacTest extends TestCase
{
    private App $app;
    private PDO $pdo;
    private AppConfig $config;
    private string $storageRoot;

    /** @var list<int> */
    private array $createdUserIds = [];

    protected function setUp(): void
    {
        parent::setUp();
        dbconnect::reset();

        $this->storageRoot = sys_get_temp_dir() . '/aya_bucket0_media_' . bin2hex(random_bytes(4));
        $this->config = new AppConfig(
            env: 'test',
            debug: false,
            authSecret: 'aya-test-secret-key-at-least-32-bytes-long',
            sessionTtlSeconds: 3600,
            allowedOrigins: ['https://aya.shamik.app', 'http://localhost:5173'],
            dmsStorageDriver: 'local',
            dmsLocalRoot: $this->storageRoot,
            dmsMaxUploadBytes: 1048576
        );

        $this->pdo = (new dbconnect())->pdoConnect();
        $this->app = AppBootstrap::create($this->config, $this->pdo);
    }

    protected function tearDown(): void
    {
        foreach ($this->createdUserIds as $uid) {
            $this->pdo->prepare('DELETE FROM users WHERE user_id = :uid')->execute([':uid' => $uid]);
        }
        $this->removeDir($this->storageRoot);
        putenv('AYA_MAINTENANCE');
        unset($_ENV['AYA_MAINTENANCE'], $_SERVER['AYA_MAINTENANCE']);
        parent::tearDown();
    }

    public function testP1NormalizeRoleAndSubRoleCoversAll27LegacyStringsAndFailsClosed(): void
    {
        $auth = new AuthContextService($this->pdo, $this->config);

        $cases = [
            'MaleStudentJr' => ['junior_kids', 'junior_kids'],
            'FemaleStudentJr' => ['junior_kids', 'junior_kids'],
            'Student' => ['student', null],
            'MaleStudent' => ['student', null],
            'FemaleStudent' => ['student', null],
            'MaleStudentSr' => ['student', null],
            'FemaleStudentSr' => ['student', null],
            'Teacher' => ['teacher', null],
            'TeacherTypeA' => ['teacher', 'teacher_type_a'],
            'TeacherTypeB' => ['teacher', 'teacher_type_b'],
            'Guardian' => ['guardian', null],
            'GuardianTypeA' => ['guardian', 'guardian_type_a'],
            'GuardianTypeB' => ['guardian', 'guardian_type_b'],
            'GuardianTypeC' => ['guardian', 'guardian_type_c'],
            'Staff' => ['staff', null],
            'StaffTypeA' => ['staff', 'staff_type_a'],
            'StaffTypeB' => ['staff', 'staff_type_b'],
            'StaffTypeC' => ['staff', 'staff_type_c'],
            'StaffTypeD' => ['staff', 'staff_type_d'],
            'Principal' => ['principal', 'principal'],
            'SchoolAdmin' => ['school_admin', 'school_admin'],
            'Trustee' => ['trustee', 'trustee'],
            'ExStudent' => ['ex_student', 'ex_student'],
            'ExStudentMale' => ['ex_student', 'ex_student'],
            'ExStudentFemale' => ['ex_student', 'ex_student'],
            'Guest' => ['guest', 'guest'],
            'Main' => ['main_admin', 'main_admin'],
            'school_admin' => ['school_admin', 'school_admin'],
            'staff_type_c' => ['staff', 'staff_type_c'],
            'junior_kids' => ['junior_kids', 'junior_kids'],
        ];

        foreach ($cases as $input => $expected) {
            $this->assertSame($expected, $auth->normalizeRoleAndSubRole($input, null), "Failed for {$input}");
        }

        // Fail-closed on unknown or empty
        $this->assertSame([null, null], $auth->normalizeRoleAndSubRole('', null));
        $this->assertSame([null, null], $auth->normalizeRoleAndSubRole('   ', null));
        $this->assertSame([null, null], $auth->normalizeRoleAndSubRole('SuperHacker', null));
    }

    public function testP2LegacyJuniorSubAccountTypesResolveInFindRoleAndSubRoles(): void
    {
        $auth = new AuthContextService($this->pdo, $this->config);

        $origStmt = $this->pdo->prepare('SELECT user_sub_account_type, is_junior FROM prime_students WHERE student_id = 1010 LIMIT 1');
        $origStmt->execute();
        $orig = $origStmt->fetch(PDO::FETCH_ASSOC);
        $this->assertIsArray($orig);

        try {
            $this->pdo->prepare(
                'UPDATE prime_students SET user_sub_account_type = "MaleStudentJr", is_junior = 0 WHERE student_id = 1010'
            )->execute();
            $this->assertSame(1010, $auth->findRoleEntityId(110, 1, 'junior_kids'));
            $this->assertSame(['junior_kids', 'student'], $auth->findSubRolesForRole(110, 1, 'student'));

            $this->pdo->prepare(
                'UPDATE prime_students SET user_sub_account_type = "FemaleStudentJr", is_junior = 0 WHERE student_id = 1010'
            )->execute();
            $this->assertSame(1010, $auth->findRoleEntityId(110, 1, 'junior_kids'));
            $this->assertSame(['junior_kids', 'student'], $auth->findSubRolesForRole(110, 1, 'student'));
        } finally {
            $this->pdo->prepare(
                'UPDATE prime_students SET user_sub_account_type = :sub, is_junior = :jr WHERE student_id = 1010'
            )->execute([
                ':sub' => $orig['user_sub_account_type'],
                ':jr' => (int) $orig['is_junior'],
            ]);
        }
    }

    public function testP3GuardianPhonesAndJuniorKidsLinkedChildren(): void
    {
        // Guardian Meera sees guardian_one_phone populated on linked children
        $guardianLogin = $this->login('guardian.meera@aya.example.test', 'AyaDemo!2026');
        $this->assertNotEmpty($guardianLogin['linked_children']);
        $this->assertSame('+910000000003', $guardianLogin['linked_children'][0]['guardian_one_phone']);

        // Link a temporary guardian to Junior Kids Aarav (student_id=1010) to verify 1+2 phone resolution
        $this->pdo->prepare(
            'INSERT INTO prime_guardians
                (prime_id, student_id, school_id, user_sub_account_type, guardian_app_activate, guardian_abb,
                 guardian_first_name, guardian_middle_name, guardian_last_name, guardian_email_address,
                 guardian_phone_number, is_deleted, created_by_user_prime_id, date_created, date_modified)
             VALUES
                (103, 1010, 1, "guardian_type_a", 1, "MRP", "Meera", "", "Patel",
                 "guardian.meera@aya.example.test", "+919876543210", 0, 106, NOW(6), NOW(6))'
        )->execute();
        $tempGuardianId = (int) $this->pdo->lastInsertId();

        try {
            $juniorLogin = $this->login('junior.aarav@aya.example.test', 'AyaDemo!2026');
            $this->assertSame('junior_kids', $juniorLogin['active_context']['role']);
            $this->assertCount(1, $juniorLogin['linked_children']);
            $this->assertSame(1010, $juniorLogin['linked_children'][0]['student_id']);
            $this->assertSame('+919876543210', $juniorLogin['linked_children'][0]['guardian_one_phone']);
            $this->assertNull($juniorLogin['linked_children'][0]['guardian_two_phone']);

            $token = (string) $juniorLogin['access_token'];
            $me = $this->request('GET', '/api/v1/auth/me', null, ['Authorization' => 'Bearer ' . $token]);
            $this->assertSame(200, $me->getStatusCode());
            $meJson = $this->decodeJson($me);
            $this->assertCount(1, $meJson['linked_children']);
            $this->assertSame('+919876543210', $meJson['linked_children'][0]['guardian_one_phone']);

            $switched = $this->request('POST', '/api/v1/context/switch', [
                'school_id' => 1,
                'role' => 'junior_kids',
            ], ['Authorization' => 'Bearer ' . $token]);
            $this->assertSame(200, $switched->getStatusCode());
            $switchJson = $this->decodeJson($switched);
            $this->assertCount(1, $switchJson['linked_children']);
            $this->assertSame('+919876543210', $switchJson['linked_children'][0]['guardian_one_phone']);
        } finally {
            $this->pdo->prepare('DELETE FROM prime_guardians WHERE guardian_id = :gid')->execute([':gid' => $tempGuardianId]);
        }
    }

    public function testP4SettingsSupportsAll10RoleTablesIncludingMainAdminAndGuest(): void
    {
        $accounts = [
            ['junior.aarav@aya.example.test', 'junior_kids'],
            ['staff.registrar@aya.example.test', 'staff'],
            ['trustee.kulkarni@aya.example.test', 'trustee'],
            ['alumni.sana@aya.example.test', 'ex_student'],
            ['founder.main@aya.example.test', 'main_admin'],
            ['candidate.aditi@aya.example.test', 'guest'],
        ];

        foreach ($accounts as [$email, $expectedRole]) {
            $login = $this->login($email, 'AyaDemo!2026');
            $token = (string) $login['access_token'];

            // For main_admin with multi-school memberships, active_school_id starts null -> must still succeed!
            $res = $this->request('GET', '/api/v1/settings', null, ['Authorization' => 'Bearer ' . $token]);
            $this->assertSame(200, $res->getStatusCode(), "GET /settings failed for {$email}: " . (string) $res->getBody());
            $json = $this->decodeJson($res);
            $this->assertSame($expectedRole, $json['role']);
            $this->assertIsArray($json['settings']);
        }
    }

    public function testP5GetSchoolUsersStudentPrivacyAndJuniorKidsDirectory(): void
    {
        // Teacher querying students gets redacted email/phone/apaar/udise
        $teacherToken = (string) $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $teacherStudents = $this->request('GET', '/api/v1/schools/1/users?role=student', null, [
            'Authorization' => 'Bearer ' . $teacherToken,
        ]);
        $this->assertSame(200, $teacherStudents->getStatusCode());
        $tRows = $this->decodeJson($teacherStudents)['users'];
        $this->assertNotEmpty($tRows);
        $this->assertNull($tRows[0]['email']);
        $this->assertNull($tRows[0]['phone']);

        // School admin still sees student email/phone
        $adminToken = (string) $this->login('admin.dev@aya.example.test', 'AyaDemo!2026')['access_token'];
        $adminSwitch = $this->request('POST', '/api/v1/context/switch', [
            'school_id' => 1,
            'role' => 'school_admin',
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(200, $adminSwitch->getStatusCode());

        $adminStudents = $this->request('GET', '/api/v1/schools/1/users?role=student', null, [
            'Authorization' => 'Bearer ' . $adminToken,
        ]);
        $this->assertSame(200, $adminStudents->getStatusCode());
        $aRows = $this->decodeJson($adminStudents)['users'];
        $this->assertNotEmpty($aRows);
        $this->assertNotNull($aRows[0]['email']);

        // Junior Kids can list teachers and classmates (zero PII)
        $juniorToken = (string) $this->login('junior.aarav@aya.example.test', 'AyaDemo!2026')['access_token'];
        $jrTeachers = $this->request('GET', '/api/v1/schools/1/users?role=teacher', null, [
            'Authorization' => 'Bearer ' . $juniorToken,
        ]);
        $this->assertSame(200, $jrTeachers->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($jrTeachers)['users']);

        $jrFriends = $this->request('GET', '/api/v1/schools/1/users?role=student', null, [
            'Authorization' => 'Bearer ' . $juniorToken,
        ]);
        $this->assertSame(200, $jrFriends->getStatusCode());
        $friendsRows = $this->decodeJson($jrFriends)['users'];
        $this->assertNotEmpty($friendsRows);
        $this->assertArrayNotHasKey('email', $friendsRows[0]);
        $this->assertArrayNotHasKey('phone', $friendsRows[0]);

        // Junior Kids cannot query guardians or unfiltered directory
        $jrGuardians = $this->request('GET', '/api/v1/schools/1/users?role=guardian', null, [
            'Authorization' => 'Bearer ' . $juniorToken,
        ]);
        $this->assertSame(403, $jrGuardians->getStatusCode());

        // When scrapbook_is_open = 0 for student, Friends directory is forbidden
        $this->pdo->prepare('UPDATE prime_students SET scrapbook_is_open = 0 WHERE student_id = 1010')->execute();
        try {
            $jrFriendsPaused = $this->request('GET', '/api/v1/schools/1/users?role=student', null, [
                'Authorization' => 'Bearer ' . $juniorToken,
            ]);
            $this->assertSame(403, $jrFriendsPaused->getStatusCode());
        } finally {
            $this->pdo->prepare('UPDATE prime_students SET scrapbook_is_open = NULL WHERE student_id = 1010')->execute();
        }
    }

    public function testP6ProfileSelfUpdateMediaUploadAndMinorPrivacyGuard(): void
    {
        $teacherToken = (string) $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $founderToken = (string) $this->login('founder.main@aya.example.test', 'AyaDemo!2026')['access_token'];

        // Main admin with school_id === null falls back cleanly to users + primary prime_users
        $founderSelf = $this->request('GET', '/api/v1/profile', null, [
            'Authorization' => 'Bearer ' . $founderToken,
        ]);
        $this->assertSame(200, $founderSelf->getStatusCode(), (string) $founderSelf->getBody());
        $this->assertSame('Shamik Founder', $this->decodeJson($founderSelf)['profile']['full_name']);

        // 1x1 valid PNG bytes
        $pngBytes = base64_decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=', true);
        $this->assertIsString($pngBytes);

        $tmp = tempnam(sys_get_temp_dir(), 'aya_avatar_');
        $this->assertIsString($tmp);
        file_put_contents($tmp, $pngBytes);
        $uploadedFile = new UploadedFile($tmp, 'avatar.png', 'image/png', strlen($pngBytes), UPLOAD_ERR_OK);

        try {
            $uploadReq = (new ServerRequestFactory())
                ->createServerRequest('POST', '/api/v1/profile/media')
                ->withHeader('Authorization', 'Bearer ' . $teacherToken)
                ->withUploadedFiles(['avatar' => $uploadedFile])
                ->withParsedBody(['kind' => 'avatar']);
            $uploadRes = $this->app->handle($uploadReq);
            $this->assertSame(201, $uploadRes->getStatusCode(), (string) $uploadRes->getBody());
            $uploadJson = $this->decodeJson($uploadRes);
            $mediaUrl = (string) $uploadJson['url'];
            $this->assertLessThan(120, strlen($mediaUrl));
            $this->assertStringStartsWith('/api/v1/profile/media/', $mediaUrl);

            // Stream back the uploaded PNG
            $streamRes = $this->request('GET', $mediaUrl);
            $this->assertSame(200, $streamRes->getStatusCode());
            $this->assertSame('image/png', $streamRes->getHeaderLine('Content-Type'));
            $this->assertSame($pngBytes, (string) $streamRes->getBody());

            // PATCH /api/v1/profile persists bio + avatar_url
            $patchRes = $this->request('PATCH', '/api/v1/profile', [
                'bio' => 'Grade 5 Math & Science Lead',
                'avatar_url' => $mediaUrl,
            ], ['Authorization' => 'Bearer ' . $teacherToken]);
            $this->assertSame(200, $patchRes->getStatusCode());
            $patchJson = $this->decodeJson($patchRes);
            $this->assertSame('Grade 5 Math & Science Lead', $patchJson['profile']['bio']);
            $this->assertSame($mediaUrl, $patchJson['profile']['avatar_url']);
        } finally {
            @unlink($tmp);
            $this->pdo->prepare('UPDATE prime_users SET user_home_square_image = "", user_profile_pic_set = 0, user_status = NULL WHERE user_prime_id = 104')->execute();
        }

        // Minor-student privacy guard on GET /schools/1/users/101/profile (Asha Patel, student)
        // Teacher (non-admin, non-linked parent) gets redacted email/phone & can_connect/can_message = false
        $teacherViewStudent = $this->request('GET', '/api/v1/schools/1/users/101/profile', null, [
            'Authorization' => 'Bearer ' . $teacherToken,
        ]);
        $this->assertSame(200, $teacherViewStudent->getStatusCode());
        $tvp = $this->decodeJson($teacherViewStudent)['profile'];
        $this->assertTrue($tvp['is_minor_protected']);
        $this->assertNull($tvp['email']);
        $this->assertNull($tvp['phone']);
        $this->assertFalse($tvp['can_connect']);
        $this->assertFalse($tvp['can_message']);

        // Linked parent Meera CAN see her own child Asha's profile fields
        $guardianToken = (string) $this->login('guardian.meera@aya.example.test', 'AyaDemo!2026')['access_token'];
        $parentViewChild = $this->request('GET', '/api/v1/schools/1/users/101/profile', null, [
            'Authorization' => 'Bearer ' . $guardianToken,
        ]);
        $this->assertSame(200, $parentViewChild->getStatusCode());
        $pvp = $this->decodeJson($parentViewChild)['profile'];
        $this->assertFalse($pvp['is_minor_protected']);
        $this->assertSame('student.asha@aya.example.test', $pvp['email']);

        // P1 Security: Spoofed Content-Type: image/png with <svg> / text payload -> 422
        $svgTmp = tempnam(sys_get_temp_dir(), 'aya_svg_spoof_');
        $this->assertIsString($svgTmp);
        $svgPayload = '<svg xmlns="http://www.w3.org/2000/svg" onload="alert(1)"></svg>';
        file_put_contents($svgTmp, $svgPayload);
        $spoofedFile = new UploadedFile($svgTmp, 'spoof.png', 'image/png', strlen($svgPayload), UPLOAD_ERR_OK);
        try {
            $spoofReq = (new ServerRequestFactory())
                ->createServerRequest('POST', '/api/v1/profile/media')
                ->withHeader('Authorization', 'Bearer ' . $teacherToken)
                ->withUploadedFiles(['avatar' => $spoofedFile])
                ->withParsedBody(['kind' => 'avatar']);
            $spoofRes = $this->app->handle($spoofReq);
            $this->assertSame(422, $spoofRes->getStatusCode(), (string) $spoofRes->getBody());
        } finally {
            @unlink($svgTmp);
        }

        // P2 Security: javascript:/data: avatar_url or banner_url in PATCH /api/v1/profile -> 422
        $xssPatch = $this->request('PATCH', '/api/v1/profile', [
            'avatar_url' => 'javascript:alert(1)',
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(422, $xssPatch->getStatusCode(), (string) $xssPatch->getBody());

        $dataBannerPatch = $this->request('PATCH', '/api/v1/profile', [
            'banner_url' => 'data:image/svg+xml,<svg onload=alert(1)></svg>',
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(422, $dataBannerPatch->getStatusCode(), (string) $dataBannerPatch->getBody());

        // P1 Security: Cross-tenant role confusion — School 1 school_admin querying School 2 -> 403
        $adminLogin = $this->login('admin.dev@aya.example.test', 'AyaDemo!2026');
        $adminToken = (string) $adminLogin['access_token'];
        $switchSchool1 = $this->request('POST', '/api/v1/context/switch', [
            'school_id' => 1,
            'role' => 'school_admin',
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(200, $switchSchool1->getStatusCode(), (string) $switchSchool1->getBody());

        $crossUsers = $this->request('GET', '/api/v1/schools/2/users', null, [
            'Authorization' => 'Bearer ' . $adminToken,
        ]);
        $this->assertSame(403, $crossUsers->getStatusCode(), (string) $crossUsers->getBody());

        $crossProfile = $this->request('GET', '/api/v1/schools/2/users/201/profile', null, [
            'Authorization' => 'Bearer ' . $adminToken,
        ]);
        $this->assertSame(403, $crossProfile->getStatusCode(), (string) $crossProfile->getBody());
    }

    public function testP7HealthVersionsMaintenanceAndBlockedMeLogoutEscape(): void
    {
        $health = $this->request('GET', '/api/v1/health');
        $this->assertSame(200, $health->getStatusCode());
        $hJson = $this->decodeJson($health);
        $this->assertFalse($hJson['maintenance']);
        $this->assertIsInt($hJson['min_app_version']);
        $this->assertIsInt($hJson['current_app_version']);

        // Maintenance mode returns 503 + X-Aya-Maintenance + retry_after
        putenv('AYA_MAINTENANCE=true');
        $_ENV['AYA_MAINTENANCE'] = 'true';
        try {
            $maint = $this->request('GET', '/api/v1/health');
            $this->assertSame(503, $maint->getStatusCode());
            $this->assertSame('true', $maint->getHeaderLine('X-Aya-Maintenance'));
            $maintJson = $this->decodeJson($maint);
            $this->assertSame('system_maintenance', $maintJson['error']['code']);
            $this->assertSame(300, $maintJson['error']['details']['retry_after']);
        } finally {
            putenv('AYA_MAINTENANCE');
            unset($_ENV['AYA_MAINTENANCE']);
        }

        // Blocked user with existing token can call /auth/me (exposing user_blocked + message + school_contact) and /auth/logout,
        // while regular endpoints remain blocked with 403 user_blocked
        $login = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026');
        $token = (string) $login['access_token'];

        $this->pdo->prepare(
            'UPDATE users SET user_blocked = 1, user_blocked_message = "Term clearance pending" WHERE user_id = 104'
        )->execute();

        try {
            $dashBlocked = $this->request('GET', '/api/v1/dashboard', null, ['Authorization' => 'Bearer ' . $token]);
            $this->assertSame(403, $dashBlocked->getStatusCode());
            $this->assertSame('user_blocked', $this->decodeJson($dashBlocked)['error']['code']);

            $meBlocked = $this->request('GET', '/api/v1/auth/me', null, ['Authorization' => 'Bearer ' . $token]);
            $this->assertSame(200, $meBlocked->getStatusCode(), (string) $meBlocked->getBody());
            $meJson = $this->decodeJson($meBlocked);
            $this->assertTrue($meJson['user']['user_blocked']);
            $this->assertSame('Term clearance pending', $meJson['user']['user_blocked_message']);
            $this->assertSame('+910000000100', $meJson['user']['school_contact']);

            $logoutBlocked = $this->request('POST', '/api/v1/auth/logout', [], ['Authorization' => 'Bearer ' . $token]);
            $this->assertSame(200, $logoutBlocked->getStatusCode());
            $this->assertTrue($this->decodeJson($logoutBlocked)['logged_out']);
        } finally {
            $this->pdo->prepare('UPDATE users SET user_blocked = 0, user_blocked_message = NULL WHERE user_id = 104')->execute();
        }
    }

    public function testP8OtpResendCooldownAndPendingStep1Edit(): void
    {
        $email1 = 'bucket0.reg.' . bin2hex(random_bytes(3)) . '@aya.example.test';
        $email2 = 'bucket0.edit.' . bin2hex(random_bytes(3)) . '@aya.example.test';

        $reg1 = $this->request('POST', '/api/v1/auth/register', [
            'name' => 'Initial Applicant',
            'email' => $email1,
            'password' => 'AyaDemo!2026',
        ]);
        $this->assertSame(201, $reg1->getStatusCode(), (string) $reg1->getBody());
        $r1 = $this->decodeJson($reg1);
        $this->createdUserIds[] = (int) $r1['user_id'];
        $regId = (int) $r1['registration_id'];
        $editToken = (string) ($r1['edit_token'] ?? '');
        $this->assertNotSame('', $editToken);

        // Immediate resend hits >= 30s cooldown -> 429 otp_cooldown with retry_after
        $tooSoon = $this->request('POST', '/api/v1/auth/otp/resend', [
            'registration_id' => $regId,
        ]);
        $this->assertSame(429, $tooSoon->getStatusCode(), (string) $tooSoon->getBody());
        $tooSoonJson = $this->decodeJson($tooSoon);
        $this->assertSame('otp_cooldown', $tooSoonJson['error']['code']);
        $this->assertGreaterThan(0, (int) $tooSoonJson['error']['details']['retry_after']);

        // Backdate challenge created_at by 35 seconds -> resend succeeds & supersedes old challenge
        $this->pdo->prepare(
            'UPDATE aya_otp_challenges SET created_at = DATE_SUB(NOW(6), INTERVAL 35 SECOND) WHERE registration_id = :rid'
        )->execute([':rid' => $regId]);

        $resent = $this->request('POST', '/api/v1/auth/otp/resend', [
            'registration_id' => $regId,
        ]);
        $this->assertSame(200, $resent->getStatusCode(), (string) $resent->getBody());
        $resentJson = $this->decodeJson($resent);
        $this->assertGreaterThan((int) $r1['challenge_id'], (int) $resentJson['challenge_id']);
        $editToken = (string) ($resentJson['edit_token'] ?? $editToken);

        // 1. Repeated Stage 1 submit with unchanged $email1 within 30s -> 429 otp_cooldown
        $stage1Cooldown = $this->request('POST', '/api/v1/auth/register', [
            'registration_id' => $regId,
            'edit_token' => $editToken,
            'name' => 'Spam Applicant',
            'email' => $email1,
            'password' => 'AyaDemo!2026',
        ]);
        $this->assertSame(429, $stage1Cooldown->getStatusCode(), (string) $stage1Cooldown->getBody());
        $this->assertSame('otp_cooldown', $this->decodeJson($stage1Cooldown)['error']['code']);

        // 2. Stage 1 edit with registration_id + $email2 WITHOUT edit_token -> 403 invalid_edit_token
        $missingTokenEdit = $this->request('POST', '/api/v1/auth/register', [
            'registration_id' => $regId,
            'name' => 'Hijack Applicant',
            'email' => $email2,
            'password' => 'AyaDemo!2026',
        ]);
        $this->assertSame(403, $missingTokenEdit->getStatusCode(), (string) $missingTokenEdit->getBody());

        // 3. Stage 1 edit with registration_id + valid edit_token + $email2 succeeds IMMEDIATELY (no 30s wait)
        $edited = $this->request('POST', '/api/v1/auth/register', [
            'registration_id' => $regId,
            'edit_token' => $editToken,
            'name' => 'Edited Applicant',
            'email' => $email2,
            'password' => 'AyaDemo!2026',
        ]);
        $this->assertSame(201, $edited->getStatusCode(), (string) $edited->getBody());
        $editJson = $this->decodeJson($edited);
        $this->assertSame($regId, (int) $editJson['registration_id']);
        $this->assertSame($email2, $editJson['destination']);

        // Latest synthetic OTP verifies cleanly
        $verify = $this->request('POST', '/api/v1/auth/otp/verify', [
            'registration_id' => $regId,
            'otp' => AuthContextService::TEST_SYNTHETIC_OTP,
        ]);
        $this->assertSame(200, $verify->getStatusCode(), (string) $verify->getBody());
        $this->assertTrue($this->decodeJson($verify)['otp_verified']);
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
