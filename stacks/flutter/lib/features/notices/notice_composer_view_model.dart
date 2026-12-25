import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/school/school_api.dart';
import '../../core/school/school_models.dart';

class NoticeComposerViewModel extends BaseViewModel {
  NoticeComposerViewModel(this._authApi, this._schoolApi, this._diagnostics);

  final AuthApi _authApi;
  final SchoolApi _schoolApi;
  final Diagnostics _diagnostics;

  NoticeTargetType targetType = NoticeTargetType.school;
  List<SchoolClassOption> classes = const [];
  int? selectedTargetId;
  String expiresDate = _defaultExpiryDate();
  String? errorMessage;

  List<SchoolDivisionOption> get divisions => <SchoolDivisionOption>[
    for (final c in classes) ...c.divisions,
  ];

  bool get needsTargetId =>
      targetType == NoticeTargetType.classLevel ||
      targetType == NoticeTargetType.division;

  Future<void> loadTargets() async {
    final schoolId = _authApi.currentSession?.activeContext.schoolId;
    if (schoolId == null) return;
    try {
      classes = await _schoolApi.getClasses(schoolId);
      notifyListeners();
    } catch (_) {
      // School-level target remains usable even if class list fails to load.
    }
  }

  void setTargetType(NoticeTargetType next) {
    targetType = next;
    if (next == NoticeTargetType.classLevel) {
      selectedTargetId = classes.firstOrNull?.schoolClassId;
    } else if (next == NoticeTargetType.division) {
      selectedTargetId = divisions.firstOrNull?.schoolDivId;
    } else {
      selectedTargetId = null;
    }
    notifyListeners();
  }

  void setTargetId(int? id) {
    selectedTargetId = id;
    notifyListeners();
  }

  void setExpiresDate(String isoDate) {
    expiresDate = isoDate;
    notifyListeners();
  }

  Future<bool> publish({
    required String title,
    required String description,
  }) async {
    errorMessage = null;
    setBusy(true);
    try {
      await _schoolApi.createNotice(
        targetType: targetType,
        targetId: needsTargetId ? selectedTargetId : null,
        title: title,
        description: description,
        expiresAt: '${expiresDate}T23:59:59Z',
      );
      _diagnostics.record(DiagnosticEvent.noticeCreateSucceeded);
      return true;
    } catch (error, stackTrace) {
      errorMessage = 'Could not publish this notice. Please try again.';
      _diagnostics.recordError(
        DiagnosticEvent.noticeCreateFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      setBusy(false);
    }
  }

  static String _defaultExpiryDate() {
    final target = DateTime.now().add(const Duration(days: 7));
    final month = target.month.toString().padLeft(2, '0');
    final day = target.day.toString().padLeft(2, '0');
    return '${target.year}-$month-$day';
  }
}
