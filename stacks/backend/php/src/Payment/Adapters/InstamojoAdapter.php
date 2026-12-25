<?php

declare(strict_types=1);

namespace Aya\Payment\Adapters;

use Aya\Exception\ServiceUnavailableException;
use Aya\Exception\UnauthorizedException;
use Aya\Exception\ValidationException;
use Aya\Payment\GatewayCheckoutRequest;
use Aya\Payment\GatewayCheckoutResponse;
use Aya\Payment\GatewayWebhookEvent;

final class InstamojoAdapter extends AbstractGatewayAdapter
{
    public function providerKey(): string
    {
        return 'instamojo';
    }

    public function metadata(): array
    {
        return [
            'provider' => 'instamojo',
            'label' => 'Instamojo',
            'tagline' => 'Simple payment links for Indian schools & coaching institutes',
            'setup_steps' => [
                'In Instamojo Dashboard: API & Plugins -> Generate Credentials to copy Client ID, Client Secret, and Private Salt.',
                'Webhook URL is sent automatically with each payment link; no extra dashboard paste is required.',
            ],
            'requires_dashboard_webhook_url' => false,
            'requires_dashboard_return_url' => false,
            'supports_whatsapp_direct_link' => true,
            'supports_live_ping' => true,
            'fields' => [
                ['key' => 'client_id', 'label' => 'Client ID', 'placeholder' => 'Enter Instamojo Client ID', 'secret' => false, 'required' => true],
                ['key' => 'client_secret', 'label' => 'Client Secret', 'placeholder' => 'Enter Instamojo Client Secret', 'secret' => true, 'required' => true],
                ['key' => 'salt', 'label' => 'Private Salt (Webhook MAC)', 'placeholder' => 'Enter Instamojo Private Salt', 'secret' => true, 'required' => true],
            ],
        ];
    }

    public function validateCredentials(array $input): array
    {
        return $this->requireFields($input, ['client_id', 'client_secret', 'salt']);
    }

    public function testConnection(array $creds, string $environment): array
    {
        $token = $this->fetchOAuthToken($creds, $environment);
        if ($token !== '') {
            return [
                'ok' => true,
                'mode' => 'live_api',
                'message' => 'Instamojo OAuth credentials verified! Ready to accept online fee payments.',
            ];
        }
        return [
            'ok' => false,
            'mode' => 'live_api',
            'message' => 'Instamojo rejected the Client ID or Client Secret.',
        ];
    }

    public function createCheckout(array $creds, string $environment, GatewayCheckoutRequest $req): GatewayCheckoutResponse
    {
        $token = $this->fetchOAuthToken($creds, $environment);
        $res = $this->http->request(
            'POST',
            $this->apiBase($environment) . '/v2/payment_requests/',
            [
                'Authorization' => 'Bearer ' . $token,
                'Content-Type' => 'application/x-www-form-urlencoded',
                'Accept' => 'application/json',
            ],
            http_build_query([
                'purpose' => substr($req->description, 0, 30),
                'amount' => $req->amountRupeesFormatted(),
                'buyer_name' => substr($req->customerName, 0, 75),
                'email' => $req->customerEmail,
                'phone' => $req->customerPhone,
                'redirect_url' => $req->returnUrl,
                'webhook' => $req->webhookUrl,
                'allow_repeated_payments' => 'False',
                'send_email' => 'False',
                'send_sms' => 'False',
            ])
        );

        $json = $res->json();
        $id = $this->safeString($json['id'] ?? null);
        $longurl = $this->safeString($json['longurl'] ?? null);

        if ($res->statusCode < 200 || $res->statusCode >= 300 || $id === '' || $longurl === '') {
            throw new ServiceUnavailableException('instamojo_checkout_failed', 'Instamojo could not create a payment request right now');
        }

        return new GatewayCheckoutResponse(
            providerOrderId: $id,
            checkoutMethod: 'redirect',
            checkoutUrl: $longurl
        );
    }

