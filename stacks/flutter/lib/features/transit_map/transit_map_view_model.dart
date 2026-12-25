import 'package:stacked/stacked.dart';

import '../../core/api/api_exception.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/microsite_transit/microsite_transit_api.dart';
import '../../core/microsite_transit/microsite_transit_models.dart';

enum TransitHubTab {
  publicSchoolsMap('Public Map of Schools'),
  busFleetCrud('School Bus Fleet & Routes'),
  locateMyChild('Locate My Child');

  const TransitHubTab(this.label);

  final String label;
}

final class SelectableTransitStudent {
  const SelectableTransitStudent({
    required this.studentId,
    required this.fullName,
    this.subtitle = '',
  });

  final int studentId;
  final String fullName;
  final String subtitle;
}

class TransitMapViewModel extends BaseViewModel {
  TransitMapViewModel({
    required AuthApi authApi,
    required MicrositeTransitApi micrositeTransitApi,
    required Diagnostics diagnostics,
    TransitHubTab initialTab = TransitHubTab.publicSchoolsMap,
  }) : _authApi = authApi,
       _api = micrositeTransitApi,
       _diagnostics = diagnostics,
       activeTab = initialTab;

  final AuthApi _authApi;
  final MicrositeTransitApi _api;
  final Diagnostics _diagnostics;

  TransitHubTab activeTab;

  // Tab 1 — Public Map of Schools
  PublicSchoolsMapBundle? publicMap;
  List<String> knownCities = const <String>[];
  String? selectedCityFilter;
  String schoolSearchQuery = '';
  int? selectedSchoolPinId;

  // Tab 2 — School Bus Fleet & Route CRUD
  List<SchoolBusDetail> buses = const <SchoolBusDetail>[];
  int? selectedBusId;
  bool _autoSelectBusOnWide = true;

  // Tab 3 — Locate My Child (Opt-In Privacy)
  int? selectedStudentId;
  StudentLocationConsent? activeConsent;
  LocateStudentBundle? locateBundle;
  List<LocationPingRecord> recentPingHistory = const <LocationPingRecord>[];

  bool hasLoaded = false;
  bool isSaving = false;
  String? errorMessage;
  int _loadGeneration = 0;

  Session? get session => _authApi.currentSession;
  ActiveContext? get activeContext => session?.activeContext;
  bool get isSignedIn => session != null;

  bool get isGuardian => activeContext?.role == AyaRole.guardian;

  bool get canManageFleet {
    final ctx = activeContext;
    if (ctx == null) return false;
    if (ctx.role.isAdminOrPrincipal) return true;
    return ctx.role == AyaRole.staff &&
        (ctx.subRole ?? '').toLowerCase() == 'staff_type_d';
  }

  bool get canAccessLocateTab => isGuardian || canManageFleet;

  PublicSchoolMapPin? get selectedSchoolPin {
    final pins = publicMap?.pins ?? const <PublicSchoolMapPin>[];
    if (pins.isEmpty) return null;
    return pins
            .where((p) => p.guestSchoolId == selectedSchoolPinId)
            .firstOrNull ??
        pins.first;
  }

  SchoolBusDetail? get selectedBus {
    if (selectedBusId == null) return null;
    return buses.where((b) => b.busId == selectedBusId).firstOrNull;
  }

  List<SelectableTransitStudent> get availableStudents {
    final sess = session;
    final ctx = activeContext;
    if (sess == null || ctx == null) return const <SelectableTransitStudent>[];

    if (ctx.role == AyaRole.guardian) {
      if (sess.linkedChildren.isNotEmpty) {
        return [
          for (final child in sess.linkedChildren)
            SelectableTransitStudent(
              studentId: child.studentId,
              fullName: child.fullName,
              subtitle: child.subtitle,
            ),
        ];
      }
      if (ctx.studentId != null) {
        return [
          SelectableTransitStudent(
            studentId: ctx.studentId!,
            fullName: ctx.studentName ?? 'Linked Child',
          ),
        ];
      }
    }

    final byId = <int, SelectableTransitStudent>{};
    for (final bus in buses) {
      for (final st in bus.students) {
        byId[st.studentId] = SelectableTransitStudent(
          studentId: st.studentId,
          fullName: st.studentName,
          subtitle: 'Bus ${bus.registrationNumber ?? bus.busName}',
        );
      }
    }
    if (byId.isEmpty) {
      byId[1001] = const SelectableTransitStudent(
        studentId: 1001,
        fullName: 'Asha Patel',
        subtitle: 'Grade 5 • 5-A',
      );
      byId[1002] = const SelectableTransitStudent(
        studentId: 1002,
        fullName: 'Rohan Patel',
        subtitle: 'Grade 5 • 5-A',
      );
    }
    return byId.values.toList();
  }

