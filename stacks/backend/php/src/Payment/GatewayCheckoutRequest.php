<?php

declare(strict_types=1);

namespace Aya\Payment;

final readonly class GatewayCheckoutRequest
{
    public function __construct(
        public int $schoolId,
        public string $ayaOrderRef,
        public int $amountPaise,
        public string $currency,
        public string $description,
        public string $customerName,
        public string $customerEmail,
        public string $customerPhone,
        public string $returnUrl,
        public string $webhookUrl,
        public int $expiresAtUnix
    ) {
    }

    public function amountRupeesFormatted(): string
    {
        return number_format($this->amountPaise / 100, 2, '.', '');
    }
}
