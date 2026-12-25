import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/workflows_hiring/workflows_hiring_api.dart';
import '../../core/workflows_hiring/workflows_hiring_models.dart';

enum AlumniWorkspaceTab {
  directory('Alumni Directory'),
  batches('Graduation Batches'),
  applications('Join Applications');

  const AlumniWorkspaceTab(this.label);

  final String label;
}

class AlumniViewModel extends BaseViewModel {
  AlumniViewModel(this._authApi, this._workflowsApi, this._diagnostics);

  final AuthApi _authApi;
  final WorkflowsHiringApi _workflowsApi;
  final Diagnostics _diagnostics;

  AlumniWorkspaceTab _activeTab = AlumniWorkspaceTab.directory;
  String _searchQuery = '';
  int? _graduationYearFilter;
  bool _featuredOnly = false;
  AlumniApplicationStatus? _appStatusFilter;

  List<AlumniMemberRecord> _allDirectory = const <AlumniMemberRecord>[];
  List<AlumniBatchRecord> _batches = const <AlumniBatchRecord>[];
  List<AlumniApplicationRecord> _applications =
      const <AlumniApplicationRecord>[];

  int? _selectedExStudentId;
  int? _selectedBatchId;
  int? _selectedApplicationId;

  bool _approveAsFeatured = false;
  bool _submitting = false;
  String? _errorMessage;

  AlumniWorkspaceTab get activeTab => _activeTab;
  String get searchQuery => _searchQuery;
  int? get graduationYearFilter => _graduationYearFilter;
  bool get featuredOnly => _featuredOnly;
  AlumniApplicationStatus? get appStatusFilter => _appStatusFilter;
  bool get approveAsFeatured => _approveAsFeatured;
  bool get submitting => _submitting;
  String? get errorMessage => _errorMessage;

  List<AlumniMemberRecord> get allDirectory => _allDirectory;
  List<AlumniBatchRecord> get batches => _batches;
  List<AlumniApplicationRecord> get allApplications => _applications;

  ActiveContext? get activeContext => _authApi.currentSession?.activeContext;

  bool get canAccessAlumni {
    final ctx = activeContext;
    if (ctx == null || ctx.isJuniorKids) return false;
    return ctx.role != AyaRole.student && ctx.role != AyaRole.juniorKids;
  }

  bool get canManageAlumni {
    final ctx = activeContext;
    if (ctx == null) return false;
    final role = ctx.role;
    final sub = (ctx.subRole ?? '').toLowerCase();
    return role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin ||
        (role == AyaRole.staff && sub == 'staff_type_a');
  }

  bool canDecideApplication(AlumniApplicationRecord app) {
    if (!canManageAlumni) return false;
    final currentUserId = _authApi.currentSession?.user.userId;
    if (currentUserId != null && app.userId == currentUserId) {
      return false;
    }
    return true;
  }

  List<int> get availableGraduationYears {
    final years = <int>{
      for (final b in _batches)
        if (b.graduationYear != null) b.graduationYear!,
      for (final m in _allDirectory)
        if (m.graduationYear != null) m.graduationYear!,
    };
    final sorted = years.toList()..sort((a, b) => b.compareTo(a));
    return sorted;
  }

  List<AlumniMemberRecord> get filteredDirectory {
    final q = _searchQuery.trim().toLowerCase();
    return _allDirectory.where((m) {
      if (_graduationYearFilter != null &&
          m.graduationYear != _graduationYearFilter) {
        return false;
      }
      if (_featuredOnly && !m.isFeaturedAlumni) return false;
      if (q.isEmpty) return true;
      final hay =
          [
            m.name,
            m.currentOccupation ?? '',
            m.higherEducation ?? '',
            m.batchName,
            m.bio ?? '',
          ].join(' ').toLowerCase();
      return hay.contains(q);
    }).toList();
  }

  List<AlumniApplicationRecord> get filteredApplications {
    return _applications.where((a) {
      if (_appStatusFilter != null && a.status != _appStatusFilter) {
        return false;
      }
      return true;
    }).toList();
  }

  int get pendingApplicationsCount =>
      _applications
          .where((a) => a.status == AlumniApplicationStatus.pending)
          .length;

  int get featuredAlumniCount =>
      _allDirectory.where((m) => m.isFeaturedAlumni).length;

  AlumniMemberRecord? get selectedAlumni {
    if (_selectedExStudentId == null) return null;
    return filteredDirectory
        .where((m) => m.exStudentId == _selectedExStudentId)
        .firstOrNull;
  }

  AlumniBatchRecord? get selectedBatch {
    if (_selectedBatchId == null) return null;
    return _batches.where((b) => b.batchId == _selectedBatchId).firstOrNull;
  }

  AlumniApplicationRecord? get selectedApplication {
    if (_selectedApplicationId == null) return null;
    return _applications
        .where((a) => a.applicationId == _selectedApplicationId)
        .firstOrNull;
  }

  void setActiveTab(AlumniWorkspaceTab tab) {
    if (_activeTab == tab) return;
    _activeTab = tab;
    notifyListeners();
  }

  void setSearchQuery(String query) {
    _searchQuery = query;
    notifyListeners();
  }

  void setGraduationYearFilter(int? year) {
    _graduationYearFilter = year;
    notifyListeners();
  }

  void setFeaturedOnly(bool value) {
    _featuredOnly = value;
    notifyListeners();
  }

