<?php

declare(strict_types=1);

namespace Aya\Payment\Adapters;

use Aya\Exception\ServiceUnavailableException;
use Aya\Exception\UnauthorizedException;
use Aya\Exception\ValidationException;
use Aya\Payment\GatewayCheckoutRequest;
use Aya\Payment\GatewayCheckoutResponse;
use Aya\Payment\GatewayWebhookEvent;

final class RazorpayAdapter extends AbstractGatewayAdapter
{
    private const API_BASE = 'https://api.razorpay.com/v1';

    public function providerKey(): string
    {
        return 'razorpay';
    }

    public function metadata(): array
    {
        return [
            'provider' => 'razorpay',
            'label' => 'Razorpay',
            'tagline' => 'Cards, NetBanking, Wallets & UPI via Razorpay Payment Links',
            'setup_steps' => [
                'In Razorpay Dashboard: Settings -> API Keys -> Generate Key to copy Key ID and Key Secret.',
                'In Settings -> Webhooks -> Add New Webhook: paste the Auto-Receipt Notification Link, set a Webhook Secret, and tick payment_link.paid.',
            ],
            'requires_dashboard_webhook_url' => true,
            'requires_dashboard_return_url' => false,
            'supports_whatsapp_direct_link' => true,
            'supports_live_ping' => true,
            'fields' => [
                ['key' => 'key_id', 'label' => 'Key ID', 'placeholder' => 'rzp_test_... or rzp_live_...', 'secret' => false, 'required' => true],
                ['key' => 'key_secret', 'label' => 'Key Secret', 'placeholder' => 'Enter Key Secret', 'secret' => true, 'required' => true],
                ['key' => 'webhook_secret', 'label' => 'Webhook Secret', 'placeholder' => 'Secret set in Razorpay Webhooks', 'secret' => true, 'required' => true],
            ],
        ];
    }

    public function validateCredentials(array $input): array
    {
        return $this->requireFields($input, ['key_id', 'key_secret', 'webhook_secret']);
    }

    public function testConnection(array $creds, string $environment): array
    {
        $auth = 'Basic ' . base64_encode($creds['key_id'] . ':' . $creds['key_secret']);
        $res = $this->http->request('GET', self::API_BASE . '/orders?count=1', [
            'Authorization' => $auth,
            'Accept' => 'application/json',
        ]);

        if ($res->statusCode >= 200 && $res->statusCode < 300) {
            return [
                'ok' => true,
                'mode' => 'live_api',
                'message' => 'Razorpay keys verified! Make sure you pasted the Auto-Receipt Notification Link in Razorpay Webhooks.',
            ];
        }

        return [
            'ok' => false,
            'mode' => 'live_api',
            'message' => 'Razorpay rejected the Key ID or Key Secret (HTTP ' . $res->statusCode . ').',
        ];
    }

    public function createCheckout(array $creds, string $environment, GatewayCheckoutRequest $req): GatewayCheckoutResponse
    {
        $auth = 'Basic ' . base64_encode($creds['key_id'] . ':' . $creds['key_secret']);
        $payload = [
            'amount' => $req->amountPaise,
            'currency' => $req->currency,
            'accept_partial' => false,
            'reference_id' => $req->ayaOrderRef,
            'description' => substr($req->description, 0, 200),
            'customer' => [
                'name' => substr($req->customerName, 0, 120),
                'email' => $req->customerEmail,
                'contact' => $req->customerPhone,
            ],
            'notify' => ['sms' => false, 'email' => false],
            'reminder_enable' => false,
            'notes' => [
                'aya_order_ref' => $req->ayaOrderRef,
                'school_id' => (string) $req->schoolId,
            ],
            'callback_url' => $req->returnUrl,
            'callback_method' => 'get',
            'expire_by' => max(time() + 1200, $req->expiresAtUnix),
        ];

        $res = $this->http->request(
            'POST',
            self::API_BASE . '/payment_links',
            [
                'Authorization' => $auth,
                'Content-Type' => 'application/json',
                'Accept' => 'application/json',
            ],
            json_encode($payload, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR)
        );

        $json = $res->json();
        $id = $this->safeString($json['id'] ?? null);
        $shortUrl = $this->safeString($json['short_url'] ?? null);

        if ($res->statusCode < 200 || $res->statusCode >= 300 || $id === '' || $shortUrl === '') {
            throw new ServiceUnavailableException('razorpay_checkout_failed', 'Razorpay could not create a payment link right now');
        }

        return new GatewayCheckoutResponse(
            providerOrderId: $id,
            checkoutMethod: 'redirect',
            checkoutUrl: $shortUrl
        );
    }

