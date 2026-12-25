import 'dart:typed_data';

import '../auth/auth_api.dart';
import '../auth/session.dart';
import '../ops/ops_api.dart';
import '../ops/ops_models.dart';
import 'profile_api.dart';
import 'profile_models.dart';

final class MockProfileApi implements ProfileApi {
  MockProfileApi({required this.authApi, OpsApi? opsApi}) : _opsApi = opsApi;

  final AuthApi authApi;
  final OpsApi? _opsApi;

  final Map<int, SelfProfile> _selfProfiles = <int, SelfProfile>{};
  final Map<String, Uint8List> _uploadedMedia = <String, Uint8List>{};
  int _mediaSeq = 1;

  Uint8List? readUploadedMedia(String url) => _uploadedMedia[url];

  @override
  Future<SelfProfile> getSelfProfile() async {
    final session = authApi.currentSession;
    if (session == null) {
      throw StateError('No active session');
    }
    final existing = _selfProfiles[session.user.userId];
    if (existing != null) return existing;

    final created = SelfProfile(
      userId: session.user.userId,
      primeId: session.activeContext.primeId,
      schoolId: session.activeContext.schoolId,
      schoolName: session.activeSchoolName,
      role: session.activeContext.role.wireValue,
      subRole: session.activeContext.subRole,
      fullName: session.user.name,
      email: session.user.email.isEmpty ? null : session.user.email,
      phone: session.user.phone.isEmpty ? null : session.user.phone,
      bio: 'Aya Demo Campus Member',
    );
    _selfProfiles[session.user.userId] = created;
    return created;
  }

  @override
  Future<SelfProfile> updateSelfProfile({
    String? fullName,
    String? phone,
    String? bio,
    String? avatarUrl,
    String? bannerUrl,
  }) async {
    final current = await getSelfProfile();
    final updated = current.copyWith(
      fullName: fullName?.trim().isNotEmpty == true ? fullName!.trim() : null,
      phone: phone?.trim(),
      bio: bio?.trim(),
      avatarUrl: avatarUrl?.trim(),
      bannerUrl: bannerUrl?.trim(),
    );
    _selfProfiles[current.userId] = updated;
    return updated;
  }

  @override
  Future<ProfileMediaUploadResult> uploadProfileMedia({
    required String kind,
    required String filename,
    required Uint8List bytes,
  }) async {
    final session = authApi.currentSession;
    final uid = session?.user.userId ?? 0;
    final ext = filename.toLowerCase().endsWith('.jpg') ? 'jpg' : 'png';
    final key = 'u$uid-$kind-${_mediaSeq++}.$ext';
    final url = '/api/v1/profile/media/$key';
    _uploadedMedia[url] = bytes;

    final current = await getSelfProfile();
    _selfProfiles[current.userId] =
        kind == 'banner'
            ? current.copyWith(bannerUrl: url)
            : current.copyWith(avatarUrl: url);

    return ProfileMediaUploadResult(
      key: key,
      kind: kind,
      url: url,
      mimeType: ext == 'jpg' ? 'image/jpeg' : 'image/png',
      byteSize: bytes.length,
    );
  }

  @override
  Future<UserProfileDetail> getUserProfile({
    required int schoolId,
    required int primeId,
  }) async {
    final session = authApi.currentSession;
    if (session == null) {
      throw StateError('No active session');
    }

    final viewerRole = session.activeContext.role;
    final viewerPrimeId = session.activeContext.primeId ?? 0;
    final isSchoolAdminOrRegistrar =
        viewerRole.isAdminOrPrincipal ||
        (viewerRole == AyaRole.staff &&
            session.activeContext.subRole == 'staff_type_a');
    final isSelf = viewerPrimeId == primeId;

    if (_opsApi != null) {
      var list = const <SchoolUserDirectoryItem>[];
      try {
        list = await _opsApi.getSchoolUsers(schoolId);
      } catch (_) {
        try {
          list = <SchoolUserDirectoryItem>[
            ...await _opsApi.getSchoolUsers(schoolId, role: 'student'),
            ...await _opsApi.getSchoolUsers(schoolId, role: 'teacher'),
          ];
        } catch (_) {
          list = const <SchoolUserDirectoryItem>[];
        }
      }
      for (final item in list) {
        if (item.primeId == primeId) {
          final isMinor = item.isStudentProfile;
          final isLinkedParent =
              viewerRole == AyaRole.guardian &&
              session.linkedChildren.any(
                (c) => c.studentId == item.accountId && c.schoolId == schoolId,
              );
          final minorProtected =
              isMinor &&
              !isSelf &&
              !isSchoolAdminOrRegistrar &&
              !isLinkedParent;
          return UserProfileDetail(
            primeId: item.primeId,
            userId: item.primeId,
            schoolId: schoolId,
            schoolName: session.activeSchoolName,
            role: item.role,
            subRole: item.subRole,
            fullName: item.fullName,
            email: minorProtected ? null : item.email,
            phone: minorProtected ? null : item.phone,
            bio: item.jobTitle ?? 'School member',
            userBlocked: item.userBlocked,
            isMinorProtected: minorProtected,
            canMessage: !minorProtected && !isSelf,
            canConnect: !minorProtected && !isSelf,
            canBlock: !isSelf,
          );
        }
      }
    }

    // Deterministic synthetic fallback for direct profile lookups in tests
    final isMinorFallback = primeId == 101 || primeId == 102 || primeId == 110;
    final isLinkedParent =
        viewerRole == AyaRole.guardian &&
        (primeId == 101 || primeId == 102) &&
        session.linkedChildren.isNotEmpty;
    final minorProtected =
        isMinorFallback &&
        !isSelf &&
        !isSchoolAdminOrRegistrar &&
        !isLinkedParent;

    return UserProfileDetail(
      primeId: primeId,
      userId: primeId,
      schoolId: schoolId,
      schoolName: session.activeSchoolName,
      role: isMinorFallback ? 'student' : 'teacher',
      fullName:
          primeId == 101
              ? 'Asha Patel'
              : (primeId == 102 ? 'Rohan Patel' : 'Kabir Sharma'),
      email: minorProtected ? null : 'member.$primeId@aya.example.test',
      phone: minorProtected ? null : '+910000000104',
      bio: isMinorFallback ? 'Grade 5 Student' : 'Mathematics Educator',
      isMinorProtected: minorProtected,
      canMessage: !minorProtected && !isSelf,
      canConnect: !minorProtected && !isSelf,
      canBlock: !isSelf,
    );
  }
}
