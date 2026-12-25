import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/foundation.dart';

// =============================================================================
// S4.1 — Shared Self-Hosted 12-Context Thread Engine Models
// =============================================================================

@immutable
final class ContextThreadSummary {
  const ContextThreadSummary({
    required this.threadId,
    required this.schoolId,
    required this.contextType,
    required this.contextId,
    required this.title,
    this.chatActive = true,
    this.messageCount = 0,
    this.lastMessagePreview,
    this.updatedAt,
  });

  final int threadId;
  final int schoolId;
  final AppThreadContextType contextType;
  final int contextId;
  final String title;
  final bool chatActive;
  final int messageCount;
  final String? lastMessagePreview;
  final String? updatedAt;

  ContextThreadSummary copyWith({
    int? threadId,
    int? schoolId,
    AppThreadContextType? contextType,
    int? contextId,
    String? title,
    bool? chatActive,
    int? messageCount,
    String? lastMessagePreview,
    String? updatedAt,
  }) {
    return ContextThreadSummary(
      threadId: threadId ?? this.threadId,
      schoolId: schoolId ?? this.schoolId,
      contextType: contextType ?? this.contextType,
      contextId: contextId ?? this.contextId,
      title: title ?? this.title,
      chatActive: chatActive ?? this.chatActive,
      messageCount: messageCount ?? this.messageCount,
      lastMessagePreview: lastMessagePreview ?? this.lastMessagePreview,
      updatedAt: updatedAt ?? this.updatedAt,
    );
  }

  factory ContextThreadSummary.fromJson(Map<String, dynamic> json) {
    return ContextThreadSummary(
      threadId: _readInt(json['thread_id']),
      schoolId: _readInt(json['school_id'], fallback: 1),
      contextType: AppThreadContextType.fromWire(
        json['context_type']?.toString(),
      ),
      contextId: _readInt(json['context_id']),
      title: _readString(json['title'], fallback: 'Thread'),
      chatActive: _readBool(json['chat_active'], fallback: true),
      messageCount: _readInt(json['message_count']),
      lastMessagePreview: _readNullableString(json['last_message_preview']),
      updatedAt: _readNullableString(json['updated_at']),
    );
  }
}

@immutable
final class ContextThreadMessage {
  const ContextThreadMessage({
    required this.messageId,
    required this.threadId,
    this.senderPrimeId,
    required this.senderName,
    required this.senderRole,
    required this.body,
    this.attachmentDocumentId,
    this.createdAt,
  });

  final int messageId;
  final int threadId;
  final int? senderPrimeId;
  final String senderName;
  final String senderRole;
  final String body;
  final int? attachmentDocumentId;
  final String? createdAt;

  factory ContextThreadMessage.fromJson(Map<String, dynamic> json) {
    return ContextThreadMessage(
      messageId: _readInt(json['message_id']),
      threadId: _readInt(json['thread_id']),
      senderPrimeId: _readNullablePositiveInt(json['sender_prime_id']),
      senderName: _readString(json['sender_name'], fallback: 'Campus Member'),
      senderRole: _readString(json['sender_role'], fallback: 'member'),
      body: _readString(json['body']),
      attachmentDocumentId: _readNullablePositiveInt(
        json['attachment_document_id'],
      ),
      createdAt: _readNullableString(json['created_at']),
    );
  }
}

@immutable
final class ContextThreadMessagesPage {
  const ContextThreadMessagesPage({
    required this.thread,
    required this.messages,
    required this.latestId,
  });

  final ContextThreadSummary thread;
  final List<ContextThreadMessage> messages;
  final int latestId;

  factory ContextThreadMessagesPage.fromJson(Map<String, dynamic> json) {
    final rawThread = _readMap(json['thread']);
    final rawList = _readList(json['messages']);
    return ContextThreadMessagesPage(
      thread: ContextThreadSummary.fromJson(rawThread),
      messages: [
        for (final item in rawList)
          ContextThreadMessage.fromJson(_readMap(item)),
      ],
      latestId: _readInt(json['latest_id']),
    );
  }
}

@immutable
final class PostedThreadMessageResult {
  const PostedThreadMessageResult({
    required this.thread,
    required this.message,
    required this.latestId,
  });

  final ContextThreadSummary thread;
  final ContextThreadMessage message;
  final int latestId;

