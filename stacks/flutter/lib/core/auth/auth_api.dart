import 'package:flutter/foundation.dart';

import 'session.dart';

final class RegistrationStage1Result {
  const RegistrationStage1Result({
    required this.registrationId,
    required this.userId,
    required this.stage,
    required this.challengeId,
    required this.channel,
    required this.maskedDestination,
    this.expiresAt = '',
    this.syntheticOtpHint,
    this.editToken,
  });

  final int registrationId;
  final int userId;
  final String stage;
  final int challengeId;
  final String channel;
  final String maskedDestination;
  final String expiresAt;
  final String? syntheticOtpHint;
  final String? editToken;

  factory RegistrationStage1Result.fromJson(Map<String, dynamic> json) {
    final hint = (json['synthetic_otp_hint'] as String?)?.trim();
    final rawEditToken = (json['edit_token'] as String?)?.trim();
    return RegistrationStage1Result(
      registrationId: _readInt(json['registration_id']),
      userId: _readInt(json['user_id']),
      stage: (json['stage'] as String?) ?? 'account_created',
      challengeId: _readInt(json['challenge_id']),
      channel: (json['channel'] as String?) ?? 'email',
      maskedDestination:
          (json['masked_destination'] as String?) ??
          (json['destination'] as String?) ??
          '',
      expiresAt: (json['expires_at'] as String?) ?? '',
      syntheticOtpHint: (hint != null && hint.isNotEmpty) ? hint : null,
      editToken:
          (rawEditToken != null && rawEditToken.isNotEmpty)
              ? rawEditToken
              : null,
    );
  }
}

final class OtpVerifyResult {
  const OtpVerifyResult({
    required this.registrationId,
    required this.stage,
    required this.verified,
    required this.onboardingToken,
  });

  final int registrationId;
  final String stage;
  final bool verified;
  final String onboardingToken;

  factory OtpVerifyResult.fromJson(Map<String, dynamic> json) =>
      OtpVerifyResult(
        registrationId: _readInt(json['registration_id']),
        stage: (json['stage'] as String?) ?? 'otp_verified',
        verified:
            json['verified'] == true ||
            json['verified'] == 1 ||
            json['otp_verified'] == true ||
            json['otp_verified'] == 1,
        onboardingToken: (json['onboarding_token'] as String?) ?? '',
      );
}

final class RegistrationCompleteResult {
  const RegistrationCompleteResult({
    required this.registrationId,
    required this.stage,
    required this.schoolId,
    required this.requestedRole,
    this.requestedSubRole,
    this.message = '',
  });

  final int registrationId;
  final String stage;
  final int schoolId;
  final AyaRole requestedRole;
  final String? requestedSubRole;
  final String message;

  factory RegistrationCompleteResult.fromJson(Map<String, dynamic> json) =>
      RegistrationCompleteResult(
        registrationId: _readInt(json['registration_id']),
        stage: (json['stage'] as String?) ?? 'school_role_selected',
        schoolId: _readInt(json['school_id']),
        requestedRole: AyaRole.fromWire(json['requested_role'] as String?),
        requestedSubRole: (json['requested_sub_role'] as String?)?.trim(),
        message:
            (json['message'] as String?) ??
            'Your account request is pending school administrator approval.',
      );
}

typedef RegistrationSubmission = RegistrationStage1Result;

final class PairingTokenResult {
  const PairingTokenResult({
    required this.pairingId,
    required this.pairingToken,
    required this.purpose,
    required this.expiresAt,
    this.serverUrl = '',
  });

  final int pairingId;
  final String pairingToken;
  final String purpose;
  final String expiresAt;
  final String serverUrl;

  factory PairingTokenResult.fromJson(Map<String, dynamic> json) =>
      PairingTokenResult(
        pairingId: _readInt(json['pairing_id']),
        pairingToken: (json['pairing_token'] as String?)?.trim() ?? '',
        purpose: (json['purpose'] as String?)?.trim() ?? 'self_device',
        expiresAt: (json['expires_at'] as String?)?.trim() ?? '',
        serverUrl: (json['server_url'] as String?)?.trim() ?? '',
      );
}

abstract interface class AuthApi {
  Session? get currentSession;

