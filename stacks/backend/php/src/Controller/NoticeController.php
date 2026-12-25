<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Http\JsonResponse;
use Aya\Http\PaginationHelper;
use Aya\Http\RequestHelper;
use Aya\Service\NoticeService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;

final class NoticeController
{
    public function __construct(
        private readonly NoticeService $noticeService
    ) {
    }

    public function index(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $query = $request->getQueryParams();
        $includeExpiredRaw = is_string($query['include_expired'] ?? null) ? strtolower(trim($query['include_expired'])) : 'false';
        $includeExpired = in_array($includeExpiredRaw, ['true', '1', 'yes'], true);

        $payload = $this->noticeService->listNotices($session, $includeExpired);
        $page = PaginationHelper::parse($request);
        /** @var list<array<string, mixed>> $notices */
        $notices = $payload['notices'];
        $sliced = PaginationHelper::slice(
            $notices,
            $page['limit'],
            $page['cursor'],
            static fn (array $item): int => (int) ($item['notice_id'] ?? 0)
        );
        $payload['notices'] = $sliced['items'];
        $payload['meta'] = $sliced['meta'];
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array<string, string> $args
     */
    public function show(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $noticeId = RequestHelper::requirePositiveIntArg($args, 'notice_id');

        $payload = $this->noticeService->getNotice($session, $noticeId);
        return JsonResponse::ok($response, $payload);
    }

    public function store(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);

        $payload = $this->noticeService->createNotice($session, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function markRead(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $noticeId = RequestHelper::requirePositiveIntArg($args, 'notice_id');
        return JsonResponse::ok($response, $this->noticeService->markNoticeRead($session, $noticeId));
    }

    /**
     * @param array<string, string> $args
     */
    public function acknowledge(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $noticeId = RequestHelper::requirePositiveIntArg($args, 'notice_id');
        return JsonResponse::ok($response, $this->noticeService->acknowledgeNotice($session, $noticeId));
    }

    /**
     * @param array<string, string> $args
     */
    public function remind(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $noticeId = RequestHelper::requirePositiveIntArg($args, 'notice_id');
        return JsonResponse::ok($response, $this->noticeService->remindUnseenNotice($session, $noticeId));
    }
}
