import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/auth_failure.dart';
import '../../core/auth/http_auth_api.dart';
import '../../core/auth/session.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/ops/ops_api.dart';
import '../../core/ops/ops_models.dart';

/// 4-Stage Self-Registration state machine (`S1.3`):
/// Stage 0: Account details -> `POST /api/v1/auth/register`
/// Stage 1: 6-digit OTP verification -> `POST /api/v1/auth/otp/verify` / `/otp/resend`
/// Stage 2: School & Role selection -> `POST /api/v1/auth/register/complete`
/// Stage 3: Pending School Admin Approval (`OtpUserApprovalActivity` parity)
class RegistrationFlowViewModel extends BaseViewModel {
  RegistrationFlowViewModel(
    this._authApi,
    this._opsApi,
    this._diagnostics, {
    int? initialSchoolId,
  }) : selectedSchoolId = initialSchoolId;

  final AuthApi _authApi;
  final OpsApi _opsApi;
  final Diagnostics _diagnostics;

  int currentStep = 0;
  String? errorMessage;
  String? schoolsLoadError;
  bool isLoadingSchools = false;

  RegistrationStage1Result? stage1Result;
  String? stage1EditToken;
  OtpVerifyResult? otpResult;
  RegistrationCompleteResult? completeResult;

  List<GuestSchool> availableSchools = const [];
  String schoolSearchQuery = '';
  int? selectedSchoolId;
  AyaRole selectedRole = AyaRole.guardian;
  String? selectedSubRole;

  /// Strictly 18+ adult roles per India's DPDP Act Section 9 & `legalContent.ts`.
  /// Student & Young Kids accounts are provisioned only by a School Admin or
  /// verified 18+ Parent/Guardian.
  static const List<AyaRole> selfRegistrableRoles = <AyaRole>[
    AyaRole.guardian,
    AyaRole.teacher,
    AyaRole.staff,
    AyaRole.trustee,
    AyaRole.exStudent,
  ];

  List<GuestSchool> get filteredSchools {
    final q = schoolSearchQuery.trim().toLowerCase();
    if (q.isEmpty) return availableSchools;
    return availableSchools
        .where((school) {
          final title = school.title.toLowerCase();
          final abb = school.abb.toLowerCase();
          final desc = school.description.toLowerCase();
          return title.contains(q) || abb.contains(q) || desc.contains(q);
        })
        .toList(growable: false);
  }

  void setSchoolSearchQuery(String query) {
    schoolSearchQuery = query;
    notifyListeners();
  }

  String? get selectedSchoolTitle {
    final targetId = completeResult?.schoolId ?? selectedSchoolId;
    if (targetId == null) return null;
    for (final school in availableSchools) {
      if ((school.schoolId ?? school.guestSchoolId) == targetId) {
        return school.title;
      }
    }
    return null;
  }

  Future<void> loadSchools() async {
    schoolsLoadError = null;
    isLoadingSchools = true;
    notifyListeners();
    try {
      final list = await _opsApi.listGuestSchools();
      availableSchools = list;
      final matchesPreset =
          selectedSchoolId != null &&
          list.any((s) => (s.schoolId ?? s.guestSchoolId) == selectedSchoolId);
      if (!matchesPreset && list.isNotEmpty) {
        selectedSchoolId = list.first.schoolId ?? list.first.guestSchoolId;
      }
    } catch (error, stack) {
      schoolsLoadError =
          'Could not load schools. Check your connection and retry.';
      _diagnostics.recordError(DiagnosticEvent.opsReadFailed, error, stack);
    } finally {
      isLoadingSchools = false;
      notifyListeners();
    }
  }

  void setSelectedSchool(int? id) {
    selectedSchoolId = id;
    notifyListeners();
  }

  void setSelectedRole(AyaRole role) {
    selectedRole = role;
    selectedSubRole = switch (role) {
      AyaRole.staff => 'staff_type_a',
      AyaRole.teacher => 'teacher_type_b',
      AyaRole.juniorKids => 'junior_kids',
      _ => null,
    };
    notifyListeners();
  }

  void setSelectedSubRole(String? subRole) {
    selectedSubRole = subRole;
    notifyListeners();
  }

  void backToStage1() {
    errorMessage = null;
    currentStep = 0;
    notifyListeners();
  }

