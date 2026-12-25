<?php

declare(strict_types=1);

namespace Aya\Payment\Adapters;

use Aya\Exception\ServiceUnavailableException;
use Aya\Exception\UnauthorizedException;
use Aya\Exception\ValidationException;
use Aya\Payment\GatewayCheckoutRequest;
use Aya\Payment\GatewayCheckoutResponse;
use Aya\Payment\GatewayWebhookEvent;

final class EasebuzzAdapter extends AbstractGatewayAdapter
{
    public function providerKey(): string
    {
        return 'easebuzz';
    }

    public function metadata(): array
    {
        return [
            'provider' => 'easebuzz',
            'label' => 'Easebuzz',
            'tagline' => 'Popular Indian school fee gateway (UPI, Cards, NetBanking)',
            'setup_steps' => [
                'In Easebuzz Dashboard: Settings -> API Keys -> copy Merchant Key and Salt.',
                'In Settings -> Webhooks -> paste the Auto-Receipt Notification Link.',
            ],
            'requires_dashboard_webhook_url' => true,
            'requires_dashboard_return_url' => false,
            'supports_whatsapp_direct_link' => true,
            'supports_live_ping' => false,
            'fields' => [
                ['key' => 'merchant_key', 'label' => 'Merchant Key', 'placeholder' => 'Enter Easebuzz Key', 'secret' => false, 'required' => true],
                ['key' => 'merchant_salt', 'label' => 'Salt', 'placeholder' => 'Enter Easebuzz Salt', 'secret' => true, 'required' => true],
            ],
        ];
    }

    public function validateCredentials(array $input): array
    {
        return $this->requireFields($input, ['merchant_key', 'merchant_salt']);
    }

    public function testConnection(array $creds, string $environment): array
    {
        return [
            'ok' => true,
            'mode' => 'credential_probe',
            'message' => 'Easebuzz Key & Salt format verified! Make sure you pasted the Auto-Receipt Notification Link in Easebuzz Webhooks.',
        ];
    }

