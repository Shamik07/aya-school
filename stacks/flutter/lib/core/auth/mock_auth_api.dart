import 'package:flutter/foundation.dart';

import 'auth_api.dart';
import 'auth_failure.dart';
import 'session.dart';

/// Explicit dev-only mock authentication backed by `01_demo_school.sql` synthetic accounts.
final class MockAuthApi implements AuthApi, OtpResendAuthApi, PairingAuthApi {
  MockAuthApi({this.latency = Duration.zero, this.simulateOidcDisabled = false})
    : _registrationRecords = <Map<String, dynamic>>[
        {
          'registration_id': 901,
          'user_id': 901,
          'user_name': 'Neha Verma',
          'user_email': 'neha.parent@aya.example.test',
          'user_phone': '+910000000091',
          'otp_verified': true,
          'stage': 'school_role_selected',
          'status': 'pending_approval',
          'school_id': 1,
          'requested_role': 'guardian',
          'requested_sub_role': 'guardian_type_a',
          'created_at': '2026-12-20T08:00:00Z',
          'updated_at': '2026-12-20T08:05:00Z',
        },
      ];

  static const demoPassword = 'AyaDemo!2026';
  static const syntheticOtp = '246810';

  static const juniorIdentifier = 'junior.aarav@aya.example.test';
  static const studentIdentifier = 'student.asha@aya.example.test';
  static const guardianIdentifier = 'guardian.meera@aya.example.test';
  static const teacherIdentifier = 'teacher.kabir@aya.example.test';
  static const subjectTeacherIdentifier = 'teacher.subject@aya.example.test';
  static const staffRegistrarIdentifier = 'staff.registrar@aya.example.test';
  static const staffHrIdentifier = 'staff.hr@aya.example.test';
  static const staffAccountsIdentifier = 'staff.accounts@aya.example.test';
  static const staffTransportIdentifier = 'staff.transport@aya.example.test';
  static const principalIdentifier = 'principal.nair@aya.example.test';
  static const adminIdentifier = 'admin.dev@aya.example.test';
  static const trusteeIdentifier = 'trustee.kulkarni@aya.example.test';
  static const alumniIdentifier = 'alumni.sana@aya.example.test';
  static const guestIdentifier = 'guest.visitor@aya.example.test';
  static const founderIdentifier = 'founder.main@aya.example.test';

  final Duration latency;
  final bool simulateOidcDisabled;
  final ValueNotifier<Session?> _sessionNotifier = ValueNotifier<Session?>(
    null,
  );
  final Map<String, Session> _dynamicSessions = <String, Session>{};
  final Map<String, String> _dynamicPasswords = <String, String>{};
  final List<Map<String, dynamic>> _registrationRecords;
  final Map<String, _MockPairingRecord> _pairingTokens =
      <String, _MockPairingRecord>{};
  int _nextRegId = 902;
  int _nextChallengeId = 1000;
  int _nextPairingId = 500;

  List<Map<String, dynamic>> get registrationRecords => _registrationRecords;

  @override
  Session? get currentSession => _sessionNotifier.value;

  @override
  ValueListenable<Session?> get sessionListenable => _sessionNotifier;

  @override
  Future<Session?> restoreSession() =>
      SynchronousFuture<Session?>(_sessionNotifier.value);

  /// Marks the active in-memory session as entered via the Sample Picker.
  /// Ephemeral client-side flag; always cleared on manual login or sign-out.
  void setSamplePersona(bool value) {
    final current = _sessionNotifier.value;
    if (current == null || current.isSamplePersona == value) return;
    _sessionNotifier.value = current.copyWith(isSamplePersona: value);
  }

  @override
  Future<Session> signIn({
    required String identifier,
    required String password,
  }) async {
    await _wait();
    final normalized = identifier.trim().toLowerCase();
    final dynamicPw = _dynamicPasswords[normalized];
    if (dynamicPw != null) {
      if (password != dynamicPw) {
        throw const AuthFailure(AuthFailureReason.invalidCredentials);
      }
      final dynSession = _dynamicSessions[normalized];
      if (dynSession == null) {
        throw const AuthFailure(
          AuthFailureReason.forbiddenContext,
          message: 'Your registration is still awaiting school approval.',
        );
      }
      _sessionNotifier.value = dynSession;
      return dynSession;
    }

    if (password != demoPassword) {
      throw const AuthFailure(AuthFailureReason.invalidCredentials);
    }
    final matched = _sessionsByIdentifier[normalized];
    if (matched == null) {
      throw const AuthFailure(AuthFailureReason.invalidCredentials);
    }
    _sessionNotifier.value = matched;
    return matched;
  }

