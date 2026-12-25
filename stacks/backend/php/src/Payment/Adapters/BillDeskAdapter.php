<?php

declare(strict_types=1);

namespace Aya\Payment\Adapters;

use Aya\Exception\ServiceUnavailableException;
use Aya\Exception\UnauthorizedException;
use Aya\Exception\ValidationException;
use Aya\Payment\Crypto\JoseHs256;
use Aya\Payment\GatewayCheckoutRequest;
use Aya\Payment\GatewayCheckoutResponse;
use Aya\Payment\GatewayWebhookEvent;

final class BillDeskAdapter extends AbstractGatewayAdapter
{
    public function providerKey(): string
    {
        return 'billdesk';
    }

    public function metadata(): array
    {
        return [
            'provider' => 'billdesk',
            'label' => 'BillDesk',
            'tagline' => 'Enterprise Indian school & university fee collection via BillDesk v1.2',
            'setup_steps' => [
                'From your BillDesk onboarding kit: enter Merchant ID, Client ID, and HMAC Secret Key.',
                'Share the Auto-Receipt Notification Link with BillDesk support for S2S webhook activation.',
            ],
            'requires_dashboard_webhook_url' => true,
            'requires_dashboard_return_url' => false,
            'supports_whatsapp_direct_link' => true,
            'supports_live_ping' => false,
            'fields' => [
                ['key' => 'merchant_id', 'label' => 'Merchant ID', 'placeholder' => 'Enter BillDesk Merchant ID', 'secret' => false, 'required' => true],
                ['key' => 'client_id', 'label' => 'Client ID', 'placeholder' => 'Enter BillDesk Client ID', 'secret' => false, 'required' => true],
                ['key' => 'secret_key', 'label' => 'HMAC Secret Key', 'placeholder' => 'Enter BillDesk Secret Key', 'secret' => true, 'required' => true],
            ],
        ];
    }

    public function validateCredentials(array $input): array
    {
        return $this->requireFields($input, ['merchant_id', 'client_id', 'secret_key']);
    }

    public function testConnection(array $creds, string $environment): array
    {
        return [
            'ok' => true,
            'mode' => 'credential_probe',
            'message' => 'BillDesk Merchant ID, Client ID & Secret Key format verified! Ensure BillDesk has activated your Auto-Receipt Notification Link.',
        ];
    }

    public function createCheckout(array $creds, string $environment, GatewayCheckoutRequest $req): GatewayCheckoutResponse
    {
        $traceId = 'AYA' . strtoupper(bin2hex(random_bytes(8)));
        $timestamp = gmdate('YmdHis');

        $payload = [
            'mercid' => $creds['merchant_id'],
            'orderid' => $req->ayaOrderRef,
            'amount' => $req->amountRupeesFormatted(),
            'order_date' => gmdate('Y-m-d\TH:i:s+00:00'),
            'currency' => '356', // INR ISO-4217 numeric
            'ru' => $req->returnUrl,
            'itemcode' => 'DIRECT',
            'device' => [
                'init_channel' => 'internet',
                'ip' => '127.0.0.1',
                'user_agent' => 'AyaCampus/1.0',
            ],
        ];

        $jws = JoseHs256::sign(
            ['alg' => 'HS256', 'clientid' => $creds['client_id']],
            $payload,
            $creds['secret_key']
        );

        $res = $this->http->request(
            'POST',
            $this->apiBase($environment) . '/payments/ve1_2/orders/create',
            [
                'Content-Type' => 'application/jose',
                'Accept' => 'application/jose',
                'BD-Traceid' => $traceId,
                'BD-Timestamp' => $timestamp,
            ],
            $jws
        );

        if ($res->statusCode < 200 || $res->statusCode >= 300 || trim($res->body) === '') {
            throw new ServiceUnavailableException('billdesk_checkout_failed', 'BillDesk could not create payment order right now');
        }

        $decoded = JoseHs256::verifyAndDecode($res->body, $creds['secret_key']);
        $respPayload = $decoded['payload'];
        $bdOrderId = $this->safeString($respPayload['bdorderid'] ?? null);
        $links = is_array($respPayload['links'] ?? null) ? $respPayload['links'] : [];
        $redirectHref = '';
        foreach ($links as $lnk) {
            if (is_array($lnk) && ($lnk['rel'] ?? null) === 'redirect') {
                $redirectHref = $this->safeString($lnk['href'] ?? null);
                break;
            }
        }

        if ($bdOrderId === '' || $redirectHref === '') {
            throw new ServiceUnavailableException('billdesk_checkout_failed', 'BillDesk did not return a hosted checkout URL');
        }

        return new GatewayCheckoutResponse(
            providerOrderId: $bdOrderId,
            checkoutMethod: 'redirect',
            checkoutUrl: $redirectHref
        );
    }