  factory PostedThreadMessageResult.fromJson(Map<String, dynamic> json) {
    return PostedThreadMessageResult(
      thread: ContextThreadSummary.fromJson(_readMap(json['thread'])),
      message: ContextThreadMessage.fromJson(_readMap(json['message'])),
      latestId: _readInt(json['latest_id']),
    );
  }
}

// =============================================================================
// S4.2 — Clubs (5-Tab) & Events (5-Tab + Itineraries & DMS Galleries) Models
// =============================================================================

@immutable
final class CampusGalleryDocItem {
  const CampusGalleryDocItem({
    required this.galleryItemId,
    this.documentId,
    required this.title,
    this.previewUrl,
  });

  final int galleryItemId;
  final int? documentId;
  final String title;
  final String? previewUrl;

  factory CampusGalleryDocItem.fromJson(Map<String, dynamic> json) {
    return CampusGalleryDocItem(
      galleryItemId: _readInt(json['gallery_item_id']),
      documentId: _readNullablePositiveInt(json['document_id']),
      title: _readString(json['title'], fallback: 'Photo'),
      previewUrl: _readNullableString(json['preview_url']),
    );
  }
}

@immutable
final class ClubMemberItem {
  const ClubMemberItem({
    required this.clubMemberId,
    required this.primeId,
    required this.fullName,
    required this.role,
    this.isAdmin = false,
    this.joinedAt,
  });

  final int clubMemberId;
  final int primeId;
  final String fullName;
  final String role;
  final bool isAdmin;
  final String? joinedAt;

  factory ClubMemberItem.fromJson(Map<String, dynamic> json) {
    return ClubMemberItem(
      clubMemberId: _readInt(json['club_member_id']),
      primeId: _readInt(json['prime_id']),
      fullName: _readString(json['full_name'], fallback: 'Member'),
      role: _readString(json['role'], fallback: 'student'),
      isAdmin: _readBool(json['is_admin']),
      joinedAt: _readNullableString(json['joined_at']),
    );
  }
}

@immutable
final class ClubLinkedEventItem {
  const ClubLinkedEventItem({
    required this.eventId,
    required this.title,
    this.eventType = 'campus',
    this.location,
    this.startDate,
    this.endDate,
    this.attendeesCount = 0,
  });

  final int eventId;
  final String title;
  final String eventType;
  final String? location;
  final String? startDate;
  final String? endDate;
  final int attendeesCount;

  factory ClubLinkedEventItem.fromJson(Map<String, dynamic> json) {
    return ClubLinkedEventItem(
      eventId: _readInt(json['event_id']),
      title: _readString(json['title'], fallback: 'Event'),
      eventType: _readString(json['event_type'], fallback: 'campus'),
      location: _readNullableString(json['location']),
      startDate: _readNullableString(json['start_date']),
      endDate: _readNullableString(json['end_date']),
      attendeesCount: _readInt(json['attendees_count']),
    );
  }
}

@immutable
final class CampusClubSummary {
  const CampusClubSummary({
    required this.clubId,
    required this.schoolId,
    required this.title,
    this.category = 'academic',
    this.clubAbb = '',
    this.description = '',
    this.meetingSchedule,
    this.coverDocumentId,
    this.numberOfMembers = 0,
    this.isMember = false,
    this.isAdmin = false,
    this.threadSummary,
  });

  final int clubId;
  final int schoolId;
  final String title;
  final String category;
  final String clubAbb;
  final String description;
  final String? meetingSchedule;
  final int? coverDocumentId;
  final int numberOfMembers;
  final bool isMember;
  final bool isAdmin;
  final ContextThreadSummary? threadSummary;

  factory CampusClubSummary.fromJson(Map<String, dynamic> json) {
    final rawThread = json['thread_summary'];
    return CampusClubSummary(
      clubId: _readInt(json['club_id']),
      schoolId: _readInt(json['school_id'], fallback: 1),
      title: _readString(json['title'], fallback: 'Club'),
      category: _readString(json['category'], fallback: 'academic'),
      clubAbb: _readString(json['club_abb']),
      description: _readString(json['description']),
      meetingSchedule: _readNullableString(json['meeting_schedule']),
      coverDocumentId: _readNullablePositiveInt(json['cover_document_id']),
      numberOfMembers: _readInt(json['number_of_members']),
      isMember: _readBool(json['is_member']),
      isAdmin: _readBool(json['is_admin']),
      threadSummary:
          rawThread is Map
              ? ContextThreadSummary.fromJson(_readMap(rawThread))
              : null,
    );
  }
}