    public function parseAndVerifyWebhook(array $creds, string $environment, string $rawBody, array $headers, array $form): GatewayWebhookEvent
    {
        $data = $form;
        if ($data === [] && trim($rawBody) !== '') {
            parse_str($rawBody, $parsed);
            $data = $parsed;
        }

        $providedMac = strtolower($this->safeString($data['mac'] ?? null));
        if ($providedMac === '') {
            throw new UnauthorizedException('invalid_instamojo_mac', 'Missing Instamojo webhook MAC');
        }

        $fields = [];
        foreach ($data as $k => $v) {
            if (strtolower((string) $k) === 'mac') {
                continue;
            }
            $fields[(string) $k] = is_scalar($v) ? (string) $v : '';
        }
        uksort($fields, 'strcasecmp');
        $expectedMac = strtolower(hash_hmac('sha1', implode('|', array_values($fields)), $creds['salt']));
        if (!hash_equals($expectedMac, $providedMac)) {
            throw new UnauthorizedException('invalid_instamojo_mac', 'Instamojo HMAC-SHA1 MAC verification failed');
        }

        $statusRaw = strtolower($this->safeString($data['status'] ?? null));
        $status = $statusRaw === 'credit' ? 'paid' : ($statusRaw === 'failed' ? 'failed' : 'pending');
        $paymentId = $this->safeString($data['payment_id'] ?? null);
        $reqId = $this->safeString($data['payment_request_id'] ?? null);
        $fees = is_numeric($data['fees'] ?? null) ? round((float) $data['fees'], 2) : null;

        return new GatewayWebhookEvent(
            eventId: 'im_' . ($paymentId !== '' ? $paymentId : bin2hex(random_bytes(8))),
            status: $status,
            amountPaise: $this->rupeesToPaise($data['amount'] ?? 0),
            currency: 'INR',
            ayaOrderRef: null,
            providerOrderId: $reqId !== '' ? $reqId : null,
            providerPaymentId: $paymentId !== '' ? $paymentId : $reqId,
            providerFeeInr: $fees,
            rawPayload: $data
        );
    }

    public function fetchOrderStatus(array $creds, string $environment, array $orderRow): GatewayWebhookEvent
    {
        $reqId = $this->safeString($orderRow['provider_order_id'] ?? null);
        $ayaOrderRef = $this->safeString($orderRow['aya_order_ref'] ?? null);
        if ($reqId === '') {
            throw new ValidationException(['provider_order_id' => 'Missing Instamojo payment_request_id']);
        }

        $token = $this->fetchOAuthToken($creds, $environment);
        $res = $this->http->request('GET', $this->apiBase($environment) . '/v2/payment_requests/' . rawurlencode($reqId) . '/', [
            'Authorization' => 'Bearer ' . $token,
            'Accept' => 'application/json',
        ]);
        $json = $res->json();
        if ($res->statusCode < 200 || $res->statusCode >= 300 || !is_array($json)) {
            throw new ServiceUnavailableException('instamojo_status_failed', 'Unable to verify Instamojo payment status');
        }

        $st = strtolower($this->safeString($json['status'] ?? null));
        $status = $st === 'completed' ? 'paid' : ($st === 'failed' ? 'failed' : 'pending');
        $payments = is_array($json['payments'] ?? null) ? $json['payments'] : [];
        $firstPay = is_string($payments[0] ?? null) ? basename(rtrim($payments[0], '/')) : $reqId;

        return new GatewayWebhookEvent(
            eventId: 's2s_im_' . $firstPay,
            status: $status,
            amountPaise: $this->rupeesToPaise($json['amount'] ?? 0),
            currency: 'INR',
            ayaOrderRef: $ayaOrderRef !== '' ? $ayaOrderRef : null,
            providerOrderId: $reqId,
            providerPaymentId: $firstPay,
            rawPayload: $json
        );
    }

    /**
     * @param array<string, string> $creds
     */
    private function fetchOAuthToken(array $creds, string $environment): string
    {
        $res = $this->http->request(
            'POST',
            $this->apiBase($environment) . '/oauth2/token/',
            ['Content-Type' => 'application/x-www-form-urlencoded', 'Accept' => 'application/json'],
            http_build_query([
                'grant_type' => 'client_credentials',
                'client_id' => $creds['client_id'],
                'client_secret' => $creds['client_secret'],
            ])
        );
        $json = $res->json();
        $token = $this->safeString($json['access_token'] ?? null);
        if ($res->statusCode < 200 || $res->statusCode >= 300 || $token === '') {
            throw new ServiceUnavailableException('instamojo_oauth_failed', 'Instamojo OAuth token request failed');
        }
        return $token;
    }

    private function apiBase(string $environment): string
    {
        return $environment === 'production'
            ? 'https://api.instamojo.com'
            : 'https://test.instamojo.com';
    }
}
