<?php

declare(strict_types=1);

namespace Aya\Database;

use dbconnect;
use PDO;

require_once dirname(__DIR__, 2) . '/app/api/dbconnect.php';

final class ConnectionProvider
{
    public function __construct(
        private ?PDO $overridePdo = null
    ) {
    }

    public function pdo(): PDO
    {
        if ($this->overridePdo instanceof PDO) {
            return $this->overridePdo;
        }
        return (new dbconnect())->pdoConnect();
    }
}
