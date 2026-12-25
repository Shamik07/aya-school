<?php

declare(strict_types=1);

use Aya\Exception\DatabaseUnavailableException;

/**
 * Environment-driven MySQL connection helper with request-scoped singleton pooling
 * so multiple DAO/service classes constructed within a single HTTP request share 1 DB connection.
 * Fails closed when required environment variables are missing, TLS config is invalid, or DB is unreachable.
 */
class dbconnect
{
    private const VALID_SSL_MODES = [
        'disabled',
        'preferred',
        'required',
        'verify_ca',
        'verify_identity',
    ];

    private static ?mysqli $sharedMysqli = null;
    private static ?PDO $sharedPdo = null;
    private ?mysqli $con = null;

    public function __construct()
    {
    }

    public function connect(): mysqli
    {
        if (self::$sharedMysqli instanceof mysqli) {
            $this->con = self::$sharedMysqli;
            return $this->con;
        }

        [$host, $port, $db, $user, $pass] = $this->requireDbConfig();
        $ssl = $this->buildMysqliSslConfig();

        mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);
        try {
            if (!$ssl['enabled']) {
                $conn = new mysqli($host, $user, $pass, $db, $port);
            } else {
                $conn = mysqli_init();
                if (!$conn instanceof mysqli) {
                    throw new RuntimeException('mysqli_init failed');
                }
                $conn->options(MYSQLI_OPT_SSL_VERIFY_SERVER_CERT, $ssl['verifyCert'] ? 1 : 0);
                $conn->ssl_set(null, null, $ssl['ca'], null, null);
                if (!$conn->real_connect($host, $user, $pass, $db, $port, null, $ssl['flags'])) {
                    throw new RuntimeException('mysqli real_connect failed');
                }
            }
            $conn->set_charset('utf8mb4');
            self::$sharedMysqli = $conn;
            $this->con = $conn;
            return $conn;
        } catch (Throwable $e) {
            error_log('Database connection unavailable (mysqli)');
            throw new DatabaseUnavailableException($e);
        }
    }

    public function pdoConnect(): PDO
    {
        if (self::$sharedPdo instanceof PDO) {
            return self::$sharedPdo;
        }

        [$host, $port, $db, $user, $pass] = $this->requireDbConfig();
        $options = $this->buildPdoOptions();

        try {
            $dsn = sprintf('mysql:dbname=%s;host=%s;port=%d;charset=utf8mb4', $db, $host, $port);
            $pdo = new PDO($dsn, $user, $pass, $options);
            self::$sharedPdo = $pdo;
            return $pdo;
        } catch (Throwable $e) {
            error_log('Database connection unavailable (PDO)');
            throw new DatabaseUnavailableException($e);
        }
    }

    /**
     * @return array{mode: string, ca: string, enabled: bool, verifyCert: bool}
     */
    public function resolveSslConfig(): array
    {
        $rawMode = $this->readOptionalEnv('AYA_DB_SSL_MODE');
        $mode = $rawMode === '' ? 'disabled' : strtolower($rawMode);
        if (!in_array($mode, self::VALID_SSL_MODES, true)) {
            error_log('Invalid database SSL mode configured');
            throw new DatabaseUnavailableException();
        }

        $sslCa = $this->readOptionalEnv('AYA_DB_SSL_CA');
        if ($sslCa !== '' && (!is_file($sslCa) || !is_readable($sslCa))) {
            error_log('Configured database SSL CA file is missing or unreadable');
            throw new DatabaseUnavailableException();
        }

        $verifyCert = in_array($mode, ['verify_ca', 'verify_identity'], true);
        if ($verifyCert && $sslCa === '') {
            error_log('Database SSL CA file is required for verify_ca and verify_identity modes');
            throw new DatabaseUnavailableException();
        }

        $enabled = $mode !== 'disabled' || $sslCa !== '';

        return [
            'mode' => $mode,
            'ca' => $sslCa,
            'enabled' => $enabled,
            'verifyCert' => $verifyCert,
        ];
    }

    /**
     * @return array<int, mixed>
     */
    public function buildPdoOptions(): array
    {
        $options = [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_EMULATE_PREPARES => false,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        ];

        $ssl = $this->resolveSslConfig();
        if (!$ssl['enabled']) {
            return $options;
        }

        $options[PDO::MYSQL_ATTR_SSL_VERIFY_SERVER_CERT] = $ssl['verifyCert'];
        if ($ssl['ca'] !== '') {
            $options[PDO::MYSQL_ATTR_SSL_CA] = $ssl['ca'];
        } elseif (is_dir('/etc/ssl/certs')) {
            $options[PDO::MYSQL_ATTR_SSL_CAPATH] = '/etc/ssl/certs';
        }

        return $options;
    }

    /**
     * @return array{enabled: bool, verifyCert: bool, ca: ?string, flags: int}
     */
    public function buildMysqliSslConfig(): array
    {
        $ssl = $this->resolveSslConfig();
        if (!$ssl['enabled']) {
            return [
                'enabled' => false,
                'verifyCert' => false,
                'ca' => null,
                'flags' => 0,
            ];
        }

        $flags = MYSQLI_CLIENT_SSL;
        if (!$ssl['verifyCert']) {
            $flags |= MYSQLI_CLIENT_SSL_DONT_VERIFY_SERVER_CERT;
        }

        return [
            'enabled' => true,
            'verifyCert' => $ssl['verifyCert'],
            'ca' => $ssl['ca'] !== '' ? $ssl['ca'] : null,
            'flags' => $flags,
        ];
    }

    public static function reset(): void
    {
        self::$sharedMysqli = null;
        self::$sharedPdo = null;
    }

    public function isSlaveCall(): int
    {
        return 0;
    }

    /**
     * @return array{0: string, 1: int, 2: string, 3: string, 4: string}
     */
    private function requireDbConfig(): array
    {
        $host = $this->readRequiredEnv('AYA_DB_HOST');
        $db = $this->readRequiredEnv('AYA_DB_NAME');
        $user = $this->readRequiredEnv('AYA_DB_USER');
        $pass = $this->readRequiredEnv('AYA_DB_PASS');
        $portRaw = $_ENV['AYA_DB_PORT'] ?? $_SERVER['AYA_DB_PORT'] ?? getenv('AYA_DB_PORT');
        $port = is_string($portRaw) && ctype_digit(trim($portRaw)) ? (int) trim($portRaw) : 3306;

        return [$host, $port, $db, $user, $pass];
    }

    private function readRequiredEnv(string $name): string
    {
        $val = $_ENV[$name] ?? $_SERVER[$name] ?? getenv($name);
        if (!is_string($val) || trim($val) === '') {
            throw new DatabaseUnavailableException();
        }
        return trim($val);
    }

    private function readOptionalEnv(string $name): string
    {
        $val = $_ENV[$name] ?? $_SERVER[$name] ?? getenv($name);
        if (!is_string($val)) {
            return '';
        }
        return trim($val);
    }
}