  Future<void> load({bool autoSelectOnWide = true}) async {
    _autoSelectBusOnWide = autoSelectOnWide;
    final gen = ++_loadGeneration;
    errorMessage = null;
    setBusy(true);
    try {
      final mapRes = await _api.getPublicSchoolsMap(
        city: selectedCityFilter,
        query: schoolSearchQuery.isEmpty ? null : schoolSearchQuery,
      );
      if (gen != _loadGeneration) return;
      publicMap = mapRes;
      if (selectedCityFilter == null && schoolSearchQuery.isEmpty) {
        final cities = <String>{
          for (final p in mapRes.pins)
            if (p.city != null && p.city!.trim().isNotEmpty) p.city!.trim(),
        };
        knownCities = cities.toList()..sort();
      }
      if (mapRes.pins.isNotEmpty &&
          !mapRes.pins.any((p) => p.guestSchoolId == selectedSchoolPinId)) {
        selectedSchoolPinId = mapRes.pins.first.guestSchoolId;
      }

      if (isSignedIn && (activeContext?.schoolId ?? 0) > 0) {
        try {
          buses = await _api.listBuses();
          if (_autoSelectBusOnWide &&
              selectedBusId == null &&
              buses.isNotEmpty) {
            selectedBusId = buses.first.busId;
          } else if (selectedBusId != null &&
              !buses.any((b) => b.busId == selectedBusId)) {
            selectedBusId =
                _autoSelectBusOnWide ? buses.firstOrNull?.busId : null;
          }
        } catch (_) {}

        if (canAccessLocateTab) {
          final candidates = availableStudents;
          if (candidates.isNotEmpty &&
              (selectedStudentId == null ||
                  !candidates.any((c) => c.studentId == selectedStudentId))) {
            selectedStudentId =
                activeContext?.studentId ?? candidates.first.studentId;
          }
          if (selectedStudentId != null) {
            await _loadStudentLocateState(selectedStudentId!);
          }
        }
      }

      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      if (gen != _loadGeneration) return;
      errorMessage = 'Could not load transit and school maps.';
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (gen == _loadGeneration) setBusy(false);
    }
  }

  Future<void> setTab(TransitHubTab tab) async {
    if (activeTab == tab) return;
    activeTab = tab;
    notifyListeners();
    if (tab == TransitHubTab.locateMyChild && selectedStudentId != null) {
      await _loadStudentLocateState(selectedStudentId!);
      notifyListeners();
    }
  }

  Future<void> filterPublicMap({
    String? city,
    bool clearCity = false,
    String? query,
  }) async {
    if (clearCity) {
      selectedCityFilter = null;
    } else if (city != null) {
      selectedCityFilter = city;
    }
    if (query != null) {
      schoolSearchQuery = query.trim();
    }
    try {
      publicMap = await _api.getPublicSchoolsMap(
        city: selectedCityFilter,
        query: schoolSearchQuery.isEmpty ? null : schoolSearchQuery,
      );
      if (publicMap!.pins.isNotEmpty &&
          !publicMap!.pins.any((p) => p.guestSchoolId == selectedSchoolPinId)) {
        selectedSchoolPinId = publicMap!.pins.first.guestSchoolId;
      }
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      notifyListeners();
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    }
  }

  void selectSchoolPin(int guestSchoolId) {
    selectedSchoolPinId = guestSchoolId;
    notifyListeners();
  }

  void selectBus(int? busId) {
    selectedBusId = busId;
    notifyListeners();
  }

