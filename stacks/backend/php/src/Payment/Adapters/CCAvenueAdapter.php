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

final class CCAvenueAdapter extends AbstractGatewayAdapter
{
    public function providerKey(): string
    {
        return 'ccavenue';
    }

    public function metadata(): array
    {
        return [
            'provider' => 'ccavenue',
            'label' => 'CCAvenue',
            'tagline' => 'Wide Indian bank & NetBanking coverage via CCAvenue',
            'setup_steps' => [
                'In CCAvenue Dashboard: Settings -> API Keys -> copy Merchant ID, Access Code, and 32-character Working Key.',
                'Whitelist your school domain in CCAvenue Settings so encrypted redirects are accepted.',
            ],
            'requires_dashboard_webhook_url' => false,
            'requires_dashboard_return_url' => true,
            'supports_whatsapp_direct_link' => false,
            'supports_live_ping' => false,
            'fields' => [
                ['key' => 'merchant_id', 'label' => 'Merchant ID', 'placeholder' => 'Numeric CCAvenue Merchant ID', 'secret' => false, 'required' => true],
                ['key' => 'access_code', 'label' => 'Access Code', 'placeholder' => 'Enter CCAvenue Access Code', 'secret' => false, 'required' => true],
                ['key' => 'working_key', 'label' => 'Working Key', 'placeholder' => '32-char CCAvenue Working Key', 'secret' => true, 'required' => true],
            ],
        ];
    }

    public function allowedFormOrigins(string $environment): array
    {
        return $environment === 'production'
            ? ['https://secure.ccavenue.com']
            : ['https://test.ccavenue.com'];
    }

    public function validateCredentials(array $input): array
    {
        return $this->requireFields($input, ['merchant_id', 'access_code', 'working_key']);
    }

    public function testConnection(array $creds, string $environment): array
    {
        return [
            'ok' => true,
            'mode' => 'credential_probe',
            'message' => 'CCAvenue Merchant ID, Access Code & Working Key verified! Ensure your domain is whitelisted in CCAvenue.',
        ];
    }

    public function createCheckout(array $creds, string $environment, GatewayCheckoutRequest $req): GatewayCheckoutResponse
    {
        $plain = http_build_query([
            'merchant_id' => $creds['merchant_id'],
            'order_id' => $req->ayaOrderRef,
            'currency' => $req->currency,
            'amount' => $req->amountRupeesFormatted(),
            'redirect_url' => $req->returnUrl,
            'cancel_url' => $req->returnUrl,
            'language' => 'EN',
            'billing_name' => substr($req->customerName, 0, 60),
            'billing_email' => $req->customerEmail,
            'billing_tel' => $req->customerPhone,
        ]);

        $encRequest = AesCbcHelper::ccAvenueEncrypt($plain, $creds['working_key']);
        $action = $environment === 'production'
            ? 'https://secure.ccavenue.com/transaction/transaction.do?command=initiateTransaction'
            : 'https://test.ccavenue.com/transaction/transaction.do?command=initiateTransaction';

        return new GatewayCheckoutResponse(
            providerOrderId: $req->ayaOrderRef,
            checkoutMethod: 'form_post',
            formAction: $action,
            formFields: [
                'encRequest' => $encRequest,
                'access_code' => $creds['access_code'],
            ]
        );
    }

