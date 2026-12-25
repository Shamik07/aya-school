<?php

declare(strict_types=1);

namespace Aya\Payment\Adapters;

use Aya\Exception\ServiceUnavailableException;
use Aya\Exception\UnauthorizedException;
use Aya\Exception\ValidationException;
use Aya\Payment\GatewayCheckoutRequest;
use Aya\Payment\GatewayCheckoutResponse;
use Aya\Payment\GatewayWebhookEvent;

final class CashfreeAdapter extends AbstractGatewayAdapter
{
    private const API_VERSION = '2023-08-01';

    public function providerKey(): string
    {
        return 'cashfree';
    }

    public function metadata(): array
    {
        return [
            'provider' => 'cashfree',
            'label' => 'Cashfree Payments',
            'tagline' => 'Cards, NetBanking, Wallets & UPI via Cashfree Payment Links',
            'setup_steps' => [
                'In Cashfree Dashboard: Developers -> API Keys -> copy Client ID (App ID) and Client Secret.',
                'In Developers -> Webhooks -> Add Webhook Endpoint: paste the Auto-Receipt Notification Link and enable Payment Link webhooks.',
            ],
            'requires_dashboard_webhook_url' => true,
            'requires_dashboard_return_url' => false,
            'supports_whatsapp_direct_link' => true,
            'supports_live_ping' => true,
            'fields' => [
                ['key' => 'app_id', 'label' => 'Client ID (App ID)', 'placeholder' => 'TEST... or CF...', 'secret' => false, 'required' => true],
                ['key' => 'secret_key', 'label' => 'Client Secret', 'placeholder' => 'Enter Cashfree Client Secret', 'secret' => true, 'required' => true],
                ['key' => 'webhook_secret', 'label' => 'Webhook Secret (optional, defaults to Client Secret)', 'placeholder' => 'Leave blank if using Client Secret', 'secret' => true, 'required' => false],
            ],
        ];
    }

    public function validateCredentials(array $input): array
    {
        return $this->requireFields($input, ['app_id', 'secret_key'], ['webhook_secret']);
    }

    public function testConnection(array $creds, string $environment): array
    {
        $res = $this->http->request('GET', $this->apiBase($environment) . '/pg/links/aya_probe_check_000', [
            'x-client-id' => $creds['app_id'],
            'x-client-secret' => $creds['secret_key'],
            'x-api-version' => self::API_VERSION,
            'Accept' => 'application/json',
        ]);

        // 404 means credentials authenticated cleanly; 401/403 means invalid keys.
        if ($res->statusCode === 404 || ($res->statusCode >= 200 && $res->statusCode < 300)) {
            return [
                'ok' => true,
                'mode' => 'live_api',
                'message' => 'Cashfree keys verified! Make sure you pasted the Auto-Receipt Notification Link in Cashfree Webhooks.',
            ];
        }

        return [
            'ok' => false,
            'mode' => 'live_api',
            'message' => 'Cashfree rejected the Client ID or Client Secret (HTTP ' . $res->statusCode . ').',
        ];
    }

    public function createCheckout(array $creds, string $environment, GatewayCheckoutRequest $req): GatewayCheckoutResponse
    {
        $payload = [
            'link_id' => $req->ayaOrderRef,
            'link_amount' => (float) $req->amountRupeesFormatted(),
            'link_currency' => $req->currency,
            'link_purpose' => substr($req->description, 0, 200),
            'link_partial_payments' => false,
            'customer_details' => [
                'customer_name' => substr($req->customerName, 0, 100),
                'customer_email' => $req->customerEmail,
                'customer_phone' => $req->customerPhone,
            ],
            'link_notify' => ['send_sms' => false, 'send_email' => false],
            'link_expiry_time' => gmdate('Y-m-d\TH:i:s\Z', max(time() + 1200, $req->expiresAtUnix)),
            'link_meta' => [
                'return_url' => $req->returnUrl,
                'notify_url' => $req->webhookUrl,
            ],
        ];

        $res = $this->http->request(
            'POST',
            $this->apiBase($environment) . '/pg/links',
            [
                'x-client-id' => $creds['app_id'],
                'x-client-secret' => $creds['secret_key'],
                'x-api-version' => self::API_VERSION,
                'Content-Type' => 'application/json',
                'Accept' => 'application/json',
            ],
            json_encode($payload, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR)
        );

        $json = $res->json();
        $linkUrl = $this->safeString($json['link_url'] ?? null);
        $cfLinkId = $this->safeString($json['cf_link_id'] ?? ($json['link_id'] ?? null));

        if ($res->statusCode < 200 || $res->statusCode >= 300 || $linkUrl === '') {
            throw new ServiceUnavailableException('cashfree_checkout_failed', 'Cashfree could not create a payment link right now');
        }

        return new GatewayCheckoutResponse(
            providerOrderId: $cfLinkId !== '' ? $cfLinkId : $req->ayaOrderRef,
            checkoutMethod: 'redirect',
            checkoutUrl: $linkUrl
        );
    }