@immutable
final class CampusClubDetail {
  const CampusClubDetail({
    required this.summary,
    this.members = const <ClubMemberItem>[],
    this.linkedEvents = const <ClubLinkedEventItem>[],
    this.galleryDocuments = const <CampusGalleryDocItem>[],
  });

  final CampusClubSummary summary;
  final List<ClubMemberItem> members;
  final List<ClubLinkedEventItem> linkedEvents;
  final List<CampusGalleryDocItem> galleryDocuments;

  int get clubId => summary.clubId;
  String get title => summary.title;
  String get category => summary.category;
  String get clubAbb => summary.clubAbb;
  String get description => summary.description;
  String? get meetingSchedule => summary.meetingSchedule;
  int get numberOfMembers => summary.numberOfMembers;
  bool get isMember => summary.isMember;
  bool get isAdmin => summary.isAdmin;
  ContextThreadSummary? get threadSummary => summary.threadSummary;

  factory CampusClubDetail.fromJson(Map<String, dynamic> json) {
    return CampusClubDetail(
      summary: CampusClubSummary.fromJson(json),
      members: [
        for (final m in _readList(json['members']))
          ClubMemberItem.fromJson(_readMap(m)),
      ],
      linkedEvents: [
        for (final e in _readList(json['linked_events']))
          ClubLinkedEventItem.fromJson(_readMap(e)),
      ],
      galleryDocuments: [
        for (final g in _readList(json['gallery_documents']))
          CampusGalleryDocItem.fromJson(_readMap(g)),
      ],
    );
  }
}

@immutable
final class ClubJoinResult {
  const ClubJoinResult({
    required this.clubId,
    required this.numberOfMembers,
    required this.memberPrimeId,
    required this.memberName,
    this.isAdmin = false,
  });

  final int clubId;
  final int numberOfMembers;
  final int memberPrimeId;
  final String memberName;
  final bool isAdmin;

  factory ClubJoinResult.fromJson(Map<String, dynamic> json) {
    final mem = _readMap(json['member']);
    return ClubJoinResult(
      clubId: _readInt(json['club_id']),
      numberOfMembers: _readInt(json['number_of_members']),
      memberPrimeId: _readInt(mem['prime_id']),
      memberName: _readString(mem['full_name'], fallback: 'Member'),
      isAdmin: _readBool(mem['is_admin']),
    );
  }
}

@immutable
final class ClubMemberRemovalResult {
  const ClubMemberRemovalResult({
    required this.removed,
    required this.clubId,
    required this.primeId,
    required this.numberOfMembers,
  });

  final bool removed;
  final int clubId;
  final int primeId;
  final int numberOfMembers;

  factory ClubMemberRemovalResult.fromJson(Map<String, dynamic> json) {
    return ClubMemberRemovalResult(
      removed: _readBool(json['removed'], fallback: true),
      clubId: _readInt(json['club_id']),
      primeId: _readInt(json['prime_id']),
      numberOfMembers: _readInt(json['number_of_members']),
    );
  }
}

enum EventRsvpStatus {
  going('going', 'Going'),
  interested('interested', 'Interested'),
  declined('declined', 'Declined');

  const EventRsvpStatus(this.wireValue, this.label);

  final String wireValue;
  final String label;

  static EventRsvpStatus? tryFromWire(String? raw) {
    if (raw == null) return null;
    final norm = raw.trim().toLowerCase();
    for (final v in EventRsvpStatus.values) {
      if (v.wireValue == norm) return v;
    }
    return null;
  }
}

@immutable
final class EventAttendeeItem {
  const EventAttendeeItem({
    required this.attendeeId,
    required this.userId,
    this.primeId,
    required this.fullName,
    this.role = 'member',
    required this.rsvpStatus,
    this.isCoordinator = false,
  });

  final int attendeeId;
  final int userId;
  final int? primeId;
  final String fullName;
  final String role;
  final EventRsvpStatus rsvpStatus;
  final bool isCoordinator;

