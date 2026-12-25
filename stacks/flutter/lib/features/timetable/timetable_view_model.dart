import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';
import '../../core/school/school_api.dart';
import '../../core/school/school_models.dart';

enum TimetableBoardMode {
  daily15Day('Daily'),
  weeklyTemplates('Weekly Matrix'),
  holidays('Holidays');

  const TimetableBoardMode(this.label);

  final String label;
}

class TimetableViewModel extends BaseViewModel {
  TimetableViewModel(
    this._authApi,
    this._schoolApi,
    this._diagnostics, {
    OpsApi? opsApi,
    String? initialDate,
  }) : _opsApi = opsApi,
       selectedDate = initialDate ?? _todayIso(),
       _stripAnchorDate = initialDate ?? _todayIso();

  final AuthApi _authApi;
  final SchoolApi _schoolApi;
  final OpsApi? _opsApi;
  final Diagnostics _diagnostics;

  TimetableBoardMode boardMode = TimetableBoardMode.daily15Day;
  String selectedDate;
  String _stripAnchorDate;
  int? selectedDayFilter;
  String holidayScopeFilter = 'all';
  List<SchoolDivisionOption> divisions = const [];
  SchoolDivisionOption? selectedDivision;
  TimetableSchedule? schedule;
  List<TimetableTemplateSlot> templateSlots = const [];
  List<HolidayItem> holidays = const [];
  bool hasLoaded = false;
  bool isSaving = false;
  String? errorMessage;
  String? feedbackMessage;
  int? _loadedSchoolId;
  int _loadCounter = 0;

  ActiveContext? get activeContext => _authApi.currentSession?.activeContext;
  bool get canSelectDivision => activeContext?.role.canWriteAcademic ?? false;
  bool get canEdit => activeContext?.role.canWriteAcademic ?? false;
  bool get canManageHolidays => activeContext?.role.isAdminOrPrincipal ?? false;
  bool get hasHolidaysApi => _opsApi != null;

  List<HolidayItem> get filteredHolidays {
    if (holidayScopeFilter == 'all') return holidays;
    return holidays
        .where(
          (h) => h.holidayType.toLowerCase().contains(
            holidayScopeFilter.toLowerCase(),
          ),
        )
        .toList(growable: false);
  }

  /// Flags slots sharing the same weekday + period (or teacher/room clash).
  Set<int> get conflictingSlotIds {
    final conflicts = <int>{};
    for (var i = 0; i < templateSlots.length; i++) {
      final a = templateSlots[i];
      if (a.isBreak) continue;
      for (var j = i + 1; j < templateSlots.length; j++) {
        final b = templateSlots[j];
        if (b.isBreak) continue;
        if (a.dayNumber != b.dayNumber || a.periodNumber != b.periodNumber) {
          continue;
        }
        final sameTeacher =
            a.teacherName.trim().isNotEmpty &&
            a.teacherName.trim().toLowerCase() ==
                b.teacherName.trim().toLowerCase();
        final sameRoom =
            a.roomTitle.trim().isNotEmpty &&
            a.roomTitle.trim().toLowerCase() ==
                b.roomTitle.trim().toLowerCase();
        if (sameTeacher || sameRoom) {
          conflicts.add(a.timetableTemplateId);
          conflicts.add(b.timetableTemplateId);
        }
      }
    }
    return conflicts;
  }

  String? conflictReasonFor(TimetableTemplateSlot slot) {
    if (slot.isBreak) return null;
    for (final other in templateSlots) {
      if (other.timetableTemplateId == slot.timetableTemplateId ||
          other.isBreak) {
        continue;
      }
      if (other.dayNumber != slot.dayNumber ||
          other.periodNumber != slot.periodNumber) {
        continue;
      }
      if (slot.teacherName.trim().isNotEmpty &&
          slot.teacherName.trim().toLowerCase() ==
              other.teacherName.trim().toLowerCase()) {
        return '${slot.teacherName} is double-booked in P${slot.periodNumber}';
      }
      if (slot.roomTitle.trim().isNotEmpty &&
          slot.roomTitle.trim().toLowerCase() ==
              other.roomTitle.trim().toLowerCase()) {
        return '${slot.roomTitle} is double-booked in P${slot.periodNumber}';
      }
    }
    return null;
  }

