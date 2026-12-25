<?php

declare(strict_types=1);

namespace Aya\Payment\Adapters;

use Aya\Exception\ServiceUnavailableException;
use Aya\Exception\UnauthorizedException;
use Aya\Exception\ValidationException;
use Aya\Payment\GatewayCheckoutRequest;
use Aya\Payment\GatewayCheckoutResponse;
use Aya\Payment\GatewayWebhookEvent;

/**
 * PhonePe Payment Gateway Adapter supporting Standard Checkout v2 (OAuth) and legacy v1 (Salt Key).
 */
final class PhonePeAdapter extends AbstractGatewayAdapter
{
    public function providerKey(): string
    {
        return 'phonepe';
    }

    public function metadata(): array
    {
        return [
            'provider' => 'phonepe',
            'label' => 'PhonePe PG',
            'tagline' => 'UPI, Cards & NetBanking via PhonePe Business Payment Gateway',
            'setup_steps' => [
                'New Account (Standard Checkout v2): Copy Client ID, Client Secret, Client Version from PhonePe Business Developer settings, and set Webhook Username & Password.',
                'Older Account (v1 Salt Key): Set API Version to v1 and enter Merchant ID, Salt Key, and Salt Index.',
            ],
            'requires_dashboard_webhook_url' => true,
            'requires_dashboard_return_url' => false,
            'supports_whatsapp_direct_link' => true,
            'supports_live_ping' => true,
            'fields' => [
                ['key' => 'api_version', 'label' => 'Account Type (v2 = New Account, v1 = Older Salt Key)', 'placeholder' => 'v2', 'secret' => false, 'required' => true],
                ['key' => 'client_id', 'label' => 'Client ID (v2) / Merchant ID (v1)', 'placeholder' => 'Enter Client ID or Merchant ID', 'secret' => false, 'required' => true],
                ['key' => 'client_secret', 'label' => 'Client Secret (v2) / Salt Key (v1)', 'placeholder' => 'Enter Client Secret or Salt Key', 'secret' => true, 'required' => true],
                ['key' => 'client_version', 'label' => 'Client Version (v2) / Salt Index (v1)', 'placeholder' => '1', 'secret' => false, 'required' => true],
                ['key' => 'webhook_username', 'label' => 'Webhook Username (v2)', 'placeholder' => 'Username configured in PhonePe webhook', 'secret' => false, 'required' => false],
                ['key' => 'webhook_password', 'label' => 'Webhook Password (v2)', 'placeholder' => 'Password configured in PhonePe webhook', 'secret' => true, 'required' => false],
            ],
        ];
    }

    public function validateCredentials(array $input): array
    {
        $creds = $this->requireFields(
            $input,
            ['client_id', 'client_secret', 'client_version'],
            ['api_version', 'webhook_username', 'webhook_password']
        );
        $ver = strtolower($creds['api_version'] ?? 'v2');
        if (!in_array($ver, ['v2', 'v1'], true)) {
            throw new ValidationException(['api_version' => 'api_version must be v2 or v1']);
        }
        $creds['api_version'] = $ver;
        if ($ver === 'v2' && (($creds['webhook_username'] ?? '') === '' || ($creds['webhook_password'] ?? '') === '')) {
            throw new ValidationException([
                'webhook_username' => 'Webhook Username and Password are required for PhonePe v2',
            ]);
        }
        return $creds;
    }

    public function testConnection(array $creds, string $environment): array
    {
        if (($creds['api_version'] ?? 'v2') === 'v1') {
            return [
                'ok' => true,
                'mode' => 'credential_probe',
                'message' => 'PhonePe v1 credentials format verified! Make sure you pasted the Auto-Receipt Notification Link in PhonePe Business.',
            ];
        }

        $token = $this->fetchV2OAuthToken($creds, $environment);
        if ($token !== '') {
            return [
                'ok' => true,
                'mode' => 'live_api',
                'message' => 'PhonePe v2 OAuth keys verified! Make sure you pasted the Auto-Receipt Notification Link and Webhook Username/Password in PhonePe.',
            ];
        }

        return [
            'ok' => false,
            'mode' => 'live_api',
            'message' => 'PhonePe v2 OAuth authentication failed.',
        ];
    }

