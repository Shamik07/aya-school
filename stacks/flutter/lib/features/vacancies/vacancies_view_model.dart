import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/dms/dms_api.dart';
import '../../core/dms/dms_models.dart';
import '../../core/workflows_hiring/mock_workflows_hiring_api.dart';
import '../../core/workflows_hiring/workflows_hiring_api.dart';
import '../../core/workflows_hiring/workflows_hiring_models.dart';

enum VacancyWorkspaceMode {
  schoolHiring('School Hiring & Vacancies'),
  candidatePortal('My Candidate Profile & Applications');

  const VacancyWorkspaceMode(this.label);

  final String label;
}

enum SchoolVacancyTab {
  openVacancies('Open Vacancies'),
  manageVacancies('Post & Manage Vacancies'),
  applicantReplies('Applicant Replies'),
  shortlistedInterviews('Shortlisted & Interviews'),
  hiringReviews('Teacher & Candidate Reviews'),
  qaMessages('Hiring Q&A Messages');

  const SchoolVacancyTab(this.label);

  final String label;
}

enum CandidatePortalTab {
  bioQualifications('Bio & Qualifications'),
  resumeVault('DMS Resume Vault'),
  teachingSubjects('Teaching Subjects'),
  appliedPosts('Applied Posts'),
  candidateReviews('Candidate Reviews');

  const CandidatePortalTab(this.label);

  final String label;
}

class VacanciesViewModel extends BaseViewModel {
  VacanciesViewModel(
    this._authApi,
    this._workflowsApi,
    this._dmsApi,
    this._diagnostics,
  );

  final AuthApi _authApi;
  final WorkflowsHiringApi _workflowsApi;
  final DmsApi _dmsApi;
  final Diagnostics _diagnostics;

  VacancyWorkspaceMode _mode = VacancyWorkspaceMode.schoolHiring;
  SchoolVacancyTab _schoolTab = SchoolVacancyTab.openVacancies;
  CandidatePortalTab _candidateTab = CandidatePortalTab.bioQualifications;

  VacancyRoleType? _roleFilter;
  VacancyReplyStatus? _replyStatusFilter;
  String _searchQuery = '';

  List<VacancyRecord> _vacancies = const <VacancyRecord>[];
  List<VacancyReplyRecord> _replies = const <VacancyReplyRecord>[];
  List<HiringReviewRecord> _reviews = const <HiringReviewRecord>[];
  List<VacancyMessageRecord> _messages = const <VacancyMessageRecord>[];
  List<DmsDocument> _applicationVaultDocs = const <DmsDocument>[];
  CandidateProfile? _candidateProfile;

  int? _selectedVacancyId;
  int? _selectedManageVacancyId;
  int? _selectedReplyId;
  int? _selectedShortlistedReplyId;
  int? _selectedMessageVacancyId;
  Set<int> _draftSubjectIds = <int>{};

  bool _submitting = false;
  bool _loadingMessages = false;
  String? _errorMessage;

  VacancyWorkspaceMode get mode => _mode;
  SchoolVacancyTab get schoolTab => _schoolTab;
  CandidatePortalTab get candidateTab => _candidateTab;
  VacancyRoleType? get roleFilter => _roleFilter;
  VacancyReplyStatus? get replyStatusFilter => _replyStatusFilter;
  String get searchQuery => _searchQuery;
  bool get submitting => _submitting;
  bool get loadingMessages => _loadingMessages;
  String? get errorMessage => _errorMessage;

  List<VacancyRecord> get allVacancies => _vacancies;
  List<VacancyReplyRecord> get allReplies => _replies;
  List<HiringReviewRecord> get reviews => _reviews;
  List<VacancyMessageRecord> get messages => _messages;
  List<DmsDocument> get applicationVaultDocs => _applicationVaultDocs;
  CandidateProfile? get candidateProfile => _candidateProfile;
  Set<int> get draftSubjectIds => _draftSubjectIds;

  Map<int, String> get availableSubjects => MockWorkflowsHiringApi.demoSubjects;

  Session? get session => _authApi.currentSession;
  ActiveContext? get activeContext => session?.activeContext;

  bool get canManageSchoolVacancies {
    final ctx = activeContext;
    if (ctx == null) return false;
    final role = ctx.role;
    final sub = (ctx.subRole ?? '').toLowerCase();
    if (role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin) {
      return true;
    }
    return role == AyaRole.staff && sub == 'staff_type_b';
  }

  bool get canPostTutorVacancy =>
      canManageSchoolVacancies || activeContext?.role == AyaRole.guardian;

  bool get canInspectReplies =>
      canManageSchoolVacancies || activeContext?.role == AyaRole.trustee;

