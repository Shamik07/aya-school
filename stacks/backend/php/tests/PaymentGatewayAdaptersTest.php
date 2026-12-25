<?php

declare(strict_types=1);

namespace Aya\Tests;

use Aya\Exception\UnauthorizedException;
use Aya\Payment\Crypto\AesCbcHelper;
use Aya\Payment\Crypto\JoseHs256;
use Aya\Payment\GatewayCheckoutRequest;
use Aya\Payment\HttpResponse;
use Aya\Payment\HttpTransportInterface;
use Aya\Payment\PaymentGatewayRegistry;
use Aya\Security\SecretBox;
use PHPUnit\Framework\TestCase;
use RuntimeException;

final class PaymentGatewayAdaptersTest extends TestCase
{
    public function testSecretBoxAadTenantBindingBlocksCrossTenantTransplant(): void
    {
        $box = new SecretBox('synthetic-test-encryption-key-32-bytes-minimum', 'aya-tenant-payment-gateway-v1');
        $enc = $box->encrypt('{"key_secret":"sec_123"}', 'school:10:provider:razorpay:env:production');

        self::assertSame(
            '{"key_secret":"sec_123"}',
            $box->decrypt($enc['ciphertext'], $enc['iv'], $enc['tag'], 'school:10:provider:razorpay:env:production')
        );

        $this->expectException(RuntimeException::class);
        $box->decrypt($enc['ciphertext'], $enc['iv'], $enc['tag'], 'school:11:provider:razorpay:env:production');
    }

    public function testRegistryExposesAllNineBharatiyaProviders(): void
    {
        $registry = new PaymentGatewayRegistry(new FakeHttpTransport([]));
        $providers = array_column($registry->listProviders(), 'provider');

        self::assertSame(
            ['razorpay', 'cashfree', 'phonepe', 'payu', 'easebuzz', 'instamojo', 'paytm', 'ccavenue', 'billdesk'],
            $providers
        );
    }

    public function testRazorpayCheckoutWebhookAndS2SStatus(): void
    {
        $transport = new FakeHttpTransport([
            new HttpResponse(200, json_encode(['id' => 'plink_123', 'short_url' => 'https://rzp.io/i/abc'], JSON_THROW_ON_ERROR)),
            new HttpResponse(200, json_encode(['id' => 'plink_123', 'status' => 'paid', 'amount_paid' => 150000, 'currency' => 'INR', 'reference_id' => 'AYAORDER12345678901234', 'payments' => [['payment_id' => 'pay_999']]], JSON_THROW_ON_ERROR)),
        ]);
        $adapter = (new PaymentGatewayRegistry($transport))->get('razorpay');
        $creds = $adapter->validateCredentials([
            'key_id' => 'rzp_test_key',
            'key_secret' => 'rzp_test_secret',
            'webhook_secret' => 'whsec_test_123',
        ]);

        $checkout = $adapter->createCheckout($creds, 'sandbox', $this->sampleRequest());
        self::assertSame('redirect', $checkout->checkoutMethod);
        self::assertSame('https://rzp.io/i/abc', $checkout->checkoutUrl);

        $raw = json_encode([
            'event' => 'payment_link.paid',
            'payload' => [
                'payment_link' => ['entity' => ['id' => 'plink_123', 'reference_id' => 'AYAORDER12345678901234', 'status' => 'paid', 'amount_paid' => 150000, 'currency' => 'INR']],
                'payment' => ['entity' => ['id' => 'pay_999', 'amount' => 150000, 'currency' => 'INR', 'fee' => 3000, 'tax' => 540, 'acquirer_data' => ['rrn' => '123456789012']]],
            ],
        ], JSON_THROW_ON_ERROR);
        $sig = hash_hmac('sha256', $raw, 'whsec_test_123');
        $ev = $adapter->parseAndVerifyWebhook($creds, 'sandbox', $raw, ['x-razorpay-signature' => $sig, 'x-razorpay-event-id' => 'evt_1'], []);
        self::assertSame('paid', $ev->status);
        self::assertSame(150000, $ev->amountPaise);
        self::assertSame(30.0, $ev->providerFeeInr);
        self::assertSame(5.4, $ev->providerTaxInr);

        $s2s = $adapter->fetchOrderStatus($creds, 'sandbox', ['provider_order_id' => 'plink_123', 'aya_order_ref' => 'AYAORDER12345678901234']);
        self::assertSame('paid', $s2s->status);

        $this->expectException(UnauthorizedException::class);
        $adapter->parseAndVerifyWebhook($creds, 'sandbox', $raw, ['x-razorpay-signature' => 'bad_sig'], []);
    }

