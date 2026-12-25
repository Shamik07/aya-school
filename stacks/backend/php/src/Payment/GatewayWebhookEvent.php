<?php

declare(strict_types=1);

namespace Aya\Payment;

final readonly class GatewayWebhookEvent
{
    /**
     * @param 'paid'|'pending'|'failed' $status
     * @param array<string, mixed> $rawPayload
     */
    public function __construct(
        public string $eventId,
        public string $status,
        public int $amountPaise,
        public string $currency,
        public ?string $ayaOrderRef,
        public ?string $providerOrderId,
        public string $providerPaymentId,
        public ?string $utrOrRef = null,
        public ?float $providerFeeInr = null,
        public ?float $providerTaxInr = null,
        public array $rawPayload = []
    ) {
    }
}
