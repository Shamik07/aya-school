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

final class PairingAuthTest extends TestCase
{
    public function testAppConfigPublicBaseUrlAndPairingEnvResolution(): void
    {
        $keys = [
            'AYA_PUBLIC_BASE_URL',
            'AYA_DOMAIN',
            'AYA_SERVER_NAME',
            'AYA_PAIRING_TTL_SECONDS',
            'AYA_PAIRING_ENABLED',
            'AYA_FCM_ENABLED',
        ];
        $saved = [];
        foreach ($keys as $k) {
            $saved[$k] = [
                'env' => $_ENV[$k] ?? null,
                'server' => $_SERVER[$k] ?? null,
                'getenv' => getenv($k),
            ];
            $this->unsetEnvVar($k);
        }

        try {
            // 1. Default without AYA_PUBLIC_BASE_URL or AYA_DOMAIN must be '' (never aya.shamik.app)
            $defaultCfg = AppConfig::fromEnv();
            $this->assertSame('', $defaultCfg->publicBaseUrl);
            $this->assertSame('Aya School Server', $defaultCfg->serverDisplayName);
            $this->assertSame(300, $defaultCfg->pairingTtlSeconds);
            $this->assertTrue($defaultCfg->pairingEnabled);
            $this->assertFalse($defaultCfg->fcmEnabled);

            // 2. Local Caddy ':80' domain must resolve to ''
            $this->setEnvVar('AYA_DOMAIN', ':80');
            $this->assertSame('', AppConfig::fromEnv()->publicBaseUrl);

            // 3. Real domain derives https://<domain>
            $this->setEnvVar('AYA_DOMAIN', 'school.example.edu/');
            $this->assertSame('https://school.example.edu', AppConfig::fromEnv()->publicBaseUrl);

            // 4. Explicit AYA_PUBLIC_BASE_URL overrides AYA_DOMAIN
            $this->setEnvVar('AYA_PUBLIC_BASE_URL', 'https://api.school.example.edu/');
            $this->assertSame('https://api.school.example.edu', AppConfig::fromEnv()->publicBaseUrl);

            // 5. Pairing TTL clamping [60, 900], pairingEnabled, serverDisplayName, fcmEnabled
            $this->setEnvVar('AYA_PAIRING_TTL_SECONDS', '15');
            $this->assertSame(60, AppConfig::fromEnv()->pairingTtlSeconds);

            $this->setEnvVar('AYA_PAIRING_TTL_SECONDS', '3600');
            $this->assertSame(900, AppConfig::fromEnv()->pairingTtlSeconds);

            $this->setEnvVar('AYA_PAIRING_TTL_SECONDS', '450');
            $this->setEnvVar('AYA_PAIRING_ENABLED', 'false');
            $this->setEnvVar('AYA_SERVER_NAME', 'Riverbend Campus');
            $this->setEnvVar('AYA_FCM_ENABLED', 'true');
            $customCfg = AppConfig::fromEnv();
            $this->assertSame(450, $customCfg->pairingTtlSeconds);
            $this->assertFalse($customCfg->pairingEnabled);
            $this->assertSame('Riverbend Campus', $customCfg->serverDisplayName);
            $this->assertTrue($customCfg->fcmEnabled);

            $this->setEnvVar('AYA_PAIRING_ENABLED', '0');
            $this->assertFalse(AppConfig::fromEnv()->pairingEnabled);

            $this->setEnvVar('AYA_PAIRING_ENABLED', 'no');
            $this->assertFalse(AppConfig::fromEnv()->pairingEnabled);
        } finally {
            foreach ($keys as $k) {
                $this->unsetEnvVar($k);
                if ($saved[$k]['getenv'] !== false) {
                    putenv($k . '=' . $saved[$k]['getenv']);
                }
                if ($saved[$k]['env'] !== null) {
                    $_ENV[$k] = $saved[$k]['env'];
                }
                if ($saved[$k]['server'] !== null) {
                    $_SERVER[$k] = $saved[$k]['server'];
                }
            }
        }
    }

