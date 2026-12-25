import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/school/school_api.dart';
import '../../core/school/school_models.dart';

class NoticesViewModel extends BaseViewModel {
  NoticesViewModel(this._authApi, this._schoolApi, this._diagnostics);

  final AuthApi _authApi;
  final SchoolApi _schoolApi;
  final Diagnostics _diagnostics;

  List<NoticeItem> _allNotices = const [];
  String _searchQuery = '';
  bool includeExpired = false;
  bool hasLoaded = false;
  String? errorMessage;
  int _loadCounter = 0;

  bool get canCreateNotice =>
      _authApi.currentSession?.activeContext.role.canWriteAcademic ?? false;

  String get searchQuery => _searchQuery;

  List<NoticeItem> get notices {
    final q = _searchQuery.trim().toLowerCase();
    if (q.isEmpty) return _allNotices;
    return _allNotices
        .where(
          (n) =>
              n.title.toLowerCase().contains(q) ||
              n.description.toLowerCase().contains(q),
        )
        .toList();
  }

  void setSearchQuery(String query) {
    if (_searchQuery == query) return;
    _searchQuery = query;
    notifyListeners();
  }

  Future<void> load() async {
    final schoolId = _authApi.currentSession?.activeContext.schoolId;
    if (schoolId == null || schoolId <= 0) return;
    final requestId = ++_loadCounter;
    errorMessage = null;
    setBusy(true);
    try {
      final loaded = await _schoolApi.getNotices(
        includeExpired: includeExpired,
      );
      if (requestId != _loadCounter) return;
      _allNotices = loaded;
      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.noticesReadSucceeded);
    } catch (error, stackTrace) {
      if (requestId != _loadCounter) return;
      errorMessage = 'Could not load notices. Please try again.';
      _diagnostics.recordError(
        DiagnosticEvent.noticesReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (requestId == _loadCounter) setBusy(false);
    }
  }

  Future<void> toggleIncludeExpired(bool value) async {
    if (includeExpired == value) return;
    includeExpired = value;
    await load();
  }
}
