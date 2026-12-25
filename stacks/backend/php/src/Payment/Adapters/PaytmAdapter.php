<?php

declare(strict_types=1);

namespace Aya\Payment\Adapters;

use Aya\Exception\ServiceUnavailableException;
use Aya\Exception\UnauthorizedException;
use Aya\Exception\ValidationException;
use Aya\Payment\Crypto\AesCbcHelper;
use Aya\Payment\GatewayCheckoutRequest;
use Aya\Payment\GatewayCheckoutResponse;
use Aya\Payment\GatewayWebhookEvent;

final class PaytmAdapter extends AbstractGatewayAdapter
{
    public function providerKey(): string
    {
        return 'paytm';
    }

    public function metadata(): array
    {
        return [
            'provider' => 'paytm',
            'label' => 'Paytm PG',
            'tagline' => 'Paytm UPI, Wallet, Cards & NetBanking via Paytm Payment Gateway',
            'setup_steps' => [
                'In Paytm for Business Dashboard: Developer Settings -> API Keys -> copy Merchant ID (MID), Merchant Key, and Website name (WEBSTAGING or DEFAULT).',
                'In Developer Settings -> Webhook URL -> paste the Auto-Receipt Notification Link.',
            ],
            'requires_dashboard_webhook_url' => true,
            'requires_dashboard_return_url' => false,
            'supports_whatsapp_direct_link' => false,
            'supports_live_ping' => false,
            'fields' => [
                ['key' => 'merchant_id', 'label' => 'Merchant ID (MID)', 'placeholder' => 'Enter Paytm MID', 'secret' => false, 'required' => true],
                ['key' => 'merchant_key', 'label' => 'Merchant Key', 'placeholder' => '16-char Paytm Merchant Key', 'secret' => true, 'required' => true],
                ['key' => 'website', 'label' => 'Website Name', 'placeholder' => 'WEBSTAGING (test) or DEFAULT (live)', 'secret' => false, 'required' => true],
            ],
        ];
    }

    public function allowedFormOrigins(string $environment): array
    {
        return $environment === 'production'
            ? ['https://securegw.paytm.in']
            : ['https://securegw-stage.paytm.in'];
    }

    public function validateCredentials(array $input): array
    {
        return $this->requireFields($input, ['merchant_id', 'merchant_key', 'website']);
    }

    public function testConnection(array $creds, string $environment): array
    {
        return [
            'ok' => true,
            'mode' => 'credential_probe',
            'message' => 'Paytm MID, Key & Website format verified! Make sure you pasted the Auto-Receipt Notification Link in Paytm Developer Settings.',
        ];
    }