    public function createCheckout(array $creds, string $environment, GatewayCheckoutRequest $req): GatewayCheckoutResponse
    {
        if (($creds['api_version'] ?? 'v2') === 'v1') {
            return $this->createCheckoutV1($creds, $environment, $req);
        }

        $token = $this->fetchV2OAuthToken($creds, $environment);
        $payload = [
            'merchantOrderId' => $req->ayaOrderRef,
            'amount' => $req->amountPaise,
            'expireAfter' => max(1200, min(3600, $req->expiresAtUnix - time())),
            'paymentFlow' => [
                'type' => 'PG_CHECKOUT',
                'message' => substr($req->description, 0, 100),
                'merchantUrls' => [
                    'redirectUrl' => $req->returnUrl,
                ],
            ],
        ];

        $res = $this->http->request(
            'POST',
            $this->v2PayBase($environment) . '/checkout/v2/pay',
            [
                'Authorization' => 'O-Bearer ' . $token,
                'Content-Type' => 'application/json',
                'Accept' => 'application/json',
            ],
            json_encode($payload, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR)
        );

        $json = $res->json();
        $redirectUrl = $this->safeString($json['redirectUrl'] ?? null);
        $orderId = $this->safeString($json['orderId'] ?? $req->ayaOrderRef);

        if ($res->statusCode < 200 || $res->statusCode >= 300 || $redirectUrl === '') {
            throw new ServiceUnavailableException('phonepe_checkout_failed', 'PhonePe could not initiate checkout right now');
        }

        return new GatewayCheckoutResponse(
            providerOrderId: $orderId,
            checkoutMethod: 'redirect',
            checkoutUrl: $redirectUrl
        );
    }

    public function parseAndVerifyWebhook(array $creds, string $environment, string $rawBody, array $headers, array $form): GatewayWebhookEvent
    {
        if (($creds['api_version'] ?? 'v2') === 'v1') {
            return $this->parseWebhookV1($creds, $rawBody, $headers);
        }

        $providedAuth = strtolower(trim($headers['authorization'] ?? ''));
        $expectedAuth = hash('sha256', ($creds['webhook_username'] ?? '') . ':' . ($creds['webhook_password'] ?? ''));
        if ($providedAuth === '' || !hash_equals($expectedAuth, $providedAuth)) {
            throw new UnauthorizedException('invalid_phonepe_auth', 'Invalid PhonePe v2 webhook Authorization hash');
        }

        $body = json_decode($rawBody, true);
        if (!is_array($body)) {
            throw new ValidationException(['payload' => 'Invalid PhonePe JSON payload']);
        }
        $payload = is_array($body['payload'] ?? null) ? $body['payload'] : $body;

        $ayaOrderRef = $this->safeString($payload['merchantOrderId'] ?? null);
        $providerOrderId = $this->safeString($payload['orderId'] ?? $ayaOrderRef);
        $state = strtoupper($this->safeString($payload['state'] ?? null));
        $status = match ($state) {
            'COMPLETED' => 'paid',
            'FAILED' => 'failed',
            default => 'pending',
        };

        $amountPaise = is_numeric($payload['amount'] ?? null) ? (int) $payload['amount'] : 0;
        $details = is_array($payload['paymentDetails'] ?? null) ? $payload['paymentDetails'] : [];
        $firstDetail = is_array($details[0] ?? null) ? $details[0] : [];
        $txnId = $this->safeString($firstDetail['transactionId'] ?? ($providerOrderId !== '' ? $providerOrderId : $ayaOrderRef));

        return new GatewayWebhookEvent(
            eventId: 'pp2_' . ($txnId !== '' ? $txnId : bin2hex(random_bytes(8))),
            status: $status,
            amountPaise: max(0, $amountPaise),
            currency: 'INR',
            ayaOrderRef: $ayaOrderRef !== '' ? $ayaOrderRef : null,
            providerOrderId: $providerOrderId !== '' ? $providerOrderId : null,
            providerPaymentId: $txnId !== '' ? $txnId : $ayaOrderRef,
            utrOrRef: $this->safeString($firstDetail['rail']['utr'] ?? null) ?: null,
            rawPayload: $body
        );
    }

