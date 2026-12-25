<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Security\AuthenticatedSession;
use Aya\Config\AppConfig;
use Aya\Exception\ConflictException;
use Aya\Exception\ForbiddenException;
use Aya\Exception\NotFoundException;
use Aya\Exception\ServiceUnavailableException;
use Aya\Exception\UnauthorizedException;
use Aya\Exception\ValidationException;
use Aya\Payment\GatewayCheckoutRequest;
use Aya\Payment\GatewayWebhookEvent;
use Aya\Payment\PaymentGatewayRegistry;
use Aya\Security\SecretBox;
use DateTimeImmutable;
use DateTimeZone;
use PDO;
use Throwable;

/**
 * Per-school BYO Bharatiya Payment Gateway Service:
 * - AES-256-GCM AAD-bound credential storage with multi-profile draining
 * - 9 Bharatiya PG adapters + S2S status sync (5s atomic cooldown)
 * - Hardened single-use form-POST redirect bridge
 * - Signed zero-login `/p/{token}` WhatsApp parent checkout page
 * - T+1/T+2 lump-sum settlement matcher & Tally/CA CSV export
 */
final class PaymentGatewayService
{
    private const HKDF_INFO = 'aya-tenant-payment-gateway-v1';
    private const MAX_WEBHOOK_BYTES = 131072; // 128 KiB
    private const TEST_COOLDOWN_SECONDS = 10;

    private readonly PaymentGatewayRegistry $registry;

    public function __construct(
        private readonly PDO $pdo,
        private readonly AppConfig $config,
        private readonly Stage3FinancePayrollService $financeService,
        ?PaymentGatewayRegistry $registry = null
    ) {
        $this->registry = $registry ?? new PaymentGatewayRegistry();
    }

