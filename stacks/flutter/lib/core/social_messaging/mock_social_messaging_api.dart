import 'package:aya_ui/aya_ui.dart';

import '../api/api_exception.dart';
import '../auth/auth_api.dart';
import '../auth/session.dart';
import 'social_messaging_api.dart';
import 'social_messaging_models.dart';

/// Deterministic in-memory implementation of [SocialMessagingApi] aligned with
/// `Stage4MessagingSocialService.php` (`S4.1`, `S4.2`, `S4.3`).
final class MockSocialMessagingApi implements SocialMessagingApi {
  MockSocialMessagingApi({required AuthApi authApi}) : _authApi = authApi {
    _seedInitialState();
  }

  final AuthApi _authApi;

  static const Set<AppThreadContextType> _staffOnlyContexts =
      <AppThreadContextType>{
        AppThreadContextType.assignTask,
        AppThreadContextType.projectPlan,
        AppThreadContextType.supportFounder,
      };

  final Map<String, _MutableThread> _threadsByKey = <String, _MutableThread>{};
  final Map<int, List<ContextThreadMessage>> _messagesByThreadId =
      <int, List<ContextThreadMessage>>{};
  final Map<int, _MutableClub> _clubsById = <int, _MutableClub>{};
  final Map<int, _MutableEvent> _eventsById = <int, _MutableEvent>{};
  final Map<int, _MutableDiscussion> _discussionsById =
      <int, _MutableDiscussion>{};
  final Map<int, _MutableNewsArticle> _newsById = <int, _MutableNewsArticle>{};

  int _nextThreadId = 100;
  int _nextMessageId = 500;
  int _nextClubId = 20;
  int _nextClubMemberId = 200;
  int _nextEventId = 30;
  int _nextAttendeeId = 300;
  int _nextItineraryId = 400;
  int _nextDiscussId = 40;
  int _nextOptionId = 700;
  int _nextNewsId = 50;
  int _nextNewsPageId = 800;
  int _nextDirectChatContextId = 900;

  Session _requireSession() {
    final session = _authApi.currentSession;
    if (session == null) {
      throw const ApiException(
        statusCode: 401,
        code: 'unauthenticated',
        message: 'Sign in required.',
      );
    }
    return session;
  }

  int _activeSchoolId(Session session) =>
      session.activeContext.schoolId ??
      session.memberships.firstOrNull?.schoolId ??
      1;

  int _activePrimeId(Session session) =>
      session.activeContext.primeId ??
      session.memberships.firstOrNull?.primeId ??
      session.user.userId;

  bool _isStaffOrFacultyRole(AyaRole role) =>
      role == AyaRole.teacher ||
      role == AyaRole.staff ||
      role == AyaRole.principal ||
      role == AyaRole.schoolAdmin ||
      role == AyaRole.mainAdmin ||
      role == AyaRole.trustee;

  bool _isModeratorOrEditorRole(AyaRole role) =>
      role == AyaRole.teacher ||
      role == AyaRole.principal ||
      role == AyaRole.schoolAdmin ||
      role == AyaRole.mainAdmin;