  @override
  Future<Session> signInWithOidc({required String idToken}) async {
    await _wait();
    final clean = idToken.trim();
    if (simulateOidcDisabled ||
        clean == '503' ||
        clean == 'oidc_not_configured') {
      throw const AuthFailure(
        AuthFailureReason.networkError,
        message:
            'Google Sign-In is not configured on this server (503 oidc_not_configured). Use email/password or Explore as Guest.',
      );
    }
    if (clean.isEmpty) {
      throw const AuthFailure(
        AuthFailureReason.invalidCredentials,
        message: 'Provide a valid Google OIDC ID token.',
      );
    }
    var targetEmail = teacherIdentifier;
    if (clean.startsWith('demo-google:')) {
      targetEmail = clean.substring('demo-google:'.length).trim().toLowerCase();
    } else if (_sessionsByIdentifier.containsKey(clean.toLowerCase())) {
      targetEmail = clean.toLowerCase();
    } else if (clean != 'demo-google-token') {
      throw const AuthFailure(
        AuthFailureReason.invalidCredentials,
        message: 'No Aya account matches that Google identity.',
      );
    }
    final matched = _sessionsByIdentifier[targetEmail];
    if (matched == null) {
      throw const AuthFailure(
        AuthFailureReason.invalidCredentials,
        message: 'No Aya account matches that Google identity.',
      );
    }
    _sessionNotifier.value = matched;
    return matched;
  }

  @override
  Future<Session> enterGuestExplorer({int? schoolId}) async {
    await _wait();
    final base = _sessionsByIdentifier[guestIdentifier]!;
    final updated = base.copyWith(
      activeContext: base.activeContext.copyWith(
        schoolId: schoolId,
        schoolName:
            schoolId == 2
                ? 'Aya Vidyavihar Campus'
                : schoolId == 1
                ? 'Aya Demo Academy'
                : 'Aya School Explorer',
      ),
    );
    _sessionNotifier.value = updated;
    return updated;
  }

  @override
  Future<RegistrationStage1Result> registerOrUpdateStage1({
    int? registrationId,
    String? editToken,
    required String name,
    String? email,
    String? phone,
    required String password,
  }) => registerStage1(
    registrationId: registrationId,
    editToken: editToken,
    name: name,
    email: email,
    phone: phone,
    password: password,
  );

  @override
  Future<RegistrationStage1Result> registerStage1({
    required String name,
    String? email,
    String? phone,
    required String password,
    int? registrationId,
    String? editToken,
  }) async {
    await _wait();
    final cleanName = name.trim();
    final cleanEmail = (email ?? '').trim().toLowerCase();
    final cleanPhone = (phone ?? '').trim();
    if (cleanName.isEmpty) {
      throw const AuthFailure(
        AuthFailureReason.networkError,
        message: 'Full name is required.',
      );
    }
    if (cleanEmail.isEmpty && cleanPhone.isEmpty) {
      throw const AuthFailure(
        AuthFailureReason.networkError,
        message: 'Email or phone number is required.',
      );
    }
    if (password.length < 8) {
      throw const AuthFailure(
        AuthFailureReason.networkError,
        message: 'Password must be at least 8 characters.',
      );
    }

    final channel = cleanEmail.isNotEmpty ? 'email' : 'sms';
    final destination = cleanEmail.isNotEmpty ? cleanEmail : cleanPhone;

    Map<String, dynamic>? existing;
    if (registrationId != null && registrationId > 0) {
      for (final record in _registrationRecords) {
        if (record['registration_id'] == registrationId) {
          existing = record;
          break;
        }
      }
      if (existing == null) {
        throw const AuthFailure(
          AuthFailureReason.networkError,
          message: 'Registration session not found.',
        );
      }
      if (existing['otp_verified'] == true) {
        throw const AuthFailure(
          AuthFailureReason.forbiddenContext,
          message: 'This registration is already verified.',
        );
      }
    } else {
      for (final record in _registrationRecords) {
        if (record['otp_verified'] == true) continue;
        final recEmail = (record['user_email'] as String?)?.toLowerCase() ?? '';
        final recPhone = (record['user_phone'] as String?) ?? '';
        if ((cleanEmail.isNotEmpty && recEmail == cleanEmail) ||
            (cleanPhone.isNotEmpty && recPhone == cleanPhone)) {
          existing = record;
          break;
        }
      }
    }

    if (existing != null) {
      final oldEmail = (existing['user_email'] as String?)?.toLowerCase() ?? '';
      final oldPhone = (existing['user_phone'] as String?) ?? '';
      final existingRegId = existing['registration_id'] as int;
      final existingEditToken =
          (existing['edit_token'] as String?) ?? 'mock-edit-$existingRegId';
      final contactChanged = cleanEmail != oldEmail || cleanPhone != oldPhone;
      if (registrationId != null &&
          registrationId > 0 &&
          contactChanged &&
          (editToken == null || editToken.trim() != existingEditToken)) {
        throw const AuthFailure(
          AuthFailureReason.forbiddenContext,
          message: 'Valid edit token is required to change email or phone.',
        );
      }
      final oldDestination = oldEmail.isNotEmpty ? oldEmail : oldPhone;
      if (oldDestination.isNotEmpty && oldDestination != destination) {
        _dynamicPasswords.remove(oldDestination);
      }
      final challengeId = _nextChallengeId++;
      existing['challenge_id'] = challengeId;
      existing['user_name'] = cleanName;
      existing['user_email'] = cleanEmail.isNotEmpty ? cleanEmail : null;
      existing['user_phone'] = cleanPhone.isNotEmpty ? cleanPhone : null;
      existing['edit_token'] = existingEditToken;
      existing['stage'] = 'account_created';
      existing['updated_at'] = '2026-12-20T10:01:00Z';
      _dynamicPasswords[destination] = password;
      final existingUserId = (existing['user_id'] as int?) ?? existingRegId;
      return RegistrationStage1Result(
        registrationId: existingRegId,
        userId: existingUserId,
        stage: 'account_created',
        challengeId: challengeId,
        channel: channel,
        maskedDestination: destination,
        expiresAt: '2026-12-20T10:15:00Z',
        syntheticOtpHint: syntheticOtp,
        editToken: existingEditToken,
      );
    }

    final regId = _nextRegId++;
    final challengeId = _nextChallengeId++;
    final mockEditToken = 'mock-edit-$regId';
    _dynamicPasswords[destination] = password;
    _registrationRecords.insert(0, {
      'registration_id': regId,
      'challenge_id': challengeId,
      'user_id': regId,
      'user_name': cleanName,
      'user_email': cleanEmail.isNotEmpty ? cleanEmail : null,
      'user_phone': cleanPhone.isNotEmpty ? cleanPhone : null,
      'edit_token': mockEditToken,
      'otp_verified': false,
      'stage': 'account_created',
      'status': 'incomplete',
      'school_id': null,
      'requested_role': null,
      'requested_sub_role': null,
      'created_at': '2026-12-20T10:00:00Z',
      'updated_at': '2026-12-20T10:00:00Z',
    });
    return RegistrationStage1Result(
      registrationId: regId,
      userId: regId,
      stage: 'account_created',
      challengeId: challengeId,
      channel: channel,
      maskedDestination: destination,
      expiresAt: '2026-12-20T10:15:00Z',
      syntheticOtpHint: syntheticOtp,
      editToken: mockEditToken,
    );
  }

