import 'package:stacked/stacked.dart';

import '../../core/api/api_exception.dart';
import '../../core/auth/auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/finance/finance_payroll_api.dart';
import '../../core/finance/finance_payroll_models.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';

class SettingsViewModel extends BaseViewModel {
  SettingsViewModel(
    this._authApi,
    this._opsApi,
    this._diagnostics, {
    FinancePayrollApi? financePayrollApi,
  }) : _financeApi = financePayrollApi;

  final AuthApi _authApi;
  final OpsApi _opsApi;
  final FinancePayrollApi? _financeApi;
  final Diagnostics _diagnostics;

  List<UserSettingItem> settings = const <UserSettingItem>[];
  SubscriptionBundle? subscription;
  Stage3SubscriptionBundle? stage3Subscription;
  AdminSubscriptionPlansBundle? adminPlansBundle;
  List<AdminClientNote> clientNotes = const <AdminClientNote>[];

  bool hasLoaded = false;
  bool isSaving = false;
  String? errorMessage;
  String? actionErrorMessage;
  int _loadCounter = 0;

  ActiveContext? get activeContext => _authApi.currentSession?.activeContext;

  UserSummary? get currentUser => _authApi.currentSession?.user;

  bool get isUnauthenticatedGuest {
    final session = _authApi.currentSession;
    return session == null || session.user.userId <= 0;
  }

  bool get isMainSuperAdmin => activeContext?.role == AyaRole.mainAdmin;

  bool get canPaySaasBill {
    final ctx = activeContext;
    if (ctx == null) return false;
    return ctx.role == AyaRole.schoolAdmin || ctx.role == AyaRole.mainAdmin;
  }

  bool get canViewSubscription =>
      canPaySaasBill || activeContext?.role == AyaRole.trustee;

  Future<void> load() async {
    final ctx = activeContext;
    final schoolId = ctx?.schoolId;
    if (isUnauthenticatedGuest) {
      _loadCounter++;
      settings = const <UserSettingItem>[];
      subscription = null;
      stage3Subscription = null;
      adminPlansBundle = null;
      clientNotes = const <AdminClientNote>[];
      errorMessage = null;
      hasLoaded = true;
      notifyListeners();
      return;
    }

    final isAuthenticatedGuest = ctx?.role == AyaRole.guest;
    if (ctx == null ||
        ((schoolId == null || schoolId <= 0) &&
            !isMainSuperAdmin &&
            !isAuthenticatedGuest)) {
      hasLoaded = true;
      notifyListeners();
      return;
    }

    final requestId = ++_loadCounter;
    errorMessage = null;
    setBusy(true);
    try {
      var loadedSettings = const <UserSettingItem>[];
      if ((schoolId != null && schoolId > 0) ||
          isMainSuperAdmin ||
          isAuthenticatedGuest) {
        try {
          loadedSettings = await _opsApi.getSettings();
        } on ApiException catch (error) {
          if (!isMainSuperAdmin && !isAuthenticatedGuest && !error.isNotFound) {
            rethrow;
          }
        }
      }

      SubscriptionBundle? legacySub;
      Stage3SubscriptionBundle? loadedStage3Sub;
      if (canViewSubscription && (schoolId != null && schoolId > 0)) {
        if (_financeApi != null) {
          try {
            loadedStage3Sub = await _financeApi.getSubscriptionBundle();
          } on ApiException catch (error) {
            if (!error.isNotFound && !error.isForbidden) rethrow;
            loadedStage3Sub = null;
          }
        } else {
          try {
            legacySub = await _opsApi.getSubscription();
          } on ApiException catch (error) {
            if (!error.isNotFound) rethrow;
            legacySub = null;
          }
        }
      }

      AdminSubscriptionPlansBundle? loadedPlans;
      var loadedNotes = const <AdminClientNote>[];
      if (isMainSuperAdmin && _financeApi != null) {
        final adminRes = await Future.wait<Object>([
          _financeApi.listAdminSubscriptionPlans(),
          _financeApi.listAdminClientNotes(),
        ]);
        loadedPlans = adminRes[0] as AdminSubscriptionPlansBundle;
        loadedNotes = adminRes[1] as List<AdminClientNote>;
      }

      if (requestId != _loadCounter) return;
      settings = loadedSettings;
      subscription = legacySub;
      stage3Subscription = loadedStage3Sub;
      adminPlansBundle = loadedPlans;
      clientNotes = loadedNotes;
      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stackTrace) {
      if (requestId != _loadCounter) return;
      errorMessage = 'Could not load settings.';
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
    } finally {
      if (requestId == _loadCounter) setBusy(false);
    }
  }

