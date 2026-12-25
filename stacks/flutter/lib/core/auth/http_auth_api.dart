import 'package:flutter/foundation.dart';

import '../api/api_exception.dart';
import '../api/aya_api_client.dart';
import 'auth_api.dart';
import 'auth_failure.dart';
import 'session.dart';

/// REST/OpenAPI implementation of [AuthApi] backed by `/api/v1/auth/*` and `/api/v1/context/switch`.
final class HttpAuthApi implements AuthApi, OtpResendAuthApi, PairingAuthApi {
  HttpAuthApi(this._client) {
    _client.addSessionExpiredListener(clearCachedSession);
  }

  final AyaApiClient _client;
  final ValueNotifier<Session?> _sessionNotifier = ValueNotifier<Session?>(
    null,
  );
  final Map<int, String> _registrationEditTokens = <int, String>{};

  String? editTokenFor(int registrationId) =>
      _registrationEditTokens[registrationId];

  Session? get _session => _sessionNotifier.value;
  set _session(Session? next) => _sessionNotifier.value = next;

  void clearCachedSession() {
    _session = null;
  }

  /// Synchronously wipes the cached session and in-memory bearer token, then
  /// removes any persisted token without making a network request.
  Future<void> clearLocalSession() {
    _session = null;
    return _client.setToken(null);
  }

  @override
  Session? get currentSession => _session;

  @override
  ValueListenable<Session?> get sessionListenable => _sessionNotifier;

  @override
  Future<Session?> restoreSession() async {
    final token = await _client.readStoredToken();
    if (token == null || token.isEmpty) {
      _session = null;
      return null;
    }
    try {
      final res = await _client.getJson('/api/v1/auth/me');
      _session = _parseSession(res, expiresAt: _session?.expiresAt ?? '');
      return _session;
    } on ApiException catch (err) {
      if (err.isUnauthorized) {
        await _client.setToken(null);
        _session = null;
        return null;
      }
      rethrow;
    }
  }

  @override
  Future<Session> signIn({
    required String identifier,
    required String password,
  }) async {
    try {
      final res = await _client.postJson('/api/v1/auth/login', {
        'identifier': identifier.trim(),
        'password': password,
      }, requireAuth: false);
      return _activateLoginResponse(res);
    } on ApiException catch (err) {
      throw _mapAuthException(err);
    }
  }

  @override
  Future<Session> signInWithOidc({required String idToken}) async {
    try {
      final res = await _client.postJson('/api/v1/auth/oidc', {
        'id_token': idToken.trim(),
      }, requireAuth: false);
      return _activateLoginResponse(res);
    } on ApiException catch (err) {
      if (err.isServiceUnavailable || err.code == 'oidc_not_configured') {
        throw AuthFailure(
          AuthFailureReason.networkError,
          message:
              'Google Sign-In is not configured on this server (503 oidc_not_configured). Use email/password or Explore as Guest.',
        );
      }
      throw _mapAuthException(err);
    }
  }

  @override
  Future<Session> enterGuestExplorer({int? schoolId}) async {
    final storedToken = await _client.readStoredToken();
    if (_session != null && storedToken != null && storedToken.isNotEmpty) {
      return switchContext(
        schoolId: schoolId,
        role: AyaRole.guest,
        subRole: 'guest',
      );
    }
    await _client.setToken(null);
    final guestSession = Session(
      user: const UserSummary(userId: 0, name: 'Guest Explorer', email: ''),
      activeContext: ActiveContext(
        schoolId: schoolId,
        role: AyaRole.guest,
        subRole: 'guest',
        schoolName: 'Aya School Explorer',
      ),
      memberships: const <SchoolMembership>[],
    );
    _session = guestSession;
    return guestSession;
  }