  factory EventAttendeeItem.fromJson(Map<String, dynamic> json) {
    return EventAttendeeItem(
      attendeeId: _readInt(json['attendee_id']),
      userId: _readInt(json['user_id']),
      primeId: _readNullablePositiveInt(json['prime_id']),
      fullName: _readString(json['full_name'], fallback: 'Attendee'),
      role: _readString(json['role'], fallback: 'member'),
      rsvpStatus:
          EventRsvpStatus.tryFromWire(json['rsvp_status']?.toString()) ??
          EventRsvpStatus.going,
      isCoordinator: _readBool(json['is_coordinator']),
    );
  }
}

@immutable
final class EventItinerarySlot {
  const EventItinerarySlot({
    required this.itineraryId,
    required this.eventId,
    required this.title,
    this.description = '',
    this.location,
    this.sortOrder = 1,
    this.startTime,
    this.endTime,
    this.hasEntryFee = false,
    this.entryFee = 0,
  });

  final int itineraryId;
  final int eventId;
  final String title;
  final String description;
  final String? location;
  final int sortOrder;
  final String? startTime;
  final String? endTime;
  final bool hasEntryFee;
  final double entryFee;

  factory EventItinerarySlot.fromJson(Map<String, dynamic> json) {
    return EventItinerarySlot(
      itineraryId: _readInt(json['itinerary_id']),
      eventId: _readInt(json['event_id']),
      title: _readString(json['title'], fallback: 'Schedule Slot'),
      description: _readString(json['description']),
      location: _readNullableString(json['location']),
      sortOrder: _readInt(json['sort_order'], fallback: 1),
      startTime: _readNullableString(json['start_time']),
      endTime: _readNullableString(json['end_time']),
      hasEntryFee: _readBool(json['has_entry_fee']),
      entryFee: _readDouble(json['entry_fee']),
    );
  }
}

@immutable
final class EventItineraryDraft {
  const EventItineraryDraft({
    required this.title,
    this.description = '',
    this.location,
    this.sortOrder = 1,
    this.startTime,
    this.endTime,
    this.entryFee = 0,
  });

  final String title;
  final String description;
  final String? location;
  final int sortOrder;
  final String? startTime;
  final String? endTime;
  final double entryFee;

  Map<String, dynamic> toJson() => <String, dynamic>{
    'title': title.trim(),
    'description': description.trim(),
    if (location != null && location!.trim().isNotEmpty)
      'location': location!.trim(),
    'sort_order': sortOrder,
    if (startTime != null && startTime!.trim().isNotEmpty)
      'start_time': startTime!.trim(),
    if (endTime != null && endTime!.trim().isNotEmpty)
      'end_time': endTime!.trim(),
    if (entryFee > 0) 'entry_fee': entryFee,
  };
}

@immutable
final class CampusEventSummary {
  const CampusEventSummary({
    required this.eventId,
    required this.schoolId,
    required this.title,
    this.eventType = 'campus_event',
    this.location,
    this.shortDescription = '',
    this.description = '',
    this.startDate,
    this.endDate,
    this.isPublic = false,
    this.lat,
    this.lng,
    this.hasEntryFee = false,
    this.entryFee = 0,
    this.coverDocumentId,
    this.attendeesCount = 0,
    this.myRsvpStatus,
    this.threadSummary,
  });

  final int eventId;
  final int schoolId;
  final String title;
  final String eventType;
  final String? location;
  final String shortDescription;
  final String description;
  final String? startDate;
  final String? endDate;
  final bool isPublic;
  final double? lat;
  final double? lng;
  final bool hasEntryFee;
  final double entryFee;
  final int? coverDocumentId;
  final int attendeesCount;
  final EventRsvpStatus? myRsvpStatus;
  final ContextThreadSummary? threadSummary;

  factory CampusEventSummary.fromJson(Map<String, dynamic> json) {
    final rawThread = json['thread_summary'];
    return CampusEventSummary(
      eventId: _readInt(json['event_id']),
      schoolId: _readInt(json['school_id'], fallback: 1),
      title: _readString(json['title'], fallback: 'Event'),
      eventType: _readString(json['event_type'], fallback: 'campus_event'),
      location: _readNullableString(json['location']),
      shortDescription: _readString(json['short_description']),
      description: _readString(json['description']),
      startDate: _readNullableString(json['start_date']),
      endDate: _readNullableString(json['end_date']),
      isPublic: _readBool(json['is_public']),
      lat: json['lat'] == null ? null : _readDouble(json['lat']),
      lng: json['lng'] == null ? null : _readDouble(json['lng']),
      hasEntryFee: _readBool(json['has_entry_fee']),
      entryFee: _readDouble(json['entry_fee']),
      coverDocumentId: _readNullablePositiveInt(json['cover_document_id']),
      attendeesCount: _readInt(json['attendees_count']),
      myRsvpStatus: EventRsvpStatus.tryFromWire(
        json['my_rsvp_status']?.toString(),
      ),
      threadSummary:
          rawThread is Map
              ? ContextThreadSummary.fromJson(_readMap(rawThread))
              : null,
    );
  }
}

