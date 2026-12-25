<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Exception\ValidationException;
use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Security\AuthContextService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;

final class ContextController
{
    public function __construct(
        private readonly AuthContextService $authService
    ) {
    }

    public function switchContext(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);

        $schoolId = $this->parseOptionalPositiveInt($body, 'school_id');
        $studentId = $this->parseOptionalPositiveInt($body, 'student_id');

        $role = null;
        if (array_key_exists('role', $body) && $body['role'] !== null) {
            if (!is_string($body['role'])) {
                throw new ValidationException(['role' => 'role must be a string']);
            }
            $role = trim($body['role']);
        }

        $subRole = null;
        if (array_key_exists('sub_role', $body) && $body['sub_role'] !== null) {
            if (!is_string($body['sub_role'])) {
                throw new ValidationException(['sub_role' => 'sub_role must be a string']);
            }
            $subRole = trim($body['sub_role']);
        }

        $result = $this->authService->switchContext($session, $schoolId, $role, $studentId, $subRole);
        return JsonResponse::ok($response, $result);
    }

    /**
     * @param array<string, mixed> $body
     */
    private function parseOptionalPositiveInt(array $body, string $key): ?int
    {
        if (!array_key_exists($key, $body) || $body[$key] === null) {
            return null;
        }
        $val = $body[$key];
        if (is_int($val) && $val > 0) {
            return $val;
        }
        if (is_string($val) && ctype_digit($val) && (int) $val > 0) {
            return (int) $val;
        }
        throw new ValidationException([$key => "{$key} must be a positive integer"]);
    }
}