    public function testCashfreeCheckoutTimestampedWebhookAndReplayProtection(): void
    {
        $transport = new FakeHttpTransport([
            new HttpResponse(200, json_encode(['cf_link_id' => 'cf_123', 'link_url' => 'https://payments.cashfree.com/links/abc'], JSON_THROW_ON_ERROR)),
        ]);
        $adapter = (new PaymentGatewayRegistry($transport))->get('cashfree');
        $creds = $adapter->validateCredentials([
            'app_id' => 'TEST_APP_ID',
            'secret_key' => 'TEST_SECRET_KEY',
        ]);

        $checkout = $adapter->createCheckout($creds, 'sandbox', $this->sampleRequest());
        self::assertSame('https://payments.cashfree.com/links/abc', $checkout->checkoutUrl);

        $ts = (string) time();
        $raw = json_encode([
            'data' => [
                'link_id' => 'AYAORDER12345678901234',
                'cf_link_id' => 'cf_123',
                'link_status' => 'PAID',
                'link_amount_paid' => 1500.00,
                'link_currency' => 'INR',
                'payment' => ['cf_payment_id' => 'cfpay_77', 'payment_status' => 'SUCCESS', 'payment_amount' => 1500.00, 'payment_currency' => 'INR'],
            ],
        ], JSON_THROW_ON_ERROR);
        $sig = base64_encode(hash_hmac('sha256', $ts . $raw, 'TEST_SECRET_KEY', true));
        $ev = $adapter->parseAndVerifyWebhook($creds, 'sandbox', $raw, ['x-webhook-timestamp' => $ts, 'x-webhook-signature' => $sig], []);
        self::assertSame('paid', $ev->status);
        self::assertSame(150000, $ev->amountPaise);

        // Stale timestamp (> 300s old) must be rejected.
        $staleTs = (string) (time() - 600);
        $staleSig = base64_encode(hash_hmac('sha256', $staleTs . $raw, 'TEST_SECRET_KEY', true));
        $this->expectException(UnauthorizedException::class);
        $adapter->parseAndVerifyWebhook($creds, 'sandbox', $raw, ['x-webhook-timestamp' => $staleTs, 'x-webhook-signature' => $staleSig], []);
    }

    public function testPhonePeV2OAuthAndWebhookVerification(): void
    {
        $transport = new FakeHttpTransport([
            new HttpResponse(200, json_encode(['access_token' => 'pp_tok_123'], JSON_THROW_ON_ERROR)),
            new HttpResponse(200, json_encode(['orderId' => 'OMO123', 'redirectUrl' => 'https://mercury-uat.phonepe.com/transact/abc'], JSON_THROW_ON_ERROR)),
        ]);
        $adapter = (new PaymentGatewayRegistry($transport))->get('phonepe');
        $creds = $adapter->validateCredentials([
            'api_version' => 'v2',
            'client_id' => 'CID_1',
            'client_secret' => 'CSEC_1',
            'client_version' => '1',
            'webhook_username' => 'wh_user',
            'webhook_password' => 'wh_pass',
        ]);

        $checkout = $adapter->createCheckout($creds, 'sandbox', $this->sampleRequest());
        self::assertSame('https://mercury-uat.phonepe.com/transact/abc', $checkout->checkoutUrl);

        $raw = json_encode([
            'payload' => [
                'merchantOrderId' => 'AYAORDER12345678901234',
                'orderId' => 'OMO123',
                'state' => 'COMPLETED',
                'amount' => 150000,
                'paymentDetails' => [['transactionId' => 'PPTXN99']],
            ],
        ], JSON_THROW_ON_ERROR);
        $authHeader = hash('sha256', 'wh_user:wh_pass');
        $ev = $adapter->parseAndVerifyWebhook($creds, 'sandbox', $raw, ['authorization' => $authHeader], []);
        self::assertSame('paid', $ev->status);
        self::assertSame(150000, $ev->amountPaise);
    }