@immutable
final class CampusEventDetail {
  const CampusEventDetail({
    required this.summary,
    this.attendees = const <EventAttendeeItem>[],
    this.itineraries = const <EventItinerarySlot>[],
    this.galleryDocuments = const <CampusGalleryDocItem>[],
  });

  final CampusEventSummary summary;
  final List<EventAttendeeItem> attendees;
  final List<EventItinerarySlot> itineraries;
  final List<CampusGalleryDocItem> galleryDocuments;

  int get eventId => summary.eventId;
  String get title => summary.title;
  String get eventType => summary.eventType;
  String? get location => summary.location;
  String get shortDescription => summary.shortDescription;
  String get description => summary.description;
  String? get startDate => summary.startDate;
  String? get endDate => summary.endDate;
  bool get isPublic => summary.isPublic;
  bool get hasEntryFee => summary.hasEntryFee;
  double get entryFee => summary.entryFee;
  int get attendeesCount => summary.attendeesCount;
  EventRsvpStatus? get myRsvpStatus => summary.myRsvpStatus;
  ContextThreadSummary? get threadSummary => summary.threadSummary;

  factory CampusEventDetail.fromJson(Map<String, dynamic> json) {
    return CampusEventDetail(
      summary: CampusEventSummary.fromJson(json),
      attendees: [
        for (final a in _readList(json['attendees']))
          EventAttendeeItem.fromJson(_readMap(a)),
      ],
      itineraries: [
        for (final i in _readList(json['itineraries']))
          EventItinerarySlot.fromJson(_readMap(i)),
      ],
      galleryDocuments: [
        for (final g in _readList(json['gallery_documents']))
          CampusGalleryDocItem.fromJson(_readMap(g)),
      ],
    );
  }
}

@immutable
final class EventRsvpResult {
  const EventRsvpResult({
    required this.eventId,
    required this.rsvpStatus,
    required this.attendeesCount,
  });

  final int eventId;
  final EventRsvpStatus rsvpStatus;
  final int attendeesCount;

  factory EventRsvpResult.fromJson(Map<String, dynamic> json) {
    return EventRsvpResult(
      eventId: _readInt(json['event_id']),
      rsvpStatus:
          EventRsvpStatus.tryFromWire(json['rsvp_status']?.toString()) ??
          EventRsvpStatus.going,
      attendeesCount: _readInt(json['attendees_count']),
    );
  }
}

// =============================================================================
// S4.3 — Discussion Forum Polls (`ReviewDiscuss`) & Flip-News Newspaper Models
// =============================================================================

enum DiscussionModerationAction {
  approveKeep('approve_keep', 'Approve & Keep'),
  hideRemove('hide_remove', 'Hide Flagged Post');

  const DiscussionModerationAction(this.wireValue, this.label);

  final String wireValue;
  final String label;
}

@immutable
final class DiscussionPollOption {
  const DiscussionPollOption({
    required this.optionId,
    required this.label,
    required this.voteCount,
    required this.percentage,
  });

  final int optionId;
  final String label;
  final int voteCount;
  final double percentage;

  AppPollOptionItem toUiItem() => AppPollOptionItem(
    id: '$optionId',
    label: label,
    voteCount: voteCount,
    percentage: percentage,
  );

  factory DiscussionPollOption.fromJson(Map<String, dynamic> json) {
    return DiscussionPollOption(
      optionId: _readInt(json['option_id']),
      label: _readString(json['label'], fallback: 'Option'),
      voteCount: _readInt(json['vote_count']),
      percentage: _readDouble(json['percentage']),
    );
  }
}

