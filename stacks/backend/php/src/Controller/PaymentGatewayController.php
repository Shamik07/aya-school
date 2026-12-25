<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Service\PaymentGatewayService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;

final class PaymentGatewayController
{
    public function __construct(
        private readonly PaymentGatewayService $service
    ) {
    }

    public function listProviders(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        RequestHelper::session($request);
        return JsonResponse::ok($response, $this->service->listProviders());
    }

    public function getConfig(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->service->getGatewayConfig($session));
    }

    public function updateConfig(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->service->updateGatewayConfig($session, $body));
    }

    public function testConfig(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->service->testGatewayConfig($session));
    }

    /**
     * @param array<string, string> $args
     */
    public function createFeeCheckout(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $feeStudentId = RequestHelper::requirePositiveIntArg($args, 'fee_student_id');
        $rawBody = trim((string) $request->getBody());
        $body = $rawBody !== '' ? RequestHelper::jsonBody($request) : [];
        return JsonResponse::ok($response, $this->service->createFeeGatewayCheckout($session, $feeStudentId, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function getOrderStatus(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $orderRef = trim((string) ($args['order_ref'] ?? ''));
        return JsonResponse::ok($response, $this->service->syncOrderStatus($session, $orderRef, false));
    }

    /**
     * @param array<string, string> $args
     */
    public function syncOrderStatus(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $orderRef = trim((string) ($args['order_ref'] ?? ''));
        return JsonResponse::ok($response, $this->service->syncOrderStatus($session, $orderRef, true));
    }

    public function listOrders(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $status = RequestHelper::optionalStringQuery($request, 'status');
        return JsonResponse::ok($response, $this->service->listGatewayOrders($session, $status));
    }

    /**
     * @param array<string, string> $args
     */
    public function createPublicPaymentLink(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $feeStudentId = RequestHelper::requirePositiveIntArg($args, 'fee_student_id');
        return JsonResponse::ok($response, $this->service->createPublicFeePaymentLink($session, $feeStudentId), 201);
    }

    public function reconcileSettlements(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->service->reconcileSettlementBatch($session, $body));
    }

    public function exportSettlementsTallyCsv(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $from = RequestHelper::optionalStringQuery($request, 'from');
        $to = RequestHelper::optionalStringQuery($request, 'to');
        $utr = RequestHelper::optionalStringQuery($request, 'settlement_utr');
        $csv = $this->service->exportSettlementTallyCsv($session, $from, $to, $utr);

        $response->getBody()->write($csv);
        return $response
            ->withStatus(200)
            ->withHeader('Content-Type', 'text/csv; charset=utf-8')
            ->withHeader('Content-Disposition', 'attachment; filename="aya-gateway-settlements-tally.csv"')
            ->withHeader('Cache-Control', 'no-store');
    }

    /**
     * @param array<string, string> $args
     */
    public function providerWebhook(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $provider = (string) ($args['provider'] ?? '');
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $environment = (string) ($args['environment'] ?? 'production');

        $stream = $request->getBody();
        if ($stream->isSeekable()) {
            $stream->rewind();
        }
        $rawBody = (string) $stream;

        $headers = [];
        foreach ($request->getHeaders() as $name => $values) {
            $headers[strtolower((string) $name)] = implode(', ', $values);
        }
        $parsedBody = $request->getParsedBody();
        $form = is_array($parsedBody) ? $parsedBody : [];

        return JsonResponse::ok(
            $response,
            $this->service->handleProviderWebhook($provider, $schoolId, $environment, $rawBody, $headers, $form)
        );
    }

    /**
     * @param array<string, string> $args
     */
    public function paymentReturn(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $provider = (string) ($args['provider'] ?? '');
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $environment = (string) ($args['environment'] ?? 'production');
        $orderRef = (string) ($args['order_ref'] ?? '');

        $redirectUrl = $this->service->handlePaymentReturn($provider, $schoolId, $environment, $orderRef);

        return $response
            ->withStatus(303)
            ->withHeader('Location', $redirectUrl)
            ->withHeader('Cache-Control', 'no-store');
    }

    /**
     * @param array<string, string> $args
     */
    public function checkoutRedirect(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        // Ignore HEAD probes so link-preview crawlers never burn single-use redirect tokens.
        if (strtoupper($request->getMethod()) === 'HEAD') {
            return $response->withStatus(200)->withHeader('Cache-Control', 'no-store');
        }

        $token = (string) ($args['redirect_token'] ?? '');
        $rendered = $this->service->renderCheckoutRedirectHtml($token);

        $response->getBody()->write($rendered['html']);
        return $response
            ->withStatus(200)
            ->withHeader('Content-Type', 'text/html; charset=utf-8')
            ->withHeader('Content-Security-Policy', $rendered['csp'])
            ->withHeader('X-Frame-Options', 'DENY')
            ->withHeader('Referrer-Policy', 'no-referrer')
            ->withHeader('Cache-Control', 'no-store');
    }

    /**
     * @param array<string, string> $args
     */
    public function publicPaymentPage(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $token = (string) ($args['token'] ?? '');
        $html = $this->service->renderPublicFeePaymentPage($token);

        $response->getBody()->write($html);
        return $response
            ->withStatus(200)
            ->withHeader('Content-Type', 'text/html; charset=utf-8')
            ->withHeader('Content-Security-Policy', "default-src 'none'; style-src 'unsafe-inline'; form-action 'self'; base-uri 'none'; frame-ancestors 'none'")
            ->withHeader('X-Content-Type-Options', 'nosniff')
            ->withHeader('X-Frame-Options', 'DENY')
            ->withHeader('Referrer-Policy', 'no-referrer')
            ->withHeader('Cache-Control', 'no-store');
    }

    /**
     * @param array<string, string> $args
     */
    public function startPublicPaymentCheckout(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $token = (string) ($args['token'] ?? '');
        $checkoutUrl = $this->service->startPublicFeePaymentCheckout($token);

        return $response
            ->withStatus(303)
            ->withHeader('Location', $checkoutUrl)
            ->withHeader('Cache-Control', 'no-store');
    }
}