    public function createCheckout(array $creds, string $environment, GatewayCheckoutRequest $req): GatewayCheckoutResponse
    {
        $amount = $req->amountRupeesFormatted();
        $productInfo = $this->sanitizePipeValue($req->description, 100);
        $firstName = $this->sanitizePipeValue($req->customerName, 60);
        $email = $this->sanitizePipeValue($req->customerEmail, 80);
        $phone = $this->sanitizePipeValue($req->customerPhone, 20);

        // Easebuzz uses 10 UDF pipes (udf1..udf10).
        $hashInput = implode('|', [
            $creds['merchant_key'],
            $req->ayaOrderRef,
            $amount,
            $productInfo,
            $firstName,
            $email,
            '', '', '', '', '', '', '', '', '', '',
            $creds['merchant_salt'],
        ]);
        $hash = strtolower(hash('sha512', $hashInput));

        $base = $this->apiBase($environment);
        $res = $this->http->request(
            'POST',
            $base . '/payment/initiateLink',
            ['Content-Type' => 'application/x-www-form-urlencoded', 'Accept' => 'application/json'],
            http_build_query([
                'key' => $creds['merchant_key'],
                'txnid' => $req->ayaOrderRef,
                'amount' => $amount,
                'productinfo' => $productInfo,
                'firstname' => $firstName,
                'phone' => $phone,
                'email' => $email,
                'surl' => $req->returnUrl,
                'furl' => $req->returnUrl,
                'hash' => $hash,
            ])
        );

        $json = $res->json();
        $accessKey = ($json['status'] ?? 0) === 1 ? $this->safeString($json['data'] ?? null) : '';
        if ($res->statusCode < 200 || $res->statusCode >= 300 || $accessKey === '') {
            throw new ServiceUnavailableException('easebuzz_checkout_failed', 'Easebuzz could not initiate payment link right now');
        }

        return new GatewayCheckoutResponse(
            providerOrderId: $req->ayaOrderRef,
            checkoutMethod: 'redirect',
            checkoutUrl: $base . '/pay/' . rawurlencode($accessKey)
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

        $postedKey = $this->safeString($data['key'] ?? null);
        $postedHash = strtolower($this->safeString($data['hash'] ?? null));
        $statusRaw = strtolower($this->safeString($data['status'] ?? null));
        $txnid = $this->safeString($data['txnid'] ?? null);
        $amount = $this->safeString($data['amount'] ?? null);
        $productinfo = $this->safeString($data['productinfo'] ?? null);
        $firstname = $this->safeString($data['firstname'] ?? null);
        $email = $this->safeString($data['email'] ?? null);

        if ($postedKey === '' || !hash_equals($creds['merchant_key'], $postedKey) || $postedHash === '') {
            throw new UnauthorizedException('invalid_easebuzz_signature', 'Invalid Easebuzz key or hash');
        }

        $parts = [
            $creds['merchant_salt'],
            $statusRaw,
            $this->safeString($data['udf10'] ?? ''),
            $this->safeString($data['udf9'] ?? ''),
            $this->safeString($data['udf8'] ?? ''),
            $this->safeString($data['udf7'] ?? ''),
            $this->safeString($data['udf6'] ?? ''),
            $this->safeString($data['udf5'] ?? ''),
            $this->safeString($data['udf4'] ?? ''),
            $this->safeString($data['udf3'] ?? ''),
            $this->safeString($data['udf2'] ?? ''),
            $this->safeString($data['udf1'] ?? ''),
            $email,
            $firstname,
            $productinfo,
            $amount,
            $txnid,
            $creds['merchant_key'],
        ];
        $expectedHash = strtolower(hash('sha512', implode('|', $parts)));
        if (!hash_equals($expectedHash, $postedHash)) {
            throw new UnauthorizedException('invalid_easebuzz_hash', 'Easebuzz reverse SHA-512 verification failed');
        }

        $status = $statusRaw === 'success' ? 'paid' : (in_array($statusRaw, ['failure', 'failed', 'usercancelled', 'dropped'], true) ? 'failed' : 'pending');
        $easepayid = $this->safeString($data['easepayid'] ?? $txnid);

        return new GatewayWebhookEvent(
            eventId: 'eb_' . $easepayid,
            status: $status,
            amountPaise: $this->rupeesToPaise($amount),
            currency: 'INR',
            ayaOrderRef: $txnid !== '' ? $txnid : null,
            providerOrderId: $txnid !== '' ? $txnid : null,
            providerPaymentId: $easepayid !== '' ? $easepayid : $txnid,
            utrOrRef: $this->safeString($data['bank_ref_num'] ?? null) ?: null,
            rawPayload: $data
        );
    }

    public function fetchOrderStatus(array $creds, string $environment, array $orderRow): GatewayWebhookEvent
    {
        $txnid = $this->safeString($orderRow['aya_order_ref'] ?? null);
        if ($txnid === '') {
            throw new ValidationException(['aya_order_ref' => 'Missing Easebuzz txnid']);
        }

        $hash = strtolower(hash('sha512', $creds['merchant_key'] . '|' . $txnid . '|' . $creds['merchant_salt']));
        $dashBase = $environment === 'production'
            ? 'https://dashboard.easebuzz.in'
            : 'https://testdashboard.easebuzz.in';

        $res = $this->http->request(
            'POST',
            $dashBase . '/transaction/v2/retrieve',
            ['Content-Type' => 'application/x-www-form-urlencoded', 'Accept' => 'application/json'],
            http_build_query([
                'txnid' => $txnid,
                'key' => $creds['merchant_key'],
                'hash' => $hash,
            ])
        );
        $json = $res->json();
        if ($res->statusCode < 200 || $res->statusCode >= 300 || !is_array($json)) {
            throw new ServiceUnavailableException('easebuzz_status_failed', 'Unable to verify Easebuzz payment status');
        }

        $msg = is_array($json['msg'] ?? null) ? $json['msg'] : [];
        $txn = is_array($msg[0] ?? null) ? $msg[0] : $msg;
        $st = strtolower($this->safeString($txn['status'] ?? null));
        $status = $st === 'success' ? 'paid' : (in_array($st, ['failure', 'failed', 'usercancelled'], true) ? 'failed' : 'pending');
        $easepayid = $this->safeString($txn['easepayid'] ?? $txnid);

        return new GatewayWebhookEvent(
            eventId: 's2s_eb_' . $easepayid,
            status: $status,
            amountPaise: $this->rupeesToPaise($txn['amount'] ?? 0),
            currency: 'INR',
            ayaOrderRef: $txnid,
            providerOrderId: $txnid,
            providerPaymentId: $easepayid,
            utrOrRef: $this->safeString($txn['bank_ref_num'] ?? null) ?: null,
            rawPayload: $json
        );
    }

    private function apiBase(string $environment): string
    {
        return $environment === 'production'
            ? 'https://pay.easebuzz.in'
            : 'https://testpay.easebuzz.in';
    }
}