@immutable
final class CampusDiscussionTopic {
  const CampusDiscussionTopic({
    required this.discussId,
    required this.schoolId,
    required this.title,
    this.message = '',
    this.category = 'general',
    this.hasPoll = false,
    this.totalVoteCount = 0,
    this.options = const <DiscussionPollOption>[],
    this.myVoteOptionId,
    this.favCount = 0,
    this.isFavorite = false,
    this.isFlagged = false,
    this.flagCount = 0,
    this.flagReason,
    this.moderationStatus = 'active',
    this.moderationNote,
    this.authorPrimeId,
    this.authorName = 'Campus Member',
    this.authorRole = 'member',
    this.threadSummary,
    this.createdAt,
  });

  final int discussId;
  final int schoolId;
  final String title;
  final String message;
  final String category;
  final bool hasPoll;
  final int totalVoteCount;
  final List<DiscussionPollOption> options;
  final int? myVoteOptionId;
  final int favCount;
  final bool isFavorite;
  final bool isFlagged;
  final int flagCount;
  final String? flagReason;
  final String moderationStatus;
  final String? moderationNote;
  final int? authorPrimeId;
  final String authorName;
  final String authorRole;
  final ContextThreadSummary? threadSummary;
  final String? createdAt;

  factory CampusDiscussionTopic.fromJson(Map<String, dynamic> json) {
    final rawThread = json['thread_summary'];
    return CampusDiscussionTopic(
      discussId: _readInt(json['discuss_id']),
      schoolId: _readInt(json['school_id'], fallback: 1),
      title: _readString(json['title'], fallback: 'Discussion'),
      message: _readString(json['message']),
      category: _readString(json['category'], fallback: 'general'),
      hasPoll: _readBool(json['has_poll']),
      totalVoteCount: _readInt(json['total_vote_count']),
      options: [
        for (final opt in _readList(json['options']))
          DiscussionPollOption.fromJson(_readMap(opt)),
      ],
      myVoteOptionId: _readNullablePositiveInt(json['my_vote_option_id']),
      favCount: _readInt(json['fav_count']),
      isFavorite: _readBool(json['is_favorite']),
      isFlagged: _readBool(json['is_flagged']),
      flagCount: _readInt(json['flag_count']),
      flagReason: _readNullableString(json['flag_reason']),
      moderationStatus: _readString(
        json['moderation_status'],
        fallback: 'active',
      ),
      moderationNote: _readNullableString(json['moderation_note']),
      authorPrimeId: _readNullablePositiveInt(json['author_prime_id']),
      authorName: _readString(json['author_name'], fallback: 'Campus Member'),
      authorRole: _readString(json['author_role'], fallback: 'member'),
      threadSummary:
          rawThread is Map
              ? ContextThreadSummary.fromJson(_readMap(rawThread))
              : null,
      createdAt: _readNullableString(json['created_at']),
    );
  }
}

@immutable
final class DiscussionFavoriteResult {
  const DiscussionFavoriteResult({
    required this.discussId,
    required this.isFavorite,
    required this.favCount,
  });

  final int discussId;
  final bool isFavorite;
  final int favCount;

  factory DiscussionFavoriteResult.fromJson(Map<String, dynamic> json) {
    return DiscussionFavoriteResult(
      discussId: _readInt(json['discuss_id']),
      isFavorite: _readBool(json['is_favorite']),
      favCount: _readInt(json['fav_count']),
    );
  }
}

enum NewsEdition {
  campusBuzz('campus_buzz', 'Campus Buzz', 'CAMPUS BUZZ'),
  schoolNews('school_news', 'School News', 'SCHOOL CHRONICLE');

  const NewsEdition(this.wireValue, this.label, this.mastheadTitle);

  final String wireValue;
  final String label;
  final String mastheadTitle;

  static NewsEdition fromWire(String? raw) {
    final norm = (raw ?? '').trim().toLowerCase();
    for (final v in NewsEdition.values) {
      if (v.wireValue == norm) return v;
    }
    return NewsEdition.campusBuzz;
  }
}

enum NewsArticleStatus {
  draft('draft', 'Draft'),
  pendingReview('pending_review', 'Pending Review'),
  published('published', 'Published'),
  rejected('rejected', 'Returned for Revision');

  const NewsArticleStatus(this.wireValue, this.label);

  final String wireValue;
  final String label;

  AppStatusTone get tone => switch (this) {
    NewsArticleStatus.published => AppStatusTone.primary,
    NewsArticleStatus.pendingReview => AppStatusTone.warning,
    NewsArticleStatus.rejected => AppStatusTone.error,
    NewsArticleStatus.draft => AppStatusTone.neutral,
  };

