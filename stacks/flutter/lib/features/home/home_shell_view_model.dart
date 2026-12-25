import 'dart:async';

import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/config/url_sync.dart';
import '../../core/diagnostics/diagnostics.dart';
import 'role_nav_config.dart';

class HomeShellViewModel extends BaseViewModel {
  HomeShellViewModel(this._authApi, this._diagnostics) {
    final userId = _authApi.currentSession?.user.userId;
    if (userId != null && _persistedCollapsedByUser.containsKey(userId)) {
      sidebarCollapsed = _persistedCollapsedByUser[userId]!;
    }
    _lastContextSignature = _signatureFor(_authApi.currentSession);
    _restoreFromUrl();
    _authApi.sessionListenable.addListener(_handleSessionChanged);
  }

  static final Map<int, bool> _persistedCollapsedByUser = <int, bool>{};

  final AuthApi _authApi;
  final Diagnostics _diagnostics;

  int selectedTabIndex = 0;
  int contextRevision = 0;
  bool sidebarCollapsed = false;
  String? actionErrorMessage;
  String? _lastContextSignature;

  static String? _signatureFor(Session? s) {
    final active = s?.activeContext;
    if (active == null) return null;
    return '${active.schoolId}_${active.role.wireValue}_${active.subRole}_${active.studentId}';
  }

  Session? get session => _authApi.currentSession;

  void _restoreFromUrl() {
    final urlState = AyaUrlSync.readState();
    final current = _authApi.currentSession;
    if (current == null) return;
    final active = current.activeContext;
    if (active.role.isKnown &&
        active.role != AyaRole.guest &&
        !active.isJuniorKids) {
      final allowed = RoleNavConfig.sidebarItemsFor(active);
      final restoredTab = RoleNavConfig.tabIndexFromUrlKey(
        urlState.tab,
        allowed,
      );
      if (restoredTab != null) {
        selectedTabIndex = restoredTab;
      }
    }

    final urlSchool = urlState.schoolId;
    final urlStudent = urlState.studentId;
    final schoolDiffers =
        urlSchool != null && urlSchool > 0 && urlSchool != active.schoolId;
    final studentDiffers =
        urlStudent != null &&
        urlStudent > 0 &&
        active.role == AyaRole.guardian &&
        urlStudent != active.studentId;
    if (schoolDiffers || studentDiffers) {
      unawaited(
        _applyUrlContext(
          schoolId: schoolDiffers ? urlSchool : active.schoolId,
          studentId: studentDiffers ? urlStudent : null,
        ),
      );
    }
  }

  Future<void> _applyUrlContext({int? schoolId, int? studentId}) async {
    try {
      await _authApi.switchContext(schoolId: schoolId, studentId: studentId);
    } catch (_) {
      // Fail-closed: ignore unauthorized or stale query parameters.
    }
  }

  void _syncUrl() {
    final active = _authApi.currentSession?.activeContext;
    if (active == null || !active.role.isKnown || active.isJuniorKids) return;
    AyaUrlSync.replaceUrl(
      queryParameters: <String, String?>{
        'tab': RoleNavConfig.urlKeyForTab(selectedTabIndex),
        'school':
            active.schoolId != null && active.schoolId! > 0
                ? '${active.schoolId}'
                : null,
        'student':
            active.role == AyaRole.guardian &&
                    active.studentId != null &&
                    active.studentId! > 0
                ? '${active.studentId}'
                : null,
      },
    );
  }

  void _handleSessionChanged() {
    final userId = _authApi.currentSession?.user.userId;
    if (userId != null && _persistedCollapsedByUser.containsKey(userId)) {
      sidebarCollapsed = _persistedCollapsedByUser[userId]!;
    }
    final nextSig = _signatureFor(_authApi.currentSession);
    if (_lastContextSignature != null && nextSig != _lastContextSignature) {
      selectedTabIndex = 0;
      _syncUrl();
    }
    _lastContextSignature = nextSig;
    contextRevision += 1;
    notifyListeners();
  }

  @override
  void dispose() {
    _authApi.sessionListenable.removeListener(_handleSessionChanged);
    super.dispose();
  }

  void selectTab(int index) {
    if (selectedTabIndex == index) return;
    selectedTabIndex = index;
    _syncUrl();
    notifyListeners();
  }

  void toggleSidebarCollapsed() {
    sidebarCollapsed = !sidebarCollapsed;
    final userId = _authApi.currentSession?.user.userId;
    if (userId != null) {
      _persistedCollapsedByUser[userId] = sidebarCollapsed;
    }
    notifyListeners();
  }

  void markContextUpdated() {
    selectedTabIndex = 0;
    contextRevision += 1;
    _syncUrl();
    notifyListeners();
  }

  Future<bool> signOut() async {
    actionErrorMessage = null;
    setBusy(true);
    try {
      final userId = _authApi.currentSession?.user.userId;
      if (userId != null) {
        _persistedCollapsedByUser.remove(userId);
      }
      await _authApi.signOut();
      AyaUrlSync.replaceUrl(
        queryParameters: const <String, String?>{
          'tab': null,
          'school': null,
          'student': null,
        },
      );
      _diagnostics.record(DiagnosticEvent.authSignOutSucceeded);
      return true;
    } catch (error, stackTrace) {
      actionErrorMessage = 'Could not sign out. Please try again.';
      _diagnostics.recordError(
        DiagnosticEvent.authSignOutFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      setBusy(false);
    }
  }
}