  @override
  Future<RegistrationStage1Result> resendRegistrationOtp({
    required int registrationId,
  }) async {
    await _wait();
    final record = _registrationRecords.firstWhere(
      (r) => r['registration_id'] == registrationId,
      orElse:
          () =>
              throw const AuthFailure(
                AuthFailureReason.networkError,
                message: 'Registration session not found.',
              ),
    );
    if (record['otp_verified'] == true) {
      throw const AuthFailure(
        AuthFailureReason.forbiddenContext,
        message: 'OTP has already been verified for this registration.',
      );
    }
    final email = (record['user_email'] as String?)?.trim() ?? '';
    final phone = (record['user_phone'] as String?)?.trim() ?? '';
    final channel = email.isNotEmpty ? 'email' : 'sms';
    final destination = email.isNotEmpty ? email : phone;
    final challengeId = _nextChallengeId++;
    record['challenge_id'] = challengeId;
    record['updated_at'] = '2026-12-20T10:01:30Z';
    return RegistrationStage1Result(
      registrationId: registrationId,
      userId: (record['user_id'] as int?) ?? registrationId,
      stage: 'otp_resent',
      challengeId: challengeId,
      channel: channel,
      maskedDestination: destination,
      expiresAt: '2026-12-20T10:15:00Z',
      syntheticOtpHint: syntheticOtp,
      editToken:
          (record['edit_token'] as String?) ?? 'mock-edit-$registrationId',
    );
  }

  @override
  Future<OtpVerifyResult> verifyRegistrationOtp({
    required int registrationId,
    required int challengeId,
    required String otp,
  }) async {
    await _wait();
    if (otp.trim() != syntheticOtp) {
      throw const AuthFailure(
        AuthFailureReason.invalidCredentials,
        message: 'Invalid 6-digit OTP code.',
      );
    }
    final record = _registrationRecords.firstWhere(
      (r) => r['registration_id'] == registrationId,
      orElse:
          () =>
              throw const AuthFailure(
                AuthFailureReason.networkError,
                message: 'Registration session not found.',
              ),
    );
    record['otp_verified'] = true;
    record['stage'] = 'otp_verified';
    record['updated_at'] = '2026-12-20T10:02:00Z';
    return OtpVerifyResult(
      registrationId: registrationId,
      stage: 'otp_verified',
      verified: true,
      onboardingToken: 'mock-onboard-$registrationId',
    );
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
    await _wait();
    final record = _registrationRecords.firstWhere(
      (r) => r['registration_id'] == registrationId,
      orElse:
          () =>
              throw const AuthFailure(
                AuthFailureReason.networkError,
                message: 'Registration session not found.',
              ),
    );
    if (record['otp_verified'] != true) {
      throw const AuthFailure(
        AuthFailureReason.forbiddenContext,
        message: 'Verify OTP before selecting school and role.',
      );
    }
    final sub =
        (requestedSubRole != null && requestedSubRole.trim().isNotEmpty)
            ? requestedSubRole.trim()
            : _defaultSubRole(requestedRole);
    record['school_id'] = schoolId;
    record['requested_role'] = requestedRole.wireValue;
    record['requested_sub_role'] = sub;
    record['stage'] = 'school_role_selected';
    record['status'] = 'pending_approval';
    record['metadata'] = metadata;
    record['updated_at'] = '2026-12-20T10:04:00Z';
    return RegistrationCompleteResult(
      registrationId: registrationId,
      stage: 'school_role_selected',
      schoolId: schoolId,
      requestedRole: requestedRole,
      requestedSubRole: sub,
      message:
          'Your request has been sent to the school administrator for approval.',
    );
  }

