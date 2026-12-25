import 'package:aya_ui/aya_ui.dart';
import 'package:flutter/material.dart';
import 'package:stacked/stacked.dart';

import '../../core/api/api_exception.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/dms/file_picker_adapter.dart';
import '../../core/social_messaging/social_messaging_api.dart';
import '../../core/social_messaging/social_messaging_models.dart';

enum CampusSocialDomain {
  clubs('Clubs', Icons.groups_2_outlined),
  events('Events', Icons.event_outlined),
  discuss('Discuss & Polls', Icons.poll_outlined),
  news('Campus Buzz & News', Icons.newspaper_outlined);

  const CampusSocialDomain(this.label, this.icon);

  final String label;
  final IconData icon;
}

enum ClubDetailTab {
  about('About', Icons.info_outline),
  members('Members', Icons.people_outline),
  events('Events', Icons.event_note_outlined),
  gallery('Photo Gallery', Icons.photo_library_outlined),
  chat('Club Chat', Icons.forum_outlined);

  const ClubDetailTab(this.label, this.icon);

  final String label;
  final IconData icon;
}

enum EventDetailTab {
  about('About', Icons.info_outline),
  attendees('Attendees & RSVP', Icons.how_to_reg_outlined),
  itineraries('Itineraries', Icons.schedule_outlined),
  gallery('Photo Gallery', Icons.photo_library_outlined),
  chat('Event Chat', Icons.forum_outlined);

  const EventDetailTab(this.label, this.icon);

  final String label;
  final IconData icon;
}

/// Stacked ViewModel for Stage 4 (`S4.2` & `S4.3`) Campus Social & Editorial Hub:
/// - 5-Tab Clubs
/// - 5-Tab Events + Itineraries
/// - Discussion Forum Polls + `ReviewDiscuss` Flagged Moderation
/// - 3D Flip-News Campus Newspaper (`Campus Buzz` & `School News`)
class CampusSocialViewModel extends BaseViewModel {
  CampusSocialViewModel({
    required AuthApi authApi,
    required SocialMessagingApi socialMessagingApi,
    required DmsApi dmsApi,
    required FilePickerAdapter filePicker,
    required Diagnostics diagnostics,
    CampusSocialDomain initialDomain = CampusSocialDomain.clubs,
  }) : _authApi = authApi,
       _api = socialMessagingApi,
       _dmsApi = dmsApi,
       _filePicker = filePicker,
       _diagnostics = diagnostics,
       _activeDomain = initialDomain;

  final AuthApi _authApi;
  final SocialMessagingApi _api;
  final DmsApi _dmsApi;
  final FilePickerAdapter _filePicker;
  final Diagnostics _diagnostics;

  CampusSocialDomain _activeDomain;
  bool _autoSelectOnWide = true;
  bool _submitting = false;
  String? _errorMessage;

  // --- Clubs (S4.2) ---
  List<CampusClubSummary> _clubs = const <CampusClubSummary>[];
  CampusClubDetail? _selectedClub;
  ClubDetailTab _clubTab = ClubDetailTab.about;

  // --- Events (S4.2) ---
  List<CampusEventSummary> _events = const <CampusEventSummary>[];
  CampusEventDetail? _selectedEvent;
  EventDetailTab _eventTab = EventDetailTab.about;

  // --- Discuss & Polls + ReviewDiscuss (S4.3) ---
  List<CampusDiscussionTopic> _discussions = const <CampusDiscussionTopic>[];
  String? _discussCategory;
  bool _discussFavoritesOnly = false;
  bool _discussFlaggedOnly = false;

  // --- Campus Buzz & School News (S4.3) ---
  List<CampusNewsArticle> _newsArticles = const <CampusNewsArticle>[];
  CampusNewsArticle? _selectedArticle;
  NewsEdition _activeEdition = NewsEdition.campusBuzz;
  bool _newsPendingModerationOnly = false;

  // --- Embedded Contextual Thread State (`club`, `event`, `discuss`, `news`) ---
  final Map<String, _ThreadTimelineState> _threadStates =
      <String, _ThreadTimelineState>{};
  final Map<int, DmsDocument> _cachedDmsDocs = <int, DmsDocument>{};