  bool get canApplyAsCandidate {
    final ctx = activeContext;
    if (ctx == null || ctx.isJuniorKids) return false;
    final role = ctx.role;
    return role == AyaRole.teacher ||
        role == AyaRole.exStudent ||
        role == AyaRole.guest ||
        role == AyaRole.guardian ||
        (role == AyaRole.staff &&
            (ctx.subRole ?? '').toLowerCase() != 'staff_type_b');
  }

  List<VacancyRecord> get openFilteredVacancies {
    final q = _searchQuery.trim().toLowerCase();
    return _vacancies.where((v) {
      if (!v.isOpen) return false;
      if (_roleFilter != null && v.roleType != _roleFilter) return false;
      if (q.isEmpty) return true;
      final hay =
          [
            v.title,
            v.description,
            v.subjectTitle,
            v.schoolTitle,
          ].join(' ').toLowerCase();
      return hay.contains(q);
    }).toList();
  }

  List<VacancyRecord> get managedFilteredVacancies {
    final q = _searchQuery.trim().toLowerCase();
    return _vacancies.where((v) {
      if (_roleFilter != null && v.roleType != _roleFilter) return false;
      if (q.isEmpty) return true;
      return [
        v.title,
        v.description,
        v.subjectTitle,
      ].join(' ').toLowerCase().contains(q);
    }).toList();
  }

  List<VacancyReplyRecord> get filteredReplies {
    final q = _searchQuery.trim().toLowerCase();
    return _replies.where((r) {
      if (_replyStatusFilter != null && r.status != _replyStatusFilter) {
        return false;
      }
      if (q.isEmpty) return true;
      return [
        r.candidateName,
        r.vacancyTitle,
        r.coverNote,
        r.highestQualification ?? '',
      ].join(' ').toLowerCase().contains(q);
    }).toList();
  }

  List<VacancyReplyRecord> get shortlistedReplies =>
      _replies.where((r) => r.status.isShortlistedPipeline).toList();

  VacancyRecord? get selectedOpenVacancy {
    if (_selectedVacancyId == null) return null;
    return openFilteredVacancies
        .where((v) => v.vacancyId == _selectedVacancyId)
        .firstOrNull;
  }

  VacancyRecord? get selectedManagedVacancy {
    if (_selectedManageVacancyId == null) return null;
    return _vacancies
        .where((v) => v.vacancyId == _selectedManageVacancyId)
        .firstOrNull;
  }

  VacancyReplyRecord? get selectedReply {
    if (_selectedReplyId == null) return null;
    return _replies
        .where((r) => r.vacancyReplyId == _selectedReplyId)
        .firstOrNull;
  }

  VacancyReplyRecord? get selectedShortlistedReply {
    if (_selectedShortlistedReplyId == null) return null;
    return shortlistedReplies
        .where((r) => r.vacancyReplyId == _selectedShortlistedReplyId)
        .firstOrNull;
  }

  VacancyRecord? get selectedMessageVacancy {
    if (_selectedMessageVacancyId == null) return null;
    return _vacancies
        .where((v) => v.vacancyId == _selectedMessageVacancyId)
        .firstOrNull;
  }

  Map<int, int> get reviewRatingDistribution {
    final counts = <int, int>{1: 0, 2: 0, 3: 0, 4: 0, 5: 0};
    for (final r in _reviews) {
      final bucket = r.rating.clamp(1, 5);
      counts[bucket] = (counts[bucket] ?? 0) + 1;
    }
    return counts;
  }

  void setWorkspaceMode(VacancyWorkspaceMode next) {
    if (_mode == next) return;
    _mode = next;
    notifyListeners();
  }

  void setSchoolTab(SchoolVacancyTab tab) {
    if (_schoolTab == tab) return;
    _schoolTab = tab;
    notifyListeners();
    if (tab == SchoolVacancyTab.qaMessages &&
        _selectedMessageVacancyId != null) {
      loadMessagesForVacancy(_selectedMessageVacancyId!);
    }
  }

  void setCandidateTab(CandidatePortalTab tab) {
    if (_candidateTab == tab) return;
    _candidateTab = tab;
    notifyListeners();
  }

  void setRoleFilter(VacancyRoleType? role) {
    _roleFilter = role;
    notifyListeners();
  }

  void setReplyStatusFilter(VacancyReplyStatus? status) {
    _replyStatusFilter = status;
    notifyListeners();
  }

  void setSearchQuery(String query) {
    _searchQuery = query;
    notifyListeners();
  }

  void selectOpenVacancy(int? vacancyId) {
    _selectedVacancyId = vacancyId;
    notifyListeners();
  }

  void selectManagedVacancy(int? vacancyId) {
    _selectedManageVacancyId = vacancyId;
    notifyListeners();
  }

