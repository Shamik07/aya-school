<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Exception\UnauthorizedException;
use Aya\Http\JsonResponse;
use Aya\Http\PaginationHelper;
use Aya\Http\RequestHelper;
use Aya\Security\AuthContextService;
use Aya\Service\DmsService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;
use Slim\Psr7\Stream;

final class DmsController
{
    public function __construct(
        private readonly DmsService $dmsService,
        private readonly ?AuthContextService $authService = null
    ) {
    }

    public function listFolders(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $parentFolderId = RequestHelper::optionalPositiveIntQuery($request, 'parent_folder_id');
        $category = RequestHelper::optionalStringQuery($request, 'category');

        $payload = $this->dmsService->listFolders($session, $parentFolderId, $category);
        return JsonResponse::ok($response, $payload);
    }

    public function createFolder(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);

        $payload = $this->dmsService->createFolder($session, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateFolder(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $folderId = RequestHelper::requirePositiveIntArg($args, 'folder_id');
        $body = RequestHelper::jsonBody($request);

        $payload = $this->dmsService->updateFolder($session, $folderId, $body);
        return JsonResponse::ok($response, $payload);
    }

    public function listDocuments(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $folderId = RequestHelper::optionalPositiveIntQuery($request, 'folder_id');
        $category = RequestHelper::optionalStringQuery($request, 'category');
        $entityType = RequestHelper::optionalStringQuery($request, 'entity_type');
        $entityId = RequestHelper::optionalPositiveIntQuery($request, 'entity_id');
        $queryText = RequestHelper::optionalStringQuery($request, 'q');
        $includeLegacy = RequestHelper::optionalBoolQuery($request, 'include_legacy', false);
        $verificationStatus = RequestHelper::optionalStringQuery($request, 'verification_status');

        $payload = $this->dmsService->listDocuments(
            $session,
            $folderId,
            $category,
            $entityType,
            $entityId,
            $queryText,
            $includeLegacy,
            $verificationStatus
        );
        $page = PaginationHelper::parse($request);
        /** @var list<array<string, mixed>> $docs */
        $docs = $payload['documents'];
        $sliced = PaginationHelper::slice(
            $docs,
            $page['limit'],
            $page['cursor'],
            static fn (array $item): int => (int) ($item['document_id'] ?? 0)
        );
        $payload['documents'] = $sliced['items'];
        $payload['meta'] = $sliced['meta'];
        return JsonResponse::ok($response, $payload);
    }

    public function createDocument(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $upload = RequestHelper::multipartUpload($request, 'file');

        $payload = $this->dmsService->createDocument($session, $upload['file'], $upload['fields']);
        return JsonResponse::ok($response, $payload, 201);
    }

    public function batchCreateDocuments(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $upload = RequestHelper::multipartBatchUpload($request, 'files');

        $payload = $this->dmsService->batchCreateDocuments($session, $upload['files'], $upload['fields']);
        return JsonResponse::ok($response, $payload, 201);
    }

    public function batchMoveDocuments(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);

        $payload = $this->dmsService->batchMoveDocuments($session, $body);
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array<string, string> $args
     */
    public function showDocument(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $documentId = RequestHelper::requirePositiveIntArg($args, 'document_id');

        $payload = $this->dmsService->getDocument($session, $documentId, true);
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateDocument(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $documentId = RequestHelper::requirePositiveIntArg($args, 'document_id');
        $body = RequestHelper::jsonBody($request);

        $payload = $this->dmsService->updateDocument($session, $documentId, $body);
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteDocument(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $documentId = RequestHelper::requirePositiveIntArg($args, 'document_id');

        $payload = $this->dmsService->deleteDocument($session, $documentId);
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array<string, string> $args
     */
    public function addVersion(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $documentId = RequestHelper::requirePositiveIntArg($args, 'document_id');
        $upload = RequestHelper::multipartUpload($request, 'file');

        $payload = $this->dmsService->addVersion($session, $documentId, $upload['file']);
        return JsonResponse::ok($response, $payload, 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function downloadDocument(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $documentId = RequestHelper::requirePositiveIntArg($args, 'document_id');
        $versionId = RequestHelper::optionalPositiveIntQuery($request, 'version_id');

        $download = $this->dmsService->openDownloadStream($session, $documentId, $versionId, 'download');
        return $this->streamBinaryResponse($response, $download, 'attachment');
    }

    /**
     * Inline authenticated OR presign-token preview (`Content-Disposition: inline`).
     *
     * @param array<string, string> $args
     */
    public function previewDocument(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $documentId = RequestHelper::requirePositiveIntArg($args, 'document_id');
        $presignToken = RequestHelper::optionalStringQuery($request, 'presign_token');

        if ($presignToken !== null) {
            $preview = $this->dmsService->openPresignedPreviewStream($documentId, $presignToken);
            return $this->streamBinaryResponse($response, $preview, 'inline');
        }

        $authHeader = trim($request->getHeaderLine('Authorization'));
        if ($authHeader === '' || !preg_match('/^Bearer\s+(\S+)$/i', $authHeader, $m)) {
            throw new UnauthorizedException('unauthenticated', 'Missing or malformed Authorization Bearer header');
        }
        if ($this->authService === null) {
            throw new UnauthorizedException('unauthenticated', 'Authentication service unavailable');
        }

        $session = $this->authService->authenticateBearerToken($m[1]);
        $versionId = RequestHelper::optionalPositiveIntQuery($request, 'version_id');
        $preview = $this->dmsService->openDownloadStream($session, $documentId, $versionId, 'view');

        return $this->streamBinaryResponse($response, $preview, 'inline');
    }

    /**
     * @param array<string, string> $args
     */
    public function presignDocument(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $documentId = RequestHelper::requirePositiveIntArg($args, 'document_id');
        $versionId = RequestHelper::optionalPositiveIntQuery($request, 'version_id');

        $payload = $this->dmsService->presignDocument($session, $documentId, $versionId);
        return JsonResponse::ok($response, $payload);
    }

    public function listRequirements(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $targetRole = RequestHelper::optionalStringQuery($request, 'target_role');
        $classId = RequestHelper::optionalPositiveIntQuery($request, 'school_class_id');
        $deptScope = RequestHelper::optionalStringQuery($request, 'department_scope');

        return JsonResponse::ok($response, $this->dmsService->listRequirements($session, $targetRole, $classId, $deptScope));
    }

    public function createRequirement(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);

        return JsonResponse::ok($response, $this->dmsService->createRequirement($session, $body), 201);
    }

    public function verificationQueue(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->dmsService->getVerificationQueue($session));
    }

    /**
     * @param array<string, string> $args
     */
    public function verifyDocument(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $documentId = RequestHelper::requirePositiveIntArg($args, 'document_id');
        $body = RequestHelper::jsonBody($request);

        return JsonResponse::ok($response, $this->dmsService->verifyDocument($session, $documentId, $body));
    }

    public function listCustody(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $status = RequestHelper::optionalStringQuery($request, 'custody_status');
        $ownerType = RequestHelper::optionalStringQuery($request, 'owner_entity_type');
        $ownerId = RequestHelper::optionalPositiveIntQuery($request, 'owner_entity_id');

        return JsonResponse::ok($response, $this->dmsService->listCustody($session, $status, $ownerType, $ownerId));
    }

    public function createCustody(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);

        return JsonResponse::ok($response, $this->dmsService->createCustody($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateCustody(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $custodyId = RequestHelper::requirePositiveIntArg($args, 'custody_id');
        $body = RequestHelper::jsonBody($request);

        return JsonResponse::ok($response, $this->dmsService->updateCustody($session, $custodyId, $body));
    }

    public function listDispatch(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $direction = RequestHelper::optionalStringQuery($request, 'direction');
        $status = RequestHelper::optionalStringQuery($request, 'status');
        $academicYear = RequestHelper::optionalStringQuery($request, 'academic_year');

        return JsonResponse::ok($response, $this->dmsService->listDispatch($session, $direction, $status, $academicYear));
    }

    public function createDispatch(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);

        return JsonResponse::ok($response, $this->dmsService->createDispatch($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateDispatch(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $dispatchId = RequestHelper::requirePositiveIntArg($args, 'dispatch_id');
        $body = RequestHelper::jsonBody($request);

        return JsonResponse::ok($response, $this->dmsService->updateDispatch($session, $dispatchId, $body));
    }

    public function generateRecord(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);

        return JsonResponse::ok($response, $this->dmsService->generateOfficialRecord($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function verifyPublicToken(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $token = $args['verification_token'] ?? '';
        return JsonResponse::ok($response, $this->dmsService->verifyGeneratedTokenPublic($token));
    }

    public function expiringDocuments(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $withinDays = RequestHelper::optionalPositiveIntQuery($request, 'within_days') ?? 30;

        return JsonResponse::ok($response, $this->dmsService->listExpiringDocuments($session, $withinDays));
    }

    /**
     * @param array<string, string> $args
     */
    public function addLink(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $documentId = RequestHelper::requirePositiveIntArg($args, 'document_id');
        $body = RequestHelper::jsonBody($request);

        $result = $this->dmsService->addLink($session, $documentId, $body);
        return JsonResponse::ok($response, $result['payload'], $result['created'] ? 201 : 200);
    }

    /**
     * @param array<string, string> $args
     */
    public function removeLink(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $documentId = RequestHelper::requirePositiveIntArg($args, 'document_id');
        $linkId = RequestHelper::requirePositiveIntArg($args, 'link_id');

        $payload = $this->dmsService->removeLink($session, $documentId, $linkId);
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array{stream: resource, mime_type: string, byte_size: int, filename: string, sha256: string} $payload
     */
    private function streamBinaryResponse(ResponseInterface $response, array $payload, string $disposition): ResponseInterface
    {
        $bodyStream = new Stream($payload['stream']);

        return $response
            ->withStatus(200)
            ->withHeader('Content-Type', $payload['mime_type'])
            ->withHeader('Content-Length', (string) $payload['byte_size'])
            ->withHeader('X-Content-Type-Options', 'nosniff')
            ->withHeader('Content-Disposition', $disposition . '; filename="' . $payload['filename'] . '"')
            ->withHeader('ETag', '"' . $payload['sha256'] . '"')
            ->withHeader('Cache-Control', 'private, no-store')
            ->withBody($bodyStream);
    }
}