  Session? get session => _authApi.currentSession;
  ActiveContext? get activeContext => session?.activeContext;
  AyaRole get activeRole => activeContext?.role ?? AyaRole.student;
  int? get activePrimeId =>
      activeContext?.primeId ?? session?.memberships.firstOrNull?.primeId;

  bool get isJuniorKids => activeRole == AyaRole.juniorKids;

  bool get isGuest => activeRole == AyaRole.guest;

  bool get canAccessSocial => !isJuniorKids;

  bool get canParticipateInClubsAndDiscuss =>
      !isGuest && !isJuniorKids && activeRole != AyaRole.exStudent;

  bool get canModerateSocial =>
      activeRole == AyaRole.teacher ||
      activeRole == AyaRole.principal ||
      activeRole == AyaRole.schoolAdmin ||
      activeRole == AyaRole.mainAdmin;

  bool get isStudentAuthor => activeRole == AyaRole.student;

  CampusSocialDomain get activeDomain => _activeDomain;
  bool get submitting => _submitting;
  String? get errorMessage => _errorMessage;

  List<CampusClubSummary> get clubs => _clubs;
  CampusClubDetail? get selectedClub => _selectedClub;
  ClubDetailTab get clubTab => _clubTab;

  List<CampusEventSummary> get events => _events;
  CampusEventDetail? get selectedEvent => _selectedEvent;
  EventDetailTab get eventTab => _eventTab;

  List<CampusDiscussionTopic> get discussions => _discussions;
  String? get discussCategory => _discussCategory;
  bool get discussFavoritesOnly => _discussFavoritesOnly;
  bool get discussFlaggedOnly => _discussFlaggedOnly;

  List<CampusNewsArticle> get newsArticles => _newsArticles;
  CampusNewsArticle? get selectedArticle => _selectedArticle;
  NewsEdition get activeEdition => _activeEdition;
  bool get newsPendingModerationOnly => _newsPendingModerationOnly;

  static String _threadStateKey(AppThreadContextType type, int contextId) =>
      '${type.wireValue}:$contextId';

  List<ContextThreadMessage> messagesForThread(
    AppThreadContextType type,
    int contextId,
  ) =>
      _threadStates[_threadStateKey(type, contextId)]?.messages ??
      const <ContextThreadMessage>[];

  ContextThreadSummary? summaryForThread(
    AppThreadContextType type,
    int contextId, {
    ContextThreadSummary? fallback,
  }) => _threadStates[_threadStateKey(type, contextId)]?.summary ?? fallback;

  int latestIdForThread(AppThreadContextType type, int contextId) =>
      _threadStates[_threadStateKey(type, contextId)]?.latestId ?? 0;

  bool isThreadRefreshing(AppThreadContextType type, int contextId) =>
      _threadStates[_threadStateKey(type, contextId)]?.refreshing ?? false;

  bool isThreadSending(AppThreadContextType type, int contextId) =>
      _threadStates[_threadStateKey(type, contextId)]?.sending ?? false;

  String? pendingAttachmentLabelFor(AppThreadContextType type, int contextId) =>
      _threadStates[_threadStateKey(type, contextId)]?.pendingAttachmentLabel;

  int? pendingAttachmentDocIdFor(AppThreadContextType type, int contextId) =>
      _threadStates[_threadStateKey(type, contextId)]?.pendingAttachmentDocId;

  String attachmentLabelFor(int documentId) =>
      _cachedDmsDocs[documentId]?.title ?? 'DMS Attachment #$documentId';

  Future<void> load({bool? autoSelectOnWide}) async {
    if (autoSelectOnWide != null) {
      _autoSelectOnWide = autoSelectOnWide;
    }
    setBusy(true);
    _errorMessage = null;
    notifyListeners();

    try {
      await _loadActiveDomainInternal();
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      _errorMessage = 'Could not load campus social workspace.';
    } finally {
      setBusy(false);
    }
  }

  Future<void> setDomain(
    CampusSocialDomain domain, {
    bool? autoSelectOnWide,
  }) async {
    if (autoSelectOnWide != null) {
      _autoSelectOnWide = autoSelectOnWide;
    }
    if (_activeDomain == domain) return;
    _activeDomain = domain;
    _errorMessage = null;
    await load();
  }

