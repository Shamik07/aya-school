<?php

declare(strict_types=1);

namespace Aya\Payment;

interface PaymentGatewayAdapterInterface
{
    public function providerKey(): string;

    /**
     * Provider catalog metadata for dynamic Flutter settings rendering.
     *
     * @return array<string, mixed>
     */
    public function metadata(): array;

    /**
     * Allowed HTTPS form-POST origins per environment for `form_post` providers.
     *
     * @return list<string>
     */
    public function allowedFormOrigins(string $environment): array;

    /**
     * Validate and normalize credential key/value pairs.
     *
     * @param array<string, mixed> $input
     * @return array<string, string>
     */
    public function validateCredentials(array $input): array;

    /**
     * Non-mutating credential check (`live_api` ping or `credential_probe`).
     *
     * @param array<string, string> $creds
     * @return array{ok: bool, mode: 'live_api'|'credential_probe', message: string}
     */
    public function testConnection(array $creds, string $environment): array;

    /**
     * Create a hosted checkout link or signed form-POST payload.
     *
     * @param array<string, string> $creds
     */
    public function createCheckout(
        array $creds,
        string $environment,
        GatewayCheckoutRequest $req
    ): GatewayCheckoutResponse;

    /**
     * Cryptographically verify and parse an inbound provider webhook.
     *
     * @param array<string, string> $creds
     * @param array<string, string> $headers Lowercased header keys
     * @param array<string, mixed> $form Parsed POST form parameters
     */
    public function parseAndVerifyWebhook(
        array $creds,
        string $environment,
        string $rawBody,
        array $headers,
        array $form
    ): GatewayWebhookEvent;

    /**
     * Server-to-server authoritative order status fetch (self-healing sync & return-URL verification).
     *
     * @param array<string, string> $creds
     * @param array<string, mixed> $orderRow
     */
    public function fetchOrderStatus(
        array $creds,
        string $environment,
        array $orderRow
    ): GatewayWebhookEvent;
}