  Future<bool> toggleSetting(UserSettingItem item, bool nextVal) async {
    isSaving = true;
    notifyListeners();
    try {
      settings = await _opsApi.updateSetting(
        settingId: item.settingId,
        isOn: nextVal,
      );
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

  Future<SubscriptionBillUpiIntent?> createSaasBillUpiIntent(int billId) async {
    if (_financeApi == null) return null;
    try {
      final intent = await _financeApi.createSubscriptionBillUpiIntent(billId);
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
      return intent;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.opsReadFailed,
        error,
        stackTrace,
      );
      return null;
    }
  }

  Future<SubscriptionBillPayResult?> settleSaasBillWithUtr(
    int billId, {
    required String utrNumber,
    String? notes,
  }) async {
    if (_financeApi == null) return null;
    SubscriptionBillPayResult? outcome;
    final ok = await _runWrite(() async {
      outcome = await _financeApi.paySubscriptionBill(
        billId,
        paymentMethod: 'upi_utr',
        utrNumber: utrNumber,
        notes: notes,
      );
      stage3Subscription = await _financeApi.getSubscriptionBundle();
    });
    return ok ? outcome : null;
  }

  Future<bool> saveAdminSaasPlan({
    int? existingPlanId,
    required String planTitle,
    String? planAbb,
    required double chargePerStudent,
    required int numberOfDays,
    required double taxRate,
    int? generateForSchoolId,
    int studentCount = 100,
    String? billTitle,
  }) async {
    if (_financeApi == null || !isMainSuperAdmin) return false;
    return _runWrite(() async {
      if (existingPlanId == null) {
        await _financeApi.createAdminSubscriptionPlan(
          planTitle: planTitle,
          planAbb: planAbb,
          chargePerStudent: chargePerStudent,
          numberOfDays: numberOfDays,
          taxRate: taxRate,
          generateForSchoolId: generateForSchoolId,
          studentCount: studentCount,
          billTitle: billTitle,
        );
      } else {
        await _financeApi.updateAdminSubscriptionPlan(
          existingPlanId,
          planTitle: planTitle,
          chargePerStudent: chargePerStudent,
          numberOfDays: numberOfDays,
          taxRate: taxRate,
          generateForSchoolId: generateForSchoolId,
          studentCount: studentCount,
          billTitle: billTitle,
        );
      }
      adminPlansBundle = await _financeApi.listAdminSubscriptionPlans();
      if (activeContext?.schoolId != null) {
        try {
          stage3Subscription = await _financeApi.getSubscriptionBundle();
        } catch (_) {}
      }
    });
  }

  Future<bool> generateSchoolInvoiceFromPlan({
    required int subscriptionPlanId,
    required int schoolId,
    required int studentCount,
    String? billTitle,
  }) async {
    if (_financeApi == null || !isMainSuperAdmin) return false;
    return _runWrite(() async {
      await _financeApi.createAdminSubscriptionPlan(
        generateInvoiceOnly: true,
        subscriptionPlanId: subscriptionPlanId,
        generateForSchoolId: schoolId,
        studentCount: studentCount,
        billTitle: billTitle,
      );
      adminPlansBundle = await _financeApi.listAdminSubscriptionPlans();
      if (activeContext?.schoolId != null) {
        try {
          stage3Subscription = await _financeApi.getSubscriptionBundle();
        } catch (_) {}
      }
    });
  }

  Future<bool> saveClientNote({
    int? existingNoteId,
    required int schoolId,
    required String title,
    required String description,
    required bool isReminder,
    String? reminderDate,
    String followUpStatus = 'open',
  }) async {
    if (_financeApi == null || !isMainSuperAdmin) return false;
    return _runWrite(() async {
      if (existingNoteId == null) {
        await _financeApi.createAdminClientNote(
          schoolId: schoolId,
          guestSchoolId: schoolId,
          title: title,
          description: description,
          isReminder: isReminder,
          reminderDate: reminderDate,
          followUpStatus: followUpStatus,
        );
      } else {
        await _financeApi.updateAdminClientNote(
          existingNoteId,
          title: title,
          description: description,
          isReminder: isReminder,
          reminderDate: reminderDate,
          followUpStatus: followUpStatus,
        );
      }
      clientNotes = await _financeApi.listAdminClientNotes();
    });
  }

  Future<bool> markClientNoteCompleted(AdminClientNote note) async {
    if (_financeApi == null || !isMainSuperAdmin) return false;
    return _runWrite(() async {
      await _financeApi.updateAdminClientNote(
        note.clientNoteId,
        followUpStatus: 'completed',
      );
      clientNotes = await _financeApi.listAdminClientNotes();
    });
  }

  Future<bool> deleteClientNote(int noteId) async {
    if (_financeApi == null || !isMainSuperAdmin) return false;
    return _runWrite(() async {
      await _financeApi.deleteAdminClientNote(noteId);
      clientNotes = await _financeApi.listAdminClientNotes();
    });
  }

  Future<bool> _runWrite(Future<void> Function() action) async {
    isSaving = true;
    actionErrorMessage = null;
    notifyListeners();
    try {
      await action();
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on ApiException catch (error, stackTrace) {
      actionErrorMessage = error.message;
      _diagnostics.recordError(
        DiagnosticEvent.opsWriteFailed,
        error,
        stackTrace,
      );
      return false;
    } catch (error, stackTrace) {
      actionErrorMessage = 'Could not complete billing update.';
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
}
