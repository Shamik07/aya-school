import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';
import '../../core/school/school_api.dart';
import '../../core/school/school_models.dart';

/// All 6 Android attendance parity modes (`S1.7`).
enum AttendanceSection {
  daily,
  period,
  absentees,
  defaulters,
  employeeDaily,
  employeeHourly,
}

class AttendanceViewModel extends BaseViewModel {
  AttendanceViewModel(
    this._authApi,
    this._schoolApi,
    this._opsApi,
    this._diagnostics, {
    String? initialDate,
  }) : selectedDate = initialDate ?? _todayIso();

  final AuthApi _authApi;
  final SchoolApi _schoolApi;
  final OpsApi _opsApi;
  final Diagnostics _diagnostics;

  AttendanceSection section = AttendanceSection.daily;
  AttendanceMode mode = AttendanceMode.daily;
  String selectedDate;
  List<SchoolDivisionOption> divisions = const [];
  SchoolDivisionOption? selectedDivision;
  AttendanceSheet? sheet;
  List<AttendanceDefaulter> defaulters = const [];
  EmployeeAttendanceBundle? employeeAttendance;
  final Map<int, AttendanceStatus> _draftStatuses = <int, AttendanceStatus>{};
  final Set<int> quickFillExceptions = <int>{};

  bool hasLoaded = false;
  bool isSaving = false;
  bool hasUnsavedChanges = false;
  String? errorMessage;
  String? actionErrorMessage;
  int? _loadedSchoolId;
  int _loadCounter = 0;

  ActiveContext? get activeContext => _authApi.currentSession?.activeContext;
  bool get canEdit => activeContext?.role.canWriteAcademic ?? false;

  bool get canViewEmployeeAttendance {
    final role = activeContext?.role;
    if (role == null) return false;
    return role.canWriteAcademic ||
        role == AyaRole.trustee ||
        (role == AyaRole.staff && activeContext?.subRole == 'staff_type_b');
  }

  bool get canWriteEmployeeRoll {
    final role = activeContext?.role;
    if (role == null) return false;
    return role.isAdminOrPrincipal ||
        (role == AyaRole.staff && activeContext?.subRole == 'staff_type_b');
  }

  bool get isEmployeeSection =>
      section == AttendanceSection.employeeDaily ||
      section == AttendanceSection.employeeHourly;

  List<AttendanceRecord> get records {
    final current = sheet?.records ?? const <AttendanceRecord>[];
    return <AttendanceRecord>[
      for (final record in current)
        record.copyWith(
          status: _draftStatuses[record.studentId] ?? record.status,
        ),
    ];
  }

  int get totalCount => records.length;

  int get presentCount =>
      records
          .where(
            (r) =>
                r.status == AttendanceStatus.present ||
                r.status == AttendanceStatus.late,
          )
          .length;

  int get absentCount =>
      records.where((r) => r.status == AttendanceStatus.absent).length;

  int get lateCount =>
      records.where((r) => r.status == AttendanceStatus.late).length;

  Future<void> load() async {
    final context = activeContext;
    final schoolId = context?.schoolId;
    if (context == null || schoolId == null || schoolId <= 0) return;
    final requestId = ++_loadCounter;
    errorMessage = null;
    setBusy(true);

    try {
      if (section == AttendanceSection.defaulters) {
        final loaded = await _opsApi.getAttendanceDefaulters(
          studentId: canEdit ? null : context.studentId,
        );
        if (requestId != _loadCounter) return;
        defaulters = loaded;
        hasLoaded = true;
        _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
        return;
      }

      if (isEmployeeSection) {
        final empMode =
            section == AttendanceSection.employeeHourly ? 'hourly' : 'daily';
        final loaded = await _opsApi.getEmployeeAttendance(
          date: selectedDate,
          mode: empMode,
        );
        if (requestId != _loadCounter) return;
        employeeAttendance = loaded;
        hasLoaded = true;
        _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
        return;
      }

      if (canEdit && _loadedSchoolId != schoolId) {
        final classes = await _schoolApi.getClasses(schoolId);
        if (requestId != _loadCounter) return;
        divisions = <SchoolDivisionOption>[
          for (final schoolClass in classes) ...schoolClass.divisions,
        ];
        selectedDivision = divisions.firstOrNull;
        _loadedSchoolId = schoolId;
        _diagnostics.record(DiagnosticEvent.classesReadSucceeded);
      }

      final queryMode = switch (section) {
        AttendanceSection.period => AttendanceMode.period,
        AttendanceSection.absentees => AttendanceMode.absentees,
        _ => AttendanceMode.daily,
      };
      mode =
          queryMode == AttendanceMode.absentees
              ? AttendanceMode.daily
              : queryMode;

      final loaded = await _schoolApi.getAttendance(
        mode: queryMode,
        date: selectedDate,
        schoolDivId: canEdit ? selectedDivision?.schoolDivId : null,
        studentId: canEdit ? null : context.studentId,
      );
      if (requestId != _loadCounter) return;
      sheet = loaded;
      _draftStatuses
        ..clear()
        ..addEntries(
          loaded.records.map((r) => MapEntry(r.studentId, r.status)),
        );
      quickFillExceptions.clear();
      hasUnsavedChanges = false;
      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.attendanceReadSucceeded);
    } catch (error, stackTrace) {
      if (requestId != _loadCounter) return;
      errorMessage = 'Could not load attendance. Please try again.';
      _diagnostics.recordError(
        DiagnosticEvent.attendanceReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (requestId == _loadCounter) setBusy(false);
    }
  }