  void selectReply(int? replyId) {
    _selectedReplyId = replyId;
    notifyListeners();
  }

  void selectShortlistedReply(int? replyId) {
    _selectedShortlistedReplyId = replyId;
    notifyListeners();
  }

  void toggleDraftSubject(int subjectId, bool selected) {
    final next = Set<int>.of(_draftSubjectIds);
    if (selected) {
      next.add(subjectId);
    } else {
      next.remove(subjectId);
    }
    _draftSubjectIds = next;
    notifyListeners();
  }

  Future<void> selectMessageVacancy(int? vacancyId) async {
    _selectedMessageVacancyId = vacancyId;
    notifyListeners();
    if (vacancyId != null) {
      await loadMessagesForVacancy(vacancyId);
    }
  }

  Future<void> load({bool autoSelectOnWide = true}) async {
    setBusy(true);
    _errorMessage = null;
    try {
      final vacBundle = await _workflowsApi.listVacancies();
      _vacancies = vacBundle.vacancies;

      final loadedReviews = await _workflowsApi.listHiringReviews();
      _reviews = loadedReviews;

      if (canInspectReplies) {
        try {
          final repBundle = await _workflowsApi.listVacancyReplies();
          _replies = repBundle.replies;
        } catch (_) {
          _replies = const <VacancyReplyRecord>[];
        }
      } else {
        _replies = const <VacancyReplyRecord>[];
      }

      if (canApplyAsCandidate) {
        try {
          _candidateProfile = await _workflowsApi.getCandidateProfile();
          _draftSubjectIds = Set<int>.of(
            _candidateProfile?.subjectIds ?? const <int>[],
          );
        } catch (_) {}
      }

      await refreshApplicationVaultDocs();

      if (autoSelectOnWide) {
        final firstOpen = _vacancies.where((v) => v.isOpen).firstOrNull;
        _selectedVacancyId ??= firstOpen?.vacancyId;
        _selectedManageVacancyId ??= _vacancies.firstOrNull?.vacancyId;
        _selectedReplyId ??= _replies.firstOrNull?.vacancyReplyId;
        _selectedShortlistedReplyId ??=
            shortlistedReplies.firstOrNull?.vacancyReplyId;
      }

      final msgVacId =
          _selectedMessageVacancyId ?? _vacancies.firstOrNull?.vacancyId;
      if (msgVacId != null) {
        _selectedMessageVacancyId = msgVacId;
        await loadMessagesForVacancy(msgVacId);
      }

      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      _errorMessage = 'Could not load vacancies and recruitment portal.';
    } finally {
      setBusy(false);
    }
  }

  Future<void> refreshApplicationVaultDocs() async {
    final uid = session?.user.userId ?? 1;
    try {
      final docs = await _dmsApi.listDocuments(
        entityType: 'application',
        entityId: uid,
      );
      _applicationVaultDocs = docs;
      notifyListeners();
    } catch (_) {}
  }

  Future<void> loadMessagesForVacancy(int vacancyId) async {
    _loadingMessages = true;
    notifyListeners();
    try {
      final bundle = await _workflowsApi.listVacancyMessages(vacancyId);
      _messages = bundle.messages;
    } catch (_) {
      _messages = const <VacancyMessageRecord>[];
    } finally {
      _loadingMessages = false;
      notifyListeners();
    }
  }