  /// Provisions a session for an approved mock registration so the user can sign in.
  void activateApprovedMockRegistration(Map<String, dynamic> record) {
    final email = (record['user_email'] as String?)?.toLowerCase() ?? '';
    final phone = (record['user_phone'] as String?) ?? '';
    final key = email.isNotEmpty ? email : phone;
    if (key.isEmpty) return;
    final rawSchoolId = record['school_id'];
    final schoolId =
        rawSchoolId is int
            ? rawSchoolId
            : (rawSchoolId is num
                ? rawSchoolId.toInt()
                : int.tryParse(rawSchoolId?.toString() ?? ''));
    if (schoolId == null || schoolId <= 0) return;
    final schoolName =
        schoolId == 2
            ? 'Aya Vidyavihar Campus'
            : schoolId == 1
            ? 'Aya Demo Academy'
            : 'School #$schoolId';
    final role = AyaRole.fromWire(record['requested_role'] as String?);
    final subRole =
        (record['requested_sub_role'] as String?) ?? _defaultSubRole(role);
    final userId = (record['user_id'] as int?) ?? 999;
    final name = (record['user_name'] as String?) ?? 'Approved Member';
    final dept = _resolveDepartmentScope(role, subRole);
    _dynamicSessions[key] = Session(
      user: UserSummary(userId: userId, name: name, email: email, phone: phone),
      activeContext: ActiveContext(
        schoolId: schoolId,
        schoolName: schoolName,
        primeId: userId,
        role: role,
        subRole: subRole,
        departmentScope: dept,
        studentId: (role.isStudentOrGuardian && schoolId == 1) ? 1001 : null,
        studentName:
            (role.isStudentOrGuardian && schoolId == 1) ? 'Asha Patel' : null,
      ),
      memberships: [
        SchoolMembership(
          schoolId: schoolId,
          schoolName: schoolName,
          primeId: userId,
          roles: [role],
          defaultRole: role,
          subRoles: {role: subRole},
          defaultSubRole: subRole,
          departmentScope: dept,
        ),
      ],
      linkedChildren:
          (role == AyaRole.guardian && schoolId == 1)
              ? _school1GuardianChildren
              : const [],
      expiresAt: '2026-12-21T00:00:00Z',
    );
  }

  @override
  Future<Session> switchContext({
    int? schoolId,
    AyaRole? role,
    String? subRole,
    int? studentId,
  }) async {
    await _wait();
    final active = _sessionNotifier.value;
    if (active == null) {
      throw const AuthFailure(AuthFailureReason.sessionExpired);
    }

    if (role == AyaRole.guest) {
      final updated = active.copyWith(
        activeContext: ActiveContext(
          schoolId: schoolId,
          schoolName:
              schoolId == 2
                  ? 'Aya Vidyavihar Campus'
                  : schoolId == 1
                  ? 'Aya Demo Academy'
                  : 'Aya School Explorer',
          role: AyaRole.guest,
          subRole: 'guest',
        ),
        linkedChildren: const <ChildSummary>[],
      );
      _sessionNotifier.value = updated;
      return updated;
    }

    final isGlobalFounder =
        active.activeContext.role == AyaRole.mainAdmin ||
        active.memberships.any((m) => m.roles.contains(AyaRole.mainAdmin));

    final targetSchoolId = schoolId ?? active.activeContext.schoolId;
    if (targetSchoolId == null || targetSchoolId <= 0) {
      throw const AuthFailure(
        AuthFailureReason.forbiddenContext,
        message: 'Select a school first.',
      );
    }

    var membership =
        active.memberships
            .where((m) => m.schoolId == targetSchoolId)
            .firstOrNull;
    if (membership == null && isGlobalFounder) {
      membership = SchoolMembership(
        schoolId: targetSchoolId,
        schoolName:
            targetSchoolId == 2 ? 'Aya Vidyavihar Campus' : 'Aya Demo Academy',
        primeId: active.activeContext.primeId ?? 199,
        roles: const [AyaRole.mainAdmin, AyaRole.schoolAdmin],
        defaultRole: AyaRole.mainAdmin,
      );
    }
    if (membership == null) {
      throw const AuthFailure(
        AuthFailureReason.forbiddenContext,
        message: 'You do not belong to that school.',
      );
    }

    final targetRole =
        role ??
        (membership.roles.contains(active.activeContext.role)
            ? active.activeContext.role
            : membership.roles.first);
    if (!membership.roles.contains(targetRole) &&
        !(isGlobalFounder && targetRole == AyaRole.mainAdmin)) {
      throw const AuthFailure(
        AuthFailureReason.forbiddenContext,
        message: 'That role is not active in this school.',
      );
    }

    final resolvedSubRole =
        (subRole != null && subRole.trim().isNotEmpty)
            ? subRole.trim().toLowerCase()
            : (targetRole == active.activeContext.role &&
                    active.activeContext.subRole != null
                ? active.activeContext.subRole!
                : _firstSubRole(membership.subRoleFor(targetRole)) ??
                    _defaultSubRole(targetRole));

    final availableChildren =
        targetSchoolId == 1 && targetRole == AyaRole.guardian
            ? _school1GuardianChildren
            : targetSchoolId == 1 && targetRole == AyaRole.juniorKids
            ? (active.user.userId == 100
                ? _school1JuniorKidsChildren
                : _school1GuardianChildren)
            : const <ChildSummary>[];

    int? nextStudentId;
    String? nextStudentName;
    if (targetRole == AyaRole.guardian) {
      final requestedId = studentId ?? active.activeContext.studentId;
      final matchedChild =
          availableChildren
              .where((c) => c.studentId == requestedId)
              .firstOrNull ??
          availableChildren.firstOrNull;
      if (studentId != null &&
          !availableChildren.any((c) => c.studentId == studentId)) {
        throw const AuthFailure(
          AuthFailureReason.forbiddenContext,
          message: 'Student is not linked to this guardian account.',
        );
      }
      nextStudentId = matchedChild?.studentId;
      nextStudentName = matchedChild?.fullName;
    } else if (targetRole == AyaRole.student ||
        targetRole == AyaRole.juniorKids) {
      nextStudentId =
          active.user.userId == 102
              ? 1002
              : active.user.userId == 100
              ? 1003
              : 1001;
      nextStudentName = active.user.name;
    }

    final updated = active.copyWith(
      activeContext: ActiveContext(
        schoolId: membership.schoolId,
        schoolName: membership.schoolName,
        primeId: membership.primeId,
        role: targetRole,
        subRole: resolvedSubRole,
        departmentScope: _resolveDepartmentScope(targetRole, resolvedSubRole),
        studentId: nextStudentId,
        studentName: nextStudentName,
      ),
      linkedChildren: availableChildren,
    );
    _sessionNotifier.value = updated;
    return updated;
  }