  void _requireModeratorOrEditor(AyaRole role) {
    if (!_isModeratorOrEditorRole(role)) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Requires teacher, principal, or school administrator role.',
      );
    }
  }

  void _requireNotGuest(AyaRole role) {
    if (role == AyaRole.juniorKids) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_minor_access',
        message: 'Junior student accounts cannot access this feature.',
      );
    }
    if (role == AyaRole.guest) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Guest accounts are read-only.',
      );
    }
  }

  static String _threadKey(
    int schoolId,
    AppThreadContextType contextType,
    int contextId,
  ) => '$schoolId:${contextType.wireValue}:$contextId';

  void _seedInitialState() {
    // 1. Clubs (S4.2)
    final roboticsThread = _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.club,
      contextId: 1,
      title: 'Robotics & Maker Club Lounge',
      creatorPrimeId: 104,
      initialMessages: const [
        (
          senderPrimeId: 104,
          senderName: 'Kabir Sharma',
          senderRole: 'teacher',
          body: 'Bring Arduino Uno kits to Lab 2 this Thursday at 3:30 PM.',
          attachmentDocId: null,
        ),
      ],
    );
    _clubsById[1] = _MutableClub(
      clubId: 1,
      schoolId: 1,
      title: 'Robotics & Maker Club',
      category: 'stem',
      clubAbb: 'RMC',
      description:
          'Hands-on Arduino, sensors, 3D printing, and inter-school robotics challenges.',
      meetingSchedule: 'Thursdays • 3:30 PM – 4:45 PM • STEM Lab 2',
      members: <ClubMemberItem>[
        const ClubMemberItem(
          clubMemberId: 101,
          primeId: 104,
          fullName: 'Kabir Sharma',
          role: 'teacher',
          isAdmin: true,
          joinedAt: '2026-12-01T09:00:00Z',
        ),
        const ClubMemberItem(
          clubMemberId: 102,
          primeId: 105,
          fullName: 'Dr. Asha Nair',
          role: 'principal',
          isAdmin: true,
          joinedAt: '2026-12-01T09:05:00Z',
        ),
      ],
      linkedEventIds: <int>[1],
      galleryDocuments: const <CampusGalleryDocItem>[
        CampusGalleryDocItem(
          galleryItemId: 1,
          documentId: 1,
          title: 'Line-Follower Prototype Blueprint',
          previewUrl: '/api/v1/dms/documents/1/preview',
        ),
      ],
      threadKey: roboticsThread.key,
    );

    final literaryThread = _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.club,
      contextId: 2,
      title: 'Literary & Debate Society Lounge',
      creatorPrimeId: 114,
      initialMessages: const [
        (
          senderPrimeId: 114,
          senderName: 'Riya Deshmukh',
          senderRole: 'teacher',
          body: 'Parliamentary debate motions for Friday practice are posted.',
          attachmentDocId: null,
        ),
      ],
    );
    _clubsById[2] = _MutableClub(
      clubId: 2,
      schoolId: 1,
      title: 'Literary & Debate Society',
      category: 'arts',
      clubAbb: 'LDS',
      description:
          'Public speaking, parliamentary debate, poetry slams, and editorial workshops.',
      meetingSchedule: 'Fridays • 2:45 PM – 4:00 PM • Library Seminar Hall',
      members: <ClubMemberItem>[
        const ClubMemberItem(
          clubMemberId: 103,
          primeId: 114,
          fullName: 'Riya Deshmukh',
          role: 'teacher',
          isAdmin: true,
          joinedAt: '2026-12-02T10:00:00Z',
        ),
        const ClubMemberItem(
          clubMemberId: 104,
          primeId: 101,
          fullName: 'Asha Patel',
          role: 'student',
          isAdmin: false,
          joinedAt: '2026-12-03T11:00:00Z',
        ),
      ],
      linkedEventIds: <int>[2],
      galleryDocuments: const <CampusGalleryDocItem>[],
      threadKey: literaryThread.key,
    );

    // 2. Events & Itineraries (S4.2)
    final expoThread = _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.event,
      contextId: 1,
      title: 'Annual Science & Robotics Expo 2027 Chat',
      creatorPrimeId: 104,
      initialMessages: const [
        (
          senderPrimeId: 104,
          senderName: 'Kabir Sharma',
          senderRole: 'teacher',
          body: 'Team table numbers and power strip checklists are ready.',
          attachmentDocId: null,
        ),
      ],
    );
    _eventsById[1] = _MutableEvent(
      eventId: 1,
      schoolId: 1,
      title: 'Annual Science & Robotics Expo 2027',
      eventType: 'academic_showcase',
      location: 'Main Auditorium & Innovation Courtyard',
      shortDescription:
          'Live student robotics demonstrations, solar models, and parent open house.',
      description:
          'Full-day showcase featuring student maker projects, guest STEM keynote, and live robotics arena finals.',
      startDate: '2027-01-18T09:00:00Z',
      endDate: '2027-01-18T16:30:00Z',
      isPublic: true,
      attendees: <EventAttendeeItem>[
        const EventAttendeeItem(
          attendeeId: 201,
          userId: 104,
          primeId: 104,
          fullName: 'Kabir Sharma',
          role: 'teacher',
          rsvpStatus: EventRsvpStatus.going,
          isCoordinator: true,
        ),
        const EventAttendeeItem(
          attendeeId: 202,
          userId: 105,
          primeId: 105,
          fullName: 'Dr. Asha Nair',
          role: 'principal',
          rsvpStatus: EventRsvpStatus.going,
          isCoordinator: false,
        ),
      ],
      itineraries: <EventItinerarySlot>[
        const EventItinerarySlot(
          itineraryId: 301,
          eventId: 1,
          title: 'Inauguration & Keynote Address',
          description: 'Opening remarks and student innovation parade.',
          location: 'Main Auditorium',
          sortOrder: 1,
          startTime: '2027-01-18T09:00:00Z',
          endTime: '2027-01-18T10:15:00Z',
        ),
        const EventItinerarySlot(
          itineraryId: 302,
          eventId: 1,
          title: 'Line-Follower & Autonomous Bot Finals',
          description: 'Timed obstacle runs by Grade 5-10 teams.',
          location: 'Innovation Courtyard',
          sortOrder: 2,
          startTime: '2027-01-18T11:00:00Z',
          endTime: '2027-01-18T13:00:00Z',
        ),
      ],
      galleryDocuments: const <CampusGalleryDocItem>[
        CampusGalleryDocItem(
          galleryItemId: 2,
          documentId: 1,
          title: 'Expo Arena Floorplan',
          previewUrl: '/api/v1/dms/documents/1/preview',
        ),
      ],
      threadKey: expoThread.key,
    );

    final litFestThread = _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.event,
      contextId: 2,
      title: 'Inter-House Debate & Literary Fest Chat',
      creatorPrimeId: 114,
      initialMessages: const [
        (
          senderPrimeId: 114,
          senderName: 'Riya Deshmukh',
          senderRole: 'teacher',
          body: 'Judges panel confirmed for Saturday morning.',
          attachmentDocId: null,
        ),
      ],
    );
    _eventsById[2] = _MutableEvent(
      eventId: 2,
      schoolId: 1,
      title: 'Inter-House Debate & Literary Fest',
      eventType: 'cultural',
      location: 'Library Seminar Hall',
      shortDescription: 'Annual four-house Oxford debate and storytelling cup.',
      description:
          'Students represent their houses across Oxford-format debates, extempore speaking, and original poetry.',
      startDate: '2027-01-25T09:30:00Z',
      endDate: '2027-01-25T14:30:00Z',
      isPublic: false,
      attendees: <EventAttendeeItem>[
        const EventAttendeeItem(
          attendeeId: 203,
          userId: 114,
          primeId: 114,
          fullName: 'Riya Deshmukh',
          role: 'teacher',
          rsvpStatus: EventRsvpStatus.going,
          isCoordinator: true,
        ),
      ],
      itineraries: <EventItinerarySlot>[
        const EventItinerarySlot(
          itineraryId: 303,
          eventId: 2,
          title: 'Preliminary Debate Rounds',
          description: 'Four houses compete on renewable cities motion.',
          location: 'Seminar Rooms A & B',
          sortOrder: 1,
          startTime: '2027-01-25T09:30:00Z',
          endTime: '2027-01-25T11:30:00Z',
        ),
      ],
      galleryDocuments: const <CampusGalleryDocItem>[],
      threadKey: litFestThread.key,
    );

    // 3. Discussions & Polls (`ReviewDiscuss`, S4.3)
    final pollThread = _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.discuss,
      contextId: 1,
      title: 'Which elective workshop should we host for Term 2?',
      creatorPrimeId: 104,
      initialMessages: const [
        (
          senderPrimeId: 101,
          senderName: 'Asha Patel',
          senderRole: 'student',
          body: 'Astronomy night on the terrace would be amazing!',
          attachmentDocId: null,
        ),
      ],
    );
    _discussionsById[1] = _MutableDiscussion(
      discussId: 1,
      schoolId: 1,
      title: 'Which elective workshop should we host for Term 2?',
      message:
          'Vote for your preferred Saturday enrichment workshop next month.',
      category: 'academics',
      hasPoll: true,
      options: <_MutablePollOption>[
        _MutablePollOption(
          optionId: 601,
          label: 'Telescope & Night-Sky Astronomy',
          voterUserIds: <int>{104, 105},
        ),
        _MutablePollOption(
          optionId: 602,
          label: ' Botanical Urban Gardening',
          voterUserIds: <int>{103},
        ),
        _MutablePollOption(
          optionId: 603,
          label: 'Stop-Motion Filmmaking',
          voterUserIds: <int>{114},
        ),
      ],
      favoritePrimeIds: <int>{104},
      authorPrimeId: 104,
      authorName: 'Kabir Sharma',
      authorRole: 'teacher',
      threadKey: pollThread.key,
      createdAt: '2026-12-19T10:00:00Z',
    );

    final topicThread = _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.discuss,
      contextId: 2,
      title: 'Library quiet study hours before Term 2 unit exams',
      creatorPrimeId: 101,
      initialMessages: const [
        (
          senderPrimeId: 105,
          senderName: 'Dr. Asha Nair',
          senderRole: 'principal',
          body: 'We can extend reading room hours until 5:15 PM on weekdays.',
          attachmentDocId: null,
        ),
      ],
    );
    _discussionsById[2] = _MutableDiscussion(
      discussId: 2,
      schoolId: 1,
      title: 'Library quiet study hours before Term 2 unit exams',
      message:
          'Can we keep the second-floor reference room open for an extra hour during revision week?',
      category: 'campus_life',
      hasPoll: false,
      options: <_MutablePollOption>[],
      favoritePrimeIds: <int>{},
      authorPrimeId: 101,
      authorName: 'Asha Patel',
      authorRole: 'student',
      threadKey: topicThread.key,
      createdAt: '2026-12-20T08:30:00Z',
    );

    // 4. Flip-News Campus Newspaper (S4.3)
    final buzzThread = _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.news,
      contextId: 1,
      title: 'Grade 5 Solar Weather Station Goes Live on Rooftop',
      creatorPrimeId: 104,
      initialMessages: const [
        (
          senderPrimeId: 103,
          senderName: 'Meera Patel',
          senderRole: 'guardian',
          body: 'Wonderful initiative by the young environmental team!',
          attachmentDocId: null,
        ),
      ],
    );
    _newsById[1] = _MutableNewsArticle(
      newsId: 1,
      schoolId: 1,
      edition: NewsEdition.campusBuzz,
      status: NewsArticleStatus.published,
      headline: 'Grade 5 Solar Weather Station Goes Live on Rooftop',
      summary:
          'Student meteorologists log daily rainfall, UV index, and wind speed using open hardware.',
      pages: const <CampusNewsPage>[
        CampusNewsPage(
          pageId: 701,
          pageNumber: 1,
          headline: 'Rooftop Sensors Stream Real-Time Campus Weather',
          body:
              'This Monday morning, the Grade 5 STEM team commissioned a solar-powered weather mast atop the Science Wing, recording temperature, barometric pressure, and wind speed every 15 minutes.',
        ),
        CampusNewsPage(
          pageId: 702,
          pageNumber: 2,
          headline: 'Geography Classes Compare Monsoon Trends',
          body:
              'Teachers across Grades 5 to 8 now project the live weather telemetry during morning assembly and compare weekly readings against 10-year regional climate averages.',
        ),
      ],
      likedUserIds: <int>{103, 104, 105},
      favoritePrimeIds: <int>{104},
      authorPrimeId: 104,
      authorName: 'Kabir Sharma',
      authorRole: 'teacher',
      threadKey: buzzThread.key,
      createdAt: '2026-12-18T09:00:00Z',
    );

    final chronicleThread = _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.news,
      contextId: 2,
      title: 'Term 2 Academic Calendar & Sports Day Highlights',
      creatorPrimeId: 105,
      initialMessages: const [],
    );
    _newsById[2] = _MutableNewsArticle(
      newsId: 2,
      schoolId: 1,
      edition: NewsEdition.schoolNews,
      status: NewsArticleStatus.published,
      headline: 'Term 2 Academic Calendar & Sports Day Highlights',
      summary:
          'Official institutional dispatch covering sports finals, music conservatory recitals, and parent workshops.',
      pages: const <CampusNewsPage>[
        CampusNewsPage(
          pageId: 703,
          pageNumber: 1,
          headline: 'Four Houses Gear Up for Annual Athletics Meet',
          body:
              'Track trials and relay heats concluded this week with record participation across junior and middle school divisions.',
        ),
        CampusNewsPage(
          pageId: 704,
          pageNumber: 2,
          headline: 'Parent-Educator Coffee Morning Dates Confirmed',
          body:
              'Grade-level curriculum walkthroughs will take place on the second Saturday of January in the Library Courtyard.',
        ),
      ],
      likedUserIds: <int>{105},
      favoritePrimeIds: <int>{105},
      authorPrimeId: 105,
      authorName: 'Dr. Asha Nair',
      authorRole: 'principal',
      threadKey: chronicleThread.key,
      createdAt: '2026-12-19T12:00:00Z',
    );

    // 5. Remaining 8 of the 12 Unified Thread Contexts (`S4.1`) so all 12 chips
    //    have realistic seeded campus threads out of the box!
    _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.directGroup,
      contextId: 1,
      title: 'Grade 5-A Homeroom Educators & Coordinators',
      creatorPrimeId: 104,
      initialMessages: const [
        (
          senderPrimeId: 104,
          senderName: 'Kabir Sharma',
          senderRole: 'teacher',
          body: 'Field trip consent forms are 95% collected for 5-A.',
          attachmentDocId: null,
        ),
      ],
    );
    _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.lectureDoubt,
      contextId: 101,
      title: 'Fractions & Decimals Lecture Doubt #101',
      creatorPrimeId: 101,
      initialMessages: const [
        (
          senderPrimeId: 101,
          senderName: 'Asha Patel',
          senderRole: 'student',
          body: 'How do we convert recurring decimals into simplest fractions?',
          attachmentDocId: null,
        ),
        (
          senderPrimeId: 104,
          senderName: 'Kabir Sharma',
          senderRole: 'teacher',
          body: 'Multiply by 10^n to align the repeating digits and subtract!',
          attachmentDocId: null,
        ),
      ],
    );
    _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.liveSession,
      contextId: 201,
      title: 'Grade 5 STEM Live Lab Q&A',
      creatorPrimeId: 104,
      initialMessages: const [
        (
          senderPrimeId: 104,
          senderName: 'Kabir Sharma',
          senderRole: 'teacher',
          body: 'Welcome to the live circuit breadboard demonstration.',
          attachmentDocId: null,
        ),
      ],
    );
    _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.enquiry,
      contextId: 301,
      title: 'Admissions Enquiry • Grade 6 Transfer Intake',
      creatorPrimeId: 121,
      initialMessages: const [
        (
          senderPrimeId: 121,
          senderName: 'Nikhil Joshi',
          senderRole: 'staff',
          body: 'Campus tour scheduled for Saturday at 10:30 AM.',
          attachmentDocId: null,
        ),
      ],
    );
    _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.assignTask,
      contextId: 1,
      title: 'Task #1 • December Vendor GST & UPI Fee Ledger Close',
      creatorPrimeId: 105,
      initialMessages: const [
        (
          senderPrimeId: 123,
          senderName: 'Suresh Iyer',
          senderRole: 'staff',
          body: 'Reconciled all Term 2 UPI receipts against bank statement.',
          attachmentDocId: null,
        ),
      ],
    );
    _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.projectPlan,
      contextId: 1,
      title: 'Plan #1 • Annual STEM & Literary Showcase 2027',
      creatorPrimeId: 105,
      initialMessages: const [
        (
          senderPrimeId: 105,
          senderName: 'Dr. Asha Nair',
          senderRole: 'principal',
          body: 'Stage lighting and courtyard stalls approved for Jan 18.',
          attachmentDocId: null,
        ),
      ],
    );
    _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.vacancy,
      contextId: 1,
      title: 'Vacancy Q&A • Middle School Mathematics Educator',
      creatorPrimeId: 122,
      initialMessages: const [
        (
          senderPrimeId: 122,
          senderName: 'Pooja Menon',
          senderRole: 'staff',
          body: 'Demo lesson rubric shared with shortlisted applicants.',
          attachmentDocId: null,
        ),
      ],
    );
    _ensureThreadInternal(
      schoolId: 1,
      contextType: AppThreadContextType.supportFounder,
      contextId: 1,
      title: 'Aya Support Desk • Custom Domain & DMS R2 Quota',
      creatorPrimeId: 105,
      initialMessages: const [
        (
          senderPrimeId: 199,
          senderName: 'Shamik Founder',
          senderRole: 'main_admin',
          body: 'Cloudflare R2 presigned streaming verified healthy.',
          attachmentDocId: null,
        ),
      ],
    );
  }

  _MutableThread _ensureThreadInternal({
    required int schoolId,
    required AppThreadContextType contextType,
    required int contextId,
    required String title,
    required int? creatorPrimeId,
    bool chatActive = true,
    List<int>? participantPrimeIds,
    bool overrideTitle = false,
    List<
          ({
            int? senderPrimeId,
            String senderName,
            String senderRole,
            String body,
            int? attachmentDocId,
          })
        >
        initialMessages =
        const [],
  }) {
    final key = _threadKey(schoolId, contextType, contextId);
    final existing = _threadsByKey[key];
    if (existing != null) {
      if (overrideTitle) {
        existing.title = title;
        existing.chatActive = chatActive;
        if (participantPrimeIds != null && participantPrimeIds.isNotEmpty) {
          existing.participantPrimeIds = participantPrimeIds.toSet();
        }
      }
      return existing;
    }

    final threadId = _nextThreadId++;
    final created = _MutableThread(
      key: key,
      threadId: threadId,
      schoolId: schoolId,
      contextType: contextType,
      contextId: contextId,
      title: title,
      chatActive: chatActive,
      creatorPrimeId: creatorPrimeId,
      participantPrimeIds:
          participantPrimeIds == null || participantPrimeIds.isEmpty
              ? null
              : participantPrimeIds.toSet(),
      updatedAt: '2026-12-21T09:00:00Z',
    );
    _threadsByKey[key] = created;
    final list = <ContextThreadMessage>[];
    for (final seed in initialMessages) {
      final msg = ContextThreadMessage(
        messageId: _nextMessageId++,
        threadId: threadId,
        senderPrimeId: seed.senderPrimeId,
        senderName: seed.senderName,
        senderRole: seed.senderRole,
        body: seed.body,
        attachmentDocumentId: seed.attachmentDocId,
        createdAt: '2026-12-21T09:00:00Z',
      );
      list.add(msg);
      created.messageCount = list.length;
      created.lastMessagePreview = seed.body;
    }
    _messagesByThreadId[threadId] = list;
    return created;
  }

  _MutableThread _resolveAccessibleThread(
    Session session,
    AppThreadContextType contextType,
    int contextId,
  ) {
    final role = session.activeContext.role;
    if (_staffOnlyContexts.contains(contextType) &&
        !_isStaffOrFacultyRole(role)) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'This thread context requires faculty, staff, or administrator role.',
      );
    }
    final schoolId = _activeSchoolId(session);
    final primeId = _activePrimeId(session);

    if (role == AyaRole.mainAdmin &&
        contextType == AppThreadContextType.supportFounder) {
      for (final t in _threadsByKey.values) {
        if (t.contextType == AppThreadContextType.supportFounder &&
            t.contextId == contextId) {
          return t;
        }
      }
    }

    final key = _threadKey(schoolId, contextType, contextId);
    final existing = _threadsByKey[key];
    if (existing != null) {
      if (contextType == AppThreadContextType.directGroup &&
          !_canViewDirectGroup(existing, primeId, role)) {
        throw const ApiException(
          statusCode: 403,
          code: 'forbidden_role',
          message: 'You are not a participant in this direct/group thread.',
        );
      }
      return existing;
    }

    return _ensureThreadInternal(
      schoolId: schoolId,
      contextType: contextType,
      contextId: contextId,
      title: '${contextType.label} #$contextId',
      creatorPrimeId: primeId,
    );
  }

  bool _canViewDirectGroup(_MutableThread thread, int primeId, AyaRole role) {
    if (role.isAdminOrPrincipal) return true;
    final parts = thread.participantPrimeIds;
    if (parts == null || parts.isEmpty) return true;
    return parts.contains(primeId) || thread.creatorPrimeId == primeId;
  }

  // ---------------------------------------------------------------------------
  // S4.1 — Shared 12-Context Threads
  // ---------------------------------------------------------------------------

  @override
  Future<List<ContextThreadSummary>> listThreads({
    AppThreadContextType? contextType,
  }) async {
    final session = _requireSession();
    final role = session.activeContext.role;
    final schoolId = _activeSchoolId(session);
    final primeId = _activePrimeId(session);

    if (contextType != null &&
        _staffOnlyContexts.contains(contextType) &&
        !_isStaffOrFacultyRole(role)) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'This thread context requires faculty, staff, or administrator role.',
      );
    }

    final results = <ContextThreadSummary>[];
    for (final t in _threadsByKey.values) {
      if (t.schoolId != schoolId) continue;
      if (contextType != null && t.contextType != contextType) continue;
      if (_staffOnlyContexts.contains(t.contextType) &&
          !_isStaffOrFacultyRole(role)) {
        continue;
      }
      if (t.contextType == AppThreadContextType.directGroup &&
          !_canViewDirectGroup(t, primeId, role)) {
        continue;
      }
      results.add(t.toSummary());
    }
    results.sort((a, b) => b.threadId.compareTo(a.threadId));
    return results;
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
    final session = _requireSession();
    final role = session.activeContext.role;
    _requireNotGuest(role);

    if (_staffOnlyContexts.contains(contextType) &&
        !_isStaffOrFacultyRole(role)) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'This thread context requires faculty, staff, or administrator role.',
      );
    }

    final trimmedTitle = title.trim();
    if (trimmedTitle.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Thread title is required.',
      );
    }
    if (contextType != AppThreadContextType.directGroup && contextId == null) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'context_id is required for contextual threads.',
      );
    }

    final schoolId = _activeSchoolId(session);
    final primeId = _activePrimeId(session);
    final resolvedContextId = contextId ?? (_nextDirectChatContextId++);
    final participants =
        participantPrimeIds.isEmpty
            ? null
            : <int>{...participantPrimeIds, primeId}.toList();

    final thread = _ensureThreadInternal(
      schoolId: schoolId,
      contextType: contextType,
      contextId: resolvedContextId,
      title: trimmedTitle,
      creatorPrimeId: primeId,
      chatActive: chatActive,
      participantPrimeIds: participants,
      overrideTitle: true,
    );

    if (initialMessage != null && initialMessage.trim().isNotEmpty) {
      final posted = await postThreadMessage(
        contextType: contextType,
        contextId: resolvedContextId,
        body: initialMessage.trim(),
      );
      return posted.thread;
    }

    return thread.toSummary();
  }

  @override
  Future<ContextThreadMessagesPage> listThreadMessages({
    required AppThreadContextType contextType,
    required int contextId,
    int afterId = 0,
    int limit = 50,
  }) async {
    final session = _requireSession();
    final thread = _resolveAccessibleThread(session, contextType, contextId);
    final all =
        _messagesByThreadId[thread.threadId] ?? const <ContextThreadMessage>[];
    final filtered =
        all.where((m) => m.messageId > afterId).take(limit).toList();
    final latestId = all.isEmpty ? 0 : all.last.messageId;
    return ContextThreadMessagesPage(
      thread: thread.toSummary(),
      messages: filtered,
      latestId: latestId,
    );
  }

  @override
  Future<PostedThreadMessageResult> postThreadMessage({
    required AppThreadContextType contextType,
    required int contextId,
    String body = '',
    int? attachmentDocumentId,
  }) async {
    final session = _requireSession();
    final role = session.activeContext.role;
    _requireNotGuest(role);

    final thread = _resolveAccessibleThread(session, contextType, contextId);
    if (!thread.chatActive) {
      throw const ApiException(
        statusCode: 403,
        code: 'thread_chat_disabled',
        message: 'Messaging is currently disabled on this thread.',
      );
    }

    var text = body.trim();
    if (text.isEmpty && attachmentDocumentId == null) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Message body or DMS attachment is required.',
      );
    }
    if (text.isEmpty) {
      text = '[Shared DMS Attachment #$attachmentDocumentId]';
    }

    final primeId = _activePrimeId(session);
    final message = ContextThreadMessage(
      messageId: _nextMessageId++,
      threadId: thread.threadId,
      senderPrimeId: primeId,
      senderName: session.user.name,
      senderRole: role.wireValue,
      body: text,
      attachmentDocumentId: attachmentDocumentId,
      createdAt: '2026-12-21T10:15:00Z',
    );
    final list = _messagesByThreadId.putIfAbsent(
      thread.threadId,
      () => <ContextThreadMessage>[],
    )..add(message);
    thread.messageCount = list.length;
    thread.lastMessagePreview =
        text.length > 240 ? text.substring(0, 240) : text;
    thread.updatedAt = message.createdAt;

    return PostedThreadMessageResult(
      thread: thread.toSummary(),
      message: message,
      latestId: message.messageId,
    );
  }

  @override
  Future<ContextThreadSummary> setThreadModeration({
    required AppThreadContextType contextType,
    required int contextId,
    required bool chatActive,
  }) async {
    final session = _requireSession();
    _requireModeratorOrEditor(session.activeContext.role);
    final thread = _resolveAccessibleThread(session, contextType, contextId);
    thread.chatActive = chatActive;
    thread.updatedAt = '2026-12-21T10:20:00Z';
    return thread.toSummary();
  }

  // ---------------------------------------------------------------------------
  // S4.2 — 5-Tab Clubs
  // ---------------------------------------------------------------------------

  @override
  Future<List<CampusClubSummary>> listClubs() async {
    final session = _requireSession();
    final schoolId = _activeSchoolId(session);
    final primeId = _activePrimeId(session);
    return [
      for (final c in _clubsById.values)
        if (!c.isDeleted && c.schoolId == schoolId) _toClubSummary(c, primeId),
    ];
  }

  @override
  Future<CampusClubDetail> getClub(int clubId) async {
    final session = _requireSession();
    final schoolId = _activeSchoolId(session);
    final primeId = _activePrimeId(session);
    final club = _requireClub(clubId, schoolId);
    return _toClubDetail(club, primeId);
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
    final session = _requireSession();
    final role = session.activeContext.role;
    _requireModeratorOrEditor(role);
    final schoolId = _activeSchoolId(session);
    final primeId = _activePrimeId(session);

    final cleanTitle = title.trim();
    final cleanDesc = description.trim();
    if (cleanTitle.isEmpty || cleanDesc.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Club title and description are required.',
      );
    }

    final clubId = _nextClubId++;
    final abb =
        (clubAbb != null && clubAbb.trim().isNotEmpty)
            ? clubAbb.trim().toUpperCase()
            : cleanTitle
                .replaceAll(RegExp(r'[^A-Za-z0-9]'), '')
                .padRight(3, 'C')
                .substring(0, 3)
                .toUpperCase();
    final thread = _ensureThreadInternal(
      schoolId: schoolId,
      contextType: AppThreadContextType.club,
      contextId: clubId,
      title: '$cleanTitle Lounge',
      creatorPrimeId: primeId,
    );

    final club = _MutableClub(
      clubId: clubId,
      schoolId: schoolId,
      title: cleanTitle,
      category: category.trim().isEmpty ? 'academic' : category.trim(),
      clubAbb: abb,
      description: cleanDesc,
      meetingSchedule:
          meetingSchedule != null && meetingSchedule.trim().isNotEmpty
              ? meetingSchedule.trim()
              : null,
      coverDocumentId: coverDocumentId,
      members: <ClubMemberItem>[
        ClubMemberItem(
          clubMemberId: _nextClubMemberId++,
          primeId: primeId,
          fullName: session.user.name,
          role: role.wireValue,
          isAdmin: true,
          joinedAt: '2026-12-21T10:00:00Z',
        ),
      ],
      linkedEventIds: <int>[],
      galleryDocuments: <CampusGalleryDocItem>[
        for (final docId in galleryDocumentIds)
          CampusGalleryDocItem(
            galleryItemId: docId,
            documentId: docId,
            title: '$cleanTitle Photo',
            previewUrl: '/api/v1/dms/documents/$docId/preview',
          ),
      ],
      threadKey: thread.key,
    );
    _clubsById[clubId] = club;
    return _toClubDetail(club, primeId);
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
    final session = _requireSession();
    _requireModeratorOrEditor(session.activeContext.role);
    final schoolId = _activeSchoolId(session);
    final primeId = _activePrimeId(session);
    final club = _requireClub(clubId, schoolId);

    if (title != null && title.trim().isNotEmpty) club.title = title.trim();
    if (category != null && category.trim().isNotEmpty) {
      club.category = category.trim();
    }
    if (description != null) club.description = description.trim();
    if (meetingSchedule != null) {
      club.meetingSchedule =
          meetingSchedule.trim().isEmpty ? null : meetingSchedule.trim();
    }
    if (clubAbb != null && clubAbb.trim().isNotEmpty) {
      club.clubAbb = clubAbb.trim().toUpperCase();
    }
    if (coverDocumentId != null) club.coverDocumentId = coverDocumentId;
    if (galleryDocumentIds != null) {
      club.galleryDocuments = [
        for (final docId in galleryDocumentIds)
          CampusGalleryDocItem(
            galleryItemId: docId,
            documentId: docId,
            title: '${club.title} Gallery',
            previewUrl: '/api/v1/dms/documents/$docId/preview',
          ),
      ];
    }
    if (linkedEventIds != null) {
      club.linkedEventIds = linkedEventIds.toList();
    }
    return _toClubDetail(club, primeId);
  }

  @override
  Future<void> deleteClub(int clubId) async {
    final session = _requireSession();
    _requireModeratorOrEditor(session.activeContext.role);
    final club = _requireClub(clubId, _activeSchoolId(session));
    club.isDeleted = true;
  }

  @override
  Future<ClubJoinResult> joinClub(
    int clubId, {
    int? primeId,
    bool isAdmin = false,
  }) async {
    final session = _requireSession();
    final role = session.activeContext.role;
    _requireNotGuest(role);
    final schoolId = _activeSchoolId(session);
    final callerPrimeId = _activePrimeId(session);
    final club = _requireClub(clubId, schoolId);

    final targetPrimeId = primeId ?? callerPrimeId;
    if (targetPrimeId != callerPrimeId) {
      _requireModeratorOrEditor(role);
    }

    final existingIdx = club.members.indexWhere(
      (m) => m.primeId == targetPrimeId,
    );
    final memberName =
        targetPrimeId == callerPrimeId
            ? session.user.name
            : 'Campus Member #$targetPrimeId';
    final memberRole =
        targetPrimeId == callerPrimeId ? role.wireValue : 'student';
    final grantAdmin = isAdmin && _isModeratorOrEditorRole(role);

    if (existingIdx >= 0) {
      final prev = club.members[existingIdx];
      club.members[existingIdx] = ClubMemberItem(
        clubMemberId: prev.clubMemberId,
        primeId: prev.primeId,
        fullName: prev.fullName,
        role: prev.role,
        isAdmin: prev.isAdmin || grantAdmin,
        joinedAt: prev.joinedAt,
      );
    } else {
      club.members.add(
        ClubMemberItem(
          clubMemberId: _nextClubMemberId++,
          primeId: targetPrimeId,
          fullName: memberName,
          role: memberRole,
          isAdmin: grantAdmin,
          joinedAt: '2026-12-21T10:05:00Z',
        ),
      );
    }

    return ClubJoinResult(
      clubId: clubId,
      numberOfMembers: club.members.length,
      memberPrimeId: targetPrimeId,
      memberName: memberName,
      isAdmin: grantAdmin,
    );
  }

  @override
  Future<ClubMemberRemovalResult> removeClubMember(
    int clubId,
    int primeId,
  ) async {
    final session = _requireSession();
    final callerPrimeId = _activePrimeId(session);
    if (primeId != callerPrimeId) {
      _requireModeratorOrEditor(session.activeContext.role);
    }
    final club = _requireClub(clubId, _activeSchoolId(session));
    club.members.removeWhere((m) => m.primeId == primeId);
    return ClubMemberRemovalResult(
      removed: true,
      clubId: clubId,
      primeId: primeId,
      numberOfMembers: club.members.length,
    );
  }

  _MutableClub _requireClub(int clubId, int schoolId) {
    final club = _clubsById[clubId];
    if (club == null || club.isDeleted) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Club not found.',
      );
    }
    if (club.schoolId != schoolId) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_school_access',
        message: 'Club belongs to another school.',
      );
    }
    return club;
  }

  CampusClubSummary _toClubSummary(_MutableClub c, int callerPrimeId) {
    final match =
        c.members.where((m) => m.primeId == callerPrimeId).firstOrNull;
    final thread = _threadsByKey[c.threadKey]?.toSummary();
    return CampusClubSummary(
      clubId: c.clubId,
      schoolId: c.schoolId,
      title: c.title,
      category: c.category,
      clubAbb: c.clubAbb,
      description: c.description,
      meetingSchedule: c.meetingSchedule,
      coverDocumentId: c.coverDocumentId,
      numberOfMembers: c.members.length,
      isMember: match != null,
      isAdmin: match?.isAdmin ?? false,
      threadSummary: thread,
    );
  }

  CampusClubDetail _toClubDetail(_MutableClub c, int callerPrimeId) {
    final linked = <ClubLinkedEventItem>[];
    for (final evId in c.linkedEventIds) {
      final ev = _eventsById[evId];
      if (ev != null && !ev.isDeleted && ev.schoolId == c.schoolId) {
        linked.add(
          ClubLinkedEventItem(
            eventId: ev.eventId,
            title: ev.title,
            eventType: ev.eventType,
            location: ev.location,
            startDate: ev.startDate,
            endDate: ev.endDate,
            attendeesCount: ev.goingCount,
          ),
        );
      }
    }
    return CampusClubDetail(
      summary: _toClubSummary(c, callerPrimeId),
      members: List<ClubMemberItem>.unmodifiable(c.members),
      linkedEvents: linked,
      galleryDocuments: List<CampusGalleryDocItem>.unmodifiable(
        c.galleryDocuments,
      ),
    );
  }

  // ---------------------------------------------------------------------------
  // S4.2 — 5-Tab Events & Itineraries
  // ---------------------------------------------------------------------------

  @override
  Future<List<CampusEventSummary>> listEvents({int? clubId}) async {
    final session = _requireSession();
    final schoolId = _activeSchoolId(session);
    Set<int>? allowedIds;
    if (clubId != null) {
      final club = _clubsById[clubId];
      allowedIds = club?.linkedEventIds.toSet() ?? const <int>{};
    }
    return [
      for (final e in _eventsById.values)
        if (!e.isDeleted &&
            e.schoolId == schoolId &&
            (allowedIds == null || allowedIds.contains(e.eventId)))
          _toEventSummary(e, session.user.userId),
    ];
  }

  @override
  Future<CampusEventDetail> getEvent(int eventId) async {
    final session = _requireSession();
    final event = _requireEvent(eventId, _activeSchoolId(session));
    return _toEventDetail(event, session.user.userId);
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
    final session = _requireSession();
    final role = session.activeContext.role;
    _requireModeratorOrEditor(role);
    final schoolId = _activeSchoolId(session);
    final primeId = _activePrimeId(session);

    final cleanTitle = title.trim();
    if (cleanTitle.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Event title is required.',
      );
    }

    final eventId = _nextEventId++;
    final thread = _ensureThreadInternal(
      schoolId: schoolId,
      contextType: AppThreadContextType.event,
      contextId: eventId,
      title: '$cleanTitle Chat',
      creatorPrimeId: primeId,
    );

    final cleanDesc =
        description.trim().isEmpty ? cleanTitle : description.trim();
    final cleanShort =
        (shortDescription != null && shortDescription.trim().isNotEmpty)
            ? shortDescription.trim()
            : cleanDesc;

    final ev = _MutableEvent(
      eventId: eventId,
      schoolId: schoolId,
      title: cleanTitle,
      eventType: eventType.trim().isEmpty ? 'campus_event' : eventType.trim(),
      location: location.trim().isEmpty ? 'Main Campus' : location.trim(),
      shortDescription: cleanShort,
      description: cleanDesc,
      startDate: startDate ?? '2027-01-20T09:00:00Z',
      endDate: endDate ?? '2027-01-20T15:00:00Z',
      isPublic: isPublic,
      lat: lat,
      lng: lng,
      entryFee: entryFee,
      coverDocumentId: coverDocumentId,
      attendees: <EventAttendeeItem>[
        EventAttendeeItem(
          attendeeId: _nextAttendeeId++,
          userId: session.user.userId,
          primeId: primeId,
          fullName: session.user.name,
          role: role.wireValue,
          rsvpStatus: EventRsvpStatus.going,
          isCoordinator: true,
        ),
      ],
      itineraries: <EventItinerarySlot>[
        for (var idx = 0; idx < itineraries.length; idx++)
          EventItinerarySlot(
            itineraryId: _nextItineraryId++,
            eventId: eventId,
            title: itineraries[idx].title.trim(),
            description: itineraries[idx].description.trim(),
            location: itineraries[idx].location,
            sortOrder:
                itineraries[idx].sortOrder > 0
                    ? itineraries[idx].sortOrder
                    : (idx + 1),
            startTime: itineraries[idx].startTime,
            endTime: itineraries[idx].endTime,
            hasEntryFee: itineraries[idx].entryFee > 0,
            entryFee: itineraries[idx].entryFee,
          ),
      ],
      galleryDocuments: <CampusGalleryDocItem>[
        for (final docId in galleryDocumentIds)
          CampusGalleryDocItem(
            galleryItemId: docId,
            documentId: docId,
            title: '$cleanTitle Photo',
            previewUrl: '/api/v1/dms/documents/$docId/preview',
          ),
      ],
      threadKey: thread.key,
    );
    _eventsById[eventId] = ev;

    if (clubId != null) {
      final club = _clubsById[clubId];
      if (club != null &&
          club.schoolId == schoolId &&
          !club.linkedEventIds.contains(eventId)) {
        club.linkedEventIds.add(eventId);
      }
    }

    return _toEventDetail(ev, session.user.userId);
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
    final session = _requireSession();
    _requireModeratorOrEditor(session.activeContext.role);
    final ev = _requireEvent(eventId, _activeSchoolId(session));
    if (title != null && title.trim().isNotEmpty) ev.title = title.trim();
    if (location != null) ev.location = location.trim();
    if (description != null) ev.description = description.trim();
    if (startDate != null && startDate.trim().isNotEmpty) {
      ev.startDate = startDate.trim();
    }
    if (endDate != null && endDate.trim().isNotEmpty) {
      ev.endDate = endDate.trim();
    }
    return _toEventDetail(ev, session.user.userId);
  }

  @override
  Future<void> deleteEvent(int eventId) async {
    final session = _requireSession();
    _requireModeratorOrEditor(session.activeContext.role);
    final ev = _requireEvent(eventId, _activeSchoolId(session));
    ev.isDeleted = true;
  }

  @override
  Future<EventRsvpResult> rsvpEvent(int eventId, EventRsvpStatus status) async {
    final session = _requireSession();
    final role = session.activeContext.role;
    _requireNotGuest(role);
    final ev = _requireEvent(eventId, _activeSchoolId(session));
    final primeId = _activePrimeId(session);
    final uid = session.user.userId;

    final idx = ev.attendees.indexWhere((a) => a.userId == uid);
    if (idx >= 0) {
      final prev = ev.attendees[idx];
      ev.attendees[idx] = EventAttendeeItem(
        attendeeId: prev.attendeeId,
        userId: prev.userId,
        primeId: prev.primeId ?? primeId,
        fullName: prev.fullName,
        role: prev.role,
        rsvpStatus: status,
        isCoordinator: prev.isCoordinator,
      );
    } else {
      ev.attendees.add(
        EventAttendeeItem(
          attendeeId: _nextAttendeeId++,
          userId: uid,
          primeId: primeId,
          fullName: session.user.name,
          role: role.wireValue,
          rsvpStatus: status,
          isCoordinator: false,
        ),
      );
    }

    return EventRsvpResult(
      eventId: eventId,
      rsvpStatus: status,
      attendeesCount: ev.goingCount,
    );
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
    final session = _requireSession();
    _requireModeratorOrEditor(session.activeContext.role);
    final ev = _requireEvent(eventId, _activeSchoolId(session));
    final cleanTitle = title.trim();
    if (cleanTitle.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Itinerary title is required.',
      );
    }
    final slot = EventItinerarySlot(
      itineraryId: _nextItineraryId++,
      eventId: eventId,
      title: cleanTitle,
      description: description.trim(),
      location:
          location != null && location.trim().isNotEmpty
              ? location.trim()
              : null,
      sortOrder: sortOrder,
      startTime: startTime ?? ev.startDate,
      endTime: endTime ?? ev.endDate,
      hasEntryFee: entryFee > 0,
      entryFee: entryFee,
    );
    ev.itineraries.add(slot);
    ev.itineraries.sort((a, b) => a.sortOrder.compareTo(b.sortOrder));
    return slot;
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
    final session = _requireSession();
    _requireModeratorOrEditor(session.activeContext.role);
    final ev = _requireEvent(eventId, _activeSchoolId(session));
    final idx = ev.itineraries.indexWhere((i) => i.itineraryId == itineraryId);
    if (idx < 0) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Itinerary slot not found.',
      );
    }
    final prev = ev.itineraries[idx];
    final updated = EventItinerarySlot(
      itineraryId: prev.itineraryId,
      eventId: prev.eventId,
      title:
          (title != null && title.trim().isNotEmpty)
              ? title.trim()
              : prev.title,
      description: description?.trim() ?? prev.description,
      location:
          location != null
              ? (location.trim().isEmpty ? null : location.trim())
              : prev.location,
      sortOrder: sortOrder ?? prev.sortOrder,
      startTime: prev.startTime,
      endTime: prev.endTime,
      hasEntryFee: prev.hasEntryFee,
      entryFee: prev.entryFee,
    );
    ev.itineraries[idx] = updated;
    ev.itineraries.sort((a, b) => a.sortOrder.compareTo(b.sortOrder));
    return updated;
  }

  @override
  Future<void> deleteEventItinerary(int eventId, int itineraryId) async {
    final session = _requireSession();
    _requireModeratorOrEditor(session.activeContext.role);
    final ev = _requireEvent(eventId, _activeSchoolId(session));
    ev.itineraries.removeWhere((i) => i.itineraryId == itineraryId);
  }

  _MutableEvent _requireEvent(int eventId, int schoolId) {
    final ev = _eventsById[eventId];
    if (ev == null || ev.isDeleted) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Event not found.',
      );
    }
    if (ev.schoolId != schoolId) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_school_access',
        message: 'Event belongs to another school.',
      );
    }
    return ev;
  }

  CampusEventSummary _toEventSummary(_MutableEvent e, int callerUserId) {
    final myAtt =
        e.attendees.where((a) => a.userId == callerUserId).firstOrNull;
    return CampusEventSummary(
      eventId: e.eventId,
      schoolId: e.schoolId,
      title: e.title,
      eventType: e.eventType,
      location: e.location,
      shortDescription: e.shortDescription,
      description: e.description,
      startDate: e.startDate,
      endDate: e.endDate,
      isPublic: e.isPublic,
      lat: e.lat,
      lng: e.lng,
      hasEntryFee: e.entryFee > 0,
      entryFee: e.entryFee,
      coverDocumentId: e.coverDocumentId,
      attendeesCount: e.goingCount,
      myRsvpStatus: myAtt?.rsvpStatus,
      threadSummary: _threadsByKey[e.threadKey]?.toSummary(),
    );
  }

  CampusEventDetail _toEventDetail(_MutableEvent e, int callerUserId) {
    return CampusEventDetail(
      summary: _toEventSummary(e, callerUserId),
      attendees: List<EventAttendeeItem>.unmodifiable(e.attendees),
      itineraries: List<EventItinerarySlot>.unmodifiable(e.itineraries),
      galleryDocuments: List<CampusGalleryDocItem>.unmodifiable(
        e.galleryDocuments,
      ),
    );
  }

  // ---------------------------------------------------------------------------
  // S4.3 — Discussion Polls & `ReviewDiscuss` Moderation
  // ---------------------------------------------------------------------------

  @override
  Future<List<CampusDiscussionTopic>> listDiscussions({
    String? category,
    bool favoritesOnly = false,
    bool flaggedOnly = false,
  }) async {
    final session = _requireSession();
    final role = session.activeContext.role;
    final schoolId = _activeSchoolId(session);
    final primeId = _activePrimeId(session);

    if (flaggedOnly && !_isModeratorOrEditorRole(role)) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'ReviewDiscuss flagged queue requires teacher, principal, or school_admin role.',
      );
    }

    final normCat = category?.trim().toLowerCase();
    final out = <CampusDiscussionTopic>[];
    final sorted =
        _discussionsById.values.toList()
          ..sort((a, b) => b.discussId.compareTo(a.discussId));
    for (final d in sorted) {
      if (d.isDeleted || d.schoolId != schoolId) continue;
      if (normCat != null &&
          normCat.isNotEmpty &&
          d.category.toLowerCase() != normCat) {
        continue;
      }
      if (flaggedOnly) {
        if (!d.isFlagged && d.moderationStatus != 'flagged_pending') continue;
      } else {
        if (d.moderationStatus == 'hidden_removed') continue;
      }
      final mapped = _toDiscussionTopic(d, session.user.userId, primeId);
      if (favoritesOnly && !mapped.isFavorite) continue;
      out.add(mapped);
    }
    return out;
  }

  @override
  Future<List<CampusDiscussionTopic>> listFlaggedDiscussions({
    String? category,
  }) => listDiscussions(category: category, flaggedOnly: true);

  @override
  Future<CampusDiscussionTopic> getDiscussion(int discussId) async {
    final session = _requireSession();
    final d = _requireDiscussion(discussId, _activeSchoolId(session));
    if (d.moderationStatus == 'hidden_removed' &&
        !_isModeratorOrEditorRole(session.activeContext.role)) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Discussion topic not found.',
      );
    }
    return _toDiscussionTopic(d, session.user.userId, _activePrimeId(session));
  }

  @override
  Future<CampusDiscussionTopic> createDiscussion({
    required String title,
    String message = '',
    String category = 'general',
    List<String> options = const <String>[],
  }) async {
    final session = _requireSession();
    final role = session.activeContext.role;
    _requireNotGuest(role);
    final schoolId = _activeSchoolId(session);
    final primeId = _activePrimeId(session);

    final cleanTitle = title.trim();
    final cleanMsg = message.trim().isEmpty ? cleanTitle : message.trim();
    if (cleanTitle.isEmpty && cleanMsg.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Discussion title or message is required.',
      );
    }
    final cleanOpts = [
      for (final o in options)
        if (o.trim().isNotEmpty) o.trim(),
    ];
    if (cleanOpts.isNotEmpty && cleanOpts.length < 2) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Polls require at least 2 options.',
      );
    }

    final discussId = _nextDiscussId++;
    final resolvedTitle =
        cleanTitle.isNotEmpty
            ? cleanTitle
            : (cleanMsg.length > 80 ? cleanMsg.substring(0, 80) : cleanMsg);
    final thread = _ensureThreadInternal(
      schoolId: schoolId,
      contextType: AppThreadContextType.discuss,
      contextId: discussId,
      title: resolvedTitle,
      creatorPrimeId: primeId,
    );

    final disc = _MutableDiscussion(
      discussId: discussId,
      schoolId: schoolId,
      title: resolvedTitle,
      message: cleanMsg,
      category: category.trim().isEmpty ? 'general' : category.trim(),
      hasPoll: cleanOpts.isNotEmpty,
      options: [
        for (final lbl in cleanOpts)
          _MutablePollOption(
            optionId: _nextOptionId++,
            label: lbl,
            voterUserIds: <int>{},
          ),
      ],
      favoritePrimeIds: <int>{},
      authorPrimeId: primeId,
      authorName: session.user.name,
      authorRole: role.wireValue,
      threadKey: thread.key,
      createdAt: '2026-12-21T10:30:00Z',
    );
    _discussionsById[discussId] = disc;
    return _toDiscussionTopic(disc, session.user.userId, primeId);
  }

  @override
  Future<void> deleteDiscussion(int discussId) async {
    final session = _requireSession();
    final role = session.activeContext.role;
    final primeId = _activePrimeId(session);
    final d = _requireDiscussion(discussId, _activeSchoolId(session));
    if (d.authorPrimeId != primeId && !_isModeratorOrEditorRole(role)) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Only the author or a moderator may delete a discussion.',
      );
    }
    d.isDeleted = true;
  }

  @override
  Future<CampusDiscussionTopic> voteDiscussionPoll(
    int discussId, {
    required int optionId,
  }) async {
    final session = _requireSession();
    _requireNotGuest(session.activeContext.role);
    final d = _requireDiscussion(discussId, _activeSchoolId(session));
    if (!d.hasPoll) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'This discussion topic does not have a poll.',
      );
    }
    final target = d.options.where((o) => o.optionId == optionId).firstOrNull;
    if (target == null) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Poll option does not belong to this discussion.',
      );
    }
    final uid = session.user.userId;
    for (final opt in d.options) {
      opt.voterUserIds.remove(uid);
    }
    target.voterUserIds.add(uid);
    return _toDiscussionTopic(d, uid, _activePrimeId(session));
  }

  @override
  Future<DiscussionFavoriteResult> toggleDiscussionFavorite(
    int discussId, {
    bool? favorite,
  }) async {
    final session = _requireSession();
    final primeId = _activePrimeId(session);
    final d = _requireDiscussion(discussId, _activeSchoolId(session));
    final current = d.favoritePrimeIds.contains(primeId);
    final next = favorite ?? !current;
    if (next) {
      d.favoritePrimeIds.add(primeId);
    } else {
      d.favoritePrimeIds.remove(primeId);
    }
    return DiscussionFavoriteResult(
      discussId: discussId,
      isFavorite: next,
      favCount: d.favoritePrimeIds.length,
    );
  }

  @override
  Future<CampusDiscussionTopic> flagDiscussion(
    int discussId, {
    required String reason,
  }) async {
    final session = _requireSession();
    _requireNotGuest(session.activeContext.role);
    final cleanReason = reason.trim();
    if (cleanReason.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Flag reason is required.',
      );
    }
    final d = _requireDiscussion(discussId, _activeSchoolId(session));
    d.flaggerUserIds.add(session.user.userId);
    d.isFlagged = true;
    d.flagReason = cleanReason;
    d.moderationStatus = 'flagged_pending';
    return _toDiscussionTopic(d, session.user.userId, _activePrimeId(session));
  }

  @override
  Future<CampusDiscussionTopic> moderateDiscussion(
    int discussId, {
    required DiscussionModerationAction action,
    String? note,
  }) async {
    final session = _requireSession();
    _requireModeratorOrEditor(session.activeContext.role);
    final d = _requireDiscussion(discussId, _activeSchoolId(session));
    d.moderationNote =
        (note != null && note.trim().isNotEmpty) ? note.trim() : null;
    if (action == DiscussionModerationAction.approveKeep) {
      d.isFlagged = false;
      d.moderationStatus = 'approved_kept';
    } else {
      d.isFlagged = true;
      d.moderationStatus = 'hidden_removed';
    }
    return _toDiscussionTopic(d, session.user.userId, _activePrimeId(session));
  }

  _MutableDiscussion _requireDiscussion(int discussId, int schoolId) {
    final d = _discussionsById[discussId];
    if (d == null || d.isDeleted) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'Discussion topic not found.',
      );
    }
    if (d.schoolId != schoolId) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_school_access',
        message: 'Discussion belongs to another school.',
      );
    }
    return d;
  }

  CampusDiscussionTopic _toDiscussionTopic(
    _MutableDiscussion d,
    int callerUserId,
    int callerPrimeId,
  ) {
    final totalVotes = d.options.fold<int>(
      0,
      (sum, o) => sum + o.voterUserIds.length,
    );
    int? myVoteId;
    final opts = <DiscussionPollOption>[];
    for (final o in d.options) {
      if (o.voterUserIds.contains(callerUserId)) {
        myVoteId = o.optionId;
      }
      final count = o.voterUserIds.length;
      final pct =
          totalVotes > 0 ? ((count / totalVotes) * 1000.0).round() / 10.0 : 0.0;
      opts.add(
        DiscussionPollOption(
          optionId: o.optionId,
          label: o.label,
          voteCount: count,
          percentage: pct,
        ),
      );
    }
    return CampusDiscussionTopic(
      discussId: d.discussId,
      schoolId: d.schoolId,
      title: d.title,
      message: d.message,
      category: d.category,
      hasPoll: d.hasPoll,
      totalVoteCount: totalVotes,
      options: opts,
      myVoteOptionId: myVoteId,
      favCount: d.favoritePrimeIds.length,
      isFavorite: d.favoritePrimeIds.contains(callerPrimeId),
      isFlagged: d.isFlagged,
      flagCount:
          d.flaggerUserIds.isEmpty && d.isFlagged ? 1 : d.flaggerUserIds.length,
      flagReason: d.flagReason,
      moderationStatus: d.moderationStatus,
      moderationNote: d.moderationNote,
      authorPrimeId: d.authorPrimeId,
      authorName: d.authorName,
      authorRole: d.authorRole,
      threadSummary: _threadsByKey[d.threadKey]?.toSummary(),
      createdAt: d.createdAt,
    );
  }

  // ---------------------------------------------------------------------------
  // S4.3 — Flip-News Campus Newspaper
  // ---------------------------------------------------------------------------

  @override
  Future<List<CampusNewsArticle>> listNewsArticles({
    NewsEdition? edition,
    NewsArticleStatus? status,
  }) async {
    final session = _requireSession();
    final role = session.activeContext.role;
    final schoolId = _activeSchoolId(session);
    final primeId = _activePrimeId(session);
    final isEditor = _isModeratorOrEditorRole(role);

    final sorted =
        _newsById.values.toList()..sort((a, b) => b.newsId.compareTo(a.newsId));
    final out = <CampusNewsArticle>[];
    for (final n in sorted) {
      if (n.isDeleted || n.schoolId != schoolId) continue;
      if (edition != null && n.edition != edition) continue;
      if (isEditor) {
        if (status != null && n.status != status) continue;
      } else {
        if (status == NewsArticleStatus.pendingReview ||
            status == NewsArticleStatus.rejected ||
            status == NewsArticleStatus.draft) {
          if (n.status != status || n.authorPrimeId != primeId) continue;
        } else {
          if (n.status != NewsArticleStatus.published &&
              n.authorPrimeId != primeId) {
            continue;
          }
          if (status != null && n.status != status) continue;
        }
      }
      out.add(_toNewsArticle(n, session.user.userId, primeId));
    }
    return out;
  }

  @override
  Future<CampusNewsArticle> getNewsArticle(int newsId) async {
    final session = _requireSession();
    final role = session.activeContext.role;
    final primeId = _activePrimeId(session);
    final n = _requireNews(newsId, _activeSchoolId(session));
    final isEditor = _isModeratorOrEditorRole(role);
    if (n.status != NewsArticleStatus.published &&
        !isEditor &&
        n.authorPrimeId != primeId) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message:
            'Unpublished articles are only visible to their author and faculty editors.',
      );
    }
    return _toNewsArticle(n, session.user.userId, primeId);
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
    final session = _requireSession();
    final role = session.activeContext.role;
    _requireNotGuest(role);
    final schoolId = _activeSchoolId(session);
    final primeId = _activePrimeId(session);
    final isEditor = _isModeratorOrEditorRole(role);

    final cleanHeadline = headline.trim();
    if (cleanHeadline.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Article headline is required.',
      );
    }
    final validDrafts =
        pages
            .where((p) => p.body.trim().isNotEmpty || p.imageDocumentId != null)
            .toList();
    if (validDrafts.isEmpty) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'At least one flip-reader page is required.',
      );
    }

    // Student / non-editor submissions strictly enter pending_review!
    final resolvedStatus =
        !isEditor
            ? NewsArticleStatus.pendingReview
            : (status == NewsArticleStatus.draft ||
                    status == NewsArticleStatus.pendingReview ||
                    status == NewsArticleStatus.published
                ? status!
                : NewsArticleStatus.published);

    final newsId = _nextNewsId++;
    final thread = _ensureThreadInternal(
      schoolId: schoolId,
      contextType: AppThreadContextType.news,
      contextId: newsId,
      title: cleanHeadline,
      creatorPrimeId: primeId,
    );

    final builtPages = <CampusNewsPage>[
      for (var i = 0; i < validDrafts.length; i++)
        CampusNewsPage(
          pageId: _nextNewsPageId++,
          pageNumber:
              validDrafts[i].pageNumber > 0
                  ? validDrafts[i].pageNumber
                  : (i + 1),
          headline:
              validDrafts[i].headline.trim().isEmpty
                  ? 'Page ${i + 1}'
                  : validDrafts[i].headline.trim(),
          body: validDrafts[i].body.trim(),
          imageDocumentId: validDrafts[i].imageDocumentId,
          imagePreviewUrl:
              validDrafts[i].imageDocumentId != null
                  ? '/api/v1/dms/documents/${validDrafts[i].imageDocumentId}/preview'
                  : null,
        ),
    ];

    final article = _MutableNewsArticle(
      newsId: newsId,
      schoolId: schoolId,
      edition: edition,
      status: resolvedStatus,
      headline: cleanHeadline,
      summary:
          summary != null && summary.trim().isNotEmpty ? summary.trim() : null,
      coverDocumentId: coverDocumentId,
      pages: builtPages,
      likedUserIds: <int>{},
      favoritePrimeIds: <int>{},
      authorPrimeId: primeId,
      authorName: session.user.name,
      authorRole: role.wireValue,
      threadKey: thread.key,
      createdAt: '2026-12-21T10:40:00Z',
    );
    _newsById[newsId] = article;
    return _toNewsArticle(article, session.user.userId, primeId);
  }

  @override
  Future<CampusNewsArticle> updateNewsArticle(
    int newsId, {
    String? headline,
    String? summary,
    NewsEdition? edition,
    List<NewsPageDraft>? pages,
  }) async {
    final session = _requireSession();
    final role = session.activeContext.role;
    final primeId = _activePrimeId(session);
    final n = _requireNews(newsId, _activeSchoolId(session));
    final isEditor = _isModeratorOrEditorRole(role);
    if (!isEditor && n.authorPrimeId != primeId) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Only the author or a faculty editor may edit this article.',
      );
    }
    if (!isEditor && n.status == NewsArticleStatus.published) {
      n.status = NewsArticleStatus.pendingReview;
    }
    if (headline != null && headline.trim().isNotEmpty) {
      n.headline = headline.trim();
    }
    if (summary != null) {
      n.summary = summary.trim().isEmpty ? null : summary.trim();
    }
    if (edition != null) n.edition = edition;
    if (pages != null && pages.isNotEmpty) {
      n.pages = [
        for (var i = 0; i < pages.length; i++)
          CampusNewsPage(
            pageId: _nextNewsPageId++,
            pageNumber: pages[i].pageNumber > 0 ? pages[i].pageNumber : (i + 1),
            headline:
                pages[i].headline.trim().isEmpty
                    ? 'Page ${i + 1}'
                    : pages[i].headline.trim(),
            body: pages[i].body.trim(),
            imageDocumentId: pages[i].imageDocumentId,
            imagePreviewUrl:
                pages[i].imageDocumentId != null
                    ? '/api/v1/dms/documents/${pages[i].imageDocumentId}/preview'
                    : null,
          ),
      ];
    }
    return _toNewsArticle(n, session.user.userId, primeId);
  }

  @override
  Future<void> deleteNewsArticle(int newsId) async {
    final session = _requireSession();
    final role = session.activeContext.role;
    final primeId = _activePrimeId(session);
    final n = _requireNews(newsId, _activeSchoolId(session));
    if (!_isModeratorOrEditorRole(role) && n.authorPrimeId != primeId) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_role',
        message: 'Only the author or a faculty editor may delete this article.',
      );
    }
    n.isDeleted = true;
  }

  @override
  Future<CampusNewsArticle> moderateNewsArticle(
    int newsId, {
    required NewsModerationDecision decision,
    String? editorNote,
  }) async {
    final session = _requireSession();
    _requireModeratorOrEditor(session.activeContext.role);
    final primeId = _activePrimeId(session);
    final n = _requireNews(newsId, _activeSchoolId(session));
    if (n.authorPrimeId == primeId) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_self_review',
        message: 'Authors cannot review or publish their own articles.',
      );
    }
    n.status =
        decision == NewsModerationDecision.publish
            ? NewsArticleStatus.published
            : NewsArticleStatus.rejected;
    n.editorNote =
        (editorNote != null && editorNote.trim().isNotEmpty)
            ? editorNote.trim()
            : null;
    return _toNewsArticle(n, session.user.userId, _activePrimeId(session));
  }

  @override
  Future<NewsLikeResult> toggleNewsLike(int newsId) async {
    final session = _requireSession();
    final n = _requireNews(newsId, _activeSchoolId(session));
    if (n.status != NewsArticleStatus.published) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Only published articles can be liked.',
      );
    }
    final uid = session.user.userId;
    final liked = !n.likedUserIds.contains(uid);
    if (liked) {
      n.likedUserIds.add(uid);
    } else {
      n.likedUserIds.remove(uid);
    }
    return NewsLikeResult(
      newsId: newsId,
      isLiked: liked,
      likesCount: n.likedUserIds.length,
    );
  }

  @override
  Future<NewsFavoriteResult> toggleNewsFavorite(int newsId) async {
    final session = _requireSession();
    final primeId = _activePrimeId(session);
    final n = _requireNews(newsId, _activeSchoolId(session));
    if (n.status != NewsArticleStatus.published) {
      throw const ApiException(
        statusCode: 422,
        code: 'validation_error',
        message: 'Only published articles can be bookmarked.',
      );
    }
    final fav = !n.favoritePrimeIds.contains(primeId);
    if (fav) {
      n.favoritePrimeIds.add(primeId);
    } else {
      n.favoritePrimeIds.remove(primeId);
    }
    return NewsFavoriteResult(
      newsId: newsId,
      isFavorite: fav,
      favoritesCount: n.favoritePrimeIds.length,
    );
  }

  _MutableNewsArticle _requireNews(int newsId, int schoolId) {
    final n = _newsById[newsId];
    if (n == null || n.isDeleted) {
      throw const ApiException(
        statusCode: 404,
        code: 'not_found',
        message: 'News article not found.',
      );
    }
    if (n.schoolId != schoolId) {
      throw const ApiException(
        statusCode: 403,
        code: 'forbidden_school_access',
        message: 'News article belongs to another school.',
      );
    }
    return n;
  }

  CampusNewsArticle _toNewsArticle(
    _MutableNewsArticle n,
    int callerUserId,
    int callerPrimeId,
  ) {
    return CampusNewsArticle(
      newsId: n.newsId,
      schoolId: n.schoolId,
      edition: n.edition,
      status: n.status,
      headline: n.headline,
      summary: n.summary,
      coverDocumentId: n.coverDocumentId,
      editorNote: n.editorNote,
      pages: List<CampusNewsPage>.unmodifiable(n.pages),
      likesCount: n.likedUserIds.length,
      favoritesCount: n.favoritePrimeIds.length,
      isLiked: n.likedUserIds.contains(callerUserId),
      isFavorite: n.favoritePrimeIds.contains(callerPrimeId),
      authorPrimeId: n.authorPrimeId,
      authorName: n.authorName,
      authorRole: n.authorRole,
      threadSummary: _threadsByKey[n.threadKey]?.toSummary(),
      createdAt: n.createdAt,
      updatedAt: n.createdAt,
    );
  }
}

