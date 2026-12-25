<?php

declare(strict_types=1);

namespace Aya\Tests;

use Aya\Exception\DatabaseUnavailableException;
use dbconnect;
use PDO;
use PHPUnit\Framework\TestCase;

require_once dirname(__DIR__) . '/app/api/dbconnect.php';

final class DbConnectSslTest extends TestCase
{
    private const ENV_KEYS = [
        'AYA_DB_HOST',
        'AYA_DB_PORT',
        'AYA_DB_NAME',
        'AYA_DB_USER',
        'AYA_DB_PASS',
        'AYA_DB_SSL_MODE',
        'AYA_DB_SSL_CA',
    ];

    /** @var array<string, mixed> */
    private array $prevEnv = [];

    /** @var array<string, mixed> */
    private array $prevServer = [];

    /** @var array<string, string|false> */
    private array $prevGetenv = [];

    /** @var list<string> */
    private array $tempFiles = [];

    protected function setUp(): void
    {
        parent::setUp();
        foreach (self::ENV_KEYS as $key) {
            if (array_key_exists($key, $_ENV)) {
                $this->prevEnv[$key] = $_ENV[$key];
            }
            if (array_key_exists($key, $_SERVER)) {
                $this->prevServer[$key] = $_SERVER[$key];
            }
            $this->prevGetenv[$key] = getenv($key);
        }
        $this->clearSslEnv();
        dbconnect::reset();
    }

    protected function tearDown(): void
    {
        dbconnect::reset();
        foreach (self::ENV_KEYS as $key) {
            if (array_key_exists($key, $this->prevEnv)) {
                $_ENV[$key] = $this->prevEnv[$key];
            } else {
                unset($_ENV[$key]);
            }

            if (array_key_exists($key, $this->prevServer)) {
                $_SERVER[$key] = $this->prevServer[$key];
            } else {
                unset($_SERVER[$key]);
            }

            $prev = $this->prevGetenv[$key] ?? false;
            if (is_string($prev)) {
                putenv($key . '=' . $prev);
            } else {
                putenv($key);
            }
        }
        foreach ($this->tempFiles as $path) {
            if (is_file($path)) {
                @chmod($path, 0600);
                @unlink($path);
            }
        }
        $this->tempFiles = [];
        parent::tearDown();
    }

    public function testDefaultsToDisabledWhenSslEnvUnsetOrEmpty(): void
    {
        $db = new dbconnect();
        $resolved = $db->resolveSslConfig();
        $this->assertSame('disabled', $resolved['mode']);
        $this->assertSame('', $resolved['ca']);
        $this->assertFalse($resolved['enabled']);
        $this->assertFalse($resolved['verifyCert']);

        $mysqli = $db->buildMysqliSslConfig();
        $this->assertFalse($mysqli['enabled']);
        $this->assertFalse($mysqli['verifyCert']);
        $this->assertNull($mysqli['ca']);
        $this->assertSame(0, $mysqli['flags']);

        $pdo = $db->buildPdoOptions();
        $this->assertArrayNotHasKey(PDO::MYSQL_ATTR_SSL_VERIFY_SERVER_CERT, $pdo);
        $this->assertArrayNotHasKey(PDO::MYSQL_ATTR_SSL_CA, $pdo);
        $this->assertArrayNotHasKey(PDO::MYSQL_ATTR_SSL_CAPATH, $pdo);
        $this->assertArrayNotHasKey(PDO::MYSQL_ATTR_SSL_CIPHER, $pdo);

        $_ENV['AYA_DB_SSL_MODE'] = '   ';
        $_ENV['AYA_DB_SSL_CA'] = '  ';
        $resolvedWhitespace = $db->resolveSslConfig();
        $this->assertSame('disabled', $resolvedWhitespace['mode']);
        $this->assertFalse($resolvedWhitespace['enabled']);
    }

