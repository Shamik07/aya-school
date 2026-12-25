<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Exception\ValidationException;
use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Service\Stage4MessagingSocialService;
use Aya\Service\Stage4MicrositeTransitOpsService;
use JsonException;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;

final class Stage4Controller
{
    public function __construct(
        private readonly Stage4MessagingSocialService $socialService,
        private readonly Stage4MicrositeTransitOpsService $micrositeTransitService
    ) {
    }

    // -------------------------------------------------------------------------
    // S4.1 — Shared Self-Hosted 12-Context Thread Engine (`/api/v1/threads*`)
    // -------------------------------------------------------------------------

    public function listThreads(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $contextType = RequestHelper::optionalStringQuery($request, 'context_type');
        return JsonResponse::ok($response, $this->socialService->listThreads($session, $contextType));
    }

    public function createThread(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->socialService->createThread($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function listThreadMessages(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $contextType = $this->requireStringArg($args, 'context_type');
        $contextId = RequestHelper::requirePositiveIntArg($args, 'context_id');
        $afterId = $this->optionalNonNegativeIntQuery($request, 'after_id', 0);
        $limit = RequestHelper::optionalPositiveIntQuery($request, 'limit') ?? 50;
        return JsonResponse::ok(
            $response,
            $this->socialService->listThreadMessages($session, $contextType, $contextId, $afterId, $limit)
        );
    }

    /**
     * @param array<string, string> $args
     */
    public function postThreadMessage(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $contextType = $this->requireStringArg($args, 'context_type');
        $contextId = RequestHelper::requirePositiveIntArg($args, 'context_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok(
            $response,
            $this->socialService->postThreadMessage($session, $contextType, $contextId, $body),
            201
        );
    }

    /**
     * @param array<string, string> $args
     */
    public function moderateThread(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $contextType = $this->requireStringArg($args, 'context_type');
        $contextId = RequestHelper::requirePositiveIntArg($args, 'context_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok(
            $response,
            $this->socialService->moderateThread($session, $contextType, $contextId, $body)
        );
    }

    // -------------------------------------------------------------------------
    // S4.2 — Clubs (5-Tab) & Events (5-Tab + Itineraries & DMS Galleries) Hubs
    // -------------------------------------------------------------------------

    public function listClubs(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->socialService->listClubs($session));
    }

    /**
     * @param array<string, string> $args
     */
    public function getClub(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $clubId = RequestHelper::requirePositiveIntArg($args, 'club_id');
        return JsonResponse::ok($response, $this->socialService->getClub($session, $clubId));
    }

    public function createClub(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->socialService->createClub($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateClub(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $clubId = RequestHelper::optionalPositiveIntArg($args, 'club_id')
            ?? $this->requireBodyId($body, ['club_id']);
        return JsonResponse::ok($response, $this->socialService->updateClub($session, $clubId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteClub(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $clubId = RequestHelper::optionalPositiveIntArg($args, 'club_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'club_id')
            ?? $this->requireBodyId($body, ['club_id']);
        return JsonResponse::ok($response, $this->socialService->deleteClub($session, $clubId));
    }

    /**
     * @param array<string, string> $args
     */
    public function joinClub(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $clubId = RequestHelper::requirePositiveIntArg($args, 'club_id');
        $body = $this->optionalJsonBody($request);
        return JsonResponse::ok($response, $this->socialService->joinClub($session, $clubId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function removeClubMember(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $clubId = RequestHelper::requirePositiveIntArg($args, 'club_id');
        $primeId = RequestHelper::requirePositiveIntArg($args, 'prime_id');
        return JsonResponse::ok($response, $this->socialService->removeClubMember($session, $clubId, $primeId));
    }

    public function listEvents(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $clubId = RequestHelper::optionalPositiveIntQuery($request, 'club_id');
        return JsonResponse::ok($response, $this->socialService->listEvents($session, $clubId));
    }

    /**
     * @param array<string, string> $args
     */
    public function getEvent(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $eventId = RequestHelper::requirePositiveIntArg($args, 'event_id');
        return JsonResponse::ok($response, $this->socialService->getEvent($session, $eventId));
    }

    public function createEvent(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->socialService->createEvent($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateEvent(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $eventId = RequestHelper::optionalPositiveIntArg($args, 'event_id')
            ?? $this->requireBodyId($body, ['event_id']);
        return JsonResponse::ok($response, $this->socialService->updateEvent($session, $eventId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteEvent(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $eventId = RequestHelper::optionalPositiveIntArg($args, 'event_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'event_id')
            ?? $this->requireBodyId($body, ['event_id']);
        return JsonResponse::ok($response, $this->socialService->deleteEvent($session, $eventId));
    }

    /**
     * @param array<string, string> $args
     */
    public function rsvpEvent(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $eventId = RequestHelper::requirePositiveIntArg($args, 'event_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->socialService->rsvpEvent($session, $eventId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function createEventItinerary(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $eventId = RequestHelper::requirePositiveIntArg($args, 'event_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->socialService->createEventItinerary($session, $eventId, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateEventItinerary(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $eventId = RequestHelper::requirePositiveIntArg($args, 'event_id');
        $body = RequestHelper::jsonBody($request);
        $itineraryId = RequestHelper::optionalPositiveIntArg($args, 'itinerary_id')
            ?? $this->requireBodyId($body, ['itinerary_id', 'event_itinerary_id']);
        return JsonResponse::ok($response, $this->socialService->updateEventItinerary($session, $eventId, $itineraryId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteEventItinerary(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $eventId = RequestHelper::requirePositiveIntArg($args, 'event_id');
        $body = $this->optionalJsonBody($request);
        $itineraryId = RequestHelper::optionalPositiveIntArg($args, 'itinerary_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'itinerary_id')
            ?? $this->requireBodyId($body, ['itinerary_id', 'event_itinerary_id']);
        return JsonResponse::ok($response, $this->socialService->deleteEventItinerary($session, $eventId, $itineraryId));
    }

    // -------------------------------------------------------------------------
    // S4.3 — Discussion Polls (`ReviewDiscuss`) & Flip-News Newspaper
    // -------------------------------------------------------------------------

    public function listDiscussions(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $category = RequestHelper::optionalStringQuery($request, 'category');
        $favoritesOnly = RequestHelper::optionalBoolQuery($request, 'favorites_only', false);
        $flaggedOnly = RequestHelper::optionalBoolQuery($request, 'flagged_only', false);
        return JsonResponse::ok(
            $response,
            $this->socialService->listDiscussions($session, $category, $favoritesOnly, $flaggedOnly)
        );
    }

    public function listFlaggedDiscussions(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $category = RequestHelper::optionalStringQuery($request, 'category');
        return JsonResponse::ok(
            $response,
            $this->socialService->listDiscussions($session, $category, false, true)
        );
    }

    /**
     * @param array<string, string> $args
     */
    public function getDiscussion(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $discussId = RequestHelper::requirePositiveIntArg($args, 'discuss_id');
        return JsonResponse::ok($response, $this->socialService->getDiscussion($session, $discussId));
    }

    public function createDiscussion(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->socialService->createDiscussion($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteDiscussion(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $discussId = RequestHelper::optionalPositiveIntArg($args, 'discuss_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'discuss_id')
            ?? $this->requireBodyId($body, ['discuss_id']);
        return JsonResponse::ok($response, $this->socialService->deleteDiscussion($session, $discussId));
    }

    /**
     * @param array<string, string> $args
     */
    public function voteDiscussionPoll(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $discussId = RequestHelper::requirePositiveIntArg($args, 'discuss_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->socialService->voteDiscussionPoll($session, $discussId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function toggleDiscussionFavorite(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $discussId = RequestHelper::requirePositiveIntArg($args, 'discuss_id');
        $body = $this->optionalJsonBody($request);
        return JsonResponse::ok($response, $this->socialService->toggleDiscussionFavorite($session, $discussId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function flagDiscussion(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $discussId = RequestHelper::requirePositiveIntArg($args, 'discuss_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->socialService->flagDiscussion($session, $discussId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function moderateDiscussion(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $discussId = RequestHelper::requirePositiveIntArg($args, 'discuss_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->socialService->moderateDiscussion($session, $discussId, $body));
    }

    public function listNews(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $edition = RequestHelper::optionalStringQuery($request, 'edition');
        $status = RequestHelper::optionalStringQuery($request, 'status');
        return JsonResponse::ok($response, $this->socialService->listNews($session, $edition, $status));
    }

    /**
     * @param array<string, string> $args
     */
    public function getNewsArticle(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $newsId = RequestHelper::requirePositiveIntArg($args, 'news_id');
        return JsonResponse::ok($response, $this->socialService->getNewsArticle($session, $newsId));
    }

    public function createNews(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->socialService->createNews($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateNews(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $newsId = RequestHelper::optionalPositiveIntArg($args, 'news_id')
            ?? $this->requireBodyId($body, ['news_id']);
        return JsonResponse::ok($response, $this->socialService->updateNews($session, $newsId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteNews(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $newsId = RequestHelper::optionalPositiveIntArg($args, 'news_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'news_id')
            ?? $this->requireBodyId($body, ['news_id']);
        return JsonResponse::ok($response, $this->socialService->deleteNews($session, $newsId));
    }

    /**
     * @param array<string, string> $args
     */
    public function moderateNews(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $newsId = RequestHelper::requirePositiveIntArg($args, 'news_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->socialService->moderateNews($session, $newsId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function toggleNewsLike(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $newsId = RequestHelper::requirePositiveIntArg($args, 'news_id');
        return JsonResponse::ok($response, $this->socialService->toggleNewsLike($session, $newsId));
    }

    /**
     * @param array<string, string> $args
     */
    public function toggleNewsFavorite(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $newsId = RequestHelper::requirePositiveIntArg($args, 'news_id');
        return JsonResponse::ok($response, $this->socialService->toggleNewsFavorite($session, $newsId));
    }

    // -------------------------------------------------------------------------
    // S4.4 — 14-Tab Public Microsite, 10 CMS Editors & `Google Schools` Leads
    // -------------------------------------------------------------------------

    /**
     * @param array<string, string> $args
     */
    public function publicMicrosite(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $guestSchoolId = RequestHelper::requirePositiveIntArg($args, 'guest_school_id');
        return JsonResponse::ok($response, $this->micrositeTransitService->getPublicMicrosite($guestSchoolId));
    }

    /**
     * @param array<string, string> $args
     */
    public function submitPublicMicrositeEnquiry(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $guestSchoolId = RequestHelper::requirePositiveIntArg($args, 'guest_school_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok(
            $response,
            $this->micrositeTransitService->createPublicMicrositeEnquiry($guestSchoolId, $body),
            201
        );
    }

    /**
     * @param array<string, string> $args
     */
    public function createGuestSchoolReview(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $guestSchoolId = RequestHelper::requirePositiveIntArg($args, 'guest_school_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok(
            $response,
            $this->micrositeTransitService->createGuestSchoolReview($session, $guestSchoolId, $body),
            201
        );
    }

    /**
     * @param array<string, string> $args
     */
    public function updateMicrositeSection(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $section = $this->requireStringArg($args, 'section');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok(
            $response,
            $this->micrositeTransitService->updateMicrositeSection($session, $schoolId, $section, $body)
        );
    }

    public function listGoogleSchoolLeads(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $city = RequestHelper::optionalStringQuery($request, 'city');
        $status = RequestHelper::optionalStringQuery($request, 'lead_status');
        $q = RequestHelper::optionalStringQuery($request, 'q');
        return JsonResponse::ok($response, $this->micrositeTransitService->listGoogleSchoolLeads($session, $city, $status, $q));
    }

    public function createGoogleSchoolLead(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->micrositeTransitService->createGoogleSchoolLead($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateGoogleSchoolLead(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $leadId = RequestHelper::optionalPositiveIntArg($args, 'lead_id')
            ?? $this->requireBodyId($body, ['lead_id']);
        return JsonResponse::ok($response, $this->micrositeTransitService->updateGoogleSchoolLead($session, $leadId, $body));
    }

    // -------------------------------------------------------------------------
    // S4.5 — $0 Maps Discovery, Bus Fleet CRUD & Opt-In `Locate My Child`
    // -------------------------------------------------------------------------

    public function publicGuestSchoolsMap(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $city = RequestHelper::optionalStringQuery($request, 'city');
        $q = RequestHelper::optionalStringQuery($request, 'q');
        return JsonResponse::ok($response, $this->micrositeTransitService->listGuestSchoolsMap($city, $q));
    }

    public function listBuses(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->micrositeTransitService->listBuses($session));
    }

    /**
     * @param array<string, string> $args
     */
    public function getBus(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $busId = RequestHelper::requirePositiveIntArg($args, 'bus_id');
        return JsonResponse::ok($response, $this->micrositeTransitService->getBus($session, $busId));
    }

    public function createBus(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->micrositeTransitService->createBus($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateBus(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $busId = RequestHelper::optionalPositiveIntArg($args, 'bus_id')
            ?? $this->requireBodyId($body, ['bus_id', 'school_bus_id']);
        return JsonResponse::ok($response, $this->micrositeTransitService->updateBus($session, $busId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteBus(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $busId = RequestHelper::optionalPositiveIntArg($args, 'bus_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'bus_id')
            ?? $this->requireBodyId($body, ['bus_id', 'school_bus_id']);
        return JsonResponse::ok($response, $this->micrositeTransitService->deleteBus($session, $busId));
    }

    /**
     * @param array<string, string> $args
     */
    public function addBusDriver(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $busId = RequestHelper::requirePositiveIntArg($args, 'bus_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->micrositeTransitService->addBusDriver($session, $busId, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function removeBusDriver(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $busId = RequestHelper::requirePositiveIntArg($args, 'bus_id');
        $body = $this->optionalJsonBody($request);
        $driverId = RequestHelper::optionalPositiveIntArg($args, 'driver_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'driver_id')
            ?? $this->requireBodyId($body, ['driver_id', 'school_bus_driver_id']);
        return JsonResponse::ok($response, $this->micrositeTransitService->removeBusDriver($session, $busId, $driverId));
    }

    /**
     * @param array<string, string> $args
     */
    public function addBusStop(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $busId = RequestHelper::requirePositiveIntArg($args, 'bus_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->micrositeTransitService->addBusStop($session, $busId, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function removeBusStop(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $busId = RequestHelper::requirePositiveIntArg($args, 'bus_id');
        $body = $this->optionalJsonBody($request);
        $stopId = RequestHelper::optionalPositiveIntArg($args, 'stop_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'stop_id')
            ?? $this->requireBodyId($body, ['stop_id']);
        return JsonResponse::ok($response, $this->micrositeTransitService->removeBusStop($session, $busId, $stopId));
    }

    /**
     * @param array<string, string> $args
     */
    public function assignBusStudent(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $busId = RequestHelper::requirePositiveIntArg($args, 'bus_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->micrositeTransitService->assignBusStudent($session, $busId, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function removeBusStudent(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $busId = RequestHelper::requirePositiveIntArg($args, 'bus_id');
        $body = $this->optionalJsonBody($request);
        $studentId = RequestHelper::optionalPositiveIntArg($args, 'student_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'student_id')
            ?? $this->requireBodyId($body, ['student_id']);
        return JsonResponse::ok($response, $this->micrositeTransitService->removeBusStudent($session, $busId, $studentId));
    }

    /**
     * @param array<string, string> $args
     */
    public function getStudentLocationConsent(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $studentId = RequestHelper::requirePositiveIntArg($args, 'student_id');
        return JsonResponse::ok($response, $this->micrositeTransitService->getStudentLocationConsent($session, $studentId));
    }

    /**
     * @param array<string, string> $args
     */
    public function updateStudentLocationConsent(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $studentId = RequestHelper::requirePositiveIntArg($args, 'student_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->micrositeTransitService->updateStudentLocationConsent($session, $studentId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function pingBusLocation(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $busId = RequestHelper::requirePositiveIntArg($args, 'bus_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->micrositeTransitService->pingBusLocation($session, $busId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function pingStudentLocation(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $studentId = RequestHelper::requirePositiveIntArg($args, 'student_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->micrositeTransitService->pingStudentLocation($session, $studentId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function locateStudent(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $studentId = RequestHelper::requirePositiveIntArg($args, 'student_id');
        return JsonResponse::ok($response, $this->micrositeTransitService->locateStudent($session, $studentId));
    }

    // -------------------------------------------------------------------------
    // S4.6 — Detailed Medical Emergencies, Multi-Tier Approvals, Support & Diagnostics
    // -------------------------------------------------------------------------

    public function listMedicalEmergencies(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $studentId = RequestHelper::optionalPositiveIntQuery($request, 'student_id');
        $employeeId = RequestHelper::optionalPositiveIntQuery($request, 'employee_id');
        return JsonResponse::ok(
            $response,
            $this->micrositeTransitService->listMedicalEmergencies($session, $studentId, $employeeId)
        );
    }

    /**
     * @param array<string, string> $args
     */
    public function getMedicalEmergencyProfile(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $profileType = $this->requireStringArg($args, 'profile_type');
        $targetId = RequestHelper::requirePositiveIntArg($args, 'target_id');
        return JsonResponse::ok(
            $response,
            $this->micrositeTransitService->getMedicalEmergencyProfile($session, $profileType, $targetId)
        );
    }

    /**
     * @param array<string, string> $args
     */
    public function upsertMedicalEmergencyProfile(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $profileType = isset($args['profile_type']) && trim($args['profile_type']) !== ''
            ? trim($args['profile_type'])
            : (is_string($body['profile_type'] ?? null) && trim($body['profile_type']) !== ''
                ? trim($body['profile_type'])
                : (isset($body['employee_id']) ? 'employee' : 'student'));
        $targetId = RequestHelper::optionalPositiveIntArg($args, 'target_id')
            ?? $this->requireBodyId($body, ['target_id', 'student_id', 'employee_id']);

        $status = strtoupper($request->getMethod()) === 'POST' ? 201 : 200;
        return JsonResponse::ok(
            $response,
            $this->micrositeTransitService->upsertMedicalEmergencyProfile($session, $profileType, $targetId, $body),
            $status
        );
    }

    public function listApprovals(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $tier = RequestHelper::optionalStringQuery($request, 'tier');
        $status = RequestHelper::optionalStringQuery($request, 'status');
        return JsonResponse::ok($response, $this->micrositeTransitService->listApprovals($session, $tier, $status));
    }

    public function createApprovalRequest(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->micrositeTransitService->createApprovalRequest($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function decideApproval(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $tier = $this->requireStringArg($args, 'tier');
        $itemId = RequestHelper::requirePositiveIntArg($args, 'item_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->micrositeTransitService->decideApproval($session, $tier, $itemId, $body));
    }

    public function listSupportDesk(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::optionalPositiveIntQuery($request, 'school_id');
        return JsonResponse::ok($response, $this->micrositeTransitService->listSupportDesk($session, $schoolId));
    }

    public function createSupportDeskTicket(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->micrositeTransitService->createSupportDeskTicket($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateSupportDeskTicket(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $ticketId = RequestHelper::optionalPositiveIntArg($args, 'ticket_id')
            ?? $this->requireBodyId($body, ['ticket_id', 'client_support_id']);
        return JsonResponse::ok($response, $this->micrositeTransitService->updateSupportDeskTicket($session, $ticketId, $body));
    }

    public function diagnostics(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->micrositeTransitService->getDiagnostics($session));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * @param array<string, string> $args
     */
    private function requireStringArg(array $args, string $name): string
    {
        $val = isset($args[$name]) ? trim($args[$name]) : '';
        if ($val === '') {
            throw new ValidationException([$name => "{$name} path parameter is required"]);
        }
        return $val;
    }

    private function optionalNonNegativeIntQuery(ServerRequestInterface $request, string $name, int $default = 0): int
    {
        $query = $request->getQueryParams();
        if (!array_key_exists($name, $query)) {
            return $default;
        }
        $raw = $query[$name];
        if (!is_string($raw) && !is_int($raw)) {
            throw new ValidationException([$name => "{$name} must be a non-negative integer"]);
        }
        $str = trim((string) $raw);
        if ($str === '') {
            return $default;
        }
        if (!ctype_digit($str)) {
            throw new ValidationException([$name => "{$name} must be a non-negative integer"]);
        }
        return (int) $str;
    }

    /**
     * @param array<string, mixed> $body
     * @param list<string> $keys
     */
    private function requireBodyId(array $body, array $keys): int
    {
        foreach ($keys as $key) {
            $val = $body[$key] ?? null;
            if (is_int($val) && $val > 0) {
                return $val;
            }
            if (is_string($val) && ctype_digit(trim($val)) && (int) trim($val) > 0) {
                return (int) trim($val);
            }
        }
        $primary = $keys[0] ?? 'id';
        throw new ValidationException([$primary => "{$primary} must be a positive integer"]);
    }

    /**
     * @return array<string, mixed>
     */
    private function optionalJsonBody(ServerRequestInterface $request): array
    {
        $parsed = $request->getParsedBody();
        if (is_array($parsed) && !array_is_list($parsed)) {
            /** @var array<string, mixed> $parsed */
            return $parsed;
        }
        $raw = trim((string) $request->getBody());
        if ($raw === '') {
            return [];
        }
        try {
            $decoded = json_decode($raw, true, 512, JSON_THROW_ON_ERROR);
            return is_array($decoded) && !array_is_list($decoded) ? $decoded : [];
        } catch (JsonException) {
            return [];
        }
    }
}