class _MutableThread {
  _MutableThread({
    required this.key,
    required this.threadId,
    required this.schoolId,
    required this.contextType,
    required this.contextId,
    required this.title,
    this.chatActive = true,
    this.creatorPrimeId,
    this.participantPrimeIds,
    this.updatedAt,
  });

  final String key;
  final int threadId;
  final int schoolId;
  final AppThreadContextType contextType;
  final int contextId;
  String title;
  bool chatActive;
  final int? creatorPrimeId;
  Set<int>? participantPrimeIds;
  int messageCount = 0;
  String? lastMessagePreview;
  String? updatedAt;

  ContextThreadSummary toSummary() => ContextThreadSummary(
    threadId: threadId,
    schoolId: schoolId,
    contextType: contextType,
    contextId: contextId,
    title: title,
    chatActive: chatActive,
    messageCount: messageCount,
    lastMessagePreview: lastMessagePreview,
    updatedAt: updatedAt,
  );
}

class _MutableClub {
  _MutableClub({
    required this.clubId,
    required this.schoolId,
    required this.title,
    required this.category,
    required this.clubAbb,
    required this.description,
    this.meetingSchedule,
    this.coverDocumentId,
    required this.members,
    required this.linkedEventIds,
    required this.galleryDocuments,
    required this.threadKey,
  });