    public function testModeParsingIsCaseInsensitiveAndTrimmed(): void
    {
        $caPath = $this->createTempCaFile();
        $db = new dbconnect();

        $_ENV['AYA_DB_SSL_MODE'] = '  DISABLED ';
        $this->assertSame('disabled', $db->resolveSslConfig()['mode']);
        $this->assertFalse($db->resolveSslConfig()['enabled']);

        $_ENV['AYA_DB_SSL_MODE'] = '  Preferred ';
        $preferred = $db->resolveSslConfig();
        $this->assertSame('preferred', $preferred['mode']);
        $this->assertTrue($preferred['enabled']);
        $this->assertFalse($preferred['verifyCert']);

        $_ENV['AYA_DB_SSL_MODE'] = 'REQUIRED';
        $required = $db->resolveSslConfig();
        $this->assertSame('required', $required['mode']);
        $this->assertTrue($required['enabled']);
        $this->assertFalse($required['verifyCert']);

        $_ENV['AYA_DB_SSL_CA'] = '  ' . $caPath . '  ';
        $_ENV['AYA_DB_SSL_MODE'] = 'Verify_CA';
        $verifyCa = $db->resolveSslConfig();
        $this->assertSame('verify_ca', $verifyCa['mode']);
        $this->assertSame($caPath, $verifyCa['ca']);
        $this->assertTrue($verifyCa['enabled']);
        $this->assertTrue($verifyCa['verifyCert']);

        $_ENV['AYA_DB_SSL_MODE'] = '  VERIFY_IDENTITY  ';
        $verifyIdentity = $db->resolveSslConfig();
        $this->assertSame('verify_identity', $verifyIdentity['mode']);
        $this->assertTrue($verifyIdentity['enabled']);
        $this->assertTrue($verifyIdentity['verifyCert']);
    }

    public function testReadsSslConfigFromServerAndProcessEnvFallbacks(): void
    {
        $caPath = $this->createTempCaFile();
        $db = new dbconnect();

        $_SERVER['AYA_DB_SSL_MODE'] = 'required';
        $_SERVER['AYA_DB_SSL_CA'] = $caPath;
        $fromServer = $db->resolveSslConfig();
        $this->assertSame('required', $fromServer['mode']);
        $this->assertSame($caPath, $fromServer['ca']);

        unset($_SERVER['AYA_DB_SSL_MODE'], $_SERVER['AYA_DB_SSL_CA']);
        putenv('AYA_DB_SSL_MODE=verify_ca');
        putenv('AYA_DB_SSL_CA=' . $caPath);
        $fromGetenv = $db->resolveSslConfig();
        $this->assertSame('verify_ca', $fromGetenv['mode']);
        $this->assertSame($caPath, $fromGetenv['ca']);
        $this->assertTrue($fromGetenv['verifyCert']);
    }

    public function testUnknownSslModeFailsClosedForBothDrivers(): void
    {
        $this->setDummyDbEnv();
        $_ENV['AYA_DB_SSL_MODE'] = 'require';
        $db = new dbconnect();

        $caught = 0;
        foreach ([
            fn () => $db->resolveSslConfig(),
            fn () => $db->connect(),
            fn () => $db->pdoConnect(),
        ] as $call) {
            try {
                $call();
            } catch (DatabaseUnavailableException) {
                $caught++;
            }
        }
        $this->assertSame(3, $caught);
    }

    public function testVerifyModesWithoutCaFileFailClosed(): void
    {
        $this->setDummyDbEnv();
        $db = new dbconnect();

        foreach (['verify_ca', 'verify_identity'] as $mode) {
            $_ENV['AYA_DB_SSL_MODE'] = $mode;
            unset($_ENV['AYA_DB_SSL_CA'], $_SERVER['AYA_DB_SSL_CA']);
            putenv('AYA_DB_SSL_CA');

            $caught = 0;
            foreach ([
                fn () => $db->resolveSslConfig(),
                fn () => $db->connect(),
                fn () => $db->pdoConnect(),
            ] as $call) {
                try {
                    $call();
                } catch (DatabaseUnavailableException) {
                    $caught++;
                }
            }
            $this->assertSame(3, $caught, "Expected mode {$mode} without CA to fail closed on all paths");
        }
    }