  @override
  Future<PairingTokenResult> createPairingToken({
    required String purpose,
    int? targetPrimeId,
  }) async {
    await _wait();
    final active = _sessionNotifier.value;
    if (active == null) {
      throw const AuthFailure(AuthFailureReason.sessionExpired);
    }
    final cleanPurpose = purpose.trim();
    if (cleanPurpose != 'self_device' && cleanPurpose != 'onboarding') {
      throw const AuthFailure(
        AuthFailureReason.networkError,
        message: 'Purpose must be self_device or onboarding.',
      );
    }

    late final Session targetSession;
    if (cleanPurpose == 'self_device') {
      for (final record in _pairingTokens.values) {
        if (record.purpose == 'self_device' &&
            record.issuedByUserId == active.user.userId &&
            !record.consumed &&
            !record.revoked) {
          record.revoked = true;
        }
      }
      targetSession = active;
    } else {
      final issuerRole = active.activeContext.role;
      final schoolId = active.activeContext.schoolId;
      if (!issuerRole.isAdminOrPrincipal || schoolId == null || schoolId <= 0) {
        throw const AuthFailure(
          AuthFailureReason.forbiddenContext,
          message:
              'Only school administrators or principals can issue onboarding codes.',
        );
      }
      if (targetPrimeId == null || targetPrimeId <= 0) {
        throw const AuthFailure(
          AuthFailureReason.networkError,
          message: 'Select a school member to onboard.',
        );
      }
      final matched = _findTargetSessionForOnboarding(schoolId, targetPrimeId);
      if (matched == null) {
        throw const AuthFailure(
          AuthFailureReason.networkError,
          message: 'Member not found in the active school.',
        );
      }
      final targetIsMainAdmin = matched.memberships.any(
        (m) => m.roles.contains(AyaRole.mainAdmin),
      );
      if (targetIsMainAdmin) {
        throw const AuthFailure(
          AuthFailureReason.forbiddenContext,
          message:
              'Platform admin accounts cannot be onboarded with a QR code.',
        );
      }
      if (issuerRole != AyaRole.mainAdmin && matched.memberships.length > 1) {
        throw const AuthFailure(
          AuthFailureReason.forbiddenContext,
          message:
              'Multi-school users cannot be onboarded by a single-school admin.',
        );
      }
      final membership = matched.memberships.firstWhere(
        (m) => m.schoolId == schoolId,
      );
      if (issuerRole == AyaRole.principal) {
        const principalAllowed = <AyaRole>{
          AyaRole.student,
          AyaRole.juniorKids,
          AyaRole.guardian,
          AyaRole.teacher,
          AyaRole.staff,
          AyaRole.exStudent,
        };
        if (membership.roles.isEmpty ||
            membership.roles.any((r) => !principalAllowed.contains(r))) {
          throw const AuthFailure(
            AuthFailureReason.forbiddenContext,
            message:
                'Principals cannot issue onboarding codes for admin or trustee roles.',
          );
        }
      } else if (issuerRole == AyaRole.schoolAdmin) {
        const forbidden = <AyaRole>{
          AyaRole.schoolAdmin,
          AyaRole.trustee,
          AyaRole.mainAdmin,
        };
        if (membership.roles.isEmpty ||
            membership.roles.any((r) => forbidden.contains(r))) {
          throw const AuthFailure(
            AuthFailureReason.forbiddenContext,
            message:
                'School admins cannot issue onboarding codes for peer admin or trustee roles.',
          );
        }
      }
      final activeOnboardingCount =
          _pairingTokens.values
              .where(
                (r) =>
                    r.purpose == 'onboarding' &&
                    r.issuedByUserId == active.user.userId &&
                    !r.consumed &&
                    !r.revoked,
              )
              .length;
      if (activeOnboardingCount >= 5) {
        throw const AuthFailure(
          AuthFailureReason.networkError,
          message:
              'Too many active onboarding codes. Revoke one before creating another.',
        );
      }
      final defaultRole = membership.defaultRole ?? membership.roles.first;
      targetSession = matched.copyWith(
        activeContext: ActiveContext(
          schoolId: membership.schoolId,
          schoolName: membership.schoolName,
          primeId: membership.primeId,
          role: defaultRole,
          subRole:
              membership.defaultSubRole ??
              membership.subRoleFor(defaultRole) ??
              _defaultSubRole(defaultRole),
          departmentScope: membership.departmentScope,
          studentId:
              defaultRole == AyaRole.guardian
                  ? matched.linkedChildren.firstOrNull?.studentId
                  : matched.activeContext.studentId,
          studentName:
              defaultRole == AyaRole.guardian
                  ? matched.linkedChildren.firstOrNull?.fullName
                  : matched.activeContext.studentName,
        ),
      );
    }

    final pairingId = _nextPairingId++;
    final token =
        'mock_pair_${pairingId}_${DateTime.now().microsecondsSinceEpoch.toRadixString(16)}_0123456789abcdef';
    final expiresAt =
        DateTime.now()
            .toUtc()
            .add(const Duration(minutes: 5))
            .toIso8601String();
    _pairingTokens[token] = _MockPairingRecord(
      pairingId: pairingId,
      purpose: cleanPurpose,
      issuedByUserId: active.user.userId,
      targetUserId: targetSession.user.userId,
      session: targetSession,
      expiresAt: expiresAt,
    );
    return PairingTokenResult(
      pairingId: pairingId,
      pairingToken: token,
      purpose: cleanPurpose,
      expiresAt: expiresAt,
      serverUrl: '',
    );
  }