  final int clubId;
  final int schoolId;
  String title;
  String category;
  String clubAbb;
  String description;
  String? meetingSchedule;
  int? coverDocumentId;
  final List<ClubMemberItem> members;
  List<int> linkedEventIds;
  List<CampusGalleryDocItem> galleryDocuments;
  final String threadKey;
  bool isDeleted = false;
}

class _MutableEvent {
  _MutableEvent({
    required this.eventId,
    required this.schoolId,
    required this.title,
    required this.eventType,
    this.location,
    required this.shortDescription,
    required this.description,
    this.startDate,
    this.endDate,
    this.isPublic = false,
    this.lat,
    this.lng,
    this.entryFee = 0,
    this.coverDocumentId,
    required this.attendees,
    required this.itineraries,
    required this.galleryDocuments,
    required this.threadKey,
  });

  final int eventId;
  final int schoolId;
  String title;
  String eventType;
  String? location;
  String shortDescription;
  String description;
  String? startDate;
  String? endDate;
  bool isPublic;
  double? lat;
  double? lng;
  double entryFee;
  int? coverDocumentId;
  final List<EventAttendeeItem> attendees;
  final List<EventItinerarySlot> itineraries;
  final List<CampusGalleryDocItem> galleryDocuments;
  final String threadKey;
  bool isDeleted = false;