  ValueListenable<Session?> get sessionListenable;

  Future<Session?> restoreSession();

  Future<Session> signIn({
    required String identifier,
    required String password,
  });

  Future<Session> signInWithOidc({required String idToken});

  Future<Session> enterGuestExplorer({int? schoolId});

  Future<RegistrationStage1Result> registerStage1({
    required String name,
    String? email,
    String? phone,
    required String password,
  });

  Future<OtpVerifyResult> verifyRegistrationOtp({
    required int registrationId,
    required int challengeId,
    required String otp,
  });

  Future<RegistrationCompleteResult> completeRegistration({
    required int registrationId,
    required String onboardingToken,
    required int schoolId,
    required AyaRole requestedRole,
    String? requestedSubRole,
    Map<String, dynamic>? metadata,
  });

  Future<Session> switchContext({
    int? schoolId,
    AyaRole? role,
    String? subRole,
    int? studentId,
  });

  Future<void> signOut();
}

/// Optional capability interface for [AuthApi] implementations that support
/// OTP resend and in-place Stage 1 pending registration updates.
abstract interface class OtpResendAuthApi {
  Future<RegistrationStage1Result> resendRegistrationOtp({
    required int registrationId,
  });

  Future<RegistrationStage1Result> registerOrUpdateStage1({
    int? registrationId,
    String? editToken,
    required String name,
    String? email,
    String? phone,
    required String password,
  });
}

extension AuthApiOtpExtension on AuthApi {
  Future<RegistrationStage1Result> resendRegistrationOtp({
    required int registrationId,
  }) {
    final self = this;
    if (self is OtpResendAuthApi) {
      return (self as OtpResendAuthApi).resendRegistrationOtp(
        registrationId: registrationId,
      );
    }
    throw UnimplementedError(
      'resendRegistrationOtp is not implemented by $runtimeType.',
    );
  }

  Future<RegistrationStage1Result> registerOrUpdateStage1({
    int? registrationId,
    String? editToken,
    required String name,
    String? email,
    String? phone,
    required String password,
  }) {
    final self = this;
    if (self is OtpResendAuthApi) {
      return (self as OtpResendAuthApi).registerOrUpdateStage1(
        registrationId: registrationId,
        editToken: editToken,
        name: name,
        email: email,
        phone: phone,
        password: password,
      );
    }
    return registerStage1(
      name: name,
      email: email,
      phone: phone,
      password: password,
    );
  }
}

/// Optional capability interface for [AuthApi] implementations that support
/// short-lived single-use device pairing & onboarding QR tokens.
abstract interface class PairingAuthApi {
  Future<PairingTokenResult> createPairingToken({
    required String purpose,
    int? targetPrimeId,
  });

  Future<Session> exchangePairingToken({required String pairingToken});

  Future<void> revokePairingToken({required int pairingId});
}

extension AuthApiPairingExtension on AuthApi {
  Future<PairingTokenResult> createPairingToken({
    required String purpose,
    int? targetPrimeId,
  }) {
    final self = this;
    if (self is PairingAuthApi) {
      return (self as PairingAuthApi).createPairingToken(
        purpose: purpose,
        targetPrimeId: targetPrimeId,
      );
    }
    throw UnimplementedError(
      'createPairingToken is not implemented by $runtimeType.',
    );
  }

  Future<Session> exchangePairingToken({required String pairingToken}) {
    final self = this;
    if (self is PairingAuthApi) {
      return (self as PairingAuthApi).exchangePairingToken(
        pairingToken: pairingToken,
      );
    }
    throw UnimplementedError(
      'exchangePairingToken is not implemented by $runtimeType.',
    );
  }

  Future<void> revokePairingToken({required int pairingId}) {
    final self = this;
    if (self is PairingAuthApi) {
      return (self as PairingAuthApi).revokePairingToken(pairingId: pairingId);
    }
    throw UnimplementedError(
      'revokePairingToken is not implemented by $runtimeType.',
    );
  }
}

int _readInt(Object? raw) {
  if (raw is int) return raw;
  if (raw is num) return raw.toInt();
  if (raw is String) return int.tryParse(raw.trim()) ?? 0;
  return 0;
}
