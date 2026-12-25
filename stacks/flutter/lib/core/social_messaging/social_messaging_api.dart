import 'package:aya_ui/aya_ui.dart';

import 'social_messaging_models.dart';

/// Shared Stage 4 Phase 2A (`S4.1`, `S4.2`, `S4.3`) contract for:
/// - 12-Context Self-Hosted Messaging Hub (`/api/v1/threads*`)
/// - 5-Tab Clubs & 5-Tab Events + Itineraries (`/api/v1/clubs*`, `/api/v1/events*`)
/// - Discussion Forum Polls + `ReviewDiscuss` Moderation (`/api/v1/discuss*`)
/// - 3D Flip-News Campus Newspaper (`/api/v1/news*`)
abstract interface class SocialMessagingApi {
  // ---------------------------------------------------------------------------
  // S4.1 — Shared 12-Context Threads (`/api/v1/threads*`)
  // ---------------------------------------------------------------------------

  Future<List<ContextThreadSummary>> listThreads({
    AppThreadContextType? contextType,
  });

  Future<ContextThreadSummary> createThread({
    AppThreadContextType contextType = AppThreadContextType.directGroup,
    required String title,
    int? contextId,
    bool chatActive = true,
    List<int> participantPrimeIds = const <int>[],
    String? initialMessage,
  });

  Future<ContextThreadMessagesPage> listThreadMessages({
    required AppThreadContextType contextType,
    required int contextId,
    int afterId = 0,
    int limit = 50,
  });

  Future<PostedThreadMessageResult> postThreadMessage({
    required AppThreadContextType contextType,
    required int contextId,
    String body = '',
    int? attachmentDocumentId,
  });

  Future<ContextThreadSummary> setThreadModeration({
    required AppThreadContextType contextType,
    required int contextId,
    required bool chatActive,
  });

  // ---------------------------------------------------------------------------
  // S4.2 — 5-Tab Clubs (`/api/v1/clubs*`)
  // ---------------------------------------------------------------------------

  Future<List<CampusClubSummary>> listClubs();

  Future<CampusClubDetail> getClub(int clubId);

  Future<CampusClubDetail> createClub({
    required String title,
    String category = 'academic',
    required String description,
    String? meetingSchedule,
    String? clubAbb,
    int? coverDocumentId,
    List<int> galleryDocumentIds = const <int>[],
  });

  Future<CampusClubDetail> updateClub(
    int clubId, {
    String? title,
    String? category,
    String? description,
    String? meetingSchedule,
    String? clubAbb,
    int? coverDocumentId,
    List<int>? galleryDocumentIds,
    List<int>? linkedEventIds,
  });

  Future<void> deleteClub(int clubId);

  Future<ClubJoinResult> joinClub(
    int clubId, {
    int? primeId,
    bool isAdmin = false,
  });

  Future<ClubMemberRemovalResult> removeClubMember(int clubId, int primeId);

  // ---------------------------------------------------------------------------
  // S4.2 — 5-Tab Events & Itineraries (`/api/v1/events*`)
  // ---------------------------------------------------------------------------

  Future<List<CampusEventSummary>> listEvents({int? clubId});

  Future<CampusEventDetail> getEvent(int eventId);

  Future<CampusEventDetail> createEvent({
    required String title,
    String eventType = 'campus_event',
    String location = 'Main Campus',
    String? shortDescription,
    String description = '',
    String? startDate,
    String? endDate,
    bool isPublic = false,
    double? lat,
    double? lng,
    double entryFee = 0,
    int? coverDocumentId,
    int? clubId,
    List<int> galleryDocumentIds = const <int>[],
    List<EventItineraryDraft> itineraries = const <EventItineraryDraft>[],
  });

  Future<CampusEventDetail> updateEvent(
    int eventId, {
    String? title,
    String? location,
    String? description,
    String? startDate,
    String? endDate,
  });

  Future<void> deleteEvent(int eventId);

  Future<EventRsvpResult> rsvpEvent(int eventId, EventRsvpStatus status);

  Future<EventItinerarySlot> createEventItinerary(
    int eventId, {
    required String title,
    String description = '',
    String? location,
    int sortOrder = 1,
    String? startTime,
    String? endTime,
    double entryFee = 0,
  });

  Future<EventItinerarySlot> updateEventItinerary(
    int eventId,
    int itineraryId, {
    String? title,
    String? description,
    String? location,
    int? sortOrder,
  });

  Future<void> deleteEventItinerary(int eventId, int itineraryId);

  // ---------------------------------------------------------------------------
  // S4.3 — Discussion Polls & `ReviewDiscuss` Moderation (`/api/v1/discuss*`)
  // ---------------------------------------------------------------------------

  Future<List<CampusDiscussionTopic>> listDiscussions({
    String? category,
    bool favoritesOnly = false,
    bool flaggedOnly = false,
  });

  Future<List<CampusDiscussionTopic>> listFlaggedDiscussions({
    String? category,
  });

  Future<CampusDiscussionTopic> getDiscussion(int discussId);

  Future<CampusDiscussionTopic> createDiscussion({
    required String title,
    String message = '',
    String category = 'general',
    List<String> options = const <String>[],
  });

  Future<void> deleteDiscussion(int discussId);

  Future<CampusDiscussionTopic> voteDiscussionPoll(
    int discussId, {
    required int optionId,
  });

  Future<DiscussionFavoriteResult> toggleDiscussionFavorite(
    int discussId, {
    bool? favorite,
  });

  Future<CampusDiscussionTopic> flagDiscussion(
    int discussId, {
    required String reason,
  });

  Future<CampusDiscussionTopic> moderateDiscussion(
    int discussId, {
    required DiscussionModerationAction action,
    String? note,
  });

  // ---------------------------------------------------------------------------
  // S4.3 — Flip-News Campus Newspaper (`/api/v1/news*`)
  // ---------------------------------------------------------------------------

  Future<List<CampusNewsArticle>> listNewsArticles({
    NewsEdition? edition,
    NewsArticleStatus? status,
  });

  Future<CampusNewsArticle> getNewsArticle(int newsId);

  Future<CampusNewsArticle> createNewsArticle({
    required String headline,
    String? summary,
    NewsEdition edition = NewsEdition.campusBuzz,
    NewsArticleStatus? status,
    int? coverDocumentId,
    required List<NewsPageDraft> pages,
  });

  Future<CampusNewsArticle> updateNewsArticle(
    int newsId, {
    String? headline,
    String? summary,
    NewsEdition? edition,
    List<NewsPageDraft>? pages,
  });

  Future<void> deleteNewsArticle(int newsId);

  Future<CampusNewsArticle> moderateNewsArticle(
    int newsId, {
    required NewsModerationDecision decision,
    String? editorNote,
  });

  Future<NewsLikeResult> toggleNewsLike(int newsId);

  Future<NewsFavoriteResult> toggleNewsFavorite(int newsId);
}