  @override
  Future<RegistrationStage1Result> registerOrUpdateStage1({
    int? registrationId,
    required String name,
    String? email,
    String? phone,
    required String password,
    String? editToken,
  }) async {
    try {
      final cleanEmail = email?.trim() ?? '';
      final cleanPhone = phone?.trim() ?? '';
      final resolvedEditToken =
          (editToken != null && editToken.trim().isNotEmpty)
              ? editToken.trim()
              : (registrationId != null
                  ? _registrationEditTokens[registrationId]
                  : null);
      final res = await _client.postJson('/api/v1/auth/register', {
        if (registrationId != null && registrationId > 0)
          'registration_id': registrationId,
        if (registrationId != null &&
            registrationId > 0 &&
            resolvedEditToken != null &&
            resolvedEditToken.isNotEmpty)
          'edit_token': resolvedEditToken,
        'name': name.trim(),
        if (cleanEmail.isNotEmpty) 'email': cleanEmail,
        if (cleanPhone.isNotEmpty) 'phone': cleanPhone,
        'password': password,
      }, requireAuth: false);
      final parsed = RegistrationStage1Result.fromJson(res);
      final returnedToken = (res['edit_token'] as String?)?.trim();
      if (returnedToken != null && returnedToken.isNotEmpty) {
        _registrationEditTokens[parsed.registrationId] = returnedToken;
      }
      return parsed;
    } on ApiException catch (err) {
      throw AuthFailure(AuthFailureReason.networkError, message: err.message);
    }
  }

  @override
  Future<RegistrationStage1Result> registerStage1({
    required String name,
    String? email,
    String? phone,
    required String password,
  }) => registerOrUpdateStage1(
    name: name,
    email: email,
    phone: phone,
    password: password,
  );

  @override
  Future<RegistrationStage1Result> resendRegistrationOtp({
    required int registrationId,
  }) async {
    try {
      final res = await _client.postJson('/api/v1/auth/otp/resend', {
        'registration_id': registrationId,
      }, requireAuth: false);
      final parsed = RegistrationStage1Result.fromJson(res);
      final returnedToken = (res['edit_token'] as String?)?.trim();
      if (returnedToken != null && returnedToken.isNotEmpty) {
        _registrationEditTokens[parsed.registrationId] = returnedToken;
      }
      return parsed;
    } on ApiException catch (err) {
      throw AuthFailure(AuthFailureReason.networkError, message: err.message);
    }
  }

  @override
  Future<OtpVerifyResult> verifyRegistrationOtp({
    required int registrationId,
    required int challengeId,
    required String otp,
  }) async {
    try {
      final res = await _client.postJson('/api/v1/auth/otp/verify', {
        'registration_id': registrationId,
        'challenge_id': challengeId,
        'otp': otp.trim(),
      }, requireAuth: false);
      return OtpVerifyResult.fromJson(res);
    } on ApiException catch (err) {
      if (err.isUnauthorized) {
        throw AuthFailure(
          AuthFailureReason.invalidCredentials,
          message: err.message,
        );
      }
      throw AuthFailure(AuthFailureReason.networkError, message: err.message);
    }
  }

  @override
  Future<RegistrationCompleteResult> completeRegistration({
    required int registrationId,
    required String onboardingToken,
    required int schoolId,
    required AyaRole requestedRole,
    String? requestedSubRole,
    Map<String, dynamic>? metadata,
  }) async {
    try {
      final cleanSub = requestedSubRole?.trim() ?? '';
      final res = await _client.postJson('/api/v1/auth/register/complete', {
        'registration_id': registrationId,
        'onboarding_token': onboardingToken.trim(),
        'school_id': schoolId,
        'requested_role': requestedRole.wireValue,
        if (cleanSub.isNotEmpty) 'requested_sub_role': cleanSub,
        if (metadata != null && metadata.isNotEmpty) 'metadata': metadata,
      }, requireAuth: false);
      return RegistrationCompleteResult.fromJson(res);
    } on ApiException catch (err) {
      throw AuthFailure(AuthFailureReason.networkError, message: err.message);
    }
  }