  Future<void> _loadActiveDomainInternal() async {
    switch (_activeDomain) {
      case CampusSocialDomain.clubs:
        _clubs = await _api.listClubs();
        if (_selectedClub != null) {
          final stillExists = _clubs.any(
            (c) => c.clubId == _selectedClub!.clubId,
          );
          if (stillExists) {
            _selectedClub = await _api.getClub(_selectedClub!.clubId);
          } else {
            _selectedClub = null;
          }
        }
        if (_selectedClub == null && _autoSelectOnWide && _clubs.isNotEmpty) {
          _selectedClub = await _api.getClub(_clubs.first.clubId);
        }
        if (_selectedClub != null && _clubTab == ClubDetailTab.chat) {
          await ensureThreadLoaded(
            AppThreadContextType.club,
            _selectedClub!.clubId,
          );
        }
      case CampusSocialDomain.events:
        _events = await _api.listEvents();
        if (_selectedEvent != null) {
          final stillExists = _events.any(
            (e) => e.eventId == _selectedEvent!.eventId,
          );
          if (stillExists) {
            _selectedEvent = await _api.getEvent(_selectedEvent!.eventId);
          } else {
            _selectedEvent = null;
          }
        }
        if (_selectedEvent == null && _autoSelectOnWide && _events.isNotEmpty) {
          _selectedEvent = await _api.getEvent(_events.first.eventId);
        }
        if (_selectedEvent != null && _eventTab == EventDetailTab.chat) {
          await ensureThreadLoaded(
            AppThreadContextType.event,
            _selectedEvent!.eventId,
          );
        }
      case CampusSocialDomain.discuss:
        if (_discussFlaggedOnly && canModerateSocial) {
          _discussions = await _api.listFlaggedDiscussions(
            category: _discussCategory,
          );
        } else {
          _discussFlaggedOnly = false;
          _discussions = await _api.listDiscussions(
            category: _discussCategory,
            favoritesOnly: _discussFavoritesOnly,
          );
        }
      case CampusSocialDomain.news:
        _newsArticles = await _api.listNewsArticles(
          edition: _activeEdition,
          status:
              _newsPendingModerationOnly
                  ? NewsArticleStatus.pendingReview
                  : null,
        );
        if (_selectedArticle != null) {
          final match =
              _newsArticles
                  .where((a) => a.newsId == _selectedArticle!.newsId)
                  .firstOrNull;
          _selectedArticle = match;
        }
        if (_selectedArticle == null &&
            _autoSelectOnWide &&
            _newsArticles.isNotEmpty) {
          _selectedArticle = _newsArticles.first;
        }
    }
  }

  // ---------------------------------------------------------------------------
  // Clubs (`S4.2`)
  // ---------------------------------------------------------------------------

  Future<void> selectClub(int clubId) async {
    _errorMessage = null;
    try {
      final detail = await _api.getClub(clubId);
      _selectedClub = detail;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      notifyListeners();
      if (_clubTab == ClubDetailTab.chat) {
        await ensureThreadLoaded(AppThreadContextType.club, clubId);
      }
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      notifyListeners();
    }
  }

  void clearClubSelection() {
    _selectedClub = null;
    notifyListeners();
  }

  Future<void> setClubTab(ClubDetailTab tab) async {
    _clubTab = tab;
    notifyListeners();
    final club = _selectedClub;
    if (tab == ClubDetailTab.chat && club != null) {
      await ensureThreadLoaded(AppThreadContextType.club, club.clubId);
    }
  }

