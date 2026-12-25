import 'package:aya_ui/aya_ui.dart';

import '../api/aya_api_client.dart';
import 'social_messaging_api.dart';
import 'social_messaging_models.dart';

/// Production REST/OpenAPI client for Stage 4 Phase 2A (`S4.1`, `S4.2`, `S4.3`).
final class HttpSocialMessagingApi implements SocialMessagingApi {
  const HttpSocialMessagingApi(this._client);

  final AyaApiClient _client;

  // ---------------------------------------------------------------------------
  // S4.1 — Shared 12-Context Threads (`/api/v1/threads*`)
  // ---------------------------------------------------------------------------

  @override
  Future<List<ContextThreadSummary>> listThreads({
    AppThreadContextType? contextType,
  }) async {
    final json = await _client.getJson(
      '/api/v1/threads',
      query:
          contextType == null
              ? null
              : <String, String>{'context_type': contextType.wireValue},
    );
    final raw = json['threads'];
    if (raw is! List) return const <ContextThreadSummary>[];
    return [
      for (final item in raw) ContextThreadSummary.fromJson(_asMap(item)),
    ];
  }

  @override
  Future<ContextThreadSummary> createThread({
    AppThreadContextType contextType = AppThreadContextType.directGroup,
    required String title,
    int? contextId,
    bool chatActive = true,
    List<int> participantPrimeIds = const <int>[],
    String? initialMessage,
  }) async {
    final body = <String, dynamic>{
      'context_type': contextType.wireValue,
      'title': title.trim(),
      'chat_active': chatActive,
      if (contextId != null) 'context_id': contextId,
      if (participantPrimeIds.isNotEmpty)
        'participant_prime_ids': participantPrimeIds,
      if (initialMessage != null && initialMessage.trim().isNotEmpty)
        'initial_message': initialMessage.trim(),
    };
    final json = await _client.postJson('/api/v1/threads', body);
    return ContextThreadSummary.fromJson(_unwrap(json, 'thread'));
  }

  @override
  Future<ContextThreadMessagesPage> listThreadMessages({
    required AppThreadContextType contextType,
    required int contextId,
    int afterId = 0,
    int limit = 50,
  }) async {
    final json = await _client.getJson(
      '/api/v1/threads/${contextType.wireValue}/$contextId/messages',
      query: <String, String>{'after_id': '$afterId', 'limit': '$limit'},
    );
    return ContextThreadMessagesPage.fromJson(json);
  }

  @override
  Future<PostedThreadMessageResult> postThreadMessage({
    required AppThreadContextType contextType,
    required int contextId,
    String body = '',
    int? attachmentDocumentId,
  }) async {
    final payload = <String, dynamic>{
      if (body.trim().isNotEmpty) 'body': body.trim(),
      if (attachmentDocumentId != null && attachmentDocumentId > 0)
        'attachment_document_id': attachmentDocumentId,
    };
    final json = await _client.postJson(
      '/api/v1/threads/${contextType.wireValue}/$contextId/messages',
      payload,
    );
    return PostedThreadMessageResult.fromJson(json);
  }

  @override
  Future<ContextThreadSummary> setThreadModeration({
    required AppThreadContextType contextType,
    required int contextId,
    required bool chatActive,
  }) async {
    final json = await _client.patchJson(
      '/api/v1/threads/${contextType.wireValue}/$contextId/moderation',
      <String, dynamic>{'chat_active': chatActive},
    );
    return ContextThreadSummary.fromJson(_unwrap(json, 'thread'));
  }

  // ---------------------------------------------------------------------------
  // S4.2 — 5-Tab Clubs (`/api/v1/clubs*`)
  // ---------------------------------------------------------------------------

  @override
  Future<List<CampusClubSummary>> listClubs() async {
    final json = await _client.getJson('/api/v1/clubs');
    final raw = json['clubs'];
    if (raw is! List) return const <CampusClubSummary>[];
    return [for (final item in raw) CampusClubSummary.fromJson(_asMap(item))];
  }