  Future<bool> createBus({
    required String busName,
    required String registrationNumber,
    required String routeTitle,
    int capacity = 40,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      final created = await _api.createBus(
        busName: busName,
        registrationNumber: registrationNumber,
        routeTitle: routeTitle,
        capacity: capacity,
      );
      buses = await _api.listBuses();
      selectedBusId = created.busId;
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
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> updateBus(
    int busId, {
    required String busName,
    required String registrationNumber,
    required String routeTitle,
    required int capacity,
    required bool isOperational,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _api.updateBus(
        busId,
        busName: busName,
        registrationNumber: registrationNumber,
        routeTitle: routeTitle,
        capacity: capacity,
        isOperational: isOperational,
      );
      buses = await _api.listBuses();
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
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> deleteBus(int busId) async {
    isSaving = true;
    notifyListeners();
    try {
      await _api.deleteBus(busId);
      buses = await _api.listBuses();
      selectedBusId = _autoSelectBusOnWide ? buses.firstOrNull?.busId : null;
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
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> addDriver(
    int busId, {
    required String driverName,
    String? driverPhone,
    String? licenseNumber,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _api.addBusDriver(
        busId,
        driverName: driverName,
        driverPhone: driverPhone,
        licenseNumber: licenseNumber,
      );
      buses = await _api.listBuses();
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
      isSaving = false;
      notifyListeners();
    }
  }

  Future<void> removeDriver(int busId, int driverId) async {
    isSaving = true;
    notifyListeners();
    try {
      await _api.removeBusDriver(busId, driverId);
      buses = await _api.listBuses();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> addStop(
    int busId, {
    required String stopName,
    required int stopOrder,
    required double lat,
    required double lng,
    String? pickupTime,
    String? dropTime,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _api.addBusStop(
        busId,
        stopName: stopName,
        stopOrder: stopOrder,
        lat: lat,
        lng: lng,
        pickupTime: pickupTime,
        dropTime: dropTime,
      );
      buses = await _api.listBuses();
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
      isSaving = false;
      notifyListeners();
    }
  }

  Future<void> removeStop(int busId, int stopId) async {
    isSaving = true;
    notifyListeners();
    try {
      await _api.removeBusStop(busId, stopId);
      buses = await _api.listBuses();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> assignStudent(
    int busId, {
    required int studentId,
    int? stopId,
  }) async {
    isSaving = true;
    notifyListeners();
    try {
      await _api.assignStudentToBus(
        busId,
        studentId: studentId,
        stopId: stopId,
      );
      buses = await _api.listBuses();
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
      isSaving = false;
      notifyListeners();
    }
  }

  Future<void> removeStudent(int busId, int studentId) async {
    isSaving = true;
    notifyListeners();
    try {
      await _api.removeStudentFromBus(busId, studentId);
      buses = await _api.listBuses();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  // ---------------------------------------------------------------------------
  // Locate My Child (Guardian-Opt-In Privacy State Machine)
  // ---------------------------------------------------------------------------

  Future<void> selectLocateStudent(int studentId) async {
    if (selectedStudentId == studentId) return;
    selectedStudentId = studentId;
    recentPingHistory = const <LocationPingRecord>[];
    notifyListeners();
    await _loadStudentLocateState(studentId);
    notifyListeners();
  }

  Future<void> _loadStudentLocateState(int studentId) async {
    try {
      final consent = await _api.getStudentLocationConsent(studentId);
      activeConsent = consent;
      if (!consent.optIn) {
        locateBundle = null;
        recentPingHistory = const <LocationPingRecord>[];
        return;
      }
      final located = await _api.locateStudent(studentId);
      locateBundle = located;
      if (located.studentLocation != null) {
        _recordPingInMemory(located.studentLocation!);
      }
    } on ApiException catch (e) {
      if (e.code == 'location_tracking_not_opted_in') {
        activeConsent = StudentLocationConsent(
          studentId: studentId,
          schoolId: activeContext?.schoolId ?? 1,
          optIn: false,
        );
        locateBundle = null;
        recentPingHistory = const <LocationPingRecord>[];
      }
    }
  }

  Future<bool> toggleGuardianLocationConsent(bool optIn) async {
    final studentId = selectedStudentId;
    if (studentId == null) return false;
    isSaving = true;
    notifyListeners();
    try {
      final consent = await _api.setStudentLocationConsent(
        studentId,
        optIn: optIn,
      );
      activeConsent = consent;
      if (!consent.optIn) {
        // Immediately hide coordinates & clear ping history on opt-out!
        locateBundle = null;
        recentPingHistory = const <LocationPingRecord>[];
      } else {
        await _loadStudentLocateState(studentId);
      }
      try {
        buses = await _api.listBuses();
      } catch (_) {}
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
      isSaving = false;
      notifyListeners();
    }
  }

  /// Read-only vehicle location refresh (never fabricates student GPS pings).
  Future<bool> simulateOrRefreshGpsPing() async {
    final studentId = selectedStudentId;
    if (studentId == null || activeConsent?.optIn != true) return false;
    isSaving = true;
    notifyListeners();
    try {
      locateBundle = await _api.locateStudent(studentId);
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      return true;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  void _recordPingInMemory(LocationPingRecord ping) {
    final filtered =
        recentPingHistory
            .where((p) => p.locationLogId != ping.locationLogId)
            .toList();
    recentPingHistory =
        <LocationPingRecord>[ping, ...filtered].take(5).toList();
  }
}