  @override
  Future<Session> exchangePairingToken({required String pairingToken}) async {
    await _wait();
    final cleanToken = pairingToken.trim();
    final record = _pairingTokens[cleanToken];
    if (record == null || record.consumed || record.revoked) {
      throw const AuthFailure(
        AuthFailureReason.invalidCredentials,
        message: 'Pairing code is invalid, expired, or has already been used.',
      );
    }
    record.consumed = true;
    _sessionNotifier.value = record.session;
    return record.session;
  }

  @override
  Future<void> revokePairingToken({required int pairingId}) async {
    await _wait();
    final active = _sessionNotifier.value;
    if (active == null) {
      throw const AuthFailure(AuthFailureReason.sessionExpired);
    }
    _MockPairingRecord? matched;
    for (final record in _pairingTokens.values) {
      if (record.pairingId == pairingId) {
        matched = record;
        break;
      }
    }
    if (matched == null) {
      throw const AuthFailure(
        AuthFailureReason.networkError,
        message: 'Pairing token not found.',
      );
    }
    if (matched.issuedByUserId != active.user.userId &&
        matched.targetUserId != active.user.userId) {
      throw const AuthFailure(
        AuthFailureReason.forbiddenContext,
        message: 'You cannot revoke this pairing code.',
      );
    }
    matched.revoked = true;
  }

  Session? _findTargetSessionForOnboarding(int schoolId, int targetPrimeId) {
    for (final candidate in _sessionsByIdentifier.values) {
      for (final membership in candidate.memberships) {
        if (membership.schoolId == schoolId &&
            membership.primeId == targetPrimeId) {
          return candidate;
        }
      }
    }
    return null;
  }

  @override
  Future<void> signOut() async {
    await _wait();
    _sessionNotifier.value = null;
  }

  Future<void> _wait() async {
    if (latency > Duration.zero) {
      await Future<void>.delayed(latency);
    }
  }

  static String? _firstSubRole(String? raw) {
    if (raw == null || raw.trim().isEmpty) return null;
    final cleaned = raw.replaceAll('[', '').replaceAll(']', '');
    final parts =
        cleaned
            .split(',')
            .map((e) => e.trim())
            .where((e) => e.isNotEmpty)
            .toList();
    return parts.firstOrNull;
  }

  static String _defaultSubRole(AyaRole role) => switch (role) {
    AyaRole.juniorKids => 'junior_kids',
    AyaRole.student => 'student',
    AyaRole.guardian => 'guardian_type_a',
    AyaRole.teacher => 'teacher_type_b',
    AyaRole.staff => 'staff_type_a',
    AyaRole.principal => 'principal',
    AyaRole.schoolAdmin => 'school_admin',
    AyaRole.trustee => 'trustee',
    AyaRole.exStudent => 'ex_student',
    AyaRole.guest => 'guest',
    AyaRole.mainAdmin => 'main_admin',
    AyaRole.unknown => 'unknown',
  };

  static String? _resolveDepartmentScope(AyaRole role, String? subRole) {
    if (role == AyaRole.staff) {
      return switch ((subRole ?? '').toLowerCase()) {
        'staff_type_b' => 'hr_confidential',
        'staff_type_c' => 'accounts_finance',
        'staff_type_d' => 'operations_compliance',
        _ => 'admissions_office',
      };
    }
    if (role == AyaRole.principal ||
        role == AyaRole.schoolAdmin ||
        role == AyaRole.mainAdmin ||
        role == AyaRole.trustee) {
      return 'all';
    }
    return null;
  }