  Future<VacancyRecord?> createOrUpdateVacancy({
    int? editingVacancyId,
    required String title,
    required String description,
    required VacancyRoleType roleType,
    required String employmentType,
    int? subjectId,
    required int experienceYears,
    String? salaryRange,
    required bool isOpen,
  }) async {
    _submitting = true;
    notifyListeners();
    try {
      final VacancyRecord saved;
      if (editingVacancyId != null) {
        saved = await _workflowsApi.updateVacancy(
          editingVacancyId,
          title: title,
          description: description,
          roleType: roleType,
          employmentType: employmentType,
          experienceYears: experienceYears,
          salaryRange: salaryRange,
          isOpen: isOpen,
        );
        _vacancies = [
          for (final v in _vacancies)
            if (v.vacancyId == saved.vacancyId) saved else v,
        ];
      } else {
        saved = await _workflowsApi.createVacancy(
          title: title,
          description: description,
          roleType: roleType,
          employmentType: employmentType,
          subjectId: subjectId,
          experienceYears: experienceYears,
          salaryRange: salaryRange,
          isOpen: isOpen,
        );
        _vacancies = [saved, ..._vacancies];
      }
      _selectedManageVacancyId = saved.vacancyId;
      if (saved.isOpen) _selectedVacancyId = saved.vacancyId;
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return saved;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> deleteVacancy(int vacancyId) async {
    _submitting = true;
    notifyListeners();
    try {
      await _workflowsApi.deleteVacancy(vacancyId);
      _vacancies = _vacancies.where((v) => v.vacancyId != vacancyId).toList();
      if (_selectedManageVacancyId == vacancyId) {
        _selectedManageVacancyId = _vacancies.firstOrNull?.vacancyId;
      }
      if (_selectedVacancyId == vacancyId) {
        _selectedVacancyId = openFilteredVacancies.firstOrNull?.vacancyId;
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<VacancyReplyRecord?> applyToVacancy(
    int vacancyId, {
    required String coverNote,
    int? resumeDocumentId,
  }) async {
    _submitting = true;
    notifyListeners();
    try {
      final reply = await _workflowsApi.applyToVacancy(
        vacancyId,
        coverNote: coverNote,
        resumeDocumentId: resumeDocumentId,
      );
      final vacBundle = await _workflowsApi.listVacancies();
      _vacancies = vacBundle.vacancies;
      if (canInspectReplies) {
        _replies = (await _workflowsApi.listVacancyReplies()).replies;
        _selectedReplyId = reply.vacancyReplyId;
      }
      if (canApplyAsCandidate) {
        _candidateProfile = await _workflowsApi.getCandidateProfile();
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return reply;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<VacancyReplyRecord?> advanceReplyStage(
    int replyId, {
    required VacancyReplyStatus status,
    String? interviewDate,
    String? interviewTime,
    String? interviewNotes,
  }) async {
    _submitting = true;
    notifyListeners();
    try {
      final updated = await _workflowsApi.shortlistApplicant(
        replyId,
        status: status,
        interviewDate: interviewDate,
        interviewTime: interviewTime,
        interviewNotes: interviewNotes,
      );
      _replies = [
        for (final r in _replies)
          if (r.vacancyReplyId == updated.vacancyReplyId) updated else r,
      ];
      if (updated.status.isShortlistedPipeline) {
        _selectedShortlistedReplyId = updated.vacancyReplyId;
      }
      if (canApplyAsCandidate) {
        try {
          _candidateProfile = await _workflowsApi.getCandidateProfile();
        } catch (_) {}
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return updated;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<HiringReviewRecord?> submitReview({
    required int candidateUserId,
    int? vacancyId,
    int? subjectId,
    required int rating,
    required String title,
    required String description,
  }) async {
    _submitting = true;
    notifyListeners();
    try {
      final created = await _workflowsApi.createHiringReview(
        candidateUserId: candidateUserId,
        vacancyId: vacancyId,
        subjectId: subjectId,
        rating: rating,
        title: title,
        description: description,
      );
      _reviews = [created, ..._reviews];
      if (canApplyAsCandidate) {
        try {
          _candidateProfile = await _workflowsApi.getCandidateProfile();
        } catch (_) {}
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return created;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<bool> sendVacancyMessage(String text) async {
    final vacId =
        _selectedMessageVacancyId ?? _vacancies.firstOrNull?.vacancyId;
    if (vacId == null || text.trim().isEmpty) return false;
    _submitting = true;
    notifyListeners();
    try {
      final created = await _workflowsApi.postVacancyMessage(
        vacId,
        message: text,
      );
      _messages = [..._messages, created];
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }

  Future<CandidateProfile?> saveCandidateProfile({
    String? bio,
    String? highestQualification,
    int? experienceYears,
    String? lastJob,
    VacancyRoleType? preferredRoleType,
    String? expectedSalaryRange,
    int? resumeDocumentId,
    bool includeResumeDocumentId = false,
    List<int>? subjectIds,
  }) async {
    _submitting = true;
    notifyListeners();
    try {
      final current = _candidateProfile;
      final saved = await _workflowsApi.saveCandidateProfile(
        bio: bio ?? current?.bio ?? '',
        highestQualification:
            highestQualification ?? current?.highestQualification ?? '',
        experienceYears: experienceYears ?? current?.experienceYears ?? 0,
        lastJob: lastJob ?? current?.lastJob ?? '',
        preferredRoleType:
            preferredRoleType ??
            current?.preferredRoleType ??
            VacancyRoleType.teacher,
        expectedSalaryRange:
            expectedSalaryRange ?? current?.expectedSalaryRange,
        resumeDocumentId: resumeDocumentId ?? current?.resumeDocumentId,
        includeResumeDocumentId: includeResumeDocumentId,
        subjectIds: subjectIds ?? _draftSubjectIds.toList(),
      );
      _candidateProfile = saved;
      _draftSubjectIds = Set<int>.of(saved.subjectIds);
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return saved;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return null;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }
}