    public function testMissingOrDirectoryCaFileFailsClosed(): void
    {
        $this->setDummyDbEnv();
        $db = new dbconnect();
        $caught = 0;

        $_ENV['AYA_DB_SSL_MODE'] = 'preferred';
        $_ENV['AYA_DB_SSL_CA'] = sys_get_temp_dir() . '/aya-missing-ca-' . bin2hex(random_bytes(6)) . '.pem';
        try {
            $db->resolveSslConfig();
        } catch (DatabaseUnavailableException) {
            $caught++;
        }

        $_ENV['AYA_DB_SSL_MODE'] = 'verify_ca';
        $_ENV['AYA_DB_SSL_CA'] = sys_get_temp_dir();
        try {
            $db->pdoConnect();
        } catch (DatabaseUnavailableException) {
            $caught++;
        }

        $this->assertSame(2, $caught);

        $unreadablePath = $this->createTempCaFile();
        @chmod($unreadablePath, 0000);
        clearstatcache(true, $unreadablePath);
        if (!is_readable($unreadablePath)) {
            $_ENV['AYA_DB_SSL_CA'] = $unreadablePath;
            $unreadableCaught = false;
            try {
                $db->connect();
            } catch (DatabaseUnavailableException) {
                $unreadableCaught = true;
            }
            $this->assertTrue($unreadableCaught);
        }
    }

    public function testPreferredAndRequiredOptionsWithoutCa(): void
    {
        $db = new dbconnect();

        foreach (['preferred', 'required'] as $mode) {
            $_ENV['AYA_DB_SSL_MODE'] = $mode;
            unset($_ENV['AYA_DB_SSL_CA'], $_SERVER['AYA_DB_SSL_CA']);
            putenv('AYA_DB_SSL_CA');

            $mysqli = $db->buildMysqliSslConfig();
            $this->assertTrue($mysqli['enabled']);
            $this->assertFalse($mysqli['verifyCert']);
            $this->assertNull($mysqli['ca']);
            $this->assertSame(
                MYSQLI_CLIENT_SSL | MYSQLI_CLIENT_SSL_DONT_VERIFY_SERVER_CERT,
                $mysqli['flags']
            );

            $pdo = $db->buildPdoOptions();
            $this->assertSame(PDO::ERRMODE_EXCEPTION, $pdo[PDO::ATTR_ERRMODE]);
            $this->assertFalse($pdo[PDO::ATTR_EMULATE_PREPARES]);
            $this->assertSame(PDO::FETCH_ASSOC, $pdo[PDO::ATTR_DEFAULT_FETCH_MODE]);
            $this->assertFalse($pdo[PDO::MYSQL_ATTR_SSL_VERIFY_SERVER_CERT]);
            $this->assertArrayNotHasKey(PDO::MYSQL_ATTR_SSL_CA, $pdo);
            $this->assertArrayNotHasKey(PDO::MYSQL_ATTR_SSL_CIPHER, $pdo);
            if (is_dir('/etc/ssl/certs')) {
                $this->assertSame('/etc/ssl/certs', $pdo[PDO::MYSQL_ATTR_SSL_CAPATH]);
            }
        }
    }

    public function testVerifyCaAndVerifyIdentityOptionsWithCa(): void
    {
        $caPath = $this->createTempCaFile();
        $db = new dbconnect();

        foreach (['verify_ca', 'verify_identity'] as $mode) {
            $_ENV['AYA_DB_SSL_MODE'] = $mode;
            $_ENV['AYA_DB_SSL_CA'] = $caPath;

            $mysqli = $db->buildMysqliSslConfig();
            $this->assertTrue($mysqli['enabled']);
            $this->assertTrue($mysqli['verifyCert']);
            $this->assertSame($caPath, $mysqli['ca']);
            $this->assertSame(MYSQLI_CLIENT_SSL, $mysqli['flags']);
            $this->assertSame(0, $mysqli['flags'] & MYSQLI_CLIENT_SSL_DONT_VERIFY_SERVER_CERT);

            $pdo = $db->buildPdoOptions();
            $this->assertTrue($pdo[PDO::MYSQL_ATTR_SSL_VERIFY_SERVER_CERT]);
            $this->assertSame($caPath, $pdo[PDO::MYSQL_ATTR_SSL_CA]);
            $this->assertArrayNotHasKey(PDO::MYSQL_ATTR_SSL_CAPATH, $pdo);
            $this->assertArrayNotHasKey(PDO::MYSQL_ATTR_SSL_CIPHER, $pdo);
        }
    }