  static const _school1GuardianChildren = <ChildSummary>[
    ChildSummary(
      studentId: 1001,
      guardianId: 2001,
      schoolId: 1,
      schoolClassId: 1,
      schoolDivId: 1,
      className: 'Grade 5',
      divName: '5-A',
      rollNumber: 1,
      fullName: 'Asha Patel',
      guardianOnePhone: '+919820011001',
      guardianTwoPhone: '+919820011002',
    ),
    ChildSummary(
      studentId: 1002,
      guardianId: 2002,
      schoolId: 1,
      schoolClassId: 1,
      schoolDivId: 1,
      className: 'Grade 5',
      divName: '5-A',
      rollNumber: 2,
      fullName: 'Rohan Patel',
      guardianOnePhone: '+919820011001',
      guardianTwoPhone: '+919820011002',
    ),
  ];

  static const _school1JuniorKidsChildren = <ChildSummary>[
    ChildSummary(
      studentId: 1003,
      guardianId: 2003,
      schoolId: 1,
      schoolClassId: 1,
      schoolDivId: 1,
      className: 'Kindergarten',
      divName: 'KG-A',
      rollNumber: 3,
      fullName: 'Aarav Patel',
      guardianOnePhone: '+919820011001',
      guardianTwoPhone: '+919820011002',
    ),
    ..._school1GuardianChildren,
  ];