  @override
  Future<CampusClubDetail> getClub(int clubId) async {
    final json = await _client.getJson('/api/v1/clubs/$clubId');
    return CampusClubDetail.fromJson(_unwrap(json, 'club'));
  }

  @override
  Future<CampusClubDetail> createClub({
    required String title,
    String category = 'academic',
    required String description,
    String? meetingSchedule,
    String? clubAbb,
    int? coverDocumentId,
    List<int> galleryDocumentIds = const <int>[],
  }) async {
    final body = <String, dynamic>{
      'title': title.trim(),
      'category': category.trim(),
      'description': description.trim(),
      if (meetingSchedule != null && meetingSchedule.trim().isNotEmpty)
        'meeting_schedule': meetingSchedule.trim(),
      if (clubAbb != null && clubAbb.trim().isNotEmpty)
        'club_abb': clubAbb.trim(),
      if (coverDocumentId != null && coverDocumentId > 0)
        'cover_document_id': coverDocumentId,
      if (galleryDocumentIds.isNotEmpty)
        'gallery_document_ids': galleryDocumentIds,
    };
    final json = await _client.postJson('/api/v1/clubs', body);
    return CampusClubDetail.fromJson(_unwrap(json, 'club'));
  }

  @override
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
  }) async {
    final body = <String, dynamic>{
      if (title != null) 'title': title.trim(),
      if (category != null) 'category': category.trim(),
      if (description != null) 'description': description.trim(),
      if (meetingSchedule != null) 'meeting_schedule': meetingSchedule.trim(),
      if (clubAbb != null) 'club_abb': clubAbb.trim(),
      if (coverDocumentId != null) 'cover_document_id': coverDocumentId,
      if (galleryDocumentIds != null)
        'gallery_document_ids': galleryDocumentIds,
      if (linkedEventIds != null) 'linked_event_ids': linkedEventIds,
    };
    final json = await _client.patchJson('/api/v1/clubs/$clubId', body);
    return CampusClubDetail.fromJson(_unwrap(json, 'club'));
  }

  @override
  Future<void> deleteClub(int clubId) async {
    await _client.deleteJson('/api/v1/clubs/$clubId');
  }

  @override
  Future<ClubJoinResult> joinClub(
    int clubId, {
    int? primeId,
    bool isAdmin = false,
  }) async {
    final body = <String, dynamic>{
      if (primeId != null && primeId > 0) 'prime_id': primeId,
      if (isAdmin) 'is_admin': true,
    };
    final json = await _client.postJson('/api/v1/clubs/$clubId/join', body);
    return ClubJoinResult.fromJson(json);
  }

  @override
  Future<ClubMemberRemovalResult> removeClubMember(
    int clubId,
    int primeId,
  ) async {
    final json = await _client.deleteJson(
      '/api/v1/clubs/$clubId/members/$primeId',
    );
    return ClubMemberRemovalResult.fromJson(json);
  }

  // ---------------------------------------------------------------------------
  // S4.2 — 5-Tab Events & Itineraries (`/api/v1/events*`)
  // ---------------------------------------------------------------------------

  @override
  Future<List<CampusEventSummary>> listEvents({int? clubId}) async {
    final json = await _client.getJson(
      '/api/v1/events',
      query: clubId == null ? null : <String, String>{'club_id': '$clubId'},
    );
    final raw = json['events'];
    if (raw is! List) return const <CampusEventSummary>[];
    return [for (final item in raw) CampusEventSummary.fromJson(_asMap(item))];
  }

  @override
  Future<CampusEventDetail> getEvent(int eventId) async {
    final json = await _client.getJson('/api/v1/events/$eventId');
    return CampusEventDetail.fromJson(_unwrap(json, 'event'));
  }

  @override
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
  }) async {
    final body = <String, dynamic>{
      'title': title.trim(),
      'event_type': eventType.trim(),
      'location': location.trim(),
      if (shortDescription != null && shortDescription.trim().isNotEmpty)
        'short_description': shortDescription.trim(),
      'description':
          description.trim().isEmpty ? title.trim() : description.trim(),
      if (startDate != null && startDate.trim().isNotEmpty)
        'start_date': startDate.trim(),
      if (endDate != null && endDate.trim().isNotEmpty)
        'end_date': endDate.trim(),
      'is_public': isPublic,
      if (lat != null) 'lat': lat,
      if (lng != null) 'lng': lng,
      if (entryFee > 0) 'entry_fee': entryFee,
      if (coverDocumentId != null && coverDocumentId > 0)
        'cover_document_id': coverDocumentId,
      if (clubId != null && clubId > 0) 'club_id': clubId,
      if (galleryDocumentIds.isNotEmpty)
        'gallery_document_ids': galleryDocumentIds,
      if (itineraries.isNotEmpty)
        'itineraries': [for (final slot in itineraries) slot.toJson()],
    };
    final json = await _client.postJson('/api/v1/events', body);
    return CampusEventDetail.fromJson(_unwrap(json, 'event'));
  }

  @override
  Future<CampusEventDetail> updateEvent(
    int eventId, {
    String? title,
    String? location,
    String? description,
    String? startDate,
    String? endDate,
  }) async {
    final body = <String, dynamic>{
      if (title != null) 'title': title.trim(),
      if (location != null) 'location': location.trim(),
      if (description != null) 'description': description.trim(),
      if (startDate != null) 'start_date': startDate.trim(),
      if (endDate != null) 'end_date': endDate.trim(),
    };
    final json = await _client.patchJson('/api/v1/events/$eventId', body);
    return CampusEventDetail.fromJson(_unwrap(json, 'event'));
  }

  @override
  Future<void> deleteEvent(int eventId) async {
    await _client.deleteJson('/api/v1/events/$eventId');
  }

  @override
  Future<EventRsvpResult> rsvpEvent(int eventId, EventRsvpStatus status) async {
    final json = await _client.postJson(
      '/api/v1/events/$eventId/rsvp',
      <String, dynamic>{'status': status.wireValue},
    );
    return EventRsvpResult.fromJson(json);
  }

  @override
  Future<EventItinerarySlot> createEventItinerary(
    int eventId, {
    required String title,
    String description = '',
    String? location,
    int sortOrder = 1,
    String? startTime,
    String? endTime,
    double entryFee = 0,
  }) async {
    final body = <String, dynamic>{
      'title': title.trim(),
      'description': description.trim(),
      if (location != null && location.trim().isNotEmpty)
        'location': location.trim(),
      'sort_order': sortOrder,
      if (startTime != null && startTime.trim().isNotEmpty)
        'start_time': startTime.trim(),
      if (endTime != null && endTime.trim().isNotEmpty)
        'end_time': endTime.trim(),
      if (entryFee > 0) 'entry_fee': entryFee,
    };
    final json = await _client.postJson(
      '/api/v1/events/$eventId/itineraries',
      body,
    );
    return EventItinerarySlot.fromJson(_unwrap(json, 'itinerary'));
  }

  @override
  Future<EventItinerarySlot> updateEventItinerary(
    int eventId,
    int itineraryId, {
    String? title,
    String? description,
    String? location,
    int? sortOrder,
  }) async {
    final body = <String, dynamic>{
      if (title != null) 'title': title.trim(),
      if (description != null) 'description': description.trim(),
      if (location != null) 'location': location.trim(),
      if (sortOrder != null) 'sort_order': sortOrder,
    };
    final json = await _client.patchJson(
      '/api/v1/events/$eventId/itineraries/$itineraryId',
      body,
    );
    return EventItinerarySlot.fromJson(_unwrap(json, 'itinerary'));
  }

  @override
  Future<void> deleteEventItinerary(int eventId, int itineraryId) async {
    await _client.deleteJson(
      '/api/v1/events/$eventId/itineraries/$itineraryId',
    );
  }

  // ---------------------------------------------------------------------------
  // S4.3 — Discussion Polls & `ReviewDiscuss` Moderation (`/api/v1/discuss*`)
  // ---------------------------------------------------------------------------

  @override
  Future<List<CampusDiscussionTopic>> listDiscussions({
    String? category,
    bool favoritesOnly = false,
    bool flaggedOnly = false,
  }) async {
    final query = <String, String>{
      if (category != null && category.trim().isNotEmpty)
        'category': category.trim(),
      if (favoritesOnly) 'favorites_only': 'true',
      if (flaggedOnly) 'flagged_only': 'true',
    };
    final json = await _client.getJson(
      '/api/v1/discuss',
      query: query.isEmpty ? null : query,
    );
    final raw = json['discussions'];
    if (raw is! List) return const <CampusDiscussionTopic>[];
    return [
      for (final item in raw) CampusDiscussionTopic.fromJson(_asMap(item)),
    ];
  }

  @override
  Future<List<CampusDiscussionTopic>> listFlaggedDiscussions({
    String? category,
  }) async {
    final query = <String, String>{
      if (category != null && category.trim().isNotEmpty)
        'category': category.trim(),
    };
    final json = await _client.getJson(
      '/api/v1/discuss/flagged',
      query: query.isEmpty ? null : query,
    );
    final raw = json['discussions'];
    if (raw is! List) return const <CampusDiscussionTopic>[];
    return [
      for (final item in raw) CampusDiscussionTopic.fromJson(_asMap(item)),
    ];
  }

  @override
  Future<CampusDiscussionTopic> getDiscussion(int discussId) async {
    final json = await _client.getJson('/api/v1/discuss/$discussId');
    return CampusDiscussionTopic.fromJson(_unwrap(json, 'discuss'));
  }

  @override
  Future<CampusDiscussionTopic> createDiscussion({
    required String title,
    String message = '',
    String category = 'general',
    List<String> options = const <String>[],
  }) async {
    final cleanedOpts = [
      for (final o in options)
        if (o.trim().isNotEmpty) o.trim(),
    ];
    final body = <String, dynamic>{
      'title': title.trim(),
      'message': message.trim().isEmpty ? title.trim() : message.trim(),
      'category': category.trim(),
      if (cleanedOpts.isNotEmpty) 'options': cleanedOpts,
    };
    final json = await _client.postJson('/api/v1/discuss', body);
    return CampusDiscussionTopic.fromJson(_unwrap(json, 'discuss'));
  }

  @override
  Future<void> deleteDiscussion(int discussId) async {
    await _client.deleteJson('/api/v1/discuss/$discussId');
  }

  @override
  Future<CampusDiscussionTopic> voteDiscussionPoll(
    int discussId, {
    required int optionId,
  }) async {
    final json = await _client.postJson(
      '/api/v1/discuss/$discussId/vote',
      <String, dynamic>{'option_id': optionId},
    );
    return CampusDiscussionTopic.fromJson(_unwrap(json, 'discuss'));
  }

  @override
  Future<DiscussionFavoriteResult> toggleDiscussionFavorite(
    int discussId, {
    bool? favorite,
  }) async {
    final json = await _client.postJson(
      '/api/v1/discuss/$discussId/favorite',
      <String, dynamic>{if (favorite != null) 'favorite': favorite},
    );
    return DiscussionFavoriteResult.fromJson(json);
  }

  @override
  Future<CampusDiscussionTopic> flagDiscussion(
    int discussId, {
    required String reason,
  }) async {
    final json = await _client.postJson(
      '/api/v1/discuss/$discussId/flag',
      <String, dynamic>{'reason': reason.trim()},
    );
    return CampusDiscussionTopic.fromJson(_unwrap(json, 'discuss'));
  }

  @override
  Future<CampusDiscussionTopic> moderateDiscussion(
    int discussId, {
    required DiscussionModerationAction action,
    String? note,
  }) async {
    final json = await _client
        .postJson('/api/v1/discuss/$discussId/moderate', <String, dynamic>{
          'action': action.wireValue,
          if (note != null && note.trim().isNotEmpty) 'note': note.trim(),
        });
    return CampusDiscussionTopic.fromJson(_unwrap(json, 'discuss'));
  }

  // ---------------------------------------------------------------------------
  // S4.3 — Flip-News Campus Newspaper (`/api/v1/news*`)
  // ---------------------------------------------------------------------------

  @override
  Future<List<CampusNewsArticle>> listNewsArticles({
    NewsEdition? edition,
    NewsArticleStatus? status,
  }) async {
    final query = <String, String>{
      if (edition != null) 'edition': edition.wireValue,
      if (status != null) 'status': status.wireValue,
    };
    final json = await _client.getJson(
      '/api/v1/news',
      query: query.isEmpty ? null : query,
    );
    final raw = json['articles'];
    if (raw is! List) return const <CampusNewsArticle>[];
    return [for (final item in raw) CampusNewsArticle.fromJson(_asMap(item))];
  }

  @override
  Future<CampusNewsArticle> getNewsArticle(int newsId) async {
    final json = await _client.getJson('/api/v1/news/$newsId');
    return CampusNewsArticle.fromJson(_unwrap(json, 'article'));
  }

  @override
  Future<CampusNewsArticle> createNewsArticle({
    required String headline,
    String? summary,
    NewsEdition edition = NewsEdition.campusBuzz,
    NewsArticleStatus? status,
    int? coverDocumentId,
    required List<NewsPageDraft> pages,
  }) async {
    final body = <String, dynamic>{
      'headline': headline.trim(),
      'edition': edition.wireValue,
      if (summary != null && summary.trim().isNotEmpty)
        'summary': summary.trim(),
      if (status != null) 'status': status.wireValue,
      if (coverDocumentId != null && coverDocumentId > 0)
        'cover_document_id': coverDocumentId,
      'pages': [for (final p in pages) p.toJson()],
    };
    final json = await _client.postJson('/api/v1/news', body);
    return CampusNewsArticle.fromJson(_unwrap(json, 'article'));
  }

  @override
  Future<CampusNewsArticle> updateNewsArticle(
    int newsId, {
    String? headline,
    String? summary,
    NewsEdition? edition,
    List<NewsPageDraft>? pages,
  }) async {
    final body = <String, dynamic>{
      if (headline != null) 'headline': headline.trim(),
      if (summary != null) 'summary': summary.trim(),
      if (edition != null) 'edition': edition.wireValue,
      if (pages != null) 'pages': [for (final p in pages) p.toJson()],
    };
    final json = await _client.patchJson('/api/v1/news/$newsId', body);
    return CampusNewsArticle.fromJson(_unwrap(json, 'article'));
  }

  @override
  Future<void> deleteNewsArticle(int newsId) async {
    await _client.deleteJson('/api/v1/news/$newsId');
  }

  @override
  Future<CampusNewsArticle> moderateNewsArticle(
    int newsId, {
    required NewsModerationDecision decision,
    String? editorNote,
  }) async {
    final json = await _client
        .postJson('/api/v1/news/$newsId/moderate', <String, dynamic>{
          'decision': decision.wireValue,
          if (editorNote != null && editorNote.trim().isNotEmpty)
            'editor_note': editorNote.trim(),
        });
    return CampusNewsArticle.fromJson(_unwrap(json, 'article'));
  }

  @override
  Future<NewsLikeResult> toggleNewsLike(int newsId) async {
    final json = await _client.postJson(
      '/api/v1/news/$newsId/like',
      const <String, dynamic>{},
    );
    return NewsLikeResult.fromJson(json);
  }

  @override
  Future<NewsFavoriteResult> toggleNewsFavorite(int newsId) async {
    final json = await _client.postJson(
      '/api/v1/news/$newsId/favorite',
      const <String, dynamic>{},
    );
    return NewsFavoriteResult.fromJson(json);
  }

  static Map<String, dynamic> _unwrap(Map<String, dynamic> json, String key) {
    final inner = json[key];
    if (inner is Map<String, dynamic>) return inner;
    if (inner is Map) {
      return inner.map((k, v) => MapEntry(k.toString(), v));
    }
    return json;
  }

  static Map<String, dynamic> _asMap(Object? raw) {
    if (raw is Map<String, dynamic>) return raw;
    if (raw is Map) {
      return raw.map((k, v) => MapEntry(k.toString(), v));
    }
    return const <String, dynamic>{};
  }
}