    public function testCaWithDisabledModeEnablesSslWithoutCertVerification(): void
    {
        $caPath = $this->createTempCaFile();
        $_ENV['AYA_DB_SSL_MODE'] = 'disabled';
        $_ENV['AYA_DB_SSL_CA'] = $caPath;
        $db = new dbconnect();

        $resolved = $db->resolveSslConfig();
        $this->assertTrue($resolved['enabled']);
        $this->assertFalse($resolved['verifyCert']);
        $this->assertSame($caPath, $resolved['ca']);

        $mysqli = $db->buildMysqliSslConfig();
        $this->assertTrue($mysqli['enabled']);
        $this->assertFalse($mysqli['verifyCert']);
        $this->assertSame($caPath, $mysqli['ca']);
        $this->assertSame(MYSQLI_CLIENT_SSL | MYSQLI_CLIENT_SSL_DONT_VERIFY_SERVER_CERT, $mysqli['flags']);

        $pdo = $db->buildPdoOptions();
        $this->assertFalse($pdo[PDO::MYSQL_ATTR_SSL_VERIFY_SERVER_CERT]);
        $this->assertSame($caPath, $pdo[PDO::MYSQL_ATTR_SSL_CA]);
    }

    public function testConnectionFailureWithSslDoesNotLeakPassword(): void
    {
        $secret = 'SuperSecretRdsPassword!2026';
        $_ENV['AYA_DB_HOST'] = '127.0.0.1';
        $_ENV['AYA_DB_PORT'] = '33999';
        $_ENV['AYA_DB_NAME'] = 'aya_test';
        $_ENV['AYA_DB_USER'] = 'aya_user';
        $_ENV['AYA_DB_PASS'] = $secret;
        $_ENV['AYA_DB_SSL_MODE'] = 'required';

        $db = new dbconnect();

        try {
            $db->connect();
            $this->fail('Expected mysqli connect() to throw DatabaseUnavailableException on closed port');
        } catch (DatabaseUnavailableException $e) {
            $this->assertSame('Database service unavailable', $e->getMessage());
            $this->assertStringNotContainsString($secret, $e->getMessage());
        }

        try {
            $db->pdoConnect();
            $this->fail('Expected pdoConnect() to throw DatabaseUnavailableException on closed port');
        } catch (DatabaseUnavailableException $e) {
            $this->assertSame('Database service unavailable', $e->getMessage());
            $this->assertStringNotContainsString($secret, $e->getMessage());
        }
    }

    private function clearSslEnv(): void
    {
        foreach (['AYA_DB_SSL_MODE', 'AYA_DB_SSL_CA'] as $key) {
            unset($_ENV[$key], $_SERVER[$key]);
            putenv($key);
        }
    }

    private function setDummyDbEnv(): void
    {
        $_ENV['AYA_DB_HOST'] = '127.0.0.1';
        $_ENV['AYA_DB_PORT'] = '33999';
        $_ENV['AYA_DB_NAME'] = 'aya_test';
        $_ENV['AYA_DB_USER'] = 'aya_user';
        $_ENV['AYA_DB_PASS'] = 'dummy_pass';
    }

    private function createTempCaFile(): string
    {
        $path = sys_get_temp_dir() . '/aya-test-ca-' . bin2hex(random_bytes(6)) . '.pem';
        $ok = file_put_contents($path, "-----BEGIN CERTIFICATE-----\nTEST\n-----END CERTIFICATE-----\n");
        $this->assertNotFalse($ok);
        $this->tempFiles[] = $path;
        return $path;
    }
}
