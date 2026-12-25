import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/auth_failure.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';

class ContextSwitcherViewModel extends BaseViewModel {
  ContextSwitcherViewModel(this._authApi, this._diagnostics, [this._opsApi]);

  final AuthApi _authApi;
  final Diagnostics _diagnostics;
  final OpsApi? _opsApi;

  String? errorMessage;
  bool didChange = false;
  List<AdminSchoolSummary> founderSchools = const [];

  Session? get session => _authApi.currentSession;

  bool get isFounderAdmin =>
      session?.activeContext.role == AyaRole.mainAdmin ||
      (session?.memberships.any((m) => m.roles.contains(AyaRole.mainAdmin)) ??
          false);

  Future<void> init() async {
    if (!isFounderAdmin || _opsApi == null) return;
    try {
      final overview = await _opsApi.listAdminSchools();
      founderSchools = overview.schools;
      notifyListeners();
    } catch (_) {
      // Keep memberships list if founder overview fails.
    }
  }

  SchoolMembership? get activeMembership {
    final current = session;
    final schoolId = current?.activeContext.schoolId;
    if (current == null || schoolId == null || schoolId <= 0) return null;
    for (final m in current.memberships) {
      if (m.schoolId == schoolId) return m;
    }
    return null;
  }

  List<String> get availableSubRoles {
    final current = session;
    final membership = activeMembership;
    if (current == null || membership == null) return const [];
    final role = current.activeContext.role;
    final raw = membership.subRoleFor(role) ?? '';
    final cleaned = raw.replaceAll('[', '').replaceAll(']', '');
    final parts =
        cleaned
            .split(',')
            .map((e) => e.trim().toLowerCase())
            .where((e) => e.isNotEmpty)
            .toSet()
            .toList();
    return parts;
  }

  Future<void> selectSchool(int schoolId) async {
    await _runSwitch(schoolId: schoolId);
  }

  Future<void> selectRole(AyaRole role) async {
    final current = session;
    if (current == null) return;
    await _runSwitch(schoolId: current.activeContext.schoolId, role: role);
  }

  Future<void> selectSubRole(String subRole) async {
    final current = session;
    if (current == null) return;
    await _runSwitch(
      schoolId: current.activeContext.schoolId,
      role: current.activeContext.role,
      subRole: subRole,
    );
  }

  Future<void> selectChild(int studentId) async {
    final current = session;
    if (current == null) return;
    await _runSwitch(
      schoolId: current.activeContext.schoolId,
      role: AyaRole.guardian,
      studentId: studentId,
    );
  }

  Future<void> _runSwitch({
    int? schoolId,
    AyaRole? role,
    String? subRole,
    int? studentId,
  }) async {
    if (isBusy) return;
    errorMessage = null;
    setBusy(true);
    try {
      await _authApi.switchContext(
        schoolId: schoolId,
        role: role,
        subRole: subRole,
        studentId: studentId,
      );
      didChange = true;
      _diagnostics.record(DiagnosticEvent.contextSwitchSucceeded);
    } on AuthFailure catch (err) {
      _diagnostics.record(DiagnosticEvent.contextSwitchFailed);
      errorMessage = err.message ?? 'Could not switch workspace context.';
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.contextSwitchFailed,
        error,
        stackTrace,
      );
      errorMessage = 'Could not switch context. Please try again.';
    } finally {
      setBusy(false);
    }
  }
}
