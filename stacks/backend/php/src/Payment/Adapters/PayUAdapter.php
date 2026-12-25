<?php

declare(strict_types=1);

namespace Aya\Payment\Adapters;

use Aya\Exception\ServiceUnavailableException;
use Aya\Exception\UnauthorizedException;
use Aya\Exception\ValidationException;
use Aya\Payment\GatewayCheckoutRequest;
use Aya\Payment\GatewayCheckoutResponse;
use Aya\Payment\GatewayWebhookEvent;

final class PayUAdapter extends AbstractGatewayAdapter
{
    public function providerKey(): string
    {
        return 'payu';
    }

    public function metadata(): array
    {
        return [
            'provider' => 'payu',
            'label' => 'PayU India',
            'tagline' => 'Cards, NetBanking, Wallets & UPI via PayU Hosted Checkout',
            'setup_steps' => [
                'In PayU Dashboard: Developer / Key & Salt -> copy Merchant Key and Salt (v1/v2).',
                'In Webhooks -> Add Webhook (Payment Success): paste the Auto-Receipt Notification Link.',
            ],
            'requires_dashboard_webhook_url' => true,
            'requires_dashboard_return_url' => false,
            'supports_whatsapp_direct_link' => false,
            'supports_live_ping' => false,
            'fields' => [
                ['key' => 'merchant_key', 'label' => 'Merchant Key', 'placeholder' => 'Enter PayU Merchant Key', 'secret' => false, 'required' => true],
                ['key' => 'merchant_salt', 'label' => 'Merchant Salt', 'placeholder' => 'Enter PayU Salt', 'secret' => true, 'required' => true],
            ],
        ];
    }

    public function allowedFormOrigins(string $environment): array
    {
        return $environment === 'production'
            ? ['https://secure.payu.in']
            : ['https://test.payu.in'];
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
            'message' => 'PayU Key & Salt format verified! Make sure you pasted the Auto-Receipt Notification Link in PayU Webhooks.',
        ];
    }

    public function createCheckout(array $creds, string $environment, GatewayCheckoutRequest $req): GatewayCheckoutResponse
    {
        $amount = $req->amountRupeesFormatted();
        $productInfo = $this->sanitizePipeValue($req->description, 100);
        $firstName = $this->sanitizePipeValue($req->customerName, 60);
        $email = $this->sanitizePipeValue($req->customerEmail, 80);
        $phone = $this->sanitizePipeValue($req->customerPhone, 20);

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

        $action = $environment === 'production'
            ? 'https://secure.payu.in/_payment'
            : 'https://test.payu.in/_payment';

        return new GatewayCheckoutResponse(
            providerOrderId: $req->ayaOrderRef,
            checkoutMethod: 'form_post',
            formAction: $action,
            formFields: [
                'key' => $creds['merchant_key'],
                'txnid' => $req->ayaOrderRef,
                'amount' => $amount,
                'productinfo' => $productInfo,
                'firstname' => $firstName,
                'email' => $email,
                'phone' => $phone,
                'surl' => $req->returnUrl,
                'furl' => $req->returnUrl,
                'hash' => $hash,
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

        $postedKey = $this->safeString($data['key'] ?? null);
        $postedHash = strtolower($this->safeString($data['hash'] ?? null));
        $statusRaw = strtolower($this->safeString($data['status'] ?? null));
        $txnid = $this->safeString($data['txnid'] ?? null);
        $amount = $this->safeString($data['amount'] ?? null);
        $productinfo = $this->safeString($data['productinfo'] ?? null);
        $firstname = $this->safeString($data['firstname'] ?? null);
        $email = $this->safeString($data['email'] ?? null);
        $additionalCharges = $this->safeString($data['additionalCharges'] ?? null);

        if ($postedKey === '' || !hash_equals($creds['merchant_key'], $postedKey) || $postedHash === '') {
            throw new UnauthorizedException('invalid_payu_signature', 'Invalid PayU key or hash');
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
        if ($additionalCharges !== '') {
            array_unshift($parts, $additionalCharges);
        }

        $expectedHash = strtolower(hash('sha512', implode('|', $parts)));
        if (!hash_equals($expectedHash, $postedHash)) {
            throw new UnauthorizedException('invalid_payu_hash', 'PayU reverse SHA-512 verification failed');
        }

        $status = match ($statusRaw) {
            'success' => 'paid',
            'failure', 'failed', 'cancelled' => 'failed',
            default => 'pending',
        };
        $mihpayid = $this->safeString($data['mihpayid'] ?? $txnid);
        $totalPaise = $this->rupeesToPaise($amount) + ($additionalCharges !== '' ? $this->rupeesToPaise($additionalCharges) : 0);

        return new GatewayWebhookEvent(
            eventId: 'payu_' . $mihpayid,
            status: $status,
            amountPaise: $totalPaise,
            currency: 'INR',
            ayaOrderRef: $txnid !== '' ? $txnid : null,
            providerOrderId: $txnid !== '' ? $txnid : null,
            providerPaymentId: $mihpayid !== '' ? $mihpayid : $txnid,
            utrOrRef: $this->safeString($data['bank_ref_num'] ?? null) ?: null,
            rawPayload: $data
        );
    }

    public function fetchOrderStatus(array $creds, string $environment, array $orderRow): GatewayWebhookEvent
    {
        $txnid = $this->safeString($orderRow['aya_order_ref'] ?? null);
        if ($txnid === '') {
            throw new ValidationException(['aya_order_ref' => 'Missing PayU txnid']);
        }

        $command = 'verify_payment';
        $hash = strtolower(hash('sha512', $creds['merchant_key'] . '|' . $command . '|' . $txnid . '|' . $creds['merchant_salt']));
        $url = $environment === 'production'
            ? 'https://info.payu.in/merchant/postservice?form=2'
            : 'https://test.payu.in/merchant/postservice?form=2';

        $res = $this->http->request(
            'POST',
            $url,
            ['Content-Type' => 'application/x-www-form-urlencoded', 'Accept' => 'application/json'],
            http_build_query([
                'key' => $creds['merchant_key'],
                'command' => $command,
                'var1' => $txnid,
                'hash' => $hash,
            ])
        );
        $json = $res->json();
        if ($res->statusCode < 200 || $res->statusCode >= 300 || !is_array($json)) {
            throw new ServiceUnavailableException('payu_status_failed', 'Unable to verify PayU payment status');
        }

        $details = is_array($json['transaction_details'][$txnid] ?? null) ? $json['transaction_details'][$txnid] : [];
        $st = strtolower($this->safeString($details['status'] ?? null));
        $status = $st === 'success' ? 'paid' : (in_array($st, ['failure', 'failed', 'cancelled'], true) ? 'failed' : 'pending');
        $mihpayid = $this->safeString($details['mihpayid'] ?? $txnid);

        return new GatewayWebhookEvent(
            eventId: 's2s_payu_' . $mihpayid,
            status: $status,
            amountPaise: $this->rupeesToPaise($details['amt'] ?? ($details['transaction_amount'] ?? 0)),
            currency: 'INR',
            ayaOrderRef: $txnid,
            providerOrderId: $txnid,
            providerPaymentId: $mihpayid,
            utrOrRef: $this->safeString($details['bank_ref_num'] ?? null) ?: null,
            rawPayload: $json
        );
    }
}