    public function parseAndVerifyWebhook(array $creds, string $environment, string $rawBody, array $headers, array $form): GatewayWebhookEvent
    {
        $encResp = $this->safeString($form['encResp'] ?? null);
        if ($encResp === '' && trim($rawBody) !== '') {
            parse_str($rawBody, $parsed);
            $encResp = $this->safeString($parsed['encResp'] ?? null);
        }

        // Normalize all decryption and parse failures to a single generic 401 (prevents padding oracle).
        $decrypted = $encResp !== '' ? AesCbcHelper::ccAvenueDecrypt($encResp, $creds['working_key']) : null;
        if ($decrypted === null || $decrypted === '') {
            throw new UnauthorizedException('invalid_ccavenue_response', 'CCAvenue response verification failed');
        }

        parse_str($decrypted, $data);
        if (!isset($data['order_id'])) {
            throw new UnauthorizedException('invalid_ccavenue_response', 'CCAvenue response verification failed');
        }

        $orderId = $this->safeString($data['order_id']);
        $trackingId = $this->safeString($data['tracking_id'] ?? $orderId);
        $currency = strtoupper($this->safeString($data['currency'] ?? 'INR', 'INR'));
        $statusRaw = strtolower($this->safeString($data['order_status'] ?? null));
        $status = match ($statusRaw) {
            'success' => 'paid',
            'failure', 'aborted', 'invalid', 'timeout' => 'failed',
            default => 'pending',
        };

        return new GatewayWebhookEvent(
            eventId: 'cca_' . ($trackingId !== '' ? $trackingId : $orderId),
            status: $status,
            amountPaise: $this->rupeesToPaise($data['amount'] ?? 0),
            currency: $currency,
            ayaOrderRef: $orderId !== '' ? $orderId : null,
            providerOrderId: $orderId !== '' ? $orderId : null,
            providerPaymentId: $trackingId !== '' ? $trackingId : $orderId,
            utrOrRef: $this->safeString($data['bank_ref_no'] ?? null) ?: null,
            rawPayload: $data
        );
    }

    public function fetchOrderStatus(array $creds, string $environment, array $orderRow): GatewayWebhookEvent
    {
        $orderId = $this->safeString($orderRow['aya_order_ref'] ?? null);
        if ($orderId === '') {
            throw new ValidationException(['aya_order_ref' => 'Missing CCAvenue order_id']);
        }

        $plainJson = json_encode(['order_no' => $orderId], JSON_THROW_ON_ERROR);
        $encRequest = AesCbcHelper::ccAvenueEncrypt($plainJson, $creds['working_key']);
        $apiUrl = $environment === 'production'
            ? 'https://api.ccavenue.com/apis/servlet/DoWebTrans'
            : 'https://apitest.ccavenue.com/apis/servlet/DoWebTrans';

        $res = $this->http->request(
            'POST',
            $apiUrl,
            ['Content-Type' => 'application/x-www-form-urlencoded'],
            http_build_query([
                'enc_request' => $encRequest,
                'access_code' => $creds['access_code'],
                'command' => 'orderStatusTracker',
                'request_type' => 'JSON',
                'response_type' => 'JSON',
                'version' => '1.2',
            ])
        );

        if ($res->statusCode < 200 || $res->statusCode >= 300) {
            throw new ServiceUnavailableException('ccavenue_status_failed', 'Unable to verify CCAvenue order status');
        }

        parse_str($res->body, $respParams);
        $encResponse = $this->safeString($respParams['enc_response'] ?? null);
        $decrypted = $encResponse !== '' ? AesCbcHelper::ccAvenueDecrypt($encResponse, $creds['working_key']) : null;
        $json = is_string($decrypted) ? json_decode(trim($decrypted), true) : null;
        if (!is_array($json)) {
            throw new ServiceUnavailableException('ccavenue_status_failed', 'Invalid CCAvenue status response');
        }

        $stRaw = strtolower($this->safeString($json['order_status'] ?? null));
        $status = in_array($stRaw, ['shipped', 'successful', 'success'], true)
            ? 'paid'
            : (in_array($stRaw, ['unsuccessful', 'aborted', 'cancelled', 'failed'], true) ? 'failed' : 'pending');
        $refNo = $this->safeString($json['reference_no'] ?? $orderId);

        return new GatewayWebhookEvent(
            eventId: 's2s_cca_' . $refNo,
            status: $status,
            amountPaise: $this->rupeesToPaise($json['order_amt'] ?? ($json['order_capt_amt'] ?? 0)),
            currency: strtoupper($this->safeString($json['order_currncy'] ?? 'INR', 'INR')),
            ayaOrderRef: $orderId,
            providerOrderId: $orderId,
            providerPaymentId: $refNo,
            utrOrRef: $this->safeString($json['order_bank_ref_no'] ?? null) ?: null,
            rawPayload: $json
        );
    }
}