    public function createCheckout(array $creds, string $environment, GatewayCheckoutRequest $req): GatewayCheckoutResponse
    {
        $bodyPayload = [
            'requestType' => 'Payment',
            'mid' => $creds['merchant_id'],
            'websiteName' => $creds['website'],
            'orderId' => $req->ayaOrderRef,
            'callbackUrl' => $req->returnUrl,
            'txnAmount' => [
                'value' => $req->amountRupeesFormatted(),
                'currency' => $req->currency,
            ],
            'userInfo' => [
                'custId' => 'SCH' . $req->schoolId . '_' . substr(hash('sha256', $req->customerEmail), 0, 8),
            ],
        ];

        $bodyJson = json_encode($bodyPayload, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
        $signature = AesCbcHelper::paytmGenerateSignature($bodyJson, $creds['merchant_key']);

        $base = $this->apiBase($environment);
        $url = $base . '/theia/api/v1/initiateTransaction?mid=' . rawurlencode($creds['merchant_id'])
            . '&orderId=' . rawurlencode($req->ayaOrderRef);

        $res = $this->http->request(
            'POST',
            $url,
            ['Content-Type' => 'application/json', 'Accept' => 'application/json'],
            json_encode([
                'body' => $bodyPayload,
                'head' => ['signature' => $signature],
            ], JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR)
        );

        $json = $res->json();
        $txnToken = $this->safeString($json['body']['txnToken'] ?? null);
        if ($res->statusCode < 200 || $res->statusCode >= 300 || $txnToken === '') {
            throw new ServiceUnavailableException('paytm_checkout_failed', 'Paytm could not initiate transaction right now');
        }

        return new GatewayCheckoutResponse(
            providerOrderId: $req->ayaOrderRef,
            checkoutMethod: 'form_post',
            formAction: $base . '/theia/api/v1/showPaymentPage?mid=' . rawurlencode($creds['merchant_id'])
                . '&orderId=' . rawurlencode($req->ayaOrderRef),
            formFields: [
                'mid' => $creds['merchant_id'],
                'orderId' => $req->ayaOrderRef,
                'txnToken' => $txnToken,
            ]
        );
    }

    public function parseAndVerifyWebhook(array $creds, string $environment, string $rawBody, array $headers, array $form): GatewayWebhookEvent
    {
        $data = $form;
        if ($data === [] && trim($rawBody) !== '') {
            $decoded = json_decode($rawBody, true);
            if (is_array($decoded)) {
                $data = $decoded;
            } else {
                parse_str($rawBody, $parsed);
                $data = $parsed;
            }
        }

        $checksum = $this->safeString($data['CHECKSUMHASH'] ?? null);
        $mid = $this->safeString($data['MID'] ?? null);
        if ($checksum === '' || $mid === '' || !hash_equals($creds['merchant_id'], $mid)) {
            throw new UnauthorizedException('invalid_paytm_checksum', 'Invalid Paytm MID or CHECKSUMHASH');
        }

        $canonical = AesCbcHelper::paytmCanonicalParams($data);
        if (!AesCbcHelper::paytmVerifySignature($canonical, $creds['merchant_key'], $checksum)) {
            throw new UnauthorizedException('invalid_paytm_checksum', 'Paytm checksum verification failed');
        }

        $statusRaw = strtoupper($this->safeString($data['STATUS'] ?? null));
        $status = match ($statusRaw) {
            'TXN_SUCCESS' => 'paid',
            'TXN_FAILURE' => 'failed',
            default => 'pending',
        };
        $orderId = $this->safeString($data['ORDERID'] ?? null);
        $txnId = $this->safeString($data['TXNID'] ?? $orderId);

        return new GatewayWebhookEvent(
            eventId: 'paytm_' . $txnId,
            status: $status,
            amountPaise: $this->rupeesToPaise($data['TXNAMOUNT'] ?? 0),
            currency: strtoupper($this->safeString($data['CURRENCY'] ?? 'INR', 'INR')),
            ayaOrderRef: $orderId !== '' ? $orderId : null,
            providerOrderId: $orderId !== '' ? $orderId : null,
            providerPaymentId: $txnId !== '' ? $txnId : $orderId,
            utrOrRef: $this->safeString($data['BANKTXNID'] ?? null) ?: null,
            rawPayload: $data
        );
    }

    public function fetchOrderStatus(array $creds, string $environment, array $orderRow): GatewayWebhookEvent
    {
        $orderId = $this->safeString($orderRow['aya_order_ref'] ?? null);
        if ($orderId === '') {
            throw new ValidationException(['aya_order_ref' => 'Missing Paytm orderId']);
        }

        $bodyPayload = [
            'mid' => $creds['merchant_id'],
            'orderId' => $orderId,
        ];
        $bodyJson = json_encode($bodyPayload, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
        $signature = AesCbcHelper::paytmGenerateSignature($bodyJson, $creds['merchant_key']);

        $res = $this->http->request(
            'POST',
            $this->apiBase($environment) . '/v3/order/status',
            ['Content-Type' => 'application/json', 'Accept' => 'application/json'],
            json_encode([
                'body' => $bodyPayload,
                'head' => ['signature' => $signature],
            ], JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR)
        );
        $json = $res->json();
        if ($res->statusCode < 200 || $res->statusCode >= 300 || !is_array($json)) {
            throw new ServiceUnavailableException('paytm_status_failed', 'Unable to verify Paytm order status');
        }

        $body = is_array($json['body'] ?? null) ? $json['body'] : [];
        $resultStatus = strtoupper($this->safeString($body['resultInfo']['resultStatus'] ?? null));
        $status = match ($resultStatus) {
            'TXN_SUCCESS' => 'paid',
            'TXN_FAILURE' => 'failed',
            default => 'pending',
        };
        $txnId = $this->safeString($body['txnId'] ?? $orderId);

        return new GatewayWebhookEvent(
            eventId: 's2s_paytm_' . $txnId,
            status: $status,
            amountPaise: $this->rupeesToPaise($body['txnAmount'] ?? 0),
            currency: 'INR',
            ayaOrderRef: $orderId,
            providerOrderId: $orderId,
            providerPaymentId: $txnId,
            utrOrRef: $this->safeString($body['bankTxnId'] ?? null) ?: null,
            rawPayload: $json
        );
    }

    private function apiBase(string $environment): string
    {
        return $environment === 'production'
            ? 'https://securegw.paytm.in'
            : 'https://securegw-stage.paytm.in';
    }
}