    public function parseAndVerifyWebhook(array $creds, string $environment, string $rawBody, array $headers, array $form): GatewayWebhookEvent
    {
        $providedSig = strtolower(trim($headers['x-razorpay-signature'] ?? ''));
        $expectedSig = hash_hmac('sha256', $rawBody, $creds['webhook_secret']);
        if ($providedSig === '' || !hash_equals($expectedSig, $providedSig)) {
            throw new UnauthorizedException('invalid_razorpay_signature', 'Invalid Razorpay webhook signature');
        }

        $payload = json_decode($rawBody, true);
        if (!is_array($payload)) {
            throw new ValidationException(['payload' => 'Invalid Razorpay JSON payload']);
        }

        $eventName = $this->safeString($payload['event'] ?? null);
        $plEntity = is_array($payload['payload']['payment_link']['entity'] ?? null)
            ? $payload['payload']['payment_link']['entity']
            : [];
        $payEntity = is_array($payload['payload']['payment']['entity'] ?? null)
            ? $payload['payload']['payment']['entity']
            : [];

        $notes = is_array($payEntity['notes'] ?? null)
            ? $payEntity['notes']
            : (is_array($plEntity['notes'] ?? null) ? $plEntity['notes'] : []);

        $ayaOrderRef = $this->safeString($plEntity['reference_id'] ?? ($notes['aya_order_ref'] ?? null));
        $providerOrderId = $this->safeString($plEntity['id'] ?? ($payEntity['order_id'] ?? null));
        $providerPaymentId = $this->safeString($payEntity['id'] ?? ($plEntity['id'] ?? null));
        $eventId = $this->safeString($headers['x-razorpay-event-id'] ?? ($providerPaymentId !== '' ? $eventName . ':' . $providerPaymentId : ''));

        $amountPaise = is_numeric($payEntity['amount'] ?? null)
            ? (int) $payEntity['amount']
            : (is_numeric($plEntity['amount_paid'] ?? null) ? (int) $plEntity['amount_paid'] : (int) ($plEntity['amount'] ?? 0));
        $currency = strtoupper($this->safeString($payEntity['currency'] ?? ($plEntity['currency'] ?? 'INR'), 'INR'));

        $status = match (true) {
            in_array($eventName, ['payment_link.paid', 'payment.captured', 'order.paid'], true)
                || ($plEntity['status'] ?? null) === 'paid'
                || ($payEntity['status'] ?? null) === 'captured' => 'paid',
            in_array($eventName, ['payment.failed', 'payment_link.cancelled', 'payment_link.expired'], true) => 'failed',
            default => 'pending',
        };

        $feePaise = is_numeric($payEntity['fee'] ?? null) ? (int) $payEntity['fee'] : null;
        $taxPaise = is_numeric($payEntity['tax'] ?? null) ? (int) $payEntity['tax'] : null;
        $acquirer = is_array($payEntity['acquirer_data'] ?? null) ? $payEntity['acquirer_data'] : [];
        $utr = $this->safeString($acquirer['rrn'] ?? ($acquirer['upi_transaction_id'] ?? null));

        return new GatewayWebhookEvent(
            eventId: $eventId !== '' ? $eventId : 'rzp_' . bin2hex(random_bytes(8)),
            status: $status,
            amountPaise: max(0, $amountPaise),
            currency: $currency,
            ayaOrderRef: $ayaOrderRef !== '' ? $ayaOrderRef : null,
            providerOrderId: $providerOrderId !== '' ? $providerOrderId : null,
            providerPaymentId: $providerPaymentId !== '' ? $providerPaymentId : $eventId,
            utrOrRef: $utr !== '' ? $utr : null,
            providerFeeInr: $feePaise !== null ? round($feePaise / 100, 2) : null,
            providerTaxInr: $taxPaise !== null ? round($taxPaise / 100, 2) : null,
            rawPayload: $payload
        );
    }

    public function fetchOrderStatus(array $creds, string $environment, array $orderRow): GatewayWebhookEvent
    {
        $linkId = $this->safeString($orderRow['provider_order_id'] ?? null);
        $ayaOrderRef = $this->safeString($orderRow['aya_order_ref'] ?? null);
        if ($linkId === '') {
            throw new ValidationException(['provider_order_id' => 'Missing Razorpay payment link ID']);
        }

        $auth = 'Basic ' . base64_encode($creds['key_id'] . ':' . $creds['key_secret']);
        $res = $this->http->request('GET', self::API_BASE . '/payment_links/' . rawurlencode($linkId), [
            'Authorization' => $auth,
            'Accept' => 'application/json',
        ]);
        $json = $res->json();
        if ($res->statusCode < 200 || $res->statusCode >= 300 || !is_array($json)) {
            throw new ServiceUnavailableException('razorpay_status_failed', 'Unable to verify Razorpay payment status');
        }

        $plStatus = strtolower($this->safeString($json['status'] ?? null));
        $status = match ($plStatus) {
            'paid' => 'paid',
            'cancelled', 'expired' => 'failed',
            default => 'pending',
        };

        $payments = is_array($json['payments'] ?? null) ? $json['payments'] : [];
        $firstPay = is_array($payments[0] ?? null) ? $payments[0] : [];
        $paymentId = $this->safeString($firstPay['payment_id'] ?? ($json['id'] ?? $linkId));
        $amountPaise = is_numeric($json['amount_paid'] ?? null) && (int) $json['amount_paid'] > 0
            ? (int) $json['amount_paid']
            : (int) ($json['amount'] ?? 0);

        return new GatewayWebhookEvent(
            eventId: 's2s_rzp_' . $paymentId,
            status: $status,
            amountPaise: max(0, $amountPaise),
            currency: strtoupper($this->safeString($json['currency'] ?? 'INR', 'INR')),
            ayaOrderRef: $ayaOrderRef !== '' ? $ayaOrderRef : $this->safeString($json['reference_id'] ?? null),
            providerOrderId: $linkId,
            providerPaymentId: $paymentId,
            rawPayload: $json
        );
    }
}
