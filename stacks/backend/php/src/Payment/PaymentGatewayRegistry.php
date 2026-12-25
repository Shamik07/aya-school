<?php

declare(strict_types=1);

namespace Aya\Payment;

use Aya\Exception\ValidationException;
use Aya\Payment\Adapters\BillDeskAdapter;
use Aya\Payment\Adapters\CashfreeAdapter;
use Aya\Payment\Adapters\CCAvenueAdapter;
use Aya\Payment\Adapters\EasebuzzAdapter;
use Aya\Payment\Adapters\InstamojoAdapter;
use Aya\Payment\Adapters\PaytmAdapter;
use Aya\Payment\Adapters\PayUAdapter;
use Aya\Payment\Adapters\PhonePeAdapter;
use Aya\Payment\Adapters\RazorpayAdapter;

/**
 * Registry of all 9 supported Bharatiya payment gateway adapters.
 */
final class PaymentGatewayRegistry
{
    /** @var array<string, PaymentGatewayAdapterInterface> */
    private array $adapters = [];

    public function __construct(?HttpTransportInterface $http = null)
    {
        $transport = $http ?? new CurlHttpTransport();
        $list = [
            new RazorpayAdapter($transport),
            new CashfreeAdapter($transport),
            new PhonePeAdapter($transport),
            new PayUAdapter($transport),
            new EasebuzzAdapter($transport),
            new InstamojoAdapter($transport),
            new PaytmAdapter($transport),
            new CCAvenueAdapter($transport),
            new BillDeskAdapter($transport),
        ];

        foreach ($list as $adapter) {
            $this->adapters[$adapter->providerKey()] = $adapter;
        }
    }

    public function has(string $provider): bool
    {
        return isset($this->adapters[strtolower(trim($provider))]);
    }

    public function get(string $provider): PaymentGatewayAdapterInterface
    {
        $key = strtolower(trim($provider));
        if (!isset($this->adapters[$key])) {
            throw new ValidationException([
                'provider' => 'Unsupported payment gateway provider: ' . $provider,
            ]);
        }
        return $this->adapters[$key];
    }

    /**
     * @return list<array<string, mixed>>
     */
    public function listProviders(): array
    {
        $out = [];
        foreach ($this->adapters as $adapter) {
            $out[] = $adapter->metadata();
        }
        return $out;
    }
}