    public function testPairingDisabledReturns403AndHealthReflectsFlags(): void
    {
        dbconnect::reset();
        $pdo = (new dbconnect())->pdoConnect();
        $config = new AppConfig(
            env: 'test',
            debug: false,
            authSecret: 'aya-test-secret-key-at-least-32-bytes-long',
            sessionTtlSeconds: 3600,
            allowedOrigins: ['https://aya.shamik.app'],
            serverDisplayName: 'Disabled Pairing Server',
            pairingTtlSeconds: 300,
            pairingEnabled: false,
            fcmEnabled: false,
        );
        $app = AppBootstrap::create($config, $pdo);

        $health = $this->request($app, 'GET', '/api/v1/health');
        $this->assertSame(200, $health->getStatusCode());
        $healthJson = $this->decodeJson($health);
        $this->assertSame(1, $healthJson['api_protocol_version']);
        $this->assertSame('Disabled Pairing Server', $healthJson['server_name']);
        $this->assertFalse($healthJson['pairing_enabled']);
        $this->assertFalse($healthJson['oidc_enabled']);
        $this->assertFalse($healthJson['push_enabled']);
        $this->assertArrayNotHasKey('public_base_url', $healthJson);

        $login = $this->login($app, 'teacher.kabir@aya.example.test', 'AyaDemo!2026');
        $token = (string) $login['access_token'];

        $createRes = $this->request($app, 'POST', '/api/v1/auth/pair/create', [
            'purpose' => 'self_device',
        ], ['Authorization' => 'Bearer ' . $token]);
        $this->assertSame(403, $createRes->getStatusCode());
        $this->assertSame('pairing_disabled', $this->decodeJson($createRes)['error']['code']);

        $exchangeRes = $this->request($app, 'POST', '/api/v1/auth/pair/exchange', [
            'pairing_token' => str_repeat('a', 64),
        ]);
        $this->assertSame(403, $exchangeRes->getStatusCode());
        $this->assertSame('pairing_disabled', $this->decodeJson($exchangeRes)['error']['code']);
    }