  static NewsArticleStatus fromWire(String? raw) {
    final norm = (raw ?? '').trim().toLowerCase();
    for (final v in NewsArticleStatus.values) {
      if (v.wireValue == norm) return v;
    }
    return NewsArticleStatus.published;
  }
}

enum NewsModerationDecision {
  publish('publish', 'Publish Article'),
  reject('reject', 'Return for Revision');

  const NewsModerationDecision(this.wireValue, this.label);

  final String wireValue;
  final String label;
}

@immutable
final class CampusNewsPage {
  const CampusNewsPage({
    required this.pageId,
    required this.pageNumber,
    required this.headline,
    required this.body,
    this.imageDocumentId,
    this.imagePreviewUrl,
  });

  final int pageId;
  final int pageNumber;
  final String headline;
  final String body;
  final int? imageDocumentId;
  final String? imagePreviewUrl;

  factory CampusNewsPage.fromJson(Map<String, dynamic> json) {
    return CampusNewsPage(
      pageId: _readInt(json['page_id']),
      pageNumber: _readInt(json['page_number'], fallback: 1),
      headline: _readString(json['headline'], fallback: 'Page'),
      body: _readString(json['body']),
      imageDocumentId: _readNullablePositiveInt(json['image_document_id']),
      imagePreviewUrl: _readNullableString(json['image_preview_url']),
    );
  }
}

@immutable
final class NewsPageDraft {
  const NewsPageDraft({
    required this.pageNumber,
    required this.headline,
    required this.body,
    this.imageDocumentId,
  });

  final int pageNumber;
  final String headline;
  final String body;
  final int? imageDocumentId;

  Map<String, dynamic> toJson() => <String, dynamic>{
    'page_number': pageNumber,
    'headline': headline.trim(),
    'body': body.trim(),
    if (imageDocumentId != null && imageDocumentId! > 0)
      'image_document_id': imageDocumentId,
  };
}

@immutable
final class CampusNewsArticle {
  const CampusNewsArticle({
    required this.newsId,
    required this.schoolId,
    this.edition = NewsEdition.campusBuzz,
    this.status = NewsArticleStatus.published,
    required this.headline,
    this.summary,
    this.coverDocumentId,
    this.editorNote,
    this.pages = const <CampusNewsPage>[],
    this.likesCount = 0,
    this.favoritesCount = 0,
    this.isLiked = false,
    this.isFavorite = false,
    this.authorPrimeId,
    this.authorName = 'Campus Reporter',
    this.authorRole = 'student',
    this.threadSummary,
    this.createdAt,
    this.updatedAt,
  });

  final int newsId;
  final int schoolId;
  final NewsEdition edition;
  final NewsArticleStatus status;
  final String headline;
  final String? summary;
  final int? coverDocumentId;
  final String? editorNote;
  final List<CampusNewsPage> pages;
  final int likesCount;
  final int favoritesCount;
  final bool isLiked;
  final bool isFavorite;
  final int? authorPrimeId;
  final String authorName;
  final String authorRole;
  final ContextThreadSummary? threadSummary;
  final String? createdAt;
  final String? updatedAt;

  int get pageCount => pages.length;

  CampusNewsArticle copyWith({
    NewsArticleStatus? status,
    String? editorNote,
    int? likesCount,
    int? favoritesCount,
    bool? isLiked,
    bool? isFavorite,
    ContextThreadSummary? threadSummary,
  }) {
    return CampusNewsArticle(
      newsId: newsId,
      schoolId: schoolId,
      edition: edition,
      status: status ?? this.status,
      headline: headline,
      summary: summary,
      coverDocumentId: coverDocumentId,
      editorNote: editorNote ?? this.editorNote,
      pages: pages,
      likesCount: likesCount ?? this.likesCount,
      favoritesCount: favoritesCount ?? this.favoritesCount,
      isLiked: isLiked ?? this.isLiked,
      isFavorite: isFavorite ?? this.isFavorite,
      authorPrimeId: authorPrimeId,
      authorName: authorName,
      authorRole: authorRole,
      threadSummary: threadSummary ?? this.threadSummary,
      createdAt: createdAt,
      updatedAt: updatedAt,
    );
  }