    /**
     * @return array<string, mixed>
     */
    public function listProviders(): array
    {
        return [
            'providers' => $this->registry->listProviders(),
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getGatewayConfig(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $role = $session->requireRole();
        $isAdmin = $session->isAdminOrPrincipal() || $role === 'super_admin';

        $row = $this->loadActiveGatewayRow($schoolId);
        $publicCheck = $this->evaluatePublicBaseUrl($row['environment'] ?? 'production');

        if ($row === null) {
            return [
                'school_id' => $schoolId,
                'configured' => false,
                'is_active' => false,
                'provider' => 'none',
                'provider_label' => 'Direct School UPI Only',
                'environment' => 'sandbox',
                'connection_status' => 'unconfigured',
                'public_url_ready' => $publicCheck['ready'],
                'public_url_warning' => $publicCheck['warning'],
                'webhook_url' => null,
                'return_url' => null,
                'masked_credentials' => [],
                'last_tested_at' => null,
                'last_error' => null,
                'can_parent_pay_online' => false,
                'can_admin_test_online' => false,
            ];
        }

        $provider = (string) $row['provider'];
        $environment = (string) $row['environment'];
        $isActive = ((int) $row['is_active']) === 1;
        $adapter = $this->registry->has($provider) ? $this->registry->get($provider) : null;
        $meta = $adapter?->metadata() ?? [];

        $masked = [];
        if ($isAdmin) {
            $creds = $this->decryptRowCredentials($row);
            $masked = $this->maskCredentials($creds, is_array($meta['fields'] ?? null) ? $meta['fields'] : []);
        }

        $envPublicCheck = $this->evaluatePublicBaseUrl($environment);
        $base = rtrim($this->config->publicBaseUrl, '/');
        $webhookUrl = $base !== ''
            ? "{$base}/api/v1/webhooks/payments/{$provider}/{$schoolId}/{$environment}"
            : null;
        $returnUrl = $base !== ''
            ? "{$base}/api/v1/payments/return/{$provider}/{$schoolId}/{$environment}"
            : null;

        return [
            'school_id' => $schoolId,
            'gateway_config_id' => (int) $row['gateway_config_id'],
            'configured' => true,
            'is_active' => $isActive,
            'provider' => $provider,
            'provider_label' => (string) ($meta['label'] ?? ucfirst($provider)),
            'environment' => $environment,
            'display_label' => $row['display_label'] !== null ? (string) $row['display_label'] : null,
            'connection_status' => (string) $row['connection_status'],
            'public_url_ready' => $envPublicCheck['ready'],
            'public_url_warning' => $envPublicCheck['warning'],
            'webhook_url' => $webhookUrl,
            'return_url' => $returnUrl,
            'requires_dashboard_webhook_url' => (bool) ($meta['requires_dashboard_webhook_url'] ?? true),
            'requires_dashboard_return_url' => (bool) ($meta['requires_dashboard_return_url'] ?? false),
            'supports_whatsapp_direct_link' => (bool) ($meta['supports_whatsapp_direct_link'] ?? false),
            'masked_credentials' => $masked,
            'last_tested_at' => $row['last_tested_at'] !== null ? (string) $row['last_tested_at'] : null,
            'last_error' => $row['last_error'] !== null ? (string) $row['last_error'] : null,
            // Sandbox NEVER leaks to parents/students.
            'can_parent_pay_online' => $isActive && $environment === 'production' && $envPublicCheck['ready'],
            'can_admin_test_online' => $isActive && $isAdmin,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateGatewayConfig(AuthenticatedSession $session, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $this->requireAdminRole($session);
        $primeId = $session->requirePrimeId();

        $provider = strtolower(trim((string) ($body['provider'] ?? 'none')));
        $environment = strtolower(trim((string) ($body['environment'] ?? 'sandbox')));
        $isActive = (bool) ($body['is_active'] ?? true);
        $displayLabel = isset($body['display_label']) && is_string($body['display_label']) && trim($body['display_label']) !== ''
            ? substr(trim($body['display_label']), 0, 160)
            : null;

        if (!in_array($environment, ['sandbox', 'production'], true)) {
            throw new ValidationException(['environment' => 'environment must be sandbox or production']);
        }

        // Disable all active gateways (Direct UPI Only mode) while keeping existing rows in draining status.
        if ($provider === 'none' || $provider === '') {
            $stmt = $this->pdo->prepare(
                'UPDATE aya_school_payment_gateways
                 SET is_active = 0,
                     connection_status = IF(connection_status = "unconfigured", "unconfigured", "draining"),
                     updated_by_prime_id = :pid,
                     updated_at = NOW(6)
                 WHERE school_id = :sid AND is_active = 1'
            );
            $stmt->execute([':sid' => $schoolId, ':pid' => $primeId]);
            return $this->getGatewayConfig($session);
        }

        $adapter = $this->registry->get($provider);
        $publicCheck = $this->evaluatePublicBaseUrl($environment);
        if ($isActive && $environment === 'production' && !$publicCheck['ready']) {
            throw new ValidationException([
                'environment' => $publicCheck['warning'] ?? 'HTTPS AYA_PUBLIC_BASE_URL is required before enabling Live Mode',
            ]);
        }

        $inputCreds = is_array($body['credentials'] ?? null) ? $body['credentials'] : [];
        $existingActive = $this->loadActiveGatewayRow($schoolId);
        $existingSame = $this->loadLatestGatewayRowFor($schoolId, $provider, $environment);

        // Merge blank secret fields with existing decrypted credentials for the same (provider, environment).
        $mergedInput = $inputCreds;
        $credentialsChanged = true;
        if ($existingSame !== null) {
            $priorCreds = $this->decryptRowCredentials($existingSame);
            foreach ($priorCreds as $k => $v) {
                $supplied = isset($mergedInput[$k]) && is_scalar($mergedInput[$k]) ? trim((string) $mergedInput[$k]) : '';
                if ($supplied === '') {
                    $mergedInput[$k] = $v;
                }
            }
            $validated = $adapter->validateCredentials($mergedInput);
            $credentialsChanged = ($validated !== $priorCreds);
        } else {
            $validated = $adapter->validateCredentials($mergedInput);
        }

        $aad = $this->buildAad($schoolId, $provider, $environment);
        $box = $this->secretBox();
        $enc = $box->encrypt(json_encode($validated, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), $aad);

        $this->pdo->beginTransaction();
        try {
            if ($isActive) {
                // Move any previously active config into draining so in-flight webhooks still verify cleanly.
                $drainStmt = $this->pdo->prepare(
                    'UPDATE aya_school_payment_gateways
                     SET is_active = 0,
                         connection_status = IF(connection_status = "unconfigured", "unconfigured", "draining"),
                         updated_by_prime_id = :pid,
                         updated_at = NOW(6)
                     WHERE school_id = :sid AND is_active = 1'
                );
                $drainStmt->execute([':sid' => $schoolId, ':pid' => $primeId]);
            }

            if ($existingSame !== null && !$credentialsChanged && $existingActive !== null && (int) $existingActive['gateway_config_id'] === (int) $existingSame['gateway_config_id']) {
                // Only metadata/active flag toggled with identical credentials -> update in place.
                $upd = $this->pdo->prepare(
                    'UPDATE aya_school_payment_gateways
                     SET is_active = :active,
                         display_label = :label,
                         updated_by_prime_id = :pid,
                         updated_at = NOW(6)
                     WHERE gateway_config_id = :cid'
                );
                $upd->bindValue(':active', $isActive ? 1 : 0, PDO::PARAM_INT);
                $upd->bindValue(':label', $displayLabel, $displayLabel === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $upd->bindValue(':pid', $primeId, PDO::PARAM_INT);
                $upd->bindValue(':cid', (int) $existingSame['gateway_config_id'], PDO::PARAM_INT);
                $upd->execute();
            } else {
                // Insert a new config row (preserves old key rows in draining status for key rotation safety).
                $ins = $this->pdo->prepare(
                    'INSERT INTO aya_school_payment_gateways
                        (school_id, provider, environment, is_active, display_label,
                         credentials_encrypted, credentials_iv, credentials_tag,
                         connection_status, updated_by_prime_id, created_at, updated_at)
                     VALUES
                        (:sid, :prov, :env, :active, :label, :ct, :iv, :tag, "configured", :pid, NOW(6), NOW(6))'
                );
                $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
                $ins->bindValue(':prov', $provider, PDO::PARAM_STR);
                $ins->bindValue(':env', $environment, PDO::PARAM_STR);
                $ins->bindValue(':active', $isActive ? 1 : 0, PDO::PARAM_INT);
                $ins->bindValue(':label', $displayLabel, $displayLabel === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $ins->bindValue(':ct', $enc['ciphertext'], PDO::PARAM_STR);
                $ins->bindValue(':iv', $enc['iv'], PDO::PARAM_STR);
                $ins->bindValue(':tag', $enc['tag'], PDO::PARAM_STR);
                $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
                $ins->execute();
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return $this->getGatewayConfig($session);
    }

    /**
     * @return array<string, mixed>
     */
    public function testGatewayConfig(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $this->requireAdminRole($session);

        $row = $this->loadActiveGatewayRow($schoolId);
        if ($row === null) {
            throw new NotFoundException('No payment gateway is currently configured for this school');
        }

        // Cross-worker PHP-FPM rate limit using DB last_tested_at (zero Redis/memory overhead).
        $cool = $this->pdo->prepare(
            'UPDATE aya_school_payment_gateways
             SET last_tested_at = NOW(6), updated_at = NOW(6)
             WHERE gateway_config_id = :cid
               AND (last_tested_at IS NULL OR last_tested_at < (NOW(6) - INTERVAL ' . self::TEST_COOLDOWN_SECONDS . ' SECOND))'
        );
        $cool->execute([':cid' => (int) $row['gateway_config_id']]);
        if ($cool->rowCount() === 0) {
            throw new ValidationException(['rate_limit' => 'Please wait 10 seconds before testing the gateway connection again.']);
        }

        $provider = (string) $row['provider'];
        $environment = (string) $row['environment'];
        $adapter = $this->registry->get($provider);
        $creds = $this->decryptRowCredentials($row);

        try {
            $result = $adapter->testConnection($creds, $environment);
            $status = $result['ok'] ? 'verified' : 'error';
            $err = $result['ok'] ? null : substr($result['message'], 0, 250);
        } catch (Throwable) {
            $result = [
                'ok' => false,
                'mode' => 'live_api',
                'message' => 'Could not reach ' . ucfirst($provider) . ' servers. Please check network connectivity and keys.',
            ];
            $status = 'error';
            $err = $result['message'];
        }

        $upd = $this->pdo->prepare(
            'UPDATE aya_school_payment_gateways
             SET connection_status = :st, last_tested_at = NOW(6), last_error = :err, updated_at = NOW(6)
             WHERE gateway_config_id = :cid'
        );
        $upd->bindValue(':st', $status, PDO::PARAM_STR);
        $upd->bindValue(':err', $err, $err === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':cid', (int) $row['gateway_config_id'], PDO::PARAM_INT);
        $upd->execute();

        return [
            'ok' => $result['ok'],
            'mode' => $result['mode'],
            'provider' => $provider,
            'environment' => $environment,
            'connection_status' => $status,
            'message' => $result['message'],
        ];
    }

    /**
     * Create or reuse an online gateway checkout session for a student fee bill.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createFeeGatewayCheckout(
        AuthenticatedSession $session,
        int $feeStudentId,
        array $body = []
    ): array {
        $schoolId = $session->requireSchoolId();
        $role = $session->requireRole();
        $primeId = $session->requirePrimeId();
        $isAdmin = $session->isAdminOrPrincipal() || $role === 'super_admin';

        $purpose = strtolower(trim((string) ($body['purpose'] ?? 'checkout')));

        return $this->createFeeGatewayCheckoutInternal(
            schoolId: $schoolId,
            feeStudentId: $feeStudentId,
            actorPrimeId: $primeId,
            allowSandbox: $isAdmin,
            purpose: $purpose,
            sessionForAccessCheck: $session
        );
    }

    /**
     * Single-use CSP-hardened auto-submit HTML redirect bridge for `form_post` gateways.
     *
     * @return array{html: string, csp: string}
     */
    public function renderCheckoutRedirectHtml(string $redirectToken): array
    {
        $token = trim($redirectToken);
        if ($token === '' || !ctype_xdigit($token) || strlen($token) !== 32) {
            throw new NotFoundException('Checkout link is invalid or has expired');
        }

        $this->pdo->beginTransaction();
        try {
            $stmt = $this->pdo->prepare(
                'SELECT order_pk, provider, environment, checkout_form_action, checkout_form_fields_json, status, expires_at
                 FROM aya_payment_gateway_orders
                 WHERE redirect_token = :tok
                 LIMIT 1
                 FOR UPDATE'
            );
            $stmt->execute([':tok' => $token]);
            $row = $stmt->fetch(PDO::FETCH_ASSOC);

            if (!is_array($row) || (string) $row['status'] !== 'created') {
                $this->pdo->rollBack();
                throw new NotFoundException('This checkout link has already been used or expired. Please start payment again.');
            }

            $expiresAt = new DateTimeImmutable((string) $row['expires_at'], new DateTimeZone('UTC'));
            if ($expiresAt <= new DateTimeImmutable('now', new DateTimeZone('UTC'))) {
                $this->pdo->prepare('UPDATE aya_payment_gateway_orders SET status = "expired", checkout_form_fields_json = NULL, updated_at = NOW(6) WHERE order_pk = :pk')
                    ->execute([':pk' => (int) $row['order_pk']]);
                $this->pdo->commit();
                throw new NotFoundException('This checkout link has expired. Please start payment again.');
            }

            $provider = (string) $row['provider'];
            $environment = (string) $row['environment'];
            $action = (string) ($row['checkout_form_action'] ?? '');
            $fields = is_string($row['checkout_form_fields_json'] ?? null)
                ? json_decode($row['checkout_form_fields_json'], true)
                : null;

            // Atomically consume single-use token and scrub signed form fields from DB.
            $upd = $this->pdo->prepare(
                'UPDATE aya_payment_gateway_orders
                 SET status = "pending", checkout_form_fields_json = NULL, updated_at = NOW(6)
                 WHERE order_pk = :pk'
            );
            $upd->execute([':pk' => (int) $row['order_pk']]);
            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $adapter = $this->registry->get($provider);
        $allowedOrigins = $adapter->allowedFormOrigins($environment);
        $actionOrigin = $this->extractOrigin($action);
        if ($actionOrigin === '' || !in_array($actionOrigin, $allowedOrigins, true) || !is_array($fields)) {
            throw new ForbiddenException('disallowed_gateway_origin', 'Gateway form target origin is not allowlisted');
        }

        $nonce = bin2hex(random_bytes(16));
        $meta = $adapter->metadata();
        $label = htmlspecialchars((string) ($meta['label'] ?? ucfirst($provider)), ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
        $escapedAction = htmlspecialchars($action, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');

        $inputsHtml = '';
        foreach ($fields as $name => $val) {
            if (!is_string($name) || !is_scalar($val)) {
                continue;
            }
            $n = htmlspecialchars($name, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
            $v = htmlspecialchars((string) $val, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
            $inputsHtml .= "<input type=\"hidden\" name=\"{$n}\" value=\"{$v}\">\n";
        }

        $html = <<<HTML
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width,initial-scale=1">
  <title>Redirecting to {$label}…</title>
  <style>
    body{font-family:system-ui,-apple-system,sans-serif;background:#faf8f5;color:#1f2937;display:flex;align-items:center;justify-content:center;min-height:100vh;margin:0;padding:24px}
    .card{background:#fff;border:1px solid #e5e7eb;border-radius:16px;padding:28px;max-width:420px;width:100%;text-align:center;box-shadow:0 4px 16px rgba(0,0,0,.06)}
    h1{font-size:18px;margin:0 0 8px}
    p{font-size:14px;color:#4b5563;margin:0 0 20px}
    button{background:#8b3a2b;color:#fff;border:none;border-radius:10px;padding:12px 20px;font-size:15px;font-weight:600;cursor:pointer;width:100%}
  </style>
</head>
<body>
  <div class="card">
    <h1>Connecting to {$label}</h1>
    <p>Please wait while we securely open the payment page. Do not refresh or press back.</p>
    <form id="aya-pg-form" method="post" action="{$escapedAction}">
      {$inputsHtml}
      <button type="submit">Continue to {$label}</button>
    </form>
  </div>
  <script nonce="{$nonce}">document.getElementById('aya-pg-form').submit();</script>
</body>
</html>
HTML;

        $csp = "default-src 'none'; script-src 'nonce-{$nonce}'; form-action {$actionOrigin}; style-src 'unsafe-inline'; frame-ancestors 'none'";

        return ['html' => $html, 'csp' => $csp];
    }

    /**
     * Provider + school + environment scoped webhook entrypoint.
     *
     * @param array<string, string> $headers
     * @param array<string, mixed> $form
     * @return array<string, mixed>
     */
    public function handleProviderWebhook(
        string $provider,
        int $schoolId,
        string $environment,
        string $rawBody,
        array $headers,
        array $form
    ): array {
        if (strlen($rawBody) > self::MAX_WEBHOOK_BYTES) {
            throw new ValidationException(['payload' => 'Webhook payload exceeds 128 KiB limit']);
        }
        $providerKey = strtolower(trim($provider));
        $env = strtolower(trim($environment));
        if (!in_array($env, ['sandbox', 'production'], true)) {
            throw new ValidationException(['environment' => 'Invalid webhook environment']);
        }

        $adapter = $this->registry->get($providerKey);
        $configs = $this->loadCandidateGatewayRows($schoolId, $providerKey, $env);
        if ($configs === []) {
            throw new NotFoundException('No payment gateway configuration found for this school and provider');
        }

        $lowerHeaders = [];
        foreach ($headers as $k => $v) {
            $lowerHeaders[strtolower($k)] = $v;
        }

        $verifiedEvent = null;
        $matchedConfig = null;
        $lastAuthEx = null;
        foreach ($configs as $cfgRow) {
            $creds = $this->decryptRowCredentials($cfgRow);
            try {
                $verifiedEvent = $adapter->parseAndVerifyWebhook($creds, $env, $rawBody, $lowerHeaders, $form);
                $matchedConfig = $cfgRow;
                break;
            } catch (UnauthorizedException $ex) {
                $lastAuthEx = $ex;
            }
        }

        if ($verifiedEvent === null) {
            throw $lastAuthEx;
        }

        return $this->settleVerifiedEvent(
            schoolId: $schoolId,
            provider: $providerKey,
            environment: $env,
            event: $verifiedEvent
        );
    }

    /**
     * Authoritative S2S status sync (called by Flutter polling/resume and admin Sync button).
     *
     * @return array<string, mixed>
     */
    public function syncOrderStatus(
        AuthenticatedSession $session,
        string $orderRef,
        bool $forceBypassCooldown = false
    ): array {
        $schoolId = $session->requireSchoolId();
        $session->requireRole();

        $order = $this->loadOrderForSchoolOrFail($schoolId, $orderRef);
        $status = (string) $order['status'];

        if (in_array($status, ['paid', 'failed', 'expired', 'needs_manual_review', 'duplicate_paid_needs_refund'], true)) {
            return $this->formatOrderResponse($order);
        }

        // Atomic 5-second cooldown prevents S2S poll stampedes on 192 MiB PHP-FPM.
        $shouldQueryProvider = false;
        if ($forceBypassCooldown) {
            $this->pdo->prepare('UPDATE aya_payment_gateway_orders SET last_status_check_at = NOW(6) WHERE order_pk = :pk')
                ->execute([':pk' => (int) $order['order_pk']]);
            $shouldQueryProvider = true;
        } else {
            $cool = $this->pdo->prepare(
                'UPDATE aya_payment_gateway_orders
                 SET last_status_check_at = NOW(6)
                 WHERE order_pk = :pk
                   AND status IN ("created", "pending")
                   AND (last_status_check_at IS NULL OR last_status_check_at < (NOW(6) - INTERVAL 5 SECOND))'
            );
            $cool->execute([':pk' => (int) $order['order_pk']]);
            $shouldQueryProvider = $cool->rowCount() === 1;
        }

        if (!$shouldQueryProvider) {
            return $this->formatOrderResponse($order);
        }

        // Perform outbound cURL S2S check strictly outside any DB transaction.
        $cfgRow = $this->loadGatewayRowById((int) $order['gateway_config_id']);
        if ($cfgRow === null) {
            return $this->formatOrderResponse($order);
        }
        $adapter = $this->registry->get((string) $order['provider']);
        $creds = $this->decryptRowCredentials($cfgRow);

        try {
            $event = $adapter->fetchOrderStatus($creds, (string) $order['environment'], $order);
        } catch (Throwable) {
            return $this->formatOrderResponse($order);
        }

        if ($event->status === 'paid' || $event->status === 'failed') {
            $this->settleVerifiedEvent(
                schoolId: $schoolId,
                provider: (string) $order['provider'],
                environment: (string) $order['environment'],
                event: $event
            );
            $order = $this->loadOrderForSchoolOrFail($schoolId, $orderRef);
        }

        return $this->formatOrderResponse($order);
    }

    /**
     * Public browser return URL handler: verifies via S2S fetchOrderStatus and redirects back to /app/#/fees.
     */
    public function handlePaymentReturn(
        string $provider,
        int $schoolId,
        string $environment,
        string $orderRef
    ): string {
        $base = rtrim($this->config->publicBaseUrl, '/');
        $fallbackBase = $base !== '' ? $base : '';
        $paymentStatus = 'pending';

        $stmt = $this->pdo->prepare(
            'SELECT * FROM aya_payment_gateway_orders
             WHERE school_id = :sid AND provider = :prov AND environment = :env AND aya_order_ref = :ref
             LIMIT 1'
        );
        $stmt->execute([
            ':sid' => $schoolId,
            ':prov' => strtolower(trim($provider)),
            ':env' => strtolower(trim($environment)),
            ':ref' => trim($orderRef),
        ]);
        $order = $stmt->fetch(PDO::FETCH_ASSOC);

        if (is_array($order)) {
            $curStatus = (string) $order['status'];
            if ($curStatus === 'paid') {
                $paymentStatus = 'success';
            } elseif ($curStatus === 'failed' || $curStatus === 'expired') {
                $paymentStatus = 'failed';
            } else {
                // Authoritative S2S check (never trust unsigned browser query params or POSTs).
                $cfgRow = $this->loadGatewayRowById((int) $order['gateway_config_id']);
                if ($cfgRow !== null && $this->registry->has((string) $order['provider'])) {
                    try {
                        $adapter = $this->registry->get((string) $order['provider']);
                        $creds = $this->decryptRowCredentials($cfgRow);
                        $event = $adapter->fetchOrderStatus($creds, (string) $order['environment'], $order);
                        if ($event->status === 'paid') {
                            $this->settleVerifiedEvent($schoolId, (string) $order['provider'], (string) $order['environment'], $event);
                            $paymentStatus = 'success';
                        } elseif ($event->status === 'failed') {
                            $this->settleVerifiedEvent($schoolId, (string) $order['provider'], (string) $order['environment'], $event);
                            $paymentStatus = 'failed';
                        }
                    } catch (Throwable) {
                        $paymentStatus = 'pending';
                    }
                }
            }
        }

        return $fallbackBase . '/app/#/fees?payment_status=' . rawurlencode($paymentStatus)
            . '&order_ref=' . rawurlencode($orderRef);
    }

    /**
     * List recent gateway orders (including alerts for duplicate_paid_needs_refund / needs_manual_review).
     *
     * @return array<string, mixed>
     */
    public function listGatewayOrders(AuthenticatedSession $session, ?string $statusFilter = null): array
    {
        $schoolId = $session->requireSchoolId();
        $this->requireAdminRole($session);

        $sql = 'SELECT o.*, f.title AS fee_title,
                       TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                FROM aya_payment_gateway_orders o
                LEFT JOIN fee_students fs ON o.target_type = "fee_student" AND fs.fee_student_id = o.target_id
                LEFT JOIN fees f ON f.fee_id = fs.fee_id
                LEFT JOIN prime_students ps ON ps.student_id = fs.student_id
                WHERE o.school_id = :sid';
        $params = [':sid' => $schoolId];
        if ($statusFilter !== null && trim($statusFilter) !== '') {
            $sql .= ' AND o.status = :st';
            $params[':st'] = trim($statusFilter);
        }
        $sql .= ' ORDER BY o.created_at DESC LIMIT 200';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);
        $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);

        $orders = [];
        $alertCount = 0;
        foreach ($rows as $r) {
            if (!is_array($r)) {
                continue;
            }
            $st = (string) $r['status'];
            if ($st === 'needs_manual_review' || $st === 'duplicate_paid_needs_refund') {
                $alertCount++;
            }
            $orders[] = $this->formatOrderResponse($r);
        }

        return [
            'school_id' => $schoolId,
            'alert_count' => $alertCount,
            'orders' => $orders,
        ];
    }

    // -------------------------------------------------------------------------
    // Signed Zero-Login /p/{token} WhatsApp Parent Checkout Page
    // -------------------------------------------------------------------------

    /**
     * Mint a signed 7-day zero-login `/p/{token}` checkout link for WhatsApp reminders.
     *
     * @return array<string, mixed>
     */
    public function createPublicFeePaymentLink(AuthenticatedSession $session, int $feeStudentId): array
    {
        $schoolId = $session->requireSchoolId();
        $this->requireAdminRole($session);
        $primeId = $session->requirePrimeId();

        $bill = $this->loadFeeStudentBillOrFail($schoolId, $feeStudentId);
        if ((int) ($bill['is_paid'] ?? 0) === 1) {
            throw new ConflictException('fee_already_paid', 'This fee bill is already paid');
        }

        $rawToken = bin2hex(random_bytes(16)); // 128-bit CSPRNG token
        $tokenHash = hash('sha256', $rawToken);
        $expiresAt = (new DateTimeImmutable('now', new DateTimeZone('UTC')))->modify('+7 days');

        $ins = $this->pdo->prepare(
            'INSERT INTO aya_fee_payment_links
                (school_id, fee_student_id, token_hash, expires_at, created_by_prime_id, created_at)
             VALUES
                (:sid, :fsid, :th, :exp, :pid, NOW(6))'
        );
        $ins->execute([
            ':sid' => $schoolId,
            ':fsid' => $feeStudentId,
            ':th' => $tokenHash,
            ':exp' => $expiresAt->format('Y-m-d H:i:s.u'),
            ':pid' => $primeId,
        ]);

        $base = rtrim($this->config->publicBaseUrl, '/');
        $url = ($base !== '' ? $base : '') . '/p/' . $rawToken;
        $studentName = trim((string) ($bill['student_name'] ?? 'Student'));
        $feeTitle = trim((string) ($bill['fee_title'] ?? 'School Fee'));
        $amountFormatted = number_format((float) $bill['computed_payable'], 2, '.', '');

        return [
            'url' => $url,
            'expires_at' => $expiresAt->format(DATE_ATOM),
            'fee_student_id' => $feeStudentId,
            'amount_inr' => (float) $bill['computed_payable'],
            'whatsapp_text' => "Hello! Friendly reminder for {$studentName}'s {$feeTitle} (INR {$amountFormatted}). Pay easily via Direct UPI (Rs 0 fee) or online: {$url}",
        ];
    }

    /**
     * Render the branded zero-login parent checkout HTML page for `/api/v1/p/{token}`.
     */
    public function renderPublicFeePaymentPage(string $rawToken): string
    {
        $link = $this->resolveActivePaymentLinkOrFail($rawToken);
        $schoolId = (int) $link['school_id'];
        $feeStudentId = (int) $link['fee_student_id'];

        $bill = $this->loadFeeStudentBillOrFail($schoolId, $feeStudentId);
        $settings = $this->financeService->loadSchoolFinanceSettingsPublic($schoolId);
        $activePg = $this->loadActiveGatewayRow($schoolId);
        $hasLivePg = $activePg !== null
            && ((int) $activePg['is_active']) === 1
            && (string) $activePg['environment'] === 'production'
            && $this->evaluatePublicBaseUrl('production')['ready'];

        $schoolName = htmlspecialchars((string) ($settings['merchant_name'] ?? 'School Fees'), ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
        $vpa = htmlspecialchars((string) ($settings['receiver_upi_id'] ?? ''), ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
        $studentName = htmlspecialchars(trim((string) ($bill['student_name'] ?? 'Student')), ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
        $feeTitle = htmlspecialchars(trim((string) ($bill['fee_title'] ?? 'School Fee')), ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
        $amountNum = (float) $bill['computed_payable'];
        $amountStr = number_format($amountNum, 2, '.', '');
        $isPaid = ((int) ($bill['is_paid'] ?? 0)) === 1;
        $isPendingUtr = ((string) ($bill['payment_status'] ?? '')) === 'pending_verification';

        $upiDeepLink = htmlspecialchars(
            'upi://pay?pa=' . rawurlencode((string) ($settings['receiver_upi_id'] ?? ''))
            . '&pn=' . rawurlencode((string) ($settings['merchant_name'] ?? 'School Fees'))
            . '&am=' . $amountStr
            . '&cu=INR&tn=' . rawurlencode("Fee {$feeStudentId}"),
            ENT_QUOTES | ENT_SUBSTITUTE,
            'UTF-8'
        );

        $escapedToken = htmlspecialchars($rawToken, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
        $pgBlock = '';
        if ($hasLivePg && !$isPaid && !$isPendingUtr) {
            $meta = $this->registry->get((string) $activePg['provider'])->metadata();
            $pgLabel = htmlspecialchars((string) ($meta['label'] ?? 'Online Gateway'), ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
            $pgBlock = <<<HTML
    <div class="divider"><span>OR PAY INSTANTLY</span></div>
    <form method="post" action="/p/{$escapedToken}/checkout">
      <button type="submit" class="btn-pg">Pay ₹{$amountStr} Online via {$pgLabel}</button>
      <p class="hint">Cards, NetBanking &amp; Instant UPI &middot; Automatic Official Receipt</p>
    </form>
HTML;
        }

        if ($isPaid) {
            $bodyBlock = '<div class="badge-paid">Paid &amp; Verified</div><p class="hint">Thank you! This fee has already been settled. Your receipt is available in the Aya app.</p>';
        } elseif ($isPendingUtr) {
            $bodyBlock = '<div class="badge-warn">Awaiting Accounts Verification</div><p class="hint">A 12-digit UPI Ref No. has already been submitted for this fee. Please do not pay again.</p>';
        } else {
            $bodyBlock = <<<HTML
    <div class="upi-box">
      <div class="upi-tag">Direct School UPI &middot; ₹0 Extra Fee</div>
      <div class="upi-vpa">{$vpa}</div>
      <a class="btn-upi" href="{$upiDeepLink}">Open UPI App (GPay / PhonePe / Paytm)</a>
      <p class="hint">100% goes straight to the school. After paying, share the 12-digit UPI Ref No. in the Aya app.</p>
    </div>
    {$pgBlock}
HTML;
        }

        return <<<HTML
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width,initial-scale=1">
  <title>{$schoolName} — Fee Payment</title>
  <style>
    body{font-family:system-ui,-apple-system,sans-serif;background:#F5EFE6;color:#1C1917;margin:0;padding:24px 16px;display:flex;justify-content:center;align-items:flex-start;min-height:100vh;box-sizing:border-box}
    .card{background:#FFFDF9;border:1px solid #DDD2C2;border-radius:16px;padding:24px;max-width:420px;width:100%;box-shadow:0 8px 24px rgba(31,54,43,.08)}
    .school{font-size:12px;font-weight:700;letter-spacing:.06em;text-transform:uppercase;color:#6F4120}
    h1{font-size:20px;line-height:1.3;margin:8px 0 4px;color:#1F362B}
    .meta{font-size:14px;color:#4B443C;margin-bottom:16px}
    .amount{font-size:34px;font-weight:800;font-variant-numeric:tabular-nums;color:#1C1917;margin:8px 0 20px}
    .upi-box{background:#F5EFE6;border:1px solid #DDD2C2;border-radius:14px;padding:16px;text-align:center}
    .upi-tag{display:inline-block;background:#E3EFE8;color:#1F362B;font-size:12px;font-weight:700;padding:4px 10px;border-radius:999px;margin-bottom:10px}
    .upi-vpa{font-family:ui-monospace,SFMono-Regular,monospace;font-size:15px;font-weight:600;color:#1C1917;margin-bottom:14px;word-break:break-all}
    .btn-upi,.btn-pg{display:block;width:100%;box-sizing:border-box;text-align:center;text-decoration:none;border:none;border-radius:10px;padding:14px 16px;font-size:15px;font-weight:700;cursor:pointer}
    .btn-upi{background:#1F362B;color:#F5EFE6}
    .btn-pg{background:#6F4120;color:#FFFDF9}
    .btn-upi:focus-visible,.btn-pg:focus-visible{outline:3px solid #D8A575;outline-offset:2px}
    .divider{text-align:center;margin:18px 0;font-size:11px;font-weight:700;color:#574F46;letter-spacing:.08em}
    .hint{font-size:13px;color:#574F46;margin:10px 0 0;line-height:1.45;text-align:center}
    .badge-paid{background:#E3EFE8;color:#1F362B;font-weight:700;padding:12px;border-radius:10px;text-align:center}
    .badge-warn{background:#FBF0D9;color:#6F4120;font-weight:700;padding:12px;border-radius:10px;text-align:center}
    .foot{margin-top:20px;padding-top:12px;border-top:1px solid #EAE1D3;font-size:12px;color:#574F46;text-align:center}
  </style>
</head>
<body>
  <main class="card">
    <div class="school">{$schoolName}</div>
    <h1>{$feeTitle}</h1>
    <div class="meta">Student: {$studentName}</div>
    <div class="amount">₹{$amountStr}</div>
    {$bodyBlock}
    <div class="foot">Direct school fee page &middot; Powered by Aya School</div>
  </main>
</body>
</html>
HTML;
    }

    /**
     * Mint a fresh Live gateway session when a parent clicks "Pay Online" on `/api/v1/p/{token}`.
     */
    public function startPublicFeePaymentCheckout(string $rawToken): string
    {
        $link = $this->resolveActivePaymentLinkOrFail($rawToken);
        $checkout = $this->createFeeGatewayCheckoutInternal(
            schoolId: (int) $link['school_id'],
            feeStudentId: (int) $link['fee_student_id'],
            actorPrimeId: $link['created_by_prime_id'] !== null ? (int) $link['created_by_prime_id'] : null,
            allowSandbox: false,
            purpose: 'checkout',
            sessionForAccessCheck: null
        );

        return (string) $checkout['checkout_url'];
    }

    // -------------------------------------------------------------------------
    // T+1 / T+2 Lump-Sum Settlement Matcher & Tally/CA Export
    // -------------------------------------------------------------------------

    /**
     * Match gateway T+1/T+2 lump-sum bank payout UTR against paid gateway orders.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function reconcileSettlementBatch(AuthenticatedSession $session, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $this->requireAdminRole($session);

        $settlementUtr = trim((string) ($body['settlement_utr'] ?? ''));
        $settledAtRaw = trim((string) ($body['settled_at'] ?? ''));
        $items = is_array($body['items'] ?? null) ? $body['items'] : [];

        $errors = [];
        if ($settlementUtr === '' || strlen($settlementUtr) > 64) {
            $errors['settlement_utr'] = 'settlement_utr is required (1..64 chars)';
        }
        if ($items === []) {
            $errors['items'] = 'At least one settlement item is required';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $settledAt = $settledAtRaw !== ''
            ? (new DateTimeImmutable($settledAtRaw, new DateTimeZone('UTC')))->format('Y-m-d H:i:s.u')
            : (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m-d H:i:s.u');

        $matched = 0;
        $unmatched = [];
        $grossTotal = 0.0;
        $feeTotal = 0.0;
        $taxTotal = 0.0;

        $this->pdo->beginTransaction();
        try {
            $findStmt = $this->pdo->prepare(
                'SELECT order_pk, aya_order_ref, amount_paise, status
                 FROM aya_payment_gateway_orders
                 WHERE school_id = :sid
                   AND (aya_order_ref = :ref OR provider_payment_id = :pid OR provider_order_id = :poid)
                   AND status = "paid"
                 LIMIT 1
                 FOR UPDATE'
            );
            $updStmt = $this->pdo->prepare(
                'UPDATE aya_payment_gateway_orders
                 SET settlement_utr = :utr,
                     provider_fee_inr = :fee,
                     provider_tax_inr = :tax,
                     settled_at = :sat,
                     updated_at = NOW(6)
                 WHERE order_pk = :pk'
            );

            foreach ($items as $idx => $item) {
                if (!is_array($item)) {
                    continue;
                }
                $ref = trim((string) ($item['order_ref'] ?? ($item['aya_order_ref'] ?? '')));
                $payId = trim((string) ($item['provider_payment_id'] ?? ''));
                $provOrderId = trim((string) ($item['provider_order_id'] ?? ''));
                if ($ref === '' && $payId === '' && $provOrderId === '') {
                    $unmatched[] = ['index' => $idx, 'reason' => 'Missing order_ref or provider_payment_id'];
                    continue;
                }

                $findStmt->execute([
                    ':sid' => $schoolId,
                    ':ref' => $ref !== '' ? $ref : '__none__',
                    ':pid' => $payId !== '' ? $payId : '__none__',
                    ':poid' => $provOrderId !== '' ? $provOrderId : '__none__',
                ]);
                $order = $findStmt->fetch(PDO::FETCH_ASSOC);
                if (!is_array($order)) {
                    $unmatched[] = [
                        'index' => $idx,
                        'order_ref' => $ref !== '' ? $ref : $payId,
                        'reason' => 'No paid gateway order found for this school',
                    ];
                    continue;
                }

                $pgFee = isset($item['provider_fee_inr']) && is_numeric($item['provider_fee_inr'])
                    ? max(0.0, round((float) $item['provider_fee_inr'], 2))
                    : 0.0;
                $pgTax = isset($item['provider_tax_inr']) && is_numeric($item['provider_tax_inr'])
                    ? max(0.0, round((float) $item['provider_tax_inr'], 2))
                    : 0.0;

                $updStmt->bindValue(':utr', $settlementUtr, PDO::PARAM_STR);
                $updStmt->bindValue(':fee', $pgFee);
                $updStmt->bindValue(':tax', $pgTax);
                $updStmt->bindValue(':sat', $settledAt, PDO::PARAM_STR);
                $updStmt->bindValue(':pk', (int) $order['order_pk'], PDO::PARAM_INT);
                $updStmt->execute();

                $matched++;
                $grossTotal += ((int) $order['amount_paise']) / 100;
                $feeTotal += $pgFee;
                $taxTotal += $pgTax;
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'school_id' => $schoolId,
            'settlement_utr' => $settlementUtr,
            'settled_at' => $settledAt,
            'matched_count' => $matched,
            'unmatched_count' => count($unmatched),
            'unmatched' => $unmatched,
            'gross_inr' => round($grossTotal, 2),
            'provider_fee_inr' => round($feeTotal, 2),
            'provider_tax_inr' => round($taxTotal, 2),
            'net_bank_credit_inr' => round(max(0.0, $grossTotal - $feeTotal - $taxTotal), 2),
        ];
    }

    /**
     * Export Tally/CA-ready CSV mapping T+1/T+2 bank payout UTRs to student receipts, MDR, and GST.
     */
    public function exportSettlementTallyCsv(
        AuthenticatedSession $session,
        ?string $fromDate = null,
        ?string $toDate = null,
        ?string $settlementUtr = null
    ): string {
        $schoolId = $session->requireSchoolId();
        $this->requireAdminRole($session);

        $sql = 'SELECT o.aya_order_ref, o.provider, o.provider_payment_id, o.amount_paise,
                       o.convenience_fee_paise, o.provider_fee_inr, o.provider_tax_inr,
                       o.settlement_utr, o.settled_at, o.paid_at, o.receipt_document_id,
                       f.title AS fee_title,
                       TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                FROM aya_payment_gateway_orders o
                LEFT JOIN fee_students fs ON o.target_type = "fee_student" AND fs.fee_student_id = o.target_id
                LEFT JOIN fees f ON f.fee_id = fs.fee_id
                LEFT JOIN prime_students ps ON ps.student_id = fs.student_id
                WHERE o.school_id = :sid AND o.status = "paid" AND o.environment = "production"';
        $params = [':sid' => $schoolId];

        if ($settlementUtr !== null && trim($settlementUtr) !== '') {
            $sql .= ' AND o.settlement_utr = :utr';
            $params[':utr'] = trim($settlementUtr);
        }
        if ($fromDate !== null && trim($fromDate) !== '') {
            $sql .= ' AND o.paid_at >= :from_dt';
            $params[':from_dt'] = trim($fromDate) . ' 00:00:00';
        }
        if ($toDate !== null && trim($toDate) !== '') {
            $sql .= ' AND o.paid_at <= :to_dt';
            $params[':to_dt'] = trim($toDate) . ' 23:59:59';
        }
        $sql .= ' ORDER BY COALESCE(o.settled_at, o.paid_at) DESC, o.order_pk DESC LIMIT 5000';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);
        $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);

        $lines = [
            'VoucherDate,SettlementUTR,Gateway,OrderRef,GatewayPaymentId,ReceiptDocId,StudentName,FeeTitle,GrossFeeINR,ConvenienceFeeINR,GatewayMDRFeeINR,GatewayGSTINR,NetBankCreditINR,ReconciliationStatus',
        ];
        foreach ($rows as $r) {
            if (!is_array($r)) {
                continue;
            }
            $gross = ((int) $r['amount_paise']) / 100;
            $conv = ((int) ($r['convenience_fee_paise'] ?? 0)) / 100;
            $mdr = $r['provider_fee_inr'] !== null ? (float) $r['provider_fee_inr'] : 0.0;
            $gst = $r['provider_tax_inr'] !== null ? (float) $r['provider_tax_inr'] : 0.0;
            $net = round(max(0.0, $gross - $mdr - $gst), 2);
            $utr = (string) ($r['settlement_utr'] ?? '');
            $status = $utr !== '' ? 'Settled' : 'AwaitingPayout';
            $vDate = substr((string) ($r['settled_at'] ?? ($r['paid_at'] ?? '')), 0, 10);

            $cols = [
                $vDate,
                $utr,
                (string) $r['provider'],
                (string) $r['aya_order_ref'],
                (string) ($r['provider_payment_id'] ?? ''),
                $r['receipt_document_id'] !== null ? (string) $r['receipt_document_id'] : '',
                (string) ($r['student_name'] ?? ''),
                (string) ($r['fee_title'] ?? ''),
                number_format($gross, 2, '.', ''),
                number_format($conv, 2, '.', ''),
                number_format($mdr, 2, '.', ''),
                number_format($gst, 2, '.', ''),
                number_format($net, 2, '.', ''),
                $status,
            ];
            $lines[] = implode(',', array_map([$this, 'csvEscape'], $cols));
        }

        return implode("\n", $lines) . "\n";
    }

    // -------------------------------------------------------------------------
    // Internal Helpers
    // -------------------------------------------------------------------------

    /**
     * @return array<string, mixed>
     */
    private function createFeeGatewayCheckoutInternal(
        int $schoolId,
        int $feeStudentId,
        ?int $actorPrimeId,
        bool $allowSandbox,
        string $purpose,
        ?AuthenticatedSession $sessionForAccessCheck
    ): array {
        $cfgRow = $this->loadActiveGatewayRow($schoolId);
        if ($cfgRow === null || ((int) $cfgRow['is_active']) !== 1) {
            throw new ServiceUnavailableException('gateway_not_enabled', 'Online payment gateway is not enabled for this school');
        }

        $provider = (string) $cfgRow['provider'];
        $environment = (string) $cfgRow['environment'];
        if ($environment === 'sandbox' && !$allowSandbox) {
            throw new ForbiddenException('sandbox_admin_only', 'Online payment gateway is currently in Test Mode (visible to school admins only)');
        }

        $publicCheck = $this->evaluatePublicBaseUrl($environment);
        if (!$publicCheck['ready']) {
            throw new ValidationException(['public_base_url' => $publicCheck['warning'] ?? 'Server public HTTPS URL is not configured']);
        }

        $bill = $this->loadFeeStudentBillOrFail($schoolId, $feeStudentId);
        if ($sessionForAccessCheck !== null) {
            if ($sessionForAccessCheck->isStudentLike() && $sessionForAccessCheck->activeStudentId !== null && (int) ($bill['student_id'] ?? 0) !== $sessionForAccessCheck->activeStudentId) {
                throw new ForbiddenException('forbidden_fee_access', 'You can only pay your own fee bill');
            }
        }

        if ((int) ($bill['is_paid'] ?? 0) === 1) {
            throw new ConflictException('fee_already_paid', 'This fee bill is already paid');
        }
        if ((string) ($bill['payment_status'] ?? '') === 'pending_verification') {
            throw new ConflictException('utr_pending_verification', 'A 12-digit UPI Ref No. is already awaiting verification for this bill');
        }

        $amountPaise = (int) round(((float) $bill['computed_payable']) * 100);
        $lateFeePaise = (int) round(((float) ($bill['computed_late_fee'] ?? 0.0)) * 100);
        if ($amountPaise <= 0) {
            throw new ValidationException(['amount' => 'Payable fee amount must be greater than zero']);
        }

        $adapter = $this->registry->get($provider);
        $meta = $adapter->metadata();
        if ($purpose === 'whatsapp_reminder' && !(bool) ($meta['supports_whatsapp_direct_link'] ?? false)) {
            throw new ValidationException(['purpose' => 'This gateway uses single-use redirects; use the signed /p/{token} link for WhatsApp reminders']);
        }

        // Reuse an unexpired order matching the exact bill, provider, environment, and amount.
        $reuseStmt = $this->pdo->prepare(
            'SELECT * FROM aya_payment_gateway_orders
             WHERE school_id = :sid AND target_type = "fee_student" AND target_id = :tid
               AND provider = :prov AND environment = :env AND amount_paise = :amt
               AND status IN ("created", "pending") AND expires_at > NOW(6)
             ORDER BY order_pk DESC
             LIMIT 1'
        );
        $reuseStmt->execute([
            ':sid' => $schoolId,
            ':tid' => $feeStudentId,
            ':prov' => $provider,
            ':env' => $environment,
            ':amt' => $amountPaise,
        ]);
        $existingOrder = $reuseStmt->fetch(PDO::FETCH_ASSOC);
        if (is_array($existingOrder) && is_string($existingOrder['checkout_url'] ?? null) && $existingOrder['checkout_url'] !== '') {
            // Never reuse a consumed form_post order.
            if ((string) $existingOrder['checkout_method'] !== 'form_post' || (string) $existingOrder['status'] === 'created') {
                return [
                    'reused' => true,
                    'order_ref' => (string) $existingOrder['aya_order_ref'],
                    'provider' => $provider,
                    'provider_label' => (string) ($meta['label'] ?? ucfirst($provider)),
                    'environment' => $environment,
                    'checkout_url' => (string) $existingOrder['checkout_url'],
                    'amount_inr' => round($amountPaise / 100, 2),
                    'expires_at' => (string) $existingOrder['expires_at'],
                ];
            }
        }

        $ayaOrderRef = $this->generateAlphanumericOrderRef();
        $ttlSeconds = $purpose === 'whatsapp_reminder' ? 72 * 3600 : 1800;
        $expiresAt = (new DateTimeImmutable('now', new DateTimeZone('UTC')))->modify("+{$ttlSeconds} seconds");

        $base = rtrim($this->config->publicBaseUrl, '/');
        $returnUrl = "{$base}/api/v1/payments/return/{$provider}/{$schoolId}/{$environment}/{$ayaOrderRef}";
        $webhookUrl = "{$base}/api/v1/webhooks/payments/{$provider}/{$schoolId}/{$environment}";

        $req = new GatewayCheckoutRequest(
            schoolId: $schoolId,
            ayaOrderRef: $ayaOrderRef,
            amountPaise: $amountPaise,
            currency: 'INR',
            description: trim((string) ($bill['fee_title'] ?? 'School Fee')) . ' - ' . trim((string) ($bill['student_name'] ?? 'Student')),
            customerName: trim((string) ($bill['student_name'] ?? 'Parent')) ?: 'Parent',
            customerEmail: trim((string) ($bill['student_email'] ?? '')) ?: 'fees@school.local',
            customerPhone: preg_replace('/\D+/', '', (string) ($bill['student_phone'] ?? '')) ?: '9999999999',
            returnUrl: $returnUrl,
            webhookUrl: $webhookUrl,
            expiresAtUnix: $expiresAt->getTimestamp()
        );

        $creds = $this->decryptRowCredentials($cfgRow);
        $pgResp = $adapter->createCheckout($creds, $environment, $req);

        $redirectToken = null;
        $checkoutUrl = $pgResp->checkoutUrl;
        $effectiveExpiresAt = $expiresAt;

        if ($pgResp->checkoutMethod === 'form_post') {
            $redirectToken = bin2hex(random_bytes(16));
            $checkoutUrl = "{$base}/api/v1/payments/checkout-redirect/{$redirectToken}";
            $effectiveExpiresAt = (new DateTimeImmutable('now', new DateTimeZone('UTC')))->modify('+15 minutes');
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO aya_payment_gateway_orders
                (school_id, gateway_config_id, provider, environment, target_type, target_id,
                 aya_order_ref, redirect_token, provider_order_id, checkout_url, checkout_method,
                 checkout_form_action, checkout_form_fields_json, amount_paise, quoted_late_fee_paise,
                 currency, status, expires_at, created_by_prime_id, created_at, updated_at)
             VALUES
                (:sid, :cid, :prov, :env, "fee_student", :tid,
                 :ref, :rtok, :poid, :curl, :cmeth,
                 :faction, :ffields, :amt, :late,
                 "INR", "created", :exp, :pid, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':cid', (int) $cfgRow['gateway_config_id'], PDO::PARAM_INT);
        $ins->bindValue(':prov', $provider, PDO::PARAM_STR);
        $ins->bindValue(':env', $environment, PDO::PARAM_STR);
        $ins->bindValue(':tid', $feeStudentId, PDO::PARAM_INT);
        $ins->bindValue(':ref', $ayaOrderRef, PDO::PARAM_STR);
        $ins->bindValue(':rtok', $redirectToken, $redirectToken === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':poid', $pgResp->providerOrderId, PDO::PARAM_STR);
        $ins->bindValue(':curl', $checkoutUrl, $checkoutUrl === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':cmeth', $pgResp->checkoutMethod, PDO::PARAM_STR);
        $ins->bindValue(':faction', $pgResp->formAction, $pgResp->formAction === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(
            ':ffields',
            $pgResp->formFields !== null ? json_encode($pgResp->formFields, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR) : null,
            $pgResp->formFields === null ? PDO::PARAM_NULL : PDO::PARAM_STR
        );
        $ins->bindValue(':amt', $amountPaise, PDO::PARAM_INT);
        $ins->bindValue(':late', $lateFeePaise, PDO::PARAM_INT);
        $ins->bindValue(':exp', $effectiveExpiresAt->format('Y-m-d H:i:s.u'), PDO::PARAM_STR);
        $ins->bindValue(':pid', $actorPrimeId, $actorPrimeId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->execute();

        return [
            'reused' => false,
            'order_ref' => $ayaOrderRef,
            'provider' => $provider,
            'provider_label' => (string) ($meta['label'] ?? ucfirst($provider)),
            'environment' => $environment,
            'checkout_url' => (string) $checkoutUrl,
            'amount_inr' => round($amountPaise / 100, 2),
            'expires_at' => $effectiveExpiresAt->format(DATE_ATOM),
        ];
    }

    /**
     * Atomic settlement of a verified webhook or S2S status event.
     *
     * @return array<string, mixed>
     */
    private function settleVerifiedEvent(
        int $schoolId,
        string $provider,
        string $environment,
        GatewayWebhookEvent $event
    ): array {
        $this->pdo->beginTransaction();
        try {
            // Check scoped idempotency first.
            $evChk = $this->pdo->prepare(
                'SELECT target_type, target_id, receipt_document_id
                 FROM aya_payment_webhook_events
                 WHERE school_id = :sid AND provider = :prov AND event_id = :eid
                 LIMIT 1'
            );
            $evChk->execute([
                ':sid' => $schoolId,
                ':prov' => $provider,
                ':eid' => substr($event->eventId, 0, 128),
            ]);
            $existingEv = $evChk->fetch(PDO::FETCH_ASSOC);
            if (is_array($existingEv)) {
                $this->pdo->commit();
                return [
                    'verified' => true,
                    'idempotent_replay' => true,
                    'event_id' => $event->eventId,
                    'target_type' => (string) $existingEv['target_type'],
                    'target_id' => (int) $existingEv['target_id'],
                    'receipt_document_id' => $existingEv['receipt_document_id'] !== null ? (int) $existingEv['receipt_document_id'] : null,
                ];
            }

            // Resolve order strictly scoped to (school_id, provider, environment) with provider_order_id fallback (Instamojo v2).
            $order = null;
            if ($event->ayaOrderRef !== null && $event->ayaOrderRef !== '') {
                $stmt = $this->pdo->prepare(
                    'SELECT * FROM aya_payment_gateway_orders
                     WHERE school_id = :sid AND provider = :prov AND environment = :env AND aya_order_ref = :ref
                     LIMIT 1
                     FOR UPDATE'
                );
                $stmt->execute([
                    ':sid' => $schoolId,
                    ':prov' => $provider,
                    ':env' => $environment,
                    ':ref' => $event->ayaOrderRef,
                ]);
                $fetched = $stmt->fetch(PDO::FETCH_ASSOC);
                $order = is_array($fetched) ? $fetched : null;
            }
            if ($order === null && $event->providerOrderId !== null && $event->providerOrderId !== '') {
                $stmt = $this->pdo->prepare(
                    'SELECT * FROM aya_payment_gateway_orders
                     WHERE school_id = :sid AND provider = :prov AND environment = :env AND provider_order_id = :poid
                     ORDER BY order_pk DESC
                     LIMIT 1
                     FOR UPDATE'
                );
                $stmt->execute([
                    ':sid' => $schoolId,
                    ':prov' => $provider,
                    ':env' => $environment,
                    ':poid' => $event->providerOrderId,
                ]);
                $fetched = $stmt->fetch(PDO::FETCH_ASSOC);
                $order = is_array($fetched) ? $fetched : null;
            }

            if ($order === null) {
                $this->pdo->rollBack();
                throw new NotFoundException('Matching payment gateway order not found for this school and environment');
            }

            $orderPk = (int) $order['order_pk'];
            $targetType = (string) $order['target_type'];
            $targetId = (int) $order['target_id'];
            $quotedPaise = (int) $order['amount_paise'];

            if ($event->status === 'failed') {
                if (!in_array((string) $order['status'], ['paid', 'duplicate_paid_needs_refund'], true)) {
                    $this->pdo->prepare(
                        'UPDATE aya_payment_gateway_orders
                         SET status = "failed", checkout_form_fields_json = NULL, updated_at = NOW(6)
                         WHERE order_pk = :pk'
                    )->execute([':pk' => $orderPk]);
                }
                $this->pdo->commit();
                return [
                    'verified' => true,
                    'status' => 'failed',
                    'order_ref' => (string) $order['aya_order_ref'],
                ];
            }

            if ($event->status !== 'paid') {
                $this->pdo->commit();
                return [
                    'verified' => true,
                    'status' => 'pending',
                    'order_ref' => (string) $order['aya_order_ref'],
                ];
            }

            // Already paid with the exact same payment ID -> clean idempotent replay.
            if ((string) $order['status'] === 'paid' && (string) ($order['provider_payment_id'] ?? '') === $event->providerPaymentId) {
                $this->pdo->commit();
                return [
                    'verified' => true,
                    'idempotent_replay' => true,
                    'order_ref' => (string) $order['aya_order_ref'],
                    'receipt_document_id' => $order['receipt_document_id'] !== null ? (int) $order['receipt_document_id'] : null,
                ];
            }

            // Enforce INR currency.
            if (strtoupper($event->currency) !== 'INR') {
                $this->pdo->prepare(
                    'UPDATE aya_payment_gateway_orders
                     SET status = "needs_manual_review", provider_payment_id = :ppid, checkout_form_fields_json = NULL, updated_at = NOW(6)
                     WHERE order_pk = :pk'
                )->execute([':ppid' => $event->providerPaymentId, ':pk' => $orderPk]);
                $this->recordScopedWebhookEvent($schoolId, $provider, $event->eventId, $targetType, $targetId, $event->amountPaise / 100, $event->utrOrRef ?? $event->providerPaymentId, null, $event->rawPayload);
                $this->pdo->commit();
                return ['verified' => true, 'status' => 'needs_manual_review', 'reason' => 'non_inr_currency'];
            }

            // Underpayment guard -> capture for clerk review instead of dropping with 422.
            if ($event->amountPaise < $quotedPaise) {
                $this->pdo->prepare(
                    'UPDATE aya_payment_gateway_orders
                     SET status = "needs_manual_review", provider_payment_id = :ppid, checkout_form_fields_json = NULL, updated_at = NOW(6)
                     WHERE order_pk = :pk'
                )->execute([':ppid' => $event->providerPaymentId, ':pk' => $orderPk]);
                $this->recordScopedWebhookEvent($schoolId, $provider, $event->eventId, $targetType, $targetId, $event->amountPaise / 100, $event->utrOrRef ?? $event->providerPaymentId, null, $event->rawPayload);
                $this->pdo->commit();
                return ['verified' => true, 'status' => 'needs_manual_review', 'reason' => 'amount_below_quoted'];
            }

            $convenienceFeePaise = max(0, $event->amountPaise - $quotedPaise);

            // Sandbox guard: NEVER settle real fee_students, cash_flow, or DMS receipts from sandbox!
            if ($environment === 'sandbox') {
                $this->pdo->prepare(
                    'UPDATE aya_payment_gateway_orders
                     SET status = "paid",
                         provider_payment_id = :ppid,
                         convenience_fee_paise = :conv,
                         provider_fee_inr = :pfee,
                         provider_tax_inr = :ptax,
                         checkout_form_fields_json = NULL,
                         paid_at = NOW(6),
                         updated_at = NOW(6)
                     WHERE order_pk = :pk'
                )->execute([
                    ':ppid' => $event->providerPaymentId,
                    ':conv' => $convenienceFeePaise,
                    ':pfee' => $event->providerFeeInr,
                    ':ptax' => $event->providerTaxInr,
                    ':pk' => $orderPk,
                ]);
                $this->recordScopedWebhookEvent($schoolId, $provider, $event->eventId, $targetType, $targetId, $quotedPaise / 100, $event->utrOrRef ?? $event->providerPaymentId, null, $event->rawPayload);
                $this->pdo->commit();
                return [
                    'verified' => true,
                    'sandbox_test' => true,
                    'status' => 'paid',
                    'order_ref' => (string) $order['aya_order_ref'],
                    'receipt_document_id' => null,
                ];
            }

            // Production: Check if fee_students was ALREADY paid by a DIFFERENT payment (double-payment alert!).
            $fsChk = $this->pdo->prepare(
                'SELECT is_paid, receipt_document_id FROM fee_students WHERE fee_student_id = :id AND school_id = :sid LIMIT 1 FOR UPDATE'
            );
            $fsChk->execute([':id' => $targetId, ':sid' => $schoolId]);
            $fsRow = $fsChk->fetch(PDO::FETCH_ASSOC);
            if (is_array($fsRow) && ((int) ($fsRow['is_paid'] ?? 0)) === 1) {
                $this->pdo->prepare(
                    'UPDATE aya_payment_gateway_orders
                     SET status = "duplicate_paid_needs_refund",
                         provider_payment_id = :ppid,
                         convenience_fee_paise = :conv,
                         provider_fee_inr = :pfee,
                         provider_tax_inr = :ptax,
                         checkout_form_fields_json = NULL,
                         paid_at = NOW(6),
                         updated_at = NOW(6)
                     WHERE order_pk = :pk'
                )->execute([
                    ':ppid' => $event->providerPaymentId,
                    ':conv' => $convenienceFeePaise,
                    ':pfee' => $event->providerFeeInr,
                    ':ptax' => $event->providerTaxInr,
                    ':pk' => $orderPk,
                ]);
                $this->recordScopedWebhookEvent($schoolId, $provider, $event->eventId, $targetType, $targetId, $quotedPaise / 100, $event->utrOrRef ?? $event->providerPaymentId, null, $event->rawPayload);
                $this->pdo->commit();
                return [
                    'verified' => true,
                    'status' => 'duplicate_paid_needs_refund',
                    'order_ref' => (string) $order['aya_order_ref'],
                    'provider_payment_id' => $event->providerPaymentId,
                ];
            }

            // Settle fee atomically inside the SAME outer transaction (no nested beginTransaction!).
            $utr12 = ($event->utrOrRef !== null && preg_match('/^\d{12}$/', $event->utrOrRef) === 1)
                ? $event->utrOrRef
                : null;
            $settled = $this->financeService->settleFeeFromGatewayOrder(
                schoolId: $schoolId,
                feeStudentId: $targetId,
                quotedAmountInr: round($quotedPaise / 100, 2),
                provider: $provider,
                providerPaymentId: $event->providerPaymentId,
                utrNumber: $utr12,
                manageTransaction: false
            );

            $receiptDocId = isset($settled['receipt_document_id']) ? (int) $settled['receipt_document_id'] : null;

            $this->pdo->prepare(
                'UPDATE aya_payment_gateway_orders
                 SET status = "paid",
                     provider_payment_id = :ppid,
                     convenience_fee_paise = :conv,
                     provider_fee_inr = :pfee,
                     provider_tax_inr = :ptax,
                     receipt_document_id = :did,
                     checkout_form_fields_json = NULL,
                     paid_at = NOW(6),
                     updated_at = NOW(6)
                 WHERE order_pk = :pk'
            )->execute([
                ':ppid' => $event->providerPaymentId,
                ':conv' => $convenienceFeePaise,
                ':pfee' => $event->providerFeeInr,
                ':ptax' => $event->providerTaxInr,
                ':did' => $receiptDocId,
                ':pk' => $orderPk,
            ]);

            $this->recordScopedWebhookEvent(
                $schoolId,
                $provider,
                $event->eventId,
                $targetType,
                $targetId,
                round($quotedPaise / 100, 2),
                $event->utrOrRef ?? $event->providerPaymentId,
                $receiptDocId,
                $event->rawPayload
            );

            $this->pdo->commit();

            return [
                'verified' => true,
                'idempotent_replay' => false,
                'status' => 'paid',
                'order_ref' => (string) $order['aya_order_ref'],
                'receipt_document_id' => $receiptDocId,
                'cash_flow_id' => $settled['cash_flow_id'] ?? null,
            ];
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }
    }

    /**
     * @param array<string, mixed> $payload
     */
    private function recordScopedWebhookEvent(
        int $schoolId,
        string $provider,
        string $eventId,
        string $targetType,
        int $targetId,
        float $amount,
        ?string $utrOrRef,
        ?int $receiptDocId,
        array $payload
    ): void {
        $ins = $this->pdo->prepare(
            'INSERT IGNORE INTO aya_payment_webhook_events
                (school_id, provider, event_id, target_type, target_id, amount, utr_or_ref, receipt_document_id, payload_json, processed_at)
             VALUES
                (:sid, :prov, :eid, :ttype, :tid, :amt, :ref, :did, :pjson, NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':prov', substr($provider, 0, 32), PDO::PARAM_STR);
        $ins->bindValue(':eid', substr($eventId, 0, 128), PDO::PARAM_STR);
        $ins->bindValue(':ttype', $targetType, PDO::PARAM_STR);
        $ins->bindValue(':tid', $targetId, PDO::PARAM_INT);
        $ins->bindValue(':amt', round($amount, 2));
        $ins->bindValue(':ref', $utrOrRef !== null ? substr($utrOrRef, 0, 128) : null, $utrOrRef === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':did', $receiptDocId, $receiptDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':pjson', json_encode($payload, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), PDO::PARAM_STR);
        $ins->execute();
    }

    /**
     * @return array<string, mixed>|null
     */
    private function loadActiveGatewayRow(int $schoolId): ?array
    {
        $stmt = $this->pdo->prepare(
            'SELECT * FROM aya_school_payment_gateways
             WHERE school_id = :sid AND is_active = 1
             ORDER BY gateway_config_id DESC
             LIMIT 1'
        );
        $stmt->execute([':sid' => $schoolId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        return is_array($row) ? $row : null;
    }

    /**
     * @return array<string, mixed>|null
     */
    private function loadLatestGatewayRowFor(int $schoolId, string $provider, string $environment): ?array
    {
        $stmt = $this->pdo->prepare(
            'SELECT * FROM aya_school_payment_gateways
             WHERE school_id = :sid AND provider = :prov AND environment = :env
             ORDER BY is_active DESC, gateway_config_id DESC
             LIMIT 1'
        );
        $stmt->execute([':sid' => $schoolId, ':prov' => $provider, ':env' => $environment]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        return is_array($row) ? $row : null;
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function loadCandidateGatewayRows(int $schoolId, string $provider, string $environment): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT * FROM aya_school_payment_gateways
             WHERE school_id = :sid AND provider = :prov AND environment = :env
               AND credentials_encrypted IS NOT NULL
             ORDER BY is_active DESC, gateway_config_id DESC
             LIMIT 5'
        );
        $stmt->execute([':sid' => $schoolId, ':prov' => $provider, ':env' => $environment]);
        $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);
        return array_values(array_filter($rows, static fn ($r): bool => is_array($r)));
    }

    /**
     * @return array<string, mixed>|null
     */
    private function loadGatewayRowById(int $gatewayConfigId): ?array
    {
        $stmt = $this->pdo->prepare('SELECT * FROM aya_school_payment_gateways WHERE gateway_config_id = :id LIMIT 1');
        $stmt->execute([':id' => $gatewayConfigId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        return is_array($row) ? $row : null;
    }

    /**
     * @return array<string, mixed>
     */
    private function loadOrderForSchoolOrFail(int $schoolId, string $orderRef): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT * FROM aya_payment_gateway_orders
             WHERE school_id = :sid AND aya_order_ref = :ref
             LIMIT 1'
        );
        $stmt->execute([':sid' => $schoolId, ':ref' => trim($orderRef)]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Payment gateway order not found');
        }
        return $row;
    }

    /**
     * @return array<string, mixed>
     */
    private function loadFeeStudentBillOrFail(int $schoolId, int $feeStudentId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT fs.*,
                    COALESCE(f.title, "School Fee") AS fee_title,
                    COALESCE(f.total_post_tax, 0) AS total_due,
                    COALESCE(f.has_late_fee, 0) AS has_late_fee,
                    COALESCE(f.late_fee, 0) AS fee_late_fee,
                    COALESCE(f.is_over_due, 0) AS fee_is_over_due,
                    f.date_expiry,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name,
                    ps.student_email, ps.student_phone
             FROM fee_students fs
             INNER JOIN fees f ON f.fee_id = fs.fee_id
             INNER JOIN prime_students ps ON ps.student_id = fs.student_id
             WHERE fs.fee_student_id = :id AND fs.school_id = :sid AND (fs.is_deleted = 0 OR fs.is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':id' => $feeStudentId, ':sid' => $schoolId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Student fee bill not found');
        }

        $due = (float) ($row['total_due'] ?? 0.0);
        $lateFee = 0.0;
        if ((int) ($row['has_late_fee'] ?? 0) === 1 && (float) ($row['fee_late_fee'] ?? 0.0) > 0.0) {
            $isOverdue = ((int) ($row['fee_is_over_due'] ?? 0)) === 1;
            if (!$isOverdue && is_string($row['date_expiry'] ?? null) && trim($row['date_expiry']) !== '') {
                $expTs = strtotime((string) $row['date_expiry']);
                if ($expTs !== false && $expTs < time()) {
                    $isOverdue = true;
                }
            }
            if ($isOverdue) {
                $lateFee = (float) $row['fee_late_fee'];
            }
        }
        $row['computed_late_fee'] = round($lateFee, 2);
        $row['computed_payable'] = round(max(0.0, $due + $lateFee), 2);
        return $row;
    }

    /**
     * @return array<string, mixed>
     */
    private function resolveActivePaymentLinkOrFail(string $rawToken): array
    {
        $clean = trim($rawToken);
        if ($clean === '' || !ctype_xdigit($clean) || strlen($clean) !== 32) {
            throw new NotFoundException('Payment link is invalid or expired');
        }
        $hash = hash('sha256', $clean);
        $stmt = $this->pdo->prepare(
            'SELECT * FROM aya_fee_payment_links
             WHERE token_hash = :th AND revoked_at IS NULL AND expires_at > NOW(6)
             LIMIT 1'
        );
        $stmt->execute([':th' => $hash]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Payment link is invalid or has expired');
        }
        return $row;
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, string>
     */
    private function decryptRowCredentials(array $row): array
    {
        $ct = is_string($row['credentials_encrypted'] ?? null) ? $row['credentials_encrypted'] : '';
        $iv = is_string($row['credentials_iv'] ?? null) ? $row['credentials_iv'] : '';
        $tag = is_string($row['credentials_tag'] ?? null) ? $row['credentials_tag'] : '';
        if ($ct === '' || $iv === '' || $tag === '') {
            return [];
        }

        $aad = $this->buildAad((int) $row['school_id'], (string) $row['provider'], (string) $row['environment']);
        $plain = $this->secretBox()->decrypt($ct, $iv, $tag, $aad);
        $decoded = json_decode($plain, true);
        if (!is_array($decoded)) {
            return [];
        }
        $out = [];
        foreach ($decoded as $k => $v) {
            if (is_string($k) && is_scalar($v)) {
                $out[$k] = (string) $v;
            }
        }
        return $out;
    }

    /**
     * @param array<string, string> $creds
     * @param list<array<string, mixed>> $fieldSpecs
     * @return array<string, string>
     */
    private function maskCredentials(array $creds, array $fieldSpecs): array
    {
        $secretKeys = [];
        foreach ($fieldSpecs as $spec) {
            if (($spec['secret'] ?? false) === true && is_string($spec['key'] ?? null)) {
                $secretKeys[$spec['key']] = true;
            }
        }

        $masked = [];
        foreach ($creds as $k => $v) {
            if (isset($secretKeys[$k])) {
                $len = strlen($v);
                $masked[$k] = $len > 4 ? str_repeat('•', 6) . substr($v, -4) : '••••••';
            } else {
                $masked[$k] = $v;
            }
        }
        return $masked;
    }

    /**
     * @return array{ready: bool, warning: ?string}
     */
    private function evaluatePublicBaseUrl(string $environment): array
    {
        $base = rtrim($this->config->publicBaseUrl, '/');
        if ($base === '') {
            return [
                'ready' => false,
                'warning' => 'Set AYA_PUBLIC_BASE_URL (e.g. https://school.example.edu) to enable online gateways. Direct School UPI QR works offline on LAN without it.',
            ];
        }

        $parts = parse_url($base);
        $scheme = strtolower((string) ($parts['scheme'] ?? ''));
        $host = strtolower((string) ($parts['host'] ?? ''));

        if ($environment === 'sandbox' && ($host === 'localhost' || $host === '127.0.0.1')) {
            return [
                'ready' => true,
                'warning' => 'Running on localhost in Test Mode: webhooks cannot reach localhost directly, so use Check Again / Sync to verify test payments.',
            ];
        }

        if ($scheme !== 'https' || $host === '' || $host === 'localhost' || $this->isPrivateIp($host)) {
            return [
                'ready' => false,
                'warning' => 'Live Mode requires a public HTTPS domain in AYA_PUBLIC_BASE_URL. Direct School UPI QR works offline without it.',
            ];
        }

        return ['ready' => true, 'warning' => null];
    }

    private function isPrivateIp(string $host): bool
    {
        if (filter_var($host, FILTER_VALIDATE_IP) === false) {
            return false;
        }
        return filter_var($host, FILTER_VALIDATE_IP, FILTER_FLAG_NO_PRIV_RANGE | FILTER_FLAG_NO_RES_RANGE) === false;
    }

    private function secretBox(): SecretBox
    {
        return new SecretBox($this->config->requirePaymentEncryptionKey(), self::HKDF_INFO);
    }

    private function buildAad(int $schoolId, string $provider, string $environment): string
    {
        return "school:{$schoolId}:provider:{$provider}:env:{$environment}";
    }

    /**
     * Strictly alphanumeric <= 24 chars (`AYA` + 21 base62 CSPRNG chars = ~125 bits entropy).
     */
    private function generateAlphanumericOrderRef(): string
    {
        $alphabet = '0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz';
        $max = strlen($alphabet) - 1;
        $suffix = '';
        for ($i = 0; $i < 21; $i++) {
            $suffix .= $alphabet[random_int(0, $max)];
        }
        return 'AYA' . $suffix;
    }

    private function extractOrigin(string $url): string
    {
        $parts = parse_url($url);
        if (!is_array($parts) || strtolower((string) ($parts['scheme'] ?? '')) !== 'https' || empty($parts['host'])) {
            return '';
        }
        $port = isset($parts['port']) ? ':' . $parts['port'] : '';
        return 'https://' . strtolower((string) $parts['host']) . $port;
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function formatOrderResponse(array $row): array
    {
        return [
            'order_ref' => (string) $row['aya_order_ref'],
            'provider' => (string) $row['provider'],
            'environment' => (string) $row['environment'],
            'target_type' => (string) $row['target_type'],
            'target_id' => (int) $row['target_id'],
            'status' => (string) $row['status'],
            'amount_inr' => round(((int) $row['amount_paise']) / 100, 2),
            'convenience_fee_inr' => round(((int) ($row['convenience_fee_paise'] ?? 0)) / 100, 2),
            'provider_order_id' => $row['provider_order_id'] !== null ? (string) $row['provider_order_id'] : null,
            'provider_payment_id' => $row['provider_payment_id'] !== null ? (string) $row['provider_payment_id'] : null,
            'provider_fee_inr' => $row['provider_fee_inr'] !== null ? (float) $row['provider_fee_inr'] : null,
            'provider_tax_inr' => $row['provider_tax_inr'] !== null ? (float) $row['provider_tax_inr'] : null,
            'settlement_utr' => $row['settlement_utr'] !== null ? (string) $row['settlement_utr'] : null,
            'settled_at' => $row['settled_at'] !== null ? (string) $row['settled_at'] : null,
            'receipt_document_id' => $row['receipt_document_id'] !== null ? (int) $row['receipt_document_id'] : null,
            'student_name' => isset($row['student_name']) && is_string($row['student_name']) ? trim($row['student_name']) : null,
            'fee_title' => isset($row['fee_title']) && is_string($row['fee_title']) ? trim($row['fee_title']) : null,
            'paid_at' => $row['paid_at'] !== null ? (string) $row['paid_at'] : null,
            'created_at' => (string) $row['created_at'],
        ];
    }

    private function requireAdminRole(AuthenticatedSession $session): void
    {
        $role = $session->requireRole();
        if (!$session->isAdminOrPrincipal() && $role !== 'super_admin') {
            throw new ForbiddenException('forbidden_role', 'School admin or principal role required');
        }
    }

    private function csvEscape(string $value): string
    {
        // Guard against spreadsheet formula injection (=, +, -, @).
        $clean = str_replace(["\r", "\n"], ' ', $value);
        if ($clean !== '' && in_array($clean[0], ['=', '+', '-', '@'], true)) {
            $clean = "'" . $clean;
        }
        return '"' . str_replace('"', '""', $clean) . '"';
    }
}