  @override
  Future<Session> switchContext({
    int? schoolId,
    AyaRole? role,
    String? subRole,
    int? studentId,
  }) async {
    final active = _session;
    if (active == null) {
      throw const AuthFailure(AuthFailureReason.sessionExpired);
    }
    try {
      final cleanSub = subRole?.trim() ?? '';
      final res = await _client.postJson('/api/v1/context/switch', {
        if (schoolId != null) 'school_id': schoolId,
        if (role != null) 'role': role.wireValue,
        if (cleanSub.isNotEmpty) 'sub_role': cleanSub,
        if (studentId != null) 'student_id': studentId,
      });
      final rawContext = res['active_context'] as Map<String, dynamic>?;
      final rawChildren = res['linked_children'] as List<dynamic>?;
      final nextChildren =
          rawChildren == null
              ? active.linkedChildren
              : <ChildSummary>[
                for (final item in rawChildren)
                  ChildSummary.fromJson(item as Map<String, dynamic>),
              ];
      final nextContext =
          rawContext == null
              ? active.activeContext
              : _resolveContextNames(
                ActiveContext.fromJson(rawContext),
                active.memberships,
                nextChildren,
                active.user,
              );
      final updated = active.copyWith(
        activeContext: nextContext,
        linkedChildren: nextChildren,
      );
      _session = updated;
      return updated;
    } on ApiException catch (err) {
      if (err.isUnauthorized) {
        _session = null;
        throw AuthFailure(
          AuthFailureReason.sessionExpired,
          message: err.message,
        );
      }
      if (err.isForbidden) {
        throw AuthFailure(
          AuthFailureReason.forbiddenContext,
          message: err.message,
        );
      }
      throw AuthFailure(AuthFailureReason.networkError, message: err.message);
    }
  }

  @override
  Future<PairingTokenResult> createPairingToken({
    required String purpose,
    int? targetPrimeId,
  }) async {
    try {
      final res = await _client.postJson('/api/v1/auth/pair/create', {
        'purpose': purpose.trim(),
        if (targetPrimeId != null) 'target_prime_id': targetPrimeId,
      });
      return PairingTokenResult.fromJson(res);
    } on ApiException catch (err) {
      if (err.isUnauthorized) {
        _session = null;
        throw AuthFailure(
          AuthFailureReason.sessionExpired,
          message: err.message,
        );
      }
      if (err.isForbidden) {
        throw AuthFailure(
          AuthFailureReason.forbiddenContext,
          message: err.message,
        );
      }
      throw AuthFailure(AuthFailureReason.networkError, message: err.message);
    }
  }

  @override
  Future<Session> exchangePairingToken({required String pairingToken}) async {
    final cleanToken = pairingToken.trim();
    if (cleanToken.isEmpty) {
      throw const AuthFailure(
        AuthFailureReason.invalidCredentials,
        message: 'Pairing token is missing or invalid.',
      );
    }
    try {
      final res = await _client.postJson('/api/v1/auth/pair/exchange', {
        'pairing_token': cleanToken,
      }, requireAuth: false);
      return _activateLoginResponse(res);
    } on ApiException catch (err) {
      throw _mapAuthException(err);
    }
  }

  @override
  Future<void> revokePairingToken({required int pairingId}) async {
    try {
      await _client.postJson(
        '/api/v1/auth/pair/$pairingId/revoke',
        const <String, dynamic>{},
      );
    } on ApiException catch (err) {
      if (err.isUnauthorized) {
        _session = null;
        throw AuthFailure(
          AuthFailureReason.sessionExpired,
          message: err.message,
        );
      }
      if (err.isForbidden) {
        throw AuthFailure(
          AuthFailureReason.forbiddenContext,
          message: err.message,
        );
      }
      throw AuthFailure(AuthFailureReason.networkError, message: err.message);
    }
  }

  /// Marks the active in-memory session as entered via the Sample Picker.
  /// Ephemeral client-side flag; always cleared on manual login or sign-out.
  void setSamplePersona(bool value) {
    final current = _session;
    if (current == null || current.isSamplePersona == value) return;
    _session = current.copyWith(isSamplePersona: value);
  }

  @override
  Future<void> signOut() async {
    try {
      if (await _client.readStoredToken() != null) {
        await _client.postJson(
          '/api/v1/auth/logout',
          const <String, dynamic>{},
        );
      }
    } on ApiException catch (err) {
      if (!err.isUnauthorized) {
        rethrow;
      }
    } finally {
      _session = null;
      await _client.setToken(null);
    }
  }