    public function fetchOrderStatus(array $creds, string $environment, array $orderRow): GatewayWebhookEvent
    {
        $ayaOrderRef = $this->safeString($orderRow['aya_order_ref'] ?? null);
        if ($ayaOrderRef === '') {
            throw new ValidationException(['aya_order_ref' => 'Missing PhonePe merchantOrderId']);
        }

        if (($creds['api_version'] ?? 'v2') === 'v1') {
            $path = '/pg/v1/status/' . rawurlencode($creds['client_id']) . '/' . rawurlencode($ayaOrderRef);
            $xVerify = hash('sha256', $path . $creds['client_secret']) . '###' . $creds['client_version'];
            $res = $this->http->request('GET', $this->v1Base($environment) . $path, [
                'X-VERIFY' => $xVerify,
                'X-MERCHANT-ID' => $creds['client_id'],
                'Accept' => 'application/json',
            ]);
            $json = $res->json();
            if ($res->statusCode < 200 || $res->statusCode >= 300 || !is_array($json)) {
                throw new ServiceUnavailableException('phonepe_status_failed', 'Unable to verify PhonePe v1 payment status');
            }
            $data = is_array($json['data'] ?? null) ? $json['data'] : [];
            $code = strtoupper($this->safeString($json['code'] ?? ($data['responseCode'] ?? null)));
            $status = $code === 'PAYMENT_SUCCESS' ? 'paid' : (in_array($code, ['PAYMENT_ERROR', 'PAYMENT_DECLINED'], true) ? 'failed' : 'pending');
            $txnId = $this->safeString($data['transactionId'] ?? $ayaOrderRef);
            return new GatewayWebhookEvent(
                eventId: 's2s_pp1_' . $txnId,
                status: $status,
                amountPaise: max(0, (int) ($data['amount'] ?? 0)),
                currency: 'INR',
                ayaOrderRef: $ayaOrderRef,
                providerOrderId: $ayaOrderRef,
                providerPaymentId: $txnId,
                rawPayload: $json
            );
        }

        $token = $this->fetchV2OAuthToken($creds, $environment);
        $res = $this->http->request(
            'GET',
            $this->v2PayBase($environment) . '/checkout/v2/order/' . rawurlencode($ayaOrderRef) . '/status',
            [
                'Authorization' => 'O-Bearer ' . $token,
                'Accept' => 'application/json',
            ]
        );
        $json = $res->json();
        if ($res->statusCode < 200 || $res->statusCode >= 300 || !is_array($json)) {
            throw new ServiceUnavailableException('phonepe_status_failed', 'Unable to verify PhonePe v2 payment status');
        }

        $state = strtoupper($this->safeString($json['state'] ?? null));
        $status = match ($state) {
            'COMPLETED' => 'paid',
            'FAILED' => 'failed',
            default => 'pending',
        };
        $details = is_array($json['paymentDetails'] ?? null) ? $json['paymentDetails'] : [];
        $firstDetail = is_array($details[0] ?? null) ? $details[0] : [];
        $txnId = $this->safeString($firstDetail['transactionId'] ?? ($json['orderId'] ?? $ayaOrderRef));

        return new GatewayWebhookEvent(
            eventId: 's2s_pp2_' . $txnId,
            status: $status,
            amountPaise: max(0, (int) ($json['amount'] ?? 0)),
            currency: 'INR',
            ayaOrderRef: $ayaOrderRef,
            providerOrderId: $this->safeString($json['orderId'] ?? $ayaOrderRef),
            providerPaymentId: $txnId,
            rawPayload: $json
        );
    }

    /**
     * @param array<string, string> $creds
     */
    private function fetchV2OAuthToken(array $creds, string $environment): string
    {
        $url = $environment === 'production'
            ? 'https://api.phonepe.com/apis/identity-manager/v1/oauth/token'
            : 'https://api-preprod.phonepe.com/apis/pg-sandbox/v1/oauth/token';

        $body = http_build_query([
            'client_id' => $creds['client_id'],
            'client_version' => $creds['client_version'],
            'client_secret' => $creds['client_secret'],
            'grant_type' => 'client_credentials',
        ]);

        $res = $this->http->request('POST', $url, [
            'Content-Type' => 'application/x-www-form-urlencoded',
            'Accept' => 'application/json',
        ], $body);

        $json = $res->json();
        $token = $this->safeString($json['access_token'] ?? null);
        if ($res->statusCode < 200 || $res->statusCode >= 300 || $token === '') {
            throw new ServiceUnavailableException('phonepe_oauth_failed', 'PhonePe OAuth token request failed');
        }
        return $token;
    }