  static final Map<String, Session> _sessionsByIdentifier = {
    juniorIdentifier: const Session(
      user: UserSummary(
        userId: 100,
        name: 'Aarav Patel',
        email: juniorIdentifier,
        phone: '+910000000010',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 100,
        role: AyaRole.juniorKids,
        subRole: 'junior_kids',
        studentId: 1003,
        studentName: 'Aarav Patel',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 100,
          roles: [AyaRole.juniorKids, AyaRole.guardian],
          defaultRole: AyaRole.juniorKids,
          subRoles: {
            AyaRole.juniorKids: 'junior_kids',
            AyaRole.guardian: 'guardian_type_a',
          },
          defaultSubRole: 'junior_kids',
        ),
      ],
      linkedChildren: _school1JuniorKidsChildren,
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    teacherIdentifier: const Session(
      user: UserSummary(
        userId: 104,
        name: 'Kabir Sharma',
        email: teacherIdentifier,
        phone: '+910000000004',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 104,
        role: AyaRole.teacher,
        subRole: 'teacher_type_a',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 104,
          roles: [AyaRole.teacher],
          defaultRole: AyaRole.teacher,
          subRoles: {AyaRole.teacher: 'teacher_type_a,teacher_type_b'},
          defaultSubRole: 'teacher_type_a',
        ),
      ],
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    subjectTeacherIdentifier: const Session(
      user: UserSummary(
        userId: 114,
        name: 'Riya Deshmukh',
        email: subjectTeacherIdentifier,
        phone: '+910000000014',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 114,
        role: AyaRole.teacher,
        subRole: 'teacher_type_b',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 114,
          roles: [AyaRole.teacher],
          defaultRole: AyaRole.teacher,
          subRoles: {AyaRole.teacher: 'teacher_type_b'},
          defaultSubRole: 'teacher_type_b',
        ),
      ],
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    guardianIdentifier: const Session(
      user: UserSummary(
        userId: 103,
        name: 'Meera Patel',
        email: guardianIdentifier,
        phone: '+910000000003',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 103,
        role: AyaRole.guardian,
        subRole: 'guardian_type_a',
        studentId: 1001,
        studentName: 'Asha Patel',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 103,
          roles: [AyaRole.guardian, AyaRole.juniorKids],
          defaultRole: AyaRole.guardian,
          subRoles: {
            AyaRole.guardian: 'guardian_type_a',
            AyaRole.juniorKids: 'junior_kids',
          },
          defaultSubRole: 'guardian_type_a',
        ),
      ],
      linkedChildren: _school1GuardianChildren,
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    studentIdentifier: const Session(
      user: UserSummary(
        userId: 101,
        name: 'Asha Patel',
        email: studentIdentifier,
        phone: '+910000000001',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 101,
        role: AyaRole.student,
        subRole: 'student',
        studentId: 1001,
        studentName: 'Asha Patel',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 101,
          roles: [AyaRole.student],
          defaultRole: AyaRole.student,
        ),
      ],
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    staffRegistrarIdentifier: const Session(
      user: UserSummary(
        userId: 121,
        name: 'Nikhil Joshi',
        email: staffRegistrarIdentifier,
        phone: '+910000000021',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 121,
        role: AyaRole.staff,
        subRole: 'staff_type_a',
        departmentScope: 'admissions_office',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 121,
          roles: [AyaRole.staff],
          defaultRole: AyaRole.staff,
          subRoles: {
            AyaRole.staff:
                'staff_type_a,staff_type_b,staff_type_c,staff_type_d',
          },
          defaultSubRole: 'staff_type_a',
          departmentScope: 'admissions_office',
        ),
      ],
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    staffHrIdentifier: const Session(
      user: UserSummary(
        userId: 122,
        name: 'Pooja Menon',
        email: staffHrIdentifier,
        phone: '+910000000022',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 122,
        role: AyaRole.staff,
        subRole: 'staff_type_b',
        departmentScope: 'hr_confidential',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 122,
          roles: [AyaRole.staff],
          defaultRole: AyaRole.staff,
          subRoles: {AyaRole.staff: 'staff_type_b'},
          defaultSubRole: 'staff_type_b',
          departmentScope: 'hr_confidential',
        ),
      ],
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    staffAccountsIdentifier: const Session(
      user: UserSummary(
        userId: 123,
        name: 'Suresh Iyer',
        email: staffAccountsIdentifier,
        phone: '+910000000023',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 123,
        role: AyaRole.staff,
        subRole: 'staff_type_c',
        departmentScope: 'accounts_finance',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 123,
          roles: [AyaRole.staff],
          defaultRole: AyaRole.staff,
          subRoles: {AyaRole.staff: 'staff_type_c'},
          defaultSubRole: 'staff_type_c',
          departmentScope: 'accounts_finance',
        ),
      ],
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    staffTransportIdentifier: const Session(
      user: UserSummary(
        userId: 124,
        name: 'Harish Shetty',
        email: staffTransportIdentifier,
        phone: '+910000000024',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 124,
        role: AyaRole.staff,
        subRole: 'staff_type_d',
        departmentScope: 'operations_compliance',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 124,
          roles: [AyaRole.staff],
          defaultRole: AyaRole.staff,
          subRoles: {AyaRole.staff: 'staff_type_d'},
          defaultSubRole: 'staff_type_d',
          departmentScope: 'operations_compliance',
        ),
      ],
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    principalIdentifier: const Session(
      user: UserSummary(
        userId: 105,
        name: 'Dr. Asha Nair',
        email: principalIdentifier,
        phone: '+910000000005',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 105,
        role: AyaRole.principal,
        subRole: 'principal',
        departmentScope: 'all',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 105,
          roles: [AyaRole.principal, AyaRole.teacher],
          defaultRole: AyaRole.principal,
          departmentScope: 'all',
        ),
      ],
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    adminIdentifier: const Session(
      user: UserSummary(
        userId: 106,
        name: 'Dev Mehta',
        email: adminIdentifier,
        phone: '+910000000006',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 106,
        role: AyaRole.schoolAdmin,
        subRole: 'school_admin',
        departmentScope: 'all',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 106,
          roles: [AyaRole.schoolAdmin, AyaRole.teacher, AyaRole.staff],
          defaultRole: AyaRole.schoolAdmin,
          subRoles: {
            AyaRole.staff:
                'staff_type_a,staff_type_b,staff_type_c,staff_type_d',
          },
          departmentScope: 'all',
        ),
        SchoolMembership(
          schoolId: 2,
          schoolName: 'Aya Vidyavihar Campus',
          primeId: 107,
          roles: [AyaRole.schoolAdmin],
          defaultRole: AyaRole.schoolAdmin,
          departmentScope: 'all',
        ),
      ],
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    trusteeIdentifier: const Session(
      user: UserSummary(
        userId: 131,
        name: 'Rajesh Kulkarni',
        email: trusteeIdentifier,
        phone: '+910000000031',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 131,
        role: AyaRole.trustee,
        subRole: 'trustee',
        departmentScope: 'all',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 131,
          roles: [AyaRole.trustee],
          defaultRole: AyaRole.trustee,
          departmentScope: 'all',
        ),
      ],
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    alumniIdentifier: const Session(
      user: UserSummary(
        userId: 132,
        name: 'Sana Shaikh',
        email: alumniIdentifier,
        phone: '+910000000032',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 132,
        role: AyaRole.exStudent,
        subRole: 'ex_student',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 132,
          roles: [AyaRole.exStudent],
          defaultRole: AyaRole.exStudent,
        ),
      ],
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    guestIdentifier: const Session(
      user: UserSummary(
        userId: 133,
        name: 'Guest Visitor',
        email: guestIdentifier,
        phone: '+910000000033',
      ),
      activeContext: ActiveContext(
        role: AyaRole.guest,
        subRole: 'guest',
        schoolName: 'Aya School Explorer',
      ),
      memberships: [],
      expiresAt: '2026-12-21T00:00:00Z',
    ),
    founderIdentifier: const Session(
      user: UserSummary(
        userId: 199,
        name: 'Shamik Founder',
        email: founderIdentifier,
        phone: '+910000000099',
      ),
      activeContext: ActiveContext(
        schoolId: 1,
        schoolName: 'Aya Demo Academy',
        primeId: 199,
        role: AyaRole.mainAdmin,
        subRole: 'main_admin',
        departmentScope: 'all',
      ),
      memberships: [
        SchoolMembership(
          schoolId: 1,
          schoolName: 'Aya Demo Academy',
          primeId: 199,
          roles: [AyaRole.mainAdmin, AyaRole.schoolAdmin],
          defaultRole: AyaRole.mainAdmin,
          departmentScope: 'all',
        ),
        SchoolMembership(
          schoolId: 2,
          schoolName: 'Aya Vidyavihar Campus',
          primeId: 200,
          roles: [AyaRole.mainAdmin, AyaRole.schoolAdmin],
          defaultRole: AyaRole.mainAdmin,
          departmentScope: 'all',
        ),
      ],
      expiresAt: '2026-12-21T00:00:00Z',
    ),
  };
}

final class _MockPairingRecord {
  _MockPairingRecord({
    required this.pairingId,
    required this.purpose,
    required this.issuedByUserId,
    required this.targetUserId,
    required this.session,
    required this.expiresAt,
  });

  final int pairingId;
  final String purpose;
  final int issuedByUserId;
  final int targetUserId;
  final Session session;
  final String expiresAt;
  bool consumed = false;
  bool revoked = false;
}
