<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Exception\ValidationException;
use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Security\AuthContextService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;

final class AuthController
{
    public function __construct(
        private readonly AuthContextService $authService
    ) {
    }

    public function login(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $body = RequestHelper::jsonBody($request);
        $identifier = is_string($body['identifier'] ?? null) ? $body['identifier'] : '';
        $password = is_string($body['password'] ?? null) ? $body['password'] : '';

        $result = $this->authService->login($identifier, $password, $this->resolveClientIp($request));
        return JsonResponse::ok($response, $result);
    }

    public function createPairing(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $purpose = array_key_exists('purpose', $body)
            ? (is_string($body['purpose']) ? $body['purpose'] : '')
            : 'self_device';

        $targetPrimeId = null;
        if (array_key_exists('target_prime_id', $body) && $body['target_prime_id'] !== null) {
            $rawPrime = $body['target_prime_id'];
            if (is_int($rawPrime)) {
                $targetPrimeId = $rawPrime;
            } elseif (is_string($rawPrime) && ctype_digit(trim($rawPrime))) {
                $targetPrimeId = (int) trim($rawPrime);
            } else {
                throw new ValidationException(['target_prime_id' => 'target_prime_id must be a positive integer']);
            }
        }

        $result = $this->authService->createPairingToken($session, $purpose, $targetPrimeId);
        return JsonResponse::ok($response, $result, 201);
    }

    public function exchangePairing(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $body = RequestHelper::jsonBody($request);
        $pairingToken = is_string($body['pairing_token'] ?? null) ? $body['pairing_token'] : '';

        $result = $this->authService->exchangePairingToken($pairingToken, $this->resolveClientIp($request));
        return JsonResponse::ok($response, $result);
    }

    /**
     * @param array<string, string> $args
     */
    public function revokePairing(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $pairingId = RequestHelper::requirePositiveIntArg($args, 'pairing_id');

        $result = $this->authService->revokePairingToken($session, $pairingId);
        return JsonResponse::ok($response, $result);
    }

    private function resolveClientIp(ServerRequestInterface $request): ?string
    {
        $clientIp = trim($request->getHeaderLine('CF-Connecting-IP'));
        if ($clientIp === '') {
            $forwarded = trim($request->getHeaderLine('X-Forwarded-For'));
            $clientIp = $forwarded !== '' ? trim(explode(',', $forwarded)[0]) : '';
        }
        if ($clientIp === '') {
            $serverParams = $request->getServerParams();
            $remote = $serverParams['REMOTE_ADDR'] ?? null;
            $clientIp = is_string($remote) ? trim($remote) : '';
        }
        return $clientIp !== '' ? $clientIp : null;
    }

    public function oidc(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $body = RequestHelper::jsonBody($request);
        $idToken = is_string($body['id_token'] ?? null) ? $body['id_token'] : '';

        $result = $this->authService->loginOidc($idToken);
        return JsonResponse::ok($response, $result);
    }

    public function register(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $body = RequestHelper::jsonBody($request);
        $result = $this->authService->register($body);
        return JsonResponse::ok($response, $result, 201);
    }

    public function verifyOtp(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $body = RequestHelper::jsonBody($request);
        $result = $this->authService->verifyOtp($body);
        return JsonResponse::ok($response, $result);
    }

    public function resendOtp(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $body = RequestHelper::jsonBody($request);
        $result = $this->authService->resendOtp($body);
        return JsonResponse::ok($response, $result);
    }

    public function completeRegistration(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $body = RequestHelper::jsonBody($request);
        $result = $this->authService->completeRegistration($body);
        return JsonResponse::ok($response, $result);
    }

    public function listRegistrations(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $stage = RequestHelper::optionalStringQuery($request, 'stage');
        $schoolId = RequestHelper::optionalPositiveIntQuery($request, 'school_id');

        $result = $this->authService->listRegistrations($session, $stage, $schoolId);
        return JsonResponse::ok($response, $result);
    }

    /**
     * @param array<string, string> $args
     */
    public function decideRegistration(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $registrationId = RequestHelper::requirePositiveIntArg($args, 'registration_id');
        $body = RequestHelper::jsonBody($request);

        $result = $this->authService->decideRegistration($session, $registrationId, $body);
        return JsonResponse::ok($response, $result);
    }

    public function logout(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $this->authService->logout($session->sessionId);

        return JsonResponse::ok($response, ['logged_out' => true]);
    }

    public function me(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $memberships = $this->authService->getMemberships($session->userId);

        $linkedChildren = [];
        if ($session->activeSchoolId !== null && $session->activePrimeId !== null) {
            if ($session->activeRole === 'guardian') {
                $linkedChildren = $this->authService->getLinkedChildren($session->activePrimeId, $session->activeSchoolId);
            } elseif ($session->activeRole === 'junior_kids') {
                $linkedChildren = $this->authService->getStudentSelfWithGuardians($session->activePrimeId, $session->activeSchoolId);
            }
        }

        return JsonResponse::ok($response, [
            'user' => $session->toUserSummary(),
            'active_context' => $session->toActiveContext(),
            'memberships' => $memberships,
            'linked_children' => $linkedChildren,
        ]);
    }
}