  Future<Session> _activateLoginResponse(Map<String, dynamic> res) async {
    final token = (res['access_token'] as String?) ?? '';
    if (token.isEmpty) {
      throw const AuthFailure(
        AuthFailureReason.networkError,
        message: 'Server returned an incomplete login response.',
      );
    }
    await _client.setToken(token);
    var parsed = _parseSession(
      res,
      expiresAt: (res['expires_at'] as String?) ?? '',
    );
    _session = parsed;
    final rawContext = res['active_context'] as Map<String, dynamic>?;
    final rawWireRole = rawContext?['role'] ?? rawContext?['active_role'];
    // Only auto-switch when wire role is explicitly null (multi-school login).
    // Unknown non-empty strings must remain fail-closed as AyaRole.unknown.
    if (rawWireRole == null && parsed.memberships.isNotEmpty) {
      final first = parsed.memberships.first;
      final targetRole =
          first.defaultRole ??
          (first.roles.isNotEmpty ? first.roles.first : null);
      if (targetRole != null && targetRole.isKnown) {
        parsed = await switchContext(
          schoolId: first.schoolId,
          role: targetRole,
        );
      }
    }
    if (res['linked_children'] == null &&
        parsed.activeContext.role == AyaRole.guardian) {
      final me = await _client.getJson('/api/v1/auth/me');
      parsed = _parseSession(me, expiresAt: parsed.expiresAt);
    }
    _session = parsed;
    return parsed;
  }

  AuthFailure _mapAuthException(ApiException err) {
    if (err.isUnauthorized) {
      return AuthFailure(
        AuthFailureReason.invalidCredentials,
        message: err.message,
      );
    }
    if (err.isForbidden && err.code == 'user_blocked') {
      final contact = (err.details['school_contact'] as String?)?.trim();
      return AuthFailure(
        AuthFailureReason.userBlocked,
        message: err.message,
        schoolContact: (contact != null && contact.isNotEmpty) ? contact : null,
      );
    }
    return AuthFailure(AuthFailureReason.networkError, message: err.message);
  }

  Session _parseSession(
    Map<String, dynamic> json, {
    required String expiresAt,
  }) {
    final userRaw =
        json['user'] as Map<String, dynamic>? ?? const <String, dynamic>{};
    final contextRaw =
        json['active_context'] as Map<String, dynamic>? ??
        const <String, dynamic>{};
    final membershipsRaw =
        json['memberships'] as List<dynamic>? ?? const <dynamic>[];
    final childrenRaw =
        json['linked_children'] as List<dynamic>? ?? const <dynamic>[];

    final user = UserSummary.fromJson(userRaw);
    final memberships = <SchoolMembership>[
      for (final item in membershipsRaw)
        SchoolMembership.fromJson(item as Map<String, dynamic>),
    ];
    final linkedChildren = <ChildSummary>[
      for (final item in childrenRaw)
        ChildSummary.fromJson(item as Map<String, dynamic>),
    ];
    final activeContext = _resolveContextNames(
      ActiveContext.fromJson(contextRaw),
      memberships,
      linkedChildren,
      user,
    );

    return Session(
      user: user,
      activeContext: activeContext,
      memberships: memberships,
      linkedChildren: linkedChildren,
      expiresAt: expiresAt,
      userBlocked: user.userBlocked,
      userBlockedMessage: user.userBlockedMessage,
      schoolContact: user.schoolContact,
    );
  }

  ActiveContext _resolveContextNames(
    ActiveContext raw,
    List<SchoolMembership> memberships,
    List<ChildSummary> linkedChildren,
    UserSummary user,
  ) {
    var schoolName = raw.schoolName;
    if (schoolName.isEmpty) {
      for (final m in memberships) {
        if (m.schoolId == raw.schoolId) {
          schoolName = m.schoolName;
          break;
        }
      }
    }
    var studentName = raw.studentName;
    if ((studentName == null || studentName.isEmpty) && raw.studentId != null) {
      for (final c in linkedChildren) {
        if (c.studentId == raw.studentId) {
          studentName = c.fullName;
          break;
        }
      }
      if ((studentName == null || studentName.isEmpty) &&
          (raw.role == AyaRole.student || raw.role == AyaRole.juniorKids)) {
        studentName = user.name;
      }
    }
    return raw.copyWith(schoolName: schoolName, studentName: studentName);
  }
}