    public function parseAndVerifyWebhook(array $creds, string $environment, string $rawBody, array $headers, array $form): GatewayWebhookEvent
    {
        $timestamp = trim($headers['x-webhook-timestamp'] ?? '');
        $providedSig = trim($headers['x-webhook-signature'] ?? '');
        if ($timestamp === '' || $providedSig === '' || !ctype_digit($timestamp)) {
            throw new UnauthorizedException('invalid_cashfree_headers', 'Missing Cashfree webhook signature headers');
        }

        // Support both seconds and milliseconds timestamps with 300s replay window.
        $tsSeconds = strlen($timestamp) > 10 ? (int) floor(((int) $timestamp) / 1000) : (int) $timestamp;
        if (abs(time() - $tsSeconds) > 300) {
            throw new UnauthorizedException('stale_cashfree_webhook', 'Cashfree webhook timestamp outside 5-minute replay window');
        }

        $signingKey = ($creds['webhook_secret'] ?? '') !== '' ? $creds['webhook_secret'] : $creds['secret_key'];
        $expectedSig = base64_encode(hash_hmac('sha256', $timestamp . $rawBody, $signingKey, true));
        if (!hash_equals($expectedSig, $providedSig)) {
            throw new UnauthorizedException('invalid_cashfree_signature', 'Invalid Cashfree webhook signature');
        }

        $payload = json_decode($rawBody, true);
        if (!is_array($payload)) {
            throw new ValidationException(['payload' => 'Invalid Cashfree JSON payload']);
        }

        $data = is_array($payload['data'] ?? null) ? $payload['data'] : [];
        $order = is_array($data['order'] ?? null) ? $data['order'] : [];
        $payment = is_array($data['payment'] ?? null) ? $data['payment'] : [];

        $ayaOrderRef = $this->safeString($data['link_id'] ?? ($order['order_id'] ?? null));
        $providerOrderId = $this->safeString($data['cf_link_id'] ?? ($order['cf_order_id'] ?? $ayaOrderRef));
        $providerPaymentId = $this->safeString($payment['cf_payment_id'] ?? ($data['cf_link_id'] ?? $ayaOrderRef));
        $amountPaise = $this->rupeesToPaise($payment['payment_amount'] ?? ($data['link_amount_paid'] ?? ($data['link_amount'] ?? 0)));
        $currency = strtoupper($this->safeString($payment['payment_currency'] ?? ($data['link_currency'] ?? 'INR'), 'INR'));

        $rawStatus = strtoupper($this->safeString($payment['payment_status'] ?? ($data['link_status'] ?? null)));
        $status = match ($rawStatus) {
            'SUCCESS', 'PAID' => 'paid',
            'FAILED', 'CANCELLED', 'EXPIRED', 'USER_DROPPED' => 'failed',
            default => 'pending',
        };

        $utr = $this->safeString($payment['bank_reference'] ?? null);

        return new GatewayWebhookEvent(
            eventId: 'cf_' . ($providerPaymentId !== '' ? $providerPaymentId : bin2hex(random_bytes(8))),
            status: $status,
            amountPaise: $amountPaise,
            currency: $currency,
            ayaOrderRef: $ayaOrderRef !== '' ? $ayaOrderRef : null,
            providerOrderId: $providerOrderId !== '' ? $providerOrderId : null,
            providerPaymentId: $providerPaymentId !== '' ? $providerPaymentId : $ayaOrderRef,
            utrOrRef: $utr !== '' ? $utr : null,
            rawPayload: $payload
        );
    }

    public function fetchOrderStatus(array $creds, string $environment, array $orderRow): GatewayWebhookEvent
    {
        $ayaOrderRef = $this->safeString($orderRow['aya_order_ref'] ?? null);
        if ($ayaOrderRef === '') {
            throw new ValidationException(['aya_order_ref' => 'Missing Cashfree link_id']);
        }

        $res = $this->http->request('GET', $this->apiBase($environment) . '/pg/links/' . rawurlencode($ayaOrderRef), [
            'x-client-id' => $creds['app_id'],
            'x-client-secret' => $creds['secret_key'],
            'x-api-version' => self::API_VERSION,
            'Accept' => 'application/json',
        ]);
        $json = $res->json();
        if ($res->statusCode < 200 || $res->statusCode >= 300 || !is_array($json)) {
            throw new ServiceUnavailableException('cashfree_status_failed', 'Unable to verify Cashfree payment status');
        }

        $linkStatus = strtoupper($this->safeString($json['link_status'] ?? null));
        $status = match ($linkStatus) {
            'PAID' => 'paid',
            'EXPIRED', 'CANCELLED', 'TERMINATED' => 'failed',
            default => 'pending',
        };

        $cfLinkId = $this->safeString($json['cf_link_id'] ?? $ayaOrderRef);
        $amountPaise = $this->rupeesToPaise($json['link_amount_paid'] ?? ($json['link_amount'] ?? 0));

        return new GatewayWebhookEvent(
            eventId: 's2s_cf_' . $cfLinkId,
            status: $status,
            amountPaise: $amountPaise,
            currency: strtoupper($this->safeString($json['link_currency'] ?? 'INR', 'INR')),
            ayaOrderRef: $ayaOrderRef,
            providerOrderId: $cfLinkId,
            providerPaymentId: $cfLinkId,
            rawPayload: $json
        );
    }

    private function apiBase(string $environment): string
    {
        return $environment === 'production'
            ? 'https://api.cashfree.com'
            : 'https://sandbox.cashfree.com';
    }
}