  Future<void> setSection(AttendanceSection next) async {
    if (section == next) return;
    section = next;
    if (next == AttendanceSection.daily) {
      mode = AttendanceMode.daily;
    } else if (next == AttendanceSection.period) {
      mode = AttendanceMode.period;
    }
    await load();
  }

  Future<void> setMode(AttendanceMode nextMode) async {
    final nextSection = switch (nextMode) {
      AttendanceMode.period => AttendanceSection.period,
      AttendanceMode.absentees => AttendanceSection.absentees,
      AttendanceMode.defaulters => AttendanceSection.defaulters,
      AttendanceMode.daily => AttendanceSection.daily,
    };
    if (mode == nextMode && section == nextSection) return;
    mode = nextMode;
    section = nextSection;
    await load();
  }

  Future<void> setDate(String isoDate) async {
    if (selectedDate == isoDate) return;
    selectedDate = isoDate;
    await load();
  }

  Future<void> setDivision(SchoolDivisionOption division) async {
    if (selectedDivision?.schoolDivId == division.schoolDivId) return;
    selectedDivision = division;
    await load();
  }

  void setStudentStatus(int studentId, AttendanceStatus status) {
    if (!canEdit) return;
    _draftStatuses[studentId] = status;
    hasUnsavedChanges = true;
    notifyListeners();
  }

  void toggleQuickFillException(int studentId) {
    if (quickFillExceptions.contains(studentId)) {
      quickFillExceptions.remove(studentId);
    } else {
      quickFillExceptions.add(studentId);
    }
    notifyListeners();
  }

  /// 1-click Quick-Fill Roll-Call Wand (`all_present` or `all_absent` + optional exceptions).
  Future<bool> quickFillRollCall({
    required bool allPresent,
    List<int>? exceptionIds,
  }) async {
    final divId = selectedDivision?.schoolDivId ?? sheet?.schoolDivId;
    if (!canEdit || divId == null) return false;
    actionErrorMessage = null;
    isSaving = true;
    notifyListeners();
    try {
      final exceptions =
          exceptionIds ?? quickFillExceptions.toList(growable: false);
      final updated = await _schoolApi.submitAttendance(
        mode:
            section == AttendanceSection.period
                ? AttendanceMode.period
                : AttendanceMode.daily,
        date: selectedDate,
        schoolDivId: divId,
        quickFill: allPresent ? 'all_present' : 'all_absent',
        exceptionStudentIds: exceptions,
      );
      sheet = updated;
      _draftStatuses
        ..clear()
        ..addEntries(
          updated.records.map((r) => MapEntry(r.studentId, r.status)),
        );
      quickFillExceptions.clear();
      hasUnsavedChanges = false;
      _diagnostics.record(DiagnosticEvent.attendanceSubmitSucceeded);
      return true;
    } catch (error, stackTrace) {
      actionErrorMessage = 'Quick-fill attendance failed. Please try again.';
      _diagnostics.recordError(
        DiagnosticEvent.attendanceSubmitFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> saveAttendance() async {
    final divId = selectedDivision?.schoolDivId ?? sheet?.schoolDivId;
    if (!canEdit || divId == null || records.isEmpty) return false;
    actionErrorMessage = null;
    isSaving = true;
    notifyListeners();
    try {
      final updated = await _schoolApi.submitAttendance(
        mode:
            section == AttendanceSection.period
                ? AttendanceMode.period
                : AttendanceMode.daily,
        date: selectedDate,
        schoolDivId: divId,
        entries: <AttendanceEntryInput>[
          for (final record in records)
            AttendanceEntryInput(
              studentId: record.studentId,
              status: record.status,
            ),
        ],
      );
      sheet = updated;
      _draftStatuses
        ..clear()
        ..addEntries(
          updated.records.map((r) => MapEntry(r.studentId, r.status)),
        );
      hasUnsavedChanges = false;
      _diagnostics.record(DiagnosticEvent.attendanceSubmitSucceeded);
      return true;
    } catch (error, stackTrace) {
      actionErrorMessage = 'Could not save attendance. Please try again.';
      _diagnostics.recordError(
        DiagnosticEvent.attendanceSubmitFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> saveEmployeeRoll({
    required int present,
    required int absent,
    String? title,
    int? hour,
    String? quickFill,
  }) async {
    if (!canWriteEmployeeRoll) return false;
    actionErrorMessage = null;
    isSaving = true;
    notifyListeners();
    try {
      final empMode =
          section == AttendanceSection.employeeHourly ? 'hourly' : 'daily';
      await _opsApi.recordEmployeeAttendance(
        date: selectedDate,
        present: present,
        absent: absent,
        title: title,
        mode: empMode,
        hour: hour,
        quickFill: quickFill,
      );
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      await load();
      return true;
    } catch (error, stackTrace) {
      actionErrorMessage = 'Could not save staff attendance.';
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  static String _todayIso() {
    final now = DateTime.now();
    final month = now.month.toString().padLeft(2, '0');
    final day = now.day.toString().padLeft(2, '0');
    return '${now.year}-$month-$day';
  }
}