    public function testSelfDeviceRotationOnboardingCapAndProdDemoAdminGuard(): void
    {
        dbconnect::reset();
        $pdo = (new dbconnect())->pdoConnect();
        $testConfig = new AppConfig(
            env: 'test',
            debug: false,
            authSecret: 'aya-test-secret-key-at-least-32-bytes-long',
            sessionTtlSeconds: 3600,
            allowedOrigins: ['https://aya.shamik.app'],
            publicBaseUrl: 'https://school.example.edu',
            serverDisplayName: 'Test Pairing Server',
            pairingTtlSeconds: 180,
            pairingEnabled: true,
        );
        $app = AppBootstrap::create($testConfig, $pdo);

        $createdIds = [];
        try {
            $teacherToken = (string) $this->login($app, 'teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
            $adminToken = (string) $this->login($app, 'admin.dev@aya.example.test', 'AyaDemo!2026')['access_token'];

            // Switch multi-school admin to School 1
            $sw = $this->request($app, 'POST', '/api/v1/context/switch', [
                'school_id' => 1,
                'role' => 'school_admin',
            ], ['Authorization' => 'Bearer ' . $adminToken]);
            $this->assertSame(200, $sw->getStatusCode());

            // 1. self_device revokes prior unconsumed self_device token by same user
            $firstSelf = $this->request($app, 'POST', '/api/v1/auth/pair/create', [
                'purpose' => 'self_device',
            ], ['Authorization' => 'Bearer ' . $teacherToken]);
            $this->assertSame(201, $firstSelf->getStatusCode());
            $firstJson = $this->decodeJson($firstSelf);
            $createdIds[] = (int) $firstJson['pairing_id'];
            $this->assertSame('https://school.example.edu', $firstJson['server_url']);

            $secondSelf = $this->request($app, 'POST', '/api/v1/auth/pair/create', [
                'purpose' => 'self_device',
            ], ['Authorization' => 'Bearer ' . $teacherToken]);
            $this->assertSame(201, $secondSelf->getStatusCode());
            $secondJson = $this->decodeJson($secondSelf);
            $createdIds[] = (int) $secondJson['pairing_id'];

            $staleExchange = $this->request($app, 'POST', '/api/v1/auth/pair/exchange', [
                'pairing_token' => $firstJson['pairing_token'],
            ]);
            $this->assertSame(401, $staleExchange->getStatusCode());
            $this->assertSame('pairing_token_invalid', $this->decodeJson($staleExchange)['error']['code']);

            // 2. Validation and missing resources
            $badPurpose = $this->request($app, 'POST', '/api/v1/auth/pair/create', [
                'purpose' => 'unknown_mode',
            ], ['Authorization' => 'Bearer ' . $adminToken]);
            $this->assertSame(422, $badPurpose->getStatusCode());

            $missingTarget = $this->request($app, 'POST', '/api/v1/auth/pair/create', [
                'purpose' => 'onboarding',
                'target_prime_id' => 999999,
            ], ['Authorization' => 'Bearer ' . $adminToken]);
            $this->assertSame(404, $missingTarget->getStatusCode());

            $missingRevoke = $this->request($app, 'POST', '/api/v1/auth/pair/999999999/revoke', [], [
                'Authorization' => 'Bearer ' . $adminToken,
            ]);
            $this->assertSame(404, $missingRevoke->getStatusCode());

            // 3. Active onboarding token cap = 5 per issuer
            $onboardIds = [];
            for ($i = 0; $i < 5; $i++) {
                $res = $this->request($app, 'POST', '/api/v1/auth/pair/create', [
                    'purpose' => 'onboarding',
                    'target_prime_id' => 117,
                ], ['Authorization' => 'Bearer ' . $adminToken]);
                $this->assertSame(201, $res->getStatusCode(), (string) $res->getBody());
                $id = (int) $this->decodeJson($res)['pairing_id'];
                $onboardIds[] = $id;
                $createdIds[] = $id;
            }

            $sixth = $this->request($app, 'POST', '/api/v1/auth/pair/create', [
                'purpose' => 'onboarding',
                'target_prime_id' => 117,
            ], ['Authorization' => 'Bearer ' . $adminToken]);
            $this->assertSame(429, $sixth->getStatusCode());
            $this->assertSame('too_many_active_tokens', $this->decodeJson($sixth)['error']['code']);

            // Revoking one frees a slot
            $rev = $this->request($app, 'POST', "/api/v1/auth/pair/{$onboardIds[0]}/revoke", [], [
                'Authorization' => 'Bearer ' . $adminToken,
            ]);
            $this->assertSame(200, $rev->getStatusCode());

            $replacement = $this->request($app, 'POST', '/api/v1/auth/pair/create', [
                'purpose' => 'onboarding',
                'target_prime_id' => 117,
            ], ['Authorization' => 'Bearer ' . $adminToken]);
            $this->assertSame(201, $replacement->getStatusCode());
            $repJson = $this->decodeJson($replacement);
            $createdIds[] = (int) $repJson['pairing_id'];

            // Exchange onboarding token succeeds with School 1 context
            $onboardEx = $this->request($app, 'POST', '/api/v1/auth/pair/exchange', [
                'pairing_token' => $repJson['pairing_token'],
            ]);
            $this->assertSame(200, $onboardEx->getStatusCode());
            $onboardExJson = $this->decodeJson($onboardEx);
            $this->assertSame(117, $onboardExJson['user']['user_id']);
            $this->assertSame(1, $onboardExJson['active_context']['school_id']);
            $this->assertSame('ex_student', $onboardExJson['active_context']['role']);

            // 4. Production guard blocks exchanging demo main_admin token
            $founderToken = (string) $this->login($app, 'founder.main@aya.example.test', 'AyaDemo!2026')['access_token'];
            $founderPair = $this->request($app, 'POST', '/api/v1/auth/pair/create', [
                'purpose' => 'self_device',
            ], ['Authorization' => 'Bearer ' . $founderToken]);
            $this->assertSame(201, $founderPair->getStatusCode());
            $founderPairJson = $this->decodeJson($founderPair);
            $createdIds[] = (int) $founderPairJson['pairing_id'];

            $prodConfig = new AppConfig(
                env: 'production',
                debug: false,
                authSecret: 'aya-test-secret-key-at-least-32-bytes-long',
                sessionTtlSeconds: 3600,
                allowedOrigins: ['https://aya.shamik.app'],
                pairingEnabled: true,
            );
            $prodApp = AppBootstrap::create($prodConfig, $pdo);
            $prodExchange = $this->request($prodApp, 'POST', '/api/v1/auth/pair/exchange', [
                'pairing_token' => $founderPairJson['pairing_token'],
            ]);
            $this->assertSame(403, $prodExchange->getStatusCode());
            $this->assertSame('demo_admin_disabled', $this->decodeJson($prodExchange)['error']['code']);
        } finally {
            if ($createdIds !== []) {
                $placeholders = implode(',', array_fill(0, count($createdIds), '?'));
                $pdo->prepare("DELETE FROM aya_pairing_tokens WHERE pairing_id IN ({$placeholders})")->execute($createdIds);
            }
        }
    }

    /**
     * @return array<string, mixed>
     */
    private function login(App $app, string $identifier, string $password): array
    {
        $res = $this->request($app, 'POST', '/api/v1/auth/login', [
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
    private function request(
        App $app,
        string $method,
        string $path,
        ?array $jsonBody = null,
        array $headers = []
    ): ResponseInterface {
        $factory = new ServerRequestFactory();
        $req = $factory->createServerRequest($method, $path);
        foreach ($headers as $k => $v) {
            $req = $req->withHeader($k, $v);
        }
        if ($jsonBody !== null) {
            $encoded = json_encode($jsonBody, JSON_THROW_ON_ERROR);
            $stream = (new StreamFactory())->createStream($encoded);
            $req = $req->withHeader('Content-Type', 'application/json')->withBody($stream);
        }
        return $app->handle($req);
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

    private function setEnvVar(string $key, string $value): void
    {
        putenv($key . '=' . $value);
        $_ENV[$key] = $value;
        $_SERVER[$key] = $value;
    }

    private function unsetEnvVar(string $key): void
    {
        putenv($key);
        unset($_ENV[$key], $_SERVER[$key]);
    }
}