  int get effectiveDivisionId =>
      selectedDivision?.schoolDivId ?? schedule?.schoolDivId ?? 1;

  List<String> get fifteenDayWindow {
    final anchor = DateTime.tryParse(_stripAnchorDate) ?? DateTime.now();
    return List<String>.generate(15, (index) {
      final day = DateTime(anchor.year, anchor.month, anchor.day + index);
      return _formatIso(day);
    });
  }

  Future<void> load() async {
    final context = activeContext;
    final schoolId = context?.schoolId;
    if (context == null || schoolId == null || schoolId <= 0) return;
    final requestId = ++_loadCounter;
    errorMessage = null;
    setBusy(true);
    try {
      if (canSelectDivision && _loadedSchoolId != schoolId) {
        final classes = await _schoolApi.getClasses(schoolId);
        if (requestId != _loadCounter) return;
        divisions = <SchoolDivisionOption>[
          for (final c in classes) ...c.divisions,
        ];
        selectedDivision = divisions.firstOrNull;
        _loadedSchoolId = schoolId;
      }

      if (boardMode == TimetableBoardMode.daily15Day) {
        final loaded = await _schoolApi.getTimetable(
          date: selectedDate,
          schoolDivId: canSelectDivision ? selectedDivision?.schoolDivId : null,
          studentId: canSelectDivision ? null : context.studentId,
        );
        if (requestId != _loadCounter) return;
        schedule = loaded;
      } else if (boardMode == TimetableBoardMode.weeklyTemplates) {
        final slots = await _schoolApi.listTimetableTemplates(
          schoolDivId: canSelectDivision ? selectedDivision?.schoolDivId : null,
          dayNumber: selectedDayFilter,
        );
        if (requestId != _loadCounter) return;
        templateSlots = slots;
      } else {
        if (_opsApi != null) {
          final loadedHolidays = await _opsApi.listHolidays();
          if (requestId != _loadCounter) return;
          holidays = loadedHolidays;
        } else {
          holidays = const [];
        }
      }

      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.timetableReadSucceeded);
    } catch (error, stackTrace) {
      if (requestId != _loadCounter) return;
      errorMessage = 'Could not load timetable. Please try again.';
      _diagnostics.recordError(
        DiagnosticEvent.timetableReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (requestId == _loadCounter) setBusy(false);
    }
  }

  Future<void> setBoardMode(TimetableBoardMode mode) async {
    if (boardMode == mode) return;
    boardMode = mode;
    feedbackMessage = null;
    await load();
  }

  Future<void> setDate(String isoDate, {bool resetWindow = false}) async {
    if (selectedDate == isoDate && !resetWindow) return;
    selectedDate = isoDate;
    if (resetWindow || !fifteenDayWindow.contains(isoDate)) {
      _stripAnchorDate = isoDate;
    }
    feedbackMessage = null;
    await load();
  }

  Future<void> setDayFilter(int? dayNumber) async {
    if (selectedDayFilter == dayNumber) return;
    selectedDayFilter = dayNumber;
    feedbackMessage = null;
    await load();
  }

  Future<void> setDivision(SchoolDivisionOption division) async {
    if (selectedDivision?.schoolDivId == division.schoolDivId) return;
    selectedDivision = division;
    feedbackMessage = null;
    await load();
  }