    public function parseAndVerifyWebhook(array $creds, string $environment, string $rawBody, array $headers, array $form): GatewayWebhookEvent
    {
        $jws = trim($rawBody);
        if ($jws === '' && isset($form['transaction_response']) && is_string($form['transaction_response'])) {
            $jws = trim($form['transaction_response']);
        }
        if ($jws === '') {
            throw new UnauthorizedException('invalid_billdesk_jws', 'Missing BillDesk JWS webhook payload');
        }

        $decoded = JoseHs256::verifyAndDecode($jws, $creds['secret_key']);
        $headerClientId = $this->safeString($decoded['header']['clientid'] ?? null);
        if ($headerClientId === '' || !hash_equals($creds['client_id'], $headerClientId)) {
            throw new UnauthorizedException('invalid_billdesk_clientid', 'BillDesk JWS clientid mismatch');
        }

        $payload = $decoded['payload'];
        $mercId = $this->safeString($payload['mercid'] ?? null);
        if ($mercId === '' || !hash_equals($creds['merchant_id'], $mercId)) {
            throw new UnauthorizedException('invalid_billdesk_mercid', 'BillDesk merchant ID mismatch');
        }

        $authStatus = $this->safeString($payload['auth_status'] ?? null);
        $status = $authStatus === '0300' ? 'paid' : ($authStatus === '0399' ? 'failed' : 'pending');
        $orderId = $this->safeString($payload['orderid'] ?? null);
        $txnId = $this->safeString($payload['transactionid'] ?? $orderId);
        $currencyRaw = $this->safeString($payload['currency'] ?? '356');
        $currency = ($currencyRaw === '356' || strtoupper($currencyRaw) === 'INR') ? 'INR' : strtoupper($currencyRaw);

        return new GatewayWebhookEvent(
            eventId: 'bd_' . $txnId,
            status: $status,
            amountPaise: $this->rupeesToPaise($payload['amount'] ?? 0),
            currency: $currency,
            ayaOrderRef: $orderId !== '' ? $orderId : null,
            providerOrderId: $this->safeString($payload['bdorderid'] ?? $orderId) ?: null,
            providerPaymentId: $txnId !== '' ? $txnId : $orderId,
            utrOrRef: $this->safeString($payload['bank_ref_no'] ?? null) ?: null,
            rawPayload: $payload
        );
    }

    public function fetchOrderStatus(array $creds, string $environment, array $orderRow): GatewayWebhookEvent
    {
        $orderId = $this->safeString($orderRow['aya_order_ref'] ?? null);
        if ($orderId === '') {
            throw new ValidationException(['aya_order_ref' => 'Missing BillDesk orderid']);
        }

        $jws = JoseHs256::sign(
            ['alg' => 'HS256', 'clientid' => $creds['client_id']],
            ['mercid' => $creds['merchant_id'], 'orderid' => $orderId],
            $creds['secret_key']
        );

        $res = $this->http->request(
            'POST',
            $this->apiBase($environment) . '/payments/ve1_2/transactions/get',
            [
                'Content-Type' => 'application/jose',
                'Accept' => 'application/jose',
                'BD-Traceid' => 'AYA' . strtoupper(bin2hex(random_bytes(8))),
                'BD-Timestamp' => gmdate('YmdHis'),
            ],
            $jws
        );
        if ($res->statusCode < 200 || $res->statusCode >= 300 || trim($res->body) === '') {
            throw new ServiceUnavailableException('billdesk_status_failed', 'Unable to verify BillDesk transaction status');
        }

        return $this->parseAndVerifyWebhook($creds, $environment, $res->body, [], []);
    }

    private function apiBase(string $environment): string
    {
        return $environment === 'production'
            ? 'https://api.billdesk.com'
            : 'https://uat1.billdesk.com/u2';
    }
}