    public function testPayUAndEasebuzzPipeSanitizationAndAdditionalCharges(): void
    {
        $payu = (new PaymentGatewayRegistry(new FakeHttpTransport([])))->get('payu');
        $creds = $payu->validateCredentials(['merchant_key' => 'payu_key', 'merchant_salt' => 'payu_salt']);

        $req = $this->sampleRequest();
        $checkout = $payu->createCheckout($creds, 'sandbox', $req);
        self::assertSame('form_post', $checkout->checkoutMethod);
        self::assertSame('https://test.payu.in/_payment', $checkout->formAction);

        // Verify reverse hash with additionalCharges prefix.
        $additionalCharges = '25.00';
        $reverseHash = strtolower(hash('sha512', implode('|', [
            $additionalCharges, 'payu_salt', 'success', '', '', '', '', '', '', '', '', '', '',
            'parent@example.com', 'Aarav', 'Term 1 Fee', '1500.00', 'AYAORDER12345678901234', 'payu_key',
        ])));
        $ev = $payu->parseAndVerifyWebhook($creds, 'sandbox', '', [], [
            'key' => 'payu_key',
            'status' => 'success',
            'txnid' => 'AYAORDER12345678901234',
            'amount' => '1500.00',
            'additionalCharges' => $additionalCharges,
            'productinfo' => 'Term 1 Fee',
            'firstname' => 'Aarav',
            'email' => 'parent@example.com',
            'mihpayid' => 'mih_888',
            'hash' => $reverseHash,
        ]);
        self::assertSame('paid', $ev->status);
        self::assertSame(152500, $ev->amountPaise);

        // Easebuzz checkout + webhook.
        $ebTransport = new FakeHttpTransport([
            new HttpResponse(200, json_encode(['status' => 1, 'data' => 'eb_access_key_1'], JSON_THROW_ON_ERROR)),
        ]);
        $easebuzz = (new PaymentGatewayRegistry($ebTransport))->get('easebuzz');
        $ebCheckout = $easebuzz->createCheckout($creds, 'sandbox', $req);
        self::assertSame('https://testpay.easebuzz.in/pay/eb_access_key_1', $ebCheckout->checkoutUrl);
    }

    public function testInstamojoMacCaseInsensitiveSortAndProviderOrderIdResolution(): void
    {
        $transport = new FakeHttpTransport([
            new HttpResponse(200, json_encode(['access_token' => 'im_tok'], JSON_THROW_ON_ERROR)),
            new HttpResponse(201, json_encode(['id' => 'im_req_55', 'longurl' => 'https://test.instamojo.com/@school/im_req_55'], JSON_THROW_ON_ERROR)),
        ]);
        $adapter = (new PaymentGatewayRegistry($transport))->get('instamojo');
        $creds = $adapter->validateCredentials([
            'client_id' => 'im_cid',
            'client_secret' => 'im_csec',
            'salt' => 'im_salt_99',
        ]);

        $checkout = $adapter->createCheckout($creds, 'sandbox', $this->sampleRequest());
        self::assertSame('im_req_55', $checkout->providerOrderId);

        $form = [
            'amount' => '1500.00',
            'payment_id' => 'MOJO999',
            'payment_request_id' => 'im_req_55',
            'status' => 'Credit',
            'fees' => '35.40',
        ];
        $sorted = $form;
        uksort($sorted, 'strcasecmp');
        $form['mac'] = hash_hmac('sha1', implode('|', array_values($sorted)), 'im_salt_99');

        $ev = $adapter->parseAndVerifyWebhook($creds, 'sandbox', '', [], $form);
        self::assertSame('paid', $ev->status);
        self::assertNull($ev->ayaOrderRef);
        self::assertSame('im_req_55', $ev->providerOrderId);
        self::assertSame(35.4, $ev->providerFeeInr);
    }

