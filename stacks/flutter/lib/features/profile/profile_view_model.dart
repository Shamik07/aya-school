import 'dart:typed_data';

import 'package:stacked/stacked.dart';

import '../../core/auth/auth_api.dart';
import '../../core/diagnostics/diagnostics.dart';
import '../../core/profile/profile_api.dart';
import '../../core/profile/profile_models.dart';

class SelfProfileViewModel extends BaseViewModel {
  SelfProfileViewModel(this._authApi, this._profileApi, this._diagnostics);

  final AuthApi _authApi;
  final ProfileApi _profileApi;
  final Diagnostics _diagnostics;

  SelfProfile? profile;
  bool hasLoaded = false;
  bool isEditing = false;
  bool isSaving = false;
  String? errorMessage;
  String? actionMessage;

  Future<void> load() async {
    if (_authApi.currentSession == null) {
      errorMessage = 'Sign in to view your profile.';
      hasLoaded = true;
      notifyListeners();
      return;
    }
    errorMessage = null;
    setBusy(true);
    try {
      profile = await _profileApi.getSelfProfile();
      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stack) {
      errorMessage = 'Could not load your profile right now.';
      _diagnostics.recordError(DiagnosticEvent.opsReadFailed, error, stack);
    } finally {
      setBusy(false);
    }
  }

  void setEditing(bool editing) {
    isEditing = editing;
    actionMessage = null;
    notifyListeners();
  }

  Future<bool> saveProfile({
    required String fullName,
    String? phone,
    String? bio,
  }) async {
    isSaving = true;
    actionMessage = null;
    notifyListeners();
    try {
      profile = await _profileApi.updateSelfProfile(
        fullName: fullName,
        phone: phone,
        bio: bio,
      );
      isEditing = false;
      actionMessage = 'Profile updated.';
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } catch (error, stack) {
      actionMessage = 'Could not save profile changes.';
      _diagnostics.recordError(DiagnosticEvent.opsWriteFailed, error, stack);
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }

  Future<bool> uploadMedia({
    required String kind,
    required String filename,
    required Uint8List bytes,
  }) async {
    isSaving = true;
    actionMessage = null;
    notifyListeners();
    try {
      final uploaded = await _profileApi.uploadProfileMedia(
        kind: kind,
        filename: filename,
        bytes: bytes,
      );
      profile = await _profileApi.updateSelfProfile(
        avatarUrl: kind == 'avatar' ? uploaded.url : null,
        bannerUrl: kind == 'banner' ? uploaded.url : null,
      );
      actionMessage =
          kind == 'banner' ? 'Banner photo updated.' : 'Profile photo updated.';
      _diagnostics.record(DiagnosticEvent.opsWriteSucceeded);
      return true;
    } catch (error, stack) {
      actionMessage = 'Could not upload $kind photo.';
      _diagnostics.recordError(DiagnosticEvent.opsWriteFailed, error, stack);
      return false;
    } finally {
      isSaving = false;
      notifyListeners();
    }
  }
}

class UserProfileViewModel extends BaseViewModel {
  UserProfileViewModel(
    this._profileApi,
    this._diagnostics, {
    required this.schoolId,
    required this.primeId,
  });

  final ProfileApi _profileApi;
  final Diagnostics _diagnostics;
  final int schoolId;
  final int primeId;

  UserProfileDetail? detail;
  bool hasLoaded = false;
  bool isConnected = false;
  bool isBlockedLocally = false;
  String? errorMessage;

  Future<void> load() async {
    errorMessage = null;
    setBusy(true);
    try {
      detail = await _profileApi.getUserProfile(
        schoolId: schoolId,
        primeId: primeId,
      );
      hasLoaded = true;
      _diagnostics.record(DiagnosticEvent.opsReadSucceeded);
    } catch (error, stack) {
      errorMessage = 'Could not load this member profile.';
      _diagnostics.recordError(DiagnosticEvent.opsReadFailed, error, stack);
    } finally {
      setBusy(false);
    }
  }

  void toggleConnect() {
    if (detail == null || !detail!.canConnect) return;
    isConnected = !isConnected;
    notifyListeners();
  }

  void toggleBlock() {
    if (detail == null || !detail!.canBlock) return;
    isBlockedLocally = !isBlockedLocally;
    notifyListeners();
  }
}