  Future<bool> submitStage1({
    required String name,
    required String contact,
    required String password,
  }) async {
    errorMessage = null;
    setBusy(true);
    try {
      final trimmed = contact.trim();
      final isEmail = trimmed.contains('@');
      final authApi = _authApi;
      final RegistrationStage1Result res;
      if (authApi is HttpAuthApi) {
        res = await authApi.registerOrUpdateStage1(
          registrationId: stage1Result?.registrationId,
          editToken: stage1Result?.editToken ?? stage1EditToken,
          name: name.trim(),
          email: isEmail ? trimmed : null,
          phone: isEmail ? null : trimmed,
          password: password,
        );
        stage1EditToken =
            res.editToken ??
            authApi.editTokenFor(res.registrationId) ??
            stage1EditToken;
      } else if (authApi is OtpResendAuthApi) {
        final resendApi = authApi as OtpResendAuthApi;
        res = await resendApi.registerOrUpdateStage1(
          registrationId: stage1Result?.registrationId,
          editToken: stage1Result?.editToken ?? stage1EditToken,
          name: name.trim(),
          email: isEmail ? trimmed : null,
          phone: isEmail ? null : trimmed,
          password: password,
        );
        stage1EditToken = res.editToken ?? stage1EditToken;
      } else {
        res = await authApi.registerStage1(
          name: name.trim(),
          email: isEmail ? trimmed : null,
          phone: isEmail ? null : trimmed,
          password: password,
        );
      }
      stage1Result = res;
      currentStep = 1;
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on AuthFailure catch (err) {
      errorMessage = err.message ?? 'Could not create registration request.';
      _diagnostics.record(DiagnosticEvent.opsWriteFailed);
      return false;
    } catch (error, stack) {
      errorMessage = 'Registration failed. Please check your details.';
      _diagnostics.recordError(DiagnosticEvent.opsWriteFailed, error, stack);
      return false;
    } finally {
      setBusy(false);
    }
  }

  Future<bool> resendOtp() async {
    final s1 = stage1Result;
    if (s1 == null || s1.registrationId <= 0) return false;
    errorMessage = null;
    setBusy(true);
    try {
      final authApi = _authApi;
      if (authApi is! OtpResendAuthApi) {
        errorMessage = 'Resending verification codes is not supported.';
        return false;
      }
      final resendApi = authApi as OtpResendAuthApi;
      final res = await resendApi.resendRegistrationOtp(
        registrationId: s1.registrationId,
      );
      if (authApi is HttpAuthApi) {
        stage1EditToken =
            res.editToken ??
            authApi.editTokenFor(res.registrationId) ??
            stage1EditToken;
      } else {
        stage1EditToken = res.editToken ?? stage1EditToken;
      }
      stage1Result = res;
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on AuthFailure catch (err) {
      errorMessage = err.message ?? 'Could not resend verification code.';
      _diagnostics.record(DiagnosticEvent.opsWriteFailed);
      return false;
    } catch (error, stack) {
      errorMessage = 'Could not resend verification code.';
      _diagnostics.recordError(DiagnosticEvent.opsWriteFailed, error, stack);
      return false;
    } finally {
      setBusy(false);
    }
  }

  Future<bool> submitOtp(String otp) async {
    final s1 = stage1Result;
    if (s1 == null) return false;
    errorMessage = null;
    setBusy(true);
    try {
      final res = await _authApi.verifyRegistrationOtp(
        registrationId: s1.registrationId,
        challengeId: s1.challengeId,
        otp: otp.trim(),
      );
      otpResult = res;
      currentStep = 2;
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on AuthFailure catch (err) {
      errorMessage = err.message ?? 'Invalid or expired 6-digit OTP.';
      _diagnostics.record(DiagnosticEvent.opsWriteFailed);
      return false;
    } catch (error, stack) {
      errorMessage = 'Could not verify OTP code.';
      _diagnostics.recordError(DiagnosticEvent.opsWriteFailed, error, stack);
      return false;
    } finally {
      setBusy(false);
    }
  }

  Future<bool> submitSchoolAndRole() async {
    final s1 = stage1Result;
    final otp = otpResult;
    final schoolId = selectedSchoolId;
    if (s1 == null || otp == null || schoolId == null) {
      errorMessage = 'Please select a school first.';
      notifyListeners();
      return false;
    }
    errorMessage = null;
    setBusy(true);
    try {
      final res = await _authApi.completeRegistration(
        registrationId: s1.registrationId,
        onboardingToken: otp.onboardingToken,
        schoolId: schoolId,
        requestedRole: selectedRole,
        requestedSubRole: selectedSubRole,
      );
      completeResult = res;
      currentStep = 3;
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } on AuthFailure catch (err) {
      errorMessage = err.message ?? 'Could not submit school role request.';
      _diagnostics.record(DiagnosticEvent.opsWriteFailed);
      return false;
    } catch (error, stack) {
      errorMessage = 'Could not complete registration.';
      _diagnostics.recordError(DiagnosticEvent.opsWriteFailed, error, stack);
      return false;
    } finally {
      setBusy(false);
    }
  }
}