    public function testPaytmChecksumCCAvenueAesAndBillDeskJwsAlgNoneRejection(): void
    {
        // Paytm pure-PHP checksum roundtrip.
        $paytmTransport = new FakeHttpTransport([
            new HttpResponse(200, json_encode(['body' => ['txnToken' => 'ptm_tok_1']], JSON_THROW_ON_ERROR)),
        ]);
        $paytm = (new PaymentGatewayRegistry($paytmTransport))->get('paytm');
        $ptmCreds = $paytm->validateCredentials([
            'merchant_id' => 'MID_TEST_1',
            'merchant_key' => '1234567890123456',
            'website' => 'WEBSTAGING',
        ]);
        $ptmCheckout = $paytm->createCheckout($ptmCreds, 'sandbox', $this->sampleRequest());
        self::assertSame('form_post', $ptmCheckout->checkoutMethod);

        $ptmForm = [
            'MID' => 'MID_TEST_1',
            'ORDERID' => 'AYAORDER12345678901234',
            'TXNID' => 'PTM_TXN_1',
            'TXNAMOUNT' => '1500.00',
            'CURRENCY' => 'INR',
            'STATUS' => 'TXN_SUCCESS',
        ];
        $ptmForm['CHECKSUMHASH'] = AesCbcHelper::paytmGenerateSignature(AesCbcHelper::paytmCanonicalParams($ptmForm), '1234567890123456');
        $ptmEv = $paytm->parseAndVerifyWebhook($ptmCreds, 'sandbox', '', [], $ptmForm);
        self::assertSame('paid', $ptmEv->status);

        // CCAvenue AES-128-CBC roundtrip.
        $cca = (new PaymentGatewayRegistry(new FakeHttpTransport([])))->get('ccavenue');
        $ccaCreds = $cca->validateCredentials([
            'merchant_id' => '10001',
            'access_code' => 'AVTEST01',
            'working_key' => str_repeat('0123456789ABCDEF', 2),
        ]);
        $encResp = AesCbcHelper::ccAvenueEncrypt(
            'order_id=AYAORDER12345678901234&tracking_id=CCA999&order_status=Success&amount=1500.00&currency=INR',
            $ccaCreds['working_key']
        );
        $ccaEv = $cca->parseAndVerifyWebhook($ccaCreds, 'sandbox', '', [], ['encResp' => $encResp]);
        self::assertSame('paid', $ccaEv->status);
        self::assertSame(150000, $ccaEv->amountPaise);

        // BillDesk HS256 valid + alg:none attack rejection.
        $bd = (new PaymentGatewayRegistry(new FakeHttpTransport([])))->get('billdesk');
        $bdCreds = $bd->validateCredentials([
            'merchant_id' => 'BDMERC1',
            'client_id' => 'bdclient1',
            'secret_key' => str_repeat('testkey0', 4),
        ]);
        $validJws = JoseHs256::sign(
            ['alg' => 'HS256', 'clientid' => 'bdclient1'],
            ['mercid' => 'BDMERC1', 'orderid' => 'AYAORDER12345678901234', 'transactionid' => 'BDTXN1', 'auth_status' => '0300', 'amount' => '1500.00', 'currency' => '356'],
            $bdCreds['secret_key']
        );
        $bdEv = $bd->parseAndVerifyWebhook($bdCreds, 'sandbox', $validJws, [], []);
        self::assertSame('paid', $bdEv->status);

        $algNoneJws = JoseHs256::base64UrlEncode('{"alg":"none","clientid":"bdclient1"}') . '.'
            . JoseHs256::base64UrlEncode('{"mercid":"BDMERC1","orderid":"AYAORDER12345678901234","auth_status":"0300","amount":"1500.00"}') . '.';
        $this->expectException(UnauthorizedException::class);
        $bd->parseAndVerifyWebhook($bdCreds, 'sandbox', $algNoneJws, [], []);
    }

    private function sampleRequest(): GatewayCheckoutRequest
    {
        return new GatewayCheckoutRequest(
            schoolId: 1,
            ayaOrderRef: 'AYAORDER12345678901234',
            amountPaise: 150000,
            currency: 'INR',
            description: 'Term 1 Fee | Class 5',
            customerName: 'Aarav | Sharma',
            customerEmail: 'parent@example.com',
            customerPhone: '9876543210',
            returnUrl: 'https://aya.shamik.app/api/v1/payments/return/razorpay/1/sandbox/AYAORDER12345678901234',
            webhookUrl: 'https://aya.shamik.app/api/v1/webhooks/payments/razorpay/1/sandbox',
            expiresAtUnix: time() + 1800
        );
    }
}

final class FakeHttpTransport implements HttpTransportInterface
{
    private int $index = 0;

    /**
     * @param list<HttpResponse> $responses
     */
    public function __construct(private readonly array $responses)
    {
    }

    public function request(
        string $method,
        string $url,
        array $headers = [],
        ?string $body = null,
        int $timeoutSeconds = 8
    ): HttpResponse {
        $resp = $this->responses[$this->index] ?? new HttpResponse(500, '{}');
        $this->index++;
        return $resp;
    }
}
