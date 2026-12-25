<?php

declare(strict_types=1);

namespace Aya\Payment;

final readonly class GatewayCheckoutResponse
{
    /**
     * @param 'redirect'|'form_post' $checkoutMethod
     * @param array<string, string>|null $formFields
     */
    public function __construct(
        public string $providerOrderId,
        public string $checkoutMethod,
        public ?string $checkoutUrl = null,
        public ?string $formAction = null,
        public ?array $formFields = null
    ) {
    }
}