  void setApplicationStatusFilter(AlumniApplicationStatus? status) {
    _appStatusFilter = status;
    notifyListeners();
  }

  void setApproveAsFeatured(bool value) {
    _approveAsFeatured = value;
    notifyListeners();
  }

  void selectAlumni(int? exStudentId) {
    _selectedExStudentId = exStudentId;
    notifyListeners();
  }

  void selectBatch(int? batchId) {
    _selectedBatchId = batchId;
    notifyListeners();
  }

  void selectApplication(int? applicationId) {
    _selectedApplicationId = applicationId;
    _approveAsFeatured = false;
    notifyListeners();
  }

  Future<void> load({bool autoSelectOnWide = true}) async {
    setBusy(true);
    _errorMessage = null;
    try {
      final results = await Future.wait<Object>([
        _workflowsApi.listAlumniDirectory(),
        _workflowsApi.listAlumniBatches(),
        _workflowsApi.listAlumniApplications(),
      ]);
      _allDirectory = (results[0] as AlumniDirectoryBundle).alumni;
      _batches = (results[1] as AlumniBatchesBundle).batches;
      _applications = (results[2] as AlumniApplicationsBundle).applications;

      if (autoSelectOnWide) {
        if (_selectedExStudentId == null ||
            !_allDirectory.any((m) => m.exStudentId == _selectedExStudentId)) {
          _selectedExStudentId = _allDirectory.firstOrNull?.exStudentId;
        }
        if (_selectedBatchId == null ||
            !_batches.any((b) => b.batchId == _selectedBatchId)) {
          _selectedBatchId = _batches.firstOrNull?.batchId;
        }
        if (_selectedApplicationId == null ||
            !_applications.any(
              (a) => a.applicationId == _selectedApplicationId,
            )) {
          _selectedApplicationId = _applications.firstOrNull?.applicationId;
        }
      }

      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      _errorMessage = 'Could not load Alumni Directory and Graduation Batches.';
    } finally {
      setBusy(false);
    }
  }

  Future<void> searchDirectoryRemote(String query) async {
    _searchQuery = query;
    notifyListeners();
    try {
      final bundle = await _workflowsApi.listAlumniDirectory(
        graduationYear: _graduationYearFilter,
        query: query.trim().isEmpty ? null : query.trim(),
      );
      if (_graduationYearFilter == null && query.trim().isEmpty) {
        _allDirectory = bundle.alumni;
      }
      if (_selectedExStudentId != null &&
          !filteredDirectory.any(
            (m) => m.exStudentId == _selectedExStudentId,
          )) {
        _selectedExStudentId = filteredDirectory.firstOrNull?.exStudentId;
      }
      notifyListeners();
    } catch (_) {}
  }

  Future<AlumniBatchRecord?> createOrUpdateBatch({
    int? editingBatchId,
    required int graduationYear,
    required String className,
    required String description,
    String? classAbb,
    List<AlumniDivisionDraft>? divisions,
  }) async {
    _submitting = true;
    notifyListeners();
    try {
      final AlumniBatchRecord saved;
      if (editingBatchId != null) {
        saved = await _workflowsApi.updateAlumniBatch(
          editingBatchId,
          graduationYear: graduationYear,
          className: className,
          description: description,
        );
        _batches = [
          for (final b in _batches)
            if (b.batchId == saved.batchId) saved else b,
        ];
      } else {
        saved = await _workflowsApi.createAlumniBatch(
          graduationYear: graduationYear,
          className: className,
          description: description,
          classAbb: classAbb,
          divisions: divisions,
        );
        _batches = [saved, ..._batches]..sort(
          (a, b) => (b.graduationYear ?? 0).compareTo(a.graduationYear ?? 0),
        );
      }
      _selectedBatchId = saved.batchId;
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

  Future<AlumniApplicationRecord?> submitJoinApplication({
    required int graduationYear,
    int? batchId,
    required String note,
    String? currentOccupation,
    int? proofDocumentId,
  }) async {
    _submitting = true;
    notifyListeners();
    try {
      final created = await _workflowsApi.submitAlumniApplication(
        graduationYear: graduationYear,
        batchId: batchId,
        note: note,
        currentOccupation: currentOccupation,
        proofDocumentId: proofDocumentId,
      );
      _applications = [created, ..._applications];
      _selectedApplicationId = created.applicationId;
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

  Future<AlumniApplicationDecisionResult?> decideApplication(
    int applicationId, {
    required String decision,
    String? higherEducation,
    bool? isFeaturedAlumni,
    String? reasonRejected,
  }) async {
    _submitting = true;
    notifyListeners();
    try {
      final res = await _workflowsApi.decideAlumniApplication(
        applicationId,
        decision: decision,
        higherEducation: higherEducation,
        isFeaturedAlumni: isFeaturedAlumni ?? _approveAsFeatured,
        reasonRejected: reasonRejected,
      );
      _applications = [
        for (final a in _applications)
          if (a.applicationId == res.application.applicationId)
            res.application
          else
            a,
      ];
      _allDirectory = (await _workflowsApi.listAlumniDirectory()).alumni;
      _batches = (await _workflowsApi.listAlumniBatches()).batches;
      if (res.exStudentId != null) {
        _selectedExStudentId = res.exStudentId;
      }
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return res;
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
