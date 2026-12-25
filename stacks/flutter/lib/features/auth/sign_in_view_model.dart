import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/auth/auth_failure.dart';
import '../../core/auth/http_auth_api.dart';
import '../../core/auth/mock_auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';

class SignInViewModel extends BaseViewModel {
  SignInViewModel(this._authApi, this._diagnostics);

  final AuthApi _authApi;
  final Diagnostics _diagnostics;

  String? errorMessage;
  bool isBlockedFailure = false;
  String? blockedMessage;
  String? blockedSchoolContact;

  void clearError() {
    errorMessage = null;
    isBlockedFailure = false;
    blockedMessage = null;
    blockedSchoolContact = null;
    notifyListeners();
  }

  Future<bool> signIn(
    String identifier,
    String password, {
    bool viaSamplePicker = false,
  }) async {
    errorMessage = null;
    isBlockedFailure = false;
    blockedMessage = null;
    blockedSchoolContact = null;
    setBusy(true);
    try {
      await _authApi.signIn(identifier: identifier.trim(), password: password);
      final api = _authApi;
      if (api is HttpAuthApi) {
        api.setSamplePersona(viaSamplePicker);
      } else if (api is MockAuthApi) {
        api.setSamplePersona(viaSamplePicker);
      }
      _diagnostics.record(DiagnosticEvent.authSignInSucceeded);
      return true;
    } on AuthFailure catch (err) {
      _diagnostics.record(DiagnosticEvent.authSignInFailed);
      if (err.reason == AuthFailureReason.userBlocked) {
        isBlockedFailure = true;
        blockedMessage =
            err.message ??
            'This account is currently paused. Contact your school administrator.';
        blockedSchoolContact = err.schoolContact;
      } else {
        errorMessage = _formatAuthFailure(err);
      }
      return false;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.authSignInFailed,
        error,
        stackTrace,
      );
      errorMessage = 'Sign-in failed. Please check your connection and retry.';
      return false;
    } finally {
      setBusy(false);
    }
  }

  Future<bool> signInWithOidc(String idToken) async {
    errorMessage = null;
    isBlockedFailure = false;
    blockedMessage = null;
    blockedSchoolContact = null;
    setBusy(true);
    try {
      await _authApi.signInWithOidc(idToken: idToken.trim());
      _diagnostics.record(DiagnosticEvent.authSignInSucceeded);
      return true;
    } on AuthFailure catch (err) {
      _diagnostics.record(DiagnosticEvent.authSignInFailed);
      if (err.reason == AuthFailureReason.userBlocked) {
        isBlockedFailure = true;
        blockedMessage =
            err.message ??
            'This account is currently paused. Contact your school administrator.';
        blockedSchoolContact = err.schoolContact;
      } else {
        errorMessage = err.message ?? _formatAuthFailure(err);
      }
      return false;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.authSignInFailed,
        error,
        stackTrace,
      );
      errorMessage = 'Google sign-in failed. Please try again.';
      return false;
    } finally {
      setBusy(false);
    }
  }

  Future<bool> exploreAsGuest() async {
    errorMessage = null;
    isBlockedFailure = false;
    blockedMessage = null;
    blockedSchoolContact = null;
    setBusy(true);
    try {
      await _authApi.enterGuestExplorer();
      _diagnostics.record(DiagnosticEvent.contextSwitchSucceeded);
      return true;
    } on AuthFailure catch (err) {
      errorMessage = err.message ?? _formatAuthFailure(err);
      return false;
    } catch (error, stackTrace) {
      _diagnostics.recordError(
        DiagnosticEvent.contextSwitchFailed,
        error,
        stackTrace,
      );
      errorMessage = 'Could not launch Guest Explorer.';
      return false;
    } finally {
      setBusy(false);
    }
  }

  String _formatAuthFailure(AuthFailure err) => switch (err.reason) {
    AuthFailureReason.invalidCredentials =>
      'Those credentials did not match. Please try again.',
    AuthFailureReason.userBlocked =>
      err.message ??
          'This account is currently disabled. Contact your school administrator.',
    AuthFailureReason.sessionExpired =>
      'Your session has expired. Sign in again.',
    AuthFailureReason.forbiddenContext =>
      err.message ?? 'School access was denied.',
    AuthFailureReason.networkError =>
      err.message ?? 'Could not reach the Aya server. Please try again.',
  };
}