  factory CampusNewsArticle.fromJson(Map<String, dynamic> json) {
    final rawThread = json['thread_summary'];
    final headline = _readString(
      json['headline'] ?? json['article_headline'],
      fallback: 'Campus Article',
    );
    return CampusNewsArticle(
      newsId: _readInt(json['news_id']),
      schoolId: _readInt(json['school_id'], fallback: 1),
      edition: NewsEdition.fromWire(json['edition']?.toString()),
      status: NewsArticleStatus.fromWire(json['status']?.toString()),
      headline: headline,
      summary: _readNullableString(json['summary']),
      coverDocumentId: _readNullablePositiveInt(json['cover_document_id']),
      editorNote: _readNullableString(json['editor_note']),
      pages: [
        for (final p in _readList(json['pages']))
          CampusNewsPage.fromJson(_readMap(p)),
      ],
      likesCount: _readInt(json['likes_count']),
      favoritesCount: _readInt(json['favorites_count']),
      isLiked: _readBool(json['is_liked']),
      isFavorite: _readBool(json['is_favorite']),
      authorPrimeId: _readNullablePositiveInt(json['author_prime_id']),
      authorName: _readString(json['author_name'], fallback: 'Campus Reporter'),
      authorRole: _readString(json['author_role'], fallback: 'student'),
      threadSummary:
          rawThread is Map
              ? ContextThreadSummary.fromJson(_readMap(rawThread))
              : null,
      createdAt: _readNullableString(json['created_at']),
      updatedAt: _readNullableString(json['updated_at']),
    );
  }
}

@immutable
final class NewsLikeResult {
  const NewsLikeResult({
    required this.newsId,
    required this.isLiked,
    required this.likesCount,
  });

  final int newsId;
  final bool isLiked;
  final int likesCount;

  factory NewsLikeResult.fromJson(Map<String, dynamic> json) {
    return NewsLikeResult(
      newsId: _readInt(json['news_id']),
      isLiked: _readBool(json['is_liked']),
      likesCount: _readInt(json['likes_count']),
    );
  }
}

@immutable
final class NewsFavoriteResult {
  const NewsFavoriteResult({
    required this.newsId,
    required this.isFavorite,
    required this.favoritesCount,
  });

  final int newsId;
  final bool isFavorite;
  final int favoritesCount;

  factory NewsFavoriteResult.fromJson(Map<String, dynamic> json) {
    return NewsFavoriteResult(
      newsId: _readInt(json['news_id']),
      isFavorite: _readBool(json['is_favorite']),
      favoritesCount: _readInt(json['favorites_count']),
    );
  }
}

// =============================================================================
// Shared Parsing Helpers
// =============================================================================

Map<String, dynamic> _readMap(Object? raw) {
  if (raw is Map<String, dynamic>) return raw;
  if (raw is Map) {
    return raw.map((key, value) => MapEntry(key.toString(), value));
  }
  return const <String, dynamic>{};
}

List<Object?> _readList(Object? raw) {
  if (raw is List) return raw.cast<Object?>();
  return const <Object?>[];
}

int _readInt(Object? raw, {int fallback = 0}) {
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim()) ?? fallback;
  return fallback;
}

int? _readNullablePositiveInt(Object? raw) {
  if (raw == null) return null;
  final parsed = _readInt(raw);
  return parsed > 0 ? parsed : null;
}

double _readDouble(Object? raw, {double fallback = 0}) {
  if (raw is double) return raw;
  if (raw is num) return raw.toDouble();
  if (raw is String) return double.tryParse(raw.trim()) ?? fallback;
  return fallback;
}

bool _readBool(Object? raw, {bool fallback = false}) {
  if (raw is bool) return raw;
  if (raw is int) return raw != 0;
  if (raw is String) {
    final lower = raw.trim().toLowerCase();
    if (lower == 'true' || lower == '1') return true;
    if (lower == 'false' || lower == '0') return false;
  }
  return fallback;
}

String _readString(Object? raw, {String fallback = ''}) {
  if (raw is String) {
    final trimmed = raw.trim();
    return trimmed.isEmpty ? fallback : trimmed;
  }
  if (raw != null) {
    final str = raw.toString().trim();
    if (str.isNotEmpty) return str;
  }
  return fallback;
}

String? _readNullableString(Object? raw) {
  if (raw is String) {
    final trimmed = raw.trim();
    return trimmed.isEmpty ? null : trimmed;
  }
  return null;
}