  Future<CampusClubDetail?> saveClub({
    int? clubId,
    required String title,
    required String category,
    required String description,
    String? meetingSchedule,
    String? clubAbb,
  }) async {
    if (_submitting) return null;
    _submitting = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final saved =
          clubId == null
              ? await _api.createClub(
                title: title,
                category: category,
                description: description,
                meetingSchedule: meetingSchedule,
                clubAbb: clubAbb,
              )
              : await _api.updateClub(
                clubId,
                title: title,
                category: category,
                description: description,
                meetingSchedule: meetingSchedule,
                clubAbb: clubAbb,
              );
      _clubs = await _api.listClubs();
      _selectedClub = saved;
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return saved;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return null;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> joinClub(
    int clubId, {
    int? primeId,
    bool isAdmin = false,
  }) async {
    if (_submitting) return false;
    _submitting = true;
    _errorMessage = null;
    notifyListeners();

    try {
      await _api.joinClub(clubId, primeId: primeId, isAdmin: isAdmin);
      _clubs = await _api.listClubs();
      _selectedClub = await _api.getClub(clubId);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> removeClubMember(int clubId, int memberPrimeId) async {
    if (_submitting) return false;
    _submitting = true;
    _errorMessage = null;
    notifyListeners();

    try {
      await _api.removeClubMember(clubId, memberPrimeId);
      _clubs = await _api.listClubs();
      _selectedClub = await _api.getClub(clubId);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<void> jumpToLinkedEvent(int eventId) async {
    _activeDomain = CampusSocialDomain.events;
    _eventTab = EventDetailTab.about;
    setBusy(true);
    notifyListeners();
    try {
      _events = await _api.listEvents();
      _selectedEvent = await _api.getEvent(eventId);
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      setBusy(false);
    }
  }

  // ---------------------------------------------------------------------------
  // Events & Itineraries (`S4.2`)
  // ---------------------------------------------------------------------------

  Future<void> selectEvent(int eventId) async {
    _errorMessage = null;
    try {
      final detail = await _api.getEvent(eventId);
      _selectedEvent = detail;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      notifyListeners();
      if (_eventTab == EventDetailTab.chat) {
        await ensureThreadLoaded(AppThreadContextType.event, eventId);
      }
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      notifyListeners();
    }
  }

  void clearEventSelection() {
    _selectedEvent = null;
    notifyListeners();
  }

  Future<void> setEventTab(EventDetailTab tab) async {
    _eventTab = tab;
    notifyListeners();
    final ev = _selectedEvent;
    if (tab == EventDetailTab.chat && ev != null) {
      await ensureThreadLoaded(AppThreadContextType.event, ev.eventId);
    }
  }

  Future<CampusEventDetail?> saveEvent({
    int? eventId,
    required String title,
    String eventType = 'campus_event',
    required String location,
    required String description,
    String? startDate,
    String? endDate,
    bool isPublic = false,
    int? clubId,
  }) async {
    if (_submitting) return null;
    _submitting = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final saved =
          eventId == null
              ? await _api.createEvent(
                title: title,
                eventType: eventType,
                location: location,
                description: description,
                startDate: startDate,
                endDate: endDate,
                isPublic: isPublic,
                clubId: clubId,
              )
              : await _api.updateEvent(
                eventId,
                title: title,
                location: location,
                description: description,
                startDate: startDate,
                endDate: endDate,
              );
      _events = await _api.listEvents();
      _selectedEvent = saved;
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return saved;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return null;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> rsvpToEvent(int eventId, EventRsvpStatus status) async {
    if (_submitting) return false;
    _submitting = true;
    _errorMessage = null;
    notifyListeners();

    try {
      await _api.rsvpEvent(eventId, status);
      _events = await _api.listEvents();
      _selectedEvent = await _api.getEvent(eventId);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> saveItinerarySlot({
    required int eventId,
    int? itineraryId,
    required String title,
    String description = '',
    String? location,
    int sortOrder = 1,
    String? startTime,
    String? endTime,
  }) async {
    if (_submitting) return false;
    _submitting = true;
    _errorMessage = null;
    notifyListeners();

    try {
      if (itineraryId == null) {
        await _api.createEventItinerary(
          eventId,
          title: title,
          description: description,
          location: location,
          sortOrder: sortOrder,
          startTime: startTime,
          endTime: endTime,
        );
      } else {
        await _api.updateEventItinerary(
          eventId,
          itineraryId,
          title: title,
          description: description,
          location: location,
          sortOrder: sortOrder,
        );
      }
      _selectedEvent = await _api.getEvent(eventId);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> deleteItinerarySlot(int eventId, int itineraryId) async {
    if (_submitting) return false;
    _submitting = true;
    _errorMessage = null;
    notifyListeners();

    try {
      await _api.deleteEventItinerary(eventId, itineraryId);
      _selectedEvent = await _api.getEvent(eventId);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  // ---------------------------------------------------------------------------
  // Discuss & Polls + `ReviewDiscuss` (`S4.3`)
  // ---------------------------------------------------------------------------

  Future<void> setDiscussCategory(String? category) async {
    if (_discussCategory == category) return;
    _discussCategory = category;
    await load();
  }

  Future<void> toggleDiscussFavoritesOnly(bool enabled) async {
    _discussFavoritesOnly = enabled;
    if (enabled) _discussFlaggedOnly = false;
    await load();
  }

  Future<void> toggleDiscussFlaggedModeration(bool enabled) async {
    if (!canModerateSocial) return;
    _discussFlaggedOnly = enabled;
    if (enabled) _discussFavoritesOnly = false;
    await load();
  }

  Future<CampusDiscussionTopic?> createDiscussionOrPoll({
    required String title,
    required String message,
    required String category,
    List<String> options = const <String>[],
  }) async {
    if (_submitting) return null;
    _submitting = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final created = await _api.createDiscussion(
        title: title,
        message: message,
        category: category,
        options: options,
      );
      _discussFlaggedOnly = false;
      _discussions = await _api.listDiscussions(
        category: _discussCategory,
        favoritesOnly: _discussFavoritesOnly,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return created;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return null;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<void> voteOnPoll(int discussId, int optionId) async {
    try {
      final updated = await _api.voteDiscussionPoll(
        discussId,
        optionId: optionId,
      );
      _replaceDiscussionInList(updated);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      notifyListeners();
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      notifyListeners();
    }
  }

  Future<void> toggleDiscussionFavorite(int discussId) async {
    try {
      await _api.toggleDiscussionFavorite(discussId);
      if (_discussFlaggedOnly && canModerateSocial) {
        _discussions = await _api.listFlaggedDiscussions(
          category: _discussCategory,
        );
      } else {
        _discussions = await _api.listDiscussions(
          category: _discussCategory,
          favoritesOnly: _discussFavoritesOnly,
        );
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      notifyListeners();
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      notifyListeners();
    }
  }

  Future<bool> flagDiscussion(int discussId, String reason) async {
    if (_submitting) return false;
    _submitting = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final updated = await _api.flagDiscussion(discussId, reason: reason);
      _replaceDiscussionInList(updated);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> moderateDiscussion(
    int discussId,
    DiscussionModerationAction action, {
    String? note,
  }) async {
    if (!canModerateSocial || _submitting) return false;
    _submitting = true;
    _errorMessage = null;
    notifyListeners();

    try {
      await _api.moderateDiscussion(discussId, action: action, note: note);
      if (_discussFlaggedOnly) {
        _discussions = await _api.listFlaggedDiscussions(
          category: _discussCategory,
        );
      } else {
        _discussions = await _api.listDiscussions(
          category: _discussCategory,
          favoritesOnly: _discussFavoritesOnly,
        );
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  void _replaceDiscussionInList(CampusDiscussionTopic updated) {
    final idx = _discussions.indexWhere(
      (d) => d.discussId == updated.discussId,
    );
    if (idx >= 0) {
      final copy = List<CampusDiscussionTopic>.of(_discussions);
      copy[idx] = updated;
      _discussions = copy;
    }
  }

  // ---------------------------------------------------------------------------
  // Campus Buzz & School News (`S4.3`)
  // ---------------------------------------------------------------------------

  Future<void> setNewsEdition(NewsEdition edition) async {
    if (_activeEdition == edition) return;
    _activeEdition = edition;
    _selectedArticle = null;
    await load();
  }

  Future<void> toggleNewsPendingModeration(bool enabled) async {
    _newsPendingModerationOnly = enabled;
    _selectedArticle = null;
    await load();
  }

  void selectArticle(CampusNewsArticle article) {
    _selectedArticle = article;
    notifyListeners();
  }

  void clearArticleSelection() {
    _selectedArticle = null;
    notifyListeners();
  }

  Future<CampusNewsArticle?> submitNewsArticle({
    required String headline,
    String? summary,
    required NewsEdition edition,
    required List<NewsPageDraft> pages,
  }) async {
    if (_submitting) return null;
    _submitting = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final created = await _api.createNewsArticle(
        headline: headline,
        summary: summary,
        edition: edition,
        pages: pages,
      );
      _activeEdition = created.edition;
      _newsArticles = await _api.listNewsArticles(
        edition: _activeEdition,
        status:
            _newsPendingModerationOnly ? NewsArticleStatus.pendingReview : null,
      );
      _selectedArticle =
          _newsArticles.where((a) => a.newsId == created.newsId).firstOrNull ??
          created;
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return created;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return null;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> moderateNewsArticle(
    int newsId,
    NewsModerationDecision decision, {
    String? editorNote,
  }) async {
    if (!canModerateSocial || _submitting) return false;
    _submitting = true;
    _errorMessage = null;
    notifyListeners();

    try {
      final updated = await _api.moderateNewsArticle(
        newsId,
        decision: decision,
        editorNote: editorNote,
      );
      if (decision == NewsModerationDecision.publish &&
          _newsPendingModerationOnly) {
        _newsPendingModerationOnly = false;
      }
      _newsArticles = await _api.listNewsArticles(
        edition: _activeEdition,
        status:
            _newsPendingModerationOnly ? NewsArticleStatus.pendingReview : null,
      );
      _selectedArticle =
          _newsArticles.where((a) => a.newsId == updated.newsId).firstOrNull ??
          (_newsArticles.isNotEmpty ? _newsArticles.first : null);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<void> toggleNewsLike(int newsId) async {
    try {
      final res = await _api.toggleNewsLike(newsId);
      _updateArticleReaction(
        newsId,
        isLiked: res.isLiked,
        likesCount: res.likesCount,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      notifyListeners();
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      notifyListeners();
    }
  }

  Future<void> toggleNewsFavorite(int newsId) async {
    try {
      final res = await _api.toggleNewsFavorite(newsId);
      _updateArticleReaction(
        newsId,
        isFavorite: res.isFavorite,
        favoritesCount: res.favoritesCount,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      notifyListeners();
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      notifyListeners();
    }
  }

  void _updateArticleReaction(
    int newsId, {
    bool? isLiked,
    int? likesCount,
    bool? isFavorite,
    int? favoritesCount,
  }) {
    final idx = _newsArticles.indexWhere((a) => a.newsId == newsId);
    if (idx >= 0) {
      final copy = List<CampusNewsArticle>.of(_newsArticles);
      copy[idx] = copy[idx].copyWith(
        isLiked: isLiked,
        likesCount: likesCount,
        isFavorite: isFavorite,
        favoritesCount: favoritesCount,
      );
      _newsArticles = copy;
    }
    if (_selectedArticle?.newsId == newsId) {
      _selectedArticle = _selectedArticle!.copyWith(
        isLiked: isLiked,
        likesCount: likesCount,
        isFavorite: isFavorite,
        favoritesCount: favoritesCount,
      );
    }
  }

  // ---------------------------------------------------------------------------
  // Shared Contextual Thread Engine Helpers (`club`, `event`, `discuss`, `news`)
  // ---------------------------------------------------------------------------

  Future<void> ensureThreadLoaded(
    AppThreadContextType type,
    int contextId, {
    bool deltaOnly = false,
  }) async {
    final key = _threadStateKey(type, contextId);
    final state = _threadStates.putIfAbsent(key, _ThreadTimelineState.new);
    if (state.refreshing) return;
    state.refreshing = true;
    notifyListeners();

    try {
      final afterId = deltaOnly ? state.latestId : 0;
      final page = await _api.listThreadMessages(
        contextType: type,
        contextId: contextId,
        afterId: afterId,
        limit: 100,
      );
      state.summary = page.thread;
      if (deltaOnly) {
        final existing = state.messages.map((m) => m.messageId).toSet();
        state.messages = <ContextThreadMessage>[
          ...state.messages,
          for (final m in page.messages)
            if (!existing.contains(m.messageId)) m,
        ];
      } else {
        state.messages = page.messages;
      }
      if (page.latestId > state.latestId || !deltaOnly) {
        state.latestId = page.latestId;
      }
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      state.refreshing = false;
      notifyListeners();
    }
  }

  Future<bool> sendContextualMessage(
    AppThreadContextType type,
    int contextId,
    String rawBody,
  ) async {
    final key = _threadStateKey(type, contextId);
    final state = _threadStates.putIfAbsent(key, _ThreadTimelineState.new);
    if (state.sending) return false;
    final trimmed = rawBody.trim();
    if (trimmed.isEmpty && state.pendingAttachmentDocId == null) return false;

    state.sending = true;
    notifyListeners();

    try {
      final res = await _api.postThreadMessage(
        contextType: type,
        contextId: contextId,
        body: trimmed,
        attachmentDocumentId: state.pendingAttachmentDocId,
      );
      state.pendingAttachmentDocId = null;
      state.pendingAttachmentLabel = null;
      state.summary = res.thread;
      final existing = state.messages.map((m) => m.messageId).toSet();
      if (!existing.contains(res.message.messageId)) {
        state.messages = <ContextThreadMessage>[...state.messages, res.message];
      }
      if (res.latestId > state.latestId) {
        state.latestId = res.latestId;
      }
      if (type == AppThreadContextType.discuss) {
        final idx = _discussions.indexWhere((d) => d.discussId == contextId);
        if (idx >= 0) {
          final updated = await _api.getDiscussion(contextId);
          _replaceDiscussionInList(updated);
        }
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      return false;
    } finally {
      state.sending = false;
      notifyListeners();
    }
  }

  Future<bool> toggleContextualModeration(
    AppThreadContextType type,
    int contextId,
    bool chatActive,
  ) async {
    if (!canModerateSocial) return false;
    final key = _threadStateKey(type, contextId);
    final state = _threadStates.putIfAbsent(key, _ThreadTimelineState.new);
    try {
      final updated = await _api.setThreadModeration(
        contextType: type,
        contextId: contextId,
        chatActive: chatActive,
      );
      state.summary = updated;
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      notifyListeners();
      return true;
    } on ApiException catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      _errorMessage = error.message;
      notifyListeners();
      return false;
    }
  }

  Future<bool> stageAttachmentForThread(
    AppThreadContextType type,
    int contextId,
  ) async {
    final key = _threadStateKey(type, contextId);
    final state = _threadStates.putIfAbsent(key, _ThreadTimelineState.new);
    try {
      final picked = await _filePicker.pickDocument();
      if (picked == null) return false;
      final scope = DmsRbacPolicy.defaultUploadScope(activeContext);
      final uploaded = await _dmsApi.uploadDocument(
        title: picked.filename,
        category: 'general',
        visibilityScope: scope,
        filename: picked.filename,
        bytes: picked.bytes,
      );
      _cachedDmsDocs[uploaded.documentId] = uploaded;
      state.pendingAttachmentDocId = uploaded.documentId;
      state.pendingAttachmentLabel = picked.filename;
      _diagnostics.record(DiagnosticEvent.dmsWriteSucceeded);
      notifyListeners();
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.dmsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    }
  }

  void clearPendingAttachmentForThread(
    AppThreadContextType type,
    int contextId,
  ) {
    final state = _threadStates[_threadStateKey(type, contextId)];
    if (state == null) return;
    state.pendingAttachmentDocId = null;
    state.pendingAttachmentLabel = null;
    notifyListeners();
  }

  Future<DmsDocument?> resolveAttachmentDocument(int documentId) async {
    final cached = _cachedDmsDocs[documentId];
    if (cached != null) return cached;
    try {
      final doc = await _dmsApi.getDocument(documentId);
      _cachedDmsDocs[documentId] = doc;
      _diagnostics.record(DiagnosticEvent.dmsReadSucceeded);
      return doc;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.dmsReadFailed,
        error,
        stackTrace,
      );
      return null;
    }
  }
}

class _ThreadTimelineState {
  ContextThreadSummary? summary;
  List<ContextThreadMessage> messages = const <ContextThreadMessage>[];
  int latestId = 0;
  bool refreshing = false;
  bool sending = false;
  int? pendingAttachmentDocId;
  String? pendingAttachmentLabel;
}