  int get goingCount =>
      attendees.where((a) => a.rsvpStatus == EventRsvpStatus.going).length;
}

class _MutablePollOption {
  _MutablePollOption({
    required this.optionId,
    required this.label,
    required this.voterUserIds,
  });

  final int optionId;
  final String label;
  final Set<int> voterUserIds;
}

class _MutableDiscussion {
  _MutableDiscussion({
    required this.discussId,
    required this.schoolId,
    required this.title,
    required this.message,
    required this.category,
    required this.hasPoll,
    required this.options,
    required this.favoritePrimeIds,
    this.authorPrimeId,
    required this.authorName,
    required this.authorRole,
    required this.threadKey,
    this.createdAt,
  });

  final int discussId;
  final int schoolId;
  final String title;
  final String message;
  final String category;
  final bool hasPoll;
  final List<_MutablePollOption> options;
  final Set<int> favoritePrimeIds;
  final Set<int> flaggerUserIds = <int>{};
  bool isFlagged = false;
  String? flagReason;
  String moderationStatus = 'active';
  String? moderationNote;
  final int? authorPrimeId;
  final String authorName;
  final String authorRole;
  final String threadKey;
  final String? createdAt;
  bool isDeleted = false;
}

class _MutableNewsArticle {
  _MutableNewsArticle({
    required this.newsId,
    required this.schoolId,
    required this.edition,
    required this.status,
    required this.headline,
    this.summary,
    this.coverDocumentId,
    required this.pages,
    required this.likedUserIds,
    required this.favoritePrimeIds,
    this.authorPrimeId,
    required this.authorName,
    required this.authorRole,
    required this.threadKey,
    this.createdAt,
  });

  final int newsId;
  final int schoolId;
  NewsEdition edition;
  NewsArticleStatus status;
  String headline;
  String? summary;
  int? coverDocumentId;
  String? editorNote;
  List<CampusNewsPage> pages;
  final Set<int> likedUserIds;
  final Set<int> favoritePrimeIds;
  final int? authorPrimeId;
  final String authorName;
  final String authorRole;
  final String threadKey;
  final String? createdAt;
  bool isDeleted = false;
}
