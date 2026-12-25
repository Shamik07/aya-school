import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';

class DashboardViewModel extends BaseViewModel {
  DashboardViewModel(this._authApi, this._opsApi, this._diagnostics);

  final AuthApi _authApi;
  final OpsApi _opsApi;
  final Diagnostics _diagnostics;

  DashboardOverview? overview;
  bool hasLoaded = false;
  String? errorMessage;
  int _loadCounter = 0;

  Future<void> load() async {
    final schoolId = _authApi.currentSession?.activeContext.schoolId;
    if (schoolId == null || schoolId <= 0) return;
    final requestId = ++_loadCounter;
    errorMessage = null;
    setBusy(true);
    try {
      final loaded = await _opsApi.getDashboard();
      if (requestId != _loadCounter) return;
      overview = loaded;
      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      if (requestId != _loadCounter) return;
      errorMessage = 'Could not load overview. Please try again.';
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (requestId == _loadCounter) setBusy(false);
    }
  }
}