    /**
     * @param array<string, string> $creds
     */
    private function createCheckoutV1(array $creds, string $environment, GatewayCheckoutRequest $req): GatewayCheckoutResponse
    {
        $payload = [
            'merchantId' => $creds['client_id'],
            'merchantTransactionId' => $req->ayaOrderRef,
            'merchantUserId' => 'SCH' . $req->schoolId,
            'amount' => $req->amountPaise,
            'redirectUrl' => $req->returnUrl,
            'redirectMode' => 'REDIRECT',
            'callbackUrl' => $req->webhookUrl,
            'paymentInstrument' => ['type' => 'PAY_PAGE'],
        ];
        $encoded = base64_encode(json_encode($payload, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR));
        $xVerify = hash('sha256', $encoded . '/pg/v1/pay' . $creds['client_secret']) . '###' . $creds['client_version'];

        $res = $this->http->request(
            'POST',
            $this->v1Base($environment) . '/pg/v1/pay',
            [
                'Content-Type' => 'application/json',
                'X-VERIFY' => $xVerify,
                'Accept' => 'application/json',
            ],
            json_encode(['request' => $encoded], JSON_THROW_ON_ERROR)
        );
        $json = $res->json();
        $url = $this->safeString($json['data']['instrumentResponse']['redirectInfo']['url'] ?? null);
        if ($res->statusCode < 200 || $res->statusCode >= 300 || $url === '') {
            throw new ServiceUnavailableException('phonepe_v1_checkout_failed', 'PhonePe v1 could not initiate checkout');
        }
        return new GatewayCheckoutResponse(
            providerOrderId: $req->ayaOrderRef,
            checkoutMethod: 'redirect',
            checkoutUrl: $url
        );
    }

    /**
     * @param array<string, string> $creds
     * @param array<string, string> $headers
     */
    private function parseWebhookV1(array $creds, string $rawBody, array $headers): GatewayWebhookEvent
    {
        $json = json_decode($rawBody, true);
        $b64Response = is_array($json) ? $this->safeString($json['response'] ?? null) : '';
        $providedVerify = trim($headers['x-verify'] ?? '');
        $expectedVerify = hash('sha256', $b64Response . $creds['client_secret']) . '###' . $creds['client_version'];
        if ($b64Response === '' || $providedVerify === '' || !hash_equals($expectedVerify, $providedVerify)) {
            throw new UnauthorizedException('invalid_phonepe_v1_signature', 'Invalid PhonePe v1 X-VERIFY signature');
        }

        $decoded = base64_decode($b64Response, true);
        $payload = is_string($decoded) ? json_decode($decoded, true) : null;
        if (!is_array($payload)) {
            throw new ValidationException(['payload' => 'Invalid PhonePe v1 decoded payload']);
        }
        $data = is_array($payload['data'] ?? null) ? $payload['data'] : [];
        $code = strtoupper($this->safeString($payload['code'] ?? null));
        $status = $code === 'PAYMENT_SUCCESS' ? 'paid' : (in_array($code, ['PAYMENT_ERROR', 'PAYMENT_DECLINED'], true) ? 'failed' : 'pending');
        $ayaOrderRef = $this->safeString($data['merchantTransactionId'] ?? null);
        $txnId = $this->safeString($data['transactionId'] ?? $ayaOrderRef);

        return new GatewayWebhookEvent(
            eventId: 'pp1_' . ($txnId !== '' ? $txnId : bin2hex(random_bytes(8))),
            status: $status,
            amountPaise: max(0, (int) ($data['amount'] ?? 0)),
            currency: 'INR',
            ayaOrderRef: $ayaOrderRef !== '' ? $ayaOrderRef : null,
            providerOrderId: $ayaOrderRef !== '' ? $ayaOrderRef : null,
            providerPaymentId: $txnId !== '' ? $txnId : $ayaOrderRef,
            rawPayload: $payload
        );
    }

    private function v2PayBase(string $environment): string
    {
        return $environment === 'production'
            ? 'https://api.phonepe.com/apis/pg'
            : 'https://api-preprod.phonepe.com/apis/pg-sandbox';
    }

    private function v1Base(string $environment): string
    {
        return $environment === 'production'
            ? 'https://api.phonepe.com/apis/hermes'
            : 'https://api-preprod.phonepe.com/apis/pg-sandbox';
    }
}