  Future<bool> saveDailyPeriod({
    int? timetableDailyId,
    required int periodNumber,
    required String startTime,
    required String endTime,
    required String subjectTitle,
    String teacherName = '',
    String roomTitle = '',
    bool isBreak = false,
  }) async {
    if (!canEdit) return false;
    isSaving = true;
    errorMessage = null;
    feedbackMessage = null;
    notifyListeners();
    try {
      if (timetableDailyId == null) {
        await _schoolApi.createDailyTimetablePeriod(
          date: selectedDate,
          schoolDivId: effectiveDivisionId,
          periodNumber: periodNumber,
          startTime: startTime,
          endTime: endTime,
          subjectTitle: subjectTitle,
          teacherName: teacherName,
          roomTitle: roomTitle,
          isBreak: isBreak,
        );
        feedbackMessage = 'Daily period P$periodNumber added.';
      } else {
        await _schoolApi.updateDailyTimetablePeriod(
          timetableDailyId,
          periodNumber: periodNumber,
          startTime: startTime,
          endTime: endTime,
          subjectTitle: subjectTitle,
          teacherName: teacherName,
          roomTitle: roomTitle,
          isBreak: isBreak,
        );
        feedbackMessage = 'Daily period P$periodNumber updated.';
      }
      await load();
      return true;
    } catch (error, stackTrace) {
      errorMessage = 'Could not save daily timetable period.';
      _diagnostics.recordError(
        DiagnosticEvent.timetableReadFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> removeDailyPeriod(int timetableDailyId) async {
    if (!canEdit) return false;
    isSaving = true;
    errorMessage = null;
    feedbackMessage = null;
    notifyListeners();
    try {
      await _schoolApi.deleteDailyTimetablePeriod(timetableDailyId);
      feedbackMessage = 'Daily period deleted.';
      await load();
      return true;
    } catch (error, stackTrace) {
      errorMessage = 'Could not delete daily timetable period.';
      _diagnostics.recordError(
        DiagnosticEvent.timetableReadFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> saveTemplateSlot({
    int? templateId,
    required int dayNumber,
    required int periodNumber,
    required String startTime,
    required String endTime,
    required String subjectTitle,
    String teacherName = '',
    String roomTitle = '',
    bool isBreak = false,
  }) async {
    if (!canEdit) return false;
    isSaving = true;
    errorMessage = null;
    feedbackMessage = null;
    notifyListeners();
    try {
      if (templateId == null) {
        await _schoolApi.createTimetableTemplate(
          schoolDivId: effectiveDivisionId,
          dayNumber: dayNumber,
          periodNumber: periodNumber,
          startTime: startTime,
          endTime: endTime,
          subjectTitle: subjectTitle,
          teacherName: teacherName,
          roomTitle: roomTitle,
          isBreak: isBreak,
        );
        feedbackMessage = 'Weekly template P$periodNumber added.';
      } else {
        await _schoolApi.updateTimetableTemplate(
          templateId,
          dayNumber: dayNumber,
          periodNumber: periodNumber,
          startTime: startTime,
          endTime: endTime,
          subjectTitle: subjectTitle,
          teacherName: teacherName,
          roomTitle: roomTitle,
          isBreak: isBreak,
        );
        feedbackMessage = 'Weekly template P$periodNumber updated.';
      }
      await load();
      return true;
    } catch (error, stackTrace) {
      errorMessage = 'Could not save weekly timetable template.';
      _diagnostics.recordError(
        DiagnosticEvent.timetableReadFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> removeTemplateSlot(int templateId) async {
    if (!canEdit) return false;
    isSaving = true;
    errorMessage = null;
    feedbackMessage = null;
    notifyListeners();
    try {
      await _schoolApi.deleteTimetableTemplate(templateId);
      feedbackMessage = 'Weekly template slot deleted.';
      await load();
      return true;
    } catch (error, stackTrace) {
      errorMessage = 'Could not delete weekly timetable template.';
      _diagnostics.recordError(
        DiagnosticEvent.timetableReadFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<List<SubstituteCandidate>> findSubstitutes({
    required int periodNumber,
    int? subjectId,
  }) {
    return _schoolApi.findSubstitutes(
      date: selectedDate,
      periodNumber: periodNumber,
      subjectId: subjectId,
    );
  }

  Future<bool> assignSubstitute({
    required int periodNumber,
    required int substituteTeacherId,
    int? subjectId,
    String? startTime,
    String? endTime,
  }) async {
    final divId = selectedDivision?.schoolDivId;
    if (!canEdit || divId == null) return false;
    isSaving = true;
    errorMessage = null;
    feedbackMessage = null;
    notifyListeners();
    try {
      final updated = await _schoolApi.assignSubstitute(
        date: selectedDate,
        schoolDivId: divId,
        periodNumber: periodNumber,
        substituteTeacherId: substituteTeacherId,
        subjectId: subjectId,
        startTime: startTime,
        endTime: endTime,
        notifyTeacher: true,
      );
      feedbackMessage =
          'Assigned ${updated.teacherName.isNotEmpty ? updated.teacherName : "substitute"} to Period $periodNumber and sent notice.';
      await load();
      return true;
    } catch (error, stackTrace) {
      errorMessage = 'Could not assign substitute teacher.';
      _diagnostics.recordError(
        DiagnosticEvent.timetableReadFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  void setHolidayScopeFilter(String scope) {
    if (holidayScopeFilter == scope) return;
    holidayScopeFilter = scope;
    notifyListeners();
  }

  Future<bool> createHoliday({
    required String title,
    required String description,
    required String fromDate,
    required String toDate,
    required String holidayType,
  }) async {
    final ops = _opsApi;
    if (!canManageHolidays || ops == null) return false;
    isSaving = true;
    errorMessage = null;
    feedbackMessage = null;
    notifyListeners();
    try {
      await ops.createHoliday(
        title: title,
        description: description,
        fromDate: fromDate,
        toDate: toDate,
        holidayType: holidayType,
      );
      feedbackMessage = 'Holiday "$title" added.';
      await load();
      return true;
    } catch (error, stackTrace) {
      errorMessage = 'Could not save holiday. Please try again.';
      _diagnostics.recordError(
        DiagnosticEvent.timetableReadFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> copyMondayToWeekdays() async {
    if (!canEdit) return false;
    if (selectedDayFilter != null) {
      errorMessage = 'Switch to All Days before copying Monday slots.';
      notifyListeners();
      return false;
    }
    final targetDivId = selectedDivision?.schoolDivId ?? schedule?.schoolDivId;
    if (targetDivId == null || targetDivId <= 0) {
      errorMessage = 'Select a class and division before copying slots.';
      notifyListeners();
      return false;
    }
    final mondaySlots = templateSlots
        .where((s) => s.dayNumber == 1)
        .toList(growable: false);
    if (mondaySlots.isEmpty) {
      errorMessage = 'Add at least one Monday slot before copying.';
      notifyListeners();
      return false;
    }
    isSaving = true;
    errorMessage = null;
    feedbackMessage = null;
    notifyListeners();
    var created = 0;
    try {
      for (final day in [2, 3, 4, 5]) {
        for (final slot in mondaySlots) {
          final exists = templateSlots.any(
            (s) => s.dayNumber == day && s.periodNumber == slot.periodNumber,
          );
          if (exists) continue;
          await _schoolApi.createTimetableTemplate(
            schoolDivId: targetDivId,
            dayNumber: day,
            periodNumber: slot.periodNumber,
            startTime: slot.startTime,
            endTime: slot.endTime,
            subjectTitle: slot.subjectTitle,
            teacherName: slot.teacherName,
            roomTitle: slot.roomTitle,
            isBreak: slot.isBreak,
          );
          created++;
        }
      }
      feedbackMessage =
          created > 0
              ? 'Copied $created Monday slots across Tue–Fri.'
              : 'Tue–Fri already match Monday periods.';
      await load();
      return true;
    } catch (error, stackTrace) {
      errorMessage = 'Could not copy Monday slots to Tue–Fri.';
      _diagnostics.recordError(
        DiagnosticEvent.timetableReadFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  static String _todayIso() => _formatIso(DateTime.now());

  static String _formatIso(DateTime value) {
    final month = value.month.toString().padLeft(2, '0');
    final day = value.day.toString().padLeft(2, '0');
    return '${value.year}-$month-$day';
  }
}
